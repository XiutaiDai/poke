package com.xiutai.pokequiz.feature.detail

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.xiutai.pokequiz.R
import com.xiutai.pokequiz.data.model.PokemonDetail
import com.xiutai.pokequiz.data.model.PokemonSpecies
import com.xiutai.pokequiz.data.repository.PokemonRepository
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class DetailScreenRouteTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun detailScreenRoute_rendersPokemonAndAbilities() {
        var backClicked = false

        composeRule.setContent {
            DetailScreenRoute(
                repository = FakePokemonRepository(),
                pokemonName = "pikachu",
                onBackClick = { backClicked = true }
            )
        }

        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithText("Pikachu").fetchSemanticsNodes().isNotEmpty()
        }

        composeRule.onNodeWithText("Pikachu").assertIsDisplayed()
        composeRule.onNodeWithText("Static").assertIsDisplayed()

        val backLabel = InstrumentationRegistry.getInstrumentation()
            .targetContext
            .getString(R.string.detail_back)

        composeRule.onNodeWithContentDescription(backLabel).performClick()
        assertTrue(backClicked)
    }

    @Test
    fun detailScreenRoute_errorState_showsRetry() {
        composeRule.setContent {
            DetailScreenRoute(
                repository = object : PokemonRepository {
                    override suspend fun searchSpecies(query: String, offset: Int, limit: Int): List<PokemonSpecies> {
                        error("unused")
                    }

                    override suspend fun getPokemonDetail(name: String): PokemonDetail {
                        throw IllegalStateException("load failed")
                    }
                },
                pokemonName = "pikachu",
                onBackClick = {}
            )
        }

        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithText("load failed").fetchSemanticsNodes().isNotEmpty()
        }

        composeRule.onNodeWithText("load failed").assertIsDisplayed()
        composeRule.onNodeWithText("重试").assertIsDisplayed()
    }

    private class FakePokemonRepository : PokemonRepository {
        override suspend fun searchSpecies(query: String, offset: Int, limit: Int): List<PokemonSpecies> {
            error("unused")
        }

        override suspend fun getPokemonDetail(name: String): PokemonDetail {
            return PokemonDetail(
                name = name,
                abilities = listOf("static", "lightning-rod")
            )
        }
    }
}