package com.picpocket.app.ui.state

import android.app.Application
import android.graphics.Bitmap
import android.net.Uri
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.picpocket.app.data.ai.PicPocketAiRepository
import com.picpocket.app.data.local.PicPocketDatabase
import com.picpocket.app.data.local.ShotRecordEntity
import com.picpocket.app.data.local.StudioPreferencesRepository
import com.picpocket.app.data.local.StudioPreferencesState
import com.picpocket.app.data.media.ImagePipeline
import com.picpocket.app.domain.AiAuditResult
import com.picpocket.app.domain.AiCoachingResult
import com.picpocket.app.domain.DirectorEngine
import com.picpocket.app.domain.ExportCropPreset
import com.picpocket.app.domain.ListingKitResult
import com.picpocket.app.domain.LiveTelemetry
import com.picpocket.app.domain.ReadinessStatus
import com.picpocket.app.domain.SelfieTimerOption
import com.picpocket.app.domain.ShotMissionPack
import com.picpocket.app.domain.SubArchetypeRule
import com.picpocket.app.domain.VerticalBlueprint
import com.picpocket.app.domain.VerticalCatalog
import com.picpocket.app.domain.VerticalCategory
import com.picpocket.app.hardware.FrameMetrics
import com.picpocket.app.hardware.ImuLevelMonitor
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private const val TAG = "PicPocketViewModel"

sealed interface ListingKitUiState {
    data object Idle : ListingKitUiState
    data object Loading : ListingKitUiState
    data class Ready(val kit: ListingKitResult) : ListingKitUiState
    data class Error(val message: String) : ListingKitUiState
}

sealed interface AuditUiState {
    data object Hidden : AuditUiState
    data class Loading(
        val vertical: VerticalBlueprint,
        val previewBitmap: Bitmap,
        val imagePath: String?,
        val isImported: Boolean
    ) : AuditUiState

    data class Ready(
        val recordId: Long?,
        val vertical: VerticalBlueprint,
        val originalBitmap: Bitmap,
        val polishedBitmap: Bitmap,
        val imagePath: String?,
        val audit: AiAuditResult,
        val selectedPreset: ExportCropPreset,
        val polishEnabled: Boolean,
        val isImported: Boolean,
        val isSaved: Boolean,
        val zoomUsed: Float,
        val evUsed: Float,
        val pitchDeg: Float,
        val rollDeg: Float,
        val scoreDeltaVsBest: Int? = null,
        val isNewSessionBest: Boolean = false
    ) : AuditUiState

    data class Error(
        val vertical: VerticalBlueprint,
        val previewBitmap: Bitmap,
        val message: String,
        val imagePath: String?,
        val isImported: Boolean,
        val zoomUsed: Float,
        val evUsed: Float,
        val pitchDeg: Float,
        val rollDeg: Float
    ) : AuditUiState
}

data class PendingHardwareCommand(
    val id: Long = System.currentTimeMillis(),
    val targetZoom: Float? = null,
    val targetEvOffset: Float? = null
)

data class DirectorUiState(
    val activeVertical: VerticalBlueprint = VerticalCatalog.foodBlueprint,
    val selectedArchetype: SubArchetypeRule? = VerticalCatalog.foodBlueprint.subArchetypes.firstOrNull(),
    val telemetry: LiveTelemetry = LiveTelemetry(),
    val readiness: ReadinessStatus = DirectorEngine.evaluateReadiness(
        VerticalCatalog.foodBlueprint,
        LiveTelemetry(),
        VerticalCatalog.foodBlueprint.subArchetypes.firstOrNull(),
        null
    ),
    val aiCoaching: AiCoachingResult? = null,
    val isScanningScene: Boolean = false,
    val scanError: String? = null,
    val pendingHardwareCommand: PendingHardwareCommand? = null,
    val autoCaptureCountdown: Int? = null,
    val timerCountdown: Int? = null,
    val isCapturingBurst: Boolean = false,
    val statusBanner: String? = null,
    val activeMission: ShotMissionPack? = null,
    val missionStepIndex: Int = 0,
    val missionCompleted: Boolean = false,
    val ghostOverlayBitmap: Bitmap? = null,
    val ghostOverlayAlpha: Float = 0.35f,
    val sessionBestByVertical: Map<String, Int> = emptyMap(),
    val lastScoreDelta: Int? = null
) {
    val sessionBestScore: Int?
        get() = sessionBestByVertical[activeVertical.id]
}

