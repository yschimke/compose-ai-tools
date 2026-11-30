package ee.schimke.composeai.cli

import java.io.BufferedReader
import java.io.File
import java.io.InputStream
import java.io.InputStreamReader
import java.io.OutputStream
import java.io.OutputStreamWriter
import java.io.Writer
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.longOrNull
import kotlinx.serialization.json.put

/**
 * `compose-render mcp call`: one MCP `tools/call` from the command line, for a CI job or a script
 * that cannot hold an MCP session.
 *
 * This is how the CLI reaches every operation that lives only as an MCP tool (`render_matrix`,
 * `record_preview`, the data products, `history_*`): the tool's published schema is the one
 * definition of its input, so there is no flag surface here to keep in step with it
 * (compose-agent-plugins `docs/agent-rules.md`, R2). The launcher starts the server, this client
 * runs the handshake and the call over its stdio, and the process exits with [McpCallOutcome.exit].
 */
internal object McpCall {

  const val PROTOCOL_VERSION: String = "2025-06-18"

  /**
   * Exit codes, from the shared table: 0 ok, 1 tool or server error, 2 the tool reported failure.
   */
  const val EXIT_OK: Int = 0
  const val EXIT_ERROR: Int = 1
  const val EXIT_TOOL_FAILED: Int = 2

  /** What the command asks for. */
  sealed interface Request {
    /** `mcp call --list`: every tool, with its one-line description. */
    data object ListTools : Request

    /** `mcp call <tool> --schema`: the tool's input and output schemas. */
    data class Schema(val tool: String) : Request

    /** `mcp call <tool> [--input <file>|-]`. */
    data class Call(val tool: String, val arguments: JsonObject) : Request
  }

  /** [stdout] is printed as it is; [stderr] lines go to stderr. */
  data class McpCallOutcome(val stdout: String?, val stderr: List<String>, val exit: Int)

  private val PRETTY = Json { prettyPrint = true }

  /**
   * Run [request] against a server already started on [client], announcing [roots] (the project
   * directory) when the server asks for them.
   */
  fun run(client: McpStdioClient, request: Request, roots: List<File>): McpCallOutcome {
    client.roots = roots
    val init =
      client.request(
        "initialize",
        buildJsonObject {
          put("protocolVersion", PROTOCOL_VERSION)
          put("capabilities", buildJsonObject { put("roots", buildJsonObject {}) })
          put(
            "clientInfo",
            buildJsonObject {
              put("name", "${CliName.CURRENT} mcp call")
              put("version", BUNDLE_VERSION)
            },
          )
        },
      )
    init.error?.let {
      return McpCallOutcome(
        null,
        listOf("mcp call: initialize failed: ${it.describe()}"),
        EXIT_ERROR,
      )
    }
    client.notify("notifications/initialized", buildJsonObject {})

    if (request is Request.ListTools || request is Request.Schema) {
      val tools =
        when (val listed = listTools(client)) {
          is Listed.Failed -> return McpCallOutcome(null, listOf(listed.message), EXIT_ERROR)
          is Listed.Tools -> listed.tools
        }
      return when (request) {
        is Request.ListTools ->
          McpCallOutcome(
            tools.joinToString("\n") { tool ->
              val name = tool.string("name") ?: "?"
              val line = tool.string("description")?.lineSequence()?.firstOrNull()?.trim()
              if (line.isNullOrEmpty()) name else "$name  $line"
            },
            emptyList(),
            EXIT_OK,
          )
        is Request.Schema -> {
          val tool =
            tools.firstOrNull { it.string("name") == request.tool }
              ?: return unknownTool(request.tool, tools)
          val schemas = buildJsonObject {
            put("name", request.tool)
            put("inputSchema", tool["inputSchema"] ?: JsonNull)
            put("outputSchema", tool["outputSchema"] ?: JsonNull)
          }
          McpCallOutcome(PRETTY.encodeToString(JsonObject.serializer(), schemas), emptyList(), 0)
        }
        else -> error("unreachable")
      }
    }

    request as Request.Call
    // Check the input against the published schema before the call, so a typo fails with the
    // field's name rather than whatever the tool makes of it.
    val tools =
      when (val listed = listTools(client)) {
        is Listed.Failed -> return McpCallOutcome(null, listOf(listed.message), EXIT_ERROR)
        is Listed.Tools -> listed.tools
      }
    val tool =
      tools.firstOrNull { it.string("name") == request.tool }
        ?: return unknownTool(request.tool, tools)
    val problems =
      (tool["inputSchema"] as? JsonObject)?.let { validate(it, request.arguments) }.orEmpty()
    if (problems.isNotEmpty()) {
      return McpCallOutcome(
        null,
        problems.map { "mcp call ${request.tool}: $it" } +
          "Run `${CliName.CURRENT} mcp call ${request.tool} --schema` for the input schema.",
        EXIT_ERROR,
      )
    }

    val response =
      client.request(
        "tools/call",
        buildJsonObject {
          put("name", request.tool)
          put("arguments", request.arguments)
        },
      )
    response.error?.let {
      return McpCallOutcome(null, listOf("mcp call ${request.tool}: ${it.describe()}"), EXIT_ERROR)
    }
    val result = response.result as? JsonObject ?: buildJsonObject {}
    val failed = (result["isError"] as? JsonPrimitive)?.booleanOrNull == true
    // The typed result when the tool publishes one; otherwise the whole result, content blocks
    // included, so nothing the tool said is dropped.
    val printed = result["structuredContent"] ?: result
    return McpCallOutcome(
      PRETTY.encodeToString(JsonElement.serializer(), printed),
      if (failed) listOf("mcp call ${request.tool}: the tool reported an error") else emptyList(),
      if (failed) EXIT_TOOL_FAILED else EXIT_OK,
    )
  }

