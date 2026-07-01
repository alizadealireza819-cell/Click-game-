package com.example.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "game_state")
data class GameState(
    @PrimaryKey val id: Int = 1,
    val energy: Double = 0.0,
    val clickPowerLevel: Int = 1,
    val droneLevel: Int = 0,
    val reactorLevel: Int = 0,
    val fusionLevel: Int = 0,
    val totalClicks: Long = 0L,
    val totalEnergyEarned: Double = 0.0,
    val lastActiveTime: Long = System.currentTimeMillis(),
    val unlockedAchievements: String = "",
    val claimedAchievements: String = "",
    val isDarkMode: Boolean = true,
    val selectedThemeIndex: Int = 0,
    val playerName: String = "Operator",
    val quantumTimeRemaining: Float = 0f,
    val quantumCooldownRemaining: Float = 0f,
    val autoPulseTimeRemaining: Float = 0f,
    val autoPulseCooldownRemaining: Float = 0f,
    val chronosTimeRemaining: Float = 0f,
    val chronosCooldownRemaining: Float = 0f,
    val fluxCooldownRemaining: Float = 0f,
    val dailyMissionsTimestamp: Long = 0L,
    val dailyClicks: Long = 0L,
    val dailyUpgrades: Int = 0,
    val dailyEnergyGenerated: Double = 0.0,
    val claimedMissions: String = "",
    val selectedLanguage: String = "en"
)
