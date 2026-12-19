@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
package com.example.ui.notes

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Redo
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CropFree
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.ImageShader
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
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
import com.example.ui.screens.ElementVisibilityManager
import com.example.ui.screens.ImageStorageHelper
import com.example.ui.theme.LocalTurkishFontFamily
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * MIUI Notlar'daki 13 renk ailesi (Ant Design 10-9-7-5-3-2-1 koyuluk/açıklık ton dizisi) + 7 Nötr (Siyah-Beyaz):
 * Kırmızı, Turuncu-Mercan, Gün Batımı Turuncu, Altın Sarısı, Güneş Sarısı, Lime, Yeşil,
 * Turkuaz, Gök Mavi, Safir Mavi, Mor, Pembe-Macenta ve Siyah-Gri-Beyaz.
 */
private val XiaomiColorFamilies: List<List<String>> = listOf(
    listOf("#5C0011", "#820014", "#CF1322", "#FF4C4F", "#FFA39E", "#FFCCC7", "#FFF1F0"), // 0: Kırmızı
    listOf("#610B00", "#871400", "#D4380D", "#FF7A45", "#FFBB96", "#FFD8BF", "#FFF2E8"), // 1: Mercan Turuncu
    listOf("#612500", "#873800", "#D46B08", "#FFA940", "#FFD591", "#FFE7BA", "#FFF7E6"), // 2: Turuncu
    listOf("#613400", "#874D00", "#D48806", "#FFC53D", "#FFE58F", "#FFF1B8", "#FFFBE6"), // 3: Altın Sarı
    listOf("#614700", "#876800", "#D4B106", "#FFEC3D", "#FFF566", "#FFFB8F", "#FEFFE6"), // 4: Sarı
    listOf("#254000", "#3F6600", "#7CB305", "#BAE637", "#EAFF8F", "#F4FFB8", "#FCFFE6"), // 5: Lime
    listOf("#092B00", "#135200", "#389E0D", "#73D13D", "#B7EB8F", "#D9F7BE", "#F6FFED"), // 6: Yeşil
    listOf("#002329", "#00474F", "#08979C", "#36CFCA", "#87E8DE", "#B5F5EC", "#E6FFFB"), // 7: Turkuaz
    listOf("#002766", "#003A8C", "#096DD9", "#40A8FF", "#91D5FF", "#BAE7FF", "#E6F7FF"), // 8: Mavi
    listOf("#030852", "#061178", "#1D39C4", "#5A7EF8", "#ADC6FF", "#D6E4FF", "#F0F5FF"), // 9: Safir Mavi
    listOf("#120338", "#22075E", "#531DAB", "#9253DF", "#D3ADF7", "#EFDBFF", "#F9F0FF"), // 10: Mor
    listOf("#520339", "#780650", "#C41D7F", "#F75AAB", "#FFADD2", "#FFD6E7", "#FFF0F6"), // 11: Pembe-Macenta
    listOf("#000000", "#333333", "#666666", "#999999", "#CCCCCC", "#E6E6E6", "#FFFFFF")  // 12: Siyah-Gri-Beyaz
)

private data class PenToolConfig(
    val familyIdx: Int,
    val shadeIdx: Int,
    val sizeIdx: Int, // 0 = en kalın (solda), 4 = en ince (sağda)
    val alpha: Float
) {
    val colorHex: String
        get() = XiaomiColorFamilies.getOrElse(familyIdx) { XiaomiColorFamilies.last() }
            .getOrElse(shadeIdx) { "#000000" }
}

private fun defaultPenConfig(tool: DrawingPenTool): PenToolConfig = when (tool) {
    DrawingPenTool.PENCIL -> PenToolConfig(familyIdx = 12, shadeIdx = 0, sizeIdx = 2, alpha = 1f)
    DrawingPenTool.BRUSH -> PenToolConfig(familyIdx = 8, shadeIdx = 3, sizeIdx = 2, alpha = 1f)
    DrawingPenTool.HIGHLIGHTER -> PenToolConfig(familyIdx = 2, shadeIdx = 3, sizeIdx = 1, alpha = 0.78f)
    DrawingPenTool.FOUNTAIN -> PenToolConfig(familyIdx = 6, shadeIdx = 3, sizeIdx = 2, alpha = 1f)
    DrawingPenTool.ERASER -> PenToolConfig(familyIdx = 12, shadeIdx = 0, sizeIdx = 2, alpha = 1f)
}

private fun strokeWidthsForTool(tool: DrawingPenTool): List<Float> = when (tool) {
    DrawingPenTool.PENCIL -> listOf(9.6f, 6.8f, 4.5f, 2.8f, 1.5f)
    DrawingPenTool.BRUSH -> listOf(31.5f, 22.5f, 15.5f, 10.0f, 4.8f)
    DrawingPenTool.HIGHLIGHTER -> listOf(37.0f, 29.0f, 22.0f, 12.5f, 6.5f)
    DrawingPenTool.FOUNTAIN -> listOf(14.5f, 11.0f, 8.0f, 5.4f, 2.9f)
    DrawingPenTool.ERASER -> listOf(26.0f, 20.0f, 16.0f, 12.0f, 8.0f)
}

private data class DrawingSceneViewport(
    val left: Float,
    val top: Float,
    val spanX: Float,
    val spanY: Float,
    val boxAspectRatio: Float
) {
    fun mapX(nx: Float): Float = (nx - left) / spanX
    fun mapY(ny: Float): Float = (ny - top) / spanY

    companion object {
        val FULL = DrawingSceneViewport(0f, 0f, 1f, 1f, 1.0f)

        fun compute(scene: DrawingSceneSnapshot): DrawingSceneViewport {
            val rawAspect = scene.canvasAspectRatio.coerceIn(0.35f, 2.2f)
            var minX = 1f
            var minY = 1f
            var maxX = 0f
            var maxY = 0f
            var hasContent = false

            scene.strokes.forEach { stroke ->
                if (!stroke.isEraserStroke && stroke.points.isNotEmpty()) {
                    hasContent = true
                    stroke.points.forEach { pt ->
                        if (pt.x < minX) minX = pt.x
                        if (pt.x > maxX) maxX = pt.x
                        if (pt.y < minY) minY = pt.y
                        if (pt.y > maxY) maxY = pt.y
                    }
                }
            }
            scene.textBoxes.forEach { box ->
                hasContent = true
                val bx = box.normX.coerceIn(0f, 0.95f)
                val by = box.normY.coerceIn(0f, 0.95f)
                if (bx < minX) minX = bx
                if (bx + 0.25f > maxX) maxX = (bx + 0.25f).coerceAtMost(1f)
                if (by < minY) minY = by
                if (by + 0.07f > maxY) maxY = (by + 0.07f).coerceAtMost(1f)
            }
            scene.images.forEach { img ->
                hasContent = true
                val ix = img.normX.coerceIn(0f, 0.95f)
                val iy = img.normY.coerceIn(0f, 0.95f)
                val iw = img.widthRatio.coerceIn(0.1f, 0.9f)
                val ih = (iw * rawAspect).coerceIn(0.08f, 0.85f)
                if (ix < minX) minX = ix
                if (ix + iw > maxX) maxX = (ix + iw).coerceAtMost(1f)
                if (iy < minY) minY = iy
                if (iy + ih > maxY) maxY = (iy + ih).coerceAtMost(1f)
            }

            if (!hasContent) {
                return DrawingSceneViewport(0f, 0.25f, 1f, 0.5f, (rawAspect / 0.5f).coerceIn(1.1f, 1.8f))
            }

            val padX = 0.055f
            val padY = 0.045f
            var left = (minX - padX).coerceIn(0f, 1f)
            val right = (maxX + padX).coerceIn(0f, 1f)
            var top = (minY - padY).coerceIn(0f, 1f)
            val bottom = (maxY + padY).coerceIn(0f, 1f)

            var spanX = (right - left).coerceAtLeast(0.42f).coerceAtMost(1f)
            var spanY = (bottom - top).coerceAtLeast(0.22f).coerceAtMost(1f)

            val cx = ((left + right) * 0.5f).coerceIn(spanX * 0.5f, 1f - spanX * 0.5f)
            val cy = ((top + bottom) * 0.5f).coerceIn(spanY * 0.5f, 1f - spanY * 0.5f)
            left = cx - spanX * 0.5f
            top = cy - spanY * 0.5f

            val naturalAspect = (spanX * rawAspect) / spanY
            val minTargetAspect = 1.0f
            val maxTargetAspect = 2.35f

            if (naturalAspect < minTargetAspect) {
                val desiredSpanX = (spanY * minTargetAspect) / rawAspect
                if (desiredSpanX <= 1f) {
                    spanX = desiredSpanX
                    left = (cx - spanX * 0.5f).coerceIn(0f, 1f - spanX)
                } else {
                    spanX = desiredSpanX
                    left = 0.5f - spanX * 0.5f
                }
            } else if (naturalAspect > maxTargetAspect) {
                val desiredSpanY = ((spanX * rawAspect) / maxTargetAspect).coerceAtMost(1f)
                spanY = desiredSpanY
                top = (cy - spanY * 0.5f).coerceIn(0f, 1f - spanY)
            }

            val finalAspect = ((spanX * rawAspect) / spanY).coerceIn(0.92f, maxTargetAspect)
            return DrawingSceneViewport(
                left = left,
                top = top,
                spanX = spanX,
                spanY = spanY,
                boxAspectRatio = finalAspect
            )
        }
    }
}

/**
 * Not içine kaydedilmiş çizimi pürüzsüz gösterir. Offscreen layer sayesinde ince silgi darbeleri şeffaf kalır.
 */
