package com.multiplayerclock.player

import com.multiplayerclock.lobby.Lobby
import com.multiplayerclock.lobby.LobbyRepository
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.test.context.TestPropertySource
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.transaction.annotation.Transactional
import org.springframework.test.annotation.Rollback

@SpringBootTest
@TestPropertySource(properties = [
    "spring.datasource.url=jdbc:h2:mem:testdb-playerservice",
    "spring.datasource.driver-class-name=org.h2.Driver",
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "spring.h2.console.enabled=true"
])
@Transactional
@Rollback
@DisplayName("PlayerService Integration Tests")
class PlayerServiceTest {

    @Autowired
    private lateinit var playerService: PlayerService

    @Autowired
    private lateinit var playerRepository: PlayerRepository

    @Autowired
    private lateinit var lobbyRepository: LobbyRepository

    @Autowired
    private lateinit var nameColorService: NameColorService

    @BeforeEach
    fun setUp() {
        playerRepository.deleteAll()
        lobbyRepository.deleteAll()
    }

    @Nested
    @DisplayName("Player Creation")
    inner class PlayerCreationTests {

        @Test
        @DisplayName("should create host player in seat 1")
        fun `should create host player in seat 1`() {
            // Given
            val hostId = 123L
            val lobby = lobbyRepository.save(Lobby(
                code = "ABC123",
                hostId = hostId,
                maxSeats = 4
            ))

            // When
            val hostPlayer = playerService.createHostPlayer(lobby, hostId)

            // Then
            assertEquals(1, hostPlayer.seatNumber, "Host should be assigned to seat 1")
            assertEquals(lobby.id, hostPlayer.lobby?.id)
            assertNotNull(hostPlayer.name)
            assertNotNull(hostPlayer.color)
        }

        @Test
        @DisplayName("should create player with provided name and color")
        fun `should create player with provided name and color`() {
            // Given
            val lobby = lobbyRepository.save(Lobby(
                code = "ABC123",
                hostId = 123L,
                maxSeats = 4
            ))
            val name = "TestPlayer"
            val color = "#FF0000"
            val seatNumber = 2

            // When
            val player = playerService.createPlayer(lobby, name, color, seatNumber)

            // Then
            assertEquals(name, player.name)
            assertEquals(color, player.color)
            assertEquals(seatNumber, player.seatNumber)
            assertEquals(lobby.id, player.lobby?.id)
        }

        @Test
        @DisplayName("should create player with random name and color when not provided")
        fun `should create player with random name and color when not provided`() {
            // Given
            val lobby = lobbyRepository.save(Lobby(
                code = "ABC123",
                hostId = 123L,
                maxSeats = 4
            ))
            val seatNumber = 2

            // When
            val player = playerService.createPlayer(lobby, null, null, seatNumber)

            // Then
            assertNotNull(player.name)
            assertNotNull(player.color)
            assertTrue(player.name.isNotEmpty())
            assertTrue(player.color.isNotEmpty())
            assertEquals(seatNumber, player.seatNumber)
        }
    }

