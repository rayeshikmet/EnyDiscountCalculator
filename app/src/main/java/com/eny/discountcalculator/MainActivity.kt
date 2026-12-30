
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
    private lateinit var priceWordsText: TextView
    private lateinit var resultWordsText: TextView

    private var formattingPrice = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val navy = Color.rgb(25, 43, 74)
        val blue = Color.rgb(44, 104, 190)
        val gray = Color.rgb(100, 110, 125)

        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(24), dp(28), dp(24), dp(18))
            setBackgroundColor(Color.rgb(246, 248, 252))
            layoutParams = ViewGroup.LayoutParams(-1, -1)
        }

        val scroll = ScrollView(this).apply {
            addView(page)
        }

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

        priceWordsText = makeWordsText(gray)
        resultWordsText = makeWordsText(gray)

        addLabel(page, "Current price")
        page.addView(priceInput, fieldParams())
        page.addView(priceWordsText, fieldParams())

        addLabel(page, "Discount percentage")
        page.addView(discountInput, fieldParams())

        addLabel(page, "Price after discount")
        page.addView(resultText, fieldParams())
        page.addView(resultWordsText, fieldParams())

        val spacer = TextView(this).apply {
            text = ""
            layoutParams = LinearLayout.LayoutParams(1, dp(24))
        }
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

        // Format Current Price with dot separators
        priceInput.addTextChangedListener(object : TextWatcher {

            override fun beforeTextChanged(
                s: CharSequence?, start: Int, count: Int, after: Int
            ) {}

            override fun onTextChanged(
                s: CharSequence?, start: Int, before: Int, count: Int
            ) {
                calculate()
            }

            override fun afterTextChanged(s: Editable?) {
                if (formattingPrice || s == null) return

                val original = s.toString()
                val cursor = priceInput.selectionStart.coerceAtLeast(0)
                val digitsBeforeCursor = original
                    .take(cursor)
                    .count { it.isDigit() }

                val digits = original.filter { it.isDigit() }

                val formatted = digits
                    .reversed()
                    .chunked(3)
                    .map { it.reversed() }
                    .reversed()
                    .joinToString(".")

                if (formatted != original) {
                    formattingPrice = true
                    priceInput.setText(formatted)

                    var newCursor = 0
                    var countedDigits = 0

                    while (newCursor < formatted.length &&
                        countedDigits < digitsBeforeCursor
                    ) {
                        if (formatted[newCursor].isDigit()) {
                            countedDigits++
                        }
                        newCursor++
                    }

                    priceInput.setSelection(
                        newCursor.coerceIn(0, formatted.length)
                    )
                    formattingPrice = false
                }
            }
        })

        discountInput.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(
                s: CharSequence?, start: Int, count: Int, after: Int
            ) {}

            override fun onTextChanged(
                s: CharSequence?, start: Int, before: Int, count: Int
            ) {
                calculate()
            }

            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private fun makeInput(hintText: String) = EditText(this).apply {
        hint = hintText
        textSize = 18f
        inputType = android.text.InputType.TYPE_CLASS_NUMBER
        filters = arrayOf(InputFilter.LengthFilter(15))
        setSingleLine(true)
        setPadding(dp(14), dp(12), dp(14), dp(12))
        setBackgroundColor(Color.WHITE)
    }

    private fun makeWordsText(color: Int) = TextView(this).apply {
        text = ""
        textSize = 16f
        setTextColor(color)
        gravity = Gravity.CENTER
        typeface = Typeface.DEFAULT
        setPadding(dp(8), dp(4), dp(8), dp(12))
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

    private fun fieldParams() =
        LinearLayout.LayoutParams(
            -1,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ).apply {
            bottomMargin = dp(8)
        }

    private fun calculate() {

        val priceDigits = priceInput.text.toString().filter { it.isDigit() }
        val price = priceDigits.toLongOrNull()

        val discount = discountInput.text.toString().toIntOrNull()

        // Display Current Price in Arabic words
        if (price != null) {
            priceWordsText.text =
                "${numberToArabicWords(price)} مرة أحبك"
        } else {
            priceWordsText.text = ""
        }

        if (price == null || discount == null || discount !in 0..100) {
            resultText.text = "—"
            resultWordsText.text = ""
            return
        }

        val finalPrice =
            (price * (100 - discount) / 100.0).roundToLong()

        // Display final price with dot separators
        resultText.text = formatWithDots(finalPrice)

        // Display final price in Arabic words
        resultWordsText.text =
            "${numberToArabicWords(finalPrice)} حبي لك لا خصم فيه"
    }

    private fun formatWithDots(number: Long): String {
        return String.format(Locale.US, "%,d", number)
            .replace(",", ".")
    }

    private fun numberToArabicWords(number: Long): String {

        if (number == 0L) return "صفر"

        if (number < 0L) return "سالب ${numberToArabicWords(-number)}"

        val scales = listOf(
            Triple(1_000_000_000L, "مليار", "ملياران") to "مليارات",
            Triple(1_000_000L, "مليون", "مليونان") to "ملايين",
            Triple(1_000L, "ألف", "ألفان") to "آلاف"
        )

        var remaining = number
        val parts = mutableListOf<String>()

        for ((scaleInfo, plural) in scales) {

            val (scale, singular, dual) = scaleInfo
            val group = remaining / scale

            if (group > 0) {

                val groupWords = when (group) {
                    1L -> singular
                    2L -> dual
                    in 3L..10L ->
                        "${underThousand(group)} $plural"
                    else ->
                        "${underThousand(group)} ${singular}ًا"
                }

                parts.add(groupWords)
                remaining %= scale
            }
        }

        if (remaining > 0) {
            parts.add(underThousand(remaining))
        }

        return parts.joinToString(" و ")
    }

    private fun underThousand(number: Long): String {

        val units = arrayOf(
            "", "واحد", "اثنان", "ثلاثة", "أربعة",
            "خمسة", "ستة", "سبعة", "ثمانية", "تسعة",
            "عشرة", "أحد عشر", "اثنا عشر", "ثلاثة عشر",
            "أربعة عشر", "خمسة عشر", "ستة عشر",
            "سبعة عشر", "ثمانية عشر", "تسعة عشر"
        )

        val tens = arrayOf(
            "", "", "عشرون", "ثلاثون", "أربعون",
            "خمسون", "ستون", "سبعون", "ثمانون", "تسعون"
        )

        val hundreds = arrayOf(
            "", "مائة", "مئتان", "ثلاثمائة",
            "أربعمائة", "خمسمائة", "ستمائة",
            "سبعمائة", "ثمانمائة", "تسعمائة"
        )

        var n = number.toInt()
        val parts = mutableListOf<String>()

        val hundred = n / 100
        if (hundred > 0) {
            parts.add(hundreds[hundred])
            n %= 100
        }

        if (n in 1..19) {
            parts.add(units[n])
        } else if (n >= 20) {
            val unit = n % 10
            val ten = n / 10

            if (unit > 0) {
                parts.add(units[unit])
            }

            parts.add(tens[ten])
        }

        return parts.joinToString(" و ")
    }

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()
}
