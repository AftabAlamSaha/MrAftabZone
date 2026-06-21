package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.foundation.Canvas
import androidx.compose.ui.unit.Dp
import coil.compose.AsyncImage
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.viewmodel.MainViewModel
import com.example.ui.components.LeaderboardRowSkeletonItem
import kotlinx.coroutines.delay
import kotlin.random.Random

// Dummy players for the standings
data class StandingsPlayer(
    val rank: Int,
    val gamerTag: String,
    val kills: Int,
    val points: Int,
    val isAlive: Boolean,
    val isSelf: Boolean = false
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LeaderboardScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val tournaments by viewModel.tournamentsState.collectAsState()
    val user by viewModel.userState.collectAsState()

    var selectedTournamentIdx by remember { mutableStateOf(0) }
    var expandedDropdown by remember { mutableStateOf(false) }

    // Simulated high-fidelity skeleton loading state triggered when user changes arenas
    var isLoading by remember { mutableStateOf(true) }
    LaunchedEffect(selectedTournamentIdx) {
        isLoading = true
        delay(1200)
        isLoading = false
    }

    // Live Kill feed ticker states
    val killFeeds = remember { mutableStateListOf<String>() }
    val weaponNames = listOf("AWM (Headshot)", "M416", "M1887 shotgun", "AKM", "Grenade", "Katana", "SCAR-L", "Groza")
    val dummyGamertags = listOf("soul_mamee", "hydra_dynamo", "viper_slayer_9", "clutchgod_yt", "kronten_baba", "shun_gaming", "morty_og", "fury_warrior", "scout_op")

    // Seed initial kill feeds
    LaunchedEffect(Unit) {
        killFeeds.add("🔴 MATCH DETECTED: Arena live feed authorized...")
        killFeeds.add("⚡ soul_mamee eliminated fury_warrior using M416")
    }

    // Coroutine to periodically insert new simulated logs
    LaunchedEffect(selectedTournamentIdx) {
        while (true) {
            delay(Random.nextLong(2000, 4500))
            val killer = if (Random.nextBoolean()) "aabasahofal" else dummyGamertags.random()
            var victim = dummyGamertags.random()
            while (victim == killer) {
                victim = dummyGamertags.random()
            }
            val weapon = weaponNames.random()
            
            val log = if (killer == "aabasahofal") {
                "💥 PRO KILL: aabasahofal eliminated $victim using $weapon"
            } else {
                "⚡ $killer eliminated $victim using $weapon"
            }
            
            killFeeds.add(0, log)
            if (killFeeds.size > 8) {
                killFeeds.removeLast()
            }
        }
    }

    val activeTournament = tournaments.getOrNull(selectedTournamentIdx)

    // Generate dynamic roster standings based on coin-backed points to make it fully automatic and reactive
    val standingsList = remember(selectedTournamentIdx, user) {
        val selfTag = user?.name ?: "MRBATTLEZONE"
        val userCoins = user?.coins ?: 10.0
        val userPoints = (userCoins * 5.0).toInt() // User points proportional to their coins balance

        val rawList = mutableListOf(
            StandingsPlayer(1, "viper_slayer_9", 14, 140, false),
            StandingsPlayer(1, selfTag, (userCoins / 2).toInt().coerceAtLeast(1), userPoints, true, true),
            StandingsPlayer(1, "hydra_dynamo", 9, 120, true),
            StandingsPlayer(1, "soul_mamee", 8, 90, false),
            StandingsPlayer(1, "scout_op", 6, 75, true),
            StandingsPlayer(1, "clutchgod_yt", 5, 60, false),
            StandingsPlayer(1, "kronten_baba", 4, 40, false),
            StandingsPlayer(1, "shun_gaming", 2, 25, false)
        )
        
        // Seed exactly 100 players total for high-fidelity esports environment
        val prefixes = listOf("hyper", "apex", "deadly", "silent", "omega", "rogue", "phoenix", "phantom", "cypher", "vortex", "dark", "mystic", "toxic", "neon", "retro")
        val suffixes = listOf("beast", "ninja", "titan", "hunter", "reaper", "assassin", "knight", "gladiator", "demon", "storm", "strike", "wolf", "cobra", "spectre", "slayer")
        
        val random = Random(selectedTournamentIdx + 42) // Stable seed based on selected index to prevent visual jitter on recomposition
        for (i in rawList.size until 100) {
            val name = "${prefixes.random(random)}_${suffixes.random(random)}_${random.nextInt(10, 999)}"
            val p = random.nextInt(5, 13) * 10 // Realistic multi-digit points
            val k = (p / 10).coerceAtLeast(0) + random.nextInt(0, 3)
            val isAlive = random.nextBoolean()
            rawList.add(
                StandingsPlayer(
                    rank = 1,
                    gamerTag = name,
                    kills = k,
                    points = p,
                    isAlive = isAlive,
                    isSelf = false
                )
            )
        }
        
        // Dynamic automatic sorting descending - the more coins, the higher the rank
        rawList.sortByDescending { it.points }
        rawList.mapIndexed { index, player ->
            player.copy(rank = index + 1)
        }
    }

    val isIndianRoyal = MaterialTheme.colorScheme.primary == Color(0xFFFF9933)
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(if (isIndianRoyal) Color.Transparent else MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(start = 16.dp, end = 16.dp, top = 16.dp)
        ) {
            // 1. STYLISH LIVE CHAMPIONS PODIUM - FIXED / NOT SCROLLING
            ChampionshipPodiumWidget(
                players = standingsList,
                userAvatarUrl = user?.avatarUrl
            )

            Spacer(modifier = Modifier.height(14.dp))

            // 2. Standings Table Header - FIXED / NOT SCROLLING
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Leaderboard,
                    contentDescription = "Leaderboard stats icon",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "CHAMPIONSHIP STANDINGS",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    ),
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // 3. Standings Columns Header Row - FIXED / NOT SCROLLING
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.08f),
                        RoundedCornerShape(6.dp)
                    )
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = "Rk", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, modifier = Modifier.width(28.dp))
                Text(text = "In-Game Name", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, modifier = Modifier.weight(1f))
                Text(text = "Kills", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, modifier = Modifier.width(44.dp), textAlign = TextAlign.Center)
                Text(text = "MBZ Coin", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, modifier = Modifier.width(68.dp), textAlign = TextAlign.Center)
                Text(text = "Status", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, modifier = Modifier.width(56.dp), textAlign = TextAlign.End)
            }

            Spacer(modifier = Modifier.height(8.dp))

            // 4. Standings List rows (Rank 4 to 100) - ONLY THIS PORTION SCROLLS
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(bottom = 100.dp), // Space to scroll past bottom navigation
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (isLoading) {
                    items(10) {
                        LeaderboardRowSkeletonItem()
                    }
                } else {
                    val scrollableStandings = standingsList.filter { it.rank >= 4 }
                    items(scrollableStandings) { player ->
                        StandingsRow(player = player)
                    }
                }
            }
        }
    }
}

