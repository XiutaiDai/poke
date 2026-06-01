package com.xiutai.pokequiz.feature.detail

import com.xiutai.pokequiz.data.model.PokemonDetail
import com.xiutai.pokequiz.data.repository.PokemonRepository
import com.xiutai.pokequiz.testutil.MainDispatcherRule
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class DetailViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = mockk<PokemonRepository>()

    @Test
    fun loadDetail_successUpdatesPokemon() = runTest {
        coEvery { repository.getPokemonDetail("pikachu") } returns PokemonDetail(
            name = "pikachu",
            abilities = listOf("static")
        )

        val viewModel = DetailViewModel(repository, "pikachu")
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertEquals("pikachu", state.pokemon?.name)
        assertNull(state.errorMessage)
    }

    @Test
    fun loadDetail_failureShowsErrorMessage() = runTest {
        coEvery { repository.getPokemonDetail("pikachu") } throws IllegalStateException("boom")

        val viewModel = DetailViewModel(repository, "pikachu")
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertEquals("boom", state.errorMessage)
    }
}