package com.example.ui.notes

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import com.example.data.preferences.AppPrefStore
import com.example.data.preferences.AppPreferencesManager
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

enum class NoteTextAlign(val key: String, val label: String) {
    LEFT("left", "Sola"),
    CENTER("center", "Orta"),
    RIGHT("right", "Sağa");

    companion object {
        fun fromKey(key: String?): NoteTextAlign = entries.firstOrNull { it.key == key } ?: LEFT
    }
}

enum class NoteListStyle(val key: String, val label: String) {
    NONE("none", "Normal"),
    BULLET("bullet", "Madde İmi"),
    NUMBERED("numbered", "Numaralı");

    companion object {
        fun fromKey(key: String?): NoteListStyle = entries.firstOrNull { it.key == key } ?: NONE
    }
}

enum class NoteHeadingBgShape(val key: String, val label: String) {
    GRADIENT("gradient", "Gradyan"),
    SOLID("solid", "Düz"),
    CAPSULE("capsule", "Kapsül"),
    UNDERLINE("underline", "Çizgi"),
    NONE("none", "Yok");

    companion object {
        fun fromKey(key: String?): NoteHeadingBgShape = entries.firstOrNull { it.key == key } ?: GRADIENT
    }
}

enum class NoteHeadingBgCorner(val key: String, val label: String, val radiusDp: Int) {
    SHARP("sharp", "Keskin", 0),
    SOFT("soft", "Yumuşak", 8),
    ROUND("round", "Oval", 20);

    companion object {
        fun fromKey(key: String?): NoteHeadingBgCorner = entries.firstOrNull { it.key == key } ?: SOFT
    }
}

enum class NoteHeadingBgStrength(val key: String, val label: String, val alpha: Float) {
    LIGHT("light", "Hafif", 0.10f),
    MEDIUM("medium", "Orta", 0.18f),
    STRONG("strong", "Belirgin", 0.28f);

    companion object {
        fun fromKey(key: String?): NoteHeadingBgStrength = entries.firstOrNull { it.key == key } ?: MEDIUM
    }
}

enum class NoteHeadingLineStyle(val key: String, val label: String) {
    SOLID("solid", "Düz"),
    TAPERED("tapered", "Sivrilen"),
    WAVE("wave", "Dalgalı"),
    DOUBLE("double", "Çift");

    companion object {
        fun fromKey(key: String?): NoteHeadingLineStyle = entries.firstOrNull { it.key == key } ?: SOLID
    }
}

enum class NoteHeadingWaveSide(val key: String, val label: String) {
    LEFT("left", "Sol"),
    RIGHT("right", "Sağ");

    companion object {
        fun fromKey(key: String?): NoteHeadingWaveSide = entries.firstOrNull { it.key == key } ?: RIGHT
    }
}

enum class NoteHeadingLineThickness(val key: String, val label: String, val strokeDp: Float) {
    THIN("thin", "İnce", 1.5f),
    MEDIUM("medium", "Orta", 2.5f),
    THICK("thick", "Kalın", 3.8f);

    companion object {
        fun fromKey(key: String?): NoteHeadingLineThickness = entries.firstOrNull { it.key == key } ?: MEDIUM
    }
}

enum class NoteSpanType(val key: String) {
    BOLD("b"),
    ITALIC("i"),
    UNDERLINE("u"),
    STRIKE("s"),
    COLOR("c"),
    HIGHLIGHT("h");

    companion object {
        fun fromKey(key: String?): NoteSpanType? = entries.firstOrNull { it.key == key }
    }
}

data class NoteSpanRange(
    val start: Int,
    val end: Int,
    val type: NoteSpanType,
    val colorHex: String? = null
) {
    fun toJson(): JSONObject = JSONObject().apply {
        put("s", start)
        put("e", end)
        put("t", type.key)
        if (!colorHex.isNullOrBlank()) put("c", colorHex)
    }

    companion object {
        fun fromJson(obj: JSONObject?): NoteSpanRange? {
            if (obj == null) return null
            val type = NoteSpanType.fromKey(obj.optString("t")) ?: return null
            val s = obj.optInt("s", -1)
            val e = obj.optInt("e", -1)
            if (s < 0 || e <= s) return null
            return NoteSpanRange(
                start = s,
                end = e,
                type = type,
                colorHex = obj.optString("c", "").takeIf { it.isNotBlank() }
            )
        }
    }
}

