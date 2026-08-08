package com.example.productxo2.presentation

import android.media.MediaPlayer
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import androidx.wear.compose.material3.Button
import androidx.wear.compose.material3.ButtonDefaults
import androidx.wear.compose.material3.FilledIconButton
import androidx.wear.compose.material3.IconButtonDefaults
import androidx.wear.compose.material3.ScreenScaffold
import androidx.wear.compose.material3.Text
import androidx.wear.compose.material3.TimeText
import androidx.wear.compose.ui.tooling.preview.WearPreviewDevices
import com.example.productxo2.R
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive

private val FondoReproductor = Color(0xFF000000)
private val TextoArtista = Color(0xFF8A8A9A)
private val BarraFondo = Color(0xFF3A3A3A)
private val BarraProgreso = Color.White
private val BotonOscuro = Color(0xFF262626)
private val AzulPlay = Color(0xFF1EA1F7)

// Ancho del "carril" de cada columna de botones y espacio entre carriles. Se usan iguales
// en la fila de anterior/play/siguiente y en la de aleatorio/lista/repetir para que las
// 3 columnas queden alineadas verticalmente entre ambas filas.
private val AnchoCarril = 40.dp
private val EspacioCarriles = 16.dp

// Cada pista trae su recurso de audio (res/raw), titulo, artista y un color de portada
// (no hay imagen real de cada album, asi que se usa un cuadrado de color con la inicial
// del titulo a modo de "caratula").
private data class Pista(
    val recursoAudio: Int,
    val titulo: String,
    val artista: String,
    val colorPortada: Color
)

private val listaReproduccion = listOf(
    Pista(
        recursoAudio = R.raw.cancion1,
        titulo = "Sunflower",
        artista = "Post Malone, Swae Lee",
        colorPortada = Color(0xFFE1A93A)
    ),
    Pista(
        recursoAudio = R.raw.cancion2,
        titulo = "Meet Me At Our Spot",
        artista = "WILLOW, THE ANXIETY, Tyler Cole",
        colorPortada = Color(0xFF3AA6A0)
    ),
    Pista(
        recursoAudio = R.raw.cancion3,
        titulo = "CHIHIRO",
        artista = "Billie Eilish",
        colorPortada = Color(0xFF6B4E8E)
    )
)

// Formatea milisegundos a "mm:ss" para mostrar en la barra de progreso.
private fun formatearTiempo(milisegundos: Int): String {
    val segundosTotales = (milisegundos / 1000).coerceAtLeast(0)
    val minutos = segundosTotales / 60
    val segundos = segundosTotales % 60
    return "%02d:%02d".format(minutos, segundos)
}

