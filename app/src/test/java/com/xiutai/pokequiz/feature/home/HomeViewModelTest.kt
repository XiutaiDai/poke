package com.xiutai.pokequiz.feature.home

import com.xiutai.pokequiz.core.common.AppConstants
import com.xiutai.pokequiz.data.model.PokemonDetail
import com.xiutai.pokequiz.data.model.PokemonSpecies
import com.xiutai.pokequiz.data.repository.PokemonRepository
import com.xiutai.pokequiz.testutil.MainDispatcherRule
import app.cash.turbine.test
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = object : PokemonRepository {
        override suspend fun searchSpecies(query: String, offset: Int, limit: Int): List<PokemonSpecies> {
            return emptyList()
        }

        override suspend fun getPokemonDetail(name: String): PokemonDetail {
            error("unused")
        }
    }

    @Test
    fun searchInput_trimsAndDebouncesPagingRequests() = runTest {
        val viewModel = HomeViewModel(repository)
        viewModel.onSearchInputChange("  pikachu  ")

        viewModel.speciesPagingData.test {
            advanceTimeBy(AppConstants.SearchDebounceMillis - 1)
            expectNoEvents()

            advanceTimeBy(1)
            awaitItem()

            viewModel.onSearchInputChange("pikachu")
            advanceTimeBy(AppConstants.SearchDebounceMillis)
            expectNoEvents()

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun stateUpdatesScrollAndInput() {
        val viewModel = HomeViewModel(repository)

        viewModel.onSearchInputChange("charizard")
        viewModel.onListPositionChange(index = 3, offset = 120)

        assertEquals(
            HomeSearchState(input = "charizard", scrollIndex = 3, scrollOffset = 120),
            viewModel.state.value
        )
    }
}