
package com.goldmultitrader.app

import android.app.Activity
import android.os.Bundle
import android.graphics.*
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.widget.*
import android.content.Context
import java.util.Locale

class MainActivity : Activity() {

    private val bg = Color.rgb(3, 3, 9)
    private val purple = Color.rgb(151, 38, 255)
    private val green = Color.rgb(0, 235, 82)
    private val white = Color.WHITE
    private val muted = Color.rgb(210, 196, 225)

    private lateinit var root: LinearLayout
    private lateinit var content: FrameLayout
    private lateinit var navBar: LinearLayout

    private var selectedPage = 0
    private var selectedStrength = 1
    private var selectedFrame = "M5"
    private var autoTrading = false

    // ---------------- TRADE LEVELS ----------------

    private data class TradeLevels(
        val id: Int,
        val symbol: String,
        val entry: Float,
        val tp: Float,
        val sl: Float
    )

    private val testTrades = mutableListOf(
        TradeLevels(
            id = 1,
            symbol = "XAUUSD",
            entry = 2845f,
            tp = 2855f,
            sl = 2838f
        )
    )

    private var nextTradeId = 2

    // ---------------- ACTIVITY ----------------

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = bg
        window.navigationBarColor = Color.BLACK
        window.decorView.systemUiVisibility = 0

