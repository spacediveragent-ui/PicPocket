package com.picpocket.app.ui.gallery

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.picpocket.app.R
import com.picpocket.app.data.local.ShotRecordEntity
import com.picpocket.app.domain.VerticalCatalog
import com.picpocket.app.ui.theme.CyanPrism
import com.picpocket.app.ui.theme.ElectricLime
import com.picpocket.app.ui.theme.EmeraldReady
import com.picpocket.app.ui.theme.GraphiteCard
import com.picpocket.app.ui.theme.HotCoral
import com.picpocket.app.ui.theme.Obsidian
import com.picpocket.app.ui.theme.SubtleHairline
import com.picpocket.app.ui.theme.VioletFashion
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun GalleryScreen(
    records: List<ShotRecordEntity>,
    activeFilterId: String?,
    onSelectFilter: (String?) -> Unit,
    onOpenRecord: (ShotRecordEntity) -> Unit,
    onUseAsGhost: (ShotRecordEntity) -> Unit,
    onDeleteRecord: (ShotRecordEntity) -> Unit,
    onLaunchDirector: () -> Unit,
    modifier: Modifier = Modifier
) {
    val filtered = remember(records, activeFilterId) {
        if (activeFilterId == null) records else records.filter { it.verticalId == activeFilterId }
    }
    var pendingDelete by remember { mutableStateOf<ShotRecordEntity?>(null) }

    val bestScore = remember(records) { records.maxOfOrNull { it.overallScore } ?: 0 }
    val avgScore = remember(records) {
        if (records.isEmpty()) 0 else records.map { it.overallScore }.average().toInt()
    }
    val totalExports = remember(records) { records.sumOf { it.exportedCount } }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Obsidian)
    ) {
        // Subtle ambient neon glows behind top header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp)
                .background(
                    Brush.radialGradient(
                        colors = listOf(ElectricLime.copy(alpha = 0.14f), Color.Transparent),
                        radius = 520f
                    )
                )
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
                .background(
                    Brush.radialGradient(
                        colors = listOf(HotCoral.copy(alpha = 0.12f), Color.Transparent),
                        radius = 400f
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 16.dp)
        ) {
            // Editorial Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "LOOKBOOK",
                        style = MaterialTheme.typography.labelSmall,
                        color = ElectricLime,
                        letterSpacing = 2.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "The Vault",
                        style = MaterialTheme.typography.displaySmall,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = GraphiteCard,
                    border = BorderStroke(1.dp, SubtleHairline)
                ) {
                    Text(
                        text = "${records.size} FRAMES",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.85f),
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            // Floating Stats Deck
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                VaultStatCard("SHOTS", "${records.size}", ElectricLime, Modifier.weight(1f))
                VaultStatCard("BEST", if (records.isEmpty()) "—" else "$bestScore", EmeraldReady, Modifier.weight(1f))
                VaultStatCard("AVG", if (records.isEmpty()) "—" else "$avgScore", CyanPrism, Modifier.weight(1f))
                VaultStatCard("EXPORTS", "$totalExports", HotCoral, Modifier.weight(1f))
            }

            Spacer(Modifier.height(14.dp))

            // Vertical Filter Pills (flush BorderStroke)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                VaultFilterPill(
                    label = "All",
                    count = records.size,
                    selected = activeFilterId == null,
                    accent = ElectricLime,
                    onClick = { onSelectFilter(null) }
                )
                VerticalCatalog.activeVerticals.forEach { vert ->
                    val count = records.count { it.verticalId == vert.id }
                    VaultFilterPill(
                        label = vert.shortTitle,
                        count = count,
                        selected = activeFilterId == vert.id,
                        accent = verticalAccentColor(vert.id),
                        onClick = { onSelectFilter(vert.id) }
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            if (filtered.isEmpty()) {
                VaultEmptyState(onLaunchDirector = onLaunchDirector)
            } else {
                LazyVerticalStaggeredGrid(
                    columns = StaggeredGridCells.Fixed(2),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 2.dp, bottom = 108.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalItemSpacing = 10.dp,
                    modifier = Modifier.fillMaxSize()
                ) {
                    itemsIndexed(filtered, key = { _, item -> item.id }) { index, record ->
                        val ratio = when (index % 4) {
                            0 -> 0.76f  // tall editorial
                            1 -> 1.02f  // square punch
                            2 -> 1.12f  // wide studio frame
                            else -> 0.84f
                        }
                        EditorialVaultCard(
                            record = record,
                            aspectRatio = ratio,
                            onOpen = { onOpenRecord(record) },
                            onUseAsGhost = { onUseAsGhost(record) },
                            onDelete = { pendingDelete = record }
                        )
                    }
                }
            }
        }
    }

    pendingDelete?.let { record ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            containerColor = GraphiteCard,
            title = { Text("Remove from The Vault?", color = Color.White) },
            text = {
                Text(
                    "This deletes the private photo copy and scorecard from your device.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteRecord(record)
                        pendingDelete = null
                    }
                ) {
                    Text("Delete", color = HotCoral)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) {
                    Text("Cancel", color = Color.White)
                }
            }
        )
    }
}

