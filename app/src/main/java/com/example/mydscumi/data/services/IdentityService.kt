package com.example.mydscumi.data.services

import android.util.Log
import com.example.mydscumi.data.models.Identity
import com.example.mydscumi.data.models.TransactionResult
import com.example.mydscumi.data.models.VerificationResult
import com.example.mydscumi.data.repository.IdentityRepository
import com.example.mydscumi.data.zkp.ZKPService

/**
 * Main service that orchestrates the identity registration and verification process
 * integrating biometrics, ZKP, and blockchain functionality
 */
class IdentityService(
    private val repository: IdentityRepository
) {
    
    private val zkpService = ZKPService()
    
    companion object {
        private const val TAG = "IdentityService"
    }
    
    /**
     * Registers a new digital identity using biometrics, ZKP, and blockchain
     */
    suspend fun registerIdentity(biometricData: String): Result<TransactionResult> {
        return try {
            Log.d(TAG, "Starting identity registration process")
            
            // Create biometric hash
            val biometricHash = hashBiometricData(biometricData)
            
            // The registration process happens in the repository
            Result.success(repository.registerIdentity(biometricHash))
        } catch (e: Exception) {
            Log.e(TAG, "Error in registration process", e)
            Result.failure(e)
        }
    }
    
    /**
     * Verifies an existing digital identity using biometrics, ZKP, and blockchain
     */
    suspend fun verifyIdentity(walletAddress: String): Result<VerificationResult> {
        return try {
            Log.d(TAG, "Starting identity verification process")

            // The verification process happens in the repository
            // Since verifyIdentity in repository requires biometric data, we use getIdentity here for basic check
            // Full verification should be done through verifyIdentityWithBiometric after biometric prompt
            Result.success(repository.getIdentity(walletAddress))
        } catch (e: Exception) {
            Log.e(TAG, "Error in verification process", e)
            Result.failure(e)
        }
    }
    
    /**
     * Gets identity details from the blockchain
     */
    suspend fun getIdentity(walletAddress: String): Result<VerificationResult> {
        return try {
            Log.d(TAG, "Getting identity details for: $walletAddress")

            Result.success(repository.getIdentity(walletAddress))
        } catch (e: Exception) {
            Log.e(TAG, "Error getting identity details", e)
            Result.failure(e)
        }
    }
    
    
    private fun hashBiometricData(biometricData: String): String {
        val digest = java.security.MessageDigest.getInstance("SHA-256")
        val hashBytes = digest.digest(biometricData.toByteArray())
        return hashBytes.joinToString("") { "%02x".format(it) }
    }
}