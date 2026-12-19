package com.example.ui.notes

import android.Manifest
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import com.example.data.preferences.AppPrefStore
import com.example.data.preferences.AppPreferencesManager
import com.example.dream.DreamCalendarManager
import com.example.ui.components.DayTrackerRecordsSection
import com.example.ui.screens.ElementVisibilityManager
import com.example.ui.screens.ImageStorageHelper
import com.example.ui.theme.LocalTurkishFontFamily
import com.example.ui.quickaccess.OverlaySurfaceStyle
import com.example.util.DayTrackerStorage
import com.example.util.VoiceNoteRecorderManager
import com.example.util.VoiceRecorderState
import kotlinx.coroutines.delay
import java.io.File

@Composable
fun NotesEditorWorkspace(
    zikirKey: String,
    cardNumber: Int?,
    initialTitle: String,
    legacyUserNote: String,
    legacyVisualImages: List<String>,
    coverImageUri: String?,
    coverImageUri169: String?,
    themeColor: Color,
    topContentPadding: Dp,
    noteFontSizePx: Int,
    noteLineSpacingOffset: Int,
    noteLetterSpacingOffset: Float,
    noteVerticalOffsetDp: Int,
    isInlineEmbeddedMode: Boolean = false,
    onTitleSynced: (String) -> Unit,
    onLegacyNoteSynced: (String) -> Unit,
    onVisualImagesSynced: (List<String>) -> Unit,
    onCoverChanged: (fullUri: String?, uri169: String?) -> Unit,
    onOpenImageViewer: (allImages: List<String>, index: Int) -> Unit,
    onScrollSignalsChanged: (scrolledAway: Boolean, inProgress: Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val notesSurfaceStyle = ElementVisibilityManager.notesSurfaceStyle
    val notesCornerRadiusDp = ElementVisibilityManager.notesFloatingCornerStyle.radiusDp.dp
    val showNotesAddPills = ElementVisibilityManager.showNotesAddPills
    val showNotesBlockControls = ElementVisibilityManager.showNotesBlockControls
    val resolvedCardNum = cardNumber ?: Regex("""(\d+)$""").find(zikirKey)?.groupValues?.getOrNull(1)?.toIntOrNull()
        ?: DreamCalendarManager.todayCardNumber()

    var document by remember(zikirKey) {
        mutableStateOf(
            NotesDocumentStore.load(
                context = context,
                zikirKey = zikirKey,
                legacyTitle = initialTitle,
                legacyUserNote = legacyUserNote,
                legacyImages = legacyVisualImages
            )
        )
    }

    var focusedBlockId by remember(zikirKey) { mutableStateOf<String?>(document.blocks.firstOrNull()?.id) }
    var insertMenuAnchorBlockId by remember(zikirKey) { mutableStateOf<String?>(null) }
    var insertTargetAfterBlockId by remember(zikirKey) { mutableStateOf<String?>(null) }
    var isFormatBarOpen by remember(zikirKey) { mutableStateOf(false) }
    var showMediaSheet by remember(zikirKey) { mutableStateOf(false) }
    var editingDrawingBlockId by remember(zikirKey) { mutableStateOf<String?>(null) }
    var isDrawingOverlayOpen by remember(zikirKey) { mutableStateOf(false) }
    var selectedDrawingBlockId by remember(zikirKey) { mutableStateOf<String?>(null) }
    var editingDrawingCaptionBlockId by remember(zikirKey) { mutableStateOf<String?>(null) }
    var pendingTextSelection by remember { mutableStateOf(TextRange.Zero) }

    val listState = rememberLazyListState()
    val isScrolledAway by remember {
        derivedStateOf {
            listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 0
        }
    }
    LaunchedEffect(isScrolledAway, listState.isScrollInProgress, isInlineEmbeddedMode) {
        if (!isInlineEmbeddedMode) {
            onScrollSignalsChanged(isScrolledAway, listState.isScrollInProgress)
        }
    }

    LaunchedEffect(zikirKey, NotesDocumentStore.externalChangeVersion) {
        val latest = NotesDocumentStore.load(
            context = context,
            zikirKey = zikirKey,
            legacyTitle = initialTitle,
            legacyUserNote = legacyUserNote,
            legacyImages = legacyVisualImages
        )
        if (latest != document) {
            document = latest
        }
    }

    val isRecordingThisNote = VoiceNoteRecorderManager.matchesTarget(zikirKey, resolvedCardNum)

    LaunchedEffect(isRecordingThisNote, VoiceNoteRecorderManager.state) {
        while (VoiceNoteRecorderManager.state == VoiceRecorderState.RECORDING) {
            VoiceNoteRecorderManager.pollFrame()
            delay(65L)
        }
    }

    LaunchedEffect(isRecordingThisNote, isFormatBarOpen) {
        ActiveNotesToolsController.updateStates(isRecordingThisNote, isFormatBarOpen)
    }

    fun persistDocument(nextDoc: NotesDocument, syncTitle: Boolean = false) {
        val stamped = nextDoc.copy(updatedAtMs = System.currentTimeMillis())
        document = stamped
        NotesDocumentStore.save(context, zikirKey, stamped)
        onLegacyNoteSynced(stamped.toLegacyUserNoteSummary())
        onVisualImagesSynced(stamped.allEmbeddedImageUris())
        if (syncTitle) {
            onTitleSynced(stamped.title)
        }
    }

    fun insertBlockAfter(anchorId: String?, newBlock: NoteBlock) {
        val list = document.blocks.toMutableList()
        val idx = if (anchorId != null) list.indexOfFirst { it.id == anchorId } else -1
        if (idx >= 0) {
            list.add(idx + 1, newBlock)
        } else {
            list.add(newBlock)
        }
        focusedBlockId = newBlock.id
        insertMenuAnchorBlockId = null
        insertTargetAfterBlockId = null
        persistDocument(document.copy(blocks = list))
    }

    fun replaceBlock(blockId: String, transform: (NoteBlock) -> NoteBlock) {
        val updated = document.blocks.map { if (it.id == blockId) transform(it) else it }
        persistDocument(document.copy(blocks = updated))
    }

    fun moveBlock(blockId: String, delta: Int) {
        val list = document.blocks.toMutableList()
        val idx = list.indexOfFirst { it.id == blockId }
        val target = idx + delta
        if (idx in list.indices && target in list.indices) {
            val item = list.removeAt(idx)
            list.add(target, item)
            persistDocument(document.copy(blocks = list))
        }
    }

    fun deleteBlock(blockId: String) {
        val blockToDelete = document.blocks.find { it.id == blockId }
        if (blockToDelete is NoteBlock.VoiceBlock) {
            DayTrackerStorage.removeVoiceNoteByFilePath(context, resolvedCardNum, blockToDelete.filePath)
            try { File(blockToDelete.filePath).delete() } catch (_: Exception) {}
        }
        val remaining = document.blocks.filterNot { it.id == blockId }
            .ifEmpty { listOf(NoteBlock.TextBlock()) }
        if (focusedBlockId == blockId) {
            focusedBlockId = remaining.lastOrNull()?.id
        }
        persistDocument(document.copy(blocks = remaining))
    }

    fun finishOrStartRecording(anchorId: String?) {
        if (VoiceNoteRecorderManager.state != VoiceRecorderState.IDLE) {
            val saved = VoiceNoteRecorderManager.saveAndFinish(
                context = context,
                saveDirectlyToNotesDoc = false
            )
            if (saved != null) {
                val voiceBlock = NoteBlock.VoiceBlock(
                    filePath = saved.filePath,
                    durationSec = saved.durationSec,
                    waveform = saved.waveform,
                    createdAtMs = saved.createdAtMs
                )
                insertBlockAfter(anchorId ?: focusedBlockId, voiceBlock)
                DayTrackerStorage.notifyExternalRecordsChanged()
            }
        } else {
            insertTargetAfterBlockId = anchorId ?: focusedBlockId
            VoiceNoteRecorderManager.toggleOrStart(
                context = context,
                cardNumber = resolvedCardNum,
                zikirKey = zikirKey
            )
        }
    }

    val audioPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            finishOrStartRecording(insertTargetAfterBlockId ?: focusedBlockId)
        } else {
            Toast.makeText(context, "Ses kaydı için mikrofon izni gerekli.", Toast.LENGTH_SHORT).show()
        }
    }

    fun triggerVoiceRecording(anchorId: String? = focusedBlockId) {
        if (VoiceNoteRecorderManager.state != VoiceRecorderState.IDLE) {
            finishOrStartRecording(anchorId)
            return
        }
        val hasPerm = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
        if (hasPerm) {
            finishOrStartRecording(anchorId)
        } else {
            insertTargetAfterBlockId = anchorId
            audioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    val multiImagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(10)
    ) { uris ->
        if (uris.isNotEmpty()) {
            val copied = uris.mapNotNull { ImageStorageHelper.copyImageToInternalStorage(context, it) }
            if (copied.isNotEmpty()) {
                insertBlockAfter(
                    insertTargetAfterBlockId ?: focusedBlockId,
                    NoteBlock.ImageBlock(uris = copied)
                )
            }
        }
    }

    val fullCoverPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val copied = ImageStorageHelper.copyImageToInternalStorage(context, uri)
            if (copied != null) {
                onCoverChanged(copied, coverImageUri169)
            }
        }
    }

    val cover169Picker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val copied = ImageStorageHelper.copyImageToInternalStorage(context, uri)
            if (copied != null) {
                onCoverChanged(coverImageUri, copied)
            }
        }
    }

    val handleNotesToolTrigger by rememberUpdatedState<(NotesToolKind) -> Unit> { tool ->
        when (tool) {
            NotesToolKind.VOICE -> triggerVoiceRecording(focusedBlockId)
            NotesToolKind.IMAGE -> {
                insertTargetAfterBlockId = focusedBlockId
                showMediaSheet = true
            }
            NotesToolKind.DRAWING -> {
                insertTargetAfterBlockId = focusedBlockId
                editingDrawingBlockId = null
                isDrawingOverlayOpen = true
            }
            NotesToolKind.CHECKLIST -> {
                val target = document.blocks.find { it.id == focusedBlockId }
                if (target is NoteBlock.TextBlock && target.text.isBlank()) {
                    replaceBlock(target.id) { NoteBlock.ChecklistBlock(id = it.id, text = "", isChecked = false) }
                } else {
                    insertBlockAfter(focusedBlockId, NoteBlock.ChecklistBlock())
                }
            }
            NotesToolKind.TEXT_FORMAT -> {
                isFormatBarOpen = !isFormatBarOpen
            }
            NotesToolKind.ADD_HEADING -> {
                insertBlockAfter(focusedBlockId, NoteBlock.HeadingBlock())
            }
            NotesToolKind.ADD_NOTE -> {
                insertBlockAfter(focusedBlockId, NoteBlock.TextBlock())
            }
        }
    }

    LaunchedEffect(zikirKey) {
        ActiveNotesToolsController.attach(zikirKey) { tool ->
            handleNotesToolTrigger(tool)
        }
        val pending = ActiveNotesToolsController.consumePendingTool()
        if (pending != null) {
            handleNotesToolTrigger(pending)
        }
    }
    LaunchedEffect(ActiveNotesToolsController.pendingRequestNonce) {
        val pending = ActiveNotesToolsController.consumePendingTool()
        if (pending != null) {
            handleNotesToolTrigger(pending)
        }
    }

    DisposableEffect(zikirKey) {
        onDispose {
            NotesAudioPlayer.stop()
            ActiveNotesToolsController.detach(zikirKey)
        }
    }

    val bodyFontSizeSp = remember(noteFontSizePx) {
        (15.5f + ((noteFontSizePx - 40) * 0.25f)).coerceIn(13f, 24f).sp
    }
    val headingFontSizeSp = remember(noteFontSizePx) {
        (18f + ((noteFontSizePx - 40) * 0.25f)).coerceIn(15f, 28f).sp
    }
    val extraLineHeight = remember(noteLineSpacingOffset, bodyFontSizeSp) {
        (bodyFontSizeSp.value * 1.45f + noteLineSpacingOffset * 0.3f).coerceAtLeast(18f).sp
    }

    val focusedBlock = document.blocks.find { it.id == focusedBlockId }
    val focusedTextBlock = focusedBlock as? NoteBlock.TextBlock

    fun applyFormattingToFocused(action: (NoteBlock.TextBlock) -> NoteBlock.TextBlock) {
        val tb = focusedTextBlock ?: document.blocks.filterIsInstance<NoteBlock.TextBlock>().lastOrNull() ?: return
        replaceBlock(tb.id) { blk -> action(blk as NoteBlock.TextBlock) }
    }

    fun applySpanOrToggleBlock(spanType: NoteSpanType, colorHex: String? = null) {
        val tb = focusedTextBlock ?: document.blocks.filterIsInstance<NoteBlock.TextBlock>().lastOrNull() ?: return
        val sel = pendingTextSelection
        val start = minOf(sel.start, sel.end).coerceIn(0, tb.text.length)
        val end = maxOf(sel.start, sel.end).coerceIn(start, tb.text.length)
        if (start < end) {
            val existing = tb.spans.any { it.start == start && it.end == end && it.type == spanType && (colorHex == null || it.colorHex == colorHex) }
            val nextSpans = if (existing) {
                tb.spans.filterNot { it.start == start && it.end == end && it.type == spanType }
            } else {
                tb.spans.filterNot { it.start == start && it.end == end && it.type == spanType } +
                    NoteSpanRange(start, end, spanType, colorHex)
            }
            replaceBlock(tb.id) { (it as NoteBlock.TextBlock).copy(spans = nextSpans) }
        } else {
            applyFormattingToFocused { block ->
                when (spanType) {
                    NoteSpanType.BOLD -> block.copy(blockBold = !block.blockBold)
                    NoteSpanType.ITALIC -> block.copy(blockItalic = !block.blockItalic)
                    NoteSpanType.UNDERLINE -> block.copy(blockUnderline = !block.blockUnderline)
                    NoteSpanType.STRIKE -> block.copy(blockStrike = !block.blockStrike)
                    NoteSpanType.COLOR -> block.copy(blockTextColorHex = colorHex)
                    NoteSpanType.HIGHLIGHT -> block.copy(blockHighlightHex = colorHex)
                }
            }
        }
    }

    val activeBlockAlign = when (focusedBlock) {
        is NoteBlock.HeadingBlock -> focusedBlock.align
        is NoteBlock.TextBlock -> focusedBlock.align
        else -> NoteTextAlign.LEFT
    }
    val activeHeadingLevel = (focusedBlock as? NoteBlock.HeadingBlock)?.level ?: 0
    val targetHeading = (focusedBlock as? NoteBlock.HeadingBlock)
        ?: document.blocks.filterIsInstance<NoteBlock.HeadingBlock>().lastOrNull()

    val formatPanelState = NotesFormatPanelState(
        focusedTextBlock = focusedTextBlock,
        targetHeadingBlock = targetHeading,
        isHeadingFocused = focusedBlock is NoteBlock.HeadingBlock,
        activeHeadingLevel = activeHeadingLevel,
        activeAlign = activeBlockAlign,
        activeIndentLevel = focusedTextBlock?.indentLevel ?: 0,
        isQuoteActive = focusedTextBlock?.isQuote == true
    )

    val formatPanelCallbacks = NotesFormatPanelCallbacks(
        onToggleBold = { applySpanOrToggleBlock(NoteSpanType.BOLD) },
        onToggleItalic = { applySpanOrToggleBlock(NoteSpanType.ITALIC) },
        onToggleUnderline = { applySpanOrToggleBlock(NoteSpanType.UNDERLINE) },
        onToggleStrike = { applySpanOrToggleBlock(NoteSpanType.STRIKE) },
        onApplyTextColor = { hex ->
            val current = focusedBlock
            if (current is NoteBlock.HeadingBlock) {
                replaceBlock(current.id) { (it as NoteBlock.HeadingBlock).copy(textColorHex = hex) }
            } else {
                applySpanOrToggleBlock(NoteSpanType.COLOR, hex)
            }
        },
        onApplyHighlight = { hex ->
            val current = focusedBlock
            if (current is NoteBlock.HeadingBlock) {
                replaceBlock(current.id) { (it as NoteBlock.HeadingBlock).copy(accentColorHex = hex) }
            } else {
                applySpanOrToggleBlock(NoteSpanType.HIGHLIGHT, hex)
            }
        },
        onApplyHeadingAccent = { hex ->
            val heading = targetHeading
            if (heading != null) {
                replaceBlock(heading.id) { (it as NoteBlock.HeadingBlock).copy(accentColorHex = hex) }
            } else if (!hex.isNullOrBlank()) {
                insertBlockAfter(focusedBlockId, NoteBlock.HeadingBlock(level = 1, accentColorHex = hex))
            }
        },
        onApplyHeadingLineColor = { hex ->
            val heading = targetHeading
            if (heading != null) {
                replaceBlock(heading.id) {
                    (it as NoteBlock.HeadingBlock).copy(lineColorHex = hex)
                }
            } else if (!hex.isNullOrBlank()) {
                insertBlockAfter(
                    focusedBlockId,
                    NoteBlock.HeadingBlock(level = 1, showLine = true, lineColorHex = hex)
                )
            }
        },
        onApplyHeadingTextColor = { hex ->
            val heading = targetHeading
            if (heading != null) {
                replaceBlock(heading.id) { (it as NoteBlock.HeadingBlock).copy(textColorHex = hex) }
            } else if (!hex.isNullOrBlank()) {
                insertBlockAfter(focusedBlockId, NoteBlock.HeadingBlock(level = 1, textColorHex = hex))
            }
        },
        onApplyHeadingFont = { fontId ->
            val heading = targetHeading
            if (heading != null) {
                replaceBlock(heading.id) { (it as NoteBlock.HeadingBlock).copy(fontId = fontId) }
            } else if (!fontId.isNullOrBlank()) {
                insertBlockAfter(focusedBlockId, NoteBlock.HeadingBlock(level = 1, fontId = fontId))
            }
        },
        onApplyTextFont = { fontId ->
            applyFormattingToFocused { block ->
                block.copy(fontId = fontId)
            }
        },
        onUpdateHeadingFon = { patch ->
            val heading = targetHeading
            if (heading != null) {
                replaceBlock(heading.id) {
                    val h = it as NoteBlock.HeadingBlock
                    h.copy(
                        showBg = patch.showBg ?: h.showBg,
                        bgShape = patch.bgShape ?: h.bgShape,
                        bgCorner = patch.bgCorner ?: h.bgCorner,
                        bgStrength = patch.bgStrength ?: h.bgStrength,
                        showLine = patch.showLine ?: h.showLine,
                        lineStyle = patch.lineStyle ?: h.lineStyle,
                        waveSide = patch.waveSide ?: h.waveSide,
                        lineThickness = patch.lineThickness ?: h.lineThickness,
                        showLeftBar = patch.showLeftBar ?: h.showLeftBar
                    )
                }
            } else {
                insertBlockAfter(
                    focusedBlockId,
                    NoteBlock.HeadingBlock(
                        level = 1,
                        showBg = patch.showBg ?: true,
                        bgShape = patch.bgShape ?: NoteHeadingBgShape.GRADIENT,
                        bgCorner = patch.bgCorner ?: NoteHeadingBgCorner.SOFT,
                        bgStrength = patch.bgStrength ?: NoteHeadingBgStrength.MEDIUM,
                        showLine = patch.showLine ?: false,
                        lineStyle = patch.lineStyle ?: NoteHeadingLineStyle.SOLID,
                        waveSide = patch.waveSide ?: NoteHeadingWaveSide.RIGHT,
                        lineThickness = patch.lineThickness ?: NoteHeadingLineThickness.MEDIUM,
                        showLeftBar = patch.showLeftBar ?: true
                    )
                )
            }
        },
        onSelectHeadingAlign = { align ->
            val heading = targetHeading
            if (heading != null) {
                replaceBlock(heading.id) { (it as NoteBlock.HeadingBlock).copy(align = align) }
            } else {
                insertBlockAfter(focusedBlockId, NoteBlock.HeadingBlock(level = 1, align = align))
            }
        },
        onAddHeading = {
            insertBlockAfter(focusedBlockId, NoteBlock.HeadingBlock(level = 1))
        },
        onToggleListStyle = { style ->
            applyFormattingToFocused { block ->
                block.copy(listStyle = if (block.listStyle == style) NoteListStyle.NONE else style)
            }
        },
        onSelectAlign = { align ->
            val current = focusedBlock
            if (current is NoteBlock.HeadingBlock) {
                replaceBlock(current.id) { (it as NoteBlock.HeadingBlock).copy(align = align) }
            } else if (current is NoteBlock.TextBlock) {
                replaceBlock(current.id) { (it as NoteBlock.TextBlock).copy(align = align) }
            } else {
                applyFormattingToFocused { it.copy(align = align) }
            }
        },
        onToggleQuote = {
            applyFormattingToFocused { block ->
                block.copy(isQuote = !block.isQuote)
            }
        },
        onInsertDivider = {
            insertBlockAfter(focusedBlockId, NoteBlock.DividerBlock())
        },
        onChangeIndent = { delta ->
            applyFormattingToFocused { block ->
                block.copy(indentLevel = (block.indentLevel + delta).coerceIn(0, 4))
            }
        },
        onSelectHeadingLevel = { level ->
            val current = focusedBlock
            if (current is NoteBlock.HeadingBlock) {
                if (current.level == level) {
                    replaceBlock(current.id) {
                        NoteBlock.TextBlock(
                            id = current.id,
                            text = current.text,
                            align = current.align,
                            blockTextColorHex = current.textColorHex,
                            fontId = current.fontId
                        )
                    }
                } else {
                    replaceBlock(current.id) { (it as NoteBlock.HeadingBlock).copy(level = level) }
                }
            } else if (current is NoteBlock.TextBlock) {
                replaceBlock(current.id) {
                    NoteBlock.HeadingBlock(
                        id = current.id,
                        text = current.text,
                        align = current.align,
                        level = level,
                        textColorHex = current.blockTextColorHex,
                        fontId = current.fontId
                    )
                }
            } else {
                insertBlockAfter(focusedBlockId, NoteBlock.HeadingBlock(level = level))
            }
        },
        onClose = { isFormatBarOpen = false }
    )

    val latestFormatPanelState by rememberUpdatedState(formatPanelState)
    val latestFormatPanelCallbacks by rememberUpdatedState(formatPanelCallbacks)
    val latestThemeColor by rememberUpdatedState(themeColor)

    LaunchedEffect(isInlineEmbeddedMode, isFormatBarOpen, isDrawingOverlayOpen, zikirKey) {
        if (isInlineEmbeddedMode && !isDrawingOverlayOpen) {
            ActiveNotesToolsController.updateFormatPanelContent {
                XiaomiTextFormatPanel(
                    isOpen = isFormatBarOpen,
                    state = latestFormatPanelState,
                    themeColor = latestThemeColor,
                    isNavBarVisible = ElementVisibilityManager.showNotesBottomBar,
                    navBarHeightDp = 54.dp,
                    callbacks = latestFormatPanelCallbacks,
                    modifier = Modifier.zIndex(39f)
                )
            }
        } else if (isInlineEmbeddedMode) {
            ActiveNotesToolsController.updateFormatPanelContent(null)
        }
    }

    if (isInlineEmbeddedMode) {
        Column(
            modifier = modifier
                .fillMaxWidth()
                .then(if (ElementVisibilityManager.showNotesDotGrid) Modifier.notesDotGridOverlay() else Modifier)
                .padding(top = 10.dp, bottom = 14.dp)
                .offset(y = noteVerticalOffsetDp.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            NotesTitleAndMetaHeader(
                title = document.title,
                metaLine = document.formattedDateMeta(),
                themeColor = themeColor,
                sideMenuStyle = notesSurfaceStyle,
                showAddPills = showNotesAddPills,
                cornerRadius = notesCornerRadiusDp,
                onTitleChange = { newTitle ->
                    persistDocument(document.copy(title = newTitle), syncTitle = true)
                },
                onAddHeadingBlock = { insertBlockAfter(focusedBlockId, NoteBlock.HeadingBlock()) },
                onAddTextBlock = { insertBlockAfter(focusedBlockId, NoteBlock.TextBlock()) }
            )

            document.blocks.forEachIndexed { idx, block ->
                val blockStyle = NoteBlockVisualStyle(
                    themeColor = themeColor,
                    sideMenuStyle = notesSurfaceStyle,
                    cornerRadiusDp = notesCornerRadiusDp,
                    showBlockControls = showNotesBlockControls,
                    bodyFontSizeSp = bodyFontSizeSp,
                    headingFontSizeSp = headingFontSizeSp,
                    lineHeightSp = extraLineHeight,
                    letterSpacingSp = (noteLetterSpacingOffset * 0.25f).sp
                )
                val blockCallbacks = NoteBlockCallbacks(
                    onFocus = {
                        focusedBlockId = block.id
                        if (insertMenuAnchorBlockId != block.id) insertMenuAnchorBlockId = null
                    },
                    onSelectionChanged = { pendingTextSelection = it },
                    onUpdateBlock = { updated -> replaceBlock(block.id) { updated } },
                    onToggleInsertMenu = {
                        insertMenuAnchorBlockId = if (insertMenuAnchorBlockId == block.id) null else block.id
                    },
                    onMoveUp = { moveBlock(block.id, -1) },
                    onMoveDown = { moveBlock(block.id, 1) },
                    onDelete = { deleteBlock(block.id) },
                    onInsertAction = { kind ->
                        insertTargetAfterBlockId = block.id
                        when (kind) {
                            NotesToolKind.ADD_HEADING -> insertBlockAfter(block.id, NoteBlock.HeadingBlock())
                            NotesToolKind.ADD_NOTE -> insertBlockAfter(block.id, NoteBlock.TextBlock())
                            NotesToolKind.CHECKLIST -> insertBlockAfter(block.id, NoteBlock.ChecklistBlock())
                            NotesToolKind.VOICE -> triggerVoiceRecording(block.id)
                            NotesToolKind.IMAGE -> showMediaSheet = true
                            NotesToolKind.DRAWING -> {
                                editingDrawingBlockId = null
                                isDrawingOverlayOpen = true
                            }
                            else -> Unit
                        }
                    },
                    onOpenImages = { uris, imgIdx ->
                        val all = document.allEmbeddedImageUris().ifEmpty { uris }
                        val clickedUri = uris.getOrNull(imgIdx)
                        val globalIdx = if (clickedUri != null) all.indexOf(clickedUri).coerceAtLeast(0) else 0
                        onOpenImageViewer(all, globalIdx)
                    }
                )
                val drawingActions = NoteDrawingBlockActions(
                    isSelected = selectedDrawingBlockId == block.id,
                    isCaptionEditing = editingDrawingCaptionBlockId == block.id,
                    onEdit = { drawBlock ->
                        selectedDrawingBlockId = null
                        editingDrawingBlockId = drawBlock.id
                        isDrawingOverlayOpen = true
                    },
                    onToggleSelected = {
                        selectedDrawingBlockId = if (selectedDrawingBlockId == block.id) null else block.id
                    },
                    onToggleCaption = {
                        editingDrawingCaptionBlockId = if (editingDrawingCaptionBlockId == block.id) null else block.id
                        selectedDrawingBlockId = null
                    },
                    onResize = { drawBlock ->
                        val nextScale = when {
                            drawBlock.widthFraction >= 0.90f -> 0.72f
                            drawBlock.widthFraction >= 0.65f -> 0.50f
                            else -> 1.0f
                        }
                        replaceBlock(drawBlock.id) { (it as NoteBlock.DrawingBlock).copy(widthFraction = nextScale) }
                    },
                    onSaveToGallery = { drawBlock ->
                        val saved = saveDrawingSceneToGallery(context, drawBlock.scene)
                        Toast.makeText(
                            context,
                            if (saved) "Çizim galeriye kaydedildi" else "Çizim kaydedilemedi",
                            Toast.LENGTH_SHORT
                        ).show()
                        selectedDrawingBlockId = null
                    },
                    onDuplicate = { drawBlock ->
                        insertBlockAfter(
                            drawBlock.id,
                            drawBlock.copy(id = java.util.UUID.randomUUID().toString())
                        )
                        selectedDrawingBlockId = null
                        Toast.makeText(context, "Çizim kopyalandı", Toast.LENGTH_SHORT).show()
                    }
                )
                NoteBlockItemView(
                    block = block,
                    index = idx,
                    totalCount = document.blocks.size,
                    numberedIndex = computeNumberedIndex(document.blocks, idx),
                    isFocused = focusedBlockId == block.id,
                    isInsertMenuOpen = insertMenuAnchorBlockId == block.id,
                    style = blockStyle,
                    callbacks = blockCallbacks,
                    drawingActions = drawingActions
                )
            }

            if (isRecordingThisNote) {
                NotesRecordingInlineCapsule(
                    elapsedSeconds = VoiceNoteRecorderManager.elapsedSeconds,
                    currentAmplitude = VoiceNoteRecorderManager.currentAmplitude,
                    amplitudeHistory = VoiceNoteRecorderManager.amplitudeHistory,
                    onStopAndSave = { finishOrStartRecording(focusedBlockId) }
                )
            }
        }
    } else {
        Box(
            modifier = modifier
                .fillMaxSize()
                .then(if (ElementVisibilityManager.showNotesDotGrid) Modifier.notesDotGridOverlay() else Modifier)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                LazyColumn(
                    state = listState,
                    contentPadding = PaddingValues(
                        start = 20.dp,
                        end = 20.dp,
                        top = topContentPadding + 8.dp,
                        bottom = 28.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .testTag("reader_scroll_container")
                ) {
                    item(key = "notes_header") {
                        NotesTitleAndMetaHeader(
                            title = document.title,
                            metaLine = document.formattedDateMeta(),
                            themeColor = themeColor,
                            sideMenuStyle = notesSurfaceStyle,
                            showAddPills = showNotesAddPills,
                            cornerRadius = notesCornerRadiusDp,
                            onTitleChange = { newTitle ->
                                persistDocument(document.copy(title = newTitle), syncTitle = true)
                            },
                            onAddHeadingBlock = { insertBlockAfter(focusedBlockId, NoteBlock.HeadingBlock()) },
                            onAddTextBlock = { insertBlockAfter(focusedBlockId, NoteBlock.TextBlock()) },
                            modifier = Modifier.offset(y = noteVerticalOffsetDp.dp)
                        )
                    }

                    itemsIndexed(
                        items = document.blocks,
                        key = { _, blk -> blk.id }
                    ) { idx, block ->
                        val blockStyle = NoteBlockVisualStyle(
                            themeColor = themeColor,
                            sideMenuStyle = notesSurfaceStyle,
                            cornerRadiusDp = notesCornerRadiusDp,
                            showBlockControls = showNotesBlockControls,
                            bodyFontSizeSp = bodyFontSizeSp,
                            headingFontSizeSp = headingFontSizeSp,
                            lineHeightSp = extraLineHeight,
                            letterSpacingSp = (noteLetterSpacingOffset * 0.25f).sp
                        )
                        val blockCallbacks = NoteBlockCallbacks(
                            onFocus = {
                                focusedBlockId = block.id
                                if (insertMenuAnchorBlockId != block.id) insertMenuAnchorBlockId = null
                            },
                            onSelectionChanged = { pendingTextSelection = it },
                            onUpdateBlock = { updated -> replaceBlock(block.id) { updated } },
                            onToggleInsertMenu = {
                                insertMenuAnchorBlockId = if (insertMenuAnchorBlockId == block.id) null else block.id
                            },
                            onMoveUp = { moveBlock(block.id, -1) },
                            onMoveDown = { moveBlock(block.id, 1) },
                            onDelete = { deleteBlock(block.id) },
                            onInsertAction = { kind ->
                                insertTargetAfterBlockId = block.id
                                when (kind) {
                                    NotesToolKind.ADD_HEADING -> insertBlockAfter(block.id, NoteBlock.HeadingBlock())
                                    NotesToolKind.ADD_NOTE -> insertBlockAfter(block.id, NoteBlock.TextBlock())
                                    NotesToolKind.CHECKLIST -> insertBlockAfter(block.id, NoteBlock.ChecklistBlock())
                                    NotesToolKind.VOICE -> triggerVoiceRecording(block.id)
                                    NotesToolKind.IMAGE -> showMediaSheet = true
                                    NotesToolKind.DRAWING -> {
                                        editingDrawingBlockId = null
                                        isDrawingOverlayOpen = true
                                    }
                                    else -> Unit
                                }
                            },
                            onOpenImages = { uris, imgIdx ->
                                val all = document.allEmbeddedImageUris().ifEmpty { uris }
                                val clickedUri = uris.getOrNull(imgIdx)
                                val globalIdx = if (clickedUri != null) all.indexOf(clickedUri).coerceAtLeast(0) else 0
                                onOpenImageViewer(all, globalIdx)
                            }
                        )
                        val drawingActions = NoteDrawingBlockActions(
                            isSelected = selectedDrawingBlockId == block.id,
                            isCaptionEditing = editingDrawingCaptionBlockId == block.id,
                            onEdit = { drawBlock ->
                                selectedDrawingBlockId = null
                                editingDrawingBlockId = drawBlock.id
                                isDrawingOverlayOpen = true
                            },
                            onToggleSelected = {
                                selectedDrawingBlockId = if (selectedDrawingBlockId == block.id) null else block.id
                            },
                            onToggleCaption = {
                                editingDrawingCaptionBlockId = if (editingDrawingCaptionBlockId == block.id) null else block.id
                                selectedDrawingBlockId = null
                            },
                            onResize = { drawBlock ->
                                val nextScale = when {
                                    drawBlock.widthFraction >= 0.90f -> 0.72f
                                    drawBlock.widthFraction >= 0.65f -> 0.50f
                                    else -> 1.0f
                                }
                                replaceBlock(drawBlock.id) { (it as NoteBlock.DrawingBlock).copy(widthFraction = nextScale) }
                            },
                            onSaveToGallery = { drawBlock ->
                                val saved = saveDrawingSceneToGallery(context, drawBlock.scene)
                                Toast.makeText(
                                    context,
                                    if (saved) "Çizim galeriye kaydedildi" else "Çizim kaydedilemedi",
                                    Toast.LENGTH_SHORT
                                ).show()
                                selectedDrawingBlockId = null
                            },
                            onDuplicate = { drawBlock ->
                                insertBlockAfter(
                                    drawBlock.id,
                                    drawBlock.copy(id = java.util.UUID.randomUUID().toString())
                                )
                                selectedDrawingBlockId = null
                                Toast.makeText(context, "Çizim kopyalandı", Toast.LENGTH_SHORT).show()
                            }
                        )
                        NoteBlockItemView(
                            block = block,
                            index = idx,
                            totalCount = document.blocks.size,
                            numberedIndex = computeNumberedIndex(document.blocks, idx),
                            isFocused = focusedBlockId == block.id,
                            isInsertMenuOpen = insertMenuAnchorBlockId == block.id,
                            style = blockStyle,
                            callbacks = blockCallbacks,
                            drawingActions = drawingActions,
                            modifier = Modifier.offset(y = noteVerticalOffsetDp.dp)
                        )
                    }

                    if (isRecordingThisNote) {
                        item(key = "notes_live_recording_capsule") {
                            NotesRecordingInlineCapsule(
                                elapsedSeconds = VoiceNoteRecorderManager.elapsedSeconds,
                                currentAmplitude = VoiceNoteRecorderManager.currentAmplitude,
                                amplitudeHistory = VoiceNoteRecorderManager.amplitudeHistory,
                                onStopAndSave = { finishOrStartRecording(focusedBlockId) }
                            )
                        }
                    }

                    item(key = "day_tracker_records") {
                        DayTrackerRecordsSection(
                            cardNumber = resolvedCardNum,
                            themeColor = themeColor,
                            includeVoiceNotes = false,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }
                }

                // Alt Bar (Ayarlardan açılıp kapatılabilir)
                if (ElementVisibilityManager.showNotesBottomBar) {
                    XiaomiNotesBottomToolbar(
                        isRecordingAudio = isRecordingThisNote,
                        isFormatBarOpen = isFormatBarOpen,
                        themeColor = themeColor,
                        surfaceStyle = notesSurfaceStyle,
                        cornerRadius = notesCornerRadiusDp,
                        onToolClick = { handleNotesToolTrigger(it) }
                    )
                }

                // Kayıt sırasındaki 21 çubuklu simetrik canlı altın dalga barı
                AnimatedVisibility(visible = isRecordingThisNote) {
                    NotesBottomLiveEqualizer(
                        currentAmplitude = VoiceNoteRecorderManager.currentAmplitude,
                        amplitudeHistory = VoiceNoteRecorderManager.amplitudeHistory,
                        modifier = Modifier.navigationBarsPadding()
                    )
                }
            }

            // Alttan GPU ile kayan AuraGrid çekmece kabuğu (Biçim / Başlık / Yazı / Vurgu)
            XiaomiTextFormatPanel(
                isOpen = isFormatBarOpen && !isDrawingOverlayOpen,
                state = formatPanelState,
                themeColor = themeColor,
                isNavBarVisible = ElementVisibilityManager.showNotesBottomBar,
                navBarHeightDp = 54.dp,
                callbacks = formatPanelCallbacks,
                modifier = Modifier.zIndex(60f)
            )
        }
    }

    if (showMediaSheet) {
        MediaAndCoverActionSheet(
            hasFullCover = !coverImageUri.isNullOrBlank(),
            has169Cover = !coverImageUri169.isNullOrBlank(),
            themeColor = themeColor,
            onDismiss = { showMediaSheet = false },
            onPickInlineImages = {
                multiImagePicker.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                )
            },
            onPickFullCover = {
                fullCoverPicker.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                )
            },
            onClearFullCover = { onCoverChanged(null, coverImageUri169) },
            onPick169Cover = {
                cover169Picker.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                )
            },
            onClear169Cover = { onCoverChanged(coverImageUri, null) }
        )
    }

    if (isDrawingOverlayOpen) {
        val editingBlock = editingDrawingBlockId?.let { id ->
            document.blocks.find { it.id == id } as? NoteBlock.DrawingBlock
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .zIndex(250f)
        ) {
            NotesDrawingCanvasOverlay(
                initialScene = editingBlock?.scene ?: DrawingSceneSnapshot(showDotGrid = ElementVisibilityManager.showNotesDotGrid),
                themeColor = themeColor,
                onConfirm = { newScene ->
                    isDrawingOverlayOpen = false
                    val editId = editingDrawingBlockId
                    editingDrawingBlockId = null
                    if (!newScene.isEmpty) {
                        if (editId != null) {
                            replaceBlock(editId) { (it as NoteBlock.DrawingBlock).copy(scene = newScene) }
                        } else {
                            insertBlockAfter(
                                insertTargetAfterBlockId ?: focusedBlockId,
                                NoteBlock.DrawingBlock(scene = newScene)
                            )
                        }
                    }
                },
                onCancel = {
                    isDrawingOverlayOpen = false
                    editingDrawingBlockId = null
                }
            )
        }
    }
}

