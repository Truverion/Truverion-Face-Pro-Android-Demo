package tech.truverion.face

import android.content.Context
import android.content.DialogInterface
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.Typeface
import android.text.TextUtils
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.RippleDrawable
import android.view.View
import android.view.ViewGroup.LayoutParams.MATCH_PARENT
import android.view.ViewGroup.LayoutParams.WRAP_CONTENT
import android.os.Bundle
import android.text.InputType
import android.view.Gravity
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.preference.PreferenceManager
import com.google.android.material.button.MaterialButton

class SettingsActivity : AppCompatActivity() {
    companion object {
        private const val MATCH = "match_threshold"
        private const val LIVENESS = "liveness_threshold"
        private const val DEFAULT_MATCH = "0.8"
        private const val DEFAULT_LIVENESS = "0.7"

        private fun prefs(context: Context) = PreferenceManager.getDefaultSharedPreferences(context)

        private fun threshold(context: Context, key: String, fallback: String): Float =
            prefs(context).getString(key, fallback)?.toFloatOrNull()?.takeIf { it in 0f..1f }
                ?: fallback.toFloat()

        @JvmStatic
        fun getLivenessThreshold(context: Context) = threshold(context, LIVENESS, DEFAULT_LIVENESS)

        @JvmStatic
        fun getMatchThreshold(context: Context) = threshold(context, MATCH, DEFAULT_MATCH)

    }

    private val ink = Color.rgb(23, 54, 47)
    private val green = Color.rgb(24, 117, 97)
    private val muted = Color.rgb(73, 99, 90)
    private lateinit var matchingValue: ThresholdControl
    private lateinit var livenessValue: ThresholdControl

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val content = column().apply {
            clipToPadding = false
            setPadding(dp(18), dp(16), dp(18), dp(24))
        }
        setContentView(ScrollView(this).apply {
            setBackgroundColor(Color.rgb(241, 248, 244))
            isFillViewport = true
            addView(content)
        })

        content.append(header())

        val verification = card("Verification")
        matchingValue = verification.thresholdControl(
            "Matching threshold", MATCH, "Minimum similarity to match."
        )
        livenessValue = verification.thresholdControl(
            "Liveness threshold", LIVENESS, "Minimum score to pass liveness."
        )
        verification.append(action("Reset thresholds") { confirmReset() }, 8)
        content.append(verification, 16)

