package com.anil.travelgenieai.presentation.saved

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.anil.travelgenieai.ui.theme.Dimens
import com.anil.travelgenieai.ui.theme.Gray200
import com.anil.travelgenieai.ui.theme.TravelGenieAITheme

data class SavedTripUi(
    val id: String,
    val title: String,
    val datesSummary: String,
    val imageUrl: String,
)

private val sampleUpcomingTrips = listOf(
    SavedTripUi(
        id = "bali",
        title = "Bali Getaway",
        datesSummary = "12 - 16 May 2024 · 5 Days",
        imageUrl = "https://images.unsplash.com/photo-1537996194471-e657cf97594e?w=400&q=80",
    ),
    SavedTripUi(
        id = "swiss",
        title = "Swiss Adventure",
        datesSummary = "20 - 27 Jun 2024 · 8 Days",
        imageUrl = "https://images.unsplash.com/photo-1530122037265-a5f1f91d3b99?w=400&q=80",
    ),
    SavedTripUi(
        id = "japan",
        title = "Japan Trip",
        datesSummary = "10 - 17 Oct 2024 · 7 Days",
        imageUrl = "https://images.unsplash.com/photo-1540959733332-eab4deabeeaf?w=400&q=80",
    ),
    SavedTripUi(
        id = "thailand",
        title = "Thailand Escape",
        datesSummary = "5 - 12 Dec 2024 · 7 Days",
        imageUrl = "https://images.unsplash.com/photo-1552465011-b4e21bf6e79a?w=400&q=80",
    ),
)

private val sampleCompletedTrips = listOf(
    SavedTripUi(
        id = "dubai",
        title = "Dubai City Break",
        datesSummary = "3 - 8 Mar 2024 · 6 Days",
        imageUrl = "https://images.unsplash.com/photo-1512453979798-0ea266fbe0df?w=400&q=80",
    ),
    SavedTripUi(
        id = "paris",
        title = "Paris Weekend",
        datesSummary = "14 - 16 Feb 2024 · 3 Days",
        imageUrl = "https://images.unsplash.com/photo-1502602898657-3e91760cbb34?w=400&q=80",
    ),
)

/**
 * Saved itineraries with **Upcoming** / **Completed** filter and trip rows (image, dates, favorite).
 */
@Composable
fun SavedTripsScreen(
    modifier: Modifier = Modifier,
    onTripClick: (SavedTripUi) -> Unit = {},
) {
    val context = LocalContext.current
    var segment by remember { mutableIntStateOf(0) } // 0 upcoming, 1 completed
    var favoriteIds by remember { mutableStateOf(setOf<String>()) }

    val trips = if (segment == 0) sampleUpcomingTrips else sampleCompletedTrips

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
            .padding(horizontal = Dimens.space16)
    ) {
        Spacer(modifier = Modifier.height(Dimens.space16))
        Text(
            text = "Saved Trips",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(Dimens.space20))
        SavedTripsSegmentedControl(
            selectedIndex = segment,
            onSelect = { segment = it },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(Dimens.space16))
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(bottom = Dimens.space24),
            verticalArrangement = Arrangement.spacedBy(Dimens.space12)
        ) {
            items(items = trips, key = { it.id }) { trip ->
                SavedTripRow(
                    trip = trip,
                    isFavorite = favoriteIds.contains(trip.id),
                    onFavoriteToggle = {
                        favoriteIds =
                            if (favoriteIds.contains(trip.id)) favoriteIds - trip.id
                            else favoriteIds + trip.id
                    },
                    onClick = { onTripClick(trip) },
                    context = context,
                )
            }
        }
    }
}

@Composable
private fun SavedTripsSegmentedControl(
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(Dimens.radius12)),
        color = Gray200.copy(alpha = 0.65f),
        tonalElevation = 0.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            listOf("Upcoming" to 0, "Completed" to 1).forEach { (label, index) ->
                val selected = selectedIndex == index
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize()
                        .clip(RoundedCornerShape(Dimens.radius8))
                        .background(
                            if (selected) MaterialTheme.colorScheme.primary
                            else Color.Transparent
                        )
                        .clickable { onSelect(index) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                        color = if (selected) {
                            MaterialTheme.colorScheme.onPrimary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun SavedTripRow(
    trip: SavedTripUi,
    isFavorite: Boolean,
    onFavoriteToggle: () -> Unit,
    onClick: () -> Unit,
    context: Context,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(Dimens.radius16),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Dimens.space12),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Dimens.space12)
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .clickable(onClick = onClick),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Dimens.space12)
            ) {
            AsyncImage(
                model = ImageRequest.Builder(context)
                    .data(trip.imageUrl)
                    .crossfade(true)
                    .build(),
                contentDescription = trip.title,
                modifier = Modifier
                    .size(72.dp)
                    .clip(RoundedCornerShape(Dimens.radius12)),
                contentScale = ContentScale.Crop
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = trip.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = trip.datesSummary,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            }
            IconButton(onClick = onFavoriteToggle) {
                Icon(
                    imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                    contentDescription = if (isFavorite) "Remove favorite" else "Add favorite",
                    tint = if (isFavorite) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )
            }
        }
    }
}

@Preview(showBackground = true, heightDp = 780)
@Composable
private fun SavedTripsScreenPreview() {
    TravelGenieAITheme {
        SavedTripsScreen()
    }
}
