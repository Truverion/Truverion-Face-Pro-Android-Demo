package tech.truverion.face

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.graphics.Color
import android.os.SystemClock
import android.util.Size
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.graphics.Typeface
import com.bio.facesdk.FaceBox
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.bio.facesdk.FaceDetectionParam
import com.bio.facesdk.FaceSDK
import io.fotoapparat.Fotoapparat
import io.fotoapparat.exception.camera.CameraException
import io.fotoapparat.preview.Frame
import io.fotoapparat.selector.back
import io.fotoapparat.selector.front
import io.fotoapparat.view.CameraView
import java.util.concurrent.atomic.AtomicBoolean

class CameraActivityKt : AppCompatActivity() {
    companion object {
        const val MODE = "mode"
        const val ANALYZE = "analyze"
        const val ENROLL = "enroll"
        const val MATCH = "match"
        const val LIVE_MATCH = "live_match"
    }

    private lateinit var preview: CameraView
    private lateinit var overlay: FaceView
    private lateinit var status: TextView
    private lateinit var liveScore: TextView
    private lateinit var action: Button
    private lateinit var attributesPanel: LinearLayout
    private val attributeValues = mutableListOf<TextView>()
    private var camera: Fotoapparat? = null
    private var latestMatch: Intent? = null
    private var frontCamera = true
    private var resumed = false
    @Volatile private var session = 0
    private val captureRequested = AtomicBoolean(false)
    private var mode = MATCH
    private val isCaptureMode get() = mode == ENROLL || mode == ANALYZE
    private val isRecognitionMode get() = mode == MATCH || mode == LIVE_MATCH
    private val permission = registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) startCamera() else showCameraError("Camera permission is required. Enable it in Android settings.")
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (!FaceEngine.ready) {
            finish()
            return
        }
        mode = intent.getStringExtra(MODE) ?: MATCH
        frontCamera = savedInstanceState?.getBoolean("frontCamera", true) ?: true
        setContentView(R.layout.activity_camera_kt)
        preview = findViewById(R.id.preview)
        overlay = findViewById(R.id.faceView)
        status = findViewById(R.id.camera_status)
        liveScore = findViewById(R.id.camera_liveness_score)
        if (mode == LIVE_MATCH) {
            liveScore.visibility = View.VISIBLE
            liveScore.setText(R.string.camera_liveness_pending)
        }
        action = findViewById(R.id.camera_action)
        attributesPanel = findViewById(R.id.camera_attributes)
        if (mode == ANALYZE) buildAttributesPanel()
        findViewById<TextView>(R.id.camera_title).text = when (mode) {
            ENROLL -> "Register a face"
            ANALYZE -> "Face analysis"
            MATCH -> "Face recognition"
            else -> "Liveness + Recognition"
        }
        findViewById<View>(R.id.camera_back).setOnClickListener { finish() }
        findViewById<Button>(R.id.btn_switch_camera).setOnClickListener {
            if (!hasPermission()) {
                permission.launch(Manifest.permission.CAMERA)
                return@setOnClickListener
            }
            stopCamera()
            frontCamera = !frontCamera
            startCamera()
        }
        if (!hasPermission()) {
            showCameraError("Allow camera access to continue.")
            if (savedInstanceState == null) permission.launch(Manifest.permission.CAMERA)
        }
    }

    override fun onResume() {
        super.onResume()
        resumed = true
        if (::preview.isInitialized) startCamera()
    }

    override fun onPause() {
        resumed = false
        if (::preview.isInitialized) stopCamera()
        super.onPause()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putBoolean("frontCamera", frontCamera)
        super.onSaveInstanceState(outState)
    }

    private fun hasPermission() =
        ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED

    private fun showCameraError(message: String) {
        status.visibility = View.VISIBLE
        status.text = message
    }

    private fun startCamera() {
        if (!resumed || camera != null || !hasPermission()) return
        val currentSession = ++session
        val orientation = if (frontCamera) 7 else 6
        val profiles = if (isRecognitionMode) DBManager.personList.toList() else emptyList()
        val liveThreshold = SettingsActivity.getLivenessThreshold(this)
        val matchThreshold = SettingsActivity.getMatchThreshold(this)
        val params = (if (mode == ANALYZE) AnalysisActivity.detectionParams() else FaceDetectionParam()).apply {
            check_liveness = mode == LIVE_MATCH
            check_liveness_level = 0 // SDK model v1
        }
        status.visibility = View.VISIBLE
        status.text = "Position one face in the camera."
        action.isEnabled = false
        action.visibility = View.VISIBLE
        action.setText(when (mode) {
            ENROLL -> R.string.camera_capture_face
            ANALYZE -> R.string.camera_analyze_face
            else -> R.string.camera_match_details
        })
        action.setOnClickListener {
            if (isCaptureMode) captureRequested.set(true)
            else latestMatch?.let { startActivity(it) }
        }
        var lastFrame = 0L
        camera = Fotoapparat.with(this).into(preview)
            .lensPosition(if (frontCamera) front() else back())
            .previewResolution {
                minByOrNull { resolution ->
                    kotlin.math.abs(resolution.width - 1280) + kotlin.math.abs(resolution.height - 720)
                }
            }
            .cameraErrorCallback { _: CameraException ->
                runOnUiThread {
                    if (session == currentSession) {
                        stopCamera()
                        showCameraError("Camera unavailable. Try switching cameras.")
                    }
                }
            }
            .frameProcessor { frame: Frame ->
                val now = SystemClock.elapsedRealtime()
                if (session == currentSession && now - lastFrame >= 160) {
                    lastFrame = now
                    try {
                        process(frame, orientation, params, profiles, liveThreshold, matchThreshold, currentSession)
                    } catch (_: RuntimeException) {
                        runOnUiThread {
                            if (session == currentSession) {
                                stopCamera()
                                showCameraError("Face processing stopped. Try reopening the camera.")
                            }
                        }
                    }
                }
            }.build().also { it.start() }
    }

    private fun stopCamera() {
        session++
        captureRequested.set(false)
        latestMatch = null
        camera?.stop()
        camera = null
        overlay.setFaceBoxes(null)
        attributesPanel.visibility = View.GONE
        overlay.setMatchState(null, false, mode == ENROLL)
        liveScore.setText(R.string.camera_liveness_pending)
        liveScore.setTextColor(Color.WHITE)
        action.isEnabled = false
    }

    private fun buildAttributesPanel() {
        val titles = listOf("Est. age", "Gender", "Face visibility", "Mouth", "Left eye", "Right eye")
        attributesPanel.addView(TextView(this).apply {
            text = "Face attributes"
            textSize = 14f
            setTextColor(Color.WHITE)
            setTypeface(typeface, Typeface.BOLD)
        })
        val columns = if (resources.configuration.fontScale >= 1.35f) 2 else 3
        for (group in titles.chunked(columns)) {
            val row = LinearLayout(this).apply {
                setBaselineAligned(false)
                setPadding(0, (8 * resources.displayMetrics.density).toInt(), 0, 0)
            }
            for (title in group) {
                val cell = LinearLayout(this).apply {
                    orientation = LinearLayout.VERTICAL
                    setPadding(0, 0, (6 * resources.displayMetrics.density).toInt(), 0)
                }
                cell.addView(TextView(this).apply {
                    text = title
                    textSize = 12f
                    setTextColor(0xFFC3DAD3.toInt())
                })
                val value = TextView(this).apply {
                    textSize = 16f
                    setTextColor(Color.WHITE)
                    setTypeface(typeface, Typeface.BOLD)
                }
                attributeValues.add(value)
                cell.addView(value)
                row.addView(cell, LinearLayout.LayoutParams(0, -2, 1f))
            }
            attributesPanel.addView(row)
        }
    }

    private fun updateAttributes(face: FaceBox?) {
        attributesPanel.visibility = if (face == null) View.GONE else View.VISIBLE
        if (face == null) return
        val values = listOf(
            face.age.takeIf { it >= 0 }?.toString() ?: "—",
            AnalysisActivity.genderLabel(face.gender),
            AnalysisActivity.attributeLabel(face.face_occlusion, "Covered", "Clear"),
            AnalysisActivity.attributeLabel(face.mouth_opened, "Open", "Closed"),
            AnalysisActivity.attributeLabel(face.left_eye_closed, "Closed", "Open"),
            AnalysisActivity.attributeLabel(face.right_eye_closed, "Closed", "Open")
        )
        for ((index, value) in values.withIndex()) {
            if (attributeValues[index].text.toString() != value) attributeValues[index].text = value
        }
    }

    private fun process(
        frame: Frame,
        orientation: Int,
        params: FaceDetectionParam,
        profiles: List<Person>,
        liveThreshold: Float,
        matchThreshold: Float,
        currentSession: Int
    ) {
        val bitmap = FaceSDK.yuv2Bitmap(frame.image, frame.size.width, frame.size.height, orientation) ?: return
        val faces = FaceSDK.faceDetection(bitmap, params).orEmpty()
        val face = faces.singleOrNull()
        val liveness = if (mode == LIVE_MATCH) {
            face?.liveness?.takeIf { it.isFinite() && it >= 0f }
        } else null
        val passesLiveness = mode != LIVE_MATCH || (liveness != null && liveness > liveThreshold)
        val captured = isCaptureMode && captureRequested.getAndSet(false) && face != null
        val analysisResult = if (mode == ANALYZE && captured && face != null) {
            AnalysisActivity.forFace(this, bitmap, face, fromCamera = true)
        } else null
        val template = if (face != null && ((isRecognitionMode && passesLiveness) || (mode == ENROLL && captured))) {
            FaceSDK.templateExtraction(bitmap, face)
        } else null

        var score = Float.NEGATIVE_INFINITY
        var match: Person? = null
        if (isRecognitionMode && template != null && template.isNotEmpty()) {
            for (profile in profiles) {
                val enrolledTemplate = profile.templates
                if (enrolledTemplate == null || enrolledTemplate.isEmpty()) continue
                val similarity = FaceSDK.similarityCalculation(template, enrolledTemplate)
                if (similarity.isFinite() && similarity > score) {
                    score = similarity
                    match = profile
                }
            }
        }
        val enrolledFace = if (mode == ENROLL && captured && template != null && template.isNotEmpty() && face != null) {
            Utils.cropFace(bitmap, face)
        } else null
        val result = match.takeIf { score > matchThreshold }
        val matchIntent = if (result != null && face != null) {
            Intent(this, ResultActivity::class.java)
                .putExtra("identified_face", Utils.cropFace(bitmap, face))
                .putExtra("enrolled_face", result.face)
                .putExtra("identified_name", result.name)
                .putExtra("similarity", score)
                .putExtra("match_threshold", matchThreshold)
                .putExtra("liveness", liveness ?: -1f)
                .putExtra("liveness_threshold", liveThreshold)
                .putExtra("yaw", face.yaw).putExtra("pitch", face.pitch).putExtra("roll", face.roll)
        } else null
        runOnUiThread {
            if (session != currentSession || isFinishing) return@runOnUiThread
            overlay.setFrameSize(Size(bitmap.width, bitmap.height))
            overlay.setFaceBoxes(faces)
            overlay.setMatchState(result?.name, liveness != null && !passesLiveness, mode == ENROLL)
            if (mode == ANALYZE) updateAttributes(face)
            if (mode == LIVE_MATCH) {
                liveScore.setTextColor(if (liveness != null && !passesLiveness) 0xFFFF777D.toInt() else Color.WHITE)
                val display = if (liveness != null) {
                    val verdict = if (passesLiveness) "Real Face" else "Fake Face"
                    getString(R.string.live_liveness_score, liveness) + " · " + verdict
                } else {
                    getString(R.string.camera_liveness_pending)
                }
                if (liveScore.text.toString() != display) liveScore.text = display
            }
            if (analysisResult != null) {
                stopCamera()
                startActivity(analysisResult)
                return@runOnUiThread
            }
            if (enrolledFace != null) {
                setResult(RESULT_OK, Intent().putExtra("face", enrolledFace).putExtra("template", template))
                finish()
                return@runOnUiThread
            }
            val message = when {
                faces.isEmpty() -> "Position one face in the camera."
                face == null -> "Keep only one face in the frame."
                captured -> "Could not capture this face. Try again."
                mode == ENROLL -> "Ready to register"
                mode == ANALYZE && face.face_occlusion > 0.5f -> "Move anything covering your face."
                mode == ANALYZE && (kotlin.math.abs(face.yaw) > 15f || kotlin.math.abs(face.pitch) > 15f) ->
                    "Look straight at the camera."
                mode == ANALYZE -> "Ready to analyze"
                mode == LIVE_MATCH && liveness == null -> "Waiting for a liveness score."
                !passesLiveness -> "Liveness check did not pass."
                result != null -> "Registered face: ${result.name}"
                score.isFinite() -> "No matched person · " + String.format("%.1f%% similarity", score * 100)
                profiles.isEmpty() -> "No registered faces"
                else -> "No matched person"
            }
            if (status.text.toString() != message) status.text = message
            if (isCaptureMode) action.isEnabled = face != null
            if (matchIntent != null) {
                latestMatch = matchIntent
                action.isEnabled = true
            }
        }
    }
}
