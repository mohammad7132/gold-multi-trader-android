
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
import android.view.Window
import android.widget.*

class MainActivity : Activity() {

    private val bg = Color.rgb(5, 3, 12)
    private val purple = Color.rgb(145, 45, 255)
    private val green = Color.rgb(0, 220, 85)
    private val white = Color.WHITE
    private val muted = Color.rgb(185, 175, 205)

    private lateinit var pageContainer: LinearLayout
    private lateinit var nav: LinearLayout
    private var currentPage = "خانه"

    override fun onCreate(savedInstanceState: Bundle?) {
        requestWindowFeature(Window.FEATURE_NO_TITLE)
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
            setPadding(dp(16), dp(18), dp(16), dp(28))
        }

        val scroll = ScrollView(this).apply {
            isFillViewport = false
            clipToPadding = false
            setPadding(0, 0, 0, dp(12))
            overScrollMode = View.OVER_SCROLL_IF_CONTENT_SCROLLS
            addView(
                pageContainer,
                ScrollView.LayoutParams(
                    ScrollView.LayoutParams.MATCH_PARENT,
                    ScrollView.LayoutParams.WRAP_CONTENT
                )
            )
        }

        root.addView(
            scroll,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        )

        nav = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(dp(5), dp(5), dp(5), dp(5))
            background = GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                intArrayOf(
                    Color.rgb(28, 12, 48),
                    Color.rgb(9, 5, 18)
                )
            ).apply {
                cornerRadius = dp(20).toFloat()
                setStroke(dp(2), purple)
            }
            elevation = dp(12).toFloat()
        }

        root.addView(
            nav,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(70)
            ).apply {
                leftMargin = dp(1)
                rightMargin = dp(1)
                bottomMargin = dp(2)
            }
        )

        setContentView(root)
        showPage("خانه")
    }

    private fun showPage(page: String) {
        currentPage = page
        pageContainer.removeAllViews()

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

            val button = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                setPadding(dp(3), dp(2), dp(3), dp(2))

                if (selected) {
                    background = glossy(
                        Color.rgb(55, 20, 90),
                        Color.rgb(190, 100, 255),
                        12
                    )
                }

                setOnClickListener {
                    showPage(item.first)
                }
            }

            val icon = TextView(this).apply {
                text = item.second
                textSize = 19f
                gravity = Gravity.CENTER
                setTextColor(
                    if (selected) Color.rgb(220, 165, 255)
                    else muted
                )
            }

            val label = TextView(this).apply {
                text = item.first
                textSize = 12f
                gravity = Gravity.CENTER
                setTypeface(null, Typeface.BOLD)
                setTextColor(
                    if (selected) Color.rgb(220, 165, 255)
                    else muted
                )
            }

            button.addView(icon)
            button.addView(label)

            nav.addView(
                button,
                LinearLayout.LayoutParams(0, dp(55), 1f)
            )
        }
    }

    private fun homePage() {

        addTitle("GOLD MULTI TRADER")
        addText("سیستم هوشمند مدیریت معاملات", 13, muted)

        space(18)
        addLogo()

        space(16)

        val balance = card()
        balance.addView(text("موجودی حساب", 14, muted))
        balance.addView(text("$181.00", 34, white, true))
        balance.addView(
            text("سود و زیان امروز:  $0.00", 15, green, true)
        )
        pageContainer.addView(balance)

        space(12)

        val status = card()
        status.addView(
            text("وضعیت اتصال متاتریدر", 15, muted)
        )
        status.addView(
            text("●  MT5 متصل نیست", 18,
                Color.rgb(255, 85, 100), true)
        )

        status.addView(
            makeButton("اتصال به MT5", purple) {
                message("اتصال واقعی MT5 هنوز پیاده‌سازی نشده است.")
            }
        )

        pageContainer.addView(status)

        space(12)

        val trading = card()

        trading.addView(
            text("کنترل معاملات", 19, white, true)
        )

        trading.addView(
            text("حالت معاملاتی: خودکار", 14, muted)
        )

        spaceInside(trading, 5)

        trading.addView(
            makeButton("▶  شروع معامله خودکار", green) {
                message(
                    "برای معامله واقعی ابتدا باید اتصال MT5 پیاده‌سازی شود."
                )
            }
        )

        trading.addView(
            makeButton(
                "■  توقف معاملات",
                Color.rgb(115, 35, 155)
            ) {
                message("در حال حاضر معامله واقعی فعالی وجود ندارد.")
            }
        )

        pageContainer.addView(trading)

        space(12)

        val strength = card()

        strength.addView(
            text("قدرت معاملات", 18, white, true)
        )

        strength.addView(
            text("انتخاب سطح ریسک معاملات", 13, muted)
        )

        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }

        listOf(
            "محافظه‌کار",
            "متعادل",
            "تهاجمی"
        ).forEach { label ->

            val b = TextView(this).apply {
                text = label
                textSize = 11f
                gravity = Gravity.CENTER
                setTextColor(white)
                setTypeface(null, Typeface.BOLD)
                background = glossy(
                    Color.rgb(55, 20, 90),
                    purple,
                    11
                )
            }

            row.addView(
                b,
                LinearLayout.LayoutParams(0, dp(46), 1f).apply {
                    marginStart = dp(3)
                    marginEnd = dp(3)
                }
            )
        }

        strength.addView(row)
        pageContainer.addView(strength)

        space(12)

        val chart = card()

        chart.addView(
            text("نمودار بازار طلا", 18, white, true)
        )

        chart.addView(
            text("XAUUSD  •  M5  •  نمایشی", 13, muted)
        )

        chart.addView(
            CandleChart(this),
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(190)
            )
        )

        pageContainer.addView(chart)
    }

    private fun chartPage() {

        addTitle("نمودار بازار")
        space(12)

        val panel = card()

        panel.addView(text("XAUUSD", 22, white, true))

        panel.addView(
            text(
                "نمودار نمایشی؛ هنوز به داده زنده MT5 متصل نیست",
                12,
                muted
            )
        )

        panel.addView(
            CandleChart(this),
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(260)
            )
        )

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
                background = glossy(
                    Color.rgb(55, 20, 90),
                    purple,
                    9
                )
            }

            frames.addView(
                b,
                LinearLayout.LayoutParams(0, dp(40), 1f).apply {
                    marginStart = dp(2)
                    marginEnd = dp(2)
                }
            )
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
                LinearLayout.LayoutParams(0, dp(42), 1f)
            )

            row.addView(text(pair.second, 13, muted))

            row.addView(
                text("در انتظار داده", 11,
                    Color.rgb(255, 190, 60))
            )

            item.addView(row)
            pageContainer.addView(item)

            space(8)
        }
    }

    private fun accountPage() {

        addTitle("حساب و بروکر")
        space(12)

        val account = card()

        account.addView(
            text("اطلاعات حساب معاملاتی", 18, white, true)
        )

        account.addView(
            text("موجودی نمایشی: $181.00", 15, muted)
        )

        account.addView(
            text("وضعیت MT5: متصل نیست", 15,
                Color.rgb(255, 100, 100))
        )

        pageContainer.addView(account)

        space(12)

        val broker = card()

        broker.addView(
            text("مدیریت بروکرها", 18, white, true)
        )

        broker.addView(
            text(
                "افزودن بروکر جدید و تنظیم نام نمادهای بروکر فعال",
                13,
                muted
            )
        )

        broker.addView(
            makeButton("افزودن بروکر جدید", purple) {
                message(
                    "بخش اتصال و مدیریت واقعی بروکر هنوز در حال توسعه است."
                )
            }
        )

        broker.addView(
            makeButton("تنظیم نام نمادهای بروکر", purple) {
                message(
                    "برای مثال نماد XAUUSD می‌تواند در بروکر XAUUSD.a باشد."
                )
            }
        )

        pageContainer.addView(broker)

        space(12)

        val risk = card()

        risk.addView(
            text("مدیریت ریسک", 18, white, true)
        )

        risk.addView(text("ریسک هر معامله: ۱٪", 15, muted))
        risk.addView(text("حد ضرر روزانه: ۳٪", 15, muted))
        risk.addView(text("توقف پس از ۳ ضرر متوالی", 15, muted))

        pageContainer.addView(risk)
    }

    private fun addLogo() {

        val logo = TextView(this).apply {
            text = "🐂"
            textSize = 48f
            gravity = Gravity.CENTER

            background = glossy(
                Color.rgb(35, 15, 55),
                Color.rgb(185, 75, 255),
                22
            )

            elevation = dp(8).toFloat()
        }

        pageContainer.addView(
            logo,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(90)
            )
        )
    }

    private fun addTitle(value: String) {

        pageContainer.addView(
            text(value, 23, Color.rgb(220, 160, 255), true)
        )
    }

    private fun addText(
        value: String,
        size: Int,
        color: Int
    ) {
        pageContainer.addView(text(value, size, color))
    }

    private fun card(): LinearLayout {

        return LinearLayout(this).apply {

            orientation = LinearLayout.VERTICAL

            setPadding(
                dp(16),
                dp(15),
                dp(16),
                dp(16)
            )

            background = glossy(
                Color.rgb(25, 12, 42),
                Color.rgb(145, 45, 255),
                20
            )

            elevation = dp(5).toFloat()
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

            if (bold) {
                setTypeface(null, Typeface.BOLD)
            }

            setPadding(
                dp(3),
                dp(5),
                dp(3),
                dp(5)
            )
        }
    }

    private fun makeButton(
        label: String,
        color: Int,
        action: () -> Unit
    ): TextView {

        return TextView(this).apply {

            text = label
            textSize = 16f

            gravity = Gravity.CENTER
            setTextColor(white)

            setTypeface(null, Typeface.BOLD)

            background = glossy(
                color,
                if (color == green)
                    Color.rgb(90, 255, 160)
                else
                    Color.rgb(205, 125, 255),
                16
            )

            elevation = dp(7).toFloat()

            setPadding(
                dp(10),
                dp(12),
                dp(10),
                dp(12)
            )

            setOnClickListener {
                action()
            }

            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(54)
            ).apply {
                topMargin = dp(10)
            }
        }
    }

    private fun glossy(
        color: Int,
        borderColor: Int,
        radius: Int
    ): GradientDrawable {

        val top = lighten(color, 1.35f)
        val bottom = darken(color, 0.72f)

        return GradientDrawable(
            GradientDrawable.Orientation.TOP_BOTTOM,
            intArrayOf(top, color, bottom)
        ).apply {

            cornerRadius = dp(radius).toFloat()

            setStroke(
                dp(2),
                borderColor
            )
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

    private fun space(height: Int) {

        pageContainer.addView(
            View(this),
            LinearLayout.LayoutParams(
                1,
                dp(height)
            )
        )
    }

    private fun spaceInside(
        layout: LinearLayout,
        height: Int
    ) {
        layout.addView(
            View(this),
            LinearLayout.LayoutParams(1, dp(height))
        )
    }

    private fun dp(value: Int): Int {
        return (
            value * resources.displayMetrics.density
        ).toInt()
    }

    private fun message(value: String) {

        Toast.makeText(
            this,
            value,
            Toast.LENGTH_LONG
        ).show()
    }

    inner class CandleChart(
        context: android.content.Context
    ) : View(context) {

        private val paint = Paint(Paint.ANTI_ALIAS_FLAG)

        override fun onDraw(canvas: Canvas) {

            super.onDraw(canvas)

            val w = width.toFloat()
            val h = height.toFloat()

            paint.color = Color.rgb(45, 28, 60)
            paint.strokeWidth = 1f

            for (i in 1..4) {

                val y = h * i / 5f

                canvas.drawLine(
                    0f, y, w, y, paint
                )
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

                paint.color = if (rising) {
                    green
                } else {
                    Color.rgb(255, 65, 85)
                }

                paint.strokeWidth = dp(2).toFloat()

                canvas.drawLine(
                    x,
                    center - dp(17),
                    x,
                    center + dp(18),
                    paint
                )

                val top = if (rising) {
                    center - dp(12)
                } else {
                    center - dp(5)
                }

                val bottom = if (rising) {
                    center + dp(5)
                } else {
                    center + dp(12)
                }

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
