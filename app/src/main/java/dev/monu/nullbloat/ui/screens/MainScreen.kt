package dev.monu.nullbloat.ui.screens

import android.graphics.Bitmap
import android.graphics.Canvas as AndroidCanvas
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateTo
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshContainer
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.monu.nullbloat.model.AppInfo
import dev.monu.nullbloat.model.SafetyLevel
import dev.monu.nullbloat.ui.components.*
import dev.monu.nullbloat.ui.theme.AppThemeMode
import dev.monu.nullbloat.ui.theme.LocalAppColors
import dev.monu.nullbloat.viewmodel.MainViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlin.math.hypot
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    val colors = LocalAppColors.current
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val snackbarHostState = remember { SnackbarHostState() }
    val monitorAllListState = rememberLazyListState()
    val monitorActiveListState = rememberLazyListState()
    val monitorBgListState = rememberLazyListState()
    val debloatAllListState = rememberLazyListState()
    val debloatSafeListState = rememberLazyListState()
    val debloatCautionListState = rememberLazyListState()
    val debloatUserListState = rememberLazyListState()
    val restorableListState = rememberLazyListState()
    val pullRefreshState = rememberPullToRefreshState()
    val rootView = LocalView.current

    val coroutineScope = rememberCoroutineScope()
    var revealSnapshot by remember { mutableStateOf<ImageBitmap?>(null) }
    var revealOrigin by remember { mutableStateOf(Offset.Zero) }
    val revealProgress = remember { Animatable(0f) }
    var revealJob by remember { mutableStateOf<Job?>(null) }
    val revealPath = remember { Path() }

    val onCycleThemeWithReveal = remember(viewModel, focusManager, rootView, coroutineScope) {
        { buttonCenter: Offset ->
            focusManager.clearFocus()
            val w = rootView.width
            val h = rootView.height
            val captured = if (w > 0 && h > 0) {
                try {
                    val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
                    val canvas = AndroidCanvas(bmp)
                    rootView.draw(canvas)
                    bmp.asImageBitmap()
                } catch (_: Throwable) {
                    null
                }
            } else null

            viewModel.cycleThemeMode()

            if (captured != null) {
                revealJob?.cancel()
                revealOrigin = buttonCenter
                revealSnapshot = captured
                revealJob = coroutineScope.launch {
                    revealProgress.snapTo(0f)
                    revealProgress.animateTo(
                        targetValue = 1f,
                        animationSpec = tween(durationMillis = 440, easing = FastOutSlowInEasing)
                    )
                    revealSnapshot = null
                }
            }
        }
    }
    var ramMaxHeightPx by remember { mutableIntStateOf(0) }
    var ramOffsetPx by remember { mutableFloatStateOf(0f) }
    var snapJob by remember { mutableStateOf<Job?>(null) }

    val ramCollapseConnection = remember(coroutineScope) {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if (available.y < 0f && ramMaxHeightPx > 0) {
                    snapJob?.cancel()
                    val minOffset = -ramMaxHeightPx.toFloat()
                    val prev = ramOffsetPx
                    val next = (prev + available.y).coerceIn(minOffset, 0f)
                    val consumed = next - prev
                    if (consumed != 0f) {
                        ramOffsetPx = next
                        return Offset(0f, consumed)
                    }
                }
                return Offset.Zero
            }

            override fun onPostScroll(
                consumed: Offset,
                available: Offset,
                source: NestedScrollSource
            ): Offset {
                if (available.y > 0f && ramMaxHeightPx > 0) {
                    snapJob?.cancel()
                    val prev = ramOffsetPx
                    val next = (prev + available.y).coerceIn(-ramMaxHeightPx.toFloat(), 0f)
                    val consumedDelta = next - prev
                    if (consumedDelta != 0f) {
                        ramOffsetPx = next
                        return Offset(0f, consumedDelta)
                    }
                }
                return Offset.Zero
            }

            override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity {
                if (ramMaxHeightPx > 0) {
                    val minOffset = -ramMaxHeightPx.toFloat()
                    if (ramOffsetPx in (minOffset + 1f)..(-1f)) {
                        val target = if (ramOffsetPx < minOffset * 0.45f) minOffset else 0f
                        snapJob?.cancel()
                        snapJob = coroutineScope.launch {
                            AnimationState(ramOffsetPx).animateTo(
                                targetValue = target,
                                animationSpec = tween(durationMillis = 180, easing = FastOutSlowInEasing)
                            ) {
                                ramOffsetPx = value
                            }
                        }
                    }
                }
                return Velocity.Zero
            }
        }
    }

    val onFreezeApp = remember(viewModel, focusManager) {
        { app: AppInfo ->
            focusManager.clearFocus()
            viewModel.freezeApp(app)
        }
    }
    val onUnfreezeApp = remember(viewModel, focusManager) {
        { app: AppInfo ->
            focusManager.clearFocus()
            viewModel.unfreezeApp(app)
        }
    }
    val onUninstallApp = remember(viewModel, focusManager) {
        { app: AppInfo ->
            focusManager.clearFocus()
            viewModel.uninstallApp(app)
        }
    }
    val onRestoreApp = remember(viewModel, focusManager) {
        { app: AppInfo ->
            focusManager.clearFocus()
            viewModel.restoreApp(app)
        }
    }

    LaunchedEffect(pullRefreshState.isRefreshing) {
        if (pullRefreshState.isRefreshing) {
            focusManager.clearFocus()
            viewModel.refreshData()
        }
    }

    LaunchedEffect(uiState.isRefreshing) {
        if (!uiState.isRefreshing) {
            pullRefreshState.endRefresh()
        }
    }

    LaunchedEffect(uiState.userMessage) {
        uiState.userMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearUserMessage()
        }
    }

    val runningApps = remember(uiState.apps) {
        uiState.apps.filter { it.isRunning && !it.isUninstalledForUser }
    }
    val runningActiveCount = remember(runningApps) {
        runningApps.count { it.isForeground || it.hasActiveActivities }
    }
    val runningBgCount = remember(runningApps) {
        runningApps.count { !it.isForeground && !it.hasActiveActivities }
    }

    val queryLower = remember(uiState.searchQuery) { uiState.searchQuery.trim().lowercase() }

    val restorableApps = remember(uiState.apps, queryLower) {
        val base = uiState.apps.filter { it.isUninstalledForUser || !it.isEnabled }
        filterByQuery(base, queryLower)
    }

    val safeCount = remember(uiState.apps) {
        uiState.apps.count { it.safetyLevel == SafetyLevel.SAFE_DEBLOAT && !it.isUninstalledForUser }
    }
    val cautionCount = remember(uiState.apps) {
        uiState.apps.count { it.safetyLevel == SafetyLevel.CAUTION && !it.isUninstalledForUser }
    }
    val userCount = remember(uiState.apps) {
        uiState.apps.count { it.safetyLevel == SafetyLevel.USER_APP && !it.isUninstalledForUser }
    }
    val totalInstalledCount = remember(uiState.apps) {
        uiState.apps.count { !it.isUninstalledForUser }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            snackbarHost = {
                SnackbarHost(snackbarHostState) { data ->
                    NothingSnackbar(message = data.visuals.message)
                }
            },
            containerColor = colors.bg,
            topBar = {
                TopBar(
                    title = when (uiState.selectedTab) {
                        0 -> "Monitor"
                        1 -> "Debloat"
                        2 -> "Restorable"
                        else -> "NullBloat"
                    },
                    statusEyebrow = when {
                        !uiState.shizukuConnected -> "SHIZUKU // OFFLINE"
                        !uiState.shizukuPermissionGranted -> "SHIZUKU // AUTH REQUIRED"
                        else -> "SHIZUKU // ONLINE"
                    },
                    statusDotColor = when {
                        !uiState.shizukuConnected -> colors.signalRed
                        !uiState.shizukuPermissionGranted -> colors.cautionText
                        else -> colors.safeText
                    },
                    subtitle = when (uiState.selectedTab) {
                        0 -> if (!uiState.shizukuConnected) {
                            "Telemetry paused • Start Shizuku"
                        } else if (!uiState.shizukuPermissionGranted) {
                            "Permission required for process scan"
                        } else {
                            "${runningApps.size} RUNNING · $runningActiveCount ACTIVE · $runningBgCount BG"
                        }
                        1 -> "$totalInstalledCount PACKAGES INSTALLED"
                        2 -> "${restorableApps.size} DISABLED & REMOVED"
                        else -> ""
                    },
                    themeMode = uiState.themeMode,
                    onCycleTheme = onCycleThemeWithReveal
                )
            },
            bottomBar = {
                BottomNavBar(
                    selectedTab = uiState.selectedTab,
                    onTabSelected = {
                        focusManager.clearFocus()
                        viewModel.setSelectedTab(it)
                    }
                )
            }
        ) { paddingValues ->
        Box(
            modifier = modifier
                .fillMaxSize()
                .padding(paddingValues)
                .clipToBounds()
                .nestedScroll(pullRefreshState.nestedScrollConnection)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (!uiState.shizukuConnected) {
                    ShizukuStatusBanner(
                        tag = "DAEMON // OFFLINE",
                        title = "Shizuku is not running",
                        description = "Process telemetry and user-level debloating require an active Shizuku binder.",
                        actionLabel = "Open Shizuku",
                        isWarning = true,
                        onAction = { viewModel.openShizukuApp(context) }
                    )
                } else if (!uiState.shizukuPermissionGranted) {
                    ShizukuStatusBanner(
                        tag = "ACCESS // LOCKED",
                        title = "Permission Required",
                        description = "Grant Shizuku authorization to inspect active processes and manage packages.",
                        actionLabel = "Grant",
                        isWarning = false,
                        onAction = { viewModel.requestShizukuPermission() }
                    )
                }

                AnimatedContent(
                    targetState = uiState.selectedTab,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    transitionSpec = {
                        val forward = targetState > initialState
                        val enter = slideInHorizontally(
                            animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing)
                        ) { width ->
                            if (forward) (width * 0.14f).toInt() else -(width * 0.14f).toInt()
                        } + fadeIn(animationSpec = tween(durationMillis = 200))

                        val exit = slideOutHorizontally(
                            animationSpec = tween(durationMillis = 160, easing = FastOutSlowInEasing)
                        ) { width ->
                            if (forward) -(width * 0.10f).toInt() else (width * 0.10f).toInt()
                        } + fadeOut(animationSpec = tween(durationMillis = 150))

                        enter togetherWith exit
                    },
                    label = "tabTransition"
                ) { targetTab ->
                    if (targetTab == 0) {
                        val isGhostLoading = uiState.isLoading && runningApps.isEmpty()
                        val ghostAlphaState = if (isGhostLoading) rememberGhostPulseAlphaState() else null

                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .nestedScroll(ramCollapseConnection)
                        ) {
                            // Collapsible RAM Telemetry Widget (persists collapse across filter switches)
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clipToBounds()
                                    .layout { measurable, constraints ->
                                        val placeable = measurable.measure(constraints)
                                        val fullH = placeable.height
                                        if (ramMaxHeightPx != fullH) {
                                            ramMaxHeightPx = fullH
                                            ramOffsetPx = ramOffsetPx.coerceIn(-fullH.toFloat(), 0f)
                                        }
                                        val offsetInt = ramOffsetPx.roundToInt()
                                        val visibleH = (fullH + offsetInt).coerceIn(0, fullH)
                                        layout(placeable.width, visibleH) {
                                            placeable.placeRelative(0, offsetInt)
                                        }
                                    }
                            ) {
                                Column(modifier = Modifier.fillMaxWidth()) {
                                    if (ghostAlphaState != null) {
                                        GhostSystemHealthCard(pulseAlphaState = ghostAlphaState)
                                    } else {
                                        SystemHealthCard(health = uiState.systemHealth)
                                    }
                                    Spacer(modifier = Modifier.height(12.dp))
                                }
                            }

                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                SearchBar(
                                    query = uiState.searchQuery,
                                    onQueryChange = { viewModel.setSearchQuery(it) },
                                    onSearchDismiss = { focusManager.clearFocus() }
                                )
                                MonitorChipsRow(
                                    selectedFilter = uiState.selectedMonitorFilter,
                                    totalCount = runningApps.size,
                                    activeCount = runningActiveCount,
                                    backgroundCount = runningBgCount,
                                    onFilterSelected = {
                                        focusManager.clearFocus()
                                        viewModel.setMonitorFilter(it)
                                    }
                                )
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            AnimatedContent(
                                targetState = uiState.selectedMonitorFilter,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f),
                                transitionSpec = {
                                    val forward = targetState > initialState
                                    val enter = slideInHorizontally(
                                        animationSpec = tween(durationMillis = 190, easing = FastOutSlowInEasing)
                                    ) { width ->
                                        if (forward) (width * 0.08f).toInt() else -(width * 0.08f).toInt()
                                    } + fadeIn(animationSpec = tween(durationMillis = 180))

                                    val exit = slideOutHorizontally(
                                        animationSpec = tween(durationMillis = 140, easing = FastOutSlowInEasing)
                                    ) { width ->
                                        if (forward) -(width * 0.06f).toInt() else (width * 0.06f).toInt()
                                    } + fadeOut(animationSpec = tween(durationMillis = 130))

                                    enter togetherWith exit
                                },
                                label = "monitorFilterTransition"
                            ) { filter ->
                                val listForFilter = remember(runningApps, filter, queryLower) {
                                    val base = when (filter) {
                                        1 -> runningApps.filter { it.isForeground || it.hasActiveActivities }
                                        2 -> runningApps.filter { !it.isForeground && !it.hasActiveActivities }
                                        else -> runningApps
                                    }
                                    filterByQuery(base, queryLower)
                                }
                                val listStateForFilter = when (filter) {
                                    1 -> monitorActiveListState
                                    2 -> monitorBgListState
                                    else -> monitorAllListState
                                }

                                LazyColumn(
                                    state = listStateForFilter,
                                    modifier = Modifier.fillMaxSize(),
                                    verticalArrangement = Arrangement.spacedBy(10.dp),
                                    contentPadding = PaddingValues(bottom = 16.dp)
                                ) {
                                    if (ghostAlphaState != null) {
                                        ghostAppItems(
                                            showRamBadge = true,
                                            pulseAlphaState = ghostAlphaState
                                        )
                                    } else if (listForFilter.isEmpty()) {
                                        item(key = "monitor_empty") {
                                            EmptyStateCard(
                                                isOfflineMonitor = !uiState.shizukuConnected,
                                                onTapBackground = { focusManager.clearFocus() }
                                            )
                                        }
                                    } else {
                                        appItems(
                                            apps = listForFilter,
                                            onFreeze = onFreezeApp,
                                            onUnfreeze = onUnfreezeApp,
                                            onUninstall = onUninstallApp,
                                            onRestore = onRestoreApp
                                        )
                                    }
                                }
                            }
                        }
                    } else {
                        val isGhostLoading = uiState.isLoading && uiState.apps.isEmpty()
                        val ghostAlphaState = if (isGhostLoading) rememberGhostPulseAlphaState() else null

                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            SearchBar(
                                query = uiState.searchQuery,
                                onQueryChange = { viewModel.setSearchQuery(it) },
                                onSearchDismiss = { focusManager.clearFocus() }
                            )

                            if (targetTab == 1) {
                                FilterChipsRow(
                                    selectedFilter = uiState.selectedSafetyFilter,
                                    totalCount = totalInstalledCount,
                                    safeCount = safeCount,
                                    cautionCount = cautionCount,
                                    userCount = userCount,
                                    onFilterSelected = {
                                        focusManager.clearFocus()
                                        viewModel.setSelectedFilter(it)
                                    }
                                )
                            }

                            AnimatedContent(
                                targetState = if (targetTab == 1) uiState.selectedSafetyFilter else null,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f),
                                transitionSpec = {
                                    fadeIn(tween(170)) togetherWith fadeOut(tween(120))
                                },
                                label = "debloatFilterTransition"
                            ) { safetyFilter ->
                                val filteredTabApps = if (targetTab == 1) {
                                    remember(uiState.apps, safetyFilter, queryLower) {
                                        val installed = uiState.apps.filter { !it.isUninstalledForUser }
                                        val bySafety = if (safetyFilter != null) {
                                            installed.filter { it.safetyLevel == safetyFilter }
                                        } else {
                                            installed
                                        }
                                        filterByQuery(bySafety, queryLower)
                                    }
                                } else {
                                    restorableApps
                                }
                                val tabListState = if (targetTab == 1) {
                                    when (safetyFilter) {
                                        SafetyLevel.SAFE_DEBLOAT -> debloatSafeListState
                                        SafetyLevel.CAUTION -> debloatCautionListState
                                        SafetyLevel.USER_APP -> debloatUserListState
                                        else -> debloatAllListState
                                    }
                                } else {
                                    restorableListState
                                }

                                LazyColumn(
                                    state = tabListState,
                                    modifier = Modifier.fillMaxSize(),
                                    verticalArrangement = Arrangement.spacedBy(10.dp),
                                    contentPadding = PaddingValues(bottom = 16.dp)
                                ) {
                                    if (ghostAlphaState != null) {
                                        ghostAppItems(
                                            showRamBadge = false,
                                            pulseAlphaState = ghostAlphaState
                                        )
                                    } else if (filteredTabApps.isEmpty()) {
                                        item(key = "tab_empty") {
                                            EmptyStateCard(
                                                isOfflineMonitor = false,
                                                onTapBackground = { focusManager.clearFocus() }
                                            )
                                        }
                                    } else {
                                        appItems(
                                            apps = filteredTabApps,
                                            onFreeze = onFreezeApp,
                                            onUnfreeze = onUnfreezeApp,
                                            onUninstall = onUninstallApp,
                                            onRestore = onRestoreApp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            PullToRefreshContainer(
                state = pullRefreshState,
                modifier = Modifier.align(Alignment.TopCenter),
                containerColor = colors.surfaceElevated,
                contentColor = colors.signalRed
            )
        }
    }

        val snapshot = revealSnapshot
        if (snapshot != null) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val cx = revealOrigin.x
                val cy = revealOrigin.y
                val maxRadius = maxOf(
                    hypot(cx, cy),
                    hypot(size.width - cx, cy),
                    hypot(cx, size.height - cy),
                    hypot(size.width - cx, size.height - cy)
                )
                val radius = maxRadius * revealProgress.value
                revealPath.reset()
                revealPath.fillType = PathFillType.EvenOdd
                revealPath.addRect(Rect(0f, 0f, size.width, size.height))
                revealPath.addOval(
                    Rect(
                        left = cx - radius,
                        top = cy - radius,
                        right = cx + radius,
                        bottom = cy + radius
                    )
                )
                clipPath(revealPath) {
                    drawImage(snapshot)
                }
            }
        }
    }
}

