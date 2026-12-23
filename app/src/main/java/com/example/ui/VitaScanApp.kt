package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Radar
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Radar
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
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.OrganDetailSheet
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.MetabolicScreen
import com.example.ui.screens.PatientDataScreen
import com.example.ui.screens.PindaiScreen
import com.example.ui.screens.SplashIntroScreen
import com.example.ui.theme.ClinicalBackground
import com.example.ui.theme.ClinicalSurface
import com.example.ui.theme.ClinicalSurfaceElevated
import com.example.ui.theme.SurgicalCyan
import com.example.ui.theme.SurgicalCyanContainer
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary

private data class NavDestination(
    val tab: VitaTab,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String,
)

private val Destinations = listOf(
    NavDestination(VitaTab.PATIENT, Icons.Filled.Person, Icons.Outlined.Person, "nav_patient"),
    NavDestination(VitaTab.PINDAI, Icons.Filled.Radar, Icons.Outlined.Radar, "nav_pindai"),
    NavDestination(VitaTab.HASIL, Icons.Filled.Analytics, Icons.Outlined.Analytics, "nav_hasil"),
    NavDestination(VitaTab.HISTORY, Icons.Filled.History, Icons.Outlined.History, "nav_history"),
)

@Composable
fun VitaScanApp(viewModel: VitaScanViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val savedSessions by viewModel.savedSessions.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var showSplash by rememberSaveable { mutableStateOf(true) }

    LaunchedEffect(uiState.statusBannerMessage) {
        val message = uiState.statusBannerMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(message)
        viewModel.clearBannerMessage()
    }

    BackHandler(enabled = !showSplash && uiState.selectedTab != VitaTab.PATIENT) {
        viewModel.selectTab(VitaTab.PATIENT)
    }

    Crossfade(
        targetState = showSplash,
        animationSpec = tween(durationMillis = 480),
        label = "splashToApp",
    ) { isSplash ->
        if (isSplash) {
            SplashIntroScreen(onFinished = { showSplash = false })
        } else {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .background(ClinicalBackground),
            ) {
                val useRail = maxWidth >= 560.dp

                Scaffold(
                    containerColor = ClinicalBackground,
                    contentWindowInsets = WindowInsets.safeDrawing,
                    snackbarHost = {
                        SnackbarHost(hostState = snackbarHostState) { data ->
                            Snackbar(
                                snackbarData = data,
                                containerColor = ClinicalSurfaceElevated,
                                contentColor = TextPrimary,
                                actionColor = SurgicalCyan,
                            )
                        }
                    },
                    bottomBar = {
                        if (!useRail) {
                            NavigationBar(
                                containerColor = ClinicalSurface,
                                contentColor = TextPrimary,
                                windowInsets = WindowInsets.navigationBars,
                            ) {
                                Destinations.forEach { dest ->
                                    val selected = uiState.selectedTab == dest.tab
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { viewModel.selectTab(dest.tab) },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                                contentDescription = dest.tab.label,
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = dest.tab.label,
                                                style = MaterialTheme.typography.labelSmall,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = SurgicalCyan,
                                            selectedTextColor = SurgicalCyan,
                                            indicatorColor = SurgicalCyanContainer,
                                            unselectedIconColor = TextMuted,
                                            unselectedTextColor = TextMuted,
                                        ),
                                        modifier = Modifier.testTag(dest.testTag),
                                    )
                                }
                            }
                        }
                    },
                ) { innerPadding ->
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding),
                    ) {
                        if (useRail) {
                            NavigationRail(
                                containerColor = ClinicalSurface,
                                contentColor = TextPrimary,
                                header = {
                                    Text(
                                        text = "QRMA\n999",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = SurgicalCyan,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.padding(top = 10.dp, bottom = 6.dp),
                                    )
                                },
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .windowInsetsPadding(WindowInsets.navigationBars),
                            ) {
                                Destinations.forEach { dest ->
                                    val selected = uiState.selectedTab == dest.tab
                                    NavigationRailItem(
                                        selected = selected,
                                        onClick = { viewModel.selectTab(dest.tab) },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                                contentDescription = dest.tab.label,
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = dest.tab.label,
                                                style = MaterialTheme.typography.labelSmall,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        },
                                        colors = NavigationRailItemDefaults.colors(
                                            selectedIconColor = SurgicalCyan,
                                            selectedTextColor = SurgicalCyan,
                                            indicatorColor = SurgicalCyanContainer,
                                            unselectedIconColor = TextMuted,
                                            unselectedTextColor = TextMuted,
                                        ),
                                        modifier = Modifier.testTag(dest.testTag),
                                    )
                                }
                            }
                        }

                        Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                            Crossfade(
                                targetState = uiState.selectedTab,
                                animationSpec = tween(durationMillis = 220),
                                label = "tabCrossfade",
                            ) { tab ->
                                when (tab) {
                                    VitaTab.PATIENT -> PatientDataScreen(
                                        patient = uiState.snapshot.patient,
                                        onSavePatient = viewModel::savePatientData,
                                    )

                                    VitaTab.PINDAI -> PindaiScreen(
                                        uiState = uiState,
                                        onStartOrStopScan = viewModel::startFullHolisticScan,
                                        onTogglePause = viewModel::toggleWavesPaused,
                                        onToggleSound = viewModel::toggleSoundEnabled,
                                        onRequestUsbConnect = viewModel::requestUsbConnect,
                                        onSelectProfile = viewModel::switchProfile,
                                        onJumpToMetabolic = { viewModel.selectTab(VitaTab.HASIL) },
                                        onSelectOrgan = viewModel::openOrganDetail,
                                    )

                                    VitaTab.HASIL -> MetabolicScreen(
                                        uiState = uiState,
                                    )

                                    VitaTab.HISTORY -> HistoryScreen(
                                        sessions = savedSessions,
                                        onSaveCurrentSession = viewModel::saveCurrentSession,
                                        onLoadSession = viewModel::loadSession,
                                        onDeleteSession = viewModel::deleteSession,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Modal overlays
            uiState.selectedOrganForDetail?.let { organId ->
                val organResult = uiState.snapshot.organs.firstOrNull { it.organ == organId }
                if (organResult != null) {
                    OrganDetailSheet(
                        result = organResult,
                        onRescanOrgan = { viewModel.rescanSingleOrgan(organId) },
                        onDismiss = { viewModel.openOrganDetail(null) },
                    )
                }
            }
        }
    }
}
