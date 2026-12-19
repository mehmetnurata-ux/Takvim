package com.example.ui.colorstudio

import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

val LocalDrawerBottomPadding = compositionLocalOf { 10.dp }

data class DrawerPalette(
    val isDark: Boolean,
    val isFrostedLight: Boolean,
    val drawerBg: Color,
    val drawerBorder: Color,
    val drawerShadow: Dp,
    val dragHandleColor: Color,
    val titleTextColor: Color,
    val secondaryTextColor: Color,
    val mutedTextColor: Color,
    val accentValueColor: Color,
    val neutralBtnBg: Color,
    val neutralBtnBorder: Color,
    val neutralBtnText: Color,
    val neutralBtnIconTint: Color,
    val selectedBtnBg: Color,
    val selectedBtnBorder: Color,
    val selectedBtnText: Color,
    val cardBg: Color,
    val cardBorder: Color,
    val gridCellBg: Color,
    val gridCellBorder: Color,
    val resetBg: Color,
    val resetBorder: Color,
    val resetTint: Color,
    val inputContainerBg: Color,
    val inputTextColor: Color,
    val inputLabelColor: Color,
    val sliderInactiveTrack: Color,
    val sliderTickColor: Color
)

/**
 * Desteklenen drawerStyle değerleri:
 * - "mat_acik"     : Saf beyaz mat çekmece
 * - "mat_koyu"     : Koyu karbon mat çekmece
 * - "seffaf_buzlu" : Açık buzlu şeffaf çekmece
 * - "seffaf_koyu"  : Koyu yarı şeffaf çekmece
 * - "tam_cam"      : Üstten ışık yansımalı tam cam çekmece
 */
