package com.example.mydscumi.data.blockchain

import android.util.Log
import com.example.mydscumi.BuildConfig
import com.example.mydscumi.data.contracts.DSCUMIIdentityWithZKP
import com.example.mydscumi.data.models.DigitalIdentity
import com.example.mydscumi.data.models.TransactionResult
import com.example.mydscumi.data.models.VerificationResult
import org.web3j.crypto.Credentials
import org.web3j.protocol.Web3j
import org.web3j.protocol.http.HttpService
import org.web3j.tx.gas.DefaultGasProvider

class PolygonBlockchainService {

    private val web3j: Web3j = Web3j.build(HttpService("https://rpc-amoy.polygon.technology/"))
    private val gasProvider = DefaultGasProvider()

    companion object {
        private const val TAG = "PolygonBlockchainService"
        // Use the ZKP-enabled identity contract
        private const val IDENTITY_CONTRACT_ADDRESS = BuildConfig.ZKP_DSCUMI_CONTRACT_ADDRESS
    }

    private fun getIdentityContract(credentials: Credentials): DSCUMIIdentityWithZKP {
        return DSCUMIIdentityWithZKP.load(IDENTITY_CONTRACT_ADDRESS, web3j, credentials, gasProvider)
    }

    suspend fun registerIdentity(credentials: Credentials, identity: DigitalIdentity): TransactionResult {
        return try {
            val contract = getIdentityContract(credentials)
            val (commitment, challenge, response) = identity.zkpProof?.split('|') ?: listOf("", "", "")

            val receipt = contract.registerIdentityWithZKP(
                identity.fingerprintHash,
                commitment,
                challenge,
                response
            ).send()

            if (receipt.isStatusOK) {
                TransactionResult(true, receipt.transactionHash, "Identity registered successfully")
            } else {
                TransactionResult(false, receipt.transactionHash, "Transaction failed: ${receipt.revertReason}")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error registering identity", e)
            TransactionResult(false, null, e.message)
        }
    }

    suspend fun getIdentity(credentials: Credentials, walletAddress: String): VerificationResult {
        return try {
            val contract = getIdentityContract(credentials)
            val (fingerprintHash, zkpProof, registrationDate, exists) = contract.getIdentity(walletAddress).send()

            if (exists) {
                val isMember = contract.isCommunityMember(walletAddress).send()
                val digitalIdentity = DigitalIdentity(
                    walletAddress = walletAddress,
                    fingerprintHash = fingerprintHash,
                    zkpProof = zkpProof,
                    registrationDate = registrationDate.toLong(),
                    biometricData = "", // This is not stored on-chain
                    isCommunityMember = isMember
                )
                VerificationResult(true, digitalIdentity, "Identity found")
            } else {
                VerificationResult(false, null, "Identity not found for wallet: $walletAddress")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error getting identity for $walletAddress", e)
            VerificationResult(false, null, e.message)
        }
    }

    suspend fun verifyIdentity(credentials: Credentials, walletAddress: String): VerificationResult {
        // For now, we can reuse getIdentity as verification usually involves checking if identity exists
        // In a more complex scenario, this might involve challenging the user to sign something
        // or verifying a ZKP proof again.
        return getIdentity(credentials, walletAddress)
    }

    suspend fun verifyIdentityWithSignature(
        credentials: Credentials,
        walletAddress: String,
        challenge: ByteArray,
        signature: ByteArray
    ): VerificationResult {
        // For MVP, we'll just verify that the identity exists
        // In a real implementation, we would verify the signature against the challenge
        return getIdentity(credentials, walletAddress)
    }
}