package com.farmeris.mobile

import android.content.Context
import android.view.View
import android.widget.Button
import androidx.test.core.app.ApplicationProvider
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class MainActivitySmokeTest {
    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        context.deleteSharedPreferences("farmeris_session_store")

        val dataStoreDir = File(context.filesDir, "datastore")
        dataStoreDir.listFiles()
            ?.filter { file -> file.name.startsWith("farmeris_session_datastore") }
            ?.forEach { file -> file.delete() }
    }

    @Test
    fun launch_startsInAuthSection() {
        val activity = Robolectric.buildActivity(MainActivity::class.java).setup().get()
        shadowOf(activity.mainLooper).idle()

        assertEquals(View.VISIBLE, activity.findViewById<View>(R.id.authSection).visibility)
        assertEquals(View.GONE, activity.findViewById<View>(R.id.productsSection).visibility)
        assertEquals(View.GONE, activity.findViewById<View>(R.id.userProfileSection).visibility)
    }

    @Test
    fun productsMenuClick_opensProductsSection() {
        val activity = Robolectric.buildActivity(MainActivity::class.java).setup().get()
        shadowOf(activity.mainLooper).idle()

        activity.findViewById<Button>(R.id.menuProductsButton).performClick()
        shadowOf(activity.mainLooper).idle()

        assertEquals(View.VISIBLE, activity.findViewById<View>(R.id.productsSection).visibility)
        assertEquals(View.GONE, activity.findViewById<View>(R.id.authSection).visibility)
    }
}
