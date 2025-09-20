package com.multiplayerclock.game

import com.multiplayerclock.lobby.LobbyService
import com.multiplayerclock.player.PlayerRepository
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/games")
class GameController(
    private val gameService: GameService,
    private val lobbyService: LobbyService,
    private val playerRepository: PlayerRepository
) {
    
    @PostMapping("/start/{lobbyId}")
    fun startGame(
        @PathVariable lobbyId: Long,
        @RequestHeader("hostId") hostId: Long
    ): ResponseEntity<GameResponse> {
        try {
            val lobby = lobbyService.getLobbyById(lobbyId)
                ?: return ResponseEntity.notFound().build()
            
            // Verify host
            if (lobby.hostId != hostId) {
                return ResponseEntity.badRequest().build()
            }
            
            // Start the lobby game
            lobbyService.startGame(lobbyId, hostId)
            
            // Create the game
            val game = gameService.createGame(lobby)
            
            return ResponseEntity.ok(GameResponse.fromGame(game))
        } catch (e: IllegalArgumentException) {
            return ResponseEntity.badRequest().build()
        }
    }
    
    @GetMapping("/lobby/{lobbyId}")
    fun getGameByLobbyId(@PathVariable lobbyId: Long): ResponseEntity<GameResponse> {
        val game = gameService.getGameByLobbyId(lobbyId)
            ?: return ResponseEntity.notFound().build()
        
        return ResponseEntity.ok(GameResponse.fromGame(game))
    }
    
    @GetMapping("/{gameId}/states")
    fun getGameStates(@PathVariable gameId: Long): ResponseEntity<List<GameStateResponse>> {
        val gameStates = gameService.getGameStates(gameId)
        val responses = gameStates.map { GameStateResponse.fromGameState(it) }
        return ResponseEntity.ok(responses)
    }
    
    @GetMapping("/{gameId}/current-player")
    fun getCurrentPlayer(@PathVariable gameId: Long): ResponseEntity<CurrentPlayerResponse> {
        val game = gameService.getGameByLobbyId(gameService.getGameByLobbyId(gameId)?.lobbyId ?: 0)
            ?: return ResponseEntity.notFound().build()
        
        val currentPlayer = playerRepository.findById(game.currentPlayerId)
            .orElse(null) ?: return ResponseEntity.notFound().build()
        
        val currentGameState = gameService.getCurrentPlayerGameState(gameId)
            ?: return ResponseEntity.notFound().build()
        
        val response = CurrentPlayerResponse(
            playerId = currentPlayer.id,
            playerName = currentPlayer.name,
            seatNumber = currentPlayer.seatNumber,
            remainingTimeSeconds = currentGameState.remainingTimeSeconds,
            turnStartedAt = currentGameState.lastTurnStartedAt?.toString()
        )
        
        return ResponseEntity.ok(response)
    }
    
    @PostMapping("/{gameId}/end-turn")
    fun endTurn(
        @PathVariable gameId: Long,
        @RequestHeader("playerId") playerId: Long
    ): ResponseEntity<GameResponse> {
        try {
            val game = gameService.endTurn(gameId, playerId)
            return ResponseEntity.ok(GameResponse.fromGame(game))
        } catch (e: IllegalArgumentException) {
            return ResponseEntity.badRequest().build()
        }
    }
    
    @PutMapping("/{gameId}/time")
    fun updateTime(
        @PathVariable gameId: Long,
        @RequestHeader("playerId") playerId: Long,
        @RequestBody request: UpdateTimeRequest
    ): ResponseEntity<Void> {
        try {
            gameService.updateRemainingTime(gameId, playerId, request.remainingTimeSeconds)
            return ResponseEntity.ok().build()
        } catch (e: IllegalArgumentException) {
            return ResponseEntity.badRequest().build()
        }
    }
    
    @PostMapping("/{gameId}/end")
    fun endGame(
        @PathVariable gameId: Long,
        @RequestHeader("hostId") hostId: Long
    ): ResponseEntity<Void> {
        try {
            val game = gameService.getGameByLobbyId(gameService.getGameByLobbyId(gameId)?.lobbyId ?: 0)
                ?: return ResponseEntity.notFound().build()
            
            val lobby = lobbyService.getLobbyById(game.lobbyId)
                ?: return ResponseEntity.notFound().build()
            
            // Verify host
            if (lobby.hostId != hostId) {
                return ResponseEntity.badRequest().build()
            }
            
            gameService.endGame(gameId)
            return ResponseEntity.ok().build()
        } catch (e: IllegalArgumentException) {
            return ResponseEntity.badRequest().build()
        }
    }
}

data class GameResponse(
    val id: Long,
    val lobbyId: Long,
    val currentPlayerId: Long,
    val totalTimeMinutes: Int,
    val timeIncrementSeconds: Int,
    val isActive: Boolean,
    val startedAt: String
) {
    companion object {
        fun fromGame(game: Game): GameResponse {
            return GameResponse(
                id = game.id,
                lobbyId = game.lobbyId,
                currentPlayerId = game.currentPlayerId,
                totalTimeMinutes = game.totalTimeMinutes,
                timeIncrementSeconds = game.timeIncrementSeconds,
                isActive = game.isActive,
                startedAt = game.startedAt.toString()
            )
        }
    }
}

data class GameStateResponse(
    val id: Long,
    val gameId: Long,
    val playerId: Long,
    val remainingTimeSeconds: Int,
    val isActive: Boolean,
    val turnStartedAt: String?
) {
    companion object {
        fun fromGameState(gameState: GameState): GameStateResponse {
            return GameStateResponse(
                id = gameState.id,
                gameId = gameState.gameId,
                playerId = gameState.playerId,
                remainingTimeSeconds = gameState.remainingTimeSeconds,
                isActive = gameState.isActive,
                turnStartedAt = gameState.lastTurnStartedAt?.toString()
            )
        }
    }
}

data class CurrentPlayerResponse(
    val playerId: Long,
    val playerName: String,
    val seatNumber: Int,
    val remainingTimeSeconds: Int,
    val turnStartedAt: String?
)

data class UpdateTimeRequest(
    val remainingTimeSeconds: Int
)
