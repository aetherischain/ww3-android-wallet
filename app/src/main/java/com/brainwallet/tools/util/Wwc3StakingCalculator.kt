package com.brainwallet.tools.util

import kotlin.math.floor
import kotlin.math.pow

data class Wwc3StakeUtxo(
    val txId: String,
    val vout: Int,
    val amountSat: Long,
    val blockHeight: Long,
    val timestampSec: Long,
    val address: String,
    val confirmations: Long,
    val ageSeconds: Long,
    val progressFraction: Float,
    val isEligible: Boolean,
    val remainingSeconds: Long
) {
    val isConfirmed: Boolean
        get() = confirmations > 0L
}

data class Wwc3StakingSummary(
    val utxos: List<Wwc3StakeUtxo> = emptyList(),
    val eligibleSat: Long = 0L,
    val maturingSat: Long = 0L,
    val unconfirmedSat: Long = 0L,
    val eligibleCount: Int = 0,
    val maturingCount: Int = 0,
    val shortestRemainingSec: Long = 0L,
    val blockRewardSat: Long = 0L
) {
    val totalUtxoSat: Long
        get() = eligibleSat + maturingSat + unconfirmedSat
}

/**
 * Pure WWC3 Proof-of-Stake math grounded in `WWC3-1.0.2/src/main.h` and `main.cpp`.
 */
object Wwc3StakingCalculator {
    const val STAKE_MIN_CONFIRMATIONS = 1440L
    const val STAKE_MIN_AGE_SECONDS = 3L * 24L * 3600L // 259,200s (72h)
    const val TARGET_SECONDS_PER_BLOCK = 180L
    const val FIRST_HALVING_HEIGHT = 44_640L
    const val HALVING_INTERVAL = 175_680.0
    const val INITIAL_REWARD_SAT = 625_000_000L // 6.25 WW3
    const val MIN_REWARD_SAT = 100_000L       // 0.001 WW3
    const val TX_UNCONFIRMED_HEIGHT = Int.MAX_VALUE.toLong()

    fun posBlockRewardSatoshis(height: Long): Long {
        if (height <= FIRST_HALVING_HEIGHT) return MIN_REWARD_SAT
        val halvings = floor((height - FIRST_HALVING_HEIGHT) / HALVING_INTERVAL)
        val subsidy = 0.5.pow(halvings) * INITIAL_REWARD_SAT.toDouble()
        return maxOf(subsidy.toLong(), MIN_REWARD_SAT)
    }

