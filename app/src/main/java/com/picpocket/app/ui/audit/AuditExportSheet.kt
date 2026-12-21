package com.picpocket.app.ui.audit

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.BookmarkAdded
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.TipsAndUpdates
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.picpocket.app.domain.ExportCropPreset
import com.picpocket.app.domain.ListingKitResult
import com.picpocket.app.ui.state.AuditUiState
import com.picpocket.app.ui.state.ListingKitUiState
import com.picpocket.app.ui.theme.CyanPrism
import com.picpocket.app.ui.theme.CyanPrismDim
import com.picpocket.app.ui.theme.ElectricLime
import com.picpocket.app.ui.theme.ElevatedControl
import com.picpocket.app.ui.theme.EmeraldContainer
import com.picpocket.app.ui.theme.EmeraldReady
import com.picpocket.app.ui.theme.GraphiteCard
import com.picpocket.app.ui.theme.HotCoral
import com.picpocket.app.ui.theme.Obsidian
import com.picpocket.app.ui.theme.SubtleHairline

@Composable
fun AuditExportOverlay(
    state: AuditUiState,
    listingKitState: ListingKitUiState,
    onDismiss: () -> Unit,
    onRetry: () -> Unit,
    onSelectPreset: (ExportCropPreset) -> Unit,
    onTogglePolish: () -> Unit,
    onSaveToLog: () -> Unit,
    onExportGallery: () -> Unit,
    onShare: () -> Unit,
    onUseAsGhost: () -> Unit,
    onGenerateListingKit: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (state is AuditUiState.Hidden) return

    BackHandler { onDismiss() }

    Surface(
        modifier = modifier.fillMaxSize(),
        color = Obsidian
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val title = when (state) {
                    is AuditUiState.Loading -> "${state.vertical.shortTitle} Audit"
                    is AuditUiState.Ready -> "${state.vertical.shortTitle} Scorecard"
                    is AuditUiState.Error -> "${state.vertical.shortTitle} Audit"
                    AuditUiState.Hidden -> ""
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White,
                    modifier = Modifier.padding(start = 10.dp)
                )
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("audit_close_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Close audit",
                        tint = Color.White
                    )
                }
            }

            when (state) {
                is AuditUiState.Loading -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(20.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = GraphiteCard,
                            border = BorderStroke(1.dp, SubtleHairline),
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(4f / 3f)
                        ) {
                            Box(modifier = Modifier.fillMaxSize()) {
                                Image(
                                    bitmap = state.previewBitmap.asImageBitmap(),
                                    contentDescription = "Photo being analyzed",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(Obsidian.copy(alpha = 0.58f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    CircularProgressIndicator(color = ElectricLime, strokeWidth = 3.dp)
                                }
                            }
                        }
                        Text(
                            text = "Scoring like a pro ${state.vertical.shortTitle.lowercase()} photographer…",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "Checking ${state.vertical.auditCriteria.joinToString(" • ")}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                is AuditUiState.Error -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Image(
                            bitmap = state.previewBitmap.asImageBitmap(),
                            contentDescription = "Captured photo",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(4f / 3f)
                                .clip(RoundedCornerShape(20.dp))
                        )
                        Spacer(Modifier.height(20.dp))
                        Text(
                            text = state.message,
                            style = MaterialTheme.typography.bodyLarge,
                            color = HotCoral,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(18.dp))
                        Button(
                            onClick = onRetry,
                            colors = ButtonDefaults.buttonColors(containerColor = ElectricLime, contentColor = Obsidian),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("audit_retry_button")
                        ) {
                            Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Retry AI Audit")
                        }
                    }
                }

                is AuditUiState.Ready -> {
                    val activeBitmap = if (state.polishEnabled) state.polishedBitmap else state.originalBitmap
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(start = 16.dp, end = 16.dp, bottom = 36.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        // Live aspect-ratio cropped preview
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = GraphiteCard,
                            border = BorderStroke(1.dp, SubtleHairline),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                val clampedRatio = (state.selectedPreset.aspectWidth / state.selectedPreset.aspectHeight)
                                    .coerceIn(0.65f, 1.85f)
                                Image(
                                    bitmap = activeBitmap.asImageBitmap(),
                                    contentDescription = "Audited photograph preview",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .aspectRatio(clampedRatio)
                                )
                                Surface(
                                    onClick = onTogglePolish,
                                    shape = RoundedCornerShape(50),
                                    color = Obsidian.copy(alpha = 0.86f),
                                    border = BorderStroke(
                                        1.dp,
                                        if (state.polishEnabled) ElectricLime else Color.White.copy(alpha = 0.25f)
                                    ),
                                    modifier = Modifier
                                        .align(Alignment.BottomEnd)
                                        .padding(10.dp)
                                        .testTag("audit_polish_toggle")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        Icon(
                                            Icons.Rounded.AutoFixHigh,
                                            contentDescription = null,
                                            tint = if (state.polishEnabled) ElectricLime else Color.White,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = if (state.polishEnabled) "Pro Tune ON" else "Original",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.White
                                        )
                                    }
                                }
                            }
                        }

                        // Export crop preset pills (flush BorderStroke)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            state.vertical.exportPresets.forEach { preset ->
                                val selected = preset.id == state.selectedPreset.id
                                Surface(
                                    onClick = { onSelectPreset(preset) },
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (selected) ElectricLime else GraphiteCard,
                                    border = BorderStroke(1.dp, if (selected) ElectricLime else SubtleHairline),
                                    modifier = Modifier.testTag("crop_preset_${preset.id}")
                                ) {
                                    Text(
                                        text = "${preset.label} · ${preset.ratioLabel}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (selected) Obsidian else Color.White,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                                    )
                                }
                            }
                        }

                        // Primary Action Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = onExportGallery,
                                colors = ButtonDefaults.buttonColors(containerColor = ElectricLime, contentColor = Obsidian),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1.25f)
                                    .height(48.dp)
                                    .testTag("audit_export_button")
                            ) {
                                Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Export ${state.selectedPreset.ratioLabel}", style = MaterialTheme.typography.labelMedium)
                            }
                            OutlinedButton(
                                onClick = onSaveToLog,
                                enabled = !state.isSaved,
                                border = BorderStroke(1.dp, SubtleHairline),
                                shape = RoundedCornerShape(14.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp),
                                modifier = Modifier
                                    .weight(0.95f)
                                    .height(48.dp)
                                    .testTag("audit_save_button")
                            ) {
                                Icon(
                                    if (state.isSaved) Icons.Rounded.BookmarkAdded else Icons.Rounded.BookmarkAdd,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(5.dp))
                                Text(if (state.isSaved) "Saved" else "Save", style = MaterialTheme.typography.labelMedium)
                            }
                            OutlinedButton(
                                onClick = onShare,
                                border = BorderStroke(1.dp, SubtleHairline),
                                shape = RoundedCornerShape(14.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("audit_share_button")
                            ) {
                                Icon(Icons.Rounded.Share, contentDescription = "Share exported crop", modifier = Modifier.size(18.dp))
                            }
                        }

                        // Brand Match Ghost shortcut
                        Surface(
                            onClick = onUseAsGhost,
                            shape = RoundedCornerShape(14.dp),
                            color = CyanPrismDim,
                            border = BorderStroke(1.dp, CyanPrism.copy(alpha = 0.55f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("audit_use_ghost_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(Icons.Rounded.Layers, contentDescription = null, tint = CyanPrism, modifier = Modifier.size(19.dp))
                                Text(
                                    text = "Use as Brand Match Ghost in Camera",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = CyanPrism,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        // Pro Score Card with Beat-Your-Best delta badge
                        ScoreSummaryCard(
                            score = state.audit.overallScore,
                            verdict = state.audit.verdict,
                            archetype = state.audit.detectedArchetype,
                            isImported = state.isImported,
                            scoreDeltaVsBest = state.scoreDeltaVsBest,
                            isNewSessionBest = state.isNewSessionBest
                        )

                        // One high-impact Retake Tip
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = HotCoral.copy(alpha = 0.12f),
                            border = BorderStroke(1.dp, HotCoral.copy(alpha = 0.5f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Icon(
                                    Icons.Rounded.TipsAndUpdates,
                                    contentDescription = null,
                                    tint = HotCoral,
                                    modifier = Modifier.size(22.dp)
                                )
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        text = "Top Retake Move",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = HotCoral
                                    )
                                    Text(
                                        text = state.audit.retakeTip,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = Color.White
                                    )
                                }
                            }
                        }

                        // Auto-Generated Business Listing & Caption Kit (Real Firebase AI Logic)
                        ListingKitCard(
                            listingKitState = listingKitState,
                            onGenerate = onGenerateListingKit
                        )

                        // 5 Criterion Breakdown
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = GraphiteCard,
                            border = BorderStroke(1.dp, SubtleHairline),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                Text(
                                    text = "Pro Rubric Breakdown",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White
                                )
                                state.audit.criteria.forEach { criterion ->
                                    val barColor = when {
                                        criterion.score >= 82 -> EmeraldReady
                                        criterion.score >= 65 -> ElectricLime
                                        else -> HotCoral
                                    }
                                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(criterion.name, style = MaterialTheme.typography.titleSmall, color = Color.White)
                                            Text("${criterion.score}", style = MaterialTheme.typography.labelLarge, color = barColor)
                                        }
                                        LinearProgressIndicator(
                                            progress = { criterion.score / 100f },
                                            color = barColor,
                                            trackColor = ElevatedControl,
                                            strokeCap = StrokeCap.Round,
                                            gapSize = 0.dp,
                                            drawStopIndicator = {},
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(7.dp)
                                                .clip(RoundedCornerShape(50))
                                        )
                                        if (criterion.note.isNotBlank()) {
                                            Text(
                                                text = criterion.note,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Strengths
                        if (state.audit.strengths.isNotEmpty()) {
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = EmeraldContainer,
                                border = BorderStroke(1.dp, EmeraldReady.copy(alpha = 0.35f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = "What's Working Well",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = EmeraldReady
                                    )
                                    state.audit.strengths.forEach { item ->
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalAlignment = Alignment.Top
                                        ) {
                                            Icon(
                                                Icons.Rounded.CheckCircle,
                                                contentDescription = null,
                                                tint = EmeraldReady,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Text(item, style = MaterialTheme.typography.bodySmall, color = Color.White)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                AuditUiState.Hidden -> Unit
            }
        }
    }
}

@Composable
private fun ScoreSummaryCard(
    score: Int,
    verdict: String,
    archetype: String,
    isImported: Boolean,
    scoreDeltaVsBest: Int?,
    isNewSessionBest: Boolean
) {
    val ringColor = when {
        score >= 82 -> EmeraldReady
        score >= 65 -> ElectricLime
        else -> HotCoral
    }
    val animatedSweep by animateFloatAsState(
        targetValue = (score / 100f) * 360f,
        animationSpec = tween(durationMillis = 650),
        label = "scoreRing"
    )

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = GraphiteCard,
        border = BorderStroke(1.dp, SubtleHairline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                modifier = Modifier.size(78.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawArc(
                        color = ElevatedControl,
                        startAngle = -90f,
                        sweepAngle = 360f,
                        useCenter = false,
                        style = Stroke(width = 7.dp.toPx(), cap = StrokeCap.Round)
                    )
                    drawArc(
                        color = ringColor,
                        startAngle = -90f,
                        sweepAngle = animatedSweep,
                        useCenter = false,
                        style = Stroke(width = 7.dp.toPx(), cap = StrokeCap.Round)
                    )
                }
                Text(
                    text = "$score",
                    style = MaterialTheme.typography.headlineMedium,
                    color = ringColor,
                    fontWeight = FontWeight.Bold
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = verdict,
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (isNewSessionBest && scoreDeltaVsBest != null && scoreDeltaVsBest > 0) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = ElectricLime
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = Obsidian, modifier = Modifier.size(11.dp))
                                Text("NEW BEST", style = MaterialTheme.typography.labelSmall, color = Obsidian, fontWeight = FontWeight.Bold)
                            }
                        }
                    } else if (scoreDeltaVsBest != null) {
                        val deltaColor = if (scoreDeltaVsBest >= 0) EmeraldReady else HotCoral
                        val deltaLabel = if (scoreDeltaVsBest >= 0) "+$scoreDeltaVsBest vs Best" else "$scoreDeltaVsBest vs Best"
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = deltaColor.copy(alpha = 0.16f)
                        ) {
                            Text(
                                text = deltaLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = deltaColor,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
                Text(
                    text = "Detected: $archetype",
                    style = MaterialTheme.typography.bodyMedium,
                    color = ElectricLime
                )
                Text(
                    text = if (isImported) "Imported photo audit" else "Captured with PicPocket Director",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ListingKitCard(
    listingKitState: ListingKitUiState,
    onGenerate: () -> Unit
) {
    val context = LocalContext.current
    val copyText: (String, String) -> Unit = { label, text ->
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText(label, text))
        Toast.makeText(context, "$label copied", Toast.LENGTH_SHORT).show()
    }

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = GraphiteCard,
        border = BorderStroke(
            1.dp,
            Brush.linearGradient(listOf(CyanPrism.copy(alpha = 0.65f), ElectricLime.copy(alpha = 0.65f)))
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = CyanPrism, modifier = Modifier.size(20.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Listing & Caption Kit",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White
                    )
                    Text(
                        text = "AI-written headline, bullets, social caption & tags",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            when (listingKitState) {
                ListingKitUiState.Idle -> {
                    Button(
                        onClick = onGenerate,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = CyanPrism, contentColor = Obsidian),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("generate_listing_kit_button")
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Generate Ready-to-Post Copy", style = MaterialTheme.typography.labelLarge)
                    }
                }

                ListingKitUiState.Loading -> {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CircularProgressIndicator(color = CyanPrism, strokeWidth = 2.5.dp, modifier = Modifier.size(22.dp))
                        Text("Writing listing headline, bullets & social caption…", style = MaterialTheme.typography.bodySmall, color = Color.White)
                    }
                }

                is ListingKitUiState.Error -> {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(listingKitState.message, style = MaterialTheme.typography.bodySmall, color = HotCoral)
                        OutlinedButton(
                            onClick = onGenerate,
                            border = BorderStroke(1.dp, HotCoral),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.height(48.dp)
                        ) {
                            Text("Retry Copy Kit", color = HotCoral)
                        }
                    }
                }

                is ListingKitUiState.Ready -> {
                    val kit: ListingKitResult = listingKitState.kit
                    CopyBlock(
                        label = "HEADLINE",
                        body = kit.headline,
                        accent = ElectricLime,
                        onCopy = { copyText("Headline", kit.headline) }
                    )
                    CopyBlock(
                        label = "DESCRIPTION",
                        body = kit.description,
                        accent = CyanPrism,
                        onCopy = { copyText("Description", kit.description) }
                    )
                    if (kit.highlights.isNotEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = ElevatedControl,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text("KEY HIGHLIGHTS", style = MaterialTheme.typography.labelSmall, color = EmeraldReady, fontWeight = FontWeight.Bold)
                                kit.highlights.forEach { bullet ->
                                    Text("• $bullet", style = MaterialTheme.typography.bodySmall, color = Color.White)
                                }
                            }
                        }
                    }
                    CopyBlock(
                        label = "SOCIAL CAPTION",
                        body = "${kit.socialCaption}\n\n${kit.hashtags.joinToString(" ")}",
                        accent = HotCoral,
                        onCopy = {
                            copyText("Caption & hashtags", "${kit.socialCaption}\n\n${kit.hashtags.joinToString(" ")}")
                        }
                    )
                    if (kit.hashtags.isNotEmpty()) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            kit.hashtags.forEach { tag ->
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = CyanPrismDim,
                                    border = BorderStroke(1.dp, CyanPrism.copy(alpha = 0.35f))
                                ) {
                                    Text(
                                        text = tag,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = CyanPrism,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CopyBlock(
    label: String,
    body: String,
    accent: Color,
    onCopy: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = ElevatedControl,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 12.dp, top = 8.dp, bottom = 10.dp, end = 4.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(label, style = MaterialTheme.typography.labelSmall, color = accent, fontWeight = FontWeight.Bold)
                Text(body, style = MaterialTheme.typography.bodySmall, color = Color.White)
            }
            IconButton(onClick = onCopy) {
                Icon(
                    imageVector = Icons.Rounded.ContentCopy,
                    contentDescription = "Copy $label",
                    tint = accent,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}
