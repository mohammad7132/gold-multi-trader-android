
package com.goldmultitrader.app

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.view.Gravity
import android.widget.*
import android.graphics.Typeface

class MainActivity : Activity() {

    private val purple = Color.rgb(145, 75, 255)
    private val backgroundColor = Color.rgb(15, 15, 25)
    private val cardColor = Color.rgb(30, 30, 45)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = backgroundColor
        window.navigationBarColor = backgroundColor

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(20, 24, 20, 20)
            setBackgroundColor(backgroundColor)
        }

        val scroll = ScrollView(this)
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        val title = TextView(this).apply {
            text = "GOLD MULTI TRADER"
            textSize = 25f
            setTextColor(Color.WHITE)
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            setPadding(0, 20, 0, 25)
        }

        content.addView(title)

        val subtitle = TextView(this).apply {
            text = "Professional MT5 Trading Assistant"
            textSize = 13f
            setTextColor(Color.LTGRAY)
            gravity = Gravity.CENTER
        }

        content.addView(subtitle)

        content.addView(createCard("ACCOUNT BALANCE", "$0.00"))
        content.addView(createCard("DAILY PROFIT", "$0.00"))
        content.addView(createCard("CONNECTION STATUS", "Not Connected"))

        val modeTitle = createTitle("TRADING MODE")
        content.addView(modeTitle)

        val modes = RadioGroup(this).apply {
            orientation = RadioGroup.HORIZONTAL
        }

        val signal = RadioButton(this).apply {
            text = "Signal"
            setTextColor(Color.WHITE)
            id = 1
        }

        val auto = RadioButton(this).apply {
            text = "Auto Trading"
            setTextColor(Color.WHITE)
            id = 2
        }

        modes.addView(signal)
        modes.addView(auto)
        modes.check(1)

        content.addView(modes)

        content.addView(createTitle("TRADING STRENGTH"))

        val strength = RadioGroup(this).apply {
            orientation = RadioGroup.VERTICAL
        }

        listOf("Conservative", "Balanced", "Aggressive").forEachIndexed { index, name ->
            val option = RadioButton(this).apply {
                text = name
                setTextColor(Color.WHITE)
                id = 10 + index
            }
            strength.addView(option)
        }

        strength.check(11)
        content.addView(strength)

        val connectButton = Button(this).apply {
            text = "CONNECT MT5 ACCOUNT"
            setBackgroundColor(purple)
            setTextColor(Color.WHITE)
            setOnClickListener {
                Toast.makeText(
                    this@MainActivity,
                    "MT5 connection is not configured yet",
                    Toast.LENGTH_LONG
                ).show()
            }
        }

        content.addView(connectButton)

        content.addView(createTitle("MARKET OVERVIEW"))

        content.addView(createCard("XAUUSD", "Waiting for live data"))
        content.addView(createCard("EURUSD", "Waiting for live data"))
        content.addView(createCard("GBPUSD", "Waiting for live data"))

        content.addView(createTitle("MARKET CHART"))

        content.addView(createCard("CHART", "Live market data not connected"))

        content.addView(createTitle("RISK MANAGEMENT"))

        content.addView(createCard("DAILY LOSS LIMIT", "Not configured"))
        content.addView(createCard("TRADING STATUS", "Ready for setup"))

        scroll.addView(content)
        root.addView(
            scroll,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        )

        setContentView(root)
    }

    private fun createTitle(text: String): TextView {
        return TextView(this).apply {
            this.text = text
            textSize = 17f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.WHITE)
            setPadding(0, 24, 0, 12)
        }
    }

    private fun createCard(label: String, value: String): LinearLayout {
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(18, 16, 18, 16)
            setBackgroundColor(cardColor)
        }

        val heading = TextView(this).apply {
            text = label
            textSize = 13f
            setTextColor(Color.LTGRAY)
        }

        val data = TextView(this).apply {
            text = value
            textSize = 20f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.WHITE)
            setPadding(0, 8, 0, 0)
        }

        card.addView(heading)
        card.addView(data)

        val params = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )

        params.setMargins(0, 12, 0, 4)
        card.layoutParams = params

        return card
    }
}
