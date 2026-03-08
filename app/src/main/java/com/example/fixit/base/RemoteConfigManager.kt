package com.example.fixit.base

import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.google.firebase.remoteconfig.FirebaseRemoteConfigSettings

object RemoteConfigManager {

    private const val PROFANITY_API_KEY = "profanity_api_key"
    private const val FETCH_INTERVAL_SECONDS = 86400L

    private val remoteConfig: FirebaseRemoteConfig by lazy {
        FirebaseRemoteConfig.getInstance().apply {
            val settings = FirebaseRemoteConfigSettings.Builder()
                .setMinimumFetchIntervalInSeconds(FETCH_INTERVAL_SECONDS)
                .build()
            setConfigSettingsAsync(settings)
            setDefaultsAsync(mapOf(PROFANITY_API_KEY to ""))
        }
    }

    fun fetch(onComplete: () -> Unit) {
        remoteConfig.fetchAndActivate().addOnCompleteListener {
            onComplete()
        }
    }

    fun getProfanityApiKey(): String {
        return remoteConfig.getString(PROFANITY_API_KEY)
    }
}
