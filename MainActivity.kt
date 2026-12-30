package com.eny.discountcalculator

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.text.Editable
import android.text.InputFilter
import android.text.TextWatcher
import android.view.Gravity
import android.view.ViewGroup
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import java.util.Locale
import kotlin.math.roundToLong

class MainActivity : Activity() {
    private lateinit var priceInput: EditText
    private lateinit var discountInput: EditText
    private lateinit var resultText: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val navy = Color.rgb(25, 43, 74)
        val blue = Color.rgb(44, 104, 190)
        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(24), dp(28), dp(24), dp(18))
            setBackgroundColor(Color.rgb(246, 248, 252))
            layoutParams = ViewGroup.LayoutParams(-1, -1)
        }

        val scroll = ScrollView(this).apply { addView(page) }
        val wrapper = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.rgb(246, 248, 252))
            addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        }

        val title = TextView(this).apply {
            text = "Eny Discount Calculator"
            textSize = 25f
            setTextColor(navy)
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            setPadding(0, dp(12), 0, dp(28))
        }
        page.addView(title)

        priceInput = makeInput("Current price")
        discountInput = makeInput("Discount percentage (0–100)")
        resultText = TextView(this).apply {
            text = "—"
            textSize = 27f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(blue)
            gravity = Gravity.CENTER
            setPadding(dp(12), dp(18), dp(12), dp(18))
            setBackgroundColor(Color.WHITE)
        }

        addLabel(page, "Current price")
        page.addView(priceInput, fieldParams())
        addLabel(page, "Discount percentage")
        page.addView(discountInput, fieldParams())
        addLabel(page, "Price after discount")
        page.addView(resultText, fieldParams())

        val spacer = TextView(this).apply { text = ""; layoutParams = LinearLayout.LayoutParams(1, dp(24)) }
        page.addView(spacer)

        val footer = TextView(this).apply {
            text = "Produced for Eny❤️"
            textSize = 14f
            setTextColor(Color.DKGRAY)
            gravity = Gravity.CENTER
            setPadding(0, dp(12), 0, dp(8))
        }
        wrapper.addView(footer)
        setContentView(wrapper)

        val watcher = object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = calculate()
            override fun afterTextChanged(s: Editable?) {}
        }
        priceInput.addTextChangedListener(watcher)
        discountInput.addTextChangedListener(watcher)
    }

    private fun makeInput(hintText: String) = EditText(this).apply {
        hint = hintText
        textSize = 18f
        inputType = android.text.InputType.TYPE_CLASS_NUMBER
        filters = arrayOf(InputFilter.LengthFilter(12))
        setSingleLine(true) 
        setPadding(dp(14), dp(12), dp(14), dp(12))
        setBackgroundColor(Color.WHITE)
    }

    private fun addLabel(parent: LinearLayout, textValue: String) {
        parent.addView(TextView(this).apply {
            text = textValue
            textSize = 15f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.rgb(65, 75, 92))
            setPadding(2, dp(12), 2, dp(7))
        })
    }

    private fun fieldParams() = LinearLayout.LayoutParams(-1, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
        bottomMargin = dp(8)
    }

    private fun calculate() {
        val price = priceInput.text.toString().toLongOrNull()
        val discount = discountInput.text.toString().toIntOrNull()
        if (price == null || discount == null || discount !in 0..100) {
            resultText.text = "—"
            return
        }
        val finalPrice = (price * (100 - discount) / 100.0).roundToLong()
        resultText.text = String.format(Locale.US, "%,d", finalPrice)
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}
