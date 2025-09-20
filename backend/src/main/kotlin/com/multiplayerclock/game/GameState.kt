package com.multiplayerclock.game

import jakarta.persistence.*
import java.time.LocalDateTime

@Entity
@Table(name = "game_states")
data class GameState(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,

    @Column(nullable = false)
    val gameId: Long,

    @Column(nullable = false)
    val playerId: Long,

    @Column(nullable = false)
    val remainingTimeSeconds: Int,

    @Column(nullable = false)
    val isActive: Boolean = true,

    @Column
    val lastTurnStartedAt: LocalDateTime? = null
)
