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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.db.TemplateEntity
import com.example.data.seed.CricketStudioCatalog
import com.example.ui.components.NeonGradientButton
import com.example.ui.components.StatusBadge
import com.example.ui.components.StudioChip
import com.example.ui.components.StudioDrawableImage
import com.example.ui.components.StudioScreenHeader
import com.example.ui.components.drawableForKey
import com.example.ui.theme.AmberNotice
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.ObsidianBase
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.StudioSurfaceElevated
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TemplatesScreen(
    templates: List<TemplateEntity>,
    favoriteIds: Set<String>,
    onToggleFavorite: (String) -> Unit,
    onApplyTemplate: (TemplateEntity) -> Unit,
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }
    var previewTemplate by remember { mutableStateOf<TemplateEntity?>(null) }

    val allCategories = remember { listOf("All", "Favorites") + CricketStudioCatalog.categories }

    val filtered by remember(templates, searchQuery, selectedCategory, favoriteIds) {
        derivedStateOf {
            templates.filter { tpl ->
                val matchesCat = when (selectedCategory) {
                    "All" -> true
                    "Favorites" -> tpl.id in favoriteIds
                    else -> tpl.category.equals(selectedCategory, ignoreCase = true)
                }
                val q = searchQuery.trim()
                val matchesQuery = q.isEmpty() ||
                    tpl.title.contains(q, ignoreCase = true) ||
                    tpl.category.contains(q, ignoreCase = true) ||
                    tpl.effectsCsv.contains(q, ignoreCase = true)
                matchesCat && matchesQuery
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBase),
    ) {
        StudioScreenHeader(
            title = "Cricket Templates",
            subtitle = "${filtered.size} of ${templates.size} templates ready to apply",
        )

        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Search Kohli, Thala, Yorker, Fire...") },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = TextSecondary) },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { searchQuery = "" }) {
                        Icon(Icons.Rounded.Close, contentDescription = "Clear search", tint = TextSecondary)
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = NeonGreen,
                unfocusedBorderColor = StudioBorder,
                focusedTextColor = TextPrimary,
                unfocusedTextColor = TextPrimary,
                focusedContainerColor = StudioSurface,
                unfocusedContainerColor = StudioSurface,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .testTag("templates_search_input"),
        )

        Spacer(Modifier.height(10.dp))

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(allCategories) { category ->
                StudioChip(
                    label = category,
                    selected = selectedCategory == category,
                    onClick = { selectedCategory = category },
                    accent = if (category == "Favorites") NeonGreen else ElectricBlue,
                    modifier = Modifier.testTag("template_cat_${category.replace(" ", "_").lowercase()}"),
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        if (filtered.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Rounded.FavoriteBorder, null, tint = TextSecondary, modifier = Modifier.size(40.dp))
                    Text("No matching templates", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                    Text(
                        if (selectedCategory == "Favorites") "Tap the heart on any template to save favorites."
                        else "Try clearing filters or searching another cricket category.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                    )
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 168.dp),
                contentPadding = PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize(),
            ) {
                items(filtered, key = { it.id }) { tpl ->
                    val isFav = tpl.id in favoriteIds
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { previewTemplate = tpl }
                            .testTag("template_card_${tpl.id}"),
                        color = StudioSurface,
                        border = BorderStroke(1.dp, StudioBorder),
                        shape = RoundedCornerShape(16.dp),
                    ) {
                        Column {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(112.dp),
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
                                            Brush.verticalGradient(listOf(Color.Transparent, ObsidianVoid.copy(alpha = 0.85f)))
                                        ),
                                )
                                IconButton(
                                    onClick = { onToggleFavorite(tpl.id) },
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .testTag("template_fav_${tpl.id}"),
                                ) {
                                    Icon(
                                        imageVector = if (isFav) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                        contentDescription = "Toggle favorite",
                                        tint = if (isFav) NeonGreen else TextPrimary,
                                    )
                                }
                                Row(
                                    modifier = Modifier
                                        .align(Alignment.BottomStart)
                                        .padding(8.dp),
                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                ) {
                                    StatusBadge("${tpl.durationSec}s", NeonGreen)
                                    StatusBadge(tpl.aspectRatio, ElectricBlue)
                                }
                            }
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = tpl.category,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (tpl.isCustomAdmin) NeonGreen else ElectricBlue,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f),
                                    )
                                    if (tpl.isPremium) {
                                        Text("PRO", style = MaterialTheme.typography.labelSmall, color = AmberNotice)
                                    }
                                }
                                Text(
                                    text = tpl.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = TextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = tpl.cameraPreset,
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

    previewTemplate?.let { tpl ->
        val isFav = tpl.id in favoriteIds
        ModalBottomSheet(
            onDismissRequest = { previewTemplate = null },
            containerColor = StudioSurfaceElevated,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(170.dp)
                        .clip(RoundedCornerShape(18.dp)),
                ) {
                    StudioDrawableImage(
                        resId = drawableForKey(tpl.imageKey),
                        contentDescription = tpl.title,
                        modifier = Modifier.fillMaxSize(),
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Brush.verticalGradient(listOf(Color.Transparent, ObsidianVoid.copy(alpha = 0.85f)))),
                    )
                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        StatusBadge(tpl.category, ElectricBlue)
                        StatusBadge("${tpl.durationSec}s", NeonGreen)
                        StatusBadge(tpl.aspectRatio, Color.White)
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(tpl.title, style = MaterialTheme.typography.headlineSmall, color = TextPrimary)
                        Text(tpl.subtitle, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    }
                    IconButton(onClick = { onToggleFavorite(tpl.id) }) {
                        Icon(
                            imageVector = if (isFav) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                            contentDescription = "Favorite template",
                            tint = if (isFav) NeonGreen else TextPrimary,
                        )
                    }
                }
                Surface(
                    color = StudioSurface,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, StudioBorder),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Prompt Blueprint", style = MaterialTheme.typography.labelMedium, color = ElectricBlue)
                        Text(tpl.promptBlueprint, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        Spacer(Modifier.height(2.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            tpl.effects.forEach { fx -> StatusBadge(fx.replace("_", " "), NeonGreen) }
                        }
                    }
                }
                NeonGradientButton(
                    text = "Apply Template",
                    onClick = {
                        previewTemplate = null
                        onApplyTemplate(tpl)
                    },
                    icon = Icons.Rounded.PlayArrow,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("sheet_apply_template_button"),
                )
            }
        }
    }
}
