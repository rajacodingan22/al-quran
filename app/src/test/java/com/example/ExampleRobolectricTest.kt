package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
// SDK 36 Robolectric sandboxes require Java 21; the build JDK here is 17.
@Config(sdk = [34])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("Al-Qur'an", appName)
  }

  @Test
  fun `quran catalog has all 114 surahs and default favorites`() {
    val surahs = com.example.data.seed.QuranCatalogData.all114Surahs
    assertEquals(114, surahs.size)
    assertEquals("Al-Fatihah", surahs.first().latinName)
    assertEquals("An-Nas", surahs.last().latinName)
    val favs = surahs.filter { it.isFavorite }
    assertEquals(2, favs.size)
  }
}
