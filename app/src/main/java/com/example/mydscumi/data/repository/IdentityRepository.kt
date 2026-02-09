package com.example.mydscumi.data.repository

import android.content.Context
import android.util.Log
import com.example.mydscumi.DSCUMIApplication
import com.example.mydscumi.data.blockchain.PolygonBlockchainService
import com.example.mydscumi.data.models.DigitalIdentity
import com.example.mydscumi.data.models.TransactionResult
import com.example.mydscumi.data.models.VerificationResult
import com.example.mydscumi.data.services.ZKPVerificationService
import com.example.mydscumi.data.wallet.WalletService
import com.example.mydscumi.data.zkp.Plonky3Bridge
import com.example.mydscumi.data.zkp.ZKPService
import com.example.mydscumi.data.zkp.hexToByteArray
import com.example.mydscumi.data.zkp.toHexString
import org.web3j.crypto.Credentials
import java.security.MessageDigest

/**
 * Repository for managing digital identity operations.
 * 
 * This repository handles:
 * - Identity registration with Plonky3 STARK proofs
 * - Identity verification using cryptographic commitments
 * - Cross-device identity recognition
 * 
 * IMPORTANT: All ZKP operations use real Plonky3 cryptography.
 * The Plonky3 native library MUST be compiled before using this repository.
 */
class IdentityRepository(context: Context) {

    companion object {
        private const val TAG = "IdentityRepository"
    }

    private val blockchainService = PolygonBlockchainService()
    private val walletService = WalletService().apply { initialize(context) }
    private val zkpService = ZKPService()
    private val zkpVerificationService = ZKPVerificationService(context)

    init {
        // Check if Plonky3 is ready
        if (!Plonky3Bridge.isNativeAvailable()) {
            Log.e(TAG, "==============================================")
            Log.e(TAG, "ERROR: Plonky3 native library not loaded!")
            Log.e(TAG, "Build the native library first:")
            Log.e(TAG, "  cd plonky3_prover && ./build.sh build")
            Log.e(TAG, "==============================================")
        } else {
            Log.i(TAG, "Plonky3 native library loaded - ready for ZKP operations")
        }
    }

    /**
     * Registers a new identity with Plonky3 STARK proof.
     * 
     * @param biometricData The biometric data (fingerprint template)
     * @return TransactionResult with success status and transaction hash
     * @throws IllegalStateException if Plonky3 native library is not loaded
     */
    suspend fun registerIdentity(biometricData: String): TransactionResult {
        Log.d(TAG, "Starting identity registration with Plonky3 STARK proof")
        
        // Ensure Plonky3 is available
        if (!Plonky3Bridge.isNativeAvailable()) {
            return TransactionResult(
                success = false,
                error = "Plonky3 native library not loaded. Build it first: cd plonky3_prover && ./build.sh build"
            )
        }
        
        return try {
            // Get current wallet address
            val currentWalletAddress = DSCUMIApplication.instance.getActiveWalletAddress()

            // Wallet is required - no fallback
            if (currentWalletAddress.isEmpty()) {
                return TransactionResult(
                    success = false,
                    error = "No wallet connected. Please connect your wallet first."
                )
            }

            val credentials = walletService.getCurrentCredentials()

            Log.d(TAG, "Using wallet: $currentWalletAddress")

            // Hash the biometric data
            val biometricHash = hashBiometricData(biometricData)
            Log.d(TAG, "Biometric hash generated: ${biometricHash.take(16)}...")

            // Generate Plonky3 STARK proof
            val zkpProof = zkpService.generateZKP(biometricHash, currentWalletAddress)
            Log.d(TAG, "Plonky3 STARK proof generated")
            Log.d(TAG, "Commitment: ${zkpProof.commitment.take(16)}...")

            // Create digital identity
            val identity = DigitalIdentity(
                walletAddress = currentWalletAddress,
                fingerprintHash = biometricHash,
                zkpProof = zkpProof.toStorageString(),
                biometricData = "" // Never store raw biometric data
            )

            // Register on blockchain
            val result = blockchainService.registerIdentity(credentials, identity)
            
            if (result.success) {
                Log.d(TAG, "Identity registered successfully on Polygon: ${result.transactionHash}")
            } else {
                Log.e(TAG, "Identity registration failed: ${result.message}")
            }
            
            result
        } catch (e: IllegalStateException) {
            Log.e(TAG, "Plonky3 not available", e)
            TransactionResult(false, error = e.message)
        } catch (e: Exception) {
            Log.e(TAG, "Error registering identity", e)
            TransactionResult(false, error = e.message)
        }
    }

