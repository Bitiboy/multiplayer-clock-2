package com.multiplayerclock.player

data class PlayerResponse(
    val id: Long,
    val name: String,
    val color: String,
    val isReady: Boolean,
    val seatNumber: Int,
    val lobbyId: Long
) {
    companion object {
        fun fromPlayer(player: Player): PlayerResponse {
            return PlayerResponse(
                id = player.id,
                name = player.name,
                color = player.color,
                isReady = player.isReady,
                seatNumber = player.seatNumber,
                lobbyId = player.lobby?.id ?: 0L
            )
        }
    }
}