data class DrawingPointData(
    val x: Float,
    val y: Float
)

enum class DrawingPenTool(val key: String, val label: String) {
    PENCIL("pencil", "Kurşun"),
    BRUSH("brush", "Fırça"),
    HIGHLIGHTER("highlighter", "Fosforlu"),
    FOUNTAIN("fountain", "Dolma"),
    ERASER("eraser", "Silgi");

    companion object {
        fun fromKey(key: String?): DrawingPenTool = entries.firstOrNull { it.key == key } ?: PENCIL
    }
}

enum class EraserMode(val key: String, val label: String) {
    FINE_PIXEL("fine", "İnce Silgi"),
    MAGNETIC_OBJECT("magnetic", "Hızlı Mıknatıs");

    companion object {
        fun fromKey(key: String?): EraserMode = entries.firstOrNull { it.key == key } ?: MAGNETIC_OBJECT
    }
}

data class DrawingStrokeData(
    val id: String = UUID.randomUUID().toString(),
    val tool: DrawingPenTool,
    val colorHex: String,
    val strokeWidthDp: Float,
    val alpha: Float = 1f,
    val points: List<DrawingPointData>,
    val isEraserStroke: Boolean = false
) {
    fun toJson(): JSONObject = JSONObject().apply {
        put("id", id)
        put("tool", tool.key)
        put("color", colorHex)
        put("w", strokeWidthDp.toDouble())
        put("a", alpha.toDouble())
        put("eraser", isEraserStroke)
        val pts = JSONArray()
        points.forEach { pt ->
            pts.put(JSONObject().apply {
                put("x", pt.x.toDouble())
                put("y", pt.y.toDouble())
            })
        }
        put("pts", pts)
    }

    companion object {
        fun fromJson(obj: JSONObject?): DrawingStrokeData? {
            if (obj == null) return null
            val ptsArr = obj.optJSONArray("pts") ?: return null
            val pts = buildList {
                for (i in 0 until ptsArr.length()) {
                    val p = ptsArr.optJSONObject(i) ?: continue
                    add(DrawingPointData(p.optDouble("x", 0.0).toFloat(), p.optDouble("y", 0.0).toFloat()))
                }
            }
            if (pts.isEmpty()) return null
            return DrawingStrokeData(
                id = obj.optString("id", UUID.randomUUID().toString()),
                tool = DrawingPenTool.fromKey(obj.optString("tool")),
                colorHex = obj.optString("color", "#1E293B"),
                strokeWidthDp = obj.optDouble("w", 3.0).toFloat(),
                alpha = obj.optDouble("a", 1.0).toFloat(),
                points = pts,
                isEraserStroke = obj.optBoolean("eraser", false)
            )
        }
    }
}

data class DrawingTextBoxData(
    val id: String = UUID.randomUUID().toString(),
    val text: String,
    val normX: Float,
    val normY: Float,
    val colorHex: String = "#1E293B",
    val fontSizeSp: Float = 18f,
    val rotationDeg: Float = 0f
) {
    fun toJson(): JSONObject = JSONObject().apply {
        put("id", id)
        put("text", text)
        put("nx", normX.toDouble())
        put("ny", normY.toDouble())
        put("color", colorHex)
        put("fs", fontSizeSp.toDouble())
        put("rot", rotationDeg.toDouble())
    }

    companion object {
        fun fromJson(obj: JSONObject?): DrawingTextBoxData? {
            if (obj == null) return null
            return DrawingTextBoxData(
                id = obj.optString("id", UUID.randomUUID().toString()),
                text = obj.optString("text", ""),
                normX = obj.optDouble("nx", 0.25).toFloat(),
                normY = obj.optDouble("ny", 0.25).toFloat(),
                colorHex = obj.optString("color", "#1E293B"),
                fontSizeSp = obj.optDouble("fs", 18.0).toFloat(),
                rotationDeg = obj.optDouble("rot", 0.0).toFloat()
            )
        }
    }
}

