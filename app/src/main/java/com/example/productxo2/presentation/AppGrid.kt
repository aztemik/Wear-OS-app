package com.example.productxo2.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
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
import androidx.wear.compose.material3.EdgeButton
import androidx.wear.compose.material3.ScreenScaffold
import androidx.wear.compose.material3.ScrollIndicator
import androidx.wear.compose.material3.Text
import androidx.wear.compose.ui.tooling.preview.WearPreviewDevices

private val Fondo = Color(0xFF000000)

// Una app de la cuadricula: nombre, emoji (icono simple, como en AppList.kt), color del
// circulo y, si tiene, la ruta de navegacion a la que lleva al tocarla.
data class AppIcono(
    val nombre: String,
    val emoji: String,
    val colorIcono: Color,
    val ruta: String? = null
)

@Composable
fun AppGrid(navController: NavController) {

    val apps = listOf(
        AppIcono("Alarm", "⏰", Color(0xFFFFD23F)),
        AppIcono("Contacts", "👤", Color(0xFFFFFFFF)),
        AppIcono("Phone", "📱", Color(0xFFEDE6D4)),
        AppIcono("Flashlight", "🔦", Color(0xFFD9DCEF)),
        AppIcono("Settings", "⚙️", Color(0xFFEDE6D4)),
        AppIcono("Messages", "💬", Color(0xFF2D6CDF)),
        AppIcono("PlayStore", "▶️", Color(0xFFFFFFFF)),
        AppIcono("No1", "🤖", Color(0xFF3DDC84)),
        AppIcono("Timer", "⏳", Color(0xFF80D8E6)),
        AppIcono("Diseños practica 7", "🎨", Color(0xFFD68FC7), "practica7"),
        AppIcono("Calculadora", "🧮", Color(0xFF9AD6C8), "calculadora"),
        AppIcono("Reproductor", "🎵", Color(0xFF6C63FF), "reproductorMusica"),
        AppIcono("Orbit Defender", "🛡️", Color(0xFFFF6B4A), "orbitDefender"),
    )

    // GridView: se agrupan de a 3 para armar filas de 3 apps, como en apps1.png / apps2.png.
    val filas = apps.chunked(3)

    // Estado de scroll de la TransformingLazyColumn.
    // ScalingLazyColumn (androidx.wear.compose.material, no permitido aqui) escalaba y desvanecia
    // los items automaticamente al acercarse a los bordes. TransformingLazyColumn es su reemplazo
    // en Material3: hace scroll igual que una LazyColumn, pero deja el efecto de "achicarse hacia
    // los bordes" como algo que la propia lista maneja a traves de este mismo estado.
    val estadoLista = rememberTransformingLazyColumnState()

    ScreenScaffold(
        scrollState = estadoLista,
        // Componente nuevo 1: ScrollIndicator. Es la barrita a la derecha que marca en que parte
        // del scroll estamos (lo que se ve bajando en apps2.png).
        scrollIndicator = { ScrollIndicator(state = estadoLista) },
        // Componente nuevo 2: EdgeButton. Es el boton grande tipo pildora pegado abajo de la
        // pantalla (el "List view" de apps3ListView.png).
        edgeButton = {
            // Pendiente: por ahora es solo visual. Falta la logica para alternar entre
            // GridView (3 apps por fila) y ListView (1 app por fila) al tocarlo.
            EdgeButton(onClick = { }) {
                Text(
                    text = "List view",
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    ) { paddingValues ->

        TransformingLazyColumn(
            state = estadoLista,
            modifier = Modifier
                .fillMaxSize()
                .background(Fondo)
                .padding(horizontal = 14.dp),
            contentPadding = paddingValues
        ) {

            item {
                Text(
                    text = "Apps",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(vertical = 10.dp)
                )
            }

            items(filas) { fila ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    for (app in fila) {
                        if (app.ruta != null) {
                            // Celda clickeable: se envuelve en un Button transparente,
                            // igual criterio que el "boton escondido" de HomeScreen.kt.
                            Button(
                                onClick = { navController.navigate(app.ruta) },
                                shape = RectangleShape,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color.Transparent,
                                    contentColor = Color.White
                                ),
                                contentPadding = PaddingValues(0.dp),
                                label = {
                                    AppCelda(
                                        nombre = app.nombre,
                                        emoji = app.emoji,
                                        colorIcono = app.colorIcono
                                    )
                                }
                            )
                        } else {
                            AppCelda(
                                nombre = app.nombre,
                                emoji = app.emoji,
                                colorIcono = app.colorIcono
                            )
                        }
                    }
                }
            }
        }
    }
}

// Ancho fijo e igual para las 3 celdas de cada fila. Al ser el mismo valor siempre
// (sin importar el largo del nombre), el Row de la fila queda simetrico: mismo hueco
// entre columna 1-2 que entre columna 2-3.
private val AnchoCelda = 62.dp

@Composable
private fun AppCelda(nombre: String, emoji: String, colorIcono: Color) {
    // Icono circular con el emoji centrado y el nombre debajo. Mismo criterio que AppList.kt:
    // un string simple hace de "icono", sin usar Image/Icon.
    // El ancho fijo hace que el nombre se centre y haga wrap dentro de su propia celda,
    // en vez de desbordarse sobre el nombre de la celda vecina (pasaba con nombres largos).
    Column(
        modifier = Modifier.width(AnchoCelda),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier
                .size(46.dp)
                .background(colorIcono, CircleShape),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = emoji, fontSize = 20.sp)
        }

        Text(
            text = nombre,
            color = Color.White,
            fontSize = 9.sp,
            fontWeight = FontWeight.Normal,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp)
        )
    }
}

@WearPreviewDevices
@Composable
private fun AppGridPreview() {
    AppGrid(navController = rememberNavController())
}
