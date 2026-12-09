package com.skillpulse.app.ui.screens.auth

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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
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
fun SignUpScreen(
    viewModel: AuthViewModel,
    isFirebaseMode: Boolean = false,
    onSignedUp: (UserProfile) -> Unit,
    onNavigateToSignIn: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var showGooglePickerDialog by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {
        CornerWaveBackground(showTopLeft = false, showBottomRight = true)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = SkillPulseTokens.PageInset, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(10.dp))
            SkillPulseWordmark(fontSizeSp = 48)
            Spacer(Modifier.height(8.dp))
            Text(
                text = "Find & Start Building Skills",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(Modifier.height(16.dp))

            SkillPulseTextField(
                label = "Name",
                value = state.name,
                onValueChange = viewModel::onNameChange,
                placeholder = "Enter your name",
                errorMessage = state.nameError,
                imeAction = ImeAction.Next
            )
            Spacer(Modifier.height(12.dp))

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
                placeholder = "Minimum 8 characters",
                errorMessage = state.passwordError,
                isPassword = true,
                imeAction = ImeAction.Next
            )
            Spacer(Modifier.height(12.dp))

            SkillPulseTextField(
                label = "Confirm Password",
                value = state.confirmPassword,
                onValueChange = viewModel::onConfirmPasswordChange,
                placeholder = "Confirm your password",
                errorMessage = state.confirmPasswordError,
                isPassword = true,
                imeAction = ImeAction.Done,
                onImeAction = { viewModel.signUp(onSignedUp) }
            )

            if (state.generalError != null) {
                Spacer(Modifier.height(10.dp))
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                    shape = RoundedCornerShape(SkillPulseTokens.FieldRadius),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = state.generalError ?: "",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            Spacer(Modifier.height(16.dp))
            SkillPulsePrimaryButton(
                text = "Sign Up",
                onClick = { viewModel.signUp(onSignedUp) },
                isLoading = state.isLoading,
                modifier = Modifier.fillMaxWidth(0.58f)
            )

            if (!isFirebaseMode) {
                Spacer(Modifier.height(18.dp))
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
                Spacer(Modifier.height(14.dp))

                SkillPulseOutlinedButton(
                    text = "Continue With Google",
                    onClick = { showGooglePickerDialog = true },
                    modifier = Modifier.fillMaxWidth(0.70f)
                )
            }

            Spacer(Modifier.height(18.dp))
            Text(
                text = "Already have an account?",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            TextButton(onClick = {
                viewModel.clearMessages()
                onNavigateToSignIn()
            }) {
                Text(
                    text = "Sign In",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
        }
    }

    if (showGooglePickerDialog) {
        GoogleAccountPreviewDialog(
            onSelectAccount = { name, email ->
                showGooglePickerDialog = false
                viewModel.signInWithGoogleMock(name, email, onSignedUp)
            },
            onDismiss = { showGooglePickerDialog = false }
        )
    }
}
