package com.example.data.remote

import androidx.annotation.Keep
import com.example.model.DeviceTier
import com.example.model.HeadshotFeel
import com.example.model.WeaponClass
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.PropertyName
import com.google.firebase.firestore.ServerTimestamp

const val OWNER_EMAIL = "mimibd01862414612@gmail.com"

@Keep
@IgnoreExtraProperties
data class AppUserRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val deviceModel: String = "",
    val manufacturer: String = "",
    val deviceTier: String = DeviceTier.MID.name,
    val ramMb: Long = 0L,
    val maxHz: Int = 60,
    val appVersion: String = "",
    val versionCode: Int = 1,
    val boostCount: Long = 0L,
    val lastGameName: String = "",
    val userEmail: String = "",
    val androidVersion: String = "",
    val deviceIp: String = "",
    val locationLabel: String = "",
    val ispName: String = "",
    @get:PropertyName("isBlocked")
    @PropertyName("isBlocked")
    val isBlocked: Boolean = false,
    val blockReason: String = "",
    val remoteWeapon: String = "",
    val remoteFeel: String = "",
    val remoteDpiPct: Int = 0,
    val remoteFirePct: Int = 44,
    val remoteNote: String = "",
    val remotePresetId: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
    @ServerTimestamp val lastActiveAt: Timestamp? = null
) {
    fun safeDeviceTier(): DeviceTier {
        return enumValues<DeviceTier>().firstOrNull { it.name == deviceTier } ?: DeviceTier.MID
    }

    fun lastActiveEpochMs(): Long {
        return lastActiveAt?.toDate()?.time
            ?: updatedAt?.toDate()?.time
            ?: createdAt?.toDate()?.time
            ?: 0L
    }

    fun toRemotePresetOrNull(): RemotePresetRecommendation? {
        if (remotePresetId.isBlank() || remoteWeapon.isBlank()) return null
        val weapon = runCatching { WeaponClass.valueOf(remoteWeapon) }.getOrNull() ?: return null
        val feel = runCatching { HeadshotFeel.valueOf(remoteFeel) }.getOrDefault(HeadshotFeel.PRO)
        return RemotePresetRecommendation(
            presetId = remotePresetId.trim(),
            weaponClass = weapon,
            headshotFeel = feel,
            dpiBoostPct = remoteDpiPct.coerceIn(0, 20),
            fireButtonPct = remoteFirePct.coerceIn(35, 65),
            note = remoteNote.trim()
        )
    }
}

data class RemotePresetRecommendation(
    val presetId: String,
    val weaponClass: WeaponClass,
    val headshotFeel: HeadshotFeel,
    val dpiBoostPct: Int,
    val fireButtonPct: Int,
    val note: String
)

data class UserControlState(
    val isBlocked: Boolean = false,
    val blockReason: String = "",
    val remotePreset: RemotePresetRecommendation? = null
)

data class OwnerAnalyticsSummary(
    val totalUsers: Int = 0,
    val activeNowUsers: Int = 0,
    val activeTodayUsers: Int = 0,
    val totalBoosts: Long = 0L,
    val blockedUsers: Int = 0,
    val tierCounts: Map<DeviceTier, Int> = emptyMap(),
    val recentUsers: List<AppUserRecord> = emptyList()
)

sealed interface AnalyticsUiState<out T> {
    data object Loading : AnalyticsUiState<Nothing>
    data class Success<T>(val data: T) : AnalyticsUiState<T>
    data class Error(val message: String) : AnalyticsUiState<Nothing>
}
