package com.projectF.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.projectF.app.model.DailyItem
import com.projectF.app.model.formatAmount
import com.projectF.app.ui.components.ProjectFActionButton
import com.projectF.app.ui.components.ProjectFCard
import com.projectF.app.ui.components.ProjectFPrimaryButton
import com.projectF.app.ui.components.ProjectFProgressBar
import com.projectF.app.ui.components.ProjectFTopBar
import com.projectF.app.ui.components.ScreenBackground
import com.projectF.app.ui.theme.PfHpRed
import com.projectF.app.ui.theme.PfOnTeal
import com.projectF.app.ui.theme.PfOutline
import com.projectF.app.ui.theme.PfSuccessGreen
import com.projectF.app.ui.theme.PfSurface
import com.projectF.app.ui.theme.PfTeal
import com.projectF.app.ui.theme.PfTextPrimary
import com.projectF.app.ui.theme.PfTextSecondary

/**
 * Daily Task (workout) and Daily Quest (side quests) in one screen with a switch on top.
 * onAdd gets the id of the item whose "+" was pressed.
 */
@Composable
fun DailyTaskScreen(
    tasks: List<DailyItem>,
    quests: List<DailyItem>,
    locked: Boolean,
    canFinish: Boolean,
    statusMessage: String?,
    onAdd: (itemId: String) -> Unit,
    onFinish: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var tab by remember { mutableIntStateOf(0) }

    ScreenBackground(modifier) {
        ProjectFTopBar(title = "Daily", onBack = onBack)

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            TabSwitch(
                options = listOf("Daily Task", "Daily Quest"),
                selectedIndex = tab,
                onSelect = { tab = it }
            )

            val items = if (tab == 0) tasks else quests
            ProjectFCard(modifier = Modifier.fillMaxWidth()) {
                items.forEachIndexed { index, item ->
                    if (index > 0) Spacer(modifier = Modifier.height(16.dp))
                    DailyItemRow(item = item, locked = locked, onAdd = { onAdd(item.id) })
                }
            }

            if (statusMessage != null) {
                ProjectFCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = statusMessage,
                        style = MaterialTheme.typography.bodyLarge,
                        color = PfTeal
                    )
                }
            }

            if (tab == 0) {
                WarningCard("If you miss the daily tasks two days in a row, you will lose all your progress.")
            }
            Spacer(modifier = Modifier.height(4.dp))
        }

        Column(
            modifier = Modifier
                .padding(horizontal = 20.dp, vertical = 16.dp)
                .navigationBarsPadding()
        ) {
            ProjectFPrimaryButton(text = "Finish", onClick = onFinish, enabled = canFinish)
        }
    }
}

@Composable
private fun TabSwitch(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit
) {
    val shape = RoundedCornerShape(14.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(PfSurface)
            .border(1.dp, PfOutline, shape)
            .padding(4.dp)
    ) {
        options.forEachIndexed { index, label ->
            val selected = index == selectedIndex
            Box(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 44.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (selected) PfTeal else Color.Transparent)
                    .clickable { onSelect(index) },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge,
                    color = if (selected) PfOnTeal else PfTextSecondary
                )
            }
        }
    }
}

@Composable
private fun DailyItemRow(
    item: DailyItem,
    locked: Boolean,
    onAdd: () -> Unit
) {
    val barColor = if (item.isDone) PfSuccessGreen else PfTeal
    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(modifier = Modifier.weight(1f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = "${formatAmount(item.current, item.unit)} / " +
                        formatAmount(item.target, item.unit),
                    style = MaterialTheme.typography.labelLarge,
                    color = if (item.isDone) PfSuccessGreen else PfTextSecondary
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            ProjectFProgressBar(
                progress = item.current.toFloat() / item.target.coerceAtLeast(1),
                color = barColor,
                height = 8.dp
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        ProjectFActionButton(text = "+", onClick = onAdd, enabled = !item.isDone && !locked)
    }
}

@Composable
private fun WarningCard(message: String) {
    val shape = RoundedCornerShape(14.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(PfHpRed.copy(alpha = 0.12f))
            .border(1.dp, PfHpRed.copy(alpha = 0.5f), shape)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Default.Warning,
            contentDescription = null,
            tint = PfHpRed
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = PfTextPrimary
        )
    }
}