@Composable
fun StandingsRow(player: StandingsPlayer) {
    val highlightColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
    Card(
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (player.isSelf) highlightColor else MaterialTheme.colorScheme.surface
        ),
        modifier = Modifier
            .fillMaxWidth()
            .border(
                1.dp,
                if (player.isSelf) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.15f),
                RoundedCornerShape(8.dp)
            )
            .testTag("standings_player_${player.gamerTag}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Rank
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.width(28.dp)
            ) {
                // Gold, Silver, Bronze representation for top 3
                when (player.rank) {
                    1 -> Icon(
                        imageVector = Icons.Default.EmojiEvents,
                        contentDescription = "Gold cup",
                        tint = Color(0xFFD4AF37),
                        modifier = Modifier.size(16.dp)
                    )
                    2 -> Icon(
                        imageVector = Icons.Default.EmojiEvents,
                        contentDescription = "Silver cup",
                        tint = Color(0xFFC0C0C0),
                        modifier = Modifier.size(16.dp)
                    )
                    3 -> Icon(
                        imageVector = Icons.Default.EmojiEvents,
                        contentDescription = "Bronze cup",
                        tint = Color(0xFFCD7F32),
                        modifier = Modifier.size(16.dp)
                    )
                    else -> Text(
                        text = "${player.rank}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                    )
                }
            }

            // Gamer ID Tag
            Text(
                text = if (player.isSelf) "${player.gamerTag} (YOU)" else player.gamerTag,
                fontSize = 13.sp,
                fontWeight = if (player.isSelf) FontWeight.Black else FontWeight.Bold,
                color = if (player.isSelf) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.weight(1f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            // Kills
            Text(
                text = "${player.kills}",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.width(44.dp),
                textAlign = TextAlign.Center
            )

            // MBZ Coin Value
            Text(
                text = "${player.points}",
                fontSize = 13.sp,
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.width(68.dp),
                textAlign = TextAlign.Center
            )

            // Status label
            Surface(
                color = if (player.isAlive) Color(0xFFE8F5E9) else Color(0xFFFFEBEE),
                contentColor = if (player.isAlive) Color(0xFF2E7D32) else Color(0xFFC62828),
                shape = RoundedCornerShape(4.dp),
                modifier = Modifier.width(56.dp)
            ) {
                Text(
                    text = if (player.isAlive) "ALIVE" else "ELIM",
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Black,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(vertical = 3.dp)
                )
            }
        }
    }
}

