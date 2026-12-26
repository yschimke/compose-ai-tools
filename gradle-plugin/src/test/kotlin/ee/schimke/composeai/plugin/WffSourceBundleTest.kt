package ee.schimke.composeai.plugin

import com.google.common.truth.Truth.assertThat
import de.infix.testBalloon.framework.core.testSuite
import ee.schimke.composeai.testsupport.TempFolder
import java.io.ByteArrayInputStream
import java.io.File
import java.util.zip.ZipInputStream

val WffSourceBundleTest by testSuite {
  testFixture {
    object {
      val tmp = TempFolder()
      val sha = "2087f9f9b9c27ee3c3f5b824ff73221e413cc7c7"

      /** A checkout shaped like an imported upstream: detached HEAD, `origin`, Apache licence. */
      fun repo(): File {
        val root = tmp.newFolder("upstream")
        File(root, ".git").mkdirs()
        File(root, ".git/HEAD").writeText("$sha\n")
        File(root, ".git/config")
          .writeText(
            """
            [core]
            	bare = false
            [remote "origin"]
            	url = https://github.com/bonstio/casino-gshark.git
            	fetch = +refs/heads/*:refs/remotes/origin/*
            """
              .trimIndent(),
          )
        File(root, "LICENSE")
          .writeText(
            "                                 Apache License\n Version 2.0, January 2004\n",
          )
        val res = File(root, "app/src/main/res")
        fun write(rel: String, text: String) =
          File(res, rel).apply {
            parentFile.mkdirs()
            writeText(text)
          }
        write(
          "raw/watchface_pixel.xml",
          """
          <WatchFace width="450" height="450">
            <Scene><PartImage><Image resource="hand_hour"/></PartImage>
            <PartText><Text><Font family="digital_font" size="20"/></Text></PartText></Scene>
          </WatchFace>
          """
            .trimIndent(),
        )
        write("raw/watchface.xml", """<WatchFace width="450" height="450"><Scene/></WatchFace>""")
        write(
          "xml/watch_face_info.xml",
          """<WatchFaceInfo><Preview value="@drawable/preview"/></WatchFaceInfo>""",
        )
        write(
          "xml/watch_face_shapes.xml",
          """<WatchFaces><WatchFace shape="CIRCLE" width="450" height="450" file="@raw/watchface"/></WatchFaces>""",
        )
        write("values/strings.xml", """<resources><string name="app_name">G</string></resources>""")
        write("values/integers.xml", """<resources><integer name="wff">2</integer></resources>""")
        write("drawable/hand_hour.png", "png")
        write("drawable-nodpi/preview.png", "png")
        write("drawable/unused.png", "png")
        write("font/digital_font.ttf", "ttf")
        write("layout/ignored.xml", "<x/>")
        File(root, "app/src/main/AndroidManifest.xml")
          .writeText(
            """
            <manifest xmlns:android="http://schemas.android.com/apk/res/android" package="com.example">
              <application android:hasCode="false">
                <property
                    android:name="com.google.wear.watchface.format.version"
                    android:value="@integer/wff" />
              </application>
            </manifest>
            """
              .trimIndent(),
          )
        return root
      }

      fun entries(zip: ByteArray): Map<String, String> {
        val out = LinkedHashMap<String, String>()
        ZipInputStream(ByteArrayInputStream(zip)).use { zin ->
          while (true) {
            val e = zin.nextEntry ?: break
            out[e.name] = zin.readBytes().decodeToString()
          }
        }
        return out
      }
    }
  }
    .closeWith {
      tmp.close()
    }
    .asContextForEach {
      test("packs the face in the standard WFF layout with only the resources it references") {
        val root = repo()
        val module = File(root, "app")
        val packed =
          WffSourceBundle.pack(
            previewId = "dwf__raw_watchface_pixel",
            bundlePath = "previews/dwf__raw_watchface_pixel.wff.zip",
            dwfAssetPath = "raw/watchface_pixel.xml",
            resRoots = listOf(File(module, "src/main/res")),
            androidManifests = listOf(File(module, "src/main/AndroidManifest.xml")),
            provenance = WffSourceBundle.gitProvenance(module),
          )!!

        val files = entries(packed.zip)
        assertThat(files.keys)
          .containsExactly(
            "AndroidManifest.xml",
            "LICENSE",
            "res/drawable-nodpi/preview.png",
            "res/drawable/hand_hour.png",
            "res/font/digital_font.ttf",
            "res/raw/watchface.xml",
            "res/values/integers.xml",
            "res/values/strings.xml",
            "res/xml/watch_face_info.xml",
          )
          .inOrder()
        // The face is relocated to the path WFF requires; the module's other face and the shape map
        // that names both are left out.
        assertThat(files.getValue("res/raw/watchface.xml")).contains("hand_hour")

        val m = packed.manifest
        assertThat(m.wffVersion).isEqualTo(2)
        assertThat(m.repoUrl).isEqualTo("https://github.com/bonstio/casino-gshark")
        assertThat(m.commit).isEqualTo(sha)
        assertThat(m.sourcePath).isEqualTo("app/src/main/res/raw/watchface_pixel.xml")
        assertThat(m.sourceUrl)
          .isEqualTo(
            "https://github.com/bonstio/casino-gshark/blob/$sha/app/src/main/res/raw/watchface_pixel.xml",
          )
        assertThat(m.license).isEqualTo("Apache-2.0")
        assertThat(m.licenseFile).isEqualTo("LICENSE")
        assertThat(m.files).isEqualTo(files.keys.toList())

        val json = WffSourceBundle.encodeManifest(m).decodeToString()
        assertThat(json).contains("\"wffVersion\": 2")
      }

      test("pack is byte-stable") {
        val root = repo()
        val module = File(root, "app")
        fun once() =
          WffSourceBundle.pack(
              "id",
              "previews/id.wff.zip",
              "raw/watchface.xml",
              listOf(File(module, "src/main/res")),
              listOf(File(module, "src/main/AndroidManifest.xml")),
              WffSourceBundle.gitProvenance(module),
            )!!
            .zip
        assertThat(once()).isEqualTo(once())
      }

      test("outside a git checkout provenance and licence are null, not guessed") {
        val res = tmp.newFolder("plain", "res")
        File(res, "raw").mkdirs()
        File(res, "raw/watchface.xml").writeText("<WatchFace width=\"1\" height=\"1\"/>")
        val packed =
          WffSourceBundle.pack(
            "id",
            "previews/id.wff.zip",
            "raw/watchface.xml",
            listOf(res),
            emptyList(),
            WffSourceBundle.Provenance(),
          )!!
        with(packed.manifest) {
          assertThat(wffVersion).isNull()
          assertThat(repoUrl).isNull()
          assertThat(commit).isNull()
          assertThat(sourceUrl).isNull()
          assertThat(license).isNull()
        }
        assertThat(WffSourceBundle.encodeManifest(packed.manifest).decodeToString())
          .contains("\"license\": null")
      }

      test("missing face returns null") {
        assertThat(
            WffSourceBundle.pack(
              "id",
              "p",
              "raw/nope.xml",
              listOf(tmp.newFolder("r")),
              emptyList(),
              WffSourceBundle.Provenance(),
            ),
          )
          .isNull()
      }

      test("branch HEAD resolves through loose and packed refs") {
        val root = tmp.newFolder("branch")
        File(root, ".git/refs/heads").mkdirs()
        File(root, ".git/HEAD").writeText("ref: refs/heads/main\n")
        File(root, ".git/packed-refs").writeText("# pack-refs\n$sha refs/heads/main\n")
        assertThat(WffSourceBundle.gitProvenance(root).commit).isEqualTo(sha)
        File(root, ".git/refs/heads/main").writeText("${"a".repeat(40)}\n")
        assertThat(WffSourceBundle.gitProvenance(root).commit).isEqualTo("a".repeat(40))
      }

      test("remote URLs normalise to credential-free https") {
        assertThat(WffSourceBundle.normalizeRemoteUrl("git@github.com:bonstio/casino-gshark.git"))
          .isEqualTo("https://github.com/bonstio/casino-gshark")
        assertThat(
            WffSourceBundle.normalizeRemoteUrl("https://x-access-token:abc@github.com/o/r.git"),
          )
          .isEqualTo("https://github.com/o/r")
        assertThat(WffSourceBundle.normalizeRemoteUrl("ssh://git@github.com:22/o/r"))
          .isEqualTo("https://github.com/o/r")
        assertThat(WffSourceBundle.normalizeRemoteUrl("/home/me/repo")).isNull()
      }

      test("spdx detection") {
        assertThat(
            WffSourceBundle.detectSpdx(
              "MIT License\n\nPermission is hereby granted, free of charge, to any",
            ),
          )
          .isEqualTo("MIT")
        val bsd =
          "Redistribution and use in source and binary forms, with or without modification, are " +
            "permitted provided that: 1. Redistributions of source code must retain the above " +
            "copyright notice. 2. Redistributions in binary form must reproduce the above copyright " +
            "notice."
        assertThat(WffSourceBundle.detectSpdx(bsd)).isEqualTo("BSD-2-Clause")
        val bsd3 =
          "$bsd 3. Neither the name of the copyright holder nor the names of its contributors"
        assertThat(WffSourceBundle.detectSpdx(bsd3)).isEqualTo("BSD-3-Clause")
        // The advertising clause is BSD-4-Clause, never mistaken for the allowlisted 3-clause.
        assertThat(
            WffSourceBundle.detectSpdx(
              "$bsd3. All advertising materials mentioning features or use of this software must",
            ),
          )
          .isEqualTo("BSD-4-Clause")
        // A BSD-shaped text without both redistribution clauses is unknown, not a guessed variant.
        assertThat(
            WffSourceBundle.detectSpdx(
              "Redistribution and use in source and binary forms, with or without modification",
            ),
          )
          .isNull()
        assertThat(WffSourceBundle.detectSpdx("Creative Commons CC0 1.0 Universal"))
          .isEqualTo("CC0-1.0")
        assertThat(
            WffSourceBundle.detectSpdx(
              "This is free and unencumbered software released into the public domain.",
            ),
          )
          .isEqualTo("Unlicense")
        assertThat(
            WffSourceBundle.detectSpdx(
              "Creative Commons Attribution 4.0 International Public License",
            ),
          )
          .isEqualTo("CC-BY-4.0")
        assertThat(
            WffSourceBundle.detectSpdx(
              "Creative Commons Attribution-NonCommercial 4.0 International Public License",
            ),
          )
          .isNull()
        assertThat(WffSourceBundle.detectSpdx("GNU GENERAL PUBLIC LICENSE Version 3, 29 June 2007"))
          .isEqualTo("GPL-3.0")
        assertThat(WffSourceBundle.detectSpdx("All rights reserved.")).isNull()
      }

      test("revision value source changes when the git-root licence is edited, whatever its case") {
        val root = repo()
        File(root, "LICENSE").delete()
        val license = File(root, "license.md").apply { writeText("MIT License") }
        val project = org.gradle.testfixtures.ProjectBuilder.builder().withProjectDir(root).build()
        fun revision() =
          project.providers
            .of(WffSourceRevisionValueSource::class.java) {
              parameters.directory.set(File(root, "app"))
            }
            .get()
        val before = revision()
        assertThat(before).startsWith("https://github.com/bonstio/casino-gshark $sha license.md:")
        license.writeText("Apache License Version 2.0")
        assertThat(revision()).isNotEqualTo(before)
      }
    }
}
