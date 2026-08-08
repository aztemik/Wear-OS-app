package com.example.productxo2.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import androidx.wear.compose.foundation.lazy.TransformingLazyColumn
import androidx.wear.compose.foundation.lazy.items
import androidx.wear.compose.foundation.lazy.rememberTransformingLazyColumnState
import androidx.wear.compose.material3.Button
import androidx.wear.compose.material3.ButtonDefaults
import androidx.wear.compose.material3.ScreenScaffold
import androidx.wear.compose.material3.ScrollIndicator
import androidx.wear.compose.material3.Text
import androidx.wear.compose.ui.tooling.preview.WearPreviewDevices

// ---------- Historia de Orbit Defender ----------
// Pantalla de lore, accesible desde el boton "Historia" del menu del juego. Solo texto
// (mas los mismos colores que ya usa OrbitDefender.kt para las 4 castas del Enjambre);
// no toca ninguna mecanica del juego.

// Mismos colores que OrbitDefender.kt, repetidos aqui a proposito (codigo explicito,
// sin compartir constantes privadas entre archivos).
private val FondoHistoria = Color(0xFF000000)
private val ColorEscudo = Color(0xFF3DDC84)
private val ColorTextoApagado = Color(0xFF8A8A9A)

// Una casta del Enjambre: mismo color que usa el enemigo en el juego, con nombre y
// descripcion de lore. El orden respeta el de ColoresEnemigo en OrbitDefender.kt.
private data class CastaEnjambre(
    val color: Color,
    val nombre: String,
    val descripcion: String
)

@Composable
fun OrbitDefenderHistoriaScreen(navController: NavController) {

    val estadoLista = rememberTransformingLazyColumnState()

    ScreenScaffold(
        scrollState = estadoLista,
        scrollIndicator = { ScrollIndicator(state = estadoLista) }
    ) { paddingValues ->

        TransformingLazyColumn(
            state = estadoLista,
            modifier = Modifier
                .fillMaxSize()
                .background(FondoHistoria)
                .padding(horizontal = 16.dp),
            contentPadding = paddingValues
        ) {

            item {
                Text(
                    text = "BITÁCORA DEL NÚCLEO",
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 8.dp, bottom = 10.dp)
                )
            }

            item {
                Text(
                    text = "En los confines de una estrella moribunda flota Aurora, la última " +
                        "estación-reactor de una red de colonias que alguna vez dependió de su " +
                        "energía. Su tripulación fue evacuada hace generaciones. Solo el núcleo " +
                        "sigue latiendo.",
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Normal,
                    modifier = Modifier.padding(bottom = 10.dp)
                )
            }

            item {
                Text(
                    text = "El pulso de Aurora nunca se apagó del todo, y ese resplandor atrajo " +
                        "al Enjambre: fragmentos de energía errante, mitad materia y mitad " +
                        "instinto, que devoran cualquier fuente de poder a la deriva.",
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Normal,
                    modifier = Modifier.padding(bottom = 10.dp)
                )
            }

            item {
                Text(
                    text = "Tú eres el Centinela: una inteligencia de guardia despertada por la " +
                        "primera alarma. Tu único cuerpo es un anillo de energía que giras " +
                        "alrededor del núcleo. No puedes destruir al Enjambre, solo interceptarlo " +
                        "antes de que llegue.",
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Normal,
                    modifier = Modifier.padding(bottom = 16.dp)
                )
            }

            item {
                Text(
                    text = "REGISTRO DE CAMPO — CASTAS DEL ENJAMBRE",
                    color = ColorEscudo,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }

            // Mismo orden y colores que ColoresEnemigo en OrbitDefender.kt.
            val castas = listOf(
                CastaEnjambre(
                    color = Color(0xFFFF5252),
                    nombre = "Cazadoras",
                    descripcion = "Las primeras en llegar. Directas, sin patrón, sin dudar."
                ),
                CastaEnjambre(
                    color = Color(0xFFFFD23F),
                    nombre = "Errantes",
                    descripcion = "Fragmentos inestables. Aparecen más seguido cuanto más brilla el núcleo."
                ),
                CastaEnjambre(
                    color = Color(0xFFFF6EC7),
                    nombre = "Susurros",
                    descripcion = "Casi invisibles hasta que ya están cerca del anillo."
                ),
                CastaEnjambre(
                    color = Color(0xFF64B5F6),
                    nombre = "Guardianas",
                    descripcion = "Las más antiguas del Enjambre. Dicen que recuerdan cuando Aurora tenía tripulación."
                )
            )

            items(castas) { casta ->
                FilaCasta(casta = casta)
            }

            item {
                Text(
                    text = "Cada bloqueo empuja al Enjambre un paso atrás. Cada fallo acerca el " +
                        "silencio final de Aurora. Que tu guardia no falle.",
                    color = ColorTextoApagado,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Normal,
                    modifier = Modifier.padding(top = 6.dp, bottom = 18.dp)
                )
            }

            item {
                Button(
                    onClick = { navController.popBackStack() },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.Transparent,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .padding(bottom = 20.dp)
                        .border(width = 1.dp, color = ColorTextoApagado, shape = RoundedCornerShape(50)),
                    label = {
                        Text(text = "Volver", fontSize = 11.sp, fontWeight = FontWeight.Medium)
                    }
                )
            }
        }
    }
}

@Composable
private fun FilaCasta(casta: CastaEnjambre) {
    Row(
        modifier = Modifier.padding(bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Muestra de color: mismo criterio que los "iconos" del resto de la app
        // (Modifier.size + background + CircleShape), sin usar Icon.
        Row(modifier = Modifier.size(14.dp).background(casta.color, CircleShape)) {}

        Column {
            Text(
                text = casta.nombre,
                color = Color.White,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = casta.descripcion,
                color = ColorTextoApagado,
                fontSize = 9.sp,
                fontWeight = FontWeight.Normal
            )
        }
    }
}

@WearPreviewDevices
@Composable
private fun OrbitDefenderHistoriaScreenPreview() {
    OrbitDefenderHistoriaScreen(navController = rememberNavController())
}
