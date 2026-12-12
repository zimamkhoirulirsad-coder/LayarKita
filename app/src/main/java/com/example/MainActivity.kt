package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.repository.MediaRepository
import com.example.data.storage.UserCollectionStore
import com.example.ui.LayarKitaApp
import com.example.ui.theme.LayarKitaTheme
import com.example.ui.viewmodel.LayarKitaViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )

        val repository = MediaRepository(UserCollectionStore(applicationContext))

        setContent {
            LayarKitaTheme {
                val viewModel: LayarKitaViewModel = viewModel(
                    factory = LayarKitaViewModel.Factory(repository)
                )
                LayarKitaApp(viewModel = viewModel)
            }
        }
    }
}
