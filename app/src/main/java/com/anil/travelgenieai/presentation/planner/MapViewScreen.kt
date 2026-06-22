package com.anil.travelgenieai.presentation.planner

import android.annotation.SuppressLint
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.location.Location
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.anil.travelgenieai.ui.theme.Dimens
import com.anil.travelgenieai.ui.theme.TravelGenieAITheme
import com.google.android.gms.location.LocationServices

private val MapWater = Color(0xFFB8D9F0)
private val MapLand = Color(0xFFE8ECF0)
private val RouteBlue = Color(0xFF2563EB)
private val PinBlue = Color(0xFF2563EB)
private val PinTeal = Color(0xFF14B8A6)

enum class MapPlaceCategory {
    ATTRACTION,
    FOOD,
    HOTEL,
}

data class MapPlace(
    val title: String,
    val timeRange: String,
    val distanceLabel: String,
    val imageUrl: String,
    val latitude: Double,
    val longitude: Double,
    val category: MapPlaceCategory,
)

private enum class MapFilterChip {
    ALL,
    ATTRACTIONS,
    FOOD,
    HOTELS,
}

private fun sampleMapPlaces(): List<MapPlace> = listOf(
    MapPlace(
        title = "Uluwatu Temple",
        timeRange = "09:00 - 11:00",
        distanceLabel = "1.2 km away",
        imageUrl = "https://images.unsplash.com/photo-1537996194471-e657cf97594e?w=400&q=80",
        latitude = -8.8291,
        longitude = 115.0847,
        category = MapPlaceCategory.ATTRACTION,
    ),
    MapPlace(
        title = "Lunch at Local Restaurant",
        timeRange = "11:30 - 13:00",
        distanceLabel = "2.4 km away",
        imageUrl = "https://images.unsplash.com/photo-1555396273-367ea4eb4db5?w=400&q=80",
        latitude = -8.8180,
        longitude = 115.0890,
        category = MapPlaceCategory.FOOD,
    ),
    MapPlace(
        title = "Clifftop Resort",
        timeRange = "Check-in 15:00",
        distanceLabel = "0.8 km away",
        imageUrl = "https://images.unsplash.com/photo-1566073771259-6a8506099945?w=400&q=80",
        latitude = -8.8220,
        longitude = 115.0910,
        category = MapPlaceCategory.HOTEL,
    ),
)

private fun MapPlace.matches(filter: MapFilterChip): Boolean = when (filter) {
    MapFilterChip.ALL -> true
    MapFilterChip.ATTRACTIONS -> category == MapPlaceCategory.ATTRACTION
    MapFilterChip.FOOD -> category == MapPlaceCategory.FOOD
    MapFilterChip.HOTELS -> category == MapPlaceCategory.HOTEL
}

private fun openGoogleMapsDirections(
    context: Context,
    destinationLat: Double,
    destinationLng: Double,
    origin: Location?,
) {
    val uri = if (origin != null) {
        Uri.parse(
            "https://www.google.com/maps/dir/?api=1&origin=${origin.latitude},${origin.longitude}&destination=$destinationLat,$destinationLng&travelmode=driving"
        )
    } else {
        Uri.parse(
            "https://www.google.com/maps/dir/?api=1&destination=$destinationLat,$destinationLng&travelmode=driving"
        )
    }
    val intent = Intent(Intent.ACTION_VIEW, uri).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_DOCUMENT)
    }
    try {
        context.startActivity(intent)
    } catch (_: ActivityNotFoundException) {
        // Fallback to geo: URI
        val fallback = Uri.parse("geo:$destinationLat,$destinationLng?q=$destinationLat,$destinationLng")
        context.startActivity(Intent(Intent.ACTION_VIEW, fallback))
    }
}

private fun hasLocationPermission(context: Context): Boolean =
    ContextCompat.checkSelfPermission(context, android.Manifest.permission.ACCESS_FINE_LOCATION) ==
        android.content.pm.PackageManager.PERMISSION_GRANTED ||
        ContextCompat.checkSelfPermission(context, android.Manifest.permission.ACCESS_COARSE_LOCATION) ==
            android.content.pm.PackageManager.PERMISSION_GRANTED

@SuppressLint("MissingPermission")
private fun fetchLastKnownLocation(
    context: Context,
    onResult: (Location?) -> Unit,
) {
    if (!hasLocationPermission(context)) {
        onResult(null)
        return
    }
    val client = LocationServices.getFusedLocationProviderClient(context)
    client.lastLocation.addOnSuccessListener { onResult(it) }
}

