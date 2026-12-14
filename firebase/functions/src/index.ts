/**
 * FormFit sunucu fonksiyonları (Firebase Cloud Functions, 2. nesil).
 *
 *  - claimExercise : ücretsiz kullanıcının günlük 3 hareket hakkını sayar (Pro ise sınırsız).
 *  - deleteAccount : kullanıcının tüm verisini ve hesabını kalıcı olarak siler.
 *
 * Bölge uygulamadaki ile aynı olmalı (Account.android.kt -> REGION).
 */
import { initializeApp } from "firebase-admin/app";
import { getAuth } from "firebase-admin/auth";
import { FieldValue, getFirestore } from "firebase-admin/firestore";
import { setGlobalOptions } from "firebase-functions/v2";
import { defineSecret } from "firebase-functions/params";
import { HttpsError, onCall } from "firebase-functions/v2/https";
import { logger } from "firebase-functions";

initializeApp();
setGlobalOptions({ region: "europe-west1", maxInstances: 10 });

const db = getFirestore();

/** Ücretsiz kullanıcının günde açabileceği farklı hareket sayısı (uygulamadaki FREE_DAILY_EXERCISES). */
export const FREE_DAILY_EXERCISES = 3;

/** RevenueCat gizli API anahtarı (sk_...). `firebase functions:secrets:set REVENUECAT_SECRET_KEY` ile girilir. */
const revenueCatKey = defineSecret("REVENUECAT_SECRET_KEY");

/** Türkiye saatiyle (UTC+3, yaz saati yok) gün: "2026-12-14". Uygulamadaki turkeyDay ile aynı. */
export function turkeyDay(epochMillis: number): string {
  return new Date(epochMillis + 3 * 60 * 60 * 1000).toISOString().slice(0, 10);
}

/** Bu hareket bugün açılabilir mi? Bugün açılanlar her zaman serbest. */
export function canOpenFree(todays: string[], exerciseId: string): boolean {
  return todays.includes(exerciseId) || new Set(todays).size < FREE_DAILY_EXERCISES;
}

/** Pro mu? Önce kayıtlı bitiş tarihine bakar, yoksa RevenueCat'e sorar ve sonucu saklar. */
async function isPro(uid: string, now: number): Promise<boolean> {
  const userRef = db.doc(`users/${uid}`);
  const cached = (await userRef.get()).get("proUntil");
  if (typeof cached === "number" && cached > now) return true;

  const key = revenueCatKey.value();
  if (!key) return false;
  try {
    const res = await fetch(`https://api.revenuecat.com/v1/subscribers/${encodeURIComponent(uid)}`, {
      headers: { Authorization: `Bearer ${key}` },
    });
    if (!res.ok) {
      logger.warn("RevenueCat cevabı başarısız", { status: res.status });
      return false;
    }
    const body = (await res.json()) as {
      subscriber?: { entitlements?: Record<string, { expires_date: string | null }> };
    };
    const pro = body.subscriber?.entitlements?.["pro"];
    if (!pro) return false;
    // Ömür boyu yetkide bitiş tarihi yok
    const until = pro.expires_date ? Date.parse(pro.expires_date) : now + 365 * 24 * 60 * 60 * 1000;
    await userRef.set({ proUntil: until }, { merge: true });
    return until > now;
  } catch (e) {
    logger.error("RevenueCat sorgusu hata verdi", e);
    return false;
  }
}

export const claimExercise = onCall({ secrets: [revenueCatKey] }, async (request) => {
  const uid = request.auth?.uid;
  if (!uid) throw new HttpsError("unauthenticated", "Giriş yapılmamış.");
  const exerciseId = request.data?.exerciseId;
  if (typeof exerciseId !== "string" || exerciseId.length === 0 || exerciseId.length > 64) {
    throw new HttpsError("invalid-argument", "Geçersiz hareket.");
  }

  const now = Date.now();
  const quotaRef = db.doc(`users/${uid}/quota/${turkeyDay(now)}`);
  const pro = await isPro(uid, now);

  return db.runTransaction(async (tx) => {
    const snap = await tx.get(quotaRef);
    const todays: string[] = (snap.get("exercises") as string[] | undefined) ?? [];
    const allowed = pro || canOpenFree(todays, exerciseId);
    if (allowed && !todays.includes(exerciseId)) {
      tx.set(quotaRef, { exercises: FieldValue.arrayUnion(exerciseId), updatedAt: now }, { merge: true });
      todays.push(exerciseId);
    }
    return { allowed, exercises: todays, pro };
  });
});

export const deleteAccount = onCall(async (request) => {
  const uid = request.auth?.uid;
  if (!uid) throw new HttpsError("unauthenticated", "Giriş yapılmamış.");
  // Antrenmanlar, programlar, günlük sayaç ve Pro kaydı
  await db.recursiveDelete(db.doc(`users/${uid}`));
  await getAuth().deleteUser(uid);
  logger.info("Hesap silindi", { uid });
  return { deleted: true };
});
