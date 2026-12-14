# Play Console "Uygulama içeriği" formlarının cevapları

Play Console > Politika ve programlar > Uygulama içeriği. Her kartı aç, aşağıdaki gibi doldur.
Bu cevaplar uygulamanın koduna bakılarak hazırlandı (internet izni yok, reklam/analiz kütüphanesi yok).

## Gizlilik politikası
URL: `https://ranaaclskn.github.io/formfit-app/privacy.html`

## Reklamlar
"Uygulamamda reklam var mı?" → **Hayır**

## Uygulama erişimi
**Tüm işlevler özel erişim gerektirmeden kullanılabilir.** (Giriş/hesap yok.)

## İçerik derecelendirmesi (IARC anketi)
- E-posta: kendi e-postan
- Kategori: **Referans, Haberler veya Eğitim** değil → **"Diğer tüm uygulama türleri"** (All Other App Types)
- Şiddet, cinsellik, küfür, uyuşturucu, kumar: hepsi **Hayır**
- Kullanıcılar birbiriyle iletişim kurabiliyor mu / içerik paylaşabiliyor mu: **Hayır**
- Konum paylaşımı: **Hayır**
- Dijital satın alma: **Hayır**
- Beklenen sonuç: **3+ / PEGI 3 / Herkes**

## Hedef kitle ve içerik
- Hedef yaş grupları: **18 ve üzeri** (istersen 16-17'yi de ekle). 13 yaş altını SEÇME:
  seçersen "Aileler" politikası devreye girer, ek inceleme gerekir.
- Uygulama çocuklara hitap ediyor mu? → **Hayır**

## Veri güvenliği (Data safety)
1. "Uygulamanız gerekli kullanıcı veri türlerinden herhangi birini topluyor veya paylaşıyor mu?" → **Hayır**
   - Neden: Kamera görüntüsü sadece cihazda işlenir, hiçbir yere gönderilmez. Antrenman geçmişi
     sadece cihazda saklanır. Google'ın tanımına göre cihazdan çıkmayan veri "toplanmış" sayılmaz.
   - MediaPipe kütüphanesi normalde Google'a anonim kullanım istatistiği gönderir; bunu
     AndroidManifest.xml'de kapattık ve INTERNET iznini kaldırdık. Uygulama hiç internete çıkmaz.
     (Bu ayar geri alınırsa bu cevap da değişmeli: "Uygulama bilgileri ve performansı > Teşhis".)
2. Bu cevapla form kısa sürer; sonunda özet "Veri toplanmıyor / Veri paylaşılmıyor" olur.

## Sağlık uygulamaları beyanı (Health apps)
- **"Aktivite ve Fitness"** (Activity and fitness) seç.
- Tıbbi/klinik özellik, ilaç, hastalık yönetimi vb. SEÇME.

## Devlet uygulaması / Finansal özellikler / COVID
Hepsi **Hayır**.

## Haber uygulaması
**Hayır**.

## Hassas izinler
Kamera izni "hassas" listesinde değil, ek beyan gerekmez. Uygulama sadece CAMERA iznini ister.
