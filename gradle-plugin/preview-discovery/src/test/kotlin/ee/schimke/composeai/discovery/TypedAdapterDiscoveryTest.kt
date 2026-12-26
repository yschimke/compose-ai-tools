package ee.schimke.composeai.discovery

import de.infix.testBalloon.framework.core.testSuite
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

val TypedAdapterDiscoveryTest by testSuite {
  testFixture {
    object {
      val entry =
        TypedAdapterDiscovery.Callable(
          "ee.schimke.composeai.discovery.TypedAdapterDiscoveryFixturesKt",
          "adapterDiscoveryFixture",
        )

      val library =
        TypedAdapterDiscovery.LibraryCallable(
          "ee.schimke.composeai.discovery.TypedAdapterDiscoveryFixturesKt",
          "libraryOverloaded",
        )
    }
  }
    .asContextForEach {
      test("an external export entry can recover a compiled signature without executing app code") {
        val records = TypedAdapterDiscovery.discover(":app", "jvm", listOf(entry))
        val record = records.components.single()
        assertTrue(record.signatureKnown)
        assertEquals(
          "ee.schimke.composeai.discovery.adapterDiscoveryFixture",
          record.symbol.callable,
        )
        assertEquals(listOf("label", "onChange"), record.parameters.map { it.name })
        assertEquals("kotlin.String", record.parameters.first().typeFqn)
        assertEquals("kotlin.Unit", record.parameters.last().lambdaReturnTypeFqn)
        assertTrue(record.parameters.first().hasDefault)
        assertNotNull(record.symbol.descriptor)
      }

      test("missing and overloaded entry points are refused rather than guessed") {
        assertFailsWith<IllegalArgumentException> {
          TypedAdapterDiscovery.discover(":app", "jvm", listOf(entry.copy(name = "renamed")))
        }
        assertFailsWith<IllegalArgumentException> {
          TypedAdapterDiscovery.discover(
            ":app",
            "jvm",
            listOf(entry.copy(name = "adapterDiscoveryOverload")),
          )
        }
      }

      test(
        "a library callable publishes every overload and takes its parameters from the one named",
      ) {
        val record =
          TypedAdapterDiscovery.discoverLibrary(
              "lib",
              "release",
              listOf(library.copy(declaring = setOf("label"))),
            )
            .components
            .single()
        assertEquals(ComponentOrigin.LIBRARY, record.symbol.origin)
        assertEquals(listOf("onClick", "label"), record.parameters.map { it.name })
        // The deprecated overload is neither picked nor published.
        assertEquals(
          setOf(listOf("onClick", "label"), listOf("onClick", "content")),
          record.overloads.map { o -> o.parameters.map { it.name } }.toSet(),
        )
        val content =
          TypedAdapterDiscovery.discoverLibrary(
              "lib",
              "release",
              listOf(library.copy(declaring = setOf("content"))),
            )
            .components
            .single()
        assertEquals(listOf("onClick", "content"), content.parameters.map { it.name })
      }

      test(
        "an overloaded library callable with no names to pick one is refused, naming its overloads",
      ) {
        val refused =
          assertFailsWith<IllegalArgumentException> {
            TypedAdapterDiscovery.discoverLibrary("lib", "release", listOf(library))
          }
        assertTrue("label: kotlin.String)" in refused.message!!, refused.message!!)
        assertTrue("content: kotlin.Int)" in refused.message!!, refused.message!!)
      }

      test("overloads that differ only in a type are picked by naming it") {
        val typed =
          TypedAdapterDiscovery.LibraryCallable(
            "ee.schimke.composeai.discovery.TypedAdapterDiscoveryFixturesKt",
            "libraryTyped",
          )
        assertFailsWith<IllegalArgumentException> {
          TypedAdapterDiscovery.discoverLibrary("lib", "release", listOf(typed))
        }
        val record =
          TypedAdapterDiscovery.discoverLibrary(
              "lib",
              "release",
              listOf(typed.copy(types = mapOf("text" to "kotlin.String"))),
            )
            .components
            .single()
        assertEquals("kotlin.String", record.parameters.single().typeFqn)
        assertEquals(2, record.overloads.size)
      }

      test("an overload that adds a parameter to another is excluded by naming it") {
        val painted =
          TypedAdapterDiscovery.LibraryCallable(
            "ee.schimke.composeai.discovery.TypedAdapterDiscoveryFixturesKt",
            "libraryPainted",
            declaring = setOf("label"),
          )
        assertFailsWith<IllegalArgumentException> {
          TypedAdapterDiscovery.discoverLibrary("lib", "release", listOf(painted))
        }
        val record =
          TypedAdapterDiscovery.discoverLibrary(
              "lib",
              "release",
              listOf(painted.copy(excluding = setOf("painter"))),
            )
            .components
            .single()
        assertEquals(listOf("label"), record.parameters.map { it.name })
      }

      test("only composable overloads are candidates, never a plain helper of the same name") {
        val record =
          TypedAdapterDiscovery.discoverLibrary(
              "lib",
              "release",
              listOf(
                TypedAdapterDiscovery.LibraryCallable(
                  "ee.schimke.composeai.discovery.TypedAdapterDiscoveryFixturesKt",
                  "libraryPainted",
                  declaring = setOf("label"),
                  excluding = setOf("painter"),
                ),
              ),
            )
            .components
            .single()
        assertTrue(record.overloads.none { o -> o.parameters.any { it.name == "helper" } })
      }

      test("zero argument entry points are known rather than missing metadata") {
        val record =
          TypedAdapterDiscovery.discover(":app", "jvm", listOf(entry.copy(name = "adapterNoArgs")))
            .components
            .single()
        assertTrue(record.signatureKnown)
        assertTrue(record.parameters.isEmpty())
        assertEquals("adapterNoArgs()", record.code!!.call)
      }

      test("source and JVM names stay distinct for annotated wrappers") {
        val record =
          TypedAdapterDiscovery.discover(
              ":app",
              "jvm",
              listOf(entry.copy(name = "adapterJvmAlias")),
            )
            .components
            .single()
        assertEquals("ee.schimke.composeai.discovery.adapterSourceName", record.symbol.callable)
        assertEquals("adapterJvmAlias", record.symbol.jvmName)
        val normal =
          ComponentRecords.from(
              PreviewManifest(
                module = ":app",
                variant = "jvm",
                previews =
                  listOf(
                    PreviewInfo(
                      id = "alias-preview",
                      functionName = "preview",
                      className = entry.owner,
                      targets =
                        listOf(
                          PreviewTarget(
                            className = entry.owner,
                            functionName = "adapterSourceName",
                            jvmName = "adapterJvmAlias",
                            confidence = TargetConfidence.HIGH,
                            signatureKnown = true,
                          ),
                        ),
                    ),
                  ),
              ),
            )
            .components
            .single()
        assertEquals(normal.canonicalId, record.canonicalId)
        val adapter = TypedComponentAdapter<Unit>("acme/aliased", record)
        val generated =
          TypedAdapterCatalog.generate(
            ComponentRecordFile.Builder(":app", "jvm", listOf(record)).build(),
            UiBuilderCatalogs.CoverSheet("acme", "Acme"),
            UiBuilderPolicyFile.Builder(UI_BUILDER_POLICY_SCHEMA, "mobile").build(),
            listOf(adapter),
          )
        assertEquals(normal.canonicalId, generated.record.components.single().canonicalId)
      }

      test("static members are refused even when their JVM signature looks top level") {
        assertFailsWith<IllegalArgumentException> {
          TypedAdapterDiscovery.discover(
            ":app",
            "jvm",
            listOf(
              TypedAdapterDiscovery.Callable(
                "ee.schimke.composeai.discovery.AdapterMemberFixture",
                "member",
              ),
            ),
          )
        }
      }

      test("a factory's overloads are discovered with names, defaults and return type") {
        val owner = "ee.schimke.composeai.discovery.AdapterFactoryFixture"
        val overloads =
          TypedAdapterDiscovery.discoverFactories(
            listOf(TypedAdapterDiscovery.Callable(owner, "colors")),
          )
        assertEquals(2, overloads.size)
        assertTrue(overloads.all { it.callableFqn == "$owner.colors" })
        assertTrue(
          overloads.all {
            it.returnTypeFqn == "ee.schimke.composeai.discovery.AdapterFactoryColors"
          },
        )
        val full = overloads.single { it.parameters.isNotEmpty() }
        assertEquals(listOf("container", "content"), full.parameters.map { it.name })
        assertEquals(listOf("kotlin.Long", "kotlin.String"), full.parameters.map { it.typeFqn })
        assertEquals(listOf(false, true), full.parameters.map { it.hasDefault })
      }

      test("a factory's return type carries every supertype, transitively") {
        val spaced =
          TypedAdapterDiscovery.discoverFactories(
              listOf(
                TypedAdapterDiscovery.Callable(
                  "ee.schimke.composeai.discovery.AdapterFactoryFixture",
                  "spaced",
                ),
              ),
            )
            .single()
        assertEquals(
          listOf(
              "AdapterFactoryAxis",
              "AdapterFactoryBase",
              "AdapterFactoryHorizontal",
              "AdapterFactoryVertical",
            )
            .map { "ee.schimke.composeai.discovery.$it" }
            .toSet(),
          spaced.returnSupertypes,
        )
        val nested =
          TypedAdapterDiscovery.discoverFactories(
              listOf(
                TypedAdapterDiscovery.Callable(
                  "ee.schimke.composeai.discovery.AdapterFactoryFixture",
                  "nested",
                ),
              ),
            )
            .single()
        assertEquals(
          "ee.schimke.composeai.discovery.AdapterFactoryNesting.Both",
          nested.returnTypeFqn,
        )
        assertEquals(
          setOf("ee.schimke.composeai.discovery.AdapterFactoryNesting.Vertical"),
          nested.returnSupertypes,
        )
        // A final class with nothing above it but `Any` has none.
        val colors =
          TypedAdapterDiscovery.discoverFactories(
            listOf(
              TypedAdapterDiscovery.Callable(
                "ee.schimke.composeai.discovery.AdapterFactoryFixture",
                "colors",
              ),
            ),
          )
        assertTrue(colors.all { it.returnSupertypes.isEmpty() })
      }

      test("an unknown factory is refused rather than guessed") {
        assertFailsWith<IllegalArgumentException> {
          TypedAdapterDiscovery.discoverFactories(
            listOf(
              TypedAdapterDiscovery.Callable(
                "ee.schimke.composeai.discovery.AdapterFactoryFixture",
                "colours",
              ),
            ),
          )
        }
      }

      test("a class's member is not a factory, since its call needs an instance") {
        assertFailsWith<IllegalArgumentException> {
          TypedAdapterDiscovery.discoverFactories(
            listOf(
              TypedAdapterDiscovery.Callable(
                "ee.schimke.composeai.discovery.AdapterFactoryColors",
                "derive",
              ),
            ),
          )
        }
      }

      test("duplicate selections cannot create conflicting records") {
        assertFailsWith<IllegalArgumentException> {
          TypedAdapterDiscovery.discover(":app", "jvm", listOf(entry, entry))
        }
      }
    }
}
