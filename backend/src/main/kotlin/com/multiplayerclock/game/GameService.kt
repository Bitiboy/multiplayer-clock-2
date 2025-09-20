package com.multiplayerclock.game

import com.multiplayerclock.lobby.Lobby
import com.multiplayerclock.player.Player
import com.multiplayerclock.player.PlayerRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime

@Service
@Transactional
class GameService(
    private val gameRepository: GameRepository,
    private val gameStateRepository: GameStateRepository,
    private val playerRepository: PlayerRepository
) {
    
    fun createGame(lobby: Lobby): Game {
        val players = playerRepository.findByLobbyId(lobby.id)
        if (players.isEmpty()) {
            throw IllegalArgumentException("No players in lobby")
        }
        
        // Sort players by seat number to ensure consistent order
        val sortedPlayers = players.sortedBy { it.seatNumber }
        val firstPlayer = sortedPlayers.first()
        
        val game = Game(
            lobbyId = lobby.id,
            currentPlayerId = firstPlayer.id,
            totalTimeMinutes = lobby.totalTimeMinutes,
            timeIncrementSeconds = lobby.timeIncrementSeconds
        )
        val savedGame = gameRepository.save(game)
        
        // Create game states for each player
        val totalTimeSeconds = lobby.totalTimeMinutes * 60
        sortedPlayers.forEach { player ->
            val gameState = GameState(
                gameId = savedGame.id,
                playerId = player.id,
                remainingTimeSeconds = totalTimeSeconds,
                isActive = player.id == firstPlayer.id, // Only first player is active initially
                lastTurnStartedAt = if (player.id == firstPlayer.id) LocalDateTime.now() else null
            )
            gameStateRepository.save(gameState)
        }
        
        return savedGame
    }
    
    fun getGameByLobbyId(lobbyId: Long): Game? {
        return gameRepository.findByLobbyIdAndIsActiveTrue(lobbyId)
    }
    
    fun getGameStates(gameId: Long): List<GameState> {
        return gameStateRepository.findByGameId(gameId)
    }
    
    fun getCurrentPlayerGameState(gameId: Long): GameState? {
        return gameStateRepository.findByGameIdAndIsActiveTrue(gameId).firstOrNull()
    }
    
    fun endTurn(gameId: Long, currentPlayerId: Long): Game {
        val game = gameRepository.findById(gameId)
            .orElseThrow { IllegalArgumentException("Game not found") }
        
        val players = playerRepository.findByLobbyId(game.lobbyId)
        val sortedPlayers = players.sortedBy { it.seatNumber }
        
        // Find current player index
        val currentIndex = sortedPlayers.indexOfFirst { it.id == currentPlayerId }
        if (currentIndex == -1) {
            throw IllegalArgumentException("Current player not found")
        }
        
        // Calculate next player (cycle back to first if at end)
        val nextIndex = (currentIndex + 1) % sortedPlayers.size
        val nextPlayer = sortedPlayers[nextIndex]
        
        // Update current player's game state (add time increment)
        val currentPlayerState = gameStateRepository.findByGameIdAndPlayerId(gameId, currentPlayerId)
            ?: throw IllegalArgumentException("Current player game state not found")
        
        val updatedCurrentState = currentPlayerState.copy(
            isActive = false,
            remainingTimeSeconds = currentPlayerState.remainingTimeSeconds + game.timeIncrementSeconds
        )
        gameStateRepository.save(updatedCurrentState)
        
        // Update next player's game state (start their turn)
        val nextPlayerState = gameStateRepository.findByGameIdAndPlayerId(gameId, nextPlayer.id)
            ?: throw IllegalArgumentException("Next player game state not found")
        
        val updatedNextState = nextPlayerState.copy(
            isActive = true,
            lastTurnStartedAt = LocalDateTime.now()
        )
        gameStateRepository.save(updatedNextState)
        
        // Update game with new current player
        val updatedGame = game.copy(currentPlayerId = nextPlayer.id)
        return gameRepository.save(updatedGame)
    }
    
    fun updateRemainingTime(gameId: Long, playerId: Long, remainingTimeSeconds: Int) {
        val gameState = gameStateRepository.findByGameIdAndPlayerId(gameId, playerId)
            ?: throw IllegalArgumentException("Game state not found")
        
        val updatedState = gameState.copy(remainingTimeSeconds = remainingTimeSeconds)
        gameStateRepository.save(updatedState)
    }
    
    fun endGame(gameId: Long) {
        val game = gameRepository.findById(gameId)
            .orElseThrow { IllegalArgumentException("Game not found") }
        
        val updatedGame = game.copy(
            isActive = false,
            endedAt = LocalDateTime.now()
        )
        gameRepository.save(updatedGame)
        
        // Deactivate all game states
        val gameStates = gameStateRepository.findByGameId(gameId)
        gameStates.forEach { state ->
            val updatedState = state.copy(isActive = false)
            gameStateRepository.save(updatedState)
        }
    }
}
