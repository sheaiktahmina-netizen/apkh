package com.example

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
  @Test
  fun configValuesMatchNamajYr() {
    assertEquals("NAMAJ YR", Config.APP_NAME)
    assertEquals("index.html", Config.START_PAGE)
    assertEquals("https://appassets.androidplatform.net/assets/index.html", Config.startUrl())
    assertTrue(Config.ENABLE_JAVASCRIPT)
    assertTrue(Config.ENABLE_DOM_STORAGE)
  }
}
