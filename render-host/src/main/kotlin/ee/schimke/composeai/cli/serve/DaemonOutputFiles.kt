package ee.schimke.composeai.cli.serve

import okio.FileSystem
import okio.IOException
import okio.Path
import okio.Path.Companion.toPath

/**
 * Reads the files a render daemon names in its replies (`renderFinished.pngPath`, a data product's
 * `path`), and only those that are its own outputs.
 *
 * The daemon is not trusted to name paths. A catalog's live bundle runs its own code in the daemon
 * JVM, which can write any string onto the protocol stream, and for a guest-confined catalog that
 * JVM is in a VM precisely so it can reach nothing on this host. Reading whatever path it names
 * would hand it every file this process can read. So a reported path is used only when it resolves,
 * symlinks and `..` included, to a regular file inside the session's workspace — the one tree the
 * daemon writes its renders and data products into, and the one a guest's work directory is
 * mirrored back to — and is no larger than [maxBytes].
 */
internal class DaemonOutputFiles(
  private val fileSystem: FileSystem,
  /** The session's [ee.schimke.composeai.render.session.RenderSession.workspaceRoot]. */
  private val workspaceRoot: () -> String,
  private val onLog: (String) -> Unit = {},
  private val maxBytes: Long = MAX_DAEMON_OUTPUT_BYTES,
) {
  /** [reported] as a canonical path to a readable output of this session, or null. */
  fun confine(reported: String?): Path? {
    if (reported.isNullOrBlank()) return null
    val root = canonical(workspaceRoot()) ?: return refuse(reported, "the session has no workspace")
    val file = canonical(reported) ?: return null
    if (!file.isInside(root)) return refuse(reported, "it is outside the session's workspace")
    val metadata = fileSystem.metadataOrNull(file) ?: return null
    if (!metadata.isRegularFile) return refuse(reported, "it is not a regular file")
    val size = metadata.size ?: return refuse(reported, "its size is unknown")
    if (size > maxBytes) return refuse(reported, "it is $size bytes, over the $maxBytes-byte cap")
    return file
  }

  fun readBytes(reported: String?): ByteArray? =
    confine(reported)?.let { file -> readOrNull(file) { readByteArray() } }

  fun readUtf8(reported: String?): String? =
    confine(reported)?.let { file -> readOrNull(file) { readUtf8() } }

  private fun <T> readOrNull(file: Path, read: okio.BufferedSource.() -> T): T? =
    try {
      fileSystem.read(file, read)
    } catch (_: IOException) {
      null
    }

  private fun canonical(path: String): Path? =
    try {
      fileSystem.canonicalize(path.toPath())
    } catch (_: IOException) {
      null
    } catch (_: IllegalArgumentException) {
      null
    }

  private fun Path.isInside(root: Path): Boolean {
    if (this.root != root.root) return false
    val rootSegments = root.segments
    val segments = segments
    return segments.size > rootSegments.size &&
      segments.subList(0, rootSegments.size) == rootSegments
  }

  private fun refuse(reported: String, why: String): Path? {
    onLog("ignoring daemon output path $reported: $why")
    return null
  }

  internal companion object {
    /**
     * Larger than any render or data product a daemon legitimately writes (a full-page scroll
     * capture is the biggest), and small enough that one reply can't exhaust this JVM's heap.
     */
    const val MAX_DAEMON_OUTPUT_BYTES: Long = 256L * 1024 * 1024
  }
}
