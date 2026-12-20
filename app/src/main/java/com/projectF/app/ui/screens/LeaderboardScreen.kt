package com.projectF.app.ui.screens

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.projectF.app.model.LeaderboardEntry
import com.projectF.app.ui.components.ProjectFCard
import com.projectF.app.ui.components.ProjectFTopBar
import com.projectF.app.ui.components.ScreenBackground
import com.projectF.app.ui.theme.PfOutline
import com.projectF.app.ui.theme.PfTeal
import com.projectF.app.ui.theme.PfTextSecondary

@Composable
fun LeaderboardScreen(
    entries: List<LeaderboardEntry>,
    onBack: () -> Unit,
    loading: Boolean = false,
    error: String? = null,
    modifier: Modifier = Modifier
) {
    ScreenBackground(modifier) {
        ProjectFTopBar(title = "Leaderboard", onBack = onBack)

        ProjectFCard(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
                .padding(bottom = 16.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp)
            ) {
                HeaderCell(text = "№", modifier = Modifier.width(48.dp))
                HeaderCell(text = "Nickname", modifier = Modifier.weight(1f))
                HeaderCell(
                    text = "Level",
                    modifier = Modifier.width(64.dp),
                    align = TextAlign.End
                )
            }
            HorizontalDivider(color = PfOutline)

            if (loading || error != null || entries.isEmpty()) {
                Text(
                    text = error ?: if (loading) "Loading..." else "No players yet.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = PfTextSecondary,
                    modifier = Modifier.padding(top = 16.dp)
                )
            } else {
                LazyColumn(modifier = Modifier.weight(1f)) {
                    items(entries) { entry ->
                        LeaderboardRow(entry)
                        HorizontalDivider(color = PfOutline.copy(alpha = 0.5f))
                    }
                }
            }
        }
    }
}

@Composable
private fun HeaderCell(
    text: String,
    modifier: Modifier = Modifier,
    align: TextAlign = TextAlign.Start
) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
        color = PfTextSecondary,
        textAlign = align,
        modifier = modifier
    )
}

@Composable
private fun LeaderboardRow(entry: LeaderboardEntry) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "${entry.position}",
            style = MaterialTheme.typography.titleMedium,
            color = if (entry.position <= 3) PfTeal else PfTextSecondary,
            modifier = Modifier.width(48.dp)
        )
        Text(
            text = entry.nickname,
            style = MaterialTheme.typography.bodyLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = "${entry.level}",
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.End,
            modifier = Modifier.width(64.dp)
        )
    }
}
