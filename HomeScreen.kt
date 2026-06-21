package com.example.ui.screens

import android.widget.Space
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import android.content.Intent
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.unit.Dp
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.activity.compose.BackHandler
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.window.Dialog
import com.example.data.model.Tournament
import com.example.ui.viewmodel.MainViewModel
import com.example.ui.viewmodel.Screen
import com.example.data.repository.RegistrationResult
import com.example.ui.components.TournamentSkeletonItem
import com.example.ui.components.shimmer
import com.example.ui.components.AnnouncementSkeleton
import com.example.ui.components.HeroBannerSkeleton
import com.example.ui.components.GameGridCardSkeleton
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.random.Random
import coil.compose.AsyncImage
import com.example.data.model.GameBox

@OptIn(ExperimentalAnimationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val user by viewModel.userState.collectAsState()
    val tournaments by viewModel.tournamentsState.collectAsState()
    val registeredIds by viewModel.registeredIdsState.collectAsState()

    var showScheduleDialog by remember { mutableStateOf(false) }
    var registrationTournament by remember { mutableStateOf<Tournament?>(null) }
    
    // Status states for registration feed back
    var registrationStatusMsg by remember { mutableStateOf<String?>(null) }
    var registrationSuccess by remember { mutableStateOf(false) }

    // Simulated high-fidelity skeletal loading effect on startup for fluid experience
    var isLoading by remember { mutableStateOf(true) }
    LaunchedEffect(Unit) {
        delay(1200)
        isLoading = false
    }

    val selectedGameName by viewModel.selectedGameName.collectAsState()
    val gameBoxes by remember(selectedGameName) {
        if (selectedGameName != null) {
            viewModel.getGameBoxes(selectedGameName!!)
        } else {
            kotlinx.coroutines.flow.flowOf(emptyList())
        }
    }.collectAsState(initial = emptyList())

    val selectedModeTitle by viewModel.selectedModeTitle.collectAsState()
    var selectedMode by remember { mutableStateOf<GameBox?>(null) }
    var showMatchDetailDialog by remember { mutableStateOf<Tournament?>(null) }

    LaunchedEffect(selectedModeTitle, gameBoxes) {
        if (selectedModeTitle == null) {
            selectedMode = null
        } else if (selectedMode == null || selectedMode?.title != selectedModeTitle) {
            val matchedBox = gameBoxes.find { it.title == selectedModeTitle }
            if (matchedBox != null) {
                selectedMode = matchedBox
            }
        }
    }

    LaunchedEffect(selectedMode) {
        if (selectedMode != null) {
            if (selectedMode?.title != selectedModeTitle) {
                viewModel.selectModeTitle(selectedMode?.title)
            }
        } else {
            if (selectedModeTitle != null) {
                viewModel.selectModeTitle(null)
            }
        }
    }

    LaunchedEffect(selectedGameName) {
        if (selectedGameName == null) {
            selectedMode = null
            viewModel.selectModeTitle(null)
        }
    }

    // Clear sub-mode selector on standard handset Back button
    BackHandler(enabled = selectedGameName != null && selectedMode != null) {
        selectedMode = null
        viewModel.selectModeTitle(null)
    }

    val isIndianRoyal = MaterialTheme.colorScheme.primary == Color(0xFFFF9933)

    // Ultra-premium Custom Pull-To-Refresh setup under the header - deep majestic pull threshold
    val triggerThreshold = 130.dp
    val density = androidx.compose.ui.platform.LocalDensity.current
    val triggerThresholdPx = with(density) { triggerThreshold.toPx() }

    var pullOffsetPx by remember { mutableStateOf(0f) }
    var isRefreshing by remember { mutableStateOf(false) }
    var activeTypingIndex by remember { mutableStateOf(0) }

    val coroutineScope = rememberCoroutineScope()
    val pullOffsetAnimated = remember { Animatable(0f) }

    LaunchedEffect(pullOffsetPx) {
        pullOffsetAnimated.snapTo(pullOffsetPx)
    }

    LaunchedEffect(isRefreshing) {
        if (isRefreshing) {
            // Under Indian Royal themes, or normal themes, we trigger database re-sync and show skeletal loading!
            isLoading = true
            
            // Randomize tournament filled slots slightly to simulate active matches registrations!
            viewModel.randomizeLiveTournamentSlots()

            // Visual typing effect: letters appear one by one sequentially
            activeTypingIndex = 0
            while (activeTypingIndex < "MrBattleZone".length) {
                delay(85)
                activeTypingIndex++
            }

            // Short premium visual delay while sync completes
            delay(500)
            isLoading = false

            viewModel.insertDemoNotification(
                title = "Database Synchronized! 🏆",
                message = "Top games, live matches, and leaderboard standings have been refreshed.",
                type = "GENERAL"
            )
            // Animate snap back smoothly
            pullOffsetAnimated.animateTo(
                targetValue = 0f,
                animationSpec = spring(stiffness = Spring.StiffnessMediumLow)
            )
            pullOffsetPx = 0f
            isRefreshing = false
        }
    }

    val nestedScrollConnection = remember(isRefreshing, triggerThresholdPx) {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if (isRefreshing) return Offset.Zero

                if (available.y < 0 && pullOffsetPx > 0) {
                    val consumedY = available.y.coerceAtLeast(-pullOffsetPx)
                    pullOffsetPx += consumedY
                    return Offset(x = 0f, y = consumedY)
                }
                return Offset.Zero
            }

            override fun onPostScroll(
                consumed: Offset,
                available: Offset,
                source: NestedScrollSource
            ): Offset {
                if (isRefreshing) return Offset.Zero

                if (available.y > 0) {
                    val added = available.y * 1.0f 
                    val newOffset = (pullOffsetPx + added).coerceIn(0f, triggerThresholdPx)
                    pullOffsetPx = newOffset

                    // Trigger refresh immediately when full name is written out
                    if (newOffset >= triggerThresholdPx && !isRefreshing) {
                        isRefreshing = true
                        coroutineScope.launch {
                            pullOffsetAnimated.animateTo(
                                targetValue = triggerThresholdPx,
                                animationSpec = spring(stiffness = Spring.StiffnessMedium)
                            )
                        }
                    }
                    return Offset(x = 0f, y = available.y)
                }
                return Offset.Zero
            }

            override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity {
                if (!isRefreshing) {
                    if (pullOffsetPx >= triggerThresholdPx) {
                        isRefreshing = true
                        pullOffsetPx = triggerThresholdPx
                        pullOffsetAnimated.animateTo(
                            targetValue = triggerThresholdPx,
                            animationSpec = spring(stiffness = Spring.StiffnessMediumLow)
                        )
                    } else {
                        coroutineScope.launch {
                            pullOffsetAnimated.animateTo(
                                targetValue = 0f,
                                animationSpec = spring(stiffness = Spring.StiffnessMediumLow)
                            )
                            pullOffsetPx = 0f
                        }
                    }
                }
                return Velocity.Zero
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .nestedScroll(nestedScrollConnection)
            .background(if (isIndianRoyal) Color.Transparent else MaterialTheme.colorScheme.background)
    ) {
        // Custom background letters indicator (appears on swipe down)
        val currentPullOffsetDp = with(density) { pullOffsetAnimated.value.toDp() }
        if (currentPullOffsetDp > 0.dp) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(currentPullOffsetDp)
                    .background(
                        if (isIndianRoyal) {
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color(0x3BFF9933), // Smoky saffron pull accent
                                    Color.Transparent
                                )
                            )
                        } else {
                            Brush.verticalGradient(
                                colors = listOf(
                                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.2f),
                                    Color.Transparent
                                )
                            )
                        }
                    )
                    .clip(androidx.compose.ui.graphics.RectangleShape),
                contentAlignment = Alignment.Center
            ) {
                val nameText = "MrBattleZone"
                val progress = if (isRefreshing) 1f else (pullOffsetAnimated.value / triggerThresholdPx).coerceIn(0f, 1f)
                
                // Keep revelation aligned strictly dynamically as user pulls
                val visibleCount = if (isRefreshing) {
                    nameText.length
                } else {
                    if (progress > 0.02f) {
                        val minVisible = 1
                        val maxVisible = nameText.length
                        val scaled = minVisible + ((progress - 0.02f) / 0.98f * (maxVisible - minVisible)).toInt()
                        scaled.coerceIn(minVisible, maxVisible)
                    } else {
                        0
                    }
                }

                // Master single infinite transition wave driving all bobs
                val infiniteTransition = rememberInfiniteTransition(label = "wave_anim")
                val wavePhase by infiniteTransition.animateFloat(
                    initialValue = 0f,
                    targetValue = (2 * Math.PI).toFloat(),
                    animationSpec = infiniteRepeatable(
                        animation = tween(1100, easing = LinearEasing),
                        repeatMode = RepeatMode.Restart
                    ),
                    label = "phase"
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.padding(bottom = 8.dp)
                ) {
                    for (i in nameText.indices) {
                        val char = nameText[i]
                        val isRevealed = i < visibleCount || isRefreshing

                        // Wave offset when refreshing
                        val yOffset = if (isRefreshing) {
                            (kotlin.math.sin(wavePhase.toDouble() + i * 0.6) * 6.0).dp
                        } else {
                            0.dp
                        }

                        // Bobbing scale
                        val scale: Float = if (isRefreshing) {
                            1.15f + (kotlin.math.cos(wavePhase.toDouble() + i * 0.6).toFloat() * 0.12f)
                        } else {
                            1.0f
                        }

                        // Beautiful spring animation for reveal alpha and scale when pulling
                        val letterAlpha by animateFloatAsState(
                            targetValue = if (isRevealed) 1f else 0f,
                            animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                            label = "letter_alpha_$i"
                        )
                        val letterScale by animateFloatAsState(
                            targetValue = if (isRevealed) 1.15f else 0.4f,
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                stiffness = Spring.StiffnessMediumLow
                            ),
                            label = "letter_scale_$i"
                        )

                        val letterColor = if (isIndianRoyal) {
                            when (i) {
                                in 0..1 -> Color(0xFFFF9933) // Mr - Saffron / Orange flag colour
                                in 2..7 -> Color.White       // Battle - White flag colour
                                else -> Color(0xFF128807)    // Zone - Green flag colour
                            }
                        } else {
                            // Light or Dark mode theme - matches the header colors exactly (Orange rich gradient!)
                            val headBaseColor = if (i % 2 == 0) Color(0xFFFF9900) else Color(0xFFFF5E00)
                            headBaseColor
                        }

                        Box(
                            modifier = Modifier
                                .graphicsLayer {
                                    scaleX = if (isRefreshing) scale else letterScale
                                    scaleY = if (isRefreshing) scale else letterScale
                                    alpha = letterAlpha
                                    translationY = yOffset.toPx()
                                }
                                .padding(horizontal = 4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = char.toString(),
                                fontWeight = FontWeight.Black,
                                fontSize = 25.sp,
                                color = letterColor,
                                style = LocalTextStyle.current.copy(
                                    shadow = androidx.compose.ui.graphics.Shadow(
                                        color = letterColor.copy(alpha = 0.85f * letterAlpha),
                                        offset = Offset(0f, 0f),
                                        blurRadius = 18f
                                    )
                                )
                            )
                        }
                    }
                }
            }
        }

        // Slide down the entire core viewport content on pull down
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    translationY = pullOffsetAnimated.value
                }
        ) {
            if (selectedGameName != null) {
                if (selectedMode != null) {
                    // Show list of matches for the tapped mode/mod
                    // Support swipe up-down as user scrolls matches
                    GameModeMatchesScreen(
                        gameName = selectedGameName!!,
                        mode = selectedMode!!,
                        tournaments = tournaments,
                        registeredIds = registeredIds,
                        onMatchJoinClick = { registrationTournament = it },
                        registrationTournament = registrationTournament,
                        viewModel = viewModel,
                        onDetailClick = { showMatchDetailDialog = it },
                        onBack = { selectedMode = null },
                        isGlobalLoading = isLoading
                    )
                } else {
                    // Dynamic game detail / custom boxes 2-column scroll view
                    GameDetailSubScreen(
                        gameName = selectedGameName!!,
                        boxes = gameBoxes,
                        tournaments = tournaments,
                        registeredIds = registeredIds,
                        onBackClick = { viewModel.selectGame(null) },
                        onBoxClick = { boxItem ->
                            selectedMode = boxItem
                            viewModel.insertDemoNotification(
                                title = "${selectedGameName} Mode Opened! 🎮",
                                message = "You opened ${boxItem.title} inside $selectedGameName.",
                                type = "GENERAL"
                              )
                        },
                        isGlobalLoading = isLoading
                    )
                }
            } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 140.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (isLoading) {
                    // 1. Megaphone Announcement Loading Skeleton
                    item {
                        AnnouncementSkeleton()
                    }

                    // 2. Sliding Hero Graphic Loading Skeleton
                    item {
                        HeroBannerSkeleton()
                    }

                    // 3. TOP GAMES Header Loading Skeleton
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(width = 125.dp, height = 20.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .shimmer()
                            )
                        }
                    }

                    // 4. TOP GAMES Grid/Vertical Scrollable Layout Loading Skeleton
                    item {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                repeat(3) {
                                    GameGridCardSkeleton(modifier = Modifier.weight(1f))
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                repeat(3) {
                                    GameGridCardSkeleton(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }

                    // 5. MY MATCHES Section Header Loading Skeleton
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(top = 0.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(width = 145.dp, height = 20.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .shimmer()
                            )
                        }
                    }

                    // 6. Interactive Matches List Loading Skeletons
                    items(2) {
                        TournamentSkeletonItem()
                    }
                } else {
                // 1. Megaphone Announcement (Placed above banner)
                item {
                    AnnouncementMarquee()
                }

            // 2. Sliding Hero Graphic
            item {
                HeroBannerSlider()
            }

            // 3. TOP GAMES Header -> Renamed to GAMES with Support & Share buttons on the right side
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Default.FlashOn,
                            contentDescription = "Flash icon",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = viewModel.translate("GAMES"),
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                                letterSpacing = 1.sp
                            ),
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        val context = LocalContext.current

                        // Help & Support Button (just left of Share button)
                        IconButton(
                            onClick = {
                                try {
                                    val intent = Intent(Intent.ACTION_VIEW, android.net.Uri.parse("https://t.me/mrbattlezone_support")) // Dynamic help support redirect
                                    context.startActivity(intent)
                                } catch (e: Exception) {
                                    android.widget.Toast.makeText(context, "Opening help support...", android.widget.Toast.LENGTH_SHORT).show()
                                }
                            },
                            modifier = Modifier
                                .size(34.dp)
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f), CircleShape)
                        ) {
                            Icon(
                                imageVector = Icons.Default.HeadsetMic,
                                contentDescription = "Help & Support",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(26.dp)
                            )
                        }

                        // App Share Button
                        IconButton(
                            onClick = {
                                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_SUBJECT, "MRBATTLEZONE - Ultimate Esports Arena")
                                    putExtra(Intent.EXTRA_TEXT, "Hey gamer! 🎮 Check out MRBATTLEZONE, the ultimate Esports Arena platform! Join daily premium tournaments for Free Fire Max, BGMI, Call of Duty, and win exciting coins!\n\nDownload or visit now: http://mrbattlezone.com")
                                }
                                context.startActivity(Intent.createChooser(shareIntent, "Share App via"))
                            },
                            modifier = Modifier
                                .size(34.dp)
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f), CircleShape)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Share,
                                contentDescription = "Share App",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }
                }
            }

            // 4. TOP GAMES Grid/Vertical Scrollable Layout
            // The first 3 games are permanently locked as a static 3-column row (no scroll/swipe).
            // All other games are chunked into rows of 3 and loaded inside a fixed-height container that enables smooth vertical scrolling.
            item {
                val gameNames = listOf(
                    "FREE FIRE MAX",
                    "BGMI",
                    "CALL OF DUTY",
                    "SCARFALL 2.0",
                    "PRIME RUSH",
                    "CLASH ROYALE",
                    "ASPHALT 9",
                    "VALORANT MOBILE"
                )
                
                val lockedGames = gameNames.take(3)
                val scrollableGames = gameNames.drop(3)
                
                BoxWithConstraints(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    val widthDp = maxWidth
                    // Calculate exact single card specifications
                    // Each row has 3 items with 12.dp gaps (total 24.dp of gap space)
                    val cardWidth = (widthDp - 24.dp) / 3
                    val cardHeight = cardWidth / 0.85f
                    
                    Column(
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // First 3 games permanently locked in a static 3-column row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            lockedGames.forEach { game ->
                                GameGridCard(
                                    title = game,
                                    tournaments = tournaments,
                                    modifier = Modifier.weight(1f),
                                    onClick = { openTournamentSearchFor(viewModel, game) }
                                )
                            }
                            // Fallback rendering
                            val missing = 3 - lockedGames.size
                            repeat(missing) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                        
                        // Remaining games. Displayed in a vertical scroll container where the viewport fits 1 full row + a peek of the next row so users know it's scrollable.
                        if (scrollableGames.isNotEmpty()) {
                            val chunkedGames = scrollableGames.chunked(3)
                            // Viewport height slightly raised to push down "MY MATCHES" section and display scrolling games perfectly
                            val peekContainerHeight = cardHeight * 1.62f
                            val lockGamesScroll = remember {
                                object : NestedScrollConnection {
                                    override fun onPreScroll(
                                        available: Offset,
                                        source: NestedScrollSource
                                    ): Offset {
                                        return Offset.Zero
                                    }
                                    override suspend fun onPreFling(available: Velocity): Velocity {
                                        return Velocity.Zero
                                    }
                                    override fun onPostScroll(
                                        consumed: Offset,
                                        available: Offset,
                                        source: NestedScrollSource
                                    ): Offset {
                                        return available // Fully consume remaining scroll delta to lock parent
                                    }
                                    override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity {
                                        return available // Fully consume remaining velocity to lock parent
                                    }
                                }
                            }
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(peekContainerHeight)
                                    .nestedScroll(lockGamesScroll)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .verticalScroll(rememberScrollState()),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    chunkedGames.forEach { rowGames ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                                        ) {
                                            rowGames.forEach { game ->
                                                GameGridCard(
                                                    title = game,
                                                    tournaments = tournaments,
                                                    modifier = Modifier.weight(1f),
                                                    onClick = { openTournamentSearchFor(viewModel, game) }
                                                )
                                            }
                                            // Fill the rest of the row with spacers matching weight if less than 3
                                            val missing = 3 - rowGames.size
                                            repeat(missing) {
                                                Spacer(modifier = Modifier.weight(1f))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 5. MY MATCHES Section Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 22.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.VerifiedUser,
                        contentDescription = "Shield verified",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = viewModel.translate("MY MATCHES"),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            letterSpacing = 1.sp
                        ),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
                Spacer(modifier = Modifier.height(28.dp)) // Extra spacing to comfortably push the first card down!
            }

            // 6. Interactive Matches List
            val joinedTournaments = tournaments.filter { it.id in registeredIds }
            if (joinedTournaments.isEmpty()) {
                item {
                    EmptyContestsCard()
                }
            } else {
                items(joinedTournaments) { match ->
                    ContestMatchItem(
                        tournament = match,
                        isJoined = true,
                        onClick = {
                            registrationTournament = match
                        }
                    )
                }
            }
            
            // Trailing spacer to push bottom elements comfortably clean of the navigation capsule
            item {
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
    }

        // Match Registration Dialog (Disabled to only show the inline under-the-match-card form instead)
        /*
        registrationTournament?.let { tournament ->
            RegistrationDialog(
                tournament = tournament,
                viewModel = viewModel,
                onDismiss = { registrationTournament = null }
            )
        }
        */

        // Registration Feedback Dialog
        registrationStatusMsg?.let { msg ->
            AlertDialog(
                onDismissRequest = {
                    registrationStatusMsg = null
                    if (registrationSuccess) {
                        registrationTournament = null
                    }
                },
                title = {
                    Text(
                        text = if (registrationSuccess) "Registration Successful! 🎉" else "Registration Failed ❌",
                        fontWeight = FontWeight.Bold
                    )
                },
                text = { Text(text = msg) },
                confirmButton = {
                    Button(
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary
                        ),
                        onClick = {
                            registrationStatusMsg = null
                            if (registrationSuccess) {
                                registrationTournament = null
                            }
                        }
                    ) {
                        Text("Awesome")
                    }
                },
                containerColor = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(16.dp)
            )
        }

        // Schedule Match Admin Flow Option Dialog
        if (showScheduleDialog) {
            ScheduleMatchDialog(
                onDismiss = { showScheduleDialog = false },
                onScheduleSubmit = { title, game, fee, prize, dateTime, desc ->
                    viewModel.scheduleMatch(title, game, fee, prize, dateTime, desc)
                    showScheduleDialog = false
                }
            )
        }

        // Match Detail Rulebook popup dialog
        showMatchDetailDialog?.let { tournament ->
            DetailPopupDialog(
                tournament = tournament,
                onDismiss = { showMatchDetailDialog = null }
            )
        }
    }
}
}

