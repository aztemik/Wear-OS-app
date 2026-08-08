package com.example.productxo2.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.wear.compose.material3.Text

private val Fondo = Color(0xFF000000)
private val Capsula = Color(0xFF2B2B2D)


data class AppItem(
    val nombre: String,
    val emoji: String,
    val colorIcono: Color
)

@Composable
fun AppList(navController: NavController) {

    val apps = listOf(
        AppItem("Timer", "⏳", Color(0xFF80D8E6)),
        AppItem("Settings", "⚙️", Color(0xFFEDE6D4)),
        AppItem("No1", "🤖", Color(0xFF3DDC84)),
        AppItem("Messages", "💬", Color(0xFF2D6CDF)),
        AppItem("Phone", "📞", Color(0xFFFFFFFF)),
        AppItem("Alarm", "⏰", Color(0xFFFFD23F)),
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Fondo)
            .padding(horizontal = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(top = 30.dp, bottom = 26.dp)
    ) {

        item {
            Text(
                text = "Recents",
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.padding(bottom = 4.dp)
            )
        }


        items(apps) { app ->
            // Se desempacan los campos del AppItem y se pasan sueltos.
            AppRow(
                nombre = app.nombre,
                emoji = app.emoji,
                colorIcono = app.colorIcono
            )
        }

        item {
            Row(
                modifier = Modifier
                    .padding(top = 6.dp)
                    .size(width = 36.dp, height = 5.dp)
                    .background(Color(0xFF4A4A4A), RoundedCornerShape(50))
            ) {}
        }
    }
}


@Composable
private fun AppRow(nombre: String, emoji: String, colorIcono: Color) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Capsula, RoundedCornerShape(50))
            .padding(start = 6.dp, end = 16.dp, top = 7.dp, bottom = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        Row(
            modifier = Modifier
                .size(38.dp)
                .background(colorIcono, CircleShape),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = emoji, fontSize = 18.sp)
        }

        Text(
            text = nombre,
            color = Color.White,
            fontSize = 16.sp,
            fontWeight = FontWeight.Normal
        )
    }
}