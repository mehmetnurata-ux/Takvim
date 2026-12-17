package com.example.ui.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Feedback
import androidx.compose.material.icons.outlined.Gavel
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material.icons.outlined.VolunteerActivism
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.BuildConfig
import com.example.billing.SupportBillingManager
import com.example.billing.findActivity
import com.example.data.preferences.AppPrefStore
import com.example.data.preferences.AppPreferencesManager
import com.example.ui.theme.OnSurfaceLight
import com.example.ui.theme.PureWhite
import com.example.ui.theme.VarelaFontFamily
import com.example.util.AppHaptics

/**
 * Geliştirici ve iletişim bilgileri için merkezi yapılandırma.
 * Geliştirici adı veya e-posta adresi eklendiğinde Hakkında, Geribildirim ve Yasal
 * ekranlarında otomatik olarak aktif olur.
 */
object AboutAppConfig {
    const val DEVELOPER_NAME: String = ""
    const val FEEDBACK_EMAIL: String = ""
    const val SHARE_STORE_URL: String = ""
}

data class AppLanguageOption(
    val code: String,
    val nativeName: String,
    val subtitle: String,
    val isAvailable: Boolean
)

object AppLanguageStore {
    private const val KEY_APP_LANGUAGE = "app_language_code"

    val supportedLanguages = listOf(
        AppLanguageOption(
            code = "tr",
            nativeName = "Türkçe",
            subtitle = "Varsayılan uygulama dili",
            isAvailable = true
        )
    )

    fun getSelectedLanguageCode(context: Context): String {
        val code = AppPreferencesManager.getString(
            context,
            KEY_APP_LANGUAGE,
            "tr",
            AppPrefStore.MAIN
        ) ?: "tr"
        return if (supportedLanguages.any { it.code == code && it.isAvailable }) code else "tr"
    }

    fun setSelectedLanguageCode(context: Context, code: String) {
        if (supportedLanguages.any { it.code == code && it.isAvailable }) {
            AppPreferencesManager.putString(context, KEY_APP_LANGUAGE, code, AppPrefStore.MAIN)
        }
    }

    fun getSelectedLanguageLabel(context: Context): String {
        val code = getSelectedLanguageCode(context)
        return supportedLanguages.firstOrNull { it.code == code }?.nativeName ?: "Türkçe"
    }
}

enum class AboutSubPage(val topBarTitle: String) {
    MAIN("Hakkında"),
    WORK_INFO("Eser Hakkında"),
    LANGUAGE("Dil"),
    FAQ("Sık Sorulan Sorular"),
    FEEDBACK("Geribildirim"),
    SUPPORT("Geliştiriciye Destek Ol"),
    LEGAL("Yasal"),
    LEGAL_PRIVACY("Gizlilik Politikası"),
    LEGAL_COPYRIGHT("Yasal ve Telif Hakları"),
    LEGAL_THANKS("Teşekkür"),
    LEGAL_LICENSES("Açık Kaynak Lisansı")
}

@Composable
internal fun AboutSettingContent(
    subPage: AboutSubPage,
    onNavigate: (AboutSubPage) -> Unit,
    primaryColor: Color
) {
    when (subPage) {
        AboutSubPage.MAIN -> AboutMainPage(
            onNavigate = onNavigate,
            primaryColor = primaryColor
        )
        AboutSubPage.LEGAL -> AboutLegalMenuPage(
            onNavigate = onNavigate,
            primaryColor = primaryColor
        )
        AboutSubPage.LANGUAGE -> AboutLanguagePage(primaryColor = primaryColor)
        AboutSubPage.FEEDBACK -> AboutFeedbackPage(primaryColor = primaryColor)
        AboutSubPage.SUPPORT -> AboutSupportPage(primaryColor = primaryColor)
        AboutSubPage.WORK_INFO -> AboutWorkInfoPage(primaryColor = primaryColor)
        AboutSubPage.FAQ -> AboutFaqPage(primaryColor = primaryColor)
        AboutSubPage.LEGAL_PRIVACY -> AboutDocumentPage(
            title = "Gizlilik Politikası",
            sections = legalPrivacySections(),
            primaryColor = primaryColor
        )
        AboutSubPage.LEGAL_COPYRIGHT -> AboutDocumentPage(
            title = "Telif ve Özgün Tasarım Hakları",
            sections = legalCopyrightSections(),
            primaryColor = primaryColor
        )
        AboutSubPage.LEGAL_THANKS -> AboutDocumentPage(
            title = "Teşekkür ve Dua",
            sections = legalThanksSections(),
            primaryColor = primaryColor
        )
        AboutSubPage.LEGAL_LICENSES -> AboutDocumentPage(
            title = "Açık Kaynak Lisansı",
            sections = legalOpenSourceSections(),
            primaryColor = primaryColor
        )
    }
}

