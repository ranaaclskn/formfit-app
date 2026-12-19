package com.ranaaclskn.formfit.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.unit.dp
import com.ranaaclskn.formfit.data.readAppFile
import com.ranaaclskn.formfit.data.writeAppFile
import com.ranaaclskn.formfit.model.EXERCISES

/** Uygulama bilgileri: mağaza ve gizlilik politikasında da aynı adresler kullanılır. */
object AppInfo {
    const val VERSION = "1.1.0"
    const val PRIVACY_URL = "https://ranaaclskn.github.io/formfit-app/privacy.html"
    const val SUPPORT_URL = "https://github.com/ranaaclskn/formfit-app/issues"
}

/** Sağlık uyarısı: ilk açılışta gösterilir, "Hakkında" sayfasında da yer alır. */
val HEALTH_NOTICE = listOf(
    "FormFit bir tıbbi cihaz değildir ve doktor, fizyoterapist ya da antrenör tavsiyesinin yerini tutmaz.",
    "Yeni bir egzersiz programına başlamadan önce, özellikle bir sağlık sorunun, sakatlığın ya da hamileliğin varsa doktoruna danış.",
    "Ağrı, baş dönmesi, nefes darlığı ya da göğüs ağrısı hissedersen hemen dur.",
    "Kamera analizi tahmine dayanır; ışık, açı ve kıyafete göre hatalı sonuç verebilir. Kendi bedenini dinle.",
    "Telefonu sağlam bir yere koy ve çevrende çarpabileceğin eşya olmadığından emin ol.",
)

private const val NOTICE_FILE = "health_notice_v1.txt"

/** Sağlık uyarısı daha önce kabul edildi mi? Dosya yoksa ilk açılıştır. */
fun healthNoticeAccepted(): Boolean = readAppFile(NOTICE_FILE) != null

/**
 * İlk açılışta bir kez gösterilen sağlık uyarısı. "Anladım" denince bir daha çıkmaz;
 * metin her zaman Hakkında sayfasından okunabilir.
 */
@Composable
fun HealthNoticeGate() {
    var show by remember { mutableStateOf(!healthNoticeAccepted()) }
    if (!show) return
    AlertDialog(
        onDismissRequest = {},
        containerColor = FfColors.Surface,
        title = { Text("BAŞLAMADAN ÖNCE", style = MaterialTheme.typography.headlineMedium) },
        text = {
            Column(
                Modifier.verticalScroll(rememberScrollState()),
            ) {
                HEALTH_NOTICE.forEach {
                    Row(Modifier.padding(bottom = 10.dp)) {
                        Text("•  ", color = FfColors.Accent)
                        Text(it, style = MaterialTheme.typography.bodyMedium, color = FfColors.TextSecondary)
                    }
                }
                Text(
                    "Kamera görüntün telefonundan dışarı çıkmaz ve hiçbir yere kaydedilmez.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = FfColors.Text,
                )
            }
        },
        confirmButton = {
            TextButton(onClick = {
                writeAppFile(NOTICE_FILE, "ok")
                show = false
            }) { Text("ANLADIM", color = FfColors.Accent, style = MaterialTheme.typography.labelLarge) }
        },
    )
}

/** Hakkında: sağlık uyarısı, gizlilik, sürüm ve lisanslar. */
@Composable
fun AboutScreen(onBack: () -> Unit) {
    val uri = LocalUriHandler.current
    Column(
        Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 28.dp),
    ) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            RoundIconButton(Icons.AutoMirrored.Filled.ArrowBack, "Geri", onBack)
        }
        ScreenHeader(
            "Sürüm ${AppInfo.VERSION}",
            "FORMFIT",
            "Kamerayla form koçu: ${EXERCISES.size} harekette doğru ve yanlış tekrarlarını sayar.",
        )
        SectionCard("Sağlık uyarısı", HEALTH_NOTICE, Bullet.CAUTION)
        SectionCard(
            "Gizlilik",
            listOf(
                "Vücut takibi tamamen telefonunda yapılır. Kamera görüntüsü kaydedilmez ve hiçbir yere gönderilmez.",
                "Antrenman geçmişin ve programların hesabına bağlı olarak güvenli şekilde saklanır; yalnızca sen erişebilirsin.",
                "Reklam, reklam kimliği ya da analiz aracı yoktur. Verilerin satılmaz ve paylaşılmaz.",
                "Hesabını ve tüm verilerini Hesabım sayfasından istediğin an silebilirsin.",
            ),
            Bullet.DOT,
        )
        Spacer(Modifier.height(6.dp))
        Column(Modifier.padding(horizontal = 20.dp)) {
            SecondaryButton("Gizlilik politikası", { uri.openUri(AppInfo.PRIVACY_URL) }, Modifier.fillMaxWidth())
            Spacer(Modifier.height(10.dp))
            SecondaryButton("Destek ve geri bildirim", { uri.openUri(AppInfo.SUPPORT_URL) }, Modifier.fillMaxWidth())
        }
        Spacer(Modifier.height(6.dp))
        SectionCard(
            "Lisanslar",
            listOf(
                "MediaPipe Pose Landmarker modeli ve kütüphanesi: Google, Apache 2.0 lisansı.",
                "Lato yazı tipi: Łukasz Dziedzic, SIL Open Font License 1.1.",
                "Firebase Android SDK: Google, Apache 2.0 lisansı.",
                "RevenueCat Purchases SDK: RevenueCat, MIT lisansı.",
                "Kotlin, Compose Multiplatform, AndroidX ve CameraX: Apache 2.0 lisansı.",
            ),
            Bullet.DOT,
        )
    }
}
