package ee.schimke.composeai.cli

import ee.schimke.composeai.io.SystemFileSystem
import ee.schimke.composeai.io.composeAiCacheDir
import java.io.File
import java.security.MessageDigest
import okio.FileSystem
import okio.Path.Companion.toPath

/**
 * Auto-inject the `ee.schimke.composeai.preview` plugin via `--init-script`, so the CLI works on
 * projects that haven't applied it. Mirrors the VS Code extension's `initScript.ts` (see its docs
 * for the rationale). Idempotent: a project that already applies the plugin is a no-op. CI
 * materialises this same script via `compose-preview init-script --path`.
 *
 * Opt-out: `--no-auto-inject`, `COMPOSE_PREVIEW_NO_AUTO_INJECT=1`, or a root settings file that
 * `includeBuild("gradle-plugin")`s the plugin source (this repo's samples), where a Maven classpath
 * would conflict.
 */
const val INIT_SCRIPT_FILENAME = "apply-compose-ai-preview.init.gradle.kts"

/**
 * The Kotlin-DSL init-script body with [pluginVersion] baked in. Lockstep with VS Code's
 * `renderInitScript`.
 */
internal fun renderInitScript(pluginVersion: String): String =
  """// Compose Preview auto-inject init script.
//
// Materialised by the compose-preview CLI and passed via --init-script on
// every Gradle invocation the CLI makes. Applies ee.schimke.composeai.preview
// (version pinned to $pluginVersion) to every project that already applies
// com.android.application, com.android.library, or org.jetbrains.compose —
// so consumers don't have to edit their build files. Disable per-run with
// --no-auto-inject or COMPOSE_PREVIEW_NO_AUTO_INJECT=1.
//
// Application uses pluginManager.withPlugin(...) (not afterEvaluate) so AGP
// finalizeDsl / onVariants callbacks register before the DSL lock.
//
// Pre-applied detection is *per project*: for each subproject whose build
// file declares the plugin with a version — either literal
// `id("...") version "..."` or via `alias(libs.plugins.<x>)` where the
// version catalog maps <x> to this plugin id — we skip the buildscript
// classpath injection for that project. Gradle's plugins {} DSL rejects
// `id(...) version "..."` when the same plugin is also on the buildscript
// classpath ("the plugin is already on the classpath with an unknown
// version, so compatibility cannot be checked"), and the user's own
// declaration provides resolution via plugin marker repos. Projects that
// don't declare the plugin themselves still get the buildscript classpath
// injection so the withPlugin / pluginManager.apply path can find the
// plugin class — this is what mixed-shape multi-module projects need
// (e.g. an `:app` module that applies the plugin via catalog alias, plus
// a sibling `:rc-components` android-library module that doesn't; the init
// script's withPlugin("com.android.library") hook fires in rc-components
// too and the plugin must be resolvable from its buildscript classpath).
// The withPlugin hooks in projects that already apply the plugin no-op via
// the plugins.hasPlugin(...) guard.
//
// `mavenLocal()` is added to the buildscript / settings repos automatically
// when [pluginVersion] ends in `-SNAPSHOT` — the only place an unpublished
// SNAPSHOT plugin can live is `~/.m2`, so a SNAPSHOT CLI that doesn't seed
// it is unusable. Released CLIs leave `~/.m2` untouched: the plugin is on
// Plugin Portal / Maven Central, and widening the search surface to local
// snapshots would only invite accidental version mismatches.
// `COMPOSE_PREVIEW_INIT_USE_MAVEN_LOCAL=1` still forces the seed on for
// non-SNAPSHOT runs — used by the gradle-plugin functional tests, which
// publish the CLI's own release version to `~/.m2` and resolve from there
// rather than Maven Central.
//
// Modules that apply `com.android.kotlin.multiplatform.library` (AGP 9's
// KMP-Android library plugin) are auto-injected like any other Compose module —
// the init script's `withPlugin("com.android.kotlin.multiplatform.library")` hook
// applies the plugin, and the plugin's own apply() routes them through the
// Compose Multiplatform Desktop pipeline (the matching withPlugin hook in
// ComposePreviewPlugin -> ComposePreviewTasks.registerDesktopTasks). So the
// canonical layout — a `:shared` module with an `androidMain` target plus a
// `jvm("desktop")` target (samples/cmp-shared) — previews without the user
// pre-applying `id("ee.schimke.composeai.preview")` themselves.
//
// A pure KMP-Android module with NO `jvm("desktop")` target has no JVM-flavoured
// runtime classpath, so the desktop renderer can't drive it: its only runtime
// config is `androidRuntimeClasspath`, which carries `*-android` Compose AARs
// that reference `android.os.Parcelable` and explode in a host JVM. That case
// fails soft in the plugin — `validateComposePreviewDesktopRenderClasspath`
// aborts the render task with an actionable "add a `jvm("desktop")` target"
// message, and the discovery / Tooling-API model paths resolve leniently — so
// auto-injecting the plugin id build-wide never crashes the whole query.
//
// When the consumer's settings file declares `exclusiveContent { ... }`
// inside `pluginManagement { repositories { ... } }` (the Confetti shape;
// issues #1470, #1482), Gradle 9.3+ rejects *adding* to
// `buildscript.repositories` from any project. We detect that shape and
// fork the behaviour per-project: modules that have their own
// `buildscript { repositories { ... } }` declared get the classpath dep
// injected (resolution can succeed via the consumer's repos); modules
// that don't are skipped entirely (the classpath dep would be unresolvable
// and would `Cannot resolve external dependency ... because no
// repositories are defined`, crashing the whole Tooling API query — the
// 0.11.8 regression). Skipped modules silently miss the plugin — there is no
// log because auto-inject is meant to be invisible; users who want previews on
// such a module can add `plugins { id("ee.schimke.composeai.preview") }` themselves.
//
// PR #1483 tried to dodge the validation by loading the plugin via init-
// script classpath. That works for the validation but breaks every AGP-
// touching code path at runtime — our plugin references
// `AndroidComponentsExtension` etc. directly, and an init-script-loaded
// plugin sits on a *sibling* classloader of AGP, so the JVM throws
// `NoClassDefFoundError` the moment any AGP-aware path runs. The current
// approach keeps the plugin on the project's buildscript classloader so
// AGP visibility stays intact.

import org.gradle.api.configuration.BuildFeatures
import org.gradle.kotlin.dsl.support.serviceOf

val pluginVersion = "$pluginVersion"
val useMavenLocal = pluginVersion.endsWith("-SNAPSHOT") ||
    System.getenv("COMPOSE_PREVIEW_INIT_USE_MAVEN_LOCAL") == "1"

var composeAiPreviewPreAppliedDirs: Set<java.io.File> = emptySet()
var composeAiPreviewSettingsHasExclusiveContent: Boolean = false
// The build's settings, kept at settingsEvaluated so the buildscript repositories added at
// beforeEvaluate can copy its plugin repositories once every init script has had its say.
var composeAiPreviewSettings: org.gradle.api.initialization.Settings? = null
// Projects that declare their own `buildscript { repositories { ... } }` block — populated
// at settingsEvaluated time. Only consulted when composeAiPreviewSettingsHasExclusiveContent
// is true: in that case we can't add repos to buildscript.repositories ourselves (Gradle
// 9.3+ validation), so the only projects where our classpath dep can possibly resolve are
// the ones that already have their own buildscript repos. For all other projects we skip
// the injection entirely to avoid `Cannot resolve external dependency ... because no
// repositories are defined` failures that crash the whole Tooling API query (issue from
// 0.11.8 follow-up).
var composeAiPreviewProjectsWithOwnBuildscriptRepos: Set<java.io.File> = emptySet()

fun composeAiPreviewCatalogAccessors(rootDir: java.io.File): List<Regex> {
    val catalog = java.io.File(rootDir, "gradle/libs.versions.toml")
    if (!catalog.isFile) return emptyList()
    val text = runCatching { catalog.readText() }.getOrNull() ?: return emptyList()
    val pluginsHeader = Regex("(?m)^\\[plugins\\]\\s*${'$'}").find(text) ?: return emptyList()
    val sectionStart = pluginsHeader.range.last + 1
    val nextSection = Regex("(?m)^\\[").find(text, sectionStart)
    val section = text.substring(sectionStart, nextSection?.range?.first ?: text.length)
    val entryRe = Regex(
        "(?m)^[ \\t]*([A-Za-z0-9_.\\-]+)\\s*=\\s*(?:" +
            "\\{[^}]*\\bid\\s*=\\s*\"ee\\.schimke\\.composeai\\.preview\"[^}]*\\}|" +
            "\"ee\\.schimke\\.composeai\\.preview(?::[^\"]*)?\"" +
            ")"
    )
    return entryRe.findAll(section).map { match ->
        val accessor = match.groupValues[1].replace(Regex("[-_]"), ".")
        Regex("\\blibs\\s*\\.\\s*plugins\\s*\\.\\s*" + Regex.escape(accessor) + "\\b")
    }.toList()
}

// Strips // line comments and /* */ block comments so a documentation line like
// `// id("ee.schimke.composeai.preview") version "..."` (or the alias variant)
// doesn't get treated as a real declaration and disable classpath injection for
// projects that actually need auto-inject.
fun composeAiPreviewStripComments(source: String): String {
    val sb = StringBuilder(source.length)
    var i = 0
    while (i < source.length) {
        val c = source[i]
        val next = source.getOrNull(i + 1)
        if (c == '/' && next == '/') {
            val newline = source.indexOf('\n', i)
            if (newline < 0) break
            i = newline
        } else if (c == '/' && next == '*') {
            val end = source.indexOf("*/", i + 2)
            i = if (end < 0) source.length else end + 2
        } else {
            sb.append(c)
            i++
        }
    }
    return sb.toString()
}

fun scanForComposeAiPreviewDeclaration(
    rootDir: java.io.File,
    projectDirs: List<java.io.File>,
): Set<java.io.File> {
    val catalogAccessors = composeAiPreviewCatalogAccessors(rootDir)
    val literalVersionedRe = Regex(
        "\\bid\\s*[(\\s]\\s*[\"']ee\\.schimke\\.composeai\\.preview[\"']\\s*\\)?\\s*(?:\\.\\s*)?version\\b"
    )
    val declared = LinkedHashSet<java.io.File>()
    for (dir in projectDirs) {
        for (name in listOf("build.gradle.kts", "build.gradle")) {
            val buildFile = java.io.File(dir, name)
            if (!buildFile.isFile) continue
            val raw = runCatching { buildFile.readText() }.getOrNull() ?: continue
            val text = composeAiPreviewStripComments(raw)
            if (literalVersionedRe.containsMatchIn(text)) {
                declared.add(dir)
                break
            }
            if (catalogAccessors.any { it.containsMatchIn(text) }) {
                declared.add(dir)
                break
            }
        }
    }
    return declared
}

// Detects whether the build's settings file declares `exclusiveContent { ... }` inside
// `pluginManagement { repositories { ... } }`, either directly or by sharing repository handlers
// (e.g. Confetti's `listOf(repositories, dependencyResolutionManagement.repositories).forEach`
// pattern). Gradle 9.3+ rejects adding to `buildscript.repositories` from any project once that's
// in place, so we use this signal to skip our buildscript classpath injection wholesale.
//
// Detection is text-based — scanning a settings script for `exclusiveContent` references plus
// either a `pluginManagement` block or the listOf-with-pluginManagement-shared-repos pattern.
// We can't introspect the live RepositoryHandler reliably (Gradle's internal
// ExclusiveContentRepository wrapper isn't a stable API), but the text scan is robust enough:
// false positives just degrade auto-inject to a no-op in builds that didn't actually need it
// disabled.
fun composeAiPreviewSettingsDeclaresExclusiveContent(settingsDir: java.io.File): Boolean {
    val candidates = listOf(
        java.io.File(settingsDir, "settings.gradle.kts"),
        java.io.File(settingsDir, "settings.gradle"),
    )
    for (file in candidates) {
        if (!file.isFile) continue
        val raw = runCatching { file.readText() }.getOrNull() ?: continue
        val text = composeAiPreviewStripComments(raw)
        // Cheap early exit: no `exclusiveContent` anywhere → no risk.
        if (!Regex("\\bexclusiveContent\\b").containsMatchIn(text)) continue
        // The validation only fires for exclusiveContent in `pluginManagement.repositories`. The
        // common shapes:
        //   1. Direct: `pluginManagement { repositories { ... exclusiveContent { ... } ... } }`
        //   2. Shared: `pluginManagement { listOf(repositories,
        //      dependencyResolutionManagement.repositories).forEach { ... exclusiveContent ... } }`
        //   3. Indirect via a helper function called from `pluginManagement {}`
        // Walk the file looking for a `pluginManagement` block; if `exclusiveContent` appears
        // anywhere inside that block's braces, the conflict is live. We balance braces by simple
        // depth counting — string literals and other Kotlin-DSL niceties are out of scope, which
        // matches what we already do for the comment-stripper.
        var i = 0
        while (i < text.length) {
            val match =
                Regex("\\bpluginManagement\\b").find(text, i) ?: break
            // Skip to the opening brace, ignoring whitespace.
            var j = match.range.last + 1
            while (j < text.length && text[j].isWhitespace()) j++
            if (j >= text.length || text[j] != '{') {
                i = match.range.last + 1
                continue
            }
            // Brace-balance to find the matching close.
            var depth = 1
            var k = j + 1
            while (k < text.length && depth > 0) {
                when (text[k]) {
                    '{' -> depth++
                    '}' -> depth--
                }
                k++
            }
            val blockEnd = if (depth == 0) k - 1 else text.length
            val block = text.substring(j + 1, blockEnd)
            if (Regex("\\bexclusiveContent\\b").containsMatchIn(block)) return true
            i = blockEnd + 1
        }
    }
    return false
}

// Returns project directories that declare their own `buildscript { repositories { ... } }`
// block. Brace-balance walks the build script: find `buildscript`, find its `{...}` body,
// then check whether that body contains a `repositories` declaration. Used exclusively in
// the exclusiveContent branch to decide where our classpath dep can possibly resolve.
fun scanForProjectsWithBuildscriptRepos(
    projectDirs: List<java.io.File>,
): Set<java.io.File> {
    val declared = LinkedHashSet<java.io.File>()
    for (dir in projectDirs) {
        for (name in listOf("build.gradle.kts", "build.gradle")) {
            val buildFile = java.io.File(dir, name)
            if (!buildFile.isFile) continue
            val raw = runCatching { buildFile.readText() }.getOrNull() ?: continue
            val text = composeAiPreviewStripComments(raw)
            var i = 0
            var found = false
            while (i < text.length && !found) {
                val match = Regex("\\bbuildscript\\b").find(text, i) ?: break
                var j = match.range.last + 1
                while (j < text.length && text[j].isWhitespace()) j++
                if (j >= text.length || text[j] != '{') {
                    i = match.range.last + 1
                    continue
                }
                var depth = 1
                var k = j + 1
                while (k < text.length && depth > 0) {
                    when (text[k]) {
                        '{' -> depth++
                        '}' -> depth--
                    }
                    k++
                }
                val blockEnd = if (depth == 0) k - 1 else text.length
                val block = text.substring(j + 1, blockEnd)
                if (Regex("\\brepositories\\b").containsMatchIn(block)) {
                    declared.add(dir)
                    found = true
                }
                i = blockEnd + 1
            }
            if (found) break
        }
    }
    return declared
}

// Skip composite-included builds entirely — both the settings scan and the `allprojects`
// injection. The init script is evaluated once per build in a composite (root + each
// `includeBuild(...)`), so without this guard `allprojects { buildscript { repositories { ... } } }`
// fires for the included build's projects too. That breaks any included build whose
// `pluginManagement.repositories` declares `exclusiveContent { ... }`: Gradle 9.3+ rejects
// adding to `buildscript.repositories` once exclusiveContent is in
// `settings.pluginManagement.repositories` (e.g. Confetti's `:build-logic`, which excludes
// `com.apollographql.execution` SNAPSHOTs to an Apollo bucket). Included builds in this pattern
// are conventionally plugin builds (`build-logic`, `gradle-conventions`) that don't host
// `@Preview` composables, so injecting the plugin classpath there is unnecessary — and the
// existing pre-applied / KMP-Android scans only walk the *root* build's project hierarchy
// anyway, so included-build projects were never tracked. An included build's `Gradle` instance
// has a non-null `parent`; the root build's is `null`.
val composeAiPreviewIsIncludedBuild = gradle.parent != null

gradle.settingsEvaluated {
    if (composeAiPreviewIsIncludedBuild) return@settingsEvaluated
    composeAiPreviewSettings = this

    // This init script's `allprojects { buildscript { … } }` injection (below) is a cross-project
    // configuration that Isolated Projects forbids: under IP the build aborts with "Project ':'
    // cannot access 'Project.buildscript' functionality on subprojects via 'allprojects'". There
    // is no IP-safe init-script mechanism that puts an AGP-aware plugin on every project's
    // buildscript classloader, so auto-inject simply can't run under IP. settingsEvaluated fires
    // BEFORE the allprojects violation, so a warning here is the one place reliably delivered to
    // the user driving the CLI / MCP / VS Code workflow. `BuildFeatures` (Gradle 8.5+) is the
    // supported active-IP probe; runCatching keeps older Gradle from breaking the script.
    //
    // The CLI itself passes ISOLATED_PROJECTS_OFF_ARGS on every auto-injected invocation, so this
    // warning is for the caller who runs `./gradlew --init-script <this>` by hand (CI matrices,
    // the docs' manual repro) and hasn't turned IP off.
    val composeAiPreviewIpActive =
        runCatching { gradle.serviceOf<BuildFeatures>().isolatedProjects.active.get() }
            .getOrDefault(false)
    if (composeAiPreviewIpActive) {
        logger.warn(
            "compose-preview: Isolated Projects is enabled " +
                "(org.gradle.isolated-projects / org.gradle.unsafe.isolated-projects). " +
                "Auto-inject configures projects via " +
                "`allprojects { }`, which Isolated Projects rejects, so discovery/render will fail. " +
                "Disable Isolated Projects for compose-preview runs " +
                "(-Dorg.gradle.isolated-projects=false on Gradle 9.7+, " +
                "-Dorg.gradle.unsafe.isolated-projects=false before that), or apply " +
                "id(\"ee.schimke.composeai.preview\") manually in each module's build script."
        )
    }

    val projectDirs = mutableListOf<java.io.File>()
    fun collect(descriptor: org.gradle.api.initialization.ProjectDescriptor) {
        projectDirs.add(descriptor.projectDir)
        descriptor.children.forEach { collect(it) }
    }
    collect(rootProject)
    composeAiPreviewPreAppliedDirs = scanForComposeAiPreviewDeclaration(rootDir, projectDirs)
    composeAiPreviewSettingsHasExclusiveContent =
        composeAiPreviewSettingsDeclaresExclusiveContent(settingsDir)
    // Only walk the buildscript-repos scan when it matters — in the non-exclusiveContent
    // path we add repos ourselves, so we don't care whether the project already has any.
    if (composeAiPreviewSettingsHasExclusiveContent) {
        composeAiPreviewProjectsWithOwnBuildscriptRepos =
            scanForProjectsWithBuildscriptRepos(projectDirs)
    }

    // When opting into mavenLocal, also seed it at the settings level so the renderer-android AAR
    // and any other ee.schimke.composeai:* runtime artifacts resolve from ~/.m2 alongside the
    // plugin classpath. Consumers with `RepositoriesMode.FAIL_ON_PROJECT_REPOS` (e.g. wear-os-
    // samples WearTilesKotlin) refuse per-project repos, so settings-level seeding is the only
    // path that survives. pluginManagement.repositories.mavenLocal() covers the catalog-alias /
    // literal-`id(...) version "..."` case where resolution goes through the plugins DSL instead
    // of our buildscript classpath injection.
    //
    // Gradle only auto-adds the default Plugin Portal when `pluginManagement.repositories` is
    // empty after settings evaluation — once we explicitly add `mavenLocal()` the list is
    // non-empty and the default is suppressed, so restore the defaults explicitly when the build
    // didn't declare any plugin repos of its own.
    if (useMavenLocal) {
        val seedPluginDefaults = pluginManagement.repositories.isEmpty()
        pluginManagement.repositories.mavenLocal()
        if (seedPluginDefaults) {
            pluginManagement.repositories.gradlePluginPortal()
            pluginManagement.repositories.mavenCentral()
            pluginManagement.repositories.google()
        }
        dependencyResolutionManagement.repositories.mavenLocal()
    }
}

// Resolves the compose-preview plugin's buildscript classpath — the plugin marker, its
// implementation JAR, and their transitive deps — through THIS project's own repositories (the
// settings-level dependencyResolutionManagement repos in the exclusiveContent shape, where
// `mavenLocal()` / the plugin repo were seeded above). Returned as raw files so the caller can
// inject them via `buildscript { dependencies { classpath(files(...)) } }` WITHOUT adding to
// `buildscript.repositories` — the add Gradle 9.3+ forbids under exclusiveContent (#1482). A
// detached configuration resolves against the project's repository handler, so it is unaffected by
// that validation, and the files land on the module's OWN buildscript classloader alongside AGP
// (unlike an initscript/parent classloader, which can't see AGP types — the reason the
// `initscript { classpath }` route was reverted in #1483). The resolved set is identical across
// modules, so memoise the first success and reuse it (one resolution per build, not per module).
// Empty on any resolution failure so the caller degrades to a no-op instead of crashing the query.
var composeAiPreviewCachedPluginClasspath: Set<java.io.File>? = null

fun org.gradle.api.Project.composeAiPreviewResolvePluginClasspath(): Set<java.io.File> {
    composeAiPreviewCachedPluginClasspath?.let { return it }
    val composeAiPreviewMarker =
        dependencies.create(
            "ee.schimke.composeai.preview:ee.schimke.composeai.preview.gradle.plugin:${'$'}pluginVersion"
        )
    val composeAiPreviewResolved =
        runCatching {
            configurations.detachedConfiguration(composeAiPreviewMarker).files.toSet()
        }.getOrDefault(emptySet())
    if (composeAiPreviewResolved.isNotEmpty()) {
        composeAiPreviewCachedPluginClasspath = composeAiPreviewResolved
    }
    return composeAiPreviewResolved
}

// The repository hosts of [this] handler's Maven repositories (lower-case), e.g. `dl.google.com`.
fun org.gradle.api.artifacts.dsl.RepositoryHandler.composeAiPreviewHosts(): Set<String> =
    mapNotNull {
        (it as? org.gradle.api.artifacts.repositories.MavenArtifactRepository)
            ?.url?.host?.lowercase()
    }.toSet()

// The credentials [repo] was configured with: null for none, or a failure when they can't be read
// (an internal accessor; reading the public `credentials` would give a repository without any an
// empty set, which fails its requests).
fun composeAiPreviewConfiguredCredentials(
    repo: org.gradle.api.artifacts.repositories.MavenArtifactRepository,
): Result<Any?> = runCatching {
    (repo.javaClass.getMethod("getConfiguredCredentials").invoke(repo)
        as org.gradle.api.provider.Provider<*>).orNull
}

// Add each Maven repository of the build's settings `pluginManagement` that [this] doesn't already
// declare (by URL), in order, with its username and password. A repository with credentials of
// another kind, or ones that can't be read, is left out. Content filters aren't copied: a filtered
// repository only answers a request it doesn't hold with a miss, and the next one is asked.
fun org.gradle.api.artifacts.dsl.RepositoryHandler.composeAiPreviewAddSettingsPluginRepositories() {
    val settingsRepositories = composeAiPreviewSettings?.pluginManagement?.repositories ?: return
    val present =
        mapNotNull {
            (it as? org.gradle.api.artifacts.repositories.MavenArtifactRepository)?.url?.toString()
        }.toMutableSet()
    for (repository in settingsRepositories.toList()) {
        val source =
            repository as? org.gradle.api.artifacts.repositories.MavenArtifactRepository ?: continue
        if (!present.add(source.url.toString())) continue
        val configured = composeAiPreviewConfiguredCredentials(source)
        if (configured.isFailure) continue
        val sourceCredentials = configured.getOrNull()
        if (sourceCredentials != null &&
            sourceCredentials !is org.gradle.api.artifacts.repositories.PasswordCredentials
        ) continue
        maven {
            name = source.name
            url = source.url
            isAllowInsecureProtocol = source.isAllowInsecureProtocol
            if (sourceCredentials is org.gradle.api.artifacts.repositories.PasswordCredentials) {
                credentials {
                    username = sourceCredentials.username
                    password = sourceCredentials.password
                }
            }
        }
    }
}

// Add the repositories the plugin classpath resolves from — google(), the Plugin Portal and Maven
// Central, in that order (see the call site) — skipping any whose host [this] already declares, so
// a repository an earlier init script added (or rewrote to a mirror) keeps its place and isn't
// shadowed by a duplicate. The host check is per repository, not all-or-nothing: a build that
// declares only Maven Central still gets google() and the Plugin Portal.
//
// The build's own plugin repositories (settings `pluginManagement`) go first, as they stand once
// every init script's settingsEvaluated hook has run. A mirror or cache init script that adds its
// repositories there (rather than rewriting them as they are added) runs its hook after ours, since
// `-I` scripts run first, and never touches a project's buildscript. Without the copy, a project
// with no buildscript repositories of its own resolved the plugin classpath from the public hosts
// below, around the build's mirror, and a rate-limited Maven Central (429) failed the build.
fun org.gradle.api.artifacts.dsl.RepositoryHandler.composeAiPreviewAddDefaultRepositories() {
    composeAiPreviewAddSettingsPluginRepositories()
    val present = composeAiPreviewHosts()
    if ("dl.google.com" !in present) google()
    if ("plugins.gradle.org" !in present) gradlePluginPortal()
    if ("repo.maven.apache.org" !in present && "repo1.maven.org" !in present) mavenCentral()
    if (useMavenLocal && none { it.name == "MavenLocal" }) mavenLocal()
}

allprojects {
    if (composeAiPreviewIsIncludedBuild) return@allprojects
    // In the exclusiveContent shape Gradle 9.3+ rejects adding to buildscript.repositories from
    // any project (issues #1470, #1482), so a project without its own `buildscript { repositories
    // { ... } }` can't resolve our classpath coordinate that way. Rather than drop auto-inject
    // for those modules (which silently left e.g. Confetti's `:androidApp` plugin-less), resolve
    // the plugin classpath ourselves through the project's settings-managed repos and inject the
    // files — see composeAiPreviewResolvePluginClasspath above. Modules that DO declare their own
    // buildscript repos still take the plain coordinate path below (their repos resolve it).
    val composeAiPreviewNeedsResolvedClasspathInject =
        composeAiPreviewSettingsHasExclusiveContent &&
            projectDir !in composeAiPreviewProjectsWithOwnBuildscriptRepos

    // Gradle inherits a project's buildscript classpath into its subprojects' `plugins { }`
    // resolution. So injecting the plugin onto an ANCESTOR of a module that applies the plugin
    // via the versioned plugins DSL (`id("...") version "..."` or `alias(libs.plugins.<x>)`)
    // makes that subproject's declaration fail with "the plugin is already on the classpath with
    // an unknown version, so compatibility cannot be checked" — which fails the subproject's
    // configuration and makes the CLI's per-project Tooling API model query return zero modules
    // (issue #1855: a single pre-applied module like `:meshcore-components` sinks discovery of the
    // whole build). The pre-applied scan already skips the module's OWN injection; also skip every
    // ancestor — the root project especially — because the ancestor's classpath is the one that
    // actually leaks into the subproject's resolution. Auto-injected leaf modules still get the dep
    // on their own buildscript, so the withPlugin hooks can resolve the plugin there.
    val composeAiPreviewHasPreAppliedDescendant =
        subprojects.any { it.projectDir in composeAiPreviewPreAppliedDirs }

    val composeAiPreviewIsPreApplied = projectDir in composeAiPreviewPreAppliedDirs

    if (!composeAiPreviewIsPreApplied && !composeAiPreviewHasPreAppliedDescendant) {
        if (composeAiPreviewNeedsResolvedClasspathInject) {
            // exclusiveContent + no own buildscript repos: resolve + inject files() so the plugin
            // lands on this module's buildscript classloader without touching
            // buildscript.repositories. Empty means we couldn't resolve it (e.g. a released plugin
            // not in the consumer's repos) — degrade to a no-op, exactly as this branch did before
            // it learned to inject.
            val composeAiPreviewClasspath = composeAiPreviewResolvePluginClasspath()
            if (composeAiPreviewClasspath.isEmpty()) return@allprojects
            val composeAiPreviewClasspathFiles = files(composeAiPreviewClasspath)
            buildscript {
                dependencies {
                    add("classpath", composeAiPreviewClasspathFiles)
                }
            }
        } else {
            buildscript {
                // Only add repositories when the settings don't declare exclusiveContent — Gradle
                // 9.3+ rejects the add otherwise (issues #1470, #1482). In the
                // exclusiveContent-with-own-repos case the module's own buildscript repositories
                // resolve the coordinate. Outside the exclusiveContent branch we both add our
                // repos and the dep, the original auto-inject happy path.
                //
                // google() goes first: these repos also resolve the build's own `plugins { }`
                // markers, and AGP's exist only there. Asked first, Maven Central 404s and Gradle
                // falls through, but a 429 from a rate-limited Central is fatal, which failed every
                // project of a Lightbuild-generated build.
                //
                // The adds are deferred to beforeEvaluate and skip a host already present (issue
                // #6361). `-I` scripts run before ~/.gradle/init.d, so adding here directly put
                // these repos in place before a mirror / proxy init script registered its hooks: one
                // that rewrites repositories as they are added (`whenObjectAdded`) never saw them,
                // and the plugin resolved straight from Maven Central around the mirror. By
                // beforeEvaluate every init script's allprojects hook has run, so ours are added
                // after — and through — theirs, and a host another init script already declared
                // (rewritten or not) is not declared a second time ahead of the build's own repos.
                if (!composeAiPreviewSettingsHasExclusiveContent) {
                    beforeEvaluate {
                        buildscript.repositories.composeAiPreviewAddDefaultRepositories()
                    }
                }
                dependencies {
                    add(
                        "classpath",
                        "ee.schimke.composeai.preview:ee.schimke.composeai.preview.gradle.plugin:${'$'}pluginVersion",
                    )
                }
            }
        }
    }

    // Skip the apply hooks only for an ancestor of a pre-applied module (its injection was skipped
    // above, and applying here would leak into the descendant's classpath). A pre-applied module
    // keeps its hooks — they no-op via the hasPlugin guard. Non-preview projects (e.g. Confetti's
    // :backend) that never apply an Android/Compose plugin configure cleanly regardless: their
    // withPlugin hooks simply never fire.
    if (composeAiPreviewHasPreAppliedDescendant && !composeAiPreviewIsPreApplied) {
        return@allprojects
    }

    fun applyComposeAiPreview() {
        if (plugins.hasPlugin("ee.schimke.composeai.preview")) return
        pluginManager.apply("ee.schimke.composeai.preview")
    }

    pluginManager.withPlugin("com.android.application") { applyComposeAiPreview() }
    pluginManager.withPlugin("com.android.library") { applyComposeAiPreview() }
    // `com.android.kotlin.multiplatform.library` (AGP 9's KMP-Android library plugin) is
    // applied like any other Compose module; ComposePreviewPlugin's matching withPlugin hook
    // routes it through the Compose Multiplatform Desktop pipeline. The canonical
    // `:shared` + `jvm("desktop")` layout previews without a manual apply; a pure
    // KMP-Android module with no desktop target fails soft in the plugin (the desktop
    // render-classpath guard aborts with an actionable message) rather than crashing the
    // CLI's Tooling-API query — see the header comment.
    pluginManager.withPlugin("com.android.kotlin.multiplatform.library") { applyComposeAiPreview() }
    pluginManager.withPlugin("org.jetbrains.compose") { applyComposeAiPreview() }
}
"""

