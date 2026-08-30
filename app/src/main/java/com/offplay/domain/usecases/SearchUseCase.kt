package com.offplay.domain.usecases

import com.offplay.data.remote.newpipe.NewPipeSearchEngine
import com.offplay.domain.models.SearchFilter
import com.offplay.domain.models.SearchResult

/**
 * Resultado sellado para manejar estados de éxito y error en la búsqueda
 */
sealed class SearchUseCaseResult {
    data class Success(val results: List<SearchResult>) : SearchUseCaseResult()
    data class Error(val message: String, val exception: Throwable? = null) : SearchUseCaseResult()
    object Loading : SearchUseCaseResult()
    object EmptyQuery : SearchUseCaseResult()
}

/**
 * UseCase para encapsular la lógica de búsqueda de YouTube.
 * Maneja errores como sin conexión o query vacía.
 */
class SearchUseCase {

    /**
     * Ejecuta una búsqueda con el término proporcionado.
     * 
     * @param query El término de búsqueda
     * @param filter El tipo de contenido a buscar
     * @return SearchUseCaseResult con los resultados o el error
     */
    suspend operator fun invoke(
        query: String,
        filter: SearchFilter = SearchFilter.ALL
    ): SearchUseCaseResult {
        // Validar query vacío
        if (query.isBlank()) {
            return SearchUseCaseResult.EmptyQuery
        }

        return try {
            val results = NewPipeSearchEngine.search(query, filter)
            
            if (results.isEmpty()) {
                SearchUseCaseResult.Success(emptyList())
            } else {
                SearchUseCaseResult.Success(results)
            }
        } catch (e: Exception) {
            // Manejar diferentes tipos de errores
            val errorMessage = when {
                e.message?.contains("connection", ignoreCase = true) == true -> 
                    "Sin conexión a internet"
                e.message?.contains("recaptcha", ignoreCase = true) == true -> 
                    "Se requiere verificación. Intenta más tarde."
                else -> "Error al buscar. Inténtalo de nuevo."
            }
            SearchUseCaseResult.Error(errorMessage, e)
        }
    }

    /**
     * Obtiene información detallada de un video específico.
     */
    suspend fun getVideoInfo(videoId: String): SearchResult? {
        return try {
            NewPipeSearchEngine.getVideoInfo(videoId)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}
