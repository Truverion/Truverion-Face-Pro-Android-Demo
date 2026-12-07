package tech.truverion.face

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.SystemClock

class SplashActivity : Activity() {
    private val handler = Handler(Looper.getMainLooper())
    private var remainingMillis = 3_000L
    private var resumedAt = 0L
    private val openHome = Runnable {
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        remainingMillis = savedInstanceState?.getLong("splash_remaining", 3_000L) ?: 3_000L
        setContentView(R.layout.activity_splash)
    }

    override fun onResume() {
        super.onResume()
        resumedAt = SystemClock.uptimeMillis()
        handler.postDelayed(openHome, remainingMillis)
    }

    override fun onPause() {
        handler.removeCallbacks(openHome)
        remainingMillis = timeRemaining()
        resumedAt = 0L
        super.onPause()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putLong("splash_remaining", timeRemaining())
        super.onSaveInstanceState(outState)
    }

    private fun timeRemaining(): Long {
        val elapsed = if (resumedAt == 0L) 0L else SystemClock.uptimeMillis() - resumedAt
        return (remainingMillis - elapsed).coerceAtLeast(0L)
    }
}
