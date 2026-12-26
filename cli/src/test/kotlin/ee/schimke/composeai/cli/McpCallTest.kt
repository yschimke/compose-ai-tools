package ee.schimke.composeai.cli

import de.infix.testBalloon.framework.core.testSuite
import java.io.File
import java.io.PipedInputStream
import java.io.PipedOutputStream
import java.util.concurrent.CompletableFuture
import java.util.concurrent.TimeUnit
import kotlin.concurrent.thread
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.put

/**
 * `mcp call`: the handshake, the schema check before the call, and the exit codes, against a fake
 * server on piped stdio. The launcher around it (picking and starting the binary) is the same one
 * `mcp serve` uses, pinned by [McpLauncherTest].
 */
val McpCallTest by testSuite {
  test("a call prints the structured result and exits 0") {
    val server = FakeServer(listOf(other, renderTool))
    val outcome =
      run(
        server,
        McpCall.Request.Call(
          "render_preview",
          buildJsonObject {
            put("preview", "Home")
            put("dark", true)
          },
        ),
      )
    assertEquals(0, outcome.exit, outcome.stderr.joinToString())
    assertEquals(
      "a.png",
      (Json.parseToJsonElement(outcome.stdout!!).jsonObject["path"] as JsonPrimitive).content,
    )
    assertTrue(server.initialized)
    val call = server.calls.single()
    assertEquals("render_preview", (call["name"] as JsonPrimitive).content)
    assertContains(
      server.roots!!["result"]!!.jsonObject["roots"].toString(),
      "\"uri\":\"file:/work/app",
    )
  }

  test("a tool that reports an error exits 2 and still prints its result") {
    val server =
      FakeServer(
        listOf(renderTool),
        callResult = """{"isError":true,"content":[{"type":"text","text":"render failed"}]}""",
      )
    val outcome =
      run(
        server,
        McpCall.Request.Call("render_preview", buildJsonObject { put("preview", "Home") }),
      )
    assertEquals(McpCall.EXIT_TOOL_FAILED, outcome.exit)
    assertContains(outcome.stdout!!, "render failed")
  }

  test("input that breaks the schema fails before the call") {
    val server = FakeServer(listOf(renderTool))
    val outcome =
      run(
        server,
        McpCall.Request.Call(
          "render_preview",
          buildJsonObject {
            put("dark", "yes")
            put("darkk", true)
          },
        ),
      )
    assertEquals(McpCall.EXIT_ERROR, outcome.exit)
    assertNull(outcome.stdout)
    assertTrue(server.calls.isEmpty(), "the tool must not be called")
    val text = outcome.stderr.joinToString("\n")
    assertContains(text, "missing required property `preview`")
    assertContains(text, "property `dark` should be boolean, not a string")
    assertContains(text, "unknown property `darkk`")
    assertContains(text, "mcp call render_preview --schema")
  }

  test("an unknown tool names the close ones") {
    val outcome =
      run(
        FakeServer(listOf(other, renderTool)),
        McpCall.Request.Call("render", JsonObject(emptyMap())),
      )
    assertEquals(McpCall.EXIT_ERROR, outcome.exit)
    assertContains(
      outcome.stderr.joinToString("\n"),
      "Did you mean: render_matrix, render_preview?",
    )
  }

  test("list follows every page and prints the first description line") {
    val outcome = run(FakeServer(listOf(other, renderTool)), McpCall.Request.ListTools)
    assertEquals(0, outcome.exit)
    assertEquals("render_matrix\nrender_preview  Render one preview.", outcome.stdout)
  }

  test("schema prints both schemas") {
    val outcome =
      run(FakeServer(listOf(other, renderTool)), McpCall.Request.Schema("render_preview"))
    assertEquals(0, outcome.exit)
    val printed = Json.parseToJsonElement(outcome.stdout!!).jsonObject
    assertNotNull(printed["inputSchema"]?.jsonObject?.get("properties"))
    assertEquals("{\"type\":\"object\"}", printed["outputSchema"].toString())
  }

  test("a server that exits early is an error, not a hang") {
    val toClient = PipedInputStream()
    PipedOutputStream(toClient).close()
    val outcome =
      McpCall.run(
        McpStdioClient(toClient, java.io.ByteArrayOutputStream()),
        McpCall.Request.ListTools,
        roots = emptyList(),
      )
    assertEquals(McpCall.EXIT_ERROR, outcome.exit)
    assertContains(outcome.stderr.single(), "closed its output")
  }

  test("validation accepts integers as numbers and nulls where allowed") {
    val schema = Json.parseToJsonElement(renderTool).jsonObject["inputSchema"]!!.jsonObject
    val input =
      Json.parseToJsonElement("""{"preview":"Home","fontScale":2,"devices":null}""").jsonObject
    assertEquals(emptyList(), McpCall.validate(schema, input))
  }

  test("arguments parse the tool, the input and the server flags") {
    val parsed =
      McpCallArgs.parse(
        listOf("render_preview", "--input", "args.json", "--project=/work/app", "--timeout", "30"),
      ) {
        assertEquals("args.json", it)
        """{"preview":"Home"}"""
      }
    val request = assertIs<McpCall.Request.Call>(parsed.request)
    assertEquals("render_preview", request.tool)
    assertEquals(listOf("--project", "/work/app"), parsed.serverArgs)
    assertEquals(File("/work/app"), parsed.project)
    assertEquals(30, parsed.timeoutSeconds)
  }

  test("arguments reject what is not a request") {
    fun error(vararg args: String, input: String = "{}") =
      McpCallArgs.parse(args.toList()) { input }.error
    assertEquals("name a tool, or pass --list", error())
    assertEquals("unknown option --dark", error("render_preview", "--dark"))
    assertEquals("one tool per call; got `a` and `b`", error("a", "b"))
    assertEquals(
      "--input must be a JSON object of arguments",
      error("a", "--input", "x", input = "[1]"),
    )
    assertContains(error("a", "--input", "x", input = "{nope")!!, "--input is not JSON")
    assertIs<McpCall.Request.Schema>(McpCallArgs.parse(listOf("a", "--schema")) { "" }.request)
    assertIs<McpCall.Request.ListTools>(McpCallArgs.parse(listOf("--list")) { "" }.request)
  }

  test("the project keeps a Windows drive and drops only a root name") {
    assertEquals(File("/work/app"), McpCallArgs.projectDirectory("/work/app"))
    assertEquals(File("/work/app"), McpCallArgs.projectDirectory("/work/app:app"))
    assertEquals(File("C:\\work\\app"), McpCallArgs.projectDirectory("C:\\work\\app"))
    assertEquals(File("C:\\work\\app"), McpCallArgs.projectDirectory("C:\\work\\app:app"))
    assertEquals(File("C:/work/app"), McpCallArgs.projectDirectory("C:/work/app"))
  }
}

