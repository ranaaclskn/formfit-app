# FormFit'i Google Play'de yayınlama rehberi

Bu rehber sadece senin yapabileceğin adımları sırayla anlatır. Kodla ilgili her şey hazır.

## 0. Önce bil: yeni hesaplarda 14 günlük test zorunlu

13 Kasım 2023'ten sonra açılan **kişisel** Play geliştirici hesaplarında, uygulama herkese
açılmadan önce **en az 12 test kullanıcısıyla, 14 gün kesintisiz kapalı test** yapılması zorunlu.
Ancak bundan sonra "Üretime erişim başvurusu" yapılabiliyor (Google ~7 günde cevaplıyor).
Yani en hızlı senaryo: bugün başlarsan yaklaşık 3 hafta sonra herkese açık yayın.

12 kişiyi şimdiden ayarla: arkadaşlar, aile, spor salonundaki tanıdıklar. Her birinin
**Android telefonu** ve bir **Gmail adresi** olmalı, 14 gün boyunca testten çıkmamalı.

## 1. Play Console hesabı (bir kez, ~25 USD)

1. https://play.google.com/console adresine git, Google hesabınla gir.
2. "Kişisel" hesap türünü seç, 25 USD kayıt ücretini öde.
3. Kimlik doğrulamasını tamamla (kimlik fotoğrafı + telefon doğrulaması; birkaç gün sürebilir).
4. Bir Android telefonda Play Console uygulamasıyla cihaz doğrulamasını yap (istenirse).

## 2. Gizlilik politikası sayfasını yayına al (1 dakika)

Gizlilik politikası depoda `docs/privacy.html` olarak hazır. GitHub Pages'i aç:

1. github.com/ranaaclskn/formfit-app > **Settings** > **Pages**
2. Source: **Deploy from a branch**, Branch: **main**, klasör: **/docs** > **Save**
3. Birkaç dakika sonra şu adres açılmalı: https://ranaaclskn.github.io/formfit-app/privacy.html

