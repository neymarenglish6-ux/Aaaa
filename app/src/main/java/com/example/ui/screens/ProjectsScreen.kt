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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.db.JobEntity
import com.example.data.db.ProjectEntity
import com.example.ui.components.NeonGradientButton
import com.example.ui.components.StatusBadge
import com.example.ui.components.StudioChip
import com.example.ui.components.StudioDrawableImage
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
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ProjectsScreen(
    projects: List<ProjectEntity>,
    jobs: List<JobEntity>,
    onCreateNew: () -> Unit,
    onOpenProject: (ProjectEntity) -> Unit,
    onDuplicateProject: (ProjectEntity) -> Unit,
    onDeleteProject: (String) -> Unit,
    onRetryJob: (JobEntity) -> Unit,
    onDeleteJob: (String) -> Unit,
    onBack: (() -> Unit)? = null,
) {
    var tab by remember { mutableIntStateOf(0) }
    val fmt = remember { SimpleDateFormat("MMM d, HH:mm", Locale.getDefault()) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBase),
    ) {
        StudioScreenHeader(
            title = "My Projects",
            subtitle = "${projects.size} saved drafts · ${jobs.size} generation jobs",
            onBack = onBack,
            trailing = {
                IconButton(
                    onClick = onCreateNew,
                    modifier = Modifier.testTag("projects_new_button"),
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = "New project", tint = NeonGreen)
                }
            },
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            StudioChip(
                label = "Projects (${projects.size})",
                selected = tab == 0,
                onClick = { tab = 0 },
                modifier = Modifier.weight(1f).testTag("projects_tab_drafts"),
            )
            StudioChip(
                label = "Job Queue (${jobs.size})",
                selected = tab == 1,
                onClick = { tab = 1 },
                accent = ElectricBlue,
                modifier = Modifier.weight(1f).testTag("projects_tab_jobs"),
            )
        }

        if (tab == 0) {
            if (projects.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Icon(Icons.Rounded.FolderOpen, null, tint = TextSecondary, modifier = Modifier.size(44.dp))
                        Text("No projects saved yet", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        Text("Create a Photo-to-Video draft or apply any of the 104+ templates.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        NeonGradientButton(
                            text = "Start New Project",
                            onClick = onCreateNew,
                            icon = Icons.Rounded.Add,
                            modifier = Modifier.testTag("projects_empty_create_button"),
                        )
                    }
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize(),
                ) {
                    items(projects, key = { it.id }) { project ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { onOpenProject(project) }
                                .testTag("project_row_${project.id}"),
                            color = StudioSurface,
                            border = BorderStroke(1.dp, StudioBorder),
                            shape = RoundedCornerShape(16.dp),
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Box(
                                        modifier = Modifier
                                            .size(64.dp)
                                            .clip(RoundedCornerShape(12.dp)),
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
                                    }
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                        Text(project.title, style = MaterialTheme.typography.titleMedium, color = TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text("${project.aspectRatio} · ${project.durationSec}s · ${project.playerName}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                        Text("Updated ${fmt.format(Date(project.updatedAt))}", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                                    }
                                    StatusBadge(
                                        label = if (project.status == "SETUP_REQUIRED") "SETUP" else project.status,
                                        color = if (project.status == "SETUP_REQUIRED") AmberNotice else NeonGreen,
                                    )
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedButton(
                                        onClick = { onOpenProject(project) },
                                        border = BorderStroke(1.dp, ElectricBlue),
                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = ElectricBlue),
                                        modifier = Modifier.weight(1f).height(48.dp),
                                    ) {
                                        Text("Open Editor")
                                    }
                                    IconButton(onClick = { onDuplicateProject(project) }) {
                                        Icon(Icons.Rounded.ContentCopy, "Duplicate project", tint = TextPrimary)
                                    }
                                    IconButton(onClick = { onDeleteProject(project.id) }) {
                                        Icon(Icons.Rounded.DeleteOutline, "Delete project", tint = CoralError)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } else {
            if (jobs.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) {
                    Text("No render jobs queued yet. Generate requests appear here with real status tracking.", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize(),
                ) {
                    items(jobs, key = { it.id }) { job ->
                        Surface(
                            color = StudioSurfaceElevated,
                            border = BorderStroke(1.dp, StudioBorder),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth().testTag("job_row_${job.id}"),
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(job.projectTitle, style = MaterialTheme.typography.titleSmall, color = TextPrimary, maxLines = 1, modifier = Modifier.weight(1f))
                                    StatusBadge(job.status, AmberNotice)
                                }
                                Text("Job ${job.id} · ${job.mode} · ${job.aspectRatio} · ${job.durationSec}s · ${job.resolution}", style = MaterialTheme.typography.labelSmall, color = ElectricBlue)
                                Text(job.message, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedButton(
                                        onClick = { onRetryJob(job) },
                                        border = BorderStroke(1.dp, NeonGreen),
                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = NeonGreen),
                                        modifier = Modifier.weight(1f).height(48.dp),
                                    ) {
                                        Icon(Icons.Rounded.Refresh, null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("Retry Check")
                                    }
                                    IconButton(onClick = { onDeleteJob(job.id) }) {
                                        Icon(Icons.Rounded.DeleteOutline, "Remove job", tint = CoralError)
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
