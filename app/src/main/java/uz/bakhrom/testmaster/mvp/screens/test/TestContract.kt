package uz.bakhrom.testmaster.mvp.screens.test

interface TestContract {
    interface View {
        fun showHeader(title: String, level: String)
        fun showQuestion(number: Int, total: Int, text: String, options: List<String>, saved: Boolean)
        fun showAnswer(correctIndex: Int, chosenIndex: Int, explanation: String, last: Boolean)
        fun showSaved(saved: Boolean)
        fun showDots(states: IntArray, current: Int)
        fun showResult(section: Int, correct: Int, wrong: Int, skipped: Int, unlockedNext: Boolean)
        fun close()
    }

    interface Presenter {
        fun start()
        fun choose(index: Int)
        fun skip()
        fun next()
        fun toggleSaved()
        fun hasProgress(): Boolean
    }
}
