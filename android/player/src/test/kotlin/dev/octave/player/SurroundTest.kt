package dev.octave.player

import android.content.Context
import android.content.Intent
import android.media.AudioFormat
import android.media.AudioManager
import android.media.MediaCrypto
import android.media.MediaFormat
import android.net.Uri
import android.view.Surface
import androidx.annotation.OptIn
import androidx.media3.common.MimeTypes
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.mediacodec.MediaCodecUtil
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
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
import org.robolectric.shadows.ShadowAudioTrack
import org.robolectric.shadows.ShadowMediaCodec
import org.robolectric.shadows.ShadowMediaCodecList
import java.nio.ByteBuffer

private const val AC3_DECODER = "test.ac3.decoder"

// One AC-3 frame decoded: 1536 samples of six 16-bit channels.
private const val DECODED_FRAME_BYTES = 1536 * 6 * 2

/** `surround.mkv` is four seconds of silent AC-3 5.1 sound, made with ffmpeg. A receiver is mimicked by the HDMI plug broadcast. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
@OptIn(UnstableApi::class)
class SurroundTest {
    @get:Rule
    val folder = TemporaryFolder()

    private val context: Context = RuntimeEnvironment.getApplication()
    private lateinit var player: VideoPlayer

    @Before
    fun start() {
        ShadowAudioTrack.addAllowedNonPcmEncoding(AudioFormat.ENCODING_AC3)
        MediaCodecUtil.clearDecoderInfoCache()
        plugReceiver(true)
        player = VideoPlayer(context, okhttp3.OkHttpClient())
    }

    @After
    fun stop() {
        player.release()
        ShadowAudioTrack.clearAllowedNonPcmEncodings()
        ShadowMediaCodec.clearCodecs()
        ShadowMediaCodecList.reset()
        MediaCodecUtil.clearDecoderInfoCache()
    }

    @Test
    fun passesSurroundSoundToTheReceiverAndReportsIt() {
        play()

        val sound = checkNotNull(player.state.sound)
        assertEquals(MimeTypes.AUDIO_AC3, sound.format)
        assertEquals(6, sound.channels)
        assertEquals(false, sound.atmos)
        assertNull(sound.decoder)
        assertTrue(player.state.speedLosesSurround)
    }

    @Test
    fun keepsNormalSpeedWhereThisDeviceCannotDecodeTheSound() {
        play()

        player.setSpeed(1.5f)

        assertEquals(1f, player.state.speed)
        assertFalse(player.state.speedChangeable)
        assertEquals(SoundOutput.PASSED_THROUGH, player.state.sound?.output)
    }

    @Test
    fun decodesTheSoundAtOtherSpeedsAndPassesItThroughAgainAtNormalSpeed() {
        addAc3Decoder()
        play()

        player.setSpeed(1.5f)
        waitUntil(player) { player.state.sound?.output == SoundOutput.DECODED }

        assertEquals(1.5f, player.state.speed)
        assertEquals(AC3_DECODER, player.state.sound?.decoder)
        assertTrue(player.state.speedChangeable)
        assertTrue("the warning stays while decoding", player.state.speedLosesSurround)

        player.setSpeed(1f)
        waitUntil(player) { player.state.sound?.output == SoundOutput.PASSED_THROUGH }

        assertNull(player.state.sound?.decoder)
        assertEquals(null, player.state.failure)
    }

    @Test
    fun goesBackToNormalSpeedAndPassthroughWhenDecodingForAnotherSpeedFails() {
        addAc3Decoder(starts = false)
        play()

        player.setSpeed(1.5f)
        waitUntil(player) { player.state.trackSwitchFailed }
        waitUntil(player) { player.state.sound?.output == SoundOutput.PASSED_THROUGH && player.state.isPlaying }

        assertEquals(1f, player.state.speed)
        assertNull(player.state.failure)
    }

    @Test
    fun keepsPlayingOnTheTvWhenTheReceiverIsSwitchedOff() {
        addAc3Decoder()
        play()

        plugReceiver(false)
        waitUntil(player) { player.state.sound?.output == SoundOutput.DECODED }

        assertFalse(player.state.speedLosesSurround)
        assertNull(player.state.failure)
    }

    private fun play() {
        player.load(Media(film()))
        waitUntil(player) { player.state.sound?.output == SoundOutput.PASSED_THROUGH && !player.state.switchingTrack }
    }

    private fun film(): String {
        val file = folder.newFile("surround.mkv")
        javaClass.getResourceAsStream("/surround.mkv")!!.use { input -> file.outputStream().use(input::copyTo) }
        return Uri.fromFile(file).toString()
    }

    @Suppress("DEPRECATION")
    private fun plugReceiver(on: Boolean) {
        val plug = Intent(AudioManager.ACTION_HDMI_AUDIO_PLUG)
            .putExtra(AudioManager.EXTRA_AUDIO_PLUG_STATE, if (on) 1 else 0)
            .putExtra(AudioManager.EXTRA_ENCODINGS, intArrayOf(AudioFormat.ENCODING_AC3))
            .putExtra(AudioManager.EXTRA_MAX_CHANNEL_COUNT, 8)
        context.sendStickyBroadcast(plug)
    }

    // A decoder that turns each AC-3 frame into the same length of silence, or one that cannot start.
    private fun addAc3Decoder(starts: Boolean = true) {
        val format = MediaFormat.createAudioFormat(MimeTypes.AUDIO_AC3, 48_000, 6)
        val capabilities = MediaCodecInfoBuilder.CodecCapabilitiesBuilder.newBuilder().setMediaFormat(format).build()
        ShadowMediaCodecList.addCodec(MediaCodecInfoBuilder.newBuilder().setName(AC3_DECODER).setCapabilities(capabilities).build())
        ShadowMediaCodec.addDecoder(
            AC3_DECODER,
            ShadowMediaCodec.CodecConfig(64 * 1024, DECODED_FRAME_BYTES, Silence(starts)),
        )
        MediaCodecUtil.clearDecoderInfoCache()
    }
}

private class Silence(private val starts: Boolean) : ShadowMediaCodec.CodecConfig.Codec {
    override fun onConfigured(format: MediaFormat?, surface: Surface?, crypto: MediaCrypto?, flags: Int) = check(starts)

    override fun process(input: ByteBuffer, output: ByteBuffer) {
        input.position(input.limit())
        while (output.hasRemaining()) output.put(0)
    }
}
