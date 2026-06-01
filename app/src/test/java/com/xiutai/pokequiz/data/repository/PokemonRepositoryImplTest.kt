package com.xiutai.pokequiz.data.repository

import com.xiutai.pokequiz.data.model.PokemonDetail
import com.xiutai.pokequiz.data.model.PokemonSpecies
import com.xiutai.pokequiz.data.network.PokemonGraphQlClient
import com.xiutai.pokequiz.data.network.PokemonQueries
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class PokemonRepositoryImplTest {

    private val graphQlClient = mockk<PokemonGraphQlClient>()
    private val repository = PokemonRepositoryImpl(graphQlClient)

    @Test
    fun searchSpecies_forwardsFuzzyQueryToGraphQlClient() = runTest {
        val species = listOf(
            PokemonSpecies(1, "pikachu", null, null, emptyList())
        )
        coEvery {
            graphQlClient.searchSpecies(pattern = "%pikachu%", limit = 20, offset = 40)
        } returns species

        val result = repository.searchSpecies(query = "  pikachu  ", offset = 40, limit = 20)

        assertEquals(species, result)
        coVerify(exactly = 1) {
            graphQlClient.searchSpecies(pattern = "%pikachu%", limit = 20, offset = 40)
        }
    }

    @Test
    fun getPokemonDetail_delegatesToGraphQlClient() = runTest {
        val detail = PokemonDetail(name = "pikachu", abilities = listOf("static"))
        coEvery { graphQlClient.pokemonDetail("pikachu") } returns detail

        val result = repository.getPokemonDetail("pikachu")

        assertEquals(detail, result)
        coVerify(exactly = 1) { graphQlClient.pokemonDetail("pikachu") }
    }
}