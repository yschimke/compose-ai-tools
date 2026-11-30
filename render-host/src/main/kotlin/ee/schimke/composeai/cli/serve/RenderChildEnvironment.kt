package ee.schimke.composeai.cli.serve

import ee.schimke.composeai.daemon.client.ChildEnvironment

/**
 * The environment every render child this module spawns gets: the RC player workers and one-shot
 * renderers, the DWF runtime daemon, its dex2jar converter and the `aapt2` / `zipalign` tools.
 *
 * The server that spawns them holds its secrets in its own environment (admin and agent tokens, the
 * GitHub OAuth client and cookie secrets, model-provider keys, push keys). A child that inherits
 * the parent's environment holds them too, and these children parse input a visitor supplied (an
 * uploaded `.rc` document, a user's watch-face zip). So the parent's map is replaced by
 * [ChildEnvironment.Default], the same allowlist the catalog daemons launch with
 * (`SubprocessDaemonClientFactory`): locale, temp dirs, `JAVA_HOME` / JVM options, font and SDK
 * locations, and nothing named like a credential. Anything a child needs beyond that goes on its
 * argv or as a `-D` property, never through the environment.
 */
internal object RenderChildEnvironment {

  /** Replace [builder]'s environment with [environment]'s allowlisted subset of [parent]. */
  fun apply(
    builder: ProcessBuilder,
    environment: ChildEnvironment = ChildEnvironment.Default,
    parent: Map<String, String> = System.getenv(),
  ): ProcessBuilder {
    val resolved = environment.resolve(parent)
    builder.environment().apply {
      clear()
      putAll(resolved)
    }
    return builder
  }
}

/**
 * [RenderChildEnvironment.apply] as a builder step: `ProcessBuilder(cmd).renderChild().start()`.
 */
internal fun ProcessBuilder.renderChild(): ProcessBuilder = RenderChildEnvironment.apply(this)
