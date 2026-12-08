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
    companion object {
        const val RETRY_ANALYSIS_PHOTO = "retry_analysis_photo"
    }

    private val ink = Color.rgb(11, 23, 20)
    private val muted = Color.rgb(73, 97, 90)
    private val primary = Color.rgb(24, 117, 97)
    private val mint = Color.rgb(228, 245, 238)
    private lateinit var db: DBManager
    private lateinit var home: View

    private val photo = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri == null || !FaceEngine.ready) return@registerForActivityResult
        try {
            val image = Utils.getCorrectlyOrientedImage(this, uri)
            val faces = FaceSDK.faceDetection(image, FaceDetectionParam()).orEmpty()
            if (faces.size == 1) {
                val face = faces.single()
                promptForProfileName(Utils.cropFace(image, face), FaceSDK.templateExtraction(image, face))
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
        promptForProfileName(image, data.getByteArrayExtra("template"))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        db = DBManager(this)
        db.loadPerson()
        showHome(FaceEngine.initialize(this))
        handleAnalysisRetry(intent)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleAnalysisRetry(intent)
    }

    private fun handleAnalysisRetry(intent: Intent) {
        val retry = intent.getBooleanExtra(RETRY_ANALYSIS_PHOTO, false)
        intent.removeExtra(RETRY_ANALYSIS_PHOTO)
        if (retry && FaceEngine.ready) analysisPhoto.launch("image/*")
    }

    private fun showHome(activationError: String?) {
        val root = column(16)
        root.setPadding(dp(20), dp(20), dp(20), dp(24))
        val scroll = ScrollView(this).apply {
            setBackgroundColor(Color.rgb(241, 248, 244))
            isFillViewport = true
            addView(root)
        }
        home = scroll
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
            }, LinearLayout.LayoutParams(dp(222), dp(44)))
            addView(label("Face Verification", 30, Color.WHITE, true))
            addView(label("On-device recognition, liveness, and face analysis.", 15, Color.rgb(203, 231, 222)))
            val activated = FaceEngine.activated
            addView(label(if (activated) "License: Activated" else "License: Not activated", 14,
                if (activated) Color.rgb(110, 255, 156) else Color.rgb(255, 218, 153), true
            ).apply {
                setPadding(dp(12), dp(8), dp(12), dp(8))
                setCompoundDrawablesRelativeWithIntrinsicBounds(R.drawable.ic_license_shield, 0, 0, 0)
                compoundDrawableTintList = ColorStateList.valueOf(currentTextColor)
                compoundDrawablePadding = dp(8)
                background = GradientDrawable().apply {
                    cornerRadius = dp(16).toFloat()
                    setColor(0x20FFFFFF)
                }
            }, LinearLayout.LayoutParams(-2, -2))
            if (activationError != null) addView(label(activationError, 13, mint))
        }
        root.addView(hero)

        val register = card("Register a face", "Take or choose a clear photo with one face.")
        register.addView(action("Open Camera", FaceEngine.ready, icon = R.drawable.ic_face_camera, filled = true) {
            capture.launch(cameraIntent(CameraActivityKt.ENROLL))
        })
        register.addView(action("Choose a Photo", FaceEngine.ready, icon = R.drawable.ic_face_photo) { photo.launch("image/*") })
        root.addView(register)

        val verify = card("Live verification")
        verify.addView(action("Face Recognition", FaceEngine.ready, icon = R.drawable.ic_face_scan) {
            openRecognition(CameraActivityKt.MATCH)
        })
        verify.addView(action("Liveness + Recognition", FaceEngine.ready, icon = R.drawable.ic_face_liveness, filled = true) {
            openRecognition(CameraActivityKt.LIVE_MATCH)
        })
        root.addView(verify)

        val analysis = card("Face analysis", "Inspect capture quality, visibility and estimated attributes.")
        analysis.addView(action("Analyze with Camera", FaceEngine.ready, filled = true, icon = R.drawable.ic_face_analysis) {
            startActivity(cameraIntent(CameraActivityKt.ANALYZE))
        })
        analysis.addView(action("Analyze a Photo", FaceEngine.ready, icon = R.drawable.ic_face_photo) { analysisPhoto.launch("image/*") })
        root.addView(analysis)

        val manage = card("Manage Face Verify")
        manage.addView(action("Registered Faces", icon = R.drawable.ic_face_profiles) { showProfiles() })
        manage.addView(action("Settings", icon = R.drawable.ic_face_settings) { startActivity(Intent(this, SettingsActivity::class.java)) })
        manage.addView(action("About Truverion", icon = R.drawable.ic_face_book) {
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
        if (mode == CameraActivityKt.MATCH && DBManager.personList.isEmpty()) {
            message("Register a face before starting verification.")
            return
        }
        startActivity(cameraIntent(mode))
    }

    private fun cameraIntent(mode: String) =
        Intent(this, CameraActivityKt::class.java).putExtra(CameraActivityKt.MODE, mode)

    private fun promptForProfileName(image: Bitmap, template: ByteArray?) {
        if (template == null || template.isEmpty()) {
            message("Could not create a face template. Try again in better lighting.")
            return
        }
        val input = EditText(this).apply {
            hint = "Name"
            inputType = android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_FLAG_CAP_WORDS
            setSingleLine()
        }
        val card = column(14).apply {
            setPadding(dp(18), dp(18), dp(18), dp(18))
            setBackgroundResource(R.drawable.match_card)
            addView(ImageView(this@MainActivity).apply {
                contentDescription = "Face to register"
                scaleType = ImageView.ScaleType.CENTER_CROP
                setImageBitmap(image)
                setBackgroundResource(R.drawable.match_portrait)
                clipToOutline = true
            }, LinearLayout.LayoutParams(dp(94), dp(94)).apply { gravity = Gravity.CENTER_HORIZONTAL })
            addView(label("Name this face", 23, ink, true).apply { gravity = Gravity.CENTER })
            addView(input)
        }
        val dialog = AlertDialog.Builder(this).create()
        val register = action("Register", filled = true) {
            val name = input.text.toString().trim()
            if (name.isNotEmpty() && saveProfile(name, image, template)) dialog.dismiss()
        }
        register.isEnabled = false
        register.alpha = 0.45f
        input.addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                register.isEnabled = !s.isNullOrBlank()
                register.alpha = if (register.isEnabled) 1f else 0.45f
            }
            override fun afterTextChanged(s: android.text.Editable?) {}
        })
        card.addView(LinearLayout(this).apply {
            val cancel = action("Cancel") { dialog.dismiss() }
            for (button in listOf(cancel, register)) {
                button.gravity = Gravity.CENTER
                addView(button, LinearLayout.LayoutParams(0, -2, 1f).apply {
                    if (button === register) marginStart = dp(10)
                })
            }
        })
        dialog.setView(card)
        dialog.setOnDismissListener {
            if (android.os.Build.VERSION.SDK_INT >= 31) home.setRenderEffect(null)
        }
        dialog.show()
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
        if (android.os.Build.VERSION.SDK_INT >= 31) {
            home.setRenderEffect(android.graphics.RenderEffect.createBlurEffect(
                dp(12).toFloat(), dp(12).toFloat(), android.graphics.Shader.TileMode.CLAMP
            ))
        }
    }

    private fun saveProfile(name: String, image: Bitmap, template: ByteArray): Boolean {
        try {
            db.insertPerson(name, image, template)
            message("$name registered.")
            return true
        } catch (error: android.database.SQLException) {
            android.util.Log.e("FaceProfiles", "Could not save profile", error)
            message("Could not save the profile.")
            return false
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
            setPadding(dp(20), dp(16), dp(20), dp(10))
            setBackgroundColor(Color.rgb(241, 248, 244))
            addView(count.apply {
                background = GradientDrawable().apply {
                    setColor(mint)
                    cornerRadius = dp(10).toFloat()
                }
                setPadding(dp(10), dp(7), dp(10), dp(7))
            }, LinearLayout.LayoutParams(-2, -2))
            addView(label("Saved photos and face templates are stored on this device.", 14, muted))
            addView(empty)
            addView(list, LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(224)
            ))
        }
        val dialog = AlertDialog.Builder(this)
            .setTitle("Registered Faces")
            .setView(content)
            .setNegativeButton("Remove all", null)
            .setPositiveButton("Back to Home", null)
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

    private fun action(title: String, enabled: Boolean = true, filled: Boolean = false, icon: Int = 0, onClick: () -> Unit) =
        Button(this).apply {
            text = title
            isAllCaps = false
            isEnabled = enabled
            gravity = Gravity.CENTER_VERTICAL or Gravity.START
            minimumHeight = dp(48)
            setPadding(dp(14), dp(8), dp(14), dp(8))
            setTextColor(if (!enabled) muted else if (filled) Color.WHITE else primary)
            setCompoundDrawablesRelativeWithIntrinsicBounds(icon, 0, 0, 0)
            compoundDrawableTintList = ColorStateList.valueOf(currentTextColor)
            compoundDrawablePadding = dp(12)
            backgroundTintList = null
            background = GradientDrawable().apply {
                cornerRadius = dp(15).toFloat()
                setColor(if (!enabled) Color.rgb(235, 241, 237) else if (filled) primary else mint)
                if (!filled) setStroke(dp(1), Color.rgb(159, 198, 185))
                if (enabled && filled) {
                    orientation = GradientDrawable.Orientation.TL_BR
                    colors = intArrayOf(primary, Color.rgb(10, 76, 65))
                }
            }
            foreground = android.graphics.drawable.RippleDrawable(
                ColorStateList.valueOf(0x20000000), null, background.constantState?.newDrawable()
            )
            setTypeface(typeface, Typeface.BOLD)
            setOnClickListener { onClick() }
        }

    private fun message(value: String) = Toast.makeText(this, value, Toast.LENGTH_SHORT).show()
    private fun dp(value: Int) = (value * resources.displayMetrics.density + 0.5f).toInt()
}
