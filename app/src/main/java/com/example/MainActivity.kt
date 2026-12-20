package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.LocalFlorist
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.LocalFlorist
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.AppTab
import com.example.ui.BecomingHerViewModel
import com.example.ui.components.BecomingHerHeader
import com.example.ui.components.FooterCaption
import com.example.ui.screens.CycleScreen
import com.example.ui.screens.FaithScreen
import com.example.ui.screens.JournalScreen
import com.example.ui.screens.TodayScreen
import com.example.ui.screens.WellnessScreen
import com.example.ui.theme.BecomingHerTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
        )
        setContent {
            BecomingHerTheme {
                BecomingHerApp()
            }
        }
    }
}

private data class NavTabMeta(
    val tab: AppTab,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
)

private val NAV_TABS = listOf(
    NavTabMeta(AppTab.TODAY, R.string.nav_today, Icons.Rounded.CheckCircle, Icons.Outlined.CheckCircle),
    NavTabMeta(AppTab.FAITH, R.string.nav_faith, Icons.Rounded.Favorite, Icons.Outlined.FavoriteBorder),
    NavTabMeta(AppTab.WELLNESS, R.string.nav_wellness, Icons.Rounded.LocalFlorist, Icons.Outlined.LocalFlorist),
    NavTabMeta(AppTab.CYCLE, R.string.nav_cycle, Icons.Rounded.CalendarMonth, Icons.Outlined.CalendarMonth),
    NavTabMeta(AppTab.JOURNAL, R.string.nav_journal, Icons.Rounded.AutoAwesome, Icons.Outlined.AutoAwesome),
)

@Composable
fun BecomingHerApp(
    viewModel: BecomingHerViewModel = viewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json"),
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            try {
                val json = viewModel.getExportJson()
                withContext(Dispatchers.IO) {
                    context.contentResolver.openOutputStream(uri)?.use { stream ->
                        stream.write(json.toByteArray(Charsets.UTF_8))
                    }
                }
                viewModel.notifyMessage("Data exported successfully.")
            } catch (_: Exception) {
                viewModel.notifyMessage("Could not export backup file.")
            }
        }
    }

    LaunchedEffect(Unit) {
        viewModel.events.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    LaunchedEffect(uiState.selectedTab) {
        scrollState.scrollTo(0)
    }

    // Return to Today tab on system back press from secondary tabs
    BackHandler(enabled = uiState.selectedTab != AppTab.TODAY) {
        viewModel.selectTab(AppTab.TODAY)
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (!useRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 2.dp,
                        windowInsets = WindowInsets.navigationBars,
                    ) {
                        NAV_TABS.forEach { meta ->
                            val selected = uiState.selectedTab == meta.tab
                            val label = stringResource(meta.labelRes)
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(meta.tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) meta.selectedIcon else meta.unselectedIcon,
                                        contentDescription = label,
                                    )
                                },
                                label = {
                                    Text(
                                        text = label,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                ),
                                modifier = Modifier.testTag("nav_${meta.tab.name.lowercase()}"),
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
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxHeight(),
                    ) {
                        Spacer(modifier = Modifier.height(24.dp))
                        NAV_TABS.forEach { meta ->
                            val selected = uiState.selectedTab == meta.tab
                            val label = stringResource(meta.labelRes)
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(meta.tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) meta.selectedIcon else meta.unselectedIcon,
                                        contentDescription = label,
                                    )
                                },
                                label = { Text(label, maxLines = 1) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                ),
                                modifier = Modifier.testTag("rail_${meta.tab.name.lowercase()}"),
                            )
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .verticalScroll(scrollState),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    BecomingHerHeader(
                        dateLabel = uiState.headerDate,
                        completedCount = uiState.completedCount,
                        totalTasks = uiState.totalTasks,
                        progressPercent = uiState.progressPercent,
                        pointsEarned = uiState.pointsEarned,
                    )

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 680.dp)
                            .padding(horizontal = 16.dp, vertical = 18.dp),
                    ) {
                        AnimatedContent(
                            targetState = uiState.selectedTab,
                            transitionSpec = {
                                fadeIn(animationSpec = tween(220)) togetherWith
                                    fadeOut(animationSpec = tween(160))
                            },
                            label = "tab_content",
                        ) { activeTab ->
                            when (activeTab) {
                                AppTab.TODAY -> TodayScreen(
                                    uiState = uiState,
                                    onAddTask = viewModel::addTask,
                                    onToggleTask = viewModel::toggleTask,
                                    onDeleteTask = viewModel::deleteTask,
                                    onSaveReward = viewModel::saveReward,
                                )
                                AppTab.FAITH -> FaithScreen(
                                    uiState = uiState,
                                    onPrevScripture = viewModel::previousScripture,
                                    onNextScripture = viewModel::nextScripture,
                                    onToggleFaithItem = viewModel::toggleFaithItem,
                                    onSaveFaithNote = viewModel::saveFaithNote,
                                )
                                AppTab.WELLNESS -> WellnessScreen(
                                    uiState = uiState,
                                    onAddWater = viewModel::addWaterGlass,
                                    onUndoWater = viewModel::undoWaterGlass,
                                    onSaveWaterGoal = viewModel::saveWaterGoal,
                                    onToggleVitamin = viewModel::toggleVitamin,
                                    onToggleExercise = viewModel::toggleExercise,
                                    onSaveExerciseNote = viewModel::saveExerciseNote,
                                )
                                AppTab.CYCLE -> CycleScreen(
                                    uiState = uiState,
                                    onSavePeriod = viewModel::savePeriodEntry,
                                    onDeletePeriod = viewModel::deletePeriodEntry,
                                    onSaveCycleSettings = viewModel::saveCycleSettings,
                                    onSaveSymptomLog = viewModel::saveSymptomLog,
                                    onDeleteSymptomLog = viewModel::deleteSymptomLog,
                                )
                                AppTab.JOURNAL -> JournalScreen(
                                    uiState = uiState,
                                    onSaveGratitude = viewModel::saveGratitude,
                                    onExportData = {
                                        exportLauncher.launch("becoming-her-data.json")
                                    },
                                    onClearAllData = viewModel::clearAllData,
                                )
                            }
                        }
                    }

                    FooterCaption()
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
        }
    }
}
