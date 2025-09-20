package com.multiplayerclock.lobby

import com.multiplayerclock.player.PlayerRepository
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.test.context.TestPropertySource
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime

@SpringBootTest
@TestPropertySource(properties = [
    "spring.datasource.url=jdbc:h2:mem:testdb",
    "spring.datasource.driver-class-name=org.h2.Driver",
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "spring.h2.console.enabled=true"
])
@Transactional
@DisplayName("LobbyService Integration Tests")
class LobbyServiceTest {

    @Autowired
    private lateinit var lobbyService: LobbyService

    @Autowired
    private lateinit var lobbyRepository: LobbyRepository

    @Autowired
    private lateinit var playerRepository: PlayerRepository

    @BeforeEach
    fun setUp() {
        lobbyRepository.deleteAll()
        playerRepository.deleteAll()
    }

    @Nested
    @DisplayName("createLobby")
    inner class CreateLobbyTests {

        @Test
        @DisplayName("should create lobby with valid parameters")
        fun `should create lobby with valid parameters`() {
            // Given
            val hostId = 123L
            val maxSeats = 4

            // When
            val result = lobbyService.createLobby(hostId, maxSeats)

            // Then
            assertNotNull(result)
            assertTrue(result.id > 0)
            assertNotNull(result.code)
            assertEquals(6, result.code.length)
            assertTrue(result.code.matches(Regex("[A-Z0-9]{6}")))
            assertEquals(hostId, result.hostId)
            assertEquals(maxSeats, result.maxSeats)
            assertFalse(result.isGameStarted)
            assertEquals(10, result.totalTimeMinutes)
            assertEquals(30, result.timeIncrementSeconds)
            assertNotNull(result.createdAt)
        }

        @Test
        @DisplayName("should create lobby with default maxSeats when not provided")
        fun `should create lobby with default maxSeats when not provided`() {
            // Given
            val hostId = 456L

            // When
            val result = lobbyService.createLobby(hostId)

            // Then
            assertNotNull(result)
            assertEquals(2, result.maxSeats) // default value
            assertEquals(hostId, result.hostId)
        }

        @Test
        @DisplayName("should create lobby with minimum valid maxSeats")
        fun `should create lobby with minimum valid maxSeats`() {
            // Given
            val hostId = 111L
            val maxSeats = 2 // minimum allowed

            // When
            val result = lobbyService.createLobby(hostId, maxSeats)

            // Then
            assertNotNull(result)
            assertEquals(maxSeats, result.maxSeats)
            assertEquals(hostId, result.hostId)
        }

        @Test
        @DisplayName("should create lobby with maximum valid maxSeats")
        fun `should create lobby with maximum valid maxSeats`() {
            // Given
            val hostId = 222L
            val maxSeats = 10 // maximum allowed

            // When
            val result = lobbyService.createLobby(hostId, maxSeats)

            // Then
            assertNotNull(result)
            assertEquals(maxSeats, result.maxSeats)
            assertEquals(hostId, result.hostId)
        }

        @Test
        @DisplayName("should create lobby with zero hostId")
        fun `should create lobby with zero hostId`() {
            // Given
            val hostId = 0L
            val maxSeats = 4

            // When
            val result = lobbyService.createLobby(hostId, maxSeats)

            // Then
            assertNotNull(result)
            assertEquals(hostId, result.hostId)
            assertEquals(maxSeats, result.maxSeats)
        }

        @Test
        @DisplayName("should create lobby with negative hostId")
        fun `should create lobby with negative hostId`() {
            // Given
            val hostId = -1L
            val maxSeats = 4

            // When
            val result = lobbyService.createLobby(hostId, maxSeats)

            // Then
            assertNotNull(result)
            assertEquals(hostId, result.hostId)
            assertEquals(maxSeats, result.maxSeats)
        }

        @Test
        @DisplayName("should generate unique lobby codes")
        fun `should generate unique lobby codes`() {
            // Given
            val hostId1 = 111L
            val hostId2 = 222L
            val maxSeats = 4

            // When
            val lobby1 = lobbyService.createLobby(hostId1, maxSeats)
            val lobby2 = lobbyService.createLobby(hostId2, maxSeats)

            // Then
            assertNotEquals(lobby1.code, lobby2.code)
            assertNotNull(lobby1.code)
            assertNotNull(lobby2.code)
            assertEquals(6, lobby1.code.length)
            assertEquals(6, lobby2.code.length)
        }

        @Test
        @DisplayName("should persist lobby to database")
        fun `should persist lobby to database`() {
            // Given
            val hostId = 333L
            val maxSeats = 6

            // When
            val createdLobby = lobbyService.createLobby(hostId, maxSeats)
            val foundLobby = lobbyService.findLobbyByCode(createdLobby.code)

            // Then
            assertNotNull(foundLobby)
            assertEquals(createdLobby.id, foundLobby!!.id)
            assertEquals(createdLobby.code, foundLobby.code)
            assertEquals(createdLobby.hostId, foundLobby.hostId)
            assertEquals(createdLobby.maxSeats, foundLobby.maxSeats)
        }

        @Test
        @DisplayName("should set default game settings when creating lobby")
        fun `should set default game settings when creating lobby`() {
            // Given
            val hostId = 444L
            val maxSeats = 4

            // When
            val result = lobbyService.createLobby(hostId, maxSeats)

            // Then
            assertNotNull(result)
            assertEquals(10, result.totalTimeMinutes)
            assertEquals(30, result.timeIncrementSeconds)
        }

        @Test
        @DisplayName("should verify lobby code format")
        fun `should verify lobby code format`() {
            // Given
            val hostId = 555L
            val maxSeats = 4

            // When
            val result = lobbyService.createLobby(hostId, maxSeats)

            // Then
            assertNotNull(result)
            assertTrue(result.code.length == 6, "Lobby code should be 6 characters long")
            assertTrue(result.code.matches(Regex("[A-Z0-9]{6}")), "Lobby code should contain only uppercase letters and numbers")
        }
    }
}
