// SPDX-License-Identifier: MIT
pragma solidity ^0.8.19;

import "@openzeppelin/contracts/access/Ownable.sol";
import "@openzeppelin/contracts/utils/cryptography/ECDSA.sol"; // For ecrecover

contract DSCUMIIdentity_v2 is Ownable {
    // Mapping from wallet address to the registered hardware-backed key's Ethereum address
    mapping(address => address) public registeredHardwareKeyAddresses;
    // Mapping to store identity details if needed (e.g., name, creation date)
    mapping(address => IdentityDetails) public identityDetails;

    struct IdentityDetails {
        string name; // Placeholder for additional details
        uint256 registrationTimestamp;
        bool isActive;
    }

    // Address of the trusted ChainlinkAttestationVerifier contract
    address public attestationVerifier;

    // --- Events ---
    event IdentityRegistered(address indexed walletAddress, address hardwareKeyAddress, uint256 timestamp);
    event HardwareKeyAddressUpdated(address indexed walletAddress, address oldHardwareKeyAddress, address newHardwareKeyAddress, uint256 timestamp);
    event AttestationVerifierSet(address indexed _attestationVerifier);

    // --- Constructor ---
    constructor(address _owner) {
        _transferOwnership(_owner);
    }

    // --- Owner-only functions ---

    function setAttestationVerifier(address _verifier) external onlyOwner {
        require(_verifier != address(0), "Verifier address cannot be zero");
        attestationVerifier = _verifier;
        emit AttestationVerifierSet(_verifier);
    }

    // --- Functions callable ONLY by the trusted ChainlinkAttestationVerifier ---

    /**
     * @dev Registers a new digital identity. Only callable by the trusted ChainlinkAttestationVerifier.
     * @param _walletAddress The user's wallet address.
     * @param _hardwareKeyAddress The Ethereum address derived from the hardware-backed Android Keystore public key.
     */
    function registerIdentity(address _walletAddress, address _hardwareKeyAddress) external {
        require(msg.sender == attestationVerifier, "Only the Attestation Verifier can register identities");
        require(_walletAddress != address(0), "Wallet address cannot be zero");
        require(_hardwareKeyAddress != address(0), "Hardware key address cannot be zero");
        require(registeredHardwareKeyAddresses[_walletAddress] == address(0), "Identity already registered for this wallet");

        registeredHardwareKeyAddresses[_walletAddress] = _hardwareKeyAddress;
        identityDetails[_walletAddress] = IdentityDetails({
            name: "", // Placeholder, name could be added later or via another function
            registrationTimestamp: block.timestamp,
            isActive: true
        });

        emit IdentityRegistered(_walletAddress, _hardwareKeyAddress, block.timestamp);
    }

    /**
     * @dev Updates the hardware-backed key address for an existing identity.
     *      Only callable by the trusted ChainlinkAttestationVerifier.
     * @param _walletAddress The user's wallet address.
     * @param _newHardwareKeyAddress The new Ethereum address derived from the hardware-backed public key.
     */
    function updatePublicKey(address _walletAddress, address _newHardwareKeyAddress) external {
        require(msg.sender == attestationVerifier, "Only the Attestation Verifier can update public keys");
        require(_walletAddress != address(0), "Wallet address cannot be zero");
        require(registeredHardwareKeyAddresses[_walletAddress] != address(0), "Identity not registered for this wallet");
        require(_newHardwareKeyAddress != address(0), "New hardware key address cannot be zero");
        require(registeredHardwareKeyAddresses[_walletAddress] != _newHardwareKeyAddress, "New hardware key address cannot be the same as old");

        address oldHardwareKeyAddress = registeredHardwareKeyAddresses[_walletAddress];
        registeredHardwareKeyAddresses[_walletAddress] = _newHardwareKeyAddress;

        emit HardwareKeyAddressUpdated(_walletAddress, oldHardwareKeyAddress, _newHardwareKeyAddress, block.timestamp);
    }
    
    // --- Public view functions ---

    /**
     * @dev Checks if an identity is registered for a given wallet address.
     * @param _walletAddress The wallet address to check.
     * @return True if an identity is registered, false otherwise.
     */
    function isIdentityRegistered(address _walletAddress) public view returns (bool) {
        return registeredHardwareKeyAddresses[_walletAddress] != address(0);
    }

    /**
     * @dev Retrieves the registered hardware key address for a given wallet address.
     * @param _walletAddress The wallet address to query.
     * @return The Ethereum address derived from the hardware-backed public key.
     */
    function getHardwareKeyAddress(address _walletAddress) public view returns (address) {
        return registeredHardwareKeyAddresses[_walletAddress];
    }

    /**
     * @dev Verifies a user's identity by checking a signature against their registered hardware key address.
     *      This is the on-chain verification step called directly by the app (or a backend service).
     * @param _walletAddress The wallet address of the identity to verify.
     * @param _challenge A message (bytes32 hash) that was signed by the user's hardware-backed key.
     * @param _signature The ECDSA signature generated by the user's hardware-backed key.
     * @return True if the signature is valid for the registered hardware key address, false otherwise.
     */
    function verifyIdentity(
        address _walletAddress,
        bytes32 _challenge,
        bytes memory _signature
    ) public view returns (bool) {
        require(isIdentityRegistered(_walletAddress), "Identity not registered");

        // Recover the address that signed the message
        address recoveredSigner = ECDSA.recover(_challenge, _signature);

        // Check if the recovered signer matches the registered hardware key address
        return recoveredSigner != address(0) && recoveredSigner == registeredHardwareKeyAddresses[_walletAddress];
    }
}