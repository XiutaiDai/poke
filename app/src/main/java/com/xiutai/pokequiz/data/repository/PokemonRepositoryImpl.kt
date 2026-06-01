package com.xiutai.pokequiz.data.repository

import com.xiutai.pokequiz.data.model.PokemonDetail
import com.xiutai.pokequiz.data.model.PokemonSpecies
import com.xiutai.pokequiz.data.network.PokemonGraphQlClient
import com.xiutai.pokequiz.data.network.PokemonQueries

class PokemonRepositoryImpl(
    private val graphQlClient: PokemonGraphQlClient
) : PokemonRepository {

    override suspend fun searchSpecies(query: String, offset: Int, limit: Int): List<PokemonSpecies> {
        return graphQlClient.searchSpecies(
            pattern = PokemonQueries.fuzzyPattern(query),
            limit = limit,
            offset = offset
        )
    }

    override suspend fun getPokemonDetail(name: String): PokemonDetail {
        return graphQlClient.pokemonDetail(name)
    }
}