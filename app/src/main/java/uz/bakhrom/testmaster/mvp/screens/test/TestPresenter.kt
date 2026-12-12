package uz.bakhrom.testmaster.mvp.screens.test

import uz.bakhrom.testmaster.data.Answer
import uz.bakhrom.testmaster.data.Question
import uz.bakhrom.testmaster.data.Status
import uz.bakhrom.testmaster.repository.AppRepository

/**
 * Runs one attempt. [section] is a section index, or [MISTAKES] to practise the questions
 * answered wrongly before.
 */
class TestPresenter(
    private val view: TestContract.View,
    private val section: Int
) : TestContract.Presenter {

    private val repository = AppRepository
    private val questions: List<Question> =
        if (section == MISTAKES) repository.mistakes() else repository.sections[section].questions

    private var index = 0
    private var options: List<String> = emptyList()
    private var answered = false
    private var correct = 0
    private var wrong = 0
    private var skipped = 0

    /** Per question: 0 not reached, 1 correct, 2 wrong, 3 skipped. */
    private val states = IntArray(questions.size)
    private val answers = ArrayList<Answer>(questions.size)

    override fun start() {
        if (questions.isEmpty()) {
            view.close()
            return
        }
        if (section == MISTAKES) view.showHeader("", "")
        else repository.sections[section].let { view.showHeader(it.title, it.level) }
        show()
    }

    private fun show() {
        val question = questions[index]
        options = question.options.shuffled()
        answered = false
        view.showQuestion(index + 1, questions.size, question.text, options, repository.isSaved(question.id))
        view.showDots(states, index)
    }

    override fun choose(index: Int) {
        if (answered) return
        answered = true
        val question = questions[this.index]
        val right = options[index] == question.answer
        if (right) correct++ else wrong++
        repository.setStatus(question.id, if (right) Status.CORRECT else Status.WRONG)
        states[this.index] = if (right) 1 else 2
        answers.add(Answer(question, options[index]))
        view.showDots(states, this.index)
        view.showAnswer(options.indexOf(question.answer), index, question.explanation, this.index == questions.lastIndex)
    }

    override fun skip() {
        if (answered) return
        skipped++
        states[index] = 3
        answers.add(Answer(questions[index], null))
        // In mistakes practice a skipped question simply stays in the list.
        if (section != MISTAKES) repository.setStatus(questions[index].id, Status.SKIPPED)
        advance()
    }

    override fun next() {
        if (answered) advance()
    }

    private fun advance() {
        if (index < questions.lastIndex) {
            index++
            show()
        } else {
            repository.lastAttempt = answers
            val unlocked = if (section == MISTAKES) false else repository.saveResult(section, correct)
            view.showResult(section, correct, wrong, skipped, unlocked)
        }
    }

    override fun toggleSaved() {
        view.showSaved(repository.toggleSaved(questions[index].id))
    }

    override fun hasProgress() = index > 0 || answered

    companion object {
        const val MISTAKES = -1
    }
}
