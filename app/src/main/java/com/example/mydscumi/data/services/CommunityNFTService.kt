package com.example.mydscumi.data.services

import android.util.Log
import com.example.mydscumi.BuildConfig
import com.example.mydscumi.DSCUMIApplication
import com.example.mydscumi.data.contracts.ContractService
import com.example.mydscumi.data.models.CommunityMemberInfo
import com.example.mydscumi.data.models.CommunityTier
import com.example.mydscumi.data.models.TransactionResult
import org.web3j.crypto.Credentials
import org.web3j.protocol.core.methods.response.TransactionReceipt
import org.web3j.tx.gas.DefaultGasProvider
import java.math.BigInteger

class CommunityNFTService {

    private val web3j = DSCUMIApplication.instance.web3j
    private val gasProvider = DefaultGasProvider()
    private val walletService = DSCUMIApplication.instance.walletService

    companion object {
        private const val TAG = "CommunityNFTService"
        private const val COMMUNITY_NFT_CONTRACT_ADDRESS = BuildConfig.DSCUMI_COMMUNITY_NFT_CONTRACT_ADDRESS
    }

    /**
     * Mints the special Founder community NFT badge (can only be done once)
     */
    suspend fun mintFounderNFT(
        credentials: Credentials,
        name: String,
        periodJoined: Long
    ): TransactionResult {
        return try {
            Log.d(TAG, "Minting Founder community NFT for: $name")
            val contract = ContractService.loadCommunityNFTContract(COMMUNITY_NFT_CONTRACT_ADDRESS, web3j, credentials, gasProvider)
            val receipt: TransactionReceipt = contract.mintFounderNFT(
                credentials.address,
                name,
                BigInteger.valueOf(periodJoined)
            ).send()

            if (receipt.transactionHash.isNotEmpty()) {
                TransactionResult(
                    success = true,
                    transactionHash = receipt.transactionHash,
                    message = "Founder NFT minted successfully for $name as Founder"
                )
            } else {
                TransactionResult(
                    success = false,
                    error = "Transaction was not successful"
                )
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error minting Founder NFT", e)
            TransactionResult(
                success = false,
                error = e.message ?: "Unknown error occurred"
            )
        }
    }

    /**
     * Mints a new community NFT badge for a member with default Member tier
     */
    suspend fun mintCommunityNFTForMember(
        name: String,
        periodJoined: Long
    ): TransactionResult {
        return try {
            Log.d(TAG, "Minting community NFT for: $name with default Member tier")
            val currentCredentials = walletService.getCurrentCredentials()
            val contract = ContractService.loadCommunityNFTContract(COMMUNITY_NFT_CONTRACT_ADDRESS, web3j, currentCredentials, gasProvider)
            val receipt: TransactionReceipt = contract.mintCommunityNFTForMember(
                name,
                BigInteger.valueOf(periodJoined)
            ).send()

            if (receipt.transactionHash.isNotEmpty()) {
                TransactionResult(
                    success = true,
                    transactionHash = receipt.transactionHash,
                    message = "Community NFT minted successfully for $name as Member"
                )
            } else {
                TransactionResult(
                    success = false,
                    error = "Transaction was not successful"
                )
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error minting community NFT", e)
            TransactionResult(
                success = false,
                error = e.message ?: "Unknown error occurred"
            )
        }
    }

    /**
     * Mints a new community NFT badge for a member with a specific tier (requires leader privileges)
     */
    suspend fun mintCommunityNFT(
        credentials: Credentials,
        name: String,
        tier: CommunityTier,
        periodJoined: Long
    ): TransactionResult {
        return try {
            Log.d(TAG, "Minting community NFT for: $name with tier: $tier")
            val contract = ContractService.loadCommunityNFTContract(COMMUNITY_NFT_CONTRACT_ADDRESS, web3j, credentials, gasProvider)
            // Solidity enum is 0-indexed: Member=0, CoreTeam=1, CoLeader=2, Leader=3, Founder=4
            val tierValue = when (tier) {
                CommunityTier.MEMBER -> BigInteger.valueOf(0)
                CommunityTier.CORE_TEAM -> BigInteger.valueOf(1)
                CommunityTier.CO_LEADER -> BigInteger.valueOf(2)
                CommunityTier.LEADER -> BigInteger.valueOf(3)
                CommunityTier.FOUNDER -> BigInteger.valueOf(4)
            }
            val receipt: TransactionReceipt = contract.mintCommunityNFT(
                credentials.address,
                name,
                tierValue,
                BigInteger.valueOf(periodJoined)
            ).send()

            if (receipt.transactionHash.isNotEmpty()) {
                TransactionResult(
                    success = true,
                    transactionHash = receipt.transactionHash,
                    message = "Community NFT minted successfully for $name as ${tier.name}"
                )
            } else {
                TransactionResult(
                    success = false,
                    error = "Transaction was not successful"
                )
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error minting community NFT", e)
            TransactionResult(
                success = false,
                error = e.message ?: "Unknown error occurred"
            )
        }
    }

    /**
     * Gets community membership information for a wallet
     */
    suspend fun getCommunityMembership(walletAddress: String): CommunityMemberInfo {
        return try {
            Log.d(TAG, "Getting community membership for wallet: $walletAddress")
            val credentials = walletService.getCurrentCredentials()
            val contract = ContractService.loadCommunityNFTContract(COMMUNITY_NFT_CONTRACT_ADDRESS, web3j, credentials, gasProvider)

            val isFounder = try {
                contract.isFounder(walletAddress).send()
            } catch (e: Exception) {
                Log.w(TAG, "Could not check founder status", e)
                false
            }

            if (isFounder) {
                val tokenId = try {
                    contract.memberToTokenId(walletAddress).send()
                } catch (e: Exception) {
                    Log.w(TAG, "Could not get token ID for founder: $walletAddress", e)
                    BigInteger.ONE
                }
                
                return CommunityMemberInfo(
                    isMember = true,
                    joinedDate = System.currentTimeMillis() - (7 * 24 * 60 * 60 * 1000L),
                    nftTokenId = tokenId.toLong(),
                    isRegisteredForNFT = true,
                    memberName = "Founder"
                )
            }

            val isCoLeaderOrLeader = try {
                contract.isCoLeaderOrLeader(walletAddress).send()
            } catch (e: Exception) {
                Log.w(TAG, "Could not check co-leader or leader status", e)
                false
            }

            if (isCoLeaderOrLeader) {
                val tokenId = try {
                    contract.memberToTokenId(walletAddress).send()
                } catch (e: Exception) {
                    Log.w(TAG, "Could not get token ID for co-leader/leader: $walletAddress", e)
                    BigInteger.ZERO
                }

                if (tokenId > BigInteger.ZERO) {
                    try {
                        val memberInfo = contract.getMemberInfo(tokenId).send()
                        val name = memberInfo.component1()
                        val dateJoined = memberInfo.component3()
                        val isActive = memberInfo.component4()

                        return CommunityMemberInfo(
                            isMember = isActive,
                            joinedDate = dateJoined.toLong(),
                            nftTokenId = tokenId.toLong(),
                            isRegisteredForNFT = isActive,
                            memberName = name
                        )
                    } catch (e: Exception) {
                        Log.e(TAG, "Error getting detailed member info for co-leader/leader", e)
                        return CommunityMemberInfo(
                            isMember = true,
                            joinedDate = System.currentTimeMillis() - (3 * 24 * 60 * 60 * 1000L),
                            nftTokenId = tokenId.toLong(),
                            isRegisteredForNFT = true
                        )
                    }
                }
            }

            val tokenId = try {
                contract.memberToTokenId(walletAddress).send()
            } catch (e: Exception) {
                Log.w(TAG, "Could not get token ID for wallet: $walletAddress", e)
                BigInteger.ZERO
            }

            if (tokenId > BigInteger.ZERO) {
                try {
                    val memberInfo = contract.getMemberInfo(tokenId).send()
                    val name = memberInfo.component1()
                    val dateJoined = memberInfo.component3()
                    val isActive = memberInfo.component4()

                    return CommunityMemberInfo(
                        isMember = isActive,
                        joinedDate = dateJoined.toLong(),
                        nftTokenId = tokenId.toLong(),
                        isRegisteredForNFT = isActive,
                        memberName = name
                    )
                } catch (e: Exception) {
                    Log.e(TAG, "Error getting detailed member info", e)
                    return CommunityMemberInfo(
                        isMember = true,
                        joinedDate = System.currentTimeMillis() - (1 * 24 * 60 * 60 * 1000L),
                        nftTokenId = tokenId.toLong(),
                        isRegisteredForNFT = true
                    )
                }
            }

            CommunityMemberInfo(
                isMember = false,
                joinedDate = 0,
                nftTokenId = 0,
                isRegisteredForNFT = false
            )
        } catch (e: Exception) {
            Log.e(TAG, "Error getting community membership", e)
            CommunityMemberInfo(
                isMember = false,
                joinedDate = 0,
                nftTokenId = 0,
                isRegisteredForNFT = false
            )
        }
    }

    /**
     * Updates a member's community tier
     */
    suspend fun updateMemberTier(
        credentials: Credentials,
        tokenId: Long,
        newTier: CommunityTier
    ): TransactionResult {
        return try {
            Log.d(TAG, "Updating member tier for token: $tokenId to: $newTier")
            val contract = ContractService.loadCommunityNFTContract(COMMUNITY_NFT_CONTRACT_ADDRESS, web3j, credentials, gasProvider)
            // Solidity enum is 0-indexed: Member=0, CoreTeam=1, CoLeader=2, Leader=3, Founder=4
            val tierValue = when (newTier) {
                CommunityTier.MEMBER -> BigInteger.valueOf(0)
                CommunityTier.CORE_TEAM -> BigInteger.valueOf(1)
                CommunityTier.CO_LEADER -> BigInteger.valueOf(2)
                CommunityTier.LEADER -> BigInteger.valueOf(3)
                CommunityTier.FOUNDER -> BigInteger.valueOf(4)
            }
            val receipt: TransactionReceipt = contract.updateMemberTier(
                BigInteger.valueOf(tokenId),
                tierValue
            ).send()

            if (receipt.transactionHash.isNotEmpty()) {
                TransactionResult(
                    success = true,
                    transactionHash = receipt.transactionHash,
                    message = "Member tier updated successfully to ${newTier.name}"
                )
            } else {
                TransactionResult(
                    success = false,
                    error = "Transaction was not successful"
                )
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error updating member tier", e)
            TransactionResult(
                success = false,
                error = e.message ?: "Unknown error occurred"
            )
        }
    }

    /**
     * Burn (remove) a community NFT
     */
    suspend fun burnCommunityNFT(
        credentials: Credentials,
        tokenId: Long
    ): TransactionResult {
        return try {
            Log.d(TAG, "Burning community NFT for token: $tokenId")
            val contract = ContractService.loadCommunityNFTContract(COMMUNITY_NFT_CONTRACT_ADDRESS, web3j, credentials, gasProvider)
            val receipt: TransactionReceipt = contract.burnCommunityNFT(
                BigInteger.valueOf(tokenId)
            ).send()

            if (receipt.transactionHash.isNotEmpty()) {
                TransactionResult(
                    success = true,
                    transactionHash = receipt.transactionHash,
                    message = "Community NFT burned successfully for token: $tokenId"
                )
            } else {
                TransactionResult(
                    success = false,
                    error = "Transaction was not successful"
                )
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error burning community NFT", e)
            TransactionResult(
                success = false,
                error = e.message ?: "Unknown error occurred"
            )
        }
    }
}