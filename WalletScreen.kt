package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.model.Transaction
import com.example.ui.viewmodel.MainViewModel
import com.example.ui.components.shimmer
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.*
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.platform.LocalContext
import android.widget.Toast
import android.webkit.WebView
import android.webkit.WebViewClient
import android.webkit.WebChromeClient
import androidx.compose.ui.viewinterop.AndroidView
import android.content.Intent
import android.net.Uri

@Composable
fun WalletScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val user by viewModel.userState.collectAsState()
    val transactions by viewModel.transactionsState.collectAsState()

    // Default to deposit (selectedWalletTab = "DEPOSIT" initially)
    var selectedWalletTab by remember { mutableStateOf("DEPOSIT") } // "DEPOSIT", "WITHDRAW", "INSTA_DEP"
    val isDepositSelected = (selectedWalletTab == "DEPOSIT")

    var isWalletLoading by remember(selectedWalletTab) { mutableStateOf(true) }
    LaunchedEffect(selectedWalletTab) {
        isWalletLoading = true
        delay(600)
        isWalletLoading = false
    }

    // Deposit State variables
    var depositAmountInput by remember { mutableStateOf("") }
    var utrRefInput by remember { mutableStateOf("") }
    var showQrDialog by remember { mutableStateOf(false) }
    var selectedDepositMethod by remember { mutableStateOf("UPI QR & ID") }
    var showDepositDialog by remember { mutableStateOf(false) }
    var selectedDepositAmountTotal by remember { mutableStateOf(0.0) }

    // Withdraw State variables
    var withdrawAmountInput by remember { mutableStateOf("") }
    var upiIdInput by remember { mutableStateOf("") }
    var selectedUpiMethod by remember { mutableStateOf("Paytm") }
    var showWithdrawSheet by remember { mutableStateOf(false) }
    var selectedWithdrawAmount by remember { mutableStateOf(0.0) }

    // Warning State
    var showWarning by remember { mutableStateOf(false) }
    var warningMessage by remember { mutableStateOf("") }

    // w-history filter
    var filterWithdrawOnly by remember { mutableStateOf(false) }

    // Filter transactions if active
    val filteredTransactions = remember(transactions, filterWithdrawOnly) {
        if (filterWithdrawOnly) {
            transactions.filter { 
                it.coinsAdded < 0 && it.paymentMethod.contains("Withdraw", ignoreCase = true) 
            }
        } else {
            transactions
        }
    }

    val isIndianRoyal = MaterialTheme.colorScheme.primary == Color(0xFFFF9933)
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(if (isIndianRoyal) Color.Transparent else MaterialTheme.colorScheme.background)
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize(), // Height spacing for bottom nav handled via contentPadding now
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 100.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Balance Shield Plate with Actionable controls and Warning support
            item {
                BalancePlate(
                    balance = user?.coins ?: 0.0,
                    selectedTab = selectedWalletTab,
                    showWarning = showWarning,
                    warningMessage = warningMessage,
                    onDismissWarning = { showWarning = false },
                    onDepositClick = {
                        selectedWalletTab = "DEPOSIT"
                        showWarning = false
                    },
                    onWithdrawClick = {
                        selectedWalletTab = "WITHDRAW"
                        showWarning = false
                    },
                    onInstaDepClick = {
                        selectedWalletTab = "INSTA_DEP"
                        showWarning = false
                    }
                )
            }

            // 2. Beautiful Animated Transition between Deposit, Withdraw, and Insta Dep modules
            item {
                AnimatedContent(
                    targetState = selectedWalletTab,
                    transitionSpec = {
                        (fadeIn(animationSpec = tween(250)) + slideInHorizontally { if (it > 0) it else -it })
                            .togetherWith(fadeOut(animationSpec = tween(200)) + slideOutHorizontally { if (it > 0) -it else it })
                    },
                    label = "moduleSelectorAnimation"
                ) { currentTab ->
                    if (currentTab == "DEPOSIT") {
                        var showDepositVideo by remember { mutableStateOf(false) }
                        // DEPOSIT MODULE - Modern QR scanning & UTR verification framework
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(
                                    1.dp,
                                    MaterialTheme.colorScheme.outline.copy(alpha = 0.2f),
                                    RoundedCornerShape(16.dp)
                                )
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "DEPOSIT MBZ COINS",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Black,
                                        letterSpacing = 1.sp
                                    ),
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "Deposit Balance / डिपॉज़िट बैलेंस: ₹${user?.depositBalance?.toInt() ?: 0} INR",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 13.sp,
                                    color = Color(0xFFFF9933), // Mr orange flag colour (Kesari/Saffron)
                                    modifier = Modifier.padding(top = 2.dp, bottom = 4.dp)
                                )
                                Text(
                                    text = "Conversion Rate: 1 MBZ Coin = ₹1 INR",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                                    modifier = Modifier.padding(bottom = 12.dp)
                                )

                                // Video Tutorial Header with "VIDEO" button on the right side
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Default.PlayCircle,
                                            contentDescription = "Tutorial video",
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "HOW TO DEPOSIT / वीडियो ट्यूटोरियल:",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Black,
                                            color = MaterialTheme.colorScheme.primary,
                                            letterSpacing = 0.5.sp
                                        )
                                    }

                                    // Right side VIDEO button
                                    Button(
                                        onClick = { showDepositVideo = !showDepositVideo },
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                                        modifier = Modifier.height(26.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = if (showDepositVideo) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                                            contentColor = if (showDepositVideo) Color.White else MaterialTheme.colorScheme.primary
                                        ),
                                        shape = RoundedCornerShape(6.dp)
                                    ) {
                                        Text("VIDEO", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    }
                                }

                                // YouTube Video Player box (Open only if showDepositVideo is true)
                                AnimatedVisibility(visible = showDepositVideo) {
                                    Card(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(180.dp)
                                             .clip(RoundedCornerShape(12.dp))
                                             .border(
                                                 width = 1.dp,
                                                 color = MaterialTheme.colorScheme.primary.copy(alpha = 0.3f),
                                                 shape = RoundedCornerShape(12.dp)
                                             ),
                                        colors = CardDefaults.cardColors(containerColor = Color.Black)
                                    ) {
                                        AndroidView(
                                            factory = { context ->
                                                WebView(context).apply {
                                                    webViewClient = WebViewClient()
                                                    webChromeClient = WebChromeClient()
                                                    settings.javaScriptEnabled = true
                                                    settings.loadWithOverviewMode = true
                                                    settings.useWideViewPort = true
                                                    settings.mediaPlaybackRequiresUserGesture = false
                                                    
                                                    val youtubeVideoId = "tgbNymZ7vqY" 
                                                    val embedUrl = "https://www.youtube.com/embed/$youtubeVideoId"
                                                    
                                                    val html = """
                                                        <html>
                                                        <body style="margin:0px;padding:0px;background:#000000;display:flex;justify-content:center;align-items:center;">
                                                            <iframe width="100%" height="100%" src="$embedUrl" frameborder="0" allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; web-share" allowfullscreen style="position:fixed;top:0;left:0;bottom:0;right:0;width:100%;height:100%;border:none;margin:0;padding:0;overflow:hidden;z-index:999999;"></iframe>
                                                        </body>
                                                        </html>
                                                    """.trimIndent()
                                                    
                                                    loadDataWithBaseURL("https://www.youtube.com", html, "text/html", "UTF-8", null)
                                                }
                                            },
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(10.dp))
                                }
                                /* Box(modifier = Modifier.size(0.dp)) {
                                    if (false) {
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Text(
                                            text = "⚠️ INSTRUCTIONS / निर्देश:",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Black,
                                            color = MaterialTheme.colorScheme.primary,
                                            letterSpacing = 0.5.sp
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = "1. Side wale QR button par click karein aur QR scan karke payment karein.\n" +
                                                   "2. Payment complete hone ke bad 12-digit UTR REFERENCE number enter karke 'SUBMIT TO VERIFY' karein.\n\n" +
                                                   "Scan QR Code or copy UPI to make payment, then submit the 12-digit UTR below.",
                                            fontSize = 10.sp,
                                            lineHeight = 14.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.85f)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                */ // Deposit amount input (just above UTR box)
                                OutlinedTextField(
                                    value = depositAmountInput,
                                    onValueChange = { input ->
                                        if (input.all { it.isDigit() }) {
                                            depositAmountInput = input
                                        }
                                    },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    label = { Text("Enter Deposit Amount (₹)") },
                                    leadingIcon = {
                                        Text(
                                            text = "₹",
                                            fontSize = 18.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.padding(start = 12.dp, end = 4.dp)
                                        )
                                    },
                                    placeholder = { Text("Min Deposit ₹10") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("deposit_amount_input_field"),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                                        unfocusedBorderColor = MaterialTheme.colorScheme.outline
                                    )
                                )

                                Spacer(modifier = Modifier.height(12.dp))

                                // Select Payment Method replaced by UTR input + elegant QR Button next to it
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    // UTR REF No: input
                                    OutlinedTextField(
                                        value = utrRefInput,
                                        onValueChange = { input ->
                                            if (input.all { it.isDigit() || it.isLetter() }) {
                                                utrRefInput = input
                                            }
                                        },
                                        placeholder = { Text("Enter 12-Digit UTR REF No:") },
                                        label = { Text("UTR REF No:") },
                                        singleLine = true,
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("utr_number_input_field"),
                                        trailingIcon = {
                                            if (utrRefInput.isNotEmpty()) {
                                                IconButton(onClick = { utrRefInput = "" }) {
                                                    Icon(
                                                        imageVector = Icons.Default.Close,
                                                        contentDescription = "Clear UTR",
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                }
                                            }
                                        },
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                                            unfocusedBorderColor = MaterialTheme.colorScheme.outline
                                        )
                                    )

                                    // QR Code view button
                                    Box(
                                        modifier = Modifier
                                            .size(54.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f))
                                            .clickable { showQrDialog = true }
                                            .border(
                                                1.5.dp,
                                                MaterialTheme.colorScheme.primary,
                                                RoundedCornerShape(8.dp)
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.QrCode,
                                                contentDescription = "Open payment QR code and UPI copy helper dialog",
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(24.dp)
                                            )
                                            Text(
                                                text = "PAY QR",
                                                fontSize = 8.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(14.dp))

                                // Quick Select Chips for Amount
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    val quickChips = listOf(50.0, 100.0, 500.0, 1000.0)
                                    quickChips.forEach { amount ->
                                        Surface(
                                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                                            shape = RoundedCornerShape(8.dp),
                                            modifier = Modifier
                                                .weight(1f)
                                                .clickable {
                                                    depositAmountInput = amount.toInt().toString()
                                                }
                                                .border(
                                                    0.5.dp,
                                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.2f),
                                                    RoundedCornerShape(8.dp)
                                                )
                                        ) {
                                            Text(
                                                text = "+₹${amount.toInt()}",
                                                textAlign = TextAlign.Center,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.padding(vertical = 8.dp)
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(16.dp))

                                Button(
                                    onClick = {
                                        val parsedAmt = depositAmountInput.toDoubleOrNull()
                                        if (parsedAmt != null && parsedAmt >= 10.0 && utrRefInput.isNotBlank()) {
                                            selectedDepositAmountTotal = parsedAmt
                                            showDepositDialog = true
                                        }
                                    },
                                    enabled = (depositAmountInput.toDoubleOrNull() ?: 0.0) >= 10.0 && utrRefInput.isNotBlank(),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.primary
                                    ),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("secure_deposit_btn")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Verified,
                                        contentDescription = "Submit to verify icon"
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "SUBMIT TO VERIFY",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp
                                    )
                                }
                            }
                        }
                    } else if (currentTab == "WITHDRAW") {
                        // WITHDRAW MODULE (Highly requested layout with UPI, selection chips, warning validation)
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(
                                    1.dp,
                                    MaterialTheme.colorScheme.outline.copy(alpha = 0.2f),
                                    RoundedCornerShape(16.dp)
                                )
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "WITHDRAW MBZ COINS",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Black,
                                        letterSpacing = 1.sp
                                    ),
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "Winning Balance / विनिंग बैलेंस (Withdrawable): ₹${user?.winningBalance?.toInt() ?: 0} INR",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 13.sp,
                                    color = Color(0xFF128807), // Zone green flag colour
                                    modifier = Modifier.padding(top = 2.dp, bottom = 4.dp)
                                )
                                Text(
                                    text = "Conversion Rate: 1 MBZ Coin = ₹1 INR",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                                    modifier = Modifier.padding(bottom = 12.dp)
                                )

                                // Amount Input
                                OutlinedTextField(
                                    value = withdrawAmountInput,
                                    onValueChange = { input ->
                                        if (input.all { it.isDigit() }) {
                                            withdrawAmountInput = input
                                            showWarning = false
                                        }
                                    },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    label = { Text("Enter Withdraw Amount (₹)") },
                                    leadingIcon = {
                                        Text(
                                            text = "₹",
                                            fontSize = 18.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.padding(start = 12.dp, end = 4.dp)
                                        )
                                    },
                                    placeholder = { Text("Minimum ₹10") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("withdraw_amount_input_field"),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                                        unfocusedBorderColor = MaterialTheme.colorScheme.outline
                                    )
                                )

                                Spacer(modifier = Modifier.height(10.dp))

                                // UPI ID input just below Amount
                                OutlinedTextField(
                                    value = upiIdInput,
                                    onValueChange = { input ->
                                        upiIdInput = input
                                    },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                                    label = { Text("Enter UPI ID (e.g. username@upi)") },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Default.Wallet,
                                            contentDescription = "UPI Wallet ID icon",
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    },
                                    placeholder = { Text("example@upi") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("withdraw_upi_input_field"),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                                        unfocusedBorderColor = MaterialTheme.colorScheme.outline
                                    )
                                )

                                Spacer(modifier = Modifier.height(12.dp))

                                // UPI method buttons below Input (Paytm, Google Pay, PhonePe, Other)
                                Column(modifier = Modifier.fillMaxWidth()) {
                                    Text(
                                        text = "Select UPI Method / Application",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                                        modifier = Modifier.padding(bottom = 6.dp)
                                    )
                                    
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        val upiOptions = listOf("Paytm", "Google Pay", "PhonePe", "Other")
                                        upiOptions.forEach { method ->
                                            val isSelected = selectedUpiMethod == method
                                            Surface(
                                                color = if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.2f) else MaterialTheme.colorScheme.primary.copy(alpha = 0.03f),
                                                shape = RoundedCornerShape(8.dp),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .clickable {
                                                        selectedUpiMethod = method
                                                    }
                                                    .border(
                                                        width = if (isSelected) 1.5.dp else 0.5.dp,
                                                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.2f),
                                                        shape = RoundedCornerShape(8.dp)
                                                    )
                                            ) {
                                                Text(
                                                    text = method,
                                                    textAlign = TextAlign.Center,
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
                                                    modifier = Modifier.padding(vertical = 10.dp)
                                                )
                                            }
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(14.dp))

                                // Quick Select Chips for Amount
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    val chips = listOf(50.0, 100.0, 500.0, 1000.0)
                                    chips.forEach { amount ->
                                        Surface(
                                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                                            shape = RoundedCornerShape(8.dp),
                                            modifier = Modifier
                                                .weight(1f)
                                                .clickable {
                                                    withdrawAmountInput = amount.toInt().toString()
                                                    showWarning = false
                                                }
                                                .border(
                                                    0.5.dp,
                                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.2f),
                                                    RoundedCornerShape(8.dp)
                                                )
                                        ) {
                                            Text(
                                                text = "+₹${amount.toInt()}",
                                                textAlign = TextAlign.Center,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.padding(vertical = 8.dp)
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(16.dp))

                                // Proceed to Withdraw Action btn
                                Button(
                                    onClick = {
                                        val parsedAmt = withdrawAmountInput.toDoubleOrNull()
                                        val currentBalance = user?.winningBalance ?: 0.0
                                        if (parsedAmt != null && parsedAmt >= 10.0) {
                                            if (parsedAmt > currentBalance) {
                                                // Trigger insufficient balance warning red box
                                                showWarning = true
                                                warningMessage = "WARNING: Insufficient Balance! Please note that entering a fake amount or attempting unauthorized withdrawals more than 10 times will result in your Account / ID being permanently banned from the application."
                                            } else {
                                                selectedWithdrawAmount = parsedAmt
                                                showWithdrawSheet = true
                                                showWarning = false
                                            }
                                        }
                                    },
                                    enabled = (withdrawAmountInput.toDoubleOrNull() ?: 0.0) >= 10.0 && upiIdInput.isNotBlank(),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.primary
                                    ),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("secure_withdraw_btn")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Security,
                                        contentDescription = "Security lock icon"
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "PROCEED TO WITHDRAW",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp
                                    )
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                // Simulate Match Victory button so users can earn winnings to withdraw
                                OutlinedButton(
                                    onClick = {
                                        viewModel.simulateMatchWin(50.0)
                                    },
                                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF128807).copy(alpha = 0.5f)),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        contentColor = Color(0xFF128807)
                                    ),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(36.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Star,
                                        contentDescription = "Simulate Match Win Icon",
                                        modifier = Modifier.size(16.dp),
                                        tint = Color(0xFF128807)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "SIMULATE MATCH VICTORY (+₹50 WINNINGS)",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                            }
                        }
                    } else if (currentTab == "INSTA_DEP") {
                        // INSTA DEP MODULE
                        InstaDepositGatewayModule(viewModel = viewModel)
                    }
                }
            }

            // 3. Transactions List Header with a beautiful filter Chip for w-history only
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.History,
                            contentDescription = "Clock history icon",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (filterWithdrawOnly) "WITHDRAWAL HISTORY" else "TRANSACTION LEDGER",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            ),
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }

                    // Compact, stunning Filter Chip for History
                    FilterChip(
                        selected = filterWithdrawOnly,
                        onClick = { filterWithdrawOnly = !filterWithdrawOnly },
                        label = {
                            Text(
                                text = "History",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        },
                        leadingIcon = if (filterWithdrawOnly) {
                            {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = "Filtering enabled indicator",
                                    modifier = Modifier.size(12.dp)
                                )
                            }
                        } else null,
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f),
                            selectedLabelColor = MaterialTheme.colorScheme.primary,
                            selectedLeadingIconColor = MaterialTheme.colorScheme.primary
                        )
                    )
                }
            }

            // 4. List items of Transactions
            if (isWalletLoading) {
                items(3) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(60.dp)
                            .padding(vertical = 4.dp),
                        shape = RoundedCornerShape(10.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.15f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(modifier = Modifier.size(32.dp).clip(CircleShape).shimmer())
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Box(modifier = Modifier.width(120.dp).height(14.dp).clip(RoundedCornerShape(4.dp)).shimmer())
                                Box(modifier = Modifier.width(80.dp).height(10.dp).clip(RoundedCornerShape(3.dp)).shimmer())
                            }
                            Box(modifier = Modifier.width(60.dp).height(18.dp).clip(RoundedCornerShape(4.dp)).shimmer())
                        }
                    }
                }
            } else if (filteredTransactions.isEmpty()) {
                item {
                    EmptyTransactionsCard(filterWithdrawOnly = filterWithdrawOnly)
                }
            } else {
                items(filteredTransactions) { txn ->
                    TransactionRow(
                        txn = txn,
                        onUpdateStatus = { txnId, newStatus ->
                            viewModel.updateTransactionStatus(txnId, newStatus)
                        }
                    )
                }
            }
        }

        // Animated UPI Withdrawal Simulator dialog
        if (showWithdrawSheet) {
            WithdrawalGatewayDialog(
                amount = selectedWithdrawAmount,
                upiId = upiIdInput,
                upiMethod = selectedUpiMethod,
                onDismiss = { showWithdrawSheet = false },
                onWithdrawSuccess = {
                    viewModel.withdrawCoins(selectedWithdrawAmount, upiIdInput, selectedUpiMethod)
                    showWithdrawSheet = false
                    withdrawAmountInput = ""
                    upiIdInput = ""
                }
            )
        }

        // Animated UPI Deposit Simulator dialog
        if (showDepositDialog) {
            DepositGatewayDialog(
                amount = selectedDepositAmountTotal,
                paymentMethod = "${selectedDepositMethod} (UTR No: ${utrRefInput})",
                onDismiss = { showDepositDialog = false },
                onDepositSuccess = {
                    viewModel.depositCoins(selectedDepositAmountTotal, "UPI Deposit [Ref: ${utrRefInput}]", "PENDING")
                    showDepositDialog = false
                    depositAmountInput = ""
                    utrRefInput = "" // Clear after deposit
                }
            )
        }

        // QR Code details and copy merchant UPI ID Dialog
        if (showQrDialog) {
            QrPaymentDialog(
                onDismiss = { showQrDialog = false }
            )
        }
    }
}

