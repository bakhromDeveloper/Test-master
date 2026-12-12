package uz.bakhrom.testmaster.data

import android.content.Context

/** Everything the player has done, kept in SharedPreferences. */
class ProgressStore(context: Context) {
    private val prefs = context.getSharedPreferences("progress", Context.MODE_PRIVATE)

    fun status(questionId: String) = Status.of(prefs.getInt("q_$questionId", 0))

    fun setStatus(questionId: String, status: Status) {
        prefs.edit().putInt("q_$questionId", status.code).apply()
    }

    /** Best number of correct answers in one attempt, or -1 if the section was never finished. */
    fun best(section: Int) = prefs.getInt("best_$section", -1)

    fun setBest(section: Int, correct: Int) {
        prefs.edit().putInt("best_$section", correct).apply()
    }

    fun attempts(section: Int) = prefs.getInt("attempts_$section", 0)

    fun addAttempt(section: Int) {
        prefs.edit().putInt("attempts_$section", attempts(section) + 1).apply()
    }

    fun saved(): Set<String> = prefs.getStringSet("saved", emptySet()) ?: emptySet()

    fun isSaved(questionId: String) = saved().contains(questionId)

    /** Returns true if the question is saved after the call. */
    fun toggleSaved(questionId: String): Boolean {
        val set = HashSet(saved())
        val nowSaved = if (set.remove(questionId)) false else set.add(questionId)
        prefs.edit().putStringSet("saved", set).apply()
        return nowSaved
    }

    // ---- day streak: days in a row with at least one answered question ----
    fun streak(today: Long): Int {
        val last = prefs.getLong("last_day", -1)
        return if (last == today || last == today - 1) prefs.getInt("streak", 0) else 0
    }

    fun answeredToday(today: Long) =
        if (prefs.getLong("last_day", -1) == today) prefs.getInt("today_count", 0) else 0

    fun registerAnswer(today: Long) {
        val last = prefs.getLong("last_day", -1)
        val streak = when (last) {
            today -> prefs.getInt("streak", 1).coerceAtLeast(1)
            today - 1 -> prefs.getInt("streak", 0) + 1
            else -> 1
        }
        prefs.edit()
            .putLong("last_day", today)
            .putInt("streak", streak)
            .putInt("today_count", answeredToday(today) + 1)
            .apply()
    }

    fun reset() {
        prefs.edit().clear().apply()
    }
}