/**
 * Write the rendered init script into [storageDir] only if its contents differ (keeping the mtime
 * stable for the configuration cache), returning the path for `--init-script`.
 */
internal fun materializeInitScript(
  storageDir: File,
  pluginVersion: String,
  fileSystem: FileSystem = SystemFileSystem,
): File {
  storageDir.mkdirs()
  val target = File(storageDir, INIT_SCRIPT_FILENAME)
  val desired = renderInitScript(pluginVersion)
  val existing =
    if (target.isFile)
      runCatching { fileSystem.read(target.path.toPath()) { readUtf8() } }.getOrNull()
    else null
  if (existing != desired) fileSystem.write(target.path.toPath()) { writeUtf8(desired) }
  return target
}

/** Stable 16-char hex digest of the rendered script. Useful for tests / cache-bust diagnostics. */
internal fun initScriptDigest(pluginVersion: String): String {
  val bytes =
    MessageDigest.getInstance("SHA-256").digest(renderInitScript(pluginVersion).toByteArray())
  return bytes.joinToString("") { "%02x".format(it) }.take(16)
}

/**
 * Per-version storage dir under [composeAiCacheDir] (`…/composeai/init/<version>`), so CLI versions
 * don't race on one file.
 */
internal fun defaultInitScriptStorageDir(version: String): File =
  File(composeAiCacheDir("init"), version)

