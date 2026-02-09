// SPDX-License-Identifier: MIT
pragma solidity ^0.8.19;

import "@openzeppelin/contracts/token/ERC721/ERC721.sol";
import "@openzeppelin/contracts/token/ERC721/extensions/ERC721URIStorage.sol";
import "@openzeppelin/contracts/access/Ownable.sol";

contract DSCUMICommunityNFT is ERC721, ERC721URIStorage, Ownable {
    uint256 private _tokenIdCounter;
    
    enum MemberTier {
        Member,
        CoreTeam,
        CoLeader,
        Leader,
        Founder
    }
    
    struct CommunityMember {
        string name;
        MemberTier tier;
        uint256 dateJoined;
        uint256 periodJoined; // For tracking which period/semester/year they joined
        bool isActive;
        uint256 tokenId; // The NFT token ID associated with this member
    }
    
    mapping(uint256 => CommunityMember) public communityMembers;
    mapping(address => uint256) public memberToTokenId;
    mapping(uint256 => address) public tokenToMemberAddress;
    
    // Track if a founder has already been created
    bool public founderExists = false;
    
    event MemberAdded(uint256 indexed tokenId, address indexed memberAddress, string name, MemberTier tier);
    event MemberTierUpdated(uint256 indexed tokenId, MemberTier newTier);
    event MemberRemoved(uint256 indexed tokenId, string name);
    event FounderAssigned(uint256 indexed tokenId, address indexed memberAddress, string name);
    
    constructor() ERC721("DSCUMICommunityNFT", "DSNFT") Ownable() {}
    
    /**
     * @dev Mints the special Founder tier NFT - can only be called once to create the founder
     * Callable by owner or contract deployer only
     */
    function mintFounderNFT(
        address to,
        string memory name,
        uint256 periodJoined
    ) external returns (uint256) {
        require(!founderExists, "Founder already exists - only one founder allowed");
        require(owner() == _msgSender(), "Only contract owner can assign founder");
        
        uint256 tokenId = _tokenIdCounter;
        _tokenIdCounter++;
        
        _safeMint(to, tokenId);
        
        communityMembers[tokenId] = CommunityMember({
            name: name,
            tier: MemberTier.Founder,
            dateJoined: block.timestamp,
            periodJoined: periodJoined,
            isActive: true,
            tokenId: tokenId
        });
        
        memberToTokenId[to] = tokenId;
        tokenToMemberAddress[tokenId] = to;
        founderExists = true;
        
        emit FounderAssigned(tokenId, to, name);
        emit MemberAdded(tokenId, to, name, MemberTier.Founder);
        
        return tokenId;
    }
    
    /**
     * @dev Mints a new community NFT badge for a member with default Member tier
     * Callable by anyone for themselves (to become a basic member)
     */
    function mintCommunityNFTForMember(
        string memory name,
        uint256 periodJoined
    ) external returns (uint256) {
        // Allow anyone to register themselves as a basic member
        address to = _msgSender();
        
        uint256 tokenId = _tokenIdCounter;
        _tokenIdCounter++;
        
        _safeMint(to, tokenId);
        
        communityMembers[tokenId] = CommunityMember({
            name: name,
            tier: MemberTier.Member, // Default to Member tier
            dateJoined: block.timestamp,
            periodJoined: periodJoined,
            isActive: true,
            tokenId: tokenId
        });
        
        memberToTokenId[to] = tokenId;
        tokenToMemberAddress[tokenId] = to;
        
        emit MemberAdded(tokenId, to, name, MemberTier.Member);
        
        return tokenId;
    }
    
    /**
     * @dev Mints a new community NFT badge for a member with a specific tier
     * Only callable by Founder, Co-Leader or Leader tier members to assign higher tiers
     * The Founder can assign any tier (including Leader and Co-Leader)
     */
    function mintCommunityNFT(
        address to,
        string memory name,
        MemberTier tier,
        uint256 periodJoined
    ) external returns (uint256) {
        // Allow Founder to assign any tier
        bool isCurrentSenderFounder = isFounder(_msgSender());
        
        if (isCurrentSenderFounder) {
            // Founder can assign any tier
            require(
                tier != MemberTier.Founder,
                "Founder tier can only be assigned through mintFounderNFT"
            );
        } else {
            // Regular leaders can only assign up to Leader tier, not higher
            require(
                isCoLeaderOrLeader(_msgSender()) || owner() == _msgSender(),
                "Only Founder, Co-Leaders, Leaders, or Owner can mint community NFTs with specified tier"
            );
            
            // Prevent minting Leader or Co-Leader tiers by lower-tier members
            require(
                tier != MemberTier.Leader && tier != MemberTier.CoLeader,
                "Leaders and Co-Leaders can only be assigned by Founder, existing leaders, or contract owner"
            );
        }
        
        uint256 tokenId = _tokenIdCounter;
        _tokenIdCounter++;
        
        _safeMint(to, tokenId);
        
        communityMembers[tokenId] = CommunityMember({
            name: name,
            tier: tier,
            dateJoined: block.timestamp,
            periodJoined: periodJoined,
            isActive: true,
            tokenId: tokenId
        });
        
        memberToTokenId[to] = tokenId;
        tokenToMemberAddress[tokenId] = to;
        
        emit MemberAdded(tokenId, to, name, tier);
        
        return tokenId;
    }
    
    /**
     * @dev Updates a member's tier
     * Only callable by Co-Leader or Leader tier members
     */
    function updateMemberTier(uint256 tokenId, MemberTier newTier) external {
        require(
            isCoLeaderOrLeader(_msgSender()) || owner() == _msgSender(),
            "Only Co-Leaders, Leaders, or Owner can update member tier"
        );
        
        require(communityMembers[tokenId].isActive, "Member is not active");
        
        communityMembers[tokenId].tier = newTier;
        
        emit MemberTierUpdated(tokenId, newTier);
    }
    
    /**
     * @dev Burns a community NFT badge
     * Only callable by Co-Leader or Leader tier members
     */
    function burnCommunityNFT(uint256 tokenId) external {
        require(
            isCoLeaderOrLeader(_msgSender()) || owner() == _msgSender(),
            "Only Co-Leaders, Leaders, or Owner can burn community NFTs"
        );
        
        require(communityMembers[tokenId].isActive, "Member is not active");
        
        address tokenOwner = ownerOf(tokenId);
        
        // Delete member data
        delete communityMembers[tokenId];
        delete memberToTokenId[tokenOwner];
        delete tokenToMemberAddress[tokenId];
        
        _burn(tokenId);
        
        emit MemberRemoved(tokenId, communityMembers[tokenId].name);
    }
    
    /**
     * @dev Checks if an address has Founder tier
     */
    function isFounder(address addr) public view returns (bool) {
        uint256 tokenId = memberToTokenId[addr];
        CommunityMember memory member = communityMembers[tokenId];
        return (member.tier == MemberTier.Founder) && member.isActive;
    }
    
    /**
     * @dev Checks if an address has Co-Leader or Leader tier
     */
    function isCoLeaderOrLeader(address addr) public view returns (bool) {
        uint256 tokenId = memberToTokenId[addr];
        CommunityMember memory member = communityMembers[tokenId];
        return (member.tier == MemberTier.CoLeader || member.tier == MemberTier.Leader) && member.isActive;
    }
    
    /**
     * @dev Checks if an address has Leader or higher tier (Leader or Founder)
     */
    function isLeaderOrHigher(address addr) public view returns (bool) {
        uint256 tokenId = memberToTokenId[addr];
        CommunityMember memory member = communityMembers[tokenId];
        return (member.tier == MemberTier.Leader || member.tier == MemberTier.Founder) && member.isActive;
    }
    
    /**
     * @dev Checks if an address has Leader tier
     */
    function isLeader(address addr) public view returns (bool) {
        uint256 tokenId = memberToTokenId[addr];
        CommunityMember memory member = communityMembers[tokenId];
        return (member.tier == MemberTier.Leader) && member.isActive;
    }
    
    /**
     * @dev Returns member information
     */
    function getMemberInfo(uint256 tokenId) external view returns (
        string memory name,
        MemberTier tier,
        uint256 dateJoined,
        uint256 periodJoined,
        bool isActive,
        address walletAddress
    ) {
        CommunityMember memory member = communityMembers[tokenId];
        address walletAddr = tokenToMemberAddress[tokenId];
        return (
            member.name,
            member.tier,
            member.dateJoined,
            member.periodJoined,
            member.isActive,
            walletAddr
        );
    }
    
    /**
     * @dev Returns member tier
     */
    function getMemberTier(uint256 tokenId) external view returns (MemberTier) {
        return communityMembers[tokenId].tier;
    }
    
    /**
     * @dev Returns member name
     */
    function getMemberName(uint256 tokenId) external view returns (string memory) {
        return communityMembers[tokenId].name;
    }
    
    /**
     * @dev Sets token URI for a specific NFT
     * Only callable by the token owner, Co-Leader, Leader, or contract owner
     */
    function setTokenURI(uint256 tokenId, string memory _tokenURI) external {
        require(
            _isApprovedOrOwner(_msgSender(), tokenId) || 
            isCoLeaderOrLeader(_msgSender()) || 
            owner() == _msgSender(),
            "Not authorized to set token URI"
        );
        _setTokenURI(tokenId, _tokenURI);
    }
    
    function _burn(uint256 tokenId) internal override(ERC721, ERC721URIStorage) {
        super._burn(tokenId);
    }
    
    function tokenURI(uint256 tokenId) public view override(ERC721, ERC721URIStorage) returns (string memory) {
        return super.tokenURI(tokenId);
    }
    
    function supportsInterface(bytes4 interfaceId) public view override(ERC721, ERC721URIStorage) returns (bool) {
        return super.supportsInterface(interfaceId);
    }
}