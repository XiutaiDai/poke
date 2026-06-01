package com.xiutai.pokequiz.core.navigation

import org.junit.Assert.assertEquals
import org.junit.Test

class AppDestinationTest {

    @Test
    fun createRoute_encodesPokemonName() {
        assertEquals("detail/mr%20mime", AppDestination.Detail.createRoute("mr mime"))
    }
}