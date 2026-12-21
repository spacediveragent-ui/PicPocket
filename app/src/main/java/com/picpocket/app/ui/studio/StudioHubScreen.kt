package com.picpocket.app.ui.studio

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.PlaylistAddCheck
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.picpocket.app.R
import com.picpocket.app.domain.VerticalBlueprint
import com.picpocket.app.domain.VerticalCatalog
import com.picpocket.app.ui.components.ApparelStudioHeroArt
import com.picpocket.app.ui.theme.CyanPrism
import com.picpocket.app.ui.theme.ElectricLime
import com.picpocket.app.ui.theme.ElevatedControl
import com.picpocket.app.ui.theme.EmeraldContainer
import com.picpocket.app.ui.theme.EmeraldReady
import com.picpocket.app.ui.theme.GraphiteCard
import com.picpocket.app.ui.theme.HotCoral
import com.picpocket.app.ui.theme.Obsidian
import com.picpocket.app.ui.theme.SubtleHairline
import com.picpocket.app.ui.theme.VioletFashion

@Composable
fun StudioHubScreen(
    savedShotCount: Int,
    onLaunchVertical: (VerticalBlueprint) -> Unit,
    onLaunchMission: (VerticalBlueprint) -> Unit,
    onImportPhotoForVertical: (VerticalBlueprint) -> Unit,
    onOpenRoadmap: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Obsidian)
    ) {
        // Ambient coral + electric lime aura behind top studio lockup
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(260.dp)
                .background(
                    Brush.radialGradient(
                        colors = listOf(HotCoral.copy(alpha = 0.16f), Color.Transparent),
                        radius = 540f
                    )
                )
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
                .background(
                    Brush.radialGradient(
                        colors = listOf(ElectricLime.copy(alpha = 0.1f), Color.Transparent),
                        radius = 380f
                    )
                )
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 108.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            item {
                StudioHeader(savedShotCount = savedShotCount, onOpenRoadmap = onOpenRoadmap)
            }

            item {
                QuickImportBanner(
                    onImportFood = { onImportPhotoForVertical(VerticalCatalog.foodBlueprint) }
                )
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "AI Director Modes",
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = EmeraldContainer,
                        border = BorderStroke(1.dp, EmeraldReady.copy(alpha = 0.45f))
                    ) {
                        Text(
                            text = stringResource(R.string.studio_active_count),
                            style = MaterialTheme.typography.labelSmall,
                            color = EmeraldReady,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
            }

            items(
                items = VerticalCatalog.activeVerticals,
                key = { it.id }
            ) { vertical ->
                VerticalAgentCard(
                    vertical = vertical,
                    onLaunch = { onLaunchVertical(vertical) },
                    onLaunchMission = { onLaunchMission(vertical) },
                    onImport = { onImportPhotoForVertical(vertical) }
                )
            }

            item {
                ComingSoonTeaserCard(
                    count = VerticalCatalog.comingSoonVerticals.size,
                    onClick = onOpenRoadmap
                )
            }
        }
    }
}

@Composable
private fun StudioHeader(
    savedShotCount: Int,
    onOpenRoadmap: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xFF0D1015),
                    border = BorderStroke(1.dp, ElectricLime.copy(alpha = 0.45f)),
                    modifier = Modifier.size(48.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.picpocket_blue_yellow_bot),
                        contentDescription = "PicPocket logo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                Column {
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.headlineLarge,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = stringResource(R.string.studio_tagline),
                        style = MaterialTheme.typography.labelSmall,
                        color = ElectricLime,
                        letterSpacing = 0.6.sp
                    )
                }
            }

            Surface(
                onClick = onOpenRoadmap,
                shape = RoundedCornerShape(50),
                color = GraphiteCard,
                border = BorderStroke(1.dp, SubtleHairline),
                modifier = Modifier.testTag("studio_security_pill")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.VerifiedUser,
                        contentDescription = "Security and privacy status",
                        tint = EmeraldReady,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = if (savedShotCount > 0) "$savedShotCount local" else "Private",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White
                    )
                }
            }
        }

        Text(
            text = "Pick a pro director, run a 3-shot Autopilot Pack, or drop a Brand Ghost overlay. Your phone nails the optics automatically.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun QuickImportBanner(
    onImportFood: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = GraphiteCard,
        border = BorderStroke(
            1.dp,
            Brush.linearGradient(listOf(CyanPrism.copy(alpha = 0.55f), ElectricLime.copy(alpha = 0.4f)))
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(CyanPrism.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = CyanPrism,
                    modifier = Modifier.size(22.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Have photos already?",
                    style = MaterialTheme.typography.titleSmall,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Score, polish & write listing copy instantly.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2
                )
            }
            OutlinedButton(
                onClick = onImportFood,
                border = BorderStroke(1.dp, CyanPrism.copy(alpha = 0.7f)),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("studio_quick_import_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.PhotoLibrary,
                    contentDescription = null,
                    tint = CyanPrism,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Import", style = MaterialTheme.typography.labelMedium, color = CyanPrism)
            }
        }
    }
}

