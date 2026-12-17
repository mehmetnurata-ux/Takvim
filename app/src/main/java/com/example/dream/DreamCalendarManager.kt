package com.example.dream

import android.content.Context
import com.example.ui.screens.CategoryDataStore
import com.example.ui.screens.ZikirData
import com.example.ui.screens.ZikirDataStore
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.Year
import java.time.temporal.TemporalAdjusters

enum class HomeCalendarMode(val key: String, val label: String) {
    DAILY("daily", "Günlük"),
    WEEKLY("weekly", "Haftalık"),
    MONTHLY("monthly", "Aylık"),
    YEARLY("yearly", "Yıllık");

    companion object {
        fun fromKey(key: String?): HomeCalendarMode =
            entries.firstOrNull { it.key == key } ?: DAILY
    }
}

data class WeeklyCalendarDaySlot(
    val date: LocalDate,
    val dayOfMonth: Int,
    val weekdayShort: String,
    val weekdayFull: String,
    val monthName: String,
    val cardNumber: Int?,
    val isInYear: Boolean,
    val isToday: Boolean
)

data class WeeklyCalendarCardMeta(
    val weekIndex: Int, // 1..52/53
    val totalWeeks: Int,
    val year: Int,
    val startDate: LocalDate,
    val endDate: LocalDate,
    val rangeTitle: String,
    val days: List<WeeklyCalendarDaySlot>,
    val isCurrentWeek: Boolean,
    val todayCardNumber: Int?
)

data class MonthlyCalendarDaySlot(
    val dayOfMonth: Int,
    val date: LocalDate,
    val weekdayFull: String,
    val cardNumber: Int,
    val isToday: Boolean
)

data class MonthlyCalendarCardMeta(
    val monthIndex: Int, // 1..12
    val year: Int,
    val monthName: String,
    val leadingEmptyDays: Int, // 0..6 (Mon=0..Sun=6)
    val days: List<MonthlyCalendarDaySlot>,
    val isCurrentMonth: Boolean
)

data class YearlyCalendarCardMeta(
    val year: Int,
    val months: List<MonthlyCalendarCardMeta>
)

data class CalendarCardMeta(
    val cardNumber: Int,
    val date: LocalDate,
    val monthIndex: Int, // 1..12
    val monthName: String,
    val dayOfMonth: Int,
    val weekdayName: String,
    val displayTitle: String,
    val subtitle: String,
    val isToday: Boolean
)

object DreamCalendarManager {

    val turkishMonths: List<String> = listOf(
        "Ocak", "Şubat", "Mart", "Nisan", "Mayıs", "Haziran",
        "Temmuz", "Ağustos", "Eylül", "Ekim", "Kasım", "Aralık"
    )

    private val turkishMonthsShort: List<String> = listOf(
        "Oca", "Şub", "Mar", "Nis", "May", "Haz",
        "Tem", "Ağu", "Eyl", "Eki", "Kas", "Ara"
    )

    val turkishWeekdaysShort: List<String> = listOf(
        "Pzt", "Sal", "Çar", "Per", "Cum", "Cmt", "Paz"
    )

    fun turkishWeekdayShort(dayOfWeek: DayOfWeek): String = when (dayOfWeek) {
        DayOfWeek.MONDAY -> "Pzt"
        DayOfWeek.TUESDAY -> "Sal"
        DayOfWeek.WEDNESDAY -> "Çar"
        DayOfWeek.THURSDAY -> "Per"
        DayOfWeek.FRIDAY -> "Cum"
        DayOfWeek.SATURDAY -> "Cmt"
        DayOfWeek.SUNDAY -> "Paz"
    }

    fun turkishWeekday(dayOfWeek: DayOfWeek): String = when (dayOfWeek) {
        DayOfWeek.MONDAY -> "Pazartesi"
        DayOfWeek.TUESDAY -> "Salı"
        DayOfWeek.WEDNESDAY -> "Çarşamba"
        DayOfWeek.THURSDAY -> "Perşembe"
        DayOfWeek.FRIDAY -> "Cuma"
        DayOfWeek.SATURDAY -> "Cumartesi"
        DayOfWeek.SUNDAY -> "Pazar"
    }

