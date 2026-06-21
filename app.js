// Comprehensive Esports State Engine for MrWarrior Arena
let state = {
    user: {
        username: "Warrior_1",
        coins: 500,
        avatar: "fa-user-ninja",
        matches: 118,
        wins: 92,
        kills: 842,
        registeredIds: []
    },
    filterGame: "ALL",
    currentTab: "lobby",
    walletSubTab: "DEPOSIT",
    withdrawGateway: "Paytm",
    transactions: [
        { id: "TX-9021", type: "DEPOSIT", label: "UPI Instant Topup", coins: 150, date: "15 Jun, 12:44 PM", status: "COMPLETED" },
        { id: "TX-8924", type: "WITHDRAW", label: "UPI Bank Out payout", coins: -100, date: "14 Jun, 03:12 PM", status: "COMPLETED" },
        { id: "TX-7815", type: "TOURNAMENT", label: "Entry Fee: BGMI Duo", coins: -15, date: "12 Jun, 06:10 PM", status: "COMPLETED" },
    ],
    tournaments: [
        {
            id: 101,
            title: "Free Fire Solo Ultimate Match",
            game: "Free Fire",
            entryFee: 10,
            prizePool: 500,
            joinedCount: 42,
            maxCount: 100,
            icon: "fa-fire-flame-curved",
            color: "from-saffron-bright/15 to-stone-900 border-saffron-bright/25"
        },
        {
            id: 102,
            title: "BGMI Squad Clash #14 (Booyah)",
            game: "BGMI",
            entryFee: 50,
            prizePool: 2500,
            joinedCount: 78,
            maxCount: 100,
            icon: "fa-gun",
            color: "from-amber-600/15 to-stone-900 border-amber-600/25"
        },
        {
            id: 103,
            title: "COD Mobile Sniper Exhibition",
            game: "COD",
            entryFee: 20,
            prizePool: 1200,
            joinedCount: 12,
            maxCount: 40,
            icon: "fa-crosshairs",
            color: "from-emerald-bright/15 to-stone-900 border-emerald-bright/25"
        },
        {
            id: 104,
            title: "BGMI Duo Demolition (Slayer)",
            game: "BGMI",
            entryFee: 15,
            prizePool: 900,
            joinedCount: 48,
            maxCount: 50,
            icon: "fa-people-group",
            color: "from-amber-600/15 to-stone-900 border-amber-600/25"
        }
    ],
    leaderboard: [
        { rank: 1, name: "MrBattleZone", matches: 142, earnings: 4280, avatar: "fa-user-astronaut", color: "text-amber-400" },
        { rank: 2, name: "EagleEye_99", matches: 98, earnings: 2850, avatar: "fa-ghost", color: "text-stone-300" },
        { rank: 3, name: "SaffronSlayer", matches: 84, earnings: 1980, avatar: "fa-bolt", color: "text-stone-400" },
        { rank: 4, name: "KshatriyaGamer", matches: 62, earnings: 1410, avatar: "fa-shield-halved", color: "text-amber-600" }
    ],
    announcements: [
        "🔥 ANNOUNCEMENT: Register in MR WARRIOR CUP - SQUAD. Registrations closing soon!",
        "💎 LEVEL UP: Winners get up to 1000 MBZ coins deposit credit instantly!",
        "👾 SECURITY: Multi-device gaming detection is active for clean tournament plays.",
        "🎮 PRIME RUSH: Weekly Prime matches scheduled every Tuesday and Saturday!"
    ]
};

// Initial triggers
document.addEventListener("DOMContentLoaded", () => {
    // Attempt localstorage cache recover
    const cached = localStorage.getItem("mrwarrior_web_state");
    if (cached) {
        try {
            const parsed = JSON.parse(cached);
            state.user = parsed.user || state.user;
            state.transactions = parsed.transactions || state.transactions;
            state.tournaments = parsed.tournaments || state.tournaments;
        } catch(e) { }
    }

    // Sync views
    syncRenderAll();

    // Start background simulation loops
    startSimulationLoops();

    // Draw earnings index graph
    drawEarningsChart();
});

