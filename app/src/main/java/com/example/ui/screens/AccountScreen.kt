package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.prefs.UserProfileState
import com.example.ui.components.NeonGradientButton
import com.example.ui.components.NoticeBanner
import com.example.ui.components.SectionTitle
import com.example.ui.components.StatusBadge
import com.example.ui.components.StudioChip
import com.example.ui.components.StudioScreenHeader
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.ObsidianBase
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.StudioSurfaceElevated
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun AccountScreen(
    userProfile: UserProfileState,
    projectsCount: Int,
    onUpdateName: (String) -> Unit,
    onSwitchPlan: (String) -> Unit,
    onSubmitReport: (String, String, String) -> Unit,
    onOpenAdmin: () -> Unit,
    onOpenFavorites: () -> Unit,
    onBack: (() -> Unit)? = null,
) {
    var nameInput by remember(userProfile.displayName) { mutableStateOf(userProfile.displayName) }
    var reportSubject by remember { mutableStateOf("") }
    var reportDetails by remember { mutableStateOf("") }
    var reportCategory by remember { mutableStateOf("Inappropriate Content") }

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
            title = "My Account",
            subtitle = "Profile, plans, credits & safety controls",
            onBack = onBack,
        )

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.fillMaxSize(),
        ) {
            item {
                NoticeBanner(
                    text = "Google Sign-In & cloud sync require enabling Firebase. You are currently in local Guest Studio mode.",
                    isWarning = false,
                )
            }

            // Profile Card
            item {
                Surface(
                    color = StudioSurfaceElevated,
                    border = BorderStroke(1.dp, StudioBorder),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(54.dp)
                                    .clip(CircleShape)
                                    .background(ElectricBlue.copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(Icons.Rounded.Person, null, tint = ElectricBlue, modifier = Modifier.size(28.dp))
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(userProfile.displayName, style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                                Text(userProfile.email, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            }
                            StatusBadge(userProfile.plan.uppercase(), if (userProfile.plan == "Pro Studio") NeonGreen else ElectricBlue)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                            StatBox("Credits", "${userProfile.credits}", Modifier.weight(1f))
                            StatBox("Projects", "$projectsCount", Modifier.weight(1f))
                            StatBox("Favorites", "${userProfile.favoriteTemplateIds.size}", Modifier.weight(1f))
                        }
                        OutlinedTextField(
                            value = nameInput,
                            onValueChange = { nameInput = it },
                            label = { Text("Creator Display Name") },
                            singleLine = true,
                            colors = fieldColors,
                            modifier = Modifier.fillMaxWidth().testTag("account_name_input"),
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = { onUpdateName(nameInput) },
                                border = BorderStroke(1.dp, NeonGreen),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = NeonGreen),
                                modifier = Modifier.weight(1f).height(48.dp).testTag("account_save_name_button"),
                            ) {
                                Text("Save Profile")
                            }
                            OutlinedButton(
                                onClick = onOpenFavorites,
                                border = BorderStroke(1.dp, StudioBorder),
                                modifier = Modifier.weight(1f).height(48.dp),
                            ) {
                                Text("View Favorites", color = TextPrimary)
                            }
                        }
                    }
                }
            }

            // Plan Switcher
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionTitle("Subscription Structure (Preview)")
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        PlanCard(
                            title = "Free Studio",
                            price = "$0 / mo",
                            bullets = listOf("25 monthly preview credits", "104+ templates access", "Watermarked exports"),
                            selected = userProfile.plan == "Free Studio",
                            onSelect = { onSwitchPlan("Free Studio") },
                            modifier = Modifier.weight(1f),
                        )
                        PlanCard(
                            title = "Pro Studio",
                            price = "Preview Tier",
                            bullets = listOf("Watermark-free ready", "4K target presets", "Priority render queue"),
                            selected = userProfile.plan == "Pro Studio",
                            onSelect = { onSwitchPlan("Pro Studio") },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            // Privacy & Manual Export Policy
            item {
                Surface(
                    color = StudioSurface,
                    border = BorderStroke(1.dp, StudioBorder),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Rounded.Security, null, tint = NeonGreen)
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text("Safe Export & Likeness Policy", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                            Text(
                                "Videos are never auto-downloaded or auto-published. AI-generated cricket scenes are labeled synthetic.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary,
                            )
                        }
                    }
                }
            }

            // Report Content Form
            item {
                Surface(
                    color = StudioSurface,
                    border = BorderStroke(1.dp, StudioBorder),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Rounded.Flag, null, tint = ElectricBlue)
                            Text("Report Content or Issue", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf("Inappropriate Content", "Likeness", "Bug").forEach { cat ->
                                StudioChip(
                                    label = cat,
                                    selected = reportCategory == cat,
                                    onClick = { reportCategory = cat },
                                    accent = ElectricBlue,
                                )
                            }
                        }
                        OutlinedTextField(
                            value = reportSubject,
                            onValueChange = { reportSubject = it },
                            label = { Text("Subject") },
                            singleLine = true,
                            colors = fieldColors,
                            modifier = Modifier.fillMaxWidth().testTag("report_subject_input"),
                        )
                        OutlinedTextField(
                            value = reportDetails,
                            onValueChange = { reportDetails = it },
                            label = { Text("Details") },
                            minLines = 2,
                            colors = fieldColors,
                            modifier = Modifier.fillMaxWidth().testTag("report_details_input"),
                        )
                        OutlinedButton(
                            onClick = {
                                onSubmitReport(reportSubject, reportCategory, reportDetails)
                                reportSubject = ""
                                reportDetails = ""
                            },
                            border = BorderStroke(1.dp, ElectricBlue),
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("report_submit_button"),
                        ) {
                            Text("Submit Report to Admin Queue", color = ElectricBlue)
                        }
                    }
                }
            }

            item {
                NeonGradientButton(
                    text = "Open Protected Admin Panel",
                    onClick = onOpenAdmin,
                    icon = Icons.Rounded.WorkspacePremium,
                    useGreenAccent = false,
                    modifier = Modifier.fillMaxWidth().testTag("account_open_admin_button"),
                )
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun StatBox(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        color = StudioSurface,
        border = BorderStroke(1.dp, StudioBorder),
        shape = RoundedCornerShape(12.dp),
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                if (label == "Credits") Icon(Icons.Rounded.Bolt, null, tint = NeonGreen, modifier = Modifier.size(14.dp))
                Text(value, style = MaterialTheme.typography.titleLarge, color = TextPrimary)
            }
            Text(label, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
        }
    }
}

@Composable
private fun PlanCard(
    title: String,
    price: String,
    bullets: List<String>,
    selected: Boolean,
    onSelect: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        color = if (selected) StudioSurfaceElevated else StudioSurface,
        border = BorderStroke(if (selected) 1.5.dp else 1.dp, if (selected) NeonGreen else StudioBorder),
        shape = RoundedCornerShape(16.dp),
        onClick = onSelect,
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
            Text(price, style = MaterialTheme.typography.labelSmall, color = NeonGreen)
            bullets.forEach { b ->
                Text("• $b", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            }
        }
    }
}
