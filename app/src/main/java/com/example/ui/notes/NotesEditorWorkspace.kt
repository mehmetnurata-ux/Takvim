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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import com.example.dream.DreamCalendarManager
import com.example.ui.components.DayTrackerRecordsSection
import com.example.ui.screens.ElementVisibilityManager
import com.example.ui.screens.ImageStorageHelper
import com.example.ui.theme.LocalTurkishFontFamily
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
                onTitleChange = { newTitle ->
                    persistDocument(document.copy(title = newTitle), syncTitle = true)
                },
                onAddHeadingBlock = { insertBlockAfter(focusedBlockId, NoteBlock.HeadingBlock()) },
                onAddTextBlock = { insertBlockAfter(focusedBlockId, NoteBlock.TextBlock()) }
            )

            document.blocks.forEachIndexed { idx, block ->
                NoteBlockItemView(
                    block = block,
                    index = idx,
                    totalCount = document.blocks.size,
                    numberedIndex = computeNumberedIndex(document.blocks, idx),
                    isFocused = focusedBlockId == block.id,
                    isInsertMenuOpen = insertMenuAnchorBlockId == block.id,
                    themeColor = themeColor,
                    bodyFontSizeSp = bodyFontSizeSp,
                    headingFontSizeSp = headingFontSizeSp,
                    lineHeightSp = extraLineHeight,
                    letterSpacingSp = (noteLetterSpacingOffset * 0.25f).sp,
                    onFocus = { focusedBlockId = block.id },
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
                    onEditDrawing = { drawBlock ->
                        selectedDrawingBlockId = null
                        editingDrawingBlockId = drawBlock.id
                        isDrawingOverlayOpen = true
                    },
                    isDrawingSelected = selectedDrawingBlockId == block.id,
                    isDrawingCaptionEditing = editingDrawingCaptionBlockId == block.id,
                    onToggleDrawingSelected = {
                        selectedDrawingBlockId = if (selectedDrawingBlockId == block.id) null else block.id
                    },
                    onToggleDrawingCaption = {
                        editingDrawingCaptionBlockId = if (editingDrawingCaptionBlockId == block.id) null else block.id
                        selectedDrawingBlockId = null
                    },
                    onResizeDrawing = { drawBlock ->
                        val nextScale = when {
                            drawBlock.widthFraction >= 0.90f -> 0.72f
                            drawBlock.widthFraction >= 0.65f -> 0.50f
                            else -> 1.0f
                        }
                        replaceBlock(drawBlock.id) { (it as NoteBlock.DrawingBlock).copy(widthFraction = nextScale) }
                    },
                    onSaveDrawingToGallery = { drawBlock ->
                        val saved = saveDrawingSceneToGallery(context, drawBlock.scene)
                        Toast.makeText(
                            context,
                            if (saved) "Çizim galeriye kaydedildi" else "Çizim kaydedilemedi",
                            Toast.LENGTH_SHORT
                        ).show()
                        selectedDrawingBlockId = null
                    },
                    onDuplicateDrawing = { drawBlock ->
                        insertBlockAfter(
                            drawBlock.id,
                            drawBlock.copy(id = java.util.UUID.randomUUID().toString())
                        )
                        selectedDrawingBlockId = null
                        Toast.makeText(context, "Çizim kopyalandı", Toast.LENGTH_SHORT).show()
                    },
                    onOpenImages = { uris, imgIdx ->
                        val all = document.allEmbeddedImageUris().ifEmpty { uris }
                        val clickedUri = uris.getOrNull(imgIdx)
                        val globalIdx = if (clickedUri != null) all.indexOf(clickedUri).coerceAtLeast(0) else 0
                        onOpenImageViewer(all, globalIdx)
                    }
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
                        NoteBlockItemView(
                            block = block,
                            index = idx,
                            totalCount = document.blocks.size,
                            numberedIndex = computeNumberedIndex(document.blocks, idx),
                            isFocused = focusedBlockId == block.id,
                            isInsertMenuOpen = insertMenuAnchorBlockId == block.id,
                            themeColor = themeColor,
                            bodyFontSizeSp = bodyFontSizeSp,
                            headingFontSizeSp = headingFontSizeSp,
                            lineHeightSp = extraLineHeight,
                            letterSpacingSp = (noteLetterSpacingOffset * 0.25f).sp,
                            onFocus = { focusedBlockId = block.id },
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
                            onEditDrawing = { drawBlock ->
                                selectedDrawingBlockId = null
                                editingDrawingBlockId = drawBlock.id
                                isDrawingOverlayOpen = true
                            },
                            isDrawingSelected = selectedDrawingBlockId == block.id,
                            isDrawingCaptionEditing = editingDrawingCaptionBlockId == block.id,
                            onToggleDrawingSelected = {
                                selectedDrawingBlockId = if (selectedDrawingBlockId == block.id) null else block.id
                            },
                            onToggleDrawingCaption = {
                                editingDrawingCaptionBlockId = if (editingDrawingCaptionBlockId == block.id) null else block.id
                                selectedDrawingBlockId = null
                            },
                            onResizeDrawing = { drawBlock ->
                                val nextScale = when {
                                    drawBlock.widthFraction >= 0.90f -> 0.72f
                                    drawBlock.widthFraction >= 0.65f -> 0.50f
                                    else -> 1.0f
                                }
                                replaceBlock(drawBlock.id) { (it as NoteBlock.DrawingBlock).copy(widthFraction = nextScale) }
                            },
                            onSaveDrawingToGallery = { drawBlock ->
                                val saved = saveDrawingSceneToGallery(context, drawBlock.scene)
                                Toast.makeText(
                                    context,
                                    if (saved) "Çizim galeriye kaydedildi" else "Çizim kaydedilemedi",
                                    Toast.LENGTH_SHORT
                                ).show()
                                selectedDrawingBlockId = null
                            },
                            onDuplicateDrawing = { drawBlock ->
                                insertBlockAfter(
                                    drawBlock.id,
                                    drawBlock.copy(id = java.util.UUID.randomUUID().toString())
                                )
                                selectedDrawingBlockId = null
                                Toast.makeText(context, "Çizim kopyalandı", Toast.LENGTH_SHORT).show()
                            },
                            onOpenImages = { uris, imgIdx ->
                                val all = document.allEmbeddedImageUris().ifEmpty { uris }
                                val clickedUri = uris.getOrNull(imgIdx)
                                val globalIdx = if (clickedUri != null) all.indexOf(clickedUri).coerceAtLeast(0) else 0
                                onOpenImageViewer(all, globalIdx)
                            },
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

                // Alt Format Paneli (T tuşu aktifken)
                AnimatedVisibility(visible = isFormatBarOpen && !isDrawingOverlayOpen) {
                    XiaomiTextFormatPanel(
                        focusedTextBlock = focusedTextBlock,
                        isHeadingFocused = focusedBlock is NoteBlock.HeadingBlock,
                        themeColor = themeColor,
                        onToggleBold = { applySpanOrToggleBlock(NoteSpanType.BOLD) },
                        onToggleItalic = { applySpanOrToggleBlock(NoteSpanType.ITALIC) },
                        onToggleUnderline = { applySpanOrToggleBlock(NoteSpanType.UNDERLINE) },
                        onToggleStrike = { applySpanOrToggleBlock(NoteSpanType.STRIKE) },
                        onApplyTextColor = { hex -> applySpanOrToggleBlock(NoteSpanType.COLOR, hex) },
                        onApplyHighlight = { hex -> applySpanOrToggleBlock(NoteSpanType.HIGHLIGHT, hex) },
                        onToggleListStyle = { style ->
                            applyFormattingToFocused { block ->
                                block.copy(listStyle = if (block.listStyle == style) NoteListStyle.NONE else style)
                            }
                        },
                        onToggleHeading = {
                            val current = focusedBlock
                            if (current is NoteBlock.TextBlock) {
                                replaceBlock(current.id) { NoteBlock.HeadingBlock(id = current.id, text = current.text) }
                            } else if (current is NoteBlock.HeadingBlock) {
                                replaceBlock(current.id) { NoteBlock.TextBlock(id = current.id, text = current.text) }
                            } else {
                                insertBlockAfter(focusedBlockId, NoteBlock.HeadingBlock())
                            }
                        }
                    )
                }

                // Alt Bar (Ayarlardan açılıp kapatılabilir)
                if (ElementVisibilityManager.showNotesBottomBar) {
                    XiaomiNotesBottomToolbar(
                        isRecordingAudio = isRecordingThisNote,
                        isFormatBarOpen = isFormatBarOpen,
                        themeColor = themeColor,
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

@Composable
private fun NoteBlockItemView(
    block: NoteBlock,
    index: Int,
    totalCount: Int,
    numberedIndex: Int,
    isFocused: Boolean,
    isInsertMenuOpen: Boolean,
    themeColor: Color,
    bodyFontSizeSp: androidx.compose.ui.unit.TextUnit,
    headingFontSizeSp: androidx.compose.ui.unit.TextUnit,
    lineHeightSp: androidx.compose.ui.unit.TextUnit,
    letterSpacingSp: androidx.compose.ui.unit.TextUnit,
    onFocus: () -> Unit,
    onSelectionChanged: (TextRange) -> Unit,
    onUpdateBlock: (NoteBlock) -> Unit,
    onToggleInsertMenu: () -> Unit,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onDelete: () -> Unit,
    onInsertAction: (NotesToolKind) -> Unit,
    onEditDrawing: (NoteBlock.DrawingBlock) -> Unit,
    isDrawingSelected: Boolean,
    isDrawingCaptionEditing: Boolean,
    onToggleDrawingSelected: () -> Unit,
    onToggleDrawingCaption: () -> Unit,
    onResizeDrawing: (NoteBlock.DrawingBlock) -> Unit,
    onSaveDrawingToGallery: (NoteBlock.DrawingBlock) -> Unit,
    onDuplicateDrawing: (NoteBlock.DrawingBlock) -> Unit,
    onOpenImages: (List<String>, Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        when (block) {
            is NoteBlock.HeadingBlock -> {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .width(3.dp)
                            .height(20.dp)
                            .background(themeColor, RoundedCornerShape(2.dp))
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    BasicTextField(
                        value = block.text,
                        onValueChange = { onUpdateBlock(block.copy(text = it)) },
                        textStyle = TextStyle(
                            fontFamily = LocalTurkishFontFamily.current,
                            fontSize = headingFontSizeSp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF0F172A)
                        ),
                        cursorBrush = SolidColor(themeColor),
                        modifier = Modifier
                            .weight(1f)
                            .onFocusChanged { if (it.isFocused) onFocus() },
                        decorationBox = { inner ->
                            Box {
                                if (block.text.isEmpty()) {
                                    Text(
                                        text = "Bölüm başlığı...",
                                        style = TextStyle(
                                            fontFamily = LocalTurkishFontFamily.current,
                                            fontSize = headingFontSizeSp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFFCBD5E1)
                                        )
                                    )
                                }
                                inner()
                            }
                        }
                    )
                    if (isFocused || isInsertMenuOpen) {
                        NotesBlockControlsRow(
                            canMoveUp = index > 0,
                            canMoveDown = index < totalCount - 1,
                            canDelete = totalCount > 1 || block.text.isNotEmpty(),
                            isInsertMenuOpen = isInsertMenuOpen,
                            themeColor = themeColor,
                            onToggleInsertMenu = onToggleInsertMenu,
                            onMoveUp = onMoveUp,
                            onMoveDown = onMoveDown,
                            onDelete = onDelete
                        )
                    }
                }
            }

            is NoteBlock.TextBlock -> {
                var tfv by remember(block.id, block.text) {
                    mutableStateOf(TextFieldValue(text = block.text, selection = TextRange(block.text.length)))
                }
                val visualTx = NotesRichTextVisualTransformation(block)
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Top
                    ) {
                        if (block.listStyle == NoteListStyle.BULLET) {
                            Text(
                                text = "•",
                                style = TextStyle(fontSize = bodyFontSizeSp, fontWeight = FontWeight.Bold, color = themeColor),
                                modifier = Modifier.padding(end = 8.dp, top = 2.dp)
                            )
                        } else if (block.listStyle == NoteListStyle.NUMBERED) {
                            Text(
                                text = "$numberedIndex.",
                                style = TextStyle(fontSize = bodyFontSizeSp, fontWeight = FontWeight.SemiBold, color = themeColor),
                                modifier = Modifier.padding(end = 8.dp, top = 2.dp)
                            )
                        }
                        BasicTextField(
                            value = tfv,
                            onValueChange = { updated ->
                                tfv = updated
                                onSelectionChanged(updated.selection)
                                if (updated.text != block.text) {
                                    onUpdateBlock(block.copy(text = updated.text))
                                }
                            },
                            visualTransformation = visualTx,
                            textStyle = TextStyle(
                                fontFamily = LocalTurkishFontFamily.current,
                                fontSize = bodyFontSizeSp,
                                lineHeight = lineHeightSp,
                                letterSpacing = letterSpacingSp,
                                color = Color(0xFF1E293B)
                            ),
                            cursorBrush = SolidColor(themeColor),
                            modifier = Modifier
                                .weight(1f)
                                .onFocusChanged { if (it.isFocused) onFocus() }
                                .testTag("notes_text_block_${block.id}"),
                            decorationBox = { inner ->
                                Box(modifier = Modifier.fillMaxWidth()) {
                                    if (block.text.isEmpty() && index == 0) {
                                        Text(
                                            text = "Not yazmaya başla...",
                                            style = TextStyle(
                                                fontFamily = LocalTurkishFontFamily.current,
                                                fontSize = bodyFontSizeSp,
                                                color = Color(0xFFCBD5E1)
                                            )
                                        )
                                    }
                                    inner()
                                }
                            }
                        )
                    }
                    if (isFocused || isInsertMenuOpen) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            NotesBlockControlsRow(
                                canMoveUp = index > 0,
                                canMoveDown = index < totalCount - 1,
                                canDelete = totalCount > 1 || block.text.isNotEmpty(),
                                isInsertMenuOpen = isInsertMenuOpen,
                                themeColor = themeColor,
                                onToggleInsertMenu = onToggleInsertMenu,
                                onMoveUp = onMoveUp,
                                onMoveDown = onMoveDown,
                                onDelete = onDelete
                            )
                        }
                    }
                }
            }

            is NoteBlock.ChecklistBlock -> {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(6.dp))
                            .clickable {
                                onFocus()
                                onUpdateBlock(block.copy(isChecked = !block.isChecked))
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(20.dp)
                                .clip(RoundedCornerShape(5.dp))
                                .background(if (block.isChecked) themeColor else Color.Transparent)
                                .border(
                                    1.6.dp,
                                    if (block.isChecked) themeColor else Color(0xFF94A3B8),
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
                        onValueChange = { onUpdateBlock(block.copy(text = it)) },
                        textStyle = TextStyle(
                            fontFamily = LocalTurkishFontFamily.current,
                            fontSize = bodyFontSizeSp,
                            color = if (block.isChecked) Color(0xFF94A3B8) else Color(0xFF1E293B),
                            textDecoration = if (block.isChecked) TextDecoration.LineThrough else TextDecoration.None
                        ),
                        cursorBrush = SolidColor(themeColor),
                        modifier = Modifier
                            .weight(1f)
                            .onFocusChanged { if (it.isFocused) onFocus() },
                        decorationBox = { inner ->
                            Box {
                                if (block.text.isEmpty()) {
                                    Text(
                                        text = "Yapılacak madde...",
                                        style = TextStyle(fontSize = bodyFontSizeSp, color = Color(0xFFCBD5E1))
                                    )
                                }
                                inner()
                            }
                        }
                    )
                    NotesBlockControlsRow(
                        canMoveUp = index > 0,
                        canMoveDown = index < totalCount - 1,
                        canDelete = true,
                        isInsertMenuOpen = isInsertMenuOpen,
                        themeColor = themeColor,
                        onToggleInsertMenu = onToggleInsertMenu,
                        onMoveUp = onMoveUp,
                        onMoveDown = onMoveDown,
                        onDelete = onDelete
                    )
                }
            }

            is NoteBlock.VoiceBlock -> {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    NotesSavedVoiceCard(
                        block = block,
                        onDelete = onDelete
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        NotesBlockControlsRow(
                            canMoveUp = index > 0,
                            canMoveDown = index < totalCount - 1,
                            canDelete = true,
                            isInsertMenuOpen = isInsertMenuOpen,
                            themeColor = themeColor,
                            onToggleInsertMenu = onToggleInsertMenu,
                            onMoveUp = onMoveUp,
                            onMoveDown = onMoveDown,
                            onDelete = onDelete
                        )
                    }
                }
            }

            is NoteBlock.ImageBlock -> {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (block.uris.size == 1) {
                        Card(
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(1.45f)
                                .clickable { onOpenImages(block.uris, 0) }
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
                                                    .clickable { onOpenImages(block.uris, imgIdx) }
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
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        NotesBlockControlsRow(
                            canMoveUp = index > 0,
                            canMoveDown = index < totalCount - 1,
                            canDelete = true,
                            isInsertMenuOpen = isInsertMenuOpen,
                            themeColor = themeColor,
                            onToggleInsertMenu = onToggleInsertMenu,
                            onMoveUp = onMoveUp,
                            onMoveDown = onMoveDown,
                            onDelete = onDelete
                        )
                    }
                }
            }

            is NoteBlock.DrawingBlock -> {
                Column(
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(block.widthFraction.coerceIn(0.45f, 1.0f))
                            .align(Alignment.CenterHorizontally)
                    ) {
                        DrawingThumbnailPreview(
                            scene = block.scene,
                            isSelected = isDrawingSelected,
                            modifier = Modifier
                                .clickable { onToggleDrawingSelected() }
                                .testTag("drawing_block_preview_${block.id}")
                        )

                        if (isDrawingSelected) {
                            NotesDrawingSelectionToolbar(
                                isCompactSize = block.widthFraction < 0.90f,
                                onAddCaption = onToggleDrawingCaption,
                                onEdit = { onEditDrawing(block) },
                                onResize = { onResizeDrawing(block) },
                                onSaveToGallery = { onSaveDrawingToGallery(block) },
                                onDuplicate = { onDuplicateDrawing(block) },
                                onDelete = onDelete,
                                modifier = Modifier
                                    .align(Alignment.Center)
                                    .padding(horizontal = 8.dp)
                            )
                        }
                    }

                    if (block.caption.isNotEmpty() || isDrawingCaptionEditing) {
                        BasicTextField(
                            value = block.caption,
                            onValueChange = { onUpdateBlock(block.copy(caption = it)) },
                            textStyle = TextStyle(
                                fontFamily = LocalTurkishFontFamily.current,
                                fontSize = 13.5.sp,
                                color = Color(0xFF475569)
                            ),
                            cursorBrush = SolidColor(themeColor),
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

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        NotesBlockControlsRow(
                            canMoveUp = index > 0,
                            canMoveDown = index < totalCount - 1,
                            canDelete = true,
                            isInsertMenuOpen = isInsertMenuOpen,
                            themeColor = themeColor,
                            onToggleInsertMenu = onToggleInsertMenu,
                            onMoveUp = onMoveUp,
                            onMoveDown = onMoveDown,
                            onDelete = onDelete
                        )
                    }
                }
            }
        }

        if (isInsertMenuOpen) {
            NotesInsertBetweenBar(
                themeColor = themeColor,
                onInsertHeading = { onInsertAction(NotesToolKind.ADD_HEADING) },
                onInsertText = { onInsertAction(NotesToolKind.ADD_NOTE) },
                onInsertChecklist = { onInsertAction(NotesToolKind.CHECKLIST) },
                onInsertVoice = { onInsertAction(NotesToolKind.VOICE) },
                onInsertImage = { onInsertAction(NotesToolKind.IMAGE) },
                onInsertDrawing = { onInsertAction(NotesToolKind.DRAWING) }
            )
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
    onAddCaption: () -> Unit,
    onEdit: () -> Unit,
    onResize: () -> Unit,
    onSaveToGallery: () -> Unit,
    onDuplicate: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color.White,
        shadowElevation = 8.dp,
        border = BorderStroke(0.5.dp, Color(0xFFE5E7EB)),
        modifier = modifier.testTag("drawing_selection_toolbar")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.spacedBy(0.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val ink = Color(0xFF1F2937)

            // 1) Not / Açıklama ekle
            DrawingToolbarIconAction(
                tag = "drawing_action_caption",
                onClick = onAddCaption
            ) {
                Canvas(modifier = Modifier.size(20.dp)) {
                    val w = size.width
                    val h = size.height
                    val st = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                    val bubble = Path().apply {
                        moveTo(w * 0.14f, h * 0.20f)
                        lineTo(w * 0.86f, h * 0.20f)
                        lineTo(w * 0.86f, h * 0.72f)
                        lineTo(w * 0.42f, h * 0.72f)
                        lineTo(w * 0.22f, h * 0.88f)
                        lineTo(w * 0.22f, h * 0.72f)
                        lineTo(w * 0.14f, h * 0.72f)
                        close()
                    }
                    drawPath(path = bubble, color = ink, style = st)
                    drawLine(ink, Offset(w * 0.30f, h * 0.39f), Offset(w * 0.70f, h * 0.39f), st.width, StrokeCap.Round)
                    drawLine(ink, Offset(w * 0.30f, h * 0.54f), Offset(w * 0.58f, h * 0.54f), st.width, StrokeCap.Round)
                }
            }

            // 2) Çizimi tekrar düzenlemeye gönder (dalgalı çizgi)
            DrawingToolbarIconAction(
                tag = "drawing_action_edit",
                onClick = onEdit
            ) {
                Canvas(modifier = Modifier.size(20.dp)) {
                    val w = size.width
                    val h = size.height
                    val st = Stroke(width = 1.7.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                    val wave = Path().apply {
                        moveTo(w * 0.12f, h * 0.62f)
                        quadraticTo(w * 0.36f, h * 0.06f, w * 0.52f, h * 0.48f)
                        quadraticTo(w * 0.64f, h * 0.80f, w * 0.72f, h * 0.58f)
                        quadraticTo(w * 0.79f, h * 0.44f, w * 0.88f, h * 0.78f)
                    }
                    drawPath(path = wave, color = ink, style = st)
                }
            }

            // 3) Boyut ayarlama (içe / dışa köşe okları)
            DrawingToolbarIconAction(
                tag = "drawing_action_resize",
                onClick = onResize
            ) {
                Canvas(modifier = Modifier.size(20.dp)) {
                    val w = size.width
                    val h = size.height
                    val st = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                    drawRoundRect(
                        color = ink,
                        topLeft = Offset(w * 0.12f, h * 0.16f),
                        size = Size(w * 0.76f, h * 0.68f),
                        cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx()),
                        style = st
                    )
                    if (!isCompactSize) {
                        // Küçült okları (içe dönük ↘ ↖)
                        drawLine(ink, Offset(w * 0.24f, h * 0.28f), Offset(w * 0.43f, h * 0.46f), st.width, StrokeCap.Round)
                        drawLine(ink, Offset(w * 0.30f, h * 0.46f), Offset(w * 0.43f, h * 0.46f), st.width, StrokeCap.Round)
                        drawLine(ink, Offset(w * 0.43f, h * 0.33f), Offset(w * 0.43f, h * 0.46f), st.width, StrokeCap.Round)

                        drawLine(ink, Offset(w * 0.76f, h * 0.72f), Offset(w * 0.57f, h * 0.54f), st.width, StrokeCap.Round)
                        drawLine(ink, Offset(w * 0.57f, h * 0.54f), Offset(w * 0.70f, h * 0.54f), st.width, StrokeCap.Round)
                        drawLine(ink, Offset(w * 0.57f, h * 0.54f), Offset(w * 0.57f, h * 0.67f), st.width, StrokeCap.Round)
                    } else {
                        // Büyüt okları (dışa dönük ↖ ↘)
                        drawLine(ink, Offset(w * 0.42f, h * 0.45f), Offset(w * 0.24f, h * 0.28f), st.width, StrokeCap.Round)
                        drawLine(ink, Offset(w * 0.24f, h * 0.28f), Offset(w * 0.37f, h * 0.28f), st.width, StrokeCap.Round)
                        drawLine(ink, Offset(w * 0.24f, h * 0.28f), Offset(w * 0.24f, h * 0.41f), st.width, StrokeCap.Round)

                        drawLine(ink, Offset(w * 0.58f, h * 0.55f), Offset(w * 0.76f, h * 0.72f), st.width, StrokeCap.Round)
                        drawLine(ink, Offset(w * 0.63f, h * 0.72f), Offset(w * 0.76f, h * 0.72f), st.width, StrokeCap.Round)
                        drawLine(ink, Offset(w * 0.76f, h * 0.59f), Offset(w * 0.76f, h * 0.72f), st.width, StrokeCap.Round)
                    }
                }
            }

            // 4) Cihaza / galeriye kaydet (dağ + güneş galeri simgesi)
            DrawingToolbarIconAction(
                tag = "drawing_action_save",
                onClick = onSaveToGallery
            ) {
                Canvas(modifier = Modifier.size(20.dp)) {
                    val w = size.width
                    val h = size.height
                    val st = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                    drawRoundRect(
                        color = ink,
                        topLeft = Offset(w * 0.12f, h * 0.16f),
                        size = Size(w * 0.76f, h * 0.68f),
                        cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx()),
                        style = st
                    )
                    drawCircle(color = ink, radius = 1.6.dp.toPx(), center = Offset(w * 0.64f, h * 0.36f))
                    val mtn = Path().apply {
                        moveTo(w * 0.15f, h * 0.78f)
                        lineTo(w * 0.40f, h * 0.46f)
                        lineTo(w * 0.60f, h * 0.70f)
                        lineTo(w * 0.73f, h * 0.56f)
                        lineTo(w * 0.85f, h * 0.78f)
                    }
                    drawPath(path = mtn, color = ink, style = st)
                }
            }

            // 5) Kopyala (çift sayfa)
            DrawingToolbarIconAction(
                tag = "drawing_action_copy",
                onClick = onDuplicate
            ) {
                Canvas(modifier = Modifier.size(20.dp)) {
                    val w = size.width
                    val h = size.height
                    val st = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                    drawRoundRect(
                        color = ink,
                        topLeft = Offset(w * 0.28f, h * 0.14f),
                        size = Size(w * 0.52f, h * 0.60f),
                        cornerRadius = CornerRadius(2.5.dp.toPx(), 2.5.dp.toPx()),
                        style = st
                    )
                    drawPath(
                        path = Path().apply {
                            moveTo(w * 0.28f, h * 0.32f)
                            lineTo(w * 0.18f, h * 0.32f)
                            lineTo(w * 0.18f, h * 0.86f)
                            lineTo(w * 0.66f, h * 0.86f)
                            lineTo(w * 0.66f, h * 0.74f)
                        },
                        color = ink,
                        style = st
                    )
                }
            }

            // 6) Sil (çöp kutusu)
            DrawingToolbarIconAction(
                tag = "drawing_action_delete",
                onClick = onDelete
            ) {
                Canvas(modifier = Modifier.size(20.dp)) {
                    val w = size.width
                    val h = size.height
                    val st = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                    drawLine(ink, Offset(w * 0.18f, h * 0.28f), Offset(w * 0.82f, h * 0.28f), st.width, StrokeCap.Round)
                    drawLine(ink, Offset(w * 0.38f, h * 0.16f), Offset(w * 0.62f, h * 0.16f), st.width, StrokeCap.Round)
                    drawPath(
                        path = Path().apply {
                            moveTo(w * 0.26f, h * 0.28f)
                            lineTo(w * 0.30f, h * 0.84f)
                            lineTo(w * 0.70f, h * 0.84f)
                            lineTo(w * 0.74f, h * 0.28f)
                        },
                        color = ink,
                        style = st
                    )
                    drawLine(ink, Offset(w * 0.43f, h * 0.43f), Offset(w * 0.43f, h * 0.70f), st.width, StrokeCap.Round)
                    drawLine(ink, Offset(w * 0.57f, h * 0.43f), Offset(w * 0.57f, h * 0.70f), st.width, StrokeCap.Round)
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
