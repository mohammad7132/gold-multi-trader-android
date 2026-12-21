
package com.goldmultitrader.app

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.widget.*

class MainActivity : Activity() {

    private val bg = Color.rgb(5, 3, 12)
    private val purple = Color.rgb(125, 35, 245)
    private val green = Color.rgb(0, 210, 85)
    private val white = Color.WHITE
    private val muted = Color.rgb(175, 165, 195)

    private lateinit var pageContainer: LinearLayout
    private lateinit var nav: LinearLayout
    private var currentPage = "خانه"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = bg
        window.navigationBarColor = bg
        showApp()
    }

    private fun showApp() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(bg)
        }

        pageContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        val scroll = ScrollView(this).apply {
            isFillViewport = true
            addView(pageContainer)
        }

        root.addView(
            scroll,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f
            )
        )

        nav = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(dp(5), dp(8), dp(5), dp(8))
            background = shape(Color.rgb(13, 8, 24), purple, 18)
        }

        root.addView(
            nav,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(65)
            )
        )

        setContentView(root)
        showPage("خانه")
    }

    private fun showPage(page: String) {
        currentPage = page
        pageContainer.removeAllViews()
        pageContainer.setPadding(dp(16), dp(14), dp(16), dp(18))

        when (page) {
            "خانه" -> homePage()
            "نمودار" -> chartPage()
            "اسکن" -> scanPage()
            "حساب" -> accountPage()
        }

        updateNavigation()
    }

    private fun updateNavigation() {
        nav.removeAllViews()

        val items = listOf(
            "خانه" to "⌂",
            "نمودار" to "▥",
            "اسکن" to "⌕",
            "حساب" to "♙"
        )

        items.forEach { item ->
            val selected = currentPage == item.first
            val button = TextView(this).apply {
                text = item.second + "\n" + item.first
                gravity = Gravity.CENTER
                textSize = 12f
                setTypeface(null, Typeface.BOLD)
                setTextColor(if (selected) Color.rgb(210, 150, 255) else muted)
                setPadding(dp(5), dp(3), dp(5), dp(3))
                setOnClickListener { showPage(item.first) }
            }

            nav.addView(
                button,
                LinearLayout.LayoutParams(0, dp(48), 1f)
            )
        }
    }

    private fun homePage() {
        addTitle("GOLD MULTI TRADER")
        addText("سیستم هوشمند مدیریت معاملات", 12, muted)

        space(18)
        addLogo()

        space(18)
        val balance = card()
        balance.addView(text("موجودی حساب", 14, muted))
        balance.addView(text("$181.00", 30, white, true))
        balance.addView(text("سود و زیان امروز:  $0.00", 14, green))
        pageContainer.addView(balance)

        space(12)
        val status = card()
        status.addView(text("وضعیت اتصال متاتریدر", 14, muted))
        status.addView(text("●  MT5 متصل نیست", 17, Color.rgb(255, 90, 90), true))
        status.addView(
            makeButton("اتصال به MT5", purple) {
                message("اتصال واقعی MT5 هنوز پیاده‌سازی نشده است.")
            }
        )
        pageContainer.addView(status)

        space(12)
        val trading = card()
        trading.addView(text("کنترل معاملات", 17, white, true))
        trading.addView(text("حالت معاملاتی: خودکار", 13, muted))
        trading.addView(
            makeButton("▶  شروع معامله خودکار", green) {
                message("برای معامله واقعی ابتدا باید اتصال MT5 پیاده‌سازی شود.")
            }
        )
        trading.addView(
            makeButton("■  توقف معاملات", Color.rgb(105, 35, 145)) {
                message("در حال حاضر معامله واقعی فعالی وجود ندارد.")
            }
        )
        pageContainer.addView(trading)

        space(12)
        val strength = card()
        strength.addView(text("قدرت معاملات", 16, white, true))
        strength.addView(text("انتخاب سطح ریسک معاملات", 12, muted))

        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }

        listOf("محافظه‌کار", "متعادل", "تهاجمی").forEach { label ->
            val b = TextView(this).apply {
                text = label
                textSize = 11f
                gravity = Gravity.CENTER
                setTextColor(white)
                setPadding(dp(7), dp(12), dp(7), dp(12))
                background = shape(Color.rgb(48, 18, 82), purple, 12)
            }
            row.addView(
                b,
                LinearLayout.LayoutParams(0, dp(44), 1f).apply {
                    marginStart = dp(3)
                    marginEnd = dp(3)
                }
            )
        }

        strength.addView(row)
        pageContainer.addView(strength)

        space(12)
        val chart = card()
        chart.addView(text("نمودار بازار طلا", 16, white, true))
        chart.addView(text("XAUUSD  •  M5  •  نمایشی", 12, muted))
        chart.addView(CandleChart(this), LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, dp(190)
        ))
        pageContainer.addView(chart)
    }

    private fun chartPage() {
        addTitle("نمودار بازار")
        space(12)

        val panel = card()
        panel.addView(text("XAUUSD", 20, white, true))
        panel.addView(text("نمودار نمایشی؛ هنوز به داده زنده MT5 متصل نیست", 12, muted))
        panel.addView(CandleChart(this), LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, dp(260)
        ))

        val frames = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }

        listOf("M1", "M5", "M15", "M30", "H1", "H4").forEach {
            val b = TextView(this).apply {
                text = it
                textSize = 11f
                gravity = Gravity.CENTER
                setTextColor(white)
                background = shape(Color.rgb(48, 18, 82), purple, 8)
                setPadding(dp(8), dp(9), dp(8), dp(9))
            }
            frames.addView(b, LinearLayout.LayoutParams(
                0, dp(38), 1f
            ).apply {
                marginStart = dp(2)
                marginEnd = dp(2)
            })
        }

        panel.addView(frames)
        pageContainer.addView(panel)
    }

    private fun scanPage() {
        addTitle("SMART MARKET SCANNER")
        addText("بررسی هم‌زمان ۹ بازار معاملاتی", 13, muted)
        space(15)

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

        symbols.forEach { pair ->
            val item = card()
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
            }

            row.addView(
                text(pair.first, 16, white, true),
                LinearLayout.LayoutParams(0, dp(40), 1f)
            )
            row.addView(text(pair.second, 13, muted))
            row.addView(text("در انتظار داده", 11, Color.rgb(255, 190, 60)))
            item.addView(row)
            pageContainer.addView(item)
            space(7)
        }
    }

    private fun accountPage() {
        addTitle("حساب و بروکر")
        space(12)

        val account = card()
        account.addView(text("اطلاعات حساب معاملاتی", 17, white, true))
        account.addView(text("موجودی نمایشی: $181.00", 14, muted))
        account.addView(text("وضعیت MT5: متصل نیست", 14, Color.rgb(255, 100, 100)))
        pageContainer.addView(account)

        space(12)
        val broker = card()
        broker.addView(text("مدیریت بروکرها", 17, white, true))
        broker.addView(text("افزودن بروکر جدید و تنظیم نام نمادهای بروکر فعال", 12, muted))
        broker.addView(
            makeButton("افزودن بروکر جدید", purple) {
                message("بخش اتصال و مدیریت واقعی بروکر هنوز در حال توسعه است.")
            }
        )
        broker.addView(
            makeButton("تنظیم نام نمادهای بروکر", purple) {
                message("برای مثال نماد XAUUSD می‌تواند در بروکر XAUUSD.a باشد.")
            }
        )
        pageContainer.addView(broker)

        space(12)
        val risk = card()
        risk.addView(text("مدیریت ریسک", 17, white, true))
        risk.addView(text("ریسک هر معامله: ۱٪", 14, muted))
        risk.addView(text("حد ضرر روزانه: ۳٪", 14, muted))
        risk.addView(text("توقف پس از ۳ ضرر متوالی", 14, muted))
        pageContainer.addView(risk)
    }

    private fun addLogo() {
        val logo = TextView(this).apply {
            text = "🐂"
            textSize = 46f
            gravity = Gravity.CENTER
            setTextColor(Color.rgb(255, 190, 30))
            background = shape(Color.rgb(20, 10, 32), purple, 22)
        }

        pageContainer.addView(
            logo,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(90)
            )
        )
    }

    private fun addTitle(value: String) {
        pageContainer.addView(
            text(value, 21, Color.rgb(215, 160, 255), true)
        )
    }

    private fun addText(value: String, size: Int, color: Int) {
        pageContainer.addView(text(value, size, color))
    }

    private fun card(): LinearLayout {
        return LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(14), dp(13), dp(14), dp(13))
            background = shape(Color.rgb(17, 9, 29), purple, 17)
        }
    }

    private fun text(
        value: String,
        size: Int,
        color: Int,
        bold: Boolean = false
    ): TextView {
        return TextView(this).apply {
            text = value
            textSize = size.toFloat()
            setTextColor(color)
            gravity = Gravity.CENTER_VERTICAL
            if (bold) setTypeface(null, Typeface.BOLD)
            setPadding(dp(3), dp(4), dp(3), dp(4))
        }
    }

    private fun makeButton(
        label: String,
        color: Int,
        action: () -> Unit
    ): TextView {
        return TextView(this).apply {
            text = label
            textSize = 15f
            gravity = Gravity.CENTER
            setTextColor(white)
            setTypeface(null, Typeface.BOLD)
            setPadding(dp(10), dp(13), dp(10), dp(13))
            background = shape(color, color, 13)
            elevation = dp(5).toFloat()
            setOnClickListener { action() }

            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(50)
            )
            params.topMargin = dp(9)
            layoutParams = params
        }
    }

    private fun shape(
        color: Int,
        borderColor: Int,
        radius: Int
    ): GradientDrawable {
        return GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(radius).toFloat()
            setStroke(dp(1), borderColor)
        }
    }

    private fun space(height: Int) {
        pageContainer.addView(View(this), LinearLayout.LayoutParams(
            1, dp(height)
        ))
    }

    private fun dp(value: Int): Int {
        return (value * resources.displayMetrics.density).toInt()
    }

    private fun message(value: String) {
        Toast.makeText(this, value, Toast.LENGTH_LONG).show()
    }

    inner class CandleChart(context: android.content.Context) : View(context) {

        private val paint = Paint(Paint.ANTI_ALIAS_FLAG)

        override fun onDraw(canvas: Canvas) {
            super.onDraw(canvas)

            val w = width.toFloat()
            val h = height.toFloat()

            paint.color = Color.rgb(35, 23, 48)
            paint.strokeWidth = 1f

            for (i in 1..4) {
                val y = h * i / 5f
                canvas.drawLine(0f, y, w, y, paint)
            }

            val values = listOf(
                0.62f, 0.56f, 0.66f, 0.48f, 0.53f,
                0.43f, 0.50f, 0.37f, 0.45f, 0.31f,
                0.39f, 0.28f, 0.34f, 0.22f, 0.30f,
                0.18f, 0.25f, 0.15f
            )

            val candleWidth = w / (values.size + 2)

            values.forEachIndexed { index, value ->
                val x = candleWidth * (index + 1)
                val center = value * h
                val rising = index % 3 != 0

                paint.color = if (rising) green else Color.rgb(255, 65, 85)
                paint.strokeWidth = dp(2).toFloat()

                canvas.drawLine(
                    x, center - dp(17), x, center + dp(18), paint
                )

                val top = if (rising) center - dp(12) else center - dp(5)
                val bottom = if (rising) center + dp(5) else center + dp(12)

                canvas.drawRect(
                    x - candleWidth * 0.28f,
                    top,
                    x + candleWidth * 0.28f,
                    bottom,
                    paint
                )
            }
        }
    }
}
