# Reporte — Práctica 7 y Calculadora (Wear OS / Jetpack Compose)

Proyecto: `ProductXo2` — App de reloj inteligente (Wear OS) construida con Jetpack Compose,
siguiendo un set estricto de componentes permitidos (ver `indicaciones.md`).

Este documento reúne evidencia de todo lo que se diseñó, construyó, encontró como error y
corrigió durante la sesión: dos carátulas para la "Práctica 7" (chat y radio) y una
calculadora funcional, ambas integradas a la navegación de la app.

---

## 1. Reglas de partida (resumen)

- Solo se permiten estos composables: `Column`, `Row`, `LazyColumn`, `LazyRow`,
  `TransformingLazyColumn`, `Scaffold`/`AppScaffold`/`ScreenScaffold`, `Text`, `Button`,
  `FilledIconButton`, `EdgeButton`, `SwitchButton`, `Chip`/`ToggleChip`, `ScrollIndicator`,
  `TimeText`, `NavController`/`NavHost`.
- **Prohibido:** `Box`, `Canvas`, `Image`, `Icon`, `Card`, `Spacer`, `Pager`/`HorizontalPager`.
- Modificadores, formas, colores, `MutableState`, etc. se pueden usar libremente.
- Código manual y explícito: nada de `@Composable () -> Unit` como parámetro propio, nada de
  pasar `data class` completas a composables hijos, comentarios breves en español.
- Toda la navegación vive en `Navigation.kt` con rutas de texto.

Estas reglas se respetaron en todo el trabajo, con **una única excepción autorizada
explícitamente por el usuario**: usar `Image` para mostrar la foto real de perfil en el
diseño de chat (ver sección 2.3).

---

## 2. Práctica 7 — Dos carátulas (chat + radio)

### 2.1 Imágenes de referencia

| cara1.jpg (chat) | cara2.jpg (radio) |
|---|---|
| ![cara1](evidencias/cara1.jpg) | ![cara2](evidencias/cara2.jpg) |

Petición original: en `AppGrid.kt` debía aparecer un ícono con el texto "diseños practica 7"
que al tocarlo navegue al diseño 1 (chat), y deslizando hacia la derecha (`horizontalScroll`)
se pasara al diseño 2 (radio).

### 2.2 Decisiones tomadas junto al usuario (antes de codificar)

Como `Pager`/`HorizontalPager` está prohibido y `Image` también, se preguntó explícitamente
antes de construir nada:

1. **Foto de perfil real vs. emoji**: la foto de "cara1.jpg" (`chica.jpg` en
   `res/drawable/`) es una imagen real, pero la regla prohíbe `Image`. Se preguntó y el
   usuario decidió **usar `Image` únicamente en este punto puntual**, como excepción
   consciente a la regla.
2. **Transición entre diseños**: como no hay `Pager`, se acordó que **una sola pantalla**
   (`practica7`) contendría un `Row` con `Modifier.horizontalScroll`, con los dos diseños
   uno al lado del otro, cada uno del ancho completo de la pantalla. El usuario desliza para
   pasar de uno a otro (no hay una segunda llamada a `navController.navigate`).
3. **Hora en pantalla**: se usa el componente real `TimeText` (hora del sistema) en vez de un
   texto fijo "12:33", ya que estaba disponible como componente permitido.

### 2.3 Diseño y estructura de código

Archivo nuevo: `app/src/main/java/com/example/productxo2/presentation/Practica7.kt`

- `Practica7Screen(navController)`: un `ScreenScaffold` con `timeText = { TimeText() }` y,
  como cuerpo, un `Row` con `horizontalScroll` que contiene:
  - `DisenoChat(modifier)` → cara1.jpg
  - `DisenoRadio(modifier)` → cara2.jpg
- Cada diseño se dimensiona con `Modifier.width(anchoPantalla).fillMaxHeight()`, donde
  `anchoPantalla = LocalConfiguration.current.screenWidthDp.dp` (ancho real de pantalla, para
  que cada "página" ocupe exactamente una pantalla completa al deslizar).

**`DisenoChat`** (aproximación a cara1.jpg):
- `Image` con `R.drawable.chica` recortada en círculo (`Modifier.clip(CircleShape)`) — única
  excepción a la regla de "no Image".
- Punto violeta de "en línea" al lado de la foto (no se pudo superponer en la esquina de la
  foto porque no hay `Box`; se puso adyacente, como aproximación documentada).
- Textos "Jessica Roberts" / "Tuesday • Now".
- Dos "burbujas" de chat (`Row` + `background` + `RoundedCornerShape`): el mensaje visible y
  una segunda semioculta con "Howe..." (igual que en la referencia).

