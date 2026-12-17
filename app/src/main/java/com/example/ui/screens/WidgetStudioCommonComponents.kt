package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.BorderGlowSelectorRow
import com.example.ui.components.SnapSlider
import com.example.ui.theme.OnSurfaceLight
import com.example.ui.theme.PureWhite
import com.example.ui.theme.StudioColorPickerPanel
import com.example.ui.theme.StudioPalettes
import com.example.util.BorderGlowStyle
import com.example.widget.ClockWidgetPreferencesManager
import kotlin.math.abs
import kotlin.math.roundToInt

enum class StudioWidgetTarget(val id: String, val label: String) {
    SAAT("saat", "Saat"),
    MILADI_TAKVIM("miladi_takvim", "Miladi Takvim")
}

enum class WidgetStudioTab(val id: String, val label: String) {
    MOD("mod", "Mod"),
    SEKIL("sekil", "Şekil"),
    BOYUT("boyut", "Boyut"),
    GORUNUM("gorunum", "Görünüm"),
    RENK("renk", "Renk")
}

data class WidgetColorPreset(
    val id: String,
    val label: String,
    val bgHex: String,
    val bgAlpha: Float,
    val textHex: String,
    val accentHex: String,
    val borderWidth: Float,
    val borderHex: String
)

@Composable
internal fun WidgetGroupCard(
    primaryColor: Color,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        content = content
    )
}

