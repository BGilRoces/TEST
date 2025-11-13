package net.uadeAplicaciones1.pokedex.data // Paquete actualizado

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query

// 1. Interfaz de Retrofit para definir el endpoint de la API
interface PokedexService {
    @GET("pokemon")
    // Usamos 'suspend' para que Retrofit ejecute la llamada de red en un hilo seguro
    suspend fun getPokemonList(
        @Query("limit") limit: Int = 151,
        @Query("offset") offset: Int = 0
    ): PokemonListResponse
}

// 2. Objeto para inicializar Retrofit
object RetrofitClient {
    private const val BASE_URL = "https://pokeapi.co/api/v2/"

    val instance: PokedexService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(PokedexService::class.java)
    }
}

/**
 * Repositorio que maneja la lógica de negocio, usando Retrofit.
 */
class PokemonRepository(
    private val service: PokedexService = RetrofitClient.instance
) {

    /**
     * Obtiene los Pokémon de la primera generación (Kanto).
     */
    suspend fun getFirstGenerationPokemon(): List<Pokemon> {
        return try {
            // Llama al servicio de Retrofit con límite 151 y offset 0
            val response = service.getPokemonList(limit = 151, offset = 0)
            response.results
        } catch (e: Exception) {
            // Manejo de errores (ej. sin conexión a internet)
            println("Error en Repositorio al obtener Pokémon: ${e.message}")
            emptyList() // Devolver lista vacía en caso de error
        }
    }
}