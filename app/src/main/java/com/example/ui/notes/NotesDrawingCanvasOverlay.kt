package com.example.ui.notes

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Redo
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.Image
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.ui.screens.ImageStorageHelper
import com.example.ui.theme.LocalTurkishFontFamily
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.roundToInt

private val XiaomiColorFamilies: List<List<String>> = listOf(
    listOf("#4C0519", "#881337", "#DC2626", "#FF4B4B", "#FCA5A5", "#FECACA", "#FEE2E2"), // Kırmızı
    listOf("#7C2D12", "#C2410C", "#EA580C", "#FF7833", "#FDBA74", "#FED7AA", "#FFEDD5"), // Turuncu
    listOf("#78350F", "#B45309", "#D97706", "#F59E0B", "#FCD34D", "#FDE68A", "#FEF3C7"), // Kehribar
    listOf("#713F12", "#A16207", "#CA8A04", "#FACC15", "#FEF08A", "#FEF9C3", "#FEFCE8"), // Sarı
    listOf("#365314", "#4D7C0F", "#65A30D", "#84CC16", "#BEF264", "#D9F99D", "#ECFCCB"), // Lime
    listOf("#14532D", "#15803D", "#16A34A", "#22C55E", "#86EFAC", "#BBF7D0", "#DCFCE7"), // Yeşil
    listOf("#134E4A", "#0F766E", "#0D9488", "#14B8A6", "#5EEAD4", "#99F6E4", "#CCFBF1"), // Turkuaz
    listOf("#1E3A8A", "#1D4ED8", "#2563EB", "#38BDF8", "#7DD3FC", "#BAE6FD", "#E0F2FE"), // Mavi
    listOf("#312E81", "#4338CA", "#4F46E5", "#6366F1", "#A5B4FC", "#C7D2FE", "#E0E7FF"), // Çivit
    listOf("#4C1D95", "#6D28D9", "#7C3AED", "#8B5CF6", "#C4B5FD", "#DDD6FE", "#EDE9FE"), // Mor
    listOf("#831843", "#BE185D", "#DB2777", "#EC4899", "#F9A8D4", "#FBCFE8", "#FCE7F3"), // Pembe
    listOf("#0F172A", "#1E293B", "#334155", "#64748B", "#94A3B8", "#CBD5E1", "#FFFFFF")  // Siyah/Gri
)

/**
 * Not içine kaydedilmiş çizimi pürüzsüz gösterir. Offscreen layer sayesinde ince silgi darbeleri şeffaf kalır.
 */
@Composable
fun DrawingThumbnailPreview(
    scene: DrawingSceneSnapshot,
    modifier: Modifier = Modifier
) {
    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(scene.canvasAspectRatio.coerceIn(0.6f, 2.0f))
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White)
            .border(1.dp, Color(0xFFEDEDED), RoundedCornerShape(12.dp))
    ) {
        val wPx = with(LocalDensity.current) { maxWidth.toPx() }
        val hPx = with(LocalDensity.current) { maxHeight.toPx() }

        if (scene.showDotGrid) {
            DrawingDotGridCanvas(modifier = Modifier.fillMaxSize())
        }

        scene.images.forEach { img ->
            val imgWidth = maxWidth * img.widthRatio.coerceIn(0.2f, 0.85f)
            AsyncImage(
                model = img.uri,
                contentDescription = "Çizim Görseli",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .offset {
                        IntOffset((img.normX * wPx).roundToInt(), (img.normY * hPx).roundToInt())
                    }
                    .width(imgWidth)
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(8.dp))
            )
        }

        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
        ) {
            drawStrokesScene(scene.strokes, size)
        }

        scene.textBoxes.forEach { box ->
            Text(
                text = box.text,
                style = TextStyle(
                    fontFamily = LocalTurkishFontFamily.current,
                    fontSize = (box.fontSizeSp * 0.82f).sp,
                    color = parseHexColorOrDefault(box.colorHex, Color(0xFF1E293B)),
                    fontWeight = FontWeight.Medium
                ),
                modifier = Modifier.offset {
                    IntOffset((box.normX * wPx).roundToInt(), (box.normY * hPx).roundToInt())
                }
            )
        }
    }
}

