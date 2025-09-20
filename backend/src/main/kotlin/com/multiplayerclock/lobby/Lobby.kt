package com.multiplayerclock.lobby

import jakarta.persistence.*
import com.multiplayerclock.player.Player
import jakarta.validation.constraints.Max
import jakarta.validation.constraints.Min
import java.time.LocalDateTime

@Entity
@Table(name = "lobbies")
data class Lobby(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,

    @Column(unique = true, nullable = false, length = 6)
    val code: String,

    @Column(nullable = false)
    val hostId: Long,

    @Min(value = 2, message = "Minimum seats must be 2")
    @Max(value = 10, message = "Maximum seats must be 10")
    @Column(nullable = false)
    val maxSeats: Int = 2,

    @Column(nullable = false)
    val isGameStarted: Boolean = false,

    @Column(nullable = false)
    val createdAt: LocalDateTime = LocalDateTime.now(),

    // Game settings
    @Column(nullable = false)
    val totalTimeMinutes: Int = 10,

    @Column(nullable = false)
    val timeIncrementSeconds: Int = 30,

    @OneToMany(mappedBy = "lobby", cascade = [CascadeType.ALL], fetch = FetchType.LAZY)
    val players: List<Player> = emptyList()
)