**`DisenoRadio`** (aproximación a cara2.jpg):
- Título "Chef Table Radio" / subtítulo "Eli Kulp".
- Controles ⏮ / ⏸ / ⏭: los dos laterales son `Text` con emoji, el botón central de pausa es
  un `FilledIconButton` (componente permitido) con fondo rosa.
- Fila de "♡" (favorito) y "🔊" (volumen).
- Dos puntitos de paginación (`Row` + `background` circular), el segundo en blanco indicando
  que se está en esta página.

Código completo del archivo, para referencia:

```kotlin
package com.example.productxo2.presentation

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import androidx.wear.compose.material3.FilledIconButton
import androidx.wear.compose.material3.IconButtonDefaults
import androidx.wear.compose.material3.ScreenScaffold
import androidx.wear.compose.material3.Text
import androidx.wear.compose.material3.TimeText
import androidx.wear.compose.ui.tooling.preview.WearPreviewDevices
import com.example.productxo2.R

private val FondoChat = Color(0xFF0B0B10)
private val BurbujaChat = Color(0xFF4A3B78)
private val BurbujaChatVieja = Color(0xFF232323)
private val PuntoEnLinea = Color(0xFF9B6BD9)
private val FondoRadio = Color(0xFF130A12)
private val RosaRadio = Color(0xFFB6266E)
private val TextoSecundarioRadio = Color(0xFFBBA6C4)

@Composable
fun Practica7Screen(navController: NavController) {

    val estadoScroll = rememberScrollState()
    val anchoPantalla = LocalConfiguration.current.screenWidthDp.dp

    ScreenScaffold(
        timeText = { TimeText() },
        scrollIndicator = null,
        contentPadding = PaddingValues(0.dp)
    ) {
        // Se ignora el PaddingValues del slot: no es una lista, es un diseño a pantalla
        // completa (igual que el reloj de HomeScreen.kt), asi que debe ocupar todo el
        // circulo de la pantalla y no dejar el margen que reserva ScreenScaffold para listas.
        Row(
            modifier = Modifier
                .fillMaxSize()
                .horizontalScroll(estadoScroll)
        ) {
            DisenoChat(modifier = Modifier.width(anchoPantalla).fillMaxHeight())
            DisenoRadio(modifier = Modifier.width(anchoPantalla).fillMaxHeight())
        }
    }
}

@Composable
private fun DisenoChat(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .background(FondoChat)
            .padding(horizontal = 18.dp, vertical = 22.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.chica),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(48.dp).clip(CircleShape)
            )
            Row(modifier = Modifier.size(9.dp).background(PuntoEnLinea, CircleShape)) {}
        }

        Text(text = "Jessica Roberts", color = Color.White, fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 10.dp))

        Text(text = "Tuesday • Now", color = Color(0xFF8A8A9A), fontSize = 12.sp,
            fontWeight = FontWeight.Normal, modifier = Modifier.padding(top = 2.dp, bottom = 14.dp))

        Row(
            modifier = Modifier.fillMaxWidth()
                .background(BurbujaChat, RoundedCornerShape(16.dp))
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            Text(text = "Hey! Hope it's going well!", color = Color.White, fontSize = 14.sp,
                fontWeight = FontWeight.Normal)
        }

        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                .background(BurbujaChatVieja, RoundedCornerShape(16.dp))
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            Text(text = "Howe...", color = Color(0xFF8A8A9A), fontSize = 14.sp,
                fontWeight = FontWeight.Normal)
        }
    }
}

@Composable
private fun DisenoRadio(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .background(FondoRadio)
            .padding(horizontal = 20.dp, vertical = 22.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(text = "Chef Table Radio", color = Color.White, fontSize = 15.sp,
                fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 6.dp))
            Text(text = "Eli Kulp", color = TextoSecundarioRadio, fontSize = 12.sp,
                fontWeight = FontWeight.Normal, modifier = Modifier.padding(top = 2.dp))
        }

        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(18.dp)) {
            Text(text = "⏮", color = Color.White, fontSize = 20.sp)
            FilledIconButton(
                onClick = { },
                colors = IconButtonDefaults.filledIconButtonColors(
                    containerColor = RosaRadio, contentColor = Color.White
                )
            ) {
                Text(text = "⏸", fontSize = 22.sp)
            }
            Text(text = "⏭", color = Color.White, fontSize = 20.sp)
        }

        Row(horizontalArrangement = Arrangement.spacedBy(40.dp)) {
            Text(text = "♡", color = Color.White, fontSize = 18.sp)
            Text(text = "🔊", color = Color.White, fontSize = 16.sp)
        }

        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(bottom = 4.dp)) {
            Row(modifier = Modifier.size(6.dp).background(Color(0xFF5A5A5A), CircleShape)) {}
            Row(modifier = Modifier.size(6.dp).background(Color.White, CircleShape)) {}
        }
    }
}
```

