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
import android.provider.Settings
import com.google.android.gms.ads.MobileAds
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.crashlytics.FirebaseCrashlytics

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    installSplashScreen()
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()

    runCatching {
      MobileAds.initialize(this) {}
    }

    // Stage 1 analytics: identify this install by Android ID (SSAID) only,
    // no custom events yet.
    runCatching {
      val androidId =
        Settings.Secure.getString(contentResolver, Settings.Secure.ANDROID_ID)
      if (!androidId.isNullOrBlank()) {
        FirebaseAnalytics.getInstance(this).setUserId(androidId)
        FirebaseCrashlytics.getInstance().setUserId(androidId)
      }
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
