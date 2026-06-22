package com.anil.travelgenieai.presentation.planner

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.clickable
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.anil.travelgenieai.ui.theme.Dimens
import com.anil.travelgenieai.ui.theme.TravelGenieAITheme

private val RouteDotGreen = Color(0xFF22C55E)

data class ItineraryActivity(
    val time: String,
    val title: String,
    val subtitle: String,
    val heroImageUrl: String? = null,
    val timeRange: String? = null,
    val durationLabel: String? = null,
    val description: String? = null,
    val tags: List<String> = emptyList(),
)

private data class ItineraryDayTab(
    val tabLabel: String,
    val sectionTitle: String,
    val activities: List<ItineraryActivity>
)

private fun baliSampleDays(): List<ItineraryDayTab> = listOf(
    ItineraryDayTab(
        tabLabel = "Day 1",
        sectionTitle = "Day 1 - 12 May",
        activities = listOf(
            ItineraryActivity("08.00", "Arrive in Bali", "Ngurah Rai International Airport"),
            ItineraryActivity(
                time = "09:00",
                title = "Uluwatu Temple",
                subtitle = "Stunning cliff and ocean view",
                heroImageUrl = "https://images.unsplash.com/photo-1537996194471-e657cf97594e?w=1200&q=80",
                timeRange = "09:00 - 11:00",
                durationLabel = "2h",
                description = "Famous sea temple located on a cliff with breathtaking ocean views.",
                tags = listOf("Temple", "View", "Photography")
            ),
            ItineraryActivity("11:30", "Lunch at Local Restaurant", "Enjoy authentic Balinese food"),
            ItineraryActivity("15.00", "Padang Padang Beach", "Relax and enjoy the beach"),
            ItineraryActivity("19.00", "Kecak Fire Dance", "Experience Balinese culture")
        )
    ),
    ItineraryDayTab(
        tabLabel = "Day 2",
        sectionTitle = "Day 2 - 13 May",
        activities = listOf(
            ItineraryActivity("08.00", "Breakfast at hotel", "Tropical fruit and coffee"),
            ItineraryActivity("10.00", "Tegallalang Rice Terraces", "Scenic walks and swings"),
            ItineraryActivity("14.00", "Ubud art market", "Souvenirs and local crafts"),
            ItineraryActivity("17.00", "Campuhan Ridge Walk", "Sunset stroll")
        )
    ),
    ItineraryDayTab(
        tabLabel = "Day 3",
        sectionTitle = "Day 3 - 14 May",
        activities = listOf(
            ItineraryActivity("09.00", "Snorkeling trip", "Crystal-clear water"),
            ItineraryActivity("13.00", "Seafood lunch", "Harbour-side dining"),
            ItineraryActivity("16.00", "Spa session", "Traditional massage")
        )
    ),
    ItineraryDayTab(
        tabLabel = "Day 4",
        sectionTitle = "Day 4 - 15 May",
        activities = listOf(
            ItineraryActivity("10.00", "Temple visit", "Sacred water blessing"),
            ItineraryActivity("15.00", "Beach club", "Loungers and music")
        )
    ),
    ItineraryDayTab(
        tabLabel = "Day 5",
        sectionTitle = "Day 5 - 16 May",
        activities = listOf(
            ItineraryActivity("09.00", "Checkout & brunch", "Last local bites"),
            ItineraryActivity("12.00", "Airport transfer", "Ngurah Rai International Airport")
        )
    )
)

