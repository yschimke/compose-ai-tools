package ee.schimke.composeai.web

import de.infix.testBalloon.framework.core.testSuite
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

val WebEscapingTest by testSuite {
  test("html escape covers both quote styles at the interpolation boundary") {
    assertEquals("&amp;&lt;&gt;&quot;&#39;", WebEscaping.htmlEscape("&<>\"'"))
  }

  test("javascript string cannot close an inline script element") {
    val escaped = WebEscaping.jsString("</script><img src=x onerror=alert(1)>&")

    assertTrue(escaped.startsWith("\"") && escaped.endsWith("\""), escaped)
    assertFalse(escaped.contains("</script>"), escaped)
    assertTrue(escaped.contains("\\u003c/script\\u003e"), escaped)
    assertTrue(escaped.contains("\\u0026"), escaped)
  }

  test("url path segment encoding keeps attacker influenced preview ids in one segment") {
    assertEquals("a%2Fb%3Fc%23d%20e%27f", WebEscaping.urlEncodeSegment("a/b?c#d e'f"))
  }
}
