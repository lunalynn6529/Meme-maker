package com.example.data

import com.squareup.moshi.JsonClass
import java.util.UUID

@JsonClass(generateAdapter = true)
data class MemePanel(
    val id: String = UUID.randomUUID().toString(),
    val textTop: String = "",
    val textBottom: String = "",
    val imagePath: String? = null
)
