package com.picpocket.app.data.ai

import android.graphics.Bitmap
import android.util.Log
import com.picpocket.app.data.media.ImagePipeline
import com.picpocket.app.domain.AiAuditResult
import com.picpocket.app.domain.AiCoachingResult
import com.picpocket.app.domain.CriterionScore
import com.picpocket.app.domain.ListingKitResult
import com.picpocket.app.domain.LiveTelemetry
import com.picpocket.app.domain.VerticalBlueprint
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONArray
import org.json.JSONObject

private const val TAG = "PicPocketAiRepo"
private const val PRIMARY_MODEL = "gemini-4-hydrogen"
private const val FALLBACK_MODEL = "gemini-3.5-flash-lite"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_PHRASES = listOf(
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

/**
 * Firebase AI Logic repository powering real-time scene coaching and post-shot
 * pro scorecards using gemini-4-hydrogen (LOW thinking) with automatic split-timeout
 * failover to gemini-3.5-flash-lite (MINIMAL thinking). Zero mock fallbacks.
 */
class PicPocketAiRepository {

    private val coachingSchema = Schema.obj(
        properties = mapOf(
            "archetype" to Schema.string(description = "Detected sub-archetype matching the vertical"),
            "targetPitchDeg" to Schema.double(description = "Recommended phone pitch in degrees (0=eye-level/vertical, 45=three-quarter, 90=overhead flatlay)"),
            "headlineCue" to Schema.string(description = "Single concise actionable physical move under 14 words"),
            "suggestedZoom" to Schema.double(description = "Recommended zoom ratio clamped to hardware bounds"),
            "suggestedEvOffset" to Schema.double(description = "Recommended exposure compensation EV offset between -1.5 and 1.0"),
            "lightingStatus" to Schema.string(description = "Short lighting direction verdict (e.g., Soft side light, Harsh glare, Too dim)"),
            "clutterWarnings" to Schema.array(
                items = Schema.string(),
                description = "Up to 3 specific distractions, shadows, reflections, or staging issues seen in frame"
            ),
            "isReadyToShoot" to Schema.boolean(description = "True only if framing, light, and cleanliness meet pro bar"),
            "confidence" to Schema.double(description = "Confidence from 0.0 to 1.0")
        )
    )

    private val criterionSchema = Schema.obj(
        properties = mapOf(
            "name" to Schema.string(description = "Criterion name matching the vertical rubric"),
            "score" to Schema.integer(description = "Score from 0 to 100"),
            "note" to Schema.string(description = "One concise sentence justifying the score")
        )
    )

    private val auditSchema = Schema.obj(
        properties = mapOf(
            "detectedArchetype" to Schema.string(description = "Sub-archetype identified in the photo"),
            "overallScore" to Schema.integer(description = "Weighted pro-quality score from 0 to 100"),
            "verdict" to Schema.string(description = "Constructive 2-4 word verdict (e.g., Studio Ready, Solid Commercial Shot, Quick Retake Needed, Needs Clean Setup)"),
            "criteria" to Schema.array(
                items = criterionSchema,
                description = "Exactly 5 criterion scores following the vertical rubric"
            ),
            "retakeTip" to Schema.string(description = "One concrete, high-impact physical change to jump the score next shot"),
            "strengths" to Schema.array(
                items = Schema.string(),
                description = "2 to 3 concrete things working well in this capture"
            )
        )
    )

    private val primaryCoachingModel by lazy {
        createStructuredModel(PRIMARY_MODEL, ThinkingLevel.LOW, coachingSchema, maxTokens = 4096)
    }

    private val fallbackCoachingModel by lazy {
        createStructuredModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL, coachingSchema, maxTokens = 4096)
    }

    private val listingKitSchema = Schema.obj(
        properties = mapOf(
            "headline" to Schema.string(description = "Punchy, conversion-ready listing or post headline under 10 words"),
            "description" to Schema.string(description = "Crisp 2-sentence commercial description grounded only in what is visibly shown"),
            "highlights" to Schema.array(
                items = Schema.string(),
                description = "Exactly 3 short selling-point bullet phrases visible in the photo"
            ),
            "socialCaption" to Schema.string(description = "Fresh, engaging social media caption matching the vertical tone"),
            "hashtags" to Schema.array(
                items = Schema.string(),
                description = "6 to 8 relevant hashtags starting with #"
            )
        )
    )

    private val primaryAuditModel by lazy {
        createStructuredModel(PRIMARY_MODEL, ThinkingLevel.LOW, auditSchema, maxTokens = 4096)
    }

    private val fallbackAuditModel by lazy {
        createStructuredModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL, auditSchema, maxTokens = 4096)
    }

    private val primaryListingModel by lazy {
        createStructuredModel(PRIMARY_MODEL, ThinkingLevel.LOW, listingKitSchema, maxTokens = 4096)
    }

    private val fallbackListingModel by lazy {
        createStructuredModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL, listingKitSchema, maxTokens = 4096)
    }

    private fun createStructuredModel(
        modelName: String,
        level: ThinkingLevel,
        schema: Schema,
        maxTokens: Int
    ): GenerativeModel = Firebase.ai.generativeModel(
        modelName = modelName,
        generationConfig = generationConfig {
            responseMimeType = "application/json"
            responseSchema = schema
            maxOutputTokens = maxTokens
            thinkingConfig = thinkingConfig {
                thinkingLevel = level
            }
        }
    )

    private fun isTransientFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val msg = e.message.orEmpty().lowercase()
            if ("app check" in msg || NON_TRANSIENT_HTTP_REGEX.containsMatchIn(msg)) return false
            return TRANSIENT_HTTP_REGEX.containsMatchIn(msg) ||
                TRANSIENT_PHRASES.any { it in msg }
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
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientFailure(e)) throw e
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    /**
     * Fails fast with an actionable message when google-services.json is missing,
     * instead of surfacing a cryptic Firebase runtime error deep in the UI.
     */
    private fun ensureFirebaseConfigured() {
        try {
            FirebaseApp.getInstance()
        } catch (e: IllegalStateException) {
            throw IllegalStateException(
                "Firebase is not configured. Add google-services.json to the app module and sync the project.",
                e
            )
        }
    }

    suspend fun analyzeLiveScene(
        blueprint: VerticalBlueprint,
        bitmap: Bitmap,
        telemetry: LiveTelemetry
    ): AiCoachingResult {
        ensureFirebaseConfigured()
        val scaled = ImagePipeline.prepareForAiVision(bitmap, maxDimension = 1024)
        val archetypeNames = blueprint.subArchetypes.joinToString(", ") { it.label }
        val clutterList = blueprint.clutterChecks.joinToString("; ")

        val promptContent = content {
            text(
                """
                ${blueprint.aiSystemRole}
                
                Allowed archetypes: $archetypeNames
                Clutter/error checks: $clutterList
                Live phone telemetry:
                - Pitch: ${telemetry.pitchDeg.toInt()} deg (0=upright eye-level/vertical walls, 90=flatlay overhead)
                - Roll: ${telemetry.rollDeg.toInt()} deg
                - Current zoom: ${telemetry.currentZoom}x (hardware range ${telemetry.minHardwareZoom}x to ${telemetry.maxHardwareZoom}x)
                - Current EV: ${"%.2f".format(telemetry.currentEvValue)}
                - Brightness (0-255): ${telemetry.meanLuma.toInt()}
                - Highlight clipping: ${"%.1f".format(telemetry.highlightClipPct)}%
                
                Inspect the live viewfinder frame carefully and return structured coaching JSON.
                Keep suggestedZoom clamped inside [${telemetry.minHardwareZoom}, ${telemetry.maxHardwareZoom}].
                Keep headlineCue sharp, human, and under 14 words.
                """.trimIndent()
            )
            image(scaled)
        }

        val rawJson = runWithFallback(primaryCoachingModel, fallbackCoachingModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(promptContent).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }

        if (rawJson.isBlank()) {
            throw IllegalStateException("AI returned an empty coaching response.")
        }

        val json = JSONObject(rawJson)
        val warningsArray = json.optJSONArray("clutterWarnings") ?: JSONArray()
        val warnings = (0 until warningsArray.length())
            .map { warningsArray.getString(it) }
            .filter { it.isNotBlank() }

        return AiCoachingResult(
            archetype = json.optString("archetype", blueprint.subArchetypes.firstOrNull()?.label ?: blueprint.shortTitle),
            targetPitchDeg = json.optDouble("targetPitchDeg", blueprint.defaultAngleTarget.targetPitchDeg.toDouble())
                .toFloat().coerceIn(0f, 90f),
            headlineCue = json.optString("headlineCue", "Adjust angle slightly and steady the frame."),
            suggestedZoom = json.optDouble("suggestedZoom", blueprint.defaultZoom.toDouble())
                .toFloat().coerceIn(telemetry.minHardwareZoom, telemetry.maxHardwareZoom),
            suggestedEvOffset = json.optDouble("suggestedEvOffset", blueprint.defaultEvBias.toDouble())
                .toFloat().coerceIn(-1.5f, 1.0f),
            lightingStatus = json.optString("lightingStatus", "Balanced"),
            clutterWarnings = warnings,
            isReadyToShoot = json.optBoolean("isReadyToShoot", false),
            confidence = json.optDouble("confidence", 0.8).toFloat().coerceIn(0f, 1f)
        )
    }

    suspend fun auditCapturedShot(
        blueprint: VerticalBlueprint,
        bitmap: Bitmap,
        zoomUsed: Float,
        evUsed: Float,
        pitchDeg: Float,
        rollDeg: Float,
        isImported: Boolean
    ): AiAuditResult {
        ensureFirebaseConfigured()
        val scaled = ImagePipeline.prepareForAiVision(bitmap, maxDimension = 1024)
        val criteriaNames = blueprint.auditCriteria.joinToString(", ")
        val archetypeNames = blueprint.subArchetypes.joinToString(", ") { it.label }

        val captureContext = if (isImported) {
            "Imported existing photo (sensor telemetry unavailable)."
        } else {
            "Captured with PicPocket: zoom=${"%.1f".format(zoomUsed)}x, EV=${"%.2f".format(evUsed)}, pitch=${pitchDeg.toInt()} deg, roll=${rollDeg.toInt()} deg."
        }

        val promptContent = content {
            text(
                """
                ${blueprint.aiSystemRole}
                
                Score this finished photograph strictly as a veteran commercial photographer—do not hand out inflated scores.
                $captureContext
                Allowed archetypes: $archetypeNames
                Score these exact 5 criteria (0-100 each): $criteriaNames
                Return structured JSON with detectedArchetype, overallScore, verdict, criteria (5 items), retakeTip (1 crisp physical move), and strengths (2-3 items).
                """.trimIndent()
            )
            image(scaled)
        }

        val rawJson = runWithFallback(primaryAuditModel, fallbackAuditModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(promptContent).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }

        if (rawJson.isBlank()) {
            throw IllegalStateException("AI returned an empty audit response.")
        }

        val json = JSONObject(rawJson)
        val criteriaArray = json.optJSONArray("criteria") ?: JSONArray()
        val criteria = (0 until criteriaArray.length()).map { i ->
            val obj = criteriaArray.getJSONObject(i)
            CriterionScore(
                name = obj.optString("name", blueprint.auditCriteria.getOrElse(i) { "Quality" }),
                score = obj.optInt("score", 70).coerceIn(0, 100),
                note = obj.optString("note", "")
            )
        }

        val strengthsArray = json.optJSONArray("strengths") ?: JSONArray()
        val strengths = (0 until strengthsArray.length())
            .map { strengthsArray.getString(it) }
            .filter { it.isNotBlank() }

        return AiAuditResult(
            detectedArchetype = json.optString("detectedArchetype", blueprint.subArchetypes.firstOrNull()?.label ?: blueprint.shortTitle),
            overallScore = json.optInt("overallScore", criteria.map { it.score }.average().toInt()).coerceIn(0, 100),
            verdict = json.optString("verdict", "Reviewed"),
            criteria = criteria,
            retakeTip = json.optString("retakeTip", "Try shifting slightly closer to soft side window light."),
            strengths = strengths
        )
    }

    suspend fun generateListingKit(
        blueprint: VerticalBlueprint,
        bitmap: Bitmap,
        detectedArchetype: String
    ): ListingKitResult {
        ensureFirebaseConfigured()
        val scaled = ImagePipeline.prepareForAiVision(bitmap, maxDimension = 1024)
        val promptContent = content {
            text(
                """
                You are a sharp e-commerce & brand copywriter creating a ready-to-publish kit for a ${blueprint.title} photo ($detectedArchetype).
                Target audience: ${blueprint.audience}.
                Inspect the image carefully and describe ONLY what is genuinely visible—never invent prices, brands, specs, or ingredients you cannot confirm.
                Return structured JSON with headline, description (2 crisp sentences), highlights (3 short phrases), socialCaption (trendy, non-cheesy), and hashtags (6-8 tags starting with #).
                """.trimIndent()
            )
            image(scaled)
        }

        val rawJson = runWithFallback(primaryListingModel, fallbackListingModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(promptContent).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }

        if (rawJson.isBlank()) {
            throw IllegalStateException("AI returned an empty listing kit response.")
        }

        val json = JSONObject(rawJson)
        val highlightsArray = json.optJSONArray("highlights") ?: JSONArray()
        val highlights = (0 until highlightsArray.length())
            .map { highlightsArray.getString(it) }
            .filter { it.isNotBlank() }

        val tagsArray = json.optJSONArray("hashtags") ?: JSONArray()
        val hashtags = (0 until tagsArray.length())
            .map { tagsArray.getString(it).trim() }
            .filter { it.isNotBlank() }
            .map { if (it.startsWith("#")) it else "#$it" }

        return ListingKitResult(
            headline = json.optString("headline", blueprint.title),
            description = json.optString("description", ""),
            highlights = highlights,
            socialCaption = json.optString("socialCaption", ""),
            hashtags = hashtags
        )
    }

    fun criteriaToJson(criteria: List<CriterionScore>): String {
        val array = JSONArray()
        criteria.forEach { item ->
            array.put(
                JSONObject().apply {
                    put("name", item.name)
                    put("score", item.score)
                    put("note", item.note)
                }
            )
        }
        return array.toString()
    }

    fun criteriaFromJson(raw: String): List<CriterionScore> {
        return try {
            val array = JSONArray(raw)
            (0 until array.length()).map { i ->
                val obj = array.getJSONObject(i)
                CriterionScore(
                    name = obj.optString("name", ""),
                    score = obj.optInt("score", 0),
                    note = obj.optString("note", "")
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun stringsToJson(items: List<String>): String {
        val array = JSONArray()
        items.forEach { array.put(it) }
        return array.toString()
    }

    fun stringsFromJson(raw: String): List<String> {
        return try {
            val array = JSONArray(raw)
            (0 until array.length()).map { array.getString(it) }
        } catch (_: Exception) {
            emptyList()
        }
    }
}
