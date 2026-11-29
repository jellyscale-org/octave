package dev.octave.contract

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class AnswersTest {
    private val published = Json.parseToJsonElement(File("../../shared/contract/contract.json").readText()).jsonObject
    private val cases = Json.parseToJsonElement(File("../../shared/cases/contract-tolerance.json").readText()).jsonObject

    @Test
    fun everyPublishedExampleAnswerDecodes() {
        val examples = mutableListOf<JsonObject>()
        published.getValue("paths").jsonObject.values.forEach { collectExamples(it as JsonObject, examples) }
        published.getValue("x-reasons").jsonObject.values.forEach {
            examples.add((it as JsonObject).getValue("example").jsonObject)
        }
        assertTrue(examples.size >= 12)
        examples.forEach { example ->
            when {
                "reason" in example -> assertEquals(
                    example.getValue("reason").jsonPrimitive.content,
                    decodeRefusal(example.toString()).reason,
                )
                "release" in example -> assertEquals(
                    example.getValue("release").jsonPrimitive.content,
                    decodeIdentity(example.toString()).release,
                )
                else -> assertEquals("3.1.0", example.getValue("openapi").jsonPrimitive.content)
            }
        }
    }

    @Test
    fun unknownFieldsAreIgnored() {
        val vector = cases.getValue("identityWithUnknownFields").jsonObject
        val identity = decodeIdentity(vector.getValue("body").toString())
        assertEquals(vector.getValue("release").jsonPrimitive.content, identity.release)
        val version = identity.versions.first()
        assertEquals(vector.getValue("version").jsonPrimitive.content, version.version)
        assertEquals(vector.getValue("operations").jsonArray.map { it.jsonPrimitive.content }, version.operations)
    }

    @Test
    fun anUnknownReasonKeepsItsActionAndAnUnknownActionBecomesRetry() {
        for (vector in cases.getValue("refusals").jsonArray) {
            val item = vector.jsonObject
            val refusal = decodeRefusal(item.getValue("body").toString())
            assertEquals(item.getValue("reason").jsonPrimitive.content, refusal.reason)
            assertEquals(item.getValue("action").jsonPrimitive.content, refusal.nextAction().wire)
        }
    }

    private fun collectExamples(item: JsonObject, into: MutableList<JsonObject>) {
        for (operation in item.values) {
            val responses = (operation as? JsonObject)?.get("responses") as? JsonObject ?: continue
            for (response in responses.values) {
                val content = (response as? JsonObject)?.get("content") as? JsonObject ?: continue
                val example = (content["application/json"] as? JsonObject)?.get("example") as? JsonObject ?: continue
                into.add(example)
            }
        }
    }
}