// Full visual sync
function syncRenderAll() {
    // Top-right updates
    document.getElementById("header-coins-val").innerText = state.user.coins;
    document.getElementById("header-avatar-icon").className = `fa-solid ${state.user.avatar} text-xs`;

    // Wallet tab
    document.getElementById("wallet-coins-val").innerText = state.user.coins;

    // Profile settings
    document.getElementById("profile-warrior-name").innerText = state.user.username;
    document.getElementById("gamer-tag-input").value = state.user.username;
    document.getElementById("profile-avatar-active").className = `fa-solid ${state.user.avatar} text-3xl`;

    // Stats tab variables
    document.getElementById("stats-matches").innerText = state.user.matches;
    document.getElementById("stats-wins").innerText = state.user.wins;
    document.getElementById("stats-kills").innerText = state.user.kills;

    renderTournaments();
    renderLeaderboard();
    renderTransactionList();
}

// Render dynamic matches list inside lobby
function renderTournaments() {
    const grid = document.getElementById("matches-grid");
    if (!grid) return;

    grid.innerHTML = "";

    const activeFilter = state.filterGame;
    const itemsToRender = activeFilter === "ALL" 
        ? state.tournaments 
        : state.tournaments.filter(x => x.game === activeFilter);

    if (itemsToRender.length === 0) {
        grid.innerHTML = `
            <div class="col-span-1 md:col-span-2 text-center py-12 bg-onyx-card border border-onyx-border rounded-xl">
                <i class="fa-solid fa-gamepad-slash text-stone-500 text-2xl mb-2"></i>
                <p class="text-stone-400 text-xs">No active matching matches in this section</p>
                <button onclick="setGameFilter('ALL')" class="mt-3 bg-saffron-bright text-black text-xs font-bold py-1.5 px-3 rounded-lg uppercase">See All</button>
            </div>
        `;
        return;
    }

    itemsToRender.forEach(t => {
        const isJoined = state.user.registeredIds.includes(t.id);
        const percent = Math.round((t.joinedCount / t.maxCount) * 100);

        let buttonHTML = '';
        if (isJoined) {
            buttonHTML = `
                <button class="w-full bg-emerald-bright/20 border border-emerald-bright/40 text-emerald-bright font-bold py-2.5 rounded-lg text-[10px] tracking-wider uppercase flex items-center justify-center space-x-1.5 cursor-default">
                    <i class="fa-solid fa-circle-check"></i> <span>REGISTERED LOBBY</span>
                </button>
            `;
        } else if (t.joinedCount >= t.maxCount) {
            buttonHTML = `
                <button class="w-full bg-stone-900 border border-onyx-border text-stone-500 font-bold py-2.5 rounded-lg text-[10px] uppercase cursor-not-allowed">
                    MATCH SLOTS FULL
                </button>
            `;
        } else {
            buttonHTML = `
                <button onclick="joinMatchLobby(${t.id})" class="w-full bg-gradient-to-r from-saffron-bright to-saffron-bright/80 hover:brightness-110 text-black font-black font-orbitron py-2.5 rounded-lg text-[10px] tracking-wider transition transform active:scale-[0.98] flex items-center justify-center space-x-1.5">
                    <i class="fa-solid fa-gamepad"></i> <span>JOIN MATCH FOR ${t.entryFee} COINS</span>
                </button>
            `;
        }

        const card = document.createElement("div");
        card.className = `p-5 bg-gradient-to-tr ${t.color} border rounded-xl flex flex-col justify-between shadow space-y-3.5 transition hover:scale-[1.01] duration-300`;
        card.innerHTML = `
            <div class="space-y-1.5">
                <div class="flex justify-between items-start">
                    <div>
                        <span class="text-[9px] bg-white/10 text-stone-300 px-2 py-0.5 rounded-full font-bold uppercase tracking-wider">${t.game}</span>
                        <h4 class="font-orbitron font-bold text-xs text-stone-100 tracking-wide mt-1.5 uppercase">${t.title}</h4>
                    </div>
                    <div class="w-8 h-8 rounded-lg bg-onyx-dark/80 border border-onyx-border flex items-center justify-center text-saffron-bright text-sm">
                        <i class="fa-solid ${t.icon}"></i>
                    </div>
                </div>

                <div class="grid grid-cols-2 gap-3 py-2 border-y border-onyx-border/30 text-xs">
                    <div>
                        <p class="text-[9px] text-stone-400 uppercase tracking-widest font-bold">Prize Pool</p>
                        <p class="text-emerald-bright font-bold font-orbitron text-xs mt-0.5 flex items-center"><i class="fa-solid fa-coins mr-1"></i> ${t.prizePool} Coins</p>
                    </div>
                    <div class="text-right">
                        <p class="text-[9px] text-stone-400 uppercase tracking-widest font-bold">Entry Fee</p>
                        <p class="text-white font-bold font-orbitron text-xs mt-0.5 flex items-center justify-end"><i class="fa-solid fa-coins text-saffron-bright mr-1"></i> ${t.entryFee} Coins</p>
                    </div>
                </div>
            </div>

            <div class="space-y-2">
                <div class="flex justify-between items-center text-[10px] text-stone-400 font-bold">
                    <span>${t.joinedCount} / ${t.maxCount} Joined</span>
                    <span class="${percent > 85 ? 'text-saffron-bright' : 'text-emerald-bright'}">${percent}% Completed</span>
                </div>
                <div class="w-full bg-stone-900 h-1.5 border border-onyx-border/50 rounded-full overflow-hidden">
                    <div class="bg-gradient-to-r from-saffron-bright to-emerald-bright h-full transition-all duration-700" style="width: ${percent}%"></div>
                </div>
            </div>

            ${buttonHTML}
        `;
        grid.appendChild(card);
    });
}

