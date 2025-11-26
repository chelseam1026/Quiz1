package com.example.quiz1

data class Pokemon(
    val name: String,
    val url: String,
    var imageUrl: String? = null,
    var type: String? = null,
    var hp: Int? = null
)

data class PokemonDetails(
    val sprites: Sprites,
    val types: List<PokemonTypeSlot>,
    val stats: List<PokemonStatSlot>
)

data class Sprites(
    val front_default: String?
)

data class PokemonTypeSlot(
    val slot: Int,
    val type: PokemonType
)

data class PokemonType(
    val name: String
)

data class PokemonStatSlot(
    val base_stat: Int,
    val stat: PokemonStat
)

data class PokemonStat(
    val name: String
)

data class TypeListResponse(
    val results: List<TypeEntry>
)

data class TypeEntry(
    val name: String,
    val url: String
)

data class PokemonTypeResponse(
    val pokemon: List<PokemonSlot>
)

data class PokemonSlot(
    val pokemon: PokemonRef
)

data class PokemonRef(
    val name: String,
    val url: String
)

data class PokemonSpecies(
    val evolution_chain: EvolutionChainRef?
)

data class EvolutionChainRef(
    val url: String
)

data class EvolutionChain(
    val chain: ChainLink
)

data class ChainLink(
    val species: PokemonRef,
    val evolves_to: List<ChainLink>
)

data class PokemonResponse(
    val results: List<PokemonNameEntry>
)

data class PokemonNameEntry(
    val name: String,
    val url: String
)
