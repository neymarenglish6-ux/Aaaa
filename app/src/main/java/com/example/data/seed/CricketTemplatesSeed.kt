package com.example.data.seed

import com.example.data.db.TemplateEntity

data class VfxEffectSpec(
    val id: String,
    val name: String,
    val category: String,
    val description: String,
    val accentHex: Long,
)

data class PlayerPreset(
    val name: String,
    val nickname: String,
    val role: String,
    val signatureAction: String,
    val jerseyAccent: Long,
    val isCustomUpload: Boolean = false,
)

object CricketStudioCatalog {
    val durations = listOf(5, 10, 15, 20, 30)
    val aspectRatios = listOf("9:16", "16:9", "1:1")
    val resolutions = listOf("720p", "1080p", "4K")
    val animationStyles = listOf(
        "Cinematic Slow Motion",
        "Power Batting Drive",
        "Thunder Bowling Run-Up",
        "Stadium Sprint",
        "Victory Roar Celebration",
        "Tunnel Hero Entry",
        "Helicopter Finish",
        "Diving Boundary Save",
    )
    val cameraPresets = listOf(
        "Dynamic Orbit 360",
        "Low-Angle Hero Push",
        "Drone Stadium Sweep",
        "Handheld Chase Cam",
        "Bullet-Time Freeze Pan",
        "Macro Bat-Ball Impact",
        "Crane Reveal Ascent",
        "Whip-Pan Action Cut",
    )
    val lightingPresets = listOf(
        "Stadium Floodlight Blue",
        "Emerald Turf Rim Light",
        "Golden Hour Dust Haze",
        "Obsidian Dramatic Noir",
        "Electric Cyber Storm",
        "Pyro Amber Flare",
    )
    val shotStyles = listOf(
        "Broadcast Cinema 65mm",
        "Anamorphic Sports Film",
        "Ultra Slow-Mo 1000fps",
        "Editorial Poster Motion",
        "Match-Day Promo Cut",
        "Vertical Reel Punch",
    )
    val musicTracks = listOf(
        "Stadium Anthem Pulse (128 BPM)",
        "Yorker Drop Bass (140 BPM)",
        "Crowd Roar Risers (118 BPM)",
        "Victory Orchestral Brass (104 BPM)",
        "Neon Pitch Trap (135 BPM)",
        "Classic Test Match Strings (88 BPM)",
    )
    val sfxTracks = listOf(
        "Willow Crack Impact",
        "Stumps Cartwheel Shatter",
        "60K Crowd Eruption",
        "Thunder Whoosh Riser",
        "Camera Shutter Burst",
        "Pyro Boom Hit",
    )

    val playerPresets = listOf(
        PlayerPreset("Virat Kohli", "King", "Top-Order Batter", "Aggressive cover drive & fist pump", 0xFF1E88FF),
        PlayerPreset("MS Dhoni", "Thala", "Finisher & Keeper", "Calm helicopter finish under lights", 0xFFFFB020),
        PlayerPreset("Rohit Sharma", "Hitman", "Opening Batter", "Effortless pull shot over mid-wicket", 0xFF00D9F5),
        PlayerPreset("Hardik Pandya", "Clutch", "All-Rounder", "Power lofted six & walk-off glare", 0xFF22F57A),
        PlayerPreset("Jasprit Bumrah", "Boom", "Pace Spearhead", "Toe-crushing yorker with sling action", 0xFF56B0FF),
        PlayerPreset("Shubman Gill", "Prince", "Opening Batter", "Crisp straight drive into the sightscreen", 0xFF72FFA9),
        PlayerPreset("Sachin Tendulkar", "Master", "Cricket Legend", "Text-book straight drive & sky salute", 0xFFFFC857),
        PlayerPreset("Custom Player", "Upload", "Your Photo", "Preserve uploaded portrait in stadium scene", 0xFF22F57A, isCustomUpload = true),
    )