  private sealed interface Listed {
    data class Tools(val tools: List<JsonObject>) : Listed

    data class Failed(val message: String) : Listed
  }

  /** Every tool, following `nextCursor` pages. */
  private fun listTools(client: McpStdioClient): Listed {
    val tools = mutableListOf<JsonObject>()
    var cursor: String? = null
    do {
      val response =
        client.request(
          "tools/list",
          buildJsonObject { cursor?.let { put("cursor", it) } },
        )
      response.error?.let {
        return Listed.Failed("mcp call: tools/list failed: ${it.describe()}")
      }
      val result = response.result as? JsonObject ?: break
      (result["tools"] as? JsonArray)?.forEach { (it as? JsonObject)?.let(tools::add) }
      cursor = result.string("nextCursor")?.takeIf { it.isNotEmpty() }
    } while (cursor != null)
    return Listed.Tools(tools)
  }

  private fun unknownTool(name: String, tools: List<JsonObject>): McpCallOutcome {
    val names = tools.mapNotNull { it.string("name") }
    val close = names.filter { it.contains(name, ignoreCase = true) || name.contains(it) }
    return McpCallOutcome(
      null,
      buildList {
        add("mcp call: the server has no tool named `$name`.")
        if (close.isNotEmpty()) add("Did you mean: ${close.joinToString(", ")}?")
        add("Run `${CliName.CURRENT} mcp call --list` for every tool.")
      },
      EXIT_ERROR,
    )
  }

  /**
   * The ways [input] breaks [schema], checked at the top level: required properties, unknown
   * properties when `additionalProperties` is false, and each property's JSON type. Deeper checks
   * are the tool's own; this catches the typos and the wrong shapes a hand-written file has.
   */
  fun validate(schema: JsonObject, input: JsonObject): List<String> {
    val properties = schema["properties"] as? JsonObject ?: JsonObject(emptyMap())
    val problems = mutableListOf<String>()
    (schema["required"] as? JsonArray)
      ?.mapNotNull { (it as? JsonPrimitive)?.contentOrNull }
      ?.filter { it !in input }
      ?.forEach { problems += "missing required property `$it`" }
    val closed = (schema["additionalProperties"] as? JsonPrimitive)?.booleanOrNull == false
    for ((key, value) in input) {
      val property = properties[key] as? JsonObject
      if (property == null) {
        if (closed) {
          problems +=
            "unknown property `$key` (expected one of: ${properties.keys.sorted().joinToString()})"
        }
        continue
      }
      val types = typesOf(property)
      if (types.isNotEmpty() && types.none { matches(it, value) }) {
        problems += "property `$key` should be ${types.joinToString(" or ")}, not ${typeOf(value)}"
      }
    }
    return problems
  }

