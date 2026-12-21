package com.picpocket.app.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DirectorEngineTest {

    private val food = VerticalCatalog.foodBlueprint

    private fun steadyTelemetry(
        pitchDeg: Float = 45f,
        rollDeg: Float = 0f,
        shakeMagnitude: Float = 0f,
        meanLuma: Float = 128f,
        highlightClipPct: Float = 2f,
        shadowClipPct: Float = 0f,
        sharpnessScore: Float = 50f,
        currentZoom: Float = 2f
    ) = LiveTelemetry(
        pitchDeg = pitchDeg,
        rollDeg = rollDeg,
        shakeMagnitude = shakeMagnitude,
        meanLuma = meanLuma,
        highlightClipPct = highlightClipPct,
        shadowClipPct = shadowClipPct,
        sharpnessScore = sharpnessScore,
        currentZoom = currentZoom
    )

    private fun coaching(
        ready: Boolean,
        headlineCue: String = "Step into side light",
        clutterWarnings: List<String> = emptyList()
    ) = AiCoachingResult(
        archetype = "Flatlay Spread",
        targetPitchDeg = 45f,
        headlineCue = headlineCue,
        suggestedZoom = 2f,
        suggestedEvOffset = -0.3f,
        lightingStatus = "Soft side light",
        clutterWarnings = clutterWarnings,
        isReadyToShoot = ready,
        confidence = 0.9f
    )

    @Test
    fun `green lock when angle stability exposure sharpness and AI all pass`() {
        val readiness = DirectorEngine.evaluateReadiness(food, steadyTelemetry(), null, null)

        assertTrue(readiness.angleOk)
        assertTrue(readiness.stabilityOk)
        assertTrue(readiness.exposureOk)
        assertTrue(readiness.sharpnessOk)
        assertTrue(readiness.aiApproved)
        assertTrue(readiness.isGreenLock)
        assertTrue(readiness.primaryCue.contains("Green Lock"))
    }

    @Test
    fun `archetype overrides the blueprint angle target`() {
        val flatlay = food.subArchetypes.first { it.id == "flatlay" }
        val readiness = DirectorEngine.evaluateReadiness(
            food,
            steadyTelemetry(pitchDeg = 88f),
            flatlay,
            null
        )

        assertEquals("90° Overhead", readiness.targetAngle.name)
        assertEquals(88f, readiness.targetAngle.targetPitchDeg)
        assertTrue(readiness.angleOk)
    }

    @Test
    fun `dark scene cues the user to move toward light`() {
        val readiness = DirectorEngine.evaluateReadiness(food, steadyTelemetry(meanLuma = 10f), null, null)

        assertFalse(readiness.exposureOk)
        assertFalse(readiness.isGreenLock)
        assertTrue(readiness.primaryCue.contains("too dark"))
    }

    @Test
    fun `highlight clipping cues glare warning`() {
        val readiness = DirectorEngine.evaluateReadiness(
            food,
            steadyTelemetry(highlightClipPct = 20f),
            null,
            null
        )

        assertFalse(readiness.exposureOk)
        assertTrue(readiness.primaryCue.contains("glare"))
    }

    @Test
    fun `overexposed scene is detected even without clipped highlights`() {
        val readiness = DirectorEngine.evaluateReadiness(
            food,
            steadyTelemetry(meanLuma = 250f, highlightClipPct = 0f),
            null,
            null
        )

        assertFalse(readiness.exposureOk)
        assertTrue(readiness.primaryCue.contains("overexposed"))
    }

    @Test
    fun `roll outside tolerance cues horizon rotation direction`() {
        val readiness = DirectorEngine.evaluateReadiness(food, steadyTelemetry(rollDeg = 20f), null, null)

        assertFalse(readiness.angleOk)
        assertTrue(readiness.primaryCue.contains("rotate slightly left"))
    }

    @Test
    fun `pitch outside tolerance cues tilt direction with degrees`() {
        val readiness = DirectorEngine.evaluateReadiness(food, steadyTelemetry(pitchDeg = 60f), null, null)

        assertFalse(readiness.angleOk)
        assertTrue(readiness.primaryCue.contains("Tilt top edge up 15"))
    }

    @Test
    fun `pitch exactly at tolerance still counts as angle ok`() {
        val readiness = DirectorEngine.evaluateReadiness(food, steadyTelemetry(pitchDeg = 53f), null, null)

        assertTrue(readiness.angleOk)
    }

    @Test
    fun `micro shake cues the user to hold steady`() {
        val readiness = DirectorEngine.evaluateReadiness(food, steadyTelemetry(shakeMagnitude = 5f), null, null)

        assertFalse(readiness.stabilityOk)
        assertTrue(readiness.primaryCue.contains("micro-shake"))
    }

    @Test
    fun `low sharpness cues focus lock`() {
        val readiness = DirectorEngine.evaluateReadiness(food, steadyTelemetry(sharpnessScore = 10f), null, null)

        assertFalse(readiness.sharpnessOk)
        assertTrue(readiness.primaryCue.contains("crisp focus"))
    }

    @Test
    fun `AI not ready blocks green lock and surfaces its cue`() {
        val readiness = DirectorEngine.evaluateReadiness(
            food,
            steadyTelemetry(),
            null,
            coaching(ready = false)
        )

        assertFalse(readiness.aiApproved)
        assertFalse(readiness.isGreenLock)
        assertEquals("Step into side light", readiness.primaryCue)
    }

    @Test
    fun `AI clutter warnings surface as secondary warning`() {
        val readiness = DirectorEngine.evaluateReadiness(
            food,
            steadyTelemetry(),
            null,
            coaching(ready = true, clutterWarnings = listOf("Phone shadow on dish"))
        )

        assertTrue(readiness.isGreenLock)
        assertEquals("Phone shadow on dish", readiness.secondaryWarning)
    }

    @Test
    fun `AI approval allows green lock`() {
        val readiness = DirectorEngine.evaluateReadiness(
            food,
            steadyTelemetry(),
            null,
            coaching(ready = true)
        )

        assertTrue(readiness.aiApproved)
        assertTrue(readiness.isGreenLock)
    }

    @Test
    fun `low zoom below vertical recommendation suggests stepping back`() {
        val readiness = DirectorEngine.evaluateReadiness(food, steadyTelemetry(currentZoom = 1f), null, null)

        assertTrue(readiness.secondaryWarning.orEmpty().contains("Step back"))
    }

    @Test
    fun `deep shadows surface when zoom is already sufficient`() {
        val readiness = DirectorEngine.evaluateReadiness(
            food,
            steadyTelemetry(shadowClipPct = 40f),
            null,
            null
        )

        assertTrue(readiness.secondaryWarning.orEmpty().contains("Deep shadows"))
    }

    @Test
    fun `formatZoom renders whole and fractional ratios`() {
        assertEquals("2×", DirectorEngine.formatZoom(2f))
        assertEquals("1.5×", DirectorEngine.formatZoom(1.5f))
        assertEquals("2.2×", DirectorEngine.formatZoom(2.25f))
    }
}