private val GHOST_TITLE_FRACTIONS = listOf(0.56f, 0.72f, 0.48f, 0.64f, 0.52f)

private fun LazyListScope.ghostAppItems(
    showRamBadge: Boolean,
    pulseAlphaState: State<Float>
) {
    items(GHOST_TITLE_FRACTIONS.size, key = { "ghost_$it" }) { index ->
        GhostAppItemCard(
            titleWidthFraction = GHOST_TITLE_FRACTIONS[index],
            showRamBadge = showRamBadge,
            pulseAlphaState = pulseAlphaState
        )
    }
}

private fun filterByQuery(apps: List<AppInfo>, queryLower: String): List<AppInfo> {
    if (queryLower.isBlank()) return apps
    return apps.filter {
        it.appName.lowercase().contains(queryLower) || it.packageName.lowercase().contains(queryLower)
    }
}

private fun LazyListScope.appItems(
    apps: List<AppInfo>,
    onFreeze: (AppInfo) -> Unit,
    onUnfreeze: (AppInfo) -> Unit,
    onUninstall: (AppInfo) -> Unit,
    onRestore: (AppInfo) -> Unit
) {
    items(
        items = apps,
        key = { it.packageName },
        contentType = { "app_card" }
    ) { app ->
        AppItemCard(
            app = app,
            onFreeze = onFreeze,
            onUnfreeze = onUnfreeze,
            onUninstall = onUninstall,
            onRestore = onRestore
        )
    }
}

