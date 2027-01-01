package ee.schimke.composeai.cli

import ee.schimke.composeai.previewdata.PreviewModule
import ee.schimke.composeai.previewdata.PreviewResult
import java.io.File
import java.security.MessageDigest
import kotlin.system.exitProcess
import kotlinx.serialization.EncodeDefault
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import okio.Path.Companion.toPath

// Wire shape of `<module>/build/compose-previews/resources.json` (from
// `composePreviewDiscoverAndroidResources`), duplicated from the plugin's
// RenderResourceManifest.kt.

@Serializable
data class ResourceVariant(
  val qualifiers: String? = null,
  val shape: String? = null,
  /** An adaptive icon in every launcher shape at once; [shape] is null. */
  val shapeSheet: Boolean = false,
)

@Serializable
data class ResourceCapture(
  val variant: ResourceVariant? = null,
  val renderOutput: String = "",
  val cost: Float = 1.0f,
)

@Serializable
data class ResourcePreview(
  val id: String,
  val type: String,
  val sourceFiles: Map<String, String> = emptyMap(),
  val captures: List<ResourceCapture> = emptyList(),
)

@Serializable
data class ManifestReference(
  val source: String,
  val componentKind: String,
  val componentName: String? = null,
  val attributeName: String,
  val resourceType: String,
  val resourceName: String,
)

@Serializable
data class ResourceManifest(
  val module: String,
  val variant: String,
  val resources: List<ResourcePreview> = emptyList(),
  val manifestReferences: List<ManifestReference> = emptyList(),
)

// CLI output DTOs: manifest entries enriched with PNG path, sha256 and `changed` against per-module
// state.

@Serializable
data class ResourceCaptureResult(
  val variant: ResourceVariant? = null,
  /** Module-relative renderOutput path verbatim from `resources.json`. */
  val renderOutput: String = "",
  /** Absolute path to the rendered PNG / GIF on disk. `null` when missing. */
  val pngPath: String? = null,
  /** sha256 of the rendered file. `null` when missing. */
  val sha256: String? = null,
  /** True when sha256 differs from the prior `compose-preview show-resources` run. */
  val changed: Boolean? = null,
  /**
   * Why this capture produced no PNG, from `resource-render-errors.json` (`failed`, `skipped` =
   * known degradation, `not-found`); null when it rendered.
   */
  val error: String? = null,
  /** `failed` | `skipped` | `not-found` — the [error]'s category; `null` when [error] is null. */
  val errorStatus: String? = null,
)

/** Sidecar the resource renderer writes its per-capture failures/fallbacks into (see renderer). */
private const val RESOURCE_RENDER_ERRORS_SIDECAR = "resource-render-errors.json"

@Serializable
private data class ResourceRenderError(
  val id: String = "",
  val renderOutput: String = "",
  val status: String = "",
  val message: String = "",
)

@Serializable
private data class ResourceRenderErrorReport(val entries: List<ResourceRenderError> = emptyList())

@Serializable
data class ResourcePreviewResult(
  val id: String,
  val module: String,
  val type: String,
  val sourceFiles: Map<String, String> = emptyMap(),
  val captures: List<ResourceCaptureResult> = emptyList(),
  /** First capture's PNG path. Kept for back-compat parity with [PreviewResult]. */
  val pngPath: String? = null,
  /** First capture's sha256. */
  val sha256: String? = null,
  /** First capture's `changed` flag. */
  val changed: Boolean? = null,
)

internal fun ResourcePreviewResult.anyChanged(): Boolean = captures.any { it.changed == true }

/**
 * `skipped` in [ResourceCaptureResult.errorStatus]: a known degradation, the resource-side
 * counterpart of `Capture.optional`, so the missing PNG is tagged as expected.
 */
internal const val RESOURCE_ERROR_STATUS_SKIPPED = "skipped"

/** Tag for one `show-resources` row — see `previewStatusTag` for the composable-side rule. */
internal fun resourceStatusTag(r: ResourcePreviewResult): String =
  when {
    r.pngPath != null -> if (r.anyChanged()) " [changed]" else ""
    r.captures.isNotEmpty() &&
      r.captures.all { it.pngPath != null || it.errorStatus == RESOURCE_ERROR_STATUS_SKIPPED } ->
      " [no PNG, skipped]"
    else -> " [no PNG]"
  }

/** [resourceStatusTag] for one capture row of a multi-variant resource. */
internal fun resourceCaptureStatusTag(c: ResourceCaptureResult): String =
  when {
    c.pngPath != null -> if (c.changed == true) " [changed]" else ""
    c.errorStatus == RESOURCE_ERROR_STATUS_SKIPPED -> " [no PNG, skipped]"
    else -> " [no PNG]"
  }