data class DrawingImageItemData(
    val id: String = UUID.randomUUID().toString(),
    val uri: String,
    val normX: Float,
    val normY: Float,
    val widthRatio: Float = 0.45f
) {
    fun toJson(): JSONObject = JSONObject().apply {
        put("id", id)
        put("uri", uri)
        put("nx", normX.toDouble())
        put("ny", normY.toDouble())
        put("wr", widthRatio.toDouble())
    }

    companion object {
        fun fromJson(obj: JSONObject?): DrawingImageItemData? {
            if (obj == null) return null
            val uri = obj.optString("uri", "")
            if (uri.isBlank()) return null
            return DrawingImageItemData(
                id = obj.optString("id", UUID.randomUUID().toString()),
                uri = uri,
                normX = obj.optDouble("nx", 0.25).toFloat(),
                normY = obj.optDouble("ny", 0.25).toFloat(),
                widthRatio = obj.optDouble("wr", 0.45).toFloat()
            )
        }
    }
}

data class DrawingSceneSnapshot(
    val strokes: List<DrawingStrokeData> = emptyList(),
    val textBoxes: List<DrawingTextBoxData> = emptyList(),
    val images: List<DrawingImageItemData> = emptyList(),
    val showDotGrid: Boolean = false,
    val canvasAspectRatio: Float = 1.1f
) {
    val isEmpty: Boolean
        get() = strokes.none { !it.isEraserStroke } && textBoxes.isEmpty() && images.isEmpty()

    fun toJson(): JSONObject = JSONObject().apply {
        put("dots", showDotGrid)
        put("ar", canvasAspectRatio.toDouble())
        put("strokes", JSONArray().apply { strokes.forEach { put(it.toJson()) } })
        put("texts", JSONArray().apply { textBoxes.forEach { put(it.toJson()) } })
        put("images", JSONArray().apply { images.forEach { put(it.toJson()) } })
    }

    companion object {
        fun fromJson(obj: JSONObject?): DrawingSceneSnapshot {
            if (obj == null) return DrawingSceneSnapshot()
            val strokes = buildList {
                val arr = obj.optJSONArray("strokes")
                if (arr != null) {
                    for (i in 0 until arr.length()) {
                        DrawingStrokeData.fromJson(arr.optJSONObject(i))?.let(::add)
                    }
                }
            }
            val texts = buildList {
                val arr = obj.optJSONArray("texts")
                if (arr != null) {
                    for (i in 0 until arr.length()) {
                        DrawingTextBoxData.fromJson(arr.optJSONObject(i))?.let(::add)
                    }
                }
            }
            val imgs = buildList {
                val arr = obj.optJSONArray("images")
                if (arr != null) {
                    for (i in 0 until arr.length()) {
                        DrawingImageItemData.fromJson(arr.optJSONObject(i))?.let(::add)
                    }
                }
            }
            return DrawingSceneSnapshot(
                strokes = strokes,
                textBoxes = texts,
                images = imgs,
                showDotGrid = obj.optBoolean("dots", false),
                canvasAspectRatio = obj.optDouble("ar", 1.1).toFloat().coerceIn(0.35f, 2.2f)
            )
        }
    }
}

sealed interface NoteBlock {
    val id: String

    data class HeadingBlock(
        override val id: String = UUID.randomUUID().toString(),
        val text: String = "",
        val align: NoteTextAlign = NoteTextAlign.LEFT,
        val level: Int = 1,
        val accentColorHex: String? = null,
        val textColorHex: String? = null,
        val showBg: Boolean = true,
        val bgShape: NoteHeadingBgShape = NoteHeadingBgShape.GRADIENT,
        val showLeftBar: Boolean = true,
        val bgCorner: NoteHeadingBgCorner = NoteHeadingBgCorner.SOFT,
        val bgStrength: NoteHeadingBgStrength = NoteHeadingBgStrength.MEDIUM,
        val showLine: Boolean = false,
        val lineStyle: NoteHeadingLineStyle = NoteHeadingLineStyle.SOLID,
        val waveSide: NoteHeadingWaveSide = NoteHeadingWaveSide.RIGHT,
        val lineThickness: NoteHeadingLineThickness = NoteHeadingLineThickness.MEDIUM,
        val fontId: String? = null,
        val lineColorHex: String? = null
    ) : NoteBlock

