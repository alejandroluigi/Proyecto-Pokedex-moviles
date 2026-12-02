package com.example.pokedex.uiApp

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pokedex.data.PokemonApi
import com.example.pokedex.data.PokemonDetail
import com.example.pokedex.data.PokemonEntry
import com.example.pokedex.data.PokemonRepository
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class PokemonViewModel : ViewModel() {

    private val repository =
        PokemonRepository(PokemonApi.create())

    private val _pokemonList =
        MutableStateFlow<List<PokemonEntry>>(emptyList())

    val pokemonList: StateFlow<List<PokemonEntry>> =
        _pokemonList.asStateFlow()

    private val _pokemonDetail =
        MutableStateFlow<PokemonDetail?>(null)

    val pokemonDetail: StateFlow<PokemonDetail?> =
        _pokemonDetail.asStateFlow()

    private val _loading =
        MutableStateFlow(false)

    val loading: StateFlow<Boolean> =
        _loading.asStateFlow()

    private val _error =
        MutableStateFlow<String?>(null)

    val error: StateFlow<String?> =
        _error.asStateFlow()

    init {
        loadPokemonList()
    }

    fun loadPokemonList() {

        viewModelScope.launch {

            _loading.value = true
            _error.value = null

            try {

                _pokemonList.value =
                    repository.getPokemonList()

            } catch (e: Exception) {

                _error.value =
                    "No se pudo cargar el catálogo."

            } finally {

                _loading.value = false
            }
        }
    }

    fun loadPokemonDetail(id: String) {

        viewModelScope.launch {

            _loading.value = true
            _error.value = null
            _pokemonDetail.value = null

            try {

                _pokemonDetail.value =
                    repository.getPokemonDetailCached(id)

            } catch (e: Exception) {

                _error.value =
                    "No se pudo cargar la información."

            } finally {

                _loading.value = false
            }
        }
    }
}