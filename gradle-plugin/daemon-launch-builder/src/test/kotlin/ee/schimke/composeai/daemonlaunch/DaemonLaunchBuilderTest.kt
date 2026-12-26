package ee.schimke.composeai.daemonlaunch

import com.google.common.truth.Truth.assertThat
import de.infix.testBalloon.framework.core.testSuite
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

val DaemonLaunchBuilderTest by testSuite {
  test("build stamps the current schema version and passes inputs through") {
    val descriptor =
      DaemonLaunchBuilder.build(
        modulePath = ":app",
        variant = "debug",
        mainClass = "ee.schimke.composeai.daemon.DaemonMain",
        classpath = listOf("/a.jar", "/b.jar"),
        jvmArgs = listOf("-Xmx1024m"),
        systemProperties = linkedMapOf("composeai.daemon.protocolVersion" to "1"),
        workingDirectory = "/abs/app",
        manifestPath = "/abs/app/previews.json",
      )

    assertThat(descriptor.schemaVersion).isEqualTo(DAEMON_DESCRIPTOR_SCHEMA_VERSION)
    assertThat(descriptor.modulePath).isEqualTo(":app")
    assertThat(descriptor.variant).isEqualTo("debug")
    assertThat(descriptor.enabled).isTrue()
    assertThat(descriptor.mainClass).isEqualTo("ee.schimke.composeai.daemon.DaemonMain")
    assertThat(descriptor.javaLauncher).isNull()
    assertThat(descriptor.classpath).containsExactly("/a.jar", "/b.jar").inOrder()
    assertThat(descriptor.jvmArgs).containsExactly("-Xmx1024m")
    assertThat(descriptor.systemProperties).containsEntry("composeai.daemon.protocolVersion", "1")
    assertThat(descriptor.workingDirectory).isEqualTo("/abs/app")
    assertThat(descriptor.manifestPath).isEqualTo("/abs/app/previews.json")
  }

  test("encode round-trips through decode") {
    val original =
      DaemonLaunchBuilder.build(
        modulePath = "//app",
        variant = "desktop",
        mainClass = "ee.schimke.composeai.daemon.DaemonMain",
        classpath = listOf("/r.jar"),
        jvmArgs = emptyList(),
        systemProperties = emptyMap(),
        workingDirectory = "/x",
        manifestPath = "/x/p.json",
        enabled = false,
        javaLauncher = "/opt/jdk17/bin/java",
      )

    val json = DaemonLaunchBuilder.encode(original)
    val roundTripped = DaemonLaunchBuilder.decode(json)
    assertThat(roundTripped).isEqualTo(original)
  }

  test("encoded json includes explicit null for javaLauncher when unset") {
    val descriptor =
      DaemonLaunchBuilder.build(
        modulePath = ":app",
        variant = "debug",
        mainClass = "Main",
        classpath = emptyList(),
        jvmArgs = emptyList(),
        systemProperties = emptyMap(),
        workingDirectory = "/x",
        manifestPath = "/x/p.json",
      )
    // explicitNulls = true on the canonical encoder; readers can distinguish "missing" from
    // "set to null" without inspecting field presence.
    assertThat(DaemonLaunchBuilder.encode(descriptor)).contains("\"javaLauncher\": null")
  }

  test("an unset sourceWatch is left out, so released strict readers still parse the file") {
    val descriptor =
      DaemonLaunchBuilder.build(
        modulePath = ":app",
        variant = "debug",
        mainClass = "Main",
        classpath = emptyList(),
        jvmArgs = emptyList(),
        systemProperties = emptyMap(),
        workingDirectory = "/x",
        manifestPath = "/x/p.json",
      )
    val encoded = DaemonLaunchBuilder.encode(descriptor)
    assertThat(encoded).doesNotContain("sourceWatch")
    assertThat(encoded).contains("\"btaCompile\": null")

    val watched =
      DaemonLaunchBuilder.encode(
        descriptor.copy(sourceWatch = SourceWatch(sourceDirs = listOf("/x/src/main/kotlin"))),
      )
    assertThat(DaemonLaunchBuilder.decode(watched).sourceWatch?.sourceDirs)
      .containsExactly("/x/src/main/kotlin")
  }

  test("decode ignores fields a newer builder added") {
    val descriptor =
      DaemonLaunchBuilder.build(
        modulePath = ":app",
        variant = "debug",
        mainClass = "Main",
        classpath = emptyList(),
        jvmArgs = emptyList(),
        systemProperties = emptyMap(),
        workingDirectory = "/x",
        manifestPath = "/x/p.json",
      )
    val newer = DaemonLaunchBuilder.encode(descriptor).replaceFirst("{", "{\"fromTheFuture\": 1,")
    assertThat(DaemonLaunchBuilder.decode(newer)).isEqualTo(descriptor)
  }

  test("published schema metadata matches the descriptor schema version") {
    val resource =
      checkNotNull(
        object {}.javaClass.getResource("/META-INF/compose-preview/daemon-launch-schema.json"),
      )
    val metadata = Json.parseToJsonElement(resource.readText()).jsonObject

    assertThat(metadata["schema"]?.jsonPrimitive?.content)
      .isEqualTo("compose-preview-daemon-launch")
    assertThat(metadata["schemaVersion"]?.jsonPrimitive?.content?.toInt())
      .isEqualTo(DAEMON_DESCRIPTOR_SCHEMA_VERSION)
  }

  test("btaCompile jvmTarget round-trips and is omitted when null") {
    val descriptor =
      DaemonLaunchBuilder.build(
        modulePath = ":app",
        variant = "debug",
        mainClass = "Main",
        classpath = emptyList(),
        jvmArgs = emptyList(),
        systemProperties = emptyMap(),
        workingDirectory = "/x",
        manifestPath = "/x/p.json",
      )
    val baseBta =
      BtaCompileConfig(
        implClasspath = listOf("/impl.jar"),
        compileClasspath = listOf("/cp.jar"),
        compilerPlugins = emptyList(),
        outputDir = "/out",
        moduleName = "app",
        icWorkingDir = "/ic",
      )

    val withoutTarget = DaemonLaunchBuilder.encode(descriptor.copy(btaCompile = baseBta))
    assertThat(withoutTarget).doesNotContain("jvmTarget")
    assertThat(DaemonLaunchBuilder.decode(withoutTarget).btaCompile?.jvmTarget).isNull()

    val withTarget =
      DaemonLaunchBuilder.encode(descriptor.copy(btaCompile = baseBta.copy(jvmTarget = "21")))
    assertThat(withTarget).contains("\"jvmTarget\": \"21\"")
    assertThat(DaemonLaunchBuilder.decode(withTarget).btaCompile?.jvmTarget).isEqualTo("21")
  }
}
