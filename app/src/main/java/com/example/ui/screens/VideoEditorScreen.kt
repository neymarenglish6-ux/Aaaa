package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.CallSplit
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.FileDownload
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.MergeType
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Subtitles
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.prefs.UserProfileState
import com.example.data.seed.CricketStudioCatalog
import com.example.ui.components.NeonGradientButton
import com.example.ui.components.NoticeBanner
import com.example.ui.components.SectionTitle
import com.example.ui.components.StatusBadge
import com.example.ui.components.StudioChip
import com.example.ui.components.StudioScreenHeader
import com.example.ui.components.VfxPreviewStage
import com.example.ui.theme.AmberNotice
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.ObsidianBase
import com.example.ui.theme.OnNeonGreen
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.StudioSurfaceElevated
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.ActiveDraftState

@Composable
fun VideoEditorScreen(
    draft: ActiveDraftState,
    userProfile: UserProfileState,
    onUpdateDraft: ((ActiveDraftState) -> ActiveDraftState) -> Unit,
    onToggleEffect: (String) -> Unit,
    onSaveProject: () -> Unit,
    onNotify: (String) -> Unit,
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    var isPlaying by remember { mutableStateOf(true) }
    var playhead by remember { mutableFloatStateOf(0.3f) }
    var clipSegments by remember { mutableIntStateOf(2) }
    var activeToolTab by remember { mutableIntStateOf(0) }
    var showExportDialog by remember { mutableStateOf(false) }

    val mediaPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            } catch (_: SecurityException) {
            }
            onUpdateDraft { it.copy(mediaUri = uri.toString()) }
        }
    }

    val toolTabs = listOf("Timeline", "Color & FX", "Audio & Text")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBase),
    ) {
        StudioScreenHeader(
            title = "Video Editor",
            subtitle = "${draft.aspectRatio} · ${draft.durationSec}s · ${draft.speedFactor}x",
            trailing = {
                Row {
                    IconButton(
                        onClick = onSaveProject,
                        modifier = Modifier.testTag("editor_save_button"),
                    ) {
                        Icon(Icons.Rounded.Save, contentDescription = "Save project", tint = ElectricBlue)
                    }
                    IconButton(
                        onClick = { showExportDialog = true },
                        modifier = Modifier.testTag("editor_export_button"),
                    ) {
                        Icon(Icons.Rounded.FileDownload, contentDescription = "Export project", tint = NeonGreen)
                    }
                }
            },
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Monitor Preview Stage
            item {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    VfxPreviewStage(
                        mediaUri = draft.mediaUri,
                        fallbackRes = R.drawable.img_batter_motion,
                        aspectRatioLabel = draft.aspectRatio,
                        effects = draft.selectedEffects,
                        isPlaying = isPlaying,
                        brightness = draft.brightness,
                        contrast = draft.contrast,
                        saturation = draft.saturation,
                        captionText = draft.captionText,
                        isGreenScreen = draft.isGreenScreen,
                        isKeyframeEnabled = draft.isKeyframeEnabled,
                        speedFactor = draft.speedFactor,
                        modifier = Modifier.fillMaxWidth(if (draft.aspectRatio == "9:16") 0.56f else 1f),
                    )
                    // Transport + Aspect Bar
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        IconButton(
                            onClick = { isPlaying = !isPlaying },
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(StudioSurfaceElevated)
                                .testTag("editor_play_pause_button"),
                        ) {
                            Icon(
                                imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = if (isPlaying) "Pause preview" else "Play preview",
                                tint = NeonGreen,
                            )
                        }
                        Text(
                            text = String.format(
                                java.util.Locale.US,
                                "%02d:%02d / %02d:%02d",
                                ((playhead * draft.durationSec) / 60).toInt(),
                                ((playhead * draft.durationSec) % 60).toInt(),
                                draft.durationSec / 60,
                                draft.durationSec % 60,
                            ),
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
                            color = TextPrimary,
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            CricketStudioCatalog.aspectRatios.forEach { ratio ->
                                StudioChip(
                                    label = ratio,
                                    selected = draft.aspectRatio == ratio,
                                    onClick = { onUpdateDraft { it.copy(aspectRatio = ratio) } },
                                    accent = ElectricBlue,
                                )
                            }
                        }
                    }
                }
            }

            // Editor Tool Tabs
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    toolTabs.forEachIndexed { idx, label ->
                        StudioChip(
                            label = label,
                            selected = activeToolTab == idx,
                            onClick = { activeToolTab = idx },
                            accent = if (idx == 0) NeonGreen else ElectricBlue,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("editor_tab_$idx"),
                        )
                    }
                }
            }

            if (activeToolTab == 0) {
                // Multi-layer Timeline
                item {
                    Surface(
                        color = StudioSurface,
                        border = BorderStroke(1.dp, StudioBorder),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text("Multi-Layer Timeline ($clipSegments clips)", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                StatusBadge(if (draft.isReversed) "REVERSED" else "FORWARD", if (draft.isReversed) AmberNotice else NeonGreen)
                            }
                            TimelineTrackRow("VIDEO", "${draft.title} (${draft.trimStartSec.toInt()}s–${draft.trimEndSec.toInt()}s)", ElectricBlue, clipSegments)
                            TimelineTrackRow("VFX", "${draft.selectedEffects.size} overlays active", NeonGreen, 1)
                            TimelineTrackRow("AUDIO", draft.musicTrack, CyberCyan, 1)
                            TimelineTrackRow("TEXT", draft.captionText.ifBlank { "Tap Audio & Text to add captions" }, AmberNotice, 1)

                            Text("Playhead Position", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                            Slider(
                                value = playhead,
                                onValueChange = { playhead = it },
                                colors = SliderDefaults.colors(thumbColor = NeonGreen, activeTrackColor = NeonGreen),
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        clipSegments = (clipSegments + 1).coerceAtMost(6)
                                        onNotify("Split clip at playhead ($clipSegments segments)")
                                    },
                                    border = BorderStroke(1.dp, StudioBorder),
                                    modifier = Modifier.weight(1f).height(48.dp).testTag("editor_split_button"),
                                ) {
                                    Icon(Icons.Rounded.CallSplit, null, tint = ElectricBlue, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Split", maxLines = 1)
                                }
                                OutlinedButton(
                                    onClick = {
                                        clipSegments = (clipSegments - 1).coerceAtLeast(1)
                                        onNotify("Merged adjacent clips ($clipSegments segments)")
                                    },
                                    border = BorderStroke(1.dp, StudioBorder),
                                    modifier = Modifier.weight(1f).height(48.dp).testTag("editor_merge_button"),
                                ) {
                                    Icon(Icons.Rounded.MergeType, null, tint = NeonGreen, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Merge", maxLines = 1)
                                }
                                OutlinedButton(
                                    onClick = {
                                        mediaPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo))
                                    },
                                    border = BorderStroke(1.dp, ElectricBlue),
                                    modifier = Modifier.weight(1f).height(48.dp).testTag("editor_import_media_button"),
                                ) {
                                    Icon(Icons.Rounded.AddPhotoAlternate, null, tint = ElectricBlue, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Media", maxLines = 1)
                                }
                            }
                        }
                    }
                }

                // Trim & Speed Controls
                item {
                    Surface(
                        color = StudioSurface,
                        border = BorderStroke(1.dp, StudioBorder),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            SectionTitle("Trim & Playback")
                            Text("Trim End: ${draft.trimEndSec.toInt()}s / ${draft.durationSec}s", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            Slider(
                                value = draft.trimEndSec.coerceIn(1f, draft.durationSec.toFloat()),
                                onValueChange = { v -> onUpdateDraft { it.copy(trimEndSec = v) } },
                                valueRange = 1f..draft.durationSec.toFloat(),
                                colors = SliderDefaults.colors(thumbColor = ElectricBlue, activeTrackColor = ElectricBlue),
                            )
                            Text("Speed: ${String.format(java.util.Locale.US, "%.2fx", draft.speedFactor)}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            Slider(
                                value = draft.speedFactor,
                                onValueChange = { v -> onUpdateDraft { it.copy(speedFactor = v) } },
                                valueRange = 0.25f..2.0f,
                                colors = SliderDefaults.colors(thumbColor = NeonGreen, activeTrackColor = NeonGreen),
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text("Reverse Playback", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                Switch(
                                    checked = draft.isReversed,
                                    onCheckedChange = { v -> onUpdateDraft { it.copy(isReversed = v) } },
                                    colors = SwitchDefaults.colors(checkedTrackColor = NeonGreen),
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text("Keyframe Zoom Animation", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                Switch(
                                    checked = draft.isKeyframeEnabled,
                                    onCheckedChange = { v -> onUpdateDraft { it.copy(isKeyframeEnabled = v) } },
                                    colors = SwitchDefaults.colors(checkedTrackColor = ElectricBlue),
                                )
                            }
                        }
                    }
                }
            } else if (activeToolTab == 1) {
                // Color Grading & VFX Overlays
                item {
                    Surface(
                        color = StudioSurface,
                        border = BorderStroke(1.dp, StudioBorder),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            SectionTitle("Color Grading")
                            Text("Brightness: ${String.format(java.util.Locale.US, "%.2f", draft.brightness)}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            Slider(
                                value = draft.brightness,
                                onValueChange = { v -> onUpdateDraft { it.copy(brightness = v) } },
                                valueRange = -0.6f..0.6f,
                                colors = SliderDefaults.colors(thumbColor = ElectricBlue, activeTrackColor = ElectricBlue),
                            )
                            Text("Contrast: ${String.format(java.util.Locale.US, "%.2f", draft.contrast)}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            Slider(
                                value = draft.contrast,
                                onValueChange = { v -> onUpdateDraft { it.copy(contrast = v) } },
                                valueRange = 0.5f..1.8f,
                                colors = SliderDefaults.colors(thumbColor = NeonGreen, activeTrackColor = NeonGreen),
                            )
                            Text("Saturation: ${String.format(java.util.Locale.US, "%.2f", draft.saturation)}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            Slider(
                                value = draft.saturation,
                                onValueChange = { v -> onUpdateDraft { it.copy(saturation = v) } },
                                valueRange = 0f..2.0f,
                                colors = SliderDefaults.colors(thumbColor = CyberCyan, activeTrackColor = CyberCyan),
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text("Green Screen Chroma Backdrop", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                Switch(
                                    checked = draft.isGreenScreen,
                                    onCheckedChange = { v -> onUpdateDraft { it.copy(isGreenScreen = v) } },
                                    colors = SwitchDefaults.colors(checkedTrackColor = NeonGreen),
                                )
                            }
                            TextButton(
                                onClick = { onUpdateDraft { it.copy(brightness = 0f, contrast = 1f, saturation = 1f, isGreenScreen = false) } },
                            ) {
                                Text("Reset Grade", color = ElectricBlue)
                            }
                        }
                    }
                }
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        SectionTitle("Overlay VFX Stack")
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(CricketStudioCatalog.vfxEffects) { fx ->
                                StudioChip(
                                    label = fx.name,
                                    selected = fx.id in draft.selectedEffects,
                                    onClick = { onToggleEffect(fx.id) },
                                    accent = Color(fx.accentHex),
                                )
                            }
                        }
                    }
                }
            } else {
                // Audio, SFX & Captions
                item {
                    Surface(
                        color = StudioSurface,
                        border = BorderStroke(1.dp, StudioBorder),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.Rounded.Subtitles, null, tint = NeonGreen)
                                Text("Text & Captions Overlay", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                            }
                            OutlinedTextField(
                                value = draft.captionText,
                                onValueChange = { v -> onUpdateDraft { it.copy(captionText = v) } },
                                placeholder = { Text("e.g., KING STRIKES AGAIN • 108m SIX") },
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = NeonGreen,
                                    unfocusedBorderColor = StudioBorder,
                                    focusedTextColor = TextPrimary,
                                    unfocusedTextColor = TextPrimary,
                                ),
                                modifier = Modifier.fillMaxWidth().testTag("editor_caption_input"),
                            )
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.Rounded.MusicNote, null, tint = ElectricBlue)
                                Text("Background Music", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                            }
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(CricketStudioCatalog.musicTracks) { track ->
                                    StudioChip(
                                        label = track,
                                        selected = draft.musicTrack == track,
                                        onClick = { onUpdateDraft { it.copy(musicTrack = track) } },
                                        accent = ElectricBlue,
                                    )
                                }
                            }
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.Rounded.Layers, null, tint = CyberCyan)
                                Text("Cricket Sound Effects (SFX)", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                            }
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(CricketStudioCatalog.sfxTracks) { sfx ->
                                    StudioChip(
                                        label = sfx,
                                        selected = draft.sfxTrack == sfx,
                                        onClick = { onUpdateDraft { it.copy(sfxTrack = sfx) } },
                                        accent = CyberCyan,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item {
                NeonGradientButton(
                    text = "Export / Share Project",
                    onClick = { showExportDialog = true },
                    icon = Icons.Rounded.FileDownload,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("editor_bottom_export_button"),
                )
                Spacer(Modifier.height(16.dp))
            }
        }
    }

    if (showExportDialog) {
        val summary = """
            CricketMotion AI Project Brief
            Title: ${draft.title}
            Format: ${draft.aspectRatio} · ${draft.durationSec}s · ${draft.resolution}
            Effects: ${draft.selectedEffects.joinToString(", ")}
            Camera: ${draft.cameraMovement}
            Music: ${draft.musicTrack}
            Watermark-free: ${if (userProfile.watermarkFreeEnabled) "Eligible (Pro Studio)" else "Standard Watermark"}
            Prompt: ${draft.prompt}
        """.trimIndent()

        AlertDialog(
            onDismissRequest = { showExportDialog = false },
            containerColor = StudioSurfaceElevated,
            title = { Text("Export & Share", color = TextPrimary, style = MaterialTheme.typography.headlineSmall) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    NoticeBanner(
                        text = "MP4 encoding requires a connected render backend. Nothing is auto-saved or auto-published to your device.",
                        isWarning = true,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        CricketStudioCatalog.resolutions.forEach { res ->
                            StudioChip(
                                label = res,
                                selected = draft.resolution == res,
                                onClick = { onUpdateDraft { it.copy(resolution = res) } },
                                accent = NeonGreen,
                            )
                        }
                    }
                    Text(
                        text = if (userProfile.watermarkFreeEnabled) "Watermark-free export enabled (Pro Studio preview)." else "Free Studio includes a subtle CricketMotion watermark on rendered exports.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = {
                                clipboard.setText(AnnotatedString(summary))
                                onNotify("Project brief copied for Instagram Reels / YouTube Shorts / WhatsApp")
                            },
                            border = BorderStroke(1.dp, StudioBorder),
                            modifier = Modifier.weight(1f),
                        ) {
                            Icon(Icons.Rounded.ContentCopy, null, modifier = Modifier.size(16.dp), tint = ElectricBlue)
                            Spacer(Modifier.width(4.dp))
                            Text("Copy Brief", maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = {
                                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_TEXT, summary)
                                }
                                context.startActivity(Intent.createChooser(sendIntent, "Share project brief"))
                            },
                            border = BorderStroke(1.dp, ElectricBlue),
                            modifier = Modifier.weight(1f),
                        ) {
                            Icon(Icons.Rounded.Share, null, modifier = Modifier.size(16.dp), tint = NeonGreen)
                            Spacer(Modifier.width(4.dp))
                            Text("Share", maxLines = 1)
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showExportDialog = false
                        onSaveProject()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = NeonGreen, contentColor = OnNeonGreen),
                ) {
                    Text("Save Project Draft")
                }
            },
            dismissButton = {
                TextButton(onClick = { showExportDialog = false }) {
                    Text("Close", color = TextSecondary)
                }
            },
        )
    }
}

@Composable
private fun TimelineTrackRow(
    trackLabel: String,
    clipText: String,
    accent: Color,
    segments: Int,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = trackLabel,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = accent,
            modifier = Modifier.width(48.dp),
        )
        Row(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            repeat(segments) { idx ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(28.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(accent.copy(alpha = 0.22f))
                        .padding(horizontal = 8.dp),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    Text(
                        text = if (segments > 1) "Clip ${idx + 1}" else clipText,
                        style = MaterialTheme.typography.labelSmall,
                        color = TextPrimary,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}
