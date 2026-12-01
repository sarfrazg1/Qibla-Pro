package com.example.ui.navigation

import android.Manifest
import android.content.Intent
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.AppLanguage
import com.example.data.AppThemeMode
import com.example.data.CompassFeedbackMode
import com.example.ui.QiblaAppUiState
import com.example.ui.components.AdBannerSlot
import com.example.ui.components.IslamicGeometricBackdrop
import com.example.ui.localization.LocalAppStrings
import com.example.ui.localization.stringsFor
import com.example.ui.screens.AboutScreen
import com.example.ui.screens.CalibrationScreen
import com.example.ui.screens.HomeCompassScreen
import com.example.ui.screens.LocationScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.LocalQiblaColors
import com.example.ui.theme.QiblaProTheme
import kotlinx.coroutines.launch

object QiblaRoutes {
  const val ROUTE_COMPASS = "compass"
  const val ROUTE_LOCATION = "location"
  const val ROUTE_CALIBRATION = "calibration"
  const val ROUTE_SETTINGS = "settings"
  const val ROUTE_ABOUT = "about"
}

data class QiblaNavItem(
  val route: String,
  val label: String,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
  val testTag: String,
)

@Composable
fun QiblaProApp(
  uiState: QiblaAppUiState,
  onSelectLanguage: (AppLanguage) -> Unit,
  onSelectTheme: (AppThemeMode) -> Unit,
  onToggleVibration: (Boolean) -> Unit,
  onToggleAutoGps: (Boolean) -> Unit,
  onSelectFeedbackMode: (CompassFeedbackMode) -> Unit,
  onToggleDeclination: (Boolean) -> Unit,
  onResetSettings: () -> Unit,
  onManualCityChange: (String) -> Unit,
  onManualLatChange: (String) -> Unit,
  onManualLonChange: (String) -> Unit,
  onSaveManualLocation: () -> Boolean,
  onClearManualLocation: () -> Unit,
  onSelectAlignmentTolerance: (Double) -> Unit = {},
  onLocationPermissionUpdated: () -> Unit = {},
  onRefreshGps: () -> Unit = {},
  requestPermissionAutomatically: Boolean = false,
  navController: NavHostController = rememberNavController(),
) {
  val prefs = uiState.preferences
  val strings = stringsFor(prefs.language)
  val context = LocalContext.current

  val permissionLauncher =
    rememberLauncherForActivityResult(
      contract = ActivityResultContracts.RequestMultiplePermissions(),
    ) {
      onLocationPermissionUpdated()
    }

  fun launchLocationPermissionRequest() {
    permissionLauncher.launch(
      arrayOf(
        Manifest.permission.ACCESS_FINE_LOCATION,
        Manifest.permission.ACCESS_COARSE_LOCATION,
      ),
    )
  }

  fun openSystemLocationSettings() {
    runCatching {
      context.startActivity(
        Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
      )
    }
  }

  var hasPromptedPermissionOnLaunch by rememberSaveable { mutableStateOf(false) }
  LaunchedEffect(
    requestPermissionAutomatically,
    uiState.isPreferencesLoaded,
    prefs.autoGpsEnabled,
    uiState.location.hasLocationPermission,
  ) {
    if (
      requestPermissionAutomatically &&
      uiState.isPreferencesLoaded &&
      prefs.autoGpsEnabled &&
      !uiState.location.hasLocationPermission &&
      !hasPromptedPermissionOnLaunch
    ) {
      hasPromptedPermissionOnLaunch = true
      launchLocationPermissionRequest()
    }
  }

  QiblaProTheme(
    themeMode = prefs.themeMode,
    language = prefs.language,
  ) {
    CompositionLocalProvider(LocalAppStrings provides strings) {
      val snackbarHostState = remember { SnackbarHostState() }
      val coroutineScope = rememberCoroutineScope()
      val backStackEntry by navController.currentBackStackEntryAsState()
      val currentRoute = backStackEntry?.destination?.route ?: QiblaRoutes.ROUTE_COMPASS
      val qiblaColors = LocalQiblaColors.current

      val navItems =
        listOf(
          QiblaNavItem(
            route = QiblaRoutes.ROUTE_COMPASS,
            label = strings.navCompass,
            selectedIcon = Icons.Filled.Explore,
            unselectedIcon = Icons.Outlined.Explore,
            testTag = "nav_tab_compass",
          ),
          QiblaNavItem(
            route = QiblaRoutes.ROUTE_LOCATION,
            label = strings.navLocation,
            selectedIcon = Icons.Filled.LocationOn,
            unselectedIcon = Icons.Outlined.LocationOn,
            testTag = "nav_tab_location",
          ),
          QiblaNavItem(
            route = QiblaRoutes.ROUTE_CALIBRATION,
            label = strings.navCalibrate,
            selectedIcon = Icons.Filled.Tune,
            unselectedIcon = Icons.Outlined.Tune,
            testTag = "nav_tab_calibrate",
          ),
          QiblaNavItem(
            route = QiblaRoutes.ROUTE_SETTINGS,
            label = strings.navSettings,
            selectedIcon = Icons.Filled.Settings,
            unselectedIcon = Icons.Outlined.Settings,
            testTag = "nav_tab_settings",
          ),
          QiblaNavItem(
            route = QiblaRoutes.ROUTE_ABOUT,
            label = strings.navAbout,
            selectedIcon = Icons.Filled.Info,
            unselectedIcon = Icons.Outlined.Info,
            testTag = "nav_tab_about",
          ),
        )

      fun navigateToTab(route: String) {
        navController.navigate(route) {
          popUpTo(navController.graph.findStartDestination().id) {
            saveState = true
          }
          launchSingleTop = true
          restoreState = true
        }
      }

      fun showSnackbar(message: String) {
        coroutineScope.launch {
          snackbarHostState.currentSnackbarData?.dismiss()
          snackbarHostState.showSnackbar(message)
        }
      }

      BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 700.dp
        val showBannerOnCurrentScreen =
          currentRoute == QiblaRoutes.ROUTE_COMPASS ||
            currentRoute == QiblaRoutes.ROUTE_SETTINGS ||
            currentRoute == QiblaRoutes.ROUTE_ABOUT
        val suppressBannerForAlignment =
          currentRoute == QiblaRoutes.ROUTE_COMPASS && uiState.compass.isQiblaAligned

        Scaffold(
          containerColor = MaterialTheme.colorScheme.background,
          contentWindowInsets = WindowInsets.safeDrawing,
          snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
          bottomBar = {
            if (!useRail) {
              Column(modifier = Modifier.fillMaxWidth()) {
                AdBannerSlot(
                  adState = uiState.adBannerState,
                  visibleOnCurrentScreen = showBannerOnCurrentScreen,
                  suppressForAlignment = suppressBannerForAlignment,
                )
                HorizontalDivider(color = qiblaColors.cardBorder.copy(alpha = 0.55f))
                NavigationBar(
                  containerColor = MaterialTheme.colorScheme.surface,
                  contentColor = MaterialTheme.colorScheme.onSurface,
                ) {
                  navItems.forEach { item ->
                    val selected = currentRoute == item.route
                    NavigationBarItem(
                      selected = selected,
                      onClick = { navigateToTab(item.route) },
                      icon = {
                        Icon(
                          imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                          contentDescription = item.label,
                        )
                      },
                      label = {
                        Text(
                          text = item.label,
                          style = MaterialTheme.typography.labelSmall,
                          maxLines = 1,
                          overflow = TextOverflow.Ellipsis,
                        )
                      },
                      colors =
                        NavigationBarItemDefaults.colors(
                          selectedIconColor = qiblaColors.goldPrimary,
                          selectedTextColor = qiblaColors.goldPrimary,
                          indicatorColor = qiblaColors.goldContainer,
                          unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                          unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        ),
                      modifier = Modifier.testTag(item.testTag),
                    )
                  }
                }
              }
            }
          },
        ) { innerPadding ->
          Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            IslamicGeometricBackdrop()

            Row(modifier = Modifier.fillMaxSize()) {
              if (useRail) {
                NavigationRail(
                  containerColor = MaterialTheme.colorScheme.surface,
                  contentColor = MaterialTheme.colorScheme.onSurface,
                  modifier = Modifier.fillMaxHeight(),
                ) {
                  navItems.forEach { item ->
                    val selected = currentRoute == item.route
                    NavigationRailItem(
                      selected = selected,
                      onClick = { navigateToTab(item.route) },
                      icon = {
                        Icon(
                          imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                          contentDescription = item.label,
                        )
                      },
                      label = {
                        Text(
                          text = item.label,
                          style = MaterialTheme.typography.labelSmall,
                          maxLines = 1,
                          overflow = TextOverflow.Ellipsis,
                        )
                      },
                      colors =
                        NavigationRailItemDefaults.colors(
                          selectedIconColor = qiblaColors.goldPrimary,
                          selectedTextColor = qiblaColors.goldPrimary,
                          indicatorColor = qiblaColors.goldContainer,
                          unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                          unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        ),
                      modifier = Modifier.testTag(item.testTag),
                    )
                  }
                }
              }

              Column(modifier = Modifier.weight(1f).fillMaxHeight()) {
                NavHost(
                  navController = navController,
                  startDestination = QiblaRoutes.ROUTE_COMPASS,
                  enterTransition = { fadeIn(animationSpec = tween(220)) },
                  exitTransition = { fadeOut(animationSpec = tween(180)) },
                  modifier = Modifier.weight(1f).fillMaxWidth(),
                ) {
                  composable(QiblaRoutes.ROUTE_COMPASS) {
                    HomeCompassScreen(
                      uiState = uiState,
                      onNavigateToLocation = { navigateToTab(QiblaRoutes.ROUTE_LOCATION) },
                      onNavigateToCalibration = { navigateToTab(QiblaRoutes.ROUTE_CALIBRATION) },
                      onRequestLocationPermission = ::launchLocationPermissionRequest,
                      onOpenLocationSettings = ::openSystemLocationSettings,
                    )
                  }
                  composable(QiblaRoutes.ROUTE_LOCATION) {
                    LocationScreen(
                      uiState = uiState,
                      onCityChange = onManualCityChange,
                      onLatChange = onManualLatChange,
                      onLonChange = onManualLonChange,
                      onSaveManualLocation = {
                        if (onSaveManualLocation()) {
                          showSnackbar(strings.manualSavedBanner)
                        }
                      },
                      onClearManualLocation = {
                        onClearManualLocation()
                        showSnackbar(strings.manualClearedBanner)
                      },
                      onRequestLocationPermission = ::launchLocationPermissionRequest,
                      onOpenLocationSettings = ::openSystemLocationSettings,
                      onRefreshGps = onRefreshGps,
                    )
                  }
                  composable(QiblaRoutes.ROUTE_CALIBRATION) {
                    CalibrationScreen(uiState = uiState)
                  }
                  composable(QiblaRoutes.ROUTE_SETTINGS) {
                    SettingsScreen(
                      uiState = uiState,
                      onSelectLanguage = onSelectLanguage,
                      onSelectTheme = onSelectTheme,
                      onToggleVibration = onToggleVibration,
                      onToggleAutoGps = onToggleAutoGps,
                      onSelectFeedbackMode = onSelectFeedbackMode,
                      onToggleDeclination = onToggleDeclination,
                      onSelectAlignmentTolerance = onSelectAlignmentTolerance,
                      onNavigateToCalibration = { navigateToTab(QiblaRoutes.ROUTE_CALIBRATION) },
                      onResetSettings = {
                        onResetSettings()
                        showSnackbar(strings.settingsResetToast)
                      },
                    )
                  }
                  composable(QiblaRoutes.ROUTE_ABOUT) {
                    AboutScreen(onShowMessage = ::showSnackbar)
                  }
                }

                if (useRail) {
                  AdBannerSlot(
                    adState = uiState.adBannerState,
                    visibleOnCurrentScreen = showBannerOnCurrentScreen,
                    suppressForAlignment = suppressBannerForAlignment,
                    modifier = Modifier.navigationBarsPadding(),
                  )
                }
              }
            }
          }
        }
      }
    }
  }
}
