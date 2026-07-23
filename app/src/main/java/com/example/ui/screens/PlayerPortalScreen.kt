package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.entities.PaymentEntity
import com.example.data.entities.TournamentEntity
import com.example.data.entities.UserEntity
import com.example.data.entities.TournamentNotificationEntity
import com.example.ui.GamersViewModel
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlayerPortalScreen(
    viewModel: GamersViewModel,
    onSwitchToAdmin: () -> Unit,
    initialUserUid: String = "",
    onLogout: () -> Unit = {}
) {
    val context = LocalContext.current
    var currentTab by remember { mutableStateOf(0) } // 0: Home, 1: My Tourneys, 2: Wallet, 3: Profile

    // Database states
    val users by viewModel.allUsers.collectAsStateWithLifecycle()
    val tournaments by viewModel.allTournaments.collectAsStateWithLifecycle()
    val payments by viewModel.allPayments.collectAsStateWithLifecycle()
    val reports by viewModel.allAntiCheatReports.collectAsStateWithLifecycle()

    // Active playing profile (let's default to Viper_FF or first active user, and let user switch)
    var selectedUserUid by remember { mutableStateOf("") }
    
    val activeUser = users.find { it.uid == selectedUserUid } ?: users.find { it.status == "Active" } ?: users.firstOrNull()

    // Initialize selectedUserUid once loaded
    LaunchedEffect(users) {
        if (selectedUserUid.isEmpty() && users.isNotEmpty()) {
            selectedUserUid = if (initialUserUid.isNotEmpty() && users.any { it.uid == initialUserUid }) {
                initialUserUid
            } else {
                users.firstOrNull { it.status == "Active" }?.uid ?: users.first().uid
            }
        }
    }

    Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = DarkSurface,
                contentColor = TextPrimary
            ) {
                NavigationBarItem(
                    selected = currentTab == 0,
                    onClick = { currentTab = 0 },
                    icon = { Icon(Icons.Filled.SportsEsports, contentDescription = "Home") },
                    label = { Text("Home", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = CyberGreen,
                        selectedTextColor = CyberGreen,
                        unselectedIconColor = TextSecondary,
                        unselectedTextColor = TextSecondary,
                        indicatorColor = DarkCard
                    )
                )
                NavigationBarItem(
                    selected = currentTab == 1,
                    onClick = { currentTab = 1 },
                    icon = { Icon(Icons.Filled.EmojiEvents, contentDescription = "My Tournaments") },
                    label = { Text("My Tourneys", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = CyberGreen,
                        selectedTextColor = CyberGreen,
                        unselectedIconColor = TextSecondary,
                        unselectedTextColor = TextSecondary,
                        indicatorColor = DarkCard
                    )
                )
                NavigationBarItem(
                    selected = currentTab == 2,
                    onClick = { currentTab = 2 },
                    icon = { Icon(Icons.Filled.AccountBalanceWallet, contentDescription = "Wallet") },
                    label = { Text("Wallet", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = CyberGreen,
                        selectedTextColor = CyberGreen,
                        unselectedIconColor = TextSecondary,
                        unselectedTextColor = TextSecondary,
                        indicatorColor = DarkCard
                    )
                )
                NavigationBarItem(
                    selected = currentTab == 3,
                    onClick = { currentTab = 3 },
                    icon = { Icon(Icons.Filled.Person, contentDescription = "Profile") },
                    label = { Text("Profile", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = CyberGreen,
                        selectedTextColor = CyberGreen,
                        unselectedIconColor = TextSecondary,
                        unselectedTextColor = TextSecondary,
                        indicatorColor = DarkCard
                    )
                )
            }
        },
        containerColor = DarkBackground
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Top Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(DarkSurface)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_the_gamer_logo_1784045437807),
                        contentDescription = "THE GAMER Logo",
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(6.dp))
                    )
                    Column {
                        Text(
                            text = "THE GAMERS",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Black,
                            color = CyberGreen
                        )
                        Text(
                            text = "Player Dashboard",
                            fontSize = 11.sp,
                            color = TextSecondary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                // Header Actions
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val notifications by viewModel.allNotifications.collectAsStateWithLifecycle()
                    val unreadCount = remember(notifications) { notifications.count { !it.isRead } }
                    var showNotificationDialog by remember { mutableStateOf(false) }

                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(DarkCard)
                            .clickable { showNotificationDialog = true }
                            .padding(6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Notifications,
                            contentDescription = "Notifications",
                            tint = if (unreadCount > 0) CyberOrange else TextPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                        if (unreadCount > 0) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(CyberGreen)
                            )
                        }
                    }

                    if (showNotificationDialog) {
                        PlayerNotificationDialog(
                            notifications = notifications,
                            viewModel = viewModel,
                            onDismiss = { showNotificationDialog = false }
                        )
                    }

                    // Switch to Admin Button
                    Button(
                        onClick = onSwitchToAdmin,
                        colors = ButtonDefaults.buttonColors(containerColor = CyberOrange),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                        modifier = Modifier.testTag("switch_to_admin_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AdminPanelSettings,
                            contentDescription = "Admin View",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Admin Panel", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }

                    // Logout Button
                    IconButton(
                        onClick = onLogout,
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(RiskRed.copy(alpha = 0.15f))
                            .border(1.dp, RiskRed.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                            .testTag("logout_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Logout,
                            contentDescription = "Log out",
                            tint = RiskRed,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            // Quick Active User Switcher Header
            if (users.isNotEmpty()) {
                Surface(
                    color = DarkCard,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                        Text(
                            text = "PLAYING AS PROFILE:",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = TextSecondary,
                            letterSpacing = 1.sp
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            users.forEach { u ->
                                val isSelected = u.uid == activeUser?.uid
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(20.dp))
                                        .background(if (isSelected) CyberGreen.copy(alpha = 0.15f) else Color.Transparent)
                                        .border(
                                            width = 1.dp,
                                            color = if (isSelected) CyberGreen else GridBorder,
                                            shape = RoundedCornerShape(20.dp)
                                        )
                                        .clickable { selectedUserUid = u.uid }
                                        .padding(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(
                                                when (u.status) {
                                                    "Active" -> CyberGreen
                                                    "Banned" -> RiskRed
                                                    else -> CyberOrange
                                                }
                                            )
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = u.username,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) CyberGreen else TextPrimary
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (activeUser == null) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .wrapContentSize(Alignment.Center)
                ) {
                    CircularProgressIndicator(color = CyberGreen)
                }
            } else {
                // Main content switching based on currentTab
                Crossfade(targetState = currentTab, label = "tab_fade") { tab ->
                    when (tab) {
                        0 -> PlayerHomeScreen(
                            viewModel = viewModel,
                            activeUser = activeUser,
                            tournaments = tournaments,
                            payments = payments
                        )
                        1 -> MyTournamentsScreen(
                            viewModel = viewModel,
                            activeUser = activeUser,
                            tournaments = tournaments,
                            payments = payments
                        )
                        2 -> PlayerWalletScreen(
                            viewModel = viewModel,
                            activeUser = activeUser,
                            payments = payments
                        )
                        3 -> PlayerProfileScreen(
                            viewModel = viewModel,
                            activeUser = activeUser,
                            reports = reports
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PlayerHomeScreen(
    viewModel: GamersViewModel,
    activeUser: UserEntity,
    tournaments: List<TournamentEntity>,
    payments: List<PaymentEntity>
) {
    val context = LocalContext.current

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Hero Image Banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .border(1.dp, CyberGreen.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ff_tournament_banner),
                    contentDescription = "Esports Banner",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                // Dark Gradient overlay
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.85f))
                            )
                        )
                )
                // Text overlay
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(16.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(RiskRed)
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                "LIVE",
                                color = Color.White,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            "FREE FIRE TOURNEYS",
                            color = CyberOrange,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Elite Combat Arena Live",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Black
                    )
                }
            }
        }

        // Active Player Overview Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkSurface),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, GridBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(CyberGreen.copy(alpha = 0.15f))
                                .border(1.dp, CyberGreen, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.SportsEsports,
                                contentDescription = "Active",
                                tint = CyberGreen,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = activeUser.username,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                            Text(
                                text = "UID: ${activeUser.uid}",
                                fontSize = 11.sp,
                                color = TextSecondary
                            )
                        }
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "WALLET",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextSecondary
                        )
                        Text(
                            text = "₹${String.format("%.2f", activeUser.balance)}",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Black,
                            color = CyberGreen
                        )
                    }
                }
            }
        }

        // Tournaments Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "UPCOMING MATCHES",
                    fontWeight = FontWeight.Black,
                    fontSize = 14.sp,
                    color = TextPrimary,
                    letterSpacing = 1.sp
                )
                Text(
                    text = "${tournaments.count { it.status == "Upcoming" }} Tourneys",
                    fontSize = 11.sp,
                    color = CyberGreen,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // List of tournaments
        if (tournaments.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No tournaments available", color = TextSecondary)
                }
            }
        } else {
            items(tournaments) { tourney ->
                val alreadyJoined = payments.any {
                    it.userUid == activeUser.uid &&
                    it.tournamentId == tourney.id &&
                    it.paymentType == "Entry Fee" &&
                    it.status == "Approved"
                }

                val percentFilled = if (tourney.slotsTotal > 0) {
                    (tourney.slotsFilled.toFloat() / tourney.slotsTotal.toFloat())
                } else 0f

                Card(
                    colors = CardDefaults.cardColors(containerColor = DarkSurface),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, if (alreadyJoined) CyberGreen.copy(alpha = 0.6f) else GridBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("tourney_list_item_${tourney.id}")
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = tourney.title,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Black,
                                    color = TextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(DarkCard)
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = tourney.gameMode.uppercase(),
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = CyberOrange
                                        )
                                    }
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(
                                                when (tourney.status) {
                                                    "Upcoming" -> CyberGreen.copy(alpha = 0.15f)
                                                    "Ongoing" -> CyberOrange.copy(alpha = 0.15f)
                                                    else -> TextSecondary.copy(alpha = 0.15f)
                                                }
                                            )
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = tourney.status.uppercase(),
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = when (tourney.status) {
                                                "Upcoming" -> CyberGreen
                                                "Ongoing" -> CyberOrange
                                                else -> TextSecondary
                                            }
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                val matchTimeStr = remember(tourney.scheduledTime) {
                                    SimpleDateFormat("MMM dd, yyyy - hh:mm a", Locale.getDefault()).format(Date(tourney.scheduledTime))
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Outlined.AccessTime,
                                        contentDescription = "Match Time",
                                        tint = CyberOrange,
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = matchTimeStr,
                                        fontSize = 11.sp,
                                        color = TextSecondary,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                TournamentCountdownTimer(scheduledTime = tourney.scheduledTime)
                            }

                            // Entry fee badge
                            Column(horizontalAlignment = Alignment.End) {
                                Text("ENTRY FEE", fontSize = 8.sp, color = TextSecondary, fontWeight = FontWeight.Bold)
                                Text("₹${tourney.entryFee.toInt()}", fontSize = 16.sp, fontWeight = FontWeight.Black, color = CyberGreen)
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Slots details with linear progress bar
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Slots: ${tourney.slotsFilled}/${tourney.slotsTotal}",
                                fontSize = 11.sp,
                                color = TextSecondary,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = "Prize Pool: ₹${tourney.prizePool.toInt()}",
                                fontSize = 11.sp,
                                color = CyberOrange,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        LinearProgressIndicator(
                            progress = { percentFilled },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(CircleShape),
                            color = if (alreadyJoined) CyberGreen else CyberOrange,
                            trackColor = DarkCard
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        // Action button
                        if (alreadyJoined) {
                            Button(
                                onClick = {},
                                enabled = false,
                                colors = ButtonDefaults.buttonColors(
                                    disabledContainerColor = CyberGreen.copy(alpha = 0.15f),
                                    disabledContentColor = CyberGreen
                                ),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Filled.CheckCircle, contentDescription = "Registered", modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("REGISTERED FOR TOURNAMENT", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        } else if (tourney.status == "Upcoming") {
                            val isFull = tourney.slotsFilled >= tourney.slotsTotal
                            Button(
                                onClick = {
                                    if (activeUser.status == "Banned") {
                                        Toast.makeText(context, "Cannot join: Account is Banned!", Toast.LENGTH_SHORT).show()
                                        return@Button
                                    }
                                    viewModel.joinTournament(
                                        userUid = activeUser.uid,
                                        tournament = tourney,
                                        onSuccess = {
                                            Toast.makeText(context, "Successfully joined ${tourney.title}!", Toast.LENGTH_LONG).show()
                                        },
                                        onError = { errorMsg ->
                                            Toast.makeText(context, errorMsg, Toast.LENGTH_LONG).show()
                                        }
                                    )
                                },
                                enabled = !isFull,
                                colors = ButtonDefaults.buttonColors(containerColor = CyberGreen),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.fillMaxWidth().testTag("join_tournament_btn_${tourney.id}")
                            ) {
                                Text(
                                    text = if (isFull) "TOURNAMENT FULL" else "JOIN TOURNAMENT (₹${tourney.entryFee.toInt()})",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Black,
                                    color = DarkBackground
                                )
                            }
                        } else {
                            Button(
                                onClick = {},
                                enabled = false,
                                colors = ButtonDefaults.buttonColors(
                                    disabledContainerColor = DarkCard,
                                    disabledContentColor = TextSecondary
                                ),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("REGISTRATION CLOSED", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlayerWalletScreen(
    viewModel: GamersViewModel,
    activeUser: UserEntity,
    payments: List<PaymentEntity>
) {
    val context = LocalContext.current
    var depositAmountStr by remember { mutableStateOf("") }
    var showMetroDialog by remember { mutableStateOf(false) }
    var metroPaymentStatus by remember { mutableStateOf(0) } // 0: input pin, 1: processing, 2: success
    var metroUpiPin by remember { mutableStateOf("") }

    var withdrawAmountStr by remember { mutableStateOf("") }
    var withdrawUpiId by remember { mutableStateOf("") }

    val userTransactions = payments.filter { it.userUid == activeUser.uid }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Balance Banner Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkSurface),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, CyberGreen.copy(alpha = 0.3f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(DarkSurface, DarkCard)
                            )
                        )
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        "TOTAL AVAILABLE BALANCE",
                        fontSize = 10.sp,
                        color = TextSecondary,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "₹${String.format("%.2f", activeUser.balance)}",
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Black,
                        color = CyberGreen
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "Verified Safe Secure Wallet",
                        fontSize = 11.sp,
                        color = TextSecondary
                    )
                }
            }
        }

        // Add Money Card with Metro option
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkSurface),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, GridBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        "ADD MONEY TO WALLET",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Black,
                        color = TextPrimary,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = depositAmountStr,
                        onValueChange = { depositAmountStr = it },
                        label = { Text("Enter Amount (₹)", color = TextSecondary) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CyberGreen,
                            unfocusedBorderColor = GridBorder,
                            focusedLabelColor = CyberGreen,
                            unfocusedLabelColor = TextSecondary,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("add_money_input")
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Quick buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(100, 500, 1000).forEach { amt ->
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(DarkCard)
                                    .border(1.dp, GridBorder, RoundedCornerShape(8.dp))
                                    .clickable { depositAmountStr = amt.toString() }
                                    .padding(vertical = 10.dp)
                            ) {
                                Text(
                                    "+₹$amt",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = CyberGreen
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        "CHOOSE METRO PAYMENT SYSTEM:",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = TextSecondary,
                        letterSpacing = 0.5.sp
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    // Metro payment trigger button
                    Button(
                        onClick = {
                            val amt = depositAmountStr.toDoubleOrNull()
                            if (amt == null || amt <= 0) {
                                Toast.makeText(context, "Please enter a valid amount!", Toast.LENGTH_SHORT).show()
                                return@Button
                            }
                            metroPaymentStatus = 0
                            metroUpiPin = ""
                            showMetroDialog = true
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = AccentBlue),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth().testTag("metro_payment_button")
                    ) {
                        Icon(Icons.Filled.DirectionsTransit, contentDescription = "Metro", tint = Color.White)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            "PAY VIA METRO UPI / NETS",
                            fontWeight = FontWeight.Black,
                            fontSize = 12.sp,
                            color = Color.White
                        )
                    }
                }
            }
        }

        // Withdraw Money Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkSurface),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, GridBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        "WITHDRAW FUNDS FROM WALLET",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Black,
                        color = TextPrimary,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = withdrawAmountStr,
                        onValueChange = { withdrawAmountStr = it },
                        label = { Text("Enter Withdrawal Amount (₹)", color = TextSecondary) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CyberOrange,
                            unfocusedBorderColor = GridBorder,
                            focusedLabelColor = CyberOrange,
                            unfocusedLabelColor = TextSecondary,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("withdraw_amount_input")
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = withdrawUpiId,
                        onValueChange = { withdrawUpiId = it },
                        label = { Text("Enter UPI ID (e.g., username@upi)", color = TextSecondary) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CyberOrange,
                            unfocusedBorderColor = GridBorder,
                            focusedLabelColor = CyberOrange,
                            unfocusedLabelColor = TextSecondary,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("withdraw_upi_input")
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = {
                            val amt = withdrawAmountStr.toDoubleOrNull()
                            if (amt == null || amt <= 0) {
                                Toast.makeText(context, "Please enter a valid amount!", Toast.LENGTH_SHORT).show()
                                return@Button
                            }
                            if (withdrawUpiId.isBlank()) {
                                Toast.makeText(context, "Please enter a valid UPI ID!", Toast.LENGTH_SHORT).show()
                                return@Button
                            }
                            viewModel.withdrawMoney(
                                userUid = activeUser.uid,
                                amount = amt,
                                upiId = withdrawUpiId,
                                onSuccess = {
                                    Toast.makeText(context, "Withdrawal request of ₹$amt submitted!", Toast.LENGTH_LONG).show()
                                    withdrawAmountStr = ""
                                    withdrawUpiId = ""
                                },
                                onError = { error ->
                                    Toast.makeText(context, "Error: $error", Toast.LENGTH_LONG).show()
                                }
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = CyberOrange),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth().testTag("withdraw_money_button")
                    ) {
                        Icon(Icons.Filled.AccountBalance, contentDescription = "Bank", tint = Color.White)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            "REQUEST WITHDRAWAL (₹)",
                            fontWeight = FontWeight.Black,
                            fontSize = 12.sp,
                            color = Color.White
                        )
                    }
                }
            }
        }

        // Transaction logs Header
        item {
            Text(
                text = "TRANSACTION HISTORY",
                fontWeight = FontWeight.Black,
                fontSize = 13.sp,
                color = TextPrimary,
                letterSpacing = 1.sp
            )
        }

        if (userTransactions.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No transactions found", color = TextSecondary, fontSize = 12.sp)
                }
            }
        } else {
            items(userTransactions.sortedByDescending { it.timestamp }) { txn ->
                val isAddition = txn.paymentType == "Deposit" || txn.paymentType == "Prize Payout"
                val dateStr = SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()).format(Date(txn.timestamp))

                Card(
                    colors = CardDefaults.cardColors(containerColor = DarkSurface),
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, GridBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(if (isAddition) CyberGreen.copy(alpha = 0.15f) else CyberOrange.copy(alpha = 0.15f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (isAddition) Icons.Filled.ArrowUpward else Icons.Filled.ArrowDownward,
                                    contentDescription = null,
                                    tint = if (isAddition) CyberGreen else CyberOrange,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = txn.tournamentTitle,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "TXN: ${txn.transactionId} | $dateStr${if (txn.status != "Approved") " | ${txn.status.uppercase()}" else ""}",
                                    fontSize = 10.sp,
                                    color = if (txn.status == "Pending") CyberOrange else if (txn.status == "Rejected") RiskRed else TextSecondary
                                )
                            }
                        }

                        Text(
                            text = if (isAddition) "+₹${String.format("%.2f", txn.amount)}" else "-₹${String.format("%.2f", txn.amount)}",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Black,
                            color = if (isAddition) CyberGreen else CyberOrange
                        )
                    }
                }
            }
        }
    }

    // Metro Payment Simulator Dialog
    if (showMetroDialog) {
        Dialog(onDismissRequest = { showMetroDialog = false }) {
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkSurface),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(2.dp, AccentBlue),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Header Metro logo
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(AccentBlue.copy(alpha = 0.15f))
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Icon(Icons.Filled.DirectionsTransit, contentDescription = "Metro", tint = AccentBlue)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            "METRO PAY GATEWAY",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = AccentBlue,
                            letterSpacing = 1.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    when (metroPaymentStatus) {
                        0 -> {
                            Text(
                                "Payment Authorization",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Black,
                                color = TextPrimary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                "Amount to deposit: ₹${depositAmountStr}",
                                fontSize = 14.sp,
                                color = CyberGreen,
                                fontWeight = FontWeight.Bold
                            )

                            Spacer(modifier = Modifier.height(20.dp))

                            Text(
                                "ENTER 4-DIGIT METRO SECURE PIN:",
                                fontSize = 10.sp,
                                color = TextSecondary,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(8.dp))

                            OutlinedTextField(
                                value = metroUpiPin,
                                onValueChange = { if (it.length <= 4) metroUpiPin = it },
                                label = { Text("Secure PIN") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                                visualTransformation = androidx.compose.ui.text.input.PasswordVisualTransformation(),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth().testTag("metro_pin_input")
                            )

                            Spacer(modifier = Modifier.height(20.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                OutlinedButton(
                                    onClick = { showMetroDialog = false },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("CANCEL")
                                }
                                Button(
                                    onClick = {
                                        if (metroUpiPin.length < 4) {
                                            Toast.makeText(context, "PIN must be 4 digits", Toast.LENGTH_SHORT).show()
                                            return@Button
                                        }
                                        // Trigger transition animation/processing
                                        metroPaymentStatus = 1
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = AccentBlue),
                                    modifier = Modifier.weight(1f).testTag("confirm_metro_pay")
                                ) {
                                    Text("PAY NOW")
                                }
                            }
                        }
                        1 -> {
                            // Processing state
                            CircularProgressIndicator(color = AccentBlue, modifier = Modifier.size(48.dp))
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                "Contacting Metro Pay servers...",
                                fontSize = 13.sp,
                                color = TextSecondary,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                "Verifying secure payment credentials...",
                                fontSize = 11.sp,
                                color = TextSecondary
                            )

                            // Simulating progress
                            LaunchedEffect(Unit) {
                                kotlinx.coroutines.delay(2000)
                                viewModel.depositMoney(
                                    userUid = activeUser.uid,
                                    amount = depositAmountStr.toDoubleOrNull() ?: 0.0,
                                    method = "Metro Pay"
                                )
                                metroPaymentStatus = 2
                            }
                        }
                        2 -> {
                            // Success state
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(CircleShape)
                                    .background(CyberGreen.copy(alpha = 0.15f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Check,
                                    contentDescription = "Success",
                                    tint = CyberGreen,
                                    modifier = Modifier.size(36.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                "TRANSACTION SUCCESSFUL!",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Black,
                                color = CyberGreen
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                "₹${depositAmountStr} added to ${activeUser.username}'s wallet",
                                fontSize = 12.sp,
                                color = TextPrimary,
                                textAlign = TextAlign.Center
                            )

                            Spacer(modifier = Modifier.height(24.dp))

                            Button(
                                onClick = {
                                    showMetroDialog = false
                                    depositAmountStr = ""
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = CyberGreen),
                                modifier = Modifier.fillMaxWidth().testTag("close_metro_dialog")
                            ) {
                                Text("DONE", color = DarkBackground, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PlayerProfileScreen(
    viewModel: GamersViewModel,
    activeUser: UserEntity,
    reports: List<com.example.data.entities.AntiCheatReportEntity>
) {
    val context = LocalContext.current
    var editUsername by remember { mutableStateOf("") }
    var editEmail by remember { mutableStateOf("") }

    // Sync input fields when activeUser changes
    LaunchedEffect(activeUser) {
        editUsername = activeUser.username
        editEmail = activeUser.email
    }

    val userReports = reports.filter { it.userUid == activeUser.uid }
    val isFlagged = activeUser.status == "Flagged" || userReports.any { it.status == "Flagged" }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Player Esports ID Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkSurface),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, if (isFlagged) RiskRed else CyberOrange.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "ESPORTS PLAYER ID CARD",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = TextSecondary,
                            letterSpacing = 1.sp
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(
                                    when (activeUser.status) {
                                        "Active" -> CyberGreen.copy(alpha = 0.15f)
                                        "Banned" -> RiskRed.copy(alpha = 0.15f)
                                        else -> CyberOrange.copy(alpha = 0.15f)
                                    }
                                )
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = activeUser.status.uppercase(),
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = when (activeUser.status) {
                                    "Active" -> CyberGreen
                                    "Banned" -> RiskRed
                                    else -> CyberOrange
                                }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .background(CyberOrange.copy(alpha = 0.1f))
                                .border(2.dp, CyberOrange, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Person,
                                contentDescription = null,
                                tint = CyberOrange,
                                modifier = Modifier.size(36.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Column {
                            Text(
                                text = activeUser.username,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Black,
                                color = TextPrimary
                            )
                            Text(
                                text = "Free Fire UID: ${activeUser.uid}",
                                fontSize = 12.sp,
                                color = TextSecondary
                            )
                            Text(
                                text = "Role: ${activeUser.role} | Joined: Gamer Pro",
                                fontSize = 11.sp,
                                color = TextSecondary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    Divider(color = GridBorder, thickness = 1.dp)
                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("EARNED POINTS", fontSize = 9.sp, color = TextSecondary, fontWeight = FontWeight.Bold)
                            Text("${activeUser.points} XP", fontSize = 16.sp, fontWeight = FontWeight.Black, color = CyberGreen)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("STREAK MULTIPLIER", fontSize = 9.sp, color = TextSecondary, fontWeight = FontWeight.Bold)
                            Text("1.5x Premium", fontSize = 16.sp, fontWeight = FontWeight.Black, color = CyberOrange)
                        }
                    }
                }
            }
        }

        // Edit Profile Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkSurface),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, GridBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        "EDIT IN-GAME PROFILE",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Black,
                        color = TextPrimary,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(14.dp))

                    OutlinedTextField(
                        value = editUsername,
                        onValueChange = { editUsername = it },
                        label = { Text("In-Game Name (IGN)", color = TextSecondary) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CyberGreen,
                            unfocusedBorderColor = GridBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("edit_ign_input")
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = editEmail,
                        onValueChange = { editEmail = it },
                        label = { Text("Email Address", color = TextSecondary) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CyberGreen,
                            unfocusedBorderColor = GridBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("edit_email_input")
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Button(
                        onClick = {
                            if (editUsername.isBlank() || editEmail.isBlank()) {
                                Toast.makeText(context, "Fields cannot be empty!", Toast.LENGTH_SHORT).show()
                                return@Button
                            }
                            viewModel.editUserPointsBalance(
                                user = activeUser,
                                points = activeUser.points,
                                balance = activeUser.balance,
                                role = activeUser.role
                            )
                            // Since the viewmodel doesn't have an editUsername method directly, we can use the same
                            // editUserPointsBalance or edit in ViewModel to pass updated strings! Wait, let's verify if
                            // GamersViewModel's editUserPointsBalance accepts update fields.
                            // Let's look at GamersViewModel.kt:
                            // fun editUserPointsBalance(user: UserEntity, points: Int, balance: Double, role: String) {
                            //     viewModelScope.launch { repository.updateUser(user.copy(points = points, balance = balance, role = role)) }
                            // }
                            // Yes! We can pass user.copy(username = editUsername, email = editEmail)! That's brilliant.
                            viewModel.editUserPointsBalance(
                                user = activeUser.copy(username = editUsername, email = editEmail),
                                points = activeUser.points,
                                balance = activeUser.balance,
                                role = activeUser.role
                            )
                            Toast.makeText(context, "Profile updated successfully!", Toast.LENGTH_SHORT).show()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = CyberOrange),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth().testTag("save_profile_button")
                    ) {
                        Text("SAVE PROFILE DETAILS", fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            }
        }

        // Fair Play Status Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkSurface),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, if (isFlagged) RiskRed.copy(alpha = 0.5f) else CyberGreen.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "ANTI-CHEAT SECURITY REPORT",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black,
                            color = TextPrimary
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(if (isFlagged) RiskRed.copy(alpha = 0.15f) else CyberGreen.copy(alpha = 0.15f))
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = if (isFlagged) "SUSPICIOUS" else "VERIFIED SAFE",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isFlagged) RiskRed else CyberGreen
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = if (isFlagged) {
                            "Warning: Anomalies or memory modification logs have been flagged on your device UID. Please ensure all overlays and modification utilities are closed."
                        } else {
                            "Fair play status is healthy. Device memory integrity checked. No visual hacks or speed overlays detected. You are safe to join official leagues."
                        },
                        fontSize = 12.sp,
                        color = TextSecondary
                    )

                    if (userReports.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Divider(color = GridBorder, thickness = 1.dp)
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            "Recent Security Logs:",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        userReports.take(2).forEach { r ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = r.reason,
                                    fontSize = 11.sp,
                                    color = RiskRed,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = "Risk: ${r.riskScore}%",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = RiskRed
                                )
                            }
                        }
                    }
                }
            }
        }

        // Customer Support & Social Channels Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkSurface),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, GridBorder),
                modifier = Modifier.fillMaxWidth().testTag("customer_support_card")
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Headset,
                            contentDescription = null,
                            tint = CyberOrange,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            "CUSTOMER SUPPORT CHANNELS",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Black,
                            color = TextPrimary,
                            letterSpacing = 1.sp
                        )
                    }
                    
                    Spacer(modifier = Modifier.height(6.dp))
                    
                    Text(
                        text = "Facing any issues with entry approvals, payments, match joining, or payouts? Contact our official admins directly on your preferred platform below.",
                        fontSize = 11.sp,
                        color = TextSecondary
                    )
                    
                    Spacer(modifier = Modifier.height(16.dp))

                    val uriHandler = androidx.compose.ui.platform.LocalUriHandler.current

                    // WhatsApp Support Item
                    SupportChannelRow(
                        icon = Icons.Filled.Forum,
                        iconColor = Color(0xFF25D366),
                        title = "WhatsApp Support",
                        subtitle = "Instant chat support & quick ticket resolution",
                        onClick = {
                            try {
                                uriHandler.openUri("https://wa.me/919999999999")
                            } catch (e: Exception) {
                                Toast.makeText(context, "Opening WhatsApp Support Chat...", Toast.LENGTH_SHORT).show()
                            }
                        }
                    )

                    Spacer(modifier = Modifier.height(12.dp))
                    Divider(color = GridBorder.copy(alpha = 0.5f), thickness = 0.5.dp)
                    Spacer(modifier = Modifier.height(12.dp))

                    // Telegram Support Item
                    SupportChannelRow(
                        icon = Icons.Filled.Send,
                        iconColor = Color(0xFF0088CC),
                        title = "Telegram Admin Channel",
                        subtitle = "Official updates & direct support chat",
                        onClick = {
                            try {
                                uriHandler.openUri("https://t.me/GamerSupport")
                            } catch (e: Exception) {
                                Toast.makeText(context, "Opening Telegram Channel...", Toast.LENGTH_SHORT).show()
                            }
                        }
                    )

                    Spacer(modifier = Modifier.height(12.dp))
                    Divider(color = GridBorder.copy(alpha = 0.5f), thickness = 0.5.dp)
                    Spacer(modifier = Modifier.height(12.dp))

                    // Instagram Support Item
                    SupportChannelRow(
                        icon = Icons.Filled.CameraAlt,
                        iconColor = Color(0xFFE1306C),
                        title = "Instagram Community Page",
                        subtitle = "Follow us for giveaways and highlight clips",
                        onClick = {
                            try {
                                uriHandler.openUri("https://instagram.com/gamer_esports")
                            } catch (e: Exception) {
                                Toast.makeText(context, "Opening Instagram Profile...", Toast.LENGTH_SHORT).show()
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun MyTournamentsScreen(
    viewModel: GamersViewModel,
    activeUser: UserEntity,
    tournaments: List<TournamentEntity>,
    payments: List<PaymentEntity>
) {
    val matches by viewModel.allMatches.collectAsStateWithLifecycle()
    val context = LocalContext.current
    
    val joinedTournaments = tournaments.filter { t ->
        payments.any { p ->
            p.userUid == activeUser.uid && 
            p.tournamentId == t.id && 
            p.paymentType == "Entry Fee" && 
            p.status == "Approved"
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Prominent title as requested: "My Tournament Page"
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkSurface),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, CyberGreen.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Text(
                        text = "MY TOURNAMENT PAGE",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Black,
                        color = CyberGreen,
                        letterSpacing = 1.5.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Manage your joined matches, copy lobby room codes, and track prizes.",
                        fontSize = 11.sp,
                        color = TextSecondary
                    )
                }
            }
        }

        if (joinedTournaments.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 48.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Filled.SportsEsports,
                            contentDescription = "No Tournaments",
                            tint = TextSecondary,
                            modifier = Modifier.size(64.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "You haven't joined any tournaments yet!",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Go to the Home tab and join your first Free Fire battle!",
                            fontSize = 11.sp,
                            color = TextSecondary,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        } else {
            items(joinedTournaments) { t ->
                val dateStr = SimpleDateFormat("MMM dd, yyyy - hh:mm a", Locale.getDefault()).format(Date(t.scheduledTime))
                val tMatches = matches.filter { m -> m.tournamentId == t.id }

                Card(
                    colors = CardDefaults.cardColors(containerColor = DarkSurface),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, GridBorder),
                    modifier = Modifier.fillMaxWidth().testTag("joined_tournament_card_${t.id}")
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = t.title,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary
                                )
                                Text(
                                    text = "Starts: $dateStr",
                                    fontSize = 11.sp,
                                    color = TextSecondary
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                TournamentCountdownTimer(scheduledTime = t.scheduledTime)
                            }

                            Box(
                                modifier = Modifier
                                    .background(
                                        when (t.status) {
                                            "Upcoming" -> CyberGreen.copy(alpha = 0.15f)
                                            "Ongoing" -> AccentBlue.copy(alpha = 0.15f)
                                            else -> TextSecondary.copy(alpha = 0.15f)
                                        },
                                        RoundedCornerShape(6.dp)
                                    )
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = t.status.uppercase(),
                                    color = when (t.status) {
                                        "Upcoming" -> CyberGreen
                                        "Ongoing" -> AccentBlue
                                        else -> TextPrimary
                                    },
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Black
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Stats (Game Mode, Prize Pool)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .background(DarkCard, RoundedCornerShape(4.dp))
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text("Mode: ${t.gameMode}", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                            }
                            Box(
                                modifier = Modifier
                                    .background(CyberOrange.copy(alpha = 0.15f), RoundedCornerShape(4.dp))
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text("Prize Pool: ₹${t.prizePool.toInt()}", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = CyberOrange)
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        Divider(color = GridBorder.copy(alpha = 0.5f))
                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "LOBBY ROOM DETAILS",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = CyberGreen,
                            letterSpacing = 0.5.sp
                        )

                        if (tMatches.isEmpty()) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Lobby ID and Password will be generated when the matches are scheduled by admin.",
                                fontSize = 11.sp,
                                color = TextSecondary
                            )
                        } else {
                            tMatches.forEach { m ->
                                var showRoomDetails by remember { mutableStateOf(false) }
                                
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp)
                                        .background(DarkCard, RoundedCornerShape(8.dp))
                                        .border(1.dp, GridBorder, RoundedCornerShape(8.dp))
                                        .padding(10.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Match #${m.matchNumber} (${m.map})",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = TextPrimary
                                        )
                                        
                                        Box(
                                            modifier = Modifier
                                                .background(
                                                    when (m.status) {
                                                        "Live" -> RiskRed.copy(alpha = 0.15f)
                                                        "Scheduled" -> CyberGreen.copy(alpha = 0.15f)
                                                        else -> TextSecondary.copy(alpha = 0.15f)
                                                    },
                                                    RoundedCornerShape(4.dp)
                                                )
                                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                        ) {
                                            Text(
                                                text = m.status.uppercase(),
                                                color = when (m.status) {
                                                    "Live" -> RiskRed
                                                    "Scheduled" -> CyberGreen
                                                    else -> TextPrimary
                                                },
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(6.dp))

                                    if (showRoomDetails) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column {
                                                Text("Lobby ID: ${m.lobbyId}", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                                                Text("Password: ${m.lobbyPassword}", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                                            }
                                            Button(
                                                onClick = {
                                                    val clipboard = context.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                                                    val clip = android.content.ClipData.newPlainText("Lobby ID/PW", "ID: ${m.lobbyId} PW: ${m.lobbyPassword}")
                                                    clipboard.setPrimaryClip(clip)
                                                    Toast.makeText(context, "Lobby room credentials copied!", Toast.LENGTH_SHORT).show()
                                                },
                                                colors = ButtonDefaults.buttonColors(containerColor = CyberGreen, contentColor = Color.Black),
                                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                                modifier = Modifier.height(24.dp)
                                            ) {
                                                Text("COPY", fontSize = 10.sp, fontWeight = FontWeight.Black)
                                            }
                                        }
                                    } else {
                                        Button(
                                            onClick = { showRoomDetails = true },
                                            colors = ButtonDefaults.buttonColors(containerColor = DarkBackground),
                                            shape = RoundedCornerShape(4.dp),
                                            border = BorderStroke(1.dp, CyberGreen),
                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 2.dp),
                                            modifier = Modifier.fillMaxWidth().height(28.dp)
                                        ) {
                                            Icon(Icons.Filled.LockOpen, contentDescription = "Unlock", tint = CyberGreen, modifier = Modifier.size(12.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("REVEAL ROOM ID & PASSWORD", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = CyberGreen)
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
}

@Composable
fun SupportChannelRow(
    icon: ImageVector,
    iconColor: Color,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .background(iconColor.copy(alpha = 0.15f), CircleShape)
                .border(1.dp, iconColor.copy(alpha = 0.3f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconColor,
                modifier = Modifier.size(18.dp)
            )
        }
        
        Spacer(modifier = Modifier.width(12.dp))
        
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
            Text(
                text = subtitle,
                fontSize = 10.sp,
                color = TextSecondary
            )
        }
        
        Icon(
            imageVector = Icons.Filled.ArrowForward,
            contentDescription = null,
            tint = TextSecondary,
            modifier = Modifier.size(14.dp)
        )
    }
}

@Composable
fun PlayerNotificationDialog(
    notifications: List<TournamentNotificationEntity>,
    viewModel: GamersViewModel,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    Dialog(onDismissRequest = onDismiss) {
        Card(
            colors = CardDefaults.cardColors(containerColor = DarkSurface),
            border = BorderStroke(1.dp, GridBorder),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.7f)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Notifications,
                            contentDescription = null,
                            tint = CyberOrange,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "PUSH NOTIFICATIONS",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = TextPrimary,
                            fontFamily = FontFamily.Monospace,
                            letterSpacing = 1.sp
                        )
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.size(24.dp)) {
                        Icon(Icons.Filled.Close, contentDescription = "Close", tint = TextSecondary, modifier = Modifier.size(16.dp))
                    }
                }
                
                Spacer(modifier = Modifier.height(12.dp))
                Divider(color = Color.White.copy(alpha = 0.1f), thickness = 1.dp)
                Spacer(modifier = Modifier.height(12.dp))
                
                // Content
                if (notifications.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Filled.NotificationsOff, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(48.dp))
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("No alerts at the moment.", fontSize = 12.sp, color = TextSecondary, fontWeight = FontWeight.Bold)
                            Text("Stay tuned for upcoming tournaments!", fontSize = 10.sp, color = TextSecondary)
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(notifications) { item ->
                            val badgeColor = when (item.type) {
                                "Upcoming Match" -> CyberGreen
                                "Registration Deadline" -> CyberOrange
                                "Admin Alert" -> RiskRed
                                else -> TextPrimary
                            }
                            
                            val dateStr = remember(item.timestamp) {
                                SimpleDateFormat("MMM dd, hh:mm a", Locale.getDefault()).format(Date(item.timestamp))
                            }
                            
                            Card(
                                colors = CardDefaults.cardColors(
                                    containerColor = if (item.isRead) DarkBackground else DarkBackground.copy(alpha = 0.5f)
                                ),
                                border = BorderStroke(
                                    width = if (item.isRead) 1.dp else 1.5.dp,
                                    color = if (item.isRead) GridBorder else CyberGreen.copy(alpha = 0.6f)
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        if (!item.isRead) {
                                            viewModel.markNotificationAsRead(item)
                                        }
                                    }
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(30.dp)
                                            .background(badgeColor.copy(alpha = 0.15f), RoundedCornerShape(6.dp)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = when (item.type) {
                                                "Upcoming Match" -> Icons.Filled.SportsEsports
                                                "Registration Deadline" -> Icons.Filled.AccessTime
                                                "Admin Alert" -> Icons.Filled.ReportProblem
                                                else -> Icons.Filled.Announcement
                                            },
                                            contentDescription = null,
                                            tint = badgeColor,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = item.type.uppercase(),
                                                fontSize = 8.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = badgeColor
                                            )
                                            Text(
                                                text = dateStr,
                                                fontSize = 8.sp,
                                                color = TextSecondary
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = item.title,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (item.isRead) TextPrimary else CyberGreen,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = item.message,
                                            fontSize = 10.sp,
                                            color = TextSecondary,
                                            lineHeight = 14.sp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(12.dp))
                
                // Actions
                val unreadNotifications = remember(notifications) { notifications.filter { !it.isRead } }
                if (unreadNotifications.isNotEmpty()) {
                    Button(
                        onClick = {
                            unreadNotifications.forEach { viewModel.markNotificationAsRead(it) }
                            Toast.makeText(context, "All notifications marked as read", Toast.LENGTH_SHORT).show()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = CyberGreen, contentColor = Color.Black),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("MARK ALL AS READ", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun TournamentCountdownTimer(
    scheduledTime: Long,
    modifier: Modifier = Modifier
) {
    var timeLeft by remember(scheduledTime) { mutableStateOf(scheduledTime - System.currentTimeMillis()) }

    LaunchedEffect(scheduledTime) {
        while (true) {
            timeLeft = scheduledTime - System.currentTimeMillis()
            delay(1000L)
        }
    }

    if (timeLeft > 0) {
        val days = timeLeft / (24 * 3600 * 1000)
        val hours = (timeLeft % (24 * 3600 * 1000)) / (3600 * 1000)
        val minutes = (timeLeft % (3600 * 1000)) / (60 * 1000)
        val seconds = (timeLeft % (60 * 1000)) / 1000

        val countdownStr = buildString {
            if (days > 0) append("${days}d ")
            if (days > 0 || hours > 0) append("${String.format("%02d", hours)}h ")
            append("${String.format("%02d", minutes)}m ")
            append("${String.format("%02d", seconds)}s")
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            modifier = modifier
                .clip(RoundedCornerShape(6.dp))
                .background(RiskRed.copy(alpha = 0.12f))
                .border(1.dp, RiskRed.copy(alpha = 0.35f), RoundedCornerShape(6.dp))
                .padding(horizontal = 8.dp, vertical = 4.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.AccessTime,
                contentDescription = "Countdown",
                tint = RiskRed,
                modifier = Modifier.size(12.dp)
            )
            Text(
                text = "STARTS IN: $countdownStr",
                fontSize = 10.sp,
                color = RiskRed,
                fontWeight = FontWeight.Black,
                fontFamily = FontFamily.Monospace
            )
        }
    } else {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            modifier = modifier
                .clip(RoundedCornerShape(6.dp))
                .background(CyberGreen.copy(alpha = 0.12f))
                .border(1.dp, CyberGreen.copy(alpha = 0.35f), RoundedCornerShape(6.dp))
                .padding(horizontal = 8.dp, vertical = 4.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.SportsEsports,
                contentDescription = "Ongoing",
                tint = CyberGreen,
                modifier = Modifier.size(12.dp)
            )
            Text(
                text = "MATCH STARTED / LIVE",
                fontSize = 10.sp,
                color = CyberGreen,
                fontWeight = FontWeight.Black,
                fontFamily = FontFamily.Monospace
            )
        }
    }
}