@Composable
internal fun WidgetOptionChip(
    label: String,
    isSelected: Boolean,
    primaryColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(6.dp)
    Box(
        modifier = modifier
            .defaultMinSize(minWidth = 72.dp)
            .clip(shape)
            .background(if (isSelected) primaryColor else PureWhite)
            .border(
                border = BorderStroke(1.dp, if (isSelected) primaryColor else Color(0xFFE2E8F0)),
                shape = shape
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(color = if (isSelected) Color.White else primaryColor),
                onClick = onClick
            )
            .padding(horizontal = 14.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = TextStyle(
                fontFamily = FontFamily.Default,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = if (isSelected) Color.White else OnSurfaceLight
            )
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun WidgetShapeSection(
    primaryColor: Color,
    cornerRadiusDp: Float,
    onCornerRadiusChange: (Float) -> Unit,
    widgetHeightDp: Float,
    heightRange: ClosedFloatingPointRange<Float>,
    heightSnap: Float,
    onHeightChange: (Float) -> Unit,
    widgetWidthFraction: Float,
    onWidthFractionChange: (Float) -> Unit,
    borderWidthDp: Float,
    onBorderWidthChange: (Float) -> Unit,
    borderGlowStyleId: String,
    onGlowStyleChange: (BorderGlowStyle) -> Unit,
    testTagPrefix: String
) {
    WidgetGroupCard(
        primaryColor = primaryColor,
        modifier = Modifier.testTag("${testTagPrefix}_shape_card")
    ) {
        Text(
            text = "Şekil & Çerçeve",
            style = TextStyle(
                fontFamily = FontFamily.Default,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = OnSurfaceLight
            ),
            modifier = Modifier.testTag("subheading_${testTagPrefix}_shape")
        )

        SliderValueRow(
            label = "Köşe Yuvarlaklığı:",
            valueText = "${cornerRadiusDp.roundToInt()} dp",
            primaryColor = primaryColor
        )
        SnapSlider(
            value = cornerRadiusDp,
            onValueChange = onCornerRadiusChange,
            valueRange = 0f..36f,
            snapPoint = 22f,
            thumbColor = primaryColor,
            activeTrackColor = primaryColor,
            modifier = Modifier
                .height(24.dp)
                .testTag("${testTagPrefix}_corner_slider")
        )

        val cornerPresets = listOf(
            0f to "Kare",
            12f to "Hafif",
            22f to "Yuvarlak",
            36f to "Kapsül"
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            cornerPresets.forEach { (presetRadius, label) ->
                val isSelected = abs(cornerRadiusDp - presetRadius) < 1.5f
                val chipShape = RoundedCornerShape(6.dp)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(chipShape)
                        .background(if (isSelected) primaryColor else PureWhite)
                        .border(
                            border = BorderStroke(1.dp, if (isSelected) primaryColor else Color(0xFFE2E8F0)),
                            shape = chipShape
                        )
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = ripple(color = if (isSelected) Color.White else primaryColor),
                            onClick = { onCornerRadiusChange(presetRadius) }
                        )
                        .padding(horizontal = 6.dp, vertical = 10.dp)
                        .testTag("${testTagPrefix}_corner_preset_${presetRadius.toInt()}"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = TextStyle(
                            fontFamily = FontFamily.Default,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) Color.White else OnSurfaceLight
                        )
                    )
                }
            }
        }

        SliderValueRow(
            label = "Widget Yüksekliği:",
            valueText = "${widgetHeightDp.roundToInt()} dp",
            primaryColor = primaryColor
        )
        SnapSlider(
            value = widgetHeightDp,
            onValueChange = onHeightChange,
            valueRange = heightRange,
            snapPoint = heightSnap,
            thumbColor = primaryColor,
            activeTrackColor = primaryColor,
            modifier = Modifier
                .height(24.dp)
                .testTag("${testTagPrefix}_height_slider")
        )

        SliderValueRow(
            label = "Widget Genişliği:",
            valueText = "%${(widgetWidthFraction * 100f).roundToInt()}",
            primaryColor = primaryColor
        )
        SnapSlider(
            value = widgetWidthFraction,
            onValueChange = onWidthFractionChange,
            valueRange = 0.60f..1.0f,
            snapPoint = 0.96f,
            thumbColor = primaryColor,
            activeTrackColor = primaryColor,
            modifier = Modifier
                .height(24.dp)
                .testTag("${testTagPrefix}_width_slider")
        )

        HorizontalDivider(color = primaryColor.copy(alpha = 0.10f), thickness = 1.dp)

        Text(
            text = "Dış Çerçeve",
            style = TextStyle(
                fontFamily = FontFamily.Default,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = OnSurfaceLight
            )
        )
        val borderWidths = listOf(0f to "Yok", 1f to "İnce", 2f to "Orta")
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            borderWidths.forEach { (bw, label) ->
                WidgetOptionChip(
                    label = label,
                    isSelected = abs(borderWidthDp - bw) < 0.2f,
                    primaryColor = primaryColor,
                    onClick = { onBorderWidthChange(bw) },
                    modifier = Modifier.testTag("${testTagPrefix}_border_${bw.toInt()}")
                )
            }
        }

        HorizontalDivider(color = primaryColor.copy(alpha = 0.10f), thickness = 1.dp)

        Text(
            text = "Çerçeve Parlaması",
            style = TextStyle(
                fontFamily = FontFamily.Default,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = OnSurfaceLight
            )
        )
        BorderGlowSelectorRow(
            selectedStyle = BorderGlowStyle.fromId(borderGlowStyleId),
            themeColor = primaryColor,
            onSelect = onGlowStyleChange,
            testTagPrefix = testTagPrefix,
            compact = false
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun WidgetSizeSection(
    primaryColor: Color,
    sizePresetId: String,
    scaleFactor: Float,
    onSelectPreset: (id: String, scale: Float, height: Float, width: Float) -> Unit,
    onScaleChange: (Float) -> Unit,
    testTagPrefix: String
) {
    WidgetGroupCard(
        primaryColor = primaryColor,
        modifier = Modifier.testTag("${testTagPrefix}_size_card")
    ) {
        Text(
            text = "Widget Büyüklüğü",
            style = TextStyle(
                fontFamily = FontFamily.Default,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = OnSurfaceLight
            ),
            modifier = Modifier.testTag("subheading_${testTagPrefix}_size")
        )

        val sizeOptions = listOf(
            Triple("kucuk", "Küçük", 0.85f),
            Triple("orta", "Orta", 1.0f),
            Triple("buyuk", "Büyük", 1.15f)
        )
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            sizeOptions.forEach { (id, label, scaleVal) ->
                val presetHeight = when (id) {
                    "kucuk" -> 136f
                    "buyuk" -> 196f
                    else -> 166f
                }
                val presetWidth = when (id) {
                    "kucuk" -> 0.86f
                    "buyuk" -> 1.0f
                    else -> 0.96f
                }
                WidgetOptionChip(
                    label = label,
                    isSelected = sizePresetId == id,
                    primaryColor = primaryColor,
                    onClick = { onSelectPreset(id, scaleVal, presetHeight, presetWidth) },
                    modifier = Modifier.testTag("${testTagPrefix}_size_$id")
                )
            }
        }

        SliderValueRow(
            label = "İçerik Ölçeği:",
            valueText = "%${(scaleFactor * 100f).roundToInt()}",
            primaryColor = primaryColor
        )
        SnapSlider(
            value = scaleFactor,
            onValueChange = onScaleChange,
            valueRange = 0.75f..1.25f,
            snapPoint = 1.0f,
            thumbColor = primaryColor,
            activeTrackColor = primaryColor,
            modifier = Modifier
                .height(24.dp)
                .testTag("${testTagPrefix}_scale_slider")
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun WidgetColorSection(
    primaryColor: Color,
    accentLabel: String,
    bgColorHex: String,
    bgAlpha: Float,
    textColorHex: String,
    accentColorHex: String,
    borderColorHex: String,
    onApplyColor: (targetId: String, picked: Color) -> Unit,
    onBgAlphaChange: (Float) -> Unit,
    onApplyPreset: (WidgetColorPreset) -> Unit,
    testTagPrefix: String
) {
    var selectedColorTarget by remember(testTagPrefix) { mutableStateOf("bg") }
    val primaryHex = remember(primaryColor) { ClockWidgetPreferencesManager.toHex(primaryColor) }

    WidgetGroupCard(
        primaryColor = primaryColor,
        modifier = Modifier.testTag("${testTagPrefix}_colors_card")
    ) {
        Text(
            text = "Renk Ayarları",
            style = TextStyle(
                fontFamily = FontFamily.Default,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = OnSurfaceLight
            ),
            modifier = Modifier.testTag("subheading_${testTagPrefix}_colors")
        )

        val colorTargets = listOf(
            "bg" to "Arka Plan",
            "text" to "Yazı",
            "accent" to accentLabel,
            "border" to "Çerçeve"
        )
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            colorTargets.forEach { (targetId, label) ->
                WidgetOptionChip(
                    label = label,
                    isSelected = selectedColorTarget == targetId,
                    primaryColor = primaryColor,
                    onClick = { selectedColorTarget = targetId },
                    modifier = Modifier.testTag("${testTagPrefix}_color_target_$targetId")
                )
            }
        }

        HorizontalDivider(color = primaryColor.copy(alpha = 0.10f), thickness = 1.dp)

        Text(
            text = "Renk Paletleri",
            style = TextStyle(
                fontFamily = FontFamily.Default,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = OnSurfaceLight
            )
        )

        val activeHex = when (selectedColorTarget) {
            "text" -> textColorHex
            "accent" -> accentColorHex
            "border" -> borderColorHex
            else -> bgColorHex
        }

        val activeSelectedColor: Color = if (selectedColorTarget == "bg" && bgAlpha < 0.9f) {
            StudioPalettes.glassColors.firstOrNull { col ->
                abs(col.alpha - bgAlpha) < 0.04f
            } ?: ClockWidgetPreferencesManager.parseColorSafe(activeHex, Color.Black)
        } else {
            ClockWidgetPreferencesManager.parseColorSafe(activeHex, Color.Black)
        }

        StudioColorPickerPanel(
            selectedColor = activeSelectedColor,
            onColorSelected = { col -> onApplyColor(selectedColorTarget, col) },
            themeColor = primaryColor,
            palettes = if (selectedColorTarget == "bg") StudioPalettes.widgetBgPalettes else StudioPalettes.allPalettes,
            showPaletteName = true,
            showHexAndRgbInputs = true,
            includeTransparentOptions = selectedColorTarget == "bg"
        )

        SliderValueRow(
            label = "Arka Plan Opaklığı:",
            valueText = "%${(bgAlpha * 100f).roundToInt()}",
            primaryColor = primaryColor
        )
        SnapSlider(
            value = bgAlpha,
            onValueChange = onBgAlphaChange,
            valueRange = 0f..1f,
            snapPoint = 0.5f,
            thumbColor = primaryColor,
            activeTrackColor = primaryColor,
            modifier = Modifier
                .height(24.dp)
                .testTag("${testTagPrefix}_opacity_slider")
        )

        HorizontalDivider(color = primaryColor.copy(alpha = 0.10f), thickness = 1.dp)

        Text(
            text = "Hazır Temalar",
            style = TextStyle(
                fontFamily = FontFamily.Default,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = OnSurfaceLight
            )
        )

        val presets = remember(primaryHex) {
            listOf(
                WidgetColorPreset("dark", "Koyu", "#18191B", 1f, "#FFFFFF", "#FF6B35", 0f, "#FFFFFF"),
                WidgetColorPreset("theme", "Tema", primaryHex, 1f, "#FFFFFF", "#FDE68A", 0f, "#FFFFFF"),
                WidgetColorPreset("light", "Açık", "#FFFFFF", 1f, "#0F172A", primaryHex, 1f, "#E2E8F0"),
                WidgetColorPreset("navy", "Gece", "#0A192F", 1f, "#F8FAFC", "#FF6B35", 1f, "#1E3A5F"),
                WidgetColorPreset("emerald", "Zümrüt", "#064E3B", 1f, "#ECFDF5", "#D4AF37", 1f, "#10B981"),
                WidgetColorPreset("glass", "Cam", "#0F172A", 0.55f, "#FFFFFF", "#FF6B35", 1f, "#FFFFFF")
            )
        }
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            presets.forEach { preset ->
                val isPresetActive = bgColorHex.equals(preset.bgHex, ignoreCase = true) &&
                    abs(bgAlpha - preset.bgAlpha) < 0.05f &&
                    textColorHex.equals(preset.textHex, ignoreCase = true)
                WidgetOptionChip(
                    label = preset.label,
                    isSelected = isPresetActive,
                    primaryColor = primaryColor,
                    onClick = { onApplyPreset(preset) },
                    modifier = Modifier.testTag("${testTagPrefix}_color_preset_${preset.id}")
                )
            }
        }
    }
}

@Composable
internal fun SliderValueRow(
    label: String,
    valueText: String,
    primaryColor: Color
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = TextStyle(
                fontFamily = FontFamily.Default,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.5.sp,
                color = Color(0xFF475569)
            )
        )
        Text(
            text = valueText,
            style = TextStyle(
                fontFamily = FontFamily.Default,
                fontWeight = FontWeight.Bold,
                fontSize = 13.5.sp,
                color = primaryColor
            )
        )
    }
}
