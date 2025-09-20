package com.multiplayerclock.lobby

import com.multiplayerclock.player.Player
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import java.time.LocalDateTime

@DisplayName("LobbyResponse Tests")
class LobbyResponseTest {

    @Nested
    @DisplayName("fromLobby")
    inner class FromLobbyTests {

        @Test
        @DisplayName("should convert lobby to response with all fields")
        fun `should convert lobby to response with all fields`() {
            // Given
            val lobby = Lobby(
                id = 1L,
                code = "TEST123",
                hostId = 123L,
                maxSeats = 4,
                isGameStarted = false,
                createdAt = LocalDateTime.now(),
                totalTimeMinutes = 15,
                timeIncrementSeconds = 45
            )

            // When
            val response = LobbyResponse.fromLobby(lobby)

            // Then
            assertNotNull(response)
            assertEquals(1L, response.id)
            assertEquals("TEST123", response.code)
            assertEquals(123L, response.hostId)
            assertEquals(4, response.maxSeats)
            assertFalse(response.isGameStarted)
            assertEquals(15, response.totalTimeMinutes)
            assertEquals(45, response.timeIncrementSeconds)
            assertTrue(response.players.isEmpty())
        }

        @Test
        @DisplayName("should convert lobby with default values")
        fun `should convert lobby with default values`() {
            // Given
            val lobby = Lobby(
                id = 2L,
                code = "DEFAULT",
                hostId = 456L,
                maxSeats = 2, // default
                isGameStarted = false, // default
                createdAt = LocalDateTime.now(),
                totalTimeMinutes = 10, // default
                timeIncrementSeconds = 30 // default
            )

            // When
            val response = LobbyResponse.fromLobby(lobby)

            // Then
            assertNotNull(response)
            assertEquals(2L, response.id)
            assertEquals("DEFAULT", response.code)
            assertEquals(456L, response.hostId)
            assertEquals(2, response.maxSeats)
            assertFalse(response.isGameStarted)
            assertEquals(10, response.totalTimeMinutes)
            assertEquals(30, response.timeIncrementSeconds)
            assertTrue(response.players.isEmpty())
        }

        @Test
        @DisplayName("should convert lobby with maximum values")
        fun `should convert lobby with maximum values`() {
            // Given
            val lobby = Lobby(
                id = Long.MAX_VALUE,
                code = "MAXVAL",
                hostId = Long.MAX_VALUE,
                maxSeats = 10, // maximum
                isGameStarted = true,
                createdAt = LocalDateTime.now(),
                totalTimeMinutes = Int.MAX_VALUE,
                timeIncrementSeconds = Int.MAX_VALUE
            )

            // When
            val response = LobbyResponse.fromLobby(lobby)

            // Then
            assertNotNull(response)
            assertEquals(Long.MAX_VALUE, response.id)
            assertEquals("MAXVAL", response.code)
            assertEquals(Long.MAX_VALUE, response.hostId)
            assertEquals(10, response.maxSeats)
            assertTrue(response.isGameStarted)
            assertEquals(Int.MAX_VALUE, response.totalTimeMinutes)
            assertEquals(Int.MAX_VALUE, response.timeIncrementSeconds)
            assertTrue(response.players.isEmpty())
        }

        @Test
        @DisplayName("should convert lobby with zero values")
        fun `should convert lobby with zero values`() {
            // Given
            val lobby = Lobby(
                id = 0L,
                code = "ZERO123",
                hostId = 0L,
                maxSeats = 2,
                isGameStarted = false,
                createdAt = LocalDateTime.now(),
                totalTimeMinutes = 0,
                timeIncrementSeconds = 0
            )

            // When
            val response = LobbyResponse.fromLobby(lobby)

            // Then
            assertNotNull(response)
            assertEquals(0L, response.id)
            assertEquals("ZERO123", response.code)
            assertEquals(0L, response.hostId)
            assertEquals(2, response.maxSeats)
            assertFalse(response.isGameStarted)
            assertEquals(0, response.totalTimeMinutes)
            assertEquals(0, response.timeIncrementSeconds)
            assertTrue(response.players.isEmpty())
        }

        @Test
        @DisplayName("should convert lobby with negative hostId")
        fun `should convert lobby with negative hostId`() {
            // Given
            val lobby = Lobby(
                id = 3L,
                code = "NEG123",
                hostId = -1L,
                maxSeats = 4,
                isGameStarted = false,
                createdAt = LocalDateTime.now(),
                totalTimeMinutes = 10,
                timeIncrementSeconds = 30
            )

            // When
            val response = LobbyResponse.fromLobby(lobby)

            // Then
            assertNotNull(response)
            assertEquals(3L, response.id)
            assertEquals("NEG123", response.code)
            assertEquals(-1L, response.hostId)
            assertEquals(4, response.maxSeats)
            assertFalse(response.isGameStarted)
            assertEquals(10, response.totalTimeMinutes)
            assertEquals(30, response.timeIncrementSeconds)
            assertTrue(response.players.isEmpty())
        }

        @Test
        @DisplayName("should handle lobby with empty code")
        fun `should handle lobby with empty code`() {
            // Given
            val lobby = Lobby(
                id = 4L,
                code = "",
                hostId = 789L,
                maxSeats = 4,
                isGameStarted = false,
                createdAt = LocalDateTime.now(),
                totalTimeMinutes = 10,
                timeIncrementSeconds = 30
            )

            // When
            val response = LobbyResponse.fromLobby(lobby)

            // Then
            assertNotNull(response)
            assertEquals(4L, response.id)
            assertEquals("", response.code)
            assertEquals(789L, response.hostId)
            assertEquals(4, response.maxSeats)
            assertFalse(response.isGameStarted)
            assertEquals(10, response.totalTimeMinutes)
            assertEquals(30, response.timeIncrementSeconds)
            assertTrue(response.players.isEmpty())
        }

        @Test
        @DisplayName("should handle lobby with special characters in code")
        fun `should handle lobby with special characters in code`() {
            // Given
            val lobby = Lobby(
                id = 5L,
                code = "ABC123",
                hostId = 999L,
                maxSeats = 4,
                isGameStarted = false,
                createdAt = LocalDateTime.now(),
                totalTimeMinutes = 10,
                timeIncrementSeconds = 30
            )

            // When
            val response = LobbyResponse.fromLobby(lobby)

            // Then
            assertNotNull(response)
            assertEquals(5L, response.id)
            assertEquals("ABC123", response.code)
            assertEquals(999L, response.hostId)
            assertEquals(4, response.maxSeats)
            assertFalse(response.isGameStarted)
            assertEquals(10, response.totalTimeMinutes)
            assertEquals(30, response.timeIncrementSeconds)
            assertTrue(response.players.isEmpty())
        }

        @Test
        @DisplayName("should handle lobby with game started")
        fun `should handle lobby with game started`() {
            // Given
            val lobby = Lobby(
                id = 6L,
                code = "STARTED",
                hostId = 111L,
                maxSeats = 4,
                isGameStarted = true,
                createdAt = LocalDateTime.now(),
                totalTimeMinutes = 10,
                timeIncrementSeconds = 30
            )

            // When
            val response = LobbyResponse.fromLobby(lobby)

            // Then
            assertNotNull(response)
            assertEquals(6L, response.id)
            assertEquals("STARTED", response.code)
            assertEquals(111L, response.hostId)
            assertEquals(4, response.maxSeats)
            assertTrue(response.isGameStarted)
            assertEquals(10, response.totalTimeMinutes)
            assertEquals(30, response.timeIncrementSeconds)
            assertTrue(response.players.isEmpty())
        }

        @Test
        @DisplayName("should handle lobby with custom game settings")
        fun `should handle lobby with custom game settings`() {
            // Given
            val lobby = Lobby(
                id = 7L,
                code = "CUSTOM",
                hostId = 222L,
                maxSeats = 6,
                isGameStarted = false,
                createdAt = LocalDateTime.now(),
                totalTimeMinutes = 25,
                timeIncrementSeconds = 60
            )

            // When
            val response = LobbyResponse.fromLobby(lobby)

            // Then
            assertNotNull(response)
            assertEquals(7L, response.id)
            assertEquals("CUSTOM", response.code)
            assertEquals(222L, response.hostId)
            assertEquals(6, response.maxSeats)
            assertFalse(response.isGameStarted)
            assertEquals(25, response.totalTimeMinutes)
            assertEquals(60, response.timeIncrementSeconds)
            assertTrue(response.players.isEmpty())
        }

        @Test
        @DisplayName("should handle lobby with all seat counts")
        fun `should handle lobby with all seat counts`() {
            // Test minimum seats
            val minLobby = Lobby(
                id = 8L,
                code = "MIN123",
                hostId = 333L,
                maxSeats = 2
            )
            val minResponse = LobbyResponse.fromLobby(minLobby)
            assertEquals(2, minResponse.maxSeats)

            // Test maximum seats
            val maxLobby = Lobby(
                id = 9L,
                code = "MAX123",
                hostId = 444L,
                maxSeats = 10
            )
            val maxResponse = LobbyResponse.fromLobby(maxLobby)
            assertEquals(10, maxResponse.maxSeats)

            // Test middle value
            val midLobby = Lobby(
                id = 10L,
                code = "MID123",
                hostId = 555L,
                maxSeats = 6
            )
            val midResponse = LobbyResponse.fromLobby(midLobby)
            assertEquals(6, midResponse.maxSeats)
        }
    }
}
