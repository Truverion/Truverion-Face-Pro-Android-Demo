package tech.truverion.face

import android.content.Context
import com.bio.facesdk.FaceSDK
import java.io.IOException

object FaceEngine {
    @Volatile
    var ready = false
        private set

    var activated = false
        private set

    @Synchronized
    fun initialize(context: Context): String? {
        if (ready) return null
        return try {
            val license = context.assets.open("license").bufferedReader().use { it.readText().trim() }
            if (license.isEmpty()) return "Add your Android SDK license"
            val activation = FaceSDK.setActivation(license)
            if (activation != FaceSDK.SDK_SUCCESS) return when (activation) {
                FaceSDK.SDK_LICENSE_APPID_ERROR -> "License does not match this application ID"
                FaceSDK.SDK_LICENSE_EXPIRED -> "Android SDK license expired"
                FaceSDK.SDK_LICENSE_KEY_ERROR -> "Android SDK license is invalid"
                else -> "SDK activation failed (code $activation)"
            }
            activated = true
            val initialization = FaceSDK.init(context.assets)
            if (initialization != FaceSDK.SDK_SUCCESS) return "SDK initialization failed (code $initialization)"
            ready = true
            null
        } catch (_: IOException) {
            "Add your Android SDK license"
        } catch (_: LinkageError) {
            "The face engine is unavailable on this device"
        }
    }
}
