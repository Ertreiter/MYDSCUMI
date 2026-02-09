package com.example.mydscumi.data.contracts

import org.web3j.crypto.Credentials
import org.web3j.protocol.Web3j
import org.web3j.tx.gas.ContractGasProvider
import org.web3j.tx.gas.DefaultGasProvider

/**
 * Contract service to handle interactions with deployed smart contracts
 */
class ContractService {

    companion object {

        /**
         * Load the identity contract for read/write operations
         */
        fun loadIdentityContract(
            contractAddress: String,
            web3j: Web3j,
            credentials: Credentials,
            gasProvider: ContractGasProvider = DefaultGasProvider()
        ): DSCUMIIdentityWithZKP {
            return DSCUMIIdentityWithZKP.load(contractAddress, web3j, credentials, gasProvider)
        }

        /**
         * Load the community NFT contract for read/write operations
         */
        fun loadCommunityNFTContract(
            contractAddress: String,
            web3j: Web3j,
            credentials: Credentials,
            gasProvider: ContractGasProvider = DefaultGasProvider()
        ): DSCUMICommunityNFT {
            return DSCUMICommunityNFT.load(contractAddress, web3j, credentials, gasProvider)
        }
    }
}