fun getDrawerPalette(drawerStyle: String, themeColor: Color): DrawerPalette {
    val pureWhite = Color.White
    val isDark = drawerStyle == "seffaf_koyu" || drawerStyle == "mat_koyu" || drawerStyle == "tam_cam"
    val isTamCam = drawerStyle == "tam_cam"
    val isFrostedLight = drawerStyle == "seffaf_buzlu"
    return DrawerPalette(
        isDark = isDark,
        isFrostedLight = isFrostedLight,
        drawerBg = when (drawerStyle) {
            "mat_koyu" -> Color(0xFF121214)
            "mat_acik" -> Color(0xFFFFFFFF)
            "seffaf_buzlu" -> Color.White.copy(alpha = 0.42f)
            "tam_cam" -> Color(0xFF0F172A).copy(alpha = 0.36f)
            else -> Color(0xFF0F172A).copy(alpha = 0.82f)
        },
        drawerBorder = when (drawerStyle) {
            "mat_koyu" -> Color(0xFF2E2E34)
            "mat_acik" -> Color(0xFFE2E8F0)
            "seffaf_buzlu" -> Color.White.copy(alpha = 0.72f)
            "tam_cam" -> Color.White.copy(alpha = 0.56f)
            else -> Color.White.copy(alpha = 0.30f)
        },
        drawerShadow = when (drawerStyle) {
            "mat_acik", "mat_koyu" -> 10.dp
            else -> 0.dp
        },
        dragHandleColor = when {
            isTamCam -> Color.White.copy(alpha = 0.55f)
            isDark -> Color.White.copy(alpha = 0.35f)
            isFrostedLight -> Color(0xFF0F172A).copy(alpha = 0.25f)
            else -> Color(0xFFCBD5E1)
        },
        titleTextColor = if (isDark) pureWhite else themeColor,
        secondaryTextColor = when (drawerStyle) {
            "seffaf_koyu" -> Color.White.copy(alpha = 0.82f)
            "tam_cam" -> Color.White.copy(alpha = 0.92f)
            "mat_koyu" -> Color(0xFFD4D4D8)
            "seffaf_buzlu" -> Color(0xFF0F172A)
            else -> Color(0xFF475569)
        },
        mutedTextColor = when (drawerStyle) {
            "seffaf_koyu" -> Color.White.copy(alpha = 0.50f)
            "tam_cam" -> Color.White.copy(alpha = 0.68f)
            "mat_koyu" -> Color(0xFF71717A)
            "seffaf_buzlu" -> Color(0xFF0F172A).copy(alpha = 0.55f)
            else -> Color(0xFF94A3B8)
        },
        accentValueColor = if (isDark) pureWhite else themeColor,
        neutralBtnBg = when (drawerStyle) {
            "seffaf_koyu" -> Color.White.copy(alpha = 0.14f)
            "tam_cam" -> Color.White.copy(alpha = 0.14f)
            "mat_koyu" -> Color(0xFF222226)
            "seffaf_buzlu" -> Color.White.copy(alpha = 0.35f)
            else -> Color(0xFFF1F5F9)
        },
        neutralBtnBorder = when (drawerStyle) {
            "seffaf_koyu" -> Color.White.copy(alpha = 0.30f)
            "tam_cam" -> Color.White.copy(alpha = 0.38f)
            "mat_koyu" -> Color(0xFF3F3F46)
            "seffaf_buzlu" -> Color.White.copy(alpha = 0.65f)
            else -> Color(0xFFCBD5E1)
        },
        neutralBtnText = when {
            isDark -> pureWhite
            isFrostedLight -> Color(0xFF0F172A)
            else -> Color(0xFF334155)
        },
        neutralBtnIconTint = if (isDark) pureWhite else Color(0xFF475569),
        selectedBtnBg = if (isDark) themeColor else Color(0xFF0F172A),
        selectedBtnBorder = if (isTamCam) Color.White.copy(alpha = 0.72f) else if (isDark) themeColor else Color(0xFF0F172A),
        selectedBtnText = pureWhite,
        cardBg = when (drawerStyle) {
            "seffaf_koyu" -> Color.White.copy(alpha = 0.10f)
            "tam_cam" -> Color.White.copy(alpha = 0.12f)
            "mat_koyu" -> Color(0xFF1B1B1F)
            "seffaf_buzlu" -> Color.White.copy(alpha = 0.28f)
            else -> Color(0xFFF8FAFC)
        },
        cardBorder = when (drawerStyle) {
            "seffaf_koyu" -> Color.White.copy(alpha = 0.24f)
            "tam_cam" -> Color.White.copy(alpha = 0.34f)
            "mat_koyu" -> Color(0xFF2E2E34)
            "seffaf_buzlu" -> Color.White.copy(alpha = 0.55f)
            else -> Color(0xFFE2E8F0)
        },
        gridCellBg = when (drawerStyle) {
            "seffaf_koyu" -> Color.White.copy(alpha = 0.18f)
            "tam_cam" -> Color.White.copy(alpha = 0.18f)
            "mat_koyu" -> Color(0xFF27272A)
            "seffaf_buzlu" -> Color.White.copy(alpha = 0.48f)
            else -> Color(0xFFCBD5E1)
        },
        gridCellBorder = when (drawerStyle) {
            "seffaf_koyu" -> Color.White.copy(alpha = 0.30f)
            "tam_cam" -> Color.White.copy(alpha = 0.42f)
            "mat_koyu" -> Color(0xFF3F3F46)
            "seffaf_buzlu" -> Color.White.copy(alpha = 0.70f)
            else -> Color(0xFFCBD5E1)
        },
        resetBg = if (isDark) Color(0xFFBE123C).copy(alpha = 0.28f) else if (isFrostedLight) Color(0xFFFFE4E6).copy(alpha = 0.78f) else Color(0xFFFFE4E6),
        resetBorder = if (isDark) Color(0xFFFB7185).copy(alpha = 0.55f) else Color(0xFFFDA4AF),
        resetTint = if (isDark) Color(0xFFFDA4AF) else Color(0xFFE11D48),
        inputContainerBg = when (drawerStyle) {
            "seffaf_koyu" -> Color.White.copy(alpha = 0.12f)
            "tam_cam" -> Color.White.copy(alpha = 0.14f)
            "mat_koyu" -> Color(0xFF1E1E22)
            "seffaf_buzlu" -> Color.White.copy(alpha = 0.45f)
            else -> Color(0xFFF8FAFC)
        },
        inputTextColor = if (isDark) pureWhite else Color(0xFF0F172A),
        inputLabelColor = if (isDark) Color.White.copy(alpha = 0.85f) else Color(0xFF334155),
        sliderInactiveTrack = when (drawerStyle) {
            "seffaf_koyu" -> Color.White.copy(alpha = 0.22f)
            "tam_cam" -> Color.White.copy(alpha = 0.24f)
            "mat_koyu" -> Color(0xFF27272A)
            "seffaf_buzlu" -> Color.White.copy(alpha = 0.45f)
            else -> Color(0xFFE2E8F0)
        },
        sliderTickColor = when (drawerStyle) {
            "seffaf_koyu" -> Color.White.copy(alpha = 0.50f)
            "tam_cam" -> Color.White.copy(alpha = 0.60f)
            "mat_koyu" -> Color(0xFF71717A)
            "seffaf_buzlu" -> Color(0xFF0F172A).copy(alpha = 0.45f)
            else -> Color(0xFF64748B)
        }
    )
}
