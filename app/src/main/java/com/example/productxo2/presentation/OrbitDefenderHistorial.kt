package com.example.productxo2.presentation

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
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
import kotlin.math.roundToInt

// ---------- Historial de Orbit Defender ----------
// Pantalla de historial de puntajes, accesible desde el boton "Historial" del menu. Lee las
// partidas guardadas en SharedPreferences (mismo archivo y clave que OrbitDefender.kt) y las
// muestra con un mini grafico de barras y una lista, sin conectarse a ninguna base de datos.

// Mismos nombres de preferencia que OrbitDefender.kt, repetidos aqui a proposito (codigo
// explicito, sin compartir constantes privadas entre archivos).
private const val PREFS_NOMBRE = "orbit_defender_prefs"
private const val CLAVE_HISTORIAL = "historial_puntajes"
private const val SEPARADOR_HISTORIAL = ","

private val FondoHistorial = Color(0xFF000000)
private val ColorEscudo = Color(0xFF3DDC84)
private val ColorTextoApagado = Color(0xFF8A8A9A)
private val ColorDorado = Color(0xFFFFD23F)
private val ColorTarjeta = Color(0xFF17171F)

// Lee el historial guardado (texto separado por comas) como lista de enteros, en el mismo
// orden en que se jugaron las partidas (mas vieja primero).
private fun leerHistorial(preferencias: android.content.SharedPreferences): List<Int> {
    val guardado = preferencias.getString(CLAVE_HISTORIAL, "") ?: ""
    if (guardado.isBlank()) return emptyList()
    return guardado.split(SEPARADOR_HISTORIAL).mapNotNull { it.toIntOrNull() }
}

// Una partida ya jugada, lista para mostrar: numero de partida (orden cronologico) y puntaje.
private data class PartidaHistorial(
    val numero: Int,
    val puntaje: Int,
    val medalla: String?
)

@Composable
fun OrbitDefenderHistorialScreen(navController: NavController) {

    val contexto = LocalContext.current
    val preferencias = remember { contexto.getSharedPreferences(PREFS_NOMBRE, Context.MODE_PRIVATE) }
    val historial = remember { leerHistorial(preferencias) }

    val estadoLista = rememberTransformingLazyColumnState()

    ScreenScaffold(
        scrollState = estadoLista,
        scrollIndicator = { ScrollIndicator(state = estadoLista) }
    ) { paddingValues ->

        TransformingLazyColumn(
            state = estadoLista,
            modifier = Modifier
                .fillMaxSize()
                .background(FondoHistorial)
                .padding(horizontal = 16.dp),
            contentPadding = paddingValues
        ) {

            item {
                Text(
                    text = "HISTORIAL DE PARTIDAS",
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 8.dp, bottom = 12.dp)
                )
            }

            if (historial.isEmpty()) {
                item {
                    Text(
                        text = "Todavía no hay partidas registradas.\n¡Juega tu primera ronda!",
                        color = ColorTextoApagado,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Normal,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 20.dp, bottom = 20.dp)
                    )
                }
            } else {
                val mejor = historial.max()
                val promedio = (historial.sum().toFloat() / historial.size).roundToInt()

                // Chips de resumen: partidas jugadas, mejor puntaje y promedio.
                item {
                    Row(
                        modifier = Modifier.padding(bottom = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ChipEstadistica(etiqueta = "Partidas", valor = "${historial.size}")
                        ChipEstadistica(etiqueta = "Mejor", valor = "$mejor")
                        ChipEstadistica(etiqueta = "Promedio", valor = "$promedio")
                    }
                }

                // Mini grafico de barras con las ultimas partidas: cada barra crece segun el
                // puntaje relativo al mejor puntaje del historial completo, y se ve mas opaca
                // cuanto mas reciente es (asi resalta la tendencia actual, no solo el pico).
                item {
                    val ultimas = historial.takeLast(12)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 18.dp)
                            .background(ColorTarjeta, RoundedCornerShape(12.dp))
                            .padding(horizontal = 10.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.Bottom
                    ) {
                        ultimas.forEachIndexed { indice, valor ->
                            val alturaMinima = 3.dp
                            val alturaMaxima = 42.dp
                            val proporcion = if (mejor > 0) valor.toFloat() / mejor.toFloat() else 0f
                            val altura = alturaMinima + (alturaMaxima - alturaMinima) * proporcion
                            val opacidad = 0.35f + 0.65f * (indice + 1) / ultimas.size

                            Row(
                                modifier = Modifier
                                    .width(9.dp)
                                    .height(altura)
                                    .background(
                                        color = ColorEscudo.copy(alpha = opacidad),
                                        shape = RoundedCornerShape(topStart = 3.dp, topEnd = 3.dp)
                                    )
                            ) {}
                        }
                    }
                }

                item {
                    Text(
                        text = "PARTIDAS RECIENTES",
                        color = ColorEscudo,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                }

                // Top 3 puntajes de todo el historial, para repartir medallas.
                val topTres = historial.sortedDescending().take(3)

                fun medallaPara(puntaje: Int): String? = when (topTres.indexOf(puntaje)) {
                    0 -> "🥇"
                    1 -> "🥈"
                    2 -> "🥉"
                    else -> null
                }

                // Mas reciente primero, con su numero de partida en orden cronologico original.
                val partidas = historial.mapIndexed { indice, puntaje ->
                    PartidaHistorial(
                        numero = indice + 1,
                        puntaje = puntaje,
                        medalla = medallaPara(puntaje)
                    )
                }.reversed()

                items(partidas) { partida ->
                    FilaPartida(partida = partida)
                }
            }

            item {
                Button(
                    onClick = { navController.popBackStack() },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.Transparent,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .padding(top = 8.dp, bottom = 20.dp)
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
private fun ChipEstadistica(etiqueta: String, valor: String) {
    Column(
        modifier = Modifier
            .background(ColorTarjeta, RoundedCornerShape(10.dp))
            .padding(horizontal = 10.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = valor, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
        Text(text = etiqueta, color = ColorTextoApagado, fontSize = 8.sp, fontWeight = FontWeight.Normal)
    }
}

@Composable
private fun FilaPartida(partida: PartidaHistorial) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp)
            .background(ColorTarjeta, RoundedCornerShape(12.dp))
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = "Partida #${partida.numero}",
            color = ColorTextoApagado,
            fontSize = 10.sp,
            fontWeight = FontWeight.Normal
        )

        Row(
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (partida.medalla != null) {
                Text(text = partida.medalla, fontSize = 12.sp)
            }
            Text(
                text = "${partida.puntaje}",
                color = if (partida.medalla != null) ColorDorado else Color.White,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@WearPreviewDevices
@Composable
private fun OrbitDefenderHistorialScreenPreview() {
    OrbitDefenderHistorialScreen(navController = rememberNavController())
}
