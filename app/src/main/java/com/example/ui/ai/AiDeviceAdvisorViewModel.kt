package com.example.ui.ai

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.remote.AppUserRecord
import com.example.model.DeviceProfile
import com.example.model.DeviceTier
import com.example.model.HeadshotFeel
import com.example.model.LanguageMode
import com.example.model.LiveTelemetry
import com.example.model.WeaponClass
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "AiDeviceAdvisorVM"
private const val PRIMARY_MODEL = "gemini-4-hydrogen"
private const val FALLBACK_MODEL = "gemini-3.5-flash-lite"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded"
)

data class AiDeviceRecommendation(
    val deviceTierReason: String,
    val recommendedDpiBoostPct: Int,
    val recommendedWeapon: WeaponClass,
    val recommendedFeel: HeadshotFeel,
    val recommendedFireBtnPct: Int,
    val general: Int,
    val redDot: Int,
    val scope2x: Int,
    val scope4x: Int,
    val sniperScope: Int,
    val graphicsPreset: String,
    val summaryEn: String,
    val summaryBn: String,
    val tips: List<String>,
    val isLocalFallback: Boolean = false
) {
    fun formatFreeFireSliders(): String = buildString {
        appendLine("ULTRA FPS Setup (${recommendedWeapon.shortCode} • ${recommendedFeel.shortCode})")
        appendLine("General: $general | Red Dot: $redDot")
        appendLine("2x Scope: $scope2x | 4x Scope: $scope4x")
        appendLine("Sniper Scope: $sniperScope | Fire Button: $recommendedFireBtnPct%")
        appendLine("Shizuku DPI Boost: +$recommendedDpiBoostPct% | Graphics: $graphicsPreset")
    }.trim()
}

data class DeveloperAiSuggestion(
    val developerBriefBn: String,
    val weaponClass: WeaponClass,
    val headshotFeel: HeadshotFeel,
    val dpiBoostPct: Int,
    val fireButtonPct: Int,
    val general: Int,
    val redDot: Int,
    val scope2x: Int,
    val scope4x: Int,
    val sniperScope: Int,
    val graphicsPreset: String,
    val messageForUser: String,
    val isLocalFallback: Boolean = false
)

sealed interface AiAdvisorUiState {
    data object Idle : AiAdvisorUiState
    data class Loading(val statusLabel: String) : AiAdvisorUiState
    data class Success(val recommendation: AiDeviceRecommendation) : AiAdvisorUiState
    data class Error(val message: String, val isAppCheckError: Boolean = false) : AiAdvisorUiState
}

sealed interface AiCoachChatState {
    data object Idle : AiCoachChatState
    data object Loading : AiCoachChatState
    data class Streaming(val text: String) : AiCoachChatState
    data class Success(val text: String) : AiCoachChatState
    data class Error(val message: String) : AiCoachChatState
}

sealed interface DeveloperAiSuggestState {
    data object Idle : DeveloperAiSuggestState
    data object Loading : DeveloperAiSuggestState
    data class Success(val suggestion: DeveloperAiSuggestion) : DeveloperAiSuggestState
    data class Error(val message: String) : DeveloperAiSuggestState
}

class AiDeviceAdvisorViewModel : ViewModel() {

