package com.example.productxo2.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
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

// ---------- Instrucciones de Orbit Defender ----------
// Pantalla de manual, accesible desde el boton "Instrucciones" del menu del juego. Primero
// una leyenda visual con los mismos colores exactos que usa el juego (para reconocerlos en
// pantalla), despues los pasos numerados. Solo texto/formas, no toca ninguna mecanica.

// Mismos colores que OrbitDefender.kt, repetidos aqui a proposito (codigo explicito,
// sin compartir constantes privadas entre archivos).
private val FondoInstrucciones = Color(0xFF000000)
private val ColorNucleo = Color(0xFF6C63FF)
private val ColorEscudo = Color(0xFF3DDC84)
private val ColorTextoApagado = Color(0xFF8A8A9A)
private val ColorCorazon = Color(0xFFFF4D6D)
private val ColorOnda = Color(0xFF29E5FF)
private val ColoresEnemigo = listOf(
    Color(0xFFFF5252),
    Color(0xFFFFD23F),
    Color(0xFFFF6EC7),
    Color(0xFF64B5F6)
)

// Un paso del manual: emoji a modo de icono + texto explicativo.
private data class PasoManual(
    val emoji: String,
    val texto: String
)

@Composable
fun OrbitDefenderInstruccionesScreen(navController: NavController) {

    val estadoLista = rememberTransformingLazyColumnState()

    ScreenScaffold(
        scrollState = estadoLista,
        scrollIndicator = { ScrollIndicator(state = estadoLista) }
    ) { paddingValues ->

        TransformingLazyColumn(
            state = estadoLista,
            modifier = Modifier
                .fillMaxSize()
                .background(FondoInstrucciones)
                .padding(horizontal = 16.dp),
            contentPadding = paddingValues
        ) {

            item {
                Text(
                    text = "MANUAL DEL CENTINELA",
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 8.dp, bottom = 12.dp)
                )
            }

            // Leyenda: mismos colores exactos del juego, para que el jugador los reconozca
            // apenas entra a jugar.
            item {
                Text(
                    text = "EN PANTALLA VERÁS",
                    color = ColorEscudo,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }

            item {
                FilaLeyenda(
                    color = ColorEscudo,
                    titulo = "Tu escudo",
                    detalle = "El arco que giras arrastrando el dedo por la pantalla."
                )
            }

            item {
                FilaLeyenda(
                    color = ColorNucleo,
                    titulo = "El núcleo",
                    detalle = "Vive en el centro. Si algo lo toca, pierdes una vida."
                )
            }

            item {
                Row(
                    modifier = Modifier.padding(bottom = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        for (color in ColoresEnemigo) {
                            Row(modifier = Modifier.size(10.dp).background(color, CircleShape)) {}
                        }
                    }
                    Column {
                        Text(
                            text = "El Enjambre",
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = "Avanza en línea recta desde el borde. Interceptalo antes de que llegue.",
                            color = ColorTextoApagado,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Normal
                        )
                    }
                }
            }

            item {
                FilaLeyenda(
                    color = ColorCorazon,
                    titulo = "Corazón (♥)",
                    detalle = "Aparece cada tanto. Bloquéalo con el escudo, igual que al Enjambre, para sumar una vida."
                )
            }

            item {
                FilaLeyenda(
                    color = ColorOnda,
                    titulo = "Onda expansiva (🌀)",
                    detalle = "Más escasa que un corazón. Bloquéala para detonar una onda que arrasa con todo el Enjambre en pantalla."
                )
            }

            item {
                Text(
                    text = "CÓMO JUGAR",
                    color = ColorEscudo,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }

            val pasos = listOf(
                PasoManual(
                    emoji = "🎯",
                    texto = "Arrastra el dedo por cualquier parte de la pantalla: el escudo gira hacia donde apuntes."
                ),
                PasoManual(
                    emoji = "🛡️",
                    texto = "Bloquea al Enjambre justo cuando cruza el anillo verde. Ese anillo marca donde el escudo detecta el impacto."
                ),
                PasoManual(
                    emoji = "💔",
                    texto = "Si un fragmento llega al núcleo, pierdes una vida. Empiezas con 3 vidas por partida."
                ),
                PasoManual(
                    emoji = "🔥",
                    texto = "Bloquea sin fallar para encadenar combo: cada racha sube tu multiplicador de puntaje, hasta x4."
                ),
                PasoManual(
                    emoji = "❤️",
                    texto = "De vez en cuando aparece un corazón, viniendo igual que el Enjambre. Bloquéalo con el escudo para sumar una vida, hasta un máximo de 5."
                ),
                PasoManual(
                    emoji = "🌀",
                    texto = "Muy de vez en cuando aparece una onda expansiva. Bloquéala para detonarla: arrasa con todo el Enjambre que esté en pantalla en ese momento."
                ),
                PasoManual(
                    emoji = "⏱️",
                    texto = "Con el paso del tiempo el Enjambre aparece más seguido y más rápido. Sobrevive lo más que puedas."
                ),
                PasoManual(
                    emoji = "🏆",
                    texto = "Tu mejor puntaje se guarda solo en este reloj y aparece en la pantalla principal."
                )
            )

            items(pasos) { paso ->
                FilaPaso(paso = paso)
            }

            item {
                Text(
                    text = "El núcleo confía su última guardia a tu pulso. No falles.",
                    color = ColorTextoApagado,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Normal,
                    modifier = Modifier.padding(top = 4.dp, bottom = 18.dp)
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
private fun FilaLeyenda(color: Color, titulo: String, detalle: String) {
    Row(
        modifier = Modifier.padding(bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(modifier = Modifier.size(14.dp).background(color, CircleShape)) {}

        Column {
            Text(text = titulo, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Medium)
            Text(text = detalle, color = ColorTextoApagado, fontSize = 9.sp, fontWeight = FontWeight.Normal)
        }
    }
}

@Composable
private fun FilaPaso(paso: PasoManual) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 10.dp)
            .background(Color(0xFF17171F), RoundedCornerShape(14.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier
                .size(28.dp)
                .background(Color(0xFF232330), CircleShape),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = paso.emoji, fontSize = 14.sp)
        }

        Text(
            text = paso.texto,
            color = Color.White,
            fontSize = 10.sp,
            fontWeight = FontWeight.Normal
        )
    }
}

@WearPreviewDevices
@Composable
private fun OrbitDefenderInstruccionesScreenPreview() {
    OrbitDefenderInstruccionesScreen(navController = rememberNavController())
}