### 2.4 Problema encontrado #1 — "se ve cuadrado"

Al probarlo, la carátula de chat se veía como un **cuadrado negro dentro del círculo del
reloj**, en vez de ocupar toda la pantalla redonda:

![bug cuadrado](evidencias/raro.png)

**Causa:** `ScreenScaffold` agrega, por defecto, un `contentPadding` pensado para listas
(para que el contenido no choque con la curvatura del reloj). Ese padding se estaba aplicando
al contenido con `.padding(paddingValues)`, lo que encogía el diseño y dejaba ver el fondo
detrás — como un cuadrado dentro del círculo.

**Solución:** el diseño no es una lista, es una pantalla completa (igual que el reloj de
`HomeScreen.kt`), así que se ignora el `paddingValues` del slot de contenido y se usa
`contentPadding = PaddingValues(0.dp)` + `Modifier.fillMaxSize()` puro. Se compensó con un
poco de padding **interno** (22dp vertical) en cada diseño para que el contenido no choque con
el `TimeText` ni con el borde curvo.

Resultado después del fix:

| Chat (después del fix) | Radio (después del fix) |
|---|---|
| ![chat ok](evidencias/capturas/03_practica7_chat.png) | ![radio ok](evidencias/capturas/04_practica7_radio.png) |

### 2.5 Problema encontrado #2 — el `TimeText` no aparecía

Al revisar en el emulador, la hora real no se mostraba en la pantalla. **Causa:** `TimeText`
dentro de un `ScreenScaffold` necesita que exista un `AppScaffold` en la raíz de la app — es
`AppScaffold` quien realmente dibuja el `TimeText` por encima de todo el contenido.
`MainActivity.kt` solo envolvía `Navigation()` en el tema, sin `AppScaffold`.

**Solución:** se agregó `AppScaffold` en `MainActivity.kt`, con `timeText = {}` (vacío) por
defecto, para que **solo** la Práctica 7 muestre la hora (que pide la suya propia vía su
`ScreenScaffold`) y no se altere la apariencia de `HomeScreen`, `AppList` ni `AppGrid`
(que no tenían hora antes y no debían empezar a tenerla).

```kotlin
// MainActivity.kt
setContent {
    ProductXo2Theme {
        AppScaffold(timeText = {}) {
            Navigation()
        }
    }
}
```

Se verificó en el emulador que `HomeScreen`/`AppGrid` siguen exactamente iguales (sin hora) y
que solo la Práctica 7 y la Calculadora muestran/usan el `TimeText` según corresponda.

---

## 3. Calculadora

### 3.1 Imagen de referencia

![calculadora](evidencias/calculadora.png)

Petición: diseñar una calculadora con los componentes permitidos, con lógica de calculadora
completamente libre (sin restricciones de cómo implementarla), agregando un ícono en
`AppGrid.kt` que navegue a la nueva pantalla.

### 3.2 Diseño de la pantalla

Archivo nuevo: `app/src/main/java/com/example/productxo2/presentation/Calculadora.kt`

Estructura visual (`CalculadoraScreen`):
- `ScreenScaffold` con `timeText = {}`, `scrollIndicator = null` y `contentPadding = PaddingValues(0.dp)`
  (mismo criterio que la Práctica 7: pantalla completa, no lista).
- **Pantalla/display** arriba: un `Text` con el número actual + cursor `"|"` fijo, en celeste,
  centrado.
- **Cuadrícula de botones** abajo: `Column` con 4 `Row`, cada una repartida en 5 "columnas"
  usando `Modifier.weight(...)` (igual proporción que la imagen de referencia):

  | Fila | Col. 1 | Col. 2 | Col. 3 | Col. 4 | Col. 5 |
  |---|---|---|---|---|---|
  | 1 | `-` | `1` | `2` | `3` | `+` |
  | 2 | *(vacío)* | `4` | `5` | `6` | `×` |
  | 3 | `C` | `7` | `8` | `9` | `÷` |
  | 4 | `.` | `0` *(ocupa 2 columnas)* | | `=` | *(vacío)* |

  Las celdas vacías se logran con un `Row(Modifier.weight(1f)) {}` sin contenido (no se puede
  usar `Spacer`, que está prohibido).
