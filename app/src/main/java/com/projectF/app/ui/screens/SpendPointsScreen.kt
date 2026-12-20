package com.projectF.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.projectF.app.model.Attribute
import com.projectF.app.model.PlayerState
import com.projectF.app.ui.components.ProjectFActionButton
import com.projectF.app.ui.components.ProjectFCard
import com.projectF.app.ui.components.ProjectFTopBar
import com.projectF.app.ui.components.ScreenBackground
import com.projectF.app.ui.theme.PfTeal
import com.projectF.app.ui.theme.PfTextSecondary

@Composable
fun SpendPointsScreen(
    player: PlayerState,
    onSpend: (Attribute) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    ScreenBackground(modifier) {
        ProjectFTopBar(title = "Spend Points", onBack = onBack)

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(20.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            ProjectFCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Free Points",
                        style = MaterialTheme.typography.titleMedium,
                        color = PfTextSecondary,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "${player.freePoints}",
                        style = MaterialTheme.typography.headlineMedium,
                        color = PfTeal
                    )
                }
            }

            ProjectFCard(modifier = Modifier.fillMaxWidth()) {
                Attribute.entries.forEachIndexed { index, attribute ->
                    if (index > 0) Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = attribute.label,
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "${player.stats.valueFor(attribute)}",
                            style = MaterialTheme.typography.titleLarge
                        )
                        Spacer(modifier = Modifier.width(16.dp))
                        ProjectFActionButton(
                            text = "+1",
                            onClick = { onSpend(attribute) },
                            enabled = player.freePoints > 0
                        )
                    }
                }
            }
        }
    }
}