@Composable
private fun TopBar(
    title: String,
    statusEyebrow: String,
    statusDotColor: Color,
    subtitle: String,
    themeMode: AppThemeMode,
    onCycleTheme: (Offset) -> Unit
) {
    val colors = LocalAppColors.current
    var buttonCenter by remember { mutableStateOf(Offset.Zero) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    StatusDot(color = statusDotColor, size = 6.dp)
                    Text(
                        text = statusEyebrow,
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.4.sp,
                        color = colors.textMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                AnimatedContent(
                    targetState = title,
                    transitionSpec = {
                        (fadeIn(tween(180)) + slideInVertically(tween(180)) { it / 5 }) togetherWith
                            (fadeOut(tween(120)) + slideOutVertically(tween(120)) { -it / 5 })
                    },
                    label = "topBarTitle"
                ) { animatedTitle ->
                    Text(
                        text = animatedTitle,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary,
                        letterSpacing = (-0.6).sp
                    )
                }

                AnimatedContent(
                    targetState = subtitle,
                    transitionSpec = {
                        fadeIn(tween(180)) togetherWith fadeOut(tween(120))
                    },
                    label = "topBarSubtitle"
                ) { animatedSubtitle ->
                    if (animatedSubtitle.isNotEmpty()) {
                        Text(
                            text = animatedSubtitle,
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                            color = colors.textSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier
                    .heightIn(min = 44.dp)
                    .onGloballyPositioned { coords ->
                        val pos = coords.positionInRoot()
                        buttonCenter = Offset(
                            x = pos.x + coords.size.width / 2f,
                            y = pos.y + coords.size.height / 2f
                        )
                    }
                    .clip(CircleShape)
                    .background(colors.surface)
                    .border(1.dp, colors.border, CircleShape)
                    .semantics { contentDescription = "Theme mode: ${themeMode.menuLabel}. Tap to switch." }
                    .clickable(role = Role.Button) { onCycleTheme(buttonCenter) }
                    .padding(horizontal = 13.dp, vertical = 10.dp)
            ) {
                val activeIcon = when (themeMode) {
                    AppThemeMode.AUTO -> Icons.Outlined.BrightnessAuto
                    AppThemeMode.LIGHT -> Icons.Outlined.LightMode
                    AppThemeMode.DARK -> Icons.Outlined.DarkMode
                }
                Icon(
                    imageVector = activeIcon,
                    contentDescription = null,
                    tint = colors.textPrimary,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = themeMode.shortLabel,
                    fontSize = 10.5.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp,
                    color = colors.textPrimary
                )
            }
        }
    }
}

@Composable
private fun BottomNavBar(
    selectedTab: Int,
    onTabSelected: (Int) -> Unit
) {
    val colors = LocalAppColors.current

    Column(modifier = Modifier.fillMaxWidth()) {
        HorizontalDivider(thickness = 1.dp, color = colors.border)
        NavigationBar(
            containerColor = colors.surface,
            tonalElevation = 0.dp
        ) {
            val navItems = listOf(
                Triple(0, "Monitor", Icons.Outlined.Speed),
                Triple(1, "Debloat", Icons.Outlined.Tune),
                Triple(2, "Restorable", Icons.Outlined.Restore)
            )
            navItems.forEach { (index, label, icon) ->
                val isSelected = selectedTab == index
                val iconScale by animateFloatAsState(
                    targetValue = if (isSelected) 1.08f else 1.0f,
                    animationSpec = tween(durationMillis = 180, easing = FastOutSlowInEasing),
                    label = "navIconScale"
                )
                NavigationBarItem(
                    selected = isSelected,
                    onClick = { onTabSelected(index) },
                    icon = {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            modifier = Modifier.graphicsLayer {
                                scaleX = iconScale
                                scaleY = iconScale
                            }
                        )
                    },
                    label = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            AnimatedVisibility(
                                visible = isSelected,
                                enter = scaleIn(tween(180)) + fadeIn(tween(150)),
                                exit = scaleOut(tween(120)) + fadeOut(tween(100))
                            ) {
                                StatusDot(color = colors.signalRed, size = 4.dp)
                            }
                            Text(
                                text = label,
                                fontSize = 11.5.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            )
                        }
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = colors.onAccentPrimary,
                        selectedTextColor = colors.textPrimary,
                        unselectedIconColor = colors.textMuted,
                        unselectedTextColor = colors.textMuted,
                        indicatorColor = colors.accentPrimary
                    )
                )
            }
        }
    }
}