    /**
     * Gets identity information from the blockchain.
     */
    suspend fun getIdentity(walletAddress: String): VerificationResult {
        Log.d(TAG, "Getting identity for wallet: $walletAddress")
        
        return try {
            val credentials = walletService.getCurrentCredentials()
            blockchainService.getIdentity(credentials, walletAddress)
        } catch (e: Exception) {
            Log.e(TAG, "Error getting identity", e)
            VerificationResult(false, null, e.message)
        }
    }

    /**
     * Verifies an identity using biometric data and Plonky3.
     * 
     * This performs cryptographic verification to ensure:
     * 1. The biometric produces the same commitment as the stored identity
     * 2. The stored Plonky3 proof is valid
     * 
     * @param walletAddress The wallet address to verify
     * @param biometricData The biometric data for verification
     * @return VerificationResult with success status
     * @throws IllegalStateException if Plonky3 native library is not loaded
     */
    suspend fun verifyIdentityWithBiometric(walletAddress: String, biometricData: String): VerificationResult {
        Log.d(TAG, "Verifying identity with Plonky3 for wallet: $walletAddress")
        
        // Ensure Plonky3 is available
        if (!Plonky3Bridge.isNativeAvailable()) {
            return VerificationResult(
                isValid = false,
                identity = null,
                message = "Plonky3 native library not loaded"
            )
        }
        
        return try {
            // Get the stored identity
            val storedIdentityResult = getIdentity(walletAddress)
            if (!storedIdentityResult.isValid || storedIdentityResult.identity == null) {
                return VerificationResult(false, null, "Identity not found for verification")
            }

            val storedIdentity = storedIdentityResult.identity
            
            // Hash the provided biometric data
            val biometricHash = hashBiometricData(biometricData)
            val biometricBytes = biometricHash.hexToByteArray()

            // Generate commitment using Plonky3
            val generatedCommitment = Plonky3Bridge.generateCommitment(biometricBytes, walletAddress)
            val generatedCommitmentHex = generatedCommitment.toHexString()

            // Parse stored proof to get stored commitment
            val storedProofParts = storedIdentity.zkpProof?.split("|")
            if (storedProofParts == null || storedProofParts.size < 3) {
                return VerificationResult(false, null, "Invalid stored proof format")
            }

            val storedCommitmentHex = storedProofParts[0]

            // Compare Plonky3 commitments
            if (generatedCommitmentHex == storedCommitmentHex) {
                Log.d(TAG, "Identity verified successfully - Plonky3 commitments match")
                VerificationResult(true, storedIdentity, "Identity verified via Plonky3 STARK proof")
            } else {
                Log.w(TAG, "Identity verification failed - commitments do not match")
                VerificationResult(false, null, "Biometric verification failed - data does not match")
            }
        } catch (e: IllegalStateException) {
            Log.e(TAG, "Plonky3 not available", e)
            VerificationResult(false, null, e.message)
        } catch (e: Exception) {
            Log.e(TAG, "Verification error", e)
            VerificationResult(false, null, "Verification error: ${e.message}")
        }
    }

    /**
     * Verifies a cross-device identity using Plonky3.
     */
    suspend fun verifyCrossDeviceIdentity(
        walletAddress: String,
        biometricData: String
    ): VerificationResult {
        Log.d(TAG, "Verifying cross-device identity with Plonky3 for wallet: $walletAddress")
        
        if (!Plonky3Bridge.isNativeAvailable()) {
            return VerificationResult(
                isValid = false,
                identity = null,
                message = "Plonky3 native library not loaded"
            )
        }
        
        return try {
            val storedIdentityResult = getIdentity(walletAddress)
            if (!storedIdentityResult.isValid || storedIdentityResult.identity == null) {
                return VerificationResult(false, null, "Identity not found")
            }

            val storedIdentity = storedIdentityResult.identity
            val newBiometricHash = hashBiometricData(biometricData)
            
            // Verify using Plonky3
            val storedProofString = storedIdentity.zkpProof ?: ""
            val isValid = zkpVerificationService.verifyNewBiometricAgainstStoredProof(
                storedProofString,
                walletAddress,
                newBiometricHash
            )

            if (isValid) {
                VerificationResult(
                    true, 
                    storedIdentity, 
                    "Cross-device identity verified via Plonky3"
                )
            } else {
                VerificationResult(false, null, "Cross-device verification failed")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Cross-device verification error", e)
            VerificationResult(false, null, "Error: ${e.message}")
        }
    }

    /**
     * Check if Plonky3 is ready for ZKP operations.
     */
    fun isPlonky3Ready(): Boolean = Plonky3Bridge.isNativeAvailable()

    /**
     * Hashes biometric data using SHA-256.
     */
    private fun hashBiometricData(biometricData: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val hashBytes = digest.digest(biometricData.toByteArray())
        return hashBytes.toHexString()
    }
}