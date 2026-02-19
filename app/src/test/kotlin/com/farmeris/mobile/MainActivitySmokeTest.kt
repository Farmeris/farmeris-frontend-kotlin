package com.farmeris.mobile

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.lifecycle.ViewModelProvider
import com.farmeris.mobile.navigation.MainDestination
import com.farmeris.mobile.navigation.MainMenuViewModel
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
        val menuViewModel = ViewModelProvider(activity)[MainMenuViewModel::class.java]

        assertEquals(MainDestination.AUTH, menuViewModel.destination.value)
    }

    @Test
    fun openProducts_changesDestination() {
        val activity = Robolectric.buildActivity(MainActivity::class.java).setup().get()
        shadowOf(activity.mainLooper).idle()
        val menuViewModel = ViewModelProvider(activity)[MainMenuViewModel::class.java]

        menuViewModel.openProducts()
        shadowOf(activity.mainLooper).idle()

        assertEquals(MainDestination.PRODUCTS, menuViewModel.destination.value)
    }

    @Test
    fun openMaps_changesDestination() {
        val activity = Robolectric.buildActivity(MainActivity::class.java).setup().get()
        shadowOf(activity.mainLooper).idle()
        val menuViewModel = ViewModelProvider(activity)[MainMenuViewModel::class.java]

        menuViewModel.openMaps()
        shadowOf(activity.mainLooper).idle()

        assertEquals(MainDestination.MAPS, menuViewModel.destination.value)
    }
}
