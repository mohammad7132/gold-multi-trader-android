
package com.goldmultitrader.app

import android.app.Activity
import android.os.Bundle
import android.graphics.*
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.widget.*

class MainActivity : Activity() {

    private val black = Color.rgb(4, 4, 10)
    private val purple = Color.rgb(135, 35, 255)
    private val lightPurple = Color.rgb(210, 125, 255)
    private val deepPurple = Color.rgb(35, 0, 85)
    private val green = Color.rgb(0, 240, 65)
    private val red = Color.rgb(255, 40, 50)
    private val white = Color.WHITE

    private var autoRunning = false
    private var selectedStrength = "متعادل"
    private var selectedFrame = "M5"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = black
        window.navigationBarColor = black

        buildScreen()
    }

    private fun buildScreen() {

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(black)
            layoutDirection = View.LAYOUT_DIRECTION_RTL
        }

        val scroll = ScrollView(this).apply {
            overScrollMode = View.OVER_SCROLL_NEVER
        }

        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(13), dp(12), dp(13), dp(15))
        }

        // HEADER

        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        val logo = NeonPanel(
            22, Color.rgb(255, 190, 35)
        ).apply {
            gravity = Gravity.CENTER
            addView(text("🐂", 43f, white, true))
        }

        header.addView(logo, LinearLayout.LayoutParams(
            dp(78), dp(82)
        ))

        val heading = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(9), 0, dp(5), 0)
        }

        heading.addView(text(
            "Gold Multi Trader", 22f,
            Color.rgb(255, 210, 85), true
        ))

        heading.addView(text(
            "دستیار حرفه‌ای معاملات MT5",
            14f, white, true
        ))

        header.addView(heading,
            LinearLayout.LayoutParams(0, -2, 1f))

        val settings = neonButton("⚙", purple, 58)

        settings.setOnClickListener {
            message("تنظیمات برنامه")
        }

        header.addView(settings)

        content.addView(header)
        content.addView(space(17))

        // BALANCE

        val financial = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }

        financial.addView(infoCard(
            "موجودی حساب", "$181.00", "▣"
        ), weight())

        financial.addView(spaceHorizontal(9))

        financial.addView(infoCard(
            "سود و زیان (P/L)", "+$0.00", "▥"
        ), weight())

        content.addView(financial)
        content.addView(space(15))

        // CONNECTION AND START

        val connectionRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        val connection = TextView(this).apply {
            text = "🟢 متصل به MT5\nMetaGold-Demo  ▾"
            textSize = 14f
            gravity = Gravity.CENTER
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(white)
            background = rounded(
                Color.rgb(15, 12, 30), 18, purple, 2
            )
            setPadding(dp(5), dp(16), dp(5), dp(16))

            setOnClickListener {
                message("مدیریت حساب‌های بروکر")
            }
        }

        connectionRow.addView(connection, weight())
        connectionRow.addView(spaceHorizontal(8))

        val start = TextView(this).apply {
            text = "▶ شروع معامله خودکار"
            textSize = 15f
            gravity = Gravity.CENTER
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(white)

            background = rounded(
                Color.rgb(0, 125, 35), 19, green, 3
            )

            elevation = dp(12).toFloat()
            setPadding(dp(5), dp(21), dp(5), dp(21))

            setOnClickListener {
                autoRunning = !autoRunning

                text = if (autoRunning)
                    "■ توقف معامله خودکار"
                else
                    "▶ شروع معامله خودکار"

                message(
                    if (autoRunning)
                        "حالت خودکار فعال شد"
                    else
                        "حالت خودکار متوقف شد"
                )
            }
        }

        connectionRow.addView(start, weight())
        content.addView(connectionRow)
        content.addView(space(15))

        // TRADING STRENGTH

        val strengthRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }

        listOf("محافظه‌کار", "متعادل", "تهاجمی")
            .forEach { strength ->

                val selected = strength == selectedStrength

                val item = TextView(this).apply {
                    text = strength
                    textSize = 13f
                    gravity = Gravity.CENTER
                    typeface = Typeface.DEFAULT_BOLD
                    setTextColor(white)

                    background = rounded(
                        if (selected) deepPurple
                        else Color.rgb(15, 12, 25),
                        17,
                        if (selected) lightPurple else purple,
                        if (selected) 3 else 1
                    )

                    setPadding(dp(2), dp(17), dp(2), dp(17))

                    setOnClickListener {
                        selectedStrength = strength
                        buildScreen()
                    }
                }

                strengthRow.addView(item, weight())
                strengthRow.addView(spaceHorizontal(5))
            }

        content.addView(strengthRow)
        content.addView(space(15))

        // CHART TITLE

        val chartTitle = TextView(this).apply {
            text = "▥  نمودار قیمت XAUUSD"
            textSize = 17f
            gravity = Gravity.CENTER
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(white)
            background = rounded(deepPurple, 17, purple, 2)
            setPadding(dp(8), dp(15), dp(8), dp(15))
        }

        content.addView(chartTitle)
        content.addView(space(5))

        // TIMEFRAMES

        val frames = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            background = rounded(
                Color.rgb(15, 10, 25), 15, purple, 2
            )
            setPadding(dp(4), dp(6), dp(4), dp(6))
        }

        listOf("M5", "M15", "H1", "H4").forEach { frame ->

            val selected = frame == selectedFrame

            val item = TextView(this).apply {
                text = frame
                textSize = 15f
                gravity = Gravity.CENTER
                typeface = Typeface.DEFAULT_BOLD
                setTextColor(white)

                background = rounded(
                    if (selected) deepPurple
                    else Color.rgb(20, 17, 30),
                    11,
                    if (selected) lightPurple
                    else Color.TRANSPARENT,
                    if (selected) 2 else 0
                )

                setPadding(dp(12), dp(11), dp(12), dp(11))

                setOnClickListener {
                    selectedFrame = frame
                    buildScreen()
                }
            }

            frames.addView(item,
                LinearLayout.LayoutParams(0, -2, 1f))
        }

        content.addView(frames)
        content.addView(space(7))

        // NEON CHART FRAME

        val chartFrame = NeonPanel(22, purple).apply {
            setPadding(dp(5), dp(5), dp(5), dp(5))
            addView(CandleChart(),
                LinearLayout.LayoutParams(-1, dp(280)))
        }

        content.addView(chartFrame)
        content.addView(space(15))

        // STATISTICS

        val stats = NeonPanel(18, purple).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(dp(3), dp(14), dp(3), dp(14))
        }

        stats.addView(statItem(
            "معاملات امروز", "3", "▥"
        ), weight())

        stats.addView(statItem(
            "باخت‌ها", "0", "●"
        ), weight())

        stats.addView(statItem(
            "بردها", "3", "✓"
        ), weight())

        stats.addView(statItem(
            "سود امروز", "+$5.40", "↗"
        ), weight())

        content.addView(stats)
        content.addView(space(15))

        // ACCOUNT

        val account = TextView(this).apply {
            text = "⚙  مدیریت بروکرها و حساب‌های MT5"
            textSize = 15f
            gravity = Gravity.CENTER
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(white)
            background = rounded(
                deepPurple, 17, lightPurple, 2
            )
            setPadding(dp(8), dp(19), dp(8), dp(19))

            setOnClickListener {
                message("مدیریت حساب‌های MT5")
            }
        }

        content.addView(account)
        content.addView(space(10))

        scroll.addView(content)

        root.addView(scroll,
            LinearLayout.LayoutParams(-1, 0, 1f))

        // BOTTOM NAVIGATION

        val nav = NeonPanel(22, purple).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(dp(3), dp(9), dp(3), dp(9))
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
                typeface = Typeface.DEFAULT_BOLD
                setTextColor(
                    if (index == 0) lightPurple else white
                )

                setPadding(dp(2), dp(5), dp(2), dp(5))

                setOnClickListener {
                    when (index) {
                        0 -> buildScreen()
                        1 -> message("بخش اسکن بازار")
                        2 -> message("بخش نمودار")
                        3 -> message("بخش حساب‌ها")
                    }
                }
            }

            nav.addView(item, weight())

            if (index != 3) {
                val line = View(this).apply {
                    setBackgroundColor(purple)
                }

                nav.addView(line,
                    LinearLayout.LayoutParams(dp(1), dp(48)))
            }
        }

        root.addView(nav,
            LinearLayout.LayoutParams(-1, -2).apply {
                setMargins(dp(7), dp(5), dp(7), dp(5))
            })

        setContentView(root)
    }

    // NEON PANEL WITH GLOW

    inner class NeonPanel(
        private val radius: Int,
        private val glowColor: Int
    ) : LinearLayout(this@MainActivity) {

        private val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG)

        init {
            setWillNotDraw(false)
            setLayerType(View.LAYER_TYPE_SOFTWARE, null)
            setBackgroundColor(Color.TRANSPARENT)
        }

        override fun onDraw(canvas: Canvas) {
            super.onDraw(canvas)

            val rect = RectF(
                dp(5).toFloat(),
                dp(5).toFloat(),
                width - dp(5).toFloat(),
                height - dp(5).toFloat()
            )

            glowPaint.style = Paint.Style.STROKE
            glowPaint.strokeWidth = dp(2).toFloat()
            glowPaint.color = glowColor

            glowPaint.setShadowLayer(
                dp(10).toFloat(), 0f, 0f, glowColor
            )

            canvas.drawRoundRect(
                rect, dp(radius).toFloat(),
                dp(radius).toFloat(), glowPaint
            )

            glowPaint.clearShadowLayer()
        }
    }

    // BALANCE CARDS

    private fun infoCard(
        title: String,
        value: String,
        symbol: String
    ): NeonPanel {

        return NeonPanel(20, lightPurple).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER

            background = rounded(
                Color.rgb(55, 0, 125), 20,
                lightPurple, 2
            )

            elevation = dp(7).toFloat()
            setPadding(dp(5), dp(15), dp(5), dp(15))

            addView(text(symbol, 27f, white, true))
            addView(text(title, 14f, white, true))
            addView(text(value, 27f, white, true))
        }
    }

    private fun statItem(
        title: String,
        value: String,
        icon: String
    ): LinearLayout {

        return LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER

            addView(text(icon, 22f, lightPurple, true))
            addView(text(title, 11f, white, true))

            addView(text(
                value, 17f,
                if (value.startsWith("+")) green else white,
                true
            ))
        }
    }

    // BUTTON

    private fun neonButton(
        title: String,
        color: Int,
        size: Int
    ): TextView {

        return TextView(this).apply {
            text = title
            textSize = 29f
            gravity = Gravity.CENTER
            setTextColor(white)

            background = rounded(
                deepPurple, 50, color, 2
            )

            elevation = dp(9).toFloat()
        }
    }

    // TEXT

    private fun text(
        value: String,
        size: Float,
        color: Int,
        bold: Boolean
    ): TextView {

        return TextView(this).apply {
            text = value
            textSize = size
            gravity = Gravity.CENTER
            setTextColor(color)

            if (bold) {
                typeface = Typeface.create(
                    "sans-serif", Typeface.BOLD
                )
            }
        }
    }

    // BACKGROUND

    private fun rounded(
        color: Int,
        radius: Int,
        stroke: Int = Color.TRANSPARENT,
        strokeWidth: Int = 0
    ): GradientDrawable {

        return GradientDrawable(
            GradientDrawable.Orientation.TL_BR,
            intArrayOf(
                Color.rgb(
                    (Color.red(color) * 1.5f).toInt().coerceAtMost(255),
                    (Color.green(color) * 1.5f).toInt().coerceAtMost(255),
                    (Color.blue(color) * 1.5f).toInt().coerceAtMost(255)
                ),
                color,
                Color.rgb(
                    Color.red(color) / 2,
                    Color.green(color) / 2,
                    Color.blue(color) / 2
                )
            )
        ).apply {
            cornerRadius = dp(radius).toFloat()
            if (strokeWidth > 0) {
                setStroke(dp(strokeWidth), stroke)
            }
        }
    }

    private fun weight(): LinearLayout.LayoutParams {
        return LinearLayout.LayoutParams(0, -2, 1f)
    }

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

    private fun dp(value: Int): Int {
        return (value * resources.displayMetrics.density).toInt()
    }

    private fun message(value: String) {
        Toast.makeText(this, value, Toast.LENGTH_SHORT).show()
    }

    // CANDLE CHART

    inner class CandleChart : View(this@MainActivity) {

        private val paint = Paint(Paint.ANTI_ALIAS_FLAG)

        override fun onDraw(canvas: Canvas) {
            super.onDraw(canvas)

            val w = width.toFloat()
            val h = height.toFloat()

            canvas.drawColor(Color.rgb(3, 5, 10))

            // GRID

            paint.color = Color.rgb(38, 38, 50)
            paint.strokeWidth = 1f

            for (i in 0..5) {
                val y = i * h / 5
                canvas.drawLine(0f, y, w, y, paint)
            }

            for (i in 0..7) {
                val x = i * w / 7
                canvas.drawLine(x, 0f, x, h, paint)
            }

            // TP LINE

            paint.color = green
            paint.strokeWidth = 2f
            paint.pathEffect = DashPathEffect(
                floatArrayOf(12f, 7f), 0f
            )

            canvas.drawLine(
                0f, h * 0.13f,
                w, h * 0.13f, paint
            )

            // SL LINE

            paint.color = red

            canvas.drawLine(
                0f, h * 0.88f,
                w, h * 0.88f, paint
            )

            paint.pathEffect = null

            // DEMO CANDLES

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

                val previous = if (i == 0)
                    current + 15
                else
                    candles[i - 1] * h

                val rising = current < previous

                paint.color = if (rising) green else red
                paint.strokeWidth = 2f

                canvas.drawLine(
                    x, current - 18,
                    x, current + 18, paint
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

            // CURRENT PRICE

            paint.color = lightPurple
            paint.textSize = 16f
            paint.typeface = Typeface.DEFAULT_BOLD

            canvas.drawText(
                "2845.20", w - 80,
                h * 0.52f, paint
            )

            // TP / SL

            paint.color = green
            paint.textSize = 14f

            canvas.drawText(
                "TP: 2850.00", 12f,
                h * 0.11f, paint
            )

            paint.color = red

            canvas.drawText(
                "SL: 2840.00", 12f,
                h * 0.86f, paint
            )

            // PRICE SCALE

            paint.color = white
            paint.textSize = 12f
            paint.typeface = Typeface.DEFAULT

            canvas.drawText(
                "2850.00", w - 80, h * 0.10f, paint
            )

            canvas.drawText(
                "2847.50", w - 80, h * 0.35f, paint
            )

            canvas.drawText(
                "2842.50", w - 80, h * 0.75f, paint
            )

            canvas.drawText(
                "2840.00", w - 80, h * 0.94f, paint
            )

            // TIME

            canvas.drawText(
                "20:30      20:45      21:00",
                8f, h - 8f, paint
            )
        }
    }
}
