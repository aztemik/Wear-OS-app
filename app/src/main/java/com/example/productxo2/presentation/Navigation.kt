package com.example.productxo2.presentation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController


@Composable
fun     Navigation() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "home"
    ) {
        composable(route = "home") {
            HomeScreen(navController = navController)
        }

        composable(route = "appList") {
            AppList(navController = navController)
        }

        composable(route = "appGrid") {
            AppGrid(navController = navController)
        }

        composable(route = "practica7") {
            Practica7Screen(navController = navController)
        }

        composable(route = "calculadora") {
            CalculadoraScreen(navController = navController)
        }

        composable(route = "reproductorMusica") {
            ReproductorMusicaScreen(navController = navController)
        }

        composable(route = "orbitDefender") {
            OrbitDefenderScreen(navController = navController)
        }

        composable(route = "orbitDefenderHistoria") {
            OrbitDefenderHistoriaScreen(navController = navController)
        }

        composable(route = "orbitDefenderInstrucciones") {
            OrbitDefenderInstruccionesScreen(navController = navController)
        }

        composable(route = "orbitDefenderHistorial") {
            OrbitDefenderHistorialScreen(navController = navController)
        }
    }
}