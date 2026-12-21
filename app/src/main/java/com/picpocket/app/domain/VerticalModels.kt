package com.picpocket.app.domain

/**
 * Pure Kotlin domain models shared across Android (CameraX + SensorManager)
 * and future iOS (AVFoundation + CoreMotion) clients. Zero Android SDK imports.
 */

enum class VerticalStatus {
    ACTIVE,
    COMING_SOON
}

enum class VerticalCategory(val label: String) {
    ALL("All"),
    BUSINESS("Business"),
    LIFESTYLE("Lifestyle"),
    CREATIVE("Creative"),
    EVENTS("Events")
}

enum class FlashPolicy(val label: String) {
    FORCE_OFF("Flash OFF"),
    AUTO_BALANCED("Auto HDR"),
    TORCH_ALLOWED("Fill Light")
}

enum class OverlayGuideType {
    FOOD_HYBRID,
    PORTRAIT_EYELINE,
    REAL_ESTATE_VERTICALS,
    PRODUCT_STAGE,
    APPAREL_PLUMB
}

enum class CameraLensMode(val label: String, val ratio: Float) {
    ULTRA_WIDE("0.5×", 0.6f),
    WIDE("1×", 1.0f),
    TELE_2X("2×", 2.0f),
    TELE_3X("3×", 3.0f)
}

data class ExportCropPreset(
    val id: String,
    val label: String,
    val ratioLabel: String,
    val aspectWidth: Float,
    val aspectHeight: Float
)

data class AngleTarget(
    val name: String,
    val targetPitchDeg: Float, // 0 = straight horizontal/eye-level, 45 = tilted down, 90 = overhead flatlay
    val pitchToleranceDeg: Float,
    val rollToleranceDeg: Float
)

data class SubArchetypeRule(
    val id: String,
    val label: String,
    val preferredAngle: String,
    val targetPitchDeg: Float,
    val recommendedZoom: Float,
    val evBias: Float,
    val proTip: String
)

data class VerticalColorTune(
    val warmthOffset: Float,     // subtle red/amber warmth (-0.1..0.1)
    val contrastMultiplier: Float, // subtle micro-contrast (1.0..1.18)
    val saturationMultiplier: Float, // restrained natural saturation (0.95..1.15)
    val brightnessOffset: Float  // gentle lift (-10..12)
)

data class VerticalBlueprint(
    val id: String,
    val title: String,
    val shortTitle: String,
    val tagline: String,
    val audience: String,
    val category: VerticalCategory,
    val status: VerticalStatus,
    val opticalProfile: String,
    val defaultZoom: Float,
    val minRecommendedZoom: Float,
    val maxRecommendedZoom: Float,
    val defaultEvBias: Float,
    val flashPolicy: FlashPolicy,
    val overlayGuideType: OverlayGuideType,
    val defaultAngleTarget: AngleTarget,
    val subArchetypes: List<SubArchetypeRule>,
    val clutterChecks: List<String>,
    val auditCriteria: List<String>,
    val exportPresets: List<ExportCropPreset>,
    val colorTune: VerticalColorTune,
    val aiSystemRole: String,
    val highlightClipThresholdPct: Float = 8.0f,
    val minLumaTarget: Float = 75f,
    val maxLumaTarget: Float = 195f
)

data class LiveTelemetry(
    val pitchDeg: Float = 0f,          // 0 = upright vertical phone, 90 = flat parallel facing down
    val rollDeg: Float = 0f,           // 0 = horizon level
    val shakeMagnitude: Float = 0f,    // low = steady hand
    val meanLuma: Float = 128f,        // 0..255
    val highlightClipPct: Float = 0f,  // % pixels >= 245
    val shadowClipPct: Float = 0f,     // % pixels <= 15
    val sharpnessScore: Float = 50f,   // 0..100 estimated contrast gradient
    val currentZoom: Float = 1.0f,
    val minHardwareZoom: Float = 1.0f,
    val maxHardwareZoom: Float = 4.0f,
    val currentEvIndex: Int = 0,
    val minEvIndex: Int = -6,
    val maxEvIndex: Int = 6,
    val evStep: Float = 0.33f,
    val focusLocked: Boolean = false
) {
    val currentEvValue: Float get() = currentEvIndex * evStep
}

data class ReadinessStatus(
    val angleOk: Boolean,
    val stabilityOk: Boolean,
    val exposureOk: Boolean,
    val sharpnessOk: Boolean,
    val aiApproved: Boolean,
    val isGreenLock: Boolean,
    val primaryCue: String,
    val secondaryWarning: String?,
    val targetAngle: AngleTarget,
    val pitchDeltaDeg: Float,
    val rollDeltaDeg: Float
)

data class AiCoachingResult(
    val archetype: String,
    val targetPitchDeg: Float,
    val headlineCue: String,
    val suggestedZoom: Float,
    val suggestedEvOffset: Float,
    val lightingStatus: String,
    val clutterWarnings: List<String>,
    val isReadyToShoot: Boolean,
    val confidence: Float
)

data class CriterionScore(
    val name: String,
    val score: Int,
    val note: String
)

data class AiAuditResult(
    val detectedArchetype: String,
    val overallScore: Int,
    val verdict: String,
    val criteria: List<CriterionScore>,
    val retakeTip: String,
    val strengths: List<String>
)

data class ListingKitResult(
    val headline: String,
    val description: String,
    val highlights: List<String>,
    val socialCaption: String,
    val hashtags: List<String>
)

data class ShotMissionStep(
    val archetypeId: String,
    val title: String,
    val hint: String
)

data class ShotMissionPack(
    val id: String,
    val verticalId: String,
    val title: String,
    val subtitle: String,
    val steps: List<ShotMissionStep>
)

enum class SelfieTimerOption(val label: String, val seconds: Int) {
    OFF("Off", 0),
    T3("3s", 3),
    T5("5s", 5),
    T10("10s", 10);

    companion object {
        fun fromSeconds(seconds: Int): SelfieTimerOption =
            entries.firstOrNull { it.seconds == seconds } ?: OFF

        fun next(seconds: Int): SelfieTimerOption {
            val all = entries
            val idx = all.indexOfFirst { it.seconds == seconds }
            return if (idx == -1) T3 else all[(idx + 1) % all.size]
        }
    }
}