    data class TextBlock(
        override val id: String = UUID.randomUUID().toString(),
        val text: String = "",
        val spans: List<NoteSpanRange> = emptyList(),
        val listStyle: NoteListStyle = NoteListStyle.NONE,
        val align: NoteTextAlign = NoteTextAlign.LEFT,
        val blockBold: Boolean = false,
        val blockItalic: Boolean = false,
        val blockUnderline: Boolean = false,
        val blockStrike: Boolean = false,
        val blockTextColorHex: String? = null,
        val blockHighlightHex: String? = null,
        val indentLevel: Int = 0,
        val isQuote: Boolean = false,
        val fontId: String? = null
    ) : NoteBlock

    data class DividerBlock(
        override val id: String = UUID.randomUUID().toString()
    ) : NoteBlock

    data class ChecklistBlock(
        override val id: String = UUID.randomUUID().toString(),
        val text: String = "",
        val isChecked: Boolean = false
    ) : NoteBlock

    data class VoiceBlock(
        override val id: String = UUID.randomUUID().toString(),
        val filePath: String,
        val durationSec: Long,
        val waveform: List<Float> = emptyList(),
        val createdAtMs: Long = System.currentTimeMillis()
    ) : NoteBlock

    data class ImageBlock(
        override val id: String = UUID.randomUUID().toString(),
        val uris: List<String>,
        val caption: String = ""
    ) : NoteBlock

    data class DrawingBlock(
        override val id: String = UUID.randomUUID().toString(),
        val scene: DrawingSceneSnapshot,
        val caption: String = "",
        val widthFraction: Float = 1.0f
    ) : NoteBlock
}

data class NotesDocument(
    val title: String = "",
    val updatedAtMs: Long = System.currentTimeMillis(),
    val blocks: List<NoteBlock> = listOf(NoteBlock.TextBlock())
) {
    fun characterCount(): Int = blocks.sumOf { block ->
        when (block) {
            is NoteBlock.HeadingBlock -> block.text.length
            is NoteBlock.TextBlock -> block.text.length
            is NoteBlock.ChecklistBlock -> block.text.length
            is NoteBlock.ImageBlock -> block.caption.length
            is NoteBlock.DrawingBlock -> block.caption.length
            is NoteBlock.VoiceBlock, is NoteBlock.DividerBlock -> 0
        }
    }

    fun toLegacyUserNoteSummary(): String = blocks.mapNotNull { block ->
        when (block) {
            is NoteBlock.HeadingBlock -> block.text.trim().takeIf { it.isNotEmpty() }
            is NoteBlock.TextBlock -> block.text.trim().takeIf { it.isNotEmpty() }
            is NoteBlock.ChecklistBlock -> block.text.trim().takeIf { it.isNotEmpty() }?.let {
                val mark = if (block.isChecked) "[✓]" else "[ ]"
                "$mark $it"
            }
            is NoteBlock.ImageBlock -> block.caption.trim().takeIf { it.isNotEmpty() }
            is NoteBlock.VoiceBlock, is NoteBlock.DrawingBlock, is NoteBlock.DividerBlock -> null
        }
    }.joinToString("\n\n")

    fun allEmbeddedImageUris(): List<String> = blocks.flatMap { block ->
        when (block) {
            is NoteBlock.ImageBlock -> block.uris
            is NoteBlock.DrawingBlock -> block.scene.images.map { it.uri }
            else -> emptyList()
        }
    }.distinct()

    fun formattedDateMeta(): String {
        val formatter = SimpleDateFormat("d MMMM H:mm", Locale("tr", "TR"))
        return "${formatter.format(Date(updatedAtMs))}  |  ${characterCount()} karakter"
    }
}

object NotesDocumentStore {
    private const val KEY_PREFIX = "xiaomi_notes_doc_v1_"

    var externalChangeVersion by mutableIntStateOf(0)
        private set

    private val voiceCountByKey = mutableMapOf<String, Int>()
    private val voicePathsByKey = mutableMapOf<String, Set<String>>()

    fun voiceBlockCountForKey(zikirKey: String): Int = voiceCountByKey[zikirKey] ?: 0

    fun voiceBlockPathsForKey(zikirKey: String): Set<String> = voicePathsByKey[zikirKey].orEmpty()

