package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.lifecycle.lifecycleScope
import com.example.ui.MainViewModel
import com.example.ui.UltraFpsAppShell
import com.example.ui.theme.UltraFpsTheme
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )

        // Apply highest supported refresh rate when Boost ON requests it; restore cleanly on OFF
        val monitor = (application as UltraFpsApp).container.telemetryMonitor
        lifecycleScope.launch {
            viewModel.boostState
                .map { it.isBoostActive && it.requestedMaxRefreshRate }
                .distinctUntilChanged()
                .collect { requestMax ->
                    if (requestMax) {
                        monitor.applyWindowRefreshRate(window, requestMax = true)
                    } else {
                        monitor.restoreWindowRefreshRate(window)
                    }
                }
        }

        setContent {
            UltraFpsTheme {
                UltraFpsAppShell(viewModel = viewModel)
            }
        }
    }
}
