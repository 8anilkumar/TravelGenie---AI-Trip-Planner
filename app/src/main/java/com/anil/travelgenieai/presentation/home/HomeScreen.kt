package com.anil.travelgenieai.presentation.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Landscape
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.coerceIn
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.anil.travelgenieai.data.model.DestinationJson
import com.anil.travelgenieai.ui.theme.Dimens
import com.anil.travelgenieai.ui.theme.TravelGenieAITheme
import com.anil.travelgenieai.util.resolveLocalImageResId
import java.util.Locale

/** Max width/height in pixels for decoding card images (avoids Canvas "too large bitmap" crashes). */
private const val POPULAR_CARD_IMAGE_MAX_PX = 900

private val PlaceholderImageBg = Color(0xFFE8EAEF)
private val PlaceholderIconTint = Color(0xFFC5CAD3)

/** Max dimension in px for trip thumbnails (72dp tiles — keep small for memory). */
private const val TRIP_THUMB_IMAGE_MAX_PX = 320

private data class RecentTripUi(
    val id: Int,
    val title: String,
    val dateRange: String,
    val status: String,
    /** Local drawable name (e.g. `bali`), **or** `https://…` for Coil. */
    val imageUrl: String = ""
)

private val recentTripsData = listOf(
    RecentTripUi(
        id = 1,
        title = "Bali Getaway",
        dateRange = "12 - 16 May 2024",
        status = "2 days to go",
        imageUrl = "https://images.unsplash.com/photo-1537996194471-e657cf97594e?w=400&q=80"
    ),
    RecentTripUi(
        id = 2,
        title = "Swiss Alps",
        dateRange = "3 - 10 Jun 2024",
        status = "12 days to go",
        imageUrl = "https://images.unsplash.com/photo-1530122037265-a5f1f91d3b99?w=400&q=80"
    ),
    RecentTripUi(
        id = 3,
        title = "Japan",
        dateRange = "14 - 10 Jun 2024",
        status = "43 days to go",
        imageUrl = "https://images.unsplash.com/photo-1540959733332-eab4deabeeaf?w=400&q=80"
    ),
    RecentTripUi(
        id = 4,
        title = "France",
        dateRange = "1 - 1 January 2024",
        status = "70 days to go",
        imageUrl = "https://images.unsplash.com/photo-1502602898657-3e91760cbb34?w=400&q=80"
    ),
    RecentTripUi(
        id = 5,
        title = "USA",
        dateRange = "4 - 10 July 2023",
        status = "110 days to go",
        imageUrl = "https://images.unsplash.com/photo-1496442226666-8d4d0e62e6e9?w=400&q=80"
    )
)

@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = viewModel(),
    onDestinationClick: (DestinationJson) -> Unit = {},
    onSearchBarClick: () -> Unit = {},
) {
    val popularDestinations by viewModel.popularDestinations.collectAsStateWithLifecycle()
    val screenWidthDp = LocalConfiguration.current.screenWidthDp
    val popularCardWidth = remember(screenWidthDp) {
        (screenWidthDp * 0.32f).dp.coerceIn(104.dp, 132.dp)
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = Dimens.space16),
        contentPadding = PaddingValues(top = Dimens.space16, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(Dimens.space24)
    ) {
        item {
            HomeHeader(onNotificationsClick = { })
        }
        item {
            TravelSearchBar(
                placeholder = "Search destinations",
                modifier = Modifier.fillMaxWidth(),
                onClick = onSearchBarClick
            )
        }
        item {
            SectionTitleRow(
                title = "Popular Destinations",
                onViewAllClick = { }
            )
        }
        item {
            if (popularDestinations.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                }
            } else {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(Dimens.space12)
                ) {
                    items(popularDestinations, key = { "popular_${it.id}" }) { destination ->
                        PopularDestinationCard(
                            destination = destination,
                            cardWidth = popularCardWidth,
                            onClick = { onDestinationClick(destination) }
                        )
                    }
                }
            }
        }
        item {
            SectionTitleRow(
                title = "Your Trips",
                onViewAllClick = { }
            )
        }
        items(recentTripsData, key = { "recent_${it.id}" }) { trip ->
            YourTripRowCard(trip = trip, onMenuClick = { })
        }
    }
}

