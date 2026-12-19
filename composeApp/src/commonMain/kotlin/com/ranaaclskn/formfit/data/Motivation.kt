package com.ranaaclskn.formfit.data

/** Yerel saate göre gün numarası (1970'ten beri). */
expect fun localDayNumber(epochMillis: Long): Long

/**
 * Şu anki seri: bugün ya da dün antrenman yapıldıysa geriye doğru kesintisiz gün sayısı.
 * Bugün henüz antrenman yapılmadıysa dünkü seri bozulmuş sayılmaz.
 */
fun currentStreak(sessionDays: Set<Long>, today: Long): Int {
    var day = when {
        today in sessionDays -> today
        today - 1 in sessionDays -> today - 1
        else -> return 0
    }
    var count = 0
    while (day in sessionDays) { count++; day-- }
    return count
}

/** Bugüne kadarki en uzun seri. */
fun bestStreak(sessionDays: Set<Long>): Int {
    var best = 0
    for (d in sessionDays) {
        if (d - 1 in sessionDays) continue // serinin başı değil
        var n = 0
        while (d + n in sessionDays) n++
        best = maxOf(best, n)
    }
    return best
}

data class Badge(
    val id: String,
    val title: String,
    val description: String,
    val current: Int,
    val target: Int,
) {
    val earned: Boolean get() = current >= target
    val progressText: String get() = if (earned) "Kazanıldı" else "${minOf(current, target)}/$target"
}

/** Geçmişe göre rozetler ve ilerlemeleri. */
fun badges(sessions: List<WorkoutSession>, dayOf: (Long) -> Long = ::localDayNumber): List<Badge> {
    val days = sessions.map { dayOf(it.startedAt) }.toSet()
    val correct = sessions.sumOf { it.correctCount }
    val perfect = sessions.count { it.reps.size >= 8 && it.incorrectCount == 0 }
    val best = bestStreak(days)
    return listOf(
        Badge("first", "İlk adım", "İlk antrenmanını tamamla", sessions.size, 1),
        Badge("ten", "İstikrarlı", "10 antrenman tamamla", sessions.size, 10),
        Badge("fifty", "Demir irade", "50 antrenman tamamla", sessions.size, 50),
        Badge("reps100", "Yüz doğru", "Toplam 100 doğru tekrar yap", correct, 100),
        Badge("reps1000", "Bin doğru", "Toplam 1000 doğru tekrar yap", correct, 1000),
        Badge("perfect", "Kusursuz set", "En az 8 tekrarlık bir seti hatasız bitir", perfect, 1),
        Badge("streak3", "Isınma serisi", "3 gün üst üste antrenman yap", best, 3),
        Badge("streak7", "Haftalık seri", "7 gün üst üste antrenman yap", best, 7),
        Badge("variety", "Çok yönlü", "10 farklı hareket dene", sessions.map { it.exerciseId }.distinct().size, 10),
        Badge("program", "Programa sadık", "Programından 10 set tamamla", sessions.count { it.planId != null }, 10),
    )
}
