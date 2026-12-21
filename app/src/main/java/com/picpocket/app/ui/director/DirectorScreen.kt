package com.picpocket.app.ui.director

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.os.Build
import android.view.HapticFeedbackConstants
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.FocusMeteringAction
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoMode
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Cameraswitch
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.FlashAuto
import androidx.compose.material.icons.rounded.FlashOff
import androidx.compose.material.icons.rounded.FlashOn
import androidx.compose.material.icons.rounded.GridOn
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.PlaylistAddCheck
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.VoiceOverOff
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.picpocket.app.R
import com.picpocket.app.data.local.StudioPreferencesState
import com.picpocket.app.data.media.ImagePipeline
import com.picpocket.app.domain.CameraLensMode
import com.picpocket.app.domain.FlashPolicy
import com.picpocket.app.domain.SelfieTimerOption
import com.picpocket.app.domain.SubArchetypeRule
import com.picpocket.app.domain.VerticalBlueprint
import com.picpocket.app.domain.VerticalCatalog
import com.picpocket.app.hardware.FrameQualityAnalyzer
import com.picpocket.app.hardware.ParkingSensorTone
import com.picpocket.app.hardware.VoiceCoach
import com.picpocket.app.ui.components.VerticalViewfinderOverlay
import com.picpocket.app.ui.state.DirectorUiState
import com.picpocket.app.ui.theme.CyanPrism
import com.picpocket.app.ui.theme.ElectricLime
import com.picpocket.app.ui.theme.ElevatedControl
import com.picpocket.app.ui.theme.EmeraldReady
import com.picpocket.app.ui.theme.GraphiteCard
import com.picpocket.app.ui.theme.HotCoral
import com.picpocket.app.ui.theme.Obsidian
import com.picpocket.app.ui.theme.SubtleHairline
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import kotlin.coroutines.resume
import kotlin.math.abs
import kotlin.math.roundToInt

