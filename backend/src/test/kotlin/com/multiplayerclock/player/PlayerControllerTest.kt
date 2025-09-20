package com.multiplayerclock.player

import com.fasterxml.jackson.databind.ObjectMapper
import com.multiplayerclock.lobby.Lobby
import com.multiplayerclock.lobby.LobbyRepository
import com.multiplayerclock.lobby.LobbyService
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureWebMvc
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.http.MediaType
import org.springframework.test.context.TestPropertySource
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.*
import org.springframework.test.web.servlet.setup.MockMvcBuilders
import org.springframework.transaction.annotation.Transactional
import org.springframework.test.annotation.Rollback
import org.springframework.test.annotation.DirtiesContext
import org.springframework.web.context.WebApplicationContext

@SpringBootTest
@AutoConfigureWebMvc
@TestPropertySource(properties = [
    "spring.datasource.url=jdbc:h2:mem:testdb-playercontroller",
    "spring.datasource.driver-class-name=org.h2.Driver",
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "spring.h2.console.enabled=true"
])
@Transactional
@Rollback
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
@DisplayName("PlayerController Integration Tests")
class PlayerControllerTest {

    @Autowired
    private lateinit var webApplicationContext: WebApplicationContext

    @Autowired
    private lateinit var playerService: PlayerService

    @Autowired
    private lateinit var lobbyService: LobbyService

    @Autowired
    private lateinit var lobbyRepository: LobbyRepository

    @Autowired
    private lateinit var playerRepository: PlayerRepository

    private lateinit var mockMvc: MockMvc
    private val objectMapper = ObjectMapper()