@Composable
fun DrawingThumbnailPreview(
    scene: DrawingSceneSnapshot,
    modifier: Modifier = Modifier,
    isSelected: Boolean = false
) {
    val viewport = remember(scene) { DrawingSceneViewport.compute(scene) }
    val borderStroke = if (isSelected) {
        1.6.dp to Color(0xFFF5B800)
    } else {
        0.6.dp to Color(0xFFE2E8F0)
    }
    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(viewport.boxAspectRatio)
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White)
            .border(borderStroke.first, borderStroke.second, RoundedCornerShape(12.dp))
    ) {
        if (scene.showDotGrid) {
            DrawingDotGridCanvas(modifier = Modifier.fillMaxSize())
        }

        val wPx = with(LocalDensity.current) { maxWidth.toPx() }
        val hPx = with(LocalDensity.current) { maxHeight.toPx() }
        val contentScale = (maxWidth.value / (360f * viewport.spanX)).coerceIn(0.38f, 1.20f)

        scene.images.forEach { img ->
            val imgWidthDp = maxWidth * (img.widthRatio / viewport.spanX)
            AsyncImage(
                model = img.uri,
                contentDescription = "Çizim Görseli",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .offset {
                        IntOffset(
                            (viewport.mapX(img.normX) * wPx).roundToInt(),
                            (viewport.mapY(img.normY) * hPx).roundToInt()
                        )
                    }
                    .width(imgWidthDp)
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(6.dp))
            )
        }

        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
        ) {
            drawStrokesScene(
                strokes = scene.strokes,
                canvasSize = size,
                viewport = viewport,
                strokeWidthScale = contentScale
            )
        }

        scene.textBoxes.forEach { box ->
            Text(
                text = box.text,
                style = TextStyle(
                    fontFamily = LocalTurkishFontFamily.current,
                    fontSize = (box.fontSizeSp * contentScale).coerceIn(9f, 40f).sp,
                    color = parseHexColorOrDefault(box.colorHex, Color(0xFF0F172A)),
                    fontWeight = FontWeight.Medium
                ),
                modifier = Modifier
                    .offset {
                        IntOffset(
                            (viewport.mapX(box.normX) * wPx).roundToInt(),
                            (viewport.mapY(box.normY) * hPx).roundToInt()
                        )
                    }
                    .graphicsLayer { rotationZ = box.rotationDeg }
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
    var scene by remember(initialScene) { mutableStateOf(initialScene) }
    val undoStack = remember { mutableStateListOf<DrawingSceneSnapshot>() }
    val redoStack = remember { mutableStateListOf<DrawingSceneSnapshot>() }

    var selectedTool by remember { mutableStateOf(DrawingPenTool.PENCIL) }
    val penConfigs = remember {
        mutableStateMapOf(
            DrawingPenTool.PENCIL to defaultPenConfig(DrawingPenTool.PENCIL),
            DrawingPenTool.BRUSH to defaultPenConfig(DrawingPenTool.BRUSH),
            DrawingPenTool.HIGHLIGHTER to defaultPenConfig(DrawingPenTool.HIGHLIGHTER),
            DrawingPenTool.FOUNTAIN to defaultPenConfig(DrawingPenTool.FOUNTAIN)
        )
    }

    var eraserMode by remember { mutableStateOf(EraserMode.FINE_PIXEL) }
    var showColorPopup by remember { mutableStateOf(false) }
    var showPenSettingsPopup by remember { mutableStateOf(false) }
    var showEraserModePopup by remember { mutableStateOf(false) }
    var showBgModePopup by remember { mutableStateOf(false) }
    var isFullscreenFocus by remember { mutableStateOf(false) }
    var isFullscreenToolbarExpanded by remember { mutableStateOf(false) }
    val isBottomToolbarVisible = !isFullscreenFocus || isFullscreenToolbarExpanded

    val activePenConfig = penConfigs[selectedTool] ?: defaultPenConfig(DrawingPenTool.PENCIL)
    val activeColorHex = activePenConfig.colorHex
    val activeStrokeWidthDp = strokeWidthsForTool(selectedTool)
        .getOrElse(activePenConfig.sizeIdx) { 3.2f }
    val activeAlpha = activePenConfig.alpha

    var activePoints by remember { mutableStateOf<List<DrawingPointData>>(emptyList()) }
    var magnetPointer by remember { mutableStateOf<Offset?>(null) }
    var magnetAbsorbingIds by remember { mutableStateOf<Set<String>>(emptySet()) }
    var canvasSizePx by remember { mutableStateOf(IntSize(1, 1)) }

    var selectedTextBoxId by remember { mutableStateOf<String?>(null) }
    var editingTextBoxId by remember { mutableStateOf<String?>(null) }
    var editingTextDraft by remember { mutableStateOf("") }

    fun dismissPopups() {
        showColorPopup = false
        showPenSettingsPopup = false
        showEraserModePopup = false
        showBgModePopup = false
    }

    BackHandler {
        if (isFullscreenFocus) {
            dismissPopups()
            isFullscreenFocus = false
            isFullscreenToolbarExpanded = false
        } else {
            onCancel()
        }
    }

    fun pushUndoSnapshot(before: DrawingSceneSnapshot) {
        undoStack.add(before)
        if (undoStack.size > 40) undoStack.removeAt(0)
        redoStack.clear()
    }

    fun updateActivePen(transform: (PenToolConfig) -> PenToolConfig) {
        val targetTool = if (selectedTool == DrawingPenTool.ERASER) DrawingPenTool.PENCIL else selectedTool
        val current = penConfigs[targetTool] ?: defaultPenConfig(targetTool)
        penConfigs[targetTool] = transform(current)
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
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.White)
                .imePadding()
        ) {
            // TAM EKRAN KENARSIZ TUVAL ALANI (Durum çubuğunun en üstünden alt takımın arkasına kadar çizilebilir)
            Box(
                modifier = Modifier
                    .fillMaxSize()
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
                        .pointerInput(
                            selectedTool,
                            eraserMode,
                            activeColorHex,
                            activeStrokeWidthDp,
                            activeAlpha,
                            canvasSizePx
                        ) {
                            detectDragGestures(
                                onDragStart = { startOffset ->
                                    dismissPopups()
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
                                            strokeWidthDp = activeStrokeWidthDp,
                                            alpha = activeAlpha,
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
                        val preview = buildStrokeFromTool(
                            tool = selectedTool,
                            colorHex = activeColorHex,
                            strokeWidthDp = activeStrokeWidthDp,
                            alpha = activeAlpha,
                            points = activePoints,
                            isFineEraser = isFineEraser
                        )
                        drawSingleStroke(preview, size, magnetPullTo = null)
                    }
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

                // Metin Kutuları (Xiaomi kesik çizgili çerçeve + sol üst X + sağ alt döndürme/boyut tutamacı)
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
                            .graphicsLayer { rotationZ = box.rotationDeg }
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
                                dismissPopups()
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
                                        .drawBehind {
                                            drawRoundRect(
                                                color = Color(0xFF94A3B8),
                                                style = Stroke(
                                                    width = 1.1.dp.toPx(),
                                                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f))
                                                ),
                                                cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                                            )
                                        }
                                        .padding(horizontal = 12.dp, vertical = 8.dp)
                                } else {
                                    Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                }
                            )
                    ) {
                        Text(
                            text = box.text.ifBlank { "Metin girmek için dokunun" },
                            style = TextStyle(
                                fontFamily = LocalTurkishFontFamily.current,
                                fontSize = box.fontSizeSp.sp,
                                color = if (box.text.isBlank()) Color(0xFF1E293B) else parseHexColorOrDefault(box.colorHex, Color(0xFF0F172A)),
                                fontWeight = FontWeight.Normal
                            )
                        )
                        if (isSelected) {
                            // Sol üst gölgeli beyaz silme düğmesi (×)
                            Surface(
                                shape = CircleShape,
                                color = Color.White,
                                shadowElevation = 4.dp,
                                border = BorderStroke(0.4.dp, Color(0xFFF1F5F9)),
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .offset(x = (-22).dp, y = (-18).dp)
                                    .size(26.dp)
                                    .clickable {
                                        pushUndoSnapshot(scene)
                                        scene = scene.copy(textBoxes = scene.textBoxes.filterNot { it.id == box.id })
                                        selectedTextBoxId = null
                                    }
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Metin Kutusunu Sil",
                                        tint = Color(0xFF1E293B),
                                        modifier = Modifier.size(13.dp)
                                    )
                                }
                            }

                            // Sağ alt gölgeli beyaz döndürme/ölçek tutamacı ([ • ])
                            Surface(
                                shape = CircleShape,
                                color = Color.White,
                                shadowElevation = 4.dp,
                                border = BorderStroke(0.4.dp, Color(0xFFF1F5F9)),
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .offset(x = 22.dp, y = 18.dp)
                                    .size(26.dp)
                                    .pointerInput(box.id) {
                                        detectDragGestures { change, dragAmount ->
                                            change.consume()
                                            val deltaScale = (dragAmount.x + dragAmount.y) * 0.08f
                                            val deltaAngle = (dragAmount.y - dragAmount.x) * 0.45f
                                            scene = scene.copy(
                                                textBoxes = scene.textBoxes.map {
                                                    if (it.id == box.id) {
                                                        it.copy(
                                                            fontSizeSp = (it.fontSizeSp + deltaScale).coerceIn(12f, 44f),
                                                            rotationDeg = (it.rotationDeg + deltaAngle) % 360f
                                                        )
                                                    } else it
                                                }
                                            )
                                        }
                                    }
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Canvas(modifier = Modifier.size(12.dp)) {
                                        val w = size.width
                                        val h = size.height
                                        val st = Stroke(width = 1.4.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                                        val ink = Color(0xFF1E293B)
                                        drawPath(
                                            path = Path().apply {
                                                moveTo(w * 0.14f, h * 0.44f)
                                                lineTo(w * 0.14f, h * 0.14f)
                                                lineTo(w * 0.44f, h * 0.14f)
                                            },
                                            color = ink,
                                            style = st
                                        )
                                        drawPath(
                                            path = Path().apply {
                                                moveTo(w * 0.86f, h * 0.56f)
                                                lineTo(w * 0.86f, h * 0.86f)
                                                lineTo(w * 0.56f, h * 0.86f)
                                            },
                                            color = ink,
                                            style = st
                                        )
                                        drawCircle(color = ink, radius = 1.3.dp.toPx(), center = Offset(w * 0.5f, h * 0.5f))
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // ÜST ŞEFFAF ARAÇ ÇUBUĞU (Sol: Geri Al, Yinele  |  Sağ: Tam Ekran [ • ], Kırmızı Sil, Yeşil Onayla ✓)
            if (!isFullscreenFocus) {
                Row(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .height(54.dp)
                        .padding(horizontal = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(CircleShape)
                                .clickable(enabled = undoStack.isNotEmpty()) {
                                    dismissPopups()
                                    if (undoStack.isNotEmpty()) {
                                        redoStack.add(scene)
                                        scene = undoStack.removeAt(undoStack.lastIndex)
                                    }
                                }
                                .testTag("drawing_undo_btn"),
                            contentAlignment = Alignment.Center
                        ) {
                            val undoColor = if (undoStack.isNotEmpty()) Color(0xFF2C2C2C) else Color(0xFFCBD5E1)
                            Canvas(modifier = Modifier.size(22.dp)) {
                                val w = size.width
                                val h = size.height
                                val st = Stroke(width = 1.9.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                                drawPath(
                                    path = Path().apply {
                                        moveTo(w * 0.72f, h * 0.78f)
                                        lineTo(w * 0.72f, h * 0.48f)
                                        quadraticTo(w * 0.72f, h * 0.30f, w * 0.54f, h * 0.30f)
                                        lineTo(w * 0.24f, h * 0.30f)
                                    },
                                    color = undoColor,
                                    style = st
                                )
                                drawPath(
                                    path = Path().apply {
                                        moveTo(w * 0.40f, h * 0.14f)
                                        lineTo(w * 0.24f, h * 0.30f)
                                        lineTo(w * 0.40f, h * 0.46f)
                                    },
                                    color = undoColor,
                                    style = st
                                )
                            }
                        }
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(CircleShape)
                                .clickable(enabled = redoStack.isNotEmpty()) {
                                    dismissPopups()
                                    if (redoStack.isNotEmpty()) {
                                        undoStack.add(scene)
                                        scene = redoStack.removeAt(redoStack.lastIndex)
                                    }
                                }
                                .testTag("drawing_redo_btn"),
                            contentAlignment = Alignment.Center
                        ) {
                            val redoColor = if (redoStack.isNotEmpty()) Color(0xFF2C2C2C) else Color(0xFFCBD5E1)
                            Canvas(modifier = Modifier.size(22.dp)) {
                                val w = size.width
                                val h = size.height
                                val st = Stroke(width = 1.9.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                                drawPath(
                                    path = Path().apply {
                                        moveTo(w * 0.28f, h * 0.78f)
                                        lineTo(w * 0.28f, h * 0.48f)
                                        quadraticTo(w * 0.28f, h * 0.30f, w * 0.46f, h * 0.30f)
                                        lineTo(w * 0.76f, h * 0.30f)
                                    },
                                    color = redoColor,
                                    style = st
                                )
                                drawPath(
                                    path = Path().apply {
                                        moveTo(w * 0.60f, h * 0.14f)
                                        lineTo(w * 0.76f, h * 0.30f)
                                        lineTo(w * 0.60f, h * 0.46f)
                                    },
                                    color = redoColor,
                                    style = st
                                )
                            }
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(CircleShape)
                                .clickable {
                                    dismissPopups()
                                    isFullscreenFocus = true
                                    isFullscreenToolbarExpanded = false
                                }
                                .testTag("drawing_fullscreen_btn"),
                            contentAlignment = Alignment.Center
                        ) {
                            Canvas(modifier = Modifier.size(21.dp)) {
                                val w = size.width
                                val h = size.height
                                val stroke = Stroke(width = 1.9.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                                val c = Color(0xFF2C2C2C)
                                drawPath(
                                    path = Path().apply {
                                        moveTo(w * 0.14f, h * 0.44f)
                                        lineTo(w * 0.14f, h * 0.14f)
                                        lineTo(w * 0.44f, h * 0.14f)
                                    },
                                    color = c,
                                    style = stroke
                                )
                                drawPath(
                                    path = Path().apply {
                                        moveTo(w * 0.86f, h * 0.56f)
                                        lineTo(w * 0.86f, h * 0.86f)
                                        lineTo(w * 0.56f, h * 0.86f)
                                    },
                                    color = c,
                                    style = stroke
                                )
                                drawCircle(color = c, radius = 2.1.dp.toPx(), center = Offset(w * 0.5f, h * 0.5f))
                            }
                        }

                        // Sağ üstte yan yana: Kırmızı Silme + Yeşil Kaydet Tiki
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(CircleShape)
                                .clickable(enabled = !scene.isEmpty) {
                                    dismissPopups()
                                    pushUndoSnapshot(scene)
                                    scene = scene.copy(strokes = emptyList(), textBoxes = emptyList(), images = emptyList())
                                }
                                .testTag("drawing_clear_btn"),
                            contentAlignment = Alignment.Center
                        ) {
                            val deleteRed = if (!scene.isEmpty) Color(0xFFEF4444) else Color(0xFFEF4444).copy(alpha = 0.40f)
                            Canvas(modifier = Modifier.size(21.dp)) {
                                val w = size.width
                                val h = size.height
                                val st = Stroke(width = 1.85.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                                drawLine(deleteRed, Offset(w * 0.18f, h * 0.28f), Offset(w * 0.82f, h * 0.28f), st.width, StrokeCap.Round)
                                drawLine(deleteRed, Offset(w * 0.37f, h * 0.16f), Offset(w * 0.63f, h * 0.16f), st.width, StrokeCap.Round)
                                drawPath(
                                    path = Path().apply {
                                        moveTo(w * 0.27f, h * 0.28f)
                                        lineTo(w * 0.32f, h * 0.82f)
                                        quadraticTo(w * 0.33f, h * 0.86f, w * 0.38f, h * 0.86f)
                                        lineTo(w * 0.62f, h * 0.86f)
                                        quadraticTo(w * 0.67f, h * 0.86f, w * 0.68f, h * 0.82f)
                                        lineTo(w * 0.73f, h * 0.28f)
                                    },
                                    color = deleteRed,
                                    style = st
                                )
                            }
                        }

                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(CircleShape)
                                .clickable {
                                    dismissPopups()
                                    val aspect = if (canvasSizePx.height > 0) {
                                        (canvasSizePx.width.toFloat() / canvasSizePx.height.toFloat()).coerceIn(0.35f, 2.2f)
                                    } else 1.0f
                                    onConfirm(scene.copy(canvasAspectRatio = aspect))
                                }
                                .testTag("drawing_confirm_btn"),
                            contentAlignment = Alignment.Center
                        ) {
                            val saveGreen = Color(0xFF16A34A)
                            Canvas(modifier = Modifier.size(23.dp)) {
                                val w = size.width
                                val h = size.height
                                val st = Stroke(width = 2.0.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                                drawPath(
                                    path = Path().apply {
                                        moveTo(w * 0.14f, h * 0.54f)
                                        lineTo(w * 0.40f, h * 0.80f)
                                        lineTo(w * 0.86f, h * 0.22f)
                                    },
                                    color = saveGreen,
                                    style = st
                                )
                            }
                        }
                    }
                }
            }

            // Tam ekran modundayken üst sağda içe dönük çıkış simgesi + alt takım kapalıysa sol altta yüzen kalem düğmesi
            if (isFullscreenFocus) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .statusBarsPadding()
                        .padding(top = 6.dp, end = 10.dp)
                        .minimumInteractiveComponentSize()
                        .clip(CircleShape)
                        .clickable {
                            dismissPopups()
                            isFullscreenFocus = false
                            isFullscreenToolbarExpanded = false
                        }
                        .testTag("drawing_fullscreen_exit_btn"),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.size(20.dp)) {
                        val w = size.width
                        val h = size.height
                        val stroke = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                        val c = Color(0xFF1E293B)
                        // Sol üst içe dönük köşe (┘)
                        drawPath(
                            path = Path().apply {
                                moveTo(w * 0.42f, h * 0.14f)
                                lineTo(w * 0.42f, h * 0.42f)
                                lineTo(w * 0.14f, h * 0.42f)
                            },
                            color = c,
                            style = stroke
                        )
                        // Sağ alt içe dönük köşe (┌)
                        drawPath(
                            path = Path().apply {
                                moveTo(w * 0.58f, h * 0.86f)
                                lineTo(w * 0.58f, h * 0.58f)
                                lineTo(w * 0.86f, h * 0.58f)
                            },
                            color = c,
                            style = stroke
                        )
                    }
                }

                if (!isFullscreenToolbarExpanded) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .navigationBarsPadding()
                            .padding(start = 14.dp, bottom = 30.dp)
                            .minimumInteractiveComponentSize()
                            .clip(CircleShape)
                            .clickable {
                                dismissPopups()
                                isFullscreenToolbarExpanded = true
                            }
                            .testTag("drawing_fullscreen_pencil_btn"),
                        contentAlignment = Alignment.Center
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = Color.White,
                            shadowElevation = 5.dp,
                            border = BorderStroke(0.5.dp, Color(0xFFF1F5F9)),
                            modifier = Modifier.size(40.dp)
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize().padding(10.dp)) {
                                val w = size.width
                                val h = size.height
                                val ink = Color(0xFF1E293B)
                                val st = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                                // Dikey çizgili MIUI kalem ucu simgesi
                                drawPath(
                                    path = Path().apply {
                                        moveTo(w * 0.24f, h * 0.90f)
                                        lineTo(w * 0.24f, h * 0.48f)
                                        lineTo(w * 0.50f, h * 0.10f)
                                        lineTo(w * 0.76f, h * 0.48f)
                                        lineTo(w * 0.76f, h * 0.90f)
                                    },
                                    color = ink,
                                    style = st
                                )
                                drawLine(
                                    color = ink,
                                    start = Offset(w * 0.37f, h * 0.33f),
                                    end = Offset(w * 0.63f, h * 0.33f),
                                    strokeWidth = 1.4.dp.toPx(),
                                    cap = StrokeCap.Round
                                )
                                drawLine(
                                    color = ink,
                                    start = Offset(w * 0.24f, h * 0.50f),
                                    end = Offset(w * 0.76f, h * 0.50f),
                                    strokeWidth = 1.2.dp.toPx(),
                                    cap = StrokeCap.Round
                                )
                            }
                        }
                    }
                }
            }

            // ALT KATMAN: Yüzen açılır pencereler + Şeffaf zeminli sabit palet düğmeli alt takım
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .navigationBarsPadding()
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    // 1) AÇILIR XIAOMI RENK PALETİ
                    androidx.compose.animation.AnimatedVisibility(
                        visible = showColorPopup && isBottomToolbarVisible,
                        enter = fadeIn(),
                        exit = fadeOut(),
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(horizontal = 11.dp, vertical = 10.dp)
                    ) {
                        XiaomiColorPalettePopup(
                            selectedFamilyIdx = activePenConfig.familyIdx,
                            selectedShadeIdx = activePenConfig.shadeIdx,
                            onSelectShade = { sIdx ->
                                if (selectedTool == DrawingPenTool.ERASER) {
                                    selectedTool = DrawingPenTool.PENCIL
                                }
                                updateActivePen { it.copy(shadeIdx = sIdx) }
                            },
                            onSelectFamily = { famIdx ->
                                if (selectedTool == DrawingPenTool.ERASER) {
                                    selectedTool = DrawingPenTool.PENCIL
                                }
                                val defaultShade = if (famIdx == XiaomiColorFamilies.lastIndex) 0 else 3
                                updateActivePen { it.copy(familyIdx = famIdx, shadeIdx = defaultShade) }
                            }
                        )
                    }

                    // 2) KALEM AYARLARI (Şeffaflık + 5 Boyut Noktası)
                    androidx.compose.animation.AnimatedVisibility(
                        visible = showPenSettingsPopup && selectedTool != DrawingPenTool.ERASER && isBottomToolbarVisible,
                        enter = fadeIn(),
                        exit = fadeOut(),
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(horizontal = 11.dp, vertical = 10.dp)
                    ) {
                        XiaomiPenAdjustmentRow(
                            activeColor = parseHexColorOrDefault(activeColorHex, Color.Black),
                            alpha = activePenConfig.alpha,
                            sizeIdx = activePenConfig.sizeIdx,
                            onAlphaChange = { newAlpha ->
                                updateActivePen { it.copy(alpha = newAlpha.coerceIn(0.10f, 1.0f)) }
                            },
                            onSelectSize = { idx ->
                                updateActivePen { it.copy(sizeIdx = idx) }
                            }
                        )
                    }

                    // 3) SİLGİ MODU ÇİFT DAİRESEL YÜZEN DÜĞMELER (Sol palet dairesinin hemen üstünde)
                    androidx.compose.animation.AnimatedVisibility(
                        visible = showEraserModePopup && isBottomToolbarVisible,
                        enter = fadeIn(),
                        exit = fadeOut(),
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(start = 12.dp, bottom = 14.dp)
                    ) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.testTag("drawing_eraser_mode_popup")
                        ) {
                            EraserCircleModeButton(
                                isMagnetic = true,
                                isSelected = eraserMode == EraserMode.MAGNETIC_OBJECT,
                                themeColor = themeColor,
                                onClick = {
                                    eraserMode = EraserMode.MAGNETIC_OBJECT
                                    selectedTool = DrawingPenTool.ERASER
                                    showEraserModePopup = false
                                },
                                tag = "eraser_mode_magnetic"
                            )
                            EraserCircleModeButton(
                                isMagnetic = false,
                                isSelected = eraserMode == EraserMode.FINE_PIXEL,
                                themeColor = themeColor,
                                onClick = {
                                    eraserMode = EraserMode.FINE_PIXEL
                                    selectedTool = DrawingPenTool.ERASER
                                    showEraserModePopup = false
                                },
                                tag = "eraser_mode_fine"
                            )
                        }
                    }

                    // 4) ZEMİN SEÇİCİ AÇILIR KARTI (Noktalı vs Beyaz mini sayfa önizlemeleri)
                    androidx.compose.animation.AnimatedVisibility(
                        visible = showBgModePopup && isBottomToolbarVisible,
                        enter = fadeIn(),
                        exit = fadeOut(),
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(end = 14.dp, bottom = 12.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = Color.White,
                            shadowElevation = 10.dp,
                            border = BorderStroke(0.5.dp, Color(0xFFF1F5F9)),
                            modifier = Modifier.testTag("drawing_bg_mode_popup")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp),
                                horizontalArrangement = Arrangement.spacedBy(18.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                BackgroundPreviewOptionCard(
                                    label = "Noktalı",
                                    isDotGrid = true,
                                    isSelected = scene.showDotGrid,
                                    onClick = {
                                        scene = scene.copy(showDotGrid = true)
                                        showBgModePopup = false
                                    }
                                )
                                BackgroundPreviewOptionCard(
                                    label = "Beyaz",
                                    isDotGrid = false,
                                    isSelected = !scene.showDotGrid,
                                    onClick = {
                                        scene = scene.copy(showDotGrid = false)
                                        showBgModePopup = false
                                    }
                                )
                            }
                        }
                    }
                }

                // ALT XIAOMI ARAÇ ÇUBUĞU: Solda sabit palet dairesi (tam ekranda üstünde × kapatma), sağında kaydırılabilir 4 kalem + silgi + 3 kağıt kartı
                if (isBottomToolbarVisible) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(102.dp)
                            .clipToBounds()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(start = 6.dp),
                            verticalAlignment = Alignment.Bottom
                        ) {
                            // Sol sütun: Tam ekrandayken üstte × gizleme düğmesi, altta sabit beyaz halkalı MIUI palet düğmesi
                            Box(
                                modifier = Modifier
                                    .width(50.dp)
                                    .fillMaxHeight()
                            ) {
                                if (isFullscreenFocus) {
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.TopCenter)
                                            .minimumInteractiveComponentSize()
                                            .clip(CircleShape)
                                            .clickable {
                                                dismissPopups()
                                                isFullscreenToolbarExpanded = false
                                            }
                                            .testTag("drawing_fullscreen_toolbar_close_btn"),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Close,
                                            contentDescription = "Alt Takımı Gizle",
                                            tint = Color(0xFF0F172A),
                                            modifier = Modifier.size(19.dp)
                                        )
                                    }
                                }

                                Box(
                                    modifier = Modifier
                                        .align(Alignment.BottomCenter)
                                        .padding(bottom = 18.dp)
                                        .minimumInteractiveComponentSize()
                                        .clip(CircleShape)
                                        .clickable {
                                            val next = !showColorPopup
                                            dismissPopups()
                                            showColorPopup = next
                                        }
                                        .testTag("drawing_color_picker_btn"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    val dotColor = parseHexColorOrDefault(activeColorHex, Color.Black)
                                    Surface(
                                        shape = CircleShape,
                                        color = Color.White,
                                        shadowElevation = 4.dp,
                                        border = BorderStroke(0.5.dp, Color(0xFFF1F5F9)),
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .padding(2.5.dp)
                                                .clip(CircleShape)
                                                .background(dotColor)
                                                .then(
                                                    if (dotColor == Color.White || (dotColor.red > 0.9f && dotColor.green > 0.9f && dotColor.blue > 0.9f)) {
                                                        Modifier.border(0.6.dp, Color(0xFFCBD5E1), CircleShape)
                                                    } else Modifier
                                                )
                                        )
                                    }
                                }
                            }

                            // Kaydırılabilir araç şeridi: 4 Kalem + Silgi + Görsel + Metin T + Zemin
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .horizontalScroll(rememberScrollState())
                                    .padding(end = 10.dp),
                                verticalAlignment = Alignment.Bottom,
                                horizontalArrangement = Arrangement.spacedBy((-4).dp)
                            ) {
                                listOf(
                                    DrawingPenTool.PENCIL,
                                    DrawingPenTool.BRUSH,
                                    DrawingPenTool.HIGHLIGHTER,
                                    DrawingPenTool.FOUNTAIN,
                                    DrawingPenTool.ERASER
                                ).forEach { tool ->
                                    val isSelected = selectedTool == tool
                                    val toolColor = if (tool == DrawingPenTool.ERASER) {
                                        Color(0xFF64748B)
                                    } else {
                                        parseHexColorOrDefault(
                                            (penConfigs[tool] ?: defaultPenConfig(tool)).colorHex,
                                            Color.Black
                                        )
                                    }
                                    XiaomiPenToolItemButton(
                                        tool = tool,
                                        isSelected = isSelected,
                                        penColor = toolColor,
                                        isMagneticEraser = eraserMode == EraserMode.MAGNETIC_OBJECT,
                                        onClick = {
                                            if (tool == DrawingPenTool.ERASER) {
                                                if (selectedTool == DrawingPenTool.ERASER) {
                                                    val next = !showEraserModePopup
                                                    dismissPopups()
                                                    showEraserModePopup = next
                                                } else {
                                                    dismissPopups()
                                                    selectedTool = DrawingPenTool.ERASER
                                                }
                                            } else {
                                                if (selectedTool == tool) {
                                                    val next = !showPenSettingsPopup
                                                    dismissPopups()
                                                    showPenSettingsPopup = next
                                                } else {
                                                    dismissPopups()
                                                    selectedTool = tool
                                                }
                                            }
                                        }
                                    )
                                }

                                // Sağ kaydırılabilir 3 dikey kağıt/kart simgesi (Görsel, Metin T, Zemin)
                                XiaomiVerticalAccessoryTile(
                                    kind = AccessoryTileKind.IMAGE,
                                    isActive = false,
                                    isDotGridPreview = scene.showDotGrid,
                                    onClick = {
                                        dismissPopups()
                                        imagePicker.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                        )
                                    }
                                )

                                XiaomiVerticalAccessoryTile(
                                    kind = AccessoryTileKind.TEXT,
                                    isActive = selectedTextBoxId != null || editingTextBoxId != null,
                                    isDotGridPreview = scene.showDotGrid,
                                    onClick = {
                                        dismissPopups()
                                        val newBox = DrawingTextBoxData(
                                            text = "",
                                            normX = 0.22f,
                                            normY = 0.20f,
                                            colorHex = "#0F172A"
                                        )
                                        pushUndoSnapshot(scene)
                                        scene = scene.copy(textBoxes = scene.textBoxes + newBox)
                                        selectedTextBoxId = newBox.id
                                        editingTextBoxId = newBox.id
                                        editingTextDraft = ""
                                    }
                                )

                                XiaomiVerticalAccessoryTile(
                                    kind = AccessoryTileKind.BACKGROUND,
                                    isActive = showBgModePopup,
                                    isDotGridPreview = scene.showDotGrid,
                                    onClick = {
                                        val next = !showBgModePopup
                                        dismissPopups()
                                        showBgModePopup = next
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Metin Kutusu Giriş Kartı (Video 2 - 00:10, 00:19)
    if (editingTextBoxId != null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.30f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) { editingTextBoxId = null }
                .imePadding(),
            contentAlignment = Alignment.BottomCenter
        ) {
            Surface(
                shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp, bottomStart = 18.dp, bottomEnd = 18.dp),
                color = Color.White,
                shadowElevation = 12.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {}
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    OutlinedTextField(
                        value = editingTextDraft,
                        onValueChange = { editingTextDraft = it },
                        placeholder = {
                            Text("Metin girmek için dokunun", color = Color(0xFF94A3B8))
                        },
                        singleLine = false,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFF1677FF),
                            unfocusedBorderColor = Color(0xFFCBD5E1),
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = Color(0xFFF1F5F9),
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                                .clip(RoundedCornerShape(22.dp))
                                .clickable { editingTextBoxId = null }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "İptal",
                                    style = TextStyle(
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color(0xFF1E293B)
                                    )
                                )
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = Color(0xFF1677FF),
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                                .clip(RoundedCornerShape(22.dp))
                                .clickable {
                                    val id = editingTextBoxId
                                    if (id != null) {
                                        val finalTxt = editingTextDraft.trim()
                                        scene = if (finalTxt.isEmpty()) {
                                            scene.copy(textBoxes = scene.textBoxes.filterNot { it.id == id })
                                        } else {
                                            scene.copy(
                                                textBoxes = scene.textBoxes.map {
                                                    if (it.id == id) it.copy(text = finalTxt) else it
                                                }
                                            )
                                        }
                                    }
                                    editingTextBoxId = null
                                }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "Tamam",
                                    style = TextStyle(
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color.White
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun XiaomiColorPalettePopup(
    selectedFamilyIdx: Int,
    selectedShadeIdx: Int,
    onSelectShade: (Int) -> Unit,
    onSelectFamily: (Int) -> Unit
) {
    val safeFamilyIdx = selectedFamilyIdx.coerceIn(0, XiaomiColorFamilies.lastIndex)
    val count = XiaomiColorFamilies.size

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 420.dp)
            .height(108.dp)
            .testTag("drawing_color_palette_popup")
    ) {
        val segWidth = maxWidth / count
        val tabWidth = (segWidth + 10.dp).coerceAtLeast(36.dp)
        val rawCenter = segWidth * (safeFamilyIdx + 0.5f)
        val targetTabX = (rawCenter - tabWidth / 2f).coerceIn(0.dp, (maxWidth - tabWidth).coerceAtLeast(0.dp))
        val thumbX by animateDpAsState(
            targetValue = targetTabX,
            animationSpec = tween(durationMillis = 130),
            label = "palette_thumb_x"
        )

        fun indexAtX(xPx: Float, widthPx: Float): Int {
            if (widthPx <= 1f) return safeFamilyIdx
            val idx = ((xPx / widthPx) * count).toInt()
            return idx.coerceIn(0, count - 1)
        }

        // 1) Alt Spektrum Şeridi (13 renk ailesi, hap köşeli, 26.5dp yükseklik)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(26.5.dp)
                .offset(y = 70.dp)
                .clip(RoundedCornerShape(13.25.dp))
                .pointerInput(count) {
                    detectTapGestures { offset ->
                        onSelectFamily(indexAtX(offset.x, size.width.toFloat()))
                    }
                }
                .pointerInput(count) {
                    detectDragGestures { change, _ ->
                        change.consume()
                        onSelectFamily(indexAtX(change.position.x, size.width.toFloat()))
                    }
                }
        ) {
            Row(modifier = Modifier.fillMaxSize()) {
                XiaomiColorFamilies.forEachIndexed { fIdx, shades ->
                    val baseHex = if (fIdx == XiaomiColorFamilies.lastIndex) shades[0] else shades[3]
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .background(parseHexColorOrDefault(baseHex, Color.Black))
                    )
                }
            }
        }

        // 2) Üst Beyaz Ton Kartı (7 dairesel ton, 60dp yükseklik, 16dp köşe)
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = Color.White,
            shadowElevation = 6.dp,
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp)
                .align(Alignment.TopCenter)
        ) {}

        // 3) Seçili Aileye Bağlanan Aşağı Uzantılı Beyaz Kulakçık + İçindeki Aktif Kare
        val activeShades = XiaomiColorFamilies[safeFamilyIdx]
        val thumbHex = if (safeFamilyIdx == XiaomiColorFamilies.lastIndex) activeShades[0] else activeShades[3]
        Surface(
            shape = RoundedCornerShape(bottomStart = 9.dp, bottomEnd = 9.dp, topStart = 3.dp, topEnd = 3.dp),
            color = Color.White,
            shadowElevation = 5.dp,
            modifier = Modifier
                .offset(x = thumbX, y = 54.dp)
                .width(tabWidth)
                .height(52.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(start = 4.5.dp, end = 4.5.dp, top = 14.dp, bottom = 7.dp)
                    .clip(RoundedCornerShape(5.dp))
                    .background(parseHexColorOrDefault(thumbHex, Color.Black))
            )
        }

        // Kart ile kulakçık arasındaki gölge birleşim çizgisini silen pürüzsüz beyaz köprü
        Box(
            modifier = Modifier
                .offset(x = thumbX + 1.dp, y = 50.dp)
                .width((tabWidth - 2.dp).coerceAtLeast(10.dp))
                .height(14.dp)
                .background(Color.White)
        )

        // 4) Üst Satır 7 Ton Topu (tüm toplar aynı 22dp iç çapta; seçili olan dışa doğru beyaz halka + gölge alır, ASLA küçülmez)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp)
                .padding(horizontal = 24.dp)
                .align(Alignment.TopCenter),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            XiaomiColorFamilies[safeFamilyIdx].forEachIndexed { sIdx, hex ->
                val c = parseHexColorOrDefault(hex, Color.Black)
                val isChosen = selectedShadeIdx == sIdx
                val isVeryLight = c.red > 0.92f && c.green > 0.92f && c.blue > 0.92f
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(28.dp)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) { onSelectShade(sIdx) }
                ) {
                    if (isChosen) {
                        Surface(
                            shape = CircleShape,
                            color = Color.White,
                            shadowElevation = 3.dp,
                            border = BorderStroke(0.6.dp, Color(0xFFD6DBE2)),
                            modifier = Modifier.size(27.5.dp)
                        ) {}
                    }
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(c)
                            .then(
                                if (!isChosen && isVeryLight) {
                                    Modifier.border(0.6.dp, Color(0xFFE2E8F0), CircleShape)
                                } else {
                                    Modifier
                                }
                            )
                    )
                }
            }
        }
    }
}

