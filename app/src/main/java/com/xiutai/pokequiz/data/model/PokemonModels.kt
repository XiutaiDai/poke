package com.xiutai.pokequiz.data.model

data class PokemonSummary(
    val id: Int,
    val name: String
)

data class PokemonSpecies(
    val id: Int,
    val name: String,
    val captureRate: Int?,
    val colorName: String?,
    val pokemons: List<PokemonSummary>
)

data class PokemonDetail(
    val name: String,
    val abilities: List<String>
)