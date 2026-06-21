package com.example.ui.components

import com.example.ui.viewmodel.MainViewModel
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Notification
import com.example.data.model.User
import com.example.ui.viewmodel.Screen

@Composable
fun AppHeader(
    user: User?,
    unreadNotifications: List<Notification>,
    onNotificationBellClick: () -> Unit,
    modifier: Modifier = Modifier,
    selectedGameName: String? = null,
    selectedModeTitle: String? = null,
    currentTheme: String = "BattleRoyal"
) {
    val unreadCount = unreadNotifications.size
    val isIndianRoyal = currentTheme == "Dark" || currentTheme == "IndianRoyal"
    
    // Exact representation of the top bar
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(
                if (isIndianRoyal) {
                    Brush.horizontalGradient(
                        colors = listOf(
                            Color(0xFFFF9933), // Royal Indian Saffron
                            Color(0xFFFFFFFF), // Pure White
                            Color(0xFF128807)  // Royal Indian Emerald Green
                        )
                    )
                } else {
                    Brush.horizontalGradient(
                        colors = listOf(
                            Color(0xFFFF9900), // Rich gaming orange
                            Color(0xFFFF5E00)
                        )
                    )
                }
            )
            .windowInsetsPadding(
                androidx.compose.foundation.layout.WindowInsets.statusBars
                    .only(androidx.compose.foundation.layout.WindowInsetsSides.Top)
            )
            .padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left Profile Details
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Circular Gaming Logo Avatar
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .border(1.5.dp, Color.White, CircleShape)
                        .background(Color.Black),
                    contentAlignment = Alignment.Center
                ) {
                    coil.compose.AsyncImage(
                        model = user?.avatarUrl ?: "https://i.postimg.cc/Jz4Px4Xn/Picsart-26-05-31-10-16-19-144.png",
                        contentDescription = "Esports Avatar",
                        contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                        error = androidx.compose.ui.graphics.vector.rememberVectorPainter(Icons.Default.SportsEsports)
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                if (selectedGameName != null) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy((-1).dp)
                    ) {
                        if (isIndianRoyal) {
                            com.example.ui.theme.RoyalText(
                                text = selectedGameName,
                                textColor = Color.Black, // Stands out perfectly on white/green section
                                fontWeight = FontWeight.Black,
                                fontSize = 15.sp,
                                letterSpacing = 0.5.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            com.example.ui.theme.RoyalText(
                                text = selectedModeTitle ?: "mod",
                                textColor = Color(0xFFFF9933), // Saffron text with golden boundary
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 13.sp
                            )
                        } else {
                            Text(
                                text = selectedGameName,
                                color = Color.White,
                                fontWeight = FontWeight.Black,
                                fontSize = 15.sp,
                                letterSpacing = 0.5.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = selectedModeTitle ?: "mod",
                                color = Color.White.copy(alpha = 0.85f),
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 13.sp
                            )
                        }
                    }
                } else {
                    Column {
                        if (isIndianRoyal) {
                            com.example.ui.theme.RoyalText(
                                text = "MrBattleZone",
                                textColor = Color(0xFF128807), // Emerald Green with sparkling gold border!
                                fontWeight = FontWeight.Black,
                                fontSize = 15.sp,
                                letterSpacing = 0.5.sp
                            )
                            com.example.ui.theme.RoyalText(
                                text = "Hi, ${user?.name ?: "MRBATTLEZONE"}",
                                textColor = Color.Black, // Black on saffron/white background with shining gold board
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp
                            )
                        } else {
                            Text(
                                text = "MrBattleZone",
                                color = Color.White,
                                fontWeight = FontWeight.Black,
                                fontSize = 15.sp,
                                letterSpacing = 0.5.sp
                            )
                            Text(
                                text = "Hi, ${user?.name ?: "MRBATTLEZONE"}",
                                color = Color.White.copy(alpha = 0.85f),
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp
                            )
                        }
                    }
                }
            }

            // Right Notification & Coins Indicators
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Rotation animation when there are unread notifications
                val rotationZ = if (unreadCount > 0) {
                    val infiniteTransition = rememberInfiniteTransition(label = "bellShake")
                    val angle by infiniteTransition.animateFloat(
                        initialValue = -14f,
                        targetValue = 14f,
                        animationSpec = infiniteRepeatable(
                            animation = tween(durationMillis = 140, easing = LinearEasing),
                            repeatMode = RepeatMode.Reverse
                        ),
                        label = "bellRotation"
                    )
                    angle
                } else {
                    0f
                }

                val hasAlert = unreadNotifications.any { it.type.equals("ALERT", ignoreCase = true) }
                val hasOffer = unreadNotifications.any { it.type.equals("OFFER", ignoreCase = true) }

                var dragAccumulated by remember { mutableStateOf(0f) }
                var hasTriggeredByDrag by remember { mutableStateOf(false) }

                // Toggle Notification bell with drag-to-swipe down gesture support
                Box(
                    modifier = Modifier
                        .pointerInput(Unit) {
                            detectVerticalDragGestures(
                                onDragStart = {
                                    dragAccumulated = 0f
                                    hasTriggeredByDrag = false
                                },
                                onDragEnd = {
                                    dragAccumulated = 0f
                                    hasTriggeredByDrag = false
                                },
                                onDragCancel = {
                                    dragAccumulated = 0f
                                    hasTriggeredByDrag = false
                                },
                                onVerticalDrag = { change, dragAmount ->
                                    dragAccumulated += dragAmount
                                    if (dragAccumulated > 8f && !hasTriggeredByDrag) {
                                        hasTriggeredByDrag = true
                                        onNotificationBellClick()
                                    }
                                }
                            )
                        }
                        .clickable { onNotificationBellClick() }
                        .padding(horizontal = 4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Notifications,
                        contentDescription = "Notification Bell",
                        tint = Color.White,
                        modifier = Modifier
                            .graphicsLayer(
                                rotationZ = rotationZ,
                                transformOrigin = TransformOrigin(0.5f, 0.1f)
                            )
                            .size(26.dp)
                    )
                    if (unreadCount > 0) {
                        if (hasAlert) {
                            // ALERT Badge: Sleek ultra-thin low-profile red background, hugging the text perfectly but touching the bell (zero gap)
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopCenter)
                                    .offset(y = (-5).dp)
                                    .background(Color(0xFFE53935), RoundedCornerShape(2.dp))
                                    .padding(horizontal = 3.dp, vertical = 0.5.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "ALERT",
                                    color = Color.White,
                                    fontSize = 7.sp,
                                    lineHeight = 7.sp,
                                    fontWeight = FontWeight.Black,
                                    maxLines = 1
                                )
                            }
                        } else if (hasOffer) {
                            // OFFER Badge: Sleek ultra-thin low-profile green background, hugging the text perfectly but touching the bell (zero gap)
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopCenter)
                                    .offset(y = (-5).dp)
                                    .background(Color(0xFF43A047), RoundedCornerShape(2.dp))
                                    .padding(horizontal = 3.dp, vertical = 0.5.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "OFFER",
                                    color = Color.White,
                                    fontSize = 7.sp,
                                    lineHeight = 7.sp,
                                    fontWeight = FontWeight.Black,
                                    maxLines = 1
                                )
                            }
                        } else {
                            // GENERAL: Sleek ultra-thin low-profile saffron/white/green matching indicator box touching the bell (zero gap)
                            val infiniteTransition = rememberInfiniteTransition(label = "indianFlagBlink")
                            val flagColor by infiniteTransition.animateColor(
                                initialValue = Color(0xFFFF9933),
                                targetValue = Color(0xFF128807),
                                animationSpec = infiniteRepeatable(
                                    animation = keyframes {
                                        durationMillis = 1500
                                        Color(0xFFFF9933) at 0      // Saffron (Kesari)
                                        Color(0xFFFFFFFF) at 500    // White
                                        Color(0xFF128807) at 1000   // Green (Hara)
                                        Color(0xFFFF9933) at 1500   // Saffron loop
                                    },
                                    repeatMode = RepeatMode.Restart
                                ),
                                label = "flagColorAnim"
                            )
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopCenter)
                                    .offset(y = (-5).dp)
                                    .background(flagColor, RoundedCornerShape(3.dp))
                                    .padding(horizontal = 4.dp, vertical = 0.5.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = unreadCount.toString(),
                                    color = if (flagColor == Color.White) Color.Black else Color.White,
                                    fontSize = 7.5.sp,
                                    lineHeight = 7.5.sp,
                                    fontWeight = FontWeight.Black,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }

                // Coins Container "MBZ 10" (Matches coin badge style in screenshot)
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.Black.copy(alpha = 0.25f))
                        .border(0.8.dp, Color.White.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    // Small spinning coin graphic or icon
                    Icon(
                        imageVector = Icons.Default.MonetizationOn,
                        contentDescription = "MBZ Coin",
                        tint = Color(0xFFFFD600),
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "${user?.coins?.toInt() ?: 10}",
                        color = Color.White,
                        fontWeight = FontWeight.Black,
                        fontSize = 13.sp
                    )
                }
            }
        }
    }
}