private data class NoteBlockVisualStyle(
    val themeColor: Color,
    val sideMenuStyle: OverlaySurfaceStyle,
    val cornerRadiusDp: Dp,
    val showBlockControls: Boolean,
    val bodyFontSizeSp: androidx.compose.ui.unit.TextUnit,
    val headingFontSizeSp: androidx.compose.ui.unit.TextUnit,
    val lineHeightSp: androidx.compose.ui.unit.TextUnit,
    val letterSpacingSp: androidx.compose.ui.unit.TextUnit
)

private class NoteBlockCallbacks(
    val onFocus: () -> Unit,
    val onSelectionChanged: (TextRange) -> Unit,
    val onUpdateBlock: (NoteBlock) -> Unit,
    val onToggleInsertMenu: () -> Unit,
    val onMoveUp: () -> Unit,
    val onMoveDown: () -> Unit,
    val onDelete: () -> Unit,
    val onInsertAction: (NotesToolKind) -> Unit,
    val onOpenImages: (List<String>, Int) -> Unit
)

private class NoteDrawingBlockActions(
    val isSelected: Boolean,
    val isCaptionEditing: Boolean,
    val onEdit: (NoteBlock.DrawingBlock) -> Unit,
    val onToggleSelected: () -> Unit,
    val onToggleCaption: () -> Unit,
    val onResize: (NoteBlock.DrawingBlock) -> Unit,
    val onSaveToGallery: (NoteBlock.DrawingBlock) -> Unit,
    val onDuplicate: (NoteBlock.DrawingBlock) -> Unit
)

