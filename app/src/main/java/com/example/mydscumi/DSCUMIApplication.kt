package com.example.mydscumi

import android.app.Application
import android.util.Log
import com.example.mydscumi.data.wallet.WalletService
import com.example.mydscumi.data.wallet.WalletConnectionService
import com.example.mydscumi.utils.CryptoUtils
import org.web3j.protocol.Web3j
import org.web3j.protocol.http.HttpService
import com.example.mydscumi.data.services.MetaMaskService
import com.example.mydscumi.data.blockchain.PolygonBlockchainService

class DSCUMIApplication : Application() {

    companion object {
        lateinit var instance: DSCUMIApplication
            private set
        const val TAG = "DSCUMIApplication"
    }

    // Web3j instance for blockchain interaction
    lateinit var web3j: Web3j
        private set

    // Wallet service instance
    lateinit var walletService: WalletService
        private set

    // Wallet connection service instance
    lateinit var walletConnectionService: WalletConnectionService
        private set

    // Manual wallet address that can be set by user
    var manualWalletAddress: String = ""
        private set

    fun setManualWalletAddress(address: String) {
        manualWalletAddress = address
    }

    fun getActiveWalletAddress(): String {
        // Prioritize manual wallet address if set, otherwise use connected wallet
        return if (manualWalletAddress.isNotEmpty()) {
            manualWalletAddress
        } else {
            walletService.getCurrentWalletAddress()
        }
    }

    // MetaMask service instance
    lateinit var metaMaskService: MetaMaskService
        private set

    // Polygon blockchain service instance
    lateinit var polygonBlockchainService: PolygonBlockchainService
        private set

    override fun onCreate() {
        super.onCreate()
        instance = this

        // Initialize security provider first
        CryptoUtils.initializeSecurityProvider()

        // Initialize services
        initializeWeb3j()
        initializeWalletService()
        initializeWalletConnectionService()
        initializeMetaMaskService()
        initializePolygonBlockchainService()

        Log.d(TAG, "DSCUMI Application initialized")
    }

    private fun initializeWeb3j() {
        // Using Polygon Amoy testnet - the current active testnet for Polygon
        val infuraProjectId = BuildConfig.INFURA_PROJECT_ID // Use BuildConfig for security
        val infuraUrl = if (infuraProjectId == "YOUR_INFURA_PROJECT_ID_HERE") {
            // Fallback to public RPC endpoint if Infura is not configured
            "https://polygon-amoy.drpc.org"
        } else {
            "https://polygon-amoy.infura.io/v3/$infuraProjectId"
        }
        web3j = Web3j.build(HttpService(infuraUrl))
    }

    private fun initializeWalletService() {
        walletService = WalletService()
        walletService.initialize(this)
    }

    private fun initializeWalletConnectionService() {
        walletConnectionService = WalletConnectionService.getInstance()
        walletConnectionService.initialize()
    }

    private fun initializeMetaMaskService() {
        metaMaskService = MetaMaskService.getInstance()
    }

    private fun initializePolygonBlockchainService() {
        polygonBlockchainService = PolygonBlockchainService()
    }
}