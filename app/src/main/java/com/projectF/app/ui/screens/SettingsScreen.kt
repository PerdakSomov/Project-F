package com.projectF.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.projectF.app.ui.components.ProjectFChangeEmailDialog
import com.projectF.app.ui.components.ProjectFInfoDialog
import com.projectF.app.ui.components.ProjectFInputDialog
import com.projectF.app.ui.components.ProjectFMenuButton
import com.projectF.app.ui.components.ProjectFPasswordConfirmDialog
import com.projectF.app.ui.components.ProjectFTopBar
import com.projectF.app.ui.components.ScreenBackground
import com.projectF.app.ui.theme.PfOnTeal
import com.projectF.app.ui.theme.PfOutline
import com.projectF.app.ui.theme.PfSurfaceVariant
import com.projectF.app.ui.theme.PfTeal
import com.projectF.app.ui.theme.PfTextSecondary

private enum class SettingsDialog { NICKNAME, NICKNAME_LOCKED, EMAIL, EMAIL_SENT, DELETE }

/**
 * nicknameDaysLeft: 0 = nickname can be changed now, otherwise days until it can.
 * onChangeEmail and onDeleteAccount do their work and report back through onResult:
 * null = success, otherwise an error text for the dialog.
 */
@Composable
fun SettingsScreen(
    nickname: String,
    nicknameDaysLeft: Int,
    anonymousMode: Boolean,
    onChangeNickname: (String) -> Unit,
    onChangeEmail: (
        email: String,
        password: String,
        onResult: (error: String?) -> Unit
    ) -> Unit,
    onAnonymousModeChange: (Boolean) -> Unit,
    onChangeWorkoutType: () -> Unit,
    onChangeDaysOff: () -> Unit,
    onLogout: () -> Unit,
    onDeleteAccount: (password: String, onResult: (error: String?) -> Unit) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var dialog by remember { mutableStateOf<SettingsDialog?>(null) }

    ScreenBackground(modifier) {
        ProjectFTopBar(title = "Settings", onBack = onBack)

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(20.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ProjectFMenuButton(
                text = "Change Nickname",
                onClick = {
                    dialog = if (nicknameDaysLeft > 0) {
                        SettingsDialog.NICKNAME_LOCKED
                    } else {
                        SettingsDialog.NICKNAME
                    }
                }
            )
            ProjectFMenuButton(
                text = "Change Email",
                onClick = { dialog = SettingsDialog.EMAIL }
            )
            ProjectFMenuButton(
                text = "Anonymous Mode",
                onClick = { onAnonymousModeChange(!anonymousMode) },
                trailing = {
                    Switch(
                        checked = anonymousMode,
                        onCheckedChange = null,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = PfOnTeal,
                            checkedTrackColor = PfTeal,
                            uncheckedThumbColor = PfTextSecondary,
                            uncheckedTrackColor = PfSurfaceVariant,
                            uncheckedBorderColor = PfOutline
                        )
                    )
                }
            )
            ProjectFMenuButton(
                text = "Change Workout Type",
                onClick = onChangeWorkoutType
            )
            ProjectFMenuButton(
                text = "Days Off",
                onClick = onChangeDaysOff
            )
            ProjectFMenuButton(
                text = "Log Out",
                onClick = onLogout
            )
            Spacer(modifier = Modifier.height(12.dp))
            ProjectFMenuButton(
                text = "Delete Account",
                onClick = { dialog = SettingsDialog.DELETE },
                danger = true
            )
        }
    }

    when (dialog) {
        SettingsDialog.NICKNAME -> ProjectFInputDialog(
            title = "Change Nickname",
            label = "Nickname",
            initialValue = nickname,
            onConfirm = {
                onChangeNickname(it)
                dialog = null
            },
            onDismiss = { dialog = null }
        )

        SettingsDialog.NICKNAME_LOCKED -> ProjectFInfoDialog(
            title = "Nickname locked",
            message = "You can change your nickname once every 5 days. " +
                "Try again in $nicknameDaysLeft day(s).",
            onDismiss = { dialog = null }
        )

        SettingsDialog.EMAIL -> ProjectFChangeEmailDialog(
            onConfirm = { newEmail, password, onResult ->
                onChangeEmail(newEmail, password) { error ->
                    if (error == null) {
                        dialog = SettingsDialog.EMAIL_SENT
                    } else {
                        onResult(error)
                    }
                }
            },
            onDismiss = { dialog = null }
        )

        SettingsDialog.EMAIL_SENT -> ProjectFInfoDialog(
            title = "Check your inbox",
            message = "We sent a confirmation link to your new email. " +
                "Your email changes after you open that link.",
            onDismiss = { dialog = null }
        )

        SettingsDialog.DELETE -> ProjectFPasswordConfirmDialog(
            title = "Delete Account",
            message = "All your progress will be lost. This cannot be undone. " +
                "Enter your password to confirm.",
            confirmText = "Delete",
            danger = true,
            onConfirm = { password, onResult ->
                onDeleteAccount(password) { error ->
                    if (error == null) {
                        dialog = null
                    } else {
                        onResult(error)
                    }
                }
            },
            onDismiss = { dialog = null }
        )

        null -> Unit
    }
}