@Composable
fun NotesDrawingCanvasOverlay(
    initialScene: DrawingSceneSnapshot,
    themeColor: Color,
    onConfirm: (DrawingSceneSnapshot) -> Unit,
    onCancel: () -> Unit
) {
    val context = LocalContext.current
    BackHandler { onCancel() }

    var scene by remember(initialScene) { mutableStateOf(initialScene) }
    val undoStack = remember { mutableStateListOf<DrawingSceneSnapshot>() }
    val redoStack = remember { mutableStateListOf<DrawingSceneSnapshot>() }

    var selectedTool by remember { mutableStateOf(DrawingPenTool.PENCIL) }
    var eraserMode by remember { mutableStateOf(EraserMode.FINE_PIXEL) }
    var showEraserModePopup by remember { mutableStateOf(false) }
    var showColorPopup by remember { mutableStateOf(false) }

    var selectedFamilyIdx by remember { mutableStateOf(11) } // Başlangıç koyu antrasit/siyah
    var selectedShadeIdx by remember { mutableStateOf(0) }
    val activeColorHex = XiaomiColorFamilies[selectedFamilyIdx][selectedShadeIdx]

    var activePoints by remember { mutableStateOf<List<DrawingPointData>>(emptyList()) }
    var magnetPointer by remember { mutableStateOf<Offset?>(null) }
    var magnetAbsorbingIds by remember { mutableStateOf<Set<String>>(emptySet()) }
    var canvasSizePx by remember { mutableStateOf(IntSize(1, 1)) }

    var selectedTextBoxId by remember { mutableStateOf<String?>(null) }
    var editingTextBoxId by remember { mutableStateOf<String?>(null) }
    var editingTextDraft by remember { mutableStateOf("") }

    fun pushUndoSnapshot(before: DrawingSceneSnapshot) {
        undoStack.add(before)
        if (undoStack.size > 40) undoStack.removeAt(0)
        redoStack.clear()
    }

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val copied = ImageStorageHelper.copyImageToInternalStorage(context, uri) ?: uri.toString()
            pushUndoSnapshot(scene)
            scene = scene.copy(
                images = scene.images + DrawingImageItemData(
                    uri = copied,
                    normX = 0.25f,
                    normY = 0.22f,
                    widthRatio = 0.44f
                )
            )
        }
    }

    Surface(
        modifier = Modifier
            .fillMaxSize()
            .testTag("notes_drawing_overlay"),
        color = Color.White
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
        ) {
            // ÜST BAR: Geri Al, Yinele, Temizle, Onayla ✓
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(CircleShape)
                            .clickable(enabled = undoStack.isNotEmpty()) {
                                if (undoStack.isNotEmpty()) {
                                    redoStack.add(scene)
                                    scene = undoStack.removeAt(undoStack.lastIndex)
                                }
                            }
                            .testTag("drawing_undo_btn"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Undo,
                            contentDescription = "Geri Al",
                            tint = if (undoStack.isNotEmpty()) Color(0xFF1E293B) else Color(0xFFCBD5E1),
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(CircleShape)
                            .clickable(enabled = redoStack.isNotEmpty()) {
                                if (redoStack.isNotEmpty()) {
                                    undoStack.add(scene)
                                    scene = redoStack.removeAt(redoStack.lastIndex)
                                }
                            }
                            .testTag("drawing_redo_btn"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Redo,
                            contentDescription = "Yinele",
                            tint = if (redoStack.isNotEmpty()) Color(0xFF1E293B) else Color(0xFFCBD5E1),
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(CircleShape)
                            .clickable(enabled = !scene.isEmpty) {
                                pushUndoSnapshot(scene)
                                scene = scene.copy(strokes = emptyList(), textBoxes = emptyList(), images = emptyList())
                            }
                            .testTag("drawing_clear_btn"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.DeleteSweep,
                            contentDescription = "Tuvali Temizle",
                            tint = if (!scene.isEmpty) Color(0xFF334155) else Color(0xFFCBD5E1),
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(CircleShape)
                            .clickable {
                                val aspect = if (canvasSizePx.height > 0) {
                                    (canvasSizePx.width.toFloat() / canvasSizePx.height.toFloat()).coerceIn(0.65f, 1.45f)
                                } else 1.0f
                                onConfirm(scene.copy(canvasAspectRatio = aspect))
                            }
                            .testTag("drawing_confirm_btn"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = "Çizimi Kaydet",
                            tint = Color(0xFF1E293B),
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }

            // TUVAL ALANI
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .onSizeChanged { canvasSizePx = it }
                    .background(Color.White)
            ) {
                if (scene.showDotGrid) {
                    DrawingDotGridCanvas(modifier = Modifier.fillMaxSize())
                }

                // Çizim içi resimler
                scene.images.forEach { img ->
                    val imgW = with(LocalDensity.current) { (canvasSizePx.width * img.widthRatio).toDp() }
                    Box(
                        modifier = Modifier
                            .offset {
                                IntOffset(
                                    (img.normX * canvasSizePx.width).roundToInt(),
                                    (img.normY * canvasSizePx.height).roundToInt()
                                )
                            }
                            .width(imgW.coerceAtLeast(80.dp))
                            .aspectRatio(1f)
                            .pointerInput(img.id) {
                                detectDragGestures { change, dragAmount ->
                                    change.consume()
                                    val dx = dragAmount.x / canvasSizePx.width.coerceAtLeast(1)
                                    val dy = dragAmount.y / canvasSizePx.height.coerceAtLeast(1)
                                    scene = scene.copy(
                                        images = scene.images.map {
                                            if (it.id == img.id) it.copy(
                                                normX = (it.normX + dx).coerceIn(0f, 0.8f),
                                                normY = (it.normY + dy).coerceIn(0f, 0.85f)
                                            ) else it
                                        }
                                    )
                                }
                            }
                    ) {
                        AsyncImage(
                            model = img.uri,
                            contentDescription = "Çizim Resmi",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(8.dp))
                                .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(8.dp))
                        )
                    }
                }

                // Ana mürekkep + ince silgi katmanı
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
                        .pointerInput(selectedTool, eraserMode, activeColorHex, canvasSizePx) {
                            detectDragGestures(
                                onDragStart = { startOffset ->
                                    showColorPopup = false
                                    showEraserModePopup = false
                                    selectedTextBoxId = null
                                    val w = canvasSizePx.width.coerceAtLeast(1).toFloat()
                                    val h = canvasSizePx.height.coerceAtLeast(1).toFloat()
                                    if (selectedTool == DrawingPenTool.ERASER && eraserMode == EraserMode.MAGNETIC_OBJECT) {
                                        magnetPointer = startOffset
                                        magnetAbsorbingIds = findStrokesNearPoint(scene.strokes, startOffset, Size(w, h), 34.dp.toPx())
                                    } else {
                                        activePoints = listOf(DrawingPointData(startOffset.x / w, startOffset.y / h))
                                    }
                                },
                                onDrag = { change, _ ->
                                    change.consume()
                                    val pos = change.position
                                    val w = canvasSizePx.width.coerceAtLeast(1).toFloat()
                                    val h = canvasSizePx.height.coerceAtLeast(1).toFloat()
                                    if (selectedTool == DrawingPenTool.ERASER && eraserMode == EraserMode.MAGNETIC_OBJECT) {
                                        magnetPointer = pos
                                        val hitStrokeIds = findStrokesNearPoint(scene.strokes, pos, Size(w, h), 34.dp.toPx())
                                        val hitTextIds = scene.textBoxes.filter { box ->
                                            val bx = box.normX * w + 48f
                                            val by = box.normY * h + 20f
                                            hypot(bx - pos.x, by - pos.y) <= 44.dp.toPx()
                                        }.map { it.id }.toSet()
                                        val hitImgIds = scene.images.filter { img ->
                                            val ix = img.normX * w + (w * img.widthRatio * 0.5f)
                                            val iy = img.normY * h + (w * img.widthRatio * 0.5f)
                                            hypot(ix - pos.x, iy - pos.y) <= 52.dp.toPx()
                                        }.map { it.id }.toSet()

                                        if (hitStrokeIds.isNotEmpty() || hitTextIds.isNotEmpty() || hitImgIds.isNotEmpty()) {
                                            pushUndoSnapshot(scene)
                                            scene = scene.copy(
                                                strokes = scene.strokes.filterNot { it.id in hitStrokeIds },
                                                textBoxes = scene.textBoxes.filterNot { it.id in hitTextIds },
                                                images = scene.images.filterNot { it.id in hitImgIds }
                                            )
                                            magnetAbsorbingIds = emptySet()
                                        }
                                    } else {
                                        activePoints = activePoints + DrawingPointData(pos.x / w, pos.y / h)
                                    }
                                },
                                onDragEnd = {
                                    magnetPointer = null
                                    magnetAbsorbingIds = emptySet()
                                    if (activePoints.isNotEmpty()) {
                                        val isFineEraser = (selectedTool == DrawingPenTool.ERASER && eraserMode == EraserMode.FINE_PIXEL)
                                        val stroke = buildStrokeFromTool(
                                            tool = selectedTool,
                                            colorHex = activeColorHex,
                                            points = activePoints,
                                            isFineEraser = isFineEraser
                                        )
                                        pushUndoSnapshot(scene)
                                        scene = scene.copy(strokes = scene.strokes + stroke)
                                        activePoints = emptyList()
                                    }
                                },
                                onDragCancel = {
                                    magnetPointer = null
                                    magnetAbsorbingIds = emptySet()
                                    activePoints = emptyList()
                                }
                            )
                        }
                ) {
                    drawStrokesScene(scene.strokes, size, magnetAbsorbingIds, magnetPointer)
                    if (activePoints.isNotEmpty()) {
                        val isFineEraser = (selectedTool == DrawingPenTool.ERASER && eraserMode == EraserMode.FINE_PIXEL)
                        val preview = buildStrokeFromTool(selectedTool, activeColorHex, activePoints, isFineEraser)
                        drawSingleStroke(preview, size, magnetPullTo = null)
                    }
                    // Mıknatıs silgi imleç halkası
                    val mag = magnetPointer
                    if (mag != null && selectedTool == DrawingPenTool.ERASER && eraserMode == EraserMode.MAGNETIC_OBJECT) {
                        val r = 24.dp.toPx()
                        drawCircle(
                            color = themeColor.copy(alpha = 0.12f),
                            radius = r,
                            center = mag
                        )
                        drawCircle(
                            color = themeColor.copy(alpha = 0.65f),
                            radius = r,
                            center = mag,
                            style = Stroke(width = 1.6.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f)))
                        )
                    }
                }

                // Metin Kutuları (Xiaomi kesik çizgili çerçeve + köşe X düğmesi)
                scene.textBoxes.forEach { box ->
                    val isSelected = selectedTextBoxId == box.id
                    Box(
                        modifier = Modifier
                            .offset {
                                IntOffset(
                                    (box.normX * canvasSizePx.width).roundToInt(),
                                    (box.normY * canvasSizePx.height).roundToInt()
                                )
                            }
                            .pointerInput(box.id) {
                                detectDragGestures { change, dragAmount ->
                                    change.consume()
                                    val dx = dragAmount.x / canvasSizePx.width.coerceAtLeast(1)
                                    val dy = dragAmount.y / canvasSizePx.height.coerceAtLeast(1)
                                    scene = scene.copy(
                                        textBoxes = scene.textBoxes.map {
                                            if (it.id == box.id) it.copy(
                                                normX = (it.normX + dx).coerceIn(0f, 0.85f),
                                                normY = (it.normY + dy).coerceIn(0f, 0.9f)
                                            ) else it
                                        }
                                    )
                                }
                            }
                            .clickable {
                                if (isSelected) {
                                    editingTextBoxId = box.id
                                    editingTextDraft = box.text
                                } else {
                                    selectedTextBoxId = box.id
                                }
                            }
                            .then(
                                if (isSelected) {
                                    Modifier
                                        .border(
                                            width = 1.dp,
                                            color = Color(0xFF94A3B8),
                                            shape = RoundedCornerShape(4.dp)
                                        )
                                        .padding(horizontal = 10.dp, vertical = 6.dp)
                                } else {
                                    Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                }
                            )
                    ) {
                        Text(
                            text = box.text.ifBlank { "Metin girmek için dokunun" },
                            style = TextStyle(
                                fontFamily = LocalTurkishFontFamily.current,
                                fontSize = box.fontSizeSp.sp,
                                color = if (box.text.isBlank()) Color(0xFFCBD5E1) else parseHexColorOrDefault(box.colorHex, Color(0xFF1E293B)),
                                fontWeight = FontWeight.Medium
                            )
                        )
                        if (isSelected) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .offset(x = 14.dp, y = (-14).dp)
                                    .size(22.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFFCBD5E1))
                                    .clickable {
                                        pushUndoSnapshot(scene)
                                        scene = scene.copy(textBoxes = scene.textBoxes.filterNot { it.id == box.id })
                                        selectedTextBoxId = null
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Metin Kutusunu Sil",
                                    tint = Color.White,
                                    modifier = Modifier.size(13.dp)
                                )
                            }
                        }
                    }
                }

                // Renk Seçici ve Ton Açılır Penceresi (Tuvalin alt kısmının hemen üstünde)
                androidx.compose.animation.AnimatedVisibility(
                    visible = showColorPopup,
                    enter = fadeIn(),
                    exit = fadeOut(),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Üstte 7 tonlu koyudan açığa palet
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = Color.White,
                            shadowElevation = 6.dp,
                            border = BorderStroke(0.5.dp, Color(0xFFE2E8F0))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                XiaomiColorFamilies[selectedFamilyIdx].forEachIndexed { sIdx, hex ->
                                    val c = parseHexColorOrDefault(hex, Color.Black)
                                    val isChosen = selectedShadeIdx == sIdx
                                    Box(
                                        modifier = Modifier
                                            .size(28.dp)
                                            .clip(CircleShape)
                                            .background(c)
                                            .then(
                                                if (isChosen) Modifier.border(2.5.dp, Color.White, CircleShape)
                                                    .border(1.dp, Color(0xFF94A3B8), CircleShape)
                                                else Modifier.border(0.5.dp, Color(0xFFE2E8F0), CircleShape)
                                            )
                                            .clickable {
                                                selectedShadeIdx = sIdx
                                                if (selectedTool == DrawingPenTool.ERASER) {
                                                    selectedTool = DrawingPenTool.PENCIL
                                                }
                                                showColorPopup = false
                                            }
                                    )
                                }
                            }
                        }

                        // Altta 12 ana renk şeridi
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color.White,
                            shadowElevation = 6.dp,
                            border = BorderStroke(0.5.dp, Color(0xFFE2E8F0))
                        ) {
                            Row(
                                modifier = Modifier
                                    .horizontalScroll(rememberScrollState())
                                    .padding(horizontal = 8.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                XiaomiColorFamilies.forEachIndexed { famIdx, shades ->
                                    val mainColor = parseHexColorOrDefault(shades[3], Color.Black)
                                    val activeFam = selectedFamilyIdx == famIdx
                                    Box(
                                        modifier = Modifier
                                            .size(width = 24.dp, height = 26.dp)
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(mainColor)
                                            .then(
                                                if (activeFam) Modifier.border(2.dp, Color.White, RoundedCornerShape(4.dp))
                                                else Modifier
                                            )
                                            .clickable {
                                                selectedFamilyIdx = famIdx
                                                selectedShadeIdx = if (famIdx == 11) 0 else 3
                                                if (selectedTool == DrawingPenTool.ERASER) {
                                                    selectedTool = DrawingPenTool.PENCIL
                                                }
                                            }
                                    )
                                }
                            }
                        }
                    }
                }

                // Çift Modlu Silgi Açılır Seçicisi (İnce Silgi vs Hızlı Mıknatıs Silgi)
                androidx.compose.animation.AnimatedVisibility(
                    visible = showEraserModePopup,
                    enter = fadeIn(),
                    exit = fadeOut(),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 12.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color.White,
                        shadowElevation = 8.dp,
                        border = BorderStroke(0.5.dp, Color(0xFFE2E8F0)),
                        modifier = Modifier.testTag("drawing_eraser_mode_popup")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            EraserModeOptionChip(
                                label = "İnce Silgi",
                                isMagnetic = false,
                                isSelected = eraserMode == EraserMode.FINE_PIXEL,
                                themeColor = themeColor,
                                onClick = {
                                    eraserMode = EraserMode.FINE_PIXEL
                                    selectedTool = DrawingPenTool.ERASER
                                    showEraserModePopup = false
                                }
                            )
                            EraserModeOptionChip(
                                label = "Hızlı Mıknatıs",
                                isMagnetic = true,
                                isSelected = eraserMode == EraserMode.MAGNETIC_OBJECT,
                                themeColor = themeColor,
                                onClick = {
                                    eraserMode = EraserMode.MAGNETIC_OBJECT
                                    selectedTool = DrawingPenTool.ERASER
                                    showEraserModePopup = false
                                }
                            )
                        }
                    }
                }
            }

            // ALT KALEM ÇUBUĞU
            Surface(
                color = Color.White,
                shadowElevation = 8.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(66.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Seçili Renk Dairesi
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(CircleShape)
                            .clickable {
                                showEraserModePopup = false
                                showColorPopup = !showColorPopup
                            }
                            .testTag("drawing_color_picker_btn"),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(parseHexColorOrDefault(activeColorHex, Color.Black))
                                .border(2.dp, Color(0xFFE2E8F0), CircleShape)
                        )
                    }

                    // 4 Kalem + Silgi
                    listOf(
                        DrawingPenTool.PENCIL,
                        DrawingPenTool.BRUSH,
                        DrawingPenTool.HIGHLIGHTER,
                        DrawingPenTool.FOUNTAIN,
                        DrawingPenTool.ERASER
                    ).forEach { tool ->
                        val isSelected = selectedTool == tool
                        PenToolItemButton(
                            tool = tool,
                            isSelected = isSelected,
                            activeColor = parseHexColorOrDefault(activeColorHex, Color.Black),
                            isMagneticEraser = eraserMode == EraserMode.MAGNETIC_OBJECT,
                            onClick = {
                                showColorPopup = false
                                if (tool == DrawingPenTool.ERASER && selectedTool == DrawingPenTool.ERASER) {
                                    showEraserModePopup = !showEraserModePopup
                                } else {
                                    showEraserModePopup = false
                                    selectedTool = tool
                                }
                            }
                        )
                    }

                    Spacer(modifier = Modifier.width(4.dp))

                    // Sağ Kaydırılabilir Kartlar: Görsel, Metin T, Noktalı Zemin
                    DrawingAccessoryCard(
                        label = "Görsel",
                        icon = {
                            Icon(
                                imageVector = Icons.Default.Image,
                                contentDescription = "Çizime Görsel Ekle",
                                tint = Color(0xFF334155),
                                modifier = Modifier.size(20.dp)
                            )
                        },
                        onClick = {
                            imagePicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        }
                    )

                    DrawingAccessoryCard(
                        label = "Metin",
                        icon = {
                            Text(
                                text = "T",
                                style = TextStyle(fontSize = 18.sp, fontWeight = FontWeight.Medium, color = Color(0xFF334155))
                            )
                        },
                        onClick = {
                            val newBox = DrawingTextBoxData(
                                text = "",
                                normX = 0.20f,
                                normY = 0.22f,
                                colorHex = activeColorHex
                            )
                            pushUndoSnapshot(scene)
                            scene = scene.copy(textBoxes = scene.textBoxes + newBox)
                            selectedTextBoxId = newBox.id
                            editingTextBoxId = newBox.id
                            editingTextDraft = ""
                        }
                    )

                    DrawingAccessoryCard(
                        label = "Nokta",
                        isActive = scene.showDotGrid,
                        activeTint = themeColor,
                        icon = {
                            Icon(
                                imageVector = Icons.Default.GridOn,
                                contentDescription = "Noktalı Zemin",
                                tint = if (scene.showDotGrid) themeColor else Color(0xFF334155),
                                modifier = Modifier.size(19.dp)
                            )
                        },
                        onClick = {
                            scene = scene.copy(showDotGrid = !scene.showDotGrid)
                        }
                    )
                }
            }
        }
    }

    if (editingTextBoxId != null) {
        AlertDialog(
            onDismissRequest = { editingTextBoxId = null },
            title = { Text("Metin Kutusu", fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(
                    value = editingTextDraft,
                    onValueChange = { editingTextDraft = it },
                    placeholder = { Text("Metin girin...") },
                    singleLine = false,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    val id = editingTextBoxId
                    editingTextBoxId = null
                    if (id != null) {
                        pushUndoSnapshot(scene)
                        scene = scene.copy(
                            textBoxes = scene.textBoxes.map {
                                if (it.id == id) it.copy(text = editingTextDraft) else it
                            }
                        )
                    }
                }) {
                    Text("Tamam")
                }
            },
            dismissButton = {
                TextButton(onClick = { editingTextBoxId = null }) {
                    Text("İptal")
                }
            }
        )
    }
}

