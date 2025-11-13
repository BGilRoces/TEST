package net.uadeAplicaciones1.pokedex.viewmodel // Paquete actualizado

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import net.uadeAplicaciones1.pokedex.data.Pokemon // Importación actualizada
import net.uadeAplicaciones1.pokedex.data.PokemonRepository // Importación actualizada
import kotlinx.coroutines.launch

/**
 * Representa los posibles estados de la UI.
 */
sealed class UiState {
    object Loading : UiState()
    data class Success(val pokemonList: List<Pokemon>) : UiState()
    data class Error(val message: String) : UiState()
}

/**
 * ViewModel que gestiona la lógica de presentación de la Pokedex, usando LiveData.
 */
class PokedexViewModel(
    private val repository: PokemonRepository = PokemonRepository()
) : ViewModel() {

    // MutableLiveData para modificar el estado internamente
    private val _uiState = MutableLiveData<UiState>()

    // LiveData público e inmutable para que la Vista solo pueda observar (read-only)
    val uiState: LiveData<UiState> = _uiState

    init {
        // Inicializar con el estado de carga y solicitar los datos
        _uiState.value = UiState.Loading
        loadPokemon()
    }

    fun loadPokemon() {
        // Ejecutar en el ámbito del ViewModel para que la coroutine se cancele automáticamente
        viewModelScope.launch {
            _uiState.value = UiState.Loading // Re-activar la carga si se llama de nuevo

            try {
                val pokemonList = repository.getFirstGenerationPokemon()
                if (pokemonList.isNotEmpty()) {
                    _uiState.value = UiState.Success(pokemonList)
                } else {
                    _uiState.value = UiState.Error("No se encontraron Pokémon. ¡Vaya!")
                }
            } catch (e: Exception) {
                // Captura de errores del repositorio (ej. fallo de red)
                _uiState.value = UiState.Error("Error al cargar la lista: ${e.message ?: "Error desconocido"}")
            }
        }
    }
}