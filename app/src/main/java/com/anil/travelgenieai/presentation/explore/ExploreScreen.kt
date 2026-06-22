package com.anil.travelgenieai.presentation.explore

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Landscape
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.anil.travelgenieai.data.model.DestinationJson
import com.anil.travelgenieai.ui.theme.Dimens
import com.anil.travelgenieai.ui.theme.Gray200
import com.anil.travelgenieai.ui.theme.TravelGenieAITheme
import com.anil.travelgenieai.util.resolveLocalImageResId
import java.util.Locale

private const val EXPLORE_LIST_IMAGE_MAX_PX = 480

private val PlaceholderImageBg = Color(0xFFE8EAEF)
private val PlaceholderIconTint = Color(0xFFC5CAD3)

private val popularSearches = listOf(
    "Bali", "Paris", "Maldives", "Tokyo", "Dubai", "Thailand", "Switzerland"
)

private fun reviewCountLabel(destinationId: Int): String {
    val count = 500 + (destinationId * 137) % 9500
    return if (count >= 1000) {
        String.format(Locale.US, "(%.1fK)", count / 1000f)
    } else {
        "($count)"
    }
}

@Composable
fun ExploreScreen(
    modifier: Modifier = Modifier,
    viewModel: ExploreViewModel = viewModel(),
    onDestinationClick: (DestinationJson) -> Unit = {}
) {
    val destinations by viewModel.destinations.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val catalogReady by viewModel.catalogReady.collectAsStateWithLifecycle()
    val panelShape = RoundedCornerShape(24.dp)

    Surface(
        modifier = modifier
            .fillMaxSize()
            .padding(Dimens.space12)
            .border(1.dp, Gray200, panelShape),
        shape = panelShape,
        color = MaterialTheme.colorScheme.surface
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = Dimens.space16, vertical = Dimens.space16),
            verticalArrangement = Arrangement.spacedBy(Dimens.space24),
            contentPadding = PaddingValues(bottom = 96.dp)
        ) {
            item {
                ExploreSearchBar(
                    query = searchQuery,
                    onQueryChange = viewModel::onSearchQueryChange,
                    placeholder = "Search a place or activity",
                    modifier = Modifier.fillMaxWidth(),
                    onVoiceClick = { }
                )
            }

            item {
                Text(
                    text = "Popular Searches",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(Dimens.space8)) {
                    popularSearches.chunked(3).forEach { row ->
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(Dimens.space8)
                        ) {
                            row.forEach { label ->
                                PopularSearchChip(
                                    label = label,
                                    onClick = { viewModel.onSearchQueryChange(label) }
                                )
                            }
                        }
                    }
                }
            }

            item {
                Text(
                    text = "Top Destinations",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            if (!catalogReady) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                    }
                }
            } else if (destinations.isEmpty() && searchQuery.isNotBlank()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No destinations match your search",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else if (destinations.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No destinations to show",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                items(
                    items = destinations,
                    key = { it.id }
                ) { destination ->
                    TopDestinationRow(
                        destination = destination,
                        onFavoriteClick = { },
                        onRowClick = { onDestinationClick(destination) }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ExploreSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    onVoiceClick: () -> Unit = {}
) {
    val barShape = RoundedCornerShape(Dimens.radius16)
    val colors = OutlinedTextFieldDefaults.colors(
        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
        focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.85f),
        focusedBorderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f),
    )
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = modifier.height(Dimens.searchBarHeight),
        placeholder = {
            Text(
                text = placeholder,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        },
        leadingIcon = {
            Icon(
                imageVector = Icons.Outlined.Search,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        },
        trailingIcon = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (query.isNotEmpty()) {
                    IconButton(onClick = { onQueryChange("") }) {
                        Icon(
                            imageVector = Icons.Outlined.Close,
                            contentDescription = "Clear search",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                IconButton(onClick = onVoiceClick) {
                    Icon(
                        imageVector = Icons.Outlined.Mic,
                        contentDescription = "Voice search",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        },
        singleLine = true,
        shape = barShape,
        colors = colors,
        textStyle = MaterialTheme.typography.bodyLarge.copy(
            color = MaterialTheme.colorScheme.onSurface
        ),
    )
}

@Composable
private fun PopularSearchChip(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val chipShape = RoundedCornerShape(22.dp)
    Text(
        text = label,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurface,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier
            .clip(chipShape)
            .background(Gray200)
            .clickable(onClick = onClick)
            .padding(horizontal = Dimens.space16, vertical = Dimens.space12)
    )
}

@Composable
private fun TopDestinationRow(
    destination: DestinationJson,
    onFavoriteClick: () -> Unit,
    onRowClick: () -> Unit
) {
    val context = LocalContext.current
    val resId = remember(destination.imageUrl) {
        resolveLocalImageResId(context, destination.imageUrl)
    }
    val thumbShape = RoundedCornerShape(30.dp)
    val ratingText = String.format(Locale.US, "%.1f", destination.rating)
    val reviews = reviewCountLabel(destination.id)
    val title = "${destination.destination}, ${destination.country}"
    val subtitle = "From $${destination.estimatedBudget} · ★ $ratingText · $reviews"

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onRowClick),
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
                    .size(88.dp)
                    .clip(thumbShape)
                    .background(PlaceholderImageBg),
                contentAlignment = Alignment.Center
            ) {
                if (resId != 0) {
                    AsyncImage(
                        model = ImageRequest.Builder(context)
                            .data(resId)
                            .size(EXPLORE_LIST_IMAGE_MAX_PX, EXPLORE_LIST_IMAGE_MAX_PX)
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
                        modifier = Modifier.size(32.dp),
                        tint = PlaceholderIconTint
                    )
                }
            }
            Spacer(modifier = Modifier.width(Dimens.space12))
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = onFavoriteClick) {
                Icon(
                    imageVector = Icons.Outlined.FavoriteBorder,
                    contentDescription = "Favorite",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ExploreScreenPreview() {
    TravelGenieAITheme {
        ExploreScreen()
    }
}