@Composable
private fun SearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    onSearchDismiss: () -> Unit
) {
    val colors = LocalAppColors.current

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clip(CircleShape)
            .background(colors.surface)
            .border(1.dp, colors.border, CircleShape)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(
            imageVector = Icons.Outlined.Search,
            contentDescription = null,
            tint = colors.textSecondary,
            modifier = Modifier.size(18.dp)
        )

        Box(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.CenterStart
        ) {
            if (query.isEmpty()) {
                Text(
                    text = "Search packages & processes...",
                    color = colors.textMuted,
                    fontSize = 13.sp,
                    fontFamily = FontFamily.Monospace,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            BasicTextField(
                value = query,
                onValueChange = onQueryChange,
                singleLine = true,
                textStyle = TextStyle(
                    color = colors.textPrimary,
                    fontSize = 13.5.sp,
                    fontFamily = FontFamily.Monospace
                ),
                cursorBrush = SolidColor(colors.signalRed),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(
                    onSearch = { onSearchDismiss() },
                    onDone = { onSearchDismiss() }
                ),
                modifier = Modifier.fillMaxWidth()
            )
        }

        if (query.isNotEmpty()) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .clickable(
                        role = Role.Button,
                        onClickLabel = "Clear search"
                    ) {
                        onQueryChange("")
                        onSearchDismiss()
                    },
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(colors.surfaceElevated),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Close,
                        contentDescription = "Clear search",
                        tint = colors.textPrimary,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun MonitorChipsRow(
    selectedFilter: Int,
    totalCount: Int,
    activeCount: Int,
    backgroundCount: Int,
    onFilterSelected: (Int) -> Unit
) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        item {
            FilterChipPill(
                label = "All Running",
                count = totalCount,
                isSelected = selectedFilter == 0,
                onClick = { onFilterSelected(0) }
            )
        }
        item {
            FilterChipPill(
                label = "Active UI",
                count = activeCount,
                isSelected = selectedFilter == 1,
                onClick = { onFilterSelected(1) }
            )
        }
        item {
            FilterChipPill(
                label = "Background",
                count = backgroundCount,
                isSelected = selectedFilter == 2,
                onClick = { onFilterSelected(2) }
            )
        }
    }
}

@Composable
private fun FilterChipsRow(
    selectedFilter: SafetyLevel?,
    totalCount: Int,
    safeCount: Int,
    cautionCount: Int,
    userCount: Int,
    onFilterSelected: (SafetyLevel?) -> Unit
) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        item {
            FilterChipPill(
                label = "All",
                count = totalCount,
                isSelected = selectedFilter == null,
                onClick = { onFilterSelected(null) }
            )
        }
        item {
            FilterChipPill(
                label = "Safe",
                count = safeCount,
                isSelected = selectedFilter == SafetyLevel.SAFE_DEBLOAT,
                onClick = { onFilterSelected(SafetyLevel.SAFE_DEBLOAT) }
            )
        }
        item {
            FilterChipPill(
                label = "Optional",
                count = cautionCount,
                isSelected = selectedFilter == SafetyLevel.CAUTION,
                onClick = { onFilterSelected(SafetyLevel.CAUTION) }
            )
        }
        item {
            FilterChipPill(
                label = "User",
                count = userCount,
                isSelected = selectedFilter == SafetyLevel.USER_APP,
                onClick = { onFilterSelected(SafetyLevel.USER_APP) }
            )
        }
    }
}

