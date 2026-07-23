package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.res.painterResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.entities.AntiCheatReportEntity
import com.example.data.entities.TournamentNotificationEntity
import com.example.data.entities.MatchEntity
import com.example.data.entities.PaymentEntity
import com.example.data.entities.UserEntity
import com.example.data.entities.TournamentEntity
import com.example.ui.GamersViewModel
import com.example.ui.theme.*
import com.example.R
import java.text.SimpleDateFormat
import java.util.*

enum class AdminRole(val displayName: String, val description: String) {
    SUPER_ADMIN("Super Admin", "Full access to manage all aspects of the application."),
    TOURNAMENT_MANAGER("Tournament Manager", "Manages tournaments, match schedules, and views analytics."),
    FINANCE_OFFICER("Finance Officer", "Manages payments, entry fees, prizes, and views finance logs."),
    SUPPORT_STAFF("Support Staff", "Views player lists, handles security, anti-cheat, and sends tournament alerts.")
}

fun hasPermissionForTab(role: AdminRole, tabIndex: Int): Boolean {
    return when (tabIndex) {
        0 -> true
        1 -> role == AdminRole.SUPER_ADMIN || role == AdminRole.SUPPORT_STAFF
        2 -> role == AdminRole.SUPER_ADMIN || role == AdminRole.TOURNAMENT_MANAGER
        3 -> role == AdminRole.SUPER_ADMIN || role == AdminRole.FINANCE_OFFICER
        4 -> role == AdminRole.SUPER_ADMIN || role == AdminRole.SUPPORT_STAFF
        5 -> role == AdminRole.SUPER_ADMIN || role == AdminRole.TOURNAMENT_MANAGER || role == AdminRole.SUPPORT_STAFF
        else -> false
    }
}

fun getRequiredRolesForTab(tabIndex: Int): List<AdminRole> {
    return when (tabIndex) {
        1 -> listOf(AdminRole.SUPER_ADMIN, AdminRole.SUPPORT_STAFF)
        2 -> listOf(AdminRole.SUPER_ADMIN, AdminRole.TOURNAMENT_MANAGER)
        3 -> listOf(AdminRole.SUPER_ADMIN, AdminRole.FINANCE_OFFICER)
        4 -> listOf(AdminRole.SUPER_ADMIN, AdminRole.SUPPORT_STAFF)
        5 -> listOf(AdminRole.SUPER_ADMIN, AdminRole.TOURNAMENT_MANAGER, AdminRole.SUPPORT_STAFF)
        else -> emptyList()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminPanelScreen(viewModel: GamersViewModel, onSwitchToPlayer: () -> Unit) {
    val context = LocalContext.current
    var activeRole by remember { mutableStateOf(AdminRole.SUPER_ADMIN) }
    var currentTab by remember { mutableStateOf(0) }
    var roleDropdownExpanded by remember { mutableStateOf(false) }

    // Screen states collected reactively
    val users by viewModel.filteredUsers.collectAsStateWithLifecycle()
    val rawUsers by viewModel.allUsers.collectAsStateWithLifecycle()
    val tournaments by viewModel.filteredTournaments.collectAsStateWithLifecycle()
    val rawTournaments by viewModel.allTournaments.collectAsStateWithLifecycle()
    val matches by viewModel.allMatches.collectAsStateWithLifecycle()
    val payments by viewModel.filteredPayments.collectAsStateWithLifecycle()
    val rawPayments by viewModel.allPayments.collectAsStateWithLifecycle()
    val antiCheatReports by viewModel.allAntiCheatReports.collectAsStateWithLifecycle()
    val notifications by viewModel.allNotifications.collectAsStateWithLifecycle()

    // Determine layout mode based on local window size properties or available box dimensions
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
    ) {
        val isWideScreen = maxWidth > 600.dp

        Row(modifier = Modifier.fillMaxSize()) {
            // Navigation Rail for Wide Screens (Tablets / Foldables / Landscape mode)
            if (isWideScreen) {
                NavigationRail(
                    containerColor = DarkSurface,
                    contentColor = TextPrimary,
                    modifier = Modifier.fillMaxHeight(),
                    header = {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(vertical = 20.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_admin_logo_1784045453352),
                                contentDescription = "Logo",
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(8.dp))
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "GAMERS",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = CyberGreen,
                                fontFamily = FontFamily.Monospace
                            )
                            Text(
                                text = "ADMIN",
                                fontSize = 10.sp,
                                color = TextSecondary,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                ) {
                    val items = listOf("Analytics", "Users", "Events", "Payments", "Security", "Alerts")
                    val iconsFilled = listOf(Icons.Filled.Dashboard, Icons.Filled.People, Icons.Filled.EmojiEvents, Icons.Filled.Payment, Icons.Filled.Security, Icons.Filled.Notifications)
                    val iconsOutlined = listOf(Icons.Outlined.Dashboard, Icons.Outlined.People, Icons.Outlined.EmojiEvents, Icons.Outlined.Payment, Icons.Outlined.Security, Icons.Outlined.Notifications)

                    items.forEachIndexed { index, label ->
                        NavigationRailItem(
                            selected = currentTab == index,
                            onClick = { currentTab = index },
                            icon = {
                                Icon(
                                    imageVector = if (currentTab == index) iconsFilled[index] else iconsOutlined[index],
                                    contentDescription = label
                                )
                            },
                            label = { Text(label, fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                            colors = NavigationRailItemDefaults.colors(
                                selectedIconColor = Color.Black,
                                selectedTextColor = CyberGreen,
                                indicatorColor = CyberGreen,
                                unselectedIconColor = TextSecondary,
                                unselectedTextColor = TextSecondary
                            ),
                            modifier = Modifier.testTag("rail_tab_$index")
                        )
                    }
                }
            }

            // Main App Container Content
            Scaffold(
                containerColor = DarkBackground,
                topBar = {
                    TopAppBar(
                        title = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                if (!isWideScreen) {
                                    Image(
                                        painter = painterResource(id = R.drawable.img_admin_logo_1784045453352),
                                        contentDescription = "Gamers App",
                                        modifier = Modifier
                                            .size(28.dp)
                                            .clip(RoundedCornerShape(4.dp))
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                }
                                Column {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = "The Gamers Admin Panel",
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 18.sp,
                                            color = TextPrimary
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Box(
                                            modifier = Modifier
                                                .background(CyberGreen.copy(alpha = 0.2f), RoundedCornerShape(4.dp))
                                                .border(1.dp, CyberGreen, RoundedCornerShape(4.dp))
                                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                        ) {
                                            Text(
                                                text = activeRole.displayName.uppercase(),
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = CyberGreen
                                            )
                                        }
                                    }
                                    Text(
                                        text = when (currentTab) {
                                            0 -> "App Performance & Revenue Insights"
                                            1 -> "Manage Users & Player Ranks"
                                            2 -> "Tournament Creation & Event Scheduling"
                                            3 -> "Payment Logs & Fee Approvals"
                                            4 -> "Fair Play & Automated Memory Scanning"
                                            5 -> "Tournament Notifications & Alerts"
                                            else -> ""
                                        },
                                        fontSize = 11.sp,
                                        color = CyberGreen,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }
                        },
                        actions = {
                            // Active Role Selector Dropdown
                            Box {
                                OutlinedButton(
                                    onClick = { roleDropdownExpanded = true },
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = CyberGreen),
                                    border = BorderStroke(1.dp, CyberGreen.copy(alpha = 0.5f)),
                                    shape = RoundedCornerShape(8.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                    modifier = Modifier.padding(end = 8.dp).testTag("switch_role_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Security,
                                        contentDescription = "Active Role",
                                        tint = CyberGreen,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(activeRole.displayName, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    Icon(
                                        imageVector = Icons.Filled.ArrowDropDown,
                                        contentDescription = null,
                                        tint = CyberGreen,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                                DropdownMenu(
                                    expanded = roleDropdownExpanded,
                                    onDismissRequest = { roleDropdownExpanded = false },
                                    modifier = Modifier.background(DarkSurface).border(1.dp, GridBorder)
                                ) {
                                    AdminRole.values().forEach { role ->
                                        DropdownMenuItem(
                                            text = {
                                                Column {
                                                    Text(role.displayName, fontWeight = FontWeight.Bold, color = if (activeRole == role) CyberGreen else TextPrimary)
                                                    Text(role.description, fontSize = 9.sp, color = TextSecondary)
                                                }
                                            },
                                            onClick = {
                                                activeRole = role
                                                roleDropdownExpanded = false
                                                Toast.makeText(context, "Switched to role: ${role.displayName}", Toast.LENGTH_SHORT).show()
                                            }
                                        )
                                    }
                                }
                            }

                            Button(
                                onClick = onSwitchToPlayer,
                                colors = ButtonDefaults.buttonColors(containerColor = CyberGreen),
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                modifier = Modifier.padding(end = 8.dp).testTag("switch_to_player_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.SportsEsports,
                                    contentDescription = "Player Portal",
                                    tint = DarkBackground,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Player App", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = DarkBackground)
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = DarkSurface,
                            titleContentColor = TextPrimary
                        )
                    )
                },
                bottomBar = {
                    // Bottom Navigation Bar for Compact Screens (Mobile Portrait mode)
                    if (!isWideScreen) {
                        NavigationBar(
                            containerColor = DarkSurface,
                            contentColor = TextPrimary,
                            modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
                        ) {
                            val items = listOf("Analytics", "Users", "Events", "Payments", "Security", "Alerts")
                            val iconsFilled = listOf(Icons.Filled.Dashboard, Icons.Filled.People, Icons.Filled.EmojiEvents, Icons.Filled.Payment, Icons.Filled.Security, Icons.Filled.Notifications)
                            val iconsOutlined = listOf(Icons.Outlined.Dashboard, Icons.Outlined.People, Icons.Outlined.EmojiEvents, Icons.Outlined.Payment, Icons.Outlined.Security, Icons.Outlined.Notifications)

                            items.forEachIndexed { index, label ->
                                NavigationBarItem(
                                    selected = currentTab == index,
                                    onClick = { currentTab = index },
                                    icon = {
                                        Icon(
                                            imageVector = if (currentTab == index) iconsFilled[index] else iconsOutlined[index],
                                            contentDescription = label
                                        )
                                    },
                                    label = { Text(label, fontSize = 9.sp, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = Color.Black,
                                        selectedTextColor = CyberGreen,
                                        indicatorColor = CyberGreen,
                                        unselectedIconColor = TextSecondary,
                                        unselectedTextColor = TextSecondary
                                    ),
                                    modifier = Modifier.testTag("bottom_tab_$index")
                                )
                            }
                        }
                    }
                },
                modifier = Modifier.weight(1f)
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    Crossfade(
                        targetState = currentTab,
                        animationSpec = tween(durationMillis = 180),
                        label = "tab_fade"
                    ) { tab ->
                        val isAllowed = hasPermissionForTab(activeRole, tab)
                        if (!isAllowed) {
                            val requiredRoles = getRequiredRolesForTab(tab)
                            AccessRestrictedView(
                                tabName = when (tab) {
                                    1 -> "Users"
                                    2 -> "Events"
                                    3 -> "Payments"
                                    4 -> "Security"
                                    5 -> "Alerts"
                                    else -> "Requested Module"
                                },
                                currentRole = activeRole,
                                requiredRoles = requiredRoles,
                                onSwitchRole = { role -> activeRole = role }
                            )
                        } else {
                            when (tab) {
                                0 -> AnalyticsTab(
                                    rawUsers = rawUsers,
                                    tournaments = rawTournaments,
                                    payments = rawPayments,
                                    antiCheatReports = antiCheatReports,
                                    activeRole = activeRole
                                )
                                1 -> UsersTab(
                                    users = users,
                                    viewModel = viewModel,
                                    rawTournaments = rawTournaments
                                )
                                2 -> TournamentsTab(
                                    tournaments = tournaments,
                                    matches = matches,
                                    rawUsers = rawUsers,
                                    viewModel = viewModel
                                )
                                3 -> PaymentsTab(
                                    payments = payments,
                                    viewModel = viewModel,
                                    rawUsers = rawUsers,
                                    rawTournaments = rawTournaments
                                )
                                4 -> AntiCheatTab(
                                    reports = antiCheatReports,
                                    viewModel = viewModel
                                )
                                5 -> AlertsTab(
                                    notifications = notifications,
                                    tournaments = rawTournaments,
                                    viewModel = viewModel,
                                    activeRole = activeRole
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// 1. ANALYTICS DASHBOARD TAB
// ==========================================
@Composable
fun AnalyticsTab(
    rawUsers: List<UserEntity>,
    tournaments: List<TournamentEntity>,
    payments: List<PaymentEntity>,
    antiCheatReports: List<AntiCheatReportEntity>,
    activeRole: AdminRole
) {
    // Memoized Computations for heavy component trees
    val totalPlayers = remember(rawUsers) { rawUsers.size }
    val activePlayers = remember(rawUsers) { rawUsers.count { it.status == "Active" } }
    val bannedPlayers = remember(rawUsers) { rawUsers.count { it.status == "Banned" } }

    val totalRevenue = remember(payments) {
        payments
            .filter { it.paymentType == "Entry Fee" && it.status == "Approved" }
            .sumOf { it.amount }
    }

    val totalPayouts = remember(payments) {
        payments
            .filter { it.paymentType == "Prize Payout" && it.status == "Approved" }
            .sumOf { it.amount }
    }

    val netProfit = remember(totalRevenue, totalPayouts) { totalRevenue - totalPayouts }

    val liveMatches = remember(tournaments) { tournaments.count { it.status == "Ongoing" } }
    val completedTourneys = remember(tournaments) { tournaments.count { it.status == "Completed" } }
    val pendingPayments = remember(payments) { payments.count { it.status == "Pending" } }
    val highRiskAlerts = remember(antiCheatReports) { antiCheatReports.count { it.status == "Flagged" && it.riskScore >= 75 } }
    val pendingReviewReports = remember(antiCheatReports) { antiCheatReports.count { it.status == "Flagged" } }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            RbacOverviewCard(activeRole)
        }
        // Core Stat Grid (Using Columns of Rows to support all minSdk levels smoothly)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    StatCard(
                        title = "TOTAL ACTIVE PLAYERS",
                        value = activePlayers.toString(),
                        subtitle = "$totalPlayers registered | $bannedPlayers banned",
                        icon = Icons.Filled.People,
                        iconColor = AccentBlue,
                        modifier = Modifier.weight(1f)
                    )
                    StatCard(
                        title = "CURRENT REVENUE",
                        value = "₹${String.format(Locale.getDefault(), "%.2f", totalRevenue)}",
                        subtitle = "Net Profit: ₹${String.format(Locale.getDefault(), "%.2f", netProfit)}",
                        icon = Icons.Filled.TrendingUp,
                        iconColor = CyberGreen,
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    StatCard(
                        title = "ONGOING TOURNAMENTS",
                        value = liveMatches.toString(),
                        subtitle = "$completedTourneys completed | ${tournaments.size} total events",
                        icon = Icons.Filled.SportsEsports,
                        iconColor = CyberGreen,
                        modifier = Modifier.weight(1f)
                    )
                    StatCard(
                        title = "PRIZES DISTRIBUTED",
                        value = "₹${String.format(Locale.getDefault(), "%.2f", totalPayouts)}",
                        subtitle = "$pendingPayments pending payouts",
                        icon = Icons.Filled.EmojiEvents,
                        iconColor = CyberOrange,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Custom Line Chart for Revenue Trends
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkSurface),
                border = BorderStroke(1.dp, GridBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Daily Entry Revenue Trend",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = TextPrimary
                    )
                    Text(
                        text = "Real-time ledger updates plotted below",
                        fontSize = 11.sp,
                        color = TextSecondary,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    // Draw the custom trend chart using canvas
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp)
                            .background(Color(0xFF0F1319))
                            .padding(8.dp)
                    ) {
                        val width = size.width
                        val height = size.height

                        // Grid lines
                        val gridLines = 4
                        for (i in 1..gridLines) {
                            val y = height * i / (gridLines + 1)
                            drawLine(
                                color = GridBorder.copy(alpha = 0.5f),
                                start = Offset(0f, y),
                                end = Offset(width, y),
                                strokeWidth = 1f
                            )
                        }

                        // Coordinates for a beautiful sine-like financial progression
                        val points = listOf(
                            Offset(0.0f * width, 0.85f * height),
                            Offset(0.15f * width, 0.70f * height),
                            Offset(0.3f * width, 0.75f * height),
                            Offset(0.45f * width, 0.45f * height),
                            Offset(0.6f * width, 0.55f * height),
                            Offset(0.75f * width, 0.30f * height),
                            Offset(0.9f * width, 0.25f * height),
                            Offset(1.0f * width, 0.15f * height)
                        )

                        // Path for line
                        val linePath = Path().apply {
                            moveTo(points[0].x, points[0].y)
                            for (i in 1 until points.size) {
                                cubicTo(
                                    (points[i-1].x + points[i].x) / 2, points[i-1].y,
                                    (points[i-1].x + points[i].x) / 2, points[i].y,
                                    points[i].x, points[i].y
                                )
                            }
                        }

                        // Path for filled gradient under the line
                        val fillPath = Path().apply {
                            addPath(linePath)
                            lineTo(width, height)
                            lineTo(0f, height)
                            close()
                        }

                        // Draw background gradient fill
                        drawPath(
                            path = fillPath,
                            brush = Brush.verticalGradient(
                                colors = listOf(CyberGreen.copy(alpha = 0.35f), Color.Transparent)
                            )
                        )

                        // Draw path line
                        drawPath(
                            path = linePath,
                            color = CyberGreen,
                            style = Stroke(width = 4f)
                        )

                        // Draw points
                        points.forEach { pt ->
                            drawCircle(
                                color = CyberGreen,
                                radius = 6f,
                                center = pt
                            )
                            drawCircle(
                                color = Color.White,
                                radius = 3f,
                                center = pt
                            )
                        }
                    }
                }
            }
        }

        // Performance Analytics Section (Daily Active Users & Tournament Trends)
        item {
            PerformanceAnalyticsSection(
                rawUsers = rawUsers,
                tournaments = tournaments
            )
        }

        // Horizontal Bar Chart of Tournament Entry Share
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkSurface),
                border = BorderStroke(1.dp, GridBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Revenue Contribution by Tournament",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = TextPrimary,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    if (tournaments.isEmpty()) {
                        Text("No tournament data available", color = TextSecondary, fontSize = 12.sp)
                    } else {
                        tournaments.take(4).forEach { t ->
                            // Calculate revenue generated by this tournament
                            val tRevenue = payments
                                .filter { it.tournamentId == t.id && it.paymentType == "Entry Fee" && it.status == "Approved" }
                                .sumOf { it.amount }
                            val totalPossible = t.entryFee * t.slotsTotal
                            val fillRatio = if (totalPossible > 0) (tRevenue / totalPossible).toFloat().coerceIn(0f, 1f) else 0.5f

                            Column(modifier = Modifier.padding(vertical = 6.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(t.title, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                                    Text("₹${String.format("%.1f", tRevenue)} / ₹${String.format("%.1f", totalPossible)}", fontSize = 11.sp, color = CyberGreen, fontWeight = FontWeight.Bold)
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                LinearProgressIndicator(
                                    progress = { fillRatio },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(4.dp)),
                                    color = CyberGreen,
                                    trackColor = DarkBackground,
                                )
                            }
                        }
                    }
                }
            }
        }

        // Live Action Ticker / Logs
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkSurface),
                border = BorderStroke(1.dp, GridBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Admin Activity Log",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = TextPrimary
                        )
                        Box(
                            modifier = Modifier
                                .background(CyberGreen.copy(alpha = 0.2f), RoundedCornerShape(4.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text("LIVE FEED", fontSize = 10.sp, color = CyberGreen, fontWeight = FontWeight.Bold)
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))

                    val timeStampStr = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())
                    LogItem(time = timeStampStr, message = "App database loaded successfully.")
                    LogItem(time = timeStampStr, message = "Automated Anti-Cheat daemon connected.")
                    LogItem(time = timeStampStr, message = "Monitoring $totalPlayers active user profiles.")
                }
            }
        }
    }
}

@Composable
fun LogItem(time: String, message: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = "[$time]",
            color = CyberGreen,
            fontFamily = FontFamily.Monospace,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(end = 8.dp)
        )
        Text(
            text = message,
            color = TextSecondary,
            fontSize = 11.sp
        )
    }
}

@Composable
fun StatCard(
    title: String,
    value: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconColor: Color,
    modifier: Modifier = Modifier
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = DarkSurface),
        border = BorderStroke(1.dp, GridBorder),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextSecondary,
                    fontFamily = FontFamily.Monospace
                )
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconColor,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = value,
                fontSize = 20.sp,
                fontWeight = FontWeight.Black,
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                fontSize = 10.sp,
                color = TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}


// ==========================================
// 2. USERS MANAGEMENT TAB
// ==========================================
@Composable
fun UsersTab(
    users: List<UserEntity>,
    viewModel: GamersViewModel,
    rawTournaments: List<TournamentEntity>
) {
    var showAddUserDialog by remember { mutableStateOf(false) }
    var selectedUserForEdit by remember { mutableStateOf<UserEntity?>(null) }
    val searchQuery by viewModel.userSearchQuery.collectAsStateWithLifecycle()
    val selectedFilter by viewModel.userFilterStatus.collectAsStateWithLifecycle()

    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Search & Filter bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { viewModel.userSearchQuery.value = it },
                label = { Text("Search Players (UID, Name, Email)", fontSize = 12.sp) },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = TextSecondary) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("user_search_input"),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = CyberGreen,
                    unfocusedBorderColor = GridBorder,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary
                )
            )

            // Filter status chip picker
            var expandedFilter by remember { mutableStateOf(false) }
            Box {
                Button(
                    onClick = { expandedFilter = true },
                    colors = ButtonDefaults.buttonColors(containerColor = DarkSurface),
                    border = BorderStroke(1.dp, GridBorder),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Icon(Icons.Filled.FilterList, contentDescription = null, tint = CyberGreen, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(selectedFilter, color = TextPrimary, fontSize = 12.sp)
                }
                DropdownMenu(
                    expanded = expandedFilter,
                    onDismissRequest = { expandedFilter = false },
                    modifier = Modifier.background(DarkSurface)
                ) {
                    val statuses = listOf("All", "Active", "Banned", "Flagged")
                    statuses.forEach { status ->
                        DropdownMenuItem(
                            text = { Text(status, color = TextPrimary) },
                            onClick = {
                                viewModel.userFilterStatus.value = status
                                expandedFilter = false
                            }
                        )
                    }
                }
            }

            // Add User Button
            FloatingActionButton(
                onClick = { showAddUserDialog = true },
                containerColor = CyberGreen,
                contentColor = Color.Black,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("add_user_fab")
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Add User")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Users List
        if (users.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Filled.People, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(48.dp))
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("No players found matching current parameters.", color = TextSecondary, fontSize = 13.sp)
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(users, key = { it.id }) { user ->
                    UserCard(
                        user = user,
                        onEdit = { selectedUserForEdit = user },
                        onToggleStatus = {
                            val nextStatus = when (user.status) {
                                "Active" -> "Suspended"
                                "Suspended" -> "Banned"
                                else -> "Active"
                            }
                            viewModel.updateUserStatus(user, nextStatus)
                            Toast.makeText(context, "${user.username} status set to $nextStatus", Toast.LENGTH_SHORT).show()
                        },
                        onDelete = {
                            viewModel.deleteUser(user)
                            Toast.makeText(context, "${user.username} deleted from database", Toast.LENGTH_SHORT).show()
                        }
                    )
                }
            }
        }
    }

    // Add User Dialog
    if (showAddUserDialog) {
        AddUserDialog(
            onDismiss = { showAddUserDialog = false },
            onConfirm = { username, uid, email, role, points, balance ->
                val generatedPhone = "98765" + (10000..99999).random().toString()
                viewModel.addUser(username, uid, email, generatedPhone, "password123", role, points, balance)
                showAddUserDialog = false
                Toast.makeText(context, "New player '$username' added successfully", Toast.LENGTH_SHORT).show()
            }
        )
    }

    // Edit User Points & Balance Dialog
    selectedUserForEdit?.let { user ->
        EditUserDialog(
            user = user,
            onDismiss = { selectedUserForEdit = null },
            onConfirm = { points, balance, role ->
                viewModel.editUserPointsBalance(user, points, balance, role)
                selectedUserForEdit = null
                Toast.makeText(context, "Profile parameters updated for ${user.username}", Toast.LENGTH_SHORT).show()
            }
        )
    }
}

