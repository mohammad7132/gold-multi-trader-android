
package com.goldmultitrader.app

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.Canvas
import android.graphics.Paint
import android.view.Gravity
import android.view.View
import android.widget.*
import android.graphics.drawable.GradientDrawable

class MainActivity : Activity() {

    private val purple = Color.rgb(112, 62, 205)
    private val darkPurple = Color.rgb(78, 42, 155)
    private val bg = Color.rgb(247, 246, 251)
    private val white = Color.WHITE
    private val dark = Color.rgb(35, 32, 48)
    private val gray = Color.rgb(125, 121, 139)
    private val green = Color.rgb(28, 165, 112)

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = bg
        window.navigationBarColor = white
        window.decorView.systemUiVisibility =
            View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR or
            View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(bg)
        }

        val scroll = ScrollView(this)

        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutDirection = View.LAYOUT_DIRECTION_RTL
            setPadding(dp(16), dp(12), dp(16), dp(18))
        }

        // Header
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            layoutDirection = View.LAYOUT_DIRECTION_RTL
            setPadding(0, dp(8), 0, dp(18))
        }

        val logo = TextView(this).apply {
            text = "🐂"
            textSize = 32f
            gravity = Gravity.CENTER
        }

        val heading = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(10), 0, 0, 0)
        }

        heading.addView(text("گلد مولتی تریدر", 21f, dark, true))
        heading.addView(text("دستیار هوشمند معاملات MT5", 12f, gray))

        header.addView(logo)
        header.addView(heading)

        val status = TextView(this).apply {
            text = "● آزمایشی"
            textSize = 11f
            setTextColor(green)
            gravity = Gravity.CENTER
        }

        header.addView(status,
            LinearLayout.LayoutParams(0, dp(40), 1f).apply {
                gravity = Gravity.CENTER_VERTICAL
            }
        )

        content.addView(header)

        // Account summary
        content.addView(sectionTitle("خلاصه حساب"))

        val summary = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutDirection = View.LAYOUT_DIRECTION_RTL
        }

        summary.addView(
            infoCard("موجودی حساب", "$181.00", "USD"),
            LinearLayout.LayoutParams(0, dp(112), 1f).apply {
                marginEnd = dp(6)
            }
        )

        summary.addView(
            infoCard("سود و زیان امروز", "$0.00", "هنوز معامله‌ای ثبت نشده"),
            LinearLayout.LayoutParams(0, dp(112), 1f).apply {
                marginStart = dp(6)
            }
        )

        content.addView(summary)

        // Connection
        content.addView(sectionTitle("وضعیت اتصال"))

        content.addView(
            infoCard(
                "اتصال به متاتریدر ۵",
                "متصل نیست",
                "برای شروع، حساب MT5 را متصل کنید"
            )
        )

        val connect = button("اتصال حساب MT5")

        connect.setOnClickListener {
            Toast.makeText(
                this,
                "اتصال واقعی MT5 هنوز راه‌اندازی نشده است",
                Toast.LENGTH_LONG
            ).show()
        }

        content.addView(connect)

        // Trading mode
        content.addView(sectionTitle("حالت معامله"))

        val modes = RadioGroup(this).apply {
            orientation = RadioGroup.HORIZONTAL
            layoutDirection = View.LAYOUT_DIRECTION_RTL
            setPadding(dp(8), dp(8), dp(8), dp(8))
            background = rounded(white, 16)
        }

        val signal = RadioButton(this).apply {
            id = 101
            text = "سیگنال"
            textSize = 13f
            setTextColor(dark)
        }

        val auto = RadioButton(this).apply {
            id = 102
            text = "معامله خودکار"
            textSize = 13f
            setTextColor(dark)
        }

        modes.addView(signal)
        modes.addView(auto)
        modes.check(101)

        content.addView(modes)

        // Trading strength
        content.addView(sectionTitle("قدرت معاملات"))

        val strength = RadioGroup(this).apply {
            orientation = RadioGroup.HORIZONTAL
            layoutDirection = View.LAYOUT_DIRECTION_RTL
            setPadding(dp(8), dp(8), dp(8), dp(8))
            background = rounded(white, 16)
        }

        listOf("محافظه‌کار", "متعادل", "تهاجمی")
            .forEachIndexed { index, name ->

                val radio = RadioButton(this).apply {
                    id = 200 + index
                    text = name
                    textSize = 11f
                    setTextColor(dark)
                }

                strength.addView(radio)
            }

        strength.check(201)
        content.addView(strength)

        // Chart
        content.addView(sectionTitle("نمودار بازار"))

        val chartCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = rounded(white, 18)
            setPadding(dp(12), dp(14), dp(12), dp(14))
        }

        chartCard.addView(
            text("XAUUSD  |  طلا / دلار", 15f, dark, true)
        )

        chartCard.addView(
            text("نمودار آزمایشی | آماده اتصال به MT5", 11f, gray)
        )

        val chart = CandleChart(this)

        chartCard.addView(
            chart,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(230)
            )
        )

        val timeframes = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            layoutDirection = View.LAYOUT_DIRECTION_LTR
            setPadding(0, dp(12), 0, 0)
        }

        val timeframeButtons = mutableListOf<TextView>()

        listOf("M1", "M5", "M15", "M30", "H1", "H4")
            .forEach { frame ->

                val item = TextView(this).apply {
                    text = frame
                    textSize = 11f
                    gravity = Gravity.CENTER
                    setPadding(dp(9), dp(9), dp(9), dp(9))
                    setTextColor(gray)
                    background = rounded(bg, 8)
                }

                item.setOnClickListener {

                    timeframeButtons.forEach {
                        it.setTextColor(gray)
                        it.background = rounded(bg, 8)
                    }

                    item.setTextColor(white)
                    item.background = rounded(purple, 8)

                    chart.setTimeframe(frame)
                }

                timeframeButtons.add(item)

                timeframes.addView(
                    item,
                    LinearLayout.LayoutParams(
                        0,
                        dp(36),
                        1f
                    ).apply {
                        marginStart = dp(2)
                        marginEnd = dp(2)
                    }
                )
            }

        chartCard.addView(timeframes)

        // Default timeframe: M5
        timeframeButtons[1].performClick()

        content.addView(chartCard)

        // Risk management
        content.addView(sectionTitle("مدیریت ریسک"))

        val risk = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = rounded(white, 18)
            setPadding(dp(14), dp(14), dp(14), dp(14))
        }

        risk.addView(text("ریسک هر معامله: ۱٪", 14f, dark, true))
        risk.addView(text("حد ضرر روزانه: ۳٪", 13f, gray))
        risk.addView(text("توقف پس از ۳ ضرر متوالی", 13f, gray))
        risk.addView(text("وضعیت معاملات: آماده تنظیم", 13f, purple))

        content.addView(risk)

        // Trade management
        content.addView(sectionTitle("مدیریت معاملات"))

        content.addView(
            infoCard(
                "وضعیت معاملات باز",
                "۰ معامله",
                "هنوز معامله‌ای انجام نشده است"
            )
        )

        content.addView(
            text("Gold Multi Trader  |  نسخه ۱.۰", 11f, gray).apply {
                gravity = Gravity.CENTER
                setPadding(0, dp(24), 0, dp(12))
            }
        )

        scroll.addView(content)

        root.addView(
            scroll,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        )

        // Bottom navigation
        val nav = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setBackgroundColor(white)
            setPadding(dp(4), dp(10), dp(4), dp(10))
        }

        listOf("خانه", "نمودار", "سیگنال", "حساب")
            .forEach { item ->

                val navText = TextView(this).apply {
                    text = item
                    textSize = 12f
                    setTextColor(purple)
                    gravity = Gravity.CENTER
                }

                nav.addView(
                    navText,
                    LinearLayout.LayoutParams(
                        0,
                        dp(38),
                        1f
                    )
                )
            }

        root.addView(nav)

        setContentView(root)
    }

    // Text helper
    private fun text(
        value: String,
        size: Float,
        color: Int,
        bold: Boolean = false
    ): TextView {

        return TextView(this).apply {
            text = value
            textSize = size
            setTextColor(color)

            if (bold) {
                typeface = Typeface.DEFAULT_BOLD
            }

            gravity = Gravity.CENTER_VERTICAL
            layoutDirection = View.LAYOUT_DIRECTION_RTL
            setPadding(0, dp(3), 0, dp(3))
        }
    }

    // Section title
    private fun sectionTitle(value: String): TextView {
        return text(value, 16f, dark, true).apply {
            setPadding(0, dp(20), 0, dp(10))
        }
    }

    // Rounded background
    private fun rounded(
        color: Int,
        radius: Int
    ): GradientDrawable {

        return GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(radius).toFloat()
        }
    }

    // Information card
    private fun infoCard(
        title: String,
        value: String,
        description: String
    ): LinearLayout {

        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = rounded(white, 16)
            setPadding(dp(14), dp(12), dp(14), dp(12))
        }

        card.addView(text(title, 12f, gray))
        card.addView(text(value, 21f, purple, true))
        card.addView(text(description, 10f, gray))

        return card
    }

    // Button
    private fun button(label: String): Button {

        return Button(this).apply {
            text = label
            setTextColor(white)
            textSize = 14f
            background = rounded(purple, 14)
            isAllCaps = false
            setPadding(dp(12), dp(6), dp(12), dp(6))
        }
    }

    // Candlestick chart
    inner class CandleChart(
        context: android.content.Context
    ) : View(context) {

        private val paint = Paint(Paint.ANTI_ALIAS_FLAG)

        private var selectedFrame = "M5"

        private val datasets = mapOf(

            "M1" to listOf(
                0.45f,0.50f,0.42f,0.55f,0.52f,
                0.60f,0.57f,0.48f,0.53f,0.62f,
                0.58f,0.68f,0.63f,0.72f,0.66f,
                0.75f,0.70f,0.78f,0.73f,0.82f
            ),

            "M5" to listOf(
                0.55f,0.52f,0.58f,0.48f,0.50f,
                0.45f,0.53f,0.57f,0.49f,0.60f,
                0.56f,0.65f,0.61f,0.58f,0.69f,
                0.73f,0.67f,0.76f,0.72f,0.80f
            ),

            "M15" to listOf(
                0.70f,0.66f,0.62f,0.68f,0.60f,
                0.57f,0.63f,0.55f,0.59f,0.65f,
                0.61f,0.70f,0.74f,0.68f,0.77f,
                0.72f,0.80f,0.76f,0.83f,0.79f
            ),

            "M30" to listOf(
                0.42f,0.48f,0.45f,0.52f,0.56f,
                0.50f,0.58f,0.54f,0.62f,0.59f,
                0.65f,0.61f,0.68f,0.72f,0.66f,
                0.75f,0.71f,0.78f,0.74f,0.82f
            ),

            "H1" to listOf(
                0.60f,0.55f,0.58f,0.50f,0.54f,
                0.48f,0.52f,0.57f,0.62f,0.58f,
                0.65f,0.61f,0.69f,0.66f,0.72f,
                0.68f,0.75f,0.71f,0.79f,0.83f
            ),

            "H4" to listOf(
                0.35f,0.40f,0.38f,0.45f,0.42f,
                0.50f,0.47f,0.54f,0.51f,0.58f,
                0.55f,0.62f,0.59f,0.66f,0.63f,
                0.70f,0.67f,0.74f,0.71f,0.78f
            )
        )

        fun setTimeframe(frame: String) {
            selectedFrame = frame
            invalidate()
        }

        override fun onDraw(canvas: Canvas) {
            super.onDraw(canvas)

            val w = width.toFloat()
            val h = height.toFloat()

            if (w <= 0f || h <= 0f) return

            // Background grid
            paint.color = Color.rgb(238, 235, 245)
            paint.strokeWidth = 1f

            for (i in 1..4) {
                val y = h * i / 5f
                canvas.drawLine(0f, y, w, y, paint)
            }

            val candles = datasets[selectedFrame] ?: datasets["M5"]!!
            val step = w / (candles.size + 1)

            candles.forEachIndexed { index, close ->

                val open = if (index == 0) {
                    0.48f
                } else {
                    candles[index - 1]
                }

                val x = step * (index + 1)

                val top = minOf(open, close) * h
                val bottom = maxOf(open, close) * h

                val high = (top - dp(12)).coerceAtLeast(0f)
                val low = (bottom + dp(12)).coerceAtMost(h)

                paint.color = if (close >= open) {
                    Color.rgb(28, 165, 112)
                } else {
                    Color.rgb(220, 75, 90)
                }

                paint.strokeWidth = dp(2).toFloat()

                // Candle wick
                canvas.drawLine(
                    x,
                    high,
                    x,
                    low,
                    paint
                )

                // Candle body
                val candleWidth = dp(7).toFloat()

                canvas.drawRect(
                    x - candleWidth / 2,
                    top,
                    x + candleWidth / 2,
                    maxOf(bottom, top + dp(4)),
                    paint
                )
            }
        }
    }
}