/**
 * Full itinerary view after AI generation (tabs by day, timeline, map / details actions).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GenerateItineraryScreen(
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    tripTitle: String = "Bali Getaway",
    tripDatesSummary: String = "12 - 16 May 2024 - 5 Days",
    onMapView: () -> Unit = {},
    onViewDetails: (DayDetailUiState) -> Unit = {},
    onActivityMenuClick: (ItineraryActivity) -> Unit = {}
) {
    val days = remember { baliSampleDays() }
    var selectedDayIndex by remember { mutableIntStateOf(0) }
    var selectedActivityIndex by remember { mutableIntStateOf(1) }
    val currentDay = days[selectedDayIndex]

    LaunchedEffect(selectedDayIndex) {
        val count = days[selectedDayIndex].activities.size
        selectedActivityIndex = minOf(1, (count - 1).coerceAtLeast(0))
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .fillMaxHeight()
            .navigationBarsPadding()
    ) {
        // Header (back + centered title + subtitle)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Dimens.space4, vertical = Dimens.space8),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onClose) {
                Icon(
                    imageVector = Icons.Outlined.ArrowBack,
                    contentDescription = "Back",
                    tint = MaterialTheme.colorScheme.onSurface
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = tripTitle,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(modifier = Modifier.height(Dimens.space4))
                Text(
                    text = tripDatesSummary,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.width(48.dp))
        }

        Divider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))

        ScrollableTabRow(
            selectedTabIndex = selectedDayIndex,
            edgePadding = Dimens.space16,
            indicator = { tabPositions ->
                if (selectedDayIndex < tabPositions.size) {
                    TabRowDefaults.Indicator(
                        modifier = Modifier.tabIndicatorOffset(tabPositions[selectedDayIndex]),
                        height = 3.dp,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            },
            divider = {}
        ) {
            days.forEachIndexed { index, day ->
                Tab(
                    selected = selectedDayIndex == index,
                    onClick = { selectedDayIndex = index },
                    text = {
                        Text(
                            text = day.tabLabel,
                            fontWeight = if (selectedDayIndex == index) FontWeight.SemiBold else FontWeight.Normal
                        )
                    },
                    selectedContentColor = MaterialTheme.colorScheme.primary,
                    unselectedContentColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Text(
            text = currentDay.sectionTitle,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(horizontal = Dimens.space16, vertical = Dimens.space12)
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(horizontal = Dimens.space16)
        ) {
            itemsIndexed(
                items = currentDay.activities,
                key = { index, act -> "${currentDay.sectionTitle}_${index}_${act.time}_${act.title}" }
            ) { index, activity ->
                ItineraryActivityRow(
                    activity = activity,
                    isSelected = index == selectedActivityIndex,
                    onRowClick = { selectedActivityIndex = index },
                    onMenuClick = { onActivityMenuClick(activity) }
                )
                Divider(
                    modifier = Modifier.padding(vertical = Dimens.space4),
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f)
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Dimens.space16),
            horizontalArrangement = Arrangement.spacedBy(Dimens.space12)
        ) {
            OutlinedButton(
                onClick = onMapView,
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp),
                shape = MaterialTheme.shapes.large
            ) {
                Icon(
                    imageVector = Icons.Outlined.Map,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.width(Dimens.space8))
                Text(
                    text = "Map View",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Button(
                onClick = {
                    val act = currentDay.activities[selectedActivityIndex]
                    val next = currentDay.activities.getOrNull(selectedActivityIndex + 1)
                    onViewDetails(act.toDayDetailUiState(currentDay.sectionTitle, next))
                },
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp),
                shape = MaterialTheme.shapes.large,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Text(
                    text = "View Details",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun ItineraryActivityRow(
    activity: ItineraryActivity,
    isSelected: Boolean,
    onRowClick: () -> Unit,
    onMenuClick: () -> Unit
) {
    val rowBg =
        if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.08f) else Color.Transparent
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .background(rowBg)
            .clickable(onClick = onRowClick)
            .padding(vertical = Dimens.space12),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Dimens.space12)
    ) {
        Text(
            text = activity.time,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.width(52.dp)
        )
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(RouteDotGreen),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.ArrowForward,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
                tint = Color.White
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = activity.title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(Dimens.space4))
            Text(
                text = activity.subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        IconButton(onClick = onMenuClick) {
            Icon(
                imageVector = Icons.Outlined.MoreVert,
                contentDescription = "More options",
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Preview(showBackground = true, heightDp = 860)
@Composable
private fun GenerateItineraryScreenPreview() {
    TravelGenieAITheme {
        GenerateItineraryScreen(onClose = {})
    }
}
