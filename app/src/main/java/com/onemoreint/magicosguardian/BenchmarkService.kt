package com.onemoreint.magicosguardian

import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import android.app.job.*
import android.content.Context
import android.content.ComponentName
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.os.PersistableBundle

internal fun Context.results() = getSharedPreferences("measurements", Context.MODE_PRIVATE)
internal fun Context.scheduler() = getSystemService(Context.JOB_SCHEDULER_SERVICE) as JobScheduler
internal const val JOB = 73

// All transitions run on the main looper. A stale callback cannot finish a new test.
internal object Probe : Runnable {
    private val handler = Handler(Looper.getMainLooper())
    private lateinit var prefs: android.content.SharedPreferences
    private var start = 0L
    private var slot = -1
    var active by mutableStateOf(false)
        private set

    fun begin(context: Context) {
        if (active) return
        prefs = context.applicationContext.results()
        start = SystemClock.elapsedRealtime()
        slot = -1
        active = true
        prefs.edit().putString("state", "running").putInt("count", 0).apply()
        run()
    }

    override fun run() {
        if (!active) return
        val elapsed = SystemClock.elapsedRealtime() - start
        val next = sampleSlot(elapsed)
        if (next > slot) {
            slot = next
            prefs.edit().putInt("count", prefs.getInt("count", 0) + 1).apply()
        }
        if (elapsed >= 60000) stop("done")
        else handler.postDelayed(this, 5000 - elapsed % 5000)
    }

    fun stop(state: String = "cancel") {
        if (!active) return
        active = false
        handler.removeCallbacks(this)
        prefs.edit().putString("state", state)
            .putLong("elapsed", SystemClock.elapsedRealtime() - start).apply()
    }
}

internal fun schedule(context: Context): Boolean {
    val start = SystemClock.elapsedRealtime()
    val job = JobInfo.Builder(JOB, ComponentName(context, BenchmarkService::class.java))
        .setMinimumLatency(WAIT)
        .setExtras(PersistableBundle().apply { putLong("start", start) }).build()
    if (context.scheduler().schedule(job) != JobScheduler.RESULT_SUCCESS) return false
    context.results().edit().putLong("start", start).remove("late").apply()
    return true
}

class BenchmarkService : JobService() {
    override fun onStartJob(params: JobParameters): Boolean {
        val start = params.extras.getLong("start")
        val prefs = results()
        if (prefs.getLong("start", -1) == start) {
            prefs.edit().remove("start")
                .putLong("late", delayAfterMinimum(start, SystemClock.elapsedRealtime())).apply()
        }
        return false
    }
    override fun onStopJob(params: JobParameters) = false
}