/**
 * `--write-locks` when `COMPOSE_PREVIEW_WRITE_LOCKS=1` is set, otherwise nothing.
 *
 * A build that locks its buildscript classpath rejects the injected plugin ("Resolved '…' which is
 * not part of the dependency lock state") before discovery runs. `--write-locks` regenerates the
 * lock state and works in any lock mode, but it rewrites project files, so it is never inferred:
 * the import pipeline sets the variable on throwaway clones.
 */
internal fun gradleWriteLocksArgs(env: (String) -> String? = System::getenv): List<String> =
  if (env("COMPOSE_PREVIEW_WRITE_LOCKS") == "1") listOf("--write-locks") else emptyList()

/**
 * Auto-injected builds also turn Isolated Projects off: the init script's `allprojects {
 * buildscript { … } }` is rejected under IP and no IP-safe mechanism exists (see
 * `docs/isolated-projects-autoinject.md`). A command-line `-D` outranks `gradle.properties`. Both
 * property names are sent because Gradle 9.7 renamed `org.gradle.unsafe.isolated-projects`; an
 * unrecognised name is inert.
 */
internal val ISOLATED_PROJECTS_OFF_ARGS: List<String> =
  listOf("-Dorg.gradle.unsafe.isolated-projects=false", "-Dorg.gradle.isolated-projects=false")

