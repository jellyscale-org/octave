package dev.octave.player

import android.content.Context
import android.net.Uri
import android.os.Looper
import android.view.SurfaceView
import android.view.ViewGroup
import androidx.annotation.OptIn
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.Tracks
import androidx.media3.common.text.CueGroup
import androidx.media3.common.util.Log
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DataSource
import androidx.media3.datasource.FileDataSource
import androidx.media3.datasource.okhttp.OkHttpDataSource
import androidx.media3.exoplayer.DefaultLoadControl
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.ProgressiveMediaSource
import okhttp3.Authenticator
import okhttp3.CookieJar
import okhttp3.OkHttpClient

/**
 * The Media3 player. Media is read with [client]; whatever it allows, no redirect is followed, no
 * authentication challenge is answered, no cookie is sent and nothing is cached. Its interceptors are
 * kept, as they may hold the app's address rules, so they must add no credential.
 */
fun VideoPlayer(context: Context, client: OkHttpClient): VideoPlayer = Media3VideoPlayer(context.applicationContext, client)

// shortcut: one fixed buffer size, unmeasured; tune it against the low-memory TV gate on the real box.
private const val BUFFER_BYTES = 32 * 1024 * 1024

@OptIn(UnstableApi::class)
private class Media3VideoPlayer(context: Context, client: OkHttpClient) : VideoPlayer, Player.Listener {
    private val mediaClient = client.newBuilder()
        .followRedirects(false)
        .followSslRedirects(false)
        .authenticator(Authenticator.NONE)
        .proxyAuthenticator(Authenticator.NONE)
        .cookieJar(CookieJar.NO_COOKIES)
        .cache(null)
        .build()

    private val player: ExoPlayer

    private var listener: ((PlayerState) -> Unit)? = null
    private var failure: PlayerFailure? = null
    private var firstFrameShown = false
    private val subtitles = Subtitles(context)
    private var audioId: String? = null
    private var subtitleChoice: SubtitleChoice = SubtitleChoice.Automatic
    private var chapters: List<Chapter> = emptyList()

    override var state = PlayerState()
        private set

    init {
        // Media3's messages and errors can carry the media link.
        Log.setLogLevel(Log.LOG_LEVEL_OFF)
        val loadControl = DefaultLoadControl.Builder()
            .setTargetBufferBytes(BUFFER_BYTES)
            .setPrioritizeTimeOverSizeThresholds(false)
            .build()
        val movieSound = AudioAttributes.Builder()
            .setUsage(C.USAGE_MEDIA)
            .setContentType(C.AUDIO_CONTENT_TYPE_MOVIE)
            .build()
        player = ExoPlayer.Builder(context)
            .setLooper(Looper.getMainLooper())
            .setLoadControl(loadControl)
            .setAudioAttributes(movieSound, true)
            .setHandleAudioBecomingNoisy(true)
            // No playback reports to the platform's metrics service.
            .setUsePlatformDiagnostics(false)
            .build()
        player.addListener(this)
    }

    override fun setListener(listener: ((PlayerState) -> Unit)?) {
        this.listener = listener
    }

    override fun show(view: SurfaceView?) = player.setVideoSurfaceView(view)

    override fun showSubtitles(container: ViewGroup?) = subtitles.show(container)

    override fun setSubtitleLook(look: SubtitleLook) {
        subtitles.look = look
    }

    override fun selectAudio(id: String) {
        audioId = id
        applyChoices()
    }

    override fun selectSubtitles(choice: SubtitleChoice) {
        subtitleChoice = choice
        applyChoices()
    }

    override fun setSpeed(speed: Float) = player.setPlaybackSpeed(speed)

