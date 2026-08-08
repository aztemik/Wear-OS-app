package com.example.productxo2.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import androidx.wear.compose.material3.Button
import androidx.wear.compose.material3.ButtonDefaults
import androidx.wear.compose.material3.Text
import androidx.wear.compose.ui.tooling.preview.WearPreviewDevices

@Composable
fun HomeScreen(navController: NavController) {


    Button(
        onClick = { navController.navigate("appGrid") },
        modifier = Modifier.fillMaxSize(),
        shape = RectangleShape,
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.Transparent,
            contentColor = Color.White
        ),
        contentPadding = PaddingValues(0.dp),
        label = {

            // ---- Contenido visible: la esfera del reloj ----
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFF0A0A0A))
                    .padding(vertical = 26.dp, horizontal = 10.dp),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                // ---------- Fila superior ----------
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 62.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "00", color = Color(0xFF8A8A8A), fontSize = 13.sp, fontWeight = FontWeight.Normal)
                    Text(text = "55", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                    Text(text = "50", color = Color(0xFF8A8A8A), fontSize = 13.sp, fontWeight = FontWeight.Normal)
                }

                // ---------- Fila superior-centro ----------
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 30.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "00", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                    Text(text = "40", color = Color(0xFF8A8A8A), fontSize = 13.sp, fontWeight = FontWeight.Normal)
                    Text(text = "35", color = Color(0xFF8A8A8A), fontSize = 13.sp, fontWeight = FontWeight.Normal)
                    Text(text = "45", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                }

                // ---------- Fila superior-abajo ----------
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "05", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                    Text(text = "45", color = Color(0xFF8A8A8A), fontSize = 13.sp, fontWeight = FontWeight.Normal)
                    Text(text = "30", color = Color(0xFF8A8A8A), fontSize = 13.sp, fontWeight = FontWeight.Normal)
                    Text(text = "50", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                }

                // ---------- Fila central (07 grande + pildora 21) ----------
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    // Centro izquierda
                    Text(text = "10", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)

                    // Grupo central: el "07" grande + la pildora "21"
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "07",
                            color = Color.White,
                            fontSize = 52.sp,
                            fontWeight = FontWeight.Bold
                        )
                        // "Pildora": un Row con borde redondeado
                        Row(
                            modifier = Modifier
                                .border(
                                    width = 1.5.dp,
                                    color = Color.White,
                                    shape = RoundedCornerShape(percent = 50)
                                )
                                .padding(horizontal = 11.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "21",
                                color = Color.White,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }

                    // Centro derecha
                    Text(text = "40", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                }

                // ---------- Fila inferior-arriba ----------
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "15", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                    Text(text = "00", color = Color(0xFF8A8A8A), fontSize = 13.sp, fontWeight = FontWeight.Normal)
                    Text(text = "10", color = Color(0xFF8A8A8A), fontSize = 13.sp, fontWeight = FontWeight.Normal)
                    Text(text = "35", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                }

                // ---------- Fila inferior-centro ----------
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 30.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "20", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                    Text(text = "05", color = Color(0xFF8A8A8A), fontSize = 13.sp, fontWeight = FontWeight.Normal)
                    Text(text = "30", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                }

                // ---------- Fila inferior ----------
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 62.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "25", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    )
}

@WearPreviewDevices
@Composable
private fun HomeScreenPreview() {
    HomeScreen(navController = rememberNavController())
}