package com.wizlabs.wizdipcharts.ui.mascot

import android.os.SystemClock
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.setValue
import com.wizlabs.wizdipcharts.engine.DipsyIdle

/** Any touch in the window wakes every Dipsy for another 20 s. Written by MainActivity, read through snapshotFlow only. */
object DipsyWake {
    var stamp by mutableLongStateOf(0L)
        private set
    private var last = 0L

    fun poke(now: Long = SystemClock.uptimeMillis()) {
        if (DipsyIdle.shouldPoke(last, now)) { last = now; stamp = now }
    }
}
