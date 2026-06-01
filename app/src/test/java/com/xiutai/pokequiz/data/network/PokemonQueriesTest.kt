package com.xiutai.pokequiz.data.network

import org.junit.Assert.assertEquals
import org.junit.Test

class PokemonQueriesTest {

    @Test
    fun fuzzyPattern_blankInput_returnsWildcard() {
        assertEquals("%", PokemonQueries.fuzzyPattern("   "))
    }

    @Test
    fun fuzzyPattern_trimsAndWrapsQuery() {
        assertEquals("%pikachu%", PokemonQueries.fuzzyPattern("  pikachu  "))
    }
}