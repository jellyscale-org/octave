// Generated from shared/contract/contract.json by shared/tools/generate.mjs. Do not edit.

package dev.octave.contract

import kotlinx.serialization.Serializable

@Serializable
data class Chapter(
    val name: String?,
    val startMs: Int,
)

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
data class Episode(
    val id: String,
    val lastNumber: Int?,
    val name: String?,
    val number: Int?,
    val ready: Boolean,
    val seasonName: String?,
    val seasonNumber: Int,
    val seasonSpecials: Boolean,
    val showName: String,
)

@Serializable
data class EpisodeDetails(
    val id: String,
    val kind: String,
    val lastNumber: Int?,
    val name: String?,
    val number: Int?,
    val ready: Boolean,
    val seasonId: String,
    val seasonName: String?,
    val seasonNumber: Int,
    val seasonSpecials: Boolean,
    val showId: String,
    val showName: String,
    val versions: List<Version>,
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
data class FilmDetails(
    val id: String,
    val kind: String,
    val label: String?,
    val name: String,
    val poster: String?,
    val ready: Boolean,
    val versions: List<Version>,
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
data class Picture(
    val codec: String,
    val hdr: String,
    val height: Int,
    val width: Int,
)

@Serializable
data class Refusal(
    val action: String,
    val reason: String,
    val service: String,
)

@Serializable
data class Season(
    val episodes: List<Episode>,
    val id: String,
    val name: String?,
    val number: Int,
    val specials: Boolean,
)

@Serializable
data class SeasonDetails(
    val episodes: List<Episode>,
    val id: String,
    val kind: String,
    val name: String?,
    val number: Int,
    val showId: String,
    val showName: String,
    val specials: Boolean,
)

@Serializable
data class Show(
    val id: String,
    val name: String,
    val poster: String?,
    val year: Int?,
)

@Serializable
data class ShowDetails(
    val id: String,
    val kind: String,
    val name: String,
    val poster: String?,
    val seasons: List<Season>,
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
data class Track(
    val audioDescription: Boolean,
    val beside: Boolean,
    val channels: Int?,
    val codec: String,
    val commentary: Boolean,
    val default: Boolean,
    val forced: Boolean,
    val hearingImpaired: Boolean,
    val id: String,
    val image: Boolean,
    val kind: String,
    val language: String?,
    val text: Boolean,
    val title: String?,
)

@Serializable
data class Version(
    val chapters: List<Chapter>?,
    val id: String,
    val lengthMs: Int?,
    val picture: Picture?,
    val reason: String? = null,
    val state: String,
    val tracks: List<Track>?,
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
