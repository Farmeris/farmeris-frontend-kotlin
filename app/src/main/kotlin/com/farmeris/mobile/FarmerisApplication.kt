package com.farmeris.mobile

import android.app.Application
import com.farmeris.mobile.core.session.SessionStore

class FarmerisApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        SessionStore.initialize(this)
    }
}
