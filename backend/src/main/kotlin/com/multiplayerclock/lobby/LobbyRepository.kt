package com.multiplayerclock.lobby

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface LobbyRepository : JpaRepository<Lobby, Long> {
    fun findByCode(code: String): Lobby?
    fun existsByCode(code: String): Boolean
}
