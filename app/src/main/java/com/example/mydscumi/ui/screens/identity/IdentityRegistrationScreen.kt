
package com.example.mydscumi.ui.screens.identity

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.VpnKey
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.mydscumi.DSCUMIApplication
import com.example.mydscumi.data.services.BiometricAuthService
import com.example.mydscumi.data.services.MetaMaskService
import com.example.mydscumi.ui.navigation.Screen
import com.example.mydscumi.ui.viewmodel.IdentityViewModel
import com.example.mydscumi.ui.viewmodel.RegistrationState

@Composable
fun IdentityRegistrationScreen(
    navController: NavController
) {
    val viewModel: IdentityViewModel = viewModel()
    val context = LocalContext.current
    val registrationState by viewModel.registrationState.collectAsStateWithLifecycle()

    // Add effect to handle biometric authentication when state changes to WaitingForBiometric
    LaunchedEffect(registrationState) {
        if (registrationState is RegistrationState.WaitingForBiometric) {
            // Trigger biometric authentication
            triggerBiometricAuthenticationForRegistration(context as FragmentActivity, viewModel)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 20.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        Icon(
            imageVector = Icons.Default.VpnKey,
            contentDescription = null,
            modifier = Modifier.size(48.dp),
            tint = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Create Your Digital Identity",
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Securely anchor your identity to this device using biometric authentication.",
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(32.dp))

        val connectedWalletAddress = DSCUMIApplication.instance.walletService.getCurrentWalletAddress()
        val isWalletConnected = connectedWalletAddress.isNotEmpty()

        RegistrationCard(
            isLoading = registrationState is RegistrationState.Loading,
            isWalletConnected = isWalletConnected,
            connectedWalletAddress = connectedWalletAddress,
            onConnectMetaMask = {
                MetaMaskService.getInstance().connectToMetaMask(context)
            },
            onRegister = {
                viewModel.startRegistrationWithBiometric()
            },
            isRegisterEnabled = isWalletConnected &&
                registrationState !is RegistrationState.Loading &&
                registrationState !is RegistrationState.WaitingForBiometric
        )

        Spacer(modifier = Modifier.height(24.dp))

        RegistrationStatus(
            registrationState = registrationState,
            onReset = { viewModel.resetRegistrationState() },
            onNavigateToDashboard = {
                viewModel.resetRegistrationState()
                navController.navigate(Screen.Dashboard)
            }
        )

        Spacer(modifier = Modifier.weight(1f))

        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "Your biometric data is processed locally and never leaves your device.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(vertical = 12.dp, horizontal = 16.dp)
            )
        }
    }
}

private fun triggerBiometricAuthenticationForRegistration(
    activity: FragmentActivity,
    viewModel: IdentityViewModel
) {
    val biometricAuthService = BiometricAuthService()

    // Check if biometric authentication is available
    if (!biometricAuthService.canAuthenticate(activity)) {
        // Fallback if biometric is not available
        viewModel.completeRegistrationWithBiometric("fallback_biometric_data_${System.currentTimeMillis()}")
        return
    }

    val promptInfo = biometricAuthService.createPromptInfo(
        "Biometric Authentication Required",
        "Scan your fingerprint to register your identity securely"
    )

    val biometricPrompt = biometricAuthService.createBiometricPrompt(
        activity,
        onAuthSuccess = { result ->
            // On successful authentication, complete the registration with biometric data
            viewModel.completeRegistrationWithBiometric("fingerprint_data_${System.currentTimeMillis()}")
        },
        onAuthError = { errorCode, errorString ->
            // Handle authentication error
            viewModel.resetRegistrationState()
        }
    )

    biometricPrompt.authenticate(promptInfo)
}

@Composable
private fun RegistrationCard(
    isLoading: Boolean,
    isWalletConnected: Boolean,
    connectedWalletAddress: String,
    onConnectMetaMask: () -> Unit,
    onRegister: () -> Unit,
    isRegisterEnabled: Boolean
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        )
    ) {
        Column(
            modifier = Modifier.padding(24.dp)
        ) {
            WalletStatus(
                isWalletConnected = isWalletConnected,
                connectedWalletAddress = connectedWalletAddress,
                onConnectMetaMask = onConnectMetaMask
            )

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = onRegister,
                enabled = isRegisterEnabled,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isRegisterEnabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)
                )
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = 2.dp
                    )
                } else {
                    Icon(imageVector = Icons.Default.VpnKey, contentDescription = null, modifier = Modifier.size(24.dp))
                    Spacer(modifier = Modifier.width(12.dp))
                    Text("Create Secure Identity", style = MaterialTheme.typography.titleMedium)
                }
            }
        }
    }
}


@Composable
private fun WalletStatus(
    isWalletConnected: Boolean,
    connectedWalletAddress: String,
    onConnectMetaMask: () -> Unit
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (isWalletConnected) "Wallet Connected" else "Wallet Not Connected",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = if (isWalletConnected) "Connected" else "Disconnected",
                style = MaterialTheme.typography.bodyMedium,
                color = if (isWalletConnected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        if (isWalletConnected) {
            Text(
                text = "Using wallet: ${connectedWalletAddress.take(6)}...${connectedWalletAddress.takeLast(4)}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            Text(
                text = "Connect your wallet to proceed with registration.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        if (!isWalletConnected) {
            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = onConnectMetaMask,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
            ) {
                Icon(
                    imageVector = Icons.Default.AccountBalanceWallet,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Connect with MetaMask", style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

@Composable
private fun RegistrationStatus(
    registrationState: RegistrationState,
    onReset: () -> Unit,
    onNavigateToDashboard: () -> Unit
) {
    val context = LocalContext.current

    when (val state = registrationState) {
        is RegistrationState.Loading -> {
            Column(
                modifier = Modifier.padding(vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                CircularProgressIndicator(modifier = Modifier.size(32.dp))
                Spacer(modifier = Modifier.height(16.dp))
                Text("Processing Registration...", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Generating hardware key and requesting verification from the oracle. Please wait.",
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center
                )
            }
        }
        is RegistrationState.Success -> {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = "Success",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Verification Request Sent!",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Your request has been sent to the Chainlink oracle. Your identity will be registered on-chain shortly.",
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    OutlinedTextField(
                        value = state.result.transactionHash ?: "N/A",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Oracle Request Tx Hash") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = {
                            val url = "https://amoy.polygonscan.com/tx/${state.result.transactionHash}"
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                            context.startActivity(intent)
                        },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !state.result.transactionHash.isNullOrEmpty()
                    ) {
                        Text("View on Polygonscan")
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = onNavigateToDashboard,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Go to Dashboard")
                    }
                }
            }
        }
        is RegistrationState.Error -> {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Filled.Error,
                        contentDescription = "Error",
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Registration Failed",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.error
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = state.message,
                        style = MaterialTheme.typography.bodyLarge,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                    Button(
                        onClick = onReset,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text("Try Again")
                    }
                }
            }
        }
        else -> {}
    }
}
