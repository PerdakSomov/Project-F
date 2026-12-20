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

/**
 * Sign in for an existing account (second device, after logging out...).
 * onLogin does the work and reports back through onResult:
 * null = success (the screen is left), otherwise an error text shown on this screen.
 */
@Composable
fun LoginScreen(
    initialError: String?,
    onLogin: (email: String, password: String, onResult: (error: String?) -> Unit) -> Unit,
    onRegister: () -> Unit,
    modifier: Modifier = Modifier
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf(initialError) }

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
                text = "Log in to continue your journey.",
                style = MaterialTheme.typography.bodyLarge,
                color = PfTextSecondary
            )
            Spacer(modifier = Modifier.height(8.dp))

            ProjectFTextField(
                value = email,
                onValueChange = {
                    email = it
                    error = null
                },
                label = "Email",
                keyboardType = KeyboardType.Email
            )
            ProjectFTextField(
                value = password,
                onValueChange = {
                    password = it
                    error = null
                },
                label = "Password",
                isPassword = true
            )

            error?.let { message ->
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
                text = if (busy) "Please wait..." else "Log In",
                enabled = !busy && email.isNotBlank() && password.isNotBlank(),
                onClick = {
                    busy = true
                    error = null
                    onLogin(email.trim(), password) { result ->
                        busy = false
                        error = result
                    }
                }
            )
            TextButton(
                onClick = onRegister,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            ) {
                Text(text = "Create account", color = PfTeal)
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 780)
@Composable
private fun LoginScreenPreview() {
    ProjectFTheme {
        LoginScreen(initialError = null, onLogin = { _, _, _ -> }, onRegister = {})
    }
}