    @Volatile
    var isCalendarSeeded: Boolean = false
        private set

    @Volatile
    var seededYear: Int = LocalDate.now().year
        private set

    fun currentYear(): Int = LocalDate.now().year

    fun daysInYear(year: Int = currentYear()): Int = if (Year.isLeap(year.toLong())) 366 else 365

    fun todayCardNumber(today: LocalDate = LocalDate.now()): Int = today.dayOfYear

    fun todayCardNumberIfActive(): Int {
        if (!isCalendarSeeded && ZikirDataStore.zikirDataMap.isEmpty()) return -1
        return todayCardNumber()
    }

    fun getCardMeta(cardNumber: Int, year: Int = seededYear, today: LocalDate = LocalDate.now()): CalendarCardMeta? {
        val totalDays = daysInYear(year)
        if (cardNumber !in 1..totalDays) return null
        val date = LocalDate.ofYearDay(year, cardNumber)
        val monthName = turkishMonths[date.monthValue - 1]
        val weekday = turkishWeekday(date.dayOfWeek)
        val displayTitle = "${date.dayOfMonth} $monthName · $weekday"
        val subtitle = "$monthName ${date.year} · Yılın $cardNumber. Günü"
        return CalendarCardMeta(
            cardNumber = cardNumber,
            date = date,
            monthIndex = date.monthValue,
            monthName = monthName,
            dayOfMonth = date.dayOfMonth,
            weekdayName = weekday,
            displayTitle = displayTitle,
            subtitle = subtitle,
            isToday = date == today
        )
    }

    fun isTodayCard(cardNumber: Int): Boolean {
        if (!isCalendarSeeded) return false
        return cardNumber == todayCardNumber()
    }

    fun hasRecordedDream(data: ZikirData): Boolean {
        return data.userNote.isNotBlank() ||
            data.turkishTranslation.isNotBlank() ||
            data.virtuesAndSecrets.isNotBlank() ||
            data.arabicReading2.isNotBlank() ||
            data.visualNoteImageUris.isNotEmpty()
    }

    fun hasRecordedDream(zikir: com.example.ui.screens.CustomZikir): Boolean {
        return zikir.userNote.isNotBlank() ||
            zikir.turkishTranslation.isNotBlank() ||
            zikir.virtuesAndSecrets.isNotBlank() ||
            zikir.arabicReading2.isNotBlank() ||
            zikir.visualNoteImageUris.isNotEmpty()
    }

    fun buildDefaultCardData(cardNumber: Int, year: Int = seededYear): ZikirData {
        val meta = getCardMeta(cardNumber, year)
            ?: return ZikirData(title = "$cardNumber. Gün")
        return ZikirData(
            title = meta.displayTitle,
            cardSubtitle = meta.subtitle
        )
    }

    /**
     * Populates ZikirDataStore with real calendar day cards (365/366) for the current year.
     * Auto-updates across New Year's while preserving user notes/edits from Room.
     */
    fun ensureYearCardsInitialized(year: Int = currentYear()) {
        val totalDays = daysInYear(year)
        val yearChanged = seededYear != year
        seededYear = year
        for (day in 1..totalDays) {
            val existing = ZikirDataStore.zikirDataMap[day]
            if (existing == null) {
                ZikirDataStore.zikirDataMap[day] = buildDefaultCardData(day, year)
            } else if (yearChanged && !hasRecordedDream(existing)) {
                ZikirDataStore.zikirDataMap[day] = buildDefaultCardData(day, year)
            }
        }
        // Clean up day 366 if transitioning from leap year to non-leap year without user content
        if (totalDays < 366) {
            val day366 = ZikirDataStore.zikirDataMap[366]
            if (day366 != null && !hasRecordedDream(day366)) {
                ZikirDataStore.zikirDataMap.remove(366)
            }
        }
        isCalendarSeeded = true
    }

