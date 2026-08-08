package com.example.productxo2.presentation

import android.content.Context
import android.graphics.Paint
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import androidx.wear.compose.foundation.lazy.TransformingLazyColumn
import androidx.wear.compose.foundation.lazy.TransformingLazyColumnState
import androidx.wear.compose.foundation.lazy.rememberTransformingLazyColumnState
import androidx.wear.compose.material3.Button
import androidx.wear.compose.material3.ButtonDefaults
import androidx.wear.compose.material3.EdgeButton
import androidx.wear.compose.material3.ScreenScaffold
import androidx.wear.compose.material3.Text
import androidx.wear.compose.ui.tooling.preview.WearPreviewDevices
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

// ---------- Orbit Defender ----------
// Juego arcade en tiempo real pensado para pantalla redonda de reloj: un nucleo vive en el
// centro y los enemigos avanzan en linea recta desde el borde hacia el. El jugador arrastra
// el dedo por la pantalla para rotar un escudo alrededor del nucleo y bloquearlos justo antes
// de que lleguen. La dificultad (velocidad y frecuencia de aparicion) sube con el tiempo.

private val FondoJuego = Color(0xFF000000)
private val ColorBorde = Color(0xFF2A2A3E)
private val ColorAnilloEscudo = Color(0xFF3A3A55)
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

// Radio (fraccion de 0 a 1, siendo 1 el borde) donde vive el anillo del escudo.
private const val ZONA_ESCUDO = 0.32f

// Grosor de la banda de deteccion del escudo (fraccion de radio): el enemigo se
// considera bloqueado en cualquier frame en que su radio caiga dentro de esta banda,
// no solo en el instante exacto en que cruza ZONA_ESCUDO. Asi no se "escapan" enemigos
// que el jugador si alcanzo a interceptar visualmente.
private const val GROSOR_BANDA_ESCUDO = 0.10f

// Medio ancho del arco del escudo, en grados (ancho total = el doble de esto).
private const val MEDIO_ANCHO_ESCUDO_DEG = 32f

private const val VIDAS_INICIALES = 3
private const val VIDAS_MAXIMAS = 5

// Un corazon aparece cada tanto, en un intervalo aleatorio dentro de este rango (segundos).
private const val INTERVALO_MIN_CORAZON = 9f
private const val INTERVALO_MAX_CORAZON = 16f

// El poder de onda expansiva es mas escaso que un corazon: aparece con menos frecuencia.
private const val INTERVALO_MIN_ONDA = 16f
private const val INTERVALO_MAX_ONDA = 26f

// Cuanto dura, en segundos, la animacion de la onda expansiva al detonar.
private const val DURACION_ONDA = 0.6f

private const val PREFS_NOMBRE = "orbit_defender_prefs"
private const val CLAVE_HIGH_SCORE = "high_score"

// Historial de puntajes: se guarda como texto separado por comas (sin base de datos, todo
// local). Se recorta a las ultimas MAX_HISTORIAL partidas para que la preferencia no crezca
// sin limite con el tiempo.
private const val CLAVE_HISTORIAL = "historial_puntajes"
private const val SEPARADOR_HISTORIAL = ","
private const val MAX_HISTORIAL = 50

// Cada N bloqueos seguidos sin fallar, sube un nivel el multiplicador de puntaje.
private const val BLOQUEOS_POR_NIVEL_COMBO = 3
private const val MULTIPLICADOR_COMBO_MAX = 4
private const val PUNTOS_BASE = 10

// Cuanto dura, en segundos, la animacion del destello al bloquear un enemigo.
private const val DURACION_ESTALLIDO = 0.35f

private enum class EstadoJuego { MENU, JUGANDO, GAME_OVER }

// Forma con la que se dibuja cada casta del Enjambre (ver OrbitDefenderHistoria.kt /
// OrbitDefenderInstrucciones.kt para el lore y la leyenda de cada una). El circulo se deja
// igual que siempre para las Cazadoras; el resto usa una figura distinta para que se
// distingan de un vistazo, no solo por color.
private enum class FormaEnemigo { CIRCULO, TRIANGULO, DIAMANTE, HEXAGONO }

// Mismo orden e indice que ColoresEnemigo: color[i] siempre viene con forma[i].
private val FormasEnemigo = listOf(
    FormaEnemigo.CIRCULO,    // Cazadoras (rojo): la bolita clasica, sin cambios.
    FormaEnemigo.TRIANGULO,  // Errantes (amarillo): fragmento inestable, filoso.
    FormaEnemigo.DIAMANTE,   // Susurros (rosa): afilado, casi invisible hasta que esta cerca.
    FormaEnemigo.HEXAGONO    // Guardianas (azul): las mas antiguas, forma de placa blindada.
)

// Que tan rapido gira cada forma mientras cae hacia el nucleo (grados totales, de borde a
// centro). El circulo no gira (0): esa es la bolita "de siempre", sin cambios visuales.
private fun velocidadRotacion(forma: FormaEnemigo): Float = when (forma) {
    FormaEnemigo.CIRCULO -> 0f
    FormaEnemigo.TRIANGULO -> 720f
    FormaEnemigo.DIAMANTE -> 480f
    FormaEnemigo.HEXAGONO -> 240f
}