/**
 * Map-style itinerary view with category filters, route illustration, and Google Maps directions
 * using the device’s last known location when location permission is granted.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MapViewScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val allPlaces = remember { sampleMapPlaces() }
    var selectedFilter by remember { mutableStateOf(MapFilterChip.ALL) }
    val filtered = remember(selectedFilter) {
        allPlaces.filter { it.matches(selectedFilter) }
    }
    var selectedPlace by remember { mutableStateOf(allPlaces.first()) }
    LaunchedEffect(selectedFilter) {
        val list = allPlaces.filter { it.matches(selectedFilter) }
        selectedPlace = list.firstOrNull() ?: allPlaces.first()
    }

    val currentPlaceForDirections by rememberUpdatedState(selectedPlace)
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        if (grants.values.any { it }) {
            fetchLastKnownLocation(context) { loc ->
                val dest = currentPlaceForDirections
                openGoogleMapsDirections(
                    context,
                    dest.latitude,
                    dest.longitude,
                    loc,
                )
            }
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MapLand,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Map View",
                        style = MaterialTheme.typography.titleLarge,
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
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = Dimens.space16, vertical = Dimens.space12),
                horizontalArrangement = Arrangement.spacedBy(Dimens.space8)
            ) {
                MapFilterChip.entries.forEach { chip ->
                    val label = when (chip) {
                        MapFilterChip.ALL -> "All"
                        MapFilterChip.ATTRACTIONS -> "Attractions"
                        MapFilterChip.FOOD -> "Food"
                        MapFilterChip.HOTELS -> "Hotels"
                    }
                    FilterChip(
                        selected = selectedFilter == chip,
                        onClick = { selectedFilter = chip },
                        label = { Text(label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                            containerColor = MaterialTheme.colorScheme.surface,
                            labelColor = MaterialTheme.colorScheme.onSurface
                        )
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = Dimens.space12)
                    .clip(RoundedCornerShape(Dimens.radius16))
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(MapWater.copy(alpha = 0.55f), MapLand)
                        )
                    )
            ) {
                MapRouteSection(
                    places = filtered,
                    selectedPlace = selectedPlace,
                    onPlaceSelected = { selectedPlace = it },
                    modifier = Modifier.fillMaxSize(),
                )
            }

            Spacer(modifier = Modifier.height(Dimens.space12))

            MapPlaceSummaryCard(
                place = selectedPlace,
                onDirections = {
                    if (!hasLocationPermission(context)) {
                        permissionLauncher.launch(
                            arrayOf(
                                android.Manifest.permission.ACCESS_FINE_LOCATION,
                                android.Manifest.permission.ACCESS_COARSE_LOCATION,
                            )
                        )
                        return@MapPlaceSummaryCard
                    }
                    fetchLastKnownLocation(context) { loc ->
                        openGoogleMapsDirections(
                            context,
                            selectedPlace.latitude,
                            selectedPlace.longitude,
                            loc,
                        )
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = Dimens.space16, vertical = Dimens.space8)
            )
        }
    }
}

@Composable
private fun MapRouteSection(
    places: List<MapPlace>,
    selectedPlace: MapPlace,
    onPlaceSelected: (MapPlace) -> Unit,
    modifier: Modifier = Modifier,
) {
    val list = places.ifEmpty { sampleMapPlaces() }
    BoxWithConstraints(modifier = modifier) {
        val n = list.size.coerceAtLeast(1)
        val pinPositions = List(n) { i ->
            val hFrac = when (n) {
                1 -> 0.5f
                else -> 0.12f + i * (0.76f / (n - 1).coerceAtLeast(1))
            }
            val vFrac = 0.38f + (i % 3) * 0.08f
            Pair(
                maxWidth * hFrac,
                maxHeight * vFrac,
            )
        }
        Canvas(modifier = Modifier.fillMaxSize()) {
            val pts = pinPositions.map { (xd, yd) ->
                Offset(x = xd.toPx(), y = yd.toPx())
            }
            if (pts.size >= 2) {
                val path = Path().apply {
                    moveTo(pts.first().x, pts.first().y)
                    for (i in 1 until pts.size) {
                        lineTo(pts[i].x, pts[i].y)
                    }
                }
                drawPath(
                    path = path,
                    color = RouteBlue,
                    style = Stroke(width = 10f, cap = StrokeCap.Round)
                )
            }
        }
        list.forEachIndexed { index, place ->
            val (x, y) = pinPositions[index]
            val pinColor = if (index == 0) PinBlue else PinTeal
            val selected = place.title == selectedPlace.title
            Icon(
                imageVector = Icons.Filled.LocationOn,
                contentDescription = place.title,
                tint = pinColor,
                modifier = Modifier
                    .offset(x = x - 18.dp, y = y - 36.dp)
                    .size(if (selected) 44.dp else 40.dp)
                    .clickable { onPlaceSelected(place) }
            )
        }
    }
}

@Composable
private fun MapPlaceSummaryCard(
    place: MapPlace,
    onDirections: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(Dimens.radius16),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Dimens.space16),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Dimens.space12)
        ) {
            AsyncImage(
                model = ImageRequest.Builder(context)
                    .data(place.imageUrl)
                    .crossfade(true)
                    .build(),
                contentDescription = place.title,
                modifier = Modifier
                    .size(72.dp)
                    .clip(RoundedCornerShape(Dimens.radius12)),
                contentScale = ContentScale.Crop
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = place.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = place.timeRange,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = place.distanceLabel,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Button(
                onClick = onDirections,
                shape = RoundedCornerShape(Dimens.radius12),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Text(
                    text = "Directions",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Preview(showBackground = true, heightDp = 780)
@Composable
private fun MapViewScreenPreview() {
    TravelGenieAITheme {
        MapViewScreen(onBack = {})
    }
}