    @Nested
    @DisplayName("Name Management")
    inner class NameManagementTests {

        @Test
        @DisplayName("should update player name when valid")
        fun `should update player name when valid`() {
            // Given
            val lobby = lobbyRepository.save(Lobby(
                code = "ABC123",
                hostId = 123L,
                maxSeats = 4
            ))
            val player = playerRepository.save(Player(
                name = "OldName",
                color = "#FF0000",
                seatNumber = 1,
                lobby = lobby
            ))

            // When
            val updatedPlayer = playerService.updatePlayerName(player.id, "NewName")

            // Then
            assertEquals("NewName", updatedPlayer.name)
        }

        @Test
        @DisplayName("should reject name with invalid characters")
        fun `should reject name with invalid characters`() {
            // Given
            val lobby = lobbyRepository.save(Lobby(
                code = "ABC123",
                hostId = 123L,
                maxSeats = 4
            ))
            val player = playerRepository.save(Player(
                name = "ValidName",
                color = "#FF0000",
                seatNumber = 1,
                lobby = lobby
            ))

            // When & Then
            assertThrows(IllegalArgumentException::class.java) {
                playerService.updatePlayerName(player.id, "Invalid123")
            }
        }

        @Test
        @DisplayName("should reject duplicate names in same lobby")
        fun `should reject duplicate names in same lobby`() {
            // Given
            val lobby = lobbyRepository.save(Lobby(
                code = "ABC123",
                hostId = 123L,
                maxSeats = 4
            ))
            val player1 = playerRepository.save(Player(
                name = "PlayerA",
                color = "#FF0000",
                seatNumber = 1,
                lobby = lobby
            ))
            val player2 = playerRepository.save(Player(
                name = "PlayerB",
                color = "#00FF00",
                seatNumber = 2,
                lobby = lobby
            ))

            // When & Then
            assertThrows(IllegalArgumentException::class.java) {
                playerService.updatePlayerName(player2.id, "PlayerA")
            }
        }

        @Test
        @DisplayName("should allow same name in different lobbies")
        fun `should allow same name in different lobbies`() {
            // Given
            val lobby1 = lobbyRepository.save(Lobby(
                code = "ABC123",
                hostId = 123L,
                maxSeats = 4
            ))
            val lobby2 = lobbyRepository.save(Lobby(
                code = "DEF456",
                hostId = 456L,
                maxSeats = 4
            ))
            val player1 = playerRepository.save(Player(
                name = "PlayerA",
                color = "#FF0000",
                seatNumber = 1,
                lobby = lobby1
            ))
            val player2 = playerRepository.save(Player(
                name = "PlayerB",
                color = "#00FF00",
                seatNumber = 1,
                lobby = lobby2
            ))

            // When
            val updatedPlayer = playerService.updatePlayerName(player2.id, "PlayerA")

            // Then
            assertEquals("PlayerA", updatedPlayer.name)
        }
    }

    @Nested
    @DisplayName("Color Management")
    inner class ColorManagementTests {

        @Test
        @DisplayName("should update player color when valid")
        fun `should update player color when valid`() {
            // Given
            val lobby = lobbyRepository.save(Lobby(
                code = "ABC123",
                hostId = 123L,
                maxSeats = 4
            ))
            val player = playerRepository.save(Player(
                name = "PlayerA",
                color = "#FF0000",
                seatNumber = 1,
                lobby = lobby
            ))

            // When
            val updatedPlayer = playerService.updatePlayerColor(player.id, "#00FF00")

            // Then
            assertEquals("#00FF00", updatedPlayer.color)
        }

        @Test
        @DisplayName("should reject duplicate colors in same lobby")
        fun `should reject duplicate colors in same lobby`() {
            // Given
            val lobby = lobbyRepository.save(Lobby(
                code = "ABC123",
                hostId = 123L,
                maxSeats = 4
            ))
            val player1 = playerRepository.save(Player(
                name = "PlayerA",
                color = "#FF0000",
                seatNumber = 1,
                lobby = lobby
            ))
            val player2 = playerRepository.save(Player(
                name = "PlayerB",
                color = "#00FF00",
                seatNumber = 2,
                lobby = lobby
            ))

            // When & Then
            assertThrows(IllegalArgumentException::class.java) {
                playerService.updatePlayerColor(player2.id, "#FF0000")
            }
        }

        @Test
        @DisplayName("should allow same color in different lobbies")
        fun `should allow same color in different lobbies`() {
            // Given
            val lobby1 = lobbyRepository.save(Lobby(
                code = "ABC123",
                hostId = 123L,
                maxSeats = 4
            ))
            val lobby2 = lobbyRepository.save(Lobby(
                code = "DEF456",
                hostId = 456L,
                maxSeats = 4
            ))
            val player1 = playerRepository.save(Player(
                name = "PlayerA",
                color = "#FF0000",
                seatNumber = 1,
                lobby = lobby1
            ))
            val player2 = playerRepository.save(Player(
                name = "PlayerB",
                color = "#00FF00",
                seatNumber = 1,
                lobby = lobby2
            ))

            // When
            val updatedPlayer = playerService.updatePlayerColor(player2.id, "#FF0000")

            // Then
            assertEquals("#FF0000", updatedPlayer.color)
        }
    }

