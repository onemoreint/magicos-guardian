package com.onemoreint.magicosguardian

internal const val WAIT = 900000L
internal fun sampleSlot(ms: Long) = if (ms in 0L until 60000L) (ms / 5000).toInt() else -1
internal fun delayAfterMinimum(start: Long, now: Long) = (now - start - WAIT).coerceAtLeast(0L)