    private val deviceSchema: Schema by lazy {
        Schema.obj(
            properties = mapOf(
                "deviceTierReason" to Schema.string("Concise 1-sentence explanation of why this phone is Low/Mid/High/Flagship"),
                "recommendedDpiBoostPct" to Schema.integer("Safe Shizuku DPI boost percentage between 0 and 20"),
                "recommendedWeapon" to Schema.enumeration(
                    values = WeaponClass.entries.map { it.name },
                    description = "Best default Free Fire weapon mode; prefer ALL_ROUND for general BR players"
                ),
                "recommendedFeel" to Schema.enumeration(
                    values = HeadshotFeel.entries.map { it.name },
                    description = "Headshot feel tuning: STEADY, PRO, or SNAP"
                ),
                "recommendedFireBtnPct" to Schema.integer("Recommended Free Fire fire button size percentage between 35 and 65"),
                "general" to Schema.integer("Free Fire General sensitivity slider between 60 and 200"),
                "redDot" to Schema.integer("Free Fire Red Dot sensitivity slider between 60 and 200"),
                "scope2x" to Schema.integer("Free Fire 2x Scope sensitivity slider between 60 and 200"),
                "scope4x" to Schema.integer("Free Fire 4x Scope sensitivity slider between 60 and 200"),
                "sniperScope" to Schema.integer("Free Fire Sniper/AWM Scope sensitivity slider between 60 and 200"),
                "graphicsPreset" to Schema.string("Best graphics + FPS combo e.g. Smooth + High FPS or Ultra + Max FPS"),
                "summaryEn" to Schema.string("Plain English 2-sentence tuning explanation referencing this phone's RAM/Hz/DPI"),
                "summaryBn" to Schema.string("Natural Bengali 2-sentence tuning explanation referencing this phone's RAM/Hz/DPI"),
                "tips" to Schema.array(
                    items = Schema.string("Short actionable gameplay or cooling tip"),
                    description = "Exactly 3 concise actionable tips"
                )
            )
        )
    }

    private val developerSuggestSchema: Schema by lazy {
        Schema.obj(
            properties = mapOf(
                "developerBriefBn" to Schema.string("Short note in Bengali addressing the app developer: explain why this setup fits this customer's phone"),
                "recommendedWeapon" to Schema.enumeration(
                    values = WeaponClass.entries.map { it.name },
                    description = "Best weapon mode for this customer's phone"
                ),
                "recommendedFeel" to Schema.enumeration(
                    values = HeadshotFeel.entries.map { it.name },
                    description = "Best headshot feel: STEADY, PRO, or SNAP"
                ),
                "recommendedDpiBoostPct" to Schema.integer("Safe Shizuku DPI boost percentage between 0 and 20"),
                "recommendedFireBtnPct" to Schema.integer("Recommended fire button size percentage between 35 and 65"),
                "general" to Schema.integer("Free Fire General sensitivity (60..200)"),
                "redDot" to Schema.integer("Free Fire Red Dot sensitivity (60..200)"),
                "scope2x" to Schema.integer("Free Fire 2x Scope sensitivity (60..200)"),
                "scope4x" to Schema.integer("Free Fire 4x Scope sensitivity (60..200)"),
                "sniperScope" to Schema.integer("Free Fire Sniper/AWM Scope sensitivity (60..200)"),
                "graphicsPreset" to Schema.string("Recommended graphics + FPS setting"),
                "messageForUserBn" to Schema.string("Friendly complete Bengali coaching message written directly from the developer to the player (max 1100 chars) explaining exact DPI, in-game General/Red Dot/2x/4x/AWM sliders, fire button size, how to drag & use properly so they play smoothly")
            )
        )
    }

    private fun createStructuredModel(
        modelName: String,
        level: ThinkingLevel,
        schema: Schema
    ): GenerativeModel = Firebase.ai.generativeModel(
        modelName = modelName,
        generationConfig = generationConfig {
            responseMimeType = "application/json"
            responseSchema = schema
            maxOutputTokens = 4096
            thinkingConfig = thinkingConfig {
                thinkingLevel = level
            }
        }
    )