    val vfxEffects = listOf(
        VfxEffectSpec("fire", "Fire", "Elemental", "Rising stadium embers & golden flame edge glow", 0xFFFF6B2C),
        VfxEffectSpec("lightning", "Lightning", "Elemental", "Electric blue arcs dancing around the subject", 0xFF1E88FF),
        VfxEffectSpec("thunder", "Thunder", "Elemental", "Storm flashes & deep atmospheric blue pulse", 0xFF56B0FF),
        VfxEffectSpec("smoke", "Smoke", "Atmosphere", "Rolling turf fog & floodlight volumetric mist", 0xFF8EA7CC),
        VfxEffectSpec("neon", "Neon", "Stylized", "Crisp neon green & electric blue contour rim", 0xFF22F57A),
        VfxEffectSpec("glitch", "Glitch", "Digital", "Broadcast signal slice & kinetic scan flicker", 0xFF00D9F5),
        VfxEffectSpec("rgb", "RGB", "Digital", "Chromatic red/blue/green edge split on impact", 0xFF42F5C8),
        VfxEffectSpec("flash", "Flash", "Transition", "Crisp paparazzi shutter burst on beat drops", 0xFFFFFFFF),
        VfxEffectSpec("zoom", "Zoom", "Motion", "Punch-in hero zoom synced to ball contact", 0xFF56B0FF),
        VfxEffectSpec("camera_shake", "Camera Shake", "Motion", "Micro handheld tremor during six celebrations", 0xFFFFB020),
        VfxEffectSpec("motion_blur", "Motion Blur", "Motion", "High-speed horizontal streaks for fast deliveries", 0xFF72FFA9),
        VfxEffectSpec("rotation_3d", "3D Rotation", "Motion", "Subtle perspective tilt & orbital depth drift", 0xFF1E88FF),
        VfxEffectSpec("cinematic_lighting", "Cinematic Lighting", "Grade", "Deep obsidian shadows with warm key beams", 0xFFFFC857),
        VfxEffectSpec("particles", "Particles", "Atmosphere", "Floating golden sparks & chalk dust motes", 0xFF22F57A),
        VfxEffectSpec("stadium_lights", "Stadium Lights", "Atmosphere", "Rotating floodlight lens flares & volumetric rays", 0xFF00D9F5),
        VfxEffectSpec("explosion_vfx", "Explosion VFX", "Fictional", "Stylized fictional shockwave burst for edits", 0xFFFF4D6A),
        VfxEffectSpec("slow_motion", "Slow Motion", "Timing", "Silky frame-blended hero pacing cadence", 0xFF72FFA9),
    )

    val categories = listOf(
        "King Kohli",
        "Thala",
        "Hitman",
        "IPL",
        "World Cup",
        "Cricket Attitude",
        "Six Celebration",
        "Bowling Action",
        "Cricket Motivation",
        "Fan Edit",
        "Cricket Status",
        "Cinematic Entry",
        "Cricket News",
    )

