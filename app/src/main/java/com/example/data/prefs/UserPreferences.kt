package com.example.data.prefs

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.studioDataStore by preferencesDataStore(name = "cricketmotion_prefs")

data class UserProfileState(
    val displayName: String = "Guest Creator",
    val email: String = "local-guest@cricketmotion.studio",
    val plan: String = "Free Studio",
    val credits: Int = 25,
    val favoriteTemplateIds: Set<String> = emptySet(),
    val watermarkFreeEnabled: Boolean = false,
    val isAdminUnlocked: Boolean = false,
    val configuredVideoProvider: String = "Not Connected (Setup Required)",
    val autoSaveToDevice: Boolean = false,
)

class UserPreferences(private val context: Context) {
    private object Keys {
        val DISPLAY_NAME = stringPreferencesKey("display_name")
        val EMAIL = stringPreferencesKey("email")
        val PLAN = stringPreferencesKey("plan")
        val CREDITS = intPreferencesKey("credits")
        val FAVORITES = stringSetPreferencesKey("favorite_template_ids")
        val WATERMARK_FREE = booleanPreferencesKey("watermark_free")
        val ADMIN_UNLOCKED = booleanPreferencesKey("admin_unlocked")
        val VIDEO_PROVIDER = stringPreferencesKey("video_provider")
    }

    val profileFlow: Flow<UserProfileState> = context.studioDataStore.data.map { prefs ->
        UserProfileState(
            displayName = prefs[Keys.DISPLAY_NAME] ?: "Guest Creator",
            email = prefs[Keys.EMAIL] ?: "local-guest@cricketmotion.studio",
            plan = prefs[Keys.PLAN] ?: "Free Studio",
            credits = prefs[Keys.CREDITS] ?: 25,
            favoriteTemplateIds = prefs[Keys.FAVORITES] ?: emptySet(),
            watermarkFreeEnabled = prefs[Keys.WATERMARK_FREE] ?: false,
            isAdminUnlocked = prefs[Keys.ADMIN_UNLOCKED] ?: false,
            configuredVideoProvider = prefs[Keys.VIDEO_PROVIDER] ?: "Not Connected (Setup Required)",
            autoSaveToDevice = false,
        )
    }

    suspend fun updateDisplayName(name: String) {
        context.studioDataStore.edit { it[Keys.DISPLAY_NAME] = name.trim().ifEmpty { "Guest Creator" } }
    }

    suspend fun toggleFavorite(templateId: String) {
        context.studioDataStore.edit { prefs ->
            val current = prefs[Keys.FAVORITES] ?: emptySet()
            prefs[Keys.FAVORITES] = if (templateId in current) current - templateId else current + templateId
        }
    }

    suspend fun adjustCredits(delta: Int) {
        context.studioDataStore.edit { prefs ->
            val next = ((prefs[Keys.CREDITS] ?: 25) + delta).coerceAtLeast(0)
            prefs[Keys.CREDITS] = next
        }
    }

    suspend fun setPlan(plan: String) {
        context.studioDataStore.edit { prefs ->
            prefs[Keys.PLAN] = plan
            prefs[Keys.WATERMARK_FREE] = plan == "Pro Studio"
        }
    }

    suspend fun setAdminUnlocked(unlocked: Boolean) {
        context.studioDataStore.edit { it[Keys.ADMIN_UNLOCKED] = unlocked }
    }

    suspend fun setVideoProviderLabel(provider: String) {
        context.studioDataStore.edit { it[Keys.VIDEO_PROVIDER] = provider.trim().ifEmpty { "Not Connected (Setup Required)" } }
    }
}
