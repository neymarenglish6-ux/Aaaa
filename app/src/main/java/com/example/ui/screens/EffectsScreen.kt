package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ClearAll
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.seed.CricketStudioCatalog
import com.example.ui.components.NeonGradientButton
import com.example.ui.components.StatusBadge
import com.example.ui.components.StudioChip
import com.example.ui.components.StudioScreenHeader
import com.example.ui.components.VfxPreviewStage
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.ObsidianBase
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.StudioSurfaceElevated
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.ActiveDraftState

@Composable
fun EffectsScreen(
    draft: ActiveDraftState,
    onToggleEffect: (String) -> Unit,
    onClearEffects: () -> Unit,
    onApplyToEditor: () -> Unit,
    onBack: (() -> Unit)? = null,
) {
    val categories = remember {
        listOf("All") + CricketStudioCatalog.vfxEffects.map { it.category }.distinct()
    }
    var selectedCat by remember { mutableStateOf("All") }
    var isPlaying by remember { mutableStateOf(true) }

    val filtered = remember(selectedCat) {
        if (selectedCat == "All") CricketStudioCatalog.vfxEffects
        else CricketStudioCatalog.vfxEffects.filter { it.category == selectedCat }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBase),
    ) {
        StudioScreenHeader(
            title = "AI Effects Studio",
            subtitle = "${draft.selectedEffects.size} of ${CricketStudioCatalog.vfxEffects.size} VFX active",
            onBack = onBack,
            trailing = {
                IconButton(
                    onClick = onClearEffects,
                    modifier = Modifier.testTag("effects_clear_button"),
                ) {
                    Icon(Icons.Rounded.ClearAll, contentDescription = "Clear all effects", tint = TextSecondary)
                }
            },
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center,
                ) {
                    VfxPreviewStage(
                        mediaUri = draft.mediaUri,
                        fallbackRes = R.drawable.img_ball_vfx,
                        aspectRatioLabel = "16:9",
                        effects = draft.selectedEffects,
                        isPlaying = isPlaying,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { isPlaying = !isPlaying },
                    )
                }
            }

            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(categories) { cat ->
                        StudioChip(
                            label = cat,
                            selected = selectedCat == cat,
                            onClick = { selectedCat = cat },
                            accent = ElectricBlue,
                        )
                    }
                }
            }

            items(filtered.chunked(2)) { pair ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    pair.forEach { fx ->
                        val active = fx.id in draft.selectedEffects
                        val accent = Color(fx.accentHex)
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { onToggleEffect(fx.id) }
                                .testTag("effect_card_${fx.id}"),
                            color = if (active) StudioSurfaceElevated else StudioSurface,
                            border = BorderStroke(if (active) 1.5.dp else 1.dp, if (active) accent else StudioBorder),
                            shape = RoundedCornerShape(16.dp),
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(CircleShape)
                                            .background(accent.copy(alpha = 0.18f)),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(
                                            imageVector = if (active) Icons.Rounded.Check else Icons.Rounded.AutoFixHigh,
                                            contentDescription = null,
                                            tint = accent,
                                            modifier = Modifier.size(18.dp),
                                        )
                                    }
                                    StatusBadge(fx.category.uppercase(), accent)
                                }
                                Text(fx.name, style = MaterialTheme.typography.titleSmall, color = TextPrimary, maxLines = 1)
                                Text(fx.description, style = MaterialTheme.typography.bodySmall, color = TextSecondary, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                    if (pair.size == 1) Spacer(Modifier.weight(1f))
                }
            }

            item {
                NeonGradientButton(
                    text = "Apply ${draft.selectedEffects.size} Effects in Editor",
                    onClick = onApplyToEditor,
                    icon = Icons.Rounded.Tune,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("effects_apply_editor_button"),
                )
                Spacer(Modifier.height(12.dp))
            }
        }
    }
}
