package com.example.ui.editor

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.MemeDraft
import com.example.data.MemePanel
import com.example.data.MemeRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class EditorViewModel(application: Application) : AndroidViewModel(application) {
    private val dao = AppDatabase.getDatabase(application).memeDao()
    private val repository = MemeRepository(dao)

    private val _draftState = MutableStateFlow(MemeDraft(panels = listOf(MemePanel())))
    val draftState: StateFlow<MemeDraft> = _draftState.asStateFlow()

    fun loadDraft(draftId: Int?) {
        if (draftId != null) {
            viewModelScope.launch {
                repository.getDraftById(draftId).collect { draft ->
                    if (draft != null) {
                        _draftState.value = draft
                    }
                }
            }
        }
    }

    fun updateTitle(title: String) {
        _draftState.update { it.copy(title = title) }
    }

    fun updatePanelCount(count: Int) {
        _draftState.update { current ->
            val newPanels = current.panels.toMutableList()
            while (newPanels.size < count) {
                newPanels.add(MemePanel())
            }
            if (newPanels.size > count) {
                newPanels.subList(count, newPanels.size).clear()
            }
            current.copy(panelCount = count, panels = newPanels)
        }
    }

    fun updatePanelTextTop(panelId: String, text: String) {
        updatePanel(panelId) { it.copy(textTop = text) }
    }

    fun updatePanelTextBottom(panelId: String, text: String) {
        updatePanel(panelId) { it.copy(textBottom = text) }
    }

    fun updatePanelImage(panelId: String, localPath: String?) {
        updatePanel(panelId) { it.copy(imagePath = localPath) }
    }

    private fun updatePanel(panelId: String, updater: (MemePanel) -> MemePanel) {
        _draftState.update { current ->
            val updatedPanels = current.panels.map {
                if (it.id == panelId) updater(it) else it
            }
            current.copy(panels = updatedPanels)
        }
    }

    fun setWatermark(enabled: Boolean) {
        _draftState.update { it.copy(watermarkEnabled = enabled) }
    }
    
    fun setWatermarkText(text: String) {
        _draftState.update { it.copy(watermarkText = text) }
    }

    fun setWatermarkType(type: String) {
        _draftState.update { it.copy(watermarkType = type) }
    }

    fun setWatermarkImage(localPath: String?) {
        _draftState.update { it.copy(watermarkImagePath = localPath) }
    }

    fun setWatermarkPosition(pos: String) {
        _draftState.update { it.copy(watermarkPosition = pos) }
    }

    fun saveDraft(onSaved: () -> Unit) {
        viewModelScope.launch {
            val currentDraft = _draftState.value.copy(timestamp = System.currentTimeMillis())
            val id = repository.insertDraft(currentDraft)
            if (_draftState.value.id == 0) {
                _draftState.update { it.copy(id = id) }
            }
            onSaved()
        }
    }
}
