package com.xiutai.pokequiz.feature.root

import com.xiutai.pokequiz.data.local.AppPreferences
import com.xiutai.pokequiz.testutil.MainDispatcherRule
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class RootViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val preferences = mockk<AppPreferences>()

    @Test
    fun shouldShowWelcome_updatesUiStateFromPreferences() = runTest {
        every { preferences.shouldShowWelcome } returns flowOf(true)

        val viewModel = RootViewModel(preferences)
        advanceUntilIdle()

        assertFalse(viewModel.uiState.value.isLoading)
        assertTrue(viewModel.uiState.value.shouldShowWelcome)
    }

    @Test
    fun onWelcomeDismissed_marksPreferenceAndHidesWelcome() = runTest {
        every { preferences.shouldShowWelcome } returns flowOf(true)
        coEvery { preferences.markWelcomeSeen() } returns Unit

        val viewModel = RootViewModel(preferences)
        advanceUntilIdle()

        viewModel.onWelcomeDismissed()
        advanceUntilIdle()

        assertFalse(viewModel.uiState.value.shouldShowWelcome)
        coVerify(exactly = 1) { preferences.markWelcomeSeen() }
    }
}