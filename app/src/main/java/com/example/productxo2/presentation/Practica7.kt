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
            DisenoChat(
                modifier = Modifier
                    .width(anchoPantalla)
                    .fillMaxHeight()
            )
            DisenoRadio(
                modifier = Modifier
                    .width(anchoPantalla)
                    .fillMaxHeight()
            )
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
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
            )
            Row(
                modifier = Modifier
                    .size(9.dp)
                    .background(PuntoEnLinea, CircleShape)
            ) {}
        }

        Text(
            text = "Jessica Roberts",
            color = Color.White,
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(top = 10.dp)
        )

        Text(
            text = "Tuesday • Now",
            color = Color(0xFF8A8A9A),
            fontSize = 12.sp,
            fontWeight = FontWeight.Normal,
            modifier = Modifier.padding(top = 2.dp, bottom = 14.dp)
        )

        // Burbuja con el mensaje.
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(BurbujaChat, RoundedCornerShape(16.dp))
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            Text(
                text = "Hey! Hope it's going well!",
                color = Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.Normal
            )
        }

        // Segunda burbuja, apenas se asoma abajo (igual que "Howe...").
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp)
                .background(BurbujaChatVieja, RoundedCornerShape(16.dp))
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            Text(
                text = "Howe...",
                color = Color(0xFF8A8A9A),
                fontSize = 14.sp,
                fontWeight = FontWeight.Normal
            )
        }
    }
}

// ---------- Diseno 2 Reproductor de radio ----------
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
            Text(
                text = "Chef Table Radio",
                color = Color.White,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 6.dp)
            )
            Text(
                text = "Eli Kulp",
                color = TextoSecundarioRadio,
                fontSize = 12.sp,
                fontWeight = FontWeight.Normal,
                modifier = Modifier.padding(top = 2.dp)
            )
        }

        // Controles: anterior, pausa (boton grande y rosa), siguiente.
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Text(text = "⏮", color = Color.White, fontSize = 20.sp)

            FilledIconButton(
                onClick = { },
                colors = IconButtonDefaults.filledIconButtonColors(
                    containerColor = RosaRadio,
                    contentColor = Color.White
                )
            ) {
                Text(text = "⏸", fontSize = 22.sp)
            }

            Text(text = "⏭", color = Color.White, fontSize = 20.sp)
        }

        // Corazon (favorito) y parlante (volumen).
        Row(
            horizontalArrangement = Arrangement.spacedBy(40.dp)
        ) {
            Text(text = "♡", color = Color.White, fontSize = 18.sp)
            Text(text = "🔊", color = Color.White, fontSize = 16.sp)
        }

        // Puntos de paginacion: el segundo (blanco) indica que estamos en esta pagina.
        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.padding(bottom = 4.dp)
        ) {
            Row(modifier = Modifier.size(6.dp).background(Color(0xFF5A5A5A), CircleShape)) {}
            Row(modifier = Modifier.size(6.dp).background(Color.White, CircleShape)) {}
        }
    }
}

@WearPreviewDevices
@Composable
private fun Practica7ScreenPreview() {
    Practica7Screen(navController = rememberNavController())
}