// Redirect search for games
private fun openTournamentSearchFor(viewModel: MainViewModel, gameName: String) {
    viewModel.selectGame(gameName)
}

@Composable
fun HeroBannerSlider() {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(180.dp)
            .border(
                1.dp,
                Brush.linearGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.primary,
                        Color.Transparent
                    )
                ),
                RoundedCornerShape(16.dp)
            ),
        shape = RoundedCornerShape(16.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .drawBehind {
                    // Gaming art gradient background
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFF16161C).copy(alpha = 0.5f),
                                Color(0xFF000000)
                            )
                        )
                    )
                    
                    // Decorative red/orange lasers (Cyber punk gaming grids)
                    drawLine(
                        color = Color(0xFFFF4500).copy(alpha = 0.25f),
                        start = Offset(0f, size.height * 0.7f),
                        end = Offset(size.width, size.height * 0.1f),
                        strokeWidth = 3f
                    )
                    drawLine(
                        color = Color(0xFFFFD700).copy(alpha = 0.15f),
                        start = Offset(0f, size.height * 0.85f),
                        end = Offset(size.width, size.height * 0.3f),
                        strokeWidth = 2f
                    )
                }
                .padding(16.dp),
            contentAlignment = Alignment.BottomStart
        ) {
            // Text presentation mimicking image
            Column(
                modifier = Modifier.fillMaxWidth()
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.9f),
                    shape = RoundedCornerShape(4.dp),
                    modifier = Modifier.padding(bottom = 6.dp)
                ) {
                    Text(
                        text = "LIVE TOURNAMENT SLIDER",
                        fontSize = 10.sp,
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }

                Text(
                    text = "FREE FIRE WORLD CHAMPIONS",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.Black,
                        fontSize = 24.sp,
                        letterSpacing = 1.sp
                    ),
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = "Join high-stakes squad battle royale matches. Fee: 10 MBZ",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.LightGray,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

// Megaphone alert list resembling "qcro" scrolling banner in the screenshot
@OptIn(androidx.compose.animation.ExperimentalAnimationApi::class)
@Composable
fun AnnouncementMarquee() {
    var tickerPos by remember { mutableStateOf(0) }
    val announcementMessages = listOf(
        "🔥 ANNOUNCEMENT: Register in MR WARRIOR CUP - SQUAD. Registrations closing soon!",
        "💎 LEVEL UP: Winners get up to 1000 MBZ coins deposit credit instantly!",
        "👾 SECURITY: Multi-device gaming detection is active for clean tournament plays.",
        "🎮 PRIME RUSH: Weekly Prime matches scheduled every Tuesday and Saturday!"
    )

    LaunchedEffect(Unit) {
        while (true) {
            delay(4000)
            tickerPos = (tickerPos + 1) % announcementMessages.size
        }
    }

    // Animated Indian flag colors for the blinking Campaign microphone icon
    val infiniteTransition = rememberInfiniteTransition(label = "mikeBlink")
    val flagColor by infiniteTransition.animateColor(
        initialValue = Color(0xFFFF9933),
        targetValue = Color(0xFF128807),
        animationSpec = infiniteRepeatable(
            animation = keyframes {
                durationMillis = 1200
                Color(0xFFFF9933) at 0      // Saffron (Kesari)
                Color(0xFFFFFFFF) at 400    // White
                Color(0xFF128807) at 800    // Green (Hara)
                Color(0xFFFF9933) at 1200   // Saffron loop
            },
            repeatMode = RepeatMode.Restart
        ),
        label = "mikeColorAnim"
    )

    // Glowing scaling animation to simulate a flashing bulb
    val glowScale by infiniteTransition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 300, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "mikeGlowScale"
    )

    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .border(
                1.5.dp,
                MaterialTheme.colorScheme.primary.copy(alpha = 0.35f),
                RoundedCornerShape(24.dp)
            )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Campaign,
                contentDescription = "Campaign icon",
                tint = flagColor,
                modifier = Modifier
                    .size(20.dp)
                    .scale(glowScale)
            )
            Spacer(modifier = Modifier.width(8.dp))
            AnimatedContent(
                targetState = tickerPos,
                transitionSpec = {
                    slideInVertically { height -> height } + fadeIn() with slideOutVertically { height -> -height } + fadeOut()
                }
            ) { pos ->
                Text(
                    text = announcementMessages[pos],
                    color = MaterialTheme.colorScheme.onBackground,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

// Game grid card drawing custom canvas texture matching screenshot tri-color flag look
@Composable
fun GameGridCard(
    title: String,
    tournaments: List<Tournament>,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val isIndianRoyal = MaterialTheme.colorScheme.primary == Color(0xFFFF9933)
    var showOverlay by remember { mutableStateOf(false) }

    val infiniteTransition = rememberInfiniteTransition(label = "bouncing_arrow")
    val translateY by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = -4f, // bounce up/down 4dp
        animationSpec = infiniteRepeatable(
            animation = keyframes {
                durationMillis = 1400
                0f at 0 with FastOutSlowInEasing
                -4f at 700 with LinearOutSlowInEasing
                0f at 1400 with FastOutSlowInEasing
            },
            repeatMode = RepeatMode.Restart
        ),
        label = "translateY"
    )

    val dotAlpha by infiniteTransition.animateFloat(
        initialValue = 0.2f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 600, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "dotAlpha"
    )

    // Calculate game stats
    val gameTournaments = remember(tournaments, title) {
        tournaments.filter { it.gameName.equals(title, ignoreCase = true) }
    }
    
    // Total Active/Currently Joined Users (Not Completed)
    val totalJoinedActive = remember(gameTournaments) {
        gameTournaments.filter { !it.status.equals("Completed", ignoreCase = true) }.sumOf { it.filledSlots }
    }
    
    // Played/Finished Matches (Completed)
    val totalPlayedCompleted = remember(gameTournaments) {
        gameTournaments.filter { it.status.equals("Completed", ignoreCase = true) }.sumOf { it.filledSlots }
    }
    
    // Total unique modes
    val totalModes = remember(gameTournaments) {
        val count = gameTournaments.map { it.modeTitle.uppercase().trim() }.distinct().filter { it.isNotBlank() }.size
        if (count == 0) 3 else count
    }
    
    // Total matches
    val totalMatchesCount = remember(gameTournaments) {
        gameTournaments.size
    }

    Box(
        modifier = modifier
            .aspectRatio(0.85f)
            .border(
                1.5.dp, 
                if (isIndianRoyal) Color(0xFFFFD700).copy(alpha = 0.6f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f), 
                RoundedCornerShape(12.dp)
            )
            .clip(RoundedCornerShape(12.dp))
            .clickable(enabled = !showOverlay) { onClick() }
    ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .drawBehind {
                        // Draw the custom background design reminiscent of the Indian Flag backdrop in the user's screenshot!
                        val w = size.width
                        val h = size.height

                        // Saffron Top (33% height)
                        drawRect(
                            color = Color(0xFFFF9933),
                            size = androidx.compose.ui.geometry.Size(w, h * 0.33f)
                        )

                        // White Center (33% height)
                        drawRect(
                            color = Color(0xFFFFFFFF),
                            topLeft = Offset(0f, h * 0.33f),
                            size = androidx.compose.ui.geometry.Size(w, h * 0.34f)
                        )

                        // Green Bottom (33% height)
                        drawRect(
                            color = Color(0xFF138808),
                            topLeft = Offset(0f, h * 0.67f),
                            size = androidx.compose.ui.geometry.Size(w, h * 0.33f)
                        )

                        // Abstract Wavy/Crease layer to replicate realistic crumpled metal texture
                        drawRect(
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    Color.Black.copy(alpha = 0.2f),
                                    Color.Transparent,
                                    Color.White.copy(alpha = 0.25f),
                                    Color.Black.copy(alpha = 0.4f)
                                )
                            )
                        )

                        // Ashoka Chakra Blue Stamp in the exact center
                        drawCircle(
                            color = Color(0xFF000080),
                            radius = h * 0.15f,
                            center = Offset(w / 2f, h / 2f),
                            style = Stroke(width = 3f)
                        )
                        
                        // Chakra Spokes
                        for (i in 0 until 12) {
                            val angle = (i * 30) * Math.PI / 180f
                            val startX = (w / 2f)
                            val startY = (h / 2f)
                            val endX = (w / 2f) + (h * 0.15f) * Math.cos(angle).toFloat()
                            val endY = (h / 2f) + (h * 0.15f) * Math.sin(angle).toFloat()
                            drawLine(
                                color = Color(0xFF000080),
                                start = Offset(startX, startY),
                                end = Offset(endX, endY),
                                strokeWidth = 2f
                            )
                        }
                    }
            ) {
                // Label box at the bottom - changed to a gorgeous glossy glass layout, removing the heavy black backing
                if (title.isNotBlank() && title != "null") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(28.dp)
                            .align(Alignment.BottomCenter)
                            .background(
                                Brush.verticalGradient(
                                    colors = if (isIndianRoyal) {
                                        listOf(
                                            Color(0x3BFFFFFF), // Glossy sheen on top (23% white)
                                            Color(0x19FFFFFF), // 10% white translucency
                                            Color(0x33FF9933)  // Saffron gold tint reflection at the bottom
                                        )
                                    } else {
                                        listOf(
                                            Color(0x50FFFFFF),
                                            Color(0x1A000000)
                                        )
                                    }
                                )
                            )
                            .border(
                                width = 0.8.dp,
                                brush = Brush.horizontalGradient(
                                    colors = if (isIndianRoyal) {
                                        listOf(Color(0xFFFFD700), Color(0xFFFFFFFF), Color(0xFF128807))
                                    } else {
                                        listOf(Color.White.copy(alpha = 0.4f), Color.White.copy(alpha = 0.15f))
                                    }
                                ),
                                shape = RoundedCornerShape(bottomStart = 12.dp, bottomEnd = 12.dp)
                            )
                            .padding(horizontal = 5.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = title,
                            color = Color.White,
                            fontWeight = FontWeight.Black,
                            fontSize = 9.5.sp,
                            lineHeight = 12.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                            textAlign = TextAlign.Start
                        )
                        
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .clickable { showOverlay = true }
                                .padding(horizontal = 2.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.KeyboardArrowUp,
                                contentDescription = "Show Stats",
                                tint = Color.White,
                                modifier = Modifier
                                    .size(15.dp)
                                    .graphicsLayer {
                                        translationY = translateY * density
                                    }
                            )
                        }
                    }
                }
            }

            AnimatedVisibility(
                visible = showOverlay,
                enter = slideInVertically(
                    initialOffsetY = { it },
                    animationSpec = tween(durationMillis = 400, easing = FastOutSlowInEasing)
                ) + fadeIn(),
                exit = slideOutVertically(
                    targetOffsetY = { it },
                    animationSpec = tween(durationMillis = 350, easing = FastOutSlowInEasing)
                ) + fadeOut(),
                modifier = Modifier.fillMaxSize()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = if (isIndianRoyal) {
                                    listOf(
                                        Color(0xFA05021A),
                                        Color(0xFA261435)
                                    )
                                } else {
                                    listOf(
                                        Color(0xFA121212),
                                        Color(0xFA1E1E1E)
                                    )
                                }
                            )
                        )
                        .border(
                            1.5.dp,
                            if (isIndianRoyal) Color(0xFFFFD700) else MaterialTheme.colorScheme.primary,
                            RoundedCornerShape(12.dp)
                        )
                        .clickable(enabled = true, onClick = {}), // intercept parent clicks
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 6.dp, vertical = 4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(13.dp)
                                .align(Alignment.TopEnd)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.15f))
                                .clickable { showOverlay = false },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Close Stats",
                                tint = Color.White,
                                modifier = Modifier.size(8.dp)
                            )
                        }

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .align(Alignment.Center)
                                .padding(top = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = title,
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 9.sp,
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            
                            HorizontalDivider(
                                color = Color.White.copy(alpha = 0.2f),
                                thickness = 0.5.dp,
                                modifier = Modifier.padding(vertical = 1.dp)
                            )
                            
                            StatItemRow(
                                label = "TOTAL USER JOIN", 
                                value = "$totalJoinedActive", 
                                color = if (isIndianRoyal) Color(0xFFFF9933) else MaterialTheme.colorScheme.primary,
                                showLiveDot = true,
                                dotAlpha = dotAlpha
                            )
                            
                            StatItemRow(
                                label = "TOTAL USER COMPLETE", 
                                value = "$totalPlayedCompleted", 
                                color = Color(0xFF4CAF50)
                            )
                            
                            StatItemRow(
                                label = "TOTAL MODS", 
                                value = "$totalModes", 
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }
    }

