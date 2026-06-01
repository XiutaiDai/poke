package com.xiutai.pokequiz.data.network

object PokemonQueries {
    const val SpeciesSearch = """
        query SpeciesSearch(${'$'}pattern: String!, ${'$'}limit: Int!, ${'$'}offset: Int!) {
          pokemon_v2_pokemonspecies(
            limit: ${'$'}limit,
            offset: ${'$'}offset,
            where: {name: {_ilike: ${'$'}pattern}},
            order_by: {id: asc}
          ) {
            id
            name
            capture_rate
            pokemon_v2_pokemoncolor {
              name
            }
            pokemon_v2_pokemons(order_by: {id: asc}) {
              id
              name
            }
          }
        }
    """

    const val PokemonDetail = """
        query PokemonDetail(${'$'}name: String!) {
          pokemon_v2_pokemon(where: {name: {_eq: ${'$'}name}}, limit: 1) {
            name
            pokemon_v2_pokemonabilities(order_by: {slot: asc}) {
              pokemon_v2_ability {
                name
              }
            }
          }
        }
    """

    fun fuzzyPattern(query: String): String {
        return if (query.isBlank()) "%" else "%${query.trim()}%"
    }
}