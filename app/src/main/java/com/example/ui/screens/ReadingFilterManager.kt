package com.example.ui.screens

import android.content.Context
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import com.example.data.preferences.AppPrefStore
import com.example.data.preferences.AppPreferencesManager

object ReadingFilterManager {
    private const val KEY_ACTIVE = "filter_active"
    private const val KEY_INTENSITY = "filter_intensity"
    private const val KEY_COLOR_INDEX = "filter_color_index"

    val filterColors = listOf(
        Color(0xFFF59E0B), // Kehribar
        Color(0xFF8B5A2B), // Sepya
        Color(0xFF4ADE80), // Mint
        Color(0xFF94A3B8), // Gri
        Color(0xFFFDE047)  // Sarı
    )

    // Reactive snapshot states for real-time synchronization across all screens
    val isFilterActiveState = mutableStateOf(false)
    val filterIntensityState = mutableFloatStateOf(0.25f)
    val filterColorIndexState = mutableIntStateOf(0)
    val isReadingScreenActiveState = mutableStateOf(false)

    private var initialized = false

    fun init(context: Context, forceReload: Boolean = false) {
        if (!initialized || forceReload) {
            val prefs = AppPreferencesManager.prefs(context, AppPrefStore.READING_FILTER)
            isFilterActiveState.value = prefs.getBoolean(KEY_ACTIVE, false)
            filterIntensityState.floatValue = prefs.getFloat(KEY_INTENSITY, 0.25f)
            filterColorIndexState.intValue = prefs.getInt(KEY_COLOR_INDEX, 0)
            initialized = true
        }
    }

    fun isActive(context: Context): Boolean {
        init(context)
        return isFilterActiveState.value
    }

    fun setFilterActive(context: Context, active: Boolean) {
        init(context)
        isFilterActiveState.value = active
        AppPreferencesManager.putBoolean(context, KEY_ACTIVE, active, AppPrefStore.READING_FILTER)
    }

    fun getIntensity(context: Context): Float {
        init(context)
        return filterIntensityState.floatValue
    }

    fun setIntensity(context: Context, intensity: Float) {
        init(context)
        filterIntensityState.floatValue = intensity
        AppPreferencesManager.putFloat(context, KEY_INTENSITY, intensity, AppPrefStore.READING_FILTER)
    }

    fun getColorIndex(context: Context): Int {
        init(context)
        return filterColorIndexState.intValue
    }

    fun setColorIndex(context: Context, index: Int) {
        init(context)
        filterColorIndexState.intValue = index
        AppPreferencesManager.putInt(context, KEY_COLOR_INDEX, index, AppPrefStore.READING_FILTER)
    }
}

/**
 * An optimized modifier that draws the reading filter background.
 * By using lambdas for state reads, the state reads are deferred to the Draw Phase,
 * completely bypassing the Recomposition phase during slider drags or active/deactive changes.
 */
fun Modifier.filterBackground(
    shape: Shape = RectangleShape,
    filterActiveProvider: () -> Boolean = { ReadingFilterManager.isFilterActiveState.value && ReadingFilterManager.isReadingScreenActiveState.value },
    filterColorIndexProvider: () -> Int = { ReadingFilterManager.filterColorIndexState.intValue },
    filterIntensityProvider: () -> Float = { ReadingFilterManager.filterIntensityState.floatValue }
): Modifier = this.drawBehind {
    val active = filterActiveProvider()
    val index = filterColorIndexProvider()
    val intensity = filterIntensityProvider()
    val color = if (active && intensity > 0.001f) {
        val filterColor = ReadingFilterManager.filterColors.getOrNull(index) ?: Color.White
        Color(
            red = (1f - intensity) * 1f + intensity * filterColor.red,
            green = (1f - intensity) * 1f + intensity * filterColor.green,
            blue = (1f - intensity) * 1f + intensity * filterColor.blue,
            alpha = 1f
        )
    } else {
        Color.White
    }
    
    if (shape == RectangleShape) {
        drawRect(color)
    } else {
        val outline = shape.createOutline(size, layoutDirection, this)
        drawOutline(outline, color)
    }
}