    fun parseNativeUtxosAndSummarize(
        raw: String?,
        currentHeight: Long,
        nowEpochSec: Long
    ): Wwc3StakingSummary {
        val rewardSat = posBlockRewardSatoshis(maxOf(currentHeight + 1L, 1L))
        if (raw.isNullOrBlank()) {
            return Wwc3StakingSummary(blockRewardSat = rewardSat)
        }

        val parsed = ArrayList<Wwc3StakeUtxo>()
        var eligibleSat = 0L
        var maturingSat = 0L
        var unconfirmedSat = 0L
        var eligibleCount = 0
        var maturingCount = 0
        var shortestRemaining = Long.MAX_VALUE

        for (line in raw.lineSequence()) {
            if (!line.startsWith("UTXO|")) continue
            val parts = line.split('|')
            if (parts.size < 7) continue

            val txId = parts[1].trim()
            val vout = parts[2].toIntOrNull() ?: 0
            val amountSat = parts[3].toLongOrNull() ?: 0L
            val blockHeight = parts[4].toLongOrNull() ?: 0L
            val tsSec = parts[5].toLongOrNull() ?: 0L
            val addr = parts[6].trim()
            if (amountSat <= 0L) continue

            val isConfirmed = blockHeight > 0L && blockHeight < TX_UNCONFIRMED_HEIGHT
            val confirmations = when {
                !isConfirmed -> 0L
                currentHeight >= blockHeight -> currentHeight - blockHeight + 1L
                else -> 1L
            }
            val ageSeconds = when {
                !isConfirmed || tsSec <= 0L || nowEpochSec <= tsSec -> 0L
                else -> nowEpochSec - tsSec
            }

            val confFraction = (confirmations.toFloat() / STAKE_MIN_CONFIRMATIONS.toFloat()).coerceIn(0f, 1f)
            val ageFraction = if (tsSec > 0L) {
                (ageSeconds.toFloat() / STAKE_MIN_AGE_SECONDS.toFloat()).coerceIn(0f, 1f)
            } else {
                confFraction
            }
            val progressFraction = minOf(confFraction, ageFraction)
            val isEligible = isConfirmed &&
                confirmations >= STAKE_MIN_CONFIRMATIONS &&
                (tsSec <= 0L || ageSeconds >= STAKE_MIN_AGE_SECONDS)

            val remainingByConf = if (confirmations >= STAKE_MIN_CONFIRMATIONS) {
                0L
            } else {
                (STAKE_MIN_CONFIRMATIONS - confirmations) * TARGET_SECONDS_PER_BLOCK
            }
            val remainingByAge = if (tsSec <= 0L || ageSeconds >= STAKE_MIN_AGE_SECONDS) {
                0L
            } else {
                STAKE_MIN_AGE_SECONDS - ageSeconds
            }
            val remainingSeconds = if (isEligible) 0L else maxOf(remainingByConf, remainingByAge)

            if (!isConfirmed) {
                unconfirmedSat += amountSat
                maturingCount++
                if (remainingSeconds in 1L until shortestRemaining) shortestRemaining = remainingSeconds
            } else if (isEligible) {
                eligibleSat += amountSat
                eligibleCount++
            } else {
                maturingSat += amountSat
                maturingCount++
                if (remainingSeconds in 1L until shortestRemaining) shortestRemaining = remainingSeconds
            }

            parsed.add(
                Wwc3StakeUtxo(
                    txId = txId,
                    vout = vout,
                    amountSat = amountSat,
                    blockHeight = blockHeight,
                    timestampSec = tsSec,
                    address = addr,
                    confirmations = confirmations,
                    ageSeconds = ageSeconds,
                    progressFraction = progressFraction,
                    isEligible = isEligible,
                    remainingSeconds = remainingSeconds
                )
            )
        }

        val sorted = parsed.sortedWith(
            compareByDescending<Wwc3StakeUtxo> { it.isEligible }
                .thenByDescending { it.amountSat }
        )

        return Wwc3StakingSummary(
            utxos = sorted,
            eligibleSat = eligibleSat,
            maturingSat = maturingSat,
            unconfirmedSat = unconfirmedSat,
            eligibleCount = eligibleCount,
            maturingCount = maturingCount,
            shortestRemainingSec = if (shortestRemaining == Long.MAX_VALUE) 0L else shortestRemaining,
            blockRewardSat = rewardSat
        )
    }

    fun buildSplitAmounts(
        totalSat: Long,
        splitCount: Int,
        minOutputSat: Long
    ): LongArray? {
        if (splitCount !in 1..32 || totalSat <= 0L) return null
        val effectiveMin = maxOf(minOutputSat, 100_000L)
        val perOutput = totalSat / splitCount.toLong()
        if (perOutput < effectiveMin) return null
        val remainder = totalSat - perOutput * splitCount.toLong()
        return LongArray(splitCount) { idx ->
            if (idx == 0) perOutput + remainder else perOutput
        }
    }

    fun formatDurationCompact(seconds: Long): String {
        if (seconds <= 0L) return "Gata"
        val hours = seconds / 3600L
        val mins = (seconds % 3600L) / 60L
        val days = hours / 24L
        val remHours = hours % 24L
        return when {
            days > 0L -> "${days}z ${remHours}h"
            hours > 0L -> "${hours}h ${mins}m"
            else -> "${maxOf(mins, 1L)}m"
        }
    }
}
