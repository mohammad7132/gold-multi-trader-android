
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

    private val purple = Color.rgb(145, 75, 255)
    private val bg = Color.rgb(15, 12, 25)
    private val white = Color.rgb(31, 25, 45)
    private val dark = Color.rgb(245, 240, 255)
    private val gray = Color.rgb(170, 155, 190)
    private val green = Color.rgb(40, 210, 145)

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
    private var currentPage = "خانه"

    private lateinit var brokerManager: BrokerManager
    private lateinit var pageContainer: LinearLayout
    private lateinit var nav: LinearLayout
    private lateinit var chart: CandleChart
    private lateinit var chartTitle: TextView
    private lateinit var scannerStatus: TextView
    private lateinit var scannerResults: LinearLayout
    private lateinit var brokerStatus: TextView
    private lateinit var brokerList: LinearLayout

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        brokerManager = BrokerManager(this)

        window.statusBarColor = bg
        window.navigationBarColor = bg
        window.decorView.systemUiVisibility = 0

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(bg)
        }

        pageContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutDirection = View.LAYOUT_DIRECTION_RTL
        }

        root.addView(
            pageContainer,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        )

        buildBottomNavigation()
        root.addView(nav)

        setContentView(root)
        showPage("خانه")
    }

    // ---------------- DESIGN HELPERS ----------------

    private fun rounded(
        color: Int,
        radius: Int
    ): GradientDrawable {
        return GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(radius).toFloat()
        }
    }

    private fun glossyPurple(radius: Int = 16): GradientDrawable {
        return GradientDrawable(
            GradientDrawable.Orientation.TOP_BOTTOM,
            intArrayOf(
                Color.rgb(215, 175, 255),
                Color.rgb(165, 95, 255),
                Color.rgb(112, 48, 215),
                Color.rgb(72, 30, 145)
            )
        ).apply {
            cornerRadius = dp(radius).toFloat()
            setStroke(dp(1), Color.rgb(225, 195, 255))
        }
    }

    private fun glossyCard(): GradientDrawable {
        return GradientDrawable(
            GradientDrawable.Orientation.TOP_BOTTOM,
            intArrayOf(
                Color.rgb(48, 36, 68),
                Color.rgb(29, 23, 43)
            )
        ).apply {
            cornerRadius = dp(18).toFloat()
            setStroke(dp(1), Color.rgb(91, 62, 130))
        }
    }

    private fun button(label: String): Button {
        return Button(this).apply {
            text = label
            setTextColor(Color.WHITE)
            textSize = 14f
            background = glossyPurple(15)
            isAllCaps = false
            elevation = dp(7).toFloat()
            stateListAnimator = null
            setPadding(dp(12), dp(8), dp(12), dp(8))
            minimumHeight = dp(48)
        }
    }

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

    private fun infoCard(
        title: String,
        value: String,
        description: String
    ): LinearLayout {

        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = glossyCard()
            elevation = dp(5).toFloat()
            setPadding(dp(14), dp(12), dp(14), dp(12))
        }

        card.addView(text(title, 12f, gray))
        card.addView(text(value, 21f, Color.rgb(190, 135, 255), true))
        card.addView(text(description, 10f, gray))

        return card
    }

    // ---------------- PAGE NAVIGATION ----------------

    private fun showPage(page: String) {
        currentPage = page
        pageContainer.removeAllViews()

        val scroll = ScrollView(this)

        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutDirection = View.LAYOUT_DIRECTION_RTL
            setPadding(dp(16), dp(12), dp(16), dp(20))
        }

        addHeader(content)

        when (page) {
            "خانه" -> buildHomePage(content)
            "نمودار" -> buildChartPage(content)
            "اسکن" -> buildScannerPage(content)
            "حساب" -> buildAccountPage(content)
        }

        scroll.addView(content)

        pageContainer.addView(
            scroll,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.MATCH_PARENT
            )
        )

        updateNavigation()
    }

    private fun addHeader(content: LinearLayout) {

        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            layoutDirection = View.LAYOUT_DIRECTION_RTL
            setPadding(0, dp(8), 0, dp(18))
        }

        val logo = text("🐂", 30f, dark, true)

        val heading = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(10), 0, 0, 0)
        }

        heading.addView(text("گلد مولتی تریدر", 20f, dark, true))
        heading.addView(text("دستیار هوشمند معاملات MT5", 11f, gray))

        header.addView(logo)
        header.addView(heading)

        header.addView(
            text("● آزمایشی", 11f, green).apply {
                gravity = Gravity.CENTER
            },
            LinearLayout.LayoutParams(0, dp(40), 1f)
        )

        content.addView(header)
    }

    // ---------------- HOME PAGE ----------------

    private fun buildHomePage(content: LinearLayout) {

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
                "اتصال واقعی MT5 هنوز در مرحله توسعه است",
                Toast.LENGTH_LONG
            ).show()
        }

        content.addView(connect)

        content.addView(sectionTitle("حالت معامله"))

        val modes = RadioGroup(this).apply {
            orientation = RadioGroup.HORIZONTAL
            layoutDirection = View.LAYOUT_DIRECTION_RTL
            setPadding(dp(8), dp(8), dp(8), dp(8))
            background = glossyCard()
        }

        val signal = RadioButton(this).apply {
            id = 101
            text = "سیگنال"
            textSize = 13f
            setTextColor(dark)
            buttonTintList = android.content.res.ColorStateList.valueOf(purple)
        }

        val auto = RadioButton(this).apply {
            id = 102
            text = "معامله خودکار"
            textSize = 13f
            setTextColor(dark)
            buttonTintList = android.content.res.ColorStateList.valueOf(purple)
        }

        modes.addView(signal)
        modes.addView(auto)
        modes.check(101)
        content.addView(modes)

        content.addView(sectionTitle("قدرت معاملات"))

        val strength = RadioGroup(this).apply {
            orientation = RadioGroup.HORIZONTAL
            layoutDirection = View.LAYOUT_DIRECTION_RTL
            setPadding(dp(8), dp(8), dp(8), dp(8))
            background = glossyCard()
        }

        listOf("محافظه‌کار", "متعادل", "تهاجمی")
            .forEachIndexed { index, name ->

                val radio = RadioButton(this).apply {
                    id = 200 + index
                    text = name
                    textSize = 11f
                    setTextColor(dark)
                    buttonTintList =
                        android.content.res.ColorStateList.valueOf(purple)
                }

                strength.addView(radio)
            }

        strength.check(201)
        content.addView(strength)

        content.addView(sectionTitle("مدیریت ریسک"))

        val risk = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = glossyCard()
            elevation = dp(5).toFloat()
            setPadding(dp(14), dp(14), dp(14), dp(14))
        }

        risk.addView(text("ریسک هر معامله: ۱٪", 14f, dark, true))
        risk.addView(text("حد ضرر روزانه: ۳٪", 13f, gray))
        risk.addView(text("توقف پس از ۳ ضرر متوالی", 13f, gray))
        risk.addView(
            text("مدیریت ریسک مشترک بین بازارها", 13f, purple)
        )

        content.addView(risk)

        content.addView(sectionTitle("معاملات باز"))

        content.addView(
            infoCard(
                "وضعیت معاملات",
                "۰ معامله",
                "اطلاعات زنده پس از اتصال MT5 نمایش داده می‌شود"
            )
        )

        content.addView(
            text(
                "برای مدیریت بروکرها وارد بخش حساب شو.",
                12f,
                gray
            ).apply {
                gravity = Gravity.CENTER
                setPadding(0, dp(20), 0, dp(10))
            }
        )
    }

    // ---------------- CHART PAGE ----------------

    private fun buildChartPage(content: LinearLayout) {

        content.addView(sectionTitle("انتخاب بازار معاملاتی"))

        val symbolNames = symbols.map {
            "${it.first}  |  ${it.second}"
        }

        val spinner = Spinner(this).apply {
            adapter = ArrayAdapter(
                this@MainActivity,
                android.R.layout.simple_spinner_dropdown_item,
                symbolNames
            )
            background = glossyCard()
        }

        val initialPosition = symbols.indexOfFirst {
            it.first == selectedSymbol
        }.coerceAtLeast(0)

        spinner.setSelection(initialPosition)
        content.addView(spinner)

        content.addView(sectionTitle("نمودار بازار"))

        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = glossyCard()
            elevation = dp(5).toFloat()
            setPadding(dp(12), dp(14), dp(12), dp(14))
        }

        chartTitle = text(
            "$selectedSymbol | نمودار بازار",
            15f,
            dark,
            true
        )

        card.addView(chartTitle)

        card.addView(
            text(
                "نمودار نمونه؛ هنوز به قیمت زنده MT5 متصل نیست",
                11f,
                gray
            )
        )

        chart = CandleChart(this)
        chart.setSymbol(selectedSymbol)
        chart.setTimeframe(selectedFrame)

        card.addView(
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
                    setPadding(dp(7), dp(9), dp(7), dp(9))
                    setTextColor(
                        if (frame == selectedFrame) white
                        else gray
                    )
                    background = if (frame == selectedFrame) {
                        glossyPurple(8)
                    } else {
                        rounded(white, 8)
                    }
                    elevation = dp(3).toFloat()
                }

                item.setOnClickListener {

                    timeframeButtons.forEach {
                        it.setTextColor(gray)
                        it.background = rounded(white, 8)
                        it.elevation = 0f
                    }

                    item.setTextColor(Color.WHITE)
                    item.background = glossyPurple(8)
                    item.elevation = dp(3).toFloat()

                    selectedFrame = frame
                    chart.setTimeframe(frame)
                }

                timeframeButtons.add(item)

                timeframes.addView(
                    item,
                    LinearLayout.LayoutParams(0, dp(36), 1f).apply {
                        marginStart = dp(2)
                        marginEnd = dp(2)
                    }
                )
            }

        card.addView(timeframes)
        content.addView(card)

        spinner.onItemSelectedListener =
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
                        "${symbols[position].first} | ${symbols[position].second}"
                    chart.setSymbol(selectedSymbol)
                }
            }

        content.addView(
            text(
                "قیمت‌ها و کندل‌های این نسخه نمایشی هستند و قیمت زنده نیستند.",
                12f,
                gray
            ).apply {
                setPadding(0, dp(12), 0, dp(8))
            }
        )
    }

    // ---------------- SCANNER PAGE ----------------

    private fun buildScannerPage(content: LinearLayout) {

        content.addView(sectionTitle("اسکنر هوشمند بازار"))

        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = glossyCard()
            elevation = dp(5).toFloat()
            setPadding(dp(14), dp(14), dp(14), dp(14))
        }

        card.addView(
            text("SMART MARKET SCANNER", 15f, purple, true)
        )

        card.addView(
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

            row.addView(text("در انتظار داده", 11f, gray))

            scannerResults.addView(row)

            val divider = View(this).apply {
                setBackgroundColor(Color.rgb(70, 55, 90))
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

        card.addView(scanButton)
        card.addView(scannerStatus)
        card.addView(scannerResults)

        content.addView(card)
    }

    // ---------------- ACCOUNT PAGE ----------------

    private fun buildAccountPage(content: LinearLayout) {

        content.addView(sectionTitle("مدیریت بروکرها و حساب‌ها"))

        content.addView(
            text(
                "اطلاعات بروکرها و سرورهای MT5 در این قسمت مدیریت می‌شوند.",
                12f,
                gray
            )
        )

        content.addView(buildBrokerSection())
    }

    private fun buildBrokerSection(): LinearLayout {

        val section = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = glossyCard()
            elevation = dp(5).toFloat()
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

        if (!::brokerStatus.isInitialized ||
            !::brokerList.isInitialized) return

        val active = brokerManager.getActiveBroker()

        brokerStatus.text = if (active == null) {
            "بروکر فعال: انتخاب نشده"
        } else {
            "بروکر فعال: ${active.brokerName} | ${active.serverName}"
        }

        brokerList.removeAllViews()

        val brokers = brokerManager.getAllBrokers()

        if (brokers.isEmpty()) {
            brokerList.addView(
                text(
                    "هنوز بروکری اضافه نشده است.",
                    12f,
                    gray
                )
            )
        }

        brokers.forEach { broker ->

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
                setBackgroundColor(Color.rgb(70, 55, 90))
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
            setTextColor(dark)
            setHintTextColor(gray)
        }

        val serverName = EditText(this).apply {
            hint = "نام سرور MT5"
            setTextColor(dark)
            setHintTextColor(gray)
        }

        val accountLabel = EditText(this).apply {
            hint = "عنوان حساب، مثلاً حساب دمو"
            setTextColor(dark)
            setHintTextColor(gray)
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
            setTextColor(dark)
            setHintTextColor(gray)
        }

        val brokerSymbol = EditText(this).apply {
            hint = "نماد بروکر، مثلاً XAUUSD.a"
            setTextColor(dark)
            setHintTextColor(gray)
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

    // ---------------- BOTTOM NAVIGATION ----------------

    private fun buildBottomNavigation() {

        nav = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            layoutDirection = View.LAYOUT_DIRECTION_RTL
            background = rounded(white, 18)
            setPadding(dp(5), dp(7), dp(5), dp(7))
            elevation = dp(12).toFloat()
        }

        listOf(
            "خانه" to "⌂",
            "نمودار" to "▥",
            "اسکن" to "⌕",
            "حساب" to "♙"
        ).forEach { item ->

            val navText = TextView(this).apply {
                text = "${item.second}\n${item.first}"
                textSize = 12f
                gravity = Gravity.CENTER
                setTextColor(gray)
                setPadding(dp(3), dp(5), dp(3), dp(5))
                isClickable = true
                background = rounded(white, 12)
            }

            navText.setOnClickListener {
                showPage(item.first)
            }

            nav.addView(
                navText,
                LinearLayout.LayoutParams(0, dp(52), 1f).apply {
                    marginStart = dp(3)
                    marginEnd = dp(3)
                }
            )
        }
    }

    private fun updateNavigation() {

        if (!::nav.isInitialized) return

        for (i in 0 until nav.childCount) {

            val item = nav.getChildAt(i) as TextView
            val name = item.text.toString().substringAfter("\n")

            if (name == currentPage) {
                item.setTextColor(Color.WHITE)
                item.background = glossyPurple(12)
                item.elevation = dp(5).toFloat()
                item.typeface = Typeface.DEFAULT_BOLD
            } else {
                item.setTextColor(gray)
                item.background = rounded(white, 12)
                item.elevation = 0f
                item.typeface = Typeface.DEFAULT
            }
        }
    }

    // ---------------- SAMPLE CANDLE CHART ----------------

    inner class CandleChart(
        context: android.content.Context
    ) : View(context) {

        private val paint = Paint(Paint.ANTI_ALIAS_FLAG)

        private var frame = "M5"
        private var symbol = "XAUUSD"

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

        fun setTimeframe(value: String) {
            frame = value
            invalidate()
        }

        fun setSymbol(value: String) {
            symbol = value
            invalidate()
        }

        override fun onDraw(canvas: Canvas) {
            super.onDraw(canvas)

            val w = width.toFloat()
            val h = height.toFloat()

            if (w <= 0f || h <= 0f) return

            paint.color = Color.rgb(65, 53, 82)
            paint.strokeWidth = 1f

            for (i in 1..4) {
                val y = h * i / 5f
                canvas.drawLine(0f, y, w, y, paint)
            }

            val candles = datasets[frame] ?: datasets["M5"]!!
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
                    Color.rgb(40, 210, 145)
                } else {
                    Color.rgb(245, 75, 105)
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
