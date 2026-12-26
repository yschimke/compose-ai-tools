package ee.schimke.composeai.cli.serve

import de.infix.testBalloon.framework.core.testSuite
import kotlin.test.assertEquals
import kotlin.test.assertFalse

val RenderChildEnvironmentTest by testSuite {
  test("a render child never inherits the server's secrets") {
    val builder = ProcessBuilder("true")
    val env = builder.environment()
    env["SERVE_ADMIN_TOKEN"] = "admin"
    env["SERVE_GITHUB_AUTH_CLIENT_SECRET"] = "oauth"
    env["OPENROUTER_API_KEY"] = "model"
    env["WFF_SIGNING_KEYSTORE_PASSWORD"] = "signing"

    builder.renderChild()

    for (secret in
      listOf(
        "SERVE_ADMIN_TOKEN",
        "SERVE_GITHUB_AUTH_CLIENT_SECRET",
        "OPENROUTER_API_KEY",
        "WFF_SIGNING_KEYSTORE_PASSWORD",
      )) {
      assertFalse(secret in builder.environment(), "$secret reached the child environment")
    }
  }

  test("a render child keeps what a JVM needs to start") {
    val builder = ProcessBuilder("true").renderChild()
    System.getenv("PATH")?.let { assertEquals(it, builder.environment()["PATH"]) }
    System.getenv("JAVA_HOME")?.let { assertEquals(it, builder.environment()["JAVA_HOME"]) }
  }
}