- Colores: números en blanco, operadores (`+ - × ÷ =`) en celeste, `C` en rosado/salmón —
  igual paleta que la referencia.
- Cada botón es un `Button` (componente permitido) transparente, sin relleno visible, para que
  se vea como un teclado numérico "flotando" sobre el fondo negro, igual que en
  `calculadora.png` (no tiene bordes de botón dibujados).

**Limitación conocida y decisión tomada:** la sombra diagonal decorativa que aparece detrás de
la columna "1/4/7/C/./0" en la imagen de referencia **no se puede reproducir** sin `Box` o
`Canvas` (ambos prohibidos, ya que esa forma requiere superponer una capa con recorte
diagonal). Se optó por dejar el fondo plano negro y diferenciar los botones solo por color de
texto, documentando la limitación en vez de forzar un componente no permitido.

### 3.3 Lógica de la calculadora

Se implementó una calculadora de **cuatro operaciones encadenada** (como una calculadora de
bolsillo básica, sin precedencia de operadores tipo `2 + 3 × 4`):

- Estado (`remember { mutableStateOf(...) }`):
  - `pantalla: String` — lo que se muestra.
  - `acumulado: Double?` — el valor guardado antes del operador pendiente.
  - `operadorPendiente: Char?` — el operador (`+ - × ÷`) esperando el siguiente número.
  - `reiniciarPantalla: Boolean` — indica si el próximo dígito debe empezar un número nuevo
    (tras pulsar un operador o `=`).
