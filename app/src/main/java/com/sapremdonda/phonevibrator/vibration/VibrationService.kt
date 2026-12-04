package com.sapremdonda.phonevibrator.vibration

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.PowerManager
import android.os.SystemClock
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.sapremdonda.phonevibrator.MainActivity
import com.sapremdonda.phonevibrator.R
import com.sapremdonda.phonevibrator.domain.Countdown
import com.sapremdonda.phonevibrator.domain.Strength
import com.sapremdonda.phonevibrator.domain.VibrationPattern
import com.sapremdonda.phonevibrator.domain.VibrationSettings

/**
 * Keeps vibrating with the screen off or the app in the background, with an
 * ongoing notification that has a Stop button. Vibration stops when the timer
 * ends, when Stop is tapped and whenever the service is destroyed.
 */
class VibrationService : Service() {

    private lateinit var player: VibrationPlayer
    private val handler = Handler(Looper.getMainLooper())
    private val timerEnded = Runnable { stopSelf() }
    private var wakeLock: PowerManager.WakeLock? = null
    private var current: VibrationSettings? = null

    /** Some phones cut vibrations when the screen turns off, so start it again. */
    private val screenOffReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            handler.postDelayed({ current?.let(player::play) }, SCREEN_OFF_RESTART_DELAY_MS)
        }
    }

    override fun onCreate() {
        super.onCreate()
        player = VibrationPlayer(this)
        createChannel()
        ContextCompat.registerReceiver(
            this,
            screenOffReceiver,
            IntentFilter(Intent.ACTION_SCREEN_OFF),
            ContextCompat.RECEIVER_NOT_EXPORTED,
        )
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_START, ACTION_UPDATE -> run(intent)
            else -> stopSelf() // ACTION_STOP from the notification, or anything unexpected.
        }
        return START_NOT_STICKY
    }

    private fun run(intent: Intent) {
        val settings = VibrationSettings(
            pattern = VibrationPattern.fromId(intent.getStringExtra(EXTRA_PATTERN)),
            strengthPercent = intent.getIntExtra(EXTRA_STRENGTH, Strength.DEFAULT),
        )
        val now = SystemClock.elapsedRealtime()
        val previous = VibrationStatus.state.value
        val keepTimer = intent.action == ACTION_UPDATE && previous.running
        val startedAt = if (keepTimer) previous.startedAt else now
        val endAt = if (keepTimer) previous.endAt else Countdown.endAt(now, intent.getIntExtra(EXTRA_MINUTES, 0))

        goForeground(endAt)
        current = settings
        player.play(settings)
        scheduleEnd(endAt, now)
        VibrationStatus.set(RunState(running = true, startedAt = startedAt, endAt = endAt))
    }

    private fun scheduleEnd(endAt: Long?, now: Long) {
        handler.removeCallbacks(timerEnded)
        releaseWakeLock()
        val remaining = Countdown.remainingMs(endAt, now) ?: return
        // Keeps the CPU awake so the timer fires on time with the screen off.
        wakeLock = getSystemService(PowerManager::class.java)
            .newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "PhoneVibrator:timer")
            .apply { acquire(remaining + WAKE_LOCK_MARGIN_MS) }
        handler.postDelayed(timerEnded, remaining)
    }

    override fun onDestroy() {
        handler.removeCallbacksAndMessages(null)
        player.stop()
        current = null
        releaseWakeLock()
        unregisterReceiver(screenOffReceiver)
        VibrationStatus.set(RunState())
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun releaseWakeLock() {
        wakeLock?.takeIf { it.isHeld }?.release()
        wakeLock = null
    }

    // ───────────────────────── Notification ─────────────────────────

    private fun goForeground(endAt: Long?) {
        val notification = buildNotification(endAt)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(NOTIFICATION_ID, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE)
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }
    }

    private fun buildNotification(endAt: Long?): Notification {
        val openApp = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
        val stop = PendingIntent.getService(
            this,
            1,
            Intent(this, VibrationService::class.java).setAction(ACTION_STOP),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
        val builder = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setColor(ContextCompat.getColor(this, R.color.brand_primary))
            .setContentTitle(getString(R.string.notification_title))
            .setContentIntent(openApp)
            .addAction(R.drawable.ic_stop, getString(R.string.stop), stop)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setSilent(true)
            .setCategory(NotificationCompat.CATEGORY_SERVICE)
            .setForegroundServiceBehavior(NotificationCompat.FOREGROUND_SERVICE_IMMEDIATE)

        val remaining = Countdown.remainingMs(endAt, SystemClock.elapsedRealtime())
        if (remaining == null) {
            builder.setContentText(getString(R.string.notification_no_limit)).setShowWhen(false)
        } else {
            builder.setContentText(getString(R.string.notification_timer))
                .setWhen(System.currentTimeMillis() + remaining)
                .setShowWhen(true)
                .setUsesChronometer(true)
                .setChronometerCountDown(true)
        }
        return builder.build()
    }

    private fun createChannel() {
        val channel = NotificationChannel(
            CHANNEL_ID,
            getString(R.string.notification_channel),
            NotificationManager.IMPORTANCE_LOW,
        ).apply {
            description = getString(R.string.notification_channel_description)
            setShowBadge(false)
            enableVibration(false)
            setSound(null, null)
        }
        getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
    }

    companion object {
        const val ACTION_START = "com.sapremdonda.phonevibrator.START"
        const val ACTION_UPDATE = "com.sapremdonda.phonevibrator.UPDATE"
        const val ACTION_STOP = "com.sapremdonda.phonevibrator.STOP"
        const val EXTRA_PATTERN = "pattern"
        const val EXTRA_STRENGTH = "strength"
        const val EXTRA_MINUTES = "minutes"

        private const val CHANNEL_ID = "vibration"
        private const val NOTIFICATION_ID = 1
        private const val SCREEN_OFF_RESTART_DELAY_MS = 300L
        private const val WAKE_LOCK_MARGIN_MS = 10_000L
    }
}
