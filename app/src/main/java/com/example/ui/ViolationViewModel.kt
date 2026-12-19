package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.ViolationCategory
import com.example.data.ViolationItem
import com.example.data.ViolationRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class MainTab {
  VIOLATIONS,
  NOTICES,
  OFFICIAL_QUERY,
}

sealed interface ViolationLoadState {
  data object Loading : ViolationLoadState

  data object Ready : ViolationLoadState

  data class Error(val message: String) : ViolationLoadState
}

data class ViolationUiState(
  val loadState: ViolationLoadState = ViolationLoadState.Loading,
  val activeTab: MainTab = MainTab.VIOLATIONS,
  val allViolations: List<ViolationItem> = emptyList(),
  val filteredViolations: List<ViolationItem> = emptyList(),
  val categoryCounts: Map<ViolationCategory, Int> = emptyMap(),
  val searchQuery: String = "",
  val selectedCategory: ViolationCategory? = null,
  val selectedViolation: ViolationItem? = null,
)

class ViolationViewModel(private val repository: ViolationRepository) : ViewModel() {
  private val _uiState = MutableStateFlow(ViolationUiState())
  val uiState: StateFlow<ViolationUiState> = _uiState.asStateFlow()

  init {
    loadData()
  }

  private fun loadData() {
    viewModelScope.launch {
      try {
        val items = repository.loadViolations()
        val counts = items.groupingBy { it.category }.eachCount()
        _uiState.update { state ->
          state.copy(
            loadState = ViolationLoadState.Ready,
            allViolations = items,
            filteredViolations = items,
            categoryCounts = counts,
          )
        }
      } catch (e: Exception) {
        _uiState.update { state ->
          state.copy(
            loadState = ViolationLoadState.Error(e.message ?: "無法載入本地罰則資料"),
          )
        }
      }
    }
  }

  fun selectTab(tab: MainTab) {
    _uiState.update { it.copy(activeTab = tab) }
  }

  fun updateSearchQuery(query: String) {
    _uiState.update { state ->
      val filtered = applyFilters(state.allViolations, query, state.selectedCategory)
      state.copy(
        searchQuery = query,
        filteredViolations = filtered,
      )
    }
  }

  fun selectCategory(category: ViolationCategory?) {
    _uiState.update { state ->
      val nextCategory = if (state.selectedCategory == category) null else category
      val filtered = applyFilters(state.allViolations, state.searchQuery, nextCategory)
      state.copy(
        selectedCategory = nextCategory,
        filteredViolations = filtered,
      )
    }
  }

  fun resetFilters() {
    _uiState.update { state ->
      state.copy(
        searchQuery = "",
        selectedCategory = null,
        filteredViolations = state.allViolations,
      )
    }
  }

  fun selectViolation(item: ViolationItem) {
    _uiState.update { it.copy(selectedViolation = item) }
  }

  fun clearSelectedViolation() {
    _uiState.update { it.copy(selectedViolation = null) }
  }

  private fun applyFilters(
    items: List<ViolationItem>,
    rawQuery: String,
    category: ViolationCategory?,
  ): List<ViolationItem> {
    val normalizedQuery = rawQuery.trim()
    val tokens =
      if (normalizedQuery.isEmpty()) {
        emptyList()
      } else {
        normalizedQuery.split(Regex("\\s+")).filter { it.isNotEmpty() }
      }

    return items.filter { item ->
      val categoryMatches = category == null || item.category == category
      val queryMatches = tokens.isEmpty() || tokens.all { token -> item.matchesQuery(token) }
      categoryMatches && queryMatches
    }
  }

  class Factory(private val repository: ViolationRepository) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
      if (modelClass.isAssignableFrom(ViolationViewModel::class.java)) {
        return ViolationViewModel(repository) as T
      }
      throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
  }
}
