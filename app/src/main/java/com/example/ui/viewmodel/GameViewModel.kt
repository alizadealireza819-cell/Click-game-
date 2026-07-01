package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.database.AppDatabase
import com.example.data.database.GameState
import com.example.data.repository.GameRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.pow

data class ClickIndicator(
    val id: Long,
    val text: String,
    val xOffset: Float,
    val yOffset: Float
)

data class Achievement(
    val id: String,
    val title: String,
    val description: String,
    val requirementText: String,
    val rewardEnergy: Double,
    val checkUnlocked: (GameState) -> Boolean
)

data class DailyMissionDef(
    val id: String,
    val titleEn: String,
    val titleFa: String,
    val descEn: String,
    val descFa: String,
    val requirementVal: Double,
    val rewardEn: String,
    val rewardFa: String
)

class GameViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: GameRepository
    private val _gameState = MutableStateFlow(GameState())
    val gameState: StateFlow<GameState> = _gameState.asStateFlow()

    // UI specific volatile state
    private val _floatingTexts = MutableStateFlow<List<ClickIndicator>>(emptyList())
    val floatingTexts: StateFlow<List<ClickIndicator>> = _floatingTexts.asStateFlow()

    // Offline progress reward dialog state
    private val _offlineEarnings = MutableStateFlow<Double?>(null)
    val offlineEarnings: StateFlow<Double?> = _offlineEarnings.asStateFlow()

    // --- Special Power-Up States ---
    
    // 1. Quantum Overcharge (5x Click)
    private val _quantumOverchargeActive = MutableStateFlow(false)
    val quantumOverchargeActive: StateFlow<Boolean> = _quantumOverchargeActive.asStateFlow()
    private val _quantumOverchargeTimeRemaining = MutableStateFlow(0f)
    val quantumOverchargeTimeRemaining: StateFlow<Float> = _quantumOverchargeTimeRemaining.asStateFlow()
    private val _quantumOverchargeCooldownRemaining = MutableStateFlow(0f)
    val quantumOverchargeCooldownRemaining: StateFlow<Float> = _quantumOverchargeCooldownRemaining.asStateFlow()

    // 2. Auto-Pulse Turbine (Auto-clicking)
    private val _autoPulseActive = MutableStateFlow(false)
    val autoPulseActive: StateFlow<Boolean> = _autoPulseActive.asStateFlow()
    private val _autoPulseTimeRemaining = MutableStateFlow(0f)
    val autoPulseTimeRemaining: StateFlow<Float> = _autoPulseTimeRemaining.asStateFlow()
    private val _autoPulseCooldownRemaining = MutableStateFlow(0f)
    val autoPulseCooldownRemaining: StateFlow<Float> = _autoPulseCooldownRemaining.asStateFlow()

    // 3. Chronos Warp (2x global yield) - Map original overdrive variables for compatibility
    private val _chronosWarpActive = MutableStateFlow(false)
    val chronosWarpActive: StateFlow<Boolean> = _chronosWarpActive.asStateFlow()
    private val _chronosWarpTimeRemaining = MutableStateFlow(0f)
    val chronosWarpTimeRemaining: StateFlow<Float> = _chronosWarpTimeRemaining.asStateFlow()
    private val _chronosWarpCooldownRemaining = MutableStateFlow(0f)
    val chronosWarpCooldownRemaining: StateFlow<Float> = _chronosWarpCooldownRemaining.asStateFlow()

    // 4. Instant Flux (Instant grant cooldown)
    private val _instantFluxCooldownRemaining = MutableStateFlow(0f)
    val instantFluxCooldownRemaining: StateFlow<Float> = _instantFluxCooldownRemaining.asStateFlow()

    // Compatibility maps
    val overdriveActive: StateFlow<Boolean> = _chronosWarpActive
    val overdriveTimeRemaining: StateFlow<Float> = _chronosWarpTimeRemaining
    val overdriveCooldownRemaining: StateFlow<Float> = _chronosWarpCooldownRemaining
    val fluxCooldownRemaining: StateFlow<Float> = _instantFluxCooldownRemaining

    // --- Achievement States ---
    private val _achievementToast = MutableStateFlow<Achievement?>(null)
    val achievementToast: StateFlow<Achievement?> = _achievementToast.asStateFlow()

    val allAchievements = listOf(
        Achievement(
            id = "clicks_10",
            title = "Quantum Spark",
            description = "Trigger your first few click reactions.",
            requirementText = "Reach 10 total clicks",
            rewardEnergy = 100.0,
            checkUnlocked = { it.totalClicks >= 10 }
        ),
        Achievement(
            id = "clicks_100",
            title = "Kinetic Dynamo",
            description = "Establish a steady tapping rhythm.",
            requirementText = "Reach 100 total clicks",
            rewardEnergy = 500.0,
            checkUnlocked = { it.totalClicks >= 100 }
        ),
        Achievement(
            id = "clicks_1000",
            title = "Subatomic Overlord",
            description = "Tap with the force of a supernova.",
            requirementText = "Reach 1,000 total clicks",
            rewardEnergy = 5000.0,
            checkUnlocked = { it.totalClicks >= 1000 }
        ),
        Achievement(
            id = "energy_5000",
            title = "Energy Apprentice",
            description = "Harvest a stable pool of subatomic energy.",
            requirementText = "Amass 5,000 total energy earned",
            rewardEnergy = 1000.0,
            checkUnlocked = { it.totalEnergyEarned >= 5000 }
        ),
        Achievement(
            id = "energy_100000",
            title = "Cosmic Millionaire",
            description = "Reach highly advanced energy research capacity.",
            requirementText = "Amass 100,000 total energy earned",
            rewardEnergy = 15000.0,
            checkUnlocked = { it.totalEnergyEarned >= 100000 }
        ),
        Achievement(
            id = "upgrade_laser_5",
            title = "Focused Photon Beam",
            description = "Upgrade the primary laser core into high output.",
            requirementText = "Reach Click Power level 5",
            rewardEnergy = 800.0,
            checkUnlocked = { it.clickPowerLevel >= 5 }
        ),
        Achievement(
            id = "upgrade_drone_1",
            title = "Autonomous Era",
            description = "Deploy your first autonomous drone helper.",
            requirementText = "Unlock Drone Lvl 1+",
            rewardEnergy = 600.0,
            checkUnlocked = { it.droneLevel >= 1 }
        ),
        Achievement(
            id = "upgrade_reactor_1",
            title = "Critical Mass",
            description = "Construct a localized fission reactor core.",
            requirementText = "Unlock Reactor Lvl 1+",
            rewardEnergy = 2500.0,
            checkUnlocked = { it.reactorLevel >= 1 }
        ),
        Achievement(
            id = "upgrade_fusion_1",
            title = "Solar Simulator",
            description = "Emulate the core of a sun to generate massive power.",
            requirementText = "Unlock Fusion Generator Lvl 1+",
            rewardEnergy = 15000.0,
            checkUnlocked = { it.fusionLevel >= 1 }
        )
    )

    private var tickJob: Job? = null
    private var saveJob: Job? = null
    private var boosterJob: Job? = null
    private var initializedPowerups = false

    init {
        val database = AppDatabase.getDatabase(application)
        repository = GameRepository(database.gameStateDao())

        // Load game state
        viewModelScope.launch {
            repository.gameStateFlow.collectLatest { savedState ->
                if (savedState != null) {
                    val checkedState = checkDailyMissionsReset(savedState)
                    _gameState.value = checkedState
                    if (checkedState.dailyMissionsTimestamp != savedState.dailyMissionsTimestamp) {
                        viewModelScope.launch {
                            repository.saveGameState(checkedState)
                        }
                    }
                    if (!initializedPowerups) {
                        _quantumOverchargeActive.value = checkedState.quantumTimeRemaining > 0f
                        _quantumOverchargeTimeRemaining.value = checkedState.quantumTimeRemaining
                        _quantumOverchargeCooldownRemaining.value = checkedState.quantumCooldownRemaining

                        _autoPulseActive.value = checkedState.autoPulseTimeRemaining > 0f
                        _autoPulseTimeRemaining.value = checkedState.autoPulseTimeRemaining
                        _autoPulseCooldownRemaining.value = checkedState.autoPulseCooldownRemaining

                        _chronosWarpActive.value = checkedState.chronosTimeRemaining > 0f
                        _chronosWarpTimeRemaining.value = checkedState.chronosTimeRemaining
                        _chronosWarpCooldownRemaining.value = checkedState.chronosCooldownRemaining

                        _instantFluxCooldownRemaining.value = checkedState.fluxCooldownRemaining
                        initializedPowerups = true
                    }
                } else {
                    // Create first default state in DB
                    repository.saveGameState(GameState(dailyMissionsTimestamp = System.currentTimeMillis()))
                }
            }
        }

        // Handle offline progression once
        viewModelScope.launch {
            delay(500)
            val directState = repository.getGameState()
            if (directState != null) {
                val now = System.currentTimeMillis()
                val diffSeconds = (now - directState.lastActiveTime) / 1000.0
                if (diffSeconds > 10.0) {
                    val rate = calculateBaseProductionRate(directState)
                    val earned = rate * diffSeconds
                    if (earned > 0.0) {
                        _offlineEarnings.value = earned
                        val updatedState = directState.copy(
                            energy = directState.energy + earned,
                            totalEnergyEarned = directState.totalEnergyEarned + earned,
                            lastActiveTime = now
                        )
                        updateAndSaveImmediate(updatedState)
                    }
                }
            }
        }

        startLoops()
    }

    private fun startLoops() {
        // Core game loop: ticks every 100ms
        tickJob = viewModelScope.launch {
            while (true) {
                delay(100)
                val state = checkDailyMissionsReset(_gameState.value)
                val productionRate = calculateCurrentProductionRate(state)
                var tickEarnings = (productionRate / 10.0)
                
                // If Auto-Pulse Turbine is active, automate 1 click every 100ms (10 clicks/sec)
                var autoClicksCount = 0L
                if (_autoPulseActive.value) {
                    val clickVal = getClickValue(state)
                    tickEarnings += clickVal
                    autoClicksCount = 1L
                }

                if (tickEarnings > 0.0 || autoClicksCount > 0L) {
                    val rawNewState = state.copy(
                        energy = state.energy + tickEarnings,
                        totalEnergyEarned = state.totalEnergyEarned + tickEarnings,
                        totalClicks = state.totalClicks + autoClicksCount,
                        dailyClicks = state.dailyClicks + autoClicksCount,
                        dailyEnergyGenerated = state.dailyEnergyGenerated + tickEarnings
                    )
                    _gameState.value = checkAchievements(rawNewState)
                }
            }
        }

        // Cooldown and booster ticking loop: every 100ms
        boosterJob = viewModelScope.launch {
            while (true) {
                delay(100)
                
                // 1. Quantum Overcharge
                if (_quantumOverchargeActive.value) {
                    val remaining = _quantumOverchargeTimeRemaining.value - 0.1f
                    if (remaining <= 0f) {
                        _quantumOverchargeActive.value = false
                        _quantumOverchargeTimeRemaining.value = 0f
                    } else {
                        _quantumOverchargeTimeRemaining.value = remaining
                    }
                }
                if (_quantumOverchargeCooldownRemaining.value > 0f) {
                    _quantumOverchargeCooldownRemaining.value = maxOf(0f, _quantumOverchargeCooldownRemaining.value - 0.1f)
                }

                // 2. Auto-Pulse
                if (_autoPulseActive.value) {
                    val remaining = _autoPulseTimeRemaining.value - 0.1f
                    if (remaining <= 0f) {
                        _autoPulseActive.value = false
                        _autoPulseTimeRemaining.value = 0f
                    } else {
                        _autoPulseTimeRemaining.value = remaining
                    }
                }
                if (_autoPulseCooldownRemaining.value > 0f) {
                    _autoPulseCooldownRemaining.value = maxOf(0f, _autoPulseCooldownRemaining.value - 0.1f)
                }

                // 3. Chronos Warp
                if (_chronosWarpActive.value) {
                    val remaining = _chronosWarpTimeRemaining.value - 0.1f
                    if (remaining <= 0f) {
                        _chronosWarpActive.value = false
                        _chronosWarpTimeRemaining.value = 0f
                    } else {
                        _chronosWarpTimeRemaining.value = remaining
                    }
                }
                if (_chronosWarpCooldownRemaining.value > 0f) {
                    _chronosWarpCooldownRemaining.value = maxOf(0f, _chronosWarpCooldownRemaining.value - 0.1f)
                }

                // 4. Instant Flux Cooldown
                if (_instantFluxCooldownRemaining.value > 0f) {
                    _instantFluxCooldownRemaining.value = maxOf(0f, _instantFluxCooldownRemaining.value - 0.1f)
                }
            }
        }

        // Auto-save loop: every 5 seconds
        saveJob = viewModelScope.launch {
            while (true) {
                delay(5000)
                val state = _gameState.value.copy(
                    lastActiveTime = System.currentTimeMillis(),
                    quantumTimeRemaining = _quantumOverchargeTimeRemaining.value,
                    quantumCooldownRemaining = _quantumOverchargeCooldownRemaining.value,
                    autoPulseTimeRemaining = _autoPulseTimeRemaining.value,
                    autoPulseCooldownRemaining = _autoPulseCooldownRemaining.value,
                    chronosTimeRemaining = _chronosWarpTimeRemaining.value,
                    chronosCooldownRemaining = _chronosWarpCooldownRemaining.value,
                    fluxCooldownRemaining = _instantFluxCooldownRemaining.value
                )
                repository.saveGameState(state)
            }
        }
    }

    // Calculation formulas
    fun calculateBaseProductionRate(state: GameState): Double {
        return (state.droneLevel * 0.5) + (state.reactorLevel * 4.0) + (state.fusionLevel * 35.0)
    }

    fun calculateCurrentProductionRate(state: GameState): Double {
        val baseRate = calculateBaseProductionRate(state)
        // Chronos Warp doubles all production gains
        return if (_chronosWarpActive.value) baseRate * 2.0 else baseRate
    }

    fun getClickValue(state: GameState): Double {
        var clickValue = state.clickPowerLevel.toDouble()
        // Quantum Overcharge gives 5x Click Power
        if (_quantumOverchargeActive.value) {
            clickValue *= 5.0
        }
        // Chronos Warp doubles all gains (combines multiplicatively)
        if (_chronosWarpActive.value) {
            clickValue *= 2.0
        }
        return clickValue
    }

    // Costs
    fun getClickUpgradeCost(state: GameState): Double = 15.0 * 1.5.pow(state.clickPowerLevel - 1)
    fun getDroneUpgradeCost(state: GameState): Double = 50.0 * 1.6.pow(state.droneLevel)
    fun getReactorUpgradeCost(state: GameState): Double = 400.0 * 1.7.pow(state.reactorLevel)
    fun getFusionUpgradeCost(state: GameState): Double = 3000.0 * 1.8.pow(state.fusionLevel)

    // User Interactions
    fun clickCore(x: Float, y: Float) {
        val state = checkDailyMissionsReset(_gameState.value)
        val clickValue = getClickValue(state)

        val newState = state.copy(
            energy = state.energy + clickValue,
            totalEnergyEarned = state.totalEnergyEarned + clickValue,
            totalClicks = state.totalClicks + 1L,
            dailyClicks = state.dailyClicks + 1L,
            dailyEnergyGenerated = state.dailyEnergyGenerated + clickValue
        )
        _gameState.value = checkAchievements(newState)

        // Play satisfactory click sound
        com.example.ui.audio.SoundEffectsManager.playClick()

        // Spawn a floating text at tapped point
        val id = System.currentTimeMillis() + (0..1000000).random()
        val indicator = ClickIndicator(
            id = id,
            text = "+${formatEnergyCompact(clickValue)}",
            xOffset = x + (-40..40).random(),
            yOffset = y + (-40..40).random()
        )
        _floatingTexts.value = _floatingTexts.value + indicator

        // Remove indicator after 800ms
        viewModelScope.launch {
            delay(800)
            _floatingTexts.value = _floatingTexts.value.filter { it.id != id }
        }
    }

    fun upgradeClickPower() {
        val state = checkDailyMissionsReset(_gameState.value)
        val cost = getClickUpgradeCost(state)
        if (state.energy >= cost) {
            val newState = state.copy(
                energy = state.energy - cost,
                clickPowerLevel = state.clickPowerLevel + 1,
                dailyUpgrades = state.dailyUpgrades + 1
            )
            com.example.ui.audio.SoundEffectsManager.playUpgrade()
            updateAndSaveImmediate(newState)
        }
    }

    fun upgradeDrone() {
        val state = checkDailyMissionsReset(_gameState.value)
        val cost = getDroneUpgradeCost(state)
        if (state.energy >= cost) {
            val newState = state.copy(
                energy = state.energy - cost,
                droneLevel = state.droneLevel + 1,
                dailyUpgrades = state.dailyUpgrades + 1
            )
            com.example.ui.audio.SoundEffectsManager.playUpgrade()
            updateAndSaveImmediate(newState)
        }
    }

    fun upgradeReactor() {
        val state = checkDailyMissionsReset(_gameState.value)
        val cost = getReactorUpgradeCost(state)
        if (state.energy >= cost) {
            val newState = state.copy(
                energy = state.energy - cost,
                reactorLevel = state.reactorLevel + 1,
                dailyUpgrades = state.dailyUpgrades + 1
            )
            com.example.ui.audio.SoundEffectsManager.playUpgrade()
            updateAndSaveImmediate(newState)
        }
    }

    fun upgradeFusion() {
        val state = checkDailyMissionsReset(_gameState.value)
        val cost = getFusionUpgradeCost(state)
        if (state.energy >= cost) {
            val newState = state.copy(
                energy = state.energy - cost,
                fusionLevel = state.fusionLevel + 1,
                dailyUpgrades = state.dailyUpgrades + 1
            )
            com.example.ui.audio.SoundEffectsManager.playUpgrade()
            updateAndSaveImmediate(newState)
        }
    }

    // --- Power-up Actions (Now with energy costs!) ---
    
    fun activateQuantumOvercharge() {
        val state = _gameState.value
        val cost = 200.0
        if (_quantumOverchargeCooldownRemaining.value <= 0f && !_quantumOverchargeActive.value && state.energy >= cost) {
            val newState = state.copy(energy = state.energy - cost)
            _quantumOverchargeActive.value = true
            _quantumOverchargeTimeRemaining.value = 15f
            _quantumOverchargeCooldownRemaining.value = 60f
            com.example.ui.audio.SoundEffectsManager.playPowerUp()
            updateAndSaveImmediate(newState)
        }
    }

    fun activateAutoPulse() {
        val state = _gameState.value
        val cost = 400.0
        if (_autoPulseCooldownRemaining.value <= 0f && !_autoPulseActive.value && state.energy >= cost) {
            val newState = state.copy(energy = state.energy - cost)
            _autoPulseActive.value = true
            _autoPulseTimeRemaining.value = 15f
            _autoPulseCooldownRemaining.value = 75f
            com.example.ui.audio.SoundEffectsManager.playPowerUp()
            updateAndSaveImmediate(newState)
        }
    }

    fun activateOverdrive() {
        val state = _gameState.value
        val cost = 800.0
        if (_chronosWarpCooldownRemaining.value <= 0f && !_chronosWarpActive.value && state.energy >= cost) {
            val newState = state.copy(energy = state.energy - cost)
            _chronosWarpActive.value = true
            _chronosWarpTimeRemaining.value = 20f
            _chronosWarpCooldownRemaining.value = 90f
            com.example.ui.audio.SoundEffectsManager.playPowerUp()
            updateAndSaveImmediate(newState)
        }
    }

    fun activateInstantFlux() {
        val state = _gameState.value
        val cost = 150.0
        if (_instantFluxCooldownRemaining.value <= 0f && state.energy >= cost) {
            val currentRate = calculateCurrentProductionRate(state)
            val directGrant = maxOf(30.0, currentRate * 45.0) // At least 30 energy, or 45s of harvest
            val newState = state.copy(
                energy = state.energy - cost + directGrant,
                totalEnergyEarned = state.totalEnergyEarned + directGrant
            )
            com.example.ui.audio.SoundEffectsManager.playPowerUp()
            updateAndSaveImmediate(newState)
            _instantFluxCooldownRemaining.value = 30f
        }
    }

    // --- Achievement Actions ---

    fun checkAchievements(state: GameState): GameState {
        val currentUnlocked = state.unlockedAchievements.split(",").filter { it.isNotEmpty() }.toMutableSet()
        var newlyUnlocked = false
        
        allAchievements.forEach { ach ->
            if (!currentUnlocked.contains(ach.id) && ach.checkUnlocked(state)) {
                currentUnlocked.add(ach.id)
                newlyUnlocked = true
                triggerAchievementToast(ach)
            }
        }
        
        return if (newlyUnlocked) {
            state.copy(unlockedAchievements = currentUnlocked.joinToString(","))
        } else {
            state
        }
    }

    private fun triggerAchievementToast(achievement: Achievement) {
        viewModelScope.launch {
            _achievementToast.value = achievement
            com.example.ui.audio.SoundEffectsManager.playAchievement()
            delay(4000)
            if (_achievementToast.value?.id == achievement.id) {
                _achievementToast.value = null
            }
        }
    }

    fun dismissAchievementToast() {
        _achievementToast.value = null
    }

    fun claimAchievement(id: String) {
        val state = _gameState.value
        val currentClaimed = state.claimedAchievements.split(",").filter { it.isNotEmpty() }.toMutableSet()
        val currentUnlocked = state.unlockedAchievements.split(",").filter { it.isNotEmpty() }.toSet()
        
        if (currentUnlocked.contains(id) && !currentClaimed.contains(id)) {
            val ach = allAchievements.find { id == it.id } ?: return
            currentClaimed.add(id)
            val newState = state.copy(
                energy = state.energy + ach.rewardEnergy,
                claimedAchievements = currentClaimed.joinToString(",")
            )
            com.example.ui.audio.SoundEffectsManager.playAchievement()
            updateAndSaveImmediate(newState)
        }
    }

    // --- Theme Selection & Customization ---
    
    fun toggleTheme() {
        val state = _gameState.value
        val updated = state.copy(isDarkMode = !state.isDarkMode)
        updateAndSaveImmediate(updated)
    }

    fun selectTheme(index: Int) {
        val state = _gameState.value
        val preset = com.example.ui.theme.GameThemes.presets.getOrNull(index) ?: return
        val updated = state.copy(
            selectedThemeIndex = index,
            isDarkMode = preset.isDark
        )
        updateAndSaveImmediate(updated)
    }

    fun updatePlayerName(newName: String) {
        val state = _gameState.value
        val updated = state.copy(playerName = newName)
        updateAndSaveImmediate(updated)
    }

    // --- Utilities ---

    fun dismissOfflineEarnings() {
        _offlineEarnings.value = null
    }

    fun resetGame() {
        val newState = GameState()
        updateAndSaveImmediate(newState)
        
        _quantumOverchargeActive.value = false
        _quantumOverchargeTimeRemaining.value = 0f
        _quantumOverchargeCooldownRemaining.value = 0f

        _autoPulseActive.value = false
        _autoPulseTimeRemaining.value = 0f
        _autoPulseCooldownRemaining.value = 0f

        _chronosWarpActive.value = false
        _chronosWarpTimeRemaining.value = 0f
        _chronosWarpCooldownRemaining.value = 0f

        _instantFluxCooldownRemaining.value = 0f
    }

    val dailyMissionsList = listOf(
        DailyMissionDef(
            id = "daily_clicks_100",
            titleEn = "Subatomic Collision",
            titleFa = "برخورد زیراتمی",
            descEn = "Click the Energy Core 100 times today.",
            descFa = "امروز ۱۰۰ بار روی هسته انرژی ضربه بزنید.",
            requirementVal = 100.0,
            rewardEn = "5,000 Energy",
            rewardFa = "۵,۰۰۰ انرژی"
        ),
        DailyMissionDef(
            id = "daily_upgrades_3",
            titleEn = "Quantum Expansion",
            titleFa = "توسعه کوانتومی",
            descEn = "Purchase any 3 upgrades today.",
            descFa = "امروز ۳ ارتقا خریداری کنید.",
            requirementVal = 3.0,
            rewardEn = "Instant Chronos Warp (20s)",
            rewardFa = "فعال‌سازی فوری پیچش زمان (۲۰ ثانیه)"
        ),
        DailyMissionDef(
            id = "daily_energy_5000",
            titleEn = "Cosmic Infusion",
            titleFa = "تزریق کیهانی",
            descEn = "Generate 5,000 Energy in total today.",
            descFa = "امروز در مجموع ۵,۰۰۰ انرژی تولید کنید.",
            requirementVal = 5000.0,
            rewardEn = "15,000 Energy & Reset Flux Cooldown",
            rewardFa = "۱۵,۰۰۰ انرژی و راه‌اندازی مجدد خنک‌کننده جریان"
        )
    )

    fun checkDailyMissionsReset(state: GameState): GameState {
        val now = System.currentTimeMillis()
        val millisecondsIn24Hours = 24 * 60 * 60 * 1000L
        if (state.dailyMissionsTimestamp == 0L || (now - state.dailyMissionsTimestamp) >= millisecondsIn24Hours) {
            return state.copy(
                dailyMissionsTimestamp = now,
                dailyClicks = 0L,
                dailyUpgrades = 0,
                dailyEnergyGenerated = 0.0,
                claimedMissions = ""
            )
        }
        return state
    }

    fun getDailyMissionProgress(id: String, state: GameState): Double {
        return when (id) {
            "daily_clicks_100" -> state.dailyClicks.toDouble()
            "daily_upgrades_3" -> state.dailyUpgrades.toDouble()
            "daily_energy_5000" -> state.dailyEnergyGenerated
            else -> 0.0
        }
    }

    fun claimDailyMission(id: String) {
        val state = checkDailyMissionsReset(_gameState.value)
        val progress = getDailyMissionProgress(id, state)
        val def = dailyMissionsList.find { it.id == id } ?: return
        val currentClaimed = state.claimedMissions.split(",").filter { it.isNotEmpty() }.toMutableSet()
        
        if (progress >= def.requirementVal && !currentClaimed.contains(id)) {
            currentClaimed.add(id)
            var updatedState = state.copy(
                claimedMissions = currentClaimed.joinToString(",")
            )
            
            // Apply rewards based on ID
            when (id) {
                "daily_clicks_100" -> {
                    updatedState = updatedState.copy(energy = updatedState.energy + 5000.0, totalEnergyEarned = updatedState.totalEnergyEarned + 5000.0)
                }
                "daily_upgrades_3" -> {
                    // Activate Chronos Warp instantly
                    _chronosWarpActive.value = true
                    _chronosWarpTimeRemaining.value = 20f
                    _chronosWarpCooldownRemaining.value = 90f
                }
                "daily_energy_5000" -> {
                    updatedState = updatedState.copy(energy = updatedState.energy + 15000.0, totalEnergyEarned = updatedState.totalEnergyEarned + 15000.0)
                    _instantFluxCooldownRemaining.value = 0f
                }
            }
            
            com.example.ui.audio.SoundEffectsManager.playAchievement()
            updateAndSaveImmediate(updatedState)
        }
    }

    fun toggleLanguage() {
        val state = _gameState.value
        val newLang = if (state.selectedLanguage == "en") "fa" else "en"
        val updated = state.copy(selectedLanguage = newLang)
        updateAndSaveImmediate(updated)
    }

    private fun updateAndSaveImmediate(newState: GameState) {
        val withPowerups = newState.copy(
            quantumTimeRemaining = _quantumOverchargeTimeRemaining.value,
            quantumCooldownRemaining = _quantumOverchargeCooldownRemaining.value,
            autoPulseTimeRemaining = _autoPulseTimeRemaining.value,
            autoPulseCooldownRemaining = _autoPulseCooldownRemaining.value,
            chronosTimeRemaining = _chronosWarpTimeRemaining.value,
            chronosCooldownRemaining = _chronosWarpCooldownRemaining.value,
            fluxCooldownRemaining = _instantFluxCooldownRemaining.value
        )
        val checkedState = checkAchievements(withPowerups)
        _gameState.value = checkedState
        viewModelScope.launch {
            repository.saveGameState(checkedState.copy(lastActiveTime = System.currentTimeMillis()))
        }
    }

    fun formatEnergy(value: Double): String {
        return when {
            value >= 1_000_000_000 -> String.format(Locale.US, "%.2f B", value / 1_000_000_000)
            value >= 1_000_000 -> String.format(Locale.US, "%.2f M", value / 1_000_000)
            value >= 1_000 -> String.format(Locale.US, "%.1f K", value / 1_000)
            else -> String.format(Locale.US, "%.1f", value)
        }
    }

    fun formatEnergyCompact(value: Double): String {
        return when {
            value >= 1_000_000_000 -> String.format(Locale.US, "%.1fB", value / 1_000_000_000)
            value >= 1_000_000 -> String.format(Locale.US, "%.1fM", value / 1_000_000)
            value >= 1_000 -> String.format(Locale.US, "%.1fK", value / 1_000)
            else -> String.format(Locale.US, "%.0f", value)
        }
    }

    override fun onCleared() {
        super.onCleared()
        tickJob?.cancel()
        saveJob?.cancel()
        boosterJob?.cancel()
    }
}
