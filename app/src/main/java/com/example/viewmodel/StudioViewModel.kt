package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.ai.AiRepository
import com.example.data.ai.PromptEnhancementResult
import com.example.data.db.JobEntity
import com.example.data.db.ProjectEntity
import com.example.data.db.ReportEntity
import com.example.data.db.TemplateEntity
import com.example.data.prefs.UserProfileState
import com.example.data.repo.StudioRepository
import com.example.data.seed.CricketStudioCatalog
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

sealed interface AiUiState {
    data object Idle : AiUiState
    data object Loading : AiUiState
    data class Ready(val result: PromptEnhancementResult) : AiUiState
    data class Error(val message: String) : AiUiState
}

data class ActiveDraftState(
    val id: String = "draft_${UUID.randomUUID().toString().take(8)}",
    val title: String = "Stadium Night Edit",
    val mode: String = "PHOTO_TO_VIDEO",
    val playerName: String = "Virat Kohli",
    val mediaUri: String = "",
    val prompt: String = "",
    val negativePrompt: String = "blurry face, distorted hands, extra bats, low resolution, watermark",
    val durationSec: Int = 15,
    val aspectRatio: String = "9:16",
    val resolution: String = "1080p",
    val animationStyle: String = "Cinematic Slow Motion",
    val cameraMovement: String = "Dynamic Orbit 360",
    val lightingPreset: String = "Stadium Floodlight Blue",
    val shotStyle: String = "Broadcast Cinema 65mm",
    val selectedEffects: Set<String> = setOf("lightning", "particles"),
    val captionText: String = "",
    val voiceoverLang: String = "English",
    val voiceoverScript: String = "",
    val musicTrack: String = CricketStudioCatalog.musicTracks.first(),
    val sfxTrack: String = CricketStudioCatalog.sfxTracks.first(),
    val speedFactor: Float = 1.0f,
    val trimStartSec: Float = 0f,
    val trimEndSec: Float = 15f,
    val brightness: Float = 0f,
    val contrast: Float = 1.0f,
    val saturation: Float = 1.0f,
    val isReversed: Boolean = false,
    val isGreenScreen: Boolean = false,
    val isKeyframeEnabled: Boolean = true,
    val templateId: String = "",
    val preserveIdentity: Boolean = true,
)

