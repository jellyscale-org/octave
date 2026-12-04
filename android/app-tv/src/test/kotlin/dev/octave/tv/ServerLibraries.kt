package dev.octave.tv

import android.app.Application
import dev.octave.catalog.Catalog
import dev.octave.catalog.ServerAnswer
import dev.octave.catalog.ServerCall
import dev.octave.tv.library.CatalogLibrary
import dev.octave.tv.library.ContractExamples
import dev.octave.tv.library.Library
import java.io.File

// Octave as a server would fill it: the Catalog library, asking a server made of the pinned contract's example
// answers, changed where a test needs another answer. Nothing is sent anywhere.

private val examples by lazy { ContractExamples(File("../../shared/contract/contract.json").readText()) }

private const val UNAVAILABLE = """{"action":"retry","reason":"unavailable","service":"jellyscale"}"""
private const val NOT_FOUND = """{"action":"reload","reason":"title-not-found","service":"jellyscale"}"""

private fun libraryOf(server: ServerCall): Library = CatalogLibrary(Catalog(server))

private fun isTitle(path: String) = path.startsWith("/api/v1/titles/")

// The contract's films and shows, as its examples give them.
internal class ExamplesApp : Application(), LibraryOwner {
    override val library = libraryOf(examples)
}

// The server refuses each list the first time it is asked, then answers.
internal class RefusesOnceApp : Application(), LibraryOwner {
    private val asked = mutableSetOf<String>()

    override val library = libraryOf { path, query ->
        if (asked.add(path)) ServerAnswer.Answer(503, UNAVAILABLE) else examples.get(path, query)
    }
}

// A library with no films and no shows yet.
internal class EmptyApp : Application(), LibraryOwner {
    override val library = libraryOf { path, _ ->
        val body = if (path.startsWith("/api/v1/films")) """{"films":[],"next":null}""" else """{"next":null,"shows":[]}"""
        ServerAnswer.Answer(200, body)
    }
}

// Every title has gone from the server since its list was read.
internal class TitleGoneApp : Application(), LibraryOwner {
    override val library = libraryOf { path, query ->
        if (isTitle(path)) ServerAnswer.Answer(404, NOT_FOUND) else examples.get(path, query)
    }
}

// The film is on the server but can't play yet.
internal class NotReadyApp : Application(), LibraryOwner {
    override val library = libraryOf { path, query ->
        val answer = examples.get(path, query)
        if (!isTitle(path) || answer !is ServerAnswer.Answer) return@libraryOf answer
        ServerAnswer.Answer(answer.status, answer.body.replaceFirst("\"ready\":true", "\"ready\":false"))
    }
}
