package com.example.puzzle2048.ui

import androidx.compose.ui.graphics.Color

data class TileColorStyle2048(
    val startColor: Color,
    val endColor: Color,
    val textColor: Color,
    val glowColor: Color,
)

data class Puzzle2048Palette(
    val isDark: Boolean,
    val bgTop: Color,
    val bgMid: Color,
    val bgBottom: Color,
    val glassSurface: Color,
    val glassSurfaceStrong: Color,
    val glassBorder: Color,
    val boardOuterBg: Color,
    val boardOuterBorder: Color,
    val emptySlotBg: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val accentCyan: Color,
    val accentViolet: Color,
    val accentGold: Color,
    val accentRose: Color,
    val bottomBarBg: Color,
    val sheetBg: Color,
)

object Puzzle2048Themes {

    val Dark = Puzzle2048Palette(
        isDark = true,
        bgTop = Color(0xFF0A0F1F),
        bgMid = Color(0xFF131B36),
        bgBottom = Color(0xFF0B1022),
        glassSurface = Color(0xCC1A2342),
        glassSurfaceStrong = Color(0xE6222E54),
        glassBorder = Color(0x4D7DD3FC),
        boardOuterBg = Color(0xD9141C34),
        boardOuterBorder = Color(0x6638BDF8),
        emptySlotBg = Color(0x88243055),
        textPrimary = Color(0xFFF8FAFC),
        textSecondary = Color(0xFF94A3B8),
        accentCyan = Color(0xFF22D3EE),
        accentViolet = Color(0xFFA855F7),
        accentGold = Color(0xFFFBBF24),
        accentRose = Color(0xFFF43F5E),
        bottomBarBg = Color(0xE611182F),
        sheetBg = Color(0xFF121A33),
    )

    val Light = Puzzle2048Palette(
        isDark = false,
        bgTop = Color(0xFFF0F4FF),
        bgMid = Color(0xFFE6EEFF),
        bgBottom = Color(0xFFFDF2F8),
        glassSurface = Color(0xCCFFFFFF),
        glassSurfaceStrong = Color(0xF2FFFFFF),
        glassBorder = Color(0x9993C5FD),
        boardOuterBg = Color(0xE6CBD5E1),
        boardOuterBorder = Color(0x996366F1),
        emptySlotBg = Color(0xB3E2E8F0),
        textPrimary = Color(0xFF0F172A),
        textSecondary = Color(0xFF475569),
        accentCyan = Color(0xFF0284C7),
        accentViolet = Color(0xFF7C3AED),
        accentGold = Color(0xFFD97706),
        accentRose = Color(0xFFE11D48),
        bottomBarBg = Color(0xF2FFFFFF),
        sheetBg = Color(0xFFF8FAFC),
    )

    fun palette(isDark: Boolean): Puzzle2048Palette = if (isDark) Dark else Light

    fun tileStyle(value: Int, isDark: Boolean): TileColorStyle2048 = when (value) {
        2 -> if (isDark) {
            TileColorStyle2048(Color(0xFF2E3B63), Color(0xFF232F52), Color(0xFFE2E8F0), Color(0xFF60A5FA))
        } else {
            TileColorStyle2048(Color(0xFFFFFFFF), Color(0xFFE2E8F0), Color(0xFF1E293B), Color(0xFF94A3B8))
        }
        4 -> if (isDark) {
            TileColorStyle2048(Color(0xFF3A4B7A), Color(0xFF2A3966), Color(0xFFF8FAFC), Color(0xFF818CF8))
        } else {
            TileColorStyle2048(Color(0xFFFEF3C7), Color(0xFFFDE68A), Color(0xFF78350F), Color(0xFFF59E0B))
        }
        8 -> TileColorStyle2048(Color(0xFFFB923C), Color(0xFFEA580C), Color(0xFFFFFFFF), Color(0xFFFB923C))
        16 -> TileColorStyle2048(Color(0xFFF97316), Color(0xFFDC2626), Color(0xFFFFFFFF), Color(0xFFF97316))
        32 -> TileColorStyle2048(Color(0xFFF43F5E), Color(0xFFBE123C), Color(0xFFFFFFFF), Color(0xFFF43F5E))
        64 -> TileColorStyle2048(Color(0xFFEC4899), Color(0xFF9D174D), Color(0xFFFFFFFF), Color(0xFFEC4899))
        128 -> TileColorStyle2048(Color(0xFF38BDF8), Color(0xFF0284C7), Color(0xFFFFFFFF), Color(0xFF38BDF8))
        256 -> TileColorStyle2048(Color(0xFF22D3EE), Color(0xFF0891B2), Color(0xFF082F49), Color(0xFF22D3EE))
        512 -> TileColorStyle2048(Color(0xFF34D399), Color(0xFF059669), Color(0xFF022C22), Color(0xFF34D399))
        1024 -> TileColorStyle2048(Color(0xFFA855F7), Color(0xFF6D28D9), Color(0xFFFFFFFF), Color(0xFFC084FC))
        2048 -> TileColorStyle2048(Color(0xFFFDE047), Color(0xFFD97706), Color(0xFF451A03), Color(0xFFFACC15))
        4096 -> TileColorStyle2048(Color(0xFF06B6D4), Color(0xFF7C3AED), Color(0xFFFFFFFF), Color(0xFF22D3EE))
        else -> TileColorStyle2048(Color(0xFFFF3B5C), Color(0xFF9333EA), Color(0xFFFFFFFF), Color(0xFFF472B6))
    }
}
