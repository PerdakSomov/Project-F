package com.projectF.app.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.projectF.app.ui.theme.PfHpRed
import com.projectF.app.ui.theme.PfSurface
import com.projectF.app.ui.theme.PfTeal
import com.projectF.app.ui.theme.PfTextPrimary
import com.projectF.app.ui.theme.PfTextSecondary

/** Dialog with one text field (change nickname). */
@Composable
fun ProjectFInputDialog(
    title: String,
    label: String,
    initialValue: String,
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit,
    keyboardType: KeyboardType = KeyboardType.Text,
    confirmText: String = "Save"
) {
    var text by remember { mutableStateOf(initialValue) }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PfSurface,
        titleContentColor = PfTextPrimary,
        textContentColor = PfTextPrimary,
        title = { Text(title) },
        text = {
            ProjectFTextField(
                value = text,
                onValueChange = { text = it },
                label = label,
                keyboardType = keyboardType
            )
        },
        confirmButton = {
            TextButton(
                onClick = { onConfirm(text.trim()) },
                enabled = text.isNotBlank()
            ) {
                Text(
                    text = confirmText,
                    color = if (text.isNotBlank()) PfTeal else PfTextSecondary
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = "Cancel", color = PfTextSecondary)
            }
        }
    )
}

/**
 * Change email: asks for the new email and the current password.
 * onConfirm does the work and reports back through onResult:
 * null = success, otherwise an error text that is shown under the password field.
 */
@Composable
fun ProjectFChangeEmailDialog(
    onConfirm: (email: String, password: String, onResult: (error: String?) -> Unit) -> Unit,
    onDismiss: () -> Unit
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var emailError by remember { mutableStateOf<String?>(null) }
    var passwordError by remember { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PfSurface,
        titleContentColor = PfTextPrimary,
        textContentColor = PfTextPrimary,
        title = { Text("Change Email") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                ProjectFTextField(
                    value = email,
                    onValueChange = {
                        email = it
                        emailError = null
                    },
                    label = "New email",
                    keyboardType = KeyboardType.Email,
                    error = emailError
                )
                ProjectFTextField(
                    value = password,
                    onValueChange = {
                        password = it
                        passwordError = null
                    },
                    label = "Current password",
                    isPassword = true,
                    error = passwordError
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = !busy,
                onClick = {
                    val valid = email.contains("@") && email.substringAfter("@").contains(".")
                    if (!valid) {
                        emailError = "Enter a valid email"
                    } else if (password.isBlank()) {
                        passwordError = "Enter your password"
                    } else {
                        busy = true
                        onConfirm(email.trim(), password) { error ->
                            busy = false
                            passwordError = error
                        }
                    }
                }
            ) {
                Text(text = if (busy) "Checking..." else "Save", color = PfTeal)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = "Cancel", color = PfTextSecondary)
            }
        }
    )
}

/**
 * Confirmation that also asks for the password (used for Delete Account).
 * onConfirm reports back through onResult: null = success, otherwise an error text.
 */
@Composable
fun ProjectFPasswordConfirmDialog(
    title: String,
    message: String,
    confirmText: String,
    onConfirm: (password: String, onResult: (error: String?) -> Unit) -> Unit,
    onDismiss: () -> Unit,
    danger: Boolean = false
) {
    var password by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PfSurface,
        titleContentColor = PfTextPrimary,
        textContentColor = PfTextSecondary,
        title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(message)
                ProjectFTextField(
                    value = password,
                    onValueChange = {
                        password = it
                        error = null
                    },
                    label = "Your password",
                    isPassword = true,
                    error = error
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = !busy,
                onClick = {
                    if (password.isBlank()) {
                        error = "Enter your password"
                    } else {
                        busy = true
                        onConfirm(password) { result ->
                            busy = false
                            error = result
                        }
                    }
                }
            ) {
                Text(
                    text = if (busy) "Please wait..." else confirmText,
                    color = if (danger) PfHpRed else PfTeal
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = "Cancel", color = PfTextSecondary)
            }
        }
    )
}

/** Yes/No confirmation dialog. danger = true makes the confirm button red. */
@Composable
fun ProjectFConfirmDialog(
    title: String,
    message: String,
    confirmText: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    danger: Boolean = false
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PfSurface,
        titleContentColor = PfTextPrimary,
        textContentColor = PfTextSecondary,
        title = { Text(title) },
        text = { Text(message) },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(text = confirmText, color = if (danger) PfHpRed else PfTeal)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = "Cancel", color = PfTextSecondary)
            }
        }
    )
}

/** Simple message with one OK button. */
@Composable
fun ProjectFInfoDialog(
    title: String,
    message: String,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PfSurface,
        titleContentColor = PfTextPrimary,
        textContentColor = PfTextSecondary,
        title = { Text(title) },
        text = { Text(message) },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(text = "OK", color = PfTeal)
            }
        }
    )
}
