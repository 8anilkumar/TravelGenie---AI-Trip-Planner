package com.anil.travelgenieai.presentation.planner

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Navigation
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.SuggestionChipDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.anil.travelgenieai.R
import com.anil.travelgenieai.ui.theme.Gray100
import com.anil.travelgenieai.ui.theme.Gray200
import com.anil.travelgenieai.ui.theme.TravelGenieAITheme
import com.anil.travelgenieai.ui.theme.Dimens

/** UI model for [DayDetailScreen] (built from [ItineraryActivity] + day context). */
data class DayDetailUiState(
    val dayAppBarTitle: String,
    val heroImageUrl: String?,
    val activityTitle: String,
    val timeRange: String,
    val durationLabel: String,
    val description: String,
    val tags: List<String>,
    val nextActivitySummary: String?,
    val navigateQuery: String = "",
)

/**
 * Single-activity detail for a day (hero image, timing, tags, next step, navigate).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DayDetailScreen(
    state: DayDetailUiState,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    onNavigateToMap: () -> Unit = {},
) {
    val context = LocalContext.current

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = Gray100,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = state.dayAppBarTitle,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.Outlined.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface,
                    navigationIconContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(Dimens.space16)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(Dimens.radius16),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    AsyncImage(
                        model = ImageRequest.Builder(context)
                            .data(R.drawable.india)
                            .crossfade(true)
                            .build(),
                        contentDescription = state.activityTitle,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp)
                            .clip(
                                RoundedCornerShape(
                                    topStart = Dimens.radius16,
                                    topEnd = Dimens.radius16
                                )
                            ),
                        contentScale = ContentScale.Crop
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(Dimens.space16)
                    ) {
                        Text(
                            text = state.activityTitle,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(Dimens.space12))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(Dimens.space8)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Schedule,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = state.timeRange,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "·",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Icon(
                                imageVector = Icons.Outlined.Timer,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = state.durationLabel,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(modifier = Modifier.height(Dimens.space12))
                        Text(
                            text = state.description,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (state.tags.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(Dimens.space16))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(Dimens.space8),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                state.tags.forEach { tag ->
                                    SuggestionChip(
                                        onClick = {},
                                        label = {
                                            Text(
                                                text = tag,
                                                style = MaterialTheme.typography.labelMedium
                                            )
                                        },
                                        colors = SuggestionChipDefaults.suggestionChipColors(
                                            containerColor = Gray200.copy(alpha = 0.55f),
                                            labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                                        ),
                                        border = null
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(Dimens.space24))
                        Text(
                            text = "Next Activity",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(Dimens.space8))
                        Text(
                            text = state.nextActivitySummary ?: "End of day — no further activities.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(20.dp))
                        Button(
                            onClick = onNavigateToMap,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp),
                            shape = MaterialTheme.shapes.large,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Navigation,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(Dimens.space8))
                            Text(
                                text = "Navigate",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }
    }
}

internal fun ItineraryActivity.toDayDetailUiState(
    dayAppBarTitle: String,
    nextActivity: ItineraryActivity?,
): DayDetailUiState {
    val range = timeRange ?: time
    val duration = durationLabel ?: "1h"
    val body = description ?: subtitle
    val nextLine = nextActivity?.let { na ->
        val timePart = na.time.trim()
        "${timePart} ${na.title}"
    }
    return DayDetailUiState(
        dayAppBarTitle = dayAppBarTitle,
        heroImageUrl = heroImageUrl,
        activityTitle = title,
        timeRange = range,
        durationLabel = duration,
        description = body,
        tags = tags,
        nextActivitySummary = nextLine,
        navigateQuery = title
    )
}

@Preview(showBackground = true, heightDp = 780)
@Composable
private fun DayDetailScreenPreview() {
    TravelGenieAITheme {
        DayDetailScreen(
            state = DayDetailUiState(
                dayAppBarTitle = "Day 1 - 12 May",
                heroImageUrl = null,
                activityTitle = "Uluwatu Temple",
                timeRange = "09:00 - 11:00",
                durationLabel = "2h",
                description = "Famous sea temple located on a cliff with breathtaking ocean views.",
                tags = listOf("Temple", "View", "Photography"),
                nextActivitySummary = "11:30 Lunch at Local Restaurant",
            ),
            onBack = {},
            onNavigateToMap = {},
        )
    }
}
