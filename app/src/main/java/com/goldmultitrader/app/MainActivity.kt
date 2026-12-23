package com.goldmultitrader.app

import android.app.Activity
import android.os.Bundle
import android.graphics.*
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.widget.*
import android.content.res.ColorStateList

class MainActivity : Activity() {

    private val bg = Color.rgb(3, 3, 9)
    private val purple = Color.rgb(151, 38, 255)
    private val deepPurple = Color.rgb(45, 8, 92)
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
        root.addView(content, LinearLayout.LayoutParams(-1, 0, 1f))

        navBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            background = panel(0xFF170827.toInt(), purple, 24)
            setPadding(dp(5), dp(7), dp(5), dp(7))
            elevation = dp(12).toFloat()
        }
        val navWrap = FrameLayout(this).apply {
            setPadding(dp(9), dp(4), dp(9), dp(9))
            addView(navBar, FrameLayout.LayoutParams(-1, dp(70)))
        }
        root.addView(navWrap, LinearLayout.LayoutParams(-1, dp(84)))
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

    private fun updateNav() {
        if (!::navBar.isInitialized) return
        navBar.removeAllViews()
        val labels = listOf("خانه", "اسکن", "نمودار", "حساب")
        val icons = listOf("⌂", "▦", "▥", "♙")
        labels.forEachIndexed { i, label ->
            val item = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                setPadding(0, dp(4), 0, dp(3))
                background = if (selectedPage == i)
                    panel(0xFF35105C.toInt(), 0xFFD66BFF.toInt(), 18)
                else transparent()
                setOnClickListener { showPage(i) }
            }
            item.addView(TextView(this).apply {
                text = icons[i]
                textSize = 27f
                gravity = Gravity.CENTER
                setTextColor(if (selectedPage == i) 0xFFE7A7FF.toInt() else 0xFFCFC1DF.toInt())
            })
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

    private fun homePage(): View {
        val scroll = ScrollView(this).apply { isFillViewport = true }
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
            val id = resources.getIdentifier("gold_logo", "drawable", packageName)
            if (id != 0) setImageResource(id)
            else setImageDrawable(makeLogoFallback())
            scaleType = ImageView.ScaleType.FIT_CENTER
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
        header.addView(TextView(this).apply {
            text = "⚙"
            textSize = 30f
            gravity = Gravity.CENTER
            setTextColor(0xFFE9B5FF.toInt())
            background = panel(0xFF220A43.toInt(), purple, 50)
            setOnClickListener { showPage(3) }
        }, LinearLayout.LayoutParams(dp(48), dp(48)))
        page.addView(header, LinearLayout.LayoutParams(-1, dp(108)))

        val row1 = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        row1.addView(metricCard("موجودی حساب", "$181.00", false), weightParams())
        row1.addView(spaceW(8), LinearLayout.LayoutParams(dp(8), 1))
        row1.addView(metricCard("سود و زیان (P/L)", "+$0.00", true), weightParams())
        page.addView(row1, LinearLayout.LayoutParams(-1, dp(118)))
        page.addView(spaceH(10))

        val row2 = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        val connection = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = panel(0xFF10101C.toInt(), 0xFF8064A8.toInt(), 20)
            setPadding(dp(10), dp(8), dp(8), dp(8))
            addView(TextView(this@MainActivity).apply {
                text = "✓"
                textSize = 27f
                gravity = Gravity.CENTER
                setTextColor(green)
            }, LinearLayout.LayoutParams(dp(42), -1))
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
        row2.addView(connection, LinearLayout.LayoutParams(0, dp(76), 1f))
        row2.addView(spaceW(8), LinearLayout.LayoutParams(dp(8), 1))
        val start = TextView(this).apply {
            text = if (autoTrading) "■ توقف معامله" else "▶ شروع معامله خودکار"
            textSize = 16f
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            setTextColor(white)
            background = glossy(green, 0xFF007D35.toInt(), 20)
            setOnClickListener {
                autoTrading = !autoTrading
                text = if (autoTrading) "■ توقف معامله" else "▶ شروع معامله خودکار"
            }
        }
        row2.addView(start, LinearLayout.LayoutParams(0, dp(76), 1f))
        page.addView(row2, LinearLayout.LayoutParams(-1, dp(76)))
        page.addView(spaceH(10))

        val strengthRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        val strengths = listOf("محافظه‌کار", "متعادل", "تهاجمی")
        strengths.forEachIndexed { i, s ->
            val b = TextView(this).apply {
                text = s
                textSize = 14f
                typeface = Typeface.DEFAULT_BOLD
                gravity = Gravity.CENTER
                setTextColor(white)
                background = if (selectedStrength == i)
                    glossy(purple, 0xFF41009B.toInt(), 16)
                else panel(0xFF160C25.toInt(), 0xFF9C43F5.toInt(), 16)
                setOnClickListener {
                    selectedStrength = i
                    showPage(0)
                }
            }
            strengthRow.addView(b, LinearLayout.LayoutParams(0, dp(54), 1f).apply {
                if (i > 0) marginStart = dp(6)
            })
        }
        page.addView(strengthRow, LinearLayout.LayoutParams(-1, dp(54)))
        page.addView(spaceH(10))

        val chartHeader = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = panel(0xFF180A2C.toInt(), purple, 18)
            setPadding(dp(10), dp(5), dp(7), dp(5))
            addView(TextView(this@MainActivity).apply {
                text = "▮▮  نمودار قیمت XAUUSD"
                textSize = 15f
                typeface = Typeface.DEFAULT_BOLD
                setTextColor(white)
            }, LinearLayout.LayoutParams(0, -1, 1f))
            listOf("M5", "M15", "H1", "H4").forEach { frame ->
                val t = TextView(this@MainActivity).apply {
                    text = frame
                    textSize = 12f
                    gravity = Gravity.CENTER
                    setTextColor(white)
                    background = if (selectedFrame == frame) glossy(purple, 0xFF4700A8.toInt(), 10)
                    else panel(0xFF100B1A.toInt(), 0xFF4D3B68.toInt(), 10)
                    setPadding(dp(8), dp(7), dp(8), dp(7))
                    setOnClickListener {
                        selectedFrame = frame
                        showPage(0)
                    }
                }
                addView(t, LinearLayout.LayoutParams(-2, dp(38)).apply { marginStart = dp(4) })
            }
        }
        page.addView(chartHeader, LinearLayout.LayoutParams(-1, dp(56)))
        page.addView(spaceH(7))
        page.addView(CandleChart(this), LinearLayout.LayoutParams(-1, dp(290)))
        page.addView(spaceH(10))
        page.addView(infoCard("مدیریت ریسک", "ریسک هر معامله: ۱٪     حد ضرر روزانه: ۳٪     توقف پس از ۳ ضرر متوالی"))
        page.addView(spaceH(10))
        return scroll
    }

    private fun metricCard(label: String, value: String, isProfit: Boolean): View {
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

    private fun scannerPage(): View {
        val page = basePage()
        page.addView(pageTitle("اسکن هوشمند بازار"))
        page.addView(infoCard("SMART MARKET SCANNER", "بررسی هم‌زمان ۹ بازار معاملاتی"))
        val symbols = listOf("XAUUSD" to "طلا", "EURUSD" to "یورو دلار", "GBPUSD" to "پوند دلار",
            "NAS100" to "نزدک", "USDJPY" to "دلار ین", "GBPJPY" to "پوند ین",
            "AUDUSD" to "دلار استرالیا", "US30" to "داوجونز", "US500" to "اس‌اندپی ۵۰۰")
        symbols.forEach { (symbol, name) ->
            page.addView(infoCard("$symbol  •  $name", "در انتظار داده MT5"))
            page.addView(spaceH(7))
        }
        return ScrollView(this).apply { addView(page) }
    }

    private fun chartPage(): View {
        val page = basePage()
        page.addView(pageTitle("نمودار بازار"))
        page.addView(infoCard("XAUUSD", "نمودار نمایشی؛ برای داده زنده باید اتصال MT5 پیاده‌سازی شود."))
        page.addView(CandleChart(this), LinearLayout.LayoutParams(-1, dp(330)))
        page.addView(spaceH(12))
        listOf("M1", "M5", "M15", "M30", "H1", "H4").chunked(3).forEach { frames ->
            val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
            frames.forEach { f ->
                val v = TextView(this).apply {
                    text = f
                    gravity = Gravity.CENTER
                    textSize = 16f
                    setTextColor(white)
                    background = panel(0xFF1B0B31.toInt(), purple, 14)
                    setOnClickListener { selectedFrame = f; showPage(2) }
                }
                row.addView(v, LinearLayout.LayoutParams(0, dp(48), 1f).apply { marginEnd = dp(6) })
            }
            page.addView(row)
            page.addView(spaceH(8))
        }
        return ScrollView(this).apply { addView(page) }
    }

    private fun accountPage(): View {
        val page = basePage()
        page.addView(pageTitle("حساب و تنظیمات بروکر"))
        page.addView(infoCard("وضعیت اتصال", "MT5 متصل نیست"))
        page.addView(infoCard("بروکر فعال", "MetaGold-Demo"))
        page.addView(infoCard("افزودن بروکر جدید", "نام بروکر، سرور MT5 و برچسب حساب"))
        page.addView(infoCard("تنظیم نام نمادهای بروکر", "نمونه: XAUUSD  ←  XAUUSD.a"))
        page.addView(infoCard("مدیریت سرمایه", "موجودی نمایشی: $181.00"))
        page.addView(infoCard("قوانین ریسک", "ریسک هر معامله ۱٪ • حد ضرر روزانه ۳٪ • توقف پس از ۳ ضرر متوالی"))
        return ScrollView(this).apply { addView(page) }
    }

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

    private inner class CandleChart(context: android.content.Context) : View(context) {
        private val p = Paint(Paint.ANTI_ALIAS_FLAG)
        override fun onDraw(canvas: Canvas) {
            super.onDraw(canvas)
            val w = width.toFloat()
            val h = height.toFloat()
            val outer = RectF(1f, 1f, w - 1f, h - 1f)
            p.shader = LinearGradient(0f, 0f, w, h, intArrayOf(0xFF180B2A.toInt(), 0xFF07080D.toInt(), 0xFF170A2A.toInt()), null, Shader.TileMode.CLAMP)
            p.style = Paint.Style.FILL
            canvas.drawRoundRect(outer, dp(18).toFloat(), dp(18).toFloat(), p)
            p.shader = null
            p.style = Paint.Style.STROKE
            p.strokeWidth = dp(2).toFloat()
            p.color = purple
            canvas.drawRoundRect(outer, dp(18).toFloat(), dp(18).toFloat(), p)
            p.style = Paint.Style.STROKE
            p.strokeWidth = 1f
            p.color = 0xFF30303A.toInt()
            for (i in 1..4) {
                val y = h * i / 5f
                canvas.drawLine(dp(9).toFloat(), y, w - dp(9), y, p)
            }
            for (i in 1..5) {
                val x = w * i / 6f
                canvas.drawLine(x, dp(18).toFloat(), x, h - dp(25), p)
            }
            val values = floatArrayOf(.72f,.68f,.70f,.59f,.61f,.54f,.56f,.48f,.44f,.50f,.42f,.39f,.46f,.34f,.31f,.37f,.28f,.25f,.30f,.19f,.22f,.14f,.18f,.10f)
            val left = dp(15).toFloat()
            val usableW = w - dp(30)
            val top = dp(24).toFloat()
            val usableH = h - dp(55)
            values.forEachIndexed { i, v ->
                val x = left + usableW * (i + .5f) / values.size
                val center = top + usableH * v
                val bodyH = dp(12 + (i % 4) * 3).toFloat()
                val up = i % 3 != 0
                val color = if (up) 0xFF00E85A.toInt() else 0xFFFF244A.toInt()
                p.color = color
                p.strokeWidth = dp(2).toFloat()
                canvas.drawLine(x, center - bodyH * 1.1f, x, center + bodyH * 1.1f, p)
                p.style = Paint.Style.FILL
                val r = RectF(x - dp(4), center - bodyH / 2, x + dp(4), center + bodyH / 2)
                canvas.drawRect(r, p)
                p.style = Paint.Style.STROKE
            }
            p.color = 0xFF00E85A.toInt()
            p.strokeWidth = dp(1).toFloat()
            p.pathEffect = DashPathEffect(floatArrayOf(dp(7).toFloat(), dp(5).toFloat()), 0f)
            canvas.drawLine(dp(8).toFloat(), h * .22f, w - dp(8), h * .22f, p)
            p.pathEffect = null
            p.style = Paint.Style.FILL
            p.textSize = sp(11).toFloat()
            p.color = white
            canvas.drawText("2847.50", w - dp(61).toFloat(), h * .20f, p)
            canvas.drawText("2842.50", w - dp(61).toFloat(), h * .55f, p)
            canvas.drawText("2840.00", w - dp(61).toFloat(), h * .78f, p)
            canvas.drawText("20:30       20:45       21:00       21:15       21:30", dp(14).toFloat(), h - dp(9).toFloat(), p)
        }
    }

    private fun panel(color: Int, stroke: Int, radius: Int): GradientDrawable =
        GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(radius).toFloat()
            setStroke(dp(2), stroke)
        }

    private fun glossyPanel(): GradientDrawable =
        GradientDrawable(GradientDrawable.Orientation.TL_BR,
            intArrayOf(0xFF35105A.toInt(), 0xFF180B2B.toInt(), 0xFF090711.toInt())).apply {
            cornerRadius = dp(22).toFloat()
            setStroke(dp(2), purple)
        }

    private fun glossy(top: Int, bottom: Int, radius: Int): GradientDrawable =
        GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
            intArrayOf(top, bottom, 0xFF250A43.toInt())).apply {
            cornerRadius = dp(radius).toFloat()
            setStroke(dp(2), 0xFFE2A2FF.toInt())
        }

    private fun transparent() = GradientDrawable().apply { setColor(Color.TRANSPARENT) }
    private fun weightParams() = LinearLayout.LayoutParams(0, -1, 1f)
    private fun spaceH(px: Int) = View(this).apply { layoutParams = LinearLayout.LayoutParams(1, dp(px)) }
    private fun spaceW(px: Int) = View(this).apply { layoutParams = LinearLayout.LayoutParams(dp(px), 1) }
    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
    private fun sp(v: Int) = (v * resources.displayMetrics.scaledDensity).toInt()

    private fun makeLogoFallback(): android.graphics.drawable.Drawable {
        val bitmap = Bitmap.createBitmap(dp(100), dp(100), Bitmap.Config.ARGB_8888)
        val c = Canvas(bitmap)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        paint.shader = LinearGradient(0f, 0f, dp(100).toFloat(), dp(100).toFloat(),
            intArrayOf(0xFFFFE08A.toInt(), 0xFF8A4B00.toInt(), 0xFFFFD45B.toInt()), null, Shader.TileMode.CLAMP)
        c.drawRoundRect(RectF(1f, 1f, dp(99).toFloat(), dp(99).toFloat()), dp(16).toFloat(), dp(16).toFloat(), paint)
        paint.shader = null
        paint.color = Color.BLACK
        c.drawRoundRect(RectF(dp(5).toFloat(), dp(5).toFloat(), dp(95).toFloat(), dp(95).toFloat()), dp(13).toFloat(), dp(13).toFloat(), paint)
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
