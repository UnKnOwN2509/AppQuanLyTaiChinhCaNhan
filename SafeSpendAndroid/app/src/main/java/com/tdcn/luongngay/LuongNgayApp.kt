package com.tdcn.luongngay

import android.app.Application
import com.tdcn.luongngay.notification.CognitivePauseNotifier
import com.tdcn.luongngay.worker.MidnightRecalibrationWorker

class LuongNgayApp : Application() {
    override fun onCreate() {
        super.onCreate()
        CognitivePauseNotifier.ensureChannels(this)
        MidnightRecalibrationWorker.scheduleDaily(this)
    }
}