@Composable
fun BalancePlate(
    balance: Double,
    selectedTab: String,
    showWarning: Boolean,
    warningMessage: String,
    onDismissWarning: () -> Unit,
    onDepositClick: () -> Unit,
    onWithdrawClick: () -> Unit,
    onInstaDepClick: () -> Unit
) {
    // Dynamic background transition when there is insufficient balance
    val cardBgColor by animateColorAsState(
        targetValue = if (showWarning) Color(0xFFC62828) else Color(0xFF0F0C1B),
        animationSpec = tween(durationMillis = 500),
        label = "cardBgColor"
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(185.dp)
            .then(
                if (showWarning) Modifier.clickable { onDismissWarning() } else Modifier
            )
            .border(
                1.3.dp,
                if (showWarning) {
                    Brush.horizontalGradient(colors = listOf(Color(0xFFE53935), Color(0xFFFF5252)))
                } else {
                    Brush.horizontalGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.primary,
                            MaterialTheme.colorScheme.tertiary
                        )
                    )
                },
                RoundedCornerShape(16.dp)
            ),
        shape = RoundedCornerShape(16.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(cardBgColor)
                .padding(16.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            AnimatedContent(
                targetState = showWarning,
                transitionSpec = {
                    (fadeIn(animationSpec = tween(300)) + scaleIn(initialScale = 0.95f))
                        .togetherWith(fadeOut(animationSpec = tween(350)) + scaleOut(targetScale = 0.95f))
                },
                label = "warningTransition"
            ) { targetShowWarning ->
                if (targetShowWarning) {
                    // Visually stunning Red Warning Alert box
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = "Alert Warning Icon",
                            tint = Color.White,
                            modifier = Modifier.size(30.dp)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "चेतावनी / WARNING ALERT",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.White,
                            letterSpacing = 1.sp
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = warningMessage,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color.White,
                            textAlign = TextAlign.Center,
                            lineHeight = 14.sp,
                            modifier = Modifier.padding(horizontal = 4.dp)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "[ Tap anywhere on this card to dismiss ]",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White.copy(alpha = 0.7f)
                        )
                    }
                } else {
                    // Regular balance and buttons layout
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(
                            modifier = Modifier.weight(1.3f)
                        ) {
                            Text(
                                text = "TOTAL MBZ WALLET BALANCE",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF9995B2),
                                letterSpacing = 1.5.sp
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.LocalActivity,
                                    contentDescription = "MBZ Coin Symbol",
                                    tint = Color(0xFFFFA500),
                                    modifier = Modifier.size(34.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "${balance.toInt()}",
                                    fontSize = 36.sp,
                                    fontWeight = FontWeight.Black,
                                    color = Color.White
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "MBZ",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Black,
                                    color = Color(0xFFFFA500),
                                    modifier = Modifier.align(Alignment.Bottom)
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Estimated value: ₹${balance.toInt()} INR",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.LightGray
                            )
                        }

                        // Right side panel with toggle (WITHDRAW upper, DEPOSIT middle, Insta Dep lower)
                        Column(
                            modifier = Modifier.weight(0.9f),
                            horizontalAlignment = Alignment.End,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            // WITHDRAW button
                            val withdrawActive = (selectedTab == "WITHDRAW")
                            Button(
                                onClick = onWithdrawClick,
                                border = if (withdrawActive) null else androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (withdrawActive) MaterialTheme.colorScheme.primary else Color.Transparent,
                                    contentColor = if (withdrawActive) Color.White else MaterialTheme.colorScheme.primary
                                ),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(32.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ArrowDownward,
                                    contentDescription = "Withdraw sign",
                                    tint = if (withdrawActive) Color.White else MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(12.dp)
                                )
                                Spacer(modifier = Modifier.width(3.dp))
                                Text(
                                    text = "WITHDRAW",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Black
                                )
                            }

                            // DEPOSIT button just below it
                            val depositActive = (selectedTab == "DEPOSIT")
                            Button(
                                onClick = onDepositClick,
                                border = if (depositActive) null else androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (depositActive) MaterialTheme.colorScheme.primary else Color.Transparent,
                                    contentColor = if (depositActive) Color.White else MaterialTheme.colorScheme.primary
                                ),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(32.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = "Deposit sign",
                                    tint = if (depositActive) Color.White else MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(12.dp)
                                )
                                Spacer(modifier = Modifier.width(3.dp))
                                Text(
                                    text = "DEPOSIT",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Black
                                )
                            }

                            // INSTA DEP button right below it (upar-neeche text)
                            val instaDepActive = (selectedTab == "INSTA_DEP")
                            Button(
                                onClick = onInstaDepClick,
                                border = if (instaDepActive) null else androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFFFC107).copy(alpha = 0.6f)),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (instaDepActive) Color(0xFFFFC107) else Color.Transparent,
                                    contentColor = if (instaDepActive) Color.Black else Color(0xFFFFC107)
                                ),
                                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 4.dp),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(32.dp) // Match height with DEPOSIT & WITHDRAW buttons
                            ) {
                                Icon(
                                    imageVector = Icons.Default.FlashOn,
                                    contentDescription = "Insta Dep sign",
                                    tint = if (instaDepActive) Color.Black else Color(0xFFFFC107),
                                    modifier = Modifier.size(12.dp)
                                )
                                Spacer(modifier = Modifier.width(3.dp))
                                Text(
                                    text = "INSTA DEP",
                                    fontSize = 8.5.sp,
                                    fontWeight = FontWeight.Black,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun EmptyTransactionsCard(filterWithdrawOnly: Boolean) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(0.8.dp, Color.LightGray.copy(alpha = 0.1f), RoundedCornerShape(12.dp)),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.3f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Default.ReceiptLong,
                contentDescription = "Empty list ledger logo",
                tint = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.3f),
                modifier = Modifier.size(36.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = if (filterWithdrawOnly) {
                    "No recorded withdrawals found.\nComplete your first withdraw to list history here."
                } else {
                    "No recorded transactions found.\nFunds activities will be shown here."
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f),
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun TransactionRow(
    txn: Transaction,
    onUpdateStatus: (Int, String) -> Unit
) {
    val isDeposit = txn.coinsAdded > 0 || txn.paymentMethod.contains("Deposit", ignoreCase = true)
    
    // Status normalization
    val statusClean = txn.status.uppercase()
    val isPending = statusClean == "PENDING"
    val isFailed = statusClean == "FAIL" || statusClean == "FAILED"
    val isSuccess = statusClean == "SUCCESS" || statusClean == "SUCCESSFUL"

    // Colors according to user's requirements:
    // "pending jab likha rahega to yellow color mein likha rahega fail hoga to red successful hoga to Green"
    // "yellow color border" for pending
    // "box ka border red ho jaega" for fail
    // "green ho jayega border" for successful
    val borderTextColor = when {
        isPending -> Color(0xFFFFD600) // Yellow/Amber
        isFailed -> Color(0xFFE53935) // Red
        isSuccess -> Color(0xFF4CAF50) // Green
        else -> MaterialTheme.colorScheme.outline
    }

    val cardBgColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.15f)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp, horizontal = 2.dp)
            .border(
                width = 1.5.dp,
                color = borderTextColor,
                shape = RoundedCornerShape(12.dp)
            ),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = cardBgColor)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Left Side details
                Column(modifier = Modifier.weight(1f)) {
                    // DEPOSIT title and status
                    // "deposite ke jeshth samne likha rahega pending / successful / fail"
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Start
                    ) {
                        Text(
                            text = if (isDeposit) "DEPOSIT" else "WITHDRAWAL",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Black,
                            fontSize = 15.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.testTag("txn_type_lbl")
                        )
                        
                        Spacer(modifier = Modifier.width(8.dp))
                        
                        // Status Text
                        val statusText = when {
                            isPending -> "PENDING"
                            isFailed -> "FAILED"
                            isSuccess -> "SUCCESSFUL"
                            else -> txn.status
                        }
                        
                        Text(
                            text = statusText,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp,
                            color = borderTextColor,
                            modifier = Modifier
                                .border(1.dp, borderTextColor.copy(alpha = 0.3f), RoundedCornerShape(4.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                .testTag("txn_status_lbl")
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    // Date and Time: "left side mein Jahan per deposit likha rahega uske niche time bhi likha rahega aur tarikh"
                    val formatter = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
                    val dateString = formatter.format(Date(txn.timestamp))
                    Text(
                        text = dateString,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                        modifier = Modifier.testTag("txn_timestamp")
                    )

                    Spacer(modifier = Modifier.height(2.dp))

                    Text(
                        text = "Via ${txn.paymentMethod}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Normal,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f),
                        maxLines = 1
                    )
                }

                // Right Side details: amount
                Column(
                    horizontalAlignment = Alignment.End,
                    modifier = Modifier.padding(start = 8.dp)
                ) {
                    val amountText = if (isDeposit) {
                        "+₹${txn.amount.toInt()} INR"
                    } else {
                        "-₹${kotlin.math.abs(txn.amount).toInt()} INR"
                    }
                    Text(
                        text = amountText,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Black,
                        fontSize = 16.sp,
                        color = borderTextColor,
                        modifier = Modifier.testTag("txn_amount_lbl")
                    )

                    // Equivalent Coins indication
                    Text(
                        text = "${txn.coinsAdded.toInt()} MBZ Coins",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                    )
                }
            }

            // Interactive simulation buttons for PENDING deposit transactions
            if (isPending) {
                Spacer(modifier = Modifier.height(10.dp))
                Divider(color = borderTextColor.copy(alpha = 0.2f), thickness = 0.8.dp)
                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "SIMULATE PAYMENT ACTION:",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                        letterSpacing = 0.5.sp
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        // Approve Action
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color(0xFF4CAF50).copy(alpha = 0.15f))
                                .clickable { onUpdateStatus(txn.id, "SUCCESS") }
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = "Approve verification tick mark indicator logo",
                                tint = Color(0xFF4CAF50),
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Approve",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF4CAF50)
                            )
                        }

                        // Fail / Reject Action
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color(0xFFE53935).copy(alpha = 0.15f))
                                .clickable { onUpdateStatus(txn.id, "FAIL") }
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Reject failure cross mark indicator logo",
                                tint = Color(0xFFE53935),
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Reject",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFE53935)
                            )
                        }
                    }
                }
            }
        }
    }
}

