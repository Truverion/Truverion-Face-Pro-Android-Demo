package tech.truverion.face

import android.content.Context
import android.content.res.ColorStateList
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.view.ViewGroup.LayoutParams.MATCH_PARENT
import android.view.ViewGroup.LayoutParams.WRAP_CONTENT
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.bio.facesdk.FaceBox
import com.bio.facesdk.FaceDetectionParam

class AnalysisActivity : AppCompatActivity() {
    companion object {
        fun detectionParams() = FaceDetectionParam().apply {
            check_eye_closeness = true
            check_face_occlusion = true
            check_mouth_opened = true
            estimate_age_gender = true
        }

        fun genderLabel(gender: Int) = when (gender) {
            0 -> "Male"
            1 -> "Female"
            else -> "Unavailable"
        }

        fun attributeLabel(value: Float, aboveThreshold: String, otherwise: String): String =
            when {
                value !in 0f..1f -> "Unavailable"
                value > 0.5f -> aboveThreshold
                else -> otherwise
            }

        fun forFace(context: Context, image: Bitmap, face: FaceBox, fromCamera: Boolean = false) =
            Intent(context, AnalysisActivity::class.java)
                .putExtra("fromCamera", fromCamera)
                .putExtra("portrait", Utils.cropFace(image, face))
                .putExtra("quality", face.face_quality)
                .putExtra("luminance", face.face_luminance)
                .putExtra("leftEye", face.left_eye_closed)
                .putExtra("rightEye", face.right_eye_closed)
                .putExtra("mouth", face.mouth_opened)
                .putExtra("occlusion", face.face_occlusion)
                .putExtra("yaw", face.yaw)
                .putExtra("roll", face.roll)
                .putExtra("pitch", face.pitch)
                .putExtra("age", face.age)
                .putExtra("gender", face.gender)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        @Suppress("DEPRECATION")
        val portrait = intent.getParcelableExtra<Bitmap>("portrait")
        val content = column().apply { setPadding(dp(16), dp(16), dp(16), dp(20)) }
        val page = column().apply { setBackgroundColor(Color.rgb(241, 248, 244)) }
        page.addView(ScrollView(this).apply {
            isFillViewport = true
            addView(content)
        }, LinearLayout.LayoutParams(MATCH_PARENT, 0, 1f))
        setContentView(page)

        content.addView(card("Face analysis").apply {
            setBackgroundResource(R.drawable.result_hero)
            (getChildAt(0) as TextView).apply {
                textSize = 29f
                setTextColor(Color.WHITE)
            }
            addView(ImageView(this@AnalysisActivity).apply {
                setImageBitmap(portrait)
                scaleType = ImageView.ScaleType.FIT_CENTER
                contentDescription = "Analyzed face"
                setBackgroundResource(R.drawable.match_portrait)
                clipToOutline = true
            }, LinearLayout.LayoutParams(MATCH_PARENT, dp(166)).apply { topMargin = dp(12) })
        })
        content.addView(card("Capture metrics").apply {
            metric("Face quality", score("quality"))
            metric("Luminance", score("luminance"))
            metric("Face visibility", state("occlusion", "Covered", "Clear"))
            metric("Left eye", state("leftEye", "Closed", "Opened"))
            metric("Right eye", state("rightEye", "Closed", "Opened"))
            metric("Mouth", state("mouth", "Opened", "Closed"))
        })
        content.addView(card("Head pose").apply {
            metric("Yaw", score("yaw", "°"))
            metric("Roll", score("roll", "°"))
            metric("Pitch", score("pitch", "°"))
        })
        content.addView(card("Visual estimates").apply {
            val age = intent.getIntExtra("age", -1)
            metric("Estimated age", if (age >= 0) getString(R.string.analysis_years, age) else "Unavailable")
            metric("Estimated gender", genderLabel(intent.getIntExtra("gender", -1)))
        })
        val green = Color.rgb(24, 117, 97)
        val actions = LinearLayout(this).apply {
            setBackgroundColor(Color.WHITE)
            setPadding(dp(16), dp(8), dp(16), dp(8))
        }
        val home = com.google.android.material.button.MaterialButton(
            this, null, com.google.android.material.R.attr.materialButtonOutlinedStyle
        ).apply {
            text = "Back to Home"
            setTextColor(green)
            strokeColor = ColorStateList.valueOf(Color.rgb(159, 198, 185))
            setOnClickListener { openHome(retryPhoto = false) }
        }
        val retry = com.google.android.material.button.MaterialButton(this).apply {
            text = "Try again"
            setOnClickListener {
                if (intent.getBooleanExtra("fromCamera", false)) finish()
                else openHome(retryPhoto = true)
            }
        }
        for (button in listOf(home, retry)) {
            button.isAllCaps = false
            button.minHeight = dp(48)
            button.cornerRadius = dp(14)
            actions.addView(button, LinearLayout.LayoutParams(0, WRAP_CONTENT, 1f).apply {
                if (button === retry) marginStart = dp(8)
            })
        }
        page.addView(actions, LinearLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT))
    }

    private fun openHome(retryPhoto: Boolean) {
        startActivity(Intent(this, MainActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            .putExtra(MainActivity.RETRY_ANALYSIS_PHOTO, retryPhoto))
        finish()
    }

    private fun state(key: String, aboveThreshold: String, otherwise: String): String {
        val value = intent.getFloatExtra(key, Float.NaN)
        if (value !in 0f..1f) return "Unavailable"
        val label = attributeLabel(value, aboveThreshold, otherwise)
        return String.format("%s · %.3f", label, value)
    }

    private fun score(key: String, suffix: String = ""): String {
        val value = intent.getFloatExtra(key, Float.NaN)
        return if (value.isFinite()) String.format("%.3f", value) + suffix else "Unavailable"
    }

    private fun LinearLayout.metric(title: String, value: String) {
        val row = LinearLayout(this@AnalysisActivity).apply {
            setPadding(0, dp(9), 0, 0)
            addView(label(title, 14, false), LinearLayout.LayoutParams(0, WRAP_CONTENT, 1f))
            addView(label(value, 15, true), LinearLayout.LayoutParams(WRAP_CONTENT, WRAP_CONTENT).apply {
                marginStart = dp(12)
            })
        }
        addView(row)
    }

    private fun card(title: String) = column().apply {
        setBackgroundResource(R.drawable.match_card)
        setPadding(dp(16), dp(15), dp(16), dp(16))
        layoutParams = LinearLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT).apply { bottomMargin = dp(12) }
        addView(label(title, 20, true))
    }

    private fun column() = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }

    private fun label(value: String, size: Int, bold: Boolean) = TextView(this).apply {
        text = value
        textSize = size.toFloat()
        setTextColor(if (bold) Color.rgb(16, 44, 36) else Color.rgb(73, 99, 90))
        if (bold) setTypeface(typeface, Typeface.BOLD)
    }

    private fun dp(value: Int) = (value * resources.displayMetrics.density + 0.5f).toInt()
}
