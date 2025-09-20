package com.multiplayerclock.player

import jakarta.persistence.*
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Pattern
import jakarta.validation.constraints.Size
import com.multiplayerclock.lobby.Lobby

@Entity
@Table(name = "players")
data class Player(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,

    @NotBlank(message = "Name is required")
    @Size(min = 1, max = 50, message = "Name must be between 1 and 50 characters")
    @Pattern(regexp = "^[a-zA-Z]+$", message = "Name can only contain letters")
    @Column(nullable = false)
    val name: String,

    @Column(nullable = false)
    val color: String,

    @Column(nullable = false)
    val isReady: Boolean = false,

    @Column(nullable = false)
    val seatNumber: Int,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "lobby_id", nullable = false)
    val lobby: Lobby? = null
)
