package com.xiutai.pokequiz.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.xiutai.pokequiz.core.common.AppConstants
import com.xiutai.pokequiz.data.model.PokemonSpecies
import com.xiutai.pokequiz.data.paging.PokemonSpeciesPagingSource
import com.xiutai.pokequiz.data.repository.PokemonRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview

data class HomeSearchState(
    val input: String = "",
    val scrollIndex: Int = 0,
    val scrollOffset: Int = 0
)

class HomeViewModel(
    private val repository: PokemonRepository
) : ViewModel() {
    private val _state = MutableStateFlow(HomeSearchState())
    val state: StateFlow<HomeSearchState> = _state.asStateFlow()

    @OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
    val speciesPagingData: Flow<PagingData<PokemonSpecies>> = _state
        .map { it.input.trim() }
        .debounce(AppConstants.SearchDebounceMillis)
        .distinctUntilChanged()
        .flatMapLatest { query ->
            Pager(
                config = PagingConfig(
                    pageSize = AppConstants.SpeciesPageSize,
                    prefetchDistance = AppConstants.SpeciesPageSize / 2,
                    enablePlaceholders = false
                ),
                pagingSourceFactory = {
                    PokemonSpeciesPagingSource(
                        repository = repository,
                        query = query,
                        pageSize = AppConstants.SpeciesPageSize
                    )
                }
            ).flow
        }
        .cachedIn(viewModelScope)

    fun onSearchInputChange(value: String) {
        _state.value = _state.value.copy(input = value)
    }

    fun onListPositionChange(index: Int, offset: Int) {
        _state.value = _state.value.copy(
            scrollIndex = index,
            scrollOffset = offset
        )
    }

    companion object {
        fun factory(repository: PokemonRepository): ViewModelProvider.Factory {
            return object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return HomeViewModel(repository) as T
                }
            }
        }
    }
}