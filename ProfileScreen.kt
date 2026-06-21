package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.viewmodel.MainViewModel

@Composable
fun ProfileScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val user by viewModel.userState.collectAsState()
    val selectedLanguage by viewModel.selectedLanguage.collectAsState()

    var userNameInput by remember { mutableStateOf("") }
    var gamerTagInput by remember { mutableStateOf("") }
    var editStatusMsg by remember { mutableStateOf<String?>(null) }
    var showEditUsernameDialog by remember { mutableStateOf(false) }
    var showThemePopup by remember { mutableStateOf(false) }
    var showLanguagePopup by remember { mutableStateOf(false) }
    var appUsernameInput by remember { mutableStateOf("") }

    var showAvatarPicker by remember { mutableStateOf(false) }
    var selectPremiumTab by remember { mutableStateOf(false) }

    val standardAvatars = remember {
        listOf(
            "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?auto=format&fit=crop&w=150&q=80",
            "https://images.unsplash.com/photo-1494790108377-be9c29b29330?auto=format&fit=crop&w=150&q=80",
            "https://images.unsplash.com/photo-1570295999919-56ceb5ecca61?auto=format&fit=crop&w=150&q=80",
            "https://images.unsplash.com/photo-1580489944761-15a19d654956?auto=format&fit=crop&w=150&q=80",
            "https://images.unsplash.com/photo-1628157582853-a796fa650a6a?auto=format&fit=crop&w=150&q=80",
            "https://images.unsplash.com/photo-1544005313-94ddf0286df2?auto=format&fit=crop&w=150&q=80"
        )
    }

    val premiumAvatars = remember {
        listOf(
            "https://images.unsplash.com/photo-1618005182384-a83a8bd57fbe?auto=format&fit=crop&w=150&q=80",
            "https://images.unsplash.com/photo-1542751371-adc38448a05e?auto=format&fit=crop&w=150&q=80",
            "https://images.unsplash.com/photo-1550745165-9bc0b252726f?auto=format&fit=crop&w=150&q=80",
            "https://images.unsplash.com/photo-1563089145-599997674d42?auto=format&fit=crop&w=150&q=80",
            "https://images.unsplash.com/photo-1579783902614-a3fb3927b6a5?auto=format&fit=crop&w=150&q=80",
            "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?auto=format&fit=crop&w=150&q=80"
        )
    }

    // Synchronize inputs when user state loads
    LaunchedEffect(user) {
        user?.let {
            userNameInput = it.name
            gamerTagInput = it.gamerTag
        }
    }

    val isIndianRoyal = MaterialTheme.colorScheme.primary == Color(0xFFFF9933)
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(if (isIndianRoyal) Color.Transparent else MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Gamer ID details header card
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        1.dp,
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.2f),
                        RoundedCornerShape(16.dp)
                    )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Editable Avatar DP Container
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                            .border(
                                width = 2.dp,
                                brush = Brush.linearGradient(
                                    colors = listOf(
                                        MaterialTheme.colorScheme.primary,
                                        MaterialTheme.colorScheme.secondary
                                    )
                                ),
                                shape = CircleShape
                            )
                            .clickable {
                                showAvatarPicker = !showAvatarPicker
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        coil.compose.AsyncImage(
                            model = user?.avatarUrl ?: "https://i.postimg.cc/Jz4Px4Xn/Picsart-26-05-31-10-16-19-144.png",
                            contentDescription = "User profile picture",
                            contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        
                        // Edit pencil logo overlay at bottom of DP
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color.Black.copy(alpha = 0.25f)),
                            contentAlignment = Alignment.BottomCenter
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Color.Black.copy(alpha = 0.45f))
                                    .padding(vertical = 2f.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Edit,
                                    contentDescription = "Edit Profile Picture",
                                    tint = Color.White,
                                    modifier = Modifier.size(11.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.width(14.dp))

                    Column {
                        Text(
                            text = user?.name ?: "MRBATTLEZONE",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black)
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "UID: ${user?.gamerTag ?: "aabasahofal"}",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                color = Color(0xFFFFCC00),
                                contentColor = Color.Black,
                                shape = RoundedCornerShape(4.dp)
                            ) {
                                Text(
                                    text = "Lvl ${user?.level ?: 15}",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Black,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Grandmaster League",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFFFD700)
                              )
                        }
                    }
                }
            }
        }

        // 1.5 Sliding DP Selector Module right beneath the profile card
        item {
            androidx.compose.animation.AnimatedVisibility(
                visible = showAvatarPicker,
                enter = androidx.compose.animation.expandVertically() + androidx.compose.animation.fadeIn(),
                exit = androidx.compose.animation.shrinkVertically() + androidx.compose.animation.fadeOut()
            ) {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            1.5.dp,
                            Brush.linearGradient(
                                colors = listOf(
                                    Color(0xFFFF9933), // Kesari Saffron
                                    Color(0xFFFFD700)  // Golden Rim
                                )
                            ),
                            RoundedCornerShape(16.dp)
                        )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp)
                    ) {
                        // Header Title row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "SELECT YOUR PICTURE",
                                fontWeight = FontWeight.Black,
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.primary,
                                letterSpacing = 0.5.sp
                            )

                            // Type Switch buttons on Right (Standard vs Premium)
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Button(
                                    onClick = { selectPremiumTab = false },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (!selectPremiumTab) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant
                                    ),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                    shape = RoundedCornerShape(6.dp),
                                    modifier = Modifier.height(26.dp)
                                ) {
                                    Text(
                                        text = "Standard",
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (!selectPremiumTab) Color.Black else MaterialTheme.colorScheme.onSurface
                                    )
                                }

                                Button(
                                    onClick = { selectPremiumTab = true },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (selectPremiumTab) Color(0xFFFFD700) else MaterialTheme.colorScheme.surfaceVariant,
                                        contentColor = if (selectPremiumTab) Color.Black else MaterialTheme.colorScheme.onSurface
                                    ),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                    shape = RoundedCornerShape(6.dp),
                                    modifier = Modifier.height(26.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Star,
                                            contentDescription = null,
                                            modifier = Modifier.size(9.dp),
                                            tint = if (selectPremiumTab) Color.Black else Color(0xFFFFD700)
                                        )
                                        Text("Premium", fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Rendering standard/premium grids
                        val avatarList = if (selectPremiumTab) premiumAvatars else standardAvatars
                        val isUnlocked = true // Seamlessly unlocked for ultimate royal experience!

                        Column(
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            val chunkedAvatars = avatarList.chunked(4)
                            chunkedAvatars.forEach { rowList ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceAround
                                ) {
                                    rowList.forEach { avUrl ->
                                        val isSelected = user?.avatarUrl == avUrl
                                        
                                        Box(
                                            modifier = Modifier
                                                .size(62.dp)
                                                .clip(CircleShape)
                                                .border(
                                                    width = if (isSelected) 2.5.dp else 1.dp,
                                                    brush = if (isSelected) {
                                                        Brush.linearGradient(colors = listOf(Color(0xFFFF9933), Color(0xFFFFD700)))
                                                    } else {
                                                        Brush.linearGradient(colors = listOf(Color.White.copy(alpha = 0.1f), Color.White.copy(alpha = 0.1f)))
                                                    },
                                                    shape = CircleShape
                                                )
                                                .clickable {
                                                    if (selectPremiumTab && !isUnlocked) {
                                                        editStatusMsg = "🔒 Premium Avatar is locked! Enable the 'Admin Bypass' option to test unlocking it."
                                                    } else {
                                                        viewModel.updateUserAvatar(avUrl)
                                                        editStatusMsg = "Profile avatar loaded successfully! 🏆"
                                                    }
                                                },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            coil.compose.AsyncImage(
                                                model = avUrl,
                                                contentDescription = "Avatar Item",
                                                contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                                                modifier = Modifier.fillMaxSize()
                                            )
                                            
                                            // Lock indicator overlay
                                            if (selectPremiumTab && !isUnlocked) {
                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxSize()
                                                        .background(Color.Black.copy(alpha = 0.45f)),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.Lock,
                                                        contentDescription = "Locked Pic",
                                                        tint = Color.White,
                                                        modifier = Modifier.size(14.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                    // Fill trailing padding spaces
                                    if (rowList.size < 4) {
                                        repeat(4 - rowList.size) {
                                            Spacer(modifier = Modifier.size(62.dp))
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        
                        TextButton(
                            onClick = { showAvatarPicker = false },
                            modifier = Modifier.align(Alignment.End)
                        ) {
                            Text("ACCEPT & CLOSE / स्वीकार करें", fontSize = 11.sp, fontWeight = FontWeight.Black, color = Color(0xFFFFD700))
                        }
                    }
                }
            }
        }

        // 2. Edit Profile fields
        item {
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        0.5.dp,
                        MaterialTheme.colorScheme.outline.copy(alpha = 0.2f),
                        RoundedCornerShape(12.dp)
                    )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "YOUR GAME DETAIL",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.primary
                    )

                    OutlinedTextField(
                        value = userNameInput,
                        onValueChange = { userNameInput = it },
                        label = { Text("YOUR NAME IN GAME") },
                        placeholder = { Text("e.g. MR BATTLEZONE") },
                        singleLine = true,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("profile_username_input")
                    )

                    OutlinedTextField(
                        value = gamerTagInput,
                        onValueChange = { gamerTagInput = it },
                        label = { Text("YOUR GAME UID") },
                        placeholder = { Text("e.g. aabasahofal") },
                        singleLine = true,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("profile_gamertag_input")
                    )

                    Button(
                        onClick = {
                            if (userNameInput.trim().isNotEmpty() && gamerTagInput.trim().isNotEmpty()) {
                                viewModel.updateUser(gamerTagInput.trim(), userNameInput.trim())
                                editStatusMsg = "Gamer profile successfully synchronized in database! 🏆"
                            } else {
                                editStatusMsg = "Fields cannot be empty!"
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary
                        ),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                            .testTag("save_profile_button")
                    ) {
                        Icon(imageVector = Icons.Default.Save, contentDescription = "Save icon")
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = "SAVE CHANGES", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // 3. Three Stats Cards Row
        item {
            val registeredIds by viewModel.registeredIdsState.collectAsState()
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // MATCHES Card
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .border(
                            1.dp,
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.25f),
                            RoundedCornerShape(16.dp)
                        )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp, horizontal = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "${registeredIds.size}",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Black,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "MATCHES",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                        )
                    }
                }

                // WINS Card
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .border(
                            1.dp,
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.25f),
                            RoundedCornerShape(16.dp)
                        )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp, horizontal = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(MaterialTheme.colorScheme.primary)
                                .padding(horizontal = 10.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "${user?.wins ?: 12}",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Black,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "WINS",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                        )
                    }
                }

                // EARNED Card
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .border(
                            1.dp,
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.25f),
                            RoundedCornerShape(16.dp)
                        )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp, horizontal = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(16.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFFFFD700)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "M",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Black,
                                    color = Color.Black
                                )
                            }
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = String.format("%.2f", user?.coins ?: 10.0),
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Black,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "EARNED",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                        )
                    }
                }
            }
        }

        // 4. Apply Promo Coupon Card
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.06f)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        1.2.dp,
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.35f),
                        RoundedCornerShape(16.dp)
                    )
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "APPLY PROMO COUPON",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.primary,
                        letterSpacing = 1.sp
                    )

                    var couponCodeInput by remember { mutableStateOf("") }
                    var showCouponDialog by remember { mutableStateOf(false) }
                    var couponDialogMsg by remember { mutableStateOf("") }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = couponCodeInput,
                            onValueChange = { couponCodeInput = it },
                            placeholder = {
                                Text(
                                    text = "ENTER COUPON CODE",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.35f)
                                )
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(24.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                unfocusedBorderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.35f),
                                focusedContainerColor = Color.Transparent,
                                unfocusedContainerColor = Color.Transparent
                            ),
                            textStyle = LocalTextStyle.current.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                        )

                        Button(
                            onClick = {
                                val sanitized = couponCodeInput.trim().uppercase()
                                if (sanitized.isEmpty()) {
                                    couponDialogMsg = "Please enter a coupon code! Try codes: WARRIOR10 or BATTLEZONE 🎁"
                                    showCouponDialog = true
                                } else {
                                    val reward = when (sanitized) {
                                        "WARRIOR10" -> 10.0
                                        "BATTLEZONE" -> 25.0
                                        "FREE50" -> 50.0
                                        else -> 0.0
                                    }

                                    if (reward > 0.0) {
                                        viewModel.depositCoins(reward, "Coupons ($sanitized)")
                                        couponDialogMsg = "Success! Coupon '$sanitized' applied successfully. You received $reward MBZ Coins in your wallet! 🎁"
                                        couponCodeInput = ""
                                    } else {
                                        couponDialogMsg = "Invalid Coupon Code! Try codes like WARRIOR10, BATTLEZONE, or FREE50."
                                    }
                                    showCouponDialog = true
                                }
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary
                            ),
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            modifier = Modifier.height(42.dp)
                        ) {
                            Text(
                                text = "Apply",
                                fontWeight = FontWeight.Black,
                                fontSize = 13.sp,
                                color = Color.White
                            )
                        }
                    }

                    if (showCouponDialog) {
                        AlertDialog(
                            onDismissRequest = { showCouponDialog = false },
                            confirmButton = {
                                TextButton(onClick = { showCouponDialog = false }) {
                                    Text("Awesome")
                                }
                            },
                            title = { Text("Coupon Reward System", fontWeight = FontWeight.Bold) },
                            text = { Text(couponDialogMsg) },
                            containerColor = MaterialTheme.colorScheme.surface,
                            shape = RoundedCornerShape(16.dp)
                        )
                    }
                }
            }
        }

        // 5. Esports Interactive Options Card
        item {
            var activeDialog by remember { mutableStateOf<String?>(null) }
            val tournaments by viewModel.tournamentsState.collectAsState()
            val registeredIds by viewModel.registeredIdsState.collectAsState()
            val registeredTournaments = tournaments.filter { it.id in registeredIds }

            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        1.dp,
                        MaterialTheme.colorScheme.outline.copy(alpha = 0.2f),
                        RoundedCornerShape(16.dp)
                    )
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    // Match History
                    ProfileListItem(
                        icon = Icons.Default.History,
                        title = "Match History",
                        onClick = { activeDialog = "history" }
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.15f))

                    // App Tutorials
                    ProfileListItem(
                        icon = Icons.Default.LiveTv,
                        title = "App Tutorials",
                        onClick = { activeDialog = "tutorials" }
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.15f))

                    // Refer & Earn
                    ProfileListItem(
                        icon = Icons.Default.CardMembership,
                        title = "Refer & Earn",
                        onClick = { activeDialog = "refer" }
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.15f))

                    // Settings
                    ProfileListItem(
                        icon = Icons.Default.Settings,
                        title = "Settings",
                        onClick = { activeDialog = "settings" }
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.15f))

                    // Help & Support
                    ProfileListItem(
                        icon = Icons.Default.Headset,
                        title = "Help & Support",
                        onClick = { activeDialog = "support" }
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.15f))

                    // Rules & Policies
                    ProfileListItem(
                        icon = Icons.Default.Security,
                        title = "Rules & Policies",
                        onClick = { activeDialog = "rules" }
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.15f))

                    // Secure Logout
                    ProfileListItem(
                        icon = Icons.Default.ExitToApp,
                        title = "Secure Logout",
                        onClick = { activeDialog = "logout" },
                        showChevron = false,
                        isLogout = true,
                        iconColor = Color(0xFFFF1E27), // Crimson color for warning/logout action
                        textColor = Color(0xFFFF1E27)
                    )
                }
            }

            // Interactive Dialogs for each list option
            when (activeDialog) {
                "history" -> {
                    Dialog(
                        onDismissRequest = { activeDialog = null },
                        properties = DialogProperties(
                            usePlatformDefaultWidth = false,
                            dismissOnBackPress = true,
                            dismissOnClickOutside = true
                        )
                    ) {
                        Surface(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(MaterialTheme.colorScheme.background),
                            color = MaterialTheme.colorScheme.background
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(20.dp)
                            ) {
                                // HEADER
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(bottom = 16.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Default.History,
                                            contentDescription = "History logo",
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(26.dp)
                                        )
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Column {
                                            Text(
                                                text = "MATCH HISTORY / इतिहास",
                                                fontWeight = FontWeight.Black,
                                                fontSize = 18.sp,
                                                color = MaterialTheme.colorScheme.primary,
                                                letterSpacing = 0.5.sp
                                            )
                                            Text(
                                                text = "Your joined battle arenas and results",
                                                fontSize = 11.sp,
                                                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                                            )
                                        }
                                    }
                                    IconButton(
                                        onClick = { activeDialog = null },
                                        modifier = Modifier
                                            .size(36.dp)
                                            .background(
                                                MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                                                CircleShape
                                            )
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Close,
                                            contentDescription = "Close dialog",
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }

                                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.15f))
                                Spacer(modifier = Modifier.height(14.dp))

                                if (registeredTournaments.isEmpty()) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .weight(1f),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(8.dp),
                                            modifier = Modifier.padding(24.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.SportsEsports,
                                                contentDescription = "No match icon",
                                                tint = Color.Gray.copy(alpha = 0.4f),
                                                modifier = Modifier.size(64.dp)
                                            )
                                            Text(
                                                text = "No Arenas Joined Yet",
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 16.sp,
                                                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
                                            )
                                            Text(
                                                text = "You haven't registered in any battle tournaments yet. Tap the 'Matches' tab on the home dashboard to find exciting showdowns!",
                                                textAlign = TextAlign.Center,
                                                fontSize = 12.sp,
                                                color = Color.Gray
                                            )
                                        }
                                    }
                                } else {
                                    Column(
                                        verticalArrangement = Arrangement.spacedBy(14.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxWidth()
                                            .verticalScroll(rememberScrollState())
                                    ) {
                                        Text(
                                            text = "You are registered in ${registeredTournaments.size} battle arena tournaments:",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp,
                                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
                                        )

                                        registeredTournaments.forEach { match ->
                                            val isCompleted = match.status.equals("Completed", ignoreCase = true) || match.status.equals("Result", ignoreCase = true)
                                            Card(
                                                shape = RoundedCornerShape(14.dp),
                                                colors = CardDefaults.cardColors(
                                                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                                                ),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .border(
                                                        1.dp,
                                                        if (isCompleted) Color(0xFF4CAF50).copy(alpha = 0.3f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.15f),
                                                        RoundedCornerShape(14.dp)
                                                    )
                                            ) {
                                                Column(
                                                    modifier = Modifier.padding(14.dp),
                                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                                ) {
                                                    Row(
                                                        horizontalArrangement = Arrangement.SpaceBetween,
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        modifier = Modifier.fillMaxWidth()
                                                    ) {
                                                        Column {
                                                            Text(
                                                                text = match.gameName,
                                                                fontSize = 9.sp,
                                                                fontWeight = FontWeight.Black,
                                                                color = MaterialTheme.colorScheme.primary,
                                                                letterSpacing = 0.5.sp
                                                            )
                                                            Spacer(modifier = Modifier.height(2.dp))
                                                            Text(
                                                                text = "MATCH ID: #${match.id}",
                                                                fontSize = 10.sp,
                                                                fontWeight = FontWeight.Black,
                                                                color = MaterialTheme.colorScheme.secondary
                                                            )
                                                        }

                                                        Surface(
                                                            color = if (isCompleted) Color(0xFF4CAF50) else MaterialTheme.colorScheme.primary,
                                                            shape = RoundedCornerShape(4.dp)
                                                        ) {
                                                            Text(
                                                                text = if (isCompleted) "COMPLETED" else "JOINED",
                                                                fontSize = 8.5.sp,
                                                                color = Color.White,
                                                                fontWeight = FontWeight.Black,
                                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                            )
                                                        }
                                                    }

                                                    Text(
                                                        text = match.title,
                                                        fontSize = 13.sp,
                                                        fontWeight = FontWeight.ExtraBold,
                                                        color = MaterialTheme.colorScheme.onSurface
                                                    )

                                                    Row(
                                                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Row(
                                                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                                                            verticalAlignment = Alignment.CenterVertically
                                                        ) {
                                                            Icon(
                                                                imageVector = Icons.Default.CalendarToday,
                                                                contentDescription = "schedule",
                                                                tint = Color.Gray,
                                                                modifier = Modifier.size(11.dp)
                                                            )
                                                            Text(
                                                                text = match.dateTime,
                                                                fontSize = 10.sp,
                                                                color = Color.Gray
                                                            )
                                                        }

                                                        if (match.box1Text.isNotBlank()) {
                                                            Row(
                                                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                                                verticalAlignment = Alignment.CenterVertically
                                                            ) {
                                                                Icon(
                                                                    imageVector = Icons.Default.Map,
                                                                    contentDescription = "map",
                                                                    tint = Color.Gray,
                                                                    modifier = Modifier.size(11.dp)
                                                                )
                                                                Text(
                                                                    text = match.box1Text,
                                                                    fontSize = 10.sp,
                                                                    color = Color.Gray
                                                                )
                                                            }
                                                        }
                                                    }

                                                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.1f))

                                                    // Admin result block context
                                                    if (isCompleted) {
                                                        Column(
                                                            modifier = Modifier
                                                                .fillMaxWidth()
                                                                .background(
                                                                    Color(0xFF4CAF50).copy(alpha = 0.08f),
                                                                    RoundedCornerShape(8.dp)
                                                                )
                                                                .border(
                                                                    0.5.dp,
                                                                    Color(0xFF4CAF50).copy(alpha = 0.25f),
                                                                    RoundedCornerShape(8.dp)
                                                                )
                                                                .padding(10.dp),
                                                            verticalArrangement = Arrangement.spacedBy(4.dp)
                                                        ) {
                                                            Row(
                                                                verticalAlignment = Alignment.CenterVertically,
                                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                                            ) {
                                                                Icon(
                                                                    imageVector = Icons.Default.EmojiEvents,
                                                                    contentDescription = "Trophy icon",
                                                                    tint = Color(0xFFFFD700),
                                                                    modifier = Modifier.size(14.dp)
                                                                )
                                                                Text(
                                                                    text = "OFFICIAL MATCH RESULTS DECLARED",
                                                                    fontWeight = FontWeight.ExtraBold,
                                                                    fontSize = 9.5.sp,
                                                                    color = Color(0xFF388E3C)
                                                                )
                                                            }
                                                            Spacer(modifier = Modifier.height(2.dp))
                                                            Text(
                                                                text = "🏆 CHAMPION: ${user?.name ?: "MRBATTLEZONE"}",
                                                                fontWeight = FontWeight.Bold,
                                                                fontSize = 11.sp,
                                                                color = MaterialTheme.colorScheme.onSurface
                                                            )
                                                            Text(
                                                                text = "🥇 1ST RUNNER UP: TEAM SOUL VAPOR",
                                                                fontWeight = FontWeight.Bold,
                                                                fontSize = 10.sp,
                                                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                                                            )
                                                            Text(
                                                                text = "💰 Prize Pool Distributed: ${match.prizePool} MBZ",
                                                                fontSize = 10.sp,
                                                                fontWeight = FontWeight.Bold,
                                                                color = MaterialTheme.colorScheme.primary
                                                            )
                                                        }
                                                    } else {
                                                        Row(
                                                            verticalAlignment = Alignment.CenterVertically,
                                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                            modifier = Modifier
                                                                .fillMaxWidth()
                                                                .padding(vertical = 4.dp)
                                                        ) {
                                                            Icon(
                                                                imageVector = Icons.Default.HourglassEmpty,
                                                                contentDescription = "pending result status",
                                                                tint = MaterialTheme.colorScheme.secondary,
                                                                modifier = Modifier.size(12.dp)
                                                            )
                                                            Text(
                                                                text = "Results: Awaiting Administrator Declaration ⏳",
                                                                fontSize = 10.5.sp,
                                                                fontWeight = FontWeight.Bold,
                                                                color = MaterialTheme.colorScheme.secondary
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(14.dp))
                                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.15f))

                                Button(
                                    onClick = { activeDialog = null },
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 12.dp)
                                ) {
                                    Text("CLOSE MATCH HISTORY")
                                }
                            }
                        }
                    }
                }

                "tutorials" -> {
                    AlertDialog(
                        onDismissRequest = { activeDialog = null },
                        confirmButton = {
                            TextButton(onClick = { activeDialog = null }) {
                                Text("Got It")
                            }
                        },
                        title = { Text("App Tutorials & Guide 🎮", fontWeight = FontWeight.Bold) },
                        text = {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("Follow these simple steps for tournament success:", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text("1. Browse matches under the 'Matches' tab.", fontSize = 12.sp)
                                Text("2. Register for a match with your exact game Username/GamerTag.", fontSize = 12.sp)
                                Text("3. Room details, password & map will load 15 minutes before showtime.", fontSize = 12.sp)
                                Text("4. Match stats are synchronized dynamically onto the live leaderboard.", fontSize = 12.sp)
                                Text("5. Claim 10 MBZ Coins directly for each battlefield elimination!", fontSize = 12.sp)
                            }
                        },
                        containerColor = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(16.dp)
                    )
                }

                "refer" -> {
                    var isCopied by remember { mutableStateOf(false) }
                    val referCode = user?.name ?: "MRBATTLEZONE"
                    AlertDialog(
                        onDismissRequest = { activeDialog = null },
                        confirmButton = {
                            TextButton(onClick = { activeDialog = null }) {
                                Text("Close")
                            }
                        },
                        title = { Text("Refer & Earn Premium 🎁", fontWeight = FontWeight.Bold) },
                        text = {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "Share with your esports squads and earn bonuses together!",
                                    textAlign = TextAlign.Center,
                                    fontSize = 12.sp
                                )

                                Card(
                                    colors = CardDefaults.cardColors(
                                        containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            isCopied = true
                                        }
                                        .border(
                                            1.dp,
                                            MaterialTheme.colorScheme.primary.copy(alpha = 0.4f),
                                            RoundedCornerShape(12.dp)
                                        ),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(text = "YOUR REFERRAL CODE", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = referCode,
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Black,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = if (isCopied) "Copied! 📋" else "Tap code to copy",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }

                                Text(
                                    text = "When your squad members register and play their first tournament match, both of you will receive 15.00 MBZ Coins!",
                                    fontSize = 11.sp,
                                    textAlign = TextAlign.Center,
                                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
                                )
                            }
                        },
                        containerColor = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(16.dp)
                    )
                }

                "settings" -> {
                    Dialog(
                        onDismissRequest = { activeDialog = null },
                        properties = DialogProperties(
                            usePlatformDefaultWidth = false,
                            dismissOnBackPress = true,
                            dismissOnClickOutside = true
                        )
                    ) {
                        Surface(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(MaterialTheme.colorScheme.background),
                            color = MaterialTheme.colorScheme.background
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(20.dp)
                            ) {
                                // 1. HEADER (Static Head - Always Visible)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(bottom = 16.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Default.Settings,
                                            contentDescription = "Settings logo",
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(26.dp)
                                        )
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Column {
                                            Text(
                                                text = "MrBattleZone Setting",
                                                fontWeight = FontWeight.Black,
                                                fontSize = 18.sp,
                                                color = MaterialTheme.colorScheme.primary,
                                                letterSpacing = 0.5.sp
                                            )
                                            Text(
                                                text = "Personalize your dynamic client interface style",
                                                fontSize = 11.sp,
                                                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                                            )
                                        }
                                    }
                                    IconButton(
                                        onClick = { activeDialog = null },
                                        modifier = Modifier.testTag("close_settings_btn")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Close,
                                            contentDescription = "Close settings screen",
                                            tint = MaterialTheme.colorScheme.onBackground
                                        )
                                    }
                                }

                                Divider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.15f), thickness = 1.dp)

                                // 2. MIDDLE AREA (Scrollable Theme Modules - Full Details!)
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxWidth()
                                        .padding(vertical = 16.dp),
                                    verticalArrangement = Arrangement.spacedBy(14.dp)
                                ) {
                                    val currentTheme = user?.currentTheme ?: "BattleRoyal"
                                    
                                    Text(
                                        text = viewModel.translate("CLIENT THEME SETTING"),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Bold
                                    )

                                    // The Theme Button Option as requested
                                    Card(
                                        shape = RoundedCornerShape(12.dp),
                                        colors = CardDefaults.cardColors(
                                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { showThemePopup = true }
                                            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f), RoundedCornerShape(12.dp))
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 16.dp, vertical = 20.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(
                                                    imageVector = Icons.Default.Palette,
                                                    contentDescription = "Theme Icon",
                                                    tint = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.size(24.dp)
                                                )
                                                Spacer(modifier = Modifier.width(12.dp))
                                                Text(
                                                    text = viewModel.translate("THEME"),
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 15.sp,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                            }

                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Text(
                                                    text = when(currentTheme) {
                                                        "Light" -> "LIGHT MODE"
                                                        "Dark" -> "INDIAN ROYAL MODE"
                                                        "BattleRoyal" -> "DARK MODE"
                                                        else -> "DARK MODE"
                                                    },
                                                    fontWeight = FontWeight.ExtraBold,
                                                    fontSize = 12.sp,
                                                    color = MaterialTheme.colorScheme.primary
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Icon(
                                                    imageVector = Icons.Default.ChevronRight,
                                                    contentDescription = "Select Theme",
                                                    tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                                                    modifier = Modifier.size(20.dp)
                                                )
                                            }
                                        }
                                    }

                                    // POP-UP matching exact mode options in detailed dialogue form
                                    if (showThemePopup) {
                                        Dialog(onDismissRequest = { showThemePopup = false }) {
                                            Card(
                                                shape = RoundedCornerShape(16.dp),
                                                colors = CardDefaults.cardColors(
                                                    containerColor = MaterialTheme.colorScheme.surface
                                                ),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(10.dp)
                                                    .border(1.2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
                                            ) {
                                                Column(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(16.dp),
                                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                                ) {
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.SpaceBetween,
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Text(
                                                            text = viewModel.translate("SELECT APP THEME"),
                                                            fontWeight = FontWeight.Black,
                                                            fontSize = 16.sp,
                                                            color = MaterialTheme.colorScheme.primary
                                                        )
                                                        IconButton(onClick = { showThemePopup = false }) {
                                                            Icon(Icons.Default.Close, contentDescription = "close", modifier = Modifier.size(18.dp))
                                                        }
                                                    }

                                                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.15f))

                                                    ThemeRowCard(
                                                        themeId = "Light",
                                                        title = "LIGHT MODE",
                                                        description = "Minimalist light contrasting layout.",
                                                        activeColor = Color(0xFF1E3A8A),
                                                        isActive = currentTheme == "Light",
                                                        onClick = {
                                                            viewModel.changeTheme("Light")
                                                            showThemePopup = false
                                                        }
                                                    )

                                                    ThemeRowCard(
                                                        themeId = "BattleRoyal",
                                                        title = "DARK MODE",
                                                        description = "Starting dark gaming void aesthetic.",
                                                        activeColor = Color(0xFFFFD700),
                                                        isActive = currentTheme == "BattleRoyal" || currentTheme != "Light" && currentTheme != "Dark",
                                                        onClick = {
                                                            viewModel.changeTheme("BattleRoyal")
                                                            showThemePopup = false
                                                        }
                                                    )

                                                    ThemeRowCard(
                                                        themeId = "Dark",
                                                        title = "INDIAN ROYAL MODE",
                                                        description = "Smoky glassy Tiranga styling.",
                                                        activeColor = Color(0xFFFF9933),
                                                        isActive = currentTheme == "Dark",
                                                        onClick = {
                                                            viewModel.changeTheme("Dark")
                                                            showThemePopup = false
                                                        }
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(10.dp))

                                    val currentLanguage = selectedLanguage ?: "English"

                                    Text(
                                        text = viewModel.translate("LANGUAGE"),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Bold
                                    )

                                    Card(
                                        shape = RoundedCornerShape(12.dp),
                                        colors = CardDefaults.cardColors(
                                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { showLanguagePopup = true }
                                            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f), RoundedCornerShape(12.dp))
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 16.dp, vertical = 20.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(
                                                    imageVector = Icons.Default.Language,
                                                    contentDescription = "Language Icon",
                                                    tint = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.size(24.dp)
                                                )
                                                Spacer(modifier = Modifier.width(12.dp))
                                                Text(
                                                    text = viewModel.translate("LANGUAGE"),
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 15.sp,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                            }

                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Text(
                                                    text = when(currentLanguage) {
                                                        "English" -> "ENGLISH"
                                                        "Hindi" -> "HINDI / हिंदी"
                                                        else -> "ENGLISH"
                                                    },
                                                    fontWeight = FontWeight.ExtraBold,
                                                    fontSize = 12.sp,
                                                    color = MaterialTheme.colorScheme.primary
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Icon(
                                                    imageVector = Icons.Default.ChevronRight,
                                                    contentDescription = "Select Language",
                                                    tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                                                    modifier = Modifier.size(20.dp)
                                                )
                                            }
                                        }
                                    }

                                    if (showLanguagePopup) {
                                        Dialog(onDismissRequest = { showLanguagePopup = false }) {
                                            Card(
                                                shape = RoundedCornerShape(16.dp),
                                                colors = CardDefaults.cardColors(
                                                    containerColor = MaterialTheme.colorScheme.surface
                                                ),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(10.dp)
                                                    .border(1.2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
                                            ) {
                                                Column(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(16.dp),
                                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                                ) {
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.SpaceBetween,
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Text(
                                                            text = viewModel.translate("SELECT LANGUAGE"),
                                                            fontWeight = FontWeight.Black,
                                                            fontSize = 16.sp,
                                                            color = MaterialTheme.colorScheme.primary
                                                        )
                                                        IconButton(onClick = { showLanguagePopup = false }) {
                                                            Icon(Icons.Default.Close, contentDescription = "close", modifier = Modifier.size(18.dp))
                                                        }
                                                    }

                                                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.15f))

                                                    ThemeRowCard(
                                                        themeId = "English",
                                                        title = "ENGLISH / अंग्रेजी",
                                                        description = "Standard English style.",
                                                        activeColor = Color(0xFF1E3A8A),
                                                        isActive = currentLanguage == "English",
                                                        onClick = {
                                                            viewModel.changeLanguage("English")
                                                            showLanguagePopup = false
                                                        }
                                                    )

                                                    ThemeRowCard(
                                                        themeId = "Hindi",
                                                        title = "HINDI / हिंदी",
                                                        description = "Hindi localized text elements.",
                                                        activeColor = Color(0xFFFF9933),
                                                        isActive = currentLanguage == "Hindi",
                                                        onClick = {
                                                            viewModel.changeLanguage("Hindi")
                                                            showLanguagePopup = false
                                                        }
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(18.dp))

                                    Text(
                                        text = "NOTIFICATION SYSTEM PREFERENCES",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Bold
                                    )

                                    val isNotifEnabled by viewModel.notificationsEnabled.collectAsState()
                                    val notifLauncher = rememberLauncherForActivityResult(
                                        contract = ActivityResultContracts.RequestPermission()
                                    ) { isGranted ->
                                        viewModel.setNotificationsEnabled(isGranted)
                                    }

                                    Spacer(modifier = Modifier.height(6.dp))

                                    Card(
                                        shape = RoundedCornerShape(12.dp),
                                        colors = CardDefaults.cardColors(
                                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.15f), RoundedCornerShape(12.dp))
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 16.dp, vertical = 14.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(
                                                modifier = Modifier.weight(1f),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Icon(
                                                    imageVector = if (isNotifEnabled) Icons.Default.NotificationsActive else Icons.Default.NotificationsOff,
                                                    contentDescription = "Notification Icon State",
                                                    tint = if (isNotifEnabled) MaterialTheme.colorScheme.primary else Color.Gray,
                                                    modifier = Modifier.size(24.dp)
                                                )
                                                Spacer(modifier = Modifier.width(12.dp))
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = "ALLOW NOTIFICATIONS / सूचनाएं",
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 14.sp,
                                                        color = MaterialTheme.colorScheme.onSurface
                                                    )
                                                    Text(
                                                        text = "Get real-time match credentials & result alerts",
                                                        fontSize = 10.5.sp,
                                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                                                    )
                                                }
                                            }

                                            Switch(
                                                checked = isNotifEnabled,
                                                onCheckedChange = { isChecked ->
                                                    if (isChecked) {
                                                        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
                                                            notifLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
                                                        } else {
                                                            viewModel.setNotificationsEnabled(true)
                                                        }
                                                    } else {
                                                        viewModel.setNotificationsEnabled(false)
                                                    }
                                                },
                                                colors = SwitchDefaults.colors(
                                                    checkedThumbColor = MaterialTheme.colorScheme.primary,
                                                    checkedTrackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                                                )
                                            )
                                        }
                                    }
                                }

                                Divider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.15f), thickness = 1.dp)

                                // 3. BOTTOM BUTTON BOX (Static Bottom - Always Visible)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 16.dp, bottom = 8.dp),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    OutlinedButton(
                                        onClick = { activeDialog = null },
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text(text = viewModel.translate("CANCEL"), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
                                    }

                                    Button(
                                        onClick = { activeDialog = null },
                                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier.weight(1.3f)
                                    ) {
                                        Text(viewModel.translate("APPLY & SAVE CHANGES"), fontWeight = FontWeight.Black, color = Color.White)
                                    }
                                }
                            }
                        }
                    }
                }

                "support" -> {
                    AlertDialog(
                        onDismissRequest = { activeDialog = null },
                        confirmButton = {
                            TextButton(onClick = { activeDialog = null }) {
                                Text("Sweet")
                            }
                        },
                        title = { Text("Dedicated Esports Support 🎧", fontWeight = FontWeight.Bold) },
                        text = {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("Stuck or need assistance? Our game wardens are active 24/7!", fontSize = 12.sp)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text("Email Support:", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                Text("support@mrwarriorarena-battlezone.com", fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
                                Text("In-App Assistance Phone:", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                Text("+91 98765-XXXXX / +1-800-BATTLE", fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
                            }
                        },
                        containerColor = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(16.dp)
                    )
                }

                "rules" -> {
                    AlertDialog(
                        onDismissRequest = { activeDialog = null },
                        confirmButton = {
                            TextButton(onClick = { activeDialog = null }) {
                                Text("I Certify")
                            }
                        },
                        title = { Text("Tournament Fair Play Rules 🎯", fontWeight = FontWeight.Bold) },
                        text = {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("We execute strict zero-tolerance fair gaming algorithms:", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text("- No simulators, scripts, hacks, or macro tools are allowed.", fontSize = 11.sp)
                                Text("- Registered GamerTag must exactly match your active in-game username.", fontSize = 11.sp)
                                Text("- Teaming up in Solo mode initiates permanent profile banning.", fontSize = 11.sp)
                                Text("- Results are certified by server logs before awards distribution.", fontSize = 11.sp)
                            }
                        },
                        containerColor = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(16.dp)
                    )
                }

                "logout" -> {
                    var showConfirmationDialog by remember { mutableStateOf(true) }
                    if (showConfirmationDialog) {
                        AlertDialog(
                            onDismissRequest = { activeDialog = null },
                            confirmButton = {
                                Button(
                                    onClick = {
                                        viewModel.updateUser("aabasahofal", "MRBATTLEZONE")
                                        showConfirmationDialog = false
                                        activeDialog = null
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF1E27))
                                ) {
                                    Text("Log Out", color = Color.White)
                                }
                            },
                            dismissButton = {
                                TextButton(onClick = { activeDialog = null }) {
                                    Text("Cancel")
                                }
                            },
                            title = { Text("Secure Logout", fontWeight = FontWeight.Bold) },
                            text = { Text("Are you sure you want to securely reset your current session to standard defaults? Your username and ID will reset.") },
                            containerColor = MaterialTheme.colorScheme.surface,
                            shape = RoundedCornerShape(16.dp)
                        )
                    }
                }
            }
        }


    }

    // Feedback alert
    editStatusMsg?.let { msg ->
        AlertDialog(
            onDismissRequest = { editStatusMsg = null },
            confirmButton = {
                TextButton(onClick = { editStatusMsg = null }) {
                    Text("OK")
                }
            },
            title = { Text("Profile System Message", fontWeight = FontWeight.Bold) },
            text = { Text(text = msg) },
            containerColor = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(16.dp)
        )
    }

    // Edit Application Username Dialog
    if (showEditUsernameDialog) {
        AlertDialog(
            onDismissRequest = { showEditUsernameDialog = false },
            title = { Text("EDIT USERNAME", fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.primary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Set your application-level user profile name:", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
                    OutlinedTextField(
                        value = appUsernameInput,
                        onValueChange = { appUsernameInput = it },
                        placeholder = { Text("e.g. MRBATTLEZONE") },
                        singleLine = true,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("app_username_input")
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (appUsernameInput.trim().isNotEmpty()) {
                            viewModel.updateAppUsername(appUsernameInput.trim())
                            showEditUsernameDialog = false
                            editStatusMsg = "Application profile username updated successfully! 🎉"
                        } else {
                            editStatusMsg = "Username cannot be empty!"
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("SAVE")
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditUsernameDialog = false }) {
                    Text("CANCEL")
                }
            },
            containerColor = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(16.dp)
        )
    }
}