@Composable
fun StatItemRow(
    label: String,
    value: String,
    color: Color,
    showLiveDot: Boolean = false,
    dotAlpha: Float = 1f
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 0.5.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (showLiveDot) {
                Box(
                    modifier = Modifier
                        .size(5.dp)
                        .clip(CircleShape)
                        .graphicsLayer { alpha = dotAlpha }
                        .background(Color.Red)
                )
            }
            Text(
                text = label,
                color = Color.White.copy(alpha = 0.7f),
                fontWeight = FontWeight.Bold,
                fontSize = 7.sp
            )
        }
        Text(
            text = value,
            color = color,
            fontWeight = FontWeight.Black,
            fontSize = 8.sp
        )
    }
}

@Composable
fun EmptyContestsCard() {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(
                1.dp,
                Color.LightGray.copy(alpha = 0.12f),
                RoundedCornerShape(12.dp)
            ),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.4f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 24.dp, horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Default.EmojiEvents,
                contentDescription = "No upcoming contests",
                tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.4f),
                modifier = Modifier.size(44.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "No upcoming matches joined.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
        }
    }
}

// Helper parser for tournament start time: extracts just hour and minutes
fun parseTournamentTime(dateTimeString: String): String {
    val regex = """(\d{1,2}):(\d{2})\s*(AM|PM|am|pm)""".toRegex()
    val match = regex.find(dateTimeString)
    if (match != null) {
        val (h, m, ampm) = match.destructured
        return "$h:$m ${ampm.uppercase()}"
    }
    return "08:30 PM"
}

@Composable
fun MatchCredentialsSection(tournament: Tournament) {
    var ticks by remember { mutableStateOf(0) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(1000)
            ticks++
        }
    }

    // Interactive countdown calculation: count down deterministic seconds
    val durationSeconds = remember(tournament.id) { 360 + (tournament.id % 5) * 120 }
    val remainingSeconds = (durationSeconds - ticks).coerceAtLeast(0)
    val credentialsAvailable = tournament.roomCredentialsAvailable || remainingSeconds == 0

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 10.dp)
            .border(
                1.dp,
                if (credentialsAvailable) Color(0xFF4CAF50).copy(alpha = 0.4f) else Color(0xFFFF9900).copy(alpha = 0.3f),
                RoundedCornerShape(8.dp)
            ),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
        ),
        shape = RoundedCornerShape(8.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Display exact Match Title
            Text(
                text = tournament.title.uppercase(),
                fontSize = 12.sp,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(6.dp))

            if (!credentialsAvailable) {
                // Room ID & Password coming soon with Countdown timer below
                Text(
                    text = "ROOM ID & PASSWORD COMING SOON",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Black,
                    color = Color(0xFFFF9900)
                )
                Spacer(modifier = Modifier.height(6.dp))

                val hours = remainingSeconds / 3600
                val minutes = (remainingSeconds % 3600) / 60
                val seconds = remainingSeconds % 60
                val countdownStr = String.format("%02d:%02d:%02d", hours, minutes, seconds)

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.HourglassEmpty,
                        contentDescription = "Waiting",
                        tint = Color(0xFFFF9900),
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = countdownStr,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        letterSpacing = 1.sp
                    )
                }
            } else {
                // Room ID & Password is available!
                val finalRoomId = if (tournament.roomId.isNotEmpty()) tournament.roomId else "ROOM_${1000 + tournament.id}"
                val finalRoomPass = if (tournament.roomPassword.isNotEmpty()) tournament.roomPassword else "PASS_${tournament.id * 11}"

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        // Box 1: Room ID
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(6.dp),
                            modifier = Modifier
                                .weight(1f)
                                .border(0.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f), RoundedCornerShape(6.dp))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("ROOM ID", fontSize = 7.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f), fontWeight = FontWeight.Bold)
                                    Text(finalRoomId, fontSize = 10.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                val context = LocalContext.current
                                Icon(
                                    imageVector = Icons.Default.ContentCopy,
                                    contentDescription = "Copy ID",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier
                                        .size(12.dp)
                                        .clickable {
                                            val clipboard = context.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                                            val clip = android.content.ClipData.newPlainText("Room ID", finalRoomId)
                                            clipboard.setPrimaryClip(clip)
                                        }
                                )
                            }
                        }

                        // Box 2: Password
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(6.dp),
                            modifier = Modifier
                                .weight(1f)
                                .border(0.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f), RoundedCornerShape(6.dp))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("PASSWORD", fontSize = 7.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f), fontWeight = FontWeight.Bold)
                                    Text(finalRoomPass, fontSize = 10.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                val context = LocalContext.current
                                Icon(
                                    imageVector = Icons.Default.ContentCopy,
                                    contentDescription = "Copy Password",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier
                                        .size(12.dp)
                                        .clickable {
                                            val clipboard = context.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                                            val clip = android.content.ClipData.newPlainText("Room Pass", finalRoomPass)
                                            clipboard.setPrimaryClip(clip)
                                        }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.width(6.dp))
                    
                    val context = LocalContext.current
                    IconButton(
                        onClick = {
                            val clipboard = context.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                            val combinedText = "Room ID: $finalRoomId\nPassword: $finalRoomPass"
                            val clip = android.content.ClipData.newPlainText("Room Credentials", combinedText)
                            clipboard.setPrimaryClip(clip)
                        },
                        modifier = Modifier
                            .size(28.dp)
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f), CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ContentCopy,
                            contentDescription = "Copy Both",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Beautiful instruction strings as requested under room credentials
                Text(
                    text = "रूम आईडी पासवर्ड कॉपी करें और अपना गेम ओपन करके रूम ज्वाइन करें। कृपया अपना स्लॉट नंबर ही सेलेक्ट करना",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF4CAF50),
                    textAlign = TextAlign.Center,
                    lineHeight = 15.sp,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
            }
        }
    }
}

// Custom match element list template showing clean gaming UI info
@Composable
fun ContestMatchItem(
    tournament: Tournament,
    isJoined: Boolean,
    onClick: () -> Unit
) {
    val isIndianRoyal = MaterialTheme.colorScheme.primary == Color(0xFFFF9933)
    val isLight = MaterialTheme.colorScheme.background == Color(0xFFF8FAFC)
    val cardBg = if (isIndianRoyal) Color.Transparent else MaterialTheme.colorScheme.surface
    val cardBorderColor = if (isIndianRoyal) {
        Color(0xFFFFD700).copy(alpha = 0.35f)
    } else {
        if (isJoined) {
            Color(0xFF4CAF50).copy(alpha = if (isLight) 0.65f else 0.4f)
        } else {
            if (isLight) MaterialTheme.colorScheme.primary.copy(alpha = 0.32f)
            else MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
        }
    }

    val cardBgModifier = if (isIndianRoyal) {
        Modifier.background(
            Brush.verticalGradient(
                colors = listOf(
                    Color(0x3BFF9933), // Smoky translucent Saffron
                    Color(0x28FFFFFF), // Smoky translucent White
                    Color(0x3B128807)  // Smoky translucent Green
                )
            )
        )
    } else {
        Modifier.background(cardBg)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(
                1.5.dp,
                cardBorderColor,
                RoundedCornerShape(12.dp)
            )
            .clickable { onClick() }
            .testTag("match_item_${tournament.id}"),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.Transparent
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .then(cardBgModifier)
                .padding(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Game Tag Badge
                Surface(
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                    contentColor = MaterialTheme.colorScheme.primary,
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = tournament.gameName,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }

                // Check or registration badge
                if (isJoined) {
                    Surface(
                        color = Color(0xFF1B5E20),
                        contentColor = Color.White,
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = "Active",
                                modifier = Modifier.size(13.dp),
                                tint = Color.Green
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "JOINED",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                } else {
                    Text(
                        text = "ENTRY: ${tournament.fee.toInt()} MBZ",
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Black,
                        fontSize = 12.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Title and start time on the right side of the row as requested
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = tournament.title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Black,
                        fontSize = 15.sp
                    ),
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                
                Spacer(modifier = Modifier.width(10.dp))
                
                Surface(
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                    shape = RoundedCornerShape(4.dp)
                ) {
                    Text(
                        text = parseTournamentTime(tournament.dateTime),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            // Description
            Text(
                text = tournament.description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(vertical = 4.dp)
            )

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 10.dp),
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Time tag
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Schedule,
                        contentDescription = "Schedule",
                        tint = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = tournament.dateTime,
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
                        fontWeight = FontWeight.SemiBold
                    )
                }

                // Prize tag
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "PRIZE POOL",
                        fontSize = 9.sp,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f),
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${tournament.prizePool.toInt()} MBZ",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFFFF9900)
                    )
                }
            }

            val showLining = tournament.status.equals("Upcoming", ignoreCase = true)
            if (showLining) {
                // Slots meter progress
                Spacer(modifier = Modifier.height(8.dp))
                val percentFilled = tournament.filledSlots.toFloat() / tournament.maxSlots.toFloat()
                FlashlightProgressIndicator(
                    progress = percentFilled,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "${tournament.filledSlots} joined",
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${tournament.maxSlots - tournament.filledSlots} slots left",
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Waiting Countdown or active room credentials section at the bottom of the card if joined!
            if (isJoined) {
                MatchCredentialsSection(tournament)
            }
        }
    }
}

