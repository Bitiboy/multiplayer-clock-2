package com.multiplayerclock

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication

@SpringBootApplication
class MultiplayerClockBackendApplication

fun main(args: Array<String>) {
    runApplication<MultiplayerClockBackendApplication>(*args)
}
