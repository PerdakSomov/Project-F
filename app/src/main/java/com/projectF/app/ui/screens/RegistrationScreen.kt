package com.projectF.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.projectF.app.ui.components.ProjectFPrimaryButton
import com.projectF.app.ui.components.ProjectFTextField
import com.projectF.app.ui.components.ScreenBackground
import com.projectF.app.ui.theme.PfHpRed
import com.projectF.app.ui.theme.PfTeal
import com.projectF.app.ui.theme.PfTextSecondary
import com.projectF.app.ui.theme.ProjectFTheme

private const val MIN_PASSWORD_LENGTH = 6

/**
 * onConfirm does the sign up and reports back through onResult:
 * null = success (the screen is left), otherwise an error text that is shown on this screen.
 */
@Composable
fun RegistrationScreen(
    onConfirm: (
        nickname: String,
        email: String,
        password: String,
        onResult: (error: String?) -> Unit
    ) -> Unit,
    onLogin: () -> Unit,
    modifier: Modifier = Modifier
) {
    var nickname by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var submitted by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    var serverError by remember { mutableStateOf<String?>(null) }

    val nicknameOk = nickname.isNotBlank()
    val emailOk = email.contains("@") && email.substringAfter("@").contains(".")
    val passwordOk = password.length >= MIN_PASSWORD_LENGTH

    ScreenBackground(modifier) {
        Column(
            modifier = Modifier
                .weight(1f)
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = "Project F",
                style = MaterialTheme.typography.headlineLarge,
                color = PfTeal
            )
            Text(
                text = "Create your account to start your journey.",
                style = MaterialTheme.typography.bodyLarge,
                color = PfTextSecondary
            )
            Spacer(modifier = Modifier.height(8.dp))

            ProjectFTextField(
                value = nickname,
                onValueChange = { nickname = it },
                label = "Enter your nickname",
                error = if (submitted && !nicknameOk) "Enter a nickname" else null
            )
            ProjectFTextField(
                value = email,
                onValueChange = { email = it },
                label = "Enter your email",
                keyboardType = KeyboardType.Email,
                error = if (submitted && !emailOk) "Enter a valid email" else null
            )
            ProjectFTextField(
                value = password,
                onValueChange = { password = it },
                label = "Enter your password",
                isPassword = true,
                error = if (submitted && !passwordOk) {
                    "At least $MIN_PASSWORD_LENGTH characters"
                } else {
                    null
                }
            )

            serverError?.let { message ->
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = PfHpRed
                )
            }
        }

        Column(
            modifier = Modifier
                .padding(horizontal = 24.dp, vertical = 16.dp)
                .navigationBarsPadding()
                .imePadding()
        ) {
            ProjectFPrimaryButton(
                text = if (busy) "Please wait..." else "Confirm",
                enabled = !busy,
                onClick = {
                    submitted = true
                    serverError = null
                    if (nicknameOk && emailOk && passwordOk) {
                        busy = true
                        onConfirm(nickname.trim(), email.trim(), password) { error ->
                            busy = false
                            serverError = error
                        }
                    }
                }
            )
            TextButton(
                onClick = onLogin,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            ) {
                Text(text = "I already have an account", color = PfTeal)
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 780)
@Composable
private fun RegistrationScreenPreview() {
    ProjectFTheme {
        RegistrationScreen(onConfirm = { _, _, _, _ -> }, onLogin = {})
    }
}
