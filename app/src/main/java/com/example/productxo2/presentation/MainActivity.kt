package com.example.productxo2.presentation

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.wear.compose.material3.AppScaffold
import com.example.productxo2.presentation.theme.ProductXo2Theme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            ProductXo2Theme {

                // AppScaffold es quien realmente dibuja el TimeText encima de todo.
                // Se deja vacio por defecto para no agregar hora a pantallas que no la
                // piden (HomeScreen, AppList, AppGrid); Practica7Screen pide la suya propia
                // pasando su propio "timeText" al ScreenScaffold.
                AppScaffold(timeText = {}) {
                    Navigation()
                }
            }
        }
    }
}