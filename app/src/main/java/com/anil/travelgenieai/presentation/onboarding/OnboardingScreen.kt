package com.anil.travelgenieai.presentation.onboarding

import androidx.annotation.DrawableRes
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.anil.travelgenieai.R
import com.anil.travelgenieai.ui.theme.Dimens
import com.anil.travelgenieai.ui.theme.Gray200
import com.anil.travelgenieai.ui.theme.TravelGenieAITheme
import kotlinx.coroutines.launch

private data class OnboardingStep(
    @DrawableRes val illustrationRes: Int,
    val title: String,
    val subtitle: String
)

private val onboardingSteps = listOf(
    OnboardingStep(
        illustrationRes = R.drawable.discover_places,
        title = "Discover \n Amazing Places",
        subtitle = "Explore top destinations \n and hidden gems around \n the world."
    ),
    OnboardingStep(
        illustrationRes = R.drawable.ai,
        title = "AI-Powered \n Itineraries",
        subtitle = "Get personalized itineraries \n crafted by advanced AI."
    ),
    OnboardingStep(
        illustrationRes = R.drawable.wallet_budght,
        title = "Plan Within \n Your Budget",
        subtitle = "Smart budget planning and \n tracking to make your trips \n worry-free."
    )
)

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun OnboardingScreen(
    onFinished: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: OnboardingViewModel = viewModel()
) {
    val pagerState = rememberPagerState(pageCount = { onboardingSteps.size })
    val scope = rememberCoroutineScope()
    val isLastPage = pagerState.currentPage == onboardingSteps.lastIndex

    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) { page ->
                OnboardingPage(step = onboardingSteps[page])
            }

            OnboardingBottomBar(
                pageCount = onboardingSteps.size,
                currentPage = pagerState.currentPage,
                isLastPage = isLastPage,
                onSkip = {
                    scope.launch {
                        viewModel.finishOnboarding()
                        onFinished()
                    }
                },
                onPrimary = {
                    scope.launch {
                        if (isLastPage) {
                            viewModel.finishOnboarding()
                            onFinished()
                        } else {
                            pagerState.animateScrollToPage(pagerState.currentPage + 1)
                        }
                    }
                }
            )
        }
    }
}

/** Single onboarding slide: hero illustration from drawable, title, and subtitle. */
@Composable
private fun OnboardingPage(step: OnboardingStep) {
    val imageShape = RoundedCornerShape(20.dp)
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(500.dp)
                .clip(imageShape),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = step.illustrationRes),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        }
        Column(
            modifier = Modifier.padding(bottom = Dimens.space16, top = Dimens.space48),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = step.title,
                style = MaterialTheme.typography.headlineMedium,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onBackground,
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp
            )
            Spacer(modifier = Modifier.height(Dimens.space12))
            Text(
                text = step.subtitle,
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = Dimens.space8),
                fontWeight = FontWeight.W400
            )
        }
    }
}

@Composable
private fun OnboardingBottomBar(
    pageCount: Int,
    currentPage: Int,
    isLastPage: Boolean,
    onSkip: () -> Unit,
    onPrimary: () -> Unit
) {
    val pillShape = RoundedCornerShape(28.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = Dimens.space16, vertical = Dimens.space24),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        TextButton(
            onClick = onSkip,
            modifier = Modifier.widthIn(min = 72.dp)
        ) {
            Text(
                text = "Skip",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(Dimens.space8),
            verticalAlignment = Alignment.CenterVertically
        ) {
            repeat(pageCount) { index ->
                val selected = currentPage == index
                Box(
                    modifier = Modifier
                        .size(if (selected) 10.dp else 8.dp)
                        .clip(CircleShape)
                        .background(
                            if (selected) MaterialTheme.colorScheme.primary
                            else Gray200
                        )
                )
            }
        }

        Button(
            onClick = onPrimary,
            modifier = Modifier.height(48.dp),
            shape = pillShape,
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ),
            contentPadding = PaddingValues(horizontal = Dimens.space24, vertical = Dimens.space8),
            elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
        ) {
            Text(
                text = if (isLastPage) "Get Started" else "Next",
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun OnboardingScreenPreview() {
    TravelGenieAITheme {
        OnboardingScreen(onFinished = {})
    }
}