@Composable
private fun FilterChipPill(
    label: String,
    count: Int,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val colors = LocalAppColors.current
    val bgColor by animateColorAsState(
        targetValue = if (isSelected) colors.accentPrimary else colors.surface,
        animationSpec = tween(durationMillis = 160),
        label = "chipBg"
    )
    val borderColor by animateColorAsState(
        targetValue = if (isSelected) colors.accentPrimary else colors.border,
        animationSpec = tween(durationMillis = 160),
        label = "chipBorder"
    )
    val labelColor by animateColorAsState(
        targetValue = if (isSelected) colors.onAccentPrimary else colors.textPrimary,
        animationSpec = tween(durationMillis = 160),
        label = "chipLabel"
    )
    val countColor by animateColorAsState(
        targetValue = if (isSelected) colors.onAccentPrimary.copy(alpha = 0.75f) else colors.textMuted,
        animationSpec = tween(durationMillis = 160),
        label = "chipCount"
    )

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier
            .heightIn(min = 38.dp)
            .clip(CircleShape)
            .background(bgColor)
            .border(
                width = 1.dp,
                color = borderColor,
                shape = CircleShape
            )
            .semantics { selected = isSelected }
            .clickable(role = Role.Tab, onClick = onClick)
            .padding(horizontal = 13.dp, vertical = 7.dp)
    ) {
        AnimatedVisibility(
            visible = isSelected,
            enter = scaleIn(tween(160)) + fadeIn(tween(140)),
            exit = scaleOut(tween(110)) + fadeOut(tween(100))
        ) {
            StatusDot(color = colors.signalRed, size = 5.dp)
        }
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = labelColor
        )
        Text(
            text = "$count",
            fontSize = 11.sp,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            color = countColor
        )
    }
}

