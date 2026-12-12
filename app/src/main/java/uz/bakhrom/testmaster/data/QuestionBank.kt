package uz.bakhrom.testmaster.data

import android.content.Context

/** Reads assets/tests.txt: "# Level", "## Section", then "question|correct|wrong|wrong|wrong|explanation". */
object QuestionBank {
    fun load(context: Context): List<Section> {
        val sections = ArrayList<Section>()
        var level = ""
        var title = ""
        var questions = ArrayList<Question>()

        fun flush() {
            if (questions.isNotEmpty()) sections.add(Section(sections.size, level, title, questions))
            questions = ArrayList()
        }

        context.assets.open("tests.txt").bufferedReader().useLines { lines ->
            for (raw in lines) {
                val line = raw.trim()
                when {
                    line.isEmpty() -> Unit
                    line.startsWith("## ") -> {
                        flush()
                        title = line.substring(3).trim()
                    }
                    line.startsWith("# ") -> {
                        val name = line.substring(2).trim()
                        // The header comment lines also start with "#"; levels are single short names.
                        if (!name.contains(':') && !name.contains('|') && !name.contains(';')) {
                            flush()
                            level = name
                        }
                    }
                    else -> {
                        val parts = line.split('|')
                        if (parts.size >= 5) {
                            val index = sections.size
                            questions.add(
                                Question(
                                    id = index.toString() + "_" + questions.size,
                                    sectionIndex = index,
                                    text = parts[0].trim(),
                                    options = parts.subList(1, 5).map { it.trim() },
                                    explanation = parts.getOrElse(5) { "" }.trim()
                                )
                            )
                        }
                    }
                }
            }
        }
        flush()
        return sections
    }
}
