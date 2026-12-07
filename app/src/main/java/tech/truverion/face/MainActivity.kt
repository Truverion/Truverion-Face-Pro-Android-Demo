package tech.truverion.face

import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.*
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.bio.facesdk.FaceDetectionParam
import com.bio.facesdk.FaceSDK

class MainActivity : AppCompatActivity() {
    private val ink = Color.rgb(11, 23, 20)
    private val muted = Color.rgb(73, 97, 90)
    private val primary = Color.rgb(24, 117, 97)
    private val mint = Color.rgb(228, 245, 238)
    private lateinit var db: DBManager

    private val photo = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri == null || !FaceEngine.ready) return@registerForActivityResult
        try {
            val image = Utils.getCorrectlyOrientedImage(this, uri)
            val faces = FaceSDK.faceDetection(image, FaceDetectionParam()).orEmpty()
            if (faces.size == 1) {
                val face = faces.single()
                saveProfile(Utils.cropFace(image, face), FaceSDK.templateExtraction(image, face))
            } else {
                message(if (faces.isEmpty()) "No face found. Try a clearer photo." else "Choose a photo with one face.")
            }
        } catch (_: Exception) {
            message("Could not read that photo.")
        }
    }

    private val analysisPhoto = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri == null || !FaceEngine.ready) return@registerForActivityResult
        try {
            val image = Utils.getCorrectlyOrientedImage(this, uri)
            val faces = FaceSDK.faceDetection(image, AnalysisActivity.detectionParams()).orEmpty()
            val face = faces.singleOrNull()
            if (face != null) {
                startActivity(AnalysisActivity.forFace(this, image, face))
            } else {
                message(if (faces.isEmpty()) "No face found. Try a clearer photo." else "Choose a photo with one face.")
            }
        } catch (_: Exception) {
            message("Could not analyze that photo.")
        }
    }

    private val capture = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode != RESULT_OK) return@registerForActivityResult
        val data = result.data ?: return@registerForActivityResult
        @Suppress("DEPRECATION")
        val image = data.getParcelableExtra<Bitmap>("face") ?: return@registerForActivityResult
        saveProfile(image, data.getByteArrayExtra("template"))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        db = DBManager(this)
        db.loadPerson()
        showHome(FaceEngine.initialize(this))
    }

    private fun showHome(activationError: String?) {
        val root = column(16)
        root.setPadding(dp(20), dp(20), dp(20), dp(24))
        val scroll = ScrollView(this).apply {
            setBackgroundColor(Color.rgb(241, 248, 244))
            isFillViewport = true
            addView(root)
        }
        setContentView(scroll)

        val hero = column(14).apply {
            background = GradientDrawable(GradientDrawable.Orientation.TL_BR,
                intArrayOf(Color.rgb(13, 38, 33), Color.rgb(25, 66, 55))).apply {
                cornerRadius = dp(22).toFloat()
            }
            setPadding(dp(22), dp(22), dp(22), dp(22))
            addView(ImageView(this@MainActivity).apply {
                setImageResource(R.drawable.truverion_logo_light)
                contentDescription = "Truverion"
                scaleType = ImageView.ScaleType.FIT_START
            }, LinearLayout.LayoutParams(dp(156), dp(30)))
            addView(label("Face Biometrics", 30, Color.WHITE, true))
            addView(label("On-device face recognition, liveness and face analysis.", 15, Color.rgb(203, 231, 222)))
            addView(label(
                activationError ?: "SDK ready",
                14, if (activationError == null) Color.rgb(156, 238, 210) else Color.rgb(255, 218, 153), true
            ).apply { accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE })
        }
        root.addView(hero)

        val register = card("Register a face", "Capture one clear face photo to register a profile.")
        register.addView(action("Open registration camera", FaceEngine.ready, filled = true) {
            capture.launch(cameraIntent(CameraActivityKt.ENROLL))
        })
        register.addView(action("Choose a photo", FaceEngine.ready) { photo.launch("image/*") })
        root.addView(register)

        val verify = card("Live verification", "Compare faces with optional liveness detection.")
        verify.addView(action("Face Recognition", FaceEngine.ready) {
            openRecognition(CameraActivityKt.MATCH)
        })
        verify.addView(action("Face Recognition + Liveness Detection", FaceEngine.ready) {
            openRecognition(CameraActivityKt.LIVE_MATCH)
        })
        root.addView(verify)

        val analysis = card("Face analysis", "Inspect capture quality, visibility and estimated attributes.")
        analysis.addView(action("Analyze with camera", FaceEngine.ready) {
            startActivity(cameraIntent(CameraActivityKt.ANALYZE))
        })
        analysis.addView(action("Analyze a photo", FaceEngine.ready) { analysisPhoto.launch("image/*") })
        root.addView(analysis)

        val manage = card("Manage the demo")
        manage.addView(action("Registered faces") { showProfiles() })
        manage.addView(action("Settings") { startActivity(Intent(this, SettingsActivity::class.java)) })
        manage.addView(action("About Truverion") {
            val link = Intent(Intent.ACTION_VIEW, Uri.parse("https://docs.truverion.tech"))
            try {
                startActivity(link)
            } catch (_: android.content.ActivityNotFoundException) {
                message("Open docs.truverion.tech in a browser.")
            }
        })
        root.addView(manage)
        root.addView(label("Registered photos and face templates are stored on this device.", 13, muted))
    }

    private fun openRecognition(mode: String) {
        if (DBManager.personList.isEmpty()) {
            message("Register a face before starting verification.")
            return
        }
        startActivity(cameraIntent(mode))
    }

    private fun cameraIntent(mode: String) =
        Intent(this, CameraActivityKt::class.java).putExtra(CameraActivityKt.MODE, mode)

    private fun saveProfile(image: Bitmap, template: ByteArray?) {
        if (template == null || template.isEmpty()) {
            message("Could not create a face template. Try again in better lighting.")
            return
        }
        val usedNames = DBManager.personList.map { it.name }.toHashSet()
        val name = generateSequence(1) { it + 1 }
            .map { "Face $it" }
            .first { it !in usedNames }
        try {
            db.insertPerson(name, image, template)
            message("$name registered.")
        } catch (error: android.database.SQLException) {
            android.util.Log.e("FaceProfiles", "Could not save profile", error)
            message("Could not save the profile.")
        }
    }

    private fun showProfiles() {
        val profiles = PersonAdapter(this, DBManager.personList)
        val count = label("", 14, primary, bold = true).apply {
            accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
        }
        val empty = label("No faces registered yet. Register a face from the home screen.", 15, muted)
        val list = ListView(this).apply {
            adapter = profiles
            divider = null
            setItemsCanFocus(true)
        }
        val content = column(12).apply {
            setPadding(dp(20), dp(12), dp(20), dp(8))
            addView(count)
            addView(label("Saved photos and face templates are stored on this device.", 14, muted))
            addView(empty)
            addView(list, LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(224)
            ))
        }
        val dialog = AlertDialog.Builder(this)
            .setTitle("Registered faces")
            .setView(content)
            .setNegativeButton("Remove all", null)
            .setPositiveButton("Done", null)
            .create()
        dialog.show()

        val removeAll = dialog.getButton(android.content.DialogInterface.BUTTON_NEGATIVE)
        removeAll.setTextColor(ColorStateList.valueOf(Color.rgb(159, 42, 39)))
        removeAll.setOnClickListener { confirmProfileRemoval(profiles) }

        fun refreshProfiles() {
            val total = profiles.count
            count.text = if (total == 1) "1 profile" else "$total profiles"
            empty.visibility = if (total == 0) View.VISIBLE else View.GONE
            list.visibility = if (total == 0) View.GONE else View.VISIBLE
            removeAll.visibility = if (total == 0) View.GONE else View.VISIBLE
        }
        val observer = object : android.database.DataSetObserver() {
            override fun onChanged() = refreshProfiles()
        }
        profiles.registerDataSetObserver(observer)
        dialog.setOnDismissListener { profiles.unregisterDataSetObserver(observer) }
        refreshProfiles()
    }

    private fun confirmProfileRemoval(profiles: PersonAdapter) {
        AlertDialog.Builder(this)
            .setTitle("Remove all registered faces?")
            .setMessage("This permanently removes all saved face photos and templates from the app.")
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Remove all") { _, _ ->
                try {
                    db.clearDB()
                    profiles.notifyDataSetChanged()
                    message("Registered faces removed.")
                } catch (error: android.database.SQLException) {
                    android.util.Log.e("FaceProfiles", "Could not remove registered faces", error)
                    message("Could not remove registered faces.")
                }
            }
            .show()
    }

    private fun column(gap: Int): LinearLayout = object : LinearLayout(this) {
        override fun addView(child: View, index: Int, params: android.view.ViewGroup.LayoutParams) {
            val layout = params as LinearLayout.LayoutParams
            if (childCount > 0) layout.topMargin = dp(gap)
            super.addView(child, index, layout)
        }
    }.apply { orientation = LinearLayout.VERTICAL }

    private fun card(title: String, description: String? = null) = column(8).apply {
        // Let the last button cast its shadow into the card padding.
        clipToPadding = false
        setPadding(dp(18), dp(16), dp(18), dp(16))
        background = GradientDrawable().apply {
            setColor(Color.WHITE)
            cornerRadius = dp(16).toFloat()
            setStroke(dp(1), Color.rgb(218, 232, 225))
        }
        addView(label(title, 20, ink, true))
        if (description != null) addView(label(description, 14, muted))
    }

    private fun label(value: String, size: Int, color: Int, bold: Boolean = false) =
        TextView(this).apply {
            text = value
            textSize = size.toFloat()
            setTextColor(color)
            if (bold) setTypeface(typeface, Typeface.BOLD)
        }

    private fun action(title: String, enabled: Boolean = true, filled: Boolean = false, onClick: () -> Unit) =
        Button(this).apply {
            text = title
            isAllCaps = false
            isEnabled = enabled
            gravity = Gravity.CENTER_VERTICAL or Gravity.START
            minimumHeight = dp(48)
            setPadding(dp(14), dp(8), dp(14), dp(8))
            setTextColor(if (!enabled) muted else if (filled) Color.WHITE else primary)
            backgroundTintList = null
            background = GradientDrawable().apply {
                cornerRadius = dp(10).toFloat()
                setColor(if (!enabled) Color.rgb(235, 241, 237) else if (filled) primary else mint)
            }
            foreground = android.graphics.drawable.RippleDrawable(
                ColorStateList.valueOf(0x20000000), null, background.constantState?.newDrawable()
            )
            setOnClickListener { onClick() }
        }

    private fun message(value: String) = Toast.makeText(this, value, Toast.LENGTH_SHORT).show()
    private fun dp(value: Int) = (value * resources.displayMetrics.density + 0.5f).toInt()
}
