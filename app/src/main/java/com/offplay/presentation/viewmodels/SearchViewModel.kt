package com.offplay.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.offplay.domain.models.SearchFilter
import com.offplay.domain.models.SearchResult
import com.offplay.domain.usecases.SearchUseCase
import com.offplay.domain.usecases.SearchUseCaseResult
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Estado UI para la pantalla de búsqueda (MVI pattern)
 */
data class SearchUiState(
    val query: String = "",
    val results: List<SearchResult> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val selectedFilter: SearchFilter = SearchFilter.ALL
)

/**
 * Eventos de usuario para la pantalla de búsqueda (MVI pattern)
 */
sealed class SearchEvent {
    data class OnQueryChanged(val query: String) : SearchEvent()
    data class OnFilterSelected(val filter: SearchFilter) : SearchEvent()
    data object ClearError : SearchEvent()
    data object ClearResults : SearchEvent()
}

/**
 * ViewModel para la pantalla de búsqueda usando patrón MVI
 */
class SearchViewModel : ViewModel() {

    private val searchUseCase = SearchUseCase()

    private val _uiState = MutableStateFlow(SearchUiState())
    val uiState: StateFlow<SearchUiState> = _uiState.asStateFlow()

    private var searchJob: Job? = null

    /**
     * Procesa eventos de usuario
     */
    fun onEvent(event: SearchEvent) {
        when (event) {
            is SearchEvent.OnQueryChanged -> {
                updateQuery(event.query)
            }
            is SearchEvent.OnFilterSelected -> {
                updateFilter(event.filter)
            }
            SearchEvent.ClearError -> {
                _uiState.value = _uiState.value.copy(error = null)
            }
            SearchEvent.ClearResults -> {
                _uiState.value = _uiState.value.copy(
                    results = emptyList(),
                    query = "",
                    error = null
                )
            }
        }
    }

    private fun updateQuery(query: String) {
        _uiState.value = _uiState.value.copy(query = query)
        
        // Cancelar búsqueda anterior si existe
        searchJob?.cancel()
        
        // Si el query está vacío, limpiar resultados
        if (query.isBlank()) {
            _uiState.value = _uiState.value.copy(
                results = emptyList(),
                error = null,
                isLoading = false
            )
            return
        }

        // Debounce de 500ms para evitar llamadas excesivas
        searchJob = viewModelScope.launch {
            delay(500)
            performSearch(query, _uiState.value.selectedFilter)
        }
    }

    private fun updateFilter(filter: SearchFilter) {
        _uiState.value = _uiState.value.copy(selectedFilter = filter)
        
        // Si hay un query actual, realizar búsqueda con el nuevo filtro
        val currentQuery = _uiState.value.query
        if (currentQuery.isNotBlank()) {
            performSearch(currentQuery, filter)
        }
    }

    private fun performSearch(query: String, filter: SearchFilter) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                error = null
            )

            val result = searchUseCase.invoke(query, filter)

            when (result) {
                is SearchUseCaseResult.Success -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        results = result.results,
                        error = null
                    )
                }
                is SearchUseCaseResult.Error -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        results = emptyList(),
                        error = result.message
                    )
                }
                SearchUseCaseResult.Loading -> {
                    // No hacer nada, ya estamos en estado loading
                }
                SearchUseCaseResult.EmptyQuery -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        results = emptyList(),
                        error = null
                    )
                }
            }
        }
    }

    /**
     * Búsqueda inmediata sin debounce (para cuando se selecciona un filtro)
     */
    fun searchNow() {
        val query = _uiState.value.query
        if (query.isNotBlank()) {
            performSearch(query, _uiState.value.selectedFilter)
        }
    }
}
