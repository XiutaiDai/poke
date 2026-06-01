package com.xiutai.pokequiz.data.repository

import com.xiutai.pokequiz.data.model.PokemonDetail
import com.xiutai.pokequiz.data.model.PokemonSpecies

interface PokemonRepository {
    suspend fun searchSpecies(query: String, offset: Int, limit: Int): List<PokemonSpecies>

    suspend fun getPokemonDetail(name: String): PokemonDetail
}