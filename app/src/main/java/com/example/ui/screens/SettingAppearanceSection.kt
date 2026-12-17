package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.dream.DreamCalendarManager
import com.example.ui.components.AppSwitch
import com.example.ui.components.DeskClockStyle
import com.example.ui.components.SleepStatusHeaderPanel
import com.example.ui.theme.AppThemeColors
import com.example.ui.theme.LocalTurkishFontFamily
import com.example.ui.theme.MixedCardColors
import com.example.ui.theme.OnSurfaceLight
import com.example.ui.theme.PureWhite
import com.example.ui.theme.StudioColorPickerPanel
import com.example.ui.theme.StudioPalettes
import com.example.ui.theme.VibrantAppThemeColors
import com.example.ui.theme.colorToHex6
import com.example.ui.theme.getAppThemeColor
import com.example.util.ClockColorPalettes
import com.example.util.SleepSessionManager
import com.example.util.WeatherRepository
import com.example.util.rememberBluetoothHeadsetStatus
import kotlinx.coroutines.delay
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

private enum class ThemeAppearanceTarget {
    THEME,
    COVER
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ThemesAndAppearanceContent(
    selectedThemeColorId: String,
    onThemeColorSelected: (String) -> Unit,
    selectedCardColorId: String,
    onCardColorSelected: (String) -> Unit,
    isMixedColors: Boolean,
    onMixedColorsChange: (Boolean) -> Unit,
    homeCardViewMode: String,
    onHomeCardViewModeChange: (String) -> Unit,
    recordsCardViewMode: String,
    onRecordsCardViewModeChange: (String) -> Unit,
    memorizationCardViewMode: String,
    onMemorizationCardViewModeChange: (String) -> Unit,
    fullCardStyle: String = "style_1",
    onFullCardStyleChange: (String) -> Unit = {}
) {
    val primaryColor = MaterialTheme.colorScheme.primary
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current

    var activeTarget by rememberSaveable { mutableStateOf(ThemeAppearanceTarget.THEME) }
    var mixedPreviewIndex by remember { mutableIntStateOf(0) }

    val themeColorValue = remember(selectedThemeColorId) {
        getAppThemeColor(selectedThemeColorId).color
    }
    val coverCardColor = remember(selectedCardColorId, isMixedColors, mixedPreviewIndex) {
        getCardBackgroundColor(
            index = mixedPreviewIndex,
            isMixedColors = isMixedColors,
            cardColorId = selectedCardColorId
        )
    }

    val activePickerColor = when (activeTarget) {
        ThemeAppearanceTarget.THEME -> themeColorValue
        ThemeAppearanceTarget.COVER -> getCardBackgroundColor(0, false, selectedCardColorId)
    }

    fun resolveThemeId(color: Color): String {
        val rgb = 0xFFFFFF and color.toArgb()
        AppThemeColors.firstOrNull { (0xFFFFFF and it.color.toArgb()) == rgb }?.let { return it.id }
        VibrantAppThemeColors.firstOrNull { (0xFFFFFF and it.color.toArgb()) == rgb }?.let { return it.id }
        return "custom_${colorToHex6(color)}"
    }

    fun resolveCoverId(color: Color): String {
        val rgb = 0xFFFFFF and color.toArgb()
        AppThemeColors.firstOrNull { (0xFFFFFF and it.color.toArgb()) == rgb }?.let { return it.id }
        return "custom_${colorToHex6(color)}"
    }

    val btStatus = rememberBluetoothHeadsetStatus()
    LaunchedEffect(Unit) {
        WeatherRepository.ensureLoaded(context)
    }

    BackHandler(enabled = false) {
        focusManager.clearFocus()
        keyboardController?.hide()
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Önizleme Başlık Satırı + Sıfırla
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Önizleme",
                style = TextStyle(
                    fontFamily = FontFamily.Default,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = OnSurfaceLight
                ),
                modifier = Modifier.testTag("themes_preview_heading")
            )

            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFFDC2626))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = ripple(color = PureWhite),
                        onClick = {
                            onThemeColorSelected("slate")
                            onCardColorSelected("slate")
                            onMixedColorsChange(false)
                            mixedPreviewIndex = 0
                        }
                    )
                    .padding(horizontal = 10.dp, vertical = 6.dp)
                    .testTag("themes_reset_defaults_btn"),
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = "Varsayılanlara Sıfırla",
                    tint = PureWhite,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "Sıfırla",
                    style = TextStyle(
                        fontFamily = FontFamily.Default,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.5.sp,
                        color = PureWhite
                    ),
                    maxLines = 1
                )
            }
        }

        // 2. Full Kart Tarzında Canlı Önizleme
        ThemesFullCardLivePreviewBox(
            themeColor = themeColorValue,
            cardColor = coverCardColor,
            isMixed = isMixedColors,
            mixedPreviewIndex = mixedPreviewIndex,
            onCycleMixedPreview = { mixedPreviewIndex = (mixedPreviewIndex + 1) % MixedCardColors.size },
            btStatus = btStatus
        )

        // 3. Kart Üstü Derinlik Anahtarı
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {
                        ElementVisibilityManager.setCardDepthEffectVisible(
                            context,
                            !ElementVisibilityManager.showCardDepthEffect
                        )
                    }
                )
                .padding(vertical = 2.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Kart Üstü Derinlik",
                style = TextStyle(
                    fontFamily = FontFamily.Default,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = OnSurfaceLight
                ),
                modifier = Modifier.weight(1f).padding(end = 12.dp)
            )
            AppSwitch(
                checked = ElementVisibilityManager.showCardDepthEffect,
                onCheckedChange = { checked ->
                    ElementVisibilityManager.setCardDepthEffectVisible(context, checked)
                },
                activeColor = primaryColor,
                modifier = Modifier.testTag("card_depth_effect_switch")
            )
        }

        // 4. En Altta: 2 Düğme (Tema, Kapak) + 8 Paletlik Renk Modülü
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("themes_target_buttons_row"),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ThemeModuleTargetButton(
                    label = "Tema",
                    selected = activeTarget == ThemeAppearanceTarget.THEME,
                    primaryColor = primaryColor,
                    onClick = { activeTarget = ThemeAppearanceTarget.THEME },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("themes_target_theme_btn")
                )

                ThemeModuleTargetButton(
                    label = "Kapak",
                    selected = activeTarget == ThemeAppearanceTarget.COVER,
                    primaryColor = primaryColor,
                    onClick = { activeTarget = ThemeAppearanceTarget.COVER },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("themes_target_cover_btn")
                )
            }

            StudioColorPickerPanel(
                selectedColor = activePickerColor,
                onColorSelected = { pickedColor ->
                    val opaqueColor = if (pickedColor.alpha < 0.99f) pickedColor.copy(alpha = 1f) else pickedColor
                    when (activeTarget) {
                        ThemeAppearanceTarget.THEME -> {
                            onThemeColorSelected(resolveThemeId(opaqueColor))
                        }
                        ThemeAppearanceTarget.COVER -> {
                            if (isMixedColors) onMixedColorsChange(false)
                            onCardColorSelected(resolveCoverId(opaqueColor))
                        }
                    }
                },
                themeColor = primaryColor,
                palettes = StudioPalettes.allPalettes,
                showPaletteName = true,
                showHexAndRgbInputs = true,
                includeTransparentOptions = false
            )
        }
    }
}

