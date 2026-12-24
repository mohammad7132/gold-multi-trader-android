
package com.goldmultitrader.app

import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

data class Candle(
    val time: Long,
    val open: Double,
    val high: Double,
    val low: Double,
    val close: Double
)

enum class TradeSignal {
    BUY, SELL, WAIT
}

data class MarketAnalysis(
    val signal: TradeSignal,
    val confidence: Int,
    val ema9: Double,
    val ema21: Double,
    val ema50: Double,
    val rsi: Double,
    val atr: Double,
    val stopLoss: Double,
    val takeProfit: Double,
    val reasons: List<String>
)

object MarketAnalyzer {

    fun analyze(candles: List<Candle>): MarketAnalysis? {

        if (candles.size < 60) return null

        // فقط کندل‌های بسته‌شده باید ارسال شوند
        val closes = candles.map { it.close }

        val e9 = ema(closes, 9)
        val e21 = ema(closes, 21)
        val e50 = ema(closes, 50)

        val rsiValue = calculateRSI(candles, 14)
        val atrValue = calculateATR(candles, 14)

        if (atrValue <= 0.0) return null

        val last = candles.last()
        val previous = candles.subList(
            candles.size - 21,
            candles.size - 1
        )

        val previousHigh = previous.maxOf { it.high }
        val previousLow = previous.minOf { it.low }

        val bullishTrend =
            e9 > e21 && e21 > e50

        val bearishTrend =
            e9 < e21 && e21 < e50

        val bullishBreakout =
            last.close > previousHigh

        val bearishBreakout =
            last.close < previousLow

        var buyScore = 0
        var sellScore = 0

        val buyReasons = mutableListOf<String>()
        val sellReasons = mutableListOf<String>()

        // بررسی روند
        if (bullishTrend) {
            buyScore += 35
            buyReasons.add("روند صعودی EMA")
        }

        if (bearishTrend) {
            sellScore += 35
            sellReasons.add("روند نزولی EMA")
        }

        // بررسی RSI
        if (rsiValue in 52.0..70.0) {
            buyScore += 20
            buyReasons.add("قدرت مناسب خریداران")
        }

        if (rsiValue in 30.0..48.0) {
            sellScore += 20
            sellReasons.add("قدرت مناسب فروشندگان")
        }

        // موقعیت قیمت
        if (last.close > e21) {
            buyScore += 15
            buyReasons.add("قیمت بالای EMA21")
        }

        if (last.close < e21) {
            sellScore += 15
            sellReasons.add("قیمت زیر EMA21")
        }

        // شکست ساختار
        if (bullishBreakout) {
            buyScore += 30
            buyReasons.add("شکست سقف ۲۰ کندل")
        }

        if (bearishBreakout) {
            sellScore += 30
            sellReasons.add("شکست کف ۲۰ کندل")
        }

        val signal: TradeSignal
        val confidence: Int
        val reasons: List<String>

        when {
            buyScore >= 70 && buyScore > sellScore -> {
                signal = TradeSignal.BUY
                confidence = buyScore
                reasons = buyReasons
            }

            sellScore >= 70 && sellScore > buyScore -> {
                signal = TradeSignal.SELL
                confidence = sellScore
                reasons = sellReasons
            }

            else -> {
                signal = TradeSignal.WAIT
                confidence = max(buyScore, sellScore)
                reasons = listOf("شرایط ورود کامل نیست")
            }
        }

        val stopLoss: Double
        val takeProfit: Double

        when (signal) {
            TradeSignal.BUY -> {
                stopLoss = last.close - atrValue * 1.5
                takeProfit = last.close + atrValue * 3.0
            }

            TradeSignal.SELL -> {
                stopLoss = last.close + atrValue * 1.5
                takeProfit = last.close - atrValue * 3.0
            }

            TradeSignal.WAIT -> {
                stopLoss = 0.0
                takeProfit = 0.0
            }
        }

        return MarketAnalysis(
            signal = signal,
            confidence = confidence,
            ema9 = e9,
            ema21 = e21,
            ema50 = e50,
            rsi = rsiValue,
            atr = atrValue,
            stopLoss = stopLoss,
            takeProfit = takeProfit,
            reasons = reasons
        )
    }

    private fun ema(
        values: List<Double>,
        period: Int
    ): Double {
        val multiplier = 2.0 / (period + 1)
        var result = values.take(period).average()

        for (i in period until values.size) {
            result = (values[i] - result) *
                    multiplier + result
        }

        return result
    }

    private fun calculateRSI(
        candles: List<Candle>,
        period: Int
    ): Double {
        val changes = candles
            .takeLast(period + 1)
            .zipWithNext { a, b -> b.close - a.close }

        val gains = changes.filter { it > 0 }
        val losses = changes.filter { it < 0 }

        val averageGain =
            gains.sum() / period

        val averageLoss =
            abs(losses.sum()) / period

        if (averageLoss == 0.0) return 100.0

        val rs = averageGain / averageLoss

        return 100.0 - (100.0 / (1.0 + rs))
    }

    private fun calculateATR(
        candles: List<Candle>,
        period: Int
    ): Double {
        val recent = candles.takeLast(period + 1)

        val ranges = recent.zipWithNext { previous, current ->
            max(
                current.high - current.low,
                max(
                    abs(current.high - previous.close),
                    abs(current.low - previous.close)
                )
            )
        }

        return ranges.average()
    }
}
