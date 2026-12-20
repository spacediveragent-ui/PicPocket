package com.example.ui.director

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
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material.icons.rounded.FlashOff
import androidx.compose.material.icons.rounded.GridOn
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.VoiceOverOff
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.R
import com.example.data.local.StudioPreferencesState
import com.example.data.media.ImagePipeline
import com.example.domain.CameraLensMode
import com.example.domain.DirectorEngine
import com.example.domain.FlashPolicy
import com.example.domain.VerticalBlueprint
import com.example.domain.VerticalCatalog
import com.example.hardware.FrameQualityAnalyzer
import com.example.hardware.VoiceCoach
import com.example.ui.components.VerticalViewfinderOverlay
import com.example.ui.state.DirectorUiState
import com.example.ui.theme.AmberLock
import com.example.ui.theme.CoralAlert
import com.example.ui.theme.ElevatedControl
import com.example.ui.theme.EmeraldReady
import com.example.ui.theme.GraphiteCard
import com.example.ui.theme.Obsidian
import com.example.ui.theme.SubtleHairline
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import kotlin.coroutines.resume
import kotlin.math.roundToInt

@Composable
fun DirectorScreen(
    state: DirectorUiState,
    preferences: StudioPreferencesState,
    onSelectVertical: (VerticalBlueprint) -> Unit,
    onSelectArchetype: (com.example.domain.SubArchetypeRule) -> Unit,
    onMetricsUpdate: (com.example.hardware.FrameMetrics) -> Unit,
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
    onToggleVoice: () -> Unit,
    onToggleAutoPilot: () -> Unit,
    onToggleAutoCapture: () -> Unit,
    onToggleGrid: () -> Unit,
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
    DisposableEffect(Unit) {
        onDispose { voiceCoach.shutdown() }
    }

    LaunchedEffect(state.readiness.primaryCue, preferences.voiceCoachEnabled) {
        if (preferences.voiceCoachEnabled && hasCameraPermission) {
            voiceCoach.speak(state.readiness.primaryCue)
        }
    }

    LaunchedEffect(state.readiness.isGreenLock) {
        if (state.readiness.isGreenLock) {
            view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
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
    val previewView = remember { PreviewView(context) }
    val analyzerExecutor = remember { Executors.newSingleThreadExecutor() }

    DisposableEffect(Unit) {
        onDispose { analyzerExecutor.shutdown() }
    }

    // Bind CameraX lifecycle safely
    DisposableEffect(lifecycleOwner) {
        val providerFuture = ProcessCameraProvider.getInstance(context)
        val listener = Runnable {
            try {
                val provider = providerFuture.get()
                val preview = Preview.Builder().build().also {
                    it.setSurfaceProvider(previewView.surfaceProvider)
                }
                val capture = ImageCapture.Builder()
                    .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                    .build()
                val analysis = ImageAnalysis.Builder()
                    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                    .build()
                    .also {
                        it.setAnalyzer(analyzerExecutor, FrameQualityAnalyzer(onMetricsUpdate))
                    }

                provider.unbindAll()
                val boundCamera = provider.bindToLifecycle(
                    lifecycleOwner,
                    CameraSelector.DEFAULT_BACK_CAMERA,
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
                // Default flash discipline per active blueprint
                capture.flashMode = when (state.activeVertical.flashPolicy) {
                    FlashPolicy.FORCE_OFF -> ImageCapture.FLASH_MODE_OFF
                    FlashPolicy.AUTO_BALANCED -> ImageCapture.FLASH_MODE_AUTO
                    FlashPolicy.TORCH_ALLOWED -> ImageCapture.FLASH_MODE_AUTO
                }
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

    // Apply flash policy whenever vertical changes
    LaunchedEffect(state.activeVertical.flashPolicy, imageCapture) {
        imageCapture?.flashMode = when (state.activeVertical.flashPolicy) {
            FlashPolicy.FORCE_OFF -> ImageCapture.FLASH_MODE_OFF
            FlashPolicy.AUTO_BALANCED -> ImageCapture.FLASH_MODE_AUTO
            FlashPolicy.TORCH_ALLOWED -> ImageCapture.FLASH_MODE_AUTO
        }
    }

    // Apply Auto-Pilot hardware commands from blueprint selection or AI Scene Scan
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
    val triggerSmartCapture: () -> Unit = {
        val cap = imageCapture
        if (cap == null || state.isCapturingBurst) {
            if (cap == null) onPostMessage("Camera isn't ready yet — try Import Photo.")
        } else {
            scope.launch {
                onSetBurstCapturing(true)
                if (preferences.voiceCoachEnabled) voiceCoach.speak("Capturing", force = true)
                val frames = mutableListOf<Bitmap>()
                repeat(2) {
                    val bmp = takeBitmapSnapshot(cap, ContextCompat.getMainExecutor(context))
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

    // Optional Green-Lock auto-capture countdown
    LaunchedEffect(
        preferences.autoCaptureEnabled,
        state.readiness.isGreenLock,
        state.isCapturingBurst,
        state.isScanningScene
    ) {
        if (preferences.autoCaptureEnabled &&
            state.readiness.isGreenLock &&
            !state.isCapturingBurst &&
            !state.isScanningScene &&
            imageCapture != null
        ) {
            onSetAutoCountdown(2)
            delay(750L)
            onSetAutoCountdown(1)
            delay(750L)
            onSetAutoCountdown(null)
            triggerSmartCapture()
        } else {
            onSetAutoCountdown(null)
        }
    }

    val statusColor by animateColorAsState(
        targetValue = if (state.readiness.isGreenLock) EmeraldReady else AmberLock,
        label = "lockStatusColor"
    )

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
                        val action = FocusMeteringAction.Builder(point, FocusMeteringAction.FLAG_AF or FocusMeteringAction.FLAG_AE)
                            .setAutoCancelDuration(3, TimeUnit.SECONDS)
                            .build()
                        cam.cameraControl.startFocusAndMetering(action)
                        onFocusLocked(true)
                        onPostMessage("Focus & exposure metered on tap")
                    }
                }
        )

        if (cameraError != null) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = GraphiteCard.copy(alpha = 0.94f),
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(24.dp)
                    .border(1.dp, SubtleHairline, RoundedCornerShape(18.dp))
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(Icons.Rounded.Warning, contentDescription = null, tint = AmberLock, modifier = Modifier.size(32.dp))
                    Text(cameraError ?: "", style = MaterialTheme.typography.bodyMedium, color = Color.White, textAlign = TextAlign.Center)
                    Button(
                        onClick = onImportPhoto,
                        colors = ButtonDefaults.buttonColors(containerColor = AmberLock, contentColor = Obsidian)
                    ) {
                        Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Import Photo")
                    }
                }
            }
        }

        // Ghost framing overlay + IMU bullseye reticle
        if (preferences.gridOverlayEnabled) {
            VerticalViewfinderOverlay(
                guideType = state.activeVertical.overlayGuideType,
                readiness = state.readiness,
                modifier = Modifier.fillMaxSize()
            )
        }

        // Top & Bottom contrast scrims
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(170.dp)
                .align(Alignment.TopCenter)
                .background(Brush.verticalGradient(listOf(Obsidian.copy(alpha = 0.86f), Color.Transparent)))
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(270.dp)
                .align(Alignment.BottomCenter)
                .background(Brush.verticalGradient(listOf(Color.Transparent, Obsidian.copy(alpha = 0.95f))))
        )

        // TOP HUD
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .padding(top = 10.dp, start = 12.dp, end = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Vertical agent quick switcher
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                VerticalCatalog.activeVerticals.forEach { vert ->
                    val selected = vert.id == state.activeVertical.id
                    Surface(
                        onClick = { onSelectVertical(vert) },
                        shape = RoundedCornerShape(50),
                        color = if (selected) AmberLock else Obsidian.copy(alpha = 0.7f),
                        modifier = Modifier
                            .border(
                                1.dp,
                                if (selected) AmberLock else Color.White.copy(alpha = 0.2f),
                                RoundedCornerShape(50)
                            )
                            .testTag("director_vertical_${vert.id}")
                    ) {
                        Text(
                            text = vert.shortTitle,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (selected) Obsidian else Color.White,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                        )
                    }
                }
            }

            // Hardware policy & studio toggles row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Obsidian.copy(alpha = 0.72f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Rounded.FlashOff, contentDescription = null, tint = AmberLock, modifier = Modifier.size(14.dp))
                            Text(
                                text = state.activeVertical.flashPolicy.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Obsidian.copy(alpha = 0.72f)
                    ) {
                        Text(
                            text = "${state.telemetry.pitchDeg.toInt()}° / ${state.readiness.targetAngle.targetPitchDeg.toInt()}°",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (state.readiness.angleOk) EmeraldReady else Color.White,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    IconButton(
                        onClick = onToggleGrid,
                        modifier = Modifier.testTag("director_grid_toggle")
                    ) {
                        Icon(
                            Icons.Rounded.GridOn,
                            contentDescription = "Toggle framing guide",
                            tint = if (preferences.gridOverlayEnabled) AmberLock else Color.White.copy(alpha = 0.6f),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(
                        onClick = onToggleAutoPilot,
                        modifier = Modifier.testTag("director_autopilot_toggle")
                    ) {
                        Icon(
                            Icons.Rounded.Tune,
                            contentDescription = "Toggle auto-pilot camera tuning",
                            tint = if (preferences.autoPilotEnabled) EmeraldReady else Color.White.copy(alpha = 0.6f),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(
                        onClick = onToggleAutoCapture,
                        modifier = Modifier.testTag("director_autocapture_toggle")
                    ) {
                        Icon(
                            Icons.Rounded.AutoMode,
                            contentDescription = "Toggle Green Lock auto-capture",
                            tint = if (preferences.autoCaptureEnabled) EmeraldReady else Color.White.copy(alpha = 0.6f),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(
                        onClick = onToggleVoice,
                        modifier = Modifier.testTag("director_voice_toggle")
                    ) {
                        Icon(
                            if (preferences.voiceCoachEnabled) Icons.Rounded.RecordVoiceOver else Icons.Rounded.VoiceOverOff,
                            contentDescription = "Toggle voice coaching",
                            tint = if (preferences.voiceCoachEnabled) AmberLock else Color.White.copy(alpha = 0.6f),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            // Archetype selector strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                state.activeVertical.subArchetypes.forEach { arch ->
                    val selected = state.selectedArchetype?.id == arch.id
                    Surface(
                        onClick = { onSelectArchetype(arch) },
                        shape = RoundedCornerShape(8.dp),
                        color = if (selected) ElevatedControl.copy(alpha = 0.94f) else Obsidian.copy(alpha = 0.62f),
                        modifier = Modifier.border(
                            1.dp,
                            if (selected) AmberLock.copy(alpha = 0.7f) else Color.White.copy(alpha = 0.14f),
                            RoundedCornerShape(8.dp)
                        )
                    ) {
                        Text(
                            text = "${arch.label} • ${arch.targetPitchDeg.toInt()}°",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (selected) AmberLock else Color.White.copy(alpha = 0.85f),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }

        // Countdown badge in center when Green-Lock auto-capture fires
        state.autoCaptureCountdown?.let { sec ->
            Surface(
                shape = CircleShape,
                color = EmeraldReady.copy(alpha = 0.92f),
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(74.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "$sec",
                        style = MaterialTheme.typography.displayMedium,
                        color = Obsidian
                    )
                }
            }
        }

        // BOTTOM COACHING & SHUTTER HUD
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .padding(start = 14.dp, end = 14.dp, bottom = 92.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Surface real AI scan errors transparently
            state.scanError?.let { errMsg ->
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = CoralAlert.copy(alpha = 0.92f),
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
                shape = RoundedCornerShape(16.dp),
                color = Obsidian.copy(alpha = 0.82f),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, statusColor.copy(alpha = 0.75f), RoundedCornerShape(16.dp))
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (state.readiness.isGreenLock) "GREEN LOCK" else state.selectedArchetype?.label?.uppercase() ?: "COACH",
                            style = MaterialTheme.typography.labelSmall,
                            color = statusColor
                        )
                        Text(
                            text = state.aiCoaching?.lightingStatus
                                ?: "Luma ${state.telemetry.meanLuma.toInt()} • Clip ${"%.0f".format(state.telemetry.highlightClipPct)}%",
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
                            color = AmberLock.copy(alpha = 0.92f),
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
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    CameraLensMode.entries.forEach { lens ->
                        val available = lens.ratio >= state.telemetry.minHardwareZoom - 0.1f &&
                            lens.ratio <= state.telemetry.maxHardwareZoom + 0.1f
                        if (available) {
                            val active = kotlin.math.abs(state.telemetry.currentZoom - lens.ratio) < 0.35f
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
                                color = if (active) AmberLock else Obsidian.copy(alpha = 0.72f),
                                modifier = Modifier.border(1.dp, Color.White.copy(alpha = 0.2f), CircleShape)
                            ) {
                                Text(
                                    text = lens.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (active) Obsidian else Color.White,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                                )
                            }
                        }
                    }
                }

                // EV quick steppers
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Surface(
                        onClick = {
                            val cam = camera ?: return@Surface
                            val next = (state.telemetry.currentEvIndex - 1).coerceAtLeast(state.telemetry.minEvIndex)
                            cam.cameraControl.setExposureCompensationIndex(next)
                            onEvChanged(next)
                        },
                        shape = CircleShape,
                        color = Obsidian.copy(alpha = 0.72f)
                    ) {
                        Text(
                            text = "−",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                    Text(
                        text = "EV ${"%+.1f".format(state.telemetry.currentEvValue)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )
                    Surface(
                        onClick = {
                            val cam = camera ?: return@Surface
                            val next = (state.telemetry.currentEvIndex + 1).coerceAtMost(state.telemetry.maxEvIndex)
                            cam.cameraControl.setExposureCompensationIndex(next)
                            onEvChanged(next)
                        },
                        shape = CircleShape,
                        color = Obsidian.copy(alpha = 0.72f)
                    ) {
                        Text(
                            text = "+",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }
            }

            // Primary Capture Bar: Scan Scene (AI) • Smart Shutter • Import Photo
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = {
                        val bmp = previewView.bitmap
                        if (bmp != null) {
                            onAnalyzeScene(bmp)
                        } else {
                            onPostMessage("Wait for viewfinder frame, then tap Scan Scene.")
                        }
                    },
                    enabled = !state.isScanningScene,
                    shape = RoundedCornerShape(16.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("director_scan_scene_button")
                ) {
                    if (state.isScanningScene) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = AmberLock
                        )
                    } else {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                    }
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (state.isScanningScene) "Scanning" else stringResource(R.string.director_scan_scene),
                        style = MaterialTheme.typography.labelMedium
                    )
                }

                // Pro shutter with Green-Lock outer ring
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(76.dp)
                        .clip(CircleShape)
                        .border(4.dp, statusColor, CircleShape)
                        .clickable(enabled = !state.isCapturingBurst) { triggerSmartCapture() }
                        .testTag("director_shutter_button")
                ) {
                    Box(
                        modifier = Modifier
                            .size(58.dp)
                            .clip(CircleShape)
                            .background(if (state.readiness.isGreenLock) EmeraldReady else Color.White),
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
                                imageVector = Icons.Rounded.CameraAlt,
                                contentDescription = "Capture burst and pick sharpest shot",
                                tint = Obsidian,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }
                }

                OutlinedButton(
                    onClick = onImportPhoto,
                    shape = RoundedCornerShape(16.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("director_import_button")
                ) {
                    Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Import", style = MaterialTheme.typography.labelMedium)
                }
            }
        }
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
                .size(76.dp)
                .clip(CircleShape)
                .background(AmberLock.copy(alpha = 0.14f))
                .border(1.dp, AmberLock.copy(alpha = 0.5f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.CameraAlt,
                contentDescription = null,
                tint = AmberLock,
                modifier = Modifier.size(34.dp)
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
            colors = ButtonDefaults.buttonColors(containerColor = AmberLock, contentColor = Obsidian),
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
    executor: java.util.concurrent.Executor
): Bitmap? = suspendCancellableCoroutine { cont ->
    imageCapture.takePicture(
        executor,
        object : ImageCapture.OnImageCapturedCallback() {
            override fun onCaptureSuccess(image: ImageProxy) {
                val bmp = imageProxyToBitmap(image)
                image.close()
                if (cont.isActive) cont.resume(bmp)
            }

            override fun onError(exception: ImageCaptureException) {
                if (cont.isActive) cont.resume(null)
            }
        }
    )
}

private fun imageProxyToBitmap(image: ImageProxy): Bitmap? {
    return try {
        val buffer = image.planes[0].buffer
        val bytes = ByteArray(buffer.remaining())
        buffer.get(bytes)
        val raw = BitmapFactory.decodeByteArray(bytes, 0, bytes.size) ?: return null
        val rotation = image.imageInfo.rotationDegrees.toFloat()
        if (rotation != 0f) {
            val matrix = Matrix().apply { postRotate(rotation) }
            Bitmap.createBitmap(raw, 0, 0, raw.width, raw.height, matrix, true)
        } else {
            raw
        }
    } catch (_: Exception) {
        null
    }
}
