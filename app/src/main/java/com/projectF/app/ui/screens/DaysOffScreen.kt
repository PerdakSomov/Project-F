package com.projectF.app.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.projectF.app.ui.components.ProjectFCard
import com.projectF.app.ui.components.ProjectFPrimaryButton
import com.projectF.app.ui.components.ProjectFTopBar
import com.projectF.app.ui.components.ScreenBackground
import com.projectF.app.ui.theme.PfOnTeal
import com.projectF.app.ui.theme.PfOutline
import com.projectF.app.ui.theme.PfSuccessGreen
import com.projectF.app.ui.theme.PfTextSecondary
import java.time.DayOfWeek

// Order as in the design: the week starts on Sunday.
private val WEEK_DAYS = listOf(
    DayOfWeek.SUNDAY,
    DayOfWeek.MONDAY,
    DayOfWeek.TUESDAY,
    DayOfWeek.WEDNESDAY,
    DayOfWeek.THURSDAY,
    DayOfWeek.FRIDAY,
    DayOfWeek.SATURDAY
)

/** onBack = null hides the back arrow (used during first-time setup). */
@Composable
fun DaysOffScreen(
    initialDaysOff: Set<DayOfWeek>,
    onConfirm: (Set<DayOfWeek>) -> Unit,
    onBack: (() -> Unit)?,
    modifier: Modifier = Modifier
) {
    var selected by remember { mutableStateOf(initialDaysOff) }

    ScreenBackground(modifier) {
        ProjectFTopBar(title = "Days Off", onBack = onBack)

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Enter your days off:",
                style = MaterialTheme.typography.bodyLarge,
                color = PfTextSecondary
            )

            ProjectFCard(modifier = Modifier.fillMaxWidth()) {
                WEEK_DAYS.forEach { day ->
                    val checked = day in selected
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                            .clickable {
                                selected = if (checked) selected - day else selected + day
                            },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = day.name.lowercase().replaceFirstChar { it.uppercase() },
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.weight(1f)
                        )
                        Checkbox(
                            checked = checked,
                            onCheckedChange = null,
                            colors = CheckboxDefaults.colors(
                                checkedColor = PfSuccessGreen,
                                uncheckedColor = PfOutline,
                                checkmarkColor = PfOnTeal
                            )
                        )
                    }
                }
            }
        }

        Column(
            modifier = Modifier
                .padding(horizontal = 20.dp, vertical = 16.dp)
                .navigationBarsPadding()
        ) {
            ProjectFPrimaryButton(text = "Confirm", onClick = { onConfirm(selected) })
        }
    }
}