@Composable
fun ReproductorMusicaScreen(navController: NavController) {

    val anchoPantalla = LocalConfiguration.current.screenWidthDp.dp
    val paddingLateral = 22.dp
    val anchoBarra = anchoPantalla - (paddingLateral * 2)
    val contexto = LocalContext.current

    // Indice de la pista actual dentro de listaReproduccion y estado de reproduccion.
    var indicePista by remember { mutableIntStateOf(0) }
    var reproduciendo by remember { mutableStateOf(false) }
    var aleatorio by remember { mutableStateOf(false) }
    var repetirUna by remember { mutableStateOf(false) }
    var posicionActualMs by remember { mutableIntStateOf(0) }
    var duracionTotalMs by remember { mutableIntStateOf(0) }

    // Un solo MediaPlayer para toda la pantalla: se reinicia y recarga cada vez que cambia
    // la pista, en vez de crear uno nuevo por cancion.
    val reproductor = remember { MediaPlayer() }

    // Carga la pista del indice dado en el MediaPlayer. Si autoreproducir es true, arranca
    // sola apenas termina de prepararse.
    fun cargarPista(indice: Int, autoreproducir: Boolean) {
        reproductor.reset()
        val descriptor = contexto.resources.openRawResourceFd(listaReproduccion[indice].recursoAudio)
        reproductor.setDataSource(descriptor.fileDescriptor, descriptor.startOffset, descriptor.length)
        descriptor.close()
        reproductor.prepare()
        duracionTotalMs = reproductor.duration
        posicionActualMs = 0
        if (autoreproducir) {
            reproductor.start()
        }
        reproduciendo = autoreproducir
    }

    fun siguientePista() {
        indicePista = if (aleatorio) {
            listaReproduccion.indices.filter { it != indicePista }.random()
        } else {
            (indicePista + 1) % listaReproduccion.size
        }
        cargarPista(indicePista, autoreproducir = true)
    }

    fun pistaAnterior() {
        indicePista = if (aleatorio) {
            listaReproduccion.indices.filter { it != indicePista }.random()
        } else {
            (indicePista - 1 + listaReproduccion.size) % listaReproduccion.size
        }
        cargarPista(indicePista, autoreproducir = true)
    }

    fun alternarReproduccion() {
        if (reproduciendo) {
            reproductor.pause()
            reproduciendo = false
        } else {
            reproductor.start()
            reproduciendo = true
        }
    }

    // Carga la primera pista al entrar a la pantalla (sin reproducir todavia) y libera el
    // MediaPlayer al salir, para no dejar el recurso de audio abierto.
    DisposableEffect(Unit) {
        cargarPista(indicePista, autoreproducir = false)
        reproductor.setOnCompletionListener {
            if (repetirUna) {
                cargarPista(indicePista, autoreproducir = true)
            } else {
                siguientePista()
            }
        }
        onDispose {
            reproductor.release()
        }
    }

    // Mientras haya reproduccion, se actualiza la posicion actual cada medio segundo para
    // mover la barra de progreso y los tiempos en pantalla.
    LaunchedEffect(reproduciendo, indicePista) {
        while (isActive && reproduciendo) {
            posicionActualMs = reproductor.currentPosition
            delay(500)
        }
    }

    val progreso = if (duracionTotalMs > 0) {
        (posicionActualMs.toFloat() / duracionTotalMs.toFloat()).coerceIn(0f, 1f)
    } else {
        0f
    }

    ScreenScaffold(
        timeText = { TimeText() },
        scrollIndicator = null,
        contentPadding = PaddingValues(0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(FondoReproductor)
                .padding(horizontal = paddingLateral, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceEvenly
        ) {

            // ---------- Portada, titulo y artista ----------
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                // "Caratula": cuadrado de color propio de la pista con la inicial del
                // titulo en el centro, ya que no hay imagen real de cada album.
                Row(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(listaReproduccion[indicePista].colorPortada),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = listaReproduccion[indicePista].titulo.take(1).uppercase(),
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Text(
                    text = listaReproduccion[indicePista].titulo,
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 8.dp)
                )

                Text(
                    text = listaReproduccion[indicePista].artista,
                    color = TextoArtista,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Normal,
                    modifier = Modifier.padding(top = 1.dp)
                )
            }

            // ---------- Barra de progreso + tiempos ----------
            // El "fondo" gris ocupa todo el ancho de la barra; adentro, un Row relleno de
            // blanco crece con fillMaxWidth(progreso) para representar lo ya reproducido.
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Row(
                    modifier = Modifier
                        .width(anchoBarra)
                        .height(3.dp)
                        .clip(RoundedCornerShape(50))
                        .background(BarraFondo)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(progreso)
                            .background(BarraProgreso)
                    ) {}
                }

                Row(
                    modifier = Modifier
                        .width(anchoBarra)
                        .padding(top = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = formatearTiempo(posicionActualMs), color = TextoArtista, fontSize = 11.sp, fontWeight = FontWeight.Normal)
                    Text(text = formatearTiempo(duracionTotalMs), color = TextoArtista, fontSize = 11.sp, fontWeight = FontWeight.Normal)
                }
            }

            // ---------- Controles: anterior, play, siguiente ----------
            // Cada boton va dentro de un "carril" (Row) del mismo ancho (AnchoCarril) y con
            // el mismo espaciado (EspacioCarriles) que la fila de abajo. Asi las 3 columnas
            // quedan exactamente alineadas entre ambas filas, sin importar que cada boton
            // tenga un tamaño distinto (anterior/siguiente 34dp, play 38dp, etc).
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(EspacioCarriles)
            ) {
                Row(modifier = Modifier.width(AnchoCarril), horizontalArrangement = Arrangement.Center) {
                    FilledIconButton(
                        onClick = { pistaAnterior() },
                        modifier = Modifier.size(34.dp),
                        colors = IconButtonDefaults.filledIconButtonColors(
                            containerColor = BotonOscuro,
                            contentColor = Color.White
                        )
                    ) {
                        Text(text = "⏮", fontSize = 15.sp)
                    }
                }

                Row(modifier = Modifier.width(AnchoCarril), horizontalArrangement = Arrangement.Center) {
                    FilledIconButton(
                        onClick = { alternarReproduccion() },
                        modifier = Modifier.size(38.dp),
                        colors = IconButtonDefaults.filledIconButtonColors(
                            containerColor = BotonOscuro,
                            contentColor = Color.White
                        )
                    ) {
                        Text(text = if (reproduciendo) "⏸" else "▶", fontSize = 14.sp)
                    }
                }

                Row(modifier = Modifier.width(AnchoCarril), horizontalArrangement = Arrangement.Center) {
                    FilledIconButton(
                        onClick = { siguientePista() },
                        modifier = Modifier.size(34.dp),
                        colors = IconButtonDefaults.filledIconButtonColors(
                            containerColor = BotonOscuro,
                            contentColor = Color.White
                        )
                    ) {
                        Text(text = "⏭", fontSize = 15.sp)
                    }
                }
            }

            // ---------- Aleatorio, lista y repetir ----------
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(EspacioCarriles)
            ) {
                Row(modifier = Modifier.width(AnchoCarril), horizontalArrangement = Arrangement.Center) {
                    // Boton transparente (mismo criterio de "boton escondido" que HomeScreen.kt):
                    // se ve solo el simbolo, pero es clickeable. Cambia de color cuando el modo
                    // aleatorio esta activo, para dar retroalimentacion visual del estado.
                    Button(
                        onClick = { aleatorio = !aleatorio },
                        modifier = Modifier.size(28.dp),
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.Transparent,
                            contentColor = if (aleatorio) AzulPlay else TextoArtista
                        ),
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Text(text = "⇄", fontSize = 16.sp)
                    }
                }

                Row(modifier = Modifier.width(AnchoCarril), horizontalArrangement = Arrangement.Center) {
                    FilledIconButton(
                        onClick = { },
                        modifier = Modifier.size(30.dp),
                        colors = IconButtonDefaults.filledIconButtonColors(
                            containerColor = BotonOscuro,
                            contentColor = Color.White
                        )
                    ) {
                        Text(text = "☰", fontSize = 14.sp)
                    }
                }

                Row(modifier = Modifier.width(AnchoCarril), horizontalArrangement = Arrangement.Center) {
                    // Igual que el boton de aleatorio: cambia de color cuando "repetir una"
                    // esta activo.
                    Button(
                        onClick = { repetirUna = !repetirUna },
                        modifier = Modifier.size(28.dp),
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.Transparent,
                            contentColor = if (repetirUna) AzulPlay else TextoArtista
                        ),
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Text(text = "↻", fontSize = 16.sp)
                    }
                }
            }
        }
    }
}

@WearPreviewDevices
@Composable
private fun ReproductorMusicaScreenPreview() {
    ReproductorMusicaScreen(navController = rememberNavController())
}
