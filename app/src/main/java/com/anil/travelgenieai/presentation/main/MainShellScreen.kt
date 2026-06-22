package com.anil.travelgenieai.presentation.main

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.FabPosition
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.dp
import com.anil.travelgenieai.data.model.DestinationJson
import com.anil.travelgenieai.navigation.BottomNavDestination
import com.anil.travelgenieai.navigation.TravelGenieBottomBar
import com.anil.travelgenieai.presentation.destination.DestinationDetailScreen
import com.anil.travelgenieai.presentation.explore.ExploreScreen
import com.anil.travelgenieai.presentation.home.HomeScreen
import com.anil.travelgenieai.presentation.planner.AiGeneratingScreen
import com.anil.travelgenieai.presentation.planner.DayDetailScreen
import com.anil.travelgenieai.presentation.planner.DayDetailUiState
import com.anil.travelgenieai.presentation.planner.GenerateItineraryScreen
import com.anil.travelgenieai.presentation.planner.MapViewScreen
import com.anil.travelgenieai.presentation.planner.PlanNewTripScreen
import com.anil.travelgenieai.presentation.profile.ProfileScreen
import com.anil.travelgenieai.presentation.saved.SavedTripsScreen

private const val PLAN_SHEET_FORM = 0
private const val PLAN_SHEET_GENERATING = 1
private const val PLAN_SHEET_RESULT = 2

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainShellScreen(modifier: Modifier = Modifier) {
    var selectedRoute by rememberSaveable { mutableStateOf(BottomNavDestination.HOME.route) }
    var planNewTripOpen by rememberSaveable { mutableStateOf(false) }
    var planSheetStep by rememberSaveable { mutableIntStateOf(PLAN_SHEET_FORM) }
    var dayDetailState by remember { mutableStateOf<DayDetailUiState?>(null) }
    var mapViewOpen by rememberSaveable { mutableStateOf(false) }
    /** When true, the next time the plan sheet opens it should show the itinerary, not the form. */
    var resumePlanSheetToItinerary by remember { mutableStateOf(false) }
    var destinationDetail by remember { mutableStateOf<DestinationJson?>(null) }
    val planSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = false)

    LaunchedEffect(planNewTripOpen) {
        if (planNewTripOpen) {
            if (resumePlanSheetToItinerary) {
                planSheetStep = PLAN_SHEET_RESULT
                resumePlanSheetToItinerary = false
            } else {
                planSheetStep = PLAN_SHEET_FORM
            }
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        floatingActionButtonPosition = FabPosition.End,
        floatingActionButton = {
            if (destinationDetail == null && dayDetailState == null && !mapViewOpen) {
                FloatingActionButton(
                    onClick = { planNewTripOpen = true },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = "Plan new trip"
                    )
                }
            }
        },
        bottomBar = {
            if (destinationDetail == null && dayDetailState == null && !mapViewOpen) {
                TravelGenieBottomBar(
                    selectedRoute = selectedRoute,
                    onTabSelected = { selectedRoute = it.route }
                )
            }
        }
    ) { innerPadding ->
        if (dayDetailState == null && !mapViewOpen) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                val detail = destinationDetail
                if (detail != null) {
                    DestinationDetailScreen(
                        destination = detail,
                        onBack = { destinationDetail = null },
                        onPlanTrip = { planNewTripOpen = true },
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    when (selectedRoute) {
                        BottomNavDestination.HOME.route -> HomeScreen(
                            onDestinationClick = { destinationDetail = it },
                            onSearchBarClick = {
                                selectedRoute = BottomNavDestination.EXPLORE.route
                            }
                        )
                        BottomNavDestination.EXPLORE.route -> ExploreScreen(
                            onDestinationClick = { destinationDetail = it }
                        )
                        BottomNavDestination.SAVED.route -> SavedTripsScreen()
                        BottomNavDestination.PROFILE.route -> ProfileScreen()
                        else -> HomeScreen(
                            onDestinationClick = { destinationDetail = it },
                            onSearchBarClick = {
                                selectedRoute = BottomNavDestination.EXPLORE.route
                            }
                        )
                    }
                }
            }
        } else {
            // Day detail is composed above this Scaffold (full window). Keep slot for insets.
            Spacer(modifier = Modifier.fillMaxSize())
        }
    }

    if (planNewTripOpen) {
        ModalBottomSheet(
            onDismissRequest = {
                planNewTripOpen = false
                planSheetStep = PLAN_SHEET_FORM
                dayDetailState = null
                mapViewOpen = false
            },
            sheetState = planSheetState,
            dragHandle = { BottomSheetDefaults.DragHandle() }
        ) {
            val maxSheetHeight =
                (LocalConfiguration.current.screenHeightDp * 0.90f).dp
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = maxSheetHeight)
            ) {
                when (planSheetStep) {
                    PLAN_SHEET_FORM -> PlanNewTripScreen(
                        onClose = {
                            planNewTripOpen = false
                            planSheetStep = PLAN_SHEET_FORM
                            dayDetailState = null
                            mapViewOpen = false
                        },
                        initialDestination = destinationDetail?.let { "${it.destination}, ${it.country}" },
                        onGenerateItinerary = { planSheetStep = PLAN_SHEET_GENERATING }
                    )
                    PLAN_SHEET_GENERATING -> AiGeneratingScreen(
                        onComplete = { planSheetStep = PLAN_SHEET_RESULT },
                        modifier = Modifier.fillMaxWidth()
                    )
                    PLAN_SHEET_RESULT -> GenerateItineraryScreen(
                        onClose = {
                            planNewTripOpen = false
                            planSheetStep = PLAN_SHEET_FORM
                            dayDetailState = null
                            mapViewOpen = false
                        },
                        tripTitle = destinationDetail?.let { "${it.destination} Getaway" } ?: "Bali Getaway",
                        tripDatesSummary = "12 - 16 May 2024 - 5 Days",
                        onViewDetails = {
                            dayDetailState = it
                            mapViewOpen = false
                            planNewTripOpen = false
                        },
                        onMapView = {
                            dayDetailState = null
                            mapViewOpen = true
                            planNewTripOpen = false
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                    else -> PlanNewTripScreen(
                        onClose = {
                            planNewTripOpen = false
                            planSheetStep = PLAN_SHEET_FORM
                            dayDetailState = null
                            mapViewOpen = false
                        },
                        initialDestination = destinationDetail?.let { "${it.destination}, ${it.country}" },
                        onGenerateItinerary = { planSheetStep = PLAN_SHEET_GENERATING }
                    )
                }
            }
        }
    }

        val dayDetail = dayDetailState
        if (dayDetail != null) {
            BackHandler {
                dayDetailState = null
                resumePlanSheetToItinerary = true
                planNewTripOpen = true
            }
            DayDetailScreen(
                state = dayDetail,
                onBack = {
                    dayDetailState = null
                    resumePlanSheetToItinerary = true
                    planNewTripOpen = true
                },
                onNavigateToMap = {
                    dayDetailState = null
                    mapViewOpen = true
                    planNewTripOpen = false
                },
                modifier = Modifier.fillMaxSize()
            )
        }
        if (mapViewOpen) {
            BackHandler {
                mapViewOpen = false
                resumePlanSheetToItinerary = true
                planNewTripOpen = true
            }
            MapViewScreen(
                onBack = {
                    mapViewOpen = false
                    resumePlanSheetToItinerary = true
                    planNewTripOpen = true
                },
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}
