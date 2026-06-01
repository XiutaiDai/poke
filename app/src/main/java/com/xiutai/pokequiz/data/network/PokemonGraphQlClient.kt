package com.xiutai.pokequiz.data.network

import com.xiutai.pokequiz.core.common.AppConstants
import com.xiutai.pokequiz.data.model.PokemonDetail
import com.xiutai.pokequiz.data.model.PokemonSpecies
import com.xiutai.pokequiz.data.model.PokemonSummary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.suspendCancellableCoroutine
import okhttp3.Call
import okhttp3.Callback
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.util.concurrent.TimeUnit
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

class PokemonGraphQlClient(
    private val okHttpClient: OkHttpClient = defaultOkHttpClient(),
    private val endpoint: String = AppConstants.GraphQlEndpoint
) {
    companion object {
        fun defaultOkHttpClient(): OkHttpClient = OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .writeTimeout(15, TimeUnit.SECONDS)
            .build()
    }

    private val graphQlMediaType = "application/json; charset=utf-8".toMediaType()

    suspend fun searchSpecies(
        pattern: String,
        limit: Int,
        offset: Int
    ): List<PokemonSpecies> {
        val data = executeQuery(
            query = PokemonQueries.SpeciesSearch,
            variables = JSONObject()
                .put("pattern", pattern)
                .put("limit", limit)
                .put("offset", offset)
        )
        val species = data.optJSONArray("pokemon_v2_pokemonspecies") ?: JSONArray()

        return List(species.length()) { index ->
            val item = species.getJSONObject(index)
            val pokemons = item.optJSONArray("pokemon_v2_pokemons") ?: JSONArray()

            PokemonSpecies(
                id = item.getInt("id"),
                name = item.getString("name"),
                captureRate = item.optInt("capture_rate").takeUnless { item.isNull("capture_rate") },
                colorName = item.optJSONObject("pokemon_v2_pokemoncolor")
                    ?.optString("name")
                    ?.takeUnless { it.isBlank() },
                pokemons = List(pokemons.length()) { pokemonIndex ->
                    val pokemon = pokemons.getJSONObject(pokemonIndex)
                    PokemonSummary(
                        id = pokemon.getInt("id"),
                        name = pokemon.getString("name")
                    )
                }
            )
        }
    }

    suspend fun pokemonDetail(name: String): PokemonDetail {
        val data = executeQuery(
            query = PokemonQueries.PokemonDetail,
            variables = JSONObject().put("name", name)
        )
        val pokemon = data.optJSONArray("pokemon_v2_pokemon")
            ?.optJSONObject(0)
            ?: throw IllegalStateException("未找到对应的宝可梦")
        val abilities = pokemon.optJSONArray("pokemon_v2_pokemonabilities") ?: JSONArray()

        return PokemonDetail(
            name = pokemon.getString("name"),
            abilities = List(abilities.length()) { index ->
                abilities.getJSONObject(index)
                    .optJSONObject("pokemon_v2_ability")
                    ?.optString("name")
                    .orEmpty()
            }.filter { it.isNotBlank() }
        )
    }

    private suspend fun executeQuery(
        query: String,
        variables: JSONObject
    ): JSONObject = withContext(Dispatchers.IO) {
        val requestBody = JSONObject()
            .put("query", query)
            .put("variables", variables)
            .toString()
            .toRequestBody(graphQlMediaType)

        val request = Request.Builder()
            .url(endpoint)
            .post(requestBody)
            .build()

        val call = okHttpClient.newCall(request)
        val response = cancellableExecute(call)
        response.use {
            if (!it.isSuccessful) {
                throw IllegalStateException("网络请求失败，请稍后重试")
            }

            val responseBody = it.body?.string()
                ?: throw IllegalStateException("网络请求失败，请稍后重试")
            val payload = JSONObject(responseBody)
            val errors = payload.optJSONArray("errors")

            if (errors != null && errors.length() > 0) {
                val message = errors.optJSONObject(0)?.optString("message").orEmpty()
                throw IllegalStateException(
                    message.ifBlank { "网络请求失败，请稍后重试" }
                )
            }

            payload.optJSONObject("data")
                ?: throw IllegalStateException("网络请求失败，请稍后重试")
        }
    }

    private suspend fun cancellableExecute(call: Call): Response =
        suspendCancellableCoroutine { continuation ->
            continuation.invokeOnCancellation { call.cancel() }
            call.enqueue(object : Callback {
                override fun onResponse(call: Call, response: Response) {
                    continuation.resume(response)
                }

                override fun onFailure(call: Call, e: IOException) {
                    if (continuation.isCancelled) return
                    continuation.resumeWithException(
                        IllegalStateException("网络请求失败，请稍后重试", e)
                    )
                }
            })
        }
}