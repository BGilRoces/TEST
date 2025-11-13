package net.uadeAplicaciones1.pokedex.data // Paquete actualizado

import com.google.gson.annotations.SerializedName

/**
 * Clase de datos que representa un Pokémon.
 */
data class Pokemon(
    @SerializedName("name") // Mapeo desde JSON
    val name: String,
    @SerializedName("url") // Mapeo desde JSON
    val url: String
) {
    // Función de utilidad para extraer el ID del Pokémon de la URL
    fun getPokemonId(): Int {
        val segments = url.split("/")
        return segments[segments.size - 2].toIntOrNull() ?: 0
    }

    // Función de utilidad para obtener la URL de la imagen del sprite oficial
    fun getImageUrl(): String {
        val id = getPokemonId()
        // URL del arte oficial de GitHub PokeAPI
        return "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/$id.png"
    }
}

/**
 * Estructura de respuesta de la PokeAPI para la lista principal de Pokémon.
 */
data class PokemonListResponse(
    @SerializedName("count")
    val count: Int,
    @SerializedName("next")
    val next: String?,
    @SerializedName("results")
    val results: List<Pokemon>
)