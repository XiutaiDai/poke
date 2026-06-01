package com.xiutai.pokequiz.data.paging

import androidx.paging.PagingConfig
import androidx.paging.PagingSource
import androidx.paging.PagingSource.LoadResult
import androidx.paging.PagingState
import com.xiutai.pokequiz.data.model.PokemonSpecies
import com.xiutai.pokequiz.data.repository.PokemonRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PokemonSpeciesPagingSourceTest {

    private val species = listOf(
        PokemonSpecies(1, "pikachu", null, null, emptyList()),
        PokemonSpecies(2, "raichu", null, null, emptyList())
    )

    @Test
    fun load_firstPage_returnsNextKey() = runTest {
        val pagingSource = PokemonSpeciesPagingSource(
            repository = FakePokemonRepository(species),
            query = "pikachu",
            pageSize = 2
        )

        val result = pagingSource.load(
            PagingSource.LoadParams.Refresh(
                key = null,
                loadSize = 2,
                placeholdersEnabled = false
            )
        )

        val page = result as LoadResult.Page
        assertEquals(species, page.data)
        assertEquals(null, page.prevKey)
        assertEquals(2, page.nextKey)
    }

    @Test
    fun load_whenRepositoryThrows_returnsError() = runTest {
        val pagingSource = PokemonSpeciesPagingSource(
            repository = object : PokemonRepository {
                override suspend fun searchSpecies(query: String, offset: Int, limit: Int): List<PokemonSpecies> {
                    throw IllegalStateException("boom")
                }

                override suspend fun getPokemonDetail(name: String) = error("unused")
            },
            query = "pikachu",
            pageSize = 2
        )

        val result = pagingSource.load(
            PagingSource.LoadParams.Refresh(
                key = 0,
                loadSize = 2,
                placeholdersEnabled = false
            )
        )

        assertTrue(result is LoadResult.Error)
    }

    @Test
    fun getRefreshKey_usesAnchorPageKeys() {
        val pagingSource = PokemonSpeciesPagingSource(
            repository = FakePokemonRepository(species),
            query = "pikachu",
            pageSize = 2
        )
        val state = PagingState(
            pages = listOf(
                LoadResult.Page(
                    data = species,
                    prevKey = 0,
                    nextKey = 4,
                    itemsBefore = 0,
                    itemsAfter = 0
                )
            ),
            anchorPosition = 1,
            config = PagingConfig(pageSize = 2),
            leadingPlaceholderCount = 0
        )

        assertEquals(2, pagingSource.getRefreshKey(state))
    }

    private class FakePokemonRepository(
        private val species: List<PokemonSpecies>
    ) : PokemonRepository {
        override suspend fun searchSpecies(query: String, offset: Int, limit: Int): List<PokemonSpecies> {
            return species
        }

        override suspend fun getPokemonDetail(name: String) = error("unused")
    }
}