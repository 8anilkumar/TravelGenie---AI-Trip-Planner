package com.anil.travelgenieai.navigation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.anil.travelgenieai.ui.theme.Dimens

/** Light-theme dock (matches reference); dark uses M3 surfaces. */
private val DockBackgroundLight = Color(0xFFF8F8FA)
private val DockStrokeLight = Color(0xFFE4E4EA)
private val SelectedPillLight = Color(0xFFD6D0F2)
private val SelectedContentLight = Color(0xFF4338CA)
private val UnselectedLight = Color(0xFF616161)

private val DockShape = RoundedCornerShape(28.dp)
private val SelectedPillShape = RoundedCornerShape(18.dp)

/**
 * Bottom tabs as an enum so each tab is a stable, non-null constant (avoids M3 NavigationBar NPEs
 * seen with nested sealed/object destinations on some devices).
 * Plan / new trip is opened from the floating action button, not a tab.
 */
enum class BottomNavDestination(
    val route: String,
    val label: String,
    val icon: ImageVector
) {
    HOME("home", "Home", Icons.Filled.Home),
    EXPLORE("explore", "Explore", Icons.Filled.Explore),
    SAVED("saved", "Saved", Icons.Filled.Bookmark),
    PROFILE("profile", "Profile", Icons.Filled.Person);

    companion object {
        fun fromRoute(route: String?): BottomNavDestination =
            entries.firstOrNull { it.route == route } ?: HOME
    }
}

@Composable
private fun BottomTabSlot(
    tab: BottomNavDestination,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val dark = isSystemInDarkTheme()
    val unselectedColor = if (dark) {
        MaterialTheme.colorScheme.onSurfaceVariant
    } else {
        UnselectedLight
    }
    val pillColor = if (dark) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        SelectedPillLight
    }
    val selectedContentColor = if (dark) {
        MaterialTheme.colorScheme.onPrimaryContainer
    } else {
        SelectedContentLight
    }
    val iconTint = if (selected) selectedContentColor else unselectedColor
    val labelColor = if (selected) selectedContentColor else unselectedColor

    val interactionSource = remember { MutableInteractionSource() }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = Dimens.space4, vertical = Dimens.space4),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .clip(SelectedPillShape)
                .then(
                    if (selected) {
                        Modifier.background(pillColor)
                    } else {
                        Modifier
                    }
                )
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    onClick = onClick
                )
                .padding(horizontal = Dimens.space16, vertical = 10.dp)
        ) {
            Icon(
                imageVector = tab.icon,
                contentDescription = tab.label,
                tint = iconTint,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = tab.label,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Medium),
                color = labelColor
            )
        }
    }
}

@Composable
fun TravelGenieBottomBar(
    selectedRoute: String,
    onTabSelected: (BottomNavDestination) -> Unit,
    modifier: Modifier = Modifier
) {
    val dark = isSystemInDarkTheme()
    val dockColor = if (dark) {
        MaterialTheme.colorScheme.surfaceVariant
    } else {
        DockBackgroundLight
    }
    val strokeColor = if (dark) {
        MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
    } else {
        DockStrokeLight
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = DockShape,
            color = dockColor,
            tonalElevation = 0.dp,
            shadowElevation = 8.dp,
            border = BorderStroke(1.dp, strokeColor)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = Dimens.space8, vertical = Dimens.space8),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                BottomNavDestination.entries.forEach { tab ->
                    BottomTabSlot(
                        tab = tab,
                        selected = tab.route == selectedRoute,
                        onClick = { onTabSelected(tab) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}
