package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.ViolationRepository
import com.example.ui.ScooterTicketApp
import com.example.ui.ViolationViewModel
import com.example.ui.theme.ScooterTicketTheme
import com.google.android.gms.ads.MobileAds

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    installSplashScreen()
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()

    runCatching {
      MobileAds.initialize(this) {}
    }

    val repository = ViolationRepository(applicationContext)
    setContent {
      ScooterTicketTheme {
        val viewModel: ViolationViewModel =
          viewModel(factory = ViolationViewModel.Factory(repository))
        ScooterTicketApp(viewModel = viewModel)
      }
    }
  }
}