@Composable
private fun DrawingDotGridCanvas(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val spacing = 22.dp.toPx()
        val radius = 0.72.dp.toPx()
        val dotColor = Color(0xFFE2E2E2)
        var y = spacing * 0.6f
        while (y < size.height) {
            var x = spacing * 0.5f
            while (x < size.width) {
                drawCircle(color = dotColor, radius = radius, center = Offset(x, y))
                x += spacing
            }
            y += spacing
        }
    }
}

@Composable
private fun EraserModeOptionChip(
    label: String,
    isMagnetic: Boolean,
    isSelected: Boolean,
    themeColor: Color,
    onClick: () -> Unit
) {
    val bg = if (isSelected) themeColor.copy(alpha = 0.14f) else Color(0xFFF8FAFC)
    val border = if (isSelected) themeColor else Color(0xFFE2E8F0)
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(bg)
            .border(1.dp, border, RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp)
            .testTag(if (isMagnetic) "eraser_mode_magnetic" else "eraser_mode_fine"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(16.dp)
                .clip(CircleShape)
                .background(if (isMagnetic) themeColor.copy(alpha = 0.25f) else Color(0xFF94A3B8).copy(alpha = 0.25f)),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(if (isMagnetic) 9.dp else 5.dp)
                    .clip(CircleShape)
                    .background(if (isMagnetic) themeColor else Color(0xFF334155))
            )
        }
        Text(
            text = label,
            style = TextStyle(
                fontSize = 12.5.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                color = if (isSelected) themeColor else Color(0xFF334155)
            )
        )
    }
}