/**
 * Versioned envelope for `compose-preview show-resources --json`, distinct from the composable
 * schema; bump when [ResourcePreviewResult]'s shape changes.
 */
@Serializable
data class ResourceListResponse(
  val schema: String = SHOW_RESOURCES_SCHEMA,
  val resources: List<ResourcePreviewResult>,
  val counts: PreviewCounts? = null,
  val manifestReferences: List<ManifestReference> = emptyList(),
)

@OptIn(ExperimentalSerializationApi::class)
@Serializable
data class BriefResourceListResponse(
  @EncodeDefault val schema: String = SHOW_RESOURCES_BRIEF_SCHEMA,
  val resources: List<BriefResourceResult>,
  val counts: PreviewCounts? = null,
)

@Serializable
data class BriefResourceResult(
  val id: String,
  val module: String? = null,
  val type: String,
  val captures: List<BriefResourceCapture>,
)

@Serializable
data class BriefResourceCapture(
  val png: String? = null,
  val sha: String? = null,
  val changed: Boolean? = null,
  /** Qualifier string ('xhdpi', 'night-xhdpi'); omitted when null. */
  val qualifiers: String? = null,
  /** Adaptive icon shape; omitted when null. */
  val shape: String? = null,
)

internal const val SHOW_RESOURCES_SCHEMA = "compose-preview-show-resources/v1"
internal const val SHOW_RESOURCES_BRIEF_SCHEMA = "compose-preview-show-resources-brief/v1"

@Serializable private data class ResourceCliState(val shas: Map<String, String> = emptyMap())

private val resourceJson = Json {
  ignoreUnknownKeys = true
  prettyPrint = true
  encodeDefaults = true
}

private val briefResourceJson = Json {
  ignoreUnknownKeys = true
  prettyPrint = false
  encodeDefaults = false
}

/**
 * `compose-preview show-resources` — [ShowCommand]'s sibling for Android XML resource previews.
 * Runs `:<module>:composePreviewRenderAndroidResources`, walks `resources.json`, and emits one row
 * per (resource id, capture variant) with the same id / png / sha / changed shape. Separate from
 * `show` (own envelope and state file) because the workflows are disjoint and neither should pay
 * for or disturb the other.
 */
class ShowResourcesCommand(args: List<String>) : Command(args) {
  private val jsonOutput = "--json" in args

  /** The Gradle arguments [run] passes to the resource render task. Visible for tests. */
  internal fun resourceRenderGradleArguments(): List<String> = gradleArgsWithForce()

  override fun run() {
    // Only Android modules (with an `AndroidManifest.xml`) have the resource task, even with an
    // explicit `--module`; a friendly message beats a "task not found" trace.
    val outcome =
      renderModules(
        silenceStdout = jsonOutput,
        moduleFilter = { isAndroidModule(it) },
        taskFor = { ":${it.gradlePath}:composePreviewRenderAndroidResources" },
        gradleArguments = gradleArgsWithForce(),
      )
    if (outcome.modules.isEmpty()) {
      if (jsonOutput) println(encodeResourceResponse(emptyList(), emptyList()))
      else println("No Android modules with the resource preview pipeline found.")
      // Flush before exitProcess, which doesn't drain stdout (a redirected `--json` would be
      // empty).
      System.out.flush()
      exitProcess(0)
    }
    if (!outcome.buildOk) {
      System.err.println("Resource render failed")
      System.out.flush()
      exitProcess(2)
    }

    val modules = outcome.modules
    val manifests = readAllResourceManifests(modules)
    if (manifests.isEmpty() || manifests.all { it.second.resources.isEmpty() }) {
      if (jsonOutput) println(encodeResourceResponse(emptyList(), emptyList()))
      else println("No Android resource previews found.")
      // Resources are opt-out, so exit 0 rather than 3 when a workspace legitimately has none.
      System.out.flush()
      exitProcess(0)
    }

    val all = buildResourceResults(manifests)
    val filtered = applyResourceFilters(all)
    val allReferences = manifests.flatMap { it.second.manifestReferences }

    if (filtered.isEmpty()) {
      if (jsonOutput) println(encodeResourceResponse(emptyList(), allReferences, all))
      else println("No resource previews matched.")
      System.out.flush()
      exitProcess(3)
    }

    if (jsonOutput) {
      println(encodeResourceResponse(filtered, allReferences, all))
    } else {
      printText(modules, filtered)
    }

    val missing = filtered.filter { r -> r.captures.any { it.pngPath == null } }
    if (missing.isNotEmpty()) {
      // Honour `--missing-renders` as ShowCommand does: the diagnostic always prints, but only
      // `fail` bumps the exit to 2.
      val policy = missingRendersPolicy?.lowercase()
      val prefix =
        if (policy in setOf("warn", "ignore")) "missing-renders policy=$policy — " else ""
      System.err.println(
        "${prefix}Resource render completed but produced no PNG for ${missing.size} of " +
          "${filtered.size} resource preview(s):",
      )
      for (r in missing) {
        val nullCaptures = r.captures.filter { it.pngPath == null }
        val nullVariants =
          nullCaptures
            .joinToString(", ") { c ->
              val label = c.renderOutput.ifBlank { "default" }
              // Append the renderer's reason (from the sidecar) so the log says *why* it's missing.
              if (c.error != null) "$label (${c.errorStatus ?: "error"}: ${c.error})" else label
            }
            .ifEmpty { "default" }
        val moduleTag = if (r.module.isNotBlank()) " (${r.module})" else ""
        System.err.println("  - ${r.id}$moduleTag — no PNG for: $nullVariants")
      }
      System.out.flush()
      if (shouldFailOnMissingRenders()) exitProcess(2)
    }
    System.out.flush()
  }

