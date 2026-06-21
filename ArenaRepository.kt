package com.example.data.repository

import com.example.data.db.UserDao
import com.example.data.db.TournamentDao
import com.example.data.db.RegistrationDao
import com.example.data.db.TransactionDao
import com.example.data.db.NotificationDao
import com.example.data.db.GameBoxDao
import com.example.data.model.Notification
import com.example.data.model.Registration
import com.example.data.model.Tournament
import com.example.data.model.Transaction
import com.example.data.model.User
import com.example.data.model.GameBox
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow

class ArenaRepository(
    private val userDao: UserDao,
    private val tournamentDao: TournamentDao,
    private val registrationDao: RegistrationDao,
    private val transactionDao: TransactionDao,
    private val notificationDao: NotificationDao,
    private val gameBoxDao: GameBoxDao
) {
    val userFlow: Flow<User?> = userDao.getUserFlow()
    val tournamentsFlow: Flow<List<Tournament>> = tournamentDao.getAllTournamentsFlow()
    val transactionsFlow: Flow<List<Transaction>> = transactionDao.getAllTransactionsFlow()
    val notificationsFlow: Flow<List<Notification>> = notificationDao.getAllNotificationsFlow()
    val registeredTournamentIdsFlow: Flow<List<Int>> = registrationDao.getRegisteredTournamentIdsFlow()
    val allGameBoxesFlow: Flow<List<GameBox>> = gameBoxDao.getAllGameBoxesFlow()
    val registrationsFlow: Flow<List<Registration>> = registrationDao.getRegistrationsFlow()

    fun getGameBoxesFlow(gameName: String): Flow<List<GameBox>> = gameBoxDao.getGameBoxesFlow(gameName)

    suspend fun getUser(): User? = userDao.getUser()

    suspend fun getRegistration(tournamentId: Int): Registration? {
        val user = userDao.getUser() ?: return null
        return registrationDao.getRegistration(user.id, tournamentId)
    }

    suspend fun updateTheme(newTheme: String) {
        userDao.updateTheme(newTheme)
    }

    suspend fun updateUser(gamerTag: String, name: String) {
        val user = userDao.getUser() ?: User()
        userDao.insertUser(user.copy(gamerTag = gamerTag, name = name))
    }

    suspend fun updateAppUsername(appUsername: String) {
        val user = userDao.getUser() ?: User()
        userDao.insertUser(user.copy(appUsername = appUsername))
    }

    suspend fun updateUserAvatar(avatarUrl: String) {
        val user = userDao.getUser() ?: User()
        userDao.insertUser(user.copy(avatarUrl = avatarUrl))
    }

    suspend fun updatePremiumUnlocked(unlocked: Boolean) {
        val user = userDao.getUser() ?: User()
        userDao.insertUser(user.copy(premiumUnlocked = unlocked))
    }

    suspend fun depositCoins(amount: Double, paymentMethod: String, status: String = "SUCCESS") {
        // ₹1 = 1 MBZ Coin conversion rate
        val coinsAdded = amount
        if (status == "SUCCESS") {
            val user = userDao.getUser()
            if (user != null) {
                userDao.insertUser(
                    user.copy(
                        depositBalance = user.depositBalance + coinsAdded,
                        coins = user.coins + coinsAdded
                    )
                )
            }
        }
        
        // Record deposit transaction
        transactionDao.insertTransaction(
            Transaction(
                amount = amount,
                coinsAdded = coinsAdded,
                paymentMethod = paymentMethod,
                status = status
            )
        )

        // Create notification
        if (status == "SUCCESS") {
            insertNotification(
                title = "Deposit Successful 💳",
                message = "Added $coinsAdded MBZ Coins to your wallet via $paymentMethod."
            )
        } else if (status == "PENDING") {
            insertNotification(
                title = "Deposit Pending ⏳",
                message = "Your deposit of ₹$amount INR via $paymentMethod is pending verification."
            )
        }
    }

    suspend fun updateTransactionStatus(txnId: Int, newStatus: String) {
        val txn = transactionDao.getTransactionById(txnId) ?: return
        if (txn.status.uppercase() == "PENDING") {
            val updatedTxn = txn.copy(status = newStatus)
            transactionDao.insertTransaction(updatedTxn)
            
            if (newStatus == "SUCCESS") {
                val user = userDao.getUser()
                if (user != null) {
                    userDao.insertUser(
                        user.copy(
                            depositBalance = user.depositBalance + txn.coinsAdded,
                            coins = user.coins + txn.coinsAdded
                        )
                    )
                }
                insertNotification(
                    title = "Deposit Approved 💳",
                    message = "Added ${txn.coinsAdded} MBZ Coins to your wallet via ${txn.paymentMethod}."
                )
            } else if (newStatus == "FAIL" || newStatus == "FAILED") {
                insertNotification(
                    title = "Deposit Cancelled/Failed ❌",
                    message = "Deposit of ₹${txn.amount} INR via ${txn.paymentMethod} has failed/cancelled."
                )
            }
        }
    }

    suspend fun withdrawCoins(amount: Double, upiId: String, paymentMethod: String) {
        val user = userDao.getUser()
        if (user != null) {
            userDao.insertUser(
                user.copy(
                    winningBalance = (user.winningBalance - amount).coerceAtLeast(0.0),
                    coins = (user.coins - amount).coerceAtLeast(0.0)
                )
            )
        }
        
        // Record withdrawal transaction
        transactionDao.insertTransaction(
            Transaction(
                amount = amount,
                coinsAdded = -amount,
                paymentMethod = "Withdraw via $paymentMethod ($upiId)",
                status = "SUCCESS"
            )
        )

        // Create notification
        insertNotification(
            title = "Withdrawal Successful 💸",
            message = "Withdrawn ₹$amount INR to your $paymentMethod UPI ($upiId)."
        )
    }

    suspend fun addWinningCoins(amount: Double) {
        val user = userDao.getUser()
        if (user != null) {
            userDao.insertUser(
                user.copy(
                    winningBalance = user.winningBalance + amount,
                    coins = user.coins + amount
                )
            )
            // Record deposit/winning transaction
            transactionDao.insertTransaction(
                Transaction(
                    amount = amount,
                    coinsAdded = amount,
                    paymentMethod = "Match Winnings (Simulated)",
                    status = "SUCCESS"
                )
            )
            insertNotification(
                title = "Match Victory! 🏆",
                message = "Earned $amount MBZ Winnings for winning the battle! Added to your withdrawal balance."
            )
        }
    }

    suspend fun registerForTournament(tournamentId: Int, gamerTag: String, selectedSlot: Int): RegistrationResult {
        val user = userDao.getUser() ?: return RegistrationResult.Error("User session not found")
        val tournament = tournamentDao.getTournament(tournamentId) ?: return RegistrationResult.Error("Match description not found")

        if (registrationDao.isUserRegistered(user.id, tournamentId) > 0) {
            return RegistrationResult.Error("You are already registered for this tournament!")
        }

        if (user.coins < tournament.fee) {
            return RegistrationResult.Error("Insufficient balance! Please deposit MBZ Coins in your Wallet.")
        }

        // Deduct premium coins from deposit balance first, overflow to winning balance
        val fee = tournament.fee
        val updatedUser = if (user.depositBalance >= fee) {
            user.copy(
                depositBalance = user.depositBalance - fee,
                coins = user.coins - fee
            )
        } else {
            val overflow = fee - user.depositBalance
            user.copy(
                depositBalance = 0.0,
                winningBalance = (user.winningBalance - overflow).coerceAtLeast(0.0),
                coins = (user.coins - fee).coerceAtLeast(0.0)
            )
        }
        userDao.insertUser(updatedUser)

        // Record registration
        registrationDao.insertRegistration(
            Registration(
                userId = user.id,
                tournamentId = tournamentId,
                registeredGamerTag = gamerTag,
                selectedSlot = selectedSlot
            )
        )

        // Increment tournament filled slots
        tournamentDao.incrementFilledSlots(tournamentId)

        // Create transaction of type payment (negative coin action)
        transactionDao.insertTransaction(
            Transaction(
                amount = 0.0,
                coinsAdded = -tournament.fee,
                paymentMethod = "Wallet Deduction",
                status = "SUCCESS"
            )
        )

        // Create notification
        insertNotification(
            title = "Registered Successfully 🏆",
            message = "You joined '${tournament.title}' on '${tournament.gameName}'. High scores await!"
        )

        return RegistrationResult.Success
    }

    suspend fun scheduleMatch(tournament: Tournament) {
        tournamentDao.insertTournament(tournament)
        
        insertNotification(
            title = "🔥 New Match Scheduled!",
            message = "${tournament.gameName}: '${tournament.title}' is open now for registration. Entry: ${tournament.fee} MBZ!"
        )
    }

    suspend fun randomizeTournamentSlots() {
        val tournaments = tournamentDao.getAllTournamentsFlow().first()
        tournaments.forEach { tourney ->
            val randomIncrement = (1..5).random()
            val updatedFilled = (tourney.filledSlots + randomIncrement).coerceAtMost(tourney.maxSlots - 5)
            val updatedTourney = tourney.copy(filledSlots = updatedFilled)
            tournamentDao.insertTournament(updatedTourney)
        }
    }

    suspend fun insertNotification(title: String, message: String, type: String = "GENERAL") {
        notificationDao.insertNotification(
            Notification(title = title, message = message, type = type)
        )
    }

    suspend fun markAllNotificationsAsRead() {
        notificationDao.markAllAsRead()
    }

    suspend fun clearAllNotifications() {
        notificationDao.clearAllNotifications()
    }

    // Seeding logic to populate default profile and tournaments
    suspend fun seedDatabaseIfEmpty() {
        // Seed default profile with ample coins to test registration
        val user = userDao.getUser()
        if (user == null) {
            userDao.insertUser(
                User(
                    id = 1,
                    name = "MRBATTLEZONE",
                    gamerTag = "aabasahofal",
                    appUsername = "MRBATTLEZONE",
                    coins = 500.0, // Default 500 MBZ coins for testing
                    depositBalance = 300.0,
                    winningBalance = 200.0,
                    wins = 12,
                    kills = 89,
                    level = 15,
                    currentTheme = "BattleRoyal" // default customized theme
                )
            )
        } else if (user.coins < 50.0) {
            // Replenish just in case coins were spent during live testing
            userDao.insertUser(
                user.copy(
                    depositBalance = user.depositBalance + (500.0 - user.coins),
                    coins = 500.0
                )
            )
        }

        // Seed customizable GameBoxes independently of tournaments table so it always updates on first run
        val currentBoxes = gameBoxDao.getAllGameBoxesFlow().first()
        if (currentBoxes.isEmpty() || currentBoxes.size < 30) {
            gameBoxDao.clearAllGameBoxes()
            val boxesAvailable = mutableListOf<GameBox>()
            val demoImageUrl = "https://i.postimg.cc/Y0Ybh6cN/586697684.jpg"

            val freeFireNames = listOf("FREE FIRE MAX")
            for (ffName in freeFireNames) {
                for (i in 1..24) {
                    boxesAvailable.add(
                        GameBox(
                            gameName = ffName,
                            imageUrl = demoImageUrl,
                            title = "FF MOD CONTEST $i",
                            subtitle = "Join battle #$i now"
                        )
                    )
                }
            }

            val otherGames = listOf(
                "BGMI",
                "CALL OF DUTY",
                "SCARFALL 2.0",
                "PRIME RUSH",
                "CLASH ROYALE",
                "ASPHALT 9",
                "VALORANT MOBILE"
            )
            for (game in otherGames) {
                for (i in 1..4) {
                    boxesAvailable.add(
                        GameBox(
                            gameName = game,
                            imageUrl = demoImageUrl,
                            title = "$game MODE CONTEST $i",
                            subtitle = "Special $game map v$i"
                        )
                    )
                }
            }

            for (box in boxesAvailable) {
                gameBoxDao.insertGameBox(box)
            }
        }

        // Seed tournaments/matches if empty
        val currentTournaments = tournamentDao.getAllTournamentsFlow().first()
        if (currentTournaments.isEmpty()) {
            val demoImageUrl = "https://i.postimg.cc/Y0Ybh6cN/586697684.jpg"
            val getImagesForGame = { game: String ->
                when (game.uppercase().trim()) {
                    "FREE FIRE MAX" -> Pair("https://i.postimg.cc/mR07GndN/freefire-sq.jpg", "https://i.postimg.cc/Y0Ybh6cN/586697684.jpg")
                    "BGMI" -> Pair("https://i.postimg.cc/gJkR0Vct/bgmi-square.jpg", "https://i.postimg.cc/g0KtcWsh/bgmi-banner.jpg")
                    "CALL OF DUTY" -> Pair("https://i.postimg.cc/vH8vPrrT/cod-sq.jpg", "https://i.postimg.cc/d16RzTfb/cod-lg.jpg")
                    "SCARFALL 2.0" -> Pair("https://i.postimg.cc/Wb7F78r4/scarfall-sq.jpg", "https://i.postimg.cc/MKq6Gsnm/scarfall-lg.jpg")
                    "PRIME RUSH" -> Pair("https://i.postimg.cc/FHBVdfC5/primerush-square.jpg", "https://i.postimg.cc/sXfXg6X3/primerush-banner.jpg")
                    else -> Pair("https://i.postimg.cc/mR07GndN/freefire-sq.jpg", "https://i.postimg.cc/Y0Ybh6cN/586697684.jpg")
                }
            }
            val matchTemplates = mutableListOf<Tournament>()

            // 1. Seed exactly 10 matches for FREE FIRE MAX -> FF MOD CONTEST 1 (1 mod = 10 matches)
            val ffMaps = listOf("Bermuda", "Purgatory", "Kalahari", "Alpine", "Ne锻炼", "Bermuda Remaster", "Nexterra", "Outer Island", "Cyberland", "Dust City")
            val ffModes = listOf("Squad Classic", "Duo Clash Squad", "Solo Battle Royale", "Squad Rush Hour", "Solo Gun King", "Squad Bomb Squad", "Duo Lone Wolf", "Squad Fatal Blade", "Solo Rampage", "Squad Zombie Invasion")
            for (i in 1..10) {
                val matchId = 6000 + i
                val entryFee = 10.0 + (i * 2)
                val pool = 500.0 + (i * 100)
                val matchStatus = when (i) {
                    7, 8 -> "Live"
                    9, 10 -> "Completed"
                    else -> "Upcoming"
                }
                val imgs = getImagesForGame("FREE FIRE MAX")
                matchTemplates.add(
                    Tournament(
                        id = matchId,
                        title = "FF BATTLE CHAMPIONS EVENT #$i",
                        gameName = "FREE FIRE MAX",
                        fee = entryFee,
                        prizePool = pool,
                        dateTime = "Today at 0${(i % 12) + 1}:30 PM",
                        maxSlots = 50 + (i * 5),
                        filledSlots = 10 + (i * 2),
                        description = "Official MRWARRIOR sponsored tournament #$i for FF MOD CONTEST 1. Pure survival guidelines, no teaming allowed. Join with your custom room details.",
                        status = matchStatus,
                        modeTitle = "FF MOD CONTEST 1",
                        box1Text = ffMaps[(i - 1) % ffMaps.size].uppercase(),
                        box2Text = ffModes[(i - 1) % ffModes.size].uppercase(),
                        box3Text = "TPP S$i ROUND",
                        box4Text = "PRIZES ▾",
                        smallImageUrl = imgs.first,
                        detailImageUrl = imgs.second,
                        prizeListString = "1st: ${pool * 0.5} MBZ,2nd: ${pool * 0.3} MBZ,3rd: ${pool * 0.2} MBZ,4th-10th: 15 MBZ"
                    )
                )
            }
 
            // 2. Seed exactly 1 match for every other FREE FIRE MAX mode (FF MOD CONTEST 2 to 24)
            for (i in 2..24) {
                val matchId = 7000 + i
                val imgs = getImagesForGame("FREE FIRE MAX")
                matchTemplates.add(
                    Tournament(
                        id = matchId,
                        title = "FF SQUAD CONTEST v$i",
                        gameName = "FREE FIRE MAX",
                        fee = 15.0,
                        prizePool = 500.0,
                        dateTime = "Tomorrow at 08:30 PM",
                        maxSlots = 100,
                        filledSlots = 18,
                        description = "Standard mode contest match for FF MOD CONTEST $i. Fully dynamic combat, win cash prizes credited directly to your MBZ wallet.",
                        status = "Upcoming",
                        modeTitle = "FF MOD CONTEST $i",
                        box1Text = "KALAHARI",
                        box2Text = "SQUAD TDM",
                        box3Text = "TPP SPECIAL",
                        box4Text = "PRIZES ▾",
                        smallImageUrl = imgs.first,
                        detailImageUrl = imgs.second,
                        prizeListString = "1st: 250 MBZ,2nd: 150 MBZ,3rd: 100 MBZ"
                    )
                )
            }

            // 3. Seed exactly 1 match for each mode of BGMI, COD, SCARFALL 2.0, PRIME RUSH, etc.
            val otherGames = listOf(
                "BGMI",
                "CALL OF DUTY",
                "SCARFALL 2.0",
                "PRIME RUSH",
                "CLASH ROYALE",
                "ASPHALT 9",
                "VALORANT MOBILE"
            )
            val otherMaps = mapOf(
                "BGMI" to listOf("Erangel", "Miramar", "Sanhok", "Vikendi"),
                "CALL OF DUTY" to listOf("Nuketown", "Crash", "Crossfire", "Hijacked"),
                "SCARFALL 2.0" to listOf("Falcon Crag", "River Side", "Delta City", "Snow Peak"),
                "PRIME RUSH" to listOf("Chrome City", "Neon Plaza", "Retro Lane", "Apex Arena"),
                "CLASH ROYALE" to listOf("Arena 1", "Arena 2", "Arena 3", "Arena 4"),
                "ASPHALT 9" to listOf("San Francisco", "Rome", "Shanghai", "Cairo"),
                "VALORANT MOBILE" to listOf("Bind", "Haven", "Split", "Ascent")
            )
            for (game in otherGames) {
                val maps = otherMaps[game] ?: listOf("Default Map")
                for (i in 1..4) {
                    val matchId = 8000 + game.hashCode().coerceAtLeast(0) % 5000 + (i * 20)
                    val mapName = maps[(i - 1) % maps.size].uppercase()
                    val modeText = when (game) {
                        "BGMI" -> "CLASSIC SQUAD"
                        "CALL OF DUTY" -> "BOMB DEFUSE"
                        "SCARFALL 2.0" -> "SOLO SURVIVOR"
                        "PRIME RUSH" -> "BLITZ RUSH"
                        else -> "1v1 BATTLE"
                    }
                    val imgs = getImagesForGame(game)
                    matchTemplates.add(
                        Tournament(
                             id = matchId,
                             title = "$game ULTIMATE SHOWDOWN v$i",
                             gameName = game,
                             fee = 10.0,
                             prizePool = 400.0,
                             dateTime = "June ${8 + i} at 07:00 PM",
                             maxSlots = 100,
                             filledSlots = 25,
                             description = "High stakes $game dynamic tournament for $game MODE CONTEST $i. Get ready to rise above the challenge and claim top rankings.",
                             status = "Upcoming",
                             modeTitle = "$game MODE CONTEST $i",
                             box1Text = mapName,
                             box2Text = modeText,
                             box3Text = "TPP FPP HYBRID",
                             box4Text = "PRIZES ▾",
                             smallImageUrl = imgs.first,
                             detailImageUrl = imgs.second,
                             prizeListString = "1st: 200 MBZ,2nd: 120 MBZ,3rd: 80 MBZ"
                        )
                    )
                }
            }

            for (tournament in matchTemplates) {
                tournamentDao.insertTournament(tournament)
            }

            // Seed additional high-quality upcoming and result tournaments explicitly for the user
            val explicitTournaments = listOf(
                Tournament(
                    id = 9501,
                    title = "BGMI CLAN CHALLENGE: SPECIAL SQUAD",
                    gameName = "BGMI",
                    fee = 15.0,
                    prizePool = 600.0,
                    dateTime = "Today at 09:30 PM",
                    maxSlots = 100,
                    filledSlots = 45,
                    description = "Exclusive BGMI registration tournament with high stakes clan challenge criteria. Only players above level 50 can join.",
                    status = "Upcoming",
                    modeTitle = "BGMI MODE CONTEST 1",
                    box1Text = "ERANGEL",
                    box2Text = "SQUAD TPP",
                    box3Text = "TPP NO EMULATOR",
                    box4Text = "PRIZES ▾",
                    smallImageUrl = demoImageUrl,
                    prizeListString = "1st: 300 MBZ,2nd: 180 MBZ,3rd: 120 MBZ"
                ),
                Tournament(
                    id = 9502,
                    title = "COD SQUAD WARFARE - ULTRA RESULTS",
                    gameName = "CALL OF DUTY",
                    fee = 20.0,
                    prizePool = 800.0,
                    dateTime = "Yesterday at 04:00 PM",
                    maxSlots = 60,
                    filledSlots = 60,
                    description = "This major tournament was completed yesterday. Check out the leaderboard records or stats menu to see premium performances.",
                    status = "Completed",
                    modeTitle = "CALL OF DUTY MODE CONTEST 1",
                    box1Text = "NUKETOWN",
                    box2Text = "DOMINATION SQUAD",
                    box3Text = "FPP EXTREME",
                    box4Text = "PRIZES ▾",
                    smallImageUrl = demoImageUrl,
                    prizeListString = "1st: 400 MBZ,2nd: 240 MBZ,3rd: 160 MBZ"
                ),
                Tournament(
                    id = 9503,
                    title = "BGMI PRO TOUR - PAST GLORY RESULT",
                    gameName = "BGMI",
                    fee = 10.0,
                    prizePool = 500.0,
                    dateTime = "2 Days Ago at 08:00 PM",
                    maxSlots = 100,
                    filledSlots = 100,
                    description = "Completed elite tier battle. Winners have been credited successfully in real-time. Team MRWARRIOR keeps the fairplay active.",
                    status = "Completed",
                    modeTitle = "BGMI MODE CONTEST 1",
                    box1Text = "SANHOK",
                    box2Text = "SQUAD CLASSIC",
                    box3Text = "TPP PRO ONLY",
                    box4Text = "PRIZES ▾",
                    smallImageUrl = demoImageUrl,
                    prizeListString = "1st: 250 MBZ,2nd: 150 MBZ,3rd: 100 MBZ"
                ),
                Tournament(
                    id = 9504,
                    title = "FF ACCELERATOR CHALLENGE UNLIMITED",
                    gameName = "FREE FIRE MAX",
                    fee = 12.0,
                    prizePool = 450.0,
                    dateTime = "Tomorrow at 03:00 PM",
                    maxSlots = 80,
                    filledSlots = 14,
                    description = "Accelerated tactical combat event for Free Fire Max players. No restrictions on characters or weapons. Emulators disabled.",
                    status = "Upcoming",
                    modeTitle = "FF MOD CONTEST 1",
                    box1Text = "ALPINE",
                    box2Text = "SOLO BATTLE",
                    box3Text = "FPP SURVIVAL",
                    box4Text = "PRIZES ▾",
                    smallImageUrl = demoImageUrl,
                    prizeListString = "1st: 200 MBZ,2nd: 130 MBZ,3rd: 120 MBZ"
                ),
                Tournament(
                    id = 9505,
                    title = "BGMI ROYAL FESTIVAL CHAMPIONSHIP",
                    gameName = "BGMI",
                    fee = 18.0,
                    prizePool = 750.0,
                    dateTime = "June 15 at 08:00 PM",
                    maxSlots = 100,
                    filledSlots = 68,
                    description = "A majestic royal-themed championship for BGMI. Enjoy high-stakes tactical squad fights under premium server configurations.",
                    status = "Upcoming",
                    modeTitle = "BGMI MODE CONTEST 1",
                    box1Text = "ERANGEL",
                    box2Text = "SQUAD MOBILE",
                    box3Text = "TPP NO HACKS",
                    box4Text = "PRIZES ▾",
                    smallImageUrl = demoImageUrl,
                    prizeListString = "1st: 350 MBZ,2nd: 250 MBZ,3rd: 150 MBZ"
                ),
                Tournament(
                    id = 9506,
                    title = "FREE FIRE KNOCKOUT SPECIAL",
                    gameName = "FREE FIRE MAX",
                    fee = 10.0,
                    prizePool = 350.0,
                    dateTime = "June 16 at 02:00 PM",
                    maxSlots = 80,
                    filledSlots = 20,
                    description = "Quick elimination match for all skill tiers. Secure active kills to gain maximum sub-bonuses directly.",
                    status = "Upcoming",
                    modeTitle = "FF MOD CONTEST 1",
                    box1Text = "KALAHARI",
                    box2Text = "DUO CLASSIC",
                    box3Text = "TPP SURVIVAL",
                    box4Text = "PRIZES ▾",
                    smallImageUrl = demoImageUrl,
                    prizeListString = "1st: 180 MBZ,2nd: 100 MBZ,3rd: 70 MBZ"
                ),
                Tournament(
                    id = 9507,
                    title = "BGMI PRO LEAGUE RESULT [COMPLETED]",
                    gameName = "BGMI",
                    fee = 25.0,
                    prizePool = 1000.0,
                    dateTime = "3 Days Ago at 09:30 PM",
                    maxSlots = 100,
                    filledSlots = 100,
                    description = "Elite level BGMI tournament. Checked and closed on June 5. Leaderboard details have been completely validated.",
                    status = "Completed",
                    modeTitle = "BGMI MODE CONTEST 1",
                    box1Text = "MIRAMAR",
                    box2Text = "SQUAD PRO",
                    box3Text = "TPP EXTREME",
                    box4Text = "PRIZES ▾",
                    smallImageUrl = demoImageUrl,
                    prizeListString = "1st: 500 MBZ,2nd: 300 MBZ,3rd: 200 MBZ"
                ),
                Tournament(
                    id = 9508,
                    title = "FF DIWALI CLASH CRITICAL [COMPLETED]",
                    gameName = "FREE FIRE MAX",
                    fee = 15.0,
                    prizePool = 500.0,
                    dateTime = "4 Days Ago at 05:00 PM",
                    maxSlots = 100,
                    filledSlots = 100,
                    description = "Special completed match with intense survival gunplay. All rewards distributed successfully inside users wallet files.",
                    status = "Completed",
                    modeTitle = "FF MOD CONTEST 1",
                    box1Text = "BERMUDA",
                    box2Text = "SQUAD MAX",
                    box3Text = "FPP SKILL",
                    box4Text = "PRIZES ▾",
                    smallImageUrl = demoImageUrl,
                    prizeListString = "1st: 250 MBZ,2nd: 150 MBZ,3rd: 100 MBZ"
                )
            )

            for (tournament in explicitTournaments) {
                val imgs = getImagesForGame(tournament.gameName)
                val updatedTournament = tournament.copy(
                    smallImageUrl = imgs.first,
                    detailImageUrl = imgs.second
                )
                tournamentDao.insertTournament(updatedTournament)
            }

            // Record registrations for live and completed matches to demo the ongoing and result states
            registrationDao.insertRegistration(
                Registration(
                    userId = 1,
                    tournamentId = 6007,
                    registeredGamerTag = "aabasahofal",
                    selectedSlot = 15
                )
            )
            registrationDao.insertRegistration(
                Registration(
                    userId = 1,
                    tournamentId = 6009,
                    registeredGamerTag = "aabasahofal",
                    selectedSlot = 24
                )
            )
            registrationDao.insertRegistration(
                Registration(
                    userId = 1,
                    tournamentId = 9502,
                    registeredGamerTag = "aabasahofal",
                    selectedSlot = 12
                )
            )
            registrationDao.insertRegistration(
                Registration(
                    userId = 1,
                    tournamentId = 9503,
                    registeredGamerTag = "aabasahofal",
                    selectedSlot = 42
                )
            )

            // Seed beautiful demo notifications for Offer, Alert, and General types
            notificationDao.insertNotification(
                Notification(
                    title = "BGMI Squad Cup Starts in 15 Min! ⚠️",
                    message = "Hurry up! Classic Erangel Squad Tournament registration is closing. Huge prize pool!",
                    type = "ALERT"
                )
            )
            notificationDao.insertNotification(
                Notification(
                    title = "50% Extra Coins Special Offer! 🎁",
                    message = "Redeem 50% extra MBZ coins on all Google Pay and UPI deposits today. Limited period!",
                    type = "OFFER"
                )
            )
            notificationDao.insertNotification(
                Notification(
                    title = "Welcome to Arena! 🎉",
                    message = "Ready for the battle? Schedule a match, deposit coins, and claim victory!",
                    type = "GENERAL"
                )
            )
            notificationDao.insertNotification(
                Notification(
                    title = "Theme Selector Active 🎨",
                    message = "Switch between Light, Dark, Battle Royal and MrWarriorArena theme levels in your Profile!",
                    type = "GENERAL"
                )
            )
        }
    }
}

sealed interface RegistrationResult {
    object Success : RegistrationResult
    data class Error(val message: String) : RegistrationResult
}
