package com.example.quiz1

import retrofit2.Call
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Url

interface ApiService {

    // Get all Pokémon types
    @GET("type")
    fun getAllTypes(): Call<TypeListResponse>

    // Get Pokémon by type
    @GET("type/{typeName}")
    fun getPokemonByType(@Path("typeName") typeName: String): Call<PokemonTypeResponse>

    // Get details for a specific Pokémon by ID
    @GET("pokemon/{id}")
    fun getPokemonDetails(@Path("id") id: Int): Call<PokemonDetails>

    // Get Pokémon species (for evolution chain)
    @GET("pokemon-species/{name}")
    fun getPokemonSpecies(@Path("name") name: String): Call<PokemonSpecies>

    // Get evolution chain from URL
    @GET
    fun getEvolutionChainByUrl(@Url url: String): Call<EvolutionChain>

    // Get all Pokémon names (for partial search)
    @GET("pokemon?limit=100000&offset=0")
    fun getAllPokemon(): Call<PokemonResponse>
}