@Composable
private fun HomeHeader(onNotificationsClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = "Hi, ",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Normal,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Explorer",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = " 👋",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Normal,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
            Spacer(modifier = Modifier.height(Dimens.space8))
            Text(
                text = "Where do you want to go?",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        IconButton(onClick = onNotificationsClick) {
            Icon(
                imageVector = Icons.Outlined.Notifications,
                contentDescription = "Notifications",
                tint = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun SectionTitleRow(
    title: String,
    onViewAllClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = "View all",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.clickable(onClick = onViewAllClick)
        )
    }
}

@Composable
private fun TravelSearchBar(
    placeholder: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {}
) {
    val barShape = RoundedCornerShape(Dimens.radius16)
    val borderColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.85f)
    Row(
        modifier = modifier
            .height(Dimens.searchBarHeight)
            .border(width = 1.dp, color = borderColor, shape = barShape)
            .clip(barShape)
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f))
            .clickable(onClick = onClick)
            .padding(horizontal = Dimens.space16),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Dimens.space12)
    ) {
        Icon(
            imageVector = Icons.Outlined.Search,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = placeholder,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun PopularDestinationCard(
    destination: DestinationJson,
    cardWidth: Dp,
    onClick: () -> Unit
) {
    val context = LocalContext.current
    val resId = remember(destination.imageUrl) {
        resolveLocalImageResId(context, destination.imageUrl)
    }
    val ratingText = String.format(Locale.US, "%.1f", destination.rating)
    val imageShape = RoundedCornerShape(14.dp)

    Column(
        modifier = Modifier
            .width(cardWidth)
            .clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(imageShape)
                .background(PlaceholderImageBg)
        ) {
            if (resId != 0) {
                AsyncImage(
                    model = ImageRequest.Builder(context)
                        .data(resId)
                        .size(POPULAR_CARD_IMAGE_MAX_PX, POPULAR_CARD_IMAGE_MAX_PX)
                        .crossfade(true)
                        .build(),
                    contentDescription = destination.destination,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            } else {
                Icon(
                    imageVector = Icons.Outlined.Landscape,
                    contentDescription = null,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .size(40.dp),
                    tint = PlaceholderIconTint
                )
            }
        }
        Spacer(modifier = Modifier.height(Dimens.space8))
        Text(
            text = destination.destination,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "★ $ratingText",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

private fun isRemoteImageRef(ref: String): Boolean {
    val t = ref.trim()
    return t.startsWith("http://", ignoreCase = true) ||
        t.startsWith("https://", ignoreCase = true)
}

@Composable
private fun YourTripRowCard(
    trip: RecentTripUi,
    onMenuClick: () -> Unit
) {
    val context = LocalContext.current
    val remote = isRemoteImageRef(trip.imageUrl)
    val resId = remember(trip.imageUrl) {
        if (remote) 0 else resolveLocalImageResId(context, trip.imageUrl)
    }
    val thumbShape = RoundedCornerShape(12.dp)
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Dimens.space12),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(thumbShape)
                    .background(PlaceholderImageBg),
                contentAlignment = Alignment.Center
            ) {
                when {
                    remote && trip.imageUrl.isNotBlank() -> {
                        AsyncImage(
                            model = ImageRequest.Builder(context)
                                .data(trip.imageUrl)
                                .size(TRIP_THUMB_IMAGE_MAX_PX, TRIP_THUMB_IMAGE_MAX_PX)
                                .crossfade(true)
                                .build(),
                            contentDescription = trip.title,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    }
                    resId != 0 -> {
                        AsyncImage(
                            model = ImageRequest.Builder(context)
                                .data(resId)
                                .size(TRIP_THUMB_IMAGE_MAX_PX, TRIP_THUMB_IMAGE_MAX_PX)
                                .crossfade(true)
                                .build(),
                            contentDescription = trip.title,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    }
                    else -> {
                        Icon(
                            imageVector = Icons.Outlined.Landscape,
                            contentDescription = null,
                            modifier = Modifier.size(28.dp),
                            tint = PlaceholderIconTint
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.width(Dimens.space12))
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = trip.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = trip.dateRange,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = trip.status,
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
}

@Preview(showBackground = true)
@Composable
private fun HomeScreenPreview() {
    TravelGenieAITheme {
        HomeScreen()
    }
}
