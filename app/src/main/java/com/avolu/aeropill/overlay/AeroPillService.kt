package com.avolu.aeropill.overlay

import android.app.Service
import android.content.Intent
import android.os.IBinder
import com.avolu.aeropill.core.AeroConstants
import com.avolu.aeropill.core.AeroWindLogger

class AeroPillService : Service() {
    private lateinit var notificationFactory: NotificationFactory
    private var coordinator: OverlayCoordinator? = null

    override fun onCreate() {
        super.onCreate()
        notificationFactory = NotificationFactory(this)
        notificationFactory.createChannel()
        coordinator = OverlayCoordinator(this)
        AeroWindLogger.record(this, "Overlay service created")
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            AeroConstants.ACTION_STOP -> {
                stopSelf()
                return START_NOT_STICKY
            }
            AeroConstants.ACTION_TOGGLE -> {
                if (!OverlayPermissionGate.canDraw(this)) {
                    AeroWindLogger.record(this, "Workspace toggle ignored: overlay permission missing")
                    stopSelf()
                    return START_NOT_STICKY
                }
                startForeground(AeroConstants.NOTIFICATION_ID, notificationFactory.build())
                coordinator?.toggleWorkspace()
            }
            else -> {
                if (!OverlayPermissionGate.canDraw(this)) {
                    AeroWindLogger.record(this, "Service start rejected: overlay permission missing")
                    stopSelf()
                    return START_NOT_STICKY
                }
                startForeground(AeroConstants.NOTIFICATION_ID, notificationFactory.build())
                coordinator?.start()
            }
        }
        return START_STICKY
    }

    override fun onDestroy() {
        coordinator?.destroy()
        coordinator = null
        stopForeground(STOP_FOREGROUND_REMOVE)
        AeroWindLogger.record(this, "Overlay service destroyed")
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
