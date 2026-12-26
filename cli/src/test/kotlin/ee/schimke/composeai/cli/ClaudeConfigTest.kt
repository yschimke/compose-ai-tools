package ee.schimke.composeai.cli

import de.infix.testBalloon.framework.core.testSuite
import java.io.File
import java.nio.file.Files
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * Claude Code reads its config from `$CLAUDE_CONFIG_DIR` when set, and the compose-ag-plugin plugin
 * provides the server itself; `mcp install` must not add a second copy
 * (yschimke/compose-ai-tools#5648).
 */
val ClaudeConfigTest by testSuite {
  testFixture {
    object {
      val home: File = Files.createTempDirectory("claude-home").toFile()

      fun write(file: File, text: String) {
        file.parentFile.mkdirs()
        file.writeText(text)
      }

      fun installed(vararg keys: String) =
        """{"version":2,"plugins":{${keys.joinToString(",") { "\"$it\":[{\"scope\":\"user\"}]" }}}}"""
    }
  }
    .asContextForEach {
      test("default paths are under home") {
        val config = ClaudeConfig(home, configDirOverride = null)
        assertEquals(File(home, ".claude.json"), config.claudeJson)
        assertEquals(File(home, ".claude/plugins/installed_plugins.json"), config.installedPlugins)
      }

      test("CLAUDE_CONFIG_DIR moves both the json and the plugin list") {
        val dir = File(home, "isolated")
        val config = ClaudeConfig(home, configDirOverride = dir.path)
        assertEquals(File(dir, ".claude.json"), config.claudeJson)
        assertEquals(File(dir, "plugins/installed_plugins.json"), config.installedPlugins)
      }

      test("a blank CLAUDE_CONFIG_DIR is ignored") {
        assertEquals(
          File(home, ".claude.json"),
          ClaudeConfig(home, configDirOverride = " ").claudeJson,
        )
      }

      test("no plugin list means the plugin is not installed") {
        assertFalse(ClaudeConfig(home, configDirOverride = null).pluginInstalled)
      }

      test("the compose-preview plugin from any marketplace counts") {
        val config = ClaudeConfig(home, configDirOverride = null)
        write(
          config.installedPlugins,
          installed("yschimke-skills@yschimke-skills", "compose-preview@compose-ag-plugin"),
        )
        assertTrue(config.pluginInstalled)
      }

      test("the per-tool compose-render plugin counts") {
        val config = ClaudeConfig(home, configDirOverride = null)
        write(config.installedPlugins, installed("compose-render@compose-agent-plugins"))
        assertTrue(config.pluginInstalled)
      }

      test("other plugins with a similar name do not count") {
        val config = ClaudeConfig(home, configDirOverride = null)
        write(
          config.installedPlugins,
          installed("compose-catalogs@compose-ag-plugin", "compose-preview-ci@x"),
        )
        assertFalse(config.pluginInstalled)
      }

      test("an unreadable plugin list is not installed") {
        val config = ClaudeConfig(home, configDirOverride = null)
        write(config.installedPlugins, "not json")
        assertFalse(config.pluginInstalled)
      }

      test("a user-scope entry is reported as a duplicate") {
        val config = ClaudeConfig(home, configDirOverride = null)
        assertFalse(config.hasUserEntry())
        write(
          config.claudeJson,
          """{"mcpServers":{"compose-preview-mcp":{"command":"/bin/compose-preview","args":["mcp","serve"]}}}""",
        )
        assertTrue(config.hasUserEntry())
        assertEquals(
          "remove compose-preview-mcp from ${config.claudeJson.path}: it duplicates the plugin's server " +
            "(claude mcp remove compose-preview-mcp --scope user)",
          duplicateClaudeEntry(config.claudeJson),
        )
      }

      test("mcp repair scans the resolved claude json") {
        val dir = File(home, "isolated")
        assertEquals(
          File(dir, ".claude.json"),
          McpHostRepair.defaultHostFiles(home, null, ClaudeConfig(home, dir.path)).claudeJson,
        )
      }
    }
}
