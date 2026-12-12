package uz.bakhrom.testmaster.mvp.screens.result

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import uz.bakhrom.testmaster.R
import uz.bakhrom.testmaster.mvp.screens.contents.ContentsActivity
import uz.bakhrom.testmaster.mvp.screens.saved.SavedActivity
import uz.bakhrom.testmaster.mvp.screens.test.TestActivity
import uz.bakhrom.testmaster.mvp.screens.test.TestPresenter
import uz.bakhrom.testmaster.repository.AppRepository

/** What happened in the attempt that has just ended. */
class ResultActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_result)

        val section = intent.getIntExtra(SECTION, 0)
        val correct = intent.getIntExtra(CORRECT, 0)
        val wrong = intent.getIntExtra(WRONG, 0)
        val skipped = intent.getIntExtra(SKIPPED, 0)
        val total = intent.getIntExtra(TOTAL, 1).coerceAtLeast(1)
        val unlockedNext = intent.getBooleanExtra(UNLOCKED, false)
        val practice = section == TestPresenter.MISTAKES
        val repository = AppRepository

        val percent = correct * 100 / total
        text(R.id.tvPercent, getString(R.string.percent, percent))
        text(R.id.tvCorrect, correct.toString())
        text(R.id.tvWrong, wrong.toString())
        text(R.id.tvSkipped, skipped.toString())

        val title = findViewById<TextView>(R.id.tvTitle)
        val message = findViewById<TextView>(R.id.tvMessage)
        val stars = findViewById<TextView>(R.id.tvStars)
        val primary = findViewById<Button>(R.id.btnPrimary)
        val secondary = findViewById<Button>(R.id.btnSecondary)

        if (practice) {
            title.setText(R.string.practice_done)
            val left = repository.mistakes().size
            message.text = if (left == 0) getString(R.string.no_mistakes_left) else getString(R.string.mistakes_left, left)
            stars.visibility = View.GONE
            primary.setText(if (left == 0) R.string.done else R.string.practice_again)
            primary.setOnClickListener {
                if (left > 0) startActivity(TestActivity.forMistakes(this))
                finish()
            }
            secondary.visibility = View.GONE
        } else {
            val data = repository.sections[section]
            val passedNow = correct >= data.passMark
            val starCount = when {
                percent >= 90 -> 3
                percent >= 80 -> 2
                percent >= 70 -> 1
                else -> 0
            }
            stars.text = "\u2605".repeat(starCount) + "\u2606".repeat(3 - starCount)
            title.setText(if (passedNow) R.string.section_passed else R.string.section_failed)
            title.setTextColor(ContextCompat.getColor(this, if (passedNow) R.color.correct else R.color.wrong))
            val hasNext = section < repository.sections.lastIndex
            message.text = when {
                unlockedNext -> getString(R.string.unlocked, section + 2, repository.sections[section + 1].title)
                passedNow && !hasNext -> getString(R.string.course_finished)
                passedNow -> getString(R.string.passed_again)
                else -> getString(R.string.need_to_pass, data.passMark, total)
            }
            if (passedNow && hasNext) {
                primary.setText(R.string.next_section)
                primary.setOnClickListener {
                    startActivity(TestActivity.forSection(this, section + 1))
                    finish()
                }
                secondary.setText(R.string.try_again)
            } else if (passedNow) {
                primary.setText(R.string.done)
                primary.setOnClickListener { finish() }
                secondary.setText(R.string.try_again)
            } else {
                primary.setText(R.string.try_again)
                primary.setOnClickListener { retry(section) }
                secondary.setText(R.string.contents)
            }
            secondary.setOnClickListener {
                if (passedNow) retry(section) else {
                    startActivity(Intent(this, ContentsActivity::class.java))
                    finish()
                }
            }
        }
        findViewById<View>(R.id.btnClose).setOnClickListener { finish() }
        findViewById<View>(R.id.btnReview).apply {
            visibility = if (repository.lastAttempt.isEmpty()) View.GONE else View.VISIBLE
            setOnClickListener { startActivity(SavedActivity.review(this@ResultActivity)) }
        }
    }

    private fun retry(section: Int) {
        startActivity(TestActivity.forSection(this, section))
        finish()
    }

    private fun text(id: Int, value: String) {
        findViewById<TextView>(id).text = value
    }

    companion object {
        private const val SECTION = "section"
        private const val CORRECT = "correct"
        private const val WRONG = "wrong"
        private const val SKIPPED = "skipped"
        private const val TOTAL = "total"
        private const val UNLOCKED = "unlocked"

        fun intent(
            context: Context, section: Int, correct: Int, wrong: Int, skipped: Int, total: Int, unlocked: Boolean
        ): Intent = Intent(context, ResultActivity::class.java)
            .putExtra(SECTION, section)
            .putExtra(CORRECT, correct)
            .putExtra(WRONG, wrong)
            .putExtra(SKIPPED, skipped)
            .putExtra(TOTAL, total)
            .putExtra(UNLOCKED, unlocked)
    }
}
