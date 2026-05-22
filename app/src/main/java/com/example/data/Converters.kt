package com.example.data

import androidx.room.TypeConverter
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory

class Converters {
    private val moshi = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()
    private val type = Types.newParameterizedType(List::class.java, MemePanel::class.java)
    private val adapter = moshi.adapter<List<MemePanel>>(type)

    @TypeConverter
    fun fromPanelsJson(json: String?): List<MemePanel> {
        if (json == null) return emptyList()
        return try {
            adapter.fromJson(json) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }

    @TypeConverter
    fun toPanelsJson(panels: List<MemePanel>?): String {
        if (panels == null) return "[]"
        return try {
            adapter.toJson(panels)
        } catch (e: Exception) {
            "[]"
        }
    }
}
