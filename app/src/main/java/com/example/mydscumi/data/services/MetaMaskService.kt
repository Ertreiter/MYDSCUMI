package com.example.mydscumi.data.services

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.util.Log
import com.example.mydscumi.data.models.WalletConnectionState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import com.example.mydscumi.data.models.DigitalIdentity
import com.example.mydscumi.data.models.TransactionResult
import org.web3j.protocol.core.methods.response.TransactionReceipt

class MetaMaskService {
    companion object {
        private const val TAG = "MetaMaskService"
        private const val METAMASK_PACKAGE_NAME = "io.metamask"
        private const val METAMASK_PLAY_STORE_URL = "https://play.google.com/store/apps/details?id=$METAMASK_PACKAGE_NAME"
        private const val METAMASK_DAPP_URL = "https://metamask.app.link/dapp/www.example.com" // Replace with your DApp URL
        private const val POLYGON_AMOY_RPC = "https://polygon-amoy.drpc.org"

        @Volatile
        private var instance: MetaMaskService? = null

        @JvmStatic
        fun getInstance(): MetaMaskService = instance ?: synchronized(this) {
            instance ?: MetaMaskService().also { instance = it }
        }
    }

    private val _connectionState = MutableStateFlow<WalletConnectionState>(WalletConnectionState.Disconnected)
    val connectionState: StateFlow<WalletConnectionState> = _connectionState

    fun connectToMetaMask(context: Context) {
        _connectionState.value = WalletConnectionState.Connecting
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(METAMASK_DAPP_URL)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (e: ActivityNotFoundException) {
            Log.w(TAG, "MetaMask not found, opening Play Store.", e)
            _connectionState.value = WalletConnectionState.NotInstalled
            val playStoreIntent = Intent(Intent.ACTION_VIEW, Uri.parse(METAMASK_PLAY_STORE_URL)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(playStoreIntent)
        } catch (e: Exception) {
            Log.e(TAG, "Error connecting to MetaMask", e)
            _connectionState.value = WalletConnectionState.Error("Failed to open MetaMask. Please try again.")
        }
    }

    fun handleConnectionSuccess(address: String) {
        // This should be called from your deep link handling logic when the wallet provides an address
        _connectionState.value = WalletConnectionState.Connected(address, "METAMASK")
        com.example.mydscumi.DSCUMIApplication.instance.walletService.setExternalWallet(address, "METAMASK")
    }

    fun disconnect() {
        _connectionState.value = WalletConnectionState.Disconnected
        com.example.mydscumi.DSCUMIApplication.instance.walletService.clearWallet()
    }

    /**
     * Initiates the registration transaction through MetaMask
     * This will open MetaMask to let the user sign the transaction
     */
    suspend fun registerIdentityWithMetaMask(
        context: Context,
        identity: DigitalIdentity
    ) {
        val currentAddress = com.example.mydscumi.DSCUMIApplication.instance.walletService.getCurrentWalletAddress()
        if (currentAddress.isEmpty()) {
            // TODO: Handle error - maybe throw an exception or update a state flow
            return
        }

        try {
            // Create the transaction data for registration
            val (commitment, challenge, response) = identity.zkpProof?.split("|") ?: listOf("", "", "")
            
            // This would open a URL that instructs MetaMask to perform the transaction
            // TODO: The result of this transaction needs to be handled by a deep link
            val transactionUrl = "mydscumi://transaction/register?fingerprint=${identity.fingerprintHash}&commitment=${commitment}&challenge=${challenge}&response=${response}&txHash=0x1234567890abcdef1234567890abcdef1234567890abcdef1234567890abcdef"
            
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(transactionUrl)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            
            try {
                context.startActivity(intent)
            } catch (e: Exception) {
                Log.e(TAG, "Error starting transaction activity", e)
                // TODO: Handle error - maybe throw an exception or update a state flow
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error initiating registration transaction", e)
            // TODO: Handle error - maybe throw an exception or update a state flow
        }
    }

    /**
     * Creates the transaction data for registration
     */
    private fun createRegistrationTransactionData(identity: DigitalIdentity): String {
        // This would contain the encoded function call for registerIdentityWithZKP
        // In a real implementation, this would include the ABI-encoded function call
        // For now, we'll return a placeholder
        val (commitment, challenge, response) = identity.zkpProof?.split("|") ?: listOf("", "", "")
        return "registerIdentityWithZKP(\"${identity.fingerprintHash}\", \"$commitment\", \"$challenge\", \"$response\")"
    }

    /**
     * Builds the URL to initiate a transaction through MetaMask
     */
    private fun buildTransactionUrl(walletAddress: String, transactionData: String): String {
        // Build a URL that will open MetaMask with the transaction
        // This is a placeholder implementation - in a real app, you'd use WalletConnect or similar
        // Using a placeholder address for now - in production, this would need to be configured
        return "ethereum:0x1234567890123456789012345678901234567890@80002?value=0&data=${Uri.encode(transactionData)}"
    }

    /**
     * Gets the balance of the connected wallet on Polygon Amoy
     */
    suspend fun getWalletBalanceOnPolygonAmoy(): String {
        val currentAddress = com.example.mydscumi.DSCUMIApplication.instance.walletService.getCurrentWalletAddress()
        if (currentAddress.isEmpty()) {
            return "0"
        }

        try {
            // Use web3j to get the balance
            val web3j = org.web3j.protocol.Web3j.build(org.web3j.protocol.http.HttpService(POLYGON_AMOY_RPC))
            val balance = web3j.ethGetBalance(currentAddress, org.web3j.protocol.core.DefaultBlockParameterName.LATEST).send()
            val balanceInEth = org.web3j.utils.Convert.fromWei(balance.balance.toString(), org.web3j.utils.Convert.Unit.ETHER)
            return balanceInEth.toString()
        } catch (e: Exception) {
            Log.e(TAG, "Error getting wallet balance", e)
            return "0"
        }
    }
}