@Composable
private fun XiaomiPenAdjustmentRow(
    activeColor: Color,
    alpha: Float,
    sizeIdx: Int,
    onAlphaChange: (Float) -> Unit,
    onSelectSize: (Int) -> Unit
) {
    var isDraggingOpacity by remember { mutableStateOf(false) }

    Column(
        horizontalAlignment = Alignment.Start,
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.testTag("drawing_pen_settings_popup")
    ) {
        // Opaklık sürüklenirken çıkan % göstergesi (Video 1 - 00:12..00:17)
        AnimatedVisibility(
            visible = isDraggingOpacity,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color.White,
                shadowElevation = 6.dp,
                border = BorderStroke(0.5.dp, Color(0xFFE5E7EB)),
                modifier = Modifier.padding(start = 26.dp)
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .clip(CircleShape)
                            .background(activeColor.copy(alpha = alpha))
                    )
                    Text(
                        text = "${(alpha * 100f).roundToInt()}%",
                        style = TextStyle(
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFF475569)
                        )
                    )
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 420.dp),
            horizontalArrangement = Arrangement.spacedBy(7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Sol Kart: Damalı -> Renkli Koyuluk/Şeffaflık Kaydırıcısı (132dp x 72dp)
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color.White,
                shadowElevation = 6.dp,
                modifier = Modifier
                    .width(132.dp)
                    .height(72.dp)
            ) {
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp)
                        .pointerInput(Unit) {
                            detectTapGestures { offset ->
                                val frac = (offset.x / size.width.toFloat().coerceAtLeast(1f)).coerceIn(0.10f, 1.0f)
                                onAlphaChange(frac)
                            }
                        }
                        .pointerInput(Unit) {
                            detectDragGestures(
                                onDragStart = { isDraggingOpacity = true },
                                onDragEnd = { isDraggingOpacity = false },
                                onDragCancel = { isDraggingOpacity = false }
                            ) { change, _ ->
                                change.consume()
                                val frac = (change.position.x / size.width.toFloat().coerceAtLeast(1f)).coerceIn(0.10f, 1.0f)
                                onAlphaChange(frac)
                            }
                        },
                    contentAlignment = Alignment.CenterStart
                ) {
                    val thumbSize = 23.dp
                    val usableTrackW = (maxWidth - thumbSize).coerceAtLeast(1.dp)
                    val norm = ((alpha - 0.10f) / 0.90f).coerceIn(0f, 1f)

                    // 18dp hap şeklinde damalı + renk geçişli ray
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(18.dp)
                            .clip(RoundedCornerShape(9.dp))
                    ) {
                        val cell = 4.5.dp.toPx()
                        val cols = (size.width / cell).toInt() + 1
                        val rows = (size.height / cell).toInt() + 1
                        for (r in 0 until rows) {
                            for (c in 0 until cols) {
                                val checkerColor = if ((r + c) % 2 == 0) Color.White else Color(0xFFD6D6D6)
                                drawRect(
                                    color = checkerColor,
                                    topLeft = Offset(c * cell, r * cell),
                                    size = Size(cell, cell)
                                )
                            }
                        }
                        drawRect(
                            brush = Brush.horizontalGradient(
                                colors = listOf(Color.Transparent, activeColor)
                            ),
                            size = size
                        )
                    }

                    // Rayın üstüne taşan saf beyaz gölgeli tutamaç
                    Surface(
                        shape = CircleShape,
                        color = Color.White,
                        shadowElevation = 4.dp,
                        border = BorderStroke(0.5.dp, Color(0xFFE5E7EB)),
                        modifier = Modifier
                            .offset(x = usableTrackW * norm)
                            .size(thumbSize)
                    ) {}
                }
            }

            // Sağ Kart: 5 Kalınlık Noktası (Büyük -> Küçük: 18.3, 14.7, 11.0, 7.3, 3.7 dp)
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color.White,
                shadowElevation = 6.dp,
                modifier = Modifier
                    .weight(1f)
                    .height(72.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val dotSizes = listOf(18.3.dp, 14.7.dp, 11.0.dp, 7.3.dp, 3.7.dp)
                    dotSizes.forEachIndexed { idx, dotDp ->
                        val isChosen = sizeIdx == idx
                        val haloSize = (dotDp + 6.dp).coerceAtLeast(13.dp)
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(28.dp)
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null
                                ) { onSelectSize(idx) },
                            contentAlignment = Alignment.Center
                        ) {
                            if (isChosen) {
                                Surface(
                                    shape = CircleShape,
                                    color = Color.White,
                                    shadowElevation = 3.dp,
                                    border = BorderStroke(0.5.dp, Color(0xFFD6DBE2)),
                                    modifier = Modifier.size(haloSize)
                                ) {}
                            }
                            Box(
                                modifier = Modifier
                                    .size(dotDp)
                                    .clip(CircleShape)
                                    .background(if (isChosen) activeColor else Color(0xFFC0C0C0))
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EraserCircleModeButton(
    isMagnetic: Boolean,
    isSelected: Boolean,
    themeColor: Color,
    onClick: () -> Unit,
    tag: String
) {
    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            )
            .testTag(tag),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = CircleShape,
            color = Color.White,
            shadowElevation = 5.dp,
            border = BorderStroke(width = 0.6.dp, color = Color(0xFFEDEDED)),
            modifier = Modifier.size(42.dp)
        ) {
            Canvas(modifier = Modifier.fillMaxSize().padding(10.dp)) {
                val w = size.width
                val h = size.height
                val ink = if (isSelected) Color(0xFF1F2937) else Color(0xFFD1D5DB)
                if (isMagnetic) {
                    // MIUI damalı/piksel mıknatıs silgi simgesi (4 çapraz kare mozaik)
                    val s = w * 0.20f
                    val squares = listOf(
                        Offset(w * 0.10f, h * 0.44f),
                        Offset(w * 0.30f, h * 0.24f),
                        Offset(w * 0.50f, h * 0.44f),
                        Offset(w * 0.70f, h * 0.24f)
                    )
                    squares.forEach { topLeft ->
                        drawRect(color = ink, topLeft = topLeft, size = Size(s, s))
                    }
                } else {
                    // MIUI ince dalga (~) silgisi simgesi
                    val wave = Path().apply {
                        moveTo(w * 0.12f, h * 0.54f)
                        cubicTo(w * 0.34f, h * 0.22f, w * 0.66f, h * 0.84f, w * 0.88f, h * 0.46f)
                    }
                    drawPath(
                        path = wave,
                        color = ink,
                        style = Stroke(width = 2.0.dp.toPx(), cap = StrokeCap.Round)
                    )
                }
            }
        }
    }
}

