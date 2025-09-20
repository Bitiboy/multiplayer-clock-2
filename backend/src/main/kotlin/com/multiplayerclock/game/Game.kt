package com.multiplayerclock.game

import jakarta.persistence.*
import java.time.LocalDateTime

@Entity
@Table(name = "games")
data class Game(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,

    @Column(nullable = false)
    val lobbyId: Long,

    @Column(nullable = false)
    val currentPlayerId: Long,

    @Column(nullable = false)
    val totalTimeMinutes: Int,

    @Column(nullable = false)
    val timeIncrementSeconds: Int,

    @Column(nullable = false)
    val isActive: Boolean = true,

    @Column(nullable = false)
    val startedAt: LocalDateTime = LocalDateTime.now(),

    @Column
    val endedAt: LocalDateTime? = null
)