// Render dynamic profiles standing
function renderLeaderboard() {
    const list = document.getElementById("leaderboard-full-list");
    if (!list) return;

    list.innerHTML = "";

    state.leaderboard.forEach((p, index) => {
        let badgeIcon = `<span class="font-orbitron font-bold text-stone-500 text-xs">#${index + 1}</span>`;
        if (index === 0) badgeIcon = `<i class="fa-solid fa-crown text-amber-400 text-xs shadow-inner"></i>`;
        if (index === 1) badgeIcon = `<i class="fa-solid fa-medal text-stone-300 text-xs"></i>`;
        if (index === 2) badgeIcon = `<i class="fa-solid fa-medal text-amber-600 text-xs"></i>`;

        const row = document.createElement("div");
        row.className = "flex items-center justify-between p-3.5 bg-onyx-card hover:bg-onyx-hover/50 transition duration-150";
        row.innerHTML = `
            <div class="flex items-center space-x-3.5">
                <div class="w-6 h-6 rounded bg-stone-950 flex items-center justify-center">${badgeIcon}</div>
                <div class="w-8 h-8 rounded-full bg-stone-900 border border-onyx-border flex items-center justify-center text-stone-300 ${p.color}">
                    <i class="fa-solid ${p.avatar} text-xs"></i>
                </div>
                <div>
                    <h4 class="text-xs font-bold text-stone-200">${p.name}</h4>
                    <span class="text-[9px] text-stone-500 font-bold font-space uppercase tracking-wider">${p.matches} Match Plays</span>
                </div>
            </div>
            <div class="text-right">
                <h5 class="text-xs font-black font-orbitron text-emerald-bright">+${p.earnings}</h5>
                <span class="text-[8px] text-stone-500 uppercase tracking-widest font-bold">Reward Coins</span>
            </div>
        `;
        list.appendChild(row);
    });
}

