package com.projectF.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.projectF.app.model.PlayerState
import com.projectF.app.ui.components.ProjectFBottomBar
import com.projectF.app.ui.components.ProjectFCard
import com.projectF.app.ui.components.ProjectFChipButton
import com.projectF.app.ui.components.ProjectFProgressBar
import com.projectF.app.ui.components.StatBar
import com.projectF.app.ui.theme.PfBackground
import com.projectF.app.ui.theme.PfBackgroundBottom
import com.projectF.app.ui.theme.PfHpRed
import com.projectF.app.ui.theme.PfStaminaTeal
import com.projectF.app.ui.theme.PfTeal
import com.projectF.app.ui.theme.ProjectFTheme

@Composable
fun HomeScreen(
    player: PlayerState,
    onSettings: () -> Unit,
    onProfile: () -> Unit,
    onDailyTask: () -> Unit,
    onSpendPoints: () -> Unit,
    onMenu: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(PfBackground, PfBackgroundBottom)))
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            HeaderSection(
                player = player,
                onSettings = onSettings,
                onProfile = onProfile
            )

            ProjectFCard {
                StatBar(
                    label = "HP",
                    current = player.hp,
                    max = player.maxHp,
                    color = PfHpRed
                )
                Spacer(modifier = Modifier.height(16.dp))
                StatBar(
                    label = "STAMINA",
                    current = player.currentStamina,
                    max = player.maxStamina,
                    color = PfStaminaTeal
                )
            }

            AttributesCard(player = player)
        }

        ProjectFBottomBar(
            onDailyTask = onDailyTask,
            onSpendPoints = onSpendPoints,
            onMenu = onMenu
        )
    }
}

@Composable
private fun HeaderSection(
    player: PlayerState,
    onSettings: () -> Unit,
    onProfile: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "${player.level}",
                fontSize = 56.sp,
                fontWeight = FontWeight.Bold,
                color = PfTeal
            )
            Text(
                text = "LEVEL",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Spacer(modifier = Modifier.width(20.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "Rank: ${player.rank}",
                style = MaterialTheme.typography.titleMedium
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "XP: ${player.xp} / ${player.xpToNextLevel}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(8.dp))
            val xpFraction =
                if (player.xpToNextLevel > 0) player.xp.toFloat() / player.xpToNextLevel else 0f
            ProjectFProgressBar(
                progress = xpFraction,
                color = PfTeal,
                height = 8.dp
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            ProjectFChipButton(text = "Settings", onClick = onSettings)
            ProjectFChipButton(text = "Profile", onClick = onProfile)
        }
    }
}

@Composable
private fun AttributesCard(player: PlayerState) {
    ProjectFCard(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "Attributes",
            style = MaterialTheme.typography.titleMedium,
            color = PfTeal
        )
        Spacer(modifier = Modifier.height(12.dp))

        Row(modifier = Modifier.fillMaxWidth()) {
            AttributeCell("STRENGTH", player.stats.strength, Modifier.weight(1f))
            AttributeCell("STAMINA", player.stats.stamina, Modifier.weight(1f))
        }
        Spacer(modifier = Modifier.height(16.dp))
        Row(modifier = Modifier.fillMaxWidth()) {
            AttributeCell("AGILITY", player.stats.agility, Modifier.weight(1f))
            AttributeCell("INTELLIGENCE", player.stats.intelligence, Modifier.weight(1f))
        }
        Spacer(modifier = Modifier.height(16.dp))
        Row(modifier = Modifier.fillMaxWidth()) {
            AttributeCell("SENSE", player.stats.sense, Modifier.weight(1f))
            AttributeCell(
                label = "FREE POINTS",
                value = player.freePoints,
                modifier = Modifier.weight(1f),
                valueColor = if (player.freePoints > 0) PfTeal else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun AttributeCell(
    label: String,
    value: Int,
    modifier: Modifier = Modifier,
    valueColor: Color = MaterialTheme.colorScheme.onSurface
) {
    Column(modifier = modifier) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = "$value",
            style = MaterialTheme.typography.titleLarge,
            color = valueColor
        )
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 780)
@Composable
private fun HomeScreenPreview() {
    ProjectFTheme {
        HomeScreen(
            player = PlayerState(),
            onSettings = {},
            onProfile = {},
            onDailyTask = {},
            onSpendPoints = {},
            onMenu = {}
        )
    }
}
