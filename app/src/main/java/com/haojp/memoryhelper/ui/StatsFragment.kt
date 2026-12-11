package com.haojp.memoryhelper.ui

import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.google.android.material.button.MaterialButton
import com.haojp.memoryhelper.R
import com.haojp.memoryhelper.data.Store
import com.haojp.memoryhelper.model.Scheduler

/**
 * 统计：总览数据 + 未来 7 天复习压力 + 曲线节点说明 + 数据管理。
 */
class StatsFragment : Fragment(), Refreshable {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View = inflater.inflate(R.layout.fragment_stats, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        view.findViewById<MaterialButton>(R.id.btnExport).setOnClickListener { exportData() }
        view.findViewById<MaterialButton>(R.id.btnImport).setOnClickListener { importData() }
        view.findViewById<MaterialButton>(R.id.btnClear).setOnClickListener {
            Store.clear(requireContext())
            Toast.makeText(requireContext(), "已清空全部数据", Toast.LENGTH_SHORT).show()
            refresh()
        }
    }

    override fun onResume() {
        super.onResume()
        refresh()
    }

    override fun refresh() {
        if (!isAdded) return
        val view = requireView()
        val ctx = requireContext()
        val items = Store.items(ctx)
        val logs = Store.logs(ctx)
        val now = System.currentTimeMillis()
        val startOfDay = now / 86400000L * 86400000L

        val due = items.count { it.isDue(now) }
        val mastered = items.count { it.stage >= Scheduler.MAX_STAGE }
        val todayDone = logs.count { it.at >= startOfDay }

        var good = 0.0
        logs.forEach {
            good += when (it.result) {
                Scheduler.RESULT_REMEMBER -> 1.0
                Scheduler.RESULT_FUZZY -> 0.5
                else -> 0.0
            }
        }
        val retention = if (logs.isEmpty()) "—" else "${(good / logs.size * 100).toInt()}%"

        (view.findViewById<TextView>(R.id.tvTotal)).text = items.size.toString()
        (view.findViewById<TextView>(R.id.tvDue)).text = due.toString()
        (view.findViewById<TextView>(R.id.tvMastered)).text = mastered.toString()
        (view.findViewById<TextView>(R.id.tvReviews)).text = logs.size.toString()
        (view.findViewById<TextView>(R.id.tvRetention)).text = retention
        (view.findViewById<TextView>(R.id.tvTodayDone)).text = todayDone.toString()

        renderChart(view, items.map { it.nextReviewAt }, now)
    }

    /** 未来 7 天复习压力柱状图 */
    private fun renderChart(view: View, nextTimes: List<Long>, now: Long) {
        val chart = view.findViewById<LinearLayout>(R.id.chart)
        chart.removeAllViews()
        val density = resources.displayMetrics.density
        val startOfDay = now / 86400000L * 86400000L

        val counts = (0 until 7).map { i ->
            val s = startOfDay + i * 86400000L
            nextTimes.count { it in s until (s + 86400000L) }
        }
        val max = counts.maxOrNull()?.coerceAtLeast(1) ?: 1

        for (i in 0 until 7) {
            val col = LinearLayout(requireContext())
            col.orientation = LinearLayout.VERTICAL
            col.gravity = Gravity.BOTTOM
            val colLp = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1f)
            colLp.marginStart = (3 * density).toInt()
            colLp.marginEnd = (3 * density).toInt()
            col.layoutParams = colLp

            val tvN = TextView(requireContext())
            tvN.text = counts[i].toString()
            tvN.textSize = 11f
            tvN.gravity = Gravity.CENTER
            col.addView(tvN)

            val bar = View(requireContext())
            val barH = (counts[i].toFloat() / max * 90 * density).toInt().coerceAtLeast((4 * density).toInt())
            val barLp = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, barH)
            barLp.topMargin = (4 * density).toInt()
            bar.layoutParams = barLp
            bar.setBackgroundResource(if (i == 0) R.drawable.bar_today else R.drawable.bar_normal)
            col.addView(bar)

            val tvL = TextView(requireContext())
            tvL.text = if (i == 0) "今天" else if (i == 1) "明天" else "${i + 1}天"
            tvL.textSize = 10f
            tvL.gravity = Gravity.CENTER
            val lp = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            lp.topMargin = (4 * density).toInt()
            tvL.layoutParams = lp
            col.addView(tvL)

            chart.addView(col)
        }
    }

    private fun exportData() {
        val json = Store.exportJson(requireContext())
        val name = "记忆助手备份.json"
        try {
            val dir = requireContext().getExternalFilesDir(null) ?: requireContext().filesDir
            val f = java.io.File(dir, name)
            f.writeText(json)
            Toast.makeText(
                requireContext(),
                "已导出到：${f.absolutePath}\n可通过文件管理器或分享发送备份",
                Toast.LENGTH_LONG
            ).show()
        } catch (e: Exception) {
            Toast.makeText(requireContext(), "导出失败：${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun importData() {
        val dir = requireContext().getExternalFilesDir(null) ?: requireContext().filesDir
        val f = java.io.File(dir, "记忆助手备份.json")
        if (!f.exists()) {
            Toast.makeText(requireContext(), "未找到备份文件：${f.absolutePath}", Toast.LENGTH_SHORT).show()
            return
        }
        try {
            val added = Store.importJson(requireContext(), f.readText())
            Toast.makeText(requireContext(), "导入成功，新增 $added 条", Toast.LENGTH_SHORT).show()
            refresh()
        } catch (e: Exception) {
            Toast.makeText(requireContext(), "导入失败：文件格式不正确", Toast.LENGTH_SHORT).show()
        }
    }
}