// Populate transaction history subtab
function renderTransactionList() {
    const log = document.getElementById("transactions-log-container");
    if (!log) return;

    log.innerHTML = "";

    if (state.transactions.length === 0) {
        log.innerHTML = `
            <p class="text-center py-8 text-xs text-stone-500 font-bold">No transactions found.</p>
        `;
        return;
    }

    state.transactions.forEach(t => {
        let isAdd = t.coins > 0;
        let amountText = isAdd ? `+${t.coins}` : `${t.coins}`;
        let colClass = isAdd ? "text-emerald-bright" : "text-saffron-bright";
        let iconMarkup = isAdd 
            ? `<i class="fa-solid fa-circle-arrow-down text-emerald-bright text-sm"></i>` 
            : `<i class="fa-solid fa-circle-arrow-up text-saffron-bright text-sm"></i>`;

        const entry = document.createElement("div");
        entry.className = "flex items-center justify-between p-3.5 bg-stone-950/40 rounded-xl border border-onyx-border/40 hover:bg-stone-950/80 transition";
        entry.innerHTML = `
            <div class="flex items-center space-x-3.5">
                <div class="w-8 h-8 rounded-lg bg-onyx-dark border border-onyx-border/50 flex items-center justify-center">${iconMarkup}</div>
                <div>
                    <h4 class="text-xs font-black text-stone-200 uppercase tracking-wide">${t.label}</h4>
                    <p class="text-[9px] text-stone-500 font-medium">${t.date} • ${t.id}</p>
                </div>
            </div>
            <div class="text-right">
                <p class="text-xs font-bold font-orbitron ${colClass}">${amountText} Coins</p>
                <span class="text-[8px] bg-emerald-bright/10 text-emerald-bright px-1.5 py-0.5 rounded-full font-bold uppercase tracking-wider mt-0.5 inline-block">SUCCESS</span>
            </div>
        `;
        log.appendChild(entry);
    });
}

// Core client routing navigation
function switchTab(tabId) {
    state.currentTab = tabId;

    // Toggle active screen dividers
    const views = ["lobby", "leaderboard", "stats", "wallet", "profile"];
    views.forEach(v => {
        const el = document.getElementById(`view-${v}`);
        if (el) {
            if (v === tabId) {
                el.classList.remove("hidden");
                // Trigger a canvas redraw if tab is stats
                if (v === "stats") {
                    setTimeout(drawEarningsChart, 50);
                }
            } else {
                el.classList.add("hidden");
            }
        }

        // Toggle nav button states
        const btn = document.getElementById(`nav-${v}`);
        if (btn) {
            if (v === tabId) {
                btn.className = "flex flex-col items-center justify-center space-y-1 text-saffron-bright relative";
                btn.innerHTML = `
                    <span class="absolute top-1 w-1 h-1 rounded-full bg-saffron-bright shadow-lg shadow-saffron-bright"></span>
                    <i class="fa-solid ${getNavIcon(v)} mb-0.5 text-base"></i>
                    <p class="text-[9px] font-bold uppercase tracking-wider font-orbitron">${getNavLabel(v)}</p>
                `;
            } else {
                btn.className = "flex flex-col items-center justify-center space-y-1 text-stone-400 hover:text-stone-200 transition";
                btn.innerHTML = `
                    <i class="fa-solid ${getNavIcon(v)} mb-0.5 text-base"></i>
                    <p class="text-[9px] font-bold uppercase tracking-wider font-orbitron">${getNavLabel(v)}</p>
                `;
            }
        }
    });

    window.scrollTo({ top: 0, behavior: "smooth" });
}

// Map helper helpers
function getNavIcon(tab) {
    if (tab === "lobby") return "fa-house";
    if (tab === "leaderboard") return "fa-trophy";
    if (tab === "stats") return "fa-chart-line";
    if (tab === "wallet") return "fa-wallet";
    if (tab === "profile") return "fa-user-ninja";
}
function getNavLabel(tab) {
    if (tab === "lobby") return "Lobby";
    if (tab === "leaderboard") return "Leader";
    if (tab === "stats") return "Stats";
    if (tab === "wallet") return "Wallet";
    if (tab === "profile") return "Profile";
}