@Composable
private fun VaultStatCard(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = GraphiteCard.copy(alpha = 0.92f),
        border = BorderStroke(1.dp, SubtleHairline),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = label,
                fontSize = 9.sp,
                letterSpacing = 1.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White.copy(alpha = 0.56f),
                maxLines = 1
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = accent,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun VaultFilterPill(
    label: String,
    count: Int,
    selected: Boolean,
    accent: Color,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        color = if (selected) accent else GraphiteCard,
        border = BorderStroke(1.dp, if (selected) accent else SubtleHairline)
    ) {
        Text(
            text = if (count > 0) "$label · $count" else label,
            style = MaterialTheme.typography.labelSmall,
            color = if (selected) Obsidian else Color.White,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
        )
    }
}

@Composable
private fun EditorialVaultCard(
    record: ShotRecordEntity,
    aspectRatio: Float,
    onOpen: () -> Unit,
    onUseAsGhost: () -> Unit,
    onDelete: () -> Unit
) {
    val scoreColor = when {
        record.overallScore >= 82 -> EmeraldReady
        record.overallScore >= 65 -> ElectricLime
        else -> HotCoral
    }
    val vertAccent = verticalAccentColor(record.verticalId)
    val dateLabel = remember(record.createdAtMs) {
        SimpleDateFormat("MMM d", Locale.getDefault()).format(Date(record.createdAtMs))
    }

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = GraphiteCard,
        border = BorderStroke(1.dp, SubtleHairline),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpen)
            .testTag("saved_shot_card_${record.id}")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(aspectRatio)
        ) {
            AsyncImage(
                model = File(record.imagePath),
                contentDescription = "${record.verticalTitle} saved photo",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )

            // Smooth editorial bottom scrim
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Obsidian.copy(alpha = 0.42f),
                                Color.Transparent,
                                Color.Transparent,
                                Obsidian.copy(alpha = 0.94f)
                            )
                        )
                    )
            )

            // Top-left floating neon score badge
            Surface(
                shape = RoundedCornerShape(50),
                color = Obsidian.copy(alpha = 0.84f),
                border = BorderStroke(1.dp, scoreColor.copy(alpha = 0.8f)),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(10.dp)
            ) {
                Text(
                    text = "${record.overallScore}",
                    style = MaterialTheme.typography.labelLarge,
                    color = scoreColor,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }

            // Top-right frosted quick actions (Brand Ghost + Delete)
            Row(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(0.dp)
            ) {
                IconButton(
                    onClick = onUseAsGhost,
                    modifier = Modifier.testTag("ghost_shot_${record.id}")
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(Obsidian.copy(alpha = 0.72f))
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Layers,
                            contentDescription = "Use as Brand Match ghost overlay",
                            tint = CyanPrism,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.testTag("delete_shot_${record.id}")
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(Obsidian.copy(alpha = 0.72f))
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = "Delete shot",
                            tint = Color.White.copy(alpha = 0.88f),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            // Bottom magazine metadata caption
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(vertAccent)
                    )
                    Text(
                        text = record.archetype,
                        style = MaterialTheme.typography.titleSmall,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = record.verdict,
                        style = MaterialTheme.typography.labelSmall,
                        color = vertAccent,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Text(
                        text = if (record.exportedCount > 0) "$dateLabel · ↗${record.exportedCount}" else dateLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.68f)
                    )
                }
            }
        }
    }
}

@Composable
private fun VaultEmptyState(onLaunchDirector: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = GraphiteCard,
            border = BorderStroke(
                1.5.dp,
                Brush.linearGradient(listOf(ElectricLime, HotCoral, CyanPrism))
            ),
            modifier = Modifier.size(92.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Rounded.PhotoLibrary,
                    contentDescription = null,
                    tint = ElectricLime,
                    modifier = Modifier.size(38.dp)
                )
            }
        }
        Spacer(Modifier.height(22.dp))
        Text(
            text = stringResource(R.string.gallery_empty_title),
            style = MaterialTheme.typography.headlineMedium,
            color = Color.White,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.gallery_empty_body),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(24.dp))
        Button(
            onClick = onLaunchDirector,
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = ElectricLime, contentColor = Obsidian),
            modifier = Modifier
                .height(52.dp)
                .testTag("gallery_open_director_button")
        ) {
            Icon(Icons.Rounded.CameraAlt, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text("Shoot Your First Frame", style = MaterialTheme.typography.labelLarge)
        }
        Spacer(Modifier.height(10.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = CyanPrism, modifier = Modifier.size(14.dp))
            Text(
                text = "Every saved frame can also be reused as a Ghost guide",
                style = MaterialTheme.typography.labelSmall,
                color = CyanPrism
            )
        }
    }
}

private fun verticalAccentColor(verticalId: String): Color = when (verticalId) {
    VerticalCatalog.ID_FOOD -> HotCoral
    VerticalCatalog.ID_PORTRAIT -> CyanPrism
    VerticalCatalog.ID_REAL_ESTATE -> ElectricLime
    VerticalCatalog.ID_PRODUCT -> Color(0xFFFFD166)
    VerticalCatalog.ID_APPAREL -> VioletFashion
    else -> ElectricLime
}
