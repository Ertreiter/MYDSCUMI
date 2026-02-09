// SPDX-License-Identifier: MIT
pragma solidity ^0.8.19;

import "./DSCUMIIdentity.sol";
import "./ZKPVerifier.sol";

/**
 * @title DSCUMIIdentityWithZKP
 * @notice Identity management with Plonky3 ZKP verification for proof of personhood
 * @dev Extends DSCUMIIdentity to require ZKP verification before registration
 * 
 * This contract ensures that:
 * 1. Each identity is backed by a valid Plonky3 zero-knowledge proof
 * 2. The biometric data is never revealed on-chain (only commitments)
 * 3. The proof of personhood is cryptographically verified
 */
contract DSCUMIIdentityWithZKP is DSCUMIIdentity {
    ZKPVerifier public zkpVerifier;
    
    // Mapping to store proof data for each identity
    mapping(address => bytes32) public identityProofHashes;
    
    // Mapping to track when proofs were last updated
    mapping(address => uint256) public proofTimestamps;
    
    // Events
    event ZKPIdentityRegistered(
        address indexed wallet,
        bytes32 proofHash,
        bytes32 commitmentHash,
        uint256 timestamp
    );
    
    event ZKPIdentityVerified(
        address indexed wallet,
        bool success,
        uint256 timestamp
    );
    
    constructor(address zkpVerifierAddress) {
        zkpVerifier = ZKPVerifier(zkpVerifierAddress);
    }
    
    /**
     * @dev Registers an identity with Plonky3 ZKP verification
     * @param fingerprintHash The hash of the biometric data (commitment)
     * @param commitment The commitment part of the ZKP
     * @param challenge The challenge part of the ZKP
     * @param response The response part of the ZKP
     */
    function registerIdentityWithZKP(
        string memory fingerprintHash,
        string memory commitment,
        string memory challenge,
        string memory response
    ) external {
        require(!identities[msg.sender].exists, "Identity already exists");
        require(bytes(commitment).length >= 32, "Invalid commitment length");
        require(bytes(challenge).length >= 32, "Invalid challenge length");
        require(bytes(response).length >= 32, "Invalid response length");
        
        // Verify the ZKP before registering the identity
        bool zkpValid = zkpVerifier.submitZKP(commitment, challenge, response);
        require(zkpValid, "Plonky3 ZKP verification failed");
        
        // Create the proof string for storage
        string memory zkpProof = string(abi.encodePacked(
            commitment, "|", challenge, "|", response
        ));
        
        // Calculate proof hash for tracking
        bytes32 proofHash = keccak256(abi.encodePacked(commitment, challenge, response));
        bytes32 commitmentHash = keccak256(bytes(commitment));
        
        // Store identity
        identities[msg.sender] = Identity({
            fingerprintHash: fingerprintHash,
            zkpProof: zkpProof,
            registrationDate: block.timestamp,
            exists: true
        });
        
        // Store proof metadata
        identityProofHashes[msg.sender] = proofHash;
        proofTimestamps[msg.sender] = block.timestamp;
        
        emit IdentityRegistered(msg.sender, fingerprintHash, zkpProof, block.timestamp);
        emit ZKPIdentityRegistered(msg.sender, proofHash, commitmentHash, block.timestamp);
    }
    
    /**
     * @dev Registers an identity with a raw Plonky3 proof
     * @param fingerprintHash The hash of the biometric data
     * @param proofBytes The full serialized Plonky3 proof
     * @param publicInputs The public inputs (commitment)
     */
    function registerIdentityWithRawProof(
        string memory fingerprintHash,
        bytes memory proofBytes,
        bytes32 publicInputs
    ) external {
        require(!identities[msg.sender].exists, "Identity already exists");
        require(proofBytes.length >= 64, "Proof too short");
        
        // Verify the raw proof
        bool zkpValid = zkpVerifier.submitRawProof(proofBytes, publicInputs);
        require(zkpValid, "Plonky3 raw proof verification failed");
        
        // Convert proof to storage format
        string memory zkpProof = _bytesToHexString(proofBytes);
        
        // Store identity
        identities[msg.sender] = Identity({
            fingerprintHash: fingerprintHash,
            zkpProof: zkpProof,
            registrationDate: block.timestamp,
            exists: true
        });
        
        // Store proof metadata
        identityProofHashes[msg.sender] = keccak256(proofBytes);
        proofTimestamps[msg.sender] = block.timestamp;
        
        emit IdentityRegistered(msg.sender, fingerprintHash, zkpProof, block.timestamp);
        emit ZKPIdentityRegistered(
            msg.sender, 
            keccak256(proofBytes), 
            publicInputs, 
            block.timestamp
        );
    }
    
    /**
     * @dev Updates an identity with ZKP verification
     * @param fingerprintHash The new hash of the biometric data
     * @param commitment The commitment part of the ZKP
     * @param challenge The challenge part of the ZKP
     * @param response The response part of the ZKP
     */
    function updateIdentityWithZKP(
        string memory fingerprintHash,
        string memory commitment,
        string memory challenge,
        string memory response
    ) external {
        require(identities[msg.sender].exists, "Identity does not exist");
        
        // Verify the ZKP before updating the identity
        bool zkpValid = zkpVerifier.submitZKP(commitment, challenge, response);
        require(zkpValid, "Plonky3 ZKP verification failed");
        
        string memory zkpProof = string(abi.encodePacked(
            commitment, "|", challenge, "|", response
        ));
        
        bytes32 proofHash = keccak256(abi.encodePacked(commitment, challenge, response));
        
        identities[msg.sender] = Identity({
            fingerprintHash: fingerprintHash,
            zkpProof: zkpProof,
            registrationDate: block.timestamp,
            exists: true
        });
        
        identityProofHashes[msg.sender] = proofHash;
        proofTimestamps[msg.sender] = block.timestamp;
        
        emit IdentityUpdated(msg.sender, fingerprintHash, zkpProof, block.timestamp);
    }
    
    /**
     * @dev Verifies that a wallet has a valid ZKP-backed identity
     * @param wallet The wallet address to check
     * @return bool indicating if the identity is ZKP-verified
     */
    function isZKPVerified(address wallet) external view returns (bool) {
        if (!identities[wallet].exists) {
            return false;
        }
        
        return zkpVerifier.isIdentityVerified(wallet);
    }
    
    /**
     * @dev Gets the proof hash for an identity
     */
    function getProofHash(address wallet) external view returns (bytes32) {
        return identityProofHashes[wallet];
    }
    
    /**
     * @dev Gets the timestamp of the last proof update
     */
    function getProofTimestamp(address wallet) external view returns (uint256) {
        return proofTimestamps[wallet];
    }
    
    /**
     * @dev Verifies a commitment matches the stored identity
     * @param wallet The wallet to check
     * @param commitment The commitment to verify
     */
    function verifyIdentityCommitment(
        address wallet,
        bytes32 commitment
    ) external view returns (bool) {
        if (!identities[wallet].exists) {
            return false;
        }
        
        return zkpVerifier.verifyCommitmentMatch(wallet, commitment);
    }
    
    /**
     * @dev Internal helper to convert bytes to hex string
     */
    function _bytesToHexString(bytes memory data) internal pure returns (string memory) {
        bytes memory hexChars = "0123456789abcdef";
        bytes memory hexString = new bytes(data.length * 2);
        
        for (uint256 i = 0; i < data.length; i++) {
            hexString[i * 2] = hexChars[uint8(data[i] >> 4)];
            hexString[i * 2 + 1] = hexChars[uint8(data[i] & 0x0f)];
        }
        
        return string(hexString);
    }
}