@Composable
private fun BackgroundPreviewOptionCard(
    label: String,
    isDotGrid: Boolean,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val highlight = if (isSelected) Color(0xFFE5C158) else Color(0xFFE5E7EB)
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(4.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(6.dp),
            color = Color.White,
            border = BorderStroke(if (isSelected) 1.4.dp else 0.7.dp, highlight),
            modifier = Modifier.size(width = 52.dp, height = 68.dp)
        ) {
            if (isDotGrid) {
                Canvas(modifier = Modifier.fillMaxSize().padding(7.dp)) {
                    val step = 8.dp.toPx()
                    val r = 0.9.dp.toPx()
                    var y = 3.dp.toPx()
                    while (y < size.height) {
                        var x = 3.dp.toPx()
                        while (x < size.width) {
                            drawCircle(color = Color(0xFFD1D5DB), radius = r, center = Offset(x, y))
                            x += step
                        }
                        y += step
                    }
                }
            }
        }
        Text(
            text = label,
            style = TextStyle(
                fontFamily = LocalTurkishFontFamily.current,
                fontSize = 12.sp,
                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                color = if (isSelected) Color(0xFF1E293B) else Color(0xFF64748B)
            )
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
private fun XiaomiPenToolItemButton(
    tool: DrawingPenTool,
    isSelected: Boolean,
    penColor: Color,
    isMagneticEraser: Boolean,
    onClick: () -> Unit
) {
    val restingOffset = if (tool == DrawingPenTool.ERASER) 14.dp else 20.dp
    val selectedOffset = if (tool == DrawingPenTool.ERASER) 2.dp else (-2).dp
    val yOffset by animateDpAsState(
        targetValue = if (isSelected) selectedOffset else restingOffset,
        animationSpec = tween(durationMillis = 160),
        label = "pen_lift_${tool.key}"
    )
    val itemWidth = if (tool == DrawingPenTool.ERASER) 46.dp else 32.dp

    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .height(92.dp)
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
                .offset(y = yOffset)
                .width(itemWidth)
                .height(86.dp)
        ) {
            val w = size.width
            val h = size.height
            val edgeStroke = Color(0xFFE2E8F0)

            when (tool) {
                DrawingPenTool.PENCIL -> {
                    // 1) Kurşun Kalem: siyah/renkli sivri uç + oymalı açma konisi + 3 yüzeyli altıgen beyaz gövde
                    val conePath = Path().apply {
                        moveTo(w * 0.5f, h * 0.02f)
                        lineTo(w * 0.72f, h * 0.30f)
                        // Altıgen yaka oyması (3 dalgalı kavis)
                        quadraticTo(w * 0.65f, h * 0.33f, w * 0.58f, h * 0.31f)
                        quadraticTo(w * 0.50f, h * 0.34f, w * 0.42f, h * 0.31f)
                        quadraticTo(w * 0.35f, h * 0.33f, w * 0.28f, h * 0.30f)
                        close()
                    }
                    drawPath(
                        path = conePath,
                        brush = Brush.horizontalGradient(listOf(Color(0xFFF4F4F5), Color(0xFFFAFAFA), Color(0xFFE4E4E7)))
                    )
                    // Sivri renkli/siyah grafit uç
                    val leadPath = Path().apply {
                        moveTo(w * 0.5f, h * 0.02f)
                        lineTo(w * 0.57f, h * 0.13f)
                        quadraticTo(w * 0.5f, h * 0.15f, w * 0.43f, h * 0.13f)
                        close()
                    }
                    drawPath(path = leadPath, color = penColor)

                    // Altıgen 3 yüzeyli beyaz gövde
                    val barrelTop = h * 0.30f
                    // Sol yüzey
                    drawRect(
                        color = Color(0xFFF5F5F5),
                        topLeft = Offset(w * 0.28f, barrelTop),
                        size = Size(w * 0.13f, h - barrelTop)
                    )
                    // Orta parlak yüzey
                    drawRect(
                        color = Color.White,
                        topLeft = Offset(w * 0.41f, barrelTop),
                        size = Size(w * 0.18f, h - barrelTop)
                    )
                    // Sağ gölgeli yüzey
                    drawRect(
                        color = Color(0xFFEAEAEA),
                        topLeft = Offset(w * 0.59f, barrelTop),
                        size = Size(w * 0.13f, h - barrelTop)
                    )
                    // İnce dış kontur
                    drawPath(
                        path = Path().apply {
                            moveTo(w * 0.28f, h)
                            lineTo(w * 0.28f, h * 0.30f)
                            lineTo(w * 0.5f, h * 0.02f)
                            lineTo(w * 0.72f, h * 0.30f)
                            lineTo(w * 0.72f, h)
                        },
                        color = edgeStroke,
                        style = Stroke(width = 0.8.dp.toPx(), join = StrokeJoin.Round)
                    )
                }

                DrawingPenTool.BRUSH -> {
                    // 2) Fırça Kalem: damla kıl ucu (yumuşak renk geçişli) + renk noktalı beyaz koni + kanallı gövde
                    val tipSoft = lerp(penColor, Color.White, 0.38f)
                    val tipPath = Path().apply {
                        moveTo(w * 0.5f, h * 0.01f)
                        quadraticTo(w * 0.73f, h * 0.21f, w * 0.62f, h * 0.34f)
                        lineTo(w * 0.38f, h * 0.34f)
                        quadraticTo(w * 0.27f, h * 0.21f, w * 0.5f, h * 0.01f)
                        close()
                    }
                    drawPath(
                        path = tipPath,
                        brush = Brush.verticalGradient(listOf(penColor, tipSoft))
                    )

                    // Üst beyaz koni yaka
                    val collarPath = Path().apply {
                        moveTo(w * 0.34f, h * 0.34f)
                        lineTo(w * 0.66f, h * 0.34f)
                        lineTo(w * 0.70f, h * 0.53f)
                        lineTo(w * 0.30f, h * 0.53f)
                        close()
                    }
                    drawPath(
                        path = collarPath,
                        brush = Brush.horizontalGradient(listOf(Color(0xFFF3F4F6), Color.White, Color(0xFFE5E7EB)))
                    )
                    drawPath(path = collarPath, color = edgeStroke, style = Stroke(width = 0.7.dp.toPx()))
                    // Yaka ortasındaki küçük renk noktası
                    drawCircle(color = penColor, radius = 1.8.dp.toPx(), center = Offset(w * 0.5f, h * 0.45f))

                    // Geniş alt beyaz gövde + ortada dikey kabartma kapsül
                    drawRoundRect(
                        brush = Brush.horizontalGradient(listOf(Color(0xFFF3F4F6), Color.White, Color(0xFFE5E7EB))),
                        topLeft = Offset(w * 0.22f, h * 0.53f),
                        size = Size(w * 0.56f, h * 0.48f),
                        cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                    )
                    drawRoundRect(
                        color = edgeStroke,
                        topLeft = Offset(w * 0.22f, h * 0.53f),
                        size = Size(w * 0.56f, h * 0.48f),
                        cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
                        style = Stroke(width = 0.8.dp.toPx())
                    )
                    // Gövde ortasında dikey kapsül çizgisi
                    drawRoundRect(
                        color = Color(0xFFE5E7EB),
                        topLeft = Offset(w * 0.36f, h * 0.62f),
                        size = Size(w * 0.28f, h * 0.40f),
                        cornerRadius = CornerRadius(5.dp.toPx(), 5.dp.toPx()),
                        style = Stroke(width = 0.8.dp.toPx())
                    )
                }

                DrawingPenTool.HIGHLIGHTER -> {
                    // 3) Fosforlu Kalem: eğik kesik keçe uç + kademeli beyaz boyun + nokta detaylı geniş gövde
                    val tipPath = Path().apply {
                        moveTo(w * 0.34f, h * 0.08f)
                        lineTo(w * 0.66f, h * 0.02f)
                        lineTo(w * 0.66f, h * 0.17f)
                        lineTo(w * 0.34f, h * 0.17f)
                        close()
                    }
                    drawPath(
                        path = tipPath,
                        brush = Brush.horizontalGradient(listOf(lerp(penColor, Color.White, 0.22f), penColor))
                    )
                    // Dar beyaz boyun
                    drawRoundRect(
                        brush = Brush.horizontalGradient(listOf(Color(0xFFF3F4F6), Color.White, Color(0xFFE5E7EB))),
                        topLeft = Offset(w * 0.26f, h * 0.17f),
                        size = Size(w * 0.48f, h * 0.17f),
                        cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
                    )
                    drawRoundRect(
                        color = edgeStroke,
                        topLeft = Offset(w * 0.26f, h * 0.17f),
                        size = Size(w * 0.48f, h * 0.17f),
                        cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx()),
                        style = Stroke(width = 0.7.dp.toPx())
                    )
                    // Geniş yuvarlak omuzlu gövde
                    drawRoundRect(
                        brush = Brush.horizontalGradient(listOf(Color(0xFFF3F4F6), Color.White, Color(0xFFE5E7EB))),
                        topLeft = Offset(w * 0.10f, h * 0.34f),
                        size = Size(w * 0.80f, h * 0.68f),
                        cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                    )
                    drawRoundRect(
                        color = edgeStroke,
                        topLeft = Offset(w * 0.10f, h * 0.34f),
                        size = Size(w * 0.80f, h * 0.68f),
                        cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
                        style = Stroke(width = 0.8.dp.toPx())
                    )
                    // Gövde ortasında ince dikey kapsül ve renkli küçük nokta
                    drawRoundRect(
                        color = Color(0xFFE5E7EB),
                        topLeft = Offset(w * 0.30f, h * 0.48f),
                        size = Size(w * 0.40f, h * 0.56f),
                        cornerRadius = CornerRadius(7.dp.toPx(), 7.dp.toPx()),
                        style = Stroke(width = 0.8.dp.toPx())
                    )
                    drawCircle(color = penColor, radius = 1.9.dp.toPx(), center = Offset(w * 0.50f, h * 0.66f))
                }

                DrawingPenTool.FOUNTAIN -> {
                    // 4) Dolma Kalem: metalik gümüş yarıklı uç + ince halka + dikey renkli mürekkep çubuklu gövde
                    val nibPath = Path().apply {
                        moveTo(w * 0.5f, h * 0.02f)
                        lineTo(w * 0.70f, h * 0.24f)
                        lineTo(w * 0.62f, h * 0.34f)
                        lineTo(w * 0.38f, h * 0.34f)
                        lineTo(w * 0.30f, h * 0.24f)
                        close()
                    }
                    drawPath(
                        path = nibPath,
                        brush = Brush.horizontalGradient(listOf(Color(0xFFE2E8F0), Color(0xFFF8FAFC), Color(0xFF94A3B8)))
                    )
                    drawPath(
                        path = nibPath,
                        color = Color(0xFF94A3B8),
                        style = Stroke(width = 0.7.dp.toPx())
                    )
                    // Uç yarığı ve renkli nefes deliği
                    drawLine(
                        color = Color(0xFF64748B),
                        start = Offset(w * 0.5f, h * 0.04f),
                        end = Offset(w * 0.5f, h * 0.22f),
                        strokeWidth = 0.9.dp.toPx()
                    )
                    drawCircle(color = penColor, radius = 1.8.dp.toPx(), center = Offset(w * 0.5f, h * 0.23f))

                    // İnce metalik halka
                    drawRect(
                        brush = Brush.horizontalGradient(listOf(Color(0xFFCBD5E1), Color(0xFFF1F5F9), Color(0xFF94A3B8))),
                        topLeft = Offset(w * 0.33f, h * 0.34f),
                        size = Size(w * 0.34f, h * 0.04f)
                    )

                    // Beyaz gövde
                    drawRoundRect(
                        brush = Brush.horizontalGradient(listOf(Color(0xFFF3F4F6), Color.White, Color(0xFFE5E7EB))),
                        topLeft = Offset(w * 0.24f, h * 0.38f),
                        size = Size(w * 0.52f, h * 0.64f),
                        cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                    )
                    drawRoundRect(
                        color = edgeStroke,
                        topLeft = Offset(w * 0.24f, h * 0.38f),
                        size = Size(w * 0.52f, h * 0.64f),
                        cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
                        style = Stroke(width = 0.8.dp.toPx())
                    )
                    // Gövde ortasında dikey parlak renkli mürekkep çubuğu (MIUI ikonik çizgi)
                    drawRoundRect(
                        color = penColor,
                        topLeft = Offset(w * 0.43f, h * 0.50f),
                        size = Size(w * 0.14f, h * 0.44f),
                        cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx())
                    )
                }

                DrawingPenTool.ERASER -> {
                    // 5) MIUI Silgi: 3D yumuşak gölgeli büyük beyaz silgi bloğu + üstte piksel mozaik, çizgi, altta S dalga
                    val bodyLeft = w * 0.06f
                    val bodyW = w * 0.88f
                    drawRoundRect(
                        brush = Brush.horizontalGradient(listOf(Color(0xFFE5E7EB), Color(0xFFF9FAFB), Color(0xFFE5E7EB))),
                        topLeft = Offset(bodyLeft, h * 0.02f),
                        size = Size(bodyW, h * 1.0f),
                        cornerRadius = CornerRadius(9.dp.toPx(), 9.dp.toPx())
                    )
                    // Üst 3D parlama yüzeyi
                    drawRoundRect(
                        brush = Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.9f), Color.Transparent)),
                        topLeft = Offset(bodyLeft + 1.5.dp.toPx(), h * 0.03f),
                        size = Size(bodyW - 3.dp.toPx(), h * 0.14f),
                        cornerRadius = CornerRadius(7.dp.toPx(), 7.dp.toPx())
                    )
                    drawRoundRect(
                        color = Color(0xFFE2E8F0),
                        topLeft = Offset(bodyLeft, h * 0.02f),
                        size = Size(bodyW, h * 1.0f),
                        cornerRadius = CornerRadius(9.dp.toPx(), 9.dp.toPx()),
                        style = Stroke(width = 0.8.dp.toPx())
                    )

                    val magneticTint = if (isSelected && isMagneticEraser) Color(0xFF4B5563) else Color(0xFFBDBDBD)
                    val fineTint = if (isSelected && !isMagneticEraser) Color(0xFF4B5563) else Color(0xFFBDBDBD)

                    // Üst dikey 4-kare mozaik simgesi
                    val sq = 2.6.dp.toPx()
                    drawRect(magneticTint, Offset(w * 0.50f, h * 0.24f), Size(sq, sq))
                    drawRect(magneticTint, Offset(w * 0.50f - sq, h * 0.24f + sq), Size(sq, sq))
                    drawRect(magneticTint, Offset(w * 0.50f, h * 0.24f + sq * 2f), Size(sq, sq))
                    drawRect(magneticTint, Offset(w * 0.50f - sq, h * 0.24f + sq * 3f), Size(sq, sq))

                    // Ortada ince ayraç çizgisi
                    drawLine(
                        color = Color(0xFFD1D5DB),
                        start = Offset(w * 0.36f, h * 0.44f),
                        end = Offset(w * 0.64f, h * 0.44f),
                        strokeWidth = 0.9.dp.toPx()
                    )

                    // Altta dikey S dalgası
                    val sWave = Path().apply {
                        moveTo(w * 0.50f, h * 0.51f)
                        cubicTo(w * 0.64f, h * 0.55f, w * 0.36f, h * 0.60f, w * 0.52f, h * 0.64f)
                    }
                    drawPath(
                        path = sWave,
                        color = fineTint,
                        style = Stroke(width = 1.4.dp.toPx(), cap = StrokeCap.Round)
                    )
                }
            }
        }
    }
}

