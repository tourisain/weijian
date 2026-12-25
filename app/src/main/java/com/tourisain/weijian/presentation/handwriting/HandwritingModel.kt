package com.tourisain.weijian.presentation.handwriting

import androidx.compose.ui.geometry.Offset
import org.json.JSONArray
import org.json.JSONObject

/** 一条笔迹：颜色 + 笔宽 + 点序列 */
data class Stroke(
    val color: Long,
    val strokeWidth: Float,
    val points: List<Offset>
) {
    fun toJson(): JSONObject = JSONObject().apply {
        put("color", color)
        put("w", strokeWidth.toDouble())
        val arr = JSONArray()
        points.forEach { p -> arr.put(JSONArray().put(p.x.toDouble()).put(p.y.toDouble())) }
        put("pts", arr)
    }

    companion object {
        fun fromJson(obj: JSONObject): Stroke {
            val color = obj.optLong("color", 0xFF000000)
            val w = obj.optDouble("w", 4.0).toFloat()
            val pts = mutableListOf<Offset>()
            val arr = obj.optJSONArray("pts") ?: JSONArray()
            for (i in 0 until arr.length()) {
                val pair = arr.optJSONArray(i) ?: continue
                pts.add(Offset(pair.optDouble(0).toFloat(), pair.optDouble(1).toFloat()))
            }
            return Stroke(color, w, pts)
        }
    }
}

/** 手写页面的笔迹集合，负责序列化/反序列化到 attachments JSON */
object HandwritingData {
    private const val KEY = "handwriting"

    fun toJson(strokes: List<Stroke>): String {
        val arr = JSONArray()
        strokes.forEach { arr.put(it.toJson()) }
        return JSONObject().apply { put(KEY, arr) }.toString()
    }

    fun fromJson(json: String?): List<Stroke> {
        if (json.isNullOrBlank()) return emptyList()
        return runCatching {
            val root = JSONObject(json)
            val arr = root.optJSONArray(KEY) ?: return emptyList()
            (0 until arr.length()).map { i -> Stroke.fromJson(arr.optJSONObject(i)) }
        }.getOrDefault(emptyList())
    }

    /** 从 attachments 中解析出手写笔迹 */
    fun parse(attachments: String?): List<Stroke> = fromJson(attachments)
}