@Composable
private fun AboutMainPage(
    onNavigate: (AboutSubPage) -> Unit,
    primaryColor: Color
) {
    val context = LocalContext.current
    val view = LocalView.current
    val haptic = LocalHapticFeedback.current
    val currentLanguageLabel = remember { AppLanguageStore.getSelectedLanguageLabel(context) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("about_main_page"),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        // Highlight summary block (YouCut-inspired crisp white layout)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Reklamsız ve Çevrimdışı Modüler Uygulama",
                style = TextStyle(
                    fontFamily = FontFamily.Default,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFF334155)
                )
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Takvim & Not",
                    style = TextStyle(
                        fontFamily = VarelaFontFamily,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = OnSurfaceLight
                    )
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color(0xFF0F172A))
                        .padding(horizontal = 9.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "Sürüm ${BuildConfig.VERSION_NAME}",
                        style = TextStyle(
                            fontFamily = FontFamily.Default,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = PureWhite
                        )
                    )
                }
            }

            val highlights = listOf(
                "Reklamsız ve tamamen çevrimdışı kullanım altyapısı.",
                "Özelleştirilebilir tema, yazı tipi ve görünüm ayarları.",
                "Hızlı erişim çubuğu, yan menü ve akıllı arama modülü.",
                "Kişisel kayıtlar, notlar ve tam .zip yedekleme desteği."
            )

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                highlights.forEach { line ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Check,
                            contentDescription = null,
                            tint = primaryColor,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = line,
                            style = TextStyle(
                                fontFamily = FontFamily.Default,
                                fontSize = 15.sp,
                                lineHeight = 21.sp,
                                color = Color(0xFF1E293B)
                            )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(2.dp))

            Button(
                onClick = {
                    AppHaptics.performClick(view, haptic)
                    shareDelailulApp(context)
                },
                shape = RoundedCornerShape(24.dp),
                colors = ButtonDefaults.buttonColors(containerColor = primaryColor),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("about_hero_share_button")
            ) {
                Icon(
                    imageVector = Icons.Outlined.Share,
                    contentDescription = null,
                    tint = PureWhite,
                    modifier = Modifier.size(19.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Arkadaşlarınla Paylaş",
                    style = TextStyle(
                        fontFamily = FontFamily.Default,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = PureWhite
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        AboutGroupHeader(title = "Genel", primaryColor = primaryColor)

        AboutMenuRow(
            icon = Icons.Outlined.Language,
            title = "Dil",
            subtitle = currentLanguageLabel,
            showChevron = true,
            onClick = { onNavigate(AboutSubPage.LANGUAGE) },
            testTag = "about_row_language"
        )

        AboutMenuRow(
            icon = Icons.AutoMirrored.Outlined.HelpOutline,
            title = "Sık Sorulan Sorular",
            showChevron = true,
            onClick = { onNavigate(AboutSubPage.FAQ) },
            testTag = "about_row_faq"
        )

        AboutMenuRow(
            icon = Icons.Outlined.Feedback,
            title = "Geribildirim",
            subtitle = AboutAppConfig.FEEDBACK_EMAIL.takeIf { it.isNotBlank() },
            showChevron = true,
            onClick = { onNavigate(AboutSubPage.FEEDBACK) },
            testTag = "about_row_feedback"
        )

        AboutMenuRow(
            icon = Icons.Outlined.Share,
            title = "Arkadaşlarınla paylaş",
            onClick = { shareDelailulApp(context) },
            testTag = "about_row_share"
        )

        AboutMenuRow(
            icon = Icons.Outlined.VolunteerActivism,
            title = "Geliştiriciye Destek Ol",
            subtitle = "Gönüllü katkı, mağaza puanı ve paylaşım",
            showChevron = true,
            onClick = { onNavigate(AboutSubPage.SUPPORT) },
            testTag = "about_row_support"
        )

        HorizontalDivider(
            modifier = Modifier.padding(vertical = 8.dp),
            thickness = 1.dp,
            color = Color(0xFFF1F5F9)
        )

        AboutGroupHeader(title = "Diğer", primaryColor = primaryColor)

        AboutMenuRow(
            icon = Icons.AutoMirrored.Outlined.MenuBook,
            title = "Yasal",
            showChevron = true,
            onClick = { onNavigate(AboutSubPage.LEGAL) },
            testTag = "about_row_legal"
        )

        AboutMenuRow(
            icon = Icons.Outlined.Info,
            title = "Takvim & Not ${BuildConfig.VERSION_NAME}",
            subtitle = if (AboutAppConfig.DEVELOPER_NAME.isNotBlank()) {
                "Geliştirici: ${AboutAppConfig.DEVELOPER_NAME} • Yapım ${BuildConfig.VERSION_CODE}"
            } else {
                "Sürüm ${BuildConfig.VERSION_NAME} (Yapım ${BuildConfig.VERSION_CODE})"
            },
            onClick = {
                Toast.makeText(
                    context,
                    "Takvim & Not • Sürüm ${BuildConfig.VERSION_NAME}",
                    Toast.LENGTH_SHORT
                ).show()
            },
            testTag = "about_row_version"
        )
    }
}

@Composable
private fun AboutLegalMenuPage(
    onNavigate: (AboutSubPage) -> Unit,
    primaryColor: Color
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("about_legal_menu_page"),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = primaryColor.copy(alpha = 0.06f),
            border = BorderStroke(1.dp, primaryColor.copy(alpha = 0.22f)),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp)
        ) {
            Text(
                text = "Uygulamaya ait özgün yazılım mimarisi, arayüz tasarımı ve modüller telif haklarına tabidir.",
                style = TextStyle(
                    fontFamily = FontFamily.Default,
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    color = Color(0xFF334155)
                ),
                modifier = Modifier.padding(14.dp)
            )
        }

        AboutMenuRow(
            icon = Icons.Outlined.Shield,
            title = "Gizlilik Politikası",
            showChevron = true,
            onClick = { onNavigate(AboutSubPage.LEGAL_PRIVACY) },
            testTag = "legal_row_privacy"
        )

        AboutMenuRow(
            icon = Icons.Outlined.Gavel,
            title = "Yasal",
            subtitle = "Yazılım ve tasarım hakları",
            showChevron = true,
            onClick = { onNavigate(AboutSubPage.LEGAL_COPYRIGHT) },
            testTag = "legal_row_copyright"
        )

        AboutMenuRow(
            icon = Icons.Outlined.FavoriteBorder,
            title = "Teşekkür",
            showChevron = true,
            onClick = { onNavigate(AboutSubPage.LEGAL_THANKS) },
            testTag = "legal_row_thanks"
        )

        AboutMenuRow(
            icon = Icons.AutoMirrored.Outlined.MenuBook,
            title = "Açık Kaynak Lisansı",
            showChevron = true,
            onClick = { onNavigate(AboutSubPage.LEGAL_LICENSES) },
            testTag = "legal_row_licenses"
        )
    }
}

