package com.anil.travelgenieai.presentation.splash

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.anil.travelgenieai.data.local.UserPreferencesRepository
import kotlinx.coroutines.flow.first

class SplashViewModel(application: Application) : AndroidViewModel(application) {

    private val preferencesRepository = UserPreferencesRepository(application.applicationContext)

    suspend fun isOnboardingComplete(): Boolean =
        preferencesRepository.onboardingCompleted.first()
}
