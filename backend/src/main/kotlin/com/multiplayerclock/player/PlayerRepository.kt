package com.multiplayerclock.player

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface PlayerRepository : JpaRepository<Player, Long> {
    fun findByLobbyId(lobbyId: Long): List<Player>
    fun findByLobbyIdAndSeatNumber(lobbyId: Long, seatNumber: Int): Player?
    fun existsByLobbyIdAndName(lobbyId: Long, name: String): Boolean
    fun existsByLobbyIdAndColor(lobbyId: Long, color: String): Boolean
    fun findByLobbyIdAndSeatNumberGreaterThan(lobbyId: Long, seatNumber: Int): List<Player>
}
