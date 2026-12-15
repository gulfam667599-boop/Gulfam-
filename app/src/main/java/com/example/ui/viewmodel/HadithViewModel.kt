package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.HadithItem
import com.example.data.repository.HadithCollectionSource
import com.example.data.repository.HadithRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface HadithUiState {
    data object Loading : HadithUiState
    data class Success(val items: List<HadithItem>) : HadithUiState
    data class Error(val message: String) : HadithUiState
}

class HadithViewModel(
    private val repository: HadithRepository = HadithRepository()
) : ViewModel() {

    private val _selectedSource = MutableStateFlow(HadithCollectionSource.VERIFIED_CLASSICS)
    val selectedSource: StateFlow<HadithCollectionSource> = _selectedSource.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _uiState = MutableStateFlow<HadithUiState>(HadithUiState.Loading)
    val uiState: StateFlow<HadithUiState> = _uiState.asStateFlow()

    private var allLoadedItems: List<HadithItem> = emptyList()

    init {
        selectSource(HadithCollectionSource.VERIFIED_CLASSICS)
    }

    fun selectSource(source: HadithCollectionSource) {
        _selectedSource.value = source
        _uiState.value = HadithUiState.Loading
        viewModelScope.launch {
            val result = repository.loadCollection(source)
            result.fold(
                onSuccess = { list ->
                    allLoadedItems = list
                    applyFilter()
                },
                onFailure = { e ->
                    _uiState.value = HadithUiState.Error(
                        "Could not load ${source.title}: ${e.localizedMessage ?: "check internet connection"}. Switch to Verified Classics for offline access."
                    )
                }
            )
        }
    }

    fun onSearchChanged(query: String) {
        _searchQuery.value = query
        applyFilter()
    }

    private fun applyFilter() {
        val q = _searchQuery.value.trim().lowercase()
        val filtered = if (q.isEmpty()) {
            allLoadedItems
        } else {
            allLoadedItems.filter {
                it.englishText.lowercase().contains(q) ||
                    it.topic.lowercase().contains(q) ||
                    it.collection.lowercase().contains(q) ||
                    it.hadithNumber.lowercase().contains(q)
            }
        }
        _uiState.value = HadithUiState.Success(filtered)
    }
}
