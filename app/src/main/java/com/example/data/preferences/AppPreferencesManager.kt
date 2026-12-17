package com.example.data.preferences

import android.content.Context
import android.content.SharedPreferences

/**
 * Enumerates all persistent SharedPreferences stores used across the application.
 * Preserving exact legacy file names guarantees 100% backward compatibility with
 * existing user data and JSON/ZIP backup archives.
 */
enum class AppPrefStore(val fileName: String) {
    MAIN("app_main_prefs"),
    QUICK_ACCESS("app_quick_access_prefs"),
    NOTIFICATIONS("zikir_notifications_prefs"),
    READING_FILTER("reading_filter_prefs"),
    USER_ANNOTATIONS("user_annotations_store")
}

/**
 * Single centralized entry point for reading and writing application preferences.
 * Replaces scattered `context.getSharedPreferences(...)` calls with unified
 * store routing and typed accessors.
 */
object AppPreferencesManager {

    fun prefs(context: Context, store: AppPrefStore = AppPrefStore.MAIN): SharedPreferences {
        return prefsByName(context, store.fileName)
    }

    fun prefsByName(context: Context, fileName: String): SharedPreferences {
        val targetContext = context.applicationContext ?: context
        return targetContext.getSharedPreferences(fileName, Context.MODE_PRIVATE)
    }

    inline fun edit(
        context: Context,
        store: AppPrefStore = AppPrefStore.MAIN,
        commit: Boolean = false,
        action: SharedPreferences.Editor.() -> Unit
    ) {
        val editor = prefs(context, store).edit()
        editor.action()
        if (commit) {
            editor.commit()
        } else {
            editor.apply()
        }
    }

    fun getBoolean(
        context: Context,
        key: String,
        defaultValue: Boolean = false,
        store: AppPrefStore = AppPrefStore.MAIN
    ): Boolean = prefs(context, store).getBoolean(key, defaultValue)

    fun putBoolean(
        context: Context,
        key: String,
        value: Boolean,
        store: AppPrefStore = AppPrefStore.MAIN
    ) = edit(context, store) { putBoolean(key, value) }

    fun getInt(
        context: Context,
        key: String,
        defaultValue: Int = 0,
        store: AppPrefStore = AppPrefStore.MAIN
    ): Int = prefs(context, store).getInt(key, defaultValue)

    fun putInt(
        context: Context,
        key: String,
        value: Int,
        store: AppPrefStore = AppPrefStore.MAIN
    ) = edit(context, store) { putInt(key, value) }

    fun getFloat(
        context: Context,
        key: String,
        defaultValue: Float = 0f,
        store: AppPrefStore = AppPrefStore.MAIN
    ): Float = prefs(context, store).getFloat(key, defaultValue)

    fun putFloat(
        context: Context,
        key: String,
        value: Float,
        store: AppPrefStore = AppPrefStore.MAIN
    ) = edit(context, store) { putFloat(key, value) }

    fun getLong(
        context: Context,
        key: String,
        defaultValue: Long = 0L,
        store: AppPrefStore = AppPrefStore.MAIN
    ): Long = prefs(context, store).getLong(key, defaultValue)

    fun putLong(
        context: Context,
        key: String,
        value: Long,
        store: AppPrefStore = AppPrefStore.MAIN
    ) = edit(context, store) { putLong(key, value) }

    fun getString(
        context: Context,
        key: String,
        defaultValue: String? = null,
        store: AppPrefStore = AppPrefStore.MAIN
    ): String? = prefs(context, store).getString(key, defaultValue)

    fun putString(
        context: Context,
        key: String,
        value: String?,
        store: AppPrefStore = AppPrefStore.MAIN
    ) = edit(context, store) { putString(key, value) }

    fun contains(
        context: Context,
        key: String,
        store: AppPrefStore = AppPrefStore.MAIN
    ): Boolean = prefs(context, store).contains(key)

    fun remove(
        context: Context,
        key: String,
        store: AppPrefStore = AppPrefStore.MAIN
    ) = edit(context, store) { remove(key) }
}
