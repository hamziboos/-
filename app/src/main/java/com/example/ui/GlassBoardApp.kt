package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.R

enum class AppDestination(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    Home(
        route = "home",
        labelRes = R.string.nav_home,
        selectedIcon = Icons.Rounded.Home,
        unselectedIcon = Icons.Outlined.Home
    ),
    Languages(
        route = "languages",
        labelRes = R.string.nav_languages,
        selectedIcon = Icons.Rounded.Language,
        unselectedIcon = Icons.Outlined.Language
    ),
    GlassStudio(
        route = "glass_studio",
        labelRes = R.string.nav_glass,
        selectedIcon = Icons.Rounded.AutoAwesome,
        unselectedIcon = Icons.Outlined.AutoAwesome
    ),
    Settings(
        route = "settings",
        labelRes = R.string.nav_settings,
        selectedIcon = Icons.Rounded.Settings,
        unselectedIcon = Icons.Outlined.Settings
    )
}

@Composable
fun GlassBoardApp(
    viewModel: GlassBoardViewModel,
    uiState: GlassBoardUiState
) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: AppDestination.Home.route
    val snackbarHostState = remember { SnackbarHostState() }
    var showWelcomeDialog by rememberSaveable { mutableStateOf(true) }

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                is UiFeedbackEvent.Message -> {
                    snackbarHostState.showSnackbar(
                        message = event.textAr,
                        duration = SnackbarDuration.Short
                    )
                }
            }
        }
    }

    val onNavigate: (AppDestination) -> Unit = { dest ->
        navController.navigate(dest.route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = {
                SnackbarHost(hostState = snackbarHostState) { data ->
                    Snackbar(
                        snackbarData = data,
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        contentColor = MaterialTheme.colorScheme.onSurface
                    )
                }
            },
            bottomBar = {
                if (!useRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 2.dp
                    ) {
                        AppDestination.entries.forEach { dest ->
                            val selected = currentRoute == dest.route
                            val label = stringResource(dest.labelRes)
                            NavigationBarItem(
                                selected = selected,
                                onClick = { onNavigate(dest) },
                                modifier = Modifier.testTag("nav_${dest.route}"),
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = label
                                    )
                                },
                                label = {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelMedium,
                                        maxLines = 1
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail(
                        modifier = Modifier
                            .fillMaxHeight()
                            .statusBarsPadding(),
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        AppDestination.entries.forEach { dest ->
                            val selected = currentRoute == dest.route
                            val label = stringResource(dest.labelRes)
                            NavigationRailItem(
                                selected = selected,
                                onClick = { onNavigate(dest) },
                                modifier = Modifier.testTag("rail_${dest.route}"),
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = label
                                    )
                                },
                                label = {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer
                                )
                            )
                        }
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = AppDestination.Home.route,
                    modifier = Modifier.weight(1f)
                ) {
                    composable(AppDestination.Home.route) {
                        HomeSetupScreen(
                            uiState = uiState,
                            onOpenImeSettings = viewModel::openSystemImeSettings,
                            onShowImePicker = viewModel::showImePicker,
                            onSelectBackdrop = viewModel::setBackdropStyle,
                            onSelectLanguage = viewModel::setActiveLanguage,
                            onUpdateTranslatePair = viewModel::setTranslateLanguages,
                            onCommitPlayground = viewModel::commitToPlayground,
                            onDeletePlayground = viewModel::deleteFromPlayground,
                            onGetBeforeCursor = viewModel::getPlaygroundTextBeforeCursor,
                            onClearPlayground = viewModel::clearPlaygroundText,
                            onNavigateToLanguages = { onNavigate(AppDestination.Languages) },
                            onNavigateToStudio = { onNavigate(AppDestination.GlassStudio) }
                        )
                    }
                    composable(AppDestination.Languages.route) {
                        LanguagesScreen(
                            uiState = uiState,
                            onSearchChange = viewModel::updateLanguageSearch,
                            onSelectScriptFilter = viewModel::selectScriptFilter,
                            onToggleLanguage = viewModel::toggleLanguageEnabled,
                            onSetActiveLanguage = viewModel::setActiveLanguage,
                            onEnableAll = viewModel::enableAllLanguages,
                            onEnablePopular = viewModel::enablePopularLanguages
                        )
                    }
                    composable(AppDestination.GlassStudio.route) {
                        GlassStudioScreen(
                            uiState = uiState,
                            onSelectGlassTheme = viewModel::setGlassThemeStyle,
                            onThemeSearchChange = viewModel::updateThemeSearch,
                            onSelectThemeCategory = viewModel::selectThemeCategory,
                            onSelectKeyPressEffect = viewModel::setKeyPressEffect,
                            onSelectKeyPressMotion = viewModel::setKeyPressMotion,
                            onSelectKeyTapParticle = viewModel::setKeyTapParticle,
                            onToggleAlwaysOnGlow = viewModel::setAlwaysOnGlow,
                            onSelectKeyButtonShape = viewModel::setKeyButtonShape,
                            onToggleShowKeyBackground = viewModel::setShowKeyBackground,
                            onToggleShowKeyBorders = viewModel::setShowKeyBorders,
                            onToggleSquircleCorners = viewModel::setSquircleCorners,
                            onToggleCompactBackspace = viewModel::setCompactBackspace,
                            onHorizontalSpacingChange = viewModel::setHorizontalKeySpacing,
                            onToggleLargeLabels = viewModel::setLargeKeyLabels,
                            onToggleTopRowNumbersHint = viewModel::setTopRowNumbersHint,
                            onToggleLongPressSymbolsHint = viewModel::setLongPressSymbolsHint,
                            onSelectPopupSpeed = viewModel::setPopupSpeed,
                            onBottomPaddingChange = viewModel::setBottomPadding,
                            onToggleLiquidGlass = viewModel::setLiquidGlassEnabled,
                            onPickWallpaper = viewModel::setWallpaperFromPhoto,
                            onClearWallpaper = viewModel::clearWallpaper,
                            onWallpaperDimChange = viewModel::setWallpaperDimAlpha,
                            onApplyCustomColors = viewModel::setCustomThemeColors,
                            onGlassOpacityChange = viewModel::setGlassOpacity,
                            onBorderIntensityChange = viewModel::setBorderIntensity,
                            onCornerRadiusChange = viewModel::setKeyCornerRadius,
                            onKeyHeightChange = viewModel::setKeyHeight,
                            onSelectLanguage = viewModel::setActiveLanguage,
                            onUpdateTranslatePair = viewModel::setTranslateLanguages,
                            onCommitPlayground = viewModel::commitToPlayground,
                            onDeletePlayground = viewModel::deleteFromPlayground,
                            onGetBeforeCursor = viewModel::getPlaygroundTextBeforeCursor
                        )
                    }
                    composable(AppDestination.Settings.route) {
                        SettingsScreen(
                            uiState = uiState,
                            onToggleNumberRow = viewModel::setShowNumberRow,
                            onToggleHaptic = viewModel::setHapticEnabled,
                            onToggleSound = viewModel::setSoundEnabled,
                            onToggleKeyPreview = viewModel::setKeyPreviewEnabled,
                            onToggleAutoCaps = viewModel::setAutoCapitalize,
                            onToggleDoubleSpace = viewModel::setDoubleSpacePeriod,
                            onSelectAppTheme = viewModel::setAppThemeMode,
                            onAddSnippet = viewModel::addSnippet,
                            onDeleteSnippet = viewModel::deleteSnippet
                        )
                    }
                }
            }
        }

        if (showWelcomeDialog) {
            AlertDialog(
                onDismissRequest = { showWelcomeDialog = false },
                modifier = Modifier.testTag("welcome_developer_dialog"),
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                icon = {
                    Surface(
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
                        shape = CircleShape,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                        modifier = Modifier.size(52.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = stringResource(R.string.welcome_dialog_title),
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }
                },
                title = {
                    Text(
                        text = stringResource(R.string.welcome_dialog_title),
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                },
                text = {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                            shape = MaterialTheme.shapes.medium,
                            border = BorderStroke(
                                1.dp,
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = stringResource(R.string.developer_credit_message),
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                textAlign = TextAlign.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 14.dp)
                            )
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = { showWelcomeDialog = false },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("welcome_dismiss_btn"),
                        shape = MaterialTheme.shapes.small
                    ) {
                        Text(
                            text = stringResource(R.string.welcome_dialog_action),
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }
            )
        }
    }
}
