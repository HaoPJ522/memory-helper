package com.haojp.memoryhelper.model

/**
 * 艾宾浩斯遗忘曲线复习引擎。
 *
 * 新学的知识点在 20 分钟后遗忘 42%，1 天后遗忘 74%。
 * 在遗忘临界点安排复习，间隔逐步拉长，共 9 个节点：
 * 5分钟 → 30分钟 → 12小时 → 1天 → 2天 → 4天 → 7天 → 15天 → 30天
 * 9 次成功复习后转入长期记忆，此后每 30 天巩固一次。
 */
object Scheduler {

    data class Node(val label: String, val ms: Long)

    val INTERVALS: List<Node> = listOf(
        Node("5分钟", 5 * 60_000L),
        Node("30分钟", 30 * 60_000L),
        Node("12小时", 12 * 3600_000L),
        Node("1天", 1 * 24 * 3600_000L),
        Node("2天", 2 * 24 * 3600_000L),
        Node("4天", 4 * 24 * 3600_000L),
        Node("7天", 7 * 24 * 3600_000L),
        Node("15天", 15 * 24 * 3600_000L),
        Node("30天", 30 * 24 * 3600_000L)
    )

    const val MAX_STAGE = 9

    const val RESULT_REMEMBER = "remember"
    const val RESULT_FUZZY = "fuzzy"
    const val RESULT_FORGET = "forget"

    /**
     * 评分并返回更新后的知识点。
     * - 记住：升一级，按当前节点间隔安排下次复习
     * - 模糊：退一级，用较短间隔巩固
     * - 忘了：曲线重置，5 分钟后重新学习
     */
    fun rate(item: StudyItem, result: String, now: Long = System.currentTimeMillis()): StudyItem {
        return when (result) {
            RESULT_REMEMBER -> {
                val interval = if (item.stage < MAX_STAGE) INTERVALS[item.stage].ms
                else INTERVALS[MAX_STAGE - 1].ms
                item.copy(
                    stage = (item.stage + 1).coerceAtMost(MAX_STAGE),
                    nextReviewAt = now + interval,
                    updatedAt = now
                )
            }
            RESULT_FUZZY -> {
                val newStage = (item.stage - 1).coerceAtLeast(0)
                val interval = INTERVALS[newStage.coerceAtMost(INTERVALS.size - 1)].ms
                item.copy(stage = newStage, nextReviewAt = now + interval, updatedAt = now)
            }
            else -> {
                item.copy(stage = 0, nextReviewAt = now + INTERVALS[0].ms, updatedAt = now)
            }
        }
    }

    /** 阶段文案：如 "第 3 / 9 次"、"已掌握" */
    fun stageLabel(stage: Int): String =
        if (stage >= MAX_STAGE) "已掌握" else "第 ${stage + 1} / $MAX_STAGE 次"

    /** 相对时间文案：如 "10 分钟后"、"3 小时后"、"2 天后" */
    fun fmtRel(ts: Long, now: Long = System.currentTimeMillis()): String {
        val diff = ts - now
        if (diff <= 0) return "已到期"
        val m = diff / 60_000
        if (m < 1) return "不到 1 分钟"
        if (m < 60) return "$m 分钟后"
        val h = m / 60
        if (h < 24) return "$h 小时后"
        val d = h / 24
        if (d < 30) return "$d 天后"
        return "${d / 30} 个月后"
    }
}
