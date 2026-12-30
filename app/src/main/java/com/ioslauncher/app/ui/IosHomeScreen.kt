package com.ioslauncher.app.ui

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ioslauncher.app.model.AppCategory
import com.ioslauncher.app.model.AppInfo
import com.ioslauncher.app.model.IosNotification
import com.ioslauncher.app.model.ShortcutType
import com.ioslauncher.app.model.SystemStatus

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun IosHomeScreen(
    apps: List<AppInfo>,
    status: SystemStatus,
    notifications: List<IosNotification>,
    bannerNotification: IosNotification?,
    showDynamicIsland: Boolean,
    showLabels: Boolean,
    isDefaultLauncher: Boolean,
    onSetDefaultLauncher: () -> Unit,
    onAppClick: (AppInfo) -> Unit,
    onPullDownNotifications: () -> Unit,
    onPullDownControlCenter: () -> Unit,
    onOpenSearch: () -> Unit,
    onOpenLockScreen: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val badgeCounts = remember(notifications) { notificationBadgeMap(notifications) }

    val dockApps = remember(apps) {
        val preferred = listOf("dialer", "phone", "mms", "message", "chrome", "browser", "camera", "whatsapp")
        val picked = mutableListOf<AppInfo>()
        for (keyword in preferred) {
            if (picked.size >= 4) break
            val match = apps.firstOrNull {
                !it.isSystemShortcut &&
                    it !in picked &&
                    (it.packageName.lowercase().contains(keyword) || it.label.lowercase().contains(keyword))
            }
            if (match != null) picked.add(match)
        }
        val remaining = apps.filter { !it.isSystemShortcut && it !in picked }
        while (picked.size < 4 && remaining.isNotEmpty()) {
            picked.add(remaining[picked.size % remaining.size])
        }
        picked.take(4)
    }

    val homeApps = remember(apps, dockApps) {
        apps.filter { it !in dockApps }
    }

    // Page 0 shows widgets + 16 apps; subsequent pages show 24 apps each; last page is App Library
    val page0Apps = remember(homeApps) { homeApps.take(16) }
    val otherPages = remember(homeApps) {
        homeApps.drop(16).chunked(24)
    }
    val totalPages = 1 + otherPages.size + 1 // Page0 + otherPages + App Library
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { totalPages })
    val screenWidthDp = LocalConfiguration.current.screenWidthDp

    Box(
        modifier = modifier
            .fillMaxSize()
            .pointerInput(screenWidthDp) {
                var totalDragY = 0f
                var startX = 0f
                detectVerticalDragGestures(
                    onDragStart = { offset ->
                        totalDragY = 0f
                        startX = offset.x
                    },
                    onVerticalDrag = { _, dragAmount ->
                        totalDragY += dragAmount
                    },
                    onDragEnd = {
                        if (totalDragY > 110f) {
                            val half = size.width * 0.6f
                            if (startX > half) {
                                onPullDownControlCenter()
                            } else {
                                onPullDownNotifications()
                            }
                        } else if (totalDragY < -110f) {
                            onOpenSearch()
                        }
                    }
                )
            }
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Authentic iOS Status Bar + Dynamic Island
            IosStatusBar(
                status = status,
                showDynamicIsland = showDynamicIsland,
                bannerNotification = bannerNotification,
                onLeftSideClick = onPullDownNotifications,
                onRightSideClick = onPullDownControlCenter
            )

            // Subtle banner ONLY if not yet set as default Home launcher on Honor X8d
            if (!isDefaultLauncher) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 4.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(IosColors.SystemBlue.copy(alpha = 0.88f))
                        .clickable { onSetDefaultLauncher() }
                        .padding(horizontal = 14.dp, vertical = 9.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "اضغط هنا لتعيين iOS Launcher كشاشة رئيسية افتراضية",
                        color = Color.White,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center
                    )
                }
            }

            // Main horizontal pager (Home pages + App Library)
            HorizontalPager(
                state = pagerState,
                beyondViewportPageCount = 1,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) { pageIndex ->
                when {
                    pageIndex == 0 -> {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(top = 8.dp)
                        ) {
                            IosTopWidgetsRow(status = status)
                            Spacer(modifier = Modifier.height(18.dp))
                            IosAppGrid(
                                apps = page0Apps,
                                showLabels = showLabels,
                                badgeCounts = badgeCounts,
                                onAppClick = onAppClick,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    pageIndex == totalPages - 1 -> {
                        IosAppLibraryPage(
                            apps = apps.filter { !it.isSystemShortcut },
                            onAppClick = onAppClick,
                            onSearchClick = onOpenSearch
                        )
                    }

                    else -> {
                        val pageApps = otherPages.getOrNull(pageIndex - 1).orEmpty()
                        IosAppGrid(
                            apps = pageApps,
                            showLabels = showLabels,
                            badgeCounts = badgeCounts,
                            onAppClick = onAppClick,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(top = 14.dp)
                        )
                    }
                }
            }

            // Search Pill & Page Dots (authentic iOS 18 style)
            if (pagerState.currentPage < totalPages - 1) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(Color.White.copy(alpha = 0.22f))
                            .border(
                                width = 0.6.dp,
                                color = Color.White.copy(alpha = 0.25f),
                                shape = RoundedCornerShape(20.dp)
                            )
                            .clickable { onOpenSearch() }
                            .padding(horizontal = 14.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = "Search",
                            tint = Color.White,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = "Search",
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                // Page Indicator Dots
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(totalPages) { i ->
                        val active = pagerState.currentPage == i
                        Box(
                            modifier = Modifier
                                .padding(horizontal = 4.dp)
                                .size(if (active) 7.dp else 6.dp)
                                .clip(CircleShape)
                                .background(
                                    if (active) Color.White else Color.White.copy(alpha = 0.35f)
                                )
                        )
                    }
                }
            }

            // Translucent frosted iOS Dock
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(86.dp)
                        .clip(RoundedCornerShape(32.dp))
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = 0.28f),
                                    Color.White.copy(alpha = 0.16f)
                                )
                            )
                        )
                        .border(
                            width = 0.75.dp,
                            color = Color.White.copy(alpha = 0.26f),
                            shape = RoundedCornerShape(32.dp)
                        )
                        .padding(horizontal = 14.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    dockApps.forEach { app ->
                        IosAppIconTile(
                            app = app,
                            iconSize = 58.dp,
                            showLabel = false,
                            badgeCount = badgeCounts[app.packageName] ?: 0,
                            onClick = { onAppClick(app) }
                        )
                    }
                    if (dockApps.isEmpty()) {
                        Text(
                            text = "Loading apps...",
                            color = Color.White.copy(alpha = 0.8f),
                            fontSize = 13.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun IosAppGrid(
    apps: List<AppInfo>,
    showLabels: Boolean,
    badgeCounts: Map<String, Int>,
    onAppClick: (AppInfo) -> Unit,
    modifier: Modifier = Modifier
) {
    val rows = remember(apps) { apps.chunked(4) }
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        rows.forEach { rowApps ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                rowApps.forEach { app ->
                    Box(
                        modifier = Modifier.weight(1f),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        IosAppIconTile(
                            app = app,
                            iconSize = 60.dp,
                            showLabel = showLabels,
                            badgeCount = badgeCounts[app.packageName] ?: 0,
                            onClick = { onAppClick(app) }
                        )
                    }
                }
                repeat(4 - rowApps.size) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
fun IosAppIconTile(
    app: AppInfo,
    iconSize: Dp = 60.dp,
    showLabel: Boolean = true,
    badgeCount: Int = 0,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clickable(onClick = onClick)
            .padding(horizontal = 2.dp)
    ) {
        Box(contentAlignment = Alignment.TopEnd) {
            Box(
                modifier = Modifier
                    .size(iconSize)
                    .clip(IosIconShape)
                    .background(
                        when {
                            app.shortcutType == ShortcutType.LOCK_SCREEN ->
                                Brush.linearGradient(listOf(Color(0xFF1E293B), Color(0xFF0F172A)))
                            app.shortcutType == ShortcutType.SETTINGS ->
                                Brush.linearGradient(listOf(Color(0xFF8E8E93), Color(0xFF48484A)))
                            else ->
                                Brush.linearGradient(listOf(Color.White.copy(alpha = 0.22f), Color.White.copy(alpha = 0.12f)))
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                when {
                    app.shortcutType == ShortcutType.LOCK_SCREEN -> Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = app.label,
                        tint = Color.White,
                        modifier = Modifier.size(iconSize * 0.48f)
                    )
                    app.shortcutType == ShortcutType.SETTINGS -> Icon(
                        imageVector = Icons.Rounded.Settings,
                        contentDescription = app.label,
                        tint = Color.White,
                        modifier = Modifier.size(iconSize * 0.52f)
                    )
                    app.icon != null -> Image(
                        bitmap = app.icon,
                        contentDescription = app.label,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    else -> Icon(
                        imageVector = Icons.Rounded.Apps,
                        contentDescription = app.label,
                        tint = Color.White,
                        modifier = Modifier.size(iconSize * 0.5f)
                    )
                }
            }

            // Authentic iOS Red Notification Badge
            if (badgeCount > 0) {
                Box(
                    modifier = Modifier
                        .padding(top = 0.dp, end = 0.dp)
                        .size(if (badgeCount > 9) 22.dp else 20.dp)
                        .clip(CircleShape)
                        .background(IosColors.SystemRed),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (badgeCount > 99) "99+" else badgeCount.toString(),
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        if (showLabel) {
            Spacer(modifier = Modifier.height(5.dp))
            Text(
                text = app.label,
                color = Color.White,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                modifier = Modifier.width(iconSize + 14.dp)
            )
        }
    }
}

@Composable
fun IosAppLibraryPage(
    apps: List<AppInfo>,
    onAppClick: (AppInfo) -> Unit,
    onSearchClick: () -> Unit
) {
    val grouped = remember(apps) {
        apps.groupBy { it.category }
            .filterValues { it.isNotEmpty() }
            .entries
            .sortedByDescending { it.value.size }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 18.dp, vertical = 12.dp)
    ) {
        // App Library Search Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(Color.White.copy(alpha = 0.22f))
                .clickable { onSearchClick() }
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Search,
                contentDescription = null,
                tint = Color.White.copy(alpha = 0.85f),
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "App Library",
                color = Color.White.copy(alpha = 0.9f),
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(grouped) { (category, catApps) ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .size(152.dp)
                            .iosGlassCard(
                                cornerRadius = 28.dp,
                                fillColor = Color.White.copy(alpha = 0.18f),
                                borderAlpha = 0.22f
                            )
                            .padding(14.dp)
                    ) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                catApps.getOrNull(0)?.let { app ->
                                    MiniAppIcon(app = app, onClick = { onAppClick(app) }, modifier = Modifier.weight(1f))
                                }
                                catApps.getOrNull(1)?.let { app ->
                                    MiniAppIcon(app = app, onClick = { onAppClick(app) }, modifier = Modifier.weight(1f))
                                } ?: Spacer(modifier = Modifier.weight(1f))
                            }
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                catApps.getOrNull(2)?.let { app ->
                                    MiniAppIcon(app = app, onClick = { onAppClick(app) }, modifier = Modifier.weight(1f))
                                } ?: Spacer(modifier = Modifier.weight(1f))
                                catApps.getOrNull(3)?.let { app ->
                                    MiniAppIcon(app = app, onClick = { onAppClick(app) }, modifier = Modifier.weight(1f))
                                } ?: Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = category.title,
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun MiniAppIcon(
    app: AppInfo,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .clip(IosIconShape)
            .background(Color.White.copy(alpha = 0.2f))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        if (app.icon != null) {
            Image(
                bitmap = app.icon,
                contentDescription = app.label,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Icon(
                imageVector = Icons.Rounded.Apps,
                contentDescription = app.label,
                tint = Color.White,
                modifier = Modifier.size(26.dp)
            )
        }
    }
}

private fun notificationBadgeMap(notifications: List<IosNotification>): Map<String, Int> {
    return notifications.groupingBy { it.packageName }.eachCount()
}
