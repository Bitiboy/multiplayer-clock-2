package com.multiplayerclock.controller

import com.multiplayerclock.player.Player
import com.multiplayerclock.player.PlayerService
import com.multiplayerclock.lobby.LobbyService
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/players")
@CrossOrigin(origins = ["http://localhost:5173"])
class PlayerController(
    private val playerService: PlayerService,
    private val lobbyService: LobbyService
) {
    
    @PostMapping("/join")
    fun joinLobby(@RequestBody request: JoinLobbyRequest): ResponseEntity<PlayerResponse> {
        val lobby = lobbyService.findLobbyByCode(request.lobbyCode)
            ?: return ResponseEntity.badRequest().build()
        
        if (!lobbyService.isLobbyOpen(lobby)) {
            return ResponseEntity.badRequest().build()
        }
        
        val seatNumber = lobbyService.getNextAvailableSeat(lobby.id)
        val player = playerService.createPlayer(lobby, request.name, request.color, seatNumber)
        
        return ResponseEntity.ok(PlayerResponse.fromPlayer(player))
    }
    
    @PutMapping("/{playerId}/name")
    fun updatePlayerName(
        @PathVariable playerId: Long,
        @RequestBody request: UpdateNameRequest
    ): ResponseEntity<PlayerResponse> {
        val player = playerService.updatePlayerName(playerId, request.name)
        return ResponseEntity.ok(PlayerResponse.fromPlayer(player))
    }
    
    @PutMapping("/{playerId}/color")
    fun updatePlayerColor(
        @PathVariable playerId: Long,
        @RequestBody request: UpdateColorRequest
    ): ResponseEntity<PlayerResponse> {
        val player = playerService.updatePlayerColor(playerId, request.color)
        return ResponseEntity.ok(PlayerResponse.fromPlayer(player))
    }
    
    @PutMapping("/{playerId}/ready")
    fun updatePlayerReadyStatus(
        @PathVariable playerId: Long,
        @RequestBody request: UpdateReadyRequest
    ): ResponseEntity<PlayerResponse> {
        val player = playerService.updatePlayerReadyStatus(playerId, request.isReady)
        return ResponseEntity.ok(PlayerResponse.fromPlayer(player))
    }
    
    @DeleteMapping("/{playerId}")
    fun removePlayer(@PathVariable playerId: Long): ResponseEntity<Void> {
        playerService.removePlayer(playerId)
        return ResponseEntity.ok().build()
    }
}

data class JoinLobbyRequest(
    val lobbyCode: String,
    val name: String,
    val color: String
)

data class UpdateNameRequest(
    val name: String
)

data class UpdateColorRequest(
    val color: String
)

data class UpdateReadyRequest(
    val isReady: Boolean
)
