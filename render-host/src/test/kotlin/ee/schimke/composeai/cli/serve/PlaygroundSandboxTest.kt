package ee.schimke.composeai.cli.serve

import de.infix.testBalloon.framework.core.testSuite
import ee.schimke.composeai.testsupport.posixOnly
import java.io.File
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * The playground's per-session sandbox policy (PLAYGROUND.md §6): each profile's jail argv, the
 * JVM-level caps applied regardless of profile, and knob validation that fails at startup instead
 * of running unconfined.
 */
val PlaygroundSandboxTest by testSuite {
  testFixture {
    object {
      val paths =
        PlaygroundSandbox.Paths(
          workDir = File("/tmp/pg/snippet-1"),
          readOnly = listOf(File("/cache/m3.jar"), File("/tmp/pg/snippet-1/classes")),
          javaHome = File("/opt/jdk17"),
        )

      /** A serve host's environment: what a snippet may keep, and what it must not see. */
      val hostEnvironment =
        mapOf(
          "PATH" to "/usr/bin:/bin",
          "HOME" to "/home/serve",
          "LANG" to "C.UTF-8",
          "LC_CTYPE" to "C.UTF-8",
          "SERVE_TOKEN" to "t0ken",
          "SERVE_ADMIN_TOKEN" to "adm1n",
          "SERVE_GITHUB_AUTH_CLIENT_SECRET" to "gh",
          "AWS_SECRET_ACCESS_KEY" to "aws",
          "JAVA_TOOL_OPTIONS" to "-javaagent:/x.jar",
        )

      val envReset = PlaygroundSandbox.environmentCommand(hostEnvironment)
    }
  }
    .asContextForEach {
      test("none carries no jail, only the environment reset") {
        val sandbox = PlaygroundSandbox.NONE
        assertFalse(sandbox.isActive)
        assertEquals(envReset, sandbox.command(paths, hostEnvironment))
        assertEquals(emptyList(), sandbox.jvmArgs(paths.workDir))
      }

      test("the environment reset keeps only the allowlist, in a stable order") {
        assertEquals(
          listOf(
            "env",
            "-i",
            "HOME=/home/serve",
            "LANG=C.UTF-8",
            "LC_CTYPE=C.UTF-8",
            "PATH=/usr/bin:/bin",
          ),
          PlaygroundSandbox.environmentCommand(hostEnvironment, unix = true),
        )
        assertEquals(
          emptyList(),
          PlaygroundSandbox.environmentCommand(hostEnvironment, unix = false),
          "no env(1) to call on a non-Unix host",
        )
      }

      test("retainChildEnvironment narrows a process builder's environment to the allowlist") {
        val builder = ProcessBuilder("true")
        val environment = builder.environment()
        environment.putAll(hostEnvironment)
        environment["TZ"] = "UTC"
        environment["TMPDIR"] = "/tmp"
        environment["JAVA_HOME"] = "/opt/jdk17"

        PlaygroundSandbox.retainChildEnvironment(environment)

        assertTrue(
          builder
            .environment()
            .keys
            .containsAll(setOf("PATH", "HOME", "LANG", "LC_CTYPE", "TZ", "TMPDIR", "JAVA_HOME")),
          builder.environment().keys.toString(),
        )
        assertTrue(
          builder.environment().keys.all {
            it in PlaygroundSandbox.CHILD_ENVIRONMENT || it.startsWith("LC_")
          },
          builder.environment().keys.toString(),
        )
        assertFalse("SERVE_TOKEN" in builder.environment())
        assertFalse("JAVA_TOOL_OPTIONS" in builder.environment())
      }

      test("every profile starts the jvm with a minimal environment") {
        for (profile in PlaygroundSandbox.Profile.entries) {
          val sandbox =
            if (profile == PlaygroundSandbox.Profile.CUSTOM)
              PlaygroundSandbox.parseProfile("custom:firejail --net=none").getOrThrow()
            else PlaygroundSandbox(profile = profile)
          for (candidate in listOf(sandbox, sandbox.droppingJail())) {
            val argv = candidate.command(paths, hostEnvironment)
            val clearedByJail = "--clearenv" in argv
            assertTrue(
              clearedByJail || argv.takeLast(envReset.size) == envReset,
              "$profile (dropped=${candidate.jailDropped}) must end in the reset: $argv",
            )
            assertTrue(
              argv.none { it.startsWith("SERVE_") || it.startsWith("AWS_") || "t0ken" in it },
              "no host-only value may reach the argv: $argv",
            )
          }
        }
        // bwrap already clears the environment and points HOME at the work dir; a trailing reset
        // would
        // undo that, so it has none.
        val bwrap =
          PlaygroundSandbox(profile = PlaygroundSandbox.Profile.BWRAP)
            .command(paths, hostEnvironment)
        assertEquals("--", bwrap.last())
        assertFalse("env" in bwrap, bwrap.toString())
      }

      // env(1) is a Unix tool.
      test(
        "a snippet jvm launched behind the argv does not see the host environment",
        testConfig = posixOnly,
      ) {
        val workDir = kotlin.io.path.createTempDirectory("pg-env").toFile()
        try {
          val builder = ProcessBuilder()
          builder.environment().putAll(hostEnvironment - "PATH")
          val parent = builder.environment().toMap()
          // `env` in place of `java`: the child prints the environment it was actually started
          // with.
          builder.command(
            PlaygroundSandbox.NONE.command(paths.copy(workDir = workDir), parent) + listOf("env"),
          )
          builder.directory(workDir).redirectErrorStream(true)
          val process = builder.start()
          val output = process.inputStream.bufferedReader().readText()
          assertEquals(0, process.waitFor(), output)
          val names = output.lines().filter { "=" in it }.map { it.substringBefore('=') }.toSet()

          assertTrue("HOME" in names, output)
          assertFalse("SERVE_TOKEN" in names, output)
          assertFalse("SERVE_ADMIN_TOKEN" in names, output)
          assertFalse("AWS_SECRET_ACCESS_KEY" in names, output)
          assertFalse("JAVA_TOOL_OPTIONS" in names, output)
          assertTrue(
            names.all { it in PlaygroundSandbox.CHILD_ENVIRONMENT || it.startsWith("LC_") },
            names.toString(),
          )
        } finally {
          workDir.deleteRecursively()
        }
      }

      test("bwrap unshares the network, clears the env, and leaves exactly one writable path") {
        val argv = PlaygroundSandbox(profile = PlaygroundSandbox.Profile.BWRAP).command(paths)

        assertEquals("bwrap", argv.first())
        assertTrue("--unshare-net" in argv, "egress must be unshared: $argv")
        assertTrue("--die-with-parent" in argv)
        // The serve JVM's env carries operator secrets (--admin-token); a snippet must not read
        // them.
        assertTrue("--clearenv" in argv)
        // The JDK and every classpath entry are read-only…
        assertTrue(
          argv.windowed(3).any { it == listOf("--ro-bind-try", "/opt/jdk17", "/opt/jdk17") },
        )
        assertTrue(
          argv.windowed(3).any { it == listOf("--ro-bind-try", "/cache/m3.jar", "/cache/m3.jar") },
        )
        // …and the work dir is the ONLY --bind (read-write) in the whole argv.
        val writableBinds = argv.windowed(3).filter { it[0] == "--bind" }
        assertEquals(
          listOf(listOf("--bind", "/tmp/pg/snippet-1", "/tmp/pg/snippet-1")),
          writableBinds,
          "exactly one writable path, the session work dir",
        )
        assertEquals("--", argv.last(), "the jail argv must terminate before the JVM command")
      }

      test("unshare blocks egress and pids without needing bubblewrap") {
        val argv = PlaygroundSandbox(profile = PlaygroundSandbox.Profile.UNSHARE).command(paths)

        assertEquals("unshare", argv.first())
        assertTrue("--net" in argv)
        assertTrue("--pid" in argv)
        assertTrue("--kill-child" in argv, "the jailed JVM must die with the serve host")
        // It sees the host filesystem, which is exactly why it does not claim containment — and so
        // cannot pass the --public gate on its declared properties alone.
        assertFalse(PlaygroundSandbox.Profile.UNSHARE.declaresFilesystemContained)
      }

      test("systemd carries the cgroup caps and its own runtime deadline") {
        val argv =
          PlaygroundSandbox(
              profile = PlaygroundSandbox.Profile.SYSTEMD,
              memoryMb = 2048,
              cpus = 1.5,
              pids = 64,
              ttlSeconds = 300,
            )
            .command(paths)

        assertTrue("MemoryMax=2048M" in argv)
        assertTrue("CPUQuota=150%" in argv)
        assertTrue("TasksMax=64" in argv)
        // A transient *scope* takes cgroup properties only. Service exec-context settings would
        // fail
        // unit creation outright, so a scope must never be handed one — and the profile must not
        // claim
        // the isolation those settings would have provided.
        assertTrue(argv.none { it.startsWith("PrivateNetwork") }, argv.toString())
        assertTrue(argv.none { it.startsWith("ProtectSystem") }, argv.toString())
        assertTrue(argv.none { it.startsWith("NoNewPrivileges") }, argv.toString())
        assertFalse(PlaygroundSandbox.Profile.SYSTEMD.declaresEgressBlocked)
        assertFalse(PlaygroundSandbox.Profile.SYSTEMD.declaresFilesystemContained)
        assertTrue(PlaygroundSandbox.Profile.SYSTEMD.declaresResourceCaps)
      }

      test("strict is systemd caps wrapping the bwrap jail") {
        val argv = PlaygroundSandbox(profile = PlaygroundSandbox.Profile.STRICT).command(paths)

        assertEquals("systemd-run", argv.first())
        assertTrue(argv.indexOf("systemd-run") < argv.indexOf("bwrap"))
        assertTrue("--unshare-net" in argv)
        // The only built-in that provides every property the --public gate asks for.
        assertTrue(
          PlaygroundSandbox.Profile.entries.filter {
            it.declaresEgressBlocked && it.declaresFilesystemContained && it.declaresResourceCaps
          } == listOf(PlaygroundSandbox.Profile.STRICT),
        )
      }

      test("jvm caps bound heap and cpu on every active profile") {
        val sandbox =
          PlaygroundSandbox(profile = PlaygroundSandbox.Profile.BWRAP, memoryMb = 2048, cpus = 1.2)

        val jvmArgs = sandbox.jvmArgs(paths.workDir)

        // Three quarters of the budget: the rest is metaspace / code cache / Skiko native, which a
        // cgroup counts too — a heap sized at the full budget gets OOM-killed before -Xmx ever
        // bites.
        assertEquals(1536, sandbox.heapMb())
        assertTrue("-Xmx1536m" in jvmArgs)
        assertTrue("-XX:ActiveProcessorCount=2" in jvmArgs)
        assertTrue("-XX:+ExitOnOutOfMemoryError" in jvmArgs)
        assertTrue(jvmArgs.any { it.startsWith("-Djava.io.tmpdir=") && it.endsWith("snippet-1") })
      }

      test("jailed robolectric launch resolves dependencies from the host maven repository") {
        val sandbox = PlaygroundSandbox(profile = PlaygroundSandbox.Profile.BWRAP)
        val base = linkedMapOf("robolectric.graphicsMode" to "NATIVE")

        val fromHome =
          sandbox.robolectricSystemProperties(
            base = base,
            mavenRepoLocal = null,
            userHome = "/root",
          )
        assertEquals("NATIVE", fromHome["robolectric.graphicsMode"])
        assertEquals("/root/.m2/repository", fromHome["maven.repo.local"])

        val overridden =
          sandbox.robolectricSystemProperties(
            base = base,
            mavenRepoLocal = "/cache/maven",
            userHome = "/ignored",
          )
        assertEquals("/cache/maven", overridden["maven.repo.local"])
      }

      test("unsandboxed robolectric launch stays unchanged") {
        val base = linkedMapOf("robolectric.graphicsMode" to "NATIVE")

        assertTrue(
          PlaygroundSandbox.NONE.robolectricSystemProperties(
            base = base,
            mavenRepoLocal = "/cache/maven",
            userHome = "/root",
          ) === base,
        )
      }

      test("custom carries the operator argv verbatim and claims nothing") {
        val sandbox = PlaygroundSandbox.parseProfile("custom:firejail --net=none").getOrThrow()

        assertEquals(PlaygroundSandbox.Profile.CUSTOM, sandbox.profile)
        assertEquals(
          listOf("firejail", "--net=none") + envReset,
          sandbox.command(paths, hostEnvironment),
        )
        assertFalse(PlaygroundSandbox.Profile.CUSTOM.declaresEgressBlocked)
      }

      test("profile parsing is fail-closed on nonsense") {
        assertEquals(PlaygroundSandbox.NONE, PlaygroundSandbox.parseProfile(null).getOrThrow())
        assertEquals(PlaygroundSandbox.NONE, PlaygroundSandbox.parseProfile("  ").getOrThrow())
        assertTrue(PlaygroundSandbox.parseProfile("docker").isFailure)
        assertTrue(PlaygroundSandbox.parseProfile("custom:").isFailure)
        // `custom` without an argv is not a profile name.
        assertTrue(PlaygroundSandbox.parseProfile("custom").isFailure)
      }

      test("resource knobs are validated so a typo fails at startup") {
        val base = PlaygroundSandbox(profile = PlaygroundSandbox.Profile.BWRAP)

        assertTrue(PlaygroundSandbox.validate(base).isSuccess)
        assertTrue(PlaygroundSandbox.validate(base.copy(memoryMb = 15)).isFailure)
        assertTrue(PlaygroundSandbox.validate(base.copy(cpus = 0.0)).isFailure)
        assertTrue(PlaygroundSandbox.validate(base.copy(pids = 1)).isFailure)
        assertTrue(PlaygroundSandbox.validate(base.copy(ttlSeconds = 5)).isFailure)
        // …but an inert sandbox is never rejected: `none` has no caps to get wrong.
        assertTrue(PlaygroundSandbox.validate(PlaygroundSandbox.NONE.copy(memoryMb = 15)).isSuccess)
      }

      test("the default ttl outlives a preview token so sessions end by expiry, not by the axe") {
        assertTrue(PlaygroundSandbox.DEFAULT_TTL_SECONDS > PlaygroundTokenStore.DEFAULT_TTL_SECONDS)
      }

      test("dropping the jail removes the argv and keeps every cap") {
        // The recovery for a jail that cannot launch on this host. The argv is what fails to spawn,
        // so
        // it is the only thing that goes; the caps are the half that actually protects the box.
        val dropped = PlaygroundSandbox(profile = PlaygroundSandbox.Profile.UNSHARE).droppingJail()

        assertEquals(
          envReset,
          dropped.command(paths, hostEnvironment),
          "no jail argv survives the drop — only the environment reset",
        )
        assertTrue(dropped.isActive, "still active — otherwise the caps would go too")
        assertTrue("-Xmx1152m" in dropped.jvmArgs(paths.workDir))
        assertTrue(
          dropped.jvmArgs(paths.workDir).any { it.startsWith("-XX:ActiveProcessorCount=") },
        )
        assertTrue("-XX:+ExitOnOutOfMemoryError" in dropped.jvmArgs(paths.workDir))
        assertEquals(
          PlaygroundSandbox.DEFAULT_TTL_SECONDS,
          dropped.ttlSeconds,
          "the hard kill still arms",
        )
      }

      test("a dropped jail says so, so a log or status is never mistaken for containment") {
        val dropped = PlaygroundSandbox(profile = PlaygroundSandbox.Profile.BWRAP).droppingJail()

        assertTrue("jail dropped" in dropped.describe(), dropped.describe())
        // The profile id is retained: what the operator ASKED for stays visible next to what
        // happened.
        assertTrue("bwrap" in dropped.describe(), dropped.describe())
      }

      test("the profiles excluded from the drop are exactly those whose caps live in the argv") {
        // The set ServeCommand refuses on: `systemd`/`strict` enforce their caps through the
        // systemd-run prefix, so dropping the argv drops the enforcement. Pinned so a future
        // cgroup-backed profile can't silently get the caps-only fallback.
        val capBacked =
          PlaygroundSandbox.Profile.entries.filter { it.declaresResourceCaps }.map { it.id }.toSet()

        assertEquals(setOf("systemd", "strict"), capBacked)

        val strict = PlaygroundSandbox(profile = PlaygroundSandbox.Profile.STRICT)
        assertTrue(
          strict.command(paths).any { it.startsWith("MemoryMax=") },
          "the enforceable cap is in the argv, which is what makes dropping it unsafe",
        )
        assertTrue(
          strict.jvmArgs(paths.workDir).none { it.startsWith("MemoryMax") },
          "and jvmArgs cannot replace it",
        )
      }

      test("dropping is inert for every profile that had no argv anyway") {
        val none = PlaygroundSandbox.NONE.droppingJail()
        assertEquals(envReset, none.command(paths, hostEnvironment))
        assertFalse(none.isActive, "none stays none — there was nothing to drop")
      }
    }
}

