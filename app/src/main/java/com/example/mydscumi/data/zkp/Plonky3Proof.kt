package com.example.mydscumi.data.zkp

import android.util.Log

/**
 * Data class representing a Plonky3 STARK proof
 * 
 * @property commitment The commitment hash (Poseidon hash of biometric + wallet + nonce)
 * @property challenge The Fiat-Shamir challenge
 * @property response The proof response
 * @property proofBytes The full serialized STARK proof for on-chain verification
 */
data class Plonky3Proof(
    val commitment: ByteArray,
    val challenge: ByteArray,
    val response: ByteArray,
    val proofBytes: ByteArray
) {
    /**
     * Convert commitment to hex string for blockchain storage
     */
    fun commitmentHex(): String = commitment.toHexString()
    
    /**
     * Convert challenge to hex string
     */
    fun challengeHex(): String = challenge.toHexString()
    
    /**
     * Convert response to hex string
     */
    fun responseHex(): String = response.toHexString()
    
    /**
     * Convert full proof to hex string for on-chain submission
     */
    fun proofHex(): String = proofBytes.toHexString()
    
    /**
     * Serialize to string format for ZKPProof compatibility
     * Format: commitment|challenge|response
     */
    fun toZKPProofString(): String {
        return "${commitmentHex()}|${challengeHex()}|${responseHex()}"
    }
    
    /**
     * Convert to legacy ZKPProof format for backwards compatibility
     */
    fun toZKPProof(): ZKPProof {
        return ZKPProof(
            commitment = commitmentHex(),
            challenge = challengeHex(),
            response = responseHex()
        )
    }
    
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as Plonky3Proof

        if (!commitment.contentEquals(other.commitment)) return false
        if (!challenge.contentEquals(other.challenge)) return false
        if (!response.contentEquals(other.response)) return false
        if (!proofBytes.contentEquals(other.proofBytes)) return false

        return true
    }

    override fun hashCode(): Int {
        var result = commitment.contentHashCode()
        result = 31 * result + challenge.contentHashCode()
        result = 31 * result + response.contentHashCode()
        result = 31 * result + proofBytes.contentHashCode()
        return result
    }
    
    companion object {
        private const val TAG = "Plonky3Proof"
        
        /**
         * Parse from legacy ZKPProof string format
         */
        fun fromZKPProofString(proofString: String): Plonky3Proof? {
            return try {
                val parts = proofString.split("|")
                if (parts.size >= 3) {
                    Plonky3Proof(
                        commitment = parts[0].hexToByteArray(),
                        challenge = parts[1].hexToByteArray(),
                        response = parts[2].hexToByteArray(),
                        proofBytes = if (parts.size > 3) parts[3].hexToByteArray() else ByteArray(0)
                    )
                } else {
                    null
                }
            } catch (e: Exception) {
                Log.e(TAG, "Failed to parse Plonky3Proof from string", e)
                null
            }
        }
    }
}

/**
 * Extension function to convert ByteArray to hex string
 */
fun ByteArray.toHexString(): String = joinToString("") { "%02x".format(it) }

/**
 * Extension function to convert hex string to ByteArray
 */
fun String.hexToByteArray(): ByteArray {
    check(length % 2 == 0) { "Hex string must have even length" }
    return chunked(2)
        .map { it.toInt(16).toByte() }
        .toByteArray()
}
