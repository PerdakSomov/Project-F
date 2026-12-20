package com.projectF.app.ui.components

import androidx.compose.foundation.layout.RowScope
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import com.projectF.app.ui.theme.PfSurface
import com.projectF.app.ui.theme.PfSurfaceVariant
import com.projectF.app.ui.theme.PfTeal
import com.projectF.app.ui.theme.PfTextSecondary

enum class BottomTab { DAILY_TASK, SPEND_POINTS, MENU }

/** Bottom navigation: Daily Task / Spend Points / Menu. selected = null means none is highlighted. */
@Composable
fun ProjectFBottomBar(
    onDailyTask: () -> Unit,
    onSpendPoints: () -> Unit,
    onMenu: () -> Unit,
    modifier: Modifier = Modifier,
    selected: BottomTab? = null
) {
    NavigationBar(
        modifier = modifier,
        containerColor = PfSurface
    ) {
        BarItem(
            icon = Icons.Default.DateRange,
            label = "Daily Task",
            selected = selected == BottomTab.DAILY_TASK,
            onClick = onDailyTask
        )
        BarItem(
            icon = Icons.Default.Star,
            label = "Spend Points",
            selected = selected == BottomTab.SPEND_POINTS,
            onClick = onSpendPoints
        )
        BarItem(
            icon = Icons.Default.Menu,
            label = "Menu",
            selected = selected == BottomTab.MENU,
            onClick = onMenu
        )
    }
}

@Composable
private fun RowScope.BarItem(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    NavigationBarItem(
        selected = selected,
        onClick = onClick,
        icon = { Icon(imageVector = icon, contentDescription = label) },
        label = { Text(text = label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        colors = NavigationBarItemDefaults.colors(
            selectedIconColor = PfTeal,
            selectedTextColor = PfTeal,
            unselectedIconColor = PfTextSecondary,
            unselectedTextColor = PfTextSecondary,
            indicatorColor = PfSurfaceVariant
        )
    )
}
