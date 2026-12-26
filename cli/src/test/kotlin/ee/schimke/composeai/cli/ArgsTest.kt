package ee.schimke.composeai.cli

import de.infix.testBalloon.framework.core.testSuite
import kotlin.test.assertEquals

val ArgsTest by testSuite {
  test("flagValue accepts space and equals forms") {
    assertEquals("/repo", listOf("--project", "/repo").flagValue("--project"))
    assertEquals("/repo", listOf("--project=/repo").flagValue("--project"))
  }

  test("flagValuesAll preserves repeated space and equals forms") {
    assertEquals(
      listOf(":app", ":wear"),
      listOf("--module", ":app", "--module=:wear").flagValuesAll("--module"),
    )
  }
}