@Composable
fun DirectorScreen(
    state: DirectorUiState,
    preferences: StudioPreferencesState,
    onSelectVertical: (VerticalBlueprint) -> Unit,
    onSelectArchetype: (SubArchetypeRule) -> Unit,
    onMetricsUpdate: (com.picpocket.app.hardware.FrameMetrics) -> Unit,
    onHardwareBounds: (Float, Float, Float, Int, Int, Float, Int) -> Unit,
    onZoomChanged: (Float) -> Unit,
    onEvChanged: (Int) -> Unit,
    onFocusLocked: (Boolean) -> Unit,
    onConsumeHardwareCommand: (Long) -> Unit,
    onAnalyzeScene: (Bitmap) -> Unit,
    onClearScanError: () -> Unit,
    onCaptureResult: (Bitmap) -> Unit,
    onSetBurstCapturing: (Boolean) -> Unit,
    onSetAutoCountdown: (Int?) -> Unit,
    onSetTimerCountdown: (Int?) -> Unit,
    onCycleTimer: () -> Unit,
    onToggleVoice: () -> Unit,
    onToggleAutoPilot: () -> Unit,
    onToggleAutoCapture: () -> Unit,
    onToggleGrid: () -> Unit,
    onToggleLevelChimes: () -> Unit,
    onStartMission: () -> Unit,
    onStopMission: () -> Unit,
    onPickGhostImage: () -> Unit,
    onSetGhostAlpha: (Float) -> Unit,
    onClearGhost: () -> Unit,
    onImportPhoto: () -> Unit,
    onPostMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val view = LocalView.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val scope = rememberCoroutineScope()

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPermission = granted
    }

    val voiceCoach = remember { VoiceCoach(context) }
    val sensorTone = remember { ParkingSensorTone() }
    DisposableEffect(Unit) {
        onDispose {
            voiceCoach.shutdown()
            sensorTone.release()
        }
    }

    LaunchedEffect(state.readiness.primaryCue, preferences.voiceCoachEnabled) {
        if (preferences.voiceCoachEnabled && hasCameraPermission && state.timerCountdown == null) {
            voiceCoach.speak(state.readiness.primaryCue)
        }
    }

    LaunchedEffect(state.readiness.isGreenLock) {
        if (state.readiness.isGreenLock) {
            view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
            if (preferences.levelChimesEnabled && hasCameraPermission && state.timerCountdown == null) {
                sensorTone.chimeLocked()
            }
        }
    }

    // Eyes-free "Parking Sensor" leveling tone loop: pulses faster as you near dead-level
    LaunchedEffect(
        preferences.levelChimesEnabled,
        hasCameraPermission,
        state.isCapturingBurst,
        state.timerCountdown
    ) {
        if (!preferences.levelChimesEnabled || !hasCameraPermission) return@LaunchedEffect
        while (isActive) {
            if (!state.isCapturingBurst && state.timerCountdown == null && !state.readiness.isGreenLock) {
                val r = state.readiness
                val combinedErr = abs(r.pitchDeltaDeg) + abs(r.rollDeltaDeg)
                if (combinedErr in 0.5f..18f) {
                    val alignment = (1f - (combinedErr / 18f)).coerceIn(0f, 1f)
                    sensorTone.pingProximity(alignment)
                }
            }
            delay(160L)
        }
    }

    if (!hasCameraPermission) {
        CameraPermissionGate(
            onRequestCamera = { permissionLauncher.launch(Manifest.permission.CAMERA) },
            onImportInstead = onImportPhoto,
            modifier = modifier
        )
        return
    }

    var camera by remember { mutableStateOf<Camera?>(null) }
    var imageCapture by remember { mutableStateOf<ImageCapture?>(null) }
    var cameraError by remember { mutableStateOf<String?>(null) }
    var isFrontCamera by remember { mutableStateOf(false) }
    var flashMode by remember { mutableIntStateOf(ImageCapture.FLASH_MODE_OFF) }
    var showArchetypeMenu by remember { mutableStateOf(false) }
    var timerJob by remember { mutableStateOf<Job?>(null) }
    val previewView = remember { PreviewView(context) }
    val analyzerExecutor = remember { Executors.newSingleThreadExecutor() }

    DisposableEffect(Unit) {
        onDispose {
            timerJob?.cancel()
            analyzerExecutor.shutdown()
        }
    }

    // Reset default flash mode per vertical policy
    LaunchedEffect(state.activeVertical.id) {
        flashMode = when (state.activeVertical.flashPolicy) {
            FlashPolicy.FORCE_OFF -> ImageCapture.FLASH_MODE_OFF
            FlashPolicy.AUTO_BALANCED -> ImageCapture.FLASH_MODE_AUTO
            FlashPolicy.TORCH_ALLOWED -> ImageCapture.FLASH_MODE_AUTO
        }
    }

    LaunchedEffect(flashMode, imageCapture) {
        imageCapture?.flashMode = flashMode
    }

    // Bind CameraX lifecycle safely and rebind when switching between rear and selfie cameras
    DisposableEffect(lifecycleOwner, isFrontCamera) {
        val providerFuture = ProcessCameraProvider.getInstance(context)
        val listener = Runnable {
            try {
                val provider = providerFuture.get()
                val preview = Preview.Builder().build().also {
                    it.setSurfaceProvider(previewView.surfaceProvider)
                }
                val capture = ImageCapture.Builder()
                    .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                    .setFlashMode(flashMode)
                    .build()
                val analysis = ImageAnalysis.Builder()
                    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                    .build()
                    .also {
                        it.setAnalyzer(analyzerExecutor, FrameQualityAnalyzer(onMetricsUpdate))
                    }

                val desiredSelector = if (isFrontCamera) {
                    CameraSelector.DEFAULT_FRONT_CAMERA
                } else {
                    CameraSelector.DEFAULT_BACK_CAMERA
                }
                val selector = if (provider.hasCamera(desiredSelector)) {
                    desiredSelector
                } else {
                    if (isFrontCamera) {
                        isFrontCamera = false
                        onPostMessage("Front camera unavailable on this device.")
                    }
                    CameraSelector.DEFAULT_BACK_CAMERA
                }

                provider.unbindAll()
                val boundCamera = provider.bindToLifecycle(
                    lifecycleOwner,
                    selector,
                    preview,
                    capture,
                    analysis
                )
                camera = boundCamera
                imageCapture = capture

                val zoomState = boundCamera.cameraInfo.zoomState.value
                val evState = boundCamera.cameraInfo.exposureState
                onHardwareBounds(
                    zoomState?.minZoomRatio ?: 1.0f,
                    zoomState?.maxZoomRatio ?: 4.0f,
                    zoomState?.zoomRatio ?: 1.0f,
                    evState.exposureCompensationRange.lower,
                    evState.exposureCompensationRange.upper,
                    evState.exposureCompensationStep.toFloat(),
                    evState.exposureCompensationIndex
                )
                cameraError = null
            } catch (e: Exception) {
                cameraError = "Camera preview unavailable on this device. Use Import to audit any photo."
            }
        }
        providerFuture.addListener(listener, ContextCompat.getMainExecutor(context))

        onDispose {
            runCatching { providerFuture.get().unbindAll() }
        }
    }

    // Apply Auto-Pilot hardware commands from blueprint selection, Shot Pack, or AI Scene Scan
    LaunchedEffect(state.pendingHardwareCommand, camera) {
        val cmd = state.pendingHardwareCommand ?: return@LaunchedEffect
        val cam = camera ?: return@LaunchedEffect
        cmd.targetZoom?.let { target ->
            val minZ = cam.cameraInfo.zoomState.value?.minZoomRatio ?: 1.0f
            val maxZ = cam.cameraInfo.zoomState.value?.maxZoomRatio ?: 4.0f
            val clamped = target.coerceIn(minZ, maxZ)
            cam.cameraControl.setZoomRatio(clamped)
            onZoomChanged(clamped)
        }
        cmd.targetEvOffset?.let { evOffset ->
            val evState = cam.cameraInfo.exposureState
            if (evState.isExposureCompensationSupported) {
                val step = evState.exposureCompensationStep.toFloat().coerceAtLeast(0.1f)
                val targetIndex = (evOffset / step).roundToInt()
                    .coerceIn(evState.exposureCompensationRange.lower, evState.exposureCompensationRange.upper)
                cam.cameraControl.setExposureCompensationIndex(targetIndex)
                onEvChanged(targetIndex)
            }
        }
        onConsumeHardwareCommand(cmd.id)
    }

    // Capture a crisp 2-frame burst & select the sharpest frame automatically
    val executeBurstCapture: () -> Unit = {
        val cap = imageCapture
        if (cap == null || state.isCapturingBurst) {
            if (cap == null) onPostMessage("Camera isn't ready yet — try Import Photo.")
        } else {
            scope.launch {
                onSetBurstCapturing(true)
                if (preferences.voiceCoachEnabled) voiceCoach.speak("Capturing", force = true)
                val frames = mutableListOf<Bitmap>()
                repeat(2) {
                    val bmp = takeBitmapSnapshot(
                        imageCapture = cap,
                        executor = ContextCompat.getMainExecutor(context),
                        mirrorHorizontally = isFrontCamera
                    )
                    if (bmp != null) frames.add(bmp)
                    if (it == 0) delay(90L)
                }
                onSetBurstCapturing(false)
                val sharpest = frames.maxByOrNull { ImagePipeline.estimateSharpness(it) }
                if (sharpest != null) {
                    val haptic = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                        HapticFeedbackConstants.CONFIRM
                    } else {
                        HapticFeedbackConstants.VIRTUAL_KEY
                    }
                    view.performHapticFeedback(haptic)
                    onCaptureResult(sharpest)
                } else {
                    onPostMessage("Capture failed. Hold steady and try again.")
                }
            }
        }
    }

    // Shutter handler honoring Selfie / Long-Shot timer (Off / 3s / 5s / 10s)
    val triggerSmartCapture: () -> Unit = {
        if (state.timerCountdown != null) {
            timerJob?.cancel()
            timerJob = null
            onSetTimerCountdown(null)
            onPostMessage("Timer cancelled")
        } else if (preferences.timerSeconds > 0 && imageCapture != null && !state.isCapturingBurst) {
            timerJob?.cancel()
            timerJob = scope.launch {
                val total = preferences.timerSeconds
                for (sec in total downTo 1) {
                    onSetTimerCountdown(sec)
                    view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                    sensorTone.chimeCountdownTick(isFinal = sec == 1)
                    if (preferences.voiceCoachEnabled && (sec <= 3 || sec == total)) {
                        voiceCoach.speak("$sec", force = true)
                    }
                    delay(1000L)
                }
                onSetTimerCountdown(null)
                executeBurstCapture()
            }
        } else {
            executeBurstCapture()
        }
    }

    // Optional Green-Lock auto-capture countdown
    LaunchedEffect(
        preferences.autoCaptureEnabled,
        state.readiness.isGreenLock,
        state.isCapturingBurst,
        state.isScanningScene,
        state.timerCountdown
    ) {
        if (preferences.autoCaptureEnabled &&
            state.readiness.isGreenLock &&
            !state.isCapturingBurst &&
            !state.isScanningScene &&
            state.timerCountdown == null &&
            imageCapture != null
        ) {
            onSetAutoCountdown(2)
            delay(750L)
            onSetAutoCountdown(1)
            delay(750L)
            onSetAutoCountdown(null)
            executeBurstCapture()
        } else {
            onSetAutoCountdown(null)
        }
    }

    val statusColor by animateColorAsState(
        targetValue = if (state.readiness.isGreenLock) EmeraldReady else ElectricLime,
        label = "lockStatusColor"
    )

    val angleDirectionLabel = remember(state.readiness, state.telemetry.pitchDeg) {
        val r = state.readiness
        val pOff = abs(r.pitchDeltaDeg) > r.targetAngle.pitchToleranceDeg
        val rOff = abs(r.rollDeltaDeg) > r.targetAngle.rollToleranceDeg
        when {
            !pOff && !rOff -> "✓ ${r.targetAngle.targetPitchDeg.toInt()}° LEVEL"
            pOff && rOff -> {
                val pArrow = if (r.pitchDeltaDeg > 0) "▲" else "▼"
                val rArrow = if (r.rollDeltaDeg > 0) "↻" else "↺"
                "$pArrow ${abs(r.pitchDeltaDeg).toInt()}° · $rArrow ${abs(r.rollDeltaDeg).toInt()}°"
            }
            pOff -> {
                val pArrow = if (r.pitchDeltaDeg > 0) "▲ TILT UP" else "▼ TILT DOWN"
                "$pArrow ${abs(r.pitchDeltaDeg).toInt()}°"
            }
            else -> {
                val rArrow = if (r.rollDeltaDeg > 0) "↻ ROTATE R" else "↺ ROTATE L"
                "$rArrow ${abs(r.rollDeltaDeg).toInt()}°"
            }
        }
    }

    val timerOption = remember(preferences.timerSeconds) {
        SelfieTimerOption.fromSeconds(preferences.timerSeconds)
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Obsidian)
    ) {
        // Live CameraX viewfinder with tap-to-focus metering
        AndroidView(
            factory = { previewView },
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(camera) {
                    detectTapGestures { offset ->
                        val cam = camera ?: return@detectTapGestures
                        val point = previewView.meteringPointFactory.createPoint(offset.x, offset.y)
                        val action = FocusMeteringAction.Builder(
                            point,
                            FocusMeteringAction.FLAG_AF or FocusMeteringAction.FLAG_AE
                        )
                            .setAutoCancelDuration(3, TimeUnit.SECONDS)
                            .build()
                        cam.cameraControl.startFocusAndMetering(action)
                        onFocusLocked(true)
                        onPostMessage("Focus & exposure locked where you tapped")
                    }
                }
        )

        // Brand Match Ghost Overlay directly over live camera feed
        state.ghostOverlayBitmap?.let { ghostBmp ->
            Image(
                bitmap = ghostBmp.asImageBitmap(),
                contentDescription = "Brand Match ghost guide overlay",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .alpha(state.ghostOverlayAlpha)
            )
        }

        if (cameraError != null) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = GraphiteCard.copy(alpha = 0.94f),
                border = BorderStroke(1.dp, SubtleHairline),
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(24.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(Icons.Rounded.Warning, contentDescription = null, tint = HotCoral, modifier = Modifier.size(32.dp))
                    Text(cameraError ?: "", style = MaterialTheme.typography.bodyMedium, color = Color.White, textAlign = TextAlign.Center)
                    Button(
                        onClick = onImportPhoto,
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricLime, contentColor = Obsidian)
                    ) {
                        Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Import Photo")
                    }
                }
            }
        }

        // Ghost framing overlay + IMU bullseye reticle with directional arrows
        if (preferences.gridOverlayEnabled) {
            VerticalViewfinderOverlay(
                guideType = state.activeVertical.overlayGuideType,
                readiness = state.readiness,
                telemetry = state.telemetry,
                modifier = Modifier.fillMaxSize()
            )
        }

        // Pitch-black edge contrast scrims
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(210.dp)
                .align(Alignment.TopCenter)
                .background(Brush.verticalGradient(listOf(Obsidian.copy(alpha = 0.92f), Color.Transparent)))
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(310.dp)
                .align(Alignment.BottomCenter)
                .background(Brush.verticalGradient(listOf(Color.Transparent, Obsidian.copy(alpha = 0.97f))))
        )

        // TOP HUD
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .padding(top = 8.dp, start = 12.dp, end = 12.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            // Row 1: Vertical quick switcher + Beat-Your-Best session badge
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(7.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                VerticalCatalog.activeVerticals.forEach { vert ->
                    val selected = vert.id == state.activeVertical.id
                    Surface(
                        onClick = { onSelectVertical(vert) },
                        shape = RoundedCornerShape(50),
                        color = if (selected) ElectricLime else Obsidian.copy(alpha = 0.85f),
                        border = BorderStroke(
                            1.dp,
                            if (selected) ElectricLime else Color.White.copy(alpha = 0.2f)
                        ),
                        modifier = Modifier.testTag("director_vertical_${vert.id}")
                    ) {
                        Text(
                            text = vert.shortTitle,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (selected) Obsidian else Color.White,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            modifier = Modifier.padding(horizontal = 13.dp, vertical = 8.dp)
                        )
                    }
                }
            }

            // Row 2: Flash • Angle • Best Score • Archetype Dropdown
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(7.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val (flashIcon, flashLabel, flashTint) = when (flashMode) {
                    ImageCapture.FLASH_MODE_AUTO -> Triple(Icons.Rounded.FlashAuto, "Auto", ElectricLime)
                    ImageCapture.FLASH_MODE_ON -> Triple(Icons.Rounded.FlashOn, "On", EmeraldReady)
                    else -> Triple(Icons.Rounded.FlashOff, "Off", Color.White.copy(alpha = 0.85f))
                }
                Surface(
                    onClick = {
                        val next = when (flashMode) {
                            ImageCapture.FLASH_MODE_OFF -> ImageCapture.FLASH_MODE_AUTO
                            ImageCapture.FLASH_MODE_AUTO -> ImageCapture.FLASH_MODE_ON
                            else -> ImageCapture.FLASH_MODE_OFF
                        }
                        flashMode = next
                        val msg = when (next) {
                            ImageCapture.FLASH_MODE_AUTO -> "Flash Auto — Fires only in low light"
                            ImageCapture.FLASH_MODE_ON -> "Flash On — Watch for glossy glare"
                            else -> "Flash Off — Natural light preferred"
                        }
                        onPostMessage(msg)
                    },
                    shape = RoundedCornerShape(10.dp),
                    color = Obsidian.copy(alpha = 0.86f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.16f)),
                    modifier = Modifier.testTag("director_flash_toggle")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Icon(flashIcon, contentDescription = "Toggle flash mode", tint = flashTint, modifier = Modifier.size(14.dp))
                        Text(flashLabel, style = MaterialTheme.typography.labelSmall, color = Color.White)
                    }
                }

                // Directional angle pill
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Obsidian.copy(alpha = 0.86f),
                    border = BorderStroke(
                        1.dp,
                        if (state.readiness.angleOk) EmeraldReady.copy(alpha = 0.8f) else Color.White.copy(alpha = 0.16f)
                    )
                ) {
                    Text(
                        text = angleDirectionLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (state.readiness.angleOk) EmeraldReady else Color.White,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 7.dp)
                    )
                }

                // Beat-Your-Best session pill
                state.sessionBestScore?.let { best ->
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = ElectricLime.copy(alpha = 0.18f),
                        border = BorderStroke(1.dp, ElectricLime.copy(alpha = 0.65f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(Icons.Rounded.EmojiEvents, contentDescription = "Session best score", tint = ElectricLime, modifier = Modifier.size(13.dp))
                            Text(
                                text = "$best",
                                style = MaterialTheme.typography.labelSmall,
                                color = ElectricLime,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                // Archetype Dropdown
                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterEnd) {
                    Surface(
                        onClick = { showArchetypeMenu = true },
                        shape = RoundedCornerShape(10.dp),
                        color = ElevatedControl.copy(alpha = 0.94f),
                        border = BorderStroke(1.dp, ElectricLime.copy(alpha = 0.65f)),
                        modifier = Modifier.testTag("director_archetype_dropdown")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text(
                                text = state.selectedArchetype?.label ?: "Shot Type",
                                style = MaterialTheme.typography.labelSmall,
                                color = ElectricLime,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            Icon(
                                Icons.Rounded.KeyboardArrowDown,
                                contentDescription = "Choose shot type",
                                tint = ElectricLime,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }

                    DropdownMenu(
                        expanded = showArchetypeMenu,
                        onDismissRequest = { showArchetypeMenu = false },
                        containerColor = GraphiteCard
                    ) {
                        state.activeVertical.subArchetypes.forEach { arch ->
                            val isSelected = state.selectedArchetype?.id == arch.id
                            DropdownMenuItem(
                                text = {
                                    Column {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text(
                                                text = "${arch.label} · ${arch.preferredAngle}",
                                                style = MaterialTheme.typography.labelLarge,
                                                color = if (isSelected) ElectricLime else Color.White
                                            )
                                            if (isSelected) {
                                                Icon(Icons.Rounded.Check, contentDescription = null, tint = ElectricLime, modifier = Modifier.size(16.dp))
                                            }
                                        }
                                        Text(
                                            text = arch.proTip,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 2
                                        )
                                    }
                                },
                                onClick = {
                                    onSelectArchetype(arch)
                                    showArchetypeMenu = false
                                    onPostMessage("${arch.label}: target ${arch.targetPitchDeg.toInt()}° · ${arch.proTip}")
                                }
                            )
                        }
                    }
                }
            }

            // Row 3: Scrollable dark glass pro control dock
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Obsidian.copy(alpha = 0.84f),
                border = BorderStroke(1.dp, SubtleHairline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 4.dp, vertical = 2.dp),
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ToolbarToggleItem(
                        icon = Icons.Rounded.Cameraswitch,
                        label = if (isFrontCamera) "Selfie" else "Flip",
                        active = isFrontCamera,
                        activeTint = ElectricLime,
                        contentDescription = "Switch front or rear camera",
                        testTag = "director_flip_camera_button",
                        onClick = {
                            isFrontCamera = !isFrontCamera
                            onPostMessage(if (isFrontCamera) "Selfie camera active" else "Rear camera active")
                        }
                    )
                    ToolbarToggleItem(
                        icon = Icons.Rounded.Timer,
                        label = if (timerOption.seconds == 0) "Timer" else timerOption.label,
                        active = timerOption.seconds > 0,
                        activeTint = HotCoral,
                        contentDescription = "Cycle selfie and long-shot timer",
                        testTag = "director_timer_toggle",
                        onClick = onCycleTimer
                    )
                    ToolbarToggleItem(
                        icon = Icons.Rounded.Layers,
                        label = "Ghost",
                        active = state.ghostOverlayBitmap != null,
                        activeTint = CyanPrism,
                        contentDescription = "Pick reference photo for Brand Match ghost overlay",
                        testTag = "director_ghost_button",
                        onClick = {
                            if (state.ghostOverlayBitmap != null) {
                                onClearGhost()
                                onPostMessage("Brand Match ghost cleared")
                            } else {
                                onPickGhostImage()
                            }
                        }
                    )
                    ToolbarToggleItem(
                        icon = Icons.Rounded.GridOn,
                        label = "Guide",
                        active = preferences.gridOverlayEnabled,
                        activeTint = ElectricLime,
                        contentDescription = "Toggle framing guide and tilt level",
                        testTag = "director_grid_toggle",
                        onClick = {
                            val next = !preferences.gridOverlayEnabled
                            onToggleGrid()
                            onPostMessage(if (next) "Guide On — Framing frame & tilt arrows" else "Guide Hidden")
                        }
                    )
                    ToolbarToggleItem(
                        icon = Icons.Rounded.Tune,
                        label = "Auto",
                        active = preferences.autoPilotEnabled,
                        activeTint = EmeraldReady,
                        contentDescription = "Toggle auto-pilot zoom and exposure tuning",
                        testTag = "director_autopilot_toggle",
                        onClick = {
                            val next = !preferences.autoPilotEnabled
                            onToggleAutoPilot()
                            onPostMessage(if (next) "Auto-Pilot On — Auto-tunes zoom & EV" else "Manual zoom & EV")
                        }
                    )
                    ToolbarToggleItem(
                        icon = Icons.Rounded.AutoMode,
                        label = "Snap",
                        active = preferences.autoCaptureEnabled,
                        activeTint = EmeraldReady,
                        contentDescription = "Toggle auto-capture on Green Lock",
                        testTag = "director_autocapture_toggle",
                        onClick = {
                            val next = !preferences.autoCaptureEnabled
                            onToggleAutoCapture()
                            onPostMessage(if (next) "Auto-Snap On — Captures on Green Lock" else "Auto-Snap Off")
                        }
                    )
                    ToolbarToggleItem(
                        icon = if (preferences.levelChimesEnabled) Icons.Rounded.VolumeUp else Icons.Rounded.VolumeOff,
                        label = "Chime",
                        active = preferences.levelChimesEnabled,
                        activeTint = CyanPrism,
                        contentDescription = "Toggle eyes-free leveling audio chimes",
                        testTag = "director_chime_toggle",
                        onClick = onToggleLevelChimes
                    )
                    ToolbarToggleItem(
                        icon = if (preferences.voiceCoachEnabled) Icons.Rounded.RecordVoiceOver else Icons.Rounded.VoiceOverOff,
                        label = "Voice",
                        active = preferences.voiceCoachEnabled,
                        activeTint = ElectricLime,
                        contentDescription = "Toggle spoken voice coaching",
                        testTag = "director_voice_toggle",
                        onClick = {
                            val next = !preferences.voiceCoachEnabled
                            onToggleVoice()
                            onPostMessage(if (next) "Voice Coach On — Spoken framing cues" else "Voice Coach Muted")
                        }
                    )
                }
            }

            // Row 4: Shot-List Autopilot Mission Strip (either live stepper or one-tap Start Pack)
            val activeMission = state.activeMission
            if (activeMission != null) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (state.missionCompleted) EmeraldReady.copy(alpha = 0.16f) else HotCoral.copy(alpha = 0.16f),
                    border = BorderStroke(
                        1.dp,
                        if (state.missionCompleted) EmeraldReady.copy(alpha = 0.7f) else HotCoral.copy(alpha = 0.7f)
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 12.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = if (state.missionCompleted) Icons.Rounded.Check else Icons.Rounded.PlaylistAddCheck,
                            contentDescription = null,
                            tint = if (state.missionCompleted) EmeraldReady else HotCoral,
                            modifier = Modifier.size(18.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            val stepText = if (state.missionCompleted) {
                                "${activeMission.title} complete!"
                            } else {
                                val step = activeMission.steps.getOrNull(state.missionStepIndex)
                                "PACK ${state.missionStepIndex + 1}/${activeMission.steps.size} · ${step?.title ?: ""}"
                            }
                            Text(
                                text = stepText,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            val hintText = if (state.missionCompleted) {
                                "Check your shots inside the Vault"
                            } else {
                                activeMission.steps.getOrNull(state.missionStepIndex)?.hint ?: ""
                            }
                            Text(
                                text = hintText,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.78f),
                                fontSize = 11.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        IconButton(
                            onClick = onStopMission,
                            modifier = Modifier.testTag("director_stop_mission_button")
                        ) {
                            Icon(
                                Icons.Rounded.Close,
                                contentDescription = "Exit Shot Pack",
                                tint = Color.White.copy(alpha = 0.8f),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Start
                ) {
                    Surface(
                        onClick = onStartMission,
                        shape = RoundedCornerShape(50),
                        color = Obsidian.copy(alpha = 0.78f),
                        border = BorderStroke(1.dp, HotCoral.copy(alpha = 0.7f)),
                        modifier = Modifier.testTag("director_start_mission_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(Icons.Rounded.PlaylistAddCheck, contentDescription = null, tint = HotCoral, modifier = Modifier.size(14.dp))
                            val packName = VerticalCatalog.missionFor(state.activeVertical.id)?.title ?: "Shot Pack"
                            Text(
                                text = "Start $packName",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }

        // Giant glowing center countdown ring for Selfie Timer or Green-Lock Auto-Snap
        val activeCountdown = state.timerCountdown ?: state.autoCaptureCountdown
        val isSelfieTimer = state.timerCountdown != null
        if (activeCountdown != null) {
            Surface(
                onClick = {
                    if (isSelfieTimer) {
                        timerJob?.cancel()
                        timerJob = null
                        onSetTimerCountdown(null)
                        onPostMessage("Timer cancelled")
                    }
                },
                shape = CircleShape,
                color = Obsidian.copy(alpha = 0.82f),
                border = BorderStroke(4.dp, if (isSelfieTimer) HotCoral else EmeraldReady),
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(116.dp)
                    .testTag("director_countdown_ring")
            ) {
                Column(
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "$activeCountdown",
                        style = MaterialTheme.typography.displayLarge,
                        color = if (isSelfieTimer) ElectricLime else EmeraldReady,
                        fontWeight = FontWeight.Bold
                    )
                    if (isSelfieTimer) {
                        Text(
                            text = "TAP TO CANCEL",
                            fontSize = 8.sp,
                            color = Color.White.copy(alpha = 0.72f),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // BOTTOM COACHING & SHUTTER HUD
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .padding(start = 14.dp, end = 14.dp, bottom = 14.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Brand Match Ghost Opacity Slider (visible only when a ghost overlay is active)
            AnimatedVisibility(
                visible = state.ghostOverlayBitmap != null,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Obsidian.copy(alpha = 0.9f),
                    border = BorderStroke(1.dp, CyanPrism.copy(alpha = 0.6f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 12.dp, end = 4.dp, top = 2.dp, bottom = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.Layers, contentDescription = null, tint = CyanPrism, modifier = Modifier.size(16.dp))
                        Text(
                            text = "${(state.ghostOverlayAlpha * 100).roundToInt()}%",
                            style = MaterialTheme.typography.labelSmall,
                            color = CyanPrism,
                            fontWeight = FontWeight.Bold
                        )
                        Slider(
                            value = state.ghostOverlayAlpha,
                            onValueChange = onSetGhostAlpha,
                            valueRange = 0.12f..0.75f,
                            colors = SliderDefaults.colors(
                                thumbColor = CyanPrism,
                                activeTrackColor = CyanPrism,
                                inactiveTrackColor = SubtleHairline
                            ),
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = onClearGhost,
                            modifier = Modifier.testTag("director_clear_ghost_button")
                        ) {
                            Icon(Icons.Rounded.Close, contentDescription = "Remove ghost overlay", tint = Color.White, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }

            // Surface real AI scan errors transparently
            state.scanError?.let { errMsg ->
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = HotCoral.copy(alpha = 0.96f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onClearScanError() }
                ) {
                    Text(
                        text = errMsg,
                        style = MaterialTheme.typography.bodySmall,
                        color = Obsidian,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }

            // Live prioritized single-sentence coaching pill
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = Obsidian.copy(alpha = 0.9f),
                border = BorderStroke(1.2.dp, statusColor.copy(alpha = 0.85f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (state.readiness.isGreenLock) "GREEN LOCK · READY" else state.selectedArchetype?.label?.uppercase() ?: "COACH",
                            style = MaterialTheme.typography.labelSmall,
                            color = statusColor,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = state.aiCoaching?.lightingStatus
                                ?: "Light ${state.telemetry.meanLuma.toInt()} · Glare ${"%.0f".format(state.telemetry.highlightClipPct)}%",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.72f)
                        )
                    }
                    Text(
                        text = state.readiness.primaryCue,
                        style = MaterialTheme.typography.titleSmall,
                        color = Color.White,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    state.readiness.secondaryWarning?.let { warn ->
                        Text(
                            text = warn,
                            style = MaterialTheme.typography.bodySmall,
                            color = HotCoral,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // Zoom pills + EV controls
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    CameraLensMode.entries.forEach { lens ->
                        val available = lens.ratio >= state.telemetry.minHardwareZoom - 0.1f &&
                            lens.ratio <= state.telemetry.maxHardwareZoom + 0.1f
                        if (available) {
                            val active = abs(state.telemetry.currentZoom - lens.ratio) < 0.35f
                            Surface(
                                onClick = {
                                    val clamped = lens.ratio.coerceIn(
                                        state.telemetry.minHardwareZoom,
                                        state.telemetry.maxHardwareZoom
                                    )
                                    camera?.cameraControl?.setZoomRatio(clamped)
                                    onZoomChanged(clamped)
                                },
                                shape = CircleShape,
                                color = if (active) ElectricLime else Obsidian.copy(alpha = 0.88f),
                                border = BorderStroke(
                                    1.dp,
                                    if (active) ElectricLime else SubtleHairline
                                )
                            ) {
                                Text(
                                    text = lens.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (active) Obsidian else Color.White,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 13.dp, vertical = 10.dp)
                                )
                            }
                        }
                    }
                }

                // EV quick steppers inside a single dark glass pill
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Obsidian.copy(alpha = 0.88f),
                    border = BorderStroke(1.dp, SubtleHairline)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 2.dp)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .clickable {
                                    val cam = camera ?: return@clickable
                                    val next = (state.telemetry.currentEvIndex - 1).coerceAtLeast(state.telemetry.minEvIndex)
                                    cam.cameraControl.setExposureCompensationIndex(next)
                                    onEvChanged(next)
                                }
                        ) {
                            Text("−", style = MaterialTheme.typography.titleMedium, color = Color.White)
                        }
                        Text(
                            text = "EV ${"%+.1f".format(state.telemetry.currentEvValue)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = ElectricLime,
                            fontWeight = FontWeight.Bold
                        )
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .clickable {
                                    val cam = camera ?: return@clickable
                                    val next = (state.telemetry.currentEvIndex + 1).coerceAtMost(state.telemetry.maxEvIndex)
                                    cam.cameraControl.setExposureCompensationIndex(next)
                                    onEvChanged(next)
                                }
                        ) {
                            Text("+", style = MaterialTheme.typography.titleMedium, color = Color.White)
                        }
                    }
                }
            }

            // Primary Capture Bar: AI Scan • Smart Shutter • Import Photo
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    onClick = {
                        val bmp = previewView.bitmap
                        if (bmp != null) {
                            onAnalyzeScene(bmp)
                        } else {
                            onPostMessage("Wait for viewfinder frame, then tap AI Scan.")
                        }
                    },
                    enabled = !state.isScanningScene,
                    shape = RoundedCornerShape(16.dp),
                    color = Obsidian.copy(alpha = 0.9f),
                    border = BorderStroke(1.dp, CyanPrism.copy(alpha = 0.75f)),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("director_scan_scene_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        if (state.isScanningScene) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp,
                                color = CyanPrism
                            )
                        } else {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = CyanPrism, modifier = Modifier.size(18.dp))
                        }
                        Text(
                            text = if (state.isScanningScene) "Scanning" else "AI Scan",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White
                        )
                    }
                }

                // Pro shutter with neon lime / emerald / coral timer ring
                val shutterRingColor = if (state.timerCountdown != null) HotCoral else statusColor
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(78.dp)
                        .clip(CircleShape)
                        .background(Obsidian.copy(alpha = 0.65f))
                        .border(4.dp, shutterRingColor, CircleShape)
                        .clickable(enabled = !state.isCapturingBurst) { triggerSmartCapture() }
                        .testTag("director_shutter_button")
                ) {
                    Box(
                        modifier = Modifier
                            .size(58.dp)
                            .clip(CircleShape)
                            .background(
                                when {
                                    state.timerCountdown != null -> HotCoral
                                    state.readiness.isGreenLock -> EmeraldReady
                                    else -> ElectricLime
                                }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (state.isCapturingBurst) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(24.dp),
                                strokeWidth = 2.5.dp,
                                color = Obsidian
                            )
                        } else {
                            Icon(
                                imageVector = if (state.timerCountdown != null) Icons.Rounded.Close else Icons.Rounded.CameraAlt,
                                contentDescription = if (state.timerCountdown != null) "Cancel timer" else "Capture burst and pick sharpest shot",
                                tint = Obsidian,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }
                }

                Surface(
                    onClick = onImportPhoto,
                    shape = RoundedCornerShape(16.dp),
                    color = Obsidian.copy(alpha = 0.9f),
                    border = BorderStroke(1.dp, SubtleHairline),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("director_import_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                        Text("Import", style = MaterialTheme.typography.labelLarge, color = Color.White)
                    }
                }
            }
        }
    }
}

@Composable
private fun ToolbarToggleItem(
    icon: ImageVector,
    label: String,
    active: Boolean,
    activeTint: Color,
    contentDescription: String,
    testTag: String,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 11.dp, vertical = 8.dp)
            .testTag(testTag)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = if (active) activeTint else Color.White.copy(alpha = 0.56f),
            modifier = Modifier.size(19.dp)
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = label,
            fontSize = 10.sp,
            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
            color = if (active) activeTint else Color.White.copy(alpha = 0.68f),
            maxLines = 1
        )
    }
}

