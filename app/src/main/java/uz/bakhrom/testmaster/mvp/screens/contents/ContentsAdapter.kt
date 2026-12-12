package uz.bakhrom.testmaster.mvp.screens.contents

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import uz.bakhrom.testmaster.R
import uz.bakhrom.testmaster.data.Section

class ContentsAdapter(
    private val onClick: (section: Int, unlocked: Boolean) -> Unit
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    sealed class Row {
        data class Header(val level: String, val passed: Int, val total: Int) : Row()
        data class Item(
            val section: Section,
            val unlocked: Boolean,
            val passed: Boolean,
            val best: Int,
            val stars: Int
        ) : Row()
    }

    private var rows: List<Row> = emptyList()

    fun submit(list: List<Row>) {
        rows = list
        notifyDataSetChanged()
    }

    override fun getItemCount() = rows.size

    override fun getItemViewType(position: Int) = if (rows[position] is Row.Header) 0 else 1

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return if (viewType == 0) HeaderHolder(inflater.inflate(R.layout.item_level, parent, false))
        else ItemHolder(inflater.inflate(R.layout.item_section, parent, false))
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (val row = rows[position]) {
            is Row.Header -> (holder as HeaderHolder).bind(row)
            is Row.Item -> (holder as ItemHolder).bind(row)
        }
    }

    private class HeaderHolder(view: View) : RecyclerView.ViewHolder(view) {
        private val title: TextView = view.findViewById(R.id.tvLevel)
        private val count: TextView = view.findViewById(R.id.tvLevelCount)

        fun bind(row: Row.Header) {
            title.text = row.level
            count.text = itemView.context.getString(R.string.fraction, row.passed, row.total)
        }
    }

    private inner class ItemHolder(view: View) : RecyclerView.ViewHolder(view) {
        private val number: TextView = view.findViewById(R.id.tvNumber)
        private val title: TextView = view.findViewById(R.id.tvTitle)
        private val subtitle: TextView = view.findViewById(R.id.tvSubtitle)
        private val stars: TextView = view.findViewById(R.id.tvStars)
        private val lock: ImageView = view.findViewById(R.id.ivLock)

        fun bind(row: Row.Item) {
            val context = itemView.context
            val section = row.section
            number.text = (section.index + 1).toString()
            title.text = section.title
            number.setBackgroundResource(
                when {
                    row.passed -> R.drawable.bg_circle_done
                    row.unlocked -> R.drawable.bg_circle_open
                    else -> R.drawable.bg_circle_locked
                }
            )
            subtitle.text = when {
                !row.unlocked -> context.getString(R.string.locked_hint, section.index)
                row.best < 0 -> context.getString(R.string.questions_count, section.questions.size)
                row.passed -> context.getString(R.string.best_passed, row.best, section.questions.size)
                else -> context.getString(R.string.best_not_passed, row.best, section.questions.size, section.passMark)
            }
            lock.visibility = if (row.unlocked) View.GONE else View.VISIBLE
            stars.visibility = if (row.unlocked && row.best >= 0) View.VISIBLE else View.GONE
            stars.text = "\u2605".repeat(row.stars) + "\u2606".repeat(3 - row.stars)
            itemView.alpha = if (row.unlocked) 1f else 0.55f
            itemView.setOnClickListener { onClick(section.index, row.unlocked) }
        }
    }
}
