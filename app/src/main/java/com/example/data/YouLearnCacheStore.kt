package com.example.data

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import java.io.File

/**
 * Local persistent session & JSON response cache on device storage.
 * Keeps the student signed in across restarts and serves the last fetched real data offline.
 */
class YouLearnCacheStore(private val context: Context) {
    private val prefs = context.getSharedPreferences("youlearn_session_v2", Context.MODE_PRIVATE)
    private val cacheDir = File(context.filesDir, "youlearn_cache").apply { mkdirs() }

    var sessionToken: String?
        get() = prefs.getString("session_token", null)?.takeIf { it.isNotBlank() }
        set(value) {
            prefs.edit().apply {
                if (value.isNullOrBlank()) remove("session_token") else putString("session_token", value)
            }.apply()
        }

    var savedUserJson: String?
        get() = prefs.getString("saved_user_json", null)?.takeIf { it.isNotBlank() }
        set(value) {
            prefs.edit().apply {
                if (value.isNullOrBlank()) remove("saved_user_json") else putString("saved_user_json", value)
            }.apply()
        }

    val hasSavedSession: Boolean
        get() = !sessionToken.isNullOrBlank() && !savedUserJson.isNullOrBlank()

    fun putCache(key: String, rawJson: String) {
        runCatching {
            val safe = key.replace(Regex("[^a-zA-Z0-9_-]"), "_")
            File(cacheDir, "$safe.json").writeText(rawJson, Charsets.UTF_8)
        }
    }

    fun getCache(key: String): String? {
        return runCatching {
            val safe = key.replace(Regex("[^a-zA-Z0-9_-]"), "_")
            val file = File(cacheDir, "$safe.json")
            if (file.exists() && file.length() > 0L) file.readText(Charsets.UTF_8) else null
        }.getOrNull()
    }

    fun clearPrivateSession() {
        sessionToken = null
        savedUserJson = null
        listOf(
            "notifications",
            "messages",
            "streak",
            "study_me",
            "wallet",
            "profile",
            "saved_videos"
        ).forEach { key ->
            runCatching { File(cacheDir, "$key.json").delete() }
        }
    }

    fun isOnline(): Boolean {
        val cm = context.getSystemService(ConnectivityManager::class.java) ?: return false
        val network = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(network) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
            caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
    }

    companion object {
        const val KEY_FEED = "feed"
        const val KEY_HIGHLIGHTS = "highlights"
        const val KEY_LIVE_CLASSES = "live_classes"
        const val KEY_STORIES = "stories"
        const val KEY_EDU_HOME = "edu_home"
        const val KEY_EDU_TEACHERS = "edu_teachers"
        const val KEY_SHORTS = "shorts_feed"
        const val KEY_REELS = "reels"
        const val KEY_QUIZZES = "quizzes"
        const val KEY_STUDY_CATALOG = "study_catalog"
        const val KEY_STUDY_ME = "study_me"
        const val KEY_STREAK = "streak"
        const val KEY_NOTIFICATIONS = "notifications"
        const val KEY_MESSAGES = "messages"
        const val KEY_WALLET = "wallet"
        const val KEY_PROFILE = "profile"
        const val KEY_TRENDING = "trending"
    }
}