@Composable
private fun NoteBlockItemView(
    block: NoteBlock,
    index: Int,
    totalCount: Int,
    numberedIndex: Int,
    isFocused: Boolean,
    isInsertMenuOpen: Boolean,
    style: NoteBlockVisualStyle,
    callbacks: NoteBlockCallbacks,
    drawingActions: NoteDrawingBlockActions,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        when (block) {
            is NoteBlock.HeadingBlock -> NoteHeadingBlockView(
                block = block,
                index = index,
                totalCount = totalCount,
                isFocused = isFocused,
                isInsertMenuOpen = isInsertMenuOpen,
                style = style,
                callbacks = callbacks
            )
            is NoteBlock.DividerBlock -> NoteDividerBlockView(
                index = index,
                totalCount = totalCount,
                isFocused = isFocused,
                isInsertMenuOpen = isInsertMenuOpen,
                style = style,
                callbacks = callbacks
            )
            is NoteBlock.TextBlock -> NoteTextBlockView(
                block = block,
                index = index,
                totalCount = totalCount,
                numberedIndex = numberedIndex,
                isFocused = isFocused,
                isInsertMenuOpen = isInsertMenuOpen,
                style = style,
                callbacks = callbacks
            )
            is NoteBlock.ChecklistBlock -> NoteChecklistBlockView(
                block = block,
                index = index,
                totalCount = totalCount,
                isFocused = isFocused,
                isInsertMenuOpen = isInsertMenuOpen,
                style = style,
                callbacks = callbacks
            )
            is NoteBlock.VoiceBlock -> NoteVoiceBlockView(
                block = block,
                index = index,
                totalCount = totalCount,
                isInsertMenuOpen = isInsertMenuOpen,
                style = style,
                callbacks = callbacks
            )
            is NoteBlock.ImageBlock -> NoteImageBlockView(
                block = block,
                index = index,
                totalCount = totalCount,
                isInsertMenuOpen = isInsertMenuOpen,
                style = style,
                callbacks = callbacks
            )
            is NoteBlock.DrawingBlock -> NoteDrawingBlockView(
                block = block,
                index = index,
                totalCount = totalCount,
                isInsertMenuOpen = isInsertMenuOpen,
                style = style,
                callbacks = callbacks,
                drawingActions = drawingActions
            )
        }

        if (isInsertMenuOpen) {
            NotesInsertBetweenBar(
                themeColor = style.themeColor,
                sideMenuStyle = style.sideMenuStyle,
                cornerRadius = style.cornerRadiusDp,
                onInsertHeading = { callbacks.onInsertAction(NotesToolKind.ADD_HEADING) },
                onInsertText = { callbacks.onInsertAction(NotesToolKind.ADD_NOTE) },
                onInsertChecklist = { callbacks.onInsertAction(NotesToolKind.CHECKLIST) },
                onInsertVoice = { callbacks.onInsertAction(NotesToolKind.VOICE) },
                onInsertImage = { callbacks.onInsertAction(NotesToolKind.IMAGE) },
                onInsertDrawing = { callbacks.onInsertAction(NotesToolKind.DRAWING) }
            )
        }
    }
}

