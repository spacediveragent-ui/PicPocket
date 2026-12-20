package com.example.ui.state

import android.app.Application
import android.graphics.Bitmap
import android.net.Uri
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ai.OptiqAiRepository
import com.example.data.local.OptiqDatabase
import com.example.data.local.ShotRecordEntity
import com.example.data.local.StudioPreferencesRepository
import com.example.data.local.StudioPreferencesState
import com.example.data.media.ImagePipeline
import com.example.domain.AiAuditResult
import com.example.domain.AiCoachingResult
import com.example.domain.DirectorEngine
import com.example.domain.ExportCropPreset
import com.example.domain.LiveTelemetry
import com.example.domain.ReadinessStatus
import com.example.domain.SubArchetypeRule
import com.example.domain.VerticalBlueprint
import com.example.domain.VerticalCatalog
import com.example.domain.VerticalCategory
import com.example.hardware.FrameMetrics
import com.example.hardware.ImuLevelMonitor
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

private const val TAG = "OptiqViewModel"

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
        val rollDeg: Float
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
    val isCapturingBurst: Boolean = false,
    val statusBanner: String? = null
)

class OptiqViewModel(application: Application) : AndroidViewModel(application) {

    private val aiRepo = OptiqAiRepository()
    private val db = OptiqDatabase.getInstance(application)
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
            state.copy(
                activeVertical = vertical,
                selectedArchetype = defaultArch,
                aiCoaching = null,
                scanError = null,
                pendingHardwareCommand = cmd,
                readiness = DirectorEngine.evaluateReadiness(
                    vertical,
                    state.telemetry,
                    defaultArch,
                    null
                )
            )
        }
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
        _directorState.update { it.copy(isCapturingBurst = active, autoCaptureCountdown = null) }
    }

    fun setAutoCaptureCountdown(seconds: Int?) {
        _directorState.update { it.copy(autoCaptureCountdown = seconds) }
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
                rollDeg = rollDeg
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
                postMessage("Saved ${current.selectedPreset.label} (${current.selectedPreset.ratioLabel}) to Pictures/Optiq")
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

    fun deleteSavedRecord(record: ShotRecordEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.delete(record)
            runCatching { java.io.File(record.imagePath).delete() }
            postMessage("Removed from Studio Log")
        }
    }

    fun dismissAudit() {
        _auditState.value = AuditUiState.Hidden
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
