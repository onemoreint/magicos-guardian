package com.onemoreint.magicosguardian

import org.junit.Assert.assertEquals
import org.junit.Test

class TimingTest {
    @Test fun boundaries() {
        assertEquals(listOf(-1,0,0,1,11,-1), listOf(-1L,0,4999,5000,59999,60000).map(::sampleSlot))
    }
    @Test fun noCatchUp() {
        assertEquals(3, listOf(0L,5000,26000,26001,60001).map(::sampleSlot).filter { it >= 0 }.distinct().size)
    }
    @Test fun delay() {
        assertEquals(0L, delayAfterMinimum(100,900099))
        assertEquals(500L, delayAfterMinimum(100,900600))
    }
}