// Category filter
function setGameFilter(game) {
    state.filterGame = game;
    ["ALL", "BGMI", "Free Fire"].forEach(g => {
        const id = g === "ALL" ? "filter-all" : g === "BGMI" ? "filter-bgmi" : "filter-ff";
        const btn = document.getElementById(id);
        if (btn) {
            if (g === game) {
                btn.className = "bg-saffron-bright text-black font-black px-3 py-1.5 rounded-lg text-[10px] uppercase transition shadow-md shadow-saffron-bright/10";
            } else {
                btn.className = "bg-onyx-card hover:bg-onyx-hover border border-onyx-border text-stone-400 px-3 py-1.5 rounded-lg text-[10px] uppercase transition";
            }
        }
    });
    renderTournaments();
}

// Sub wallet tabs (Deposit / Withdraw / History)
function setWalletSubTab(tab) {
    state.walletSubTab = tab;

    // Toggle panel displays
    document.getElementById("wallet-deposit-panel").classList.toggle("hidden", tab !== "DEPOSIT");
    document.getElementById("wallet-withdraw-panel").classList.toggle("hidden", tab !== "WITHDRAW");
    document.getElementById("wallet-history-panel").classList.toggle("hidden", tab !== "HISTORY");

    // Toggle button styles
    ["DEPOSIT", "WITHDRAW", "HISTORY"].forEach(p => {
        const btnId = p === "DEPOSIT" ? "walltab-dep" : p === "WITHDRAW" ? "walltab-with" : "walltab-hist";
        const btn = document.getElementById(btnId);
        if (btn) {
            if (p === tab) {
                btn.className = "bg-saffron-bright text-black font-black font-orbitron text-xs px-4 py-2.5 rounded-lg shadow-lg transition";
            } else {
                btn.className = "bg-onyx-card hover:bg-onyx-hover border border-onyx-border text-stone-300 font-bold font-orbitron text-xs px-4 py-2.5 rounded-lg transition";
            }
        }
    });
}

// Join tournament lobby core
function joinMatchLobby(tournamentId) {
    const match = state.tournaments.find(x => x.id === tournamentId);
    if (!match) return;

    if (state.user.coins < match.entryFee) {
        showToast("Insufficient Balance! ❌", `You need ${match.entryFee} coins to enter this match lobby. Go to Wallet tab to deposit instantly!`, "destructive");
        switchTab("wallet");
        setWalletSubTab("DEPOSIT");
        return;
    }

    // Process fee deduction
    state.user.coins -= match.entryFee;
    state.user.registeredIds.push(match.id);
    match.joinedCount += 1;

    // Create a transaction record
    state.transactions.unshift({
        id: `TX-${Math.floor(1000 + Math.random() * 9000)}`,
        type: "TOURNAMENT",
        label: `Entry: ${match.title}`,
        coins: -match.entryFee,
        date: "Just Now",
        status: "COMPLETED"
    });

    state.user.matches += 1;

    // Commit
    saveState();
    syncRenderAll();

    showToast("Registration Complete! 🏆", `You have successfully joined the match lobby. Match details sent via push.`, "success");
}

// Apply Promo Coup code
function applyCouponCode() {
    const input = document.getElementById("coupon-txt");
    const val = input.value.trim().toUpperCase();

    if (!val) {
        showToast("Enter Code! 🎫", "Please type a valid discount or promotion code.", "destructive");
        return;
    }

    let giftAmount = 0;
    if (val === "WARRIOR50") {
        giftAmount = 50;
    } else if (val === "BATTLE50") {
        giftAmount = 100;
    } else {
        showToast("Promo Invalid! ❌", "Coupon not code found. Try 'WARRIOR50' or 'BATTLE50'.", "destructive");
        return;
    }

    state.user.coins += giftAmount;
    
    // Add transaction history
    state.transactions.unshift({
        id: `TX-${Math.floor(1000 + Math.random() * 9000)}`,
        type: "DEPOSIT",
        label: `Redeemed promo '${val}'`,
        coins: giftAmount,
        date: "Just Now",
        status: "COMPLETED"
    });

    input.value = "";
    saveState();
    syncRenderAll();

    showToast("Redeemed! 🎉", `Success! Added +${giftAmount} Free Coins to balance.`, "success");
}