@Composable
private fun NoteHeadingBlockView(
    block: NoteBlock.HeadingBlock,
    index: Int,
    totalCount: Int,
    isFocused: Boolean,
    isInsertMenuOpen: Boolean,
    style: NoteBlockVisualStyle,
    callbacks: NoteBlockCallbacks
) {
    val headingAlign = when (block.align) {
        NoteTextAlign.LEFT -> TextAlign.Start
        NoteTextAlign.CENTER -> TextAlign.Center
        NoteTextAlign.RIGHT -> TextAlign.End
    }
    val levelFontSize = when (block.level) {
        1 -> (style.headingFontSizeSp.value + 4f).sp
        2 -> (style.headingFontSizeSp.value + 1f).sp
        else -> (style.headingFontSizeSp.value - 1.5f).coerceAtLeast(14f).sp
    }
    val barHeight = when (block.level) {
        1 -> 24.dp
        2 -> 20.dp
        else -> 17.dp
    }
    val focusRequester = remember(block.id) { FocusRequester() }
    val headingAccentColor = parseHexColorOrDefault(block.accentColorHex, style.themeColor)
    val headingLineColor = parseHexColorOrDefault(block.lineColorHex ?: block.accentColorHex, style.themeColor)
    val headingTextColor = parseHexColorOrDefault(block.textColorHex, Color(0xFF0F172A))
    val resolvedHeadingFont = if (!block.fontId.isNullOrBlank()) {
        com.example.ui.fontstudio.StudioFontCatalog.resolveFontFamily(block.fontId)
    } else {
        LocalTurkishFontFamily.current
    }
    val headingTextStyle = TextStyle(
        fontFamily = resolvedHeadingFont,
        fontSize = levelFontSize,
        fontWeight = FontWeight.Bold,
        color = headingTextColor,
        textAlign = headingAlign
    )
    val placeholderText = "Bölüm başlığı..."
    val rowArrangement = when (block.align) {
        NoteTextAlign.LEFT -> Arrangement.Start
        NoteTextAlign.CENTER -> Arrangement.Center
        NoteTextAlign.RIGHT -> Arrangement.End
    }
    val strengthAlpha = block.bgStrength.alpha
    val headingBgShape = when (block.bgShape) {
        NoteHeadingBgShape.CAPSULE -> RoundedCornerShape(50)
        else -> RoundedCornerShape(block.bgCorner.radiusDp.dp)
    }
    val headingGradientBrush = if (!block.showBg) {
        SolidColor(Color.Transparent)
    } else when (block.bgShape) {
        NoteHeadingBgShape.GRADIENT -> when (block.align) {
            NoteTextAlign.LEFT -> Brush.horizontalGradient(
                colors = listOf(
                    headingAccentColor.copy(alpha = strengthAlpha),
                    headingAccentColor.copy(alpha = strengthAlpha * 0.50f),
                    headingAccentColor.copy(alpha = strengthAlpha * 0.14f),
                    Color.Transparent
                )
            )
            NoteTextAlign.CENTER -> Brush.horizontalGradient(
                colors = listOf(
                    Color.Transparent,
                    headingAccentColor.copy(alpha = strengthAlpha * 0.55f),
                    headingAccentColor.copy(alpha = strengthAlpha),
                    headingAccentColor.copy(alpha = strengthAlpha * 0.55f),
                    Color.Transparent
                )
            )
            NoteTextAlign.RIGHT -> Brush.horizontalGradient(
                colors = listOf(
                    Color.Transparent,
                    headingAccentColor.copy(alpha = strengthAlpha * 0.14f),
                    headingAccentColor.copy(alpha = strengthAlpha * 0.50f),
                    headingAccentColor.copy(alpha = strengthAlpha)
                )
            )
        }
        NoteHeadingBgShape.SOLID, NoteHeadingBgShape.CAPSULE ->
            SolidColor(headingAccentColor.copy(alpha = strengthAlpha))
        NoteHeadingBgShape.UNDERLINE, NoteHeadingBgShape.NONE ->
            SolidColor(Color.Transparent)
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        val showLeftBarVisual = block.showLeftBar
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = barHeight + 10.dp)
                    .clip(headingBgShape)
                    .background(headingGradientBrush)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        try { focusRequester.requestFocus() } catch (_: Exception) {}
                    }
                    .padding(horizontal = 6.dp, vertical = 5.dp),
                horizontalArrangement = rowArrangement,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .width(3.dp)
                        .height(barHeight)
                        .background(
                            if (showLeftBarVisual) {
                                Brush.verticalGradient(
                                    listOf(
                                        headingAccentColor,
                                        headingAccentColor.copy(alpha = 0.72f)
                                    )
                                )
                            } else {
                                SolidColor(Color.Transparent)
                            },
                            RoundedCornerShape(2.dp)
                        )
                )
                Spacer(modifier = Modifier.width(8.dp))
                Box(
                    modifier = Modifier.weight(1f, fill = false),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Text(
                        text = block.text.ifEmpty { placeholderText },
                        style = headingTextStyle.copy(color = Color.Transparent),
                        modifier = Modifier
                            .widthIn(min = 2.dp)
                            .padding(end = 2.dp)
                    )
                    BasicTextField(
                        value = block.text,
                        onValueChange = { callbacks.onUpdateBlock(block.copy(text = it)) },
                        textStyle = headingTextStyle,
                        cursorBrush = SolidColor(headingAccentColor),
                        modifier = Modifier
                            .matchParentSize()
                            .focusRequester(focusRequester)
                            .onFocusChanged { if (it.isFocused) callbacks.onFocus() },
                        decorationBox = { inner ->
                            Box(modifier = Modifier.fillMaxWidth()) {
                                if (block.text.isEmpty()) {
                                    Text(
                                        text = placeholderText,
                                        style = headingTextStyle.copy(color = Color(0xFFCBD5E1)),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                                inner()
                            }
                        }
                    )
                }
            }
            // Sabit yükseklikte çizgi alanı — Çizgi açılıp kapansa veya şekil değişse de sayfa oynamaz
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
            ) {
                if (!block.showLine) return@Canvas
                val w = size.width
                val h = size.height
                val strokePx = block.lineThickness.strokeDp.dp.toPx()
                when (block.lineStyle) {
                    NoteHeadingLineStyle.SOLID -> {
                        drawLine(
                            color = headingLineColor,
                            start = Offset(0f, h * 0.35f),
                            end = Offset(w, h * 0.35f),
                            strokeWidth = strokePx,
                            cap = StrokeCap.Round
                        )
                    }
                    NoteHeadingLineStyle.TAPERED -> {
                        val cy = h * 0.38f
                        val midHalf = (strokePx * 0.65f).coerceAtLeast(1.2.dp.toPx())
                        val p = Path().apply {
                            moveTo(0f, cy)
                            quadraticTo(w * 0.5f, cy - midHalf, w, cy)
                            quadraticTo(w * 0.5f, cy + midHalf, 0f, cy)
                            close()
                        }
                        drawPath(
                            path = p,
                            brush = Brush.horizontalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    headingLineColor.copy(alpha = 0.55f),
                                    headingLineColor,
                                    headingLineColor.copy(alpha = 0.55f),
                                    Color.Transparent
                                )
                            )
                        )
                    }
                    NoteHeadingLineStyle.WAVE -> {
                        val topY = h * 0.24f
                        val dipY = h * 0.96f
                        val endY = h * 0.66f
                        val p = Path().apply {
                            if (block.waveSide == NoteHeadingWaveSide.RIGHT) {
                                moveTo(0f, topY)
                                lineTo(w * 0.72f, topY)
                                cubicTo(
                                    w * 0.84f, topY,
                                    w * 0.88f, dipY,
                                    w, endY
                                )
                            } else {
                                moveTo(0f, endY)
                                cubicTo(
                                    w * 0.12f, dipY,
                                    w * 0.16f, topY,
                                    w * 0.28f, topY
                                )
                                lineTo(w, topY)
                            }
                        }
                        drawPath(
                            path = p,
                            brush = if (block.waveSide == NoteHeadingWaveSide.RIGHT) {
                                Brush.horizontalGradient(
                                    colors = listOf(headingLineColor, headingLineColor, headingLineColor.copy(alpha = 0.35f))
                                )
                            } else {
                                Brush.horizontalGradient(
                                    colors = listOf(headingLineColor.copy(alpha = 0.35f), headingLineColor, headingLineColor)
                                )
                            },
                            style = Stroke(width = strokePx * 0.9f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                        )
                    }
                    NoteHeadingLineStyle.DOUBLE -> {
                        val cy = h * 0.38f
                        val gap = (strokePx * 0.78f + 1.2.dp.toPx())
                        val each = (strokePx * 0.56f).coerceAtLeast(1.dp.toPx())
                        drawLine(headingLineColor, Offset(0f, cy - gap), Offset(w, cy - gap), each, StrokeCap.Round)
                        drawLine(headingLineColor, Offset(0f, cy + gap), Offset(w, cy + gap), each, StrokeCap.Round)
                    }
                }
            }
        }

        if (style.showBlockControls && (isFocused || isInsertMenuOpen)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                NotesBlockControlsRow(
                    canMoveUp = index > 0,
                    canMoveDown = index < totalCount - 1,
                    canDelete = totalCount > 1 || block.text.isNotEmpty(),
                    isInsertMenuOpen = isInsertMenuOpen,
                    themeColor = style.themeColor,
                    sideMenuStyle = style.sideMenuStyle,
                    cornerRadius = style.cornerRadiusDp,
                    onToggleInsertMenu = callbacks.onToggleInsertMenu,
                    onMoveUp = callbacks.onMoveUp,
                    onMoveDown = callbacks.onMoveDown,
                    onDelete = callbacks.onDelete
                )
            }
        }
    }
}

