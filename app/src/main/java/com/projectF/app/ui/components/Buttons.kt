package com.projectF.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.projectF.app.ui.theme.PfHpRed
import com.projectF.app.ui.theme.PfOnTeal
import com.projectF.app.ui.theme.PfOutline
import com.projectF.app.ui.theme.PfSuccessGreen
import com.projectF.app.ui.theme.PfSurface
import com.projectF.app.ui.theme.PfSurfaceVariant
import com.projectF.app.ui.theme.PfTeal
import com.projectF.app.ui.theme.PfTextPrimary
import com.projectF.app.ui.theme.PfTextSecondary

/** Small secondary button (Settings, Profile...). Touch height is at least 48dp. */
@Composable
fun ProjectFChipButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(12.dp)
    Box(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(shape)
            .background(PfSurfaceVariant)
            .border(1.dp, PfOutline, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            color = PfTeal
        )
    }
}

/** Main full-width teal button (Confirm, Finish). */
@Composable
fun ProjectFPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val shape = RoundedCornerShape(14.dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .clip(shape)
            .background(if (enabled) PfTeal else PfTeal.copy(alpha = 0.35f))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.titleMedium,
            color = PfOnTeal
        )
    }
}

/** Small green square button with "+" or "+1". Disabled state turns grey. */
@Composable
fun ProjectFActionButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val shape = RoundedCornerShape(12.dp)
    Box(
        modifier = modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .clip(shape)
            .background(if (enabled) PfSuccessGreen else PfSurfaceVariant)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.titleMedium,
            color = if (enabled) PfOnTeal else PfTextSecondary
        )
    }
}

/** Full-width list button for Settings and Menu. danger = true makes it red. */
@Composable
fun ProjectFMenuButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    danger: Boolean = false,
    trailing: (@Composable () -> Unit)? = null
) {
    val shape = RoundedCornerShape(14.dp)
    val borderColor = if (danger) PfHpRed.copy(alpha = 0.6f) else PfOutline
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .clip(shape)
            .background(PfSurface)
            .border(1.dp, borderColor, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.titleMedium,
            color = if (danger) PfHpRed else PfTextPrimary,
            modifier = Modifier.weight(1f)
        )
        trailing?.invoke()
    }
}
