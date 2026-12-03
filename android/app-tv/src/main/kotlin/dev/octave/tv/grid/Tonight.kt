package dev.octave.tv.grid

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.setValue
import java.util.Calendar
import java.util.TimeZone

internal const val MINUTE_MILLIS = 60_000L
private const val HALF_HOUR_MINUTES = 30

// The first time offered is at least this far away.
private const val EARLIEST_MINUTES = 45
private const val TIMES_OFFERED = 5

// The time now. Tests set their own, so that the times offered are always the same.
internal object TonightClock {
    var now: () -> Long = System::currentTimeMillis
}

private fun currentMinute(): Long {
    val now = TonightClock.now()
    return now - now % MINUTE_MILLIS
}

// Five times half an hour apart, the first a whole or half hour at least 45 minutes away, in the device's time zone.
internal fun finishTimes(now: Long, zone: TimeZone = TimeZone.getDefault()): List<Long> {
    val earliest = Calendar.getInstance(zone).apply {
        timeInMillis = now
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
        add(Calendar.MINUTE, EARLIEST_MINUTES)
    }
    val pastHalfHour = earliest.get(Calendar.MINUTE) % HALF_HOUR_MINUTES
    if (pastHalfHour != 0) earliest.add(Calendar.MINUTE, HALF_HOUR_MINUTES - pastHalfHour)
    val first = earliest.timeInMillis
    return List(TIMES_OFFERED) { first + it * HALF_HOUR_MINUTES * MINUTE_MILLIS }
}

// The time to finish by, shared by Films and Shows and kept while Octave is open. The clock moves on a minute at a
// time, so that when a title ends, and what fits, stays true.
internal class Tonight(finishBy: Long? = null) {
    var now by mutableLongStateOf(currentMinute())
        private set

    // When the chosen time is, or none for any time.
    var finishBy by mutableStateOf(finishBy)

    val times: List<Long> get() = finishTimes(now)

    // A chosen time that has passed returns to any time.
    fun tick() {
        now = currentMinute()
        val chosen = finishBy ?: return
        if (chosen <= now) finishBy = null
    }

    // Whether the title would end by the chosen time if started now.
    fun fits(minutesToGo: Int): Boolean {
        val chosen = finishBy ?: return true
        return now + minutesToGo * MINUTE_MILLIS <= chosen
    }

    // When the title would end if started now.
    fun endsAt(minutesToGo: Int): Long = now + minutesToGo * MINUTE_MILLIS

    companion object {
        val Saver: Saver<Tonight, Long> = Saver(
            save = { it.finishBy ?: -1L },
            restore = { saved -> Tonight(saved.takeIf { it >= 0 }).also(Tonight::tick) },
        )
    }
}
