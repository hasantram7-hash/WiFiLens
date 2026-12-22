package com.wifilens.app

import com.wifilens.app.domain.BufferbloatGrade
import com.wifilens.app.domain.GamingMetrics
import com.wifilens.app.domain.StabilityGrade
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GamingMetricsTest {

    @Test
    fun stabilityScore_returnsUnavailableWhenAllMissing() {
        val res = GamingMetrics.calculateStabilityScore(null, null, null, null)
        assertNull(res.score)
        assertEquals(StabilityGrade.UNAVAILABLE, res.grade)
    }

    @Test
    fun stabilityScore_ratesExcellentForStrongCleanMetrics() {
        val res = GamingMetrics.calculateStabilityScore(
            latencyMs = 15.0,
            jitterMs = 2.0,
            packetLossPercent = 0.0,
            signalStabilityPercent = 96
        )
        assertNotNull(res.score)
        assertTrue(res.score!! >= 90)
        assertEquals(StabilityGrade.EXCELLENT, res.grade)
    }

    @Test
    fun bufferbloatGrade_matchesThresholds() {
        assertEquals(BufferbloatGrade.A_PLUS, GamingMetrics.gradeBufferbloat(3))
        assertEquals(BufferbloatGrade.A, GamingMetrics.gradeBufferbloat(18))
        assertEquals(BufferbloatGrade.B, GamingMetrics.gradeBufferbloat(45))
        assertEquals(BufferbloatGrade.C, GamingMetrics.gradeBufferbloat(120))
        assertEquals(BufferbloatGrade.D, GamingMetrics.gradeBufferbloat(280))
        assertEquals(BufferbloatGrade.F, GamingMetrics.gradeBufferbloat(450))
    }

    @Test
    fun dnsSummary_calculatesStatsAndSuccessRate() {
        val summary = GamingMetrics.buildDnsSummary("Cloudflare", "1.1.1.1", listOf(12L, 18L, 15L, 15L), 5)
        assertEquals(80, summary.successRatePercent)
        assertEquals(12L, summary.minMs)
        assertEquals(18L, summary.maxMs)
        assertEquals(15.0, summary.avgMs ?: 0.0, 0.01)
    }

    @Test
    fun jitter_requiresAtLeastTwoSamples() {
        assertNull(GamingMetrics.calculateJitterMs(emptyList()))
        assertNull(GamingMetrics.calculateJitterMs(listOf(20L)))
        assertEquals(5.0, GamingMetrics.calculateJitterMs(listOf(10L, 15L, 20L)) ?: 0.0, 0.01)
    }
}
