package com.example.mydscumi.data.sync

import android.util.Log
import com.example.mydscumi.data.models.CommunityTier
import com.example.mydscumi.data.models.DigitalIdentity
import com.example.mydscumi.data.models.Identity
import com.example.mydscumi.data.models.VerificationResult
import com.example.mydscumi.data.repository.IdentityRepository
import com.example.mydscumi.data.zkp.ZKPService
import com.example.mydscumi.data.zkp.ZKPProof

/**
 * Service to handle cross-device identity recognition and synchronization
 * This service allows users to verify their identity on different devices
 * using the same blockchain-based identity
 */
class CrossDeviceSyncService(
    private val repository: IdentityRepository
) {
    
    private val zkpService = ZKPService()
    
    companion object {
        private const val TAG = "CrossDeviceSyncService"
    }
    
    /**
     * Verifies identity across devices using the blockchain-stored information
     * and ZKP verification. This method allows users to prove they are the same
     * person who originally registered the identity, even on a different device
     * where biometric templates may differ.
     */
    suspend fun verifyIdentityOnNewDevice(
        walletAddress: String,
        biometricData: String
    ): Result<VerificationResult> {
        return try {
            Log.d(TAG, "Verifying identity on new device for wallet: $walletAddress")
            
            // First, get the identity details from the blockchain
            val identityResult = repository.getIdentity(walletAddress)
            
            if (!identityResult.isValid) {
                return Result.failure(Exception("Could not retrieve identity from blockchain: ${identityResult.message}"))
            }
            
            val storedIdentity = identityResult.identity
            if (storedIdentity == null) {
                return Result.success(
                    VerificationResult(
                        isValid = false,
                        message = "No identity found for this wallet address"
                    )
                )
            }
            
            // Create biometric hash from provided data on the new device
            val providedBiometricHash = hashBiometricData(biometricData)
            
            // Extract ZKP components from stored proof
            val zkpComponents = storedIdentity.zkpProof?.split("|")
            if (zkpComponents == null || zkpComponents.size != 3) {
                return Result.success(
                    VerificationResult(
                        isValid = false,
                        message = "Invalid ZKP proof in stored identity"
                    )
                )
            }
            
            // For cross-device recognition, we use the original commitment, challenge and response
            // but verify that the user on the new device can still generate a valid ZKP
            // This allows different biometric templates while maintaining security
            
            // The key insight is that each time a user enrolls on a new device, 
            // they'll generate new biometric templates, but they still possess
            // the same underlying biological characteristics
            
            // Instead of comparing hashes directly (which won't work across devices),
            // we verify the ZKP proof that demonstrates knowledge of the original secret
            val originalCommitment = zkpComponents[0]
            val originalChallenge = zkpComponents[1]
            val originalResponse = zkpComponents[2]
            
            // Validate that the stored ZKP components are valid
            if (originalCommitment.isEmpty() || originalChallenge.isEmpty() || originalResponse.isEmpty()) {
                return Result.success(
                    VerificationResult(
                        isValid = false,
                        message = "Invalid ZKP proof components"
                    )
                )
            }
            
            // For true cross-device recognition, we implement a challenge-based approach:
            // 1. The system generates a new challenge
            // 2. The user proves they have the same underlying biometric secret
            // 3. This creates a new ZKP that can be verified against the original identity

            val newZkpProof = zkpService.generateZKP(
                providedBiometricHash,
                walletAddress
            )
            
            // Verify the new ZKP proof against the original identity
            val isZkpValid = zkpService.verifyCrossDeviceZKP(
                newZkpProof,
                storedIdentity.fingerprintHash,
                walletAddress
            )
            
            if (isZkpValid) {
                // Store the updated identity with the new ZKP proof to enable 
                // recognition on this device going forward
                val updatedIdentity = storedIdentity.copy(
                    zkpProof = "${newZkpProof.commitment}|${newZkpProof.challenge}|${newZkpProof.response}"
                )
                
                // Convert from blockchain Identity to app DigitalIdentity
                // storedIdentity is already DigitalIdentity from repository.getIdentity
                
                Result.success(
                    VerificationResult(
                        isValid = true,
                        identity = updatedIdentity,
                        message = "Identity verified successfully - cross-device recognition confirmed"
                    )
                )
            } else {
                Result.success(
                    VerificationResult(
                        isValid = false,
                        message = "Cross-device verification failed - unable to prove identity across devices"
                    )
                )
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error verifying identity on new device", e)
            Result.failure(e)
        }
    }
    
    /**
     * Retrieves identity information for cross-device sync
     */
    suspend fun getIdentityForSync(walletAddress: String): Result<SyncIdentityInfo> {
        return try {
            val result = repository.getIdentity(walletAddress)
            
            if (result.isValid) {
                val identity = result.identity
                if (identity != null) {
                    Result.success(
                        SyncIdentityInfo(
                            walletAddress = identity.walletAddress,
                            fingerprintHash = identity.fingerprintHash,
                            registrationDate = java.math.BigInteger.valueOf(identity.registrationDate),
                            zkpProof = identity.zkpProof
                        )
                    )
                } else {
                    Result.failure(Exception("Identity not found"))
                }
            } else {
                Result.failure(Exception(result.message ?: "Failed to get identity"))
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error getting identity for sync", e)
            Result.failure(e)
        }
    }
    
    /**
     * Validates if the provided biometric data matches the identity
     * without revealing the original biometric data
     */
    fun validateBiometricForSync(
        providedBiometricHash: String,
        storedIdentity: SyncIdentityInfo
    ): Boolean {
        // In a real ZKP system, this would involve cryptographic verification
        // that the user possesses the same biometric data without revealing it
        // For our implementation, we'll use a simplified approach with ZKP
        
        try {
            val zkpComponents = storedIdentity.zkpProof?.split("|")
            if (zkpComponents == null || zkpComponents.size != 3) {
                return false
            }
            
            val storedZkpProof = ZKPProof(
                commitment = zkpComponents[0],
                challenge = zkpComponents[1],
                response = zkpComponents[2]
            )
            
            // Verify the ZKP proof with the provided biometric data
            return zkpService.verifyZKP(storedZkpProof, storedIdentity.walletAddress, providedBiometricHash)
        } catch (e: Exception) {
            Log.e(TAG, "Error validating biometric for sync", e)
            return false
        }
    }
    
    private fun hashBiometricData(biometricData: String): String {
        val digest = java.security.MessageDigest.getInstance("SHA-256")
        val hashBytes = digest.digest(biometricData.toByteArray())
        return hashBytes.joinToString("") { "%02x".format(it) }
    }
}

/**
 * Data class for identity information used in cross-device sync
 */
data class SyncIdentityInfo(
    val walletAddress: String,
    val fingerprintHash: String,
    val registrationDate: java.math.BigInteger,
    val zkpProof: String? = null
)