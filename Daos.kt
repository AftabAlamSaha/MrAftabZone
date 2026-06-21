package com.example.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.Notification
import com.example.data.model.Registration
import com.example.data.model.Tournament
import com.example.data.model.Transaction
import com.example.data.model.User
import com.example.data.model.GameBox
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Query("SELECT * FROM users WHERE id = :userId LIMIT 1")
    fun getUserFlow(userId: Int = 1): Flow<User?>

    @Query("SELECT * FROM users WHERE id = :userId LIMIT 1")
    suspend fun getUser(userId: Int = 1): User?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: User)

    @Update
    suspend fun updateUser(user: User)

    @Query("UPDATE users SET depositBalance = depositBalance + :addedCoins, coins = coins + :addedCoins WHERE id = :userId")
    suspend fun addCoins(addedCoins: Double, userId: Int = 1)

    @Query("UPDATE users SET depositBalance = depositBalance - :deductedCoins, coins = coins - :deductedCoins WHERE id = :userId")
    suspend fun deductCoins(deductedCoins: Double, userId: Int = 1)

    @Query("UPDATE users SET currentTheme = :newTheme WHERE id = :userId")
    suspend fun updateTheme(newTheme: String, userId: Int = 1)
}

@Dao
interface TournamentDao {
    @Query("SELECT * FROM tournaments ORDER BY id DESC")
    fun getAllTournamentsFlow(): Flow<List<Tournament>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTournament(tournament: Tournament): Long

    @Query("UPDATE tournaments SET filledSlots = filledSlots + 1 WHERE id = :tournamentId")
    suspend fun incrementFilledSlots(tournamentId: Int)

    @Query("SELECT * FROM tournaments WHERE id = :tournamentId LIMIT 1")
    suspend fun getTournament(tournamentId: Int): Tournament?
}

@Dao
interface RegistrationDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRegistration(registration: Registration): Long

    @Query("SELECT * FROM registrations WHERE userId = :userId")
    fun getRegistrationsFlow(userId: Int = 1): Flow<List<Registration>>

    @Query("SELECT tournamentId FROM registrations WHERE userId = :userId")
    fun getRegisteredTournamentIdsFlow(userId: Int = 1): Flow<List<Int>>
    
    @Query("SELECT COUNT(*) FROM registrations WHERE userId = :userId AND tournamentId = :tournamentId")
    suspend fun isUserRegistered(userId: Int, tournamentId: Int): Int

    @Query("SELECT * FROM registrations WHERE userId = :userId AND tournamentId = :tournamentId LIMIT 1")
    suspend fun getRegistration(userId: Int, tournamentId: Int): Registration?
}

@Dao
interface TransactionDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(transaction: Transaction): Long

    @Query("SELECT * FROM transactions WHERE userId = :userId ORDER BY timestamp DESC")
    fun getAllTransactionsFlow(userId: Int = 1): Flow<List<Transaction>>

    @Query("SELECT * FROM transactions WHERE id = :txnId LIMIT 1")
    suspend fun getTransactionById(txnId: Int): Transaction?
}

@Dao
interface NotificationDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotification(notification: Notification): Long

    @Query("SELECT * FROM notifications ORDER BY timestamp DESC")
    fun getAllNotificationsFlow(): Flow<List<Notification>>

    @Query("UPDATE notifications SET isRead = 1")
    suspend fun markAllAsRead()

    @Query("DELETE FROM notifications")
    suspend fun clearAllNotifications()
}

@Dao
interface GameBoxDao {
    @Query("SELECT * FROM game_boxes WHERE gameName = :gameName ORDER BY id ASC")
    fun getGameBoxesFlow(gameName: String): Flow<List<GameBox>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGameBox(gameBox: GameBox): Long

    @Query("SELECT * FROM game_boxes ORDER BY id DESC")
    fun getAllGameBoxesFlow(): Flow<List<GameBox>>

    @Query("DELETE FROM game_boxes")
    suspend fun clearAllGameBoxes()
}
