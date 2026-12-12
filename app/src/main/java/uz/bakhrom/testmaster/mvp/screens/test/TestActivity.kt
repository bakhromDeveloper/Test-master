package uz.bakhrom.testmaster.mvp.screens.test

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.content.res.ColorStateList
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.progressindicator.LinearProgressIndicator
import uz.bakhrom.testmaster.R
import uz.bakhrom.testmaster.mvp.screens.result.ResultActivity

class TestActivity : AppCompatActivity(), TestContract.View {
    private lateinit var presenter: TestContract.Presenter
    private val optionViews = ArrayList<TextView>(4)
    private var total = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_test)

        for (id in intArrayOf(R.id.option1, R.id.option2, R.id.option3, R.id.option4)) {
            val option = findViewById<TextView>(id)
            option.tag = optionViews.size
            option.setOnClickListener { presenter.choose(it.tag as Int) }
            optionViews.add(option)
        }
        findViewById<View>(R.id.btnBack).setOnClickListener { leave() }
        findViewById<View>(R.id.btnSave).setOnClickListener { presenter.toggleSaved() }
        findViewById<View>(R.id.btnSkip).setOnClickListener { presenter.skip() }
        findViewById<View>(R.id.btnNext).setOnClickListener { presenter.next() }
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() = leave()
        })

        presenter = TestPresenter(this, intent.getIntExtra(EXTRA_SECTION, 0))
        presenter.start()
    }

    private fun leave() {
        if (!presenter.hasProgress()) {
            finish()
            return
        }
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.leave_title)
            .setMessage(R.string.leave_text)
            .setNegativeButton(R.string.stay, null)
            .setPositiveButton(R.string.leave) { _, _ -> finish() }
            .show()
    }

    override fun showHeader(title: String, level: String) {
        val section = intent.getIntExtra(EXTRA_SECTION, 0)
        findViewById<TextView>(R.id.tvSection).text =
            if (section == TestPresenter.MISTAKES) getString(R.string.mistakes_practice)
            else getString(R.string.section_title, section + 1, title)
        findViewById<TextView>(R.id.tvLevel).apply {
            text = level
            visibility = if (level.isEmpty()) View.GONE else View.VISIBLE
        }
    }

    override fun showQuestion(number: Int, total: Int, text: String, options: List<String>, saved: Boolean) {
        this.total = total
        findViewById<TextView>(R.id.tvCounter).text = getString(R.string.fraction, number, total)
        findViewById<LinearProgressIndicator>(R.id.progress).apply {
            max = total
            setProgressCompat(number - 1, true)
        }
        findViewById<TextView>(R.id.tvQuestion).text = text
        for (i in optionViews.indices) {
            optionViews[i].apply {
                this.text = getString(R.string.option, 'A' + i, options[i])
                setBackgroundResource(R.drawable.bg_option)
                setTextColor(ContextCompat.getColor(context, R.color.text_primary))
                isEnabled = true
                alpha = 1f
            }
        }
        findViewById<View>(R.id.cardExplanation).visibility = View.GONE
        findViewById<View>(R.id.btnSkip).visibility = View.VISIBLE
        findViewById<View>(R.id.btnNext).visibility = View.GONE
        showSaved(saved)
        findViewById<ScrollView>(R.id.scroll).scrollTo(0, 0)
    }

    override fun showAnswer(correctIndex: Int, chosenIndex: Int, explanation: String, last: Boolean) {
        val white = ContextCompat.getColor(this, R.color.white)
        for (i in optionViews.indices) {
            optionViews[i].apply {
                isEnabled = false
                when (i) {
                    correctIndex -> {
                        setBackgroundResource(R.drawable.bg_option_correct)
                        setTextColor(white)
                    }
                    chosenIndex -> {
                        setBackgroundResource(R.drawable.bg_option_wrong)
                        setTextColor(white)
                    }
                    else -> alpha = 0.5f
                }
            }
        }
        val right = correctIndex == chosenIndex
        findViewById<TextView>(R.id.tvVerdict).apply {
            setText(if (right) R.string.verdict_correct else R.string.verdict_wrong)
            setTextColor(ContextCompat.getColor(context, if (right) R.color.correct else R.color.wrong))
        }
        findViewById<TextView>(R.id.tvExplanation).text = explanation
        findViewById<View>(R.id.cardExplanation).visibility = View.VISIBLE
        findViewById<View>(R.id.btnSkip).visibility = View.GONE
        findViewById<Button>(R.id.btnNext).apply {
            setText(if (last) R.string.finish else R.string.next)
            visibility = View.VISIBLE
        }
        findViewById<ScrollView>(R.id.scroll).post {
            findViewById<ScrollView>(R.id.scroll).fullScroll(View.FOCUS_DOWN)
        }
    }

    override fun showSaved(saved: Boolean) {
        findViewById<ImageView>(R.id.btnSave).setImageResource(
            if (saved) R.drawable.ic_bookmark else R.drawable.ic_bookmark_border
        )
    }

    /** One short bar per question: green, red or amber once it is done, blue for the current one. */
    override fun showDots(states: IntArray, current: Int) {
        val dots = findViewById<LinearLayout>(R.id.dots)
        val progress = findViewById<View>(R.id.progress)
        if (states.size > MAX_DOTS) {
            dots.visibility = View.GONE
            progress.visibility = View.VISIBLE
            return
        }
        dots.visibility = View.VISIBLE
        progress.visibility = View.GONE
        if (dots.childCount != states.size) {
            dots.removeAllViews()
            val gap = (2 * resources.displayMetrics.density).toInt()
            val height = (6 * resources.displayMetrics.density).toInt()
            repeat(states.size) {
                val dot = View(this)
                dot.setBackgroundResource(R.drawable.bg_dot)
                dots.addView(dot, LinearLayout.LayoutParams(0, height, 1f).apply { setMargins(gap, 0, gap, 0) })
            }
        }
        for (i in states.indices) {
            val color = when {
                states[i] == 1 -> R.color.correct
                states[i] == 2 -> R.color.wrong
                states[i] == 3 -> R.color.skipped
                i == current -> R.color.primary
                else -> R.color.outline
            }
            dots.getChildAt(i).backgroundTintList = ColorStateList.valueOf(ContextCompat.getColor(this, color))
        }
    }

    override fun showResult(section: Int, correct: Int, wrong: Int, skipped: Int, unlockedNext: Boolean) {
        startActivity(ResultActivity.intent(this, section, correct, wrong, skipped, total, unlockedNext))
        finish()
    }

    override fun close() = finish()

    companion object {
        private const val EXTRA_SECTION = "section"
        private const val MAX_DOTS = 20

        fun forSection(context: Context, section: Int): Intent =
            Intent(context, TestActivity::class.java).putExtra(EXTRA_SECTION, section)

        fun forMistakes(context: Context): Intent = forSection(context, TestPresenter.MISTAKES)
    }
}
