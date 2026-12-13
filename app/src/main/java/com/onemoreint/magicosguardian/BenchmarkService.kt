package com.onemoreint.magicosguardian

import android.app.*
import android.content.Intent
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import android.os.SystemClock
import androidx.core.app.NotificationCompat
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

/** A bounded sampling test: expected ticks vs actual ticks during a foreground service run. */
class BenchmarkService : Service() {
    private val worker = Executors.newSingleThreadScheduledExecutor()
    private var wakeLock: PowerManager.WakeLock? = null
    private var start = 0L
    private var samples = 0
    private val interval = 5_000L
    private val duration = 60_000L

    override fun onCreate() {
        super.onCreate()
        val channel = NotificationChannel(CHANNEL, "Guardian diagnostics", NotificationManager.IMPORTANCE_LOW)
        getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == STOP) { finish(); return START_NOT_STICKY }
        if (start != 0L) return START_NOT_STICKY
        start = SystemClock.elapsedRealtime()
        startForeground(42, notice("Measuring background reliability"))
        val pm = getSystemService(POWER_SERVICE) as PowerManager
        wakeLock = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "MagicOSGuardian:Benchmark")
        wakeLock?.acquire(65_000L)
        worker.scheduleAtFixedRate({
            val elapsed = SystemClock.elapsedRealtime() - start
            if (elapsed <= duration) samples++
            if (elapsed >= duration) finish()
        }, 0, interval, TimeUnit.MILLISECONDS)
        return START_NOT_STICKY
    }

    private fun finish() {
        if (start == 0L) return
        val elapsed = SystemClock.elapsedRealtime() - start
        val expected = (elapsed.coerceAtMost(duration) / interval).toInt() + 1
        getSharedPreferences("guardian", MODE_PRIVATE).edit()
            .putInt("actual", samples)
            .putInt("expected", expected)
            .putLong("timestamp", System.currentTimeMillis())
            .apply()
        start = 0
        wakeLock?.let { if (it.isHeld) it.release() }
        worker.shutdownNow()
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    override fun onDestroy() {
        if (start != 0L) finish()
        super.onDestroy()
    }
    override fun onBind(intent: Intent?): IBinder? = null

    private fun notice(text: String) = NotificationCompat.Builder(this, CHANNEL)
        .setSmallIcon(android.R.drawable.ic_dialog_info)
        .setContentTitle("MagicOS Guardian")
        .setContentText(text)
        .setOngoing(true)
        .build()

    companion object {
        const val STOP = "com.onemoreint.magicosguardian.STOP"
        private const val CHANNEL = "guardian_benchmark"
    }
}
