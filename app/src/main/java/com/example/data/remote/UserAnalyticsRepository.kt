package com.example.data.remote

import android.content.Context
import com.example.BuildConfig
import com.example.R
import com.example.model.DeviceProfile
import com.example.model.DeviceTier
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class UserAnalyticsRepository(private val db: FirebaseFirestore) {

    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val auth = Firebase.auth

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("Google Sign-In is required before accessing Firestore.")
    }

    fun isVerifiedOwner(user: FirebaseUser?): Boolean {
        return user != null &&
            user.isEmailVerified &&
            user.email.equals(OWNER_EMAIL, ignoreCase = true)
    }

    /**
     * Registers or updates the signed-in user's device telemetry heartbeat in `/app_users/{uid}`.
     * Includes verified Gmail, Android version, public IP, and approximate city/country location
     * (strictly readable in list form only by verified Owner account).
     * Preserves immutable `createdAt`, `userId`, and existing `boostCount` on partial updates.
     */
    suspend fun recordPresence(
        profile: DeviceProfile,
        tier: DeviceTier,
        lastGameName: String,
        networkInfo: com.example.engine.DeviceNetworkInfo? = null
    ): Result<Unit> {
        var docPath = "app_users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val docRef = db.collection(COLLECTION_APP_USERS).document(uid)
            docPath = docRef.path

            val safeModel = profile.model.trim().ifBlank { "Android Device" }.take(80)
            val safeMfg = profile.manufacturer.trim().ifBlank { "Android" }.take(50)
            val safeTier = tier.name
            val safeRam = profile.totalRamMb.coerceIn(0L, 262_144L)
            val safeHz = profile.maxSupportedRefreshRateHz.toInt().coerceIn(30, 360)
            val safeVer = BuildConfig.VERSION_NAME.trim().ifBlank { "2.3.0" }.take(30)
            val safeCode = BuildConfig.VERSION_CODE.coerceIn(1, 999_999)
            val safeGame = lastGameName.trim().take(80)
            val safeEmail = auth.currentUser?.email.orEmpty().trim().take(120)
            val safeAndroid = (networkInfo?.androidVersionLabel ?: "Android ${profile.androidVersion} (API ${profile.sdkInt})").trim().take(40)
            val safeIp = networkInfo?.deviceIp.orEmpty().trim().take(64)
            val safeLoc = networkInfo?.locationLabel.orEmpty().trim().take(100)
            val safeIsp = networkInfo?.ispName.orEmpty().trim().take(80)

            val existing = docRef.get().await()
            if (!existing.exists()) {
                val createPayload = mapOf(
                    "userId" to uid,
                    "deviceModel" to safeModel,
                    "manufacturer" to safeMfg,
                    "deviceTier" to safeTier,
                    "ramMb" to safeRam,
                    "maxHz" to safeHz,
                    "appVersion" to safeVer,
                    "versionCode" to safeCode,
                    "boostCount" to 0L,
                    "lastGameName" to safeGame,
                    "userEmail" to safeEmail,
                    "androidVersion" to safeAndroid,
                    "deviceIp" to safeIp,
                    "locationLabel" to safeLoc,
                    "ispName" to safeIsp,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                    "lastActiveAt" to FieldValue.serverTimestamp()
                )
                docRef.set(createPayload).await()
            } else {
                val updatePayload = mutableMapOf<String, Any>(
                    "deviceModel" to safeModel,
                    "manufacturer" to safeMfg,
                    "deviceTier" to safeTier,
                    "ramMb" to safeRam,
                    "maxHz" to safeHz,
                    "appVersion" to safeVer,
                    "versionCode" to safeCode,
                    "lastGameName" to safeGame,
                    "userEmail" to safeEmail,
                    "androidVersion" to safeAndroid,
                    "updatedAt" to FieldValue.serverTimestamp(),
                    "lastActiveAt" to FieldValue.serverTimestamp()
                )
                if (safeIp.isNotBlank()) updatePayload["deviceIp"] = safeIp
                if (safeLoc.isNotBlank()) updatePayload["locationLabel"] = safeLoc
                if (safeIsp.isNotBlank()) updatePayload["ispName"] = safeIsp
                docRef.update(updatePayload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    /**
     * Atomically increments `boostCount` via `FieldValue.increment(1)` when Boost is activated.
     */
    suspend fun recordBoostActivation(
        profile: DeviceProfile,
        tier: DeviceTier,
        gameName: String,
        networkInfo: com.example.engine.DeviceNetworkInfo? = null
    ): Result<Unit> {
        var docPath = "app_users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val docRef = db.collection(COLLECTION_APP_USERS).document(uid)
            docPath = docRef.path

            val safeGame = gameName.trim().take(80)
            val safeEmail = auth.currentUser?.email.orEmpty().trim().take(120)
            val safeAndroid = (networkInfo?.androidVersionLabel ?: "Android ${profile.androidVersion} (API ${profile.sdkInt})").trim().take(40)
            val safeIp = networkInfo?.deviceIp.orEmpty().trim().take(64)
            val safeLoc = networkInfo?.locationLabel.orEmpty().trim().take(100)
            val safeIsp = networkInfo?.ispName.orEmpty().trim().take(80)

            val existing = docRef.get().await()
            if (!existing.exists()) {
                val createPayload = mapOf(
                    "userId" to uid,
                    "deviceModel" to profile.model.trim().ifBlank { "Android Device" }.take(80),
                    "manufacturer" to profile.manufacturer.trim().ifBlank { "Android" }.take(50),
                    "deviceTier" to tier.name,
                    "ramMb" to profile.totalRamMb.coerceIn(0L, 262_144L),
                    "maxHz" to profile.maxSupportedRefreshRateHz.toInt().coerceIn(30, 360),
                    "appVersion" to BuildConfig.VERSION_NAME.trim().ifBlank { "2.3.0" }.take(30),
                    "versionCode" to BuildConfig.VERSION_CODE.coerceIn(1, 999_999),
                    "boostCount" to 1L,
                    "lastGameName" to safeGame,
                    "userEmail" to safeEmail,
                    "androidVersion" to safeAndroid,
                    "deviceIp" to safeIp,
                    "locationLabel" to safeLoc,
                    "ispName" to safeIsp,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                    "lastActiveAt" to FieldValue.serverTimestamp()
                )
                docRef.set(createPayload).await()
            } else {
                val updateMap = mutableMapOf<String, Any>(
                    "boostCount" to FieldValue.increment(1L),
                    "lastGameName" to safeGame,
                    "userEmail" to safeEmail,
                    "androidVersion" to safeAndroid,
                    "updatedAt" to FieldValue.serverTimestamp(),
                    "lastActiveAt" to FieldValue.serverTimestamp()
                )
                if (safeIp.isNotBlank()) updateMap["deviceIp"] = safeIp
                if (safeLoc.isNotBlank()) updateMap["locationLabel"] = safeLoc
                if (safeIsp.isNotBlank()) updateMap["ispName"] = safeIsp
                docRef.update(updateMap).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    /**
     * Real-time stream of all ULTRA FPS users — strictly permitted ONLY when verified Owner email is signed in.
     */
    fun observeAllUsersForOwner(): Flow<List<AppUserRecord>> = flow {
        val current = auth.currentUser
        if (!isVerifiedOwner(current)) {
            throw SecurityException("Restricted to verified Owner account ($OWNER_EMAIL)")
        }
        val uid = current!!.uid
        emitAll(
            db.collection(COLLECTION_APP_USERS)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        AppUserRecord::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.lastActiveEpochMs() }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, COLLECTION_APP_USERS)
                    }
                    throw error
                }
        )
    }

    /**
     * Real-time listener on the signed-in user's own `/app_users/{uid}` document
     * to react immediately when the Owner blocks/unblocks access or pushes a recommended preset.
     */
    fun observeMyControlState(uid: String): Flow<UserControlState> = flow {
        val safeUid = uid.trim()
        if (safeUid.isEmpty()) {
            emit(UserControlState())
            return@flow
        }
        emitAll(
            db.collection(COLLECTION_APP_USERS)
                .document(safeUid)
                .snapshots()
                .map { snapshot ->
                    if (!snapshot.exists()) {
                        UserControlState()
                    } else {
                        val rec = snapshot.toObject(AppUserRecord::class.java)
                        UserControlState(
                            isBlocked = rec?.isBlocked == true,
                            blockReason = rec?.blockReason.orEmpty(),
                            remotePreset = rec?.toRemotePresetOrNull()
                        )
                    }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == safeUid) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, "$COLLECTION_APP_USERS/$safeUid")
                    }
                    emit(UserControlState())
                }
        )
    }

    /**
     * Owner-only action: blocks or unblocks a user by Firestore UID (never blocks the owner account itself).
     */
    suspend fun setUserBlocked(
        targetUid: String,
        blocked: Boolean,
        reason: String
    ): Result<Unit> {
        val cleanUid = targetUid.trim()
        val docPath = "$COLLECTION_APP_USERS/$cleanUid"
        return try {
            val current = auth.currentUser
            if (!isVerifiedOwner(current)) {
                return Result.failure(SecurityException("Owner verification required ($OWNER_EMAIL)"))
            }
            if (cleanUid.isEmpty() || cleanUid == current!!.uid) {
                return Result.failure(IllegalArgumentException("Cannot block the active owner account."))
            }
            val safeReason = if (blocked) reason.trim().take(160) else ""
            val payload = mapOf<String, Any>(
                "isBlocked" to blocked,
                "blockReason" to safeReason,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection(COLLECTION_APP_USERS).document(cleanUid).update(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    /**
     * Owner-only action: pushes a recommended preset to a user for 1-tap confirmed apply.
     */
    suspend fun pushRemotePreset(
        targetUid: String,
        weaponClass: com.example.model.WeaponClass,
        headshotFeel: com.example.model.HeadshotFeel,
        dpiBoostPct: Int,
        fireButtonPct: Int,
        note: String
    ): Result<Unit> {
        val cleanUid = targetUid.trim()
        val docPath = "$COLLECTION_APP_USERS/$cleanUid"
        return try {
            if (!isVerifiedOwner(auth.currentUser)) {
                return Result.failure(SecurityException("Owner verification required ($OWNER_EMAIL)"))
            }
            if (cleanUid.isEmpty()) {
                return Result.failure(IllegalArgumentException("Target user ID is missing."))
            }
            val presetId = "p_${System.currentTimeMillis()}"
            val payload = mapOf<String, Any>(
                "remoteWeapon" to weaponClass.name,
                "remoteFeel" to headshotFeel.name,
                "remoteDpiPct" to dpiBoostPct.coerceIn(0, 20),
                "remoteFirePct" to fireButtonPct.coerceIn(35, 65),
                "remoteNote" to note.trim().take(1500),
                "remotePresetId" to presetId,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection(COLLECTION_APP_USERS).document(cleanUid).update(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    companion object {
        const val COLLECTION_APP_USERS = "app_users"
    }
}
