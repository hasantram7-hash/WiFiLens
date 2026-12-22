package com.wifilens.app.domain

import kotlin.math.abs
import kotlin.math.roundToInt

enum class StabilityGrade(val label: String) {
    EXCELLENT("Excellent"),
    GOOD("Good"),
    FAIR("Fair"),
    POOR("Poor"),
    UNAVAILABLE("Unavailable")
}

data class GamingStabilityResult(
    val score: Int?,
    val grade: StabilityGrade,
    val latencyScore: Int?,
    val jitterScore: Int?,
    val packetLossScore: Int?,
    val signalScore: Int?,
    val methodology: String
)

enum class BufferbloatGrade(val label: String, val thresholdDescription: String) {
    A_PLUS("A+", "Loaded delta < 5 ms"),
    A("A", "Loaded delta 5–29 ms"),
    B("B", "Loaded delta 30–59 ms"),
    C("C", "Loaded delta 60–199 ms"),
    D("D", "Loaded delta 200–399 ms"),
    F("F", "Loaded delta ≥ 400 ms")
}

data class DnsBenchmarkResult(
    val providerName: String,
    val resolverIp: String,
    val avgMs: Double?,
    val minMs: Long?,
    val maxMs: Long?,
    val jitterMs: Double?,
    val successRatePercent: Int,
    val samples: Int
)

data class SmartRecommendation(
    val title: String,
    val detail: String,
    val reason: String,
    val severity: RecommendationSeverity
)

enum class RecommendationSeverity {
    GOOD,
    INFO,
    WARNING
}

object GamingMetrics {

    const val SCORING_METHODOLOGY =
        "Weighted average of measured components: Latency (35%), Jitter (25%), Packet Loss (25%), and RSSI Signal Stability (15%). Missing components are excluded and weights re-normalized. Not an official game publisher rating."

    /**
     * Computes a transparent Gaming Stability Score from real measurements only.
     * Returns Unavailable when no valid measurements exist.
     */
    fun calculateStabilityScore(
        latencyMs: Double?,
        jitterMs: Double?,
        packetLossPercent: Double?,
        signalStabilityPercent: Int?
    ): GamingStabilityResult {
        val latScore = latencyMs?.let { ms ->
            when {
                ms <= 20 -> 100
                ms >= 180 -> 10
                else -> (100 - ((ms - 20) * (90.0 / 160.0))).roundToInt()
            }.coerceIn(0, 100)
        }
        val jitScore = jitterMs?.let { ms ->
            when {
                ms <= 3 -> 100
                ms >= 50 -> 10
                else -> (100 - ((ms - 3) * (90.0 / 47.0))).roundToInt()
            }.coerceIn(0, 100)
        }
        val lossScore = packetLossPercent?.let { pct ->
            when {
                pct <= 0.0 -> 100
                pct >= 10.0 -> 0
                else -> (100 - (pct * 10.0)).roundToInt()
            }.coerceIn(0, 100)
        }
        val sigScore = signalStabilityPercent?.coerceIn(0, 100)

        var totalWeight = 0.0
        var weightedSum = 0.0
        if (latScore != null) { weightedSum += latScore * 0.35; totalWeight += 0.35 }
        if (jitScore != null) { weightedSum += jitScore * 0.25; totalWeight += 0.25 }
        if (lossScore != null) { weightedSum += lossScore * 0.25; totalWeight += 0.25 }
        if (sigScore != null) { weightedSum += sigScore * 0.15; totalWeight += 0.15 }

        if (totalWeight == 0.0) {
            return GamingStabilityResult(
                score = null,
                grade = StabilityGrade.UNAVAILABLE,
                latencyScore = null,
                jitterScore = null,
                packetLossScore = null,
                signalScore = null,
                methodology = SCORING_METHODOLOGY
            )
        }

        val finalScore = (weightedSum / totalWeight).roundToInt().coerceIn(0, 100)
        val grade = when {
            finalScore >= 85 -> StabilityGrade.EXCELLENT
            finalScore >= 68 -> StabilityGrade.GOOD
            finalScore >= 45 -> StabilityGrade.FAIR
            else -> StabilityGrade.POOR
        }

        return GamingStabilityResult(
            score = finalScore,
            grade = grade,
            latencyScore = latScore,
            jitterScore = jitScore,
            packetLossScore = lossScore,
            signalScore = sigScore,
            methodology = SCORING_METHODOLOGY
        )
    }

    fun calculateJitterMs(samplesMs: List<Long>): Double? {
        if (samplesMs.size < 2) return null
        var diffSum = 0.0
        for (i in 1 until samplesMs.size) {
            diffSum += abs(samplesMs[i] - samplesMs[i - 1])
        }
        return diffSum / (samplesMs.size - 1)
    }

    fun gradeBufferbloat(deltaMs: Long): BufferbloatGrade = when {
        deltaMs < 5 -> BufferbloatGrade.A_PLUS
        deltaMs < 30 -> BufferbloatGrade.A
        deltaMs < 60 -> BufferbloatGrade.B
        deltaMs < 200 -> BufferbloatGrade.C
        deltaMs < 400 -> BufferbloatGrade.D
        else -> BufferbloatGrade.F
    }

    fun buildDnsSummary(
        providerName: String,
        resolverIp: String,
        timingsMs: List<Long>,
        totalAttempts: Int
    ): DnsBenchmarkResult {
        val successRate = if (totalAttempts <= 0) 0 else ((timingsMs.size * 100.0) / totalAttempts).roundToInt()
        return DnsBenchmarkResult(
            providerName = providerName,
            resolverIp = resolverIp,
            avgMs = if (timingsMs.isNotEmpty()) timingsMs.average() else null,
            minMs = timingsMs.minOrNull(),
            maxMs = timingsMs.maxOrNull(),
            jitterMs = calculateJitterMs(timingsMs),
            successRatePercent = successRate.coerceIn(0, 100),
            samples = totalAttempts
        )
    }
}
