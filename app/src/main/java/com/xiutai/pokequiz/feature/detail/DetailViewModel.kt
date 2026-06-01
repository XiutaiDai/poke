package com.xiutai.pokequiz.feature.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.xiutai.pokequiz.data.model.PokemonDetail
import com.xiutai.pokequiz.data.repository.PokemonRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class DetailUiState(
    val isLoading: Boolean = true,
    val pokemon: PokemonDetail? = null,
    val errorMessage: String? = null
)

class DetailViewModel(
    private val repository: PokemonRepository,
    private val pokemonName: String
) : ViewModel() {
    private val _uiState = MutableStateFlow(DetailUiState())
    val uiState: StateFlow<DetailUiState> = _uiState.asStateFlow()

    init {
        loadDetail()
    }

    fun loadDetail() {
        viewModelScope.launch {
            _uiState.value = DetailUiState(isLoading = true)
            runCatching {
                repository.getPokemonDetail(pokemonName)
            }.onSuccess { detail ->
                _uiState.value = DetailUiState(
                    isLoading = false,
                    pokemon = detail
                )
            }.onFailure { throwable ->
                _uiState.value = DetailUiState(
                    isLoading = false,
                    errorMessage = throwable.message ?: "暂时无法加载宝可梦详情"
                )
            }
        }
    }

    companion object {
        fun factory(
            repository: PokemonRepository,
            pokemonName: String
        ): ViewModelProvider.Factory {
            return object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return DetailViewModel(repository, pokemonName) as T
                }
            }
        }
    }
}