    fun buildSeedTemplates(): List<TemplateEntity> {
        val titlesByCategory = mapOf(
            "King Kohli" to listOf(
                "Cover Drive Royalty", "Chasing Master Pulse", "Fist Pump Roar", "Century Salute 65mm",
                "Neon Crown Entry", "Aggressive Stare Cut", "Boundary Line Stride", "Night Final Focus",
            ),
            "Thala" to listOf(
                "Helicopter Finish Gold", "Cool Captain Walk", "Lightning Stumping FX", "No-Look Run Out",
                "Finisher Last Over", "Yellow Storm Entry", "Calm Before Six", "Wicketkeeper Reflex",
            ),
            "Hitman" to listOf(
                "Pull Shot Thunder", "Hitman Opening Surge", " effortless Lofted Six", "Double Hundred Echo",
                "Captain Tunnel Walk", "Crowd Wave Anthem", "Blue Powerplay Cut", "High-Angle Drive",
            ),
            "IPL" to listOf(
                "Powerplay Spark Intro", "T20 Fireworks Finale", "Super Over Tension", "Dugout Roar Montage",
                "Draft Day Reveal", "Night Stadium Aerial", "Boundary LED Sweep", "Trophy Lift Slow-Mo",
            ),
            "World Cup" to listOf(
                "Global Arena Anthem", "Anthem Lineup Pan", "Final Over Heartbeat", "Confetti Rain Hero",
                "Knockout Pressure Cut", "Flag Reflections 4K", "Champion Walkout", "Historic Chase Frame",
            ),
            "Cricket Attitude" to listOf(
                "Helmet Tap Swag", "Slow-Mo Walk Off", "Glare Through Grill", "Cold Celebration Edit",
                "Bat Flip Impact", "Chalk Dust Stance", "Neon Bass Drop", "Zero Fear Entry",
            ),
            "Six Celebration" to listOf(
                "Into The Night Sky", "Second Tier Launch", "Roof Shot Shockwave", "Crowd Catch Frenzy",
                "108m Distance Graphic", "Bat Crack Thunder", "Fire Trail Arc", "Replay Flashback",
            ),
            "Bowling Action" to listOf(
                "Yorker Stump Cartwheel", "Seam Position Macro", "Bouncer Whip-Pan", "Swing Under Lights",
                "Sprint To Crease", "Spin Drift Illusion", "Fiery Send-Off", "Death Over Precision",
            ),
            "Cricket Motivation" to listOf(
                "5AM Nets Grind", "Comeback Story Reel", "Unbreakable Focus", "Rain To Glory",
                "Practice Till Sunset", "Heartbeat To Century", "Rise From Collapse", "Mindset Of Legends",
            ),
            "Fan Edit" to listOf(
                "Velocity Beat Sync", "Glitch RGB Tribute", "Dual Frame Legacy", "Flash Cut Mashup",
                "Neon Outline Poster", "Stadium Echo Reel", "Ultra Crisp 1:1 Loop", "Split Screen Rivalry",
            ),
            "Cricket Status" to listOf(
                "15s WhatsApp Roar", "Clean Night Quote", "Vertical Hero Loop", "Subtitled Fire Edit",
                "Match Day Countdown", "Minimal Turf Glow", "Crowd Noise Drop", "Quick Toss Hype",
            ),
            "Cinematic Entry" to listOf(
                "Smoke Tunnel Reveal", "Floodlight Silhouette", "Crane Pitch Descend", "Jersey Back Orbit",
                "Thunder Step Walk", "Pyro Corridor Shot", "Anamorphic Lens Flare", "Stadium Gate Open",
            ),
            "Cricket News" to listOf(
                "Breaking Match Flash", "Post-Match Stat Card", "Squad Announcement", "Headline Ticker Cut",
                "Record Broken Alert", "Pitch Report Aerial", "Playing XI Spotlight", "Series Recap Reel",
            ),
        )

        val imageCycle = listOf("stadium", "batter", "ball", "pitch")
        val ratioCycle = listOf("9:16", "16:9", "1:1")
        val durationCycle = listOf(10, 15, 20, 30, 5)
        val result = mutableListOf<TemplateEntity>()
        var index = 1

        categories.forEachIndexed { catIdx, category ->
            val titles = titlesByCategory[category].orEmpty()
            titles.forEachIndexed { itemIdx, rawTitle ->
                val title = rawTitle.replaceFirstChar { it.uppercase() }.trim()
                val ratio = when {
                    category == "Cricket Status" || category == "Fan Edit" -> "9:16"
                    category == "Cricket News" && itemIdx % 2 == 0 -> "16:9"
                    else -> ratioCycle[(catIdx + itemIdx) % ratioCycle.size]
                }
                val duration = when (category) {
                    "Cricket Status" -> listOf(10, 15)[itemIdx % 2]
                    "Cinematic Entry" -> listOf(10, 15, 20)[itemIdx % 3]
                    else -> durationCycle[(catIdx + itemIdx) % durationCycle.size]
                }
                val fx1 = vfxEffects[(catIdx * 2 + itemIdx) % vfxEffects.size].id
                val fx2 = vfxEffects[(catIdx * 3 + itemIdx + 5) % vfxEffects.size].id
                val fx3 = vfxEffects[(catIdx + itemIdx * 2 + 9) % vfxEffects.size].id
                val camera = cameraPresets[(catIdx + itemIdx) % cameraPresets.size]
                val style = animationStyles[(catIdx + itemIdx * 2) % animationStyles.size]
                val lighting = lightingPresets[(catIdx + itemIdx) % lightingPresets.size]
                val imageKey = imageCycle[(catIdx + itemIdx) % imageCycle.size]
                val id = "tpl_${index.toString().padStart(3, '0')}"
                result += TemplateEntity(
                    id = id,
                    title = title,
                    category = category,
                    subtitle = "$style · $camera",
                    durationSec = duration,
                    aspectRatio = ratio,
                    cameraPreset = camera,
                    animationStyle = style,
                    effectsCsv = listOf(fx1, fx2, fx3).distinct().joinToString(","),
                    promptBlueprint = "Cinematic $category reel featuring $title. $style under $lighting, $camera, crisp turf reflections, broadcast sports realism, clearly synthetic VFX accents ($fx1, $fx2), $ratio frame.",
                    imageKey = imageKey,
                    isTrending = itemIdx == 0 && catIdx < 8,
                    isPremium = itemIdx >= 6,
                    isCustomAdmin = false,
                    usesCount = 1400 + ((catIdx * 173 + itemIdx * 419) % 8500),
                )
                index++
            }
        }
        return result
    }
}