// Un enemigo en camino hacia el nucleo: angulo fijo (viene en linea recta) y radio que
// baja de 1f (borde) a 0f (centro) con el paso del tiempo, a su propia velocidad.
private data class Enemigo(
    val id: Long,
    val anguloDeg: Float,
    val radio: Float,
    val velocidad: Float,
    val color: Color,
    val forma: FormaEnemigo
)

// Destello que queda un instante donde se bloqueo un enemigo: un anillo que se expande
// y se desvanece. "progreso" va de 0f (recien creado) a 1f (listo para eliminar).
private data class Estallido(
    val anguloDeg: Float,
    val progreso: Float,
    val color: Color
)

// Un corazon de vida extra: viaja igual que un Enemigo (angulo fijo, radio de 1f a 0f), pero
// si el jugador lo bloquea con el escudo suma una vida en vez de quitarla. Si llega al nucleo
// sin ser bloqueado, se pierde sin penalizar.
private data class Corazon(
    val id: Long,
    val anguloDeg: Float,
    val radio: Float,
    val velocidad: Float
)

// Poder de onda expansiva: viaja igual que un Enemigo o un Corazon. Si el jugador lo bloquea
// con el escudo, detona una onda que barre TODA la pantalla y destruye a todo el Enjambre
// que este en camino en ese momento. Si llega al nucleo sin ser bloqueado, se pierde.
private data class PoderOnda(
    val id: Long,
    val anguloDeg: Float,
    val radio: Float,
    val velocidad: Float
)

// Multiplicador de puntaje segun la racha actual de bloqueos consecutivos.
private fun multiplicadorDeCombo(combo: Int): Int {
    return (1 + combo / BLOQUEOS_POR_NIVEL_COMBO).coerceAtMost(MULTIPLICADOR_COMBO_MAX)
}

// Agrega el puntaje de la partida recien terminada al historial guardado en SharedPreferences,
// recortando las partidas mas viejas si se pasa de MAX_HISTORIAL.
private fun guardarPuntajeEnHistorial(preferencias: android.content.SharedPreferences, puntaje: Int) {
    val guardado = preferencias.getString(CLAVE_HISTORIAL, "") ?: ""
    val lista = if (guardado.isBlank()) {
        mutableListOf()
    } else {
        guardado.split(SEPARADOR_HISTORIAL).mapNotNull { it.toIntOrNull() }.toMutableList()
    }
    lista.add(puntaje)
    while (lista.size > MAX_HISTORIAL) {
        lista.removeAt(0)
    }
    preferencias.edit().putString(CLAVE_HISTORIAL, lista.joinToString(SEPARADOR_HISTORIAL)).apply()
}

