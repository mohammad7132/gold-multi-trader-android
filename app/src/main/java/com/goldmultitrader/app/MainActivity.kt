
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
    private val bg = Color.rgb(247, 246, 251)
    private val white = Color.WHITE
    private val dark = Color.rgb(35, 32, 48)
    private val gray = Color.rgb(125, 121, 139)
    private val green = Color.rgb(28, 165, 112)

    private val symbols = listOf(
        "XAUUSD" to "طلا",
        "EURUSD" to "یورو / دلار",
        "GBPUSD" to "پوند / دلار",
        "NAS100" to "نزدک",
        "USDJPY" to "دلار / ین",
        "GBPJPY" to "پوند / ین",
        "AUDUSD" to "دلار استرالیا",
        "US30" to "داوجونز",
        "US500" to "اس‌اندپی ۵۰۰"
    )

    private var selectedSymbol = "XAUUSD"
    private var selectedFrame = "M5"

    private lateinit var chart: CandleChart
    private lateinit var chartTitle: TextView
    private lateinit var scannerStatus: TextView
    private lateinit var scannerResults: LinearLayout

    private lateinit var brokerManager: BrokerManager
    private lateinit var brokerStatus: TextView
    private lateinit var brokerList: LinearLayout

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        brokerManager = BrokerManager(this)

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

        // HEADER
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            layoutDirection = View.LAYOUT_DIRECTION_RTL
            setPadding(0, dp(8), 0, dp(18))
        }

        val logo = TextView(this).apply {
            text = "🐂"
            textSize = 32f
        }

        val heading = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(10), 0, 0, 0)
        }

        heading.addView(text("گلد مولتی تریدر", 21f, dark, true))
        heading.addView(text("دستیار هوشمند معاملات MT5", 12f, gray))

        header.addView(logo)
        header.addView(heading)

        header.addView(
            text("● آزمایشی", 11f, green).apply {
                gravity = Gravity.CENTER
            },
            LinearLayout.LayoutParams(0, dp(40), 1f)
        )

        content.addView(header)

        // ACCOUNT SUMMARY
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

        // CONNECTION
        content.addView(sectionTitle("وضعیت اتصال"))

        content.addView(
            infoCard(
                "اتصال به متاتریدر ۵",
                "متصل نیست",
                "اتصال واقعی هنوز راه‌اندازی نشده است"
            )
        )

        val connect = button("اتصال حساب MT5")

        connect.setOnClickListener {
            Toast.makeText(
                this,
                "اتصال MT5 در مرحله توسعه است",
                Toast.LENGTH_LONG
            ).show()
        }

        content.addView(connect)

        // MULTI BROKER
        content.addView(buildBrokerSection())

        // SYMBOL SELECTION
        content.addView(sectionTitle("انتخاب بازار معاملاتی"))

        val symbolNames = symbols.map {
            "${it.first}  |  ${it.second}"
        }

        val symbolSpinner = Spinner(this).apply {
            adapter = ArrayAdapter(
                this@MainActivity,
                android.R.layout.simple_spinner_dropdown_item,
                symbolNames
            )
            background = rounded(white, 14)
        }

        symbolSpinner.setSelection(0)

        symbolSpinner.onItemSelectedListener =
            object : AdapterView.OnItemSelectedListener {

                override fun onNothingSelected(parent: AdapterView<*>?) {}

                override fun onItemSelected(
                    parent: AdapterView<*>?,
                    view: View?,
                    position: Int,
                    id: Long
                ) {
                    selectedSymbol = symbols[position].first
                    chartTitle.text =
                        "$selectedSymbol  |  ${symbols[position].second}"

                    chart.setSymbol(selectedSymbol)

                    scannerStatus.text =
                        "بازار انتخاب شد؛ منتظر داده زنده MT5"
                }
            }

        content.addView(symbolSpinner)

        // SCANNER
        content.addView(sectionTitle("اسکنر هوشمند بازار"))

        val scannerCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = rounded(white, 18)
            setPadding(dp(14), dp(14), dp(14), dp(14))
        }

        scannerCard.addView(
            text("SMART MARKET SCANNER", 15f, purple, true)
        )

        scannerCard.addView(
            text("بررسی هم‌زمان ۹ بازار معاملاتی", 12f, gray)
        )

        val scanButton = button("شروع اسکن بازارها")

        scannerStatus = text(
            "اسکن زنده پس از اتصال MT5 فعال می‌شود",
            12f,
            gray
        )

        scannerResults = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(0, dp(8), 0, 0)
        }

        symbols.forEach { symbol ->

            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(0, dp(7), 0, dp(7))
            }

            row.addView(
                text(symbol.first, 13f, dark, true),
                LinearLayout.LayoutParams(0, dp(35), 1f)
            )

            row.addView(
                text("در انتظار داده", 11f, gray)
            )

            scannerResults.addView(row)

            val divider = View(this).apply {
                setBackgroundColor(bg)
            }

            scannerResults.addView(
                divider,
                LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    dp(1)
                )
            )
        }

        scanButton.setOnClickListener {
            scannerStatus.text =
                "برای تحلیل واقعی، ابتدا باید فید قیمت MT5 متصل شود."

            Toast.makeText(
                this,
                "اسکنر آماده است؛ داده زنده هنوز متصل نیست",
                Toast.LENGTH_LONG
            ).show()
        }

        scannerCard.addView(scanButton)
        scannerCard.addView(scannerStatus)
        scannerCard.addView(scannerResults)

        content.addView(scannerCard)

        // TRADING MODE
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

        // TRADING STRENGTH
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

        // CHART
        content.addView(sectionTitle("نمودار بازار"))

        val chartCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = rounded(white, 18)
            setPadding(dp(12), dp(14), dp(12), dp(14))
        }

        chartTitle = text(
            "XAUUSD | طلا / دلار",
            15f,
            dark,
            true
        )

        chartCard.addView(chartTitle)

        chartCard.addView(
            text(
                "نمودار نمونه؛ هنوز به قیمت زنده متصل نیست",
                11f,
                gray
            )
        )

        chart = CandleChart(this)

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

                    selectedFrame = frame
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

        timeframeButtons[1].performClick()

        content.addView(chartCard)

        // RISK
        content.addView(sectionTitle("مدیریت ریسک"))

        val risk = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = rounded(white, 18)
            setPadding(dp(14), dp(14), dp(14), dp(14))
        }

        risk.addView(text("ریسک هر معامله: ۱٪", 14f, dark, true))
        risk.addView(text("حد ضرر روزانه: ۳٪", 13f, gray))
        risk.addView(text("توقف پس از ۳ ضرر متوالی", 13f, gray))
        risk.addView(text("مدیریت ریسک مشترک بین بازارها", 13f, purple))

        content.addView(risk)

        // TRADE MANAGEMENT
        content.addView(sectionTitle("مدیریت معاملات"))

        content.addView(
            infoCard(
                "وضعیت معاملات باز",
                "۰ معامله",
                "اتصال MT5 هنوز برقرار نشده است"
            )
        )

        content.addView(
            text(
                "Gold Multi Trader | نسخه چندبازاره",
                11f,
                gray
            ).apply {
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

        // BOTTOM NAVIGATION
        val nav = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setBackgroundColor(white)
            setPadding(dp(4), dp(10), dp(4), dp(10))
        }

        listOf("خانه", "نمودار", "اسکن", "حساب")
            .forEach { item ->

                val navText = TextView(this).apply {
                    text = item
                    textSize = 12f
                    setTextColor(purple)
                    gravity = Gravity.CENTER
                }

                nav.addView(
                    navText,
                    LinearLayout.LayoutParams(0, dp(38), 1f)
                )
            }

        root.addView(nav)

        setContentView(root)
    }

    // MULTI BROKER SECTION

    private fun buildBrokerSection(): LinearLayout {

        val section = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        section.addView(sectionTitle("مدیریت بروکرهای MT5"))

        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = rounded(white, 18)
            setPadding(dp(14), dp(14), dp(14), dp(14))
        }

        brokerStatus = text(
            "بروکر فعال: انتخاب نشده",
            14f,
            purple,
            true
        )

        brokerList = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        val addButton = button("افزودن بروکر جدید")
        val mappingButton = button("تنظیم نام نمادهای بروکر فعال")

        addButton.setOnClickListener {
            showAddBrokerDialog()
        }

        mappingButton.setOnClickListener {
            showSymbolMappingDialog()
        }

        card.addView(brokerStatus)
        card.addView(brokerList)
        card.addView(addButton)
        card.addView(mappingButton)

        section.addView(card)

        refreshBrokerSection()

        return section
    }

    private fun refreshBrokerSection() {

        val active = brokerManager.getActiveBroker()

        brokerStatus.text = if (active == null) {
            "بروکر فعال: انتخاب نشده"
        } else {
            "بروکر فعال: ${active.brokerName} | ${active.serverName}"
        }

        brokerList.removeAllViews()

        brokerManager.getAllBrokers().forEach { broker ->

            val item = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(0, dp(10), 0, dp(10))
            }

            item.addView(
                text(
                    "${broker.brokerName} | ${broker.accountLabel}",
                    14f,
                    dark,
                    true
                )
            )

            item.addView(
                text("سرور: ${broker.serverName}", 11f, gray)
            )

            val selectButton = button("انتخاب این بروکر")

            selectButton.setOnClickListener {

                if (brokerManager.setActiveBroker(broker.id)) {
                    refreshBrokerSection()

                    Toast.makeText(
                        this,
                        "بروکر فعال تغییر کرد",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }

            item.addView(selectButton)

            val deleteButton = button("حذف بروکر")

            deleteButton.setOnClickListener {

                android.app.AlertDialog.Builder(this)
                    .setTitle("حذف بروکر")
                    .setMessage("آیا از حذف ${broker.brokerName} مطمئنی؟")
                    .setNegativeButton("انصراف", null)
                    .setPositiveButton("حذف") { _, _ ->

                        brokerManager.removeBroker(broker.id)
                        refreshBrokerSection()
                    }
                    .show()
            }

            item.addView(deleteButton)
            brokerList.addView(item)

            val divider = View(this).apply {
                setBackgroundColor(bg)
            }

            brokerList.addView(
                divider,
                LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    dp(1)
                )
            )
        }
    }

    private fun showAddBrokerDialog() {

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(10), dp(20), 0)
        }

        val brokerName = EditText(this).apply {
            hint = "نام بروکر، مثلاً MetaGold"
        }

        val serverName = EditText(this).apply {
            hint = "نام سرور MT5"
        }

        val accountLabel = EditText(this).apply {
            hint = "عنوان حساب، مثلاً حساب دمو"
        }

        layout.addView(brokerName)
        layout.addView(serverName)
        layout.addView(accountLabel)

        android.app.AlertDialog.Builder(this)
            .setTitle("افزودن بروکر")
            .setView(layout)
            .setNegativeButton("انصراف", null)
            .setPositiveButton("ذخیره") { _, _ ->

                val name = brokerName.text.toString().trim()
                val server = serverName.text.toString().trim()
                val label = accountLabel.text.toString().trim()

                if (name.isBlank()) {
                    Toast.makeText(
                        this,
                        "نام بروکر را وارد کن",
                        Toast.LENGTH_SHORT
                    ).show()
                    return@setPositiveButton
                }

                val broker = BrokerProfile(
                    brokerName = name,
                    serverName = server,
                    accountLabel = label
                )

                if (brokerManager.addBroker(broker)) {
                    refreshBrokerSection()

                    Toast.makeText(
                        this,
                        "بروکر ذخیره شد",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
            .show()
    }

    private fun showSymbolMappingDialog() {

        val broker = brokerManager.getActiveBroker()

        if (broker == null) {
            Toast.makeText(
                this,
                "ابتدا یک بروکر انتخاب کن",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(10), dp(20), 0)
        }

        val standardSymbol = EditText(this).apply {
            hint = "نماد استاندارد، مثلاً XAUUSD"
        }

        val brokerSymbol = EditText(this).apply {
            hint = "نماد بروکر، مثلاً XAUUSD.a"
        }

        layout.addView(standardSymbol)
        layout.addView(brokerSymbol)

        android.app.AlertDialog.Builder(this)
            .setTitle("تنظیم نماد برای ${broker.brokerName}")
            .setView(layout)
            .setNegativeButton("انصراف", null)
            .setPositiveButton("ذخیره") { _, _ ->

                val standard = standardSymbol.text
                    .toString().trim().uppercase()

                val actual = brokerSymbol.text
                    .toString().trim()

                if (standard.isBlank() || actual.isBlank()) {
                    Toast.makeText(
                        this,
                        "هر دو نماد را وارد کن",
                        Toast.LENGTH_SHORT
                    ).show()
                    return@setPositiveButton
                }

                val saved = brokerManager.setSymbolMapping(
                    broker.id,
                    standard,
                    actual
                )

                Toast.makeText(
                    this,
                    if (saved) "تطبیق نماد ذخیره شد"
                    else "ذخیره ناموفق بود",
                    Toast.LENGTH_SHORT
                ).show()
            }
            .show()
    }

    // UI HELPERS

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

            if (bold) typeface = Typeface.DEFAULT_BOLD

            gravity = Gravity.CENTER_VERTICAL
            layoutDirection = View.LAYOUT_DIRECTION_RTL
            setPadding(0, dp(3), 0, dp(3))
        }
    }

    private fun sectionTitle(value: String): TextView {
        return text(value, 16f, dark, true).apply {
            setPadding(0, dp(20), 0, dp(10))
        }
    }

    private fun rounded(
        color: Int,
        radius: Int
    ): GradientDrawable {

        return GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(radius).toFloat()
        }
    }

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

    // SAMPLE CANDLE CHART

    inner class CandleChart(
        context: android.content.Context
    ) : View(context) {

        private val paint = Paint(Paint.ANTI_ALIAS_FLAG)

        private var selectedFrame = "M5"
        private var selectedSymbol = "XAUUSD"

        private val datasets = mapOf(
            "M1" to listOf(
                .45f,.50f,.42f,.55f,.52f,
                .60f,.57f,.48f,.53f,.62f,
                .58f,.68f,.63f,.72f,.66f,
                .75f,.70f,.78f,.73f,.82f
            ),
            "M5" to listOf(
                .55f,.52f,.58f,.48f,.50f,
                .45f,.53f,.57f,.49f,.60f,
                .56f,.65f,.61f,.58f,.69f,
                .73f,.67f,.76f,.72f,.80f
            ),
            "M15" to listOf(
                .70f,.66f,.62f,.68f,.60f,
                .57f,.63f,.55f,.59f,.65f,
                .61f,.70f,.74f,.68f,.77f,
                .72f,.80f,.76f,.83f,.79f
            ),
            "M30" to listOf(
                .42f,.48f,.45f,.52f,.56f,
                .50f,.58f,.54f,.62f,.59f,
                .65f,.61f,.68f,.72f,.66f,
                .75f,.71f,.78f,.74f,.82f
            ),
            "H1" to listOf(
                .60f,.55f,.58f,.50f,.54f,
                .48f,.52f,.57f,.62f,.58f,
                .65f,.61f,.69f,.66f,.72f,
                .68f,.75f,.71f,.79f,.83f
            ),
            "H4" to listOf(
                .35f,.40f,.38f,.45f,.42f,
                .50f,.47f,.54f,.51f,.58f,
                .55f,.62f,.59f,.66f,.63f,
                .70f,.67f,.74f,.71f,.78f
            )
        )

        fun setTimeframe(frame: String) {
            selectedFrame = frame
            invalidate()
        }

        fun setSymbol(symbol: String) {
            selectedSymbol = symbol
            invalidate()
        }

        override fun onDraw(canvas: Canvas) {
            super.onDraw(canvas)

            val w = width.toFloat()
            val h = height.toFloat()

            if (w <= 0f || h <= 0f) return

            paint.color = Color.rgb(238, 235, 245)
            paint.strokeWidth = 1f

            for (i in 1..4) {
                val y = h * i / 5f
                canvas.drawLine(0f, y, w, y, paint)
            }

            val candles =
                datasets[selectedFrame] ?: datasets["M5"]!!

            val step = w / (candles.size + 1)

            candles.forEachIndexed { index, close ->

                val open = if (index == 0) {
                    .48f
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

                canvas.drawLine(x, high, x, low, paint)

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