@Composable
private fun PenToolItemButton(
    tool: DrawingPenTool,
    isSelected: Boolean,
    activeColor: Color,
    isMagneticEraser: Boolean,
    onClick: () -> Unit
) {
    val yShift = if (isSelected) (-6).dp else 2.dp
    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .width(38.dp)
            .height(52.dp)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            )
            .testTag("drawing_tool_${tool.key}"),
        contentAlignment = Alignment.BottomCenter
    ) {
        Canvas(
            modifier = Modifier
                .offset(y = yShift)
                .width(24.dp)
                .height(42.dp)
        ) {
            val w = size.width
            val h = size.height
            when (tool) {
                DrawingPenTool.PENCIL -> {
                    // Sivri kurşun kalem
                    drawPath(
                        path = Path().apply {
                            moveTo(w * 0.5f, h * 0.08f)
                            lineTo(w * 0.78f, h * 0.34f)
                            lineTo(w * 0.78f, h * 0.96f)
                            lineTo(w * 0.22f, h * 0.96f)
                            lineTo(w * 0.22f, h * 0.34f)
                            close()
                        },
                        color = if (isSelected) activeColor else Color(0xFF475569),
                        style = Stroke(width = 1.8.dp.toPx(), join = StrokeJoin.Round)
                    )
                    drawLine(
                        color = if (isSelected) activeColor else Color(0xFF475569),
                        start = Offset(w * 0.22f, h * 0.34f),
                        end = Offset(w * 0.78f, h * 0.34f),
                        strokeWidth = 1.6.dp.toPx()
                    )
                }
                DrawingPenTool.BRUSH -> {
                    // Yuvarlak fırça ucu
                    drawPath(
                        path = Path().apply {
                            moveTo(w * 0.5f, h * 0.06f)
                            quadraticTo(w * 0.75f, h * 0.26f, w * 0.70f, h * 0.44f)
                            lineTo(w * 0.78f, h * 0.96f)
                            lineTo(w * 0.22f, h * 0.96f)
                            lineTo(w * 0.30f, h * 0.44f)
                            quadraticTo(w * 0.25f, h * 0.26f, w * 0.5f, h * 0.06f)
                            close()
                        },
                        color = activeColor.copy(alpha = if (isSelected) 0.92f else 0.45f)
                    )
                }
                DrawingPenTool.HIGHLIGHTER -> {
                    // Eğik fosforlu kalem
                    drawPath(
                        path = Path().apply {
                            moveTo(w * 0.30f, h * 0.14f)
                            lineTo(w * 0.76f, h * 0.06f)
                            lineTo(w * 0.78f, h * 0.96f)
                            lineTo(w * 0.22f, h * 0.96f)
                            close()
                        },
                        color = Color(0xFFFACC15).copy(alpha = if (isSelected) 0.85f else 0.55f)
                    )
                    drawRect(
                        color = Color(0xFF475569),
                        topLeft = Offset(w * 0.22f, h * 0.38f),
                        size = Size(w * 0.56f, h * 0.58f),
                        style = Stroke(width = 1.6.dp.toPx())
                    )
                }
                DrawingPenTool.FOUNTAIN -> {
                    // Dolma kalem ucu
                    drawPath(
                        path = Path().apply {
                            moveTo(w * 0.5f, h * 0.06f)
                            lineTo(w * 0.82f, h * 0.42f)
                            lineTo(w * 0.72f, h * 0.96f)
                            lineTo(w * 0.28f, h * 0.96f)
                            lineTo(w * 0.18f, h * 0.42f)
                            close()
                        },
                        color = if (isSelected) activeColor else Color(0xFF334155),
                        style = Stroke(width = 1.8.dp.toPx(), join = StrokeJoin.Round)
                    )
                    drawLine(
                        color = if (isSelected) activeColor else Color(0xFF334155),
                        start = Offset(w * 0.5f, h * 0.08f),
                        end = Offset(w * 0.5f, h * 0.32f),
                        strokeWidth = 1.5.dp.toPx()
                    )
                }
                DrawingPenTool.ERASER -> {
                    // Eğimli beyaz/gri Xiaomi silgi gövdesi + mod göstergesi
                    drawRoundRect(
                        color = if (isSelected) Color(0xFFE2E8F0) else Color(0xFFF1F5F9),
                        topLeft = Offset(w * 0.18f, h * 0.18f),
                        size = Size(w * 0.64f, h * 0.76f),
                        style = Stroke(width = 1.8.dp.toPx())
                    )
                    drawLine(
                        color = if (isSelected && isMagneticEraser) Color(0xFFF59E0B) else Color(0xFF64748B),
                        start = Offset(w * 0.18f, h * 0.48f),
                        end = Offset(w * 0.82f, h * 0.48f),
                        strokeWidth = 2.dp.toPx()
                    )
                }
            }
        }
    }
}