class StudioViewModel(
    private val repository: StudioRepository,
    val aiRepository: AiRepository,
) : ViewModel() {

    val templates: StateFlow<List<TemplateEntity>> = repository.templates
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val projects: StateFlow<List<ProjectEntity>> = repository.projects
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val jobs: StateFlow<List<JobEntity>> = repository.jobs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val reports: StateFlow<List<ReportEntity>> = repository.reports
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val userProfile: StateFlow<UserProfileState> = repository.userProfile
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserProfileState())

    private val _draft = MutableStateFlow(ActiveDraftState())
    val draft: StateFlow<ActiveDraftState> = _draft.asStateFlow()

    private val _createTabIndex = MutableStateFlow(0)
    val createTabIndex: StateFlow<Int> = _createTabIndex.asStateFlow()

    private val _aiState = MutableStateFlow<AiUiState>(AiUiState.Idle)
    val aiState: StateFlow<AiUiState> = _aiState.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    private val _latestSetupJob = MutableStateFlow<JobEntity?>(null)
    val latestSetupJob: StateFlow<JobEntity?> = _latestSetupJob.asStateFlow()

    fun setCreateTab(index: Int) {
        _createTabIndex.value = index.coerceIn(0, 2)
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    fun showMessage(message: String) {
        _statusMessage.value = message
    }

    fun showMessage(message: String) {
        _statusMessage.value = message
    }

    fun clearLatestSetupJob() {
        _latestSetupJob.value = null
    }

    fun updateDraft(transform: (ActiveDraftState) -> ActiveDraftState) {
        _draft.update(transform)
    }

    fun toggleEffect(effectId: String) {
        _draft.update { state ->
            val updated = if (effectId in state.selectedEffects) {
                state.selectedEffects - effectId
            } else {
                state.selectedEffects + effectId
            }
            state.copy(selectedEffects = updated)
        }
    }

    fun applyTemplate(template: TemplateEntity) {
        _draft.update {
            it.copy(
                id = "draft_${UUID.randomUUID().toString().take(8)}",
                title = template.title,
                prompt = template.promptBlueprint,
                durationSec = template.durationSec,
                trimStartSec = 0f,
                trimEndSec = template.durationSec.toFloat(),
                aspectRatio = template.aspectRatio,
                cameraMovement = template.cameraPreset,
                animationStyle = template.animationStyle,
                selectedEffects = template.effects.toSet(),
                templateId = template.id,
            )
        }
        _statusMessage.value = "Applied \"${template.title}\" template"
    }

    fun openProjectInEditor(project: ProjectEntity) {
        _draft.value = ActiveDraftState(
            id = project.id,
            title = project.title,
            mode = project.mode,
            playerName = project.playerName,
            mediaUri = project.mediaUri,
            prompt = project.prompt,
            negativePrompt = project.negativePrompt,
            durationSec = project.durationSec,
            aspectRatio = project.aspectRatio,
            animationStyle = project.animationStyle,
            cameraMovement = project.cameraMovement,
            lightingPreset = project.lightingPreset,
            selectedEffects = project.effects.toSet(),
            captionText = project.captionText,
            voiceoverLang = project.voiceoverLang,
            voiceoverScript = project.voiceoverScript,
            musicTrack = project.musicTrack,
            speedFactor = project.speedFactor,
            trimStartSec = project.trimStartSec,
            trimEndSec = project.trimEndSec.coerceAtLeast(1f),
            brightness = project.brightness,
            contrast = project.contrast,
            saturation = project.saturation,
            isReversed = project.isReversed,
            isGreenScreen = project.isGreenScreen,
            isKeyframeEnabled = project.isKeyframeEnabled,
            templateId = project.templateId,
        )
    }

    fun startNewDraft() {
        _draft.value = ActiveDraftState()
        _aiState.value = AiUiState.Idle
    }

    fun saveCurrentDraft(status: String = "DRAFT", notify: Boolean = true) {
        val current = _draft.value
        val entity = current.toEntity(status = status)
        viewModelScope.launch {
            repository.saveProject(entity)
            if (notify) {
                _statusMessage.value = "Saved \"${current.title}\" to My Projects"
            }
        }
    }

    fun duplicateProject(project: ProjectEntity) {
        viewModelScope.launch {
            val copy = project.copy(
                id = "proj_${UUID.randomUUID().toString().take(8)}",
                title = "${project.title} (Copy)",
                status = "DRAFT",
                updatedAt = System.currentTimeMillis(),
            )
            repository.saveProject(copy)
            _statusMessage.value = "Duplicated \"${project.title}\""
        }
    }

    fun deleteProject(id: String) {
        viewModelScope.launch {
            repository.deleteProject(id)
            _statusMessage.value = "Project removed"
        }
    }

    /**
     * Records a real generation job without faking video output.
     * Because no cloud video provider is connected yet, the job status is
     * honestly marked SETUP_REQUIRED so users can inspect, retry, or edit locally.
     */
    fun submitVideoGenerationRequest(mode: String) {
        val current = _draft.value
        val title = current.title.ifBlank { "CricketMotion Edit" }
        if (mode == "PHOTO_TO_VIDEO" && current.mediaUri.isBlank()) {
            _statusMessage.value = "Upload a cricket player photo first to prepare Photo-to-Video."
            return
        }
        if (mode == "TEXT_TO_VIDEO" && current.prompt.isBlank()) {
            _statusMessage.value = "Enter a video scene prompt before generating."
            return
        }
        viewModelScope.launch {
            val project = current.copy(title = title, mode = mode).toEntity(status = "SETUP_REQUIRED")
            repository.saveProject(project)
            val jobId = "job_${UUID.randomUUID().toString().take(8)}"
            val job = JobEntity(
                id = jobId,
                projectId = project.id,
                projectTitle = title,
                mode = mode,
                providerName = userProfile.value.configuredVideoProvider,
                durationSec = current.durationSec,
                aspectRatio = current.aspectRatio,
                resolution = current.resolution,
                status = "SETUP_REQUIRED",
                progressPercent = 0,
                message = "No external video-generation backend is configured yet. Your project metadata, prompt, and VFX stack are saved safely.",
            )
            repository.upsertJob(job)
            _latestSetupJob.value = job
        }
    }

    fun retryJob(job: JobEntity) {
        viewModelScope.launch {
            repository.updateJobStatus(
                id = job.id,
                status = "SETUP_REQUIRED",
                message = "Retry checked at ${java.text.SimpleDateFormat("HH:mm:ss", java.util.Locale.getDefault()).format(java.util.Date())}: Video provider API is still not configured.",
                progress = 0,
            )
            _statusMessage.value = "Provider check completed: configure a server-side video API to render ${job.id}."
        }
    }

    fun deleteJob(id: String) {
        viewModelScope.launch { repository.deleteJob(id) }
    }

    fun enhancePromptWithAi() {
        val current = _draft.value
        viewModelScope.launch {
            _aiState.value = AiUiState.Loading
            try {
                val res = aiRepository.enhanceCricketPrompt(
                    basePrompt = current.prompt,
                    playerName = current.playerName,
                    durationSec = current.durationSec,
                    aspectRatio = current.aspectRatio,
                    cameraPreset = current.cameraMovement,
                    lightingPreset = current.lightingPreset,
                    shotStyle = current.shotStyle,
                    animationStyle = current.animationStyle,
                    effects = current.selectedEffects.toList(),
                    voiceoverLang = current.voiceoverLang,
                )
                _draft.update {
                    it.copy(
                        prompt = res.enhancedPrompt,
                        negativePrompt = res.negativePrompt,
                        voiceoverScript = res.voiceoverScript,
                    )
                }
                _aiState.value = AiUiState.Ready(res)
            } catch (e: Exception) {
                _aiState.value = AiUiState.Error(e.localizedMessage ?: "Unable to build prompt draft.")
            }
        }
    }

    fun generateStoryBreakdown(story: String) {
        val current = _draft.value
        viewModelScope.launch {
            _aiState.value = AiUiState.Loading
            try {
                val res = aiRepository.describeStoryToScenes(
                    story = story,
                    durationSec = current.durationSec,
                    voiceoverLang = current.voiceoverLang,
                )
                _draft.update {
                    it.copy(
                        prompt = res.enhancedPrompt,
                        voiceoverScript = res.voiceoverScript,
                    )
                }
                _aiState.value = AiUiState.Ready(res)
            } catch (e: Exception) {
                _aiState.value = AiUiState.Error(e.localizedMessage ?: "Story breakdown failed.")
            }
        }
    }

    fun toggleFavorite(templateId: String) {
        viewModelScope.launch { repository.toggleFavorite(templateId) }
    }

    fun updateDisplayName(name: String) {
        viewModelScope.launch {
            repository.updateDisplayName(name)
            _statusMessage.value = "Profile name updated"
        }
    }

    fun switchPlan(plan: String) {
        viewModelScope.launch {
            repository.setPlan(plan)
            _statusMessage.value = "Preview plan switched to $plan (local mode)"
        }
    }

    fun adjustCredits(delta: Int) {
        viewModelScope.launch {
            repository.adjustCredits(delta)
            _statusMessage.value = if (delta >= 0) "Added $delta local preview credits" else "Deducted ${-delta} credits"
        }
    }

    fun unlockAdmin(pin: String): Boolean {
        return if (pin == "2026") {
            viewModelScope.launch { repository.setAdminUnlocked(true) }
            true
        } else {
            false
        }
    }

    fun lockAdmin() {
        viewModelScope.launch { repository.setAdminUnlocked(false) }
    }

    fun addAdminTemplate(
        title: String,
        category: String,
        durationSec: Int,
        aspectRatio: String,
        effects: List<String>,
        prompt: String,
    ) {
        if (title.isBlank()) {
            _statusMessage.value = "Enter a template title"
            return
        }
        viewModelScope.launch {
            val tpl = TemplateEntity(
                id = "custom_${UUID.randomUUID().toString().take(8)}",
                title = title.trim(),
                category = category,
                subtitle = "Admin Custom · $aspectRatio",
                durationSec = durationSec,
                aspectRatio = aspectRatio,
                cameraPreset = "Dynamic Orbit 360",
                animationStyle = "Cinematic Slow Motion",
                effectsCsv = effects.ifEmpty { listOf("neon", "particles") }.joinToString(","),
                promptBlueprint = prompt.trim().ifEmpty { "Custom cricket edit template: $title ($category, ${durationSec}s)." },
                imageKey = "stadium",
                isTrending = true,
                isPremium = false,
                isCustomAdmin = true,
                usesCount = 1,
            )
            repository.addTemplate(tpl)
            _statusMessage.value = "Template \"${tpl.title}\" published locally"
        }
    }

    fun deleteTemplate(id: String) {
        viewModelScope.launch {
            repository.deleteTemplate(id)
            _statusMessage.value = "Template deleted"
        }
    }

    fun submitReport(subject: String, category: String, details: String) {
        if (subject.isBlank()) {
            _statusMessage.value = "Add a short report title first"
            return
        }
        viewModelScope.launch {
            repository.submitReport(
                ReportEntity(
                    id = "rpt_${UUID.randomUUID().toString().take(8)}",
                    subject = subject.trim(),
                    category = category,
                    details = details.trim(),
                )
            )
            _statusMessage.value = "Report logged for admin review"
        }
    }

    fun resolveReport(id: String) {
        viewModelScope.launch {
            repository.resolveReport(id)
            _statusMessage.value = "Report marked resolved"
        }
    }

    fun updateProviderLabel(provider: String) {
        viewModelScope.launch {
            repository.setVideoProviderLabel(provider)
            _statusMessage.value = "Provider status note updated"
        }
    }

    private fun ActiveDraftState.toEntity(status: String): ProjectEntity = ProjectEntity(
        id = id,
        title = title.ifBlank { "CricketMotion Edit" },
        mode = mode,
        playerName = playerName,
        mediaUri = mediaUri,
        prompt = prompt,
        negativePrompt = negativePrompt,
        durationSec = durationSec,
        aspectRatio = aspectRatio,
        animationStyle = animationStyle,
        cameraMovement = cameraMovement,
        lightingPreset = lightingPreset,
        effectsCsv = selectedEffects.joinToString(","),
        captionText = captionText,
        voiceoverLang = voiceoverLang,
        voiceoverScript = voiceoverScript,
        musicTrack = musicTrack,
        speedFactor = speedFactor,
        trimStartSec = trimStartSec,
        trimEndSec = trimEndSec,
        brightness = brightness,
        contrast = contrast,
        saturation = saturation,
        isReversed = isReversed,
        isGreenScreen = isGreenScreen,
        isKeyframeEnabled = isKeyframeEnabled,
        status = status,
        templateId = templateId,
        updatedAt = System.currentTimeMillis(),
    )

    companion object {
        fun factory(repository: StudioRepository, aiRepository: AiRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return StudioViewModel(repository, aiRepository) as T
                }
            }
    }
}