/**
 * The `--init-script <path>` arguments (plus [ISOLATED_PROJECTS_OFF_ARGS]) to prepend to every
 * Gradle invocation, or empty when auto-inject is disabled. Materialises the script on first call.
 *
 * The injected version is the project's pin ([resolveVersionPin]) when present, else
 * [MAVEN_LINE_VERSION], so a pin means the same thing as in VS Code and the actions. An explicit
 * [pluginVersion] skips the lookup.
 *
 * Disabled by any of:
 * - `--no-auto-inject` in [args],
 * - `COMPOSE_PREVIEW_NO_AUTO_INJECT=1` in the environment,
 * - [projectRoot]'s settings `includeBuild("gradle-plugin")` (this repo's dev loop),
 * - an included build supplying the plugin, e.g. via a convention plugin
 *   ([includedBuildProvidesComposeAiPreviewPlugin]); a second copy would break discovery.
 *
 * Storage failures are logged and downgrade to no auto-inject.
 */
internal fun autoInjectInitScriptArgs(
  args: List<String>,
  pluginVersion: String? = null,
  storageDir: File? = null,
  env: (String) -> String? = System::getenv,
  projectRoot: File? = null,
  stderr: (String) -> Unit = System.err::println,
  fileSystem: FileSystem = SystemFileSystem,
): List<String> {
  if ("--no-auto-inject" in args) return emptyList()
  if (env("COMPOSE_PREVIEW_NO_AUTO_INJECT") == "1") return emptyList()
  if (projectRoot != null && hasIncludedPluginBuild(projectRoot)) return emptyList()
  if (projectRoot != null && includedBuildProvidesComposeAiPreviewPlugin(projectRoot)) {
    stderr(
      "compose-preview: auto-inject disabled — an included build supplies the " +
        "ee.schimke.composeai.preview plugin (applied via a convention plugin). The CLI will use " +
        "the plugin your build already applies. Pass --no-auto-inject to silence this note.",
    )
    return emptyList()
  }
  val effectiveVersion =
    pluginVersion
      ?: resolvePluginVersion(
        projectRoot = projectRoot,
        args = args,
        env = env,
        fileSystem = fileSystem,
        stderr = stderr,
      )
  val dir = storageDir ?: defaultInitScriptStorageDir(effectiveVersion)
  return try {
    val path = materializeInitScript(dir, effectiveVersion, fileSystem)
    listOf("--init-script", path.absolutePath) + ISOLATED_PROJECTS_OFF_ARGS
  } catch (e: Exception) {
    stderr(
      "compose-preview: auto-inject disabled — could not materialise init script in $dir: ${e.message}",
    )
    emptyList()
  }
}

