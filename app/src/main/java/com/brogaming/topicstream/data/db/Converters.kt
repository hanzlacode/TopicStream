package com.brogaming.topicstream.data.db

import androidx.room.TypeConverter
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class Converters {

    @TypeConverter
    fun fromListToString(list: List<String>?): String? {
        return list?.joinToString(",")
    }

    @TypeConverter
    fun fromStringToList(value: String?): List<String>? {
        return value?.split(",")?.map { it.trim() }?.filter { it.isNotEmpty() }
    }

        private val gson = Gson()

        @TypeConverter
        fun fromFloatList(value: List<Float>?): String? {
            return gson.toJson(value)
        }

        @TypeConverter
        fun toFloatList(value: String?): List<Float>? {
            if (value.isNullOrEmpty()) return emptyList()
            val type = object : TypeToken<List<Float>>() {}.type
            return gson.fromJson(value, type)
        }

}
