package dev.octave.contract

import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.descriptors.StructureKind
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.jsonObject

fun decodeIdentity(body: String): Identity {
    val answer = jellyscaleAnswer(body, Identity.serializer().descriptor)
    return Json.decodeFromJsonElement(Identity.serializer(), answer)
}

fun decodeRefusal(body: String): Refusal {
    val answer = jellyscaleAnswer(body, Refusal.serializer().descriptor)
    val action = answer["action"] as? JsonPrimitive
    if (action?.isString == true) return Json.decodeFromJsonElement(Refusal.serializer(), answer)
    val retrying = JsonObject(answer + ("action" to JsonPrimitive(Action.RETRY.wire)))
    return Json.decodeFromJsonElement(Refusal.serializer(), retrying)
}

fun Refusal.nextAction(): Action = Action.entries.firstOrNull { it.wire == action } ?: Action.RETRY

// Anything that does not name jellyscale is a foreign answer, to be judged by its HTTP status.
private fun jellyscaleAnswer(body: String, shape: SerialDescriptor): JsonObject {
    val answer = Json.parseToJsonElement(body).jsonObject.withDeclaredNames(shape).jsonObject
    require(answer["service"] == JsonPrimitive(service)) { "the answer is not from $service" }
    return answer
}

// The contract matches body field names in any capitals. This keeps only the model's fields, under
// the model's names. Two matches for one field are ambiguous, so neither is trusted.
@OptIn(ExperimentalSerializationApi::class)
private fun JsonElement.withDeclaredNames(shape: SerialDescriptor): JsonElement {
    if (this is JsonArray && shape.kind == StructureKind.LIST) {
        return JsonArray(map { it.withDeclaredNames(shape.getElementDescriptor(0)) })
    }
    if (this !is JsonObject || shape.kind != StructureKind.CLASS) return this
    val declared = (0 until shape.elementsCount).mapNotNull { index ->
        val name = shape.getElementName(index)
        val matches = entries.filter { it.key.equals(name, ignoreCase = true) }
        require(matches.size <= 1) { "$name appears more than once in different capitals" }
        matches.firstOrNull()?.let { name to it.value.withDeclaredNames(shape.getElementDescriptor(index)) }
    }
    return JsonObject(declared.toMap())
}
