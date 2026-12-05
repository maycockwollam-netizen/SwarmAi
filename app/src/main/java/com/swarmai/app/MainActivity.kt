package com.swarmai.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.swarmai.app.core.design.theme.SwarmTheme
import com.swarmai.app.navigation.SwarmApp
import com.swarmai.app.navigation.appViewModel
import com.swarmai.app.feature.settings.SettingsViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val settingsViewModel: SettingsViewModel = viewModel(factory = appViewModel { container ->
                SettingsViewModel(container.settingsRepository, container.providerRepository, container.agentRepository)
            })
            val themeMode by settingsViewModel.themeMode.collectAsStateWithLifecycle()
            val darkTheme = settingsViewModel.settingsRepository.isDarkThemeFor(
                themeMode,
                isSystemInDarkTheme(),
            )
            SwarmTheme(darkTheme = darkTheme) {
                SwarmApp(settingsViewModel = settingsViewModel)
            }
        }
    }
}