@Composable
private fun AboutLanguagePage(primaryColor: Color) {
    val context = LocalContext.current
    val view = LocalView.current
    val haptic = LocalHapticFeedback.current
    var selectedCode by remember { mutableStateOf(AppLanguageStore.getSelectedLanguageCode(context)) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("about_language_page"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Uygulama Dili",
            style = TextStyle(
                fontFamily = FontFamily.Default,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = primaryColor
            )
        )

        AppLanguageStore.supportedLanguages.forEach { option ->
            val isSelected = selectedCode == option.code
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (isSelected) primaryColor.copy(alpha = 0.08f) else PureWhite)
                    .border(
                        width = 1.dp,
                        color = if (isSelected) primaryColor else Color(0xFFE2E8F0),
                        shape = RoundedCornerShape(12.dp)
                    )
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = ripple(color = primaryColor),
                        onClick = {
                            AppHaptics.performClick(view, haptic)
                            selectedCode = option.code
                            AppLanguageStore.setSelectedLanguageCode(context, option.code)
                        }
                    )
                    .padding(horizontal = 14.dp, vertical = 12.dp)
                    .testTag("language_option_${option.code}"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = option.nativeName,
                        style = TextStyle(
                            fontFamily = FontFamily.Default,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = if (isSelected) primaryColor else OnSurfaceLight
                        )
                    )
                    Text(
                        text = option.subtitle,
                        style = TextStyle(
                            fontFamily = FontFamily.Default,
                            fontSize = 13.5.sp,
                            color = Color(0xFF64748B)
                        )
                    )
                }
                if (isSelected) {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = "${option.nativeName} seçili",
                        tint = primaryColor,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        Surface(
            shape = RoundedCornerShape(12.dp),
            color = PureWhite,
            border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "Çoklu dil altyapısı hazırlanmıştır. Gelecek güncellemelerde yeni diller doğrudan bu alana bağlanacaktır.",
                style = TextStyle(
                    fontFamily = FontFamily.Default,
                    fontSize = 14.5.sp,
                    lineHeight = 21.sp,
                    color = Color(0xFF475569)
                ),
                modifier = Modifier.padding(14.dp)
            )
        }
    }
}