  private fun typesOf(property: JsonObject): List<String> =
    when (val type = property["type"]) {
      is JsonPrimitive -> listOfNotNull(type.contentOrNull)
      is JsonArray -> type.mapNotNull { (it as? JsonPrimitive)?.contentOrNull }
      else -> emptyList()
    }

  private fun matches(type: String, value: JsonElement): Boolean =
    when (type) {
      "null" -> value is JsonNull
      "object" -> value is JsonObject
      "array" -> value is JsonArray
      "string" -> value is JsonPrimitive && value !is JsonNull && value.isString
      "boolean" -> value is JsonPrimitive && !value.isString && value.booleanOrNull != null
      "integer" -> value is JsonPrimitive && !value.isString && value.longOrNull != null
      "number" ->
        value is JsonPrimitive &&
          !value.isString &&
          value !is JsonNull &&
          value.content.toDoubleOrNull() != null
      else -> true
    }

  private fun typeOf(value: JsonElement): String =
    when {
      value is JsonNull -> "null"
      value is JsonObject -> "an object"
      value is JsonArray -> "an array"
      value is JsonPrimitive && value.isString -> "a string"
      value is JsonPrimitive && value.booleanOrNull != null -> "a boolean"
      else -> "a number"
    }

  private fun JsonObject.string(key: String): String? =
    (this[key] as? JsonPrimitive)?.takeIf { it !is JsonNull }?.contentOrNull
}

/** One JSON-RPC response: [result] or [error]. */
internal data class McpResponse(val result: JsonElement?, val error: JsonObject?)

private fun JsonObject.describe(): String {
  val code = (this["code"] as? JsonPrimitive)?.intOrNull
  val message = (this["message"] as? JsonPrimitive)?.contentOrNull ?: toString()
  return if (code != null) "$message (code $code)" else message
}

/**
 * A minimal MCP client over a server's stdio: newline-delimited JSON-RPC, one request at a time.
 * Notifications and log messages from the server are skipped; the requests it may send back are
 * answered (`roots/list` with [roots], `ping`, and a method-not-found error for anything else).
 */
internal class McpStdioClient(input: InputStream, output: OutputStream) {
  private val reader = BufferedReader(InputStreamReader(input, Charsets.UTF_8))
  private val writer: Writer = OutputStreamWriter(output, Charsets.UTF_8)
  private var nextId = 1
  private val json = Json { ignoreUnknownKeys = true }

  var roots: List<File> = emptyList()

  fun notify(method: String, params: JsonObject) {
    send(
      buildJsonObject {
        put("jsonrpc", "2.0")
        put("method", method)
        put("params", params)
      },
    )
  }

  fun request(method: String, params: JsonObject): McpResponse {
    val id = nextId++
    send(
      buildJsonObject {
        put("jsonrpc", "2.0")
        put("id", id)
        put("method", method)
        put("params", params)
      },
    )
    while (true) {
      val line =
        reader.readLine()
          ?: return McpResponse(
            null,
            buildJsonObject { put("message", "the server closed its output before answering") },
          )
      if (line.isBlank()) continue
      val message =
        runCatching { json.parseToJsonElement(line).jsonObject }.getOrNull()
          ?: continue // Not JSON-RPC: a stray line on stdout is not ours to fail on.
      val messageId = message["id"]
      val serverMethod = (message["method"] as? JsonPrimitive)?.contentOrNull
      when {
        serverMethod != null && messageId != null && messageId !is JsonNull ->
          answer(messageId, serverMethod)
        serverMethod != null -> Unit // A notification: progress, logging, list_changed.
        (messageId as? JsonPrimitive)?.intOrNull == id ->
          return McpResponse(message["result"], message["error"] as? JsonObject)
      }
    }
  }

