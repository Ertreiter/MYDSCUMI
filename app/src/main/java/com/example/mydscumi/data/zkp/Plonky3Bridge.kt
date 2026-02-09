package com.example.mydscumi.data.zkp

import android.util.Log

/**
 * JNI Bridge to the Plonky3 Rust native library.
 * 
 * This object provides Kotlin access to the Plonky3 STARK prover
 * for generating and verifying zero-knowledge proofs of personhood.
 * 
 * The native library must be compiled and placed in:
 * app/src/main/jniLibs/<abi>/libplonky3_prover.so
 * 
 * Supported ABIs: arm64-v8a, armeabi-v7a, x86_64, x86
 */
object Plonky3Bridge {
    
    private const val TAG = "Plonky3Bridge"
    private const val LIBRARY_NAME = "plonky3_prover"
    
    /**
     * Track whether the native library is loaded
     */
    private var isNativeLibraryLoaded = false
    private var loadError: Throwable? = null
    
    init {
        try {
            System.loadLibrary(LIBRARY_NAME)
            isNativeLibraryLoaded = true
            Log.i(TAG, "Plonky3 native library loaded successfully")
        } catch (e: UnsatisfiedLinkError) {
            loadError = e
            Log.e(TAG, "Failed to load Plonky3 native library: ${e.message}")
            // Native library is required - no fallback
        }
    }
    
    /**
     * Check if the native library is available
     */
    fun isNativeAvailable(): Boolean = isNativeLibraryLoaded
    
    /**
     * Get the load error if native library failed to load
     */
    fun getLoadError(): Throwable? = loadError
    
    /**
     * Generate a Plonky3 STARK proof for proof of personhood.
     * 
     * This proves: "I know a biometric that, combined with this wallet address,
     * produces this commitment, without revealing the biometric data."
     * 
     * @param biometricHash SHA-256 hash of the biometric data (32 bytes)
     * @param walletAddress Ethereum wallet address as string
     * @return Plonky3Proof containing commitment, challenge, response, and full proof
     * @throws IllegalStateException if native library is not loaded
     * @throws RuntimeException if proof generation fails
     */
    fun generateProof(biometricHash: ByteArray, walletAddress: String): Plonky3Proof {
        if (!isNativeLibraryLoaded) {
            throw IllegalStateException(
                "Plonky3 native library not loaded. Please build the native library first. " +
                "Run: cd plonky3_prover && ./build.sh build"
            )
        }
        
        require(biometricHash.size == 32) { 
            "Biometric hash must be 32 bytes (SHA-256), got ${biometricHash.size}" 
        }
        require(walletAddress.isNotEmpty()) { "Wallet address cannot be empty" }
        
        Log.d(TAG, "Generating Plonky3 STARK proof for wallet: $walletAddress")
        return nativeGenerateProof(biometricHash, walletAddress)
    }
    
    /**
     * Verify a Plonky3 proof.
     * 
     * @param proof The proof to verify
     * @param commitment The expected commitment
     * @return true if the proof is valid
     * @throws IllegalStateException if native library is not loaded
     */
    fun verifyProof(proof: Plonky3Proof, commitment: ByteArray): Boolean {
        if (!isNativeLibraryLoaded) {
            throw IllegalStateException(
                "Plonky3 native library not loaded. Please build the native library first."
            )
        }
        
        Log.d(TAG, "Verifying Plonky3 STARK proof")
        return nativeVerifyProof(proof, commitment)
    }
    
    /**
     * Generate a commitment from biometric and wallet.
     * 
     * @param biometricHash SHA-256 hash of the biometric data (32 bytes)
     * @param walletAddress Ethereum wallet address as string
     * @return The commitment as ByteArray (32 bytes)
     * @throws IllegalStateException if native library is not loaded
     */
    fun generateCommitment(biometricHash: ByteArray, walletAddress: String): ByteArray {
        if (!isNativeLibraryLoaded) {
            throw IllegalStateException(
                "Plonky3 native library not loaded. Please build the native library first."
            )
        }
        
        require(biometricHash.size == 32) { 
            "Biometric hash must be 32 bytes (SHA-256), got ${biometricHash.size}" 
        }
        
        Log.d(TAG, "Generating Plonky3 commitment for wallet: $walletAddress")
        return nativeGenerateCommitment(biometricHash, walletAddress)
    }
    
    // ==================== Native JNI Methods ====================
    
    /**
     * Native: Generate a Plonky3 proof
     */
    @JvmStatic
    private external fun nativeGenerateProof(biometricHash: ByteArray, walletAddress: String): Plonky3Proof
    
    /**
     * Native: Verify a Plonky3 proof
     */
    @JvmStatic
    private external fun nativeVerifyProof(proof: Plonky3Proof, commitment: ByteArray): Boolean
    
    /**
     * Native: Generate commitment hash
     */
    @JvmStatic
    private external fun nativeGenerateCommitment(biometricHash: ByteArray, walletAddress: String): ByteArray
}