@Composable
private fun DrawingAccessoryCard(
    label: String,
    isActive: Boolean = false,
    activeTint: Color = Color(0xFF334155),
    icon: @Composable () -> Unit,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = if (isActive) activeTint.copy(alpha = 0.10f) else Color(0xFFF8FAFC),
        border = BorderStroke(1.dp, if (isActive) activeTint else Color(0xFFE2E8F0)),
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            icon()
            Text(
                text = label,
                style = TextStyle(
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = if (isActive) activeTint else Color(0xFF334155)
                )
            )
        }
    }
}

private fun buildStrokeFromTool(
    tool: DrawingPenTool,
    colorHex: String,
    points: List<DrawingPointData>,
    isFineEraser: Boolean
): DrawingStrokeData = when {
    isFineEraser -> DrawingStrokeData(
        tool = DrawingPenTool.ERASER,
        colorHex = "#000000",
        strokeWidthDp = 18f,
        alpha = 1f,
        points = points,
        isEraserStroke = true
    )
    tool == DrawingPenTool.BRUSH -> DrawingStrokeData(
        tool = tool,
        colorHex = colorHex,
        strokeWidthDp = 7.5f,
        alpha = 0.92f,
        points = points
    )
    tool == DrawingPenTool.HIGHLIGHTER -> DrawingStrokeData(
        tool = tool,
        colorHex = colorHex,
        strokeWidthDp = 18f,
        alpha = 0.34f,
        points = points
    )
    tool == DrawingPenTool.FOUNTAIN -> DrawingStrokeData(
        tool = tool,
        colorHex = colorHex,
        strokeWidthDp = 4.2f,
        alpha = 1f,
        points = points
    )
    else -> DrawingStrokeData(
        tool = DrawingPenTool.PENCIL,
        colorHex = colorHex,
        strokeWidthDp = 2.6f,
        alpha = 0.96f,
        points = points
    )
}