/**
 * True when [projectRoot]'s settings file declares `includeBuild("gradle-plugin")` (either DSL or
 * quote style); stacking a Maven classpath dep on the included build would conflict.
 */
internal fun hasIncludedPluginBuild(
  projectRoot: File,
  fileSystem: FileSystem = SystemFileSystem,
): Boolean {
  val candidates =
    listOf(File(projectRoot, "settings.gradle.kts"), File(projectRoot, "settings.gradle"))
  val pattern = Regex("""includeBuild\s*\(\s*["']gradle-plugin["']\s*\)""")
  return candidates.any {
    it.isFile && pattern.containsMatchIn(fileSystem.read(it.path.toPath()) { readUtf8() })
  }
}

/**
 * True when the root settings `includeBuild(...)`s a build whose scripts put the
 * `ee.schimke.composeai.preview` plugin on their classpath, i.e. a convention plugin applies it.
 *
 * Auto-inject only detects literal per-module `plugins { id(...) }` declarations, so it would add a
 * second copy that collides with the convention plugin's, and discovery would silently find zero
 * modules. Detection is narrow (the included build must reference the coordinate) and recursive
 * over its build scripts, since multi-project convention builds often declare it in a subproject.
 */
internal fun includedBuildProvidesComposeAiPreviewPlugin(
  projectRoot: File,
  fileSystem: FileSystem = SystemFileSystem,
): Boolean {
  val settingsFile =
    listOf(File(projectRoot, "settings.gradle.kts"), File(projectRoot, "settings.gradle"))
      .firstOrNull { it.isFile } ?: return false
  val settingsText =
    runCatching { fileSystem.read(settingsFile.path.toPath()) { readUtf8() } }.getOrNull()
      ?: return false
  val includeBuildRe = Regex("""includeBuild\s*\(\s*["']([^"']+)["']\s*\)""")
  val includedDirs =
    includeBuildRe.findAll(stripGradleComments(settingsText)).map { it.groupValues[1] }.toList()
  if (includedDirs.isEmpty()) return false
  return includedDirs.any { dir ->
    buildScriptsReferenceComposeAiPreview(File(projectRoot, dir), fileSystem)
  }
}

