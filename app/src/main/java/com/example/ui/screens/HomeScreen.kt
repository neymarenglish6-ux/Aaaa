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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CollectionsBookmark
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.MovieCreation
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SportsCricket
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.db.ProjectEntity
import com.example.data.db.TemplateEntity
import com.example.data.prefs.UserProfileState
import com.example.ui.components.CreditPill
import com.example.ui.components.NeonGradientButton
import com.example.ui.components.NoticeBanner
import com.example.ui.components.SectionTitle
import com.example.ui.components.StatusBadge
import com.example.ui.components.StudioDrawableImage
import com.example.ui.components.drawableForKey
import com.example.ui.theme.AmberNotice
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.ObsidianBase
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.StudioSurfaceElevated
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

private data class QuickToolItem(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val accent: Color,
    val tag: String,
    val onClick: () -> Unit,
)

@Composable
fun HomeScreen(
    templates: List<TemplateEntity>,
    projects: List<ProjectEntity>,
    userProfile: UserProfileState,
    onUploadPhotoReady: (String) -> Unit,
    onOpenCreateTab: (Int) -> Unit,
    onOpenTemplates: () -> Unit,
    onOpenEffects: () -> Unit,
    onOpenPromptStudio: () -> Unit,
    onOpenEditor: () -> Unit,
    onOpenProjects: () -> Unit,
    onOpenAccount: () -> Unit,
    onOpenAdmin: () -> Unit,
    onApplyTemplate: (TemplateEntity) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onOpenProject: (ProjectEntity) -> Unit,
) {
    val context = LocalContext.current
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
                // Non-persistable picker URI is still readable during session.
            }
            onUploadPhotoReady(uri.toString())
        }
    }

    val trending = templates.filter { it.isTrending }.ifEmpty { templates.take(8) }
    val tools = listOf(
        QuickToolItem("Photo to Video", "Animate player photos", Icons.Rounded.AddPhotoAlternate, ElectricBlue, "tool_photo_to_video") { onOpenCreateTab(0) },
        QuickToolItem("AI Player Gen", "7 stars + custom upload", Icons.Rounded.SportsCricket, NeonGreen, "tool_player_gen") { onOpenCreateTab(1) },
        QuickToolItem("Text to Video", "Story & prompt scenes", Icons.Rounded.TextFields, CyberCyan, "tool_text_to_video") { onOpenCreateTab(2) },
        QuickToolItem("VFX Effects", "17 live stadium effects", Icons.Rounded.AutoFixHigh, Color(0xFFFFB020), "tool_vfx_effects", onOpenEffects),
        QuickToolItem("Prompt Studio", "Google Flow-style editor", Icons.Rounded.AutoAwesome, ElectricBlue, "tool_prompt_studio", onOpenPromptStudio),
        QuickToolItem("Video Editor", "Multi-layer timeline", Icons.Rounded.Tune, NeonGreen, "tool_video_editor", onOpenEditor),
        QuickToolItem("My Projects", "${projects.size} saved drafts", Icons.Rounded.FolderOpen, CyberCyan, "tool_projects", onOpenProjects),
        QuickToolItem("Account & Admin", "${userProfile.plan} · Studio", Icons.Rounded.AdminPanelSettings, Color(0xFF8EA7CC), "tool_admin", onOpenAdmin),
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBase),
        contentPadding = PaddingValues(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        // Brand Top Bar
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Brush.linearGradient(listOf(ElectricBlue, NeonGreen))),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SportsCricket,
                        contentDescription = null,
                        tint = ObsidianVoid,
                        modifier = Modifier.size(20.dp),
                    )
                }
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "CricketMotion AI",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary,
                    )
                    Text(
                        text = "AI Sports Video Studio",
                        style = MaterialTheme.typography.labelSmall,
                        color = NeonGreen,
                    )
                }
                CreditPill(credits = userProfile.credits, onClick = onOpenAccount)
                IconButton(
                    onClick = onOpenAccount,
                    modifier = Modifier.testTag("home_account_button"),
                ) {
                    Icon(Icons.Rounded.Person, contentDescription = "My Account", tint = TextPrimary)
                }
            }
        }

        // Cinematic Hero Card
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .height(260.dp)
                    .clip(RoundedCornerShape(24.dp)),
            ) {
                StudioDrawableImage(
                    resId = R.drawable.img_hero_stadium,
                    contentDescription = "Night cricket stadium hero banner",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    ObsidianVoid.copy(alpha = 0.25f),
                                    ObsidianVoid.copy(alpha = 0.65f),
                                    ObsidianVoid.copy(alpha = 0.94f),
                                )
                            )
                        ),
                )
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        StatusBadge("${templates.size.coerceAtLeast(104)} TEMPLATES", NeonGreen)
                        StatusBadge("LOCAL STUDIO", ElectricBlue)
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Upload Photo.\nCreate Cricket Magic.",
                            style = MaterialTheme.typography.displaySmall,
                            color = TextPrimary,
                        )
                        Text(
                            text = "Animate player portraits with stadium VFX, prompts, and a multi-layer timeline.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary,
                            maxLines = 2,
                        )
                        Spacer(Modifier.height(4.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            NeonGradientButton(
                                text = "Generate AI Video",
                                onClick = { onOpenCreateTab(0) },
                                icon = Icons.Rounded.MovieCreation,
                                modifier = Modifier
                                    .weight(1.25f)
                                    .testTag("home_generate_video_button"),
                            )
                            OutlinedButton(
                                onClick = {
                                    photoPicker.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, ElectricBlue.copy(alpha = 0.7f)),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = ObsidianVoid.copy(alpha = 0.55f),
                                    contentColor = TextPrimary,
                                ),
                                contentPadding = PaddingValues(horizontal = 12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(52.dp)
                                    .testTag("home_upload_photo_button"),
                            ) {
                                Icon(Icons.Rounded.AddPhotoAlternate, null, modifier = Modifier.size(18.dp), tint = NeonGreen)
                                Spacer(Modifier.width(6.dp))
                                Text("Upload", maxLines = 1, style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                }
            }
        }

        // Honest Studio Status Banner
        item {
            NoticeBanner(
                text = "Guest Studio Mode · Firebase AI Logic & cloud video API not connected. Drafts, VFX previews & templates work fully on-device.",
                isWarning = false,
                modifier = Modifier.padding(horizontal = 16.dp),
            )
        }

        // Studio Quick Tools Grid (2 columns)
        item {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                SectionTitle(title = "Creator Studio", actionLabel = "All Templates", onAction = onOpenTemplates)
                tools.chunked(2).forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        pair.forEach { item ->
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable(onClick = item.onClick)
                                    .testTag(item.tag),
                                color = StudioSurface,
                                border = BorderStroke(1.dp, StudioBorder),
                                shape = RoundedCornerShape(16.dp),
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(item.accent.copy(alpha = 0.14f)),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(item.icon, contentDescription = null, tint = item.accent, modifier = Modifier.size(22.dp))
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = item.title,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = TextPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Text(
                                            text = item.subtitle,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextSecondary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Trending Cricket Templates Carousel
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SectionTitle(
                    title = "Trending Cricket Templates",
                    actionLabel = "See ${templates.size}",
                    onAction = onOpenTemplates,
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(trending, key = { it.id }) { tpl ->
                        val isFav = tpl.id in userProfile.favoriteTemplateIds
                        Surface(
                            modifier = Modifier
                                .width(204.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .clickable { onApplyTemplate(tpl) }
                                .testTag("trending_template_${tpl.id}"),
                            color = StudioSurface,
                            border = BorderStroke(1.dp, StudioBorder),
                            shape = RoundedCornerShape(18.dp),
                        ) {
                            Column {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(118.dp),
                                ) {
                                    StudioDrawableImage(
                                        resId = drawableForKey(tpl.imageKey),
                                        contentDescription = tpl.title,
                                        modifier = Modifier.fillMaxSize(),
                                    )
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(
                                                Brush.verticalGradient(
                                                    listOf(Color.Transparent, ObsidianVoid.copy(alpha = 0.8f))
                                                )
                                            ),
                                    )
                                    IconButton(
                                        onClick = { onToggleFavorite(tpl.id) },
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .testTag("fav_btn_${tpl.id}"),
                                    ) {
                                        Icon(
                                            imageVector = if (isFav) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                            contentDescription = "Favorite ${tpl.title}",
                                            tint = if (isFav) NeonGreen else TextPrimary,
                                        )
                                    }
                                    Row(
                                        modifier = Modifier
                                            .align(Alignment.BottomStart)
                                            .padding(10.dp),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        StatusBadge("${tpl.durationSec}s", NeonGreen)
                                        StatusBadge(tpl.aspectRatio, ElectricBlue)
                                    }
                                }
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Text(tpl.category, style = MaterialTheme.typography.labelSmall, color = ElectricBlue, maxLines = 1)
                                    Text(tpl.title, style = MaterialTheme.typography.titleSmall, color = TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text("Tap to apply in Studio", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Recent Creations
        item {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                SectionTitle(title = "Recent Creations", actionLabel = "My Projects", onAction = onOpenProjects)
                if (projects.isEmpty()) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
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
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(ElectricBlue.copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(Icons.Rounded.CollectionsBookmark, null, tint = ElectricBlue)
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text("No drafts yet", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                Text(
                                    "Pick a player photo or apply a template to save your first project.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary,
                                )
                            }
                        }
                    }
                } else {
                    projects.take(4).forEach { project ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { onOpenProject(project) }
                                .testTag("recent_project_${project.id}"),
                            color = StudioSurfaceElevated,
                            border = BorderStroke(1.dp, StudioBorder),
                            shape = RoundedCornerShape(16.dp),
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(56.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(ObsidianVoid),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    if (project.mediaUri.isNotBlank()) {
                                        AsyncImage(
                                            model = project.mediaUri,
                                            contentDescription = project.title,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize(),
                                        )
                                    } else {
                                        StudioDrawableImage(
                                            resId = R.drawable.img_studio_pitch,
                                            contentDescription = project.title,
                                            modifier = Modifier.fillMaxSize(),
                                        )
                                    }
                                    Icon(Icons.Rounded.PlayArrow, null, tint = NeonGreen, modifier = Modifier.size(22.dp))
                                }
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Text(project.title, style = MaterialTheme.typography.titleSmall, color = TextPrimary, maxLines = 1)
                                    Text("${project.aspectRatio} · ${project.durationSec}s · ${project.playerName}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                }
                                StatusBadge(
                                    label = if (project.status == "SETUP_REQUIRED") "SETUP" else project.status,
                                    color = if (project.status == "SETUP_REQUIRED") AmberNotice else NeonGreen,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