    fun buildCategoryDayCard(
        meta: CalendarCardMeta,
        data: ZikirData = ZikirDataStore.zikirDataMap[meta.cardNumber] ?: buildDefaultCardData(meta.cardNumber, meta.date.year)
    ): com.example.ui.screens.CustomZikir {
        return com.example.ui.screens.CustomZikir(
            id = "core_esma_${meta.cardNumber}",
            title = data.title?.takeIf { it.isNotBlank() } ?: meta.displayTitle,
            cardSubtitle = data.cardSubtitle?.takeIf { it.isNotBlank() } ?: meta.subtitle,
            customNumber = String.format("%02d", meta.dayOfMonth),
            arabicReading1 = data.arabicReading1,
            arabicReading2 = data.arabicReading2,
            turkishTranslation = data.turkishTranslation,
            virtuesAndSecrets = data.virtuesAndSecrets,
            coverImageUri = data.coverImageUri,
            coverImageUri169 = data.coverImageUri169,
            visualNoteImageUris = data.visualNoteImageUris,
            userNote = data.userNote
        )
    }

    fun buildMonthDayCards(
        monthIndex: Int,
        year: Int = seededYear
    ): MutableList<com.example.ui.screens.CustomZikir> {
        val totalDays = daysInYear(year)
        val result = mutableListOf<com.example.ui.screens.CustomZikir>()
        for (day in 1..totalDays) {
            val meta = getCardMeta(day, year) ?: continue
            if (meta.monthIndex == monthIndex) {
                val existing = ZikirDataStore.zikirDataMap[day] ?: buildDefaultCardData(day, year)
                result.add(buildCategoryDayCard(meta, existing))
            }
        }
        return result
    }

