package com.xiutai.pokequiz.data.network

import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import okhttp3.Call
import okhttp3.Callback
import okhttp3.Request
import okhttp3.Response
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import okio.Timeout
import io.mockk.every
import io.mockk.mockk
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Before
import org.junit.Test
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger

class PokemonGraphQlClientTest {

    private val server = MockWebServer()

    @Before
    fun setUp() {
        server.start()
    }

    @After
    fun tearDown() {
        server.shutdown()
    }

    @Test
    fun searchSpecies_parsesSpeciesList() = runTest {
        server.enqueue(
            MockResponse().setResponseCode(200).setBody(
                """
                {
                  "data": {
                    "pokemon_v2_pokemonspecies": [
                      {
                        "id": 25,
                        "name": "pikachu",
                        "capture_rate": 190,
                        "pokemon_v2_pokemoncolor": {"name": "yellow"},
                        "pokemon_v2_pokemons": [
                          {"id": 25, "name": "pikachu"}
                        ]
                      }
                    ]
                  }
                }
                """.trimIndent()
            )
        )

        val client = PokemonGraphQlClient(
            okHttpClient = OkHttpClient(),
            endpoint = server.url("/").toString()
        )

        val result = client.searchSpecies(pattern = "%pikachu%", limit = 1, offset = 0)
        val request = server.takeRequest()
        val requestBody = request.body.readUtf8()

        assertEquals(1, result.size)
        assertEquals(25, result.first().id)
        assertEquals("pikachu", result.first().name)
        assertEquals(190, result.first().captureRate)
        assertEquals("yellow", result.first().colorName)
        assertEquals("pikachu", result.first().pokemons.first().name)
        assertTrue(requestBody.contains("SpeciesSearch"))
        assertTrue(requestBody.contains("\"pattern\":\"%pikachu%\""))
        assertTrue(requestBody.contains("\"limit\":1"))
        assertTrue(requestBody.contains("\"offset\":0"))
    }

    @Test
    fun pokemonDetail_parsesAbilities() = runTest {
        server.enqueue(
            MockResponse().setResponseCode(200).setBody(
                """
                {
                  "data": {
                    "pokemon_v2_pokemon": [
                      {
                        "name": "pikachu",
                        "pokemon_v2_pokemonabilities": [
                          {"pokemon_v2_ability": {"name": "static"}},
                          {"pokemon_v2_ability": {"name": "lightning-rod"}}
                        ]
                      }
                    ]
                  }
                }
                """.trimIndent()
            )
        )

        val client = PokemonGraphQlClient(
            okHttpClient = OkHttpClient(),
            endpoint = server.url("/").toString()
        )

        val result = client.pokemonDetail("pikachu")
        val request = server.takeRequest()
        val requestBody = request.body.readUtf8()

        assertEquals("pikachu", result.name)
        assertEquals(listOf("static", "lightning-rod"), result.abilities)
        assertTrue(requestBody.contains("PokemonDetail"))
        assertTrue(requestBody.contains("\"name\":\"pikachu\""))
    }

    @Test
    fun searchSpecies_httpFailure_throwsFriendlyMessage() = runTest {
        server.enqueue(
            MockResponse().setResponseCode(500).setBody("{}")
        )

        val client = PokemonGraphQlClient(
          okHttpClient = OkHttpClient(),
          endpoint = server.url("/").toString()
        )

        try {
            client.searchSpecies(pattern = "%pikachu%", limit = 1, offset = 0)
            fail("Expected exception")
        } catch (error: IllegalStateException) {
            assertEquals("网络请求失败，请稍后重试", error.message)
        }
    }

    @Test
    fun searchSpecies_graphQlError_throwsServerMessage() = runTest {
        server.enqueue(
            MockResponse().setResponseCode(200).setBody(
                """
                {
                  "errors": [
                    {"message": "query failed"}
                  ]
                }
                """.trimIndent()
            )
        )

        val client = PokemonGraphQlClient(
          okHttpClient = OkHttpClient(),
          endpoint = server.url("/").toString()
        )

        try {
            client.searchSpecies(pattern = "%pikachu%", limit = 1, offset = 0)
            fail("Expected exception")
        } catch (error: IllegalStateException) {
            assertEquals("query failed", error.message)
        }
    }

    @Test
    fun pokemonDetail_emptyList_throwsNotFound() = runTest {
        server.enqueue(
            MockResponse().setResponseCode(200).setBody(
                """
                {
                  "data": {
                    "pokemon_v2_pokemon": []
                  }
                }
                """.trimIndent()
            )
        )

        val client = PokemonGraphQlClient(
          okHttpClient = OkHttpClient(),
          endpoint = server.url("/").toString()
        )

        try {
            client.pokemonDetail("pikachu")
            fail("Expected exception")
        } catch (error: IllegalStateException) {
            assertEquals("未找到对应的宝可梦", error.message)
        }
    }

    @Test
    fun cancellableExecute_cancelsCallWhenCoroutineIsCancelled() = runTest {
        val enqueueCalled = CountDownLatch(1)
        val cancelCalled = CountDownLatch(1)
        val canceledCount = AtomicInteger(0)
        val fakeCall = object : Call {
          override fun request() = Request.Builder().url(server.url("/")).build()

          override fun execute(): Response {
                throw UnsupportedOperationException("Not used")
            }

          override fun enqueue(responseCallback: Callback) {
                enqueueCalled.countDown()
            }

            override fun cancel() {
                canceledCount.incrementAndGet()
                cancelCalled.countDown()
            }

            override fun isExecuted(): Boolean = true

            override fun isCanceled(): Boolean = canceledCount.get() > 0

            override fun clone(): Call = this

            override fun timeout(): Timeout = Timeout.NONE
        }

        val okHttpClient = mockk<OkHttpClient>()
        every { okHttpClient.newCall(any()) } returns fakeCall

        val client = PokemonGraphQlClient(
            okHttpClient = okHttpClient,
            endpoint = server.url("/").toString()
        )

        val requestJob = launch(start = CoroutineStart.UNDISPATCHED) {
            client.searchSpecies(pattern = "%pikachu%", limit = 1, offset = 0)
        }

        assertTrue(enqueueCalled.await(5, TimeUnit.SECONDS))
        requestJob.cancel()
        requestJob.join()

        assertTrue(cancelCalled.await(5, TimeUnit.SECONDS))
        assertTrue(requestJob.isCancelled)
        assertEquals(1, canceledCount.get())
    }
}