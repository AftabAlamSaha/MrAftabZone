package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class User(
    @PrimaryKey val id: Int = 1,
    val name: String = "MRBATTLEZONE",
    val gamerTag: String = "aabasahofal",
    val appUsername: String = "MRBATTLEZONE",
    val coins: Double = 500.0, // Total MBZ balance shown in image (depositBalance + winningBalance)
    val depositBalance: Double = 300.0, // Stable deposit balance
    val winningBalance: Double = 200.0, // Match earnings/winnings balance (withdrawable)
    val wins: Int = 12,
    val kills: Int = 89,
    val level: Int = 15,
    val currentTheme: String = "Dark", // "Light", "Dark", "BattleRoyal", "MrWarriorArena"
    val avatarUrl: String = "https://i.postimg.cc/Jz4Px4Xn/Picsart-26-05-31-10-16-19-144.png",
    val premiumUnlocked: Boolean = false
)

@Entity(tableName = "tournaments")
data class Tournament(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val gameName: String, // e.g. "FREE FIRE MAX", "BGMI", "CALL OF DUTY", "SCARFALL 2.0", "PRIME RUSH"
    val fee: Double,
    val prizePool: Double,
    val dateTime: String, // e.g., "Today at 08:30 PM"
    val maxSlots: Int = 100,
    val filledSlots: Int = 0,
    val description: String = "Ultimate Battle Royal Match. Win prizes and absolute glory!",
    val status: String = "Upcoming", // "Upcoming", "Live", "Completed"
    val modeTitle: String = "",
    val box1Text: String = "",
    val box2Text: String = "",
    val box3Text: String = "",
    val box4Text: String = "",
    val smallImageUrl: String = "",
    val detailImageUrl: String = "",
    val prizeListString: String = "1st: 250 MBZ,2nd: 150 MBZ,3rd: 100 MBZ",
    val roomId: String = "",
    val roomPassword: String = "",
    val roomCredentialsAvailable: Boolean = false
)

@Entity(tableName = "registrations")
data class Registration(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userId: Int,
    val tournamentId: Int,
    val registeredGamerTag: String,
    val selectedSlot: Int = 0,
    val registeredAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "transactions")
data class Transaction(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userId: Int = 1,
    val amount: Double,
    val coinsAdded: Double,
    val paymentMethod: String, // "GPay", "Paytm", "UPI", "Card"
    val status: String = "SUCCESS", // "SUCCESS", "PENDING"
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "notifications")
data class Notification(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val message: String,
    val timestamp: Long = System.currentTimeMillis(),
    val isRead: Boolean = false,
    val type: String = "GENERAL",
    val tournamentId: Int = 0
)

@Entity(tableName = "game_boxes")
data class GameBox(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val gameName: String,
    val imageUrl: String,
    val title: String = "",
    val subtitle: String = ""
)