@Composable
private fun NoteDividerBlockView(
    index: Int,
    totalCount: Int,
    isFocused: Boolean,
    isInsertMenuOpen: Boolean,
    style: NoteBlockVisualStyle,
    callbacks: NoteBlockCallbacks
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { callbacks.onFocus() }
            .padding(vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(Color(0xFFCBD5E1))
        )
        if (style.showBlockControls && (isFocused || isInsertMenuOpen)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                NotesBlockControlsRow(
                    canMoveUp = index > 0,
                    canMoveDown = index < totalCount - 1,
                    canDelete = true,
                    isInsertMenuOpen = isInsertMenuOpen,
                    themeColor = style.themeColor,
                    sideMenuStyle = style.sideMenuStyle,
                    cornerRadius = style.cornerRadiusDp,
                    onToggleInsertMenu = callbacks.onToggleInsertMenu,
                    onMoveUp = callbacks.onMoveUp,
                    onMoveDown = callbacks.onMoveDown,
                    onDelete = callbacks.onDelete
                )
            }
        }
    }
}

@Composable
private fun NoteTextBlockView(
    block: NoteBlock.TextBlock,
    index: Int,
    totalCount: Int,
    numberedIndex: Int,
    isFocused: Boolean,
    isInsertMenuOpen: Boolean,
    style: NoteBlockVisualStyle,
    callbacks: NoteBlockCallbacks
) {
    var tfv by remember(block.id, block.text) {
        mutableStateOf(TextFieldValue(text = block.text, selection = TextRange(block.text.length)))
    }
    val focusRequester = remember(block.id) { FocusRequester() }
    val visualTx = NotesRichTextVisualTransformation(block)
    val bodyAlign = when (block.align) {
        NoteTextAlign.LEFT -> TextAlign.Start
        NoteTextAlign.CENTER -> TextAlign.Center
        NoteTextAlign.RIGHT -> TextAlign.End
    }
    val rowArrangement = when (block.align) {
        NoteTextAlign.LEFT -> Arrangement.Start
        NoteTextAlign.CENTER -> Arrangement.Center
        NoteTextAlign.RIGHT -> Arrangement.End
    }
    val indentDp = (block.indentLevel.coerceIn(0, 4) * 20).dp
    val placeholderText = if (index == 0) "Not yazmaya başla..." else "Yazmaya başla..."
    val resolvedBodyFont = if (!block.fontId.isNullOrBlank()) {
        com.example.ui.fontstudio.StudioFontCatalog.resolveFontFamily(block.fontId)
    } else {
        LocalTurkishFontFamily.current
    }
    val bodyTextStyle = TextStyle(
        fontFamily = resolvedBodyFont,
        fontSize = style.bodyFontSizeSp,
        fontStyle = if (block.isQuote) FontStyle.Italic else FontStyle.Normal,
        lineHeight = style.lineHeightSp,
        letterSpacing = style.letterSpacingSp,
        color = if (block.isQuote) Color(0xFF475569) else Color(0xFF1E293B),
        textAlign = bodyAlign
    )
    val sizerDisplay = remember(
        block.text,
        block.spans,
        block.blockBold,
        block.blockItalic,
        block.blockUnderline,
        block.blockStrike,
        placeholderText
    ) {
        val raw = block.text.ifEmpty { placeholderText }
        if (block.text.isEmpty()) androidx.compose.ui.text.AnnotatedString(raw)
        else buildRichAnnotatedString(raw, block)
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                start = if (block.align == NoteTextAlign.RIGHT) 0.dp else indentDp,
                end = if (block.align == NoteTextAlign.RIGHT) indentDp else 0.dp
            ),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) {
                    try { focusRequester.requestFocus() } catch (_: Exception) {}
                },
            horizontalArrangement = rowArrangement,
            verticalAlignment = Alignment.Top
        ) {
            if (block.isQuote) {
                Box(
                    modifier = Modifier
                        .padding(top = 3.dp, end = 10.dp)
                        .width(3.dp)
                        .height(22.dp)
                        .background(Color(0xFFCBD5E1), RoundedCornerShape(2.dp))
                )
            }
            if (block.listStyle == NoteListStyle.BULLET) {
                Text(
                    text = "•",
                    style = TextStyle(fontSize = style.bodyFontSizeSp, fontWeight = FontWeight.Bold, color = style.themeColor),
                    modifier = Modifier.padding(end = 8.dp, top = 2.dp)
                )
            } else if (block.listStyle == NoteListStyle.NUMBERED) {
                Text(
                    text = "$numberedIndex.",
                    style = TextStyle(fontSize = style.bodyFontSizeSp, fontWeight = FontWeight.SemiBold, color = style.themeColor),
                    modifier = Modifier.padding(end = 8.dp, top = 2.dp)
                )
            }
            Box(
                modifier = Modifier.weight(1f, fill = false),
                contentAlignment = Alignment.TopStart
            ) {
                Text(
                    text = sizerDisplay,
                    style = bodyTextStyle.copy(color = Color.Transparent),
                    modifier = Modifier
                        .widthIn(min = 2.dp)
                        .padding(end = 2.dp)
                )
                BasicTextField(
                    value = tfv,
                    onValueChange = { updated ->
                        tfv = updated
                        callbacks.onSelectionChanged(updated.selection)
                        if (updated.text != block.text) {
                            callbacks.onUpdateBlock(block.copy(text = updated.text))
                        }
                    },
                    visualTransformation = visualTx,
                    textStyle = bodyTextStyle,
                    cursorBrush = SolidColor(style.themeColor),
                    modifier = Modifier
                        .matchParentSize()
                        .focusRequester(focusRequester)
                        .onFocusChanged { if (it.isFocused) callbacks.onFocus() }
                        .testTag("notes_text_block_${block.id}"),
                    decorationBox = { inner ->
                        Box(modifier = Modifier.fillMaxWidth()) {
                            if (block.text.isEmpty()) {
                                Text(
                                    text = placeholderText,
                                    style = bodyTextStyle.copy(color = Color(0xFFCBD5E1)),
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                            inner()
                        }
                    }
                )
            }
        }
        if (style.showBlockControls && (isFocused || isInsertMenuOpen)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                NotesBlockControlsRow(
                    canMoveUp = index > 0,
                    canMoveDown = index < totalCount - 1,
                    canDelete = totalCount > 1 || block.text.isNotEmpty(),
                    isInsertMenuOpen = isInsertMenuOpen,
                    themeColor = style.themeColor,
                    sideMenuStyle = style.sideMenuStyle,
                    cornerRadius = style.cornerRadiusDp,
                    onToggleInsertMenu = callbacks.onToggleInsertMenu,
                    onMoveUp = callbacks.onMoveUp,
                    onMoveDown = callbacks.onMoveDown,
                    onDelete = callbacks.onDelete
                )
            }
        }
    }
}

