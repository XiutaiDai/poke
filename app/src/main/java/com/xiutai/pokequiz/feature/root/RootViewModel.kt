package com.xiutai.pokequiz.feature.root

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.xiutai.pokequiz.data.local.AppPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class RootUiState(
    val isLoading: Boolean = true,
    val shouldShowWelcome: Boolean = false
)

class RootViewModel(
    private val preferences: AppPreferences
) : ViewModel() {
    private val _uiState = MutableStateFlow(RootUiState())
    val uiState: StateFlow<RootUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            preferences.shouldShowWelcome.collect { shouldShowWelcome ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        shouldShowWelcome = shouldShowWelcome
                    )
                }
            }
        }
    }

    fun onWelcomeDismissed() {
        viewModelScope.launch {
            preferences.markWelcomeSeen()
            _uiState.update {
                it.copy(shouldShowWelcome = false)
            }
        }
    }

    companion object {
        fun factory(preferences: AppPreferences): ViewModelProvider.Factory {
            return object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return RootViewModel(preferences) as T
                }
            }
        }
    }
}