    /**
     * Seeds the 12 monthly categories (Ocak..Aralık) in Kayıtlar — each populated with that month's
     * calendar day cards — and "Özel Günler" in Ezberler. Safe across year rollovers & upgrades.
     */
    fun seedDefaultCategoriesInto(
        context: Context,
        recordsTarget: MutableList<com.example.ui.screens.CategoryItem>,
        memorizationTarget: MutableList<com.example.ui.screens.CategoryItem>,
        year: Int = currentYear()
    ): Boolean {
        val prefs = context.getSharedPreferences("ruya_rehberim_seed_prefs", Context.MODE_PRIVATE)
        val categoriesSeeded = prefs.getBoolean("default_calendar_categories_seeded_v1", false)
        val monthCardsSeeded = prefs.getBoolean("monthly_day_cards_seeded_v2", false)
        val lastMonthYear = prefs.getInt("monthly_day_cards_year", -1)
        val notesTitlesMigrated = prefs.getBoolean("notes_pivot_titles_migrated_v1", false)
        val resetToCustomNotes = prefs.getBoolean("records_reset_to_custom_notes_v1", false)
        var modified = false

        if (!resetToCustomNotes) {
            if (recordsTarget.isNotEmpty()) {
                recordsTarget.clear()
                modified = true
            }
            prefs.edit()
                .putBoolean("records_reset_to_custom_notes_v1", true)
                .putBoolean("default_calendar_categories_seeded_v1", true)
                .putBoolean("monthly_day_cards_seeded_v2", true)
                .putBoolean("notes_pivot_titles_migrated_v1", true)
                .putInt("monthly_day_cards_year", year)
                .apply()
            return modified
        }

        if (!categoriesSeeded) {
            if (memorizationTarget.isEmpty()) {
                memorizationTarget.add(
                    com.example.ui.screens.CategoryItem(
                        name = "Özel Günler",
                        type = "memorization",
                        innerTitle = "Özel günler ve kişisel notlarım"
                    )
                )
                modified = true
            }
            prefs.edit()
                .putBoolean("default_calendar_categories_seeded_v1", true)
                .putBoolean("monthly_day_cards_seeded_v2", true)
                .putBoolean("notes_pivot_titles_migrated_v1", true)
                .putInt("monthly_day_cards_year", year)
                .apply()
            return modified
        }

        // Migrate untouched default Dream innerTitles to Notes innerTitles once without losing user data
        if (!notesTitlesMigrated) {
            for (i in recordsTarget.indices) {
                val cat = recordsTarget[i]
                val monthIdx = turkishMonths.indexOfFirst { it.equals(cat.name.trim(), ignoreCase = true) }
                if (monthIdx in 0..11) {
                    val monthName = turkishMonths[monthIdx]
                    if (cat.innerTitle == "$monthName Rüyaları") {
                        recordsTarget[i] = cat.copy(innerTitle = "$monthName Notları")
                        modified = true
                    }
                }
            }
            for (i in memorizationTarget.indices) {
                val cat = memorizationTarget[i]
                if (cat.innerTitle == "Aktarılan Özel Günler & Rüyalar") {
                    memorizationTarget[i] = cat.copy(innerTitle = "Özel günler ve kişisel notlarım")
                    modified = true
                }
            }
            prefs.edit().putBoolean("notes_pivot_titles_migrated_v1", true).apply()
        }

        // Populate monthly day cards into existing empty month categories (e.g. upgrading from v1)
        // or refresh calendar cards on New Year rollover while preserving user dream notes.
        if (!monthCardsSeeded || lastMonthYear != year) {
            for (i in recordsTarget.indices) {
                val cat = recordsTarget[i]
                val monthIdx = turkishMonths.indexOfFirst { it.equals(cat.name.trim(), ignoreCase = true) }
                if (monthIdx !in 0..11) continue
                val monthNum = monthIdx + 1
                val hasCoreCards = cat.zikirs.any { it.id.startsWith("core_esma_") }
                if (!hasCoreCards && !monthCardsSeeded) {
                    val customNonCore = cat.zikirs.toList()
                    val monthDays = buildMonthDayCards(monthNum, year)
                    monthDays.addAll(customNonCore)
                    recordsTarget[i] = cat.copy(zikirs = monthDays)
                    modified = true
                } else if (hasCoreCards && lastMonthYear != year) {
                    val freshById = buildMonthDayCards(monthNum, year).associateBy { it.id }
                    val updatedList = cat.zikirs.map { existing ->
                        val fresh = freshById[existing.id]
                        if (fresh != null) {
                            val hasNotes = existing.userNote.isNotBlank() ||
                                existing.turkishTranslation.isNotBlank() ||
                                existing.virtuesAndSecrets.isNotBlank() ||
                                existing.arabicReading2.isNotBlank() ||
                                existing.visualNoteImageUris.isNotEmpty()
                            if (hasNotes) {
                                existing.copy(cardSubtitle = fresh.cardSubtitle)
                            } else {
                                fresh
                            }
                        } else {
                            existing
                        }
                    }.toMutableList()
                    recordsTarget[i] = cat.copy(zikirs = updatedList)
                    modified = true
                }
            }
            prefs.edit()
                .putBoolean("monthly_day_cards_seeded_v2", true)
                .putInt("monthly_day_cards_year", year)
                .apply()
        }

        return modified
    }

    /**
     * Seeds the 12 monthly categories (Ocak..Aralık) in Kayıtlar and "Özel Günler" in Ezberler
     * on first app launch when no user categories exist yet.
     */
    fun ensureDefaultCategoriesInitialized(context: Context) {
        val changed = seedDefaultCategoriesInto(
            context = context,
            recordsTarget = CategoryDataStore.recordsCategories,
            memorizationTarget = CategoryDataStore.memorizationCategories
        )
        if (changed) {
            CategoryDataStore.saveToDb(context)
        }
    }