@Composable
fun OrbitDefenderScreen(navController: NavController) {

    val contexto = LocalContext.current
    val preferencias = remember { contexto.getSharedPreferences(PREFS_NOMBRE, Context.MODE_PRIVATE) }
    var mejorPuntaje by remember { mutableStateOf(preferencias.getInt(CLAVE_HIGH_SCORE, 0)) }

    var estado by remember { mutableStateOf(EstadoJuego.MENU) }
    var puntaje by remember { mutableStateOf(0) }
    var vidas by remember { mutableStateOf(VIDAS_INICIALES) }
    var anguloJugador by remember { mutableStateOf(270f) }
    val enemigos = remember { mutableStateListOf<Enemigo>() }
    val estallidos = remember { mutableStateListOf<Estallido>() }
    val corazones = remember { mutableStateListOf<Corazon>() }
    val poderesOnda = remember { mutableStateListOf<PoderOnda>() }
    var siguienteId by remember { mutableStateOf(0L) }
    var siguienteIdCorazon by remember { mutableStateOf(0L) }
    var siguienteIdOnda by remember { mutableStateOf(0L) }
    var tiempoTranscurrido by remember { mutableStateOf(0f) }
    var flashNucleo by remember { mutableStateOf(0f) }
    var pulsoEscudo by remember { mutableStateOf(0f) }
    var pulsoVida by remember { mutableStateOf(0f) }
    var combo by remember { mutableStateOf(0) }
    var comboPulso by remember { mutableStateOf(0f) }
    // 1f = sin onda activa. Al detonar se pone en 0f y crece hasta 1f (igual criterio que
    // "progreso" en Estallido: 0 recien creada, 1 lista para terminar).
    var ondaProgreso by remember { mutableStateOf(1f) }

    val vibrador = remember {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val gestor = contexto.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
            gestor.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            contexto.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        }
    }

    val generadorTonos = remember { ToneGenerator(AudioManager.STREAM_MUSIC, 70) }
    DisposableEffect(Unit) {
        onDispose { generadorTonos.release() }
    }

    // Mientras se esta jugando, la pantalla no se apaga ni entra en modo ambiente sola
    // (cortaria la partida a mitad de camino). En el menu y en game over se libera de nuevo.
    val vistaActual = LocalView.current
    DisposableEffect(estado) {
        vistaActual.keepScreenOn = estado == EstadoJuego.JUGANDO
        onDispose { vistaActual.keepScreenOn = false }
    }

    fun vibrarCorto() {
        vibrador.vibrate(VibrationEffect.createOneShot(20, VibrationEffect.DEFAULT_AMPLITUDE))
    }

    fun vibrarLargo() {
        vibrador.vibrate(VibrationEffect.createOneShot(120, VibrationEffect.DEFAULT_AMPLITUDE))
    }

    fun sonarBloqueo() {
        generadorTonos.startTone(ToneGenerator.TONE_PROP_ACK, 80)
    }

    fun sonarFallo() {
        generadorTonos.startTone(ToneGenerator.TONE_PROP_NACK, 120)
    }

    fun sonarGameOver() {
        generadorTonos.startTone(ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD, 400)
    }

    // Tono distinto (doble beep) al bloquear enemigos, para que ganar una vida se sienta
    // claramente diferente a un bloqueo normal.
    fun sonarVida() {
        generadorTonos.startTone(ToneGenerator.TONE_PROP_BEEP2, 150)
    }

    // Tono mas dramatico para la onda expansiva, distinto a todo lo demas.
    fun sonarOnda() {
        generadorTonos.startTone(ToneGenerator.TONE_CDMA_CONFIRM, 300)
    }

    fun iniciarJuego() {
        puntaje = 0
        vidas = VIDAS_INICIALES
        enemigos.clear()
        estallidos.clear()
        corazones.clear()
        poderesOnda.clear()
        anguloJugador = 270f
        tiempoTranscurrido = 0f
        flashNucleo = 0f
        pulsoEscudo = 0f
        pulsoVida = 0f
        combo = 0
        comboPulso = 0f
        ondaProgreso = 1f
        estado = EstadoJuego.JUGANDO
    }

    // Bucle del juego: se reinicia cada vez que "estado" cambia, pero solo corre mientras
    // estado sea JUGANDO. Usa withFrameNanos para sincronizarse con cada frame de dibujo.
    LaunchedEffect(estado) {
        if (estado != EstadoJuego.JUGANDO) return@LaunchedEffect

        var ultimoNano = withFrameNanos { it }
        var tiempoDesdeSpawn = 0f
        var tiempoDesdeSpawnCorazon = 0f
        var siguienteSpawnCorazon = Random.nextFloat() *
            (INTERVALO_MAX_CORAZON - INTERVALO_MIN_CORAZON) + INTERVALO_MIN_CORAZON
        var tiempoDesdeSpawnOnda = 0f
        var siguienteSpawnOnda = Random.nextFloat() *
            (INTERVALO_MAX_ONDA - INTERVALO_MIN_ONDA) + INTERVALO_MIN_ONDA

        while (estado == EstadoJuego.JUGANDO) {
            val ahoraNano = withFrameNanos { it }
            val dt = ((ahoraNano - ultimoNano) / 1_000_000_000f).coerceIn(0f, 0.05f)
            ultimoNano = ahoraNano
            tiempoTranscurrido += dt
            tiempoDesdeSpawn += dt

            // Dificultad: aparecen mas seguido y mas rapido mientras mas dura la partida.
            val intervaloSpawn = (1.5f - tiempoTranscurrido * 0.015f).coerceAtLeast(0.55f)
            if (tiempoDesdeSpawn >= intervaloSpawn) {
                tiempoDesdeSpawn = 0f
                val velocidadBase = 0.16f + tiempoTranscurrido * 0.0035f
                val indiceCasta = Random.nextInt(ColoresEnemigo.size)
                enemigos.add(
                    Enemigo(
                        id = siguienteId,
                        anguloDeg = Random.nextFloat() * 360f,
                        radio = 1f,
                        velocidad = velocidadBase * (0.85f + Random.nextFloat() * 0.35f),
                        color = ColoresEnemigo[indiceCasta],
                        forma = FormasEnemigo[indiceCasta]
                    )
                )
                siguienteId += 1
            }

            for (i in enemigos.indices.reversed()) {
                val enemigo = enemigos[i]
                val nuevoRadio = enemigo.radio - enemigo.velocidad * dt

                // Mientras el enemigo este dentro de la banda del escudo (no solo en el
                // instante exacto en que la cruza) se revisa, frame a frame, si el escudo
                // lo esta tocando. Asi cualquier contacto real lo elimina, sin "escapes".
                val dentroDeLaBanda = nuevoRadio >= ZONA_ESCUDO - GROSOR_BANDA_ESCUDO / 2f &&
                    nuevoRadio <= ZONA_ESCUDO + GROSOR_BANDA_ESCUDO / 2f
                if (dentroDeLaBanda) {
                    val diferencia = diferenciaAngular(anguloJugador, enemigo.anguloDeg)
                    if (diferencia <= MEDIO_ANCHO_ESCUDO_DEG) {
                        combo += 1
                        puntaje += PUNTOS_BASE * multiplicadorDeCombo(combo)
                        pulsoEscudo = 1f
                        comboPulso = 1f
                        estallidos.add(
                            Estallido(anguloDeg = enemigo.anguloDeg, progreso = 0f, color = enemigo.color)
                        )
                        enemigos.removeAt(i)
                        vibrarCorto()
                        sonarBloqueo()
                        continue
                    }
                }

                if (nuevoRadio <= 0f) {
                    enemigos.removeAt(i)
                    vidas -= 1
                    combo = 0
                    flashNucleo = 1f
                    if (vidas <= 0) {
                        estado = EstadoJuego.GAME_OVER
                        vibrarLargo()
                        sonarGameOver()
                    } else {
                        vibrarLargo()
                        sonarFallo()
                    }
                } else {
                    enemigos[i] = enemigo.copy(radio = nuevoRadio)
                }
            }

            // Corazon de vida extra: aparece cada tanto (intervalo aleatorio), viajando igual
            // que un enemigo. Si ya se esta al maximo de vidas, no se genera (no tendria caso).
            tiempoDesdeSpawnCorazon += dt
            if (tiempoDesdeSpawnCorazon >= siguienteSpawnCorazon) {
                tiempoDesdeSpawnCorazon = 0f
                siguienteSpawnCorazon = Random.nextFloat() *
                    (INTERVALO_MAX_CORAZON - INTERVALO_MIN_CORAZON) + INTERVALO_MIN_CORAZON
                if (vidas < VIDAS_MAXIMAS) {
                    corazones.add(
                        Corazon(
                            id = siguienteIdCorazon,
                            anguloDeg = Random.nextFloat() * 360f,
                            radio = 1f,
                            velocidad = 0.12f * (0.9f + Random.nextFloat() * 0.2f)
                        )
                    )
                    siguienteIdCorazon += 1
                }
            }

            for (i in corazones.indices.reversed()) {
                val corazon = corazones[i]
                val nuevoRadio = corazon.radio - corazon.velocidad * dt

                // Mismo criterio de banda que con los enemigos: se detecta el bloqueo en
                // cualquier frame dentro de la banda, no solo en el instante exacto.
                val dentroDeLaBanda = nuevoRadio >= ZONA_ESCUDO - GROSOR_BANDA_ESCUDO / 2f &&
                    nuevoRadio <= ZONA_ESCUDO + GROSOR_BANDA_ESCUDO / 2f
                if (dentroDeLaBanda) {
                    val diferencia = diferenciaAngular(anguloJugador, corazon.anguloDeg)
                    if (diferencia <= MEDIO_ANCHO_ESCUDO_DEG) {
                        vidas = (vidas + 1).coerceAtMost(VIDAS_MAXIMAS)
                        pulsoEscudo = 1f
                        pulsoVida = 1f
                        estallidos.add(
                            Estallido(anguloDeg = corazon.anguloDeg, progreso = 0f, color = ColorCorazon)
                        )
                        corazones.removeAt(i)
                        vibrarCorto()
                        sonarVida()
                        continue
                    }
                }

                // Si no lo alcanzas a tiempo, se pierde sin penalizar (a diferencia de un
                // enemigo, no resta vidas).
                if (nuevoRadio <= 0f) {
                    corazones.removeAt(i)
                } else {
                    corazones[i] = corazon.copy(radio = nuevoRadio)
                }
            }

            // Poder de onda expansiva: mas escaso que un corazon. Al bloquearlo, detona una
            // onda que barre toda la pantalla y destruye a todo el Enjambre que este en
            // camino en ese instante.
            tiempoDesdeSpawnOnda += dt
            if (tiempoDesdeSpawnOnda >= siguienteSpawnOnda) {
                tiempoDesdeSpawnOnda = 0f
                siguienteSpawnOnda = Random.nextFloat() *
                    (INTERVALO_MAX_ONDA - INTERVALO_MIN_ONDA) + INTERVALO_MIN_ONDA
                poderesOnda.add(
                    PoderOnda(
                        id = siguienteIdOnda,
                        anguloDeg = Random.nextFloat() * 360f,
                        radio = 1f,
                        velocidad = 0.11f * (0.9f + Random.nextFloat() * 0.2f)
                    )
                )
                siguienteIdOnda += 1
            }

            for (i in poderesOnda.indices.reversed()) {
                val poder = poderesOnda[i]
                val nuevoRadio = poder.radio - poder.velocidad * dt

                val dentroDeLaBanda = nuevoRadio >= ZONA_ESCUDO - GROSOR_BANDA_ESCUDO / 2f &&
                    nuevoRadio <= ZONA_ESCUDO + GROSOR_BANDA_ESCUDO / 2f
                if (dentroDeLaBanda) {
                    val diferencia = diferenciaAngular(anguloJugador, poder.anguloDeg)
                    if (diferencia <= MEDIO_ANCHO_ESCUDO_DEG) {
                        // Detona: cada enemigo en pantalla suma puntos y deja su propio
                        // destello, como si la onda los hiciera estallar a todos a la vez.
                        for (enemigo in enemigos) {
                            puntaje += PUNTOS_BASE
                            estallidos.add(
                                Estallido(anguloDeg = enemigo.anguloDeg, progreso = 0f, color = enemigo.color)
                            )
                        }
                        enemigos.clear()
                        ondaProgreso = 0f
                        pulsoEscudo = 1f
                        poderesOnda.removeAt(i)
                        vibrarLargo()
                        sonarOnda()
                        continue
                    }
                }

                if (nuevoRadio <= 0f) {
                    poderesOnda.removeAt(i)
                } else {
                    poderesOnda[i] = poder.copy(radio = nuevoRadio)
                }
            }

            // Avanza la animacion de la onda expansiva mientras este activa (progreso < 1f).
            if (ondaProgreso < 1f) {
                ondaProgreso = (ondaProgreso + dt / DURACION_ONDA).coerceAtMost(1f)
            }

            // Avanza y descarta los destellos ya terminados.
            for (j in estallidos.indices.reversed()) {
                val estallido = estallidos[j]
                val nuevoProgreso = estallido.progreso + dt / DURACION_ESTALLIDO
                if (nuevoProgreso >= 1f) {
                    estallidos.removeAt(j)
                } else {
                    estallidos[j] = estallido.copy(progreso = nuevoProgreso)
                }
            }

            if (flashNucleo > 0f) flashNucleo = (flashNucleo - dt * 3f).coerceAtLeast(0f)
            if (pulsoEscudo > 0f) pulsoEscudo = (pulsoEscudo - dt * 4f).coerceAtLeast(0f)
            if (comboPulso > 0f) comboPulso = (comboPulso - dt * 2.5f).coerceAtLeast(0f)
            if (pulsoVida > 0f) pulsoVida = (pulsoVida - dt * 2.5f).coerceAtLeast(0f)
        }
    }

    // Guarda el record y agrega la partida al historial apenas termina.
    LaunchedEffect(estado) {
        if (estado == EstadoJuego.GAME_OVER) {
            if (puntaje > mejorPuntaje) {
                mejorPuntaje = puntaje
                preferencias.edit().putInt(CLAVE_HIGH_SCORE, puntaje).apply()
            }
            guardarPuntajeEnHistorial(preferencias, puntaje)
        }
    }

    // El menu es la unica pantalla de este juego con scroll (tiene su propio ScreenScaffold,
    // con TransformingLazyColumn + EdgeButton). Juego y game over usan el scaffold simple de
    // siempre, sin scroll, porque dibujan a pantalla completa.
    if (estado == EstadoJuego.MENU) {
        val estadoListaMenu = rememberTransformingLazyColumnState()

        ScreenScaffold(
            scrollState = estadoListaMenu,
            timeText = {},
            edgeButton = {
                EdgeButton(
                    onClick = { iniciarJuego() },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ColorEscudo,
                        contentColor = Color.Black
                    )
                ) {
                    Text(text = "▶  Jugar", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }
            }
        ) { paddingValues ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(FondoJuego)
            ) {
                PantallaMenuJuego(
                    mejorPuntaje = mejorPuntaje,
                    estadoLista = estadoListaMenu,
                    paddingValues = paddingValues,
                    onHistoria = { navController.navigate("orbitDefenderHistoria") },
                    onInstrucciones = { navController.navigate("orbitDefenderInstrucciones") },
                    onHistorial = { navController.navigate("orbitDefenderHistorial") },
                    onVolver = { navController.popBackStack() }
                )
            }
        }
    } else {
        ScreenScaffold(
            timeText = {},
            scrollIndicator = null,
            contentPadding = PaddingValues(0.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(FondoJuego)
            ) {
                when (estado) {
                    EstadoJuego.JUGANDO -> PantallaEnJuego(
                        anguloJugador = anguloJugador,
                        onAnguloCambiado = { anguloJugador = it },
                        enemigos = enemigos,
                        estallidos = estallidos,
                        corazones = corazones,
                        poderesOnda = poderesOnda,
                        puntaje = puntaje,
                        vidas = vidas,
                        multiplicador = multiplicadorDeCombo(combo),
                        comboPulso = comboPulso,
                        flashNucleo = flashNucleo,
                        pulsoEscudo = pulsoEscudo,
                        pulsoVida = pulsoVida,
                        ondaProgreso = ondaProgreso
                    )

                    EstadoJuego.GAME_OVER -> PantallaFinDeJuego(
                        puntaje = puntaje,
                        mejorPuntaje = mejorPuntaje,
                        onReintentar = { iniciarJuego() },
                        // Vuelve al menu del juego (no sale de Orbit Defender): al terminar
                        // una partida, "salir" del juego no tiene sentido, solo dejar de jugar.
                        onMenu = { estado = EstadoJuego.MENU }
                    )

                    EstadoJuego.MENU -> Unit // manejado en la rama de arriba
                }
            }
        }
    }
}

