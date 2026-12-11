package com.haojp.memoryhelper.data

import android.content.Context
import android.content.SharedPreferences
import com.haojp.memoryhelper.model.ReviewLog
import com.haojp.memoryhelper.model.StudyItem
import org.json.JSONArray
import org.json.JSONObject

/**
 * 本地持久化：SharedPreferences + JSON。
 * 数据完全保存在本机，支持导出 / 导入 JSON 备份。
 */
object Store {

    private const val PREF_NAME = "ebb_memory_v1"
    private const val KEY_ITEMS = "items"
    private const val KEY_LOG = "log"

    private fun pref(ctx: Context): SharedPreferences =
        ctx.applicationContext.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)

    /** 全部知识点 */
    fun items(ctx: Context): MutableList<StudyItem> {
        val out = mutableListOf<StudyItem>()
        try {
            val arr = JSONArray(pref(ctx).getString(KEY_ITEMS, "[]") ?: "[]")
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                if (o.optString("id").isNotEmpty()) out.add(StudyItem.fromJson(o))
            }
        } catch (_: Exception) {
        }
        return out
    }

    fun saveItems(ctx: Context, items: List<StudyItem>) {
        val arr = JSONArray()
        items.forEach { arr.put(it.toJson()) }
        pref(ctx).edit().putString(KEY_ITEMS, arr.toString()).apply()
    }

    /** 待复习知识点，按到期时间排序 */
    fun dueItems(ctx: Context): List<StudyItem> {
        val now = System.currentTimeMillis()
        return items(ctx).filter { it.isDue(now) }.sortedBy { it.nextReviewAt }
    }

    /** 保存单个（新增或更新） */
    fun saveItem(ctx: Context, item: StudyItem) {
        val list = items(ctx)
        val idx = list.indexOfFirst { it.id == item.id }
        if (idx >= 0) list[idx] = item else list.add(item)
        saveItems(ctx, list)
    }

    fun deleteItem(ctx: Context, id: String) {
        saveItems(ctx, items(ctx).filter { it.id != id })
    }

    /* ---------------- 复习日志 ---------------- */

    fun logs(ctx: Context): MutableList<ReviewLog> {
        val out = mutableListOf<ReviewLog>()
        try {
            val arr = JSONArray(pref(ctx).getString(KEY_LOG, "[]") ?: "[]")
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                out.add(ReviewLog.fromJson(o))
            }
        } catch (_: Exception) {
        }
        return out
    }

    fun addLog(ctx: Context, log: ReviewLog) {
        val list = logs(ctx)
        list.add(log)
        val arr = JSONArray()
        list.forEach { arr.put(it.toJson()) }
        pref(ctx).edit().putString(KEY_LOG, arr.toString()).apply()
    }

    /* ---------------- 备份 ---------------- */

    /** 导出完整 JSON */
    fun exportJson(ctx: Context): String {
        val root = JSONObject()
        val itemsArr = JSONArray()
        items(ctx).forEach { itemsArr.put(it.toJson()) }
        val logArr = JSONArray()
        logs(ctx).forEach { logArr.put(it.toJson()) }
        root.put("items", itemsArr)
        root.put("log", logArr)
        root.put("exportedAt", System.currentTimeMillis())
        return root.toString(2)
    }

    /** 导入 JSON（按 id 去重合并），返回新增条数 */
    fun importJson(ctx: Context, json: String): Int {
        val root = JSONObject(json)
        val imported = root.optJSONArray("items") ?: return 0
        val list = items(ctx)
        val exist = list.map { it.id }.toMutableSet()
        var added = 0
        for (i in 0 until imported.length()) {
            val o = imported.optJSONObject(i) ?: continue
            val item = StudyItem.fromJson(o)
            if (item.id.isNotEmpty() && !exist.contains(item.id)) {
                list.add(item)
                exist.add(item.id)
                added++
            }
        }
        saveItems(ctx, list)

        // 合并日志（按 at+id 去重）
        val importedLog = root.optJSONArray("log")
        if (importedLog != null) {
            val logs = logs(ctx)
            val keys = logs.map { "${it.at}_${it.id}" }.toMutableSet()
            for (i in 0 until importedLog.length()) {
                val o = importedLog.optJSONObject(i) ?: continue
                val l = ReviewLog.fromJson(o)
                val k = "${l.at}_${l.id}"
                if (!keys.contains(k)) {
                    logs.add(l)
                    keys.add(k)
                }
            }
            val arr = JSONArray()
            logs.forEach { arr.put(it.toJson()) }
            pref(ctx).edit().putString(KEY_LOG, arr.toString()).apply()
        }
        return added
    }

    fun clear(ctx: Context) {
        pref(ctx).edit().clear().apply()
    }

    /** 新知识点构造 */
    fun newItem(title: String, content: String, cat: String, hint: String): StudyItem {
        val now = System.currentTimeMillis()
        return StudyItem(
            id = now.toString(36) + (0..9999).random().toString(36),
            title = title,
            content = content,
            cat = cat,
            hint = hint,
            stage = 0,
            nextReviewAt = now, // 立即进入学习队列
            createdAt = now,
            updatedAt = now
        )
    }
}
