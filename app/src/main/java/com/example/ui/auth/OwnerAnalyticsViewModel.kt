package com.example.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.remote.AnalyticsUiState
import com.example.data.remote.AppUserRecord
import com.example.data.remote.OWNER_EMAIL
import com.example.data.remote.OwnerAnalyticsSummary
import com.example.data.remote.UserAnalyticsRepository
import com.example.engine.DeviceNetworkInfo
import com.example.engine.DeviceNetworkInfoProvider
import com.example.model.DeviceProfile
import com.example.model.DeviceTier
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

import com.example.data.remote.UserControlState
import com.example.model.HeadshotFeel
import com.example.model.WeaponClass

class OwnerAnalyticsViewModel(
    private val repository: UserAnalyticsRepository,
    val currentUserId: String,
    val currentUserEmail: String?,
    val isEmailVerified: Boolean
) : ViewModel() {

    val isVerifiedOwner: Boolean =
        isEmailVerified && currentUserEmail.equals(OWNER_EMAIL, ignoreCase = true)

    private val _currentDeviceNetwork = MutableStateFlow(DeviceNetworkInfo())
    val currentDeviceNetwork: StateFlow<DeviceNetworkInfo> = _currentDeviceNetwork.asStateFlow()

    private val _ownerActionMessage = MutableStateFlow<String?>(null)
    val ownerActionMessage: StateFlow<String?> = _ownerActionMessage.asStateFlow()

    // Real-time own control state (never blocks verified owner account)
    val myControlState: StateFlow<UserControlState> =
        if (currentUserId.isBlank() || isVerifiedOwner) {
            flowOf(UserControlState()).stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000L),
                initialValue = UserControlState()
            )
        } else {
            repository.observeMyControlState(currentUserId)
                .stateIn(
                    scope = viewModelScope,
                    started = SharingStarted.WhileSubscribed(5_000L),
                    initialValue = UserControlState()
                )
        }

    init {
        refreshDeviceNetwork(forceRefresh = false)
    }

    val ownerAnalyticsState: StateFlow<AnalyticsUiState<OwnerAnalyticsSummary>> =
        if (!isVerifiedOwner) {
            flowOf<AnalyticsUiState<OwnerAnalyticsSummary>>(
                AnalyticsUiState.Error("Owner verification required ($OWNER_EMAIL)")
            ).stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000L),
                initialValue = AnalyticsUiState.Error("Owner verification required ($OWNER_EMAIL)")
            )
        } else {
            repository.observeAllUsersForOwner()
                .map<List<AppUserRecord>, AnalyticsUiState<OwnerAnalyticsSummary>> { users ->
                    AnalyticsUiState.Success(buildSummary(users))
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val root = firestoreError ?: error
                    emit(
                        AnalyticsUiState.Error(
                            root.message ?: "Unable to load live user database"
                        )
                    )
                }
                .stateIn(
                    scope = viewModelScope,
                    started = SharingStarted.WhileSubscribed(5_000L),
                    initialValue = AnalyticsUiState.Loading
                )
        }

    fun refreshDeviceNetwork(forceRefresh: Boolean = true) {
        viewModelScope.launch {
            _currentDeviceNetwork.value = DeviceNetworkInfoProvider.fetch(forceRefresh = forceRefresh)
        }
    }

    fun syncPresence(
        profile: DeviceProfile,
        tier: DeviceTier,
        lastGameName: String
    ) {
        if (currentUserId.isBlank()) return
        viewModelScope.launch {
            val networkInfo = DeviceNetworkInfoProvider.fetch(forceRefresh = false)
            _currentDeviceNetwork.value = networkInfo
            repository.recordPresence(
                profile = profile,
                tier = tier,
                lastGameName = lastGameName,
                networkInfo = networkInfo
            )
        }
    }

    fun recordBoost(
        profile: DeviceProfile,
        tier: DeviceTier,
        gameName: String
    ) {
        if (currentUserId.isBlank()) return
        viewModelScope.launch {
            val networkInfo = DeviceNetworkInfoProvider.fetch(forceRefresh = false)
            _currentDeviceNetwork.value = networkInfo
            repository.recordBoostActivation(
                profile = profile,
                tier = tier,
                gameName = gameName,
                networkInfo = networkInfo
            )
        }
    }

    fun setUserBlocked(targetUid: String, blocked: Boolean, reason: String) {
        if (!isVerifiedOwner) return
        viewModelScope.launch {
            val res = repository.setUserBlocked(targetUid, blocked, reason)
            _ownerActionMessage.value = res.fold(
                onSuccess = {
                    if (blocked) "User blocked from ULTRA FPS." else "User unblocked successfully."
                },
                onFailure = { err ->
                    err.message ?: "Failed to update block status."
                }
            )
        }
    }

    fun pushRemotePreset(
        targetUid: String,
        weaponClass: WeaponClass,
        headshotFeel: HeadshotFeel,
        dpiBoostPct: Int,
        fireButtonPct: Int,
        note: String
    ) {
        if (!isVerifiedOwner) return
        viewModelScope.launch {
            val res = repository.pushRemotePreset(
                targetUid = targetUid,
                weaponClass = weaponClass,
                headshotFeel = headshotFeel,
                dpiBoostPct = dpiBoostPct,
                fireButtonPct = fireButtonPct,
                note = note
            )
            _ownerActionMessage.value = res.fold(
                onSuccess = { "Recommended preset sent (${weaponClass.shortCode} • ${headshotFeel.shortCode})." },
                onFailure = { err -> err.message ?: "Failed to send preset." }
            )
        }
    }

    fun clearOwnerActionMessage() {
        _ownerActionMessage.value = null
    }

    private fun buildSummary(users: List<AppUserRecord>): OwnerAnalyticsSummary {
        val now = System.currentTimeMillis()
        val activeNowCutoff = now - 15L * 60L * 1000L
        val activeTodayCutoff = now - 24L * 60L * 60L * 1000L

        var activeNow = 0
        var activeToday = 0
        var blockedCount = 0
        var totalBoosts = 0L
        val tierMap = DeviceTier.entries.associateWith { 0 }.toMutableMap()

        users.forEach { user ->
            val seenAt = user.lastActiveEpochMs()
            if (seenAt >= activeNowCutoff) activeNow++
            if (seenAt >= activeTodayCutoff) activeToday++
            if (user.isBlocked) blockedCount++
            totalBoosts += user.boostCount.coerceAtLeast(0L)
            val tier = user.safeDeviceTier()
            tierMap[tier] = (tierMap[tier] ?: 0) + 1
        }

        return OwnerAnalyticsSummary(
            totalUsers = users.size,
            activeNowUsers = activeNow,
            activeTodayUsers = activeToday,
            totalBoosts = totalBoosts,
            blockedUsers = blockedCount,
            tierCounts = tierMap,
            recentUsers = users.take(50)
        )
    }
}
