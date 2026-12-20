package com.projectF.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.projectF.app.model.DEFAULT_PROGRAMS
import com.projectF.app.model.PlayerState
import com.projectF.app.model.formatAmount
import com.projectF.app.ui.components.ProjectFCard
import com.projectF.app.ui.components.ProjectFTopBar
import com.projectF.app.ui.components.ScreenBackground
import com.projectF.app.ui.theme.PfHpRed
import com.projectF.app.ui.theme.PfStaminaTeal
import com.projectF.app.ui.theme.PfTeal
import com.projectF.app.ui.theme.PfTextPrimary
import com.projectF.app.ui.theme.PfTextSecondary

@Composable
fun ProfileScreen(
    player: PlayerState,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    ScreenBackground(modifier) {
        ProjectFTopBar(title = "Profile", onBack = onBack)

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(20.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            ProjectFCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = player.nickname,
                    style = MaterialTheme.typography.headlineLarge
                )
                Spacer(modifier = Modifier.height(12.dp))
                InfoRow(label = "Level", value = "${player.level}")
                Spacer(modifier = Modifier.height(8.dp))
                InfoRow(label = "Rank", value = player.rank)
                Spacer(modifier = Modifier.height(8.dp))
                InfoRow(
                    label = "Streak",
                    value = "${player.streakDays} Days In A Row",
                    valueColor = PfTeal
                )
            }

            // One card per program (Classic first, then Calisthenics), a total per exercise.
            DEFAULT_PROGRAMS.forEach { program ->
                ProjectFCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "${program.name} · Total",
                        style = MaterialTheme.typography.titleMedium,
                        color = PfTeal
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    program.exercises.forEachIndexed { index, exercise ->
                        if (index > 0) Spacer(modifier = Modifier.height(8.dp))
                        InfoRow(
                            label = exercise.title,
                            value = formatAmount(player.total(exercise.id), exercise.unit)
                        )
                    }
                }
            }

            ProjectFCard(modifier = Modifier.fillMaxWidth()) {
                InfoRow(
                    label = "Player Health",
                    value = "${player.maxHp}",
                    valueColor = PfHpRed
                )
                Spacer(modifier = Modifier.height(8.dp))
                InfoRow(
                    label = "Player Stamina",
                    value = "${player.maxStamina}",
                    valueColor = PfStaminaTeal
                )
            }
        }
    }
}

@Composable
private fun InfoRow(
    label: String,
    value: String,
    valueColor: Color = PfTextPrimary
) {
    Row(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = PfTextSecondary,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            color = valueColor
        )
    }
}