        val saveSettings = action("Back to Home") { finish() }.apply {
            gravity = Gravity.CENTER
        }
        content.append(saveSettings, 12)
        refreshThresholds()
    }

    private fun header() = column().apply {
        background = GradientDrawable(
            GradientDrawable.Orientation.TL_BR,
            intArrayOf(Color.rgb(13, 38, 33), Color.rgb(25, 66, 55))
        ).apply { cornerRadius = dp(22).toFloat() }
        setPadding(dp(18), dp(14), dp(18), dp(18))

        append(label("Settings", 30, Color.WHITE, bold = true))
    }

    private data class ThresholdControl(
        val title: String, val description: String, val value: TextView, val row: View
    )

    private fun LinearLayout.thresholdControl(title: String, key: String, description: String): ThresholdControl {
        val value = label("", 20, green, bold = true).apply {
            typeface = Typeface.create("monospace", Typeface.BOLD)
            setPadding(dp(8), dp(5), dp(8), dp(5))
            background = rounded(Color.rgb(228, 245, 238), 8)
        }
        val detail = column().apply {
            importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS
            append(label(title, 15, ink, bold = true))
            append(label(description, 13, muted).apply {
                maxLines = 1
                ellipsize = TextUtils.TruncateAt.END
            }, 4)
        }
        value.importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
        val row = LinearLayout(this@SettingsActivity).apply {
            gravity = Gravity.CENTER_VERTICAL
            minimumHeight = dp(64)
            setPadding(dp(12), dp(10), dp(12), dp(10))
            background = RippleDrawable(
                ColorStateList.valueOf(0x24187561),
                rounded(Color.rgb(245, 250, 247), 12),
                null
            )
            addView(detail, LinearLayout.LayoutParams(0, WRAP_CONTENT, 1f))
            addView(value, LinearLayout.LayoutParams(WRAP_CONTENT, WRAP_CONTENT).apply { marginStart = dp(8) })
            isFocusable = true
            accessibilityDelegate = object : View.AccessibilityDelegate() {
                override fun onInitializeAccessibilityNodeInfo(
                    host: View, info: android.view.accessibility.AccessibilityNodeInfo
                ) {
                    super.onInitializeAccessibilityNodeInfo(host, info)
                    info.className = android.widget.Button::class.java.name
                }
            }
            setOnClickListener { editThreshold(title, key) }
        }
        append(row, 10)
        return ThresholdControl(title, description, value, row)
    }

    private fun refreshThresholds() {
        updateValue(matchingValue, getMatchThreshold(this))
        updateValue(livenessValue, getLivenessThreshold(this))
    }

    private fun updateValue(control: ThresholdControl, value: Float) {
        val formatted = String.format("%.2f", value)
        control.value.text = formatted
        control.row.contentDescription = "${control.title}, $formatted. ${control.description}"
    }

    private fun editThreshold(title: String, key: String) {
        val value = if (key == MATCH) getMatchThreshold(this) else getLivenessThreshold(this)
        val input = EditText(this).apply {
            inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL
            setSingleLine()
            setText(value.toString())
            selectAll()
        }
        val container = column().apply {
            setPadding(dp(24), dp(4), dp(24), 0)
            append(input)
        }
        val dialog = AlertDialog.Builder(this)
            .setTitle(title)
            .setMessage("Enter a score from 0 to 1.")
            .setView(container)
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Save", null)
            .create()
        dialog.setOnShowListener {
            dialog.getButton(DialogInterface.BUTTON_POSITIVE).setOnClickListener {
                val score = input.text.toString().trim().replace(',', '.').toFloatOrNull()
                if (score == null || score !in 0f..1f) {
                    input.error = "Enter a value from 0 to 1."
                    return@setOnClickListener
                }
                prefs(this).edit().putString(key, score.toString()).apply()
                refreshThresholds()
                dialog.dismiss()
            }
        }
        dialog.show()
    }

    private fun confirmReset() {
        AlertDialog.Builder(this).setTitle("Reset thresholds?")
            .setMessage("Restore matching to 0.80 and liveness to 0.70.")
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Reset") { _, _ ->
                prefs(this).edit().putString(MATCH, DEFAULT_MATCH).putString(LIVENESS, DEFAULT_LIVENESS).apply()
                refreshThresholds()
            }
            .show()
    }

    private fun card(title: String) = column().apply {
        setBackgroundResource(R.drawable.match_card)
        clipToPadding = false
        elevation = dp(2).toFloat()
        setPadding(dp(16), dp(16), dp(16), dp(16))
        append(label(title, 21, ink, bold = true))
    }

    private fun action(title: String, onClick: () -> Unit) =
        MaterialButton(this).apply {
            text = title
            isAllCaps = false
            gravity = Gravity.START or Gravity.CENTER_VERTICAL
            minHeight = dp(48)
            elevation = dp(2).toFloat()
            cornerRadius = dp(15)
            strokeWidth = dp(1)
            strokeColor = ColorStateList.valueOf(Color.rgb(159, 198, 185))
            backgroundTintList = ColorStateList.valueOf(
                Color.rgb(228, 245, 238)
            )
            setTextColor(green)
            setOnClickListener { onClick() }
        }

    private fun label(value: String, size: Int, color: Int, bold: Boolean = false) = TextView(this).apply {
        text = value
        textSize = size.toFloat()
        setTextColor(color)
        if (bold) setTypeface(typeface, Typeface.BOLD)
    }

    private fun rounded(color: Int, radius: Int) = GradientDrawable().apply {
        setColor(color)
        cornerRadius = dp(radius).toFloat()
    }

    private fun column() = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }

    private fun LinearLayout.append(view: android.view.View, gap: Int = 0) {
        addView(view, LinearLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT).apply { topMargin = dp(gap) })
    }

    private fun dp(value: Int) = (value * resources.displayMetrics.density + 0.5f).toInt()
}
