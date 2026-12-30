package dev.mobilearr.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import dev.mobilearr.app.ui.MainViewModel
import dev.mobilearr.app.ui.MobileArrNavHost
import dev.mobilearr.app.ui.theme.MobileArrTheme

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MobileArrTheme {
                MobileArrNavHost(viewModel = viewModel)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.refreshSurvivalChecklist()
        viewModel.refreshRuntimeReadiness()
    }
}