- Funciones puras dentro del composable (no son `@Composable`, son funciones normales que
  cierran sobre el estado):
  - `presionarDigito(d)` / `presionarPunto()` — arman el número en pantalla.
  - `presionarOperador(op)` — si ya había un cálculo pendiente, lo resuelve antes de guardar
    el nuevo operador (permite encadenar `1 + 2 + 3 =`).
  - `presionarIgual()` — resuelve el cálculo pendiente.
  - `presionarClear()` — reinicia todo.
  - `calcular(a, b, op)` — aplica la operación; división por cero devuelve `Double.NaN`, que
    se muestra como `"Error"`.
  - `formatear(valor)` — si el resultado es un entero lo muestra sin decimales; si no,
    redondea a 6 decimales y recorta ceros sobrantes (ver problema #2 más abajo).

```kotlin
fun presionarOperador(op: Char) {
    val actual = pantalla.toDoubleOrNull() ?: 0.0
    if (acumulado != null && operadorPendiente != null && !reiniciarPantalla) {
        val resultado = calcular(acumulado!!, actual, operadorPendiente!!)
        acumulado = resultado
        pantalla = if (resultado.isNaN()) "Error" else formatear(resultado)
    } else {
        acumulado = actual
    }
    operadorPendiente = op
    reiniciarPantalla = true
}
```

### 3.4 Problemas encontrados y solucionados

**#1 — Error de compilación con `weight`:**
Al importar `androidx.compose.foundation.layout.weight` a mano, el compilador tiró:
`Cannot access 'val RowColumnParentData?.weight: Float': it is internal in file`. La causa es
que `Modifier.weight(...)` **no es una función top-level importable**: es una función miembro
de `RowScope`/`ColumnScope`, disponible automáticamente dentro de un `Row { ... }` o
`Column { ... }` sin necesidad de import. Se quitó el import incorrecto y compiló bien.

**#2 — El display no se veía (o se veía cortado):**
Con `horizontalArrangement = Arrangement.End` y `fillMaxWidth()`, el número quedaba pegado al
borde derecho del **lienzo cuadrado** interno. En una pantalla redonda, cerca del borde
superior el círculo visible es mucho más angosto que el cuadrado completo — por eso el texto
alineado a la derecha caía fuera del área visible y solo se veía una esquirla.
**Solución:** centrar el display (`Arrangement.Center`) en vez de alinearlo a la derecha, con
`maxLines = 1` y `TextOverflow.Clip` como resguardo.

**#3 — Decimales infinitos desbordaban la pantalla:**
Al probar `9 ÷ 7`, el resultado (`1.2857142857142858...`) se salía de la pantalla y se cortaba
en dos líneas ilegibles. Se ajustó `formatear()` para redondear a 6 decimales y recortar ceros
sobrantes (`"%.6f".format(valor).trimEnd('0').trimEnd('.')`), quedando `1.285714`.

### 3.5 Capturas de la calculadora ya funcionando

| Pantalla inicial | Escribiendo un dígito |
|---|---|
| ![calc inicial](evidencias/capturas/05_calculadora_inicial.png) | ![calc digito](evidencias/capturas/06_calculadora_digito.png) |

| Resultado de `9 ÷ 7 =` | Después de `C` (clear) |
|---|---|
| ![calc resultado](evidencias/capturas/07_calculadora_resultado.png) | ![calc clear](evidencias/capturas/08_calculadora_clear.png) |

Se probó manualmente en el emulador (Wear OS Round, vía `adb shell input tap`), confirmando:
- `1 + 2 = 3` ✅
- `9 ÷ 7 = 1.285714` ✅
- `C` reinicia la pantalla a `0` ✅
- El botón `0` ocupa el doble de ancho, igual que la referencia ✅

---

## 4. Integración: `AppGrid.kt` y `Navigation.kt`

### 4.1 `AppIcono` — ahora con ruta opcional

Se agregó un campo `ruta: String?` a la data class de cada ítem del grid, para poder marcar
cuáles íconos navegan a algún lado y cuáles son solo decorativos (como estaban antes):

```kotlin
data class AppIcono(
    val nombre: String,
    val emoji: String,
    val colorIcono: Color,
    val ruta: String? = null
)
```

Se agregaron dos entradas nuevas a la lista de apps:

```kotlin
AppIcono("Diseños practica 7", "🎨", Color(0xFFD68FC7), "practica7"),
AppIcono("Calculadora", "🧮", Color(0xFF9AD6C8), "calculadora"),
```

### 4.2 Celdas clickeables

En el `for (app in fila)` que dibuja cada celda del grid, si el ítem tiene `ruta`, se envuelve
en un `Button` transparente (mismo criterio que el "botón escondido" de `HomeScreen.kt`) que
navega al tocarlo; si no tiene `ruta`, se deja igual que antes (solo visual):

```kotlin
if (app.ruta != null) {
    Button(
        onClick = { navController.navigate(app.ruta) },
        shape = RectangleShape,
        colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent, contentColor = Color.White),
        contentPadding = PaddingValues(0.dp),
        label = { AppCelda(nombre = app.nombre, emoji = app.emoji, colorIcono = app.colorIcono) }
    )
} else {
    AppCelda(nombre = app.nombre, emoji = app.emoji, colorIcono = app.colorIcono)
}
```

### 4.3 Rutas nuevas en `Navigation.kt`

```kotlin
composable(route = "practica7") {
    Practica7Screen(navController = navController)
}

composable(route = "calculadora") {
    CalculadoraScreen(navController = navController)
}
```

### 4.4 `MainActivity.kt` — `AppScaffold` agregado

```kotlin
AppScaffold(timeText = {}) {
    Navigation()
}
```

Captura del grid con los dos íconos nuevos ya integrados:

![grid con iconos nuevos](evidencias/capturas/02_appgrid_iconos_nuevos.png)

---

## 5. Verificación de que no se rompió nada existente

Se volvió a probar `HomeScreen` (el reloj) después de todos los cambios, para confirmar que
sigue exactamente igual (pantalla completa, sin `TimeText` de más):

![home sin cambios](evidencias/capturas/01_home_reloj.png)

---

## 6. Resumen de archivos tocados

| Archivo | Tipo de cambio |
|---|---|
| `Practica7.kt` | **Nuevo.** Pantalla con los dos diseños (chat/radio) + scroll horizontal. |
| `Calculadora.kt` | **Nuevo.** Pantalla de calculadora funcional. |
| `AppGrid.kt` | Se agregó `ruta` a `AppIcono`, 2 ítems nuevos, y lógica de celda clickeable. |
| `Navigation.kt` | 2 rutas nuevas: `"practica7"` y `"calculadora"`. |
| `MainActivity.kt` | Se agregó `AppScaffold(timeText = {})` envolviendo `Navigation()`. |
| `res/drawable/chica.jpg` | Ya existía (agregada previamente por el usuario); usada en `DisenoChat`. |
| `evidencias/calculadora.png` | Imagen de referencia agregada por el usuario para este reporte. |
| `evidencias/capturas/*.png` | Capturas del emulador tomadas durante las pruebas, para este reporte. |

## 7. Metodología de prueba

Todo se validó compilando (`./gradlew :app:compileDebugKotlin`) e instalando
(`./gradlew :app:installDebug`) en un emulador Wear OS Round conectado (`adb devices`),
navegando la app con `adb shell input tap` / `swipe` y capturando pantallas con
`adb exec-out screencap` para comparar contra las imágenes de referencia en cada iteración.