    private fun updateVoiceCache(zikirKey: String, doc: NotesDocument) {
        val voicePaths = doc.blocks.filterIsInstance<NoteBlock.VoiceBlock>().map { it.filePath }
        voiceCountByKey[zikirKey] = voicePaths.size
        voicePathsByKey[zikirKey] = voicePaths.toSet()
    }

    fun load(
        context: Context,
        zikirKey: String,
        legacyTitle: String,
        legacyUserNote: String,
        legacyImages: List<String>
    ): NotesDocument {
        val raw = AppPreferencesManager.getString(context, "$KEY_PREFIX$zikirKey", null)
        if (!raw.isNullOrBlank()) {
            parseJson(raw)?.let { parsed ->
                val resolvedTitle = parsed.title.ifBlank { legacyTitle }
                val normalized = if (parsed.blocks.isEmpty()) {
                    parsed.copy(title = resolvedTitle, blocks = listOf(NoteBlock.TextBlock()))
                } else {
                    parsed.copy(title = resolvedTitle)
                }
                updateVoiceCache(zikirKey, normalized)
                return normalized
            }
        }
        val initialBlocks = mutableListOf<NoteBlock>()
        if (legacyUserNote.isNotBlank()) {
            legacyUserNote.split(Regex("""\n{2,}""")).forEach { part ->
                val trimmed = part.trim()
                if (trimmed.isNotEmpty()) {
                    if (trimmed.startsWith("[✓] ") || trimmed.startsWith("[ ] ")) {
                        initialBlocks.add(
                            NoteBlock.ChecklistBlock(
                                text = trimmed.drop(4),
                                isChecked = trimmed.startsWith("[✓] ")
                            )
                        )
                    } else {
                        initialBlocks.add(NoteBlock.TextBlock(text = trimmed))
                    }
                }
            }
        }
        if (legacyImages.isNotEmpty()) {
            initialBlocks.add(NoteBlock.ImageBlock(uris = legacyImages))
        }
        if (initialBlocks.isEmpty()) {
            initialBlocks.add(NoteBlock.TextBlock(text = ""))
        }
        val fallback = NotesDocument(
            title = legacyTitle,
            updatedAtMs = System.currentTimeMillis(),
            blocks = initialBlocks
        )
        updateVoiceCache(zikirKey, fallback)
        return fallback
    }

    fun save(context: Context, zikirKey: String, document: NotesDocument) {
        updateVoiceCache(zikirKey, document)
        val json = toJson(document)
        AppPreferencesManager.putString(context, "$KEY_PREFIX$zikirKey", json, AppPrefStore.MAIN)
    }

    fun appendVoiceBlock(
        context: Context,
        zikirKey: String,
        voiceBlock: NoteBlock.VoiceBlock
    ) {
        val current = load(
            context = context,
            zikirKey = zikirKey,
            legacyTitle = "",
            legacyUserNote = "",
            legacyImages = emptyList()
        )
        val updatedBlocks = current.blocks.toMutableList().apply {
            add(voiceBlock)
        }
        save(
            context = context,
            zikirKey = zikirKey,
            document = current.copy(
                updatedAtMs = System.currentTimeMillis(),
                blocks = updatedBlocks
            )
        )
        externalChangeVersion++
    }