        buildShell()
        showPage(0)
    }

    private fun buildShell() {
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(bg)
        }

        content = FrameLayout(this)

        root.addView(
            content,
            LinearLayout.LayoutParams(-1, 0, 1f)
        )

        navBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            background = panel(0xFF170827.toInt(), purple, 24)
            setPadding(dp(5), dp(5), dp(5), dp(5))
            elevation = dp(12).toFloat()
        }

        val navWrap = FrameLayout(this).apply {
            setPadding(dp(9), dp(4), dp(9), dp(9))
            addView(navBar, FrameLayout.LayoutParams(-1, dp(70)))
        }

        root.addView(
            navWrap,
            LinearLayout.LayoutParams(-1, dp(84))
        )

        setContentView(root)
        updateNav()
    }

    private fun showPage(index: Int) {
        selectedPage = index
        content.removeAllViews()

        val page = when (index) {
            0 -> homePage()
            1 -> scannerPage()
            2 -> chartPage()
            else -> accountPage()
        }

        content.addView(page, FrameLayout.LayoutParams(-1, -1))
        updateNav()
    }

    // ---------------- ICON SYSTEM ----------------

    private fun icon(name: String, color: Int, size: Int): View {
        return IconView(this, name, color).apply {
            layoutParams = LinearLayout.LayoutParams(dp(size), dp(size))
        }
    }

    private inner class IconView(
        context: Context,
        private val kind: String,
        private val tint: Int
    ) : View(context) {

        private val paint = Paint(Paint.ANTI_ALIAS_FLAG)

        override fun onDraw(canvas: Canvas) {
            super.onDraw(canvas)

            val s = minOf(width, height) / 26f
            if (s <= 0f) return

            canvas.save()
            canvas.translate(
                (width - 24f * s) / 2f,
                (height - 24f * s) / 2f
            )
            canvas.scale(s, s)

            paint.color = tint
            paint.strokeWidth = 2.2f
            paint.strokeCap = Paint.Cap.ROUND
            paint.strokeJoin = Paint.Join.ROUND
            paint.style = Paint.Style.STROKE

            fun line(x1: Float, y1: Float, x2: Float, y2: Float) {
                canvas.drawLine(x1, y1, x2, y2, paint)
            }

            fun circle(x: Float, y: Float, r: Float) {
                canvas.drawCircle(x, y, r, paint)
            }

            fun path(vararg points: Float) {
                val p = Path()
                p.moveTo(points[0], points[1])
                var i = 2
                while (i < points.size) {
                    p.lineTo(points[i], points[i + 1])
                    i += 2
                }
                canvas.drawPath(p, paint)
            }

            fun filledRect(l: Float, t: Float, r: Float, b: Float) {
                paint.style = Paint.Style.FILL
                canvas.drawRoundRect(
                    RectF(l, t, r, b), 1.2f, 1.2f, paint
                )
                paint.style = Paint.Style.STROKE
            }

            when (kind) {
                "home" -> {
                    path(3f, 11f, 12f, 3f, 21f, 11f)
                    path(5f, 10f, 5f, 21f, 19f, 21f, 19f, 10f)
                    path(10f, 21f, 10f, 14f, 14f, 14f, 14f, 21f)
                }

                "scan" -> {
                    path(3f, 9f, 3f, 3f, 9f, 3f)
                    path(15f, 3f, 21f, 3f, 21f, 9f)
                    path(21f, 15f, 21f, 21f, 15f, 21f)
                    path(9f, 21f, 3f, 21f, 3f, 15f)
                    circle(12f, 12f, 3f)
                }

                "chart" -> {
                    filledRect(3f, 13f, 7f, 21f)
                    filledRect(9f, 8f, 13f, 21f)
                    filledRect(15f, 3f, 19f, 21f)
                }

                "user" -> {
                    circle(12f, 7f, 4f)
                    path(4f, 21f, 4f, 18f, 7f, 14f,
                        17f, 14f, 20f, 18f, 20f, 21f, 4f, 21f)
                }

                "settings" -> {
                    circle(12f, 12f, 7f)
                    circle(12f, 12f, 2.5f)
                    for (i in 0..7) {
                        val a = Math.toRadians(i * 45.0)
                        line(
                            (12 + 8.5 * kotlin.math.cos(a)).toFloat(),
                            (12 + 8.5 * kotlin.math.sin(a)).toFloat(),
                            (12 + 10.5 * kotlin.math.cos(a)).toFloat(),
                            (12 + 10.5 * kotlin.math.sin(a)).toFloat()
                        )
                    }
                }

                "check" -> {
                    paint.strokeWidth = 3.2f
                    path(4f, 12f, 9f, 17f, 20f, 5f)
                }

                "play" -> {
                    paint.style = Paint.Style.FILL
                    val p = Path()
                    p.moveTo(6f, 3f)
                    p.lineTo(21f, 12f)
                    p.lineTo(6f, 21f)
                    p.close()
                    canvas.drawPath(p, paint)
                    paint.style = Paint.Style.STROKE
                }

                "stop" -> {
                    paint.style = Paint.Style.FILL
                    canvas.drawRoundRect(
                        RectF(5f, 5f, 19f, 19f), 2f, 2f, paint
                    )
                    paint.style = Paint.Style.STROKE
                }

                "shield" -> {
                    val p = Path()
                    p.moveTo(12f, 2f)
                    p.lineTo(21f, 6f)
                    p.lineTo(19f, 15f)
                    p.lineTo(12f, 22f)
                    p.lineTo(5f, 15f)
                    p.lineTo(3f, 6f)
                    p.close()
                    canvas.drawPath(p, paint)
                    path(8f, 12f, 11f, 15f, 16f, 9f)
                }

                "scale" -> {
                    line(12f, 3f, 12f, 21f)
                    line(6f, 21f, 18f, 21f)
                    line(5f, 6f, 19f, 6f)
                    line(8f, 6f, 4f, 15f)
                    line(8f, 6f, 12f, 15f)
                    line(4f, 15f, 12f, 15f)
                    line(16f, 6f, 12f, 15f)
                    line(16f, 6f, 20f, 15f)
                    line(12f, 15f, 20f, 15f)
                }

                "bolt" -> {
                    val p = Path()
                    p.moveTo(14f, 2f)
                    p.lineTo(5f, 13f)
                    p.lineTo(11f, 13f)
                    p.lineTo(9f, 22f)
                    p.lineTo(19f, 9f)
                    p.lineTo(13f, 9f)
                    p.close()
                    paint.style = Paint.Style.FILL
                    canvas.drawPath(p, paint)
                    paint.style = Paint.Style.STROKE
                }

                "candles" -> {
                    line(5f, 3f, 5f, 21f)
                    line(12f, 2f, 12f, 22f)
                    line(19f, 4f, 19f, 20f)
                    filledRect(3f, 8f, 7f, 15f)
                    filledRect(10f, 6f, 14f, 17f)
                    filledRect(17f, 10f, 21f, 16f)
                }

                "wallet" -> {
                    canvas.drawRoundRect(
                        RectF(3f, 5f, 21f, 20f), 2f, 2f, paint
                    )
                    line(3f, 9f, 21f, 9f)
                    circle(16f, 14f, 1f)
                }

                "bars" -> {
                    filledRect(3f, 15f, 7f, 21f)
                    filledRect(10f, 10f, 14f, 21f)
                    filledRect(17f, 4f, 21f, 21f)
                }
            }

            canvas.restore()
        }
    }

    // ---------------- BOTTOM NAV ----------------

    private fun updateNav() {
        if (!::navBar.isInitialized) return

        navBar.removeAllViews()

        val labels = listOf("خانه", "اسکن", "نمودار", "حساب")
        val icons = listOf("home", "scan", "chart", "user")

        labels.forEachIndexed { i, label ->

            val color = if (selectedPage == i)
                0xFFE7A7FF.toInt()
            else 0xFFCFC1DF.toInt()

            val item = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                setPadding(0, dp(3), 0, dp(2))

                background = if (selectedPage == i)
                    panel(0xFF35105C.toInt(), 0xFFD66BFF.toInt(), 18)
                else transparent()

                setOnClickListener { showPage(i) }
            }

            item.addView(icon(icons[i], color, 29))

            item.addView(TextView(this).apply {
                text = label
                textSize = 13f
                gravity = Gravity.CENTER
                setTextColor(white)
                typeface = Typeface.DEFAULT_BOLD
            })

            navBar.addView(item, LinearLayout.LayoutParams(0, -1, 1f))
        }
    }

    // ---------------- HOME PAGE ----------------

    private fun homePage(): View {
        val scroll = ScrollView(this).apply {
            isFillViewport = true
        }

        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(14), dp(12), dp(14), dp(14))
        }

        scroll.addView(page)

        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        val logo = ImageView(this).apply {
            val drawableId = resources.getIdentifier(
                "gold_logo", "drawable", packageName
            )
            val mipmapId = resources.getIdentifier(
                "ic_launcher", "mipmap", packageName
            )

            when {
                drawableId != 0 -> setImageResource(drawableId)
                mipmapId != 0 -> setImageResource(mipmapId)
                else -> setImageDrawable(makeLogoFallback())
            }

            scaleType = ImageView.ScaleType.FIT_CENTER
            adjustViewBounds = true
        }

        header.addView(logo, LinearLayout.LayoutParams(dp(94), dp(94)))

        val titleBox = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(8), 0, dp(4), 0)
        }

        titleBox.addView(TextView(this).apply {
            text = "Gold Multi Trader"
            textSize = 25f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(0xFFFFD66E.toInt())
            gravity = Gravity.CENTER
        })

        titleBox.addView(TextView(this).apply {
            text = "دستیار حرفه‌ای معاملات MT5"
            textSize = 15f
            setTextColor(white)
            gravity = Gravity.CENTER
        })

        header.addView(titleBox, LinearLayout.LayoutParams(0, -2, 1f))

        header.addView(
            icon("settings", 0xFFE9B5FF.toInt(), 31).apply {
                background = panel(0xFF220A43.toInt(), purple, 50)
                setOnClickListener { showPage(3) }
            },
            LinearLayout.LayoutParams(dp(48), dp(48))
        )

        page.addView(header, LinearLayout.LayoutParams(-1, dp(108)))

        // BALANCE

        val row1 = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }

        row1.addView(metricCard("موجودی حساب", "$181.00", false), weightParams())
        row1.addView(spaceW(8), LinearLayout.LayoutParams(dp(8), 1))
        row1.addView(metricCard("سود و زیان (P/L)", "+$0.00", true), weightParams())

        page.addView(row1, LinearLayout.LayoutParams(-1, dp(118)))
        page.addView(spaceH(10))

        // CONNECTION

        val row2 = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }

        val connection = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = panel(0xFF10101C.toInt(), 0xFF8064A8.toInt(), 20)
            setPadding(dp(7), dp(5), dp(5), dp(5))

            addView(icon("check", green, 30),
                LinearLayout.LayoutParams(dp(38), dp(38)))

            val labels = LinearLayout(this@MainActivity).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER

                addView(TextView(this@MainActivity).apply {
                    text = "اتصال به MT5"
                    textSize = 16f
                    typeface = Typeface.DEFAULT_BOLD
                    setTextColor(white)
                    gravity = Gravity.CENTER
                })

                addView(TextView(this@MainActivity).apply {
                    text = "MetaGold-Demo  ⌄"
                    textSize = 13f
                    setTextColor(muted)
                    gravity = Gravity.CENTER
                })
            }

            addView(labels, LinearLayout.LayoutParams(0, -2, 1f))
            setOnClickListener { showPage(3) }
        }

        row2.addView(connection, LinearLayout.LayoutParams(0, dp(66), 1f))
        row2.addView(spaceW(8), LinearLayout.LayoutParams(dp(8), 1))

        val start = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            background = glossy(green, 0xFF007D35.toInt(), 19)
            setPadding(dp(5), dp(3), dp(5), dp(3))

            fun refresh() {
                removeAllViews()

                addView(icon(if (autoTrading) "stop" else "play", white, 24))

                addView(TextView(this@MainActivity).apply {
                    text = if (autoTrading) "توقف معامله" else "شروع معامله خودکار"
                    textSize = 15f
                    typeface = Typeface.DEFAULT_BOLD
                    gravity = Gravity.CENTER
                    setTextColor(white)
                    setPadding(dp(5), 0, 0, 0)
                })
            }

            refresh()

            setOnClickListener {
                autoTrading = !autoTrading
                refresh()
            }
        }

        row2.addView(start, LinearLayout.LayoutParams(0, dp(66), 1f))
        page.addView(row2, LinearLayout.LayoutParams(-1, dp(66)))
        page.addView(spaceH(10))

        // STRENGTH

        val strengthRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }

        val strengths = listOf(
            "محافظه‌کار" to "shield",
            "متعادل" to "scale",
            "تهاجمی" to "bolt"
        )

        strengths.forEachIndexed { i, pair ->

            val button = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER
                setPadding(dp(3), dp(3), dp(3), dp(3))

                background = if (selectedStrength == i)
                    glossy(purple, 0xFF41009B.toInt(), 16)
                else panel(0xFF160C25.toInt(), 0xFF9C43F5.toInt(), 16)

                addView(icon(pair.second, 0xFFE4A5FF.toInt(), 23))

                addView(TextView(this@MainActivity).apply {
                    text = pair.first
                    textSize = 13f
                    typeface = Typeface.DEFAULT_BOLD
                    gravity = Gravity.CENTER
                    setTextColor(white)
                    setPadding(dp(4), 0, 0, 0)
                })

                setOnClickListener {
                    selectedStrength = i
                    showPage(0)
                }
            }

            strengthRow.addView(
                button,
                LinearLayout.LayoutParams(0, dp(46), 1f).apply {
                    if (i > 0) marginStart = dp(6)
                }
            )
        }

        page.addView(strengthRow, LinearLayout.LayoutParams(-1, dp(46)))
        page.addView(spaceH(10))

        // CHART HEADER

        val chartHeader = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = panel(0xFF180A2C.toInt(), purple, 18)
            setPadding(dp(8), dp(4), dp(6), dp(4))

            addView(icon("candles", white, 24))

            addView(TextView(this@MainActivity).apply {
                text = "نمودار قیمت XAUUSD"
                textSize = 14f
                typeface = Typeface.DEFAULT_BOLD
                setTextColor(white)
                gravity = Gravity.CENTER_VERTICAL
                setPadding(dp(5), 0, 0, 0)
            }, LinearLayout.LayoutParams(0, -1, 1f))

            listOf("M5", "M15", "H1", "H4").forEach { frame ->
                val t = TextView(this@MainActivity).apply {
                    text = frame
                    textSize = 12f
                    gravity = Gravity.CENTER
                    setTextColor(white)

                    background = if (selectedFrame == frame)
                        glossy(purple, 0xFF4700A8.toInt(), 10)
                    else panel(0xFF100B1A.toInt(), 0xFF4D3B68.toInt(), 10)

                    setPadding(dp(7), dp(6), dp(7), dp(6))

                    setOnClickListener {
                        selectedFrame = frame
                        showPage(0)
                    }
                }

                addView(t, LinearLayout.LayoutParams(-2, dp(36)).apply {
                    marginStart = dp(4)
                })
            }
        }

        page.addView(chartHeader, LinearLayout.LayoutParams(-1, dp(52)))
        page.addView(spaceH(7))

        page.addView(
            CandleChart(this),
            LinearLayout.LayoutParams(-1, dp(290))
        )

        page.addView(spaceH(10))

        page.addView(infoCard(
            "مدیریت ریسک",
            "ریسک هر معامله: ۱٪     حد ضرر روزانه: ۳٪     توقف پس از ۳ ضرر متوالی"
        ))

        page.addView(spaceH(10))

        page.addView(infoCard(
            "خطوط آزمایشی معاملات",
            "سبز: ورود Entry   •   بنفش: حد سود TP   •   قرمز: حد ضرر SL"
        ))

        return scroll
    }

    // ---------------- METRIC CARDS ----------------

    private fun metricCard(
        label: String,
        value: String,
        isProfit: Boolean
    ): View {

        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            background = glossyPanel()
            setPadding(dp(5), dp(8), dp(5), dp(8))
        }

        box.addView(TextView(this).apply {
            text = label
            textSize = 15f
            setTextColor(muted)
            gravity = Gravity.CENTER
        })

        box.addView(TextView(this).apply {
            text = value
            textSize = 29f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(if (isProfit) green else white)
            gravity = Gravity.CENTER
        })

        return box
    }

    // ---------------- SCANNER ----------------

    private fun scannerPage(): View {
        val page = basePage()

        page.addView(pageTitle("اسکن هوشمند بازار"))

        page.addView(infoCard(
            "SMART MARKET SCANNER",
            "بررسی هم‌زمان ۹ بازار معاملاتی"
        ))

        val symbols = listOf(
            "XAUUSD" to "طلا",
            "EURUSD" to "یورو دلار",
            "GBPUSD" to "پوند دلار",
            "NAS100" to "نزدک",
            "USDJPY" to "دلار ین",
            "GBPJPY" to "پوند ین",
            "AUDUSD" to "دلار استرالیا",
            "US30" to "داوجونز",
            "US500" to "اس‌اندپی ۵۰۰"
        )

        symbols.forEach { (symbol, name) ->
            page.addView(infoCard(
                "$symbol  •  $name",
                "در انتظار داده MT5"
            ))
            page.addView(spaceH(7))
        }

        return ScrollView(this).apply { addView(page) }
    }

    // ---------------- CHART PAGE ----------------

    private fun chartPage(): View {
        val page = basePage()

        page.addView(pageTitle("نمودار بازار"))

        page.addView(infoCard(
            "XAUUSD",
            "نمودار نمایشی؛ برای داده زنده باید اتصال MT5 پیاده‌سازی شود."
        ))

        page.addView(
            CandleChart(this),
            LinearLayout.LayoutParams(-1, dp(330))
        )

        page.addView(spaceH(12))

        listOf("M1", "M5", "M15", "M30", "H1", "H4")
            .chunked(3).forEach { frames ->

                val row = LinearLayout(this).apply {
                    orientation = LinearLayout.HORIZONTAL
                }

                frames.forEach { f ->
                    val v = TextView(this).apply {
                        text = f
                        gravity = Gravity.CENTER
                        textSize = 16f
                        setTextColor(white)

                        background = if (selectedFrame == f)
                            glossy(purple, 0xFF4700A8.toInt(), 14)
                        else panel(0xFF1B0B31.toInt(), purple, 14)

                        setOnClickListener {
                            selectedFrame = f
                            showPage(2)
                        }
                    }

                    row.addView(
                        v,
                        LinearLayout.LayoutParams(0, dp(46), 1f).apply {
                            marginEnd = dp(6)
                        }
                    )
                }

                page.addView(row)
                page.addView(spaceH(8))
            }

        page.addView(infoCard(
            "معاملات آزمایشی",
            "تعداد معاملات نمایشی: ${testTrades.size}"
        ))

        return ScrollView(this).apply { addView(page) }
    }

    // ---------------- ACCOUNT PAGE ----------------

    private fun accountPage(): View {
        val page = basePage()

        page.addView(pageTitle("حساب و تنظیمات بروکر"))

        page.addView(infoCard("وضعیت اتصال", "MT5 متصل نیست"))
        page.addView(infoCard("بروکر فعال", "MetaGold-Demo"))

        page.addView(infoCard(
            "افزودن بروکر جدید",
            "نام بروکر، سرور MT5 و برچسب حساب"
        ))

        page.addView(infoCard(
            "تنظیم نام نمادهای بروکر",
            "نمونه: XAUUSD  ←  XAUUSD.a"
        ))

        page.addView(infoCard(
            "مدیریت سرمایه",
            "موجودی نمایشی: $181.00"
        ))

        page.addView(infoCard(
            "قوانین ریسک",
            "ریسک هر معامله ۱٪ • حد ضرر روزانه ۳٪ • توقف پس از ۳ ضرر متوالی"
        ))

        return ScrollView(this).apply { addView(page) }
    }

    // ---------------- COMMON COMPONENTS ----------------

    private fun basePage() = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(14), dp(14), dp(14), dp(16))
    }

    private fun pageTitle(text: String) = TextView(this).apply {
        this.text = text
        textSize = 23f
        typeface = Typeface.DEFAULT_BOLD
        setTextColor(0xFFFFD36A.toInt())
        gravity = Gravity.CENTER
        setPadding(0, dp(12), 0, dp(18))
    }

    private fun infoCard(title: String, detail: String): View {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = panel(0xFF170B28.toInt(), purple, 18)
            setPadding(dp(15), dp(12), dp(15), dp(12))
        }

        box.addView(TextView(this).apply {
            text = title
            textSize = 17f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(white)
        })

        box.addView(TextView(this).apply {
            text = detail
            textSize = 14f
            setTextColor(muted)
            setPadding(0, dp(5), 0, 0)
        })

        return box
    }

    // ---------------- CANDLE CHART WITH ENTRY TP SL ----------------

    private inner class CandleChart(context: Context) : View(context) {

        private val p = Paint(Paint.ANTI_ALIAS_FLAG)

        private val priceMin = 2835f
        private val priceMax = 2860f

        override fun onDraw(canvas: Canvas) {
            super.onDraw(canvas)

            val w = width.toFloat()
            val h = height.toFloat()

            if (w <= 0f || h <= 0f) return

            val outer = RectF(1f, 1f, w - 1f, h - 1f)

            // BACKGROUND

            p.shader = LinearGradient(
                0f, 0f, w, h,
                intArrayOf(
                    0xFF180B2A.toInt(),
                    0xFF07080D.toInt(),
                    0xFF170A2A.toInt()
                ),
                null,
                Shader.TileMode.CLAMP
            )

            p.style = Paint.Style.FILL

            canvas.drawRoundRect(
                outer,
                dp(18).toFloat(),
                dp(18).toFloat(),
                p
            )

            p.shader = null
            p.style = Paint.Style.STROKE
            p.strokeWidth = dp(2).toFloat()
            p.color = purple

            canvas.drawRoundRect(
                outer,
                dp(18).toFloat(),
                dp(18).toFloat(),
                p
            )

            // CHART AREA

            val left = dp(12).toFloat()
            val right = w - dp(76).toFloat()
            val top = dp(24).toFloat()
            val bottom = h - dp(38).toFloat()

            val usableH = bottom - top
            val usableW = right - left

            if (usableH <= 0f || usableW <= 0f) return

            // GRID

            p.style = Paint.Style.STROKE
            p.strokeWidth = 1f
            p.color = 0xFF30303A.toInt()

            for (i in 0..4) {
                val y = top + usableH * i / 4f
                canvas.drawLine(left, y, right, y, p)
            }

            for (i in 1..5) {
                val x = left + usableW * i / 6f
                canvas.drawLine(x, top, x, bottom, p)
            }

            // CANDLES

            val values = floatArrayOf(
                .72f, .68f, .70f, .59f, .61f, .54f,
                .56f, .48f, .44f, .50f, .42f, .39f,
                .46f, .34f, .31f, .37f, .28f, .25f,
                .30f, .19f, .22f, .14f, .18f, .10f
            )

            values.forEachIndexed { i, v ->

                val x = left + usableW * (i + .5f) / values.size
                val center = top + usableH * v
                val bodyH = dp(12 + (i % 4) * 3).toFloat()

                val color = if (i % 3 != 0)
                    0xFF00E85A.toInt()
                else
                    0xFFFF244A.toInt()

                p.color = color
                p.strokeWidth = dp(2).toFloat()
                p.style = Paint.Style.STROKE

                canvas.drawLine(
                    x,
                    center - bodyH * 1.1f,
                    x,
                    center + bodyH * 1.1f,
                    p
                )

                p.style = Paint.Style.FILL

                canvas.drawRect(
                    RectF(
                        x - dp(4),
                        center - bodyH / 2,
                        x + dp(4),
                        center + bodyH / 2
                    ),
                    p
                )
            }

            // PRICE TO SCREEN POSITION

            fun priceToY(price: Float): Float {
                return top +
                    ((priceMax - price) / (priceMax - priceMin)) * usableH
            }

            // DRAW TRADE LINE

            fun drawTradeLine(
                label: String,
                price: Float,
                color: Int
            ) {
                val y = priceToY(price)

                if (y < top || y > bottom) return

                p.style = Paint.Style.STROKE
                p.color = color
                p.strokeWidth = dp(2).toFloat()
                p.pathEffect = DashPathEffect(
                    floatArrayOf(dp(7).toFloat(), dp(4).toFloat()),
                    0f
                )

                canvas.drawLine(left, y, right, y, p)

                p.pathEffect = null

                // LABEL BACKGROUND

                val box = RectF(
                    right + dp(3),
                    y - dp(11),
                    w - dp(4),
                    y + dp(11)
                )

                p.style = Paint.Style.FILL
                p.color = color

                canvas.drawRoundRect(
                    box,
                    dp(5).toFloat(),
                    dp(5).toFloat(),
                    p
                )

                // PRICE TEXT

                p.color = Color.BLACK
                p.textSize = sp(9).toFloat()
                p.typeface = Typeface.DEFAULT_BOLD
                p.textAlign = Paint.Align.CENTER

                canvas.drawText(
                    String.format(Locale.US, "%.2f", price),
                    box.centerX(),
                    y + dp(3).toFloat(),
                    p
                )

                // LINE DESCRIPTION

                p.color = color
                p.textSize = sp(10).toFloat()
                p.textAlign = Paint.Align.LEFT

                canvas.drawText(
                    label,
                    left + dp(3),
                    y - dp(4).toFloat(),
                    p
                )
            }

            // DRAW ALL OPEN TEST TRADES

            testTrades.forEach { trade ->

                drawTradeLine(
                    "TP #${trade.id}",
                    trade.tp,
                    0xFFA855F7.toInt()
                )

                drawTradeLine(
                    "ENTRY #${trade.id}",
                    trade.entry,
                    0xFF00E85A.toInt()
                )

                drawTradeLine(
                    "SL #${trade.id}",
                    trade.sl,
                    0xFFFF3155.toInt()
                )
            }

            // PRICE SCALE

            p.style = Paint.Style.FILL
            p.color = white
            p.textSize = sp(10).toFloat()
            p.textAlign = Paint.Align.CENTER

            for (i in 0..4) {
                val price = priceMax -
                    (priceMax - priceMin) * i / 4f

                val y = top + usableH * i / 4f

                canvas.drawText(
                    String.format(Locale.US, "%.2f", price),
                    right + dp(38).toFloat(),
                    y + dp(4).toFloat(),
                    p
                )
            }

            // TIME SCALE

            p.textAlign = Paint.Align.LEFT
            p.textSize = sp(9).toFloat()
            p.color = muted

            canvas.drawText(
                "20:30      20:45      21:00      21:15",
                left,
                h - dp(10).toFloat(),
                p
            )
        }
    }

    // ---------------- DRAWABLES ----------------

    private fun panel(
        color: Int,
        stroke: Int,
        radius: Int
    ) = GradientDrawable().apply {
        setColor(color)
        cornerRadius = dp(radius).toFloat()
        setStroke(dp(2), stroke)
    }

    private fun glossyPanel() =
        GradientDrawable(
            GradientDrawable.Orientation.TL_BR,
            intArrayOf(
                0xFF35105A.toInt(),
                0xFF180B2B.toInt(),
                0xFF090711.toInt()
            )
        ).apply {
            cornerRadius = dp(22).toFloat()
            setStroke(dp(2), purple)
        }

    private fun glossy(
        top: Int,
        bottom: Int,
        radius: Int
    ) = GradientDrawable(
        GradientDrawable.Orientation.TOP_BOTTOM,
        intArrayOf(top, bottom, 0xFF250A43.toInt())
    ).apply {
        cornerRadius = dp(radius).toFloat()
        setStroke(dp(2), 0xFFE2A2FF.toInt())
    }

    private fun transparent() =
        GradientDrawable().apply {
            setColor(Color.TRANSPARENT)
        }

    private fun weightParams() =
        LinearLayout.LayoutParams(0, -1, 1f)

    private fun spaceH(px: Int) =
        View(this).apply {
            layoutParams = LinearLayout.LayoutParams(1, dp(px))
        }

    private fun spaceW(px: Int) =
        View(this).apply {
            layoutParams = LinearLayout.LayoutParams(dp(px), 1)
        }

    private fun dp(v: Int) =
        (v * resources.displayMetrics.density).toInt()

    private fun sp(v: Int) =
        (v * resources.displayMetrics.scaledDensity).toInt()

    // ---------------- LOGO FALLBACK ----------------

    private fun makeLogoFallback(): android.graphics.drawable.Drawable {

        val bitmap = Bitmap.createBitmap(
            dp(100),
            dp(100),
            Bitmap.Config.ARGB_8888
        )

        val c = Canvas(bitmap)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)

        paint.shader = LinearGradient(
            0f, 0f,
            dp(100).toFloat(),
            dp(100).toFloat(),
            intArrayOf(
                0xFFFFE08A.toInt(),
                0xFF8A4B00.toInt(),
                0xFFFFD45B.toInt()
            ),
            null,
            Shader.TileMode.CLAMP
        )

        c.drawRoundRect(
            RectF(1f, 1f, dp(99).toFloat(), dp(99).toFloat()),
            dp(16).toFloat(),
            dp(16).toFloat(),
            paint
        )

        paint.shader = null
        paint.color = Color.BLACK

        c.drawRoundRect(
            RectF(
                dp(5).toFloat(),
                dp(5).toFloat(),
                dp(95).toFloat(),
                dp(95).toFloat()
            ),
            dp(13).toFloat(),
            dp(13).toFloat(),
            paint
        )

        paint.color = 0xFFFFD45B.toInt()
        paint.textAlign = Paint.Align.CENTER
        paint.textSize = sp(31).toFloat()

        c.drawText("♉", dp(50).toFloat(), dp(49).toFloat(), paint)

        paint.textSize = sp(10).toFloat()
        paint.typeface = Typeface.DEFAULT_BOLD

        c.drawText("Gold Multi", dp(50).toFloat(), dp(66).toFloat(), paint)
        c.drawText("Trader", dp(50).toFloat(), dp(79).toFloat(), paint)

        return android.graphics.drawable.BitmapDrawable(resources, bitmap)
    }
}