// Deposit Amount scanning QR updates
function updateQRValue() {
    const input = document.getElementById("deposit-amount-input");
    const textLabel = document.getElementById("qr-under-text");
    const amountVal = parseFloat(input.value) || 0;

    textLabel.innerText = `UPI scan amount: ₹${amountVal.toFixed(2)} INR`;

    // Regenerate QR API URL with amount
    const qrImg = document.getElementById("deposit-qr-img");
    if (amountVal > 0) {
        qrImg.src = `https://api.qrserver.com/v1/create-qr-code/?size=150x150&data=upi://pay?pa=mrbattlezone@paytm%26pn=MrWarrior%26am=${amountVal}%26cu=INR`;
    }
}

function quickSelectDep(coins) {
    const input = document.getElementById("deposit-amount-input");
    input.value = coins;
    updateQRValue();
}

// Trigger Simulated Mock Deposit UTR verification
function triggerDepositSuccessSim() {
    const input = document.getElementById("deposit-amount-input");
    const amountVal = parseInt(input.value);

    if (isNaN(amountVal) || amountVal < 10) {
        showToast("Invalid Amount! 🪙", "Minimum deposit amount is 10 Coins. Try again.", "destructive");
        return;
    }

    // Process
    state.user.coins += amountVal;
    state.transactions.unshift({
        id: `TX-${Math.floor(1000 + Math.random() * 9000)}`,
        type: "DEPOSIT",
        label: "UPI Instant Topup",
        coins: amountVal,
        date: "Just Now",
        status: "COMPLETED"
    });

    input.value = "";
    updateQRValue();

    saveState();
    syncRenderAll();

    showToast("Deposit Confirmed! 💳", `Successfully added ${amountVal} entry coins to your esports wallet.`, "success");
}

// Set Payout Withdrawal Gateway gateway
function setPayoutGateway(method) {
    state.withdrawGateway = method;
    ["Paytm", "PhonePe", "GPay"].forEach(g => {
        const id = g === "Paytm" ? "gate-paytm" : g === "PhonePe" ? "gate-phonepe" : "gate-gpay";
        const btn = document.getElementById(id);
        if (btn) {
            if (g === method) {
                btn.className = "bg-saffron-bright text-black font-black py-2 rounded-lg text-xs font-orbitron transition";
            } else {
                btn.className = "bg-stone-900 hover:bg-stone-850 border border-onyx-border text-stone-300 font-bold py-2 rounded-lg text-xs transition";
            }
        }
    });
}

// Payout Withdraw Dispatch request
function triggerPayoutRequest() {
    const coinInput = document.getElementById("payout-amount-input");
    const upiInput = document.getElementById("payout-upi-input");

    const coinsToWithdraw = parseInt(coinInput.value);
    const upiAddress = upiInput.value.trim();

    if (isNaN(coinsToWithdraw) || coinsToWithdraw < 50) {
        showToast("Minimum Out! ❌", "Minimum withdraw threshold limit is 50 Coins. Try again.", "destructive");
        return;
    }

    if (!upiAddress.includes("@")) {
        showToast("UPI Format! ❌", "Invalid Virtual Private Address (VPA) format. Must contain '@'.", "destructive");
        return;
    }

    if (state.user.coins < coinsToWithdraw) {
        showToast("Low Balance! ❌", `Insufficient balance. Available coins: ${state.user.coins}.`, "destructive");
        return;
    }

    // Process payout
    state.user.coins -= coinsToWithdraw;
    state.transactions.unshift({
        id: `TX-${Math.floor(1000 + Math.random() * 9000)}`,
        type: "WITHDRAW",
        label: `Payout: ${state.withdrawGateway} Wallet`,
        coins: -coinsToWithdraw,
        date: "Just Now",
        status: "COMPLETED"
    });

    coinInput.value = "";
    upiInput.value = "";

    saveState();
    syncRenderAll();

    showToast("Payout Dispatched! 💸", `Dispatched ${coinsToWithdraw} Coins cash-out to '${upiAddress}' via Paytm system instantly.`, "success");
}

