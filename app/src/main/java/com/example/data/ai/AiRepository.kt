package com.example.data.ai

import kotlinx.coroutines.delay

data class SceneCue(
    val sceneNumber: Int,
    val timeRange: String,
    val visualDirection: String,
    val cameraMove: String,
    val vfxCue: String,
)

data class PromptEnhancementResult(
    val isSampleMode: Boolean,
    val notice: String,
    val enhancedPrompt: String,
    val negativePrompt: String,
    val scenes: List<SceneCue>,
    val voiceoverScript: String,
    val subtitles: List<String>,
    val musicSuggestions: List<String>,
)

interface AiRepository {
    val isLiveAiConfigured: Boolean

    suspend fun enhanceCricketPrompt(
        basePrompt: String,
        playerName: String,
        durationSec: Int,
        aspectRatio: String,
        cameraPreset: String,
        lightingPreset: String,
        shotStyle: String,
        animationStyle: String,
        effects: List<String>,
        voiceoverLang: String,
    ): PromptEnhancementResult

    suspend fun describeStoryToScenes(
        story: String,
        durationSec: Int,
        voiceoverLang: String,
    ): PromptEnhancementResult
}

/**
 * Sample implementation used when Firebase setup was declined.
 * Live Gemini prompts and image understanding require Firebase AI Logic.
 */
class LocalSampleAiRepository : AiRepository {
    override val isLiveAiConfigured: Boolean = false

    private val sampleNotice =
        "Sample draft output. Connect Firebase AI Logic to enable live Gemini prompt generation and image analysis."

    override suspend fun enhanceCricketPrompt(
        basePrompt: String,
        playerName: String,
        durationSec: Int,
        aspectRatio: String,
        cameraPreset: String,
        lightingPreset: String,
        shotStyle: String,
        animationStyle: String,
        effects: List<String>,
        voiceoverLang: String,
    ): PromptEnhancementResult {
        delay(450)
        val cleanPrompt = basePrompt.trim().ifEmpty {
            "Heroic cricket batter stepping into the spotlight under roaring night floodlights"
        }
        val fxSummary = if (effects.isEmpty()) "stadium_lights, particles" else effects.joinToString(", ")
        val enhanced = buildString {
            append("[SAMPLE DRAFT] ")
            append("$shotStyle sequence ($aspectRatio, ${durationSec}s) featuring $playerName. ")
            append("$cleanPrompt. ")
            append("Motion: $animationStyle with character consistency preserved. ")
            append("Camera: $cameraPreset. Lighting: $lightingPreset. ")
            append("Stylized synthetic VFX layers: $fxSummary. Ultra-crisp dew droplets, deep obsidian shadows, electric blue & neon green rim accents.")
        }

        val segment = (durationSec / 3).coerceAtLeast(2)
        val scenes = listOf(
            SceneCue(
                sceneNumber = 1,
                timeRange = "0s–${segment}s",
                visualDirection = "Atmosphere build: $playerName emerges from misty tunnel toward pitch center.",
                cameraMove = "Low-Angle Hero Push",
                vfxCue = "smoke + stadium_lights",
            ),
            SceneCue(
                sceneNumber = 2,
                timeRange = "${segment}s–${segment * 2}s",
                visualDirection = "Peak action: $animationStyle synced to willow impact and crowd roar.",
                cameraMove = cameraPreset,
                vfxCue = fxSummary,
            ),
            SceneCue(
                sceneNumber = 3,
                timeRange = "${segment * 2}s–${durationSec}s",
                visualDirection = "Signature hold: Victory stare under pulsing blue & neon green floodlights.",
                cameraMove = "Bullet-Time Freeze Pan",
                vfxCue = "particles + slow_motion",
            ),
        )

        val script = if (voiceoverLang == "Hindi") {
            "स्टेडियम की रौशनी में आज फिर इतिहास बनने जा रहा है। हर गेंद पर जोश, हर शॉट पर तूफ़ान — यही है असली क्रिकेट मैजिक!"
        } else {
            "Under the floodlights, pressure turns to electricity. One breath, one swing, sixty thousand voices roaring as history lights up the night."
        }

        val subtitles = if (voiceoverLang == "Hindi") {
            listOf(
                "00:00  स्टेडियम की रौशनी तैयार है...",
                "00:0${segment}  हर शॉट पर तूफ़ान!",
                "00:${(segment * 2).toString().padStart(2, '0')}  यही है क्रिकेट मैजिक।",
            )
        } else {
            listOf(
                "00:00  Floodlights lock on the crease...",
                "00:0${segment}  One swing ignites the stadium!",
                "00:${(segment * 2).toString().padStart(2, '0')}  Feel the CricketMotion pulse.",
            )
        }

        return PromptEnhancementResult(
            isSampleMode = true,
            notice = sampleNotice,
            enhancedPrompt = enhanced,
            negativePrompt = "blurry face, distorted hands, extra bats, garbled jersey text, low-res artifacts, flicker, watermarks",
            scenes = scenes,
            voiceoverScript = script,
            subtitles = subtitles,
            musicSuggestions = listOf(
                "Stadium Anthem Pulse · 128 BPM (Build + Bass Drop)",
                "Yorker Drop Bass · 140 BPM (High-energy montage)",
                "Victory Orchestral Brass · 104 BPM (Emotional legacy)",
            ),
        )
    }

    override suspend fun describeStoryToScenes(
        story: String,
        durationSec: Int,
        voiceoverLang: String,
    ): PromptEnhancementResult {
        return enhanceCricketPrompt(
            basePrompt = story,
            playerName = "Match Hero",
            durationSec = durationSec,
            aspectRatio = "9:16",
            cameraPreset = "Dynamic Orbit 360",
            lightingPreset = "Emerald Turf Rim Light",
            shotStyle = "Broadcast Cinema 65mm",
            animationStyle = "Cinematic Slow Motion",
            effects = listOf("lightning", "particles", "slow_motion"),
            voiceoverLang = voiceoverLang,
        )
    }
}
