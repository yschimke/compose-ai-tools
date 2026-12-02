package ee.schimke.composeai.cli

import kotlin.system.exitProcess

/**
 * `compose-preview serve` — a forwarding launcher for the standalone preview server. It execs
 * `compose-preview-server`; when the server needs a local build it spawns
 * `compose-preview build-host --stdio` ([BuildHostCommand]). Neither side links the other.
 *
 * [ServerBinaryDiscovery] picks an installed binary (flag, environment, `PATH`, or an existing
 * cached copy). When none is installed (or launching fails), it prints
 * [ServerBinaryDiscovery.installationHint] with install instructions and exits. Arguments,
 * including `--help`, pass through untouched: the server owns its flags.
 */
class ServeCommand(
  private val args: List<String>,
  private val browseProject: Boolean = false,
  /**
   * Which server command to launch: `serve` for `serve`/`browse`, `ui` for `ui-builder` (whose
   * differences all live server-side).
   */
  private val serverCommand: String = "serve",
  /**
   * Extra environment for the server process on top of the inherited one; empty by default.
   * [DesignCommand] and [A2uiCommand] use it to pass a grant from this CLI's store to the server.
   */
  private val childEnvironment: Map<String, String> = emptyMap(),
  /**
   * Kept for source compatibility with callers (`DesignCommand`, `A2uiCommand`); forwarding no
   * longer auto-downloads replacements.
   */
  @Suppress("UNUSED_PARAMETER") private val minimumServerVersion: String? = null,
) {

  fun run() {
    val choice = ServerBinaryDiscovery.choose(args, ReleasedDistribution.SERVER)
    if (choice == null) {
      System.err.println(ServerBinaryDiscovery.installationHint(ReleasedDistribution.SERVER))
      exitProcess(1)
    }
    // Before the exec: the start script resolves its own `java`, and a too-old JVM fails there with
    // an opaque `UnsupportedClassVersionError`. `null` means launch (the check fails open).
    ServerJavaPreflight.failure(choice, ReleasedDistribution.SERVER)?.let {
      System.err.println(it)
      exitProcess(1)
    }
    val command = launchCommand(choice.binary)
    val exit =
      try {
        ProcessBuilder(command)
          .apply { environment().putAll(childEnvironment) }
          .inheritIO()
          .runTiedToLauncher()
      } catch (t: Throwable) {
        System.err.println(
          "could not start ${choice.binary} (from ${choice.source}): " +
            "${t.message ?: t.javaClass.name}",
        )
        System.err.println()
        System.err.println(ServerBinaryDiscovery.installationHint(ReleasedDistribution.SERVER))
        exitProcess(1)
      }
    exitProcess(exit)
  }

  /**
   * The argv for the server: everything except this launcher's own `--server-binary`. Nothing is
   * added for the build host; the server discovers `compose-preview` itself.
   */
  internal fun launchCommand(binary: String): List<String> = buildList {
    add(binary)
    add(serverCommand)
    addAll(forwardedArgs())
  }

  private fun forwardedArgs(): List<String> {
    val forwarded = mutableListOf<String>()
    var index = 0
    while (index < args.size) {
      if (args[index] == ServerBinaryDiscovery.FLAG) {
        // Skip the flag and its value.
        index += 2
        continue
      }
      forwarded += args[index]
      index++
    }
    return if (browseProject) BrowseCommand.serveArgs(forwarded) else forwarded
  }
}
