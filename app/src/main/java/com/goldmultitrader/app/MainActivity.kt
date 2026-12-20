
package com.goldmultitrader.app

import android.app.Activity
import android.os.Bundle
import android.graphics.*
import android.graphics.drawable.*
import android.view.Gravity
import android.view.View
import android.view.Window
import android.widget.*

class MainActivity : Activity() {

    private val black = Color.rgb(4, 3, 10)
    private val purple = Color.rgb(125, 25, 245)
    private val lightPurple = Color.rgb(220, 125, 255)
    private val darkPurple = Color.rgb(35, 0, 85)
    private val green = Color.rgb(0, 235, 65)
    private val darkGreen = Color.rgb(0, 105, 35)
    private val red = Color.rgb(255, 40, 50)
    private val white = Color.WHITE
    private val gray = Color.rgb(165, 155, 180)

    private var autoRunning = false
    private var selectedStrength = "متعادل"
    private var selectedFrame = "M5"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        actionBar?.hide()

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
            setPadding(dp(13), dp(12), dp(13), dp(16))
        }

        // HEADER

        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        val logo = TextView(this).apply {
            text = "🐂"
            textSize = 43f
            gravity = Gravity.CENTER
            background = threeD(
                Color.rgb(25, 17, 8),
                Color.rgb(255, 195, 40),
                3, 24
            )
            elevation = dp(12).toFloat()
        }

        header.addView(logo,
            LinearLayout.LayoutParams(dp(82), dp(86)))

        val heading = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(8), 0, dp(5), 0)
        }

        heading.addView(txt(
            "Gold Multi Trader", 22f,
            Color.rgb(255, 215, 90), true
        ))

        heading.addView(txt(
            "دستیار حرفه‌ای معاملات MT5",
            14f, white, true
        ))

        header.addView(heading,
            LinearLayout.LayoutParams(0, -2, 1f))

        val settings = iconButton("⚙", purple, 58)

        settings.setOnClickListener {
            message("تنظیمات برنامه")
        }

        header.addView(settings)

        content.addView(header)
        content.addView(space(18))

        // BALANCE CARDS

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

        // CONNECTION AND START BUTTON

        val connectionRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        val connection = TextView(this).apply {
            text = "✓  متصل به MT5\nMetaGold-Demo  ▾"
            textSize = 14f
            gravity = Gravity.CENTER
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(white)

            background = threeD(
                Color.rgb(18, 12, 35),
                purple, 2, 19
            )

            setPadding(dp(5), dp(17), dp(5), dp(17))
            elevation = dp(7).toFloat()

            setOnClickListener {
                message("مدیریت حساب‌های بروکر")
            }
        }

        connectionRow.addView(connection, weight())
        connectionRow.addView(spaceHorizontal(8))

        val start = TextView(this).apply {

            text = if (autoRunning)
                "■  توقف معامله خودکار"
            else
                "▶  شروع معامله خودکار"

            textSize = 15f
            gravity = Gravity.CENTER
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(white)

            background = threeD(
                darkGreen, green, 3, 19
            )

            elevation = dp(13).toFloat()
            setPadding(dp(5), dp(22), dp(5), dp(22))

            setOnClickListener {
                autoRunning = !autoRunning

                text = if (autoRunning)
                    "■  توقف معامله خودکار"
                else
                    "▶  شروع معامله خودکار"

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
        content.addView(space(17))

        // STRENGTH BUTTONS WITH ICONS

        val strengthRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }

        val strengths = listOf(
            Triple("🛡", "محافظه‌کار", "محافظه‌کار"),
            Triple("⚖", "متعادل", "متعادل"),
            Triple("⚡", "تهاجمی", "تهاجمی")
        )

        strengths.forEachIndexed { index, item ->

            val selected = item.third == selectedStrength

            val button = TextView(this).apply {
                text = "${item.first}\n${item.second}"
                textSize = 13f
                gravity = Gravity.CENTER
                typeface = Typeface.DEFAULT_BOLD
                setTextColor(white)

                background = threeD(
                    if (selected) darkPurple
                    else Color.rgb(14, 10, 25),
                    if (selected) lightPurple else purple,
                    if (selected) 3 else 1,
                    17
                )

                elevation = if (selected)
                    dp(9).toFloat() else dp(3).toFloat()

                setPadding(dp(2), dp(13), dp(2), dp(13))

                setOnClickListener {
                    selectedStrength = item.third
                    buildScreen()
                }
            }

            strengthRow.addView(button, weight())

            if (index != 2) {
                strengthRow.addView(spaceHorizontal(6))
            }
        }

        content.addView(strengthRow)
        content.addView(space(17))

        // CHART HEADER WITH ICON

        val chartTitle = TextView(this).apply {
            text = "▥  نمودار قیمت XAUUSD"
            textSize = 17f
            gravity = Gravity.CENTER
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(white)

            background = threeD(
                darkPurple, purple, 2, 18
            )

            elevation = dp(8).toFloat()
            setPadding(dp(8), dp(17), dp(8), dp(17))
        }

        content.addView(chartTitle)
        content.addView(space(7))

        // TIMEFRAMES

        val frames = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER

            background = threeD(
                Color.rgb(12, 9, 22),
                purple, 2, 17
            )

            setPadding(dp(5), dp(7), dp(5), dp(7))
        }

        listOf("M5", "M15", "H1", "H4").forEach { frame ->

            val selected = frame == selectedFrame

            val button = TextView(this).apply {
                text = "▥  $frame"
                textSize = 14f
                gravity = Gravity.CENTER
                typeface = Typeface.DEFAULT_BOLD
                setTextColor(white)

                background = if (selected) {
                    threeD(
                        darkPurple, lightPurple, 2, 12
                    )
                } else {
                    rounded(
                        Color.rgb(18, 15, 30), 12
                    )
                }

                setPadding(dp(4), dp(12), dp(4), dp(12))

                setOnClickListener {
                    selectedFrame = frame
                    buildScreen()
                }
            }

            frames.addView(button,
                LinearLayout.LayoutParams(0, -2, 1f))
        }

        content.addView(frames)
        content.addView(space(8))

        // CHART

        val chartFrame = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL

            background = threeD(
                Color.rgb(3, 4, 9),
                purple, 2, 20
            )

            elevation = dp(10).toFloat()

            setPadding(dp(5), dp(5), dp(5), dp(5))
        }

        chartFrame.addView(
            CandleChart(),
            LinearLayout.LayoutParams(-1, dp(300))
        )

        content.addView(chartFrame)
        content.addView(space(16))

        // STATISTICS

        val stats = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL

            background = threeD(
                Color.rgb(20, 10, 40),
                purple, 2, 18
            )

            setPadding(dp(3), dp(14), dp(3), dp(14))
        }

        stats.addView(statItem(
            "▥", "معاملات امروز", "3"
        ), weight())

        stats.addView(statItem(
            "●", "باخت‌ها", "0"
        ), weight())

        stats.addView(statItem(
            "✓", "بردها", "3"
        ), weight())

        stats.addView(statItem(
            "↗", "سود امروز", "+$5.40"
        ), weight())

        content.addView(stats)
        content.addView(space(16))

        // ACCOUNT BUTTON

        val account = TextView(this).apply {
            text = "⚙  مدیریت بروکرها و حساب‌های MT5"
            textSize = 15f
            gravity = Gravity.CENTER
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(white)

            background = threeD(
                darkPurple, lightPurple, 2, 17
            )

            elevation = dp(8).toFloat()
            setPadding(dp(8), dp(20), dp(8), dp(20))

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

        val nav = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER

            background = threeD(
                Color.rgb(12, 7, 25),
                purple, 2, 23
            )

            elevation = dp(12).toFloat()
            setPadding(dp(3), dp(10), dp(3), dp(10))
        }

        val tabs = listOf(
            Triple("⌂", "خانه", 0),
            Triple("▦", "اسکن", 1),
            Triple("▥", "نمودار", 2),
            Triple("●", "حساب", 3)
        )

        tabs.forEachIndexed { index, tab ->

            val item = TextView(this).apply {
                text = "${tab.first}\n${tab.second}"
                textSize = 17f
                gravity = Gravity.CENTER
                typeface = Typeface.DEFAULT_BOLD

                setTextColor(
                    if (index == 0) lightPurple else white
                )

                setPadding(dp(2), dp(5), dp(2), dp(5))

                setOnClickListener {
                    when (tab.third) {
                        0 -> buildScreen()
                        1 -> message("بخش اسکن بازار")
                        2 -> message("بخش نمودار")
                        3 -> message("بخش حساب‌ها")
                    }
                }
            }

            nav.addView(item, weight())

            if (index != 3) {
                val divider = View(this).apply {
                    setBackgroundColor(purple)
                }

                nav.addView(
                    divider,
                    LinearLayout.LayoutParams(dp(1), dp(48))
                )
            }
        }

        root.addView(nav,
            LinearLayout.LayoutParams(-1, -2).apply {
                setMargins(dp(7), dp(5), dp(7), dp(5))
            })

        setContentView(root)
    }

    // THREE DIMENSIONAL MULTI LAYER BACKGROUND

    private fun threeD(
        color: Int,
        stroke: Int,
        strokeWidth: Int,
        radius: Int
    ): LayerDrawable {

        val back = GradientDrawable().apply {
            setColor(Color.rgb(12, 5, 25))
            cornerRadius = dp(radius + 2).toFloat()
            setStroke(dp(2), stroke)
        }

        val face = GradientDrawable(
            GradientDrawable.Orientation.TL_BR,
            intArrayOf(
                lighten(color, 1.65f),
                color,
                darken(color, 0.55f)
            )
        ).apply {
            cornerRadius = dp(radius).toFloat()
            setStroke(dp(strokeWidth), stroke)
        }

        val layers = LayerDrawable(arrayOf(back, face))

        layers.setLayerInset(
            1, dp(4), dp(3), dp(4), dp(7)
        )

        return layers
    }

    private fun lighten(color: Int, factor: Float): Int {
        return Color.rgb(
            (Color.red(color) * factor).toInt().coerceAtMost(255),
            (Color.green(color) * factor).toInt().coerceAtMost(255),
            (Color.blue(color) * factor).toInt().coerceAtMost(255)
        )
    }

    private fun darken(color: Int, factor: Float): Int {
        return Color.rgb(
            (Color.red(color) * factor).toInt(),
            (Color.green(color) * factor).toInt(),
            (Color.blue(color) * factor).toInt()
        )
    }

    private fun rounded(
        color: Int,
        radius: Int,
        stroke: Int = Color.TRANSPARENT,
        width: Int = 0
    ): GradientDrawable {

        return GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(radius).toFloat()

            if (width > 0) {
                setStroke(dp(width), stroke)
            }
        }
    }

    // BALANCE CARD

    private fun infoCard(
        title: String,
        value: String,
        icon: String
    ): LinearLayout {

        return LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER

            background = threeD(
                Color.rgb(65, 0, 140),
                lightPurple, 3, 21
            )

            elevation = dp(12).toFloat()
            setPadding(dp(5), dp(16), dp(5), dp(16))

            addView(txt(icon, 28f, white, true))
            addView(txt(title, 14f, white, true))
            addView(txt(value, 27f, white, true))
        }
    }

    private fun statItem(
        icon: String,
        title: String,
        value: String
    ): LinearLayout {

        return LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER

            addView(txt(icon, 23f, lightPurple, true))
            addView(txt(title, 11f, white, true))

            addView(txt(
                value, 17f,
                if (value.startsWith("+")) green else white,
                true
            ))
        }
    }

    private fun iconButton(
        icon: String,
        color: Int,
        size: Int
    ): TextView {

        return TextView(this).apply {
            text = icon
            textSize = 29f
            gravity = Gravity.CENTER
            setTextColor(white)

            background = threeD(
                darkPurple, color, 2, 50
            )

            elevation = dp(9).toFloat()
            layoutParams = LinearLayout.LayoutParams(
                dp(size), dp(size)
            )
        }
    }

    private fun txt(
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
        Toast.makeText(
            this, value, Toast.LENGTH_SHORT
        ).show()
    }

    // CANDLESTICK CHART

    inner class CandleChart : View(this@MainActivity) {

        private val paint = Paint(Paint.ANTI_ALIAS_FLAG)

        override fun onDraw(canvas: Canvas) {
            super.onDraw(canvas)

            val w = width.toFloat()
            val h = height.toFloat()

            canvas.drawColor(Color.rgb(3, 4, 10))

            // GRID

            paint.color = Color.rgb(37, 37, 50)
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

            // TP / SL LABELS

            paint.color = green
            paint.textSize = 13f
            paint.typeface = Typeface.DEFAULT_BOLD

            canvas.drawText(
                "TP: 2850.00", 12f,
                h * 0.11f, paint
            )

            paint.color = red

            canvas.drawText(
                "SL: 2840.00", 12f,
                h * 0.86f, paint
            )

            // PRICE

            paint.color = lightPurple
            paint.textSize = 16f

            canvas.drawText(
                "2845.20",
                w - 85,
                h * 0.52f,
                paint
            )

            // SCALE

            paint.color = white
            paint.textSize = 11f
            paint.typeface = Typeface.DEFAULT

            canvas.drawText(
                "2850.00", w - 75, h * 0.10f, paint
            )

            canvas.drawText(
                "2847.50", w - 75, h * 0.35f, paint
            )

            canvas.drawText(
                "2842.50", w - 75, h * 0.75f, paint
            )

            canvas.drawText(
                "2840.00", w - 75, h * 0.94f, paint
            )

            canvas.drawText(
                "20:30      20:45      21:00",
                8f, h - 8f, paint
            )
        }
    }
}
