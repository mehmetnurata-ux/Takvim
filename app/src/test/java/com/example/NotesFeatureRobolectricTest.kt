package com.example

import android.content.Context
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import com.example.ui.notes.DrawingPenTool
import com.example.ui.notes.DrawingPointData
import com.example.ui.notes.DrawingSceneSnapshot
import com.example.ui.notes.DrawingStrokeData
import com.example.ui.notes.DrawingTextBoxData
import com.example.ui.notes.NoteBlock
import com.example.ui.notes.NoteListStyle
import com.example.ui.notes.NoteSpanRange
import com.example.ui.notes.NoteSpanType
import com.example.ui.notes.NotesDocument
import com.example.ui.notes.NotesDocumentStore
import com.example.ui.notes.NotesToolKind
import com.example.ui.quickaccess.DelailulQuickAccessCatalog
import com.example.ui.quickaccess.FloatingQuickAccessBar
import com.example.ui.quickaccess.QUICK_ACTION_NOTES_TOOLS_SET_ID
import com.example.ui.quickaccess.QuickAccessPreferencesManager
import com.example.ui.screens.ElementVisibilityManager
import com.example.ui.screens.ReaderScreen
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class NotesFeatureRobolectricTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun notesDocumentStore_roundTripAllBlockTypesAndDrawingScene() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val original = NotesDocument(
            title = "Sabah Notlarım",
            updatedAtMs = 1766000000000L,
            blocks = listOf(
                NoteBlock.HeadingBlock(id = "h1", text = "Giriş"),
                NoteBlock.TextBlock(
                    id = "t1",
                    text = "Kalın ve renkli metin",
                    spans = listOf(NoteSpanRange(0, 5, NoteSpanType.BOLD)),
                    listStyle = NoteListStyle.BULLET,
                    blockItalic = true
                ),
                NoteBlock.ChecklistBlock(id = "c1", text = "Görev 1", isChecked = true),
                NoteBlock.VoiceBlock(
                    id = "v1",
                    filePath = "/tmp/sample.m4a",
                    durationSec = 14L,
                    waveform = listOf(0.2f, 0.8f, 0.5f)
                ),
                NoteBlock.ImageBlock(id = "i1", uris = listOf("file:///tmp/pic1.jpg")),
                NoteBlock.DrawingBlock(
                    id = "d1",
                    caption = "Çizim açıklaması",
                    widthFraction = 0.72f,
                    scene = DrawingSceneSnapshot(
                        strokes = listOf(
                            DrawingStrokeData(
                                id = "s1",
                                tool = DrawingPenTool.FOUNTAIN,
                                colorHex = "#DC2626",
                                strokeWidthDp = 4.2f,
                                points = listOf(DrawingPointData(0.1f, 0.1f), DrawingPointData(0.5f, 0.5f))
                            )
                        ),
                        textBoxes = listOf(
                            DrawingTextBoxData(
                                id = "tb1",
                                text = "Şema",
                                normX = 0.2f,
                                normY = 0.3f,
                                rotationDeg = 18.5f
                            )
                        ),
                        showDotGrid = true
                    )
                )
            )
        )

        NotesDocumentStore.save(context, "test_key_1", original)
        val restored = NotesDocumentStore.load(context, "test_key_1", "", "", emptyList())

        assertEquals("Sabah Notlarım", restored.title)
        assertEquals(6, restored.blocks.size)
        assertTrue(restored.blocks[0] is NoteBlock.HeadingBlock)
        assertTrue(restored.blocks[1] is NoteBlock.TextBlock)
        assertEquals(NoteListStyle.BULLET, (restored.blocks[1] as NoteBlock.TextBlock).listStyle)
        assertTrue((restored.blocks[2] as NoteBlock.ChecklistBlock).isChecked)
        assertEquals(14L, (restored.blocks[3] as NoteBlock.VoiceBlock).durationSec)
        assertEquals(3, (restored.blocks[3] as NoteBlock.VoiceBlock).waveform.size)
        val restoredDrawing = restored.blocks[5] as NoteBlock.DrawingBlock
        assertEquals(1, restoredDrawing.scene.strokes.size)
        assertEquals("Çizim açıklaması", restoredDrawing.caption)
        assertEquals(0.72f, restoredDrawing.widthFraction, 0.01f)
        val restoredBox = restoredDrawing.scene.textBoxes.first()
        assertEquals("Şema", restoredBox.text)
        assertEquals(18.5f, restoredBox.rotationDeg, 0.01f)
    }

    @OptIn(ExperimentalMaterial3Api::class)
    @Test
    fun readerScreen_displaysXiaomiNotesHeaderAndRespectsBottomBarSetting() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        ElementVisibilityManager.setNotesBottomBarVisible(context, true)

        composeTestRule.setContent {
            ReaderScreen(
                cardNumber = 9001,
                themeColor = Color(0xFF0F766E),
                onBack = {}
            )
        }

        composeTestRule.onNodeWithTag("notes_header_title_input").assertIsDisplayed()
        composeTestRule.onNodeWithTag("notes_header_meta_line").assertIsDisplayed()
        composeTestRule.onNodeWithTag("xiaomi_notes_bottom_toolbar").assertIsDisplayed()

        // T düğmesiyle biçimlendirme panelini aç
        composeTestRule.onNodeWithTag("notes_toolbar_${NotesToolKind.TEXT_FORMAT.key}").performClick()
        composeTestRule.onNodeWithTag("xiaomi_text_format_panel").assertIsDisplayed()

        // Çizim düğmesiyle tuvali aç ve Xiaomi palet, kalem ayarları, silgi modları, zemin seçiciyi doğrula
        composeTestRule.onNodeWithTag("notes_toolbar_${NotesToolKind.DRAWING.key}").performClick()
        composeTestRule.onNodeWithTag("notes_drawing_overlay").assertIsDisplayed()

        // Renk paleti popup
        composeTestRule.onNodeWithTag("drawing_color_picker_btn").performClick()
        composeTestRule.onNodeWithTag("drawing_color_palette_popup").assertIsDisplayed()

        // Seçili kaleme tekrar basınca şeffaflık + 5 boyut ayarları açılır
        composeTestRule.onNodeWithTag("drawing_tool_${DrawingPenTool.PENCIL.key}").performClick()
        composeTestRule.onNodeWithTag("drawing_pen_settings_popup").assertIsDisplayed()

        // Zemin seçici (Noktalı / Beyaz) popup
        composeTestRule.onNodeWithTag("drawing_accessory_background").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("drawing_bg_mode_popup").assertIsDisplayed()

        // Çift modlu silgi
        composeTestRule.onNodeWithTag("drawing_tool_${DrawingPenTool.ERASER.key}").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("drawing_tool_${DrawingPenTool.ERASER.key}").performClick()
        composeTestRule.onNodeWithTag("drawing_eraser_mode_popup").assertIsDisplayed()
        composeTestRule.onNodeWithTag("eraser_mode_magnetic").assertIsDisplayed()
        composeTestRule.onNodeWithTag("eraser_mode_fine").assertIsDisplayed()

        // Tam ekran modunda sol kalem düğmesi ile alt takımı açıp × ile tekrar kapatma
        composeTestRule.onNodeWithTag("drawing_fullscreen_btn").performClick()
        composeTestRule.onNodeWithTag("drawing_fullscreen_pencil_btn").assertIsDisplayed().performClick()
        composeTestRule.onNodeWithTag("drawing_fullscreen_toolbar_close_btn").assertIsDisplayed().performClick()
        composeTestRule.onNodeWithTag("drawing_fullscreen_pencil_btn").assertIsDisplayed()
        composeTestRule.onNodeWithTag("drawing_fullscreen_exit_btn").performClick()
        composeTestRule.onNodeWithTag("drawing_confirm_btn").performClick()

        // Alt bar ayardan gizlendiğinde kaybolur
        ElementVisibilityManager.setNotesBottomBarVisible(context, false)
        composeTestRule.waitForIdle()
        composeTestRule.onAllNodesWithTag("xiaomi_notes_bottom_toolbar").assertCountEquals(0)
        ElementVisibilityManager.setNotesBottomBarVisible(context, true)
    }

    @Test
    fun catalog_includesAllNotesToolsInQuickAccessAndSideMenu() {
        val sideItems = DelailulQuickAccessCatalog.buildSideMenuItems().map { it.id }.toSet()
        assertTrue("tool_note_voice" in sideItems)
        assertTrue("tool_note_image" in sideItems)
        assertTrue("tool_note_draw" in sideItems)
        assertTrue("tool_note_checklist" in sideItems)
        assertTrue("tool_note_format" in sideItems)
        assertTrue("tool_note_add_heading" in sideItems)
        assertTrue("tool_note_add_text" in sideItems)

        val quickActions = DelailulQuickAccessCatalog.buildQuickActions()
        val quickIds = quickActions.map { it.id }.toSet()
        assertTrue(QUICK_ACTION_NOTES_TOOLS_SET_ID in quickIds)
        assertTrue("qa_note_voice" in quickIds)
        assertTrue("qa_note_draw" in quickIds)

        val context = ApplicationProvider.getApplicationContext<Context>()
        val qaPrefs = QuickAccessPreferencesManager(prefsName = "test_notes_qa_${System.nanoTime()}")
        qaPrefs.load(
            context = context,
            allSideMenuIds = sideItems.toList(),
            allQuickActionIds = quickIds.toList(),
            defaultQuickSlots = listOf(QUICK_ACTION_NOTES_TOOLS_SET_ID, "qa_home")
        )

        var clickedActionId: String? = null
        composeTestRule.setContent {
            FloatingQuickAccessBar(
                allActions = quickActions,
                prefsManager = qaPrefs,
                themeColor = Color(0xFF0F766E),
                onItemClick = { clickedActionId = it.id }
            )
        }

        composeTestRule.onNodeWithTag("qa_bar_slot_$QUICK_ACTION_NOTES_TOOLS_SET_ID").performClick()
        composeTestRule.onNodeWithTag("qa_notes_tools_flyout").assertIsDisplayed()
        composeTestRule.onNodeWithTag("qa_notes_tool_${NotesToolKind.DRAWING.key}").performClick()
        assertEquals("qa_note_${NotesToolKind.DRAWING.key}", clickedActionId)
    }

    @Test
    fun audioPlayers_safeStateTransitionsWhenIdleOrMissingFile() {
        com.example.ui.notes.NotesAudioPlayer.stop()
        com.example.ui.notes.NotesAudioPlayer.refreshProgress()
        com.example.ui.notes.NotesAudioPlayer.seekToFraction("missing_id", "/nonexistent/path.m4a", 0.5f)
        assertFalse(com.example.ui.notes.NotesAudioPlayer.isPlaying)
        assertEquals(null, com.example.ui.notes.NotesAudioPlayer.playingBlockId)
        com.example.ui.notes.NotesAudioPlayer.stop()

        com.example.util.DayTrackerAudioPlayer.stop()
        com.example.util.DayTrackerAudioPlayer.refreshProgress()
        com.example.util.DayTrackerAudioPlayer.togglePlay(
            com.example.util.VoiceNoteEntry(
                id = "missing_voice",
                cardNumber = 1,
                filePath = "/nonexistent/path.m4a",
                createdAtMs = 1766000000000L,
                durationSec = 5L,
                timeLabel = "12:00"
            )
        )
        assertFalse(com.example.util.DayTrackerAudioPlayer.isPlaying)
        assertEquals(null, com.example.util.DayTrackerAudioPlayer.playingId)
        com.example.util.DayTrackerAudioPlayer.stop()
    }

    @Test
    fun unifiedVoiceRecording_appendVoiceBlockSyncsCountAndAvoidsDuplication() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val cardNum = 777
        val key = cardNum.toString()
        val initialExtVer = NotesDocumentStore.externalChangeVersion

        NotesDocumentStore.appendVoiceBlock(
            context = context,
            zikirKey = key,
            voiceBlock = NoteBlock.VoiceBlock(
                id = "unified_v1",
                filePath = "/tmp/unified_v1.m4a",
                durationSec = 9L,
                waveform = listOf(0f, 0.4f, 0.8f, 0f)
            )
        )

        assertTrue(NotesDocumentStore.externalChangeVersion > initialExtVer)
        assertEquals(1, NotesDocumentStore.voiceBlockCountForKey(key))
        assertTrue("/tmp/unified_v1.m4a" in NotesDocumentStore.voiceBlockPathsForKey(key))
        assertTrue(com.example.util.DayTrackerStorage.hasRecordsForCard(cardNum))
        assertTrue(com.example.util.DayTrackerStorage.buildDaySummaryLabel(cardNum).contains("1 sesli not"))
        assertTrue(com.example.util.DayTrackerStorage.getVoiceNotes(cardNum).isEmpty())
    }
}