@Composable
private fun VerticalAgentCard(
    vertical: VerticalBlueprint,
    onLaunch: () -> Unit,
    onLaunchMission: () -> Unit,
    onImport: () -> Unit
) {
    val accent = when (vertical.id) {
        VerticalCatalog.ID_FOOD -> HotCoral
        VerticalCatalog.ID_PORTRAIT -> CyanPrism
        VerticalCatalog.ID_REAL_ESTATE -> ElectricLime
        VerticalCatalog.ID_PRODUCT -> Color(0xFFFFD166)
        VerticalCatalog.ID_APPAREL -> VioletFashion
        else -> ElectricLime
    }

    Card(
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(containerColor = GraphiteCard),
        border = BorderStroke(1.dp, SubtleHairline),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onLaunch)
            .testTag("vertical_card_${vertical.id}")
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .clip(RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp))
            ) {
                val heroRes = when (vertical.id) {
                    VerticalCatalog.ID_FOOD -> R.drawable.img_vertical_food_1797788431668
                    VerticalCatalog.ID_PORTRAIT -> R.drawable.img_vertical_portrait_1797788430498
                    VerticalCatalog.ID_REAL_ESTATE -> R.drawable.img_vertical_realestate_1797788433212
                    VerticalCatalog.ID_PRODUCT -> R.drawable.img_vertical_product_1797788433536
                    VerticalCatalog.ID_EVERYDAY -> R.drawable.picpocket_blue_yellow_bot
                    else -> null
                }

                if (heroRes != null) {
                    Image(
                        painter = painterResource(id = heroRes),
                        contentDescription = "${vertical.title} studio sample",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    ApparelStudioHeroArt(modifier = Modifier.fillMaxSize())
                }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Obsidian.copy(alpha = 0.25f),
                                    Color.Transparent,
                                    Obsidian.copy(alpha = 0.94f)
                                )
                            )
                        )
                )

                // Top optical profile pill
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Obsidian.copy(alpha = 0.78f),
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.55f)),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(12.dp)
                ) {
                    Text(
                        text = vertical.opticalProfile,
                        style = MaterialTheme.typography.labelSmall,
                        color = accent,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }

                // Bottom title & tagline
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    Text(
                        text = vertical.title,
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = vertical.tagline,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.85f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = vertical.audience,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    vertical.subArchetypes.forEach { arch ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = ElevatedControl
                        ) {
                            Text(
                                text = arch.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.9f),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onLaunch,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = accent,
                            contentColor = Obsidian
                        ),
                        modifier = Modifier
                            .weight(1.1f)
                            .height(48.dp)
                            .testTag("launch_vertical_${vertical.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CameraAlt,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Direct",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }

                    OutlinedButton(
                        onClick = onLaunchMission,
                        border = BorderStroke(1.dp, accent.copy(alpha = 0.55f)),
                        contentPadding = PaddingValues(horizontal = 12.dp),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("mission_vertical_${vertical.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PlaylistAddCheck,
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text("Shot Pack", style = MaterialTheme.typography.labelMedium, color = Color.White)
                    }

                    OutlinedButton(
                        onClick = onImport,
                        border = BorderStroke(1.dp, SubtleHairline),
                        contentPadding = PaddingValues(horizontal = 12.dp),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("import_vertical_${vertical.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PhotoLibrary,
                            contentDescription = "Import ${vertical.title} photo for audit",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ComingSoonTeaserCard(
    count: Int,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(22.dp),
        color = GraphiteCard,
        border = BorderStroke(1.dp, SubtleHairline),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("studio_coming_soon_card")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "$count More Pro Verticals Queued",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Automotive, Kids & Family, Events, Street, Scenic, Beauty, Fitness, Pets, Storefronts & Nightlife.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(ElevatedControl),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = "Open roadmap",
                    tint = ElectricLime,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
