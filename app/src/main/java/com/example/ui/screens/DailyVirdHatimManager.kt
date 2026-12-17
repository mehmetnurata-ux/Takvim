package com.example.ui.screens

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import com.example.data.preferences.AppPrefStore
import com.example.data.preferences.AppPreferencesManager

data class DailyHizbInfo(
    val cardNumber: Int,
    val dayName: String,
    val shortDayName: String
)

object DailyVirdHatimManager {
    private const val KEY_COMPLETED_HIZBS = "hatim_completed_cards"
    private const val KEY_TOTAL_HATIM_COUNT = "hatim_total_count"
    private const val KEY_LAST_HATIM_DATE = "hatim_last_date"
    private const val KEY_READING_DURATION_SECONDS = "hatim_reading_duration_seconds"

    const val HATIM_DUASI_CARD_NUMBER = 13

    val weeklyHizbs: List<DailyHizbInfo> = listOf(
        DailyHizbInfo(cardNumber = 1, dayName = "Başlangıç", shortDayName = "Başl."),
        DailyHizbInfo(cardNumber = 2, dayName = "Allah'ın (c.c.) Güzel İsimleri", shortDayName = "Esmâ"),
        DailyHizbInfo(cardNumber = 3, dayName = "Peygamber'in (s.a.s.) İsimleri", shortDayName = "Peyg."),
        DailyHizbInfo(cardNumber = 4, dayName = "Niyet", shortDayName = "Niyet"),
        DailyHizbInfo(cardNumber = 5, dayName = "Pazartesi", shortDayName = "Pzt"),
        DailyHizbInfo(cardNumber = 6, dayName = "Salı", shortDayName = "Sal"),
        DailyHizbInfo(cardNumber = 7, dayName = "Çarşamba", shortDayName = "Çar"),
        DailyHizbInfo(cardNumber = 8, dayName = "Perşembe", shortDayName = "Per"),
        DailyHizbInfo(cardNumber = 9, dayName = "Cuma", shortDayName = "Cum"),
        DailyHizbInfo(cardNumber = 10, dayName = "Cumartesi", shortDayName = "Cmt"),
        DailyHizbInfo(cardNumber = 11, dayName = "Pazar", shortDayName = "Paz"),
        DailyHizbInfo(cardNumber = 12, dayName = "Pazartesi - İkinci Bölüm", shortDayName = "Pzt 2"),
        DailyHizbInfo(cardNumber = 13, dayName = "Hatim Duası", shortDayName = "Hatim")
    )

    var completedHizbCards by mutableStateOf<Set<Int>>(emptySet())
        private set

    var totalHatimCount by mutableIntStateOf(0)
        private set

    var lastHatimDateStr by mutableStateOf<String?>(null)
        private set

    var readingDurationSeconds by mutableLongStateOf(0L)
        private set

    private var hasLoaded = false

    fun load(context: Context, force: Boolean = false) {
        if (hasLoaded && !force) return
        hasLoaded = true
        val prefs = AppPreferencesManager.prefs(context, AppPrefStore.MAIN)
        val rawSet = prefs.getString(KEY_COMPLETED_HIZBS, "").orEmpty()
        completedHizbCards = rawSet.split(",")
            .mapNotNull { it.trim().toIntOrNull() }
            .filter { it in 1..HATIM_DUASI_CARD_NUMBER }
            .toSet()
        totalHatimCount = prefs.getInt(KEY_TOTAL_HATIM_COUNT, 0).coerceAtLeast(0)
        lastHatimDateStr = prefs.getString(KEY_LAST_HATIM_DATE, null)?.takeIf { it.isNotBlank() }
        readingDurationSeconds = prefs.getLong(KEY_READING_DURATION_SECONDS, 0L).coerceAtLeast(0L)
    }

    fun getTodayHizb(calendar: Calendar = Calendar.getInstance()): DailyHizbInfo {
        val cardNum = when (calendar.get(Calendar.DAY_OF_WEEK)) {
            Calendar.MONDAY -> 5
            Calendar.TUESDAY -> 6
            Calendar.WEDNESDAY -> 7
            Calendar.THURSDAY -> 8
            Calendar.FRIDAY -> 9
            Calendar.SATURDAY -> 10
            Calendar.SUNDAY -> 11
            else -> 5
        }
        return weeklyHizbs.first { it.cardNumber == cardNum }
    }

    fun isDailyHizbCard(cardNumber: Int?): Boolean = cardNumber != null && cardNumber in 1..HATIM_DUASI_CARD_NUMBER

    fun isHizbCompleted(cardNumber: Int): Boolean = completedHizbCards.contains(cardNumber)

    fun toggleHizbCompleted(context: Context, cardNumber: Int) {
        if (cardNumber !in 1..HATIM_DUASI_CARD_NUMBER) return
        val next = completedHizbCards.toMutableSet()
        if (next.contains(cardNumber)) {
            next.remove(cardNumber)
        } else {
            next.add(cardNumber)
        }
        saveCompletedSet(context, next)
    }

    fun markHizbCompleted(context: Context, cardNumber: Int) {
        if (cardNumber !in 1..HATIM_DUASI_CARD_NUMBER) return
        if (completedHizbCards.contains(cardNumber)) return
        saveCompletedSet(context, completedHizbCards + cardNumber)
    }

