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
    private lateinit var amountWordsText: TextView
    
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
        amountWordsText = TextView(this).apply {
    text = ""
    textSize = 18f
    setTextColor(navy)
    gravity = Gravity.CENTER
    typeface = Typeface.DEFAULT_BOLD
    setPadding(dp(12), dp(4), dp(12), dp(18))
}
page.addView(amountWordsText, fieldParams())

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
        amountWordsText.text = ""
        return
    }

    val finalPrice = (price * (100 - discount) / 100.0).roundToLong()

    resultText.text = String.format(
        Locale.US,
        "%,d",
        finalPrice
    ).replace(',', '.')

    amountWordsText.text = numberToArabicWords(finalPrice)
}    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
private fun numberToArabicWords(number: Long): String {
    if (number == 0L) return "صفر"
    if (number < 0L) return "سالب " + numberToArabicWords(-number)

    val units = listOf(
        "", "ألف", "مليون", "مليار"
    )

    val pluralUnits = listOf(
        "", "آلاف", "ملايين", "مليارات"
    )

    val dualUnits = listOf(
        "", "ألفان", "مليونان", "ملياران"
    )

    var remaining = number
    var groupIndex = 0
    val parts = mutableListOf<String>()

    while (remaining > 0) {
        val group = (remaining % 1000).toInt()

        if (group > 0) {
            val words = groupToArabic(group)

            val groupWords = when {
                groupIndex == 0 -> words
                group == 1 -> units[groupIndex]
                group == 2 -> dualUnits[groupIndex]
                group in 3..10 ->
                    "$words ${pluralUnits[groupIndex]}"
                else ->
                    "$words ${units[groupIndex]}ًا"
            }

            parts.add(0, groupWords)
        }

        remaining /= 1000
        groupIndex++
    }

    return parts.joinToString(" و")
}

private fun groupToArabic(number: Int): String {
    val ones = arrayOf(
        "", "واحد", "اثنان", "ثلاثة", "أربعة",
        "خمسة", "ستة", "سبعة", "ثمانية", "تسعة"
    )

    val teens = arrayOf(
        "عشرة", "أحد عشر", "اثنا عشر", "ثلاثة عشر",
        "أربعة عشر", "خمسة عشر", "ستة عشر",
        "سبعة عشر", "ثمانية عشر", "تسعة عشر"
    )

    val tens = arrayOf(
        "", "", "عشرون", "ثلاثون", "أربعون",
        "خمسون", "ستون", "سبعون", "ثمانون", "تسعون"
    )

    val hundreds = arrayOf(
        "", "مائة", "مائتان", "ثلاثمائة", "أربعمائة",
        "خمسمائة", "ستمائة", "سبعمائة",
        "ثمانمائة", "تسعمائة"
    )

    val parts = mutableListOf<String>()

    val h = number / 100
    val r = number % 100

    if (h > 0) {
        parts.add(hundreds[h])
    }

    if (r in 1..9) {
        parts.add(ones[r])
    } else if (r in 10..19) {
        parts.add(teens[r - 10])
    } else if (r >= 20) {
        val unit = r % 10
        val ten = r / 10

        if (unit > 0) {
            parts.add(ones[unit])
        }

        parts.add(tens[ten])
    }

    return parts.joinToString(" و")
}
}