  /**
   * `true` when [module] has an `AndroidManifest.xml` in a standard location — the cheap signal
   * that it participates in the Android resource pipeline (the task is only registered by
   * `AndroidPreviewSupport`).
   */
  private fun isAndroidModule(module: PreviewModule): Boolean =
    sequenceOf(
        "src/main/AndroidManifest.xml",
        "src/AndroidManifest.xml",
        "src/debug/AndroidManifest.xml",
      )
      .map { module.projectDir.resolve(it) }
      .any { it.exists() }

  private fun readResourceManifest(module: PreviewModule): ResourceManifest? {
    val manifestFile = module.projectDir.resolve("build/compose-previews/resources.json")
    if (!manifestFile.exists()) return null
    return resourceJson.decodeFromString(fileSystem.read(manifestFile.path.toPath()) { readUtf8() })
  }

  /**
   * The renderer's `resource-render-errors.json` for [module] as `renderOutput -> error`; empty
   * when absent.
   */
  private fun readRenderErrors(module: PreviewModule): Map<String, ResourceRenderError> {
    // Inside the task's declared output subtree so up-to-date / build-cache carry it with the PNGs.
    val sidecar =
      module.projectDir.resolve(
        "build/compose-previews/renders/resources/$RESOURCE_RENDER_ERRORS_SIDECAR",
      )
    if (!sidecar.exists()) return emptyMap()
    return try {
      resourceJson
        .decodeFromString<ResourceRenderErrorReport>(
          fileSystem.read(sidecar.path.toPath()) { readUtf8() },
        )
        .entries
        .associateBy { it.renderOutput }
    } catch (_: Exception) {
      emptyMap()
    }
  }

  private fun readAllResourceManifests(
    modules: List<PreviewModule>,
  ): List<Pair<PreviewModule, ResourceManifest>> = modules.mapNotNull { module ->
    readResourceManifest(module)?.let { module to it }
  }

  private fun buildResourceResults(
    manifests: List<Pair<PreviewModule, ResourceManifest>>,
  ): List<ResourcePreviewResult> {
    val out = mutableListOf<ResourcePreviewResult>()
    for ((module, manifest) in manifests) {
      val prior = readResourceState(module).shas
      val updated = mutableMapOf<String, String>()
      val renderErrors = readRenderErrors(module)

      for (resource in manifest.resources) {
        val captureResults =
          resource.captures.mapIndexed { index, capture ->
            val pngFile =
              capture.renderOutput
                .takeIf { it.isNotEmpty() }
                ?.let { module.projectDir.resolve("build/compose-previews/$it") }
                ?.takeIf { it.exists() }
            val sha = pngFile?.let { sha256Hex(it) }
            // `<id>` for the first capture, `<id>#<n>` after, matching the composable state keys.
            val key = if (index == 0) resource.id else "${resource.id}#$index"
            val changed: Boolean? =
              when {
                sha == null -> null
                prior[key] == null -> true
                else -> prior[key] != sha
              }
            if (sha != null) updated[key] = sha
            // Only when the PNG is missing, so a stale entry can't mask a good render.
            val renderError = if (pngFile == null) renderErrors[capture.renderOutput] else null
            ResourceCaptureResult(
              variant = capture.variant,
              renderOutput = capture.renderOutput,
              pngPath = pngFile?.absolutePath,
              sha256 = sha,
              changed = changed,
              error = renderError?.message,
              errorStatus = renderError?.status,
            )
          }
        val first = captureResults.firstOrNull()
        out +=
          ResourcePreviewResult(
            id = resource.id,
            module = module.gradlePath,
            type = resource.type,
            sourceFiles = resource.sourceFiles,
            captures = captureResults,
            pngPath = first?.pngPath,
            sha256 = first?.sha256,
            changed = first?.changed,
          )
      }
      writeResourceState(module, ResourceCliState(shas = updated))
    }
    return out
  }

