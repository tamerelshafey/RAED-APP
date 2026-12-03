package com.example.data.config

import com.example.BuildConfig

/**
 * Central Supabase configuration sourced safely from Secrets Panel via BuildConfig.
 * Sanitizes accidental quotes, whitespace, or missing https scheme.
 */
object SupabaseConfig {
    val url: String = sanitizeUrl(BuildConfig.SUPABASE_URL)
    val anonKey: String = BuildConfig.SUPABASE_ANON_KEY.trim().trim('"', '\'')

    val isConfigured: Boolean
        get() = url.startsWith("https://") &&
            !url.contains("YOUR_PROJECT_ID", ignoreCase = true) &&
            !url.contains("placeholder.supabase.co", ignoreCase = true) &&
            anonKey.isNotBlank() &&
            !anonKey.contains("YOUR_SUPABASE_ANON_KEY", ignoreCase = true)

    val baseRetrofitUrl: String
        get() = if (url.startsWith("http")) "$url/" else "https://placeholder.supabase.co/"

    val maskedUrlForDisplay: String
        get() = if (isConfigured) url else "غير مضبوط في لوحة الأسرار (Secrets)"

    internal fun sanitizeUrl(raw: String): String {
        val cleaned = raw.trim().trim('"', '\'').trimEnd('/')
        if (cleaned.isBlank()) return ""
        return if (cleaned.startsWith("http://") || cleaned.startsWith("https://")) {
            cleaned
        } else {
            "https://$cleaned"
        }
    }
}

/**
 * Canonical PostgREST table names used by RAED.
 */
object SupabaseTableSchema {
    const val PROFILES = "profiles"
    const val PILLAR_PROGRESS = "pillar_progress"
    const val LEARNING_PATHS = "learning_paths"
    const val DAILY_CHALLENGES = "daily_challenges"
    const val USER_BADGES = "user_badges"
    const val COACHING_SESSIONS = "coaching_sessions"
    const val PARENT_CHILDREN = "parent_children"

    val allExpectedTables: List<String> = listOf(
        PROFILES,
        PILLAR_PROGRESS,
        LEARNING_PATHS,
        DAILY_CHALLENGES,
        USER_BADGES,
        COACHING_SESSIONS,
        PARENT_CHILDREN,
    )
}
