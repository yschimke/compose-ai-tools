plugins {
  `kotlin-dsl`
  // test-only: begin
  alias(libs.plugins.testballoon)
  // test-only: end
}

kotlin { jvmToolchain(17) }

// test-only: begin
kotlin.target.compilations.named("test") {
  defaultSourceSet.kotlin.srcDir("../gradle/test-support/common")
}
// test-only: end

dependencies {
  implementation("com.android.tools.build:gradle:${libs.versions.agp.get()}")
  implementation("com.gradleup.tapmoc:tapmoc-gradle-plugin:${libs.versions.tapmoc.get()}")
  implementation("org.jetbrains.kotlin:kotlin-gradle-plugin:${libs.versions.kotlin.get()}")
  implementation(
    "com.vanniktech:gradle-maven-publish-plugin:${libs.versions.maven.publish.get()}"
  )
  // ktfmt is applied + configured (googleStyle) on every project by `ComposeAiBaseConventionsPlugin`
  // — its plugin marker puts `KtfmtExtension` on this convention-plugin classpath (alongside the
  // Kotlin Gradle plugin above, which ktfmt links against), so the style is configured with the
  // real type rather than reflectively from settings.gradle.kts.
  implementation(
    "com.ncorti.ktfmt.gradle:com.ncorti.ktfmt.gradle.gradle.plugin:${libs.versions.ktfmt.get()}"
  )
  // test-only: begin
  // Applied by `ComposeAiJUnitConventionsPlugin`.
  implementation(
    "de.infix.testBalloon:testBalloon-gradle-plugin:${libs.versions.testballoon.get()}"
  )
  // test-only: end
  testImplementation(platform(libs.junit.bom))
  testImplementation(libs.testballoon.framework.core)
  testImplementation(libs.kotlin.test)
  testRuntimeOnly(libs.junit.platform.launcher)
}

tasks.test { useJUnitPlatform() }

gradlePlugin {
  plugins {
    register("composeAiBaseConventions") {
      id = "composeai.base-conventions"
      implementationClass = "ee.schimke.composeai.buildlogic.ComposeAiBaseConventionsPlugin"
    }
    register("composeAiAndroidConventions") {
      id = "composeai.android-conventions"
      implementationClass = "ee.schimke.composeai.buildlogic.ComposeAiAndroidConventionsPlugin"
    }
    // test-only: begin
    register("composeAiJUnitConventions") {
      id = "composeai.junit-conventions"
      implementationClass = "ee.schimke.composeai.buildlogic.ComposeAiJUnitConventionsPlugin"
    }
    // test-only: end
    register("composeAiJvmConventions") {
      id = "composeai.jvm-conventions"
      implementationClass = "ee.schimke.composeai.buildlogic.ComposeAiJvmConventionsPlugin"
    }
    register("composeAiKotlinConventions") {
      id = "composeai.kotlin-conventions"
      implementationClass = "ee.schimke.composeai.buildlogic.ComposeAiKotlinConventionsPlugin"
    }
    register("composeAiMavenPublishing") {
      id = "composeai.maven-publishing"
      implementationClass = "ee.schimke.composeai.buildlogic.ComposeAiMavenPublishingPlugin"
    }
    register("composeAiPlatformPublishing") {
      id = "composeai.maven-publishing-platform"
      implementationClass = "ee.schimke.composeai.buildlogic.ComposeAiPlatformPublishingPlugin"
    }
  }
}
