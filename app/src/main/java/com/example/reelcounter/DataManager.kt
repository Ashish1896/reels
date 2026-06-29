package com.example.reelcounter

import android.content.Context
import android.content.SharedPreferences
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object DataManager {
    private const val PREF_NAME = "reel_counter_prefs"
    private const val KEY_LAST_DATE = "last_date"
    private const val KEY_IG_COUNT = "ig_count"
    private const val KEY_YT_COUNT = "yt_count"
    private const val KEY_OVERLAY_ENABLED = "overlay_enabled"
    private const val KEY_DARK_MODE = "dark_mode"
    private const val KEY_SUPABASE_URL = "supabase_url"
    private const val KEY_SUPABASE_KEY = "supabase_key"
    private const val KEY_SYNC_STATUS = "sync_status"

    private const val DEFAULT_SUPABASE_URL = "https://rfegnaltnbuykioucwvc.supabase.co"
    private const val DEFAULT_SUPABASE_KEY = "sb_publishable_SWlres9WgZHdnGJTYQHiAA_idPy1TrY"

    private lateinit var prefs: SharedPreferences

    fun init(context: Context) {
        prefs = context.applicationContext.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        checkAndResetDaily()
    }

    private fun getTodayDateString(): String {
        return SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
    }

    fun checkAndResetDaily() {
        val today = getTodayDateString()
        val lastDate = prefs.getString(KEY_LAST_DATE, "")
        if (lastDate != today) {
            prefs.edit()
                .putString(KEY_LAST_DATE, today)
                .putInt(KEY_IG_COUNT, 0)
                .putInt(KEY_YT_COUNT, 0)
                .apply()
        }
    }

    fun incrementInstagramCount(context: Context) {
        checkAndResetDaily()
        val current = prefs.getInt(KEY_IG_COUNT, 0)
        prefs.edit().putInt(KEY_IG_COUNT, current + 1).apply()
        SupabaseManager.autoSync(context)
    }

    fun incrementYouTubeCount(context: Context) {
        checkAndResetDaily()
        val current = prefs.getInt(KEY_YT_COUNT, 0)
        prefs.edit().putInt(KEY_YT_COUNT, current + 1).apply()
        SupabaseManager.autoSync(context)
    }

    fun getInstagramCount(): Int {
        checkAndResetDaily()
        return prefs.getInt(KEY_IG_COUNT, 0)
    }

    fun getYouTubeCount(): Int {
        checkAndResetDaily()
        return prefs.getInt(KEY_YT_COUNT, 0)
    }

    fun getTotalTodayCount(): Int {
        return getInstagramCount() + getYouTubeCount()
    }

    var isOverlayEnabled: Boolean
        get() = prefs.getBoolean(KEY_OVERLAY_ENABLED, true)
        set(value) = prefs.edit().putBoolean(KEY_OVERLAY_ENABLED, value).apply()

    var isDarkMode: Boolean
        get() = prefs.getBoolean(KEY_DARK_MODE, true)
        set(value) = prefs.edit().putBoolean(KEY_DARK_MODE, value).apply()

    var supabaseUrl: String
        get() = prefs.getString(KEY_SUPABASE_URL, DEFAULT_SUPABASE_URL) ?: DEFAULT_SUPABASE_URL
        set(value) = prefs.edit().putString(KEY_SUPABASE_URL, value).apply()

    var supabaseKey: String
        get() = prefs.getString(KEY_SUPABASE_KEY, DEFAULT_SUPABASE_KEY) ?: DEFAULT_SUPABASE_KEY
        set(value) = prefs.edit().putString(KEY_SUPABASE_KEY, value).apply()

    var syncStatus: String
        get() = prefs.getString(KEY_SYNC_STATUS, "Not Synced") ?: "Not Synced"
        set(value) = prefs.edit().putString(KEY_SYNC_STATUS, value).apply()
}
