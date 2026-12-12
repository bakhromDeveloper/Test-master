package uz.bakhrom.testmaster.mvp.screens.main

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.progressindicator.LinearProgressIndicator
import uz.bakhrom.testmaster.R
import uz.bakhrom.testmaster.mvp.screens.contents.ContentsActivity
import uz.bakhrom.testmaster.mvp.screens.saved.SavedActivity
import uz.bakhrom.testmaster.mvp.screens.test.TestActivity
import uz.bakhrom.testmaster.repository.AppRepository

/** Dashboard: overall progress and shortcuts. */
class MainActivity : AppCompatActivity() {
    private val repository = AppRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        findViewById<View>(R.id.btnContinue).setOnClickListener {
            startActivity(TestActivity.forSection(this, repository.currentSection()))
        }
        findViewById<View>(R.id.cardContents).setOnClickListener {
            startActivity(Intent(this, ContentsActivity::class.java))
        }
        findViewById<View>(R.id.cardSaved).setOnClickListener {
            startActivity(SavedActivity.intent(this, mistakes = false))
        }
        findViewById<View>(R.id.cardMistakes).setOnClickListener {
            startActivity(SavedActivity.intent(this, mistakes = true))
        }
        findViewById<View>(R.id.btnReset).setOnClickListener { confirmReset() }
    }

    override fun onResume() {
        super.onResume()
        render()
    }

    private fun render() {
        val stats = repository.stats()
        val current = repository.sections[repository.currentSection()]

        text(R.id.tvSections, getString(R.string.fraction, stats.sectionsPassed, stats.sectionsTotal))
        text(R.id.tvCorrect, stats.correct.toString())
        text(R.id.tvWrong, stats.wrong.toString())
        text(R.id.tvSkipped, stats.skipped.toString())
        text(R.id.tvAccuracy, getString(R.string.accuracy_line, stats.accuracy, stats.answered, stats.questionsTotal))

        findViewById<LinearProgressIndicator>(R.id.progressOverall).apply {
            max = stats.sectionsTotal
            setProgressCompat(stats.sectionsPassed, false)
        }

        if (repository.allPassed()) {
            text(R.id.tvNextLabel, getString(R.string.all_done))
            text(R.id.tvNextTitle, getString(R.string.all_done_hint))
            text(R.id.tvNextLevel, "")
            text(R.id.btnContinue, getString(R.string.repeat_last))
        } else {
            text(R.id.tvNextLabel, getString(R.string.next_up))
            text(R.id.tvNextTitle, getString(R.string.section_title, current.index + 1, current.title))
            text(R.id.tvNextLevel, current.level)
            val started = repository.attempts(current.index) > 0 || stats.sectionsPassed > 0
            text(R.id.btnContinue, getString(if (started) R.string.continue_test else R.string.start_test))
        }

        text(R.id.tvStreak, getString(R.string.streak_line, repository.streak(), repository.answeredToday()))

        val levels = findViewById<ViewGroup>(R.id.levels)
        levels.removeAllViews()
        for (level in repository.levelProgress()) {
            val row = LayoutInflater.from(this).inflate(R.layout.item_level_progress, levels, false)
            row.findViewById<TextView>(R.id.tvLevelName).text = level.level
            row.findViewById<TextView>(R.id.tvLevelCount).text = getString(R.string.fraction, level.passed, level.total)
            row.findViewById<LinearProgressIndicator>(R.id.progressLevel).apply {
                max = level.total
                setProgressCompat(level.passed, false)
            }
            levels.addView(row)
        }

        text(R.id.tvSavedCount, repository.savedQuestions().size.toString())
        text(R.id.tvMistakesCount, repository.mistakes().size.toString())
    }

    private fun text(id: Int, value: String) {
        findViewById<TextView>(id).text = value
    }

    private fun confirmReset() {
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.reset_title)
            .setMessage(R.string.reset_text)
            .setNegativeButton(R.string.cancel, null)
            .setPositiveButton(R.string.reset) { _, _ ->
                repository.reset()
                render()
            }
            .show()
    }
}