    private fun createChatModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                maxOutputTokens = 1024
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private val primaryDeviceModel by lazy {
        createStructuredModel(PRIMARY_MODEL, ThinkingLevel.LOW, deviceSchema)
    }
    private val fallbackDeviceModel by lazy {
        createStructuredModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL, deviceSchema)
    }

    private val primaryDevSuggestModel by lazy {
        createStructuredModel(PRIMARY_MODEL, ThinkingLevel.LOW, developerSuggestSchema)
    }
    private val fallbackDevSuggestModel by lazy {
        createStructuredModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL, developerSuggestSchema)
    }

    private val primaryChatModel by lazy {
        createChatModel(PRIMARY_MODEL, ThinkingLevel.LOW)
    }
    private val fallbackChatModel by lazy {
        createChatModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL)
    }

    private val _advisorState = MutableStateFlow<AiAdvisorUiState>(AiAdvisorUiState.Idle)
    val advisorState: StateFlow<AiAdvisorUiState> = _advisorState.asStateFlow()

    private val _coachState = MutableStateFlow<AiCoachChatState>(AiCoachChatState.Idle)
    val coachState: StateFlow<AiCoachChatState> = _coachState.asStateFlow()

    private val _developerSuggestState = MutableStateFlow<DeveloperAiSuggestState>(DeveloperAiSuggestState.Idle)
    val developerSuggestState: StateFlow<DeveloperAiSuggestState> = _developerSuggestState.asStateFlow()

    fun analyzeMyDevice(
        profile: DeviceProfile,
        tier: DeviceTier,
        telemetry: LiveTelemetry,
        currentSmallestWidthDp: Int,
        manualDpiActivePct: Int,
        languageMode: LanguageMode
    ) {
        viewModelScope.launch {
            _advisorState.value = AiAdvisorUiState.Loading(
                if (languageMode == LanguageMode.ENGLISH) {
                    "Analyzing ${profile.manufacturer} ${profile.model}..."
                } else {
                    "${profile.manufacturer} ${profile.model} বিশ্লেষণ করছে..."
                }
            )

            val prompt = """
                You are an expert Android gaming performance & Free Fire sensitivity engineer.
                Analyze this REAL Android device and return the safest, highest-performing JSON tuning plan.
                Important rules:
                - Safe non-cheat tuning only (Shizuku reversible DPI boost 0..20%, Free Fire 0..200 sensitivity sliders, graphics preset, fire button %).
                - Prefer ALL_ROUND weapon mode for BR versatility unless device specs strongly warrant something else.
                - For Low-End phones (<=4GB RAM / 60Hz): keep DPI modest (+3% to +8%), graphics Smooth + High FPS, higher General (175-198) to compensate lower touch sampling.
                - For Mid-Range (6-8GB RAM / 90-120Hz): balanced DPI (+5% to +10%), graphics Smooth/Standard + High FPS.
                - For High/Flagship (>=8-12GB RAM / 120-144Hz): crisp controlled DPI (+4% to +9%), avoid excessive DPI that causes aim overshoot over the head!
                - If battery temp >= 40°C, advise cooling & lower graphics. If ping >= 80ms, advise network stability.
                - Keep tips concise (1 short sentence each), strictly 3 tips, in ${if (languageMode == LanguageMode.ENGLISH) "English" else "Bengali"}.

                Device Specs:
                - Manufacturer & Model: ${profile.manufacturer} ${profile.model}
                - Device Tier: ${tier.name}
                - RAM: ${profile.totalRamMb} MB (~${profile.totalRamMb / 1024} GB), currently ${telemetry.ramUsagePercent}% used (${telemetry.availableRamMb} MB free)
                - CPU Cores: ${profile.cpuCores}, SoC: ${profile.socInfo}, ABI: ${profile.abi}
                - Display Hz: current ${telemetry.displayRefreshRateHz.toInt()} Hz, max ${profile.maxSupportedRefreshRateHz.toInt()} Hz
                - Android: ${profile.androidVersion} (API ${profile.sdkInt})
                - Current smallestWidthDp (DPI basis): ${currentSmallestWidthDp}dp, active app DPI boost: +${manualDpiActivePct}%
                - Battery Temp: ${telemetry.batteryTempCelsius}°C, Charging: ${telemetry.isCharging}, Thermal: ${telemetry.thermalLevel.name}
                - Network: ${telemetry.networkType}, Ping: ${telemetry.networkPingMs?.let { "${it}ms" } ?: "not tested"}
            """.trimIndent()

            try {
                val jsonText = runWithFallback(primaryDeviceModel, fallbackDeviceModel) { model ->
                    val sb = StringBuilder()
                    model.generateContentStream(prompt).collect { chunk ->
                        val delta = chunk.text
                        if (!delta.isNullOrEmpty()) {
                            sb.append(delta)
                        }
                    }
                    sb.toString()
                }
                if (jsonText.isBlank()) {
                    _advisorState.value = AiAdvisorUiState.Error("AI returned an empty response. Please retry.")
                    return@launch
                }
                val parsed = parseDeviceRecommendation(jsonText)
                _advisorState.value = AiAdvisorUiState.Success(parsed)
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI device analysis timed out", e)
                _advisorState.value = AiAdvisorUiState.Error(
                    "AI রিকোয়েস্ট টাইম-আউট হয়েছে। ইন্টারনেট চেক করে আবার চেষ্টা করুন।"
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI device analysis failed", e)
                _advisorState.value = AiAdvisorUiState.Error(
                    message = friendlyErrorMessage(e),
                    isAppCheckError = isAppCheckFailure(e)
                )
            }
        }
    }

    fun askAiCoach(
        question: String,
        profile: DeviceProfile,
        tier: DeviceTier,
        telemetry: LiveTelemetry,
        languageMode: LanguageMode
    ) {
        val cleanQuestion = question.trim()
        if (cleanQuestion.isEmpty()) return
        viewModelScope.launch {
            _coachState.value = AiCoachChatState.Loading
            val langInstruction = when (languageMode) {
                LanguageMode.ENGLISH -> "Reply in clear, concise English."
                LanguageMode.BANGLA -> "Reply in clear, friendly, simple Bengali."
                LanguageMode.MIXED -> "Reply in clear, friendly Bengali with technical terms (DPI, General, Red Dot, Hz, FPS) in English."
            }
            val prompt = """
                You are ULTRA FPS AI Gaming Coach for Free Fire & Android performance (safe non-root advice only, no cheats/scripts/game-file edits).
                User phone: ${profile.manufacturer} ${profile.model} (${tier.name}, ${profile.totalRamMb / 1024}GB RAM, ${profile.maxSupportedRefreshRateHz.toInt()}Hz, Android ${profile.androidVersion}, temp ${telemetry.batteryTempCelsius}°C, ping ${telemetry.networkPingMs?.let { "${it}ms" } ?: "unknown"}).
                $langInstruction
                Keep answer short (3-5 bullet lines max, practical numbers & actions).

                Question: $cleanQuestion
            """.trimIndent()

            try {
                val fullText = runWithFallback(primaryChatModel, fallbackChatModel) { model ->
                    val sb = StringBuilder()
                    model.generateContentStream(prompt).collect { chunk ->
                        val delta = chunk.text
                        if (!delta.isNullOrEmpty()) {
                            sb.append(delta)
                            _coachState.value = AiCoachChatState.Streaming(sb.toString())
                        }
                    }
                    sb.toString()
                }
                if (fullText.isNotBlank()) {
                    _coachState.value = AiCoachChatState.Success(fullText.trim())
                } else {
                    _coachState.value = AiCoachChatState.Error("AI returned an empty answer. Please try again.")
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI coach timed out", e)
                _coachState.value = AiCoachChatState.Error("AI coach timed out. Please try again.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI coach failed", e)
                _coachState.value = AiCoachChatState.Error(friendlyErrorMessage(e))
            }
        }
    }

    /**
     * Developer Co-Pilot: analyzes a specific customer's phone from Firestore and drafts a complete
     * Bengali coaching message + exact settings for the developer to review and send in 1 tap.
     */
    fun suggestForCustomer(user: AppUserRecord) {
        viewModelScope.launch {
            _developerSuggestState.value = DeveloperAiSuggestState.Loading
            val prompt = """
                You are the personal AI technical co-pilot for Mohammad Tanvir Ahmed, developer of the ULTRA FPS Android app.
                He wants to send a personalized, accurate Free Fire + DPI tuning recommendation to one of his users based on their REAL phone specs.

                Target Customer Device:
                - Model: ${user.manufacturer} ${user.deviceModel}
                - Device Tier: ${user.deviceTier}
                - RAM: ${user.ramMb} MB (~${user.ramMb / 1024} GB)
                - Max Display Refresh Rate: ${user.maxHz} Hz
                - Android Version: ${user.androidVersion.ifBlank { "Android" }}
                - Last Game Played: ${user.lastGameName.ifBlank { "Free Fire" }}
                - Total Boosts Used: ${user.boostCount}

                Generate JSON where:
                1. "developerBriefBn" speaks directly to the developer in Bengali (1-2 short sentences), e.g., "ডেভেলপার হিসেবে আপনি উনাকে এই সেটিংটি সাজেস্ট করুন কারণ..."
                2. Numeric presets fit THIS exact phone (Low/Mid/High/Flagship):
                   - Safe Shizuku DPI boost (0..20%), never overshoot!
                   - Fire Button size (35..65%)
                   - Free Fire 0..200 sliders (general, redDot, scope2x, scope4x, sniperScope)
                3. "messageForUserBn" is a warm, clear, COMPLETE ready-to-send Bengali message (max 950 characters so it displays cleanly on mobile) addressed directly to the user from the Developer, containing:
                   - Greeting mentioning their phone model
                   - Recommended ULTRA FPS app setting (Mode, Feel, DPI Boost %)
                   - Exact Free Fire in-game settings (General, Red Dot, 2x, 4x, AWM, Fire Button %, Graphics + FPS)
                   - Short step-by-step usage guide (গেমে ঢুকে কিভাবে সেটিং বসাবেন ও ড্র্যাগ করবেন যাতে হেডশট ভালো লাগে ও স্মুথ খেলা যায়)
                   - Friendly closing line from Developer.
                No cheats, no scripts, no root hacks — only genuine Free Fire sensitivity & safe reversible Android display tuning.
            """.trimIndent()

            try {
                val jsonText = runWithFallback(primaryDevSuggestModel, fallbackDevSuggestModel) { model ->
                    val sb = StringBuilder()
                    model.generateContentStream(prompt).collect { chunk ->
                        val delta = chunk.text
                        if (!delta.isNullOrEmpty()) {
                            sb.append(delta)
                        }
                    }
                    sb.toString()
                }
                if (jsonText.isBlank()) {
                    _developerSuggestState.value = DeveloperAiSuggestState.Error("AI returned an empty response.")
                    return@launch
                }
                val parsed = parseDeveloperSuggestion(jsonText)
                _developerSuggestState.value = DeveloperAiSuggestState.Success(parsed)
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Developer AI suggestion timed out", e)
                _developerSuggestState.value = DeveloperAiSuggestState.Error("AI timed out. Please retry.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Developer AI suggestion failed", e)
                _developerSuggestState.value = DeveloperAiSuggestState.Error(friendlyErrorMessage(e))
            }
        }
    }

    fun resetDeveloperSuggestion() {
        _developerSuggestState.value = DeveloperAiSuggestState.Idle
    }

    /**
     * Explicit honest local-hardware fallback (NEVER disguised as cloud AI).
     * Uses real device RAM, Hz, smallestWidthDp, thermal & ping telemetry via WeaponSensiEngine.
     */
    fun useLocalHardwareCalibrator(
        profile: DeviceProfile,
        tier: DeviceTier,
        telemetry: LiveTelemetry,
        currentSmallestWidthDp: Int,
        languageMode: LanguageMode
    ) {
        val plan = com.example.engine.WeaponSensiEngine.calculate(
            profile = profile,
            weaponClass = WeaponClass.ALL_ROUND,
            feel = HeadshotFeel.PRO,
            smallestWidthDp = currentSmallestWidthDp
        )
        val graphics = when {
            telemetry.batteryTempCelsius >= 40f || tier == DeviceTier.LOW -> "Smooth + High FPS"
            tier == DeviceTier.MID -> "Smooth / Standard + High FPS"
            else -> "Standard / Ultra + Max FPS"
        }
        val tips = buildList {
            if (telemetry.batteryTempCelsius >= 40f) {
                add(
                    if (languageMode == LanguageMode.ENGLISH)
                        "Phone is warm (${telemetry.batteryTempCelsius}°C): unplug charger & use Smooth graphics."
                    else
                        "ফোন গরম (${telemetry.batteryTempCelsius}°C): চার্জ খুলে খেলুন ও Smooth গ্রাফিক্স দিন।"
                )
            } else {
                add(
                    if (languageMode == LanguageMode.ENGLISH)
                        "Match Fire Button at ${plan.fireButtonSizePct}% and drag cleanly in a short J/I curve."
                    else
                        "ফায়ার বাটন ${plan.fireButtonSizePct}% রেখে ছোট J বা সোজা I-ড্র্যাগ করুন।"
                )
            }
            if ((telemetry.networkPingMs ?: 0) >= 85) {
                add(
                    if (languageMode == LanguageMode.ENGLISH)
                        "Ping is ${telemetry.networkPingMs}ms: pause background downloads before ranked matches."
                    else
                        "পিং ${telemetry.networkPingMs}ms: র‍্যাঙ্ক খেলার আগে ব্যাকগ্রাউন্ড ডাউনলোড বন্ধ রাখুন।"
                )
            } else {
                add(
                    if (languageMode == LanguageMode.ENGLISH)
                        "Use Steady if shots fly over head, or Fast Snap if aim sticks to chest."
                    else
                        "গুলি মাথার উপর গেলে Steady, আর বুকে আটকালে Fast Snap সিলেক্ট করুন।"
                )
            }
            add(
                if (languageMode == LanguageMode.ENGLISH)
                    "Keep Shizuku DPI at +${plan.recommendedBoostPct}% instead of extreme 2000+ DPI to stop shake."
                else
                    "অতিরিক্ত 2000+ DPI না দিয়ে আপনার ফোনের জন্য নিরাপদ +${plan.recommendedBoostPct}% DPI রাখুন।"
            )
        }
        val gb = (profile.totalRamMb / 1024L).coerceAtLeast(1L)
        val hz = profile.maxSupportedRefreshRateHz.toInt().coerceAtLeast(60)
        _advisorState.value = AiAdvisorUiState.Success(
            AiDeviceRecommendation(
                deviceTierReason = "${profile.manufacturer} ${profile.model} • ${tier.labelBn} (${gb}GB RAM, ${hz}Hz, sw${currentSmallestWidthDp}dp)",
                recommendedDpiBoostPct = plan.recommendedBoostPct,
                recommendedWeapon = WeaponClass.ALL_ROUND,
                recommendedFeel = HeadshotFeel.PRO,
                recommendedFireBtnPct = plan.fireButtonSizePct,
                general = plan.general,
                redDot = plan.redDot,
                scope2x = plan.scope2x,
                scope4x = plan.scope4x,
                sniperScope = plan.sniperScope,
                graphicsPreset = graphics,
                summaryEn = "Local Hardware Calibrator computed balanced BR All-Round sliders & +${plan.recommendedBoostPct}% DPI for your ${gb}GB / ${hz}Hz screen.",
                summaryBn = "লোকাল হার্ডওয়্যার টিউনার আপনার ${gb}GB RAM ও ${hz}Hz স্ক্রিন (sw${currentSmallestWidthDp}dp) অনুযায়ী সেরা BR অল-রাউন্ড সেটিং ও +${plan.recommendedBoostPct}% DPI হিসাব করেছে।",
                tips = tips,
                isLocalFallback = true
            )
        )
    }

    fun useLocalDeveloperDraft(user: AppUserRecord) {
        val hz = user.maxHz.coerceAtLeast(60).toFloat()
        val ramMb = user.ramMb.coerceAtLeast(2048L)
        val plan = com.example.engine.WeaponSensiEngine.calculate(
            totalRamMb = ramMb,
            maxRefreshHz = hz,
            weaponClass = WeaponClass.ALL_ROUND,
            feel = HeadshotFeel.PRO,
            smallestWidthDp = 411
        )
        val graphics = when {
            ramMb <= 4096L -> "Smooth + High FPS"
            ramMb <= 6500L -> "Smooth / Standard + High FPS"
            else -> "Ultra + Max FPS"
        }
        val gb = (ramMb / 1024L).coerceAtLeast(1L)
        val msg = """
হ্যালো! আপনার ${user.manufacturer} ${user.deviceModel} (${gb}GB RAM, ${hz.toInt()}Hz) ফোনের জন্য ডেভেলপারের পক্ষ থেকে সেরা ফ্রি ফায়ার সেটিং:

১) ULTRA FPS অ্যাপে:
• Mode: BR ALL-ROUND (সব গান) | Feel: Pro Lock (প্রো লক)
• Shizuku DPI Boost: +${plan.recommendedBoostPct}% (সেফ রেঞ্জ)

২) ফ্রি ফায়ার গেমে (Settings → Sensitivity):
• General: ${plan.general} | Red Dot: ${plan.redDot}
• 2x Scope: ${plan.scope2x} | 4x Scope: ${plan.scope4x} | AWM: ${plan.sniperScope}
• Fire Button Size: ${plan.fireButtonSizePct}% | Graphics: $graphics

ব্যবহারবিধি: ফায়ার বাটন ${plan.fireButtonSizePct}% রেখে বুক বরাবর এম করে হালকা উপরে J-ড্র্যাগ করুন। মাথার উপর দিয়ে গুলি গেলে অ্যাপে Steady দিন, আর বুকে আটকালে Fast Snap দিন। ভালো খেলুন! — Tanvir (Developer)
        """.trim().take(1480)

        _developerSuggestState.value = DeveloperAiSuggestState.Success(
            DeveloperAiSuggestion(
                developerBriefBn = "লোকাল হার্ডওয়্যার টিউনার (${user.deviceModel} • ${gb}GB/${hz.toInt()}Hz) থেকে পূর্ণাঙ্গ বাংলা মেসেজ তৈরি করা হয়েছে—রিভিউ করে ১-ট্যাপে পাঠান।",
                weaponClass = WeaponClass.ALL_ROUND,
                headshotFeel = HeadshotFeel.PRO,
                dpiBoostPct = plan.recommendedBoostPct,
                fireButtonPct = plan.fireButtonSizePct,
                general = plan.general,
                redDot = plan.redDot,
                scope2x = plan.scope2x,
                scope4x = plan.scope4x,
                sniperScope = plan.sniperScope,
                graphicsPreset = graphics,
                messageForUser = msg,
                isLocalFallback = true
            )
        )
    }

    private fun parseDeviceRecommendation(rawJson: String): AiDeviceRecommendation {
        val obj = JSONObject(rawJson)
        val weapon = runCatching { WeaponClass.valueOf(obj.optString("recommendedWeapon")) }
            .getOrDefault(WeaponClass.ALL_ROUND)
        val feel = runCatching { HeadshotFeel.valueOf(obj.optString("recommendedFeel")) }
            .getOrDefault(HeadshotFeel.PRO)
        val tipsArr = obj.optJSONArray("tips")
        val tips = buildList {
            if (tipsArr != null) {
                for (i in 0 until tipsArr.length()) {
                    val t = tipsArr.optString(i).trim()
                    if (t.isNotEmpty()) add(t)
                }
            }
        }.take(3)
        return AiDeviceRecommendation(
            deviceTierReason = obj.optString("deviceTierReason").trim(),
            recommendedDpiBoostPct = obj.optInt("recommendedDpiBoostPct", 6).coerceIn(0, 20),
            recommendedWeapon = weapon,
            recommendedFeel = feel,
            recommendedFireBtnPct = obj.optInt("recommendedFireBtnPct", 44).coerceIn(35, 65),
            general = obj.optInt("general", 182).coerceIn(60, 200),
            redDot = obj.optInt("redDot", 168).coerceIn(60, 200),
            scope2x = obj.optInt("scope2x", 150).coerceIn(60, 200),
            scope4x = obj.optInt("scope4x", 136).coerceIn(60, 200),
            sniperScope = obj.optInt("sniperScope", 108).coerceIn(60, 200),
            graphicsPreset = obj.optString("graphicsPreset", "Smooth + High FPS").trim(),
            summaryEn = obj.optString("summaryEn").trim(),
            summaryBn = obj.optString("summaryBn").trim(),
            tips = tips
        )
    }

    private fun parseDeveloperSuggestion(rawJson: String): DeveloperAiSuggestion {
        val obj = JSONObject(rawJson)
        val weapon = runCatching { WeaponClass.valueOf(obj.optString("recommendedWeapon")) }
            .getOrDefault(WeaponClass.ALL_ROUND)
        val feel = runCatching { HeadshotFeel.valueOf(obj.optString("recommendedFeel")) }
            .getOrDefault(HeadshotFeel.PRO)
        return DeveloperAiSuggestion(
            developerBriefBn = obj.optString("developerBriefBn").trim(),
            weaponClass = weapon,
            headshotFeel = feel,
            dpiBoostPct = obj.optInt("recommendedDpiBoostPct", 6).coerceIn(0, 20),
            fireButtonPct = obj.optInt("recommendedFireBtnPct", 44).coerceIn(35, 65),
            general = obj.optInt("general", 182).coerceIn(60, 200),
            redDot = obj.optInt("redDot", 168).coerceIn(60, 200),
            scope2x = obj.optInt("scope2x", 150).coerceIn(60, 200),
            scope4x = obj.optInt("scope4x", 136).coerceIn(60, 200),
            sniperScope = obj.optInt("sniperScope", 108).coerceIn(60, 200),
            graphicsPreset = obj.optString("graphicsPreset", "Smooth + High FPS").trim(),
            messageForUser = obj.optString("messageForUserBn").trim().take(1480)
        )
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model ($PRIMARY_MODEL) timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back to $FALLBACK_MODEL", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model ($PRIMARY_MODEL) hit transient error; falling back to $FALLBACK_MODEL", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    private fun isAppCheckFailure(e: Exception): Boolean {
        val m = (e.message.orEmpty() + " " + e.cause?.message.orEmpty()).lowercase()
        return "app check" in m || "token is invalid" in m || "attestation" in m ||
            ("403" in m && "firebase" in m)
    }

    private fun friendlyErrorMessage(e: Exception): String {
        if (isAppCheckFailure(e)) {
            return "Firebase App Check ভেরিফিকেশন সম্পন্ন হয়নি (Token Invalid)। ফোনে ইন্টারনেট, তারিখ/সময় (Auto Date/Time) ও Google Play Services ঠিক আছে কিনা দেখুন — অথবা নিচের 'লোকাল ডিভাইস টিউনার' বাটনে ট্যাপ করে তাৎক্ষণিক ফোনের সঠিক সেটিংস নিয়ে নিন।"
        }
        val raw = e.localizedMessage ?: e.message.orEmpty()
        return if (raw.isNotBlank()) raw else "AI সার্ভারে কানেক্ট করা যাচ্ছে না। ইন্টারনেট চেক করে আবার চেষ্টা করুন।"
    }
}
