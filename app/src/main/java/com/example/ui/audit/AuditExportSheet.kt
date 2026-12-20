package com.example.ui.audit

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.BookmarkAdded
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Download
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.domain.ExportCropPreset
import com.example.ui.state.AuditUiState
import com.example.ui.theme.AmberLock
import com.example.ui.theme.CoralAlert
import com.example.ui.theme.ElevatedControl
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldReady
import com.example.ui.theme.GraphiteCard
import com.example.ui.theme.Obsidian
import com.example.ui.theme.SubtleHairline

@Composable
fun AuditExportOverlay(
    state: AuditUiState,
    onDismiss: () -> Unit,
    onRetry: () -> Unit,
    onSelectPreset: (ExportCropPreset) -> Unit,
    onTogglePolish: () -> Unit,
    onSaveToLog: () -> Unit,
    onExportGallery: () -> Unit,
    onShare: () -> Unit,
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
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(4f / 3f)
                                .clip(RoundedCornerShape(20.dp))
                                .border(1.dp, SubtleHairline, RoundedCornerShape(20.dp))
                        ) {
                            Image(
                                bitmap = state.previewBitmap.asImageBitmap(),
                                contentDescription = "Photo being analyzed",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Obsidian.copy(alpha = 0.55f)),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(color = AmberLock, strokeWidth = 3.dp)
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
                            color = CoralAlert,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(18.dp))
                        Button(
                            onClick = onRetry,
                            colors = ButtonDefaults.buttonColors(containerColor = AmberLock, contentColor = Obsidian),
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
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Live aspect-ratio cropped preview
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(20.dp))
                                .background(GraphiteCard)
                                .border(1.dp, SubtleHairline, RoundedCornerShape(20.dp)),
                            contentAlignment = Alignment.Center
                        ) {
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
                                color = Obsidian.copy(alpha = 0.78f),
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .padding(10.dp)
                                    .border(
                                        1.dp,
                                        if (state.polishEnabled) AmberLock else Color.White.copy(alpha = 0.2f),
                                        RoundedCornerShape(50)
                                    )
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
                                        tint = if (state.polishEnabled) AmberLock else Color.White,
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

                        // Export crop preset pills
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
                                    color = if (selected) AmberLock else GraphiteCard,
                                    modifier = Modifier
                                        .border(
                                            1.dp,
                                            if (selected) AmberLock else SubtleHairline,
                                            RoundedCornerShape(12.dp)
                                        )
                                        .testTag("crop_preset_${preset.id}")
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

                        // Action row: Save Log, Export Crop, Share
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = onExportGallery,
                                colors = ButtonDefaults.buttonColors(containerColor = AmberLock, contentColor = Obsidian),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1.2f)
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
                                shape = RoundedCornerShape(14.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp),
                                modifier = Modifier
                                    .weight(1f)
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
                                shape = RoundedCornerShape(14.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("audit_share_button")
                            ) {
                                Icon(Icons.Rounded.Share, contentDescription = "Share exported crop", modifier = Modifier.size(18.dp))
                            }
                        }

                        // Pro Score Card
                        ScoreSummaryCard(
                            score = state.audit.overallScore,
                            verdict = state.audit.verdict,
                            archetype = state.audit.detectedArchetype,
                            isImported = state.isImported
                        )

                        // One high-impact Retake Tip
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = AmberLock.copy(alpha = 0.12f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, AmberLock.copy(alpha = 0.45f), RoundedCornerShape(18.dp))
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Icon(
                                    Icons.Rounded.TipsAndUpdates,
                                    contentDescription = null,
                                    tint = AmberLock,
                                    modifier = Modifier.size(22.dp)
                                )
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        text = "Top Retake Move",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = AmberLock
                                    )
                                    Text(
                                        text = state.audit.retakeTip,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = Color.White
                                    )
                                }
                            }
                        }

                        // 5 Criterion Breakdown
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = GraphiteCard,
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, SubtleHairline, RoundedCornerShape(20.dp))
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
                                        criterion.score >= 65 -> AmberLock
                                        else -> CoralAlert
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
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(6.dp)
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
    isImported: Boolean
) {
    val ringColor = when {
        score >= 82 -> EmeraldReady
        score >= 65 -> AmberLock
        else -> CoralAlert
    }
    val animatedSweep by animateFloatAsState(
        targetValue = (score / 100f) * 360f,
        animationSpec = tween(durationMillis = 650),
        label = "scoreRing"
    )

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = GraphiteCard,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, SubtleHairline, RoundedCornerShape(20.dp))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                modifier = Modifier.size(76.dp),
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

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = verdict,
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White
                )
                Text(
                    text = "Detected: $archetype",
                    style = MaterialTheme.typography.bodyMedium,
                    color = AmberLock
                )
                Text(
                    text = if (isImported) "Imported photo audit" else "Captured with Optiq Director",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
