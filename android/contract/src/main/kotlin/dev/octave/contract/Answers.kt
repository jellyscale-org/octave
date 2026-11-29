package dev.octave.contract

import kotlinx.serialization.json.Json

private val json = Json { ignoreUnknownKeys = true }

fun decodeIdentity(body: String): Identity = json.decodeFromString(body)

fun decodeRefusal(body: String): Refusal = json.decodeFromString(body)

fun Refusal.nextAction(): Action = Action.entries.firstOrNull { it.wire == action } ?: Action.RETRY
