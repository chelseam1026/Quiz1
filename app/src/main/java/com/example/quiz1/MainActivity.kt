package com.example.quiz1

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.Editable
import android.text.TextWatcher
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.Spinner
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.quiz1.adapter.PokemonAdapter
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class MainActivity : AppCompatActivity() {

    private lateinit var spinnerTypes: Spinner
    private lateinit var recyclerPokemon: RecyclerView
    private lateinit var progressBar: ProgressBar
    private lateinit var editSearchPokemon: EditText

    private lateinit var adapter: PokemonAdapter
    private val pokemonList = ArrayList<Pokemon>()
    private val typeList = ArrayList<String>()
    private val allPokemonMasterList = ArrayList<String>()
    private val addedPokemonNames = HashSet<String>()
    private val fetchedEvolutionChains = HashSet<String>()

    private val handler = Handler(Looper.getMainLooper())
    private var searchRunnable: Runnable? = null
    private val searchDelay = 400L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        spinnerTypes = findViewById(R.id.spinnerTypes)
        recyclerPokemon = findViewById(R.id.recyclerPokemon)
        progressBar = findViewById(R.id.progressBar)
        editSearchPokemon = findViewById(R.id.editSearchPokemon)

        recyclerPokemon.layoutManager = LinearLayoutManager(this)
        adapter = PokemonAdapter(pokemonList)
        recyclerPokemon.adapter = adapter

        loadAllPokemonNames()
        loadTypes()

        editSearchPokemon.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                searchRunnable?.let { handler.removeCallbacks(it) }

                val query = s.toString().trim().lowercase()
                searchRunnable = Runnable {
                    addedPokemonNames.clear()
                    fetchedEvolutionChains.clear()
                    pokemonList.clear()
                    adapter.notifyDataSetChanged()

                    if (query.isNotEmpty()) {
                        val matches = allPokemonMasterList.filter { it.lowercase().startsWith(query) }
                        if (matches.isNotEmpty()) {
                            for (name in matches) {
                                searchPokemon(name)
                            }
                        }
                    }
                }
                handler.postDelayed(searchRunnable!!, searchDelay)
            }
        })
    }

    private fun loadAllPokemonNames() {
        val api = RetrofitClient.instance
        api.getAllPokemon().enqueue(object : Callback<PokemonResponse> {
            override fun onResponse(call: Call<PokemonResponse>, response: Response<PokemonResponse>) {
                val list = response.body()?.results ?: emptyList()
                allPokemonMasterList.clear()
                allPokemonMasterList.addAll(list.map { it.name })
            }
            override fun onFailure(call: Call<PokemonResponse>, t: Throwable) {}
        })
    }

    private fun loadTypes() {
        progressBar.visibility = ProgressBar.VISIBLE
        val api = RetrofitClient.instance

        api.getAllTypes().enqueue(object : Callback<TypeListResponse> {
            override fun onResponse(call: Call<TypeListResponse>, response: Response<TypeListResponse>) {
                val types = response.body()?.results ?: emptyList()
                typeList.clear()
                typeList.addAll(types.map { it.name })
                val dropdownAdapter = android.widget.ArrayAdapter(this@MainActivity, R.layout.item_spinner, typeList)
                dropdownAdapter.setDropDownViewResource(R.layout.item_spinner)
                spinnerTypes.adapter = dropdownAdapter

                spinnerTypes.setSelection(0)
                loadPokemonByType(typeList[0])

                spinnerTypes.setOnItemSelectedListener(object : android.widget.AdapterView.OnItemSelectedListener {
                    override fun onItemSelected(parent: android.widget.AdapterView<*>, view: android.view.View?, position: Int, id: Long) {
                        addedPokemonNames.clear()
                        fetchedEvolutionChains.clear()
                        loadPokemonByType(typeList[position])
                    }
                    override fun onNothingSelected(parent: android.widget.AdapterView<*>) {}
                })
            }

            override fun onFailure(call: Call<TypeListResponse>, t: Throwable) {
                progressBar.visibility = ProgressBar.GONE
                Toast.makeText(this@MainActivity, "Error loading types", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun loadPokemonByType(typeName: String) {
        progressBar.visibility = ProgressBar.VISIBLE
        pokemonList.clear()
        adapter.notifyDataSetChanged()
        addedPokemonNames.clear()
        fetchedEvolutionChains.clear()

        val api = RetrofitClient.instance
        api.getPokemonByType(typeName).enqueue(object : Callback<PokemonTypeResponse> {
            override fun onResponse(call: Call<PokemonTypeResponse>, response: Response<PokemonTypeResponse>) {
                val list = response.body()?.pokemon ?: emptyList()
                for (entry in list) {
                    val pokemon = Pokemon(entry.pokemon.name, entry.pokemon.url)
                    if (!addedPokemonNames.contains(pokemon.name)) {
                        addedPokemonNames.add(pokemon.name)
                        pokemonList.add(pokemon)
                    }
                }
                fetchDetailsForType(typeName)
            }

            override fun onFailure(call: Call<PokemonTypeResponse>, t: Throwable) {
                progressBar.visibility = ProgressBar.GONE
                Toast.makeText(this@MainActivity, "Error loading Pokémon", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun fetchDetailsForType(typeName: String) {
        val api = RetrofitClient.instance
        var loadedCount = 0
        val total = pokemonList.size

        for (pokemon in pokemonList) {
            val id = pokemon.url.trimEnd('/').substringAfterLast("/").toInt()
            api.getPokemonDetails(id).enqueue(object : Callback<PokemonDetails> {
                override fun onResponse(call: Call<PokemonDetails>, response: Response<PokemonDetails>) {
                    val details = response.body()
                    pokemon.imageUrl = details?.sprites?.front_default
                    pokemon.type = details?.types?.firstOrNull()?.type?.name
                    pokemon.hp = details?.stats?.firstOrNull { it.stat.name == "hp" }?.base_stat
                    adapter.notifyDataSetChanged()
                    loadedCount++
                    if (loadedCount == total) {
                        progressBar.visibility = ProgressBar.GONE
                        Toast.makeText(this@MainActivity, "Loaded Pokémon of type $typeName!", Toast.LENGTH_SHORT).show()
                    }
                }

                override fun onFailure(call: Call<PokemonDetails>, t: Throwable) {
                    loadedCount++
                    if (loadedCount == total) {
                        progressBar.visibility = ProgressBar.GONE
                        Toast.makeText(this@MainActivity, "Loaded Pokémon of type $typeName!", Toast.LENGTH_SHORT).show()
                    }
                }
            })
        }
    }

    private fun searchPokemon(nameQuery: String) {
        val api = RetrofitClient.instance
        api.getPokemonSpecies(nameQuery.lowercase()).enqueue(object : Callback<PokemonSpecies> {
            override fun onResponse(call: Call<PokemonSpecies>, response: Response<PokemonSpecies>) {
                val species = response.body() ?: return
                val evoUrl = species.evolution_chain?.url ?: return

                if (fetchedEvolutionChains.contains(evoUrl)) return
                fetchedEvolutionChains.add(evoUrl)

                api.getEvolutionChainByUrl(evoUrl).enqueue(object : Callback<EvolutionChain> {
                    override fun onResponse(call: Call<EvolutionChain>, response: Response<EvolutionChain>) {
                        val chain = response.body()?.chain ?: return
                        val evoNames = mutableListOf<String>()
                        collectEvolutionNames(chain, evoNames)
                        loadPokemonDetailsByNames(evoNames)
                    }

                    override fun onFailure(call: Call<EvolutionChain>, t: Throwable) {}
                })
            }

            override fun onFailure(call: Call<PokemonSpecies>, t: Throwable) {}
        })
    }

    private fun collectEvolutionNames(chain: ChainLink?, list: MutableList<String>) {
        chain ?: return
        list.add(chain.species.name)
        for (evo in chain.evolves_to) {
            collectEvolutionNames(evo, list)
        }
    }

    private fun loadPokemonDetailsByNames(names: List<String>) {
        val api = RetrofitClient.instance
        for (name in names) {
            if (addedPokemonNames.contains(name)) continue
            addedPokemonNames.add(name)

            val id = allPokemonMasterList.indexOf(name) + 1
            api.getPokemonDetails(id).enqueue(object : Callback<PokemonDetails> {
                override fun onResponse(call: Call<PokemonDetails>, response: Response<PokemonDetails>) {
                    val details = response.body() ?: return
                    val pokemon = Pokemon(name, "url")
                    pokemon.imageUrl = details.sprites.front_default
                    pokemon.type = details.types.firstOrNull()?.type?.name
                    pokemon.hp = details.stats.firstOrNull { it.stat.name == "hp" }?.base_stat
                    pokemonList.add(pokemon)
                    adapter.notifyDataSetChanged()
                    progressBar.visibility = ProgressBar.GONE
                }

                override fun onFailure(call: Call<PokemonDetails>, t: Throwable) {
                    progressBar.visibility = ProgressBar.GONE
                }
            })
        }
    }
}