@Composable
private fun AboutFeedbackPage(primaryColor: Color) {
    val context = LocalContext.current
    val view = LocalView.current
    val haptic = LocalHapticFeedback.current
    @Suppress("DEPRECATION")
    val clipboard = LocalClipboardManager.current

    val devName = AboutAppConfig.DEVELOPER_NAME
    val feedbackEmail = AboutAppConfig.FEEDBACK_EMAIL

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("about_feedback_page"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Görüş ve Öneriler",
            style = TextStyle(
                fontFamily = FontFamily.Default,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = primaryColor
            )
        )

        Surface(
            shape = RoundedCornerShape(14.dp),
            color = PureWhite,
            border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Geliştirici Bilgileri",
                    style = TextStyle(
                        fontFamily = FontFamily.Default,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = OnSurfaceLight
                    )
                )
                Text(
                    text = if (devName.isNotBlank()) "Geliştirici: $devName" else "Geliştirici bilgisi yakında eklenecektir.",
                    style = TextStyle(
                        fontFamily = FontFamily.Default,
                        fontSize = 14.5.sp,
                        lineHeight = 20.sp,
                        color = Color(0xFF475569)
                    )
                )
                Text(
                    text = if (feedbackEmail.isNotBlank()) {
                        "E-posta: $feedbackEmail"
                    } else {
                        "İletişim e-postası yakında tanımlanacaktır."
                    },
                    style = TextStyle(
                        fontFamily = FontFamily.Default,
                        fontSize = 14.5.sp,
                        lineHeight = 20.sp,
                        color = if (feedbackEmail.isNotBlank()) primaryColor else Color(0xFF64748B)
                    )
                )
            }
        }

        if (feedbackEmail.isNotBlank()) {
            Button(
                onClick = {
                    AppHaptics.performClick(view, haptic)
                    val emailIntent = Intent(Intent.ACTION_SENDTO).apply {
                        data = Uri.parse("mailto:$feedbackEmail")
                        putExtra(Intent.EXTRA_SUBJECT, "Uygulama Geribildirim (${BuildConfig.VERSION_NAME})")
                    }
                    runCatching { context.startActivity(emailIntent) }
                        .onFailure {
                            Toast.makeText(context, "E-posta uygulaması bulunamadı.", Toast.LENGTH_SHORT).show()
                        }
                },
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = primaryColor),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("feedback_send_email_button")
            ) {
                Icon(
                    imageVector = Icons.Outlined.Feedback,
                    contentDescription = null,
                    tint = PureWhite,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "E-posta ile Geribildirim Gönder",
                    style = TextStyle(
                        fontFamily = FontFamily.Default,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = PureWhite
                    )
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(12.dp))
                    .background(PureWhite)
                    .border(1.dp, primaryColor.copy(alpha = 0.30f), RoundedCornerShape(12.dp))
                    .clickable {
                        AppHaptics.performClick(view, haptic)
                        clipboard.setText(AnnotatedString(feedbackEmail))
                        Toast.makeText(context, "E-posta adresi kopyalandı", Toast.LENGTH_SHORT).show()
                    }
                    .padding(horizontal = 14.dp, vertical = 12.dp)
                    .testTag("feedback_copy_email_button"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.ContentCopy,
                    contentDescription = null,
                    tint = primaryColor,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "E-posta Adresini Kopyala",
                    style = TextStyle(
                        fontFamily = FontFamily.Default,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.5.sp,
                        color = primaryColor
                    )
                )
            }
        }
    }
}