    override fun load(media: Media) {
        failure = null
        firstFrameShown = false
        audioId = media.audioId
        subtitleChoice = media.subtitles
        chapters = media.chapters
        val link = Uri.parse(media.link)
        val dataSources = dataSourcesFor(link)
        if (dataSources == null) {
            // The previous media's position and length must not outlive it.
            player.clearMediaItems()
            chapters = emptyList()
            fail(PlayerFailure.UNSUPPORTED)
            return
        }
        // Progressive only: one file, which cannot name further addresses.
        val source = ProgressiveMediaSource.Factory(dataSources)
            .setLoadErrorHandlingPolicy(FinalRefusals)
            .createMediaSource(MediaItem.fromUri(link))
        player.setMediaSource(source, media.startPositionMs)
        applyChoices()
        reportChapterStarts()
        player.playWhenReady = true
        player.prepare()
        // Media3 reports later; the previous media's end or failure must not linger until then.
        publish()
    }

    override fun play() {
        player.playWhenReady = true
    }

    override fun pause() {
        player.playWhenReady = false
    }

    override fun seekTo(positionMs: Long) = player.seekTo(positionMs)

    override fun positionMs(): Long = player.currentPosition

    override fun release() {
        listener = null
        subtitles.show(null)
        player.removeListener(this)
        player.release()
    }

    override fun onRenderedFirstFrame() {
        firstFrameShown = true
    }

    // Fail rather than play sound without picture, or picture without sound.
    override fun onTracksChanged(tracks: Tracks) {
        val undecodable = listOf(C.TRACK_TYPE_VIDEO, C.TRACK_TYPE_AUDIO)
            .any { type -> tracks.containsType(type) && !tracks.isTypeSupported(type, true) }
        if (undecodable) return fail(PlayerFailure.DECODER_UNAVAILABLE)
        // The file's tracks are known only now.
        applyChoices()
    }

    override fun onCues(cueGroup: CueGroup) = subtitles.draw(cueGroup.cues)

    override fun onPlayerError(error: PlaybackException) = fail(failureFor(error.errorCode))

    override fun onEvents(player: Player, events: Player.Events) = publish()

    private fun applyChoices() {
        player.trackSelectionParameters = player.trackSelectionParameters.choosing(player.currentTracks, audioId, subtitleChoice)
    }

    // Playing into a chapter changes nothing else, so the player has to be asked to say when it gets there.
    private fun reportChapterStarts() = chapters.forEach { chapter ->
        player.createMessage { _, _ -> publish() }
            .setPosition(chapter.startMs)
            .setLooper(Looper.getMainLooper())
            .setDeleteAfterDelivery(false)
            .send()
    }

    private fun chapterPlaying(): Int? {
        val position = player.currentPosition
        return chapters.indexOfLast { it.startMs <= position }.takeIf { it >= 0 }
    }

    private fun dataSourcesFor(link: Uri): DataSource.Factory? = when (link.scheme?.lowercase()) {
        "http", "https" -> OkHttpDataSource.Factory(mediaClient)
        "file" -> FileDataSource.Factory()
        else -> null
    }

    private fun fail(reason: PlayerFailure) {
        failure = reason
        player.playWhenReady = false
        player.stop()
        publish()
    }

    private fun publish() {
        val size = player.videoSize
        val next = PlayerState(
            phase = phase(),
            playWhenReady = player.playWhenReady,
            firstFrameShown = firstFrameShown,
            durationMs = player.duration.takeIf { it != C.TIME_UNSET },
            pictureAspectRatio = (size.width * size.pixelWidthHeightRatio / size.height).takeIf { size.width > 0 && size.height > 0 },
            failure = failure,
            suppressed = player.playbackSuppressionReason != Player.PLAYBACK_SUPPRESSION_REASON_NONE,
            audioTracks = player.currentTracks.audioTracks(),
            subtitleTracks = player.currentTracks.subtitleTracks(),
            speed = player.playbackParameters.speed,
            chapter = chapterPlaying(),
        )
        if (next == state) return
        state = next
        listener?.invoke(next)
    }

    private fun phase(): PlayerPhase {
        if (failure != null) return PlayerPhase.FAILED
        return when (player.playbackState) {
            Player.STATE_BUFFERING -> PlayerPhase.BUFFERING
            Player.STATE_READY -> PlayerPhase.READY
            Player.STATE_ENDED -> PlayerPhase.ENDED
            else -> PlayerPhase.IDLE
        }
    }
}
