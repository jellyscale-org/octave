package dev.octave.player

import android.content.Context
import android.media.MediaFormat
import android.net.Uri
import androidx.annotation.OptIn
import androidx.media3.common.MimeTypes
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.mediacodec.MediaCodecUtil
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.shadows.MediaCodecInfoBuilder
import org.robolectric.shadows.ShadowMediaCodec
import org.robolectric.shadows.ShadowMediaCodecList

private const val BROKEN_DECODER = "test.broken.decoder"

/** `switch.mkv` is four seconds of silence: mono PCM sound, then AC-3 5.1 sound. Made with ffmpeg. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
@OptIn(UnstableApi::class)
class SwitchTest {
    @get:Rule
    val folder = TemporaryFolder()

    private val context: Context = RuntimeEnvironment.getApplication()
    private lateinit var player: VideoPlayer

    @Before
    fun start() {
        addBrokenAc3Decoder()
        player = VideoPlayer(context, okhttp3.OkHttpClient())
    }

    @After
    fun stop() {
        player.release()
        ShadowMediaCodec.clearCodecs()
        ShadowMediaCodecList.reset()
        MediaCodecUtil.clearDecoderInfoCache()
    }

    @Test
    fun saysASwitchIsUnderWayAndThenThatItFailedWithTheOldSoundPlayingOn() {
        player.load(Media(film()))
        waitUntil(player) { player.state.phase == PlayerPhase.READY && player.state.sound != null }
        val (pcm, surround) = player.state.audioTracks

        player.selectAudio(surround.id)
        assertTrue(player.state.switchingTrack)
        waitUntil(player) { player.state.trackSwitchFailed }
        waitUntil(player) { player.state.isPlaying }

        assertNull(player.state.failure)
        assertEquals(pcm.id, player.state.audioTracks.single { it.selected }.id)
        assertEquals(MimeTypes.AUDIO_RAW, player.state.sound?.format)
    }

    private fun film(): String {
        val file = folder.newFile("switch.mkv")
        javaClass.getResourceAsStream("/switch.mkv")!!.use { input -> file.outputStream().use(input::copyTo) }
        return Uri.fromFile(file).toString()
    }

    private fun addBrokenAc3Decoder() {
        val format = MediaFormat.createAudioFormat(MimeTypes.AUDIO_AC3, 48_000, 6)
        val capabilities = MediaCodecInfoBuilder.CodecCapabilitiesBuilder.newBuilder().setMediaFormat(format).build()
        ShadowMediaCodecList.addCodec(MediaCodecInfoBuilder.newBuilder().setName(BROKEN_DECODER).setCapabilities(capabilities).build())
        ShadowMediaCodec.addDecoder(BROKEN_DECODER, ShadowMediaCodec.CodecConfig(64 * 1024, 64 * 1024) { _, _ -> error("broken") })
        MediaCodecUtil.clearDecoderInfoCache()
    }
}