// Menu principal, ahora en una TransformingLazyColumn: con solo Column no habia forma de
// garantizar que todo entrara sin recortarse contra el borde del reloj. Al ser lista, si un
// dispositivo es mas chico el contenido hace scroll en vez de comerse el ultimo boton. El
// "Jugar" vive aparte, como EdgeButton fijo abajo (pasado por el ScreenScaffold que llama a
// esta funcion), asi siempre esta a la vista sin importar el scroll.
@Composable
private fun PantallaMenuJuego(
    mejorPuntaje: Int,
    estadoLista: TransformingLazyColumnState,
    paddingValues: PaddingValues,
    onHistoria: () -> Unit,
    onInstrucciones: () -> Unit,
    onHistorial: () -> Unit,
    onVolver: () -> Unit
) {
    TransformingLazyColumn(
        state = estadoLista,
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
        contentPadding = paddingValues
    ) {
        // Insignia circular del Centinela: mismo criterio de "icono" que el resto de la app
        // (Row + background + CircleShape con un emoji centrado), pero con un aro que la
        // destaca, a modo de logo del juego.
        item {
            Row(
                modifier = Modifier
                    .padding(top = 4.dp, bottom = 8.dp)
                    .size(56.dp)
                    .background(ColorEscudo.copy(alpha = 0.16f), CircleShape)
                    .border(width = 2.dp, color = ColorEscudo, shape = CircleShape),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = "🛡️", fontSize = 26.sp)
            }
        }

        item {
            Text(
                text = "ORBIT",
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
        }

        item {
            Text(
                text = "DEFENDER",
                color = ColorEscudo,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 12.dp)
            )
        }

        // Puntaje como "chip" en vez de texto suelto: mas llamativo y separa visualmente
        // el bloque de titulo del bloque de acciones.
        item {
            Row(
                modifier = Modifier
                    .padding(bottom = 16.dp)
                    .background(ColorAnilloEscudo, RoundedCornerShape(50))
                    .padding(horizontal = 14.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(text = "★", color = Color(0xFFFFD23F), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Text(
                    text = "Mejor puntaje: $mejorPuntaje",
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        // Boton "Historial": lista de partidas anteriores. Acento dorado, el mismo color
        // de la estrella del chip de arriba, para asociarlo visualmente con "puntajes".
        item {
            Button(
                onClick = onHistorial,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Transparent,
                    contentColor = Color(0xFFFFD23F)
                ),
                modifier = Modifier
                    .padding(bottom = 6.dp)
                    .border(width = 1.dp, color = Color(0xFFFFD23F), shape = RoundedCornerShape(50)),
                label = {
                    Text(text = "📊  Historial", fontSize = 11.sp, fontWeight = FontWeight.Medium)
                }
            )
        }

        // Boton "Historia": lleva a la bitacora de lore de Aurora y el Enjambre.
        // Con borde del color del escudo para diferenciarlo del "Volver" de abajo.
        item {
            Button(
                onClick = onHistoria,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Transparent,
                    contentColor = ColorEscudo
                ),
                modifier = Modifier.border(width = 1.dp, color = ColorEscudo, shape = RoundedCornerShape(50)),
                label = {
                    Text(text = "📜  Historia", fontSize = 11.sp, fontWeight = FontWeight.Medium)
                }
            )
        }

        // Boton "Instrucciones": manual de juego. Acento morado (color del nucleo) para
        // diferenciarlo del verde de Historia.
        item {
            Button(
                onClick = onInstrucciones,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Transparent,
                    contentColor = ColorNucleo
                ),
                modifier = Modifier
                    .padding(top = 6.dp)
                    .border(width = 1.dp, color = ColorNucleo, shape = RoundedCornerShape(50)),
                label = {
                    Text(text = "🎮  Instrucciones", fontSize = 11.sp, fontWeight = FontWeight.Medium)
                }
            )
        }

        item {
            Text(
                text = "Arrastra para rotar el escudo",
                color = ColorTextoApagado,
                fontSize = 9.sp,
                fontWeight = FontWeight.Normal,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp, bottom = 10.dp)
            )
        }

        // Boton "Volver": borde visible + texto claro, para que no se pierda contra
        // el fondo negro (con solo el color apagado de antes casi no se distinguia).
        item {
            Button(
                onClick = onVolver,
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

@Composable
private fun PantallaEnJuego(
    anguloJugador: Float,
    onAnguloCambiado: (Float) -> Unit,
    enemigos: List<Enemigo>,
    estallidos: List<Estallido>,
    corazones: List<Corazon>,
    poderesOnda: List<PoderOnda>,
    puntaje: Int,
    vidas: Int,
    multiplicador: Int,
    comboPulso: Float,
    flashNucleo: Float,
    pulsoEscudo: Float,
    pulsoVida: Float,
    ondaProgreso: Float
) {
    // Pinceles para dibujar corazon y onda como caracteres reales (no hay Icon disponible,
    // y un simple circulo no se leeria como corazon ni como poder especial).
    val densidad = LocalDensity.current
    val pinturaCorazon = remember {
        Paint().apply {
            isAntiAlias = true
            textAlign = Paint.Align.CENTER
            color = ColorCorazon.toArgb()
            textSize = with(densidad) { 15.dp.toPx() }
        }
    }
    val pinturaOnda = remember {
        Paint().apply {
            isAntiAlias = true
            textAlign = Paint.Align.CENTER
            color = ColorOnda.toArgb()
            textSize = with(densidad) { 16.dp.toPx() }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {

        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    // Toda la pantalla es la superficie de control: arrastrar el dedo por
                    // cualquier punto apunta el escudo hacia ese angulo respecto al centro.
                    detectDragGestures(
                        onDragStart = { offset ->
                            onAnguloCambiado(calcularAngulo(offset, size))
                        }
                    ) { cambio, _ ->
                        onAnguloCambiado(calcularAngulo(cambio.position, size))
                        cambio.consume()
                    }
                }
        ) {
            val centro = center
            val radioMax = size.minDimension / 2f * 0.94f
            val radioEscudo = radioMax * ZONA_ESCUDO
            val radioNucleo = radioMax * 0.15f

            // Borde de la arena.
            drawCircle(
                color = ColorBorde,
                radius = radioMax,
                center = centro,
                style = Stroke(width = 2.dp.toPx())
            )

            // Anillo guia: el grosor mostrado es real, coincide con la banda de deteccion
            // (GROSOR_BANDA_ESCUDO) para que se vea exactamente donde el escudo detecta.
            drawCircle(
                color = ColorAnilloEscudo,
                radius = radioEscudo,
                center = centro,
                style = Stroke(width = radioMax * GROSOR_BANDA_ESCUDO)
            )

            // Enemigos en camino hacia el centro. Cada casta tiene su propia forma (ver
            // FormasEnemigo); el circulo (Cazadoras) queda identico a como estaba siempre.
            for (enemigo in enemigos) {
                val anguloRad = Math.toRadians(enemigo.anguloDeg.toDouble())
                val r = radioMax * enemigo.radio
                val x = centro.x + (r * cos(anguloRad)).toFloat()
                val y = centro.y + (r * sin(anguloRad)).toFloat()
                val centroEnemigo = Offset(x, y)

                drawCircle(color = enemigo.color.copy(alpha = 0.30f), radius = 8.dp.toPx(), center = centroEnemigo)

                if (enemigo.forma == FormaEnemigo.CIRCULO) {
                    drawCircle(color = enemigo.color, radius = 4.5.dp.toPx(), center = centroEnemigo)
                } else {
                    // Gira mas mientras mas cerca esta del nucleo (de 0 grados en el borde a
                    // "velocidadRotacion" grados justo en el centro): da sensacion de caida.
                    val anguloGiro = (1f - enemigo.radio) * velocidadRotacion(enemigo.forma)
                    rotate(degrees = anguloGiro, pivot = centroEnemigo) {
                        when (enemigo.forma) {
                            FormaEnemigo.TRIANGULO -> dibujarTriangulo(enemigo.color, centroEnemigo, 5.5.dp.toPx())
                            FormaEnemigo.DIAMANTE -> dibujarDiamante(enemigo.color, centroEnemigo, 5.dp.toPx())
                            FormaEnemigo.HEXAGONO -> dibujarHexagono(enemigo.color, centroEnemigo, 5.dp.toPx())
                            FormaEnemigo.CIRCULO -> Unit
                        }
                    }
                }
            }

            // Corazones de vida extra, mismo trayecto que los enemigos pero dibujados como
            // "♥" (con un halo suave detras) para que se distingan de un vistazo.
            for (corazon in corazones) {
                val anguloRad = Math.toRadians(corazon.anguloDeg.toDouble())
                val r = radioMax * corazon.radio
                val x = centro.x + (r * cos(anguloRad)).toFloat()
                val y = centro.y + (r * sin(anguloRad)).toFloat()

                drawCircle(color = ColorCorazon.copy(alpha = 0.25f), radius = 10.dp.toPx(), center = Offset(x, y))
                drawContext.canvas.nativeCanvas.drawText(
                    "♥",
                    x,
                    y + pinturaCorazon.textSize * 0.35f,
                    pinturaCorazon
                )
            }

            // Poder de onda expansiva en camino: mismo halo que un corazon, pero con un
            // segundo anillo pulsante alrededor para que se note que es algo mas fuerte.
            for (poder in poderesOnda) {
                val anguloRad = Math.toRadians(poder.anguloDeg.toDouble())
                val r = radioMax * poder.radio
                val x = centro.x + (r * cos(anguloRad)).toFloat()
                val y = centro.y + (r * sin(anguloRad)).toFloat()

                drawCircle(color = ColorOnda.copy(alpha = 0.20f), radius = 13.dp.toPx(), center = Offset(x, y))
                drawCircle(
                    color = ColorOnda.copy(alpha = 0.6f),
                    radius = 10.dp.toPx(),
                    center = Offset(x, y),
                    style = Stroke(width = 1.5.dp.toPx())
                )
                drawContext.canvas.nativeCanvas.drawText(
                    "🌀",
                    x,
                    y + pinturaOnda.textSize * 0.35f,
                    pinturaOnda
                )
            }

            // Escudo del jugador: arco sobre el anillo guia, centrado en su angulo actual.
            val anchoEscudoDeg = MEDIO_ANCHO_ESCUDO_DEG * 2f
            drawArc(
                color = ColorEscudo,
                startAngle = anguloJugador - anchoEscudoDeg / 2f,
                sweepAngle = anchoEscudoDeg,
                useCenter = false,
                style = Stroke(width = (radioMax * GROSOR_BANDA_ESCUDO) + (pulsoEscudo * 5.dp.toPx()), cap = StrokeCap.Round),
                topLeft = Offset(centro.x - radioEscudo, centro.y - radioEscudo),
                size = Size(radioEscudo * 2f, radioEscudo * 2f)
            )

            // Nucleo central: se pone rojo un instante cuando recibe un impacto.
            drawCircle(
                color = lerp(ColorNucleo, Color(0xFFFF5252), flashNucleo),
                radius = radioNucleo,
                center = centro
            )

            // Destellos: anillo que se expande y se desvanece donde se bloqueo un enemigo.
            for (estallido in estallidos) {
                val anguloRad = Math.toRadians(estallido.anguloDeg.toDouble())
                val x = centro.x + (radioEscudo * cos(anguloRad)).toFloat()
                val y = centro.y + (radioEscudo * sin(anguloRad)).toFloat()

                val radioInicial = 6.dp.toPx()
                val radioFinal = 26.dp.toPx()
                val radioAnimado = radioInicial + (radioFinal - radioInicial) * estallido.progreso
                val alfa = (1f - estallido.progreso).coerceIn(0f, 1f)

                drawCircle(
                    color = estallido.color.copy(alpha = alfa * 0.85f),
                    radius = radioAnimado,
                    center = Offset(x, y),
                    style = Stroke(width = 2.dp.toPx() + 2.dp.toPx() * (1f - estallido.progreso))
                )
            }

            // Onda expansiva: se dibuja al final para que quede por encima de todo lo demas
            // y arrase visualmente TODA la pantalla, no solo una zona. Un destello de fondo
            // que se apaga rapido, mas un anillo que crece desde el nucleo hasta pasar el
            // borde de la arena.
            if (ondaProgreso < 1f) {
                val alfaOnda = (1f - ondaProgreso).coerceIn(0f, 1f)
                drawRect(color = ColorOnda.copy(alpha = alfaOnda * 0.16f))
                drawCircle(
                    color = ColorOnda.copy(alpha = alfaOnda * 0.9f),
                    radius = radioNucleo + (radioMax * 1.4f) * ondaProgreso,
                    center = centro,
                    style = Stroke(width = (7.dp.toPx() * (1f - ondaProgreso * 0.7f)).coerceAtLeast(1.dp.toPx()))
                )
            }
        }

        // HUD centrado arriba (no en las esquinas): en una pantalla redonda el circulo
        // visible es mas angosto justo en las esquinas del lienzo cuadrado, ahi el texto
        // queda recortado por el bisel. Centrado, en cambio, siempre cae en zona visible.
        Row(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 26.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "★ $puntaje",
                color = Color.White,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = "♥".repeat(vidas),
                color = Color(0xFFFF5252),
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.scale(1f + pulsoVida * 0.4f)
            )
        }

        // Insignia de combo: solo aparece con racha (multiplicador > 1) y "salta" un
        // instante cada vez que sube, reusando el mismo patron de pulso que el escudo.
        if (multiplicador > 1) {
            Text(
                text = "x$multiplicador COMBO",
                color = Color(0xFFFFD23F),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 46.dp)
                    .scale(1f + comboPulso * 0.35f)
            )
        }
    }
}

@Composable
private fun PantallaFinDeJuego(
    puntaje: Int,
    mejorPuntaje: Int,
    onReintentar: () -> Unit,
    onMenu: () -> Unit
) {
    val esRecordNuevo = puntaje > 0 && puntaje >= mejorPuntaje

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(text = "💥", fontSize = 24.sp)

        Text(
            text = "Game Over",
            color = Color.White,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(top = 4.dp)
        )

        Text(
            text = "Puntaje: $puntaje",
            color = ColorEscudo,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(top = 8.dp)
        )

        if (esRecordNuevo) {
            Text(
                text = "¡Nuevo record!",
                color = Color(0xFFFFD23F),
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.padding(top = 2.dp)
            )
        } else {
            Text(
                text = "Mejor puntaje: $mejorPuntaje",
                color = ColorTextoApagado,
                fontSize = 11.sp,
                fontWeight = FontWeight.Normal,
                modifier = Modifier.padding(top = 2.dp)
            )
        }

        Button(
            onClick = onReintentar,
            colors = ButtonDefaults.buttonColors(
                containerColor = ColorEscudo,
                contentColor = Color.Black
            ),
            modifier = Modifier.padding(top = 14.dp),
            label = {
                Text(text = "Reintentar", fontSize = 13.sp, fontWeight = FontWeight.Medium)
            }
        )

        Button(
            onClick = onMenu,
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.Transparent,
                contentColor = Color.White
            ),
            modifier = Modifier
                .padding(top = 8.dp)
                .border(width = 1.dp, color = ColorTextoApagado, shape = RoundedCornerShape(50)),
            label = {
                Text(text = "Menú", fontSize = 11.sp, fontWeight = FontWeight.Medium)
            }
        )
    }
}

