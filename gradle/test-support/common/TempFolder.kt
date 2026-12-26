package ee.schimke.composeai.testsupport

import java.io.File
import java.nio.file.Files

/** A temporary directory for one test's fixture, deleted by [close]. */
internal class TempFolder : AutoCloseable {
  // A neutral name: some code under test looks for words such as "compose" or "test" in a path.
  val root: File = Files.createTempDirectory("folder").toFile().canonicalFile

  fun newFolder(): File = Files.createTempDirectory(root.toPath(), "folder").toFile()

  fun newFolder(vararg path: String): File =
    path.fold(root, ::File).also { check(it.mkdirs()) { "$it already exists" } }

  fun newFile(): File = Files.createTempFile(root.toPath(), "file", null).toFile()

  fun newFile(name: String): File =
    File(root, name).also { check(it.createNewFile()) { "$it already exists" } }

  override fun close() {
    root.deleteRecursively()
  }
}
