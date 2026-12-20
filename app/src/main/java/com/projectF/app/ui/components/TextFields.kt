package com.projectF.app.ui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import com.projectF.app.ui.theme.PfHpRed
import com.projectF.app.ui.theme.PfOutline
import com.projectF.app.ui.theme.PfSurface
import com.projectF.app.ui.theme.PfTeal
import com.projectF.app.ui.theme.PfTextPrimary
import com.projectF.app.ui.theme.PfTextSecondary

/** Single-line input in the app style. error = text under the field, null means no error. */
@Composable
fun ProjectFTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    keyboardType: KeyboardType = KeyboardType.Text,
    isPassword: Boolean = false,
    error: String? = null
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth(),
        label = { Text(label) },
        singleLine = true,
        isError = error != null,
        supportingText = error?.let { message -> { Text(message) } },
        visualTransformation = if (isPassword) PasswordVisualTransformation() else VisualTransformation.None,
        keyboardOptions = KeyboardOptions(
            keyboardType = if (isPassword) KeyboardType.Password else keyboardType
        ),
        shape = MaterialTheme.shapes.medium,
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = PfTextPrimary,
            unfocusedTextColor = PfTextPrimary,
            errorTextColor = PfTextPrimary,
            focusedContainerColor = PfSurface,
            unfocusedContainerColor = PfSurface,
            errorContainerColor = PfSurface,
            cursorColor = PfTeal,
            focusedBorderColor = PfTeal,
            unfocusedBorderColor = PfOutline,
            errorBorderColor = PfHpRed,
            focusedLabelColor = PfTeal,
            unfocusedLabelColor = PfTextSecondary,
            errorLabelColor = PfHpRed,
            errorSupportingTextColor = PfHpRed
        )
    )
}
