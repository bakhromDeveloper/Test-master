package uz.bakhrom.testmaster.repository

import android.content.Context
import uz.bakhrom.testmaster.data.Answer
import uz.bakhrom.testmaster.data.LevelProgress
import uz.bakhrom.testmaster.data.ProgressStore
import uz.bakhrom.testmaster.data.Question
import uz.bakhrom.testmaster.data.QuestionBank
import uz.bakhrom.testmaster.data.Section
import uz.bakhrom.testmaster.data.Stats
import uz.bakhrom.testmaster.data.Status

/** The question bank plus the player's progress. */
object AppRepository {
    lateinit var sections: List<Section>
        private set
    private lateinit var store: ProgressStore
    private lateinit var byId: Map<String, Question>

    fun init(context: Context) {
        sections = QuestionBank.load(context)
        store = ProgressStore(context)
        byId = sections.flatMap { it.questions }.associateBy { it.id }
    }

    // ---- locking: sections open strictly one after another ----
    fun isPassed(section: Int) = store.best(section) >= sections[section].passMark

    fun isUnlocked(section: Int) = section == 0 || isPassed(section - 1)

    fun best(section: Int) = store.best(section)

    fun attempts(section: Int) = store.attempts(section)

    /** 0..3 stars for the best attempt: 70%, 80%, 90%. */
    fun stars(section: Int): Int {
        val best = store.best(section)
        if (best < 0) return 0
        val percent = best * 100 / sections[section].questions.size
        return when {
            percent >= 90 -> 3
            percent >= 80 -> 2
            percent >= 70 -> 1
            else -> 0
        }
    }

    /** The section to continue with: the first one that is not passed yet. */
    fun currentSection(): Int {
        val index = sections.indices.firstOrNull { !isPassed(it) }
        return index ?: sections.lastIndex
    }

    fun allPassed() = sections.indices.all { isPassed(it) }

    // ---- answers ----
    fun status(questionId: String) = store.status(questionId)

    fun setStatus(questionId: String, status: Status) {
        store.setStatus(questionId, status)
        if (status == Status.CORRECT || status == Status.WRONG) store.registerAnswer(today())
    }

    /** The answers of the attempt that has just ended, for the review screen. */
    var lastAttempt: List<Answer> = emptyList()

    fun levelProgress(): List<LevelProgress> =
        sections.groupBy { it.level }.map { (level, list) ->
            LevelProgress(level, list.count { isPassed(it.index) }, list.size)
        }

    fun streak() = store.streak(today())

    fun answeredToday() = store.answeredToday(today())

    private fun today(): Long {
        val now = System.currentTimeMillis()
        return (now + java.util.TimeZone.getDefault().getOffset(now)) / 86_400_000L
    }

    /** Saves a finished attempt. Returns true if this attempt unlocked the next section. */
    fun saveResult(section: Int, correct: Int): Boolean {
        val wasPassed = isPassed(section)
        store.addAttempt(section)
        if (correct > store.best(section)) store.setBest(section, correct)
        return !wasPassed && isPassed(section) && section < sections.lastIndex
    }

    fun stats(): Stats {
        var correct = 0
        var wrong = 0
        var skipped = 0
        for (question in byId.values) {
            when (store.status(question.id)) {
                Status.CORRECT -> correct++
                Status.WRONG -> wrong++
                Status.SKIPPED -> skipped++
                Status.NONE -> Unit
            }
        }
        return Stats(sections.indices.count { isPassed(it) }, sections.size, correct, wrong, skipped, byId.size)
    }

    // ---- saved questions and mistakes ----
    fun isSaved(questionId: String) = store.isSaved(questionId)

    fun toggleSaved(questionId: String) = store.toggleSaved(questionId)

    fun savedQuestions(): List<Question> = ordered(store.saved().mapNotNull { byId[it] })

    fun mistakes(): List<Question> = ordered(byId.values.filter { store.status(it.id) == Status.WRONG })

    private fun ordered(list: List<Question>) =
        list.sortedWith(compareBy({ it.sectionIndex }, { it.id.substringAfter('_').toInt() }))

    fun reset() {
        store.reset()
        lastAttempt = emptyList()
    }
}
