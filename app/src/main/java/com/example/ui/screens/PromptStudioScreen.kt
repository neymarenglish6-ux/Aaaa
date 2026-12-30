package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Subtitles
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.seed.CricketStudioCatalog
import com.example.ui.components.NeonGradientButton
import com.example.ui.components.NoticeBanner
import com.example.ui.components.SectionTitle
import com.example.ui.components.StatusBadge
import com.example.ui.components.StudioChip
import com.example.ui.components.StudioScreenHeader
import com.example.ui.theme.CyberCyan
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
fun PromptStudioScreen(
    draft: ActiveDraftState,
    aiState: AiUiState,
    onUpdateDraft: ((ActiveDraftState) -> ActiveDraftState) -> Unit,
    onEnhancePrompt: () -> Unit,
    onSendToCreate: () -> Unit,
    onNotify: (String) -> Unit,
    onBack: (() -> Unit)? = null,
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val refPicker = rememberLauncherForActivityResult(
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

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = ElectricBlue,
        unfocusedBorderColor = StudioBorder,
        focusedTextColor = TextPrimary,
        unfocusedTextColor = TextPrimary,
        focusedLabelColor = ElectricBlue,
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
            title = "AI Prompt Studio",
            subtitle = "Flow-style cricket scene & camera director",
            onBack = onBack,
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                NoticeBanner(
                    text = "Sample Mode · Live Gemini prompt enhancement, image understanding & story scripting require Firebase AI Logic.",
                    isWarning = true,
                )
            }

            // Image Reference Upload
            item {
                Surface(
                    color = StudioSurface,
                    border = BorderStroke(1.dp, StudioBorder),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        if (draft.mediaUri.isNotBlank()) {
                            AsyncImage(
                                model = draft.mediaUri,
                                contentDescription = "Reference frame",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(60.dp)
                                    .clip(RoundedCornerShape(12.dp)),
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Reference Image", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                            Text(
                                if (draft.mediaUri.isBlank()) "Attach JPG, PNG or WEBP for consistency" else "Reference attached for scene planning",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary,
                            )
                        }
                        OutlinedButton(
                            onClick = { refPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                            border = BorderStroke(1.dp, ElectricBlue),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("prompt_ref_picker_button"),
                        ) {
                            Icon(Icons.Rounded.AddPhotoAlternate, null, tint = ElectricBlue, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(if (draft.mediaUri.isBlank()) "Pick" else "Swap", color = TextPrimary)
                        }
                    }
                }
            }

            // Main Prompt + Negative Prompt
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = draft.prompt,
                        onValueChange = { v -> onUpdateDraft { it.copy(prompt = v) } },
                        label = { Text("Master Cinematic Prompt") },
                        placeholder = { Text("Describe the player, stadium, shot moment, weather, lens flare...") },
                        minLines = 4,
                        colors = fieldColors,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("prompt_master_input"),
                    )
                    OutlinedTextField(
                        value = draft.negativePrompt,
                        onValueChange = { v -> onUpdateDraft { it.copy(negativePrompt = v) } },
                        label = { Text("Negative Prompt (Avoid)") },
                        minLines = 2,
                        colors = fieldColors,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("prompt_negative_input"),
                    )
                }
            }

            // Camera Movement Presets
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SectionTitle("Camera Movement")
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(CricketStudioCatalog.cameraPresets) { preset ->
                            StudioChip(
                                label = preset,
                                selected = draft.cameraMovement == preset,
                                onClick = { onUpdateDraft { it.copy(cameraMovement = preset) } },
                                accent = ElectricBlue,
                            )
                        }
                    }
                }
            }

            // Shot Style & Lighting Presets
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SectionTitle("Cinematic Shot Style")
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(CricketStudioCatalog.shotStyles) { style ->
                            StudioChip(
                                label = style,
                                selected = draft.shotStyle == style,
                                onClick = { onUpdateDraft { it.copy(shotStyle = style) } },
                                accent = CyberCyan,
                            )
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                    SectionTitle("Lighting Preset")
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(CricketStudioCatalog.lightingPresets) { light ->
                            StudioChip(
                                label = light,
                                selected = draft.lightingPreset == light,
                                onClick = { onUpdateDraft { it.copy(lightingPreset = light) } },
                                accent = NeonGreen,
                            )
                        }
                    }
                }
            }

            // Character Consistency & Voiceover Language
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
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
                            Icon(Icons.Rounded.VerifiedUser, null, tint = NeonGreen)
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Character Consistency Lock", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                Text("Retain player face, jersey & posture cues across scenes", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            }
                            Switch(
                                checked = draft.preserveIdentity,
                                onCheckedChange = { checked -> onUpdateDraft { it.copy(preserveIdentity = checked) } },
                                colors = SwitchDefaults.colors(checkedTrackColor = NeonGreen),
                            )
                        }
                    }

                    SectionTitle("Voiceover Script Language")
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("English", "Hindi").forEach { lang ->
                            StudioChip(
                                label = lang,
                                selected = draft.voiceoverLang == lang,
                                onClick = { onUpdateDraft { it.copy(voiceoverLang = lang) } },
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }

            // Generate / Regenerate Buttons
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    NeonGradientButton(
                        text = if (aiState is AiUiState.Loading) "Drafting..." else "Enhance Prompt",
                        onClick = onEnhancePrompt,
                        icon = if (aiState is AiUiState.Ready) Icons.Rounded.Refresh else Icons.Rounded.AutoAwesome,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("prompt_enhance_button"),
                    )
                    OutlinedButton(
                        onClick = {
                            clipboard.setText(AnnotatedString(draft.prompt))
                            onNotify("Prompt copied to clipboard")
                        },
                        border = BorderStroke(1.dp, StudioBorder),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .height(52.dp)
                            .testTag("prompt_copy_button"),
                    ) {
                        Icon(Icons.Rounded.ContentCopy, "Copy prompt", tint = TextPrimary)
                    }
                }
            }

            // AI Output Breakdown
            item {
                when (aiState) {
                    is AiUiState.Loading -> {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(20.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            CircularProgressIndicator(color = NeonGreen, strokeWidth = 2.dp, modifier = Modifier.size(22.dp))
                            Spacer(Modifier.width(10.dp))
                            Text("Building sample scene cues...", color = TextSecondary)
                        }
                    }
                    is AiUiState.Error -> {
                        NoticeBanner(text = aiState.message, isWarning = true)
                    }
                    is AiUiState.Ready -> {
                        val res = aiState.result
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            SectionTitle("Scene-by-Scene Plan")
                            res.scenes.forEach { scene ->
                                Surface(
                                    color = StudioSurfaceElevated,
                                    border = BorderStroke(1.dp, StudioBorder),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                            StatusBadge("SCENE ${scene.sceneNumber}", NeonGreen)
                                            StatusBadge(scene.timeRange, ElectricBlue)
                                        }
                                        Text(scene.visualDirection, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                                        Text("Cam: ${scene.cameraMove} · FX: ${scene.vfxCue}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                    }
                                }
                            }

                            Surface(
                                color = StudioSurface,
                                border = BorderStroke(1.dp, StudioBorder),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Icon(Icons.Rounded.GraphicEq, null, tint = ElectricBlue, modifier = Modifier.size(18.dp))
                                        Text("Sample Voiceover (${draft.voiceoverLang})", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                    }
                                    Text(res.voiceoverScript, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                                }
                            }

                            Surface(
                                color = StudioSurface,
                                border = BorderStroke(1.dp, StudioBorder),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Icon(Icons.Rounded.Subtitles, null, tint = NeonGreen, modifier = Modifier.size(18.dp))
                                        Text("Auto Subtitle Cues", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                    }
                                    res.subtitles.forEach { cue ->
                                        Text(cue, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                                    }
                                }
                            }

                            Surface(
                                color = StudioSurface,
                                border = BorderStroke(1.dp, StudioBorder),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Icon(Icons.Rounded.MusicNote, null, tint = CyberCyan, modifier = Modifier.size(18.dp))
                                        Text("AI Music Suggestions", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                    }
                                    res.musicSuggestions.forEach { track ->
                                        Text("• $track", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                    }
                                }
                            }
                        }
                    }
                    AiUiState.Idle -> Unit
                }
            }

            item {
                OutlinedButton(
                    onClick = onSendToCreate,
                    border = BorderStroke(1.dp, NeonGreen),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = NeonGreen),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("prompt_send_to_create_button"),
                ) {
                    Text("Use Prompt in Photo-to-Video")
                }
                Spacer(Modifier.height(12.dp))
            }
        }
    }
}
