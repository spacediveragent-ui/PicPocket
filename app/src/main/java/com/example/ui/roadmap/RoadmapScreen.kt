package com.example.ui.roadmap

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.ThumbUp
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.VerticalBlueprint
import com.example.domain.VerticalCatalog
import com.example.domain.VerticalCategory
import com.example.ui.theme.AmberLock
import com.example.ui.theme.ElevatedControl
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldReady
import com.example.ui.theme.GraphiteCard
import com.example.ui.theme.Obsidian
import com.example.ui.theme.SubtleHairline

@Composable
fun RoadmapScreen(
    selectedCategory: VerticalCategory,
    votedIds: Set<String>,
    onSelectCategory: (VerticalCategory) -> Unit,
    onToggleVote: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val filtered = remember(selectedCategory) {
        if (selectedCategory == VerticalCategory.ALL) {
            VerticalCatalog.comingSoonVerticals
        } else {
            VerticalCatalog.comingSoonVerticals.filter { it.category == selectedCategory }
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(Obsidian),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = stringResource(R.string.roadmap_title),
                    style = MaterialTheme.typography.headlineLarge,
                    color = Color.White
                )
                Text(
                    text = stringResource(R.string.roadmap_subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                VerticalCategory.entries.forEach { cat ->
                    val selected = cat == selectedCategory
                    Surface(
                        onClick = { onSelectCategory(cat) },
                        shape = RoundedCornerShape(50),
                        color = if (selected) AmberLock else GraphiteCard,
                        modifier = Modifier.border(
                            1.dp,
                            if (selected) AmberLock else SubtleHairline,
                            RoundedCornerShape(50)
                        )
                    ) {
                        Text(
                            text = cat.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (selected) Obsidian else Color.White,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                        )
                    }
                }
            }
        }

        items(filtered, key = { it.id }) { vertical ->
            RoadmapCard(
                vertical = vertical,
                voted = votedIds.contains(vertical.id),
                onToggleVote = { onToggleVote(vertical.id) }
            )
        }

        item {
            Spacer(Modifier.height(6.dp))
            SecurityPrivacyCard()
        }
    }
}

@Composable
private fun RoadmapCard(
    vertical: VerticalBlueprint,
    voted: Boolean,
    onToggleVote: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = GraphiteCard,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, if (voted) AmberLock.copy(alpha = 0.5f) else SubtleHairline, RoundedCornerShape(20.dp))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = vertical.title,
                        style = MaterialTheme.typography.titleSmall,
                        color = Color.White
                    )
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = ElevatedControl
                    ) {
                        Text(
                            text = "SOON",
                            style = MaterialTheme.typography.labelSmall,
                            color = AmberLock,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
                Text(
                    text = vertical.tagline,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = vertical.audience,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f)
                )
            }

            Surface(
                onClick = onToggleVote,
                shape = RoundedCornerShape(12.dp),
                color = if (voted) AmberLock else ElevatedControl,
                modifier = Modifier.testTag("vote_roadmap_${vertical.id}")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = if (voted) Icons.Rounded.CheckCircle else Icons.Rounded.ThumbUp,
                        contentDescription = if (voted) "Remove vote for ${vertical.title}" else "Vote for ${vertical.title}",
                        tint = if (voted) Obsidian else AmberLock,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = if (voted) "Voted" else "Vote",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (voted) Obsidian else Color.White,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
private fun SecurityPrivacyCard() {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = GraphiteCard,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, EmeraldReady.copy(alpha = 0.35f), RoundedCornerShape(22.dp))
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(EmeraldContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.VerifiedUser,
                        contentDescription = null,
                        tint = EmeraldReady,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Column {
                    Text(
                        text = stringResource(R.string.privacy_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White
                    )
                    Text(
                        text = "Built for Android & ready for iOS",
                        style = MaterialTheme.typography.bodySmall,
                        color = EmeraldReady
                    )
                }
            }

            PrivacyRow(
                icon = Icons.Rounded.Security,
                title = "App Check Attested AI",
                body = "No API keys are hardcoded inside the app. Cloud vision calls are verified via Firebase App Check."
            )
            PrivacyRow(
                icon = Icons.Rounded.CameraAlt,
                title = "Minimal Permissions",
                body = "Only Camera permission is requested. Importing photos uses Android's zero-permission Photo Picker."
            )
            PrivacyRow(
                icon = Icons.Rounded.Lock,
                title = "Local-First Storage",
                body = "Saved captures and scorecards stay privately inside app storage unless you tap Export or Share."
            )
        }
    }
}

@Composable
private fun PrivacyRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    body: String
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.Top
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = AmberLock,
            modifier = Modifier
                .padding(top = 2.dp)
                .size(18.dp)
        )
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = Color.White)
            Text(body, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
