package com.example.pokedex.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class PokemonRepository(
    private val api: PokemonApi
) {

    private val typeCache =
        mutableMapOf<String, TypeResponse>()

    suspend fun getPokemonList(): List<PokemonEntry> =
        withContext(Dispatchers.IO) {

            api.getPokemonList(
                limit = 151,
                offset = 0
            ).results
        }

    suspend fun getPokemonDetailCached(
        id: String
    ): PokemonDetail = withContext(Dispatchers.IO) {

        val pokemon = api.getPokemon(id)

        val typeInfo = pokemon.types.map { slot ->

            val name = slot.type.name

            val response = typeCache[name]
                ?: api.getType(name).also {
                    typeCache[name] = it
                }

            PokemonTypeInfo(
                name = name,
                damageRelations =
                    response.damage_relations
            )
        }

        PokemonDetail(
            pokemon = pokemon,
            typeInfo = typeInfo
        )
    }
}