@Composable
private fun AboutWorkInfoPage(primaryColor: Color) {
    val quickFacts = listOf(
        "Tam Künye" to "Ebû Abdillâh Muhammed b. Süleymân b. Abdirrahmân b. Ebî Bekr el-Cezûlî es-Simlâlî eş-Şerîf el-Hasenî",
        "Doğum ve Memleket" to "Fas • Sûs Bölgesi (Cezûle Kabilesi)",
        "Vefat ve Kabri" to "H. 870 / M. 1465 • Merakeş (Yedi Ricâlden Biri)",
        "İlmî ve Tasavvufî Meşrep" to "Mâlikî Fakihi • Şâzilî Tarikatı (Cezûliyye Kolu)"
    )

    val biographySections = listOf(
        "Hayatı ve İlim Yolculuğu" to "İmam el-Cezûlî (rahimehullah), 15. yüzyılda Fas'ın güneyindeki Sûs bölgesinde ilim ve takva sahibi bir ailede dünyaya geldi. Soyu Peygamber Efendimiz'in (sallallâhu aleyhi ve sellem) torunu Hz. Hasan'a (radıyallâhu anh) dayanmaktadır. İlk tahsilini memleketinde aldıktan sonra dönemin büyük ilim merkezi Fâs şehrindeki Karaviyyîn Medresesi'ne giderek fıkıh, hadis ve kelâm ilimlerinde derinleşti. Ardından Şâzilî büyüklerinden Şeyh Ebû Abdillâh Muhammed b. Abdillâh el-Emğarî'ye intisap edip uzun yıllar süren bir uzlet ve riyazet dönemine girdi.",
        "Eserin Telif Hikâyesi" to "Rivayete göre İmam el-Cezûlî, bir yolculuk sırasında namaz vakti yaklaştığında su çekmek için ipi olmayan derin bir kuyunun başına gelir. Kuyudan nasıl su çıkaracağını düşünürken küçük bir kız çocuğu kuyunun ağzına tükürünce su kendiliğinden yükselir ve kuyunun ağzına kadar taşar. Hayret içinde bunun sırrını soran İmam'a kız çocuğu, 'Peygamber Efendimiz'e çokça salavat getirmenin bereketiyle' cevabını verir. Bu hadise üzerine İmam el-Cezûlî, ümmetin kolayca ve düzenli biçimde salavat okuyabilmesi için 'Delâilü'l-Hayrât ve Meşâriku'l-Envâr fî Zikri's-Salâti ale'n-Nebiyyi'l-Muhtâr' eserini telif etmeye karar verir.",
        "Tefsir, Kıraat ve Salavat Mecmuası" to "Müellif, eserini kaleme alırken Fâs'taki Karaviyyîn kütüphanesindeki sahih rivayetlerden ve meşhur salavat metinlerinden istifade etti. Kısa sürede Endülüs'ten Osmanlı coğrafyasına, Anadolu'dan Hint alt kıtasına kadar İslam dünyasının her köşesinde en çok okunan, çoğaltılan ve şerh edilen salavat kitaplarından biri haline geldi.",
        "Vefatı ve Merakeş'e Nakli" to "Hicrî 870 (Miladî 1465) yılında Sûs bölgesindeki Afuğal'da sabah namazı vaktinde, secdedeyken ruhunu teslim etti. Vefatından yetmiş yedi yıl sonra naaşı Merakeş'e nakledildiğinde bedeninin ve kefeninin hiç bozulmadığı müşahede edildi. Bugün Merakeş'in 'Yedi Ricâli'nden (Seb'atü Ricâl) biri olarak ziyaret edilmektedir.",
        "Delâilü'l-Hayrât'ın 8 Günlük Tertibi" to "Eser, haftanın günlerine bölünmüş hikmetli bir tertibe sahiptir: Başlangıç duası, Esmâü'l-Hüsnâ (Allah'ın Güzel İsimleri), Esmâü'n-Nebî (Peygamber Efendimiz'in İsimleri), Niyet duası ve Pazartesi'den Pazar'a kadar uzanan günlük hiziblerin ardından Hatim Duası ile haftalık vird tamamlanır."
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("about_work_info_page"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Author Hero Card
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = primaryColor.copy(alpha = 0.06f),
            border = BorderStroke(1.dp, primaryColor.copy(alpha = 0.25f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "MÜELLİF VE ESER",
                    style = TextStyle(
                        fontFamily = FontFamily.Default,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.5.sp,
                        letterSpacing = 0.8.sp,
                        color = primaryColor
                    )
                )
                Text(
                    text = "İmam Muhammed b. Süleymân el-Cezûlî",
                    style = TextStyle(
                        fontFamily = VarelaFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 21.sp,
                        lineHeight = 27.sp,
                        color = OnSurfaceLight
                    )
                )
                Text(
                    text = "Delâilü'l-Hayrât ve Meşâriku'l-Envâr Müellifi (rahimehullah)",
                    style = TextStyle(
                        fontFamily = FontFamily.Default,
                        fontSize = 14.5.sp,
                        lineHeight = 20.sp,
                        color = Color(0xFF475569)
                    )
                )
            }
        }

        // Quick Identity & Life Facts Card
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = PureWhite,
            border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                quickFacts.forEachIndexed { index, (label, value) ->
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = label,
                            style = TextStyle(
                                fontFamily = FontFamily.Default,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.5.sp,
                                color = primaryColor
                            )
                        )
                        Text(
                            text = value,
                            style = TextStyle(
                                fontFamily = FontFamily.Default,
                                fontSize = 15.sp,
                                lineHeight = 21.sp,
                                color = OnSurfaceLight
                            )
                        )
                    }
                    if (index < quickFacts.lastIndex) {
                        HorizontalDivider(thickness = 1.dp, color = Color(0xFFF1F5F9))
                    }
                }
            }
        }

        // Detailed Biography & Work Sections
        biographySections.forEach { (heading, body) ->
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = PureWhite,
                border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = heading,
                        style = TextStyle(
                            fontFamily = FontFamily.Default,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = OnSurfaceLight
                        )
                    )
                    Text(
                        text = body,
                        style = TextStyle(
                            fontFamily = FontFamily.Default,
                            fontSize = 14.5.sp,
                            lineHeight = 22.sp,
                            color = Color(0xFF475569)
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun AboutFaqPage(primaryColor: Color) {
    AboutDocumentPage(
        title = "Sık Sorulan Sorular",
        sections = listOf(
            "Görünüm ve tema ayarları nereden değişir?" to "Ayarlar > Görünüm & Temalar bölümünden uygulama temasını, kart renklerini ve yazı tiplerini özelleştirebilirsiniz.",
            "Hatırlatıcılar neden toplu kapanıyor?" to "Ayarlar > Bildirimler içindeki Tüm Bildirimler anahtarı kurulu saatlerinizi silmeden tüm bildirimleri geçici olarak duraklatır. Tekrar açtığınızda kaldığı yerden devam eder.",
            "Kayıtlarım ve notlarım güvende mi?" to "Evet. Tüm kayıtlar, notlar ve ayarlar cihazınızda saklanır. Ayarlar > Yedekleme bölümünden tek dokunuşla tam yedek (.zip) alıp başka bir cihaza aktarabilirsiniz."
        ),
        primaryColor = primaryColor
    )
}

@Composable
private fun AboutDocumentPage(
    title: String,
    sections: List<Pair<String, String>>,
    primaryColor: Color
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("about_document_page"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = title,
            style = TextStyle(
                fontFamily = VarelaFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                color = primaryColor
            )
        )

        sections.forEach { (heading, body) ->
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = PureWhite,
                border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = heading,
                        style = TextStyle(
                            fontFamily = FontFamily.Default,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = OnSurfaceLight
                        )
                    )
                    Text(
                        text = body,
                        style = TextStyle(
                            fontFamily = FontFamily.Default,
                            fontSize = 14.5.sp,
                            lineHeight = 22.sp,
                            color = Color(0xFF475569)
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun AboutGroupHeader(
    title: String,
    primaryColor: Color
) {
    Text(
        text = title,
        style = TextStyle(
            fontFamily = FontFamily.Default,
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp,
            color = primaryColor
        ),
        modifier = Modifier.padding(horizontal = 4.dp, vertical = 6.dp)
    )
}

@Composable
private fun AboutMenuRow(
    icon: ImageVector,
    title: String,
    subtitle: String? = null,
    showChevron: Boolean = false,
    onClick: () -> Unit,
    testTag: String
) {
    val view = LocalView.current
    val haptic = LocalHapticFeedback.current

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(12.dp))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(color = Color(0xFF64748B)),
                onClick = {
                    AppHaptics.performClick(view, haptic)
                    onClick()
                }
            )
            .padding(horizontal = 6.dp, vertical = 12.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = title,
            tint = Color(0xFF1E293B),
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.width(18.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = TextStyle(
                    fontFamily = FontFamily.Default,
                    fontSize = 16.5.sp,
                    fontWeight = FontWeight.Medium,
                    color = OnSurfaceLight
                )
            )
            if (!subtitle.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = TextStyle(
                        fontFamily = FontFamily.Default,
                        fontSize = 13.5.sp,
                        color = Color(0xFF64748B)
                    )
                )
            }
        }
        if (showChevron) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = Color(0xFF94A3B8),
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

@Composable
private fun AboutSupportPage(primaryColor: Color) {
    val context = LocalContext.current
    val view = LocalView.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val lifecycleOwner = LocalLifecycleOwner.current
    val activity = remember(context) { context.findActivity() }

    val billingManager = remember(context) {
        SupportBillingManager(context = context, scope = scope)
    }
    val uiState by billingManager.uiState.collectAsState()

    DisposableEffect(billingManager) {
        billingManager.start()
        onDispose {
            billingManager.release()
        }
    }

    DisposableEffect(lifecycleOwner, billingManager) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                billingManager.onResumeCheck()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("about_support_page"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = primaryColor.copy(alpha = 0.06f),
            border = BorderStroke(1.dp, primaryColor.copy(alpha = 0.25f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "GÖNÜLLÜ DESTEK",
                    style = TextStyle(
                        fontFamily = FontFamily.Default,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.5.sp,
                        letterSpacing = 0.8.sp,
                        color = primaryColor
                    )
                )
                Text(
                    text = "Geliştiriciye Destek Ol",
                    style = TextStyle(
                        fontFamily = VarelaFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 21.sp,
                        lineHeight = 27.sp,
                        color = OnSurfaceLight
                    )
                )
                Text(
                    text = "Bu uygulama tamamen ücretsiz ve reklamsızdır. Bir hayır duanız en büyük destektir; dilerseniz geliştirme ve bakım süreçlerine gönüllü olarak katkıda bulunabilirsiniz.",
                    style = TextStyle(
                        fontFamily = FontFamily.Default,
                        fontSize = 14.5.sp,
                        lineHeight = 21.sp,
                        color = Color(0xFF475569)
                    )
                )
            }
        }

        uiState.thankYouMessage?.let { message ->
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = primaryColor.copy(alpha = 0.10f),
                border = BorderStroke(1.dp, primaryColor.copy(alpha = 0.40f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("support_thank_you_banner")
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = null,
                        tint = primaryColor,
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        text = message,
                        style = TextStyle(
                            fontFamily = FontFamily.Default,
                            fontSize = 14.5.sp,
                            fontWeight = FontWeight.Medium,
                            lineHeight = 20.sp,
                            color = OnSurfaceLight
                        ),
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        uiState.pendingMessage?.let { message ->
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color(0xFFFFFBEB),
                border = BorderStroke(1.dp, Color(0xFFFDE68A)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("support_pending_banner")
            ) {
                Text(
                    text = message,
                    style = TextStyle(
                        fontFamily = FontFamily.Default,
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                        color = Color(0xFF92400E)
                    ),
                    modifier = Modifier.padding(14.dp)
                )
            }
        }

        uiState.errorMessage?.let { message ->
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color(0xFFFEF2F2),
                border = BorderStroke(1.dp, Color(0xFFFECACA)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("support_error_banner")
            ) {
                Text(
                    text = message,
                    style = TextStyle(
                        fontFamily = FontFamily.Default,
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                        color = Color(0xFF991B1B)
                    ),
                    modifier = Modifier.padding(14.dp)
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Gönüllü Katkı Paketleri",
                style = TextStyle(
                    fontFamily = FontFamily.Default,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = primaryColor
                )
            )
            Row(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(enabled = !uiState.isLoading) {
                        AppHaptics.performClick(view, haptic)
                        billingManager.clearStatusMessages()
                        billingManager.refresh()
                    }
                    .padding(horizontal = 8.dp, vertical = 6.dp)
                    .testTag("support_refresh_button"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Refresh,
                    contentDescription = "Paketleri yenile",
                    tint = primaryColor,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "Yenile",
                    style = TextStyle(
                        fontFamily = FontFamily.Default,
                        fontWeight = FontWeight.Medium,
                        fontSize = 13.5.sp,
                        color = primaryColor
                    )
                )
            }
        }

        if (uiState.isLoading) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = PureWhite,
                border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = primaryColor,
                        strokeWidth = 2.2.dp
                    )
                    Text(
                        text = "Google Play destek paketleri kontrol ediliyor...",
                        style = TextStyle(
                            fontFamily = FontFamily.Default,
                            fontSize = 14.sp,
                            color = Color(0xFF475569)
                        )
                    )
                }
            }
        }

        uiState.tiers.forEach { tier ->
            val canPurchase = tier.isAvailableInPlay && activity != null && !uiState.isPurchaseBusy
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = PureWhite,
                border = BorderStroke(
                    width = 1.dp,
                    color = if (tier.isAvailableInPlay) primaryColor.copy(alpha = 0.28f) else Color(0xFFE2E8F0)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(14.dp))
                    .clickable(enabled = canPurchase) {
                        AppHaptics.performClick(view, haptic)
                        activity?.let { billingManager.launchSupportPurchase(it, tier.productId) }
                    }
                    .testTag("support_tier_${tier.productId}")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(primaryColor.copy(alpha = if (tier.isAvailableInPlay) 0.12f else 0.06f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.VolunteerActivism,
                            contentDescription = tier.title,
                            tint = if (tier.isAvailableInPlay) primaryColor else Color(0xFF94A3B8),
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = tier.title,
                            style = TextStyle(
                                fontFamily = FontFamily.Default,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.5.sp,
                                color = OnSurfaceLight
                            )
                        )
                        Text(
                            text = tier.description,
                            style = TextStyle(
                                fontFamily = FontFamily.Default,
                                fontSize = 13.5.sp,
                                lineHeight = 18.sp,
                                color = Color(0xFF64748B)
                            )
                        )
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                if (tier.isAvailableInPlay) primaryColor else Color(0xFFF1F5F9)
                            )
                            .padding(horizontal = 12.dp, vertical = 7.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = tier.formattedPrice ?: "Yakında",
                            style = TextStyle(
                                fontFamily = FontFamily.Default,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.5.sp,
                                color = if (tier.isAvailableInPlay) PureWhite else Color(0xFF64748B)
                            )
                        )
                    }
                }
            }
        }

        if (!uiState.isLoading && !uiState.hasAnyPlayProduct) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = PureWhite,
                border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("support_play_pending_card")
            ) {
                Text(
                    text = "Gönüllü katkı paketleri Google Play üzerinden uygulama yayınlanıp ürünler etkinleştirildiğinde otomatik olarak aktif olacaktır.",
                    style = TextStyle(
                        fontFamily = FontFamily.Default,
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                        color = Color(0xFF475569)
                    ),
                    modifier = Modifier.padding(14.dp)
                )
            }
        }

        HorizontalDivider(
            modifier = Modifier.padding(vertical = 4.dp),
            thickness = 1.dp,
            color = Color(0xFFF1F5F9)
        )

        Text(
            text = "Ücretsiz Destek Yolları",
            style = TextStyle(
                fontFamily = FontFamily.Default,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = primaryColor
            )
        )

        AboutMenuRow(
            icon = Icons.Outlined.StarOutline,
            title = "Google Play'de Puan Ver",
            subtitle = "Puan ve yorumunuz uygulamanın daha fazla kişiye ulaşmasına vesile olur",
            onClick = { openPlayStoreForRating(context) },
            testTag = "support_rate_app_row"
        )

        AboutMenuRow(
            icon = Icons.Outlined.Share,
            title = "Sevdiklerinle Paylaş",
            subtitle = "Hayra vesile olan, onu yapan gibidir",
            onClick = { shareDelailulApp(context) },
            testTag = "support_share_app_row"
        )
    }
}