  private fun answer(id: JsonElement, method: String) {
    send(
      buildJsonObject {
        put("jsonrpc", "2.0")
        put("id", id)
        when (method) {
          "roots/list" ->
            put(
              "result",
              buildJsonObject {
                put(
                  "roots",
                  buildJsonArray {
                    roots.forEach { root ->
                      add(
                        buildJsonObject {
                          put("uri", root.absoluteFile.toURI().toString())
                          put("name", root.absoluteFile.name)
                        },
                      )
                    }
                  },
                )
              },
            )
          "ping" -> put("result", buildJsonObject {})
          else ->
            put(
              "error",
              buildJsonObject {
                put("code", -32601)
                put("message", "${CliName.CURRENT} mcp call does not support $method")
              },
            )
        }
      },
    )
  }

  private fun send(message: JsonObject) {
    writer.write(json.encodeToString(JsonObject.serializer(), message))
    writer.write("\n")
    writer.flush()
  }
}

/** Parsed `mcp call` arguments; [error] is set when they don't make a request. */
internal data class McpCallArgs(
  val request: McpCall.Request?,
  val serverArgs: List<String>,
  val project: File?,
  val timeoutSeconds: Long,
  val error: String? = null,
) {
  companion object {
    const val DEFAULT_TIMEOUT_SECONDS: Long = 900

    /**
     * The directory in a `--project <path>[:<rootName>]` value. The suffix is a root name only when
     * it holds no path separator and the colon is not a Windows drive's (`C:\work\app`).
     */
    internal fun projectDirectory(value: String): File {
      val colon = value.lastIndexOf(':')
      val suffix = if (colon > 1) value.substring(colon + 1) else null
      val named = suffix != null && suffix.isNotEmpty() && '/' !in suffix && '\\' !in suffix
      return File(if (named) value.substring(0, colon) else value)
    }

    /** [readInput] reads `--input`'s file, or stdin for `-`. */
    fun parse(args: List<String>, readInput: (String) -> String): McpCallArgs {
      var tool: String? = null
      var input: String? = null
      var schema = false
      var list = false
      var project: File? = null
      var timeout = DEFAULT_TIMEOUT_SECONDS
      val serverArgs = mutableListOf<String>()
      fun fail(message: String) = McpCallArgs(null, serverArgs, project, timeout, message)
      var i = 0
      while (i < args.size) {
        val arg = args[i]
        val name = arg.substringBefore('=')
        val inline = if ('=' in arg && arg.startsWith("--")) arg.substringAfter('=') else null
        fun value(): String? = inline ?: args.getOrNull(++i)
        when (name) {
          "--input" -> input = value() ?: return fail("--input needs a file, or - for stdin")
          "--schema" -> schema = true
          "--list" -> list = true
          "--timeout" ->
            timeout =
              value()?.toLongOrNull()?.takeIf { it > 0 }
                ?: return fail("--timeout needs a whole number of seconds")
          "--project" -> {
            val path = value() ?: return fail("--project needs a path")
            project = projectDirectory(path)
            serverArgs += listOf("--project", path)
          }
          ReleasedDistribution.MCP.flag -> {
            val path = value() ?: return fail("${ReleasedDistribution.MCP.flag} needs a path")
            serverArgs += listOf(ReleasedDistribution.MCP.flag, path)
          }
          else ->
            if (arg.startsWith("-")) return fail("unknown option $arg")
            else if (tool == null) tool = arg
            else return fail("one tool per call; got `$tool` and `$arg`")
        }
        i++
      }
      val request =
        when {
          list -> McpCall.Request.ListTools
          tool == null -> return fail("name a tool, or pass --list")
          schema -> McpCall.Request.Schema(tool)
          else -> {
            val text = input?.let(readInput)?.trim().orEmpty()
            val parsed =
              if (text.isEmpty()) JsonObject(emptyMap())
              else
                runCatching { Json.parseToJsonElement(text) }
                  .getOrElse {
                    return fail("--input is not JSON: ${it.message}")
                  }
            val arguments =
              parsed as? JsonObject ?: return fail("--input must be a JSON object of arguments")
            McpCall.Request.Call(tool, arguments)
          }
        }
      return McpCallArgs(request, serverArgs, project, timeout)
    }
  }
}
