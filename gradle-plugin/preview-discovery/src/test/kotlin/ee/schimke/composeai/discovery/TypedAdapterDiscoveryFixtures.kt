package ee.schimke.composeai.discovery

// What `TypedAdapterDiscoveryTest` scans. In a file of its own, because the initializer below
// fails.

@Suppress("UNUSED_PARAMETER")
fun adapterDiscoveryFixture(label: String = "Default", onChange: (String) -> Unit): Unit =
  error("discovery must never execute this")

@Suppress("UNUSED_PARAMETER")
fun adapterDiscoveryOverload(label: String): Unit = error("not executed")

@Suppress("UNUSED_PARAMETER") fun adapterDiscoveryOverload(label: Int): Unit = error("not executed")

fun adapterNoArgs(): Unit = error("not executed")

@JvmName("adapterJvmAlias") fun adapterSourceName(): Unit = error("not executed")

object AdapterMemberFixture {
  @JvmStatic fun member(): Unit = error("not executed")
}

class AdapterFactoryColors {
  fun derive(): AdapterFactoryColors = error("not executed")
}

interface AdapterFactoryAxis

interface AdapterFactoryVertical : AdapterFactoryAxis

interface AdapterFactoryHorizontal : AdapterFactoryAxis

abstract class AdapterFactoryBase

class AdapterFactorySpacing : AdapterFactoryBase(), AdapterFactoryVertical, AdapterFactoryHorizontal

/** Nested, as `Arrangement.HorizontalOrVertical` is: metadata and class files spell it apart. */
object AdapterFactoryNesting {
  interface Vertical

  interface Both : Vertical
}

@Suppress("UNUSED_PARAMETER")
object AdapterFactoryFixture {
  fun spaced(space: Int): AdapterFactorySpacing = error("not executed")

  fun nested(space: Int): AdapterFactoryNesting.Both = error("not executed")

  fun colors(): AdapterFactoryColors = error("not executed")

  fun colors(container: Long, content: String = ""): AdapterFactoryColors = error("not executed")
}

// Discovery must read class bytes without triggering the export facade's initializer.
@Suppress("unused")
private val adapterFacadeInitialization: Nothing = error("discovery must never initialize app code")

@Suppress("UNUSED_PARAMETER")
@androidx.compose.runtime.Composable
fun libraryOverloaded(onClick: () -> Unit, label: String): Unit = error("not executed")

@Suppress("UNUSED_PARAMETER")
@androidx.compose.runtime.Composable
fun libraryOverloaded(onClick: () -> Unit, content: Int): Unit = error("not executed")

@Deprecated("replaced", level = DeprecationLevel.HIDDEN)
@Suppress("UNUSED_PARAMETER")
@androidx.compose.runtime.Composable
fun libraryOverloaded(onClick: () -> Unit, old: Boolean): Unit = error("not executed")

@Suppress("UNUSED_PARAMETER")
@androidx.compose.runtime.Composable
fun libraryTyped(text: String): Unit = error("not executed")

@Suppress("UNUSED_PARAMETER")
@androidx.compose.runtime.Composable
fun libraryTyped(text: CharSequence): Unit = error("not executed")

@Suppress("UNUSED_PARAMETER")
@androidx.compose.runtime.Composable
fun libraryPainted(label: String): Unit = error("not executed")

@Suppress("UNUSED_PARAMETER")
@androidx.compose.runtime.Composable
fun libraryPainted(painter: Int, label: String): Unit = error("not executed")

/** A plain helper beside a composable of the same name: never a component. */
@Suppress("UNUSED_PARAMETER") fun libraryPainted(helper: Long): Unit = error("not executed")