    fun incrementReadingSecond(context: Context, persistNow: Boolean = false) {
        load(context)
        readingDurationSeconds += 1L
        if (persistNow) {
            persistReadingDuration(context)
        }
    }

    fun persistReadingDuration(context: Context) {
        AppPreferencesManager.putLong(
            context,
            KEY_READING_DURATION_SECONDS,
            readingDurationSeconds.coerceAtLeast(0L),
            AppPrefStore.MAIN
        )
    }

    fun formatReadingDuration(totalSeconds: Long): String {
        val safeSeconds = totalSeconds.coerceAtLeast(0L)
        val totalMinutes = safeSeconds / 60L
        val hours = totalMinutes / 60L
        val minutes = totalMinutes % 60L
        val seconds = safeSeconds % 60L
        return when {
            hours > 0L -> "$hours sa $minutes dk"
            minutes > 0L -> "$minutes dk"
            seconds > 0L -> "0 dk $seconds sn"
            else -> "0 dk"
        }
    }

    fun completeWeeklyHatimAndReset(context: Context) {
        val nextCount = totalHatimCount + 1
        val nowStr = SimpleDateFormat("dd MMM yyyy", Locale("tr", "TR")).format(Date())
        totalHatimCount = nextCount
        lastHatimDateStr = nowStr
        completedHizbCards = emptySet()
        readingDurationSeconds = 0L
        AppPreferencesManager.edit(context, AppPrefStore.MAIN) {
            putInt(KEY_TOTAL_HATIM_COUNT, nextCount)
            putString(KEY_LAST_HATIM_DATE, nowStr)
            remove(KEY_COMPLETED_HIZBS)
            putLong(KEY_READING_DURATION_SECONDS, 0L)
        }
        clearHatimSectionReadingProgress(context)
    }

    fun resetCurrentWeek(context: Context) {
        completedHizbCards = emptySet()
        readingDurationSeconds = 0L
        AppPreferencesManager.edit(context, AppPrefStore.MAIN) {
            remove(KEY_COMPLETED_HIZBS)
            putLong(KEY_READING_DURATION_SECONDS, 0L)
        }
        clearHatimSectionReadingProgress(context)
    }

    fun resetSingleHizb(context: Context, cardNumber: Int) {
        if (cardNumber !in 1..HATIM_DUASI_CARD_NUMBER) return
        if (completedHizbCards.contains(cardNumber)) {
            saveCompletedSet(context, completedHizbCards - cardNumber)
        }
        clearHatimSectionReadingProgress(context, listOf(cardNumber))
    }

    fun resetTotalHatimCount(context: Context) {
        totalHatimCount = 0
        lastHatimDateStr = null
        AppPreferencesManager.edit(context, AppPrefStore.MAIN) {
            remove(KEY_TOTAL_HATIM_COUNT)
            remove(KEY_LAST_HATIM_DATE)
        }
    }

    private fun clearHatimSectionReadingProgress(
        context: Context,
        cardNumbers: List<Int> = weeklyHizbs.map { it.cardNumber }
    ) {
        val prefs = AppPreferencesManager.prefs(context, AppPrefStore.MAIN)
        val editor = prefs.edit()
        var removedBookmarkAnnotation = false

        cardNumbers.forEach { cardNumber ->
            val key = cardNumber.toString()
            editor.remove("reader_has_visited_$key")
            com.example.ui.components.ReaderContentMode.entries.forEach { mode ->
                editor.remove("reader_last_page_${key}_${mode.storageKey}")
                editor.remove("reader_total_pages_${key}_${mode.storageKey}")
            }
            editor.remove("reading_bookmark_active_$key")
            editor.remove("reading_bookmark_mode_$key")
            editor.remove("reading_bookmark_page_$key")
            editor.remove("reading_bookmark_total_pages_$key")

            val prefix = "${com.example.ui.components.READING_BOOKMARK_ID_PREFIX}$key|"
            if (com.example.ui.components.globalUserAnnotations.removeAll { it.id.startsWith(prefix) }) {
                removedBookmarkAnnotation = true
            }
        }

        val lastReadCard = prefs.getInt("last_read_card_number", -1)
        val lastReadKeyCard = prefs.getString("last_read_zikir_key", null)?.toIntOrNull()
        if (lastReadCard in cardNumbers || lastReadKeyCard in cardNumbers) {
            editor.remove("last_read_zikir_key")
                .remove("last_read_title")
                .remove("last_read_card_number")
                .remove("last_read_custom_zikir_id")
                .remove("last_read_mode")
                .remove("last_read_page")
                .remove("last_read_total_pages")
                .remove("last_read_timestamp")
        }

        editor.apply()

        if (removedBookmarkAnnotation) {
            com.example.ui.components.UserAnnotationStore.save(context)
        }
        com.example.ui.components.bumpReaderProgressRevision()
    }

    private fun saveCompletedSet(context: Context, set: Set<Int>) {
        completedHizbCards = set
        AppPreferencesManager.putString(
            context,
            KEY_COMPLETED_HIZBS,
            set.sorted().joinToString(","),
            AppPrefStore.MAIN
        )
    }
}
