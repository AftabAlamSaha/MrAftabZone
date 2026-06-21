package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.model.Notification
import com.example.data.model.Registration
import com.example.data.model.Tournament
import com.example.data.model.Transaction
import com.example.data.model.User
import com.example.data.repository.ArenaRepository
import com.example.data.repository.RegistrationResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed class Screen {
    object Home : Screen()
    object Wallet : Screen()
    object Leaderboard : Screen() // Floating centerpiece
    object Stats : Screen()
    object Profile : Screen()
}

class MainViewModel(private val repository: ArenaRepository) : ViewModel() {

    // Seed checking on startup
    init {
        viewModelScope.launch {
            repository.seedDatabaseIfEmpty()
        }
    }

    // Standard local reactive flows
    val userState: StateFlow<User?> = repository.userFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    val tournamentsState: StateFlow<List<Tournament>> = repository.tournamentsFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val transactionsState: StateFlow<List<Transaction>> = repository.transactionsFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val notificationsState: StateFlow<List<Notification>> = repository.notificationsFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val registeredIdsState: StateFlow<List<Int>> = repository.registeredTournamentIdsFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val registrationsState: StateFlow<List<Registration>> = repository.registrationsFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Sleek Notification dropdown drawer toggle state
    private val _notificationTrayExpanded = MutableStateFlow(false)
    val notificationTrayExpanded: StateFlow<Boolean> = _notificationTrayExpanded.asStateFlow()

    fun toggleNotificationTray() {
        _notificationTrayExpanded.value = !_notificationTrayExpanded.value
    }

    fun closeNotificationTray() {
        _notificationTrayExpanded.value = false
    }

    // Selected game name state flow to open/close game sub-screens
    private val _selectedGameName = MutableStateFlow<String?>(null)
    val selectedGameName: StateFlow<String?> = _selectedGameName.asStateFlow()

    private val _selectedModeTitle = MutableStateFlow<String?>(null)
    val selectedModeTitle: StateFlow<String?> = _selectedModeTitle.asStateFlow()

    fun selectGame(gameName: String?) {
        _selectedGameName.value = gameName
        if (gameName == null) {
            _selectedModeTitle.value = null
        }
        if (gameName != null && _currentScreen.value != Screen.Home) {
            navigateTo(Screen.Home)
        }
    }

    fun selectModeTitle(title: String?) {
        _selectedModeTitle.value = title
    }

    fun getGameBoxes(gameName: String) = repository.getGameBoxesFlow(gameName)

    // Custom backstack system to guarantee correct back button workflow
    private val navigationStack = mutableListOf<Screen>(Screen.Home)

    private val _currentScreen = MutableStateFlow<Screen>(Screen.Home)
    val currentScreen: StateFlow<Screen> = _currentScreen.asStateFlow()

    fun navigateTo(screen: Screen) {
        // Safe reset sub game selections on tab navigate
        if (screen != Screen.Home) {
            _selectedGameName.value = null
            _selectedModeTitle.value = null
        }
        if (_currentScreen.value == screen) return
        
        // Remove existing to avoid infinite cycles, push new to top
        navigationStack.remove(screen)
        navigationStack.add(screen)
        _currentScreen.value = screen
    }

    fun navigateBack(): Boolean {
        if (_selectedModeTitle.value != null) {
            _selectedModeTitle.value = null
            return true
        }
        if (_selectedGameName.value != null) {
            _selectedGameName.value = null
            _selectedModeTitle.value = null
            return true // Handled back navigation internally
        }
        return if (navigationStack.size > 1) {
            navigationStack.removeAt(navigationStack.size - 1)
            val previousScreen = navigationStack.last()
            _currentScreen.value = previousScreen
            true // Handled
        } else {
            false // Exit App or system default
        }
    }

    // Deposit Coins workflow
    fun depositCoins(amount: Double, paymentMethod: String, status: String = "SUCCESS") {
        viewModelScope.launch {
            repository.depositCoins(amount, paymentMethod, status)
        }
    }

    // Update Transaction status (simulate/approve/fail)
    fun updateTransactionStatus(txnId: Int, newStatus: String) {
        viewModelScope.launch {
            repository.updateTransactionStatus(txnId, newStatus)
        }
    }

    // Withdraw Coins workflow
    fun withdrawCoins(amount: Double, upiId: String, paymentMethod: String) {
        viewModelScope.launch {
            repository.withdrawCoins(amount, upiId, paymentMethod)
        }
    }

