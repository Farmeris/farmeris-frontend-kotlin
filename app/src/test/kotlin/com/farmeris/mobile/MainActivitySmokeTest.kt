package com.farmeris.mobile

import android.view.View
import android.widget.Button
import androidx.test.core.app.ApplicationProvider
import com.farmeris.mobile.core.session.SessionStore
import org.junit.After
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
        SessionStore.initialize(ApplicationProvider.getApplicationContext())
        SessionStore.clear()
    }

    @After
    fun tearDown() {
        SessionStore.clear()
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