    fun buildWeeklyCards(
        year: Int = seededYear,
        today: LocalDate = LocalDate.now()
    ): List<WeeklyCalendarCardMeta> {
        val jan1 = LocalDate.of(year, 1, 1)
        val dec31 = LocalDate.of(year, 12, 31)
        val firstMonday = jan1.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
        val rawWeeks = mutableListOf<Pair<LocalDate, List<WeeklyCalendarDaySlot>>>()
        var cursor = firstMonday
        while (!cursor.isAfter(dec31)) {
            val days = (0..6).map { offset ->
                val date = cursor.plusDays(offset.toLong())
                val inYear = date.year == year
                WeeklyCalendarDaySlot(
                    date = date,
                    dayOfMonth = date.dayOfMonth,
                    weekdayShort = turkishWeekdayShort(date.dayOfWeek),
                    weekdayFull = turkishWeekday(date.dayOfWeek),
                    monthName = turkishMonths[date.monthValue - 1],
                    cardNumber = if (inYear) date.dayOfYear else null,
                    isInYear = inYear,
                    isToday = date == today
                )
            }
            rawWeeks.add(cursor to days)
            cursor = cursor.plusWeeks(1)
        }
        val total = rawWeeks.size
        return rawWeeks.mapIndexed { idx, (startDate, days) ->
            val endDate = startDate.plusDays(6)
            val startMonthShort = turkishMonthsShort[startDate.monthValue - 1]
            val endMonthShort = turkishMonthsShort[endDate.monthValue - 1]
            val rangeTitle = if (startDate.monthValue == endDate.monthValue) {
                "${startDate.dayOfMonth} – ${endDate.dayOfMonth} ${turkishMonths[endDate.monthValue - 1]}"
            } else {
                "${startDate.dayOfMonth} $startMonthShort – ${endDate.dayOfMonth} $endMonthShort"
            }
            val todaySlot = days.firstOrNull { it.isToday && it.isInYear }
            WeeklyCalendarCardMeta(
                weekIndex = idx + 1,
                totalWeeks = total,
                year = year,
                startDate = startDate,
                endDate = endDate,
                rangeTitle = rangeTitle,
                days = days,
                isCurrentWeek = days.any { it.isToday },
                todayCardNumber = todaySlot?.cardNumber
            )
        }
    }

    fun currentWeekPageIndex(
        weeklyCards: List<WeeklyCalendarCardMeta>,
        today: LocalDate = LocalDate.now()
    ): Int {
        val exact = weeklyCards.indexOfFirst { it.isCurrentWeek }
        if (exact >= 0) return exact
        val byDate = weeklyCards.indexOfFirst { !today.isBefore(it.startDate) && !today.isAfter(it.endDate) }
        return if (byDate >= 0) byDate else 0
    }

    fun buildMonthlyCards(
        year: Int = seededYear,
        today: LocalDate = LocalDate.now()
    ): List<MonthlyCalendarCardMeta> {
        return (1..12).map { monthIdx ->
            val firstDay = LocalDate.of(year, monthIdx, 1)
            val daysCount = firstDay.lengthOfMonth()
            val leadingEmpty = firstDay.dayOfWeek.value - 1
            val slots = (1..daysCount).map { dayOfMonth ->
                val date = LocalDate.of(year, monthIdx, dayOfMonth)
                MonthlyCalendarDaySlot(
                    dayOfMonth = dayOfMonth,
                    date = date,
                    weekdayFull = turkishWeekday(date.dayOfWeek),
                    cardNumber = date.dayOfYear,
                    isToday = date == today
                )
            }
            MonthlyCalendarCardMeta(
                monthIndex = monthIdx,
                year = year,
                monthName = turkishMonths[monthIdx - 1],
                leadingEmptyDays = leadingEmpty,
                days = slots,
                isCurrentMonth = (year == today.year && monthIdx == today.monthValue)
            )
        }
    }

    fun currentMonthPageIndex(
        monthlyCards: List<MonthlyCalendarCardMeta>,
        today: LocalDate = LocalDate.now()
    ): Int {
        val exact = monthlyCards.indexOfFirst { it.isCurrentMonth }
        if (exact >= 0) return exact
        val byMonth = monthlyCards.indexOfFirst { it.monthIndex == today.monthValue }
        return if (byMonth >= 0) byMonth else 0
    }

    fun buildYearlyCard(
        year: Int = seededYear,
        today: LocalDate = LocalDate.now()
    ): YearlyCalendarCardMeta {
        return YearlyCalendarCardMeta(
            year = year,
            months = buildMonthlyCards(year = year, today = today)
        )
    }
}
