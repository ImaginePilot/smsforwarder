package com.example.smsforwarder

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.smsforwarder.ui.theme.SmsForwarderTheme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            SmsForwarderTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    SmsForwarderScreen()
                }
            }
        }
    }
}

@Composable
fun SmsForwarderScreen() {
    val context = LocalContext.current
    val prefs = context.getSharedPreferences("Settings", Context.MODE_PRIVATE)

    var smtpHost by remember { mutableStateOf(prefs.getString("smtp_host", "smtp.gmail.com") ?: "") }
    var smtpPort by remember { mutableStateOf(prefs.getString("smtp_port", "587") ?: "") }
    var emailUser by remember { mutableStateOf(prefs.getString("email_user", "") ?: "") }
    var emailPass by remember { mutableStateOf(prefs.getString("email_pass", "") ?: "") }
    var targetEmail by remember { mutableStateOf(prefs.getString("target_email", "") ?: "") }

    var isVerifying by remember { mutableStateOf(false) }
    var verificationResult by remember { mutableStateOf<Pair<Boolean, String>?>(null) }

    val requiredPermissions = arrayOf(
        Manifest.permission.RECEIVE_SMS,
        Manifest.permission.READ_SMS
    )

    var permissionsGranted by remember {
        mutableStateOf(
            requiredPermissions.all {
                ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED
            }
        )
    }

    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        permissionsGranted = results.values.all { it }
    }

    LaunchedEffect(Unit) {
        if (!permissionsGranted) {
            launcher.launch(requiredPermissions)
        }
    }

    Column(
        modifier = Modifier
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Configuration & Verification", style = MaterialTheme.typography.headlineSmall)

        // Permission Status Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = if (permissionsGranted) Color(0xFFE8F5E9) else Color(0xFFFFEBEE)
            )
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = if (permissionsGranted) Icons.Default.CheckCircle else Icons.Default.Warning,
                    contentDescription = null,
                    tint = if (permissionsGranted) Color(0xFF2E7D32) else Color(0xFFC62828)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (permissionsGranted) "SMS Permissions: Active" else "SMS Permissions: Missing",
                    color = if (permissionsGranted) Color(0xFF2E7D32) else Color(0xFFC62828)
                )
                if (!permissionsGranted) {
                    Spacer(modifier = Modifier.weight(1f))
                    TextButton(onClick = { launcher.launch(requiredPermissions) }) {
                        Text("Grant")
                    }
                }
            }
        }

        OutlinedTextField(
            value = smtpHost,
            onValueChange = { smtpHost = it },
            label = { Text("SMTP Host") },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = smtpPort,
            onValueChange = { smtpPort = it },
            label = { Text("SMTP Port") },
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
        )

        OutlinedTextField(
            value = emailUser,
            onValueChange = { emailUser = it },
            label = { Text("Sender Email") },
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
        )

        OutlinedTextField(
            value = emailPass,
            onValueChange = { emailPass = it },
            label = { Text("App Password") },
            modifier = Modifier.fillMaxWidth(),
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
        )

        OutlinedTextField(
            value = targetEmail,
            onValueChange = { targetEmail = it },
            label = { Text("Forward to Email") },
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
        )

        Button(
            onClick = {
                prefs.edit().apply {
                    putString("smtp_host", smtpHost)
                    putString("smtp_port", smtpPort)
                    putString("email_user", emailUser)
                    putString("email_pass", emailPass)
                    putString("target_email", targetEmail)
                    apply()
                }
                Toast.makeText(context, "Settings saved", Toast.LENGTH_SHORT).show()
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Save Settings")
        }

        Button(
            onClick = {
                isVerifying = true
                verificationResult = null
                CoroutineScope(Dispatchers.IO).launch {
                    try {
                        EmailSender.sendEmail(
                            smtpHost, smtpPort, emailUser, emailPass,
                            targetEmail, "Verification Test", "This is a verification test from SMS Forwarder."
                        )
                        withContext(Dispatchers.Main) {
                            verificationResult = true to "Connection successful! Test email sent."
                            isVerifying = false
                        }
                    } catch (e: Exception) {
                        withContext(Dispatchers.Main) {
                            verificationResult = false to "Error: ${e.localizedMessage ?: e.javaClass.simpleName}"
                            isVerifying = false
                        }
                    }
                }
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = !isVerifying,
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
        ) {
            if (isVerifying) {
                CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Verifying...")
            } else {
                Text("Verify & Send Test Email")
            }
        }

        verificationResult?.let { (success, message) ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = if (success) Color(0xFFE8F5E9) else Color(0xFFFFEBEE)
                )
            ) {
                Row(modifier = Modifier.padding(12.dp)) {
                    Icon(
                        imageVector = if (success) Icons.Default.CheckCircle else Icons.Default.Info,
                        contentDescription = null,
                        tint = if (success) Color(0xFF2E7D32) else Color(0xFFC62828)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = message, color = if (success) Color(0xFF2E7D32) else Color(0xFFC62828))
                }
            }
        }
    }
}
