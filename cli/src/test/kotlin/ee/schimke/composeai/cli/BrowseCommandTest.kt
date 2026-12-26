package ee.schimke.composeai.cli

import de.infix.testBalloon.framework.core.testSuite
import kotlin.test.assertEquals

val BrowseCommandTest by testSuite {
  test("browse supplies the streamlined local-project defaults") {
    assertEquals(
      listOf(
        "--module",
        ":app",
        "--discover",
        "--component-browser",
        "--no-history",
        "--open-browser",
      ),
      BrowseCommand.serveArgs(listOf("--module", ":app")),
    )
  }

  test("browse does not duplicate defaults already supplied") {
    val args =
      listOf("--discover", "--component-browser", "--no-history", "--port", "9000", "--no-open")

    assertEquals(args.filterNot { it == "--no-open" }, BrowseCommand.serveArgs(args))
  }

  test("browse with no options discovers the whole project") {
    assertEquals(
      listOf("--discover", "--component-browser", "--no-history", "--open-browser"),
      BrowseCommand.serveArgs(emptyList()),
    )
  }
}
