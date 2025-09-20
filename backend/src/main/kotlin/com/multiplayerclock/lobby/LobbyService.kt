package com.multiplayerclock.lobby

import com.multiplayerclock.game.GameService
import com.multiplayerclock.player.PlayerRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
@Transactional
class LobbyService(
    private val lobbyRepository: LobbyRepository,
    private val playerRepository: PlayerRepository,
    private val gameService: GameService
) {
    
    fun createLobby(hostId: Long, maxSeats: Int = 2): Lobby {
        val code = generateUniqueLobbyCode()
        val lobby = Lobby(
            code = code,
            hostId = hostId,
            maxSeats = maxSeats
        )
        return lobbyRepository.save(lobby)
    }
    
    fun findLobbyByCode(code: String): Lobby? {
        return lobbyRepository.findByCode(code)
    }
    
    fun getLobbyById(id: Long): Lobby? {
        return lobbyRepository.findById(id).orElse(null)
    }
    
    fun addSeat(lobbyId: Long, hostId: Long): Lobby {
        val lobby = lobbyRepository.findById(lobbyId)
            .orElseThrow { IllegalArgumentException("Lobby not found") }
        
        // Verify that the requestor is the host
        if (lobby.hostId != hostId) {
            throw IllegalArgumentException("Only the host can add seats")
        }
        
        if (lobby.maxSeats >= 10) {
            throw IllegalArgumentException("Maximum seats limit reached")
        }
        
        val updatedLobby = lobby.copy(maxSeats = lobby.maxSeats + 1)
        return lobbyRepository.save(updatedLobby)
    }
    
    fun removeSeat(lobbyId: Long, hostId: Long): Lobby {
        val lobby = lobbyRepository.findById(lobbyId)
            .orElseThrow { IllegalArgumentException("Lobby not found") }
        
        // Verify that the requestor is the host
        if (lobby.hostId != hostId) {
            throw IllegalArgumentException("Only the host can remove seats")
        }
        
        if (lobby.maxSeats <= 2) {
            throw IllegalArgumentException("Minimum seats limit reached")
        }
        
        val players = playerRepository.findByLobbyId(lobbyId)
        val openSeats = lobby.maxSeats - players.size
        
        if (openSeats <= 0) {
            throw IllegalArgumentException("Cannot remove seat with players in it")
        }
        
        val updatedLobby = lobby.copy(maxSeats = lobby.maxSeats - 1)
        return lobbyRepository.save(updatedLobby)
    }
    
    fun updateGameSettings(lobbyId: Long, hostId: Long, totalTimeMinutes: Int, timeIncrementSeconds: Int): Lobby {
        val lobby = lobbyRepository.findById(lobbyId)
            .orElseThrow { IllegalArgumentException("Lobby not found") }
        
        // Verify that the requestor is the host
        if (lobby.hostId != hostId) {
            throw IllegalArgumentException("Only the host can update game settings")
        }
        
        val updatedLobby = lobby.copy(
            totalTimeMinutes = totalTimeMinutes,
            timeIncrementSeconds = timeIncrementSeconds
        )
        return lobbyRepository.save(updatedLobby)
    }
    
    fun startGame(lobbyId: Long, hostId: Long): Lobby {
        val lobby = lobbyRepository.findById(lobbyId)
            .orElseThrow { IllegalArgumentException("Lobby not found") }
        
        // Verify that the requestor is the host
        if (lobby.hostId != hostId) {
            throw IllegalArgumentException("Only the host can start the game")
        }
        
        val players = playerRepository.findByLobbyId(lobbyId)
        val allPlayersReady = players.isNotEmpty() && players.all { it.isReady }
        
        if (!allPlayersReady) {
            throw IllegalArgumentException("Not all players are ready")
        }
        
        val updatedLobby = lobby.copy(isGameStarted = true)
        val savedLobby = lobbyRepository.save(updatedLobby)
        
        // Create the game
        gameService.createGame(savedLobby)
        
        return savedLobby
    }
    
    fun getNextAvailableSeat(lobbyId: Long): Int {
        val players = playerRepository.findByLobbyId(lobbyId)
        val occupiedSeats = players.map { it.seatNumber }.toSet()
        
        val lobby = lobbyRepository.findById(lobbyId)
            .orElseThrow { IllegalArgumentException("Lobby not found") }
        
        for (seatNumber in 1..lobby.maxSeats) {
            if (!occupiedSeats.contains(seatNumber)) {
                return seatNumber
            }
        }
        
        throw IllegalArgumentException("No available seats")
    }
    
    fun isLobbyOpen(lobby: Lobby): Boolean {
        if (lobby.isGameStarted) return false
        
        val players = playerRepository.findByLobbyId(lobby.id)
        return players.size < lobby.maxSeats
    }
    
    fun canRemoveSeat(lobbyId: Long): Boolean {
        val lobby = lobbyRepository.findById(lobbyId)
            .orElseThrow { IllegalArgumentException("Lobby not found") }
        
        if (lobby.maxSeats <= 2) return false
        
        val players = playerRepository.findByLobbyId(lobbyId)
        val openSeats = lobby.maxSeats - players.size
        
        return openSeats > 0
    }
    
    fun closeLobby(lobbyId: Long, hostId: Long) {
        val lobby = lobbyRepository.findById(lobbyId)
            .orElseThrow { IllegalArgumentException("Lobby not found") }
        
        // Verify that the requestor is the host
        if (lobby.hostId != hostId) {
            throw IllegalArgumentException("Only the host can close the lobby")
        }
        
        lobbyRepository.deleteById(lobbyId)
    }
    
    private fun generateUniqueLobbyCode(): String {
        val characters = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789"
        var code: String
        do {
            code = (1..6)
                .map { characters.random() }
                .joinToString("")
        } while (lobbyRepository.findByCode(code) != null)
        return code
    }
}