private enum class AccessoryTileKind {
    IMAGE,
    TEXT,
    BACKGROUND
}

@Composable
private fun XiaomiVerticalAccessoryTile(
    kind: AccessoryTileKind,
    isActive: Boolean,
    isDotGridPreview: Boolean,
    onClick: () -> Unit
) {
    val yOffset by animateDpAsState(
        targetValue = if (isActive) (-2).dp else 6.dp,
        animationSpec = tween(durationMillis = 160),
        label = "tile_lift_${kind.name}"
    )

    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .height(92.dp)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            )
            .testTag("drawing_accessory_${kind.name.lowercase()}"),
        contentAlignment = Alignment.BottomCenter
    ) {
        Surface(
            shape = RoundedCornerShape(topStart = 5.dp, topEnd = 5.dp),
            color = Color(0xFFFAFAFA),
            border = BorderStroke(0.7.dp, Color(0xFFE5E7EB)),
            modifier = Modifier
                .offset(y = yOffset)
                .width(46.dp)
                .height(72.dp)
        ) {
            when (kind) {
                AccessoryTileKind.IMAGE -> {
                    // İki üst üste dağ silüetli + sağ üst turuncu güneşli galeri kartı (ekran görüntüsüyle birebir)
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 4.dp, vertical = 5.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        repeat(2) {
                            Canvas(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f)
                                    .clip(RoundedCornerShape(3.dp))
                                    .background(Color(0xFFF3F4F6))
                            ) {
                                val w = size.width
                                val h = size.height
                                val m1 = Path().apply {
                                    moveTo(0f, h)
                                    lineTo(0f, h * 0.24f)
                                    lineTo(w * 0.68f, h)
                                    close()
                                }
                                drawPath(path = m1, color = Color(0xFFCCCCCC))
                                drawCircle(
                                    color = Color(0xFFFDBA74),
                                    radius = 3.2.dp.toPx(),
                                    center = Offset(w * 0.74f, h * 0.28f)
                                )
                            }
                        }
                    }
                }

                AccessoryTileKind.TEXT -> {
                    // Üstte kesik çerçeve içinde "T", altta 3 yatay satır çizgisi (ekran görüntüsüyle birebir)
                    Box(modifier = Modifier.fillMaxSize()) {
                        Canvas(modifier = Modifier.fillMaxSize().padding(horizontal = 6.dp, vertical = 7.dp)) {
                            val w = size.width
                            val h = size.height
                            // Üstte kesik çizgili T kutusu
                            drawRect(
                                color = Color(0xFFD1D5DB),
                                topLeft = Offset(0f, 2.dp.toPx()),
                                size = Size(w, h * 0.42f),
                                style = Stroke(
                                    width = 0.9.dp.toPx(),
                                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(5f, 4f))
                                )
                            )
                            // Altta 3 çizgili metin satırı
                            val lineColor = Color(0xFFE2E8F0)
                            for (idx in 0..2) {
                                val y = h * (0.58f + idx * 0.14f)
                                drawLine(lineColor, Offset(0f, y), Offset(w, y), strokeWidth = 1.dp.toPx())
                            }
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 11.dp),
                            contentAlignment = Alignment.TopCenter
                        ) {
                            Text(
                                text = "T",
                                style = TextStyle(
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF64748B)
                                )
                            )
                        }
                    }
                }

                AccessoryTileKind.BACKGROUND -> {
                    // Sol üst köşesi kıvrık kağıt simgesi (Noktalı aktifken nokta ızgaralı)
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val w = size.width
                        val h = size.height
                        val fold = 10.dp.toPx()
                        if (isDotGridPreview) {
                            val step = 5.5.dp.toPx()
                            clipRect {
                                var y = 6.dp.toPx()
                                while (y < h) {
                                    var x = 5.dp.toPx()
                                    while (x < w - 3.dp.toPx()) {
                                        if (x > fold || y > fold) {
                                            drawCircle(
                                                color = Color(0xFFD1D5DB),
                                                radius = 0.65.dp.toPx(),
                                                center = Offset(x, y)
                                            )
                                        }
                                        x += step
                                    }
                                    y += step
                                }
                            }
                        }
                        // Sol üst köşe kıvrımı
                        val cornerBg = Path().apply {
                            moveTo(0f, 0f)
                            lineTo(fold, 0f)
                            lineTo(0f, fold)
                            close()
                        }
                        drawPath(path = cornerBg, color = Color.White)
                        val foldFlap = Path().apply {
                            moveTo(fold, 0f)
                            lineTo(fold, fold)
                            lineTo(0f, fold)
                            close()
                        }
                        drawPath(path = foldFlap, color = Color(0xFFE5E7EB))
                    }
                }
            }
        }
    }
}

