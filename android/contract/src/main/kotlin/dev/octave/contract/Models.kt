// Generated from shared/contract/contract.json by shared/tools/generate.mjs. Do not edit.

package dev.octave.contract

import kotlinx.serialization.Serializable

@Serializable
data class Device(
    val credential: String,
    val device: SignedInDevice? = null,
)

@Serializable
data class DeviceList(
    val devices: List<SignedInDevice>,
)

@Serializable
data class DeviceRequest(
    val code: String,
    val name: String? = null,
    val verifier: String,
)

@Serializable
data class Film(
    val id: String,
    val label: String?,
    val name: String,
    val poster: String?,
    val year: Int?,
)

@Serializable
data class FilmList(
    val films: List<Film>,
    val next: String?,
)

@Serializable
data class IdentityVersion(
    val operations: List<String>,
    val optionalFields: Map<String, List<String>>? = null,
    val version: String,
)

@Serializable
data class Identity(
    val release: String,
    val service: String,
    val versions: List<IdentityVersion>,
)

@Serializable
data class LetterListLetter(
    val from: String,
    val letter: String,
)

@Serializable
data class LetterList(
    val letters: List<LetterListLetter>,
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

@Serializable
data class Show(
    val id: String,
    val name: String,
    val poster: String?,
    val year: Int?,
)

@Serializable
data class ShowList(
    val next: String?,
    val shows: List<Show>,
)

@Serializable
data class SignedInDevice(
    val app: String,
    val current: Boolean,
    val id: String,
    val lastUsedAt: String,
    val name: String?,
    val signedInAt: String,
)

@Serializable
data class WebDevice(
    val device: SignedInDevice,
)

@Serializable
data class WebSignInRequest(
    val code: String,
    val name: String? = null,
    val pageKey: String,
)

const val service = "jellyscale"
enum class Action(val wire: String) {
    ASK_OPERATOR("ask-operator"),
    CHECK_ADDRESS("check-address"),
    RELOAD("reload"),
    RETRY("retry"),
    SIGN_IN("sign-in"),
    UPDATE_APP("update-app"),
}
