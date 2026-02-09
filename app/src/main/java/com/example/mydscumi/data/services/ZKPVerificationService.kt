package com.example.mydscumi.data.services

import android.content.Context
import android.util.Log
import com.example.mydscumi.data.zkp.Plonky3Bridge
import com.example.mydscumi.data.zkp.Plonky3Proof
import com.example.mydscumi.data.zkp.ZKPProof
import com.example.mydscumi.data.zkp.ZKPService
import com.example.mydscumi.data.zkp.hexToByteArray
import com.example.mydscumi.data.zkp.toHexString
import java.security.MessageDigest

/**
 * Service to handle ZKP verification for biometric authentication.
 * 
 * This service uses Plonky3 STARK proofs for cryptographic verification
 * of identity without revealing biometric data.
 * 
 * IMPORTANT: This uses real Plonky3 cryptography - no simulations or mocks.
 */
class ZKPVerificationService(private val context: Context) {
    
    companion object {
        private const val TAG = "ZKPVerificationService"
    }
    
    private val zkpService = ZKPService()

    /**
     * Verifies a ZKP proof against stored identity data.
     * 
     * This performs cryptographic verification using Plonky3 to ensure:
     * 1. The proof was generated with the correct biometric
     * 2. The proof hasn't been tampered with
     * 3. The proof matches the expected wallet address
     * 
     * @param storedProof The ZKP proof that was stored during registration
     * @param walletAddress The wallet address to verify
     * @param storedBiometricHash The biometric hash stored during registration
     * @param providedBiometricHash The biometric hash provided during verification
     * @return true if verification succeeds
     * @throws IllegalStateException if Plonky3 native library is not loaded
     */
    fun verifyZKPFromStoredProof(
        storedProof: ZKPProof,
        walletAddress: String,
        storedBiometricHash: String,
        providedBiometricHash: String
    ): Boolean {
        Log.d(TAG, "Verifying ZKP proof for wallet: $walletAddress")
        
        // Step 1: Generate commitments using Plonky3
        val storedCommitment = zkpService.generateCommitment(storedBiometricHash, walletAddress)
        val providedCommitment = zkpService.generateCommitment(providedBiometricHash, walletAddress)
        
        // Step 2: Compare commitments
        if (storedCommitment != providedCommitment) {
            Log.w(TAG, "Commitment mismatch: biometrics don't match")
            return false
        }
        
        // Step 3: Verify the stored proof is valid using Plonky3
        val proofValid = zkpService.verifyZKP(storedProof, walletAddress, storedBiometricHash)
        
        if (!proofValid) {
            Log.w(TAG, "Plonky3 proof verification failed")
            return false
        }
        
        Log.d(TAG, "ZKP verification successful using Plonky3")
        return true
    }
    
    /**
     * Verifies a new biometric against a stored proof using Plonky3.
     * 
     * @param storedProofString The stored proof in string format (commitment|challenge|response)
     * @param walletAddress The wallet address
     * @param providedBiometricHash The newly provided biometric hash
     * @return true if the new biometric matches the stored identity
     * @throws IllegalStateException if Plonky3 native library is not loaded
     */
    fun verifyNewBiometricAgainstStoredProof(
        storedProofString: String,
        walletAddress: String,
        providedBiometricHash: String
    ): Boolean {
        Log.d(TAG, "Verifying new biometric against stored proof for wallet: $walletAddress")
        
        // Parse the stored proof
        val parts = storedProofString.split("|")
        if (parts.size < 3) {
            Log.e(TAG, "Invalid stored proof format")
            return false
        }
        
        val storedCommitmentHex = parts[0]
        
        // Convert biometric to bytes
        val biometricBytes = if (providedBiometricHash.length == 64) {
            providedBiometricHash.hexToByteArray()
        } else {
            MessageDigest.getInstance("SHA-256")
                .digest(providedBiometricHash.toByteArray())
        }
        
        // Generate commitment for the provided biometric using Plonky3
        val generatedCommitment = Plonky3Bridge.generateCommitment(biometricBytes, walletAddress)
        val generatedCommitmentHex = generatedCommitment.toHexString()
        
        // Compare with stored commitment
        if (generatedCommitmentHex == storedCommitmentHex) {
            Log.d(TAG, "Biometric verification successful - Plonky3 commitments match")
            return true
        } else {
            Log.w(TAG, "Biometric verification failed - commitments don't match")
            return false
        }
    }
    
    /**
     * Generates a new Plonky3 proof for the provided biometric data.
     * 
     * @param biometricHash The biometric hash to generate proof for
     * @param walletAddress The wallet address
     * @return The generated ZKPProof
     * @throws IllegalStateException if Plonky3 native library is not loaded
     */
    fun generateNewProof(biometricHash: String, walletAddress: String): ZKPProof {
        Log.d(TAG, "Generating new Plonky3 proof for wallet: $walletAddress")
        return zkpService.generateZKP(biometricHash, walletAddress)
    }
    
    /**
     * Verifies a cross-device identity proof using Plonky3.
     * 
     * @param storedProof The proof stored on-chain
     * @param storedBiometricHash The biometric hash stored on-chain
     * @param walletAddress The wallet address
     * @param newBiometricHash The biometric from the new device
     * @return true if the identity is verified across devices
     * @throws IllegalStateException if Plonky3 native library is not loaded
     */
    fun verifyCrossDeviceIdentity(
        storedProof: ZKPProof,
        storedBiometricHash: String,
        walletAddress: String,
        newBiometricHash: String
    ): Boolean {
        Log.d(TAG, "Verifying cross-device identity using Plonky3 for wallet: $walletAddress")
        
        // Generate commitments using Plonky3
        val storedCommitment = zkpService.generateCommitment(storedBiometricHash, walletAddress)
        val newCommitment = zkpService.generateCommitment(newBiometricHash, walletAddress)
        
        if (storedCommitment != newCommitment) {
            Log.w(TAG, "Cross-device verification failed: biometrics don't match")
            return false
        }
        
        // Verify the stored proof using Plonky3
        return zkpService.verifyCrossDeviceZKP(storedProof, storedBiometricHash, walletAddress)
    }
    
    /**
     * Check if Plonky3 native library is available and ready.
     */
    fun isPlonky3Ready(): Boolean {
        return Plonky3Bridge.isNativeAvailable()
    }
}