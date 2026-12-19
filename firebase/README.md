# FormFit sunucu tarafı (Firebase)

- `firestore.rules`: kim neyi okuyup yazabilir. Herkes yalnızca kendi `users/{uid}` verisine erişir;
  Pro bilgisi ve günlük hak sayacını yalnızca sunucu yazar.
- `functions/src/index.ts`:
  - `claimExercise`: ücretsiz kullanıcının günde 3 farklı hareket hakkını sayar (Türkiye saatiyle gece yarısı sıfırlanır).
  - `deleteAccount`: kullanıcının tüm verisini ve hesabını siler.

## Yükleme

Bilgisayarda (Node 22 gerekli):

```
cd firebase
npm ci --prefix functions
npx firebase-tools login
npx firebase-tools use --add          # Firebase projesini seç
npx firebase-tools functions:secrets:set REVENUECAT_SECRET_KEY   # RevenueCat yoksa "yok" yaz
npx firebase-tools deploy --only firestore:rules,firestore:indexes,functions
```

Ya da GitHub > Actions > **Firebase** > Run workflow (gerekli gizli değişkenler dosyanın başında yazıyor).

Fonksiyonlar `europe-west1` bölgesinde çalışır; uygulamadaki `Account.android.kt` > `REGION` ile aynı olmalı.
Cloud Functions için projenin **Blaze** planında olması gerekir; bu boyutta bir uygulama ücretsiz kotanın içinde kalır.