    fun toJson(document: NotesDocument): String {
        val root = JSONObject()
        root.put("title", document.title)
        root.put("updatedAtMs", document.updatedAtMs)
        val arr = JSONArray()
        document.blocks.forEach { block ->
            val obj = JSONObject()
            obj.put("id", block.id)
            when (block) {
                is NoteBlock.HeadingBlock -> {
                    obj.put("kind", "heading")
                    obj.put("text", block.text)
                    obj.put("align", block.align.key)
                    if (block.level != 1) obj.put("lvl", block.level.coerceIn(1, 3))
                    if (!block.accentColorHex.isNullOrBlank()) obj.put("ac", block.accentColorHex)
                    if (!block.textColorHex.isNullOrBlank()) obj.put("tc", block.textColorHex)
                    if (!block.showBg) obj.put("sbg", false)
                    if (block.bgShape != NoteHeadingBgShape.GRADIENT) obj.put("bgs", block.bgShape.key)
                    if (!block.showLeftBar) obj.put("lb", false)
                    if (block.bgCorner != NoteHeadingBgCorner.SOFT) obj.put("bgc", block.bgCorner.key)
                    if (block.bgStrength != NoteHeadingBgStrength.MEDIUM) obj.put("bgt", block.bgStrength.key)
                    if (block.showLine) obj.put("sln", true)
                    if (block.lineStyle != NoteHeadingLineStyle.SOLID) obj.put("lns", block.lineStyle.key)
                    if (block.waveSide != NoteHeadingWaveSide.RIGHT) obj.put("lws", block.waveSide.key)
                    if (block.lineThickness != NoteHeadingLineThickness.MEDIUM) obj.put("lnt", block.lineThickness.key)
                    if (!block.fontId.isNullOrBlank()) obj.put("fid", block.fontId)
                    if (!block.lineColorHex.isNullOrBlank()) obj.put("lc", block.lineColorHex)
                }
                is NoteBlock.TextBlock -> {
                    obj.put("kind", "text")
                    obj.put("text", block.text)
                    obj.put("list", block.listStyle.key)
                    obj.put("align", block.align.key)
                    obj.put("bb", block.blockBold)
                    obj.put("bi", block.blockItalic)
                    obj.put("bu", block.blockUnderline)
                    obj.put("bs", block.blockStrike)
                    if (!block.blockTextColorHex.isNullOrBlank()) obj.put("bc", block.blockTextColorHex)
                    if (!block.blockHighlightHex.isNullOrBlank()) obj.put("bh", block.blockHighlightHex)
                    if (block.indentLevel > 0) obj.put("ind", block.indentLevel.coerceIn(0, 4))
                    if (block.isQuote) obj.put("qt", true)
                    if (!block.fontId.isNullOrBlank()) obj.put("fid", block.fontId)
                    val spansArr = JSONArray()
                    block.spans.forEach { spansArr.put(it.toJson()) }
                    obj.put("spans", spansArr)
                }
                is NoteBlock.DividerBlock -> {
                    obj.put("kind", "divider")
                }
                is NoteBlock.ChecklistBlock -> {
                    obj.put("kind", "check")
                    obj.put("text", block.text)
                    obj.put("checked", block.isChecked)
                }
                is NoteBlock.VoiceBlock -> {
                    obj.put("kind", "voice")
                    obj.put("path", block.filePath)
                    obj.put("dur", block.durationSec)
                    obj.put("ts", block.createdAtMs)
                    val waveArr = JSONArray()
                    block.waveform.forEach { waveArr.put(it.toDouble()) }
                    obj.put("wave", waveArr)
                }
                is NoteBlock.ImageBlock -> {
                    obj.put("kind", "image")
                    obj.put("caption", block.caption)
                    val urisArr = JSONArray()
                    block.uris.forEach { urisArr.put(it) }
                    obj.put("uris", urisArr)
                }
                is NoteBlock.DrawingBlock -> {
                    obj.put("kind", "drawing")
                    obj.put("scene", block.scene.toJson())
                    if (block.caption.isNotEmpty()) obj.put("caption", block.caption)
                    if (block.widthFraction < 0.99f) obj.put("wf", block.widthFraction.toDouble())
                }
            }
            arr.put(obj)
        }
        root.put("blocks", arr)
        return root.toString()
    }

