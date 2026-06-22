package com.anil.travelgenieai.presentation.planner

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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material.icons.outlined.BeachAccess
import androidx.compose.material.icons.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Museum
import androidx.compose.material.icons.outlined.Park
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material.icons.outlined.Terrain
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.anil.travelgenieai.ui.theme.Dimens
import com.anil.travelgenieai.ui.theme.Gray200
import com.anil.travelgenieai.ui.theme.TravelGenieAITheme

private val FieldShape = RoundedCornerShape(14.dp)

private data class InterestOption(
    val id: String,
    val label: String,
    val icon: ImageVector
)

private val interestOptions = listOf(
    InterestOption("adventure", "Adventure", Icons.Outlined.Terrain),
    InterestOption("beach", "Beach", Icons.Outlined.BeachAccess),
    InterestOption("culture", "Culture", Icons.Outlined.Museum),
    InterestOption("food", "Food", Icons.Outlined.Restaurant),
    InterestOption("nature", "Nature", Icons.Outlined.Park)
)

private val travelerChoices = listOf(
    "1 Adult",
    "2 Adults",
    "2 Adults, 1 Child",
    "2 Adults, 2 Children",
    "3+ Adults"
)

private val budgetChoices = listOf(
    "$500",
    "$1,000",
    "$2,000",
    "$3,500",
    "$5,000+"
)

