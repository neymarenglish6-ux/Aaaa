package com.example.ui.screens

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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.data.db.JobEntity
import com.example.data.db.ReportEntity
import com.example.data.db.TemplateEntity
import com.example.data.prefs.UserProfileState
import com.example.data.seed.CricketStudioCatalog
import com.example.ui.components.NeonGradientButton
import com.example.ui.components.NoticeBanner
import com.example.ui.components.SectionTitle
import com.example.ui.components.StatusBadge
import com.example.ui.components.StudioChip
import com.example.ui.components.StudioScreenHeader
import com.example.ui.theme.AmberNotice
import com.example.ui.theme.CoralError
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.ObsidianBase
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.StudioSurfaceElevated
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun AdminScreen(
    templates: List<TemplateEntity>,
    jobs: List<JobEntity>,
    reports: List<ReportEntity>,
    userProfile: UserProfileState,
    onUnlock: (String) -> Boolean,
    onLock: () -> Unit,
    onAddTemplate: (String, String, Int, String, List<String>, String) -> Unit,
    onDeleteTemplate: (String) -> Unit,
    onAdjustCredits: (Int) -> Unit,
    onResolveReport: (String) -> Unit,
    onUpdateProviderNote: (String) -> Unit,
    onBack: (() -> Unit)? = null,
) {
    var pinInput by remember { mutableStateOf("") }
    var pinError by remember { mutableStateOf(false) }
    var section by remember { mutableIntStateOf(0) }

    var newTitle by remember { mutableStateOf("") }
    var newCategory by remember { mutableStateOf(CricketStudioCatalog.categories.first()) }
    var newRatio by remember { mutableStateOf("9:16") }
    var newDuration by remember { mutableIntStateOf(15) }
    var newPrompt by remember { mutableStateOf("") }
    var providerNote by remember(userProfile.configuredVideoProvider) { mutableStateOf(userProfile.configuredVideoProvider) }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = NeonGreen,
        unfocusedBorderColor = StudioBorder,
        focusedTextColor = TextPrimary,
        unfocusedTextColor = TextPrimary,
        focusedContainerColor = StudioSurface,
        unfocusedContainerColor = StudioSurface,
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBase),
    ) {
        StudioScreenHeader(
            title = "Admin Panel",
            subtitle = if (userProfile.isAdminUnlocked) "Studio management console" else "Protected access required",
            onBack = onBack,
            trailing = {
                if (userProfile.isAdminUnlocked) {
                    IconButton(onClick = onLock) {
                        Icon(Icons.Rounded.Lock, "Lock admin panel", tint = AmberNotice)
                    }
                }
            },
        )

        if (!userProfile.isAdminUnlocked) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Surface(
                    color = StudioSurfaceElevated,
                    border = BorderStroke(1.dp, StudioBorder),
                    shape = RoundedCornerShape(22.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Icon(Icons.Rounded.Lock, null, tint = ElectricBlue, modifier = Modifier.size(38.dp))
                        Text("Unlock Studio Admin", style = MaterialTheme.typography.headlineSmall, color = TextPrimary)
                        Text(
                            "Local offline demo PIN: 2026. Production deployments use role-based Firebase Auth claims.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                        )
                        OutlinedTextField(
                            value = pinInput,
                            onValueChange = {
                                pinInput = it
                                pinError = false
                            },
                            label = { Text("Admin PIN") },
                            visualTransformation = PasswordVisualTransformation(),
                            singleLine = true,
                            isError = pinError,
                            colors = fieldColors,
                            modifier = Modifier.fillMaxWidth().testTag("admin_pin_input"),
                        )
                        if (pinError) {
                            Text("Incorrect PIN. Try 2026.", color = CoralError, style = MaterialTheme.typography.bodySmall)
                        }
                        NeonGradientButton(
                            text = "Unlock Console",
                            onClick = {
                                if (!onUnlock(pinInput)) pinError = true
                            },
                            icon = Icons.Rounded.LockOpen,
                            modifier = Modifier.fillMaxWidth().testTag("admin_unlock_button"),
                        )
                    }
                }
            }
            return@Column
        }

        val sections = listOf("Templates", "API & Users", "Jobs & Reports")
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            sections.forEachIndexed { idx, label ->
                StudioChip(
                    label = label,
                    selected = section == idx,
                    onClick = { section = idx },
                    modifier = Modifier.weight(1f).testTag("admin_tab_$idx"),
                )
            }
        }

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.fillMaxSize(),
        ) {
            when (section) {
                0 -> {
                    item {
                        Surface(
                            color = StudioSurface,
                            border = BorderStroke(1.dp, StudioBorder),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                SectionTitle("Add New Cricket Template")
                                OutlinedTextField(
                                    value = newTitle,
                                    onValueChange = { newTitle = it },
                                    label = { Text("Template Title") },
                                    singleLine = true,
                                    colors = fieldColors,
                                    modifier = Modifier.fillMaxWidth().testTag("admin_tpl_title_input"),
                                )
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    items(CricketStudioCatalog.categories) { cat ->
                                        StudioChip(
                                            label = cat,
                                            selected = newCategory == cat,
                                            onClick = { newCategory = cat },
                                            accent = ElectricBlue,
                                        )
                                    }
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    listOf(5, 10, 15, 30).forEach { sec ->
                                        StudioChip(
                                            label = "${sec}s",
                                            selected = newDuration == sec,
                                            onClick = { newDuration = sec },
                                        )
                                    }
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    CricketStudioCatalog.aspectRatios.forEach { r ->
                                        StudioChip(
                                            label = r,
                                            selected = newRatio == r,
                                            onClick = { newRatio = r },
                                            accent = NeonGreen,
                                        )
                                    }
                                }
                                OutlinedTextField(
                                    value = newPrompt,
                                    onValueChange = { newPrompt = it },
                                    label = { Text("Prompt Blueprint") },
                                    minLines = 2,
                                    colors = fieldColors,
                                    modifier = Modifier.fillMaxWidth(),
                                )
                                NeonGradientButton(
                                    text = "Publish Template",
                                    onClick = {
                                        onAddTemplate(newTitle, newCategory, newDuration, newRatio, listOf("neon", "particles"), newPrompt)
                                        newTitle = ""
                                        newPrompt = ""
                                    },
                                    icon = Icons.Rounded.Add,
                                    modifier = Modifier.fillMaxWidth().testTag("admin_add_template_button"),
                                )
                            }
                        }
                    }

                    val customTemplates = templates.filter { it.isCustomAdmin }
                    item {
                        SectionTitle("Custom Admin Templates (${customTemplates.size} · Total ${templates.size})")
                    }
                    items(customTemplates, key = { it.id }) { tpl ->
                        Surface(
                            color = StudioSurfaceElevated,
                            border = BorderStroke(1.dp, StudioBorder),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(tpl.title, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                    Text("${tpl.category} · ${tpl.durationSec}s · ${tpl.aspectRatio}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                }
                                IconButton(onClick = { onDeleteTemplate(tpl.id) }) {
                                    Icon(Icons.Rounded.DeleteOutline, "Delete template", tint = CoralError)
                                }
                            }
                        }
                    }
                }

                1 -> {
                    item {
                        NoticeBanner(
                            text = "Honest API monitor: Gemini AI Logic & external Video Generation endpoints are NOT connected.",
                            isWarning = true,
                        )
                    }
                    item {
                        Surface(
                            color = StudioSurface,
                            border = BorderStroke(1.dp, StudioBorder),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                SectionTitle("AI Models & API Connections")
                                StatusRow("Firebase AI Logic (Gemini)", "DISCONNECTED", AmberNotice)
                                StatusRow("Firebase Auth & Firestore", "DECLINED", AmberNotice)
                                StatusRow("Image-to-Video Provider", "NOT CONFIGURED", CoralError)
                                StatusRow("Text-to-Video Provider", "NOT CONFIGURED", CoralError)
                                StatusRow("Audio / TTS Provider", "SAMPLE MODE", AmberNotice)
                                OutlinedTextField(
                                    value = providerNote,
                                    onValueChange = { providerNote = it },
                                    label = { Text("Planned Server Provider Endpoint Label") },
                                    singleLine = true,
                                    colors = fieldColors,
                                    modifier = Modifier.fillMaxWidth(),
                                )
                                OutlinedButton(
                                    onClick = { onUpdateProviderNote(providerNote) },
                                    border = BorderStroke(1.dp, ElectricBlue),
                                    modifier = Modifier.fillMaxWidth().height(48.dp),
                                ) {
                                    Text("Save Provider Note", color = ElectricBlue)
                                }
                            }
                        }
                    }
                    item {
                        Surface(
                            color = StudioSurface,
                            border = BorderStroke(1.dp, StudioBorder),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                SectionTitle("Local Creator & Credits")
                                Text("${userProfile.displayName} (${userProfile.plan})", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                Text("Balance: ${userProfile.credits} preview credits", style = MaterialTheme.typography.bodyMedium, color = NeonGreen)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedButton(
                                        onClick = { onAdjustCredits(25) },
                                        border = BorderStroke(1.dp, NeonGreen),
                                        modifier = Modifier.weight(1f).height(48.dp).testTag("admin_add_credits_button"),
                                    ) {
                                        Text("+25 Credits", color = NeonGreen)
                                    }
                                    OutlinedButton(
                                        onClick = { onAdjustCredits(-10) },
                                        border = BorderStroke(1.dp, CoralError),
                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = CoralError),
                                        modifier = Modifier.weight(1f).height(48.dp),
                                    ) {
                                        Text("-10 Credits")
                                    }
                                }
                            }
                        }
                    }
                }

                2 -> {
                    item { SectionTitle("Generation Jobs (${jobs.size})") }
                    if (jobs.isEmpty()) {
                        item { Text("No jobs submitted yet.", style = MaterialTheme.typography.bodySmall, color = TextSecondary) }
                    } else {
                        items(jobs, key = { it.id }) { job ->
                            Surface(
                                color = StudioSurfaceElevated,
                                border = BorderStroke(1.dp, StudioBorder),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text(job.projectTitle, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                        StatusBadge(job.status, AmberNotice)
                                    }
                                    Text("${job.id} · ${job.mode} · ${job.durationSec}s · ${job.aspectRatio}", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                                }
                            }
                        }
                    }

                    item { SectionTitle("Content Reports (${reports.size})") }
                    if (reports.isEmpty()) {
                        item { Text("No reports submitted yet.", style = MaterialTheme.typography.bodySmall, color = TextSecondary) }
                    } else {
                        items(reports, key = { it.id }) { rpt ->
                            Surface(
                                color = StudioSurface,
                                border = BorderStroke(1.dp, StudioBorder),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                        Text(rpt.subject, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                        Text("${rpt.category} · ${rpt.details.ifBlank { "No extra notes" }}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                        StatusBadge(rpt.status, if (rpt.status == "RESOLVED") NeonGreen else AmberNotice)
                                    }
                                    if (rpt.status != "RESOLVED") {
                                        IconButton(onClick = { onResolveReport(rpt.id) }) {
                                            Icon(Icons.Rounded.CheckCircle, "Mark resolved", tint = NeonGreen)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatusRow(label: String, status: String, color: androidx.compose.ui.graphics.Color) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = TextPrimary, modifier = Modifier.weight(1f))
        Spacer(Modifier.width(8.dp))
        StatusBadge(status, color)
    }
}