/** Directory names never worth descending into when scanning an included build. */
private val COMPOSE_AI_PREVIEW_SCAN_SKIP_DIRS =
  setOf("build", ".gradle", ".git", ".idea", "node_modules")

/**
 * Bounded DFS of [buildDir] for a `build.gradle[.kts]` whose comment-stripped text references the
 * runtime `ee.schimke.composeai.preview` coordinate. The negative lookahead excludes the
 * configuration-only `…preview.config` plugin, which doesn't supply the runtime.
 */
private fun buildScriptsReferenceComposeAiPreview(
  buildDir: File,
  fileSystem: FileSystem,
  maxDirs: Int = 500,
): Boolean {
  val coordinate = Regex("""ee\.schimke\.composeai\.preview(?!\.config)""")
  val root = buildDir.path.toPath()
  if (fileSystem.metadataOrNull(root)?.isDirectory != true) return false
  val stack = ArrayDeque<okio.Path>().apply { addLast(root) }
  var visited = 0
  while (stack.isNotEmpty() && visited < maxDirs) {
    val current = stack.removeLast()
    visited++
    val entries = runCatching { fileSystem.list(current) }.getOrNull() ?: continue
    for (entry in entries) {
      val metadata = runCatching { fileSystem.metadataOrNull(entry) }.getOrNull()
      if (metadata?.isDirectory == true) {
        if (entry.name !in COMPOSE_AI_PREVIEW_SCAN_SKIP_DIRS) stack.addLast(entry)
      } else if (entry.name == "build.gradle.kts" || entry.name == "build.gradle") {
        val text = runCatching { fileSystem.read(entry) { readUtf8() } }.getOrNull() ?: continue
        if (coordinate.containsMatchIn(stripGradleComments(text))) return true
      }
    }
  }
  return false
}

