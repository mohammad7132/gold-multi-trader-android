
package com.goldmultitrader.app

import android.app.Activity
import android.os.Bundle
import android.graphics.*
import android.graphics.drawable.*
import android.view.Gravity
import android.view.View
import android.widget.*

class MainActivity : Activity() {

    private val black = Color.rgb(3, 2, 8)
    private val purple = Color.rgb(120, 0, 245)
    private val lightPurple = Color.rgb(225, 125, 255)
    private val darkPurple = Color.rgb(35, 0, 85)
    private val green = Color.rgb(0, 240, 65)
    private val red = Color.rgb(255, 35, 55)
    private val white = Color.WHITE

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
        }

        val scroll = ScrollView(this).apply {
            isFillViewport = false
            overScrollMode = View.OVER_SCROLL_NEVER
        }

        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(11), dp(12), dp(11), dp(12))
        }

        // HEADER

        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            layoutDirection = View.LAYOUT_DIRECTION_LTR
        }

        val logo = ImageView(this).apply {
            try {
                setImageResource(R.mipmap.ic_launcher)
            } catch (_: Exception) {
                setImageDrawable(null)
            }
            scaleType = ImageView.ScaleType.FIT_CENTER
            background = neon(Color.rgb(20, 12, 8), Color.rgb(255, 200, 45), 3, 25)
            setPadding(dp(3), dp(3), dp(3), dp(3))
            elevation = dp(12).toFloat()
        }

        header.addView(logo, LinearLayout.LayoutParams(dp(88), dp(94)))

        val heading = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(5), 0, dp(5), 0)
        }

        heading.addView(txt("Gold Multi Trader", 23f,
            Color.rgb(255, 220, 100), true))

        heading.addView(txt("دستیار حرفه‌ای معاملات MT5",
            14f, white, true))

        header.addView(heading,
            LinearLayout.LayoutParams(0, -2, 1f))

        val settings = iconButton("⚙", 58)
        settings.setOnClickListener {
            message("تنظیمات برنامه")
        }

        header.addView(settings)
        content.addView(header)
        content.addView(space(17))

        // BALANCE AND PROFIT

        val financial = horizontal()

        financial.addView(infoCard(
            "موجودی حساب", "$181.00", "▣"
        ), weight())

        financial.addView(spaceHorizontal(9))

        financial.addView(infoCard(
            "سود و زیان (P/L)", "+$0.00", "▥"
        ), weight())

        content.addView(financial)
        content.addView(space(14))

        // CONNECTION AND START

        val connectionRow = horizontal()

        val connection = TextView(this).apply {
            text = "✓  متصل به MT5\nMetaGold-Demo  ⌄"
            textSize = 14f
            gravity = Gravity.CENTER
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(white)
            background = neon(Color.rgb(18, 12, 35), purple, 2, 19)
            setPadding(dp(4), dp(19), dp(4), dp(19))
            elevation = dp(8).toFloat()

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
            background = neon(
                Color.rgb(0, 125, 30), green, 3, 20
            )
            elevation = dp(13).toFloat()
            setPadding(dp(4), dp(23), dp(4), dp(23))

            setOnClickListener {
                autoRunning = !autoRunning
                text = if (autoRunning)
                    "■  توقف معامله خودکار"
                else
                    "▶  شروع معامله خودکار"

                message(if (autoRunning)
                    "حالت خودکار فعال شد"
                else
                    "حالت خودکار متوقف شد")
            }
        }

        connectionRow.addView(start, weight())
        content.addView(connectionRow)
        content.addView(space(17))

        // TRADING STRENGTH

        val strengthRow = horizontal()

        val strengths = listOf(
            Triple("🛡", "محافظه‌کار", "محافظه‌کار"),
            Triple("⚖", "متعادل", "متعادل"),
            Triple("⚡", "تهاجمی", "تهاجمی")
        )

        strengths.forEachIndexed { index, item ->

            val selected = item.third == selectedStrength

            val button = TextView(this).apply {
                text = "${item.first}  ${item.second}"
                textSize = 13f
                gravity = Gravity.CENTER
                typeface = Typeface.DEFAULT_BOLD
                setTextColor(white)

                background = neon(
                    if (selected) darkPurple else Color.rgb(14, 10, 25),
                    if (selected) lightPurple else purple,
                    if (selected) 3 else 2,
                    17
                )

                elevation = dp(if (selected) 10 else 4).toFloat()
                setPadding(dp(2), dp(20), dp(2), dp(20))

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

        // CHART HEADER WITH TIMEFRAMES

        val chartHeader = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            layoutDirection = View.LAYOUT_DIRECTION_LTR

            background = neon(darkPurple, lightPurple, 2, 18)
            elevation = dp(10).toFloat()
            setPadding(dp(5), dp(6), dp(5), dp(6))
        }

        val chartTitle = TextView(this).apply {
            text = "▥  نمودار قیمت XAUUSD"
            textSize = 15f
            gravity = Gravity.CENTER
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(white)
        }

        chartHeader.addView(chartTitle,
            LinearLayout.LayoutParams(0, dp(55), 1.15f))

        val frameBox = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            background = rounded(Color.rgb(12, 9, 25), 13)
            setPadding(dp(2), dp(3), dp(2), dp(3))
        }

        listOf("M5", "M15", "H1", "H4").forEach { frame ->

            val selected = frame == selectedFrame

            val button = TextView(this).apply {
                text = frame
                textSize = 13f
                gravity = Gravity.CENTER
                typeface = Typeface.DEFAULT_BOLD
                setTextColor(white)

                background = if (selected)
                    neon(darkPurple, lightPurple, 2, 11)
                else
                    rounded(Color.rgb(20, 16, 32), 10)

                setPadding(dp(6), dp(13), dp(6), dp(13))

                setOnClickListener {
                    selectedFrame = frame
                    buildScreen()
                }
            }

            frameBox.addView(button,
                LinearLayout.LayoutParams(0, -2, 1f))
        }

        chartHeader.addView(frameBox,
            LinearLayout.LayoutParams(0, -2, 1f))

        content.addView(chartHeader)
        content.addView(space(9))

        // CHART

        val chartFrame = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = neon(Color.rgb(2, 4, 9), lightPurple, 2, 20)
            elevation = dp(12).toFloat()
            setPadding(dp(4), dp(4), dp(4), dp(4))
        }

        chartFrame.addView(
            CandleChart(),
            LinearLayout.LayoutParams(-1, dp(365))
        )

        content.addView(chartFrame)
        content.addView(space(14))

        scroll.addView(content)

        root.addView(scroll,
            LinearLayout.LayoutParams(-1, 0, 1f))

        // FIXED BOTTOM NAVIGATION

        val nav = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            layoutDirection = View.LAYOUT_DIRECTION_LTR
            background = neon(Color.rgb(12, 7, 25), lightPurple, 2, 24)
            elevation = dp(14).toFloat()
            setPadding(dp(4), dp(8), dp(4), dp(8))
        }

        val tabs = listOf(
            Triple("◆", "خانه", 0),
            Triple("▦", "اسکن", 1),
            Triple("▥", "نمودار", 2),
            Triple("●", "حساب", 3)
        )

        tabs.forEachIndexed { index, tab ->

            val item = TextView(this).apply {
                text = "${tab.first}\n${tab.second}"
                textSize = 18f
                gravity = Gravity.CENTER
                typeface = Typeface.DEFAULT_BOLD
                setTextColor(if (index == 0) lightPurple else white)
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

                nav.addView(divider,
                    LinearLayout.LayoutParams(dp(1), dp(48)))
            }
        }

        root.addView(nav,
            LinearLayout.LayoutParams(-1, -2).apply {
                setMargins(dp(8), dp(5), dp(8), dp(5))
            })

        setContentView(root)
    }

    // NEON DOUBLE FRAME

    private fun neon(
        color: Int,
        stroke: Int,
        width: Int,
        radius: Int
    ): LayerDrawable {

        val outer = GradientDrawable().apply {
            setColor(Color.rgb(8, 3, 17))
            cornerRadius = dp(radius + 3).toFloat()
            setStroke(dp(2), stroke)
        }

        val middle = GradientDrawable().apply {
            setColor(Color.rgb(15, 5, 28))
            cornerRadius = dp(radius).toFloat()
            setStroke(dp(2), lightPurple)
        }

        val face = GradientDrawable(
            GradientDrawable.Orientation.TL_BR,
            intArrayOf(
                lighten(color, 1.8f),
                color,
                darken(color, 0.55f)
            )
        ).apply {
            cornerRadius = dp(radius - 3).toFloat()
        }

        return LayerDrawable(arrayOf(outer, middle, face)).apply {
            setLayerInset(1, dp(4), dp(4), dp(4), dp(7))
            setLayerInset(2, dp(9), dp(9), dp(9), dp(12))
        }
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

    private fun rounded(color: Int, radius: Int): GradientDrawable {
        return GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(radius).toFloat()
        }
    }

    private fun infoCard(
        title: String,
        value: String,
        icon: String
    ): LinearLayout {

        return LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            background = neon(Color.rgb(65, 0, 145), lightPurple, 3, 21)
            elevation = dp(12).toFloat()
            setPadding(dp(4), dp(19), dp(4), dp(19))

            addView(txt(icon, 28f, white, true))
            addView(txt(title, 14f, white, true))
            addView(txt(value, 29f, white, true))
        }
    }

    private fun iconButton(icon: String, size: Int): TextView {
        return TextView(this).apply {
            text = icon
            textSize = 30f
            gravity = Gravity.CENTER
            setTextColor(white)
            background = neon(darkPurple, purple, 2, 50)
            elevation = dp(10).toFloat()
            layoutParams = LinearLayout.LayoutParams(dp(size), dp(size))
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
                typeface = Typeface.create("sans-serif", Typeface.BOLD)
            }
        }
    }

    private fun horizontal(): LinearLayout {
        return LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            layoutDirection = View.LAYOUT_DIRECTION_LTR
        }
    }

    private fun weight(): LinearLayout.LayoutParams {
        return LinearLayout.LayoutParams(0, -2, 1f)
    }

    private fun space(height: Int): View {
        return View(this).apply {
            layoutParams = LinearLayout.LayoutParams(1, dp(height))
        }
    }

    private fun spaceHorizontal(width: Int): View {
        return View(this).apply {
            layoutParams = LinearLayout.LayoutParams(dp(width), 1)
        }
    }

    private fun dp(value: Int): Int {
        return (value * resources.displayMetrics.density).toInt()
    }

    private fun message(value: String) {
        Toast.makeText(this, value, Toast.LENGTH_SHORT).show()
    }

    // CANDLESTICK CHART

    inner class CandleChart : View(this@MainActivity) {

        private val paint = Paint(Paint.ANTI_ALIAS_FLAG)

        private val candles = floatArrayOf(
            .78f,.73f,.75f,.68f,.70f,.65f,.67f,
            .61f,.58f,.63f,.69f,.72f,.66f,.62f,
            .57f,.54f,.49f,.52f,.47f,.44f,.48f,
            .40f,.35f,.38f,.31f,.29f,.33f,.36f,
            .30f,.27f,.32f,.25f,.22f,.28f,.34f
        )

        override fun onDraw(canvas: Canvas) {
            super.onDraw(canvas)

            val w = width.toFloat()
            val h = height.toFloat()

            canvas.drawColor(Color.rgb(2, 4, 8))

            // GRID

            paint.color = Color.rgb(36, 38, 48)
            paint.strokeWidth = 1f
            paint.style = Paint.Style.STROKE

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
            paint.pathEffect = DashPathEffect(floatArrayOf(12f, 7f), 0f)

            canvas.drawLine(0f, h * .12f, w, h * .12f, paint)

            // SL LINE

            paint.color = red
            canvas.drawLine(0f, h * .87f, w, h * .87f, paint)
            paint.pathEffect = null

            // CANDLES

            paint.style = Paint.Style.FILL

            val candleWidth = w / (candles.size * 1.65f)

            for (i in candles.indices) {

                val x = (i + .5f) * w / candles.size
                val current = candles[i] * h

                val previous = if (i == 0)
                    current + dp(14)
                else
                    candles[i - 1] * h

                val rising = current < previous

                paint.color = if (rising) green else red
                paint.strokeWidth = dp(2).toFloat()

                canvas.drawLine(
                    x, current - dp(17),
                    x, current + dp(17), paint
                )

                val top = minOf(current, previous)
                val bottom = maxOf(current, previous)

                canvas.drawRect(
                    x - candleWidth / 2,
                    top,
                    x + candleWidth / 2,
                    maxOf(top + dp(5), bottom),
                    paint
                )
            }

            // TP LABEL

            paint.color = green
            paint.textSize = dp(12).toFloat()
            paint.typeface = Typeface.DEFAULT_BOLD

            canvas.drawText("TP: 2850.00", dp(12).toFloat(),
                h * .10f, paint)

            // SL LABEL

            paint.color = red
            canvas.drawText("SL: 2840.00", dp(12).toFloat(),
                h * .85f, paint)

            // PRICE LABELS

            paint.color = white
            paint.textSize = dp(11).toFloat()
            paint.typeface = Typeface.DEFAULT

            canvas.drawText("2850.00", w - dp(65), h * .10f, paint)
            canvas.drawText("2847.50", w - dp(65), h * .35f, paint)
            canvas.drawText("2842.50", w - dp(65), h * .65f, paint)
            canvas.drawText("2840.00", w - dp(65), h * .94f, paint)

            // CURRENT PRICE

            paint.color = lightPurple
            paint.textSize = dp(14).toFloat()
            paint.typeface = Typeface.DEFAULT_BOLD

            canvas.drawText("2845.20", w - dp(72), h * .52f, paint)

            // TIME LABELS

            paint.color = white
            paint.textSize = dp(11).toFloat()

            canvas.drawText("20:30", dp(8).toFloat(), h - dp(8), paint)
            canvas.drawText("20:45", w * .28f, h - dp(8), paint)
            canvas.drawText("21:00", w * .49f, h - dp(8), paint)
            canvas.drawText("21:15", w * .68f, h - dp(8), paint)
            canvas.drawText("21:45", w * .83f, h - dp(8), paint)
        }
    }
}
