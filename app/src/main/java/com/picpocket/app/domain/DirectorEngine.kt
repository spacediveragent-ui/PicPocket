package com.picpocket.app.domain

import kotlin.math.abs

/**
 * Pure Kotlin real-time coaching and Green-Lock readiness evaluator.
 * Decoupled from Android SDKs so the exact state machine ports directly to iOS.
 */
object DirectorEngine {

    private const val STABILITY_THRESHOLD = 2.4f
    private const val SHARPNESS_THRESHOLD = 26f

    fun evaluateReadiness(
        blueprint: VerticalBlueprint,
        telemetry: LiveTelemetry,
        selectedArchetype: SubArchetypeRule?,
        aiCoaching: AiCoachingResult?
    ): ReadinessStatus {
        val targetPitch = aiCoaching?.targetPitchDeg
            ?: selectedArchetype?.targetPitchDeg
            ?: blueprint.defaultAngleTarget.targetPitchDeg

        val targetName = selectedArchetype?.preferredAngle
            ?: aiCoaching?.archetype
            ?: blueprint.defaultAngleTarget.name

        val angleTarget = blueprint.defaultAngleTarget.copy(
            name = targetName,
            targetPitchDeg = targetPitch
        )

        val pitchDelta = telemetry.pitchDeg - angleTarget.targetPitchDeg
        val rollDelta = telemetry.rollDeg

        val angleOk = abs(pitchDelta) <= angleTarget.pitchToleranceDeg &&
            abs(rollDelta) <= angleTarget.rollToleranceDeg

        val stabilityOk = telemetry.shakeMagnitude <= STABILITY_THRESHOLD

        val exposureOk = telemetry.meanLuma in blueprint.minLumaTarget..blueprint.maxLumaTarget &&
            telemetry.highlightClipPct <= blueprint.highlightClipThresholdPct

        val sharpnessOk = telemetry.sharpnessScore >= SHARPNESS_THRESHOLD

        val aiApproved = aiCoaching?.isReadyToShoot ?: true

        val isGreenLock = angleOk && stabilityOk && exposureOk && sharpnessOk && aiApproved

        val primaryCue = when {
            telemetry.meanLuma < blueprint.minLumaTarget ->
                "Move closer to window light — scene is too dark"
            telemetry.highlightClipPct > blueprint.highlightClipThresholdPct ->
                "Bright glare detected — angle away or lower EV"
            telemetry.meanLuma > blueprint.maxLumaTarget ->
                "Scene is overexposed — lowering highlight exposure"
            abs(rollDelta) > angleTarget.rollToleranceDeg ->
                if (rollDelta > 0) "Level horizon — rotate slightly left" else "Level horizon — rotate slightly right"
            abs(pitchDelta) > angleTarget.pitchToleranceDeg ->
                when {
                    angleTarget.targetPitchDeg >= 75f ->
                        "Hold phone flatter overhead (${pitchDelta.toInt()}° off)"
                    pitchDelta > 0 ->
                        "Tilt top edge up ${abs(pitchDelta).toInt()}°"
                    else ->
                        "Tilt top edge down ${abs(pitchDelta).toInt()}°"
                }
            !stabilityOk ->
                "Hold steady — micro-shake detected"
            !sharpnessOk ->
                "Tap subject to lock crisp focus"
            aiCoaching != null && !aiCoaching.isReadyToShoot ->
                aiCoaching.headlineCue
            else ->
                "Green Lock — steady for pro capture"
        }

        val secondaryWarning = aiCoaching?.clutterWarnings?.firstOrNull()
            ?: when {
                telemetry.currentZoom < blueprint.minRecommendedZoom &&
                    telemetry.maxHardwareZoom >= blueprint.minRecommendedZoom ->
                    "Step back one pace to use ${formatZoom(blueprint.minRecommendedZoom)} optical lens"
                telemetry.shadowClipPct > 28f ->
                    "Deep shadows — turn toward side light"
                else -> null
            }

        return ReadinessStatus(
            angleOk = angleOk,
            stabilityOk = stabilityOk,
            exposureOk = exposureOk,
            sharpnessOk = sharpnessOk,
            aiApproved = aiApproved,
            isGreenLock = isGreenLock,
            primaryCue = primaryCue,
            secondaryWarning = secondaryWarning,
            targetAngle = angleTarget,
            pitchDeltaDeg = pitchDelta,
            rollDeltaDeg = rollDelta
        )
    }

    fun formatZoom(zoom: Float): String {
        val rounded = (zoom * 10).toInt() / 10f
        return if (rounded % 1f == 0f) "${rounded.toInt()}×" else "${rounded}×"
    }
}