class PicPocketViewModel(application: Application) : AndroidViewModel(application) {

    private val aiRepo = PicPocketAiRepository()
    private val db = PicPocketDatabase.getInstance(application)
    private val dao = db.shotRecordDao()
    private val prefsRepo = StudioPreferencesRepository(application)
    private val imuMonitor = ImuLevelMonitor(application)

    val preferences: StateFlow<StudioPreferencesState> = prefsRepo.preferencesFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = StudioPreferencesState()
        )

    val savedShots: StateFlow<List<ShotRecordEntity>> = dao.observeAll()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    private val _directorState = MutableStateFlow(DirectorUiState())
    val directorState: StateFlow<DirectorUiState> = _directorState.asStateFlow()

    private val _auditState = MutableStateFlow<AuditUiState>(AuditUiState.Hidden)
    val auditState: StateFlow<AuditUiState> = _auditState.asStateFlow()

    private val _listingKitState = MutableStateFlow<ListingKitUiState>(ListingKitUiState.Idle)
    val listingKitState: StateFlow<ListingKitUiState> = _listingKitState.asStateFlow()

    private val _galleryFilter = MutableStateFlow<String?>(null)
    val galleryFilter: StateFlow<String?> = _galleryFilter.asStateFlow()

    private val _roadmapFilter = MutableStateFlow(VerticalCategory.ALL)
    val roadmapFilter: StateFlow<VerticalCategory> = _roadmapFilter.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    init {
        viewModelScope.launch {
            imuMonitor.observe().collect { reading ->
                _directorState.update { state ->
                    val nextTelemetry = state.telemetry.copy(
                        pitchDeg = reading.pitchDeg,
                        rollDeg = reading.rollDeg,
                        shakeMagnitude = reading.shakeMagnitude
                    )
                    state.copy(
                        telemetry = nextTelemetry,
                        readiness = DirectorEngine.evaluateReadiness(
                            state.activeVertical,
                            nextTelemetry,
                            state.selectedArchetype,
                            state.aiCoaching
                        )
                    )
                }
            }
        }
    }

    fun selectVertical(vertical: VerticalBlueprint) {
        val defaultArch = vertical.subArchetypes.firstOrNull()
        _directorState.update { state ->
            val cmd = if (preferences.value.autoPilotEnabled) {
                PendingHardwareCommand(
                    targetZoom = (defaultArch?.recommendedZoom ?: vertical.defaultZoom)
                        .coerceIn(state.telemetry.minHardwareZoom, state.telemetry.maxHardwareZoom),
                    targetEvOffset = defaultArch?.evBias ?: vertical.defaultEvBias
                )
            } else {
                null
            }
            val changedVertical = state.activeVertical.id != vertical.id
            state.copy(
                activeVertical = vertical,
                selectedArchetype = defaultArch,
                aiCoaching = null,
                scanError = null,
                pendingHardwareCommand = cmd,
                activeMission = if (changedVertical) null else state.activeMission,
                missionStepIndex = if (changedVertical) 0 else state.missionStepIndex,
                missionCompleted = if (changedVertical) false else state.missionCompleted,
                lastScoreDelta = if (changedVertical) null else state.lastScoreDelta,
                readiness = DirectorEngine.evaluateReadiness(
                    vertical,
                    state.telemetry,
                    defaultArch,
                    null
                )
            )
        }
    }

    fun startMission(vertical: VerticalBlueprint = _directorState.value.activeVertical) {
        val pack = VerticalCatalog.missionFor(vertical.id) ?: return
        val firstStep = pack.steps.firstOrNull()
        val firstArch = firstStep?.let { step ->
            vertical.subArchetypes.firstOrNull { it.id == step.archetypeId }
        } ?: vertical.subArchetypes.firstOrNull()

        _directorState.update { state ->
            val cmd = if (preferences.value.autoPilotEnabled && firstArch != null) {
                PendingHardwareCommand(
                    targetZoom = firstArch.recommendedZoom
                        .coerceIn(state.telemetry.minHardwareZoom, state.telemetry.maxHardwareZoom),
                    targetEvOffset = firstArch.evBias
                )
            } else {
                null
            }
            state.copy(
                activeVertical = vertical,
                selectedArchetype = firstArch,
                activeMission = pack,
                missionStepIndex = 0,
                missionCompleted = false,
                aiCoaching = null,
                scanError = null,
                pendingHardwareCommand = cmd,
                readiness = DirectorEngine.evaluateReadiness(
                    vertical,
                    state.telemetry,
                    firstArch,
                    null
                )
            )
        }
        postMessage("Shot Pack started: ${pack.title} (1/${pack.steps.size})")
    }

    fun stopMission() {
        _directorState.update {
            it.copy(
                activeMission = null,
                missionStepIndex = 0,
                missionCompleted = false
            )
        }
    }

    fun advanceMissionAfterCapture() {
        val state = _directorState.value
        val pack = state.activeMission ?: return
        if (state.missionCompleted) return

        val nextIdx = state.missionStepIndex + 1
        if (nextIdx >= pack.steps.size) {
            _directorState.update { it.copy(missionCompleted = true) }
            postMessage("${pack.title} complete! All ${pack.steps.size} frames nailed.")
            return
        }

        val nextStep = pack.steps[nextIdx]
        val nextArch = state.activeVertical.subArchetypes.firstOrNull { it.id == nextStep.archetypeId }
            ?: state.selectedArchetype
        val cmd = if (preferences.value.autoPilotEnabled && nextArch != null) {
            PendingHardwareCommand(
                targetZoom = nextArch.recommendedZoom
                    .coerceIn(state.telemetry.minHardwareZoom, state.telemetry.maxHardwareZoom),
                targetEvOffset = nextArch.evBias
            )
        } else {
            null
        }
        _directorState.update {
            it.copy(
                missionStepIndex = nextIdx,
                selectedArchetype = nextArch,
                aiCoaching = null,
                pendingHardwareCommand = cmd,
                readiness = DirectorEngine.evaluateReadiness(
                    it.activeVertical,
                    it.telemetry,
                    nextArch,
                    null
                )
            )
        }
        postMessage("Next up (${nextIdx + 1}/${pack.steps.size}): ${nextStep.title}")
    }

    fun setGhostOverlayFromPath(path: String) {
        viewModelScope.launch {
            val bitmap = withContext(Dispatchers.IO) {
                ImagePipeline.decodeSampledBitmapFromPath(path, maxDimension = 1280)
            }
            if (bitmap == null) {
                postMessage("Couldn't load reference photo for ghost match.")
                return@launch
            }
            _directorState.update {
                it.copy(
                    ghostOverlayBitmap = bitmap,
                    ghostOverlayAlpha = it.ghostOverlayAlpha.coerceIn(0.15f, 0.7f)
                )
            }
            postMessage("Brand Match ghost ready — line up your next shot.")
        }
    }

    fun setGhostOverlayFromUri(uri: Uri) {
        viewModelScope.launch {
            val bitmap = withContext(Dispatchers.IO) {
                ImagePipeline.decodeSampledBitmapFromUri(getApplication(), uri, maxDimension = 1280)
            }
            if (bitmap == null) {
                postMessage("Couldn't open that image for ghost match.")
                return@launch
            }
            _directorState.update {
                it.copy(
                    ghostOverlayBitmap = bitmap,
                    ghostOverlayAlpha = it.ghostOverlayAlpha.coerceIn(0.15f, 0.7f)
                )
            }
            postMessage("Brand Match ghost ready — align edges & light.")
        }
    }

    fun setGhostOverlayAlpha(alpha: Float) {
        _directorState.update { it.copy(ghostOverlayAlpha = alpha.coerceIn(0.12f, 0.75f)) }
    }

    fun clearGhostOverlay() {
        _directorState.update { it.copy(ghostOverlayBitmap = null) }
    }

    fun selectArchetype(archetype: SubArchetypeRule) {
        _directorState.update { state ->
            val cmd = if (preferences.value.autoPilotEnabled) {
                PendingHardwareCommand(
                    targetZoom = archetype.recommendedZoom
                        .coerceIn(state.telemetry.minHardwareZoom, state.telemetry.maxHardwareZoom),
                    targetEvOffset = archetype.evBias
                )
            } else {
                null
            }
            state.copy(
                selectedArchetype = archetype,
                aiCoaching = null,
                pendingHardwareCommand = cmd,
                readiness = DirectorEngine.evaluateReadiness(
                    state.activeVertical,
                    state.telemetry,
                    archetype,
                    null
                )
            )
        }
    }

    fun updateFrameMetrics(metrics: FrameMetrics) {
        _directorState.update { state ->
            val nextTelemetry = state.telemetry.copy(
                meanLuma = metrics.meanLuma,
                highlightClipPct = metrics.highlightClipPct,
                shadowClipPct = metrics.shadowClipPct,
                sharpnessScore = metrics.sharpnessScore
            )
            state.copy(
                telemetry = nextTelemetry,
                readiness = DirectorEngine.evaluateReadiness(
                    state.activeVertical,
                    nextTelemetry,
                    state.selectedArchetype,
                    state.aiCoaching
                )
            )
        }
    }

    fun updateCameraHardwareBounds(
        minZoom: Float,
        maxZoom: Float,
        currentZoom: Float,
        minEvIndex: Int,
        maxEvIndex: Int,
        evStep: Float,
        currentEvIndex: Int
    ) {
        _directorState.update { state ->
            val nextTelemetry = state.telemetry.copy(
                minHardwareZoom = minZoom,
                maxHardwareZoom = maxZoom,
                currentZoom = currentZoom,
                minEvIndex = minEvIndex,
                maxEvIndex = maxEvIndex,
                evStep = if (evStep > 0f) evStep else 0.33f,
                currentEvIndex = currentEvIndex
            )
            state.copy(telemetry = nextTelemetry)
        }
    }

    fun updateCurrentZoom(zoom: Float) {
        _directorState.update { state ->
            val nextTelemetry = state.telemetry.copy(currentZoom = zoom)
            state.copy(
                telemetry = nextTelemetry,
                readiness = DirectorEngine.evaluateReadiness(
                    state.activeVertical,
                    nextTelemetry,
                    state.selectedArchetype,
                    state.aiCoaching
                )
            )
        }
    }

    fun updateCurrentEvIndex(index: Int) {
        _directorState.update { state ->
            val nextTelemetry = state.telemetry.copy(currentEvIndex = index)
            state.copy(
                telemetry = nextTelemetry,
                readiness = DirectorEngine.evaluateReadiness(
                    state.activeVertical,
                    nextTelemetry,
                    state.selectedArchetype,
                    state.aiCoaching
                )
            )
        }
    }

    fun updateFocusLocked(locked: Boolean) {
        _directorState.update { state ->
            state.copy(telemetry = state.telemetry.copy(focusLocked = locked))
        }
    }

    fun consumeHardwareCommand(commandId: Long) {
        _directorState.update { state ->
            if (state.pendingHardwareCommand?.id == commandId) {
                state.copy(pendingHardwareCommand = null)
            } else {
                state
            }
        }
    }

    fun clearScanError() {
        _directorState.update { it.copy(scanError = null) }
    }

    fun setBurstCapturing(active: Boolean) {
        _directorState.update {
            it.copy(
                isCapturingBurst = active,
                autoCaptureCountdown = null,
                timerCountdown = null
            )
        }
    }

    fun setAutoCaptureCountdown(seconds: Int?) {
        _directorState.update { it.copy(autoCaptureCountdown = seconds) }
    }

    fun setTimerCountdown(seconds: Int?) {
        _directorState.update { it.copy(timerCountdown = seconds) }
    }

    fun analyzeLiveFrame(bitmap: Bitmap) {
        val snapshot = _directorState.value
        if (snapshot.isScanningScene) return

        viewModelScope.launch {
            _directorState.update { it.copy(isScanningScene = true, scanError = null) }
            try {
                val result = aiRepo.analyzeLiveScene(
                    blueprint = snapshot.activeVertical,
                    bitmap = bitmap,
                    telemetry = snapshot.telemetry
                )
                val autoPilot = preferences.value.autoPilotEnabled
                val matchedArch = snapshot.activeVertical.subArchetypes.firstOrNull {
                    result.archetype.contains(it.label, ignoreCase = true) ||
                        it.label.contains(result.archetype, ignoreCase = true)
                }
                val cmd = if (autoPilot) {
                    PendingHardwareCommand(
                        targetZoom = result.suggestedZoom,
                        targetEvOffset = result.suggestedEvOffset
                    )
                } else {
                    null
                }
                _directorState.update { state ->
                    val nextArch = matchedArch ?: state.selectedArchetype
                    state.copy(
                        isScanningScene = false,
                        aiCoaching = result,
                        selectedArchetype = nextArch,
                        pendingHardwareCommand = cmd,
                        readiness = DirectorEngine.evaluateReadiness(
                            state.activeVertical,
                            state.telemetry,
                            nextArch,
                            result
                        )
                    )
                }
                if (autoPilot) {
                    postMessage("Auto-tuned to ${DirectorEngine.formatZoom(result.suggestedZoom)} • ${"%.1f".format(result.suggestedEvOffset)} EV")
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Scene scan timed out", e)
                _directorState.update {
                    it.copy(
                        isScanningScene = false,
                        scanError = "Scene analysis timed out. Check connection and retry."
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Scene analysis failed", e)
                _directorState.update {
                    it.copy(
                        isScanningScene = false,
                        scanError = e.localizedMessage ?: "Unable to analyze frame."
                    )
                }
            }
        }
    }

    fun auditCapturedBitmap(
        bitmap: Bitmap,
        vertical: VerticalBlueprint = _directorState.value.activeVertical,
        isImported: Boolean = false
    ) {
        val telemetry = _directorState.value.telemetry
        val zoom = telemetry.currentZoom
        val ev = telemetry.currentEvValue
        val pitch = telemetry.pitchDeg
        val roll = telemetry.rollDeg

        viewModelScope.launch {
            val savedFile = withContext(Dispatchers.IO) {
                ImagePipeline.savePrivateCapture(getApplication(), bitmap, vertical.id)
            }
            _listingKitState.value = ListingKitUiState.Idle
            _auditState.value = AuditUiState.Loading(
                vertical = vertical,
                previewBitmap = bitmap,
                imagePath = savedFile.absolutePath,
                isImported = isImported
            )
            runAuditRequest(
                vertical = vertical,
                bitmap = bitmap,
                imagePath = savedFile.absolutePath,
                isImported = isImported,
                zoomUsed = zoom,
                evUsed = ev,
                pitchDeg = pitch,
                rollDeg = roll
            )
        }
    }

    fun auditImportedUri(uri: Uri, vertical: VerticalBlueprint) {
        viewModelScope.launch {
            val decoded = withContext(Dispatchers.IO) {
                ImagePipeline.decodeSampledBitmapFromUri(getApplication(), uri, maxDimension = 1600)
            }
            if (decoded == null) {
                postMessage("Couldn't open that image. Try another photo.")
                return@launch
            }
            selectVertical(vertical)
            auditCapturedBitmap(decoded, vertical = vertical, isImported = true)
        }
    }

    fun retryAudit() {
        val err = _auditState.value as? AuditUiState.Error ?: return
        _auditState.value = AuditUiState.Loading(
            vertical = err.vertical,
            previewBitmap = err.previewBitmap,
            imagePath = err.imagePath,
            isImported = err.isImported
        )
        viewModelScope.launch {
            runAuditRequest(
                vertical = err.vertical,
                bitmap = err.previewBitmap,
                imagePath = err.imagePath,
                isImported = err.isImported,
                zoomUsed = err.zoomUsed,
                evUsed = err.evUsed,
                pitchDeg = err.pitchDeg,
                rollDeg = err.rollDeg
            )
        }
    }

    private suspend fun runAuditRequest(
        vertical: VerticalBlueprint,
        bitmap: Bitmap,
        imagePath: String?,
        isImported: Boolean,
        zoomUsed: Float,
        evUsed: Float,
        pitchDeg: Float,
        rollDeg: Float
    ) {
        try {
            val audit = aiRepo.auditCapturedShot(
                blueprint = vertical,
                bitmap = bitmap,
                zoomUsed = zoomUsed,
                evUsed = evUsed,
                pitchDeg = pitchDeg,
                rollDeg = rollDeg,
                isImported = isImported
            )
            val polished = withContext(Dispatchers.Default) {
                ImagePipeline.applyVerticalPolish(bitmap, vertical.colorTune)
            }
            val prevBest = _directorState.value.sessionBestByVertical[vertical.id]
            val delta = prevBest?.let { audit.overallScore - it }
            val isNewBest = prevBest == null || audit.overallScore > prevBest
            _directorState.update { state ->
                val updatedMap = state.sessionBestByVertical.toMutableMap()
                if (prevBest == null || audit.overallScore > prevBest) {
                    updatedMap[vertical.id] = audit.overallScore
                }
                state.copy(
                    sessionBestByVertical = updatedMap,
                    lastScoreDelta = delta
                )
            }
            if (!isImported) {
                advanceMissionAfterCapture()
            }

            _listingKitState.value = ListingKitUiState.Idle
            _auditState.value = AuditUiState.Ready(
                recordId = null,
                vertical = vertical,
                originalBitmap = bitmap,
                polishedBitmap = polished,
                imagePath = imagePath,
                audit = audit,
                selectedPreset = vertical.exportPresets.first(),
                polishEnabled = true,
                isImported = isImported,
                isSaved = false,
                zoomUsed = zoomUsed,
                evUsed = evUsed,
                pitchDeg = pitchDeg,
                rollDeg = rollDeg,
                scoreDeltaVsBest = delta,
                isNewSessionBest = isNewBest
            )
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Shot audit timed out", e)
            _auditState.value = AuditUiState.Error(
                vertical = vertical,
                previewBitmap = bitmap,
                message = "Pro audit timed out. Tap Retry to score this shot.",
                imagePath = imagePath,
                isImported = isImported,
                zoomUsed = zoomUsed,
                evUsed = evUsed,
                pitchDeg = pitchDeg,
                rollDeg = rollDeg
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Shot audit failed", e)
            _auditState.value = AuditUiState.Error(
                vertical = vertical,
                previewBitmap = bitmap,
                message = e.localizedMessage ?: "Audit failed. Please check connection and retry.",
                imagePath = imagePath,
                isImported = isImported,
                zoomUsed = zoomUsed,
                evUsed = evUsed,
                pitchDeg = pitchDeg,
                rollDeg = rollDeg
            )
        }
    }

    fun selectAuditCropPreset(preset: ExportCropPreset) {
        val current = _auditState.value as? AuditUiState.Ready ?: return
        _auditState.value = current.copy(selectedPreset = preset)
    }

    fun toggleAuditPolish() {
        val current = _auditState.value as? AuditUiState.Ready ?: return
        _auditState.value = current.copy(polishEnabled = !current.polishEnabled)
    }

    fun saveCurrentAuditToLog() {
        val current = _auditState.value as? AuditUiState.Ready ?: return
        if (current.isSaved || current.imagePath == null) return

        viewModelScope.launch {
            val entity = ShotRecordEntity(
                verticalId = current.vertical.id,
                verticalTitle = current.vertical.title,
                archetype = current.audit.detectedArchetype,
                imagePath = current.imagePath,
                overallScore = current.audit.overallScore,
                verdict = current.audit.verdict,
                criteriaJson = aiRepo.criteriaToJson(current.audit.criteria),
                retakeTip = current.audit.retakeTip,
                strengthsJson = aiRepo.stringsToJson(current.audit.strengths),
                zoomUsed = current.zoomUsed,
                evUsed = current.evUsed,
                pitchDeg = current.pitchDeg,
                rollDeg = current.rollDeg,
                isImported = current.isImported
            )
            val newId = withContext(Dispatchers.IO) { dao.insert(entity) }
            _auditState.value = current.copy(recordId = newId, isSaved = true)
            postMessage("Saved to Studio Log")
        }
    }

    fun exportCurrentCrop() {
        val current = _auditState.value as? AuditUiState.Ready ?: return
        viewModelScope.launch {
            val success = withContext(Dispatchers.IO) {
                val base = if (current.polishEnabled) current.polishedBitmap else current.originalBitmap
                val cropped = ImagePipeline.cropToPreset(base, current.selectedPreset)
                val uri = ImagePipeline.exportToGallery(
                    getApplication(),
                    cropped,
                    current.vertical.id,
                    current.selectedPreset.label
                )
                if (uri != null && current.recordId != null) {
                    dao.incrementExportCount(current.recordId)
                }
                uri != null
            }
            if (success) {
                postMessage("Saved ${current.selectedPreset.label} (${current.selectedPreset.ratioLabel}) to Pictures/PicPocket")
            } else {
                postMessage("Export failed. Please try again.")
            }
        }
    }

    fun buildShareUri(onReady: (Uri) -> Unit) {
        val current = _auditState.value as? AuditUiState.Ready ?: return
        viewModelScope.launch {
            val uri = withContext(Dispatchers.IO) {
                val base = if (current.polishEnabled) current.polishedBitmap else current.originalBitmap
                val cropped = ImagePipeline.cropToPreset(base, current.selectedPreset)
                ImagePipeline.createShareUri(
                    getApplication(),
                    cropped,
                    current.vertical.id,
                    current.selectedPreset.label
                )
            }
            if (uri != null) {
                onReady(uri)
            } else {
                postMessage("Couldn't prepare share image.")
            }
        }
    }

    fun openSavedRecord(record: ShotRecordEntity) {
        viewModelScope.launch {
            val vertical = VerticalCatalog.findActive(record.verticalId)
            val bitmap = withContext(Dispatchers.IO) {
                ImagePipeline.decodeSampledBitmapFromPath(record.imagePath, maxDimension = 1600)
            }
            if (bitmap == null) {
                postMessage("Saved photo file is no longer available.")
                return@launch
            }
            val polished = withContext(Dispatchers.Default) {
                ImagePipeline.applyVerticalPolish(bitmap, vertical.colorTune)
            }
            _listingKitState.value = ListingKitUiState.Idle
            _auditState.value = AuditUiState.Ready(
                recordId = record.id,
                vertical = vertical,
                originalBitmap = bitmap,
                polishedBitmap = polished,
                imagePath = record.imagePath,
                audit = AiAuditResult(
                    detectedArchetype = record.archetype,
                    overallScore = record.overallScore,
                    verdict = record.verdict,
                    criteria = aiRepo.criteriaFromJson(record.criteriaJson),
                    retakeTip = record.retakeTip,
                    strengths = aiRepo.stringsFromJson(record.strengthsJson)
                ),
                selectedPreset = vertical.exportPresets.first(),
                polishEnabled = true,
                isImported = record.isImported,
                isSaved = true,
                zoomUsed = record.zoomUsed,
                evUsed = record.evUsed,
                pitchDeg = record.pitchDeg,
                rollDeg = record.rollDeg
            )
        }
    }

    fun generateListingKit() {
        val current = _auditState.value as? AuditUiState.Ready ?: return
        if (_listingKitState.value is ListingKitUiState.Loading) return

        _listingKitState.value = ListingKitUiState.Loading
        viewModelScope.launch {
            try {
                val bitmap = if (current.polishEnabled) current.polishedBitmap else current.originalBitmap
                val kit = aiRepo.generateListingKit(
                    blueprint = current.vertical,
                    bitmap = bitmap,
                    detectedArchetype = current.audit.detectedArchetype
                )
                _listingKitState.value = ListingKitUiState.Ready(kit)
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Listing kit generation timed out", e)
                _listingKitState.value = ListingKitUiState.Error("Copy kit timed out. Tap to retry.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Listing kit generation failed", e)
                _listingKitState.value = ListingKitUiState.Error(
                    e.localizedMessage ?: "Couldn't generate listing copy."
                )
            }
        }
    }

    fun useBitmapAsGhostFromAudit() {
        val current = _auditState.value as? AuditUiState.Ready ?: return
        val base = if (current.polishEnabled) current.polishedBitmap else current.originalBitmap
        _directorState.update {
            it.copy(
                activeVertical = current.vertical,
                ghostOverlayBitmap = base,
                ghostOverlayAlpha = 0.35f
            )
        }
        _auditState.value = AuditUiState.Hidden
        _listingKitState.value = ListingKitUiState.Idle
        postMessage("Brand Match ghost set — line up your next shot.")
    }

    fun deleteSavedRecord(record: ShotRecordEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.delete(record)
            runCatching { java.io.File(record.imagePath).delete() }
            postMessage("Removed from Studio Log")
        }
    }

    fun dismissAudit() {
        _auditState.value = AuditUiState.Hidden
        _listingKitState.value = ListingKitUiState.Idle
    }

    fun setGalleryFilter(verticalId: String?) {
        _galleryFilter.value = verticalId
    }

    fun setRoadmapFilter(category: VerticalCategory) {
        _roadmapFilter.value = category
    }

    fun toggleVoiceCoach() {
        viewModelScope.launch { prefsRepo.setVoiceCoach(!preferences.value.voiceCoachEnabled) }
    }

    fun toggleAutoPilot() {
        viewModelScope.launch { prefsRepo.setAutoPilot(!preferences.value.autoPilotEnabled) }
    }

    fun toggleAutoCapture() {
        viewModelScope.launch { prefsRepo.setAutoCapture(!preferences.value.autoCaptureEnabled) }
    }

    fun toggleGridOverlay() {
        viewModelScope.launch { prefsRepo.setGridOverlay(!preferences.value.gridOverlayEnabled) }
    }

    fun cycleTimerSeconds() {
        val next = SelfieTimerOption.next(preferences.value.timerSeconds)
        viewModelScope.launch { prefsRepo.setTimerSeconds(next.seconds) }
        postMessage(if (next.seconds == 0) "Selfie timer Off" else "Selfie timer set to ${next.label}")
    }

    fun setTimerSeconds(seconds: Int) {
        viewModelScope.launch { prefsRepo.setTimerSeconds(seconds) }
    }

    fun toggleLevelChimes() {
        val next = !preferences.value.levelChimesEnabled
        viewModelScope.launch { prefsRepo.setLevelChimes(next) }
        postMessage(if (next) "Level chimes On" else "Level chimes Off")
    }

    fun toggleCloudConsent() {
        viewModelScope.launch {
            prefsRepo.setCloudConsent(!preferences.value.cloudConsentAcknowledged)
        }
    }

    fun toggleRoadmapVote(verticalId: String) {
        viewModelScope.launch { prefsRepo.toggleRoadmapVote(verticalId) }
    }

    fun postMessage(message: String) {
        _snackbarMessage.value = message
    }

    fun clearMessage() {
        _snackbarMessage.value = null
    }
}
