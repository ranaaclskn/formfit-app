package com.ranaaclskn.formfit.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import com.ranaaclskn.formfit.data.AccountManager
import com.ranaaclskn.formfit.data.AccountState
import com.ranaaclskn.formfit.data.HistoryRepository
import kotlinx.coroutines.launch
import com.ranaaclskn.formfit.data.PlanRepository
import com.ranaaclskn.formfit.data.SettingsRepository
import com.ranaaclskn.formfit.data.newId
import com.ranaaclskn.formfit.data.runProgress
import com.ranaaclskn.formfit.model.exerciseById

private enum class Tab(val route: String, val title: String, val icon: ImageVector) {
    WORKOUT("workout", "Antrenman", Icons.Filled.FitnessCenter),
    PLANS("plans", "Programlar", Icons.Filled.CalendarMonth),
    LIBRARY("library", "Hareketler", Icons.Filled.VideoLibrary),
    HISTORY("history", "Geçmiş", Icons.Filled.History),
}

@Composable
fun App(startRoute: String = Tab.WORKOUT.route) {
    LaunchedEffect(Unit) {
        HistoryRepository.load()
        PlanRepository.load()
        AccountManager.start()
    }
    FormFitTheme {
        // İlk açılışta kısa tanıtım ve kurulum
        remember { SettingsRepository.load() }
        val settings by SettingsRepository.settings.collectAsState()
        if (!settings.onboardingDone) {
            OnboardingScreen(onDone = {})
            return@FormFitTheme
        }
        val account by AccountManager.state.collectAsState()
        when (account) {
            AccountState.Loading -> { AccountLoading(); return@FormFitTheme }
            AccountState.SignedOut -> { LoginRoute(); HealthNoticeGate(); return@FormFitTheme }
            else -> Unit
        }
        val signedIn = account as? AccountState.SignedIn
        val scope = rememberCoroutineScope()
        var showLimit by remember { mutableStateOf(false) }
        val nav = rememberNavController()
        /** Ücretsiz günlük hak kontrolünden sonra hareketi açar. */
        fun openExercise(exerciseId: String, go: () -> Unit) {
            scope.launch { if (AccountManager.requestExercise(exerciseId)) go() else showLimit = true }
        }
        val entry by nav.currentBackStackEntryAsState()
        val route = entry?.destination?.route
        val showBar = Tab.entries.any { it.route == route }
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            // Her ekran sistem çubuklarını kendisi ayarlar (antrenman ekranı kamerayı tam ekran gösterir)
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            bottomBar = { if (showBar) BottomBar(nav, route) },
        ) { padding ->
            NavHost(nav, startDestination = startRoute, modifier = Modifier.padding(padding)) {
                composable(Tab.WORKOUT.route) {
                    WorkoutHomeScreen(
                        // Önce günlük hak kontrolü, sonra hazırlık ekranı; kamera "Antrenmana başla" ile açılır
                        onStart = { id -> openExercise(id) { nav.navigate("prep/$id") } },
                        onSettings = { nav.navigate("settings") },
                        onBadges = { nav.navigate("badges") },
                        onAbout = { nav.navigate("about") },
                        freeUsedToday = signedIn?.takeIf { !it.isPro }?.let { AccountManager.usedToday(it) },
                        onUpgrade = { nav.navigate("pro/MENU") },
                        onAccount = if (signedIn != null) ({ nav.navigate("account") }) else null,
                    )
                }
                composable("account") {
                    AccountRoute(onBack = { nav.popBackStack() }, onUpgrade = { nav.navigate("pro/MENU") })
                }
                composable("pro/{reason}") { e ->
                    val reason = runCatching { ProReason.valueOf(e.savedStateHandle.get<String>("reason").orEmpty()) }.getOrDefault(ProReason.MENU)
                    ProRoute(reason, onClose = { nav.popBackStack() })
                }
                composable("about") {
                    AboutScreen(onBack = { nav.popBackStack() })
                }
                composable(Tab.PLANS.route) {
                    PlansScreen(
                        onOpen = { nav.navigate("plan/$it") },
                        onCreate = { nav.navigate("plan-edit/new") },
                        onRecommend = { nav.navigate("recommend") },
                    )
                }
                composable("recommend") {
                    // Yapay zekâ ile program Pro'ya özel
                    if (signedIn != null && !signedIn.isPro) {
                        ProRoute(ProReason.AI, onClose = { nav.popBackStack() })
                        return@composable
                    }
                    RecommendScreen(
                        onBack = { nav.popBackStack() },
                        onSaved = { nav.popBackStack() },
                    )
                }
                composable("plan/{id}") { e ->
                    val id = e.savedStateHandle.get<String>("id").orEmpty()
                    PlanDetailScreen(
                        planId = id,
                        onBack = { nav.popBackStack() },
                        onEdit = { nav.navigate("plan-edit/$id") },
                        onStart = { runId -> nav.navigate("plan-run/$id/$runId") },
                        onOpenRun = { runId -> nav.navigate("plan-run/$id/$runId") },
                        onStartFrom = { runId, index ->
                            nav.navigate("plan-run/$id/$runId")
                            val exerciseId = PlanRepository.find(id)?.items?.getOrNull(index)?.exerciseId
                            if (exerciseId == null) nav.navigate("plan-set/$id/$runId/$index")
                            else openExercise(exerciseId) { nav.navigate("plan-set/$id/$runId/$index") }
                        },
                    )
                }
                composable("plan-edit/{id}") { e ->
                    val id = e.savedStateHandle.get<String>("id").orEmpty()
                    PlanEditScreen(
                        planId = id.takeIf { it != "new" },
                        onDone = { planId, start ->
                            nav.popBackStack()
                            // Yeni program kaydedilince detayına git; "Kaydet ve başla" ise antrenmanı aç
                            if (id == "new") nav.navigate("plan/$planId")
                            if (start) nav.navigate("plan-run/$planId/${newId("run")}")
                        },
                        onCancel = { nav.popBackStack() },
                    )
                }
                composable("plan-run/{planId}/{runId}") { e ->
                    val planId = e.savedStateHandle.get<String>("planId").orEmpty()
                    val runId = e.savedStateHandle.get<String>("runId").orEmpty()
                    PlanRunScreen(
                        planId = planId,
                        runId = runId,
                        onBack = { nav.popBackStack() },
                        onStartSet = { index ->
                            val exerciseId = PlanRepository.find(planId)?.items?.getOrNull(index)?.exerciseId
                            if (exerciseId == null) nav.navigate("plan-set/$planId/$runId/$index")
                            else openExercise(exerciseId) { nav.navigate("plan-set/$planId/$runId/$index") }
                        },
                    )
                }
                composable("plan-set/{planId}/{runId}/{index}") { e ->
                    val planId = e.savedStateHandle.get<String>("planId").orEmpty()
                    val runId = e.savedStateHandle.get<String>("runId").orEmpty()
                    val index = e.savedStateHandle.get<String>("index")?.toIntOrNull() ?: 0
                    // Set numarası ekran açılırken bir kez hesaplanır
                    // Hareket de burada bulunur: program sonradan silinse bile ekran çökmez
                    val started = remember(planId, runId, index) {
                        val plan = PlanRepository.find(planId) ?: return@remember null
                        val item = plan.items.getOrNull(index) ?: return@remember null
                        val ex = exerciseById(item.exerciseId) ?: return@remember null
                        val done = runProgress(plan, runId, HistoryRepository.sessions.value).items.getOrNull(index)?.doneSets ?: 0
                        PlanContext(plan.id, plan.name, runId, index, done + 1, item.sets, item.reps, item.weightKg) to ex
                    }
                    if (started == null) {
                        // Program/hareket artık yoksa boş ekranda kalma, geri dön
                        LaunchedEffect(Unit) { nav.popBackStack() }
                        return@composable
                    }
                    val (context, ex) = started
                    WorkoutScreen(
                        exercise = ex,
                        onClose = { nav.popBackStack() },
                        onShowHowTo = { nav.navigate("exercise/${ex.id}") },
                        plan = context,
                    )
                }
                composable("settings") { SettingsScreen(onBack = { nav.popBackStack() }) }
                composable("badges") { BadgesScreen(onBack = { nav.popBackStack() }) }
                composable(Tab.LIBRARY.route) {
                    LibraryScreen(onOpen = { nav.navigate("exercise/$it") })
                }
                composable(Tab.HISTORY.route) {
                    HistoryScreen(onOpen = { nav.navigate("session/$it") })
                }
                composable("exercise/{id}") { e ->
                    val ex = exerciseById(e.savedStateHandle.get<String>("id").orEmpty()) ?: return@composable
                    ExerciseDetailScreen(
                        exercise = ex,
                        onBack = { nav.popBackStack() },
                        onStartWorkout = { openExercise(ex.id) { nav.navigate("session-live/${ex.id}") } },
                    )
                }
                composable("prep/{id}") { e ->
                    val ex = exerciseById(e.savedStateHandle.get<String>("id").orEmpty()) ?: return@composable
                    val sessions by HistoryRepository.sessions.collectAsState()
                    PrepScreen(
                        exercise = ex,
                        timesDone = sessions.count { it.exerciseId == ex.id },
                        onBack = { nav.popBackStack() },
                        onFullGuide = { nav.navigate("exercise/${ex.id}") },
                        onStart = { sets, reps -> nav.navigate("session-live/${ex.id}/$sets/$reps") },
                    )
                }
                composable("session-live/{id}") { e ->
                    val ex = exerciseById(e.savedStateHandle.get<String>("id").orEmpty()) ?: return@composable
                    WorkoutScreen(
                        exercise = ex,
                        onClose = { nav.popBackStack() },
                        onShowHowTo = { nav.navigate("exercise/${ex.id}") },
                    )
                }
                composable("session-live/{id}/{sets}/{reps}") { e ->
                    val ex = exerciseById(e.savedStateHandle.get<String>("id").orEmpty()) ?: return@composable
                    WorkoutScreen(
                        exercise = ex,
                        onClose = { nav.popBackStack() },
                        onShowHowTo = { nav.navigate("exercise/${ex.id}") },
                        freeSets = e.savedStateHandle.get<String>("sets")?.toIntOrNull(),
                        freeReps = e.savedStateHandle.get<String>("reps")?.toIntOrNull(),
                    )
                }
                composable("session/{id}") { e ->
                    SessionDetailScreen(
                        sessionId = e.savedStateHandle.get<String>("id").orEmpty(),
                        onBack = { nav.popBackStack() },
                    )
                }
            }
        }
        if (showLimit) {
            DailyLimitOverlay(
                onUpgrade = { showLimit = false; nav.navigate("pro/LIMIT") },
                onDismiss = { showLimit = false },
            )
        }
        // İlk açılışta bir kez: sağlık uyarısı (mağaza kuralları ve kullanıcı güvenliği için)
        HealthNoticeGate()
    }
}

@Composable
private fun BottomBar(nav: NavHostController, route: String?) {
    Column {
        HorizontalDivider(color = FfColors.Border)
        NavigationBar(containerColor = FfColors.Background, tonalElevation = 0.dp) {
            Tab.entries.forEach { tab ->
                NavigationBarItem(
                    selected = route == tab.route,
                    onClick = {
                        // Sekmeye basınca sayfa ilk haline döner: arama, filtre ve kaydırma sıfırlanır
                        nav.navigate(tab.route) {
                            popUpTo(nav.graph.id) { inclusive = true }
                        }
                    },
                    icon = { Icon(tab.icon, contentDescription = tab.title) },
                    label = { Text(tab.title.trUpper(), style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.6.sp), maxLines = 1) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = FfColors.OnAccent,
                        selectedTextColor = FfColors.Text,
                        indicatorColor = FfColors.Accent,
                        unselectedIconColor = FfColors.TextMuted,
                        unselectedTextColor = FfColors.TextMuted,
                    ),
                )
            }
        }
    }
}
