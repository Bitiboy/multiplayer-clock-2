package com.multiplayerclock.player

import com.multiplayerclock.player.Player
import com.multiplayerclock.player.PlayerService
import com.multiplayerclock.lobby.LobbyService
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/players")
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
        
        try {
            val seatNumber = lobbyService.getNextAvailableSeat(lobby.id)
            val player = playerService.createPlayer(lobby, request.name, request.color, seatNumber)
            
            return ResponseEntity.ok(PlayerResponse.fromPlayer(player))
        } catch (e: IllegalArgumentException) {
            return ResponseEntity.badRequest().build()
        }
    }
    
    @PutMapping("/{playerId}/name")
    fun updatePlayerName(
        @PathVariable playerId: Long,
        @RequestBody request: UpdateNameRequest
    ): ResponseEntity<PlayerResponse> {
        try {
            val player = playerService.updatePlayerName(playerId, request.name)
            return ResponseEntity.ok(PlayerResponse.fromPlayer(player))
        } catch (e: IllegalArgumentException) {
            return ResponseEntity.badRequest().build()
        }
    }
    
    @PutMapping("/{playerId}/color")
    fun updatePlayerColor(
        @PathVariable playerId: Long,
        @RequestBody request: UpdateColorRequest
    ): ResponseEntity<PlayerResponse> {
        try {
            val player = playerService.updatePlayerColor(playerId, request.color)
            return ResponseEntity.ok(PlayerResponse.fromPlayer(player))
        } catch (e: IllegalArgumentException) {
            return ResponseEntity.badRequest().build()
        }
    }
    
    @PutMapping("/{playerId}/ready")
    fun updatePlayerReadyStatus(
        @PathVariable playerId: Long,
        @RequestBody request: UpdateReadyRequest
    ): ResponseEntity<PlayerResponse> {
        try {
            val player = playerService.updatePlayerReadyStatus(playerId, request.isReady)
            return ResponseEntity.ok(PlayerResponse.fromPlayer(player))
        } catch (e: IllegalArgumentException) {
            return ResponseEntity.badRequest().build()
        }
    }
    
    @DeleteMapping("/{playerId}")
    fun removePlayer(@PathVariable playerId: Long): ResponseEntity<Void> {
        playerService.removePlayer(playerId)
        return ResponseEntity.ok().build()
    }
    
    @DeleteMapping("/{playerId}/kick")
    fun kickPlayer(
        @PathVariable playerId: Long,
        @RequestHeader("hostId") hostId: Long
    ): ResponseEntity<Void> {
        try {
            playerService.kickPlayer(hostId, playerId)
            return ResponseEntity.ok().build()
        } catch (e: IllegalArgumentException) {
            return ResponseEntity.badRequest().build()
        }
    }
    
    @DeleteMapping("/{playerId}/leave")
    fun leavePlayer(@PathVariable playerId: Long): ResponseEntity<Void> {
        try {
            playerService.leavePlayer(playerId)
            return ResponseEntity.ok().build()
        } catch (e: IllegalArgumentException) {
            return ResponseEntity.badRequest().build()
        }
    }
    
    @GetMapping("/colors/{lobbyId}")
    fun getAvailableColors(@PathVariable lobbyId: Long): ResponseEntity<List<String>> {
        try {
            val lobby = lobbyService.getLobbyById(lobbyId)
                ?: return ResponseEntity.notFound().build()
            val colors = playerService.getAvailableColors(lobby)
            return ResponseEntity.ok(colors)
        } catch (e: IllegalArgumentException) {
            return ResponseEntity.badRequest().build()
        }
    }
}

data class JoinLobbyRequest(
    val lobbyCode: String,
    val name: String?,
    val color: String?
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
