package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.db.FootballDatabase
import com.example.data.repository.CareerRepository
import com.example.ui.FootballUniverseApp
import com.example.ui.state.FootballViewModel
import com.example.ui.theme.FootballUniverseTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val db = FootballDatabase.getInstance(applicationContext)
        val repository = CareerRepository(db.footballDao())

        setContent {
            FootballUniverseTheme {
                val vm: FootballViewModel = viewModel(
                    factory = FootballViewModel.Factory(repository)
                )
                FootballUniverseApp(viewModel = vm)
            }
        }
    }
}