// Custom requested feature: Elegant matching narrow notification drawer situated DIRECTLY underneath application header.
@OptIn(ExperimentalAnimationApi::class)
@Composable
fun NotificationDrawerBox(
    notifications: List<Notification>,
    isExpanded: Boolean,
    onMarkAllRead: () -> Unit,
    onClearAll: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = isExpanded,
        enter = expandVertically() + fadeIn(),
        exit = shrinkVertically() + fadeOut()
    ) {
        Card(
            shape = RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.98f)
            ),
            modifier = modifier
                .fillMaxWidth()
                .heightIn(max = 520.dp)
                .border(
                    width = 1.5.dp,
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f),
                    shape = RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp)
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                // Header of list
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "NOTIFICATION CENTRE",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.primary,
                        letterSpacing = 1.sp
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "Mark Read",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .clickable { onMarkAllRead() }
                                .padding(4.dp)
                        )
                        Text(
                            text = "Clear All",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                            modifier = Modifier
                                .clickable { onClearAll() }
                                .padding(4.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                if (notifications.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No pending notifications.",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f),
                            fontWeight = FontWeight.Bold
                        )
                    }
                } else {
                    // Wrap in a Column with vertical scroll to support infinite scrollable messages
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f, fill = false)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        notifications.forEach { item ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        MaterialTheme.colorScheme.outline.copy(alpha = if (item.isRead) 0.05f else 0.15f),
                                        RoundedCornerShape(8.dp)
                                    )
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = when {
                                        item.type.equals("OFFER", ignoreCase = true) -> Icons.Default.Redeem
                                        item.type.equals("ALERT", ignoreCase = true) -> Icons.Default.Warning
                                        item.title.contains("Deposit") || item.title.contains("Wallet") -> Icons.Default.CreditCard
                                        else -> Icons.Default.Gamepad
                                    },
                                    contentDescription = null,
                                    tint = when {
                                        item.type.equals("OFFER", ignoreCase = true) -> Color(0xFF43A047)
                                        item.type.equals("ALERT", ignoreCase = true) -> Color(0xFFE53935)
                                        else -> MaterialTheme.colorScheme.primary
                                    },
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = item.title,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onBackground
                                        )
                                        
                                        if (item.type.equals("OFFER", ignoreCase = true)) {
                                            Text(
                                                text = "(OFFER)",
                                                color = Color(0xFF43A047),
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Black
                                            )
                                        } else if (item.type.equals("ALERT", ignoreCase = true)) {
                                            Text(
                                                text = "(ALERT)",
                                                color = Color(0xFFE53935),
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Black
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = item.message,
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f)
                                    )
                                }
                            }
                        }
                    }
                }

                // Close swipe handle (touch and drag up to collapse notification tray)
                Spacer(modifier = Modifier.height(10.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(38.dp)
                        .pointerInput(Unit) {
                            detectVerticalDragGestures(
                                onDragEnd = {},
                                onVerticalDrag = { change, dragAmount ->
                                    if (dragAmount < -6f) { // Swipe up
                                        onClose()
                                    }
                                }
                            )
                        }
                        .clickable { onClose() },
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier
                                .width(46.dp)
                                .height(4.dp)
                                .background(
                                    MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f),
                                    shape = RoundedCornerShape(2.dp)
                                )
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "SWIPE UP TO CLOSE / बंद करने के लिए ऊपर स्वाइप करें",
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.Black,
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f),
                            letterSpacing = 0.5.sp
                        )
                    }
                }
            }
        }
    }
}