    @Nested
    @DisplayName("Ready Status")
    inner class ReadyStatusTests {

        @Test
        @DisplayName("should update player ready status")
        fun `should update player ready status`() {
            // Given
            val lobby = lobbyRepository.save(Lobby(
                code = "ABC123",
                hostId = 123L,
                maxSeats = 4
            ))
            val player = playerRepository.save(Player(
                name = "PlayerA",
                color = "#FF0000",
                seatNumber = 1,
                isReady = false,
                lobby = lobby
            ))

            // When
            val updatedPlayer = playerService.updatePlayerReadyStatus(player.id, true)

            // Then
            assertTrue(updatedPlayer.isReady)
        }

        @Test
        @DisplayName("should toggle ready status multiple times")
        fun `should toggle ready status multiple times`() {
            // Given
            val lobby = lobbyRepository.save(Lobby(
                code = "ABC123",
                hostId = 123L,
                maxSeats = 4
            ))
            val player = playerRepository.save(Player(
                name = "PlayerA",
                color = "#FF0000",
                seatNumber = 1,
                isReady = false,
                lobby = lobby
            ))

            // When
            val readyPlayer = playerService.updatePlayerReadyStatus(player.id, true)
            // Then
            assertTrue(readyPlayer.isReady)

            //When
            val notReadyPlayer = playerService.updatePlayerReadyStatus(readyPlayer.id, false)
            // Then
            assertFalse(notReadyPlayer.isReady)
        }
    }

    @Nested
    @DisplayName("Player Removal")
    inner class PlayerRemovalTests {

        @Test
        @DisplayName("should remove player successfully")
        fun `should remove player successfully`() {
            // Given
            val lobby = lobbyRepository.save(Lobby(
                code = "ABC123",
                hostId = 123L,
                maxSeats = 4
            ))
            val player = playerRepository.save(Player(
                name = "PlayerA",
                color = "#FF0000",
                seatNumber = 1,
                lobby = lobby
            ))

            // When
            playerService.removePlayer(player.id)

            // Then
            assertFalse(playerRepository.existsById(player.id))
        }

        @Test
        @DisplayName("should kick player when host requests it")
        fun `should kick player when host requests it`() {
            // Given
            val hostId = 123L
            val lobby = lobbyRepository.save(Lobby(
                code = "ABC123",
                hostId = hostId,
                maxSeats = 4
            ))
            val hostPlayer = playerRepository.save(Player(
                name = "Host",
                color = "#FF0000",
                seatNumber = 1,
                lobby = lobby
            ))
            val playerToKick = playerRepository.save(Player(
                name = "PlayerB",
                color = "#00FF00",
                seatNumber = 2,
                lobby = lobby
            ))

            // When
            playerService.kickPlayer(hostId, playerToKick.id)

            // Then
            assertFalse(playerRepository.existsById(playerToKick.id))
        }

        @Test
        @DisplayName("should not allow non-host to kick players")
        fun `should not allow non-host to kick players`() {
            // Given
            val hostId = 123L
            val nonHostId = 456L
            val lobby = lobbyRepository.save(Lobby(
                code = "ABC123",
                hostId = hostId,
                maxSeats = 4
            ))
            val playerToKick = playerRepository.save(Player(
                name = "PlayerB",
                color = "#00FF00",
                seatNumber = 2,
                lobby = lobby
            ))

            // When & Then
            assertThrows(IllegalArgumentException::class.java) {
                playerService.kickPlayer(nonHostId, playerToKick.id)
            }
        }

        @Test
        @DisplayName("should not allow host to kick themselves")
        fun `should not allow host to kick themselves`() {
            // Given
            val hostId = 123L
            val lobby = lobbyRepository.save(Lobby(
                code = "ABC123",
                hostId = hostId,
                maxSeats = 4
            ))
            val hostPlayer = playerRepository.save(Player(
                name = "Host",
                color = "#FF0000",
                seatNumber = 1,
                lobby = lobby
            ))

            // When & Then
            assertThrows(IllegalArgumentException::class.java) {
                playerService.kickPlayer(hostId, hostPlayer.id)
            }
        }

        @Test
        @DisplayName("should allow non-host player to leave lobby")
        fun `should allow non-host player to leave lobby`() {
            // Given
            val lobby = lobbyRepository.save(Lobby(
                code = "ABC123",
                hostId = 123L,
                maxSeats = 4
            ))
            val player = playerRepository.save(Player(
                name = "PlayerB",
                color = "#00FF00",
                seatNumber = 2,
                lobby = lobby
            ))

            // When
            playerService.leavePlayer(player.id)

            // Then
            assertFalse(playerRepository.existsById(player.id))
        }

        @Test
        @DisplayName("should not allow host to leave lobby")
        fun `should not allow host to leave lobby`() {
            // Given
            val lobby = lobbyRepository.save(Lobby(
                code = "ABC123",
                hostId = 123L,
                maxSeats = 4
            ))
            val hostPlayer = playerRepository.save(Player(
                name = "Host",
                color = "#FF0000",
                seatNumber = 1,
                lobby = lobby
            ))

            // When & Then
            assertThrows(IllegalArgumentException::class.java) {
                playerService.leavePlayer(hostPlayer.id)
            }
        }
    }