// Profile edit
function saveProfileChanges() {
    const input = document.getElementById("gamer-tag-input");
    const val = input.value.trim();

    if (val.length < 3 || val.length > 15) {
        showToast("Tag Length! 👤", "Public gamer tag holds 3 to 15 characters exactly.", "destructive");
        return;
    }

    state.user.username = val;
    saveState();
    syncRenderAll();

    showToast("Changes Set! 🎖️", `Username updated to ${val} perfectly.`, "success");
}

function setAvatar(avatarIcon) {
    state.user.avatar = avatarIcon;
    saveState();
    syncRenderAll();
    showToast("Avatar Updated! 🎭", "Gamer profile icon applied successfully.", "success");
}

// Local Storage Helper
function saveState() {
    localStorage.setItem("mrwarrior_web_state", JSON.stringify(state));
}

// Toast Alerts
function showToast(title, desc, type = "success") {
    const toast = document.getElementById("action-toast");
    const tTitle = document.getElementById("toast-title-text");
    const tDesc = document.getElementById("toast-desc-text");
    const tIconBox = document.getElementById("toast-icon-box");
    const tIcon = document.getElementById("toast-icon-symbol");

    tTitle.innerText = title;
    tDesc.innerText = desc;

    if (type === "success") {
        toast.className = "fixed bottom-24 right-4 z-50 transform translate-y-0 opacity-100 transition-all duration-500 bg-onyx-card border-2 border-emerald-bright text-white px-5 py-4 rounded-xl shadow-2xl flex items-center space-x-4 max-w-sm glow-emerald";
        tIconBox.className = "w-9 h-9 rounded-full bg-emerald-bright/20 flex items-center justify-center text-emerald-bright shrink-0";
        tIcon.className = "fa-solid fa-circle-check text-lg";
    } else {
        toast.className = "fixed bottom-24 right-4 z-50 transform translate-y-0 opacity-100 transition-all duration-500 bg-onyx-card border-2 border-saffron-bright text-white px-5 py-4 rounded-xl shadow-2xl flex items-center space-x-4 max-w-sm glow-saffron";
        tIconBox.className = "w-9 h-9 rounded-full bg-saffron-bright/20 flex items-center justify-center text-saffron-bright shrink-0 animate-bounce";
        tIcon.className = "fa-solid fa-circle-exclamation text-lg";
    }

    // Hide after 4 seconds
    setTimeout(() => {
        toast.className = "fixed bottom-24 right-4 z-50 transform translate-y-24 opacity-0 transition-all duration-500 bg-onyx-card border border-onyx-border text-white px-5 py-4 rounded-xl shadow max-w-sm";
    }, 4000);
}

// Scrolling Helper
function scrollToLobbies() {
    const el = document.getElementById("lobby-games");
    if (el) {
        el.scrollIntoView({ behavior: "smooth", block: "start" });
    }
}

// Background simulation loops to make app active
function startSimulationLoops() {
    // 1. Marquee message cyclic updates
    let messageIdx = 0;
    setInterval(() => {
        const slider = document.getElementById("announcement-slider");
        if (slider) {
            messageIdx = (messageIdx + 1) % state.announcements.length;
            slider.style.transform = "translateY(-24px)";
            slider.style.opacity = "0";

            setTimeout(() => {
                slider.innerText = state.announcements[messageIdx];
                slider.style.transform = "translateY(0px)";
                slider.style.opacity = "1";
            }, 300);
        }
    }, 4500);

    // 2. Active countdown standings loop
    let dummyTimeSec = 11 * 3600 + 42 * 60 + 18;
    setInterval(() => {
        dummyTimeSec--;
        if (dummyTimeSec < 0) dummyTimeSec = 24 * 3600;

        const timerSpan = document.getElementById("rank-timer");
        if (timerSpan) {
            const h = Math.floor(dummyTimeSec / 3600);
            const m = Math.floor((dummyTimeSec % 3600) / 60);
            const s = dummyTimeSec % 60;
            timerSpan.innerText = `${h}h : ${m}m : ${s}s`;
        }
    }, 1000);

    // 3. Increment tournament player entries randomly
    setInterval(() => {
        const nonFull = state.tournaments.filter(x => x.joinedCount < x.maxCount);
        if (nonFull.length > 0) {
            const pick = nonFull[Math.floor(Math.random() * nonFull.length)];
            pick.joinedCount++;
            if (state.currentTab === "lobby") {
                renderTournaments();
            }
        }
    }, 5000);
}

