package com.xiutai.pokequiz

import android.app.Application
import android.content.Context
import com.xiutai.pokequiz.data.local.AppPreferences
import com.xiutai.pokequiz.data.network.PokemonGraphQlClient
import com.xiutai.pokequiz.data.repository.PokemonRepository
import com.xiutai.pokequiz.data.repository.PokemonRepositoryImpl

class PokeQuizApplication : Application() {
    val container: AppContainer by lazy {
        DefaultAppContainer(applicationContext)
    }
}

interface AppContainer {
    val repository: PokemonRepository
    val preferences: AppPreferences
}

private class DefaultAppContainer(
    context: Context
) : AppContainer {
    private val graphQlClient = PokemonGraphQlClient()

    override val repository: PokemonRepository = PokemonRepositoryImpl(graphQlClient)
    override val preferences: AppPreferences = AppPreferences(context)
}