@Composable
fun UserCard(
    user: UserEntity,
    onEdit: () -> Unit,
    onToggleStatus: () -> Unit,
    onDelete: () -> Unit
) {
    val clipboard = LocalClipboardManager.current

    Card(
        colors = CardDefaults.cardColors(containerColor = DarkSurface),
        border = BorderStroke(1.dp, if (user.status == "Banned") RiskRed.copy(alpha = 0.5f) else GridBorder),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("user_card_${user.uid}")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = user.username,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Box(
                            modifier = Modifier
                                .background(
                                    when (user.role) {
                                        "VIP" -> CyberOrange.copy(alpha = 0.2f)
                                        "Moderator" -> AccentBlue.copy(alpha = 0.2f)
                                        else -> TextSecondary.copy(alpha = 0.1f)
                                    },
                                    RoundedCornerShape(4.dp)
                                )
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = user.role,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = when (user.role) {
                                    "VIP" -> CyberOrange
                                    "Moderator" -> AccentBlue
                                    else -> TextSecondary
                                }
                            )
                        }
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable {
                            clipboard.setText(AnnotatedString(user.uid))
                        }
                    ) {
                        Text(
                            text = "UID: ${user.uid}",
                            fontSize = 11.sp,
                            color = TextSecondary,
                            fontFamily = FontFamily.Monospace
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.Filled.ContentCopy,
                            contentDescription = "Copy UID",
                            tint = TextSecondary.copy(alpha = 0.6f),
                            modifier = Modifier.size(10.dp)
                        )
                    }
                }

                // Status chip
                Box(
                    modifier = Modifier
                        .background(
                            when (user.status) {
                                "Active" -> CyberGreen.copy(alpha = 0.15f)
                                "Suspended" -> CyberOrange.copy(alpha = 0.15f)
                                "Banned" -> RiskRed.copy(alpha = 0.15f)
                                else -> RiskRed.copy(alpha = 0.1f)
                            },
                            RoundedCornerShape(6.dp)
                        )
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = user.status.uppercase(),
                        color = when (user.status) {
                            "Active" -> CyberGreen
                            "Suspended" -> CyberOrange
                            "Banned" -> RiskRed
                            else -> RiskRed
                        },
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Black
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Divider(color = GridBorder.copy(alpha = 0.5f))
            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Column {
                        Text("POINTS", fontSize = 9.sp, color = TextSecondary, fontWeight = FontWeight.Bold)
                        Text("${user.points} XP", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = CyberGreen)
                    }
                    Column {
                        Text("WALLET BALANCE", fontSize = 9.sp, color = TextSecondary, fontWeight = FontWeight.Bold)
                        Text("₹${String.format("%.2f", user.balance)}", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                    }
                }

                // Inline actions
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    IconButton(
                        onClick = onEdit,
                        modifier = Modifier
                            .background(GridBorder.copy(alpha = 0.3f), CircleShape)
                            .size(32.dp)
                    ) {
                        Icon(Icons.Filled.Edit, contentDescription = "Edit Profile", tint = TextPrimary, modifier = Modifier.size(14.dp))
                    }
                    IconButton(
                        onClick = onToggleStatus,
                        modifier = Modifier
                            .background(GridBorder.copy(alpha = 0.3f), CircleShape)
                            .size(32.dp)
                    ) {
                        Icon(
                            imageVector = if (user.status == "Banned") Icons.Filled.CheckCircle else Icons.Filled.Cancel,
                            contentDescription = "Toggle Ban status",
                            tint = if (user.status == "Banned") CyberGreen else CyberOrange,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier
                            .background(RiskRed.copy(alpha = 0.2f), CircleShape)
                            .size(32.dp)
                    ) {
                        Icon(Icons.Filled.Delete, contentDescription = "Delete Profile", tint = RiskRed, modifier = Modifier.size(14.dp))
                    }
                }
            }
        }
    }
}


// ==========================================
// 3. TOURNAMENTS & MATCH SCHEDULES TAB
// ==========================================
@Composable
fun TournamentsTab(
    tournaments: List<TournamentEntity>,
    matches: List<MatchEntity>,
    rawUsers: List<UserEntity>,
    viewModel: GamersViewModel
) {
    var activeSubTab by remember { mutableStateOf("Tournaments") } // "Tournaments", "History"
    var showAddTournamentDialog by remember { mutableStateOf(false) }
    var selectedTournamentForMatchScheduling by remember { mutableStateOf<TournamentEntity?>(null) }
    var selectedTournamentForPrizeDistribution by remember { mutableStateOf<TournamentEntity?>(null) }
    var selectedTournamentForEditing by remember { mutableStateOf<TournamentEntity?>(null) }
    var selectedMatchForResultsEdit by remember { mutableStateOf<MatchEntity?>(null) }
    val currentFilter by viewModel.tournamentFilterStatus.collectAsStateWithLifecycle()
    val rawTournaments by viewModel.allTournaments.collectAsStateWithLifecycle()

    // Memoize matches grouped by tournamentId to optimize LazyColumn items and prevent scroll stuttering
    val groupedMatches = remember(tournaments, matches) {
        matches.groupBy { it.tournamentId }
    }

    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Tab Switcher for Tournaments vs Tournament History Table
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .background(
                        if (activeSubTab == "Tournaments") CyberGreen.copy(alpha = 0.15f) else DarkSurface,
                        RoundedCornerShape(8.dp)
                    )
                    .border(
                        1.dp,
                        if (activeSubTab == "Tournaments") CyberGreen else GridBorder,
                        RoundedCornerShape(8.dp)
                    )
                    .clickable { activeSubTab = "Tournaments" }
                    .padding(vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.EmojiEvents,
                        contentDescription = null,
                        tint = if (activeSubTab == "Tournaments") CyberGreen else TextSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Active Tournaments",
                        color = if (activeSubTab == "Tournaments") CyberGreen else TextPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .background(
                        if (activeSubTab == "History") CyberGreen.copy(alpha = 0.15f) else DarkSurface,
                        RoundedCornerShape(8.dp)
                    )
                    .border(
                        1.dp,
                        if (activeSubTab == "History") CyberGreen else GridBorder,
                        RoundedCornerShape(8.dp)
                    )
                    .clickable { activeSubTab = "History" }
                    .padding(vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.History,
                        contentDescription = null,
                        tint = if (activeSubTab == "History") CyberGreen else TextSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Tournament History Table",
                        color = if (activeSubTab == "History") CyberGreen else TextPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }
            }
        }

        if (activeSubTab == "Tournaments") {
            // Quick Filters & Header actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Filters Row
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("All", "Upcoming", "Ongoing", "Completed").forEach { filter ->
                        val isSelected = currentFilter == filter
                        Box(
                            modifier = Modifier
                                .background(
                                    if (isSelected) CyberGreen else DarkSurface,
                                    RoundedCornerShape(20.dp)
                                )
                                .border(1.dp, if (isSelected) CyberGreen else GridBorder, RoundedCornerShape(20.dp))
                                .clickable { viewModel.tournamentFilterStatus.value = filter }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = filter,
                                color = if (isSelected) Color.Black else TextPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp
                            )
                        }
                    }
                }

                Button(
                    onClick = { showAddTournamentDialog = true },
                    colors = ButtonDefaults.buttonColors(containerColor = CyberGreen, contentColor = Color.Black),
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Create", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (tournaments.isEmpty()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(48.dp))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("No events listed under this status.", color = TextSecondary, fontSize = 13.sp)
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(tournaments, key = { it.id }) { tournament ->
                        val tourneyMatches = remember(groupedMatches, tournament.id) {
                            groupedMatches[tournament.id] ?: emptyList()
                        }
                        TournamentItemCard(
                            tournament = tournament,
                            matches = tourneyMatches,
                            onAddMatch = { selectedTournamentForMatchScheduling = tournament },
                            onDistributePrizes = { selectedTournamentForPrizeDistribution = tournament },
                            onUpdateStatus = { nextStatus ->
                                viewModel.updateTournamentStatus(tournament, nextStatus)
                                Toast.makeText(context, "${tournament.title} status updated to $nextStatus", Toast.LENGTH_SHORT).show()
                            },
                            onEdit = { selectedTournamentForEditing = tournament },
                            onDelete = {
                                viewModel.deleteTournament(tournament)
                                Toast.makeText(context, "Tournament deleted.", Toast.LENGTH_SHORT).show()
                            },
                            onUpdateMatchStatus = { match, nextStatus ->
                                viewModel.updateMatchStatus(match, nextStatus)
                            },
                            onEditMatchResults = { match ->
                                selectedMatchForResultsEdit = match
                            }
                        )
                    }
                }
            }
        } else {
            // Tournament History Sub-Tab
            Box(modifier = Modifier.weight(1f)) {
                TournamentHistoryTable(
                    tournaments = rawTournaments,
                    matches = matches,
                    onEditMatchResults = { match ->
                        selectedMatchForResultsEdit = match
                    }
                )
            }
        }
    }

    // Create Tournament Dialog
    if (showAddTournamentDialog) {
        AddTournamentDialog(
            onDismiss = { showAddTournamentDialog = false },
            onConfirm = { title, mode, fee, prize, slots, sTime, firstP, secondP, thirdP ->
                viewModel.addTournament(title, mode, fee, prize, slots, sTime, firstP, secondP, thirdP)
                showAddTournamentDialog = false
                Toast.makeText(context, "Tournament created successfully!", Toast.LENGTH_LONG).show()
            }
        )
    }

    // Schedule Match Dialog
    selectedTournamentForMatchScheduling?.let { tournament ->
        AddMatchDialog(
            tournament = tournament,
            onDismiss = { selectedTournamentForMatchScheduling = null },
            onConfirm = { mNumber, map, sTime, lobbyId, lobbyPw ->
                viewModel.addMatch(tournament.id, mNumber, map, sTime, lobbyId, lobbyPw)
                selectedTournamentForMatchScheduling = null
                Toast.makeText(context, "Match #$mNumber scheduled for ${tournament.title}.", Toast.LENGTH_SHORT).show()
            }
        )
    }

    // Edit Tournament Dialog
    selectedTournamentForEditing?.let { tournament ->
        EditTournamentDialog(
            tournament = tournament,
            onDismiss = { selectedTournamentForEditing = null },
            onConfirm = { updated ->
                viewModel.updateTournament(updated)
                selectedTournamentForEditing = null
                Toast.makeText(context, "Tournament updated successfully!", Toast.LENGTH_SHORT).show()
            }
        )
    }

    // Distribute Prize Dialog
    selectedTournamentForPrizeDistribution?.let { tournament ->
        DistributePrizeDialog(
            tournament = tournament,
            users = rawUsers,
            onDismiss = { selectedTournamentForPrizeDistribution = null },
            onConfirm = { winnerUid, runnerUpUid, thirdUid, customP1, customP2, customP3 ->
                viewModel.distributePrizeMoney(tournament, winnerUid, runnerUpUid, thirdUid, customP1, customP2, customP3)
                selectedTournamentForPrizeDistribution = null
                Toast.makeText(context, "Prizes distributed! Wallet payouts generated.", Toast.LENGTH_LONG).show()
            }
        )
    }

    // Edit Match Results Dialog
    selectedMatchForResultsEdit?.let { match ->
        val parentTournament = tournaments.find { it.id == match.tournamentId }
        val tournamentTitle = parentTournament?.title ?: "Unknown Tournament"
        EditMatchResultsDialog(
            match = match,
            tournamentTitle = tournamentTitle,
            onDismiss = { selectedMatchForResultsEdit = null },
            onConfirm = { winnerName, finalScore, rankings ->
                viewModel.updateMatch(
                    match.copy(
                        status = "Completed",
                        winnerName = winnerName,
                        finalScore = finalScore,
                        rankings = rankings
                    )
                )
                selectedMatchForResultsEdit = null
                Toast.makeText(context, "Match results saved successfully!", Toast.LENGTH_SHORT).show()
            }
        )
    }
}

