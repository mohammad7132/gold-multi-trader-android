
package com.goldmultitrader.app

import android.app.Activity
import android.os.Bundle
import android.graphics.*
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.view.Window
import android.widget.*

class MainActivity : Activity() {

    private val bg = Color.rgb(5, 3, 12)
    private val purple = Color.rgb(145, 45, 255)
    private val green = Color.rgb(0, 225, 85)
    private val white = Color.WHITE
    private val muted = Color.rgb(190, 180, 210)

    private lateinit var pageContainer: LinearLayout
    private lateinit var nav: LinearLayout

    private var currentPage = "خانه"
    private var selectedStrength = "متعادل"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        requestWindowFeature(Window.FEATURE_NO_TITLE)

        window.statusBarColor = bg
        window.navigationBarColor = bg

        showApp()
    }

    private fun showApp() {

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(bg)
            clipChildren = false
        }

        pageContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(13), dp(12), dp(13), dp(25))
            clipChildren = false
            clipToPadding = false
        }

        val scroll = ScrollView(this).apply {
            isFillViewport = false
            clipToPadding = false
            clipChildren = false
            overScrollMode = View.OVER_SCROLL_NEVER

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

            background = glossy(
                Color.rgb(22, 10, 40),
                purple,
                22
            )

            elevation = dp(12).toFloat()
        }

        root.addView(
            nav,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(70)
            ).apply {
                leftMargin = dp(7)
                rightMargin = dp(7)
                topMargin = dp(3)
                bottomMargin = dp(4)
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

    // منوی پایین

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
                setPadding(dp(2), dp(2), dp(2), dp(2))

                background = if (selected) {
                    glossy(
                        Color.rgb(65, 20, 105),
                        Color.rgb(205, 115, 255),
                        13
                    )
                } else null

                setOnClickListener {
                    showPage(item.first)
                }
            }

            val icon = TextView(this).apply {
                text = item.second
                textSize = 25f
                gravity = Gravity.CENTER

                setTextColor(
                    if (selected)
                        Color.rgb(225, 170, 255)
                    else muted
                )
            }

            val label = TextView(this).apply {
                text = item.first
                textSize = 12f
                gravity = Gravity.CENTER
                setTypeface(null, Typeface.BOLD)

                setTextColor(
                    if (selected)
                        Color.rgb(225, 170, 255)
                    else muted
                )
            }

            button.addView(icon)
            button.addView(label)

            nav.addView(
                button,
                LinearLayout.LayoutParams(0, -1, 1f).apply {
                    marginStart = dp(2)
                    marginEnd = dp(2)
                }
            )
        }
    }

    // صفحه اصلی

    private fun homePage() {

        // سربرگ

        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        val logo = ImageView(this).apply {
            setImageResource(R.drawable.ic_launcher)
            scaleType = ImageView.ScaleType.FIT_CENTER
            background = glossy(
                Color.rgb(25, 12, 35),
                Color.rgb(255, 195, 50),
                16
            )
            elevation = dp(5).toFloat()
        }

        header.addView(
            logo,
            LinearLayout.LayoutParams(dp(88), dp(88))
        )

        val titleBox = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(7), 0, dp(3), 0)
        }

        titleBox.addView(
            text(
                "Gold Multi Trader",
                21,
                Color.rgb(255, 205, 95),
                true
            )
        )

        titleBox.addView(
            text(
                "دستیار حرفه‌ای معاملات MT5",
                12,
                white
            )
        )

        header.addView(
            titleBox,
            LinearLayout.LayoutParams(0, dp(88), 1f)
        )

        pageContainer.addView(header)

        space(16)

        // موجودی و سود

        val balanceRow = horizontalRow()

        val balance = card()
        balance.addView(text("موجودی حساب", 13, muted))
        balance.addView(text("$181.00", 27, white, true))

        val profit = card()
        profit.addView(text("سود و زیان (P/L)", 13, muted))
        profit.addView(text("+$0.00", 27, green, true))

        balanceRow.addView(
            balance,
            LinearLayout.LayoutParams(0, dp(132), 1f).apply {
                marginEnd = dp(5)
            }
        )

        balanceRow.addView(
            profit,
            LinearLayout.LayoutParams(0, dp(132), 1f).apply {
                marginStart = dp(5)
            }
        )

        pageContainer.addView(balanceRow)

        space(12)

        // اتصال و شروع معامله

        val controlRow = horizontalRow()

        val connection = card()

        connection.addView(
            text("وضعیت MT5", 13, muted)
        )

        connection.addView(
            text(
                "● متصل نیست",
                16,
                Color.rgb(255, 75, 95),
                true
            )
        )

        connection.addView(
            makeButton("اتصال به MT5", purple) {
                message(
                    "اتصال واقعی MT5 هنوز پیاده‌سازی نشده است."
                )
            }
        )

        val start = card()
        start.gravity = Gravity.CENTER

        start.addView(
            text("شروع معامله", 15, white, true)
        )

        start.addView(
            makeButton("▶ شروع خودکار", green) {
                message(
                    "برای معامله واقعی ابتدا باید اتصال MT5 پیاده‌سازی شود."
                )
            }
        )

        controlRow.addView(
            connection,
            LinearLayout.LayoutParams(0, dp(155), 1f).apply {
                marginEnd = dp(5)
            }
        )

        controlRow.addView(
            start,
            LinearLayout.LayoutParams(0, dp(155), 1f).apply {
                marginStart = dp(5)
            }
        )

        pageContainer.addView(controlRow)

        space(13)

        // قدرت معاملات

        val strength = card()

        strength.addView(
            text("قدرت معاملات", 18, white, true)
        )

        spaceInside(strength, 5)

        val strengthRow = horizontalRow()

        listOf(
            "محافظه‌کار",
            "متعادل",
            "تهاجمی"
        ).forEach { label ->

            val selected = selectedStrength == label

            val b = TextView(this).apply {

                text = label
                textSize = 11f
                gravity = Gravity.CENTER
                setTextColor(white)
                setTypeface(null, Typeface.BOLD)

                background = glossy(
                    if (selected)
                        Color.rgb(100, 25, 190)
                    else
                        Color.rgb(35, 15, 55),

                    if (selected)
                        Color.rgb(220, 130, 255)
                    else purple,

                    12
                )

                setOnClickListener {
                    selectedStrength = label
                    showPage("خانه")
                    message("قدرت معاملات: $label")
                }
            }

            strengthRow.addView(
                b,
                LinearLayout.LayoutParams(0, dp(48), 1f).apply {
                    marginStart = dp(3)
                    marginEnd = dp(3)
                }
            )
        }

        strength.addView(strengthRow)
        pageContainer.addView(strength)

        space(13)

        // نمودار صفحه خانه

        val chart = card()

        chart.addView(
            text("نمودار قیمت XAUUSD", 18, white, true)
        )

        chart.addView(
            text(
                "طلا  •  تایم‌فریم M5  •  نمایشی",
                12,
                muted
            )
        )

        spaceInside(chart, 5)

        chart.addView(
            CandleChart(this),
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(250)
            )
        )

        pageContainer.addView(chart)

        space(20)
    }

    // صفحه نمودار

    private fun chartPage() {

        addTitle("نمودار بازار")
        space(12)

        val panel = card()

        panel.addView(text("XAUUSD", 22, white, true))

        panel.addView(
            text(
                "نمودار نمایشی؛ بدون داده زنده MT5",
                12,
                muted
            )
        )

        panel.addView(
            CandleChart(this),
            LinearLayout.LayoutParams(-1, dp(300))
        )

        val frames = horizontalRow()

        listOf(
            "M1", "M5", "M15", "M30", "H1", "H4"
        ).forEach {

            frames.addView(
                text(it, 12, white, true),
                LinearLayout.LayoutParams(0, dp(40), 1f)
            )
        }

        panel.addView(frames)
        pageContainer.addView(panel)
    }

    // صفحه اسکن

    private fun scanPage() {

        addTitle("SMART MARKET SCANNER")

        addText(
            "بررسی هم‌زمان ۹ بازار معاملاتی",
            13,
            muted
        )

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
            val row = horizontalRow()

            row.addView(
                text(pair.first, 16, white, true),
                LinearLayout.LayoutParams(0, dp(40), 1f)
            )

            row.addView(text(pair.second, 12, muted))

            item.addView(row)

            item.addView(
                text(
                    "در انتظار داده",
                    12,
                    Color.rgb(255, 190, 60)
                )
            )

            pageContainer.addView(item)
            space(8)
        }
    }

    // صفحه حساب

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
            text(
                "وضعیت MT5: متصل نیست",
                15,
                Color.rgb(255, 100, 100)
            )
        )

        pageContainer.addView(account)

        space(12)

        val broker = card()

        broker.addView(
            text("مدیریت بروکرها", 18, white, true)
        )

        broker.addView(
            text(
                "افزودن بروکر و تنظیم نمادهای اختصاصی",
                13,
                muted
            )
        )

        broker.addView(
            makeButton("افزودن بروکر جدید", purple) {
                message(
                    "بخش مدیریت واقعی بروکر در حال توسعه است."
                )
            }
        )

        broker.addView(
            makeButton("تنظیم نام نمادهای بروکر", purple) {
                message("مثال: XAUUSD.a")
            }
        )

        pageContainer.addView(broker)

        space(12)

        val risk = card()

        risk.addView(
            text("مدیریت ریسک", 18, white, true)
        )

        risk.addView(
            text("ریسک هر معامله: ۱٪", 15, muted)
        )

        risk.addView(
            text("حد ضرر روزانه: ۳٪", 15, muted)
        )

        risk.addView(
            text("توقف پس از ۳ ضرر متوالی", 15, muted)
        )

        pageContainer.addView(risk)
    }

    // کارت

    private fun card(): LinearLayout {

        return LinearLayout(this).apply {

            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER

            setPadding(
                dp(12),
                dp(12),
                dp(12),
                dp(12)
            )

            background = glossy(
                Color.rgb(28, 12, 48),
                purple,
                20
            )

            elevation = dp(5).toFloat()

            clipChildren = false
        }
    }

    private fun horizontalRow(): LinearLayout {

        return LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
    }

    // متن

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
            gravity = Gravity.CENTER

            if (bold) {
                setTypeface(null, Typeface.BOLD)
            }

            setPadding(
                dp(2),
                dp(3),
                dp(2),
                dp(3)
            )
        }
    }

    // دکمه

    private fun makeButton(
        label: String,
        color: Int,
        action: () -> Unit
    ): TextView {

        return TextView(this).apply {

            text = label
            textSize = 14f
            gravity = Gravity.CENTER

            setTextColor(white)
            setTypeface(null, Typeface.BOLD)

            background = glossy(
                color,

                if (color == green)
                    Color.rgb(100, 255, 160)
                else
                    Color.rgb(215, 135, 255),

                16
            )

            elevation = dp(6).toFloat()

            setPadding(
                dp(5),
                dp(8),
                dp(5),
                dp(8)
            )

            setOnClickListener {
                action()
            }

            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(48)
            ).apply {
                topMargin = dp(9)
            }
        }
    }

    // فاصله داخل کارت

    private fun spaceInside(
        parent: LinearLayout,
        height: Int
    ) {

        parent.addView(
            View(this),
            LinearLayout.LayoutParams(
                1,
                dp(height)
            )
        )
    }

    // طراحی براق

    private fun glossy(
        color: Int,
        borderColor: Int,
        radius: Int
    ): GradientDrawable {

        return GradientDrawable(
            GradientDrawable.Orientation.TOP_BOTTOM,
            intArrayOf(
                lighten(color, 1.55f),
                color,
                darken(color, 0.65f)
            )
        ).apply {

            cornerRadius = dp(radius).toFloat()
            setStroke(dp(2), borderColor)
        }
    }

    private fun lighten(
        color: Int,
        factor: Float
    ): Int {

        return Color.rgb(
            (Color.red(color) * factor).toInt().coerceAtMost(255),
            (Color.green(color) * factor).toInt().coerceAtMost(255),
            (Color.blue(color) * factor).toInt().coerceAtMost(255)
        )
    }

    private fun darken(
        color: Int,
        factor: Float
    ): Int {

        return Color.rgb(
            (Color.red(color) * factor).toInt(),
            (Color.green(color) * factor).toInt(),
            (Color.blue(color) * factor).toInt()
        )
    }

    private fun addTitle(value: String) {

        pageContainer.addView(
            text(
                value,
                23,
                Color.rgb(220, 160, 255),
                true
            )
        )
    }

    private fun addText(
        value: String,
        size: Int,
        color: Int
    ) {
        pageContainer.addView(text(value, size, color))
    }

    private fun space(height: Int) {

        pageContainer.addView(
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

    // نمودار کندلی

    inner class CandleChart(
        context: android.content.Context
    ) : View(context) {

        private val paint = Paint(Paint.ANTI_ALIAS_FLAG)

        override fun onDraw(canvas: Canvas) {

            super.onDraw(canvas)

            val w = width.toFloat()
            val h = height.toFloat()

            canvas.drawColor(Color.rgb(4, 5, 10))

            paint.color = Color.rgb(40, 35, 55)
            paint.strokeWidth = dp(1).toFloat()

            for (i in 1..4) {
                val y = h * i / 5f
                canvas.drawLine(0f, y, w, y, paint)
            }

            for (i in 1..5) {
                val x = w * i / 6f
                canvas.drawLine(x, 0f, x, h, paint)
            }

            val values = listOf(
                0.72f, 0.68f, 0.76f, 0.61f,
                0.65f, 0.57f, 0.62f, 0.49f,
                0.54f, 0.43f, 0.48f, 0.35f,
                0.40f, 0.46f, 0.37f, 0.29f,
                0.34f, 0.24f, 0.31f, 0.19f,
                0.26f, 0.17f, 0.23f, 0.14f
            )

            val candleWidth = w / (values.size + 2)

            values.forEachIndexed { index, value ->

                val x = candleWidth * (index + 1)
                val center = value * h

                val rising = index % 3 != 0

                paint.color = if (rising)
                    Color.rgb(0, 235, 90)
                else
                    Color.rgb(255, 45, 65)

                paint.strokeWidth = dp(2).toFloat()

                canvas.drawLine(
                    x,
                    center - dp(17),
                    x,
                    center + dp(18),
                    paint
                )

                val top = if (rising)
                    center - dp(12)
                else
                    center - dp(5)

                val bottom = if (rising)
                    center + dp(5)
                else
                    center + dp(12)

                canvas.drawRect(
                    x - candleWidth * 0.30f,
                    top,
                    x + candleWidth * 0.30f,
                    bottom,
                    paint
                )
            }

            // خط TP نمایشی

            paint.color = Color.rgb(0, 230, 80)
            paint.strokeWidth = dp(1).toFloat()

            paint.pathEffect =
                android.graphics.DashPathEffect(
                    floatArrayOf(12f, 7f),
                    0f
                )

            canvas.drawLine(
                0f,
                h * 0.12f,
                w,
                h * 0.12f,
                paint
            )

            // خط SL نمایشی

            paint.color = Color.RED

            canvas.drawLine(
                0f,
                h * 0.90f,
                w,
                h * 0.90f,
                paint
            )

            paint.pathEffect = null
        }
    }
}
