package ee.schimke.composeai.cli

import de.infix.testBalloon.framework.core.testSuite
import ee.schimke.composeai.cli.SharePreviewCommand.Mechanism
import ee.schimke.composeai.cli.SharePreviewCommand.MechanismResult
import ee.schimke.composeai.cli.SharePreviewCommand.Mode
import ee.schimke.composeai.cli.SharePreviewCommand.TargetResult
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

val SharePreviewArgParsingTest by testSuite {
  test("positional args extracted past flags and their values") {
    val args =
      listOf(
        "report.md",
        "--mechanism",
        "branch",
        "--desc",
        "before/after for #123",
        "before.png",
        "after.png",
      )
    assertEquals(
      listOf("report.md", "before.png", "after.png"),
      SharePreviewCommand.parsePositional(args),
    )
  }

  test("value-less flags drop out of positionals") {
    val args =
      listOf("--json", "doc.md", "--public", "a.png", "--allow-non-preview-branch", "b.png")
    assertEquals(listOf("doc.md", "a.png", "b.png"), SharePreviewCommand.parsePositional(args))
  }

  test("unknown flag is skipped without consuming a following positional") {
    val args = listOf("--something", "note.md", "img.png")
    assertEquals(listOf("note.md", "img.png"), SharePreviewCommand.parsePositional(args))
  }
}

val SharePreviewMechanismTest by testSuite {
  test("auto prefers gist when the gh CLI is available") {
    val r =
      SharePreviewCommand.resolveMechanism(
        Mode.REPORT,
        forced = null,
        gistAvailable = { true },
        branchAvailable = { true },
      )
    assertEquals(Mechanism.GIST, (r as MechanismResult.Ok).mechanism)
  }

  test("a configured serve host wins the auto choice") {
    // Unlike `gh` and a git remote — ambient facts about the machine — a serve URL is something
    // the caller set on purpose, so it outranks both.
    val r =
      SharePreviewCommand.resolveMechanism(
        Mode.REPORT,
        forced = null,
        gistAvailable = { true },
        branchAvailable = { true },
        serveAvailable = { true },
      )
    assertEquals(Mechanism.SERVE, (r as MechanismResult.Ok).mechanism)
  }

  test("serve takes a directory, which a gist cannot") {
    val r =
      SharePreviewCommand.resolveMechanism(
        Mode.BULK,
        forced = null,
        gistAvailable = { true },
        branchAvailable = { false },
        serveAvailable = { true },
      )
    assertEquals(Mechanism.SERVE, (r as MechanismResult.Ok).mechanism)
  }

  test("forcing serve without a host says which flag is missing") {
    val r =
      SharePreviewCommand.resolveMechanism(
        Mode.REPORT,
        forced = Mechanism.SERVE,
        gistAvailable = { true },
        branchAvailable = { true },
        serveAvailable = { false },
      )
    val message = (r as MechanismResult.Err).message
    assertTrue(message.contains("--serve-url"), message)
  }

  test("without a serve host the older mechanisms are unchanged") {
    val r =
      SharePreviewCommand.resolveMechanism(
        Mode.REPORT,
        forced = null,
        gistAvailable = { true },
        branchAvailable = { true },
        serveAvailable = { false },
      )
    assertEquals(Mechanism.GIST, (r as MechanismResult.Ok).mechanism)
  }

  test("auto falls back to branch when gh is unavailable") {
    val r =
      SharePreviewCommand.resolveMechanism(
        Mode.REPORT,
        forced = null,
        gistAvailable = { false },
        branchAvailable = { true },
      )
    assertEquals(Mechanism.BRANCH, (r as MechanismResult.Ok).mechanism)
  }

  test("auto errors when neither mechanism is available") {
    val r =
      SharePreviewCommand.resolveMechanism(
        Mode.REPORT,
        forced = null,
        gistAvailable = { false },
        branchAvailable = { false },
      )
    assertTrue(r is MechanismResult.Err)
  }

  test("forced gist errors when gh is unavailable") {
    val r =
      SharePreviewCommand.resolveMechanism(
        Mode.REPORT,
        forced = Mechanism.GIST,
        gistAvailable = { false },
        branchAvailable = { true },
      )
    assertTrue(r is MechanismResult.Err && "gist" in r.message)
  }

  test("bulk directory can never be a gist") {
    val r =
      SharePreviewCommand.resolveMechanism(
        Mode.BULK,
        forced = Mechanism.GIST,
        gistAvailable = { true },
        branchAvailable = { true },
      )
    assertTrue(r is MechanismResult.Err)
  }

  test("bulk directory uses the branch mechanism") {
    val r =
      SharePreviewCommand.resolveMechanism(
        Mode.BULK,
        forced = null,
        gistAvailable = { true },
        branchAvailable = { true },
      )
    assertEquals(Mechanism.BRANCH, (r as MechanismResult.Ok).mechanism)
  }

  test("auto does not probe gh when forced to branch") {
    var gistProbed = false
    SharePreviewCommand.resolveMechanism(
      Mode.REPORT,
      forced = Mechanism.BRANCH,
      gistAvailable = {
        gistProbed = true
        true
      },
      branchAvailable = { true },
    )
    assertTrue(!gistProbed, "forced branch should not shell out to gh auth status")
  }
}

