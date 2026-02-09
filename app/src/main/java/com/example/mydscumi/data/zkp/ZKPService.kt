package com.example.mydscumi.data.zkp

import android.util.Log
import java.security.MessageDigest

/**
 * ZKP Service using Plonky3 STARK proofs for proof of personhood.
 * 
 * This service provides zero-knowledge proof generation and verification
 * for proving identity ownership without revealing biometric data.
 * 
 * The proof demonstrates: "I know a biometric that, combined with my wallet address,
 * produces this commitment, without revealing the biometric data."
 * 
 * IMPORTANT: This uses real Plonky3 cryptography - no simulations or mocks.
 */
class ZKPService {

    companion object {
        private const val TAG = "ZKPService"
    }
    
    init {
        // Verify Plonky3 native library is available
        if (!Plonky3Bridge.isNativeAvailable()) {
            Log.e(TAG, "WARNING: Plonky3 native library not loaded!")
            Log.e(TAG, "Build the native library: cd plonky3_prover && ./build.sh build")
        }
    }

    /**
     * Generates a Plonky3 STARK proof for proof of personhood.
     * 
     * This creates a zero-knowledge proof that proves:
     * - The user knows the biometric data
     * - The biometric + wallet produces a specific commitment
     * - Without revealing the actual biometric data
     * 
     * @param biometricHash SHA-256 hash of the biometric data (hex string)
     * @param walletAddress User's Ethereum wallet address
     * @return ZKPProof containing commitment, challenge, and response
     * @throws IllegalStateException if Plonky3 native library is not loaded
     */
    fun generateZKP(biometricHash: String, walletAddress: String): ZKPProof {
        Log.d(TAG, "Generating Plonky3 STARK proof for wallet: $walletAddress")
        
        // Convert biometric hash to bytes
        val biometricBytes = if (biometricHash.length == 64) {
            // Already a hex string, convert to bytes
            biometricHash.hexToByteArray()
        } else {
            // Hash the input to get 32 bytes
            MessageDigest.getInstance("SHA-256")
                .digest(biometricHash.toByteArray())
        }
        
        // Generate Plonky3 proof using native library
        val proof = Plonky3Bridge.generateProof(biometricBytes, walletAddress)
        
        Log.d(TAG, "Plonky3 STARK proof generated successfully")
        return proof.toZKPProof()
    }

    /**
     * Verifies a ZKP proof using Plonky3 verification.
     * 
     * @param proof The proof to verify
     * @param walletAddress The wallet address associated with the proof
     * @param biometricHash The biometric hash that should match
     * @return true if the proof is valid
     * @throws IllegalStateException if Plonky3 native library is not loaded
     */
    fun verifyZKP(proof: ZKPProof, walletAddress: String, biometricHash: String): Boolean {
        Log.d(TAG, "Verifying Plonky3 STARK proof for wallet: $walletAddress")
        
        // Convert to Plonky3Proof format
        val plonky3Proof = Plonky3Proof.fromZKPProofString(
            "${proof.commitment}|${proof.challenge}|${proof.response}"
        ) ?: throw IllegalArgumentException("Invalid proof format")
        
        // Compute expected commitment
        val biometricBytes = if (biometricHash.length == 64) {
            biometricHash.hexToByteArray()
        } else {
            MessageDigest.getInstance("SHA-256")
                .digest(biometricHash.toByteArray())
        }
        
        val expectedCommitment = Plonky3Bridge.generateCommitment(biometricBytes, walletAddress)
        
        // Verify using Plonky3
        val isValid = Plonky3Bridge.verifyProof(plonky3Proof, expectedCommitment)
        
        Log.d(TAG, "Plonky3 verification result: $isValid")
        return isValid
    }

    /**
     * Verifies a cross-device ZKP proof.
     * 
     * This is used when verifying identity on a different device
     * than the one where the identity was registered.
     * 
     * @throws IllegalStateException if Plonky3 native library is not loaded
     */
    fun verifyCrossDeviceZKP(
        proof: ZKPProof,
        originalBiometricHash: String,
        walletAddress: String
    ): Boolean {
        Log.d(TAG, "Verifying cross-device Plonky3 proof for wallet: $walletAddress")
        return verifyZKP(proof, walletAddress, originalBiometricHash)
    }
    
    /**
     * Generates a commitment for the given biometric and wallet.
     * This can be used to check if a proof matches expected values.
     * 
     * @throws IllegalStateException if Plonky3 native library is not loaded
     */
    fun generateCommitment(biometricHash: String, walletAddress: String): String {
        val biometricBytes = if (biometricHash.length == 64) {
            biometricHash.hexToByteArray()
        } else {
            MessageDigest.getInstance("SHA-256")
                .digest(biometricHash.toByteArray())
        }
        
        val commitment = Plonky3Bridge.generateCommitment(biometricBytes, walletAddress)
        return commitment.toHexString()
    }
    
    /**
     * Check if the Plonky3 native library is ready
     */
    fun isReady(): Boolean = Plonky3Bridge.isNativeAvailable()
}

/**
 * Data class to represent a ZKP proof with commitment, challenge, and response
 */
data class ZKPProof(
    val commitment: String,
    val challenge: String,
    val response: String
) {
    /**
     * Serialize to string for blockchain storage
     */
    fun toStorageString(): String = "$commitment|$challenge|$response"
    
    companion object {
        /**
         * Parse from storage string
         */
        fun fromStorageString(str: String): ZKPProof? {
            val parts = str.split("|")
            return if (parts.size >= 3) {
                ZKPProof(parts[0], parts[1], parts[2])
            } else {
                null
            }
        }
    }
}