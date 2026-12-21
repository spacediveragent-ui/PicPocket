package com.picpocket.app

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.picpocket.app.core.security.configureAppCheck
import com.picpocket.app.domain.VerticalBlueprint
import com.picpocket.app.ui.audit.AuditExportOverlay
import com.picpocket.app.ui.director.DirectorScreen
import com.picpocket.app.ui.gallery.GalleryScreen
import com.picpocket.app.ui.home.HomeScreen
import com.picpocket.app.ui.roadmap.RoadmapScreen
import com.picpocket.app.ui.settings.SettingsScreen
import com.picpocket.app.ui.state.AuditUiState
import com.picpocket.app.ui.state.PicPocketViewModel
import com.picpocket.app.ui.theme.ElectricLime
import com.picpocket.app.ui.theme.ElectricLimeDim
import com.picpocket.app.ui.theme.Obsidian
import com.picpocket.app.ui.theme.PicPocketTheme
import com.picpocket.app.ui.theme.StudioSlate
import com.picpocket.app.ui.theme.SubtleHairline

private object Routes {
    const val STUDIO = "studio"
    const val DIRECTOR = "director"
    const val GALLERY = "gallery"
    const val ROADMAP = "roadmap"
    const val SETTINGS = "settings"
}

private data class NavDestination(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val TopDestinations = listOf(
    NavDestination(Routes.STUDIO, "Home", Icons.Rounded.AutoAwesome, Icons.Outlined.AutoAwesome),
    NavDestination(Routes.DIRECTOR, "Director", Icons.Rounded.CameraAlt, Icons.Outlined.CameraAlt),
    NavDestination(Routes.GALLERY, "Gallery", Icons.Rounded.PhotoLibrary, Icons.Outlined.PhotoLibrary),
    NavDestination(Routes.SETTINGS, "Settings", Icons.Rounded.Settings, Icons.Outlined.Settings)
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure Firebase App Check with launch intent BEFORE Compose UI, ViewModels, or Firebase calls.
        configureAppCheck(this, intent)

        enableEdgeToEdge()

        setContent {
            PicPocketTheme {
                PicPocketApp()
            }
        }
    }
}

