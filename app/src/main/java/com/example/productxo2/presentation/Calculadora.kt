package com.example.productxo2.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import androidx.wear.compose.material3.Button
import androidx.wear.compose.material3.ButtonDefaults
import androidx.wear.compose.material3.ScreenScaffold
import androidx.wear.compose.material3.Text
import androidx.wear.compose.ui.tooling.preview.WearPreviewDevices

private val FondoCalculadora = Color(0xFF000000)
private val ColorNumero = Color.White
private val ColorOperador = Color(0xFFAFC8FF)
private val ColorClear = Color(0xFFEDA8A2)

// Calculadora: pantalla a mano arriba y una cuadricula de botones abajo (igual distribucion
// que calculadora.png). La logica es una calculadora simple encadenada: numero, operador,
// numero, "=" (sin precedencia de operaciones, como una calculadora basica de bolsillo).
@Composable
fun CalculadoraScreen(navController: NavController) {

    var pantalla by remember { mutableStateOf("0") }
    var acumulado by remember { mutableStateOf<Double?>(null) }
    var operadorPendiente by remember { mutableStateOf<Char?>(null) }
    var reiniciarPantalla by remember { mutableStateOf(false) }

    fun formatear(valor: Double): String {
        return if (!valor.isNaN() && !valor.isInfinite() && valor == Math.floor(valor)) {
            valor.toLong().toString()
        } else {
            // Se redondea a 6 decimales y se quitan los ceros sobrantes, para que no
            // se desborde de la pantalla con decimales infinitos (ej. 9 ÷ 7).
            "%.6f".format(valor).trimEnd('0').trimEnd('.')
        }
    }

    fun calcular(a: Double, b: Double, op: Char): Double {
        return when (op) {
            '+' -> a + b
            '-' -> a - b
            '×' -> a * b
            '÷' -> if (b == 0.0) Double.NaN else a / b
            else -> b
        }
    }

    fun presionarDigito(digito: String) {
        pantalla = if (reiniciarPantalla || pantalla == "0") {
            reiniciarPantalla = false
            digito
        } else {
            pantalla + digito
        }
    }

    fun presionarPunto() {
        if (reiniciarPantalla) {
            pantalla = "0."
            reiniciarPantalla = false
        } else if (!pantalla.contains(".")) {
            pantalla = pantalla + "."
        }
    }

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

    fun presionarIgual() {
        val actual = pantalla.toDoubleOrNull() ?: 0.0
        if (acumulado != null && operadorPendiente != null) {
            val resultado = calcular(acumulado!!, actual, operadorPendiente!!)
            pantalla = if (resultado.isNaN()) "Error" else formatear(resultado)
            acumulado = null
            operadorPendiente = null
            reiniciarPantalla = true
        }
    }

    fun presionarClear() {
        pantalla = "0"
        acumulado = null
        operadorPendiente = null
        reiniciarPantalla = false
    }

    ScreenScaffold(
        timeText = {},
        scrollIndicator = null,
        contentPadding = PaddingValues(0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(FondoCalculadora)
        ) {

            // Pantalla: numero actual con un cursor "|" fijo, igual que calculadora.png.
            // Centrado (no pegado a un borde): cerca del borde superior de una pantalla
            // redonda el circulo visible es mas angosto que el lienzo cuadrado completo,
            // asi que un texto alineado a la derecha ahi queda cortado fuera de vista.
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 30.dp, vertical = 18.dp),
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = pantalla + "|",
                    color = ColorOperador,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Normal,
                    maxLines = 1,
                    overflow = TextOverflow.Clip
                )
            }

            // Cuadricula de botones: 4 filas de 5 columnas (la de "0" ocupa 2 columnas).
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {

                Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    BotonCalculadora("-", ColorOperador, Modifier.weight(1f).fillMaxHeight()) { presionarOperador('-') }
                    BotonCalculadora("1", ColorNumero, Modifier.weight(1f).fillMaxHeight()) { presionarDigito("1") }
                    BotonCalculadora("2", ColorNumero, Modifier.weight(1f).fillMaxHeight()) { presionarDigito("2") }
                    BotonCalculadora("3", ColorNumero, Modifier.weight(1f).fillMaxHeight()) { presionarDigito("3") }
                    BotonCalculadora("+", ColorOperador, Modifier.weight(1f).fillMaxHeight()) { presionarOperador('+') }
                }

                Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    Row(modifier = Modifier.weight(1f)) {}
                    BotonCalculadora("4", ColorNumero, Modifier.weight(1f).fillMaxHeight()) { presionarDigito("4") }
                    BotonCalculadora("5", ColorNumero, Modifier.weight(1f).fillMaxHeight()) { presionarDigito("5") }
                    BotonCalculadora("6", ColorNumero, Modifier.weight(1f).fillMaxHeight()) { presionarDigito("6") }
                    BotonCalculadora("×", ColorOperador, Modifier.weight(1f).fillMaxHeight()) { presionarOperador('×') }
                }

                Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    BotonCalculadora("C", ColorClear, Modifier.weight(1f).fillMaxHeight()) { presionarClear() }
                    BotonCalculadora("7", ColorNumero, Modifier.weight(1f).fillMaxHeight()) { presionarDigito("7") }
                    BotonCalculadora("8", ColorNumero, Modifier.weight(1f).fillMaxHeight()) { presionarDigito("8") }
                    BotonCalculadora("9", ColorNumero, Modifier.weight(1f).fillMaxHeight()) { presionarDigito("9") }
                    BotonCalculadora("÷", ColorOperador, Modifier.weight(1f).fillMaxHeight()) { presionarOperador('÷') }
                }

                Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    BotonCalculadora(".", ColorNumero, Modifier.weight(1f).fillMaxHeight()) { presionarPunto() }
                    BotonCalculadora("0", ColorNumero, Modifier.weight(2f).fillMaxHeight()) { presionarDigito("0") }
                    BotonCalculadora("=", ColorOperador, Modifier.weight(1f).fillMaxHeight()) { presionarIgual() }
                    Row(modifier = Modifier.weight(1f)) {}
                }
            }
        }
    }
}

@Composable
private fun BotonCalculadora(
    texto: String,
    color: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = modifier,
        shape = RectangleShape,
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.Transparent,
            contentColor = color
        ),
        contentPadding = PaddingValues(0.dp),
        label = {
            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = texto,
                    color = color,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    )
}

@WearPreviewDevices
@Composable
private fun CalculadoraScreenPreview() {
    CalculadoraScreen(navController = rememberNavController())
}
