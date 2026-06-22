package com.anil.travelgenieai.presentation.destination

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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Landscape
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.anil.travelgenieai.data.model.DestinationJson
import com.anil.travelgenieai.ui.theme.Dimens
import com.anil.travelgenieai.ui.theme.Gray200
import com.anil.travelgenieai.ui.theme.TravelGenieAITheme
import com.anil.travelgenieai.util.resolveLocalImageResId
import java.util.Locale

private const val HERO_IMAGE_MAX_PX = 1200
private const val ATTRACTION_THUMB_MAX_PX = 480

private val PlaceholderImageBg = Color(0xFFE8EAEF)
private val PlaceholderIconTint = Color(0xFFC5CAD3)
private val StarTint = Color(0xFFFF9800)
private val CircleButtonColor = Color.White

private fun reviewCountShort(destinationId: Int): String {
    val count = 500 + (destinationId * 137) % 9500
    return if (count >= 1000) {
        String.format(Locale.US, "%.1fK", count / 1000f)
    } else {
        count.toString()
    }
}

private fun destinationTagline(destination: DestinationJson): String = when {
    destination.destination.equals("Bali", ignoreCase = true) -> "The Island of Gods"
    destination.destination.equals("Paris", ignoreCase = true) -> "The City of Light"
    destination.destination.equals("Dubai", ignoreCase = true) -> "Where the future meets tradition"
    destination.destination.equals("Tokyo", ignoreCase = true) -> "Tradition meets tomorrow"
    destination.destination.equals("Maldives", ignoreCase = true) -> "Paradise on earth"
    else -> "${destination.city} · ${destination.bestSeason}"
}

private fun buildDescription(destination: DestinationJson): String {
    val parts = destination.attractions.take(2)
    val joined = when (parts.size) {
        0 -> "stunning scenery and rich culture"
        1 -> "${parts[0].lowercase(Locale.getDefault())} and vibrant local life"
        else -> "${parts[0].lowercase(Locale.getDefault())}, ${parts[1].lowercase(Locale.getDefault())}, and warm hospitality"
    }
    return "${destination.destination} is a beautiful destination known for $joined."
}

private fun categoryChips(destination: DestinationJson): List<String> {
    val chips = destination.attractions.take(3).toMutableList()
    if (chips.size < 3) {
        val fallbacks = listOf(destination.continent, "Adventure", "Food", "City", "Nature")
        for (f in fallbacks) {
            if (chips.size >= 3) break
            if (chips.none { it.equals(f, ignoreCase = true) }) {
                chips.add(f)
            }
        }
    }
    return chips.take(3)
}

