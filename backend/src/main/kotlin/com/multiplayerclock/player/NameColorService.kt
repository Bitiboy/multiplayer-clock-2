package com.multiplayerclock.player

import com.multiplayerclock.lobby.Lobby
import org.springframework.stereotype.Service
import java.util.*
import kotlin.random.Random

@Service
class NameColorService {
    
    private val adjectives = listOf(
        "Swift", "Brave", "Clever", "Bright", "Bold", "Quick", "Sharp", "Wise",
        "Strong", "Calm", "Wild", "Gentle", "Fierce", "Noble", "Proud", "Free"
    )
    
    private val animals = listOf(
        "Tiger", "Eagle", "Wolf", "Lion", "Fox", "Bear", "Hawk", "Panther",
        "Falcon", "Lynx", "Raven", "Cobra", "Shark", "Rhino", "Buffalo", "Stag"
    )
    
    private val presetColors = listOf(
        "#FF6B6B", "#4ECDC4", "#45B7D1", "#96CEB4", "#FFEAA7",
        "#DDA0DD", "#98D8C8", "#F7DC6F", "#BB8FCE", "#85C1E9"
    )
    
    fun generateRandomName(): String {
        val adjective = adjectives[Random.nextInt(adjectives.size)]
        val animal = animals[Random.nextInt(animals.size)]
        return "$adjective$animal"
    }
    
    fun getAvailableColors(lobby: Lobby, playerRepository: PlayerRepository): List<String> {
        val usedColors = playerRepository.findByLobbyId(lobby.id).map { it.color }.toSet()
        return presetColors.filter { !usedColors.contains(it) }
    }
    
    fun getRandomAvailableColor(lobby: Lobby, playerRepository: PlayerRepository): String {
        val availableColors = getAvailableColors(lobby, playerRepository)
        return if (availableColors.isNotEmpty()) {
            availableColors[Random.nextInt(availableColors.size)]
        } else {
            // Fallback to a random color if all are taken (shouldn't happen with 10 colors max)
            presetColors[Random.nextInt(presetColors.size)]
        }
    }
    
    fun generateUniqueName(lobby: Lobby, playerRepository: PlayerRepository): String {
        var name: String
        var attempts = 0
        do {
            name = generateRandomName()
            attempts++
        } while (playerRepository.existsByLobbyIdAndName(lobby.id, name) && attempts < 100)
        
        // If we can't generate a unique name after 100 attempts, append a number
        if (attempts >= 100) {
            name = "${generateRandomName()}${Random.nextInt(1000)}"
        }
        
        return name
    }
}
