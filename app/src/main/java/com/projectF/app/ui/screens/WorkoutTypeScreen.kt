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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.projectF.app.model.DEFAULT_PROGRAMS
import com.projectF.app.model.ExerciseDef
import com.projectF.app.model.WorkoutProgram
import com.projectF.app.model.formatAmount
import com.projectF.app.ui.components.ProjectFActionButton
import com.projectF.app.ui.components.ProjectFCard
import com.projectF.app.ui.components.ProjectFChipButton
import com.projectF.app.ui.components.ProjectFTopBar
import com.projectF.app.ui.components.ScreenBackground
import com.projectF.app.ui.theme.PfTeal
import com.projectF.app.ui.theme.PfTextSecondary
import com.projectF.app.ui.theme.ProjectFTheme

/**
 * Shows every workout program with its exercises, so the player sees what they switch to.
 * direction in onAdjust: +1 = one step more, -1 = one step less (5 reps / 30 sec).
 */
@Composable
fun WorkoutTypeScreen(
    programs: List<WorkoutProgram>,
    equippedId: String,
    onEquip: (programId: String) -> Unit,
    onAdjust: (programId: String, exerciseId: String, direction: Int) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    ScreenBackground(modifier) {
        ProjectFTopBar(title = "Workout Type", onBack = onBack)

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(20.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Changes apply right away if you haven't started today's tasks. " +
                    "Otherwise they start tomorrow.",
                style = MaterialTheme.typography.bodyMedium,
                color = PfTextSecondary
            )

            programs.forEach { program ->
                ProgramCard(
                    program = program,
                    equipped = program.id == equippedId,
                    onEquip = { onEquip(program.id) },
                    onAdjust = { exerciseId, direction ->
                        onAdjust(program.id, exerciseId, direction)
                    }
                )
            }
        }
    }
}

@Composable
private fun ProgramCard(
    program: WorkoutProgram,
    equipped: Boolean,
    onEquip: () -> Unit,
    onAdjust: (exerciseId: String, direction: Int) -> Unit
) {
    ProjectFCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = program.name,
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.weight(1f)
            )
            if (equipped) {
                Text(
                    text = "Equipped",
                    style = MaterialTheme.typography.labelLarge,
                    color = PfTeal
                )
            } else {
                ProjectFChipButton(text = "Equip", onClick = onEquip)
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = program.description,
            style = MaterialTheme.typography.bodyMedium,
            color = PfTextSecondary
        )
        Spacer(modifier = Modifier.height(12.dp))

        program.exercises.forEachIndexed { index, exercise ->
            if (index > 0) Spacer(modifier = Modifier.height(8.dp))
            ExerciseRow(
                exercise = exercise,
                onMinus = { onAdjust(exercise.id, -1) },
                onPlus = { onAdjust(exercise.id, 1) }
            )
        }
    }
}

@Composable
private fun ExerciseRow(
    exercise: ExerciseDef,
    onMinus: () -> Unit,
    onPlus: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = exercise.title,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.weight(1f)
        )
        ProjectFActionButton(
            text = "-",
            onClick = onMinus,
            enabled = exercise.target > exercise.step
        )
        Text(
            text = formatAmount(exercise.target, exercise.unit),
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center,
            modifier = Modifier.width(72.dp)
        )
        ProjectFActionButton(text = "+", onClick = onPlus)
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 900)
@Composable
private fun WorkoutTypePreview() {
    ProjectFTheme {
        WorkoutTypeScreen(
            programs = DEFAULT_PROGRAMS,
            equippedId = "classic",
            onEquip = {},
            onAdjust = { _, _, _ -> },
            onBack = {}
        )
    }
}
