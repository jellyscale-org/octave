package dev.octave.player

import android.net.Uri
import androidx.annotation.OptIn
import androidx.media3.common.C
import androidx.media3.common.util.UnstableApi
import androidx.media3.extractor.DefaultExtractorsFactory
import androidx.media3.extractor.Extractor
import androidx.media3.extractor.ExtractorsFactory
import androidx.media3.extractor.mkv.MatroskaExtractor
import androidx.media3.extractor.text.DefaultSubtitleParserFactory

// Matroska's TrackEntry element.
private const val TRACK_ENTRY = 0xAE
private const val NANOSECONDS_PER_SECOND = 1_000_000_000f

/** Media3's own file readers, with its Matroska reader swapped for one that keeps the frame rate the file states. */
@OptIn(UnstableApi::class)
internal object Extractors : ExtractorsFactory {
    override fun createExtractors(): Array<Extractor> = createExtractors(Uri.EMPTY, emptyMap())

    override fun createExtractors(uri: Uri, responseHeaders: Map<String, List<String>>): Array<Extractor> =
        DefaultExtractorsFactory().createExtractors(uri, responseHeaders)
            .map { extractor -> if (extractor is MatroskaExtractor) RatedMatroskaExtractor() else extractor }
            .toTypedArray()
}

/**
 * Media3's Matroska reader times a video track's frames by the track's default frame duration but leaves
 * its frame rate unset, so this one gives that duration as the rate. A track that states none keeps no rate.
 * Built as Media3's default factory builds its Matroska reader.
 */
@OptIn(UnstableApi::class)
private class RatedMatroskaExtractor : MatroskaExtractor(DefaultSubtitleParserFactory(), 0) {
    override fun endMasterElement(id: Int) {
        if (id != TRACK_ENTRY) return super.endMasterElement(id)
        val track = getCurrentTrack(id)
        super.endMasterElement(id)
        // The reader hands the format on only once all the tracks are read.
        val format = track.format ?: return
        val frameNs = track.defaultSampleDurationNs
        if (track.type != C.TRACK_TYPE_VIDEO || frameNs <= 0 || format.frameRate > 0f) return
        track.format = format.buildUpon().setFrameRate(NANOSECONDS_PER_SECOND / frameNs).build()
    }
}
