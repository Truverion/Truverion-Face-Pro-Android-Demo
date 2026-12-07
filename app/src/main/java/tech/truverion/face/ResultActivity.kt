package tech.truverion.face

import android.graphics.Bitmap
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity


class ResultActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_result)

        findViewById<Button>(R.id.btnEnd).setOnClickListener {
            finish()
        }

        val identifiedFace = intent.getParcelableExtra("identified_face") as? Bitmap
        val enrolledFace = intent.getParcelableExtra("enrolled_face") as? Bitmap
        val identifiedName = intent.getStringExtra("identified_name")
        val similarity = intent.getFloatExtra("similarity", 0f)
        val threshold = intent.getFloatExtra("match_threshold", SettingsActivity.getMatchThreshold(this))
        val matchVerdict = if (similarity > threshold) "Same Person" else "Different Person"
        val livenessScore = intent.getFloatExtra("liveness", -1f)
        val yaw = intent.getFloatExtra("yaw", 0f)
        val roll = intent.getFloatExtra("roll", 0f)
        val pitch = intent.getFloatExtra("pitch", 0f)

        findViewById<ImageView>(R.id.imageEnrolled).setImageBitmap(enrolledFace)
        findViewById<ImageView>(R.id.imageIdentified).setImageBitmap(identifiedFace)
        findViewById<TextView>(R.id.txtUserName).text = identifiedName
        findViewById<TextView>(R.id.textMatchVerdict).text = matchVerdict
        findViewById<TextView>(R.id.textSimilarityScore).text = String.format("%.1f%%", similarity * 100)
        if (livenessScore >= 0f && livenessScore.isFinite()) {
            val liveThreshold = intent.getFloatExtra("liveness_threshold", SettingsActivity.getLivenessThreshold(this))
            val verdict = if (livenessScore > liveThreshold) "Real Face" else "Fake Face"
            findViewById<TextView>(R.id.textLiveness).text = String.format("%s · %.4f", verdict, livenessScore)
        } else {
            findViewById<View>(R.id.lytLiveness).visibility = View.GONE
        }
        findViewById<TextView>(R.id.textYaw).text = String.format("%.4f", yaw)
        findViewById<TextView>(R.id.textRoll).text = String.format("%.4f", roll)
        findViewById<TextView>(R.id.textPitch).text = String.format("%.4f", pitch)
    }
}
