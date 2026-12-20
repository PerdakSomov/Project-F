package com.projectF.app.ui.screens

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.projectF.app.model.DailyItem
import com.projectF.app.model.LeaderboardEntry
import com.projectF.app.model.PlayerState
import com.projectF.app.ui.theme.ProjectFTheme
import java.time.DayOfWeek

// Previews for Android Studio only (they are not part of the running app).

private val previewTasks = listOf(
    DailyItem("pushups", "Diamond Pushups", 12, 60),
    DailyItem("situps", "Sit Ups", 60, 60),
    DailyItem("squats", "Squats", 0, 80),
    DailyItem("run", "Outside Run (KM)", 1, 2)
)

private val previewQuests = listOf(
    DailyItem("water", "Drink Water (Liters)", 1, 2),
    DailyItem("plank", "Hold A Plank (Minutes)", 0, 2)
)

@Preview(showBackground = true, widthDp = 360, heightDp = 780)
@Composable
private fun DailyTaskPreview() {
    ProjectFTheme {
        DailyTaskScreen(
            tasks = previewTasks,
            quests = previewQuests,
            locked = false,
            canFinish = false,
            statusMessage = null,
            onAdd = {},
            onFinish = {},
            onBack = {}
        )
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 780)
@Composable
private fun SpendPointsPreview() {
    ProjectFTheme {
        SpendPointsScreen(player = PlayerState(), onSpend = {}, onBack = {})
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 780)
@Composable
private fun ProfilePreview() {
    ProjectFTheme {
        ProfileScreen(player = PlayerState(), onBack = {})
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 780)
@Composable
private fun SettingsPreview() {
    ProjectFTheme {
        SettingsScreen(
            nickname = "Player",
            nicknameDaysLeft = 0,
            anonymousMode = false,
            onChangeNickname = {},
            onChangeEmail = { _, _, _ -> },
            onLogout = {},
            onAnonymousModeChange = {},
            onChangeWorkoutType = {},
            onChangeDaysOff = {},
            onDeleteAccount = { _, _ -> },
            onBack = {}
        )
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 780)
@Composable
private fun MenuPreview() {
    ProjectFTheme {
        MenuScreen(onLeaderboard = {}, onBack = {})
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 780)
@Composable
private fun LeaderboardPreview() {
    ProjectFTheme {
        LeaderboardScreen(
            entries = listOf(
                LeaderboardEntry(1, "Sample Hunter", 12),
                LeaderboardEntry(2, "Sample Runner", 9),
                LeaderboardEntry(3, "Sample Lifter", 7),
                LeaderboardEntry(4, "Player", 1)
            ),
            onBack = {}
        )
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 780)
@Composable
private fun RegistrationPreview() {
    ProjectFTheme {
        RegistrationScreen(onConfirm = { _, _, _, _ -> }, onLogin = {})
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 780)
@Composable
private fun DaysOffPreview() {
    ProjectFTheme {
        DaysOffScreen(
            initialDaysOff = setOf(DayOfWeek.SUNDAY),
            onConfirm = {},
            onBack = {}
        )
    }
}