@Composable
private fun NoteChecklistBlockView(
    block: NoteBlock.ChecklistBlock,
    index: Int,
    totalCount: Int,
    isFocused: Boolean,
    isInsertMenuOpen: Boolean,
    style: NoteBlockVisualStyle,
    callbacks: NoteBlockCallbacks
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(6.dp))
                    .clickable {
                        callbacks.onFocus()
                        callbacks.onUpdateBlock(block.copy(isChecked = !block.isChecked))
                    },
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(20.dp)
                        .clip(RoundedCornerShape(5.dp))
                        .background(if (block.isChecked) style.themeColor else Color.Transparent)
                        .border(
                            1.6.dp,
                            if (block.isChecked) style.themeColor else Color(0xFF94A3B8),
                            RoundedCornerShape(5.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (block.isChecked) {
                        Icon(Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                    }
                }
            }
            BasicTextField(
                value = block.text,
                onValueChange = { callbacks.onUpdateBlock(block.copy(text = it)) },
                textStyle = TextStyle(
                    fontFamily = LocalTurkishFontFamily.current,
                    fontSize = style.bodyFontSizeSp,
                    color = if (block.isChecked) Color(0xFF94A3B8) else Color(0xFF1E293B),
                    textDecoration = if (block.isChecked) TextDecoration.LineThrough else TextDecoration.None
                ),
                cursorBrush = SolidColor(style.themeColor),
                modifier = Modifier
                    .weight(1f)
                    .onFocusChanged { if (it.isFocused) callbacks.onFocus() },
                decorationBox = { inner ->
                    Box {
                        if (block.text.isEmpty()) {
                            Text(
                                text = "Yapılacak madde...",
                                style = TextStyle(fontSize = style.bodyFontSizeSp, color = Color(0xFFCBD5E1))
                            )
                        }
                        inner()
                    }
                }
            )
        }
        if (style.showBlockControls && (isFocused || isInsertMenuOpen)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                NotesBlockControlsRow(
                    canMoveUp = index > 0,
                    canMoveDown = index < totalCount - 1,
                    canDelete = true,
                    isInsertMenuOpen = isInsertMenuOpen,
                    themeColor = style.themeColor,
                    sideMenuStyle = style.sideMenuStyle,
                    cornerRadius = style.cornerRadiusDp,
                    onToggleInsertMenu = callbacks.onToggleInsertMenu,
                    onMoveUp = callbacks.onMoveUp,
                    onMoveDown = callbacks.onMoveDown,
                    onDelete = callbacks.onDelete
                )
            }
        }
    }
}