private fun openPlayStoreForRating(context: Context) {
    val packageName = context.packageName
    val marketIntent = Intent(
        Intent.ACTION_VIEW,
        Uri.parse("market://details?id=$packageName")
    ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

    val webIntent = Intent(
        Intent.ACTION_VIEW,
        Uri.parse("https://play.google.com/store/apps/details?id=$packageName")
    ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

    val openedMarket = runCatching { context.startActivity(marketIntent) }.isSuccess
    if (!openedMarket) {
        runCatching { context.startActivity(webIntent) }
            .onFailure {
                Toast.makeText(
                    context,
                    "Google Play Store açılamadı.",
                    Toast.LENGTH_SHORT
                ).show()
            }
    }
}

private fun shareDelailulApp(context: Context) {
    val shareBody = buildString {
        append("Takvim & Not — Masaüstü saati, takvim ve kişisel notlarım.")
        if (AboutAppConfig.SHARE_STORE_URL.isNotBlank()) {
            append("\n")
            append(AboutAppConfig.SHARE_STORE_URL)
        }
    }
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, "Takvim & Not")
        putExtra(Intent.EXTRA_TEXT, shareBody)
    }
    runCatching {
        context.startActivity(Intent.createChooser(intent, "Uygulamayı Paylaş"))
    }
}

