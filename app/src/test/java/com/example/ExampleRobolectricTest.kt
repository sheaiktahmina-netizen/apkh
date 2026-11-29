package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.Config as AppConfig
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read app name from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("NAMAJ YR", appName)
  }

  @Test
  fun `config startUrl resolves local asset loader path`() {
    assertEquals(
      "https://appassets.androidplatform.net/assets/index.html",
      AppConfig.startUrl()
    )
  }
}
