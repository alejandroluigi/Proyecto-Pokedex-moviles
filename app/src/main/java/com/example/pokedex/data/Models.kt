package com.example.pokedex.data

data class PokemonListResponse(
    val results: List<PokemonEntry>
)

data class PokemonEntry(
    val name: String,
    val url: String
)

data class PokemonResponse(
    val id: Int,
    val name: String,
    val height: Int,
    val weight: Int,
    val types: List<PokemonTypeSlot>,
    val stats: List<PokemonStatSlot>,
    val sprites: PokemonSprites
)

data class PokemonTypeSlot(
    val slot: Int,
    val type: NamedResource
)

data class PokemonStatSlot(
    val base_stat: Int,
    val stat: NamedResource
)

data class NamedResource(
    val name: String,
    val url: String
)

data class PokemonSprites(
    val front_default: String?,
    val front_female: String?,
    val front_shiny: String?,
    val front_shiny_female: String?
)

data class TypeResponse(
    val name: String,
    val damage_relations: DamageRelations
)

data class DamageRelations(
    val double_damage_from: List<NamedResource>,
    val half_damage_from: List<NamedResource>,
    val no_damage_from: List<NamedResource>,

    val double_damage_to: List<NamedResource>,
    val half_damage_to: List<NamedResource>,
    val no_damage_to: List<NamedResource>
)

data class PokemonTypeInfo(
    val name: String,
    val damageRelations: DamageRelations
)

data class PokemonDetail(
    val pokemon: PokemonResponse,
    val typeInfo: List<PokemonTypeInfo>
)