@Composable
private fun CameraPermissionGate(
    onRequestCamera: () -> Unit,
    onImportInstead: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Obsidian)
            .padding(28.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(80.dp)
                .clip(CircleShape)
                .background(ElectricLime.copy(alpha = 0.14f))
                .border(1.5.dp, ElectricLime.copy(alpha = 0.65f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.CameraAlt,
                contentDescription = null,
                tint = ElectricLime,
                modifier = Modifier.size(36.dp)
            )
        }
        Spacer(Modifier.height(20.dp))
        Text(
            text = stringResource(R.string.director_camera_permission_title),
            style = MaterialTheme.typography.headlineMedium,
            color = Color.White,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(10.dp))
        Text(
            text = stringResource(R.string.director_camera_permission_body),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(24.dp))
        Button(
            onClick = onRequestCamera,
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = ElectricLime, contentColor = Obsidian),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("grant_camera_permission_button")
        ) {
            Text(stringResource(R.string.director_grant_camera), style = MaterialTheme.typography.labelLarge)
        }
        Spacer(Modifier.height(12.dp))
        OutlinedButton(
            onClick = onImportInstead,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("permission_fallback_import_button")
        ) {
            Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text(stringResource(R.string.director_import_fallback))
        }
    }
}

private suspend fun takeBitmapSnapshot(
    imageCapture: ImageCapture,
    executor: java.util.concurrent.Executor,
    mirrorHorizontally: Boolean
): Bitmap? = suspendCancellableCoroutine { cont ->
    imageCapture.takePicture(
        executor,
        object : ImageCapture.OnImageCapturedCallback() {
            override fun onCaptureSuccess(image: ImageProxy) {
                val bmp = imageProxyToBitmap(image, mirrorHorizontally)
                image.close()
                if (cont.isActive) cont.resume(bmp)
            }

            override fun onError(exception: ImageCaptureException) {
                if (cont.isActive) cont.resume(null)
            }
        }
    )
}

private fun imageProxyToBitmap(image: ImageProxy, mirrorHorizontally: Boolean): Bitmap? {
    return try {
        val buffer = image.planes[0].buffer
        val bytes = ByteArray(buffer.remaining())
        buffer.get(bytes)
        val raw = BitmapFactory.decodeByteArray(bytes, 0, bytes.size) ?: return null
        val rotation = image.imageInfo.rotationDegrees.toFloat()
        if (rotation != 0f || mirrorHorizontally) {
            val matrix = Matrix().apply {
                if (rotation != 0f) postRotate(rotation)
                if (mirrorHorizontally) postScale(-1f, 1f)
            }
            Bitmap.createBitmap(raw, 0, 0, raw.width, raw.height, matrix, true)
        } else {
            raw
        }
    } catch (_: Exception) {
        null
    }
}
