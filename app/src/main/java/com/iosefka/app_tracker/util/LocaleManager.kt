package com.iosefka.app_tracker.util

import android.content.Context
import android.content.res.Configuration
import java.util.Locale

/**
 * Minimal per-app language override that works on every supported API level
 * (no AppCompat dependency). The chosen tag is persisted synchronously so it can
 * be read from [android.app.Activity.attachBaseContext] before any UI is created.
 */
object LocaleManager {
    private const val PREFS = "locale_prefs"
    private const val KEY = "lang"
    const val SYSTEM = "system"

    val supportedTags = listOf(SYSTEM, "en", "ru")

    fun getPersistedLanguage(context: Context): String =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY, SYSTEM) ?: SYSTEM

    fun setLanguage(context: Context, tag: String) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY, tag)
            .apply()
    }

    /** Returns a context configured with the persisted language, or [context] if following the system. */
    fun wrap(context: Context): Context {
        val tag = getPersistedLanguage(context)
        if (tag == SYSTEM) return context
        val locale = Locale.forLanguageTag(tag)
        Locale.setDefault(locale)
        val config = Configuration(context.resources.configuration)
        config.setLocale(locale)
        return context.createConfigurationContext(config)
    }
}