@Composable
private fun ThemeModuleTargetButton(
    label: String,
    selected: Boolean,
    primaryColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bgColor = if (selected) primaryColor else PureWhite
    val borderColor = if (selected) primaryColor else Color(0xFFE2E8F0)
    val textColor = if (selected) {
        if (primaryColor.luminance() > 0.55f) OnSurfaceLight else PureWhite
    } else {
        OnSurfaceLight
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(bgColor)
            .border(1.dp, borderColor, RoundedCornerShape(6.dp))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(color = if (selected) Color.White else primaryColor),
                onClick = onClick
            )
            .padding(vertical = 10.dp, horizontal = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = TextStyle(
                fontFamily = FontFamily.Default,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.Bold,
                color = textColor
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun ThemesFullCardLivePreviewBox(
    themeColor: Color,
    cardColor: Color,
    isMixed: Boolean,
    mixedPreviewIndex: Int,
    onCycleMixedPreview: () -> Unit,
    btStatus: com.example.util.BluetoothHeadsetStatus
) {
    val animatedCardColor by animateColorAsState(
        targetValue = cardColor,
        animationSpec = tween(durationMillis = 220),
        label = "theme_preview_card_bg"
    )
    val animatedThemeColor by animateColorAsState(
        targetValue = themeColor,
        animationSpec = tween(durationMillis = 220),
        label = "theme_preview_accent"
    )

    val isLightCard = animatedCardColor.luminance() > 0.58f
    val onCardText = if (isLightCard) Color(0xFF0F172A) else Color.White
    val onThemePillText = if (animatedThemeColor.luminance() > 0.58f) Color(0xFF0F172A) else Color.White

    val homeProfile = ElementVisibilityManager.homeProfile
    val activeStyle = DeskClockStyle.fromId(homeProfile.deskClockStyle)
    val showSeconds = homeProfile.showDeskClockSeconds
    val sleepColorId = homeProfile.sleepBarColorId
    val sleepBarColor = remember(sleepColorId, animatedThemeColor) {
        SleepSessionManager.resolveBarColor(sleepColorId, animatedThemeColor)
    }
    val clockColor = remember(homeProfile.deskClockTextColorId, isLightCard) {
        val custom = ClockColorPalettes.resolveColorOrNull(homeProfile.deskClockTextColorId)
        when {
            custom == null -> onCardText
            isLightCard && custom == Color.White -> Color(0xFF111111)
            !isLightCard && custom == Color.Black -> Color.White
            else -> custom
        }
    }

    var previewTime by remember(showSeconds) {
        val pattern = if (showSeconds) "HH:mm:ss" else "HH:mm"
        mutableStateOf(LocalTime.now().format(DateTimeFormatter.ofPattern(pattern, Locale.US)))
    }
    LaunchedEffect(showSeconds) {
        val formatter = DateTimeFormatter.ofPattern(if (showSeconds) "HH:mm:ss" else "HH:mm", Locale.US)
        while (true) {
            val now = LocalTime.now()
            previewTime = now.format(formatter)
            val waitMs = if (showSeconds) {
                (1000L - (now.nano / 1_000_000L)).coerceIn(100L, 1000L)
            } else {
                ((60 - now.second) * 1000L - (now.nano / 1_000_000L)).coerceIn(500L, 60_000L)
            }
            delay(waitMs)
        }
    }

    val todayDate = remember { LocalDate.now() }
    val previewCalendarMeta = remember(todayDate) {
        val todayNum = DreamCalendarManager.todayCardNumber()
        DreamCalendarManager.getCardMeta(todayNum, today = todayDate)
    }
    val previewCardNumber = previewCalendarMeta?.cardNumber ?: DreamCalendarManager.todayCardNumber().coerceAtLeast(1)
    val monthAndDayLabel = remember(todayDate) {
        val month = todayDate.format(DateTimeFormatter.ofPattern("MMMM", Locale("tr", "TR"))).uppercase(Locale("tr", "TR"))
        val dayName = todayDate.format(DateTimeFormatter.ofPattern("EEEE", Locale("tr", "TR"))).uppercase(Locale("tr", "TR"))
        "$month · $dayName"
    }

    val secondMixedPeekColor = remember(mixedPreviewIndex, isMixed) {
        MixedCardColors[(mixedPreviewIndex + 1) % MixedCardColors.size]
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(332.dp)
            .testTag("themes_live_preview")
    ) {
        if (isMixed) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp)
                    .height(332.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(secondMixedPeekColor)
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(if (isMixed) 322.dp else 332.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(animatedCardColor)
                .border(
                    width = 1.dp,
                    color = if (isLightCard) Color(0xFFE2E8F0) else Color.White.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(22.dp)
                )
                .then(
                    if (isMixed) {
                        Modifier.clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = ripple(color = Color.White),
                            onClick = onCycleMixedPreview
                        )
                    } else {
                        Modifier
                    }
                )
        ) {
            CardVisualDepthOverlay(hasCoverImage = false, cornerRadius = 22.dp)

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 18.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                SleepStatusHeaderPanel(
                    calendarMeta = previewCalendarMeta,
                    filteredHomeCards = emptyList(),
                    todayCardNumber = previewCardNumber,
                    onSelectCardNumber = {},
                    formattedClockText = previewTime,
                    clockStyle = activeStyle,
                    clockColor = clockColor,
                    showTopClock = homeProfile.showCardClock && homeProfile.cardClockPosition != "sag_alt",
                    clockAlignment = when (homeProfile.cardClockPosition) {
                        "sol" -> Alignment.CenterStart
                        "sag", "sag_alt" -> Alignment.CenterEnd
                        else -> Alignment.Center
                    },
                    clockScale = (homeProfile.cardClockScale * 0.88f).coerceIn(0.55f, 1.20f),
                    topClockMaxHeight = (46f * homeProfile.cardClockScale).coerceIn(22f, 68f).dp,
                    showSleepBar = homeProfile.showCardSleepBar,
                    sleepBarColor = sleepBarColor,
                    sleepBarCornerRadiusDp = homeProfile.sleepBarCornerRadiusDp,
                    sleepBarHeightDp = homeProfile.sleepBarHeightDp.coerceAtMost(50f),
                    sleepBarWidthFraction = homeProfile.sleepBarWidthFraction,
                    sleepBarAlpha = homeProfile.sleepBarAlpha,
                    showSleepBarLabel = homeProfile.showSleepBarLabel,
                    showWeather = homeProfile.showCardWeather,
                    weatherSnapshot = WeatherRepository.snapshot,
                    showBluetooth = homeProfile.showCardBluetooth,
                    bluetoothStatus = btStatus,
                    compact = true,
                    isLightSurface = isLightCard,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Column(
                        modifier = Modifier.weight(1f).padding(end = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        if (ElementVisibilityManager.showCardCounter) {
                            Text(
                                text = todayDate.dayOfMonth.toString(),
                                style = TextStyle(
                                    fontFamily = FontFamily.SansSerif,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 48.sp,
                                    lineHeight = 48.sp,
                                    letterSpacing = (-1).sp,
                                    color = sleepBarColor
                                )
                            )
                        }
                        Text(
                            text = monthAndDayLabel,
                            style = TextStyle(
                                fontFamily = LocalTurkishFontFamily.current,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 13.sp,
                                letterSpacing = 0.5.sp,
                                color = onCardText
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (isMixed) "Mix aktif · Kart değiştirmek için dokun" else "Tam ekran kart görünümü",
                            style = TextStyle(
                                fontFamily = LocalTurkishFontFamily.current,
                                fontWeight = FontWeight.Normal,
                                fontSize = 12.sp,
                                color = onCardText.copy(alpha = 0.80f)
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Column(
                        horizontalAlignment = Alignment.End,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (isMixed) {
                            Surface(
                                onClick = onCycleMixedPreview,
                                shape = RoundedCornerShape(10.dp),
                                color = onCardText.copy(alpha = 0.14f),
                                border = BorderStroke(1.dp, onCardText.copy(alpha = 0.24f))
                            ) {
                                Text(
                                    text = "Mix · ${mixedPreviewIndex + 1}",
                                    style = TextStyle(
                                        fontFamily = FontFamily.Default,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp,
                                        color = onCardText
                                    ),
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = animatedThemeColor
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Palette,
                                    contentDescription = null,
                                    tint = onThemePillText,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = "Tema Rengi",
                                    style = TextStyle(
                                        fontFamily = FontFamily.Default,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.5.sp,
                                        color = onThemePillText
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
internal fun CardModeSelectorRow(
    selectedMode: String,
    onModeChange: (String) -> Unit,
    primaryColor: Color,
    tagPrefix: String
) {
    val modes = listOf(
        Triple("16_9", "16:9 Modu", "${tagPrefix}_mode_16_9"),
        Triple("full", "Full Mod", "${tagPrefix}_mode_full"),
        Triple("canvas", "Full Tuval", "${tagPrefix}_mode_canvas")
    )
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        modes.forEach { (modeId, label, tag) ->
            val isSelected = selectedMode == modeId
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(6.dp))
                    .background(if (isSelected) primaryColor else PureWhite)
                    .border(
                        border = BorderStroke(1.dp, if (isSelected) primaryColor else Color(0xFFE2E8F0)),
                        shape = RoundedCornerShape(6.dp)
                    )
                    .clickable { onModeChange(modeId) }
                    .padding(vertical = 12.dp, horizontal = 4.dp)
                    .testTag(tag),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label,
                    style = TextStyle(
                        fontFamily = FontFamily.Default,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isSelected) Color.White else OnSurfaceLight
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
internal fun NavBarModeSelectorRow(
    selectedHeightDp: Int,
    onHeightChange: (Int) -> Unit,
    primaryColor: Color,
    tagPrefix: String = "nav_bar_mode"
) {
    val modes = listOf(
        56 to "56 dp",
        50 to "50 dp",
        46 to "46 dp"
    )
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        modes.forEach { (heightDp, label) ->
            val isSelected = selectedHeightDp == heightDp
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(6.dp))
                    .background(if (isSelected) primaryColor else PureWhite)
                    .border(
                        border = BorderStroke(1.dp, if (isSelected) primaryColor else Color(0xFFE2E8F0)),
                        shape = RoundedCornerShape(6.dp)
                    )
                    .clickable { onHeightChange(heightDp) }
                    .padding(vertical = 12.dp)
                    .testTag("${tagPrefix}_$heightDp"),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label,
                    style = TextStyle(
                        fontFamily = FontFamily.Default,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isSelected) Color.White else OnSurfaceLight
                    )
                )
            }
        }
    }
}

@Composable
internal fun ToolbarModeSelectorRow(
    selectedStyle: String,
    onStyleChange: (String) -> Unit,
    primaryColor: Color,
    tagPrefix: String = "toolbar_mode"
) {
    val modes = listOf(
        "style_default" to "Varsayılan",
        "style_light" to "Açık",
        "style_icons" to "Simgesel",
        "style_pill" to "Sade"
    )

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        modes.forEach { (styleId, title) ->
            val isSelected = selectedStyle == styleId
            val backgroundColor = if (isSelected) primaryColor.copy(alpha = 0.12f) else PureWhite
            val borderColor = if (isSelected) primaryColor else Color(0xFFE2E8F0)
            val borderWidth = if (isSelected) 1.5.dp else 1.dp
            val labelColor = if (isSelected) primaryColor else OnSurfaceLight
            val itemShape = RoundedCornerShape(6.dp)

            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(itemShape)
                    .background(backgroundColor)
                    .border(borderWidth, borderColor, itemShape)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = ripple(color = primaryColor),
                        onClick = { onStyleChange(styleId) }
                    )
                    .padding(vertical = 8.dp, horizontal = 3.dp)
                    .testTag("${tagPrefix}_$styleId"),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(26.dp),
                    contentAlignment = Alignment.TopCenter
                ) {
                    when (styleId) {
                        "style_icons" -> {
                            Surface(
                                modifier = Modifier.width(52.dp).height(16.dp),
                                shape = RoundedCornerShape(4.dp),
                                color = Color(0xFF1E293B),
                                border = BorderStroke(0.5.dp, Color.White.copy(alpha = 0.3f))
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxSize().padding(horizontal = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceEvenly,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Default.ContentCopy, contentDescription = null, tint = Color.White, modifier = Modifier.size(9.dp))
                                    Box(modifier = Modifier.width(0.5.dp).height(8.dp).background(Color.White.copy(alpha = 0.3f)))
                                    Icon(Icons.Default.ContentCut, contentDescription = null, tint = Color.White, modifier = Modifier.size(9.dp))
                                    Box(modifier = Modifier.width(0.5.dp).height(8.dp).background(Color.White.copy(alpha = 0.3f)))
                                    Icon(Icons.Default.ContentPaste, contentDescription = null, tint = Color.White, modifier = Modifier.size(9.dp))
                                }
                            }
                        }
                        "style_light" -> {
                            Surface(
                                shape = RoundedCornerShape(4.dp),
                                color = Color.White,
                                border = BorderStroke(0.5.dp, Color(0xFFCBD5E1))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 3.dp, vertical = 2.dp),
                                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Icon(Icons.Default.ContentCopy, contentDescription = null, tint = primaryColor, modifier = Modifier.size(8.5.dp))
                                        Text("Kopya", fontSize = 5.sp, fontWeight = FontWeight.Bold, lineHeight = 6.sp, color = primaryColor)
                                    }
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Icon(Icons.Default.ContentCut, contentDescription = null, tint = primaryColor, modifier = Modifier.size(8.5.dp))
                                        Text("Kes", fontSize = 5.sp, fontWeight = FontWeight.Bold, lineHeight = 6.sp, color = primaryColor)
                                    }
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Icon(Icons.Default.ContentPaste, contentDescription = null, tint = primaryColor, modifier = Modifier.size(8.5.dp))
                                        Text("Yapış", fontSize = 5.sp, fontWeight = FontWeight.Bold, lineHeight = 6.sp, color = primaryColor)
                                    }
                                }
                            }
                        }
                        "style_pill" -> {
                            Surface(
                                modifier = Modifier.width(52.dp).height(16.dp),
                                shape = RoundedCornerShape(4.dp),
                                color = Color.White,
                                border = BorderStroke(0.5.dp, Color(0xFFCBD5E1))
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxSize().padding(horizontal = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceEvenly,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Kes",
                                        style = TextStyle(
                                            fontSize = 5.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            lineHeight = 6.sp,
                                            platformStyle = @Suppress("DEPRECATION") androidx.compose.ui.text.PlatformTextStyle(includeFontPadding = false)
                                        ),
                                        color = primaryColor
                                    )
                                    Box(modifier = Modifier.width(0.5.dp).height(8.dp).background(Color(0xFFCBD5E1)))
                                    Text(
                                        text = "Kopya",
                                        style = TextStyle(
                                            fontSize = 5.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            lineHeight = 6.sp,
                                            platformStyle = @Suppress("DEPRECATION") androidx.compose.ui.text.PlatformTextStyle(includeFontPadding = false)
                                        ),
                                        color = primaryColor
                                    )
                                    Box(modifier = Modifier.width(0.5.dp).height(8.dp).background(Color(0xFFCBD5E1)))
                                    Text(
                                        text = "Yapış",
                                        style = TextStyle(
                                            fontSize = 5.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            lineHeight = 6.sp,
                                            platformStyle = @Suppress("DEPRECATION") androidx.compose.ui.text.PlatformTextStyle(includeFontPadding = false)
                                        ),
                                        color = primaryColor
                                    )
                                }
                            }
                        }
                        else -> {
                            Surface(
                                shape = RoundedCornerShape(4.dp),
                                color = Color.Black,
                                border = BorderStroke(0.5.dp, Color.White.copy(alpha = 0.35f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 3.dp, vertical = 2.dp),
                                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Icon(Icons.Default.ContentCopy, contentDescription = null, tint = Color.White, modifier = Modifier.size(8.5.dp))
                                        Text("Kopya", fontSize = 5.sp, fontWeight = FontWeight.Bold, lineHeight = 6.sp, color = Color.White)
                                    }
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Icon(Icons.Default.ContentCut, contentDescription = null, tint = Color.White, modifier = Modifier.size(8.5.dp))
                                        Text("Kes", fontSize = 5.sp, fontWeight = FontWeight.Bold, lineHeight = 6.sp, color = Color.White)
                                    }
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Icon(Icons.Default.ContentPaste, contentDescription = null, tint = Color.White, modifier = Modifier.size(8.5.dp))
                                        Text("Yapış", fontSize = 5.sp, fontWeight = FontWeight.Bold, lineHeight = 6.sp, color = Color.White)
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = title,
                    style = TextStyle(
                        fontFamily = FontFamily.Default,
                        fontSize = 11.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = labelColor
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
