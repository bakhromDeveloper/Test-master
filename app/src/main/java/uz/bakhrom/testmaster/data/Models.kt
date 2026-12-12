package uz.bakhrom.testmaster.data

/** One test question. The first option is always the correct one; screens shuffle them. */
data class Question(
    val id: String,
    val sectionIndex: Int,
    val text: String,
    val options: List<String>,
    val explanation: String
) {
    val answer: String get() = options[0]
}

data class Section(
    val index: Int,
    val level: String,
    val title: String,
    val questions: List<Question>
) {
    /** Correct answers needed to pass and unlock the next section (70%). */
    val passMark: Int get() = (questions.size * 7 + 9) / 10
}

/** What the player did with one question in the attempt that has just ended. */
data class Answer(val question: Question, val chosen: String?) {
    val skipped: Boolean get() = chosen == null
    val correct: Boolean get() = chosen == question.answer
}

data class LevelProgress(val level: String, val passed: Int, val total: Int)

enum class Status(val code: Int) {
    NONE(0), CORRECT(1), WRONG(2), SKIPPED(3);

    companion object {
        fun of(code: Int) = values().firstOrNull { it.code == code } ?: NONE
    }
}

data class Stats(
    val sectionsPassed: Int,
    val sectionsTotal: Int,
    val correct: Int,
    val wrong: Int,
    val skipped: Int,
    val questionsTotal: Int
) {
    val answered: Int get() = correct + wrong
    val accuracy: Int get() = if (answered == 0) 0 else correct * 100 / answered
}
