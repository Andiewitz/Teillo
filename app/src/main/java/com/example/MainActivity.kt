package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.arkivanov.decompose.defaultComponentContext
import com.example.domain.attendance.PlaceholderAttendeeRepository
import com.example.navigation.DefaultRootComponent
import com.example.ui.screens.TeilloRootScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val repository = PlaceholderAttendeeRepository()
        val rootComponent = DefaultRootComponent(
            componentContext = defaultComponentContext(),
            repository = repository,
        )

        setContent {
            TeilloRootScreen(component = rootComponent)
        }
    }
}
