package ee.schimke.composeai.cli.serve

import java.io.File

/**
 * Where live render daemons run instead of in this process's host: `render-run`, a runner in a
 * guest with no network card and no secret (yschimke/android-simulator `simulator/render-run`;
 * design in yschimke/compose-preview-server `docs/design/RENDER_RUN_GUEST.md`).
 *
 * A daemon descriptor names [jailCommand] as its jailCommand, so the daemon client starts
 * `render-run exec`, which ships the JVM's inputs to the guest by SHA-256, runs it there in
 * bubblewrap, and relays its stdio and work directory. Nothing else about the lane changes.
 */
public data class RemoteRenderRunner(
  /** `bin/render-run` of the render-run distribution on this host. */
  val launcher: File,
  /** The guest's socket as this host sees it (the vsock bridge's end). */
  val socket: File,
  /**
   * Directories the guest image provides itself (Robolectric's android-all under the local Maven
   * repository, say), which the host therefore never ships.
   */
  val provided: List<File> = emptyList(),
) {
  /** The jailCommand for a daemon whose work directory is [workdir], labelled [lane] in logs. */
  public fun jailCommand(workdir: File, lane: String): List<String> = buildList {
    add(launcher.absolutePath)
    add("exec")
    add("--socket")
    add(socket.absolutePath)
    add("--workdir")
    add(workdir.absolutePath)
    add("--lane")
    add(lane)
    for (dir in provided) {
      add("--provided")
      add(dir.absolutePath)
    }
    add("--")
  }

  /**
   * System properties a daemon needs only in the guest: where its Robolectric finds android-all.
   *
   * Robolectric looks in the local Maven repository under `user.home`, which a JVM reads from the
   * guest user's passwd entry rather than `HOME`, so there it misses the [provided] copy and tries
   * a download the guest has no network for. These name that copy instead. They are `robolectric.*`
   * properties because the daemon hands those on to its sandbox worker processes, and not
   * `maven.repo.local`. Empty unless the guest provides [localMavenRepository]: naming any other
   * directory would have `render-run exec` ship it. Empty too when it holds several android-all
   * versions: which one a render needs is Robolectric's to say, and the render-runtime image the
   * guest is built from holds exactly the one its daemon uses.
   */
  public fun robolectricSystemProperties(
    localMavenRepository: File = File(System.getProperty("user.home"), ".m2/repository"),
  ): Map<String, String> {
    val repository = localMavenRepository.absoluteFile.normalize()
    if (provided.none { repository.startsWith(it.absoluteFile.normalize()) }) return emptyMap()
    val jar =
      File(repository, "org/robolectric/android-all-instrumented")
        .walk()
        .maxDepth(2)
        .filter { it.isFile && it.extension == "jar" }
        .toList()
        .singleOrNull() ?: return emptyMap()
    return mapOf(
      "robolectric.offline" to "true",
      "robolectric.dependency.dir" to jar.parentFile.path,
    )
  }

  /** Why this runner cannot be used, or null when it looks usable. */
  public fun problem(): String? =
    when {
      !launcher.canExecute() -> "render-run launcher ${launcher.path} is not executable"
      !socket.exists() -> "render-run socket ${socket.path} does not exist"
      else -> null
    }
}
