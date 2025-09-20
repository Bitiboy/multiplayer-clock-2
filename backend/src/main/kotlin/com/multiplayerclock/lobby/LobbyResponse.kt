package com.multiplayerclock.lobby

import com.multiplayerclock.player.PlayerResponse

data class LobbyResponse(
    val id: Long,
    val code: String,
    val hostId: Long,
    val maxSeats: Int,
    val isGameStarted: Boolean,
    val totalTimeMinutes: Int,
    val timeIncrementSeconds: Int,
    val players: List<PlayerResponse>
) {
    companion object {
        fun fromLobby(lobby: Lobby): LobbyResponse {
            return LobbyResponse(
                id = lobby.id,
                code = lobby.code,
                hostId = lobby.hostId,
                maxSeats = lobby.maxSeats,
                isGameStarted = lobby.isGameStarted,
                totalTimeMinutes = lobby.totalTimeMinutes,
                timeIncrementSeconds = lobby.timeIncrementSeconds,
                players = lobby.players.map { PlayerResponse.fromPlayer(it) }
            )
        }
    }
}
