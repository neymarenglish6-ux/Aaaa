package com.example.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cricket_templates")
data class TemplateEntity(
    @PrimaryKey val id: String,
    val title: String,
    val category: String,
    val subtitle: String,
    val durationSec: Int,
    val aspectRatio: String,
    val cameraPreset: String,
    val animationStyle: String,
    val effectsCsv: String,
    val promptBlueprint: String,
    val imageKey: String,
    val isTrending: Boolean = false,
    val isPremium: Boolean = false,
    val isCustomAdmin: Boolean = false,
    val usesCount: Int = 1200,
) {
    val effects: List<String>
        get() = effectsCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() }
}

@Entity(tableName = "studio_projects")
data class ProjectEntity(
    @PrimaryKey val id: String,
    val title: String,
    val mode: String,
    val playerName: String,
    val mediaUri: String,
    val prompt: String,
    val negativePrompt: String = "",
    val durationSec: Int = 15,
    val aspectRatio: String = "9:16",
    val animationStyle: String = "Cinematic Slow Motion",
    val cameraMovement: String = "Dynamic Orbit",
    val lightingPreset: String = "Stadium Floodlight Blue",
    val effectsCsv: String = "",
    val captionText: String = "",
    val voiceoverLang: String = "English",
    val voiceoverScript: String = "",
    val musicTrack: String = "Stadium Anthem Pulse",
    val speedFactor: Float = 1.0f,
    val trimStartSec: Float = 0f,
    val trimEndSec: Float = 15f,
    val brightness: Float = 0f,
    val contrast: Float = 1.0f,
    val saturation: Float = 1.0f,
    val isReversed: Boolean = false,
    val isGreenScreen: Boolean = false,
    val isKeyframeEnabled: Boolean = true,
    val status: String = "DRAFT",
    val templateId: String = "",
    val updatedAt: Long = System.currentTimeMillis(),
) {
    val effects: List<String>
        get() = effectsCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() }
}

@Entity(tableName = "generation_jobs")
data class JobEntity(
    @PrimaryKey val id: String,
    val projectId: String,
    val projectTitle: String,
    val mode: String,
    val providerName: String,
    val durationSec: Int,
    val aspectRatio: String,
    val resolution: String,
    val status: String,
    val progressPercent: Int,
    val message: String,
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "content_reports")
data class ReportEntity(
    @PrimaryKey val id: String,
    val subject: String,
    val category: String,
    val details: String,
    val status: String = "OPEN",
    val createdAt: Long = System.currentTimeMillis(),
)
