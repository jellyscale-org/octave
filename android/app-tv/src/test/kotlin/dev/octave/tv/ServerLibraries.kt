package dev.octave.tv

import android.app.Application
import dev.octave.catalog.Catalog
import dev.octave.catalog.ServerAnswer
import dev.octave.catalog.ServerCall
import dev.octave.tv.library.CatalogLibrary
import dev.octave.tv.library.ContractExamples
import dev.octave.tv.library.Library
import java.io.File
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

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

// The server refuses the lists until the test lets it answer. Counting requests would not do: Robolectric opens
// Octave twice, and the first may ask too.
internal class RefusesListsApp : Application(), LibraryOwner {
    @Volatile var answering = false

    override val library = libraryOf { path, query ->
        if (answering) examples.get(path, query) else ServerAnswer.Answer(503, UNAVAILABLE)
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

private const val ASK_OPERATOR = """{"action":"ask-operator","reason":"version-not-served","service":"jellyscale"}"""

// The server refuses the lists, and says only whoever runs it can help.
internal class ListsAskOperatorApp : Application(), LibraryOwner {
    override val library = libraryOf { path, query ->
        if (isTitle(path)) examples.get(path, query) else ServerAnswer.Answer(404, ASK_OPERATOR)
    }
}

// The server refuses every title the same way.
internal class TitleAskOperatorApp : Application(), LibraryOwner {
    override val library = libraryOf { path, query ->
        if (isTitle(path)) ServerAnswer.Answer(404, ASK_OPERATOR) else examples.get(path, query)
    }
}

// The server refuses titles until the test lets it answer.
internal class RefusesTitlesApp : Application(), LibraryOwner {
    @Volatile var answering = false

    override val library = libraryOf { path, query ->
        if (!isTitle(path) || answering) examples.get(path, query) else ServerAnswer.Answer(503, UNAVAILABLE)
    }
}

// A title's answer waits until the test lets it through.
internal class SlowTitleApp : Application(), LibraryOwner {
    // Counted down once the title's request has reached the server. Octave asks from a background thread, which a
    // busy machine may not have started yet when the test's next press arrives.
    val titleAsked = CountDownLatch(1)

    val answerTitle = CountDownLatch(1)

    // Counted down once the title's answer has left the server.
    val titleAnswered = CountDownLatch(1)

    override val library = libraryOf { path, query ->
        if (!isTitle(path)) return@libraryOf examples.get(path, query)
        titleAsked.countDown()
        answerTitle.await(TITLE_WAIT_SECONDS, TimeUnit.SECONDS)
        examples.get(path, query).also { titleAnswered.countDown() }
    }
}

private const val TITLE_WAIT_SECONDS = 10L

// A show on the server with no episode yet.
internal class NoEpisodesApp : Application(), LibraryOwner {
    override val library = libraryOf { path, query ->
        val answer = examples.get(path, query)
        if (!isTitle(path) || answer !is ServerAnswer.Answer) return@libraryOf answer
        ServerAnswer.Answer(answer.status, answer.body.replace(Regex("\"seasons\":\\[.*]"), "\"seasons\":[]"))
    }
}
