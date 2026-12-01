package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ads.AdMobConfig
import com.example.ui.QiblaViewModel
import com.example.ui.navigation.QiblaProApp

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    AdMobConfig.initializeSafely(applicationContext)

    setContent {
      val viewModel: QiblaViewModel =
        viewModel(factory = QiblaViewModel.Factory(application))
      val uiState by viewModel.uiState.collectAsStateWithLifecycle()
      val lifecycleOwner = LocalLifecycleOwner.current

      DisposableEffect(lifecycleOwner, viewModel) {
        val observer =
          LifecycleEventObserver { _, event ->
            when (event) {
              Lifecycle.Event.ON_RESUME -> viewModel.onAppForeground()
              Lifecycle.Event.ON_PAUSE -> viewModel.onAppBackground()
              else -> Unit
            }
          }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
          lifecycleOwner.lifecycle.removeObserver(observer)
          viewModel.onAppBackground()
        }
      }

      QiblaProApp(
        uiState = uiState,
        onSelectLanguage = viewModel::setLanguage,
        onSelectTheme = viewModel::setThemeMode,
        onToggleVibration = viewModel::setVibrationEnabled,
        onToggleAutoGps = viewModel::setAutoGpsEnabled,
        onSelectFeedbackMode = viewModel::setCompassFeedbackMode,
        onToggleDeclination = viewModel::setMagneticDeclinationEnabled,
        onResetSettings = viewModel::resetAllSettings,
        onManualCityChange = viewModel::onManualCityChange,
        onManualLatChange = viewModel::onManualLatChange,
        onManualLonChange = viewModel::onManualLonChange,
        onSaveManualLocation = viewModel::saveManualLocation,
        onClearManualLocation = viewModel::clearManualLocation,
        onSelectAlignmentTolerance = viewModel::setAlignmentToleranceDegrees,
        onLocationPermissionUpdated = viewModel::onLocationPermissionResult,
        onRefreshGps = viewModel::refreshGpsLocation,
        requestPermissionAutomatically = true,
      )
    }
  }
}