private fun legalPrivacySections(): List<Pair<String, String>> = listOf(
    "Tamamen Cihaz İçi Saklama" to "Bu uygulama hiçbir kişisel verinizi, geçmişinizi, notlarınızı veya oluşturduğunuz kayıtları harici bir sunucuya göndermez. Tüm veriler yalnızca sizin cihazınızda saklanır.",
    "Reklam ve Takip Yoktur" to "Uygulama içinde reklam ağı, analitik takip kodu veya kullanıcı profilleme mekanizması bulunmaz. Yalnızca talep ettiğiniz bildirimler için cihaz içi yerel alarm ve bildirim izni kullanılır.",
    "Yedekleme Kontrolü" to "Ayarlar > Yedekleme bölümünden oluşturduğunuz .zip yedek dosyalarının saklanması ve paylaşımı tamamen sizin kontrolünüzdedir."
)

private fun legalCopyrightSections(): List<Pair<String, String>> = listOf(
    "1. Özgün Tasarım ve Yazılım Modülleri" to "Uygulamaya geliştirilerek eklenen özgün yazılım mimarisi, kullanıcı arayüzü tasarımı ve aşağıdaki özel modüller telif haklarına tabidir:\n• Kes, Kopyala ve Yapıştır (Metin Seçim) Modülü ve özel tutamak sistemi\n• Göz Koruma Okuma Filtresi ve canlı renk/yoğunluk katmanı\n• Özelleştirilebilir Yan Menü ve Hızlı Erişim / Eylem Modülü\n• Tam Boy ve 16:9 Kart Kaydırma Tasarımı ve görsel derinlik düzeni\n• Sayfalı Okuyucu, Kişisel Not Sayfası ve Yedekleme Modülü",
    "2. Geliştirici ve İletişim" to if (AboutAppConfig.DEVELOPER_NAME.isNotBlank() || AboutAppConfig.FEEDBACK_EMAIL.isNotBlank()) {
        buildString {
            if (AboutAppConfig.DEVELOPER_NAME.isNotBlank()) append("Geliştirici: ${AboutAppConfig.DEVELOPER_NAME}\n")
            if (AboutAppConfig.FEEDBACK_EMAIL.isNotBlank()) append("İletişim: ${AboutAppConfig.FEEDBACK_EMAIL}")
        }.trim()
    } else {
        "Geliştirici unvanı ve resmî iletişim e-postası daha sonra bu alana eklenecektir."
    }
)

private fun legalThanksSections(): List<Pair<String, String>> = listOf(
    "Katkı ve Destek" to "Açık kaynak topluluğuna ve uygulamayı kullanan tüm kullanıcılara teşekkür ederiz."
)

private fun legalOpenSourceSections(): List<Pair<String, String>> = listOf(
    "Android & Jetpack Bileşenleri" to "Bu uygulama Android Jetpack Compose, Material 3, Room Persistence Library, Lifecycle, Coroutines ve Coil açık kaynak kütüphaneleri kullanılarak geliştirilmiştir (Apache License 2.0).",
    "Yazı Tipleri" to "Türkçe arayüzde Varela yazı tipi kullanılmaktadır."
)