private val renderTool =
  """
  {"name":"render_preview","description":"Render one preview.\nMore detail.",
   "inputSchema":{"type":"object","additionalProperties":false,
     "required":["preview"],
     "properties":{"preview":{"type":"string"},"dark":{"type":"boolean"},
                   "fontScale":{"type":"number"},"devices":{"type":["array","null"]}}},
   "outputSchema":{"type":"object"}}
  """
    .trimIndent()

private val other = """{"name":"render_matrix","inputSchema":{"type":"object"}}"""

/**
 * A fake MCP server: answers `initialize`, pages `tools/list` in two, asks the client for its roots
 * before answering `tools/call`, and records what it was called with.
 */
private class FakeServer(
  toolJson: List<String>,
  val callResult: String =
    """{"content":[{"type":"text","text":"ok"}],"structuredContent":{"path":"a.png"}}""",
) {
  // One message per line: compact the fixtures, which are written across several.
  private val tools = toolJson.map { Json.parseToJsonElement(it).toString() }
  val toClient = PipedInputStream(1 shl 16)
  private val serverOut = PipedOutputStream(toClient)
  private val fromClient = PipedOutputStream()
  private val serverIn = PipedInputStream(fromClient, 1 shl 16)
  val calls = mutableListOf<JsonObject>()
  var roots: JsonObject? = null
  var initialized = false

  private fun send(line: String) {
    serverOut.write((line + "\n").toByteArray())
    serverOut.flush()
  }

  val worker = thread {
    val reader = serverIn.bufferedReader()
    // Noise a real server may print: a log notification and a non-JSON line.
    send("""{"jsonrpc":"2.0","method":"notifications/message","params":{"level":"info"}}""")
    while (true) {
      val line = reader.readLine() ?: break
      val message = Json.parseToJsonElement(line).jsonObject
      val id = message["id"]
      when ((message["method"] as? JsonPrimitive)?.contentOrNull) {
        "initialize" ->
          send("""{"jsonrpc":"2.0","id":$id,"result":{"protocolVersion":"2025-06-18"}}""")
        "notifications/initialized" -> initialized = true
        "tools/list" -> {
          val cursor =
            (message["params"]?.jsonObject?.get("cursor") as? JsonPrimitive)?.contentOrNull
          val half = tools.size / 2
          if (cursor == null) {
            send("not json at all")
            send(
              """{"jsonrpc":"2.0","id":$id,"result":{"tools":[${tools.take(half).joinToString(",")}],"nextCursor":"p2"}}""",
            )
          } else {
            send(
              """{"jsonrpc":"2.0","id":$id,"result":{"tools":[${tools.drop(half).joinToString(",")}]}}""",
            )
          }
        }
        "tools/call" -> {
          calls += message["params"]!!.jsonObject
          send("""{"jsonrpc":"2.0","id":"r1","method":"roots/list"}""")
          roots = Json.parseToJsonElement(reader.readLine()).jsonObject
          send("""{"jsonrpc":"2.0","id":$id,"result":$callResult}""")
        }
      }
    }
    serverOut.close()
  }

  fun client() = McpStdioClient(toClient, fromClient)
}

/** Fails after 30 s: a broken handshake would otherwise wait on the pipe for ever. */
private fun run(server: FakeServer, request: McpCall.Request) =
  CompletableFuture.supplyAsync {
      McpCall.run(server.client(), request, roots = listOf(File("/work/app")))
    }
    .get(30, TimeUnit.SECONDS)
