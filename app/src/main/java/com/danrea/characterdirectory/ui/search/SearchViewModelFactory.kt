package com.danrea.characterdirectory.ui.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import com.danrea.characterdirectory.data.repository.CharacterRepository

class SearchViewModelFactory(private val repository: CharacterRepository) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
        require(modelClass.isAssignableFrom(SearchViewModel::class.java))
        return SearchViewModel(repository, extras.createSavedStateHandle()) as T
    }
}