@Composable
fun FlashlightProgressIndicator(
    progress: Float,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "flashlight")
    val sweepOffset by infiniteTransition.animateFloat(
        initialValue = -0.3f,
        targetValue = 1.3f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "sweep"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(8.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.15f))
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height
            val filledWidth = width * progress.coerceIn(0f, 1f)

            if (filledWidth > 0f) {
                // Draw filled bar with gradient
                val fillBrush = Brush.horizontalGradient(
                    colors = listOf(
                        Color(0xFFFF9900),
                        Color(0xFFFF5500)
                    )
                )
                drawRoundRect(
                    brush = fillBrush,
                    size = Size(filledWidth, height),
                    cornerRadius = CornerRadius(height / 2, height / 2)
                )

                // Flashlight reflection beam effect
                val beamCenter = filledWidth * sweepOffset
                val beamWidth = 70.dp.toPx()

                val reflexBrush = Brush.horizontalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.0f),
                        Color.White.copy(alpha = 0.4f),
                        Color.White.copy(alpha = 0.9f),
                        Color.White.copy(alpha = 0.4f),
                        Color.White.copy(alpha = 0.0f)
                    ),
                    startX = beamCenter - beamWidth / 2,
                    endX = beamCenter + beamWidth / 2
                )

                drawRoundRect(
                    brush = reflexBrush,
                    size = Size(filledWidth, height),
                    cornerRadius = CornerRadius(height / 2, height / 2)
                )

                // High intensity glow indicator sphere that coordinates the "push" look
                drawCircle(
                    color = Color.White,
                    radius = (height / 2) + 1.5.dp.toPx(),
                    center = Offset(filledWidth, height / 2)
                )
            }
        }
    }
}

// Helper function to pre-populate occupied slots deterministically
fun getTakenSlotsForTournament(tournamentId: Int, filledSlots: Int, maxSlots: Int): Set<Int> {
    val taken = mutableSetOf<Int>()
    val random = java.util.Random(tournamentId.toLong() * 17L)
    val slotsToFill = minOf(filledSlots, maxSlots - 1)
    while (taken.size < slotsToFill) {
        val slotNum = random.nextInt(maxSlots) + 1
        taken.add(slotNum)
    }
    return taken
}

// Tournament Registration Entry Box Dialog
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegistrationDialog(
    tournament: Tournament,
    viewModel: MainViewModel,
    onDismiss: () -> Unit
) {
    val user by viewModel.userState.collectAsState()
    val registrations by viewModel.registrationsState.collectAsState()
    
    val userRegistration = registrations.find { it.tournamentId == tournament.id }
    val isJoined = userRegistration != null
    val userSelectedSlot = userRegistration?.selectedSlot ?: 0

    val userCoins = user?.coins ?: 0.0
    val defaultName = user?.name ?: "MRBATTLEZONE"
    val defaultUid = user?.gamerTag ?: "aabasahofal"

    var selectedSlot by remember { mutableStateOf(0) }
    var registrationStatusMsg by remember { mutableStateOf<String?>(null) }
    var registrationSuccess by remember { mutableStateOf(false) }
    var isSubmitting by remember { mutableStateOf(false) }

    // Slot deterministic set
    val takenSlots = remember(tournament.id, tournament.filledSlots, tournament.maxSlots) {
        getTakenSlotsForTournament(tournament.id, tournament.filledSlots, tournament.maxSlots)
    }

    Dialog(onDismissRequest = onDismiss) {
        if (isJoined) {
            // Already Joined View (Compact Box layout matching user requirement)
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .background(Color(0xFF4CAF50).copy(alpha = 0.12f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = "Success",
                            tint = Color(0xFF4CAF50),
                            modifier = Modifier.size(28.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "Successfully joined for match",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFF4CAF50),
                        textAlign = TextAlign.Center
                    )

                    Text(
                        text = tournament.title,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Green Selected Slot Display
                    Surface(
                        color = Color(0xFF4CAF50).copy(alpha = 0.1f),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.ConfirmationNumber,
                                contentDescription = "slot icon",
                                tint = Color(0xFF4CAF50),
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "YOUR SLOT NUMBER: SLOT #${String.format("%02d", userSelectedSlot)}",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Black,
                                color = Color(0xFF4CAF50)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Simulated admin availability option toggle
                    var simulateCredentialsOnline by remember { mutableStateOf(true) }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { simulateCredentialsOnline = !simulateCredentialsOnline }
                            .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.06f), RoundedCornerShape(6.dp))
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Admin Upload Status (Simulated)",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = if (simulateCredentialsOnline) "Available" else "Locked",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Black,
                                color = if (simulateCredentialsOnline) Color(0xFF4CAF50) else Color(0xFFFF1E27),
                                modifier = Modifier.padding(end = 6.dp)
                            )
                            Switch(
                                checked = simulateCredentialsOnline,
                                onCheckedChange = { simulateCredentialsOnline = it },
                                modifier = Modifier.scale(0.6f)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    if (simulateCredentialsOnline) {
                        // Room details boxes layout on left + joint copy button on right
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val clipboard = androidx.compose.ui.platform.LocalClipboardManager.current
                            var combinedCopied by remember { mutableStateOf(false) }

                            LaunchedEffect(combinedCopied) {
                                if (combinedCopied) {
                                    delay(2000)
                                    combinedCopied = false
                                }
                            }

                            // Left side containing ID and Password slots
                            Column(
                                modifier = Modifier.weight(0.72f),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                // Room ID Box
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.15f), RoundedCornerShape(8.dp))
                                        .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.05f))
                                        .padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column {
                                        Text("ROOM ID", fontSize = 8.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                                        Text("MRW_ROOM_104", fontSize = 12.sp, fontWeight = FontWeight.Black)
                                    }
                                    IconButton(
                                        onClick = {
                                            clipboard.setText(androidx.compose.ui.text.AnnotatedString("MRW_ROOM_104"))
                                        },
                                        modifier = Modifier.size(24.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.ContentCopy,
                                            contentDescription = "copy room id",
                                            modifier = Modifier.size(13.dp),
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }

                                // Password Box
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.15f), RoundedCornerShape(8.dp))
                                        .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.05f))
                                        .padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column {
                                        Text("PASSWORD", fontSize = 8.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                                        Text("555", fontSize = 12.sp, fontWeight = FontWeight.Black)
                                    }
                                    IconButton(
                                        onClick = {
                                            clipboard.setText(androidx.compose.ui.text.AnnotatedString("555"))
                                        },
                                        modifier = Modifier.size(24.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.ContentCopy,
                                            contentDescription = "copy password",
                                            modifier = Modifier.size(13.dp),
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            }

                            // Right Side: Beautiful central Joint copy button!
                            // Matches: "right side mein donon ke vich mein ek copy ka button aur rahega Jahan se user click Karega to donon ek Sath copy ho jaega"
                            Box(
                                modifier = Modifier
                                    .weight(0.28f)
                                    .height(90.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(MaterialTheme.colorScheme.primary)
                                    .border(1.2.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(8.dp))
                                    .clickable {
                                        clipboard.setText(androidx.compose.ui.text.AnnotatedString("Room ID: MRW_ROOM_104\nPassword: 555"))
                                        combinedCopied = true
                                    }
                                    .padding(4.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(
                                        imageVector = Icons.Default.FileCopy,
                                        contentDescription = "copy both",
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = if (combinedCopied) "BOTH\nCOPIED!" else "COPY\nBOTH",
                                        fontSize = 8.5.sp,
                                        fontWeight = FontWeight.Black,
                                        color = Color.White,
                                        textAlign = TextAlign.Center,
                                        lineHeight = 10.sp
                                    )
                                }
                            }
                        }
                    } else {
                        // Locked Timing Screen Layout
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.15f), RoundedCornerShape(8.dp))
                                .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.05f))
                                .padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Default.LockClock,
                                contentDescription = "locked state",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Room Credentials Locked",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Information releases 15 mins before showtime.",
                                fontSize = 10.sp,
                                color = Color.Gray,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(10.dp))

                            val pulseTransition = rememberInfiniteTransition(label = "releasePulse")
                            val alphaPulse by pulseTransition.animateFloat(
                                initialValue = 0.6f,
                                targetValue = 1.0f,
                                animationSpec = infiniteRepeatable(
                                    animation = tween(durationMillis = 800, easing = LinearEasing),
                                    repeatMode = RepeatMode.Reverse
                                ),
                                label = "pulse"
                            )

                            Surface(
                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f),
                                shape = RoundedCornerShape(6.dp),
                                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
                            ) {
                                Text(
                                    text = "⏳ RELEASING IN: 00:14:32",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Black,
                                    color = MaterialTheme.colorScheme.primary.copy(alpha = alphaPulse),
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = onDismiss,
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.15f)),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth().height(38.dp)
                    ) {
                        Text("CLOSE DIALOG", color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold, fontSize = 11.5.sp)
                    }
                }
            }
        } else {
            // New Registration & Slot Selection View
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = viewModel.translate("TOURNAMENT SLOT BOOKING"),
                        fontWeight = FontWeight.Black,
                        fontSize = 15.sp,
                        color = MaterialTheme.colorScheme.primary,
                        letterSpacing = 1.sp
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = tournament.title,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onBackground
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Auto-filled User Details from profile
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.12f), RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.03f))
                            .padding(8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Your Game IGN", fontSize = 9.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                            Text(
                                text = defaultName,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Your Game UID", fontSize = 9.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                            Text(
                                text = defaultUid,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Fee & Balance Overview Card
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                MaterialTheme.colorScheme.outline.copy(alpha = 0.08f),
                                RoundedCornerShape(8.dp)
                            )
                            .padding(10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Entry Fee",
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                            )
                            Text(
                                text = "${tournament.fee.toInt()} MBZ COINS",
                                fontWeight = FontWeight.Black,
                                fontSize = 12.5.sp,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "Your Balance",
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                            )
                            Text(
                                text = "${userCoins.toInt()} MBZ",
                                fontWeight = FontWeight.Black,
                                fontSize = 12.5.sp,
                                color = if (userCoins >= tournament.fee) Color(0xFF4CAF50) else Color(0xFFFF1E27)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    if (userCoins < tournament.fee) {
                        Text(
                            text = "⚠️ Insufficient Balance to book slot. Visit the Wallet Screen to deposit MBZ coins.",
                            color = Color(0xFFFF1E27),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                    }

                    // Dynamic Slot Selection title
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "SELECT YOUR SLOT",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                        )
                        Text(
                            text = if (selectedSlot > 0) "Selected: Slot #$selectedSlot" else "No slot selected",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (selectedSlot > 0) MaterialTheme.colorScheme.primary else Color.Gray
                        )
                    }

                    // Lining slots representation inside scrollable Grid Column Card
                    val slots = (1..tournament.maxSlots).toList()
                    val chunkedSlots = slots.chunked(6)
                    val lockSlotsScroll = remember {
                        object : NestedScrollConnection {
                            override fun onPreScroll(
                                available: Offset,
                                source: NestedScrollSource
                            ): Offset {
                                return Offset.Zero
                            }
                            override suspend fun onPreFling(available: Velocity): Velocity {
                                return Velocity.Zero
                            }
                            override fun onPostScroll(
                                consumed: Offset,
                                available: Offset,
                                source: NestedScrollSource
                            ): Offset {
                                return available // Consume all leftover scroll to lock parent
                            }
                            override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity {
                                return available // Consume all leftover velocity to lock parent
                            }
                        }
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(170.dp)
                            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.15f), RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.05f))
                            .nestedScroll(lockSlotsScroll)
                            .verticalScroll(rememberScrollState())
                            .padding(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        chunkedSlots.forEach { rowSlots ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                rowSlots.forEach { slotNum ->
                                    val isTaken = slotNum in takenSlots
                                    val isSel = selectedSlot == slotNum

                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .aspectRatio(1.2f)
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(
                                                when {
                                                    isTaken -> Color(0xFFFF1E27).copy(alpha = 0.85f) // Occupied is Red
                                                    isSel -> Color(0xFF128807) // Selected slot is Emerald Green (not orange!)
                                                    else -> MaterialTheme.colorScheme.surfaceColorAtElevation(4.dp)
                                                }
                                            )
                                            .border(
                                                1.dp,
                                                if (isSel) Color(0xFF128807) else MaterialTheme.colorScheme.outline.copy(alpha = 0.1f),
                                                RoundedCornerShape(6.dp)
                                            )
                                            .clickable(enabled = !isTaken && !isJoined) {
                                                selectedSlot = slotNum
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = String.format("%02d", slotNum),
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = when {
                                                isTaken -> Color.White
                                                isSel -> Color.White
                                                else -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                                            }
                                        )
                                    }
                                }
                                // Fill remainder column with Spacers
                                val missing = 6 - rowSlots.size
                                if (missing > 0) {
                                    repeat(missing) {
                                        Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }

                    registrationStatusMsg?.let { msg ->
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = msg,
                            color = if (registrationSuccess) Color(0xFF4CAF50) else Color(0xFFFF1E27),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = onDismiss,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.onBackground)
                        ) {
                            Text("Cancel", fontSize = 12.sp)
                        }

                        Button(
                            enabled = userCoins >= tournament.fee && selectedSlot > 0 && !isSubmitting,
                            onClick = {
                                isSubmitting = true
                                registrationStatusMsg = "Registering with Slot #${selectedSlot}..."
                                viewModel.registerForTournament(tournament.id, defaultUid, selectedSlot) { result ->
                                    isSubmitting = false
                                    when (result) {
                                        is RegistrationResult.Success -> {
                                            registrationSuccess = true
                                            registrationStatusMsg = "Successfully joined for match!"
                                        }
                                        is RegistrationResult.Error -> {
                                            registrationSuccess = false
                                            registrationStatusMsg = result.message
                                        }
                                    }
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                disabledContainerColor = Color.LightGray.copy(alpha = 0.3f)
                            ),
                            modifier = Modifier
                                .weight(1.3f)
                                .testTag("submit_registration_button"),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = if (isSubmitting) "BOOKING..." else "BOOK SLOT #${if (selectedSlot > 0) selectedSlot else ""}",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

// Scheduling Admin Flow Dialogue
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScheduleMatchDialog(
    onDismiss: () -> Unit,
    onScheduleSubmit: (String, String, Double, Double, String, String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var gameName by remember { mutableStateOf("BGMI") }
    var fee by remember { mutableStateOf("") }
    var prizePool by remember { mutableStateOf("") }
    var dateTime by remember { mutableStateOf("Today at 09:30 PM") }
    var description by remember { mutableStateOf("") }

    val games = listOf("FREE FIRE MAX", "BGMI", "CALL OF DUTY", "SCARFALL 2.0", "PRIME RUSH")
    var expandedGames by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                item {
                    Text(
                        text = "SCHEDULE NEW TOURNAMENT",
                        fontWeight = FontWeight.Black,
                        fontSize = 16.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                }

                // Title
                item {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Match Title") },
                        placeholder = { Text("MR WARRIOR SUNDAY CLASH") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("admin_match_title")
                    )
                }

                // Game selection
                item {
                    ExposedDropdownMenuBox(
                        expanded = expandedGames,
                        onExpandedChange = { expandedGames = !expandedGames },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedTextField(
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor(),
                            readOnly = true,
                            value = gameName,
                            onValueChange = {},
                            label = { Text("Select Game Theme") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedGames) }
                        )
                        ExposedDropdownMenu(
                            expanded = expandedGames,
                            onDismissRequest = { expandedGames = false }
                        ) {
                            games.forEach { g ->
                                DropdownMenuItem(
                                    text = { Text(g) },
                                    onClick = {
                                        gameName = g
                                        expandedGames = false
                                    }
                                )
                            }
                        }
                    }
                }

                // Entry Fee
                item {
                    OutlinedTextField(
                        value = fee,
                        onValueChange = { fee = it },
                        label = { Text("Entry Fee (MBZ coins)") },
                        placeholder = { Text("10") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                // Prize Pool
                item {
                    OutlinedTextField(
                        value = prizePool,
                        onValueChange = { prizePool = it },
                        label = { Text("Prize Pool (MBZ coins)") },
                        placeholder = { Text("500") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                // Date Time
                item {
                    OutlinedTextField(
                        value = dateTime,
                        onValueChange = { dateTime = it },
                        label = { Text("Date & Time schedule") },
                        placeholder = { Text("Today at 08:30 PM") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                // Description
                item {
                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text("Rules / Guidelines") },
                        placeholder = { Text("Solo match, erangel map. No hacking.") },
                        modifier = Modifier.fillMaxWidth(),
                        maxLines = 3
                    )
                }

                // Action buttons
                item {
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedButton(
                            onClick = onDismiss,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Cancel")
                        }

                        Button(
                            onClick = {
                                val entryFee = fee.toDoubleOrNull() ?: 10.0
                                val prize = prizePool.toDoubleOrNull() ?: 500.0
                                val realTitle = if (title.isEmpty()) "$gameName WARRIOR MATCH" else title
                                onScheduleSubmit(
                                    realTitle,
                                    gameName,
                                    entryFee,
                                    prize,
                                    dateTime,
                                    description.ifEmpty { "Ultimate gaming match showcase" }
                                )
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary
                            ),
                            modifier = Modifier.weight(1f).testTag("save_scheduled_match_btn")
                        ) {
                            Text("SCHEDULE")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun RealTimeLeaderboardWidget(
    activeTournamentName: String = "CHAMPIONS SHOWDOWN ERANGEL",
    modifier: Modifier = Modifier
) {
    // Top 5 players with their current live scores (points)
    var player1 by remember { mutableStateOf(52) }
    var player2 by remember { mutableStateOf(45) }
    var player3 by remember { mutableStateOf(33) }
    var player4 by remember { mutableStateOf(28) }
    var player5 by remember { mutableStateOf(21) }
    
    // Periodically update scores to simulate "real-time" tournament updates
    LaunchedEffect(Unit) {
        while (true) {
            delay(3000)
            // Randomly increase some player's point to show real-time transitions
            val chance = Random.nextInt(5)
            when (chance) {
                0 -> player1 += Random.nextInt(1, 4)
                1 -> player2 += Random.nextInt(1, 4)
                2 -> player3 += Random.nextInt(1, 4)
                3 -> player4 += Random.nextInt(1, 4)
                4 -> player5 += Random.nextInt(1, 4)
            }
        }
    }
    
    val players = listOf(
        Pair("viper_slayer_9", player1),
        Pair("aabasahofal (YOU)", player2),
        Pair("hydra_dynamo", player3),
        Pair("soul_mamee", player4),
        Pair("scout_op", player5)
    ).sortedByDescending { it.second }
    
    // Find absolute max to calculate proportion
    val maxPoints = players.maxOf { it.second }.toFloat().coerceAtLeast(1f)
    
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
        ),
        modifier = modifier
            .fillMaxWidth()
            .border(
                1.dp,
                MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                RoundedCornerShape(16.dp)
            )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Leaderboard,
                        contentDescription = "Championship Analytics",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "LIVE STANDINGS CHART",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.onSurface,
                        letterSpacing = 0.5.sp
                    )
                }
                
                Surface(
                    color = Color.Red.copy(alpha = 0.15f),
                    shape = RoundedCornerShape(4.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .background(Color.Red, CircleShape)
                        )
                        Text(
                            text = "LIVE NOW",
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Red
                        )
                    }
                }
            }
            
            Text(
                text = activeTournamentName,
                fontSize = 10.sp,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 2.dp, bottom = 12.dp)
            )
            
            // Custom Bar Chart Standing visualizer
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                players.forEachIndexed { index, player ->
                    val gamerTag = player.first
                    val points = player.second
                    
                    // Animated bar scaling
                    val barWidthFraction by animateFloatAsState(
                        targetValue = points / maxPoints,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessLow
                        ),
                        label = "barScale"
                    )
                    
                    val isSelf = gamerTag.contains("(YOU)")
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Rank Circle indicator
                        Box(
                            modifier = Modifier
                                .size(20.dp)
                                .background(
                                    if (isSelf) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f),
                                    CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${index + 1}",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelf) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                            )
                        }
                        
                        Spacer(modifier = Modifier.width(10.dp))
                        
                        Column(
                            modifier = Modifier.weight(1f)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top
                            ) {
                                Text(
                                    text = gamerTag,
                                    fontSize = 11.sp,
                                    fontWeight = if (isSelf) FontWeight.Black else FontWeight.Bold,
                                    color = if (isSelf) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = "$points pts",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Black,
                                    color = if (isSelf) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(start = 4.dp)
                                )
                            }
                            
                            Spacer(modifier = Modifier.height(3.dp))
                            
                            // Recharts Style Rounded Bar
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(10.dp)
                                    .background(
                                        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f),
                                        RoundedCornerShape(5.dp)
                                    )
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(barWidthFraction)
                                        .fillMaxHeight()
                                        .background(
                                            Brush.horizontalGradient(
                                                colors = if (isSelf) {
                                                    listOf(
                                                        MaterialTheme.colorScheme.primary,
                                                        MaterialTheme.colorScheme.secondary
                                                    )
                                                } else {
                                                    listOf(
                                                        MaterialTheme.colorScheme.primary.copy(alpha = 0.5f),
                                                        MaterialTheme.colorScheme.primary.copy(alpha = 0.8f)
                                                    )
                                                }
                                            ),
                                            RoundedCornerShape(5.dp)
                                        )
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

fun Modifier.snakeBorder(
    colors: List<Color>,
    strokeWidth: Dp = 1.5.dp,
    borderRadius: Dp = 24.dp,
    durationMillis: Int = 2000
): Modifier = composed {
    val infiniteTransition = rememberInfiniteTransition(label = "snakeBorder")
    val angle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = durationMillis, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "angle"
    )
    
    this.drawWithContent {
        drawContent()
        
        val strokePx = strokeWidth.toPx()
        val radiusPx = borderRadius.toPx().coerceAtLeast(0f)
        val center = Offset(size.width / 2f, size.height / 2f)
        
        val sweepGradient = Brush.sweepGradient(
            colors = colors,
            center = center
        )
        
        rotate(degrees = angle, pivot = center) {
            drawRoundRect(
                brush = sweepGradient,
                topLeft = Offset(strokePx / 2f, strokePx / 2f),
                size = Size(size.width - strokePx, size.height - strokePx),
                cornerRadius = CornerRadius(radiusPx - strokePx / 2f, radiusPx - strokePx / 2f),
                style = Stroke(width = strokePx)
            )
        }
    }
}

@Composable
fun GameDetailSubScreen(
    gameName: String,
    boxes: List<GameBox>,
    tournaments: List<Tournament>,
    registeredIds: List<Int>,
    onBackClick: () -> Unit,
    onBoxClick: (GameBox) -> Unit,
    modifier: Modifier = Modifier,
    isGlobalLoading: Boolean = false
) {
    var localModesLoading by remember(gameName) { mutableStateOf(true) }
    LaunchedEffect(gameName) {
        localModesLoading = true
        delay(650)
        localModesLoading = false
    }
    val isModesLoading = isGlobalLoading || localModesLoading

    val isIndianRoyal = MaterialTheme.colorScheme.primary == Color(0xFFFF9933)

    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = modifier
            .fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 48.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        if (isModesLoading) {
            items(8) {
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.15f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1.1f)
                        .border(
                            1.dp,
                            MaterialTheme.colorScheme.outline.copy(alpha = 0.15f),
                            RoundedCornerShape(12.dp)
                        )
                ) {
                    Box(modifier = Modifier.fillMaxSize().shimmer())
                }
            }
        } else if (boxes.isEmpty()) {
            item(span = { androidx.compose.foundation.lazy.grid.GridItemSpan(2) }) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 120.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.SportsEsports,
                            contentDescription = "No modes found",
                            tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f),
                            modifier = Modifier.size(54.dp)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "No custom contests yet for $gameName",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                        )
                        Text(
                            text = "Modes will be loaded dynamically from the repository database.",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.4f),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 4.dp)
                        )
                    }
                }
            }
        } else {
            items(boxes) { boxItem ->
                val totalJoinedCount = remember(tournaments, boxItem.title) {
                    tournaments.filter { 
                        it.modeTitle.equals(boxItem.title, ignoreCase = true) &&
                        !it.status.equals("Completed", ignoreCase = true)
                    }.sumOf { it.filledSlots }
                }
                GameModeBoxCard(
                    boxItem = boxItem,
                    joinedCount = totalJoinedCount,
                    onClick = { onBoxClick(boxItem) }
                )
            }
        }
    }
}

