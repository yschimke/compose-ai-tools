package ee.schimke.composeai.cli

import de.infix.testBalloon.framework.core.testSuite
import ee.schimke.composeai.previewdriver.ProjectDiscoveryFailure
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * Unit coverage for the publication-window diagnosis (issue #5034): the compose-preview plugin
 * marker failing to resolve at the version this run injected is named as such, instead of being
 * read as a configuration failure in the consumer's own project.
 *
 * The verbatim failure text below is the one from the issue — three release rounds' worth of
 * imports died with it, and each was diagnosed as a problem with the imported project.
 */
val PluginResolutionDiagnosisTest by testSuite {
  testFixture {
    object {
      val now = 1_790_000_000L

      /** A CLI released an hour ago on the 1.66.1 line: 1.66.1 may still be propagating. */
      val recent =
        ReleaseTiming("1.66.1", releasedAtEpochSeconds = now - 3_600, nowEpochSeconds = now)

      /** A CLI 2.79.0 released three weeks ago: nothing at or below its line is propagating. */
      val weeksOld =
        ReleaseTiming("2.79.0", releasedAtEpochSeconds = now - 21 * 86_400, nowEpochSeconds = now)

      /** A development build: no baked release time. */
      val undated = ReleaseTiming("2.79.0", releasedAtEpochSeconds = null, nowEpochSeconds = now)

      val raceFailure =
        """
        A problem occurred configuring root project 'thunderbird-android'.
        > Could not resolve all dependencies for configuration 'classpath'.
           > Could not find ee.schimke.composeai.preview:ee.schimke.composeai.preview.gradle.plugin:1.66.1.
        """
          .trimIndent()

      // --- Dating the version (issue #6360) ----------------------------------

      /**
       * Captured from `compose-preview mcp install` with 2.77.0 pinned, on a machine Maven
       * Central's edge was refusing (404 with `retry-after`) and whose repositories bypassed its
       * mirror. Gradle reports the plugin's dependency, not the marker, as missing.
       */
      val edgeRefusedFailure =
        """
        A problem occurred configuring root project 'app'.
        > Could not resolve all files for configuration ':classpath'.
           > Could not find ee.schimke.composeai:compose-preview-config:2.77.0.
             Searched in the following locations:
               - https://dl.google.com/dl/android/maven2/ee/schimke/composeai/compose-preview-config/2.77.0/compose-preview-config-2.77.0.pom
               - https://plugins.gradle.org/m2/ee/schimke/composeai/compose-preview-config/2.77.0/compose-preview-config-2.77.0.pom
               - https://repo.maven.apache.org/maven2/ee/schimke/composeai/compose-preview-config/2.77.0/compose-preview-config-2.77.0.pom
             Required by:
                 root project : > ee.schimke.composeai.preview:ee.schimke.composeai.preview.gradle.plugin:2.77.0 > ee.schimke.composeai:gradle-plugin:2.77.0
        """
          .trimIndent()
    }
  }
    .asContextForEach {
      test("recognises the marker failing to resolve at the injected version") {
        assertTrue(isUnresolvedPluginMarkerFailure(raceFailure, version = "1.66.1"))
      }

      test("does not claim a failure at a different version is the one we injected") {
        assertFalse(isUnresolvedPluginMarkerFailure(raceFailure, version = "1.67.0"))
        // …but the marker itself is still recognised, which is what lets the guidance report the
        // version out of the message rather than the one the CLI chose.
        assertTrue(isUnresolvedPluginMarkerFailure(raceFailure))
      }

      test("ignores an unrelated dependency failure") {
        val unrelated =
          "Could not find com.squareup.okhttp3:okhttp:4.12.0. Required by: project ':app'"
        assertFalse(isUnresolvedPluginMarkerFailure(unrelated))
        assertNull(pluginResolutionGuidance(unrelated, injectedVersion = "1.66.1"))
      }

      test("ignores a failure that merely mentions the plugin") {
        val applied =
          "PluginApplicationException: Failed to apply plugin 'ee.schimke.composeai.preview'. " +
            "Could not find method android() for arguments"
        assertFalse(isUnresolvedPluginMarkerFailure(applied))
      }

      test("a generic resolve failure naming the marker is not the race") {
        // "Could not resolve" / "Cannot resolve external dependency" is also what an unreachable
        // proxy, a TLS failure or a build with no repositories produces — waiting does not fix
        // those.
        val noRepositories =
          "Cannot resolve external dependency " +
            "ee.schimke.composeai.preview:ee.schimke.composeai.preview.gradle.plugin:1.66.1 " +
            "because no repositories are defined."
        assertFalse(isUnresolvedPluginMarkerFailure(noRepositories))
        assertNull(pluginResolutionGuidance(noRepositories, injectedVersion = "1.66.1"))
      }

      test("a missing artifact whose cause is transport is not the race") {
        val proxied =
          "Could not find ee.schimke.composeai.preview:ee.schimke.composeai.preview.gradle.plugin:" +
            "1.66.1. Could not GET 'https://plugins.gradle.org/…'. Received status code 407 Proxy " +
            "Authentication Required"
        assertFalse(isUnresolvedPluginMarkerFailure(proxied))
      }

      test("the plugins DSL form is recognised") {
        val pluginsDsl =
          "Plugin [id: 'ee.schimke.composeai.preview', version: '1.66.1'] was not found in any of " +
            "the following sources: could not resolve plugin artifact " +
            "'ee.schimke.composeai.preview:ee.schimke.composeai.preview.gradle.plugin:1.66.1'"
        assertTrue(isUnresolvedPluginMarkerFailure(pluginsDsl, version = "1.66.1"))
      }

      test("reads the version out of the coordinate") {
        assertEquals("1.66.1", unresolvedPluginMarkerVersion(raceFailure))
        assertNull(unresolvedPluginMarkerVersion("Could not find something else:1.0.0"))
      }

      test("guidance names the version, the race and the way out") {
        val guidance =
          assertNotNull(
            pluginResolutionGuidance(raceFailure, injectedVersion = "1.66.1", timing = recent),
          )
        assertTrue(guidance.contains("1.66.1"), guidance)
        assertTrue(guidance.contains("not with your project"), guidance)
        assertTrue(guidance.contains("publication window"), guidance)
        assertTrue(guidance.contains("compose-preview pin"), guidance)
        assertTrue(
          guidance.contains(
            "https://plugins.gradle.org/m2/ee/schimke/composeai/preview/" +
              "ee.schimke.composeai.preview.gradle.plugin/1.66.1/",
          ),
          guidance,
        )
      }

      test("guidance attributes the version to the pin that chose it") {
        val guidance =
          assertNotNull(
            pluginResolutionGuidance(
              raceFailure,
              injectedVersion = "1.66.1",
              pinSource = VersionPinSource.GRADLE_PROPERTIES.display,
            ),
          )
        assertTrue(guidance.contains("pinned by gradle.properties"), guidance)
      }

      test("guidance says the CLI chose the version when nothing pinned it") {
        val guidance =
          assertNotNull(pluginResolutionGuidance(raceFailure, injectedVersion = "1.66.1"))
        assertTrue(guidance.contains("the version this CLI bundles"), guidance)
      }

      test("no attribution when the failing version is not the one this run injected") {
        // A module that declares the plugin itself keeps its own version — still worth explaining,
        // but
        // not as "pinned by …", which would name a pin that had nothing to do with it.
        val guidance =
          assertNotNull(
            pluginResolutionGuidance(
              raceFailure,
              injectedVersion = "1.68.0",
              pinSource = VersionPinSource.FLAG.display,
            ),
          )
        assertTrue(guidance.contains("1.66.1"), guidance)
        assertFalse(guidance.contains("pinned by"), guidance)
      }

      test("reads a version that is not numeric or carries build metadata") {
        val snapshot =
          "Could not find ee.schimke.composeai.preview:" +
            "ee.schimke.composeai.preview.gradle.plugin:dev-SNAPSHOT."
        assertEquals("dev-SNAPSHOT", unresolvedPluginMarkerVersion(snapshot))
        val metadata =
          "Could not find ee.schimke.composeai.preview:" +
            "ee.schimke.composeai.preview.gradle.plugin:1.2.3+build, required by: project ':app'"
        assertEquals("1.2.3+build", unresolvedPluginMarkerVersion(metadata))
      }

      test("discovery reporting leads with the race instead of the per-project list") {
        val lines = mutableListOf<String>()
        printDiscoveryFailures(
          listOf(
            ProjectDiscoveryFailure(":app", raceFailure),
            ProjectDiscoveryFailure(":lib", raceFailure),
          ),
          err = { lines += it },
          pluginVersion = "1.66.1",
          timing = recent,
        )
        assertEquals(1, lines.size, "expected one explanation, got $lines")
        assertTrue(lines.single().contains("publication window"), lines.single())
        assertFalse(lines.single().contains("failed to configure during discovery"), lines.single())
      }

      test("a lone marker failure among unrelated ones does not hide them") {
        // One project failing on the marker while others fail for their own reasons is not a reason
        // to hide theirs and send the user away to wait for a publication.
        val lines = mutableListOf<String>()
        printDiscoveryFailures(
          listOf(
            ProjectDiscoveryFailure(":app", raceFailure),
            ProjectDiscoveryFailure(":lib", "Cannot resolve external dependency"),
            ProjectDiscoveryFailure(":data", "PluginApplicationException: boom"),
          ),
          err = { lines += it },
          pluginVersion = "1.66.1",
          timing = recent,
        )
        assertTrue(lines.first().contains("publication window"), lines.first())
        assertTrue(lines.any { it.contains("3 project(s) failed to configure") }, "got $lines")
        assertTrue(lines.any { it.contains(":lib:") }, "got $lines")
        assertTrue(lines.any { it.contains(":data:") }, "got $lines")
      }

      test("discovery reporting is unchanged for ordinary failures") {
        val lines = mutableListOf<String>()
        printDiscoveryFailures(
          listOf(ProjectDiscoveryFailure(":app", "Cannot resolve external dependency")),
          err = { lines += it },
          pluginVersion = "1.66.1",
        )
        assertTrue(lines.first().contains("1 project(s) failed to configure"), "got $lines")
      }

      test("a weeks-old version is not blamed on the publication window") {
        val guidance =
          assertNotNull(
            pluginResolutionGuidance(
              edgeRefusedFailure,
              injectedVersion = "2.77.0",
              timing = weeksOld,
            ),
          )
        assertFalse(guidance.contains("The usual cause is the publication window"), guidance)
        assertFalse(guidance.contains("wait for the publication"), guidance)
        assertTrue(guidance.contains("not the publication window"), guidance)
        assertTrue(guidance.contains("network, mirror or proxy"), guidance)
      }

      test("the network guidance lists every location Gradle searched") {
        val guidance =
          assertNotNull(
            pluginResolutionGuidance(
              edgeRefusedFailure,
              injectedVersion = "2.77.0",
              timing = weeksOld,
            ),
          )
        for (host in listOf("dl.google.com", "plugins.gradle.org/m2", "repo.maven.apache.org")) {
          assertTrue(guidance.contains("  - https://$host"), "missing $host in:\n$guidance")
        }
        // The dependency that actually failed is named, not just the marker that pulled it in.
        assertTrue(
          guidance.contains("ee.schimke.composeai:compose-preview-config:2.77.0"),
          guidance,
        )
        // A probe of a URL Gradle tried, and of an artifact Central always serves.
        assertTrue(guidance.contains("curl -sSI 'https://dl.google.com/"), guidance)
        assertTrue(guidance.contains(MAVEN_CENTRAL_PROBE), guidance)
      }

      test("the version this CLI ships is established once the CLI is a day old") {
        // The 2.79.0 case from the issue: the CLI's own line, three weeks after its release.
        assertEquals(VersionAge.ESTABLISHED, weeksOld.ageOf("2.79.0"))
        assertEquals(VersionAge.ESTABLISHED, weeksOld.ageOf("2.75.0"))
      }

      test("only the line a fresh release published is recent") {
        assertEquals(VersionAge.RECENT, recent.ageOf("1.66.1"))
        // An older pin inside the same day may or may not be recent.
        assertEquals(VersionAge.UNKNOWN, recent.ageOf("1.65.0"))
        // A CLI-only release keeps an older line, published by an earlier release.
        val cliOnly = recent.copy(cliVersion = "1.66.2")
        assertEquals(VersionAge.UNKNOWN, cliOnly.ageOf("1.66.1"))
      }

      test("a version newer than this CLI, or an undated CLI, has an unknown age") {
        assertEquals(VersionAge.UNKNOWN, weeksOld.ageOf("2.80.0"))
        assertEquals(VersionAge.UNKNOWN, weeksOld.ageOf("dev-SNAPSHOT"))
        assertEquals(VersionAge.UNKNOWN, undated.ageOf("2.79.0"))
      }

      test("an unknown age does not assert propagation as the cause") {
        val guidance =
          assertNotNull(
            pluginResolutionGuidance(
              edgeRefusedFailure,
              injectedVersion = "2.77.0",
              timing = undated,
            ),
          )
        assertFalse(guidance.contains("The usual cause is the publication window"), guidance)
        assertFalse(guidance.contains("wait for the publication"), guidance)
        assertTrue(guidance.contains("network, mirror or proxy"), guidance)
        assertTrue(guidance.contains("  - https://repo.maven.apache.org/maven2/"), guidance)
      }

      test("discovery reporting uses the network guidance for an old version") {
        val lines = mutableListOf<String>()
        printDiscoveryFailures(
          listOf(ProjectDiscoveryFailure(":", edgeRefusedFailure)),
          err = { lines += it },
          pluginVersion = "2.77.0",
          timing = weeksOld,
        )
        assertEquals(1, lines.size, "expected one explanation, got $lines")
        assertTrue(lines.single().contains("network, mirror or proxy"), lines.single())
      }

      test("reads the searched locations and failed requests out of Gradle output") {
        val output =
          """
          > Could not find ee.schimke.composeai:compose-preview-config:2.77.0.
            Searched in the following locations:
              - https://mirror.example/maven/ee/schimke/composeai/compose-preview-config/2.77.0/compose-preview-config-2.77.0.pom
            Required by:
                root project :
          > Could not GET 'https://repo.maven.apache.org/maven2/a/b/1/b-1.pom'. Received status code 404
          """
            .trimIndent()
        assertEquals(
          listOf(
            "https://mirror.example/maven/ee/schimke/composeai/compose-preview-config/2.77.0/" +
              "compose-preview-config-2.77.0.pom",
            "https://repo.maven.apache.org/maven2/a/b/1/b-1.pom",
          ),
          searchedLocations(output),
        )
        assertEquals(
          "ee.schimke.composeai:compose-preview-config:2.77.0",
          missingCoordinate(output),
        )
        assertTrue(searchedLocations("no locations here").isEmpty())
      }
    }
}
