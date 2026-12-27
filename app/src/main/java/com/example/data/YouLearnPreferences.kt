package com.example.data

import android.content.Context
import android.content.SharedPreferences

/**
 * Lightweight persistent preferences helper storing user settings,
 * streak state, points balance, saved IDs, and study progress across restarts.
 */
class YouLearnPreferences(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("youlearn_prefs_v1", Context.MODE_PRIVATE)

    var isDarkMode: Boolean
        get() = prefs.getBoolean("dark_mode", false)
        set(value) = prefs.edit().putBoolean("dark_mode", value).apply()

    var language: AppLang
        get() = if (prefs.getString("lang", "ar") == "en") AppLang.EN else AppLang.AR
        set(value) = prefs.edit().putString("lang", if (value == AppLang.EN) "en" else "ar").apply()

    var personalityMode: PersonalityMode
        get() = runCatching {
            PersonalityMode.valueOf(prefs.getString("personality", PersonalityMode.EDUCATIONAL.name)!!)
        }.getOrDefault(PersonalityMode.EDUCATIONAL)
        set(value) = prefs.edit().putString("personality", value.name).apply()

    var pointsBalance: Int
        get() = prefs.getInt("points_balance", 460)
        set(value) = prefs.edit().putInt("points_balance", value).apply()

    var streakDays: Int
        get() = prefs.getInt("streak_days", 5)
        set(value) = prefs.edit().putInt("streak_days", value).apply()

    var checkedInToday: Boolean
        get() = prefs.getBoolean("checked_in_today", false)
        set(value) = prefs.edit().putBoolean("checked_in_today", value).apply()

    var hasGoldFrame: Boolean
        get() = prefs.getBoolean("gold_frame", false)
        set(value) = prefs.edit().putBoolean("gold_frame", value).apply()

    var userDisplayName: String
        get() = prefs.getString("display_name", "") ?: ""
        set(value) = prefs.edit().putString("display_name", value).apply()

    var userBio: String
        get() = prefs.getString("bio", "") ?: ""
        set(value) = prefs.edit().putString("bio", value).apply()

    var userCity: String
        get() = prefs.getString("city", "") ?: ""
        set(value) = prefs.edit().putString("city", value).apply()

    var autoPlayVideos: Boolean
        get() = prefs.getBoolean("autoplay_videos", true)
        set(value) = prefs.edit().putBoolean("autoplay_videos", value).apply()

    var notificationsEnabled: Boolean
        get() = prefs.getBoolean("notifications_enabled", true)
        set(value) = prefs.edit().putBoolean("notifications_enabled", value).apply()

    var showStoriesBar: Boolean
        get() = prefs.getBoolean("show_stories", true)
        set(value) = prefs.edit().putBoolean("show_stories", value).apply()

    var showStudyMiniCard: Boolean
        get() = prefs.getBoolean("show_study_mini", true)
        set(value) = prefs.edit().putBoolean("show_study_mini", value).apply()

    var showEduShowcase: Boolean
        get() = prefs.getBoolean("show_edu_showcase", true)
        set(value) = prefs.edit().putBoolean("show_edu_showcase", value).apply()

    fun saveStudyTaskProgress(task: StudyTask) {
        val key = "study_task_${task.id}"
        val encoded = listOf(
            if (task.videoWatched) "1" else "0",
            if (task.quizCompleted) "1" else "0",
            task.quizScore.toString(),
            task.quizMaxScore.toString(),
            if (task.reviewedSummary) "1" else "0",
            if (task.consolidationCompleted) "1" else "0",
            task.consolidationScore.toString(),
            task.consolidationMaxScore.toString(),
            task.badgeEarned
        ).joinToString("|")
        prefs.edit().putString(key, encoded).apply()
    }

    fun applyStudyTaskProgress(task: StudyTask): StudyTask {
        val raw = prefs.getString("study_task_${task.id}", null) ?: return task
        val parts = raw.split("|")
        if (parts.size < 9) return task
        return task.copy(
            videoWatched = parts[0] == "1",
            quizCompleted = parts[1] == "1",
            quizScore = parts[2].toIntOrNull() ?: 0,
            quizMaxScore = parts[3].toIntOrNull() ?: 0,
            reviewedSummary = parts[4] == "1",
            consolidationCompleted = parts[5] == "1",
            consolidationScore = parts[6].toIntOrNull() ?: 0,
            consolidationMaxScore = parts[7].toIntOrNull() ?: 0,
            badgeEarned = parts[8]
        )
    }

    fun clearAll() {
        prefs.edit().clear().apply()
    }
}
