package com.example.pokedex.uiApp

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.CatchingPokemon
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import android.widget.Toast
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable

@Composable
fun HomeScreen(
    onExplore: () -> Unit,
    onAbout: () -> Unit
) {

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFEF5350),
                        Color(0xFFB71C1C)
                    )
                )
            )
    ) {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {

            Icon(
                imageVector = Icons.Default.CatchingPokemon,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(100.dp)
            )

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "Pokédex Kanto",
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Explora los 151 Pokémon de la primera generación. " +
                        "Descubre sus características, tipos, estadísticas " +
                        "y fortalezas.",
                color = Color.White,
                fontSize = 18.sp,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(35.dp))

            Button(
                onClick = onExplore,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.White,
                    contentColor = Color(0xFFB71C1C)
                )
            ) {
                Text(
                    "Explorar Pokédex",
                    fontSize = 18.sp
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedButton(
                onClick = onAbout,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = Color.White
                )
            ) {
                Icon(
                    Icons.Default.Info,
                    contentDescription = null
                )

                Spacer(modifier = Modifier.width(8.dp))

                Text("Acerca de")
            }
        }
    }
}

@Composable
fun PokemonCard(
    id: String,
    name: String,
    onClick: () -> Unit
) {

    val number = id.toIntOrNull() ?: 0

    val imageUrl =
        "https://raw.githubusercontent.com/PokeAPI/sprites/master/" +
                "sprites/pokemon/$id.png"

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 3.dp
        )
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            AsyncImage(
                model = imageUrl,
                contentDescription = name,
                modifier = Modifier.size(90.dp),
                contentScale = ContentScale.Fit
            )

            Column(
                modifier = Modifier.weight(1f)
            ) {

                Text(
                    text = "#${number.toString().padStart(3, '0')}",
                    color = Color.Gray
                )

                Text(
                    text = name.replaceFirstChar {
                        it.uppercase()
                    },
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun CatalogScreen(
    vm: PokemonViewModel,
    onPokemonClick: (String) -> Unit,
    onBack: () -> Unit,
    onAbout: () -> Unit
) {

    val pokemonList by vm.pokemonList.collectAsStateWithLifecycle()
    val loading by vm.loading.collectAsStateWithLifecycle()
    val error by vm.error.collectAsStateWithLifecycle()

    var searchText by rememberSaveable {
        mutableStateOf("")
    }

    val filteredPokemon = remember(
        pokemonList,
        searchText
    ) {

        pokemonList.filter { pokemon ->

            pokemon.name.contains(
                searchText.trim(),
                ignoreCase = true
            )
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF4F4F4))
    ) {

        TopAppBarPokemon(
            title = "Pokédex Kanto",
            onBack = onBack,
            onAbout = onAbout
        )

        OutlinedTextField(
            value = searchText,
            onValueChange = {
                searchText = it
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            label = {
                Text("Buscar Pokémon")
            },
            leadingIcon = {
                Icon(
                    Icons.Default.Search,
                    contentDescription = null
                )
            },
            singleLine = true
        )

        when {

            loading && pokemonList.isEmpty() -> {

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {

                    CircularProgressIndicator()
                }
            }

            error != null && pokemonList.isEmpty() -> {

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {

                    Text(error ?: "")

                    Button(
                        onClick = {
                            vm.loadPokemonList()
                        }
                    ) {
                        Text("Reintentar")
                    }
                }
            }

            filteredPokemon.isEmpty() -> {

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {

                    Text(
                        text = "No se encontraron Pokémon",
                        fontSize = 18.sp
                    )
                }
            }

            else -> {

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(12.dp)
                ) {

                    items(
                        items = filteredPokemon,
                        key = { it.name }
                    ) { pokemon ->

                        val id = pokemon.url
                            .trimEnd('/')
                            .substringAfterLast('/')

                        PokemonCard(
                            id = id,
                            name = pokemon.name,
                            onClick = {
                                onPokemonClick(id)
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TopAppBarPokemon(
    title: String,
    onBack: (() -> Unit)? = null,
    onAbout: (() -> Unit)? = null
) {

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFFB71C1C))
            .padding(horizontal = 12.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {

        if (onBack != null) {

            IconButton(
                onClick = onBack
            ) {

                Icon(
                    Icons.Default.ArrowBack,
                    contentDescription = "Regresar",
                    tint = Color.White
                )
            }
        }

        Text(
            text = title,
            modifier = Modifier.weight(1f),
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp
        )

        if (onAbout != null) {

            IconButton(
                onClick = onAbout
            ) {

                Icon(
                    Icons.Default.Info,
                    contentDescription = "Acerca de",
                    tint = Color.White
                )
            }
        }
    }
}

fun typeColor(type: String): Color {

    return when (type.lowercase()) {

        "normal" -> Color(0xFFA8A77A)
        "fire" -> Color(0xFFEE8130)
        "water" -> Color(0xFF6390F0)
        "electric" -> Color(0xFFF7D02C)
        "grass" -> Color(0xFF7AC74C)
        "ice" -> Color(0xFF96D9D6)
        "fighting" -> Color(0xFFC22E28)
        "poison" -> Color(0xFFA33EA1)
        "ground" -> Color(0xFFE2BF65)
        "flying" -> Color(0xFFA98FF3)
        "psychic" -> Color(0xFFF95587)
        "bug" -> Color(0xFFA6B91A)
        "rock" -> Color(0xFFB6A136)
        "ghost" -> Color(0xFF735797)
        "dragon" -> Color(0xFF6F35FC)
        "dark" -> Color(0xFF705746)
        "steel" -> Color(0xFFB7B7CE)
        "fairy" -> Color(0xFFD685AD)

        else -> Color.Gray
    }
}

@Composable
fun TypeChip(
    type: String
) {

    Box(
        modifier = Modifier
            .padding(4.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(typeColor(type))
            .padding(horizontal = 14.dp, vertical = 7.dp)
    ) {

        Text(
            text = type.replaceFirstChar {
                it.uppercase()
            },
            color = Color.White,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun DetailScreen(
    id: String,
    vm: PokemonViewModel,
    onBack: () -> Unit
) {

    val detail by vm.pokemonDetail.collectAsStateWithLifecycle()
    val loading by vm.loading.collectAsStateWithLifecycle()
    val error by vm.error.collectAsStateWithLifecycle()

    var selectedSprite by rememberSaveable {
        mutableStateOf("default")
    }

    var showVariants by rememberSaveable {
        mutableStateOf(false)
    }

    LaunchedEffect(id) {
        vm.loadPokemonDetail(id)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF4F4F4))
    ) {

        TopAppBarPokemon(
            title = "Detalle Pokémon",
            onBack = onBack
        )

        when {

            loading && detail == null -> {

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {

                    CircularProgressIndicator()
                }
            }

            error != null && detail == null -> {

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {

                    Text(error ?: "")

                    Button(
                        onClick = {
                            vm.loadPokemonDetail(id)
                        }
                    ) {

                        Text("Reintentar")
                    }
                }
            }

            detail != null -> {

                val pokemon = detail!!.pokemon

                val sprite = when (selectedSprite) {

                    "female" ->
                        pokemon.sprites.front_female

                    "shiny" ->
                        pokemon.sprites.front_shiny

                    "shiny_female" ->
                        pokemon.sprites.front_shiny_female

                    else ->
                        pokemon.sprites.front_default
                } ?: pokemon.sprites.front_default

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(
                            rememberScrollState()
                        )
                        .padding(16.dp)
                ) {

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = Color.White
                        )
                    ) {

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(16.dp)
                        ) {

                            AsyncImage(
                                model = sprite,
                                contentDescription = pokemon.name,
                                modifier = Modifier.size(220.dp),
                                contentScale = ContentScale.Fit
                            )

                            Text(
                                text = pokemon.name
                                    .replaceFirstChar {
                                        it.uppercase()
                                    },
                                fontSize = 30.sp,
                                fontWeight = FontWeight.Bold
                            )

                            Text(
                                text = "#${pokemon.id.toString().padStart(3, '0')}",
                                fontSize = 18.sp,
                                color = Color.Gray
                            )

                            Row(
                                horizontalArrangement =
                                    Arrangement.Center
                            ) {

                                pokemon.types.sortedBy {
                                    it.slot
                                }.forEach { type ->

                                    TypeChip(
                                        type.type.name
                                    )
                                }
                            }

                            Button(
                                onClick = {
                                    showVariants = !showVariants
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 12.dp)
                            ) {

                                Text(
                                    if (showVariants)
                                        "Ocultar variantes"
                                    else
                                        "Ver variantes"
                                )
                            }

                            if (showVariants) {

                                SpriteSelector(
                                    pokemon = pokemon,
                                    selected = selectedSprite,
                                    onSelect = {
                                        selectedSprite = it
                                    }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    InfoSection(
                        title = "Datos generales"
                    ) {

                        InfoRow(
                            "Nombre",
                            pokemon.name.replaceFirstChar {
                                it.uppercase()
                            }
                        )

                        InfoRow(
                            "Número",
                            "#${pokemon.id}"
                        )

                        InfoRow(
                            "Altura",
                            "${pokemon.height / 10.0} m"
                        )

                        InfoRow(
                            "Peso",
                            "${pokemon.weight / 10.0} kg"
                        )

                        InfoRow(
                            "Tipos",
                            pokemon.types.sortedBy {
                                it.slot
                            }.joinToString(", ") {
                                it.type.name.replaceFirstChar {
                                    it.uppercase()
                                }
                            }
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    InfoSection(
                        title = "Estadísticas base"
                    ) {

                        pokemon.stats.forEach { stat ->

                            val statName =
                                when (stat.stat.name) {

                                    "hp" -> "PS"
                                    "attack" -> "Ataque"
                                    "defense" -> "Defensa"
                                    "special-attack" ->
                                        "Ataque especial"
                                    "special-defense" ->
                                        "Defensa especial"
                                    "speed" -> "Velocidad"

                                    else -> stat.stat.name
                                }

                            StatBar(
                                name = statName,
                                value = stat.base_stat
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    DamageSection(
                        detail = detail!!
                    )
                }
            }
        }
    }
}

@Composable
fun SpriteSelector(
    pokemon: com.example.pokedex.data.PokemonResponse,
    selected: String,
    onSelect: (String) -> Unit
) {
    // Obtener el contexto dentro de la función Composable
    val context = LocalContext.current

    val variants = listOf(
        "default" to "Predeterminada",
        "female" to "Hembra",
        "shiny" to "Shiny",
        "shiny_female" to "Hembra shiny"
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 12.dp)
    ) {

        variants.forEach { (key, label) ->

            val sprite = when (key) {

                "female" -> pokemon.sprites.front_female
                "shiny" -> pokemon.sprites.front_shiny
                "shiny_female" ->
                    pokemon.sprites.front_shiny_female

                else -> pokemon.sprites.front_default
            }

            OutlinedButton(
                onClick = {
                    if (sprite != null) {
                        onSelect(key)
                    } else {
                        Toast.makeText(
                            context,
                            "Esta variante no está disponible",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 3.dp),
                enabled = sprite != null,
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = Color(0xFFB71C1C)
                )
            ) {

                Text(
                    if (selected == key)
                        "✓ $label"
                    else
                        label
                )
            }
        }
    }
}

@Composable
fun InfoSection(
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        )
    ) {

        Column(
            modifier = Modifier.padding(16.dp)
        ) {

            Text(
                text = title,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(12.dp))

            content()
        }
    }
}

@Composable
fun InfoRow(
    label: String,
    value: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp), // Espacio mínimo entre textos
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontWeight = FontWeight.Bold
        )

        Text(
            text = value,
            modifier = Modifier.weight(1f), // Ahora este toma el espacio restante y hace salto de línea
            textAlign = TextAlign.End
        )
    }
}




@Composable
fun StatBar(
    name: String,
    value: Int
) {

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp)
    ) {

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {

            Text(
                text = name,
                fontWeight = FontWeight.Medium
            )

            Text(
                text = value.toString(),
                fontWeight = FontWeight.Bold
            )
        }

        LinearProgressIndicator(
            progress = { (value / 255f).coerceIn(0f, 1f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(8.dp)),
            color = Color(0xFFEF5350),
            trackColor = Color(0xFFE0E0E0)
        )
    }
}

@Composable
fun DamageSection(
    detail: com.example.pokedex.data.PokemonDetail
) {

    val allTypes = listOf(
        "normal", "fire", "water", "electric",
        "grass", "ice", "fighting", "poison",
        "ground", "flying", "psychic", "bug",
        "rock", "ghost", "dragon", "dark",
        "steel", "fairy"
    )

    val defensiveTypes = detail.typeInfo

    fun multiplierAgainst(
        attackType: String
    ): Double {

        var multiplier = 1.0

        defensiveTypes.forEach { defender ->

            val relations = defender.damageRelations

            when {

                relations.no_damage_from.any {
                    it.name == attackType
                } -> {
                    multiplier = 0.0
                }

                multiplier != 0.0 -> {

                    if (
                        relations.double_damage_from.any {
                            it.name == attackType
                        }
                    ) {
                        multiplier *= 2.0
                    }

                    if (
                        relations.half_damage_from.any {
                            it.name == attackType
                        }
                    ) {
                        multiplier *= 0.5
                    }
                }
            }
        }

        return multiplier
    }

    val weaknesses = allTypes.filter {
        multiplierAgainst(it) > 1.0
    }

    val resistances = allTypes.filter {
        multiplierAgainst(it) > 0.0 &&
                multiplierAgainst(it) < 1.0
    }

    val immunities = allTypes.filter {
        multiplierAgainst(it) == 0.0
    }

    val offensiveStrengths = detail.typeInfo
        .flatMap { it.damageRelations.double_damage_to }
        .map { it.name }
        .distinct()

    InfoSection(
        title = "Efectividad de tipos"
    ) {

        DamageCategory(
            title = "Debilidades",
            description = "Tipos de ataque que causan más daño",
            types = weaknesses,
            multiplier = { multiplierAgainst(it) }
        )

        Spacer(modifier = Modifier.height(12.dp))

        DamageCategory(
            title = "Resistencias",
            description = "Tipos de ataque que causan menos daño",
            types = resistances,
            multiplier = { multiplierAgainst(it) }
        )

        Spacer(modifier = Modifier.height(12.dp))

        DamageCategory(
            title = "Inmunidades",
            description = "Tipos de ataque que no causan daño",
            types = immunities,
            multiplier = { multiplierAgainst(it) }
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Fortalezas ofensivas",
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp
        )

        Text(
            text = "Tipos de Pokémon contra los que sus ataques " +
                    "son supereficaces.",
            color = Color.Gray
        )

        if (offensiveStrengths.isEmpty()) {

            Text("No hay datos disponibles.")

        } else {

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Start
            ) {

                // Se utiliza FlowRow para permitir varias filas.
                androidx.compose.foundation.layout.FlowRow {

                    offensiveStrengths.forEach { type ->

                        TypeChip(type)
                    }
                }
            }
        }
    }
}

@Composable
fun DamageCategory(
    title: String,
    description: String,
    types: List<String>,
    multiplier: (String) -> Double
) {

    Column {

        Text(
            text = title,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp
        )

        Text(
            text = description,
            color = Color.Gray
        )

        if (types.isEmpty()) {

            Text(
                text = "No se encontraron tipos.",
                modifier = Modifier.padding(top = 6.dp)
            )

        } else {

            androidx.compose.foundation.layout.FlowRow {

                types.forEach { type ->

                    Column(
                        horizontalAlignment =
                            Alignment.CenterHorizontally
                    ) {

                        TypeChip(type)

                        Text(
                            text = "×${multiplier(type)}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AboutScreen(
    onBack: () -> Unit
) {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF4F4F4))
    ) {

        TopAppBarPokemon(
            title = "Acerca de",
            onBack = onBack
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(
                    rememberScrollState()
                )
                .padding(20.dp)
        ) {

            InfoSection(
                title = "Pokédex Kanto"
            ) {

                Text(
                    text = "Aplicación móvil desarrollada en Android " +
                            "Studio con Kotlin y Jetpack Compose. " +
                            "Permite consultar los 151 Pokémon de la " +
                            "primera generación mediante PokéAPI."
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            InfoSection(
                title = "Creador"
            ) {

                InfoRow(
                    "Alumno",
                    "Lopez Meza Alejandro"
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            InfoSection(
                title = "Información académica"
            ) {

                InfoRow(
                    "Asignatura",
                    "Programacion en dispositivos moviles"
                )

                InfoRow(
                    "Grupo",
                    "210"
                )

                InfoRow(
                    "Versión",
                    "1.0.0"
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            InfoSection(
                title = "Créditos"
            ) {

                Text(
                    text = "Datos de Pokémon obtenidos mediante " +
                            "PokéAPI."
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "API: https://pokeapi.co/"
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Sprites: Pokémon sprites disponibles " +
                            "mediante PokéAPI y su repositorio."
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Pokémon y sus nombres son marcas " +
                            "registradas de Nintendo, Game Freak " +
                            "y The Pokémon Company."
                )
            }
        }
    }
}




