// SPDX-License-Identifier: MIT
pragma solidity ^0.8.19;

contract DSCUMIIdentity {
    // Structure to hold identity information
    struct Identity {
        string fingerprintHash;
        string zkpProof;
        uint256 registrationDate;
        bool exists;
    }
    
    // Structure for community membership
    struct CommunityMembership {
        bool isMember;
        uint256 joinedDate;
        uint256 nftTokenId;
        bool isRegisteredForNFT;
    }
    
    // Mapping from wallet address to identity
    mapping(address => Identity) internal identities;
    
    // Mapping for community membership
    mapping(address => CommunityMembership) internal communityMembers;
    
    // Event emitted when an identity is registered
    event IdentityRegistered(
        address indexed wallet,
        string fingerprintHash,
        string zkpProof,
        uint256 timestamp
    );
    
    // Event emitted when an identity is updated
    event IdentityUpdated(
        address indexed wallet,
        string fingerprintHash,
        string zkpProof,
        uint256 timestamp
    );
    
    // Event emitted when an identity is verified
    event IdentityVerified(
        address indexed wallet,
        bool isValid,
        uint256 timestamp
    );
    
    // Event emitted when community membership is granted
    event CommunityMembershipGranted(
        address indexed wallet,
        uint256 nftTokenId,
        uint256 timestamp
    );
    
    // Event emitted when community membership is revoked
    event CommunityMembershipRevoked(
        address indexed wallet,
        uint256 timestamp
    );
    
    /**
     * @dev Registers a new digital identity
     * @param fingerprintHash The hash of the biometric data
     * @param zkpProof The zero-knowledge proof
     */
    function registerIdentity(string memory fingerprintHash, string memory zkpProof) external {
        require(!identities[msg.sender].exists, "Identity already exists");
        
        identities[msg.sender] = Identity({
            fingerprintHash: fingerprintHash,
            zkpProof: zkpProof,
            registrationDate: block.timestamp,
            exists: true
        });
        
        emit IdentityRegistered(msg.sender, fingerprintHash, zkpProof, block.timestamp);
    }
    
    /**
     * @dev Updates an existing digital identity
     * @param fingerprintHash The new hash of the biometric data
     * @param zkpProof The new zero-knowledge proof
     */
    function updateIdentity(string memory fingerprintHash, string memory zkpProof) external {
        require(identities[msg.sender].exists, "Identity does not exist");
        
        identities[msg.sender] = Identity({
            fingerprintHash: fingerprintHash,
            zkpProof: zkpProof,
            registrationDate: block.timestamp,
            exists: true
        });
        
        emit IdentityUpdated(msg.sender, fingerprintHash, zkpProof, block.timestamp);
    }
    
    /**
     * @dev Verifies if a digital identity exists and is valid
     * @param wallet The address of the wallet to check
     * @return bool indicating if the identity is valid
     */
    function verifyIdentity(address wallet) external view returns (bool) {
        return identities[wallet].exists;
    }
    
    /**
     * @dev Gets identity details for a wallet
     * @param wallet The address of the wallet
     * @return fingerprintHash The hash of the biometric data
     * @return zkpProof The zero-knowledge proof
     * @return registrationDate The timestamp when the identity was registered
     * @return exists Whether the identity exists
     */
    function getIdentity(address wallet) external view returns (
        string memory fingerprintHash,
        string memory zkpProof,
        uint256 registrationDate,
        bool exists
    ) {
        Identity memory identity = identities[wallet];
        return (
            identity.fingerprintHash,
            identity.zkpProof,
            identity.registrationDate,
            identity.exists
        );
    }
    
    /**
     * @dev Checks if an identity exists for the caller
     * @return bool indicating if an identity exists
     */
    function identityExists() external view returns (bool) {
        return identities[msg.sender].exists;
    }
    
    /**
     * @dev Removes an identity (can be used for privacy)
     */
    function removeIdentity() external {
        require(identities[msg.sender].exists, "Identity does not exist");
        delete identities[msg.sender];
    }
    
    /**
     * @dev Grants community membership to a user
     * @param wallet The wallet address to grant membership to
     * @param nftTokenId The NFT token ID associated with this membership
     */
    function grantCommunityMembership(address wallet, uint256 nftTokenId) external {
        require(identities[wallet].exists, "Identity does not exist");
        require(nftTokenId > 0, "Invalid NFT token ID");
        
        communityMembers[wallet] = CommunityMembership({
            isMember: true,
            joinedDate: block.timestamp,
            nftTokenId: nftTokenId,
            isRegisteredForNFT: true
        });
        
        emit CommunityMembershipGranted(wallet, nftTokenId, block.timestamp);
    }
    
    /**
     * @dev Revokes community membership from a user
     * @param wallet The wallet address to revoke membership from
     */
    function revokeCommunityMembership(address wallet) external {
        require(communityMembers[wallet].isMember, "Not a community member");
        
        delete communityMembers[wallet];
        
        emit CommunityMembershipRevoked(wallet, block.timestamp);
    }
    
    /**
     * @dev Checks if a wallet is a community member
     * @param wallet The wallet address to check
     * @return bool indicating if the wallet is a community member
     */
    function isCommunityMember(address wallet) external view returns (bool) {
        return communityMembers[wallet].isMember;
    }
    
    /**
     * @dev Gets community membership details
     * @param wallet The wallet address to check
     * @return isMember Whether the wallet is a community member
     * @return joinedDate When the user joined the community
     * @return nftTokenId The NFT token ID associated with this membership
     */
    function getCommunityMembership(address wallet) external view returns (
        bool isMember,
        uint256 joinedDate,
        uint256 nftTokenId,
        bool isRegisteredForNFT
    ) {
        CommunityMembership memory membership = communityMembers[wallet];
        return (
            membership.isMember,
            membership.joinedDate,
            membership.nftTokenId,
            membership.isRegisteredForNFT
        );
    }
}