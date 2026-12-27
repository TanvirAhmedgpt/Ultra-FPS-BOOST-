package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.remote.UserAnalyticsRepository
import com.example.engine.configureAppCheck
import com.example.ui.MainViewModel
import com.example.ui.UltraFpsAppShell
import com.example.ui.auth.AuthScreen
import com.example.ui.auth.OwnerAnalyticsViewModel
import com.example.ui.auth.authStateFlow
import com.example.ui.auth.signOutGoogle
import com.example.ui.theme.UltraFpsTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        configureAppCheck(this, intent)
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
                AuthGatedApp(mainViewModel = viewModel)
            }
        }
    }
}

@Composable
private fun AuthGatedApp(mainViewModel: MainViewModel) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val currentUser by remember { Firebase.auth.authStateFlow() }
        .collectAsStateWithLifecycle(initialValue = Firebase.auth.currentUser)

    val user = currentUser
    if (user == null) {
        AuthScreen(onAuthSuccess = {})
    } else {
        key(user.uid) {
            val appContext = context.applicationContext
            val ownerAnalyticsViewModel: OwnerAnalyticsViewModel = viewModel(
                key = user.uid,
                factory = viewModelFactory {
                    initializer {
                        val db = FirebaseFirestore.getInstance(
                            appContext.getString(R.string.firestore_database_id)
                        )
                        OwnerAnalyticsViewModel(
                            repository = UserAnalyticsRepository(db),
                            currentUserId = user.uid,
                            currentUserEmail = user.email,
                            isEmailVerified = user.isEmailVerified
                        )
                    }
                }
            )

            val profile by mainViewModel.deviceProfile.collectAsStateWithLifecycle()
            val adaptivePlan by mainViewModel.adaptivePlan.collectAsStateWithLifecycle()
            val games by mainViewModel.games.collectAsStateWithLifecycle()
            val boostState by mainViewModel.boostState.collectAsStateWithLifecycle()

            var lastRecordedBoostStartMs by remember { mutableLongStateOf(0L) }

            // Record initial user presence & device telemetry upon sign-in
            LaunchedEffect(user.uid, games.firstOrNull()?.appName) {
                val gameName = games.firstOrNull()?.appName ?: "ULTRA FPS"
                ownerAnalyticsViewModel.syncPresence(
                    profile = profile,
                    tier = adaptivePlan.tier,
                    lastGameName = gameName
                )
            }

            // Record Boost activation in Firestore once per unique Boost session
            LaunchedEffect(boostState.isBoostActive, boostState.startedAtMs) {
                if (boostState.isBoostActive &&
                    boostState.startedAtMs > 0L &&
                    boostState.startedAtMs != lastRecordedBoostStartMs
                ) {
                    lastRecordedBoostStartMs = boostState.startedAtMs
                    val gameName = boostState.activeGameName
                        ?: games.firstOrNull()?.appName
                        ?: "ULTRA FPS"
                    ownerAnalyticsViewModel.recordBoost(
                        profile = profile,
                        tier = adaptivePlan.tier,
                        gameName = gameName
                    )
                }
            }

            UltraFpsAppShell(
                viewModel = mainViewModel,
                ownerAnalyticsViewModel = ownerAnalyticsViewModel,
                signedInEmail = user.email.orEmpty(),
                onSignOut = {
                    signOutGoogle(
                        credentialManager = credentialManager,
                        scope = scope
                    )
                }
            )
        }
    }
}