@Composable
private fun PicPocketApp(
    viewModel: PicPocketViewModel = viewModel()
) {
    val context = LocalContext.current
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: Routes.STUDIO

    val directorState by viewModel.directorState.collectAsStateWithLifecycle()
    val auditState by viewModel.auditState.collectAsStateWithLifecycle()
    val listingKitState by viewModel.listingKitState.collectAsStateWithLifecycle()
    val preferences by viewModel.preferences.collectAsStateWithLifecycle()
    val savedShots by viewModel.savedShots.collectAsStateWithLifecycle()
    val galleryFilter by viewModel.galleryFilter.collectAsStateWithLifecycle()
    val roadmapFilter by viewModel.roadmapFilter.collectAsStateWithLifecycle()
    val snackbarMessage by viewModel.snackbarMessage.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(snackbarMessage) {
        snackbarMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearMessage()
        }
    }

    var importTargetVertical by remember { mutableStateOf<VerticalBlueprint?>(null) }
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        val vertical = importTargetVertical ?: directorState.activeVertical
        if (uri != null) {
            viewModel.auditImportedUri(uri, vertical)
        }
        importTargetVertical = null
    }

    val ghostPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            viewModel.setGhostOverlayFromUri(uri)
        }
    }

    val launchImport: (VerticalBlueprint) -> Unit = { vertical ->
        importTargetVertical = vertical
        photoPickerLauncher.launch(
            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
        )
    }

    val launchGhostPicker: () -> Unit = {
        ghostPickerLauncher.launch(
            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
        )
    }

    val navigateToTab: (String) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(navController.graph.startDestinationId) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(Obsidian)
    ) {
        val useRail = maxWidth >= 700.dp

        Row(modifier = Modifier.fillMaxSize()) {
            if (useRail && auditState is AuditUiState.Hidden) {
                NavigationRail(
                    containerColor = StudioSlate,
                    modifier = Modifier.windowInsetsPadding(WindowInsets.safeDrawing)
                ) {
                    TopDestinations.forEach { dest ->
                        val selected = currentRoute == dest.route
                        NavigationRailItem(
                            selected = selected,
                            onClick = { navigateToTab(dest.route) },
                            icon = {
                                Icon(
                                    imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                    contentDescription = dest.label
                                )
                            },
                            label = { Text(dest.label, style = MaterialTheme.typography.labelSmall) },
                            colors = NavigationRailItemDefaults.colors(
                                selectedIconColor = ElectricLime,
                                selectedTextColor = ElectricLime,
                                indicatorColor = ElectricLimeDim,
                                unselectedIconColor = Color.White.copy(alpha = 0.56f),
                                unselectedTextColor = Color.White.copy(alpha = 0.56f)
                            ),
                            modifier = Modifier.testTag("nav_rail_${dest.route}")
                        )
                    }
                }
            }

            Scaffold(
                containerColor = Obsidian,
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                bottomBar = {
                    if (!useRail && auditState is AuditUiState.Hidden) {
                        Box(modifier = Modifier.fillMaxWidth()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(1.dp)
                                    .background(SubtleHairline.copy(alpha = 0.65f))
                            )
                            NavigationBar(
                                containerColor = Obsidian.copy(alpha = 0.96f),
                                tonalElevation = 0.dp
                            ) {
                                TopDestinations.forEach { dest ->
                                    val selected = currentRoute == dest.route
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { navigateToTab(dest.route) },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                                contentDescription = dest.label
                                            )
                                        },
                                        label = { Text(dest.label, style = MaterialTheme.typography.labelSmall) },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = ElectricLime,
                                            selectedTextColor = ElectricLime,
                                            indicatorColor = ElectricLimeDim,
                                            unselectedIconColor = Color.White.copy(alpha = 0.54f),
                                            unselectedTextColor = Color.White.copy(alpha = 0.54f)
                                        ),
                                        modifier = Modifier.testTag("nav_bar_${dest.route}")
                                    )
                                }
                            }
                        }
                    }
                },
                modifier = Modifier.weight(1f)
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    NavHost(
                        navController = navController,
                        startDestination = Routes.STUDIO
                    ) {
                        composable(Routes.STUDIO) {
                            HomeScreen(
                                activeVertical = directorState.activeVertical,
                                onSelectVertical = viewModel::selectVertical,
                                onStartShooting = { navigateToTab(Routes.DIRECTOR) },
                                onImportPhoto = { launchImport(directorState.activeVertical) }
                            )
                        }
                        composable(Routes.DIRECTOR) {
                            DirectorScreen(
                                state = directorState,
                                preferences = preferences,
                                onSelectVertical = viewModel::selectVertical,
                                onSelectArchetype = viewModel::selectArchetype,
                                onMetricsUpdate = viewModel::updateFrameMetrics,
                                onHardwareBounds = viewModel::updateCameraHardwareBounds,
                                onZoomChanged = viewModel::updateCurrentZoom,
                                onEvChanged = viewModel::updateCurrentEvIndex,
                                onFocusLocked = viewModel::updateFocusLocked,
                                onConsumeHardwareCommand = viewModel::consumeHardwareCommand,
                                onAnalyzeScene = viewModel::analyzeLiveFrame,
                                onClearScanError = viewModel::clearScanError,
                                onCaptureResult = { bitmap ->
                                    viewModel.auditCapturedBitmap(bitmap, directorState.activeVertical, isImported = false)
                                },
                                onSetBurstCapturing = viewModel::setBurstCapturing,
                                onSetAutoCountdown = viewModel::setAutoCaptureCountdown,
                                onSetTimerCountdown = viewModel::setTimerCountdown,
                                onCycleTimer = viewModel::cycleTimerSeconds,
                                onToggleVoice = viewModel::toggleVoiceCoach,
                                onToggleAutoPilot = viewModel::toggleAutoPilot,
                                onToggleAutoCapture = viewModel::toggleAutoCapture,
                                onToggleGrid = viewModel::toggleGridOverlay,
                                onToggleLevelChimes = viewModel::toggleLevelChimes,
                                onStartMission = { viewModel.startMission(directorState.activeVertical) },
                                onStopMission = viewModel::stopMission,
                                onPickGhostImage = launchGhostPicker,
                                onSetGhostAlpha = viewModel::setGhostOverlayAlpha,
                                onClearGhost = viewModel::clearGhostOverlay,
                                onImportPhoto = { launchImport(directorState.activeVertical) },
                                onPostMessage = viewModel::postMessage
                            )
                        }
                        composable(Routes.GALLERY) {
                            GalleryScreen(
                                records = savedShots,
                                activeFilterId = galleryFilter,
                                onSelectFilter = viewModel::setGalleryFilter,
                                onOpenRecord = viewModel::openSavedRecord,
                                onUseAsGhost = { record ->
                                    viewModel.setGhostOverlayFromPath(record.imagePath)
                                    navigateToTab(Routes.DIRECTOR)
                                },
                                onDeleteRecord = viewModel::deleteSavedRecord,
                                onLaunchDirector = { navigateToTab(Routes.DIRECTOR) }
                            )
                        }
                        composable(Routes.ROADMAP) {
                            RoadmapScreen(
                                selectedCategory = roadmapFilter,
                                votedIds = preferences.roadmapVotes,
                                onSelectCategory = viewModel::setRoadmapFilter,
                                onToggleVote = viewModel::toggleRoadmapVote
                            )
                        }
                        composable(Routes.SETTINGS) {
                            SettingsScreen(
                                preferences = preferences,
                                onToggleAutoPilot = viewModel::toggleAutoPilot,
                                onToggleAutoCapture = viewModel::toggleAutoCapture,
                                onToggleGrid = viewModel::toggleGridOverlay,
                                onToggleVoice = viewModel::toggleVoiceCoach,
                                onToggleLevelChimes = viewModel::toggleLevelChimes,
                                onCycleTimer = viewModel::cycleTimerSeconds,
                                onToggleCloudConsent = viewModel::toggleCloudConsent,
                                onOpenRoadmap = { navController.navigate(Routes.ROADMAP) }
                            )
                        }
                    }
                }
            }
        }

        // Full-screen post-shot & import audit overlay
        if (auditState !is AuditUiState.Hidden) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Obsidian)
                    .windowInsetsPadding(WindowInsets.safeDrawing)
            ) {
                AuditExportOverlay(
                    state = auditState,
                    listingKitState = listingKitState,
                    onDismiss = viewModel::dismissAudit,
                    onRetry = viewModel::retryAudit,
                    onSelectPreset = viewModel::selectAuditCropPreset,
                    onTogglePolish = viewModel::toggleAuditPolish,
                    onSaveToLog = viewModel::saveCurrentAuditToLog,
                    onExportGallery = viewModel::exportCurrentCrop,
                    onUseAsGhost = {
                        viewModel.useBitmapAsGhostFromAudit()
                        navigateToTab(Routes.DIRECTOR)
                    },
                    onGenerateListingKit = viewModel::generateListingKit,
                    onShare = {
                        viewModel.buildShareUri { uri ->
                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "image/jpeg"
                                putExtra(Intent.EXTRA_STREAM, uri)
                                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                            }
                            context.startActivity(Intent.createChooser(shareIntent, "Share PicPocket export"))
                        }
                    }
                )
            }
        }
    }
}