@Composable
private fun NoteVoiceBlockView(
    block: NoteBlock.VoiceBlock,
    index: Int,
    totalCount: Int,
    isInsertMenuOpen: Boolean,
    style: NoteBlockVisualStyle,
    callbacks: NoteBlockCallbacks
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        NotesSavedVoiceCard(
            block = block,
            onDelete = callbacks.onDelete
        )
        if (style.showBlockControls) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                NotesBlockControlsRow(
                    canMoveUp = index > 0,
                    canMoveDown = index < totalCount - 1,
                    canDelete = true,
                    isInsertMenuOpen = isInsertMenuOpen,
                    themeColor = style.themeColor,
                    sideMenuStyle = style.sideMenuStyle,
                    cornerRadius = style.cornerRadiusDp,
                    onToggleInsertMenu = callbacks.onToggleInsertMenu,
                    onMoveUp = callbacks.onMoveUp,
                    onMoveDown = callbacks.onMoveDown,
                    onDelete = callbacks.onDelete
                )
            }
        }
    }
}

@Composable
private fun NoteImageBlockView(
    block: NoteBlock.ImageBlock,
    index: Int,
    totalCount: Int,
    isInsertMenuOpen: Boolean,
    style: NoteBlockVisualStyle,
    callbacks: NoteBlockCallbacks
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        if (block.uris.size == 1) {
            Card(
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1.45f)
                    .clickable { callbacks.onOpenImages(block.uris, 0) }
            ) {
                AsyncImage(
                    model = block.uris.first(),
                    contentDescription = "Not Görseli",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                block.uris.chunked(3).forEach { rowUris ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        for (i in 0 until 3) {
                            if (i < rowUris.size) {
                                val uri = rowUris[i]
                                val imgIdx = block.uris.indexOf(uri).coerceAtLeast(0)
                                Card(
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(1f)
                                        .clickable { callbacks.onOpenImages(block.uris, imgIdx) }
                                ) {
                                    AsyncImage(
                                        model = uri,
                                        contentDescription = "Not Görseli",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                            } else {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }
        if (style.showBlockControls) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                NotesBlockControlsRow(
                    canMoveUp = index > 0,
                    canMoveDown = index < totalCount - 1,
                    canDelete = true,
                    isInsertMenuOpen = isInsertMenuOpen,
                    themeColor = style.themeColor,
                    sideMenuStyle = style.sideMenuStyle,
                    cornerRadius = style.cornerRadiusDp,
                    onToggleInsertMenu = callbacks.onToggleInsertMenu,
                    onMoveUp = callbacks.onMoveUp,
                    onMoveDown = callbacks.onMoveDown,
                    onDelete = callbacks.onDelete
                )
            }
        }
    }
}

@Composable
private fun NoteDrawingBlockView(
    block: NoteBlock.DrawingBlock,
    index: Int,
    totalCount: Int,
    isInsertMenuOpen: Boolean,
    style: NoteBlockVisualStyle,
    callbacks: NoteBlockCallbacks,
    drawingActions: NoteDrawingBlockActions
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            DrawingThumbnailPreview(
                scene = block.scene,
                isSelected = drawingActions.isSelected,
                modifier = Modifier
                    .fillMaxWidth(block.widthFraction.coerceIn(0.45f, 1.0f))
                    .clickable { drawingActions.onToggleSelected() }
                    .testTag("drawing_block_preview_${block.id}")
            )

            if (drawingActions.isSelected) {
                NotesDrawingSelectionToolbar(
                    isCompactSize = block.widthFraction < 0.90f,
                    sideMenuStyle = style.sideMenuStyle,
                    cornerRadius = style.cornerRadiusDp,
                    onAddCaption = drawingActions.onToggleCaption,
                    onEdit = { drawingActions.onEdit(block) },
                    onResize = { drawingActions.onResize(block) },
                    onSaveToGallery = { drawingActions.onSaveToGallery(block) },
                    onDuplicate = { drawingActions.onDuplicate(block) },
                    onDelete = callbacks.onDelete,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(horizontal = 6.dp, vertical = 12.dp)
                )
            }
        }

        if (block.caption.isNotEmpty() || drawingActions.isCaptionEditing) {
            BasicTextField(
                value = block.caption,
                onValueChange = { callbacks.onUpdateBlock(block.copy(caption = it)) },
                textStyle = TextStyle(
                    fontFamily = LocalTurkishFontFamily.current,
                    fontSize = 13.5.sp,
                    color = Color(0xFF475569)
                ),
                cursorBrush = SolidColor(style.themeColor),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp)
                    .testTag("drawing_block_caption_input"),
                decorationBox = { inner ->
                    Box {
                        if (block.caption.isEmpty()) {
                            Text(
                                text = "Çizime not ekleyin...",
                                style = TextStyle(
                                    fontFamily = LocalTurkishFontFamily.current,
                                    fontSize = 13.5.sp,
                                    color = Color(0xFF94A3B8)
                                )
                            )
                        }
                        inner()
                    }
                }
            )
        }

        if (style.showBlockControls) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                NotesBlockControlsRow(
                    canMoveUp = index > 0,
                    canMoveDown = index < totalCount - 1,
                    canDelete = true,
                    isInsertMenuOpen = isInsertMenuOpen,
                    themeColor = style.themeColor,
                    sideMenuStyle = style.sideMenuStyle,
                    cornerRadius = style.cornerRadiusDp,
                    onToggleInsertMenu = callbacks.onToggleInsertMenu,
                    onMoveUp = callbacks.onMoveUp,
                    onMoveDown = callbacks.onMoveDown,
                    onDelete = callbacks.onDelete
                )
            }
        }
    }
}

private fun computeNumberedIndex(blocks: List<NoteBlock>, targetIndex: Int): Int {
    var count = 0
    for (i in 0..targetIndex) {
        val b = blocks[i]
        if (b is NoteBlock.TextBlock && b.listStyle == NoteListStyle.NUMBERED) {
            count++
        } else {
            count = 0
        }
    }
    return count.coerceAtLeast(1)
}