    @Nested
    @DisplayName("Player Queries")
    inner class PlayerQueryTests {

        @Test
        @DisplayName("should get players by lobby id")
        fun `should get players by lobby id`() {
            // Given
            val lobby = lobbyRepository.save(Lobby(
                code = "ABC123",
                hostId = 123L,
                maxSeats = 4
            ))
            val player1 = playerRepository.save(Player(
                name = "PlayerA",
                color = "#FF0000",
                seatNumber = 1,
                lobby = lobby
            ))
            val player2 = playerRepository.save(Player(
                name = "PlayerB",
                color = "#00FF00",
                seatNumber = 2,
                lobby = lobby
            ))

            // When
            val players = playerService.getPlayersByLobbyId(lobby.id)

            // Then
            assertEquals(2, players.size)
            assertTrue(players.any { it.id == player1.id })
            assertTrue(players.any { it.id == player2.id })
        }

        @Test
        @DisplayName("should get player by seat number")
        fun `should get player by seat number`() {
            // Given
            val lobby = lobbyRepository.save(Lobby(
                code = "ABC123",
                hostId = 123L,
                maxSeats = 4
            ))
            val player = playerRepository.save(Player(
                name = "PlayerA",
                color = "#FF0000",
                seatNumber = 2,
                lobby = lobby
            ))

            // When
            val foundPlayer = playerService.getPlayerBySeatNumber(lobby.id, 2)

            // Then
            assertNotNull(foundPlayer)
            assertEquals(player.id, foundPlayer?.id)
        }

        @Test
        @DisplayName("should return null for empty seat")
        fun `should return null for empty seat`() {
            // Given
            val lobby = lobbyRepository.save(Lobby(
                code = "ABC123",
                hostId = 123L,
                maxSeats = 4
            ))

            // When
            val foundPlayer = playerService.getPlayerBySeatNumber(lobby.id, 2)

            // Then
            assertNull(foundPlayer)
        }

        @Test
        @DisplayName("should get available colors for lobby")
        fun `should get available colors for lobby`() {
            // Given
            val lobby = lobbyRepository.save(Lobby(
                code = "ABC123",
                hostId = 123L,
                maxSeats = 4
            ))
            val player = playerRepository.save(Player(
                name = "PlayerA",
                color = "#FF0000",
                seatNumber = 1,
                lobby = lobby
            ))

            // When
            val availableColors = playerService.getAvailableColors(lobby)

            // Then
            assertNotNull(availableColors)
            assertFalse(availableColors.contains("#FF0000"), "Used color should not be available")
            assertTrue(availableColors.isNotEmpty(), "Should have some available colors")
        }
    }
}
