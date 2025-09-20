package com.multiplayerclock.lobby

import com.fasterxml.jackson.databind.ObjectMapper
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
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.content
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import org.springframework.test.web.servlet.setup.MockMvcBuilders
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.context.WebApplicationContext

@SpringBootTest
@AutoConfigureWebMvc
@TestPropertySource(properties = [
    "spring.datasource.url=jdbc:h2:mem:testdb-lobbycontroller",
    "spring.datasource.driver-class-name=org.h2.Driver",
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "spring.h2.console.enabled=true"
])
@Transactional
@DisplayName("LobbyController Integration Tests")
class LobbyControllerTest {

    @Autowired
    private lateinit var webApplicationContext: WebApplicationContext

    @Autowired
    private lateinit var lobbyService: LobbyService

    private lateinit var mockMvc: MockMvc
    private val objectMapper = ObjectMapper()

    @BeforeEach
    fun setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build()
    }

    @Nested
    @DisplayName("createLobby")
    inner class CreateLobbyTests {

        @Test
        @DisplayName("should create lobby successfully with valid request")
        fun `should create lobby successfully with valid request`() {
            // Given
            val request = CreateLobbyRequest(hostId = 123L, maxSeats = 4)

            // When & Then
            mockMvc.perform(
                post("/api/lobbies")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(request))
            )
                .andExpect(status().isOk)
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.code").exists())
                .andExpect(jsonPath("$.hostId").value(123))
                .andExpect(jsonPath("$.maxSeats").value(4))
                .andExpect(jsonPath("$.isGameStarted").value(false))
                .andExpect(jsonPath("$.totalTimeMinutes").value(10))
                .andExpect(jsonPath("$.timeIncrementSeconds").value(30))
                .andExpect(jsonPath("$.players").isArray)
                .andExpect(jsonPath("$.players").isEmpty)
        }

        @Test
        @DisplayName("should create lobby with minimum seats")
        fun `should create lobby with minimum seats`() {
            // Given
            val request = CreateLobbyRequest(hostId = 456L, maxSeats = 2)

            // When & Then
            mockMvc.perform(
                post("/api/lobbies")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(request))
            )
                .andExpect(status().isOk)
                .andExpect(jsonPath("$.maxSeats").value(2))
                .andExpect(jsonPath("$.hostId").value(456))
        }

        @Test
        @DisplayName("should create lobby with maximum seats")
        fun `should create lobby with maximum seats`() {
            // Given
            val request = CreateLobbyRequest(hostId = 789L, maxSeats = 10)

            // When & Then
            mockMvc.perform(
                post("/api/lobbies")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(request))
            )
                .andExpect(status().isOk)
                .andExpect(jsonPath("$.maxSeats").value(10))
                .andExpect(jsonPath("$.hostId").value(789))
        }

        @Test
        @DisplayName("should create lobby with zero hostId")
        fun `should create lobby with zero hostId`() {
            // Given
            val request = CreateLobbyRequest(hostId = 0L, maxSeats = 4)

            // When & Then
            mockMvc.perform(
                post("/api/lobbies")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(request))
            )
                .andExpect(status().isOk)
                .andExpect(jsonPath("$.hostId").value(0))
                .andExpect(jsonPath("$.maxSeats").value(4))
        }

        @Test
        @DisplayName("should create lobby with negative hostId")
        fun `should create lobby with negative hostId`() {
            // Given
            val request = CreateLobbyRequest(hostId = -1L, maxSeats = 4)

            // When & Then
            mockMvc.perform(
                post("/api/lobbies")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(request))
            )
                .andExpect(status().isOk)
                .andExpect(jsonPath("$.hostId").value(-1))
                .andExpect(jsonPath("$.maxSeats").value(4))
        }

        @Test
        @DisplayName("should return 400 for invalid JSON")
        fun `should return 400 for invalid JSON`() {
            // When & Then
            mockMvc.perform(
                post("/api/lobbies")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("{ invalid json }")
            )
                .andExpect(status().isBadRequest)
        }

        @Test
        @DisplayName("should handle missing required fields with defaults")
        fun `should handle missing required fields with defaults`() {
            // When & Then - Jackson will use default values for missing fields
            mockMvc.perform(
                post("/api/lobbies")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("{}")
            )
                .andExpect(status().isOk)
                .andExpect(jsonPath("$.hostId").value(0)) // default Long value
                .andExpect(jsonPath("$.maxSeats").value(0)) // default Int value
        }

        @Test
        @DisplayName("should handle null hostId with default")
        fun `should handle null hostId with default`() {
            // When & Then - Jackson will use default values for null fields
            mockMvc.perform(
                post("/api/lobbies")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("{\"maxSeats\": 4}")
            )
                .andExpect(status().isOk)
                .andExpect(jsonPath("$.hostId").value(0)) // default Long value
                .andExpect(jsonPath("$.maxSeats").value(4))
        }

        @Test
        @DisplayName("should handle null maxSeats with default")
        fun `should handle null maxSeats with default`() {
            // When & Then - Jackson will use default values for null fields
            mockMvc.perform(
                post("/api/lobbies")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("{\"hostId\": 123}")
            )
                .andExpect(status().isOk)
                .andExpect(jsonPath("$.hostId").value(123))
                .andExpect(jsonPath("$.maxSeats").value(0)) // default Int value
        }

        @Test
        @DisplayName("should return 415 for request without Content-Type header")
        fun `should return 415 for request without Content-Type header`() {
            // Given
            val request = CreateLobbyRequest(hostId = 111L, maxSeats = 4)

            // When & Then - Spring defaults to application/octet-stream which is not supported
            mockMvc.perform(
                post("/api/lobbies")
                    .content(objectMapper.writeValueAsString(request))
            )
                .andExpect(status().isUnsupportedMediaType)
        }

        @Test
        @DisplayName("should verify response structure")
        fun `should verify response structure`() {
            // Given
            val request = CreateLobbyRequest(hostId = 222L, maxSeats = 6)

            // When & Then
            mockMvc.perform(
                post("/api/lobbies")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(request))
            )
                .andExpect(status().isOk)
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.code").exists())
                .andExpect(jsonPath("$.hostId").exists())
                .andExpect(jsonPath("$.maxSeats").exists())
                .andExpect(jsonPath("$.isGameStarted").exists())
                .andExpect(jsonPath("$.totalTimeMinutes").exists())
                .andExpect(jsonPath("$.timeIncrementSeconds").exists())
                .andExpect(jsonPath("$.players").exists())
        }
    }


}