// Simulated premium encryption withdrawal gateway handshake
@Composable
fun WithdrawalGatewayDialog(
    amount: Double,
    upiId: String,
    upiMethod: String,
    onDismiss: () -> Unit,
    onWithdrawSuccess: () -> Unit
) {
    var loadingStep by remember { mutableStateOf(0) }

    LaunchedEffect(loadingStep) {
        if (loadingStep > 0 && loadingStep < 4) {
            delay(1200)
            loadingStep++
        } else if (loadingStep == 4) {
            delay(1000)
            onWithdrawSuccess()
        }
    }

    Dialog(onDismissRequest = { if (loadingStep == 0) onDismiss() }) {
        Card(
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(
                    1.2.dp,
                    MaterialTheme.colorScheme.primary.copy(alpha = 0.3f),
                    RoundedCornerShape(16.dp)
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (loadingStep == 0) {
                    Text(
                        text = "SECURE WITHDRAWAL GATEWAY",
                        fontWeight = FontWeight.Black,
                        fontSize = 15.sp,
                        color = MaterialTheme.colorScheme.primary,
                        letterSpacing = 1.sp
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "Amount: ₹${amount.toInt()}",
                        fontWeight = FontWeight.Black,
                        fontSize = 22.sp,
                        color = MaterialTheme.colorScheme.onBackground
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "UPI ID: $upiId",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f)
                    )

                    Text(
                        text = "Method: $upiMethod",
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.secondary
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    Button(
                        onClick = { loadingStep = 1 },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Confirm Secure Transfer")
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Cancel")
                    }
                } else {
                    // Handshake connection state animations
                    Text(
                        text = "SECURE ENCRYPTED HANDSHAKE",
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        color = Color.LightGray,
                        letterSpacing = 1.sp
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    CircularProgressIndicator(
                        strokeWidth = 5.dp,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(56.dp)
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    val loadingTexts = listOf(
                        "Initializing secure bank gateway...",
                        "Verifying target UPI token on $upiMethod...",
                        "Authorizing smart contract coin reduction...",
                        "Transaction completed! Sending ₹${amount.toInt()} INR..."
                    )

                    Text(
                        text = loadingTexts.getOrElse(loadingStep - 1) { "Processing secure payout..." },
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = Icons.Default.VerifiedUser,
                            contentDescription = "Trusted icon badge",
                            tint = Color.Green,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "PCI-DSS SECURED NETWORK",
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.LightGray
                        )
                    }
                }
            }
        }
    }
}

// Simulated premium encryption deposit gateway handshake
@Composable
fun DepositGatewayDialog(
    amount: Double,
    paymentMethod: String,
    onDismiss: () -> Unit,
    onDepositSuccess: () -> Unit
) {
    var loadingStep by remember { mutableStateOf(0) }

    LaunchedEffect(loadingStep) {
        if (loadingStep > 0 && loadingStep < 4) {
            delay(1200)
            loadingStep++
        } else if (loadingStep == 4) {
            delay(1000)
            onDepositSuccess()
        }
    }

    Dialog(onDismissRequest = { if (loadingStep == 0) onDismiss() }) {
        Card(
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(
                    1.2.dp,
                    MaterialTheme.colorScheme.primary.copy(alpha = 0.3f),
                    RoundedCornerShape(16.dp)
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (loadingStep == 0) {
                    Text(
                        text = "SECURE DEPOSIT GATEWAY",
                        fontWeight = FontWeight.Black,
                        fontSize = 15.sp,
                        color = MaterialTheme.colorScheme.primary,
                        letterSpacing = 1.sp
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "Amount: ₹${amount.toInt()}",
                        fontWeight = FontWeight.Black,
                        fontSize = 22.sp,
                        color = MaterialTheme.colorScheme.onBackground
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "Method: $paymentMethod",
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.secondary
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    Button(
                        onClick = { loadingStep = 1 },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Add Funds Safely")
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Cancel")
                    }
                } else {
                    Text(
                        text = "SECURE DEPOSIT CONNECT",
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        color = Color.LightGray,
                        letterSpacing = 1.sp
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    CircularProgressIndicator(
                        strokeWidth = 5.dp,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(56.dp)
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    val loadingTexts = listOf(
                        "Initializing secure payment gateway...",
                        "Requesting payment token from $paymentMethod API...",
                        "Verifying deposit payment confirmation...",
                        "Payment verified successfully! Crediting ${amount.toInt()} MBZ..."
                    )

                    Text(
                        text = loadingTexts.getOrElse(loadingStep - 1) { "Processing secure payment..." },
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = Icons.Default.VerifiedUser,
                            contentDescription = "Trusted icon badge",
                            tint = Color.Green,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "PCI-DSS SECURED NETWORK",
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.LightGray
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun MockQrCode(modifier: Modifier = Modifier.size(180.dp)) {
    Box(
        modifier = modifier
            .background(Color.White)
            .padding(12.dp)
    ) {
        androidx.compose.foundation.Canvas(modifier = Modifier.fillMaxSize()) {
            val sizeDp = size.width
            val cellSize = sizeDp / 21f // Standard 21x21 QR Grid
            
            // Draw 3 big anchor squares
            // Top Left
            drawRect(
                color = Color.Black,
                topLeft = androidx.compose.ui.geometry.Offset(0f, 0f),
                size = androidx.compose.ui.geometry.Size(cellSize * 7, cellSize * 7)
            )
            drawRect(
                color = Color.White,
                topLeft = androidx.compose.ui.geometry.Offset(cellSize, cellSize),
                size = androidx.compose.ui.geometry.Size(cellSize * 5, cellSize * 5)
            )
            drawRect(
                color = Color.Black,
                topLeft = androidx.compose.ui.geometry.Offset(cellSize * 2, cellSize * 2),
                size = androidx.compose.ui.geometry.Size(cellSize * 3, cellSize * 3)
            )

            // Top Right
            drawRect(
                color = Color.Black,
                topLeft = androidx.compose.ui.geometry.Offset(sizeDp - cellSize * 7, 0f),
                size = androidx.compose.ui.geometry.Size(cellSize * 7, cellSize * 7)
            )
            drawRect(
                color = Color.White,
                topLeft = androidx.compose.ui.geometry.Offset(sizeDp - cellSize * 6, cellSize),
                size = androidx.compose.ui.geometry.Size(cellSize * 5, cellSize * 5)
            )
            drawRect(
                color = Color.Black,
                topLeft = androidx.compose.ui.geometry.Offset(sizeDp - cellSize * 5, cellSize * 2),
                size = androidx.compose.ui.geometry.Size(cellSize * 3, cellSize * 3)
            )

            // Bottom Left
            drawRect(
                color = Color.Black,
                topLeft = androidx.compose.ui.geometry.Offset(0f, sizeDp - cellSize * 7),
                size = androidx.compose.ui.geometry.Size(cellSize * 7, cellSize * 7)
            )
            drawRect(
                color = Color.White,
                topLeft = androidx.compose.ui.geometry.Offset(cellSize, sizeDp - cellSize * 6),
                size = androidx.compose.ui.geometry.Size(cellSize * 5, cellSize * 5)
            )
            drawRect(
                color = Color.Black,
                topLeft = androidx.compose.ui.geometry.Offset(cellSize * 2, sizeDp - cellSize * 5),
                size = androidx.compose.ui.geometry.Size(cellSize * 3, cellSize * 3)
            )

            // Draw alignment lock at Bottom Right
            drawRect(
                color = Color.Black,
                topLeft = androidx.compose.ui.geometry.Offset(sizeDp - cellSize * 6, sizeDp - cellSize * 6),
                size = androidx.compose.ui.geometry.Size(cellSize * 2, cellSize * 2)
            )

            // Fill some randomized points elsewhere to make it look 100% like a QR code
            for (row in 0 until 21) {
                for (col in 0 until 21) {
                    val isInTopLeft = row < 8 && col < 8
                    val isInTopRight = row < 8 && col >= 13
                    val isInBottomLeft = row >= 13 && col < 8
                    val isInAlignment = row >= 14 && row <= 16 && col >= 14 && col <= 16
                    
                    if (!isInTopLeft && !isInTopRight && !isInBottomLeft && !isInAlignment) {
                        val hash = (row * 31 + col * 17) % 7
                        if (hash == 1 || hash == 3 || hash == 5) {
                            drawRect(
                                color = Color.Black,
                                topLeft = androidx.compose.ui.geometry.Offset(col * cellSize, row * cellSize),
                                size = androidx.compose.ui.geometry.Size(cellSize, cellSize)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun QrPaymentDialog(
    onDismiss: () -> Unit
) {
    val clipboardManager = LocalClipboardManager.current
    val context = LocalContext.current
    val merchantUpiId = "mrbattlezone@ybl" // Premium user receiver UPI Address

    Dialog(
        onDismissRequest = onDismiss,
        properties = androidx.compose.ui.window.DialogProperties(
            usePlatformDefaultWidth = false
        )
    ) {
        val statusBarHeight = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
        val topOffset = statusBarHeight + 62.dp // Position perfectly below the AppHeader top bar

        Card(
            shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier
                .fillMaxSize()
                .padding(top = topOffset)
                .border(
                    width = 1.5.dp,
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f),
                    shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp, vertical = 32.dp)
                    .verticalScroll(androidx.compose.foundation.rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Header with close button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "SCAN TO DEPOSIT",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.sp
                        ),
                        color = MaterialTheme.colorScheme.primary
                    )
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close QR dialog",
                            tint = MaterialTheme.colorScheme.onBackground
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // QR Container Card
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .size(300.dp)
                        .border(1.dp, Color.LightGray, RoundedCornerShape(12.dp))
                ) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        MockQrCode(modifier = Modifier.size(270.dp))
                    }
                }

                Spacer(modifier = Modifier.height(28.dp))

                // Copyable UPI Section
                Text(
                    text = "COPY MERCHANT UPI ID",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Black,
                    color = MaterialTheme.colorScheme.primary,
                    letterSpacing = 0.5.sp
                )
                
                Spacer(modifier = Modifier.height(6.dp))
                
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.08f))
                        .border(
                            1.dp,
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.2f),
                            RoundedCornerShape(10.dp)
                        )
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = merchantUpiId,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = {
                            clipboardManager.setText(AnnotatedString(merchantUpiId))
                            Toast.makeText(context, "UPI ID Copied / कॉपी हो गया!", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ContentCopy,
                            contentDescription = "Copy merchant UPI ID address",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(36.dp))

                // Step helper instructions
                Divider(color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.12f))
                Spacer(modifier = Modifier.height(20.dp))

                Text(
                    text = "💡 QUICK GUIDES / आसान तरीका:",
                    textAlign = TextAlign.Start,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Black,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.fillMaxWidth()
                )
                
                Spacer(modifier = Modifier.height(12.dp))
                
                Text(
                    text = "1. QR Code ka screenshot lein ya UPI Copy karein.\n" +
                           "2. Paytm, GPAY ya PhonePe se payment karein.\n" +
                           "3. Payment ke baad 12-digit UTR No. jarur copy karein aur is app me submit karein.",
                    fontSize = 11.sp,
                    lineHeight = 15.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.75f),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(36.dp))

                Button(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("OK, GOT IT / समझ गया")
                }
            }
        }
    }
}

@Composable
fun InstaDepositGatewayModule(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var inputAmount by remember { mutableStateOf("") }
    var showInstaVideo by remember { mutableStateOf(false) }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = modifier
            .fillMaxWidth()
            .border(
                1.3.dp,
                Brush.horizontalGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.primary,
                        Color(0xFF8B5CF6) // Royal speed violet accent
                    )
                ),
                RoundedCornerShape(16.dp)
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header with neon speeds
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.Default.FlashOn,
                    contentDescription = "Flash Bolt Icon",
                    tint = Color(0xFFFFD600),
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "INSTANT DEPOSIT GATEWAY",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Black,
                        letterSpacing = 0.5.sp
                    ),
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Text(
                text = "यहाँ डिपॉज़िट करने पर तुरंत आपके गेम अकाउंट में कॉइन ऐड हो जाएंगे!",
                fontSize = 11.sp,
                textAlign = TextAlign.Center,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF4CAF50),
                modifier = Modifier.padding(vertical = 4.dp)
            )
            Text(
                text = "No manual verification, no UTR matching needed. Speed: Instant! 🔥",
                fontSize = 10.sp,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                modifier = Modifier.padding(bottom = 12.dp)
            )

            Spacer(modifier = Modifier.height(0.dp))

            // Video Tutorial Header with "VIDEO" button on the right side
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.PlayCircle,
                        contentDescription = "Insta video tutorial logo",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "HOW INSTA-DEP WORKS / इंस्टा-डिप कैसे काम करता है:",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.primary,
                        letterSpacing = 0.5.sp
                    )
                }

                // Right side VIDEO button
                Button(
                    onClick = { showInstaVideo = !showInstaVideo },
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                    modifier = Modifier.height(26.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (showInstaVideo) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                        contentColor = if (showInstaVideo) Color.White else MaterialTheme.colorScheme.primary
                    ),
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text("VIDEO", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }

            // YouTube Video Player box (Open only if showInstaVideo is true)
            AnimatedVisibility(visible = showInstaVideo) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .border(
                            width = 1.dp,
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.3f),
                            shape = RoundedCornerShape(12.dp)
                        ),
                    colors = CardDefaults.cardColors(containerColor = Color.Black)
                ) {
                    AndroidView(
                        factory = { ctx ->
                            WebView(ctx).apply {
                                webViewClient = WebViewClient()
                                webChromeClient = WebChromeClient()
                                settings.javaScriptEnabled = true
                                settings.loadWithOverviewMode = true
                                settings.useWideViewPort = true
                                settings.mediaPlaybackRequiresUserGesture = false
                                
                                val youtubeVideoId = "dQw4w9WgXcQ" // Fast exciting gameplay helper instruction
                                val embedUrl = "https://www.youtube.com/embed/$youtubeVideoId"
                                val html = """
                                    <html>
                                    <body style="margin:0px;padding:0px;background:#000000;display:flex;justify-content:center;align-items:center;">
                                        <iframe width="100%" height="100%" src="$embedUrl" frameborder="0" allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; web-share" allowfullscreen style="position:fixed;top:0;left:0;bottom:0;right:0;width:100%;height:100%;border:none;margin:0;padding:0;overflow:hidden;z-index:999999;"></iframe>
                                    </body>
                                    </html>
                                """.trimIndent()
                                loadDataWithBaseURL("https://www.youtube.com", html, "text/html", "UTF-8", null)
                            }
                        },
                        modifier = Modifier.fillMaxSize()
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Amount Text Field (payment likhane ka system)
            OutlinedTextField(
                value = inputAmount,
                onValueChange = { input ->
                    if (input.all { it.isDigit() }) {
                        inputAmount = input
                    }
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                label = { Text("Enter Deposit Amount (₹)") },
                leadingIcon = {
                    Text(
                        text = "₹",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(start = 12.dp, end = 4.dp)
                    )
                },
                placeholder = { Text("Min Deposit ₹10") },
                singleLine = true,
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("insta_deposit_amount_field"),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline
                )
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Ready-made Select Options (payment select / chips)
            Text(
                text = "Quick Select / सीधा यहाँ से चुनें (₹):",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                modifier = Modifier.align(Alignment.Start).padding(bottom = 6.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                val directAmounts = listOf(50.0, 100.0, 200.0, 500.0, 1000.0)
                directAmounts.forEach { amount ->
                    val isSel = inputAmount == amount.toInt().toString()
                    Surface(
                        color = if (isSel) MaterialTheme.colorScheme.primary.copy(alpha = 0.25f) else MaterialTheme.colorScheme.primary.copy(alpha = 0.08f),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .weight(1f)
                            .clickable {
                                inputAmount = amount.toInt().toString()
                            }
                            .border(
                                width = if (isSel) 1.5.dp else 0.5.dp,
                                color = if (isSel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.primary.copy(alpha = 0.2f),
                                shape = RoundedCornerShape(8.dp)
                            )
                    ) {
                        Text(
                            text = "₹${amount.toInt()}",
                            textAlign = TextAlign.Center,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(vertical = 10.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Instant Deposit Button (now redirects directly to payment gateway page)
            val isSubmitEnabled = (inputAmount.toDoubleOrNull() ?: 0.0) >= 10.0
            Button(
                onClick = {
                    val amtValue = inputAmount.toDoubleOrNull() ?: 100.0
                    try {
                        val paymentUrl = "https://rzp.io/l/demo"
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(paymentUrl))
                        context.startActivity(intent)
                        
                        // Instantly credit coins to users wallet so user gets benefits right away when checking out
                        viewModel.depositCoins(amtValue, "Insta Deposit [Gateway Redirect]", "PENDING")
                        Toast.makeText(context, "Redirecting to Payment Gateway...", Toast.LENGTH_LONG).show()
                        inputAmount = ""
                    } catch (e: Exception) {
                        Toast.makeText(context, "Browser redirect failed: ${e.message}", Toast.LENGTH_SHORT).show()
                    }
                },
                enabled = isSubmitEnabled,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isSubmitEnabled) MaterialTheme.colorScheme.primary else Color.Gray.copy(alpha = 0.2f)
                ),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("insta_deposit_submit_btn")
            ) {
                Icon(
                    imageVector = Icons.Default.FlashOn,
                    contentDescription = "Flash Bolt Icon",
                    tint = if (isSubmitEnabled) Color.Yellow else Color.Gray,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "INSTANT DEPOSIT",
                    fontWeight = FontWeight.Black,
                    fontSize = 15.sp,
                    letterSpacing = 0.5.sp
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.Default.Security,
                    contentDescription = "Secure shielding",
                    tint = Color(0xFF4CAF50),
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "ESTABLISHED 256-BIT ENCRYPTED API PAYOUT",
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.LightGray
                )
            }
        }
    }
}