private fun buildStrokeFromTool(
    tool: DrawingPenTool,
    colorHex: String,
    strokeWidthDp: Float,
    alpha: Float,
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
    tool == DrawingPenTool.HIGHLIGHTER -> DrawingStrokeData(
        tool = tool,
        colorHex = colorHex,
        strokeWidthDp = strokeWidthDp,
        alpha = alpha.coerceIn(0.10f, 1.0f),
        points = points
    )
    else -> DrawingStrokeData(
        tool = tool,
        colorHex = colorHex,
        strokeWidthDp = strokeWidthDp,
        alpha = alpha.coerceIn(0.10f, 1.0f),
        points = points
    )
}

private fun DrawScope.drawStrokesScene(
    strokes: List<DrawingStrokeData>,
    canvasSize: Size,
    magnetPullIds: Set<String> = emptySet(),
    magnetPoint: Offset? = null,
    viewport: DrawingSceneViewport = DrawingSceneViewport.FULL,
    strokeWidthScale: Float = 1f
) {
    strokes.forEach { stroke ->
        val pullTarget = if (stroke.id in magnetPullIds) magnetPoint else null
        drawSingleStroke(stroke, canvasSize, pullTarget, viewport, strokeWidthScale)
    }
}

private object PencilGrainBrushes {
    private const val TILE_SIZE = 96

    private fun hash2D(x: Int, y: Int, seed: Int): Float {
        var n = x * 374761393 + y * 668265263 + seed * 1442695041
        n = (n xor (n ushr 13)) * 1274126177
        n = n xor (n ushr 16)
        return ((n and 0xFFFF) / 65535f)
    }

    private fun buildGrainBitmap(isEdge: Boolean, seed: Int): ImageBitmap {
        val pixels = IntArray(TILE_SIZE * TILE_SIZE)
        val gridCount = 32
        val cellPx = TILE_SIZE.toFloat() / gridCount
        for (y in 0 until TILE_SIZE) {
            val gy = y / cellPx
            val y0 = gy.toInt() % gridCount
            val y1 = (y0 + 1) % gridCount
            val fy = gy - gy.toInt()
            for (x in 0 until TILE_SIZE) {
                val gx = x / cellPx
                val x0 = gx.toInt() % gridCount
                val x1 = (x0 + 1) % gridCount
                val fx = gx - gx.toInt()

                // Kağıt dişi (yumuşak 3px hücre gürültüsü)
                val n00 = hash2D(x0, y0, seed)
                val n10 = hash2D(x1, y0, seed)
                val n01 = hash2D(x0, y1, seed)
                val n11 = hash2D(x1, y1, seed)
                val top = n00 + (n10 - n00) * fx
                val bot = n01 + (n11 - n01) * fx
                val paperTooth = top + (bot - top) * fy

                // İnce kumlu grafit tozu (1px mikro doku)
                val fineDust = hash2D(x, y, seed + 97)

                val density = paperTooth * 0.44f + fineDust * 0.56f
                val alphaFloat = if (isEdge) {
                    // Kenarlarda keskin kumlu grafit zerrecikleri
                    ((density - 0.45f) / 0.34f).coerceIn(0f, 1f)
                } else {
                    // Merkezde beyaz kağıt gözeneklerini koruyan yüksek kontrastlı grafit dokusu
                    ((density - 0.24f) / 0.44f).coerceIn(0.05f, 1f)
                }
                val a = (alphaFloat * 255f).roundToInt().coerceIn(0, 255)
                pixels[y * TILE_SIZE + x] = (a shl 24) or 0x00FFFFFF
            }
        }
        val bmp = android.graphics.Bitmap.createBitmap(
            TILE_SIZE,
            TILE_SIZE,
            android.graphics.Bitmap.Config.ARGB_8888
        )
        bmp.setPixels(pixels, 0, TILE_SIZE, 0, 0, TILE_SIZE, TILE_SIZE)
        return bmp.asImageBitmap()
    }

    val coreBrush: ShaderBrush by lazy {
        ShaderBrush(ImageShader(buildGrainBitmap(isEdge = false, seed = 17), TileMode.Repeated, TileMode.Repeated))
    }

    val edgeBrush: ShaderBrush by lazy {
        ShaderBrush(ImageShader(buildGrainBitmap(isEdge = true, seed = 43), TileMode.Repeated, TileMode.Repeated))
    }
}

private object BrushWatercolorBrushes {
    private const val TILE_SIZE = 128

    private fun hash2D(x: Int, y: Int, seed: Int): Float {
        var n = x * 374761393 + y * 668265263 + seed * 1442695041
        n = (n xor (n ushr 13)) * 1274126177
        n = n xor (n ushr 16)
        return ((n and 0xFFFF) / 65535f)
    }

