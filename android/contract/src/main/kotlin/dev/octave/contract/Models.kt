// Generated from shared/contract/contract.json by shared/tools/generate.mjs. Do not edit.

package dev.octave.contract

import kotlinx.serialization.Serializable

@Serializable
data class IdentityVersion(
    val operations: List<String>,
    val version: String,
)

@Serializable
data class Identity(
    val release: String,
    val service: String,
    val versions: List<IdentityVersion>,
)

@Serializable
data class Refusal(
    val action: String,
    val reason: String,
    val service: String,
)

const val service = "jellyscale"
enum class Action(val wire: String) {
    ASK_OPERATOR("ask-operator"),
    CHECK_ADDRESS("check-address"),
    RETRY("retry"),
    UPDATE_APP("update-app"),
}
