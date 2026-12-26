package ee.schimke.composeai.plugin

import com.google.common.truth.Truth.assertThat
import de.infix.testBalloon.framework.core.testSuite
import ee.schimke.composeai.testsupport.TempFolder
import org.gradle.testfixtures.ProjectBuilder

/**
 * The AGP name mapping the Robolectric lane runs on. KMP values are read off the real
 * `:samples:cmp-android-robolectric` fixture; a wrong name fails silently (`findByName` returns
 * null and the render loses merged R classes or the resource APK), so they are pinned.
 */
val AndroidVariantNamingTest by testSuite {
  testFixture {
    object {
      val tmp = TempFolder()
    }
  }
    .closeWith {
      tmp.close()
    }
    .asContextForEach {
      test("classic AGP derives every name from the variant") {
        val naming = AndroidVariantNaming.classic("debug")

        assertThat(naming.variantName).isEqualTo("debug")
        assertThat(naming.capVariant).isEqualTo("Debug")
        assertThat(naming.runtimeClasspath).isEqualTo("debugRuntimeClasspath")
        assertThat(naming.unitTestRuntimeClasspath).isEqualTo("debugUnitTestRuntimeClasspath")
        assertThat(naming.implementation).isEqualTo("debugImplementation")
        assertThat(naming.testImplementation).isEqualTo("testImplementation")
        assertThat(naming.unitTestConfigTask).isEqualTo("generateDebugUnitTestConfig")
        assertThat(naming.unitTestTask).isEqualTo("testDebugUnitTest")
        assertThat(naming.unitTestConfigDir)
          .isEqualTo(
            "intermediates/unit_test_config_directory/debugUnitTest/generateDebugUnitTestConfig/out",
          )
      }

      test("a flavoured variant keeps the same derivation") {
        val naming = AndroidVariantNaming.classic("demoRelease")

        assertThat(naming.runtimeClasspath).isEqualTo("demoReleaseRuntimeClasspath")
        assertThat(naming.unitTestTask).isEqualTo("testDemoReleaseUnitTest")
      }

      test("KMP-Android names the target and the host-test compilation, not the variant") {
        val naming =
          AndroidVariantNaming.kmpAndroid(
            variantName = "androidMain",
            targetName = "android",
            unitTestName = "androidHostTest",
          )

        // The variant is `androidMain`, but almost nothing is named after it.
        assertThat(naming.variantName).isEqualTo("androidMain")
        assertThat(naming.runtimeClasspath).isEqualTo("androidRuntimeClasspath")
        assertThat(naming.unitTestRuntimeClasspath).isEqualTo("androidHostTestRuntimeClasspath")
        assertThat(naming.testImplementation).isEqualTo("androidHostTestImplementation")
        assertThat(naming.unitTestConfigTask).isEqualTo("generateAndroidHostTestConfig")
        assertThat(naming.unitTestTask).isEqualTo("testAndroidHostTest")
        assertThat(naming.unitTestConfigDir)
          .isEqualTo(
            "intermediates/unit_test_config_directory/androidHostTest/generateAndroidHostTestConfig/out",
          )
        // The one that agrees with the classic derivation, because KMP names the declarable bucket
        // after the source set and the source set IS the variant here.
        assertThat(naming.implementation).isEqualTo("androidMainImplementation")
      }

      test("no host test leaves every unit-test name unset rather than guessed") {
        // `withHostTest { }` is opt-in on KMP-Android. Naming a configuration that does not exist
        // would resolve to null at every call site anyway; saying so here is what lets
        // `kmpAndroidWantsRobolectric` refuse the lane instead of rendering without a classpath.
        val naming =
          AndroidVariantNaming.kmpAndroid(
            variantName = "androidMain",
            targetName = "android",
            unitTestName = null,
          )

        assertThat(naming.runtimeClasspath).isEqualTo("androidRuntimeClasspath")
        assertThat(naming.unitTestRuntimeClasspath).isNull()
        assertThat(naming.testImplementation).isNull()
        assertThat(naming.unitTestConfigTask).isNull()
        assertThat(naming.unitTestConfigDir).isNull()
        assertThat(naming.unitTestTask).isNull()
      }

      test("a renamed KMP target is followed rather than assumed") {
        val naming =
          AndroidVariantNaming.kmpAndroid(
            variantName = "mobileMain",
            targetName = "mobile",
            unitTestName = "mobileHostTest",
          )

        assertThat(naming.runtimeClasspath).isEqualTo("mobileRuntimeClasspath")
        assertThat(naming.unitTestTask).isEqualTo("testMobileHostTest")
      }

      test("the target is read back off the variant name and verified against the configuration") {
        val project = ProjectBuilder.builder().withProjectDir(tmp.root).build()
        project.configurations.create("androidRuntimeClasspath")

        assertThat(AndroidPreviewSupport.kmpAndroidTargetName(project, "androidMain"))
          .isEqualTo("android")
      }

      test("an unrecognisable variant name falls back to the default target") {
        // `<target>Main` is the KMP source-set convention and holds for every shape seen so far. If
        // a
        // future AGP breaks it, addressing `androidRuntimeClasspath` — the name the plugin has
        // always
        // published — beats addressing a configuration derived from a name that no longer means
        // what
        // it used to.
        val project = ProjectBuilder.builder().withProjectDir(tmp.root).build()
        project.configurations.create("androidRuntimeClasspath")

        assertThat(AndroidPreviewSupport.kmpAndroidTargetName(project, "someOtherVariant"))
          .isEqualTo("android")
      }

      test("a KMP-Android module that did not opt in keeps the Desktop lane") {
        // The guarantee every existing `com.android.kotlin.multiplatform.library` consumer relies
        // on:
        // adding a host test, or upgrading the plugin, must not silently move them onto
        // Robolectric.
        var warned = false
        assertThat(
            AndroidPreviewSupport.kmpAndroidLaneDecision(optedIn = false, hasHostTest = true) {
              warned = true
            },
          )
          .isFalse()
        // Not a mistake, so not a warning — this is the default path, not a misconfiguration.
        assertThat(warned).isFalse()
      }

      test("opting in with a host test takes the Robolectric lane") {
        assertThat(AndroidPreviewSupport.kmpAndroidLaneDecision(optedIn = true, hasHostTest = true))
          .isTrue()
      }

      test("opting in without a host test warns and falls back rather than failing") {
        // `withHostTest { }` is the consumer's to write — the plugin cannot add it (AGP rejects a
        // second call). Asking for a lane that cannot be built is a build-script mistake, but
        // failing
        // the build over it would take away the previews Desktop can still draw.
        var warning: String? = null
        val robolectric =
          AndroidPreviewSupport.kmpAndroidLaneDecision(optedIn = true, hasHostTest = false) {
            warning = AndroidPreviewSupport.kmpAndroidMissingHostTestMessage(":shared")
          }

        assertThat(robolectric).isFalse()
        assertThat(warning).contains("withHostTest")
        assertThat(warning).contains("isIncludeAndroidResources")
        assertThat(warning).contains(":shared")
      }

      test("the opt-in is off by default") {
        val project = ProjectBuilder.builder().withProjectDir(tmp.root).build()
        val extension = project.extensions.create("composePreview", PreviewExtension::class.java)

        assertThat(extension.kmpAndroidRobolectric.get()).isFalse()
      }

      test("KMP class dirs and the resource APK follow the target, not the literal android") {
        // A renamed target must flow into class dirs and `apk_for_local_test/<hostTest>`, else
        // classes
        // fail to load and `BundlePreviewTask` reads an undeclared (stale-cacheable) APK.
        val naming =
          AndroidVariantNaming.kmpAndroid(
            variantName = "mobileMain",
            targetName = "mobile",
            unitTestName = "mobileHostTest",
          )

        assertThat(naming.extraClassDirs)
          .containsExactly("classes/kotlin/mobile/mobileMain", "classes/kotlin/mobile/main")
        assertThat(naming.apkForLocalTest)
          .isEqualTo("intermediates/apk_for_local_test/mobileHostTest")
      }

      test("classic AGP contributes no KMP class dirs and keeps its own APK path") {
        val naming = AndroidVariantNaming.classic("debug")

        assertThat(naming.extraClassDirs).isEmpty()
        assertThat(naming.apkForLocalTest)
          .isEqualTo("intermediates/apk_for_local_test/debugUnitTest")
      }

      test("forProject falls back to classic naming off a KMP-Android module") {
        // The Tooling API model builder has no `Variant` to read `unitTest` off, so it resolves the
        // mapping from the project. On anything that is not KMP-Android that must be the classic
        // derivation, unchanged.
        val project = ProjectBuilder.builder().withProjectDir(tmp.root).build()

        val naming = AndroidVariantNaming.forProject(project, "debug")

        assertThat(naming.runtimeClasspath).isEqualTo("debugRuntimeClasspath")
        assertThat(naming.unitTestRuntimeClasspath).isEqualTo("debugUnitTestRuntimeClasspath")
      }

      /**
       * The BTA output dir must be one the daemon loads classes from, i.e. on the render classpath
       * (see compose-preview-server#1174).
       */
      test("bta output dir is the Kotlin compile output the daemon loads") {
        val naming = AndroidVariantNaming.classic("debug")

        assertThat(naming.btaOutputDir(kotlinAndroidPluginApplied = false))
          .isEqualTo("intermediates/built_in_kotlinc/debug/compileDebugKotlin/classes")
        assertThat(naming.btaOutputDir(kotlinAndroidPluginApplied = true))
          .isEqualTo("tmp/kotlin-classes/debug")
      }
    }
}