@Composable
private fun NotesDrawingSelectionToolbar(
    isCompactSize: Boolean,
    sideMenuStyle: OverlaySurfaceStyle = OverlaySurfaceStyle.FROSTED_DARK,
    cornerRadius: Dp = 5.dp,
    onAddCaption: () -> Unit,
    onEdit: () -> Unit,
    onResize: () -> Unit,
    onSaveToGallery: () -> Unit,
    onDuplicate: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = resolveSideMenuNotesPalette(sideMenuStyle)
    Surface(
        shape = RoundedCornerShape(cornerRadius),
        color = palette.surfaceBg,
        shadowElevation = 0.dp,
        border = palette.surfaceBorder,
        modifier = modifier.testTag("drawing_selection_toolbar")
    ) {
        Row(
            modifier = Modifier
                .then(
                    if (palette.useGlassSheen) {
                        Modifier.background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = 0.22f),
                                    Color.White.copy(alpha = 0.06f),
                                    Color.White.copy(alpha = 0.12f)
                                )
                            )
                        )
                    } else Modifier
                )
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 8.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val ink = palette.contentColor

            // 1) Not / Açıklama ekle (yuvarlatılmış konuşma balonu + 2 çizgi)
            DrawingToolbarIconAction(
                tag = "drawing_action_caption",
                onClick = onAddCaption
            ) {
                Canvas(modifier = Modifier.size(22.dp)) {
                    val w = size.width
                    val h = size.height
                    val st = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                    val bubble = Path().apply {
                        moveTo(w * 0.24f, h * 0.20f)
                        lineTo(w * 0.76f, h * 0.20f)
                        quadraticTo(w * 0.86f, h * 0.20f, w * 0.86f, h * 0.30f)
                        lineTo(w * 0.86f, h * 0.62f)
                        quadraticTo(w * 0.86f, h * 0.72f, w * 0.76f, h * 0.72f)
                        lineTo(w * 0.40f, h * 0.72f)
                        lineTo(w * 0.25f, h * 0.86f)
                        lineTo(w * 0.25f, h * 0.72f)
                        lineTo(w * 0.24f, h * 0.72f)
                        quadraticTo(w * 0.14f, h * 0.72f, w * 0.14f, h * 0.62f)
                        lineTo(w * 0.14f, h * 0.30f)
                        quadraticTo(w * 0.14f, h * 0.20f, w * 0.24f, h * 0.20f)
                        close()
                    }
                    drawPath(path = bubble, color = ink, style = st)
                    drawLine(ink, Offset(w * 0.31f, h * 0.39f), Offset(w * 0.69f, h * 0.39f), st.width, StrokeCap.Round)
                    drawLine(ink, Offset(w * 0.31f, h * 0.54f), Offset(w * 0.53f, h * 0.54f), st.width, StrokeCap.Round)
                }
            }

            // 2) Çizimi tekrar düzenlemeye gönder (akıcı dalgalı çizgi)
            DrawingToolbarIconAction(
                tag = "drawing_action_edit",
                onClick = onEdit
            ) {
                Canvas(modifier = Modifier.size(22.dp)) {
                    val w = size.width
                    val h = size.height
                    val st = Stroke(width = 1.85.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                    val wave = Path().apply {
                        moveTo(w * 0.14f, h * 0.70f)
                        cubicTo(w * 0.28f, h * 0.38f, w * 0.48f, h * 0.14f, w * 0.52f, h * 0.30f)
                        cubicTo(w * 0.56f, h * 0.44f, w * 0.38f, h * 0.64f, w * 0.44f, h * 0.70f)
                        cubicTo(w * 0.50f, h * 0.76f, w * 0.68f, h * 0.46f, w * 0.74f, h * 0.54f)
                        cubicTo(w * 0.78f, h * 0.60f, w * 0.68f, h * 0.78f, w * 0.86f, h * 0.76f)
                    }
                    drawPath(path = wave, color = ink, style = st)
                }
            }

            // 3) Boyut ayarlama (yuvarlatılmış kare + içe/dışa köşe okları)
            DrawingToolbarIconAction(
                tag = "drawing_action_resize",
                onClick = onResize
            ) {
                Canvas(modifier = Modifier.size(22.dp)) {
                    val w = size.width
                    val h = size.height
                    val st = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                    drawRoundRect(
                        color = ink,
                        topLeft = Offset(w * 0.14f, h * 0.18f),
                        size = Size(w * 0.72f, h * 0.64f),
                        cornerRadius = CornerRadius(3.5.dp.toPx(), 3.5.dp.toPx()),
                        style = st
                    )
                    if (!isCompactSize) {
                        // İçe dönük küçültme okları (↘ ↖)
                        drawLine(ink, Offset(w * 0.26f, h * 0.30f), Offset(w * 0.43f, h * 0.47f), st.width, StrokeCap.Round)
                        drawLine(ink, Offset(w * 0.31f, h * 0.47f), Offset(w * 0.43f, h * 0.47f), st.width, StrokeCap.Round)
                        drawLine(ink, Offset(w * 0.43f, h * 0.35f), Offset(w * 0.43f, h * 0.47f), st.width, StrokeCap.Round)

                        drawLine(ink, Offset(w * 0.74f, h * 0.70f), Offset(w * 0.57f, h * 0.53f), st.width, StrokeCap.Round)
                        drawLine(ink, Offset(w * 0.57f, h * 0.53f), Offset(w * 0.69f, h * 0.53f), st.width, StrokeCap.Round)
                        drawLine(ink, Offset(w * 0.57f, h * 0.53f), Offset(w * 0.57f, h * 0.65f), st.width, StrokeCap.Round)
                    } else {
                        // Dışa dönük büyütme okları (↖ ↘)
                        drawLine(ink, Offset(w * 0.43f, h * 0.46f), Offset(w * 0.26f, h * 0.30f), st.width, StrokeCap.Round)
                        drawLine(ink, Offset(w * 0.26f, h * 0.30f), Offset(w * 0.38f, h * 0.30f), st.width, StrokeCap.Round)
                        drawLine(ink, Offset(w * 0.26f, h * 0.30f), Offset(w * 0.26f, h * 0.42f), st.width, StrokeCap.Round)

                        drawLine(ink, Offset(w * 0.57f, h * 0.54f), Offset(w * 0.74f, h * 0.70f), st.width, StrokeCap.Round)
                        drawLine(ink, Offset(w * 0.62f, h * 0.70f), Offset(w * 0.74f, h * 0.70f), st.width, StrokeCap.Round)
                        drawLine(ink, Offset(w * 0.74f, h * 0.58f), Offset(w * 0.74f, h * 0.70f), st.width, StrokeCap.Round)
                    }
                }
            }

            // 4) Cihaza / galeriye kaydet (sol üst güneş noktası + 2 kavisli tepe)
            DrawingToolbarIconAction(
                tag = "drawing_action_save",
                onClick = onSaveToGallery
            ) {
                Canvas(modifier = Modifier.size(22.dp)) {
                    val w = size.width
                    val h = size.height
                    val st = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                    drawRoundRect(
                        color = ink,
                        topLeft = Offset(w * 0.14f, h * 0.18f),
                        size = Size(w * 0.72f, h * 0.64f),
                        cornerRadius = CornerRadius(3.5.dp.toPx(), 3.5.dp.toPx()),
                        style = st
                    )
                    drawCircle(color = ink, radius = 1.55.dp.toPx(), center = Offset(w * 0.35f, h * 0.37f))
                    drawPath(
                        path = Path().apply {
                            moveTo(w * 0.16f, h * 0.78f)
                            quadraticTo(w * 0.37f, h * 0.52f, w * 0.62f, h * 0.80f)
                            moveTo(w * 0.54f, h * 0.70f)
                            quadraticTo(w * 0.70f, h * 0.50f, w * 0.84f, h * 0.74f)
                        },
                        color = ink,
                        style = st
                    )
                }
            }

            // 5) Kopyala (çift sayfa + sağ üst katlı köşe)
            DrawingToolbarIconAction(
                tag = "drawing_action_copy",
                onClick = onDuplicate
            ) {
                Canvas(modifier = Modifier.size(22.dp)) {
                    val w = size.width
                    val h = size.height
                    val st = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                    val frontPage = Path().apply {
                        moveTo(w * 0.38f, h * 0.14f)
                        lineTo(w * 0.68f, h * 0.14f)
                        lineTo(w * 0.82f, h * 0.28f)
                        lineTo(w * 0.82f, h * 0.64f)
                        quadraticTo(w * 0.82f, h * 0.73f, w * 0.73f, h * 0.73f)
                        lineTo(w * 0.38f, h * 0.73f)
                        quadraticTo(w * 0.29f, h * 0.73f, w * 0.29f, h * 0.64f)
                        lineTo(w * 0.29f, h * 0.23f)
                        quadraticTo(w * 0.29f, h * 0.14f, w * 0.38f, h * 0.14f)
                        close()
                    }
                    drawPath(path = frontPage, color = ink, style = st)
                    drawPath(
                        path = Path().apply {
                            moveTo(w * 0.68f, h * 0.14f)
                            lineTo(w * 0.68f, h * 0.28f)
                            lineTo(w * 0.82f, h * 0.28f)
                        },
                        color = ink,
                        style = st
                    )
                    drawPath(
                        path = Path().apply {
                            moveTo(w * 0.29f, h * 0.30f)
                            lineTo(w * 0.25f, h * 0.30f)
                            quadraticTo(w * 0.18f, h * 0.30f, w * 0.18f, h * 0.38f)
                            lineTo(w * 0.18f, h * 0.77f)
                            quadraticTo(w * 0.18f, h * 0.86f, w * 0.27f, h * 0.86f)
                            lineTo(w * 0.60f, h * 0.86f)
                            quadraticTo(w * 0.68f, h * 0.86f, w * 0.68f, h * 0.78f)
                            lineTo(w * 0.68f, h * 0.73f)
                        },
                        color = ink,
                        style = st
                    )
                }
            }

            // 6) Sil (yalın çöp kutusu)
            DrawingToolbarIconAction(
                tag = "drawing_action_delete",
                onClick = onDelete
            ) {
                Canvas(modifier = Modifier.size(22.dp)) {
                    val w = size.width
                    val h = size.height
                    val st = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                    drawLine(ink, Offset(w * 0.18f, h * 0.28f), Offset(w * 0.82f, h * 0.28f), st.width, StrokeCap.Round)
                    drawLine(ink, Offset(w * 0.37f, h * 0.16f), Offset(w * 0.63f, h * 0.16f), st.width, StrokeCap.Round)
                    drawPath(
                        path = Path().apply {
                            moveTo(w * 0.27f, h * 0.28f)
                            lineTo(w * 0.32f, h * 0.81f)
                            quadraticTo(w * 0.33f, h * 0.85f, w * 0.38f, h * 0.85f)
                            lineTo(w * 0.62f, h * 0.85f)
                            quadraticTo(w * 0.67f, h * 0.85f, w * 0.68f, h * 0.81f)
                            lineTo(w * 0.73f, h * 0.28f)
                        },
                        color = ink,
                        style = st
                    )
                }
            }
        }
    }
}

@Composable
private fun DrawingToolbarIconAction(
    tag: String,
    onClick: () -> Unit,
    content: @Composable () -> Unit
) {
    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .testTag(tag),
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}
