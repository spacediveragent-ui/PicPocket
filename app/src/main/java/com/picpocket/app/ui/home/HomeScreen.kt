package com.picpocket.app.ui.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowForward
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.picpocket.app.domain.VerticalBlueprint
import com.picpocket.app.domain.VerticalCatalog
import com.picpocket.app.ui.theme.AlabasterInk
import com.picpocket.app.ui.theme.ElectricLime
import com.picpocket.app.ui.theme.GraphiteCard
import com.picpocket.app.ui.theme.MutedSteel
import com.picpocket.app.ui.theme.Obsidian
import com.picpocket.app.ui.theme.SpaceGroteskFontFamily
import com.picpocket.app.ui.theme.SubtleHairline

@Composable
fun HomeScreen(
    activeVertical: VerticalBlueprint,
    onSelectVertical: (VerticalBlueprint) -> Unit,
    onStartShooting: () -> Unit,
    onImportPhoto: () -> Unit,
    modifier: Modifier = Modifier
) {
    var menuExpanded by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 20.dp)
    ) {
        Text(
            text = "PicPocket",
            style = MaterialTheme.typography.titleLarge.copy(
                fontFamily = SpaceGroteskFontFamily,
                fontWeight = FontWeight.Bold
            ),
            color = AlabasterInk
        )

        Spacer(Modifier.height(36.dp))

        Box(
            modifier = Modifier
                .size(64.dp)
                .background(ElectricLime, RoundedCornerShape(20.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.CameraAlt,
                contentDescription = null,
                tint = Obsidian,
                modifier = Modifier.size(32.dp)
            )
        }

        Spacer(Modifier.height(24.dp))

        Text(
            text = "What shall we shoot today?",
            style = MaterialTheme.typography.headlineMedium.copy(
                fontFamily = SpaceGroteskFontFamily,
                fontWeight = FontWeight.Bold
            ),
            color = AlabasterInk
        )

        Spacer(Modifier.height(10.dp))

        Text(
            text = "Pick your photo agent — I'll direct the angle, light, and settings for you.",
            style = MaterialTheme.typography.bodyMedium,
            color = MutedSteel
        )

        Spacer(Modifier.height(28.dp))

        Box {
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = GraphiteCard),
                border = BorderStroke(1.dp, SubtleHairline),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { menuExpanded = true }
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(text = agentEmoji(activeVertical.id), fontSize = 28.sp)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = activeVertical.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = AlabasterInk
                        )
                        Text(
                            text = activeVertical.tagline,
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedSteel
                        )
                    }
                    Icon(
                        imageVector = Icons.Rounded.KeyboardArrowDown,
                        contentDescription = "Choose photo agent",
                        tint = MutedSteel
                    )
                }
            }
            DropdownMenu(
                expanded = menuExpanded,
                onDismissRequest = { menuExpanded = false }
            ) {
                VerticalCatalog.activeVerticals.forEach { vertical ->
                    DropdownMenuItem(
                        text = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(text = agentEmoji(vertical.id), fontSize = 22.sp)
                                Column {
                                    Text(
                                        text = vertical.title,
                                        fontWeight = FontWeight.SemiBold,
                                        color = AlabasterInk
                                    )
                                    Text(
                                        text = vertical.tagline,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MutedSteel
                                    )
                                }
                            }
                        },
                        onClick = {
                            onSelectVertical(vertical)
                            menuExpanded = false
                        }
                    )
                }
            }
        }

        Spacer(Modifier.height(24.dp))

        Button(
            onClick = onStartShooting,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = MaterialTheme.shapes.extraLarge,
            colors = ButtonDefaults.buttonColors(
                containerColor = ElectricLime,
                contentColor = Obsidian
            )
        ) {
            Text("Start Shooting", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Spacer(Modifier.size(10.dp))
            Icon(
                imageVector = Icons.Rounded.ArrowForward,
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )
        }

        Spacer(Modifier.height(12.dp))

        TextButton(
            onClick = onImportPhoto,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        ) {
            Text("Or audit an existing photo", color = MutedSteel, fontSize = 14.sp)
        }
    }
}

private fun agentEmoji(verticalId: String): String = when (verticalId) {
    VerticalCatalog.ID_FOOD -> "🍽️"
    VerticalCatalog.ID_PORTRAIT -> "🧑"
    VerticalCatalog.ID_REAL_ESTATE -> "🏠"
    VerticalCatalog.ID_PRODUCT -> "📦"
    VerticalCatalog.ID_APPAREL -> "👗"
    VerticalCatalog.ID_EVERYDAY -> "📷"
    else -> "📸"
}
