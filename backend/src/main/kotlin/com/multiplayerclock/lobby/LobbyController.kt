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
class LobbyController(
    private val lobbyService: LobbyService,
    private val playerService: PlayerService
) {
    
    @PostMapping
    fun createLobby(@RequestBody request: CreateLobbyRequest): ResponseEntity<LobbyResponse> {
        val lobby = lobbyService.createLobby(request.hostId, request.maxSeats)
        // Create the host player in seat 1
        playerService.createHostPlayer(lobby, request.hostId)
        
        return ResponseEntity.ok(LobbyResponse.fromLobby(lobby))
    }
    
    @GetMapping("/{code}")
    fun getLobbyByCode(@PathVariable code: String): ResponseEntity<LobbyResponse> {
        val lobby = lobbyService.findLobbyByCode(code)
            ?: return ResponseEntity.notFound().build()
        
        return ResponseEntity.ok(LobbyResponse.fromLobby(lobby))
    }
    
    @PutMapping("/{lobbyId}/seats/add")
    fun addSeat(
        @PathVariable lobbyId: Long,
        @RequestHeader("hostId") hostId: Long
    ): ResponseEntity<LobbyResponse> {
        try {
            val lobby = lobbyService.addSeat(lobbyId, hostId)
            return ResponseEntity.ok(LobbyResponse.fromLobby(lobby))
        } catch (e: IllegalArgumentException) {
            return ResponseEntity.badRequest().build()
        }
    }
    
    @PutMapping("/{lobbyId}/seats/remove")
    fun removeSeat(
        @PathVariable lobbyId: Long,
        @RequestHeader("hostId") hostId: Long
    ): ResponseEntity<LobbyResponse> {
        try {
            val lobby = lobbyService.removeSeat(lobbyId, hostId)
            return ResponseEntity.ok(LobbyResponse.fromLobby(lobby))
        } catch (e: IllegalArgumentException) {
            return ResponseEntity.badRequest().build()
        }
    }
    
    @GetMapping("/{lobbyId}/can-remove-seat")
    fun canRemoveSeat(@PathVariable lobbyId: Long): ResponseEntity<Map<String, Boolean>> {
        val canRemove = lobbyService.canRemoveSeat(lobbyId)
        return ResponseEntity.ok(mapOf("canRemove" to canRemove))
    }
    
    @PutMapping("/{lobbyId}/settings")
    fun updateGameSettings(
        @PathVariable lobbyId: Long,
        @RequestHeader("hostId") hostId: Long,
        @RequestBody request: GameSettingsRequest
    ): ResponseEntity<LobbyResponse> {
        try {
            val lobby = lobbyService.updateGameSettings(
                lobbyId, 
                hostId,
                request.totalTimeMinutes, 
                request.timeIncrementSeconds
            )
            return ResponseEntity.ok(LobbyResponse.fromLobby(lobby))
        } catch (e: IllegalArgumentException) {
            return ResponseEntity.badRequest().build()
        }
    }
    
    @PostMapping("/{lobbyId}/start")
    fun startGame(
        @PathVariable lobbyId: Long,
        @RequestHeader("hostId") hostId: Long
    ): ResponseEntity<LobbyResponse> {
        try {
            val lobby = lobbyService.startGame(lobbyId, hostId)
            return ResponseEntity.ok(LobbyResponse.fromLobby(lobby))
        } catch (e: IllegalArgumentException) {
            return ResponseEntity.badRequest().build()
        }
    }
    
    @DeleteMapping("/{lobbyId}")
    fun closeLobby(
        @PathVariable lobbyId: Long,
        @RequestHeader("hostId") hostId: Long
    ): ResponseEntity<Void> {
        try {
            lobbyService.closeLobby(lobbyId, hostId)
            return ResponseEntity.ok().build()
        } catch (e: IllegalArgumentException) {
            return ResponseEntity.badRequest().build()
        }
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