val SharePreviewTargetBranchTest by testSuite {
  test("target derived from current feature branch") {
    val r =
      SharePreviewCommand.resolveTargetBranch(null, "agent/my-change", allowNonPreview = false)
    assertEquals("compose-preview/share/agent/my-change", (r as TargetResult.Ok).branch)
  }

  test("override is used verbatim when valid") {
    val r =
      SharePreviewCommand.resolveTargetBranch(
        "compose-preview/pr",
        "agent/x",
        allowNonPreview = false,
      )
    assertEquals("compose-preview/pr", (r as TargetResult.Ok).branch)
  }

  test("refuses to snapshot from main") {
    val r = SharePreviewCommand.resolveTargetBranch(null, "main", allowNonPreview = false)
    assertTrue(r is TargetResult.Err && "refusing to snapshot" in r.message)
  }

  test("refuses to snapshot from a release branch") {
    val r = SharePreviewCommand.resolveTargetBranch(null, "release/v1.0", allowNonPreview = false)
    assertTrue(r is TargetResult.Err)
  }

  test("detached HEAD with no override errors") {
    val r = SharePreviewCommand.resolveTargetBranch(null, null, allowNonPreview = false)
    assertTrue(r is TargetResult.Err && "--branch" in r.message)
  }

  test("override outside the allowlist needs the escape hatch") {
    val rejected = SharePreviewCommand.resolveTargetBranch("screenshots", "agent/x", false)
    assertTrue(rejected is TargetResult.Err && "--allow-non-preview-branch" in rejected.message)
    val accepted = SharePreviewCommand.resolveTargetBranch("screenshots", "agent/x", true)
    assertTrue(accepted is TargetResult.Ok)
  }

  test("override of main is hard-blocked even with the escape hatch") {
    val r = SharePreviewCommand.resolveTargetBranch("main", "agent/x", allowNonPreview = true)
    assertTrue(r is TargetResult.Err)
  }
}

val SharePreviewBranchValidationTest by testSuite {
  test("compose-preview prefixes pass by default") {
    assertNull(SharePreviewCommand.validateBranch("compose-preview/share/x", false))
    assertNull(SharePreviewCommand.validateBranch("preview_pr", false))
  }

  test("path traversal and refspec syntax rejected") {
    assertNotNull(SharePreviewCommand.validateBranch("../etc", allowNonPreview = true))
    assertNotNull(SharePreviewCommand.validateBranch("compose-preview/pr:main", false))
    assertNotNull(SharePreviewCommand.validateBranch("-force", allowNonPreview = true))
    assertNotNull(SharePreviewCommand.validateBranch("compose-preview/pr@{1}", false))
  }
}

val SharePreviewRawUrlBaseTest by testSuite {
  test("https and ssh github remotes map to raw url base") {
    assertEquals(
      "https://raw.githubusercontent.com/yschimke/compose-ai-tools",
      SharePreviewCommand.githubRawUrlBase("https://github.com/yschimke/compose-ai-tools.git"),
    )
    assertEquals(
      "https://raw.githubusercontent.com/owner/repo",
      SharePreviewCommand.githubRawUrlBase("git@github.com:owner/repo.git"),
    )
  }

  test("loopback web proxy remote maps to raw url base") {
    // Claude Code hosted sessions rewrite `origin` to a loopback proxy that fronts github.com.
    assertEquals(
      "https://raw.githubusercontent.com/yschimke/compose-ai-tools",
      SharePreviewCommand.githubRawUrlBase(
        "http://local_proxy@127.0.0.1:38695/git/yschimke/compose-ai-tools",
      ),
    )
    assertEquals(
      "https://raw.githubusercontent.com/owner/repo",
      SharePreviewCommand.githubRawUrlBase("http://localhost:8080/git/owner/repo.git"),
    )
  }

  test("non-loopback host on a git path is not assumed to be github") {
    assertNull(SharePreviewCommand.githubRawUrlBase("https://ghe.example.com/git/owner/repo"))
  }

  test("non-github and malformed remotes return null") {
    assertNull(SharePreviewCommand.githubRawUrlBase("git@gitlab.com:owner/repo.git"))
    assertNull(SharePreviewCommand.githubRawUrlBase("https://github.com/repo.git"))
    assertNull(SharePreviewCommand.githubRawUrlBase("http://127.0.0.1:38695/git/repo"))
  }
}

val SharePreviewGistUrlTest by testSuite {
  test("extracts gist URL from gh stdout") {
    assertEquals(
      "https://gist.github.com/octocat/abc123def456",
      SharePreviewCommand.extractGistUrl("\nhttps://gist.github.com/octocat/abc123def456\n"),
    )
    assertNull(SharePreviewCommand.extractGistUrl("nothing useful here"))
  }

  test("gist id is the last path segment") {
    assertEquals(
      "abc123def456",
      SharePreviewCommand.parseGistId("https://gist.github.com/octocat/abc123def456"),
    )
    assertEquals(
      "abc123def456",
      SharePreviewCommand.parseGistId("https://gist.github.com/abc123def456"),
    )
  }

  test("raw base preserves username when present") {
    assertEquals(
      "https://gist.githubusercontent.com/octocat/abc123def456/raw",
      SharePreviewCommand.parseRawBase("https://gist.github.com/octocat/abc123def456"),
    )
  }
}

val SharePreviewMessageTest by testSuite {
  test("default message mirrors the CI shape") {
    assertEquals(
      "Preview renders for PR #42 (a1b2c3d4)",
      SharePreviewCommand.defaultMessage("42", "a1b2c3d4e5f6789"),
    )
    assertEquals("Preview renders for PR #42", SharePreviewCommand.defaultMessage("42", null))
    assertEquals("Preview renders", SharePreviewCommand.defaultMessage(null, null))
  }
}
