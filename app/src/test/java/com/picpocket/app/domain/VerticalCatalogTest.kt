package com.picpocket.app.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

class VerticalCatalogTest {

    @Test
    fun `six active verticals with distinct ids`() {
        assertEquals(6, VerticalCatalog.activeVerticals.size)
        assertEquals(6, VerticalCatalog.activeVerticals.map { it.id }.distinct().size)
    }

    @Test
    fun `everyday agent is available at launch`() {
        val everyday = VerticalCatalog.activeVerticals.first { it.id == VerticalCatalog.ID_EVERYDAY }
        assertEquals(VerticalStatus.ACTIVE, everyday.status)
        assertTrue(VerticalCatalog.missionFor(VerticalCatalog.ID_EVERYDAY) != null)
    }

    @Test
    fun `every active blueprint is complete and internally consistent`() {
        VerticalCatalog.activeVerticals.forEach { blueprint ->
            assertTrue("${blueprint.id} missing AI system role", blueprint.aiSystemRole.isNotBlank())
            assertEquals("${blueprint.id} must define exactly 5 audit criteria", 5, blueprint.auditCriteria.size)
            assertTrue("${blueprint.id} needs sub-archetypes", blueprint.subArchetypes.size >= 3)
            assertTrue("${blueprint.id} needs clutter checks", blueprint.clutterChecks.isNotEmpty())
            assertTrue("${blueprint.id} needs export presets", blueprint.exportPresets.isNotEmpty())
            assertTrue(
                "${blueprint.id} default zoom ${blueprint.defaultZoom} outside recommended range",
                blueprint.defaultZoom in blueprint.minRecommendedZoom..blueprint.maxRecommendedZoom
            )
            blueprint.subArchetypes.forEach { archetype ->
                assertTrue("${blueprint.id}/${archetype.id} missing label", archetype.label.isNotBlank())
                assertTrue("${blueprint.id}/${archetype.id} missing pro tip", archetype.proTip.isNotBlank())
                assertTrue(
                    "${blueprint.id}/${archetype.id} pitch out of range",
                    archetype.targetPitchDeg in 0f..90f
                )
                assertTrue(
                    "${blueprint.id}/${archetype.id} EV bias out of range",
                    abs(archetype.evBias) <= 1.5f
                )
            }
        }
    }

    @Test
    fun `mission steps reference existing archetypes of their vertical`() {
        VerticalCatalog.missionPacks.forEach { pack ->
            val vertical = VerticalCatalog.activeVerticals.first { it.id == pack.verticalId }
            assertTrue("${pack.id} has no steps", pack.steps.isNotEmpty())
            pack.steps.forEach { step ->
                assertTrue(
                    "${pack.id} references unknown archetype ${step.archetypeId}",
                    vertical.subArchetypes.any { it.id == step.archetypeId }
                )
            }
        }
    }

    @Test
    fun `coming soon verticals are flagged and not selectable as active`() {
        assertTrue(VerticalCatalog.comingSoonVerticals.isNotEmpty())
        VerticalCatalog.comingSoonVerticals.forEach { blueprint ->
            assertEquals(VerticalStatus.COMING_SOON, blueprint.status)
            assertTrue(VerticalCatalog.activeVerticals.none { it.id == blueprint.id })
        }
    }

    @Test
    fun `findActive falls back to food for unknown ids`() {
        assertEquals(VerticalCatalog.ID_FOOD, VerticalCatalog.findActive("does_not_exist").id)
        assertEquals(VerticalCatalog.ID_APPAREL, VerticalCatalog.findActive(VerticalCatalog.ID_APPAREL).id)
    }
}
