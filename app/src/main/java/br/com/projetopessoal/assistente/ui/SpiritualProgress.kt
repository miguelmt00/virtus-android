package br.com.projetopessoal.assistente.ui

import android.content.Context
import java.time.LocalDate
import java.time.temporal.WeekFields
import java.util.Locale
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import androidx.glance.appwidget.updateAll

internal data class SpiritualProgressSnapshot(
    val currentStreak: Int,
    val longestStreak: Int,
    val daysThisWeek: Int,
    val daysLast7Days: Int,
    val checkedInToday: Boolean,
    val weekActivity: List<Boolean>
)

internal object SpiritualProgressStore {
    private const val PREFS = "virtus_spiritual_progress"
    private const val DATES_KEY = "activity_dates"

    fun recordToday(context: Context, activity: String): SpiritualProgressSnapshot {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val today = LocalDate.now().toString()
        val dates = prefs.getStringSet(DATES_KEY, emptySet()).orEmpty().toMutableSet()
        dates.add(today)
        val activities = prefs.getStringSet("activities_$today", emptySet()).orEmpty().toMutableSet()
        activities.add(activity)
        prefs.edit()
            .putStringSet(DATES_KEY, dates)
            .putStringSet("activities_$today", activities)
            .commit()
        CoroutineScope(Dispatchers.IO).launch {
            VirtusHomeWidget().updateAll(context.applicationContext)
        }
        val snapshot = snapshot(context)
        prefs.edit().putInt("longest_streak", maxOf(snapshot.longestStreak, snapshot.currentStreak)).apply()
        return snapshot(context)
    }

    fun snapshot(context: Context): SpiritualProgressSnapshot {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val dates = prefs.getStringSet(DATES_KEY, emptySet()).orEmpty()
            .mapNotNull { runCatching { LocalDate.parse(it) }.getOrNull() }
            .toSet()
        val today = LocalDate.now()
        val anchor = when {
            today in dates -> today
            today.minusDays(1) in dates -> today.minusDays(1)
            else -> null
        }
        var streak = 0
        if (anchor != null) {
            var cursor: LocalDate = anchor ?: today
            while (cursor in dates) {
                streak++
                cursor = cursor.minusDays(1)
            }
        }
        val weekFields = WeekFields.of(Locale("pt", "BR"))
        val startOfWeek = today.with(weekFields.dayOfWeek(), 1)
        val daysThisWeek = dates.count { !it.isBefore(startOfWeek) && !it.isAfter(today) }
        val sevenDaysAgo = today.minusDays(6)
        val daysLast7Days = dates.count { !it.isBefore(sevenDaysAgo) && !it.isAfter(today) }
        val longest = maxOf(prefs.getInt("longest_streak", 0), streak)
        return SpiritualProgressSnapshot(
            currentStreak = streak,
            longestStreak = longest,
            daysThisWeek = daysThisWeek,
            daysLast7Days = daysLast7Days,
            checkedInToday = today in dates,
            weekActivity = (0..6).map { offset -> startOfWeek.plusDays(offset.toLong()) in dates }
        )
    }
}