// Draw line charts on Canvas inside Stats Tab
function drawEarningsChart() {
    const canvas = document.getElementById("earnings-chart");
    if (!canvas) return;

    const ctx = canvas.getContext("2d");
    const dpr = window.devicePixelRatio || 1;
    
    // Set dimensional layout
    const rect = canvas.getBoundingClientRect();
    canvas.width = rect.width * dpr;
    canvas.height = rect.height * dpr;
    ctx.scale(dpr, dpr);

    const w = rect.width;
    const h = rect.height;

    // Clear Canvas
    ctx.clearRect(0,  0, w, h);

    // Data points representing 6 month stats index mock
    const points = [
        { label: "Jan", val: 50 },
        { label: "Feb", val: 240 },
        { label: "Mar", val: 180 },
        { label: "Apr", val: 450 },
        { label: "May", val: 320 },
        { label: "Jun", val: 500 }
    ];

    const padding = 22;
    const graphW = w - padding * 2;
    const graphH = h - padding * 2;

    const maxVal = 600;

    // 1. Draw horizontal background lines
    ctx.strokeStyle = "#22222a";
    ctx.lineWidth = 1;
    for (let i = 0; i <= 3; i++) {
        const y = padding + (graphH / 3) * i;
        ctx.beginPath();
        ctx.moveTo(padding, y);
        ctx.lineTo(padding + graphW, y);
        ctx.stroke();
    }

    // Coordinates mapper
    const pointsCoords = points.map((p, index) => {
        const x = padding + (graphW / (points.length - 1)) * index;
        const y = padding + graphH - (p.val / maxVal) * graphH;
        return { x, y, label: p.label, val: p.val };
    });

    // 2. Draw colorful saffron background gradient fill below the lines
    ctx.beginPath();
    ctx.moveTo(pointsCoords[0].x, padding + graphH);
    pointsCoords.forEach(c => {
        ctx.lineTo(c.x, c.y);
    });
    ctx.lineTo(pointsCoords[pointsCoords.length - 1].x, padding + graphH);
    ctx.closePath();
    
    const grad = ctx.createLinearGradient(0, padding, 0, padding + graphH);
    grad.addColorStop(0, "rgba(255, 153, 51, 0.2)");
    grad.addColorStop(1, "rgba(255, 153, 51, 0)");
    ctx.fillStyle = grad;
    ctx.fill();

    // 3. Draw main line
    ctx.strokeStyle = "#FF9933";
    ctx.lineWidth = 2.5;
    ctx.beginPath();
    pointsCoords.forEach((c, idx) => {
        if (idx === 0) {
            ctx.moveTo(c.x, c.y);
        } else {
            ctx.lineTo(c.x, c.y);
        }
    });
    ctx.stroke();

    // 4. Draw interactive dot node points
    pointsCoords.forEach(c => {
        ctx.beginPath();
        ctx.arc(c.x, c.y, 4, 0, Math.PI * 2);
        ctx.fillStyle = "#FF9933";
        ctx.fill();

        ctx.strokeStyle = "#15151c";
        ctx.lineWidth = 1.5;
        ctx.stroke();

        // Label txt
        ctx.fillStyle = "#88888e";
        ctx.font = "8px sans-serif";
        ctx.textAlign = "center";
        ctx.fillText(c.label, c.x, padding + graphH + 12);
        
        ctx.fillText(`+${c.val}`, c.x, c.y - 8);
    });
}