    fun parseJson(raw: String): NotesDocument? {
        return try {
            val root = JSONObject(raw)
            val title = root.optString("title", "")
            val updatedAtMs = root.optLong("updatedAtMs", System.currentTimeMillis())
            val arr = root.optJSONArray("blocks") ?: JSONArray()
            val blocks = buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val id = obj.optString("id", UUID.randomUUID().toString())
                    when (obj.optString("kind")) {
                        "heading" -> {
                            val rawBgShape = NoteHeadingBgShape.fromKey(obj.optString("bgs"))
                            val legacyUnderline = rawBgShape == NoteHeadingBgShape.UNDERLINE && !obj.has("sln")
                            val legacyNone = rawBgShape == NoteHeadingBgShape.NONE && !obj.has("sbg")
                            val normalizedShape = if (rawBgShape == NoteHeadingBgShape.UNDERLINE || rawBgShape == NoteHeadingBgShape.NONE) {
                                NoteHeadingBgShape.GRADIENT
                            } else rawBgShape
                            add(
                                NoteBlock.HeadingBlock(
                                    id = id,
                                    text = obj.optString("text", ""),
                                    align = NoteTextAlign.fromKey(obj.optString("align")),
                                    level = obj.optInt("lvl", 1).coerceIn(1, 3),
                                    accentColorHex = obj.optString("ac", "").takeIf { it.isNotBlank() },
                                    textColorHex = obj.optString("tc", "").takeIf { it.isNotBlank() },
                                    showBg = if (legacyUnderline || legacyNone) false else obj.optBoolean("sbg", true),
                                    bgShape = normalizedShape,
                                    showLeftBar = obj.optBoolean("lb", true),
                                    bgCorner = NoteHeadingBgCorner.fromKey(obj.optString("bgc")),
                                    bgStrength = NoteHeadingBgStrength.fromKey(obj.optString("bgt")),
                                    showLine = if (legacyUnderline) true else obj.optBoolean("sln", false),
                                    lineStyle = NoteHeadingLineStyle.fromKey(obj.optString("lns")),
                                    waveSide = NoteHeadingWaveSide.fromKey(obj.optString("lws")),
                                    lineThickness = NoteHeadingLineThickness.fromKey(obj.optString("lnt")),
                                    fontId = obj.optString("fid", "").takeIf { it.isNotBlank() },
                                    lineColorHex = obj.optString("lc", "").takeIf { it.isNotBlank() }
                                )
                            )
                        }
                        "text" -> {
                            val spansArr = obj.optJSONArray("spans")
                            val spans = buildList {
                                if (spansArr != null) {
                                    for (sIdx in 0 until spansArr.length()) {
                                        NoteSpanRange.fromJson(spansArr.optJSONObject(sIdx))?.let(::add)
                                    }
                                }
                            }
                            add(
                                NoteBlock.TextBlock(
                                    id = id,
                                    text = obj.optString("text", ""),
                                    spans = spans,
                                    listStyle = NoteListStyle.fromKey(obj.optString("list")),
                                    align = NoteTextAlign.fromKey(obj.optString("align")),
                                    blockBold = obj.optBoolean("bb", false),
                                    blockItalic = obj.optBoolean("bi", false),
                                    blockUnderline = obj.optBoolean("bu", false),
                                    blockStrike = obj.optBoolean("bs", false),
                                    blockTextColorHex = obj.optString("bc", "").takeIf { it.isNotBlank() },
                                    blockHighlightHex = obj.optString("bh", "").takeIf { it.isNotBlank() },
                                    indentLevel = obj.optInt("ind", 0).coerceIn(0, 4),
                                    isQuote = obj.optBoolean("qt", false),
                                    fontId = obj.optString("fid", "").takeIf { it.isNotBlank() }
                                )
                            )
                        }
                        "divider" -> add(NoteBlock.DividerBlock(id = id))
                        "check" -> add(
                            NoteBlock.ChecklistBlock(
                                id = id,
                                text = obj.optString("text", ""),
                                isChecked = obj.optBoolean("checked", false)
                            )
                        )
                        "voice" -> {
                            val path = obj.optString("path", "")
                            if (path.isNotBlank()) {
                                val waveArr = obj.optJSONArray("wave")
                                val wave = buildList {
                                    if (waveArr != null) {
                                        for (wIdx in 0 until waveArr.length()) {
                                            add(waveArr.optDouble(wIdx, 0.2).toFloat().coerceIn(0.06f, 1f))
                                        }
                                    }
                                }
                                add(
                                    NoteBlock.VoiceBlock(
                                        id = id,
                                        filePath = path,
                                        durationSec = obj.optLong("dur", 1L).coerceAtLeast(1L),
                                        waveform = wave,
                                        createdAtMs = obj.optLong("ts", System.currentTimeMillis())
                                    )
                                )
                            }
                        }
                        "image" -> {
                            val urisArr = obj.optJSONArray("uris")
                            val uris = buildList {
                                if (urisArr != null) {
                                    for (uIdx in 0 until urisArr.length()) {
                                        val u = urisArr.optString(uIdx, "")
                                        if (u.isNotBlank()) add(u)
                                    }
                                }
                            }
                            if (uris.isNotEmpty()) {
                                add(
                                    NoteBlock.ImageBlock(
                                        id = id,
                                        uris = uris,
                                        caption = obj.optString("caption", "")
                                    )
                                )
                            }
                        }
                        "drawing" -> {
                            val sceneObj = obj.optJSONObject("scene")
                            add(
                                NoteBlock.DrawingBlock(
                                    id = id,
                                    scene = DrawingSceneSnapshot.fromJson(sceneObj),
                                    caption = obj.optString("caption", ""),
                                    widthFraction = obj.optDouble("wf", 1.0).toFloat().coerceIn(0.45f, 1.0f)
                                )
                            )
                        }
                    }
                }
            }
            NotesDocument(
                title = title,
                updatedAtMs = updatedAtMs,
                blocks = blocks.ifEmpty { listOf(NoteBlock.TextBlock()) }
            )
        } catch (_: Exception) {
            null
        }
    }
}

