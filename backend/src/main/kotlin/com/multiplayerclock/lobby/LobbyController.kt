package com.multiplayerclock.lobby

import com.multiplayerclock.lobby.Lobby
import com.multiplayerclock.lobby.LobbyService
import com.multiplayerclock.player.Player
import com.multiplayerclock.player.PlayerService
import com.multiplayerclock.player.PlayerResponse
import com.multiplayerclock.lobby.LobbyResponse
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
    
    @PutMapping("/{lobbyId}/seats/add")
    fun addSeat(@PathVariable lobbyId: Long): ResponseEntity<LobbyResponse> {
        val lobby = lobbyService.addSeat(lobbyId)
        return ResponseEntity.ok(LobbyResponse.fromLobby(lobby))
    }
    
    @PutMapping("/{lobbyId}/seats/remove")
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
}

data class CreateLobbyRequest(
    val hostId: Long,
    val maxSeats: Int
)

data class GameSettingsRequest(
    val totalTimeMinutes: Int,
    val timeIncrementSeconds: Int
)

