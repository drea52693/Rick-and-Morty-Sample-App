package com.danrea.characterdirectory.ui.search

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.danrea.characterdirectory.data.model.Character
import com.danrea.characterdirectory.data.repository.CharacterRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class SearchViewModel(
    private val repository: CharacterRepository,
    private val savedState: SavedStateHandle = SavedStateHandle()
) : ViewModel() {
    val searchQuery = savedState.getStateFlow("query", "")
    private val _filters = MutableStateFlow(
        CharacterFilters(
            status = savedState.get<String>("status")?.let(StatusFilter::valueOf) ?: StatusFilter.ALL,
            species = savedState["species"]
        )
    )
    val filters = _filters.asStateFlow()

    private val _uiState = MutableStateFlow<SearchUiState>(SearchUiState.Loading)
    val uiState = _uiState.asStateFlow()
    private var request: Job? = null

    init {
        loadPage()
    }

    fun onSearchQueryChanged(query: String) {
        val changed = query.trim() != searchQuery.value.trim()
        savedState["query"] = query
        if (changed) loadPage(debounce = query.isNotBlank())
    }

    fun onStatusFilterChanged(status: StatusFilter) = setFilters(filters.value.copy(status = status))
    fun onSpeciesFilterChanged(species: String?) = setFilters(filters.value.copy(species = species))
    fun clearFilters() = setFilters(CharacterFilters())

    private fun setFilters(updated: CharacterFilters) {
        if (updated == filters.value) return
        savedState["status"] = updated.status.name
        savedState["species"] = updated.species
        _filters.value = updated
        loadPage()
    }

    fun retry() {
        if (uiState.value == SearchUiState.Error) loadPage()
    }

    fun loadMore() {
        val current = uiState.value as? SearchUiState.Success ?: return
        val next = current.nextPage ?: return
        if (current.append != AppendState.Loading) loadPage(next, current)
    }

    private fun loadPage(
        page: Int = 1,
        previous: SearchUiState.Success? = null,
        debounce: Boolean = false
    ) {
        request?.cancel()
        val query = searchQuery.value
        val filters = filters.value
        _uiState.value = previous?.copy(append = AppendState.Loading) ?: SearchUiState.Loading
        request = viewModelScope.launch {
            if (debounce) delay(300)
            val response = try {
                repository.searchCharacters(query, filters.status.apiValue, filters.species, filters.type, page)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: Exception) {
                ensureActive()
                _uiState.value = previous?.copy(append = AppendState.Error) ?: SearchUiState.Error
                return@launch
            }

            ensureActive()
            val characters = (previous?.characters.orEmpty() + response.results).distinctBy { it.id }
            _uiState.value = if (characters.isEmpty()) {
                SearchUiState.Empty
            } else {
                SearchUiState.Success(
                    characters = characters,
                    total = maxOf(characters.size, response.info.count),
                    nextPage = if (response.info.next == null) null else page + 1
                )
            }
        }
    }
}

enum class AppendState { Idle, Loading, Error }

sealed interface SearchUiState {
    data object Loading : SearchUiState
    data object Empty : SearchUiState
    data object Error : SearchUiState
    data class Success(
        val characters: List<Character>,
        val total: Int,
        val nextPage: Int?,
        val append: AppendState = AppendState.Idle
    ) : SearchUiState
}
