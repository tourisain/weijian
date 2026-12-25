package com.tourisain.weijian.data.database

import android.util.Log
import androidx.room.TypeConverter
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class Converters {
    private val gson = Gson()

    @TypeConverter
    fun fromStringList(value: List<String>?): String {
        return if (value.isNullOrEmpty()) "[]" else gson.toJson(value)
    }

    @TypeConverter
    fun toStringList(value: String?): List<String> {
        if (value.isNullOrEmpty() || value == "null") return emptyList()
        return try {
            gson.fromJson<List<String>>(value, STRING_LIST_TYPE) ?: emptyList()
        } catch (e: Exception) {
            // 解析失败会静默返回空集合（数据"看似正常但内容丢失"），必须留日志以便排查
            Log.e(TAG, "toStringList 解析失败，已降级为空列表", e)
            emptyList()
        }
    }

    private companion object {
        const val TAG = "Converters"
        val STRING_LIST_TYPE = object : TypeToken<List<String>>() {}.type
    }
}
