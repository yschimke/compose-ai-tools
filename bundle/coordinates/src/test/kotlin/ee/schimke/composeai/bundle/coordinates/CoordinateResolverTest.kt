package ee.schimke.composeai.bundle.coordinates

import com.sun.net.httpserver.HttpServer
import de.infix.testBalloon.framework.core.testSuite
import ee.schimke.composeai.bundle.BundleReader
import java.io.ByteArrayOutputStream
import java.io.File
import java.net.InetSocketAddress
import java.nio.file.Files
import java.security.MessageDigest
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * Coverage for [CoordinateResolver] — the Tier 3 (#1632) consumer of schema-v4 detached
 * coordinates. The local-repo cases run with network disabled (hermetic, temp repo dir); the
 * network cases use a throwaway loopback [HttpServer] as a fake remote Maven repo — no real
 * network.
 */
val CoordinateResolverTest by testSuite {
  testFixture {
    object {
      val root = Files.createTempDirectory("coord-resolver-test-").toFile()
      val cacheDir = Files.createTempDirectory("coord-resolver-cache-").toFile()
      val warnings = mutableListOf<String>()

      // Local-only resolver for the offline cases: network off so a miss doesn't reach out.
      val resolver =
        CoordinateResolver(
          repositoryRoots = listOf(root),
          warn = { warnings += it },
          networkEnabled = false,
        )

      // Offline resolver that materializes AARs into the test cache (not the real ~/.cache).
      val localCacheResolver =
        CoordinateResolver(
          repositoryRoots = listOf(root),
          warn = { warnings += it },
          networkEnabled = false,
          downloadCacheDir = cacheDir,
        )

      var server: HttpServer? = null

      /** A loopback Maven repo that serves [body] for any request path; returns its base URL. */
      fun startRepo(status: Int = 200, body: ByteArray = byteArrayOf(1)): String {
        val s = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        s.createContext("/") { exchange ->
          val len = if (body.isEmpty() || status >= 400) -1L else body.size.toLong()
          exchange.sendResponseHeaders(status, len)
          exchange.responseBody.use { if (status < 400 && body.isNotEmpty()) it.write(body) }
        }
        s.start()
        server = s
        return "http://127.0.0.1:${s.address.port}"
      }

      /**
       * A network-enabled resolver pointed only at [base] (no real repos), caching into [cacheDir].
       */
      fun networkResolver(base: String) =
        CoordinateResolver(
          repositoryRoots = listOf(root),
          warn = { warnings += it },
          networkEnabled = true,
          remoteRepositories = listOf(base),
          downloadCacheDir = cacheDir,
        )

      fun maven(sha: String? = null) =
        BundleReader.ClasspathEntry.Maven(
          group = "com.example.foo",
          artifact = "widgets",
          version = "1.2.3",
          type = "jar",
          sha256 = sha,
        )

      /**
       * Write `<root>/<group as path>/<artifact>/<version>/<artifact>-<version>.jar` (Maven
       * layout).
       */
      fun writeMavenJar(bytes: ByteArray): File {
        val f = File(root, "com/example/foo/widgets/1.2.3/widgets-1.2.3.jar")
        f.parentFile.mkdirs()
        f.writeBytes(bytes)
        return f
      }

      /** Write the Gradle modules-2 layout: `<group>/<artifact>/<version>/<hash>/<jar>`. */
      fun writeGradleJar(bytes: ByteArray): File {
        val f = File(root, "com.example.foo/widgets/1.2.3/abcdef0123/widgets-1.2.3.jar")
        f.parentFile.mkdirs()
        f.writeBytes(bytes)
        return f
      }

      fun sha256(bytes: ByteArray): String =
        MessageDigest.getInstance("SHA-256").digest(bytes).joinToString("") { "%02x".format(it) }

      /** A minimal `.aar`: a zip carrying a single `classes.jar` entry with [classesJar] bytes. */
      fun makeAar(classesJar: ByteArray): ByteArray {
        val baos = ByteArrayOutputStream()
        ZipOutputStream(baos).use { zip ->
          zip.putNextEntry(ZipEntry("classes.jar"))
          zip.write(classesJar)
          zip.closeEntry()
        }
        return baos.toByteArray()
      }

      fun strictResolver(network: String? = null) =
        CoordinateResolver(
          repositoryRoots = listOf(root),
          warn = { warnings += it },
          networkEnabled = network != null,
          remoteRepositories = listOfNotNull(network),
          downloadCacheDir = cacheDir,
          requireVerified = true,
        )

      /**
       * A loopback repo that answers the `.jar` path with each of [statuses] in turn (the last one
       * repeating), serving [body] on a 2xx, and 404s everything else — so a retry is counted on
       * the one path it is about. Returns the base URL and the per-path request counts.
       */
      fun startScriptedRepo(
        statuses: List<Int>,
        body: ByteArray,
        retryAfter: String? = null,
      ): Pair<String, MutableMap<String, Int>> {
        val hits = java.util.concurrent.ConcurrentHashMap<String, Int>()
        val s = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        s.createContext("/") { exchange ->
          val path = exchange.requestURI.path
          val n = hits.merge(path, 1, Int::plus)!!
          val status = if (path.endsWith(".jar")) statuses[minOf(n, statuses.size) - 1] else 404
          if (status == 429 && retryAfter != null)
            exchange.responseHeaders.add("Retry-After", retryAfter)
          val ok = status in 200..299
          exchange.sendResponseHeaders(status, if (ok) body.size.toLong() else -1L)
          exchange.responseBody.use { if (ok) it.write(body) }
        }
        s.start()
        server = s
        return "http://127.0.0.1:${s.address.port}" to hits
      }

      fun jarHits(hits: Map<String, Int>) = hits.filterKeys { it.endsWith(".jar") }.values.sum()

      fun snapshotCoord() =
        BundleReader.ClasspathEntry.Maven(
          group = "com.example.foo",
          artifact = "widgets",
          version = "1.0.0-SNAPSHOT",
          type = "jar",
          sha256 = null,
        )

      fun snapshotMetadata(value: String, extension: String) =
        """
    <metadata modelVersion="1.1.0"><versioning><snapshotVersions>
      <snapshotVersion><extension>$extension</extension><value>$value</value></snapshotVersion>
    </snapshotVersions></versioning></metadata>
    """
          .trimIndent()

      /** A loopback Maven repo that serves [routes] by exact path and 404s everything else. */
      fun startRoutedRepo(routes: Map<String, ByteArray>): String {
        val s = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        s.createContext("/") { exchange ->
          val body = routes[exchange.requestURI.path]
          if (body == null) {
            exchange.sendResponseHeaders(404, -1)
          } else {
            exchange.sendResponseHeaders(200, body.size.toLong())
            exchange.responseBody.use { it.write(body) }
          }
          exchange.close()
        }
        s.start()
        server = s
        return "http://127.0.0.1:${s.address.port}"
      }

      fun snapshotJarCoord(sha: String) =
        BundleReader.ClasspathEntry.Maven(
          group = "com.example.foo",
          artifact = "widgets",
          version = "1.0.0-SNAPSHOT",
          type = "jar",
          sha256 = sha,
        )

      fun assertNotNullFile(f: File?) = assertTrue(f != null && f.isFile, "expected a resolved jar")
    }
  }
    .closeWith {
      server?.stop(0)
      root.deleteRecursively()
      cacheDir.deleteRecursively()
    }
    .asContextForEach {
      test("an extra repo beyond the primary ones resolves a coord the primary repos miss") {
        // Two loopback Maven repos ordered [primary, extra] — the exact shape ServeBundleDaemon
        // passes
        // as DEFAULT_REMOTE_REPOSITORIES + extraMavenRepos. The primary 404s the coordinate
        // (Central /
        // Google don't serve a JitPack-only dep); the extra serves it, so resolution falls through.
        val jar = byteArrayOf(4, 2)
        val primary = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        primary.createContext("/") { ex ->
          ex.sendResponseHeaders(404, -1)
          ex.close()
        }
        primary.start()
        val extra = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        extra.createContext("/") { ex ->
          ex.sendResponseHeaders(200, jar.size.toLong())
          ex.responseBody.use { it.write(jar) }
        }
        extra.start()
        try {
          val resolver =
            CoordinateResolver(
              repositoryRoots = listOf(root),
              warn = { warnings += it },
              networkEnabled = true,
              remoteRepositories =
                listOf(
                  "http://127.0.0.1:${primary.address.port}",
                  "http://127.0.0.1:${extra.address.port}",
                ),
              downloadCacheDir = cacheDir,
            )
          val file =
            assertNotNull(resolver.resolve(maven()).file, "should resolve from the extra repo")
          assertEquals(jar.toList(), file.readBytes().toList())
        } finally {
          primary.stop(0)
          extra.stop(0)
        }
      }

      test("a symlinked jar and a symlinked repository root resolve") {
        // Bazel stages inputs and runfiles as symlinks; okio reports a symlink as neither a regular
        // file nor a directory unless it is followed.
        val bytes = byteArrayOf(7, 7, 7)
        val real = Files.createTempDirectory("coord-resolver-real-").toFile()
        val target = File(real, "processed_widgets-1.2.3.jar").apply { writeBytes(bytes) }
        val link = File(root, "com/example/foo/widgets/1.2.3/widgets-1.2.3.jar")
        link.parentFile.mkdirs()
        Files.createSymbolicLink(link.toPath(), target.toPath())
        assertEquals(
          bytes.toList(),
          assertNotNull(resolver.resolve(maven(sha256(bytes))).file).readBytes().toList(),
        )

        val linkedRoot = File(real, "linked-root")
        Files.createSymbolicLink(linkedRoot.toPath(), root.toPath())
        val viaLinkedRoot =
          CoordinateResolver(
            repositoryRoots = listOf(linkedRoot),
            warn = { warnings += it },
            networkEnabled = false,
          )
        assertNotNull(viaLinkedRoot.resolve(maven(sha256(bytes))).file)
        real.deleteRecursively()
      }

      test("a Gradle cache aar stored under its variant file name resolves") {
        // Gradle module metadata names the file; AndroidX publishes ui-text-android's aar as
        // ui-text.aar.
        val classes = byteArrayOf(3, 1, 4)
        val versionDir = File(root, "com.example.foo/widgets/1.2.3")
        File(versionDir, "1111/widgets.aar").apply {
          parentFile.mkdirs()
          writeBytes(makeAar(classes))
        }
        File(versionDir, "2222/widgets-1.2.3-sources.jar").apply {
          parentFile.mkdirs()
          writeBytes(byteArrayOf(9))
        }
        val file =
          assertNotNull(localCacheResolver.resolve(maven(sha256(classes)).copy(type = "aar")).file)
        assertEquals(classes.toList(), file.readBytes().toList())
      }

      test("classifier artifacts are never taken for a variant-named primary artifact") {
        val coord = maven().copy(type = "aar")
        assertTrue(CoordinateResolver.isGradleVariantFileName(coord, "widgets.aar"))
        assertTrue(CoordinateResolver.isGradleVariantFileName(coord, "widgets-android.aar"))
        for (name in
          listOf(
            "widgets-1.2.3.aar",
            "widgets-1.2.3-tests.jar",
            "widgets-1.2.3-test-fixtures.jar",
            "widgets-test-fixtures.aar",
            "widgets-tests.aar",
            "widgets-sources.jar",
            "widgets-1.2.3-javadoc.jar",
            "widgets.pom",
            "widgets.module",
          )) {
          assertFalse(CoordinateResolver.isGradleVariantFileName(coord, name), name)
        }
        // Unhashed, with only a classifier artifact in the cache: nothing resolves.
        File(root, "com.example.foo/widgets/1.2.3/3333/widgets-1.2.3-tests.jar").apply {
          parentFile.mkdirs()
          writeBytes(byteArrayOf(1))
        }
        assertNull(resolver.resolve(maven()).file)
      }

      test("resolves from maven local layout and verifies a matching hash") {
        val bytes = byteArrayOf(1, 2, 3, 4)
        val jar = writeMavenJar(bytes)

        val r = resolver.resolve(maven(sha = sha256(bytes)))

        assertEquals(jar.canonicalFile, r.file?.canonicalFile)
        assertTrue(r.verified)
        assertFalse(r.mismatch)
        assertTrue(warnings.isEmpty(), "a verified resolution must not warn: $warnings")
      }

      test("resolves from gradle modules-2 layout") {
        val bytes = byteArrayOf(9, 8, 7)
        val jar = writeGradleJar(bytes)

        val r = resolver.resolve(maven(sha = sha256(bytes)))

        assertEquals(jar.canonicalFile, r.file?.canonicalFile)
        assertTrue(r.verified)
      }

      test("missing artifact returns null and warns, never throws") {
        val r = resolver.resolve(maven(sha = "a".repeat(64)))

        assertNull(r.file)
        assertFalse(r.verified)
        assertTrue(warnings.any { it.contains("could not resolve") })
      }

      test("hash mismatch still returns the jar but warns") {
        writeMavenJar(byteArrayOf(1, 2, 3, 4))

        // Coordinate claims a different hash than the bytes on disk.
        val r = resolver.resolve(maven(sha = "b".repeat(64)))

        assertNotNullFile(r.file)
        assertFalse(r.verified)
        assertTrue(r.mismatch)
        assertTrue(
          warnings.any { it.contains("hash mismatch") },
          "expected a mismatch warning: $warnings",
        )
      }

      test("requireVerified refuses a local hash mismatch") {
        writeMavenJar(byteArrayOf(1, 2, 3, 4))

        val r = strictResolver().resolve(maven(sha = "b".repeat(64)))

        assertNull(r.file)
        assertTrue(r.mismatch)
        assertTrue(warnings.any { it.startsWith("refusing") }, "$warnings")
      }

      test("requireVerified refuses a mismatched download") {
        val base = startRepo(body = byteArrayOf(7, 7, 7))

        val r = strictResolver(network = base).resolve(maven(sha = "c".repeat(64)))

        assertNull(r.file)
        assertTrue(r.mismatch)
      }

      test("requireVerified keeps searching past a repository serving other bytes") {
        val good = byteArrayOf(9, 9, 9, 9)
        val wrong = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        wrong.createContext("/") { exchange ->
          exchange.sendResponseHeaders(200, 3)
          exchange.responseBody.use { it.write(byteArrayOf(1, 1, 1)) }
        }
        wrong.start()
        try {
          val right = startRepo(body = good)
          val resolver =
            CoordinateResolver(
              repositoryRoots = listOf(root),
              warn = { warnings += it },
              networkEnabled = true,
              remoteRepositories = listOf("http://127.0.0.1:${wrong.address.port}", right),
              downloadCacheDir = cacheDir,
              requireVerified = true,
            )

          val r = resolver.resolve(maven(sha = sha256(good)))

          assertContentEquals(good, assertNotNull(r.file).readBytes())
          assertTrue(r.verified)
          assertFalse(r.mismatch)
        } finally {
          wrong.stop(0)
        }
      }

      test("a platform-classified artifact matching the recorded hash is resolved and verified") {
        // OpenJFX: the bundle recorded javafx-graphics-21-linux.jar's hash under a coordinate with
        // no
        // classifier, and the plain javafx-graphics-21.jar is a different (near-empty) file.
        val linux = byteArrayOf(4, 2, 4, 2)
        val s = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        val requested = mutableListOf<String>()
        s.createContext("/") { exchange ->
          val path = exchange.requestURI.path
          requested += path
          val body =
            when {
              path.endsWith("-1.2.3-linux.jar") -> linux
              path.endsWith("-1.2.3-mac.jar") -> byteArrayOf(6, 6)
              path.endsWith("-1.2.3.jar") -> byteArrayOf(0)
              else -> null
            }
          exchange.sendResponseHeaders(if (body == null) 404 else 200, body?.size?.toLong() ?: -1L)
          exchange.responseBody.use { if (body != null) it.write(body) }
        }
        s.start()
        server = s

        val r =
          strictResolver(network = "http://127.0.0.1:${s.address.port}")
            .resolve(maven(sha = sha256(linux)))

        assertContentEquals(linux, assertNotNull(r.file).readBytes())
        assertTrue(r.verified)
        assertFalse(r.mismatch)
        // Linux is probed before any other platform.
        assertFalse(requested.any { it.endsWith("-mac.jar") }, "$requested")

        // The cached classified copy resolves again without the network.
        val offline =
          CoordinateResolver(
              repositoryRoots = listOf(root),
              warn = { warnings += it },
              networkEnabled = false,
              downloadCacheDir = cacheDir,
              requireVerified = true,
            )
            .resolve(maven(sha = sha256(linux)))
        assertContentEquals(linux, assertNotNull(offline.file).readBytes())
        assertTrue(offline.verified)
        assertFalse(offline.downloaded)
      }

      test("a jar an aar carries in libs resolves under the aar's coordinate") {
        // emoji2: the bundle records both classes.jar and libs/repackaged.jar under one coordinate.
        val classes = byteArrayOf(1, 1, 1)
        val repackaged = byteArrayOf(2, 2, 2, 2)
        val aar = java.io.ByteArrayOutputStream()
        java.util.zip.ZipOutputStream(aar).use { zip ->
          zip.putNextEntry(java.util.zip.ZipEntry("classes.jar"))
          zip.write(classes)
          zip.closeEntry()
          zip.putNextEntry(java.util.zip.ZipEntry("libs/repackaged.jar"))
          zip.write(repackaged)
          zip.closeEntry()
        }
        val base = startRepo(body = aar.toByteArray())
        val coord = { sha: String ->
          BundleReader.ClasspathEntry.Maven("androidx.emoji2", "emoji2", "1.4.0", "aar", sha)
        }

        val lib = strictResolver(network = base).resolve(coord(sha256(repackaged)))
        val main = strictResolver(network = base).resolve(coord(sha256(classes)))

        assertContentEquals(repackaged, assertNotNull(lib.file).readBytes())
        assertTrue(lib.verified)
        assertContentEquals(classes, assertNotNull(main.file).readBytes())
        assertTrue(main.verified)
      }

      test("a gradle module variant matching the recorded hash is resolved and cached") {
        // guava 33.2.1-jre: the Android variant is ../33.2.1-android/guava-33.2.1-android.jar.
        val android = byteArrayOf(3, 3, 3)
        val module =
          """
          {"variants":[
            {"name":"jreRuntimeElements","files":[{"name":"guava-33.2.1-jre.jar","url":"guava-33.2.1-jre.jar"}]},
            {"name":"androidRuntimeElements","files":[{"name":"guava-33.2.1-android.jar","url":"../33.2.1-android/guava-33.2.1-android.jar"}]}
          ]}
          """
            .trimIndent()
        val s = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        s.createContext("/") { exchange ->
          val path = exchange.requestURI.path
          val body =
            when (path) {
              "/com/google/guava/guava/33.2.1-jre/guava-33.2.1-jre.jar" -> byteArrayOf(9)
              "/com/google/guava/guava/33.2.1-jre/guava-33.2.1-jre.module" -> module.toByteArray()
              "/com/google/guava/guava/33.2.1-android/guava-33.2.1-android.jar" -> android
              else -> null
            }
          exchange.sendResponseHeaders(if (body == null) 404 else 200, body?.size?.toLong() ?: -1L)
          exchange.responseBody.use { if (body != null) it.write(body) }
        }
        s.start()
        server = s
        val coord =
          BundleReader.ClasspathEntry.Maven(
            "com.google.guava",
            "guava",
            "33.2.1-jre",
            "jar",
            sha256(android),
          )

        val r = strictResolver(network = "http://127.0.0.1:${s.address.port}").resolve(coord)

        assertContentEquals(android, assertNotNull(r.file).readBytes())
        assertTrue(r.verified)
        // Found again offline.
        val offline = strictResolver().resolve(coord)
        assertContentEquals(android, assertNotNull(offline.file).readBytes())
      }

      test("an aar module variant is resolved through its classes jar and found again offline") {
        // moko permissions-android 0.20.1: a debug build resolves the `-debug.aar` variant, so the
        // bundle records that AAR's classes.jar hash under the plain coordinate.
        fun aarOf(classes: ByteArray) =
          ByteArrayOutputStream()
            .also { out ->
              ZipOutputStream(out).use { zip ->
                zip.putNextEntry(ZipEntry("classes.jar"))
                zip.write(classes)
                zip.closeEntry()
              }
            }
            .toByteArray()
        val debugClasses = byteArrayOf(5, 5, 5)
        val module =
          """{"variants":[{"files":[{"url":"m-1.0.aar"}]},{"files":[{"url":"m-1.0-debug.aar"}]}]}"""
        val s = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        s.createContext("/") { exchange ->
          val body =
            when (exchange.requestURI.path) {
              "/g/m/1.0/m-1.0.aar" -> aarOf(byteArrayOf(1))
              "/g/m/1.0/m-1.0.module" -> module.toByteArray()
              "/g/m/1.0/m-1.0-debug.aar" -> aarOf(debugClasses)
              else -> null
            }
          exchange.sendResponseHeaders(if (body == null) 404 else 200, body?.size?.toLong() ?: -1L)
          exchange.responseBody.use { if (body != null) it.write(body) }
        }
        s.start()
        server = s
        val coord = BundleReader.ClasspathEntry.Maven("g", "m", "1.0", "aar", sha256(debugClasses))

        val r = strictResolver(network = "http://127.0.0.1:${s.address.port}").resolve(coord)
        assertContentEquals(debugClasses, assertNotNull(r.file).readBytes())
        assertTrue(r.verified)

        val offline = strictResolver().resolve(coord)
        assertContentEquals(debugClasses, assertNotNull(offline.file).readBytes())
      }

      test("module variant urls are read and kept inside the repository") {
        assertEquals(
          listOf("a.jar", "../2-android/b.jar"),
          CoordinateResolver.moduleVariantFileUrls(
            """{"variants":[{"files":[{"url":"a.jar"}]},{"available-at":{"url":"../x.module"}},{"files":[{"url":"../2-android/b.jar"}]}]}""",
          ),
        )
        assertEquals(
          "g/a/2-android/b.jar",
          CoordinateResolver.normalizeRelative("g/a/2", "../2-android/b.jar"),
        )
        assertNull(CoordinateResolver.normalizeRelative("g/a/2", "../../../../etc/passwd"))
        assertNull(CoordinateResolver.normalizeRelative("g/a/2", "https://evil/x.jar"))
      }

      test("no platform variant matching the recorded hash is still a refusal") {
        val base = startRepo(body = byteArrayOf(7, 7, 7))

        val r = strictResolver(network = base).resolve(maven(sha = "d".repeat(64)))

        assertNull(r.file)
        assertTrue(r.mismatch)
      }

      test("a complete search that matched nothing is not repeated") {
        // A Bazel jar transformed under its coordinate: the recorded hash is the built jar's, and
        // no
        // repository serves those bytes under any name.
        val (base, hits) = startScriptedRepo(listOf(200), byteArrayOf(7, 7, 7))
        val coord = maven(sha = "e".repeat(64))

        val first = strictResolver(network = base).resolve(coord)
        val searched = hits.values.sum()
        val second = strictResolver(network = base).resolve(coord)

        assertNull(first.file)
        assertTrue(first.mismatch)
        assertNull(second.file)
        assertTrue(second.mismatch, "a recorded miss is still a mismatch, as the search was")
        assertTrue(searched > 1, "the first search probes past the plain artifact: $hits")
        assertEquals(searched, hits.values.sum(), "the second resolution sends no request")
        assertTrue(warnings.any { it.startsWith("not searching remote repositories") }, "$warnings")
      }

      test("a recorded miss does not stop a search of another repository") {
        val (base, _) = startScriptedRepo(listOf(200), byteArrayOf(7, 7, 7))
        val good = byteArrayOf(8, 8, 8, 8)
        val coord = maven(sha = sha256(good))
        assertNull(strictResolver(network = base).resolve(coord).file)
        val wrong = server

        val right = startRepo(body = good)
        val r =
          try {
            CoordinateResolver(
                repositoryRoots = listOf(root),
                warn = { warnings += it },
                networkEnabled = true,
                remoteRepositories = listOf(base, right),
                downloadCacheDir = cacheDir,
                requireVerified = true,
              )
              .resolve(coord)
          } finally {
            wrong?.stop(0)
          }

        assertContentEquals(good, assertNotNull(r.file).readBytes())
      }

      test("a strict miss does not stop a lenient resolver downloading") {
        val (base, _) = startScriptedRepo(listOf(200), byteArrayOf(7, 7, 7))
        val coord = maven(sha = "9".repeat(64))
        assertNull(strictResolver(network = base).resolve(coord).file)

        val r = networkResolver(base).resolve(coord)

        assertContentEquals(byteArrayOf(7, 7, 7), assertNotNull(r.file).readBytes())
        assertTrue(r.mismatch)
      }

      test("a miss recorded for one artifact type does not stop another") {
        // The AAR carries other classes; the plain jar is the recorded bytes. Each type searches
        // its
        // own file names, so the AAR's recorded miss must not stop the jar's search.
        val good = byteArrayOf(6, 6, 6, 6)
        val aar = makeAar(byteArrayOf(5, 5, 5))
        val s = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        s.createContext("/") { exchange ->
          val path = exchange.requestURI.path
          val body =
            when {
              path.endsWith("/widgets-1.2.3.aar") -> aar
              path.endsWith("/widgets-1.2.3.jar") -> good
              else -> null
            }
          exchange.sendResponseHeaders(if (body != null) 200 else 404, body?.size?.toLong() ?: -1L)
          exchange.responseBody.use { if (body != null) it.write(body) }
        }
        s.start()
        server = s
        val base = "http://127.0.0.1:${s.address.port}"
        val coord = maven(sha = sha256(good))

        val asAar = strictResolver(network = base).resolve(coord.copy(type = "aar"))
        val asJar = strictResolver(network = base).resolve(coord)

        assertNull(asAar.file)
        assertTrue(asAar.mismatch)
        assertContentEquals(good, assertNotNull(asJar.file).readBytes())
      }

      test("a lenient search records no miss") {
        val (base, hits) = startScriptedRepo(listOf(200), byteArrayOf(7, 7, 7))
        val coord = maven(sha = "a".repeat(63) + "b")

        networkResolver(base).resolve(coord)
        val searched = hits.values.sum()
        strictResolver(network = base).resolve(coord)

        assertTrue(hits.values.sum() > searched, "a lenient search stops early, so proves nothing")
      }

      test("a search with a transient failure is repeated") {
        val hits = java.util.concurrent.ConcurrentHashMap<String, Int>()
        val s = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        s.createContext("/") { exchange ->
          val path = exchange.requestURI.path
          hits.merge(path, 1, Int::plus)
          // The plain artifact is other bytes; the module metadata is throttled, so the search is
          // incomplete and proves nothing.
          val status =
            when {
              path.endsWith("/widgets-1.2.3.jar") -> 200
              path.endsWith(".module") -> 503
              else -> 404
            }
          val body = byteArrayOf(7, 7, 7)
          exchange.sendResponseHeaders(status, if (status == 200) body.size.toLong() else -1L)
          exchange.responseBody.use { if (status == 200) it.write(body) }
        }
        s.start()
        server = s
        val base = "http://127.0.0.1:${s.address.port}"
        val coord = maven(sha = "f".repeat(64))

        strictResolver(network = base).apply { sleeper = {} }.resolve(coord)
        val searched = hits.values.sum()
        strictResolver(network = base).apply { sleeper = {} }.resolve(coord)

        assertTrue(hits.values.sum() > searched, "an incomplete search is tried again: $hits")
      }

      test("requireVerified refuses a coordinate with no recorded hash") {
        writeMavenJar(byteArrayOf(5, 5, 5))

        val r = strictResolver().resolve(maven(sha = null))

        assertNull(r.file)
        assertFalse(r.mismatch)
        assertTrue(warnings.any { it.contains("records no sha256") }, "$warnings")
      }

      test("requireVerified still uses matching bytes") {
        val bytes = byteArrayOf(1, 2, 3, 4)
        val jar = writeMavenJar(bytes)

        val r = strictResolver().resolve(maven(sha = sha256(bytes)))

        assertEquals(jar.canonicalFile, r.file?.canonicalFile)
        assertTrue(r.verified)
      }

      test("prefers a hash-matching candidate over an earlier mismatch") {
        // A stale Maven-layout copy (wrong bytes) plus a Gradle-cache copy with the bundle's exact
        // bytes. The resolver must skip the first-found mismatch and pick the matching one.
        val wanted = byteArrayOf(4, 4, 4, 4)
        writeMavenJar(byteArrayOf(0, 0, 0)) // stale, found first
        val good = writeGradleJar(wanted) // exact match, found later

        val r = resolver.resolve(maven(sha = sha256(wanted)))

        assertEquals(good.canonicalFile, r.file?.canonicalFile)
        assertTrue(r.verified)
        assertFalse(r.mismatch)
        assertTrue(warnings.isEmpty(), "picking the matching candidate must not warn: $warnings")
      }

      test("null hash resolves as unverifiable without warning") {
        writeMavenJar(byteArrayOf(5, 5, 5))

        val r = resolver.resolve(maven(sha = null))

        assertNotNullFile(r.file)
        assertFalse(r.verified)
        assertFalse(r.mismatch)
        assertTrue(
          warnings.isEmpty(),
          "an unverifiable (no-hash) resolution must not warn: $warnings",
        )
      }

      test("downloads from a remote repo when local misses, and caches it") {
        val bytes = byteArrayOf(7, 7, 7, 7)
        val base = startRepo(body = bytes)

        val r = networkResolver(base).resolve(maven(sha = sha256(bytes)))

        assertNotNullFile(r.file)
        assertTrue(r.downloaded, "should have come from the remote repo")
        assertTrue(r.verified)
        assertFalse(r.mismatch)
        // Cached in Maven layout for next time, bucketed under the sha the fetch was made for so
        // two
        // bundles pinning one `-SNAPSHOT` coordinate at different builds can't overwrite each
        // other.
        val cached =
          File(cacheDir, "com/example/foo/widgets/1.2.3/${sha256(bytes)}/widgets-1.2.3.jar")
        assertTrue(cached.isFile)
        assertEquals(bytes.toList(), cached.readBytes().toList())
      }

      test("served cache is reused without re-downloading") {
        // Pre-seed the cache; point the resolver at a server that would 404 if hit.
        val bytes = byteArrayOf(3, 1, 4)
        File(cacheDir, "com/example/foo/widgets/1.2.3/widgets-1.2.3.jar").apply {
          parentFile.mkdirs()
          writeBytes(bytes)
        }
        val base = startRepo(status = 404)

        val r = networkResolver(base).resolve(maven(sha = sha256(bytes)))

        assertNotNullFile(r.file)
        assertTrue(r.verified)
      }

      test("a prior download is read offline from the cache") {
        // Simulates a later offline run: a jar cached by an earlier online fetch must resolve even
        // with
        // the network disabled, since the cache is read independently of the network gate.
        val bytes = byteArrayOf(8, 8, 8)
        File(cacheDir, "com/example/foo/widgets/1.2.3/widgets-1.2.3.jar").apply {
          parentFile.mkdirs()
          writeBytes(bytes)
        }
        val offline =
          CoordinateResolver(
            repositoryRoots = listOf(root),
            warn = { warnings += it },
            networkEnabled = false,
            downloadCacheDir = cacheDir,
          )

        val r = offline.resolve(maven(sha = sha256(bytes)))

        assertNotNullFile(r.file)
        assertTrue(r.verified)
        assertFalse(r.downloaded, "came from the cache, not a fresh download")
        assertTrue(warnings.isEmpty(), "a cached offline hit must not warn: $warnings")
      }

      test("remote 404 returns null and warns, never throws") {
        val base = startRepo(status = 404)

        val r = networkResolver(base).resolve(maven(sha = "a".repeat(64)))

        assertNull(r.file)
        assertTrue(warnings.any { it.contains("could not resolve") && it.contains("remote") })
      }

      test("a throttled download is retried with backoff and then resolves") {
        val bytes = byteArrayOf(4, 2, 4, 2)
        val (base, hits) = startScriptedRepo(listOf(429, 503, 200), bytes)
        val slept = mutableListOf<Long>()
        val resolver = networkResolver(base).apply { sleeper = { slept += it } }

        val r = resolver.resolve(maven(sha = sha256(bytes)))

        assertNotNullFile(r.file)
        assertTrue(r.verified)
        assertEquals(3, jarHits(hits), "two transient answers, then the jar")
        assertEquals(listOf(1_000L, 2_000L), slept, "backs off between attempts")
        assertTrue(warnings.isEmpty(), "a throttle that passed is not worth a warning: $warnings")
      }

      test("a server's Retry-After is honoured, within a cap") {
        val bytes = byteArrayOf(1, 1)
        val (base, _) = startScriptedRepo(listOf(429, 200), bytes, retryAfter = "3")
        val slept = mutableListOf<Long>()
        networkResolver(base)
          .apply { sleeper = { slept += it } }
          .resolve(maven(sha = sha256(bytes)))
        assertEquals(listOf(3_000L), slept)

        assertEquals(
          CoordinateResolver.MAX_RETRY_AFTER_MS,
          CoordinateResolver.backoffMs(1, 3_600_000L),
        )
        assertNull(CoordinateResolver.retryAfterMs("Wed, 21 Oct 2015 07:28:00 GMT"))
      }

      test("a throttle that never lifts is named in the warning, with its attempts") {
        val (base, hits) = startScriptedRepo(listOf(429), byteArrayOf(1))
        val resolver = networkResolver(base).apply { sleeper = {} }

        val r = resolver.resolve(maven(sha = "a".repeat(64)))

        assertNull(r.file)
        assertEquals(CoordinateResolver.MAX_ATTEMPTS, jarHits(hits))
        val warning = warnings.single { it.contains("could not resolve") }
        assertTrue(
          warning.contains("127.0.0.1") &&
            warning.contains("HTTP 429") &&
            warning.contains("after ${CoordinateResolver.MAX_ATTEMPTS} attempts"),
          "the cause an operator can act on, not just 'could not resolve': $warning",
        )
      }

      test("a download cut off mid-body is retried, and the warning names why it closed") {
        // The shape of a dropped connection: the server promises 1024 bytes and hangs up after 8.
        var jarRequests = 0
        val s = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        s.createContext("/") { exchange ->
          if (exchange.requestURI.path.endsWith(".jar")) jarRequests++
          exchange.sendResponseHeaders(200, 1024)
          exchange.responseBody.write(ByteArray(8))
          exchange.close()
        }
        s.start()
        server = s
        val resolver = networkResolver("http://127.0.0.1:${s.address.port}").apply { sleeper = {} }

        val r = resolver.resolve(maven(sha = "a".repeat(64)))

        assertNull(r.file)
        assertEquals(
          CoordinateResolver.MAX_ATTEMPTS,
          jarRequests,
          "a transport failure is transient",
        )
        val warning = warnings.single { it.contains("could not resolve") }
        assertTrue(
          warning.contains("after ${CoordinateResolver.MAX_ATTEMPTS} attempts"),
          "names its attempts: $warning",
        )
      }

      test("a transport failure names its deepest cause, not only the wrapper") {
        val root = java.net.SocketTimeoutException("timeout")
        val wrapped = IllegalStateException("Channel was closed", java.io.IOException("io", root))
        assertEquals(
          "IllegalStateException: Channel was closed (caused by SocketTimeoutException: timeout)",
          CoordinateResolver.transportReason(wrapped),
        )
        assertEquals("SocketTimeoutException: timeout", CoordinateResolver.transportReason(root))
      }

      test("a 404 is an answer, not retried, and says the artifact is nowhere") {
        val (base, hits) = startScriptedRepo(listOf(404), byteArrayOf(1))
        val slept = mutableListOf<Long>()
        val resolver = networkResolver(base).apply { sleeper = { slept += it } }

        assertNull(resolver.resolve(maven(sha = "a".repeat(64))).file)

        assertEquals(1, jarHits(hits))
        assertTrue(slept.isEmpty())
        assertTrue(
          warnings.single { it.contains("could not resolve") }.contains("not found in any of 1"),
          "$warnings",
        )
      }

      test("local hash-match wins without any network call") {
        // A local match exists; the server would 404 if the resolver wrongly reached for the
        // network.
        val bytes = byteArrayOf(2, 2, 2)
        val jar = writeMavenJar(bytes)
        val base = startRepo(status = 404)

        val r = networkResolver(base).resolve(maven(sha = sha256(bytes)))

        assertEquals(jar.canonicalFile, r.file?.canonicalFile)
        assertFalse(r.downloaded)
        assertTrue(r.verified)
        assertTrue(
          warnings.isEmpty(),
          "a local hash-match must not warn or hit the network: $warnings",
        )
      }

      test("aar coordinate is located as aar and its classes_jar extracted") {
        // An Android coordinate (type=aar) is looked up as `<artifact>-<version>.aar`, then the
        // resolver hands back the AAR's extracted `classes.jar` — the only classpath-loadable form.
        // The
        // bundle's sha256 is of that classes.jar (what the plugin hashes), so it still verifies.
        val classesBytes = byteArrayOf(5, 0, 5, 9)
        val aar = File(root, "com/example/foo/widgets/1.2.3/widgets-1.2.3.aar")
        aar.parentFile.mkdirs()
        aar.writeBytes(makeAar(classesBytes))

        val coord =
          BundleReader.ClasspathEntry.Maven(
            group = "com.example.foo",
            artifact = "widgets",
            version = "1.2.3",
            type = "aar",
            sha256 = sha256(classesBytes),
          )
        val r = localCacheResolver.resolve(coord)

        assertNotNullFile(r.file)
        assertEquals("classes.jar", r.file?.name)
        assertEquals(classesBytes.toList(), r.file?.readBytes()?.toList())
        assertTrue(r.verified, "sha256 of the extracted classes.jar should verify: $warnings")
      }

      test("aar published dep recorded as jar still resolves via the aar fallback") {
        // Older bundles (and the plugin before the type fix) recorded AARs as `type=jar`; the
        // resolver
        // must still find `<artifact>-<version>.aar` when no `.jar` exists and extract its classes.
        val classesBytes = byteArrayOf(2, 2, 2, 2)
        val aar = File(root, "com/example/foo/widgets/1.2.3/widgets-1.2.3.aar")
        aar.parentFile.mkdirs()
        aar.writeBytes(makeAar(classesBytes))

        // maven() defaults to type=jar — and there is no widgets-1.2.3.jar on disk, only the .aar.
        val r = localCacheResolver.resolve(maven(sha = sha256(classesBytes)))

        assertNotNullFile(r.file)
        assertEquals("classes.jar", r.file?.name)
        assertTrue(r.verified)
      }

      test("aar coordinate downloads as aar and extracts classes_jar") {
        val classesBytes = byteArrayOf(1, 0, 0, 1, 7)
        val base = startRepo(body = makeAar(classesBytes))

        val coord =
          BundleReader.ClasspathEntry.Maven(
            group = "com.example.foo",
            artifact = "widgets",
            version = "1.2.3",
            type = "aar",
            sha256 = sha256(classesBytes),
          )
        val r = networkResolver(base).resolve(coord)

        assertNotNullFile(r.file)
        assertEquals("classes.jar", r.file?.name)
        assertTrue(r.downloaded)
        assertTrue(r.verified)
        // The raw aar is cached under the aar filename in its per-hash bucket; the extracted jar
        // lives
        // under extracted/, keyed on the aar's own content.
        val sha = sha256(classesBytes)
        assertTrue(File(cacheDir, "com/example/foo/widgets/1.2.3/$sha/widgets-1.2.3.aar").isFile)
      }

      test("snapshot metadata yields the timestamped file name for the matching extension") {
        val metadata =
          """
          <?xml version="1.0" encoding="UTF-8"?>
          <metadata modelVersion="1.1.0">
            <versioning>
              <snapshotVersions>
                <snapshotVersion>
                  <extension>aar</extension>
                  <value>1.0.0-20260818.194125-1</value>
                </snapshotVersion>
                <snapshotVersion>
                  <classifier>sources</classifier>
                  <extension>jar</extension>
                  <value>1.0.0-20260818.194125-1</value>
                </snapshotVersion>
                <snapshotVersion>
                  <extension>pom</extension>
                  <value>1.0.0-20260818.194125-1</value>
                </snapshotVersion>
              </snapshotVersions>
            </versioning>
          </metadata>
          """
            .trimIndent()

        assertEquals("1.0.0-20260818.194125-1", CoordinateResolver.snapshotVersion(metadata, "aar"))
        assertEquals("1.0.0-20260818.194125-1", CoordinateResolver.snapshotVersion(metadata, "pom"))
        // The only `jar` block carries a `sources` classifier, so it must NOT be taken for the
        // artifact.
        assertNull(CoordinateResolver.snapshotVersion(metadata, "jar"))
        assertNull(CoordinateResolver.snapshotVersion("<metadata/>", "aar"))
      }

      test("isSnapshot only trips on a SNAPSHOT version") {
        assertTrue(CoordinateResolver.isSnapshot("1.0.0-SNAPSHOT"))
        assertFalse(CoordinateResolver.isSnapshot("1.0.0"))
        assertFalse(CoordinateResolver.isSnapshot("1.0.0-alpha10"))
        // An already-resolved unique snapshot is a concrete version, not a `-SNAPSHOT` request.
        assertFalse(CoordinateResolver.isSnapshot("1.0.0-20260818.194125-1"))
      }

      test("a SNAPSHOT coordinate resolves through the version metadata") {
        // Regression for #4259 / #4265: a real snapshot repo serves
        // `widgets-1.0.0-<timestamp>-1.jar`, never `widgets-1.0.0-SNAPSHOT.jar`. Constructing the
        // literal name 404'd, so every `-SNAPSHOT` coordinate a bundle recorded was unresolvable
        // and
        // the live daemon came up without it. This repo serves ONLY what a real one serves.
        val jar = byteArrayOf(7, 7, 7)
        val timestamped = "1.0.0-20260818.194125-1"
        val base =
          startRoutedRepo(
            mapOf(
              "/com/example/foo/widgets/1.0.0-SNAPSHOT/maven-metadata.xml" to
                snapshotMetadata(timestamped, "jar").toByteArray(),
              "/com/example/foo/widgets/1.0.0-SNAPSHOT/widgets-$timestamped.jar" to jar,
            ),
          )

        val r = networkResolver(base).resolve(snapshotCoord())

        val file = assertNotNull(r.file, "a snapshot coordinate must resolve from its metadata")
        assertEquals(jar.toList(), file.readBytes().toList())
        // Cached under the LITERAL coordinate name so the next (possibly offline) run finds it in
        // `locate`, which only ever looks for `<artifact>-<version>.<ext>`.
        assertTrue(
          File(cacheDir, "com/example/foo/widgets/1.0.0-SNAPSHOT/widgets-1.0.0-SNAPSHOT.jar")
            .isFile,
        )
      }

      test("a snapshot repo with no metadata falls back to the literal file name") {
        // Non-unique snapshots (and any repo that just publishes the literal name) must keep
        // working —
        // the metadata lookup is a best-effort addition, not a new requirement.
        val jar = byteArrayOf(1, 2, 3)
        val base =
          startRoutedRepo(
            mapOf("/com/example/foo/widgets/1.0.0-SNAPSHOT/widgets-1.0.0-SNAPSHOT.jar" to jar),
          )

        val file = assertNotNull(networkResolver(base).resolve(snapshotCoord()).file)
        assertEquals(jar.toList(), file.readBytes().toList())
      }

      test(
        "a re-downloaded snapshot aar is extracted fresh, not served from the stale extraction",
      ) {
        // Two builds of one `-SNAPSHOT` coordinate share an `.aar` path; keying the extraction
        // cache on
        // the path would serve build A's `classes.jar` to build B. Keyed on content, B gets B.
        val buildA = byteArrayOf(0xA, 0xA, 0xA)
        val buildB = byteArrayOf(0xB, 0xB, 0xB, 0xB)
        val coord = { classes: ByteArray ->
          BundleReader.ClasspathEntry.Maven(
            group = "com.example.foo",
            artifact = "widgets",
            version = "1.0.0-SNAPSHOT",
            type = "aar",
            sha256 = sha256(classes),
          )
        }

        val repoA = startRoutedRepo(mapOf(SNAPSHOT_AAR to makeAar(buildA)))
        val a = assertNotNull(networkResolver(repoA).resolve(coord(buildA)).file)
        assertEquals(buildA.toList(), a.readBytes().toList())
        server?.stop(0)

        val repoB = startRoutedRepo(mapOf(SNAPSHOT_AAR to makeAar(buildB)))
        val r = networkResolver(repoB).resolve(coord(buildB))

        assertEquals(
          buildB.toList(),
          assertNotNull(r.file).readBytes().toList(),
          "the second build's classes.jar must not be shadowed by the first's extraction",
        )
        assertTrue(r.verified, "fresh bytes must verify against the bundle's hash: $warnings")
        assertTrue(warnings.isEmpty(), "no hash mismatch should be reported: $warnings")
      }

      test("two builds of one snapshot coordinate coexist in the download cache") {
        // The flat cache path is the same for every build of a `-SNAPSHOT`, so each resolve
        // overwrote
        // the other's bytes: a torn file when two catalogs materialize at once, and a re-download
        // every
        // time when they don't. A hashed coordinate is bucketed under the sha it was fetched for,
        // and
        // [locate] reads that level back, so build A still resolves offline after build B has run.
        val buildA = byteArrayOf(1, 1, 1)
        val buildB = byteArrayOf(2, 2, 2, 2)
        val coordA = snapshotJarCoord(sha256(buildA))
        val coordB = snapshotJarCoord(sha256(buildB))

        val repoA = startRoutedRepo(mapOf(SNAPSHOT_JAR to buildA))
        assertTrue(networkResolver(repoA).resolve(coordA).verified)
        server?.stop(0)
        val repoB = startRoutedRepo(mapOf(SNAPSHOT_JAR to buildB))
        assertTrue(networkResolver(repoB).resolve(coordB).verified)

        // Build A, offline, with only the cache to go on: its bytes must still be there.
        val offline =
          CoordinateResolver(
            repositoryRoots = listOf(root),
            warn = { warnings += it },
            networkEnabled = false,
            downloadCacheDir = cacheDir,
          )
        val again = offline.resolve(coordA)
        assertEquals(buildA.toList(), assertNotNull(again.file).readBytes().toList())
        assertTrue(again.verified, "build A must survive build B caching the same coordinate")
        assertTrue(warnings.isEmpty(), "neither build should report a mismatch: $warnings")
      }
    }
}

private const val SNAPSHOT_AAR =
  "/com/example/foo/widgets/1.0.0-SNAPSHOT/widgets-1.0.0-SNAPSHOT.aar"

private const val SNAPSHOT_JAR =
  "/com/example/foo/widgets/1.0.0-SNAPSHOT/widgets-1.0.0-SNAPSHOT.jar"
