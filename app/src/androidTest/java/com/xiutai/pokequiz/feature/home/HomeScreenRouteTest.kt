package com.xiutai.pokequiz.feature.home

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.xiutai.pokequiz.data.model.PokemonDetail
import com.xiutai.pokequiz.data.model.PokemonSpecies
import com.xiutai.pokequiz.data.model.PokemonSummary
import com.xiutai.pokequiz.data.repository.PokemonRepository
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class HomeScreenRouteTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun homeScreenRoute_rendersSpeciesAndInvokesSelection() {
        var selectedName = ""

        composeRule.setContent {
            HomeScreenRoute(
                repository = FakePokemonRepository(),
                onPokemonSelected = { selectedName = it }
            )
        }

        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithText("Pikachu").fetchSemanticsNodes().isNotEmpty()
        }

        composeRule.onNodeWithText("Pikachu").assertIsDisplayed()
        composeRule.onNodeWithText("Raichu").performClick()

        assertEquals("raichu", selectedName)
    }

    @Test
    fun homeScreenRoute_emptyList_rendersEmptyState() {
        composeRule.setContent {
            HomeScreenRoute(
                repository = object : PokemonRepository {
                    override suspend fun searchSpecies(query: String, offset: Int, limit: Int): List<PokemonSpecies> {
                        return emptyList()
                    }

                    override suspend fun getPokemonDetail(name: String): PokemonDetail {
                        error("unused")
                    }
                },
                onPokemonSelected = {}
            )
        }

        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithText("暂时没有可展示的种类").fetchSemanticsNodes().isNotEmpty()
        }

        composeRule.onNodeWithText("暂时没有可展示的种类").assertIsDisplayed()
    }

    private class FakePokemonRepository : PokemonRepository {
        override suspend fun searchSpecies(query: String, offset: Int, limit: Int): List<PokemonSpecies> {
            return listOf(
                PokemonSpecies(
                    id = 25,
                    name = "pikachu",
                    captureRate = 190,
                    colorName = "yellow",
                    pokemons = listOf(
                        PokemonSummary(id = 26, name = "raichu")
                    )
                )
            )
        }

        override suspend fun getPokemonDetail(name: String): PokemonDetail {
            error("unused")
        }
    }
}