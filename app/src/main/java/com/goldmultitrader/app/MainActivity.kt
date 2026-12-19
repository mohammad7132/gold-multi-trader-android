
package com.goldmultitrader.app

import android.app.Activity
import android.os.Bundle
import android.graphics.*
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.widget.*

class MainActivity : Activity() {

    private val purple = Color.rgb(112, 45, 205)
    private val darkPurple = Color.rgb(76, 25, 155)
    private val green = Color.rgb(0, 190, 75)
    private val red = Color.rgb(235, 45, 45)
    private val bg = Color.rgb(247, 246, 251)
    private val black = Color.rgb(25, 20, 45)

    private var autoRunning = false
    private var selectedStrength = "متعادل"

    private lateinit var root: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = Color.WHITE
        window.navigationBarColor = Color.WHITE
        window.decorView.systemUiVisibility =
            View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR or
            View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR

        buildScreen()
    }

    private fun buildScreen() {

        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(bg)
            layoutDirection = View.LAYOUT_DIRECTION_RTL
        }

        val scroll = ScrollView(this)

        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(15), dp(12), dp(15), dp(12))
        }

        // HEADER
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        val logo = TextView(this).apply {
            text = "🐂"
            textSize = 39f
            gravity = Gravity.CENTER
            background = rounded(Color.BLACK, 20,
                Color.rgb(220, 170, 30), 3)
        }

        header.addView(logo, LinearLayout.LayoutParams(
            dp(82), dp(82)
        ))

        val heading = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(10), 0, dp(5), 0)
        }

        heading.addView(label(
            "Gold Multi Trader", 23f, darkPurple, true
        ))

        heading.addView(label(
            "دستیار حرفه‌ای معاملات MT5",
            14f, black, true
        ))

        header.addView(heading,
            LinearLayout.LayoutParams(0, -2, 1f))

        header.addView(label("⚙", 30f, purple, true))

        content.addView(header)
        content.addView(space(15))

        // BALANCE
        val financial = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }

        financial.addView(infoCard(
            "موجودی حساب", "$181.00", "▣"
        ), weightParams(1f))

        financial.addView(spaceHorizontal(8))

        financial.addView(infoCard(
            "سود و زیان (P/L)", "+$0.00", "▥"
        ), weightParams(1f))

        content.addView(financial)
        content.addView(space(15))

        // CONNECTION
        val connectionRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        val connection = TextView(this).apply {
            text = "🟢 متصل به MT5\nMetaGold-Demo  ▾"
            textSize = 14f
            setTextColor(black)
            gravity = Gravity.CENTER
            background = rounded(Color.WHITE, 18, purple, 1)
            setPadding(dp(5), dp(13), dp(5), dp(13))

            setOnClickListener {
                showMessage("مدیریت حساب‌های بروکر")
            }
        }

        connectionRow.addView(connection, weightParams(1f))
        connectionRow.addView(spaceHorizontal(8))

        // GREEN AUTO BUTTON
        val autoButton = TextView(this).apply {

            text = "▶ شروع معامله خودکار"
            textSize = 15f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            typeface = Typeface.DEFAULT_BOLD

            // Custom green background without Android button tint
            background = rounded(green, 18)

            setPadding(dp(8), dp(20), dp(8), dp(20))

            setOnClickListener {

                autoRunning = !autoRunning

                text = if (autoRunning) {
                    "■ توقف معامله خودکار"
                } else {
                    "▶ شروع معامله خودکار"
                }

                showMessage(
                    if (autoRunning)
                        "حالت خودکار فعال شد"
                    else
                        "حالت خودکار متوقف شد"
                )
            }
        }

        connectionRow.addView(autoButton, weightParams(1f))

        content.addView(connectionRow)
        content.addView(space(15))

        // TRADING STRENGTH
        val strengthRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }

        listOf(
            "محافظه‌کار",
            "متعادل",
            "تهاجمی"
        ).forEach { strength ->

            val selected = strength == selectedStrength

            val item = TextView(this).apply {
                text = strength
                textSize = 13f
                gravity = Gravity.CENTER
                typeface = Typeface.DEFAULT_BOLD

                setTextColor(
                    if (selected) Color.WHITE else darkPurple
                )

                background = rounded(
                    if (selected) purple
                    else Color.rgb(235, 228, 250),
                    15
                )

                setPadding(dp(3), dp(16), dp(3), dp(16))

                setOnClickListener {
                    selectedStrength = strength
                    buildScreen()
                }
            }

            strengthRow.addView(item, weightParams(1f))
            strengthRow.addView(spaceHorizontal(5))
        }

        content.addView(strengthRow)
        content.addView(space(15))

        // CHART TITLE
        val chartHeader = TextView(this).apply {
            text = "▥  نمودار قیمت XAUUSD"
            textSize = 16f
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            background = rounded(purple, 16)
            setPadding(dp(10), dp(14), dp(10), dp(14))
        }

        content.addView(chartHeader)

        // TIMEFRAMES
        val timeframes = TextView(this).apply {
            text = "     M5        M15        H1        H4"
            textSize = 15f
            gravity = Gravity.CENTER
            setTextColor(darkPurple)
            background = rounded(Color.WHITE, 12, purple, 1)
            setPadding(dp(5), dp(12), dp(5), dp(12))
        }

        content.addView(timeframes)

        // CANDLE CHART
        val chart = CandleChart(this)

        content.addView(chart, LinearLayout.LayoutParams(
            -1, dp(280)
        ))

        content.addView(space(12))

        // STATISTICS
        val stats = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            background = rounded(Color.WHITE, 17, purple, 1)
            setPadding(dp(4), dp(12), dp(4), dp(12))
        }

        stats.addView(statItem(
            "معاملات امروز", "3", "▥"
        ), weightParams(1f))

        stats.addView(statItem(
            "باخت‌ها", "0", "🏆"
        ), weightParams(1f))

        stats.addView(statItem(
            "بردها", "3", "✓"
        ), weightParams(1f))

        stats.addView(statItem(
            "سود امروز", "+$5.40", "↗"
        ), weightParams(1f))

        content.addView(stats)
        content.addView(space(15))

        // ACCOUNT MANAGEMENT
        val accountButton = TextView(this).apply {
            text = "⚙  مدیریت بروکرها و حساب‌های MT5"
            textSize = 15f
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            background = rounded(purple, 15)
            setPadding(dp(8), dp(17), dp(8), dp(17))

            setOnClickListener {
                showMessage("مدیریت حساب‌های MT5")
            }
        }

        content.addView(accountButton)
        content.addView(space(15))

        scroll.addView(content)

        root.addView(scroll, LinearLayout.LayoutParams(
            -1, 0, 1f
        ))

        // BOTTOM NAVIGATION
        val nav = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setBackgroundColor(Color.WHITE)
            setPadding(0, dp(10), 0, dp(10))
        }

        val tabs = listOf(
            "⌂\nخانه",
            "▦\nاسکن",
            "▥\nنمودار",
            "●\nحساب"
        )

        tabs.forEachIndexed { index, name ->

            val item = TextView(this).apply {
                text = name
                textSize = 17f
                gravity = Gravity.CENTER

                setTextColor(
                    if (index == 0) purple else black
                )

                setOnClickListener {
                    when (index) {
                        0 -> buildScreen()
                        1 -> showMessage("بخش اسکن بازار")
                        2 -> showMessage("بخش نمودار")
                        3 -> showMessage("بخش حساب‌ها")
                    }
                }
            }

            nav.addView(item, weightParams(1f))
        }

        root.addView(nav)

        setContentView(root)
    }

    // BALANCE CARDS
    private fun infoCard(
        title: String,
        value: String,
        symbol: String
    ): LinearLayout {

        return LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            background = rounded(purple, 18)
            setPadding(dp(8), dp(13), dp(8), dp(13))

            addView(label(symbol, 25f, Color.WHITE, true))
            addView(label(title, 14f, Color.WHITE, true))
            addView(label(value, 23f, Color.WHITE, true))
        }
    }

    // STATISTICS CARDS
    private fun statItem(
        title: String,
        value: String,
        icon: String
    ): LinearLayout {

        return LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER

            addView(label(icon, 22f, purple, true))
            addView(label(title, 11f, black, true))

            addView(label(
                value,
                18f,
                if (value.startsWith("+")) green else black,
                true
            ))
        }
    }

    // TEXT
    private fun label(
        text: String,
        size: Float,
        color: Int,
        bold: Boolean
    ): TextView {

        return TextView(this).apply {
            this.text = text
            textSize = size
            setTextColor(color)
            gravity = Gravity.CENTER

            if (bold) {
                setTypeface(null, Typeface.BOLD)
            }
        }
    }

    // SPACING
    private fun space(height: Int): View {
        return View(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                1, dp(height)
            )
        }
    }

    private fun spaceHorizontal(width: Int): View {
        return View(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                dp(width), 1
            )
        }
    }

    private fun weightParams(
        weight: Float
    ): LinearLayout.LayoutParams {
        return LinearLayout.LayoutParams(
            0, -2, weight
        )
    }

    // ROUNDED BACKGROUND
    private fun rounded(
        color: Int,
        radius: Int,
        strokeColor: Int = Color.TRANSPARENT,
        strokeWidth: Int = 0
    ): GradientDrawable {

        return GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(radius).toFloat()

            if (strokeWidth > 0) {
                setStroke(dp(strokeWidth), strokeColor)
            }
        }
    }

    private fun dp(value: Int): Int {
        return (value * resources.displayMetrics.density).toInt()
    }

    private fun showMessage(message: String) {
        Toast.makeText(
            this,
            message,
            Toast.LENGTH_SHORT
        ).show()
    }

    // CANDLESTICK CHART
    inner class CandleChart(
        context: android.content.Context
    ) : View(context) {

        private val paint = Paint(Paint.ANTI_ALIAS_FLAG)

        override fun onDraw(canvas: Canvas) {
            super.onDraw(canvas)

            val w = width.toFloat()
            val h = height.toFloat()

            canvas.drawColor(Color.WHITE)

            // GRID
            paint.color = Color.rgb(225, 225, 235)
            paint.strokeWidth = 1f

            for (i in 0..5) {
                val y = i * h / 5
                canvas.drawLine(0f, y, w, y, paint)
            }

            for (i in 0..7) {
                val x = i * w / 7
                canvas.drawLine(x, 0f, x, h, paint)
            }

            // TAKE PROFIT
            paint.color = green
            paint.strokeWidth = 2f
            paint.pathEffect = DashPathEffect(
                floatArrayOf(12f, 7f), 0f
            )

            canvas.drawLine(
                0f, h * 0.13f,
                w, h * 0.13f, paint
            )

            // STOP LOSS
            paint.color = red

            canvas.drawLine(
                0f, h * 0.88f,
                w, h * 0.88f, paint
            )

            paint.pathEffect = null

            // CANDLE DATA - DEMO
            val candles = floatArrayOf(
                .78f,.73f,.75f,.68f,.70f,.65f,.67f,
                .61f,.58f,.63f,.69f,.72f,.66f,.62f,
                .57f,.54f,.49f,.52f,.47f,.44f,.48f,
                .40f,.35f,.38f,.31f,.29f,.33f,.36f
            )

            val candleWidth = w / (candles.size * 1.6f)

            for (i in candles.indices) {

                val x = (i + 0.5f) * w / candles.size

                val current = candles[i] * h

                val previous = if (i == 0) {
                    current + 15
                } else {
                    candles[i - 1] * h
                }

                val rising = current < previous

                paint.color = if (rising) green else red
                paint.strokeWidth = 2f

                canvas.drawLine(
                    x, current - 18,
                    x, current + 18,
                    paint
                )

                val top = minOf(current, previous)
                val bottom = maxOf(current, previous)

                canvas.drawRect(
                    x - candleWidth / 2,
                    top,
                    x + candleWidth / 2,
                    maxOf(top + 5, bottom),
                    paint
                )
            }

            // PRICE
            paint.color = purple
            paint.textSize = 16f
            paint.typeface = Typeface.DEFAULT_BOLD

            canvas.drawText(
                "2845.20",
                w - 80,
                h * 0.52f,
                paint
            )

            // TP / SL LABELS
            paint.color = green
            paint.textSize = 14f

            canvas.drawText(
                "TP: 2850.00",
                12f,
                h * 0.11f,
                paint
            )

            paint.color = red

            canvas.drawText(
                "SL: 2840.00",
                12f,
                h * 0.86f,
                paint
            )

            // PRICE SCALE
            paint.color = black
            paint.textSize = 12f
            paint.typeface = Typeface.DEFAULT

            canvas.drawText(
                "2850.00", w - 80, h * 0.10f, paint
            )

            canvas.drawText(
                "2840.00", w - 80, h * 0.94f, paint
            )

            // TIME SCALE
            canvas.drawText(
                "20:30      20:45      21:00",
                8f, h - 8f, paint
            )
        }
    }
}
