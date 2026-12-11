package com.haojp.memoryhelper

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.haojp.memoryhelper.data.Store
import com.haojp.memoryhelper.model.ReviewLog
import com.haojp.memoryhelper.model.Scheduler
import com.haojp.memoryhelper.model.StudyItem

/**
 * 全屏复习：先看标题主动回忆 → 显示答案 → 三档评分。
 */
class ReviewActivity : AppCompatActivity() {

    private val queue = mutableListOf<StudyItem>()
    private var idx = 0
    private var revealed = false

    private lateinit var progressBar: ProgressBar
    private lateinit var tvCount: TextView
    private lateinit var tvStage: TextView
    private lateinit var tvQuestion: TextView
    private lateinit var tvAnswer: TextView
    private lateinit var btnReveal: Button
    private lateinit var btnForget: Button
    private lateinit var btnFuzzy: Button
    private lateinit var btnRemember: Button
    private lateinit var layoutRate: LinearLayout

    companion object {
        fun start(ctx: Context) = ctx.startActivity(Intent(ctx, ReviewActivity::class.java))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_review)

        progressBar = findViewById(R.id.rvProgress)
        tvCount = findViewById(R.id.rvCount)
        tvStage = findViewById(R.id.rvStage)
        tvQuestion = findViewById(R.id.rvQuestion)
        tvAnswer = findViewById(R.id.rvAnswer)
        btnReveal = findViewById(R.id.btnReveal)
        btnForget = findViewById(R.id.btnForget)
        btnFuzzy = findViewById(R.id.btnFuzzy)
        btnRemember = findViewById(R.id.btnRemember)
        layoutRate = findViewById(R.id.layoutRate)

        queue.addAll(Store.dueItems(this))
        if (queue.isEmpty()) {
            finish()
            return
        }

        progressBar.max = queue.size
        btnReveal.setOnClickListener { reveal() }
        btnForget.setOnClickListener { rate(Scheduler.RESULT_FORGET) }
        btnFuzzy.setOnClickListener { rate(Scheduler.RESULT_FUZZY) }
        btnRemember.setOnClickListener { rate(Scheduler.RESULT_REMEMBER) }

        renderCard()
    }

    private fun renderCard() {
        val item = queue.getOrNull(idx) ?: return
        revealed = false

        progressBar.progress = idx
        tvCount.text = "${idx + 1}/${queue.size}"
        tvStage.text = if (item.stage == 0) {
            "首次学习 · 即将进入 5 分钟节点"
        } else {
            val next = if (item.stage < Scheduler.MAX_STAGE) {
                Scheduler.INTERVALS[item.stage].label
            } else {
                "30 天巩固"
            }
            "${Scheduler.stageLabel(item.stage)} · 本次后进入 $next 节点"
        }

        tvQuestion.text = item.title
        tvAnswer.text = if (item.hint.isNotEmpty()) {
            item.content + "\n\n💡 提示：" + item.hint
        } else {
            item.content
        }
        tvAnswer.visibility = View.GONE
        btnReveal.visibility = View.VISIBLE
        layoutRate.visibility = View.GONE
    }

    private fun reveal() {
        revealed = true
        tvAnswer.visibility = View.VISIBLE
        btnReveal.visibility = View.GONE
        layoutRate.visibility = View.VISIBLE
    }

    private fun rate(result: String) {
        if (!revealed) return
        val item = queue.getOrNull(idx) ?: return
        val now = System.currentTimeMillis()
        val updated = Scheduler.rate(item, result, now)
        Store.saveItem(this, updated)
        Store.addLog(this, ReviewLog(item.id, now, result, item.stage))

        idx++
        if (idx >= queue.size) {
            val msg = when (result) {
                Scheduler.RESULT_REMEMBER -> "本轮复习完成，记忆很牢固 💪"
                Scheduler.RESULT_FUZZY -> "本轮完成，模糊的已安排短间隔巩固"
                else -> "本轮完成，忘记的内容已重新安排学习"
            }
            val intent = Intent()
            intent.putExtra("message", msg)
            setResult(RESULT_OK, intent)
            finish()
        } else {
            renderCard()
        }
    }
}
