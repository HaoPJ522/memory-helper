package com.haojp.memoryhelper.ui

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.haojp.memoryhelper.R
import com.haojp.memoryhelper.model.Scheduler
import com.haojp.memoryhelper.model.StudyItem

/**
 * 知识点卡片列表适配器。
 */
class ItemAdapter(
    private val onEdit: (StudyItem) -> Unit,
    private val onDelete: (StudyItem) -> Unit
) : RecyclerView.Adapter<ItemAdapter.VH>() {

    private val data = mutableListOf<StudyItem>()

    fun submit(items: List<StudyItem>) {
        data.clear()
        data.addAll(items)
        notifyDataSetChanged()
    }

    class VH(view: View) : RecyclerView.ViewHolder(view) {
        val tvTitle: TextView = view.findViewById(R.id.tvTitle)
        val tvContent: TextView = view.findViewById(R.id.tvContent)
        val tvHint: TextView = view.findViewById(R.id.tvHint)
        val tvCat: TextView = view.findViewById(R.id.tvCat)
        val tvStage: TextView = view.findViewById(R.id.tvStage)
        val tvNext: TextView = view.findViewById(R.id.tvNext)
        val dots: LinearLayout = view.findViewById(R.id.dots)
        val btnEdit: View = view.findViewById(R.id.btnEdit)
        val btnDelete: View = view.findViewById(R.id.btnDelete)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.item_card, parent, false)
        return VH(v)
    }

    override fun getItemCount(): Int = data.size

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = data[position]
        val ctx = holder.itemView.context

        holder.tvTitle.text = item.title
        holder.tvContent.text = item.content

        if (item.hint.isNotEmpty()) {
            holder.tvHint.visibility = View.VISIBLE
            holder.tvHint.text = "💡 " + item.hint
        } else {
            holder.tvHint.visibility = View.GONE
        }

        if (item.cat.isNotEmpty()) {
            holder.tvCat.visibility = View.VISIBLE
            holder.tvCat.text = item.cat
        } else {
            holder.tvCat.visibility = View.GONE
        }

        holder.tvStage.text = Scheduler.stageLabel(item.stage)
        holder.tvStage.setBackgroundResource(
            if (item.stage >= Scheduler.MAX_STAGE) R.drawable.bg_tag_green else R.drawable.bg_tag_orange
        )
        holder.tvNext.text = Scheduler.fmtRel(item.nextReviewAt)

        // 记忆进度点（9 个节点）
        holder.dots.removeAllViews()
        val size = (6 * ctx.resources.displayMetrics.density).toInt()
        val gap = (4 * ctx.resources.displayMetrics.density).toInt()
        for (i in 0 until Scheduler.MAX_STAGE) {
            val dot = View(ctx)
            val lp = LinearLayout.LayoutParams(0, size, 1f)
            lp.setMargins(if (i == 0) 0 else gap, 0, 0, 0)
            dot.layoutParams = lp
            dot.setBackgroundResource(
                when {
                    i < item.stage -> R.drawable.dot_done
                    i == item.stage -> R.drawable.dot_current
                    else -> R.drawable.dot_idle
                }
            )
            holder.dots.addView(dot)
        }

        holder.btnEdit.setOnClickListener { onEdit(item) }
        holder.btnDelete.setOnClickListener { onDelete(item) }
    }
}