    // Register User workflow
    fun registerForTournament(tournamentId: Int, gamerTag: String, selectedSlot: Int, onResult: (RegistrationResult) -> Unit) {
        viewModelScope.launch {
            val result = repository.registerForTournament(tournamentId, gamerTag, selectedSlot)
            onResult(result)
        }
    }

    // Matches Admin Scheduling Interface
    fun scheduleMatch(
        title: String,
        gameName: String,
        fee: Double,
        prizePool: Double,
        dateTime: String,
        description: String
    ) {
        viewModelScope.launch {
            val tournament = Tournament(
                title = title.uppercase(),
                gameName = gameName.uppercase(),
                fee = fee,
                prizePool = prizePool,
                dateTime = dateTime,
                description = description,
                filledSlots = 0,
                maxSlots = 100
            )
            repository.scheduleMatch(tournament)
        }
    }

    // Active Theme update instantly in database
    fun changeTheme(newTheme: String) {
        viewModelScope.launch {
            repository.updateTheme(newTheme)
        }
    }

    fun randomizeLiveTournamentSlots() {
        viewModelScope.launch {
            repository.randomizeTournamentSlots()
        }
    }

    private val _selectedLanguage = MutableStateFlow<String?>(null)
    val selectedLanguage: StateFlow<String?> = _selectedLanguage.asStateFlow()

    fun changeLanguage(language: String?) {
        _selectedLanguage.value = language
    }

    fun translate(text: String): String {
        val lang = _selectedLanguage.value
        if (lang.isNullOrEmpty() || lang == "Default") return text
        val translations = mapOf(
            "Hindi" to mapOf(
                "Home" to "होम",
                "Wallet" to "वॉलेट",
                "Leaderboard" to "लीडरबोर्ड",
                "Stats" to "आँकड़े",
                "Profile" to "प्रोफ़ाइल",
                "GAMES" to "गेम्स",
                "MY MATCHES" to "मेरे मैच",
                "CLIENT THEME SETTING" to "थीम सेटिंग",
                "SELECT APP THEME" to "ऐप थीम चुनें",
                "NOTIFICATION SYSTEM PREFERENCES" to "सूचना प्राथमिकताएँ",
                "ALLOW NOTIFICATIONS" to "सूचनाएं चालू करें",
                "CANCEL" to "रद्द करें",
                "APPLY & SAVE CHANGES" to "लागू करें और सहेजें",
                "SETTING" to "सेटिंग",
                "THEME" to "थीम",
                "LANGUAGE" to "भाषा",
                "SELECT LANGUAGE" to "भाषा चुनें",
                "TOURNAMENT SLOT BOOKING" to "टूर्नामेंट स्लॉट बुकिंग",
                "SELECT YOUR SLOT" to "अपना स्लॉट चुनें",
                "BOOK SLOT" to "स्लॉट बुक करें",
                "YOUR SLOT NUMBER" to "आपका स्लॉट नंबर",
                "BOOKING..." to "बुकिंग चालू है...",
                "leaderboard" to "लीडरबोर्ड"
            ),
            "Gujarati" to mapOf(
                "Home" to "હોમ",
                "Wallet" to "વોલેટ",
                "Leaderboard" to "લીડરબોર્ડ",
                "Stats" to "આંકડા",
                "Profile" to "પ્રોફાઇલ",
                "GAMES" to "રમતો",
                "MY MATCHES" to "મારી મેચો",
                "CLIENT THEME SETTING" to "થીમ સેટિંગ",
                "SELECT APP THEME" to "એપ થીમ પસંદ કરો",
                "NOTIFICATION SYSTEM PREFERENCES" to "સૂચના પ્રાધાન્ય",
                "ALLOW NOTIFICATIONS" to "સૂચનાઓ મંજૂર કરો",
                "CANCEL" to "રદ કરો",
                "APPLY & SAVE CHANGES" to "લાગુ કરો અને સાચવો",
                "SETTING" to "સેટિંગ",
                "THEME" to "થીમ",
                "LANGUAGE" to "ભાષા",
                "SELECT LANGUAGE" to "ભાષા પસંદ કરો",
                "TOURNAMENT SLOT BOOKING" to "ટૂર્નામેન્ટ સ્લોટ બુકિંગ",
                "SELECT YOUR SLOT" to "તમારો સ્લોટ પસંદ કરો",
                "BOOK SLOT" to "સ્લોટ બુક કરો",
                "YOUR SLOT NUMBER" to "તમારો સ્લોટ નંબર",
                "BOOKING..." to "બુકિંગ ચાલુ છે...",
                "leaderboard" to "લિડરબોર્ડ"
            ),
            "Marathi" to mapOf(
                "Home" to "होम",
                "Wallet" to "वॉलेट",
                "Leaderboard" to "लीडरबोर्ड",
                "Stats" to "आकडेवारी",
                "Profile" to "प्रोफाइल",
                "GAMES" to "गेम्स",
                "MY MATCHES" to "माझ्या मॅचेस",
                "CLIENT THEME SETTING" to "थीम सेटिंग",
                "SELECT APP THEME" to "अ‍ॅप थीम निवडा",
                "NOTIFICATION SYSTEM PREFERENCES" to "सूचना प्राधान्ये",
                "ALLOW NOTIFICATIONS" to "सूचनांना अनुमती द्या",
                "CANCEL" to "रद्द करा",
                "APPLY & SAVE CHANGES" to "लागू करा आणि जतन करा",
                "SETTING" to "सेटिंग",
                "THEME" to "थीम",
                "LANGUAGE" to "भाषा",
                "SELECT LANGUAGE" to "भाषा निवडा",
                "TOURNAMENT SLOT BOOKING" to "टूर्नामेंट स्लॉट बुकिंग",
                "SELECT YOUR SLOT" to "तुमचा स्लॉट निवडा",
                "BOOK SLOT" to "स्लॉट बुक करा",
                "YOUR SLOT NUMBER" to "तुमचा स्लॉट नंबर",
                "BOOKING..." to "बुकिंग सुरू आहे...",
                "leaderboard" to "लीडरबोर्ड"
            ),
            "English" to mapOf(
                "Home" to "Home",
                "Wallet" to "Wallet",
                "Leaderboard" to "Leaderboard",
                "Stats" to "Stats",
                "Profile" to "Profile",
                "GAMES" to "GAMES",
                "MY MATCHES" to "MY MATCHES",
                "CLIENT THEME SETTING" to "CLIENT THEME SETTING",
                "SELECT APP THEME" to "SELECT APP THEME",
                "NOTIFICATION SYSTEM PREFERENCES" to "NOTIFICATION SYSTEM PREFERENCES",
                "ALLOW NOTIFICATIONS" to "ALLOW NOTIFICATIONS",
                "CANCEL" to "CANCEL",
                "APPLY & SAVE CHANGES" to "APPLY & SAVE CHANGES",
                "SETTING" to "SETTINGS",
                "THEME" to "THEME",
                "LANGUAGE" to "LANGUAGE",
                "SELECT LANGUAGE" to "SELECT LANGUAGE",
                "TOURNAMENT SLOT BOOKING" to "TOURNAMENT SLOT BOOKING",
                "SELECT YOUR SLOT" to "SELECT YOUR SLOT",
                "BOOK SLOT" to "BOOK SLOT",
                "YOUR SLOT NUMBER" to "YOUR SLOT NUMBER",
                "BOOKING..." to "BOOKING...",
                "leaderboard" to "Leaderboard"
            )
        )
        return translations[lang]?.get(text) ?: text
    }

