package com.example.data.repository

import com.example.data.database.GameState
import com.example.data.database.GameStateDao
import kotlinx.coroutines.flow.Flow

class GameRepository(private val gameStateDao: GameStateDao) {
    val gameStateFlow: Flow<GameState?> = gameStateDao.getGameStateFlow()

    suspend fun getGameState(): GameState? = gameStateDao.getGameStateDirect()

    suspend fun saveGameState(state: GameState) {
        gameStateDao.saveGameState(state)
    }
}
