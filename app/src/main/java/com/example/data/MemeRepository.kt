package com.example.data

import kotlinx.coroutines.flow.Flow

class MemeRepository(private val dao: MemeDao) {
    val allDrafts: Flow<List<MemeDraft>> = dao.getAllDrafts()

    fun getDraftById(id: Int): Flow<MemeDraft?> = dao.getDraftById(id)

    suspend fun insertDraft(draft: MemeDraft): Int {
        return dao.insertDraft(draft).toInt()
    }

    suspend fun deleteDraft(draft: MemeDraft) {
        dao.deleteDraft(draft)
    }
}