enum class NotesToolKind(val key: String, val label: String) {
    VOICE("voice", "Ses Kaydı"),
    IMAGE("image", "Görsel & Kapak"),
    DRAWING("drawing", "Çizim"),
    CHECKLIST("checklist", "Liste"),
    TEXT_FORMAT("format", "Biçim"),
    ADD_HEADING("heading", "Başlık Ekle"),
    ADD_NOTE("note", "Not Ekle");

    companion object {
        val toolbarTools: List<NotesToolKind> = listOf(
            VOICE, IMAGE, DRAWING, CHECKLIST, TEXT_FORMAT
        )
    }
}

object ActiveNotesToolsController {
    var activeZikirKey by mutableStateOf<String?>(null)
        private set
    var isNotesOpen by mutableStateOf(false)
        private set
    var isToolsFlyoutOpen by mutableStateOf(false)
    var isRecordingAudio by mutableStateOf(false)
    var isFormatBarOpen by mutableStateOf(false)
    var pendingToolRequest by mutableStateOf<NotesToolKind?>(null)
    var pendingRequestNonce by mutableIntStateOf(0)

    private var onTriggerToolCallback: ((NotesToolKind) -> Unit)? = null
    var formatPanelContent by mutableStateOf<(@androidx.compose.runtime.Composable androidx.compose.foundation.layout.BoxScope.() -> Unit)?>(null)
        private set

    fun attach(
        zikirKey: String,
        onTriggerTool: (NotesToolKind) -> Unit
    ) {
        activeZikirKey = zikirKey
        isNotesOpen = true
        onTriggerToolCallback = onTriggerTool
    }

    fun updateStates(isRecording: Boolean, isFormatting: Boolean) {
        isRecordingAudio = isRecording
        isFormatBarOpen = isFormatting
    }

    fun updateFormatPanelContent(content: (@androidx.compose.runtime.Composable androidx.compose.foundation.layout.BoxScope.() -> Unit)?) {
        formatPanelContent = content
    }

    fun detach(zikirKey: String) {
        if (activeZikirKey == zikirKey) {
            activeZikirKey = null
            isNotesOpen = false
            isToolsFlyoutOpen = false
            isRecordingAudio = false
            isFormatBarOpen = false
            formatPanelContent = null
            onTriggerToolCallback = null
        }
    }

    fun toggleFlyout() {
        if (!isNotesOpen) return
        isToolsFlyoutOpen = !isToolsFlyoutOpen
    }

    fun triggerTool(kind: NotesToolKind) {
        val callback = onTriggerToolCallback
        if (isNotesOpen && callback != null) {
            isToolsFlyoutOpen = false
            callback(kind)
        } else {
            pendingToolRequest = kind
            pendingRequestNonce++
        }
    }

    fun consumePendingTool(): NotesToolKind? {
        val pending = pendingToolRequest
        pendingToolRequest = null
        return pending
    }
}

internal fun parseHexColorOrDefault(hex: String?, fallback: Color): Color {
    if (hex.isNullOrBlank()) return fallback
    return try {
        Color(android.graphics.Color.parseColor(hex))
    } catch (_: Exception) {
        fallback
    }
}