@Composable
fun DestinationDetailScreen(
    destination: DestinationJson,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    onPlanTrip: () -> Unit = {},
    onShare: () -> Unit = {},
    onFavorite: () -> Unit = {},
    onMore: () -> Unit = {},
    onViewAllAttractions: () -> Unit = {}
) {
    val context = LocalContext.current
    val resId = remember(destination.imageUrl) {
        resolveLocalImageResId(context, destination.imageUrl)
    }
    val heroShape = RoundedCornerShape(
        topStart = 0.dp,
        topEnd = 0.dp,
        bottomStart = 30.dp,
        bottomEnd = 30.dp
    )
    val ratingText = String.format(Locale.US, "%.1f", destination.rating)
    val reviewsShort = reviewCountShort(destination.id)
    val title = "${destination.destination}, ${destination.country}"

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = Dimens.space24)
    ) {
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(300.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(heroShape)
                        .background(PlaceholderImageBg)
                ) {
                    if (resId != 0) {
                        AsyncImage(
                            model = ImageRequest.Builder(context)
                                .data(resId)
                                .size(HERO_IMAGE_MAX_PX, HERO_IMAGE_MAX_PX)
                                .crossfade(true)
                                .build(),
                            contentDescription = title,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Outlined.Landscape,
                            contentDescription = null,
                            modifier = Modifier
                                .align(Alignment.Center)
                                .size(64.dp),
                            tint = PlaceholderIconTint
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = Dimens.space16, vertical = Dimens.space8),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    DestCircleIconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.Outlined.ArrowBack,
                            contentDescription = "Back",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(Dimens.space8)) {
                        DestCircleIconButton(onClick = onShare) {
                            Icon(
                                imageVector = Icons.Outlined.Share,
                                contentDescription = "Share",
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        DestCircleIconButton(onClick = onFavorite) {
                            Icon(
                                imageVector = Icons.Outlined.FavoriteBorder,
                                contentDescription = "Favorite",
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }

        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = Dimens.space24)
            ) {
                Spacer(modifier = Modifier.height(Dimens.space16))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = onMore) {
                        Icon(
                            imageVector = Icons.Outlined.MoreVert,
                            contentDescription = "More options",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Spacer(modifier = Modifier.height(Dimens.space4))
                Text(
                    text = destinationTagline(destination),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(Dimens.space12))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(Dimens.space4)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Star,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                        tint = StarTint
                    )
                    Text(
                        text = "$ratingText ($reviewsShort reviews)",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.height(Dimens.space16))
                Text(
                    text = buildDescription(destination),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(modifier = Modifier.height(Dimens.space16))
                Button(
                    onClick = onPlanTrip,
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
                        text = "Plan Trip",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
                Spacer(modifier = Modifier.height(Dimens.space24))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(Dimens.space8)
                ) {
                    categoryChips(destination).forEach { label ->
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .clip(RoundedCornerShape(22.dp))
                                .background(Gray200)
                                .clickable { }
                                .padding(horizontal = Dimens.space16, vertical = Dimens.space12)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(Dimens.space24))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Top Attractions",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "View all",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.clickable(onClick = onViewAllAttractions)
                    )
                }
                Spacer(modifier = Modifier.height(Dimens.space12))
            }
        }

        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = Dimens.space24),
                horizontalArrangement = Arrangement.spacedBy(Dimens.space12)
            ) {
                itemsIndexed(destination.attractions) { _, name ->
                    AttractionThumb(
                        name = name,
                        imageResId = resId,
                        modifier = Modifier.width(148.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun DestCircleIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier
            .size(44.dp)
            .shadow(4.dp, CircleShape, clip = false)
            .clip(CircleShape)
            .background(CircleButtonColor)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}

@Composable
private fun AttractionThumb(
    name: String,
    imageResId: Int,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val thumbShape = RoundedCornerShape(12.dp)
    Column(modifier = modifier) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(104.dp)
                .clip(thumbShape)
                .background(PlaceholderImageBg),
            contentAlignment = Alignment.Center
        ) {
            if (imageResId != 0) {
                AsyncImage(
                    model = ImageRequest.Builder(context)
                        .data(imageResId)
                        .size(ATTRACTION_THUMB_MAX_PX, ATTRACTION_THUMB_MAX_PX)
                        .crossfade(true)
                        .build(),
                    contentDescription = name,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            } else {
                Icon(
                    imageVector = Icons.Outlined.Landscape,
                    contentDescription = null,
                    modifier = Modifier.size(36.dp),
                    tint = PlaceholderIconTint
                )
            }
        }
        Spacer(modifier = Modifier.height(Dimens.space8))
        Text(
            text = name,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Preview(showBackground = true, heightDp = 900)
@Composable
private fun DestinationDetailScreenPreview() {
    TravelGenieAITheme {
        DestinationDetailScreen(
            destination = DestinationJson(
                id = 1,
                country = "Indonesia",
                destination = "Bali",
                city = "Denpasar",
                continent = "Asia",
                rating = 4.6,
                estimatedBudget = 1200,
                currency = "USD",
                bestSeason = "April - October",
                imageUrl = "indonesia",
                attractions = listOf(
                    "Uluwatu Temple",
                    "Tanah Lot",
                    "Kuta Beach",
                    "Rice Terraces"
                )
            ),
            onBack = {}
        )
    }
}
