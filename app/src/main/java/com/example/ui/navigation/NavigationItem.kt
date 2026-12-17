package com.example.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.ui.graphics.vector.ImageVector

enum class AppDestination(
    val title: String,
    val label: String,
    val icon: ImageVector,
    val testTag: String
) {
    HOME(
        title = "Ana Sayfa",
        label = "Home",
        icon = Icons.Filled.Home,
        testTag = "nav_home"
    ),
    RECORDS(
        title = "Özel Notlar",
        label = "Özel Notlar",
        icon = Icons.Filled.Bookmark,
        testTag = "nav_records"
    ),
    MEMORIZATION(
        title = "Özel Notlarım",
        label = "Özel Notlar",
        icon = Icons.Filled.AutoAwesome,
        testTag = "nav_memorization"
    ),
    STATS(
        title = "Takvim Özeti",
        label = "Özet",
        icon = Icons.Filled.BarChart,
        testTag = "nav_stats"
    ),
    HATIM(
        title = "Gün Takibi",
        label = "Takip",
        icon = Icons.Filled.CheckCircle,
        testTag = "nav_hatim"
    ),
    SEARCH(
        title = "Arama",
        label = "Arama",
        icon = Icons.Filled.Search,
        testTag = "nav_search"
    ),
    SETTINGS(
        title = "Ayarlar",
        label = "Ayarlar",
        icon = Icons.Filled.Settings,
        testTag = "nav_settings"
    )
}
