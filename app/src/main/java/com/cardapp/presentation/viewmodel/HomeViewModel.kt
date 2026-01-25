package com.cardapp.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cardapp.domain.model.Code
import com.cardapp.domain.usecase.GetAllCodesUseCase
import com.cardapp.domain.usecase.GetFavoriteCodesUseCase
import com.cardapp.domain.usecase.ToggleFavoriteUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HomeUiState(
    val allCodes: List<Code> = emptyList(),
    val favoriteCodes: List<Code> = emptyList(),
    val isLoading: Boolean = true,
    val selectedTab: HomeTab = HomeTab.ALL
)

enum class HomeTab {
    ALL, FAVORITES
}

@HiltViewModel
class HomeViewModel @Inject constructor(
    getAllCodesUseCase: GetAllCodesUseCase,
    getFavoriteCodesUseCase: GetFavoriteCodesUseCase,
    private val toggleFavoriteUseCase: ToggleFavoriteUseCase
) : ViewModel() {

    private val _selectedTab = MutableStateFlow(HomeTab.ALL)

    val uiState: StateFlow<HomeUiState> = combine(
        getAllCodesUseCase(),
        getFavoriteCodesUseCase(),
        _selectedTab
    ) { allCodes, favoriteCodes, selectedTab ->
        HomeUiState(
            allCodes = allCodes,
            favoriteCodes = favoriteCodes,
            isLoading = false,
            selectedTab = selectedTab
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = HomeUiState()
    )

    fun selectTab(tab: HomeTab) {
        _selectedTab.value = tab
    }

    fun toggleFavorite(codeId: String) {
        viewModelScope.launch {
            toggleFavoriteUseCase(codeId)
        }
    }
}