    @BeforeEach
    fun setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build()
        playerRepository.deleteAll()
        lobbyRepository.deleteAll()
    }

    @Nested
    @DisplayName("joinLobby")
    inner class JoinLobbyTests {

        @Test
        @DisplayName("should join lobby with valid request")
        fun `should join lobby with valid request`() {
            // Given
            val lobby = lobbyService.createLobby(123L, 4)
            val request = JoinLobbyRequest(
                lobbyCode = lobby.code,
                name = "TestPlayer",
                color = "#FF0000"
            )

            // When & Then
            mockMvc.perform(
                post("/api/players/join")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(request))
            )
                .andExpect(status().isOk)
                .andExpect(jsonPath("$.name").value("TestPlayer"))
                .andExpect(jsonPath("$.color").value("#FF0000"))
                .andExpect(jsonPath("$.lobbyId").value(lobby.id))
        }

        @Test
        @DisplayName("should join lobby with random name and color when not provided")
        fun `should join lobby with random name and color when not provided`() {
            // Given
            val lobby = lobbyService.createLobby(123L, 4)
            val request = JoinLobbyRequest(
                lobbyCode = lobby.code,
                name = null,
                color = null
            )

            // When & Then
            mockMvc.perform(
                post("/api/players/join")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(request))
            )
                .andExpect(status().isOk)
                .andExpect(jsonPath("$.name").exists())
                .andExpect(jsonPath("$.color").exists())
                .andExpect(jsonPath("$.lobbyId").value(lobby.id))
        }

        @Test
        @DisplayName("should return 400 when lobby not found")
        fun `should return 400 when lobby not found`() {
            // Given
            val request = JoinLobbyRequest(
                lobbyCode = "INVALID",
                name = "TestPlayer",
                color = "#FF0000"
            )

            // When & Then
            mockMvc.perform(
                post("/api/players/join")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(request))
            )
                .andExpect(status().isBadRequest)
        }

        @Test
        @DisplayName("should return 400 when lobby is full")
        fun `should return 400 when lobby is full`() {
            // Given
            val lobby = lobbyService.createLobby(123L, 1)
            
            // Fill the lobby
            playerService.createPlayer(lobby, "PlayerA", "#FF0000", 1)
            
            val request = JoinLobbyRequest(
                lobbyCode = lobby.code,
                name = "PlayerB",
                color = "#00FF00"
            )

            // When & Then
            mockMvc.perform(
                post("/api/players/join")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(request))
            )
                .andExpect(status().isBadRequest)
        }

        @Test
        @DisplayName("should return 400 when lobby game has started")
        fun `should return 400 when lobby game has started`() {
            // Given
            val lobby = lobbyService.createLobby(123L, 4)
            val startedLobby = lobby.copy(isGameStarted = true)
            lobbyRepository.save(startedLobby)
            
            val request = JoinLobbyRequest(
                lobbyCode = lobby.code,
                name = "TestPlayer",
                color = "#FF0000"
            )

            // When & Then
            mockMvc.perform(
                post("/api/players/join")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(request))
            )
                .andExpect(status().isBadRequest)
        }
    }

    @Nested
    @DisplayName("updatePlayerName")
    inner class UpdatePlayerNameTests {

        @Test
        @DisplayName("should update player name when valid")
        fun `should update player name when valid`() {
            // Given
            val lobby = lobbyService.createLobby(123L, 4)
            val player = playerService.createPlayer(lobby, "OldName", "#FF0000", 1)
            val request = UpdateNameRequest(name = "NewName")

            // When & Then
            mockMvc.perform(
                put("/api/players/${player.id}/name")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(request))
            )
                .andExpect(status().isOk)
                .andExpect(jsonPath("$.name").value("NewName"))
        }

        @Test
        @DisplayName("should return 400 when name contains invalid characters")
        fun `should return 400 when name contains invalid characters`() {
            // Given
            val lobby = lobbyService.createLobby(123L, 4)
            val player = playerService.createPlayer(lobby, "ValidName", "#FF0000", 1)
            val request = UpdateNameRequest(name = "Invalid123")

            // When & Then
            mockMvc.perform(
                put("/api/players/${player.id}/name")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(request))
            )
                .andExpect(status().isBadRequest)
        }

        @Test
        @DisplayName("should return 400 when name is already taken")
        fun `should return 400 when name is already taken`() {
            // Given
            val lobby = lobbyService.createLobby(123L, 4)
            val player1 = playerService.createPlayer(lobby, "PlayerA", "#FF0000", 1)
            val player2 = playerService.createPlayer(lobby, "PlayerB", "#00FF00", 2)
            val request = UpdateNameRequest(name = "PlayerA")

            // When & Then
            mockMvc.perform(
                put("/api/players/${player2.id}/name")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(request))
            )
                .andExpect(status().isBadRequest)
        }
    }

    @Nested
    @DisplayName("updatePlayerColor")
    inner class UpdatePlayerColorTests {

        @Test
        @DisplayName("should update player color when valid")
        fun `should update player color when valid`() {
            // Given
            val lobby = lobbyService.createLobby(123L, 4)
            val player = playerService.createPlayer(lobby, "PlayerA", "#FF0000", 1)
            val request = UpdateColorRequest(color = "#00FF00")

            // When & Then
            mockMvc.perform(
                put("/api/players/${player.id}/color")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(request))
            )
                .andExpect(status().isOk)
                .andExpect(jsonPath("$.color").value("#00FF00"))
        }

        @Test
        @DisplayName("should return 400 when color is already taken")
        fun `should return 400 when color is already taken`() {
            // Given
            val lobby = lobbyService.createLobby(123L, 4)
            val player1 = playerService.createPlayer(lobby, "PlayerA", "#FF0000", 1)
            val player2 = playerService.createPlayer(lobby, "PlayerB", "#00FF00", 2)
            val request = UpdateColorRequest(color = "#FF0000")

            // When & Then
            mockMvc.perform(
                put("/api/players/${player2.id}/color")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(request))
            )
                .andExpect(status().isBadRequest)
        }
    }

    @Nested
    @DisplayName("removePlayer")
    inner class RemovePlayerTests {

        @Test
        @DisplayName("should remove player successfully")
        fun `should remove player successfully`() {
            // Given
            val lobby = lobbyService.createLobby(123L, 4)
            val player = playerService.createPlayer(lobby, "PlayerA", "#FF0000", 1)

            // When & Then
            mockMvc.perform(
                delete("/api/players/${player.id}")
            )
                .andExpect(status().isOk)
        }
    }

    @Nested
    @DisplayName("kickPlayer")
    inner class KickPlayerTests {

        @Test
        @DisplayName("should kick player when host requests it")
        fun `should kick player when host requests it`() {
            // Given
            val hostId = 123L
            val lobby = lobbyService.createLobby(hostId, 4)
            val hostPlayer = playerService.createHostPlayer(lobby, hostId)
            val playerToKick = playerService.createPlayer(lobby, "PlayerB", "#00FF00", 2)

            // When & Then
            mockMvc.perform(
                delete("/api/players/${playerToKick.id}/kick")
                    .header("hostId", hostId.toString())
            )
                .andExpect(status().isOk)
        }

        @Test
        @DisplayName("should return 400 when non-host requests to kick player")
        fun `should return 400 when non-host requests to kick player`() {
            // Given
            val hostId = 123L
            val nonHostId = 456L
            val lobby = lobbyService.createLobby(hostId, 4)
            val playerToKick = playerService.createPlayer(lobby, "PlayerB", "#00FF00", 2)

            // When & Then
            mockMvc.perform(
                delete("/api/players/${playerToKick.id}/kick")
                    .header("hostId", nonHostId.toString())
            )
                .andExpect(status().isBadRequest)
        }

        @Test
        @DisplayName("should return 400 when host tries to kick themselves")
        fun `should return 400 when host tries to kick themselves`() {
            // Given
            val hostId = 123L
            val lobby = lobbyService.createLobby(hostId, 4)
            val hostPlayer = playerService.createHostPlayer(lobby, hostId)

            // When & Then
            mockMvc.perform(
                delete("/api/players/${hostPlayer.id}/kick")
                    .header("hostId", hostId.toString())
            )
                .andExpect(status().isBadRequest)
        }
    }

    @Nested
    @DisplayName("leavePlayer")
    inner class LeavePlayerTests {

        @Test
        @DisplayName("should allow non-host player to leave lobby")
        fun `should allow non-host player to leave lobby`() {
            // Given
            val lobby = lobbyService.createLobby(123L, 4)
            val player = playerService.createPlayer(lobby, "PlayerB", "#00FF00", 2)

            // When & Then
            mockMvc.perform(
                delete("/api/players/${player.id}/leave")
            )
                .andExpect(status().isOk)
        }

        @Test
        @DisplayName("should return 400 when host tries to leave lobby")
        fun `should return 400 when host tries to leave lobby`() {
            // Given
            val hostId = 123L
            val lobby = lobbyService.createLobby(hostId, 4)
            val hostPlayer = playerService.createHostPlayer(lobby, hostId)

            // When & Then
            mockMvc.perform(
                delete("/api/players/${hostPlayer.id}/leave")
            )
                .andExpect(status().isBadRequest)
        }
    }

    @Nested
    @DisplayName("getAvailableColors")
    inner class GetAvailableColorsTests {

        @Test
        @DisplayName("should return available colors for lobby")
        fun `should return available colors for lobby`() {
            // Given
            val lobby = lobbyService.createLobby(123L, 4)

            // When & Then
            mockMvc.perform(
                get("/api/players/colors/${lobby.id}")
            )
                .andExpect(status().isOk)
                .andExpect(jsonPath("$").isArray)
                .andExpect(jsonPath("$.length()").value(10))
        }

        @Test
        @DisplayName("should return fewer colors when some are used")
        fun `should return fewer colors when some are used`() {
            // Given
            val lobby = lobbyService.createLobby(123L, 4)
            playerService.createPlayer(lobby, "PlayerA", "#FF6B6B", 1)

            // When & Then
            mockMvc.perform(
                get("/api/players/colors/${lobby.id}")
            )
                .andExpect(status().isOk)
                .andExpect(jsonPath("$").isArray)
                .andExpect(jsonPath("$.length()").value(9))
                .andExpect(jsonPath("$[?(@ == '#FF6B6B')]").doesNotExist())
        }

        @Test
        @DisplayName("should return 404 when lobby not found")
        fun `should return 404 when lobby not found`() {
            // When & Then
            mockMvc.perform(
                get("/api/players/colors/999")
            )
                .andExpect(status().isNotFound)
        }
    }
}
