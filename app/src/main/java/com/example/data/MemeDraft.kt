package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "meme_drafts")
data class MemeDraft(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val title: String = "Draft",
    val panelCount: Int = 1,
    val watermarkEnabled: Boolean = false,
    val watermarkType: String = "TEXT",
    val watermarkImagePath: String? = null,
    val watermarkText: String = "MemeMaker",
    val watermarkPosition: String = "BR", // BR: BottomRight, C: Center, etc.
    val panels: List<MemePanel> = emptyList(),
    val timestamp: Long = System.currentTimeMillis()
)
