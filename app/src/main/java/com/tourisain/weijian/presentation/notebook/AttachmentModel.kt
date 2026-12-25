package com.tourisain.weijian.presentation.notebook

import org.json.JSONArray
import org.json.JSONObject

data class Attachment(
    val id: String,
    val type: String,          // "image" | "file" | "audio"
    val uri: String,           // 内容 URI 或相对路径
    val name: String,
    val size: Long = 0L,
    val addedAt: Long = System.currentTimeMillis()
) {
    fun toJson(): JSONObject = JSONObject().apply {
        put("id", id); put("type", type); put("uri", uri)
        put("name", name); put("size", size); put("addedAt", addedAt)
    }
    companion object {
        fun fromJson(o: JSONObject) = Attachment(
            id = o.optString("id"), type = o.optString("type"),
            uri = o.optString("uri"), name = o.optString("name"),
            size = o.optLong("size"), addedAt = o.optLong("addedAt")
        )
    }
}

object AttachmentData {
    private const val KEY = "files"
    fun toJson(list: List<Attachment>): String = JSONObject().apply {
        put(KEY, JSONArray().apply { list.forEach { put(it.toJson()) } })
    }.toString()
    fun parse(json: String?): List<Attachment> {
        if (json.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONObject(json).optJSONArray(KEY) ?: return emptyList()
            (0 until arr.length()).mapNotNull { Attachment.fromJson(arr.optJSONObject(it)) }
        }.getOrDefault(emptyList())
    }
}
