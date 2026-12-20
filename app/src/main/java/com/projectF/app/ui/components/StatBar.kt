package com.projectF.app.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.projectF.app.ui.theme.PfHpRed
import com.projectF.app.ui.theme.PfStaminaTeal
import com.projectF.app.ui.theme.PfSurfaceVariant
import com.projectF.app.ui.theme.ProjectFTheme

/** Rounded progress bar with a smooth animation. progress is 0f..1f. */
@Composable
fun ProjectFProgressBar(
    progress: Float,
    color: Color,
    modifier: Modifier = Modifier,
    height: Dp = 14.dp
) {
    val animated by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 600),
        label = "progress"
    )
    val shape = RoundedCornerShape(height / 2)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(shape)
            .background(PfSurfaceVariant)
    ) {
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth(animated)
                .clip(shape)
                .background(color)
        )
    }
}

/** Bar with a label on the left and "current / max" on the right (HP, Stamina). */
@Composable
fun StatBar(
    label: String,
    current: Int,
    max: Int,
    color: Color,
    modifier: Modifier = Modifier
) {
    val fraction = if (max > 0) current.toFloat() / max else 0f
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "$current / $max",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        ProjectFProgressBar(progress = fraction, color = color)
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0B1020)
@Composable
private fun StatBarPreview() {
    ProjectFTheme {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            StatBar(label = "HP", current = 500, max = 500, color = PfHpRed)
            StatBar(label = "STAMINA", current = 60, max = 100, color = PfStaminaTeal)
        }
    }
}