// Premium Luxury Bottom Navigation Bar supporting specific gaming motif curves
@Composable
fun PremiumBottomNavBar(
    currentScreen: Screen,
    onScreenSelected: (Screen) -> Unit,
    modifier: Modifier = Modifier,
    currentTheme: String = "BattleRoyal",
    viewModel: MainViewModel? = null
) {
    val isLight = currentTheme == "Light"
    val isIndianRoyal = currentTheme == "Dark" || currentTheme == "IndianRoyal"
    
    // 3-second cycle state for Centerpiece Trophy/Leaderboard switching
    var isTrophyIcon by remember { mutableStateOf(true) }
    LaunchedEffect(Unit) {
        while (true) {
            kotlinx.coroutines.delay(3000)
            isTrophyIcon = !isTrophyIcon
        }
    }

    // Leaderboard centerpiece animation runs ONLY when selected as per requirements!
    val rotationAngle by if (currentScreen == Screen.Leaderboard) {
        val infiniteTransition = rememberInfiniteTransition(label = "leaderboard_rotation")
        infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 3000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "rotation"
        )
    } else {
        remember { mutableStateOf(0f) }
    }

    val scaleFactor by if (currentScreen == Screen.Leaderboard) {
        val infiniteTransition = rememberInfiniteTransition(label = "leaderboard_scale")
        infiniteTransition.animateFloat(
            initialValue = 0.95f,
            targetValue = 1.15f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1500, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "scale"
        )
    } else {
        remember { mutableStateOf(1.0f) }
    }

    val pulseAlpha by if (currentScreen == Screen.Leaderboard) {
        val infiniteTransition = rememberInfiniteTransition(label = "leaderboard_pulse")
        infiniteTransition.animateFloat(
            initialValue = 0.70f,
            targetValue = 1.0f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 750, easing = FastOutLinearInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "pulse_alpha"
        )
    } else {
        remember { mutableStateOf(1.0f) }
    }

    // Solid theme background color matching screen bottom pixels perfectly
    val themeBgColor = when (currentTheme) {
        "Light" -> Color(0xFFF8FAFC)
        "BattleRoyal" -> Color(0xFF0A0A0C)
        "MrWarriorArena" -> Color(0xFF060913)
        "Dark" -> Color(0xFF022A04) // Deep luxury Green at bottom of Indian gradient
        else -> Color(0xFF022A04)
    }

    // 100% Solid Opaque Capsule Background Color based on Active Theme & Mode
    val capsuleBg = when (currentTheme) {
        "Light" -> Color(0xFFFFFFFF)
        "BattleRoyal" -> Color(0xFF16101F)
        "MrWarriorArena" -> Color(0xFF0F172A)
        else -> Color(0xFF0F0C08) // Dark / Indian Royal luxury pitch chocolate-black
    }

    // Modern orange/saffron horizontal gradient background matching active header exactly (for Light and BattleRoyal)
    val capsuleBgModifier = if (isIndianRoyal) {
        Modifier
            .background(capsuleBg)
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFFF9933).copy(alpha = 0.28f), // Indian Saffron (Orange) in smoky transparent overlay
                        Color(0xFFFFFFFF).copy(alpha = 0.15f), // Pure White in smoky transparent overlay
                        Color(0xFF128807).copy(alpha = 0.28f)  // Emerald Green in smoky transparent overlay
                    )
                )
            )
    } else {
        Modifier.background(
            Brush.horizontalGradient(
                colors = listOf(
                    Color(0xFFFF9900), // Rich gaming orange
                    Color(0xFFFF5E00)
                )
            )
        )
    }

    // Clean borders with contrasting accents depending on theme
    val capsuleBorderColor = when (currentTheme) {
        "Light" -> Color(0xFFFFD700).copy(alpha = 0.5f)
        "BattleRoyal" -> Color(0xFFFFD700).copy(alpha = 0.5f)
        "MrWarriorArena" -> Color(0xFF38BDF8).copy(alpha = 0.45f)
        else -> Color(0xFFFF9933).copy(alpha = 0.50f) // Saffron accent active outline
    }

    val activeHighlightColor = when (currentTheme) {
        "Light" -> Color(0xFFFF5E00) // Saffron Orange to pop in white pill
        "BattleRoyal" -> Color(0xFFFF5E00)
        "MrWarriorArena" -> Color(0xFF38BDF8)
        else -> Color(0xFFFF9933) // Saffron Gold accent
    }

    val isLeaderboardActive = currentScreen == Screen.Leaderboard

    val centerpieceScale by animateFloatAsState(
        targetValue = if (isLeaderboardActive) 1.25f else 1.0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "centerpiece_zoom"
    )

    // Leaderboard centerpiece background - glowing even brighter when active as requested
    val centerpieceBgBrush = remember(currentTheme, isLeaderboardActive) {
        Brush.radialGradient(
            colors = when (currentTheme) {
                "Light" -> if (isLeaderboardActive) {
                    listOf(Color(0xFFFFFFFF), Color(0xFFFFF59D), Color(0xFFFFD54F)) // Sparkling rich gold
                } else {
                    listOf(Color(0xFFFFFBE8), Color(0xFFFFE082)) // Gold light
                }
                "BattleRoyal" -> if (isLeaderboardActive) {
                    listOf(Color(0xFFFF9E40), Color(0xFF861B01), Color(0xFF160902)) // Glowing volcanic charcoal
                } else {
                    listOf(Color(0xFF2E170A), Color(0xFF160902)) // Charcoal orange
                }
                "MrWarriorArena" -> if (isLeaderboardActive) {
                    listOf(Color(0xFFE0F7FA), Color(0xFF00ACC1), Color(0xFF070D1A)) // Neon cyber blue
                } else {
                    listOf(Color(0xFF132238), Color(0xFF070D1A)) // Cyber blue
                }
                else -> if (isLeaderboardActive) { // Indian Royal Active / Dark
                    listOf(Color(0xFFFFB74D), Color(0xFF8D2400), Color(0xFF022A04)) // High-contrast saffron emerald glow
                } else {
                    listOf(Color(0xFF2C1E15), Color(0xFF0F0C09)) // Chocolate mahogany dark black
                }
            }
        )
    }

    // Dynamic sweep gradient in a circular border ring
    val tricolorBorderBrush = remember(currentTheme) {
        if (isIndianRoyal) {
            Brush.sweepGradient(
                colors = listOf(
                    Color(0xFFFF9933), // Saffron
                    Color(0xFFFFFFFF), // White
                    Color(0xFF128807), // Emerald Green
                    Color(0xFFFF9933)
                )
            )
        } else {
            Brush.sweepGradient(
                colors = listOf(
                    Color(0xFFFF9900),
                    Color(0xFFFFD700),
                    Color(0xFFFF5E00),
                    Color(0xFFFF9900)
                )
            )
        }
    }

    // Complete layout container ensuring scrollable content is erased past midpoint of bottom capsule
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(Color.Transparent)
    ) {
        // 1. Scroll-erasing backplate block to hide lists the moment they pass the capsule's midway point.
        // This ensures absolutely nothing is ever visible below the capsule, merging with screen bottom.
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .background(themeBgColor)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .height(52.dp) // Covers up to the middle line of 72dp tall capsule to fully hide scrolling lists
        )

        // 2. Main bar contents with height layout and navigation insets
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(112.dp) // Premium increased height stretching further downwards for comfortable thumb reach
                .windowInsetsPadding(WindowInsets.navigationBars)
        ) {
            // Capsule itself
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 12.dp, end = 12.dp, bottom = 4.dp) // Lower bottom padding to stretch it down
                    .height(72.dp) // Taller premium capsule layout
                    .align(Alignment.BottomCenter)
                    .clip(RoundedCornerShape(28.dp))
                    .then(capsuleBgModifier)
                    .border(
                        width = if (isIndianRoyal) 1.6.dp else 1.0.dp,
                        color = capsuleBorderColor,
                        shape = RoundedCornerShape(28.dp)
                    )
            ) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.SpaceAround,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // ITEM 1: HOME
                    BottomNavItem(
                        label = "Home",
                        icon = Icons.Default.Home,
                        isActive = currentScreen == Screen.Home,
                        activeColor = activeHighlightColor,
                        isIndianRoyal = isIndianRoyal,
                        onClick = { onScreenSelected(Screen.Home) }
                    )

                    // ITEM 2: WALLET
                    BottomNavItem(
                        label = "Wallet",
                        icon = Icons.Default.AccountBalanceWallet,
                        isActive = currentScreen == Screen.Wallet,
                        activeColor = activeHighlightColor,
                        isIndianRoyal = isIndianRoyal,
                        onClick = { onScreenSelected(Screen.Wallet) }
                    )

                    // Spacer to bridge center elevated button
                    Spacer(modifier = Modifier.weight(1.2f))

                    // ITEM 4: STATS
                    BottomNavItem(
                        label = "Stats",
                        icon = Icons.Default.Timeline,
                        isActive = currentScreen == Screen.Stats,
                        activeColor = activeHighlightColor,
                        isIndianRoyal = isIndianRoyal,
                        onClick = { onScreenSelected(Screen.Stats) }
                    )

                    // ITEM 5: PROFILE
                    BottomNavItem(
                        label = "Profile",
                        icon = Icons.Default.Person,
                        isActive = currentScreen == Screen.Profile,
                        activeColor = activeHighlightColor,
                        isIndianRoyal = isIndianRoyal,
                        onClick = { onScreenSelected(Screen.Profile) }
                    )
                }
            }

            // Note: The Scoop/Notch Cutout sitting behind the centerpiece represents a solid color circle
            // which can look like a black protruding background on different screens/themes.
            // By completely removing the Scoop Cutout block here, the centerpiece floats seamlessly over the 
            // capsule itself, fixing the user's report of a protruding black background round.

            // 3. The Elevated Centerpiece Button
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 12.dp)
                    .offset(y = (-22).dp) // Lowered down as requested so exactly half sits beautifully outside the capsule!
                    .scale(centerpieceScale) // Dynamically zooms/shrinks under a spring on selection for dramatic effect
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { onScreenSelected(Screen.Leaderboard) }
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(82.dp) // Expanded concentric boundary (20% larger)
                ) {
                    // Outer round ring: only visible when selected, matching the requested specification!
                    if (isLeaderboardActive) {
                        // 1. Soft glowing aura backing ring
                        Box(
                            modifier = Modifier
                                .size(78.dp)
                                .background(
                                    brush = Brush.radialGradient(
                                        colors = listOf(
                                            (if (isLight) Color(0xFFFFD700) else Color(0xFFFF5E00)).copy(alpha = 0.45f),
                                            Color.Transparent
                                        )
                                    ),
                                    shape = CircleShape
                                )
                        )
                        // 2. Crisp outer golden/tricolor border ring
                        Box(
                            modifier = Modifier
                                .size(73.dp)
                                .border(
                                    width = 2.2.dp,
                                    brush = tricolorBorderBrush,
                                    shape = CircleShape
                                )
                                .background(Color.Transparent)
                        )
                    }

                    // Inner centerpiece button
                    Box(
                        modifier = Modifier
                            .size(60.dp) // Inner centerpiece button 20% larger (was 50.dp)
                            .clip(CircleShape)
                            .border(
                                width = 2.4.dp,
                                brush = tricolorBorderBrush,
                                shape = CircleShape
                            )
                            .background(centerpieceBgBrush),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isTrophyIcon) Icons.Default.EmojiEvents else Icons.Default.Leaderboard,
                            contentDescription = "Leaderboard center cup",
                            tint = if (isLight) Color(0xFFF59E0B) else Color(0xFFFED700),
                            modifier = Modifier
                                .size(36.dp) // 20% larger leaderboard icon (was 30.dp)
                                .graphicsLayer(
                                    rotationY = rotationAngle,
                                    scaleX = scaleFactor,
                                    scaleY = scaleFactor,
                                    alpha = pulseAlpha,
                                    clip = false
                                )
                        )
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = viewModel?.translate("leaderboard") ?: "leaderboard",
                    style = androidx.compose.ui.text.TextStyle(
                        fontSize = 8.5.sp,
                        fontWeight = if (currentScreen == Screen.Leaderboard) FontWeight.ExtraBold else FontWeight.Bold,
                        color = if (isLight) Color(0xFF1E3A8A) else Color.White,
                        letterSpacing = 0.2.sp
                    )
                )
            }
        }
    }
}

