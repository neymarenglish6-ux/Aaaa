package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForwardIos
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.ui.components.NoticeBanner
import com.example.ui.components.StudioScreenHeader
import com.example.ui.theme.AmberNotice
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.ObsidianBase
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun StudioHubScreen(
    projectsCount: Int,
    jobsCount: Int,
    reportsCount: Int,
    onOpenPromptStudio: () -> Unit,
    onOpenEffects: () -> Unit,
    onOpenProjects: () -> Unit,
    onOpenAccount: () -> Unit,
    onOpenAdmin: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBase),
    ) {
        StudioScreenHeader(
            title = "Studio Hub",
            subtitle = "Prompt tools, VFX, projects, account & admin",
        )

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize(),
        ) {
            item {
                NoticeBanner(
                    text = "Local Guest Studio active. Connect Firebase for live Gemini AI, Google Sign-In, and cloud Firestore sync.",
                    isWarning = false,
                )
            }

            item {
                HubRow(
                    title = "AI Prompt Studio",
                    subtitle = "Flow-style camera, lighting, negative prompts & scripts",
                    icon = Icons.Rounded.AutoAwesome,
                    accent = ElectricBlue,
                    tag = "hub_prompt_studio",
                    onClick = onOpenPromptStudio,
                )
            }
            item {
                HubRow(
                    title = "AI Effects Studio",
                    subtitle = "Preview & stack 17 stadium VFX overlays live",
                    icon = Icons.Rounded.AutoFixHigh,
                    accent = NeonGreen,
                    tag = "hub_effects_studio",
                    onClick = onOpenEffects,
                )
            }
            item {
                HubRow(
                    title = "My Projects & Jobs",
                    subtitle = "$projectsCount saved drafts · $jobsCount job records",
                    icon = Icons.Rounded.FolderOpen,
                    accent = CyberCyan,
                    tag = "hub_projects",
                    onClick = onOpenProjects,
                )
            }
            item {
                HubRow(
                    title = "My Account",
                    subtitle = "Profile, Free/Pro plans, credits, favorites & reporting",
                    icon = Icons.Rounded.Person,
                    accent = AmberNotice,
                    tag = "hub_account",
                    onClick = onOpenAccount,
                )
            }
            item {
                HubRow(
                    title = "Admin Panel",
                    subtitle = "Manage templates, credits, API status & $reportsCount reports",
                    icon = Icons.Rounded.AdminPanelSettings,
                    accent = Color(0xFF8EA7CC),
                    tag = "hub_admin",
                    onClick = onOpenAdmin,
                )
            }
        }
    }
}

@Composable
private fun HubRow(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    tag: String,
    onClick: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag(tag),
        color = StudioSurface,
        border = BorderStroke(1.dp, StudioBorder),
        shape = RoundedCornerShape(18.dp),
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(24.dp))
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            }
            Icon(Icons.AutoMirrored.Rounded.ArrowForwardIos, null, tint = TextSecondary, modifier = Modifier.size(16.dp))
        }
    }
}
