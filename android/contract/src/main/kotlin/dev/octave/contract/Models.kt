// Generated from shared/contract/contract.json by shared/tools/generate.mjs. Do not edit.

package dev.octave.contract

import kotlinx.serialization.Serializable

@Serializable
data class Device(
    val credential: String,
)

@Serializable
data class DeviceRequest(
    val code: String,
    val verifier: String,
)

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
data class Me(
    val isOperator: Boolean,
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
    SIGN_IN("sign-in"),
    UPDATE_APP("update-app"),
}