@Composable
fun RowScope.BottomNavItem(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    isActive: Boolean,
    activeColor: Color = Color.White,
    isIndianRoyal: Boolean,
    onClick: () -> Unit
) {
    if (isIndianRoyal) {
        val scale by animateFloatAsState(
            targetValue = if (isActive) 1.25f else 1.0f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessLow
            ),
            label = "bottom_item_zoom"
        )

        // Shifting animation value for moving tricolor gradient effect
        val infiniteTransition = rememberInfiniteTransition(label = "bottom_item_flag_flow")
        val offsetPercent by infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 300f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 3500, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "offset"
        )

        val shiftingTricolorBrush = Brush.linearGradient(
            colors = listOf(
                Color(0xFFFF9933), // Indian Saffron (Orange)
                Color(0xFFFFFFFF), // Pure White
                Color(0xFF128807), // Emerald Green
                Color(0xFFFF9933)  // Saffron Loop for seamless movement
            ),
            start = androidx.compose.ui.geometry.Offset(x = offsetPercent - 100f, y = 0f),
            end = androidx.compose.ui.geometry.Offset(x = offsetPercent + 200f, y = 200f)
        )

        Box(
            modifier = Modifier
                .weight(1f)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) { onClick() }
                .scale(scale),
            contentAlignment = Alignment.Center
        ) {
            if (isActive) {
                // Highly polished Indian Flag Tricolor active capsule pill!
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(100))
                        .background(shiftingTricolorBrush)
                        .border(
                            width = 1.2.dp,
                            color = Color(0xFFFFD700).copy(alpha = 0.8f), // Premium shiny gold highlighting contour
                            shape = RoundedCornerShape(100)
                        )
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ){
                    Icon(
                        imageVector = icon,
                        contentDescription = label,
                        tint = Color(0xFF1E1E24), // High-contrast charcoal/black icon over flag background
                        modifier = Modifier.size(26.dp)
                    )
                }
            } else {
                // Beautiful inactive bottom items for clean contrast
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = Color.White.copy(alpha = 0.65f),
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    } else {
        // High fidelity modern capsule pill styles matching the requested design exactly!
        Box(
            modifier = Modifier
                .weight(1f)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) { onClick() },
            contentAlignment = Alignment.Center
        ) {
            if (isActive) {
                // Pill matching the uploaded design precisely but with ONLY the icon, made larger!
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(100))
                        .background(Color.White)
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = label,
                        tint = activeColor, // Rich brand accent on white pill background
                        modifier = Modifier.size(31.dp) // Slightly larger active icons!
                    )
                }
            } else {
                // Inactive item directly drawn on orange gradient capsule
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = Color.White.copy(alpha = 0.85f),
                    modifier = Modifier.size(25.dp) // Slightly larger inactive navigation icons!
                )
            }
        }
    }
}
