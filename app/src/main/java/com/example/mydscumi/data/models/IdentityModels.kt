package com.example.mydscumi.data.models

import java.math.BigInteger

/**
 * Represents a digital identity in the DSCUMI system.
 * 
 * Important privacy note: This model does NOT store raw biometric data.
 * The biometricData field is only used temporarily during local processing
 * and is never stored permanently or transmitted to any server or blockchain.
 * Only the fingerprintHash (a SHA-256 hash of biometric data) and ZKP proof
 * are used in blockchain operations to preserve user privacy.
 */
data class DigitalIdentity(
    val walletAddress: String,
    val fingerprintHash: String, // Hash of biometric data, never the raw data itself
    val biometricData: String,   // Temporary field, only used during registration process
    val zkpProof: String? = null, // Format: "commitment|challenge|response", used for verification
    val registrationDate: Long = System.currentTimeMillis(),
    val isCommunityMember: Boolean = false,
    val communityTier: CommunityTier? = null,
    val communityNftTokenId: Long? = null
)

data class Identity(
    val fingerprintHash: String,
    val zkpProof: String,
    val registrationDate: java.math.BigInteger,
    val exists: Boolean,
    val isCommunityMember: Boolean,
    val communityTier: String?,
    val walletAddress: String
)

enum class CommunityTier {
    MEMBER,
    CORE_TEAM,
    CO_LEADER,
    LEADER,
    FOUNDER
}

data class CommunityMemberInfo(
    val isMember: Boolean,
    val joinedDate: Long,
    val nftTokenId: Long,
    val isRegisteredForNFT: Boolean,
    val memberName: String? = null
)

data class TransactionResult(
    val success: Boolean,
    val transactionHash: String? = null,
    val message: String? = null,
    val error: String? = null
)

data class VerificationResult(
    val isValid: Boolean,
    val identity: DigitalIdentity? = null,  // Use DigitalIdentity, not blockchain Identity
    val message: String? = null
)