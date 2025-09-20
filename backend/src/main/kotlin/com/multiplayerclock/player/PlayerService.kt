package com.multiplayerclock.player

import com.multiplayerclock.lobby.Lobby
import com.multiplayerclock.lobby.LobbyService
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
@Transactional
class PlayerService(
    private val playerRepository: PlayerRepository,
    private val nameColorService: NameColorService
) {
    
    fun createPlayer(lobby: Lobby, name: String?, color: String?, seatNumber: Int): Player {
        // Generate random name if not provided
        val playerName = name?.takeIf { it.isNotBlank() } 
            ?: nameColorService.generateUniqueName(lobby, playerRepository)
            
        // Assign random color if not provided
        val playerColor = color?.takeIf { it.isNotBlank() }
            ?: nameColorService.getRandomAvailableColor(lobby, playerRepository)
        
        val player = Player(
            name = playerName,
            color = playerColor,
            seatNumber = seatNumber,
            lobby = lobby
        )
        return playerRepository.save(player)
    }
    
    fun createHostPlayer(lobby: Lobby, hostId: Long): Player {
        // Host is always assigned to seat 1 with random name and color
        val hostName = nameColorService.generateUniqueName(lobby, playerRepository)
        val hostColor = nameColorService.getRandomAvailableColor(lobby, playerRepository)
        
        val player = Player(
            name = hostName,
            color = hostColor,
            seatNumber = 1,
            lobby = lobby
        )
        return playerRepository.save(player)
    }
    
    fun updatePlayerName(playerId: Long, newName: String): Player {
        val player = playerRepository.findById(playerId)
            .orElseThrow { IllegalArgumentException("Player not found") }
        
        // Validate name format
        if (!newName.matches("^[a-zA-Z]+$".toRegex())) {
            throw IllegalArgumentException("Name can only contain letters")
        }
        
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
    
    fun kickPlayer(hostId: Long, playerId: Long) {
        val player = playerRepository.findById(playerId)
            .orElseThrow { IllegalArgumentException("Player not found") }
        
        val lobby = player.lobby!!
        
        // Verify that the requestor is the host
        if (lobby.hostId != hostId) {
            throw IllegalArgumentException("Only the host can kick players")
        }
        
        // Host cannot kick themselves
        if (player.seatNumber == 1) {
            throw IllegalArgumentException("Host cannot kick themselves")
        }
        
        playerRepository.deleteById(playerId)
    }
    
    fun leavePlayer(playerId: Long) {
        val player = playerRepository.findById(playerId)
            .orElseThrow { IllegalArgumentException("Player not found") }
        
        // Host cannot leave, they must close the lobby instead
        if (player.seatNumber == 1) {
            throw IllegalArgumentException("Host cannot leave lobby, use close lobby instead")
        }
        
        playerRepository.deleteById(playerId)
    }
    
    fun getPlayerBySeatNumber(lobbyId: Long, seatNumber: Int): Player? {
        return playerRepository.findByLobbyIdAndSeatNumber(lobbyId, seatNumber)
    }
    
    fun getAvailableColors(lobby: Lobby): List<String> {
        return nameColorService.getAvailableColors(lobby, playerRepository)
    }
}
