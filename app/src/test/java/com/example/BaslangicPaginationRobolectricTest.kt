package com.example

import com.example.ui.components.PassageKind
import com.example.ui.components.ReaderContentMode
import com.example.ui.components.extractReaderPassages
import com.example.ui.components.filterPassagesForMode
import com.example.ui.screens.VirtueBlock
import com.example.ui.screens.ZikirData
import com.example.ui.screens.ZikirDataStore
import com.example.ui.screens.parseVirtuesAndSecrets
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class BaslangicPaginationRobolectricTest {

    private fun sampleMultiSectionHtml(): String = """
        <h2>ARAPÇA</h2>
        <div style="direction: rtl; text-align: right;">بِسْمِ اللّٰهِ الرَّحْمٰنِ الرَّحِيمِ</div>
        <div style="direction: rtl; text-align: right;">اَلْحَمْدُ لِلّٰهِ رَبِّ الْعَالَم۪ينَ وَالصَّلَاةُ وَالسَّلَامُ عَلٰى سَيِّدِنَا مُحَمَّدٍ</div>
        <div style="direction: rtl; text-align: right;">بِسْمِ اللّٰهِ الرَّحْمٰنِ الرَّحِيمِ</div>
        <div style="direction: rtl; text-align: right;">اَللّٰهُمَّ صَلِّ عَلٰى سَيِّدِنَا مُحَمَّدٍ وَعَلٰى آلِ سَيِّدِنَا مُحَمَّدٍ كَمَا صَلَّيْتَ عَلٰى إِبْرَاه۪يمَ</div>
        <div style="direction: rtl; text-align: right;">اَللّٰهُمَّ بَارِكْ عَلٰى سَيِّدِنَا مُحَمَّدٍ وَعَلٰى آلِ سَيِّدِنَا مُحَمَّدٍ فِي الْعَالَم۪ينَ</div>
        <div style="direction: rtl; text-align: right;">سُبْحَانَ رَبِّكَ رَبِّ الْعِزَّةِ عَمَّا يَصِفُونَ وَسَلَامٌ عَلَى الْمُرْسَل۪ينَ</div>
        <div style="direction: rtl; text-align: right;">وَالْحَمْدُ لِلّٰهِ رَبِّ الْعَالَم۪ينَ</div>
        <h3>OKUNUŞU</h3>
        <p class="transliteration">Bismillâhi'r-Rahmâni'r-Rahîm.</p>
        <p class="transliteration">Elhamdü lillâhi Rabbi'l-âlemîn ve's-salâtü ve's-selâmü alâ Seyyidinâ Muhammed.</p>
        <p class="transliteration">Allâhümme salli alâ Seyyidinâ Muhammedin ve alâ âli Seyyidinâ Muhammed.</p>
        <h3>TÜRKÇE ANLAMI</h3>
        <p>Rahmân ve Rahîm olan Allah'ın adıyla.</p>
        <p>Hamd âlemlerin Rabbi olan Allah'a mahsustur. Salât ve selâm Efendimiz Muhammed'in üzerine olsun.</p>
        <p>Allah'ım, Efendimiz Muhammed'e ve âline rahmet ve bereket ihsan eyle.</p>
    """.trimIndent()

    @Test
    fun templateZikirDataStore_startsEmptyByDefault() {
        ZikirDataStore.zikirDataMap.clear()
        assertEquals(0, ZikirDataStore.CORE_CARD_COUNT)
        assertEquals(null, ZikirDataStore.getDefaultTitle(1))
        assertTrue(ZikirDataStore.getAllCardNumbers().isEmpty())
    }

    @Test
    fun parseVirtuesAndSecrets_separatesBesmelesAndSections_evenWithoutTranslitClass() {
        val parsed = parseVirtuesAndSecrets(sampleMultiSectionHtml())
        assertTrue(parsed.any { it is VirtueBlock.Arabic })
        assertTrue(parsed.any { it is VirtueBlock.Transliteration })
        assertTrue(parsed.any { it is VirtueBlock.Paragraph })

        val sampleWithoutClass = """
            <h3>OKUNUŞU</h3>
            <p>Bismillâhirrahmânirrahîm</p>
            <h3>TÜRKÇE ANLAMI</h3>
            <p>Rahmân ve Rahîm olan Allah'ın adıyla.</p>
        """.trimIndent()
        val sampleBlocks = parseVirtuesAndSecrets(sampleWithoutClass)
        assertTrue(sampleBlocks.any { it is VirtueBlock.Transliteration && it.html.contains("Bismillâh") })
        assertTrue(sampleBlocks.any { it is VirtueBlock.Paragraph && it.html.contains("Rahmân ve Rahîm") })
    }

    @Test
    fun extractAndFilterPassages_populatesAllReaderTabs_andAppliesBesmeleSpacing() {
        val sample = ZikirData(
            title = "Örnek Bölüm",
            arabicReading1 = "",
            arabicReading2 = "",
            turkishTranslation = "",
            virtuesAndSecrets = sampleMultiSectionHtml()
        )
        val allPassages = extractReaderPassages(
            zikirKey = "1",
            arabicReading1 = sample.arabicReading1,
            arabicReading2 = sample.arabicReading2,
            turkishTranslation = sample.turkishTranslation,
            virtuesAndSecrets = sample.virtuesAndSecrets
        )

        val arabicMode = filterPassagesForMode(allPassages, ReaderContentMode.ARAPCA)
        val okunusuMode = filterPassagesForMode(allPassages, ReaderContentMode.OKUNUSU)
        val anlamMode = filterPassagesForMode(allPassages, ReaderContentMode.ANLAM)

        assertTrue("Arapça tab should have passages", arabicMode.isNotEmpty())
        assertTrue("Okunuşu tab should have passages", okunusuMode.isNotEmpty())
        assertTrue("Anlam tab should have passages", anlamMode.isNotEmpty())

        val besmeleBlocks = arabicMode.filter { it.isBesmele }
        assertTrue("Standalone Besmele blocks should be extracted in Arapça mode", besmeleBlocks.isNotEmpty())

        val nonTrailingBesmele = arabicMode.dropLast(1).filter { it.isBesmele }
        assertTrue(nonTrailingBesmele.all { it.bottomSpacingDp >= 8 })

        val precededBesmeleIndices = arabicMode.indices.filter { idx ->
            idx > 0 && arabicMode[idx].isBesmele && arabicMode[idx - 1].isArabic
        }
        assertTrue(precededBesmeleIndices.isNotEmpty())
        precededBesmeleIndices.forEach { idx ->
            assertEquals(8, arabicMode[idx].topSpacingDp)
            assertEquals(6, arabicMode[idx - 1].bottomSpacingDp)
        }

        assertFalse(arabicMode.any { it.kind == PassageKind.VIRTUE_HEADING })
        assertFalse(okunusuMode.any { it.kind == PassageKind.VIRTUE_HEADING })
        assertFalse(anlamMode.any { it.kind == PassageKind.VIRTUE_HEADING })

        assertFalse(anlamMode.any { it.kind == PassageKind.VIRTUE_TRANSLIT || it.kind == PassageKind.VIRTUE_ARABIC })
        assertTrue(anlamMode.any { it.kind == PassageKind.VIRTUE_PARAGRAPH })
    }

    @Test
    fun redundantTabHeadings_areStrippedInFilterPassagesForMode() {
        val htmlWithHeadings = """
            <h2>ARAPÇA</h2>
            <div style="direction: rtl; text-align: right;">بِسْمِ اللّٰهِ الرَّحْمٰنِ الرَّحِيمِ</div>
            <h3>OKUNUŞU</h3>
            <p class="transliteration">Bismillâhi'r-Rahmâni'r-Rahîm.</p>
            <h3>TÜRKÇE ANLAMI</h3>
            <p>Rahmân ve Rahîm olan Allah'ın adıyla.</p>
        """.trimIndent()
        val passages = extractReaderPassages("1", "", "", "", htmlWithHeadings)
        assertFalse(filterPassagesForMode(passages, ReaderContentMode.ARAPCA).any { it.kind == PassageKind.VIRTUE_HEADING })
        assertFalse(filterPassagesForMode(passages, ReaderContentMode.OKUNUSU).any { it.kind == PassageKind.VIRTUE_HEADING })
        assertFalse(filterPassagesForMode(passages, ReaderContentMode.ANLAM).any { it.kind == PassageKind.VIRTUE_HEADING })
    }

    @Test
    fun pageLineCapacity_matches20ArabicLinesAnd20TurkishLines() {
        assertEquals(
            com.example.ui.components.DEFAULT_ARABIC_PAGE_LINE_CAPACITY,
            com.example.ui.components.computeTargetPageLineCapacity(isArabicPage = true, fontSizePx = 44)
        )
        assertEquals(20, com.example.ui.components.computeTargetPageLineCapacity(isArabicPage = true, fontSizePx = 44))
        assertEquals(20, com.example.ui.components.computeTargetPageLineCapacity(isArabicPage = false, fontSizePx = 44))
    }

    @Test
    fun duplicateBesmeles_areDeduplicatedAcrossModesAndVariants() {
        val defaultAr1 = "<font color=\"#E53935\">بِسْمِ اللّٰهِ</font> الرَّحْمٰنِ الرَّحِيْمِ"
        val virtuesWithDouble = """
            <div>بِسْمِ اللّٰهِ الرَّحْمَـٰنِ الرَّحِيمِ</div>
            <h3>ARAPÇA</h3>
            <div>بِسْمِ اللّٰهِ الرَّحْمٰنِ الرَّحِيمِ<br/>بِسْمِ اللّٰهِ الرَّحْمٰنِ الرَّحِيمِ<br/>اَلْحَمْدُ لِلّٰهِ رَبِّ الْعَالَم۪ينَ</div>
            <h3>OKUNUŞU</h3>
            <p class="transliteration">Bismillâhi'r-Rahmâni'r-Rahîm</p>
            <p class="transliteration">Bismillâhirrahmânirrahîm.</p>
            <p class="transliteration">Elhamdü lillâhi Rabbi'l-âlemîn.</p>
            <h3>TÜRKÇE ANLAMI</h3>
            <p>Rahmân ve Rahîm olan Allah'ın adıyla.</p>
            <p>Rahman ve Rahim olan Allah'ın ismiyle.</p>
            <p>Hamd âlemlerin Rabbi Allah'a mahsustur.</p>
        """.trimIndent()

        val extracted = extractReaderPassages("test_dup", defaultAr1, "", "", virtuesWithDouble)
        val arabicMode = filterPassagesForMode(extracted, ReaderContentMode.ARAPCA)
        val okunusuMode = filterPassagesForMode(extracted, ReaderContentMode.OKUNUSU)
        val anlamMode = filterPassagesForMode(extracted, ReaderContentMode.ANLAM)

        assertEquals(1, arabicMode.count { it.isBesmele })
        assertTrue(arabicMode.any { it.displayHtml.contains("الْعَالَم۪ينَ") })
        assertEquals(1, okunusuMode.count { it.displayHtml.contains("Bismill", ignoreCase = true) })
        assertEquals(1, anlamMode.count { it.displayHtml.contains("Allah'ın", ignoreCase = true) })

        val samplePassages = extractReaderPassages("1", "", "", "", sampleMultiSectionHtml())
        listOf(
            ReaderContentMode.ARAPCA,
            ReaderContentMode.OKUNUSU,
            ReaderContentMode.ANLAM,
            ReaderContentMode.TUMU
        ).forEach { mode ->
            val filtered = filterPassagesForMode(samplePassages, mode)
            for (i in 1 until filtered.size) {
                assertFalse(
                    "Found consecutive Besmeles in $mode at index $i",
                    filtered[i - 1].isBesmele && filtered[i].isBesmele
                )
            }
        }
    }

    @Test
    fun openingBesmeleInArabic1_isPreservedWhenVirtuesStartsWithoutBesmele() {
        val defaultAr1 = "بِسْمِ اللّٰهِ الرَّحْمٰنِ الرَّحِيْمِ"
        val virtues = """
            <div>اَللّٰهُمَّ صَلِّ عَلٰى سَيِّدِنَا مُحَمَّدٍ</div>
            <div>بِسْمِ اللّٰهِ الرَّحْمٰنِ الرَّحِيمِ<br/>قُلْ هُوَ اللّٰهُ أَحَدٌ</div>
        """.trimIndent()
        val arabicMode = filterPassagesForMode(
            extractReaderPassages("custom_1", defaultAr1, "", "", virtues),
            ReaderContentMode.ARAPCA
        )
        assertEquals(2, arabicMode.count { it.isBesmele })
        assertTrue(arabicMode.first().isBesmele)
    }

    @Test
    fun pagination_keepsPageCountAndBoundariesConstantAcrossFontSizesAndSpacings() {
        val context = androidx.test.core.app.ApplicationProvider.getApplicationContext<android.content.Context>()
        val density = androidx.compose.ui.unit.Density(3f, 1f)
        val fontFamilyResolver = androidx.compose.ui.text.font.createFontFamilyResolver(context)
        val textMeasurer = androidx.compose.ui.text.TextMeasurer(
            defaultFontFamilyResolver = fontFamilyResolver,
            defaultDensity = density,
            defaultLayoutDirection = androidx.compose.ui.unit.LayoutDirection.Ltr
        )

        val longArabicHtml = buildString {
            appendLine("<h2>UZUN ÖRNEK METİN</h2>")
            appendLine("<div style=\"direction: rtl; text-align: right;\">بِسْمِ اللّٰهِ الرَّحْمٰنِ الرَّحِيمِ</div>")
            repeat(45) { idx ->
                appendLine("<div style=\"direction: rtl; text-align: right;\">اَللّٰهُمَّ صَلِّ عَلٰى سَيِّدِنَا مُحَمَّدٍ وَعَلٰى آلِهِ وَصَحْبِهِ أَجْمَع۪ينَ (${idx + 1})</div>")
            }
        }
        val arabicPassages = filterPassagesForMode(
            extractReaderPassages("1", "", "", "", longArabicHtml),
            ReaderContentMode.ARAPCA
        )

        val baseStyle = com.example.ui.components.ReaderStyleConfig(
            arabicFontFamily = androidx.compose.ui.text.font.FontFamily.Default,
            turkishFontFamily = androidx.compose.ui.text.font.FontFamily.Default,
            fontSizePx = 44,
            effectiveArabicLineSpacingOffset = 0,
            effectiveArabicLetterSpacingOffset = 0f,
            arabicTextColor = androidx.compose.ui.graphics.Color.Black,
            transliterationTextColor = androidx.compose.ui.graphics.Color.DarkGray,
            translationTextColor = androidx.compose.ui.graphics.Color.DarkGray,
            paragraphTextColor = androidx.compose.ui.graphics.Color.DarkGray,
            arabic1Align = "CENTER",
            arabic2Align = "CENTER",
            turkishAlign = "CENTER",
            virtuesTrAlign = "LEFT",
            virtuesArAlign = "CENTER",
            separatorStyle = null,
            separatorSize = null,
            separatorColorId = null
        )

        val pagesAt44 = com.example.ui.components.paginateReaderPassages(
            passages = arabicPassages,
            textMeasurer = textMeasurer,
            maxWidthPx = 1000,
            maxHeightPx = 1900,
            density = density,
            styleConfig = baseStyle,
            estimatedNotesFooterHeightPx = 100,
            includeNotes = true,
            allowTrailingNotesPage = false
        )

        val pagesAtSmall = com.example.ui.components.paginateReaderPassages(
            passages = arabicPassages,
            textMeasurer = textMeasurer,
            maxWidthPx = 1000,
            maxHeightPx = 1900,
            density = density,
            styleConfig = baseStyle.copy(fontSizePx = 28, effectiveArabicLineSpacingOffset = -6, effectiveArabicLetterSpacingOffset = -1f),
            estimatedNotesFooterHeightPx = 100,
            includeNotes = true,
            allowTrailingNotesPage = false
        )

        val pagesAtLarge = com.example.ui.components.paginateReaderPassages(
            passages = arabicPassages,
            textMeasurer = textMeasurer,
            maxWidthPx = 1000,
            maxHeightPx = 1900,
            density = density,
            styleConfig = baseStyle.copy(fontSizePx = 68, effectiveArabicLineSpacingOffset = 12, effectiveArabicLetterSpacingOffset = 4f),
            estimatedNotesFooterHeightPx = 100,
            includeNotes = true,
            allowTrailingNotesPage = false
        )

        assertTrue(pagesAt44.size >= 2)
        assertEquals(pagesAt44.size, pagesAtSmall.size)
        assertEquals(pagesAt44.size, pagesAtLarge.size)

        pagesAt44.indices.forEach { pageIdx ->
            assertEquals(
                pagesAt44[pageIdx].blocks.map { it.id },
                pagesAtSmall[pageIdx].blocks.map { it.id }
            )
            assertEquals(
                pagesAt44[pageIdx].blocks.map { it.id },
                pagesAtLarge[pageIdx].blocks.map { it.id }
            )
        }
    }

    @Test
    fun readerScreenFlow_hasNoDuplicateBesmelesAcrossPages() {
        val context = androidx.test.core.app.ApplicationProvider.getApplicationContext<android.content.Context>()
        val density = androidx.compose.ui.unit.Density(3f, 1f)
        val fontFamilyResolver = androidx.compose.ui.text.font.createFontFamilyResolver(context)
        val textMeasurer = androidx.compose.ui.text.TextMeasurer(
            defaultFontFamilyResolver = fontFamilyResolver,
            defaultDensity = density,
            defaultLayoutDirection = androidx.compose.ui.unit.LayoutDirection.Ltr
        )

        val normalizedOnce = com.example.ui.screens.normalizeVirtuesHtml(sampleMultiSectionHtml())
        val allPassages = extractReaderPassages("1", "", "", "", normalizedOnce)
        val arabicPassages = filterPassagesForMode(allPassages, ReaderContentMode.ARAPCA)

        val baseStyle = com.example.ui.components.ReaderStyleConfig(
            arabicFontFamily = androidx.compose.ui.text.font.FontFamily.Default,
            turkishFontFamily = androidx.compose.ui.text.font.FontFamily.Default,
            fontSizePx = 44,
            effectiveArabicLineSpacingOffset = 0,
            effectiveArabicLetterSpacingOffset = 0f,
            arabicTextColor = androidx.compose.ui.graphics.Color.Black,
            transliterationTextColor = androidx.compose.ui.graphics.Color.DarkGray,
            translationTextColor = androidx.compose.ui.graphics.Color.DarkGray,
            paragraphTextColor = androidx.compose.ui.graphics.Color.DarkGray,
            arabic1Align = "CENTER",
            arabic2Align = "CENTER",
            turkishAlign = "CENTER",
            virtuesTrAlign = "LEFT",
            virtuesArAlign = "CENTER",
            separatorStyle = null,
            separatorSize = null,
            separatorColorId = null
        )

        val pages = com.example.ui.components.paginateReaderPassages(
            passages = arabicPassages,
            textMeasurer = textMeasurer,
            maxWidthPx = 1000,
            maxHeightPx = 1900,
            density = density,
            styleConfig = baseStyle,
            estimatedNotesFooterHeightPx = 100,
            includeNotes = true,
            allowTrailingNotesPage = false
        )

        val flatBlocks = pages.flatMap { it.blocks }
        for (i in 1 until flatBlocks.size) {
            assertFalse(
                "Duplicate Besmele at flat index $i",
                flatBlocks[i - 1].isBesmele && flatBlocks[i].isBesmele
            )
        }
        assertEquals(arabicPassages.map { it.baseVerseId }, flatBlocks.map { it.baseVerseId }.distinct())
        assertEquals(arabicPassages.size, flatBlocks.size)
    }

    @Test
    fun parseHtmlToAnnotatedString_stylesHonorificLigaturesRedInline() {
        val html = "اَللّٰهُ ﷻ وَسَيِّدُنَا مُحَمَّدٌ ﷺ"
        val annotated = com.example.ui.components.parseHtmlToAnnotatedString(html)
        assertEquals(1, annotated.text.count { it == 'ﷻ' })
        assertEquals(1, annotated.text.count { it == 'ﷺ' })

        val celleIdx = annotated.text.indexOf('ﷻ')
        assertTrue(
            annotated.spanStyles.filter { celleIdx in it.start until it.end }.any {
                it.item.color == androidx.compose.ui.graphics.Color(0xFFFF3B30) &&
                    it.item.fontSize == androidx.compose.ui.unit.TextUnit(0.68f, androidx.compose.ui.unit.TextUnitType.Em) &&
                    it.item.baselineShift == androidx.compose.ui.text.style.BaselineShift(0.05f)
            }
        )

        val sasIdx = annotated.text.indexOf('ﷺ')
        assertTrue(
            annotated.spanStyles.filter { sasIdx in it.start until it.end }.any {
                it.item.color == androidx.compose.ui.graphics.Color(0xFFFF3B30) &&
                    it.item.fontSize == androidx.compose.ui.unit.TextUnit(0.68f, androidx.compose.ui.unit.TextUnitType.Em) &&
                    it.item.baselineShift == androidx.compose.ui.text.style.BaselineShift(0.05f)
            }
        )
    }

    @Test
    fun readingBookmark_savesSingleBookmarkPerSection_resolvesSplitBlockPage_andPrioritizesProgressSnapshot() {
        val context = androidx.test.core.app.ApplicationProvider.getApplicationContext<android.content.Context>()
        context.getSharedPreferences("app_main_prefs", android.content.Context.MODE_PRIVATE).edit().clear().commit()
        com.example.ui.components.globalUserAnnotations.clear()

        val page0Block = com.example.ui.components.ReaderPassageBlock(
            id = "b0",
            verseId = "esma_1_virtue_arabic_0",
            baseVerseId = "esma_1_virtue_arabic_0",
            kind = PassageKind.VIRTUE_ARABIC,
            displayHtml = "Test page 0",
            sourceOrderIndex = 0,
            isArabic = true
        )
        val page2SplitBlock = com.example.ui.components.ReaderPassageBlock(
            id = "b2_part_2",
            verseId = "esma_1_virtue_arabic_3_part_2",
            baseVerseId = "esma_1_virtue_arabic_3",
            kind = PassageKind.VIRTUE_ARABIC,
            displayHtml = "Split target paragraph",
            sourceOrderIndex = 3,
            isArabic = true
        )
        val pages = listOf(
            com.example.ui.components.BookReaderPage(pageIndex = 0, blocks = listOf(page0Block)),
            com.example.ui.components.BookReaderPage(pageIndex = 1, blocks = emptyList()),
            com.example.ui.components.BookReaderPage(pageIndex = 2, blocks = listOf(page2SplitBlock))
        )

        val added = com.example.ui.components.toggleReadingBookmarkForSelection(
            context = context,
            zikirKey = "1",
            mode = ReaderContentMode.ARAPCA,
            verseId = "esma_1_virtue_arabic_3_part_2",
            start = 4,
            end = 12,
            editingAnnotationId = null,
            currentPages = pages,
            currentPageIndex = 2
        )
        assertTrue(added)

        val bm = com.example.ui.components.findReadingBookmarkForZikir("1")
        assertEquals(ReaderContentMode.ARAPCA, bm?.mode)
        assertEquals("esma_1_virtue_arabic_3_part_2", bm?.verseId)
        assertEquals(2, com.example.ui.components.findPageIndexForBookmark(pages, bm!!))

        val mergedPages = listOf(
            com.example.ui.components.BookReaderPage(pageIndex = 0, blocks = listOf(page0Block)),
            com.example.ui.components.BookReaderPage(
                pageIndex = 1,
                blocks = listOf(page2SplitBlock.copy(id = "b2", verseId = "esma_1_virtue_arabic_3"))
            )
        )
        assertEquals(1, com.example.ui.components.findPageIndexForBookmark(mergedPages, bm))

        val snap = com.example.ui.components.loadReaderProgressSnapshot(context, "1")
        assertTrue(snap.hasWordBookmark)
        assertEquals(ReaderContentMode.ARAPCA, snap.mode)
        assertEquals(2, snap.currentPage)
        assertEquals(3, snap.totalPages)

        val replaced = com.example.ui.components.toggleReadingBookmarkForSelection(
            context = context,
            zikirKey = "1",
            mode = ReaderContentMode.ANLAM,
            verseId = "esma_1_virtue_paragraph_1",
            start = 0,
            end = 6,
            editingAnnotationId = null,
            currentPages = pages,
            currentPageIndex = 1
        )
        assertTrue(replaced)
        assertEquals(1, com.example.ui.components.globalUserAnnotations.count {
            com.example.ui.components.isReadingBookmarkAnnotationId(it.id)
        })
        val updatedSnap = com.example.ui.components.loadReaderProgressSnapshot(context, "1")
        assertEquals(ReaderContentMode.ANLAM, updatedSnap.mode)
        assertEquals(1, updatedSnap.currentPage)

        val activeBmId = com.example.ui.components.findReadingBookmarkForZikir("1")!!.id
        val stillActive = com.example.ui.components.toggleReadingBookmarkForSelection(
            context = context,
            zikirKey = "1",
            mode = ReaderContentMode.ANLAM,
            verseId = "esma_1_virtue_paragraph_1",
            start = 0,
            end = 6,
            editingAnnotationId = activeBmId,
            currentPages = pages,
            currentPageIndex = 1
        )
        assertFalse(stillActive)
        assertEquals(0, com.example.ui.components.globalUserAnnotations.size)
        assertFalse(com.example.ui.components.loadReaderProgressSnapshot(context, "1").hasWordBookmark)

        context.getSharedPreferences("app_main_prefs", android.content.Context.MODE_PRIVATE).edit().clear().commit()
    }
}