    // Update Gamer Details
    fun updateUser(gamerTag: String, name: String) {
        viewModelScope.launch {
            repository.updateUser(gamerTag, name)
        }
    }

    // Update Application Username
    fun updateAppUsername(appUsername: String) {
        viewModelScope.launch {
            repository.updateAppUsername(appUsername)
        }
    }

    fun updateUserAvatar(avatarUrl: String) {
        viewModelScope.launch {
            repository.updateUserAvatar(avatarUrl)
        }
    }

    fun updatePremiumUnlocked(unlocked: Boolean) {
        viewModelScope.launch {
            repository.updatePremiumUnlocked(unlocked)
        }
    }

    fun markNotificationsAsRead() {
        viewModelScope.launch {
            repository.markAllNotificationsAsRead()
        }
    }

    fun clearAllNotifications() {
        viewModelScope.launch {
            repository.clearAllNotifications()
        }
    }

    fun insertDemoNotification(title: String, message: String, type: String) {
        viewModelScope.launch {
            if (_notificationsEnabled.value) {
                repository.insertNotification(title, message, type)
            }
        }
    }

    private val _notificationsEnabled = MutableStateFlow(true)
    val notificationsEnabled: StateFlow<Boolean> = _notificationsEnabled.asStateFlow()

    fun setNotificationsEnabled(enabled: Boolean) {
        _notificationsEnabled.value = enabled
    }

    fun simulateMatchWin(amount: Double) {
        viewModelScope.launch {
            repository.addWinningCoins(amount)
        }
    }
}

class MainViewModelFactory(private val repository: ArenaRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MainViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return MainViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
