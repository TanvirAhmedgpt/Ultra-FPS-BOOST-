package com.example.data.remote

import androidx.annotation.Keep
import com.example.model.DeviceTier
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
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
}

data class OwnerAnalyticsSummary(
    val totalUsers: Int = 0,
    val activeNowUsers: Int = 0,
    val activeTodayUsers: Int = 0,
    val totalBoosts: Long = 0L,
    val tierCounts: Map<DeviceTier, Int> = emptyMap(),
    val recentUsers: List<AppUserRecord> = emptyList()
)

sealed interface AnalyticsUiState<out T> {
    data object Loading : AnalyticsUiState<Nothing>
    data class Success<T>(val data: T) : AnalyticsUiState<T>
    data class Error(val message: String) : AnalyticsUiState<Nothing>
}
