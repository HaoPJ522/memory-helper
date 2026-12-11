package com.haojp.memoryhelper.model

import org.json.JSONObject

/**
 * 一个待背诵的知识点。
 */
data class StudyItem(
    val id: String,
    val title: String,
    val content: String,
    val cat: String = "",
    val hint: String = "",
    /** 已成功复习的次数（0..9），9 次后视为长期记忆 */
    val stage: Int = 0,
    /** 下次复习时间戳（毫秒） */
    val nextReviewAt: Long = System.currentTimeMillis(),
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val archived: Boolean = false
) {
    fun isDue(now: Long = System.currentTimeMillis()): Boolean = !archived && nextReviewAt <= now

    fun toJson(): JSONObject = JSONObject().apply {
        put("id", id)
        put("title", title)
        put("content", content)
        put("cat", cat)
        put("hint", hint)
        put("stage", stage)
        put("nextReviewAt", nextReviewAt)
        put("createdAt", createdAt)
        put("updatedAt", updatedAt)
        put("archived", archived)
    }

    companion object {
        fun fromJson(o: JSONObject): StudyItem = StudyItem(
            id = o.optString("id"),
            title = o.optString("title"),
            content = o.optString("content"),
            cat = o.optString("cat"),
            hint = o.optString("hint"),
            stage = o.optInt("stage", 0),
            nextReviewAt = o.optLong("nextReviewAt", System.currentTimeMillis()),
            createdAt = o.optLong("createdAt", System.currentTimeMillis()),
            updatedAt = o.optLong("updatedAt", System.currentTimeMillis()),
            archived = o.optBoolean("archived", false)
        )
    }
}

/**
 * 复习日志条目。
 */
data class ReviewLog(
    val id: String,
    val at: Long,
    val result: String,
    val stage: Int
) {
    fun toJson(): JSONObject = JSONObject().apply {
        put("id", id)
        put("at", at)
        put("result", result)
        put("stage", stage)
    }

    companion object {
        fun fromJson(o: JSONObject): ReviewLog = ReviewLog(
            id = o.optString("id"),
            at = o.optLong("at"),
            result = o.optString("result"),
            stage = o.optInt("stage", 0)
        )
    }
}
