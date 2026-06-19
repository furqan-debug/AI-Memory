package com.memoryos.app.domain.model

data class ExtractedMemorySignal(
    val people: List<String> = emptyList(),
    val dates: List<String> = emptyList(),
    val times: List<String> = emptyList(),
    val locations: List<String> = emptyList(),
    val tasks: List<String> = emptyList(),
    val commitments: List<String> = emptyList(),
    val topics: List<String> = emptyList()
)
