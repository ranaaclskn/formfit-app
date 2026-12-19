# Play Console cevapları: sürüm 1.1 (hesap + Pro)

1.1 yüklenmeden ÖNCE bu kartları güncelle. 1.0 cevapları `play-console-cevaplari.md`'de; değişmeyen kartlar (reklam, içerik derecelendirmesi hariç dijital satın alma, sağlık beyanı vb.) aynen kalır.

## Gizlilik politikası
URL aynı: `https://ranaaclskn.github.io/formfit-app/privacy.html` (1.1 metni bu PR ile güncellendi).

## Uygulama erişimi
Artık giriş gerekiyor. **"Tüm işlevler veya bazı işlevler kısıtlı"** seç ve Google incelemesi için bir test hesabı ekle:
- Kullanıcı adı: Firebase'de açtığın bir test e-postası (ör. `inceleme.formfit@...`)
- Şifre: o hesabın şifresi
- Not: "E-posta ve şifreyle giriş yapın. Pro özellikleri için test hesabını Play Console > Lisans testi listesine ekledik."

## İçerik derecelendirmesi
"Dijital satın alma" sorusu artık **Evet** (uygulama içi abonelik). Anketi yeniden gönder; sonuç yine 3+ olmalı.

## Veri güvenliği (Data safety)
1. Veri topluyor veya paylaşıyor musunuz? → **Evet**
2. Tüm veriler aktarım sırasında şifreleniyor mu? → **Evet** (HTTPS / TLS)
3. Kullanıcılar veri silme isteğinde bulunabiliyor mu? → **Evet**
   - Hesap silme URL'si: `https://ranaaclskn.github.io/formfit-app/hesap-sil.html`
4. Toplanan veri türleri (hepsi: **Toplanıyor**, **Paylaşılmıyor**, **İsteğe bağlı değil (zorunlu)**, işleme **geçici değil**):

| Veri türü | Neden |
|---|---|
| Kişisel bilgiler › **E-posta adresi** | Hesap yönetimi, Uygulama işlevselliği |
| Kişisel bilgiler › **Ad** (yalnızca Google ile girişte) | Hesap yönetimi |
| Kişisel bilgiler › **Kullanıcı kimlikleri** | Hesap yönetimi, Uygulama işlevselliği |
| Sağlık ve fitness › **Fitness bilgileri** (antrenman, tekrar, form hataları) | Uygulama işlevselliği |
| Finansal bilgiler › **Satın alma geçmişi** | Uygulama işlevselliği (Pro'nun açılması) |

   - "Paylaşılıyor" İŞARETLEME: Firebase ve RevenueCat bizim adımıza veri işleyen hizmet sağlayıcılar; Google'ın tanımına göre bu "paylaşım" sayılmaz.
   - Kamera görüntüsü, konum, kişiler, fotoğraflar, ses, cihaz kimliği, uygulama etkinliği, teşhis: **toplanmıyor**.
5. Özet ekranında "Veriler şifrelenir · Verileri silebilirsiniz" görünmeli.

## Hesap silme (ayrı kart: "Veri silme")
- Uygulama içinde hesap oluşturuluyor mu? → **Evet**
- Silme bağlantısı: `https://ranaaclskn.github.io/formfit-app/hesap-sil.html`

## Finansal özellikler
Hâlâ **Hayır** (uygulama içi abonelik "finansal özellik" sayılmaz).

## Abonelik
Para kazanma › Ürünler › Abonelikler:
- Ürün kimliği: `formfit_pro`, adı "FormFit Pro"
- Temel planlar: `aylik` (1 ay, otomatik yenilenir) ve `yillik` (1 yıl, otomatik yenilenir)
- İsteğe bağlı: yıllık plana 7 günlük ücretsiz deneme teklifi
