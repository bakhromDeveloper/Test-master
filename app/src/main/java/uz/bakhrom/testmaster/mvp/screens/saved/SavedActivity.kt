package uz.bakhrom.testmaster.mvp.screens.saved

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import uz.bakhrom.testmaster.R
import uz.bakhrom.testmaster.data.Answer
import uz.bakhrom.testmaster.data.Question
import uz.bakhrom.testmaster.mvp.screens.test.TestActivity
import uz.bakhrom.testmaster.repository.AppRepository

/**
 * One list for three things: the questions the player saved, the ones answered wrongly,
 * and the answers of the attempt that has just ended.
 */
class SavedActivity : AppCompatActivity() {
    private val repository = AppRepository
    private var mode = MODE_SAVED
    private val adapter = QuestionAdapter()

    private class Row(val question: Question, val answer: Answer?)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_saved)
        mode = intent.getIntExtra(EXTRA_MODE, MODE_SAVED)

        findViewById<View>(R.id.btnBack).setOnClickListener { finish() }
        findViewById<TextView>(R.id.tvTitle).setText(
            when (mode) {
                MODE_MISTAKES -> R.string.mistakes
                MODE_REVIEW -> R.string.your_answers
                else -> R.string.saved
            }
        )
        findViewById<View>(R.id.btnPractice).setOnClickListener { startActivity(TestActivity.forMistakes(this)) }
        findViewById<RecyclerView>(R.id.list).apply {
            layoutManager = LinearLayoutManager(this@SavedActivity)
            adapter = this@SavedActivity.adapter
        }
    }

    override fun onResume() {
        super.onResume()
        render()
    }

    private fun render() {
        val rows = when (mode) {
            MODE_MISTAKES -> repository.mistakes().map { Row(it, null) }
            MODE_REVIEW -> repository.lastAttempt.map { Row(it.question, it) }
            else -> repository.savedQuestions().map { Row(it, null) }
        }
        adapter.rows = rows
        adapter.notifyDataSetChanged()
        findViewById<TextView>(R.id.tvEmpty).apply {
            setText(if (mode == MODE_MISTAKES) R.string.empty_mistakes else R.string.empty_saved)
            visibility = if (rows.isEmpty()) View.VISIBLE else View.GONE
        }
        findViewById<View>(R.id.btnPractice).visibility =
            if (mode == MODE_MISTAKES && rows.isNotEmpty()) View.VISIBLE else View.GONE
    }

    private inner class QuestionAdapter : RecyclerView.Adapter<QuestionAdapter.Holder>() {
        var rows: List<Row> = emptyList()

        override fun getItemCount() = rows.size

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
            Holder(LayoutInflater.from(parent.context).inflate(R.layout.item_question, parent, false))

        override fun onBindViewHolder(holder: Holder, position: Int) = holder.bind(rows[position])

        inner class Holder(view: View) : RecyclerView.ViewHolder(view) {
            private val section: TextView = view.findViewById(R.id.tvSection)
            private val question: TextView = view.findViewById(R.id.tvQuestion)
            private val yours: TextView = view.findViewById(R.id.tvYour)
            private val answer: TextView = view.findViewById(R.id.tvAnswer)
            private val explanation: TextView = view.findViewById(R.id.tvExplanation)
            private val bookmark: ImageView = view.findViewById(R.id.btnRemove)

            fun bind(row: Row) {
                val item = row.question
                val data = repository.sections[item.sectionIndex]
                section.text = getString(R.string.section_title, data.index + 1, data.title)
                question.text = item.text
                answer.text = getString(R.string.answer_line, item.answer)
                explanation.text = item.explanation
                explanation.visibility = if (item.explanation.isEmpty()) View.GONE else View.VISIBLE

                val given = row.answer
                if (given == null) {
                    yours.visibility = View.GONE
                } else {
                    yours.visibility = View.VISIBLE
                    yours.text = if (given.skipped) getString(R.string.your_skipped)
                    else getString(R.string.your_answer, given.chosen)
                    yours.setTextColor(
                        ContextCompat.getColor(
                            this@SavedActivity,
                            when {
                                given.skipped -> R.color.skipped
                                given.correct -> R.color.correct
                                else -> R.color.wrong
                            }
                        )
                    )
                }

                // Saved list: tap to remove. Review: tap to save or unsave. Mistakes: no bookmark.
                bookmark.visibility = if (mode == MODE_MISTAKES) View.GONE else View.VISIBLE
                bookmark.setImageResource(
                    if (repository.isSaved(item.id)) R.drawable.ic_bookmark else R.drawable.ic_bookmark_border
                )
                bookmark.setOnClickListener {
                    repository.toggleSaved(item.id)
                    render()
                }
            }
        }
    }

    companion object {
        private const val EXTRA_MODE = "mode"
        private const val MODE_SAVED = 0
        private const val MODE_MISTAKES = 1
        private const val MODE_REVIEW = 2

        fun intent(context: Context, mistakes: Boolean): Intent =
            Intent(context, SavedActivity::class.java)
                .putExtra(EXTRA_MODE, if (mistakes) MODE_MISTAKES else MODE_SAVED)

        fun review(context: Context): Intent =
            Intent(context, SavedActivity::class.java).putExtra(EXTRA_MODE, MODE_REVIEW)
    }
}