@Composable
fun ThemeGridItem(
    themeId: String,
    title: String,
    description: String,
    activeColor: Color,
    isActive: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isActive) activeColor.copy(alpha = 0.08f) else MaterialTheme.colorScheme.surface
        ),
        modifier = modifier
            .border(
                width = if (isActive) 2.2.dp else 0.8.dp,
                color = if (isActive) activeColor else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
                shape = RoundedCornerShape(14.dp)
            )
            .clip(RoundedCornerShape(14.dp))
            .clickable { onClick() }
            .testTag("theme_btn_$themeId")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title.uppercase(),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Black,
                    color = if (isActive) activeColor else MaterialTheme.colorScheme.onBackground
                )

                // Small circle dot indicator
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(if (isActive) activeColor else Color.Transparent)
                        .border(1.dp, Color.Gray, CircleShape)
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = description,
                fontSize = 9.sp,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                lineHeight = 11.sp
            )
        }
    }
}

@Composable
fun ProfileListItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    onClick: () -> Unit,
    showChevron: Boolean = true,
    isLogout: Boolean = false,
    iconColor: Color = MaterialTheme.colorScheme.primary,
    textColor: Color = MaterialTheme.colorScheme.onBackground
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconColor,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = title,
                fontSize = 14.sp,
                fontWeight = if (isLogout) FontWeight.ExtraBold else FontWeight.Bold,
                color = textColor
            )
        }

        if (showChevron) {
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.4f),
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
fun ThemeRowCard(
    themeId: String,
    title: String,
    description: String,
    activeColor: Color,
    isActive: Boolean,
    onClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isActive) activeColor.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = if (isActive) 2.5.dp else 1.dp,
                color = if (isActive) activeColor else MaterialTheme.colorScheme.outline.copy(alpha = 0.2f),
                shape = RoundedCornerShape(12.dp)
            )
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = title,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Black,
                        color = if (isActive) activeColor else MaterialTheme.colorScheme.onSurface
                    )
                }
            }
            
            Spacer(modifier = Modifier.width(12.dp))
            
            // Selector radio-like button
            Box(
                modifier = Modifier
                    .size(20.dp)
                    .clip(CircleShape)
                    .background(if (isActive) activeColor else Color.Transparent)
                    .border(2.dp, if (isActive) activeColor else Color.Gray, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                if (isActive) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = "Active Indicator Check",
                        tint = if (themeId == "Light" || themeId == "MrWarriorArena") Color.White else Color.Black,
                        modifier = Modifier.size(12.dp)
                    )
                }
            }
        }
    }
}