@Composable
private fun ShizukuStatusBanner(
    tag: String,
    title: String,
    description: String,
    actionLabel: String,
    isWarning: Boolean,
    onAction: () -> Unit
) {
    val colors = LocalAppColors.current
    val bgColor = if (isWarning) colors.signalRedSubtle else colors.surface
    val borderColor = if (isWarning) colors.signalRed.copy(alpha = 0.45f) else colors.border
    val dotColor = if (isWarning) colors.signalRed else colors.cautionText

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(bgColor)
            .border(1.dp, borderColor, RoundedCornerShape(20.dp))
            .padding(horizontal = 14.dp, vertical = 13.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    StatusDot(color = dotColor, size = 6.dp)
                    Text(
                        text = tag,
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.2.sp,
                        color = if (isWarning) colors.signalRedText else colors.textSecondary
                    )
                }
                Text(
                    text = title,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary
                )
                Text(
                    text = description,
                    fontSize = 11.5.sp,
                    color = colors.textSecondary,
                    lineHeight = 15.sp
                )
            }

            Button(
                onClick = onAction,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isWarning) colors.signalRed else colors.accentPrimary,
                    contentColor = if (isWarning) Color.White else colors.onAccentPrimary
                ),
                shape = CircleShape,
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                modifier = Modifier.heightIn(min = 38.dp)
            ) {
                Text(
                    text = actionLabel,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun EmptyStateCard(
    isOfflineMonitor: Boolean,
    onTapBackground: () -> Unit
) {
    val colors = LocalAppColors.current
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onTapBackground
            )
            .padding(top = 12.dp),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(colors.surface)
                .border(1.dp, colors.border, RoundedCornerShape(24.dp))
                .dotMatrixBackground(dotColor = colors.dotGrid.copy(alpha = 0.5f))
                .padding(horizontal = 24.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = if (isOfflineMonitor) Icons.Outlined.Memory else Icons.Outlined.SearchOff,
                contentDescription = null,
                tint = if (isOfflineMonitor) colors.signalRedText else colors.textMuted,
                modifier = Modifier.size(28.dp)
            )
            Text(
                text = if (isOfflineMonitor) "TELEMETRY // PAUSED" else "NO PACKAGES MATCH",
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.4.sp,
                color = colors.textPrimary
            )
            Text(
                text = if (isOfflineMonitor) {
                    "Start Shizuku to inspect live processes and memory usage."
                } else {
                    "Try clearing your search query or switching category filters."
                },
                fontSize = 12.5.sp,
                color = colors.textSecondary,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun NothingSnackbar(message: String) {
    val colors = LocalAppColors.current
    Row(
        modifier = Modifier
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(colors.surfaceElevated)
            .border(1.dp, colors.border, RoundedCornerShape(16.dp))
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        StatusDot(color = colors.signalRed, size = 6.dp)
        Text(
            text = message,
            color = colors.textPrimary,
            fontSize = 13.sp,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Medium
        )
    }
}
