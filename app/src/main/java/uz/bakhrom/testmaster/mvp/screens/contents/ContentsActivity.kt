package uz.bakhrom.testmaster.mvp.screens.contents

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import uz.bakhrom.testmaster.R
import uz.bakhrom.testmaster.mvp.screens.test.TestActivity
import uz.bakhrom.testmaster.repository.AppRepository

/** Table of contents: every section from the simplest to the hardest; later ones stay locked. */
class ContentsActivity : AppCompatActivity() {
    private val repository = AppRepository
    private lateinit var adapter: ContentsAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_contents)
        findViewById<View>(R.id.btnBack).setOnClickListener { finish() }

        adapter = ContentsAdapter { section, unlocked ->
            if (unlocked) {
                startActivity(TestActivity.forSection(this, section))
            } else {
                Toast.makeText(this, getString(R.string.locked_hint, section), Toast.LENGTH_SHORT).show()
            }
        }
        findViewById<RecyclerView>(R.id.list).apply {
            layoutManager = LinearLayoutManager(this@ContentsActivity)
            adapter = this@ContentsActivity.adapter
        }
    }

    override fun onResume() {
        super.onResume()
        val rows = ArrayList<ContentsAdapter.Row>()
        var level = ""
        for (section in repository.sections) {
            if (section.level != level) {
                level = section.level
                val inLevel = repository.sections.filter { it.level == level }
                rows.add(ContentsAdapter.Row.Header(level, inLevel.count { repository.isPassed(it.index) }, inLevel.size))
            }
            rows.add(
                ContentsAdapter.Row.Item(
                    section = section,
                    unlocked = repository.isUnlocked(section.index),
                    passed = repository.isPassed(section.index),
                    best = repository.best(section.index),
                    stars = repository.stars(section.index)
                )
            )
        }
        adapter.submit(rows)
        // Open the list at the section the player is working on.
        val current = repository.currentSection()
        val position = rows.indexOfFirst { it is ContentsAdapter.Row.Item && it.section.index == current }
        if (position > 2 && !scrolled) {
            scrolled = true
            (findViewById<RecyclerView>(R.id.list).layoutManager as LinearLayoutManager)
                .scrollToPositionWithOffset(position - 1, 0)
        }
    }

    private var scrolled = false
}