  private fun applyResourceFilters(all: List<ResourcePreviewResult>): List<ResourcePreviewResult> =
    all.filter {
      // `--preview` is honoured in its id forms only (resources have no class or function). This
      // filters output, not the render: the resource task takes no id filter.
      val matches =
        previewIdMatchesRequest(it.id, exactId = exactId, filter = filter, previewRef = previewRef)
      matches && (!changedOnly || it.anyChanged())
    }

  private fun encodeResourceResponse(
    results: List<ResourcePreviewResult>,
    references: List<ManifestReference>,
    countsScope: List<ResourcePreviewResult>? = null,
  ): String {
    val counts = countsScope?.let { resourceCountsOf(it) }
    if (brief) {
      val multiModule = results.map { it.module }.distinct().size > 1
      val brief = results.map { r ->
        BriefResourceResult(
          id = r.id,
          module = r.module.takeIf { multiModule },
          type = r.type,
          captures =
            r.captures.map { c ->
              BriefResourceCapture(
                png = c.pngPath,
                sha = c.sha256?.take(12),
                changed = c.changed,
                qualifiers = c.variant?.qualifiers,
                shape = c.variant?.shape,
              )
            },
        )
      }
      return briefResourceJson.encodeToString(
        BriefResourceListResponse.serializer(),
        BriefResourceListResponse(resources = brief, counts = counts),
      )
    }
    return resourceJson.encodeToString(
      ResourceListResponse.serializer(),
      ResourceListResponse(resources = results, counts = counts, manifestReferences = references),
    )
  }

  private fun resourceCountsOf(results: List<ResourcePreviewResult>) =
    PreviewCounts(
      total = results.size,
      changed = results.count { it.anyChanged() },
      unchanged = results.count { !it.anyChanged() && it.captures.any { c -> c.pngPath != null } },
      missing = results.count { it.captures.all { c -> c.pngPath == null } },
    )

  private fun printText(modules: List<PreviewModule>, results: List<ResourcePreviewResult>) {
    var lastModule: String? = null
    for (r in results) {
      if (modules.size > 1 && r.module != lastModule) {
        println("[${r.module}]")
        lastModule = r.module
      }
      val statusTag = resourceStatusTag(r)
      val shaTag = r.sha256?.let { "  sha=${it.take(12)}" } ?: ""
      println("${r.id} (${r.type})$statusTag$shaTag")
      if (r.captures.size <= 1) {
        if (r.pngPath != null) println("  ${r.pngPath}")
      } else {
        for (c in r.captures) {
          val tag = resourceCaptureStatusTag(c)
          val coord =
            listOfNotNull(
                c.variant?.qualifiers,
                c.variant?.shape,
                "launcher shapes".takeIf { c.variant?.shapeSheet == true },
              )
              .joinToString(" · ")
              .ifEmpty {
                "default"
              }
          println("  [$coord]$tag ${c.pngPath ?: ""}")
        }
      }
    }
  }

  private fun stateFile(module: PreviewModule): File =
    // Separate from `.cli-state.json` so neither feature disturbs the other's diff signal.
    module.projectDir.resolve("build/compose-previews/.cli-state-resources.json")

  private fun readResourceState(module: PreviewModule): ResourceCliState {
    val f = stateFile(module)
    if (!f.exists()) return ResourceCliState()
    return try {
      val text = fileSystem.read(f.path.toPath()) { readUtf8() }
      resourceJson.decodeFromString(ResourceCliState.serializer(), text)
    } catch (e: Exception) {
      if (verbose)
        System.err.println(
          "Warning: corrupt resource state file ${f.path}, resetting: ${e.message}",
        )
      ResourceCliState()
    }
  }

  private fun writeResourceState(module: PreviewModule, state: ResourceCliState) {
    val f = stateFile(module)
    f.parentFile?.mkdirs()
    fileSystem.write(f.path.toPath()) {
      writeUtf8(resourceJson.encodeToString(ResourceCliState.serializer(), state))
    }
  }

  private fun sha256Hex(file: File): String {
    val md = MessageDigest.getInstance("SHA-256")
    file.inputStream().buffered().use { stream ->
      val buf = ByteArray(8192)
      while (true) {
        val n = stream.read(buf)
        if (n < 0) break
        md.update(buf, 0, n)
      }
    }
    return md.digest().joinToString("") { "%02x".format(it) }
  }
}
