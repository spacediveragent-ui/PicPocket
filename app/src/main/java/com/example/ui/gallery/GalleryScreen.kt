package com.example.ui.gallery

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.DeleteOutline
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.ShotRecordEntity
import com.example.domain.VerticalCatalog
import com.example.ui.theme.AmberLock
import com.example.ui.theme.CoralAlert
import com.example.ui.theme.EmeraldReady
import com.example.ui.theme.GraphiteCard
import com.example.ui.theme.Obsidian
import com.example.ui.theme.SubtleHairline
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
    onDeleteRecord: (ShotRecordEntity) -> Unit,
    onLaunchDirector: () -> Unit,
    modifier: Modifier = Modifier
) {
    val filtered = remember(records, activeFilterId) {
        if (activeFilterId == null) records else records.filter { it.verticalId == activeFilterId }
    }
    var pendingDelete by remember { mutableStateOf<ShotRecordEntity?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Obsidian)
            .padding(top = 16.dp)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = "Studio Log",
                style = MaterialTheme.typography.headlineLarge,
                color = Color.White
            )
            Text(
                text = "All saved captures & audits remain private on this device.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Spacer(Modifier.height(12.dp))

        // Vertical filter pills
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterPill(
                label = "All (${records.size})",
                selected = activeFilterId == null,
                onClick = { onSelectFilter(null) }
            )
            VerticalCatalog.activeVerticals.forEach { vert ->
                val count = records.count { it.verticalId == vert.id }
                FilterPill(
                    label = if (count > 0) "${vert.shortTitle} ($count)" else vert.shortTitle,
                    selected = activeFilterId == vert.id,
                    onClick = { onSelectFilter(vert.id) }
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        if (filtered.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(GraphiteCard)
                        .border(1.dp, SubtleHairline, RoundedCornerShape(20.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PhotoLibrary,
                        contentDescription = null,
                        tint = AmberLock,
                        modifier = Modifier.size(32.dp)
                    )
                }
                Spacer(Modifier.height(16.dp))
                Text(
                    text = stringResource(R.string.gallery_empty_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.gallery_empty_body),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(20.dp))
                Button(
                    onClick = onLaunchDirector,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = AmberLock, contentColor = Obsidian),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("gallery_open_director_button")
                ) {
                    Icon(Icons.Rounded.CameraAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Open Director", style = MaterialTheme.typography.labelLarge)
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 104.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filtered, key = { it.id }) { record ->
                    SavedShotCard(
                        record = record,
                        onOpen = { onOpenRecord(record) },
                        onDelete = { pendingDelete = record }
                    )
                }
            }
        }
    }

    pendingDelete?.let { record ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            containerColor = GraphiteCard,
            title = { Text("Delete saved shot?", color = Color.White) },
            text = {
                Text(
                    "This removes the private copy and scorecard from your device.",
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
                    Text("Delete", color = CoralAlert)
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
private fun FilterPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        color = if (selected) AmberLock else GraphiteCard,
        modifier = Modifier.border(
            1.dp,
            if (selected) AmberLock else SubtleHairline,
            RoundedCornerShape(50)
        )
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = if (selected) Obsidian else Color.White,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
        )
    }
}

@Composable
private fun SavedShotCard(
    record: ShotRecordEntity,
    onOpen: () -> Unit,
    onDelete: () -> Unit
) {
    val scoreColor = when {
        record.overallScore >= 82 -> EmeraldReady
        record.overallScore >= 65 -> AmberLock
        else -> CoralAlert
    }
    val dateLabel = remember(record.createdAtMs) {
        SimpleDateFormat("MMM d · h:mm a", Locale.getDefault()).format(Date(record.createdAtMs))
    }

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = GraphiteCard,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, SubtleHairline, RoundedCornerShape(20.dp))
            .clickable(onClick = onOpen)
            .testTag("saved_shot_card_${record.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            AsyncImage(
                model = File(record.imagePath),
                contentDescription = "${record.verticalTitle} saved photo",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .width(92.dp)
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(14.dp))
            )

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = record.verticalTitle,
                        style = MaterialTheme.typography.titleSmall,
                        color = Color.White
                    )
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = scoreColor.copy(alpha = 0.16f)
                    ) {
                        Text(
                            text = "${record.overallScore}",
                            style = MaterialTheme.typography.labelSmall,
                            color = scoreColor,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                }
                Text(
                    text = record.archetype,
                    style = MaterialTheme.typography.bodySmall,
                    color = AmberLock
                )
                Text(
                    text = record.verdict,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "$dateLabel${if (record.exportedCount > 0) " • ${record.exportedCount} exported" else ""}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.78f)
                )
            }

            IconButton(
                onClick = onDelete,
                modifier = Modifier.testTag("delete_shot_${record.id}")
            ) {
                Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = "Delete shot",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
