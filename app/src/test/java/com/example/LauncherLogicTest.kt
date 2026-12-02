package com.example

import com.example.data.MathEvaluator
import com.example.data.StringsProvider
import com.example.model.AppLanguage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class LauncherLogicTest {

  @Test
  fun mathEvaluator_evaluatesArithmeticExpressions() {
    assertEquals("100", MathEvaluator.evaluateIfMath("25*4"))
    assertEquals("20", MathEvaluator.evaluateIfMath("(45+15)/3"))
    assertEquals("7.5", MathEvaluator.evaluateIfMath("15/2"))
  }

  @Test
  fun mathEvaluator_ignoresPlainSearchTermsAndDivideByZero() {
    assertNull(MathEvaluator.evaluateIfMath("whatsapp"))
    assertNull(MathEvaluator.evaluateIfMath("123"))
    assertNull(MathEvaluator.evaluateIfMath("10/0"))
  }

  @Test
  fun stringsProvider_returnsSwahiliAndEnglishBundles() {
    val sw = StringsProvider.get(AppLanguage.SW)
    val en = StringsProvider.get(AppLanguage.EN)
    assertEquals("Arifa", sw.notificationsTab)
    assertEquals("Udhibiti", sw.controlsTab)
    assertEquals("Notifications", en.notificationsTab)
    assertEquals("Controls", en.controlsTab)
  }
}
