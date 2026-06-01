package com.xiutai.pokequiz.data.paging

import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.xiutai.pokequiz.data.model.PokemonSpecies
import com.xiutai.pokequiz.data.repository.PokemonRepository

class PokemonSpeciesPagingSource(
    private val repository: PokemonRepository,
    private val query: String,
    private val pageSize: Int
) : PagingSource<Int, PokemonSpecies>() {

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, PokemonSpecies> {
        return try {
            val offset = params.key ?: 0
            val species = repository.searchSpecies(
                query = query,
                offset = offset,
                limit = pageSize
            )
            LoadResult.Page(
                data = species,
                prevKey = if (offset == 0) null else (offset - pageSize).coerceAtLeast(0),
                nextKey = if (species.size < pageSize) null else offset + species.size
            )
        } catch (throwable: Throwable) {
            LoadResult.Error(throwable)
        }
    }

    override fun getRefreshKey(state: PagingState<Int, PokemonSpecies>): Int? {
        return state.anchorPosition?.let { position ->
            val anchorPage = state.closestPageToPosition(position)
            anchorPage?.prevKey?.plus(pageSize) ?: anchorPage?.nextKey?.minus(pageSize)
        }
    }
}