/**
 * Mirrors the init script's `composeAiPreviewSettingsDeclaresExclusiveContent`: true when
 * [projectRoot]'s settings declares `exclusiveContent { ... }` in `pluginManagement { repositories
 * }` (directly, via shared repository handlers, or via a helper). Gradle 9.3+ then forbids adding
 * `buildscript.repositories`, which the injection needs, so injection is skipped. Lockstep with
 * [renderInitScript].
 */
internal fun settingsDeclaresExclusiveContentInPluginManagement(
  projectRoot: File,
  fileSystem: FileSystem = SystemFileSystem,
): Boolean {
  val candidates =
    listOf(File(projectRoot, "settings.gradle.kts"), File(projectRoot, "settings.gradle"))
  for (file in candidates) {
    if (!file.isFile) continue
    val raw =
      runCatching { fileSystem.read(file.path.toPath()) { readUtf8() } }.getOrNull() ?: continue
    val text = stripGradleComments(raw)
    if (!Regex("""\bexclusiveContent\b""").containsMatchIn(text)) continue
    var i = 0
    while (i < text.length) {
      val match = Regex("""\bpluginManagement\b""").find(text, i) ?: break
      var j = match.range.last + 1
      while (j < text.length && text[j].isWhitespace()) j++
      if (j >= text.length || text[j] != '{') {
        i = match.range.last + 1
        continue
      }
      var depth = 1
      var k = j + 1
      while (k < text.length && depth > 0) {
        when (text[k]) {
          '{' -> depth++
          '}' -> depth--
        }
        k++
      }
      val blockEnd = if (depth == 0) k - 1 else text.length
      val block = text.substring(j + 1, blockEnd)
      if (Regex("""\bexclusiveContent\b""").containsMatchIn(block)) return true
      i = blockEnd + 1
    }
  }
  return false
}