    private fun smoothPeriodicNoise(x: Int, y: Int, gridCount: Int, seed: Int): Float {
        val cellPx = TILE_SIZE.toFloat() / gridCount
        val gx = x / cellPx
        val gy = y / cellPx
        val x0 = gx.toInt() % gridCount
        val y0 = gy.toInt() % gridCount
        val x1 = (x0 + 1) % gridCount
        val y1 = (y0 + 1) % gridCount
        val fxRaw = gx - gx.toInt()
        val fyRaw = gy - gy.toInt()
        val fx = fxRaw * fxRaw * (3f - 2f * fxRaw)
        val fy = fyRaw * fyRaw * (3f - 2f * fyRaw)
        val n00 = hash2D(x0, y0, seed)
        val n10 = hash2D(x1, y0, seed)
        val n01 = hash2D(x0, y1, seed)
        val n11 = hash2D(x1, y1, seed)
        val top = n00 + (n10 - n00) * fx
        val bot = n01 + (n11 - n01) * fx
        return top + (bot - top) * fy
    }

    private fun buildWatercolorBitmap(isEdge: Boolean, seed: Int): ImageBitmap {
        val pixels = IntArray(TILE_SIZE * TILE_SIZE)
        for (y in 0 until TILE_SIZE) {
            for (x in 0 until TILE_SIZE) {
                val coarse = smoothPeriodicNoise(x, y, gridCount = 8, seed = seed)
                val medium = smoothPeriodicNoise(x, y, gridCount = 24, seed = seed + 53)
                val micro = smoothPeriodicNoise(x, y, gridCount = 64, seed = seed + 131)
                val cloud = coarse * 0.48f + medium * 0.36f + micro * 0.16f
                val alphaFloat = if (isEdge) {
                    // Dış kenarlarda bulutsu ve yumuşak suluboya saçılımı
                    ((cloud - 0.28f) / 0.54f).coerceIn(0.04f, 1f)
                } else {
                    // Gövde içinde yumuşak süngerimsi suluboya dalgalanması
                    (0.38f + cloud * 0.62f).coerceIn(0.32f, 1f)
                }
                val a = (alphaFloat * 255f).roundToInt().coerceIn(0, 255)
                pixels[y * TILE_SIZE + x] = (a shl 24) or 0x00FFFFFF
            }
        }
        val bmp = android.graphics.Bitmap.createBitmap(
            TILE_SIZE,
            TILE_SIZE,
            android.graphics.Bitmap.Config.ARGB_8888
        )
        bmp.setPixels(pixels, 0, TILE_SIZE, 0, 0, TILE_SIZE, TILE_SIZE)
        return bmp.asImageBitmap()
    }

    val bodyBrush: ShaderBrush by lazy {
        ShaderBrush(ImageShader(buildWatercolorBitmap(isEdge = false, seed = 211), TileMode.Repeated, TileMode.Repeated))
    }

    val edgeBrush: ShaderBrush by lazy {
        ShaderBrush(ImageShader(buildWatercolorBitmap(isEdge = true, seed = 307), TileMode.Repeated, TileMode.Repeated))
    }
}

private fun buildSmoothStrokePath(
    points: List<DrawingPointData>,
    canvasSize: Size,
    magnetPullTo: Offset?,
    viewport: DrawingSceneViewport = DrawingSceneViewport.FULL
): Path {
    val path = Path()
    if (points.isEmpty()) return path

    fun mappedOffset(pt: DrawingPointData): Offset {
        val px = viewport.mapX(pt.x) * canvasSize.width
        val py = viewport.mapY(pt.y) * canvasSize.height
        return if (magnetPullTo != null) {
            Offset(px + (magnetPullTo.x - px) * 0.35f, py + (magnetPullTo.y - py) * 0.35f)
        } else {
            Offset(px, py)
        }
    }

    val first = mappedOffset(points[0])
    path.moveTo(first.x, first.y)
    if (points.size == 1) {
        path.lineTo(first.x + 0.1f, first.y + 0.1f)
        return path
    }
    var prev = first
    for (idx in 1 until points.size - 1) {
        val curr = mappedOffset(points[idx])
        val midX = (prev.x + curr.x) * 0.5f
        val midY = (prev.y + curr.y) * 0.5f
        path.quadraticTo(prev.x, prev.y, midX, midY)
        prev = curr
    }
    val last = mappedOffset(points.last())
    path.quadraticTo(prev.x, prev.y, last.x, last.y)
    return path
}

private fun sampleSmoothStrokePoints(
    points: List<DrawingPointData>,
    canvasSize: Size,
    magnetPullTo: Offset?,
    viewport: DrawingSceneViewport = DrawingSceneViewport.FULL
): List<Offset> {
    if (points.isEmpty()) return emptyList()

    fun mappedOffset(pt: DrawingPointData): Offset {
        val px = viewport.mapX(pt.x) * canvasSize.width
        val py = viewport.mapY(pt.y) * canvasSize.height
        return if (magnetPullTo != null) {
            Offset(px + (magnetPullTo.x - px) * 0.35f, py + (magnetPullTo.y - py) * 0.35f)
        } else {
            Offset(px, py)
        }
    }

    val first = mappedOffset(points[0])
    if (points.size == 1) return listOf(first)

    val out = ArrayList<Offset>(points.size * 4)
    out.add(first)
    var prevAnchor = first
    var prevCtrl = first

    for (idx in 1 until points.size - 1) {
        val curr = mappedOffset(points[idx])
        val mid = Offset((prevCtrl.x + curr.x) * 0.5f, (prevCtrl.y + curr.y) * 0.5f)
        val dist = hypot(mid.x - prevAnchor.x, mid.y - prevAnchor.y)
        val steps = (dist / 8f).roundToInt().coerceIn(2, 6)
        for (s in 1..steps) {
            val t = s.toFloat() / steps
            val omt = 1f - t
            val x = omt * omt * prevAnchor.x + 2f * omt * t * prevCtrl.x + t * t * mid.x
            val y = omt * omt * prevAnchor.y + 2f * omt * t * prevCtrl.y + t * t * mid.y
            out.add(Offset(x, y))
        }
        prevAnchor = mid
        prevCtrl = curr
    }

    val last = mappedOffset(points.last())
    val endDist = hypot(last.x - prevAnchor.x, last.y - prevAnchor.y)
    val endSteps = (endDist / 8f).roundToInt().coerceIn(2, 6)
    for (s in 1..endSteps) {
        val t = s.toFloat() / endSteps
        val omt = 1f - t
        val x = omt * omt * prevAnchor.x + 2f * omt * t * prevCtrl.x + t * t * last.x
        val y = omt * omt * prevAnchor.y + 2f * omt * t * prevCtrl.y + t * t * last.y
        out.add(Offset(x, y))
    }
    return out
}

