package com.anil.travelgenieai.presentation.onboarding

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.anil.travelgenieai.data.local.UserPreferencesRepository

class OnboardingViewModel(application: Application) : AndroidViewModel(application) {

    private val preferencesRepository = UserPreferencesRepository(application.applicationContext)

    suspend fun finishOnboarding() {
        preferencesRepository.setOnboardingCompleted(true)
    }
}