(Bu adım PR birleştirildikten sonra yapılmalı, çünkü docs/ klasörü main'e o zaman girer.)

## 3. Uygulamayı oluştur

Play Console > **Uygulama oluştur**:
- Uygulama adı: `FormFit: Kamerayla Form Koçu`
- Varsayılan dil: **Türkçe – tr-TR**
- Uygulama mı oyun mu: **Uygulama**
- Ücretsiz mi ücretli mi: **Ücretsiz** (sonradan ücretliye çevrilemez; ileride uygulama içi satın alma eklenebilir)
- Beyanları işaretle > Oluştur

## 4. Kontrol panelindeki görevleri doldur

Her formun cevabı `store/play-console-cevaplari.md` dosyasında. Mağaza metinleri
`store/play-listing.md`, görseller:
- Simge 512×512: `store/play-store-icon-512.png`
- Öne çıkan görsel 1024×500: `store/feature-graphic.png`
- Telefon ekran görüntüleri: `store/screenshots/` (5 adet, 1080×1920)

**Tavsiye:** Gerçek telefonda antrenman sırasında (iskelet çizgileri görünürken) 1-2 ekran
görüntüsü al ve listeye ilk sıraya ekle. Uygulamanın asıl gücü o ekran; bilgisayar
önizlemesinde kamera olmadığı için onu ben çekemedim.

## 5. İmza anahtarı

Senin için bir **yükleme anahtarı** (upload key) oluşturdum:
- Dosya: proje dosyalarında `play-store/formfit-upload.jks`
- Şifre: proje dosyalarında `play-store/ANAHTAR-SIFRESI.txt`

**Bunları güvenli bir yere yedekle** (ör. Google Drive'da özel klasör + şifre yöneticisi).
Play App Signing açık olduğu için asıl imza anahtarını Google saklar; bu dosyayı kaybedersen
Play Console'dan "yükleme anahtarını sıfırla" ile yenisini alabilirsin, uygulama kaybolmaz.

İlk yüklemede Play Console "Play Uygulama İmzalama" için onay ister: **Google tarafından
oluşturulan anahtarı kullan** (varsayılan) seçeneğini kabul et.

## 6. Kapalı test sürümü oluştur

1. Play Console > **Test et ve yayınla** > **Test** > **Kapalı test** > "Kanal oluştur" (ya da hazır "Alpha").
2. **Test kullanıcıları** sekmesi: e-posta listesi oluştur, 12+ kişinin Gmail adresini ekle.
3. **Yeni sürüm oluştur** > App bundle yükle: proje dosyalarındaki `play-store/FormFit-1.0.0-release.aab`
4. Sürüm notu (tr-TR): `İlk sürüm: kamerayla form kontrolü, 33 hareket, programlar ve ilerleme takibi.`
5. **Ülkeler/bölgeler:** Türkiye (uygulama şimdilik sadece Türkçe).
6. İncelemeye gönder. İlk inceleme birkaç gün sürebilir.
7. Onaylanınca "Test kullanıcıları" sekmesindeki **katılım bağlantısını** 12 kişiye gönder.
   Her biri bağlantıdan "Test kullanıcısı ol"a basıp uygulamayı Play'den kurmalı.

## 7. 14 gün sonra: üretime başvuru

Kontrol paneli > **Üretime erişim başvurusu**. Sorular: testi nasıl yaptın, ne geri bildirim
aldın, ne değiştirdin. Dürüst ve somut yaz (ör. "Kullanıcılar kamera yerleşimini zor buldu,
başlamadan önce yerleşim kontrolü ekledim"). Test sırasında testçilerden gerçekten geri
bildirim iste; Google etkileşimi de değerlendiriyor.

## 8. Yeni sürüm çıkarırken

Her yeni yüklemede `versionCode` artmalı. İki yol:
- **GitHub Actions (önerilen):** Depoda her push'ta otomatik AAB üretiliyor (Actions sekmesi >
  son çalıştırma > Artifacts). İmzalı olması için bir kez şu gizli değişkenleri ekle:
  Settings > Secrets and variables > Actions > New repository secret
  - `FORMFIT_KEYSTORE_BASE64`: jks dosyasının base64 hali (`base64 -w0 formfit-upload.jks` çıktısı; Mac'te `base64 -i formfit-upload.jks`)
  - `FORMFIT_KEYSTORE_PASSWORD`: şifre
  - `FORMFIT_KEY_ALIAS`: `upload`
  - `FORMFIT_KEY_PASSWORD`: şifre (aynı)
- **Bilgisayarda:** `keystore.properties.example` dosyasını `keystore.properties` olarak kopyala,
  bilgileri yaz, `./gradlew :composeApp:bundleRelease -PversionCode=2`.

## Sonra: iOS (App Store)

Gerekenler: Mac + Xcode, Apple Developer Program üyeliği (yıllık 99 USD).
Kod tarafında hazırlananlar: uygulama ikonu, gizlilik bildirimi (PrivacyInfo.xcprivacy),
şifreleme beyanı, sadece iPhone desteği. Yapman gerekenler:
1. `iosApp/project.yml` içindeki `DEVELOPMENT_TEAM` satırına Team ID'ni yaz.
2. `cd iosApp && xcodegen && pod install`, Xcode'da Product > Archive > App Store Connect'e yükle.
3. App Store Connect gizlilik etiketi: Google, MediaPipe kütüphanesinin anonim performans
   ölçümleri (kaç kare işlendi, ne kadar sürdü; görüntü değil) gönderdiğini ve bunun tüm
   platformlara yayılacağını söylüyor. Android'de bu gönderimi tamamen kapattım. iOS'ta resmi bir
   kapatma yolu yok; güvenli taraf için "Diagnostics > Performance Data: kullanıcıya bağlı değil,
   takip için kullanılmıyor" işaretle. iOS'a geçerken bunu birlikte yeniden kontrol ederiz.