// Convierte una posicion de toque (en pixeles, relativa a la esquina superior izquierda del
// lienzo) al angulo que forma con el centro, en grados y en el rango [0, 360).
private fun calcularAngulo(posicion: Offset, tamano: IntSize): Float {
    val centroX = tamano.width / 2f
    val centroY = tamano.height / 2f
    var grados = Math.toDegrees(
        atan2((posicion.y - centroY).toDouble(), (posicion.x - centroX).toDouble())
    ).toFloat()
    if (grados < 0f) grados += 360f
    return grados
}

// Distancia angular mas corta entre dos angulos (0 a 180 grados), sin importar el sentido.
private fun diferenciaAngular(a: Float, b: Float): Float {
    val diferencia = abs(a - b) % 360f
    return if (diferencia > 180f) 360f - diferencia else diferencia
}

// Triangulo solido apuntando hacia arriba, centrado en "centro" (casta Errantes).
private fun DrawScope.dibujarTriangulo(color: Color, centro: Offset, radio: Float) {
    val camino = Path().apply {
        moveTo(centro.x, centro.y - radio)
        lineTo(centro.x + radio * 0.9f, centro.y + radio * 0.75f)
        lineTo(centro.x - radio * 0.9f, centro.y + radio * 0.75f)
        close()
    }
    drawPath(camino, color = color)
}

// Diamante (cuadrado apoyado en una punta), centrado en "centro" (casta Susurros).
private fun DrawScope.dibujarDiamante(color: Color, centro: Offset, radio: Float) {
    val camino = Path().apply {
        moveTo(centro.x, centro.y - radio)
        lineTo(centro.x + radio, centro.y)
        lineTo(centro.x, centro.y + radio)
        lineTo(centro.x - radio, centro.y)
        close()
    }
    drawPath(camino, color = color)
}

// Hexagono regular, centrado en "centro" (casta Guardianas: forma de placa blindada).
private fun DrawScope.dibujarHexagono(color: Color, centro: Offset, radio: Float) {
    val camino = Path().apply {
        for (lado in 0 until 6) {
            val anguloRad = Math.toRadians((60 * lado - 90).toDouble())
            val x = centro.x + (radio * cos(anguloRad)).toFloat()
            val y = centro.y + (radio * sin(anguloRad)).toFloat()
            if (lado == 0) moveTo(x, y) else lineTo(x, y)
        }
        close()
    }
    drawPath(camino, color = color)
}

@WearPreviewDevices
@Composable
private fun OrbitDefenderScreenPreview() {
    OrbitDefenderScreen(navController = rememberNavController())
}
