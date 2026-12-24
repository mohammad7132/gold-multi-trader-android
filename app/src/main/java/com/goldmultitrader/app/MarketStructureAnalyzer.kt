
package com.goldmultitrader.app

enum class MarketStructureSignal {
    BULLISH_BOS,
    BEARISH_BOS,
    BULLISH_CHOCH,
    BEARISH_CHOCH,
    NONE
}

data class MarketStructureResult(
    val signal: MarketStructureSignal,
    val trend: String,
    val swingHigh: Double,
    val swingLow: Double,
    val description: String
)

object MarketStructureAnalyzer {

    fun analyze(
        candles: List<Candle>,
        strength: Int = 3
    ): MarketStructureResult? {

        if (strength < 1 || candles.size < strength * 2 + 5) {
            return null
        }

        val highs = mutableListOf<Double>()
        val lows = mutableListOf<Double>()

        for (i in strength until candles.size - strength) {

            val current = candles[i]

            val isSwingHigh = (i - strength..i + strength)
                .filter { it != i }
                .all { candles[it].high < current.high }

            val isSwingLow = (i - strength..i + strength)
                .filter { it != i }
                .all { candles[it].low > current.low }

            if (isSwingHigh) highs.add(current.high)
            if (isSwingLow) lows.add(current.low)
        }

        if (highs.isEmpty() || lows.isEmpty()) return null

        val swingHigh = highs.last()
        val swingLow = lows.last()
        val lastClose = candles.last().close

        val recentHighs = highs.takeLast(2)
        val recentLows = lows.takeLast(2)

        val bullishTrend =
            recentHighs.size == 2 &&
            recentLows.size == 2 &&
            recentHighs[1] > recentHighs[0] &&
            recentLows[1] > recentLows[0]

        val bearishTrend =
            recentHighs.size == 2 &&
            recentLows.size == 2 &&
            recentHighs[1] < recentHighs[0] &&
            recentLows[1] < recentLows[0]

        val trend = when {
            bullishTrend -> "BULLISH"
            bearishTrend -> "BEARISH"
            else -> "NEUTRAL"
        }

        val previousClose = candles[candles.lastIndex - 1].close

        val bullishBreak =
            previousClose <= swingHigh &&
            lastClose > swingHigh

        val bearishBreak =
            previousClose >= swingLow &&
            lastClose < swingLow

        val signal = when {
            bullishBreak && bearishTrend ->
                MarketStructureSignal.BULLISH_CHOCH

            bearishBreak && bullishTrend ->
                MarketStructureSignal.BEARISH_CHOCH

            bullishBreak ->
                MarketStructureSignal.BULLISH_BOS

            bearishBreak ->
                MarketStructureSignal.BEARISH_BOS

            else -> MarketStructureSignal.NONE
        }

        val description = when (signal) {
            MarketStructureSignal.BULLISH_BOS ->
                "شکست ساختار صعودی"

            MarketStructureSignal.BEARISH_BOS ->
                "شکست ساختار نزولی"

            MarketStructureSignal.BULLISH_CHOCH ->
                "تغییر ساختار به صعودی"

            MarketStructureSignal.BEARISH_CHOCH ->
                "تغییر ساختار به نزولی"

            MarketStructureSignal.NONE ->
                "شکست معتبر مشاهده نشد"
        }

        return MarketStructureResult(
            signal = signal,
            trend = trend,
            swingHigh = swingHigh,
            swingLow = swingLow,
            description = description
        )
    }
}