/**
 * Mirrors the init script's `scanForProjectsWithBuildscriptRepos`: true when [projectDir]'s build
 * script has its own `buildscript { repositories { ... } }` block (brace-balanced, so top-level
 * `repositories` don't count).
 */
internal fun projectHasBuildscriptRepositories(
  projectDir: File,
  fileSystem: FileSystem = SystemFileSystem,
): Boolean {
  for (name in listOf("build.gradle.kts", "build.gradle")) {
    val buildFile = File(projectDir, name)
    if (!buildFile.isFile) continue
    val raw =
      runCatching { fileSystem.read(buildFile.path.toPath()) { readUtf8() } }.getOrNull()
        ?: continue
    val text = stripGradleComments(raw)
    var i = 0
    while (i < text.length) {
      val match = Regex("""\bbuildscript\b""").find(text, i) ?: break
      var j = match.range.last + 1
      while (j < text.length && text[j].isWhitespace()) j++
      if (j >= text.length || text[j] != '{') {
        i = match.range.last + 1
        continue
      }
      var depth = 1
      var k = j + 1
      while (k < text.length && depth > 0) {
        when (text[k]) {
          '{' -> depth++
          '}' -> depth--
        }
        k++
      }
      val blockEnd = if (depth == 0) k - 1 else text.length
      val block = text.substring(j + 1, blockEnd)
      if (Regex("""\brepositories\b""").containsMatchIn(block)) return true
      i = blockEnd + 1
    }
  }
  return false
}

/**
 * Strip `//` and `/* */` comments from a build script before scanning, so commented-out examples
 * don't match. Not a parser; string literals are not tracked.
 */
internal fun stripGradleComments(source: String): String {
  val sb = StringBuilder(source.length)
  var i = 0
  while (i < source.length) {
    val c = source[i]
    val next = source.getOrNull(i + 1)
    if (c == '/' && next == '/') {
      val newline = source.indexOf('\n', i)
      if (newline < 0) break
      i = newline
    } else if (c == '/' && next == '*') {
      val end = source.indexOf("*/", i + 2)
      i = if (end < 0) source.length else end + 2
    } else {
      sb.append(c)
      i++
    }
  }
  return sb.toString()
}
