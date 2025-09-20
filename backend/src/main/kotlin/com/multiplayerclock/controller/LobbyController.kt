package com.multiplayerclock.controller

import com.multiplayerclock.lobby.Lobby
import com.multiplayerclock.lobby.LobbyService
import com.multiplayerclock.player.Player
import com.multiplayerclock.player.PlayerService
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/lobbies")
@CrossOrigin(origins = ["http://localhost:5173"])
class LobbyController(
    private val lobbyService: LobbyService,
    private val playerService: PlayerService
) {
    
    @PostMapping
    fun createLobby(@RequestBody request: CreateLobbyRequest): ResponseEntity<LobbyResponse> {
        val lobby = lobbyService.createLobby(request.hostId, request.maxSeats)
        return ResponseEntity.ok(LobbyResponse.fromLobby(lobby))
    }
    
    @GetMapping("/{code}")
    fun getLobbyByCode(@PathVariable code: String): ResponseEntity<LobbyResponse> {
        val lobby = lobbyService.findLobbyByCode(code)
            ?: return ResponseEntity.notFound().build()
        
        return ResponseEntity.ok(LobbyResponse.fromLobby(lobby))
    }
    
    @PostMapping("/{lobbyId}/seats")
    fun addSeat(@PathVariable lobbyId: Long): ResponseEntity<LobbyResponse> {
        val lobby = lobbyService.addSeat(lobbyId)
        return ResponseEntity.ok(LobbyResponse.fromLobby(lobby))
    }
    
    @DeleteMapping("/{lobbyId}/seats")
    fun removeSeat(@PathVariable lobbyId: Long): ResponseEntity<LobbyResponse> {
        val lobby = lobbyService.removeSeat(lobbyId)
        return ResponseEntity.ok(LobbyResponse.fromLobby(lobby))
    }
    
    @PutMapping("/{lobbyId}/settings")
    fun updateGameSettings(
        @PathVariable lobbyId: Long,
        @RequestBody request: GameSettingsRequest
    ): ResponseEntity<LobbyResponse> {
        val lobby = lobbyService.updateGameSettings(
            lobbyId,
            request.totalTimeMinutes,
            request.timeIncrementSeconds
        )
        return ResponseEntity.ok(LobbyResponse.fromLobby(lobby))
    }
    
    @PostMapping("/{lobbyId}/start")
    fun startGame(@PathVariable lobbyId: Long): ResponseEntity<LobbyResponse> {
        val lobby = lobbyService.startGame(lobbyId)
        return ResponseEntity.ok(LobbyResponse.fromLobby(lobby))
    }
    
    @GetMapping("/{lobbyId}/players")
    fun getPlayers(@PathVariable lobbyId: Long): ResponseEntity<List<PlayerResponse>> {
        val players = playerService.getPlayersByLobbyId(lobbyId)
        return ResponseEntity.ok(players.map { PlayerResponse.fromPlayer(it) })
    }
    
    @DeleteMapping("/{lobbyId}")
    fun closeLobby(@PathVariable lobbyId: Long): ResponseEntity<Void> {
        lobbyService.closeLobby(lobbyId)
        return ResponseEntity.ok().build()
    }
}

data class CreateLobbyRequest(
    val hostId: Long,
    val maxSeats: Int = 2
)

data class GameSettingsRequest(
    val totalTimeMinutes: Int,
    val timeIncrementSeconds: Int
)

data class LobbyResponse(
    val id: Long,
    val code: String,
    val hostId: Long,
    val maxSeats: Int,
    val isGameStarted: Boolean,
    val totalTimeMinutes: Int,
    val timeIncrementSeconds: Int
) {
    companion object {
        fun fromLobby(lobby: Lobby): LobbyResponse {
            return LobbyResponse(
                id = lobby.id,
                code = lobby.code,
                hostId = lobby.hostId,
                maxSeats = lobby.maxSeats,
                isGameStarted = lobby.isGameStarted,
                totalTimeMinutes = lobby.totalTimeMinutes,
                timeIncrementSeconds = lobby.timeIncrementSeconds
            )
        }
    }
}

data class PlayerResponse(
    val id: Long,
    val name: String,
    val color: String,
    val isReady: Boolean,
    val seatNumber: Int
) {
    companion object {
        fun fromPlayer(player: Player): PlayerResponse {
            return PlayerResponse(
                id = player.id,
                name = player.name,
                color = player.color,
                isReady = player.isReady,
                seatNumber = player.seatNumber
            )
        }
    }
}
