
package com.goldmultitrader.app

import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.floor

enum class TradeSide {
    BUY, SELL
}

data class TradePosition(
    val symbol: String,
    val side: TradeSide,
    val entryPrice: Double,
    val initialStopLoss: Double,
    val currentStopLoss: Double?,
    val currentPrice: Double,
    val tickSize: Double
)

data class ProtectionDecision(
    val newStopLoss: Double?,
    val breakEvenActivated: Boolean,
    val trailingActivated: Boolean,
    val reason: String
)

class TradeProtectionManager {

    companion object {
        private const val BREAK_EVEN_R = 1.0
        private const val TRAILING_START_R = 1.5
        private const val TRAILING_DISTANCE_R = 0.5
    }

    fun evaluate(position: TradePosition): ProtectionDecision {

        val p = position

        if (
            p.entryPrice <= 0 ||
            p.initialStopLoss <= 0 ||
            p.currentPrice <= 0 ||
            p.tickSize <= 0
        ) {
            return ProtectionDecision(
                null, false, false, "Invalid price data"
            )
        }

        val risk = abs(p.entryPrice - p.initialStopLoss)

        if (risk <= 0) {
            return ProtectionDecision(
                null, false, false, "Invalid initial risk"
            )
        }

        val validInitialSL = when (p.side) {
            TradeSide.BUY ->
                p.initialStopLoss < p.entryPrice
            TradeSide.SELL ->
                p.initialStopLoss > p.entryPrice
        }

        if (!validInitialSL) {
            return ProtectionDecision(
                null, false, false, "Invalid stop direction"
            )
        }

        val profit = when (p.side) {
            TradeSide.BUY ->
                p.currentPrice - p.entryPrice
            TradeSide.SELL ->
                p.entryPrice - p.currentPrice
        }

        if (profit < risk * BREAK_EVEN_R) {
            return ProtectionDecision(
                null, false, false, "Waiting for 1R"
            )
        }

        var proposedSL = p.entryPrice

        val trailingActive =
            profit >= risk * TRAILING_START_R

        if (trailingActive) {

            val trailingDistance =
                risk * TRAILING_DISTANCE_R

            proposedSL = when (p.side) {
                TradeSide.BUY ->
                    maxOf(
                        p.entryPrice,
                        p.currentPrice - trailingDistance
                    )

                TradeSide.SELL ->
                    minOf(
                        p.entryPrice,
                        p.currentPrice + trailingDistance
                    )
            }
        }

        proposedSL = when (p.side) {
            TradeSide.BUY ->
                ceil(proposedSL / p.tickSize) * p.tickSize

            TradeSide.SELL ->
                floor(proposedSL / p.tickSize) * p.tickSize
        }

        val improvesStop = when (p.side) {
            TradeSide.BUY ->
                p.currentStopLoss == null ||
                proposedSL > p.currentStopLoss

            TradeSide.SELL ->
                p.currentStopLoss == null ||
                proposedSL < p.currentStopLoss
        }

        if (!improvesStop) {
            return ProtectionDecision(
                null,
                true,
                trailingActive,
                "Existing stop is already better"
            )
        }

        return ProtectionDecision(
            proposedSL,
            true,
            trailingActive,
            if (trailingActive)
                "Trailing stop improvement"
            else
                "Break even activated"
        )
    }
}