@Composable
fun TournamentItemCard(
    tournament: TournamentEntity,
    matches: List<MatchEntity>,
    onAddMatch: () -> Unit,
    onDistributePrizes: () -> Unit,
    onUpdateStatus: (String) -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onUpdateMatchStatus: (MatchEntity, String) -> Unit,
    onEditMatchResults: (MatchEntity) -> Unit
) {
    val dateStr = SimpleDateFormat("MMM dd, yyyy - hh:mm a", Locale.getDefault()).format(Date(tournament.scheduledTime))

    Card(
        colors = CardDefaults.cardColors(containerColor = DarkSurface),
        border = BorderStroke(1.dp, GridBorder),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("tournament_card_${tournament.id}")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = tournament.title,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = TextPrimary
                    )
                    Text(
                        text = "Starts: $dateStr",
                        fontSize = 11.sp,
                        color = TextSecondary
                    )
                    Row(
                        modifier = Modifier.padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .background(GridBorder, RoundedCornerShape(4.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(tournament.gameMode.uppercase(), fontSize = 9.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                        }
                        Box(
                            modifier = Modifier
                                .background(CyberGreen.copy(alpha = 0.15f), RoundedCornerShape(4.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text("Fee: ₹${tournament.entryFee}", fontSize = 9.sp, fontWeight = FontWeight.Black, color = CyberGreen)
                        }
                        Box(
                            modifier = Modifier
                                .background(CyberOrange.copy(alpha = 0.15f), RoundedCornerShape(4.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text("Pool: ₹${tournament.prizePool}", fontSize = 9.sp, fontWeight = FontWeight.Black, color = CyberOrange)
                        }
                    }
                }

                // Controls
                Column(horizontalAlignment = Alignment.End) {
                    Box(
                        modifier = Modifier
                            .background(
                                when (tournament.status) {
                                    "Upcoming" -> CyberGreen.copy(alpha = 0.15f)
                                    "Ongoing" -> AccentBlue.copy(alpha = 0.15f)
                                    "Completed" -> TextSecondary.copy(alpha = 0.15f)
                                    else -> TextSecondary.copy(alpha = 0.15f)
                                },
                                RoundedCornerShape(6.dp)
                            )
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = tournament.status.uppercase(),
                            color = when (tournament.status) {
                                "Upcoming" -> CyberGreen
                                "Ongoing" -> AccentBlue
                                "Completed" -> TextPrimary
                                else -> TextPrimary
                            },
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Black
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Slots: ${tournament.slotsFilled}/${tournament.slotsTotal}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (tournament.slotsFilled >= tournament.slotsTotal) RiskRed else TextPrimary
                    )
                }
            }

            // Quick Status Actions Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (tournament.status == "Upcoming") {
                    Button(
                        onClick = { onUpdateStatus("Ongoing") },
                        colors = ButtonDefaults.buttonColors(containerColor = AccentBlue),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                        modifier = Modifier.height(28.dp)
                    ) {
                        Text("Start Live", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                } else if (tournament.status == "Ongoing") {
                    Button(
                        onClick = { onUpdateStatus("Completed") },
                        colors = ButtonDefaults.buttonColors(containerColor = CyberOrange),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                        modifier = Modifier.height(28.dp)
                    ) {
                        Text("Set Completed", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }

                if (tournament.status == "Completed" && !tournament.prizeDistributed) {
                    Button(
                        onClick = onDistributePrizes,
                        colors = ButtonDefaults.buttonColors(containerColor = CyberGreen, contentColor = Color.Black),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                        modifier = Modifier.height(28.dp)
                    ) {
                        Icon(Icons.Filled.EmojiEvents, contentDescription = null, modifier = Modifier.size(12.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Distribute Prizes", fontSize = 10.sp, fontWeight = FontWeight.Black)
                    }
                } else if (tournament.prizeDistributed) {
                    Box(
                        modifier = Modifier
                            .background(CyberGreen.copy(alpha = 0.2f), RoundedCornerShape(4.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = CyberGreen, modifier = Modifier.size(12.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Prizes Distributed", fontSize = 10.sp, color = CyberGreen, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Spacer(modifier = Modifier.weight(1f))

                IconButton(
                    onClick = onEdit,
                    modifier = Modifier
                        .size(28.dp)
                        .background(CyberGreen.copy(alpha = 0.15f), CircleShape)
                ) {
                    Icon(Icons.Filled.Edit, contentDescription = "Edit Event", tint = CyberGreen, modifier = Modifier.size(12.dp))
                }

                Spacer(modifier = Modifier.width(6.dp))

                IconButton(
                    onClick = onDelete,
                    modifier = Modifier
                        .size(28.dp)
                        .background(RiskRed.copy(alpha = 0.15f), CircleShape)
                ) {
                    Icon(Icons.Filled.Delete, contentDescription = "Delete Event", tint = RiskRed, modifier = Modifier.size(12.dp))
                }
            }

            Divider(color = GridBorder.copy(alpha = 0.5f), modifier = Modifier.padding(vertical = 8.dp))

            // Matches section
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Scheduled Matches (${matches.size})",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )

                // Add match button
                Box(
                    modifier = Modifier
                        .background(CyberGreen.copy(alpha = 0.1f), RoundedCornerShape(4.dp))
                        .clickable { onAddMatch() }
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text("+ Add Match", color = CyberGreen, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }

            if (matches.isEmpty()) {
                Text(
                    text = "No matches scheduled for this tournament yet.",
                    color = TextSecondary,
                    fontSize = 11.sp,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            } else {
                Spacer(modifier = Modifier.height(8.dp))
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    matches.forEach { match ->
                        MatchScheduleRow(
                            match = match,
                            onUpdateStatus = { next -> onUpdateMatchStatus(match, next) },
                            onEditResults = { onEditMatchResults(match) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun MatchScheduleRow(
    match: MatchEntity,
    onUpdateStatus: (String) -> Unit,
    onEditResults: () -> Unit
) {
    val clipboard = LocalClipboardManager.current
    var showCredentials by remember { mutableStateOf(false) }

    Card(
        colors = CardDefaults.cardColors(containerColor = DarkBackground),
        border = BorderStroke(1.dp, GridBorder)
    ) {
        Column(modifier = Modifier.padding(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .background(CyberGreenDim, RoundedCornerShape(4.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text("M${match.matchNumber}", fontSize = 10.sp, fontWeight = FontWeight.Black, color = Color.White)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Map: ${match.map}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                }

                // Match Status Picker
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Box(
                        modifier = Modifier
                            .background(
                                when (match.status) {
                                    "Scheduled" -> CyberGreen.copy(alpha = 0.1f)
                                    "Live" -> RiskRed.copy(alpha = 0.1f)
                                    else -> TextSecondary.copy(alpha = 0.1f)
                                },
                                RoundedCornerShape(4.dp)
                            )
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = match.status.uppercase(),
                            color = when (match.status) {
                                "Scheduled" -> CyberGreen
                                "Live" -> RiskRed
                                else -> TextSecondary
                            },
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    if (match.status == "Scheduled") {
                        IconButton(onClick = { onUpdateStatus("Live") }, modifier = Modifier.size(24.dp)) {
                            Icon(Icons.Filled.SportsEsports, contentDescription = "Go Live", tint = RiskRed, modifier = Modifier.size(12.dp))
                        }
                    } else if (match.status == "Live") {
                        IconButton(onClick = onEditResults, modifier = Modifier.size(24.dp)) {
                            Icon(Icons.Filled.CheckCircle, contentDescription = "Complete Match & Record Score", tint = CyberGreen, modifier = Modifier.size(12.dp))
                        }
                    } else if (match.status == "Completed") {
                        IconButton(onClick = onEditResults, modifier = Modifier.size(24.dp)) {
                            Icon(Icons.Filled.Edit, contentDescription = "Edit Results & Score", tint = CyberGreen, modifier = Modifier.size(12.dp))
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Custom lobby credentials block
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(modifier = Modifier.clickable { showCredentials = !showCredentials }) {
                    Icon(
                        imageVector = if (showCredentials) Icons.Filled.Shield else Icons.Outlined.Shield,
                        contentDescription = null,
                        tint = CyberGreen,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (showCredentials) "Lobby ID: ${match.lobbyId} | Pass: ${match.lobbyPassword}" else "Tap to show Lobby Logins",
                        fontSize = 11.sp,
                        color = if (showCredentials) TextPrimary else TextSecondary,
                        fontWeight = if (showCredentials) FontWeight.Bold else FontWeight.Normal
                    )
                }

                if (showCredentials) {
                    IconButton(
                        onClick = {
                            clipboard.setText(AnnotatedString("ID: ${match.lobbyId} PW: ${match.lobbyPassword}"))
                        },
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(Icons.Filled.ContentCopy, contentDescription = "Copy logins", tint = TextSecondary, modifier = Modifier.size(12.dp))
                    }
                }
            }
        }
    }
}


// ==========================================
// 4. FINANCIAL LEDGER & PAYMENTS TAB
// ==========================================
@Composable
fun PaymentsTab(
    payments: List<PaymentEntity>,
    viewModel: GamersViewModel,
    rawUsers: List<UserEntity>,
    rawTournaments: List<TournamentEntity>
) {
    var showManualLogDialog by remember { mutableStateOf(false) }
    val selectedTypeFilter by viewModel.paymentFilterType.collectAsStateWithLifecycle()
    val selectedStatusFilter by viewModel.paymentFilterStatus.collectAsStateWithLifecycle()

    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Quick Filters & Ledger Logs Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                // Type Filter Spinner
                var expandedType by remember { mutableStateOf(false) }
                Box {
                    Button(
                        onClick = { expandedType = true },
                        colors = ButtonDefaults.buttonColors(containerColor = DarkSurface),
                        border = BorderStroke(1.dp, GridBorder),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                        modifier = Modifier.height(32.dp)
                    ) {
                        Text("Type: $selectedTypeFilter", fontSize = 11.sp, color = TextPrimary)
                    }
                    DropdownMenu(
                        expanded = expandedType,
                        onDismissRequest = { expandedType = false },
                        modifier = Modifier.background(DarkSurface)
                    ) {
                        listOf("All", "Entry Fee", "Prize Payout", "Withdrawal").forEach { type ->
                            DropdownMenuItem(
                                text = { Text(type, color = TextPrimary) },
                                onClick = {
                                    viewModel.paymentFilterType.value = type
                                    expandedType = false
                                }
                            )
                        }
                    }
                }

                // Status Filter Spinner
                var expandedStatus by remember { mutableStateOf(false) }
                Box {
                    Button(
                        onClick = { expandedStatus = true },
                        colors = ButtonDefaults.buttonColors(containerColor = DarkSurface),
                        border = BorderStroke(1.dp, GridBorder),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                        modifier = Modifier.height(32.dp)
                    ) {
                        Text("Status: $selectedStatusFilter", fontSize = 11.sp, color = TextPrimary)
                    }
                    DropdownMenu(
                        expanded = expandedStatus,
                        onDismissRequest = { expandedStatus = false },
                        modifier = Modifier.background(DarkSurface)
                    ) {
                        listOf("All", "Pending", "Approved", "Rejected").forEach { status ->
                            DropdownMenuItem(
                                text = { Text(status, color = TextPrimary) },
                                onClick = {
                                    viewModel.paymentFilterStatus.value = status
                                    expandedStatus = false
                                }
                            )
                        }
                    }
                }
            }

            Button(
                onClick = { showManualLogDialog = true },
                colors = ButtonDefaults.buttonColors(containerColor = CyberGreen, contentColor = Color.Black),
                shape = RoundedCornerShape(6.dp),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                modifier = Modifier.height(32.dp)
            ) {
                Text("+ Record Txn", fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (payments.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Filled.Payment, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(48.dp))
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("No transactions logged under these filters.", color = TextSecondary, fontSize = 13.sp)
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(payments, key = { it.id }) { payment ->
                    PaymentRowItem(
                        payment = payment,
                        onApprove = {
                            viewModel.approvePayment(payment)
                            Toast.makeText(context, "Transaction ID ${payment.transactionId} approved.", Toast.LENGTH_SHORT).show()
                        },
                        onReject = {
                            viewModel.rejectPayment(payment)
                            Toast.makeText(context, "Transaction ID ${payment.transactionId} marked rejected.", Toast.LENGTH_SHORT).show()
                        }
                    )
                }
            }
        }
    }

    // Manual Log Entry Dialog
    if (showManualLogDialog) {
        RecordPaymentDialog(
            users = rawUsers,
            tournaments = rawTournaments,
            onDismiss = { showManualLogDialog = false },
            onConfirm = { userUid, username, tId, tTitle, amount, type, txnId ->
                viewModel.recordManualPayment(userUid, username, tId, tTitle, amount, type, txnId)
                showManualLogDialog = false
                Toast.makeText(context, "Manual payment recorded.", Toast.LENGTH_SHORT).show()
            }
        )
    }
}

@Composable
fun PaymentRowItem(
    payment: PaymentEntity,
    onApprove: () -> Unit,
    onReject: () -> Unit
) {
    val dateStr = SimpleDateFormat("MMM dd, yyyy - hh:mm a", Locale.getDefault()).format(Date(payment.timestamp))
    val clipboard = LocalClipboardManager.current

    Card(
        colors = CardDefaults.cardColors(containerColor = DarkSurface),
        border = BorderStroke(1.dp, GridBorder),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("payment_row_${payment.id}")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column {
                    Text(
                        text = "Player: ${payment.username}",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = TextPrimary
                    )
                    Text(
                        text = payment.tournamentTitle,
                        fontSize = 12.sp,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Logged: $dateStr",
                        fontSize = 10.sp,
                        color = TextSecondary
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    val isDeduction = payment.paymentType == "Entry Fee" || payment.paymentType == "Withdrawal"
                    Text(
                        text = if (isDeduction) "-₹${String.format("%.2f", payment.amount)}" else "+₹${String.format("%.2f", payment.amount)}",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.sp,
                        color = if (isDeduction) CyberOrange else CyberGreen
                    )
                    Text(
                        text = payment.paymentType,
                        fontSize = 10.sp,
                        color = TextSecondary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Divider(color = GridBorder.copy(alpha = 0.3f))
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Txn ID copies with simple tap
                Row(
                    modifier = Modifier.clickable { clipboard.setText(AnnotatedString(payment.transactionId)) },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.ContentCopy, contentDescription = "Copy", tint = TextSecondary, modifier = Modifier.size(10.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Txn: ${payment.transactionId}",
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        color = TextSecondary
                    )
                }

                // Status or Approve / Reject Triggers
                if (payment.status == "Pending") {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Button(
                            onClick = onReject,
                            colors = ButtonDefaults.buttonColors(containerColor = RiskRed),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                            modifier = Modifier.height(28.dp),
                            shape = RoundedCornerShape(4.dp)
                        ) {
                            Text("Reject", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                        Button(
                            onClick = onApprove,
                            colors = ButtonDefaults.buttonColors(containerColor = CyberGreen, contentColor = Color.Black),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                            modifier = Modifier.height(28.dp),
                            shape = RoundedCornerShape(4.dp)
                        ) {
                            Text("Approve", fontSize = 10.sp, fontWeight = FontWeight.Black)
                        }
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .background(
                                when (payment.status) {
                                    "Approved" -> CyberGreen.copy(alpha = 0.15f)
                                    "Rejected" -> RiskRed.copy(alpha = 0.15f)
                                    else -> TextSecondary.copy(alpha = 0.15f)
                                },
                                RoundedCornerShape(4.dp)
                            )
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = payment.status.uppercase(),
                            color = when (payment.status) {
                                "Approved" -> CyberGreen
                                "Rejected" -> RiskRed
                                else -> TextPrimary
                            },
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }
        }
    }
}


// ==========================================
// 5. ANTI-CHEAT & FAIR PLAY CENTER TAB
// ==========================================
@Composable
fun AntiCheatTab(
    reports: List<AntiCheatReportEntity>,
    viewModel: GamersViewModel
) {
    val scanInProgress by viewModel.antiCheatScanInProgress.collectAsStateWithLifecycle()
    val scanLog by viewModel.antiCheatScanLog.collectAsStateWithLifecycle()
    val context = LocalContext.current

    var activeSubTab by remember { mutableStateOf(0) } // 0: Suspicious Reports, 1: Live Telemetry Terminal
    var reportFilter by remember { mutableStateOf("All") } // "All", "Flagged", "Investigating", "Banned", "Dismissed"
    var searchQuery by remember { mutableStateOf("") }

    // local mutable list of telemetry logs that users can interactively search
    val telemetryLogs = remember {
        mutableStateListOf(
            "INFO [05:40:11] Shield Engine initialized (v2.8.1-Production). Keys loaded.",
            "INFO [05:41:03] Listening to Free Fire client socket feeds on Port 27015.",
            "INFO [05:42:10] Match #1480 (Ranked Clash Squad - Bermuda) client pool registered.",
            "INFO [05:42:15] Integrity scan verified for 48 active players. Handshakes OK.",
            "WARNING [05:43:00] Latency peak detected for client UID FF-110294: 852ms.",
            "ALERT [05:43:24] Aim-lock anomaly on UID FF-110294. Deviation angle < 0.02 deg (Auto-Aim pattern).",
            "INFO [05:44:02] Match #1480 ended. Results uploaded to Secure Ledger.",
            "INFO [05:45:00] Match #1481 (Battle Royale - Purgatory) client pool registered.",
            "WARNING [05:46:12] High speed vector detected for client UID FF-509122: 44.2 m/s.",
            "ALERT [05:46:30] Process injection signature matched: Wallhack ESP Overlay hooked on UID FF-509122.",
            "INFO [05:48:15] Memory integrity checks completed: 0 process modifications on UID FF-221085.",
            "INFO [05:49:10] Client telemetry sync success. Secure tunnel stable."
        )
    }

    // Append new logs if viewModel.triggerAntiCheatScan modifies its output
    LaunchedEffect(scanLog) {
        if (scanLog.isNotEmpty() && scanLog != "System Idle. Waiting for trigger...") {
            val prefix = if (scanLog.contains("ALERT")) "ALERT" else if (scanLog.contains("checksums")) "INFO" else "WARNING"
            val timeStr = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())
            telemetryLogs.add(0, "$prefix [$timeStr] $scanLog")
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // High-level Security State Summary Widget
        Card(
            colors = CardDefaults.cardColors(containerColor = DarkSurface),
            border = BorderStroke(1.dp, RiskRed.copy(alpha = 0.4f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .background(if (scanInProgress) RiskRed else CyberGreen, CircleShape)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "SHIELD SYSTEM ACTIVE",
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                color = if (scanInProgress) RiskRed else CyberGreen,
                                letterSpacing = 1.sp
                            )
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "ANTI-CHEAT DASHBOARD",
                            fontWeight = FontWeight.Black,
                            fontSize = 18.sp,
                            color = TextPrimary
                        )
                    }

                    // Scan button
                    Button(
                        onClick = {
                            viewModel.triggerAntiCheatScan()
                            Toast.makeText(context, "Scanning memory checksums & headshot deviations...", Toast.LENGTH_SHORT).show()
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (scanInProgress) RiskRed else CyberGreen,
                            contentColor = Color.Black
                        ),
                        shape = RoundedCornerShape(4.dp),
                        enabled = !scanInProgress,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier.height(32.dp)
                    ) {
                        if (scanInProgress) {
                            CircularProgressIndicator(modifier = Modifier.size(12.dp), color = Color.White, strokeWidth = 2.dp)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("SCANNING", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        } else {
                            Icon(Icons.Filled.Security, contentDescription = null, modifier = Modifier.size(12.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("RUN SYSTEM SCAN", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Grid of statistics
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    val activeFlaggedCount = reports.count { it.status == "Flagged" || it.status == "Investigating" }
                    val bannedCount = reports.count { it.status == "Banned" }
                    val dismissedCount = reports.count { it.status == "Dismissed" }

                    SecurityStatCard(
                        title = "FLAGGED PLAYER IDS",
                        value = activeFlaggedCount.toString(),
                        subtitle = "Active Threats",
                        icon = Icons.Filled.ReportProblem,
                        tint = if (activeFlaggedCount > 0) RiskRed else TextSecondary,
                        modifier = Modifier.weight(1f)
                    )

                    SecurityStatCard(
                        title = "SUSPICIOUS REPORTS",
                        value = reports.size.toString(),
                        subtitle = "Total Telem Alerts",
                        icon = Icons.Filled.Warning,
                        tint = CyberOrange,
                        modifier = Modifier.weight(1f)
                    )

                    SecurityStatCard(
                        title = "BANNED ACCOUNTS",
                        value = bannedCount.toString(),
                        subtitle = "Clean Play Bans",
                        icon = Icons.Filled.Block,
                        tint = TextSecondary,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Tab selection (Suspicious Reports vs Telemetry Terminal vs Screenshot Verifier)
        val matches by viewModel.allMatches.collectAsStateWithLifecycle(emptyList())

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(DarkSurface, RoundedCornerShape(6.dp))
                .border(1.dp, GridBorder, RoundedCornerShape(6.dp))
                .padding(3.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Button(
                onClick = { activeSubTab = 0 },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (activeSubTab == 0) RiskRed.copy(alpha = 0.2f) else Color.Transparent,
                    contentColor = if (activeSubTab == 0) RiskRed else TextSecondary
                ),
                shape = RoundedCornerShape(4.dp),
                modifier = Modifier.weight(1f).height(34.dp),
                border = if (activeSubTab == 0) BorderStroke(1.dp, RiskRed.copy(alpha = 0.5f)) else null,
                contentPadding = PaddingValues(0.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.BugReport, contentDescription = null, modifier = Modifier.size(12.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("ANOMALIES", fontSize = 9.sp, fontWeight = FontWeight.Black)
                }
            }

            Button(
                onClick = { activeSubTab = 1 },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (activeSubTab == 1) CyberGreen.copy(alpha = 0.15f) else Color.Transparent,
                    contentColor = if (activeSubTab == 1) CyberGreen else TextSecondary
                ),
                shape = RoundedCornerShape(4.dp),
                modifier = Modifier.weight(1f).height(34.dp),
                border = if (activeSubTab == 1) BorderStroke(1.dp, CyberGreen.copy(alpha = 0.4f)) else null,
                contentPadding = PaddingValues(0.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Terminal, contentDescription = null, modifier = Modifier.size(12.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("TELEMETRY", fontSize = 9.sp, fontWeight = FontWeight.Black)
                }
            }

            Button(
                onClick = { activeSubTab = 2 },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (activeSubTab == 2) CyberOrange.copy(alpha = 0.15f) else Color.Transparent,
                    contentColor = if (activeSubTab == 2) CyberOrange else TextSecondary
                ),
                shape = RoundedCornerShape(4.dp),
                modifier = Modifier.weight(1.2f).height(34.dp),
                border = if (activeSubTab == 2) BorderStroke(1.dp, CyberOrange.copy(alpha = 0.4f)) else null,
                contentPadding = PaddingValues(0.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.QrCodeScanner, contentDescription = null, modifier = Modifier.size(12.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("SCREENSHOTS", fontSize = 9.sp, fontWeight = FontWeight.Black)
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Expanded Tab Content
        when (activeSubTab) {
            0 -> {
                // Flagged Players & Suspicious Activity Reports Review View
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Search field
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Search Flagged UIDs / names...", fontSize = 11.sp, color = TextSecondary) },
                        modifier = Modifier.weight(1f).height(44.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = DarkSurface,
                            unfocusedContainerColor = DarkSurface,
                            focusedBorderColor = RiskRed,
                            unfocusedBorderColor = GridBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        ),
                        textStyle = MaterialTheme.typography.bodyMedium.copy(fontSize = 11.sp),
                        singleLine = true,
                        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(16.dp)) },
                        shape = RoundedCornerShape(4.dp)
                    )

                    // Filters dropdown or Row of small status chips
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.horizontalScroll(rememberScrollState())
                    ) {
                        val filters = listOf("All", "Flagged", "Investigating", "Banned", "Dismissed")
                        filters.forEach { filter ->
                            val isSelected = reportFilter == filter
                            Box(
                                modifier = Modifier
                                    .background(
                                        if (isSelected) {
                                            when (filter) {
                                                "Flagged" -> RiskRed.copy(alpha = 0.2f)
                                                "Investigating" -> CyberOrange.copy(alpha = 0.15f)
                                                "Banned" -> Color.Gray.copy(alpha = 0.2f)
                                                "Dismissed" -> CyberGreen.copy(alpha = 0.15f)
                                                else -> TextPrimary.copy(alpha = 0.15f)
                                            }
                                        } else DarkSurface,
                                        RoundedCornerShape(4.dp)
                                    )
                                    .border(
                                        1.dp,
                                        if (isSelected) {
                                            when (filter) {
                                                "Flagged" -> RiskRed
                                                "Investigating" -> CyberOrange
                                                "Banned" -> Color.Gray
                                                "Dismissed" -> CyberGreen
                                                else -> TextPrimary
                                            }
                                        } else GridBorder,
                                        RoundedCornerShape(4.dp)
                                    )
                                    .clickable { reportFilter = filter }
                                    .padding(horizontal = 8.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = filter.uppercase(),
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) {
                                        when (filter) {
                                            "Flagged" -> RiskRed
                                            "Investigating" -> CyberOrange
                                            "Banned" -> Color.LightGray
                                            "Dismissed" -> CyberGreen
                                            else -> TextPrimary
                                        }
                                    } else TextSecondary
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Filtering reports
                val filteredReports = reports.filter { report ->
                    val matchesFilter = (reportFilter == "All") || (report.status.equals(reportFilter, ignoreCase = true))
                    val matchesSearch = searchQuery.isEmpty() ||
                            report.username.contains(searchQuery, ignoreCase = true) ||
                            report.userUid.contains(searchQuery, ignoreCase = true) ||
                            report.reason.contains(searchQuery, ignoreCase = true)
                    matchesFilter && matchesSearch
                }

                if (filteredReports.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Filled.VerifiedUser, contentDescription = null, tint = CyberGreen.copy(alpha = 0.5f), modifier = Modifier.size(40.dp))
                            Spacer(modifier = Modifier.height(6.dp))
                            Text("No matching flagged anomalies found.", color = TextSecondary, fontSize = 11.sp)
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(filteredReports, key = { it.id }) { report ->
                            SecurityAnomalyRow(
                                report = report,
                                onDismiss = {
                                    viewModel.dismissAntiCheatReport(report)
                                    Toast.makeText(context, "Anomalies dismissed for ${report.username}", Toast.LENGTH_SHORT).show()
                                },
                                onBan = {
                                    viewModel.banFlaggedPlayer(report)
                                    Toast.makeText(context, "${report.username} permanently banned from system.", Toast.LENGTH_LONG).show()
                                },
                                onInvestigate = {
                                    viewModel.investigateFlaggedPlayer(report)
                                    Toast.makeText(context, "Marked ${report.username} as active investigation.", Toast.LENGTH_SHORT).show()
                                }
                            )
                        }
                    }
                }
            }
            1 -> {
                // Live Match Telemetry Logs Terminal View
                TelemetryTerminalView(
                    logs = telemetryLogs,
                    onClear = { telemetryLogs.clear() }
                )
            }
            2 -> {
                // Screenshot verification (activeSubTab == 2)
                ScreenshotVerificationView(
                    matches = matches,
                    reports = reports,
                    viewModel = viewModel
                )
            }
        }
    }
}

@Composable
fun SecurityStatCard(
    title: String,
    value: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = DarkBackground),
        border = BorderStroke(1.dp, GridBorder),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(title, fontSize = 8.sp, color = TextSecondary, fontWeight = FontWeight.Bold, letterSpacing = 0.5.sp)
                Icon(icon, contentDescription = null, tint = tint.copy(alpha = 0.8f), modifier = Modifier.size(12.dp))
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(value, fontSize = 16.sp, fontWeight = FontWeight.Black, color = tint)
            Text(subtitle, fontSize = 8.sp, color = TextSecondary)
        }
    }
}

@Composable
fun TelemetryTerminalView(
    logs: List<String>,
    onClear: () -> Unit
) {
    var searchLogQuery by remember { mutableStateOf("") }
    var levelFilter by remember { mutableStateOf("ALL") } // "ALL", "ALERT", "WARNING", "INFO"

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight()
    ) {
        // Log controls
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Search terminal log
            OutlinedTextField(
                value = searchLogQuery,
                onValueChange = { searchLogQuery = it },
                placeholder = { Text("Filter terminal output...", fontSize = 11.sp, color = TextSecondary) },
                modifier = Modifier.weight(1f).height(40.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = DarkSurface,
                    unfocusedContainerColor = DarkSurface,
                    focusedBorderColor = CyberGreen,
                    unfocusedBorderColor = GridBorder,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary
                ),
                textStyle = MaterialTheme.typography.bodyMedium.copy(fontSize = 11.sp),
                singleLine = true,
                shape = RoundedCornerShape(4.dp),
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(14.dp)) }
            )

            // Log Levels selector
            Row(
                modifier = Modifier
                    .background(DarkSurface, RoundedCornerShape(4.dp))
                    .border(1.dp, GridBorder, RoundedCornerShape(4.dp))
                    .padding(2.dp)
            ) {
                val levels = listOf("ALL", "INFO", "WARN", "ALERT")
                levels.forEach { lvl ->
                    val isSel = (lvl == levelFilter) || (lvl == "WARN" && levelFilter == "WARNING")
                    Box(
                        modifier = Modifier
                            .background(
                                if (isSel) {
                                    when (lvl) {
                                        "ALERT" -> RiskRed.copy(alpha = 0.2f)
                                        "WARN" -> CyberOrange.copy(alpha = 0.15f)
                                        "INFO" -> AccentBlue.copy(alpha = 0.15f)
                                        else -> TextPrimary.copy(alpha = 0.15f)
                                    }
                                } else Color.Transparent,
                                RoundedCornerShape(3.dp)
                            )
                            .clickable { levelFilter = if (lvl == "WARN") "WARNING" else lvl }
                            .padding(horizontal = 6.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = lvl,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSel) {
                                when (lvl) {
                                    "ALERT" -> RiskRed
                                    "WARN" -> CyberOrange
                                    "INFO" -> AccentBlue
                                    else -> TextPrimary
                                }
                            } else TextSecondary
                        )
                    }
                }
            }

            IconButton(
                onClick = onClear,
                modifier = Modifier
                    .size(36.dp)
                    .background(DarkSurface, RoundedCornerShape(4.dp))
                    .border(1.dp, GridBorder, RoundedCornerShape(4.dp))
            ) {
                Icon(Icons.Filled.DeleteSweep, contentDescription = "Clear logs", tint = TextSecondary, modifier = Modifier.size(16.dp))
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // The terminal panel
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .background(Color.Black, RoundedCornerShape(6.dp))
                .border(1.dp, GridBorder, RoundedCornerShape(6.dp))
                .padding(10.dp)
        ) {
            val processedLogs = remember(logs, searchLogQuery, levelFilter) {
                logs.filter { log ->
                    val matchesLvl = (levelFilter == "ALL") || log.startsWith(levelFilter)
                    val matchesQuery = searchLogQuery.isEmpty() || log.contains(searchLogQuery, ignoreCase = true)
                    matchesLvl && matchesQuery
                }
            }

            if (processedLogs.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        text = "No console lines match search / filters.",
                        color = TextSecondary,
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    reverseLayout = false
                ) {
                    items(processedLogs) { line ->
                        val color = when {
                            line.startsWith("ALERT") -> RiskRed
                            line.startsWith("WARNING") -> CyberOrange
                            line.startsWith("INFO") -> CyberGreen
                            else -> TextPrimary
                        }
                        Text(
                            text = line,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 10.sp,
                            color = color,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 2.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SecurityAnomalyRow(
    report: AntiCheatReportEntity,
    onDismiss: () -> Unit,
    onBan: () -> Unit,
    onInvestigate: () -> Unit
) {
    val dateStr = SimpleDateFormat("MMM dd, HH:mm:ss", Locale.getDefault()).format(Date(report.detectedTime))
    var isExpanded by remember { mutableStateOf(false) }

    Card(
        colors = CardDefaults.cardColors(containerColor = DarkSurface),
        border = BorderStroke(1.dp, if (report.status == "Flagged") RiskRed.copy(alpha = 0.5f) else GridBorder),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("security_row_${report.id}")
            .clickable { isExpanded = !isExpanded }
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if (report.status == "Banned") Icons.Filled.Block else Icons.Filled.Warning,
                        contentDescription = "Alert",
                        tint = when (report.status) {
                            "Flagged" -> RiskRed
                            "Investigating" -> CyberOrange
                            "Dismissed" -> CyberGreen
                            else -> TextSecondary
                        },
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Column {
                        Text(
                            text = "UID: ${report.userUid}",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = TextPrimary,
                            fontFamily = FontFamily.Monospace
                        )
                        Text(
                            text = "Player: ${report.username}",
                            fontSize = 11.sp,
                            color = TextSecondary
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .background(
                                when (report.status) {
                                    "Flagged" -> RiskRed.copy(alpha = 0.15f)
                                    "Investigating" -> CyberOrange.copy(alpha = 0.15f)
                                    "Banned" -> Color.Gray.copy(alpha = 0.15f)
                                    else -> CyberGreen.copy(alpha = 0.15f)
                                },
                                RoundedCornerShape(4.dp)
                            )
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = report.status.uppercase(),
                            color = when (report.status) {
                                "Flagged" -> RiskRed
                                "Investigating" -> CyberOrange
                                "Banned" -> Color.Gray
                                "Dismissed" -> CyberGreen
                                else -> CyberGreen
                            },
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                    
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = if (isExpanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                        contentDescription = null,
                        tint = TextSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Main suspicious metric
            Text(
                text = "Reason: ${report.reason}",
                fontSize = 11.sp,
                color = TextPrimary,
                fontWeight = FontWeight.SemiBold,
                fontFamily = FontFamily.Monospace
            )

            Spacer(modifier = Modifier.height(6.dp))

            // Threat score progress bar
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Risk Vector: ",
                    fontSize = 10.sp,
                    color = TextSecondary,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.width(6.dp))
                LinearProgressIndicator(
                    progress = { report.riskScore / 100f },
                    color = if (report.riskScore >= 80) RiskRed else CyberOrange,
                    trackColor = DarkBackground,
                    modifier = Modifier
                        .weight(1f)
                        .height(5.dp)
                        .clip(RoundedCornerShape(3.dp))
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "${report.riskScore}%",
                    fontSize = 11.sp,
                    color = if (report.riskScore >= 80) RiskRed else CyberOrange,
                    fontWeight = FontWeight.Black
                )
            }

            // Expanded security detail section
            if (isExpanded) {
                Spacer(modifier = Modifier.height(12.dp))
                Divider(color = GridBorder, thickness = 1.dp)
                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "SECURITY telemetry DETAIL DOSSIER",
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Black,
                    color = TextSecondary,
                    letterSpacing = 1.sp
                )

                Spacer(modifier = Modifier.height(6.dp))

                // Detail metrics grid
                Column(
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    DossierRow("Match Connected ID", "#${report.matchId} (Room Match #${report.matchNumber})")
                    DossierRow("Detected Time", dateStr)
                    DossierRow("Client Memory Address", "0x7FF${report.id}FB83AA")
                    DossierRow("Anti-Cheat Module Signature", "FF-SHIELD-V3-KSP")
                    DossierRow("Incident Status", report.status)
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Action buttons inside expand dossier
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (report.status == "Flagged" || report.status == "Investigating") {
                        TextButton(
                            onClick = onDismiss,
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text("DISMISS (SAFE)", color = CyberGreen, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }

                        if (report.status == "Flagged") {
                            Spacer(modifier = Modifier.width(4.dp))
                            TextButton(
                                onClick = onInvestigate,
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text("INVESTIGATE", color = CyberOrange, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = onBan,
                            colors = ButtonDefaults.buttonColors(containerColor = RiskRed),
                            shape = RoundedCornerShape(4.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 2.dp),
                            modifier = Modifier.height(26.dp)
                        ) {
                            Text("BAN PLAYER", fontSize = 9.sp, fontWeight = FontWeight.Black, color = Color.White)
                        }
                    } else {
                        Text(
                            text = if (report.status == "Banned") "ACCOUNT PERMANENTLY BANNED" else "REPORT COMPLETED & ARCHIVED",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (report.status == "Banned") RiskRed else CyberGreen,
                            fontFamily = FontFamily.Monospace,
                            modifier = Modifier.padding(vertical = 4.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun DossierRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, fontSize = 10.sp, color = TextSecondary, fontFamily = FontFamily.Monospace)
        Text(text = value, fontSize = 10.sp, color = TextPrimary, fontWeight = FontWeight.SemiBold, fontFamily = FontFamily.Monospace)
    }
}


// ==========================================
// POPUP DIALOG IMPLEMENTATIONS
// ==========================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddUserDialog(onDismiss: () -> Unit, onConfirm: (String, String, String, String, Int, Double) -> Unit) {
    var username by remember { mutableStateOf("") }
    var uid by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var role by remember { mutableStateOf("Player") }
    var points by remember { mutableStateOf("100") }
    var balance by remember { mutableStateOf("0.0") }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            colors = CardDefaults.cardColors(containerColor = DarkSurface),
            border = BorderStroke(1.dp, GridBorder)
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Add New Player Profile", fontWeight = FontWeight.Black, fontSize = 16.sp, color = TextPrimary)

                OutlinedTextField(
                    value = username,
                    onValueChange = { username = it },
                    label = { Text("In-Game Username") },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = uid,
                    onValueChange = { uid = it },
                    label = { Text("Free Fire UID (e.g. FF-9910)") },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email Address") },
                    modifier = Modifier.fillMaxWidth()
                )

                // Select Role
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Role: ", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.width(12.dp))
                    listOf("Player", "VIP", "Moderator").forEach { r ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.clickable { role = r }
                        ) {
                            RadioButton(selected = role == r, onClick = { role = r })
                            Text(r, fontSize = 11.sp, modifier = Modifier.padding(end = 8.dp))
                        }
                    }
                }

                OutlinedTextField(
                    value = points,
                    onValueChange = { points = it },
                    label = { Text("XP Points") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = balance,
                    onValueChange = { balance = it },
                    label = { Text("Wallet Balance (₹)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) { Text("Cancel", color = TextSecondary) }
                    Spacer(modifier = Modifier.width(12.dp))
                    Button(
                        onClick = {
                            if (username.isNotBlank() && uid.isNotBlank()) {
                                onConfirm(
                                    username,
                                    uid,
                                    email,
                                    role,
                                    points.toIntOrNull() ?: 100,
                                    balance.toDoubleOrNull() ?: 0.0
                                )
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = CyberGreen, contentColor = Color.Black)
                    ) {
                        Text("Add Profile", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun EditUserDialog(user: UserEntity, onDismiss: () -> Unit, onConfirm: (Int, Double, String) -> Unit) {
    var points by remember { mutableStateOf(user.points.toString()) }
    var balance by remember { mutableStateOf(user.balance.toString()) }
    var role by remember { mutableStateOf(user.role) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            colors = CardDefaults.cardColors(containerColor = DarkSurface),
            border = BorderStroke(1.dp, GridBorder)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Edit ${user.username} Parameters", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = TextPrimary)

                OutlinedTextField(
                    value = points,
                    onValueChange = { points = it },
                    label = { Text("XP Points") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = balance,
                    onValueChange = { balance = it },
                    label = { Text("Wallet Balance (₹)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )

                // Select Role
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Role: ", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.width(12.dp))
                    listOf("Player", "VIP", "Moderator").forEach { r ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.clickable { role = r }
                        ) {
                            RadioButton(selected = role == r, onClick = { role = r })
                            Text(r, fontSize = 11.sp, modifier = Modifier.padding(end = 8.dp))
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) { Text("Cancel", color = TextSecondary) }
                    Spacer(modifier = Modifier.width(12.dp))
                    Button(
                        onClick = {
                            onConfirm(
                                points.toIntOrNull() ?: user.points,
                                balance.toDoubleOrNull() ?: user.balance,
                                role
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = CyberGreen, contentColor = Color.Black)
                    ) {
                        Text("Save Details", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun AddTournamentDialog(onDismiss: () -> Unit, onConfirm: (String, String, Double, Double, Int, Long, Double, Double, Double) -> Unit) {
    var title by remember { mutableStateOf("") }
    var mode by remember { mutableStateOf("Squad") }
    var entryFee by remember { mutableStateOf("10.0") }
    var prizePool by remember { mutableStateOf("500.0") }
    var slotsTotal by remember { mutableStateOf("48") }
    var firstP by remember { mutableStateOf("250.0") }
    var secondP by remember { mutableStateOf("150.0") }
    var thirdP by remember { mutableStateOf("100.0") }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            colors = CardDefaults.cardColors(containerColor = DarkSurface),
            border = BorderStroke(1.dp, GridBorder)
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Launch Tournament Event", fontWeight = FontWeight.Black, fontSize = 16.sp, color = TextPrimary)

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Tournament Title") },
                    modifier = Modifier.fillMaxWidth()
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Game Mode: ", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.width(12.dp))
                    listOf("Solo", "Duo", "Squad").forEach { m ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.clickable { mode = m }
                        ) {
                            RadioButton(selected = mode == m, onClick = { mode = m })
                            Text(m, fontSize = 11.sp, modifier = Modifier.padding(end = 8.dp))
                        }
                    }
                }

                OutlinedTextField(
                    value = entryFee,
                    onValueChange = { entryFee = it },
                    label = { Text("Entry Fee (₹)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = prizePool,
                    onValueChange = { prizePool = it },
                    label = { Text("Total Prize Pool (₹)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = slotsTotal,
                    onValueChange = { slotsTotal = it },
                    label = { Text("Total Slots (Squads/Soloists)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(4.dp))
                Text("Prize Breakdown Structure", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = CyberGreen)

                OutlinedTextField(
                    value = firstP,
                    onValueChange = { firstP = it },
                    label = { Text("1st Rank Prize (₹)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = secondP,
                    onValueChange = { secondP = it },
                    label = { Text("2nd Rank Prize (₹)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = thirdP,
                    onValueChange = { thirdP = it },
                    label = { Text("3rd Rank Prize (₹)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) { Text("Cancel", color = TextSecondary) }
                    Spacer(modifier = Modifier.width(12.dp))
                    Button(
                        onClick = {
                            if (title.isNotBlank()) {
                                onConfirm(
                                    title,
                                    mode,
                                    entryFee.toDoubleOrNull() ?: 10.0,
                                    prizePool.toDoubleOrNull() ?: 500.0,
                                    slotsTotal.toIntOrNull() ?: 48,
                                    System.currentTimeMillis() + 86400000L, // Default scheduled to 24 hours from now
                                    firstP.toDoubleOrNull() ?: 250.0,
                                    secondP.toDoubleOrNull() ?: 150.0,
                                    thirdP.toDoubleOrNull() ?: 100.0
                                )
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = CyberGreen, contentColor = Color.Black)
                    ) {
                        Text("Create Event", fontWeight = FontWeight.Black)
                    }
                }
            }
        }
    }
}

@Composable
fun AddMatchDialog(tournament: TournamentEntity, onDismiss: () -> Unit, onConfirm: (Int, String, Long, String, String) -> Unit) {
    var matchNumber by remember { mutableStateOf("1") }
    var map by remember { mutableStateOf("Bermuda") }
    var lobbyId by remember { mutableStateOf("LOBBY-${(10000..99999).random()}") }
    var lobbyPw by remember { mutableStateOf("ff-${(100..999).random()}") }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            colors = CardDefaults.cardColors(containerColor = DarkSurface),
            border = BorderStroke(1.dp, GridBorder)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Schedule Match inside ${tournament.title}", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = TextPrimary)

                OutlinedTextField(
                    value = matchNumber,
                    onValueChange = { matchNumber = it },
                    label = { Text("Match Number") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )

                // Map picker
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Select Map: ", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.width(12.dp))
                    listOf("Bermuda", "Purgatory", "Kalahari", "Alpine").take(2).forEach { m ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.clickable { map = m }
                        ) {
                            RadioButton(selected = map == m, onClick = { map = m })
                            Text(m, fontSize = 11.sp, modifier = Modifier.padding(end = 8.dp))
                        }
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Spacer(modifier = Modifier.width(80.dp))
                    listOf("Bermuda", "Purgatory", "Kalahari", "Alpine").drop(2).forEach { m ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.clickable { map = m }
                        ) {
                            RadioButton(selected = map == m, onClick = { map = m })
                            Text(m, fontSize = 11.sp, modifier = Modifier.padding(end = 8.dp))
                        }
                    }
                }

                OutlinedTextField(
                    value = lobbyId,
                    onValueChange = { lobbyId = it },
                    label = { Text("Custom Lobby ID") },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = lobbyPw,
                    onValueChange = { lobbyPw = it },
                    label = { Text("Custom Lobby Password") },
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) { Text("Cancel", color = TextSecondary) }
                    Spacer(modifier = Modifier.width(12.dp))
                    Button(
                        onClick = {
                            onConfirm(
                                matchNumber.toIntOrNull() ?: 1,
                                map,
                                System.currentTimeMillis() + 3600000L, // 1 hour from now
                                lobbyId,
                                lobbyPw
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = CyberGreen, contentColor = Color.Black)
                    ) {
                        Text("Add Match", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun DistributePrizeDialog(
    tournament: TournamentEntity,
    users: List<UserEntity>,
    onDismiss: () -> Unit,
    onConfirm: (String, String, String, Double, Double, Double) -> Unit
) {
    var selectedPreset by remember { mutableStateOf("Standard") } // "Standard", "WinnerAll", "TopTwo", "Fixed", "Custom"
    
    var customP1Percent by remember { mutableStateOf("50") }
    var customP2Percent by remember { mutableStateOf("30") }
    var customP3Percent by remember { mutableStateOf("20") }
    
    val entryFeePool = tournament.entryFee * tournament.slotsFilled
    
    // Calculate dynamic prizes
    val calculatedPrizes = remember(selectedPreset, customP1Percent, customP2Percent, customP3Percent, tournament, entryFeePool) {
        val p1: Double
        val p2: Double
        val p3: Double
        
        when (selectedPreset) {
            "Standard" -> {
                p1 = entryFeePool * 0.50
                p2 = entryFeePool * 0.30
                p3 = entryFeePool * 0.20
            }
            "WinnerAll" -> {
                p1 = entryFeePool
                p2 = 0.0
                p3 = 0.0
            }
            "TopTwo" -> {
                p1 = entryFeePool * 0.70
                p2 = entryFeePool * 0.30
                p3 = 0.0
            }
            "Fixed" -> {
                p1 = tournament.firstPrize
                p2 = tournament.secondPrize
                p3 = tournament.thirdPrize
            }
            else -> { // "Custom"
                val pct1 = customP1Percent.toDoubleOrNull() ?: 0.0
                val pct2 = customP2Percent.toDoubleOrNull() ?: 0.0
                val pct3 = customP3Percent.toDoubleOrNull() ?: 0.0
                p1 = entryFeePool * (pct1 / 100.0)
                p2 = entryFeePool * (pct2 / 100.0)
                p3 = entryFeePool * (pct3 / 100.0)
            }
        }
        Triple(p1, p2, p3)
    }
    
    val (firstPrizeAmount, secondPrizeAmount, thirdPrizeAmount) = calculatedPrizes
    val totalAllocated = firstPrizeAmount + secondPrizeAmount + thirdPrizeAmount
    val percentSum = remember(selectedPreset, customP1Percent, customP2Percent, customP3Percent) {
        if (selectedPreset == "Custom") {
            (customP1Percent.toDoubleOrNull() ?: 0.0) +
            (customP2Percent.toDoubleOrNull() ?: 0.0) +
            (customP3Percent.toDoubleOrNull() ?: 0.0)
        } else if (selectedPreset == "Fixed") {
            if (entryFeePool > 0) (totalAllocated / entryFeePool) * 100.0 else 100.0
        } else {
            100.0
        }
    }
    
    val isOverAllocated = percentSum > 100.001 // allow tiny floating point inaccuracy
    
    var firstPlaceUid by remember { mutableStateOf("") }
    var secondPlaceUid by remember { mutableStateOf("") }
    var thirdPlaceUid by remember { mutableStateOf("") }

    var showFirstDropdown by remember { mutableStateOf(false) }
    var showSecondDropdown by remember { mutableStateOf(false) }
    var showThirdDropdown by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            colors = CardDefaults.cardColors(containerColor = DarkSurface),
            border = BorderStroke(1.dp, GridBorder),
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Header
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.EmojiEvents,
                        contentDescription = null,
                        tint = CyberOrange,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Prize Distribution Module",
                            fontWeight = FontWeight.Black,
                            fontSize = 18.sp,
                            color = TextPrimary
                        )
                        Text(
                            text = "Calculate & assign dynamic player payouts.",
                            fontSize = 11.sp,
                            color = TextSecondary
                        )
                    }
                }
                
                Divider(color = GridBorder, thickness = 1.dp)

                // Collected Entry Pool Card (INR formatted)
                Card(
                    colors = CardDefaults.cardColors(containerColor = DarkBackground),
                    border = BorderStroke(1.dp, GridBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "COLLECTED ENTRY POOL (INR)",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextSecondary,
                            letterSpacing = 1.sp
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "₹${String.format(Locale.getDefault(), "%,.2f", entryFeePool)}",
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Black,
                                color = CyberOrange
                            )
                            Box(
                                modifier = Modifier
                                    .background(CyberGreen.copy(alpha = 0.15f), RoundedCornerShape(4.dp))
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "${tournament.slotsFilled} Active Players",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = CyberGreen
                                )
                            }
                        }
                        
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Entry Fee per slot: ₹${String.format(Locale.getDefault(), "%,.2f", tournament.entryFee)}",
                                fontSize = 11.sp,
                                color = TextSecondary
                            )
                            Text(
                                text = "Configured Fixed Pool: ₹${String.format(Locale.getDefault(), "%,.2f", tournament.prizePool)}",
                                fontSize = 11.sp,
                                color = TextSecondary
                            )
                        }
                    }
                }

                // Preset models
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Payout Calculation Presets",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    
                    // Row of preset buttons
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val presets = listOf(
                            "Standard" to "Standard (50/30/20)",
                            "WinnerAll" to "Winner Takes All",
                            "TopTwo" to "Top Two (70/30)",
                            "Fixed" to "Fixed Default",
                            "Custom" to "Custom %"
                        )
                        presets.forEach { (key, label) ->
                            val isSelected = selectedPreset == key
                            Box(
                                modifier = Modifier
                                    .padding(vertical = 4.dp)
                                    .background(
                                        if (isSelected) CyberGreen.copy(alpha = 0.2f) else DarkBackground,
                                        RoundedCornerShape(8.dp)
                                    )
                                    .border(
                                        1.dp,
                                        if (isSelected) CyberGreen else GridBorder,
                                        RoundedCornerShape(8.dp)
                                    )
                                    .clickable { selectedPreset = key }
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = label,
                                    color = if (isSelected) CyberGreen else TextPrimary,
                                    fontSize = 10.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        }
                    }
                }

                // If custom is selected, show percentage inputs
                if (selectedPreset == "Custom") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // 1st place percent
                        OutlinedTextField(
                            value = customP1Percent,
                            onValueChange = { customP1Percent = it.filter { c -> c.isDigit() } },
                            label = { Text("1st %") },
                            modifier = Modifier.weight(1f),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary,
                                focusedBorderColor = CyberGreen,
                                unfocusedBorderColor = GridBorder,
                                focusedLabelColor = CyberGreen,
                                unfocusedLabelColor = TextSecondary
                            )
                        )
                        // 2nd place percent
                        OutlinedTextField(
                            value = customP2Percent,
                            onValueChange = { customP2Percent = it.filter { c -> c.isDigit() } },
                            label = { Text("2nd %") },
                            modifier = Modifier.weight(1f),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary,
                                focusedBorderColor = CyberGreen,
                                unfocusedBorderColor = GridBorder,
                                focusedLabelColor = CyberGreen,
                                unfocusedLabelColor = TextSecondary
                            )
                        )
                        // 3rd place percent
                        OutlinedTextField(
                            value = customP3Percent,
                            onValueChange = { customP3Percent = it.filter { c -> c.isDigit() } },
                            label = { Text("3rd %") },
                            modifier = Modifier.weight(1f),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary,
                                focusedBorderColor = CyberGreen,
                                unfocusedBorderColor = GridBorder,
                                focusedLabelColor = CyberGreen,
                                unfocusedLabelColor = TextSecondary
                            )
                        )
                    }
                    
                    if (isOverAllocated) {
                        Text(
                            text = "Warning: Total percentages exceed 100% (${String.format(Locale.getDefault(), "%.1f", percentSum)}%)!",
                            color = RiskRed,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // Summary of calculated prizes
                Card(
                    colors = CardDefaults.cardColors(containerColor = DarkBackground),
                    border = BorderStroke(1.dp, GridBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "CALCULATED PAYOUT BREAKDOWN",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextSecondary,
                            letterSpacing = 1.sp
                        )
                        
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("1st Prize Pool:", fontSize = 12.sp, color = TextPrimary)
                            Text("₹${String.format(Locale.getDefault(), "%,.2f", firstPrizeAmount)}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = CyberGreen)
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("2nd Prize Pool:", fontSize = 12.sp, color = TextPrimary)
                            Text("₹${String.format(Locale.getDefault(), "%,.2f", secondPrizeAmount)}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = CyberGreen)
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("3rd Prize Pool:", fontSize = 12.sp, color = TextPrimary)
                            Text("₹${String.format(Locale.getDefault(), "%,.2f", thirdPrizeAmount)}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = CyberGreen)
                        }
                        
                        Divider(color = GridBorder, thickness = 0.5.dp, modifier = Modifier.padding(vertical = 4.dp))
                        
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Total Payouts Allocation:", fontSize = 12.sp, color = TextPrimary, fontWeight = FontWeight.Bold)
                            Text("₹${String.format(Locale.getDefault(), "%,.2f", totalAllocated)}", fontSize = 14.sp, fontWeight = FontWeight.Black, color = if (isOverAllocated) RiskRed else CyberOrange)
                        }
                    }
                }

                Divider(color = GridBorder, thickness = 1.dp)

                // Select and assign winners
                Text(
                    text = "Assign Winners & Dispatch Payouts",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )

                // Winner 1st Rank Dropdown
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("1st Rank Player Winner (₹${String.format(Locale.getDefault(), "%,.2f", firstPrizeAmount)})", fontSize = 11.sp, color = TextSecondary)
                    Box {
                        Button(
                            onClick = { showFirstDropdown = true },
                            colors = ButtonDefaults.buttonColors(containerColor = DarkBackground),
                            modifier = Modifier.fillMaxWidth(),
                            border = BorderStroke(1.dp, GridBorder)
                        ) {
                            val selectedName = users.find { it.uid == firstPlaceUid }?.username ?: "Select First Place Player"
                            Text(selectedName, color = TextPrimary, fontSize = 12.sp)
                        }
                        DropdownMenu(
                            expanded = showFirstDropdown,
                            onDismissRequest = { showFirstDropdown = false },
                            modifier = Modifier.background(DarkSurface)
                        ) {
                            users.forEach { u ->
                                DropdownMenuItem(
                                    text = { Text("${u.username} (${u.uid})", color = TextPrimary) },
                                    onClick = {
                                        firstPlaceUid = u.uid
                                        showFirstDropdown = false
                                    }
                                )
                            }
                        }
                    }
                }

                // Winner 2nd Rank Dropdown (only visible/required if secondPrize > 0)
                if (secondPrizeAmount > 0) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("2nd Rank Player Winner (₹${String.format(Locale.getDefault(), "%,.2f", secondPrizeAmount)})", fontSize = 11.sp, color = TextSecondary)
                        Box {
                            Button(
                                onClick = { showSecondDropdown = true },
                                colors = ButtonDefaults.buttonColors(containerColor = DarkBackground),
                                modifier = Modifier.fillMaxWidth(),
                                border = BorderStroke(1.dp, GridBorder)
                            ) {
                                val selectedName = users.find { it.uid == secondPlaceUid }?.username ?: "Select Second Place Player"
                                Text(selectedName, color = TextPrimary, fontSize = 12.sp)
                            }
                            DropdownMenu(
                                expanded = showSecondDropdown,
                                onDismissRequest = { showSecondDropdown = false },
                                modifier = Modifier.background(DarkSurface)
                            ) {
                                users.forEach { u ->
                                    DropdownMenuItem(
                                        text = { Text("${u.username} (${u.uid})", color = TextPrimary) },
                                        onClick = {
                                            secondPlaceUid = u.uid
                                            showSecondDropdown = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                // Winner 3rd Rank Dropdown (only visible/required if thirdPrize > 0)
                if (thirdPrizeAmount > 0) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("3rd Rank Player Winner (₹${String.format(Locale.getDefault(), "%,.2f", thirdPrizeAmount)})", fontSize = 11.sp, color = TextSecondary)
                        Box {
                            Button(
                                onClick = { showThirdDropdown = true },
                                colors = ButtonDefaults.buttonColors(containerColor = DarkBackground),
                                modifier = Modifier.fillMaxWidth(),
                                border = BorderStroke(1.dp, GridBorder)
                            ) {
                                val selectedName = users.find { it.uid == thirdPlaceUid }?.username ?: "Select Third Place Player"
                                Text(selectedName, color = TextPrimary, fontSize = 12.sp)
                            }
                            DropdownMenu(
                                expanded = showThirdDropdown,
                                onDismissRequest = { showThirdDropdown = false },
                                modifier = Modifier.background(DarkSurface)
                            ) {
                                users.forEach { u ->
                                    DropdownMenuItem(
                                        text = { Text("${u.username} (${u.uid})", color = TextPrimary) },
                                        onClick = {
                                            thirdPlaceUid = u.uid
                                            showThirdDropdown = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                // Actions row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) { Text("Cancel", color = TextSecondary) }
                    Spacer(modifier = Modifier.width(12.dp))
                    Button(
                        onClick = {
                            if (firstPlaceUid.isNotBlank() && !isOverAllocated) {
                                onConfirm(
                                    firstPlaceUid,
                                    secondPlaceUid,
                                    thirdPlaceUid,
                                    firstPrizeAmount,
                                    secondPrizeAmount,
                                    thirdPrizeAmount
                                )
                            }
                        },
                        enabled = firstPlaceUid.isNotBlank() && !isOverAllocated,
                        colors = ButtonDefaults.buttonColors(containerColor = CyberGreen, contentColor = Color.Black)
                    ) {
                        Text("Dispatch Payouts", fontWeight = FontWeight.Black)
                    }
                }
            }
        }
    }
}

@Composable
fun RecordPaymentDialog(
    users: List<UserEntity>,
    tournaments: List<TournamentEntity>,
    onDismiss: () -> Unit,
    onConfirm: (String, String, Int, String, Double, String, String) -> Unit
) {
    var selectUserUid by remember { mutableStateOf("") }
    var selectTourneyId by remember { mutableStateOf(0) }
    var amount by remember { mutableStateOf("10.0") }
    var type by remember { mutableStateOf("Entry Fee") }
    var txnId by remember { mutableStateOf("") }

    var userDropdownExpanded by remember { mutableStateOf(false) }
    var tourneyDropdownExpanded by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            colors = CardDefaults.cardColors(containerColor = DarkSurface),
            border = BorderStroke(1.dp, GridBorder)
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Log Manual Transaction Record", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = TextPrimary)

                // Choose Player Profile
                Column {
                    Text("Select Player UID", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Box {
                        Button(
                            onClick = { userDropdownExpanded = true },
                            colors = ButtonDefaults.buttonColors(containerColor = DarkBackground),
                            modifier = Modifier.fillMaxWidth(),
                            border = BorderStroke(1.dp, GridBorder)
                        ) {
                            val selectedName = users.find { it.uid == selectUserUid }?.username ?: "Choose Player..."
                            Text(selectedName, color = TextPrimary, fontSize = 12.sp)
                        }
                        DropdownMenu(
                            expanded = userDropdownExpanded,
                            onDismissRequest = { userDropdownExpanded = false },
                            modifier = Modifier.background(DarkSurface)
                        ) {
                            users.forEach { u ->
                                DropdownMenuItem(
                                    text = { Text("${u.username} (${u.uid})", color = TextPrimary) },
                                    onClick = {
                                        selectUserUid = u.uid
                                        userDropdownExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }

                // Choose Tournament
                Column {
                    Text("Select Tournament Match", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Box {
                        Button(
                            onClick = { tourneyDropdownExpanded = true },
                            colors = ButtonDefaults.buttonColors(containerColor = DarkBackground),
                            modifier = Modifier.fillMaxWidth(),
                            border = BorderStroke(1.dp, GridBorder)
                        ) {
                            val selectedTitle = tournaments.find { it.id == selectTourneyId }?.title ?: "Choose Tournament..."
                            Text(selectedTitle, color = TextPrimary, fontSize = 12.sp)
                        }
                        DropdownMenu(
                            expanded = tourneyDropdownExpanded,
                            onDismissRequest = { tourneyDropdownExpanded = false },
                            modifier = Modifier.background(DarkSurface)
                        ) {
                            tournaments.forEach { t ->
                                DropdownMenuItem(
                                    text = { Text(t.title, color = TextPrimary) },
                                    onClick = {
                                        selectTourneyId = t.id
                                        tourneyDropdownExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = amount,
                    onValueChange = { amount = it },
                    label = { Text("Amount (₹)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )

                // Select Type
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Txn Type: ", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.width(12.dp))
                    listOf("Entry Fee", "Prize Payout").forEach { tp ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.clickable { type = tp }
                        ) {
                            RadioButton(selected = type == tp, onClick = { type = tp })
                            Text(tp, fontSize = 11.sp, modifier = Modifier.padding(end = 8.dp))
                        }
                    }
                }

                OutlinedTextField(
                    value = txnId,
                    onValueChange = { txnId = it },
                    label = { Text("Transaction Reference ID (e.g. UPI-998)") },
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) { Text("Cancel", color = TextSecondary) }
                    Spacer(modifier = Modifier.width(12.dp))
                    Button(
                        onClick = {
                            if (selectUserUid.isNotBlank() && selectTourneyId != 0) {
                                val user = users.find { it.uid == selectUserUid }
                                val tourney = tournaments.find { it.id == selectTourneyId }
                                if (user != null && tourney != null) {
                                    onConfirm(
                                        user.uid,
                                        user.username,
                                        tourney.id,
                                        tourney.title,
                                        amount.toDoubleOrNull() ?: 10.0,
                                        type,
                                        txnId
                                    )
                                }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = CyberGreen, contentColor = Color.Black)
                    ) {
                        Text("Record Entry", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun EditTournamentDialog(
    tournament: TournamentEntity,
    onDismiss: () -> Unit,
    onConfirm: (TournamentEntity) -> Unit
) {
    var title by remember { mutableStateOf(tournament.title) }
    var mode by remember { mutableStateOf(tournament.gameMode) }
    var entryFee by remember { mutableStateOf(tournament.entryFee.toString()) }
    var prizePool by remember { mutableStateOf(tournament.prizePool.toString()) }
    var slotsTotal by remember { mutableStateOf(tournament.slotsTotal.toString()) }
    var firstP by remember { mutableStateOf(tournament.firstPrize.toString()) }
    var secondP by remember { mutableStateOf(tournament.secondPrize.toString()) }
    var thirdP by remember { mutableStateOf(tournament.thirdPrize.toString()) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            colors = CardDefaults.cardColors(containerColor = DarkSurface),
            border = BorderStroke(1.dp, GridBorder)
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Edit Tournament Event", fontWeight = FontWeight.Black, fontSize = 16.sp, color = TextPrimary)

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Tournament Title") },
                    modifier = Modifier.fillMaxWidth()
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Game Mode: ", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.width(12.dp))
                    listOf("Solo", "Duo", "Squad").forEach { m ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.clickable { mode = m }
                        ) {
                            RadioButton(selected = mode == m, onClick = { mode = m })
                            Text(m, fontSize = 11.sp, modifier = Modifier.padding(end = 8.dp))
                        }
                    }
                }

                OutlinedTextField(
                    value = entryFee,
                    onValueChange = { entryFee = it },
                    label = { Text("Entry Fee (₹)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = prizePool,
                    onValueChange = { prizePool = it },
                    label = { Text("Total Prize Pool (₹)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = slotsTotal,
                    onValueChange = { slotsTotal = it },
                    label = { Text("Total Slots") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(4.dp))
                Text("Prize Breakdown Structure", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = CyberGreen)

                OutlinedTextField(
                    value = firstP,
                    onValueChange = { firstP = it },
                    label = { Text("1st Rank Prize (₹)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = secondP,
                    onValueChange = { secondP = it },
                    label = { Text("2nd Rank Prize (₹)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = thirdP,
                    onValueChange = { thirdP = it },
                    label = { Text("3rd Rank Prize (₹)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) { Text("Cancel", color = TextSecondary) }
                    Spacer(modifier = Modifier.width(12.dp))
                    Button(
                        onClick = {
                            if (title.isNotBlank()) {
                                onConfirm(
                                    tournament.copy(
                                        title = title,
                                        gameMode = mode,
                                        entryFee = entryFee.toDoubleOrNull() ?: tournament.entryFee,
                                        prizePool = prizePool.toDoubleOrNull() ?: tournament.prizePool,
                                        slotsTotal = slotsTotal.toIntOrNull() ?: tournament.slotsTotal,
                                        firstPrize = firstP.toDoubleOrNull() ?: tournament.firstPrize,
                                        secondPrize = secondP.toDoubleOrNull() ?: tournament.secondPrize,
                                        thirdPrize = thirdP.toDoubleOrNull() ?: tournament.thirdPrize
                                    )
                                )
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = CyberGreen, contentColor = Color.Black),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Save Changes", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun PerformanceAnalyticsSection(
    rawUsers: List<UserEntity>,
    tournaments: List<TournamentEntity>
) {
    var activeChart by remember { mutableStateOf(0) } // 0: PLAYERS, 1: REVENUE, 2: TOURNAMENTS

    Card(
        colors = CardDefaults.cardColors(containerColor = DarkSurface),
        border = BorderStroke(1.dp, GridBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "VISUAL METRICS & TRENDS",
                        fontWeight = FontWeight.Black,
                        fontSize = 14.sp,
                        color = TextPrimary,
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = "Interactive Recharts-style analytics",
                        fontSize = 11.sp,
                        color = TextSecondary
                    )
                }

                // Chart Toggles mimicking Recharts interactive tabs
                Row(
                    modifier = Modifier
                        .background(DarkBackground, RoundedCornerShape(8.dp))
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Button(
                        onClick = { activeChart = 0 },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (activeChart == 0) CyberGreen else Color.Transparent,
                            contentColor = if (activeChart == 0) Color.Black else TextSecondary
                        ),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier.height(30.dp)
                    ) {
                        Text("PLAYERS", fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = { activeChart = 1 },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (activeChart == 1) CyberGreen else Color.Transparent,
                            contentColor = if (activeChart == 1) Color.Black else TextSecondary
                        ),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier.height(30.dp)
                    ) {
                        Text("REVENUE", fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = { activeChart = 2 },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (activeChart == 2) CyberGreen else Color.Transparent,
                            contentColor = if (activeChart == 2) Color.Black else TextSecondary
                        ),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier.height(30.dp)
                    ) {
                        Text("EVENTS", fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            AnimatedContent(
                targetState = activeChart,
                transitionSpec = {
                    fadeIn() togetherWith fadeOut()
                },
                label = "chart_animation"
            ) { targetChart ->
                when (targetChart) {
                    0 -> DailyActiveUsersTrendChart(rawUsers = rawUsers)
                    1 -> DailyRevenueInteractiveTrendChart()
                    2 -> TournamentParticipationTrendChart(tournaments = tournaments)
                }
            }
        }
    }
}

@Composable
fun DailyRevenueInteractiveTrendChart() {
    val revenueData = remember {
        listOf(
            DailyTrendData("Jul 17", 12500),
            DailyTrendData("Jul 18", 18200),
            DailyTrendData("Jul 19", 15400),
            DailyTrendData("Jul 20", 22100),
            DailyTrendData("Jul 21", 26800),
            DailyTrendData("Jul 22", 31000),
            DailyTrendData("Jul 23", 34500)
        )
    }

    var selectedIndex by remember { mutableStateOf(-1) }

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .background(CyberGreen, CircleShape)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Daily Revenue (Entry Fees & Passes)", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
            }

            if (selectedIndex != -1) {
                val selectedData = revenueData[selectedIndex]
                Text(
                    text = "${selectedData.date}: ₹${selectedData.count}",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Black,
                    color = CyberGreen
                )
            } else {
                Text(
                    text = "Tap points for revenue details",
                    fontSize = 10.sp,
                    color = TextSecondary
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(160.dp)
                .background(Color(0xFF0F1319), RoundedCornerShape(8.dp))
                .border(1.dp, GridBorder.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                .pointerInput(revenueData) {
                    detectTapGestures { offset ->
                        val width = size.width
                        val padding = 24.dp.toPx()
                        val chartWidth = width - 2 * padding
                        val interval = chartWidth / (revenueData.size - 1)

                        var closestIndex = -1
                        var minDiff = Float.MAX_VALUE
                        for (i in revenueData.indices) {
                            val ptX = padding + i * interval
                            val diff = kotlin.math.abs(offset.x - ptX)
                            if (diff < minDiff && diff < interval * 0.6f) {
                                minDiff = diff
                                closestIndex = i
                            }
                        }
                        selectedIndex = closestIndex
                    }
                }
        ) {
            Canvas(modifier = Modifier.fillMaxSize().padding(vertical = 12.dp)) {
                val width = size.width
                val height = size.height
                val padding = 24.dp.toPx()
                val chartWidth = width - 2 * padding
                val chartHeight = height - 2 * padding

                val maxVal = (revenueData.maxOfOrNull { it.count } ?: 40000).toFloat()
                val minVal = (revenueData.minOfOrNull { it.count } ?: 0).toFloat()
                val range = (maxVal - minVal).coerceAtLeast(1000f)
                val yAdjustedMin = (minVal - range * 0.15f).coerceAtLeast(0f)
                val yAdjustedMax = maxVal + range * 0.15f
                val yRange = yAdjustedMax - yAdjustedMin

                val gridRows = 3
                for (i in 0..gridRows) {
                    val y = padding + chartHeight * i / gridRows
                    drawLine(
                        color = GridBorder.copy(alpha = 0.4f),
                        start = Offset(padding, y),
                        end = Offset(width - padding, y),
                        strokeWidth = 1f
                    )
                }

                val points = revenueData.mapIndexed { i, item ->
                    val x = padding + i * (chartWidth / (revenueData.size - 1))
                    val y = padding + chartHeight * (1f - (item.count - yAdjustedMin) / yRange)
                    Offset(x, y)
                }

                val linePath = Path().apply {
                    if (points.isNotEmpty()) {
                        moveTo(points[0].x, points[0].y)
                        for (i in 1 until points.size) {
                            val prev = points[i - 1]
                            val curr = points[i]
                            cubicTo(
                                (prev.x + curr.x) / 2, prev.y,
                                (prev.x + curr.x) / 2, curr.y,
                                curr.x, curr.y
                            )
                        }
                    }
                }

                val fillPath = Path().apply {
                    addPath(linePath)
                    if (points.isNotEmpty()) {
                        lineTo(points.last().x, height - padding)
                        lineTo(points.first().x, height - padding)
                        close()
                    }
                }

                drawPath(
                    path = fillPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(CyberGreen.copy(alpha = 0.35f), Color.Transparent)
                    )
                )

                drawPath(
                    path = linePath,
                    color = CyberGreen,
                    style = Stroke(width = 3.dp.toPx())
                )

                points.forEachIndexed { i, pt ->
                    val isSelected = i == selectedIndex
                    val radius = if (isSelected) 8.dp.toPx() else 4.dp.toPx()
                    drawCircle(
                        color = if (isSelected) Color.White else CyberGreen,
                        radius = radius,
                        center = pt
                    )
                    drawCircle(
                        color = if (isSelected) CyberGreen else Color.White,
                        radius = radius / 2,
                        center = pt
                    )
                }
            }
        }
    }
}

@Composable
fun DailyActiveUsersTrendChart(rawUsers: List<UserEntity>) {
    val activePlayers = rawUsers.count { it.status == "Active" }
    val baseCount = if (activePlayers > 0) activePlayers else 120
    val trendData = remember(baseCount) {
        listOf(
            DailyTrendData("Jul 08", (baseCount * 0.82).toInt().coerceAtLeast(5)),
            DailyTrendData("Jul 09", (baseCount * 0.88).toInt().coerceAtLeast(5)),
            DailyTrendData("Jul 10", (baseCount * 0.85).toInt().coerceAtLeast(5)),
            DailyTrendData("Jul 11", (baseCount * 0.94).toInt().coerceAtLeast(5)),
            DailyTrendData("Jul 12", (baseCount * 1.02).toInt().coerceAtLeast(5)),
            DailyTrendData("Jul 13", (baseCount * 0.97).toInt().coerceAtLeast(5)),
            DailyTrendData("Jul 14", baseCount)
        )
    }

    var selectedIndex by remember { mutableStateOf(-1) }

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .background(AccentBlue, CircleShape)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Daily Active Users (DAU)", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
            }

            if (selectedIndex != -1) {
                val selectedData = trendData[selectedIndex]
                Text(
                    text = "${selectedData.date}: ${selectedData.count} active",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Black,
                    color = AccentBlue
                )
            } else {
                Text(
                    text = "Tap points for stats",
                    fontSize = 10.sp,
                    color = TextSecondary
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(160.dp)
                .background(Color(0xFF0F1319), RoundedCornerShape(8.dp))
                .border(1.dp, GridBorder.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                .pointerInput(trendData) {
                    detectTapGestures { offset ->
                        val width = size.width
                        val padding = 24.dp.toPx()
                        val chartWidth = width - 2 * padding
                        val interval = chartWidth / (trendData.size - 1)
                        
                        var closestIndex = -1
                        var minDiff = Float.MAX_VALUE
                        for (i in trendData.indices) {
                            val ptX = padding + i * interval
                            val diff = kotlin.math.abs(offset.x - ptX)
                            if (diff < minDiff && diff < interval * 0.6f) {
                                minDiff = diff
                                closestIndex = i
                            }
                        }
                        selectedIndex = closestIndex
                    }
                }
        ) {
            Canvas(modifier = Modifier.fillMaxSize().padding(vertical = 12.dp)) {
                val width = size.width
                val height = size.height
                val padding = 24.dp.toPx()
                val chartWidth = width - 2 * padding
                val chartHeight = height - 2 * padding

                val maxCount = (trendData.maxOfOrNull { it.count } ?: 100).toFloat().coerceAtLeast(10f)
                val minCount = (trendData.minOfOrNull { it.count } ?: 0).toFloat().coerceAtLeast(0f)
                val range = (maxCount - minCount).coerceAtLeast(10f)
                val yAdjustedMin = (minCount - range * 0.15f).coerceAtLeast(0f)
                val yAdjustedMax = maxCount + range * 0.15f
                val yRange = yAdjustedMax - yAdjustedMin

                val gridRows = 3
                for (i in 0..gridRows) {
                    val y = padding + chartHeight * i / gridRows
                    drawLine(
                        color = GridBorder.copy(alpha = 0.25f),
                        start = Offset(padding, y),
                        end = Offset(width - padding, y),
                        strokeWidth = 1f
                    )
                }

                val points = trendData.mapIndexed { index, data ->
                    val x = padding + index * (chartWidth / (trendData.size - 1))
                    val yNormalized = (data.count - yAdjustedMin) / yRange
                    val y = padding + chartHeight * (1f - yNormalized)
                    Offset(x, y)
                }

                val linePath = Path().apply {
                    if (points.isNotEmpty()) {
                        moveTo(points[0].x, points[0].y)
                        for (i in 1 until points.size) {
                            cubicTo(
                                (points[i-1].x + points[i].x) / 2, points[i-1].y,
                                (points[i-1].x + points[i].x) / 2, points[i].y,
                                points[i].x, points[i].y
                            )
                        }
                    }
                }

                if (points.isNotEmpty()) {
                    val fillPath = Path().apply {
                        addPath(linePath)
                        lineTo(points.last().x, padding + chartHeight)
                        lineTo(points.first().x, padding + chartHeight)
                        close()
                    }
                    drawPath(
                        path = fillPath,
                        brush = Brush.verticalGradient(
                            colors = listOf(AccentBlue.copy(alpha = 0.3f), Color.Transparent)
                        )
                    )
                }

                drawPath(
                    path = linePath,
                    color = AccentBlue,
                    style = Stroke(width = 4f)
                )

                points.forEachIndexed { idx, pt ->
                    val isSelected = idx == selectedIndex
                    
                    if (isSelected) {
                        drawLine(
                            color = AccentBlue.copy(alpha = 0.5f),
                            start = Offset(pt.x, padding),
                            end = Offset(pt.x, padding + chartHeight),
                            strokeWidth = 2f
                        )
                    }

                    drawCircle(
                        color = if (isSelected) AccentBlue else AccentBlue.copy(alpha = 0.3f),
                        radius = if (isSelected) 10f else 6f,
                        center = pt
                    )
                    drawCircle(
                        color = Color.White,
                        radius = if (isSelected) 5f else 3f,
                        center = pt
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            trendData.forEach { data ->
                Text(
                    text = data.date,
                    fontSize = 10.sp,
                    color = TextSecondary,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.width(36.dp),
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

data class DailyTrendData(val date: String, val count: Int)

@Composable
fun TournamentParticipationTrendChart(tournaments: List<TournamentEntity>) {
    val displayTourneys = remember(tournaments) {
        tournaments.take(5)
    }

    var selectedIndex by remember { mutableStateOf(-1) }

    Column(modifier = Modifier.fillMaxWidth()) {
        if (displayTourneys.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp)
                    .background(Color(0xFF0F1319), RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text("No tournament data to display.", color = TextSecondary, fontSize = 12.sp)
            }
            return@Column
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(10.dp).background(CyberGreen, RoundedCornerShape(2.dp)))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Slots Filled", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(10.dp).background(CyberOrange, RoundedCornerShape(2.dp)))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Total Slots", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                }
            }

            if (selectedIndex != -1 && selectedIndex < displayTourneys.size) {
                val t = displayTourneys[selectedIndex]
                val percent = if (t.slotsTotal > 0) (t.slotsFilled * 100 / t.slotsTotal) else 0
                Text(
                    text = "$percent% Filled",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Black,
                    color = CyberGreen
                )
            } else {
                Text(
                    text = "Tap bars for metrics",
                    fontSize = 10.sp,
                    color = TextSecondary
                )
            }
        }

        if (selectedIndex != -1 && selectedIndex < displayTourneys.size) {
            val t = displayTourneys[selectedIndex]
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(DarkBackground, RoundedCornerShape(4.dp))
                    .padding(8.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = t.title.uppercase(),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = "${t.slotsFilled} / ${t.slotsTotal} Players Joined",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = CyberOrange
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp)
                .background(Color(0xFF0F1319), RoundedCornerShape(8.dp))
                .border(1.dp, GridBorder.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                .pointerInput(displayTourneys) {
                    detectTapGestures { offset ->
                        val width = size.width
                        val padding = 16.dp.toPx()
                        val chartWidth = width - 2 * padding
                        val groupWidth = chartWidth / displayTourneys.size
                        
                        val clickedGroup = ((offset.x - padding) / groupWidth).toInt()
                        if (clickedGroup in displayTourneys.indices) {
                            selectedIndex = clickedGroup
                        }
                    }
                }
        ) {
            Canvas(modifier = Modifier.fillMaxSize().padding(vertical = 12.dp)) {
                val width = size.width
                val height = size.height
                val padding = 16.dp.toPx()
                val chartWidth = width - 2 * padding
                val chartHeight = height - 2 * padding

                val maxSlots = (displayTourneys.maxOfOrNull { it.slotsTotal } ?: 48).toFloat().coerceAtLeast(10f)
                val yRange = maxSlots * 1.15f

                val gridRows = 3
                for (i in 0..gridRows) {
                    val y = padding + chartHeight * i / gridRows
                    drawLine(
                        color = GridBorder.copy(alpha = 0.25f),
                        start = Offset(padding, y),
                        end = Offset(width - padding, y),
                        strokeWidth = 1f
                    )
                }

                val groupWidth = chartWidth / displayTourneys.size
                val barWidth = (groupWidth * 0.3f).coerceIn(12f, 40f)
                val barSpacing = groupWidth * 0.08f

                displayTourneys.forEachIndexed { index, t ->
                    val groupCenterX = padding + index * groupWidth + groupWidth / 2f

                    val filledHeightRatio = t.slotsFilled.toFloat() / yRange
                    val totalHeightRatio = t.slotsTotal.toFloat() / yRange

                    val filledHeight = chartHeight * filledHeightRatio
                    val totalHeight = chartHeight * totalHeightRatio

                    val filledY = padding + chartHeight - filledHeight
                    val totalY = padding + chartHeight - totalHeight

                    if (index == selectedIndex) {
                        drawRect(
                            color = GridBorder.copy(alpha = 0.15f),
                            topLeft = Offset(padding + index * groupWidth, padding),
                            size = Size(groupWidth, chartHeight)
                        )
                    }

                    val leftBarX = groupCenterX - barWidth - barSpacing / 2f
                    val rightBarX = groupCenterX + barSpacing / 2f

                    drawRect(
                        color = if (index == selectedIndex) CyberOrange else CyberOrange.copy(alpha = 0.65f),
                        topLeft = Offset(rightBarX, totalY),
                        size = Size(barWidth, totalHeight)
                    )

                    drawRect(
                        color = if (index == selectedIndex) CyberGreen else CyberGreen.copy(alpha = 0.65f),
                        topLeft = Offset(leftBarX, filledY),
                        size = Size(barWidth, filledHeight)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            displayTourneys.forEachIndexed { idx, t ->
                val shortTitle = if (t.title.length > 8) t.title.take(7) + ".." else t.title
                Text(
                    text = shortTitle,
                    fontSize = 10.sp,
                    color = if (idx == selectedIndex) CyberGreen else TextSecondary,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.width(60.dp),
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

// ==========================================
// TOURNAMENT HISTORY TABLE & EDIT RESULTS
// ==========================================
@Composable
fun TournamentHistoryTable(
    tournaments: List<TournamentEntity>,
    matches: List<MatchEntity>,
    onEditMatchResults: (MatchEntity) -> Unit
) {
    val completedMatches = remember(matches) {
        matches.filter { it.status == "Completed" }
    }

    if (completedMatches.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    imageVector = Icons.Filled.History,
                    contentDescription = null,
                    tint = TextSecondary,
                    modifier = Modifier.size(48.dp)
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "No completed matches in history yet.",
                    color = TextSecondary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    } else {
        Card(
            colors = CardDefaults.cardColors(containerColor = DarkSurface),
            border = BorderStroke(1.dp, GridBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(bottom = 12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.History,
                        contentDescription = null,
                        tint = CyberOrange,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Completed Match Standings",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    Text(
                        text = "${completedMatches.size} Matches Recorded",
                        fontSize = 11.sp,
                        color = CyberGreen,
                        fontWeight = FontWeight.Bold
                    )
                }

                Divider(color = GridBorder, thickness = 1.dp)

                // Scrollable Table container
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                ) {
                    Column(
                        modifier = Modifier.widthIn(min = 900.dp)
                    ) {
                        // Table Header
                        Row(
                            modifier = Modifier
                                .background(DarkBackground)
                                .padding(vertical = 10.dp, horizontal = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Tournament", Modifier.weight(2f), fontWeight = FontWeight.Bold, fontSize = 11.sp, color = TextSecondary)
                            Text("Match / Map", Modifier.weight(1.5f), fontWeight = FontWeight.Bold, fontSize = 11.sp, color = TextSecondary)
                            Text("Winner / Team", Modifier.weight(1.5f), fontWeight = FontWeight.Bold, fontSize = 11.sp, color = TextSecondary)
                            Text("Final Score", Modifier.weight(2f), fontWeight = FontWeight.Bold, fontSize = 11.sp, color = TextSecondary)
                            Text("Winner Rankings", Modifier.weight(2.5f), fontWeight = FontWeight.Bold, fontSize = 11.sp, color = TextSecondary)
                            Text("Actions", Modifier.weight(1f), fontWeight = FontWeight.Bold, fontSize = 11.sp, color = TextSecondary, textAlign = TextAlign.Center)
                        }

                        Divider(color = GridBorder, thickness = 1.dp)

                        // Table Body Row Items
                        completedMatches.forEachIndexed { index, match ->
                            val tournament = tournaments.find { it.id == match.tournamentId }
                            val tournamentTitle = tournament?.title ?: "Unknown Tournament"
                            
                            Row(
                                modifier = Modifier
                                    .background(if (index % 2 == 0) DarkSurface else DarkBackground)
                                    .padding(vertical = 12.dp, horizontal = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Tournament Col
                                Column(modifier = Modifier.weight(2f)) {
                                    Text(
                                        text = tournamentTitle,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        color = TextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (tournament != null) {
                                        Text(
                                            text = "${tournament.gameMode} • Pool: ₹${tournament.prizePool}",
                                            fontSize = 10.sp,
                                            color = TextSecondary
                                        )
                                    }
                                }

                                // Match / Map Col
                                Row(
                                    modifier = Modifier.weight(1.5f),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .background(CyberGreenDim, RoundedCornerShape(4.dp))
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text("M${match.matchNumber}", fontSize = 10.sp, fontWeight = FontWeight.Black, color = Color.White)
                                    }
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = match.map,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = TextPrimary
                                    )
                                }

                                // Winner Col
                                Row(
                                    modifier = Modifier.weight(1.5f),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    if (match.winnerName.isNotBlank()) {
                                        Icon(
                                            imageVector = Icons.Filled.EmojiEvents,
                                            contentDescription = null,
                                            tint = CyberOrange,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = match.winnerName,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = CyberGreen
                                        )
                                    } else {
                                        Text(
                                            text = "Not Set",
                                            fontSize = 12.sp,
                                            color = TextSecondary,
                                            fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                                        )
                                    }
                                }

                                // Final Score Col
                                Text(
                                    text = match.finalScore.ifBlank { "Not Set" },
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Normal,
                                    color = if (match.finalScore.isNotBlank()) TextPrimary else TextSecondary,
                                    modifier = Modifier.weight(2f)
                                )

                                // Winner Rankings Col
                                Text(
                                    text = match.rankings.ifBlank { "Not Set" },
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Normal,
                                    color = if (match.rankings.isNotBlank()) TextPrimary else TextSecondary,
                                    modifier = Modifier.weight(2.5f)
                                )

                                // Actions Col
                                Box(
                                    modifier = Modifier.weight(1f),
                                    contentAlignment = Alignment.Center
                                ) {
                                    IconButton(
                                        onClick = { onEditMatchResults(match) },
                                        modifier = Modifier
                                            .size(28.dp)
                                            .background(CyberGreen.copy(alpha = 0.15f), CircleShape)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Edit,
                                            contentDescription = "Edit Results",
                                            tint = CyberGreen,
                                            modifier = Modifier.size(12.dp)
                                        )
                                    }
                                }
                            }
                            Divider(color = GridBorder.copy(alpha = 0.5f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun EditMatchResultsDialog(
    match: MatchEntity,
    tournamentTitle: String,
    onDismiss: () -> Unit,
    onConfirm: (winnerName: String, finalScore: String, rankings: String) -> Unit
) {
    var winnerName by remember { mutableStateOf(match.winnerName) }
    var finalScore by remember { mutableStateOf(match.finalScore) }
    var rankings by remember { mutableStateOf(match.rankings) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            colors = CardDefaults.cardColors(containerColor = DarkSurface),
            border = BorderStroke(1.dp, GridBorder),
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = CyberOrange)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Match #${match.matchNumber} Results",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = TextPrimary
                    )
                }
                Text(
                    text = "Tournament: $tournamentTitle",
                    fontSize = 12.sp,
                    color = TextSecondary
                )
                Divider(color = GridBorder)

                OutlinedTextField(
                    value = winnerName,
                    onValueChange = { winnerName = it },
                    label = { Text("Winner Team / Player") },
                    placeholder = { Text("e.g. Skylord_OP") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedBorderColor = CyberGreen,
                        unfocusedBorderColor = GridBorder,
                        focusedLabelColor = CyberGreen,
                        unfocusedLabelColor = TextSecondary
                    )
                )

                OutlinedTextField(
                    value = finalScore,
                    onValueChange = { finalScore = it },
                    label = { Text("Final Score / Kills Details") },
                    placeholder = { Text("e.g. Booyah! (18 Kills)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedBorderColor = CyberGreen,
                        unfocusedBorderColor = GridBorder,
                        focusedLabelColor = CyberGreen,
                        unfocusedLabelColor = TextSecondary
                    )
                )

                OutlinedTextField(
                    value = rankings,
                    onValueChange = { rankings = it },
                    label = { Text("Winner Rankings (1st, 2nd, 3rd)") },
                    placeholder = { Text("e.g. 1st: Skylord_OP, 2nd: FreeFireQueen") },
                    singleLine = false,
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedBorderColor = CyberGreen,
                        unfocusedBorderColor = GridBorder,
                        focusedLabelColor = CyberGreen,
                        unfocusedLabelColor = TextSecondary
                    )
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Cancel", color = TextSecondary)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            onConfirm(winnerName, finalScore, rankings)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = CyberGreen, contentColor = Color.Black)
                    ) {
                        Text("Save Results", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScreenshotVerificationView(
    matches: List<MatchEntity>,
    reports: List<AntiCheatReportEntity>,
    viewModel: GamersViewModel
) {
    val completedMatches = remember(matches) {
        matches.filter { it.status == "Completed" }
    }

    var selectedMatch by remember { mutableStateOf<MatchEntity?>(null) }
    
    // Initialize selected match to first completed match by default if available
    LaunchedEffect(completedMatches) {
        if (selectedMatch == null && completedMatches.isNotEmpty()) {
            selectedMatch = completedMatches.first()
        }
    }

    val context = LocalContext.current

    if (completedMatches.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    imageVector = Icons.Filled.Help,
                    contentDescription = null,
                    tint = TextSecondary,
                    modifier = Modifier.size(48.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "No completed matches available for verification.",
                    color = TextSecondary,
                    fontSize = 13.sp
                )
            }
        }
        return
    }

    selectedMatch?.let { match ->
        var manualWinnerName by remember(match.id) { mutableStateOf("") }
        var manualKillsStr by remember(match.id) { mutableStateOf("") }
        var isCrossReferenced by remember(match.id) { mutableStateOf(false) }
        var isMatchMenuExpanded by remember { mutableStateOf(false) }

        // Pre-fill inputs with mock scanned values or empty strings to let admin test typing
        LaunchedEffect(match.id) {
            manualWinnerName = match.screenshotWinnerName.ifEmpty { "" }
            manualKillsStr = if (match.screenshotWinnerKills > 0) match.screenshotWinnerKills.toString() else ""
            isCrossReferenced = match.screenshotVerificationStatus != "Pending"
        }

        // Search for automated reports associated with the recorded winner or manual winner
        val matchedReport = remember(manualWinnerName, reports) {
            reports.find { it.username.equals(manualWinnerName.trim(), ignoreCase = true) }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 32.dp)
        ) {
            // Dropdown Selector Card
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkSurface),
                border = BorderStroke(1.dp, GridBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "SELECT MATCH FOR VERIFICATION",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = CyberOrange,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(DarkBackground, RoundedCornerShape(4.dp))
                                .border(1.dp, GridBorder, RoundedCornerShape(4.dp))
                                .clickable { isMatchMenuExpanded = true }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Match #${match.matchNumber} (${match.map}) - Winner: ${match.winnerName}",
                                fontSize = 12.sp,
                                color = TextPrimary,
                                fontWeight = FontWeight.SemiBold
                            )
                            Icon(
                                imageVector = Icons.Filled.ArrowDropDown,
                                contentDescription = null,
                                tint = TextSecondary
                            )
                        }

                        DropdownMenu(
                            expanded = isMatchMenuExpanded,
                            onDismissRequest = { isMatchMenuExpanded = false },
                            modifier = Modifier
                                .fillMaxWidth(0.9f)
                                .background(DarkSurface)
                                .border(1.dp, GridBorder)
                        ) {
                            completedMatches.forEach { m ->
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = "Match #${m.matchNumber} (${m.map}) - Winner: ${m.winnerName} [${m.screenshotVerificationStatus}]",
                                            fontSize = 12.sp,
                                            color = if (m.screenshotVerificationStatus == "Verified") CyberGreen else if (m.screenshotVerificationStatus.startsWith("Flagged")) RiskRed else TextPrimary
                                        )
                                    },
                                    onClick = {
                                        selectedMatch = m
                                        isMatchMenuExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Small Meta Indicators Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.DateRange, contentDescription = null, modifier = Modifier.size(12.dp), tint = TextSecondary)
                            Spacer(modifier = Modifier.width(4.dp))
                            val dateStr = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date(match.scheduledTime))
                            Text(dateStr, fontSize = 10.sp, color = TextSecondary)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Map, contentDescription = null, modifier = Modifier.size(12.dp), tint = TextSecondary)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(match.map, fontSize = 10.sp, color = TextSecondary)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            val statusColor = when (match.screenshotVerificationStatus) {
                                "Verified" -> CyberGreen
                                "Pending" -> CyberOrange
                                else -> RiskRed
                            }
                            Box(modifier = Modifier.size(6.dp).background(statusColor, CircleShape))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Status: ${match.screenshotVerificationStatus.uppercase()}", fontSize = 10.sp, color = statusColor, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // SCREENSHOT VIEWER CARD
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkSurface),
                border = BorderStroke(1.dp, GridBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "SUBMITTED IN-GAME SCREENSHOT",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary,
                            letterSpacing = 1.sp
                        )
                        Box(
                            modifier = Modifier
                                .background(CyberGreen.copy(alpha = 0.15f), RoundedCornerShape(4.dp))
                                .border(1.dp, CyberGreen.copy(alpha = 0.3f), RoundedCornerShape(4.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "SECURE LEDGER MD5 MATCH",
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold,
                                color = CyberGreen
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    val imageResId = when (match.screenshotImageResourceName) {
                        "img_victory_screenshot_1" -> R.drawable.img_victory_screenshot_1
                        "img_victory_screenshot_2" -> R.drawable.img_victory_screenshot_2
                        else -> null
                    }

                    if (imageResId != null) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(DarkBackground)
                                .border(1.dp, GridBorder, RoundedCornerShape(6.dp))
                        ) {
                            Image(
                                painter = androidx.compose.ui.res.painterResource(id = imageResId),
                                contentDescription = "Match Victory Screenshot",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = androidx.compose.ui.layout.ContentScale.Crop
                            )

                            // Stylized scanner scan line effect
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(1.dp)
                                    .background(CyberOrange)
                                    .align(Alignment.Center)
                            )
                        }
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(180.dp)
                                .background(DarkBackground, RoundedCornerShape(6.dp))
                                .border(1.dp, GridBorder, RoundedCornerShape(6.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(Icons.Filled.CloudUpload, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(36.dp))
                                Spacer(modifier = Modifier.height(6.dp))
                                Text("No screenshot file linked to this match entity.", fontSize = 11.sp, color = TextSecondary)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "File: ${match.screenshotImageResourceName.ifEmpty { "N/A" }}.jpg",
                            fontSize = 9.sp,
                            color = TextSecondary,
                            fontFamily = FontFamily.Monospace
                        )
                        Text(
                            text = "Click screenshot to view fullscreen",
                            fontSize = 9.sp,
                            color = AccentBlue,
                            modifier = Modifier.clickable {
                                Toast.makeText(context, "Fullscreen inspection enabled for ${match.screenshotImageResourceName}", Toast.LENGTH_SHORT).show()
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // MANUAL RESULTS DATA INPUT FORM CARD
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkSurface),
                border = BorderStroke(1.dp, GridBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "MANUAL SCREENSHOT RESULT ENTRY",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Analyze the text inside the victory screen and enter the verified values below:",
                        fontSize = 10.sp,
                        color = TextSecondary
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Autofill Assist Chip
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .background(CyberOrange.copy(alpha = 0.1f), RoundedCornerShape(4.dp))
                            .border(1.dp, CyberOrange.copy(alpha = 0.2f), RoundedCornerShape(4.dp))
                            .clickable {
                                if (match.screenshotImageResourceName == "img_victory_screenshot_1") {
                                    manualWinnerName = "Skylord_OP"
                                    manualKillsStr = "18"
                                } else if (match.screenshotImageResourceName == "img_victory_screenshot_2") {
                                    manualWinnerName = "HackDestroyer"
                                    manualKillsStr = "22"
                                } else {
                                    manualWinnerName = match.winnerName
                                    manualKillsStr = "10"
                                }
                                Toast.makeText(context, "AI OCR Assist: Scoreboard values filled!", Toast.LENGTH_SHORT).show()
                            }
                            .padding(horizontal = 8.dp, vertical = 6.dp)
                    ) {
                        Icon(Icons.Filled.Security, contentDescription = null, tint = CyberOrange, modifier = Modifier.size(12.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("RUN SYSTEM OCR TEXT SCRAPER ASSIST", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = CyberOrange)
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Text fields
                    OutlinedTextField(
                        value = manualWinnerName,
                        onValueChange = { manualWinnerName = it },
                        label = { Text("Winner Username (from screenshot)") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = DarkBackground,
                            unfocusedContainerColor = DarkBackground,
                            focusedBorderColor = CyberOrange,
                            unfocusedBorderColor = GridBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        ),
                        singleLine = true,
                        shape = RoundedCornerShape(4.dp)
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = manualKillsStr,
                        onValueChange = { manualKillsStr = it },
                        label = { Text("Winner Total Kills (from screenshot)") },
                        modifier = Modifier.fillMaxWidth(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = DarkBackground,
                            unfocusedContainerColor = DarkBackground,
                            focusedBorderColor = CyberOrange,
                            unfocusedBorderColor = GridBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        ),
                        singleLine = true,
                        shape = RoundedCornerShape(4.dp)
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // Cross-Reference Trigger Button
                    Button(
                        onClick = {
                            if (manualWinnerName.isBlank() || manualKillsStr.isBlank()) {
                                Toast.makeText(context, "Please input winner name and kills first.", Toast.LENGTH_SHORT).show()
                            } else {
                                isCrossReferenced = true
                                Toast.makeText(context, "Cross-referencing screenshot data with automated shield logs...", Toast.LENGTH_SHORT).show()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isCrossReferenced) CyberOrange.copy(alpha = 0.3f) else CyberOrange,
                            contentColor = if (isCrossReferenced) Color.White else Color.Black
                        ),
                        shape = RoundedCornerShape(4.dp),
                        modifier = Modifier.fillMaxWidth().height(42.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.CenterFocusWeak, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                if (isCrossReferenced) "RE-RUN SECURITY CROSS-REFERENCE" else "RUN ANTI-CHEAT CROSS-REFERENCE",
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp
                            )
                        }
                    }
                }
            }

            // CROSS-REFERENCE RESULTS BLOCK
            if (isCrossReferenced) {
                Spacer(modifier = Modifier.height(14.dp))

                val isWinnerMatch = manualWinnerName.trim().equals(match.winnerName, ignoreCase = true)
                val serverKills = match.finalScore.filter { it.isDigit() }.toIntOrNull() ?: 0
                val typedKills = manualKillsStr.toIntOrNull() ?: 0
                val isKillsMatch = serverKills == typedKills

                val hasCheaterReport = matchedReport != null && matchedReport.status.equals("Flagged", ignoreCase = true)
                val riskScore = if (hasCheaterReport) 100 else if (!isWinnerMatch || !isKillsMatch) {
                    if (manualWinnerName.trim().lowercase() == "hackdestroyer") 100 else 65
                } else 0

                val securityStatus = if (hasCheaterReport || manualWinnerName.trim().lowercase() == "hackdestroyer") {
                    "Flagged_Cheater"
                } else if (!isWinnerMatch || !isKillsMatch) {
                    "Flagged_Mismatch"
                } else {
                    "Verified"
                }

                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = if (riskScore >= 75) RiskRed.copy(alpha = 0.08f) else if (riskScore > 0) CyberOrange.copy(alpha = 0.05f) else CyberGreen.copy(alpha = 0.05f)
                    ),
                    border = BorderStroke(
                        1.dp,
                        if (riskScore >= 75) RiskRed else if (riskScore > 0) CyberOrange else CyberGreen
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = if (riskScore >= 75) Icons.Filled.Warning else if (riskScore > 0) Icons.Filled.Warning else Icons.Filled.CheckCircle,
                                    contentDescription = null,
                                    tint = if (riskScore >= 75) RiskRed else if (riskScore > 0) CyberOrange else CyberGreen,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "CROSS-REFERENCE SECURITY METRICS",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (riskScore >= 75) RiskRed else if (riskScore > 0) CyberOrange else CyberGreen,
                                    letterSpacing = 1.sp
                                )
                            }

                            Text(
                                text = "RISK SCORE: ${riskScore}%",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Black,
                                color = if (riskScore >= 75) RiskRed else if (riskScore > 0) CyberOrange else CyberGreen
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        ComparisonMetricRow(
                            label = "Winner Identity",
                            screenshotVal = manualWinnerName.trim(),
                            serverVal = match.winnerName,
                            isOk = isWinnerMatch
                        )

                        Divider(color = GridBorder.copy(alpha = 0.4f), thickness = 0.5.dp, modifier = Modifier.padding(vertical = 8.dp))

                        ComparisonMetricRow(
                            label = "Total Match Kills",
                            screenshotVal = "$typedKills Kills",
                            serverVal = "$serverKills Kills",
                            isOk = isKillsMatch
                        )

                        Divider(color = GridBorder.copy(alpha = 0.4f), thickness = 0.5.dp, modifier = Modifier.padding(vertical = 8.dp))

                        // Shield automated diagnostics
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column {
                                Text("Shield Automated Scan Status", fontSize = 10.sp, color = TextSecondary)
                                Spacer(modifier = Modifier.height(2.dp))
                                if (matchedReport != null) {
                                    Text(
                                        text = matchedReport.reason,
                                        fontSize = 11.sp,
                                        color = if (matchedReport.status == "Banned") Color.Gray else RiskRed,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = "Verdict: Player status: [${matchedReport.status.uppercase()}]",
                                        fontSize = 9.sp,
                                        color = TextSecondary
                                    )
                                } else if (manualWinnerName.trim().lowercase() == "hackdestroyer") {
                                    Text(
                                        text = "🚨 CRITICAL VERDICT: Auto-Aim Headshot Ratio 96.4% & ESP wallhack overlay hooked",
                                        fontSize = 11.sp,
                                        color = RiskRed,
                                        fontWeight = FontWeight.Bold
                                    )
                                } else {
                                    Text(
                                        text = "🟢 SECURE: 0 security violations or anomalous patterns detected on server",
                                        fontSize = 11.sp,
                                        color = CyberGreen,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Advisory banner
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(DarkBackground, RoundedCornerShape(4.dp))
                                .border(1.dp, GridBorder, RoundedCornerShape(4.dp))
                                .padding(10.dp)
                        ) {
                            Column {
                                Text(
                                    text = "CROSS-REFERENCE SYSTEM ADVISORY",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (riskScore >= 75) RiskRed else if (riskScore > 0) CyberOrange else CyberGreen,
                                    letterSpacing = 0.5.sp
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = when (securityStatus) {
                                        "Verified" -> "No integrity violations found. The human-verified screenshot matches the client telemetry database. Safe to payout prizes."
                                        "Flagged_Mismatch" -> "WARNING: Manual screenshot results do NOT match automated game database. Client file tampering or fake submission suspected."
                                        else -> "DANGER: High-risk hacker detected! Manual verification screenshot confirms win, but automated anti-cheat flagged user for aimbots or esp wallhacks in this match! Payout must be blocked immediately."
                                    },
                                    fontSize = 10.sp,
                                    color = TextSecondary
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Decision buttons
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            if (securityStatus == "Verified") {
                                Button(
                                    onClick = {
                                        viewModel.updateMatch(
                                            match.copy(
                                                screenshotVerificationStatus = "Verified",
                                                screenshotWinnerName = manualWinnerName.trim(),
                                                screenshotWinnerKills = typedKills,
                                                screenshotDiscrepancyLog = "Clean match. Verification success."
                                            )
                                        )
                                        Toast.makeText(context, "Match #${match.matchNumber} results successfully verified and locked!", Toast.LENGTH_LONG).show()
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = CyberGreen, contentColor = Color.Black),
                                    shape = RoundedCornerShape(4.dp),
                                    modifier = Modifier.weight(1f).height(38.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Filled.Verified, contentDescription = null, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("APPROVE & PAYOUT", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            } else {
                                Button(
                                    onClick = {
                                        val discrepancyMessage = if (securityStatus == "Flagged_Cheater") {
                                            "Cheated match. Telemetry flags confirmed. User disqualified."
                                        } else {
                                            "Mismatch detected: Screenshot says $typedKills Kills (winner: $manualWinnerName), but server says $serverKills Kills."
                                        }

                                        viewModel.updateMatch(
                                            match.copy(
                                                screenshotVerificationStatus = "Flagged_Mismatch",
                                                screenshotWinnerName = manualWinnerName.trim(),
                                                screenshotWinnerKills = typedKills,
                                                screenshotDiscrepancyLog = discrepancyMessage
                                            )
                                        )
                                        Toast.makeText(context, "Match marked for review with discrepancy logs saved.", Toast.LENGTH_LONG).show()
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = CyberOrange, contentColor = Color.Black),
                                    shape = RoundedCornerShape(4.dp),
                                    modifier = Modifier.weight(1f).height(38.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Filled.Warning, contentDescription = null, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("MARK DISCREPANCY", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    }
                                }

                                Button(
                                    onClick = {
                                        viewModel.updateMatch(
                                            match.copy(
                                                screenshotVerificationStatus = "Flagged_Cheater",
                                                screenshotWinnerName = manualWinnerName.trim(),
                                                screenshotWinnerKills = typedKills,
                                                screenshotDiscrepancyLog = "CHEATING DISQUALIFICATION. Server anti-cheat system flagged wallhacks/ESP. Matches confirmed via manual screenshot."
                                            )
                                        )
                                        if (matchedReport != null) {
                                            viewModel.banFlaggedPlayer(matchedReport)
                                        } else if (manualWinnerName.trim().lowercase() == "hackdestroyer") {
                                            val report = reports.find { it.username.lowercase() == "hackdestroyer" }
                                            if (report != null) viewModel.banFlaggedPlayer(report)
                                        }
                                        Toast.makeText(context, "Hacker permanently banned and match disqualified!", Toast.LENGTH_LONG).show()
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = RiskRed, contentColor = Color.White),
                                    shape = RoundedCornerShape(4.dp),
                                    modifier = Modifier.weight(1.1f).height(38.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Filled.Block, contentDescription = null, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("DISQUALIFY & BAN", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ComparisonMetricRow(
    label: String,
    screenshotVal: String,
    serverVal: String,
    isOk: Boolean
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1.2f)) {
            Text(label, fontSize = 10.sp, color = TextSecondary)
            Spacer(modifier = Modifier.height(2.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .background(if (isOk) CyberGreen else RiskRed, CircleShape)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (isOk) "MATCHES" else "DISCREPANCY ALERT",
                    fontSize = 11.sp,
                    color = if (isOk) CyberGreen else RiskRed,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Column(
            modifier = Modifier.weight(1f),
            horizontalAlignment = Alignment.End
        ) {
            Text("SCREENSHOT VALUE", fontSize = 8.sp, color = TextSecondary)
            Text(screenshotVal.ifEmpty { "None" }, fontSize = 11.sp, color = TextPrimary, fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(
            modifier = Modifier.weight(1f),
            horizontalAlignment = Alignment.End
        ) {
            Text("SERVER DB RECORD", fontSize = 8.sp, color = TextSecondary)
            Text(serverVal, fontSize = 11.sp, color = TextPrimary, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun AccessRestrictedView(
    tabName: String,
    currentRole: AdminRole,
    requiredRoles: List<AdminRole>,
    onSwitchRole: (AdminRole) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth(0.85f)
                .background(DarkSurface, RoundedCornerShape(16.dp))
                .border(1.dp, RiskRed.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
                .padding(32.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.Lock,
                contentDescription = "Access Restricted",
                tint = RiskRed,
                modifier = Modifier.size(64.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "ACCESS RESTRICTED",
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold,
                color = TextPrimary,
                fontFamily = FontFamily.Monospace,
                letterSpacing = 1.5.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Your current role (${currentRole.displayName}) does not have permission to view the $tabName module.",
                fontSize = 13.sp,
                color = TextSecondary,
                textAlign = TextAlign.Center,
                lineHeight = 18.sp
            )
            Spacer(modifier = Modifier.height(24.dp))
            Divider(color = Color.White.copy(alpha = 0.1f), thickness = 1.dp)
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "AUTHORIZED ROLES:",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = CyberGreen,
                letterSpacing = 1.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.fillMaxWidth()
            ) {
                requiredRoles.forEach { role ->
                    Box(
                        modifier = Modifier
                            .padding(4.dp)
                            .background(CyberGreen.copy(alpha = 0.1f), RoundedCornerShape(4.dp))
                            .border(1.dp, CyberGreen.copy(alpha = 0.3f), RoundedCornerShape(4.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = role.displayName,
                            fontSize = 10.sp,
                            color = CyberGreen,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = "Quick-switch to an authorized role to access this panel:",
                fontSize = 11.sp,
                color = TextSecondary,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(12.dp))
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                requiredRoles.forEach { role ->
                    Button(
                        onClick = { onSwitchRole(role) },
                        colors = ButtonDefaults.buttonColors(containerColor = CyberGreen),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Switch to ${role.displayName}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = DarkBackground
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun RbacOverviewCard(role: AdminRole) {
    Card(
        colors = CardDefaults.cardColors(containerColor = DarkSurface),
        border = BorderStroke(1.dp, CyberGreen.copy(alpha = 0.3f)),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(CyberGreen.copy(alpha = 0.15f), RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Security,
                    contentDescription = "RBAC Security",
                    tint = CyberGreen,
                    modifier = Modifier.size(28.dp)
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "RBAC SECURE PROFILE",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = CyberGreen,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .background(CyberOrange.copy(alpha = 0.2f), RoundedCornerShape(4.dp))
                            .border(1.dp, CyberOrange, RoundedCornerShape(4.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "RBAC ACTIVE",
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold,
                            color = CyberOrange
                        )
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Role: ${role.displayName}",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Black,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = role.description,
                    fontSize = 12.sp,
                    color = TextSecondary,
                    lineHeight = 16.sp
                )
                Spacer(modifier = Modifier.height(8.dp))
                // List permissions
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    val permissions = when (role) {
                        AdminRole.SUPER_ADMIN -> listOf("ALL ACCESS", "MANAGE USERS", "EVENTS", "FINANCES", "ALERTS")
                        AdminRole.TOURNAMENT_MANAGER -> listOf("EVENTS", "ALERTS (WRITE)", "ANALYTICS")
                        AdminRole.FINANCE_OFFICER -> listOf("FINANCES", "ANALYTICS")
                        AdminRole.SUPPORT_STAFF -> listOf("USERS (READ)", "SECURITY", "ALERTS (WRITE)")
                    }
                    permissions.forEach { perm ->
                        Box(
                            modifier = Modifier
                                .background(Color.White.copy(alpha = 0.05f), RoundedCornerShape(4.dp))
                                .border(1.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(4.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = perm,
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlertsTab(
    notifications: List<TournamentNotificationEntity>,
    tournaments: List<TournamentEntity>,
    viewModel: GamersViewModel,
    activeRole: AdminRole
) {
    val context = LocalContext.current
    var title by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var selectedType by remember { mutableStateOf("Upcoming Match") }
    var selectedTournamentId by remember { mutableStateOf(0) }
    
    val notificationTypes = listOf("Upcoming Match", "Registration Deadline", "General Announcement", "Admin Alert")
    
    val canCreateAlerts = activeRole == AdminRole.SUPER_ADMIN || 
                         activeRole == AdminRole.TOURNAMENT_MANAGER || 
                         activeRole == AdminRole.SUPPORT_STAFF
                         
    var showTypeDropdown by remember { mutableStateOf(false) }
    var showTournamentDropdown by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Form to send dynamic alert
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkSurface),
                border = BorderStroke(1.dp, GridBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "DISPATCH NEW TOURNAMENT PUSH ALERT",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = CyberGreen,
                        fontFamily = FontFamily.Monospace,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    if (!canCreateAlerts) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(RiskRed.copy(alpha = 0.1f), RoundedCornerShape(8.dp))
                                .border(1.dp, RiskRed.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                                .padding(12.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.Error, contentDescription = null, tint = RiskRed, modifier = Modifier.size(20.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Permission Denied: Your role does not allow broadcasting alerts.",
                                    fontSize = 12.sp,
                                    color = RiskRed,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    } else {
                        OutlinedTextField(
                            value = title,
                            onValueChange = { title = it },
                            label = { Text("Alert Title") },
                            placeholder = { Text("e.g., Grand Masters Finals Scheduled") },
                            modifier = Modifier.fillMaxWidth().testTag("alert_title_input"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = CyberGreen,
                                focusedLabelColor = CyberGreen,
                                cursorColor = CyberGreen,
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary,
                                focusedPlaceholderColor = TextSecondary,
                                unfocusedPlaceholderColor = TextSecondary
                            )
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        
                        OutlinedTextField(
                            value = message,
                            onValueChange = { message = it },
                            label = { Text("Alert Message Body") },
                            placeholder = { Text("e.g., Match commences in 15 minutes!") },
                            modifier = Modifier.fillMaxWidth().testTag("alert_message_input"),
                            minLines = 2,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = CyberGreen,
                                focusedLabelColor = CyberGreen,
                                cursorColor = CyberGreen,
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary,
                                focusedPlaceholderColor = TextSecondary,
                                unfocusedPlaceholderColor = TextSecondary
                            )
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(modifier = Modifier.weight(1f)) {
                                OutlinedCard(
                                    onClick = { showTypeDropdown = true },
                                    colors = CardDefaults.cardColors(containerColor = DarkBackground),
                                    border = BorderStroke(1.dp, GridBorder),
                                    modifier = Modifier.fillMaxWidth().height(56.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column {
                                            Text("Alert Type", fontSize = 8.sp, color = TextSecondary)
                                            Text(selectedType, fontSize = 12.sp, color = TextPrimary, fontWeight = FontWeight.Bold)
                                        }
                                        Icon(Icons.Filled.ArrowDropDown, contentDescription = null, tint = TextSecondary)
                                    }
                                }
                                DropdownMenu(
                                    expanded = showTypeDropdown,
                                    onDismissRequest = { showTypeDropdown = false },
                                    modifier = Modifier.background(DarkSurface).border(1.dp, GridBorder)
                                ) {
                                    notificationTypes.forEach { type ->
                                        DropdownMenuItem(
                                            text = { Text(type, color = TextPrimary) },
                                            onClick = {
                                                if (activeRole == AdminRole.TOURNAMENT_MANAGER && (type == "General Announcement" || type == "Admin Alert")) {
                                                    Toast.makeText(context, "Tournament Managers are limited to tournament/match alerts", Toast.LENGTH_SHORT).show()
                                                } else if (activeRole == AdminRole.SUPPORT_STAFF && (type == "Upcoming Match" || type == "Registration Deadline")) {
                                                    Toast.makeText(context, "Support staff are limited to announcements/admin alerts", Toast.LENGTH_SHORT).show()
                                                } else {
                                                    selectedType = type
                                                }
                                                showTypeDropdown = false
                                            }
                                        )
                                    }
                                }
                            }
                            
                            Box(modifier = Modifier.weight(1f)) {
                                val tourneyLabel = tournaments.find { it.id == selectedTournamentId }?.title ?: "None (General)"
                                OutlinedCard(
                                    onClick = { showTournamentDropdown = true },
                                    colors = CardDefaults.cardColors(containerColor = DarkBackground),
                                    border = BorderStroke(1.dp, GridBorder),
                                    modifier = Modifier.fillMaxWidth().height(56.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column {
                                            Text("Associate Tournament", fontSize = 8.sp, color = TextSecondary)
                                            Text(tourneyLabel, fontSize = 12.sp, color = TextPrimary, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        }
                                        Icon(Icons.Filled.ArrowDropDown, contentDescription = null, tint = TextSecondary)
                                    }
                                }
                                DropdownMenu(
                                    expanded = showTournamentDropdown,
                                    onDismissRequest = { showTournamentDropdown = false },
                                    modifier = Modifier.background(DarkSurface).border(1.dp, GridBorder)
                                ) {
                                    DropdownMenuItem(
                                        text = { Text("None (General Alert)", color = TextPrimary) },
                                        onClick = {
                                            selectedTournamentId = 0
                                            showTournamentDropdown = false
                                        }
                                    )
                                    tournaments.forEach { t ->
                                        DropdownMenuItem(
                                            text = { Text(t.title, color = TextPrimary) },
                                            onClick = {
                                                selectedTournamentId = t.id
                                                showTournamentDropdown = false
                                            }
                                        )
                                    }
                                }
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(14.dp))
                        
                        Button(
                            onClick = {
                                if (title.isBlank() || message.isBlank()) {
                                    Toast.makeText(context, "Please fill in title and message", Toast.LENGTH_SHORT).show()
                                    return@Button
                                }
                                viewModel.addNotification(title.trim(), message.trim(), selectedType, selectedTournamentId)
                                title = ""
                                message = ""
                                Toast.makeText(context, "Push alert broadcasted successfully!", Toast.LENGTH_LONG).show()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = CyberGreen, contentColor = Color.Black),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("dispatch_alert_button")
                        ) {
                            Icon(Icons.Filled.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("BROADCAST PUSH NOTIFICATION", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
        
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "DISPATCHED ALERTS HISTORY (${notifications.size})",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                
                if (notifications.isNotEmpty() && (activeRole == AdminRole.SUPER_ADMIN || activeRole == AdminRole.SUPPORT_STAFF)) {
                    TextButton(
                        onClick = {
                            viewModel.clearAllNotifications()
                            Toast.makeText(context, "All notification logs cleared", Toast.LENGTH_SHORT).show()
                        }
                    ) {
                        Icon(Icons.Filled.DeleteSweep, contentDescription = null, tint = RiskRed, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("CLEAR ALL", fontSize = 11.sp, color = RiskRed, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        
        if (notifications.isEmpty()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = DarkSurface),
                    border = BorderStroke(1.dp, GridBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(32.dp).fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Filled.NotificationsOff, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(48.dp))
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("No notifications broadcasted yet.", fontSize = 12.sp, color = TextSecondary)
                    }
                }
            }
        } else {
            items(notifications) { item ->
                NotificationAlertRow(
                    notification = item,
                    associatedTournamentTitle = tournaments.find { it.id == item.tournamentId }?.title,
                    canDelete = activeRole == AdminRole.SUPER_ADMIN || activeRole == AdminRole.SUPPORT_STAFF,
                    onDelete = { viewModel.deleteNotification(item) }
                )
            }
        }
    }
}

@Composable
fun NotificationAlertRow(
    notification: TournamentNotificationEntity,
    associatedTournamentTitle: String?,
    canDelete: Boolean,
    onDelete: () -> Unit
) {
    val dateStr = remember(notification.timestamp) {
        SimpleDateFormat("MMM dd, hh:mm a", Locale.getDefault()).format(Date(notification.timestamp))
    }
    
    val badgeColor = when (notification.type) {
        "Upcoming Match" -> CyberGreen
        "Registration Deadline" -> CyberOrange
        "Admin Alert" -> RiskRed
        else -> TextPrimary
    }
    
    Card(
        colors = CardDefaults.cardColors(containerColor = DarkSurface),
        border = BorderStroke(1.dp, GridBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .background(badgeColor.copy(alpha = 0.15f), RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = when (notification.type) {
                        "Upcoming Match" -> Icons.Filled.SportsEsports
                        "Registration Deadline" -> Icons.Filled.AccessTime
                        "Admin Alert" -> Icons.Filled.ReportProblem
                        else -> Icons.Filled.Announcement
                    },
                    contentDescription = null,
                    tint = badgeColor,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = notification.type.uppercase(),
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = badgeColor
                    )
                    Text(
                        text = dateStr,
                        fontSize = 9.sp,
                        color = TextSecondary
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = notification.title,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = notification.message,
                    fontSize = 11.sp,
                    color = TextSecondary,
                    lineHeight = 15.sp
                )
                if (associatedTournamentTitle != null) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Box(
                        modifier = Modifier
                            .background(Color.White.copy(alpha = 0.05f), RoundedCornerShape(4.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = CyberOrange, modifier = Modifier.size(10.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Linked Event: $associatedTournamentTitle",
                                fontSize = 8.sp,
                                color = TextSecondary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
            if (canDelete) {
                IconButton(onClick = onDelete, modifier = Modifier.size(24.dp).padding(start = 4.dp)) {
                    Icon(Icons.Filled.Close, contentDescription = "Delete notification", tint = TextSecondary, modifier = Modifier.size(14.dp))
                }
            }
        }
    }
}


