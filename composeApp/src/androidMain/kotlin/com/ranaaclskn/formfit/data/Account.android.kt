package com.ranaaclskn.formfit.data

import android.content.Intent
import android.net.Uri
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.NoCredentialException
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.functions.FirebaseFunctions
import com.ranaaclskn.formfit.BuildConfig
import com.revenuecat.purchases.CustomerInfo
import com.revenuecat.purchases.Package
import com.revenuecat.purchases.PackageType
import com.revenuecat.purchases.PurchaseParams
import com.revenuecat.purchases.Purchases
import com.revenuecat.purchases.PurchasesConfiguration
import com.revenuecat.purchases.PurchasesException
import com.revenuecat.purchases.PurchasesTransactionException
import com.revenuecat.purchases.awaitCustomerInfo
import com.revenuecat.purchases.awaitLogIn
import com.revenuecat.purchases.awaitLogOut
import com.revenuecat.purchases.awaitOfferings
import com.revenuecat.purchases.awaitPurchase
import com.revenuecat.purchases.awaitRestore
import kotlinx.coroutines.tasks.await
import kotlinx.serialization.json.Json

/** Firebase yapılandırılmışsa (google-services.json ile derlendiyse) hesap altyapısı. */
actual fun createAccountBackend(): AccountBackend? {
    val ctx = AndroidContext.app
    if (FirebaseApp.getApps(ctx).isEmpty() && FirebaseApp.initializeApp(ctx) == null) return null
    return FirebaseAccountBackend()
}

/** Sunucu fonksiyonlarının bölgesi (functions/ klasöründeki ile aynı olmalı). */
private const val REGION = "europe-west1"
/** RevenueCat'te Pro yetkisinin kimliği. */
private const val ENTITLEMENT = "pro"

