package com.picpocket.app

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class PicPocketResourcesTest {

    @Test
    fun `app name is PicPocket`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertEquals("PicPocket", context.getString(R.string.app_name))
    }
}
