package com.brainwallet.tools.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class Wwc3StakingCalculatorTest {

    @Test
    fun `posBlockRewardSatoshis matches mainnet halving schedule at height 802615`() {
        val reward = Wwc3StakingCalculator.posBlockRewardSatoshis(802_615L)
        // 4 halvings past 44640 (interval 175680): 6.25 * (0.5^4) = 0.390625 WW3
        assertEquals(39_062_500L, reward)
    }

    @Test
    fun `parseNativeUtxosAndSummarize classifies mature, maturing, and unconfirmed UTXOs`() {
        val now = 1_798_200_000L
        val currentHeight = 802_614L
        val raw = """
            UTXO|tx_mature|0|1000000000|800000|${now - 300_000L}|WbmU6QWrZhB5J79p6kbPZ9GowaVWHMJ8Uu
            UTXO|tx_maturing_conf|1|500000000|802000|${now - 300_000L}|WbmU6QWrZhB5J79p6kbPZ9GowaVWHMJ8Uu
            UTXO|tx_unconf|0|200000000|${Int.MAX_VALUE}|0|WbmU6QWrZhB5J79p6kbPZ9GowaVWHMJ8Uu
        """.trimIndent()

        val summary = Wwc3StakingCalculator.parseNativeUtxosAndSummarize(raw, currentHeight, now)

        assertEquals(1_000_000_000L, summary.eligibleSat)
        assertEquals(500_000_000L, summary.maturingSat)
        assertEquals(200_000_000L, summary.unconfirmedSat)
        assertEquals(1, summary.eligibleCount)
        assertEquals(2, summary.maturingCount)
        assertEquals(3, summary.utxos.size)
        assertTrue(summary.utxos[0].isEligible)
        assertFalse(summary.utxos[1].isEligible)
        assertTrue(summary.shortestRemainingSec > 0L)
    }

    @Test
    fun `buildSplitAmounts distributes remainder cleanly and rejects dust splits`() {
        val split = Wwc3StakingCalculator.buildSplitAmounts(10_000_003L, 4, 100_000L)
        assertNotNull(split)
        assertEquals(4, split!!.size)
        assertEquals(10_000_003L, split.sum())
        assertEquals(2_500_003L, split[0])
        assertEquals(2_500_000L, split[1])

        assertNull(Wwc3StakingCalculator.buildSplitAmounts(150_000L, 4, 100_000L))
    }
}