@Composable
fun GameModeBoxCard(
    boxItem: GameBox,
    joinedCount: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isIndianRoyal = MaterialTheme.colorScheme.primary == Color(0xFFFF9933)
    val isLight = MaterialTheme.colorScheme.background == Color(0xFFF8FAFC)
    val cardBg = if (isIndianRoyal) Color.Transparent else MaterialTheme.colorScheme.surface.copy(alpha = 0.85f)
    val cardBorderColor = if (isIndianRoyal) {
        Color(0xFFFFD700).copy(alpha = 0.4f)
    } else if (isLight) {
        MaterialTheme.colorScheme.primary.copy(alpha = 0.32f)
    } else {
        MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
    }

    val cardBgModifier = if (isIndianRoyal) {
        Modifier.background(
            Brush.verticalGradient(
                colors = listOf(
                    Color(0x3BFF9933), // Smoky translucent Saffron
                    Color(0x28FFFFFF), // Smoky translucent White
                    Color(0x3B128807)  // Smoky translucent Green
                )
            )
        )
    } else {
        Modifier.background(cardBg)
    }

    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.Transparent
        ),
        modifier = modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .border(
                width = 1.5.dp,
                color = cardBorderColor,
                shape = RoundedCornerShape(12.dp)
            )
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().then(cardBgModifier)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1.777f)
                    .background(Color.Black.copy(alpha = 0.4f))
            ) {
                AsyncImage(
                    model = boxItem.imageUrl,
                    contentDescription = boxItem.title.ifBlank { "Game Mode Image" },
                    contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                    error = androidx.compose.ui.graphics.vector.rememberVectorPainter(Icons.Default.Image)
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "JOIN TOTAL USER",
                        color = if (isIndianRoyal) Color(0xFFFF9933) else MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 9.sp,
                        letterSpacing = 0.5.sp
                    )
                    Text(
                        text = "$joinedCount",
                        color = if (isIndianRoyal) Color.White else MaterialTheme.colorScheme.onBackground,
                        fontWeight = FontWeight.Black,
                        fontSize = 11.sp
                    )
                }
                Spacer(modifier = Modifier.height(2.dp))

                if (boxItem.title.isNotBlank()) {
                    Text(
                        text = boxItem.title,
                        color = MaterialTheme.colorScheme.onBackground,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.5.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------------
// GAME MODE MATCHES HUB SCREEN & CUSTOM HOVER CARD INFRASTRUCTURE
// ---------------------------------------------------------------------------------

@Composable
fun GameModeMatchesScreen(
    gameName: String,
    mode: GameBox,
    tournaments: List<Tournament>,
    registeredIds: List<Int>,
    onMatchJoinClick: (Tournament?) -> Unit,
    registrationTournament: Tournament?,
    viewModel: MainViewModel,
    onDetailClick: (Tournament) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    isGlobalLoading: Boolean = false
) {
    val listState = androidx.compose.foundation.lazy.rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(registrationTournament) {
        if (registrationTournament != null) {
            try {
                listState.animateScrollToItem(0)
            } catch (e: Exception) {
                // Safe protection
            }
        }
    }

    val modeMatches = remember(tournaments, mode) {
        tournaments.filter { 
            it.gameName.equals(gameName, ignoreCase = true) && 
            it.modeTitle.equals(mode.title, ignoreCase = true)
        }
    }

    var selectedTab by remember { mutableStateOf("MATCH") } // "MATCH", "ONGOING", "RESULT"
    var activeResultTournamentId by remember { mutableStateOf<Int?>(null) }

    var localMatchesLoading by remember(selectedTab, mode.id) { mutableStateOf(true) }
    LaunchedEffect(selectedTab, mode.id) {
        localMatchesLoading = true
        activeResultTournamentId = null
        delay(750)
        localMatchesLoading = false
    }
    val isMatchesLoading = isGlobalLoading || localMatchesLoading

    val filteredMatches = remember(modeMatches, selectedTab, registeredIds, registrationTournament) {
        val baseMatches = when (selectedTab) {
            "MATCH" -> modeMatches.filter { it.status.equals("Upcoming", ignoreCase = true) }
            "ONGOING" -> modeMatches.filter { it.status.equals("Live", ignoreCase = true) || it.status.equals("Ongoing", ignoreCase = true) }
            "RESULT" -> modeMatches.filter { 
                (it.status.equals("Completed", ignoreCase = true) || it.status.equals("Result", ignoreCase = true)) && 
                it.id in registeredIds 
            }
            else -> modeMatches
        }
        if (registrationTournament != null) {
            baseMatches.filter { it.id != registrationTournament.id }
        } else {
            baseMatches
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
    ) {
        Spacer(modifier = Modifier.height(10.dp))

        val isIndianRoyal = MaterialTheme.colorScheme.primary == Color(0xFFFF9933)
        val tabs = listOf("MATCH", "ONGOING", "RESULT")
        val selectedIndex = tabs.indexOf(selectedTab)

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp)
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                .padding(4.dp)
        ) {
            val containerWidth = maxWidth
            val indicatorWidth = containerWidth / 3f
            
            val animatedOffset by animateDpAsState(
                targetValue = indicatorWidth * selectedIndex,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessLow
                ),
                label = "tab_slide"
            )

            // Sliding Premium Bubble Indicator
            Box(
                modifier = Modifier
                    .offset(x = animatedOffset)
                    .width(indicatorWidth)
                    .height(34.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                Color(0xFFFF8C00), // Premium Saffron-Orange
                                Color(0xFFFF3D00)  // Deep Sizzling Neon Red-Orange
                            )
                        )
                    )
                    .graphicsLayer(
                        shadowElevation = 6f,
                        shape = RoundedCornerShape(8.dp)
                    )
            )

            // Overlaid Labels Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                tabs.forEach { tab ->
                    val isSelected = selectedTab == tab
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(34.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { selectedTab = tab },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (tab == "MATCH") "UPCOMING" else tab,
                            color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.70f),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.5.sp
                        )
                    }
                }
            }
        }

        if (isMatchesLoading) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(8) {
                    TournamentSkeletonItem()
                }
            }
        } else if (filteredMatches.isEmpty() && registrationTournament == null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.SportsEsports,
                        contentDescription = "No matches available",
                        tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.4f),
                        modifier = Modifier.size(54.dp)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = when (selectedTab) {
                            "MATCH" -> "No upcoming matches scheduled"
                            "ONGOING" -> "No ongoing matches currently"
                            "RESULT" -> "No match results available"
                            else -> "No matches available"
                        },
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                    )
                    Text(
                        text = when (selectedTab) {
                            "RESULT" -> "Only matches you joined will display here upon completion."
                            "ONGOING" -> "Ongoing matches have started and are locked."
                            else -> "Explore other tournament categories or custom modes!"
                        },
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.4f),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 4.dp)
                    )
                }
            }
        } else {
            // LazyColumn allows scrolling elements up and down fluidly (Swipe up / down)
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 2.dp, bottom = 120.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // If a match is selected for booking, lift it to the very top with an elegant gap and divider
                val activeRegTournament = registrationTournament?.let { reg ->
                    tournaments.find { it.id == reg.id } ?: reg
                }
                if (activeRegTournament != null) {
                    item(key = "active_booking_slot_selection") {
                        val isJoined = activeRegTournament.id in registeredIds
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // Active Tournament Card Header
                            GameModeMatchItemCard(
                                tournament = activeRegTournament,
                                isJoined = isJoined,
                                onJoinClick = { onMatchJoinClick(activeRegTournament) },
                                onDetailClick = { onDetailClick(activeRegTournament) }
                            )

                            // Interactive Slot selection card
                            InlineJoinFormCard(
                                tournament = activeRegTournament,
                                viewModel = viewModel,
                                onDismiss = { onMatchJoinClick(null) }
                            )
                            
                            // High-end separating visual gap
                            Spacer(modifier = Modifier.height(8.dp))
                            HorizontalDivider(
                                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.15f),
                                thickness = 1.dp
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            
                            Text(
                                text = "OTHER UPCOMING MATCHES",
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.45f),
                                letterSpacing = 0.5.sp
                            )
                        }
                    }
                }

                items(filteredMatches, key = { it.id }) { match ->
                    val isJoined = match.id in registeredIds

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        GameModeMatchItemCard(
                            tournament = match,
                            isJoined = isJoined,
                            onJoinClick = { onMatchJoinClick(match) },
                            onDetailClick = { onDetailClick(match) },
                            onViewResultClick = {
                                activeResultTournamentId = if (activeResultTournamentId == match.id) null else match.id
                            }
                        )

                        if (activeResultTournamentId == match.id) {
                            InlineResultCard(
                                tournament = match,
                                viewModel = viewModel,
                                onDismiss = { activeResultTournamentId = null }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun GameModeMatchItemCard(
    tournament: Tournament,
    isJoined: Boolean,
    onJoinClick: () -> Unit,
    onDetailClick: () -> Unit,
    onViewResultClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    var expandedPrize by remember { mutableStateOf(false) }

    val isIndianRoyal = MaterialTheme.colorScheme.primary == Color(0xFFFF9933)
    val isLight = MaterialTheme.colorScheme.background == Color(0xFFF8FAFC)
    val cardBg = if (isIndianRoyal) Color.Transparent else MaterialTheme.colorScheme.surface
    val cardBorderColor = if (isIndianRoyal) {
        Color(0xFFFFD700).copy(alpha = 0.4f)
    } else {
        if (isJoined) {
            Color(0xFF4CAF50).copy(alpha = if (isLight) 0.65f else 0.4f)
        } else {
            if (isLight) MaterialTheme.colorScheme.primary.copy(alpha = 0.32f)
            else MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
        }
    }

    val cardBgModifier = if (isIndianRoyal) {
        Modifier.background(
            Brush.verticalGradient(
                colors = listOf(
                    Color(0x3BFF9933), // Smoky translucent Saffron Kesari
                    Color(0x28FFFFFF), // Smoky translucent White
                    Color(0x3B128807)  // Smoky translucent Green
                )
            )
        )
    } else {
        Modifier.background(cardBg)
    }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.Transparent
        ),
        modifier = modifier
            .fillMaxWidth()
            .border(
                1.5.dp,
                cardBorderColor,
                RoundedCornerShape(16.dp)
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .then(cardBgModifier)
                .padding(14.dp)
        ) {
            // Match Header info (Match Title and Subtitle)
            Column(modifier = Modifier.padding(bottom = 10.dp)) {
                if (isIndianRoyal) {
                    Text(
                        text = tournament.title,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Black,
                            fontSize = 15.sp,
                            letterSpacing = 0.5.sp,
                            color = Color(0xFFFFD700)
                        )
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "FULL MAP SURVIVAL MATCH",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp,
                            color = Color(0xFFFF9933)
                        ),
                        fontSize = 11.sp
                    )
                } else {
                    Text(
                        text = tournament.title,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Black,
                            fontSize = 15.sp,
                            letterSpacing = 0.5.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "FULL MAP SURVIVAL MATCH",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        ),
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            // 1. Top row containing exactly 4 small distinct boxes
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                val boxModifier = Modifier
                    .weight(1f)
                    .height(34.dp)
                    .border(
                        width = 1.dp,
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.25f),
                        shape = RoundedCornerShape(6.dp)
                    )
                    .background(
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.05f),
                        shape = RoundedCornerShape(6.dp)
                    )
                    .padding(horizontal = 4.dp, vertical = 2.dp)

                // Box 1: e.g. MAP NAME from database schema
                if (tournament.box1Text.isNotBlank()) {
                    Box(modifier = boxModifier, contentAlignment = Alignment.Center) {
                        Text(
                            text = tournament.box1Text,
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // Box 2: e.g. MATCH MODE SQUAD/SOLO from database
                if (tournament.box2Text.isNotBlank()) {
                    Box(modifier = boxModifier, contentAlignment = Alignment.Center) {
                        Text(
                            text = tournament.box2Text,
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // Box 3: e.g. HYBRID TPP/FPP ROUNDS from database
                if (tournament.box3Text.isNotBlank()) {
                    Box(modifier = boxModifier, contentAlignment = Alignment.Center) {
                        Text(
                            text = tournament.box3Text,
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // Box 4: Far-right custom clickable PRIZES box
                if (tournament.box4Text.isNotBlank()) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(34.dp)
                            .border(
                                width = 1.2.dp,
                                color = if (expandedPrize) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary.copy(alpha = 0.4f),
                                shape = RoundedCornerShape(6.dp)
                            )
                            .background(
                                color = if (expandedPrize) MaterialTheme.colorScheme.secondary.copy(alpha = 0.15f) else MaterialTheme.colorScheme.primary.copy(alpha = 0.08f),
                                shape = RoundedCornerShape(6.dp)
                            )
                            .clickable { expandedPrize = !expandedPrize }
                            .padding(horizontal = 4.dp, vertical = 2.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = tournament.box4Text,
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.Black,
                            color = if (expandedPrize) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // Expandable Prize breakdown details section shown directly below the 4 boxes on click
            AnimatedVisibility(
                visible = expandedPrize,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp)
                        .border(
                            1.dp,
                            MaterialTheme.colorScheme.secondary.copy(alpha = 0.3f),
                            RoundedCornerShape(8.dp)
                        )
                        .background(
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                            RoundedCornerShape(8.dp)
                        )
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "🏆 DETAILED PRIZE POOL RANKINGS",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = MaterialTheme.colorScheme.primary,
                        fontSize = 10.sp,
                        letterSpacing = 0.5.sp
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.15f))

                    val prizes = remember(tournament.prizeListString) {
                        tournament.prizeListString.split(",").filter { it.isNotBlank() }
                    }

                    prizes.forEachIndexed { idx, prizeStr ->
                        val parts = prizeStr.split(":")
                        val rankName = parts.getOrNull(0)?.trim() ?: "Rank #${idx + 1}"
                        val rankVal = parts.getOrNull(1)?.trim() ?: ""
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.EmojiEvents,
                                    contentDescription = "prize icon",
                                    tint = when (idx) {
                                        0 -> Color(0xFFFFD700) // Gold
                                        1 -> Color(0xFFC0C0C0) // Silver
                                        2 -> Color(0xFFCD7F32) // Bronze
                                        else -> MaterialTheme.colorScheme.primary.copy(alpha = 0.7f)
                                    },
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = rankName,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Text(
                                text = rankVal,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Black,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 2. Main horizontal layout of Match details
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Column 1 (Left Part): Thumbnail image + Match ID directly below it
                Column(
                    modifier = Modifier.padding(end = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .border(width = 1.dp, color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f), shape = RoundedCornerShape(8.dp))
                    ) {
                        AsyncImage(
                            model = tournament.smallImageUrl.ifBlank { "https://i.postimg.cc/Y0Ybh6cN/586697684.jpg" },
                            contentDescription = "Match Small Image Asset",
                            contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                            error = androidx.compose.ui.graphics.vector.rememberVectorPainter(Icons.Default.SportsEsports)
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "ID: #${tournament.id}",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.primary,
                        textAlign = TextAlign.Center
                    )
                }

                // Column 2 (Right Part): CTA Buttons & Live Slots Tracker (Cuts nicely to the right edge)
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val isLive = tournament.status.equals("Live", ignoreCase = true) || tournament.status.equals("Ongoing", ignoreCase = true)
                    val isCompleted = tournament.status.equals("Completed", ignoreCase = true) || tournament.status.equals("Result", ignoreCase = true)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Compact Details button at left side of row
                        OutlinedButton(
                            onClick = onDetailClick,
                            modifier = Modifier
                                .weight(if (isLive || isCompleted) 1f else 0.38f)
                                .height(38.dp),
                            contentPadding = PaddingValues(horizontal = 4.dp),
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = MaterialTheme.colorScheme.primary,
                                containerColor = Color.Transparent
                            ),
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp,
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)
                             )
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                                modifier = Modifier.fillMaxSize()
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Info,
                                    contentDescription = "info icon",
                                    modifier = Modifier.size(12.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("DETAIL & RULES", fontSize = 9.5.sp, fontWeight = FontWeight.Black)
                            }
                        }

                        if (!isLive && !isCompleted) {
                            // Wide Join button extending to the right edge of the card, only visible for upcoming/joineable matches
                            Button(
                                onClick = { onJoinClick() },
                                modifier = Modifier
                                    .weight(0.62f)
                                    .height(38.dp),
                                contentPadding = PaddingValues(horizontal = 4.dp),
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = when {
                                        isJoined -> Color(0xFF4CAF50)
                                        else -> MaterialTheme.colorScheme.primary
                                    },
                                    contentColor = Color.White,
                                    disabledContainerColor = Color.Gray,
                                    disabledContentColor = Color.White
                                )
                            ) {
                                Text(
                                    text = when {
                                        isJoined -> "JOINED"
                                        else -> "JOIN: ${tournament.fee.toInt()} MBZ"
                                    },
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                    }

                    if (isCompleted) {
                        Button(
                            onClick = { onViewResultClick?.invoke() },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(38.dp),
                            contentPadding = PaddingValues(horizontal = 4.dp),
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isIndianRoyal) Color(0xFFFF9933) else MaterialTheme.colorScheme.primary,
                                contentColor = Color.White
                            )
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.EmojiEvents,
                                    contentDescription = "result icon",
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("VIEW RESULT", fontSize = 10.sp, fontWeight = FontWeight.Black)
                            }
                        }
                    }

                    val showLining = tournament.status.equals("Upcoming", ignoreCase = true)
                    if (showLining) {
                        Spacer(modifier = Modifier.height(4.dp))
                        val percent = tournament.filledSlots.toFloat() / tournament.maxSlots.toFloat()
                        FlashlightProgressIndicator(
                            progress = percent,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${tournament.filledSlots} joined",
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${tournament.maxSlots - tournament.filledSlots} slots left",
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DetailPopupDialog(
    tournament: Tournament,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isPopupLoading by remember(tournament.id) { mutableStateOf(true) }
    LaunchedEffect(tournament.id) {
        isPopupLoading = true
        delay(650)
        isPopupLoading = false
    }

    val isIndianRoyal = MaterialTheme.colorScheme.primary == Color(0xFFFF9933)
    val cardBg = if (isIndianRoyal) Color.Transparent else MaterialTheme.colorScheme.surface
    val cardBorderColor = if (isIndianRoyal) Color(0xFFFFD700).copy(alpha = 0.6f) else MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)

    val dialogBgModifier = if (isIndianRoyal) {
        Modifier.background(
            Brush.verticalGradient(
                colors = listOf(
                    Color(0xEBFF9933), // Vibrant Smoky Saffron (Kesari)
                    Color(0xDDFFFFFF), // Elegant Satin White
                    Color(0xEB128807)  // Vibrant Smoky Emerald Green
                )
            )
        )
    } else {
        Modifier.background(cardBg)
    }

    val dialogShape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp, bottomStart = 0.dp, bottomEnd = 0.dp)

    Dialog(
        onDismissRequest = onDismiss,
        properties = androidx.compose.ui.window.DialogProperties(
            usePlatformDefaultWidth = false
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize(),
            contentAlignment = Alignment.BottomCenter
        ) {
            Card(
                shape = dialogShape,
                colors = CardDefaults.cardColors(
                    containerColor = Color.Transparent
                ),
                modifier = modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.94f) // Stretch beautifully down to the bottom
                    .clip(dialogShape)
                    .then(dialogBgModifier)
                    .border(
                        width = 1.8.dp,
                        color = cardBorderColor,
                        shape = dialogShape
                    )
            ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp)
            ) {
                // Header of Popup layout
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "RULES & DETAILS",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.sp
                        ),
                        color = MaterialTheme.colorScheme.primary
                    )
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(28.dp)
                            .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.15f), CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close dialog modal",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                HorizontalDivider(
                    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f),
                    modifier = Modifier.padding(vertical = 12.dp)
                )

                if (isPopupLoading) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(top = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Card(
                            shape = RoundedCornerShape(10.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.15f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(130.dp)
                        ) {
                            Box(modifier = Modifier.fillMaxSize().shimmer())
                        }
                        
                        repeat(4) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(modifier = Modifier.size(24.dp).clip(CircleShape).shimmer())
                                Box(modifier = Modifier.width(120.dp).height(16.dp).clip(RoundedCornerShape(4.dp)).shimmer())
                                Spacer(modifier = Modifier.weight(1f))
                                Box(modifier = Modifier.width(80.dp).height(16.dp).clip(RoundedCornerShape(4.dp)).shimmer())
                            }
                        }
                        
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.1f))
                        
                        Box(modifier = Modifier.fillMaxWidth(0.6f).height(18.dp).clip(RoundedCornerShape(4.dp)).shimmer())
                        Box(modifier = Modifier.fillMaxWidth().height(12.dp).clip(RoundedCornerShape(3.dp)).shimmer())
                        Box(modifier = Modifier.fillMaxWidth(0.8f).height(12.dp).clip(RoundedCornerShape(3.dp)).shimmer())
                    }
                } else {
                    // Scrollable details section
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        // Panoramic banner graphic background
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(1.777f) // Cinematic 16:9 ratio to show the full poster beautifully
                                .clip(RoundedCornerShape(10.dp))
                                .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.15f), RoundedCornerShape(10.dp))
                        ) {
                            AsyncImage(
                                model = if (tournament.detailImageUrl.isBlank()) tournament.smallImageUrl.ifBlank { "https://i.postimg.cc/Y0Ybh6cN/586697684.jpg" } else tournament.detailImageUrl,
                                contentDescription = "Game banner preview",
                                contentScale = androidx.compose.ui.layout.ContentScale.FillWidth, // Shows the full poster width-wise perfectly
                                modifier = Modifier.fillMaxSize()
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.85f))
                                        )
                                    )
                            )
                            Column(
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(12.dp)
                            ) {
                                Text(
                                    text = tournament.title,
                                    color = Color.White,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "Match Entry Code: #${tournament.id} • ${tournament.gameName}",
                                    color = MaterialTheme.colorScheme.secondary,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        // Highlight parameters block
                        Column(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.05f),
                                    shape = RoundedCornerShape(10.dp)
                                )
                                .padding(12.dp)
                        ) {
                            DetailRowItem(label = "Date & Time Schedule:", value = tournament.dateTime, icon = Icons.Default.Schedule)
                            DetailRowItem(label = "Map Location Territory:", value = tournament.box1Text.ifBlank { "BERMUDA" }, icon = Icons.Default.Map)
                            DetailRowItem(label = "Match Registration Fee:", value = "${tournament.fee.toInt()} MBZ COINS", icon = Icons.Default.Payments)
                            DetailRowItem(label = "Projected Prize Pool:", value = "${tournament.prizePool.toInt()} MBZ COINS", icon = Icons.Default.EmojiEvents)
                        }

                        // Rules block
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "🔴 TOURNAMENT GUIDELINES & MECHANICS",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.ExtraBold),
                                color = Color.Red,
                                fontSize = 11.5.sp
                            )
                            Text(
                                text = tournament.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f),
                                lineHeight = 16.sp
                            )
                        }

                        // Strict anti cheat block
                        Column(
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(width = 1.dp, color = Color.Red.copy(alpha = 0.15f), shape = RoundedCornerShape(8.dp))
                                .background(Color.Red.copy(alpha = 0.05f), RoundedCornerShape(8.dp))
                                .padding(10.dp)
                        ) {
                            Text(
                                text = "⚠️ FAIRPLAY ZERO-TOLERANCE CODE",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Black,
                                color = Color.Red
                            )
                            Text(
                                text = "Use of third-party modifications, system-level clock speed adjustment software, or coordinate assistance overlays will result in a permanent hardware suspension. Room ID and private join passwords are generated 15 minutes prior to scheduling.",
                                fontSize = 9.sp,
                                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
                                lineHeight = 13.sp
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Button(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                    ),
                    border = androidx.compose.foundation.BorderStroke(
                        1.5.dp,
                        MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                    ),
                    modifier = Modifier.fillMaxWidth().height(42.dp)
                ) {
                    val isIndianRoyal = MaterialTheme.colorScheme.primary == Color(0xFFFF9933)
                    val annotatedText = androidx.compose.ui.text.buildAnnotatedString {
                        pushStyle(
                            style = androidx.compose.ui.text.SpanStyle(
                                color = Color(0xFF4CAF50), // Green
                                fontWeight = FontWeight.ExtraBold
                            )
                        )
                        append("accept ")
                        pop()

                        pushStyle(
                            style = androidx.compose.ui.text.SpanStyle(
                                color = Color(0xFFF44336), // Red
                                fontWeight = FontWeight.ExtraBold
                            )
                        )
                        append("rules & details")
                        pop()
                    }

                    Box(contentAlignment = Alignment.Center) {
                        if (isIndianRoyal) {
                            val glistColor = Color(0xFFFFD700) // Rich Glistening Gold
                            val offsets = listOf(
                                androidx.compose.ui.geometry.Offset(-1f, -1f),
                                androidx.compose.ui.geometry.Offset(1f, -1f),
                                androidx.compose.ui.geometry.Offset(-1f, 1f),
                                androidx.compose.ui.geometry.Offset(1f, 1f)
                            )
                            offsets.forEach { offset ->
                                Text(
                                    text = annotatedText,
                                    fontSize = 13.sp,
                                    style = androidx.compose.ui.text.TextStyle(
                                        shadow = androidx.compose.ui.graphics.Shadow(
                                            color = glistColor,
                                            offset = offset,
                                            blurRadius = 2f
                                        )
                                    ),
                                    color = glistColor
                                )
                            }
                        }

                        Text(
                            text = annotatedText,
                            fontSize = 13.sp
                        )
                    }
                }
                Spacer(modifier = Modifier.height(32.dp)) // Lift the button up elegantly
            }
        }
    }
}
}

