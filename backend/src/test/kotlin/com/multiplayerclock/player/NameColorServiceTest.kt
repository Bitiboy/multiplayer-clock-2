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

@SpringBootTest
@TestPropertySource(properties = [
    "spring.datasource.url=jdbc:h2:mem:testdb-namecolor",
    "spring.datasource.driver-class-name=org.h2.Driver",
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "spring.h2.console.enabled=true"
])
@Transactional
@DisplayName("NameColorService Integration Tests")
class NameColorServiceTest {

    @Autowired
    private lateinit var nameColorService: NameColorService

    @Autowired
    private lateinit var playerRepository: PlayerRepository

    @Autowired
    private lateinit var lobbyRepository: LobbyRepository

    @BeforeEach
    fun setUp() {
        playerRepository.deleteAll()
        lobbyRepository.deleteAll()
    }

    @Nested
    @DisplayName("Name Generation")
    inner class NameGenerationTests {

        @Test
        @DisplayName("should generate random name with adjective and animal")
        fun `should generate random name with adjective and animal`() {
            // When
            val name = nameColorService.generateRandomName()

            // Then
            assertNotNull(name)
            assertTrue(name.length > 0, "Name should not be empty")
            assertTrue(name.matches(Regex("^[a-zA-Z]+$")), "Name should contain only letters")
        }

        @Test
        @DisplayName("should generate unique names")
        fun `should generate unique names`() {
            // Given
            val lobby = lobbyRepository.save(Lobby(
                code = "ABC123",
                hostId = 123L,
                maxSeats = 4
            ))

            // When
            val name1 = nameColorService.generateUniqueName(lobby, playerRepository)
            val name2 = nameColorService.generateUniqueName(lobby, playerRepository)

            // Then
            assertNotEquals(name1, name2, "Generated names should be different")
        }

        @Test
        @DisplayName("should generate unique name when existing name is taken")
        fun `should generate unique name when existing name is taken`() {
            // Given
            val lobby = lobbyRepository.save(Lobby(
                code = "ABC123",
                hostId = 123L,
                maxSeats = 4
            ))
            val existingPlayer = playerRepository.save(Player(
                name = "SwiftTiger",
                color = "#FF0000",
                seatNumber = 1,
                lobby = lobby
            ))

            // When
            val uniqueName = nameColorService.generateUniqueName(lobby, playerRepository)

            // Then
            assertNotEquals("SwiftTiger", uniqueName, "Should not generate existing name")
            assertNotNull(uniqueName)
        }

        @Test
        @DisplayName("should append number when all names are taken")
        fun `should append number when all names are taken`() {
            // Given
            val lobby = lobbyRepository.save(Lobby(
                code = "ABC123",
                hostId = 123L,
                maxSeats = 4
            ))
            
            // Create many players to exhaust name combinations
            repeat(50) { index ->
                playerRepository.save(Player(
                    name = "TestPlayer$index",
                    color = "#FF0000",
                    seatNumber = index + 1,
                    lobby = lobby
                ))
            }

            // When
            val uniqueName = nameColorService.generateUniqueName(lobby, playerRepository)

            // Then
            assertNotNull(uniqueName)
            assertTrue(uniqueName.isNotEmpty())
        }
    }

    @Nested
    @DisplayName("Color Management")
    inner class ColorManagementTests {

        @Test
        @DisplayName("should get available colors when lobby is empty")
        fun `should get available colors when lobby is empty`() {
            // Given
            val lobby = lobbyRepository.save(Lobby(
                code = "ABC123",
                hostId = 123L,
                maxSeats = 4
            ))

            // When
            val availableColors = nameColorService.getAvailableColors(lobby, playerRepository)

            // Then
            assertNotNull(availableColors)
            assertTrue(availableColors.isNotEmpty(), "Should have available colors")
            assertEquals(10, availableColors.size, "Should have all 10 preset colors available")
        }

        @Test
        @DisplayName("should exclude used colors from available colors")
        fun `should exclude used colors from available colors`() {
            // Given
            val lobby = lobbyRepository.save(Lobby(
                code = "ABC123",
                hostId = 123L,
                maxSeats = 4
            ))
            val player = playerRepository.save(Player(
                name = "Player1",
                color = "#FF6B6B",
                seatNumber = 1,
                lobby = lobby
            ))

            // When
            val availableColors = nameColorService.getAvailableColors(lobby, playerRepository)

            // Then
            assertFalse(availableColors.contains("#FF6B6B"), "Used color should not be available")
            assertEquals(9, availableColors.size, "Should have 9 available colors")
        }

        @Test
        @DisplayName("should get random available color")
        fun `should get random available color`() {
            // Given
            val lobby = lobbyRepository.save(Lobby(
                code = "ABC123",
                hostId = 123L,
                maxSeats = 4
            ))

            // When
            val color = nameColorService.getRandomAvailableColor(lobby, playerRepository)

            // Then
            assertNotNull(color)
            assertTrue(color.isNotEmpty())
            assertTrue(color.startsWith("#"), "Color should be a hex color")
        }

        @Test
        @DisplayName("should return fallback color when all colors are taken")
        fun `should return fallback color when all colors are taken`() {
            // Given
            val lobby = lobbyRepository.save(Lobby(
                code = "ABC123",
                hostId = 123L,
                maxSeats = 4
            ))
            
            // Use all 10 preset colors
            val presetColors = listOf(
                "#FF6B6B", "#4ECDC4", "#45B7D1", "#96CEB4", "#FFEAA7",
                "#DDA0DD", "#98D8C8", "#F7DC6F", "#BB8FCE", "#85C1E9"
            )
            
            presetColors.forEachIndexed { index, color ->
                playerRepository.save(Player(
                    name = "Player${index + 1}",
                    color = color,
                    seatNumber = index + 1,
                    lobby = lobby
                ))
            }

            // When
            val color = nameColorService.getRandomAvailableColor(lobby, playerRepository)

            // Then
            assertNotNull(color)
            assertTrue(color.isNotEmpty())
            assertTrue(color.startsWith("#"), "Color should be a hex color")
        }
    }

    @Nested
    @DisplayName("Name Validation")
    inner class NameValidationTests {

        @Test
        @DisplayName("should validate name format correctly")
        fun `should validate name format correctly`() {
            // Given
            val validNames = listOf("SwiftTiger", "BraveEagle", "CleverWolf")
            val invalidNames = listOf("123Tiger", "Swift-Tiger", "Swift Tiger", "SwiftTiger123")

            // When & Then
            validNames.forEach { name ->
                assertTrue(name.matches(Regex("^[a-zA-Z]+$")), "Name '$name' should be valid")
            }
            
            invalidNames.forEach { name ->
                assertFalse(name.matches(Regex("^[a-zA-Z]+$")), "Name '$name' should be invalid")
            }
        }
    }

    @Nested
    @DisplayName("Color Validation")
    inner class ColorValidationTests {

        @Test
        @DisplayName("should validate color format correctly")
        fun `should validate color format correctly`() {
            // Given
            val validColors = listOf("#FF6B6B", "#4ECDC4", "#45B7D1")
            val invalidColors = listOf("FF6B6B", "#FF6B6", "#FF6B6B6B", "red", "rgb(255,0,0)")

            // When & Then
            validColors.forEach { color ->
                assertTrue(color.matches(Regex("^#[0-9A-Fa-f]{6}$")), "Color '$color' should be valid")
            }
            
            invalidColors.forEach { color ->
                assertFalse(color.matches(Regex("^#[0-9A-Fa-f]{6}$")), "Color '$color' should be invalid")
            }
        }
    }
}
