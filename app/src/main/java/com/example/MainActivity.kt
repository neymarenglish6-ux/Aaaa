package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.navigation.CricketMotionNavHost
import com.example.ui.theme.CricketMotionTheme
import com.example.viewmodel.StudioViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val appContainer = (application as CricketMotionApp).container
        setContent {
            CricketMotionTheme {
                val studioViewModel: StudioViewModel = viewModel(
                    factory = StudioViewModel.factory(
                        repository = appContainer.repository,
                        aiRepository = appContainer.aiRepository,
                    )
                )
                CricketMotionNavHost(viewModel = studioViewModel)
            }
        }
    }
}