@Composable
fun DetailRowItem(
    label: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = "label icon",
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
        )
        Spacer(modifier = Modifier.weight(1f))
        Text(
            text = value,
            fontSize = 11.sp,
            fontWeight = FontWeight.Black,
            color = MaterialTheme.colorScheme.onBackground
        )
    }
}

@Composable
fun InlineJoinFormCard(
    tournament: Tournament,
    viewModel: MainViewModel,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val user by viewModel.userState.collectAsState()
    val userCoins = user?.coins ?: 0.0
    val defaultName = user?.appUsername ?: user?.name ?: "MRBATTLEZONE"
    val defaultUid = user?.gamerTag ?: "aabasahofal"

    var enteredName by remember { mutableStateOf(defaultName) }
    var enteredUid by remember { mutableStateOf(defaultUid) }
    var selectedSlot by remember { mutableStateOf(0) }
    var registrationStatusMsg by remember { mutableStateOf<String?>(null) }
    var registrationSuccess by remember { mutableStateOf(false) }
    var isSubmitting by remember { mutableStateOf(false) }

    var isFormLoading by remember(tournament.id) { mutableStateOf(true) }
    LaunchedEffect(tournament.id) {
        isFormLoading = true
        delay(650)
        isFormLoading = false
    }

    // Slot deterministic set
    val takenSlots = remember(tournament.id, tournament.filledSlots, tournament.maxSlots) {
        getTakenSlotsForTournament(tournament.id, tournament.filledSlots, tournament.maxSlots)
    }

    val isIndianRoyal = MaterialTheme.colorScheme.primary == Color(0xFFFF9933)
    val isLight = MaterialTheme.colorScheme.background == Color(0xFFF8FAFC)
    val cardBg = if (isIndianRoyal) Color.Transparent else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
    val cardBorderColor = if (isIndianRoyal) {
        Color(0xFFFFD700).copy(alpha = 0.45f)
    } else {
        if (registrationSuccess) {
            Color(0xFF4CAF50).copy(alpha = if (isLight) 0.65f else 0.5f)
        } else {
            if (isLight) MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
            else MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)
        }
    }

    val cardBgModifier = if (isIndianRoyal) {
        Modifier.background(
            Brush.verticalGradient(
                colors = listOf(
                    Color(0x3BFF9933), // Smoky Saffron
                    Color(0x28FFFFFF), // Smoky White
                    Color(0x3B128807)  // Smoky Green
                )
            )
        )
    } else {
        Modifier.background(cardBg)
    }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.Transparent
        ),
        modifier = modifier
            .fillMaxWidth()
            .border(
                width = 1.5.dp,
                color = cardBorderColor,
                shape = RoundedCornerShape(16.dp)
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .then(cardBgModifier)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (isFormLoading) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth().padding(4.dp)
                ) {
                    Box(modifier = Modifier.fillMaxWidth(0.6f).height(18.dp).clip(RoundedCornerShape(4.dp)).shimmer())
                    Spacer(modifier = Modifier.height(4.dp))
                    Box(modifier = Modifier.fillMaxWidth().height(48.dp).clip(RoundedCornerShape(8.dp)).shimmer())
                    Box(modifier = Modifier.fillMaxWidth().height(48.dp).clip(RoundedCornerShape(8.dp)).shimmer())
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        repeat(5) {
                            Box(modifier = Modifier.size(34.dp).clip(CircleShape).shimmer())
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Box(modifier = Modifier.fillMaxWidth().height(44.dp).clip(RoundedCornerShape(22.dp)).shimmer())
                }
            } else if (registrationSuccess) {
                // Success State View directly in card
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .background(Color(0xFF4CAF50).copy(alpha = 0.15f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = "Success",
                        tint = Color(0xFF4CAF50),
                        modifier = Modifier.size(32.dp)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "SLOT SUCCESSFULLY BOOKED! 🎉",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Black,
                    color = Color(0xFF4CAF50),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "YOUR SLOT NUMBER: SLOT #${String.format("%02d", selectedSlot)}",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Go to the 'Joined' matches tab or see your card below to view Room credentials and match countdown details.",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f),
                    textAlign = TextAlign.Center,
                    lineHeight = 14.sp,
                    modifier = Modifier.padding(horizontal = 8.dp)
                )

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = {
                        onDismiss()
                    },
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF4CAF50)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(40.dp)
                ) {
                    Text("DONE & CLOSE", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            } else {
                // Input Form View
                Text(
                    text = viewModel.translate("TOURNAMENT SLOT BOOKING"),
                    fontWeight = FontWeight.Black,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.primary,
                    letterSpacing = 1.sp
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Editable Fields for Game IGN and Game UID as requested
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = enteredName,
                        onValueChange = { enteredName = it },
                        label = { Text("Game Name (IGN)", fontSize = 9.sp) },
                        textStyle = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(8.dp),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                        )
                    )

                    OutlinedTextField(
                        value = enteredUid,
                        onValueChange = { enteredUid = it },
                        label = { Text("Game UID", fontSize = 9.sp) },
                        textStyle = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(8.dp),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                        )
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Fee & Balance Overview Card
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            MaterialTheme.colorScheme.outline.copy(alpha = 0.08f),
                            RoundedCornerShape(8.dp)
                        )
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Entry Fee",
                            fontSize = 9.sp,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                        )
                        Text(
                            text = "${tournament.fee.toInt()} MBZ COINS",
                            fontWeight = FontWeight.Black,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "Your Balance",
                            fontSize = 9.sp,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                        )
                        Text(
                            text = "${userCoins.toInt()} MBZ",
                            fontWeight = FontWeight.Black,
                            fontSize = 12.sp,
                            color = if (userCoins >= tournament.fee) Color(0xFF4CAF50) else Color(0xFFFF1E27)
                        )
                    }
                }

                if (userCoins < tournament.fee) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "⚠️ Insufficient Balance. Go to the Wallet Screen to deposit MBZ coins.",
                        color = Color(0xFFFF1E27),
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Slot selection title
                Row(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "SELECT YOUR SLOT",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                    )
                    Text(
                        text = if (selectedSlot > 0) "Selected: Slot #$selectedSlot" else "No slot selected",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (selectedSlot > 0) MaterialTheme.colorScheme.primary else Color.Gray
                    )
                }

                // Grid of slots (Scrollable, has increased length as requested)
                val slots = (1..tournament.maxSlots).toList()
                val chunkedSlots = slots.chunked(6)
                val lockSlotsScrollCard = remember {
                    object : NestedScrollConnection {
                        override fun onPreScroll(
                            available: Offset,
                            source: NestedScrollSource
                        ): Offset {
                            return Offset.Zero
                        }
                        override suspend fun onPreFling(available: Velocity): Velocity {
                            return Velocity.Zero
                        }
                        override fun onPostScroll(
                            consumed: Offset,
                            available: Offset,
                            source: NestedScrollSource
                        ): Offset {
                            return available // Consume all leftover scroll to lock parent dialog
                        }
                        override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity {
                            return available // Consume all leftover velocity to lock parent dialog
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(190.dp) // Slightly increased length
                        .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.15f), RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.05f))
                        .nestedScroll(lockSlotsScrollCard)
                        .verticalScroll(rememberScrollState())
                        .padding(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    chunkedSlots.forEach { rowSlots ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            rowSlots.forEach { slotNum ->
                                val isTaken = slotNum in takenSlots
                                val isSel = selectedSlot == slotNum

                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(1.2f)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(
                                            when {
                                                isTaken -> Color(0xFFFF1E27).copy(alpha = 0.85f)
                                                isSel -> Color(0xFF128807) // Selected slot is Emerald Green (not orange!)
                                                else -> MaterialTheme.colorScheme.surface
                                            }
                                        )
                                        .border(
                                            1.dp,
                                            if (isSel) Color(0xFF128807) else MaterialTheme.colorScheme.outline.copy(alpha = 0.15f),
                                            RoundedCornerShape(6.dp)
                                        )
                                        .clickable(enabled = !isTaken) {
                                            selectedSlot = slotNum
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = String.format("%02d", slotNum),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = when {
                                            isTaken -> Color.White
                                            isSel -> Color.White
                                            else -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                                        }
                                    )
                                }
                            }
                            // Filler boxes if less than 6 columns
                            val missing = 6 - rowSlots.size
                            if (missing > 0) {
                                repeat(missing) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }

                // Error status feedback
                registrationStatusMsg?.let { msg ->
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = msg,
                        color = Color(0xFFFF1E27),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Card actions
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f).height(38.dp),
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.onBackground),
                        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                    ) {
                        Text("Cancel", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                    }

                    Button(
                        enabled = userCoins >= tournament.fee && selectedSlot > 0 && enteredName.isNotBlank() && enteredUid.isNotBlank() && !isSubmitting,
                        onClick = {
                            isSubmitting = true
                            registrationStatusMsg = "Registering..."
                            viewModel.registerForTournament(tournament.id, enteredUid, selectedSlot) { result ->
                                isSubmitting = false
                                when (result) {
                                    is RegistrationResult.Success -> {
                                        registrationSuccess = true
                                        registrationStatusMsg = null
                                    }
                                    is RegistrationResult.Error -> {
                                        registrationSuccess = false
                                        registrationStatusMsg = result.message
                                    }
                                }
                            }
                        },
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            disabledContainerColor = Color.Gray.copy(alpha = 0.3f),
                            disabledContentColor = Color.White
                        ),
                        modifier = Modifier.weight(1f).height(38.dp)
                    ) {
                        Text("Confirm Join", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

data class MatchResultRow(
    val rank: Int,
    val username: String,
    val gamerTag: String,
    val kills: Int,
    val coinsWon: Double,
    val isCurrentUser: Boolean = false
)

@Composable
fun InlineResultCard(
    tournament: Tournament,
    viewModel: MainViewModel,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val userState by viewModel.userState.collectAsState()
    val registrations by viewModel.registrationsState.collectAsState()
    val isJoined = remember(registrations, tournament.id) {
        registrations.any { it.tournamentId == tournament.id }
    }
    val username = userState?.appUsername ?: userState?.name ?: "MRBATTLEZONE"
    val gamerTag = userState?.gamerTag ?: "aabasahofal"

    val isIndianRoyal = MaterialTheme.colorScheme.primary == Color(0xFFFF9933)
    val cardBg = if (isIndianRoyal) Color.Transparent else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
    
    val cardBorderColor = if (isIndianRoyal) {
        Color(0xFFFFD700).copy(alpha = 0.45f)
    } else {
        MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f)
    }

    val cardBgModifier = if (isIndianRoyal) {
        Modifier.background(
            Brush.verticalGradient(
                colors = listOf(
                    Color(0x3BFF9933), // Smoky Saffron
                    Color(0x28FFFFFF), // Smoky White
                    Color(0x3B128807)  // Smoky Green
                )
            )
        )
    } else {
        Modifier.background(cardBg)
    }

    var isResultLoading by remember(tournament.id) { mutableStateOf(true) }
    LaunchedEffect(tournament.id) {
        isResultLoading = true
        delay(650)
        isResultLoading = false
    }

    val results = remember(tournament.id, username, gamerTag, isJoined, tournament.maxSlots) {
        val list = mutableListOf<MatchResultRow>()
        val random = java.util.Random(tournament.id.toLong() * 37L)
        
        // If user is joined, place them at a realistic rank (e.g., between 3 and 10)
        val userRank = if (isJoined) {
            3 + random.nextInt(8)
        } else {
            -1
        }
        
        val bots = listOf(
            "VORTEX_OP", "DEADSHOT_F2", "GHOST_RIDER", "HYDRA_ALPHA", "MAFIA_BOSS", "SNIPER_GIRL", "XENON_LEGIT",
            "NIGHTMARE", "CRUSHER", "SHADOW", "BLADE", "WARRIOR", "GLADIATOR", "SPARTAN", "TITAN", "APEX", "ZEUS",
            "ODIN", "THOR", "LOKI", "HADES", "KRONOS", "ARES", "HERMES", "NEXUS", "CYPHER", "REAPER", "SPECTRE",
            "PHANTOM", "VIPER", "VENOM", "COBRA", "RAPTOR", "FALCON", "STRIKER", "HUNTER", "RANGER", "OUTLAW",
            "BANDIT", "ROGUE", "SABOTEUR", "ASSASSIN", "WARLORD", "CHAMPION", "HERO", "LEGEND", "MYTH", "BEAST"
        )
        
        for (rank in 1..tournament.maxSlots) {
            val isUser = rank == userRank
            val uName = if (isUser) {
                username.uppercase()
            } else {
                val botBase = bots[rank % bots.size]
                "${botBase}_${rank + 10}"
            }
            val gTag = if (isUser) {
                gamerTag.lowercase()
            } else {
                "${uName.lowercase()}${rank + 3}"
            }
            
            // Kills scale down with rank
            val kills = if (rank == 1) {
                12 + random.nextInt(6)
            } else if (rank <= 3) {
                8 + random.nextInt(4)
            } else if (rank <= 10) {
                4 + random.nextInt(4)
            } else if (rank <= 25) {
                1 + random.nextInt(3)
            } else {
                if (random.nextFloat() < 0.25f) 1 else 0
            }
            
            // Prize Coins won scale down with rank
            val coinsWon = if (rank == 1) {
                tournament.prizePool * 0.40
            } else if (rank == 2) {
                tournament.prizePool * 0.20
            } else if (rank == 3) {
                tournament.prizePool * 0.10
            } else if (rank <= 10) {
                tournament.prizePool * 0.03
            } else if (rank <= 25) {
                tournament.prizePool * 0.012
            } else {
                0.0
            }
            
            list.add(MatchResultRow(rank, uName, gTag, kills, coinsWon, isUser))
        }
        list
    }

    // Custom Swords (Talwar) Painter
    val swordPainter = remember {
        object : androidx.compose.ui.graphics.painter.Painter() {
            override val intrinsicSize: androidx.compose.ui.geometry.Size
                get() = androidx.compose.ui.geometry.Size(24f, 24f)

            override fun androidx.compose.ui.graphics.drawscope.DrawScope.onDraw() {
                val w = size.width
                val h = size.height
                val strokeWidthVal = 2.5f

                // First Sword (pointing top-right to bottom-left)
                drawLine(
                    color = Color.White,
                    start = androidx.compose.ui.geometry.Offset(w * 0.82f, h * 0.18f),
                    end = androidx.compose.ui.geometry.Offset(w * 0.40f, h * 0.60f),
                    strokeWidth = strokeWidthVal,
                    cap = androidx.compose.ui.graphics.StrokeCap.Round
                )
                // First Guard
                drawLine(
                    color = Color.White,
                    start = androidx.compose.ui.geometry.Offset(w * 0.32f, h * 0.52f),
                    end = androidx.compose.ui.geometry.Offset(w * 0.48f, h * 0.68f),
                    strokeWidth = strokeWidthVal * 0.8f,
                    cap = androidx.compose.ui.graphics.StrokeCap.Round
                )
                // First Hilt
                drawLine(
                    color = Color.White,
                    start = androidx.compose.ui.geometry.Offset(w * 0.40f, h * 0.60f),
                    end = androidx.compose.ui.geometry.Offset(w * 0.25f, h * 0.75f),
                    strokeWidth = strokeWidthVal * 0.7f,
                    cap = androidx.compose.ui.graphics.StrokeCap.Round
                )
                // First Pommel
                drawCircle(
                    color = Color.White,
                    radius = w * 0.04f,
                    center = androidx.compose.ui.geometry.Offset(w * 0.23f, h * 0.77f)
                )

                // Second Sword (pointing top-left to bottom-right)
                drawLine(
                    color = Color.White,
                    start = androidx.compose.ui.geometry.Offset(w * 0.18f, h * 0.18f),
                    end = androidx.compose.ui.geometry.Offset(w * 0.60f, h * 0.60f),
                    strokeWidth = strokeWidthVal,
                    cap = androidx.compose.ui.graphics.StrokeCap.Round
                )
                // Second Guard
                drawLine(
                    color = Color.White,
                    start = androidx.compose.ui.geometry.Offset(w * 0.68f, h * 0.52f),
                    end = androidx.compose.ui.geometry.Offset(w * 0.52f, h * 0.68f),
                    strokeWidth = strokeWidthVal * 0.8f,
                    cap = androidx.compose.ui.graphics.StrokeCap.Round
                )
                // Second Hilt
                drawLine(
                    color = Color.White,
                    start = androidx.compose.ui.geometry.Offset(w * 0.60f, h * 0.60f),
                    end = androidx.compose.ui.geometry.Offset(w * 0.75f, h * 0.75f),
                    strokeWidth = strokeWidthVal * 0.7f,
                    cap = androidx.compose.ui.graphics.StrokeCap.Round
                )
                // Second Pommel
                drawCircle(
                    color = Color.White,
                    radius = w * 0.04f,
                    center = androidx.compose.ui.geometry.Offset(w * 0.77f, h * 0.77f)
                )
            }
        }
    }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.Transparent
        ),
        modifier = modifier
            .fillMaxWidth()
            .border(
                width = 1.5.dp,
                color = cardBorderColor,
                shape = RoundedCornerShape(16.dp)
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .then(cardBgModifier)
                .padding(top = 12.dp, bottom = 4.dp, start = 12.dp, end = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header row with CLOSE button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "🏆 MATCH RESULT & LEADERBOARD",
                        fontWeight = FontWeight.Black,
                        fontSize = 12.5.sp,
                        color = if (isIndianRoyal) Color(0xFFFFD700) else MaterialTheme.colorScheme.primary,
                        letterSpacing = 0.5.sp
                    )
                    Text(
                        text = "Official Standings and Coin Rewards",
                        fontSize = 9.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                }

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .size(24.dp)
                        .background(Color.White.copy(alpha = 0.15f), CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close Results",
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(12.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (isResultLoading) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth().padding(4.dp)
                ) {
                    repeat(5) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(40.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .shimmer()
                        )
                    }
                }
            } else {
                val lockResultScroll = remember {
                    object : NestedScrollConnection {
                        override fun onPreScroll(
                            available: Offset,
                            source: NestedScrollSource
                        ): Offset {
                            return Offset.Zero
                        }
                        override suspend fun onPreFling(available: Velocity): Velocity {
                            return Velocity.Zero
                        }
                        override fun onPostScroll(
                            consumed: Offset,
                            available: Offset,
                            source: NestedScrollSource
                        ): Offset {
                            return available // Consumes all leftover scroll to lock parent
                        }
                        override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity {
                            return available // Consumes all leftover velocity to lock parent
                        }
                    }
                }

                Column(
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 650.dp)
                        .nestedScroll(lockResultScroll)
                        .verticalScroll(rememberScrollState())
                ) {
                    results.forEach { row ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    when {
                                        row.isCurrentUser -> if (isIndianRoyal) Color(0x33FF9933) else MaterialTheme.colorScheme.secondary.copy(alpha = 0.15f)
                                        else -> MaterialTheme.colorScheme.surface.copy(alpha = 0.3f)
                                    }
                                )
                                .border(
                                    1.dp,
                                    when {
                                        row.isCurrentUser -> if (isIndianRoyal) Color(0xFFFFD700) else MaterialTheme.colorScheme.secondary
                                        else -> Color.Transparent
                                    },
                                    RoundedCornerShape(10.dp)
                                )
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Rank circular badge on the left
                            Box(
                                modifier = Modifier
                                    .size(22.dp)
                                    .clip(CircleShape)
                                    .background(
                                        when (row.rank) {
                                            1 -> Color(0xFFFFD700) // Gold
                                            2 -> Color(0xFFC0C0C0) // Silver
                                            3 -> Color(0xFFCD7F32) // Bronze
                                            else -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f)
                                        }
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "${row.rank}",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Black,
                                    color = when (row.rank) {
                                        1, 2, 3 -> Color.Black
                                        else -> MaterialTheme.colorScheme.onSurface
                                    }
                                )
                            }

                            Spacer(modifier = Modifier.width(10.dp))

                            // Username and gamerTag in the middle
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = row.username,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = if (row.isCurrentUser) {
                                            if (isIndianRoyal) Color(0xFFFF9933) else MaterialTheme.colorScheme.secondary
                                        } else {
                                            MaterialTheme.colorScheme.onSurface
                                        }
                                    )
                                    if (row.isCurrentUser) {
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Box(
                                            modifier = Modifier
                                                .background(
                                                    if (isIndianRoyal) Color(0xFFFF9933).copy(alpha = 0.2f) else MaterialTheme.colorScheme.secondary.copy(alpha = 0.2f),
                                                    RoundedCornerShape(4.dp)
                                                )
                                                .padding(horizontal = 4.dp, vertical = 1.dp)
                                        ) {
                                            Text(
                                                text = "YOU",
                                                fontSize = 7.sp,
                                                fontWeight = FontWeight.Black,
                                                color = if (isIndianRoyal) Color(0xFFFF9933) else MaterialTheme.colorScheme.secondary
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = "@${row.gamerTag}",
                                    fontSize = 8.sp,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                                )
                            }

                            // Kills on center-right
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp),
                                modifier = Modifier.padding(horizontal = 8.dp)
                            ) {
                                Icon(
                                    painter = swordPainter,
                                    contentDescription = "kills",
                                    tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                                    modifier = Modifier.size(11.dp)
                                )
                                Text(
                                    text = "${row.kills} Killed",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }

                            Spacer(modifier = Modifier.width(6.dp))

                            // Prize Won on far right (Coin symbol + Prize block)
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Payments,
                                    contentDescription = "coins",
                                    tint = if (row.coinsWon > 0) Color(0xFFFFD700) else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f),
                                    modifier = Modifier.size(11.dp)
                                )
                                Text(
                                    text = if (row.coinsWon > 0) "+${row.coinsWon.toInt()} MBZ" else "0 MBZ",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Black,
                                    color = if (row.coinsWon > 0) Color(0xFF4CAF50) else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
