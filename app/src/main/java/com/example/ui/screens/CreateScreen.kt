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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.MovieCreation
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.SportsCricket
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.seed.CricketStudioCatalog
import com.example.ui.components.NeonGradientButton
import com.example.ui.components.NoticeBanner
import com.example.ui.components.SectionTitle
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
import com.example.viewmodel.AiUiState

@Composable
fun CreateScreen(
    draft: ActiveDraftState,
    selectedTab: Int,
    aiState: AiUiState,
    onSelectTab: (Int) -> Unit,
    onUpdateDraft: ((ActiveDraftState) -> ActiveDraftState) -> Unit,
    onToggleEffect: (String) -> Unit,
    onEnhancePrompt: () -> Unit,
    onGenerateStory: (String) -> Unit,
    onSaveDraft: () -> Unit,
    onSubmitGenerate: (String) -> Unit,
    onOpenEditor: () -> Unit,
) {
    val context = LocalContext.current
    var storyInput by remember { mutableStateOf("") }
    var isPreviewPlaying by remember { mutableStateOf(true) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION,
                )
            } catch (_: SecurityException) {
            }
            onUpdateDraft { it.copy(mediaUri = uri.toString()) }
        }
    }

    val tabs = listOf("Photo to Video", "AI Player", "Text / Story")
    val activeMode = when (selectedTab) {
        0 -> "PHOTO_TO_VIDEO"
        1 -> "AI_PLAYER"
        else -> "TEXT_TO_VIDEO"
    }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = NeonGreen,
        unfocusedBorderColor = StudioBorder,
        focusedTextColor = TextPrimary,
        unfocusedTextColor = TextPrimary,
        focusedLabelColor = NeonGreen,
        unfocusedLabelColor = TextSecondary,
        focusedContainerColor = StudioSurface,
        unfocusedContainerColor = StudioSurface,
        cursorColor = NeonGreen,
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBase),
    ) {
        StudioScreenHeader(
            title = "AI Video Studio",
            subtitle = "Prepare real renders & preview stadium VFX",
            trailing = {
                IconButton(
                    onClick = onSaveDraft,
                    modifier = Modifier.testTag("create_save_draft_button"),
                ) {
                    Icon(Icons.Rounded.Save, contentDescription = "Save draft", tint = NeonGreen)
                }
            },
        )

        // Segmented Mode Tabs
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            tabs.forEachIndexed { idx, label ->
                StudioChip(
                    label = label,
                    selected = selectedTab == idx,
                    onClick = { onSelectTab(idx) },
                    accent = if (idx == 1) NeonGreen else ElectricBlue,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("create_tab_$idx"),
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Live Preview Stage
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center,
                    ) {
                        VfxPreviewStage(
                            mediaUri = draft.mediaUri,
                            fallbackRes = if (selectedTab == 2) R.drawable.img_ball_vfx else R.drawable.img_batter_motion,
                            aspectRatioLabel = draft.aspectRatio,
                            effects = draft.selectedEffects,
                            isPlaying = isPreviewPlaying,
                            captionText = draft.captionText,
                            modifier = Modifier
                                .fillMaxWidth(if (draft.aspectRatio == "9:16") 0.62f else 1f)
                                .clickable { isPreviewPlaying = !isPreviewPlaying },
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        OutlinedButton(
                            onClick = {
                                photoPicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, ElectricBlue),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = TextPrimary),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("create_pick_photo_button"),
                        ) {
                            Icon(Icons.Rounded.AddPhotoAlternate, null, modifier = Modifier.size(18.dp), tint = ElectricBlue)
                            Spacer(Modifier.width(6.dp))
                            Text(if (draft.mediaUri.isBlank()) "Upload Photo" else "Change Photo", maxLines = 1)
                        }
                        if (draft.mediaUri.isNotBlank()) {
                            IconButton(
                                onClick = { onUpdateDraft { it.copy(mediaUri = "") } },
                                modifier = Modifier.testTag("create_clear_photo_button"),
                            ) {
                                Icon(Icons.Rounded.DeleteOutline, "Remove photo", tint = TextSecondary)
                            }
                        }
                        OutlinedButton(
                            onClick = onOpenEditor,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, StudioBorder),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = NeonGreen),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("create_open_editor_button"),
                        ) {
                            Icon(Icons.Rounded.Tune, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Editor")
                        }
                    }
                }
            }

            // Tab-specific panels
            if (selectedTab == 1) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        NoticeBanner(
                            text = "AI-generated player scenes are clearly synthetic. Use authorized player imagery and respect likeness rights.",
                            isWarning = true,
                        )
                        SectionTitle("Select Cricket Player Preset")
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(CricketStudioCatalog.playerPresets) { preset ->
                                val selected = draft.playerName == preset.name
                                Surface(
                                    modifier = Modifier
                                        .width(156.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                        .clickable {
                                            onUpdateDraft {
                                                it.copy(
                                                    playerName = preset.name,
                                                    prompt = if (it.prompt.isBlank()) {
                                                        "${preset.name}: ${preset.signatureAction}, cinematic stadium floodlights, synthetic VFX edit."
                                                    } else {
                                                        it.prompt
                                                    },
                                                )
                                            }
                                            if (preset.isCustomUpload) {
                                                photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                            }
                                        }
                                        .testTag("player_preset_${preset.name.replace(" ", "_").lowercase()}"),
                                    color = if (selected) StudioSurfaceElevated else StudioSurface,
                                    border = BorderStroke(1.dp, if (selected) Color(preset.jerseyAccent) else StudioBorder),
                                    shape = RoundedCornerShape(16.dp),
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Icon(
                                                imageVector = if (preset.isCustomUpload) Icons.Rounded.AddPhotoAlternate else Icons.Rounded.SportsCricket,
                                                contentDescription = null,
                                                tint = Color(preset.jerseyAccent),
                                                modifier = Modifier.size(20.dp),
                                            )
                                            StatusBadge(preset.nickname.uppercase(), Color(preset.jerseyAccent))
                                        }
                                        Text(preset.name, style = MaterialTheme.typography.titleSmall, color = TextPrimary, maxLines = 1)
                                        Text(preset.role, style = MaterialTheme.typography.labelSmall, color = TextSecondary, maxLines = 1)
                                        Text(preset.signatureAction, style = MaterialTheme.typography.bodySmall, color = TextSecondary, maxLines = 2)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (selectedTab == 2) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        SectionTitle("Cricket Story to Video")
                        OutlinedTextField(
                            value = storyInput,
                            onValueChange = { storyInput = it },
                            label = { Text("Describe the cricket moment or story") },
                            placeholder = { Text("e.g., Last ball chase, 6 needed, thunder erupts as the ball clears long-on...") },
                            minLines = 3,
                            colors = fieldColors,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("story_input"),
                        )
                        OutlinedButton(
                            onClick = { onGenerateStory(storyInput) },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, NeonGreen),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = NeonGreen),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("generate_story_scenes_button"),
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Generate Scene Plan (Sample Mode)")
                        }
                    }
                }
            }

            // Project Title + Prompt
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = draft.title,
                        onValueChange = { v -> onUpdateDraft { it.copy(title = v) } },
                        label = { Text("Project Title") },
                        singleLine = true,
                        colors = fieldColors,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("create_title_input"),
                    )
                    OutlinedTextField(
                        value = draft.prompt,
                        onValueChange = { v -> onUpdateDraft { it.copy(prompt = v) } },
                        label = { Text("Scene & Animation Prompt") },
                        placeholder = { Text("Describe batting/bowling action, stadium atmosphere, camera move, lighting...") },
                        minLines = 3,
                        colors = fieldColors,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("create_prompt_input"),
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        OutlinedButton(
                            onClick = onEnhancePrompt,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, ElectricBlue),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = ElectricBlue),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("create_enhance_prompt_button"),
                        ) {
                            if (aiState is AiUiState.Loading) {
                                CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = ElectricBlue)
                            } else {
                                Icon(Icons.Rounded.AutoAwesome, null, modifier = Modifier.size(18.dp))
                            }
                            Spacer(Modifier.width(8.dp))
                            Text("Enhance Prompt (Sample)")
                        }
                    }
                    NoticeBanner(
                        text = "Sample Mode · Live Gemini AI prompt enhancement requires Firebase AI Logic.",
                        isWarning = true,
                    )
                }
            }

            // Duration, Format, Resolution
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SectionTitle("Duration")
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(CricketStudioCatalog.durations) { sec ->
                            StudioChip(
                                label = "${sec}s",
                                selected = draft.durationSec == sec,
                                onClick = { onUpdateDraft { it.copy(durationSec = sec, trimEndSec = sec.toFloat()) } },
                                modifier = Modifier.testTag("duration_${sec}s"),
                            )
                        }
                    }
                    SectionTitle("Aspect Ratio")
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CricketStudioCatalog.aspectRatios.forEach { ratio ->
                            StudioChip(
                                label = ratio,
                                selected = draft.aspectRatio == ratio,
                                onClick = { onUpdateDraft { it.copy(aspectRatio = ratio) } },
                                accent = ElectricBlue,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("ratio_$ratio"),
                            )
                        }
                    }
                    SectionTitle("Target Resolution")
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CricketStudioCatalog.resolutions.forEach { res ->
                            StudioChip(
                                label = res,
                                selected = draft.resolution == res,
                                onClick = { onUpdateDraft { it.copy(resolution = res) } },
                                accent = NeonGreen,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("res_$res"),
                            )
                        }
                    }
                }
            }

            // Animation Style & Identity Preserve
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SectionTitle("Animation Style")
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(CricketStudioCatalog.animationStyles) { style ->
                            StudioChip(
                                label = style,
                                selected = draft.animationStyle == style,
                                onClick = { onUpdateDraft { it.copy(animationStyle = style) } },
                            )
                        }
                    }
                    Surface(
                        color = StudioSurface,
                        border = BorderStroke(1.dp, StudioBorder),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(Icons.Rounded.VerifiedUser, null, tint = NeonGreen, modifier = Modifier.size(20.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Preserve Subject Appearance", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                Text("Keep original face & kit traits consistent in prompt metadata", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            }
                            Switch(
                                checked = draft.preserveIdentity,
                                onCheckedChange = { checked -> onUpdateDraft { it.copy(preserveIdentity = checked) } },
                                colors = SwitchDefaults.colors(checkedTrackColor = NeonGreen),
                            )
                        }
                    }
                }
            }

            // Quick VFX Overlays
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionTitle("VFX Effects (${draft.selectedEffects.size} active)")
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

            // Voiceover Language + Primary Action
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SectionTitle("AI Voiceover Language")
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("English", "Hindi").forEach { lang ->
                            StudioChip(
                                label = lang,
                                selected = draft.voiceoverLang == lang,
                                onClick = { onUpdateDraft { it.copy(voiceoverLang = lang) } },
                                accent = ElectricBlue,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }

                    NeonGradientButton(
                        text = "Generate AI Video (Requires Provider)",
                        onClick = { onSubmitGenerate(activeMode) },
                        icon = Icons.Rounded.MovieCreation,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("create_generate_button"),
                    )

                    Text(
                        text = "No fake video will be shown. Until a cloud video provider is connected, this logs a SETUP_REQUIRED job and saves your project safely.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                    )
                    Spacer(Modifier.height(12.dp))
                }
            }
        }
    }
}