private class FirebaseAccountBackend : AccountBackend {
    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()
    private val functions = FirebaseFunctions.getInstance(REGION)
    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }

    private fun FirebaseUser.info() = UserInfo(uid, email.orEmpty(), displayName?.takeIf { it.isNotBlank() })

    override fun currentUser(): UserInfo? = auth.currentUser?.info()?.also { configureBilling(it.uid) }

    private fun uid(): String = auth.currentUser?.uid ?: throw AccountException("Oturum kapanmış. Lütfen tekrar giriş yap.")
    private fun userDoc() = db.collection("users").document(uid())

    /** Firebase hatalarını kullanıcıya gösterilecek Türkçe mesaja çevirir. */
    private suspend fun <T> friendly(block: suspend () -> T): T = try {
        block()
    } catch (e: AccountException) {
        throw e
    } catch (e: FirebaseAuthWeakPasswordException) {
        throw AccountException("Şifre çok zayıf. En az 8 karakter kullan.")
    } catch (e: FirebaseAuthUserCollisionException) {
        throw AccountException("Bu e-posta ile zaten bir hesap var. Giriş yapmayı dene.")
    } catch (e: FirebaseAuthInvalidUserException) {
        throw AccountException("Bu e-posta ile kayıtlı bir hesap bulunamadı.")
    } catch (e: FirebaseAuthInvalidCredentialsException) {
        throw AccountException("E-posta ya da şifre hatalı.")
    } catch (e: FirebaseNetworkException) {
        throw AccountException("İnternet bağlantısı yok. Bağlanıp tekrar dene.")
    } catch (e: FirebaseTooManyRequestsException) {
        throw AccountException("Çok fazla deneme yapıldı. Biraz bekleyip tekrar dene.")
    } catch (e: Exception) {
        throw AccountException("Bir sorun oluştu, lütfen tekrar dene.")
    }

    override suspend fun signInEmail(email: String, password: String): UserInfo = friendly {
        auth.signInWithEmailAndPassword(email, password).await().user!!.info()
    }.also { configureBilling(it.uid) }

    override suspend fun register(email: String, password: String): UserInfo = friendly {
        auth.createUserWithEmailAndPassword(email, password).await().user!!.info()
    }.also { configureBilling(it.uid) }

    override suspend fun signInGoogle(): UserInfo {
        val activity = AndroidContext.activity?.get() ?: throw AccountException("Bir sorun oluştu, lütfen tekrar dene.")
        val ctx = AndroidContext.app
        // google-services eklentisinin ürettiği "web istemci kimliği"
        val resId = ctx.resources.getIdentifier("default_web_client_id", "string", ctx.packageName)
        if (resId == 0) throw AccountException("Google ile giriş henüz ayarlanmadı.")
        val option = GetGoogleIdOption.Builder()
            .setServerClientId(ctx.getString(resId))
            .setFilterByAuthorizedAccounts(false)
            .build()
        val credential = try {
            CredentialManager.create(activity)
                .getCredential(activity, GetCredentialRequest.Builder().addCredentialOption(option).build())
                .credential
        } catch (e: GetCredentialCancellationException) {
            throw AccountException("") // kullanıcı vazgeçti: mesaj gösterme
        } catch (e: NoCredentialException) {
            throw AccountException("Telefonda bir Google hesabı bulunamadı.")
        } catch (e: Exception) {
            throw AccountException("Google ile giriş yapılamadı. Tekrar dene.")
        }
        if (credential !is CustomCredential || credential.type != GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
            throw AccountException("Google ile giriş yapılamadı. Tekrar dene.")
        }
        val idToken = GoogleIdTokenCredential.createFrom(credential.data).idToken
        return friendly {
            auth.signInWithCredential(GoogleAuthProvider.getCredential(idToken, null)).await().user!!.info()
        }.also { configureBilling(it.uid) }
    }

    override suspend fun sendPasswordReset(email: String) = friendly {
        if (email.isBlank()) throw AccountException("Önce e-posta adresini yaz.")
        auth.setLanguageCode("tr")
        auth.sendPasswordResetEmail(email).await()
        Unit
    }

    override suspend fun signOut() {
        if (billingReady && Purchases.isConfigured) runCatching { Purchases.sharedInstance.awaitLogOut() }
        auth.signOut()
    }

    override suspend fun deleteAccount() = friendly {
        functions.getHttpsCallable("deleteAccount").call().await()
        Unit
    }

    // ------------------------------------------------------------ veri

    override suspend fun fetchSessions(): List<WorkoutSession> = friendly {
        userDoc().collection("sessions").get().await().documents.mapNotNull { d ->
            d.getString("json")?.let { runCatching { json.decodeFromString<WorkoutSession>(it) }.getOrNull() }
        }
    }

    override suspend fun putSessions(sessions: List<WorkoutSession>) {
        if (sessions.isEmpty()) return
        friendly {
            val col = userDoc().collection("sessions")
            // Firestore tek yazmada en fazla 500 işlem kabul eder
            sessions.chunked(400).forEach { chunk ->
                val batch = db.batch()
                chunk.forEach { s ->
                    batch.set(col.document(s.id), mapOf("json" to json.encodeToString(s), "startedAt" to s.startedAt))
                }
                batch.commit().await()
            }
        }
    }

    override suspend fun deleteSession(id: String) = friendly {
        userDoc().collection("sessions").document(id).delete().await()
        Unit
    }

    override suspend fun fetchPlans(): String? = friendly {
        userDoc().collection("data").document("plans").get().await().getString("json")
    }

    override suspend fun putPlans(json: String) = friendly {
        userDoc().collection("data").document("plans")
            .set(mapOf("json" to json, "updatedAt" to System.currentTimeMillis())).await()
        Unit
    }

    // ------------------------------------------------------------ günlük hak

    override suspend fun claimExercise(exerciseId: String): ClaimResponse = friendly {
        val result = functions.getHttpsCallable("claimExercise").call(mapOf("exerciseId" to exerciseId)).await()
        val data = result.getData() as? Map<*, *> ?: throw AccountException("Bir sorun oluştu, lütfen tekrar dene.")
        ClaimResponse(
            allowed = data["allowed"] == true,
            exerciseIds = (data["exercises"] as? List<*>)?.filterIsInstance<String>().orEmpty(),
        )
    }

    override suspend fun todaysExercises(): List<String> = friendly {
        val doc = userDoc().collection("quota").document(turkeyDay(System.currentTimeMillis())).get().await()
        (doc.get("exercises") as? List<*>)?.filterIsInstance<String>().orEmpty()
    }

    // ------------------------------------------------------------ Pro

    override val billingReady: Boolean get() = BuildConfig.REVENUECAT_KEY.isNotBlank()

    private fun configureBilling(uid: String) {
        if (!billingReady) return
        if (!Purchases.isConfigured) {
            Purchases.configure(PurchasesConfiguration.Builder(AndroidContext.app, BuildConfig.REVENUECAT_KEY).appUserID(uid).build())
        }
    }

    private suspend fun ensureBillingUser() {
        configureBilling(uid())
        if (Purchases.sharedInstance.appUserID != uid()) Purchases.sharedInstance.awaitLogIn(uid())
    }

    private fun CustomerInfo.pro() = entitlements[ENTITLEMENT]?.isActive == true

    override suspend fun isPro(): Boolean {
        if (!billingReady) return false
        ensureBillingUser()
        return Purchases.sharedInstance.awaitCustomerInfo().pro()
    }

    private suspend fun packages(): Pair<Package?, Package?> {
        ensureBillingUser()
        val offering = Purchases.sharedInstance.awaitOfferings().current ?: return null to null
        return offering.availablePackages.firstOrNull { it.packageType == PackageType.MONTHLY } to
            offering.availablePackages.firstOrNull { it.packageType == PackageType.ANNUAL }
    }

    override suspend fun prices(): ProPrices? {
        if (!billingReady) return null
        val (monthly, yearly) = packages()
        if (monthly == null || yearly == null) return null
        val m = monthly.product.price
        val y = yearly.product.price
        val saving = if (m.amountMicros > 0) 100 - (y.amountMicros * 100 / (m.amountMicros * 12)) else 0
        return ProPrices(
            monthly = m.formatted,
            yearly = y.formatted,
            yearlyPerMonth = yearly.product.pricePerMonth()?.formatted ?: y.formatted,
            yearlySaving = if (saving >= 5) "%$saving İNDİRİM" else null,
        )
    }

    override suspend fun buy(plan: ProPlan): Boolean {
        if (!billingReady) throw AccountException("Pro satın alma çok yakında.")
        val activity = AndroidContext.activity?.get() ?: throw AccountException("Bir sorun oluştu, lütfen tekrar dene.")
        val (monthly, yearly) = packages()
        val pkg = (if (plan == ProPlan.MONTHLY) monthly else yearly)
            ?: throw AccountException("Abonelik şu an yüklenemedi. Biraz sonra tekrar dene.")
        return try {
            Purchases.sharedInstance.awaitPurchase(PurchaseParams.Builder(activity, pkg).build()).customerInfo.pro()
        } catch (e: PurchasesTransactionException) {
            if (e.userCancelled) false else throw AccountException("Satın alma tamamlanamadı: ${e.error.message}")
        } catch (e: PurchasesException) {
            throw AccountException("Satın alma tamamlanamadı: ${e.error.message}")
        }
    }

    override suspend fun restorePurchases(): Boolean {
        if (!billingReady) return false
        ensureBillingUser()
        return try {
            Purchases.sharedInstance.awaitRestore().pro()
        } catch (e: PurchasesException) {
            throw AccountException("Satın alımlar geri yüklenemedi. Tekrar dene.")
        }
    }

    override fun openSubscriptionSettings() {
        val ctx = AndroidContext.app
        val uri = Uri.parse("https://play.google.com/store/account/subscriptions?package=${ctx.packageName}")
        ctx.startActivity(Intent(Intent.ACTION_VIEW, uri).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }
}
