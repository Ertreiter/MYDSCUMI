// SPDX-License-Identifier: MIT
pragma solidity ^0.8.19;

import "@openzeppelin/contracts/access/Ownable.sol";
import "@chainlink/contracts/src/v0.8/functions/dev/v1_0_0/FunctionsClient.sol";
import "@chainlink/contracts/src/v0.8/functions/dev/v1_0_0/libraries/FunctionsRequest.sol";
import "@chainlink/contracts/src/v0.8/functions/dev/v1_0_0/libraries/FunctionsResponse.sol";

// Interface for the DSCUMIIdentity_v2 contract
interface IDSCUMIIdentity_v2 {
    function registerIdentity(address _walletAddress, bytes memory _publicKey) external;
    function updatePublicKey(address _walletAddress, bytes memory _newPublicKey) external;
}

contract ChainlinkAttestationVerifier is Ownable, FunctionsClient {
    using FunctionsRequest for FunctionsRequest.Request;

    // --- Chainlink Functions Configuration ---
    // Router address for Chainlink Functions (e.g., 0x6E2dc0F9DBbD013ee983d4EC65D5BD9AB0d977AD on Amoy)
    // Note: This is now available from the FunctionsClient base contract as i_router
    // address public s_functionsRouter;
    // Chainlink Functions DON ID (e.g., 'fun-polygon-amoy-1')
    bytes32 public s_donId;
    // Job ID for the specific Chainlink Functions task
    bytes32 public s_jobId;
    // Chainlink Functions Subscription ID (funded with LINK)
    uint64 public s_subscriptionId;
    // Price of Chainlink request in Juels (10^-18 LINK)
    uint256 public s_requestPrice;

    // --- Request/Response Tracking ---
    bytes32 public s_lastRequestId;
    bytes public s_lastResponse; // Raw response from Chainlink Functions
    bytes public s_lastError; // Raw error from Chainlink Functions
    uint256 public s_lastRunAt;

    // Mapping to store original request parameters by requestId
    struct AttestationRequest {
        address walletAddress;
        bytes publicKey;
        // string attestationCertChain; // Storing this on-chain is expensive. Off-chain script processes it.
    }
    mapping(bytes32 => AttestationRequest) public s_attestationRequests;

    // --- External Contract References ---
    IDSCUMIIdentity_v2 public identityContract;

    // --- Events ---
    event ChainlinkRequestSent(bytes32 indexed requestId, bytes32 indexed donId);
    event AttestationVerificationFulfilled(
        bytes32 indexed requestId,
        address indexed walletAddress,
        bytes publicKey,
        bool success,
        string errorMessage
    );
    event IdentityContractSet(address indexed _identityContract);
    event RequestPriceUpdated(uint256 newPrice);
    event FunctionsResponseReceived(bytes32 indexed requestId, bytes response, bytes err);

    // --- Constructor ---
    constructor(
        address _owner,
        address _functionsRouter,
        uint64 _subscriptionId,
        bytes32 _donId,
        bytes32 _chainlinkFunctionsJobId,
        uint256 _requestPrice
    ) FunctionsClient(_functionsRouter) {
        _transferOwnership(_owner);
        s_subscriptionId = _subscriptionId;
        s_donId = _donId;
        s_jobId = _chainlinkFunctionsJobId;
        s_requestPrice = _requestPrice;
    }

    // --- Owner-only Configuration Functions ---

    function setIdentityContract(address _identityContract) external onlyOwner {
        require(_identityContract != address(0), "Identity contract address cannot be zero");
        identityContract = IDSCUMIIdentity_v2(_identityContract);
        emit IdentityContractSet(_identityContract);
    }

    function setRequestPrice(uint256 _newPrice) external onlyOwner {
        s_requestPrice = _newPrice;
        emit RequestPriceUpdated(_newPrice);
    }

    // --- Main Function to Request Verification ---
    // This function is typically called by a secure backend that handles the wallet's private key,
    // or by an approved frontend once the attestation is securely obtained.
    function requestAttestationVerification(
        address _walletAddress,
        bytes memory _publicKey,
        string memory _attestationCertChain, // Base64 encoded ASN.1 DER certificate chain
        string memory _chainlinkFunctionsSource // JavaScript source code for the Chainlink Functions job
    ) external onlyOwner returns (bytes32 requestId) {
        // Build the Chainlink Functions request
        FunctionsRequest.Request memory req;
        req.initializeRequest(FunctionsRequest.Location.Inline, FunctionsRequest.CodeLanguage.JavaScript, _chainlinkFunctionsSource);
        
        // Prepare arguments for the off-chain JavaScript code
        string[] memory args = new string[](3);
        args[0] = string(abi.encodePacked(_walletAddress)); // walletAddress as string
        args[1] = string(abi.encodePacked(_publicKey));     // publicKey bytes as string
        args[2] = _attestationCertChain;                    // attestationCertChain as string
        req.setArgs(args);

        // Send the request
        uint32 callbackGasLimit = 400000; // Default callback gas limit
        s_lastRequestId = _sendRequest(FunctionsRequest.encodeCBOR(req), s_subscriptionId, callbackGasLimit, s_donId);
        s_lastRunAt = block.timestamp; // Update timestamp when request is sent

        // Store request parameters mapped to the requestId
        s_attestationRequests[s_lastRequestId] = AttestationRequest({
            walletAddress: _walletAddress,
            publicKey: _publicKey
        });
        
        emit ChainlinkRequestSent(s_lastRequestId, s_donId);
        return s_lastRequestId;
    }

    // --- Chainlink `fulfillRequest` Callback Function ---
    // This function is automatically called by the Chainlink Functions Router once the off-chain
    // computation has completed.
    function fulfillRequest(bytes32 _requestId, bytes memory _response, bytes memory _err) internal override {
        s_lastRequestId = _requestId;
        s_lastResponse = _response;
        s_lastError = _err;
        s_lastRunAt = block.timestamp;

        emit FunctionsResponseReceived(_requestId, _response, _err);

        // Retrieve the original request parameters
        AttestationRequest memory params = s_attestationRequests[_requestId];
        require(params.walletAddress != address(0), "Request parameters not found for requestId");

        bool verified = false;
        string memory errorMessage = "";

        if (_err.length > 0) { // Chainlink Functions execution returned an error
            errorMessage = string(_err);
        } else {
            // Decode the response from the off-chain JavaScript.
            // Assuming the off-chain script returns a single boolean `true` for success or `false` for failure.
            // The Chainlink Functions `Functions.encodeBool()` would return `0x01` for true, `0x00` for false.
            if (_response.length == 1) {
                if (_response[0] == 0x01) {
                    verified = true;
                }
            } else {
                errorMessage = "Unexpected Chainlink Functions response format";
            }
        }

        if (verified) {
            // Call the identity contract to register the new identity
            identityContract.registerIdentity(params.walletAddress, params.publicKey);
            emit AttestationVerificationFulfilled(_requestId, params.walletAddress, params.publicKey, true, "");
        } else {
            if (bytes(errorMessage).length == 0) {
                 errorMessage = "Attestation verification failed by Chainlink Functions (unknown reason)";
            }
            emit AttestationVerificationFulfilled(_requestId, params.walletAddress, params.publicKey, false, errorMessage);
        }

        // Clean up stored request parameters to save gas (optional but recommended)
        delete s_attestationRequests[_requestId];
    }
}