private fun DrawScope.drawSingleStroke(
    stroke: DrawingStrokeData,
    canvasSize: Size,
    magnetPullTo: Offset?,
    viewport: DrawingSceneViewport = DrawingSceneViewport.FULL,
    strokeWidthScale: Float = 1f
) {
    if (stroke.points.isEmpty()) return
    val widthPx = (stroke.strokeWidthDp * strokeWidthScale).dp.toPx()
    if (stroke.isEraserStroke) {
        val path = buildSmoothStrokePath(stroke.points, canvasSize, magnetPullTo, viewport)
        drawPath(
            path = path,
            color = Color.Transparent,
            style = Stroke(width = widthPx, cap = StrokeCap.Round, join = StrokeJoin.Round),
            blendMode = BlendMode.Clear
        )
        return
    }

    val effectiveAlpha = if (magnetPullTo != null) stroke.alpha * 0.45f else stroke.alpha
    val baseColor = parseHexColorOrDefault(stroke.colorHex, Color(0xFF1E293B))

    if (stroke.tool == DrawingPenTool.PENCIL) {
        val path = buildSmoothStrokePath(stroke.points, canvasSize, magnetPullTo, viewport)
        val tintOpaque = ColorFilter.tint(baseColor.copy(alpha = 1f), BlendMode.SrcIn)
        val thinBoost = if (stroke.strokeWidthDp <= 3.0f) 1.12f else 1.0f

        // 1) Dış kumlu kağıt tozu saçılımı (düz zemin örnek görselindeki kenar greni)
        drawPath(
            path = path,
            brush = PencilGrainBrushes.edgeBrush,
            alpha = (0.54f * effectiveAlpha).coerceIn(0f, 1f),
            style = Stroke(width = widthPx * 1.10f, cap = StrokeCap.Round, join = StrokeJoin.Round),
            colorFilter = tintOpaque
        )
        // 2) Orta gözenekli grafit gövde (beyaz diş boşluklarını korur)
        drawPath(
            path = path,
            brush = PencilGrainBrushes.coreBrush,
            alpha = (0.76f * effectiveAlpha * thinBoost).coerceIn(0f, 1f),
            style = Stroke(width = widthPx * 0.78f, cap = StrokeCap.Round, join = StrokeJoin.Round),
            colorFilter = tintOpaque
        )
        // 3) Koyu çekirdek omurga (hala ince kağıt gözenekli)
        drawPath(
            path = path,
            brush = PencilGrainBrushes.coreBrush,
            alpha = (0.58f * effectiveAlpha * thinBoost).coerceIn(0f, 1f),
            style = Stroke(width = (widthPx * 0.42f).coerceAtLeast(1.0f), cap = StrokeCap.Round, join = StrokeJoin.Round),
            colorFilter = tintOpaque
        )
    } else if (stroke.tool == DrawingPenTool.BRUSH) {
        val path = buildSmoothStrokePath(stroke.points, canvasSize, magnetPullTo, viewport)
        val tintOpaque = ColorFilter.tint(baseColor.copy(alpha = 1f), BlendMode.SrcIn)
        val thinBoost = if (stroke.strokeWidthDp <= 6.0f) 1.15f else 1.0f

        // 1) En dış yumuşak suluboya kenar buğusu
        drawPath(
            path = path,
            brush = BrushWatercolorBrushes.edgeBrush,
            alpha = (0.11f * effectiveAlpha * thinBoost).coerceIn(0f, 1f),
            style = Stroke(width = widthPx * 1.14f, cap = StrokeCap.Round, join = StrokeJoin.Round),
            colorFilter = tintOpaque
        )
        // 2) Yumuşak geçişli kenar halesi
        drawPath(
            path = path,
            brush = BrushWatercolorBrushes.edgeBrush,
            alpha = (0.15f * effectiveAlpha * thinBoost).coerceIn(0f, 1f),
            style = Stroke(width = widthPx * 0.96f, cap = StrokeCap.Round, join = StrokeJoin.Round),
            colorFilter = tintOpaque
        )
        // 3) Ana bulutsu suluboya gövdesi (tam siyah/koyu ayarda bile yarı saydam yumuşak ton)
        drawPath(
            path = path,
            brush = BrushWatercolorBrushes.bodyBrush,
            alpha = (0.20f * effectiveAlpha * thinBoost).coerceIn(0f, 1f),
            style = Stroke(width = widthPx * 0.78f, cap = StrokeCap.Round, join = StrokeJoin.Round),
            colorFilter = tintOpaque
        )
        // 4) İç suluboya yoğunluğu (üst üste bindikçe doğal koyulaşma)
        drawPath(
            path = path,
            brush = BrushWatercolorBrushes.bodyBrush,
            alpha = (0.16f * effectiveAlpha * thinBoost).coerceIn(0f, 1f),
            style = Stroke(width = (widthPx * 0.52f).coerceAtLeast(1.4f), cap = StrokeCap.Round, join = StrokeJoin.Round),
            colorFilter = tintOpaque
        )
    } else if (stroke.tool == DrawingPenTool.HIGHLIGHTER) {
        // Kesik (chisel) fosforlu kalem ucu: +38° eğimli kesik şerit, tek çizgide kendi üstüne koyulaşmaz
        val sampled = sampleSmoothStrokePoints(stroke.points, canvasSize, magnetPullTo, viewport)
        if (sampled.isEmpty()) return

        val chiselAngleRad = 0.66f // ~38°, sağa-aşağı (\) eğimli gerçek fosforlu kalem kesik ucu
        val uLen = widthPx * 0.36f
        val r = (widthPx * 0.14f).coerceAtLeast(1.1f)
        val u = Offset(cos(chiselAngleRad) * uLen, sin(chiselAngleRad) * uLen)

        var minX = Float.POSITIVE_INFINITY
        var minY = Float.POSITIVE_INFINITY
        var maxX = Float.NEGATIVE_INFINITY
        var maxY = Float.NEGATIVE_INFINITY
        sampled.forEach { p ->
            if (p.x < minX) minX = p.x
            if (p.y < minY) minY = p.y
            if (p.x > maxX) maxX = p.x
            if (p.y > maxY) maxY = p.y
        }
        val margin = widthPx + 4f
        val layerBounds = Rect(minX - margin, minY - margin, maxX + margin, maxY + margin)
        val highlighterAlpha = (effectiveAlpha * 0.48f).coerceIn(0.08f, 0.50f)
        val opaqueColor = baseColor.copy(alpha = 1f)
        val layerPaint = Paint().apply { alpha = highlighterAlpha }

        drawIntoCanvas { canvas ->
            canvas.saveLayer(layerBounds, layerPaint)
            try {
                if (sampled.size == 1) {
                    val p = sampled[0]
                    drawLine(
                        color = opaqueColor,
                        start = p - u,
                        end = p + u,
                        strokeWidth = r * 2f,
                        cap = StrokeCap.Round
                    )
                } else {
                    val plusPath = Path()
                    val minusPath = Path()
                    val ribbonPath = Path().apply { fillType = PathFillType.NonZero }

                    val first = sampled[0]
                    plusPath.moveTo(first.x + u.x, first.y + u.y)
                    minusPath.moveTo(first.x - u.x, first.y - u.y)

                    for (i in 0 until sampled.size - 1) {
                        val a = sampled[i]
                        val b = sampled[i + 1]
                        plusPath.lineTo(b.x + u.x, b.y + u.y)
                        minusPath.lineTo(b.x - u.x, b.y - u.y)
                        if (hypot(b.x - a.x, b.y - a.y) > 0.25f) {
                            val cross = (b.x - a.x) * u.y - (b.y - a.y) * u.x
                            if (cross >= 0f) {
                                ribbonPath.moveTo(a.x - u.x, a.y - u.y)
                                ribbonPath.lineTo(a.x + u.x, a.y + u.y)
                                ribbonPath.lineTo(b.x + u.x, b.y + u.y)
                                ribbonPath.lineTo(b.x - u.x, b.y - u.y)
                                ribbonPath.close()
                            } else {
                                ribbonPath.moveTo(a.x + u.x, a.y + u.y)
                                ribbonPath.lineTo(a.x - u.x, a.y - u.y)
                                ribbonPath.lineTo(b.x - u.x, b.y - u.y)
                                ribbonPath.lineTo(b.x + u.x, b.y + u.y)
                                ribbonPath.close()
                            }
                        }
                    }

                    val last = sampled.last()
                    drawPath(path = ribbonPath, color = opaqueColor, style = Fill)
                    drawPath(
                        path = plusPath,
                        color = opaqueColor,
                        style = Stroke(width = r * 2f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                    )
                    drawPath(
                        path = minusPath,
                        color = opaqueColor,
                        style = Stroke(width = r * 2f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                    )
                    drawLine(
                        color = opaqueColor,
                        start = first - u,
                        end = first + u,
                        strokeWidth = r * 2f,
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = opaqueColor,
                        start = last - u,
                        end = last + u,
                        strokeWidth = r * 2f,
                        cap = StrokeCap.Round
                    )
                }
            } finally {
                canvas.restore()
            }
        }
    } else if (stroke.tool == DrawingPenTool.FOUNTAIN) {
        // Dolma kalem: hız/dönüşe duyarlı değişken uç kalınlığı + başlangıç/bitişte mürekkep birikmesi, tek Path ile pürüzsüz dolgu
        val mapped = stroke.points.map { pt ->
            val px = viewport.mapX(pt.x) * canvasSize.width
            val py = viewport.mapY(pt.y) * canvasSize.height
            if (magnetPullTo != null) {
                Offset(px + (magnetPullTo.x - px) * 0.35f, py + (magnetPullTo.y - py) * 0.35f)
            } else {
                Offset(px, py)
            }
        }
        val baseRadius = (widthPx * 0.5f).coerceAtLeast(0.75f)
        val rawScales = FloatArray(mapped.size) { i ->
            if (mapped.size <= 2) {
                1.14f
            } else if (i == 0 || i == mapped.lastIndex) {
                1.16f
            } else {
                val d1 = hypot(mapped[i].x - mapped[i - 1].x, mapped[i].y - mapped[i - 1].y)
                val d2 = hypot(mapped[i + 1].x - mapped[i].x, mapped[i + 1].y - mapped[i].y)
                val avgStep = (d1 + d2) * 0.5f
                val fastT = ((avgStep - 4f) / 24f).coerceIn(0f, 1f)
                1.16f - 0.44f * fastT
            }
        }
        // İki geçişli yumuşatma ile pürüzsüz kalınlık geçişi
        val scales = rawScales.copyOf()
        if (scales.size >= 3) {
            repeat(2) {
                val prev = scales.copyOf()
                for (i in 1 until scales.lastIndex) {
                    scales[i] = prev[i - 1] * 0.25f + prev[i] * 0.50f + prev[i + 1] * 0.25f
                }
            }
        }

        val fountainPath = Path().apply { fillType = PathFillType.NonZero }
        if (mapped.size == 1) {
            val p = mapped[0]
            val r = baseRadius * scales[0]
            fountainPath.addOval(Rect(p.x - r, p.y - r, p.x + r, p.y + r), Path.Direction.Clockwise)
        } else {
            val sampledPts = ArrayList<Offset>(mapped.size * 4)
            val sampledRadii = ArrayList<Float>(mapped.size * 4)
            sampledPts.add(mapped[0])
            sampledRadii.add(baseRadius * scales[0])

            var prevAnchor = mapped[0]
            var prevR = baseRadius * scales[0]
            var prevCtrl = mapped[0]

            for (idx in 1 until mapped.size - 1) {
                val curr = mapped[idx]
                val mid = Offset((prevCtrl.x + curr.x) * 0.5f, (prevCtrl.y + curr.y) * 0.5f)
                val midR = baseRadius * ((scales[idx - 1] + scales[idx]) * 0.5f)
                val dist = hypot(mid.x - prevAnchor.x, mid.y - prevAnchor.y)
                val steps = (dist / 7f).roundToInt().coerceIn(2, 6)
                for (s in 1..steps) {
                    val t = s.toFloat() / steps
                    val omt = 1f - t
                    val x = omt * omt * prevAnchor.x + 2f * omt * t * prevCtrl.x + t * t * mid.x
                    val y = omt * omt * prevAnchor.y + 2f * omt * t * prevCtrl.y + t * t * mid.y
                    sampledPts.add(Offset(x, y))
                    sampledRadii.add(prevR + (midR - prevR) * t)
                }
                prevAnchor = mid
                prevR = midR
                prevCtrl = curr
            }

            val last = mapped.last()
            val lastR = baseRadius * scales.last()
            val endDist = hypot(last.x - prevAnchor.x, last.y - prevAnchor.y)
            val endSteps = (endDist / 7f).roundToInt().coerceIn(2, 6)
            for (s in 1..endSteps) {
                val t = s.toFloat() / endSteps
                val omt = 1f - t
                val x = omt * omt * prevAnchor.x + 2f * omt * t * prevCtrl.x + t * t * last.x
                val y = omt * omt * prevAnchor.y + 2f * omt * t * prevCtrl.y + t * t * last.y
                sampledPts.add(Offset(x, y))
                sampledRadii.add(prevR + (lastR - prevR) * t)
            }

            for (i in sampledPts.indices) {
                val p = sampledPts[i]
                val r = sampledRadii[i]
                fountainPath.addOval(Rect(p.x - r, p.y - r, p.x + r, p.y + r), Path.Direction.Clockwise)
            }
            for (i in 0 until sampledPts.size - 1) {
                val a = sampledPts[i]
                val b = sampledPts[i + 1]
                val rA = sampledRadii[i]
                val rB = sampledRadii[i + 1]
                val dx = b.x - a.x
                val dy = b.y - a.y
                val dist = hypot(dx, dy)
                if (dist > kotlin.math.abs(rB - rA) + 0.1f && dist > 0.25f) {
                    val ux = dx / dist
                    val uy = dy / dist
                    val sinBeta = ((rA - rB) / dist).coerceIn(-0.98f, 0.98f)
                    val cosBeta = kotlin.math.sqrt((1f - sinBeta * sinBeta).coerceAtLeast(0f))
                    val nxL = ux * sinBeta - uy * cosBeta
                    val nyL = uy * sinBeta + ux * cosBeta
                    val nxR = ux * sinBeta + uy * cosBeta
                    val nyR = uy * sinBeta - ux * cosBeta
                    val p0 = Offset(a.x + rA * nxL, a.y + rA * nyL)
                    val p1 = Offset(b.x + rB * nxL, b.y + rB * nyL)
                    val p2 = Offset(b.x + rB * nxR, b.y + rB * nyR)
                    val p3 = Offset(a.x + rA * nxR, a.y + rA * nyR)
                    val signedArea = (p1.x - p0.x) * (p2.y - p0.y) - (p1.y - p0.y) * (p2.x - p0.x)
                    if (signedArea >= 0f) {
                        fountainPath.moveTo(p0.x, p0.y)
                        fountainPath.lineTo(p1.x, p1.y)
                        fountainPath.lineTo(p2.x, p2.y)
                        fountainPath.lineTo(p3.x, p3.y)
                    } else {
                        fountainPath.moveTo(p3.x, p3.y)
                        fountainPath.lineTo(p2.x, p2.y)
                        fountainPath.lineTo(p1.x, p1.y)
                        fountainPath.lineTo(p0.x, p0.y)
                    }
                    fountainPath.close()
                }
            }
        }
        drawPath(
            path = fountainPath,
            color = baseColor.copy(alpha = effectiveAlpha),
            style = Fill
        )
    } else {
        val path = buildSmoothStrokePath(stroke.points, canvasSize, magnetPullTo, viewport)
        drawPath(
            path = path,
            color = baseColor.copy(alpha = effectiveAlpha),
            style = Stroke(
                width = widthPx,
                cap = StrokeCap.Round,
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

fun saveDrawingSceneToGallery(
    context: android.content.Context,
    scene: DrawingSceneSnapshot
): Boolean {
    return try {
        val width = 1080
        val aspect = scene.canvasAspectRatio.coerceIn(0.40f, 2.0f)
        val height = (width / aspect).roundToInt().coerceIn(720, 2200)

        val outBmp = android.graphics.Bitmap.createBitmap(width, height, android.graphics.Bitmap.Config.ARGB_8888)
        val outCanvas = android.graphics.Canvas(outBmp)
        outCanvas.drawColor(android.graphics.Color.WHITE)

        if (scene.showDotGrid) {
            val dotPaint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
                color = android.graphics.Color.parseColor("#E2E2E2")
                style = android.graphics.Paint.Style.FILL
            }
            val spacing = 22f * 3f
            var y = spacing * 0.6f
            while (y < height) {
                var x = spacing * 0.5f
                while (x < width) {
                    outCanvas.drawCircle(x, y, 2.1f, dotPaint)
                    x += spacing
                }
                y += spacing
            }
        }

        // Çizgileri ayrı şeffaf katmana çiz (ince silgi BlendMode.Clear beyazı bozmaz)
        val strokeBmp = android.graphics.Bitmap.createBitmap(width, height, android.graphics.Bitmap.Config.ARGB_8888)
        val imageBmp = strokeBmp.asImageBitmap()
        val uiCanvas = androidx.compose.ui.graphics.Canvas(imageBmp)
        val drawScope = androidx.compose.ui.graphics.drawscope.CanvasDrawScope()
        drawScope.draw(
            density = androidx.compose.ui.unit.Density(3f, 1f),
            layoutDirection = androidx.compose.ui.unit.LayoutDirection.Ltr,
            canvas = uiCanvas,
            size = Size(width.toFloat(), height.toFloat())
        ) {
            drawStrokesScene(scene.strokes, size)
        }
        outCanvas.drawBitmap(strokeBmp, 0f, 0f, null)

        scene.textBoxes.forEach { box ->
            val textPaint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
                color = runCatching { android.graphics.Color.parseColor(box.colorHex) }.getOrDefault(android.graphics.Color.DKGRAY)
                textSize = box.fontSizeSp * 3f
                isFakeBoldText = true
            }
            outCanvas.save()
            val tx = box.normX * width
            val ty = box.normY * height + textPaint.textSize
            outCanvas.rotate(box.rotationDeg, tx, ty)
            outCanvas.drawText(box.text, tx, ty, textPaint)
            outCanvas.restore()
        }

        val fileName = "cizim_${System.currentTimeMillis()}.png"
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
            val values = android.content.ContentValues().apply {
                put(android.provider.MediaStore.Images.Media.DISPLAY_NAME, fileName)
                put(android.provider.MediaStore.Images.Media.MIME_TYPE, "image/png")
                put(android.provider.MediaStore.Images.Media.RELATIVE_PATH, "${android.os.Environment.DIRECTORY_PICTURES}/Notlar")
                put(android.provider.MediaStore.Images.Media.IS_PENDING, 1)
            }
            val resolver = context.contentResolver
            val uri = resolver.insert(android.provider.MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                ?: return false
            resolver.openOutputStream(uri)?.use { stream ->
                outBmp.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, stream)
            }
            values.clear()
            values.put(android.provider.MediaStore.Images.Media.IS_PENDING, 0)
            resolver.update(uri, values, null, null)
            true
        } else {
            val dir = context.getExternalFilesDir(android.os.Environment.DIRECTORY_PICTURES) ?: context.filesDir
            if (!dir.exists()) dir.mkdirs()
            val file = java.io.File(dir, fileName)
            java.io.FileOutputStream(file).use { stream ->
                outBmp.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, stream)
            }
            true
        }
    } catch (_: Exception) {
        false
    }
}