@Composable
fun CupAvatarFrame(
    imageUrl: String,
    rank: Int,
    frameSize: Dp
) {
    val frameColor = when (rank) {
        1 -> Color(0xFFFFD700) // Gold
        2 -> Color(0xFFC0C0C0) // Silver
        else -> Color(0xFFCD7F32) // Bronze
    }
    
    val badgeText = when (rank) {
        1 -> "1st"
        2 -> "2nd"
        else -> "3rd"
    }

    // Outer container
    Box(
        modifier = Modifier
            .size(frameSize)
            .padding(4.dp),
        contentAlignment = Alignment.Center
    ) {
        // Draw the Trophy Cup behind/around the Profile picture!
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = this.size.width
            val h = this.size.height
            
            // Draw Cup Bowl (Trophy shape)
            // Left handle
            drawArc(
                color = frameColor,
                startAngle = 120f,
                sweepAngle = 120f,
                useCenter = false,
                topLeft = Offset(w * 0.1f, h * 0.22f),
                size = Size(w * 0.25f, h * 0.4f),
                style = Stroke(width = 4f)
            )
            // Right handle
            drawArc(
                color = frameColor,
                startAngle = 300f,
                sweepAngle = 120f,
                useCenter = false,
                topLeft = Offset(w * 0.65f, h * 0.22f),
                size = Size(w * 0.25f, h * 0.4f),
                style = Stroke(width = 4f)
            )
            
            // Stem (Sidha wala Patti) Connecting perfectly with the base (elongated stem)
            drawRect(
                color = frameColor,
                topLeft = Offset(w * 0.45f, h * 0.46f),
                size = Size(w * 0.1f, h * 0.26f)
            )

            // Pedestal base (Leta hua Patti - larger, prominent, thicker and at the bottom)
            drawRoundRect(
                color = frameColor,
                topLeft = Offset(w * 0.22f, h * 0.72f),
                size = Size(w * 0.56f, h * 0.20f),
                cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
            )
        }
        
        // Circular profile DP in the upper-center belly of the cup
        Box(
            modifier = Modifier
                .fillMaxSize(0.58f)
                .offset(y = (-10).dp)
                .clip(CircleShape)
                .border(2.dp, frameColor, CircleShape)
                .background(MaterialTheme.colorScheme.surfaceVariant)
        ) {
            AsyncImage(
                model = imageUrl,
                contentDescription = "Avatar rank $rank",
                contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
                error = androidx.compose.ui.graphics.vector.rememberVectorPainter(Icons.Default.Person)
            )
        }

        // Beautiful shortcut rank badge written directly on the bottom pedestal (leta hua patti)
        val fontSize = if (rank == 1) 12.sp else 10.sp
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth(0.56f) // Matches the width of the drawn pedestal base (w * 0.56f)
                .padding(bottom = frameSize * 0.08f) // Aligns with the 8% bottom gap of the pedestal base
                .height(frameSize * 0.20f), // Matches the 20% height of the drawn pedestal base
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = badgeText,
                color = Color.Black,
                fontSize = fontSize,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun ChampionshipPodiumWidget(
    players: List<StandingsPlayer>,
    userAvatarUrl: String?
) {
    val rank1Player = players.firstOrNull { it.rank == 1 }
    val rank2Player = players.firstOrNull { it.rank == 2 }
    val rank3Player = players.firstOrNull { it.rank == 3 }

    val avatar1 = "https://i.postimg.cc/kXy78p1s/avatar-1.png"
    val avatar2 = userAvatarUrl?.ifBlank { "https://i.postimg.cc/Jz4Px4Xn/Picsart-26-05-31-10-16-19-144.png" } ?: "https://i.postimg.cc/Jz4Px4Xn/Picsart-26-05-31-10-16-19-144.png"
    val avatar3 = "https://i.postimg.cc/mD0YfCBy/avatar-3.png"

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(
                1.dp,
                Brush.verticalGradient(
                    listOf(
                        Color(0xFFFFD700).copy(alpha = 0.4f),
                        Color.Transparent
                    )
                ),
                RoundedCornerShape(16.dp)
            ),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF161226))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.Bottom
            ) {
                // --- 2nd PLACE (LEFT) ---
                if (rank2Player != null) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.weight(1f)
                    ) {
                        CupAvatarFrame(
                            imageUrl = avatar2,
                            rank = 2,
                            frameSize = 80.dp
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = rank2Player.gamerTag,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${rank2Player.points} MBZ",
                            fontSize = 11.sp,
                            color = Color(0xFFC0C0C0),
                            fontWeight = FontWeight.Black
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "${rank2Player.kills} Kills",
                            fontSize = 10.sp,
                            color = Color.White.copy(alpha = 0.5f),
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }

                // --- 1st PLACE (MIDDLE - BIGGER!) ---
                if (rank1Player != null) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.weight(1.2f)
                    ) {
                        CupAvatarFrame(
                            imageUrl = avatar1,
                            rank = 1,
                            frameSize = 110.dp
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = rank1Player.gamerTag,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Black,
                            color = Color(0xFFFFD700),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${rank1Player.points} MBZ",
                            fontSize = 12.sp,
                            color = Color(0xFFFFD700),
                            fontWeight = FontWeight.Black
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "${rank1Player.kills} Kills",
                            fontSize = 10.sp,
                            color = Color(0xFFFFD700).copy(alpha = 0.7f),
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                }

                // --- 3rd PLACE (RIGHT) ---
                if (rank3Player != null) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.weight(1f)
                    ) {
                        CupAvatarFrame(
                            imageUrl = avatar3,
                            rank = 3,
                            frameSize = 75.dp
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = rank3Player.gamerTag,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${rank3Player.points} MBZ",
                            fontSize = 11.sp,
                            color = Color(0xFFCD7F32),
                            fontWeight = FontWeight.Black
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "${rank3Player.kills} Kills",
                            fontSize = 10.sp,
                            color = Color.White.copy(alpha = 0.5f),
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }
            }
        }
    }
}