/**
 * The `--public` admission decision. Two independent postures admit the lane: contained (a sandbox
 * that proved containment; every uncertain state is a refusal) and repo-access-gated (GitHub auth
 * limits callers to collaborators). Only anonymous and uncontained is refused outright.
 */
val PlaygroundPublicGateTest by testSuite {
  testFixture {
    object {
      val bwrap = PlaygroundSandbox(profile = PlaygroundSandbox.Profile.BWRAP)

      val cleanProbe =
        PlaygroundSandboxProbe.Report(
          ran = true,
          egressBlocked = true,
          filesystemContained = true,
          processIsolated = true,
          workDirWritable = true,
        )

      fun assertAllowed(decision: PlaygroundPublicGate.Decision): String {
        val allow = decision as? PlaygroundPublicGate.Decision.Allow
        requireNotNull(allow) { "expected Allow, got $decision" }
        return allow.detail
      }

      fun assertRefused(decision: PlaygroundPublicGate.Decision): String {
        val refuse = decision as? PlaygroundPublicGate.Decision.Refuse
        requireNotNull(refuse) { "expected Refuse, got $decision" }
        return refuse.reason
      }
    }
  }
    .asContextForEach {
      test("a token-gated host serves with or without a sandbox") {
        assertTrue(
          PlaygroundPublicGate.decide(
            isPublic = false,
            repoAccessGated = false,
            sandbox = PlaygroundSandbox.NONE,
            probe = null,
          ) is PlaygroundPublicGate.Decision.Allow,
        )
        assertTrue(
          PlaygroundPublicGate.decide(
            isPublic = false,
            repoAccessGated = false,
            sandbox = bwrap,
            probe = null,
          ) is PlaygroundPublicGate.Decision.Allow,
        )
      }

      test("public with no sandbox is refused, as before Phase 4") {
        val decision =
          PlaygroundPublicGate.decide(
            isPublic = true,
            repoAccessGated = false,
            sandbox = PlaygroundSandbox.NONE,
            probe = null,
          )

        val refusal = assertRefused(decision)
        assertTrue("--playground-sandbox" in refusal, refusal)
      }

      test("public with a sandbox but no probe result is refused") {
        assertRefused(
          PlaygroundPublicGate.decide(
            isPublic = true,
            repoAccessGated = false,
            sandbox = bwrap,
            probe = null,
          ),
        )
      }

      test("public is refused when the jail could not even launch") {
        val refusal =
          assertRefused(
            PlaygroundPublicGate.decide(
              isPublic = true,
              repoAccessGated = false,
              sandbox = bwrap,
              probe =
                PlaygroundSandboxProbe.Report(ran = false, detail = "bwrap: command not found"),
            ),
          )
        assertTrue("bwrap: command not found" in refusal, refusal)
      }

      test("public is refused when any single check fails") {
        val leaks = cleanProbe.copy(egressBlocked = false)
        val refusal = assertRefused(PlaygroundPublicGate.decide(true, false, bwrap, leaks))
        assertTrue("outbound network reachable" in refusal, refusal)

        assertRefused(
          PlaygroundPublicGate.decide(
            true,
            false,
            bwrap,
            cleanProbe.copy(filesystemContained = false),
          ),
        )
        assertRefused(
          PlaygroundPublicGate.decide(true, false, bwrap, cleanProbe.copy(processIsolated = false)),
        )
        // A jail so tight the render can't write its PNG is also a refusal — it would fail every
        // run.
        assertRefused(
          PlaygroundPublicGate.decide(true, false, bwrap, cleanProbe.copy(workDirWritable = false)),
        )
      }

      test("public is allowed on a verified, resource-capped sandbox") {
        val strict = PlaygroundSandbox(profile = PlaygroundSandbox.Profile.STRICT)

        val decision =
          PlaygroundPublicGate.decide(
            isPublic = true,
            repoAccessGated = false,
            sandbox = strict,
            probe = cleanProbe,
          )

        val allow = decision as? PlaygroundPublicGate.Decision.Allow
        requireNotNull(allow) { "expected Allow, got $decision" }
        assertTrue("verified" in allow.detail, allow.detail)
      }

      test("a sealed jail with no cpu or pid cap is still refused under public") {
        // bwrap contains a snippet perfectly and caps nothing: -Xmx bounds heap,
        // ActiveProcessorCount
        // only sizes JVM pools, and the probe cannot measure either. A snippet could spin CPU-bound
        // threads until the box starves, so containment alone is not admission.
        val refusal = assertRefused(PlaygroundPublicGate.decide(true, false, bwrap, cleanProbe))

        assertTrue("no CPU or process-count cap" in refusal, refusal)
        assertTrue("strict" in refusal, refusal)

        val unshare = PlaygroundSandbox(profile = PlaygroundSandbox.Profile.UNSHARE)
        assertRefused(PlaygroundPublicGate.decide(true, false, unshare, cleanProbe))
      }

      test("a custom profile that proves itself is admitted, one that does not is not") {
        val custom = PlaygroundSandbox.parseProfile("custom:my-jail --net=none").getOrThrow()

        assertTrue(
          PlaygroundPublicGate.decide(true, false, custom, cleanProbe)
            is PlaygroundPublicGate.Decision.Allow,
          "a custom jail is admitted on evidence, not on its name",
        )
        assertRefused(
          PlaygroundPublicGate.decide(true, false, custom, cleanProbe.copy(egressBlocked = false)),
        )
      }

      test("a repo-access-gated public host is admitted with no sandbox at all") {
        // Issue #3210: the routes already reject anyone without access to --github-auth-repo, so
        // the
        // snippet is a collaborator's, not a stranger's — the same trust level as the token-gated
        // posture, which `decide` admits with no sandbox.
        val allow =
          assertAllowed(
            PlaygroundPublicGate.decide(
              isPublic = true,
              repoAccessGated = true,
              sandbox = PlaygroundSandbox.NONE,
              probe = null,
            ),
          )

        assertTrue("repo-access-gated" in allow, allow)
        assertTrue("no sandbox" in allow, allow)
      }

      test("a repo-access-gated public host keeps a configured sandbox, as defence in depth") {
        // bwrap is refused as an *admission basis* (no cpu/pid cap) but must still be applied when
        // the
        // lane is admitted on repo access — and the log must not read as if containment let it in.
        val allow =
          assertAllowed(
            PlaygroundPublicGate.decide(
              isPublic = true,
              repoAccessGated = true,
              sandbox = bwrap,
              probe = cleanProbe,
            ),
          )

        assertTrue("repo-access-gated" in allow, allow)
        assertTrue("defence in depth" in allow, allow)
      }

      test("repo-access gating does not rescue a jail that failed its probe from being reported") {
        // The lane still serves — admission never rested on the jail here — so this is an Allow.
        // The
        // ServeCommand caller is what warns; the gate's job is only not to refuse.
        assertAllowed(
          PlaygroundPublicGate.decide(
            isPublic = true,
            repoAccessGated = true,
            sandbox = bwrap,
            probe = cleanProbe.copy(egressBlocked = false),
          ),
        )
      }

      test("anonymous and uncontained names both remedies") {
        // Issue #3214: the refusal an operator hits on a container that cannot jail a snippet used
        // to
        // point only at --playground-sandbox, which that box cannot satisfy. GitHub auth is the way
        // out, so the message has to say so.
        val refusal =
          assertRefused(
            PlaygroundPublicGate.decide(
              isPublic = true,
              repoAccessGated = false,
              sandbox = PlaygroundSandbox.NONE,
              probe = null,
            ),
          )

        assertTrue("--github-auth-repo" in refusal, refusal)
        assertTrue("--playground-sandbox" in refusal, refusal)
      }

      test("the anonymous contained posture says it is anonymous") {
        // Still admitted (PLAYGROUND.md §6's designed posture), but an operator must not read
        // "admitted" and assume sign-in is enforced.
        val strict = PlaygroundSandbox(profile = PlaygroundSandbox.Profile.STRICT)

        val allow =
          assertAllowed(
            PlaygroundPublicGate.decide(
              isPublic = true,
              repoAccessGated = false,
              sandbox = strict,
              probe = cleanProbe,
            ),
          )

        assertTrue("ANONYMOUS" in allow, allow)
      }

      test("a jail that cannot launch is still refused when containment is the admission basis") {
        // The safety property the auto-fallback rests on. ServeCommand only drops a jail AFTER the
        // gate has admitted the lane, so this refusal is what keeps the fallback from ever handing
        // an
        // anonymous --public host an uncontained playground: it never gets past `decide`.
        val refusal =
          assertRefused(
            PlaygroundPublicGate.decide(
              isPublic = true,
              repoAccessGated = false,
              sandbox = bwrap,
              probe = PlaygroundSandboxProbe.Report(ran = false, detail = "bwrap: not found"),
            ),
          )

        assertTrue("bwrap: not found" in refusal, refusal)
      }

      test("a repo-access-gated host with an unlaunchable jail is admitted, so it can fall back") {
        // The mirror of the case above: here the lane is admitted on WHO can reach it, so the dead
        // jail is a degradation to report rather than a reason to refuse — which is exactly the
        // state
        // ServeCommand converts into a caps-only sandbox.
        assertAllowed(
          PlaygroundPublicGate.decide(
            isPublic = true,
            repoAccessGated = true,
            sandbox = bwrap,
            probe = PlaygroundSandboxProbe.Report(ran = false, detail = "bwrap: not found"),
          ),
        )
      }
    }
}