/**
 * Create-new-trip form for use inside [androidx.compose.material3.ModalBottomSheet].
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlanNewTripScreen(
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    /** When opened from a destination (e.g. detail), pre-fills the destination field. */
    initialDestination: String? = null,
    onGenerateItinerary: () -> Unit = {}
) {
    var destination by remember(initialDestination) {
        mutableStateOf(initialDestination ?: "Bali, Indonesia")
    }
    var dayCount by remember { mutableIntStateOf(5) }
    var travelers by remember { mutableStateOf("2 Adults") }
    var budget by remember { mutableStateOf("$1,000") }
    var selectedInterestIds by remember {
        mutableStateOf(setOf("beach"))
    }

    var travelersMenuExpanded by remember { mutableStateOf(false) }
    var budgetMenuExpanded by remember { mutableStateOf(false) }

    val scroll = rememberScrollState()
    val borderColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.9f)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(scroll)
            .padding(horizontal = Dimens.space16)
            .navigationBarsPadding()
            .padding(bottom = Dimens.space24)
    ) {
        // Header: back + title
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = Dimens.space8)
        ) {
            IconButton(
                onClick = onClose,
                modifier = Modifier.align(Alignment.CenterStart)
            ) {
                Icon(
                    imageVector = Icons.Outlined.ArrowBack,
                    contentDescription = "Back",
                    tint = MaterialTheme.colorScheme.onSurface
                )
            }
            Text(
                text = "Create New Trip",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.align(Alignment.Center)
            )
        }

        Spacer(modifier = Modifier.height(Dimens.space8))
        Divider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
        Spacer(modifier = Modifier.height(Dimens.space24))

        // Destination
        FieldLabel("Destination")
        Spacer(modifier = Modifier.height(Dimens.space8))
        SelectableFieldRow(
            value = destination,
            borderColor = borderColor,
            onClick = { /* TODO: open destination picker */ },
            trailingIcon = {
                Icon(
                    imageVector = Icons.Outlined.KeyboardArrowRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        )

        Spacer(modifier = Modifier.height(Dimens.space24))

        // Number of days (stepper)
        FieldLabel("Number of Days")
        Spacer(modifier = Modifier.height(Dimens.space8))
        DayStepperRow(
            dayCount = dayCount,
            borderColor = borderColor,
            onDecrement = { if (dayCount > 1) dayCount-- },
            onIncrement = { if (dayCount < 30) dayCount++ }
        )

        Spacer(modifier = Modifier.height(Dimens.space24))

        // Travelers
        FieldLabel("Travelers")
        Spacer(modifier = Modifier.height(Dimens.space8))
        ExposedDropdownMenuBox(
            expanded = travelersMenuExpanded,
            onExpandedChange = { travelersMenuExpanded = it }
        ) {
            OutlinedTextField(
                value = travelers,
                onValueChange = {},
                readOnly = true,
                singleLine = true,
                trailingIcon = {
                    ExposedDropdownMenuDefaults.TrailingIcon(expanded = travelersMenuExpanded)
                },
                modifier = Modifier
                    .menuAnchor()
                    .fillMaxWidth(),
                shape = FieldShape,
                textStyle = MaterialTheme.typography.bodyLarge,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                    focusedBorderColor = borderColor,
                    unfocusedBorderColor = borderColor
                )
            )
            DropdownMenu(
                expanded = travelersMenuExpanded,
                onDismissRequest = { travelersMenuExpanded = false }
            ) {
                travelerChoices.forEach { choice ->
                    DropdownMenuItem(
                        text = { Text(choice) },
                        onClick = {
                            travelers = choice
                            travelersMenuExpanded = false
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(Dimens.space24))

        // Budget
        FieldLabel("Budget (per person)")
        Spacer(modifier = Modifier.height(Dimens.space8))
        ExposedDropdownMenuBox(
            expanded = budgetMenuExpanded,
            onExpandedChange = { budgetMenuExpanded = it }
        ) {
            OutlinedTextField(
                value = budget,
                onValueChange = {},
                readOnly = true,
                singleLine = true,
                trailingIcon = {
                    ExposedDropdownMenuDefaults.TrailingIcon(expanded = budgetMenuExpanded)
                },
                modifier = Modifier
                    .menuAnchor()
                    .fillMaxWidth(),
                shape = FieldShape,
                textStyle = MaterialTheme.typography.bodyLarge,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                    focusedBorderColor = borderColor,
                    unfocusedBorderColor = borderColor
                )
            )
            DropdownMenu(
                expanded = budgetMenuExpanded,
                onDismissRequest = { budgetMenuExpanded = false }
            ) {
                budgetChoices.forEach { choice ->
                    DropdownMenuItem(
                        text = { Text(choice) },
                        onClick = {
                            budget = choice
                            budgetMenuExpanded = false
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(Dimens.space24))

        // Interests
        Text(
            text = "Interests (Select all that apply)",
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(modifier = Modifier.height(Dimens.space12))
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(Dimens.space8)
        ) {
            items(interestOptions, key = { it.id }) { option ->
                InterestChip(
                    label = option.label,
                    icon = option.icon,
                    selected = option.id in selectedInterestIds,
                    onClick = {
                        selectedInterestIds = if (option.id in selectedInterestIds) {
                            selectedInterestIds - option.id
                        } else {
                            selectedInterestIds + option.id
                        }
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(Dimens.space24))

        Button(
            onClick = onGenerateItinerary,
            modifier = Modifier
                .fillMaxWidth()
                .height(Dimens.buttonHeight),
            shape = MaterialTheme.shapes.large,
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            )
        ) {
            Text(
                text = "Generate Itinerary",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun FieldLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium,
        fontWeight = FontWeight.Medium,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

@Composable
private fun SelectableFieldRow(
    value: String,
    borderColor: Color,
    onClick: () -> Unit,
    trailingIcon: @Composable () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(FieldShape)
            .border(1.dp, borderColor, FieldShape)
            .clickable(onClick = onClick),
        shape = FieldShape,
        color = MaterialTheme.colorScheme.surface
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Dimens.space16, vertical = Dimens.space16),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            trailingIcon()
        }
    }
}

@Composable
private fun DayStepperRow(
    dayCount: Int,
    borderColor: Color,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(FieldShape)
            .border(1.dp, borderColor, FieldShape),
        shape = FieldShape,
        color = MaterialTheme.colorScheme.surface
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = Dimens.space4),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(onClick = onDecrement) {
                Icon(
                    imageVector = Icons.Outlined.Remove,
                    contentDescription = "Decrease days",
                    tint = MaterialTheme.colorScheme.onSurface
                )
            }
            Text(
                text = dayCount.toString(),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            IconButton(onClick = onIncrement) {
                Icon(
                    imageVector = Icons.Outlined.Add,
                    contentDescription = "Increase days",
                    tint = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

@Composable
private fun InterestChip(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit
) {
    val bg = if (selected) {
        MaterialTheme.colorScheme.primary
    } else {
        Gray200
    }
    val fg = if (selected) {
        MaterialTheme.colorScheme.onPrimary
    } else {
        MaterialTheme.colorScheme.onSurface
    }
    val chipShape = RoundedCornerShape(14.dp)
    Column(
        modifier = Modifier
            .widthIn(min = 76.dp)
            .clip(chipShape)
            .background(bg)
            .clickable(onClick = onClick)
            .padding(horizontal = Dimens.space12, vertical = Dimens.space12),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Dimens.space4)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(28.dp),
            tint = fg
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Medium,
            color = fg
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun PlanNewTripScreenPreview() {
    TravelGenieAITheme {
        Surface {
            PlanNewTripScreen(onClose = {})
        }
    }
}
