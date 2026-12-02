package com.example.pokedex.uiApp

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument

@Composable
fun AppNavigation() {

    val navController = rememberNavController()
    val vm: PokemonViewModel = viewModel()

    NavHost(
        navController = navController,
        startDestination = "inicio"
    ) {

        composable("inicio") {
            HomeScreen(
                onExplore = {
                    navController.navigate("catalogo")
                },
                onAbout = {
                    navController.navigate("acerca")
                }
            )
        }

        composable("catalogo") {
            CatalogScreen(
                vm = vm,
                onPokemonClick = { id ->
                    navController.navigate("detalle/$id")
                },
                onBack = {
                    navController.popBackStack()
                },
                onAbout = {
                    navController.navigate("acerca")
                }
            )
        }

        composable(
            route = "detalle/{id}",
            arguments = listOf(
                navArgument("id") {
                    type = NavType.StringType
                }
            )
        ) { entry ->

            val id = entry.arguments?.getString("id") ?: "1"

            DetailScreen(
                id = id,
                vm = vm,
                onBack = {
                    navController.popBackStack()
                }
            )
        }

        composable("acerca") {
            AboutScreen(
                onBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}