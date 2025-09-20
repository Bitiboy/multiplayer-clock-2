package com.multiplayerclock.player

import com.multiplayerclock.lobby.Lobby
import com.multiplayerclock.lobby.LobbyService
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
@Transactional
class PlayerService(
    private val playerRepository: PlayerRepository,
    private val lobbyService: LobbyService
) {
    
    fun createPlayer(lobby: Lobby, name: String, color: String, seatNumber: Int): Player {
        val player = Player(
            name = name,
            color = color,
            seatNumber = seatNumber,
            lobby = lobby
        )
        return playerRepository.save(player)
    }
    
    fun updatePlayerName(playerId: Long, newName: String): Player {
        val player = playerRepository.findById(playerId)
            .orElseThrow { IllegalArgumentException("Player not found") }
        
        // Check if name is already taken in the lobby
        if (playerRepository.existsByLobbyIdAndName(player.lobby!!.id, newName)) {
            throw IllegalArgumentException("Name is already taken in this lobby")
        }
        
        val updatedPlayer = player.copy(name = newName)
        return playerRepository.save(updatedPlayer)
    }
    
    fun updatePlayerColor(playerId: Long, newColor: String): Player {
        val player = playerRepository.findById(playerId)
            .orElseThrow { IllegalArgumentException("Player not found") }
        
        // Check if color is already taken in the lobby
        if (playerRepository.existsByLobbyIdAndColor(player.lobby!!.id, newColor)) {
            throw IllegalArgumentException("Color is already taken in this lobby")
        }
        
        val updatedPlayer = player.copy(color = newColor)
        return playerRepository.save(updatedPlayer)
    }
    
    fun updatePlayerReadyStatus(playerId: Long, isReady: Boolean): Player {
        val player = playerRepository.findById(playerId)
            .orElseThrow { IllegalArgumentException("Player not found") }
        
        val updatedPlayer = player.copy(isReady = isReady)
        return playerRepository.save(updatedPlayer)
    }
    
    fun getPlayersByLobbyId(lobbyId: Long): List<Player> {
        return playerRepository.findByLobbyId(lobbyId)
    }
    
    fun removePlayer(playerId: Long) {
        playerRepository.deleteById(playerId)
    }
    
    fun getPlayerBySeatNumber(lobbyId: Long, seatNumber: Int): Player? {
        return playerRepository.findByLobbyIdAndSeatNumber(lobbyId, seatNumber)
    }
}