private fun DrawScope.drawStrokesScene(
    strokes: List<DrawingStrokeData>,
    canvasSize: Size,
    magnetPullIds: Set<String> = emptySet(),
    magnetPoint: Offset? = null
) {
    strokes.forEach { stroke ->
        val pullTarget = if (stroke.id in magnetPullIds) magnetPoint else null
        drawSingleStroke(stroke, canvasSize, pullTarget)
    }
}

private fun DrawScope.drawSingleStroke(
    stroke: DrawingStrokeData,
    canvasSize: Size,
    magnetPullTo: Offset?
) {
    if (stroke.points.isEmpty()) return
    val path = Path()
    stroke.points.forEachIndexed { idx, pt ->
        val px = pt.x * canvasSize.width
        val py = pt.y * canvasSize.height
        val finalPt = if (magnetPullTo != null) {
            Offset(px + (magnetPullTo.x - px) * 0.35f, py + (magnetPullTo.y - py) * 0.35f)
        } else {
            Offset(px, py)
        }
        if (idx == 0) path.moveTo(finalPt.x, finalPt.y) else path.lineTo(finalPt.x, finalPt.y)
    }
    val widthPx = stroke.strokeWidthDp.dp.toPx()
    if (stroke.isEraserStroke) {
        drawPath(
            path = path,
            color = Color.Transparent,
            style = Stroke(width = widthPx, cap = StrokeCap.Round, join = StrokeJoin.Round),
            blendMode = BlendMode.Clear
        )
    } else {
        val strokeColor = parseHexColorOrDefault(stroke.colorHex, Color(0xFF1E293B))
            .copy(alpha = if (magnetPullTo != null) stroke.alpha * 0.45f else stroke.alpha)
        drawPath(
            path = path,
            color = strokeColor,
            style = Stroke(
                width = widthPx,
                cap = if (stroke.tool == DrawingPenTool.HIGHLIGHTER) StrokeCap.Square else StrokeCap.Round,
                join = StrokeJoin.Round
            )
        )
    }
}

private fun findStrokesNearPoint(
    strokes: List<DrawingStrokeData>,
    target: Offset,
    canvasSize: Size,
    radiusPx: Float
): Set<String> {
    val result = mutableSetOf<String>()
    strokes.forEach { stroke ->
        if (stroke.isEraserStroke) return@forEach
        val hit = stroke.points.any { pt ->
            val dx = pt.x * canvasSize.width - target.x
            val dy = pt.y * canvasSize.height - target.y
            hypot(dx, dy) <= radiusPx + stroke.strokeWidthDp
        }
        if (hit) result.add(stroke.id)
    }
    return result
}
