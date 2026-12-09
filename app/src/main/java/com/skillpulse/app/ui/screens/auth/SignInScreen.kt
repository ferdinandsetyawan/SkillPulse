package com.skillpulse.app.ui.screens.auth

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.skillpulse.app.data.model.UserProfile
import com.skillpulse.app.ui.components.CornerWaveBackground
import com.skillpulse.app.ui.components.SkillPulseOutlinedButton
import com.skillpulse.app.ui.components.SkillPulsePrimaryButton
import com.skillpulse.app.ui.components.SkillPulseTextField
import com.skillpulse.app.ui.components.SkillPulseTokens
import com.skillpulse.app.ui.components.SkillPulseWordmark

@Composable
fun SignInScreen(
    viewModel: AuthViewModel,
    isFirebaseMode: Boolean = false,
    onSignedIn: (UserProfile) -> Unit,
    onNavigateToSignUp: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val sShowDemo = !isFirebaseMode
    var showForgotDialog by remember { mutableStateOf(false) }
    var showGooglePickerDialog by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {
        CornerWaveBackground(showTopLeft = false, showBottomRight = true)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = SkillPulseTokens.PageInset, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(14.dp))
            SkillPulseWordmark(fontSizeSp = 48)
            Spacer(Modifier.height(8.dp))
            Text(
                text = "Welcome Back!",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
            if (sShowDemo) {
                Spacer(Modifier.height(12.dp))
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    shape = RoundedCornerShape(SkillPulseTokens.FieldRadius),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { viewModel.fillDemoCredentials() }
                ) {
                    Text(
                        text = "Demo account: demo@skillpulse.app / password123 (tap to fill)",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }

            Spacer(Modifier.height(18.dp))

            SkillPulseTextField(
                label = "Email",
                value = state.email,
                onValueChange = viewModel::onEmailChange,
                placeholder = "user@example.com",
                errorMessage = state.emailError,
                keyboardType = KeyboardType.Email,
                imeAction = ImeAction.Next
            )
            Spacer(Modifier.height(12.dp))

            SkillPulseTextField(
                label = "Password",
                value = state.password,
                onValueChange = viewModel::onPasswordChange,
                placeholder = "Enter your password",
                errorMessage = state.passwordError,
                isPassword = true,
                imeAction = ImeAction.Done,
                onImeAction = { viewModel.signIn(onSignedIn) }
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.Start
            ) {
                TextButton(onClick = { showForgotDialog = true }) {
                    Text(
                        text = "Forgot Password?",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
            }

            if (state.generalError != null) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                    shape = RoundedCornerShape(SkillPulseTokens.FieldRadius),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp)
                ) {
                    Text(
                        text = state.generalError ?: "",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            if (state.infoMessage != null) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                    shape = RoundedCornerShape(SkillPulseTokens.FieldRadius),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp)
                ) {
                    Text(
                        text = state.infoMessage ?: "",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            Spacer(Modifier.height(12.dp))
            SkillPulsePrimaryButton(
                text = "Sign In",
                onClick = { viewModel.signIn(onSignedIn) },
                isLoading = state.isLoading,
                modifier = Modifier.fillMaxWidth(0.58f)
            )

            if (!isFirebaseMode) {
                Spacer(Modifier.height(20.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    HorizontalDivider(modifier = Modifier.weight(1f), color = MaterialTheme.colorScheme.outline)
                    Text(
                        text = "Or",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 12.dp)
                    )
                    HorizontalDivider(modifier = Modifier.weight(1f), color = MaterialTheme.colorScheme.outline)
                }
                Spacer(Modifier.height(16.dp))

                SkillPulseOutlinedButton(
                    text = "Continue With Google",
                    onClick = { showGooglePickerDialog = true },
                    modifier = Modifier.fillMaxWidth(0.70f)
                )
            }

            Spacer(Modifier.height(24.dp))
            Text(
                text = "Don't have an account?",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            TextButton(onClick = {
                viewModel.clearMessages()
                onNavigateToSignUp()
            }) {
                Text(
                    text = "Sign Up",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
        }
    }

    if (showForgotDialog) {
        ForgotPasswordDialog(
            initialEmail = state.email,
            onSend = { email ->
                viewModel.sendPasswordReset(email)
                showForgotDialog = false
            },
            onDismiss = { showForgotDialog = false }
        )
    }

    if (showGooglePickerDialog) {
        GoogleAccountPreviewDialog(
            onSelectAccount = { name, email ->
                showGooglePickerDialog = false
                viewModel.signInWithGoogleMock(name, email, onSignedIn)
            },
            onDismiss = { showGooglePickerDialog = false }
        )
    }
}

@Composable
fun ForgotPasswordDialog(
    initialEmail: String,
    onSend: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var resetEmail by remember(initialEmail) { mutableStateOf(initialEmail) }
    var errorText by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Reset Password") },
        text = {
            Column {
                Text(
                    text = "Enter the email linked to your SkillPulse account.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(12.dp))
                SkillPulseTextField(
                    label = "Email",
                    value = resetEmail,
                    onValueChange = {
                        resetEmail = it
                        errorText = null
                    },
                    placeholder = "user@example.com",
                    errorMessage = errorText,
                    keyboardType = KeyboardType.Email,
                    imeAction = ImeAction.Done
                )
            }
        },
        confirmButton = {
            TextButton(onClick = {
                if (!resetEmail.contains("@") || !resetEmail.contains(".")) {
                    errorText = "Enter a valid email address"
                } else {
                    onSend(resetEmail.trim())
                }
            }) {
                Text("Send Reset Link")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun GoogleAccountPreviewDialog(
    onSelectAccount: (name: String, email: String) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Choose a Google Account") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Front-end preview mode. Selecting a new Google account starts the Intro Quiz onboarding.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Card(
                    shape = RoundedCornerShape(SkillPulseTokens.FieldRadius),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelectAccount("Ferdinand Student", "ferdinand.google@gmail.com") }
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Ferdinand Student", style = MaterialTheme.typography.labelLarge)
                        Text("ferdinand.google@gmail.com", style = MaterialTheme.typography.labelMedium)
                    }
                }
                Card(
                    shape = RoundedCornerShape(SkillPulseTokens.FieldRadius),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelectAccount("Budianto", "demo@skillpulse.app") }
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Budianto (Returning Account)", style = MaterialTheme.typography.labelLarge)
                        Text("demo@skillpulse.app", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
