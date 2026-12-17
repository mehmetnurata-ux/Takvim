package com.example.ui.screens

import android.Manifest
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.ZeroPaddingOutlinedTextField
import com.example.ui.theme.OnSurfaceLight
import com.example.ui.theme.PureWhite
import com.example.util.SleepSessionManager
import com.example.util.WeatherCityCandidate
import com.example.util.WeatherRepository
import com.example.util.rememberBluetoothHeadsetStatus
import kotlinx.coroutines.launch

@Composable
internal fun WeatherSettingsContent(
    primaryColor: Color
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val btStatus = rememberBluetoothHeadsetStatus()
    var previewForceBluetooth by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        SleepSessionManager.ensureLoaded(context)
        WeatherRepository.ensureLoaded(context)
        WeatherRepository.refreshIfNeeded(context)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Önizleme Başlık Satırı: Önizleme | BT Test | Sıfırla (Takip Barı ve Sensörler ile birebir aynı)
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
                modifier = Modifier.testTag("subheading_weather_preview")
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val pillShape = RoundedCornerShape(8.dp)
                val actionRed = Color(0xFFDC2626)
                Row(
                    modifier = Modifier
                        .clip(pillShape)
                        .background(if (previewForceBluetooth) actionRed else actionRed.copy(alpha = 0.14f))
                        .border(width = 1.dp, color = actionRed, shape = pillShape)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = ripple(color = if (previewForceBluetooth) PureWhite else actionRed),
                            onClick = { previewForceBluetooth = !previewForceBluetooth }
                        )
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                        .testTag("weather_bt_preview_toggle_btn"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Headphones,
                        contentDescription = "Bluetooth Testi",
                        tint = if (previewForceBluetooth) PureWhite else actionRed,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "BT Test",
                        style = TextStyle(
                            fontFamily = FontFamily.Default,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.5.sp,
                            color = if (previewForceBluetooth) PureWhite else actionRed
                        ),
                        maxLines = 1
                    )
                }

                Row(
                    modifier = Modifier
                        .clip(pillShape)
                        .background(actionRed)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = ripple(color = PureWhite),
                            onClick = {
                                ElementVisibilityManager.resetWeatherDefaults(context)
                                previewForceBluetooth = false
                                Toast.makeText(
                                    context,
                                    "Hava durumu ayarları varsayılana sıfırlandı",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        )
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                        .testTag("weather_reset_defaults_btn"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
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
        }

        // Canlı Kart Üstü Önizleme Kutusu (Masaüstü Saati & Takip Barı ile birebir 1:1 aynı görünüm)
        DeskClockAndTrackerLivePreviewBox(
            primaryColor = primaryColor,
            btStatus = btStatus,
            previewForceBluetooth = previewForceBluetooth,
            testTag = "weather_live_preview"
        )

        WeatherSettingsCard(
            primaryColor = primaryColor,
            onRequestLocationRefresh = {
                scope.launch {
                    WeatherRepository.refreshFromDeviceLocation(context)
                }
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun WeatherSettingsCard(
    primaryColor: Color,
    onRequestLocationRefresh: () -> Unit
) {
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val scope = rememberCoroutineScope()
    val snapshot = WeatherRepository.snapshot

    var cityQuery by remember { mutableStateOf("") }
    var searchResults by remember { mutableStateOf<List<WeatherCityCandidate>>(emptyList()) }
    var isSearching by remember { mutableStateOf(false) }
    var searchFeedback by remember { mutableStateOf<String?>(null) }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            onRequestLocationRefresh()
        } else {
            searchFeedback = "Konum izni verilmedi. Aşağıdan şehir seçebilirsiniz."
        }
    }

    val performSearch: () -> Unit = {
        focusManager.clearFocus()
        val q = cityQuery.trim()
        if (q.length < 2) {
            searchFeedback = "En az 2 harf yazın"
            searchResults = emptyList()
        } else {
            isSearching = true
            searchFeedback = null
            scope.launch {
                val res = WeatherRepository.searchCities(q)
                isSearching = false
                res.onSuccess { list ->
                    searchResults = list
                    if (list.isEmpty()) {
                        searchFeedback = "Eşleşen şehir bulunamadı"
                    }
                }.onFailure {
                    searchResults = emptyList()
                    searchFeedback = "Şehir araması başarısız, internetinizi kontrol edin"
                }
            }
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        DeskClockToggleRow(
            title = "Kartta Hava Durumu",
            checked = ElementVisibilityManager.showCardWeather,
            onCheckedChange = { ElementVisibilityManager.setCardWeatherVisible(context, it) },
            primaryColor = primaryColor,
            tag = "desk_clock_show_weather_switch"
        )

        // Güncel Durum Özeti (Sabit yükseklikli sağ eylem yuvası ile yükleme sırasında kayma yapmaz)
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = primaryColor.copy(alpha = 0.06f),
            border = BorderStroke(1.dp, primaryColor.copy(alpha = 0.18f)),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("weather_status_summary_card")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 12.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    val icon = WeatherRepository.iconForWmoCode(snapshot.weatherCode, snapshot.isDay)
                    Icon(
                        imageVector = icon,
                        contentDescription = snapshot.conditionLabel,
                        tint = primaryColor,
                        modifier = Modifier.size(20.dp)
                    )
                    Column {
                        Text(
                            text = if (snapshot.hasCoordinates) {
                                "${snapshot.cityLabel.ifBlank { "Konum" }} · ${snapshot.formattedTemp}"
                            } else {
                                "Şehir veya konum seçilmedi"
                            },
                            style = TextStyle(
                                fontFamily = FontFamily.Default,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.5.sp,
                                color = OnSurfaceLight
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        val sub = snapshot.errorMessage ?: if (snapshot.hasCoordinates) {
                            "${snapshot.conditionLabel} · Open-Meteo canlı veri"
                        } else {
                            "Konum kullanın veya aşağıdan şehir seçin"
                        }
                        Text(
                            text = sub,
                            style = TextStyle(
                                fontFamily = FontFamily.Default,
                                fontSize = 11.5.sp,
                                color = if (snapshot.errorMessage != null) Color(0xFFDC2626) else Color(0xFF64748B)
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Box(
                    modifier = Modifier.size(48.dp),
                    contentAlignment = Alignment.Center
                ) {
                    if (snapshot.isLoading) {
                        CircularProgressIndicator(
                            color = primaryColor,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(18.dp)
                        )
                    } else if (snapshot.hasCoordinates) {
                        Surface(
                            onClick = {
                                scope.launch { WeatherRepository.refreshIfNeeded(context, force = true) }
                            },
                            shape = CircleShape,
                            color = primaryColor.copy(alpha = 0.12f),
                            modifier = Modifier.testTag("weather_refresh_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Hava Durumunu Yenile",
                                tint = primaryColor,
                                modifier = Modifier
                                    .padding(6.dp)
                                    .size(16.dp)
                            )
                        }
                    }
                }
            }
        }

        // Konum ve Şehir Arama
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                onClick = {
                    searchFeedback = null
                    if (WeatherRepository.hasCoarseLocationPermission(context)) {
                        onRequestLocationRefresh()
                    } else {
                        locationPermissionLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                    }
                },
                shape = RoundedCornerShape(8.dp),
                color = if (snapshot.mode == "gps") primaryColor else PureWhite,
                border = BorderStroke(1.dp, if (snapshot.mode == "gps") primaryColor else primaryColor.copy(alpha = 0.35f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("weather_use_location_btn")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 11.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = null,
                        tint = if (snapshot.mode == "gps") Color.White else primaryColor,
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Cihaz Konumunu Kullan (Otomatik)",
                        style = TextStyle(
                            fontFamily = FontFamily.Default,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = if (snapshot.mode == "gps") Color.White else primaryColor
                        )
                    )
                }
            }
        }

        // Şehir Arama Kutusu
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ZeroPaddingOutlinedTextField(
                value = cityQuery,
                onValueChange = { cityQuery = it },
                placeholder = {
                    Text(
                        text = "Şehir ara (örn. İstanbul, Ankara)...",
                        style = TextStyle(fontSize = 13.sp, color = Color(0xFF94A3B8)),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                singleLine = true,
                focusedBorderColor = primaryColor,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { performSearch() }),
                modifier = Modifier
                    .weight(1f)
                    .height(44.dp)
                    .testTag("weather_city_input")
            )
            Surface(
                onClick = performSearch,
                shape = RoundedCornerShape(8.dp),
                color = primaryColor,
                modifier = Modifier
                    .height(44.dp)
                    .testTag("weather_city_search_btn")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (isSearching) {
                        CircularProgressIndicator(
                            color = Color.White,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(16.dp)
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Şehir Ara",
                            tint = Color.White,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                    Text(
                        text = "Ara",
                        style = TextStyle(
                            fontFamily = FontFamily.Default,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = Color.White
                        )
                    )
                }
            }
        }

        if (!searchFeedback.isNullOrBlank()) {
            Text(
                text = searchFeedback!!,
                style = TextStyle(
                    fontFamily = FontFamily.Default,
                    fontSize = 12.sp,
                    color = Color(0xFFDC2626)
                )
            )
        }

        if (searchResults.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                searchResults.forEach { candidate ->
                    Surface(
                        onClick = {
                            scope.launch {
                                WeatherRepository.selectCity(context, candidate)
                                searchResults = emptyList()
                                cityQuery = ""
                            }
                        },
                        shape = RoundedCornerShape(8.dp),
                        color = PureWhite,
                        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("weather_city_result_${candidate.name}")
                    ) {
                        Text(
                            text = candidate.displayTitle,
                            style = TextStyle(
                                fontFamily = FontFamily.Default,
                                fontWeight = FontWeight.Medium,
                                fontSize = 13.sp,
                                color = OnSurfaceLight
                            ),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                        )
                    }
                }
            }
        }

        // Hızlı Şehir Seçimleri
        val quickCities = listOf("İstanbul", "Ankara", "İzmir", "Bursa", "Antalya")
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            quickCities.forEach { cityName ->
                val isCurrent = snapshot.mode == "city" &&
                    snapshot.cityLabel.equals(cityName, ignoreCase = true)
                Surface(
                    onClick = {
                        scope.launch {
                            WeatherRepository.selectCityByName(context, cityName)
                        }
                    },
                    shape = RoundedCornerShape(6.dp),
                    color = if (isCurrent) primaryColor else PureWhite,
                    border = BorderStroke(1.dp, if (isCurrent) primaryColor else Color(0xFFE2E8F0)),
                    modifier = Modifier.testTag("weather_quick_city_$cityName")
                ) {
                    Text(
                        text = cityName,
                        style = TextStyle(
                            fontFamily = FontFamily.Default,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = if (isCurrent) Color.White else OnSurfaceLight
                        ),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                    )
                }
            }
        }
    }
}
