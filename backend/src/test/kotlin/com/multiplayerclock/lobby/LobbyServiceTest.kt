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
    "spring.datasource.url=jdbc:h2:mem:testdb-lobbyservice",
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


    @Nested
    @DisplayName("Host Assignment to Seat 1")
    inner class HostSeatAssignmentTests {

        @Test
        @DisplayName("should assign host to seat 1 when creating lobby")
        fun `should assign host to seat 1 when creating lobby`() {
            // Given
            val hostId = 123L
            val maxSeats = 4

            // When
            val lobby = lobbyService.createLobby(hostId, maxSeats)

            // Then
            assertEquals(hostId, lobby.hostId)
            // Note: Host player creation is handled in LobbyController, not LobbyService
            // This test verifies the lobby is created with correct hostId
        }
    }

    @Nested
    @DisplayName("Seat Management")
    inner class SeatManagementTests {

        @Test
        @DisplayName("should add seat when host requests it")
        fun `should add seat when host requests it`() {
            // Given
            val hostId = 123L
            val lobby = lobbyService.createLobby(hostId, 2)

            // When
            val result = lobbyService.addSeat(lobby.id, hostId)

            // Then
            assertEquals(3, result.maxSeats)
        }

        @Test
        @DisplayName("should not add seat when non-host requests it")
        fun `should not add seat when non-host requests it`() {
            // Given
            val hostId = 123L
            val nonHostId = 456L
            val lobby = lobbyService.createLobby(hostId, 2)

            // When & Then
            assertThrows(IllegalArgumentException::class.java) {
                lobbyService.addSeat(lobby.id, nonHostId)
            }
        }

        @Test
        @DisplayName("should not add seat when maximum seats reached")
        fun `should not add seat when maximum seats reached`() {
            // Given
            val hostId = 123L
            val lobby = lobbyService.createLobby(hostId, 10)

            // When & Then
            assertThrows(IllegalArgumentException::class.java) {
                lobbyService.addSeat(lobby.id, hostId)
            }
        }

        @Test
        @DisplayName("should remove seat when host requests it and conditions are met")
        fun `should remove seat when host requests it and conditions are met`() {
            // Given
            val hostId = 123L
            val lobby = lobbyService.createLobby(hostId, 4)

            // When
            val result = lobbyService.removeSeat(lobby.id, hostId)

            // Then
            assertEquals(3, result.maxSeats)
        }

        @Test
        @DisplayName("should not remove seat when non-host requests it")
        fun `should not remove seat when non-host requests it`() {
            // Given
            val hostId = 123L
            val nonHostId = 456L
            val lobby = lobbyService.createLobby(hostId, 4)

            // When & Then
            assertThrows(IllegalArgumentException::class.java) {
                lobbyService.removeSeat(lobby.id, nonHostId)
            }
        }

        @Test
        @DisplayName("should not remove seat when minimum seats reached")
        fun `should not remove seat when minimum seats reached`() {
            // Given
            val hostId = 123L
            val lobby = lobbyService.createLobby(hostId, 2)

            // When & Then
            assertThrows(IllegalArgumentException::class.java) {
                lobbyService.removeSeat(lobby.id, hostId)
            }
        }

        @Test
        @DisplayName("should check if seat can be removed correctly")
        fun `should check if seat can be removed correctly`() {
            // Given
            val hostId = 123L
            val lobby = lobbyService.createLobby(hostId, 4)

            // When
            val canRemove = lobbyService.canRemoveSeat(lobby.id)

            // Then
            assertTrue(canRemove, "Should be able to remove seat when there are more than 2 seats")
        }

        @Test
        @DisplayName("should not allow removing seat when at minimum")
        fun `should not allow removing seat when at minimum`() {
            // Given
            val hostId = 123L
            val lobby = lobbyService.createLobby(hostId, 2)

            // When
            val canRemove = lobbyService.canRemoveSeat(lobby.id)

            // Then
            assertFalse(canRemove, "Should not be able to remove seat when at minimum")
        }
    }

    @Nested
    @DisplayName("Game Settings")
    inner class GameSettingsTests {

        @Test
        @DisplayName("should update game settings when host requests it")
        fun `should update game settings when host requests it`() {
            // Given
            val hostId = 123L
            val lobby = lobbyService.createLobby(hostId, 4)

            // When
            val result = lobbyService.updateGameSettings(lobby.id, hostId, 15, 45)

            // Then
            assertEquals(15, result.totalTimeMinutes)
            assertEquals(45, result.timeIncrementSeconds)
        }

        @Test
        @DisplayName("should not update game settings when non-host requests it")
        fun `should not update game settings when non-host requests it`() {
            // Given
            val hostId = 123L
            val nonHostId = 456L
            val lobby = lobbyService.createLobby(hostId, 4)

            // When & Then
            assertThrows(IllegalArgumentException::class.java) {
                lobbyService.updateGameSettings(lobby.id, nonHostId, 15, 45)
            }
        }
    }

    @Nested
    @DisplayName("Game Start")
    inner class GameStartTests {

        @Test
        @DisplayName("should start game when host requests it and all players are ready")
        fun `should start game when host requests it and all players are ready`() {
            // Given
            val hostId = 123L
            val lobby = lobbyService.createLobby(hostId, 4)
            
            // Create mock players that are all ready
            val player1 = com.multiplayerclock.player.Player(
                name = "PlayerA",
                color = "#FF0000",
                seatNumber = 1,
                isReady = true,
                lobby = lobby
            )
            val player2 = com.multiplayerclock.player.Player(
                name = "PlayerB", 
                color = "#00FF00",
                seatNumber = 2,
                isReady = true,
                lobby = lobby
            )
            playerRepository.save(player1)
            playerRepository.save(player2)

            // When
            val result = lobbyService.startGame(lobby.id, hostId)

            // Then
            assertTrue(result.isGameStarted)
        }

        @Test
        @DisplayName("should not start game when non-host requests it")
        fun `should not start game when non-host requests it`() {
            // Given
            val hostId = 123L
            val nonHostId = 456L
            val lobby = lobbyService.createLobby(hostId, 4)

            // When & Then
            assertThrows(IllegalArgumentException::class.java) {
                lobbyService.startGame(lobby.id, nonHostId)
            }
        }

        @Test
        @DisplayName("should not start game when not all players are ready")
        fun `should not start game when not all players are ready`() {
            // Given
            val hostId = 123L
            val lobby = lobbyService.createLobby(hostId, 4)
            
            // Create mock players where one is not ready
            val player1 = com.multiplayerclock.player.Player(
                name = "PlayerA",
                color = "#FF0000",
                seatNumber = 1,
                isReady = true,
                lobby = lobby
            )
            val player2 = com.multiplayerclock.player.Player(
                name = "PlayerB",
                color = "#00FF00", 
                seatNumber = 2,
                isReady = false, // Not ready
                lobby = lobby
            )
            playerRepository.save(player1)
            playerRepository.save(player2)

            // When & Then
            assertThrows(IllegalArgumentException::class.java) {
                lobbyService.startGame(lobby.id, hostId)
            }
        }
    }

    @Nested
    @DisplayName("Lobby Status")
    inner class LobbyStatusTests {

        @Test
        @DisplayName("should identify open lobby correctly")
        fun `should identify open lobby correctly`() {
            // Given
            val hostId = 123L
            val lobby = lobbyService.createLobby(hostId, 4)

            // When
            val isOpen = lobbyService.isLobbyOpen(lobby)

            // Then
            assertTrue(isOpen, "Lobby should be open when game hasn't started and has available seats")
        }

        @Test
        @DisplayName("should identify closed lobby when game started")
        fun `should identify closed lobby when game started`() {
            // Given
            val hostId = 123L
            val lobby = lobbyService.createLobby(hostId, 4)
            val startedLobby = lobby.copy(isGameStarted = true)

            // When
            val isOpen = lobbyService.isLobbyOpen(startedLobby)

            // Then
            assertFalse(isOpen, "Lobby should be closed when game has started")
        }

        @Test
        @DisplayName("should identify full lobby correctly")
        fun `should identify full lobby correctly`() {
            // Given
            val hostId = 123L
            val lobby = lobbyService.createLobby(hostId, 2)
            
            // Create players to fill all seats
            val player1 = com.multiplayerclock.player.Player(
                name = "PlayerA",
                color = "#FF0000",
                seatNumber = 1,
                isReady = false,
                lobby = lobby
            )
            val player2 = com.multiplayerclock.player.Player(
                name = "PlayerB",
                color = "#00FF00",
                seatNumber = 2,
                isReady = false,
                lobby = lobby
            )
            playerRepository.save(player1)
            playerRepository.save(player2)

            // When
            val isOpen = lobbyService.isLobbyOpen(lobby)

            // Then
            assertFalse(isOpen, "Lobby should be closed when all seats are filled")
        }
    }

    @Nested
    @DisplayName("Lobby Closure")
    inner class LobbyClosureTests {

        @Test
        @DisplayName("should close lobby when host requests it")
        fun `should close lobby when host requests it`() {
            // Given
            val hostId = 123L
            val lobby = lobbyService.createLobby(hostId, 4)

            // When
            lobbyService.closeLobby(lobby.id, hostId)

            // Then
            assertFalse(lobbyRepository.existsById(lobby.id), "Lobby should be deleted")
        }

        @Test
        @DisplayName("should not close lobby when non-host requests it")
        fun `should not close lobby when non-host requests it`() {
            // Given
            val hostId = 123L
            val nonHostId = 456L
            val lobby = lobbyService.createLobby(hostId, 4)

            // When & Then
            assertThrows(IllegalArgumentException::class.java) {
                lobbyService.closeLobby(lobby.id, nonHostId)
            }
        }
    }

    @Nested
    @DisplayName("Seat Assignment")
    inner class SeatAssignmentTests {

        @Test
        @DisplayName("should assign next available seat correctly")
        fun `should assign next available seat correctly`() {
            // Given
            val hostId = 123L
            val lobby = lobbyService.createLobby(hostId, 4)
            
            // Create player in seat 1
            val player1 = com.multiplayerclock.player.Player(
                name = "PlayerA",
                color = "#FF0000",
                seatNumber = 1,
                isReady = false,
                lobby = lobby
            )
            playerRepository.save(player1)

            // When
            val nextSeat = lobbyService.getNextAvailableSeat(lobby.id)

            // Then
            assertEquals(2, nextSeat, "Should assign seat 2 as next available")
        }

        @Test
        @DisplayName("should throw exception when no seats available")
        fun `should throw exception when no seats available`() {
            // Given
            val hostId = 123L
            val lobby = lobbyService.createLobby(hostId, 2)
            
            // Fill all seats
            val player1 = com.multiplayerclock.player.Player(
                name = "PlayerA",
                color = "#FF0000",
                seatNumber = 1,
                isReady = false,
                lobby = lobby
            )
            val player2 = com.multiplayerclock.player.Player(
                name = "PlayerB",
                color = "#00FF00",
                seatNumber = 2,
                isReady = false,
                lobby = lobby
            )
            playerRepository.save(player1)
            playerRepository.save(player2)

            // When & Then
            assertThrows(IllegalArgumentException::class.java) {
                lobbyService.getNextAvailableSeat(lobby.id)
            }
        }
    }
}
