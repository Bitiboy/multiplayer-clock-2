package com.multiplayerclock.game

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface GameRepository : JpaRepository<Game, Long> {
    fun findByLobbyId(lobbyId: Long): Game?
    fun findByLobbyIdAndIsActiveTrue(lobbyId: Long): Game?
}

@Repository
interface GameStateRepository : JpaRepository<GameState, Long> {
    fun findByGameId(gameId: Long): List<GameState>
    fun findByGameIdAndPlayerId(gameId: Long, playerId: Long): GameState?
    fun findByGameIdAndIsActiveTrue(gameId: Long): List<GameState>
}
