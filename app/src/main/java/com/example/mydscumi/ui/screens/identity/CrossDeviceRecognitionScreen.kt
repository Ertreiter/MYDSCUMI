package com.example.mydscumi.ui.screens.identity

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mydscumi.ui.viewmodel.IdentityViewModel
import com.example.mydscumi.ui.viewmodel.VerificationState

@Composable
fun CrossDeviceRecognitionScreen() {
    val viewModel: IdentityViewModel = viewModel()
    var walletAddress by remember { mutableStateOf("") }
    val verificationState by viewModel.verificationState.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Cross-Device Recognition",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(24.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(modifier = Modifier.padding(24.dp)) {
                Text(
                    text = "Verify your identity on this device using your existing blockchain identity.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                
                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = walletAddress,
                    onValueChange = { walletAddress = it },
                    label = { Text("Wallet Address") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = { 
                        // In a real scenario, we would also capture biometric data here
                        viewModel.verifyIdentity(walletAddress) 
                    },
                    enabled = walletAddress.isNotEmpty() && verificationState !is VerificationState.Loading,
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    if (verificationState is VerificationState.Loading) {
                        CircularProgressIndicator(modifier = Modifier.size(24.dp), color = MaterialTheme.colorScheme.onPrimary)
                    } else {
                        Text("Verify Identity")
                    }
                }
            }
        }

        if (verificationState is VerificationState.Success || verificationState is VerificationState.Error) {
            Spacer(modifier = Modifier.height(16.dp))
            VerificationStatus(verificationState as VerificationState)
        }
    }
}

@Composable
private fun VerificationStatus(state: VerificationState) {
    when (state) {
        is VerificationState.Success -> {
            StatusCard(isSuccess = true, title = "Identity Verified", message = "Welcome back! Your identity has been confirmed.")
        }
        is VerificationState.Error -> {
            StatusCard(isSuccess = false, title = "Verification Failed", message = state.message)
        }
        else -> {}
    }
}

@Composable
private fun StatusCard(isSuccess: Boolean, title: String, message: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = if (isSuccess) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.errorContainer)
    ) {
        Column(modifier = Modifier.padding(24.dp)) {
            Text(text = title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = if (isSuccess) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error)
            Spacer(modifier = Modifier.height(16.dp))
            Text(text = message, style = MaterialTheme.typography.bodyLarge)
        }
    }
}
