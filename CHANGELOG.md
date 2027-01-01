# Changelog

## [2.118.0](https://github.com/yschimke/compose-ai-tools/compare/v2.117.0...v2.118.0) (2027-01-01)


### Features

* show every adaptive icon in all the launcher shapes ([#6993](https://github.com/yschimke/compose-ai-tools/issues/6993)) ([be2d677](https://github.com/yschimke/compose-ai-tools/commit/be2d677fccd35262d6a7981d965fb6f6f9f64377))

## [2.117.0](https://github.com/yschimke/compose-ai-tools/compare/v2.116.1...v2.117.0) (2027-01-01)


### Features

* render themed icons for launcher icons without a monochrome layer ([#6989](https://github.com/yschimke/compose-ai-tools/issues/6989)) ([f521e47](https://github.com/yschimke/compose-ai-tools/commit/f521e47a24fe2b401b751897afdfb3c51203bf1b))


### Bug Fixes

* **deps:** update rc-players to 5.0.0 ([#6994](https://github.com/yschimke/compose-ai-tools/issues/6994)) ([b6fe6bf](https://github.com/yschimke/compose-ai-tools/commit/b6fe6bf0cb6486f4aaf694f93c35d177a9035a2d))

## [2.116.1](https://github.com/yschimke/compose-ai-tools/compare/v2.116.0...v2.116.1) (2027-01-01)


### Bug Fixes

* **deps:** update compose-preview-daemon to 3.31.0 and contracts to 3.52.1 ([#6992](https://github.com/yschimke/compose-ai-tools/issues/6992)) ([004687e](https://github.com/yschimke/compose-ai-tools/commit/004687efd1a22d9e1fe085975d4e758f03a8e51e))
* **deps:** update dependency com.github.luben:zstd-jni to v1.6.0-3 ([#6987](https://github.com/yschimke/compose-ai-tools/issues/6987)) ([1e49330](https://github.com/yschimke/compose-ai-tools/commit/1e49330ff620add7db67d58139923fa917c5b570))

## [2.116.0](https://github.com/yschimke/compose-ai-tools/compare/v2.115.5...v2.116.0) (2026-12-27)


### Features

* **cli:** compose-render refuses retired command names and names their replacement ([#6982](https://github.com/yschimke/compose-ai-tools/issues/6982)) ([eac115a](https://github.com/yschimke/compose-ai-tools/commit/eac115a174633e828f25eae055fef026b30abdbd))


### Bug Fixes

* **cli:** compose-preview's deprecation notice names commands compose-render accepts ([#6983](https://github.com/yschimke/compose-ai-tools/issues/6983)) ([5ebab2d](https://github.com/yschimke/compose-ai-tools/commit/5ebab2dc9110b3fa31a387bf9cc719b0463bae98))
* repair the release preview diff and avoid Maven Central 429s in design artifacts ([#6979](https://github.com/yschimke/compose-ai-tools/issues/6979)) ([6cb181f](https://github.com/yschimke/compose-ai-tools/commit/6cb181fcf846b883dd7e2c80bfe45d512575cdcd))

## [2.115.5](https://github.com/yschimke/compose-ai-tools/compare/v2.115.4...v2.115.5) (2026-12-26)


### Bug Fixes

* keep render-guest daemons within the guest's memory ([#6977](https://github.com/yschimke/compose-ai-tools/issues/6977)) ([26354b2](https://github.com/yschimke/compose-ai-tools/commit/26354b2a83ff05f24a25247d05ddd5faca632609))

## [2.115.4](https://github.com/yschimke/compose-ai-tools/compare/v2.115.3...v2.115.4) (2026-12-26)


### Bug Fixes

* **apply:** harden publish handoff validation and token cleanup (GHSA-545c-vgrf-2v7h) ([#6956](https://github.com/yschimke/compose-ai-tools/issues/6956)) ([3ee7979](https://github.com/yschimke/compose-ai-tools/commit/3ee7979849016e8cd1c197316722618191162598))
* build theme-pin-runtime for Kotlin 2.2 ([#6962](https://github.com/yschimke/compose-ai-tools/issues/6962)) ([2904e63](https://github.com/yschimke/compose-ai-tools/commit/2904e63f158c7158ed713b27274797aeb93535ca))
* **deps:** update androidx ([#6955](https://github.com/yschimke/compose-ai-tools/issues/6955)) ([86f63cc](https://github.com/yschimke/compose-ai-tools/commit/86f63cc6601a5955d2ce53c82252090fddc55876))
* **deps:** update dependency androidx.activity:activity-compose to v1.13.1 ([#6964](https://github.com/yschimke/compose-ai-tools/issues/6964)) ([f9d73bb](https://github.com/yschimke/compose-ai-tools/commit/f9d73bb6f5e7dfd10e7d0e37f6bf261f24eb6808))
* **deps:** update dependency com.google.protobuf:protobuf-java to v4.37.1 ([#6965](https://github.com/yschimke/compose-ai-tools/issues/6965)) ([5b04d34](https://github.com/yschimke/compose-ai-tools/commit/5b04d3465135610f1a2059f6c72af7cd90743f7f))
* **deps:** update dependency org.jetbrains.kotlinx:kotlinx-datetime to v0.9.0 ([#6966](https://github.com/yschimke/compose-ai-tools/issues/6966)) ([880069c](https://github.com/yschimke/compose-ai-tools/commit/880069c15fc4d0a280a8c793a2104ba8d42a5a60))
* **deps:** update dependency org.jetbrains.skiko:skiko-awt to v0.158.0 ([#6959](https://github.com/yschimke/compose-ai-tools/issues/6959)) ([30afc6b](https://github.com/yschimke/compose-ai-tools/commit/30afc6b1247f5ca718a715a1e7840136af06ab3f))
* **deps:** update ktor to v3.6.3 ([#6958](https://github.com/yschimke/compose-ai-tools/issues/6958)) ([0a5eba4](https://github.com/yschimke/compose-ai-tools/commit/0a5eba4bb91942ddb741e67081d81df5ce71e465))
* find Robolectric's android-all in the render guest ([#6963](https://github.com/yschimke/compose-ai-tools/issues/6963)) ([8be6324](https://github.com/yschimke/compose-ai-tools/commit/8be6324a26ec0c513a90c79c0000c382cda0d778))

## [2.115.3](https://github.com/yschimke/compose-ai-tools/compare/v2.115.2...v2.115.3) (2026-12-22)


### Bug Fixes

* **cli:** ship bin/compose-render with its executable bit ([#6950](https://github.com/yschimke/compose-ai-tools/issues/6950)) ([d3929b8](https://github.com/yschimke/compose-ai-tools/commit/d3929b8d73724f1f6a3e4eda0c6b588b8a8953a4))
* **deps:** update dependency com.android.tools.screenshot:screenshot-validation-api to v0.0.1-alpha18 ([#6945](https://github.com/yschimke/compose-ai-tools/issues/6945)) ([fdea26f](https://github.com/yschimke/compose-ai-tools/commit/fdea26f180563b292dd64afb4dc35236789e639c))

## [2.115.2](https://github.com/yschimke/compose-ai-tools/compare/v2.115.1...v2.115.2) (2026-12-21)


### Bug Fixes

* **remotecompose-json:** compile JPEG resources.bitmaps by re-encoding them as PNG ([#6942](https://github.com/yschimke/compose-ai-tools/issues/6942)) ([036d8da](https://github.com/yschimke/compose-ai-tools/commit/036d8da4b388bdeead2c9971dbd5a9e71b68dae0))

## [2.115.1](https://github.com/yschimke/compose-ai-tools/compare/v2.115.0...v2.115.1) (2026-12-20)


### Bug Fixes

* **deps:** update dependency @design-parity/export-driver to v1.19.1 ([#6938](https://github.com/yschimke/compose-ai-tools/issues/6938)) ([2b2ea9c](https://github.com/yschimke/compose-ai-tools/commit/2b2ea9c5fcd41e7edc86ae1e2f3b4372eccb5c7e))
* **deps:** update dependency @design-parity/export-driver to v1.19.1 ([#6939](https://github.com/yschimke/compose-ai-tools/issues/6939)) ([1d6b0bf](https://github.com/yschimke/compose-ai-tools/commit/1d6b0bf9d4936b213be79fd244f250c1fd324ef0))

## [2.115.0](https://github.com/yschimke/compose-ai-tools/compare/v2.114.0...v2.115.0) (2026-12-20)


### Features

* let callers give the Remote Compose parity lanes their own fonts ([#6934](https://github.com/yschimke/compose-ai-tools/issues/6934)) ([5231f5e](https://github.com/yschimke/compose-ai-tools/commit/5231f5e7701aca3a6c0caf3e610ec54ec4b6fe40))

## [2.114.0](https://github.com/yschimke/compose-ai-tools/compare/v2.113.4...v2.114.0) (2026-12-20)


### Features

* **remotecompose-json:** every graphicsLayer attribute and an image component in the state profile ([#6933](https://github.com/yschimke/compose-ai-tools/issues/6933)) ([1c04485](https://github.com/yschimke/compose-ai-tools/commit/1c0448584908e7d3e9c35fbbda2f8bc870de07dd))


### Bug Fixes

* **deps:** update dependency ee.schimke.composeai:rc-players-bom to v4.17.0 ([#6926](https://github.com/yschimke/compose-ai-tools/issues/6926)) ([50c171a](https://github.com/yschimke/compose-ai-tools/commit/50c171a62bf7fe79ffe32c4551512f571efda590))
* **deps:** update dependency ee.schimke.composeai:rc-players-bom to v4.18.1 ([#6931](https://github.com/yschimke/compose-ai-tools/issues/6931)) ([bcd28c8](https://github.com/yschimke/compose-ai-tools/commit/bcd28c8417a87dc3f85878a3f884656ffded9eeb))
* **deps:** update roborazzi to v1.82.0 ([#6932](https://github.com/yschimke/compose-ai-tools/issues/6932)) ([48575b9](https://github.com/yschimke/compose-ai-tools/commit/48575b9e94f120e5d91a5a31260a4cb3083ad8af))
* **discovery:** include locale in multipreview variant suffixes ([#6930](https://github.com/yschimke/compose-ai-tools/issues/6930)) ([7e29427](https://github.com/yschimke/compose-ai-tools/commit/7e294278f5fbfa6ea313aa3cfb50d8263075d834))

## [2.113.4](https://github.com/yschimke/compose-ai-tools/compare/v2.113.3...v2.113.4) (2026-12-19)


### Bug Fixes

* **deps:** update compose-preview-daemon to 3.30.7 ([#6921](https://github.com/yschimke/compose-ai-tools/issues/6921)) ([790e0ac](https://github.com/yschimke/compose-ai-tools/commit/790e0ac7f4e6329be46a8290a7cbe4b3987ca476))
* **deps:** update compose-preview-daemon to 3.30.8 ([#6923](https://github.com/yschimke/compose-ai-tools/issues/6923)) ([5db60f9](https://github.com/yschimke/compose-ai-tools/commit/5db60f9f03d30f5e3271b88b90794be143937453))
* **deps:** update rc-players ([#6919](https://github.com/yschimke/compose-ai-tools/issues/6919)) ([ef2fa62](https://github.com/yschimke/compose-ai-tools/commit/ef2fa6204643d11dd2b4e810df2332d37dcfb6e1))

## [2.113.3](https://github.com/yschimke/compose-ai-tools/compare/v2.113.2...v2.113.3) (2026-12-19)


### Bug Fixes

* **a11y:** skip activity and app tour previews in the daemon ATF fetch ([#6913](https://github.com/yschimke/compose-ai-tools/issues/6913)) ([325d283](https://github.com/yschimke/compose-ai-tools/commit/325d283fccc07cc167dbaa222c2f87b3eba97a6e))
* **deps:** update dependency com.github.luben:zstd-jni to v1.6.0-2 ([#6917](https://github.com/yschimke/compose-ai-tools/issues/6917)) ([2f99b96](https://github.com/yschimke/compose-ai-tools/commit/2f99b963f0613284bd0d4a71921858c183bf7833))
* **deps:** update dependency ee.schimke.composeai:rc-players-bom to v4.13.3 ([#6900](https://github.com/yschimke/compose-ai-tools/issues/6900)) ([423e62a](https://github.com/yschimke/compose-ai-tools/commit/423e62a25ca2f7e45bb0fc81a402dbd97da306a1))
* **deps:** update rc-players to 4.16.0 ([#6916](https://github.com/yschimke/compose-ai-tools/issues/6916)) ([52cf4f5](https://github.com/yschimke/compose-ai-tools/commit/52cf4f58f08bd3484fafa50d0a5f8740681d85fa))

## [2.113.2](https://github.com/yschimke/compose-ai-tools/compare/v2.113.1...v2.113.2) (2026-12-18)


### Bug Fixes

* **deps:** update compose-preview-daemon to 3.30.6 ([#6911](https://github.com/yschimke/compose-ai-tools/issues/6911)) ([a6e4004](https://github.com/yschimke/compose-ai-tools/commit/a6e40045aa4e19fa9f2f997bbcd5e5465d92a97b))

## [2.113.1](https://github.com/yschimke/compose-ai-tools/compare/v2.113.0...v2.113.1) (2026-12-18)


### Bug Fixes

* **deps:** update AndroidX Remote Compose to 1.0.0-alpha26 and Glance Wear to 1.0.0-alpha25 ([#6906](https://github.com/yschimke/compose-ai-tools/issues/6906)) ([1375a38](https://github.com/yschimke/compose-ai-tools/commit/1375a385b2c98a50cb5d150e490dd3ca439840e4))

## [2.113.0](https://github.com/yschimke/compose-ai-tools/compare/v2.112.0...v2.113.0) (2026-12-17)


### Features

* **discovery:** call a composable declared in an object through the object ([#6907](https://github.com/yschimke/compose-ai-tools/issues/6907)) ([0463116](https://github.com/yschimke/compose-ai-tools/commit/0463116850d5eb37678d47b188a82f16b59e16f7))


### Bug Fixes

* **deps:** update dependency com.google.protobuf:protobuf-java to v4.37.0 ([#6898](https://github.com/yschimke/compose-ai-tools/issues/6898)) ([cc24535](https://github.com/yschimke/compose-ai-tools/commit/cc2453500bca0ddc8fe802aaa038577ad33290a6))
* **deps:** update dependency io.github.classgraph:classgraph to v5.0.3 ([#6896](https://github.com/yschimke/compose-ai-tools/issues/6896)) ([0b7718e](https://github.com/yschimke/compose-ai-tools/commit/0b7718ec13b5979a3173bb1b40a06e0a8621f637))
* **deps:** update dependency org.gradle:gradle-tooling-api to v9.9.4 ([#6905](https://github.com/yschimke/compose-ai-tools/issues/6905)) ([e8152ff](https://github.com/yschimke/compose-ai-tools/commit/e8152ff7ec254849b8be30dbbd88ef4b5ab5b105))
* **discovery:** accept a gated remember factory the component already opts into ([#6903](https://github.com/yschimke/compose-ai-tools/issues/6903)) ([364414d](https://github.com/yschimke/compose-ai-tools/commit/364414d43890cc7318b43478f7d60ee69f9d2e69))

## [2.112.0](https://github.com/yschimke/compose-ai-tools/compare/v2.111.0...v2.112.0) (2026-12-14)


### Features

* **ui-builder:** publish a catalog's Remote JSON recipes in statusSemantics ([#6889](https://github.com/yschimke/compose-ai-tools/issues/6889)) ([7b53344](https://github.com/yschimke/compose-ai-tools/commit/7b533440131b21e69746ec84f939801b6efba9f1))

## [2.111.0](https://github.com/yschimke/compose-ai-tools/compare/v2.110.1...v2.111.0) (2026-12-14)


### Features

* **remotecompose-json:** colour tweens driven by state in the state profile ([#6885](https://github.com/yschimke/compose-ai-tools/issues/6885)) ([663a1f9](https://github.com/yschimke/compose-ai-tools/commit/663a1f981966a26c6fc7ab509e53befcd3555f1d))

## [2.110.1](https://github.com/yschimke/compose-ai-tools/compare/v2.110.0...v2.110.1) (2026-12-14)


### Bug Fixes

* **gradle-plugin:** find components inside singleton lambdas compiled by Kotlin 2.5 ([#6883](https://github.com/yschimke/compose-ai-tools/issues/6883)) ([b9975be](https://github.com/yschimke/compose-ai-tools/commit/b9975be29dd4d6cd643de2b0ad8855664dbacb38))

## [2.110.0](https://github.com/yschimke/compose-ai-tools/compare/v2.109.2...v2.110.0) (2026-12-13)


### Features

* **remotecompose-json:** accept domain-qualified state names ([#6880](https://github.com/yschimke/compose-ai-tools/issues/6880)) ([633465c](https://github.com/yschimke/compose-ai-tools/commit/633465c7c0a127db74923e204d1f09096d68b45a))


### Bug Fixes

* **deps:** update androidx to v1.0.0-alpha23 ([#6871](https://github.com/yschimke/compose-ai-tools/issues/6871)) ([2e44d61](https://github.com/yschimke/compose-ai-tools/commit/2e44d613a12c21e3accb8b3bca09206d95ef5aae))
* **deps:** update dependency org.checkerframework:checker-qual to v4.5.0 ([#6867](https://github.com/yschimke/compose-ai-tools/issues/6867)) ([3861fad](https://github.com/yschimke/compose-ai-tools/commit/3861fad8c91b4f140c50a2acbfb2ab427f51e630))
* **deps:** update metro to v1.6.1 ([#6872](https://github.com/yschimke/compose-ai-tools/issues/6872)) ([2c190e2](https://github.com/yschimke/compose-ai-tools/commit/2c190e28256cb471f64adb382333b568e8a7292c))
* **deps:** update roborazzi to v1.81.0 ([#6875](https://github.com/yschimke/compose-ai-tools/issues/6875)) ([716fca1](https://github.com/yschimke/compose-ai-tools/commit/716fca1ad2473f63953e92aaea287fed6c167125))

## [2.109.2](https://github.com/yschimke/compose-ai-tools/compare/v2.109.1...v2.109.2) (2026-12-08)


### Bug Fixes

* **deps:** update dependency ee.schimke.composeai:compose-preview-daemon-bom to v3.30.4 ([#6863](https://github.com/yschimke/compose-ai-tools/issues/6863)) ([3d48c95](https://github.com/yschimke/compose-ai-tools/commit/3d48c952b9f9b98e08f7bdd83d00d925757419d4))
* **deps:** update ktfmt to v0.29.0 ([#6852](https://github.com/yschimke/compose-ai-tools/issues/6852)) ([5d9d92c](https://github.com/yschimke/compose-ai-tools/commit/5d9d92cf378f6821e25c7a4368c8f1815d29f33e))
* **deps:** update rc-players-bom to v4.7.0 and Remote Compose to 1.0.0-alpha25 ([#6862](https://github.com/yschimke/compose-ai-tools/issues/6862)) ([b32c107](https://github.com/yschimke/compose-ai-tools/commit/b32c107d547551293fcb1661e71bd5c70f7440df))
* **deps:** update roborazzi to v1.80.0 ([#6857](https://github.com/yschimke/compose-ai-tools/issues/6857)) ([1d881e3](https://github.com/yschimke/compose-ai-tools/commit/1d881e30a16dd350ddbbc453f16b71f72430df6f))

## [2.109.1](https://github.com/yschimke/compose-ai-tools/compare/v2.109.0...v2.109.1) (2026-12-06)


### Bug Fixes

* **deps:** update dependency ee.schimke.composeai:compose-preview-daemon-bom to v3.30.2 ([#6844](https://github.com/yschimke/compose-ai-tools/issues/6844)) ([dc8489a](https://github.com/yschimke/compose-ai-tools/commit/dc8489a9b3c5094749d852182a73cc0d35e4dbc2))
* **deps:** update dependency ee.schimke.composeai:rc-players-bom to v4.5.1 ([#6845](https://github.com/yschimke/compose-ai-tools/issues/6845)) ([81839f3](https://github.com/yschimke/compose-ai-tools/commit/81839f312d1ce9e9302876fa6ac4c1f2148a504b))
* **deps:** update dependency ee.schimke.composeai:rc-players-bom to v4.5.2 ([#6850](https://github.com/yschimke/compose-ai-tools/issues/6850)) ([0833fa3](https://github.com/yschimke/compose-ai-tools/commit/0833fa3ee4f2ed73c70c2a4f78aa1b9d7dd01237))
* **deps:** update dependency ee.schimke.composeai:rc-players-bom to v4.6.0 ([#6851](https://github.com/yschimke/compose-ai-tools/issues/6851)) ([06c2e76](https://github.com/yschimke/compose-ai-tools/commit/06c2e76fb9240ca9fc7ee274873b855886afee24))
* **deps:** update dependency org.gradle:gradle-tooling-api to v9.9.3 ([#6849](https://github.com/yschimke/compose-ai-tools/issues/6849)) ([17649a9](https://github.com/yschimke/compose-ai-tools/commit/17649a9090b44e92a7987a6753cacb9295dfcbef))
* treat the per-tool compose-render plugin as providing the MCP server ([#6842](https://github.com/yschimke/compose-ai-tools/issues/6842)) ([e30a989](https://github.com/yschimke/compose-ai-tools/commit/e30a98951247dccc1f568644804a50d3a73bd5d2))

## [2.109.0](https://github.com/yschimke/compose-ai-tools/compare/v2.108.1...v2.109.0) (2026-12-02)


### Features

* **cli:** forward server/simulator without auto-downloading, drop serve-wasm fork and moved docs ([#6829](https://github.com/yschimke/compose-ai-tools/issues/6829)) ([74946d6](https://github.com/yschimke/compose-ai-tools/commit/74946d6637b70933cedd4ea7df6474875fb6e270))


### Bug Fixes

* **bundle:** remember a coordinate no repository serves matching bytes for ([#6826](https://github.com/yschimke/compose-ai-tools/issues/6826)) ([c2fe932](https://github.com/yschimke/compose-ai-tools/commit/c2fe932f531ef590ed6aefc487eecaf1bac9f7b7))
* **deps:** update agp to v9.5.3 ([#6834](https://github.com/yschimke/compose-ai-tools/issues/6834)) ([dafb976](https://github.com/yschimke/compose-ai-tools/commit/dafb9769cc6d4cbe27d55914eca0ef49f794b0e7))
* **deps:** update dependency com.android.tools.emulator:proto to v32.5.3 ([#6836](https://github.com/yschimke/compose-ai-tools/issues/6836)) ([6140b73](https://github.com/yschimke/compose-ai-tools/commit/6140b73158ac3093ee99b78d44f20ab5720258a1))
* **deps:** update ktor to v3.6.2 ([#6832](https://github.com/yschimke/compose-ai-tools/issues/6832)) ([c3c9646](https://github.com/yschimke/compose-ai-tools/commit/c3c96461ddceedc78e4f9aee92eacd185f3b7e28))
* **render-host:** read only daemon outputs inside the session's workspace ([#6833](https://github.com/yschimke/compose-ai-tools/issues/6833)) ([ec104ea](https://github.com/yschimke/compose-ai-tools/commit/ec104ea0b1977ddb6b1d2839f647a465248166ad))

## [2.108.1](https://github.com/yschimke/compose-ai-tools/compare/v2.108.0...v2.108.1) (2026-12-02)


### Bug Fixes

* **deps:** update dependency com.github.luben:zstd-jni to v1.6.0-1 ([#6823](https://github.com/yschimke/compose-ai-tools/issues/6823)) ([2702999](https://github.com/yschimke/compose-ai-tools/commit/27029997ae10a750c09396cc382548724ce20ac7))
* **deps:** update dependency ee.schimke.composeai:rc-players-bom to v4.3.0 ([#6824](https://github.com/yschimke/compose-ai-tools/issues/6824)) ([02a267b](https://github.com/yschimke/compose-ai-tools/commit/02a267b135324c7e40f3f8a4e92a0494f667176c))
* **deps:** update rc-players to 4.3.0 ([#6821](https://github.com/yschimke/compose-ai-tools/issues/6821)) ([3681aad](https://github.com/yschimke/compose-ai-tools/commit/3681aad0e41f6c8c950397ec9c92fcbddd36673a))

## [2.108.0](https://github.com/yschimke/compose-ai-tools/compare/v2.107.3...v2.108.0) (2026-12-01)


### Features

* **serve:** add rust-gpui Remote Compose player backend and RcGpuiServerRenderer ([#6819](https://github.com/yschimke/compose-ai-tools/issues/6819)) ([57f1892](https://github.com/yschimke/compose-ai-tools/commit/57f1892201506fd8a36b284fb5badb74ee8f5abe))


### Bug Fixes

* **bundle:** record built jar sha256 on unhashed Bazel Maven coordinates ([#6814](https://github.com/yschimke/compose-ai-tools/issues/6814)) ([15afeb9](https://github.com/yschimke/compose-ai-tools/commit/15afeb91ae605ecedab62befef26d58779e985ca))
* **serve:** forward explicit Linux Vulkan ICD env vars to rc-gpui-render children ([#6820](https://github.com/yschimke/compose-ai-tools/issues/6820)) ([e14eeb4](https://github.com/yschimke/compose-ai-tools/commit/e14eeb485cba341e7ba2be3aed84310345cf43e6))

## [2.107.3](https://github.com/yschimke/compose-ai-tools/compare/v2.107.2...v2.107.3) (2026-12-01)


### Bug Fixes

* **deps:** update compose-preview-contracts to 3.48.0 and compose-preview-daemon to 3.30.0 ([#6813](https://github.com/yschimke/compose-ai-tools/issues/6813)) ([815f8ac](https://github.com/yschimke/compose-ai-tools/commit/815f8ac8b3e290d810ac4200dff582d59436c200))

## [2.107.2](https://github.com/yschimke/compose-ai-tools/compare/v2.107.1...v2.107.2) (2026-12-01)


### Bug Fixes

* **bundle:** resolve an AAR's libs jars and Gradle module variants by their sha256 ([#6806](https://github.com/yschimke/compose-ai-tools/issues/6806)) ([a331481](https://github.com/yschimke/compose-ai-tools/commit/a331481fd627e83c2e63180f8004983ebce9abbd))
* **bundle:** resolve platform-classified jars by their recorded sha256 ([#6802](https://github.com/yschimke/compose-ai-tools/issues/6802)) ([b429331](https://github.com/yschimke/compose-ai-tools/commit/b429331d1a32a8d3e252afacd102cebe086bb5e8))
* **bundle:** reuse a cached platform-classified jar ([#6804](https://github.com/yschimke/compose-ai-tools/issues/6804)) ([8e2ee97](https://github.com/yschimke/compose-ai-tools/commit/8e2ee9735ccb6ed13701314fb52191ff9a606331))
* **deps:** update grpc to v1.86.0 ([#6810](https://github.com/yschimke/compose-ai-tools/issues/6810)) ([78385bf](https://github.com/yschimke/compose-ai-tools/commit/78385bf5168dfaecb931ba65f4e4fafcdac97e69))
* **gradle-plugin:** skip SimulatorManagedDevice on KMP-Android modules ([#6807](https://github.com/yschimke/compose-ai-tools/issues/6807)) ([ed5a285](https://github.com/yschimke/compose-ai-tools/commit/ed5a2853ea4752e14cfcf1063ba375e4eb4e7865))

## [2.107.1](https://github.com/yschimke/compose-ai-tools/compare/v2.107.0...v2.107.1) (2026-12-01)


### Bug Fixes

* **deps:** update dependency com.github.luben:zstd-jni to v1.5.7-29 ([#6798](https://github.com/yschimke/compose-ai-tools/issues/6798)) ([f3d85c7](https://github.com/yschimke/compose-ai-tools/commit/f3d85c7b25a9637962b9c680c389968e7fe6ffb0))

## [2.107.0](https://github.com/yschimke/compose-ai-tools/compare/v2.106.0...v2.107.0) (2026-11-30)


### Features

* **cli:** compose-render shared options: positional previews, -o, -v/-vv, one exit-code table ([#6789](https://github.com/yschimke/compose-ai-tools/issues/6789)) ([4799630](https://github.com/yschimke/compose-ai-tools/commit/47996306fa27e807b0ce5997888ab8991492d0e1))
* **render-host:** run live catalog daemons in the render-run guest ([#6795](https://github.com/yschimke/compose-ai-tools/issues/6795)) ([f6d80f3](https://github.com/yschimke/compose-ai-tools/commit/f6d80f35aad0e969819934a30dadf887ef5801ff))


### Bug Fixes

* **bundle:** keep searching repositories after a strict mismatch ([#6791](https://github.com/yschimke/compose-ai-tools/issues/6791)) ([6331efa](https://github.com/yschimke/compose-ai-tools/commit/6331efa3d367f28d64168c347e710f6062b1ed34))
* **bundle:** verify every Maven coordinate a live bundle executes ([#6790](https://github.com/yschimke/compose-ai-tools/issues/6790)) ([92cfb26](https://github.com/yschimke/compose-ai-tools/commit/92cfb26721e5fde85632b331df2392107b66d74c))
* **deps:** update dependency org.conscrypt:conscrypt-android to v2.10.0 ([#6796](https://github.com/yschimke/compose-ai-tools/issues/6796)) ([0da59aa](https://github.com/yschimke/compose-ai-tools/commit/0da59aaf6154f74f95c414ac57c0b6219467eec9))
* **render-host:** give render children an allowlisted environment ([#6787](https://github.com/yschimke/compose-ai-tools/issues/6787)) ([f71a8da](https://github.com/yschimke/compose-ai-tools/commit/f71a8da1817b98dbac5ba28ca71f57a6685804b2))
* **render-host:** no live lane when the render runner is not there ([#6797](https://github.com/yschimke/compose-ai-tools/issues/6797)) ([e38c6fe](https://github.com/yschimke/compose-ai-tools/commit/e38c6fe33867e2b83fd2da30ad82aedb86a68058))

## [2.106.0](https://github.com/yschimke/compose-ai-tools/compare/v2.105.0...v2.106.0) (2026-11-30)


### Features

* **cli:** `compose-render render` reports each preview, as `show` does ([#6785](https://github.com/yschimke/compose-ai-tools/issues/6785)) ([3a058d2](https://github.com/yschimke/compose-ai-tools/commit/3a058d2de4b7d3bb06fced0e60b41b9c9e5a1bd2))
* **cli:** add `compose-render mcp call` for one MCP tool call from the command line ([#6780](https://github.com/yschimke/compose-ai-tools/issues/6780)) ([139acc1](https://github.com/yschimke/compose-ai-tools/commit/139acc11fd7f2768031ed3b73957b0359fda594f))
* **cli:** route the compose-render command surface, and stop `update --help` from updating ([#6784](https://github.com/yschimke/compose-ai-tools/issues/6784)) ([0a7a9e4](https://github.com/yschimke/compose-ai-tools/commit/0a7a9e4eda08965ddf10750de4f8a80c5920bd7a))


### Bug Fixes

* **cli:** recognize --pair-module and session daemon flags for android-simulator ([#6781](https://github.com/yschimke/compose-ai-tools/issues/6781)) ([93f784d](https://github.com/yschimke/compose-ai-tools/commit/93f784d377430466749d4ae8847333ff5d695e51))
* **deps:** update dependency ee.schimke.composeai:rc-players-bom to v4.1.0 ([#6783](https://github.com/yschimke/compose-ai-tools/issues/6783)) ([738b159](https://github.com/yschimke/compose-ai-tools/commit/738b159272c22f24608adb5fe54c34f18c818bc4))

## [2.105.0](https://github.com/yschimke/compose-ai-tools/compare/v2.104.0...v2.105.0) (2026-11-29)


### Features

* add Wear OS global status bar support to simulator ([#6738](https://github.com/yschimke/compose-ai-tools/issues/6738)) ([77ff794](https://github.com/yschimke/compose-ai-tools/commit/77ff794a44db84f62a3a6b8864d85ecd9d4932dd))
* app-hosted widgets, frame-commit callbacks and am wait-for-broadcast-idle in the simulator ([#6715](https://github.com/yschimke/compose-ai-tools/issues/6715)) ([2939867](https://github.com/yschimke/compose-ai-tools/commit/2939867e2428036da2e7d8e57b4787866b3c5c2f))
* audio files and codecs in the simulator, test-APK context and assets ([#6703](https://github.com/yschimke/compose-ai-tools/issues/6703)) ([0f67022](https://github.com/yschimke/compose-ai-tools/commit/0f67022152b54c196c8f1b8070ac590d26042bc3))
* **cli:** ship the CLI as compose-render, with compose-preview as a deprecated alias ([#6778](https://github.com/yschimke/compose-ai-tools/issues/6778)) ([a32f6d6](https://github.com/yschimke/compose-ai-tools/commit/a32f6d656015b5b5be349d593123ecc3125a9907))
* faster simulator instrumentation runs: remembered setup, --shards, --pool ([#6708](https://github.com/yschimke/compose-ai-tools/issues/6708)) ([b5637cc](https://github.com/yschimke/compose-ai-tools/commit/b5637cc4c2713cceade842d39cb83ee43af0f52e))
* **gradle-plugin:** add AGP Compose Preview Screenshot Testing interop ([#6757](https://github.com/yschimke/compose-ai-tools/issues/6757)) ([b048049](https://github.com/yschimke/compose-ai-tools/commit/b048049e0a113138086d1215b893a73550666c14))
* **gradle-plugin:** emit module jvmTarget in btaCompile and daemon sysprops ([#6720](https://github.com/yschimke/compose-ai-tools/issues/6720)) ([1082de5](https://github.com/yschimke/compose-ai-tools/commit/1082de564f9da82d74fe05ad9721f20f28d1ea22))
* honour @SdkSuppress in simulator instrumentation runs; fix enum InnerClasses flags; optional XR stays a phone ([#6713](https://github.com/yschimke/compose-ai-tools/issues/6713)) ([a03c9d3](https://github.com/yschimke/compose-ai-tools/commit/a03c9d3a8a5fc9a76c4d71230f0a1ea526beed79))
* simulator instrumentation runs honour the test runner's application, start at API 33, and find Google samples' tests ([#6717](https://github.com/yschimke/compose-ai-tools/issues/6717)) ([9b9b168](https://github.com/yschimke/compose-ai-tools/commit/9b9b1689dfce53ce18137ed20b30a9a30c096a11))
* **simulator:** add comprehensive Wear Health Services support ([#6742](https://github.com/yschimke/compose-ai-tools/issues/6742)) ([3aef2b1](https://github.com/yschimke/compose-ai-tools/commit/3aef2b1ae5dc3ea06a402924fe13877416b567b5))
* **simulator:** add MediaStore, CalendarProvider, Toast a11y events, appops, and test isolation ([#6754](https://github.com/yschimke/compose-ai-tools/issues/6754)) ([0bfd968](https://github.com/yschimke/compose-ai-tools/commit/0bfd968fe67344d05ab6ea36b9fce3fa8abe68b2))
* **simulator:** add modular Firebase emulator and local IPC support ([#6748](https://github.com/yschimke/compose-ai-tools/issues/6748)) ([86cb0ac](https://github.com/yschimke/compose-ai-tools/commit/86cb0ac3d50df045fe512937c7b3411839f7d434))
* **simulator:** add modular GMS Auth & Identity simulation (:simulator-gms-auth) ([#6750](https://github.com/yschimke/compose-ai-tools/issues/6750)) ([777f37b](https://github.com/yschimke/compose-ai-tools/commit/777f37b0307152f7f85bad3daf0cfd93fa302bd3))
* **simulator:** build the Rive host library for macOS too ([#6759](https://github.com/yschimke/compose-ai-tools/issues/6759)) ([0bb7c17](https://github.com/yschimke/compose-ai-tools/commit/0bb7c173f8275e0548b45cc377074442ca97eed3))
* **simulator:** curve Wear GSB along 12 o'clock arc with cached Google Sans Flex ([#6740](https://github.com/yschimke/compose-ai-tools/issues/6740)) ([ae16a71](https://github.com/yschimke/compose-ai-tools/commit/ae16a7189ebc69718e945340467d0d6879d16cfa))
* **simulator:** integrate androidTest with AGP Gradle Managed Devices ([#6744](https://github.com/yschimke/compose-ai-tools/issues/6744)) ([21a114c](https://github.com/yschimke/compose-ai-tools/commit/21a114c0af89f5957fa35b034a959557d5627961))
* **simulator:** run Rive apps, with a host librive-android and TextureView surfaces ([#6753](https://github.com/yschimke/compose-ai-tools/issues/6753)) ([69c5ccd](https://github.com/yschimke/compose-ai-tools/commit/69c5ccd8a2c1c9279866e87021a691c36a98a8fc))
* UiAutomator and PixelCopy in simulator instrumentation runs; the simulated clock keeps up with real time ([#6710](https://github.com/yschimke/compose-ai-tools/issues/6710)) ([c6ab7a0](https://github.com/yschimke/compose-ai-tools/commit/c6ab7a06fdfddd074fe66d9b02807a68ee62ff42))


### Bug Fixes

* **deps:** update androidx to v1.0.0-rc01 ([#6714](https://github.com/yschimke/compose-ai-tools/issues/6714)) ([9eaca9a](https://github.com/yschimke/compose-ai-tools/commit/9eaca9ab0738f7886328c27aed9006c4a5d917e4))
* **deps:** update androidx-compose ([#6724](https://github.com/yschimke/compose-ai-tools/issues/6724)) ([171b7ff](https://github.com/yschimke/compose-ai-tools/commit/171b7ff78eaa13111c1da5894aa3c02ff9d8450b))
* **deps:** update androidx-wear to v1.7.2 ([#6723](https://github.com/yschimke/compose-ai-tools/issues/6723)) ([c8cdbc0](https://github.com/yschimke/compose-ai-tools/commit/c8cdbc0c06b3ab755811036c8d9a86527760ad29))
* **deps:** update dependency com.android.tools.build:gradle to v9.5.2 ([#6735](https://github.com/yschimke/compose-ai-tools/issues/6735)) ([a0a611e](https://github.com/yschimke/compose-ai-tools/commit/a0a611e4b66a1ef675d578a58df931fb47cf05e4))
* **deps:** update dependency com.android.tools.emulator:proto to v32.5.2 ([#6736](https://github.com/yschimke/compose-ai-tools/issues/6736)) ([80efe63](https://github.com/yschimke/compose-ai-tools/commit/80efe63f08933c834cffd5bab335bd170c7d628c))
* **deps:** update dependency com.google.android.gms:play-services-basement to v18.12.1 ([#6726](https://github.com/yschimke/compose-ai-tools/issues/6726)) ([aa98100](https://github.com/yschimke/compose-ai-tools/commit/aa9810027161254ef7b5323679d38f4d08a5480e))
* **deps:** update dependency ee.schimke.composeai:compose-preview-contracts-bom to v3.47.0 ([#6698](https://github.com/yschimke/compose-ai-tools/issues/6698)) ([b438de1](https://github.com/yschimke/compose-ai-tools/commit/b438de14121296577c4fc77fa1a35f9efc2b2a39))
* **deps:** update dependency ee.schimke.composeai:rc-players-bom to v4 ([#6732](https://github.com/yschimke/compose-ai-tools/issues/6732)) ([a110c0a](https://github.com/yschimke/compose-ai-tools/commit/a110c0a3443bb0efcfe4ed8b394bb0676847872d))
* **deps:** update dependency org.gradle:gradle-tooling-api to v9.9.2 ([#6727](https://github.com/yschimke/compose-ai-tools/issues/6727)) ([7cc06f6](https://github.com/yschimke/compose-ai-tools/commit/7cc06f604c25d4791d542688a1fd4820363bae84))
* **deps:** update robolectric to v4.18.1 ([#6707](https://github.com/yschimke/compose-ai-tools/issues/6707)) ([9e34a8d](https://github.com/yschimke/compose-ai-tools/commit/9e34a8d802f3557852e6e109027a8b4519b26e2a))
* drop Intel Mac (macOS x86_64) support (breaking) ([#6777](https://github.com/yschimke/compose-ai-tools/issues/6777)) ([1e963a8](https://github.com/yschimke/compose-ai-tools/commit/1e963a87cda2b9e6ad6f1d1b6553abf95c2a5158))
* **gradle-plugin:** include buildSrc and included builds in sourceWatch.buildFiles ([#6718](https://github.com/yschimke/compose-ai-tools/issues/6718)) ([fd0e1f4](https://github.com/yschimke/compose-ai-tools/commit/fd0e1f4e46c69a8b1257abd986c4f3a55833ee6c))
* **simulator:** address [#6769](https://github.com/yschimke/compose-ai-tools/issues/6769) review findings for DWF sidecars, dwf-runtime offline mode, and host-natives watcher ([#6770](https://github.com/yschimke/compose-ai-tools/issues/6770)) ([f5a755e](https://github.com/yschimke/compose-ai-tools/commit/f5a755ef1093ee895c5f153e85036052882b4d01))
* **simulator:** address Codex review findings for GMS Auth ([#6750](https://github.com/yschimke/compose-ai-tools/issues/6750)) ([#6752](https://github.com/yschimke/compose-ai-tools/issues/6752)) ([44dc25f](https://github.com/yschimke/compose-ai-tools/commit/44dc25f2a3194b08dd779f94df464ae8d4bd2348))
* **simulator:** harden MediaStoreProvider selection/filenames and resolve CalendarContract.Instances ([#6755](https://github.com/yschimke/compose-ai-tools/issues/6755)) ([2b0f49b](https://github.com/yschimke/compose-ai-tools/commit/2b0f49bd03eceeeb3c7da31d4798d4be1fb17fc5))
* **simulator:** join calendar visibility into instances and split AND selection clauses quote-awarely ([#6756](https://github.com/yschimke/compose-ai-tools/issues/6756)) ([8fa4323](https://github.com/yschimke/compose-ai-tools/commit/8fa432340d3680aa284de7166e2cf7fd582c7f80))
* **simulator:** preserve Skiko native provisioning in ApkDwfCompilerMain ([#6763](https://github.com/yschimke/compose-ai-tools/issues/6763)) ([d302c6a](https://github.com/yschimke/compose-ai-tools/commit/d302c6add6da7ed66860cbc18ebf4e78276126da))
* **simulator:** resolve APK converter and instrumentation runner bugs ([#6745](https://github.com/yschimke/compose-ai-tools/issues/6745)) ([04267bb](https://github.com/yschimke/compose-ai-tools/commit/04267bba2956145b1693eb2559624881c8596152))
* **simulator:** retarget R8 super calls to indirect superinterface defaults ([#6758](https://github.com/yschimke/compose-ai-tools/issues/6758)) ([f0fc495](https://github.com/yschimke/compose-ai-tools/commit/f0fc495d669fc1fec4e4d70521d763edddd183b9))
* **simulator:** Rive host build on glibc 2.28, and its Compose API fails cleanly ([#6760](https://github.com/yschimke/compose-ai-tools/issues/6760)) ([d4a651b](https://github.com/yschimke/compose-ai-tools/commit/d4a651b8344f9569df97d1ab8c72cf32d08acc9d))

## [2.104.0](https://github.com/yschimke/compose-ai-tools/compare/v2.103.1...v2.104.0) (2026-11-24)


### Features

* run androidTest APKs in the simulator (prototype) ([#6700](https://github.com/yschimke/compose-ai-tools/issues/6700)) ([5bd2a7d](https://github.com/yschimke/compose-ai-tools/commit/5bd2a7dac4c2910d7b0d0a1436f3c00f728fe60b))
* simulatorDebugAndroidTest runs androidTest suites in the simulator from Gradle ([#6702](https://github.com/yschimke/compose-ai-tools/issues/6702)) ([460c325](https://github.com/yschimke/compose-ai-tools/commit/460c32512a8e072def077aa98aef9a0ce98e2f10))


### Bug Fixes

* **deps:** update dependency ee.schimke.composeai:compose-preview-daemon-bom to v3.29.1 ([#6697](https://github.com/yschimke/compose-ai-tools/issues/6697)) ([facc279](https://github.com/yschimke/compose-ai-tools/commit/facc27919004be7345d9ae09f9bc7f023b45ccc9))
* **discovery:** keep a container sticker's target when its name singles the container out ([#6701](https://github.com/yschimke/compose-ai-tools/issues/6701)) ([1fc9933](https://github.com/yschimke/compose-ai-tools/commit/1fc9933f8547f473e2231deaf32961ccb9aa8678))

## [2.103.1](https://github.com/yschimke/compose-ai-tools/compare/v2.103.0...v2.103.1) (2026-11-24)


### Bug Fixes

* **deps:** update dependency ee.schimke.composeai:compose-preview-contracts-bom to v3.46.0 ([#6686](https://github.com/yschimke/compose-ai-tools/issues/6686)) ([26a4f97](https://github.com/yschimke/compose-ai-tools/commit/26a4f97bfa86283812e2d1cf1fbc24da9f1c85ab))
* **deps:** update dependency ee.schimke.composeai:compose-preview-daemon-bom to v3.29.0 ([#6685](https://github.com/yschimke/compose-ai-tools/issues/6685)) ([62e9554](https://github.com/yschimke/compose-ai-tools/commit/62e9554cfc0b74455e0b5efff84dd112a48758b3))
* **deps:** update dependency ee.schimke.composeai:rc-players-bom to v3.11.0 ([#6682](https://github.com/yschimke/compose-ai-tools/issues/6682)) ([755c55a](https://github.com/yschimke/compose-ai-tools/commit/755c55a2f5aab244c42136d67727223158c8c8a2))
* **deps:** update dependency ee.schimke.composeai:rc-players-bom to v3.12.0 ([#6684](https://github.com/yschimke/compose-ai-tools/issues/6684)) ([0a2a2fa](https://github.com/yschimke/compose-ai-tools/commit/0a2a2fa1841618c04d1a78085924242779ec0131))
* **deps:** update dependency ee.schimke.composeai:rc-players-bom to v3.12.1 ([#6688](https://github.com/yschimke/compose-ai-tools/issues/6688)) ([aa0be89](https://github.com/yschimke/compose-ai-tools/commit/aa0be891454e2c8ba80b3eaaa9def1c3db33bbd7))
* **deps:** update metro to v1.6.0 ([#6690](https://github.com/yschimke/compose-ai-tools/issues/6690)) ([072d0a7](https://github.com/yschimke/compose-ai-tools/commit/072d0a7b05dd43a0824d059c69b549ea80c8a40b))

## [2.103.0](https://github.com/yschimke/compose-ai-tools/compare/v2.102.0...v2.103.0) (2026-11-21)


### Features

* add reusable compose-preview workflows and speed up apply ([#6677](https://github.com/yschimke/compose-ai-tools/issues/6677)) ([2f91b8e](https://github.com/yschimke/compose-ai-tools/commit/2f91b8e3b158d70919e9926ce46f26fd348c1319))


### Bug Fixes

* **deps:** update dependency com.github.luben:zstd-jni to v1.5.7-28 ([#6670](https://github.com/yschimke/compose-ai-tools/issues/6670)) ([11ec6b1](https://github.com/yschimke/compose-ai-tools/commit/11ec6b10ab3ae4eabb19aa9c5b873f4e1b7b7e39))
* **deps:** update dependency ee.schimke.composeai:compose-preview-contracts-bom to v3.45.0 ([#6671](https://github.com/yschimke/compose-ai-tools/issues/6671)) ([92d830c](https://github.com/yschimke/compose-ai-tools/commit/92d830c024caaaeb1f5884d9fd334d373495287f))
* **deps:** update dependency ee.schimke.composeai:compose-preview-daemon-bom to v3.28.2 ([#6676](https://github.com/yschimke/compose-ai-tools/issues/6676)) ([28f5c56](https://github.com/yschimke/compose-ai-tools/commit/28f5c565b27ac9b62f087ff69fc8c42c8d9899b1))
* **deps:** update dependency ee.schimke.composeai:rc-players-bom to v3.10.0 ([#6674](https://github.com/yschimke/compose-ai-tools/issues/6674)) ([625bbbb](https://github.com/yschimke/compose-ai-tools/commit/625bbbb49c11c81e8a2f4fe4ab18a7c89dd87df3))

## [2.102.0](https://github.com/yschimke/compose-ai-tools/compare/v2.101.1...v2.102.0) (2026-11-20)


### Features

* **simulator:** add WatchFaceFrameCostProfiler for per-frame draw, animation churn, and ambient OPR/burn-in profiling ([#6658](https://github.com/yschimke/compose-ai-tools/issues/6658)) ([ff1aea7](https://github.com/yschimke/compose-ai-tools/commit/ff1aea7c299103dc458481006e697921f6a6cf15))


### Bug Fixes

* **deps:** update dependency ee.schimke.composeai:compose-preview-daemon-bom to v3.28.1 ([#6664](https://github.com/yschimke/compose-ai-tools/issues/6664)) ([4c0e469](https://github.com/yschimke/compose-ai-tools/commit/4c0e469ecdf908baef616b957978f3af75e0c103))
* **deps:** update dependency ee.schimke.composeai:rc-players-bom to v3.9.0 ([#6662](https://github.com/yschimke/compose-ai-tools/issues/6662)) ([2f76f51](https://github.com/yschimke/compose-ai-tools/commit/2f76f51758a9fc50ca97afa02c2c403b418b9528))
* **dwf-remote-compose:** support the WFF v2 hour, minute and second digit sources ([#6655](https://github.com/yschimke/compose-ai-tools/issues/6655)) ([ee7bf76](https://github.com/yschimke/compose-ai-tools/commit/ee7bf768d01f1d313125ed5791ff747e5de5f644))
* **simulator:** harden CLI/ADB concurrency, host lifecycle, platform emulation, and Wear state ([#6663](https://github.com/yschimke/compose-ai-tools/issues/6663)) ([fa76179](https://github.com/yschimke/compose-ai-tools/commit/fa76179e632a3fa78799cdc5f13ad7c635529380))
* **simulator:** measure live-frame allocations on the main drawing thread ([#6660](https://github.com/yschimke/compose-ai-tools/issues/6660)) ([ca1b3ef](https://github.com/yschimke/compose-ai-tools/commit/ca1b3ef98272036447efc953893b07d1c62e60ea))

## [2.101.1](https://github.com/yschimke/compose-ai-tools/compare/v2.101.0...v2.101.1) (2026-11-19)


### Bug Fixes

* **deps:** update roborazzi to v1.79.0 ([#6653](https://github.com/yschimke/compose-ai-tools/issues/6653)) ([dccd003](https://github.com/yschimke/compose-ai-tools/commit/dccd003aada603bb3a46c9d6e18a7110006795bf))
* **render-host:** report the DWF APK daemon's exit status and stderr, and cap its heap ([#6656](https://github.com/yschimke/compose-ai-tools/issues/6656)) ([0320653](https://github.com/yschimke/compose-ai-tools/commit/03206538da0b5afb554b4e6634a5881cbcbd682a))

## [2.101.0](https://github.com/yschimke/compose-ai-tools/compare/v2.100.0...v2.101.0) (2026-11-19)


### Features

* **bundle:** carry each watch face's WFF source bundle and licence ([#6647](https://github.com/yschimke/compose-ai-tools/issues/6647)) ([abda973](https://github.com/yschimke/compose-ai-tools/commit/abda973f9557c220e348b90d8e2e45898543eb0a))

## [2.100.0](https://github.com/yschimke/compose-ai-tools/compare/v2.99.3...v2.100.0) (2026-11-18)


### Features

* **render-host:** export the DWF simulator launcher ([#6643](https://github.com/yschimke/compose-ai-tools/issues/6643)) ([aec3ae0](https://github.com/yschimke/compose-ai-tools/commit/aec3ae04b4b28d0a108fa2c6157896637db6f581))


### Bug Fixes

* **deps:** update dependency org.jetbrains.kotlinx:kotlinx-serialization-json to v1.13.0 ([#6645](https://github.com/yschimke/compose-ai-tools/issues/6645)) ([42b6b46](https://github.com/yschimke/compose-ai-tools/commit/42b6b4623c38f2e7b898062ad44757992986dcb3))

## [2.99.3](https://github.com/yschimke/compose-ai-tools/compare/v2.99.2...v2.99.3) (2026-11-18)


### Bug Fixes

* **dwf-apk:** bridge requests name their whole state and wait for their frame ([#6642](https://github.com/yschimke/compose-ai-tools/issues/6642)) ([e35b77f](https://github.com/yschimke/compose-ai-tools/commit/e35b77f5452b3fff9e76a976e99b3732461899de))
* **dwf-apk:** create runtime instances one at a time and keep the runtime's services bound ([#6641](https://github.com/yschimke/compose-ai-tools/issues/6641)) ([c2ee4e1](https://github.com/yschimke/compose-ai-tools/commit/c2ee4e1f061c0ff7f25ea0953407f7e9876a6488))
* **dwf-apk:** release an instance the runtime hands back after its client was released ([#6640](https://github.com/yschimke/compose-ai-tools/issues/6640)) ([e376c9b](https://github.com/yschimke/compose-ai-tools/commit/e376c9bbab99d198dec157da7a2fe6883df4ccae))
* **dwf-rc:** apply a requested watch-face flavor ([#6637](https://github.com/yschimke/compose-ai-tools/issues/6637)) ([f636397](https://github.com/yschimke/compose-ai-tools/commit/f636397b42039f44b38998135541746fb87d682e))

## [2.99.2](https://github.com/yschimke/compose-ai-tools/compare/v2.99.1...v2.99.2) (2026-11-18)


### Bug Fixes

* **dwf-apk:** wait for the wallpaper engine so a pushed face gets live frames ([#6635](https://github.com/yschimke/compose-ai-tools/issues/6635)) ([99fff5b](https://github.com/yschimke/compose-ai-tools/commit/99fff5bf81521ddd3b606ca0c47da6222a44e8a0))

## [2.99.1](https://github.com/yschimke/compose-ai-tools/compare/v2.99.0...v2.99.1) (2026-11-18)


### Bug Fixes

* make compiled watch faces playable in the browser CMP player ([#6632](https://github.com/yschimke/compose-ai-tools/issues/6632)) ([46d3703](https://github.com/yschimke/compose-ai-tools/commit/46d37037659ada50c588993d5f406606a7c9626e))

## [2.99.0](https://github.com/yschimke/compose-ai-tools/compare/v2.98.3...v2.99.0) (2026-11-18)


### Features

* WFF to Remote Compose group alpha layers, v4 Reference and real moon phase ([#6627](https://github.com/yschimke/compose-ai-tools/issues/6627)) ([5e57018](https://github.com/yschimke/compose-ai-tools/commit/5e57018b5591e530f11345ea4a6655ed5a27cd6d))


### Bug Fixes

* **dwf-apk:** release the live frame reader when attaching fails ([#6631](https://github.com/yschimke/compose-ai-tools/issues/6631)) ([af52a3c](https://github.com/yschimke/compose-ai-tools/commit/af52a3c874d265f7e74fb5602de1439482e88967))
* **dwf-apk:** take frames from the live engine draw so the date is the real (or pinned) one ([#6628](https://github.com/yschimke/compose-ai-tools/issues/6628)) ([8ed6c97](https://github.com/yschimke/compose-ai-tools/commit/8ed6c971c630d29fd9dcaa2242bf00fa31d8a2d3))

## [2.98.3](https://github.com/yschimke/compose-ai-tools/compare/v2.98.2...v2.98.3) (2026-11-18)


### Bug Fixes

* **dwf-apk:** ambient command no longer toggles; failed faces fail; wait for first frame ([#6623](https://github.com/yschimke/compose-ai-tools/issues/6623)) ([d4e9da7](https://github.com/yschimke/compose-ai-tools/commit/d4e9da74ac3ed903e65299a41176ca4def2af563))
* **dwf-remote-compose:** ambient variants no longer blank unrelated draws, report bad expressions ([#6624](https://github.com/yschimke/compose-ai-tools/issues/6624)) ([0472ba0](https://github.com/yschimke/compose-ai-tools/commit/0472ba02a26c0323dfe888d5f8f73191de9c41cd))

## [2.98.2](https://github.com/yschimke/compose-ai-tools/compare/v2.98.1...v2.98.2) (2026-11-18)


### Bug Fixes

* **dwf-apk:** draw the runtime's render-node layers onto software canvases ([#6620](https://github.com/yschimke/compose-ai-tools/issues/6620)) ([3eca852](https://github.com/yschimke/compose-ai-tools/commit/3eca8527d379a7c6a328586118f7321bd2057550))

## [2.98.1](https://github.com/yschimke/compose-ai-tools/compare/v2.98.0...v2.98.1) (2026-11-18)


### Bug Fixes

* **dwf-apk:** revert the explicit ambient/clock commands and first-frame wait ([#6617](https://github.com/yschimke/compose-ai-tools/issues/6617)) ([04587fa](https://github.com/yschimke/compose-ai-tools/commit/04587fa920f449ce2a0aa46dcc0eb80bd8bfa458))

## [2.98.0](https://github.com/yschimke/compose-ai-tools/compare/v2.97.0...v2.98.0) (2026-11-17)


### Features

* publish the WFF to Remote Compose translator as dwf-remote-compose ([#6614](https://github.com/yschimke/compose-ai-tools/issues/6614)) ([e14120b](https://github.com/yschimke/compose-ai-tools/commit/e14120bd3005292c3781c5fc1d1b481ec3851b4b))


### Bug Fixes

* **deps:** update dependency de.femtopedia.dex2jar:dex-tools to v2.4.39 ([#6610](https://github.com/yschimke/compose-ai-tools/issues/6610)) ([147c81d](https://github.com/yschimke/compose-ai-tools/commit/147c81d88402e3fc1d6638b0cba1954f3205f4fb))
* **dwf-apk:** set ambient and clock explicitly and wait for the face's first frame ([#6615](https://github.com/yschimke/compose-ai-tools/issues/6615)) ([970e5a2](https://github.com/yschimke/compose-ai-tools/commit/970e5a2685776f68d0f46ef7849f649ae6a69726))

## [2.97.0](https://github.com/yschimke/compose-ai-tools/compare/v2.96.0...v2.97.0) (2026-11-17)


### Features

* **render-host:** render a local module's watch faces in the DWF daemon from source ([#6607](https://github.com/yschimke/compose-ai-tools/issues/6607)) ([6c3df26](https://github.com/yschimke/compose-ai-tools/commit/6c3df26faf12b7ffbf4bbb778ca31fcfd6537dbf))


### Bug Fixes

* **dwf:** draw a watch face's own fonts instead of the system face ([#6608](https://github.com/yschimke/compose-ai-tools/issues/6608)) ([ddb243c](https://github.com/yschimke/compose-ai-tools/commit/ddb243c06c74d318d87bace98dfd2a370aa4dba0))
* **dwf:** report DWF render failures as RenderFailedParams.error ([#6606](https://github.com/yschimke/compose-ai-tools/issues/6606)) ([7281e06](https://github.com/yschimke/compose-ai-tools/commit/7281e0623d82ecc762eeec309e9262def750beac))

## [2.96.0](https://github.com/yschimke/compose-ai-tools/compare/v2.95.3...v2.96.0) (2026-11-17)


### Features

* **simulator:** host interactive watch faces and Wear platform services ([#6600](https://github.com/yschimke/compose-ai-tools/issues/6600)) ([cf18236](https://github.com/yschimke/compose-ai-tools/commit/cf18236d060653ccacf20bf4e0cb22f5bd796e99))


### Bug Fixes

* **deps:** update dependency org.gradle:gradle-tooling-api to v9.9.1 ([#6602](https://github.com/yschimke/compose-ai-tools/issues/6602)) ([83c3501](https://github.com/yschimke/compose-ai-tools/commit/83c3501868874d3ab5f69566baddfa295e02f5fd))
* **dwf-apk:** fail the render instead of serving the simulator's built-in face ([#6604](https://github.com/yschimke/compose-ai-tools/issues/6604)) ([feb40c0](https://github.com/yschimke/compose-ai-tools/commit/feb40c0a7277fd2cbac85cff50d612a77dd7621f))
* **dwf:** serve default monochromatic bullseye through the URL image loader ([#6599](https://github.com/yschimke/compose-ai-tools/issues/6599)) ([a7cd1f2](https://github.com/yschimke/compose-ai-tools/commit/a7cd1f239ef9cf6bbd805a3dce20b72009c5cd61))
* **install:** wait for the plugin version the CLI uses, not the release's ([#6603](https://github.com/yschimke/compose-ai-tools/issues/6603)) ([41776b5](https://github.com/yschimke/compose-ai-tools/commit/41776b5bb5771feecee396aee1c2dc6e9cc69ded))

## [2.95.3](https://github.com/yschimke/compose-ai-tools/compare/v2.95.2...v2.95.3) (2026-11-17)


### Bug Fixes

* **render-host:** add java.io and jdk.internal.access add-opens for DWF APK simulator ([#6595](https://github.com/yschimke/compose-ai-tools/issues/6595)) ([85998e6](https://github.com/yschimke/compose-ai-tools/commit/85998e6c2be8981fe2141dad04d96fefbcadfbbc))
* **simulator:** shadow DisplayOffloadManager and DisplayControlLock stubs ([#6597](https://github.com/yschimke/compose-ai-tools/issues/6597)) ([2a8e8a1](https://github.com/yschimke/compose-ai-tools/commit/2a8e8a1c16eddaa7f842f9677ef092a645470ca0))

## [2.95.2](https://github.com/yschimke/compose-ai-tools/compare/v2.95.1...v2.95.2) (2026-11-16)


### Bug Fixes

* **deps:** update dependency ee.schimke.composeai:rc-players-bom to v3.8.0 ([#6590](https://github.com/yschimke/compose-ai-tools/issues/6590)) ([1e4f689](https://github.com/yschimke/compose-ai-tools/commit/1e4f689aa3095a3d46011594aeab139398216e25))
* **dwf:** render default monochromatic bullseye icon for system provider complications ([#6592](https://github.com/yschimke/compose-ai-tools/issues/6592)) ([1d3b098](https://github.com/yschimke/compose-ai-tools/commit/1d3b098e414ddc0a030691f65512ab14a60099af))
* **simulator:** default weatherLastUpdated to empty so icuText formats clock time ([#6587](https://github.com/yschimke/compose-ai-tools/issues/6587)) ([181d048](https://github.com/yschimke/compose-ai-tools/commit/181d048e3922fdb1dbb2bff07df384ff672f1ded))
* **simulator:** map WFF DefaultProviderPolicy slot order to runtime wire slot IDs ([#6591](https://github.com/yschimke/compose-ai-tools/issues/6591)) ([4ad967e](https://github.com/yschimke/compose-ai-tools/commit/4ad967e44947bf68e4f92b1f5248f7f6026cf4c2))

## [2.95.1](https://github.com/yschimke/compose-ai-tools/compare/v2.95.0...v2.95.1) (2026-11-16)


### Bug Fixes

* **dwf-apk:** include android daemon jars in ApkClassConverter and align multi-module split paths ([#6581](https://github.com/yschimke/compose-ai-tools/issues/6581)) ([f95821d](https://github.com/yschimke/compose-ai-tools/commit/f95821db71e46d07e81a1156d36e2558cf463e95))
* **dwf:** apply ambient dim scrim matching Wear OS DWF runtime ([#6586](https://github.com/yschimke/compose-ai-tools/issues/6586)) ([c2ca4a0](https://github.com/yschimke/compose-ai-tools/commit/c2ca4a0f659f2526826936e9d455ac5e68ff7ac0))
* **dwf:** center custom-font and tabular-digit text by advance width and font metrics ([#6580](https://github.com/yschimke/compose-ai-tools/issues/6580)) ([4998722](https://github.com/yschimke/compose-ai-tools/commit/499872261c8b908f037c8b9be846f6a0b717b607))
* **dwf:** clip ComplicationSlot BoundingRoundBox with cornerRadius ([#6584](https://github.com/yschimke/compose-ai-tools/issues/6584)) ([61d72d7](https://github.com/yschimke/compose-ai-tools/commit/61d72d733a2c371d757a634e8fd30cd3a5ef396f))
* **dwf:** default TimeText align to CENTER ([#6583](https://github.com/yschimke/compose-ai-tools/issues/6583)) ([99822bd](https://github.com/yschimke/compose-ai-tools/commit/99822bd4afd56766af1ac7a138fba26ab68370e5))

## [2.95.0](https://github.com/yschimke/compose-ai-tools/compare/v2.94.1...v2.95.0) (2026-11-16)


### Features

* **cli:** split the simulator out into an android-simulator command ([#6574](https://github.com/yschimke/compose-ai-tools/issues/6574)) ([e186aa1](https://github.com/yschimke/compose-ai-tools/commit/e186aa156ad6fd5ef04488fdd7fb08180cbf8cc7))
* **dwf:** support real-world complication defaults, editor highlights, and clock modes ([#6573](https://github.com/yschimke/compose-ai-tools/issues/6573)) ([fe2f761](https://github.com/yschimke/compose-ai-tools/commit/fe2f761e633e8f49821d3e8b5fcf135c0a1358d6))


### Bug Fixes

* **deps:** update dependency ee.schimke.composeai:rc-players-bom to v3.6.1 ([#6572](https://github.com/yschimke/compose-ai-tools/issues/6572)) ([72bc008](https://github.com/yschimke/compose-ai-tools/commit/72bc008266a47f87c91b060211c01e380067846e))
* **deps:** update dependency ee.schimke.composeai:rc-players-bom to v3.7.0 ([#6575](https://github.com/yschimke/compose-ai-tools/issues/6575)) ([f1810d4](https://github.com/yschimke/compose-ai-tools/commit/f1810d400e63b032e5c15bbc0a73aa2bd2222713))
* **dwf:** honor watch_face_shapes.xml when ordering APK watch faces ([#6569](https://github.com/yschimke/compose-ai-tools/issues/6569)) ([89e7def](https://github.com/yschimke/compose-ai-tools/commit/89e7defba5cc2f2ce34da056c8f47bfaca00bc1d))

## [2.94.1](https://github.com/yschimke/compose-ai-tools/compare/v2.94.0...v2.94.1) (2026-11-16)


### Bug Fixes

* **deps:** update dependency com.github.luben:zstd-jni to v1.5.7-26 ([#6564](https://github.com/yschimke/compose-ai-tools/issues/6564)) ([502ab22](https://github.com/yschimke/compose-ai-tools/commit/502ab2243146fab1fa21364ee49968715435ff55))
* **deps:** update dependency ee.schimke.composeai:compose-preview-daemon-bom to v3.28.0 ([#6558](https://github.com/yschimke/compose-ai-tools/issues/6558)) ([4da7d29](https://github.com/yschimke/compose-ai-tools/commit/4da7d291557143acd2cb51ee3e0eefa2e98999ad))
* **deps:** update rc-players ([#6565](https://github.com/yschimke/compose-ai-tools/issues/6565)) ([dd35c65](https://github.com/yschimke/compose-ai-tools/commit/dd35c65c207ccd3bfc492e9b106f74bee4e73985))
* **dwf:** clip ComplicationSlot to its bounding shape ([#6567](https://github.com/yschimke/compose-ai-tools/issues/6567)) ([0ff45c6](https://github.com/yschimke/compose-ai-tools/commit/0ff45c648429583047348ae1addd9e38f567ae28))
* fix DWF ColorConfiguration tinting and NamedVariable registration ([#6563](https://github.com/yschimke/compose-ai-tools/issues/6563)) ([370c920](https://github.com/yschimke/compose-ai-tools/commit/370c920be6f6c6170801d3e84881364ac9791ed7))
* **gradle-plugin:** floor kotlinx-coroutines to 1.11.0 on Android render graph ([#6566](https://github.com/yschimke/compose-ai-tools/issues/6566)) ([82cb599](https://github.com/yschimke/compose-ai-tools/commit/82cb59956d0a77e5f2b70b3b43fb2ddc76b1a9d4))
* **watchface:** clear stale slots before flavor config and refresh flavor complications ([#6559](https://github.com/yschimke/compose-ai-tools/issues/6559)) ([97e3cde](https://github.com/yschimke/compose-ai-tools/commit/97e3cde2a410bff1bf48d2598c64f070ee7951d7))

## [2.94.0](https://github.com/yschimke/compose-ai-tools/compare/v2.93.0...v2.94.0) (2026-11-15)


### Features

* default watch-face previews to dwf-apk and support URL images ([#6554](https://github.com/yschimke/compose-ai-tools/issues/6554)) ([1d164a1](https://github.com/yschimke/compose-ai-tools/commit/1d164a1e641e4f818c9473ca7719bc25d8c9b99b))


### Bug Fixes

* **watchface:** support flavor config on APK host and reset complication colors ([#6557](https://github.com/yschimke/compose-ai-tools/issues/6557)) ([36a21e6](https://github.com/yschimke/compose-ai-tools/commit/36a21e6b9f9d2ffcb38f832abdf71bb156a551e3))

## [2.93.0](https://github.com/yschimke/compose-ai-tools/compare/v2.92.0...v2.93.0) (2026-11-15)


### Features

* **render-host:** back dwf-apk renderer with :simulator-host daemon bridge ([#6553](https://github.com/yschimke/compose-ai-tools/issues/6553)) ([471630f](https://github.com/yschimke/compose-ai-tools/commit/471630f6cd2c1529248afdf19f4be95d556fdb40))


### Bug Fixes

* **deps:** update dependency ee.schimke.composeai:rc-players-bom to v3.3.1 ([#6548](https://github.com/yschimke/compose-ai-tools/issues/6548)) ([89265db](https://github.com/yschimke/compose-ai-tools/commit/89265db8a55fe52e54cdff4f195562a100d3bc5f))
* **deps:** update dependency ee.schimke.composeai:rc-players-bom to v3.5.1 ([#6550](https://github.com/yschimke/compose-ai-tools/issues/6550)) ([16f4ee7](https://github.com/yschimke/compose-ai-tools/commit/16f4ee7e5c1eba6feaa13adbeeb366ea6aabf7e2))
* **deps:** update dependency ee.schimke.composeai:rc-players-bom to v3.5.2 ([#6551](https://github.com/yschimke/compose-ai-tools/issues/6551)) ([5b0b789](https://github.com/yschimke/compose-ai-tools/commit/5b0b78963fdb82b1e667f94cffefd87539cd873c))
* **deps:** update roborazzi to v1.78.0 ([#6552](https://github.com/yschimke/compose-ai-tools/issues/6552)) ([8969a66](https://github.com/yschimke/compose-ai-tools/commit/8969a66e8097b6a5743a045cc3169bd819e55c91))

## [2.92.0](https://github.com/yschimke/compose-ai-tools/compare/v2.91.0...v2.92.0) (2026-11-14)


### Features

* add DWF watch face preview daemon and dynamic complication overrides ([#6542](https://github.com/yschimke/compose-ai-tools/issues/6542)) ([487ddd1](https://github.com/yschimke/compose-ai-tools/commit/487ddd1b6cc500dbd7c4e5ba7dc8e56d1f5e5c25))
* **simulator:** support Wear watch face, Watch Face Push and complication scenarios ([#6544](https://github.com/yschimke/compose-ai-tools/issues/6544)) ([016ece9](https://github.com/yschimke/compose-ai-tools/commit/016ece98196ff610e89a40a14866c01b3f0a3315))
* support DWF watch face bundles and renderer-neutral serve overrides ([#6545](https://github.com/yschimke/compose-ai-tools/issues/6545)) ([94fc8f6](https://github.com/yschimke/compose-ai-tools/commit/94fc8f6de3c387bf34e1dbae5bdf9c65ba3d212e))


### Bug Fixes

* **deps:** update dependency ee.schimke.composeai:rc-players-bom to v3.1.3 ([#6538](https://github.com/yschimke/compose-ai-tools/issues/6538)) ([f35a086](https://github.com/yschimke/compose-ai-tools/commit/f35a08696ac994bdabee30c2b407a95ddf6ee1d3))
* **deps:** update dependency ee.schimke.composeai:rc-players-bom to v3.2.0 ([#6541](https://github.com/yschimke/compose-ai-tools/issues/6541)) ([710fe9f](https://github.com/yschimke/compose-ai-tools/commit/710fe9f3cb6579db9f80bdf6322166217cbc9748))
* translate portable overrides in static DWF fallback and keep unbridged APK lane unavailable ([#6546](https://github.com/yschimke/compose-ai-tools/issues/6546)) ([bb414aa](https://github.com/yschimke/compose-ai-tools/commit/bb414aa620289c2638e8b32b94385a9b66438998))

## [2.91.0](https://github.com/yschimke/compose-ai-tools/compare/v2.90.1...v2.91.0) (2026-11-13)


### Features

* **cli:** report modules whose edits cannot compile in process ([#6527](https://github.com/yschimke/compose-ai-tools/issues/6527)) ([b723f08](https://github.com/yschimke/compose-ai-tools/commit/b723f0831473ad4922ed03572e0c7622bf8a785d))
* **dwf:** support Declarative Watch Face previews, fake complications, and simulator launch ([#6520](https://github.com/yschimke/compose-ai-tools/issues/6520)) ([5a45c8b](https://github.com/yschimke/compose-ai-tools/commit/5a45c8b973fd82e768f40d7bebc0aa33cce7dd0e))
* **simulator:** launch Watch Face Format APKs with cached DWF runtime ([#6531](https://github.com/yschimke/compose-ai-tools/issues/6531)) ([6961d3e](https://github.com/yschimke/compose-ai-tools/commit/6961d3e842e61abb689400facea7bfd0bb6d880b))


### Bug Fixes

* **deps:** update dependency ee.schimke.composeai:rc-players-bom to v3.1.1 ([#6529](https://github.com/yschimke/compose-ai-tools/issues/6529)) ([366daa4](https://github.com/yschimke/compose-ai-tools/commit/366daa4c4856fa627f03b9178e9bbc913bf12e61))
* **deps:** update dependency ee.schimke.composeai:rc-players-bom to v3.1.2 ([#6532](https://github.com/yschimke/compose-ai-tools/issues/6532)) ([848adcf](https://github.com/yschimke/compose-ai-tools/commit/848adcfb8902a6cd55e47eedc434d278e09d213f))
* **plugin:** let Kotlin/JVM modules compile in process ([#6528](https://github.com/yschimke/compose-ai-tools/issues/6528)) ([309c7bc](https://github.com/yschimke/compose-ai-tools/commit/309c7bc3a6a2d9e9bbf88378f6764347b0581fbc))

## [2.90.1](https://github.com/yschimke/compose-ai-tools/compare/v2.90.0...v2.90.1) (2026-11-12)


### Bug Fixes

* **deps:** update compose-preview-daemon to 3.27.7, and gate the warm edit loop ([#6521](https://github.com/yschimke/compose-ai-tools/issues/6521)) ([6c77421](https://github.com/yschimke/compose-ai-tools/commit/6c77421e48a41c9a667a0c7d06a979ecd990d8fd))
* **deps:** update dependency ee.schimke.composeai:compose-preview-daemon-bom to v3.27.6 ([#6518](https://github.com/yschimke/compose-ai-tools/issues/6518)) ([ae50e01](https://github.com/yschimke/compose-ai-tools/commit/ae50e01d77378fbdb040959ecdae64be8c388f07))
* **deps:** update dependency ee.schimke.composeai:rc-players-bom to v3 ([#6513](https://github.com/yschimke/compose-ai-tools/issues/6513)) ([730720f](https://github.com/yschimke/compose-ai-tools/commit/730720f8a1216f5e3db126b4d82819cfc55ba3fd))
* **deps:** update dependency ee.schimke.composeai:rc-players-bom to v3.1.0 ([#6519](https://github.com/yschimke/compose-ai-tools/issues/6519)) ([96ff32a](https://github.com/yschimke/compose-ai-tools/commit/96ff32acbc2e34b1ac8c47e7bdadcee7d7bcd1b9))

## [2.90.0](https://github.com/yschimke/compose-ai-tools/compare/v2.89.0...v2.90.0) (2026-11-11)


### Features

* **cli:** render-cases draws Remote Compose documents with their data on the Android lane ([#6511](https://github.com/yschimke/compose-ai-tools/issues/6511)) ([21cfe87](https://github.com/yschimke/compose-ai-tools/commit/21cfe876a220238046549855665930a8d3dfcdc9))


### Bug Fixes

* **action:** warn instead of failing when the fallback fonts can't be installed ([#6512](https://github.com/yschimke/compose-ai-tools/issues/6512)) ([637d02d](https://github.com/yschimke/compose-ai-tools/commit/637d02d0f2f3e5719da6594f5f339691b9cc2928))
* **deps:** update compose-preview-daemon to 3.27.5 ([#6514](https://github.com/yschimke/compose-ai-tools/issues/6514)) ([ed98409](https://github.com/yschimke/compose-ai-tools/commit/ed9840930569bd7fdd50e542ac7a7c53ab953d87))
* **deps:** update dependency ee.schimke.composeai:compose-preview-contracts-bom to v3.42.0 ([#6499](https://github.com/yschimke/compose-ai-tools/issues/6499)) ([2a398d6](https://github.com/yschimke/compose-ai-tools/commit/2a398d671affc34840afc88ca5084c602b22bf56))
* **deps:** update dependency ee.schimke.composeai:compose-preview-daemon-bom to v3.27.3 ([#6495](https://github.com/yschimke/compose-ai-tools/issues/6495)) ([4ae1795](https://github.com/yschimke/compose-ai-tools/commit/4ae1795cca7e5c1e67a344575822349c97023b8e))
* **deps:** update dependency ee.schimke.composeai:compose-preview-daemon-bom to v3.27.4 ([#6505](https://github.com/yschimke/compose-ai-tools/issues/6505)) ([cf1b7e0](https://github.com/yschimke/compose-ai-tools/commit/cf1b7e0a201076a8762ce2b17dc2fbfed4fddc9f))
* **deps:** update dependency ee.schimke.composeai:rc-players-bom to v2.28.0 ([#6498](https://github.com/yschimke/compose-ai-tools/issues/6498)) ([227285a](https://github.com/yschimke/compose-ai-tools/commit/227285a4e5507bbb9a5ccb202c8df5ba95aa4caa))
* **deps:** update dependency ee.schimke.composeai:rc-players-bom to v2.29.0 ([#6500](https://github.com/yschimke/compose-ai-tools/issues/6500)) ([85b7707](https://github.com/yschimke/compose-ai-tools/commit/85b77073b3c4eebd12ae08bc48eb9724126203c1))
* **deps:** update dependency ee.schimke.composeai:rc-players-bom to v2.31.0 ([#6502](https://github.com/yschimke/compose-ai-tools/issues/6502)) ([dfe2d09](https://github.com/yschimke/compose-ai-tools/commit/dfe2d09eda246dbc6c3355699e8e55c37eb13f24))
* **deps:** update dependency ee.schimke.composeai:rc-players-bom to v2.32.0 ([#6507](https://github.com/yschimke/compose-ai-tools/issues/6507)) ([7f8cc68](https://github.com/yschimke/compose-ai-tools/commit/7f8cc6834c54d90563eb858543587720353ce269))
* **deps:** update dependency ee.schimke.composeai:rc-players-bom to v2.32.1 ([#6508](https://github.com/yschimke/compose-ai-tools/issues/6508)) ([490a8b0](https://github.com/yschimke/compose-ai-tools/commit/490a8b035e51724e83853bb039a48655bd299049))
* **deps:** update dependency ee.schimke.composeai:rc-players-bom to v2.33.0 ([#6510](https://github.com/yschimke/compose-ai-tools/issues/6510)) ([1b69cd1](https://github.com/yschimke/compose-ai-tools/commit/1b69cd17c5c3703d4f1e8c5bffd5f462d03e8426))
* **discovery:** default @ScrollingPreview reduceMotion to false ([#6504](https://github.com/yschimke/compose-ai-tools/issues/6504)) ([31848e7](https://github.com/yschimke/compose-ai-tools/commit/31848e7fcf294b8918846067dc343d5032aef40b))

## [2.89.0](https://github.com/yschimke/compose-ai-tools/compare/v2.88.0...v2.89.0) (2026-11-07)


### Features

* let consumers exclude activities from activity previews ([#6494](https://github.com/yschimke/compose-ai-tools/issues/6494)) ([0b70bd4](https://github.com/yschimke/compose-ai-tools/commit/0b70bd4fa5f71c88ff8e0e23e4274817a88a9058))


### Bug Fixes

* **deps:** update dependency ee.schimke.composeai:compose-preview-contracts-bom to v3.41.0 ([#6489](https://github.com/yschimke/compose-ai-tools/issues/6489)) ([aa5c29e](https://github.com/yschimke/compose-ai-tools/commit/aa5c29e01359e75429453a23c6cb723639936659))

## [2.88.0](https://github.com/yschimke/compose-ai-tools/compare/v2.87.0...v2.88.0) (2026-11-07)


### Features

* publish a catalog's new-design device ([#6485](https://github.com/yschimke/compose-ai-tools/issues/6485)) ([b67e46b](https://github.com/yschimke/compose-ai-tools/commit/b67e46bb51daea8aeda66aee58c80263de7616e2))


### Bug Fixes

* **ci:** bootstrap depot_tools in build-angle.sh and tune renovate rules ([#6464](https://github.com/yschimke/compose-ai-tools/issues/6464)) ([39e3069](https://github.com/yschimke/compose-ai-tools/commit/39e3069a007174af990f8d7152d45816c6faf2c6))
* **ci:** install MetalToolchain in build-angle.sh when missing ([#6481](https://github.com/yschimke/compose-ai-tools/issues/6481)) ([a2f3475](https://github.com/yschimke/compose-ai-tools/commit/a2f347592cf4be740e3c61c7d95d8cecefef2d06))
* **deps:** update dependency androidx.compose.material3:material3 to v1.5.0-rc01 ([#6469](https://github.com/yschimke/compose-ai-tools/issues/6469)) ([847f4a2](https://github.com/yschimke/compose-ai-tools/commit/847f4a28975096ce4757a3c5c313fd853586454d))
* **deps:** update dependency com.android.tools.emulator:proto to v32.5.1 ([#6471](https://github.com/yschimke/compose-ai-tools/issues/6471)) ([ef9a8c8](https://github.com/yschimke/compose-ai-tools/commit/ef9a8c8fe990802e6da7c1f5610c7e820cf72bba))
* **deps:** update dependency ee.schimke.composeai:rc-players-bom to v2.26.0 ([#6484](https://github.com/yschimke/compose-ai-tools/issues/6484)) ([a688f48](https://github.com/yschimke/compose-ai-tools/commit/a688f480814136c283976ae052521739c404c52c))
* **deps:** update dependency ee.schimke.composeai:rc-players-bom to v2.27.0 ([#6486](https://github.com/yschimke/compose-ai-tools/issues/6486)) ([c77a08d](https://github.com/yschimke/compose-ai-tools/commit/c77a08d6539188ba2ef26647352f35fabd33dcf9))
* **deps:** update dependency io.github.classgraph:classgraph to v5.0.2 ([#6472](https://github.com/yschimke/compose-ai-tools/issues/6472)) ([f514c4b](https://github.com/yschimke/compose-ai-tools/commit/f514c4b46e5bb1707de95dc441434c165306ba1e))
* **deps:** update dependency org.checkerframework:checker-qual to v4.4.0 ([#6477](https://github.com/yschimke/compose-ai-tools/issues/6477)) ([cf9ef3d](https://github.com/yschimke/compose-ai-tools/commit/cf9ef3dc1fb959535543ab0024cdc98f771360f7))
* **deps:** update dependency org.conscrypt:conscrypt-android to v2.9.0 ([#6478](https://github.com/yschimke/compose-ai-tools/issues/6478)) ([90d2944](https://github.com/yschimke/compose-ai-tools/commit/90d2944a3d49bf4d8d4885c138c86df0b74d22a1))
* **deps:** update dependency org.gradle:gradle-tooling-api to v9.9.0 ([#6479](https://github.com/yschimke/compose-ai-tools/issues/6479)) ([d3a3144](https://github.com/yschimke/compose-ai-tools/commit/d3a3144292dd0fb29ccb4df4154211275e892a01))
* **deps:** update dependency org.jetbrains.skiko:skiko-awt to v0.156.1 ([#6473](https://github.com/yschimke/compose-ai-tools/issues/6473)) ([cd5817e](https://github.com/yschimke/compose-ai-tools/commit/cd5817e56a9e33c45df5753d1cb528951c6a2162))
* **deps:** update dependency org.jmdns:jmdns to v3.6.5 ([#6474](https://github.com/yschimke/compose-ai-tools/issues/6474)) ([9bfbeea](https://github.com/yschimke/compose-ai-tools/commit/9bfbeea3f6208fcc02c38ec3b3fc039beecd6b79))
* **deps:** update dependency org.robolectric:android-all to v17-robolectric-16653203 ([#6475](https://github.com/yschimke/compose-ai-tools/issues/6475)) ([2be8af2](https://github.com/yschimke/compose-ai-tools/commit/2be8af28aa126ded1065a550328e51960421d329))
* **deps:** update ktfmt to v0.28.0 ([#6480](https://github.com/yschimke/compose-ai-tools/issues/6480)) ([48df4b1](https://github.com/yschimke/compose-ai-tools/commit/48df4b1d26eaccd78fefe1a8e3a97ed397443ccb))
* **deps:** update metro to v1.5.2 ([#6476](https://github.com/yschimke/compose-ai-tools/issues/6476)) ([eeefe2f](https://github.com/yschimke/compose-ai-tools/commit/eeefe2f3b7f76cf6c44ef1a9be10a29fc4e92505))

## [2.87.0](https://github.com/yschimke/compose-ai-tools/compare/v2.86.0...v2.87.0) (2026-11-06)


### Features

* **design-artifacts:** add an allow-lost-font-families input ([#6462](https://github.com/yschimke/compose-ai-tools/issues/6462)) ([1f09e1f](https://github.com/yschimke/compose-ai-tools/commit/1f09e1f2ed69c970e10cce46157f7bac8fefb2d9))


### Bug Fixes

* **deps:** update dependency com.android.tools.screenshot:screenshot-validation-api to v0.0.1-alpha17 ([#6458](https://github.com/yschimke/compose-ai-tools/issues/6458)) ([c04a2cf](https://github.com/yschimke/compose-ai-tools/commit/c04a2cf7d5c66d7a37244e04f766fea90fed832f))
* **deps:** update dependency ee.schimke.composeai:rc-players-bom to v2.24.0 ([#6459](https://github.com/yschimke/compose-ai-tools/issues/6459)) ([14e917e](https://github.com/yschimke/compose-ai-tools/commit/14e917e49b5433b51a1dcccc21ab9cbc824bccd2))
* **deps:** update dependency ee.schimke.composeai:rc-players-bom to v2.25.0 ([#6463](https://github.com/yschimke/compose-ai-tools/issues/6463)) ([9d27563](https://github.com/yschimke/compose-ai-tools/commit/9d27563c029a6b435287531718991b2727d84731))

## [2.86.0](https://github.com/yschimke/compose-ai-tools/compare/v2.85.0...v2.86.0) (2026-11-05)


### Features

* build filament-jni for macOS on ANGLE ([#6448](https://github.com/yschimke/compose-ai-tools/issues/6448)) ([998e8ac](https://github.com/yschimke/compose-ai-tools/commit/998e8acef59983c7c501df24febb0bb7c18bc020))


### Bug Fixes

* **deps:** update dependency com.android.tools.build:gradle to v9.5.0 ([#6440](https://github.com/yschimke/compose-ai-tools/issues/6440)) ([f44b63f](https://github.com/yschimke/compose-ai-tools/commit/f44b63fd33c4a257bc7bb113114c1aa916f5021f))
* **deps:** update dependency ee.schimke.composeai:rc-players-bom to v2.23.0 ([#6455](https://github.com/yschimke/compose-ai-tools/issues/6455)) ([b641732](https://github.com/yschimke/compose-ai-tools/commit/b641732239a4bf5bea179859886d829a2056aa7d))
* **deps:** update ktor to v3.6.1 ([#6453](https://github.com/yschimke/compose-ai-tools/issues/6453)) ([5e7f2ec](https://github.com/yschimke/compose-ai-tools/commit/5e7f2ec1bf51a63d9614219474ed6f8ffd4074fa))
* **deps:** update metro to v1.5.1 ([#6454](https://github.com/yschimke/compose-ai-tools/issues/6454)) ([2c625f6](https://github.com/yschimke/compose-ai-tools/commit/2c625f694cd554592579fb44fcbbcfde9a791de4))
* refetch the host-natives index after an hour, not a day ([#6445](https://github.com/yschimke/compose-ai-tools/issues/6445)) ([3891669](https://github.com/yschimke/compose-ai-tools/commit/3891669527f76fc85d023c6d01d35dad152b076d))

## [2.85.0](https://github.com/yschimke/compose-ai-tools/compare/v2.84.0...v2.85.0) (2026-11-04)


### Features

* add a host-natives recipe for Filament's filament-jni ([#6434](https://github.com/yschimke/compose-ai-tools/issues/6434)) ([05db9bd](https://github.com/yschimke/compose-ai-tools/commit/05db9bd86eb242f969717001e13f1cee88af3a33))
* give a SurfaceView a surface in the simulator ([#6429](https://github.com/yschimke/compose-ai-tools/issues/6429)) ([27967aa](https://github.com/yschimke/compose-ai-tools/commit/27967aa8a9858abd2990b2fe4e0832d950b24a86))
* load host builds of APK native libraries in compose-preview launch from a run-time index ([#6412](https://github.com/yschimke/compose-ai-tools/issues/6412)) ([29d191b](https://github.com/yschimke/compose-ai-tools/commit/29d191b0fa211f693fc97ff044db787c66ebc80f))
* serve zstd-jni, JNA, Conscrypt and libsignal host libraries, matched by build ID ([#6415](https://github.com/yschimke/compose-ai-tools/issues/6415)) ([70221c6](https://github.com/yschimke/compose-ai-tools/commit/70221c6373577d6564eed5d976d2651cf0094b20))


### Bug Fixes

* composite SurfaceView frames through the view's full transform ([#6430](https://github.com/yschimke/compose-ai-tools/issues/6430)) ([ad8faa6](https://github.com/yschimke/compose-ai-tools/commit/ad8faa69ee0caf1e2c70c80357fac5d81d5f0e6a))
* **deps:** update dependency androidx.sqlite:sqlite-bundled to v2.7.1 ([#6423](https://github.com/yschimke/compose-ai-tools/issues/6423)) ([9aa9e70](https://github.com/yschimke/compose-ai-tools/commit/9aa9e704b32f8afea6b14c64b2196dde1fed5e26))
* **deps:** update dependency androidx.test:monitor to v1.8.0 ([#6408](https://github.com/yschimke/compose-ai-tools/issues/6408)) ([05a2000](https://github.com/yschimke/compose-ai-tools/commit/05a20003bddf1cce00214e6107c6b1f37e32e632))
* **deps:** update dependency com.github.luben:zstd-jni to v1.5.7-25 ([#6432](https://github.com/yschimke/compose-ai-tools/issues/6432)) ([5c8f573](https://github.com/yschimke/compose-ai-tools/commit/5c8f573212967a8403496eae14bba7178be26fed))
* **deps:** update dependency io.modelcontextprotocol:kotlin-sdk-server to v0.16.0 ([#6413](https://github.com/yschimke/compose-ai-tools/issues/6413)) ([f2d0ce8](https://github.com/yschimke/compose-ai-tools/commit/f2d0ce8e54bddf9b7483e7cf6928f7debe0f5d3f))
* **deps:** update dependency net.java.dev.jna:jna to v5.19.1 ([#6424](https://github.com/yschimke/compose-ai-tools/issues/6424)) ([2f15074](https://github.com/yschimke/compose-ai-tools/commit/2f150740797849a630edbd7f84c159c978eda33c))
* **deps:** update dependency org.robolectric:android-all to v17 ([#6409](https://github.com/yschimke/compose-ai-tools/issues/6409)) ([b8b5082](https://github.com/yschimke/compose-ai-tools/commit/b8b5082148f163285be11f269ca79914269cc194))
* **deps:** update metro to v1.5.0 ([#6407](https://github.com/yschimke/compose-ai-tools/issues/6407)) ([2ea7114](https://github.com/yschimke/compose-ai-tools/commit/2ea7114980cbe7698b04c365250ac39539f51c11))
* keep the simulator control channel JSON only when native code prints ([#6443](https://github.com/yschimke/compose-ai-tools/issues/6443)) ([9ad62e9](https://github.com/yschimke/compose-ai-tools/commit/9ad62e97c17b7f0e2083ae6447c11437b4b0ce29))
* load JNA and graphics-path in the simulator, with a sample app exercising every host native ([#6422](https://github.com/yschimke/compose-ai-tools/issues/6422)) ([cda4613](https://github.com/yschimke/compose-ai-tools/commit/cda46133f9e6da7b915a8c71fcf4b493b7ef5dec))
* refresh stale resource previews and honor AndroidX-shaped projects ([#6402](https://github.com/yschimke/compose-ai-tools/issues/6402)) ([f132a41](https://github.com/yschimke/compose-ai-tools/commit/f132a41cdfd7d2b32a3315e20688c276b839f6c4))
* render Filament's sRGB swap chains in the simulator ([#6436](https://github.com/yschimke/compose-ai-tools/issues/6436)) ([030c6d4](https://github.com/yschimke/compose-ai-tools/commit/030c6d44022787a00f98939f806981dd797437d3))
* report a startup native-library failure on the control channel ([#6427](https://github.com/yschimke/compose-ai-tools/issues/6427)) ([da53825](https://github.com/yschimke/compose-ai-tools/commit/da5382521f0a6f62e0b2a3cbbbc6144563cd5c06))
* send filament-jni's native log to logcat, not the control channel ([#6438](https://github.com/yschimke/compose-ai-tools/issues/6438)) ([6cc5a2d](https://github.com/yschimke/compose-ai-tools/commit/6cc5a2d8c81318c07b0a1d7d782ca84c7ffc3b57))


### Performance Improvements

* update the screen for a SurfaceView frame without redrawing its window ([#6433](https://github.com/yschimke/compose-ai-tools/issues/6433)) ([532127f](https://github.com/yschimke/compose-ai-tools/commit/532127fe62842c9b2f2efa34b677719a542759a2))

## [2.84.0](https://github.com/yschimke/compose-ai-tools/compare/v2.83.0...v2.84.0) (2026-11-01)


### Features

* **ci:** reusable Preview Audit workflow for consumers ([#6397](https://github.com/yschimke/compose-ai-tools/issues/6397)) ([2d4d398](https://github.com/yschimke/compose-ai-tools/commit/2d4d398745d93307e289a366bbe304cb0d838dca))
* **ci:** reusable release-to-release preview diff for consumers ([#6395](https://github.com/yschimke/compose-ai-tools/issues/6395)) ([c1518d3](https://github.com/yschimke/compose-ai-tools/commit/c1518d37e001cf968b952f07b60c9648ec53a475))

## [2.83.0](https://github.com/yschimke/compose-ai-tools/compare/v2.82.0...v2.83.0) (2026-11-01)


### Features

* **audit:** reusable Jev preview-audit action, and pictures any decisions model reads ([#6392](https://github.com/yschimke/compose-ai-tools/issues/6392)) ([d492034](https://github.com/yschimke/compose-ai-tools/commit/d492034478ceee0b4e9ce4e4aacd4d4af1a8ecae))

## [2.82.0](https://github.com/yschimke/compose-ai-tools/compare/v2.81.0...v2.82.0) (2026-11-01)


### Features

* **guidelines:** recheck what Jev is unsure of with a vision model ([#6390](https://github.com/yschimke/compose-ai-tools/issues/6390)) ([6e0d530](https://github.com/yschimke/compose-ai-tools/commit/6e0d530b98b9d08f21e3d71125458b56b3e8d121))
* **guidelines:** show Jev the render, and ask it the visual rules ([#6386](https://github.com/yschimke/compose-ai-tools/issues/6386)) ([bc45e56](https://github.com/yschimke/compose-ai-tools/commit/bc45e5666533bfa50086bb4916286af5fb9f304b))


### Bug Fixes

* **deps:** update dependency ee.schimke.composeai:compose-preview-daemon-bom to v3.27.2 ([#6192](https://github.com/yschimke/compose-ai-tools/issues/6192)) ([31778e6](https://github.com/yschimke/compose-ai-tools/commit/31778e686b0f3a03123b25a579e327461c2cba19))

## [2.81.0](https://github.com/yschimke/compose-ai-tools/compare/v2.80.0...v2.81.0) (2026-11-01)


### Features

* **apply:** expose debug variant input ([#6382](https://github.com/yschimke/compose-ai-tools/issues/6382)) ([ec08c0a](https://github.com/yschimke/compose-ai-tools/commit/ec08c0a3d282a91ac27addc555deb5c6f81db569))


### Bug Fixes

* **deps:** update dependency ee.schimke.composeai:rc-players-bom to v2.22.0 ([#6378](https://github.com/yschimke/compose-ai-tools/issues/6378)) ([c3161e9](https://github.com/yschimke/compose-ai-tools/commit/c3161e9315acf59f97108dec81003b14a80100ac))

## [2.80.0](https://github.com/yschimke/compose-ai-tools/compare/v2.79.2...v2.80.0) (2026-11-01)


### Features

* answer Android Studio's Wear run configurations and host androidx watch faces ([#6373](https://github.com/yschimke/compose-ai-tools/issues/6373)) ([02da6b0](https://github.com/yschimke/compose-ai-tools/commit/02da6b02a6c668fc6f1d9740e5b04423249c0fbf))


### Bug Fixes

* **deps:** update classgraph to 5.0.1 ([#6376](https://github.com/yschimke/compose-ai-tools/issues/6376)) ([78b9744](https://github.com/yschimke/compose-ai-tools/commit/78b97449ecb005c729c2b7e2bd939e768549f5c0))
* **deps:** update dependency ee.schimke.composeai:compose-preview-contracts-bom to v3.39.1 ([#6377](https://github.com/yschimke/compose-ai-tools/issues/6377)) ([b00bb0a](https://github.com/yschimke/compose-ai-tools/commit/b00bb0ab0607496ff2aa2045ae155fc870fc8720))

## [2.79.2](https://github.com/yschimke/compose-ai-tools/compare/v2.79.1...v2.79.2) (2026-10-31)


### Bug Fixes

* **cli:** add the init script's repositories after other init scripts, once per host ([#6369](https://github.com/yschimke/compose-ai-tools/issues/6369)) ([8f60f2f](https://github.com/yschimke/compose-ai-tools/commit/8f60f2f04dd23862d11485acef96285ce17c4a4e))
* **cli:** drop the duplicate Claude user entry when the compose-preview plugin serves it ([#6366](https://github.com/yschimke/compose-ai-tools/issues/6366)) ([bf1ef47](https://github.com/yschimke/compose-ai-tools/commit/bf1ef472914e56a2ad513254a2bb7ab8b0bc38b6))
* **cli:** end orphaned serve servers and build hosts when their parent exits ([#6370](https://github.com/yschimke/compose-ai-tools/issues/6370)) ([858f4d2](https://github.com/yschimke/compose-ai-tools/commit/858f4d214935a795f46bf6d689c281f1a62076cc))
* **cli:** only blame the publication window for a version that is actually new ([#6367](https://github.com/yschimke/compose-ai-tools/issues/6367)) ([2c93e3d](https://github.com/yschimke/compose-ai-tools/commit/2c93e3de9045c835dd022a615918bd670a109b1b))
* **simulator:** answer a restarting reload or restart once the screen is still ([#6371](https://github.com/yschimke/compose-ai-tools/issues/6371)) ([a8835b4](https://github.com/yschimke/compose-ai-tools/commit/a8835b415890f35a293b4e34bb787ba5ab18107d))

## [2.79.1](https://github.com/yschimke/compose-ai-tools/compare/v2.79.0...v2.79.1) (2026-10-31)


### Bug Fixes

* **cli:** mcp serve replaces a cached MCP server older than the one this CLI pairs with ([#6359](https://github.com/yschimke/compose-ai-tools/issues/6359)) ([cf1180e](https://github.com/yschimke/compose-ai-tools/commit/cf1180e6fa19a9b464e8665bdfcc69a0bf30d7a5))
* **simulator:** shadow Wear SDK haptics ([#6357](https://github.com/yschimke/compose-ai-tools/issues/6357)) ([2e70ee1](https://github.com/yschimke/compose-ai-tools/commit/2e70ee15a4d9a80053ab34e14aee278c371186c3))

## [2.79.0](https://github.com/yschimke/compose-ai-tools/compare/v2.78.0...v2.79.0) (2026-10-31)


### Features

* **simulator:** reload {compile:false} takes classes the preview daemon already compiled ([#6356](https://github.com/yschimke/compose-ai-tools/issues/6356)) ([a9094ee](https://github.com/yschimke/compose-ai-tools/commit/a9094eede9c01a253de036a770c7519909fcd4f1))


### Bug Fixes

* **gradle-plugin:** give the daemon's in-process compile the module's own compiler plugins ([#6354](https://github.com/yschimke/compose-ai-tools/issues/6354)) ([6bdf11c](https://github.com/yschimke/compose-ai-tools/commit/6bdf11c7527d19d398fc9f20848caf9ac7e73408))

## [2.78.0](https://github.com/yschimke/compose-ai-tools/compare/v2.77.0...v2.78.0) (2026-10-31)


### Features

* **simulator:** hot-swap composable edits into the running app on reload ([#6353](https://github.com/yschimke/compose-ai-tools/issues/6353)) ([ebc67c5](https://github.com/yschimke/compose-ai-tools/commit/ebc67c5d12999ecd04f307b24b51db40ad0adfc7))
* **simulator:** one clipboard and one set of settings for a device's apps ([#6350](https://github.com/yschimke/compose-ai-tools/issues/6350)) ([743b8c6](https://github.com/yschimke/compose-ai-tools/commit/743b8c6341fedf5ba94bb1857ce914d61c212d99))
* **simulator:** ordered and sticky broadcasts across a device's apps, and RECEIVER_NOT_EXPORTED ([#6347](https://github.com/yschimke/compose-ai-tools/issues/6347)) ([3f9bed2](https://github.com/yschimke/compose-ai-tools/commit/3f9bed2d80eb04a93db3f9327d5df3b2324fee31))
* **simulator:** return an activity's result to the device's app that started it ([#6345](https://github.com/yschimke/compose-ai-tools/issues/6345)) ([3319f38](https://github.com/yschimke/compose-ai-tools/commit/3319f38f23c58a914a2dcfa1bddcb2fcd488ea40))
* **simulator:** screenshot a split screen whole, both apps' halves in their places ([#6346](https://github.com/yschimke/compose-ai-tools/issues/6346)) ([280ef4a](https://github.com/yschimke/compose-ai-tools/commit/280ef4a260d26db6dd144c158aa2cff1b64f5137))
* **simulator:** share broadcasts, content providers and /sdcard between a device's apps ([#6343](https://github.com/yschimke/compose-ai-tools/issues/6343)) ([ddb6665](https://github.com/yschimke/compose-ai-tools/commit/ddb6665b25477e56516d76c40e4b0a0290b81839))
* **simulator:** show the device's other apps with their own launcher icons ([#6344](https://github.com/yschimke/compose-ai-tools/issues/6344)) ([6c880d2](https://github.com/yschimke/compose-ai-tools/commit/6c880d2c4d7e02a7a2c12ce69fd82e2ff0a7d00f))
* **simulator:** split screen between two of a device's apps, along a foldable's fold ([#6340](https://github.com/yschimke/compose-ai-tools/issues/6340)) ([37889aa](https://github.com/yschimke/compose-ai-tools/commit/37889aaa05443fc14c573bf4d28cad8c5294815b))
* **simulator:** start, stop and bind another of the device's apps' services ([#6349](https://github.com/yschimke/compose-ai-tools/issues/6349)) ([7c003e8](https://github.com/yschimke/compose-ai-tools/commit/7c003e803a3c9e2e369b8637f5114910b6dc4c5a))
* **simulator:** switch the device's screen between its apps (home screen, startActivity, foreground) ([#6338](https://github.com/yschimke/compose-ai-tools/issues/6338)) ([71dfadf](https://github.com/yschimke/compose-ai-tools/commit/71dfadf0541715ee1dd90a92c2d9cdfc410505ed))
* **simulator:** write to another app's provider files, its change notifications and URI grants ([#6348](https://github.com/yschimke/compose-ai-tools/issues/6348)) ([fe129c7](https://github.com/yschimke/compose-ai-tools/commit/fe129c7e74d5c05d993e1b5957b72ae1975e71fc))


### Bug Fixes

* **cli:** boot launch --adb app.apk once, on the app ([#6335](https://github.com/yschimke/compose-ai-tools/issues/6335)) ([7c40705](https://github.com/yschimke/compose-ai-tools/commit/7c40705db5248682c006ab8129b4cd794baaa0b0))
* **cli:** follow the log for adb logcat and Android Studio's Logcat window ([#6334](https://github.com/yschimke/compose-ai-tools/issues/6334)) ([ba239f0](https://github.com/yschimke/compose-ai-tools/commit/ba239f0bc5f480188b7650a3bba8013113a68a1f))
* **cli:** launch finds the Android SDK from --project or the APK, not only the working directory ([#6352](https://github.com/yschimke/compose-ai-tools/issues/6352)) ([b26f62f](https://github.com/yschimke/compose-ai-tools/commit/b26f62f3d1588830d965da676c88a85851dc6b7f))
* **simulator:** a split screen's screenshot shows the other app's half black while its screen is off ([#6351](https://github.com/yschimke/compose-ai-tools/issues/6351)) ([ebbb21f](https://github.com/yschimke/compose-ai-tools/commit/ebbb21fff2a9df15d0467cd571bfb8a9c4b723a3))

## [2.77.0](https://github.com/yschimke/compose-ai-tools/compare/v2.76.0...v2.77.0) (2026-10-30)


### Features

* **cli:** announce the launch --adb device on the control channel ([#6313](https://github.com/yschimke/compose-ai-tools/issues/6313)) ([b448f0b](https://github.com/yschimke/compose-ai-tools/commit/b448f0b69a92614f3d179ae914ce88e120c02fb0))
* **cli:** answer biometric, voice-input and Credential Manager prompts, and provide AndroidKeyStore in the simulator ([#6322](https://github.com/yschimke/compose-ai-tools/issues/6322)) ([0b81ad5](https://github.com/yschimke/compose-ai-tools/commit/0b81ad5614e207194f15fecfbcb038de51e277a9))
* **cli:** answer document, photo and camera pickers and share-sheet handoffs in the simulator ([#6319](https://github.com/yschimke/compose-ai-tools/issues/6319)) ([88be85e](https://github.com/yschimke/compose-ai-tools/commit/88be85e79d8d78e8b0f8977e20065e06bc8957f0))
* **cli:** App Actions, in-memory AppSearch, and App Functions in the simulator ([#6326](https://github.com/yschimke/compose-ai-tools/issues/6326)) ([6ff1b7e](https://github.com/yschimke/compose-ai-tools/commit/6ff1b7e97587d34c4ede3b3ca5acacd05bd1062d))
* **cli:** describe a launch as devices and their apps (--app device:apk) ([#6332](https://github.com/yschimke/compose-ai-tools/issues/6332)) ([541dba8](https://github.com/yschimke/compose-ai-tools/commit/541dba8482e6e87128edd3957d0ef3b66dc8ce8f))
* **cli:** fire alarms, run jobs and downloads, and check foreground-service deadlines in the simulator ([#6321](https://github.com/yschimke/compose-ai-tools/issues/6321)) ([53f574e](https://github.com/yschimke/compose-ai-tools/commit/53f574e605207701ece36a6fc1706884a7451c70))
* **cli:** run several apps on one simulated device, with cross-app App Functions calls ([#6329](https://github.com/yschimke/compose-ai-tools/issues/6329)) ([7755999](https://github.com/yschimke/compose-ai-tools/commit/7755999b4df4422b4e1a81db8b8b729b46698a76))
* **cli:** zoom and resize the simulator window ([#6320](https://github.com/yschimke/compose-ai-tools/issues/6320)) ([845c10a](https://github.com/yschimke/compose-ai-tools/commit/845c10a26c00e6d04eb626a93c347c226f3e3b84))
* **simulator:** edge-swipe Back gesture with predictive back progress ([#6327](https://github.com/yschimke/compose-ai-tools/issues/6327)) ([9ba9ede](https://github.com/yschimke/compose-ai-tools/commit/9ba9edefab2ab00b4772e6808c9c505af9de15ca))
* **simulator:** honour manifest launch modes, and test saved state through kill, recreate and savedState ([#6314](https://github.com/yschimke/compose-ai-tools/issues/6314)) ([c8dd62d](https://github.com/yschimke/compose-ai-tools/commit/c8dd62d6723b9ac9ef3448303a8fd7e8974c6b72))
* **simulator:** media player and picture-in-picture on the phone ([#6331](https://github.com/yschimke/compose-ai-tools/issues/6331)) ([7f34623](https://github.com/yschimke/compose-ai-tools/commit/7f34623f256265d5137e2dfc9dc1128288954fe1))
* **simulator:** phone status bar and notification shade ([#6330](https://github.com/yschimke/compose-ai-tools/issues/6330)) ([4bb4ad2](https://github.com/yschimke/compose-ai-tools/commit/4bb4ad21e80bfe2b67068750773677488d2f8e37))


### Bug Fixes

* **cli:** Android Studio's Device Settings, Rotate and volume buttons on --adb ([#6333](https://github.com/yschimke/compose-ai-tools/issues/6333)) ([9beba99](https://github.com/yschimke/compose-ai-tools/commit/9beba99fca62fc3d1625a834e8cbae0d8c862c37))
* **cli:** fetch android-all from Google's Maven Central mirror before Central ([#6318](https://github.com/yschimke/compose-ai-tools/issues/6318)) ([eae0460](https://github.com/yschimke/compose-ai-tools/commit/eae0460da6ba1ff165b7fdff50c017a6831233fc))
* **cli:** keep macOS's look and feel out of the simulator sandbox ([#6317](https://github.com/yschimke/compose-ai-tools/issues/6317)) ([ff1432c](https://github.com/yschimke/compose-ai-tools/commit/ff1432c3f1c520fab3badd1bd6c5c1ffa5532b92))
* **cli:** keep the simulated storage root and tree paths safe, and keep picker requests answerable ([#6323](https://github.com/yschimke/compose-ai-tools/issues/6323)) ([1c74347](https://github.com/yschimke/compose-ai-tools/commit/1c743472bf235f52e6ca87e9a93c2dfe510adb10))
* **cli:** keep the simulator's picture when its window shrinks, and let it go behind other windows ([#6328](https://github.com/yschimke/compose-ai-tools/issues/6328)) ([2affe0c](https://github.com/yschimke/compose-ai-tools/commit/2affe0cc6e3394dba1276d30d6d802786a97f2b8))
* **cli:** make the launch --adb device work beside an emulator and in Android Studio ([#6325](https://github.com/yschimke/compose-ai-tools/issues/6325)) ([71c4def](https://github.com/yschimke/compose-ai-tools/commit/71c4def34b7a61351a055125b67e2c0036f91652))
* **cli:** start the simulator window fitted with room to spare, and keep it on screen ([#6324](https://github.com/yschimke/compose-ai-tools/issues/6324)) ([52b9657](https://github.com/yschimke/compose-ai-tools/commit/52b965740bde440eef8a732b6eabc81ea418db0f))

## [2.76.0](https://github.com/yschimke/compose-ai-tools/compare/v2.75.0...v2.76.0) (2026-10-30)


### Features

* **cli:** a home screen with app widgets for the simulator ([#6280](https://github.com/yschimke/compose-ai-tools/issues/6280)) ([a10455c](https://github.com/yschimke/compose-ai-tools/commit/a10455c1705d8753cc2fbe94bd78712444b90f1c))
* **cli:** a Wear OS system UI for the simulator, with tiles, widgets and health data ([#6281](https://github.com/yschimke/compose-ai-tools/issues/6281)) ([e5c217a](https://github.com/yschimke/compose-ai-tools/commit/e5c217a010bb2c9c5dfee0a7818047125c589b88))
* **cli:** an agent-played Wearable Data Layer peer for a single app (--data-layer agent) ([#6288](https://github.com/yschimke/compose-ai-tools/issues/6288)) ([5e988d0](https://github.com/yschimke/compose-ai-tools/commit/5e988d0440b837d641f7d0826f9d84365025e662))
* **cli:** answer runtime permission requests as a device's permission controller does ([#6299](https://github.com/yschimke/compose-ai-tools/issues/6299)) ([116fcc2](https://github.com/yschimke/compose-ai-tools/commit/116fcc22cee7d4250d95cbc406ee3e27e9cefaf6))
* **cli:** ChannelClient and main-looper task completion in the simulated Data Layer ([#6298](https://github.com/yschimke/compose-ai-tools/issues/6298)) ([0b2f59c](https://github.com/yschimke/compose-ai-tools/commit/0b2f59c502ca2291416788ea5dc5894a5de38a7c))
* **cli:** CompanionDeviceManager associations and live remote-interaction status in the simulator ([#6302](https://github.com/yschimke/compose-ai-tools/issues/6302)) ([8145c86](https://github.com/yschimke/compose-ai-tools/commit/8145c8667d1694f52ba04668e0905c3d0b85a2fb))
* **cli:** Google Play services availability in the simulator ([#6295](https://github.com/yschimke/compose-ai-tools/issues/6295)) ([c630d1a](https://github.com/yschimke/compose-ai-tools/commit/c630d1aa99a9868b2aa7f5b7a4666cb01cc8c301))
* **cli:** live reload a launched app from its Gradle project ([#6308](https://github.com/yschimke/compose-ai-tools/issues/6308)) ([63d384b](https://github.com/yschimke/compose-ai-tools/commit/63d384b388c147ce694a52e25f0ea25afe8829e0))
* **cli:** network, Wi-Fi and Bluetooth modes in the simulator ([#6286](https://github.com/yschimke/compose-ai-tools/issues/6286)) ([da5a687](https://github.com/yschimke/compose-ai-tools/commit/da5a68708273ee7e91e5aed019c7575213505ff3))
* **cli:** prefix each paired simulator's log lines with its device ([#6293](https://github.com/yschimke/compose-ai-tools/issues/6293)) ([c6d41b1](https://github.com/yschimke/compose-ai-tools/commit/c6d41b19c8fd76fe31d182e6f54d326be95b9d70))
* **cli:** render previews in Android Lightbuild projects ([#6285](https://github.com/yschimke/compose-ai-tools/issues/6285)) ([df601f0](https://github.com/yschimke/compose-ai-tools/commit/df601f0760f027daa710c6f94557c75a4c6fc2a7))
* **cli:** restart and update a launched simulator, with a warm standby JVM ([#6307](https://github.com/yschimke/compose-ai-tools/issues/6307)) ([57f4b1d](https://github.com/yschimke/compose-ai-tools/commit/57f4b1dd00179029360884c5840666c7e3723359))
* **cli:** run the simulator as a device adb and Android Studio see (launch --adb) ([#6300](https://github.com/yschimke/compose-ai-tools/issues/6300)) ([83d00ff](https://github.com/yschimke/compose-ai-tools/commit/83d00ff9d4ae3dcaab412121a45f1e0b9056c007))
* **cli:** Wear ambient mode, screen power and tilt-to-wake in the simulator ([#6290](https://github.com/yschimke/compose-ai-tools/issues/6290)) ([136ee2a](https://github.com/yschimke/compose-ai-tools/commit/136ee2a6890522400489487d028b5dbcbb8dffd8))


### Bug Fixes

* **cli:** apply associate()'s device filters to the simulator's Bluetooth candidates ([#6304](https://github.com/yschimke/compose-ai-tools/issues/6304)) ([5531737](https://github.com/yschimke/compose-ai-tools/commit/5531737277c7542504042b5d1351e3b4d9ff6b5c))
* **cli:** ask about XR tracking and local-network permissions instead of granting them at install ([#6309](https://github.com/yschimke/compose-ai-tools/issues/6309)) ([98ff363](https://github.com/yschimke/compose-ai-tools/commit/98ff3635d35f37db5ec658b05394b7dc61a0c2ba))
* **cli:** Bluetooth off when launched in airplane mode; GATT notify only to subscribers ([#6289](https://github.com/yschimke/compose-ai-tools/issues/6289)) ([3722f28](https://github.com/yschimke/compose-ai-tools/commit/3722f288624340077f3c18515d0801ced83ce3c5))
* **cli:** deliver wrist tilt before waking ([#6291](https://github.com/yschimke/compose-ai-tools/issues/6291)) ([073f09c](https://github.com/yschimke/compose-ai-tools/commit/073f09cced2b510a7da61885ce2621549dbb87aa))
* **cli:** draw Wear Widgets as their host containers, without a card ([#6284](https://github.com/yschimke/compose-ai-tools/issues/6284)) ([b5e61ca](https://github.com/yschimke/compose-ai-tools/commit/b5e61ca9d13476505d05216cced2ac8b313fe97b))
* **cli:** Horologist's app helper flows in the paired simulator ([#6292](https://github.com/yschimke/compose-ai-tools/issues/6292)) ([3074a98](https://github.com/yschimke/compose-ai-tools/commit/3074a9852bc207ebce7f9ca6cb42a1a9a15f802d))
* **cli:** provision android-all per artifact before launch ([#6294](https://github.com/yschimke/compose-ai-tools/issues/6294)) ([469b424](https://github.com/yschimke/compose-ai-tools/commit/469b424e1105e714eb441b901c9ef86987db8bdf))
* **cli:** simulator home screen faults found on Home Assistant and Cadence ([#6287](https://github.com/yschimke/compose-ai-tools/issues/6287)) ([b7e9791](https://github.com/yschimke/compose-ai-tools/commit/b7e9791f009ada7148cdcc8a8dbaad896a03706a))
* **cli:** Wear remote interactions and Horologist work across the paired simulator ([#6283](https://github.com/yschimke/compose-ai-tools/issues/6283)) ([b57c055](https://github.com/yschimke/compose-ai-tools/commit/b57c05578792bab503d0a193643486ecd7b63c07))
* **deps:** update dependency com.google.android.gms:play-services-basement to v18.12.0 ([#6306](https://github.com/yschimke/compose-ai-tools/issues/6306)) ([4ca0e03](https://github.com/yschimke/compose-ai-tools/commit/4ca0e03e6ce509b01b0a2c490cee28251c3d7956))
* **deps:** update dependency com.google.android.gms:play-services-tasks to v18.4.1 ([#6305](https://github.com/yschimke/compose-ai-tools/issues/6305)) ([fab1100](https://github.com/yschimke/compose-ai-tools/commit/fab11008900ee28cfd73a88d5430d081f047de70))
* **deps:** update dependency com.google.protobuf:protobuf-java to v4 ([#6311](https://github.com/yschimke/compose-ai-tools/issues/6311)) ([a49cef1](https://github.com/yschimke/compose-ai-tools/commit/a49cef19832dacbd2ae87b3c02cdd8055257c0a1))
* **deps:** update dependency org.jetbrains.skiko:skiko-awt to v0.156.0 ([#6278](https://github.com/yschimke/compose-ai-tools/issues/6278)) ([5e3f98d](https://github.com/yschimke/compose-ai-tools/commit/5e3f98d63f3ea8068a25e41f45009a696f51f538))
* **deps:** update grpc ([#6310](https://github.com/yschimke/compose-ai-tools/issues/6310)) ([83e050b](https://github.com/yschimke/compose-ai-tools/commit/83e050bafb619f54b4bbd601ceb626f5b3dcfd64))
* **simulator:** route Back through OnBackInvokedCallback for opted-in windows ([#6303](https://github.com/yschimke/compose-ai-tools/issues/6303)) ([6d75598](https://github.com/yschimke/compose-ai-tools/commit/6d75598705f1a7161e3b6eb298da1fe226911f81))


### Performance Improvements

* **cli:** cut the simulator's memory: stream APK conversion, cap heaps, collect idle graphics ([#6296](https://github.com/yschimke/compose-ai-tools/issues/6296)) ([9c11d25](https://github.com/yschimke/compose-ai-tools/commit/9c11d25e601bcf68b87d30acc80aa5dd117eebf6))
* **cli:** reconvert only the classes a rebuilt APK changed, and prune the conversion cache ([#6297](https://github.com/yschimke/compose-ai-tools/issues/6297)) ([d824fcc](https://github.com/yschimke/compose-ai-tools/commit/d824fccde5535716bb3e8ad28cbe1455c3344b9c))

## [2.75.0](https://github.com/yschimke/compose-ai-tools/compare/v2.74.1...v2.75.0) (2026-10-30)


### Features

* **cli:** a `permissions` command to deny runtime permissions in the simulator ([#6265](https://github.com/yschimke/compose-ai-tools/issues/6265)) ([6151335](https://github.com/yschimke/compose-ai-tools/commit/6151335a4191e2e150ff0240b5528bb6d5dc42fa))
* **cli:** adb equivalents for the simulator's control channel ([#6268](https://github.com/yschimke/compose-ai-tools/issues/6268)) ([dd3008f](https://github.com/yschimke/compose-ai-tools/commit/dd3008f1c665da36b5ee9b843febefeb7bb7f3cb))
* **cli:** launch an APK in Robolectric's simulator ([#6240](https://github.com/yschimke/compose-ai-tools/issues/6240)) ([e0b0f0b](https://github.com/yschimke/compose-ai-tools/commit/e0b0f0b87a385ff767dbdf1df33e363f9c1e37cd))
* **cli:** launch Wear OS, Glimmer and Android XR apps on their own displays ([#6271](https://github.com/yschimke/compose-ai-tools/issues/6271)) ([8859d17](https://github.com/yschimke/compose-ai-tools/commit/8859d17831950c219bd3a3eeb8b064b1b0414481))
* **cli:** multiple displays in the simulator ([#6274](https://github.com/yschimke/compose-ai-tools/issues/6274)) ([5dfea74](https://github.com/yschimke/compose-ai-tools/commit/5dfea74cc249c9bb49c4eda2f9dbc05fa51d0ce8))
* **cli:** pair a phone and a Wear OS APK over a simulated Data Layer ([#6269](https://github.com/yschimke/compose-ai-tools/issues/6269)) ([cdb9d7c](https://github.com/yschimke/compose-ai-tools/commit/cdb9d7c5c4aefc98da6350d04ddbeddad941390c))
* **cli:** resize, foldable postures, rotation and device state in the simulator ([#6270](https://github.com/yschimke/compose-ai-tools/issues/6270)) ([e251f65](https://github.com/yschimke/compose-ai-tools/commit/e251f653581030dd04ca9eb7f81311c6a35c7dc4))


### Bug Fixes

* **apply:** cut preview comment noise in the diff, a11y and baseline notes ([#6246](https://github.com/yschimke/compose-ai-tools/issues/6246)) ([2e9ff95](https://github.com/yschimke/compose-ai-tools/commit/2e9ff95ca59fe71ece19fe922b69416b4b2470db))
* **cli:** build providers through the app's factory and connect binds by component ([#6258](https://github.com/yschimke/compose-ai-tools/issues/6258)) ([443a42a](https://github.com/yschimke/compose-ai-tools/commit/443a42a12bba2fe84f5a8cca9c49e980fed91a66))
* **cli:** deliver permission results to the requester and start with Bluetooth on ([#6263](https://github.com/yschimke/compose-ai-tools/issues/6263)) ([6c61274](https://github.com/yschimke/compose-ai-tools/commit/6c61274ca0de0b0da76caa8934044b8c41e47d11))
* **cli:** give a long recording time to encode ([#6236](https://github.com/yschimke/compose-ai-tools/issues/6236)) ([1f99c3c](https://github.com/yschimke/compose-ai-tools/commit/1f99c3cb994b756c4b48398522de8b528c8654ef))
* **cli:** grant permission requests and walk real views inside Compose hierarchies ([#6262](https://github.com/yschimke/compose-ai-tools/issues/6262)) ([3bd983c](https://github.com/yschimke/compose-ai-tools/commit/3bd983cc2b77854262b53c469fbb7d0261123f2e))
* **cli:** launch alias launchers and factory-built components in the simulator ([#6254](https://github.com/yschimke/compose-ai-tools/issues/6254)) ([4a00543](https://github.com/yschimke/compose-ai-tools/commit/4a0054302f82c78cec1f2fbcc36635b3009d9aef))
* **cli:** run real apps in the launch simulator ([#6251](https://github.com/yschimke/compose-ai-tools/issues/6251)) ([3d9268b](https://github.com/yschimke/compose-ai-tools/commit/3d9268b50d0a514d4edacaffe7b07d024d25366a))
* **cli:** simulator activities launch on the caller's display ([#6276](https://github.com/yschimke/compose-ai-tools/issues/6276)) ([05aaa5a](https://github.com/yschimke/compose-ai-tools/commit/05aaa5aa66e9d593016c0e9486e2fbe3c3fc1f5f))
* **deps:** update androidx ([#6241](https://github.com/yschimke/compose-ai-tools/issues/6241)) ([80e5d37](https://github.com/yschimke/compose-ai-tools/commit/80e5d37f62d46133aae245b68992ca2cfe84708a))
* **deps:** update dependency androidx.compose.material3:material3 to v1.5.0-beta02 ([#6242](https://github.com/yschimke/compose-ai-tools/issues/6242)) ([03a3394](https://github.com/yschimke/compose-ai-tools/commit/03a33944137e08510bb21b809d26afa1297e061e))
* **deps:** update dependency com.google.guava:guava to v33.7.2-jre ([#6247](https://github.com/yschimke/compose-ai-tools/issues/6247)) ([533b952](https://github.com/yschimke/compose-ai-tools/commit/533b952a5c5e5b8bb3f49eb7b61933c3d513a93f))
* **deps:** update okhttp to v5.5.1 ([#6243](https://github.com/yschimke/compose-ai-tools/issues/6243)) ([0265f90](https://github.com/yschimke/compose-ai-tools/commit/0265f904448a3ce8790cabc28219963e04ae9885))
* **deps:** update rc-players to 2.21.0 and compose-preview-daemon to 3.27.0 ([#6264](https://github.com/yschimke/compose-ai-tools/issues/6264)) ([9b08a4b](https://github.com/yschimke/compose-ai-tools/commit/9b08a4bc585ca87be632a02b5b3cee17249b09f0))
* **deps:** update roborazzi to v1.77.0 ([#6244](https://github.com/yschimke/compose-ai-tools/issues/6244)) ([8f7af74](https://github.com/yschimke/compose-ai-tools/commit/8f7af7428e5bb3a98c8551d7c5961b6e3c04cccf))
* **gradle-plugin:** find renderer classes from a substituted daemon build ([#6259](https://github.com/yschimke/compose-ai-tools/issues/6259)) ([043b596](https://github.com/yschimke/compose-ai-tools/commit/043b596772b41091fac1d8883f9ce8e035583b92))
* **plugin:** stop realizing every task so AGP 9.5 builds can render previews ([#6249](https://github.com/yschimke/compose-ai-tools/issues/6249)) ([b62bc80](https://github.com/yschimke/compose-ai-tools/commit/b62bc801af20852f73b5aaefacb39bead3772f71))
* retain callable authoring components in IR catalog bundles ([#6085](https://github.com/yschimke/compose-ai-tools/issues/6085)) ([96fc317](https://github.com/yschimke/compose-ai-tools/commit/96fc317a27f16efa3839d1611e73209f5a13cce3))

## [2.74.1](https://github.com/yschimke/compose-ai-tools/compare/v2.74.0...v2.74.1) (2026-10-26)


### Bug Fixes

* adopt compose-preview-daemon 3.26.0 ([#6234](https://github.com/yschimke/compose-ai-tools/issues/6234)) ([5a025db](https://github.com/yschimke/compose-ai-tools/commit/5a025db5cc501b390f016a790dd339875d95ef80))
* **bazel:** replay a staged prepare for a matching --target and quote stderr on failure ([#6232](https://github.com/yschimke/compose-ai-tools/issues/6232)) ([f250d32](https://github.com/yschimke/compose-ai-tools/commit/f250d3276214f95c3fed2a03060bdc7f45d78376))
* **deps:** update dependency @design-parity/export-driver to v1.17.0 ([#6227](https://github.com/yschimke/compose-ai-tools/issues/6227)) ([2bfa1d8](https://github.com/yschimke/compose-ai-tools/commit/2bfa1d87de43a864a284257e5162118b037cbf0c))
* **deps:** update dependency org.gradle:gradle-tooling-api to v9.8.2 ([#6233](https://github.com/yschimke/compose-ai-tools/issues/6233)) ([f105783](https://github.com/yschimke/compose-ai-tools/commit/f1057830de653c25e62e7e373b8bc4f93bbb3f89))
* **deps:** update dependency org.jetbrains.kotlinx:kotlinx-serialization-json to v1.12.0 ([#6235](https://github.com/yschimke/compose-ai-tools/issues/6235)) ([c6ec66b](https://github.com/yschimke/compose-ai-tools/commit/c6ec66b234fa0cce2a3394963e82639f64f2dd28))

## [2.74.0](https://github.com/yschimke/compose-ai-tools/compare/v2.73.2...v2.74.0) (2026-10-24)


### Features

* add the cmp-android lane to the rc-compare parity wall ([#6223](https://github.com/yschimke/compose-ai-tools/issues/6223)) ([8541aa9](https://github.com/yschimke/compose-ai-tools/commit/8541aa93ee270f910e43b6af656edba3520a7f18))
* **bazel:** treat build integration purely as Bazel and add bazel-defaults.json layer ([#6216](https://github.com/yschimke/compose-ai-tools/issues/6216)) ([8100ccb](https://github.com/yschimke/compose-ai-tools/commit/8100ccbf38c7de9f0e12bedbc9f26d5e639e0117))


### Bug Fixes

* adopt compose-preview-daemon 3.25.1 ([#6222](https://github.com/yschimke/compose-ai-tools/issues/6222)) ([da96ddc](https://github.com/yschimke/compose-ai-tools/commit/da96ddc7832b8322395c4976d2a49ff7199de1a1))
* **deps:** update dependency org.ow2.asm:asm to v9.11.1 ([#6220](https://github.com/yschimke/compose-ai-tools/issues/6220)) ([e0ab12f](https://github.com/yschimke/compose-ai-tools/commit/e0ab12fda0074adafc992bd3168e2f1f9cc4cd36))
* **deps:** update dependency org.ow2.asm:asm-commons to v9.11.1 ([#6221](https://github.com/yschimke/compose-ai-tools/issues/6221)) ([d5452b7](https://github.com/yschimke/compose-ai-tools/commit/d5452b75c225cd759cae1f4e7f722aff5e0ca1d8))


### Performance Improvements

* adopt compose-preview-daemon 3.25.0 ([#6218](https://github.com/yschimke/compose-ai-tools/issues/6218)) ([a1903aa](https://github.com/yschimke/compose-ai-tools/commit/a1903aae1fb4a3e33d7a67e376ee92d94741ba87))

## [2.73.2](https://github.com/yschimke/compose-ai-tools/compare/v2.73.1...v2.73.2) (2026-10-24)


### Bug Fixes

* **plugin:** reuse the configuration cache across discoveries ([#6212](https://github.com/yschimke/compose-ai-tools/issues/6212)) ([51c94a7](https://github.com/yschimke/compose-ai-tools/commit/51c94a79f8b410ca2d4b7fdcf71a2c148a439e40))


### Performance Improvements

* adopt compose-preview-daemon 3.24.3 ([#6214](https://github.com/yschimke/compose-ai-tools/issues/6214)) ([690966e](https://github.com/yschimke/compose-ai-tools/commit/690966eb035ba83170849a2b9c396b5ebd48ccbd))

## [2.73.1](https://github.com/yschimke/compose-ai-tools/compare/v2.73.0...v2.73.1) (2026-10-24)


### Performance Improvements

* adopt compose-preview-daemon 3.24.2 ([#6208](https://github.com/yschimke/compose-ai-tools/issues/6208)) ([18a00cc](https://github.com/yschimke/compose-ai-tools/commit/18a00ccb0e13f476812310c2ddd9080415dbe52f))

## [2.73.0](https://github.com/yschimke/compose-ai-tools/compare/v2.72.1...v2.73.0) (2026-10-23)


### Features

* **cli:** add `rc upload` to share a Remote Compose document ([#6198](https://github.com/yschimke/compose-ai-tools/issues/6198)) ([231c72a](https://github.com/yschimke/compose-ai-tools/commit/231c72a2657928558771b91e25ac195e67dbf6dd))


### Bug Fixes

* **deps:** update dependency ee.schimke.composeai:rc-players-bom to v2.17.5 ([#6205](https://github.com/yschimke/compose-ai-tools/issues/6205)) ([94a0cdc](https://github.com/yschimke/compose-ai-tools/commit/94a0cdc9cc44f4ecb81f7f39836fd3ac9c3850cf))


### Performance Improvements

* adopt compose-preview-daemon 3.24.1 ([#6204](https://github.com/yschimke/compose-ai-tools/issues/6204)) ([325cc2f](https://github.com/yschimke/compose-ai-tools/commit/325cc2f4cf415a9a7ef94dc2a461e20b39b5ee91))

## [2.72.1](https://github.com/yschimke/compose-ai-tools/compare/v2.72.0...v2.72.1) (2026-10-23)


### Bug Fixes

* publish sourceWatch from Bazel and Buck2 prepare ([#6194](https://github.com/yschimke/compose-ai-tools/issues/6194)) ([1528b4a](https://github.com/yschimke/compose-ai-tools/commit/1528b4af0dfe06393608e665ee0215708748ca86))
* watch each Bazel source's package, not its directory ([#6197](https://github.com/yschimke/compose-ai-tools/issues/6197)) ([efd7ace](https://github.com/yschimke/compose-ai-tools/commit/efd7ace3e973c720bac3812a39b0372f33f52fdd))

## [2.72.0](https://github.com/yschimke/compose-ai-tools/compare/v2.71.0...v2.72.0) (2026-10-23)


### Features

* **wear-preview:** HostFramedWearWidgetDocument leaves the host frame to the device ([#6187](https://github.com/yschimke/compose-ai-tools/issues/6187)) ([3f7e9f2](https://github.com/yschimke/compose-ai-tools/commit/3f7e9f26500b4515cc4c7b2912ce90874262bbc9))


### Bug Fixes

* **deps:** update compose-preview-daemon to 3.24.0 and contracts to 3.38.0 ([#6191](https://github.com/yschimke/compose-ai-tools/issues/6191)) ([b128d11](https://github.com/yschimke/compose-ai-tools/commit/b128d11249bba959c53e6ffe5ef091880eb11afb))
* **deps:** update dependency ee.schimke.composeai:compose-preview-contracts-bom to v3.38.0 ([#6186](https://github.com/yschimke/compose-ai-tools/issues/6186)) ([9f895cc](https://github.com/yschimke/compose-ai-tools/commit/9f895cc9d97a77f201328403354a6be487d0c1d1))
* **deps:** update dependency ee.schimke.composeai:rc-players-bom to v2.17.4 ([#6188](https://github.com/yschimke/compose-ai-tools/issues/6188)) ([d89073e](https://github.com/yschimke/compose-ai-tools/commit/d89073e8c49aa2f777bbc40acc7985a57b98331e))
* **deps:** update tapmoc to v0.5.0 ([#6159](https://github.com/yschimke/compose-ai-tools/issues/6159)) ([4ee9889](https://github.com/yschimke/compose-ai-tools/commit/4ee98893ca9c484207e21b0dd611abff40c7dddf))

## [2.71.0](https://github.com/yschimke/compose-ai-tools/compare/v2.70.7...v2.71.0) (2026-10-22)


### Features

* publish each module's source dirs in the daemon descriptor ([#6184](https://github.com/yschimke/compose-ai-tools/issues/6184)) ([dae5d15](https://github.com/yschimke/compose-ai-tools/commit/dae5d15e474dcf0d14a455ea81b250eb72f52aa4))


### Bug Fixes

* **deps:** update dependency ee.schimke.composeai:compose-preview-daemon-bom to v3.22.0 ([#6092](https://github.com/yschimke/compose-ai-tools/issues/6092)) ([c827256](https://github.com/yschimke/compose-ai-tools/commit/c8272565aefdaa8686f539d8afc8d3823ebb4e19))
* **deps:** update dependency ee.schimke.composeai:rc-players-bom to v2.17.1 ([#6179](https://github.com/yschimke/compose-ai-tools/issues/6179)) ([3efcc8e](https://github.com/yschimke/compose-ai-tools/commit/3efcc8e3bf3082709e129d02ac55c5d87bbf201a))
* **deps:** update dependency ee.schimke.composeai:rc-players-bom to v2.17.2 ([#6181](https://github.com/yschimke/compose-ai-tools/issues/6181)) ([0d48c08](https://github.com/yschimke/compose-ai-tools/commit/0d48c0870f94c1b4a6b1c5d0c571d63c4254c8b6))
* **deps:** update dependency ee.schimke.composeai:rc-players-bom to v2.17.3 ([#6183](https://github.com/yschimke/compose-ai-tools/issues/6183)) ([754c17f](https://github.com/yschimke/compose-ai-tools/commit/754c17f73a18d85bc41da2534cf1544ae2e6e667))
* give the in-process compiler the consumer's Kotlin version ([#6182](https://github.com/yschimke/compose-ai-tools/issues/6182)) ([abd49e8](https://github.com/yschimke/compose-ai-tools/commit/abd49e89531cc8b3db6f8e32ce3ea6fe9dc68af6))

## [2.70.7](https://github.com/yschimke/compose-ai-tools/compare/v2.70.6...v2.70.7) (2026-10-21)


### Bug Fixes

* refuse certificates from the CVE-2026-111943 CAs ([#6171](https://github.com/yschimke/compose-ai-tools/issues/6171)) ([94c6711](https://github.com/yschimke/compose-ai-tools/commit/94c6711c458579bfb8bf2e83f99875f2a5eb5f9b))
* render with compose-preview-daemon 3.21.4 ([#6177](https://github.com/yschimke/compose-ai-tools/issues/6177)) ([0cbfe73](https://github.com/yschimke/compose-ai-tools/commit/0cbfe73d051a0534479c90af153931a42c9fb402))


### Performance Improvements

* pass buildArgs' Starlark language flags to bazel query ([#6176](https://github.com/yschimke/compose-ai-tools/issues/6176)) ([8f2ee82](https://github.com/yschimke/compose-ai-tools/commit/8f2ee829b70070cd87d557e4ecef9c745fa0776f))

## [2.70.6](https://github.com/yschimke/compose-ai-tools/compare/v2.70.5...v2.70.6) (2026-10-20)


### Performance Improvements

* build a Bazel target's own jars first and skip one with no Preview ([#6167](https://github.com/yschimke/compose-ai-tools/issues/6167)) ([c7fca0f](https://github.com/yschimke/compose-ai-tools/commit/c7fca0f4260464e49e3c0135bf784ea4044fb055))

## [2.70.5](https://github.com/yschimke/compose-ai-tools/compare/v2.70.4...v2.70.5) (2026-10-20)


### Bug Fixes

* prepare a staged bazel --out directory again from its origin ([#6166](https://github.com/yschimke/compose-ai-tools/issues/6166)) ([92cad8e](https://github.com/yschimke/compose-ai-tools/commit/92cad8e1fed5868c31d43a2dca7ac3fcc35b9189))
* render with compose-preview-daemon 3.21.3 ([#6163](https://github.com/yschimke/compose-ai-tools/issues/6163)) ([e0cc130](https://github.com/yschimke/compose-ai-tools/commit/e0cc130d577cdda6c55dd5238599ac5161300049))


### Performance Improvements

* skip Bazel pattern matches whose package holds no preview ([#6164](https://github.com/yschimke/compose-ai-tools/issues/6164)) ([e1fa979](https://github.com/yschimke/compose-ai-tools/commit/e1fa9798407faa283296541d65c657aedcef6418))

## [2.70.4](https://github.com/yschimke/compose-ai-tools/compare/v2.70.3...v2.70.4) (2026-10-20)


### Performance Improvements

* compare kept-daemon dependency jars by FUSE content digest ([#6155](https://github.com/yschimke/compose-ai-tools/issues/6155)) ([b14f5e5](https://github.com/yschimke/compose-ai-tools/commit/b14f5e51b0501be5a2d34a0edd8494e8e07a2c04))

## [2.70.3](https://github.com/yschimke/compose-ai-tools/compare/v2.70.2...v2.70.3) (2026-10-20)


### Performance Improvements

* key bazel host-cache stamps on a FUSE content-digest xattr ([#6151](https://github.com/yschimke/compose-ai-tools/issues/6151)) ([cbfb22f](https://github.com/yschimke/compose-ai-tools/commit/cbfb22fff12e6d9606143f938c02abe839d76e27))

## [2.70.2](https://github.com/yschimke/compose-ai-tools/compare/v2.70.1...v2.70.2) (2026-10-20)


### Bug Fixes

* **deps:** update dependency ee.schimke.composeai:rc-players-bom to v2.17.0 ([#6145](https://github.com/yschimke/compose-ai-tools/issues/6145)) ([3fc8893](https://github.com/yschimke/compose-ai-tools/commit/3fc88934fda4e9c1765768276908ab6bb0eec7d1))
* **deps:** update dependency io.github.classgraph:classgraph to v4.8.199 ([#6143](https://github.com/yschimke/compose-ai-tools/issues/6143)) ([af2e9a3](https://github.com/yschimke/compose-ai-tools/commit/af2e9a370612dffbc4c4f4e1d4455ec86506be4a))
* render with compose-preview-daemon 3.21.1 ([#6148](https://github.com/yschimke/compose-ai-tools/issues/6148)) ([124a1d7](https://github.com/yschimke/compose-ai-tools/commit/124a1d74710c2f533961fdb0771fd8507a4ac36c))

## [2.70.1](https://github.com/yschimke/compose-ai-tools/compare/v2.70.0...v2.70.1) (2026-10-20)


### Performance Improvements

* reuse classpath pruning, jar hashes and discovery across warm bazel renders ([#6141](https://github.com/yschimke/compose-ai-tools/issues/6141)) ([30f544b](https://github.com/yschimke/compose-ai-tools/commit/30f544b850d1844253690b1f9fe941e48b313768))

## [2.70.0](https://github.com/yschimke/compose-ai-tools/compare/v2.69.3...v2.70.0) (2026-10-19)


### Features

* report the daemon's sandbox boot while initialize waits on it ([#6137](https://github.com/yschimke/compose-ai-tools/issues/6137)) ([e177c08](https://github.com/yschimke/compose-ai-tools/commit/e177c0823b935760463e7fd2686bd64c2ff71831))

## [2.69.3](https://github.com/yschimke/compose-ai-tools/compare/v2.69.2...v2.69.3) (2026-10-19)


### Bug Fixes

* **deps:** update dependency ee.schimke.composeai:compose-preview-contracts-bom to v3.37.0 ([#6134](https://github.com/yschimke/compose-ai-tools/issues/6134)) ([6a9a756](https://github.com/yschimke/compose-ai-tools/commit/6a9a756b937564a8327e378a31bc9706bafbfc10))
* render with compose-preview-daemon 3.20.1 ([#6132](https://github.com/yschimke/compose-ai-tools/issues/6132)) ([763be93](https://github.com/yschimke/compose-ai-tools/commit/763be936e9d92c32b9a0358b570b6d669d4f5194))

## [2.69.2](https://github.com/yschimke/compose-ai-tools/compare/v2.69.1...v2.69.2) (2026-10-19)


### Bug Fixes

* serve's bundle daemon widens the app's R classes with the daemon's fields ([#6128](https://github.com/yschimke/compose-ai-tools/issues/6128)) ([d303ff2](https://github.com/yschimke/compose-ai-tools/commit/d303ff2065264e004565dd57515bbf12ffa59452))

## [2.69.1](https://github.com/yschimke/compose-ai-tools/compare/v2.69.0...v2.69.1) (2026-10-19)


### Bug Fixes

* **android:** widen the app's R classes with the renderer's fields ([#6125](https://github.com/yschimke/compose-ai-tools/issues/6125)) ([481ff7f](https://github.com/yschimke/compose-ai-tools/commit/481ff7fa57b560d2c09da5e9696ba990e6658f50))
* bazel --output names every preview once across targets, and --function selects everywhere ([#6124](https://github.com/yschimke/compose-ai-tools/issues/6124)) ([ed51386](https://github.com/yschimke/compose-ai-tools/commit/ed51386d998f379a655bcab1087689bc470b9794))
* bazel CLI output placement, --function, --help and race-free aspect install ([#6121](https://github.com/yschimke/compose-ai-tools/issues/6121)) ([752e8e5](https://github.com/yschimke/compose-ai-tools/commit/752e8e587348531512b91b009669e1c615b1afdd))
* Bazel daemon descriptors name protocol 2 and boot a pool in the background ([#6122](https://github.com/yschimke/compose-ai-tools/issues/6122)) ([7b8d63e](https://github.com/yschimke/compose-ai-tools/commit/7b8d63e49c8b25ee8fd887fc8c793134dc0f8e4b))
* bazel daemon stop returns once the daemon has gone ([#6123](https://github.com/yschimke/compose-ai-tools/issues/6123)) ([499a069](https://github.com/yschimke/compose-ai-tools/commit/499a069ccf30b76fe5a8ba60b74d58103b54cc5e))
* bundle the rules_compose_preview 0.1.0-rc.16 Android aspect ([#6127](https://github.com/yschimke/compose-ai-tools/issues/6127)) ([5884a9b](https://github.com/yschimke/compose-ai-tools/commit/5884a9b4354e13680343e22f45193d008a96f3fb))
* render with compose-preview-daemon 3.20.0 ([#6126](https://github.com/yschimke/compose-ai-tools/issues/6126)) ([8ccb29e](https://github.com/yschimke/compose-ai-tools/commit/8ccb29e552e76b68f08ebe4ade1e6d9c981d49ad))


### Performance Improvements

* scan runtime jars in parallel and stop at the first deciding entry ([#6118](https://github.com/yschimke/compose-ai-tools/issues/6118)) ([9d0b081](https://github.com/yschimke/compose-ai-tools/commit/9d0b0814286e6d6787122f62bcdddb19f9a025ff))

## [2.69.0](https://github.com/yschimke/compose-ai-tools/compare/v2.68.8...v2.69.0) (2026-10-19)


### Features

* keep a warm Bazel render daemon across runs with --keep-daemon ([#6108](https://github.com/yschimke/compose-ai-tools/issues/6108)) ([84eb8d8](https://github.com/yschimke/compose-ai-tools/commit/84eb8d852e0a194bd39359f1d12182c705a704d2))

## [2.68.8](https://github.com/yschimke/compose-ai-tools/compare/v2.68.7...v2.68.8) (2026-10-19)


### Performance Improvements

* skip post-capture data products for a one-shot Bazel render ([#6105](https://github.com/yschimke/compose-ai-tools/issues/6105)) ([249d058](https://github.com/yschimke/compose-ai-tools/commit/249d058e024753d7b24a3bcbac8b94b9a4c58198))

## [2.68.7](https://github.com/yschimke/compose-ai-tools/compare/v2.68.6...v2.68.7) (2026-10-19)


### Bug Fixes

* **deps:** update compose-preview-daemon to 3.18.9 ([#6103](https://github.com/yschimke/compose-ai-tools/issues/6103)) ([8cbd1e9](https://github.com/yschimke/compose-ai-tools/commit/8cbd1e9b6121bd4c8f541f9cdc87ccf1bf55eb24))
* **deps:** update dependency ee.schimke.composeai:rc-players-bom to v2.16.1 ([#6097](https://github.com/yschimke/compose-ai-tools/issues/6097)) ([d6d6e78](https://github.com/yschimke/compose-ai-tools/commit/d6d6e78926f2007d6e7def098f7b6de842776235))
* **deps:** update dependency io.github.classgraph:classgraph to v4.8.198 ([#6099](https://github.com/yschimke/compose-ai-tools/issues/6099)) ([26d702a](https://github.com/yschimke/compose-ai-tools/commit/26d702a49dda0c58d44cd06a8f325e52828842e7))
* frame named override cache keys unambiguously ([#6102](https://github.com/yschimke/compose-ai-tools/issues/6102)) ([aabfb07](https://github.com/yschimke/compose-ai-tools/commit/aabfb07047e6f30f9c0f33ab38814b0b968df3a3))

## [2.68.6](https://github.com/yschimke/compose-ai-tools/compare/v2.68.5...v2.68.6) (2026-10-18)


### Bug Fixes

* read pinAppClock prefixes lazily in composePreviewRender ([#6093](https://github.com/yschimke/compose-ai-tools/issues/6093)) ([3aa8bdc](https://github.com/yschimke/compose-ai-tools/commit/3aa8bdc8bb519d304a3fa2f8338f5fb3518349fe))

## [2.68.5](https://github.com/yschimke/compose-ai-tools/compare/v2.68.4...v2.68.5) (2026-10-18)


### Bug Fixes

* **bazel:** limit the workspace fallback to source-file fields ([#6090](https://github.com/yschimke/compose-ai-tools/issues/6090)) ([cf09282](https://github.com/yschimke/compose-ai-tools/commit/cf0928243247b4854c065ca6cd4caa54a7dd5ee7))
* **bazel:** resolve the link script from the workspace when the execution root lacks it ([#6088](https://github.com/yschimke/compose-ai-tools/issues/6088)) ([f951325](https://github.com/yschimke/compose-ai-tools/commit/f9513254e8a5c325cda135ea0200abe0021b4990))
* **deps:** update compose-preview-daemon to 3.18.8 ([#6091](https://github.com/yschimke/compose-ai-tools/issues/6091)) ([9407ad0](https://github.com/yschimke/compose-ai-tools/commit/9407ad04af446d46a660545a3f4570b8bcf74a31))
* **deps:** update dependency @design-parity/export-driver to v1.16.1 ([#6086](https://github.com/yschimke/compose-ai-tools/issues/6086)) ([e0c36e4](https://github.com/yschimke/compose-ai-tools/commit/e0c36e419fdc583337d1068003408b4a405bd15e))
* **deps:** update dependency ee.schimke.composeai:compose-preview-contracts-bom to v3.36.0 ([#6082](https://github.com/yschimke/compose-ai-tools/issues/6082)) ([a839fc3](https://github.com/yschimke/compose-ai-tools/commit/a839fc309f29edeba0945d36bb7e303f57953811))
* **deps:** update dependency ee.schimke.composeai:compose-preview-daemon-bom to v3.18.7 ([#6022](https://github.com/yschimke/compose-ai-tools/issues/6022)) ([d9c513b](https://github.com/yschimke/compose-ai-tools/commit/d9c513b9562bed3ec753e6edbd2f7962d61de420))
* **deps:** update dependency ee.schimke.composeai:rc-players-bom to v2.14.0 ([#6075](https://github.com/yschimke/compose-ai-tools/issues/6075)) ([f942a0c](https://github.com/yschimke/compose-ai-tools/commit/f942a0cac22788feb309f82ce581bad2353ac21b))
* **deps:** update dependency ee.schimke.composeai:rc-players-bom to v2.16.0 ([#6087](https://github.com/yschimke/compose-ai-tools/issues/6087)) ([c38abc4](https://github.com/yschimke/compose-ai-tools/commit/c38abc433abced79b7fd646133922758eb34cc12))
* **deps:** update dependency org.jmdns:jmdns to v3.6.4 ([#6083](https://github.com/yschimke/compose-ai-tools/issues/6083)) ([4a6e841](https://github.com/yschimke/compose-ai-tools/commit/4a6e84123228298756f2c421acca70ae4a0e0d54))
* **render-host:** preserve dimensions and settle desktop playground stills ([#6084](https://github.com/yschimke/compose-ai-tools/issues/6084)) ([4add234](https://github.com/yschimke/compose-ai-tools/commit/4add2341a62ef22fc40e56f8bbc7cd6aeaf4ab0c))


### Performance Improvements

* **bazel:** boot only as many sandboxes as a one-shot render needs ([#6089](https://github.com/yschimke/compose-ai-tools/issues/6089)) ([458f4cf](https://github.com/yschimke/compose-ai-tools/commit/458f4cf88c7277db7b0955da4a45d32a5158e720))

## [2.68.4](https://github.com/yschimke/compose-ai-tools/compare/v2.68.3...v2.68.4) (2026-10-17)


### Performance Improvements

* **bazel:** leave empty and superseded R jars off the render classpath ([#6077](https://github.com/yschimke/compose-ai-tools/issues/6077)) ([24b09bf](https://github.com/yschimke/compose-ai-tools/commit/24b09bf1091660bdde94c215e8b893368140348f))

## [2.68.3](https://github.com/yschimke/compose-ai-tools/compare/v2.68.2...v2.68.3) (2026-10-17)


### Bug Fixes

* **bazel:** link every AAR's package with final IDs ([#6073](https://github.com/yschimke/compose-ai-tools/issues/6073)) ([d7c3649](https://github.com/yschimke/compose-ai-tools/commit/d7c3649bac4ef27e0b5e4f47e82ec1dec69594bd))

## [2.68.2](https://github.com/yschimke/compose-ai-tools/compare/v2.68.1...v2.68.2) (2026-10-17)


### Bug Fixes

* **bazel:** install BUILD and an executable link.sh, and report build progress ([#6068](https://github.com/yschimke/compose-ai-tools/issues/6068)) ([66ef8bd](https://github.com/yschimke/compose-ai-tools/commit/66ef8bd84549f498b87b8ac9532747c8f7f1fbfa))
* **bazel:** treat a hand-edited BUILD.bazel as a conflict, not a silent leftover ([#6071](https://github.com/yschimke/compose-ai-tools/issues/6071)) ([7545d6a](https://github.com/yschimke/compose-ai-tools/commit/7545d6ab3e03d3f9d4e5d36c03a58c2103bdc83c))
* **deps:** update compose-preview-daemon to 3.18.6 ([#6072](https://github.com/yschimke/compose-ai-tools/issues/6072)) ([e533992](https://github.com/yschimke/compose-ai-tools/commit/e5339921791c72756e783edf4a14e45c3acc4e07))

## [2.68.1](https://github.com/yschimke/compose-ai-tools/compare/v2.68.0...v2.68.1) (2026-10-17)


### Bug Fixes

* **bazel:** keep unconfigured selections JVM-only without a loadable Android aspect ([#6065](https://github.com/yschimke/compose-ai-tools/issues/6065)) ([0d7d0cd](https://github.com/yschimke/compose-ai-tools/commit/0d7d0cd9b90df4ed7f3d970ac85400bbac82b078))

## [2.68.0](https://github.com/yschimke/compose-ai-tools/compare/v2.67.0...v2.68.0) (2026-10-17)


### Features

* **bazel:** pick the Android aspect for android_library targets ([#6063](https://github.com/yschimke/compose-ai-tools/issues/6063)) ([160d0cf](https://github.com/yschimke/compose-ai-tools/commit/160d0cfbf5d28d438770b3f3df1fc66551aed550))

## [2.67.0](https://github.com/yschimke/compose-ai-tools/compare/v2.66.0...v2.67.0) (2026-10-16)


### Features

* **cli:** render Buck2 android_library previews ([#6061](https://github.com/yschimke/compose-ai-tools/issues/6061)) ([b7beaaa](https://github.com/yschimke/compose-ai-tools/commit/b7beaaa03b1f8bfc554018dd21764a777934260e))
* **ui-builder:** frame.previews in the catalog policy schema ([#6049](https://github.com/yschimke/compose-ai-tools/issues/6049)) ([80676a3](https://github.com/yschimke/compose-ai-tools/commit/80676a31f76ea64e2ca03067d3f50d785f40f9dc))


### Bug Fixes

* **deps:** update dependency @design-parity/export-driver to v1.16.0 ([#6059](https://github.com/yschimke/compose-ai-tools/issues/6059)) ([a42b7ad](https://github.com/yschimke/compose-ai-tools/commit/a42b7add547c29c736312947f4c6b49d770501ea))
* **deps:** update dependency ee.schimke.composeai:rc-players-bom to v2.13.1 ([#6057](https://github.com/yschimke/compose-ai-tools/issues/6057)) ([48b892e](https://github.com/yschimke/compose-ai-tools/commit/48b892e0f0e265d9832cd5eca0a16302262a967d))

## [2.66.0](https://github.com/yschimke/compose-ai-tools/compare/v2.65.0...v2.66.0) (2026-10-16)


### Features

* **cli:** bundle the Android Bazel aspect and fit long java commands ([#6054](https://github.com/yschimke/compose-ai-tools/issues/6054)) ([c6a4f3f](https://github.com/yschimke/compose-ai-tools/commit/c6a4f3f82d5b7cb7ec6ae91767b7122137e1cc23))


### Bug Fixes

* **cli:** bundle the rc.13 Android aspect and consume daemon 3.18.5 ([#6056](https://github.com/yschimke/compose-ai-tools/issues/6056)) ([15b0625](https://github.com/yschimke/compose-ai-tools/commit/15b0625b1f29d7d0cdbd79663c11c7db7eb7532c))

## [2.65.0](https://github.com/yschimke/compose-ai-tools/compare/v2.64.5...v2.65.0) (2026-10-16)


### Features

* **cli:** render previews from Buck2 projects through a BXL script ([#6050](https://github.com/yschimke/compose-ai-tools/issues/6050)) ([c4968e4](https://github.com/yschimke/compose-ai-tools/commit/c4968e43373d9e281b6fef43f9f8b4fd6b112b63))

## [2.64.5](https://github.com/yschimke/compose-ai-tools/compare/v2.64.4...v2.64.5) (2026-10-16)


### Bug Fixes

* **deps:** consume compose-preview-daemon 3.18.4 ([#6046](https://github.com/yschimke/compose-ai-tools/issues/6046)) ([0ab7a89](https://github.com/yschimke/compose-ai-tools/commit/0ab7a897ad21bbabcadbb516e76cb3912e013c6e))

## [2.64.4](https://github.com/yschimke/compose-ai-tools/compare/v2.64.3...v2.64.4) (2026-10-16)


### Bug Fixes

* **bazel:** pin Wear Compose's clock by default and render against the target's android.jar ([#6044](https://github.com/yschimke/compose-ai-tools/issues/6044)) ([05afd9e](https://github.com/yschimke/compose-ai-tools/commit/05afd9e9555b56ff25a93973b9b1be7ab28c00ff))
* **deps:** consume compose-preview-daemon 3.18.2 ([#6041](https://github.com/yschimke/compose-ai-tools/issues/6041)) ([53c169b](https://github.com/yschimke/compose-ai-tools/commit/53c169b6c4dfddc162f49c0a2d49e3296b2a5842))
* **deps:** consume compose-preview-daemon 3.18.3 ([#6045](https://github.com/yschimke/compose-ai-tools/issues/6045)) ([c208848](https://github.com/yschimke/compose-ai-tools/commit/c208848cda4fdf2f16155313e1b640b7629fe3cf))
* **deps:** update dependency ee.schimke.composeai:rc-players-bom to v2.13.0 ([#6042](https://github.com/yschimke/compose-ai-tools/issues/6042)) ([9e021e2](https://github.com/yschimke/compose-ai-tools/commit/9e021e20ebeadd12e8d5dc8e3142d3c84f02eb33))

## [2.64.3](https://github.com/yschimke/compose-ai-tools/compare/v2.64.2...v2.64.3) (2026-10-16)


### Bug Fixes

* reference an Android Bazel bundle's AAR dependencies by coordinate instead of embedding them ([#6037](https://github.com/yschimke/compose-ai-tools/issues/6037)) ([8c90c5d](https://github.com/yschimke/compose-ai-tools/commit/8c90c5d452ddf229291fa13b3f91e3072bf0f1b6))

## [2.64.2](https://github.com/yschimke/compose-ai-tools/compare/v2.64.1...v2.64.2) (2026-10-16)


### Bug Fixes

* **deps:** consume compose-preview-daemon 3.18.1 ([#6033](https://github.com/yschimke/compose-ai-tools/issues/6033)) ([ed7ad0c](https://github.com/yschimke/compose-ai-tools/commit/ed7ad0c81bcb11163cff0213391b232c644c5c5e))

## [2.64.1](https://github.com/yschimke/compose-ai-tools/compare/v2.64.0...v2.64.1) (2026-10-15)


### Bug Fixes

* apply a forced --app-compose mode when the renderer has no selection class ([#6031](https://github.com/yschimke/compose-ai-tools/issues/6031)) ([65f9274](https://github.com/yschimke/compose-ai-tools/commit/65f9274508f9c96a73d22659ad4b870a33f9bff0))
* render offline Android previews on a provisioned SDK and report why a render failed ([#6028](https://github.com/yschimke/compose-ai-tools/issues/6028)) ([c6d7e45](https://github.com/yschimke/compose-ai-tools/commit/c6d7e4528e8e74680d0a797f5a1420988105c044))
* run the renderer's Compose in a one-shot Android render unless the app's is newer ([#6030](https://github.com/yschimke/compose-ai-tools/issues/6030)) ([fef3c43](https://github.com/yschimke/compose-ai-tools/commit/fef3c4333c7c3e7ed8e9e79acdae05e335e8162f))

## [2.64.0](https://github.com/yschimke/compose-ai-tools/compare/v2.63.0...v2.64.0) (2026-10-15)


### Features

* render Android Bazel bundles offline for rules_compose_preview ([#6023](https://github.com/yschimke/compose-ai-tools/issues/6023)) ([399ed11](https://github.com/yschimke/compose-ai-tools/commit/399ed1139e9b64be674de79186b9576d9c62ce04))


### Bug Fixes

* refuse Bazel artifacts whose schema and android block disagree ([#6025](https://github.com/yschimke/compose-ai-tools/issues/6025)) ([aacfefe](https://github.com/yschimke/compose-ai-tools/commit/aacfefe28ed0f45fc26ff91e93fdcbad80f9d581))
* resolve a Bazel bundle's coordinates from the build's own jars by content ([#6027](https://github.com/yschimke/compose-ai-tools/issues/6027)) ([8c67a12](https://github.com/yschimke/compose-ai-tools/commit/8c67a129ca8abbd1d666a1ceceb43a4711c23a24))

## [2.63.0](https://github.com/yschimke/compose-ai-tools/compare/v2.62.0...v2.63.0) (2026-10-15)


### Features

* **bundle:** configurable dependency policy for Bazel bundles ([#6017](https://github.com/yschimke/compose-ai-tools/issues/6017)) ([9a2f011](https://github.com/yschimke/compose-ai-tools/commit/9a2f011c6ff1c3f992466596f5ea9f66d552367a))
* pin the wall clock the app's own code reads in Android renders ([#6020](https://github.com/yschimke/compose-ai-tools/issues/6020)) ([7bbebec](https://github.com/yschimke/compose-ai-tools/commit/7bbebec0460f9f649f7131939195ce09057c928b))


### Bug Fixes

* a Bazel Android target's compileSdk comes from android.jar itself when nothing else names it ([#6014](https://github.com/yschimke/compose-ai-tools/issues/6014)) ([7db9de0](https://github.com/yschimke/compose-ai-tools/commit/7db9de01a20d9c889c779274b5f610a399df3ec6))
* androidCompileSdk also applies to imported Bazel artifacts ([#6015](https://github.com/yschimke/compose-ai-tools/issues/6015)) ([becf36e](https://github.com/yschimke/compose-ai-tools/commit/becf36e04d5fa31483d7a3f4e38625ac32468b6f))
* **bundle:** fall back to the other Maven repository instead of routing bare Android groups ([#6019](https://github.com/yschimke/compose-ai-tools/issues/6019)) ([9ec014e](https://github.com/yschimke/compose-ai-tools/commit/9ec014e5d4fcd9e2e49f5bde0c8eb89c7cf2919f))
* **bundle:** keep snapshots out of closest-released and route bare Android groups to Google Maven ([#6018](https://github.com/yschimke/compose-ai-tools/issues/6018)) ([f4fd035](https://github.com/yschimke/compose-ai-tools/commit/f4fd03515749ebf25c3ba784e6627db5c1414e5c))
* **deps:** update dependency ee.schimke.composeai:compose-preview-contracts-bom to v3.35.0 ([#5825](https://github.com/yschimke/compose-ai-tools/issues/5825)) ([d8a09b4](https://github.com/yschimke/compose-ai-tools/commit/d8a09b4ef937f92dc05321c1a8f5e2fba2720c61))
* **deps:** update dependency org.checkerframework:checker-qual to v4.3.1 ([#6021](https://github.com/yschimke/compose-ai-tools/issues/6021)) ([5c21817](https://github.com/yschimke/compose-ai-tools/commit/5c218173fff17524dc7841c759d77d44eecff509))
* **plugin:** keep declared themes' catalog-token sidecars when pruning stale renders ([#6006](https://github.com/yschimke/compose-ai-tools/issues/6006)) ([292ad07](https://github.com/yschimke/compose-ai-tools/commit/292ad07fef53739abea842056e0bd2d2f9a4bb36))

## [2.62.0](https://github.com/yschimke/compose-ai-tools/compare/v2.61.2...v2.62.0) (2026-10-15)


### Features

* COMPOSE_PREVIEW_NO_NETWORK refuses every outbound path for closed-source repositories ([#6002](https://github.com/yschimke/compose-ai-tools/issues/6002)) ([20a80f5](https://github.com/yschimke/compose-ai-tools/commit/20a80f551dc9752ade26b5d8b69995551a7b7e47))
* compose-preview provision pre-fetches offline render dependencies; Bazel Android renders on the target's compileSdk ([#6005](https://github.com/yschimke/compose-ai-tools/issues/6005)) ([673d09b](https://github.com/yschimke/compose-ai-tools/commit/673d09b3029462c29963a1b65a70d2c6e2fff07f))


### Bug Fixes

* close three gaps in COMPOSE_PREVIEW_NO_NETWORK ([#6004](https://github.com/yschimke/compose-ai-tools/issues/6004)) ([c221880](https://github.com/yschimke/compose-ai-tools/commit/c2218807bf9560bfdc2591a24b4a3b3a1dda5e54))
* offline bundle resolution finds Gradle-cached aars under their variant file name ([#6008](https://github.com/yschimke/compose-ai-tools/issues/6008)) ([c90c762](https://github.com/yschimke/compose-ai-tools/commit/c90c762066364ec84a6d04dd7a3dab7fabe76446))
* pin the Bazel Android launcher to the JVM its SDK was clamped for; reject an empty --android-sdk ([#6009](https://github.com/yschimke/compose-ai-tools/issues/6009)) ([2ee14ab](https://github.com/yschimke/compose-ai-tools/commit/2ee14abe42539585e7c796df820678c99154f9fc))
* provision rejects every valueless --android-sdk, not only an all-empty set ([#6011](https://github.com/yschimke/compose-ai-tools/issues/6011)) ([fdc92c5](https://github.com/yschimke/compose-ai-tools/commit/fdc92c5d412059da9a6a6ab02b2f950e624a4381))
* variant-named Gradle cache lookups skip classifier artifacts; the viewer's resolver gets both offline fixes ([#6010](https://github.com/yschimke/compose-ai-tools/issues/6010)) ([863949e](https://github.com/yschimke/compose-ai-tools/commit/863949e5ca107549a55ce66632b5b8db55d624a7))

## [2.61.2](https://github.com/yschimke/compose-ai-tools/compare/v2.61.1...v2.61.2) (2026-10-15)


### Bug Fixes

* **deps:** bump compose-preview-daemon to 3.17.1 so daemon passes run at the consumer's SDK ([#6000](https://github.com/yschimke/compose-ai-tools/issues/6000)) ([d8d9f21](https://github.com/yschimke/compose-ai-tools/commit/d8d9f215c97bc41693ec32502981e225bda03e12))
* **deps:** update kotlin to v2.4.21 ([#5996](https://github.com/yschimke/compose-ai-tools/issues/5996)) ([dab6c2e](https://github.com/yschimke/compose-ai-tools/commit/dab6c2e5aad194d594d18102827b4ae751d10ee3))
* pass the resolved Robolectric SDK to the daemon's sandbox ([#5999](https://github.com/yschimke/compose-ai-tools/issues/5999)) ([3a25c43](https://github.com/yschimke/compose-ai-tools/commit/3a25c438385f4c27662e59830cad4bd9df0750b5))

## [2.61.1](https://github.com/yschimke/compose-ai-tools/compare/v2.61.0...v2.61.1) (2026-10-15)


### Bug Fixes

* **deps:** bump compose-preview-daemon to 3.17.0 for API 37 daemon renders ([#5994](https://github.com/yschimke/compose-ai-tools/issues/5994)) ([426a5ef](https://github.com/yschimke/compose-ai-tools/commit/426a5ef5d701fae910de973fc911cb02b64dd7b7))

## [2.61.0](https://github.com/yschimke/compose-ai-tools/compare/v2.60.1...v2.61.0) (2026-10-15)


### Features

* **bazel:** opt-in merge of several Android targets into one module on one linked resource APK ([#5988](https://github.com/yschimke/compose-ai-tools/issues/5988)) ([eef2b0f](https://github.com/yschimke/compose-ai-tools/commit/eef2b0fec202950e5af0800bab4500f9aa52c464))

## [2.60.1](https://github.com/yschimke/compose-ai-tools/compare/v2.60.0...v2.60.1) (2026-10-15)


### Bug Fixes

* publish bundle-producer's preview-discovery dependency with a version ([#5981](https://github.com/yschimke/compose-ai-tools/issues/5981)) ([f48dce3](https://github.com/yschimke/compose-ai-tools/commit/f48dce326a5cd0857d620668ea01c635dab4df70))

## [2.60.0](https://github.com/yschimke/compose-ai-tools/compare/v2.59.0...v2.60.0) (2026-10-14)


### Features

* add `bundle prepare` to unpack a bundle into a daemon workspace ([#5975](https://github.com/yschimke/compose-ai-tools/issues/5975)) ([b8d5f79](https://github.com/yschimke/compose-ai-tools/commit/b8d5f79da14ef45da817e39ad77eabeeb8ae4db5))
* **bazel:** browse and serve --discover in Bazel workspaces ([#5974](https://github.com/yschimke/compose-ai-tools/issues/5974)) ([dac5fe5](https://github.com/yschimke/compose-ai-tools/commit/dac5fe55565ebdeb04067276d0f8b53fdd4948bb))
* reload a preview session's classes after an edit ([#5979](https://github.com/yschimke/compose-ai-tools/issues/5979)) ([ff64af4](https://github.com/yschimke/compose-ai-tools/commit/ff64af4c9146f0a0dbc0268a2902e2018b61e706))


### Bug Fixes

* **deps:** update androidx-wear to v1.7.1 ([#5967](https://github.com/yschimke/compose-ai-tools/issues/5967)) ([fde5e3f](https://github.com/yschimke/compose-ai-tools/commit/fde5e3fce78152929d50b40ba13e64f49672eb48))
* **deps:** update dependency @design-parity/export-driver to v1.15.0 ([#5973](https://github.com/yschimke/compose-ai-tools/issues/5973)) ([c4f7d66](https://github.com/yschimke/compose-ai-tools/commit/c4f7d66a20de63d8649821cf798a7d7168e3b5aa))
* **deps:** update dependency androidx.collection:collection to v1.7.0 ([#5970](https://github.com/yschimke/compose-ai-tools/issues/5970)) ([4fd0c6b](https://github.com/yschimke/compose-ai-tools/commit/4fd0c6b53947acc70c64614cf2979cdfa4462788))
* **deps:** update dependency androidx.compose.material3:material3 to v1.5.0-beta01 ([#5968](https://github.com/yschimke/compose-ai-tools/issues/5968)) ([69bc417](https://github.com/yschimke/compose-ai-tools/commit/69bc417fcd14dff47246c56a3b00ec54a4f0be59))
* **deps:** update dependency ee.schimke.composeai:compose-preview-daemon-bom to v3.16.2 ([#5949](https://github.com/yschimke/compose-ai-tools/issues/5949)) ([dda2a36](https://github.com/yschimke/compose-ai-tools/commit/dda2a36e7d8aee13ba10f22697161251f86c3603))
* **deps:** update dependency org.gradle:gradle-tooling-api to v9.8.1 ([#5969](https://github.com/yschimke/compose-ai-tools/issues/5969)) ([14f6e53](https://github.com/yschimke/compose-ai-tools/commit/14f6e5301dd2656214393b266d3b49cbc651ad61))
* land the review fixes that missed [#5975](https://github.com/yschimke/compose-ai-tools/issues/5975) and [#5977](https://github.com/yschimke/compose-ai-tools/issues/5977) ([#5978](https://github.com/yschimke/compose-ai-tools/issues/5978)) ([783417a](https://github.com/yschimke/compose-ai-tools/commit/783417a776e6505d13a2842eb2a480ca43216711))
* **plugin:** resolve theme-pin at the version it is published at ([#5976](https://github.com/yschimke/compose-ai-tools/issues/5976)) ([91852aa](https://github.com/yschimke/compose-ai-tools/commit/91852aaeecbe98eded404ac17eb6fd3fb3b4213b))

## [2.59.0](https://github.com/yschimke/compose-ai-tools/compare/v2.58.0...v2.59.0) (2026-10-14)


### Features

* **bazel:** bundle Android Bazel targets as backend="android" bundles ([#5966](https://github.com/yschimke/compose-ai-tools/issues/5966)) ([ca5da5c](https://github.com/yschimke/compose-ai-tools/commit/ca5da5cc27bac1158686c37689085d355d200c19))
* **bazel:** render Android Bazel targets on the Robolectric daemon ([#5965](https://github.com/yschimke/compose-ai-tools/issues/5965)) ([4ca7f55](https://github.com/yschimke/compose-ai-tools/commit/4ca7f55d67acb307192a7aaa2259ece4e4b4f20d))


### Bug Fixes

* **bazel:** portable driver defaults for Bazel-family tools ([#5961](https://github.com/yschimke/compose-ai-tools/issues/5961)) ([6a1217d](https://github.com/yschimke/compose-ai-tools/commit/6a1217d658ef50b3d16cbadb7f9587f20ce4d820))
* **bazel:** report the build command before target discovery runs it ([#5963](https://github.com/yschimke/compose-ai-tools/issues/5963)) ([7c7232b](https://github.com/yschimke/compose-ai-tools/commit/7c7232b22825f6a13da02748a09ae06cf22ac831))
* **deps:** update dependency io.github.classgraph:classgraph to v4.8.197 ([#5964](https://github.com/yschimke/compose-ai-tools/issues/5964)) ([975ba9d](https://github.com/yschimke/compose-ai-tools/commit/975ba9d01e18997322c896c08b3c5f399e0714a7))

## [2.58.0](https://github.com/yschimke/compose-ai-tools/compare/v2.57.0...v2.58.0) (2026-10-13)


### Features

* prepare source bundles without renderer dependencies ([#5953](https://github.com/yschimke/compose-ai-tools/issues/5953)) ([93ab0f7](https://github.com/yschimke/compose-ai-tools/commit/93ab0f7652ef5d4784ff0208900c823f68eea219))
* reuse built Bazel captures for single-target workflows ([#5950](https://github.com/yschimke/compose-ai-tools/issues/5950)) ([02ebd2a](https://github.com/yschimke/compose-ai-tools/commit/02ebd2a86a46426ce84c29ae37c0dc3a903d2dcc))
* **ui-builder:** publish a catalog's new-design description and primary flag ([#5955](https://github.com/yschimke/compose-ai-tools/issues/5955)) ([f175f92](https://github.com/yschimke/compose-ai-tools/commit/f175f922bb926e3395a1a0cdb686704ba72ba205))

## [2.57.0](https://github.com/yschimke/compose-ai-tools/compare/v2.56.0...v2.57.0) (2026-10-13)


### Features

* support Bazel Compose previews and runnable Maven bundles ([#5947](https://github.com/yschimke/compose-ai-tools/issues/5947)) ([a4e5ce1](https://github.com/yschimke/compose-ai-tools/commit/a4e5ce1d9680647b3117d51196176503180cbe2f))


### Bug Fixes

* **deps:** build on rc-players 2.11.0 for the CMP player's CanvasContent sizing ([#5936](https://github.com/yschimke/compose-ai-tools/issues/5936)) ([a90cabb](https://github.com/yschimke/compose-ai-tools/commit/a90cabb0dd1df469fd9ad0b1ee8de137ccf9d537))
* **deps:** update dependency ee.schimke.composeai:rc-players-bom to v2.11.0 ([#5938](https://github.com/yschimke/compose-ai-tools/issues/5938)) ([90f4a93](https://github.com/yschimke/compose-ai-tools/commit/90f4a93ebe2c96ea754ad320ba9621ffaeb05e4e))
* **deps:** update dependency org.jetbrains.skiko:skiko-awt to v0.153.0 ([#5944](https://github.com/yschimke/compose-ai-tools/issues/5944)) ([29b763b](https://github.com/yschimke/compose-ai-tools/commit/29b763be83a57d7004a29a204e0c3a92ebaedd56))
* **deps:** use daemon 3.16.1 for visible-font export auditing ([#5948](https://github.com/yschimke/compose-ai-tools/issues/5948)) ([9366c83](https://github.com/yschimke/compose-ai-tools/commit/9366c83340190e9cef2d6f8e7618461fec59ab8b))
* **preview-discovery:** compile the shared interfaces with JVM default methods ([#5935](https://github.com/yschimke/compose-ai-tools/issues/5935)) ([4f6e225](https://github.com/yschimke/compose-ai-tools/commit/4f6e22594ac77f753b37c1dd24377b3ba1c203e6))
* **release:** dispatch the required build checks on release PRs ([#5943](https://github.com/yschimke/compose-ai-tools/issues/5943)) ([778711b](https://github.com/yschimke/compose-ai-tools/commit/778711b55ff75a5d4060276316a845d5b5e7e666))

## [2.56.0](https://github.com/yschimke/compose-ai-tools/compare/v2.55.0...v2.56.0) (2026-10-12)


### Features

* **cli:** launch the MCP server from compose-preview-mcp releases ([#5929](https://github.com/yschimke/compose-ai-tools/issues/5929)) ([adff9f0](https://github.com/yschimke/compose-ai-tools/commit/adff9f0567053736c96ffea22ef468358ff10d7d))


### Bug Fixes

* **install:** wait out the release-publication window before failing ([#5931](https://github.com/yschimke/compose-ai-tools/issues/5931)) ([dd302d2](https://github.com/yschimke/compose-ai-tools/commit/dd302d2df4be502d98cfe264707454ab613654db))

## [2.55.0](https://github.com/yschimke/compose-ai-tools/compare/v2.54.0...v2.55.0) (2026-10-12)


### Features

* check widgets at 1.24x (Wear) and 1.5x (mobile) font scale ([#5920](https://github.com/yschimke/compose-ai-tools/issues/5920)) ([6ce02e7](https://github.com/yschimke/compose-ai-tools/commit/6ce02e7ec529f54757a34604e2787b151ea1a4f7))
* **ci:** reusable workflow to publish a prebuilt typed catalog ([#5915](https://github.com/yschimke/compose-ai-tools/issues/5915)) ([d122416](https://github.com/yschimke/compose-ai-tools/commit/d1224164eeec47e296a1bb92dadeb43083ae42d4))
* **render-host:** add the swift-appkit Remote Compose lane over rc-swift-render ([#5921](https://github.com/yschimke/compose-ai-tools/issues/5921)) ([9c283d9](https://github.com/yschimke/compose-ai-tools/commit/9c283d919eef7cce501e57d93609c37e04f563e7))


### Bug Fixes

* **deps:** update dependency ee.schimke.composeai:compose-preview-daemon-bom to v3.16.0 ([#5928](https://github.com/yschimke/compose-ai-tools/issues/5928)) ([7a14996](https://github.com/yschimke/compose-ai-tools/commit/7a149966ce221e7d8e96b07aac8a218bb6cd6d95))
* **deps:** update dependency ee.schimke.composeai:rc-players-bom to v2.10.0 ([#5923](https://github.com/yschimke/compose-ai-tools/issues/5923)) ([8bb4e09](https://github.com/yschimke/compose-ai-tools/commit/8bb4e090a4a55f6e55ac8224058aa2646104c128))
* **guidelines:** allow paired semantic domain colours alongside theme roles ([#5924](https://github.com/yschimke/compose-ai-tools/issues/5924)) ([6ad98dd](https://github.com/yschimke/compose-ai-tools/commit/6ad98dde9da239cd443524ca927a1eb40085acbd))
* **guidelines:** keep the comment to one line when nothing was checked ([#5926](https://github.com/yschimke/compose-ai-tools/issues/5926)) ([a1a6699](https://github.com/yschimke/compose-ai-tools/commit/a1a6699bc8e9d5eda9d6b1798e4e8be7e63c40f5))

## [2.54.0](https://github.com/yschimke/compose-ai-tools/compare/v2.53.0...v2.54.0) (2026-10-12)


### Features

* **design-artifacts:** publish a typed-adapter UI-builder catalog and its renderer ([#5917](https://github.com/yschimke/compose-ai-tools/issues/5917)) ([994dfb6](https://github.com/yschimke/compose-ai-tools/commit/994dfb61d1a0942832e8f5a7d43317b02557fa6e))
* **typed-adapters:** Long, Double, parsed text, nullable, sealed and payload-callback values ([#5914](https://github.com/yschimke/compose-ai-tools/issues/5914)) ([c71c627](https://github.com/yschimke/compose-ai-tools/commit/c71c627de9d42b308b3b023a59cd4342cf89ce39))
* **typed-adapters:** set and enumValue codecs ([#5919](https://github.com/yschimke/compose-ai-tools/issues/5919)) ([156dbd1](https://github.com/yschimke/compose-ai-tools/commit/156dbd117f9a9fed0be13a7d516f0226f7f89790))


### Performance Improvements

* **design-artifacts:** run the export driver 1.14.1, which publishes design references in parallel ([#5922](https://github.com/yschimke/compose-ai-tools/issues/5922)) ([485b19a](https://github.com/yschimke/compose-ai-tools/commit/485b19ada414723287f1feff9cb3a49051b0bebb))

## [2.53.0](https://github.com/yschimke/compose-ai-tools/compare/v2.52.0...v2.53.0) (2026-10-12)


### Features

* **screen-generator:** toggle intents and empty optional slots ([#5896](https://github.com/yschimke/compose-ai-tools/issues/5896)) ([97936b1](https://github.com/yschimke/compose-ai-tools/commit/97936b12b8cd28414c5ba92c45aa99408b4f0830))


### Bug Fixes

* **deps:** update dependency ee.schimke.composeai:compose-preview-daemon-bom to v3.15.4 ([#5913](https://github.com/yschimke/compose-ai-tools/issues/5913)) ([85e2640](https://github.com/yschimke/compose-ai-tools/commit/85e2640ea6a6bd0fe83b5ea3eb5a27a7a3c76ad7))
* **deps:** update dependency ee.schimke.composeai:rc-players-bom to v2.9.0 ([#5910](https://github.com/yschimke/compose-ai-tools/issues/5910)) ([7561f03](https://github.com/yschimke/compose-ai-tools/commit/7561f03798893724661eca7ab7f9006d8ba99ec9))
* **design-artifacts:** upload the standalone UI-builder renderer by its resolved path ([#5912](https://github.com/yschimke/compose-ai-tools/issues/5912)) ([8c59914](https://github.com/yschimke/compose-ai-tools/commit/8c599149f31c63f0bfe4b4ef3a1bc95c597eb1ae))

## [2.52.0](https://github.com/yschimke/compose-ai-tools/compare/v2.51.0...v2.52.0) (2026-10-12)


### Features

* **guidelines:** ask only some sizes of each preview, and send a shared source once ([#5882](https://github.com/yschimke/compose-ai-tools/issues/5882)) ([dcba2ad](https://github.com/yschimke/compose-ai-tools/commit/dcba2ad35c907a3f5ce9e7917d21e9446525052a))
* **screen:** a Material icon codec the host writes from its icon table ([#5891](https://github.com/yschimke/compose-ai-tools/issues/5891)) ([2abaa4a](https://github.com/yschimke/compose-ai-tools/commit/2abaa4ab8588b19d36eded19c2fd57eca168b182))
* **screen:** a screen frame writes the root's other slots into their own holes ([#5901](https://github.com/yschimke/compose-ai-tools/issues/5901)) ([5d5f7f6](https://github.com/yschimke/compose-ai-tools/commit/5d5f7f6739ed2ff9b8dd7752b07997f7d2fe3fdc))
* **screen:** generate a builtin's implementation from a typed adapter ([#5894](https://github.com/yschimke/compose-ai-tools/issues/5894)) ([3064864](https://github.com/yschimke/compose-ai-tools/commit/30648644413f9d884c39eb23f70c8310fe7324bb))
* **screen:** write a projection target's modifier links from its properties ([#5893](https://github.com/yschimke/compose-ai-tools/issues/5893)) ([2992bc9](https://github.com/yschimke/compose-ai-tools/commit/2992bc98e7c377903e3859629d2189e0328cdc73))


### Bug Fixes

* **deps:** update dependency ee.schimke.composeai:rc-players-bom to v2.8.0 ([#5902](https://github.com/yschimke/compose-ai-tools/issues/5902)) ([d2e04f0](https://github.com/yschimke/compose-ai-tools/commit/d2e04f00bbe1769b7e41812bd35d7b33ce4f1989))
* **deps:** update dependency org.checkerframework:checker-qual to v4.3.0 ([#5898](https://github.com/yschimke/compose-ai-tools/issues/5898)) ([1d6ace5](https://github.com/yschimke/compose-ai-tools/commit/1d6ace593547f7f9e7c9a2bff29e32cb5a2ac8a4))
* **deps:** update dependency org.ow2.asm:asm to v9.11 ([#5899](https://github.com/yschimke/compose-ai-tools/issues/5899)) ([b38a9a5](https://github.com/yschimke/compose-ai-tools/commit/b38a9a5b30cd9341db10b1c54466384c31adbc37))
* **deps:** update dependency org.ow2.asm:asm-commons to v9.11 ([#5900](https://github.com/yschimke/compose-ai-tools/issues/5900)) ([b8dfd74](https://github.com/yschimke/compose-ai-tools/commit/b8dfd74ee6bf04ab74199f907639791f905d2c2e))
* **screen-generator:** a components file annotates opt-ins once and frees the screen's name ([#5885](https://github.com/yschimke/compose-ai-tools/issues/5885)) ([deecd3c](https://github.com/yschimke/compose-ai-tools/commit/deecd3c05d119ee24a840d8888fb1c0704d3d824))
* **screen:** a lines matcher's rest is filled when the minimum needs it ([#5903](https://github.com/yschimke/compose-ai-tools/issues/5903)) ([3d60be0](https://github.com/yschimke/compose-ai-tools/commit/3d60be0ae925be94bda686b5b4671256ad6fc7b5))
* **screen:** generate a catalog whose only typed definitions implement builtins ([#5906](https://github.com/yschimke/compose-ai-tools/issues/5906)) ([d5fb209](https://github.com/yschimke/compose-ai-tools/commit/d5fb2096b4a01f96cd2c4fe50e845a23c50cf291))
* **screen:** match a nested type whether it is spelled with a dollar or a dot ([#5904](https://github.com/yschimke/compose-ai-tools/issues/5904)) ([46b35da](https://github.com/yschimke/compose-ai-tools/commit/46b35da43a144de65e66646554ead418e10a82aa))
* **screen:** name a scope member's scope among a projection's owners ([#5890](https://github.com/yschimke/compose-ai-tools/issues/5890)) ([9a1f885](https://github.com/yschimke/compose-ai-tools/commit/9a1f885571d4b784b15cb7fff0781063b52a9e89))
* **screen:** name the icons package as a Material icon's owner, and close its key set ([#5905](https://github.com/yschimke/compose-ai-tools/issues/5905)) ([609f21c](https://github.com/yschimke/compose-ai-tools/commit/609f21cc5af7b78fbec4f531f4020aab5da08df8))
* **screen:** write a factory call as the parameter type it is passed as ([#5886](https://github.com/yschimke/compose-ai-tools/issues/5886)) ([8cba4e7](https://github.com/yschimke/compose-ai-tools/commit/8cba4e76f20bb9ce30ece5930058519372539044))


### Performance Improvements

* **cli:** window semantics renders and split them across parallel daemons ([#5888](https://github.com/yschimke/compose-ai-tools/issues/5888)) ([62d8745](https://github.com/yschimke/compose-ai-tools/commit/62d8745c39d93e24c0177c04eecc5499957e6496))

## [2.51.0](https://github.com/yschimke/compose-ai-tools/compare/v2.50.0...v2.51.0) (2026-10-11)


### Features

* **discovery:** exclude a library overload by a parameter it adds, and admit only composables ([#5872](https://github.com/yschimke/compose-ai-tools/issues/5872)) ([5835aab](https://github.com/yschimke/compose-ai-tools/commit/5835aabcc7fcabbca839ff3e2fe4c9239c2bb6ba))
* **guidelines:** ask breadth first by composable, and predict each request's cost ([#5878](https://github.com/yschimke/compose-ai-tools/issues/5878)) ([8f484f0](https://github.com/yschimke/compose-ai-tools/commit/8f484f024e177949d0cf29a967d3cd05414dc55b))
* **screen-generator:** write a design's components alone, as internal functions ([#5883](https://github.com/yschimke/compose-ai-tools/issues/5883)) ([594c722](https://github.com/yschimke/compose-ai-tools/commit/594c72231a33a8cbddc9d15f9d864dfe4922fe5d))
* **screen:** item roles per DSL slot and properties the export refuses ([#5877](https://github.com/yschimke/compose-ai-tools/issues/5877)) ([16bca08](https://github.com/yschimke/compose-ai-tools/commit/16bca08b7a04be859b24dbfcc6efeda8cf443879))
* **screen:** pass a factory call where its return type's supertype is taken ([#5880](https://github.com/yschimke/compose-ai-tools/issues/5880)) ([58b6b3c](https://github.com/yschimke/compose-ai-tools/commit/58b6b3ca92d9fc1f22766e73bc2d0c6757e5490e))


### Bug Fixes

* **deps:** update dependency ee.schimke.composeai:compose-preview-daemon-bom to v3.15.3 ([#5870](https://github.com/yschimke/compose-ai-tools/issues/5870)) ([93ad39d](https://github.com/yschimke/compose-ai-tools/commit/93ad39dd38d7e92ccdffe8772c770bc61945b34a))
* **discovery:** carry each callable's overloads once in previews.json, not on every preview ([#5876](https://github.com/yschimke/compose-ai-tools/issues/5876)) ([2ba42f4](https://github.com/yschimke/compose-ai-tools/commit/2ba42f45836e7fdc95cbad71040034ca31a01a8b))
* **screen:** call a record through the overload that takes what the node writes ([#5874](https://github.com/yschimke/compose-ai-tools/issues/5874)) ([ff7028f](https://github.com/yschimke/compose-ai-tools/commit/ff7028fb936150df816c9dd74fbf786032cb9683))
* **screen:** resolve a projection target's overload as the generator does ([#5881](https://github.com/yschimke/compose-ai-tools/issues/5881)) ([7521b23](https://github.com/yschimke/compose-ai-tools/commit/7521b2369b0f04a5d33a7c709b2a9abb72770f6e))
* **screen:** validate a projection target's overload as the generator calls it ([#5879](https://github.com/yschimke/compose-ai-tools/issues/5879)) ([858cc46](https://github.com/yschimke/compose-ai-tools/commit/858cc46fc2ca64e967a988353da56cabf74fad33))

## [2.50.0](https://github.com/yschimke/compose-ai-tools/compare/v2.49.0...v2.50.0) (2026-10-11)


### Features

* **discovery:** discover real library composables, every overload, for typed definitions ([#5868](https://github.com/yschimke/compose-ai-tools/issues/5868)) ([95b7074](https://github.com/yschimke/compose-ai-tools/commit/95b7074b167785be365c5a1a43b3447ef5fb23a9))

## [2.49.0](https://github.com/yschimke/compose-ai-tools/compare/v2.48.0...v2.49.0) (2026-10-11)


### Features

* **screen:** let a projection target wrap a DSL slot's children in an item member ([#5864](https://github.com/yschimke/compose-ai-tools/issues/5864)) ([e0ba58f](https://github.com/yschimke/compose-ai-tools/commit/e0ba58f83fad46e0a1f2ac03d3b151ebcceeecc6))
* **screen:** write a catalog's screen-root frame around the generated root ([#5861](https://github.com/yschimke/compose-ai-tools/issues/5861)) ([6d4ca9d](https://github.com/yschimke/compose-ai-tools/commit/6d4ca9de18f5c29d0754659dd662c9397249837e))
* **ui-builder:** list and object properties for typed adapters ([#5865](https://github.com/yschimke/compose-ai-tools/issues/5865)) ([352617d](https://github.com/yschimke/compose-ai-tools/commit/352617db7a77c14eec9a48ca8906286c254f77ff))

## [2.48.0](https://github.com/yschimke/compose-ai-tools/compare/v2.47.0...v2.48.0) (2026-10-11)


### Features

* **apply:** PR-scoped guideline result cache, running spend total and a re-run gate ([#5859](https://github.com/yschimke/compose-ai-tools/issues/5859)) ([ee5ca8f](https://github.com/yschimke/compose-ai-tools/commit/ee5ca8fe64f0627a00f7fdae48dceacc7db4acf9))
* **catalog:** declare code.locals and code.scopes in the policy schema, and a list item's key hole ([#5858](https://github.com/yschimke/compose-ai-tools/issues/5858)) ([22df77d](https://github.com/yschimke/compose-ai-tools/commit/22df77dd91721d92feed1f07ae12ab5956198bd1))


### Bug Fixes

* **apply:** keep the guidelines ledger through truncation and read and write one bot comment ([#5860](https://github.com/yschimke/compose-ai-tools/issues/5860)) ([353ce04](https://github.com/yschimke/compose-ai-tools/commit/353ce040e76c5b24e3b9916feb54758776cc80d9))
* **deps:** update dependency ee.schimke.composeai:rc-players-bom to v2.7.1 ([#5853](https://github.com/yschimke/compose-ai-tools/issues/5853)) ([1613792](https://github.com/yschimke/compose-ai-tools/commit/1613792ad3e5a61c0575cdea441734f989237216))
* skip the UID audit only when every failed request is a 402 ([#5855](https://github.com/yschimke/compose-ai-tools/issues/5855)) ([35a1943](https://github.com/yschimke/compose-ai-tools/commit/35a19439718d4ec13115c65b7921646a3fba2796))
* skip the UID audit with a warning when OpenRouter is out of credit ([#5854](https://github.com/yschimke/compose-ai-tools/issues/5854)) ([599f65b](https://github.com/yschimke/compose-ai-tools/commit/599f65be251805843694e7042c2d0d841f166534))

## [2.47.0](https://github.com/yschimke/compose-ai-tools/compare/v2.46.0...v2.47.0) (2026-10-11)


### Features

* **screen:** structural export projections: overloads, role contexts, slot patterns and synthesized slots ([#5847](https://github.com/yschimke/compose-ai-tools/issues/5847)) ([ad9b0ab](https://github.com/yschimke/compose-ai-tools/commit/ad9b0ab44882003ee00e994d2fcab1b695c4f56a))


### Bug Fixes

* **doctor:** stop promising the installer writes $CLAUDE_ENV_FILE ([#5849](https://github.com/yschimke/compose-ai-tools/issues/5849)) ([b64afaf](https://github.com/yschimke/compose-ai-tools/commit/b64afaf69d7144f5e6004a329f239006933bb144))

## [2.46.0](https://github.com/yschimke/compose-ai-tools/compare/v2.45.0...v2.46.0) (2026-10-11)


### Features

* **cli:** `compose-preview review` with a prompt mode, and a stored OpenRouter key ([#5833](https://github.com/yschimke/compose-ai-tools/issues/5833)) ([2d4262b](https://github.com/yschimke/compose-ai-tools/commit/2d4262b1870f5ec03e3f347b1174980aa75e0c60))
* **screen:** discover …Defaults factories and check projection calls against them ([#5840](https://github.com/yschimke/compose-ai-tools/issues/5840)) ([0d59273](https://github.com/yschimke/compose-ai-tools/commit/0d59273346d30197e625b966f0ca9977ad3b11c0))
* **screen:** publish export projections, add unit and token codecs, tighten lowering ([#5835](https://github.com/yschimke/compose-ai-tools/issues/5835)) ([81be6f8](https://github.com/yschimke/compose-ai-tools/commit/81be6f864023c2908bb6e152b2cfabd0b4bcc611))
* **screen:** typed definitions on real records carry their export projection ([#5832](https://github.com/yschimke/compose-ai-tools/issues/5832)) ([1bb6c77](https://github.com/yschimke/compose-ai-tools/commit/1bb6c779d864c454dcf60e8513dddee75afa377b))


### Bug Fixes

* **bundle-coordinates:** refuse a download shorter than its declared length ([#5843](https://github.com/yschimke/compose-ai-tools/issues/5843)) ([d4c31f4](https://github.com/yschimke/compose-ai-tools/commit/d4c31f44774b92ee86f55896458ac47d5a9cb6fa))
* **discovery:** keep @JvmSynthetic overloads, and carry the full record's overload in filtered bundles ([#5830](https://github.com/yschimke/compose-ai-tools/issues/5830)) ([e6cf380](https://github.com/yschimke/compose-ai-tools/commit/e6cf38038240a3d2006a1431c2a0f153b9cdb5c7))
* **guidelines:** describe a LONG capture stopped at its scroll limit ([#5836](https://github.com/yschimke/compose-ai-tools/issues/5836)) ([7c79db5](https://github.com/yschimke/compose-ai-tools/commit/7c79db5e31c7505155796b2ce7b255472c422261))

## [2.45.0](https://github.com/yschimke/compose-ai-tools/compare/v2.43.0...v2.45.0) (2026-10-11)


### Features

* **cloud:** provision every JDK the build needs, and point cloud setup at coo.ee ([#5824](https://github.com/yschimke/compose-ai-tools/issues/5824)) ([2f25a02](https://github.com/yschimke/compose-ai-tools/commit/2f25a027179c7ab5469d86513db765d892348c6e))
* **discovery:** choose each component's overload by what its builder policy covers, never a deprecated one ([#5811](https://github.com/yschimke/compose-ai-tools/issues/5811)) ([dc30c76](https://github.com/yschimke/compose-ai-tools/commit/dc30c762e68b531d66b24f558fd8e27adfe47a36))
* **guidelines:** an experimental text-only Jev checker behind --checker jev ([#5804](https://github.com/yschimke/compose-ai-tools/issues/5804)) ([d5d512b](https://github.com/yschimke/compose-ai-tools/commit/d5d512b5ad419f84ca66d9ab16f56a3cd8a5b63c))
* **screen:** export projections that lower catalog properties onto real composables ([#5828](https://github.com/yschimke/compose-ai-tools/issues/5828)) ([f4ae780](https://github.com/yschimke/compose-ai-tools/commit/f4ae78065decab55d629b7d0ac7802c0499c6f7f))
* **ui-builder:** publish a catalog's design tokens for the Theme panel ([#5813](https://github.com/yschimke/compose-ai-tools/issues/5813)) ([49b218f](https://github.com/yschimke/compose-ai-tools/commit/49b218f7cc8b883d4c1d61e7676a24d2f02cd77c))


### Bug Fixes

* **bundle:** bound inflation in canonicalDigest and readSignatures ([#5821](https://github.com/yschimke/compose-ai-tools/issues/5821)) ([b7130b9](https://github.com/yschimke/compose-ai-tools/commit/b7130b99bcab2441401af0cddd97c33ec254974a))
* **bundle:** charge skipped zip entries to the inflation budget too ([#5822](https://github.com/yschimke/compose-ai-tools/issues/5822)) ([f80cee4](https://github.com/yschimke/compose-ai-tools/commit/f80cee4ec49978b1586ae959632d799f88f52938))
* **ci:** give the UID design audit time to finish a 100-capture plan ([#5817](https://github.com/yschimke/compose-ai-tools/issues/5817)) ([fd0eab7](https://github.com/yschimke/compose-ai-tools/commit/fd0eab78f45b693eb5a407b189942090c79e5e0e))
* **cli:** stage rc jvm libs whose file names collide across groups ([#5820](https://github.com/yschimke/compose-ai-tools/issues/5820)) ([b787be3](https://github.com/yschimke/compose-ai-tools/commit/b787be35919c006ee2b6a426449937c16e919fb9))
* **deps:** update dependency ee.schimke.composeai:compose-preview-contracts-bom to v3.27.0 ([#5819](https://github.com/yschimke/compose-ai-tools/issues/5819)) ([1600965](https://github.com/yschimke/compose-ai-tools/commit/1600965e58b50ce10bd22dc3fae3ce814e812204))
* **deps:** update dependency ee.schimke.composeai:rc-players-bom to v2.5.0 ([#5801](https://github.com/yschimke/compose-ai-tools/issues/5801)) ([97faa98](https://github.com/yschimke/compose-ai-tools/commit/97faa985b5f099823d86f6f42b06994d9a582703))
* **guidelines:** a jev prefetch that throws fails the previews it was for ([#5814](https://github.com/yschimke/compose-ai-tools/issues/5814)) ([37f6885](https://github.com/yschimke/compose-ai-tools/commit/37f68855cb10aa6d2070321cd4de32931a7b4ee7))
* **guidelines:** control the model's reasoning, and recover a reply that spent its budget thinking ([#5815](https://github.com/yschimke/compose-ai-tools/issues/5815)) ([c1f72f0](https://github.com/yschimke/compose-ai-tools/commit/c1f72f03e8d534dedfbdb837e2b28d8a47accc3c))
* **guidelines:** jev host calls on one thread, rate-limit pause before waking waiters, one checker per report ([#5810](https://github.com/yschimke/compose-ai-tools/issues/5810)) ([8fdb40d](https://github.com/yschimke/compose-ai-tools/commit/8fdb40db5321901b853127328e194aed1f49d559))
* publish all four included-build coordinates together, and scan configured component libraries ([#5812](https://github.com/yschimke/compose-ai-tools/issues/5812)) ([65c4898](https://github.com/yschimke/compose-ai-tools/commit/65c4898caa83d204ee9d775b1ed30304724e1548))

## [2.44.0](https://github.com/yschimke/compose-ai-tools/compare/v2.43.0...v2.44.0) (2026-10-11)


### Features

* **discovery:** choose each component's overload by what its builder policy covers, never a deprecated one ([#5811](https://github.com/yschimke/compose-ai-tools/issues/5811)) ([dc30c76](https://github.com/yschimke/compose-ai-tools/commit/dc30c762e68b531d66b24f558fd8e27adfe47a36))
* **guidelines:** an experimental text-only Jev checker behind --checker jev ([#5804](https://github.com/yschimke/compose-ai-tools/issues/5804)) ([d5d512b](https://github.com/yschimke/compose-ai-tools/commit/d5d512b5ad419f84ca66d9ab16f56a3cd8a5b63c))


### Bug Fixes

* **ci:** give the UID design audit time to finish a 100-capture plan ([#5817](https://github.com/yschimke/compose-ai-tools/issues/5817)) ([fd0eab7](https://github.com/yschimke/compose-ai-tools/commit/fd0eab78f45b693eb5a407b189942090c79e5e0e))
* **deps:** update dependency ee.schimke.composeai:compose-preview-contracts-bom to v3.27.0 ([#5819](https://github.com/yschimke/compose-ai-tools/issues/5819)) ([1600965](https://github.com/yschimke/compose-ai-tools/commit/1600965e58b50ce10bd22dc3fae3ce814e812204))
* **deps:** update dependency ee.schimke.composeai:rc-players-bom to v2.5.0 ([#5801](https://github.com/yschimke/compose-ai-tools/issues/5801)) ([97faa98](https://github.com/yschimke/compose-ai-tools/commit/97faa985b5f099823d86f6f42b06994d9a582703))
* **guidelines:** a jev prefetch that throws fails the previews it was for ([#5814](https://github.com/yschimke/compose-ai-tools/issues/5814)) ([37f6885](https://github.com/yschimke/compose-ai-tools/commit/37f68855cb10aa6d2070321cd4de32931a7b4ee7))
* **guidelines:** control the model's reasoning, and recover a reply that spent its budget thinking ([#5815](https://github.com/yschimke/compose-ai-tools/issues/5815)) ([c1f72f0](https://github.com/yschimke/compose-ai-tools/commit/c1f72f03e8d534dedfbdb837e2b28d8a47accc3c))
* **guidelines:** jev host calls on one thread, rate-limit pause before waking waiters, one checker per report ([#5810](https://github.com/yschimke/compose-ai-tools/issues/5810)) ([8fdb40d](https://github.com/yschimke/compose-ai-tools/commit/8fdb40db5321901b853127328e194aed1f49d559))
* publish all four included-build coordinates together, and scan configured component libraries ([#5812](https://github.com/yschimke/compose-ai-tools/issues/5812)) ([65c4898](https://github.com/yschimke/compose-ai-tools/commit/65c4898caa83d204ee9d775b1ed30304724e1548))

## [2.43.0](https://github.com/yschimke/compose-ai-tools/compare/v2.42.0...v2.43.0) (2026-10-10)


### Features

* **apply:** check only a PR's changed previews for accessibility ([#5791](https://github.com/yschimke/compose-ai-tools/issues/5791)) ([f4d3ee5](https://github.com/yschimke/compose-ai-tools/commit/f4d3ee5fd15ea6c7a965feb7bf130188faa4273a))
* discover compiled entry points for app-owned typed catalogs ([#5786](https://github.com/yschimke/compose-ai-tools/issues/5786)) ([e68f713](https://github.com/yschimke/compose-ai-tools/commit/e68f71325ac551e303b74cad43db55526f516631))
* **guidelines:** accessibility data is evidence the model asks for ([#5793](https://github.com/yschimke/compose-ai-tools/issues/5793)) ([f3efeee](https://github.com/yschimke/compose-ai-tools/commit/f3efeeeb792a6e19b81747c5cf5e3803d38cb346))
* **guidelines:** cap the PR check and reuse the catalog publish's results ([#5789](https://github.com/yschimke/compose-ai-tools/issues/5789)) ([5acc9b5](https://github.com/yschimke/compose-ai-tools/commit/5acc9b5561ca06b9c8e71589eb94b69fa14b82a2))
* **guidelines:** parallel model requests, streamed completions, OpenRouter's error rules ([#5805](https://github.com/yschimke/compose-ai-tools/issues/5805)) ([6b541bf](https://github.com/yschimke/compose-ai-tools/commit/6b541bf7fa9b1aceae85a416dffa74a30803a47a))
* include UID references in existing app catalogs ([#5792](https://github.com/yschimke/compose-ai-tools/issues/5792)) ([c348cb9](https://github.com/yschimke/compose-ai-tools/commit/c348cb985f57213f44a698ec47e447c76a809280))


### Bug Fixes

* **apply:** update a stale a11y comment when a PR stops changing previews ([#5795](https://github.com/yschimke/compose-ai-tools/issues/5795)) ([15ecd78](https://github.com/yschimke/compose-ai-tools/commit/15ecd784bae262de7f5f4e9638d5715178f66d23))
* **deps:** update dependency ee.schimke.composeai:compose-preview-contracts-bom to v3.26.0 ([#5798](https://github.com/yschimke/compose-ai-tools/issues/5798)) ([ddb68af](https://github.com/yschimke/compose-ai-tools/commit/ddb68afad71ffaacba8cfa2d693d3cab9cc70f67))
* generate standard bool and int adapter literal wrappers ([#5802](https://github.com/yschimke/compose-ai-tools/issues/5802)) ([6f90469](https://github.com/yschimke/compose-ai-tools/commit/6f90469ef047a11d21b7130b62360bf71ea5c98c))
* **guidelines:** forget a result kept under +a11y when the a11y fetch failed ([#5799](https://github.com/yschimke/compose-ai-tools/issues/5799)) ([77f6b4e](https://github.com/yschimke/compose-ai-tools/commit/77f6b4e441f1d0abe9e484926146c6dd1751e0d3))
* **guidelines:** key results on a11y availability and fetch only fresh a11y data ([#5797](https://github.com/yschimke/compose-ai-tools/issues/5797)) ([e3c3f0c](https://github.com/yschimke/compose-ai-tools/commit/e3c3f0ca733ca93357d1f823dd01cd391067d175))
* **guidelines:** restore the three Wear widget rules with their verbatim guidance ([#5788](https://github.com/yschimke/compose-ai-tools/issues/5788)) ([08a554e](https://github.com/yschimke/compose-ai-tools/commit/08a554e937ffea576cc272d80cdb10fe53aee492))
* **guidelines:** retry a failed model request, and split a batch that keeps failing ([#5800](https://github.com/yschimke/compose-ai-tools/issues/5800)) ([d4c376d](https://github.com/yschimke/compose-ai-tools/commit/d4c376db8a56df2edc4217fa336eed83e5af92ef))

## [2.42.0](https://github.com/yschimke/compose-ai-tools/compare/v2.41.0...v2.42.0) (2026-10-10)


### Features

* add typed UI builder catalog authoring ([#5776](https://github.com/yschimke/compose-ai-tools/issues/5776)) ([732610d](https://github.com/yschimke/compose-ai-tools/commit/732610d1b759263ce923ceda42d0d2c1a3160336))
* **guidelines:** shared rule packs through `includes`, and a general pack ([#5777](https://github.com/yschimke/compose-ai-tools/issues/5777)) ([3fab59e](https://github.com/yschimke/compose-ai-tools/commit/3fab59e456209cb05973925b3014122a6582da04))


### Bug Fixes

* **guidelines:** classify widget previews as widgets and never report an unchecked run as a pass ([#5778](https://github.com/yschimke/compose-ai-tools/issues/5778)) ([f6c7eb6](https://github.com/yschimke/compose-ai-tools/commit/f6c7eb6b59d2900ed44427ac416a76214c38cee1))
* **guidelines:** clipping at either end of a scroll is still clipping ([#5772](https://github.com/yschimke/compose-ai-tools/issues/5772)) ([58895fe](https://github.com/yschimke/compose-ai-tools/commit/58895fe3c93ba7cfe0d88942a80c57ea08b40445))
* **guidelines:** hold included packs to the same checks and bounds everywhere ([#5781](https://github.com/yschimke/compose-ai-tools/issues/5781)) ([a0e2263](https://github.com/yschimke/compose-ai-tools/commit/a0e2263ac3cc7ae2f2cd5c62b5561a1f84259a54))
* **guidelines:** number findings only on an overlay that declares numbered badges ([#5780](https://github.com/yschimke/compose-ai-tools/issues/5780)) ([1e1c0c0](https://github.com/yschimke/compose-ai-tools/commit/1e1c0c0120f27d4507e742f4b80bc3fe5e158a94))
* **guidelines:** numbered outline markers instead of filled boxes on overlays ([#5773](https://github.com/yschimke/compose-ai-tools/issues/5773)) ([ee394d4](https://github.com/yschimke/compose-ai-tools/commit/ee394d49948bb7268d5af2ab3fea75ebbf8cc98b))
* verify UID audit downloads and restrict paid runs ([#5783](https://github.com/yschimke/compose-ai-tools/issues/5783)) ([eeb325c](https://github.com/yschimke/compose-ai-tools/commit/eeb325c65524810a75c4a5e9049c8f10a5be0caf))

## [2.41.0](https://github.com/yschimke/compose-ai-tools/compare/v2.40.0...v2.41.0) (2026-10-10)


### Features

* **guidelines:** incremental guideline results on catalog publishes ([#5764](https://github.com/yschimke/compose-ai-tools/issues/5764)) ([3c80d87](https://github.com/yschimke/compose-ai-tools/commit/3c80d873846f35666c3c4de40c03fea47c2e41dc))
* **guidelines:** offer staged scroll captures as follow-up evidence ([#5768](https://github.com/yschimke/compose-ai-tools/issues/5768)) ([f015700](https://github.com/yschimke/compose-ai-tools/commit/f015700760876a5296ca5b5c361220100ec271d4))


### Bug Fixes

* **guidelines:** keep the request ABI and cache on the staged capture ([#5771](https://github.com/yschimke/compose-ai-tools/issues/5771)) ([f72f27a](https://github.com/yschimke/compose-ai-tools/commit/f72f27ac9c47b72ce43a0c19e9ca2b81c098a920))

## [2.40.0](https://github.com/yschimke/compose-ai-tools/compare/v2.39.2...v2.40.0) (2026-10-10)


### Features

* **design-artifacts:** apply an import's patches to the upstream checkout ([#5762](https://github.com/yschimke/compose-ai-tools/issues/5762)) ([78c4bcd](https://github.com/yschimke/compose-ai-tools/commit/78c4bcdf7b12cf3ee8524d3aa7fe01eaa41d931a))
* **guidelines:** overlay findings on the render in the PR comment ([#5766](https://github.com/yschimke/compose-ai-tools/issues/5766)) ([539c9e5](https://github.com/yschimke/compose-ai-tools/commit/539c9e54f9238a3f9760ea6a6731650b9c5f0c8b))
* **ui-builder:** publish a record component's stated shelf role ([#5754](https://github.com/yschimke/compose-ai-tools/issues/5754)) ([30dd2a8](https://github.com/yschimke/compose-ai-tools/commit/30dd2a8dba9032613c56e3fc42a6cc40ee41846d))


### Bug Fixes

* **bundle-coordinates:** name why a download's stream closed, and give a dropped connection a longer retry window ([#5763](https://github.com/yschimke/compose-ai-tools/issues/5763)) ([22955ee](https://github.com/yschimke/compose-ai-tools/commit/22955eec9bccde3b0ec012716269d7abc4254688))
* **deps:** pick up compose-preview-daemon 3.15.2 ([#5767](https://github.com/yschimke/compose-ai-tools/issues/5767)) ([aa7f9c3](https://github.com/yschimke/compose-ai-tools/commit/aa7f9c3835e0581f113b14c708552fef94ffa29c))
* **deps:** update dependency ee.schimke.composeai:compose-preview-contracts-bom to v3.25.0 ([#5759](https://github.com/yschimke/compose-ai-tools/issues/5759)) ([1ec4d03](https://github.com/yschimke/compose-ai-tools/commit/1ec4d034bffe52949f0d387531986ebaabc07a39))
* **guidelines:** keep the OpenRouter key out of builds and bound PR spend ([#5765](https://github.com/yschimke/compose-ai-tools/issues/5765)) ([9ccd6dc](https://github.com/yschimke/compose-ai-tools/commit/9ccd6dc676024ed9a4662c0505fe175e14553a05))

## [2.39.2](https://github.com/yschimke/compose-ai-tools/compare/v2.39.1...v2.39.2) (2026-10-10)


### Bug Fixes

* **guidelines:** review findings from [#5739](https://github.com/yschimke/compose-ai-tools/issues/5739), [#5740](https://github.com/yschimke/compose-ai-tools/issues/5740) and [#5744](https://github.com/yschimke/compose-ai-tools/issues/5744) ([#5753](https://github.com/yschimke/compose-ai-tools/issues/5753)) ([40a8be6](https://github.com/yschimke/compose-ai-tools/commit/40a8be613fbfe1aa0063725db0938ab0682ee19f))

## [2.39.1](https://github.com/yschimke/compose-ai-tools/compare/v2.39.0...v2.39.1) (2026-10-10)


### Bug Fixes

* **deps:** compose-preview-daemon 3.15.1 ([#5755](https://github.com/yschimke/compose-ai-tools/issues/5755)) ([6c4f80d](https://github.com/yschimke/compose-ai-tools/commit/6c4f80d65c3cbdb862760aad792c8915607584c5))

## [2.39.0](https://github.com/yschimke/compose-ai-tools/compare/v2.38.0...v2.39.0) (2026-10-09)


### Features

* **guidelines:** wrapper source for previews, and guideline results carried in bundles for hosting ([#5749](https://github.com/yschimke/compose-ai-tools/issues/5749)) ([fe53e51](https://github.com/yschimke/compose-ai-tools/commit/fe53e51210edbf7be7ba32a4020836386c692b40))


### Bug Fixes

* **release:** publish a module when source it compiles through srcDir changes ([#5746](https://github.com/yschimke/compose-ai-tools/issues/5746)) ([733ee6a](https://github.com/yschimke/compose-ai-tools/commit/733ee6ae271d29041d6310bbf2dd13f3d7ae4ded))

## [2.38.0](https://github.com/yschimke/compose-ai-tools/compare/v2.37.0...v2.38.0) (2026-10-09)


### Features

* **discovery:** componentLibraryPrefixes, a catalog's own library owners for component targets ([#5741](https://github.com/yschimke/compose-ai-tools/issues/5741)) ([9f5b943](https://github.com/yschimke/compose-ai-tools/commit/9f5b943b3746746b513d6453bd758e6c2c771643))
* **guidelines:** a design-guidelines engine and compose-preview guidelines command ([#5739](https://github.com/yschimke/compose-ai-tools/issues/5739)) ([c331dc9](https://github.com/yschimke/compose-ai-tools/commit/c331dc908d2ebf6bddd6a105634cb7104bd689bb))
* **guidelines:** regions on each verdict, as GuidelineRegionV1 from contracts 3.24.0 ([#5744](https://github.com/yschimke/compose-ai-tools/issues/5744)) ([cb625a3](https://github.com/yschimke/compose-ai-tools/commit/cb625a3e088c8f001d21b20728359969fb72a768))
* **guidelines:** source and accessibility evidence everywhere, follow-up rounds, and a PR comment pipeline ([#5740](https://github.com/yschimke/compose-ai-tools/issues/5740)) ([a15d7fc](https://github.com/yschimke/compose-ai-tools/commit/a15d7fcdd11ffe77aa29d8baf96dffcc1a69209f))
* **screen:** read the catalog wire types from compose-preview-contracts ([#5743](https://github.com/yschimke/compose-ai-tools/issues/5743)) ([d080dba](https://github.com/yschimke/compose-ai-tools/commit/d080dba1f8010f817fc0865c09ea29700cc98175))

## [2.37.0](https://github.com/yschimke/compose-ai-tools/compare/v2.36.0...v2.37.0) (2026-10-09)


### Features

* **screen:** read a policy's New design chooser copy and publish it beside the template paths ([#5735](https://github.com/yschimke/compose-ai-tools/issues/5735)) ([7f33f6a](https://github.com/yschimke/compose-ai-tools/commit/7f33f6a43e3fe6b9d226195723437427b171ce3f))
* **ui-builder:** publish a catalog's ui-builder.guidelines.json beside its ui-builder.json ([#5733](https://github.com/yschimke/compose-ai-tools/issues/5733)) ([b147453](https://github.com/yschimke/compose-ai-tools/commit/b147453acd7b15b0d65e582fa4dd34b50dec986e))


### Bug Fixes

* **render-host:** key renders on a carried Remote Compose document ([#5736](https://github.com/yschimke/compose-ai-tools/issues/5736)) ([f10eee2](https://github.com/yschimke/compose-ai-tools/commit/f10eee219225586f3995bd5afc8563194e0cdb15))
* **screen:** call a component whose only refusal is a placeholder the node supplies ([#5732](https://github.com/yschimke/compose-ai-tools/issues/5732)) ([4fd1353](https://github.com/yschimke/compose-ai-tools/commit/4fd135362fdc57be941acc9a1f79d8c806e46d7c))

## [2.36.0](https://github.com/yschimke/compose-ai-tools/compare/v2.35.1...v2.36.0) (2026-10-08)


### Features

* **ui-builder:** carry a component's insert content into the published catalog ([#5730](https://github.com/yschimke/compose-ai-tools/issues/5730)) ([8e2b116](https://github.com/yschimke/compose-ai-tools/commit/8e2b116d641121ef47dc1bb4c39d0087e4e18b18))


### Bug Fixes

* **ci:** pin the serve-wasm upstream to [#165](https://github.com/yschimke/compose-ai-tools/issues/165)'s squash commit ([#5723](https://github.com/yschimke/compose-ai-tools/issues/5723)) ([f1c18fc](https://github.com/yschimke/compose-ai-tools/commit/f1c18fcc4558badb52219dea33e2a5732f7d0bdb))
* **deps:** renderer-xr 2.0.2, XR testing fakes 1.0.0-rc02, Glimmer alpha21 ([#5727](https://github.com/yschimke/compose-ai-tools/issues/5727)) ([ee7aaae](https://github.com/yschimke/compose-ai-tools/commit/ee7aaaea1a27a5a090913c83849ab7ec48525225))
* **deps:** update dependency ee.schimke.composeai:rc-players-bom to v2.2.1 ([#5726](https://github.com/yschimke/compose-ai-tools/issues/5726)) ([93286ac](https://github.com/yschimke/compose-ai-tools/commit/93286ac57f99db4f1bc8dd7c7149d58580c4b4ff))

## [2.35.1](https://github.com/yschimke/compose-ai-tools/compare/v2.35.0...v2.35.1) (2026-10-07)


### Bug Fixes

* **deps:** rc-players 2.2.0, compose-preview-contracts 3.20.0, compose-preview-daemon 3.14.1 ([#5722](https://github.com/yschimke/compose-ai-tools/issues/5722)) ([5ddd7f6](https://github.com/yschimke/compose-ai-tools/commit/5ddd7f6089851d4e0af139d910a0f87ec1a3ec77))
* **design-artifacts:** install the export driver's whole locked tree in every job ([#5719](https://github.com/yschimke/compose-ai-tools/issues/5719)) ([7af6668](https://github.com/yschimke/compose-ai-tools/commit/7af6668ea34a86d3699820d5c70db9fda366fd47))

## [2.35.0](https://github.com/yschimke/compose-ai-tools/compare/v2.34.1...v2.35.0) (2026-10-06)


### Features

* **design-artifacts:** run the export driver from @design-parity/export-driver ([#5713](https://github.com/yschimke/compose-ai-tools/issues/5713)) ([3020176](https://github.com/yschimke/compose-ai-tools/commit/30201769cc1103f6f943fbf10e7cf93858fdf6cd))


### Bug Fixes

* agent-access lock no longer re-runs its block; trim verbose comments ([#5709](https://github.com/yschimke/compose-ai-tools/issues/5709)) ([a229f2e](https://github.com/yschimke/compose-ai-tools/commit/a229f2e1f8fe656a1dfae0b3971407f3420f6d58))
* **design-artifacts:** run export driver 1.5.1 and serve its catalog schema ([#5716](https://github.com/yschimke/compose-ai-tools/issues/5716)) ([48b32f0](https://github.com/yschimke/compose-ai-tools/commit/48b32f0a7cd9356b4d9304cc60b545d0192b07f8))
* format preview bundle motion suffix documentation ([#5715](https://github.com/yschimke/compose-ai-tools/issues/5715)) ([85b2906](https://github.com/yschimke/compose-ai-tools/commit/85b29066a7fc5695d2928da29c12aef4c132e0fa))

## [2.34.1](https://github.com/yschimke/compose-ai-tools/compare/v2.34.0...v2.34.1) (2026-10-05)


### Bug Fixes

* **cli:** point plugin install hints at compose-agent-plugins ([#5701](https://github.com/yschimke/compose-ai-tools/issues/5701)) ([cb6aceb](https://github.com/yschimke/compose-ai-tools/commit/cb6acebda944046f4096e9eb0a299dbb5abdf877))
* **render:** bind AGP test-task JVM settings after late registration ([#5704](https://github.com/yschimke/compose-ai-tools/issues/5704)) ([3d5c6f2](https://github.com/yschimke/compose-ai-tools/commit/3d5c6f2f21392bd1fe54d61d9a400660dcfd9dc5))
* **render:** preserve late AGP resources and expose KMP Android opt-in ([#5703](https://github.com/yschimke/compose-ai-tools/issues/5703)) ([18bbedf](https://github.com/yschimke/compose-ai-tools/commit/18bbedfdb1b0b212a4f2ab4287df96f018c935a8))

## [2.34.0](https://github.com/yschimke/compose-ai-tools/compare/v2.33.0...v2.34.0) (2026-10-04)


### Features

* add optional Umami analytics to GitHub Pages ([#5697](https://github.com/yschimke/compose-ai-tools/issues/5697)) ([e3587a8](https://github.com/yschimke/compose-ai-tools/commit/e3587a8282bf216f3a46c3a3418a3f539f190e5b))


### Bug Fixes

* **deps:** rc-players 2.1.2 ([#5695](https://github.com/yschimke/compose-ai-tools/issues/5695)) ([15b8080](https://github.com/yschimke/compose-ai-tools/commit/15b8080eb5435ca6ceaba93230bc28a0bd41b9c6))
* one kotlinx-coroutines on the desktop render classpath, and JSON-array exclusions in the spec preflight ([#5699](https://github.com/yschimke/compose-ai-tools/issues/5699)) ([d554319](https://github.com/yschimke/compose-ai-tools/commit/d554319c4616c8cbea8979533da146b29cae24e2))

## [2.33.0](https://github.com/yschimke/compose-ai-tools/compare/v2.32.4...v2.33.0) (2026-10-03)


### Features

* opt-in theme pinning so a selected theme recolours previews that theme themselves ([#5690](https://github.com/yschimke/compose-ai-tools/issues/5690)) ([366a090](https://github.com/yschimke/compose-ai-tools/commit/366a09002d6760ac5b8cf2f648f0a6132fad123a))
* themeModules generates theme providers into every listed module ([#5693](https://github.com/yschimke/compose-ai-tools/issues/5693)) ([958cec8](https://github.com/yschimke/compose-ai-tools/commit/958cec8c7f3cf80b264070cfe9fdd24a411ed09e))


### Bug Fixes

* **bundle:** keep the rc-players players in Remote Compose bundles ([#5691](https://github.com/yschimke/compose-ai-tools/issues/5691)) ([bbc5b4b](https://github.com/yschimke/compose-ai-tools/commit/bbc5b4bb914f69fc040958c3da3728d8fa273024))
* **deps:** update compose-preview-daemon to 3.13.2 ([#5694](https://github.com/yschimke/compose-ai-tools/issues/5694)) ([0160fd2](https://github.com/yschimke/compose-ai-tools/commit/0160fd25b1fa3d772ce4250796567c16e80e36ba))

## [2.32.4](https://github.com/yschimke/compose-ai-tools/compare/v2.32.3...v2.32.4) (2026-10-03)


### Bug Fixes

* **deps:** compose-preview-daemon 3.13.1 ([#5687](https://github.com/yschimke/compose-ai-tools/issues/5687)) ([023e52b](https://github.com/yschimke/compose-ai-tools/commit/023e52bf899ba045a8ca627e2b47a33d469f1fca))

## [2.32.3](https://github.com/yschimke/compose-ai-tools/compare/v2.32.2...v2.32.3) (2026-10-03)


### Bug Fixes

* **gradle-plugin:** resolve injected daemon modules through the daemon BOM ([#5684](https://github.com/yschimke/compose-ai-tools/issues/5684)) ([4bbe145](https://github.com/yschimke/compose-ai-tools/commit/4bbe145330fcf0442e09ab9e0dbbc6577f842ef6))

## [2.32.2](https://github.com/yschimke/compose-ai-tools/compare/v2.32.1...v2.32.2) (2026-10-02)


### Bug Fixes

* **deps:** compose-preview-daemon 3.13.0 ([#5681](https://github.com/yschimke/compose-ai-tools/issues/5681)) ([0b572fe](https://github.com/yschimke/compose-ai-tools/commit/0b572fe25ef1c9b363e66ac828ecc453fd2f27fd))
* **gradle-plugin:** name @AnimatedPreview APNG captures .apng ([#5679](https://github.com/yschimke/compose-ai-tools/issues/5679)) ([ee1c6d2](https://github.com/yschimke/compose-ai-tools/commit/ee1c6d296b6ba55b60580b652a06fb653fecbb9f))
* **preview-diff:** compare motion timing even when the frame hash matches ([#5682](https://github.com/yschimke/compose-ai-tools/issues/5682)) ([9f71b70](https://github.com/yschimke/compose-ai-tools/commit/9f71b70318809201deca5dc29ef53acc3faa8e10))
* **preview-diff:** treat motion format and timing changes as changes ([#5680](https://github.com/yschimke/compose-ai-tools/issues/5680)) ([69e5855](https://github.com/yschimke/compose-ai-tools/commit/69e5855db48f1dcee4ddddc76ec58ddbf1a8a6ce))
* **serve:** label the CMP player lanes by implementation (CMP JVM / Wasm / Android) ([#5677](https://github.com/yschimke/compose-ai-tools/issues/5677)) ([918e32d](https://github.com/yschimke/compose-ai-tools/commit/918e32d38d77791dd9ff6afd5c17f2739228dff0))

## [2.32.1](https://github.com/yschimke/compose-ai-tools/compare/v2.32.0...v2.32.1) (2026-10-02)


### Bug Fixes

* **deps:** compose-preview-daemon 3.12.0 ([#5670](https://github.com/yschimke/compose-ai-tools/issues/5670)) ([099e7c7](https://github.com/yschimke/compose-ai-tools/commit/099e7c7c8a0ab0ff5f26d59eacee532fa01b85b5))
* **design-artifacts:** accept a variant-function hero when the publish has a live path ([#5675](https://github.com/yschimke/compose-ai-tools/issues/5675)) ([32a463e](https://github.com/yschimke/compose-ai-tools/commit/32a463eddb286e8abb37f942fd6f63a4a6241aa1))
* **render-host:** update the ABI dump for the renamed Remote Compose player ids ([#5671](https://github.com/yschimke/compose-ai-tools/issues/5671)) ([9fe722f](https://github.com/yschimke/compose-ai-tools/commit/9fe722f8d5bc575eb249206d29d6acf023d92b39))

## [2.32.0](https://github.com/yschimke/compose-ai-tools/compare/v2.31.0...v2.32.0) (2026-10-02)


### Features

* **cli:** honour ~/.compose-preview/settings.json and add show --link ([#5664](https://github.com/yschimke/compose-ai-tools/issues/5664)) ([0cb2de6](https://github.com/yschimke/compose-ai-tools/commit/0cb2de622900028c9a679122986d63b8ccbdf88b))


### Bug Fixes

* **apply:** read comment-mode baselines from artifact-repository ([#5667](https://github.com/yschimke/compose-ai-tools/issues/5667)) ([3d1eb61](https://github.com/yschimke/compose-ai-tools/commit/3d1eb61a6b0f4771a5cd14039ceecb2d0cc0eb7e))
* **deps:** update rc-players to 2.0.4 so cmp-jvm draws density-relative documents at the render density ([#5666](https://github.com/yschimke/compose-ai-tools/issues/5666)) ([8f3319e](https://github.com/yschimke/compose-ai-tools/commit/8f3319e32c94d71050e2288446cb4db16344b37c))
* **design-artifacts:** reject a display.hero naming a @CatalogVariant function ([#5668](https://github.com/yschimke/compose-ai-tools/issues/5668)) ([95f8bd6](https://github.com/yschimke/compose-ai-tools/commit/95f8bd68d0842d8eb087f07ac7d4e296397e7624))
* **serve:** name Remote Compose players by implementation; cmp-android is the CMP player ([#5669](https://github.com/yschimke/compose-ai-tools/issues/5669)) ([8718dd4](https://github.com/yschimke/compose-ai-tools/commit/8718dd4fde36e2a4b6948b08d041ee90c825248f))

## [2.31.0](https://github.com/yschimke/compose-ai-tools/compare/v2.30.0...v2.31.0) (2026-10-01)


### Features

* **release:** only count build inputs that can change an artifact as shared ([#5657](https://github.com/yschimke/compose-ai-tools/issues/5657)) ([2c2db04](https://github.com/yschimke/compose-ai-tools/commit/2c2db04e3181408f69aa6bbc369d982ba3edf317))
* **release:** treat sibling coordinates as floors in the publish plan ([#5658](https://github.com/yschimke/compose-ai-tools/issues/5658)) ([0437a25](https://github.com/yschimke/compose-ai-tools/commit/0437a25a95fca0aa1b0e73514132b81eccbdba2a))
* **serve:** forward an rcPlayer naming a registered player as playerId ([#5661](https://github.com/yschimke/compose-ai-tools/issues/5661)) ([e4ea59f](https://github.com/yschimke/compose-ai-tools/commit/e4ea59f456084c731d9a3cfd061fb1ec65b14f93))


### Performance Improvements

* **rc-compare:** render the parity documents concurrently ([#5656](https://github.com/yschimke/compose-ai-tools/issues/5656)) ([3653485](https://github.com/yschimke/compose-ai-tools/commit/3653485940e6df0f03b875473b6c2796f2e93f61))

## [2.30.0](https://github.com/yschimke/compose-ai-tools/compare/v2.29.0...v2.30.0) (2026-10-01)


### Features

* **cli:** name the launcher to the MCP server in COMPOSE_PREVIEW_CLI ([#5653](https://github.com/yschimke/compose-ai-tools/issues/5653)) ([fb2e3c0](https://github.com/yschimke/compose-ai-tools/commit/fb2e3c09a5b6ff3b2ee5053930d5c86f42d1709a))


### Bug Fixes

* **ci:** pin download-artifact correctly and pass the token for run-id ([#5649](https://github.com/yschimke/compose-ai-tools/issues/5649)) ([25f1226](https://github.com/yschimke/compose-ai-tools/commit/25f12262e3577e2fba49b26533a63e6bbc2eeab3))
* **cli:** don't register a duplicate Claude Code server when the plugin is installed ([#5652](https://github.com/yschimke/compose-ai-tools/issues/5652)) ([2b9e3ed](https://github.com/yschimke/compose-ai-tools/commit/2b9e3ed6fbf2513fcc09e907dfcf8607cd921eeb))
* **deps:** update compose-preview-daemon to 3.11.0 and contracts to 3.14.0 ([#5651](https://github.com/yschimke/compose-ai-tools/issues/5651)) ([6e19aed](https://github.com/yschimke/compose-ai-tools/commit/6e19aedfccbe3956fc65bf8bd32e89138c574500))

## [2.29.0](https://github.com/yschimke/compose-ai-tools/compare/v2.28.4...v2.29.0) (2026-09-30)


### Features

* **design-artifacts:** run render assertions in the export workflow ([#5643](https://github.com/yschimke/compose-ai-tools/issues/5643)) ([2cb4656](https://github.com/yschimke/compose-ai-tools/commit/2cb465616abebf99f27a194a0db188bc5fe97ed0))
* **rc-render-jvm:** render the cmp-jvm lane through the CMP player ([#5636](https://github.com/yschimke/compose-ai-tools/issues/5636)) ([b7fde99](https://github.com/yschimke/compose-ai-tools/commit/b7fde993df5ce55a8cebdd394bd20a08cb636e51))
* show non-default variable axes, font features and RTL in the typography label ([#5639](https://github.com/yschimke/compose-ai-tools/issues/5639)) ([ee244cb](https://github.com/yschimke/compose-ai-tools/commit/ee244cb1c5d107f012486a68ee34fed1077f6477))
* show the ROND axis in the typography inspect label ([#5637](https://github.com/yschimke/compose-ai-tools/issues/5637)) ([57842a3](https://github.com/yschimke/compose-ai-tools/commit/57842a3475cba9d0d911b3048e21d5bd02679bdd))


### Bug Fixes

* **ci:** never root a delivery branch from a delta-only publish ([#5642](https://github.com/yschimke/compose-ai-tools/issues/5642)) ([7acb7cd](https://github.com/yschimke/compose-ai-tools/commit/7acb7cdd4d24009a7d441b09a2d5e8c0802ceb67))
* **ci:** pin the AdaptiveJetStream consumer patch's xr to 1.0.0-beta01 ([#5640](https://github.com/yschimke/compose-ai-tools/issues/5640)) ([3307649](https://github.com/yschimke/compose-ai-tools/commit/33076499ffc5019fcc16c2ec4e0a7402b2150207))
* **ci:** repair agp8-min script path and resolve preview-annotations via the daemon BOM ([#5622](https://github.com/yschimke/compose-ai-tools/issues/5622)) ([11cebe4](https://github.com/yschimke/compose-ai-tools/commit/11cebe4afdfc8b7c43cf4dc0c5f47fdca9a314b0))
* **cli:** accept and forward update --no-modify-path to install.sh ([#5623](https://github.com/yschimke/compose-ai-tools/issues/5623)) ([179d6c3](https://github.com/yschimke/compose-ai-tools/commit/179d6c3b9da7688ae4a70b2206f94ad28c7ca8bf))
* **cli:** find both Antigravity MCP configs and skip the global entry when the plugin provides it ([#5641](https://github.com/yschimke/compose-ai-tools/issues/5641)) ([820e812](https://github.com/yschimke/compose-ai-tools/commit/820e812a6aab4c070b64051cb8ee6ddac71712e3))
* **cli:** stop the server child when the launcher is killed ([#5644](https://github.com/yschimke/compose-ai-tools/issues/5644)) ([e5f70dc](https://github.com/yschimke/compose-ai-tools/commit/e5f70dc5f941121701805d343db21332f2c3c923))
* **deps:** update androidx ([#5624](https://github.com/yschimke/compose-ai-tools/issues/5624)) ([fd98ac8](https://github.com/yschimke/compose-ai-tools/commit/fd98ac8d36eb9abe796385aff0dcdf8f1246cf9a))
* **deps:** update androidx-wear to v1.7.0 ([#5625](https://github.com/yschimke/compose-ai-tools/issues/5625)) ([14e222f](https://github.com/yschimke/compose-ai-tools/commit/14e222fe80fb579213814c6051d9a5eb9db6ea9e))
* **deps:** update dependency androidx.compose.material3:material3 to v1.5.0-alpha29 ([#5626](https://github.com/yschimke/compose-ai-tools/issues/5626)) ([b6e0280](https://github.com/yschimke/compose-ai-tools/commit/b6e02803bcd8cd9fdf3bff63ef46a3c6ea08ebd7))
* **deps:** update dependency ee.schimke.composeai:compose-preview-daemon-bom to v3.9.2 ([#5627](https://github.com/yschimke/compose-ai-tools/issues/5627)) ([474a878](https://github.com/yschimke/compose-ai-tools/commit/474a87810d8c3068d4e7cd45c0ccc0ab318534ce))
* **deps:** update dependency io.github.classgraph:classgraph to v4.8.196 ([#5628](https://github.com/yschimke/compose-ai-tools/issues/5628)) ([2c23c70](https://github.com/yschimke/compose-ai-tools/commit/2c23c70ea40c0ecc42b2c37c4fcd8bbd2067fb3f))
* **deps:** update dependency org.gradle:gradle-tooling-api to v9.8.0 ([#5630](https://github.com/yschimke/compose-ai-tools/issues/5630)) ([fab1303](https://github.com/yschimke/compose-ai-tools/commit/fab130386e9018a2bdb536ad42174cd4b01b403c))
* **deps:** update design-parity export toolchain to v1.2.0 ([#5631](https://github.com/yschimke/compose-ai-tools/issues/5631)) ([cdb7871](https://github.com/yschimke/compose-ai-tools/commit/cdb78714aa266317a19c09bd913b10aed3cf3542))
* **deps:** update metro to v1.4.5 ([#5629](https://github.com/yschimke/compose-ai-tools/issues/5629)) ([0b85e44](https://github.com/yschimke/compose-ai-tools/commit/0b85e44faceb130d00e3edc6fb8011d25e95726c))
* **deps:** update rc-players to v2.0.2 ([#5645](https://github.com/yschimke/compose-ai-tools/issues/5645)) ([6fbdcc7](https://github.com/yschimke/compose-ai-tools/commit/6fbdcc77a23e0ef3397966092af8e9f16ff531e2))
* **deps:** update roborazzi to v1.75.0 ([#5615](https://github.com/yschimke/compose-ai-tools/issues/5615)) ([4e4f7fb](https://github.com/yschimke/compose-ai-tools/commit/4e4f7fb00737e83e3028a307ba31e6aefa7b0764))
* **deps:** update roborazzi to v1.76.0 ([#5632](https://github.com/yschimke/compose-ai-tools/issues/5632)) ([1c9560e](https://github.com/yschimke/compose-ai-tools/commit/1c9560ec7dfcd5aa88ed62c481d71cfe1de294d2))
* label typography inspect with the wght axis, not the declared font weight ([#5635](https://github.com/yschimke/compose-ai-tools/issues/5635)) ([d8d6970](https://github.com/yschimke/compose-ai-tools/commit/d8d6970ea95978a632e54cbbea7e759075a9b2a9))
* **rc-compare:** name the three RC lanes after the player that draws them ([#5634](https://github.com/yschimke/compose-ai-tools/issues/5634)) ([bebd644](https://github.com/yschimke/compose-ai-tools/commit/bebd6448aa37448090f069433ba4bca7d809d1ef))

## [2.28.4](https://github.com/yschimke/compose-ai-tools/compare/v2.28.3...v2.28.4) (2026-09-28)


### Bug Fixes

* **deps:** update metro to v1.4.4 ([#5613](https://github.com/yschimke/compose-ai-tools/issues/5613)) ([e43cd03](https://github.com/yschimke/compose-ai-tools/commit/e43cd0377ecebf98bed8a19a0dc453e88d0396cc))

## [2.28.3](https://github.com/yschimke/compose-ai-tools/compare/v2.28.2...v2.28.3) (2026-09-27)


### Bug Fixes

* **deps:** update the preview daemon to 3.9.1 ([#5611](https://github.com/yschimke/compose-ai-tools/issues/5611)) ([6fa9454](https://github.com/yschimke/compose-ai-tools/commit/6fa945491d40b3d2f076c0f85c5ce4452a823c8c))
* point the in-process compile at the classes dir the daemon loads ([#5607](https://github.com/yschimke/compose-ai-tools/issues/5607)) ([367287c](https://github.com/yschimke/compose-ai-tools/commit/367287c480e063337705714b64912600d6bf6241))

## [2.28.2](https://github.com/yschimke/compose-ai-tools/compare/v2.28.1...v2.28.2) (2026-09-27)


### Bug Fixes

* **mcp:** register a stable launcher and repair versioned MCP entries ([#5606](https://github.com/yschimke/compose-ai-tools/issues/5606)) ([abc994b](https://github.com/yschimke/compose-ai-tools/commit/abc994bba6f675bcb0913e843e4676fa7238ae8e))

## [2.28.1](https://github.com/yschimke/compose-ai-tools/compare/v2.28.0...v2.28.1) (2026-09-27)


### Bug Fixes

* **cli:** refresh the cached MCP server when a newer release exists ([#5603](https://github.com/yschimke/compose-ai-tools/issues/5603)) ([7d24017](https://github.com/yschimke/compose-ai-tools/commit/7d24017d14b2b57a4ebccaeb5bfec609f0827156)), closes [#5602](https://github.com/yschimke/compose-ai-tools/issues/5602)

## [2.28.0](https://github.com/yschimke/compose-ai-tools/compare/v2.27.0...v2.28.0) (2026-09-27)


### Features

* **cli:** install OpenCode MCP configuration ([#5593](https://github.com/yschimke/compose-ai-tools/issues/5593)) ([02985b7](https://github.com/yschimke/compose-ai-tools/commit/02985b74bc6c2cfef298b8abf3463c811f37fefd))


### Bug Fixes

* **ci:** restore Compose Preview workflow permissions ([#5598](https://github.com/yschimke/compose-ai-tools/issues/5598)) ([4525b47](https://github.com/yschimke/compose-ai-tools/commit/4525b47892833aa2c68be9d7fc6e9a6e390ea031))
* **docs:** point MCP downloads to server releases ([#5596](https://github.com/yschimke/compose-ai-tools/issues/5596)) ([f6b54f7](https://github.com/yschimke/compose-ai-tools/commit/f6b54f7d55aa49a5caa6b63cb65418e563186fb4))
* **release:** keep plugin examples on published line ([#5595](https://github.com/yschimke/compose-ai-tools/issues/5595)) ([62de536](https://github.com/yschimke/compose-ai-tools/commit/62de53626d5337475788d719ba123f50ff0254ca))

## [2.27.0](https://github.com/yschimke/compose-ai-tools/compare/v2.26.1...v2.27.0) (2026-09-26)


### Features

* **cli:** launch the preview server's `a2ui` command ([#5587](https://github.com/yschimke/compose-ai-tools/issues/5587)) ([58ffe4f](https://github.com/yschimke/compose-ai-tools/commit/58ffe4f5534dbc4bf89fc7e2995cbdf162f1c2d3))
* **discovery:** infer Glimmer component callsites ([#5590](https://github.com/yschimke/compose-ai-tools/issues/5590)) ([6544552](https://github.com/yschimke/compose-ai-tools/commit/6544552b7e90ab7dee3bd9abe2838eacaa610878))

## [2.26.1](https://github.com/yschimke/compose-ai-tools/compare/v2.26.0...v2.26.1) (2026-09-26)


### Bug Fixes

* **render-host:** start playground snippet JVMs with a minimal environment ([#5585](https://github.com/yschimke/compose-ai-tools/issues/5585)) ([4b20a19](https://github.com/yschimke/compose-ai-tools/commit/4b20a19913c2c945973aa611b0ad49a5bf32e844))

## [2.26.0](https://github.com/yschimke/compose-ai-tools/compare/v2.25.0...v2.26.0) (2026-09-25)


### Features

* **screen-generator:** name a slot lambda's parameter and read it ([#5581](https://github.com/yschimke/compose-ai-tools/issues/5581)) ([eb18a9e](https://github.com/yschimke/compose-ai-tools/commit/eb18a9e27f9c53a41acd0c3f3401a2476b0cbe7b))


### Bug Fixes

* **bundle-coordinates:** retry a throttled download and name the cause when resolution fails ([#5580](https://github.com/yschimke/compose-ai-tools/issues/5580)) ([6b2fdad](https://github.com/yschimke/compose-ai-tools/commit/6b2fdad7cb3bc22143de8ed86b205acb047bc7ba))
* **release:** narrow the publish plan's shared-input rule to catalog consumers ([#5577](https://github.com/yschimke/compose-ai-tools/issues/5577)) ([c37a0a7](https://github.com/yschimke/compose-ai-tools/commit/c37a0a72c4cf7e592abc1f79260c87aada26f4ea))

## [2.25.0](https://github.com/yschimke/compose-ai-tools/compare/v2.24.0...v2.25.0) (2026-09-25)


### Features

* idiomatic imports and call spelling in generated screens ([#5575](https://github.com/yschimke/compose-ai-tools/issues/5575)) ([2369691](https://github.com/yschimke/compose-ai-tools/commit/236969177f71d24965df489e1d25160f2977ab36))


### Bug Fixes

* **deps:** update rc-players to 1.75.0 ([#5572](https://github.com/yschimke/compose-ai-tools/issues/5572)) ([da3c798](https://github.com/yschimke/compose-ai-tools/commit/da3c79876fd8bf47e7801ef763ac983ea437473c))

## [2.24.0](https://github.com/yschimke/compose-ai-tools/compare/v2.23.0...v2.24.0) (2026-09-24)


### Features

* generate member reads and calls on an explicit chain receiver ([#5569](https://github.com/yschimke/compose-ai-tools/issues/5569)) ([ed1b9fa](https://github.com/yschimke/compose-ai-tools/commit/ed1b9fafce5d1c663d3af257d53fb3098fc031b4))

## [2.23.0](https://github.com/yschimke/compose-ai-tools/compare/v2.22.4...v2.23.0) (2026-09-24)


### Features

* move CapturingWearWidgetPreview to Glance Wear alpha19's preview API ([#5566](https://github.com/yschimke/compose-ai-tools/issues/5566)) ([d76c128](https://github.com/yschimke/compose-ai-tools/commit/d76c1286a9c8291e401969fc3d93daf3544e5f6f))

## [2.22.4](https://github.com/yschimke/compose-ai-tools/compare/v2.22.3...v2.22.4) (2026-09-24)


### Bug Fixes

* isolate preview publishing credentials ([#5560](https://github.com/yschimke/compose-ai-tools/issues/5560)) ([9030f5a](https://github.com/yschimke/compose-ai-tools/commit/9030f5a1f1c34a2a1c239f2030f9c40bb0af7336))
* keep extracted renderer .class files off the render classpath ([#5563](https://github.com/yschimke/compose-ai-tools/issues/5563)) ([093f731](https://github.com/yschimke/compose-ai-tools/commit/093f7315be0cd3f564915b302e6d9023879f816e))

## [2.22.3](https://github.com/yschimke/compose-ai-tools/compare/v2.22.2...v2.22.3) (2026-09-23)


### Bug Fixes

* publish preview artifacts to output repositories ([#5556](https://github.com/yschimke/compose-ai-tools/issues/5556)) ([477ff93](https://github.com/yschimke/compose-ai-tools/commit/477ff93a507532621bda3be44b2d7e676d0a831e))

## [2.22.2](https://github.com/yschimke/compose-ai-tools/compare/v2.22.1...v2.22.2) (2026-09-22)


### Bug Fixes

* **catalog:** publish semantics-only annotation layers ([#5553](https://github.com/yschimke/compose-ai-tools/issues/5553)) ([e1279c5](https://github.com/yschimke/compose-ai-tools/commit/e1279c530dcaa4ff47500d4072676721800a3c8d))

## [2.22.1](https://github.com/yschimke/compose-ai-tools/compare/v2.22.0...v2.22.1) (2026-09-22)


### Bug Fixes

* publish strict UI builder runtime v2 manifests ([#5549](https://github.com/yschimke/compose-ai-tools/issues/5549)) ([d6e36a9](https://github.com/yschimke/compose-ai-tools/commit/d6e36a9d24c9e12755ec2facf992fee0f14aa7fe))

## [2.22.0](https://github.com/yschimke/compose-ai-tools/compare/v2.21.2...v2.22.0) (2026-09-22)


### Features

* publish catalog source export adapters ([#5537](https://github.com/yschimke/compose-ai-tools/issues/5537)) ([40a7a8c](https://github.com/yschimke/compose-ai-tools/commit/40a7a8c7224bfda17eb2af10d1bbc6e8e3132885))
* support external artifact repositories ([#5541](https://github.com/yschimke/compose-ai-tools/issues/5541)) ([6461e1b](https://github.com/yschimke/compose-ai-tools/commit/6461e1bb26bfb38634ad425b6d004d7366d6c6af))

## [2.21.2](https://github.com/yschimke/compose-ai-tools/compare/v2.21.1...v2.21.2) (2026-09-22)


### Bug Fixes

* accept Remote Compose runtime metadata ([#5534](https://github.com/yschimke/compose-ai-tools/issues/5534)) ([4671a53](https://github.com/yschimke/compose-ai-tools/commit/4671a5398876c69de0d7f58917dbfcb8be882b99))
* discover components in remote material projects ([#5535](https://github.com/yschimke/compose-ai-tools/issues/5535)) ([353b5d5](https://github.com/yschimke/compose-ai-tools/commit/353b5d598bf28b0858e24591366242a3454a17e8))
* **install:** retry bootstrap downloads ([#5529](https://github.com/yschimke/compose-ai-tools/issues/5529)) ([c51f9d9](https://github.com/yschimke/compose-ai-tools/commit/c51f9d97c6f5ab5430a2b64a66603c7125a979f0))

## [2.21.1](https://github.com/yschimke/compose-ai-tools/compare/v2.21.0...v2.21.1) (2026-09-20)


### Bug Fixes

* **release:** skip unchanged Maven publications ([#5527](https://github.com/yschimke/compose-ai-tools/issues/5527)) ([6597c8d](https://github.com/yschimke/compose-ai-tools/commit/6597c8d1265e394f8a2e1bb260d3375e56d36fde))

## [2.21.0](https://github.com/yschimke/compose-ai-tools/compare/v2.20.0...v2.21.0) (2026-09-20)


### Features

* **design-artifacts:** check out catalog renderer sources ([#5523](https://github.com/yschimke/compose-ai-tools/issues/5523)) ([5192358](https://github.com/yschimke/compose-ai-tools/commit/5192358c0781ce7877e2a5207cf69e60bab6b009))
* **ui-builder:** publish catalog render contracts ([#5522](https://github.com/yschimke/compose-ai-tools/issues/5522)) ([475d2fe](https://github.com/yschimke/compose-ai-tools/commit/475d2fe976846fdb9f12c2d24ed57704fa3ed346))


### Bug Fixes

* **ui-builder:** diagnose resolved canvas policy ([#5525](https://github.com/yschimke/compose-ai-tools/issues/5525)) ([f33566d](https://github.com/yschimke/compose-ai-tools/commit/f33566d6d081881850a5b955f18310f6ff9b63fa))

## [2.20.0](https://github.com/yschimke/compose-ai-tools/compare/v2.19.0...v2.20.0) (2026-09-20)


### Features

* publish catalog-owned UI builder runtimes ([#5519](https://github.com/yschimke/compose-ai-tools/issues/5519)) ([4bf890f](https://github.com/yschimke/compose-ai-tools/commit/4bf890fa9c0982147e779c9e49ef79a2da4442f9))

## [2.19.0](https://github.com/yschimke/compose-ai-tools/compare/v2.18.1...v2.19.0) (2026-09-20)


### Features

* carry a catalog's editing-canvas mock into ui-builder.json ([#5514](https://github.com/yschimke/compose-ai-tools/issues/5514)) ([1b9f3fe](https://github.com/yschimke/compose-ai-tools/commit/1b9f3feb836a0c1ccdfbee29aa6470b73e109002))
* house model lineup doc, leaderboard refresh and opencode bootstrap ([#5511](https://github.com/yschimke/compose-ai-tools/issues/5511)) ([8b76e0c](https://github.com/yschimke/compose-ai-tools/commit/8b76e0c3bc61b5c8162c0f2f2a330317e24bc69c))


### Bug Fixes

* **cli:** accurate launcher flag notes, and design verbs pick up the stored grant ([#5501](https://github.com/yschimke/compose-ai-tools/issues/5501)) ([52fb869](https://github.com/yschimke/compose-ai-tools/commit/52fb8693039bc77fc65609e7fbe9cd75b9ff5631))
* **cli:** launcher allowlists cover the server's documented flags ([#5508](https://github.com/yschimke/compose-ai-tools/issues/5508)) ([34e087f](https://github.com/yschimke/compose-ai-tools/commit/34e087f80af38c669e3bc65a620293f5a13a78f6))
* **deps:** align remote compose players through BOM ([#5517](https://github.com/yschimke/compose-ai-tools/issues/5517)) ([03ca042](https://github.com/yschimke/compose-ai-tools/commit/03ca042bc582c276897d744471e572c2e365e66b))
* **deps:** consume the contracts line through its published BOM ([#5509](https://github.com/yschimke/compose-ai-tools/issues/5509)) ([f1e5c3f](https://github.com/yschimke/compose-ai-tools/commit/f1e5c3f109cdee3968d7dcaa7d66d1afb37d7679))
* **deps:** update compose-preview-contracts ([#5498](https://github.com/yschimke/compose-ai-tools/issues/5498)) ([c48744c](https://github.com/yschimke/compose-ai-tools/commit/c48744c941ee2e30f1eea728b5afba9a950a35ee))
* **deps:** update dependency ee.schimke.composeai:compose-preview-contracts-bom to v3.3.0 ([#5516](https://github.com/yschimke/compose-ai-tools/issues/5516)) ([f4e8dc5](https://github.com/yschimke/compose-ai-tools/commit/f4e8dc513e366e2a0102eb4c2d2d0b0f2dc17d0a))
* **deps:** update dependency ee.schimke.composeai:compose-preview-daemon-bom to v3.8.3 ([#5497](https://github.com/yschimke/compose-ai-tools/issues/5497)) ([a96fcb5](https://github.com/yschimke/compose-ai-tools/commit/a96fcb5ac84202246e4361f42dc288fd2df2b573))
* **deps:** update dependency ee.schimke.composeai:data-layoutinspector-core to v3.1.1 ([#5505](https://github.com/yschimke/compose-ai-tools/issues/5505)) ([5d46535](https://github.com/yschimke/compose-ai-tools/commit/5d46535239d5a830adcb4226acd43eeeddd26777))
* **deps:** update dependency ee.schimke.composeai:rc-player-compose to v1.67.0 ([#5515](https://github.com/yschimke/compose-ai-tools/issues/5515)) ([90da07f](https://github.com/yschimke/compose-ai-tools/commit/90da07f2168e4f75931b69c8b000be6d8b49b9e4))
* **deps:** update ktor to v3.6.0 ([#5494](https://github.com/yschimke/compose-ai-tools/issues/5494)) ([dc515b5](https://github.com/yschimke/compose-ai-tools/commit/dc515b5e9644b32e5a4cc112f7555bcf6fcdae4b))
* **deps:** update rc-players to v1.65.0 ([#5499](https://github.com/yschimke/compose-ai-tools/issues/5499)) ([60538c3](https://github.com/yschimke/compose-ai-tools/commit/60538c380790825a226f146e61eafa1f7fc7052b))
* **deps:** update rc-players to v1.66.0 ([#5507](https://github.com/yschimke/compose-ai-tools/issues/5507)) ([69b1fd7](https://github.com/yschimke/compose-ai-tools/commit/69b1fd7ee028693998d97b1f6b2512d524153ae0))
* model-board bootstrap installs and requires opencode V2 ([#5512](https://github.com/yschimke/compose-ai-tools/issues/5512)) ([3f7809e](https://github.com/yschimke/compose-ai-tools/commit/3f7809e628e93d4c5fb0be3f1a1fae121c9ee4c6))

## [2.18.1](https://github.com/yschimke/compose-ai-tools/compare/v2.18.0...v2.18.1) (2026-09-17)


### Bug Fixes

* **build:** read the publish baseline from Central, and fix the recovery path ([#5490](https://github.com/yschimke/compose-ai-tools/issues/5490)) ([206ba98](https://github.com/yschimke/compose-ai-tools/commit/206ba9865ce37e42348c570f92236b7b195ed585))
* **build:** stop the publish plan killing the release from the included build ([#5487](https://github.com/yschimke/compose-ai-tools/issues/5487)) ([1ce35f7](https://github.com/yschimke/compose-ai-tools/commit/1ce35f745509fedd761803cde18d31cf3e0712c7))

## [2.18.0](https://github.com/yschimke/compose-ai-tools/compare/v2.17.0...v2.18.0) (2026-09-16)


### Features

* **build:** publish a BOM for every coordinate this repository ships ([#5483](https://github.com/yschimke/compose-ai-tools/issues/5483)) ([d21ef62](https://github.com/yschimke/compose-ai-tools/commit/d21ef6200adf93f5acab50264d73b79852a8aba4))
* **build:** publish only the modules a release changes ([#5485](https://github.com/yschimke/compose-ai-tools/issues/5485)) ([35748fd](https://github.com/yschimke/compose-ai-tools/commit/35748fd875f460bddd1488b83667f7c03a6bd264))
* **deps:** take daemon 3.8.0 and contracts 3.0.0, and their builders ([#5484](https://github.com/yschimke/compose-ai-tools/issues/5484)) ([6651e4b](https://github.com/yschimke/compose-ai-tools/commit/6651e4b4d37bb7160765d9455ad019aec329cfbd))


### Bug Fixes

* **ci:** repair the publish plan's history and the daemon-launch schema gate ([#5486](https://github.com/yschimke/compose-ai-tools/issues/5486)) ([0d93b1c](https://github.com/yschimke/compose-ai-tools/commit/0d93b1c54e5a276a93351a199bd49c5d0bc6dc2a))
* **deps:** pin the daemon at 3.6.1, the revert consumers actually need ([#5481](https://github.com/yschimke/compose-ai-tools/issues/5481)) ([cbe28bc](https://github.com/yschimke/compose-ai-tools/commit/cbe28bcbe6291d0cbc9cca04c4753c8af8ddc466))

## [2.17.0](https://github.com/yschimke/compose-ai-tools/compare/v2.16.0...v2.17.0) (2026-09-16)


### Features

* a container structural role, and the five things a builtin could not say ([#5476](https://github.com/yschimke/compose-ai-tools/issues/5476)) ([93d8735](https://github.com/yschimke/compose-ai-tools/commit/93d8735069168fe3670ab754f0301f94a97ee17d))
* **design-pages:** carry and verify shared background plates ([#5474](https://github.com/yschimke/compose-ai-tools/issues/5474)) ([28e9c68](https://github.com/yschimke/compose-ai-tools/commit/28e9c68de45e67077d3903d5c641f23c17424982))
* let a catalog assert that no face lost its variation axes ([#5478](https://github.com/yschimke/compose-ai-tools/issues/5478)) ([875c002](https://github.com/yschimke/compose-ai-tools/commit/875c00215a99e1576e8a594f5a07aa4be88495fa))
* let a render assertion be a function, not only a declared path ([#5471](https://github.com/yschimke/compose-ai-tools/issues/5471)) ([78fda46](https://github.com/yschimke/compose-ai-tools/commit/78fda46b136e2605af01d7795fbb959303a69e12))


### Bug Fixes

* regenerate the render-host ABI dump for the design-pages accessors ([#5477](https://github.com/yschimke/compose-ai-tools/issues/5477)) ([8432a6b](https://github.com/yschimke/compose-ai-tools/commit/8432a6b886da4f83b8f55ebe61c8b3febca23330))

## [2.16.0](https://github.com/yschimke/compose-ai-tools/compare/v2.15.0...v2.16.0) (2026-09-16)


### Features

* assert declared render properties against the data products a render writes ([#5468](https://github.com/yschimke/compose-ai-tools/issues/5468)) ([33032d4](https://github.com/yschimke/compose-ai-tools/commit/33032d4b278c3a4050ae32e282586db65177f310))


### Bug Fixes

* **ci:** scope each design-artifacts lane against what it last rendered ([#5465](https://github.com/yschimke/compose-ai-tools/issues/5465)) ([5a8a99c](https://github.com/yschimke/compose-ai-tools/commit/5a8a99c42e498aba9d7164449cd869442b6f60f4))
* **deps:** update compose-preview-contracts to v2.19.0 ([#5469](https://github.com/yschimke/compose-ai-tools/issues/5469)) ([017e063](https://github.com/yschimke/compose-ai-tools/commit/017e0633e64c9fa8c0ef3857eb549971d663ff15))
* **deps:** update compose-preview-daemon to v3.4.8 ([#5460](https://github.com/yschimke/compose-ai-tools/issues/5460)) ([bb586d4](https://github.com/yschimke/compose-ai-tools/commit/bb586d4d1fa267df3e4bf1ba48ea5bb06218e0fc))
* **deps:** update compose-preview-daemon to v3.4.9 ([#5466](https://github.com/yschimke/compose-ai-tools/issues/5466)) ([0705e99](https://github.com/yschimke/compose-ai-tools/commit/0705e991873a0858eadb0cae73edb61e4aa9c7a5))
* **deps:** update rc-players to v1.61.1 ([#5462](https://github.com/yschimke/compose-ai-tools/issues/5462)) ([47f4e63](https://github.com/yschimke/compose-ai-tools/commit/47f4e63fd0f488f2ed89db4b28a807f4d7db3544))
* **deps:** update rc-players to v1.63.0 ([#5464](https://github.com/yschimke/compose-ai-tools/issues/5464)) ([a5bbe21](https://github.com/yschimke/compose-ai-tools/commit/a5bbe21ff0d3269abefcc898222a57e5282b771a))

## [2.15.0](https://github.com/yschimke/compose-ai-tools/compare/v2.14.1...v2.15.0) (2026-09-15)


### Features

* **design-pages:** support per-catalog importer configs ([#5456](https://github.com/yschimke/compose-ai-tools/issues/5456)) ([9506974](https://github.com/yschimke/compose-ai-tools/commit/9506974550ca95c5c2a6c61bb9bfa65a87e32ff0))

## [2.14.1](https://github.com/yschimke/compose-ai-tools/compare/v2.14.0...v2.14.1) (2026-09-14)


### Bug Fixes

* **ui-builder:** honor authored record identities ([#5452](https://github.com/yschimke/compose-ai-tools/issues/5452)) ([95dfe02](https://github.com/yschimke/compose-ai-tools/commit/95dfe025e885904542a32fb8352a2b1b11058ce5))

## [2.14.0](https://github.com/yschimke/compose-ai-tools/compare/v2.13.1...v2.14.0) (2026-09-14)


### Features

* expose Glimmer environments as a catalog axis ([#5449](https://github.com/yschimke/compose-ai-tools/issues/5449)) ([495cbf6](https://github.com/yschimke/compose-ai-tools/commit/495cbf62063c42ac04e1bf95a265dbacb22aa46b))
* **ui-builder:** publish catalog evolution metadata ([#5447](https://github.com/yschimke/compose-ai-tools/issues/5447)) ([b7c26b7](https://github.com/yschimke/compose-ai-tools/commit/b7c26b721dd7a6f65eb119c4f41fe85ee5496f45))

## [2.13.1](https://github.com/yschimke/compose-ai-tools/compare/v2.13.0...v2.13.1) (2026-09-13)


### Bug Fixes

* **design-artifacts:** publish a system's design pages only for the kit it reproduces ([#5439](https://github.com/yschimke/compose-ai-tools/issues/5439)) ([c34581b](https://github.com/yschimke/compose-ai-tools/commit/c34581b4dbe45abce63d9740130f9e7246a2841a))

## [2.13.0](https://github.com/yschimke/compose-ai-tools/compare/v2.12.0...v2.13.0) (2026-09-12)


### Features

* **cli:** install the newest preview server rather than a pinned one, and stop consuming its Maven jar (breaking) ([#5436](https://github.com/yschimke/compose-ai-tools/issues/5436)) ([dd93673](https://github.com/yschimke/compose-ai-tools/commit/dd936737bf47c930f783727852e598aa2b205819))
* **discovery:** measure Glimmer stickers against the glasses display ([#5435](https://github.com/yschimke/compose-ai-tools/issues/5435)) ([39ca297](https://github.com/yschimke/compose-ai-tools/commit/39ca29713d2f7123039e3b7c70b00f5cd95b9167))


### Bug Fixes

* **ci:** retry the CLI download on connection resets, not just refusals ([#5433](https://github.com/yschimke/compose-ai-tools/issues/5433)) ([61adcd6](https://github.com/yschimke/compose-ai-tools/commit/61adcd6bad6f116e0803f9cea0dcf94f4ad4d8c1))

## [2.12.0](https://github.com/yschimke/compose-ai-tools/compare/v2.11.1...v2.12.0) (2026-09-12)


### Features

* **design-artifacts:** let a spec declare where a component's source lives ([#5429](https://github.com/yschimke/compose-ai-tools/issues/5429)) ([8ad4227](https://github.com/yschimke/compose-ai-tools/commit/8ad4227005c9ab30b001a1e624e29971958fd914))

## [2.11.1](https://github.com/yschimke/compose-ai-tools/compare/v2.11.0...v2.11.1) (2026-09-12)


### Bug Fixes

* **plugin:** let a KMP-Android module pack a bundle ([#5423](https://github.com/yschimke/compose-ai-tools/issues/5423)) ([fe81c1c](https://github.com/yschimke/compose-ai-tools/commit/fe81c1ceadd9bce106e640d01b02ce36fccc208c))

## [2.11.0](https://github.com/yschimke/compose-ai-tools/compare/v2.10.0...v2.11.0) (2026-09-11)


### Features

* **screen-model:** generate stateful loops and reusable composables ([#5383](https://github.com/yschimke/compose-ai-tools/issues/5383)) ([ec4aa70](https://github.com/yschimke/compose-ai-tools/commit/ec4aa708303c756e9722105bb9a8208ba45fcd76))


### Bug Fixes

* **deps:** take the daemon line to 3.4.3 so `related` is readable ([#5421](https://github.com/yschimke/compose-ai-tools/issues/5421)) ([74a8e0b](https://github.com/yschimke/compose-ai-tools/commit/74a8e0b1a2b9c2001de8a232549006f4c3aa9fdf))
* **deps:** update compose-preview-contracts to v2.17.0 ([#5412](https://github.com/yschimke/compose-ai-tools/issues/5412)) ([3ee5414](https://github.com/yschimke/compose-ai-tools/commit/3ee5414438056755ad99a9971167180ca3925c2f))
* **deps:** update dependency ee.schimke.composeai:compose-preview-serve to v3.24.0 ([#5413](https://github.com/yschimke/compose-ai-tools/issues/5413)) ([8ae3f85](https://github.com/yschimke/compose-ai-tools/commit/8ae3f8545e84d42620bbc14f23ed8c57b737539a))
* generate Wear theme catalogs with daemon annotations ([#5415](https://github.com/yschimke/compose-ai-tools/issues/5415)) ([aa8923d](https://github.com/yschimke/compose-ai-tools/commit/aa8923d95a39ed1667d4b2914d0e56627ff3b649))

## [2.10.0](https://github.com/yschimke/compose-ai-tools/compare/v2.9.0...v2.10.0) (2026-09-11)


### Features

* **remote-json:** compile exact decimal comparisons ([#5407](https://github.com/yschimke/compose-ai-tools/issues/5407)) ([bb83a97](https://github.com/yschimke/compose-ai-tools/commit/bb83a9756ab530179b001be30bbf60ea241516a6))
* **remote-json:** preserve independent mutable string state ([#5406](https://github.com/yschimke/compose-ai-tools/issues/5406)) ([e114eb4](https://github.com/yschimke/compose-ai-tools/commit/e114eb4ae2563a071cac4ff3948724ccb83beec0))
* **ui-builder:** let a builtin slot state how many children it admits ([#5408](https://github.com/yschimke/compose-ai-tools/issues/5408)) ([0587fb0](https://github.com/yschimke/compose-ai-tools/commit/0587fb02c6f07063b31a7c854bd08c638c721593))


### Bug Fixes

* **render-host:** preserve playground preview dimensions ([#5404](https://github.com/yschimke/compose-ai-tools/issues/5404)) ([46daa70](https://github.com/yschimke/compose-ai-tools/commit/46daa709efdb3158d9eaa2f977e75ad729a23e0b))

## [2.9.0](https://github.com/yschimke/compose-ai-tools/compare/v2.8.1...v2.9.0) (2026-09-11)


### Features

* **design-artifacts:** publish a generic `related` list on catalog components ([#5399](https://github.com/yschimke/compose-ai-tools/issues/5399)) ([c33231d](https://github.com/yschimke/compose-ai-tools/commit/c33231df707d024235fb0a4c0787e7b9d048fb36))
* **discovery:** read `@CatalogComponent(related = ...)` into the catalog inventory ([#5401](https://github.com/yschimke/compose-ai-tools/issues/5401)) ([5ac79c4](https://github.com/yschimke/compose-ai-tools/commit/5ac79c477ecb2f1ee6eff5ce6147145815b2fb26))
* **plugin:** render one module's previews on another module's lane ([#5402](https://github.com/yschimke/compose-ai-tools/issues/5402)) ([a807df1](https://github.com/yschimke/compose-ai-tools/commit/a807df1968534f82eed81829293035bd2dffa5e3))

## [2.8.1](https://github.com/yschimke/compose-ai-tools/compare/v2.8.0...v2.8.1) (2026-09-11)


### Bug Fixes

* **deps:** update compose-preview-daemon to v3.3.0 ([#5394](https://github.com/yschimke/compose-ai-tools/issues/5394)) ([8e74577](https://github.com/yschimke/compose-ai-tools/commit/8e74577d5cb66bdd7b733f3b0242c2af73b5ccc2))
* **usage-source-psi:** register an extensions storage before parsing ([#5393](https://github.com/yschimke/compose-ai-tools/issues/5393)) ([1b32efd](https://github.com/yschimke/compose-ai-tools/commit/1b32efdb80039be699c934a9776cc860f205a314))

## [2.8.0](https://github.com/yschimke/compose-ai-tools/compare/v2.7.0...v2.8.0) (2026-09-11)


### Features

* **plugin:** give com.android.kotlin.multiplatform.library the Robolectric lane ([#5375](https://github.com/yschimke/compose-ai-tools/issues/5375)) ([8e3eddc](https://github.com/yschimke/compose-ai-tools/commit/8e3eddcbada3a90d888b461a74cdf7afdd4d554e))


### Bug Fixes

* **build:** stop the schema-metadata task capturing the build script ([#5391](https://github.com/yschimke/compose-ai-tools/issues/5391)) ([bf48803](https://github.com/yschimke/compose-ai-tools/commit/bf48803e8c6660087bf76dc43a7c9874f3646b1d))
* **bundle:** forward the font and svg opt-outs to the Android child JVM ([#5371](https://github.com/yschimke/compose-ai-tools/issues/5371)) ([5694b4a](https://github.com/yschimke/compose-ai-tools/commit/5694b4a6a51520710bfc12f49fd7de1531288a95))
* **deps:** update compose-ai-tools to v2.16.0 ([#5387](https://github.com/yschimke/compose-ai-tools/issues/5387)) ([08124df](https://github.com/yschimke/compose-ai-tools/commit/08124dfe139f0ed7e80a3c9d045eb1f0b34b6d91))
* **deps:** update compose-preview-contracts to v2.16.0 ([#5388](https://github.com/yschimke/compose-ai-tools/issues/5388)) ([c9c7942](https://github.com/yschimke/compose-ai-tools/commit/c9c794237ce74d0a13a8cc5d9f0d9eb5bdbb731f))
* **deps:** update dependency ee.schimke.composeai:compose-preview-serve to v3.23.0 ([#5389](https://github.com/yschimke/compose-ai-tools/issues/5389)) ([413e603](https://github.com/yschimke/compose-ai-tools/commit/413e60369220936c6903ce7b011cc4141aaf0445))
* **deps:** update dependency org.robolectric:robolectric to v4.17 ([#5384](https://github.com/yschimke/compose-ai-tools/issues/5384)) ([f34f700](https://github.com/yschimke/compose-ai-tools/commit/f34f700dde6e0a36dd77ac775c4764b8a37e5f95))
* **deps:** update kotlin to v2.4.20 ([#5385](https://github.com/yschimke/compose-ai-tools/issues/5385)) ([3a97978](https://github.com/yschimke/compose-ai-tools/commit/3a97978bb6c32f7291f9f72d097c6856029cc1a3))
* **deps:** update rc-players to v1.60.2 ([#5386](https://github.com/yschimke/compose-ai-tools/issues/5386)) ([bd9903d](https://github.com/yschimke/compose-ai-tools/commit/bd9903d734e6af8791d495d99284a415837fac73))
* **design-artifacts:** report the CMP/Wasm first-frame budget, stop gating on it ([#5381](https://github.com/yschimke/compose-ai-tools/issues/5381)) ([99b81ce](https://github.com/yschimke/compose-ai-tools/commit/99b81cebaa1085056a00364c57e788ebc26c4762))
* **plugin:** decide the KMP-Android lane after the plugins block, not during it ([#5380](https://github.com/yschimke/compose-ai-tools/issues/5380)) ([c5a8d18](https://github.com/yschimke/compose-ai-tools/commit/c5a8d1852a70dc2a8343dc105cd4c0b23196dd70))
* **plugin:** read the doctor's lane from the task graph, not the request ([#5377](https://github.com/yschimke/compose-ai-tools/issues/5377)) ([4037147](https://github.com/yschimke/compose-ai-tools/commit/4037147903b78796bf69bc18e5a9f45ce7acea8f))
* **plugin:** stop the KMP-Android lane leaking into modules that didn't ask ([#5376](https://github.com/yschimke/compose-ai-tools/issues/5376)) ([123eb39](https://github.com/yschimke/compose-ai-tools/commit/123eb39620c7f3ba7063258137fceb1a08ef26eb))
* publish design reference match scores ([#5374](https://github.com/yschimke/compose-ai-tools/issues/5374)) ([59eb6da](https://github.com/yschimke/compose-ai-tools/commit/59eb6da9e161d76b3942e181b7ac9c7889b0f17c))
* **ui-builder:** keep an excluded component off the shelf ([#5378](https://github.com/yschimke/compose-ai-tools/issues/5378)) ([502fb1c](https://github.com/yschimke/compose-ai-tools/commit/502fb1c721d8052d39aa50a62872fe5969887e0b))

## [2.7.0](https://github.com/yschimke/compose-ai-tools/compare/v2.6.0...v2.7.0) (2026-09-10)


### Features

* add Remote Compose JSON support (`:remotecompose-json`, `compose-preview rc`) ([#5370](https://github.com/yschimke/compose-ai-tools/issues/5370)) ([c26092b](https://github.com/yschimke/compose-ai-tools/commit/c26092bc6017d38c3735f8673fb78778f87eec2e))


### Bug Fixes

* **ui-builder:** let the policy schema describe the block catalogs use ([#5367](https://github.com/yschimke/compose-ai-tools/issues/5367)) ([7272f25](https://github.com/yschimke/compose-ai-tools/commit/7272f259a670aa81063a8bc187ff33a9fa92f30c))

## [2.6.0](https://github.com/yschimke/compose-ai-tools/compare/v2.5.0...v2.6.0) (2026-09-10)


### Features

* **release:** publish the whole project every release ([#5365](https://github.com/yschimke/compose-ai-tools/issues/5365)) ([bcb0b1a](https://github.com/yschimke/compose-ai-tools/commit/bcb0b1a0f8be3c13b4162bc6407c4e885c193d14))


### Bug Fixes

* **deps:** regenerate Gradle lockfiles for compose-preview-daemon 3.0.1 ([#5363](https://github.com/yschimke/compose-ai-tools/issues/5363)) ([93e56ec](https://github.com/yschimke/compose-ai-tools/commit/93e56ecb19226df1d5a9783cb3db12410447c989))
* **deps:** take compose-preview-daemon 3.0.1 ([#5356](https://github.com/yschimke/compose-ai-tools/issues/5356)) ([c140216](https://github.com/yschimke/compose-ai-tools/commit/c140216f78438a9b8645697590037e9136e368c5))
* **deps:** update androidx ([#5357](https://github.com/yschimke/compose-ai-tools/issues/5357)) ([a1379fc](https://github.com/yschimke/compose-ai-tools/commit/a1379fc2f4086cca47608081daaf7cc931b2d3ac))
* **deps:** update androidx-compose ([#5358](https://github.com/yschimke/compose-ai-tools/issues/5358)) ([876dd60](https://github.com/yschimke/compose-ai-tools/commit/876dd6000155780db13c6930b15eb7d0448fd8bf))
* **deps:** update androidx-wear to v1.7.0-rc01 ([#5359](https://github.com/yschimke/compose-ai-tools/issues/5359)) ([f829a7e](https://github.com/yschimke/compose-ai-tools/commit/f829a7e8e89c909f3223f0992bba5ec40c66c57c))
* **deps:** update compose-ai-tools to v2.14.0 ([#5360](https://github.com/yschimke/compose-ai-tools/issues/5360)) ([615933a](https://github.com/yschimke/compose-ai-tools/commit/615933aa57b180872bb57d01fcb80747c0b4e2c8))
* **deps:** update compose-preview-contracts to v2.14.0 ([#5361](https://github.com/yschimke/compose-ai-tools/issues/5361)) ([655f7fe](https://github.com/yschimke/compose-ai-tools/commit/655f7fec45d8eb9fb50b83fa1c68d824711cc09c))
* **deps:** update dependency ee.schimke.composeai:compose-preview-serve to v3.22.0 ([#5362](https://github.com/yschimke/compose-ai-tools/issues/5362)) ([9b17cb8](https://github.com/yschimke/compose-ai-tools/commit/9b17cb808d7b9501f01fb8498148fc7d3e54ced0))
* **ui-builder:** name a component by what it is, in the record, in the id, and in the file ([#5354](https://github.com/yschimke/compose-ai-tools/issues/5354)) ([db6dcdd](https://github.com/yschimke/compose-ai-tools/commit/db6dcdd9ba199b988cdae1002d48b81a839e4dc8))

## [2.5.0](https://github.com/yschimke/compose-ai-tools/compare/v2.4.1...v2.5.0) (2026-09-09)


### Features

* fold identical sibling runs into one repeat in generated screens ([#5337](https://github.com/yschimke/compose-ai-tools/issues/5337)) ([5844b3f](https://github.com/yschimke/compose-ai-tools/commit/5844b3fca445a79adf8f0b31fc1379ac5ddbf497))
* fold siblings differing in one literal into the list of their values ([#5343](https://github.com/yschimke/compose-ai-tools/issues/5343)) ([2d30f01](https://github.com/yschimke/compose-ai-tools/commit/2d30f01f67166acf440fa0c52fa3e6af3ba80b16))
* **ui-builder:** let a catalog state a component's vocabulary in its policy file ([#5351](https://github.com/yschimke/compose-ai-tools/issues/5351)) ([56d533d](https://github.com/yschimke/compose-ai-tools/commit/56d533d6affd643d21b809a2d75a7eaa7ab4ec91))


### Bug Fixes

* **deps:** update compose-ai-tools to v2.13.0 ([#5339](https://github.com/yschimke/compose-ai-tools/issues/5339)) ([4279c67](https://github.com/yschimke/compose-ai-tools/commit/4279c678165057d62faff7bc840fd9b9ce9f67a4))
* **deps:** update compose-preview-contracts to v2.13.0 ([#5340](https://github.com/yschimke/compose-ai-tools/issues/5340)) ([25a3870](https://github.com/yschimke/compose-ai-tools/commit/25a3870a84753a0c614ed535b51c8a2635d2e39b))
* **deps:** update dependency ee.schimke.composeai:compose-preview-serve to v3.20.0 ([#5341](https://github.com/yschimke/compose-ai-tools/issues/5341)) ([1c678d7](https://github.com/yschimke/compose-ai-tools/commit/1c678d7dcfbe19bf2b0baf606bbdff5f6684311c))
* **deps:** update rc-players to v1.60.1 ([#5342](https://github.com/yschimke/compose-ai-tools/issues/5342)) ([7ad4544](https://github.com/yschimke/compose-ai-tools/commit/7ad45448643ad2549f023fa1d502a7a196b37a73))
* **discovery:** follow the project's own composables to the component a preview renders ([#5350](https://github.com/yschimke/compose-ai-tools/issues/5350)) ([8d72084](https://github.com/yschimke/compose-ai-tools/commit/8d7208450023d9e5a202ebfc2269afa4233a4285))
* **serve:** stop the theme cache file-name memo growing on unpersistable keys ([#5327](https://github.com/yschimke/compose-ai-tools/issues/5327)) ([dc9a4a3](https://github.com/yschimke/compose-ai-tools/commit/dc9a4a32a53a78139545597492f0d0f192d11c35))


### Performance Improvements

* **daemon:** overlap sandbox worker boots and archive catalog daemon classes ([#5335](https://github.com/yschimke/compose-ai-tools/issues/5335)) ([d282737](https://github.com/yschimke/compose-ai-tools/commit/d28273785e19cfa3cf6736ec71e9bd92cee33752))

## [2.4.1](https://github.com/yschimke/compose-ai-tools/compare/v2.4.0...v2.4.1) (2026-09-09)


### Bug Fixes

* **ci:** decide root-policy reachability from the modules being rendered ([#5323](https://github.com/yschimke/compose-ai-tools/issues/5323)) ([85280a3](https://github.com/yschimke/compose-ai-tools/commit/85280a3b2a8a06c6201f02131eded1babac307d8))
* **ci:** keep the root builder policy in all-module pre-flight validation ([#5320](https://github.com/yschimke/compose-ai-tools/issues/5320)) ([e4e5966](https://github.com/yschimke/compose-ai-tools/commit/e4e59660078556adbf51db2b62de1e8116cc0a22))
* **plugin:** keep build outputs out of the ui-builder template tree ([#5325](https://github.com/yschimke/compose-ai-tools/issues/5325)) ([2160eca](https://github.com/yschimke/compose-ai-tools/commit/2160ecaf10efab386b51d4708c25455a5ae0251f))


### Performance Improvements

* **serve:** stop re-hashing and re-formatting a theme cache file name ([#5324](https://github.com/yschimke/compose-ai-tools/issues/5324)) ([c85da11](https://github.com/yschimke/compose-ai-tools/commit/c85da11f76e8a633a76f5767fd013159d47524ec))

## [2.4.0](https://github.com/yschimke/compose-ai-tools/compare/v2.3.0...v2.4.0) (2026-09-09)


### Features

* **discovery:** publish a catalog's ui-builder.json from @BuilderComponent and a policy file ([#5312](https://github.com/yschimke/compose-ai-tools/issues/5312)) ([b12ee69](https://github.com/yschimke/compose-ai-tools/commit/b12ee694379086f1cb752360875088c7378f5a5b))


### Bug Fixes

* **deps:** update dependency ee.schimke.composeai:compose-preview-serve to v3.18.0 ([#5307](https://github.com/yschimke/compose-ai-tools/issues/5307)) ([8e4da81](https://github.com/yschimke/compose-ai-tools/commit/8e4da81a5a4bbd43b78681471196c91bcff04dd6))
* **deps:** update dependency io.github.classgraph:classgraph to v4.8.195 ([#5304](https://github.com/yschimke/compose-ai-tools/issues/5304)) ([31c13de](https://github.com/yschimke/compose-ai-tools/commit/31c13de0e891b06376b90cf4f34bafb709e144a1))
* **deps:** update roborazzi to v1.74.0 ([#5308](https://github.com/yschimke/compose-ai-tools/issues/5308)) ([bbb5916](https://github.com/yschimke/compose-ai-tools/commit/bbb591658a0f1052a9cda1ae28da1f20a88c5e43))
* **ui-builder:** apply four fixes to the places they were left out of ([#5314](https://github.com/yschimke/compose-ai-tools/issues/5314)) ([57811aa](https://github.com/yschimke/compose-ai-tools/commit/57811aa75b865b7128894e98f1aedc64fdc87349))

## [2.3.0](https://github.com/yschimke/compose-ai-tools/compare/v2.2.4...v2.3.0) (2026-09-08)


### Features

* let a Remote Compose capture defer density to the player ([#5296](https://github.com/yschimke/compose-ai-tools/issues/5296)) ([ede31f6](https://github.com/yschimke/compose-ai-tools/commit/ede31f6127f8298b29a2cfba5ee3d5e974099853))


### Bug Fixes

* carry the figma-svg font warning and refuse to publish boxes ([#5292](https://github.com/yschimke/compose-ai-tools/issues/5292)) ([9037f0c](https://github.com/yschimke/compose-ai-tools/commit/9037f0c3ffe72e61598e2470d6bc3db3c01db276))
* **ci:** treat an absent recovery timestamp as unknown, not as midnight ([#5294](https://github.com/yschimke/compose-ai-tools/issues/5294)) ([a575154](https://github.com/yschimke/compose-ai-tools/commit/a575154149bd95d84935bdf5ba3c1e48ab40e647))
* clear every Kotlin compile warning in the build ([#5293](https://github.com/yschimke/compose-ai-tools/issues/5293)) ([f37fe3e](https://github.com/yschimke/compose-ai-tools/commit/f37fe3e40099be7a0df1f8cae0a869b8696884ee))
* track rc-players 1.59.4 for the font-scale fix ([#5298](https://github.com/yschimke/compose-ai-tools/issues/5298)) ([42efc71](https://github.com/yschimke/compose-ai-tools/commit/42efc710cbc73b15a5f5a7531a8567b556d7d82a))

## [2.2.4](https://github.com/yschimke/compose-ai-tools/compare/v2.2.3...v2.2.4) (2026-09-07)


### Bug Fixes

* **catalog:** annotate each published render from its own semantics tree ([#5286](https://github.com/yschimke/compose-ai-tools/issues/5286)) ([ea7ff88](https://github.com/yschimke/compose-ai-tools/commit/ea7ff88913112ec53d3e3ade4a811549751035f5))
* rebuild gvar when subsetting a variable font ([#5289](https://github.com/yschimke/compose-ai-tools/issues/5289)) ([0989b86](https://github.com/yschimke/compose-ai-tools/commit/0989b862ddbaf73d4cd758f4801b99f45f867d11))
* scope a family's resolved font file to the preview that drew it ([#5290](https://github.com/yschimke/compose-ai-tools/issues/5290)) ([42d615e](https://github.com/yschimke/compose-ai-tools/commit/42d615e06dca9238f87671c3927791fe905a32e2))

## [2.2.3](https://github.com/yschimke/compose-ai-tools/compare/v2.2.2...v2.2.3) (2026-09-07)


### Bug Fixes

* **deps:** update dependency ee.schimke.composeai:compose-preview-serve to v3.16.0 ([#5281](https://github.com/yschimke/compose-ai-tools/issues/5281)) ([279169d](https://github.com/yschimke/compose-ai-tools/commit/279169d4aacc51bd0c4f7a7003f9d7dc1507c332))
* name a family-less text run the family the render recorded ([#5283](https://github.com/yschimke/compose-ai-tools/issues/5283)) ([cb6e5ff](https://github.com/yschimke/compose-ai-tools/commit/cb6e5ff5ec335c9d84e68136eb17e7dc8b73278c))

## [2.2.2](https://github.com/yschimke/compose-ai-tools/compare/v2.2.1...v2.2.2) (2026-09-07)


### Bug Fixes

* give the core train its own line version, not the release tag ([#5277](https://github.com/yschimke/compose-ai-tools/issues/5277)) ([604ff1f](https://github.com/yschimke/compose-ai-tools/commit/604ff1f51726eff0ce74c6aaf1a9a89ccb7b333f))

## [2.2.1](https://github.com/yschimke/compose-ai-tools/compare/v2.2.0...v2.2.1) (2026-09-07)


### Bug Fixes

* report the file an Android file-backed face was built from ([#5273](https://github.com/yschimke/compose-ai-tools/issues/5273)) ([a46d0b3](https://github.com/yschimke/compose-ai-tools/commit/a46d0b3d34a6f9dbd545c370b03d7678787ff2d0))

## [2.2.0](https://github.com/yschimke/compose-ai-tools/compare/v2.1.1...v2.2.0) (2026-09-07)


### Features

* **cli:** compose-preview design, a launcher for the server's design command ([#5261](https://github.com/yschimke/compose-ai-tools/issues/5261)) ([c885e54](https://github.com/yschimke/compose-ai-tools/commit/c885e549e03565b3a497c224b1a910a6c4bcb465))
* **remotecompose:** make the render-time player configurable, CMP by default ([#5263](https://github.com/yschimke/compose-ai-tools/issues/5263)) ([1a76d42](https://github.com/yschimke/compose-ai-tools/commit/1a76d42e945064707f19e357b5c58ee58e485d07))


### Bug Fixes

* **deps:** update compose-ai-tools to v2.11.0 ([#5264](https://github.com/yschimke/compose-ai-tools/issues/5264)) ([d1a9f22](https://github.com/yschimke/compose-ai-tools/commit/d1a9f22d419bde9d4b3be72ba185109e39b8c7da))
* **deps:** update compose-preview-contracts to v2.11.0 ([#5265](https://github.com/yschimke/compose-ai-tools/issues/5265)) ([be6769f](https://github.com/yschimke/compose-ai-tools/commit/be6769fd8e8682b015b3295b8a1db48662b71a88))
* **deps:** update dependency ee.schimke.composeai:compose-preview-serve to v3.13.0 ([#5266](https://github.com/yschimke/compose-ai-tools/issues/5266)) ([04cb044](https://github.com/yschimke/compose-ai-tools/commit/04cb044a0da7d1c1d83204a0f7e31172133cea08))
* **deps:** update rc-players to 1.59.3 ([#5267](https://github.com/yschimke/compose-ai-tools/issues/5267)) ([d3d2362](https://github.com/yschimke/compose-ai-tools/commit/d3d236261728eae1a45a82bcad739c9d70d740c8))
* **samples:** regenerate the Wear widget fixture from the current generator ([#5258](https://github.com/yschimke/compose-ai-tools/issues/5258)) ([fe34afc](https://github.com/yschimke/compose-ai-tools/commit/fe34afcd3714cc081ca3f857d96e47c487be752f))

## [2.1.1](https://github.com/yschimke/compose-ai-tools/compare/v2.1.0...v2.1.1) (2026-09-06)


### Bug Fixes

* let Create Release Tag use a token that can create a ref ([#5255](https://github.com/yschimke/compose-ai-tools/issues/5255)) ([318975e](https://github.com/yschimke/compose-ai-tools/commit/318975e5c9f84f10b1d31b01beaa3426a49a5ce2))
* merge the duplicate env block that broke the v2.1.0 release ([#5252](https://github.com/yschimke/compose-ai-tools/issues/5252)) ([bc094ab](https://github.com/yschimke/compose-ai-tools/commit/bc094abeb060f4182e677b33b26b9119a1c3e511))
* pin published preview-runtimes to the line that actually published ([#5253](https://github.com/yschimke/compose-ai-tools/issues/5253)) ([04852ad](https://github.com/yschimke/compose-ai-tools/commit/04852ade1c86573269b472b6d46fd13f659e531d))

## [2.1.0](https://github.com/yschimke/compose-ai-tools/compare/v2.0.0...v2.1.0) (2026-09-06)


### Features

* give data/ its own Maven version line, inert until wired ([#5249](https://github.com/yschimke/compose-ai-tools/issues/5249)) ([7dbd10f](https://github.com/yschimke/compose-ai-tools/commit/7dbd10f378bc13b09a4518a91480765ef07ae241))
* publish to Maven Central only when a published module changed ([#5246](https://github.com/yschimke/compose-ai-tools/issues/5246)) ([cae5f93](https://github.com/yschimke/compose-ai-tools/commit/cae5f9371e50d03076fbeb5f74b1d74fe3cb3c1a))
* resolve the Gradle plugin at a separate Maven-line version ([#5245](https://github.com/yschimke/compose-ai-tools/issues/5245)) ([d1db6ca](https://github.com/yschimke/compose-ai-tools/commit/d1db6ca1fcecaca74c2c52b39739d27b97577ec6))
* **screen:** draw a generated screen on the devices its design named ([#5248](https://github.com/yschimke/compose-ai-tools/issues/5248)) ([96467ea](https://github.com/yschimke/compose-ai-tools/commit/96467ea819672a6c1cc1f62895b8506615c5df45))


### Bug Fixes

* **scroll:** stop LONG repeating top-pinned chrome at every seam ([#5236](https://github.com/yschimke/compose-ai-tools/issues/5236)) ([9c568c2](https://github.com/yschimke/compose-ai-tools/commit/9c568c2f4029cd77a3cb8e55935e039f5b5be11b))
* stop the root build file being enumerated as a published module ([#5250](https://github.com/yschimke/compose-ai-tools/issues/5250)) ([dc988f9](https://github.com/yschimke/compose-ai-tools/commit/dc988f9c485e412d89f2f04bb86d40d7bc1edddd))

## [2.0.0](https://github.com/yschimke/compose-ai-tools/compare/v1.85.0...v2.0.0) (2026-09-06)


### ⚠ BREAKING CHANGES

* adopt minor-only versioning and cut 2.0.0 as the last major ([#5229](https://github.com/yschimke/compose-ai-tools/issues/5229))

### Features

* adopt minor-only versioning and cut 2.0.0 as the last major ([#5229](https://github.com/yschimke/compose-ai-tools/issues/5229)) ([ff4ae6b](https://github.com/yschimke/compose-ai-tools/commit/ff4ae6bc4ab49015ada99b44b331965b631a3e4f))
* **screen:** let a generated screen preview at every reference size, not just its own ([#5230](https://github.com/yschimke/compose-ai-tools/issues/5230)) ([aa3377d](https://github.com/yschimke/compose-ai-tools/commit/aa3377deadb26f609c45b7aec5306037c3b07c5a))


### Bug Fixes

* **discovery:** a Wear widget preview's device is a scratch canvas, not its footprint ([#5225](https://github.com/yschimke/compose-ai-tools/issues/5225)) ([60f3010](https://github.com/yschimke/compose-ai-tools/commit/60f30104f005c1fe8ceafd111d2397b38ca816b2))

## [1.85.0](https://github.com/yschimke/compose-ai-tools/compare/v1.84.0...v1.85.0) (2026-09-06)


### Features

* **design-artifacts:** publish the component record beside catalog.json ([#5222](https://github.com/yschimke/compose-ai-tools/issues/5222)) ([2c4e6ae](https://github.com/yschimke/compose-ai-tools/commit/2c4e6ae2da5674c8405b2a97f21e3f3874f0b52b))


### Bug Fixes

* **discovery:** look through a theme lambda Kotlin 2.3+ stores as a static method ([#5224](https://github.com/yschimke/compose-ai-tools/issues/5224)) ([66c4eaa](https://github.com/yschimke/compose-ai-tools/commit/66c4eaa01eedb0f8c60d87fa901c5c4db23b3ceb))

## [1.84.0](https://github.com/yschimke/compose-ai-tools/compare/v1.83.0...v1.84.0) (2026-09-06)


### Features

* **screen:** express a lambda that returns a value, and check what it returns ([#5219](https://github.com/yschimke/compose-ai-tools/issues/5219)) ([9efa10a](https://github.com/yschimke/compose-ai-tools/commit/9efa10a676e7059c2021d9a21fab6b4a885a4b5a))

## [1.83.0](https://github.com/yschimke/compose-ai-tools/compare/v1.82.0...v1.83.0) (2026-09-05)


### Features

* **design-artifacts:** check that parity locators still name a cell the catalog draws ([#5214](https://github.com/yschimke/compose-ai-tools/issues/5214)) ([26608e7](https://github.com/yschimke/compose-ai-tools/commit/26608e78bc12c930ff03d09075f74ec2f7185656))
* **screen:** let a slot's children be declared through its receiver's DSL ([#5216](https://github.com/yschimke/compose-ai-tools/issues/5216)) ([d333109](https://github.com/yschimke/compose-ai-tools/commit/d333109e97ff2d622590a0e9dc3f7a7a91dc1d56))

## [1.82.0](https://github.com/yschimke/compose-ai-tools/compare/v1.81.0...v1.82.0) (2026-09-05)


### Features

* **cli:** check the JVM the server will run on before launching it ([#5211](https://github.com/yschimke/compose-ai-tools/issues/5211)) ([e7f54d3](https://github.com/yschimke/compose-ai-tools/commit/e7f54d3dee1508232fc4b508961337625abdc150))
* **screen:** express a scoped modifier, so a layout weight is generable ([#5212](https://github.com/yschimke/compose-ai-tools/issues/5212)) ([b8c8e57](https://github.com/yschimke/compose-ai-tools/commit/b8c8e5778d997589ec477099681c51fb18b7e6d8))


### Bug Fixes

* **design-artifacts:** carry locator `scope` in the issue index, and mirror the producer ([#5210](https://github.com/yschimke/compose-ai-tools/issues/5210)) ([1af7bbf](https://github.com/yschimke/compose-ai-tools/commit/1af7bbf699a8f47a103de4add9bb27f6584e2658))
* **screen:** import a generated screen's references instead of qualifying them ([#5207](https://github.com/yschimke/compose-ai-tools/issues/5207)) ([4977d0a](https://github.com/yschimke/compose-ai-tools/commit/4977d0aeccc76524a9ebba73e404a7150c7652d9))

## [1.81.0](https://github.com/yschimke/compose-ai-tools/compare/v1.80.0...v1.81.0) (2026-09-05)


### Features

* **mcp:** launch the MCP server instead of bundling it ([#5200](https://github.com/yschimke/compose-ai-tools/issues/5200)) ([36f3960](https://github.com/yschimke/compose-ai-tools/commit/36f3960635ff3fb88384719cf498ba40239a7f9c))
* **screen:** let a generated screen carry an opt-in @Preview ([#5203](https://github.com/yschimke/compose-ai-tools/issues/5203)) ([1a0e973](https://github.com/yschimke/compose-ai-tools/commit/1a0e973740f53011e7b0e2a64e2560e6174804b0))


### Bug Fixes

* **daemon:** record the ABI :daemon:core actually has ([#5201](https://github.com/yschimke/compose-ai-tools/issues/5201)) ([4e9bfa6](https://github.com/yschimke/compose-ai-tools/commit/4e9bfa6289ef430e652f7f28990779f10e804ba9))
* **scroll:** set aside chrome revealed at the foot of a slice when scoring a seam ([#5197](https://github.com/yschimke/compose-ai-tools/issues/5197)) ([6a9593f](https://github.com/yschimke/compose-ai-tools/commit/6a9593f822f6852ae5b79620845da56eaaf6add6))

## [1.80.0](https://github.com/yschimke/compose-ai-tools/compare/v1.79.0...v1.80.0) (2026-09-05)


### Features

* **cli:** add `ui-builder`, the launcher for the server's `ui` command ([#5195](https://github.com/yschimke/compose-ai-tools/issues/5195)) ([7377d9c](https://github.com/yschimke/compose-ai-tools/commit/7377d9c70639d954d581bf52de7f37989053b430))
* **design-artifacts:** expose an imported project's themes ([#5158](https://github.com/yschimke/compose-ai-tools/issues/5158)) ([3e13ee0](https://github.com/yschimke/compose-ai-tools/commit/3e13ee0eb9fb2a192c44c3216ff9b7c4c029f59f))
* **render-host:** enable explicitApi() and check an ABI dump ([#5190](https://github.com/yschimke/compose-ai-tools/issues/5190)) ([28fb93b](https://github.com/yschimke/compose-ai-tools/commit/28fb93b586de8d5cffb07db10df40658ff1a87a2))
* **serve:** fetch the preview server on first use instead of demanding one ([#5194](https://github.com/yschimke/compose-ai-tools/issues/5194)) ([861afdc](https://github.com/yschimke/compose-ai-tools/commit/861afdc199e724cc72c7f9b57e572a7a63b46577))
* **serve:** launch the published server instead of linking it ([#5177](https://github.com/yschimke/compose-ai-tools/issues/5177)) ([b839f9f](https://github.com/yschimke/compose-ai-tools/commit/b839f9fd39c363f5269314328114899688069b47))


### Bug Fixes

* **ci:** follow a sysprop mirror that reads the shared constant ([#5191](https://github.com/yschimke/compose-ai-tools/issues/5191)) ([7a1359c](https://github.com/yschimke/compose-ai-tools/commit/7a1359cacfd9bfb371f0e34a7306115e0d5cd4d8))
* **ci:** let only the release-PR merge run cut a release, and sweep stranded drafts ([#5160](https://github.com/yschimke/compose-ai-tools/issues/5160)) ([105a5a6](https://github.com/yschimke/compose-ai-tools/commit/105a5a6a0b18446518dca984eff3a96388fab9ed))
* **cli:** carry non-ASCII preview ids through a file, not a process argument ([#5186](https://github.com/yschimke/compose-ai-tools/issues/5186)) ([ac87b28](https://github.com/yschimke/compose-ai-tools/commit/ac87b283e70f8cb00ad961aec06ab327e696afcd))
* **cli:** depend on the local :render-host instead of the retired coordinate ([#5178](https://github.com/yschimke/compose-ai-tools/issues/5178)) ([a42dd16](https://github.com/yschimke/compose-ai-tools/commit/a42dd16b53c73c8f4c1f78300d109e51053a7c95))
* **cli:** make optional captures visible in show output ([#5192](https://github.com/yschimke/compose-ai-tools/issues/5192)) ([190b6c8](https://github.com/yschimke/compose-ai-tools/commit/190b6c89eea8944237cea03ba184efa640b4b77e))
* **cli:** report a cancelled discovery as a timeout, not a missing plugin ([#5181](https://github.com/yschimke/compose-ai-tools/issues/5181)) ([4183c1d](https://github.com/yschimke/compose-ai-tools/commit/4183c1ded6e29a807a00565596663af1c9e00244))
* **deps:** update dependency ee.schimke.composeai:compose-preview-serve to v3 ([#5164](https://github.com/yschimke/compose-ai-tools/issues/5164)) ([2ee93ec](https://github.com/yschimke/compose-ai-tools/commit/2ee93ec58aebf2d94e24f95b8fa8831be699b6a3))
* **design-artifacts:** warn instead of failing when the pinned driver has no theme generator ([#5162](https://github.com/yschimke/compose-ai-tools/issues/5162)) ([3e43c01](https://github.com/yschimke/compose-ai-tools/commit/3e43c016224befaabb46ccca85a00fe94c8441f6))
* **scroll:** verify every LONG stride and seam, and stop black overlaps winning the stitch ([#5187](https://github.com/yschimke/compose-ai-tools/issues/5187)) ([f018302](https://github.com/yschimke/compose-ai-tools/commit/f018302ec908782bec533d5c5b4689ee6f7f313d))

## [1.79.0](https://github.com/yschimke/compose-ai-tools/compare/v1.78.1...v1.79.0) (2026-09-05)


### Features

* **knobs:** let an enum constant declare the seed text it answers to ([#5155](https://github.com/yschimke/compose-ai-tools/issues/5155)) ([48a93ff](https://github.com/yschimke/compose-ai-tools/commit/48a93ff67b544fae36ccb723cba0f15f3e3f20f5))


### Bug Fixes

* **render:** supply the poolingcontainer R class when AGP's merged R.jar does not ([#5154](https://github.com/yschimke/compose-ai-tools/issues/5154)) ([5d71ce8](https://github.com/yschimke/compose-ai-tools/commit/5d71ce8cad8cb683ffbea5fa26eec9801d9b481c))

## [1.78.1](https://github.com/yschimke/compose-ai-tools/compare/v1.78.0...v1.78.1) (2026-09-05)


### Bug Fixes

* **daemon:** recognise Compose Multiplatform's own @Preview in incremental discovery ([#5150](https://github.com/yschimke/compose-ai-tools/issues/5150)) ([cd8757c](https://github.com/yschimke/compose-ai-tools/commit/cd8757c2da4b5f9f40750ef6769f45968a73a812))
* **renderer-android:** let Glance default its own composer parameters ([#5151](https://github.com/yschimke/compose-ai-tools/issues/5151)) ([d71ff34](https://github.com/yschimke/compose-ai-tools/commit/d71ff34890edf21346d62b63b7f84ffb9d3340f7))

## [1.78.0](https://github.com/yschimke/compose-ai-tools/compare/v1.77.0...v1.78.0) (2026-09-05)


### Features

* **build-host:** serve the server's Gradle work over a process boundary ([#5147](https://github.com/yschimke/compose-ai-tools/issues/5147)) ([1f4f802](https://github.com/yschimke/compose-ai-tools/commit/1f4f80268f2d85586a0e1dbde68dae3aa24bc27c))

## [1.77.0](https://github.com/yschimke/compose-ai-tools/compare/v1.76.0...v1.77.0) (2026-09-05)


### Features

* **knobs:** add an enum knob kind so a closed value set keeps its picker ([#5142](https://github.com/yschimke/compose-ai-tools/issues/5142)) ([e662619](https://github.com/yschimke/compose-ai-tools/commit/e66261968364ddbe29397129c5e502572168db84))
* **render-host:** bring the render host home from the preview server ([#5137](https://github.com/yschimke/compose-ai-tools/issues/5137)) ([c6903ee](https://github.com/yschimke/compose-ai-tools/commit/c6903ee175f7b0a1ac1dab7fd9cf13436ebbb7c2))


### Bug Fixes

* **deps:** update compose-preview-server to v2.21.0 ([#5140](https://github.com/yschimke/compose-ai-tools/issues/5140)) ([532ff52](https://github.com/yschimke/compose-ai-tools/commit/532ff52f4309e08e38fbff155eaf95d5d655cd6a))
* **deps:** update dependency playwright to ^1.63.0 ([#5141](https://github.com/yschimke/compose-ai-tools/issues/5141)) ([b736d8f](https://github.com/yschimke/compose-ai-tools/commit/b736d8f988e478e3f577cc7442bfef7cf6ab56ca))
* **deps:** update okio to v3.18.2 ([#5138](https://github.com/yschimke/compose-ai-tools/issues/5138)) ([02d10cd](https://github.com/yschimke/compose-ai-tools/commit/02d10cd480fefb9f11a2736b39990a24a78462a1))

## [1.76.0](https://github.com/yschimke/compose-ai-tools/compare/v1.75.0...v1.76.0) (2026-09-05)


### Features

* **builder:** size the palette against four real catalog screens ([#5132](https://github.com/yschimke/compose-ai-tools/issues/5132)) ([59b2ad3](https://github.com/yschimke/compose-ai-tools/commit/59b2ad38f98c43b7560ab3db7f463cb373b6062b))
* **design-artifacts:** give the catalog a locale axis so a bilingual fan-out folds ([#5120](https://github.com/yschimke/compose-ai-tools/issues/5120)) ([0d64ae4](https://github.com/yschimke/compose-ai-tools/commit/0d64ae4f1419ec6f16debdab2812ee480097c316))
* **discovery:** let a call site construct a no-arg-constructible required parameter ([#5124](https://github.com/yschimke/compose-ai-tools/issues/5124)) ([6257fd7](https://github.com/yschimke/compose-ai-tools/commit/6257fd7c7a683f4f3a59fb6553c9c00e63e06f5c))
* **discovery:** resolve the remember factory a state type ships beside it ([#5128](https://github.com/yschimke/compose-ai-tools/issues/5128)) ([4861d48](https://github.com/yschimke/compose-ai-tools/commit/4861d48e38ba21df00923fcc28d7814473d817a2))
* **gestures:** publish whether a one-handed gesture can reach a composable ([#5126](https://github.com/yschimke/compose-ai-tools/issues/5126)) ([f22ea96](https://github.com/yschimke/compose-ai-tools/commit/f22ea96c27ea8f645eb078ecd26a8bff79503c9c))
* **render:** say what each --exclude-preview-id pattern matched, and warn at zero ([#5119](https://github.com/yschimke/compose-ai-tools/issues/5119)) ([9aec8e4](https://github.com/yschimke/compose-ai-tools/commit/9aec8e467c9ecb836cd0c10f429ffbc960d164b3))
* **screen-model:** publish it, so a wasm builder can generate ([#5134](https://github.com/yschimke/compose-ai-tools/issues/5134)) ([ebc8a99](https://github.com/yschimke/compose-ai-tools/commit/ebc8a9999d9f5948e077f92e6726375e9cea00c7))


### Bug Fixes

* **builder:** import a generated screen's components instead of qualifying them ([#5123](https://github.com/yschimke/compose-ai-tools/issues/5123)) ([3d01237](https://github.com/yschimke/compose-ai-tools/commit/3d01237a36838c9273d1ea77f3f8c529dc0f1689))
* **design-artifacts:** report every duplicate-output-axes collision in one pass ([#5118](https://github.com/yschimke/compose-ai-tools/issues/5118)) ([f45b8b3](https://github.com/yschimke/compose-ai-tools/commit/f45b8b3fe2a9130e80c042f56a1718bf7dc0747b))
* **renderer-android:** resolve defaulted-parameter Glance previews ([#5131](https://github.com/yschimke/compose-ai-tools/issues/5131)) ([445cd9e](https://github.com/yschimke/compose-ai-tools/commit/445cd9e5d52032a0b9861470a771db45cce2b176))
* **renderer:** pin the packed-colour field lookup, the last unordered read in the catalog path ([#5125](https://github.com/yschimke/compose-ai-tools/issues/5125)) ([f928870](https://github.com/yschimke/compose-ai-tools/commit/f928870bcdd8bc8eef4b1cd138d7ace954b854d7))
* **render:** name the merged unit-test R.jar when a preview cannot load an R class ([#5136](https://github.com/yschimke/compose-ai-tools/issues/5136)) ([919a47a](https://github.com/yschimke/compose-ai-tools/commit/919a47a4cd924855419878d5d6eb30287d5db1a9))


### Reverts

* adopt a merge queue for main ([#5133](https://github.com/yschimke/compose-ai-tools/issues/5133)) ([4dea3f6](https://github.com/yschimke/compose-ai-tools/commit/4dea3f6936f4cdd9ab8e9b5e356f5639ff544352))

## [1.75.0](https://github.com/yschimke/compose-ai-tools/compare/v1.74.0...v1.75.0) (2026-09-05)


### Features

* **builder:** drive the UI builder from the real ScreenGenerator ([#5116](https://github.com/yschimke/compose-ai-tools/issues/5116)) ([ebcbea0](https://github.com/yschimke/compose-ai-tools/commit/ebcbea04d16ef429da585d91c8273f14cf1e6118))


### Bug Fixes

* **render-session:** refuse a daemon-launch descriptor whose schemaVersion is not this module's ([#5114](https://github.com/yschimke/compose-ai-tools/issues/5114)) ([e21084b](https://github.com/yschimke/compose-ai-tools/commit/e21084bcce1d92c09083ae5624790f76efb8ca4f))
* **renderer-desktop:** make the focus, motion and scroll lanes honour parameter knobs ([#5115](https://github.com/yschimke/compose-ai-tools/issues/5115)) ([8942bac](https://github.com/yschimke/compose-ai-tools/commit/8942bacae105e4ef32a0ba985abe4a19b2348dba))

## [1.74.0](https://github.com/yschimke/compose-ai-tools/compare/v1.73.0...v1.74.0) (2026-09-04)


### Features

* **builder:** assemble and edit a screen from the M3 catalog in the browser ([#5109](https://github.com/yschimke/compose-ai-tools/issues/5109)) ([ae9cfb7](https://github.com/yschimke/compose-ai-tools/commit/ae9cfb7ed1fad4f9641e316bad8b9bfacc2ce547))
* **builder:** highlight the generated source and compile-check it ([#5110](https://github.com/yschimke/compose-ai-tools/issues/5110)) ([1940a90](https://github.com/yschimke/compose-ai-tools/commit/1940a90e40091f36c8f0b59e1262df501369f4bb))
* **builder:** make the preview pane a seam, and design the combined builder ([#5111](https://github.com/yschimke/compose-ai-tools/issues/5111)) ([38b481b](https://github.com/yschimke/compose-ai-tools/commit/38b481b5ee84348f3f27bcfae8cc7add5586f15c))
* **catalog:** make the scaffold templates slot-fillable ([#5107](https://github.com/yschimke/compose-ai-tools/issues/5107)) ([43b0914](https://github.com/yschimke/compose-ai-tools/commit/43b091434677e728331e1b8ffd17c79c65317f66))
* **renderer-desktop:** record a preview's parameter knobs during a bake ([#5103](https://github.com/yschimke/compose-ai-tools/issues/5103)) ([67efcc6](https://github.com/yschimke/compose-ai-tools/commit/67efcc606cca430e156baaf2d07cd05ddbb97bf8))


### Bug Fixes

* **discovery:** keep a preview's target when its content lambda captures ([#5112](https://github.com/yschimke/compose-ai-tools/issues/5112)) ([f5c0c46](https://github.com/yschimke/compose-ai-tools/commit/f5c0c460f7f782b685e9b8bcb2c4781a3fb1115f))

## [1.73.0](https://github.com/yschimke/compose-ai-tools/compare/v1.72.0...v1.73.0) (2026-09-04)


### Features

* **daemon:** declare a preview's parameter knobs to the viewer ([#5095](https://github.com/yschimke/compose-ai-tools/issues/5095)) ([bbf60f9](https://github.com/yschimke/compose-ai-tools/commit/bbf60f95050fdbc8d9ff7a9e72b52cbb14c3b89a))
* **daemon:** seed parameter knobs on the Robolectric backend too ([#5091](https://github.com/yschimke/compose-ai-tools/issues/5091)) ([f708be0](https://github.com/yschimke/compose-ai-tools/commit/f708be0ec6c05818552600a854d7e6bd538c220c))
* **discovery:** recover a parameter knob's literal default from the class file ([#5093](https://github.com/yschimke/compose-ai-tools/issues/5093)) ([c34f9f8](https://github.com/yschimke/compose-ai-tools/commit/c34f9f8beb364a374e7937ec8736705a61e73cc1))
* **renderer-android:** record a preview's parameter knobs during a bake ([#5099](https://github.com/yschimke/compose-ai-tools/issues/5099)) ([3a58c50](https://github.com/yschimke/compose-ai-tools/commit/3a58c5014f1101bab3cf5b6c301049090677db34))


### Bug Fixes

* **daemon:** refresh the daemon-core ABI dump ([#5094](https://github.com/yschimke/compose-ai-tools/issues/5094)) ([53b8b11](https://github.com/yschimke/compose-ai-tools/commit/53b8b115c2fad30d4e0baf8a0e2cb274c88d2dc8))
* **daemon:** report the cause chain, not just the head throwable ([#5098](https://github.com/yschimke/compose-ai-tools/issues/5098)) ([359b61c](https://github.com/yschimke/compose-ai-tools/commit/359b61cc2e4b0187054fbddfad41d87912b5fba9))
* **deps:** consume the Remote Compose players at 1.57.0 ([#5100](https://github.com/yschimke/compose-ai-tools/issues/5100)) ([1ce54c7](https://github.com/yschimke/compose-ai-tools/commit/1ce54c7787efcb082d4b0664dfd81ff967b0a884))

## [1.72.0](https://github.com/yschimke/compose-ai-tools/compare/v1.71.0...v1.72.0) (2026-09-04)


### Features

* **daemon:** seed a preview's parameter knobs from the override bag ([#5089](https://github.com/yschimke/compose-ai-tools/issues/5089)) ([a1da7f3](https://github.com/yschimke/compose-ai-tools/commit/a1da7f3782b318a32c161556a359fd37907e827f))
* **design-artifacts:** preflight a catalog spec against a preview-id manifest ([#5086](https://github.com/yschimke/compose-ai-tools/issues/5086)) ([a574d4c](https://github.com/yschimke/compose-ai-tools/commit/a574d4cf7c135ad80415f0a43ba1ec4757fd5390))


### Bug Fixes

* **design-artifacts:** carry import preview-id exclusions in a delimiter-free file ([#5085](https://github.com/yschimke/compose-ai-tools/issues/5085)) ([33a4659](https://github.com/yschimke/compose-ai-tools/commit/33a46591c1d30e08ed3c082b8648c74948043911))
* **focus:** keep the resting capture, and pick a root when there are two ([#5088](https://github.com/yschimke/compose-ai-tools/issues/5088)) ([611ee7b](https://github.com/yschimke/compose-ai-tools/commit/611ee7b49d6f4156f4d12e613497ee9ed0e0b7f4))

## [1.71.0](https://github.com/yschimke/compose-ai-tools/compare/v1.70.0...v1.71.0) (2026-09-04)


### Features

* **compare:** read the colour under the cursor in both images at once ([#5079](https://github.com/yschimke/compose-ai-tools/issues/5079)) ([8810d4d](https://github.com/yschimke/compose-ai-tools/commit/8810d4d2fb29412cd94067d81a8fb21e0c4fccf7))
* **discovery:** generate a compiling screen from a builder's document ([#5076](https://github.com/yschimke/compose-ai-tools/issues/5076)) ([ab5e96a](https://github.com/yschimke/compose-ai-tools/commit/ab5e96a2c707e92f1c28b306085eb458dce11f96))
* **discovery:** generate a screen that holds state and handlers that write it ([#5081](https://github.com/yschimke/compose-ai-tools/issues/5081)) ([184657f](https://github.com/yschimke/compose-ai-tools/commit/184657fe215a5520abbea7465bce463ca4196a1e))
* **discovery:** persist each component's call site in components.json ([#5068](https://github.com/yschimke/compose-ai-tools/issues/5068)) ([fea523d](https://github.com/yschimke/compose-ai-tools/commit/fea523d667269e39f9e7afb45ad4e7475efa97bc))
* **discovery:** widen a screen value past the four literals ([#5077](https://github.com/yschimke/compose-ai-tools/issues/5077)) ([a9fc68b](https://github.com/yschimke/compose-ai-tools/commit/a9fc68b34c54852d1922b74c49a4c23d5b3615b2))
* **remotecompose:** record the player that actually drew each capture ([#5075](https://github.com/yschimke/compose-ai-tools/issues/5075)) ([b29ec96](https://github.com/yschimke/compose-ai-tools/commit/b29ec96620351e2673a44dbb6430cd0b6b66a53f))


### Bug Fixes

* **compare:** read a fractional root translate instead of dropping it ([#5082](https://github.com/yschimke/compose-ai-tools/issues/5082)) ([5253e95](https://github.com/yschimke/compose-ai-tools/commit/5253e95e9a62aad9f800809a7e6d9cf28ffe7cb6))
* **discovery:** close six ways an emitted call site could fail to compile ([#5073](https://github.com/yschimke/compose-ai-tools/issues/5073)) ([32780aa](https://github.com/yschimke/compose-ai-tools/commit/32780aabd21ed9699eac433dce62123ef91e1e0b))
* **harness:** clone S3.5's fixture without recomputing frames ([#5078](https://github.com/yschimke/compose-ai-tools/issues/5078)) ([b752d11](https://github.com/yschimke/compose-ai-tools/commit/b752d11079c0a37d7bdb7bb31c7cafa09c60e81e))
* **harness:** clone S3.5's MutableSquare from the target's own fixture ([#5069](https://github.com/yschimke/compose-ai-tools/issues/5069)) ([4342f07](https://github.com/yschimke/compose-ai-tools/commit/4342f07d687123003942c08e02a13514f0667469))
* **renderer:** read a catalog role's own getter, not a longer sibling's ([#5080](https://github.com/yschimke/compose-ai-tools/issues/5080)) ([b872827](https://github.com/yschimke/compose-ai-tools/commit/b872827802cb933ae6380ef36e6bd70c67114a92))
* **semantics:** match Font's style getter on its decoration, not a prefix ([#5083](https://github.com/yschimke/compose-ai-tools/issues/5083)) ([457965d](https://github.com/yschimke/compose-ai-tools/commit/457965d28b0cecfaade58cc40df7e69f9fe9f07e))

## [1.70.0](https://github.com/yschimke/compose-ai-tools/compare/v1.69.0...v1.70.0) (2026-09-03)


### Features

* **discovery:** give a target its source name, JVM name and descriptor ([#5054](https://github.com/yschimke/compose-ai-tools/issues/5054)) ([988f6f8](https://github.com/yschimke/compose-ai-tools/commit/988f6f8fd29a753e6a7c93f9624505f2fe22185c))


### Bug Fixes

* **actions:** make install's `latest` mean latest usable, and name the publication window ([#5058](https://github.com/yschimke/compose-ai-tools/issues/5058)) ([67e1201](https://github.com/yschimke/compose-ai-tools/commit/67e120133ba4bcbe064c55064b09c91d61de975a))
* **cli:** resolve the build root by settings file, and name the plugin publication race ([#5052](https://github.com/yschimke/compose-ai-tools/issues/5052)) ([865eec8](https://github.com/yschimke/compose-ai-tools/commit/865eec84a09d5bc06055c0021341fdbf65f894fa))
* turn Isolated Projects off for auto-injected runs, and keep the S3.5 clone out of the fixture's static initializer ([#5060](https://github.com/yschimke/compose-ai-tools/issues/5060)) ([312befe](https://github.com/yschimke/compose-ai-tools/commit/312befe1d35ec2a1c645c4c6ff231fd1bcbb31b2))

## [1.69.0](https://github.com/yschimke/compose-ai-tools/compare/v1.68.0...v1.69.0) (2026-09-03)


### Features

* **import:** let an import declare Gradle properties for its throwaway checkout ([#5045](https://github.com/yschimke/compose-ai-tools/issues/5045)) ([cc2b0ed](https://github.com/yschimke/compose-ai-tools/commit/cc2b0eddabb5d01adba9d95cb8429b17fa3eedae))


### Bug Fixes

* **ci:** say which direction the rc-players pin has drifted ([#5049](https://github.com/yschimke/compose-ai-tools/issues/5049)) ([b82d9f4](https://github.com/yschimke/compose-ai-tools/commit/b82d9f4ff25b9b785cdb99dcf250f7974fce8b8e))
* **import:** keep a sidecar's diagnosis, drop its suppressed branches, and free repo-wide release ([#5047](https://github.com/yschimke/compose-ai-tools/issues/5047)) ([d8ddacf](https://github.com/yschimke/compose-ai-tools/commit/d8ddacfbaf573bcddff7499b704c10f7dc22dcb2))
* **import:** write Gradle properties with python, and print the diagnosed sidecar ([#5050](https://github.com/yschimke/compose-ai-tools/issues/5050)) ([e3e96ad](https://github.com/yschimke/compose-ai-tools/commit/e3e96ad8a944069c25d3c796b7fefed740cc5aa8))
* **render:** a theme fan-out's suffixed outputs count as written ([#5044](https://github.com/yschimke/compose-ai-tools/issues/5044)) ([113cadf](https://github.com/yschimke/compose-ai-tools/commit/113cadf4e171a8204faaa37a0df5b63f253d668a))

## [1.68.0](https://github.com/yschimke/compose-ai-tools/compare/v1.67.0...v1.68.0) (2026-09-03)


### Features

* **discovery:** compile the printed call sites, and fix what that caught ([#5036](https://github.com/yschimke/compose-ai-tools/issues/5036)) ([5ab99c1](https://github.com/yschimke/compose-ai-tools/commit/5ab99c1be405f2888e7ed3bbcb4183e53a63b516))
* **import:** let a caller name the Android variant to render ([#5037](https://github.com/yschimke/compose-ai-tools/issues/5037)) ([02a4352](https://github.com/yschimke/compose-ai-tools/commit/02a435245167a14f9836f5959c7fca4150d8ce4b))


### Bug Fixes

* **cli:** bundle pack dropped --variant; feat(import): render-runtime-projects ([#5042](https://github.com/yschimke/compose-ai-tools/issues/5042)) ([fa62dee](https://github.com/yschimke/compose-ai-tools/commit/fa62dee7c038dca07cce6e326fdc5a4e7036689a))
* **import:** print a sidecar's cause, not the first 4000 bytes of its stack ([#5041](https://github.com/yschimke/compose-ai-tools/issues/5041)) ([3f02461](https://github.com/yschimke/compose-ai-tools/commit/3f024613637d6c86bab8890d25d2e7a242da5926))
* **import:** refuse the two variant combinations that would publish a wrong catalog ([#5040](https://github.com/yschimke/compose-ai-tools/issues/5040)) ([0b47e34](https://github.com/yschimke/compose-ai-tools/commit/0b47e343d9f57c74a7417615322ccbe2270dd42a))
* **import:** surface the renderer's .error.json sidecars when a render fails ([#5035](https://github.com/yschimke/compose-ai-tools/issues/5035)) ([60c45e2](https://github.com/yschimke/compose-ai-tools/commit/60c45e280c5525ce6065104e02d57048e3b96fc6))
* **rc:** take the rc-players 1.56.1 image-painter fix, and print the gate's failures ([#5043](https://github.com/yschimke/compose-ai-tools/issues/5043)) ([c35bb2b](https://github.com/yschimke/compose-ai-tools/commit/c35bb2b9ff333f68f85477dfe9b60b65f5f61f42))

## [1.67.0](https://github.com/yschimke/compose-ai-tools/compare/v1.66.1...v1.67.0) (2026-09-02)


### Features

* **discovery:** print a compiling call site for each component ([#5028](https://github.com/yschimke/compose-ai-tools/issues/5028)) ([89defc6](https://github.com/yschimke/compose-ai-tools/commit/89defc6bcb37418f88036933d19f6fda15545703))


### Bug Fixes

* capture the font family a Wear clock draws with ([#5033](https://github.com/yschimke/compose-ai-tools/issues/5033)) ([db5d96a](https://github.com/yschimke/compose-ai-tools/commit/db5d96af5b92c994082540c470d0967641d11ac8))
* **import:** render the nested build an import named, not its enclosing repo ([#5030](https://github.com/yschimke/compose-ai-tools/issues/5030)) ([65b5e4b](https://github.com/yschimke/compose-ai-tools/commit/65b5e4b1db2a465fc9843947003feeb1817246b7))

## [1.66.1](https://github.com/yschimke/compose-ai-tools/compare/v1.66.0...v1.66.1) (2026-09-02)


### Bug Fixes

* **import:** turn Isolated Projects off for the throwaway render ([#5022](https://github.com/yschimke/compose-ai-tools/issues/5022)) ([37db480](https://github.com/yschimke/compose-ai-tools/commit/37db480edc41cd60850623b95f37d5cd5f4bfe62))

## [1.66.0](https://github.com/yschimke/compose-ai-tools/compare/v1.65.0...v1.66.0) (2026-09-02)


### Features

* **discovery:** publish components.json beside previews.json ([#5013](https://github.com/yschimke/compose-ai-tools/issues/5013)) ([aa636c7](https://github.com/yschimke/compose-ai-tools/commit/aa636c7dec67fbff25b1d8442ae0fe2a9fdfe679))
* **gradle-plugin:** add a renderGraph DSL to exclude modules from the render graph ([#5014](https://github.com/yschimke/compose-ai-tools/issues/5014)) ([78e621b](https://github.com/yschimke/compose-ai-tools/commit/78e621b36a2e0676cca078f31f8e85aee4b8e97f))
* **import:** stub google-services.json for an upstream that requires one ([#5017](https://github.com/yschimke/compose-ai-tools/issues/5017)) ([e0d33b8](https://github.com/yschimke/compose-ai-tools/commit/e0d33b8cacbd91005079a04711693f1cfe91e9ce))


### Bug Fixes

* **bundle:** key AAR extraction on content so a snapshot rebuild can't serve stale classes ([#5015](https://github.com/yschimke/compose-ai-tools/issues/5015)) ([981e0e1](https://github.com/yschimke/compose-ai-tools/commit/981e0e15c3afaffe4859eba30ed9ae29a4052a9b))
* **discovery:** declare, package and correct the component record ([#5021](https://github.com/yschimke/compose-ai-tools/issues/5021)) ([e0e4f8b](https://github.com/yschimke/compose-ai-tools/commit/e0e4f8b112cc1f97cc0e8e2d50f7277cb726a540))
* **import:** render a verified upstream with lenient verification ([#5016](https://github.com/yschimke/compose-ai-tools/issues/5016)) ([780a397](https://github.com/yschimke/compose-ai-tools/commit/780a397a5235ba0b647d120358a2bdb89fca667e))

## [1.65.0](https://github.com/yschimke/compose-ai-tools/compare/v1.64.0...v1.65.0) (2026-09-02)


### Features

* **discovery:** infer the library components a preview demonstrates ([#5010](https://github.com/yschimke/compose-ai-tools/issues/5010)) ([c2ac68d](https://github.com/yschimke/compose-ai-tools/commit/c2ac68d829ec64e403376208bdcd8e9e39aca04f))
* **import:** let an import name the previews it cannot render ([#5011](https://github.com/yschimke/compose-ai-tools/issues/5011)) ([06348d6](https://github.com/yschimke/compose-ai-tools/commit/06348d6c18a765bc401f0ef3eb4806654c74f6e2))


### Bug Fixes

* **ci:** run the embedded player lanes from rc-players ([#5006](https://github.com/yschimke/compose-ai-tools/issues/5006)) ([6cee9cf](https://github.com/yschimke/compose-ai-tools/commit/6cee9cf812de3820715ec29669b0e1759e2d77db))
* **rc-compare:** name the players a catalog's parity run left out ([#5004](https://github.com/yschimke/compose-ai-tools/issues/5004)) ([d7fd549](https://github.com/yschimke/compose-ai-tools/commit/d7fd54907bc921a376e6a194171abb42f1536903))

## [1.64.0](https://github.com/yschimke/compose-ai-tools/compare/v1.63.0...v1.64.0) (2026-09-02)


### Features

* **design-artifacts:** default defer-figma-svg to true ([#4982](https://github.com/yschimke/compose-ai-tools/issues/4982)) ([fa9ad8c](https://github.com/yschimke/compose-ai-tools/commit/fa9ad8c7f8191de283baa41340ff3730ead99ed2))


### Bug Fixes

* **figma-svg:** export the focus ring and state layer on material3's forked ripple node ([#4999](https://github.com/yschimke/compose-ai-tools/issues/4999)) ([d8956b9](https://github.com/yschimke/compose-ai-tools/commit/d8956b9b5274f65f0b26b12c7fca56c0573ae990))
* **import:** carry --write-locks and the plugin's dep groups into the render ([#4994](https://github.com/yschimke/compose-ai-tools/issues/4994)) ([8f1d170](https://github.com/yschimke/compose-ai-tools/commit/8f1d170dcb8917d117b2e1c77da54c12e2a05d2d))
* **import:** keep the trust step out of the pinned driver checkout ([#4991](https://github.com/yschimke/compose-ai-tools/issues/4991)) ([a37a39f](https://github.com/yschimke/compose-ai-tools/commit/a37a39f101a7011e4dde5dba8e6f9387f3295a82))
* **import:** render a locked upstream with --write-locks ([#4992](https://github.com/yschimke/compose-ai-tools/issues/4992)) ([bcacbf9](https://github.com/yschimke/compose-ai-tools/commit/bcacbf96a363af8250dcf65799252f2943fb1898))
* **import:** trust the preview plugin in the upstream checkout, not lenient verification ([#4990](https://github.com/yschimke/compose-ai-tools/issues/4990)) ([a3bbff4](https://github.com/yschimke/compose-ai-tools/commit/a3bbff4730a204e01d3af3bdb44c6d53a6ed5e40))
* **render:** preserve upstream Remote Compose wrapper ([#4983](https://github.com/yschimke/compose-ai-tools/issues/4983)) ([46c5437](https://github.com/yschimke/compose-ai-tools/commit/46c54375f0a462347aeb29012daa73bf38fa3426))
* restore Module Unit Tests on main ([#4984](https://github.com/yschimke/compose-ai-tools/issues/4984)) ([3cbbd2d](https://github.com/yschimke/compose-ai-tools/commit/3cbbd2d128f092fc4c8453f0dd71ccc505719bee))

## [1.63.0](https://github.com/yschimke/compose-ai-tools/compare/v1.62.2...v1.63.0) (2026-09-02)


### Features

* **mcp:** add shared UI builder HTTP transport ([#4975](https://github.com/yschimke/compose-ai-tools/issues/4975)) ([b0186b8](https://github.com/yschimke/compose-ai-tools/commit/b0186b85d419426503deab2407683c645e1d1816))


### Bug Fixes

* **deps:** update compose-preview-server to v2.15.0 ([#4978](https://github.com/yschimke/compose-ai-tools/issues/4978)) ([6f1c27a](https://github.com/yschimke/compose-ai-tools/commit/6f1c27a8c0029f0b59235726ac1f98eaf8f673ee))
* **figma-svg:** preserve indication modifier order ([#4973](https://github.com/yschimke/compose-ai-tools/issues/4973)) ([d45341d](https://github.com/yschimke/compose-ai-tools/commit/d45341db16e57bc5bded2c276c482f7e84001cf3))

## [1.62.2](https://github.com/yschimke/compose-ai-tools/compare/v1.62.1...v1.62.2) (2026-09-02)


### Bug Fixes

* **deps:** update compose-preview-server to v2.14.0 ([#4967](https://github.com/yschimke/compose-ai-tools/issues/4967)) ([1e725a4](https://github.com/yschimke/compose-ai-tools/commit/1e725a4bfa0728760e2613099efc6f7067f1f531))
* **deps:** update dependency org.checkerframework:checker-qual to v4.2.3 ([#4965](https://github.com/yschimke/compose-ai-tools/issues/4965)) ([6046911](https://github.com/yschimke/compose-ai-tools/commit/6046911212e026304cf9b841b9869cbcb7d27fca))
* **deps:** update rc-players to v1.56.0 ([#4969](https://github.com/yschimke/compose-ai-tools/issues/4969)) ([66bff88](https://github.com/yschimke/compose-ai-tools/commit/66bff88ab776926a82b33eec9e322137de62e282))
* **figma-svg:** preserve indication overlay geometry ([#4964](https://github.com/yschimke/compose-ai-tools/issues/4964)) ([eac3f2d](https://github.com/yschimke/compose-ai-tools/commit/eac3f2d2c9398a3da04110d89d55a1c9f22151db))

## [1.62.1](https://github.com/yschimke/compose-ai-tools/compare/v1.62.0...v1.62.1) (2026-09-02)


### Bug Fixes

* **figma-svg:** preserve Material interaction states ([#4961](https://github.com/yschimke/compose-ai-tools/issues/4961)) ([23a2235](https://github.com/yschimke/compose-ai-tools/commit/23a2235dcf9aac02055282f563b7df700871ca53))

## [1.62.0](https://github.com/yschimke/compose-ai-tools/compare/v1.61.2...v1.62.0) (2026-09-01)


### Features

* **catalog:** publish component parameter metadata ([#4952](https://github.com/yschimke/compose-ai-tools/issues/4952)) ([25c45ba](https://github.com/yschimke/compose-ai-tools/commit/25c45bab0ae968e96b679cab2f5e678a17a53f0c))
* **preview:** support real Dragged interaction variants ([#4953](https://github.com/yschimke/compose-ai-tools/issues/4953)) ([5a8793a](https://github.com/yschimke/compose-ai-tools/commit/5a8793a0209b2d62cc3933cb2bcfb197d48ac257))


### Bug Fixes

* **ci:** repair current main build failures ([#4957](https://github.com/yschimke/compose-ai-tools/issues/4957)) ([41da9cc](https://github.com/yschimke/compose-ai-tools/commit/41da9cc0d1429e6e1de10abd9d72bfeba1036c58))
* **deps:** update compose-preview-server to v2.12.0 ([#4950](https://github.com/yschimke/compose-ai-tools/issues/4950)) ([4a5eaed](https://github.com/yschimke/compose-ai-tools/commit/4a5eaed31a569e598dd1f92c07e604480394b942))
* **deps:** update design-parity export toolchain to v1.0.4 ([#4948](https://github.com/yschimke/compose-ai-tools/issues/4948)) ([65f1772](https://github.com/yschimke/compose-ai-tools/commit/65f17720b98895c80f0d0268515f674dc7b4ae4c))
* **deps:** update rc-players ([#4949](https://github.com/yschimke/compose-ai-tools/issues/4949)) ([3a2b6c3](https://github.com/yschimke/compose-ai-tools/commit/3a2b6c3efba86957b9a26050d202eebfd7eb5922))
* **preview:** preserve accurate desktop phase pins ([#4956](https://github.com/yschimke/compose-ai-tools/issues/4956)) ([3e32fae](https://github.com/yschimke/compose-ai-tools/commit/3e32faec76eb6f86d48a1369d6a703a6d2e4bc6d))
* **preview:** publish desktop phase pins ([#4951](https://github.com/yschimke/compose-ai-tools/issues/4951)) ([3e28a2d](https://github.com/yschimke/compose-ai-tools/commit/3e28a2d19a47b2160ec769f8f6b2bc3644b07c8f))
* validate the resolved Compose floor ([#4960](https://github.com/yschimke/compose-ai-tools/issues/4960)) ([10fda16](https://github.com/yschimke/compose-ai-tools/commit/10fda16208b9e3e9da56099e29c5101d350cf218))
* **wasm:** gate native catalog by published version ([#4954](https://github.com/yschimke/compose-ai-tools/issues/4954)) ([eb52fed](https://github.com/yschimke/compose-ai-tools/commit/eb52fed19c6aab319c9d3acc51e16827d549beac))

## [1.61.2](https://github.com/yschimke/compose-ai-tools/compare/v1.61.1...v1.61.2) (2026-09-01)


### Bug Fixes

* act on missed review findings from the last 48h of PRs ([#4946](https://github.com/yschimke/compose-ai-tools/issues/4946)) ([8f3f755](https://github.com/yschimke/compose-ai-tools/commit/8f3f755cc80551fc0001eb5347ccb05793ff6160))
* **daemon:** preserve focused variants in live mode ([#4939](https://github.com/yschimke/compose-ai-tools/issues/4939)) ([7d02992](https://github.com/yschimke/compose-ai-tools/commit/7d029929c484f972fa23f4c8cc25030b69c06055))
* **deps:** pin dependencies ([#4940](https://github.com/yschimke/compose-ai-tools/issues/4940)) ([2ac0986](https://github.com/yschimke/compose-ai-tools/commit/2ac09869f7f9e9445cd84a09401d59ec0602fdb6))
* **deps:** update compose-preview-contracts to v2.3.0 ([#4941](https://github.com/yschimke/compose-ai-tools/issues/4941)) ([ae3c859](https://github.com/yschimke/compose-ai-tools/commit/ae3c8591ff1f09880ea4c3971a8580f4521c148e))
* **deps:** update compose-preview-server to v2.8.0 ([#4942](https://github.com/yschimke/compose-ai-tools/issues/4942)) ([7cc498a](https://github.com/yschimke/compose-ai-tools/commit/7cc498a2b6a9b844b3e6ff5e53efb53814d6672b))
* **design-pages:** enforce the published node cap ([#4945](https://github.com/yschimke/compose-ai-tools/issues/4945)) ([8ae2f51](https://github.com/yschimke/compose-ai-tools/commit/8ae2f519472e19f5182529857256e60bb533b8af))
* **figma-svg:** preserve remote compose font families ([#4944](https://github.com/yschimke/compose-ai-tools/issues/4944)) ([9f1571d](https://github.com/yschimke/compose-ai-tools/commit/9f1571d20cdce882b7e9b1b8ccb33e58da114e79))

## [1.61.1](https://github.com/yschimke/compose-ai-tools/compare/v1.61.0...v1.61.1) (2026-09-01)


### Bug Fixes

* **mcp:** require pinned UI builder exports ([#4933](https://github.com/yschimke/compose-ai-tools/issues/4933)) ([1f46f5a](https://github.com/yschimke/compose-ai-tools/commit/1f46f5a67f0dff0e623715ea5128b833e04783c4))

## [1.61.0](https://github.com/yschimke/compose-ai-tools/compare/v1.60.4...v1.61.0) (2026-08-31)


### Features

* **design-artifacts:** defer editable SVG delivery ([#4930](https://github.com/yschimke/compose-ai-tools/issues/4930)) ([8ee669f](https://github.com/yschimke/compose-ai-tools/commit/8ee669f0d3c8b831ab9ef635eb37ad50bad58293))
* **mcp:** add remote UI builder tools ([#4929](https://github.com/yschimke/compose-ai-tools/issues/4929)) ([4014d09](https://github.com/yschimke/compose-ai-tools/commit/4014d0980764921f3cdc34d2d7979f89b46b2e0e))

## [1.60.4](https://github.com/yschimke/compose-ai-tools/compare/v1.60.3...v1.60.4) (2026-08-31)


### Bug Fixes

* **deps:** update compose-preview-server to v2.7.0 ([#4923](https://github.com/yschimke/compose-ai-tools/issues/4923)) ([7378bac](https://github.com/yschimke/compose-ai-tools/commit/7378bacb25b8ab2d717f2a73ce5dc36212e3bf29))
* **deps:** update dependency @design-parity/adapter-figma to v1 ([#4924](https://github.com/yschimke/compose-ai-tools/issues/4924)) ([dd2819d](https://github.com/yschimke/compose-ai-tools/commit/dd2819d5c7d3c44235d0b3f04d7206959af20d6e))
* **deps:** update dependency @design-parity/candidate to v1 ([#4925](https://github.com/yschimke/compose-ai-tools/issues/4925)) ([dbf20a9](https://github.com/yschimke/compose-ai-tools/commit/dbf20a9ebc08e0ec9dcb842acb78ae8702829284))
* **deps:** update dependency @design-parity/catalog-export to v1 ([#4926](https://github.com/yschimke/compose-ai-tools/issues/4926)) ([43b511a](https://github.com/yschimke/compose-ai-tools/commit/43b511a1635e9d9970ae5e5be88a26bfb6efe987))

## [1.60.3](https://github.com/yschimke/compose-ai-tools/compare/v1.60.2...v1.60.3) (2026-08-31)


### Bug Fixes

* **design-artifacts:** exempt optional shard captures ([#4920](https://github.com/yschimke/compose-ai-tools/issues/4920)) ([8bdb211](https://github.com/yschimke/compose-ai-tools/commit/8bdb211de2f484c3fc51bf6961ecf50187972b31))

## [1.60.2](https://github.com/yschimke/compose-ai-tools/compare/v1.60.1...v1.60.2) (2026-08-31)


### Bug Fixes

* **design-artifacts:** reject shard exclusion format skew ([#4917](https://github.com/yschimke/compose-ai-tools/issues/4917)) ([3234c77](https://github.com/yschimke/compose-ai-tools/commit/3234c77d9636b8dfc8187b1434f696dab54d2bd5))

## [1.60.1](https://github.com/yschimke/compose-ai-tools/compare/v1.60.0...v1.60.1) (2026-08-31)


### Bug Fixes

* **design-artifacts:** pass shard exclusions by file ([#4912](https://github.com/yschimke/compose-ai-tools/issues/4912)) ([dfe60ff](https://github.com/yschimke/compose-ai-tools/commit/dfe60ff6d9e24adb3bfcde7d8112fd7f1bd16300))

## [1.60.0](https://github.com/yschimke/compose-ai-tools/compare/v1.59.1...v1.60.0) (2026-08-31)


### Features

* **bundle:** carry spatial scenes for WebXR previews ([#4907](https://github.com/yschimke/compose-ai-tools/issues/4907)) ([f23acad](https://github.com/yschimke/compose-ai-tools/commit/f23acadf1287906885f5cb9584a98f2c200baf11))

## [1.59.1](https://github.com/yschimke/compose-ai-tools/compare/v1.59.0...v1.59.1) (2026-08-31)


### Bug Fixes

* **renderer-xr:** align billboards with reviewer camera ([#4903](https://github.com/yschimke/compose-ai-tools/issues/4903)) ([7b7e69b](https://github.com/yschimke/compose-ai-tools/commit/7b7e69b38a036c0027338e9289e5ccb24c1e3560))
* **renderer-xr:** settle rotate-to-user bakes ([#4901](https://github.com/yschimke/compose-ai-tools/issues/4901)) ([14ea529](https://github.com/yschimke/compose-ai-tools/commit/14ea529ab453b6a7c354509e2a0a48161650ac4e))


### Performance Improvements

* **cli:** fetch Skiko natives on demand ([#4899](https://github.com/yschimke/compose-ai-tools/issues/4899)) ([5cf8bd7](https://github.com/yschimke/compose-ai-tools/commit/5cf8bd713f9c76b9b1756285c134bb75a6241bc6))

## [1.59.0](https://github.com/yschimke/compose-ai-tools/compare/v1.58.0...v1.59.0) (2026-08-31)


### Features

* **catalog:** support Remote Compose token catalogs ([#4896](https://github.com/yschimke/compose-ai-tools/issues/4896)) ([040b1cc](https://github.com/yschimke/compose-ai-tools/commit/040b1cc9f847070d2eb6e7aa9b41ecb0da205183))
* publish daemon launch schema metadata ([#4897](https://github.com/yschimke/compose-ai-tools/issues/4897)) ([cf00023](https://github.com/yschimke/compose-ai-tools/commit/cf00023f77a690f0085e6dea499681b474cd19ab))

## [1.58.0](https://github.com/yschimke/compose-ai-tools/compare/v1.57.0...v1.58.0) (2026-08-31)


### Features

* **discovery:** recognise Compose Multiplatform's own @Preview ([#4891](https://github.com/yschimke/compose-ai-tools/issues/4891)) ([a98cbb9](https://github.com/yschimke/compose-ai-tools/commit/a98cbb9392cf8153e78395eb0adf185b5926bcf6))


### Bug Fixes

* **discovery:** say something when a module's authored previews vanish ([#4890](https://github.com/yschimke/compose-ai-tools/issues/4890)) ([b561cd4](https://github.com/yschimke/compose-ai-tools/commit/b561cd479c377afabfb71d45f0c8c8312beb6e22))

## [1.57.0](https://github.com/yschimke/compose-ai-tools/compare/v1.56.2...v1.57.0) (2026-08-31)


### Features

* **design-map:** let override variants state absent references ([#4887](https://github.com/yschimke/compose-ai-tools/issues/4887)) ([3ceb188](https://github.com/yschimke/compose-ai-tools/commit/3ceb188a784fad83c47397796a19512b759463e6))

## [1.56.2](https://github.com/yschimke/compose-ai-tools/compare/v1.56.1...v1.56.2) (2026-08-31)


### Bug Fixes

* restore the Maven Central publish task list in release.yml ([#4880](https://github.com/yschimke/compose-ai-tools/issues/4880)) ([d247f19](https://github.com/yschimke/compose-ai-tools/commit/d247f19834190b95bd2d4f80b9f41c2bb8cdc4b7))

## [1.56.1](https://github.com/yschimke/compose-ai-tools/compare/v1.56.0...v1.56.1) (2026-08-30)


### Bug Fixes

* **ci:** publish-catalog never ran for a single-shard caller ([#4874](https://github.com/yschimke/compose-ai-tools/issues/4874)) ([4ba2b22](https://github.com/yschimke/compose-ai-tools/commit/4ba2b227ae438b796b04b8bfd612ce11a28a5078))
* **preview-diff:** stop every XR composite collapsing onto one render path ([#4867](https://github.com/yschimke/compose-ai-tools/issues/4867)) ([2519718](https://github.com/yschimke/compose-ai-tools/commit/2519718c8e81bfc08362833e18dca59d31888343))
* **serve-wasm:** bump the upstream pin and port the malformed-font-family fix ([#4873](https://github.com/yschimke/compose-ai-tools/issues/4873)) ([9da64a0](https://github.com/yschimke/compose-ai-tools/commit/9da64a06f5883672c63ff80635203b44c0bf50f1))
* **serve-wasm:** resync the fork with upstream wasm-ui and gate the drift ([#4871](https://github.com/yschimke/compose-ai-tools/issues/4871)) ([67f3a0c](https://github.com/yschimke/compose-ai-tools/commit/67f3a0ce0fbdbf9e6796589fea008786132fc956))

## [1.56.0](https://github.com/yschimke/compose-ai-tools/compare/v1.55.0...v1.56.0) (2026-08-30)


### Features

* **cli:** consume compose-preview-render-host for the offline commands ([#4861](https://github.com/yschimke/compose-ai-tools/issues/4861)) ([050b495](https://github.com/yschimke/compose-ai-tools/commit/050b4959f6c01c526353851532c470673e5b0a6c))


### Bug Fixes

* carry breakpointKit through the published manifest reader, and correct its contract ([#4851](https://github.com/yschimke/compose-ai-tools/issues/4851)) ([5843959](https://github.com/yschimke/compose-ai-tools/commit/584395975d90aac8e5b79679120c11597e9a23f2))
* **ci:** an import renders composables, not the third-party app's activities ([#4862](https://github.com/yschimke/compose-ai-tools/issues/4862)) ([ce62c4a](https://github.com/yschimke/compose-ai-tools/commit/ce62c4a1c0a28dcdcf26fab5ac5b1a793a605742))
* **ci:** pin download-artifact to a SHA that exists ([#4865](https://github.com/yschimke/compose-ai-tools/issues/4865)) ([9878e11](https://github.com/yschimke/compose-ai-tools/commit/9878e117818328ef006961aed1ca40fdbf6fdda8))
* **ci:** publish without checking the calling repository out ([#4859](https://github.com/yschimke/compose-ai-tools/issues/4859)) ([c18c387](https://github.com/yschimke/compose-ai-tools/commit/c18c38701264475b464c1844e5856179bbafd974))
* **ci:** surface the failing render's test results instead of losing them with the runner ([#4860](https://github.com/yschimke/compose-ai-tools/issues/4860)) ([fc0fef5](https://github.com/yschimke/compose-ai-tools/commit/fc0fef5c36320ab4b51b977acf71d6e884251096))
* **daemon-core:** regenerate the ABI dump after DataExtensionDescriptor moved ([#4854](https://github.com/yschimke/compose-ai-tools/issues/4854)) ([c0c12ae](https://github.com/yschimke/compose-ai-tools/commit/c0c12aeeea5701bc84ea224c0b0b15404ffbaa1e))
* pin every player coordinate to 1.55.0 and re-arm the staging guards ([#4852](https://github.com/yschimke/compose-ai-tools/issues/4852)) ([4e961c6](https://github.com/yschimke/compose-ai-tools/commit/4e961c6a02dc6acb292d27521b879abbae922675))
* stop pinning published player coordinates to a version that does not exist ([#4850](https://github.com/yschimke/compose-ai-tools/issues/4850)) ([f14d504](https://github.com/yschimke/compose-ai-tools/commit/f14d5049eb73c885f162395276ae91309038c060))

## [1.55.0](https://github.com/yschimke/compose-ai-tools/compare/v1.54.0...v1.55.0) (2026-08-30)


### Features

* **ci:** let the design-artifacts pipeline render a third-party checkout ([#4846](https://github.com/yschimke/compose-ai-tools/issues/4846)) ([f73bbbf](https://github.com/yschimke/compose-ai-tools/commit/f73bbbf9b1c11a41dc1287bffe4202b5e62edc7d))

## [1.54.0](https://github.com/yschimke/compose-ai-tools/compare/v1.53.1...v1.54.0) (2026-08-30)


### Features

* **design-artifacts:** let each system project its own design map ([#4843](https://github.com/yschimke/compose-ai-tools/issues/4843)) ([9b1a992](https://github.com/yschimke/compose-ai-tools/commit/9b1a992b1d68448dd15dfea6c1ddec7814b609f1))


### Bug Fixes

* drop the cross-repo Dockerfile mirror check ([#4834](https://github.com/yschimke/compose-ai-tools/issues/4834)) ([0aa637c](https://github.com/yschimke/compose-ai-tools/commit/0aa637c1d3cec65fd011999163f4edb932a3a586))

## [1.53.1](https://github.com/yschimke/compose-ai-tools/compare/v1.53.0...v1.53.1) (2026-08-29)


### Bug Fixes

* **serve-wasm:** read a colour override's argb, not a value it never has ([#4824](https://github.com/yschimke/compose-ai-tools/issues/4824)) ([6588de9](https://github.com/yschimke/compose-ai-tools/commit/6588de9280c78014000eae74779a33fa462745ac))
* **serve:** close the bug-report capture flow's dead ends ([#4823](https://github.com/yschimke/compose-ai-tools/issues/4823)) ([a921011](https://github.com/yschimke/compose-ai-tools/commit/a921011efa6cae8d0e037254564736ef3759f894))

## [1.53.0](https://github.com/yschimke/compose-ai-tools/compare/v1.52.0...v1.53.0) (2026-08-29)


### Features

* **figma:** extract native slot manifests ([#4808](https://github.com/yschimke/compose-ai-tools/issues/4808)) ([be7e125](https://github.com/yschimke/compose-ai-tools/commit/be7e1250b59479c41707954b2bd1501dba884044))
* **serve:** compose native preview slots in UI builder ([#4811](https://github.com/yschimke/compose-ai-tools/issues/4811)) ([ba1609e](https://github.com/yschimke/compose-ai-tools/commit/ba1609e05ab5f618292e410b3bf2c06581db9ee9))
* **serve:** upload and mark up bug report captures ([#4815](https://github.com/yschimke/compose-ai-tools/issues/4815)) ([f373cf3](https://github.com/yschimke/compose-ai-tools/commit/f373cf30a4c33976afbf1d091746ac5712c817c2))


### Bug Fixes

* **catalog:** support released slot runtime ([#4813](https://github.com/yschimke/compose-ai-tools/issues/4813)) ([eb20730](https://github.com/yschimke/compose-ai-tools/commit/eb2073098a569661fdd95ca22566bcdc92bb5ba8))
* **serve:** align preview card heights ([#4814](https://github.com/yschimke/compose-ai-tools/issues/4814)) ([1d18c67](https://github.com/yschimke/compose-ai-tools/commit/1d18c679340beb740811cfccf288f2ff0b43b92e))
* **serve:** restore revision menu images ([#4812](https://github.com/yschimke/compose-ai-tools/issues/4812)) ([6a6058a](https://github.com/yschimke/compose-ai-tools/commit/6a6058ad3b2f635a7fb175bf0b17235720dbfb5b))

## [1.52.0](https://github.com/yschimke/compose-ai-tools/compare/v1.51.0...v1.52.0) (2026-08-29)


### Features

* **serve:** add native Wasm UI composer ([#4807](https://github.com/yschimke/compose-ai-tools/issues/4807)) ([41ea5a5](https://github.com/yschimke/compose-ai-tools/commit/41ea5a525ea7f920b3a5bd72211d5ca9c224e3e5))
* **serve:** render CMP catalogs natively in Wasm ([#4803](https://github.com/yschimke/compose-ai-tools/issues/4803)) ([a4a3748](https://github.com/yschimke/compose-ai-tools/commit/a4a3748c56bab6afe0736edcb1f23385d97d4b4a))
* **xr:** provision the compositor from compose-preview-xr ([#4799](https://github.com/yschimke/compose-ai-tools/issues/4799)) ([5680796](https://github.com/yschimke/compose-ai-tools/commit/5680796c6951e2fed3efaf22f2cbbc1c77d074e4))


### Bug Fixes

* **deps:** consume compose-preview-contracts 2.1.0 ([#4798](https://github.com/yschimke/compose-ai-tools/issues/4798)) ([771b0b2](https://github.com/yschimke/compose-ai-tools/commit/771b0b2025e71d6ee1838434e815e6071c508d6c))
* satisfy remote compose remember lint ([#4806](https://github.com/yschimke/compose-ai-tools/issues/4806)) ([09c94c4](https://github.com/yschimke/compose-ai-tools/commit/09c94c42d654b75b38d0f52a8b5f0c49527b1c90))


### Performance Improvements

* split Vue bundles by web surface ([#4805](https://github.com/yschimke/compose-ai-tools/issues/4805)) ([de6a39e](https://github.com/yschimke/compose-ai-tools/commit/de6a39e7d0e4d364df605031ad45f8fb27c16191))

## [1.51.0](https://github.com/yschimke/compose-ai-tools/compare/v1.50.0...v1.51.0) (2026-08-29)


### Features

* **serve:** ship the Wasm preview UI by default ([#4796](https://github.com/yschimke/compose-ai-tools/issues/4796)) ([7f30946](https://github.com/yschimke/compose-ai-tools/commit/7f3094618b82c791b372586c841ebb036dac5233))

## [1.50.0](https://github.com/yschimke/compose-ai-tools/compare/v1.49.0...v1.50.0) (2026-08-29)


### Features

* **serve:** prototype a Wasm preview frontend ([#4786](https://github.com/yschimke/compose-ai-tools/issues/4786)) ([38579e9](https://github.com/yschimke/compose-ai-tools/commit/38579e9537e0748fd6974843eeee5823def1ec69))


### Bug Fixes

* **plugin:** order composePreviewBundle after every render task it reads ([#4792](https://github.com/yschimke/compose-ai-tools/issues/4792)) ([3d98583](https://github.com/yschimke/compose-ai-tools/commit/3d98583706f774fd58f5281e082eb3647ebeec0b))

## [1.49.0](https://github.com/yschimke/compose-ai-tools/compare/v1.48.0...v1.49.0) (2026-08-29)


### Features

* **xr:** make the render service handshake load-bearing ([#4781](https://github.com/yschimke/compose-ai-tools/issues/4781)) ([c8e5ef5](https://github.com/yschimke/compose-ai-tools/commit/c8e5ef5763ba3809d5676a99d4b3dd0609d4e26c))
* **xr:** single-source the XR render service protocol from a schema ([#4777](https://github.com/yschimke/compose-ai-tools/issues/4777)) ([be730f4](https://github.com/yschimke/compose-ai-tools/commit/be730f427d4144bf7c254d41a1f669e84e19720b))

## [1.48.0](https://github.com/yschimke/compose-ai-tools/compare/v1.47.0...v1.48.0) (2026-08-29)


### Features

* consume the wire contracts instead of building them ([#4771](https://github.com/yschimke/compose-ai-tools/issues/4771)) ([826008e](https://github.com/yschimke/compose-ai-tools/commit/826008e28240fba2e226abf7492b5bef37673d4c))
* name what is filed on the compare wall, and ask where a report belongs ([#4769](https://github.com/yschimke/compose-ai-tools/issues/4769)) ([40175a1](https://github.com/yschimke/compose-ai-tools/commit/40175a14d143434eefd290916a7b8b8f95d76091))

## [1.47.0](https://github.com/yschimke/compose-ai-tools/compare/v1.46.2...v1.47.0) (2026-08-29)


### Features

* split the VS Code extension into its own repository ([#4759](https://github.com/yschimke/compose-ai-tools/issues/4759)) ([c5d874e](https://github.com/yschimke/compose-ai-tools/commit/c5d874e40a4cc771dfb5dacca66fd7c9c49742b6))


### Bug Fixes

* **ci:** stop the parity bot reporting on runs it never measured ([#4763](https://github.com/yschimke/compose-ai-tools/issues/4763)) ([2089d68](https://github.com/yschimke/compose-ai-tools/commit/2089d68d53ec51a4b2829b6a92a08e4d9fc4d72b))
* close the split's follow-up gaps found in review ([#4760](https://github.com/yschimke/compose-ai-tools/issues/4760)) ([58f2da5](https://github.com/yschimke/compose-ai-tools/commit/58f2da5373493438f99decf684193bf1dfea1be6))
* **rc-player:** stop the CMP player doubling padding at density != 1 ([#4766](https://github.com/yschimke/compose-ai-tools/issues/4766)) ([8e48329](https://github.com/yschimke/compose-ai-tools/commit/8e4832966117bd2fab07549efa93333d808fbcad))
* **serve:** file a comparison's pair, not one panel of it ([#4767](https://github.com/yschimke/compose-ai-tools/issues/4767)) ([436e588](https://github.com/yschimke/compose-ai-tools/commit/436e58882ea655c3fa02a913ec5c3ca1a591daba))
* **serve:** give a design page the whole viewport width ([#4757](https://github.com/yschimke/compose-ai-tools/issues/4757)) ([33d8f1a](https://github.com/yschimke/compose-ai-tools/commit/33d8f1aa542c8659b680de86e5baec45104fbbd6))

## [1.46.2](https://github.com/yschimke/compose-ai-tools/compare/v1.46.1...v1.46.2) (2026-08-28)


### Bug Fixes

* **design-artifacts:** let a folded state fall through to the cell's props ([#4751](https://github.com/yschimke/compose-ai-tools/issues/4751)) ([e2cb56e](https://github.com/yschimke/compose-ai-tools/commit/e2cb56e956ce95ac4e0586123ce626658d08ce6a))
* **design-artifacts:** only trust cached structure at the file's current revision ([#4755](https://github.com/yschimke/compose-ai-tools/issues/4755)) ([ac85fea](https://github.com/yschimke/compose-ai-tools/commit/ac85fea03fb95176482e94d5592222834e594bab))


### Performance Improvements

* **design-artifacts:** read reference structure from the parity cache ([#4754](https://github.com/yschimke/compose-ai-tools/issues/4754)) ([68ade43](https://github.com/yschimke/compose-ai-tools/commit/68ade434db9aa90d1e7a3e2c4cd1d192b414f72a))

## [1.46.1](https://github.com/yschimke/compose-ai-tools/compare/v1.46.0...v1.46.1) (2026-08-28)


### Bug Fixes

* **catalog:** carry a second-tier cell's tier to every catalog that can list it ([#4741](https://github.com/yschimke/compose-ai-tools/issues/4741)) ([0559903](https://github.com/yschimke/compose-ai-tools/commit/055990354389e6e52636eea433152c4d5349f0f1))
* **design-artifacts:** let a stated absence earn the kit column, and fix the evidence fixture ([#4742](https://github.com/yschimke/compose-ai-tools/issues/4742)) ([8597078](https://github.com/yschimke/compose-ai-tools/commit/859707855cdaca4c83389f7c64ea9a47ede00ece))
* **design-artifacts:** respect the design-column opt-out, and say what an absence-only column is ([#4746](https://github.com/yschimke/compose-ai-tools/issues/4746)) ([48a49be](https://github.com/yschimke/compose-ai-tools/commit/48a49befb3e684fa24af42e652d17abd629690bb))
* **design-artifacts:** route a deferred override state to its own reseed ([#4747](https://github.com/yschimke/compose-ai-tools/issues/4747)) ([9a99dac](https://github.com/yschimke/compose-ai-tools/commit/9a99dac4f19e3738698962da8970b8064b830dd5))
* **rc-player:** stop the CMP player doubling the rounded clip radius ([#4744](https://github.com/yschimke/compose-ai-tools/issues/4744)) ([fd76e68](https://github.com/yschimke/compose-ai-tools/commit/fd76e6838ec46eb2cd600c5fa130f0116bf1fc70))
* **serve:** decode a query name before dropping the stale chrome pin ([#4743](https://github.com/yschimke/compose-ai-tools/issues/4743)) ([6185f5b](https://github.com/yschimke/compose-ai-tools/commit/6185f5b64a00e3a50965338897c8472fa1f2dd29))

## [1.46.0](https://github.com/yschimke/compose-ai-tools/compare/v1.45.0...v1.46.0) (2026-08-28)


### Features

* **serve:** let a variant cell declare itself second-tier ([#4734](https://github.com/yschimke/compose-ai-tools/issues/4734)) ([ab1839a](https://github.com/yschimke/compose-ai-tools/commit/ab1839abebcbf12e81831b6fb9fe1a116aeaa0ca))


### Bug Fixes

* **design-artifacts:** pair a compared variant by its own axes, and publish its stated absence ([#4740](https://github.com/yschimke/compose-ai-tools/issues/4740)) ([39c7b7d](https://github.com/yschimke/compose-ai-tools/commit/39c7b7d8949ed77013a86aefaac581d552011c03))
* **design-map:** read a variant's own kit correspondence, and its marker exactly ([#4737](https://github.com/yschimke/compose-ai-tools/issues/4737)) ([ab03de2](https://github.com/yschimke/compose-ai-tools/commit/ab03de26d71f7729d95f0affc3ab42a2c350870d))
* **remotecompose:** declare the density behavior the capture actually writes ([#4731](https://github.com/yschimke/compose-ai-tools/issues/4731)) ([f5780da](https://github.com/yschimke/compose-ai-tools/commit/f5780da30428ceeb7be12cff460f91881251b6ab))
* **serve:** mark catalogs explicitly, and replace an unrecognised chrome pin ([#4733](https://github.com/yschimke/compose-ai-tools/issues/4733)) ([9944030](https://github.com/yschimke/compose-ai-tools/commit/9944030cd6e24c10be122159e873777c2577539e))

## [1.45.0](https://github.com/yschimke/compose-ai-tools/compare/v1.44.0...v1.45.0) (2026-08-28)


### Features

* **catalog:** let a @CatalogVariant carry its own kit correspondence ([#4719](https://github.com/yschimke/compose-ai-tools/issues/4719)) ([2ed27c7](https://github.com/yschimke/compose-ai-tools/commit/2ed27c746c5fb5629171244bdf54bd64db6d45ca))
* **design-artifacts:** pair compared variants on the cross-system page ([#4721](https://github.com/yschimke/compose-ai-tools/issues/4721)) ([e64b14e](https://github.com/yschimke/compose-ai-tools/commit/e64b14ec4d46c5539fe7092b063f02c9131600ed))


### Bug Fixes

* address post-merge review findings on [#4680](https://github.com/yschimke/compose-ai-tools/issues/4680), [#4688](https://github.com/yschimke/compose-ai-tools/issues/4688) and [#4702](https://github.com/yschimke/compose-ai-tools/issues/4702) ([#4709](https://github.com/yschimke/compose-ai-tools/issues/4709)) ([8966e62](https://github.com/yschimke/compose-ai-tools/commit/8966e6276b4827496785a2be9813ed0560e94dd6))
* address post-merge review findings on [#4713](https://github.com/yschimke/compose-ai-tools/issues/4713) ([#4724](https://github.com/yschimke/compose-ai-tools/issues/4724)) ([270faeb](https://github.com/yschimke/compose-ai-tools/commit/270faeb112d09702bfb7a1c01ea7f611c223893f))
* **bundle-format:** record the Manifest's new field in the ABI dump ([#4716](https://github.com/yschimke/compose-ai-tools/issues/4716)) ([0f5c801](https://github.com/yschimke/compose-ai-tools/commit/0f5c801bc146c31f3d76446b556c73f2a6207338))
* **ci:** track the BTA types' published owner instead of hard-coding it ([#4718](https://github.com/yschimke/compose-ai-tools/issues/4718)) ([fcc11b3](https://github.com/yschimke/compose-ai-tools/commit/fcc11b3756e5a468445da3ffc68fd5d9188cfcf7))
* **design-map:** namespace absence keys and name seedless variants ([#4725](https://github.com/yschimke/compose-ai-tools/issues/4725)) ([a24c9a5](https://github.com/yschimke/compose-ai-tools/commit/a24c9a58b997ee5c605f6e1a8ae0a084306491bc))
* **design-map:** report a folded variant's stated absence ([#4722](https://github.com/yschimke/compose-ai-tools/issues/4722)) ([045dc7e](https://github.com/yschimke/compose-ai-tools/commit/045dc7e0ee56b6433ce8ef36484e71893b975439))
* **parity:** publish reference-side bounds in the rescaled raster's space ([#4708](https://github.com/yschimke/compose-ai-tools/issues/4708)) ([6bf8172](https://github.com/yschimke/compose-ai-tools/commit/6bf8172b63e0d9081db3f1455aaff5c7ef394324))
* **rc-player:** stop applying padding twice at density != 1 ([#4727](https://github.com/yschimke/compose-ai-tools/issues/4727)) ([d0bec30](https://github.com/yschimke/compose-ai-tools/commit/d0bec30a95a1a296ca07588aee25a8f8557263ea))
* **rc-player:** stop doubling the rounded clip radius at density != 1 ([#4710](https://github.com/yschimke/compose-ai-tools/issues/4710)) ([94311bc](https://github.com/yschimke/compose-ai-tools/commit/94311bc8b8f917822a70f62563880815235af810))
* **render-session:** publish Okio on the consumer compile classpath ([#4729](https://github.com/yschimke/compose-ai-tools/issues/4729)) ([c484604](https://github.com/yschimke/compose-ai-tools/commit/c484604080bb656706d0e6af5467bdbc8f10d24f))
* **serve:** close the four ways a cache generation could still be ignored ([#4720](https://github.com/yschimke/compose-ai-tools/issues/4720)) ([e8b10a6](https://github.com/yschimke/compose-ai-tools/commit/e8b10a67aceaae080ffa2ac566a23e0169a4d5fa))
* **serve:** give the page, its verdict and the rendered frame one cache generation ([#4714](https://github.com/yschimke/compose-ai-tools/issues/4714)) ([11e6d1f](https://github.com/yschimke/compose-ai-tools/commit/11e6d1f5ae90a8c61d74b43847fa5435f4741bf3))
* **serve:** let every catalog surface file a catalog bug ([#4706](https://github.com/yschimke/compose-ai-tools/issues/4706)) ([0521fb7](https://github.com/yschimke/compose-ai-tools/commit/0521fb7b4d18123ac1a834ff00be360657cc259d))
* **serve:** make the spec lane's sibling source a URL this caller can fetch ([#4711](https://github.com/yschimke/compose-ai-tools/issues/4711)) ([00e80c4](https://github.com/yschimke/compose-ai-tools/commit/00e80c4c9ccdf77f7c7d8a73938befc12342b5ac))
* **serve:** stop a plain module offering a catalog report, and pin the mode ([#4728](https://github.com/yschimke/compose-ai-tools/issues/4728)) ([7f29aa7](https://github.com/yschimke/compose-ai-tools/commit/7f29aa780bece821dcf65f98f1bc8c5565f3662a))

## [1.44.0](https://github.com/yschimke/compose-ai-tools/compare/v1.43.1...v1.44.0) (2026-08-28)


### Features

* **design-artifacts:** publish the parity verdict into the catalog bundle ([#4699](https://github.com/yschimke/compose-ai-tools/issues/4699)) ([403a544](https://github.com/yschimke/compose-ai-tools/commit/403a5447f4e945444578dd8b5849e4db63ef390c))


### Bug Fixes

* **ci:** restore contract-probe import order, which is red on main ([#4693](https://github.com/yschimke/compose-ai-tools/issues/4693)) ([2f806d8](https://github.com/yschimke/compose-ai-tools/commit/2f806d83c2e0883dd7098960cca26990337e9219))
* **ci:** restore ktfmt import order in ContractSurface.kt ([#4697](https://github.com/yschimke/compose-ai-tools/issues/4697)) ([9abb74c](https://github.com/yschimke/compose-ai-tools/commit/9abb74cc3479626d4886d7baa8905a6e23626cbf))
* **design-artifacts:** carry the project directory and preview function, stop deriving them ([#4690](https://github.com/yschimke/compose-ai-tools/issues/4690)) ([2213140](https://github.com/yschimke/compose-ai-tools/commit/2213140c2baa985146654a4c8035a971cc374293))
* **design-artifacts:** make the published parity verdict authoritative and safe to land ([#4702](https://github.com/yschimke/compose-ai-tools/issues/4702)) ([6fb2d65](https://github.com/yschimke/compose-ai-tools/commit/6fb2d659262ee38e08f5bedbc467413b964377a0))
* **harness:** hold the motion-index playing shot until every card rests ([#4701](https://github.com/yschimke/compose-ai-tools/issues/4701)) ([4b98f67](https://github.com/yschimke/compose-ai-tools/commit/4b98f671703010dd2edcb9ad4d5dd6460fc1c8bb))
* **serve:** size the hero well on the box's own height, not on a cap axis it may not own ([#4692](https://github.com/yschimke/compose-ai-tools/issues/4692)) ([7e2894f](https://github.com/yschimke/compose-ai-tools/commit/7e2894fb647b69f9bebc3c2b52050e29555633bd))

## [1.43.1](https://github.com/yschimke/compose-ai-tools/compare/v1.43.0...v1.43.1) (2026-08-28)


### Bug Fixes

* **agents:** cap fence indentation at three spaces in the entrypoint gate ([#4675](https://github.com/yschimke/compose-ai-tools/issues/4675)) ([03cb9b0](https://github.com/yschimke/compose-ai-tools/commit/03cb9b0e9d819348fb9d1028a25d79e5831da716))
* **data-render-core:** record PreviewFilter's id-exclude-file surface in the ABI dump ([#4685](https://github.com/yschimke/compose-ai-tools/issues/4685)) ([94d5013](https://github.com/yschimke/compose-ai-tools/commit/94d5013275e1221d043887186b432ee973190d8f))
* **design-artifacts:** keep cross-system row anchors unique, and reserve a wrapped heading ([#4681](https://github.com/yschimke/compose-ai-tools/issues/4681)) ([c25f88c](https://github.com/yschimke/compose-ai-tools/commit/c25f88cf0d3471ca0d5fd3dfc0e2346a48a6ecfe))
* **design-artifacts:** publish each catalog's own components on a shared design page ([#4680](https://github.com/yschimke/compose-ai-tools/issues/4680)) ([5f9eaff](https://github.com/yschimke/compose-ai-tools/commit/5f9eaff59b4afeb52f23d7fcb7645d0f458b62ce))
* **serve:** give a cropped system-card hero the same 220px row its plain sibling gets ([#4678](https://github.com/yschimke/compose-ai-tools/issues/4678)) ([4a3e656](https://github.com/yschimke/compose-ai-tools/commit/4a3e65693461d26849ce1c85db7e5533d464797c))
* **serve:** honour a catalog's declared dark surface in the viewer's Theme control ([#4683](https://github.com/yschimke/compose-ai-tools/issues/4683)) ([59d475f](https://github.com/yschimke/compose-ai-tools/commit/59d475f5b4bb6568b56524a23450e1d12cd6811c))
* **serve:** never print a clean parity verdict over a report this build could not read ([#4676](https://github.com/yschimke/compose-ai-tools/issues/4676)) ([79f79bb](https://github.com/yschimke/compose-ai-tools/commit/79f79bb6d5adaa1f98984f58bf005b82752f89b4))

## [1.43.0](https://github.com/yschimke/compose-ai-tools/compare/v1.42.0...v1.43.0) (2026-08-28)


### Features

* **renderer:** render activity tours against the manifest Application ([#4662](https://github.com/yschimke/compose-ai-tools/issues/4662)) ([226f89c](https://github.com/yschimke/compose-ai-tools/commit/226f89c2bb601a3bd48f3b265a2316139587c93b))
* **serve:** offer the compareWith sibling as a second source for the spec lane ([#4652](https://github.com/yschimke/compose-ai-tools/issues/4652)) ([9e09ef7](https://github.com/yschimke/compose-ai-tools/commit/9e09ef71762bb27404a63337b04ee8db0f4c0b63))
* **serve:** put the parity verdict on the comparison, anchored to the frame ([#4664](https://github.com/yschimke/compose-ai-tools/issues/4664)) ([68a7707](https://github.com/yschimke/compose-ai-tools/commit/68a770796ea57e5b7f011d592251dcd38d847048))


### Bug Fixes

* **agents:** stop the entrypoint gate vetoing a live import, and unblock flake triage ([#4671](https://github.com/yschimke/compose-ai-tools/issues/4671)) ([bd54f0c](https://github.com/yschimke/compose-ai-tools/commit/bd54f0c17ce332bd6dab2e7721a778479b54ee26))
* **bundle-format:** record appTourRobolectricPropertiesBody in the ABI dump ([#4673](https://github.com/yschimke/compose-ai-tools/issues/4673)) ([6205c9a](https://github.com/yschimke/compose-ai-tools/commit/6205c9a731bf9792916d953f048161416c8b056b))
* **ci:** schedule the contract probe for agent-grant-protocol sources ([#4656](https://github.com/yschimke/compose-ai-tools/issues/4656)) ([789e9bd](https://github.com/yschimke/compose-ai-tools/commit/789e9bd953cd5c4a33a75dbcd8b1dae5fadae57d))
* **cli:** stop doctor's probes following a captive portal's redirect ([#4667](https://github.com/yschimke/compose-ai-tools/issues/4667)) ([f07981d](https://github.com/yschimke/compose-ai-tools/commit/f07981d1a5f942f8637ed6ddddfd405d0173bcf4))
* close three review findings left on merged PRs ([#4665](https://github.com/yschimke/compose-ai-tools/issues/4665)) ([80c9198](https://github.com/yschimke/compose-ai-tools/commit/80c91980b8ea82b6c588d26bded9b1df068c785a))
* **deploy:** bound the branch probe and stop calling a raced catalog unpublished ([#4669](https://github.com/yschimke/compose-ai-tools/issues/4669)) ([d80ac0e](https://github.com/yschimke/compose-ai-tools/commit/d80ac0ef643e1158fa8fcf4b4e7aa8f9df786076))
* **deploy:** read .env the way Compose does before advising a deletion ([#4649](https://github.com/yschimke/compose-ai-tools/issues/4649)) ([c97f73e](https://github.com/yschimke/compose-ai-tools/commit/c97f73e91094a6880673b29ee3584875046700b7))
* **deploy:** size the live-seat budget from the CPU quota, not just nproc ([#4658](https://github.com/yschimke/compose-ai-tools/issues/4658)) ([55aa16e](https://github.com/yschimke/compose-ai-tools/commit/55aa16e77a9556f16347012a67995e92e5157769))
* **design-artifacts:** resolve RTL previews by locale and stop guessing a gutter density ([#4668](https://github.com/yschimke/compose-ai-tools/issues/4668)) ([30a1920](https://github.com/yschimke/compose-ai-tools/commit/30a1920ec5c51f8369f308dddd328313f8e931c4))
* **figma-svg:** drive the interaction a variant names before the capture ([#4655](https://github.com/yschimke/compose-ai-tools/issues/4655)) ([5d01e56](https://github.com/yschimke/compose-ai-tools/commit/5d01e566feba54b3f6e70e15d1948c8d4981cdc4))
* **layout-inspector:** advertise v18 for the vector-path transform ([#4650](https://github.com/yschimke/compose-ai-tools/issues/4650)) ([e724f0e](https://github.com/yschimke/compose-ai-tools/commit/e724f0ed9da388437bf0baee9d60d27e201b91fa))
* **renderer:** resolve previews whose parameters are all defaulted ([#4646](https://github.com/yschimke/compose-ai-tools/issues/4646)) ([6d3cc85](https://github.com/yschimke/compose-ai-tools/commit/6d3cc85e317a2ff340ab16ffb9a3c751fc8a49a1))
* **serve:** budget the parity verdict per comparison, and keep what a clean run said ([#4672](https://github.com/yschimke/compose-ai-tools/issues/4672)) ([c66d1ea](https://github.com/yschimke/compose-ai-tools/commit/c66d1ead0988072169c05ff70f7d5e4da0a96470))
* **serve:** dress the compare wall's rows only when they are shown ([#4660](https://github.com/yschimke/compose-ai-tools/issues/4660)) ([2eee945](https://github.com/yschimke/compose-ai-tools/commit/2eee94564f947267fb018315fc73f3d36dc4a2e4))
* **serve:** make a catalog re-point atomic and its persistence retryable ([#4647](https://github.com/yschimke/compose-ai-tools/issues/4647)) ([31aa27d](https://github.com/yschimke/compose-ai-tools/commit/31aa27d54a77a54ee3a467ed3baa009567ac9653))

## [1.42.0](https://github.com/yschimke/compose-ai-tools/compare/v1.41.0...v1.42.0) (2026-08-28)


### Features

* **design-artifacts:** carry the cross-system pairing on the published manifest ([#4623](https://github.com/yschimke/compose-ai-tools/issues/4623)) ([939d004](https://github.com/yschimke/compose-ai-tools/commit/939d004c109700fe18f592e2dd0d2b6a2383fb4a))
* **design-artifacts:** publish each component's cross-system parallel ([#4631](https://github.com/yschimke/compose-ai-tools/issues/4631)) ([f75e891](https://github.com/yschimke/compose-ai-tools/commit/f75e891f44d60651bfd689bb94a77ccf6dc3ce9d))
* **serve:** publish the preview server so the CLI can depend on it across repos ([#4641](https://github.com/yschimke/compose-ai-tools/issues/4641)) ([7ce44a2](https://github.com/yschimke/compose-ai-tools/commit/7ce44a2a00c2f5d761f122422779427bd5c53200))
* **serve:** seed the compare wall from the published scores, and name what is already filed ([#4643](https://github.com/yschimke/compose-ai-tools/issues/4643)) ([1598300](https://github.com/yschimke/compose-ai-tools/commit/15983002b63dfd387ee05314d2f0ef8ba92d5c81))


### Bug Fixes

* carry an ImageVector group's transform onto its paths instead of rastering the icon ([#4635](https://github.com/yschimke/compose-ai-tools/issues/4635)) ([20d9b51](https://github.com/yschimke/compose-ai-tools/commit/20d9b518cab9cf768cbbf6363349a131b741e6ef))
* **ci:** key the backdrop opt-out on GIF, and run the image tests in CI ([#4622](https://github.com/yschimke/compose-ai-tools/issues/4622)) ([ebf5615](https://github.com/yschimke/compose-ai-tools/commit/ebf5615612b0cd5840f1251226cafac61c668f3a))
* **ci:** schedule the contract probe for common/image-crop sources ([#4634](https://github.com/yschimke/compose-ai-tools/issues/4634)) ([d835007](https://github.com/yschimke/compose-ai-tools/commit/d8350076e004c3edc3fb4912a44e0d0a2c5d922d))
* **cli:** stop doctor ticking a 404 as a reachable host ([#4632](https://github.com/yschimke/compose-ai-tools/issues/4632)) ([ff43baa](https://github.com/yschimke/compose-ai-tools/commit/ff43baaac7705183c0040679d7d0e1d448c76121))
* **deploy:** derive the live-seat budget from cores as well as memory ([#4637](https://github.com/yschimke/compose-ai-tools/issues/4637)) ([463062e](https://github.com/yschimke/compose-ai-tools/commit/463062ece0b1de32721d65ca951dee865a55f0f9))
* **deploy:** refuse a .env line continuation instead of serving 502 ([#4640](https://github.com/yschimke/compose-ai-tools/issues/4640)) ([951a8b3](https://github.com/yschimke/compose-ai-tools/commit/951a8b3aff5ee2e731b00aa75d31cf3336d1768f))
* **design-artifacts:** stamp compareWith onto the written manifest, and refuse an empty id file ([#4629](https://github.com/yschimke/compose-ai-tools/issues/4629)) ([bae4a8e](https://github.com/yschimke/compose-ai-tools/commit/bae4a8e2b2c7c5f4e10295567fb4c7c413c15320))
* **figma-svg:** carry the variant seed through the desktop preview router ([#4638](https://github.com/yschimke/compose-ai-tools/issues/4638)) ([c28b5ab](https://github.com/yschimke/compose-ai-tools/commit/c28b5ab8da2d26c12f41e092cfe4eaea4e4f0d20))
* **serve:** key the theme cache on the render environment, not a sample ([#4636](https://github.com/yschimke/compose-ai-tools/issues/4636)) ([3a5e2f6](https://github.com/yschimke/compose-ai-tools/commit/3a5e2f6e1edd0ca145ac5acbbdc18e9c0eaa9da9))
* **serve:** let the load thresholds hold a load average, not a fraction ([#4627](https://github.com/yschimke/compose-ai-tools/issues/4627)) ([c5455d2](https://github.com/yschimke/compose-ai-tools/commit/c5455d26a0e51222f9005f5521e5dfd74876f029))
* **serve:** print the failure count on a fully warm catalog too ([#4626](https://github.com/yschimke/compose-ai-tools/issues/4626)) ([a4b85ae](https://github.com/yschimke/compose-ai-tools/commit/a4b85ae8a45d7ed456f62a579385d49112947891))
* **serve:** take the generation lock before clearing the dirty boundary ([#4642](https://github.com/yschimke/compose-ai-tools/issues/4642)) ([bfcb551](https://github.com/yschimke/compose-ai-tools/commit/bfcb55170962bb2c8305a794db5a0fa004c07ac2))

## [1.41.0](https://github.com/yschimke/compose-ai-tools/compare/v1.40.0...v1.41.0) (2026-08-28)


### Features

* **cli:** add --id-file, so a preview id containing a comma can be packed ([#4615](https://github.com/yschimke/compose-ai-tools/issues/4615)) ([5ddc4ef](https://github.com/yschimke/compose-ai-tools/commit/5ddc4ef200c656aaffca9718700dbbac4fd04b19))
* **deploy:** turn the image lane on where its gating repository is named ([#4608](https://github.com/yschimke/compose-ai-tools/issues/4608)) ([e286a24](https://github.com/yschimke/compose-ai-tools/commit/e286a2434d1bd6373f34a4700ba0c7bd99ca9623))
* make every CI-enforced rule reachable from every agent's entrypoint ([#4605](https://github.com/yschimke/compose-ai-tools/issues/4605)) ([3c45998](https://github.com/yschimke/compose-ai-tools/commit/3c4599818b87c6026bd4bc92b168f633a06a3922))


### Bug Fixes

* **ci:** composite transparent renders onto a backdrop before diffing them ([#4618](https://github.com/yschimke/compose-ai-tools/issues/4618)) ([d5af401](https://github.com/yschimke/compose-ai-tools/commit/d5af401ebfe5a836cd7659af70fe3928cb7246bc))
* **ci:** record the test-side ServeBackgroundWork crossing on the seam register ([#4620](https://github.com/yschimke/compose-ai-tools/issues/4620)) ([c5dd361](https://github.com/yschimke/compose-ai-tools/commit/c5dd361a8c34f374122425affc1e864ea58f9237))
* **serve:** count a dirty render the pass cannot replace as failed ([#4614](https://github.com/yschimke/compose-ai-tools/issues/4614)) ([339770a](https://github.com/yschimke/compose-ai-tools/commit/339770a257d94355c313e4cb48d4e3a7aebb76d7))
* **serve:** let --background-renders widen the passes, not just the permits ([#4616](https://github.com/yschimke/compose-ai-tools/issues/4616)) ([f124e77](https://github.com/yschimke/compose-ai-tools/commit/f124e77236f8ba0f748b00ca4244e4d22865970c))
* **serve:** say when a warm catalog is serving another build's renders ([#4609](https://github.com/yschimke/compose-ai-tools/issues/4609)) ([197df08](https://github.com/yschimke/compose-ai-tools/commit/197df0838f7e31c8df8b8e858d55bb4fa826abe5))

## [1.40.0](https://github.com/yschimke/compose-ai-tools/compare/v1.39.0...v1.40.0) (2026-08-28)


### Features

* **cli:** carry preview-id exclusions in a file, so an id may contain a comma ([#4602](https://github.com/yschimke/compose-ai-tools/issues/4602)) ([906fedb](https://github.com/yschimke/compose-ai-tools/commit/906fedbcb1f174330227351ab52919c1d30e343f))
* **serve:** order front-page sections by a group priority ([#4603](https://github.com/yschimke/compose-ai-tools/issues/4603)) ([0ce61b5](https://github.com/yschimke/compose-ai-tools/commit/0ce61b5e94364687a14d6fc20a224e0c81085b4f))

## [1.39.0](https://github.com/yschimke/compose-ai-tools/compare/v1.38.0...v1.39.0) (2026-08-27)


### Features

* **serve:** re-point a catalog's repo atomically instead of refusing it ([#4596](https://github.com/yschimke/compose-ai-tools/issues/4596)) ([63f79f0](https://github.com/yschimke/compose-ai-tools/commit/63f79f04ea09dc4afabf182594fb6fd7347f9056))


### Bug Fixes

* **deploy:** never retire a catalog we cannot put back ([#4595](https://github.com/yschimke/compose-ai-tools/issues/4595)) ([8c1bec8](https://github.com/yschimke/compose-ai-tools/commit/8c1bec8da56f1a9ab22587c6f5462ebb7a485d18))
* **deploy:** re-point a catalog that changed repositories, don't 409 past it ([#4592](https://github.com/yschimke/compose-ai-tools/issues/4592)) ([a986036](https://github.com/yschimke/compose-ai-tools/commit/a986036d98ecfdc4578e21f439c6759ea5eb2a36))
* **render:** pace the render lane's native animations off the paused clock ([#4589](https://github.com/yschimke/compose-ai-tools/issues/4589)) ([13bb036](https://github.com/yschimke/compose-ai-tools/commit/13bb036e8b06dc2acc1f7bdcc347d4c08273af83))
* **serve:** let a crop window shrink with the narrow-viewport thumbnail cap ([#4582](https://github.com/yschimke/compose-ai-tools/issues/4582)) ([e5832e0](https://github.com/yschimke/compose-ai-tools/commit/e5832e032f726879bb618af91659d001425b7775))
* **serve:** never schedule two staging writes that land on one file ([#4586](https://github.com/yschimke/compose-ai-tools/issues/4586)) ([3dc34e3](https://github.com/yschimke/compose-ai-tools/commit/3dc34e359d70073eb39edf17278bb3ab20d35e61))

## [1.38.0](https://github.com/yschimke/compose-ai-tools/compare/v1.37.1...v1.38.0) (2026-08-27)


### Features

* **contracts:** enforce explicit API and gate the ABI on eight contract modules ([#4561](https://github.com/yschimke/compose-ai-tools/issues/4561)) ([6e13bb2](https://github.com/yschimke/compose-ai-tools/commit/6e13bb27a1016ce935965b1d076296804c1123ae))
* **daemon-client:** enforce explicit API and gate the published ABI ([#4558](https://github.com/yschimke/compose-ai-tools/issues/4558)) ([fe29566](https://github.com/yschimke/compose-ai-tools/commit/fe295662f8a7d8b2319f4b3b03aa88710b2c23fc))
* **daemon-core:** enforce explicit API and gate the protocol ABI ([#4563](https://github.com/yschimke/compose-ai-tools/issues/4563)) ([311c119](https://github.com/yschimke/compose-ai-tools/commit/311c1199ec807cd9887b4657f8661e81094251c1))
* **daemon-launch:** gate the four representations of the launch descriptor against each other ([#4571](https://github.com/yschimke/compose-ai-tools/issues/4571)) ([8e42a6b](https://github.com/yschimke/compose-ai-tools/commit/8e42a6b1c81868104ac850182b4fb995217fe278))
* **data-products:** enforce explicit API and gate the ABI on the render and layout-inspector payload schemas ([#4565](https://github.com/yschimke/compose-ai-tools/issues/4565)) ([445ed73](https://github.com/yschimke/compose-ai-tools/commit/445ed737296b5d16569c1c88ad1853eea36e6dce))
* **serve:** copy the producer's artifact list instead of deriving one ([#4562](https://github.com/yschimke/compose-ai-tools/issues/4562)) ([101efb9](https://github.com/yschimke/compose-ai-tools/commit/101efb9e4bfbdbcb3479744af9f152125013f7be))
* **serve:** let a deployment name its background render lane ([#4560](https://github.com/yschimke/compose-ai-tools/issues/4560)) ([09c208b](https://github.com/yschimke/compose-ai-tools/commit/09c208b70d0d19d3780545e051b084f3ac8237c4))
* **serve:** regenerate inherited theme renders instead of trusting them ([#4573](https://github.com/yschimke/compose-ai-tools/issues/4573)) ([6ae8525](https://github.com/yschimke/compose-ai-tools/commit/6ae8525e10bcd838e9968799392d428c3a277f4a))


### Bug Fixes

* **ci:** reach the repo-wide schema discovery, and stop a poll budget flaking under load ([#4576](https://github.com/yschimke/compose-ai-tools/issues/4576)) ([83ee241](https://github.com/yschimke/compose-ai-tools/commit/83ee24191f127bf1fc5a041413be89d46341e577))
* **cli:** restore ktfmt formatting in ServeCatalogStoreTest ([#4570](https://github.com/yschimke/compose-ai-tools/issues/4570)) ([8fb31c1](https://github.com/yschimke/compose-ai-tools/commit/8fb31c19329d166729da4ee088595319eb351fb7))
* **deploy:** stop the baked JAVA_TOOL_OPTIONS from hiding every other knob ([#4575](https://github.com/yschimke/compose-ai-tools/issues/4575)) ([c61a4bf](https://github.com/yschimke/compose-ai-tools/commit/c61a4bf4d96e5959d425dd64dcab0845b2bd2844))
* **parity:** stop the browser adapter paying for an over-budget document ([#4577](https://github.com/yschimke/compose-ai-tools/issues/4577)) ([1c0e769](https://github.com/yschimke/compose-ai-tools/commit/1c0e769f3abbdae61f45b49fa0f1bd58c257da98))
* **serve:** a size refusal is a refusal on the motion route and in telemetry ([#4567](https://github.com/yschimke/compose-ai-tools/issues/4567)) ([18ad1fa](https://github.com/yschimke/compose-ai-tools/commit/18ad1fad783da60e09ce1e577d9afd1383c930b4))
* **serve:** close the convergence and ownership gaps in the dirty model ([#4574](https://github.com/yschimke/compose-ai-tools/issues/4574)) ([88df612](https://github.com/yschimke/compose-ai-tools/commit/88df6128f6b30562ca808e782fbf9734062886c9))
* **serve:** keep the document ceiling and reject a malformed artifact index ([#4569](https://github.com/yschimke/compose-ai-tools/issues/4569)) ([aab15bb](https://github.com/yschimke/compose-ai-tools/commit/aab15bb003325419e3f94a91f1353de8ebf6d115))
* **serve:** keep warmed theme renders across a release ([#4564](https://github.com/yschimke/compose-ai-tools/issues/4564)) ([7da9bdb](https://github.com/yschimke/compose-ai-tools/commit/7da9bdb871d9fce51e668614ee54e5fc44c0595e))
* **serve:** move the in-browser Wasm registration onto the publishing generation ([#4555](https://github.com/yschimke/compose-ai-tools/issues/4555)) ([8dbac2d](https://github.com/yschimke/compose-ai-tools/commit/8dbac2d780366b357bf25e26620f67312cde1ee0))
* **serve:** reject an artifact index naming two spellings of one file ([#4572](https://github.com/yschimke/compose-ai-tools/issues/4572)) ([6ade3d4](https://github.com/yschimke/compose-ai-tools/commit/6ade3d40fd30be5bb0ff315df8e9c1cfff1d6db2))

## [1.37.1](https://github.com/yschimke/compose-ai-tools/compare/v1.37.0...v1.37.1) (2026-08-27)


### Bug Fixes

* **daemon:** keep held-session frame timestamps on the simulated clock ([#4554](https://github.com/yschimke/compose-ai-tools/issues/4554)) ([efa95ad](https://github.com/yschimke/compose-ai-tools/commit/efa95ad3286cf24b796e4d51f39d2e783e8f1bd5))
* **deploy:** hold warmed theme renders on disk by default ([#4550](https://github.com/yschimke/compose-ai-tools/issues/4550)) ([f5d9361](https://github.com/yschimke/compose-ai-tools/commit/f5d936128d324ec613cc6e7fbd0628d9d1b215fe))
* **serve:** give each catalog load its own generation directory, and keep a size refusal a size refusal ([#4552](https://github.com/yschimke/compose-ai-tools/issues/4552)) ([72b6215](https://github.com/yschimke/compose-ai-tools/commit/72b6215ec57882b7532c791e08c076361fe3b9dc))

## [1.37.0](https://github.com/yschimke/compose-ai-tools/compare/v1.36.0...v1.37.0) (2026-08-27)


### Features

* **serve:** subtract a declared capture gutter when a sheet lays a render out ([#4542](https://github.com/yschimke/compose-ai-tools/issues/4542)) ([6d14063](https://github.com/yschimke/compose-ai-tools/commit/6d14063ea8919ee680212606ecf7225019248f38))


### Bug Fixes

* **ci:** schedule the contract probe on the pseudolocale module's own sources ([#4546](https://github.com/yschimke/compose-ai-tools/issues/4546)) ([db09175](https://github.com/yschimke/compose-ai-tools/commit/db0917519041a1501e614dcdc37e29634c9dcd0d))
* **deps:** take the rest of the minor/patch group, hold coil3 and robolectric ([#4548](https://github.com/yschimke/compose-ai-tools/issues/4548)) ([27225bc](https://github.com/yschimke/compose-ai-tools/commit/27225bc1f665e53223f73310e2acebb4214070eb))
* **serve:** keep one challenger at the optimizer door so parked catalogs rotate ([#4541](https://github.com/yschimke/compose-ai-tools/issues/4541)) ([4cbdb3c](https://github.com/yschimke/compose-ai-tools/commit/4cbdb3cf6bd2fcdfe168778ec5a4d0b893784547))

## [1.36.0](https://github.com/yschimke/compose-ai-tools/compare/v1.35.0...v1.36.0) (2026-08-27)


### ⚠ BREAKING CHANGES

* **parity:** make the portable kernel the live scorer ([#4518](https://github.com/yschimke/compose-ai-tools/issues/4518))

### Features

* **build:** prepare the preview-server split in-repo, as a separate build ([#4512](https://github.com/yschimke/compose-ai-tools/issues/4512)) ([11070f7](https://github.com/yschimke/compose-ai-tools/commit/11070f76b9dcdd349702f68eb6f234463741055d))
* **parity:** audit a catalog's acceptances on the parity dashboard, and document the loop ([#4508](https://github.com/yschimke/compose-ai-tools/issues/4508)) ([64bb32b](https://github.com/yschimke/compose-ai-tools/commit/64bb32b02be371db817d2edb86a3540ad5814c6a))
* **parity:** bound a document's total compressed artifact bytes ([#4529](https://github.com/yschimke/compose-ai-tools/issues/4529)) ([1531148](https://github.com/yschimke/compose-ai-tools/commit/15311486b61b5516073ef019d8bd4d4de4cb7f26))
* **parity:** export the alpha normalisation for consumers that decode elsewhere ([#4535](https://github.com/yschimke/compose-ai-tools/issues/4535)) ([56f82e4](https://github.com/yschimke/compose-ai-tools/commit/56f82e44eb18c990c882507be75643ceebc914b1))
* **parity:** give known-differences/v1 a memory ceiling and a partial-alpha rule ([#4506](https://github.com/yschimke/compose-ai-tools/issues/4506)) ([268455d](https://github.com/yschimke/compose-ai-tools/commit/268455dc1e20b960bdbe2460cab7d1728a125f08))
* **parity:** make the portable kernel the live scorer ([#4518](https://github.com/yschimke/compose-ai-tools/issues/4518)) ([db76e30](https://github.com/yschimke/compose-ai-tools/commit/db76e30e35d9a7e88e4b3614028ec4fde847bd3a))


### Bug Fixes

* address unresolved recent PR review findings ([#4499](https://github.com/yschimke/compose-ai-tools/issues/4499)) ([21ee31a](https://github.com/yschimke/compose-ai-tools/commit/21ee31a51b80256e03d6ae4aeef01bb6efdc46f6))
* **daemon:** seed a held Android session's knobs from the spec it was given ([#4539](https://github.com/yschimke/compose-ai-tools/issues/4539)) ([9b48639](https://github.com/yschimke/compose-ai-tools/commit/9b48639d588d488ecbab0292f8a84148948ca801))
* **deps:** move Remote Compose back to released coordinates ([#4538](https://github.com/yschimke/compose-ai-tools/issues/4538)) ([1b70bca](https://github.com/yschimke/compose-ai-tools/commit/1b70bca30a13d0f5aee514e186aabbdda6a134c5))
* **deps:** take the gradle minor/patch group, hold compose-multiplatform at 1.11.1 ([#4527](https://github.com/yschimke/compose-ai-tools/issues/4527)) ([5ad6876](https://github.com/yschimke/compose-ai-tools/commit/5ad68765452ba19d0595a69b3bcb05ffe8a0145a))
* **parity:** average premultiplied on the score path ([#4526](https://github.com/yschimke/compose-ai-tools/issues/4526)) ([9a8f472](https://github.com/yschimke/compose-ai-tools/commit/9a8f4724fa0cfcb8d3e45fcf8a1fa998854ef442))
* **parity:** keep a prototype-named tag an own key in the projected index ([#4531](https://github.com/yschimke/compose-ai-tools/issues/4531)) ([51071ab](https://github.com/yschimke/compose-ai-tools/commit/51071ab960a9f5e786791c91e51139ec437b99e8))
* **parity:** mirror JavaScript's blank-id test, not the JVM's ([#4523](https://github.com/yschimke/compose-ai-tools/issues/4523)) ([707f9f2](https://github.com/yschimke/compose-ai-tools/commit/707f9f223743e5702a7ebfc05412cca2350f372e))
* **parity:** stage a catalog's known differences so a served catalog has them ([#4515](https://github.com/yschimke/compose-ai-tools/issues/4515)) ([b2163c6](https://github.com/yschimke/compose-ai-tools/commit/b2163c606b0ba2f6c660d462d500c4f02b964df9))
* **parity:** take the locator's system from the session id, not the URL path ([#4514](https://github.com/yschimke/compose-ai-tools/issues/4514)) ([19b5c22](https://github.com/yschimke/compose-ai-tools/commit/19b5c2297c6ac7a07de6c04bda5d005886910122))
* **serve:** retry a catalog revision whose optional assets could not be fetched ([#4525](https://github.com/yschimke/compose-ai-tools/issues/4525)) ([59a8e28](https://github.com/yschimke/compose-ai-tools/commit/59a8e28e23c1e724f8e3673da6094262d44d7283))


### Performance Improvements

* **parity:** fetch no artifacts for a document the engine rejects outright ([#4517](https://github.com/yschimke/compose-ai-tools/issues/4517)) ([98259c5](https://github.com/yschimke/compose-ai-tools/commit/98259c5a508007d38e6f3f4c4e337767028d8d44))
* **serve:** release a parked optimizer's daemon so the pressure gate reopens ([#4536](https://github.com/yschimke/compose-ai-tools/issues/4536)) ([86c09b1](https://github.com/yschimke/compose-ai-tools/commit/86c09b1fb580b79027142b0fa662d68b712d86b4))

## [1.35.0](https://github.com/yschimke/compose-ai-tools/compare/v1.34.0...v1.35.0) (2026-08-25)


### Features

* **parity:** surface acceptance lifecycle states ([#4494](https://github.com/yschimke/compose-ai-tools/issues/4494)) ([d051805](https://github.com/yschimke/compose-ai-tools/commit/d051805cc50400195d7cf348a1f18d8bad488590))


### Bug Fixes

* **serve:** give theme optimization a useful idle window ([#4493](https://github.com/yschimke/compose-ai-tools/issues/4493)) ([a1415da](https://github.com/yschimke/compose-ai-tools/commit/a1415da8bb4c500960ed4ad1eb8983f4bf626847))
* **serve:** reap optimizer daemons while idle ([#4498](https://github.com/yschimke/compose-ai-tools/issues/4498)) ([958d73b](https://github.com/yschimke/compose-ai-tools/commit/958d73b9b04df8cd811174e24744cd8dc6eeed94))

## [1.34.0](https://github.com/yschimke/compose-ai-tools/compare/v1.33.0...v1.34.0) (2026-08-24)


### Features

* **discovery:** reject @CaptureGutter combined with @ScrollingPreview ([#4488](https://github.com/yschimke/compose-ai-tools/issues/4488)) ([53d6716](https://github.com/yschimke/compose-ai-tools/commit/53d67165c0c08529c11b5ac4c97534599eed24b7))
* **parity:** score scoped acceptances, in both hosts of one engine ([#4480](https://github.com/yschimke/compose-ai-tools/issues/4480)) ([ef8492c](https://github.com/yschimke/compose-ai-tools/commit/ef8492c9d9158ff0899423b4b2d42d867f06ff4b))
* **rc-compare:** compare both AndroidX embedded players ([#4490](https://github.com/yschimke/compose-ai-tools/issues/4490)) ([92988d3](https://github.com/yschimke/compose-ai-tools/commit/92988d3fb99c0b1ecfb69407c19840d8f8ef899e))


### Bug Fixes

* **ci:** restore Gradle 9.7.0 and serialize rename e2e ([#4491](https://github.com/yschimke/compose-ai-tools/issues/4491)) ([b9fc479](https://github.com/yschimke/compose-ai-tools/commit/b9fc479c93cd2046557a14a0314ffdcc8f851030))
* **ci:** unpin Gradle after serializing cancellation repair ([#4487](https://github.com/yschimke/compose-ai-tools/issues/4487)) ([47243aa](https://github.com/yschimke/compose-ai-tools/commit/47243aa900e4ff371f820eb51107cb383ca25542))
* **parity:** serve the header preflight a prefix, not the whole artifact ([#4484](https://github.com/yschimke/compose-ai-tools/issues/4484)) ([e42fb33](https://github.com/yschimke/compose-ai-tools/commit/e42fb33a4e18a3b5459ec2571664a843f0e2ddbf))
* **parity:** spell element.tolerance canonically, and compare the element gate in integers ([#4482](https://github.com/yschimke/compose-ai-tools/issues/4482)) ([abbd3d1](https://github.com/yschimke/compose-ai-tools/commit/abbd3d15aec691657e1bf347e049b85dd64325c7))
* **parity:** tell an unevaluated comparison from an empty one ([#4489](https://github.com/yschimke/compose-ai-tools/issues/4489)) ([bcf621b](https://github.com/yschimke/compose-ai-tools/commit/bcf621bf9b3888bf04e31e8e1290abfc1b0e1c71))
* **recording:** correct backdrop, missing frames and scaling in held recordings ([#4481](https://github.com/yschimke/compose-ai-tools/issues/4481)) ([d67f1ee](https://github.com/yschimke/compose-ai-tools/commit/d67f1ee370f6c956f86bb10747dcccd28b89977e))
* **release:** avoid long-path fixtures in Windows XR checkout ([#4485](https://github.com/yschimke/compose-ai-tools/issues/4485)) ([f359845](https://github.com/yschimke/compose-ai-tools/commit/f359845bf0d63078d3f1fb8945015677bc7bf843))
* **renderer:** preserve dark theme on CMP 1.12 ([#4486](https://github.com/yschimke/compose-ai-tools/issues/4486)) ([8431175](https://github.com/yschimke/compose-ai-tools/commit/8431175b8ea8128a79d59ea16fca01ae44cfc4f4))

## [1.33.0](https://github.com/yschimke/compose-ai-tools/compare/v1.32.0...v1.33.0) (2026-08-24)


### Features

* **gutter:** carry @CaptureGutter into the motion products and the live daemon lane ([#4466](https://github.com/yschimke/compose-ai-tools/issues/4466)) ([fda77f6](https://github.com/yschimke/compose-ai-tools/commit/fda77f6a0771b4dde49707e7cd3c6e4ee9c74df9))
* **parity:** define compose-preview-known-differences/v1 and its conformance fixtures ([#4463](https://github.com/yschimke/compose-ai-tools/issues/4463)) ([1722ef3](https://github.com/yschimke/compose-ai-tools/commit/1722ef3ffdd1af1e8f3a2cbf7b06f7c78bc37d36))
* **parity:** select an element on the focused comparison, and report that element ([#4465](https://github.com/yschimke/compose-ai-tools/issues/4465)) ([532bebd](https://github.com/yschimke/compose-ai-tools/commit/532bebdbf0ccb1bf11efbeaaf435177162f9bbb3))


### Bug Fixes

* **daemon:** invalidate the live projection when a dispatch renders ([#4475](https://github.com/yschimke/compose-ai-tools/issues/4475)) ([936f9cd](https://github.com/yschimke/compose-ai-tools/commit/936f9cd9df38e924c6ba0a204ab80c6bbb2c943c))
* **daemon:** lay the held scene out before projecting its semantics ([#4470](https://github.com/yschimke/compose-ai-tools/issues/4470)) ([dfca59d](https://github.com/yschimke/compose-ai-tools/commit/dfca59dc5572fa28b2aaf77c08fa6c1b790db1b6))
* **gutter:** exclude Android LONG and GIF scroll products from @CaptureGutter ([#4473](https://github.com/yschimke/compose-ai-tools/issues/4473)) ([5ccd14c](https://github.com/yschimke/compose-ai-tools/commit/5ccd14c31ba8de636e05c99df047aeccb3529e80))
* **gutter:** trim fixed-axis Android motion frames to the still's pixel target ([#4471](https://github.com/yschimke/compose-ai-tools/issues/4471)) ([567a4d6](https://github.com/yschimke/compose-ai-tools/commit/567a4d6f1f3b55a46936942f116e423f9aaeb70d))
* **parity:** a leap second needs a month end, and three rules the fixtures endorsed either way ([#4477](https://github.com/yschimke/compose-ai-tools/issues/4477)) ([e791015](https://github.com/yschimke/compose-ai-tools/commit/e791015d5d53e69b96b94691528c6405d3b17656))
* **parity:** pin the CMP/Wasm parity lane's wall clock ([#4462](https://github.com/yschimke/compose-ai-tools/issues/4462)) ([5a56589](https://github.com/yschimke/compose-ai-tools/commit/5a56589417ba4ee19760f4765314d15061231f57))
* **recording:** size a desktop recording from its measured content ([#4474](https://github.com/yschimke/compose-ai-tools/issues/4474)) ([8635530](https://github.com/yschimke/compose-ai-tools/commit/863553033f9393af8588b5ecaaa9dd3711f5a368))
* **serve:** survive a shadowed embedded player, and stop starving theme optimization ([#4464](https://github.com/yschimke/compose-ai-tools/issues/4464)) ([c3300b1](https://github.com/yschimke/compose-ai-tools/commit/c3300b1b46524ae2da7421cc3f6c586ccbfce566))

## [1.32.0](https://github.com/yschimke/compose-ai-tools/compare/v1.31.0...v1.32.0) (2026-08-22)


### Features

* **catalog:** point remote-m3 at the Wear reference catalog, not the harness sheet ([#4458](https://github.com/yschimke/compose-ai-tools/issues/4458)) ([4961667](https://github.com/yschimke/compose-ai-tools/commit/496166789b0fe58f82b1eeca8a46e888a6f0813f))
* **rc:** default to the embedded player, not the AOSP view player ([#4455](https://github.com/yschimke/compose-ai-tools/issues/4455)) ([eb290a0](https://github.com/yschimke/compose-ai-tools/commit/eb290a0762c173c253c3c06f5aebc46cdb1200b3))
* **serve:** let an approved agent grant carry image-upload access ([#4456](https://github.com/yschimke/compose-ai-tools/issues/4456)) ([842337a](https://github.com/yschimke/compose-ai-tools/commit/842337ab47af9f3163c75f3ea194f94ab00e69a3))


### Bug Fixes

* **auth:** name the requested capabilities in the handoff line ([#4460](https://github.com/yschimke/compose-ai-tools/issues/4460)) ([6e5cef4](https://github.com/yschimke/compose-ai-tools/commit/6e5cef492d1ab67ccf4a9c91d5b99a081582f591))
* **remote-m3:** say what the kit says, and frame each sticker like the cell it pairs with ([#4461](https://github.com/yschimke/compose-ai-tools/issues/4461)) ([23197e7](https://github.com/yschimke/compose-ai-tools/commit/23197e7f2752da6e5df63acd0aa75560bb1f8da5))

## [1.31.0](https://github.com/yschimke/compose-ai-tools/compare/v1.30.0...v1.31.0) (2026-08-22)


### Features

* **catalog:** compare across repositories, and against the kit both sides reproduce ([#4447](https://github.com/yschimke/compose-ai-tools/issues/4447)) ([c01c237](https://github.com/yschimke/compose-ai-tools/commit/c01c23768563ddd50652be8be43d98a15ba3f5f1))
* **compare:** put the design spec left of the render, everywhere ([#4437](https://github.com/yschimke/compose-ai-tools/issues/4437)) ([be3a3c1](https://github.com/yschimke/compose-ai-tools/commit/be3a3c1e5a6f3c5c7b3c528e3b10842504e67ac3))
* **parity:** a compose-parity-locator/v1 erratum — multi-component reports and reserved selection fields ([#4426](https://github.com/yschimke/compose-ai-tools/issues/4426)) ([a3e8606](https://github.com/yschimke/compose-ai-tools/commit/a3e8606cd52ee6406daa4062d6935dd62ba2c7ab))
* **preview:** add @CaptureGutter so a shadow can fall outside the render bounds ([#4445](https://github.com/yschimke/compose-ai-tools/issues/4445)) ([687076e](https://github.com/yschimke/compose-ai-tools/commit/687076e3db137b69ccfa1a8ef8d2439648965c18))
* **serve:** lift the front door's hero off its card on hover ([#4430](https://github.com/yschimke/compose-ai-tools/issues/4430)) ([bd7432c](https://github.com/yschimke/compose-ai-tools/commit/bd7432cef00c9307404befe2905348196bf15e3b))
* **serve:** show the diff column on the compare wall's reference lane ([#4428](https://github.com/yschimke/compose-ai-tools/issues/4428)) ([ce263b0](https://github.com/yschimke/compose-ai-tools/commit/ce263b07e02244793b503e2aa3b6b003ee0bdfcf))


### Bug Fixes

* **compare:** let the design-column header say which tool it came from ([#4440](https://github.com/yschimke/compose-ai-tools/issues/4440)) ([3aa645b](https://github.com/yschimke/compose-ai-tools/commit/3aa645b01605323d02cf5a7c50cfebafa1ee83d3))
* **design-artifacts:** measure a reference's placement, never estimate it ([#4436](https://github.com/yschimke/compose-ai-tools/issues/4436)) ([f5fbbf3](https://github.com/yschimke/compose-ai-tools/commit/f5fbbf35f6f499131bf48af3e0351582a3e725cf))
* **design-artifacts:** size a reference off what it draws, not its artboard ([#4429](https://github.com/yschimke/compose-ai-tools/issues/4429)) ([7407aa7](https://github.com/yschimke/compose-ai-tools/commit/7407aa729d01be424d9cde8b7c81f16f87b69a4c))
* **parity:** allow a signed bounds origin, refuse a reused reference, fix the pilot counts ([#4438](https://github.com/yschimke/compose-ai-tools/issues/4438)) ([95cee6d](https://github.com/yschimke/compose-ai-tools/commit/95cee6dfcefb48956a9b45b7bec865b32cffebc1))
* **preview:** make the capture gutter reach the paths the first pass missed ([#4454](https://github.com/yschimke/compose-ai-tools/issues/4454)) ([01abf92](https://github.com/yschimke/compose-ai-tools/commit/01abf92cf923579587f5996629628648bd10eb74))
* **rc-compare:** flatten onto the diff neutral before scoring in the browser ([#4451](https://github.com/yschimke/compose-ai-tools/issues/4451)) ([517f315](https://github.com/yschimke/compose-ai-tools/commit/517f3151794adab419f96d0e0b4fc712baec4f2f))
* **rc-compare:** publish each player's own pixels, not the diff neutral ([#4448](https://github.com/yschimke/compose-ai-tools/issues/4448)) ([5a86551](https://github.com/yschimke/compose-ai-tools/commit/5a865515826892e76dc1dec4534087d94d5ba846))
* **render:** nest a themeProvider override around a structural @PreviewWrapper ([#4449](https://github.com/yschimke/compose-ai-tools/issues/4449)) ([1d122d6](https://github.com/yschimke/compose-ai-tools/commit/1d122d66cbd95438cbeb5d6caccf14c0d3aed14c))
* **scroll:** truncate the GIF before re-encoding into it ([#4433](https://github.com/yschimke/compose-ai-tools/issues/4433)) ([872573a](https://github.com/yschimke/compose-ai-tools/commit/872573a37a68aa55f218b23bfcea535bc5905207))
* **semantics:** don't annotate a subtree that was measured but never placed ([#4432](https://github.com/yschimke/compose-ai-tools/issues/4432)) ([beaadec](https://github.com/yschimke/compose-ai-tools/commit/beaadec09d217cd314d75994fe270e72e8cdb2a8))
* **semantics:** finish honouring `placed` across every consumer of the tree ([#4441](https://github.com/yschimke/compose-ai-tools/issues/4441)) ([445a714](https://github.com/yschimke/compose-ai-tools/commit/445a714e4e9ce4873fb412506880caa09c4a2f98))
* **semantics:** mirror the `placed` diff field into the TypeScript differ ([#4444](https://github.com/yschimke/compose-ai-tools/issues/4444)) ([67c4ccc](https://github.com/yschimke/compose-ai-tools/commit/67c4ccc8d7955f758e58815a0a991cc3b4d16c4e))
* **serve:** keep a themed grid rendering after the on-screen batch drains ([#4450](https://github.com/yschimke/compose-ai-tools/issues/4450)) ([747469c](https://github.com/yschimke/compose-ai-tools/commit/747469cc1de3d84243580b862cc1846c7a6afa68))
* **serve:** pack catalog sub-groups into shared rows ([#4427](https://github.com/yschimke/compose-ai-tools/issues/4427)) ([e1dd194](https://github.com/yschimke/compose-ai-tools/commit/e1dd194543dac6447459ffc28cde461199e52ba4))
* **share-preview:** name the off image lane instead of a bare 404 ([#4446](https://github.com/yschimke/compose-ai-tools/issues/4446)) ([403847c](https://github.com/yschimke/compose-ai-tools/commit/403847ca00f4bcf9fa4be320315655953fd6a271))

## [1.30.0](https://github.com/yschimke/compose-ai-tools/compare/v1.29.0...v1.30.0) (2026-08-22)


### Features

* **serve:** find previews by the composables they call (`uses:`) ([#4424](https://github.com/yschimke/compose-ai-tools/issues/4424)) ([5388020](https://github.com/yschimke/compose-ai-tools/commit/53880207d857a7b46805180662a8f05e763f0522))
* **serve:** publish render history for the design catalogs ([#4418](https://github.com/yschimke/compose-ai-tools/issues/4418)) ([4f810d9](https://github.com/yschimke/compose-ai-tools/commit/4f810d984592dcd8ad0805a0643fa963d2d0c1d2))


### Bug Fixes

* **serve:** bound the optimizer pressure gate's recovery hold ([#4422](https://github.com/yschimke/compose-ai-tools/issues/4422)) ([59725e5](https://github.com/yschimke/compose-ai-tools/commit/59725e5d93ad269a6828bb427b5189b3f200695f))
* **serve:** correct four defects in the `uses:` filter ([#4425](https://github.com/yschimke/compose-ai-tools/issues/4425)) ([b43b982](https://github.com/yschimke/compose-ai-tools/commit/b43b9827508dafeb12b697a40c191a87239f082a))

## [1.29.0](https://github.com/yschimke/compose-ai-tools/compare/v1.28.0...v1.29.0) (2026-08-21)


### Features

* **serve:** collapse a component's variants in the change feed, and link the changelog ([#4414](https://github.com/yschimke/compose-ai-tools/issues/4414)) ([97dcc56](https://github.com/yschimke/compose-ai-tools/commit/97dcc5618125d2e651009df7450ea0a014ab1ab0))
* **serve:** mark which published revisions actually differ ([#4416](https://github.com/yschimke/compose-ai-tools/issues/4416)) ([27c7f15](https://github.com/yschimke/compose-ai-tools/commit/27c7f15b4070501717b111022e2686aed8784d9c))


### Bug Fixes

* **ci:** assert the Studio-parity gate compared something, independent of the flag ([#4417](https://github.com/yschimke/compose-ai-tools/issues/4417)) ([9151e1f](https://github.com/yschimke/compose-ai-tools/commit/9151e1f70ca86c523a5bf3dea75d436c0a8d5d0d))
* **design-artifacts:** score the publish-time report on two grounds ([#4411](https://github.com/yschimke/compose-ai-tools/issues/4411)) ([1d6b813](https://github.com/yschimke/compose-ai-tools/commit/1d6b813789eb0e41b5ef7615f67722f154a6dc5f))
* **samples:** stop the Studio-parity gate skipping itself green ([#4415](https://github.com/yschimke/compose-ai-tools/issues/4415)) ([17e619b](https://github.com/yschimke/compose-ai-tools/commit/17e619b0f64da5c14f8239d69ccf32d4b3944449))

## [1.28.0](https://github.com/yschimke/compose-ai-tools/compare/v1.27.0...v1.28.0) (2026-08-21)


### Features

* **deploy:** turn on agent grants wherever there is someone to approve them ([#4395](https://github.com/yschimke/compose-ai-tools/issues/4395)) ([e394ada](https://github.com/yschimke/compose-ai-tools/commit/e394adae2bd958e9298feda6b9bee4f4b2275452))
* **serve:** measure the live lane, and stop re-reading every frame ([#4408](https://github.com/yschimke/compose-ai-tools/issues/4408)) ([42cb2f3](https://github.com/yschimke/compose-ai-tools/commit/42cb2f38a195d4cbe09465d2daf2a4bf59f0a638))


### Bug Fixes

* **harness:** pin the serve captures' scrolling so the tree state stops drifting ([#4405](https://github.com/yschimke/compose-ai-tools/issues/4405)) ([917804c](https://github.com/yschimke/compose-ai-tools/commit/917804c2b23e8667bb909b5b366e0894066e3ac2))
* **parity:** stop the issue-index producer refusing locators its own writer emits ([#4404](https://github.com/yschimke/compose-ai-tools/issues/4404)) ([c3bc285](https://github.com/yschimke/compose-ai-tools/commit/c3bc285571cf3d7366f3147f3888782a0d3210db))
* **scorer:** score a comparison on two grounds so matching ink cannot vanish ([#4396](https://github.com/yschimke/compose-ai-tools/issues/4396)) ([5a6b3ab](https://github.com/yschimke/compose-ai-tools/commit/5a6b3ab0f718d0025c7f8099c05330633d453ce1))
* **serve:** carry a preview's ground and device frame into published catalogs ([#4406](https://github.com/yschimke/compose-ai-tools/issues/4406)) ([8251145](https://github.com/yschimke/compose-ai-tools/commit/8251145794265aa225e98d11d76af76b9a5febb5))
* **serve:** encode the withheld override axes as JSON, not a comma list ([#4403](https://github.com/yschimke/compose-ai-tools/issues/4403)) ([8d1c12f](https://github.com/yschimke/compose-ai-tools/commit/8d1c12f517e37c5a536391012ca994f0d7d3a171))
* **serve:** scope withheld override axes to the lanes the server draws ([#4407](https://github.com/yschimke/compose-ai-tools/issues/4407)) ([d67b2eb](https://github.com/yschimke/compose-ai-tools/commit/d67b2eb75b4957232e7c563476e66ecdd31dd924))
* **serve:** seed only the axes a baked-fallback render actually kept ([#4400](https://github.com/yschimke/compose-ai-tools/issues/4400)) ([c918b5b](https://github.com/yschimke/compose-ai-tools/commit/c918b5b58dbefab4e1b7a90d134e9b44e9508f38))
* **serve:** seed the viewer's knob controls from the request's overrides ([#4398](https://github.com/yschimke/compose-ai-tools/issues/4398)) ([8cf0b38](https://github.com/yschimke/compose-ai-tools/commit/8cf0b38ed433b296998924fdd1cb7101ac5565fc))
* **serve:** stop the comparison stage at a round device's bezel ([#4402](https://github.com/yschimke/compose-ai-tools/issues/4402)) ([108035f](https://github.com/yschimke/compose-ai-tools/commit/108035f22701698f180291926e71e54a4e762bcc))
* **serve:** tell the viewer which override axes it must not restore ([#4401](https://github.com/yschimke/compose-ai-tools/issues/4401)) ([53f40b6](https://github.com/yschimke/compose-ai-tools/commit/53f40b62fb98239e69bccbf5c8311f727f197d96))
* **serve:** withhold override axes by lane AND family, and only for a real lane ([#4409](https://github.com/yschimke/compose-ai-tools/issues/4409)) ([c3bdd4b](https://github.com/yschimke/compose-ai-tools/commit/c3bdd4b56b3858dd5241768dc8f3b74c11c91c93))

## [1.27.0](https://github.com/yschimke/compose-ai-tools/compare/v1.26.0...v1.27.0) (2026-08-20)


### Features

* **serve:** let an agent ask a human for temporary, scoped access ([#4394](https://github.com/yschimke/compose-ai-tools/issues/4394)) ([53a5745](https://github.com/yschimke/compose-ai-tools/commit/53a5745bd3c137c623a238e2b7db6be1fea7ccf5))


### Bug Fixes

* **harness:** regenerate the capsule fixture so it names Roboto Flex ([#4389](https://github.com/yschimke/compose-ai-tools/issues/4389)) ([2939e12](https://github.com/yschimke/compose-ai-tools/commit/2939e125c2a9515dfc8bcbfc1c7bd1491f051de6))
* **serve:** say what Live preview actually costs, and offer the sign-in on a site's own front door ([#4388](https://github.com/yschimke/compose-ai-tools/issues/4388)) ([5cce73a](https://github.com/yschimke/compose-ai-tools/commit/5cce73a1fb475005c8231cc7dd3410512af566c9))

## [1.26.0](https://github.com/yschimke/compose-ai-tools/compare/v1.25.0...v1.26.0) (2026-08-20)


### Features

* **cli:** add share-preview --mechanism serve ([#4374](https://github.com/yschimke/compose-ai-tools/issues/4374)) ([734f2e4](https://github.com/yschimke/compose-ai-tools/commit/734f2e46fe766a8020aa35c333fff91b40717a43))
* **cli:** let a project name its preview server ([#4379](https://github.com/yschimke/compose-ai-tools/issues/4379)) ([beb443a](https://github.com/yschimke/compose-ai-tools/commit/beb443a6a1a1f3f84567334b5fa55b9586755afd))
* **cli:** scope preview-server confirmations, and name this repo's host ([#4386](https://github.com/yschimke/compose-ai-tools/issues/4386)) ([b096923](https://github.com/yschimke/compose-ai-tools/commit/b09692375806f0bfc69993b389c971a5b6bc38cd))
* **serve:** open the design-spec lane on the triptych ([#4380](https://github.com/yschimke/compose-ai-tools/issues/4380)) ([4bfe476](https://github.com/yschimke/compose-ai-tools/commit/4bfe476cbb4b4e887e233cb9aec654a63945a636))
* **serve:** resolve one per-preview backdrop instead of guessing eight ([#4375](https://github.com/yschimke/compose-ai-tools/issues/4375)) ([3c72369](https://github.com/yschimke/compose-ai-tools/commit/3c72369975fd2886e35f95a67d94b8af07876091))


### Bug Fixes

* **backdrop:** a transparent explicit colour is not a showBackground sheet ([#4387](https://github.com/yschimke/compose-ai-tools/issues/4387)) ([c7949a8](https://github.com/yschimke/compose-ai-tools/commit/c7949a836b09a08a6aad509578fecef7bf9b64b2))
* **daemon:** apply pseudolocales on the live render lanes ([#4382](https://github.com/yschimke/compose-ai-tools/issues/4382)) ([ea9b4bf](https://github.com/yschimke/compose-ai-tools/commit/ea9b4bff5e3fbca2c6a9ff82f92ffc9ad8efe8af))
* **figma-svg:** vectorise drawWithCache chrome instead of rastering it ([#4381](https://github.com/yschimke/compose-ai-tools/issues/4381)) ([ad82108](https://github.com/yschimke/compose-ai-tools/commit/ad82108144112046d1d5621467dc519c46680986))
* **motion:** stop translucent GIF captures smearing their own frames ([#4383](https://github.com/yschimke/compose-ai-tools/issues/4383)) ([fea46f4](https://github.com/yschimke/compose-ai-tools/commit/fea46f4734eec261ef1f96eeb3f9d48a17116250))
* **preview-diff:** add a contrast pass, so a small real change isn't noise ([#4377](https://github.com/yschimke/compose-ai-tools/issues/4377)) ([c70934e](https://github.com/yschimke/compose-ai-tools/commit/c70934e114161b45eb0620bc5e5407c49f6d3ae6))
* **pseudolocale:** let a pseudolocale render clean up its own string cache ([#4385](https://github.com/yschimke/compose-ai-tools/issues/4385)) ([be93c90](https://github.com/yschimke/compose-ai-tools/commit/be93c90f9015361a7935fb3f49fb7be22eb81b22))
* **pseudolocale:** stop the wrap leaking out, and stop it swallowing the fallback ([#4384](https://github.com/yschimke/compose-ai-tools/issues/4384)) ([ab7b7e0](https://github.com/yschimke/compose-ai-tools/commit/ab7b7e0f61719c77fcb2aed637d840437cefae26))
* **serve:** send stream/visibility, and let it throttle the render rather than only the emit ([#4378](https://github.com/yschimke/compose-ai-tools/issues/4378)) ([125b8f1](https://github.com/yschimke/compose-ai-tools/commit/125b8f133d7d8dbec921c148ea3f6da4bda990e7))
* **serve:** stop the image lane's two budgets sharing a bucket ([#4370](https://github.com/yschimke/compose-ai-tools/issues/4370)) ([bd97167](https://github.com/yschimke/compose-ai-tools/commit/bd9716793c0d9a3ac5cb59c0398fdb44f1fdf43b))

## [1.25.0](https://github.com/yschimke/compose-ai-tools/compare/v1.24.0...v1.25.0) (2026-08-20)


### Features

* **annotations:** let an override cell declare the kit's whole assignment ([#4359](https://github.com/yschimke/compose-ai-tools/issues/4359)) ([c1b1323](https://github.com/yschimke/compose-ai-tools/commit/c1b1323295631e041cc6365fa2d891e898f4f4af))
* **serve:** add a GitHub-gated endpoint for uploading preview images ([#4366](https://github.com/yschimke/compose-ai-tools/issues/4366)) ([ea65a8c](https://github.com/yschimke/compose-ai-tools/commit/ea65a8cce3141ca8102a5750592f1567530ab5d2))
* **serve:** audit the one cache fault content-addressing cannot see ([#4369](https://github.com/yschimke/compose-ai-tools/issues/4369)) ([eda3c87](https://github.com/yschimke/compose-ai-tools/commit/eda3c8728c9ebb30ed6be18ddceaead0c6cae959))
* **serve:** put the front door's compare action on the card, and let the hero break out ([#4358](https://github.com/yschimke/compose-ai-tools/issues/4358)) ([2f67a69](https://github.com/yschimke/compose-ai-tools/commit/2f67a69329d820c8013016321cfd5511085a8d2a))
* **serve:** say whether the catalog blob cache actually survives a restart ([#4362](https://github.com/yschimke/compose-ai-tools/issues/4362)) ([2b11542](https://github.com/yschimke/compose-ai-tools/commit/2b115420c1448a650b7f35dee483a885cfdd4809))
* **serve:** show the component's authored caption ([#4357](https://github.com/yschimke/compose-ai-tools/issues/4357)) ([49ecd46](https://github.com/yschimke/compose-ai-tools/commit/49ecd46808e22bea7654e6717699138ce1dfc1ed))


### Bug Fixes

* **ci:** pin the Gradle wrapper to 9.7.0 until the 9.7.1 regression is fixed ([#4365](https://github.com/yschimke/compose-ai-tools/issues/4365)) ([1ad4ecf](https://github.com/yschimke/compose-ai-tools/commit/1ad4ecff095756c6a48ae5f6eee06ee05fb35630))
* **serve:** accept installation tokens and meter image-lane verification ([#4368](https://github.com/yschimke/compose-ai-tools/issues/4368)) ([9cd3f75](https://github.com/yschimke/compose-ai-tools/commit/9cd3f75220616cc6612950c60eaa1ab4c02356c9))
* **serve:** repair the front-door card's click target, state layer and focus state ([#4363](https://github.com/yschimke/compose-ai-tools/issues/4363)) ([164dd9d](https://github.com/yschimke/compose-ai-tools/commit/164dd9d5e78ed70ba68ba67a5a4074c80e62f101))
* **serve:** report configured persistence as a decision, not as proof ([#4367](https://github.com/yschimke/compose-ai-tools/issues/4367)) ([0e8632b](https://github.com/yschimke/compose-ai-tools/commit/0e8632b8133c3cb53c220171562592ebb9fe9689))
* **serve:** source captions from the publish that owns the render ([#4361](https://github.com/yschimke/compose-ai-tools/issues/4361)) ([2759f6e](https://github.com/yschimke/compose-ai-tools/commit/2759f6eed233eaa17500d844c168da1ed0b96e5f))

## [1.24.0](https://github.com/yschimke/compose-ai-tools/compare/v1.23.0...v1.24.0) (2026-08-20)


### Features

* **compose/semantics:** state the render density on the payload ([#4341](https://github.com/yschimke/compose-ai-tools/issues/4341)) ([9fe8993](https://github.com/yschimke/compose-ai-tools/commit/9fe89931a2708021cc682c89ecbcee0747546530))
* **design-pages:** mark a node we reached apart from one we built ([#4351](https://github.com/yschimke/compose-ai-tools/issues/4351)) ([cb678b4](https://github.com/yschimke/compose-ai-tools/commit/cb678b40e5c05016285c02880cd6c7cd8a457c03))
* **serve:** give the viewer full layout boxes and the whole theme token set ([#4347](https://github.com/yschimke/compose-ai-tools/issues/4347)) ([0a7c6e4](https://github.com/yschimke/compose-ai-tools/commit/0a7c6e46b7b6dc4a35193fbe7ff2d025872b9e99))
* **serve:** link the Source panel's snippet to its KDoc pages ([#4348](https://github.com/yschimke/compose-ai-tools/issues/4348)) ([74981fe](https://github.com/yschimke/compose-ai-tools/commit/74981fe463f835cda53ced64079ae75858df1fff))
* **serve:** make the catalog blob cache clearable and legible ([#4339](https://github.com/yschimke/compose-ai-tools/issues/4339)) ([31a4f0b](https://github.com/yschimke/compose-ai-tools/commit/31a4f0b200070a414fcfd19eaa83f9d9b05de1ac))
* **serve:** offer the design comparison from the front door ([#4349](https://github.com/yschimke/compose-ai-tools/issues/4349)) ([23438be](https://github.com/yschimke/compose-ai-tools/commit/23438be63906ba5810c72b68d284152209333ec3))


### Bug Fixes

* **inspect:** name the typeface and Material role on Wear typography ([#4342](https://github.com/yschimke/compose-ai-tools/issues/4342)) ([89f93ea](https://github.com/yschimke/compose-ai-tools/commit/89f93eafe9ae170a88cd8519e4791fea71a1df6c))
* **serve:** close the admin holes and the census cost in the cache surface ([#4352](https://github.com/yschimke/compose-ai-tools/issues/4352)) ([834e23b](https://github.com/yschimke/compose-ai-tools/commit/834e23beb1879273aa0c17e7370bd7c35f5bc2d5))
* **serve:** correct five page-shape holes in the KDoc link resolver ([#4350](https://github.com/yschimke/compose-ai-tools/issues/4350)) ([8c97b37](https://github.com/yschimke/compose-ai-tools/commit/8c97b373f818ca41bf8b823ddc78dfdd903957a6))
* **serve:** fold breakpoints in the component drawer and palette ([#4336](https://github.com/yschimke/compose-ai-tools/issues/4336)) ([228885c](https://github.com/yschimke/compose-ai-tools/commit/228885c7ec26e29186e699916c551adc96a94e9f))
* **serve:** hand the capture to the clipboard, and put the report box away ([#4345](https://github.com/yschimke/compose-ai-tools/issues/4345)) ([07fad35](https://github.com/yschimke/compose-ai-tools/commit/07fad35b42d0de5a4e5ac944261d364fc40a21d9))
* **serve:** keep a design node's box to its own clips, and compose the clip's transform ([#4343](https://github.com/yschimke/compose-ai-tools/issues/4343)) ([fdbf505](https://github.com/yschimke/compose-ai-tools/commit/fdbf5056cb7a29bb746d2a3f2e8d6a0bf85d96f3))
* **serve:** keep a request-scoped lease busy for its whole life ([#4337](https://github.com/yschimke/compose-ai-tools/issues/4337)) ([06701fc](https://github.com/yschimke/compose-ai-tools/commit/06701fceac38dd37119979ad705e18eb8ac6e2cc))
* **serve:** keep the front door's compare action for provider-neutral references ([#4354](https://github.com/yschimke/compose-ai-tools/issues/4354)) ([4dc7f8a](https://github.com/yschimke/compose-ai-tools/commit/4dc7f8ad6fb931906bd556a1ea7f75895e871d03))
* **serve:** measure a design node's clipped box, not the shape its clip hides ([#4338](https://github.com/yschimke/compose-ai-tools/issues/4338)) ([670a8bd](https://github.com/yschimke/compose-ai-tools/commit/670a8bd0473f976d3b5bcc4356e6bf5f02a1ebac))
* **serve:** resolve the breakpoint fold per theme lane ([#4346](https://github.com/yschimke/compose-ai-tools/issues/4346)) ([f65178f](https://github.com/yschimke/compose-ai-tools/commit/f65178f59a051dd221889fc612776f00c98faf22))

## [1.23.0](https://github.com/yschimke/compose-ai-tools/compare/v1.22.0...v1.23.0) (2026-08-20)


### Features

* **catalog:** let a component claim motion authored on its own @Preview ([#4329](https://github.com/yschimke/compose-ai-tools/issues/4329)) ([d6f4651](https://github.com/yschimke/compose-ai-tools/commit/d6f46510ae22fed19cc407588e1645e8fda4fe65))
* **serve:** answer commit-pinned catalog asset reads from the blob pool ([#4316](https://github.com/yschimke/compose-ai-tools/issues/4316)) ([2a800c2](https://github.com/yschimke/compose-ai-tools/commit/2a800c2c9ae9c3f2ea89735a25f35bfc399d7a24))
* **serve:** collapse the motion browser by component and by theme ([#4317](https://github.com/yschimke/compose-ai-tools/issues/4317)) ([d10441c](https://github.com/yschimke/compose-ai-tools/commit/d10441cd4685c72163e1a0d344f8a3d4b626fb26))
* **serve:** invite the live lane from the preview itself ([#4332](https://github.com/yschimke/compose-ai-tools/issues/4332)) ([f8a8fd3](https://github.com/yschimke/compose-ai-tools/commit/f8a8fd39e2b3719fbf1c0114f908ca2a3e13127d))
* **serve:** open a sectioned catalog on All ([#4311](https://github.com/yschimke/compose-ai-tools/issues/4311)) ([6dd5a1b](https://github.com/yschimke/compose-ai-tools/commit/6dd5a1bd414e0b63700a776bb202cd4bbe152763))


### Bug Fixes

* **deps:** update dependency org.gradle:gradle-tooling-api to v9.7.1 ([#4320](https://github.com/yschimke/compose-ai-tools/issues/4320)) ([233927f](https://github.com/yschimke/compose-ai-tools/commit/233927f08af3d2868c911628d0f72af51e5925e8))
* **design-pages:** stop counting the kit's own internals as missing components ([#4335](https://github.com/yschimke/compose-ai-tools/issues/4335)) ([f137a2f](https://github.com/yschimke/compose-ai-tools/commit/f137a2f64f225a98a558720fa1184203237b1eb5))
* **renderer:** settle a pressed capture's ripple on a clock Robolectric has ([#4315](https://github.com/yschimke/compose-ai-tools/issues/4315)) ([0a5ee80](https://github.com/yschimke/compose-ai-tools/commit/0a5ee8061ebb452841ee657b3dde45253be50dcc))
* **serve:** keep the catalog blob cache's ceiling true once requests fill it ([#4322](https://github.com/yschimke/compose-ai-tools/issues/4322)) ([f7e9591](https://github.com/yschimke/compose-ai-tools/commit/f7e959163e6d6413c08f871135e7a7f957ee390e))
* **serve:** keep the live frame pump alive when a frame will not decode ([#4321](https://github.com/yschimke/compose-ai-tools/issues/4321)) ([f7c4468](https://github.com/yschimke/compose-ai-tools/commit/f7c4468024c0d102adcbcf2f16674e5f76d2c1d5))
* **serve:** reach /report-bug on a top-level site, and route pixel bugs by name ([#4330](https://github.com/yschimke/compose-ai-tools/issues/4330)) ([d7fc426](https://github.com/yschimke/compose-ai-tools/commit/d7fc426e2e5d2911a3e4c90348df2b641d82c24d))
* **serve:** stop an idle browser tab pinning the server's idle clock ([#4326](https://github.com/yschimke/compose-ai-tools/issues/4326)) ([4843415](https://github.com/yschimke/compose-ai-tools/commit/4843415ca2f9231ba99ead77630d17ca8f9b6e91))


### Performance Improvements

* **daemon:** back the live frame loop off while nothing is moving ([#4307](https://github.com/yschimke/compose-ai-tools/issues/4307)) ([b4b704a](https://github.com/yschimke/compose-ai-tools/commit/b4b704af6bd546a6c3fbe1a92bdec238c66982e3))

## [1.22.0](https://github.com/yschimke/compose-ai-tools/compare/v1.21.0...v1.22.0) (2026-08-20)


### Features

* **deploy:** serve wear-m3-catalog on wear.preview.coo.ee ([#4296](https://github.com/yschimke/compose-ai-tools/issues/4296)) ([89244b2](https://github.com/yschimke/compose-ai-tools/commit/89244b2579c3240fc9cd0915da8e3d5a791e9c9b))
* **design-artifacts:** publish a design reference on the ground its sticker stands on ([#4297](https://github.com/yschimke/compose-ai-tools/issues/4297)) ([c3273b8](https://github.com/yschimke/compose-ai-tools/commit/c3273b825a9e25ce2e38977d6f864f4af3a05f7a))
* **serve:** browse a catalog's motion captures on one page ([#4276](https://github.com/yschimke/compose-ai-tools/issues/4276)) ([8c63796](https://github.com/yschimke/compose-ai-tools/commit/8c637961f5ee46dc63500457bc5163ca27eb3a5d))
* **serve:** keep fetched catalog bytes across reloads and restarts ([#4303](https://github.com/yschimke/compose-ai-tools/issues/4303)) ([d484c8d](https://github.com/yschimke/compose-ai-tools/commit/d484c8d2f51826d99c8a58f1ef994665914b869c))
* **serve:** publish a top-level site without a restart ([#4301](https://github.com/yschimke/compose-ai-tools/issues/4301)) ([2a1b2ff](https://github.com/yschimke/compose-ai-tools/commit/2a1b2ffaf080ad7ce6868eb21f11c178a5af0bbd))


### Bug Fixes

* **daemon:** run looper-scheduled work in a held interactive session ([#4293](https://github.com/yschimke/compose-ai-tools/issues/4293)) ([9eb73cd](https://github.com/yschimke/compose-ai-tools/commit/9eb73cd9bb0ac558ef5145b4cef9829181e497de))
* **deploy:** restate caddy's CMD so the container starts at all ([#4305](https://github.com/yschimke/compose-ai-tools/issues/4305)) ([16ae58e](https://github.com/yschimke/compose-ai-tools/commit/16ae58e6beb1d3ddbeb87e64ec28dc37eadfd849))
* **design-artifacts:** pool the split classpath for wear-m3 and remote-m3 ([#4275](https://github.com/yschimke/compose-ai-tools/issues/4275)) ([452a748](https://github.com/yschimke/compose-ai-tools/commit/452a748bf488b3f843a79b7c93cac1a99f2a5854))
* **design-artifacts:** say when a pinned driver ignores reference-backdrop ([#4302](https://github.com/yschimke/compose-ai-tools/issues/4302)) ([c750649](https://github.com/yschimke/compose-ai-tools/commit/c7506495c7f2b871f9ee537046e95b6bfc68170c))
* **figma-svg:** take every wear-m3-catalog SVG row above 99% ([#4304](https://github.com/yschimke/compose-ai-tools/issues/4304)) ([9076e61](https://github.com/yschimke/compose-ai-tools/commit/9076e619e6df80c226ce0a9585098be01c7ccb6b))
* **preview:** diff a PR against the baseline for its own base, not the branch tip ([#4277](https://github.com/yschimke/compose-ai-tools/issues/4277)) ([25456da](https://github.com/yschimke/compose-ai-tools/commit/25456daf165ea38ff956291ca5718358a8cf43b6))
* **serve:** fold a component's breakpoints onto one card ([#4279](https://github.com/yschimke/compose-ai-tools/issues/4279)) ([1a32f6c](https://github.com/yschimke/compose-ai-tools/commit/1a32f6ca6657609149af737582fdec1ff25fc45f))
* **serve:** let the comparison wall be reported against its own catalog ([#4295](https://github.com/yschimke/compose-ai-tools/issues/4295)) ([623edfe](https://github.com/yschimke/compose-ai-tools/commit/623edfe5ce9f1164a31b08746c4bfc64bd1d646e))
* **serve:** make the Theme dropdown's rows readable on a dark page ([#4300](https://github.com/yschimke/compose-ai-tools/issues/4300)) ([39bf40e](https://github.com/yschimke/compose-ai-tools/commit/39bf40e1f0a38a0d7249cef7e68cbfcdb0030e6e))
* **serve:** paint live frames newest-wins ([#4298](https://github.com/yschimke/compose-ai-tools/issues/4298)) ([ae376d3](https://github.com/yschimke/compose-ai-tools/commit/ae376d300f0f1c73ba871fc836d17030f06f3019))
* **serve:** regenerate the motion-browser fixture against current main ([#4292](https://github.com/yschimke/compose-ai-tools/issues/4292)) ([cd3fa06](https://github.com/yschimke/compose-ai-tools/commit/cd3fa0687f3847ab2f8bfb4b4f1357c9c34f9c8c))
* **serve:** release a session lease and a live stream from a cancellable finally ([#4299](https://github.com/yschimke/compose-ai-tools/issues/4299)) ([b5d7dc5](https://github.com/yschimke/compose-ai-tools/commit/b5d7dc5b966b1b7f669918d61376e57c17588b5b))
* **serve:** score a comparison over its drawn content, not the whole canvas ([#4294](https://github.com/yschimke/compose-ai-tools/issues/4294)) ([6426fb0](https://github.com/yschimke/compose-ai-tools/commit/6426fb0af90cd8dea3b61201449d7d582e94d6cd))
* **serve:** stop a shut idle gate from parking theme optimisation forever ([#4288](https://github.com/yschimke/compose-ai-tools/issues/4288)) ([cd68db7](https://github.com/yschimke/compose-ai-tools/commit/cd68db7b6454cf5d69cb178196e91fe69528c907))

## [1.21.0](https://github.com/yschimke/compose-ai-tools/compare/v1.20.0...v1.21.0) (2026-08-19)


### Features

* **preview:** show the mapped Figma node beside Before/After in the diff ([#4273](https://github.com/yschimke/compose-ai-tools/issues/4273)) ([e1a59c3](https://github.com/yschimke/compose-ai-tools/commit/e1a59c385e42f3eac9927116f463241035ae9494))
* **serve:** floating report launcher, and capture what you can actually see ([#4271](https://github.com/yschimke/compose-ai-tools/issues/4271)) ([7a6494b](https://github.com/yschimke/compose-ai-tools/commit/7a6494bca8a6be26136c1730076b2a629008f014))
* **serve:** inspect typography on published catalogs and per-preview daemons ([#4266](https://github.com/yschimke/compose-ai-tools/issues/4266)) ([54087cf](https://github.com/yschimke/compose-ai-tools/commit/54087cfe5a128a7bb4ad779f90132400a68fb747))


### Bug Fixes

* **daemon:** carry a preview's own overrides into the held/live merge ([#4272](https://github.com/yschimke/compose-ai-tools/issues/4272)) ([e567f9c](https://github.com/yschimke/compose-ai-tools/commit/e567f9ca12ac24fe83d834e70d2df7184b2b6c24))
* **daemon:** make a live click show the component's press feedback ([#4274](https://github.com/yschimke/compose-ai-tools/issues/4274)) ([b58f852](https://github.com/yschimke/compose-ai-tools/commit/b58f8521be19f9f3f6cdc129ca3053056c09ec10))
* **rc-player:** load the player-supplied system variables every frame ([#4267](https://github.com/yschimke/compose-ai-tools/issues/4267)) ([cc0010f](https://github.com/yschimke/compose-ai-tools/commit/cc0010ffa4331bd1eceb13aaffc239b07cbb03dc))
* **serve:** read a default-valued uiMode as the default, not a pin ([#4270](https://github.com/yschimke/compose-ai-tools/issues/4270)) ([743cd09](https://github.com/yschimke/compose-ai-tools/commit/743cd096723a4f30be4e381c47478e7a344b3ad9))
* **serve:** resolve snapshot coordinates and record a bundle's repositories ([#4269](https://github.com/yschimke/compose-ai-tools/issues/4269)) ([e16a5d6](https://github.com/yschimke/compose-ai-tools/commit/e16a5d67df923f0a5b7f42024fcc8cdb47e22583))

## [1.20.0](https://github.com/yschimke/compose-ai-tools/compare/v1.19.0...v1.20.0) (2026-08-19)


### Features

* **design-map:** read a breakpoint fan-out as a size axis, not an ambiguous mode ([#4262](https://github.com/yschimke/compose-ai-tools/issues/4262)) ([77d469e](https://github.com/yschimke/compose-ai-tools/commit/77d469e251073c528f88b118ce92abb56e6a7332))


### Bug Fixes

* **a11y:** announce the label a focus stop merges ([#4255](https://github.com/yschimke/compose-ai-tools/issues/4255)) ([bcd9ca0](https://github.com/yschimke/compose-ai-tools/commit/bcd9ca0ba1fe0012205924d624a63c0502601748))
* **a11y:** roll a stop's label up by ancestry, not by geometry ([#4258](https://github.com/yschimke/compose-ai-tools/issues/4258)) ([8d9282d](https://github.com/yschimke/compose-ai-tools/commit/8d9282db5cacedf29f6b2d1d1456c12488c8a075))
* **preview:** settle the desktop daemon, serve settle+motion pairs, land exact coordinates ([#4260](https://github.com/yschimke/compose-ai-tools/issues/4260)) ([276818c](https://github.com/yschimke/compose-ai-tools/commit/276818cb6bad7fb5a9bd9858cb40ecd92859ac23))
* **serve:** route typography inspection to the catalog's live daemon ([#4256](https://github.com/yschimke/compose-ai-tools/issues/4256)) ([e09e33a](https://github.com/yschimke/compose-ai-tools/commit/e09e33ad4921a5320f5bccabcecce0d4d30b6ff8))

## [1.19.0](https://github.com/yschimke/compose-ai-tools/compare/v1.18.0...v1.19.0) (2026-08-19)


### Features

* **design-map:** let --strict accept an absence somebody wrote down ([#4250](https://github.com/yschimke/compose-ai-tools/issues/4250)) ([9eabefa](https://github.com/yschimke/compose-ai-tools/commit/9eabefa2234dd2ee33e2174194db45384cd98ae9))


### Bug Fixes

* **preview:** record the clock position the render loop actually reached ([#4248](https://github.com/yschimke/compose-ai-tools/issues/4248)) ([6bbb744](https://github.com/yschimke/compose-ai-tools/commit/6bbb744aa11beca03feef1b27ce88733a20112b0))

## [1.18.0](https://github.com/yschimke/compose-ai-tools/compare/v1.17.0...v1.18.0) (2026-08-19)


### Features

* **preview:** settle a time-driven reveal before the still capture ([#4242](https://github.com/yschimke/compose-ai-tools/issues/4242)) ([5f7a4da](https://github.com/yschimke/compose-ai-tools/commit/5f7a4da2241935e0140bc7faf687633491659fd4))


### Bug Fixes

* **preview:** honour an exact settle coordinate, and widen the motion collision ([#4246](https://github.com/yschimke/compose-ai-tools/issues/4246)) ([5e0be96](https://github.com/yschimke/compose-ai-tools/commit/5e0be966eb74d29e9acd081dd9345a58274f7673))

## [1.17.0](https://github.com/yschimke/compose-ai-tools/compare/v1.16.0...v1.17.0) (2026-08-19)


### Features

* **renderer:** implement @InteractionPreview on Robolectric, and stop a motion failure taking the still ([#4240](https://github.com/yschimke/compose-ai-tools/issues/4240)) ([0b26f81](https://github.com/yschimke/compose-ai-tools/commit/0b26f81b6efa2fea8e58c7d6916c5d4905467386))
* **serve:** make catalog startup load order configurable ([#4233](https://github.com/yschimke/compose-ai-tools/issues/4233)) ([df13f8d](https://github.com/yschimke/compose-ai-tools/commit/df13f8dcd14258ea48c486bad99e7ef0e6c640df))


### Bug Fixes

* **daemon:** seed the Remote Compose override before the first composition pass ([#4241](https://github.com/yschimke/compose-ai-tools/issues/4241)) ([ba14c3c](https://github.com/yschimke/compose-ai-tools/commit/ba14c3c0fb37597841b4ce22e748a452a0bbd269))
* **plugin:** scope the skiko skew check to one resolved classpath ([#4235](https://github.com/yschimke/compose-ai-tools/issues/4235)) ([9b7199b](https://github.com/yschimke/compose-ai-tools/commit/9b7199b5c931aa7a8e0ddcc6fda87b88e79f51f7))
* **serve:** ask the reporter for a title on the catalog issue report ([#4237](https://github.com/yschimke/compose-ai-tools/issues/4237)) ([67c1589](https://github.com/yschimke/compose-ai-tools/commit/67c1589441747b198ed49c158c8e1bb5662c90ab))
* **serve:** keep a shared-line scaffold annotation's declaration, and index extensions by callable name ([#4227](https://github.com/yschimke/compose-ai-tools/issues/4227)) ([7b6fcd9](https://github.com/yschimke/compose-ai-tools/commit/7b6fcd92da6c08c66e36a729f16b45b5bbd123dc))
* **serve:** name the Skiko skew in the 409 a dead render lane returns ([#4243](https://github.com/yschimke/compose-ai-tools/issues/4243)) ([55d5652](https://github.com/yschimke/compose-ai-tools/commit/55d5652e8b6409b6cdef9e206546ec25e32ae107))
* **serve:** pair a bundle's Skiko bindings with its native, and stop a tripped lane blacking out baked pixels ([#4236](https://github.com/yschimke/compose-ai-tools/issues/4236)) ([e49413c](https://github.com/yschimke/compose-ai-tools/commit/e49413cd904eef181db9b6c540291b38fba6d764))
* **serve:** stop a sectioned catalog spending a row on its `⋯` menu ([#4232](https://github.com/yschimke/compose-ai-tools/issues/4232)) ([bc447f1](https://github.com/yschimke/compose-ai-tools/commit/bc447f1d5e98dbaa669f7376b85b4a903f5adba2))

## [1.16.0](https://github.com/yschimke/compose-ai-tools/compare/v1.15.0...v1.16.0) (2026-08-19)


### Features

* **design-artifacts:** let a catalog exempt semantics-less renders from the completeness gate ([#4175](https://github.com/yschimke/compose-ai-tools/issues/4175)) ([453bc84](https://github.com/yschimke/compose-ai-tools/commit/453bc844d0dcfd4885d81aca8a9a3e398837a3de))
* **design-catalog:** unlist compose-m3 / wear-m3 and scope both to pipeline features ([#4195](https://github.com/yschimke/compose-ai-tools/issues/4195)) ([58ed189](https://github.com/yschimke/compose-ai-tools/commit/58ed189fd32be131894ed0926188c6cf86ffdce3))
* **rc-player:** distribute the Wasm player as a consumable npm bundle ([#4194](https://github.com/yschimke/compose-ai-tools/issues/4194)) ([f1f4eb3](https://github.com/yschimke/compose-ai-tools/commit/f1f4eb33671b5b690083073844301cf4c8640912))
* **rc-player:** replace the host font map with an RcTypefaceLoader interface ([#4178](https://github.com/yschimke/compose-ai-tools/issues/4178)) ([654a33d](https://github.com/yschimke/compose-ai-tools/commit/654a33ddaaa3b4eb1e52975f9e1190a9309ae13b))
* **rc-player:** ship a real default RcTypefaceLoader and move manifest loading into shared code ([#4185](https://github.com/yschimke/compose-ai-tools/issues/4185)) ([72947d7](https://github.com/yschimke/compose-ai-tools/commit/72947d74b81f5215bab2005e0522f8b02be309c6))
* **rc-player:** ship the iOS player as an XCFramework consumable from Swift ([#4193](https://github.com/yschimke/compose-ai-tools/issues/4193)) ([2c1faab](https://github.com/yschimke/compose-ai-tools/commit/2c1faab3d1788c3c2fab3b4029f83d09961b0ac0))
* serve the Wear M3 design-kit catalog on preview.coo.ee ([#4191](https://github.com/yschimke/compose-ai-tools/issues/4191)) ([09b6111](https://github.com/yschimke/compose-ai-tools/commit/09b6111d80225c7a887817251ec72a4363518c8a))


### Bug Fixes

* **build:** stop publishing the vendored embedded player, and record its package collision ([#4217](https://github.com/yschimke/compose-ai-tools/issues/4217)) ([eb84fd9](https://github.com/yschimke/compose-ai-tools/commit/eb84fd9ad53ad5c5180583dc72a522a67e40ac9e))
* **ci:** give the Kotlin/Native compiler its own heap for the release link ([#4205](https://github.com/yschimke/compose-ai-tools/issues/4205)) ([25e4872](https://github.com/yschimke/compose-ai-tools/commit/25e4872120b1cf01f8499da7275db3d142681229))
* **ci:** make the filmstrip, the interactive E2E and the serve routing tests deterministic ([#4187](https://github.com/yschimke/compose-ai-tools/issues/4187)) ([e654e1a](https://github.com/yschimke/compose-ai-tools/commit/e654e1abd7b915a9e0358c4daa5c70bd04ffce82))
* **ci:** repair serve cache and fixture expectations ([#4188](https://github.com/yschimke/compose-ai-tools/issues/4188)) ([fe0e0dc](https://github.com/yschimke/compose-ai-tools/commit/fe0e0dc46cc6555e3d84fb57891ea34f10a0c1fc))
* **daemon:** seed named overrides before the first composition pass ([#4223](https://github.com/yschimke/compose-ai-tools/issues/4223)) ([f404798](https://github.com/yschimke/compose-ai-tools/commit/f404798569b9c29566531f6fa44602f5a051e1ff))
* **deploy,serve:** address Codex review on the rollout and verification fixes ([#4207](https://github.com/yschimke/compose-ai-tools/issues/4207)) ([dff399d](https://github.com/yschimke/compose-ai-tools/commit/dff399ddc6e00530369b041ae3d2392deefa4ca7))
* **deploy,serve:** stop reporting success over surviving replicas, held locks and stale caches ([#4199](https://github.com/yschimke/compose-ai-tools/issues/4199)) ([c01e56c](https://github.com/yschimke/compose-ai-tools/commit/c01e56cb11fba4576e140d82fba87e285de80977))
* **design-artifacts:** stop split-mode taking the expensive default in silence ([#4226](https://github.com/yschimke/compose-ai-tools/issues/4226)) ([465b908](https://github.com/yschimke/compose-ai-tools/commit/465b90880ccff0a875958e2e3386606a4f238ff4))
* **design-artifacts:** type-check completeness.$comment ([#4201](https://github.com/yschimke/compose-ai-tools/issues/4201)) ([32f71e0](https://github.com/yschimke/compose-ai-tools/commit/32f71e00f972cd314b166dcb8d11a427acf69f43))
* **design-map:** pair a dark-only catalog with its sole capture ([#4196](https://github.com/yschimke/compose-ai-tools/issues/4196)) ([e745f58](https://github.com/yschimke/compose-ai-tools/commit/e745f58919944d582dd44062810a47dc5ce1088b))
* **preview:** coordinate rollouts and optimizer load ([#4168](https://github.com/yschimke/compose-ai-tools/issues/4168)) ([5b11d4c](https://github.com/yschimke/compose-ai-tools/commit/5b11d4cbcf50b77b8870a0abbc8d4da6d0788fcd))
* **rc-js-player:** request a second document's axis, and re-measure for it ([#4180](https://github.com/yschimke/compose-ai-tools/issues/4180)) ([e50e2d1](https://github.com/yschimke/compose-ai-tools/commit/e50e2d1a47dd1a6895af1e0e8532bbe2e39fb393))
* **rc-player:** evaluate content-state operations declared at the document root ([#4221](https://github.com/yschimke/compose-ai-tools/issues/4221)) ([14f3368](https://github.com/yschimke/compose-ai-tools/commit/14f33684fbe19378c2d2afe2816ca2ce9dccaf31))
* **rc-player:** follow a replaced named-value holder, and rebuild semantics on invalidation ([#4213](https://github.com/yschimke/compose-ai-tools/issues/4213)) ([78c3b16](https://github.com/yschimke/compose-ai-tools/commit/78c3b166bca5389e4a4ca01cd0ab2e6644ae3215))
* **rc-player:** named-value changes rebuild RcPlayerState and discard animation and touch state ([#4181](https://github.com/yschimke/compose-ai-tools/issues/4181)) ([7f90b25](https://github.com/yschimke/compose-ai-tools/commit/7f90b252f4df8f4cf9b3c2e3cedefe33f717b481))
* **rc-player:** resolve branded typefaces in both embedded lanes ([#4174](https://github.com/yschimke/compose-ai-tools/issues/4174)) ([0d9216c](https://github.com/yschimke/compose-ai-tools/commit/0d9216c6d8d250eb025ea83365f7b558fa2223b9))
* **rc-player:** resolve colours computed in a draw-content block ([#4171](https://github.com/yschimke/compose-ai-tools/issues/4171)) ([f92344f](https://github.com/yschimke/compose-ai-tools/commit/f92344f8b50bd605ca3397a5b4d7d6ab18e2b28c))
* **rc-player:** un-strand RcNamedValueRenderTest from the old source set ([#4186](https://github.com/yschimke/compose-ai-tools/issues/4186)) ([2e91f6d](https://github.com/yschimke/compose-ai-tools/commit/2e91f6da9a31d12a0bdc9fe2383935d44abafa6e))
* **rc-player:** unrepresentable named types, colliding font identities, swallowed cancellation ([#4198](https://github.com/yschimke/compose-ai-tools/issues/4198)) ([f0a8613](https://github.com/yschimke/compose-ai-tools/commit/f0a86139d03803f47f4d7102dca68c532fc15699))
* **release:** check the Swift tag before writing, and compute one snapshot version ([#4208](https://github.com/yschimke/compose-ai-tools/issues/4208)) ([550dd18](https://github.com/yschimke/compose-ai-tools/commit/550dd18c23bcd8cf0120f9185c00a4e532bada36))
* **release:** publish Apple targets from macOS, and make the Swift tag resolvable ([#4197](https://github.com/yschimke/compose-ai-tools/issues/4197)) ([dc9b115](https://github.com/yschimke/compose-ai-tools/commit/dc9b1152753ea20f47f20e345fc12fb39d8f10a1))
* **renderer:** bind the desktop PNG encode against whatever skiko resolves ([#4200](https://github.com/yschimke/compose-ai-tools/issues/4200)) ([42d2776](https://github.com/yschimke/compose-ai-tools/commit/42d2776c00a165942e57f1ce0dd243c2b85e09da))
* **serve:** assert the viewer cache header a laneless catalog actually gets ([#4203](https://github.com/yschimke/compose-ai-tools/issues/4203)) ([4693b8d](https://github.com/yschimke/compose-ai-tools/commit/4693b8d7ba55655cc057a824bbdbf290d306dfac))
* **serve:** rename a helper colliding with the preview, and scope usage rules per module ([#4206](https://github.com/yschimke/compose-ai-tools/issues/4206)) ([a8ccf1c](https://github.com/yschimke/compose-ai-tools/commit/a8ccf1c4a9486de0c9663b871fe7d49fdcbabff6))
* **serve:** show the component a delegating sticker delegates to ([#4179](https://github.com/yschimke/compose-ai-tools/issues/4179)) ([157287b](https://github.com/yschimke/compose-ai-tools/commit/157287b78b61b61651547a565d5ff32ff93237c6))

## [1.15.0](https://github.com/yschimke/compose-ai-tools/compare/v1.14.1...v1.15.0) (2026-08-18)


### Features

* **serve:** persist warmed theme renders across restarts and regenerations ([#4145](https://github.com/yschimke/compose-ai-tools/issues/4145)) ([bd112b8](https://github.com/yschimke/compose-ai-tools/commit/bd112b8d3421146410aeaaa112815c769673924d))


### Bug Fixes

* **deps:** update dependency com.squareup.okhttp3:okhttp to v5.5.0 ([#4154](https://github.com/yschimke/compose-ai-tools/issues/4154)) ([cf2ab41](https://github.com/yschimke/compose-ai-tools/commit/cf2ab415d7cf81eaf16edc11a0f83c3781b3f09f))
* **serve:** address missed Codex review findings ([#4162](https://github.com/yschimke/compose-ai-tools/issues/4162)) ([4781e20](https://github.com/yschimke/compose-ai-tools/commit/4781e20284ec69a0ec0c0e254fa118e35ef21f22))
* **serve:** address PR 4162 review feedback ([#4163](https://github.com/yschimke/compose-ai-tools/issues/4163)) ([c4a737d](https://github.com/yschimke/compose-ai-tools/commit/c4a737d961f27af4a80980d6c0be1efbc6016126))
* **serve:** await cold style override renders ([#4152](https://github.com/yschimke/compose-ai-tools/issues/4152)) ([4c0c7a6](https://github.com/yschimke/compose-ai-tools/commit/4c0c7a6a4e5c262b114bed5419510d051922dd0a))
* **serve:** clarify status health and capacity ([#4155](https://github.com/yschimke/compose-ai-tools/issues/4155)) ([12e921f](https://github.com/yschimke/compose-ai-tools/commit/12e921feec907e7576a4b8ce74280e32412fe9e9))
* **serve:** improve UI issue reports ([#4153](https://github.com/yschimke/compose-ai-tools/issues/4153)) ([57ad6b2](https://github.com/yschimke/compose-ai-tools/commit/57ad6b2c661d8682365b64d895c206bdbbac10ef))
* **serve:** keep pinned revision controls consistent ([#4157](https://github.com/yschimke/compose-ai-tools/issues/4157)) ([e608bb4](https://github.com/yschimke/compose-ai-tools/commit/e608bb4d63391a7e59c32541ddfb5d21b33bc468))
* **serve:** name the renderer in Catalog mode, and offer what the staging can answer ([#4160](https://github.com/yschimke/compose-ai-tools/issues/4160)) ([54dfa91](https://github.com/yschimke/compose-ai-tools/commit/54dfa91898dac5a51f2d74e583f398c6ada26db9))
* **serve:** resolve UI consistency and state issues ([#4156](https://github.com/yschimke/compose-ai-tools/issues/4156)) ([3bb7bd0](https://github.com/yschimke/compose-ai-tools/commit/3bb7bd051491fff07b9e4618c7d86bf389f483e8))
* **serve:** stop a cold daemon permanently disabling a Remote Compose player ([#4158](https://github.com/yschimke/compose-ai-tools/issues/4158)) ([17169cf](https://github.com/yschimke/compose-ai-tools/commit/17169cf08a4a3182ff555000a45f88f354f84ee5))

## [1.14.1](https://github.com/yschimke/compose-ai-tools/compare/v1.14.0...v1.14.1) (2026-08-17)


### Bug Fixes

* **ci:** retry harness repository throttling ([#4131](https://github.com/yschimke/compose-ai-tools/issues/4131)) ([e6dd6e7](https://github.com/yschimke/compose-ai-tools/commit/e6dd6e7eb266c93a64fe59e885d9c15a9351ad4e))
* **ci:** stabilize preview edit e2e saves ([#4128](https://github.com/yschimke/compose-ai-tools/issues/4128)) ([2fc6f42](https://github.com/yschimke/compose-ai-tools/commit/2fc6f4221b7477637d4ca45f2a1288e6caca0e0b))
* **serve:** rotate optimizer lanes so a large catalog cannot be starved ([#4143](https://github.com/yschimke/compose-ai-tools/issues/4143)) ([0a020f7](https://github.com/yschimke/compose-ai-tools/commit/0a020f7a0c5474acd1ceba4d4214ed3152b0b9c7))

## [1.14.0](https://github.com/yschimke/compose-ai-tools/compare/v1.13.0...v1.14.0) (2026-08-17)


### Features

* **serve:** cap concurrent theme-optimizer passes, and let an admin pause them ([#4124](https://github.com/yschimke/compose-ai-tools/issues/4124)) ([5d6b0df](https://github.com/yschimke/compose-ai-tools/commit/5d6b0dfba6663e1ec8976fc83c5ccdf3bc9258ae))
* **serve:** drive the Motion lane's playback, with a transport under it ([#4126](https://github.com/yschimke/compose-ai-tools/issues/4126)) ([6cf8a0e](https://github.com/yschimke/compose-ai-tools/commit/6cf8a0e2d65a4bec6dedde09011cbc6c1f40b06d))
* **serve:** drop the header's duplicate home and repo links ([#4121](https://github.com/yschimke/compose-ai-tools/issues/4121)) ([d40ff91](https://github.com/yschimke/compose-ai-tools/commit/d40ff917f424fb24a3f0b6c765d3beea05885b49))
* **serve:** make the Motion capture picker a menu with a detail line ([#4123](https://github.com/yschimke/compose-ai-tools/issues/4123)) ([de7b61b](https://github.com/yschimke/compose-ai-tools/commit/de7b61b09245d1faeb1a0cccc02f92cde0d0da24))


### Bug Fixes

* **serve:** restore the per-preview issue report on the viewer ([#4125](https://github.com/yschimke/compose-ai-tools/issues/4125)) ([afae301](https://github.com/yschimke/compose-ai-tools/commit/afae301310a1647b9e6b494ca6e226a92abeba93))
* **vscode:** render a @Preview added to the file already on screen ([#4120](https://github.com/yschimke/compose-ai-tools/issues/4120)) ([839eca5](https://github.com/yschimke/compose-ai-tools/commit/839eca56f04d8771b0829aa11c85eaf2ebd87c3a))

## [1.13.0](https://github.com/yschimke/compose-ai-tools/compare/v1.12.0...v1.13.0) (2026-08-17)


### Features

* **serve:** answer 503 for a capture the branch is refusing ([#4116](https://github.com/yschimke/compose-ai-tools/issues/4116)) ([6c947ac](https://github.com/yschimke/compose-ai-tools/commit/6c947ac71fb1e20323d3a61291a10587e1bcb3d3))
* **serve:** report delivery-branch read counters on /status.json ([#4118](https://github.com/yschimke/compose-ai-tools/issues/4118)) ([b23711d](https://github.com/yschimke/compose-ai-tools/commit/b23711d6718f9a467eeb8def79df184137780c02))
* **serve:** tell a throttled branch read apart from a missing one ([#4113](https://github.com/yschimke/compose-ai-tools/issues/4113)) ([9edb671](https://github.com/yschimke/compose-ai-tools/commit/9edb6719d7dac1f04008078121da0e4cae1e782a))
* **splash:** capture the splash window in motion, not just the icon ([#4114](https://github.com/yschimke/compose-ai-tools/issues/4114)) ([03c51f2](https://github.com/yschimke/compose-ai-tools/commit/03c51f27cac42972359262089493f20ffbcbcc1e))


### Bug Fixes

* **ci:** refresh the design-artifacts driver pin to v1.12.0 ([#4106](https://github.com/yschimke/compose-ai-tools/issues/4106)) ([0568bcc](https://github.com/yschimke/compose-ai-tools/commit/0568bcc99fc5b895179b62d421eb69b11e9df151))
* **ci:** stop the export-driver pin needing a hand-written PR ([#4112](https://github.com/yschimke/compose-ai-tools/issues/4112)) ([25872ee](https://github.com/yschimke/compose-ai-tools/commit/25872ee42bcf523049428d2acf1fbf4a2b2d1e47))
* **design-artifacts:** union the tag index when folding a catalog section ([#4115](https://github.com/yschimke/compose-ai-tools/issues/4115)) ([3573e08](https://github.com/yschimke/compose-ai-tools/commit/3573e0804562818ffef53288339151b730de83b6))
* **serve:** keep the motion lease safe under cancellation and unknown ids ([#4111](https://github.com/yschimke/compose-ai-tools/issues/4111)) ([bdb3b56](https://github.com/yschimke/compose-ai-tools/commit/bdb3b56cd6fe1caf49bd3ea1fe0e0a31e6516abc))
* **serve:** make published motion captures reachable again ([#4110](https://github.com/yschimke/compose-ai-tools/issues/4110)) ([8714b36](https://github.com/yschimke/compose-ai-tools/commit/8714b369712e4454d16e2410f8ea1a08bdf128e8))

## [1.12.0](https://github.com/yschimke/compose-ai-tools/compare/v1.11.1...v1.12.0) (2026-08-17)


### Features

* **design-map:** project a variant's declared kit axis and value ([#4094](https://github.com/yschimke/compose-ai-tools/issues/4094)) ([db09322](https://github.com/yschimke/compose-ai-tools/commit/db09322e7b7409fe1eeebf059263b41d1e4c9fe9))
* **render:** add an `auto` mode to the rewritten-SlotTable opt-in ([#4099](https://github.com/yschimke/compose-ai-tools/issues/4099)) ([4baeea0](https://github.com/yschimke/compose-ai-tools/commit/4baeea00e15d92818b09b5e259ea735b488c1847))


### Bug Fixes

* **design-artifacts:** import bundleModulePath in the catalog generator ([#4103](https://github.com/yschimke/compose-ai-tools/issues/4103)) ([9ca91f7](https://github.com/yschimke/compose-ai-tools/commit/9ca91f765082c80bb46cb502a9df133fe915cfdb))
* **render:** degrade the composer opt-in only for a real version floor ([#4104](https://github.com/yschimke/compose-ai-tools/issues/4104)) ([6b9ae9e](https://github.com/yschimke/compose-ai-tools/commit/6b9ae9e3e65036966a475acab2ca562387e63651))
* **renderer:** share the pressed-ripple settle with focus GIFs ([#4100](https://github.com/yschimke/compose-ai-tools/issues/4100)) ([b365017](https://github.com/yschimke/compose-ai-tools/commit/b36501708b852ae614f844b2a123b5b57e1839c1))

## [1.11.1](https://github.com/yschimke/compose-ai-tools/compare/v1.11.0...v1.11.1) (2026-08-17)


### Bug Fixes

* **catalog:** stop the Wear pressed specimen depending on the shard layout ([#4095](https://github.com/yschimke/compose-ai-tools/issues/4095)) ([ba309d9](https://github.com/yschimke/compose-ai-tools/commit/ba309d9da71090aed2ba4de270c2f4dbd275f27f))
* **ci:** repair the three red workflows on main ([#4092](https://github.com/yschimke/compose-ai-tools/issues/4092)) ([02b540f](https://github.com/yschimke/compose-ai-tools/commit/02b540ffcdd7d908b673fa25ae2eac4eed4080de))
* **renderer:** settle the pressed ripple independently of sandbox age ([#4096](https://github.com/yschimke/compose-ai-tools/issues/4096)) ([f23e128](https://github.com/yschimke/compose-ai-tools/commit/f23e1287467804994f447f19910b32b3ddaf35c4))
* **serve:** enable the daemon's a11y extension before fetching the overlay ([#4090](https://github.com/yschimke/compose-ai-tools/issues/4090)) ([a2cf3e7](https://github.com/yschimke/compose-ai-tools/commit/a2cf3e7deacf1fd146fdb01f74c651f9c0567dd2))
* **serve:** open Catalog mode on the baked snapshot ([#4093](https://github.com/yschimke/compose-ai-tools/issues/4093)) ([d2ccc99](https://github.com/yschimke/compose-ai-tools/commit/d2ccc99204a6f99e9eb766f39ae6b2a23137695a))
* **serve:** stop scoring a render the imported spec cannot describe ([#4088](https://github.com/yschimke/compose-ai-tools/issues/4088)) ([e09ecc5](https://github.com/yschimke/compose-ai-tools/commit/e09ecc5bd65ce992f416ba3e6c17a074d0d5d912))
* **serve:** stop the render-server badge painting as a bar in Catalog mode ([#4091](https://github.com/yschimke/compose-ai-tools/issues/4091)) ([7532357](https://github.com/yschimke/compose-ai-tools/commit/7532357976dbf0805230b1485c706a6d22d4981b))

## [1.11.0](https://github.com/yschimke/compose-ai-tools/compare/v1.10.1...v1.11.0) (2026-08-16)


### Features

* **design-artifacts:** support live bundles across all modules ([#4080](https://github.com/yschimke/compose-ai-tools/issues/4080)) ([6200880](https://github.com/yschimke/compose-ai-tools/commit/62008800ae1c15be95b9a8f891e7261f431d2fdf))
* **serve:** remember Catalog / Dev in a cookie, not in every URL ([#4087](https://github.com/yschimke/compose-ai-tools/issues/4087)) ([3ecf53b](https://github.com/yschimke/compose-ai-tools/commit/3ecf53b2416a155a95bad407f009ac33bdcce68a))


### Bug Fixes

* **catalog:** pair a motion capture with its own theme ([#4082](https://github.com/yschimke/compose-ai-tools/issues/4082)) ([2f12fd6](https://github.com/yschimke/compose-ai-tools/commit/2f12fd64f9d3abf7d6d646445c911386cc56d14d))
* **ci:** pin live module bundle driver ([#4085](https://github.com/yschimke/compose-ai-tools/issues/4085)) ([09176c6](https://github.com/yschimke/compose-ai-tools/commit/09176c695185ffd9fd222825d555c68c7ce471e9))
* **ci:** refresh design artifact driver pin ([#4084](https://github.com/yschimke/compose-ai-tools/issues/4084)) ([7101f91](https://github.com/yschimke/compose-ai-tools/commit/7101f914448cad3b0439d20018b168e55492815f))
* **design-map:** project an @OverrideVariant cell that sits on a @CatalogVariant ([#4081](https://github.com/yschimke/compose-ai-tools/issues/4081)) ([b960825](https://github.com/yschimke/compose-ai-tools/commit/b9608259a51d835a90ff58ed77d0ea9f1c5ced82))

## [1.10.1](https://github.com/yschimke/compose-ai-tools/compare/v1.10.0...v1.10.1) (2026-08-16)


### Bug Fixes

* Address recent review feedback ([#4075](https://github.com/yschimke/compose-ai-tools/issues/4075)) ([61f7e2f](https://github.com/yschimke/compose-ai-tools/commit/61f7e2fd06ae61874e795aa1143e94ef220bc47a))
* **catalog:** publish the motion axis the render already produced ([#4074](https://github.com/yschimke/compose-ai-tools/issues/4074)) ([b2660a2](https://github.com/yschimke/compose-ai-tools/commit/b2660a25118b634ddb6a94ccb0e7979d65b157e8))
* **ci:** refresh design artifact driver pin ([#4079](https://github.com/yschimke/compose-ai-tools/issues/4079)) ([b712683](https://github.com/yschimke/compose-ai-tools/commit/b71268397c95d014873a672ad87c899fa6cf73af))
* Tighten component browser layout ([#4077](https://github.com/yschimke/compose-ai-tools/issues/4077)) ([407702f](https://github.com/yschimke/compose-ai-tools/commit/407702f26590c31efde4e563d2f43e4c5202041d))
* **vscode:** await daemon warmup for viewport updates ([#4076](https://github.com/yschimke/compose-ai-tools/issues/4076)) ([0404cca](https://github.com/yschimke/compose-ai-tools/commit/0404cca257ec4e13f427258d8df130d39b305b48))

## [1.10.0](https://github.com/yschimke/compose-ai-tools/compare/v1.9.0...v1.10.0) (2026-08-16)


### Features

* **serve:** report a bug in the preview server itself ([#4069](https://github.com/yschimke/compose-ai-tools/issues/4069)) ([a116a61](https://github.com/yschimke/compose-ai-tools/commit/a116a6138f73bd8c1381efca4351398cb3ac5f2a))
* **serve:** surface resolved typography details ([#4051](https://github.com/yschimke/compose-ai-tools/issues/4051)) ([e0568a9](https://github.com/yschimke/compose-ai-tools/commit/e0568a997ba11d1c73c3cdad27010de4cbbfe156))
* **serve:** surface typography across preview comparisons ([#4053](https://github.com/yschimke/compose-ai-tools/issues/4053)) ([71d754f](https://github.com/yschimke/compose-ai-tools/commit/71d754f10e4f92c15dc0f0ea4d9f26884ff38121))


### Bug Fixes

* repair component browser CI regressions ([#4071](https://github.com/yschimke/compose-ai-tools/issues/4071)) ([85c4346](https://github.com/yschimke/compose-ai-tools/commit/85c4346c7f52809d2d507f9b743c877989b1c258))
* **serve:** expose accessibility inspection on catalog previews ([#4070](https://github.com/yschimke/compose-ai-tools/issues/4070)) ([0ab4a9b](https://github.com/yschimke/compose-ai-tools/commit/0ab4a9b0177b48785c54d4155703d10a45d6de32))

## [1.9.0](https://github.com/yschimke/compose-ai-tools/compare/v1.8.0...v1.9.0) (2026-08-16)


### Features

* **a11y:** skip annotated preview helpers ([#3987](https://github.com/yschimke/compose-ai-tools/issues/3987)) ([5d32e5d](https://github.com/yschimke/compose-ai-tools/commit/5d32e5dc2a83c505e943714799e28c3bd8ee0cd1))
* **design-artifacts:** publish all preview modules ([#3986](https://github.com/yschimke/compose-ai-tools/issues/3986)) ([5670501](https://github.com/yschimke/compose-ai-tools/commit/5670501d3552c5287ddd679d92d3de667207bab9))
* **design-catalog-remote-m3:** add a ColorTheme sticker for the second theming path ([#3971](https://github.com/yschimke/compose-ai-tools/issues/3971)) ([f95bd55](https://github.com/yschimke/compose-ai-tools/commit/f95bd556ed699f953be8154a3dafbf79c9d93c8d))
* **glimmer:** add environment post-compositor ([#4003](https://github.com/yschimke/compose-ai-tools/issues/4003)) ([8c8c5d8](https://github.com/yschimke/compose-ai-tools/commit/8c8c5d8c6aa4ea4e85bb65a85870166f1488eb30))
* **playground:** add incremental editing lease ([#3991](https://github.com/yschimke/compose-ai-tools/issues/3991)) ([9fc7b30](https://github.com/yschimke/compose-ai-tools/commit/9fc7b301a40ecb8cb096f46d49395333a6004217))
* **serve:** drop the about box, move catalog details into the footer ([#3964](https://github.com/yschimke/compose-ai-tools/issues/3964)) ([2bd0526](https://github.com/yschimke/compose-ai-tools/commit/2bd0526ee5aa8fca1d8e54db3ee3c35900e6f9a3))
* **serve:** highlight preview source view ([#4049](https://github.com/yschimke/compose-ai-tools/issues/4049)) ([22d0667](https://github.com/yschimke/compose-ai-tools/commit/22d0667006562651280e4a3df25ec75e3c7dba88))
* **serve:** make exploded views easier to read ([#3965](https://github.com/yschimke/compose-ai-tools/issues/3965)) ([a475898](https://github.com/yschimke/compose-ai-tools/commit/a4758989a7ef758584747958ea9b06184069b9ac))
* **serve:** open Remote Compose previews on the embedded player ([#4012](https://github.com/yschimke/compose-ai-tools/issues/4012)) ([a48aa55](https://github.com/yschimke/compose-ai-tools/commit/a48aa55cbeae99145abc1a0fb7419c06c18d246e))
* **serve:** reuse the viewer's Theme dropdown and title row on the catalog ([#3967](https://github.com/yschimke/compose-ai-tools/issues/3967)) ([7b9c6af](https://github.com/yschimke/compose-ai-tools/commit/7b9c6afb75d10a5efe045039ae287269a52a149d))


### Bug Fixes

* **build:** restore JVM checks ([#4038](https://github.com/yschimke/compose-ai-tools/issues/4038)) ([b841929](https://github.com/yschimke/compose-ai-tools/commit/b8419297008ff4923ab6f3520caf1f0001c68143))
* **catalog:** isolate multi-module preview identities ([#4040](https://github.com/yschimke/compose-ai-tools/issues/4040)) ([c7f2758](https://github.com/yschimke/compose-ai-tools/commit/c7f2758689383558308ecc1edad1f24b46a9f0b4))
* **ci:** align AdaptiveJetStream with XR alpha17 ([#4044](https://github.com/yschimke/compose-ai-tools/issues/4044)) ([aa55b36](https://github.com/yschimke/compose-ai-tools/commit/aa55b363b1ca96fc5d8fe30830a920fc0f522f79))
* **ci:** refresh design artifact driver pin ([#4016](https://github.com/yschimke/compose-ai-tools/issues/4016)) ([59d0e75](https://github.com/yschimke/compose-ai-tools/commit/59d0e751861596d41a8ecba633a4e65552865e0f))
* **ci:** repair main build failures ([#4021](https://github.com/yschimke/compose-ai-tools/issues/4021)) ([8b4cbe8](https://github.com/yschimke/compose-ai-tools/commit/8b4cbe87d9362373f2c9f3398d850f341f5dc3f0))
* **ci:** resolve code scanning alerts ([#4002](https://github.com/yschimke/compose-ai-tools/issues/4002)) ([81727e9](https://github.com/yschimke/compose-ai-tools/commit/81727e959c63ff46ba6e598760771d9905386d9a))
* **ci:** restore Wear pressed-state fixture ([#4046](https://github.com/yschimke/compose-ai-tools/issues/4046)) ([257735a](https://github.com/yschimke/compose-ai-tools/commit/257735ac487cd340dbae332d45bc7cc3042c2abb))
* **ci:** run Confetti smoke on Java 21 ([#4047](https://github.com/yschimke/compose-ai-tools/issues/4047)) ([bfc18e1](https://github.com/yschimke/compose-ai-tools/commit/bfc18e1d42a374b7204cdeb97ab052f008e406ba))
* **cli:** make URL state assertion resilient ([#4043](https://github.com/yschimke/compose-ai-tools/issues/4043)) ([3048b8b](https://github.com/yschimke/compose-ai-tools/commit/3048b8bc7fda9a0ecd43156cd0540798fa7ca1c9))
* **deps:** update dependency androidx.tracing:tracing to v2 ([#3997](https://github.com/yschimke/compose-ai-tools/issues/3997)) ([6cb3b3f](https://github.com/yschimke/compose-ai-tools/commit/6cb3b3f669de421b8b4e9140f38fe862fadd163e))
* **deps:** update dependency io.github.classgraph:classgraph to v4.8.189 ([#3996](https://github.com/yschimke/compose-ai-tools/issues/3996)) ([bd8a78d](https://github.com/yschimke/compose-ai-tools/commit/bd8a78d3b5200c09eefe21237d0b173ff125a9e4))
* **deps:** update gradle minor/patch ([#4018](https://github.com/yschimke/compose-ai-tools/issues/4018)) ([b7f76fd](https://github.com/yschimke/compose-ai-tools/commit/b7f76fdf67f1033c1279af351c89ba0892872a71))
* **deps:** update Wear Compose to 1.7.0-beta01 ([#4031](https://github.com/yschimke/compose-ai-tools/issues/4031)) ([5c767e0](https://github.com/yschimke/compose-ai-tools/commit/5c767e0770b90c9958f9c60d48f55bfae3ae2ab7))
* **glimmer:** address environment render feedback ([#4022](https://github.com/yschimke/compose-ai-tools/issues/4022)) ([49eedc1](https://github.com/yschimke/compose-ai-tools/commit/49eedc1a350f216fe9badb9fa3d703b972af9d72))
* **playground:** harden editing lease state ([#4014](https://github.com/yschimke/compose-ai-tools/issues/4014)) ([68a04b5](https://github.com/yschimke/compose-ai-tools/commit/68a04b5615689113386677996be4f061bac54e84))
* **playground:** ignore comments in empty wrappers ([#4042](https://github.com/yschimke/compose-ai-tools/issues/4042)) ([0c044aa](https://github.com/yschimke/compose-ai-tools/commit/0c044aaeb118b99f2fc32e8231ba18969355170a))
* **playground:** keep diagnostics with edited buffers ([#4034](https://github.com/yschimke/compose-ai-tools/issues/4034)) ([bac865d](https://github.com/yschimke/compose-ai-tools/commit/bac865d239c1e6d60efe32e188d36c3103669624))
* **playground:** make Material 3 themes follow night mode ([#3988](https://github.com/yschimke/compose-ai-tools/issues/3988)) ([0d0a05f](https://github.com/yschimke/compose-ai-tools/commit/0d0a05f6cf7659cb407272485070b4304908b7b1))
* **playground:** preserve rejected lease state ([#4026](https://github.com/yschimke/compose-ai-tools/issues/4026)) ([70e947a](https://github.com/yschimke/compose-ai-tools/commit/70e947a7a80fd71b2307b6d9e68b4207ef5b41c8))
* **playground:** qualify expanded theme wrappers ([#4035](https://github.com/yschimke/compose-ai-tools/issues/4035)) ([b74b6d4](https://github.com/yschimke/compose-ai-tools/commit/b74b6d4582a7fbc4c7ded3d094583f19a7066ecf))
* **playground:** release idle editing leases ([#3998](https://github.com/yschimke/compose-ai-tools/issues/3998)) ([0b7bcc3](https://github.com/yschimke/compose-ai-tools/commit/0b7bcc32b16416f4da2ec4841c66f3641152d543))
* **playground:** retain last editing revision ([#4019](https://github.com/yschimke/compose-ai-tools/issues/4019)) ([b902cc4](https://github.com/yschimke/compose-ai-tools/commit/b902cc4f87576d08c5aae5880c807233663df03e))
* **playground:** show compile errors inline ([#3980](https://github.com/yschimke/compose-ai-tools/issues/3980)) ([91538eb](https://github.com/yschimke/compose-ai-tools/commit/91538eb7280f506ba096b2c62615c51a820b6ce9))
* **preview-annotations:** expose design-kit variant mappings ([#4005](https://github.com/yschimke/compose-ai-tools/issues/4005)) ([20389c4](https://github.com/yschimke/compose-ai-tools/commit/20389c475dd46441a1cdcd6ce6bb6216bb43edf1)), closes [#3899](https://github.com/yschimke/compose-ai-tools/issues/3899)
* **preview:** carry and capture motion surfaces ([#4023](https://github.com/yschimke/compose-ai-tools/issues/4023)) ([bbaeac9](https://github.com/yschimke/compose-ai-tools/commit/bbaeac9257909a7958b59d4cb29c6e1ad9bb93f3))
* **rc-embedded-player:** clip inside layout modifiers, not outside them ([#4008](https://github.com/yschimke/compose-ai-tools/issues/4008)) ([e00d85d](https://github.com/yschimke/compose-ai-tools/commit/e00d85d28738cff5b3f806d646e7fa805d38fddd))
* **rc-embedded-player:** evaluate paint-channel ops so dynamic colours resolve ([#3977](https://github.com/yschimke/compose-ai-tools/issues/3977)) ([80c6111](https://github.com/yschimke/compose-ai-tools/commit/80c61119357ce6660bc864d285c5925b999e23c9))
* **rc-embedded-player:** isolate bitmap decode failures ([#4000](https://github.com/yschimke/compose-ai-tools/issues/4000)) ([7790706](https://github.com/yschimke/compose-ai-tools/commit/7790706bc10f2c1d640fc20e59bf496dc4693460)), closes [#3993](https://github.com/yschimke/compose-ai-tools/issues/3993)
* **rc-embedded-player:** let the graph read measured component sizes ([#3995](https://github.com/yschimke/compose-ai-tools/issues/3995)) ([8f76c84](https://github.com/yschimke/compose-ai-tools/commit/8f76c84ac70ae64959d95b56a50e9e01921d053c))
* **rc-embedded-player:** skip nested bitmap setup ([#4020](https://github.com/yschimke/compose-ai-tools/issues/4020)) ([0f0a0c5](https://github.com/yschimke/compose-ai-tools/commit/0f0a0c5f893c0292205834f838bf37b99b4ab7dc))
* **rc-harness:** validate manifest-complete A/B runs ([#4036](https://github.com/yschimke/compose-ai-tools/issues/4036)) ([d075e9c](https://github.com/yschimke/compose-ai-tools/commit/d075e9c931b63a06e2d89a995f847d85ca4bd190))
* **rc-player:** honor default renderer and theme ([#4028](https://github.com/yschimke/compose-ai-tools/issues/4028)) ([8c7fa44](https://github.com/yschimke/compose-ai-tools/commit/8c7fa44221fef0990dad141e2fcbf334b845a1b8))
* **rc-player:** make dynamic color diagnostics reproducible ([#4037](https://github.com/yschimke/compose-ai-tools/issues/4037)) ([8ee66e0](https://github.com/yschimke/compose-ai-tools/commit/8ee66e085f217c0a8672613616f80af97a68ebec))
* **rc-player:** preserve JVM text correctness ([#4039](https://github.com/yschimke/compose-ai-tools/issues/4039)) ([a131d6d](https://github.com/yschimke/compose-ai-tools/commit/a131d6d5f94e6687cb5620a784f3383c31be22df))
* **rc-player:** resolve ColorTheme indices and modes in every player ([#3962](https://github.com/yschimke/compose-ai-tools/issues/3962)) ([8890d61](https://github.com/yschimke/compose-ai-tools/commit/8890d61f267285b45554914a0cea2420278b7e0c))
* **rc-player:** track diagnostic task output ([#4045](https://github.com/yschimke/compose-ai-tools/issues/4045)) ([ec9f727](https://github.com/yschimke/compose-ai-tools/commit/ec9f727a6373aaebc19805295a52748f5c90d845))
* **release:** keep action refs on release tag ([#4027](https://github.com/yschimke/compose-ai-tools/issues/4027)) ([31cc7be](https://github.com/yschimke/compose-ai-tools/commit/31cc7bef96adcf7df3953c321ef762f707ec556b))
* **renderer:** press Wear buttons through focused key input ([#4011](https://github.com/yschimke/compose-ai-tools/issues/4011)) ([12b5f99](https://github.com/yschimke/compose-ai-tools/commit/12b5f99410f5a7b824d4179b961749838e4364ad))
* **samples:** adopt Material 3 alpha26 ripple API ([#4033](https://github.com/yschimke/compose-ai-tools/issues/4033)) ([ebb4cd8](https://github.com/yschimke/compose-ai-tools/commit/ebb4cd8224bd1877c928a532ebbf595343310182))
* **serve:** compare the typography family the table actually shows ([#3981](https://github.com/yschimke/compose-ai-tools/issues/3981)) ([4bcdc37](https://github.com/yschimke/compose-ai-tools/commit/4bcdc37d6f76397b42a279e056fd7f0507041369))
* **serve:** filter unavailable historic preview revisions ([#3984](https://github.com/yschimke/compose-ai-tools/issues/3984)) ([b5358bd](https://github.com/yschimke/compose-ai-tools/commit/b5358bd590778108b88d3d95b9d54298f19e7440))
* **serve:** keep disabled themes at spec baseline ([#4013](https://github.com/yschimke/compose-ai-tools/issues/4013)) ([048ffb1](https://github.com/yschimke/compose-ai-tools/commit/048ffb1826b31cffea82123892c893f925c28740))
* **serve:** point 'compare to Figma' at the reference comparison ([#3968](https://github.com/yschimke/compose-ai-tools/issues/3968)) ([964fade](https://github.com/yschimke/compose-ai-tools/commit/964faded786d763009bfe6e8b59b154d409b53f2))
* **serve:** preserve Remote Compose defaults ([#4041](https://github.com/yschimke/compose-ai-tools/issues/4041)) ([061e21e](https://github.com/yschimke/compose-ai-tools/commit/061e21e108ff99a5df76c962579a92c8d48a2f13))
* **serve:** publish themed spec baseline early ([#4001](https://github.com/yschimke/compose-ai-tools/issues/4001)) ([63dd154](https://github.com/yschimke/compose-ai-tools/commit/63dd154e6f1ad728066e02a2d843b2829d5e363a))
* **serve:** read a fractional translate from a Figma SVG export ([#3979](https://github.com/yschimke/compose-ai-tools/issues/3979)) ([0756218](https://github.com/yschimke/compose-ai-tools/commit/07562186c3126f24061ec3377fa82015dab09bc2))
* **serve:** reset reference compare on reconnect ([#4032](https://github.com/yschimke/compose-ai-tools/issues/4032)) ([42a3514](https://github.com/yschimke/compose-ai-tools/commit/42a3514a1116a0e0771d9b44d3d46bd7ebf5959f))
* **serve:** tie spec verdict to visible baseline ([#4029](https://github.com/yschimke/compose-ai-tools/issues/4029)) ([2b191e8](https://github.com/yschimke/compose-ai-tools/commit/2b191e8be2254750abe781f174f8147aec68bbf4))
* **vscode:** reconcile manifests before daemon startup ([#4050](https://github.com/yschimke/compose-ai-tools/issues/4050)) ([d821f1f](https://github.com/yschimke/compose-ai-tools/commit/d821f1fee20cd8ea59444a590eb6cae993a9cf3b))

## [1.8.0](https://github.com/yschimke/compose-ai-tools/compare/v1.7.0...v1.8.0) (2026-08-15)


### Features

* **design-artifacts:** declare interaction variants, and gate --strict before writing ([#3901](https://github.com/yschimke/compose-ai-tools/issues/3901)) ([855bcc1](https://github.com/yschimke/compose-ai-tools/commit/855bcc1280211001391246b0e9825f4fc32b4b9e))
* **design-artifacts:** publish motion captures onto the delivery branch ([#3917](https://github.com/yschimke/compose-ai-tools/issues/3917)) ([b38de4e](https://github.com/yschimke/compose-ai-tools/commit/b38de4ece8a3169c25133c3a886bc7770ad85fc5))
* **design-map:** publish the projection as an npm package ([#3918](https://github.com/yschimke/compose-ai-tools/issues/3918)) ([8330994](https://github.com/yschimke/compose-ai-tools/commit/833099499e679dd2edb5a52cb7e3a11b536ae2eb))
* **rc-player:** read a document's override surface from its own operations ([#3947](https://github.com/yschimke/compose-ai-tools/issues/3947)) ([e405cd2](https://github.com/yschimke/compose-ai-tools/commit/e405cd2c311ebc7b1b394b7018af23de22a457cf))
* **release:** comment deploy and Maven milestones on the release PR ([#3903](https://github.com/yschimke/compose-ai-tools/issues/3903)) ([43d1656](https://github.com/yschimke/compose-ai-tools/commit/43d1656d2fbf81112fdbbef86f9be97a4ee369aa))
* **serve:** add demand-activated catalog RSS feeds ([#3933](https://github.com/yschimke/compose-ai-tools/issues/3933)) ([07903a7](https://github.com/yschimke/compose-ai-tools/commit/07903a7fda7453196a0deb321453356bf9c62da7))
* **serve:** carry published motion captures through the store, host and route ([#3921](https://github.com/yschimke/compose-ai-tools/issues/3921)) ([7625eae](https://github.com/yschimke/compose-ai-tools/commit/7625eae0c31bba76b3bb23005d665f002352b329))
* **serve:** combine the status count into the Status link, and make render history a menu ([#3924](https://github.com/yschimke/compose-ai-tools/issues/3924)) ([b857c5c](https://github.com/yschimke/compose-ai-tools/commit/b857c5c12f6b7b293d69b683270a813c9856cf91))
* **serve:** Components and Pages are two searchable sidebar panes ([#3926](https://github.com/yschimke/compose-ai-tools/issues/3926)) ([dac63d1](https://github.com/yschimke/compose-ai-tools/commit/dac63d1356c01fee78a46128e552e0ee550bc0c8))
* **serve:** offer a preview's recorded interaction as a selectable Motion lane ([#3928](https://github.com/yschimke/compose-ai-tools/issues/3928)) ([581cbbe](https://github.com/yschimke/compose-ai-tools/commit/581cbbe5a142fdbda49b8dea71b0a395d8ede553))
* **serve:** sign in on a top-level site host via a parent cookie domain ([#3920](https://github.com/yschimke/compose-ai-tools/issues/3920)) ([7046d98](https://github.com/yschimke/compose-ai-tools/commit/7046d987d4d04b94880fe7f8735f5bb63c2deef6))
* **serve:** the catalog's chrome is one toolbar row on a phone ([#3906](https://github.com/yschimke/compose-ai-tools/issues/3906)) ([298e821](https://github.com/yschimke/compose-ai-tools/commit/298e821fae58552137d219230471fbad4147d9e1))
* **serve:** the design-spec chip states the match, and opens the diff ([#3910](https://github.com/yschimke/compose-ai-tools/issues/3910)) ([633a2b6](https://github.com/yschimke/compose-ai-tools/commit/633a2b606203c84eeaca4e9ae6e8c994f1a352fa))
* **serve:** the Pages pane is a tree of each page's major sections ([#3927](https://github.com/yschimke/compose-ai-tools/issues/3927)) ([5432af6](https://github.com/yschimke/compose-ai-tools/commit/5432af66e67878499fbdaaba32b2a5fdc35bcf6c))
* **serve:** zoom and drill into a design page's sheet ([#3904](https://github.com/yschimke/compose-ai-tools/issues/3904)) ([61599de](https://github.com/yschimke/compose-ai-tools/commit/61599de6ebaa0ac6420c335aab3ea9e98b142291))


### Bug Fixes

* address missed review feedback ([#3954](https://github.com/yschimke/compose-ai-tools/issues/3954)) ([fdd01dd](https://github.com/yschimke/compose-ai-tools/commit/fdd01dd21dcf4246f034058a14f00cdc1c6b7122))
* **ci:** compare shared CMP/Wasm render failures ([#3953](https://github.com/yschimke/compose-ai-tools/issues/3953)) ([88d49e7](https://github.com/yschimke/compose-ai-tools/commit/88d49e7e7bc06ed9fd6055ad231b320994182e72))
* **cli:** address keyboard navigation review feedback ([#3942](https://github.com/yschimke/compose-ai-tools/issues/3942)) ([3ab9c80](https://github.com/yschimke/compose-ai-tools/commit/3ab9c80d2f9f6236706cec0f7b4b7fb911f9f665))
* **design-artifacts:** stamp @OverrideVariant stickers with their renderer density ([#3908](https://github.com/yschimke/compose-ai-tools/issues/3908)) ([1b2b48e](https://github.com/yschimke/compose-ai-tools/commit/1b2b48ed2474e2cdb5c7a1070fdd9d806bdf3353))
* **design-map:** drop the leading ./ from the bin path ([#3925](https://github.com/yschimke/compose-ai-tools/issues/3925)) ([4e75fad](https://github.com/yschimke/compose-ai-tools/commit/4e75fadcb58cf2265f65cc25f2e3d6747cbf1293))
* **preview:** wrap motion captures to their content, not the device sandbox ([#3912](https://github.com/yschimke/compose-ai-tools/issues/3912)) ([8322d55](https://github.com/yschimke/compose-ai-tools/commit/8322d55d37db2bd03156314fffcd98e087b01160))
* **rc-player:** render tinted icons ([#3937](https://github.com/yschimke/compose-ai-tools/issues/3937)) ([a875c0e](https://github.com/yschimke/compose-ai-tools/commit/a875c0e557eb1b01d2363d9182ab2b63b2eade35))
* **rc-player:** resolve embedded theme colors ([#3952](https://github.com/yschimke/compose-ai-tools/issues/3952)) ([78c8088](https://github.com/yschimke/compose-ai-tools/commit/78c808836871b4b072923fe1f3e47cf04cb63f16))
* **remote-m3:** address post-merge preview failures ([#3944](https://github.com/yschimke/compose-ai-tools/issues/3944)) ([96d9ae3](https://github.com/yschimke/compose-ai-tools/commit/96d9ae3787e3a7afcb09f95917c27d23ac88a6c0))
* **remote-m3:** address preview review feedback ([#3939](https://github.com/yschimke/compose-ai-tools/issues/3939)) ([688801d](https://github.com/yschimke/compose-ai-tools/commit/688801d9775d6e4e7f000878fa74777b281144df))
* **renderer:** preserve capture timing while settling ([#3945](https://github.com/yschimke/compose-ai-tools/issues/3945)) ([a2c9e43](https://github.com/yschimke/compose-ai-tools/commit/a2c9e43085906f02979199c83881090cc23a9bb4))
* **renderer:** settle still-frame captures adaptively ([#3938](https://github.com/yschimke/compose-ai-tools/issues/3938)) ([8000ca2](https://github.com/yschimke/compose-ai-tools/commit/8000ca208835c8a8269e8eda60692e6bb411487f))
* **serve:** a design page's headers are furniture, not missing components ([#3919](https://github.com/yschimke/compose-ai-tools/issues/3919)) ([4a0ac92](https://github.com/yschimke/compose-ai-tools/commit/4a0ac9267cf49756b662504465e4626883d8430c))
* **serve:** fit a design page's renders to the component, not the canvas ([#3900](https://github.com/yschimke/compose-ai-tools/issues/3900)) ([2f114aa](https://github.com/yschimke/compose-ai-tools/commit/2f114aaa62609c46e69556bd7106ae5d48b57edc))
* **serve:** harden catalog change feeds ([#3941](https://github.com/yschimke/compose-ai-tools/issues/3941)) ([cb9e1a0](https://github.com/yschimke/compose-ai-tools/commit/cb9e1a050e0b611aaaf0c22777f85205a7bd0102))
* **serve:** land section links on an anchor that exists, and keep Enter navigating ([#3930](https://github.com/yschimke/compose-ai-tools/issues/3930)) ([7c24948](https://github.com/yschimke/compose-ai-tools/commit/7c249483f56ef906ef939776cba0ee0045f797ad))
* **serve:** move the catalog's tally below the grid, and four review fixes ([#3907](https://github.com/yschimke/compose-ai-tools/issues/3907)) ([fc28cb8](https://github.com/yschimke/compose-ai-tools/commit/fc28cb8e0ad16cb795286331e46353e8b3b765e3))
* **serve:** repair main, and close the review findings on the chip verdict ([#3915](https://github.com/yschimke/compose-ai-tools/issues/3915)) ([60b34b2](https://github.com/yschimke/compose-ai-tools/commit/60b34b27677c979a886a094f979624324dc6d612))
* **serve:** revalidate published captures instead of promising them immutable ([#3932](https://github.com/yschimke/compose-ai-tools/issues/3932)) ([2c1b401](https://github.com/yschimke/compose-ai-tools/commit/2c1b4016466e0c16c46f0289b637c03ef14f56ba))

## [1.7.0](https://github.com/yschimke/compose-ai-tools/compare/v1.6.0...v1.7.0) (2026-08-15)


### Features

* **design-artifacts:** emit design-map.json from the catalog annotations ([#3894](https://github.com/yschimke/compose-ai-tools/issues/3894)) ([811be0b](https://github.com/yschimke/compose-ai-tools/commit/811be0b16ec70d02c713876369566c1c157878ff))
* **preview:** capture a preview's interaction as a 60fps motion artifact ([#3897](https://github.com/yschimke/compose-ai-tools/issues/3897)) ([f19e499](https://github.com/yschimke/compose-ai-tools/commit/f19e499dfe143f7d0ff8d2f1158aa2af029e0b63))
* **serve:** a phone gets the bar, the title, and the page ([#3898](https://github.com/yschimke/compose-ai-tools/issues/3898)) ([97130be](https://github.com/yschimke/compose-ai-tools/commit/97130be5909dd6da301289132262797e4264f67a))
* **serve:** add parity locator reporting ([#3887](https://github.com/yschimke/compose-ai-tools/issues/3887)) ([3bd6ecd](https://github.com/yschimke/compose-ai-tools/commit/3bd6ecd62d05421ed9b10e685cb192023053876b))


### Bug Fixes

* **design-artifacts:** exempt declared no-sticker previews from the shard render check ([#3888](https://github.com/yschimke/compose-ai-tools/issues/3888)) ([9391cbf](https://github.com/yschimke/compose-ai-tools/commit/9391cbfedf4a2ccbc6dd423bff79712ba2656a1b))
* **design-artifacts:** fail a sharded render that lost previews ([#3885](https://github.com/yschimke/compose-ai-tools/issues/3885)) ([4485b19](https://github.com/yschimke/compose-ai-tools/commit/4485b19dc7bf8618827e3b9fab0582aa6bfd0d02))
* **serve:** give a phone screen back to the previews ([#3895](https://github.com/yschimke/compose-ai-tools/issues/3895)) ([b94413d](https://github.com/yschimke/compose-ai-tools/commit/b94413df3a2e901b718ced2f1c3e31d2036ecee9))
* **serve:** scope unknown-kind tolerance to the kind field ([#3891](https://github.com/yschimke/compose-ai-tools/issues/3891)) ([bfff6ee](https://github.com/yschimke/compose-ai-tools/commit/bfff6ee9e989e682b21351b8d2261ec09154dd32))
* **serve:** tolerate a usage rule kind this build does not know ([#3890](https://github.com/yschimke/compose-ai-tools/issues/3890)) ([ca45e8d](https://github.com/yschimke/compose-ai-tools/commit/ca45e8df4e3dbc9fac71b9dbb2a40f101a3619a7))

## [1.6.0](https://github.com/yschimke/compose-ai-tools/compare/v1.5.0...v1.6.0) (2026-08-15)


### Features

* **catalog:** add interactive shape morph viewer ([#3871](https://github.com/yschimke/compose-ai-tools/issues/3871)) ([b6c6248](https://github.com/yschimke/compose-ai-tools/commit/b6c6248cb5dbe1c51b9938cd316dc2f569044b19))
* **parity:** publish a tag index with the catalog, and read it back ([#3860](https://github.com/yschimke/compose-ai-tools/issues/3860)) ([c826a24](https://github.com/yschimke/compose-ai-tools/commit/c826a246a1699fdb98bc334857501550a3454678))
* **previews:** support addressable interaction variants ([#3877](https://github.com/yschimke/compose-ai-tools/issues/3877)) ([ef5d1ba](https://github.com/yschimke/compose-ai-tools/commit/ef5d1baa7ca66f776d53e3e82f4aa25bb1c7e71a))
* **serve:** add the DESTRUCTURE rule kind ([#3869](https://github.com/yschimke/compose-ai-tools/issues/3869)) ([5a4ca8d](https://github.com/yschimke/compose-ai-tools/commit/5a4ca8d492bc9f366483d7e6412885d99121b95e))
* **serve:** give the usage cleaner a real parse, behind the isolated loader ([#3861](https://github.com/yschimke/compose-ai-tools/issues/3861)) ([9a874b1](https://github.com/yschimke/compose-ai-tools/commit/9a874b1d91e62ac3543e0dfa06d9689344f71866))


### Bug Fixes

* **cli:** warn about unknown command flags ([#3867](https://github.com/yschimke/compose-ai-tools/issues/3867)) ([86d1120](https://github.com/yschimke/compose-ai-tools/commit/86d1120b0e0b47d451c2ad06be4c68ae40332361))
* **deps:** update gradle minor/patch ([#3859](https://github.com/yschimke/compose-ai-tools/issues/3859)) ([872f190](https://github.com/yschimke/compose-ai-tools/commit/872f1905e8abab236a82b4e1f7bd644826cf479f))
* **format:** reformat for ktfmt 0.27 ([#3881](https://github.com/yschimke/compose-ai-tools/issues/3881)) ([ec4681d](https://github.com/yschimke/compose-ai-tools/commit/ec4681d31646582a97131dc1c8e73d63a27ae37b))
* **parity:** wire the tag index to the host, require its declared space, and cover unbridged images ([#3864](https://github.com/yschimke/compose-ai-tools/issues/3864)) ([e672a0b](https://github.com/yschimke/compose-ai-tools/commit/e672a0b4211c7bfde1e3d199a88f951259c87645))
* **renderer:** open private @Preview methods on every desktop path ([#3880](https://github.com/yschimke/compose-ai-tools/issues/3880)) ([99a04b6](https://github.com/yschimke/compose-ai-tools/commit/99a04b6872e307dbe5e8d156797e26feac665e06))
* **serve:** focus page gaps on components ([#3876](https://github.com/yschimke/compose-ai-tools/issues/3876)) ([eb2f4db](https://github.com/yschimke/compose-ai-tools/commit/eb2f4db31d6304177c03eef11f107f9c49ee8b35))
* **serve:** honour addImports on every usage rule kind, not just DESTRUCTURE ([#3874](https://github.com/yschimke/compose-ai-tools/issues/3874)) ([ba7a4e4](https://github.com/yschimke/compose-ai-tools/commit/ba7a4e493aef61accc3b85a9bc7a7a091b56f54b))
* **serve:** keep receivers the substitution rules do not own ([#3865](https://github.com/yschimke/compose-ai-tools/issues/3865)) ([3121ddb](https://github.com/yschimke/compose-ai-tools/commit/3121ddb8174d091f5a318628bbfe4812c62f306e))
* stabilize shared element debug previews ([#3868](https://github.com/yschimke/compose-ai-tools/issues/3868)) ([d1761ee](https://github.com/yschimke/compose-ai-tools/commit/d1761eeb82732b17f4a0063bda007565c2b80521))
* **vscode:** refresh discovery after preview additions ([#3862](https://github.com/yschimke/compose-ai-tools/issues/3862)) ([9798c9e](https://github.com/yschimke/compose-ai-tools/commit/9798c9ebc13b155be3b6d86f490415a3f4b4c962))

## [1.5.0](https://github.com/yschimke/compose-ai-tools/compare/v1.4.0...v1.5.0) (2026-08-14)


### Features

* **render:** opt renders into the rewritten Compose SlotTable ([#3840](https://github.com/yschimke/compose-ai-tools/issues/3840)) ([02881ce](https://github.com/yschimke/compose-ai-tools/commit/02881cedd3bb001d4fb882077e50092d339a57a9))
* **render:** render this repo's own catalogs with the rewritten SlotTable ([#3845](https://github.com/yschimke/compose-ai-tools/issues/3845)) ([aed817b](https://github.com/yschimke/compose-ai-tools/commit/aed817b2979e69f235d4314e887f2d8ba37f3c49))


### Bug Fixes

* **discovery:** case-fold the render stem tie test ([#3843](https://github.com/yschimke/compose-ai-tools/issues/3843)) ([9c2cac2](https://github.com/yschimke/compose-ai-tools/commit/9c2cac200714d5a7a92510fe52bfa57833ebcb8f))
* **discovery:** guarantee render output paths are unique manifest-wide ([#3847](https://github.com/yschimke/compose-ai-tools/issues/3847)) ([01609fc](https://github.com/yschimke/compose-ai-tools/commit/01609fc49c4cabc9d6ab8c11acd5db083b0bc8b3))
* **harness:** make the serve page captures deterministic ([#3848](https://github.com/yschimke/compose-ai-tools/issues/3848)) ([adc2e9a](https://github.com/yschimke/compose-ai-tools/commit/adc2e9a587443ece74bdc85a823d587f94a9b070))
* **samples:** restore the Remote Compose doc-capture guard, unstale an xr-glimmer comment ([#3846](https://github.com/yschimke/compose-ai-tools/issues/3846)) ([979d472](https://github.com/yschimke/compose-ai-tools/commit/979d4722b3937795c31e3b2bd3d56ec65363af46))
* **serve:** capture session snapshots as part of the registry's transitions ([#3842](https://github.com/yschimke/compose-ai-tools/issues/3842)) ([a8200ed](https://github.com/yschimke/compose-ai-tools/commit/a8200edb46d600613836031800668015af321748))
* **serve:** compare corpus paths with invariant separators ([#3855](https://github.com/yschimke/compose-ai-tools/issues/3855)) ([5e93198](https://github.com/yschimke/compose-ai-tools/commit/5e93198e23a743d8db3519deaa0961d8cc798ca8))
* **serve:** open the query when pinning a token-free link, and make revisions a menu ([#3858](https://github.com/yschimke/compose-ai-tools/issues/3858)) ([b31c1e4](https://github.com/yschimke/compose-ai-tools/commit/b31c1e45ab8dc194d8b1ada79242f84c0d7cb8c6))
* **serve:** rewrite fully qualified knob calls, and make the corpus fail loudly ([#3851](https://github.com/yschimke/compose-ai-tools/issues/3851)) ([822dfcd](https://github.com/yschimke/compose-ai-tools/commit/822dfcd2219769bdaec732d496dd00ff7cd1a09b))
* **serve:** unqualify only declared scaffold packages, not package-shaped receivers ([#3853](https://github.com/yschimke/compose-ai-tools/issues/3853)) ([520b613](https://github.com/yschimke/compose-ai-tools/commit/520b61323bbd08bcecc6b66f5f1b413820ddc972))

## [1.4.0](https://github.com/yschimke/compose-ai-tools/compare/v1.3.0...v1.4.0) (2026-08-14)


### Features

* **cli:** select @PreviewParameter rows on show, list and render ([#3825](https://github.com/yschimke/compose-ai-tools/issues/3825)) ([6131db9](https://github.com/yschimke/compose-ai-tools/commit/6131db95448ac3e78d98edc389389e92a43678e5))
* **serve:** add a Source lane to the viewer ([#3827](https://github.com/yschimke/compose-ai-tools/issues/3827)) ([eeb2953](https://github.com/yschimke/compose-ai-tools/commit/eeb2953ca3c04ca304d3cc415ccd236d09cf1c11))
* **serve:** point to describe, click to go, and only call a real gap a gap ([#3828](https://github.com/yschimke/compose-ai-tools/issues/3828)) ([399a355](https://github.com/yschimke/compose-ai-tools/commit/399a355d2fe2a74e66d74bb64c810aa488f2c5fd))
* **serve:** project a tag index off the scored render, and let the theme layer be seen ([#3830](https://github.com/yschimke/compose-ai-tools/issues/3830)) ([74e7678](https://github.com/yschimke/compose-ai-tools/commit/74e7678bd5c058b96572da4b371c15a3321b7c31))
* **serve:** score a design page's drift per node, and open the full diff from it ([#3818](https://github.com/yschimke/compose-ai-tools/issues/3818)) ([37c7452](https://github.com/yschimke/compose-ai-tools/commit/37c74520cb7133fb22838a2fd184af264a4a3c65))
* **serve:** seed the playground with usage code, not sticker source ([#3816](https://github.com/yschimke/compose-ai-tools/issues/3816)) ([222369f](https://github.com/yschimke/compose-ai-tools/commit/222369fe1488746d79648588c72a4d1cbee34bc8))


### Bug Fixes

* **design-artifacts:** republish a page node's type, so containers are exact ([#3831](https://github.com/yschimke/compose-ai-tools/issues/3831)) ([634bfbd](https://github.com/yschimke/compose-ai-tools/commit/634bfbd9f310bc82bc81ce59d11c9c0471457455))
* **discovery:** make render filenames collision-free and stable ([#3839](https://github.com/yschimke/compose-ai-tools/issues/3839)) ([c97d558](https://github.com/yschimke/compose-ai-tools/commit/c97d558951d4609b193aa0cf188ca058ce920347))
* **pages:** read the container flag the import states, not one inferred from depth ([#3834](https://github.com/yschimke/compose-ai-tools/issues/3834)) ([b3cdcf9](https://github.com/yschimke/compose-ai-tools/commit/b3cdcf985307385122018020f1d9215d2ec39faf))
* **renderer:** scope fan-out companions to their own output's extension ([#3829](https://github.com/yschimke/compose-ai-tools/issues/3829)) ([3ca8fa1](https://github.com/yschimke/compose-ai-tools/commit/3ca8fa12ea5aede89f20dd75e2a5f36ce8e02d04))
* **renderer:** sweep .error.json companions with stale fan-out rows ([#3822](https://github.com/yschimke/compose-ai-tools/issues/3822)) ([3dcc3a8](https://github.com/yschimke/compose-ai-tools/commit/3dcc3a8093470aaa96f40f1b0e5f6407209dd112))
* **serve:** evict catalog snapshots on retirement, and close the suspend race ([#3841](https://github.com/yschimke/compose-ai-tools/issues/3841)) ([174bf91](https://github.com/yschimke/compose-ai-tools/commit/174bf91699925c08448914a97779a62fa560ce08))
* **serve:** keep the design's drawing when a render never arrives ([#3814](https://github.com/yschimke/compose-ai-tools/issues/3814)) ([c96f34e](https://github.com/yschimke/compose-ai-tools/commit/c96f34e4061f6bc4a7f4929eab431f1ee7365eec))
* **serve:** make /usage answer for suspended catalogs and escaped ids ([#3833](https://github.com/yschimke/compose-ai-tools/issues/3833)) ([c828a4a](https://github.com/yschimke/compose-ai-tools/commit/c828a4a425b334f8a2c08de8e9823f3d3705bd9b))
* **serve:** make a resident catalog authoritative for /usage locations ([#3835](https://github.com/yschimke/compose-ai-tools/issues/3835)) ([ac04205](https://github.com/yschimke/compose-ai-tools/commit/ac042051c62d368145c587c96ae65eed4a9efef4))
* **serve:** report drift, not match, in the design page's diff lane ([#3821](https://github.com/yschimke/compose-ai-tools/issues/3821)) ([3fda2fe](https://github.com/yschimke/compose-ai-tools/commit/3fda2fe8df843669e69edc4750506083ce42be49))
* **serve:** stop the usage cleaner emitting seeds that do not compile ([#3820](https://github.com/yschimke/compose-ai-tools/issues/3820)) ([a078979](https://github.com/yschimke/compose-ai-tools/commit/a078979243db7a67758e3187a71a3e29122cc9b6))

## [1.3.0](https://github.com/yschimke/compose-ai-tools/compare/v1.2.0...v1.3.0) (2026-08-14)


### Features

* **cli:** honour --preview as a preview reference on the render commands ([#3780](https://github.com/yschimke/compose-ai-tools/issues/3780)) ([c74baec](https://github.com/yschimke/compose-ai-tools/commit/c74baec5296081d0e19d4fd0800f8d72e3f6a59f))
* **daemon:** add preview/rows to enumerate @PreviewParameter rows ([#3788](https://github.com/yschimke/compose-ai-tools/issues/3788)) ([6da9bc9](https://github.com/yschimke/compose-ai-tools/commit/6da9bc95ff48043a04c9c5ec0d23a750e0be6514))
* **serve:** make a design page lead with the sheet, not its annotation ([#3813](https://github.com/yschimke/compose-ai-tools/issues/3813)) ([71e7d6a](https://github.com/yschimke/compose-ai-tools/commit/71e7d6ab7f87118cc30da89fd84a47eae347bd27))
* **serve:** top-level sites — one catalog on a hostname of its own ([#3783](https://github.com/yschimke/compose-ai-tools/issues/3783)) ([1f9fa26](https://github.com/yschimke/compose-ai-tools/commit/1f9fa2685905cfb23bfccfae430a61534680d4b5))


### Bug Fixes

* **cli:** force every permutation's own render, discard a failed restore ([#3784](https://github.com/yschimke/compose-ai-tools/issues/3784)) ([b096f64](https://github.com/yschimke/compose-ai-tools/commit/b096f6405379a0a55b9c012aaff0cf0444d58946))
* **cli:** keep every render-error sidecar, and only quote fresh ones ([#3789](https://github.com/yschimke/compose-ai-tools/issues/3789)) ([e3d336a](https://github.com/yschimke/compose-ai-tools/commit/e3d336ab1ae03b7bcb58c3956cab0de1741f554c))
* **cli:** let a @PreviewParameter row id select its module and narrow the render ([#3795](https://github.com/yschimke/compose-ai-tools/issues/3795)) ([8184262](https://github.com/yschimke/compose-ai-tools/commit/81842629b1aad1689a64ae4ecf147cced81e39b3))
* **cli:** name the renderer that actually skipped, and keep the blank-capture stem ([#3794](https://github.com/yschimke/compose-ai-tools/issues/3794)) ([cf3e9a0](https://github.com/yschimke/compose-ai-tools/commit/cf3e9a0b233242af8707da49a6425666c3001eb0))
* **cli:** read freshness from the renderer that owns the preview's output ([#3793](https://github.com/yschimke/compose-ai-tools/issues/3793)) ([8e1b2d4](https://github.com/yschimke/compose-ai-tools/commit/8e1b2d47b0728b193340ccf454c7b9a5d49cf521))
* **cli:** refuse a pre-permutation hold that could not be cleared ([#3791](https://github.com/yschimke/compose-ai-tools/issues/3791)) ([ec9fd2a](https://github.com/yschimke/compose-ai-tools/commit/ec9fd2abdf601908671db80792169ca516b8d8e2))
* **cli:** resolve @PreviewParameter rows before serve counts modules ([#3800](https://github.com/yschimke/compose-ai-tools/issues/3800)) ([cdac7f8](https://github.com/yschimke/compose-ai-tools/commit/cdac7f8debf54457572634d91151f3ad1bc9154f))
* **cli:** resolve exact preview ids before treating a selector as a row ([#3798](https://github.com/yschimke/compose-ai-tools/issues/3798)) ([8a747c9](https://github.com/yschimke/compose-ai-tools/commit/8a747c922c02d8cf50eb942e1595ea78e47e384a))
* **cli:** scope the exact-id row gate to --id, not the substring selectors ([#3799](https://github.com/yschimke/compose-ai-tools/issues/3799)) ([e1d2bfb](https://github.com/yschimke/compose-ai-tools/commit/e1d2bfbbaa56a32722c9a7940a381145c6cb99a5))
* **daemon:** make preview/rows work on the production desktop host ([#3792](https://github.com/yschimke/compose-ai-tools/issues/3792)) ([afdf50d](https://github.com/yschimke/compose-ai-tools/commit/afdf50dac6f4cd4bdc362fb989f466a17ebd6a30))
* **serve:** make site isolation an allowlist, not a chase ([#3797](https://github.com/yschimke/compose-ai-tools/issues/3797)) ([6f86fb1](https://github.com/yschimke/compose-ai-tools/commit/6f86fb13861265f5a11a8db2074fae7412bc2772))

## [1.2.0](https://github.com/yschimke/compose-ai-tools/compare/v1.1.0...v1.2.0) (2026-08-13)


### Features

* **cli:** check a11y for each --permutations variant, at its own configuration ([#3776](https://github.com/yschimke/compose-ai-tools/issues/3776)) ([a9d672f](https://github.com/yschimke/compose-ai-tools/commit/a9d672fedc35c1159150872e223a86485eb0d74f))
* **cli:** pin one compose-preview version for every entrypoint ([#3771](https://github.com/yschimke/compose-ai-tools/issues/3771)) ([b4bf8f9](https://github.com/yschimke/compose-ai-tools/commit/b4bf8f9d0bb0925fd94277ed227e05c6f8ade09d))
* **daemon:** address @PreviewParameter rows, not just value 0 ([#3759](https://github.com/yschimke/compose-ai-tools/issues/3759)) ([3716267](https://github.com/yschimke/compose-ai-tools/commit/3716267294163cd3f76dc90e3b02228f8fef5735))
* **pages:** serve whole design pages as addressable SVG, not screen backdrops ([#3750](https://github.com/yschimke/compose-ai-tools/issues/3750)) ([0b0c206](https://github.com/yschimke/compose-ai-tools/commit/0b0c2063ebad22732d37c0c144cea605069b8382))
* **serve:** fold the default render into the component row, and flow a long axis into columns ([#3755](https://github.com/yschimke/compose-ai-tools/issues/3755)) ([ce6f2b8](https://github.com/yschimke/compose-ai-tools/commit/ce6f2b8456cebe9ba33018c37b40d693e137c36f))
* **serve:** fold the viewer's disclosures, and navigate a component by the catalog tree ([#3748](https://github.com/yschimke/compose-ai-tools/issues/3748)) ([1affb54](https://github.com/yschimke/compose-ai-tools/commit/1affb54e60383966b6ef53e6fd0523a6d1d64383))
* **serve:** list a catalog's design pages in its navigation tree ([#3756](https://github.com/yschimke/compose-ai-tools/issues/3756)) ([d6c3198](https://github.com/yschimke/compose-ai-tools/commit/d6c3198df9d9bfb7d02004ebfd16d24a8a687e50))
* **serve:** list every @PreviewParameter row, not just value 0 ([#3772](https://github.com/yschimke/compose-ai-tools/issues/3772)) ([5ab3844](https://github.com/yschimke/compose-ai-tools/commit/5ab38442869cc6f853f3efe85e39abf1876599e9))
* **serve:** pin a catalog page to a delivery-branch revision ([#3758](https://github.com/yschimke/compose-ai-tools/issues/3758)) ([2690d0c](https://github.com/yschimke/compose-ai-tools/commit/2690d0c2d9ff37da2f70878ec3c2183989eb0844))


### Bug Fixes

* **a11y-report:** don't let same-named modules delete each other's renders ([#3770](https://github.com/yschimke/compose-ai-tools/issues/3770)) ([c5a69d9](https://github.com/yschimke/compose-ai-tools/commit/c5a69d93d5ed3343d1fb9d64d1f6e1ee9158ea86))
* **a11y-report:** record every unchecked variant, not just whole functions ([#3767](https://github.com/yschimke/compose-ai-tools/issues/3767)) ([4d55b04](https://github.com/yschimke/compose-ai-tools/commit/4d55b04e31be6ffea985c2d50a45189422e5e3e4))
* **build:** publish data-focus-connector-desktop for the bundle-render e2e ([#3782](https://github.com/yschimke/compose-ai-tools/issues/3782)) ([255aef8](https://github.com/yschimke/compose-ai-tools/commit/255aef8d2ed830dc2a92ddfb8ce286f398526df2))
* **cli:** narrow the a11y daemon fan-out to the requested previews ([#3757](https://github.com/yschimke/compose-ai-tools/issues/3757)) ([d4c90a2](https://github.com/yschimke/compose-ai-tools/commit/d4c90a217b2d1c6632ceace134f083cd32b99f90))
* **cli:** report the render error sidecar instead of guessing NO-SOURCE ([#3779](https://github.com/yschimke/compose-ai-tools/issues/3779)) ([348a24f](https://github.com/yschimke/compose-ai-tools/commit/348a24ffddc5441f038be4e0ffadb07063498001))
* **daemon:** repair the Android harness lane broken by [#3759](https://github.com/yschimke/compose-ai-tools/issues/3759)'s test fixture ([#3765](https://github.com/yschimke/compose-ai-tools/issues/3765)) ([4980ff5](https://github.com/yschimke/compose-ai-tools/commit/4980ff55c73bc3bc60dd63f22d21502f4feab39a))
* **renderer:** give each render JVM its own sandbox-library directory ([#3761](https://github.com/yschimke/compose-ai-tools/issues/3761)) ([ff5b62e](https://github.com/yschimke/compose-ai-tools/commit/ff5b62e79b23281ae2800054055459067972b66e))
* **renderer:** keep the sandbox-library token out of worker JVMs ([#3766](https://github.com/yschimke/compose-ai-tools/issues/3766)) ([b0fb831](https://github.com/yschimke/compose-ai-tools/commit/b0fb831456463cf2e2b5eda1170cea9568dfe792))
* **serve:** a pinned page must offer nothing rendered from today's code ([#3768](https://github.com/yschimke/compose-ai-tools/issues/3768)) ([0e8d07a](https://github.com/yschimke/compose-ai-tools/commit/0e8d07a119d2aaa780c8fad359af452bee006fd1))
* **serve:** bound the pinned lane, and read a load through one commit ([#3773](https://github.com/yschimke/compose-ai-tools/issues/3773)) ([6c67cf0](https://github.com/yschimke/compose-ai-tools/commit/6c67cf0492720cae1ec43ccb2f201ad788b3e816))
* **serve:** make a pinned revision authoritative about what it published ([#3769](https://github.com/yschimke/compose-ai-tools/issues/3769)) ([96ae741](https://github.com/yschimke/compose-ai-tools/commit/96ae741d12ed6b5db69c2afc4c3eea4328e99cc2))
* **serve:** name both axes on a cross-product component's subtree rows ([#3753](https://github.com/yschimke/compose-ai-tools/issues/3753)) ([c5c1495](https://github.com/yschimke/compose-ai-tools/commit/c5c1495d9e6922a8e67a39610eace75f1df7d5f5))
* **serve:** page a preview from the revision that published it ([#3775](https://github.com/yschimke/compose-ai-tools/issues/3775)) ([6093bb9](https://github.com/yschimke/compose-ai-tools/commit/6093bb9f12d3dbaa16414e4278d7fa8a3d853ee6))

## [1.1.0](https://github.com/yschimke/compose-ai-tools/compare/v1.0.0...v1.1.0) (2026-08-12)


### Features

* **apply:** add fork-safe render/publish phase split ([#3736](https://github.com/yschimke/compose-ai-tools/issues/3736)) ([b574714](https://github.com/yschimke/compose-ai-tools/commit/b574714ea7816117639c3a1311dbf15949ee1c54))
* **design-references:** publish variant bindings as secondary references ([#3732](https://github.com/yschimke/compose-ai-tools/issues/3732)) ([7b573ec](https://github.com/yschimke/compose-ai-tools/commit/7b573ecc31bcbe38bb47a982cb38c9e3f07ea8d3))
* **serve:** grow the catalog tree down to components and their variants ([#3739](https://github.com/yschimke/compose-ai-tools/issues/3739)) ([95b53fd](https://github.com/yschimke/compose-ai-tools/commit/95b53fd706c8e883fdeba82132c9af0c2e932058))
* **serve:** navigate a sectioned catalog as a tree, not a row of tabs ([#3735](https://github.com/yschimke/compose-ai-tools/issues/3735)) ([ee38eee](https://github.com/yschimke/compose-ai-tools/commit/ee38eeef2789cca2cc8d932caaf486649996c418))
* **serve:** show whole design screens with the code laid over them ([#3714](https://github.com/yschimke/compose-ai-tools/issues/3714)) ([e9d71b1](https://github.com/yschimke/compose-ai-tools/commit/e9d71b141d9369234c99d8b012cc73c4d9ad8801))


### Bug Fixes

* **apply:** close publish-side escalation paths in the fork handoff ([#3737](https://github.com/yschimke/compose-ai-tools/issues/3737)) ([37ca1a3](https://github.com/yschimke/compose-ai-tools/commit/37ca1a308afe58210774991dd3c2123909857d46))
* **apply:** tar the fork handoff so nested module paths can upload ([#3745](https://github.com/yschimke/compose-ai-tools/issues/3745)) ([c4d3ebf](https://github.com/yschimke/compose-ai-tools/commit/c4d3ebf3ee5ec53eefc8f500cf29cef418c2f97a))
* **apply:** validate the handoff tarball and keep _pipelines outside it ([#3746](https://github.com/yschimke/compose-ai-tools/issues/3746)) ([10f91c7](https://github.com/yschimke/compose-ai-tools/commit/10f91c7d728cee4c9d3621f197997735becc1af9))
* **cli:** narrow the Gradle render to the previews --id/--filter names ([#3734](https://github.com/yschimke/compose-ai-tools/issues/3734)) ([462a00c](https://github.com/yschimke/compose-ai-tools/commit/462a00ce4c0646829865450f81d0a80a9d37b97d))
* **cli:** raise the default build timeout above what a cold render costs ([#3722](https://github.com/yschimke/compose-ai-tools/issues/3722)) ([9ffc3b9](https://github.com/yschimke/compose-ai-tools/commit/9ffc3b9cf573da2223f3a95ff5437548b88811c7))
* **daemon:** compose recording frames under the preview's locale ([#3729](https://github.com/yschimke/compose-ai-tools/issues/3729)) ([f29f402](https://github.com/yschimke/compose-ai-tools/commit/f29f40229943cf2782eda034c702be463dd6f90e))
* **daemon:** serialise the process-global localeTag override ([#3724](https://github.com/yschimke/compose-ai-tools/issues/3724)) ([e97bf82](https://github.com/yschimke/compose-ai-tools/commit/e97bf825eae9ba540deaf676d428a560b675315e))
* **driver:** keep the no-arg discovery methods on the published artifact ([#3726](https://github.com/yschimke/compose-ai-tools/issues/3726)) ([d4d0303](https://github.com/yschimke/compose-ai-tools/commit/d4d0303f1d55751a7b25296e5a9b68b5fe8e54da))
* **serve:** draw a real link-unfurl card instead of pointing at a phone render ([#3731](https://github.com/yschimke/compose-ai-tools/issues/3731)) ([b97b351](https://github.com/yschimke/compose-ai-tools/commit/b97b351db5faa3134af232df6bfbed2dac7b73e8))
* **serve:** filter, focus and theme-lane corrections for the catalog tree ([#3740](https://github.com/yschimke/compose-ai-tools/issues/3740)) ([8d52a58](https://github.com/yschimke/compose-ai-tools/commit/8d52a5895ed6225cd845120734b823709a032ef9))

## [1.0.0](https://github.com/yschimke/compose-ai-tools/compare/v0.19.61...v1.0.0) (2026-08-12)


### Features

* **overrides:** let a knob declare its value set, and render it as a picker ([#3712](https://github.com/yschimke/compose-ai-tools/issues/3712)) ([7c8c32e](https://github.com/yschimke/compose-ai-tools/commit/7c8c32e8d6e7ff06c3401e686b696474c59fb4b7))
* **renderer-desktop:** drive @FocusedPreview with real focus and press on CMP desktop ([#3699](https://github.com/yschimke/compose-ai-tools/issues/3699)) ([ddd16e8](https://github.com/yschimke/compose-ai-tools/commit/ddd16e82ea9fde42ebb00e7df5c9da77606d5de9))
* **serve:** exploded 3D view of a screen, one sheet per composable ([#3700](https://github.com/yschimke/compose-ai-tools/issues/3700)) ([d9abe80](https://github.com/yschimke/compose-ai-tools/commit/d9abe8050996160cd9ef5f87d6628681b73abc6b))
* **serve:** split the catalog's comparison actions and name the design tool ([#3709](https://github.com/yschimke/compose-ai-tools/issues/3709)) ([122d747](https://github.com/yschimke/compose-ai-tools/commit/122d7472ac0b8a4656bea13e4d4bd236794acdc5))


### Bug Fixes

* **cloud-jdk:** honour a version pin over install-dir reuse, and absolutise discovered homes ([#3713](https://github.com/yschimke/compose-ai-tools/issues/3713)) ([0848728](https://github.com/yschimke/compose-ai-tools/commit/08487282475fe818d408ed3e707e70094250a31e))
* **cloud-jdk:** reuse a JDK the box already has instead of downloading one ([#3707](https://github.com/yschimke/compose-ai-tools/issues/3707)) ([9bca82b](https://github.com/yschimke/compose-ai-tools/commit/9bca82b4608cca903a384d27d2e8b390262b536a))
* **daemon:** run the press-settling frame under the preview's locale ([#3715](https://github.com/yschimke/compose-ai-tools/issues/3715)) ([2346b2f](https://github.com/yschimke/compose-ai-tools/commit/2346b2ff91cf543ad2d3ff7fda665414207318fa))
* **daemon:** settle a pointer press before the next event can arrive ([#3711](https://github.com/yschimke/compose-ai-tools/issues/3711)) ([1922af5](https://github.com/yschimke/compose-ai-tools/commit/1922af5548851297a813ddbe911ae8514217bf11))
* **figma-svg:** stop rastering content the vector model can represent ([#3693](https://github.com/yschimke/compose-ai-tools/issues/3693)) ([dafedc9](https://github.com/yschimke/compose-ai-tools/commit/dafedc9d7819b2ff12e5af74cfda73fdd5d14f64))
* green up the four CI failures on main ([#3688](https://github.com/yschimke/compose-ai-tools/issues/3688)) ([5278cd0](https://github.com/yschimke/compose-ai-tools/commit/5278cd0a38bb33d31f088a1e22c28defaf578cee))
* **render:** keep package-store libs out of a system-glibc render JVM ([#3701](https://github.com/yschimke/compose-ai-tools/issues/3701)) ([bd4a6a2](https://github.com/yschimke/compose-ai-tools/commit/bd4a6a25cb63ef5c3500aa1d191f7c55bbea1b86))
* **render:** rank doctor verdicts, and stop non-skiko failures flooding the log ([#3708](https://github.com/yschimke/compose-ai-tools/issues/3708)) ([f1d62bf](https://github.com/yschimke/compose-ai-tools/commit/f1d62bfda6a0c18f32143874e50929b9fa233be6))
* **render:** tighten the native-env pruning and its diagnosis ([#3703](https://github.com/yschimke/compose-ai-tools/issues/3703)) ([7906cef](https://github.com/yschimke/compose-ai-tools/commit/7906ceffa18f99e8f043ee8483d242d4144255de))
* **samples:** make previews capture the state they claim ([#3691](https://github.com/yschimke/compose-ai-tools/issues/3691)) ([78138e1](https://github.com/yschimke/compose-ai-tools/commit/78138e13b7ff3083a71cf7af2871ab312fbd3073))
* **serve:** correct the exploded 3D view's masks, shadows and bounds ([#3705](https://github.com/yschimke/compose-ai-tools/issues/3705)) ([6d2325d](https://github.com/yschimke/compose-ai-tools/commit/6d2325d492a357a5af14f01802b3eedb7c37bfc5))
* **serve:** keep untagged renders in the primary theme lane so the state switcher finds them ([#3704](https://github.com/yschimke/compose-ai-tools/issues/3704)) ([e26aa19](https://github.com/yschimke/compose-ai-tools/commit/e26aa19409a3ed6b6d5ece4afb20a72eb50004b2))
* **serve:** make link unfurling work in Slack and Google Chat ([#3717](https://github.com/yschimke/compose-ai-tools/issues/3717)) ([2467849](https://github.com/yschimke/compose-ai-tools/commit/2467849e838a5b841a5d3c33ac51498db9ba37f1))
* **serve:** stop a knob edit spending the previous history entry to auto-enable Wasm ([#3719](https://github.com/yschimke/compose-ai-tools/issues/3719)) ([6685153](https://github.com/yschimke/compose-ai-tools/commit/6685153b17e49cf1f20414613c989bcfc6c9f711))
* **serve:** stop HEAD probes and crawlers reaching the remaining live renders ([#3720](https://github.com/yschimke/compose-ai-tools/issues/3720)) ([355e49b](https://github.com/yschimke/compose-ai-tools/commit/355e49bfc3d505bfbcb050e3666edfc475ee389e))

## [0.19.61](https://github.com/yschimke/compose-ai-tools/compare/v0.19.60...v0.19.61) (2026-08-11)


### Bug Fixes

* address missed Codex review findings ([#3683](https://github.com/yschimke/compose-ai-tools/issues/3683)) ([e3f46de](https://github.com/yschimke/compose-ai-tools/commit/e3f46de11888a297b7ae29617e3ef9d78077b45e))
* **figma-svg:** exclude accessibility-only text ([#3685](https://github.com/yschimke/compose-ai-tools/issues/3685)) ([0d110d8](https://github.com/yschimke/compose-ai-tools/commit/0d110d87825de9d3c3d0a713008a46ce1513e31c))
* **figma-svg:** preserve delegated draws and axis mirrors ([#3686](https://github.com/yschimke/compose-ai-tools/issues/3686)) ([61c92a0](https://github.com/yschimke/compose-ai-tools/commit/61c92a0752bdb724c15e5caec9a14c51b78e2710))
* stage font installer for preview host image ([#3682](https://github.com/yschimke/compose-ai-tools/issues/3682)) ([4e5c9ae](https://github.com/yschimke/compose-ai-tools/commit/4e5c9ae7bf5430bebbb40231c7dc58fa92aa80db))

## [0.19.60](https://github.com/yschimke/compose-ai-tools/compare/v0.19.59...v0.19.60) (2026-08-11)


### Features

* annotate per-reference Figma backgrounds ([#3678](https://github.com/yschimke/compose-ai-tools/issues/3678)) ([8551345](https://github.com/yschimke/compose-ai-tools/commit/85513450ddb60f5f110f6a5ced3c4fe3699d73a0))
* **rc-js-player:** implement FontData opcode 189 ([#3656](https://github.com/yschimke/compose-ai-tools/issues/3656)) ([d4ce778](https://github.com/yschimke/compose-ai-tools/commit/d4ce7781d48c8dc38278391c74451fd71b1a9b21))
* **rc-player:** implement extended CoreText properties ([#3667](https://github.com/yschimke/compose-ai-tools/issues/3667)) ([7bd928d](https://github.com/yschimke/compose-ai-tools/commit/7bd928dca06ae51cb82a7714ff70b759b48d3872))


### Bug Fixes

* **daemon:** preserve natural pixel input coordinates ([#3661](https://github.com/yschimke/compose-ai-tools/issues/3661)) ([4cc584e](https://github.com/yschimke/compose-ai-tools/commit/4cc584e4ec9d5572f8218ab001754522698195db))
* match Figma and render layout annotations ([#3668](https://github.com/yschimke/compose-ai-tools/issues/3668)) ([7cd2f7d](https://github.com/yschimke/compose-ai-tools/commit/7cd2f7dab03704df2e34c0254c78821e76cebb9c))
* **previews:** detect empty compiled outputs ([#3654](https://github.com/yschimke/compose-ai-tools/issues/3654)) ([2f23b53](https://github.com/yschimke/compose-ai-tools/commit/2f23b536dc27f357043c4619539da60523a32c6a))
* **rc-player:** match Java text layout modes ([#3663](https://github.com/yschimke/compose-ai-tools/issues/3663)) ([6afd025](https://github.com/yschimke/compose-ai-tools/commit/6afd0252cba621b7886b4ecbaacd882b514de116))
* **render:** provide hosted font fallbacks ([#3679](https://github.com/yschimke/compose-ai-tools/issues/3679)) ([71be0bc](https://github.com/yschimke/compose-ai-tools/commit/71be0bcbe15df57a271cc4fe60daf174d3e02407))
* tolerate rasterizer edge differences in parity scores ([#3657](https://github.com/yschimke/compose-ai-tools/issues/3657)) ([02cb33a](https://github.com/yschimke/compose-ai-tools/commit/02cb33acf7b73ae668e83928b0940f00e0ece2fa))

## [0.19.59](https://github.com/yschimke/compose-ai-tools/compare/v0.19.58...v0.19.59) (2026-08-11)


### Bug Fixes

* address recent Codex review findings ([#3649](https://github.com/yschimke/compose-ai-tools/issues/3649)) ([53afe23](https://github.com/yschimke/compose-ai-tools/commit/53afe233fb310a903dedc9d841ab6532a8382835))
* **figma-svg:** preserve variant state exports ([#3652](https://github.com/yschimke/compose-ai-tools/issues/3652)) ([8b0691e](https://github.com/yschimke/compose-ai-tools/commit/8b0691e18bb63d1e3824c168f6540268b6d73d33))
* **rc-player:** align text measurement across players ([#3653](https://github.com/yschimke/compose-ai-tools/issues/3653)) ([5fc1ab5](https://github.com/yschimke/compose-ai-tools/commit/5fc1ab501b32f9dcf599a48511125efab3dff555))
* **rc-player:** keep canvas decorations outside padding ([#3648](https://github.com/yschimke/compose-ai-tools/issues/3648)) ([b225a45](https://github.com/yschimke/compose-ai-tools/commit/b225a45bfcd37299b5026e33f55ad696444a4b1c))
* **rc-player:** preserve lexical theme and canvas scope ([#3655](https://github.com/yschimke/compose-ai-tools/issues/3655)) ([b9070cb](https://github.com/yschimke/compose-ai-tools/commit/b9070cb098e5daf1d0eaaf3caa3ff91b3460822e))

## [0.19.58](https://github.com/yschimke/compose-ai-tools/compare/v0.19.57...v0.19.58) (2026-08-11)


### Features

* **bundle:** add opt-in shared classpath hydration ([#3641](https://github.com/yschimke/compose-ai-tools/issues/3641)) ([a021662](https://github.com/yschimke/compose-ai-tools/commit/a0216620b3abd5f0405f9fafb75efef791706b42))
* **serve:** surface actionable design parity issues ([#3642](https://github.com/yschimke/compose-ai-tools/issues/3642)) ([16a739c](https://github.com/yschimke/compose-ai-tools/commit/16a739ca7e094091b0c40d08bcac8e591514c7be))


### Bug Fixes

* **bundle:** publish complete executable downloads ([#3645](https://github.com/yschimke/compose-ai-tools/issues/3645)) ([1bb5eea](https://github.com/yschimke/compose-ai-tools/commit/1bb5eeac9d6bb1e720a72a42006042934b4037fe))
* **ci:** compare CMP Wasm against PR base ([#3638](https://github.com/yschimke/compose-ai-tools/issues/3638)) ([78ac354](https://github.com/yschimke/compose-ai-tools/commit/78ac354a9bf49caff27d4cee56856427e3ef3cbb))
* **design-artifacts:** preserve Figma reference scale ([#3644](https://github.com/yschimke/compose-ai-tools/issues/3644)) ([3cf99ca](https://github.com/yschimke/compose-ai-tools/commit/3cf99caac2f2af20660b0ad4e9ff5337d78a65f8))
* **layout:** canonicalize semantics property values ([#3640](https://github.com/yschimke/compose-ai-tools/issues/3640)) ([1156263](https://github.com/yschimke/compose-ai-tools/commit/11562631867f1bbea3741a132d93571e146b637b))

## [0.19.57](https://github.com/yschimke/compose-ai-tools/compare/v0.19.56...v0.19.57) (2026-08-11)


### Features

* **rc-player:** support state layout operation ([#3634](https://github.com/yschimke/compose-ai-tools/issues/3634)) ([876d0a7](https://github.com/yschimke/compose-ai-tools/commit/876d0a751ef4de7dcfb12a8253a0f35d13ce17e5))


### Bug Fixes

* batch Figma design reference requests ([#3626](https://github.com/yschimke/compose-ai-tools/issues/3626)) ([92c0075](https://github.com/yschimke/compose-ai-tools/commit/92c00758c7c5b705756d085731f1dd476325704b))
* **layout:** stabilize semantics property order ([#3637](https://github.com/yschimke/compose-ai-tools/issues/3637)) ([702bb2f](https://github.com/yschimke/compose-ai-tools/commit/702bb2f9b6ce18c4851418e8e8a44a72192c0999))
* **rc-player:** align AndroidX operation semantics ([#3636](https://github.com/yschimke/compose-ai-tools/issues/3636)) ([90a8dcc](https://github.com/yschimke/compose-ai-tools/commit/90a8dcc34f8f821e1ece59fd65d0ed6f2ab885f4))
* **rc-player:** mirror integer values into float state ([#3632](https://github.com/yschimke/compose-ai-tools/issues/3632)) ([0f396c9](https://github.com/yschimke/compose-ai-tools/commit/0f396c985b6c73ea5f9bc0728f0cdd9ed61d0465))
* **rc-player:** replay layout color attributes ([#3629](https://github.com/yschimke/compose-ai-tools/issues/3629)) ([543f806](https://github.com/yschimke/compose-ai-tools/commit/543f806676830ae3b287be7fd161fb94666b1f50))
* **rc-player:** replay root layout state operations ([#3631](https://github.com/yschimke/compose-ai-tools/issues/3631)) ([3de4f9e](https://github.com/yschimke/compose-ai-tools/commit/3de4f9e9680e13b6717fd86b42097c698d8bde2d))

## [0.19.56](https://github.com/yschimke/compose-ai-tools/compare/v0.19.55...v0.19.56) (2026-08-10)


### Features

* **serve:** surface failed renders in the UI ([#3613](https://github.com/yschimke/compose-ai-tools/issues/3613)) ([a95b683](https://github.com/yschimke/compose-ai-tools/commit/a95b683f37977bcfc7eea058f84fcf186ab18aa8))


### Bug Fixes

* **bundle:** canonicalize inspection sidecars ([#3622](https://github.com/yschimke/compose-ai-tools/issues/3622)) ([ad11140](https://github.com/yschimke/compose-ai-tools/commit/ad11140c101f6acea8f707ba53102845ab27e051))
* **rc-compare:** honor document generation density ([#3621](https://github.com/yschimke/compose-ai-tools/issues/3621)) ([16607c8](https://github.com/yschimke/compose-ai-tools/commit/16607c8a65d57b1621b5b1d946be708d97feaf17))
* **rc-compare:** render external image placeholders ([#3625](https://github.com/yschimke/compose-ai-tools/issues/3625)) ([a95abd9](https://github.com/yschimke/compose-ai-tools/commit/a95abd993a77f86c9e06e04a272c5ace4c8559c2))
* **rc-player:** evaluate layout modifier colors ([#3623](https://github.com/yschimke/compose-ai-tools/issues/3623)) ([6dc74a2](https://github.com/yschimke/compose-ai-tools/commit/6dc74a2cca030106a956fddcf7677276e088a896))

## [0.19.55](https://github.com/yschimke/compose-ai-tools/compare/v0.19.54...v0.19.55) (2026-08-10)


### Bug Fixes

* avoid truncating large catalogs ([#3612](https://github.com/yschimke/compose-ai-tools/issues/3612)) ([8e046e8](https://github.com/yschimke/compose-ai-tools/commit/8e046e8f57b424d983a14cba577cb1cf75f58c9c))
* **design-artifacts:** --allow-incomplete rejects empty catalogs ([#3614](https://github.com/yschimke/compose-ai-tools/issues/3614)) ([8f93e99](https://github.com/yschimke/compose-ai-tools/commit/8f93e9925b281344b374d4918c9e70e9db9fdc67))
* lower Compose preview floor to 1.10 ([#3620](https://github.com/yschimke/compose-ai-tools/issues/3620)) ([3193147](https://github.com/yschimke/compose-ai-tools/commit/31931479e0af53a9bb9aeb2b0d8ab9be0cc2127f))
* **serve:** resolve Robolectric dependencies in sandbox ([#3617](https://github.com/yschimke/compose-ai-tools/issues/3617)) ([97a82f7](https://github.com/yschimke/compose-ai-tools/commit/97a82f7f9912e8df894d193809097450b3a511e3))
* validate published design references ([#3619](https://github.com/yschimke/compose-ai-tools/issues/3619)) ([6973203](https://github.com/yschimke/compose-ai-tools/commit/6973203494ba359f085774f07d672a81d672a1a8))

## [0.19.54](https://github.com/yschimke/compose-ai-tools/compare/v0.19.53...v0.19.54) (2026-08-09)


### Features

* **remote-m3:** port the Wear M3 palettes and apply themes at replay, not capture ([#3604](https://github.com/yschimke/compose-ai-tools/issues/3604)) ([7a27f29](https://github.com/yschimke/compose-ai-tools/commit/7a27f29ffbde414c4bbd8428d8af11dc43c4d199))
* **serve:** apply a declared theme to a replayed preview as named colour seeds ([#3608](https://github.com/yschimke/compose-ai-tools/issues/3608)) ([6c9b3f4](https://github.com/yschimke/compose-ai-tools/commit/6c9b3f4ebc076587f8536a9f8770f56fad6f66fd))


### Bug Fixes

* **plugin:** calibrate the compose link floor, and fail loudly where it cannot be applied ([#3607](https://github.com/yschimke/compose-ai-tools/issues/3607)) ([650235f](https://github.com/yschimke/compose-ai-tools/commit/650235fc336ca475071b35fbfceb5bb05531f2fe))
* **serve:** apply a replayed theme on every lane, and read a six-digit seed as opaque ([#3609](https://github.com/yschimke/compose-ai-tools/issues/3609)) ([9c08e8c](https://github.com/yschimke/compose-ai-tools/commit/9c08e8cef7c28493ac5efd968a7df896a33db874))

## [0.19.53](https://github.com/yschimke/compose-ai-tools/compare/v0.19.52...v0.19.53) (2026-08-09)


### Features

* **deploy:** install bubblewrap so the playground jail can actually contain ([#3587](https://github.com/yschimke/compose-ai-tools/issues/3587)) ([dba1384](https://github.com/yschimke/compose-ai-tools/commit/dba1384641e8b836119ef373d76977cfbf192110))


### Bug Fixes

* bump the build-cache salt to orphan an empty compileKotlin entry ([#3601](https://github.com/yschimke/compose-ai-tools/issues/3601)) ([804ae9f](https://github.com/yschimke/compose-ai-tools/commit/804ae9fa9d6fe2416507d3740f5ad3ab751cf68e))
* **figma-svg:** evaluate a layer block against the node's real density ([#3594](https://github.com/yschimke/compose-ai-tools/issues/3594)) ([09c74cb](https://github.com/yschimke/compose-ai-tools/commit/09c74cb12e39c82b43b17717b4df9570103a0e0d))
* **figma-svg:** fade a Wear scaling card's fill with its container layer ([#3589](https://github.com/yschimke/compose-ai-tools/issues/3589)) ([d9df173](https://github.com/yschimke/compose-ai-tools/commit/d9df173e48a7b29f90f5f8e3e38a2bb774fa8df6))
* **plugin:** floor the render classpath's compose-ui line so the renderer links ([#3596](https://github.com/yschimke/compose-ai-tools/issues/3596)) ([559e716](https://github.com/yschimke/compose-ai-tools/commit/559e716633dc0a28a044f7bc6624afb60e4bd485))
* **rc-compare:** stop scoring a blank CMP/Wasm capture as a parity number ([#3597](https://github.com/yschimke/compose-ai-tools/issues/3597)) ([4354d40](https://github.com/yschimke/compose-ai-tools/commit/4354d4017b5089e95820cfb170b62261da7c9cc6))
* **rc-embedded:** let both embedded lanes parse URL-encoded bitmaps ([#3598](https://github.com/yschimke/compose-ai-tools/issues/3598)) ([e0a9755](https://github.com/yschimke/compose-ai-tools/commit/e0a97558bc3ce923fa235849b180d364ef76651b))
* **serve:** stop offering declared themes a replayed preview can never apply ([#3583](https://github.com/yschimke/compose-ai-tools/issues/3583)) ([b0fe7ca](https://github.com/yschimke/compose-ai-tools/commit/b0fe7cac3fa598e71b6b2518f65c393ea9dd78ee))

## [0.19.52](https://github.com/yschimke/compose-ai-tools/compare/v0.19.51...v0.19.52) (2026-08-09)


### Features

* **deploy:** forward the playground selector env into the preview container ([#3577](https://github.com/yschimke/compose-ai-tools/issues/3577)) ([b7d068a](https://github.com/yschimke/compose-ai-tools/commit/b7d068ab5ac126dcabeffbe26450e8e714196f20))
* **design-artifacts:** carry referenceSet onto the published catalog ([#3560](https://github.com/yschimke/compose-ai-tools/issues/3560)) ([f2793ec](https://github.com/yschimke/compose-ai-tools/commit/f2793ec32acca4fda828fa8b013da5428ac1c119))
* **design-artifacts:** publish each declared theme's token set ([#3573](https://github.com/yschimke/compose-ai-tools/issues/3573)) ([4d51aa1](https://github.com/yschimke/compose-ai-tools/commit/4d51aa1affd846d16862b25b469c74139e5460f1))
* **design-artifacts:** resolve each published theme's dark flag ([#3575](https://github.com/yschimke/compose-ai-tools/issues/3575)) ([a3a1b16](https://github.com/yschimke/compose-ai-tools/commit/a3a1b1667b8207a561d363cb17c272f22fa90519))
* **preview:** anchored `=&lt;id&gt;` id patterns, so a generated exclusion list is safe ([#3561](https://github.com/yschimke/compose-ai-tools/issues/3561)) ([40680b2](https://github.com/yschimke/compose-ai-tools/commit/40680b2fe74314c73ff4864ca9a84d03afb4d3f7))
* **serve:** paint each Light/Dark chip in the theme it selects ([#3562](https://github.com/yschimke/compose-ai-tools/issues/3562)) ([fcca191](https://github.com/yschimke/compose-ai-tools/commit/fcca1912163bdabc8870bf2103f007b6b85da259))


### Bug Fixes

* **design-artifacts:** anchor every generated render exclusion ([#3570](https://github.com/yschimke/compose-ai-tools/issues/3570)) ([923a622](https://github.com/yschimke/compose-ai-tools/commit/923a622f398e8acbc0745de0c0f0d5812668f09f))
* **discovery:** rotate a spec: device for orientation=portrait, and read parent= ([#3582](https://github.com/yschimke/compose-ai-tools/issues/3582)) ([0ad9720](https://github.com/yschimke/compose-ai-tools/commit/0ad97206a1d1cf11b08155572298df0bcd15a487))
* **figma-svg:** grow a brush-filled container to its measured box ([#3571](https://github.com/yschimke/compose-ai-tools/issues/3571)) ([ccc7afd](https://github.com/yschimke/compose-ai-tools/commit/ccc7afd4e95ab07c8c672ea787defb1087c4089e))
* **figma-svg:** measure the paint box, and fix the two defects that sweep found ([#3580](https://github.com/yschimke/compose-ai-tools/issues/3580)) ([5a31445](https://github.com/yschimke/compose-ai-tools/commit/5a3144528c555f11bb936ba36d4652d19a6c2caa))
* **figma-svg:** tighten the paint-box capture and the raster-text rule ([#3581](https://github.com/yschimke/compose-ai-tools/issues/3581)) ([7677a3f](https://github.com/yschimke/compose-ai-tools/commit/7677a3f24b3b9b5f972523dca4f9652e33959d61))
* **serve:** keep the theme chip's ring and disabled state inside its own box ([#3567](https://github.com/yschimke/compose-ai-tools/issues/3567)) ([5b1df46](https://github.com/yschimke/compose-ai-tools/commit/5b1df46f432a5852ef22f45e8ab86be0fee421de))
* **vscode:** give the e2e Gradle render a cold-CI budget, and fail fast when it dies ([#3568](https://github.com/yschimke/compose-ai-tools/issues/3568)) ([0c0d208](https://github.com/yschimke/compose-ai-tools/commit/0c0d2088e81a31e56c200f738ce2542a6aa3c60b))

## [0.19.51](https://github.com/yschimke/compose-ai-tools/compare/v0.19.50...v0.19.51) (2026-08-08)


### Features

* **catalog:** record WHY a component has no design reference ([#3532](https://github.com/yschimke/compose-ai-tools/issues/3532)) ([5733ad8](https://github.com/yschimke/compose-ai-tools/commit/5733ad89fdac9710e3717a96a7976058fa0664f4))
* **renderer:** redesign the theme specimen sheets, and stop them truncating ([#3541](https://github.com/yschimke/compose-ai-tools/issues/3541)) ([023818b](https://github.com/yschimke/compose-ai-tools/commit/023818b6ae61e87605a1dfccbdf01e753010f52f))


### Bug Fixes

* **daemon:** let recordings type printable text and mouse-select ([#3551](https://github.com/yschimke/compose-ai-tools/issues/3551)) ([d30c0fe](https://github.com/yschimke/compose-ai-tools/commit/d30c0fe4577a704302ded6c7bb97ee5fd9849cad))
* **daemon:** rotate the device frame when orientation asks for it ([#3552](https://github.com/yschimke/compose-ai-tools/issues/3552)) ([9a200c2](https://github.com/yschimke/compose-ai-tools/commit/9a200c23623a0add395a0401e620ea0ad764da50))
* **design-artifacts:** carry noReference and referenceSet to the published catalog ([#3543](https://github.com/yschimke/compose-ai-tools/issues/3543)) ([135326d](https://github.com/yschimke/compose-ai-tools/commit/135326d9f8edbd5c5f58dd971f2d46c31d137854))
* **plugin:** resolve the render worker launcher from the running JVM ([#3554](https://github.com/yschimke/compose-ai-tools/issues/3554)) ([68b336f](https://github.com/yschimke/compose-ai-tools/commit/68b336f70b310b310221e36e66a9426ce828f57c))
* **renderer-desktop:** give driven END captures the framing an ordinary render gets ([#3553](https://github.com/yschimke/compose-ai-tools/issues/3553)) ([ea7ccb7](https://github.com/yschimke/compose-ai-tools/commit/ea7ccb78cb5dbdaf1ef5b8ffb8867e5509336601))
* **renderer-desktop:** reset override seeds per render, and gate JVM reuse across captures ([#3540](https://github.com/yschimke/compose-ai-tools/issues/3540)) ([d8afc09](https://github.com/yschimke/compose-ai-tools/commit/d8afc09a194120d62205dcb12ff16492fc4a8069))
* **renderer:** pin the preview wall clock so clock-bearing renders stop diffing ([#3547](https://github.com/yschimke/compose-ai-tools/issues/3547)) ([ceef2f5](https://github.com/yschimke/compose-ai-tools/commit/ceef2f5a667b79b1035036a7e8a375180c7ace05))
* **serve:** drop the viewer's duplicate Background override ([#3549](https://github.com/yschimke/compose-ai-tools/issues/3549)) ([579de78](https://github.com/yschimke/compose-ai-tools/commit/579de78382ae77faf814fbc073183bc3faffb17a))
* **serve:** hide the playground handoff for catalogs this host cannot compile ([#3550](https://github.com/yschimke/compose-ai-tools/issues/3550)) ([b615d48](https://github.com/yschimke/compose-ai-tools/commit/b615d485e8e015934f179f3f6eb2cbb2ba7a165e))
* **serve:** keep the viewer chrome and fit cap honest after the page moves ([#3544](https://github.com/yschimke/compose-ai-tools/issues/3544)) ([75c5272](https://github.com/yschimke/compose-ai-tools/commit/75c5272d70b24d099e9c1dcd7b072393a6d24ecd))
* **serve:** repaint the viewer chrome on Back and Forward ([#3539](https://github.com/yschimke/compose-ai-tools/issues/3539)) ([3c56b04](https://github.com/yschimke/compose-ai-tools/commit/3c56b042e6d744b31ea931405231e96487a55ce1))


### Performance Improvements

* **plugin:** draw captures on a warm renderer instead of forking a JVM each time ([#3548](https://github.com/yschimke/compose-ai-tools/issues/3548)) ([59bed74](https://github.com/yschimke/compose-ai-tools/commit/59bed74e9898c8947f0a7413fff105a10c753ec2))

## [0.19.50](https://github.com/yschimke/compose-ai-tools/compare/v0.19.49...v0.19.50) (2026-08-08)


### Features

* **daemon-desktop:** honour @ScrollingPreview(END) in the served render ([#3517](https://github.com/yschimke/compose-ai-tools/issues/3517)) ([5e80c40](https://github.com/yschimke/compose-ai-tools/commit/5e80c406678d8628a0d5bdca521a89ff6b709216))
* **design-catalog-remote-m3:** declare Roboto Flex and Google Sans Flex typeface themes ([#3516](https://github.com/yschimke/compose-ai-tools/issues/3516)) ([9817e3d](https://github.com/yschimke/compose-ai-tools/commit/9817e3dbad05fc00926ab6777fb6a945356e966d))
* **preview-annotations:** let @OverrideVariant sit on an annotation class ([#3523](https://github.com/yschimke/compose-ai-tools/issues/3523)) ([a41e0af](https://github.com/yschimke/compose-ai-tools/commit/a41e0af3a0706018b6a53e302d9b1eaac03e267b))
* **serve:** offer diff, triptych and slider on the viewer's spec lane ([#3521](https://github.com/yschimke/compose-ai-tools/issues/3521)) ([8400c6d](https://github.com/yschimke/compose-ai-tools/commit/8400c6d08849d1e7d45b113a8344752bd476b294))


### Bug Fixes

* **daemon:** deliver printable key events where nothing can type them, and type astral characters ([#3519](https://github.com/yschimke/compose-ai-tools/issues/3519)) ([5a2b72c](https://github.com/yschimke/compose-ai-tools/commit/5a2b72cc95d90e93ef2d14947b842835bc89c311))
* **design-catalog-wear-m3:** make theme catalogs change the typeface, not just the palette ([#3515](https://github.com/yschimke/compose-ai-tools/issues/3515)) ([e52f4f3](https://github.com/yschimke/compose-ai-tools/commit/e52f4f3c8ee365ef960cc1ede549e680223a6f7e))
* **renderer-desktop:** drive long scrolls on geometry, not the axis range ([#3520](https://github.com/yschimke/compose-ai-tools/issues/3520)) ([8da4dd1](https://github.com/yschimke/compose-ai-tools/commit/8da4dd14bd07fccd7c863c4b06c2ed07aed298f9))
* **serve:** make typing and mouse selection work on the live preview lanes ([#3504](https://github.com/yschimke/compose-ai-tools/issues/3504)) ([93d3a11](https://github.com/yschimke/compose-ai-tools/commit/93d3a1138adcf64a814ba074198ed6f739e4351c))
* **vscode:** let the panel type into text fields and select with the mouse ([#3524](https://github.com/yschimke/compose-ai-tools/issues/3524)) ([66af0c1](https://github.com/yschimke/compose-ai-tools/commit/66af0c1193726d565ea1a022952ceb9a6ed297f5))


### Performance Improvements

* **serve:** pool the cmp-jvm render workers instead of a JVM per document ([#3514](https://github.com/yschimke/compose-ai-tools/issues/3514)) ([b727a21](https://github.com/yschimke/compose-ai-tools/commit/b727a21f4e66c202849ee99d3073f0d3b344274d))

## [0.19.49](https://github.com/yschimke/compose-ai-tools/compare/v0.19.48...v0.19.49) (2026-08-08)


### Features

* **preview-data-api:** consume design-parity's page-backdrop manifest ([#3500](https://github.com/yschimke/compose-ai-tools/issues/3500)) ([3946b7e](https://github.com/yschimke/compose-ai-tools/commit/3946b7e7f5dad8b523c5507ecfee0ce470dc5653))
* **renderer-desktop:** drive @ScrollingPreview(END) on CMP ([#3513](https://github.com/yschimke/compose-ai-tools/issues/3513)) ([06ec7fb](https://github.com/yschimke/compose-ai-tools/commit/06ec7fb4fa16bcacc75edac071f50e947a755754))


### Bug Fixes

* **daemon:** honour @ScrollingPreview(END) in the static render ([#3499](https://github.com/yschimke/compose-ai-tools/issues/3499)) ([501bd3f](https://github.com/yschimke/compose-ai-tools/commit/501bd3f690c77a56c3443979d665be74ec3f0810))
* **daemon:** replay IR-backed previews in live interactive sessions ([#3510](https://github.com/yschimke/compose-ai-tools/issues/3510)) ([442e1af](https://github.com/yschimke/compose-ai-tools/commit/442e1aff7c07fafe098c7e72f8bbccffc1bf4b4a))
* **figma-svg:** crop a clipping draw at the region it draws ([#3505](https://github.com/yschimke/compose-ai-tools/issues/3505)) ([962fe1b](https://github.com/yschimke/compose-ai-tools/commit/962fe1bec6c9cbc69637e4a0d8bdd92f5a43819e))
* **figma-svg:** place a curved run at its drawn geometry ([#3509](https://github.com/yschimke/compose-ai-tools/issues/3509)) ([0c2d8cd](https://github.com/yschimke/compose-ai-tools/commit/0c2d8cd729b561a2ebdb8e88ab76902cb154ed3c))
* **preview-data-api:** tolerate a page-backdrop manifest without ref ([#3511](https://github.com/yschimke/compose-ai-tools/issues/3511)) ([2fe39e2](https://github.com/yschimke/compose-ai-tools/commit/2fe39e24b0898e8f9be3e8e1a2f872c2480ee719))
* **rc-player:** instance font axes on the variable file in the view lane ([#3503](https://github.com/yschimke/compose-ai-tools/issues/3503)) ([64d54f3](https://github.com/yschimke/compose-ai-tools/commit/64d54f3a44471400117621750c8f6affc5db31be))
* **renderer:** mirror the capture for real RTL locales, not just ar-XB ([#3502](https://github.com/yschimke/compose-ai-tools/issues/3502)) ([820744b](https://github.com/yschimke/compose-ai-tools/commit/820744bf922323b1099a2a4469a1282858f825ae))
* **serve:** make the render placeholder fixture font-free and host-reproducible ([#3501](https://github.com/yschimke/compose-ai-tools/issues/3501)) ([f372435](https://github.com/yschimke/compose-ai-tools/commit/f3724353e94f745311f341a1f853eeec3e582823))
* **serve:** register the vendored typefaces for the browser Remote Compose lane ([#3507](https://github.com/yschimke/compose-ai-tools/issues/3507)) ([a5b3c17](https://github.com/yschimke/compose-ai-tools/commit/a5b3c17a7417f67cbc1d66df115f61544864f654))
* **serve:** stop reporting overrides an IR replay never applied as applied ([#3512](https://github.com/yschimke/compose-ai-tools/issues/3512)) ([d9f9fe1](https://github.com/yschimke/compose-ai-tools/commit/d9f9fe1163920e872573180f3c5210b35e9c65f6))


### Performance Improvements

* **rc-compare:** hand the CMP/Wasm player each document in place, and capture on convergence ([#3508](https://github.com/yschimke/compose-ai-tools/issues/3508)) ([f6cb4f9](https://github.com/yschimke/compose-ai-tools/commit/f6cb4f9c1efd99b38055ee282d184a5ae1f59709))

## [0.19.48](https://github.com/yschimke/compose-ai-tools/compare/v0.19.47...v0.19.48) (2026-08-08)


### Features

* **serve:** end every page with the minimal footer, close with the about box ([#3491](https://github.com/yschimke/compose-ai-tools/issues/3491)) ([0530fdb](https://github.com/yschimke/compose-ai-tools/commit/0530fdba50f6afcdcfe90f7fe9b3301a855f0fbd))
* **serve:** one chip + one combo for the viewer's renderer, and a single-line export bar ([#3496](https://github.com/yschimke/compose-ai-tools/issues/3496)) ([e8fafbf](https://github.com/yschimke/compose-ai-tools/commit/e8fafbf8786243cb4afe64b739583f18e2249bd3))
* **serve:** replace the baked TalkBack overlay with inspection layers ([#3497](https://github.com/yschimke/compose-ai-tools/issues/3497)) ([1a34da2](https://github.com/yschimke/compose-ai-tools/commit/1a34da2fc0d0287dae2d50ce651b07f6c8169a42))


### Bug Fixes

* **figma-svg:** stop a clipped-away run landing on an unrelated node ([#3495](https://github.com/yschimke/compose-ai-tools/issues/3495)) ([4b712a7](https://github.com/yschimke/compose-ai-tools/commit/4b712a74d621a731a8313f690e02c612dfaf33a6))
* **rc-compare:** report CMP/Wasm pixel parity, guard regressions on the PR ([#3492](https://github.com/yschimke/compose-ai-tools/issues/3492)) ([05bbe8f](https://github.com/yschimke/compose-ai-tools/commit/05bbe8feb043502ba9cccb93f6306d413043f1d8))
* **serve:** pin the site header's slots so the nav stops moving between pages ([#3493](https://github.com/yschimke/compose-ai-tools/issues/3493)) ([36bb1e9](https://github.com/yschimke/compose-ai-tools/commit/36bb1e9479020e27c20bba6596af85522f29d258))

## [0.19.47](https://github.com/yschimke/compose-ai-tools/compare/v0.19.46...v0.19.47) (2026-08-08)


### Features

* **serve:** apply Material 3 to the preview server chrome ([#3490](https://github.com/yschimke/compose-ai-tools/issues/3490)) ([9eea184](https://github.com/yschimke/compose-ai-tools/commit/9eea184cf1e5c613e08bac9542363d0d71ef0f38))
* **serve:** give the viewer the theme bar + Background/Transparent, as flow-row buttons ([#3489](https://github.com/yschimke/compose-ai-tools/issues/3489)) ([6076899](https://github.com/yschimke/compose-ai-tools/commit/607689931c41ef0c83f4c3c69614682c38b54470))
* **serve:** offer the imported design spec as a viewer lane beside the players ([#3488](https://github.com/yschimke/compose-ai-tools/issues/3488)) ([3e6b041](https://github.com/yschimke/compose-ai-tools/commit/3e6b041aa13700fd68b8faf69d376e06780a05d4))


### Bug Fixes

* **ci:** restore green main — iOS 26 SDK for the player, Rule 3 only where it applies ([#3485](https://github.com/yschimke/compose-ai-tools/issues/3485)) ([e9b1cb7](https://github.com/yschimke/compose-ai-tools/commit/e9b1cb756c8d70f92269b68c7aeda21ef6a33729))

## [0.19.46](https://github.com/yschimke/compose-ai-tools/compare/v0.19.45...v0.19.46) (2026-08-07)


### Bug Fixes

* **plugin:** scope Rule 3's Compose exclusion to our own render dependencies ([#3483](https://github.com/yschimke/compose-ai-tools/issues/3483)) ([a73a88e](https://github.com/yschimke/compose-ai-tools/commit/a73a88e1b377f2cd4eb7bbae1f421f3f77b39280))

## [0.19.45](https://github.com/yschimke/compose-ai-tools/compare/v0.19.44...v0.19.45) (2026-08-07)


### Features

* **serve:** add a design-parity view to the catalog ([#3470](https://github.com/yschimke/compose-ai-tools/issues/3470)) ([036697a](https://github.com/yschimke/compose-ai-tools/commit/036697a58672fae9a67e99cc2982882e540d6ca5))
* **serve:** show every Remote Compose player side by side on the compare page ([#3475](https://github.com/yschimke/compose-ai-tools/issues/3475)) ([c968eb9](https://github.com/yschimke/compose-ai-tools/commit/c968eb95909cb0a5308bb1bd64e0c9b4f7c67139))
* **serve:** show the render-history timeline in project mode from local git ([#3456](https://github.com/yschimke/compose-ai-tools/issues/3456)) ([0f82fd1](https://github.com/yschimke/compose-ai-tools/commit/0f82fd1cc15843271d844efed4442efbf906aa6e))


### Bug Fixes

* **actions:** upload the .error.json sidecars with the render report ([#3471](https://github.com/yschimke/compose-ai-tools/issues/3471)) ([e89c3f5](https://github.com/yschimke/compose-ai-tools/commit/e89c3f5f7a9b1278cc4d97e1f188da2e6145913c))
* **deps:** bump Compose Multiplatform to 1.11.1 so serve can render 1.11 catalogs ([#3462](https://github.com/yschimke/compose-ai-tools/issues/3462)) ([28af866](https://github.com/yschimke/compose-ai-tools/commit/28af866a45ab8d30d67cf771eba8ae09bb9ba48d))
* **design-artifacts:** match candidates to previews across both id spellings ([#3463](https://github.com/yschimke/compose-ai-tools/issues/3463)) ([2fd0ca5](https://github.com/yschimke/compose-ai-tools/commit/2fd0ca5f1d559d4210a4d693e62266dd66642376))
* **design-artifacts:** unblock the remote-m3 CMP/Wasm parity gate ([#3476](https://github.com/yschimke/compose-ai-tools/issues/3476)) ([cdbc522](https://github.com/yschimke/compose-ai-tools/commit/cdbc522348c02dd8c78060ee4bff1f26420294af))
* **rc-compare:** uncap the compositor frame rate so short viewports are not scored as slow ([#3459](https://github.com/yschimke/compose-ai-tools/issues/3459)) ([f2117df](https://github.com/yschimke/compose-ai-tools/commit/f2117dfc3b33803c43847ef564bf0e6837e547bd))
* **rc-player:** honour the size a component was asked for in the JS player ([#3474](https://github.com/yschimke/compose-ai-tools/issues/3474)) ([a48145f](https://github.com/yschimke/compose-ai-tools/commit/a48145f62d18a189c88a23f5dc3e3cede37b7fc9))
* **rc-player:** refresh the vendored player to 53e19e93 and keep weighted children measurable ([#3465](https://github.com/yschimke/compose-ai-tools/issues/3465)) ([ba67e0e](https://github.com/yschimke/compose-ai-tools/commit/ba67e0e87971a6325a9bd7094ce9e05d52acd419))
* **rc-player:** render text published by lookup operations on the CMP/Wasm lane ([#3461](https://github.com/yschimke/compose-ai-tools/issues/3461)) ([4bc692f](https://github.com/yschimke/compose-ai-tools/commit/4bc692ff87d68a9207cb00a64a35aa9979a11538))
* **rc-player:** resolve the default font family and honour requested weight ([#3468](https://github.com/yschimke/compose-ai-tools/issues/3468)) ([907b93e](https://github.com/yschimke/compose-ai-tools/commit/907b93ef5c5bddf05af35091caa5e564c358d9da))
* **serve:** construct the history repo path instead of passing DOM text through ([#3454](https://github.com/yschimke/compose-ai-tools/issues/3454)) ([58f8486](https://github.com/yschimke/compose-ai-tools/commit/58f84860e9effc42cfe103ce93b45873c9cce1fd))
* **serve:** make the parity feed actually reach a published catalog ([#3472](https://github.com/yschimke/compose-ai-tools/issues/3472)) ([69d2602](https://github.com/yschimke/compose-ai-tools/commit/69d2602ad2295c1f9cb9644627d1398c225935e2))
* **serve:** make the viewer's overlay toggles usable and actually render ([#3464](https://github.com/yschimke/compose-ai-tools/issues/3464)) ([662187f](https://github.com/yschimke/compose-ai-tools/commit/662187fb2460e2734706d251f69961f175d308c4))
* **serve:** refuse a dropped override on the vector and Storybook lanes too ([#3467](https://github.com/yschimke/compose-ai-tools/issues/3467)) ([14f3a60](https://github.com/yschimke/compose-ai-tools/commit/14f3a60338e139bf17b6c5a220086b9c78a0868d))
* **serve:** refuse a render whose validated overrides can't be applied ([#3460](https://github.com/yschimke/compose-ai-tools/issues/3460)) ([ca67bc7](https://github.com/yschimke/compose-ai-tools/commit/ca67bc70f06a5f96d5d0143f492e51d17ec8ad8c))
* **serve:** trip a circuit breaker on fatal render failures instead of retrying forever ([#3455](https://github.com/yschimke/compose-ai-tools/issues/3455)) ([77daf59](https://github.com/yschimke/compose-ai-tools/commit/77daf59d98ecc37fb5cfb33d62abffc9111baf42))


### Performance Improvements

* **rc-compare:** let the parity lane skip the player's snapshot-handoff tail ([#3466](https://github.com/yschimke/compose-ai-tools/issues/3466)) ([e95d2b5](https://github.com/yschimke/compose-ai-tools/commit/e95d2b5f005298d6059c6945cd940d1f7398f143))

## [0.19.44](https://github.com/yschimke/compose-ai-tools/compare/v0.19.43...v0.19.44) (2026-08-07)


### Features

* **design-artifacts:** shard the catalog render across parallel jobs ([#3439](https://github.com/yschimke/compose-ai-tools/issues/3439)) ([8985bea](https://github.com/yschimke/compose-ai-tools/commit/8985bea543a519f6459391acfc5ede6b6d0f28cd))
* **rc-compare:** score coverage and content separately ([#3434](https://github.com/yschimke/compose-ai-tools/issues/3434)) ([11b0be4](https://github.com/yschimke/compose-ai-tools/commit/11b0be48927644c6ccc926a17a0933a323002fa7))
* **rc-compare:** split coverage and content for every player lane ([#3438](https://github.com/yschimke/compose-ai-tools/issues/3438)) ([4fd379d](https://github.com/yschimke/compose-ai-tools/commit/4fd379d033ac8e98809efcca3c5cac57e6b10c05))
* **serve:** show a render-history timeline in the viewer ([#3430](https://github.com/yschimke/compose-ai-tools/issues/3430)) ([c650aeb](https://github.com/yschimke/compose-ai-tools/commit/c650aeb5d1453e18f709d9453cd8cced6aafa224))


### Bug Fixes

* **harness:** refresh the viewer.js hash in the serve-viewer-history fixture ([#3446](https://github.com/yschimke/compose-ai-tools/issues/3446)) ([3a4e57e](https://github.com/yschimke/compose-ai-tools/commit/3a4e57ed76ea86a522f5b2e4c028805dfbeef830))
* **harness:** serve the CLI viewer's assets to page fixtures ([#3437](https://github.com/yschimke/compose-ai-tools/issues/3437)) ([29e5ecb](https://github.com/yschimke/compose-ai-tools/commit/29e5ecb42d04d4a277c6d73c3310e5e569958fcb))
* **rc-compare:** serialize the per-lane split and scope its means correctly ([#3440](https://github.com/yschimke/compose-ai-tools/issues/3440)) ([a5d19f1](https://github.com/yschimke/compose-ai-tools/commit/a5d19f14a3cc854134c485fab2d32820ceadb474))
* **serve:** treat an empty knob value as a value, not a missing one ([#3435](https://github.com/yschimke/compose-ai-tools/issues/3435)) ([612b137](https://github.com/yschimke/compose-ai-tools/commit/612b1373fca5573d6a6923efffcba070af515a3b))

## [0.19.43](https://github.com/yschimke/compose-ai-tools/compare/v0.19.42...v0.19.43) (2026-08-07)


### Features

* **ci:** publish history.json from the baseline pipeline ([#3415](https://github.com/yschimke/compose-ai-tools/issues/3415)) ([25ceebe](https://github.com/yschimke/compose-ai-tools/commit/25ceebe5b6d7d16e67abdf00d9f5b45cb11f841b))
* **deploy:** serve the m3-catalog design system on preview.coo.ee ([#3414](https://github.com/yschimke/compose-ai-tools/issues/3414)) ([ef2b5f9](https://github.com/yschimke/compose-ai-tools/commit/ef2b5f913eec21b7f61b64b278d93141082b90c4))
* **design-artifacts:** make the render timeout an input ([#3421](https://github.com/yschimke/compose-ai-tools/issues/3421)) ([3317ec8](https://github.com/yschimke/compose-ai-tools/commit/3317ec81f74c4ffbb6a7ff02200a12108b665a7a))
* **figma-svg:** export Material icons as named fonts.google.com references ([#3429](https://github.com/yschimke/compose-ai-tools/issues/3429)) ([cd33240](https://github.com/yschimke/compose-ai-tools/commit/cd332409fc30b1cfe11f6c3752358a1f83cb242b))
* **figma-svg:** request the export background per preview, in four modes ([#3411](https://github.com/yschimke/compose-ai-tools/issues/3411)) ([50bc405](https://github.com/yschimke/compose-ai-tools/commit/50bc405defddf0a2d75b6afcbc48afb6c4bae8f2))
* **playground:** navigate every preview a snippet declares, and its knobs ([#3431](https://github.com/yschimke/compose-ai-tools/issues/3431)) ([10dda6c](https://github.com/yschimke/compose-ai-tools/commit/10dda6c65416bf3d8e5af1223e643b5c40a0894a))
* **rc-compare:** show every player, diff against a chosen one, none by default ([#3416](https://github.com/yschimke/compose-ai-tools/issues/3416)) ([ff327f8](https://github.com/yschimke/compose-ai-tools/commit/ff327f849decf137bd22a3d61a9e185753c2a980))
* **serve:** give the playground compile lane a per-caller budget ([#3404](https://github.com/yschimke/compose-ai-tools/issues/3404)) ([005a535](https://github.com/yschimke/compose-ai-tools/commit/005a535de48f51ec3172eda4516c5947370560e7))
* **serve:** open a served preview's source in the playground ([#3418](https://github.com/yschimke/compose-ai-tools/issues/3418)) ([fe062ba](https://github.com/yschimke/compose-ai-tools/commit/fe062ba23285fce3586d728518542075f7f3b042))


### Bug Fixes

* **catalog:** make the sticker helper visible to a playground snippet ([#3426](https://github.com/yschimke/compose-ai-tools/issues/3426)) ([6e81de2](https://github.com/yschimke/compose-ai-tools/commit/6e81de234032bf6c711acd67bab06169d647fb52))
* **ci:** give the history commit a committer identity ([#3433](https://github.com/yschimke/compose-ai-tools/issues/3433)) ([4d9894f](https://github.com/yschimke/compose-ai-tools/commit/4d9894f6017a9512623f5ebf2bd49719e78d2c24))
* **ci:** publish history.json on branches that do not have one yet ([#3424](https://github.com/yschimke/compose-ai-tools/issues/3424)) ([5ae59ef](https://github.com/yschimke/compose-ai-tools/commit/5ae59ef2e0cd4a952115a8f30245c95374c0248a))
* **ci:** stop the baseline push from dropping history.json ([#3417](https://github.com/yschimke/compose-ai-tools/issues/3417)) ([e5f6695](https://github.com/yschimke/compose-ai-tools/commit/e5f66959464be0720efdaa6759159b39fa3d704d))
* **design-artifacts:** publish design references for annotation-led catalogs ([#3420](https://github.com/yschimke/compose-ai-tools/issues/3420)) ([72e5832](https://github.com/yschimke/compose-ai-tools/commit/72e5832aa9233c7f80d438a5ba9ca27027256baa))
* **rc-player:** implement TEXT_LOOKUP_INT and fix integer-expression ids ([#3427](https://github.com/yschimke/compose-ai-tools/issues/3427)) ([57ff1b2](https://github.com/yschimke/compose-ai-tools/commit/57ff1b2dde9c2844d516997f94c1b87d9f8d2a96))
* **serve:** keep the playground seed fresh, off the event loop, and honest ([#3419](https://github.com/yschimke/compose-ai-tools/issues/3419)) ([6e4d709](https://github.com/yschimke/compose-ai-tools/commit/6e4d70994888912578025c0c03d9753c9f445502))
* **serve:** score design references on their content box, not their canvas ([#3413](https://github.com/yschimke/compose-ai-tools/issues/3413)) ([bb73297](https://github.com/yschimke/compose-ai-tools/commit/bb73297a682d5597b5f8abd6dab911356e13315d))
* **serve:** seed a variant's knob into the Wasm tier ([#3428](https://github.com/yschimke/compose-ai-tools/issues/3428)) ([baf74ef](https://github.com/yschimke/compose-ai-tools/commit/baf74efeda9ded36621b4173a3ea67ae3983d5a1))

## [0.19.42](https://github.com/yschimke/compose-ai-tools/compare/v0.19.41...v0.19.42) (2026-08-07)


### Features

* **catalogs:** make every M3 catalog component respond to a click ([#3407](https://github.com/yschimke/compose-ai-tools/issues/3407)) ([367f1ff](https://github.com/yschimke/compose-ai-tools/commit/367f1ff15d189810430efb43e039302e16618c21))
* **serve:** add the history.json manifest for delivery-branch render history ([#3403](https://github.com/yschimke/compose-ai-tools/issues/3403)) ([b9fd6e7](https://github.com/yschimke/compose-ai-tools/commit/b9fd6e7597bb6b3e471b0640612138385570a879))
* **serve:** let a playground snippet pick its catalog at runtime ([#3397](https://github.com/yschimke/compose-ai-tools/issues/3397)) ([d90be9a](https://github.com/yschimke/compose-ai-tools/commit/d90be9aa0f7027ed95eb33325ffee6f9c199d6ef))
* **serve:** long-press a catalog card to start a live daemon session in place ([#3408](https://github.com/yschimke/compose-ai-tools/issues/3408)) ([dc66c1f](https://github.com/yschimke/compose-ai-tools/commit/dc66c1f8eb662a6af7e629e70ba09bb96d05bee9))
* **serve:** read per-preview render history off the delivery branches ([#3394](https://github.com/yschimke/compose-ai-tools/issues/3394)) ([04be3cd](https://github.com/yschimke/compose-ai-tools/commit/04be3cd6ebdb2dd545795f13a4152a18fe9088e1))
* **serve:** widen the background render lane from 1 to 3 ([#3399](https://github.com/yschimke/compose-ai-tools/issues/3399)) ([643b497](https://github.com/yschimke/compose-ai-tools/commit/643b497d7386f86c38e1011f296fb2a39991c86a))


### Bug Fixes

* **history:** move the render-history archive out of the working tree ([#3410](https://github.com/yschimke/compose-ai-tools/issues/3410)) ([b11140d](https://github.com/yschimke/compose-ai-tools/commit/b11140d1dd927786b249377566a21ab357f3c8ea))
* **render:** make the live, SVG and Wasm lanes agree with the snapshot ([#3409](https://github.com/yschimke/compose-ai-tools/issues/3409)) ([1ffed6f](https://github.com/yschimke/compose-ai-tools/commit/1ffed6f388caa529e805c605cbef53675324e8d4))
* **serve:** close three gaps in the playground catalog selector ([#3398](https://github.com/yschimke/compose-ai-tools/issues/3398)) ([618a65f](https://github.com/yschimke/compose-ai-tools/commit/618a65ff2cbc12174ce6f38fc7b299f64dc4d427))
* **serve:** derive the background render lane from the seat budget ([#3401](https://github.com/yschimke/compose-ai-tools/issues/3401)) ([75acc64](https://github.com/yschimke/compose-ai-tools/commit/75acc648b5d78a904f70f84a9bf4bf74f29549b4))
* **serve:** drop a playground jail that cannot launch, keep the caps ([#3392](https://github.com/yschimke/compose-ai-tools/issues/3392)) ([2a8702f](https://github.com/yschimke/compose-ai-tools/commit/2a8702f53696b1728b1a5136e0d69d31c162de53))
* **serve:** keep prefetch off foreground and per-preview seats ([#3396](https://github.com/yschimke/compose-ai-tools/issues/3396)) ([2e8fe08](https://github.com/yschimke/compose-ai-tools/commit/2e8fe087bca3a7d6abaf69ef942d7a19eeddbf46))
* **serve:** offer sign-in instead of a dead Live preview toggle ([#3400](https://github.com/yschimke/compose-ai-tools/issues/3400)) ([17053ed](https://github.com/yschimke/compose-ai-tools/commit/17053ed5b324baa7ddd396615138924497bba34f))
* **serve:** price prefetch replicas as background residency ([#3393](https://github.com/yschimke/compose-ai-tools/issues/3393)) ([b2cbd2f](https://github.com/yschimke/compose-ai-tools/commit/b2cbd2f33125321639e32dd6523e99be31d24ce3))
* **vscode:** defer the applied-marker bootstrap to first view open ([#3406](https://github.com/yschimke/compose-ai-tools/issues/3406)) ([45f5ccb](https://github.com/yschimke/compose-ai-tools/commit/45f5ccbda34291732279eba88b0042e17aa687ee))

## [0.19.41](https://github.com/yschimke/compose-ai-tools/compare/v0.19.40...v0.19.41) (2026-08-06)


### Features

* **serve:** split optimizer wait time into gate wait and permit wait ([#3386](https://github.com/yschimke/compose-ai-tools/issues/3386)) ([ef56346](https://github.com/yschimke/compose-ai-tools/commit/ef563465fd0e335265b492947f9d05010c536e95))
* **serve:** split render time and report real batch concurrency ([#3389](https://github.com/yschimke/compose-ai-tools/issues/3389)) ([de7e3b4](https://github.com/yschimke/compose-ai-tools/commit/de7e3b4729281c4ce1d4eb61a25b688e25f18737))
* **serve:** use CodeMirror for the playground editor ([#3388](https://github.com/yschimke/compose-ai-tools/issues/3388)) ([59e118e](https://github.com/yschimke/compose-ai-tools/commit/59e118e860588bea466799153fb8829caf68cfe5))


### Bug Fixes

* **serve:** charge replica cold starts to the warm bucket ([#3390](https://github.com/yschimke/compose-ai-tools/issues/3390)) ([0751935](https://github.com/yschimke/compose-ai-tools/commit/07519354737ac512707aaf2862c4626ca3a7732b))
* **serve:** honour @FixedTheme in the viewer and on deferred records ([#3384](https://github.com/yschimke/compose-ai-tools/issues/3384)) ([00cdeb1](https://github.com/yschimke/compose-ai-tools/commit/00cdeb154df3a3681d316c97e40316bc7c30a918))
* **serve:** reserve a live seat for the per-preview daemon lane ([#3391](https://github.com/yschimke/compose-ai-tools/issues/3391)) ([8cdcc94](https://github.com/yschimke/compose-ai-tools/commit/8cdcc94fc8e0a28125614fb2f1a151439f77314a))


### Performance Improvements

* **serve:** gzip the text lanes ([#3380](https://github.com/yschimke/compose-ai-tools/issues/3380)) ([cf5dcd7](https://github.com/yschimke/compose-ai-tools/commit/cf5dcd7fda06221ec06f71842aa4dd7555202668))

## [0.19.40](https://github.com/yschimke/compose-ai-tools/compare/v0.19.39...v0.19.40) (2026-08-06)


### Features

* **serve:** add @FixedTheme so a theme specimen opts out anywhere ([#3381](https://github.com/yschimke/compose-ai-tools/issues/3381)) ([692ff38](https://github.com/yschimke/compose-ai-tools/commit/692ff381cce6b9c97739ba158d7342accb06a3a7))


### Bug Fixes

* **serve:** re-enter the theme prefetch, and give Busy a ceiling ([#3382](https://github.com/yschimke/compose-ai-tools/issues/3382)) ([17dd843](https://github.com/yschimke/compose-ai-tools/commit/17dd843a39a8e2890d8645cf0419fbeaf35d4c3d))

## [0.19.39](https://github.com/yschimke/compose-ai-tools/compare/v0.19.38...v0.19.39) (2026-08-05)


### Features

* **serve:** embed the render in the prefilled issue body instead of only linking it ([#3377](https://github.com/yschimke/compose-ai-tools/issues/3377)) ([1e94d16](https://github.com/yschimke/compose-ai-tools/commit/1e94d1619f85090b363ca5ddd39eb1044db8f049))
* **serve:** link the Figma node a preview is specified by, when the catalog names one ([#3366](https://github.com/yschimke/compose-ai-tools/issues/3366)) ([6424371](https://github.com/yschimke/compose-ai-tools/commit/642437190ab1b689cff33fc2e65d9e50b07e6434))
* **serve:** put every page selection in the URL ([#3371](https://github.com/yschimke/compose-ai-tools/issues/3371)) ([7245e55](https://github.com/yschimke/compose-ai-tools/commit/7245e55a9644593c504dddb45dcbb018f4bef4c5))
* **serve:** report prefetch rate, time split and observed batch width on /status ([#3373](https://github.com/yschimke/compose-ai-tools/issues/3373)) ([27f5700](https://github.com/yschimke/compose-ai-tools/commit/27f57003e548b8acf8aa589de89f4a9e8ffe39c7))


### Bug Fixes

* correct the theme-optimizer prefetch stats ([#3376](https://github.com/yschimke/compose-ai-tools/issues/3376)) ([e7db9ae](https://github.com/yschimke/compose-ai-tools/commit/e7db9ae3ff953692336aeb626dbf455efb4235ec))
* count only fresh renders as optimizer production ([#3379](https://github.com/yschimke/compose-ai-tools/issues/3379)) ([2213b69](https://github.com/yschimke/compose-ai-tools/commit/2213b690841d5450419df1f5ebcfc8ee4387d55f))
* **figma-svg:** drop retired subcomposition slots from the export ([#3367](https://github.com/yschimke/compose-ai-tools/issues/3367)) ([e426c77](https://github.com/yschimke/compose-ai-tools/commit/e426c776e1650216e3776d85968af734bc51c23d))
* **serve:** keep a Themes-tab specimen out of the theme override ([#3369](https://github.com/yschimke/compose-ai-tools/issues/3369)) ([f890511](https://github.com/yschimke/compose-ai-tools/commit/f89051198bf7c212c77ee5e320d21456f1820ead))
* **serve:** make the viewer's lane and the grid's background survive the URL round trip ([#3372](https://github.com/yschimke/compose-ai-tools/issues/3372)) ([9fe2a8b](https://github.com/yschimke/compose-ai-tools/commit/9fe2a8b29b321fe46c826c5ada83b1dd4630bfb5))
* **serve:** offer Wear watch shapes, not Pixel phones, for a Wear screen ([#3370](https://github.com/yschimke/compose-ai-tools/issues/3370)) ([bc102fa](https://github.com/yschimke/compose-ai-tools/commit/bc102fa93da380156066c6d82b40295a13396a5d))
* **serve:** overlay the whole Compose Multiplatform graph on the daemon parent ([#3378](https://github.com/yschimke/compose-ai-tools/issues/3378)) ([016565b](https://github.com/yschimke/compose-ai-tools/commit/016565b6968f9177938d6ad77a2a91b12e514385))
* **serve:** stop caching signed-in pages, and slide the GitHub session ([#3375](https://github.com/yschimke/compose-ai-tools/issues/3375)) ([c40e0b9](https://github.com/yschimke/compose-ai-tools/commit/c40e0b99706ed2dc88ad6221507f54971c2922b6))

## [0.19.38](https://github.com/yschimke/compose-ai-tools/compare/v0.19.37...v0.19.38) (2026-08-05)


### Features

* **serve:** file a preview bug from the viewer, with a link and a pasteable screenshot ([#3357](https://github.com/yschimke/compose-ai-tools/issues/3357)) ([1469755](https://github.com/yschimke/compose-ai-tools/commit/146975520f6b4f9f1df15734543f57c78403d526))


### Bug Fixes

* **figma-svg:** write an off-frame raster at its own size, not the frame crop ([#3364](https://github.com/yschimke/compose-ai-tools/issues/3364)) ([7ca39cf](https://github.com/yschimke/compose-ai-tools/commit/7ca39cf1d20869e2fbb7b2053eb5af55a65fc585))
* **gradle-plugin:** pack desktop classes, not the android compilation ([#3356](https://github.com/yschimke/compose-ai-tools/issues/3356)) ([d428231](https://github.com/yschimke/compose-ai-tools/commit/d428231c3b3314411a2452163d591695205be0e4))
* **serve:** charge leased burst replicas as foreground seats ([#3355](https://github.com/yschimke/compose-ai-tools/issues/3355)) ([27caacf](https://github.com/yschimke/compose-ai-tools/commit/27caacfd84825db55c8056d75d7cc47382cf46c3))
* **vscode:** keep elided composition spans inspectable in the Performance tab ([#3353](https://github.com/yschimke/compose-ai-tools/issues/3353)) ([04ece5a](https://github.com/yschimke/compose-ai-tools/commit/04ece5a08fce4ffc9a7715480072048ffe2cc74b))


### Performance Improvements

* **serve:** prefetch themes in per-preview batches through the replica pool ([#3363](https://github.com/yschimke/compose-ai-tools/issues/3363)) ([400989e](https://github.com/yschimke/compose-ai-tools/commit/400989e590db97ddbdcebc04a97795acec1b6fe6))

## [0.19.37](https://github.com/yschimke/compose-ai-tools/compare/v0.19.36...v0.19.37) (2026-08-05)


### Features

* **daemon:** trace composition composable-by-composable into render/trace ([#3352](https://github.com/yschimke/compose-ai-tools/issues/3352)) ([c78d866](https://github.com/yschimke/compose-ai-tools/commit/c78d866e642ef2727ab4f493c5084b4bcc5114fa))
* **rc-player:** apply a document's font-variation axes in the js lane ([#3348](https://github.com/yschimke/compose-ai-tools/issues/3348)) ([86be17e](https://github.com/yschimke/compose-ai-tools/commit/86be17e120b7d451a5f9edbdc471fdf81c010a05))


### Bug Fixes

* **daemon:** carry the trace origin alongside the overridden total ([#3349](https://github.com/yschimke/compose-ai-tools/issues/3349)) ([204cef0](https://github.com/yschimke/compose-ai-tools/commit/204cef02f797e9b8c1128f8921fa3532ebd737fd))
* **daemon:** report complete trace bounds past the span cap and drop delta fields from snapshots ([#3346](https://github.com/yschimke/compose-ai-tools/issues/3346)) ([d96ce9e](https://github.com/yschimke/compose-ai-tools/commit/d96ce9ee6020f10be14a1e485ac889d72521c1c9))
* **gradle-plugin:** resolve the desktop bundle classpath lazily ([#3351](https://github.com/yschimke/compose-ai-tools/issues/3351)) ([6835814](https://github.com/yschimke/compose-ai-tools/commit/68358143085f9215de6c6c85922bbc9d51d23814))
* **serve:** let the theme optimizer keep its turn while the server is quiet ([#3347](https://github.com/yschimke/compose-ai-tools/issues/3347)) ([33a26be](https://github.com/yschimke/compose-ai-tools/commit/33a26bedc739b22db6218131acc84bfcff1283a6))

## [0.19.36](https://github.com/yschimke/compose-ai-tools/compare/v0.19.35...v0.19.36) (2026-08-05)


### Features

* **daemon:** give render/trace real phase spans and reach recomposition from ordinary renders ([#3343](https://github.com/yschimke/compose-ai-tools/issues/3343)) ([5d4c407](https://github.com/yschimke/compose-ai-tools/commit/5d4c407eed2d284e550aec64189d0e628a774cdc))
* **design-catalog-remote-m3:** add typeface and font-variation specimens ([#3329](https://github.com/yschimke/compose-ai-tools/issues/3329)) ([bc38d93](https://github.com/yschimke/compose-ai-tools/commit/bc38d9313e65721eef754183e77dbe3e14be34bb))
* **fonts:** fetch a family's real variable font file, not a baked instance ([#3339](https://github.com/yschimke/compose-ai-tools/issues/3339)) ([98d6098](https://github.com/yschimke/compose-ai-tools/commit/98d6098c20318b5980f47866ed8c20f442fda2a2))
* **rc-player-compose:** resolve the default face by name and apply font axes ([#3334](https://github.com/yschimke/compose-ai-tools/issues/3334)) ([4afba97](https://github.com/yschimke/compose-ai-tools/commit/4afba97c8655688bfca1800535a62a33a51782a1))
* **rc-player-jvm:** apply a document's font-variation axes ([#3336](https://github.com/yschimke/compose-ai-tools/issues/3336)) ([51dab43](https://github.com/yschimke/compose-ai-tools/commit/51dab432da292b3064743a110170e3f6eb0e59e9))
* **rc-player:** trace the CMP players with androidx.tracing 2 and profile four documents ([#3341](https://github.com/yschimke/compose-ai-tools/issues/3341)) ([a015ed7](https://github.com/yschimke/compose-ai-tools/commit/a015ed71ffd1314b6a33ec37ca4d566a6a37ae6d))
* **remotecompose:** serve google: font families to the view player ([#3335](https://github.com/yschimke/compose-ai-tools/issues/3335)) ([27ea28c](https://github.com/yschimke/compose-ai-tools/commit/27ea28c1043b2758e3e206f8c98b4e0202cd9762))
* **serve:** give the preview server room to breathe and cards a real hover ([#3333](https://github.com/yschimke/compose-ai-tools/issues/3333)) ([42654cb](https://github.com/yschimke/compose-ai-tools/commit/42654cb4797e820b1e953e9ee36f99c617234684))
* **serve:** report playground health on /status.json ([#3330](https://github.com/yschimke/compose-ai-tools/issues/3330)) ([aec17a2](https://github.com/yschimke/compose-ai-tools/commit/aec17a2cffff8f4eafd80425c102dace6a0fb9d3))


### Bug Fixes

* **cli:** stream per-preview bundles out of bundle split instead of holding them all ([#3337](https://github.com/yschimke/compose-ai-tools/issues/3337)) ([03ecb67](https://github.com/yschimke/compose-ai-tools/commit/03ecb67993ff014ab379d352d8d7694358a01274))
* **daemon:** keep render/trace aggregates complete and ordinary-render recomposition in snapshot mode ([#3344](https://github.com/yschimke/compose-ai-tools/issues/3344)) ([a253e9c](https://github.com/yschimke/compose-ai-tools/commit/a253e9c2f758721bed78d63e1a1368cc4a962dd8))
* **serve:** render a cold-id theme request instead of abandoning it ([#3345](https://github.com/yschimke/compose-ai-tools/issues/3345)) ([b6e1fc3](https://github.com/yschimke/compose-ai-tools/commit/b6e1fc336859ad65683cd3e5d03fda2061ddf07f))

## [0.19.35](https://github.com/yschimke/compose-ai-tools/compare/v0.19.34...v0.19.35) (2026-08-05)


### Features

* **rc-player-jvm:** download google: font families for the cmp-jvm lane ([#3327](https://github.com/yschimke/compose-ai-tools/issues/3327)) ([09846aa](https://github.com/yschimke/compose-ai-tools/commit/09846aa1514273147f1cc60e8932cd26e45ff039))
* **serve:** make the playground deployable on preview.coo.ee ([#3320](https://github.com/yschimke/compose-ai-tools/issues/3320)) ([438ab8c](https://github.com/yschimke/compose-ai-tools/commit/438ab8ca1b0f4958a724a32127346584ccc4321e))


### Bug Fixes

* **android:** serialize the native-runtime cache lock within one JVM ([#3315](https://github.com/yschimke/compose-ai-tools/issues/3315)) ([c79f792](https://github.com/yschimke/compose-ai-tools/commit/c79f79280dbd198fdf3648bbadc7f241e89d3d3f))
* **figma-svg:** read FontFamily.Default as an unstated family ([#3319](https://github.com/yschimke/compose-ai-tools/issues/3319)) ([cf0710c](https://github.com/yschimke/compose-ai-tools/commit/cf0710cc8d2cbe7e419fc361de01c1754c44905f))
* **gradle-plugin:** require a recognised merge-blame schema before pruning ([#3314](https://github.com/yschimke/compose-ai-tools/issues/3314)) ([2ea2f4c](https://github.com/yschimke/compose-ai-tools/commit/2ea2f4c7cf3703cebfd87fa6fa6a09595fb165b5))
* **renderer:** keep smallestScreenWidthDp in step with the preview viewport ([#3312](https://github.com/yschimke/compose-ai-tools/issues/3312)) ([45e2981](https://github.com/yschimke/compose-ai-tools/commit/45e298130da0f2ee5c8d589312c0cf216ffc2afe))
* **serve:** hide device overrides for component previews ([#3303](https://github.com/yschimke/compose-ai-tools/issues/3303)) ([54187bc](https://github.com/yschimke/compose-ai-tools/commit/54187bc7d252f113fcdcec02c239381bcb8e5b80))
* **serve:** keep live-seat headroom for streams, not render pools ([#3326](https://github.com/yschimke/compose-ai-tools/issues/3326)) ([9ec0102](https://github.com/yschimke/compose-ai-tools/commit/9ec0102d4cadb9493378830b4698d900359fb581))
* **serve:** make the playground repo gate visibility-aware ([#3318](https://github.com/yschimke/compose-ai-tools/issues/3318)) ([19c92aa](https://github.com/yschimke/compose-ai-tools/commit/19c92aa90201c8fa174cef7492d38794e6c7aec5))
* **serve:** read the compile subprocess output under its own lock ([#3316](https://github.com/yschimke/compose-ai-tools/issues/3316)) ([21e495c](https://github.com/yschimke/compose-ai-tools/commit/21e495c995a6f51651cfe5e41ac6b7da439e807d))
* **serve:** reap idle pooled daemons, budget them, and stop retrying dead previews ([#3322](https://github.com/yschimke/compose-ai-tools/issues/3322)) ([d1fe8a4](https://github.com/yschimke/compose-ai-tools/commit/d1fe8a4ada936e0c0df5872f1b2f234617e123e6))
* **serve:** record the render URL behind the viewer's blob frame ([#3317](https://github.com/yschimke/compose-ai-tools/issues/3317)) ([c00b205](https://github.com/yschimke/compose-ai-tools/commit/c00b20528d0c4891088d79ade3c1fe93ba7cc970))
* **serve:** require write access for the playground repo gate ([#3313](https://github.com/yschimke/compose-ai-tools/issues/3313)) ([ae29d34](https://github.com/yschimke/compose-ai-tools/commit/ae29d34a11cbbd5fd79ee3e8243ad29f13071bb0))
* **serve:** stop asking every visitor for the repo OAuth scope ([#3325](https://github.com/yschimke/compose-ai-tools/issues/3325)) ([f79cd20](https://github.com/yschimke/compose-ai-tools/commit/f79cd209f445377d1e617e98c66ffb00c7713d03))

## [0.19.34](https://github.com/yschimke/compose-ai-tools/compare/v0.19.33...v0.19.34) (2026-08-04)


### Features

* **serve:** publish Home Assistant and Thunderbird catalogs ([#3304](https://github.com/yschimke/compose-ai-tools/issues/3304)) ([e292122](https://github.com/yschimke/compose-ai-tools/commit/e2921223836eebf99f68cbf99c87a6ae45c3eb90))


### Bug Fixes

* **serve:** clarify themed preview loading ([#3307](https://github.com/yschimke/compose-ai-tools/issues/3307)) ([b0e616f](https://github.com/yschimke/compose-ai-tools/commit/b0e616fff25a92d711ff57ec56463074dfe03a75))
* **serve:** normalize Gradle source paths ([#3310](https://github.com/yschimke/compose-ai-tools/issues/3310)) ([52fb54b](https://github.com/yschimke/compose-ai-tools/commit/52fb54ba9d754842ba39e7aa1db92d53e942fbd0))
* **serve:** only badge untrusted catalogs ([#3305](https://github.com/yschimke/compose-ai-tools/issues/3305)) ([e75c438](https://github.com/yschimke/compose-ai-tools/commit/e75c43854cf201112bd232a6a236276d0db69584))

## [0.19.33](https://github.com/yschimke/compose-ai-tools/compare/v0.19.32...v0.19.33) (2026-08-04)


### Features

* **serve:** show catalog build metadata on status ([#3302](https://github.com/yschimke/compose-ai-tools/issues/3302)) ([a7166dc](https://github.com/yschimke/compose-ai-tools/commit/a7166dcf4bfa3bbe34f69059b69a03df38b02c0e))


### Bug Fixes

* **android:** share Robolectric native runtime extraction ([#3296](https://github.com/yschimke/compose-ai-tools/issues/3296)) ([8eed4ae](https://github.com/yschimke/compose-ai-tools/commit/8eed4ae364c8efb5fff2839fd0f73ef71e78fd0f))
* **daemon-android:** route preview parameters from bundles ([#3293](https://github.com/yschimke/compose-ai-tools/issues/3293)) ([987d71c](https://github.com/yschimke/compose-ai-tools/commit/987d71cbf262dc272ee2aec89be71de60641d94e))
* **gradle-plugin:** distinguish unavailable resource ownership ([#3299](https://github.com/yschimke/compose-ai-tools/issues/3299)) ([ab12b11](https://github.com/yschimke/compose-ai-tools/commit/ab12b116af27b20010078796c23740e674946bea))
* **gradle-plugin:** make resource pruning fail safe ([#3297](https://github.com/yschimke/compose-ai-tools/issues/3297)) ([87ffed1](https://github.com/yschimke/compose-ai-tools/commit/87ffed1fd86ae96acc040d56506a985c6a0ab2c2))
* **release:** keep CLI updates available ([#3292](https://github.com/yschimke/compose-ai-tools/issues/3292)) ([547673f](https://github.com/yschimke/compose-ai-tools/commit/547673f232d33c66d07a723323873a0a5e7e58d5))
* **release:** publish Maven readiness marker ([#3295](https://github.com/yschimke/compose-ai-tools/issues/3295)) ([69fa108](https://github.com/yschimke/compose-ai-tools/commit/69fa10886b2edab2c4bfeddc37f84c939dda2f3c))
* **serve:** keep themes across snapshot overrides ([#3301](https://github.com/yschimke/compose-ai-tools/issues/3301)) ([a8cc181](https://github.com/yschimke/compose-ai-tools/commit/a8cc181c7f0a70cae4de580c617c95bc46bed810))


### Performance Improvements

* **serve:** cache previews by catalog generation ([#3298](https://github.com/yschimke/compose-ai-tools/issues/3298)) ([70463de](https://github.com/yschimke/compose-ai-tools/commit/70463decad85fead8fcb183d9688df3a7b4971e1))
* **serve:** enable gentle theme optimization ([#3300](https://github.com/yschimke/compose-ai-tools/issues/3300)) ([49f8858](https://github.com/yschimke/compose-ai-tools/commit/49f88589c8a42e8badd8dbc2d9eb1486af546647))

## [0.19.32](https://github.com/yschimke/compose-ai-tools/compare/v0.19.31...v0.19.32) (2026-08-04)


### Features

* **catalog:** declare a component's breakpoints on @CatalogComponent ([#3285](https://github.com/yschimke/compose-ai-tools/issues/3285)) ([74b3822](https://github.com/yschimke/compose-ai-tools/commit/74b38227cc8203c48283b3f85cdb537622689b87))
* **wear-m3:** publish the full-screen components as a card per breakpoint ([#3288](https://github.com/yschimke/compose-ai-tools/issues/3288)) ([047d6a0](https://github.com/yschimke/compose-ai-tools/commit/047d6a03ac970eb2ce83bcd27cd5e112404c8483))


### Bug Fixes

* **serve:** humanize catalog component names ([#3291](https://github.com/yschimke/compose-ai-tools/issues/3291)) ([0cbfb46](https://github.com/yschimke/compose-ai-tools/commit/0cbfb46cd0683d6e45693d4b3aa5ae855550a09d))
* **serve:** publish supplement preview controls ([#3279](https://github.com/yschimke/compose-ai-tools/issues/3279)) ([9544c96](https://github.com/yschimke/compose-ai-tools/commit/9544c969e20aae5b8baef5e7d3be9637324e9814))
* **serve:** support shared daemon lease bursts ([#3289](https://github.com/yschimke/compose-ai-tools/issues/3289)) ([4dfdbe4](https://github.com/yschimke/compose-ai-tools/commit/4dfdbe4af71e41cc7a25dab8914d514307c505ba))

## [0.19.31](https://github.com/yschimke/compose-ai-tools/compare/v0.19.30...v0.19.31) (2026-08-04)


### Features

* **catalog:** select one breakpoint of a multipreview without splitting the @Preview ([#3282](https://github.com/yschimke/compose-ai-tools/issues/3282)) ([f1969d0](https://github.com/yschimke/compose-ai-tools/commit/f1969d0161c98c26ebe08eefd3e29f9e7e6098dc))


### Bug Fixes

* **daemon:** honour the wrap sandbox in PreviewIndex-backed resolvers ([#3283](https://github.com/yschimke/compose-ai-tools/issues/3283)) ([a844116](https://github.com/yschimke/compose-ai-tools/commit/a844116aa3d1176e1938d30508416b5c9f01dab6))

## [0.19.30](https://github.com/yschimke/compose-ai-tools/compare/v0.19.29...v0.19.30) (2026-08-04)


### Bug Fixes

* **design-artifacts:** merge annotation manifests when folding a catalog section ([#3276](https://github.com/yschimke/compose-ai-tools/issues/3276)) ([8d3d4d0](https://github.com/yschimke/compose-ai-tools/commit/8d3d4d01aa685a62d8a3161d1bc7faab2e3ba227))
* **serve:** hold a card's pixels until its themed render arrives, and show the render server ([#3274](https://github.com/yschimke/compose-ai-tools/issues/3274)) ([37234b0](https://github.com/yschimke/compose-ai-tools/commit/37234b0eb02be02392ea5000cf338bc85242d5e6))
* **wear:** measure device-less Wear previews against the watch screen, don't pin it ([#3278](https://github.com/yschimke/compose-ai-tools/issues/3278)) ([6e23440](https://github.com/yschimke/compose-ai-tools/commit/6e23440a1b05b421d47f3e13b2daabf756a2430b))

## [0.19.29](https://github.com/yschimke/compose-ai-tools/compare/v0.19.28...v0.19.29) (2026-08-04)


### Bug Fixes

* **bundle:** keep sibling-module drawables out of the resource prune ([#3269](https://github.com/yschimke/compose-ai-tools/issues/3269)) ([ce30b50](https://github.com/yschimke/compose-ai-tools/commit/ce30b50794f2bce0da595e1f25bad584e0fe0d9e))
* **catalog:** improve theme presentation ([#3268](https://github.com/yschimke/compose-ai-tools/issues/3268)) ([4822114](https://github.com/yschimke/compose-ai-tools/commit/4822114107d5313d655ee3514319f64d2f9ad2b1))
* **serve:** close the daemon session that opens after its host was closed ([#3272](https://github.com/yschimke/compose-ai-tools/issues/3272)) ([5852b7f](https://github.com/yschimke/compose-ai-tools/commit/5852b7f2f3f4382ef24426c45be45fcc90250966))


### Performance Improvements

* **serve:** open a catalog's daemon on first use, not at registration ([#3270](https://github.com/yschimke/compose-ai-tools/issues/3270)) ([495d602](https://github.com/yschimke/compose-ai-tools/commit/495d602fa782ae84432536f3f1fee810252b86c1))

## [0.19.28](https://github.com/yschimke/compose-ai-tools/compare/v0.19.27...v0.19.28) (2026-08-04)


### Features

* **design-artifacts:** give an extra-module render its own live lane ([#3264](https://github.com/yschimke/compose-ai-tools/issues/3264)) ([1784e06](https://github.com/yschimke/compose-ai-tools/commit/1784e06ca8f3589ecef9e82d5d84081c0bcf0810))


### Bug Fixes

* export the resting corner of a wrapped Wear M3 button shape ([#3262](https://github.com/yschimke/compose-ai-tools/issues/3262)) ([74b8a9a](https://github.com/yschimke/compose-ai-tools/commit/74b8a9afa066f77fcc49e59238f4ed5286d385f9))
* **serve:** revalidate stable CMP Wasm assets ([#3260](https://github.com/yschimke/compose-ai-tools/issues/3260)) ([ba7b73e](https://github.com/yschimke/compose-ai-tools/commit/ba7b73e071e703132f268de5ca18c5e3f5d4ae3e))


### Performance Improvements

* **serve:** warm a catalog's daemon on arrival, not at boot ([#3258](https://github.com/yschimke/compose-ai-tools/issues/3258)) ([2602842](https://github.com/yschimke/compose-ai-tools/commit/26028429a9ac5e1c79506a1be9b094e6d5c89ef4))

## [0.19.27](https://github.com/yschimke/compose-ai-tools/compare/v0.19.26...v0.19.27) (2026-08-04)


### Features

* decode alpha16 modifier draw content ([#3245](https://github.com/yschimke/compose-ai-tools/issues/3245)) ([1098784](https://github.com/yschimke/compose-ai-tools/commit/1098784223f75c958a0b30ab2b944df69ec345c5))
* **design-artifacts:** publish reference-side annotations with the references ([#3252](https://github.com/yschimke/compose-ai-tools/issues/3252)) ([36878e6](https://github.com/yschimke/compose-ai-tools/commit/36878e6116310359952f21ca8305de135965a06b))


### Bug Fixes

* export structural SVG from RC-JVM ([#3253](https://github.com/yschimke/compose-ai-tools/issues/3253)) ([0b60edb](https://github.com/yschimke/compose-ai-tools/commit/0b60edb66d1f18da789e99c6774a6feb2c5726a9))


### Performance Improvements

* **serve:** render off-screen cards' themed pixels on scroll, not up front ([#3254](https://github.com/yschimke/compose-ai-tools/issues/3254)) ([135fa55](https://github.com/yschimke/compose-ai-tools/commit/135fa55ec2639939c7b7a77c05bbd220f65e66c7))

## [0.19.26](https://github.com/yschimke/compose-ai-tools/compare/v0.19.25...v0.19.26) (2026-08-04)


### Features

* implement alpha16 ComponentValue in CMP player ([#3244](https://github.com/yschimke/compose-ai-tools/issues/3244)) ([8031e81](https://github.com/yschimke/compose-ai-tools/commit/8031e81213ec839ddea071a13f506e07858bd1de))
* **serve:** keep a catalog's session alive while a visitor is reading it ([#3243](https://github.com/yschimke/compose-ai-tools/issues/3243)) ([a6946fa](https://github.com/yschimke/compose-ai-tools/commit/a6946faaf6c32c2f9a59062bd9e5bc1745a5058d))
* **serve:** typography and layout annotation layers on the compare page ([#3242](https://github.com/yschimke/compose-ai-tools/issues/3242)) ([1f674ec](https://github.com/yschimke/compose-ai-tools/commit/1f674eceab55e722c5174821492009738065013f))


### Bug Fixes

* **design-artifacts:** don't publish a light reference against a dark sticker ([#3238](https://github.com/yschimke/compose-ai-tools/issues/3238)) ([daf6800](https://github.com/yschimke/compose-ai-tools/commit/daf68000c846a8be9d8522896a2e1e9f62658c85))
* **serve:** count only real seat demand as a refusal ([#3235](https://github.com/yschimke/compose-ai-tools/issues/3235)) ([000df00](https://github.com/yschimke/compose-ai-tools/commit/000df007fe0b211844c5d997f356418616034147))
* **serve:** resolve Pocket Casts' eventhorizon from a8c-libs ([#3237](https://github.com/yschimke/compose-ai-tools/issues/3237)) ([74004f9](https://github.com/yschimke/compose-ai-tools/commit/74004f923e72323e3075d2a126063ca9c7bea96b))


### Performance Improvements

* **serve:** prebake catalog grid thumbnails ([#3240](https://github.com/yschimke/compose-ai-tools/issues/3240)) ([7a3ff5d](https://github.com/yschimke/compose-ai-tools/commit/7a3ff5dd3cb89bbcbb5df662585cca463ed5e047))

## [0.19.25](https://github.com/yschimke/compose-ai-tools/compare/v0.19.24...v0.19.25) (2026-08-03)


### Features

* **rc:** Add CMP Wasm Remote Compose player ([#3201](https://github.com/yschimke/compose-ai-tools/issues/3201)) ([9bb93d9](https://github.com/yschimke/compose-ai-tools/commit/9bb93d9e12c9d13565ba4b35f1342aace1f48006))
* **serve:** count live-seat refusals on status ([#3233](https://github.com/yschimke/compose-ai-tools/issues/3233)) ([3e2ad66](https://github.com/yschimke/compose-ai-tools/commit/3e2ad66f459c2349bbccc8b099ef71b2e2eb3c9c))
* **serve:** grant two theme-render bursts instead of one ([#3231](https://github.com/yschimke/compose-ai-tools/issues/3231)) ([8f55512](https://github.com/yschimke/compose-ai-tools/commit/8f55512bcfa97a26f3f8acac290d5b80f4077601))


### Bug Fixes

* **samples:** Wear device dp is per-density, not panel px / 2 ([#3228](https://github.com/yschimke/compose-ai-tools/issues/3228)) ([3da4d14](https://github.com/yschimke/compose-ai-tools/commit/3da4d14556ee393a455f1d4a77eb5f8a5e013525))


### Performance Improvements

* **serve:** route snapshot renders back to the shared daemon ([#3232](https://github.com/yschimke/compose-ai-tools/issues/3232)) ([39322d9](https://github.com/yschimke/compose-ai-tools/commit/39322d9529567ad29fee3654fcf5db4e5d494803))
* **serve:** serve baked pixels without entering render admission ([#3229](https://github.com/yschimke/compose-ai-tools/issues/3229)) ([8363d59](https://github.com/yschimke/compose-ai-tools/commit/8363d59d8daa5154f4b946ddd460e4104d165b24))

## [0.19.24](https://github.com/yschimke/compose-ai-tools/compare/v0.19.23...v0.19.24) (2026-08-03)


### Features

* **samples:** Wear device previews for xl_round, a custom spec device, and common large watches ([#3227](https://github.com/yschimke/compose-ai-tools/issues/3227)) ([dffd3bf](https://github.com/yschimke/compose-ai-tools/commit/dffd3bf6f381a96dd512d6af36faf18fe4b0e8ba))


### Performance Improvements

* **serve:** fill a catalog's baked vectors after it publishes ([#3226](https://github.com/yschimke/compose-ai-tools/issues/3226)) ([3dc387f](https://github.com/yschimke/compose-ai-tools/commit/3dc387f1e0ab0c22bbb6025bc475b665c4113d9b))
* **serve:** publish a catalog on its metadata, fetch its images on use ([#3224](https://github.com/yschimke/compose-ai-tools/issues/3224)) ([eecaa80](https://github.com/yschimke/compose-ai-tools/commit/eecaa80de335780cae994ddd3a5165199b851e38))

## [0.19.23](https://github.com/yschimke/compose-ai-tools/compare/v0.19.22...v0.19.23) (2026-08-03)


### Performance Improvements

* **serve:** fetch catalog assets concurrently and stop pre-rendering themes ([#3222](https://github.com/yschimke/compose-ai-tools/issues/3222)) ([d205488](https://github.com/yschimke/compose-ai-tools/commit/d20548885a2fa28d42fc8644bca9929c93bf1fa0))

## [0.19.22](https://github.com/yschimke/compose-ai-tools/compare/v0.19.21...v0.19.22) (2026-08-03)


### Features

* **serve:** paint a catalog's pages in its own design tokens ([#3208](https://github.com/yschimke/compose-ai-tools/issues/3208)) ([6c3634e](https://github.com/yschimke/compose-ai-tools/commit/6c3634eab190d8cfa19fdde615b2ad414682f8d9))


### Bug Fixes

* **serve:** park background theme optimization while catalogs load ([#3220](https://github.com/yschimke/compose-ai-tools/issues/3220)) ([6d84dbb](https://github.com/yschimke/compose-ai-tools/commit/6d84dbb12c6c44a746c111163fed48fc0630069e))

## [0.19.21](https://github.com/yschimke/compose-ai-tools/compare/v0.19.20...v0.19.21) (2026-08-03)


### Features

* **serve:** move home auth into header ([#3202](https://github.com/yschimke/compose-ai-tools/issues/3202)) ([01cff18](https://github.com/yschimke/compose-ai-tools/commit/01cff1829a106a2059a858f1c8d6f3bf434dbd6a))
* **serve:** publish design references from design-map.json ([#3203](https://github.com/yschimke/compose-ai-tools/issues/3203)) ([0cfa127](https://github.com/yschimke/compose-ai-tools/commit/0cfa127ccd95a7d84dffa42c85c7ab34d1e87583))


### Bug Fixes

* **bundle:** preserve semantics inactivity timeout ([#3199](https://github.com/yschimke/compose-ai-tools/issues/3199)) ([2f6cda9](https://github.com/yschimke/compose-ai-tools/commit/2f6cda9e64c4ebdad6ae3aa7890f07043a8dbb85))
* **serve:** align kotlinx-io for live bundles ([#3204](https://github.com/yschimke/compose-ai-tools/issues/3204)) ([a6f1cd7](https://github.com/yschimke/compose-ai-tools/commit/a6f1cd7ca56e2c707234b8350f196c302dcf1af5))
* **serve:** optimize catalog themes while idle ([#3206](https://github.com/yschimke/compose-ai-tools/issues/3206)) ([b090b1e](https://github.com/yschimke/compose-ai-tools/commit/b090b1edd9b74b3ca3102e6fb11b4d269de812b6))
* **serve:** scope kotlinx path matching ([#3207](https://github.com/yschimke/compose-ai-tools/issues/3207)) ([d8a5149](https://github.com/yschimke/compose-ai-tools/commit/d8a51497f9e08547fd601905951046b2dab78ff5))

## [0.19.20](https://github.com/yschimke/compose-ai-tools/compare/v0.19.19...v0.19.20) (2026-08-02)


### Features

* add native format comparisons ([#3183](https://github.com/yschimke/compose-ai-tools/issues/3183)) ([6ba5bd6](https://github.com/yschimke/compose-ai-tools/commit/6ba5bd68b7d0ab815a717f249f13d22b461b7c9d))
* **preview:** improve preview server layout ([#3191](https://github.com/yschimke/compose-ai-tools/issues/3191)) ([35a1df6](https://github.com/yschimke/compose-ai-tools/commit/35a1df68ecd09de1336bd13e5a80e53c53682db5))
* **preview:** use device sizes for app screens ([#3194](https://github.com/yschimke/compose-ai-tools/issues/3194)) ([4357f4d](https://github.com/yschimke/compose-ai-tools/commit/4357f4daeb13cf54f408594a86af9a3c5cd56c56))
* **serve:** add catalog refresh control ([#3178](https://github.com/yschimke/compose-ai-tools/issues/3178)) ([f17a802](https://github.com/yschimke/compose-ai-tools/commit/f17a802ecca726ae0b9efe31c9f0776717b3e426))
* **serve:** compare previews with design references ([#3189](https://github.com/yschimke/compose-ai-tools/issues/3189)) ([ca8ebc6](https://github.com/yschimke/compose-ai-tools/commit/ca8ebc6ef914985c3905990376cdc588915501fc))
* **serve:** support tall PNG preview exports ([#3190](https://github.com/yschimke/compose-ai-tools/issues/3190)) ([5839d11](https://github.com/yschimke/compose-ai-tools/commit/5839d1102be08965f41f234924271ce977ec6599))


### Bug Fixes

* **bundle:** honor semantics render timeout ([#3198](https://github.com/yschimke/compose-ai-tools/issues/3198)) ([291a094](https://github.com/yschimke/compose-ai-tools/commit/291a0949182d7c4d8e6c99e523a37b9e48320baf))
* **figma-svg:** keep a clipped node's fill at its painted width ([#3181](https://github.com/yschimke/compose-ai-tools/issues/3181)) ([d028c8f](https://github.com/yschimke/compose-ai-tools/commit/d028c8fd8c876e9dcb576fb321881968633dd043))
* keep catalog theme in preview viewer ([#3193](https://github.com/yschimke/compose-ai-tools/issues/3193)) ([fb7e4c0](https://github.com/yschimke/compose-ai-tools/commit/fb7e4c0d8b30ce1ca917e20f774b7cb2d0834317))
* scope comparison deep-link aliases ([#3186](https://github.com/yschimke/compose-ai-tools/issues/3186)) ([14e98ba](https://github.com/yschimke/compose-ai-tools/commit/14e98ba0a0a6fa219621ae2c7b7b2435856b3607))
* **serve:** complete design reference support ([#3195](https://github.com/yschimke/compose-ai-tools/issues/3195)) ([30f0ad7](https://github.com/yschimke/compose-ai-tools/commit/30f0ad7a6536df0eb97956630050c5b5125baadd))
* **serve:** enable IR-backed live lanes ([#3192](https://github.com/yschimke/compose-ai-tools/issues/3192)) ([7e3826f](https://github.com/yschimke/compose-ai-tools/commit/7e3826ff98f32b17504ff8e5be5ef3f5dbcb0411))
* **serve:** lease and cache catalog theme renders ([#3187](https://github.com/yschimke/compose-ai-tools/issues/3187)) ([563c0c9](https://github.com/yschimke/compose-ai-tools/commit/563c0c920b0f449e7bf71060133aef8b4bd966b3))
* **serve:** parallelize catalog theme renders ([#3185](https://github.com/yschimke/compose-ai-tools/issues/3185)) ([7bb4f4a](https://github.com/yschimke/compose-ai-tools/commit/7bb4f4aefb0a25ec588c6048e41f9950bbeb63a2))
* stabilize format comparison scoring ([#3184](https://github.com/yschimke/compose-ai-tools/issues/3184)) ([f2337c8](https://github.com/yschimke/compose-ai-tools/commit/f2337c80abddcc3810bc8aba4fd27b44ccb1fe56))
* **svg:** preserve text fidelity ([#3188](https://github.com/yschimke/compose-ai-tools/issues/3188)) ([6dcff6e](https://github.com/yschimke/compose-ai-tools/commit/6dcff6e9335f8948fb9f322b0beb99d417b43a8a))

## [0.19.19](https://github.com/yschimke/compose-ai-tools/compare/v0.19.18...v0.19.19) (2026-08-02)


### Features

* **serve:** show loading state while previews rerender ([#3161](https://github.com/yschimke/compose-ai-tools/issues/3161)) ([8c079ce](https://github.com/yschimke/compose-ai-tools/commit/8c079cef81965ca7ca47d7f7195b4eed6afaaaf3))


### Bug Fixes

* **catalog:** avoid refolding same-function axes ([#3164](https://github.com/yschimke/compose-ai-tools/issues/3164)) ([43f1956](https://github.com/yschimke/compose-ai-tools/commit/43f1956e814bbfc70a8220ef758a89e6a6b94768))
* **catalog:** default Wear device breakpoints ([#3172](https://github.com/yschimke/compose-ai-tools/issues/3172)) ([d8c9bb1](https://github.com/yschimke/compose-ai-tools/commit/d8c9bb1f73f4d7b971b0d7e9d51ccc70cb5895e8))
* **ci:** shard VS Code extension e2e ([#3174](https://github.com/yschimke/compose-ai-tools/issues/3174)) ([9dd991e](https://github.com/yschimke/compose-ai-tools/commit/9dd991ebb63dd97ffe2cf7b03f66d668e5f56691))
* **design-artifacts:** preserve lazy SVG blobs ([#3176](https://github.com/yschimke/compose-ai-tools/issues/3176)) ([5003c80](https://github.com/yschimke/compose-ai-tools/commit/5003c803dc235ab49140515e872336970dc8ddb2))
* **figma-svg:** clip a lookahead scroll container to its rendered viewport ([#3180](https://github.com/yschimke/compose-ai-tools/issues/3180)) ([a6f974a](https://github.com/yschimke/compose-ai-tools/commit/a6f974a3426880f390cbb14ede791e86fe71c136))
* **figma-svg:** remove orphaned raster references ([#3167](https://github.com/yschimke/compose-ai-tools/issues/3167)) ([75930eb](https://github.com/yschimke/compose-ai-tools/commit/75930eb2bc3e500634e7d4fa6ca0149bf94295c2))
* preserve Wear TimePicker SVG fidelity ([#3163](https://github.com/yschimke/compose-ai-tools/issues/3163)) ([910d2a8](https://github.com/yschimke/compose-ai-tools/commit/910d2a8c90921b78f94b7ab01578d2c4edfa4c1c))
* **rc-embedded:** match rounded clip density ([#3162](https://github.com/yschimke/compose-ai-tools/issues/3162)) ([f8a2d6c](https://github.com/yschimke/compose-ai-tools/commit/f8a2d6c597c69c220fa5f4385315bbcb0efcaccc))
* **renderer:** stabilize View-backed animated previews ([#3170](https://github.com/yschimke/compose-ai-tools/issues/3170)) ([205c8b6](https://github.com/yschimke/compose-ai-tools/commit/205c8b692153422e59fa4b3ffbc904ebbb1ff167))
* **serve:** clear cancelled render status ([#3171](https://github.com/yschimke/compose-ai-tools/issues/3171)) ([70f206b](https://github.com/yschimke/compose-ai-tools/commit/70f206bf9b77371b43e71c94f5fdabfa7aec8bd0))
* **serve:** explain disabled playground on preview hosts ([#3166](https://github.com/yschimke/compose-ai-tools/issues/3166)) ([3527605](https://github.com/yschimke/compose-ai-tools/commit/3527605093f2c558d30052dcfd8f2f7a8d108ea1))
* **serve:** prioritize visible theme renders ([#3165](https://github.com/yschimke/compose-ai-tools/issues/3165)) ([40a9b84](https://github.com/yschimke/compose-ai-tools/commit/40a9b84b3d914ad238122f98c5192a9d967c04fb))
* **serve:** require repo access for playground ([#3173](https://github.com/yschimke/compose-ai-tools/issues/3173)) ([415153c](https://github.com/yschimke/compose-ai-tools/commit/415153c3521e05062c9c0bc301cdce313ad092e5))
* **theme:** resolve bundle compose resources ([#3169](https://github.com/yschimke/compose-ai-tools/issues/3169)) ([bf200cd](https://github.com/yschimke/compose-ai-tools/commit/bf200cdb977ed30e39f65e735771f579d33a9a84))

## [0.19.18](https://github.com/yschimke/compose-ai-tools/compare/v0.19.17...v0.19.18) (2026-08-02)


### Bug Fixes

* **catalog:** pair a breakpoint sticker with its own render ([#2883](https://github.com/yschimke/compose-ai-tools/issues/2883)) ([#3155](https://github.com/yschimke/compose-ai-tools/issues/3155)) ([9cf3adc](https://github.com/yschimke/compose-ai-tools/commit/9cf3adc607dcae1a172aed76979981b5b74b976f))
* **ci:** pin the JetStream XR consumer patch to our androidx.xr.compose ([#3152](https://github.com/yschimke/compose-ai-tools/issues/3152)) ([24634b9](https://github.com/yschimke/compose-ai-tools/commit/24634b92fd851aea28f7d5b1d782d9f77bf96788))
* **daemon:** resolve a @Preview device to its own frame ([#2615](https://github.com/yschimke/compose-ai-tools/issues/2615)) ([#3151](https://github.com/yschimke/compose-ai-tools/issues/3151)) ([4a7430c](https://github.com/yschimke/compose-ai-tools/commit/4a7430c860dd39f676bcfeeb244a69128e0c39ea))
* **daemon:** size a device frame from the catalog on the live lane too ([#3153](https://github.com/yschimke/compose-ai-tools/issues/3153)) ([98003e1](https://github.com/yschimke/compose-ai-tools/commit/98003e15315bd8449da5a39cbe47c787b6044f2f))
* **serve:** always register the /wasm/ route ([#3150](https://github.com/yschimke/compose-ai-tools/issues/3150)) ([c131f95](https://github.com/yschimke/compose-ai-tools/commit/c131f956d7e8b18ae5c495195b8e860aa02be41c))

## [0.19.17](https://github.com/yschimke/compose-ai-tools/compare/v0.19.16...v0.19.17) (2026-08-01)


### Features

* **serve:** persist preview engagement ([#3136](https://github.com/yschimke/compose-ai-tools/issues/3136)) ([0c93552](https://github.com/yschimke/compose-ai-tools/commit/0c9355258f549468b06a99764de90efdbe0d2dea))


### Bug Fixes

* **catalog:** preserve Wear font-scale preview axes ([#3145](https://github.com/yschimke/compose-ai-tools/issues/3145)) ([1f0f751](https://github.com/yschimke/compose-ai-tools/commit/1f0f751f940e225bbc667ef3c9e5f01ec8afa218))
* **ci:** protect release publish runs from coalescing ([#3139](https://github.com/yschimke/compose-ai-tools/issues/3139)) ([dd2c559](https://github.com/yschimke/compose-ai-tools/commit/dd2c5595af1e7786f423e2cbfce6646acdc851ed))
* **serve:** show GitHub login on preview home ([#3140](https://github.com/yschimke/compose-ai-tools/issues/3140)) ([43010c9](https://github.com/yschimke/compose-ai-tools/commit/43010c9e0a3abd8479eb807675e8be5c9228a544))

## [0.19.16](https://github.com/yschimke/compose-ai-tools/compare/v0.19.15...v0.19.16) (2026-08-01)


### Features

* **serve:** persist preview engagement ([#3136](https://github.com/yschimke/compose-ai-tools/issues/3136)) ([0c93552](https://github.com/yschimke/compose-ai-tools/commit/0c9355258f549468b06a99764de90efdbe0d2dea))


### Bug Fixes

* **ci:** protect release publish runs from coalescing ([#3139](https://github.com/yschimke/compose-ai-tools/issues/3139)) ([dd2c559](https://github.com/yschimke/compose-ai-tools/commit/dd2c5595af1e7786f423e2cbfce6646acdc851ed))
* **deps:** update gradle minor/patch ([#3134](https://github.com/yschimke/compose-ai-tools/issues/3134)) ([1217032](https://github.com/yschimke/compose-ai-tools/commit/12170320bc405b65fece92a48b54880ba2977b8c))
* **figma-svg:** clip lookahead scrolls to rendered viewport ([#3137](https://github.com/yschimke/compose-ai-tools/issues/3137)) ([8fdaee5](https://github.com/yschimke/compose-ai-tools/commit/8fdaee56bcb3a2aabbfdef5b0dfe5c89a2f41d0c))
* **figma-svg:** support Compose 1.9 applied alpha ([#3132](https://github.com/yschimke/compose-ai-tools/issues/3132)) ([0ccd709](https://github.com/yschimke/compose-ai-tools/commit/0ccd709a6710b39710dbaaaed0e353e8c446aaaf))

## [0.19.15](https://github.com/yschimke/compose-ai-tools/compare/v0.19.14...v0.19.15) (2026-08-01)


### Features

* add accessibility preview permutations ([#3126](https://github.com/yschimke/compose-ai-tools/issues/3126)) ([1a7cabd](https://github.com/yschimke/compose-ai-tools/commit/1a7cabdf3afa95a781251295098f325de5683323))
* **bundle:** Test bundle upload end to end ([#3120](https://github.com/yschimke/compose-ai-tools/issues/3120)) ([00cc3d8](https://github.com/yschimke/compose-ai-tools/commit/00cc3d80ef806242388dae526673681eb36af48d))


### Bug Fixes

* **android-renderer:** consolidate dialog frame capture ([#3125](https://github.com/yschimke/compose-ai-tools/issues/3125)) ([edc11c8](https://github.com/yschimke/compose-ai-tools/commit/edc11c87b0d7fc2130a8193109c29dccc0880129))
* **cli:** add GitHub auth for preview server ([#3121](https://github.com/yschimke/compose-ai-tools/issues/3121)) ([93f4329](https://github.com/yschimke/compose-ai-tools/commit/93f432991c09c4afd7c8806a3ba0f8afe6a7f401))
* **cli:** make preview render orchestration reliable ([#3107](https://github.com/yschimke/compose-ai-tools/issues/3107)) ([b962e2f](https://github.com/yschimke/compose-ai-tools/commit/b962e2f04e0f133619e049a4a49d03d1b7794b7f))
* **coil:** fall back to request placeholders ([#3109](https://github.com/yschimke/compose-ai-tools/issues/3109)) ([5453405](https://github.com/yschimke/compose-ai-tools/commit/5453405dac139e3442e0436b7a44e07323bcbc80))
* **daemon:** preserve wrapped resource fallbacks ([#3119](https://github.com/yschimke/compose-ai-tools/issues/3119)) ([58113c4](https://github.com/yschimke/compose-ai-tools/commit/58113c4a1b54fd4b78142448501f7b868f1af3d9))
* **figma-svg:** isolate preview variant artifacts ([#3108](https://github.com/yschimke/compose-ai-tools/issues/3108)) ([55664e7](https://github.com/yschimke/compose-ai-tools/commit/55664e77c6650dacc0a06e703a30fb43ea3d33d0))
* **figma-svg:** preserve applied Wear graphics-layer alpha ([#3130](https://github.com/yschimke/compose-ai-tools/issues/3130)) ([2cf7891](https://github.com/yschimke/compose-ai-tools/commit/2cf7891aa3c46d98d065c97a14d46905008fbf17))
* **layout-inspector:** repair capture regressions ([#3110](https://github.com/yschimke/compose-ai-tools/issues/3110)) ([97f9853](https://github.com/yschimke/compose-ai-tools/commit/97f9853eb4e8e90caa8cc0ae039aaf70c4eaa765))
* match studio fixed preview geometry ([#3113](https://github.com/yschimke/compose-ai-tools/issues/3113)) ([afaa189](https://github.com/yschimke/compose-ai-tools/commit/afaa1899a96745d43c707f1abe9db1a92587df46))
* **serve:** bind before loading catalogs ([#3127](https://github.com/yschimke/compose-ai-tools/issues/3127)) ([23bb808](https://github.com/yschimke/compose-ai-tools/commit/23bb808ec1e9d13397f051b9d9b85ba4edffb817))

## [0.19.14](https://github.com/yschimke/compose-ai-tools/compare/v0.19.13...v0.19.14) (2026-08-01)


### Features

* **daemon-desktop:** resolve @PreviewParameter previews on the desktop daemon ([#3069](https://github.com/yschimke/compose-ai-tools/issues/3069)) ([ae59646](https://github.com/yschimke/compose-ai-tools/commit/ae5964664c55d28862313ddcd8d8a6239e6842fe))
* **daemon:** give each sandbox its own process so the pool can boot ([#3091](https://github.com/yschimke/compose-ai-tools/issues/3091)) ([e1e5035](https://github.com/yschimke/compose-ai-tools/commit/e1e503534594c43a84d593bb00bf0b05645436bd))
* **discovery:** warn when a preview installs a theme under declared theme catalogs ([#3068](https://github.com/yschimke/compose-ai-tools/issues/3068)) ([f1b430a](https://github.com/yschimke/compose-ai-tools/commit/f1b430a23ba8c98360dbf8f7ae441b15074870b8))
* **serve:** multi-file playground snippets, and settle the design doc's open questions ([#3102](https://github.com/yschimke/compose-ai-tools/issues/3102)) ([5806094](https://github.com/yschimke/compose-ai-tools/commit/5806094d745c2e5ae7ca7f82c4ba03b22a66c668))
* **serve:** run the playground compile inside the sandbox too ([#3105](https://github.com/yschimke/compose-ai-tools/issues/3105)) ([3c022df](https://github.com/yschimke/compose-ai-tools/commit/3c022df08f9e3377f579aac3bb19c6e622fc6cd7))
* **serve:** sandbox playground sessions and gate --public on a containment probe ([#3089](https://github.com/yschimke/compose-ai-tools/issues/3089)) ([e0af114](https://github.com/yschimke/compose-ai-tools/commit/e0af114072c802cf7552055868a680d6379d3348))


### Bug Fixes

* **daemon-tests:** assert the gradient export contract the exporter actually implements ([#3103](https://github.com/yschimke/compose-ai-tools/issues/3103)) ([57434f4](https://github.com/yschimke/compose-ai-tools/commit/57434f4772fceca1db9590d73aaa02eafe3866d2))
* **daemon-tests:** stop a test `fonts/` resource shadowing Robolectric's system fonts ([#3094](https://github.com/yschimke/compose-ai-tools/issues/3094)) ([5009aa1](https://github.com/yschimke/compose-ai-tools/commit/5009aa1e7617bbdf3d0b819cb8368e564f4035a1))
* **daemon:** require an explicit onExit so a forgotten override can't kill the test JVM ([#3104](https://github.com/yschimke/compose-ai-tools/issues/3104)) ([2f71a4c](https://github.com/yschimke/compose-ai-tools/commit/2f71a4c942a904954e380f5b71fd8e4ee73c7c93))
* **daemon:** restore the capture overload the forensic dump looks up reflectively ([#3071](https://github.com/yschimke/compose-ai-tools/issues/3071)) ([d82d03a](https://github.com/yschimke/compose-ai-tools/commit/d82d03ad49b8420f01b0038bc297f3b6f18dc109))
* **daemon:** stop encodeRenderPayload dropping 8 PreviewOverrides fields ([#3088](https://github.com/yschimke/compose-ai-tools/issues/3088)) ([a30b0f9](https://github.com/yschimke/compose-ai-tools/commit/a30b0f9431e5f157dcacebad4a067cdba4a8ee39))
* **daemon:** stop the Robolectric test JVM aborting mid-suite ([#3079](https://github.com/yschimke/compose-ai-tools/issues/3079)) ([a1df148](https://github.com/yschimke/compose-ai-tools/commit/a1df1483b841a2c90b1859157e3e601d213d7aba))
* **deps:** update gradle minor/patch ([#3101](https://github.com/yschimke/compose-ai-tools/issues/3101)) ([d53b097](https://github.com/yschimke/compose-ai-tools/commit/d53b0972c8a8e1cf1bc7f9f3945a05405406c3e5))
* **renderer-android:** frame dialog previews in the standalone renderer too ([#3084](https://github.com/yschimke/compose-ai-tools/issues/3084)) ([72facbd](https://github.com/yschimke/compose-ai-tools/commit/72facbde548dba8e087e91390dd0f8f5a8051af9))
* **serve:** bound concurrent playground compiles, and clamp them to the sandbox TTL ([#3106](https://github.com/yschimke/compose-ai-tools/issues/3106)) ([ad0ba4f](https://github.com/yschimke/compose-ai-tools/commit/ad0ba4fb322263dece817249548796deeb4bbe2b))

## [0.19.13](https://github.com/yschimke/compose-ai-tools/compare/v0.19.12...v0.19.13) (2026-07-31)


### Features

* **doctor:** flag unresolvable skiko native deps on CMP Desktop projects ([#3051](https://github.com/yschimke/compose-ai-tools/issues/3051)) ([ac7b0f0](https://github.com/yschimke/compose-ai-tools/commit/ac7b0f0d71393a094e6f987a84500a07c0834fa0))
* **playground:** add the Stage-1 editor page at GET /playground ([#3050](https://github.com/yschimke/compose-ai-tools/issues/3050)) ([8647ef0](https://github.com/yschimke/compose-ai-tools/commit/8647ef053219fc779a1eaf8c9348aa1fd0918106))
* **playground:** render the CMP first frame (desktop parity with Android) ([#3060](https://github.com/yschimke/compose-ai-tools/issues/3060)) ([e26e24a](https://github.com/yschimke/compose-ai-tools/commit/e26e24a74c34b90adff082fc56bed1a706013785))
* **playground:** Stage-2 live redemption at /pg/&lt;token&gt; ([#3054](https://github.com/yschimke/compose-ai-tools/issues/3054)) ([f1d1cee](https://github.com/yschimke/compose-ai-tools/commit/f1d1ceefd70eef4704b86cb1e1fbce98a53fa4d4))


### Bug Fixes

* **daemon:** capture the dialog window for Dialog / bottom-sheet previews ([#3067](https://github.com/yschimke/compose-ai-tools/issues/3067)) ([16e4e13](https://github.com/yschimke/compose-ai-tools/commit/16e4e130a6a0122d09f7468d8be2cedbd8a092e7))
* **figma-svg:** clip to the rendered box and keep text on clip-edge nodes ([#3065](https://github.com/yschimke/compose-ai-tools/issues/3065)) ([6850e73](https://github.com/yschimke/compose-ai-tools/commit/6850e738dec284597e5463fb22af862b246409ae))
* **playground:** gate the editor's mode selector and fence stale runs ([#3052](https://github.com/yschimke/compose-ai-tools/issues/3052)) ([8377eba](https://github.com/yschimke/compose-ai-tools/commit/8377ebaa8e43c0cd5b2476cc7719a9f6c5d563db))
* **playground:** redeem /pg/ on token-gated hosts, with a browser e2e ([#3066](https://github.com/yschimke/compose-ai-tools/issues/3066)) ([cc520d3](https://github.com/yschimke/compose-ai-tools/commit/cc520d303be707949515f2d8554d7f2e4dd8e3ce))
* survive a non-UTF-8 locale, and report show results from a failed render ([#3059](https://github.com/yschimke/compose-ai-tools/issues/3059)) ([b128120](https://github.com/yschimke/compose-ai-tools/commit/b128120f12938c10bdee540fe17f21616c3d199e))

## [0.19.12](https://github.com/yschimke/compose-ai-tools/compare/v0.19.11...v0.19.12) (2026-07-31)


### Features

* **playground:** render remote-compose snippets on the Android daemon → /d/&lt;id&gt; ([#3040](https://github.com/yschimke/compose-ai-tools/issues/3040)) ([9277a17](https://github.com/yschimke/compose-ai-tools/commit/9277a1772607193e9367c56b72df4d1083df2af0))
* **playground:** render the Android first frame for ANDROID-mode snippets ([#3044](https://github.com/yschimke/compose-ai-tools/issues/3044)) ([e3e78d6](https://github.com/yschimke/compose-ai-tools/commit/e3e78d60dcdfa7cbf2bcd7e6736ac313faaea7fb))
* **rc-compare:** add opt-in cmp-jvm desktop-player lane ([#3038](https://github.com/yschimke/compose-ai-tools/issues/3038)) ([315a909](https://github.com/yschimke/compose-ai-tools/commit/315a909a018abb9a26be7a2f6c37f5f810e8bcc4))
* **serve:** apply rc.* knob seeds in the cmp-jvm render ([#3035](https://github.com/yschimke/compose-ai-tools/issues/3035)) ([68cb596](https://github.com/yschimke/compose-ai-tools/commit/68cb59626e75279f72a2aaf2091b38d10f25c68e))
* **serve:** link each preview to its source file on GitHub ([#3033](https://github.com/yschimke/compose-ai-tools/issues/3033)) ([792b150](https://github.com/yschimke/compose-ai-tools/commit/792b15061146ada36745c6a52338db88c717ccc6))


### Bug Fixes

* **daemon:** resolve @PreviewParameter previews instead of failing on the parameterless lookup ([#3041](https://github.com/yschimke/compose-ai-tools/issues/3041)) ([5b28981](https://github.com/yschimke/compose-ai-tools/commit/5b289815c5735fba43f43b419125894d05f0c7b0))
* **figma-svg:** evaluate a graphics-layer block against the node's real box ([#2615](https://github.com/yschimke/compose-ai-tools/issues/2615)) ([#3046](https://github.com/yschimke/compose-ai-tools/issues/3046)) ([833cc94](https://github.com/yschimke/compose-ai-tools/commit/833cc942759832ecf7587225b62d0e47c78af815))
* **figma-svg:** export text at the size the render resolved, not sp × density × fontScale ([#3045](https://github.com/yschimke/compose-ai-tools/issues/3045)) ([d2189b5](https://github.com/yschimke/compose-ai-tools/commit/d2189b52abacdd4692f2775204115d0d4f5d24f9))
* **figma-svg:** fit a padded icon's vector to the box its painter fills ([#2853](https://github.com/yschimke/compose-ai-tools/issues/2853)) ([#3042](https://github.com/yschimke/compose-ai-tools/issues/3042)) ([e747a39](https://github.com/yschimke/compose-ai-tools/commit/e747a394a280e55247c9710e9afadabbaa7cc351))
* **figma-svg:** size the canvas from the rendered frame, not off-screen items ([#2853](https://github.com/yschimke/compose-ai-tools/issues/2853)) ([#3043](https://github.com/yschimke/compose-ai-tools/issues/3043)) ([c72dc6c](https://github.com/yschimke/compose-ai-tools/commit/c72dc6c983f4320db731d0b8db72b46ec950de63))
* **rc-embedded:** draw component chrome once, not twice ([#3037](https://github.com/yschimke/compose-ai-tools/issues/3037)) ([a53cd46](https://github.com/yschimke/compose-ai-tools/commit/a53cd46a10aef835b6eef307e1a98b676124bf32))

## [0.19.11](https://github.com/yschimke/compose-ai-tools/compare/v0.19.10...v0.19.11) (2026-07-30)


### Features

* **playground:** remote-compose data path — capture → /d/&lt;id&gt; permalink ([#3028](https://github.com/yschimke/compose-ai-tools/issues/3028)) ([bacd0f5](https://github.com/yschimke/compose-ai-tools/commit/bacd0f5ef4f3cb6f30d1963819808873421fd2c5))
* **remotecompose:** surface the captured .rc document as a fetchable data product ([#3034](https://github.com/yschimke/compose-ai-tools/issues/3034)) ([29c85ba](https://github.com/yschimke/compose-ai-tools/commit/29c85ba6f7b41a815dba6fd2e6f02cc09def43a5))
* **serve:** light up the cmp-jvm Remote Compose chip via an isolated desktop subprocess ([#3029](https://github.com/yschimke/compose-ai-tools/issues/3029)) ([0dd3447](https://github.com/yschimke/compose-ai-tools/commit/0dd3447d0f17cb1a30854e7ae3fb1c4aa37caac6))


### Bug Fixes

* **rc-embedded:** density-scale literal clip-corner radii ([#3032](https://github.com/yschimke/compose-ai-tools/issues/3032)) ([0463874](https://github.com/yschimke/compose-ai-tools/commit/04638741675964febbb5a8f5aba3cfe48b4817e4))

## [0.19.10](https://github.com/yschimke/compose-ai-tools/compare/v0.19.9...v0.19.10) (2026-07-30)


### Features

* **design-artifacts:** add a ref input to the reusable publish workflow ([#3022](https://github.com/yschimke/compose-ai-tools/issues/3022)) ([f189142](https://github.com/yschimke/compose-ai-tools/commit/f1891423711e898c639cb81b5c3800a7954e8ff2))
* **rc-embedded-jvm:** render Remote Compose documents to PNG on the desktop JVM ([#3025](https://github.com/yschimke/compose-ai-tools/issues/3025)) ([874eb17](https://github.com/yschimke/compose-ai-tools/commit/874eb172e50f13273a7278212440bd0aa1c9d5d9))
* **vscode:** navigate previews to their component source on title click ([#3018](https://github.com/yschimke/compose-ai-tools/issues/3018)) ([34e821a](https://github.com/yschimke/compose-ai-tools/commit/34e821a00d71ff3f0b8d45531043ca33c75344da))


### Bug Fixes

* **cli:** make bundle pack --with-semantics deadline an inactivity window ([#3020](https://github.com/yschimke/compose-ai-tools/issues/3020)) ([9e1eacd](https://github.com/yschimke/compose-ai-tools/commit/9e1eacd5041652b205c542f2a924233dc536d018))
* **design-artifacts:** reject an all-deferred catalog instead of rendering everything ([#3013](https://github.com/yschimke/compose-ai-tools/issues/3013)) ([c2fc252](https://github.com/yschimke/compose-ai-tools/commit/c2fc252f9ba9cb6c95c2488881ac6a141c48bf0a))
* **figma-svg:** clip children to a Modifier.clip shape ([#2852](https://github.com/yschimke/compose-ai-tools/issues/2852)) ([#3023](https://github.com/yschimke/compose-ai-tools/issues/3023)) ([ec66c29](https://github.com/yschimke/compose-ai-tools/commit/ec66c292c34505b67485b17a3c344c1f3befdf61))
* **rc-embedded:** resolve a gradient's bound colour-id stop in the embedded player ([#3019](https://github.com/yschimke/compose-ai-tools/issues/3019)) ([28f4def](https://github.com/yschimke/compose-ai-tools/commit/28f4defb4d3afbd708a6e2d5759b10a8ef59538c))

## [0.19.9](https://github.com/yschimke/compose-ai-tools/compare/v0.19.8...v0.19.9) (2026-07-30)


### Features

* **design-artifacts:** act on entry-level render priority now the serve host routes it ([#2987](https://github.com/yschimke/compose-ai-tools/issues/2987)) ([7c84f58](https://github.com/yschimke/compose-ai-tools/commit/7c84f5802080ba4eae2418c39c4139475683e716))
* **design-artifacts:** drive the per-preview-id filter from modePriority end to end ([#2980](https://github.com/yschimke/compose-ai-tools/issues/2980)) ([a51d18d](https://github.com/yschimke/compose-ai-tools/commit/a51d18dab5fcbcfd979b91b5cb0008fc4653dbee))
* **plugin:** forward preview filters to the Android/Robolectric render path ([#2994](https://github.com/yschimke/compose-ai-tools/issues/2994)) ([e77598d](https://github.com/yschimke/compose-ai-tools/commit/e77598d2c4dd5a2be132d6e2d5c612cc4ec54b20))
* **plugin:** honour @PreviewParameter row exclusions on the Robolectric render too ([#3001](https://github.com/yschimke/compose-ai-tools/issues/3001)) ([f3e605f](https://github.com/yschimke/compose-ai-tools/commit/f3e605f483abdca18e752dc1940899f460c71e8c))
* **plugin:** skip @PreviewParameter rows by label so a provider-supplied mode axis can defer ([#2992](https://github.com/yschimke/compose-ai-tools/issues/2992)) ([b730c12](https://github.com/yschimke/compose-ai-tools/commit/b730c12159943abb6758671a460d74d59e2ce752))
* **rc-embedded-jvm:** add JvmRemoteContext with a skiko bitmap decode ([#3012](https://github.com/yschimke/compose-ai-tools/issues/3012)) ([98b3838](https://github.com/yschimke/compose-ai-tools/commit/98b38381ae73b1a6e5e1dda5e1eb49dfba9d6add))
* **render:** let a module name the Android theme previews are hosted under ([#2995](https://github.com/yschimke/compose-ai-tools/issues/2995)) ([6358882](https://github.com/yschimke/compose-ai-tools/commit/63588820c65339c1f66821d57619465aa6beb0d1))
* **serve:** per-preview Remote Compose backend selector (js / java / cmp-android / cmp-jvm) ([#2999](https://github.com/yschimke/compose-ai-tools/issues/2999)) ([73506dd](https://github.com/yschimke/compose-ai-tools/commit/73506ddc5d53efef8403c14e637975bd5f30cc66))
* **serve:** playground preview-token store and REST DTOs ([#2989](https://github.com/yschimke/compose-ai-tools/issues/2989)) ([f627a2b](https://github.com/yschimke/compose-ai-tools/commit/f627a2b8171e42ef1ed93f01c1849f6983565f9d))
* **serve:** project playground diagnostics into the stock kotlin-playground errors map ([#3000](https://github.com/yschimke/compose-ai-tools/issues/3000)) ([ec77840](https://github.com/yschimke/compose-ai-tools/commit/ec778407d058a19003ccff17eb66bd1cb44b32b1))
* **serve:** resolve a catalog liveBundle into a playground compile classpath ([#3008](https://github.com/yschimke/compose-ai-tools/issues/3008)) ([b410a65](https://github.com/yschimke/compose-ai-tools/commit/b410a650fb4813e0f1de44de9b627b3d3bf8643e))
* **serve:** Stage-1 playground compile orchestrator ([#3004](https://github.com/yschimke/compose-ai-tools/issues/3004)) ([d86d19c](https://github.com/yschimke/compose-ai-tools/commit/d86d19c62172958b9dbe651db55ffe411d683f5f))
* **serve:** the playground — compile a snippet against a catalog's components ([#3010](https://github.com/yschimke/compose-ai-tools/issues/3010)) ([f56ac70](https://github.com/yschimke/compose-ai-tools/commit/f56ac70712b9d01c12faab8f2575894f3f05e154))


### Bug Fixes

* **cli:** keep a build failure's reason when it isn't a decorated Gradle cause ([#3003](https://github.com/yschimke/compose-ai-tools/issues/3003)) ([902c220](https://github.com/yschimke/compose-ai-tools/commit/902c220f8c2ab3d3d27a4ffa99fa199ccb6a80fe))
* **daemon:** degrade missing drawables read via getDrawableForDensity to a placeholder ([#2990](https://github.com/yschimke/compose-ai-tools/issues/2990)) ([6d9d700](https://github.com/yschimke/compose-ai-tools/commit/6d9d700f64c5bc7f5773c45bcea485b6bedb939d))
* **deploy:** don't abandon the config reconcile when one admin route is missing ([#2983](https://github.com/yschimke/compose-ai-tools/issues/2983)) ([9abc027](https://github.com/yschimke/compose-ai-tools/commit/9abc0272f2c9b354a28e4c84f19c928d9dbdf143))
* **design-artifacts:** defer a component's variants with it, so a mixed entry can't drop coverage ([#2991](https://github.com/yschimke/compose-ai-tools/issues/2991)) ([87ee1d2](https://github.com/yschimke/compose-ai-tools/commit/87ee1d24a82e8540fe37ef943e4b1db780ecc1ef))
* **figma-svg:** embed downloadable GoogleFont faces resolved at a non-default weight ([#2996](https://github.com/yschimke/compose-ai-tools/issues/2996)) ([c59bfad](https://github.com/yschimke/compose-ai-tools/commit/c59bfad8488a8e126c1787d2a2e6719822df31e6))
* **figma-svg:** fill showBackground across the full crop, not the thinnest child ([#2998](https://github.com/yschimke/compose-ai-tools/issues/2998)) ([32167d4](https://github.com/yschimke/compose-ai-tools/commit/32167d4512814f0bd42508bd7c33cde08b389678))
* **figma-svg:** fit a scaled vector to its drawn bounds and drop a raster under live text ([#3006](https://github.com/yschimke/compose-ai-tools/issues/3006)) ([920ac84](https://github.com/yschimke/compose-ai-tools/commit/920ac8427ad45e5bb7d147eddd15dc667c653545))
* **figma-svg:** keep a padded control's gradient ring on the inner box ([#2852](https://github.com/yschimke/compose-ai-tools/issues/2852)) ([#2997](https://github.com/yschimke/compose-ai-tools/issues/2997)) ([372fa9e](https://github.com/yschimke/compose-ai-tools/commit/372fa9ee16537bbbd0e86bf888f48754ebe1f76d))
* **plugin:** scope the render duplicate-guard coordinate map to each task's own classpath ([#3002](https://github.com/yschimke/compose-ai-tools/issues/3002)) ([eb2e4d6](https://github.com/yschimke/compose-ai-tools/commit/eb2e4d6df6cb94e95c68fa0a4aeeea0d9d249568))
* **plugin:** stop the XR render's cacheIf capturing Project ([#3007](https://github.com/yschimke/compose-ai-tools/issues/3007)) ([2c7459d](https://github.com/yschimke/compose-ai-tools/commit/2c7459deba5afe6f807b5a423d2ccd825acd9628))
* **preview-diff:** guard preview/resource removals against partial renders ([#2985](https://github.com/yschimke/compose-ai-tools/issues/2985)) ([c7047f9](https://github.com/yschimke/compose-ai-tools/commit/c7047f9818a8c28e9e3509be97af05cdca16df45))

## [0.19.8](https://github.com/yschimke/compose-ai-tools/compare/v0.19.7...v0.19.8) (2026-07-30)


### Features

* **design-artifacts:** let a spec declare a sticker-less component with capture: "none" ([#2956](https://github.com/yschimke/compose-ai-tools/issues/2956)) ([09dd981](https://github.com/yschimke/compose-ai-tools/commit/09dd981c86ae1766d4159024db6589ddc8ce29d8))
* **plugin:** per-preview-id render filter, so a deferred catalog palette skips its render ([#2973](https://github.com/yschimke/compose-ai-tools/issues/2973)) ([8a5c2df](https://github.com/yschimke/compose-ai-tools/commit/8a5c2dffb6083b6fcd728ab4954c2a1374951db0))
* **rc-embedded:** implement the canvas text seam's jvm half over skiko ([#2982](https://github.com/yschimke/compose-ai-tools/issues/2982)) ([234fa6a](https://github.com/yschimke/compose-ai-tools/commit/234fa6acf7aebe15a7cc201717e4fde3bcdd8294))
* **serve:** add /admin/groups so front-page sections are runtime config too ([#2981](https://github.com/yschimke/compose-ai-tools/issues/2981)) ([2611c9a](https://github.com/yschimke/compose-ai-tools/commit/2611c9a39fe9cbb9cec2ca409d11babab13820f0))
* **serve:** give catalog.json `deferred[]` entries a live lane ([#2979](https://github.com/yschimke/compose-ai-tools/issues/2979)) ([efd291f](https://github.com/yschimke/compose-ai-tools/commit/efd291f89b9cffc086ed2650f4310cc5ffec6802))
* **serve:** publish horologist, attribute pocketcasts to Automattic ([#2975](https://github.com/yschimke/compose-ai-tools/issues/2975)) ([3177236](https://github.com/yschimke/compose-ai-tools/commit/31772361a370e91c682eea0db59977de7fe7a597))


### Bug Fixes

* **design-artifacts:** make entry-level deferral inert until the serve host can route it ([#2972](https://github.com/yschimke/compose-ai-tools/issues/2972)) ([9357462](https://github.com/yschimke/compose-ai-tools/commit/935746294e35c102c8cad78b22e5377cf4b6e387))
* **rc-player:** resolve size-relative corner radii on MODIFIER_ROUNDED_CLIP_RECT ([#2978](https://github.com/yschimke/compose-ai-tools/issues/2978)) ([bcc48f6](https://github.com/yschimke/compose-ai-tools/commit/bcc48f630f49118bdb0d4bae620ef0f7655b502c))
* **renderer-android:** resolve coil AsyncImage during preview renders ([#2971](https://github.com/yschimke/compose-ai-tools/issues/2971)) ([e4b4392](https://github.com/yschimke/compose-ai-tools/commit/e4b43928b5277bcb1b78ab03d04755e47859525c))

## [0.19.7](https://github.com/yschimke/compose-ai-tools/compare/v0.19.6...v0.19.7) (2026-07-29)


### Features

* **design-artifacts:** opt-in embedded-player lane for rc-compare ([#2939](https://github.com/yschimke/compose-ai-tools/issues/2939)) ([473da70](https://github.com/yschimke/compose-ai-tools/commit/473da70e1317ad0e157153108d4aa46cea263701))
* **design-artifacts:** per-entry / per-axis render priority for catalog specs ([#2959](https://github.com/yschimke/compose-ai-tools/issues/2959)) ([ddf3413](https://github.com/yschimke/compose-ai-tools/commit/ddf34138fea0349b76fc4705afc776c9c77a54d2))
* **figma-svg:** export a node's own imperative draw by re-invoking it offscreen ([#2944](https://github.com/yschimke/compose-ai-tools/issues/2944)) ([eaa0729](https://github.com/yschimke/compose-ai-tools/commit/eaa0729c8215d5dbafe5eeb088bc348f6c6c9785))
* **rc-embedded:** run the player's value layer on the desktop JVM ([#2943](https://github.com/yschimke/compose-ai-tools/issues/2943)) ([26c4e29](https://github.com/yschimke/compose-ai-tools/commit/26c4e29505fc58f145f4de5e05065d99751ce020))
* **serve:** make the producer-trust store pure config with an admin API ([#2961](https://github.com/yschimke/compose-ai-tools/issues/2961)) ([aee444b](https://github.com/yschimke/compose-ai-tools/commit/aee444bf5eec16a3ff542b4877f751b69a1a7ae8))
* **serve:** publish the pocketcasts and pocketcasts-wear catalogs ([#2962](https://github.com/yschimke/compose-ai-tools/issues/2962)) ([4c502c1](https://github.com/yschimke/compose-ai-tools/commit/4c502c151893790fdc5fdf64d6daabf555539295))
* **trust:** trust yschimke/horologist design-artifacts branches ([#2953](https://github.com/yschimke/compose-ai-tools/issues/2953)) ([b896b3e](https://github.com/yschimke/compose-ai-tools/commit/b896b3e8097c85275f253dbd235a3604a79302af))


### Bug Fixes

* **rc-compare:** don't score a preview whose baked reference is blank ([#2933](https://github.com/yschimke/compose-ai-tools/issues/2933)) ([17b46be](https://github.com/yschimke/compose-ai-tools/commit/17b46bee65fe25883d2eeb30d34db123cf4cc9db))
* **rc-embedded-player:** let the composition reach idle, drop dead autoUpdate ([#2945](https://github.com/yschimke/compose-ai-tools/issues/2945)) ([5056931](https://github.com/yschimke/compose-ai-tools/commit/50569312b24c86e69b0b6ad403dd9a50c93e930d))
* **rc-embedded:** stop the guard certifying a file that can't move yet ([#2936](https://github.com/yschimke/compose-ai-tools/issues/2936)) ([62997bc](https://github.com/yschimke/compose-ai-tools/commit/62997bc224209ac3150e60e4f79cb37fdad33d75))

## [0.19.6](https://github.com/yschimke/compose-ai-tools/compare/v0.19.5...v0.19.6) (2026-07-29)


### Features

* **rc-embedded:** vendor AndroidX's embedded RC player as a third rc-compare lane ([#2929](https://github.com/yschimke/compose-ai-tools/issues/2929)) ([975061d](https://github.com/yschimke/compose-ai-tools/commit/975061d8ccbf6d4b4ad6ef5f92b6db632f1f0837))
* **rc-player:** resolve named font families and serve them from Google Fonts ([#2919](https://github.com/yschimke/compose-ai-tools/issues/2919)) ([aafa243](https://github.com/yschimke/compose-ai-tools/commit/aafa24396bb97517afe309c848c5f0d2b9e5c493))
* **serve:** show live "connecting…" on the preview badge ([#2921](https://github.com/yschimke/compose-ai-tools/issues/2921)) ([c672bdf](https://github.com/yschimke/compose-ai-tools/commit/c672bdf3ddff550fd030a1ec380c9b37f173dcb7))


### Bug Fixes

* **figma-svg:** emit brush fills and borders as real SVG gradients ([#2916](https://github.com/yschimke/compose-ai-tools/issues/2916)) ([81930cc](https://github.com/yschimke/compose-ai-tools/commit/81930cc601491d1deb9908590cec05f18fb5a4b0))
* **figma-svg:** only unwrap painters that alter nothing about the paint ([#2920](https://github.com/yschimke/compose-ai-tools/issues/2920)) ([27c1cf2](https://github.com/yschimke/compose-ai-tools/commit/27c1cf234d6bec30927c6bbb774d22613102f509))
* **figma-svg:** raster an icon a blend-mode tint draws over ([#2924](https://github.com/yschimke/compose-ai-tools/issues/2924)) ([806195d](https://github.com/yschimke/compose-ai-tools/commit/806195deb13ed36491586b594a2f72608fe874f0))
* **figma-svg:** stop squashing a clipped vector to its drawn box ([#2926](https://github.com/yschimke/compose-ai-tools/issues/2926)) ([009018b](https://github.com/yschimke/compose-ai-tools/commit/009018b71b29f8fbcab80f8d906456a7c4f9c727))
* **render:** showBackground respects the preview's night uiMode ([#2922](https://github.com/yschimke/compose-ai-tools/issues/2922)) ([79a45bd](https://github.com/yschimke/compose-ai-tools/commit/79a45bd13a053a20d50dc2cffc9247b795bf2031))
* **serve:** reject a themeProvider the catalog never declared ([#2923](https://github.com/yschimke/compose-ai-tools/issues/2923)) ([32c2055](https://github.com/yschimke/compose-ai-tools/commit/32c2055ea7f2da7993f505b75baf9f0c2e891ad9))

## [0.19.5](https://github.com/yschimke/compose-ai-tools/compare/v0.19.4...v0.19.5) (2026-07-29)


### Features

* **preview-image:** bake Google Sans Flex into the font cache ([#2912](https://github.com/yschimke/compose-ai-tools/issues/2912)) ([6c23f47](https://github.com/yschimke/compose-ai-tools/commit/6c23f47c9f49c8d0a39a41341549b937ddd158a0))
* **rc-player:** render Remote Compose with the renderer's own typefaces ([#2908](https://github.com/yschimke/compose-ai-tools/issues/2908)) ([c499d87](https://github.com/yschimke/compose-ai-tools/commit/c499d87574624ab85daac52d5ccb7a4131809ade))
* **serve:** make the published catalog set pure config ([#2897](https://github.com/yschimke/compose-ai-tools/issues/2897)) ([d8796af](https://github.com/yschimke/compose-ai-tools/commit/d8796afdafd528ac5e2781409003db5585c70247))
* **serve:** surface the lane toggles and export links in the page ([#2917](https://github.com/yschimke/compose-ai-tools/issues/2917)) ([2eb6350](https://github.com/yschimke/compose-ai-tools/commit/2eb63502e6c5d8f5ebf69e4a5df1b58b19160efc))


### Bug Fixes

* **catalog:** route untagged stickers to the light annotation ([#2911](https://github.com/yschimke/compose-ai-tools/issues/2911)) ([38ebdd7](https://github.com/yschimke/compose-ai-tools/commit/38ebdd7e9588077502e172d583ab9c330e37b293))
* **daemon:** carry themeProvider through the renderNow wire ([#2915](https://github.com/yschimke/compose-ai-tools/issues/2915)) ([c048c20](https://github.com/yschimke/compose-ai-tools/commit/c048c20ecee01d6fa144d35215db888b2c62c553))
* **daemon:** match live-preview fonts to the baked PNG ([#2909](https://github.com/yschimke/compose-ai-tools/issues/2909)) ([b9c8f97](https://github.com/yschimke/compose-ai-tools/commit/b9c8f971824e854c8524b1ffcfa26d01a7ca425e))
* **figma-svg:** embed the downloadable face the render resolved ([#2913](https://github.com/yschimke/compose-ai-tools/issues/2913)) ([da38afc](https://github.com/yschimke/compose-ai-tools/commit/da38afc5a9b2ab2758e144c5c74d3e360e2f9fab))
* **figma-svg:** read alpha from lambda-form graphicsLayer blocks ([#2914](https://github.com/yschimke/compose-ai-tools/issues/2914)) ([dc692cc](https://github.com/yschimke/compose-ai-tools/commit/dc692cc2dfb8e556356027b6dd6309d0fa64c843))
* **figma-svg:** unwrap delegating painters so Wear surfaces stay vectorised ([#2918](https://github.com/yschimke/compose-ai-tools/issues/2918)) ([d910f3d](https://github.com/yschimke/compose-ai-tools/commit/d910f3d42268db5549ca9417e135eb05ab8bd614))
* **preview-harness:** resync the Wear capsule fixture and run renderer-android in CI ([#2910](https://github.com/yschimke/compose-ai-tools/issues/2910)) ([3cfb5f1](https://github.com/yschimke/compose-ai-tools/commit/3cfb5f1cb521a4223e899244b7fd906a4ce207f1))
* **rc-player:** paint TEXT_LAYOUT (208) instead of silently dropping it ([#2905](https://github.com/yschimke/compose-ai-tools/issues/2905)) ([e42e4e2](https://github.com/yschimke/compose-ai-tools/commit/e42e4e2f4c540b21c49fe9e298eb0b1da751cfc4))

## [0.19.4](https://github.com/yschimke/compose-ai-tools/compare/v0.19.3...v0.19.4) (2026-07-28)


### Features

* **catalog:** front the compose-m3 and remote-m3 catalogs with screen heroes ([#2892](https://github.com/yschimke/compose-ai-tools/issues/2892)) ([376a983](https://github.com/yschimke/compose-ai-tools/commit/376a98392a2887f2a6d09d9bd15b93ba487866f7))
* **figma-svg:** model placeholders first-class and state-aware ([#2900](https://github.com/yschimke/compose-ai-tools/issues/2900)) ([36c9377](https://github.com/yschimke/compose-ai-tools/commit/36c9377f6a3404285a1de75b7a7befe8598a804e))
* **serve:** list every configured theme on the catalog page ([#2891](https://github.com/yschimke/compose-ai-tools/issues/2891)) ([65723f3](https://github.com/yschimke/compose-ai-tools/commit/65723f35b99aa685d40add38d291b3b690e6fc3e))
* **serve:** share generated documents via expiring permalinks ([#2893](https://github.com/yschimke/compose-ai-tools/issues/2893)) ([aca5c13](https://github.com/yschimke/compose-ai-tools/commit/aca5c13bbc34a16ad4512dd915b5ecd58b978a35))


### Bug Fixes

* **catalog:** reject GIF-only previews in spec validation ([#2887](https://github.com/yschimke/compose-ai-tools/issues/2887)) ([58dd8e9](https://github.com/yschimke/compose-ai-tools/commit/58dd8e9d1ad17d0b6f161112bbab3d1095e29105))
* **ci:** stop sticky PR comments duplicating on every run ([#2896](https://github.com/yschimke/compose-ai-tools/issues/2896)) ([b80fdba](https://github.com/yschimke/compose-ai-tools/commit/b80fdba398c37313587b598463af75ed7ded5d83))
* **figma-svg:** honor per-variant identity, preview background, text align and resource fonts ([#2894](https://github.com/yschimke/compose-ai-tools/issues/2894)) ([b40bb1b](https://github.com/yschimke/compose-ai-tools/commit/b40bb1b80319d4fe7000f2001babb9eb7647a855))
* **figma-svg:** honour graphics-layer scale in the viewport export ([#2901](https://github.com/yschimke/compose-ai-tools/issues/2901)) ([7896762](https://github.com/yschimke/compose-ai-tools/commit/78967623f1a8c8464b9e25fe0f0ff44577c9170b))
* **lottie:** settle each swept APNG frame before capturing ([#2888](https://github.com/yschimke/compose-ai-tools/issues/2888)) ([7e582cc](https://github.com/yschimke/compose-ai-tools/commit/7e582cc9dd4cca438ab33e4d6a71a6bb375f52df))
* **wear-catalog:** render the TimeText status strip on screen previews ([#2889](https://github.com/yschimke/compose-ai-tools/issues/2889)) ([44820e9](https://github.com/yschimke/compose-ai-tools/commit/44820e94c4029c58306938cb4a7eca855016e507))
* **wear-widget:** paint the widget fill as the container background, not inside content ([#2895](https://github.com/yschimke/compose-ai-tools/issues/2895)) ([715ad42](https://github.com/yschimke/compose-ai-tools/commit/715ad42b5c9f84cbeeb877ebcebb6ef31b6a4cdc))

## [0.19.3](https://github.com/yschimke/compose-ai-tools/compare/v0.19.2...v0.19.3) (2026-07-28)


### Features

* **serve:** add page-aware link unfurling ([#2874](https://github.com/yschimke/compose-ai-tools/issues/2874)) ([125f4c8](https://github.com/yschimke/compose-ai-tools/commit/125f4c8c436326471c930937a4111f2ef406104e))
* **serve:** register Jetcaster Wear catalog ([#2882](https://github.com/yschimke/compose-ai-tools/issues/2882)) ([b47ad01](https://github.com/yschimke/compose-ai-tools/commit/b47ad01b22d1f36296a03be85846252cc1e7008b))


### Bug Fixes

* **bundle:** render Wear theme catalog semantics ([#2876](https://github.com/yschimke/compose-ai-tools/issues/2876)) ([cea1294](https://github.com/yschimke/compose-ai-tools/commit/cea12940f06a469f69e3cdf85a663e155f49fdfe))
* **catalog:** preserve declared Wear breakpoints ([#2875](https://github.com/yschimke/compose-ai-tools/issues/2875)) ([3ac3059](https://github.com/yschimke/compose-ai-tools/commit/3ac3059b8cf4d78ce965d798b2b36b19d092f617))
* **semantics:** support multiple Compose roots ([#2878](https://github.com/yschimke/compose-ai-tools/issues/2878)) ([bb2fd3d](https://github.com/yschimke/compose-ai-tools/commit/bb2fd3d81f26e0f1460d44340e3e51747657ac9b))

## [0.19.2](https://github.com/yschimke/compose-ai-tools/compare/v0.19.1...v0.19.2) (2026-07-28)


### Bug Fixes

* **android:** preserve preview wrappers in all render modes ([#2866](https://github.com/yschimke/compose-ai-tools/issues/2866)) ([685e005](https://github.com/yschimke/compose-ai-tools/commit/685e005e9bd55b6e548ff4b8b7609fa043023c9f))
* **bundle:** honor timeout while collecting SVG data ([#2863](https://github.com/yschimke/compose-ai-tools/issues/2863)) ([025d200](https://github.com/yschimke/compose-ai-tools/commit/025d2004b1117616a11442b0daa8a5e82aabeae1))
* **figma-svg:** preserve brush backgrounds and expressive shapes ([#2860](https://github.com/yschimke/compose-ai-tools/issues/2860)) ([9227b60](https://github.com/yschimke/compose-ai-tools/commit/9227b608acc93fae2422aacdfd9a835822b54e90))
* **figma-svg:** preserve emoji and annotated text fonts ([#2862](https://github.com/yschimke/compose-ai-tools/issues/2862)) ([f7d1c3b](https://github.com/yschimke/compose-ai-tools/commit/f7d1c3b061cd0c67068946537375a1dc646c0568))
* **figma-svg:** preserve graphics-layer transforms ([#2861](https://github.com/yschimke/compose-ai-tools/issues/2861)) ([7269992](https://github.com/yschimke/compose-ai-tools/commit/7269992bd6c0da8f721d5d70f84a3342f1eec130))

## [0.19.1](https://github.com/yschimke/compose-ai-tools/compare/v0.19.0...v0.19.1) (2026-07-28)


### Features

* **catalog:** carry parallel component annotations ([#2851](https://github.com/yschimke/compose-ai-tools/issues/2851)) ([7834d9b](https://github.com/yschimke/compose-ai-tools/commit/7834d9b18143a5ff7437d896f0f29318808942ac))


### Bug Fixes

* **catalog:** reject colliding variants ([#2858](https://github.com/yschimke/compose-ai-tools/issues/2858)) ([f73f3de](https://github.com/yschimke/compose-ai-tools/commit/f73f3de0217fb67f2fe16acf41e961dd7ca29456))
* **serve:** keep IR previews out of daemon lane ([#2856](https://github.com/yschimke/compose-ai-tools/issues/2856)) ([8ab99f5](https://github.com/yschimke/compose-ai-tools/commit/8ab99f54c37fd5b9b5e35056bb36725aa2283214))
* **tiles:** avoid linking 1.6 scope on older runtimes ([#2850](https://github.com/yschimke/compose-ai-tools/issues/2850)) ([b263833](https://github.com/yschimke/compose-ai-tools/commit/b26383375f50c1b76a840e94e0b2cfb6054f6117))

## [0.19.0](https://github.com/yschimke/compose-ai-tools/compare/v0.18.6...v0.19.0) (2026-07-28)


### ⚠ BREAKING CHANGES

* **wear:** migrate gesture indicators to alpha06 ([#2849](https://github.com/yschimke/compose-ai-tools/issues/2849))

### Features

* **wear:** migrate gesture indicators to alpha06 ([#2849](https://github.com/yschimke/compose-ai-tools/issues/2849)) ([82ddbd9](https://github.com/yschimke/compose-ai-tools/commit/82ddbd9d7b1d2ab1b7c85dfb06116d8ca89e0af3))


### Bug Fixes

* **figma:** Fix Code Connect target inference for preview wrappers ([#2846](https://github.com/yschimke/compose-ai-tools/issues/2846)) ([cd5f08c](https://github.com/yschimke/compose-ai-tools/commit/cd5f08c4711c3e984fb411e6178c6aad4d44342f))
* **previews:** label parameterized captures ([#2845](https://github.com/yschimke/compose-ai-tools/issues/2845)) ([23bbc0d](https://github.com/yschimke/compose-ai-tools/commit/23bbc0da1d430de9fb6871e78f166df2fc910313))
* **serve:** allow larger catalog live bundles ([#2841](https://github.com/yschimke/compose-ai-tools/issues/2841)) ([e994433](https://github.com/yschimke/compose-ai-tools/commit/e994433dace879c5548b86c2dafe6d695215a7c5))
* **serve:** honor live catalog runtime versions ([#2844](https://github.com/yschimke/compose-ai-tools/issues/2844)) ([4f218fa](https://github.com/yschimke/compose-ai-tools/commit/4f218fa00cc87acdb25f7304fd40d4c7e4af0ae7))

## [0.18.6](https://github.com/yschimke/compose-ai-tools/compare/v0.18.5...v0.18.6) (2026-07-28)


### Features

* **serve:** add preview zoom modes ([#2837](https://github.com/yschimke/compose-ai-tools/issues/2837)) ([67d4df4](https://github.com/yschimke/compose-ai-tools/commit/67d4df4c8bf060101727b49925943e6d93df2af5))


### Bug Fixes

* **serve:** expose and retry partial catalog failures ([#2831](https://github.com/yschimke/compose-ai-tools/issues/2831)) ([ed525ba](https://github.com/yschimke/compose-ai-tools/commit/ed525ba1df513e99dfe520053e11780b600ad15c))
* **serve:** make catalog navigation tabs sticky ([#2836](https://github.com/yschimke/compose-ai-tools/issues/2836)) ([8ee0f11](https://github.com/yschimke/compose-ai-tools/commit/8ee0f11bfcb4b436140f9f97d49cc6160405ea6f))

## [0.18.5](https://github.com/yschimke/compose-ai-tools/compare/v0.18.4...v0.18.5) (2026-07-27)


### Bug Fixes

* **server:** accept JSON catalog props ([#2829](https://github.com/yschimke/compose-ai-tools/issues/2829)) ([1065cb0](https://github.com/yschimke/compose-ai-tools/commit/1065cb0308caa79c60555457f889ce0424c60c91))

## [0.18.4](https://github.com/yschimke/compose-ai-tools/compare/v0.18.3...v0.18.4) (2026-07-27)


### Features

* **server:** Remove obsolete preview-host sample project ([#2827](https://github.com/yschimke/compose-ai-tools/issues/2827)) ([c422e2e](https://github.com/yschimke/compose-ai-tools/commit/c422e2e32ee306d0329575cb49eac1586c2ad57d))


### Bug Fixes

* **deps:** move the XR line to beta01 and null-guard the panel tag lookup ([#2819](https://github.com/yschimke/compose-ai-tools/issues/2819)) ([3b72252](https://github.com/yschimke/compose-ai-tools/commit/3b72252bce3c3a87d3c011af5bae1007b3006bbb))
* **deps:** revert wear-compose-remote to alpha07 ([#2826](https://github.com/yschimke/compose-ai-tools/issues/2826)) ([b789cac](https://github.com/yschimke/compose-ai-tools/commit/b789cacd505b612360a83cbfd01864506b677a10))
* **deps:** update gradle minor/patch ([#2805](https://github.com/yschimke/compose-ai-tools/issues/2805)) ([bae86c7](https://github.com/yschimke/compose-ai-tools/commit/bae86c7fdb547f62e0571581010712bf6fcc77ca))
* **renderer:** provide LocalSession so XR 2D-fallback previews render ([#2822](https://github.com/yschimke/compose-ai-tools/issues/2822)) ([7326067](https://github.com/yschimke/compose-ai-tools/commit/7326067622a83da06615c4093cbb6cca72c03c09))
* **renderer:** stop swallowing locale-local reflection failures, and cache the lookup ([#2817](https://github.com/yschimke/compose-ai-tools/issues/2817)) ([ed54a0f](https://github.com/yschimke/compose-ai-tools/commit/ed54a0f1e0a8279e80d5787644874eef55a714b9))
* **serve:** attribute every homepage section by provenance, not by catalog id ([#2816](https://github.com/yschimke/compose-ai-tools/issues/2816)) ([4d3d8e8](https://github.com/yschimke/compose-ai-tools/commit/4d3d8e86a9af5a424358d4c6398f63048e4ce0d8))

## [0.18.3](https://github.com/yschimke/compose-ai-tools/compare/v0.18.2...v0.18.3) (2026-07-27)


### Features

* **serve:** attribute homepage catalogs by sourceRepo ([#2801](https://github.com/yschimke/compose-ai-tools/issues/2801)) ([ea2704b](https://github.com/yschimke/compose-ai-tools/commit/ea2704b9d0b18b93e146e86d4f41bd4a10044a72))


### Bug Fixes

* **deploy:** migrate legacy compose-samples catalog override ([#2802](https://github.com/yschimke/compose-ai-tools/issues/2802)) ([0c6b33e](https://github.com/yschimke/compose-ai-tools/commit/0c6b33ed4de7e89f5bacd73b32548fb299f3c68f))
* **deps:** update dependency pixelmatch to v7 ([#2808](https://github.com/yschimke/compose-ai-tools/issues/2808)) ([577f735](https://github.com/yschimke/compose-ai-tools/commit/577f73543aaeb0f54c3d69c96332788f2601ffa2))

## [0.18.2](https://github.com/yschimke/compose-ai-tools/compare/v0.18.1...v0.18.2) (2026-07-26)


### Features

* **renderer:** Support LocalLocale and LocalLocaleList in Android previews ([#2799](https://github.com/yschimke/compose-ai-tools/issues/2799)) ([1282f3f](https://github.com/yschimke/compose-ai-tools/commit/1282f3f44fab6ffc49fa84fbdd8026dc03a18a15))
* **server:** Attribute Compose sample catalogs to android/compose-samples ([#2798](https://github.com/yschimke/compose-ai-tools/issues/2798)) ([45f65c9](https://github.com/yschimke/compose-ai-tools/commit/45f65c9ef23bb64f250c955b65448a80c28b74e8))
* **server:** Keep Wear previews in dark mode ([#2793](https://github.com/yschimke/compose-ai-tools/issues/2793)) ([4f27afa](https://github.com/yschimke/compose-ai-tools/commit/4f27afa9f6bffc8829ef1699ffa52d46041b7451))
* **wear:** Wear dark-mode normalization and catalog-scoped theme persistence ([#2800](https://github.com/yschimke/compose-ai-tools/issues/2800)) ([8baa882](https://github.com/yschimke/compose-ai-tools/commit/8baa882cb5be28cafd95557f3bfa00f9d237cd96))


### Performance Improvements

* **serve:** add generation header and cache static preview responses ([#2794](https://github.com/yschimke/compose-ai-tools/issues/2794)) ([9602def](https://github.com/yschimke/compose-ai-tools/commit/9602defbdb57c90962d6700b3723990d120b5688))

## [0.18.1](https://github.com/yschimke/compose-ai-tools/compare/v0.18.0...v0.18.1) (2026-07-26)


### Features

* **server:** Show the last 10 render failures on the status page ([#2791](https://github.com/yschimke/compose-ai-tools/issues/2791)) ([b6241d2](https://github.com/yschimke/compose-ai-tools/commit/b6241d23992c5a50ebd2425d2b97aee2a1d54e8d))


### Bug Fixes

* **ci:** avoid phantom release PRs after publishing ([#2792](https://github.com/yschimke/compose-ai-tools/issues/2792)) ([4ad3ee6](https://github.com/yschimke/compose-ai-tools/commit/4ad3ee6a9fbce8f488d42966062d638afddb145e))

## [0.18.0](https://github.com/yschimke/compose-ai-tools/compare/v0.17.27...v0.18.0) (2026-07-26)


### ⚠ BREAKING CHANGES

* **daemon:** default backgroundSandboxBoot to true ([#2788](https://github.com/yschimke/compose-ai-tools/issues/2788))

### Features

* **ci:** persist the downloadable-font cache across apply-action runs ([#2787](https://github.com/yschimke/compose-ai-tools/issues/2787)) ([ca3b367](https://github.com/yschimke/compose-ai-tools/commit/ca3b367a6ca9b5097b92d8598adfc932c893eb06))
* **daemon:** default backgroundSandboxBoot to true ([#2788](https://github.com/yschimke/compose-ai-tools/issues/2788)) ([834594e](https://github.com/yschimke/compose-ai-tools/commit/834594e6f54bf419b6958383c02e6c165ab6c9c4))
* **daemon:** expose backgroundSandboxBoot to the Gradle-plugin launch path ([#2783](https://github.com/yschimke/compose-ai-tools/issues/2783)) ([d4907c2](https://github.com/yschimke/compose-ai-tools/commit/d4907c240189a339a1d6e54d08444babf67188f2))


### Bug Fixes

* **ci:** key the android-all cache on every coordinate a cell needs ([#2785](https://github.com/yschimke/compose-ai-tools/issues/2785)) ([8335c74](https://github.com/yschimke/compose-ai-tools/commit/8335c74d18023025c4cdd8db85eee853b8a35878))
* **scroll:** deflake stitched LONG captures and downloadable-font resolution ([#2786](https://github.com/yschimke/compose-ai-tools/issues/2786)) ([36bd523](https://github.com/yschimke/compose-ai-tools/commit/36bd523c4b52197ad63ca028241a1530e99e69d8))


### Performance Improvements

* **ci:** cache the android-all runtime and wire BuildFetch into build-plugin ([#2781](https://github.com/yschimke/compose-ai-tools/issues/2781)) ([37990aa](https://github.com/yschimke/compose-ai-tools/commit/37990aa9e8137085ff5c93166e1c8b48b8c50025))
* **serve:** prebake the front-door hero images ([#2789](https://github.com/yschimke/compose-ai-tools/issues/2789)) ([4ef47c8](https://github.com/yschimke/compose-ai-tools/commit/4ef47c89a67996d479a392e8cdd9683e77b490ae))

## [0.17.27](https://github.com/yschimke/compose-ai-tools/compare/v0.17.26...v0.17.27) (2026-07-26)


### Features

* **preview:** add @WearThemeCatalog so Wear theme sheets read the Wear theme ([#2778](https://github.com/yschimke/compose-ai-tools/issues/2778)) ([d8dafae](https://github.com/yschimke/compose-ai-tools/commit/d8dafae270621023392ee9db7a5ef366d95f0c4b))
* **server:** Group home index catalogs into Design Systems, yschimke org, and Other ([#2779](https://github.com/yschimke/compose-ai-tools/issues/2779)) ([e888156](https://github.com/yschimke/compose-ai-tools/commit/e88815666ac62f37cca96f52742d243ff9170f09))


### Bug Fixes

* **ci:** wait out the daemon's cold sandbox boot in the round-trip test ([#2780](https://github.com/yschimke/compose-ai-tools/issues/2780)) ([2358a6a](https://github.com/yschimke/compose-ai-tools/commit/2358a6ac2148e99fbfd837f89d815c552f74a809))
* **serve:** keep catalog index latency independent of daemon resumes ([#2776](https://github.com/yschimke/compose-ai-tools/issues/2776)) ([95737d8](https://github.com/yschimke/compose-ai-tools/commit/95737d8adcf3bd94f31fe136418712e7ab841cb4))

## [0.17.26](https://github.com/yschimke/compose-ai-tools/compare/v0.17.25...v0.17.26) (2026-07-26)


### Bug Fixes

* **figma-svg:** name branded downloadable faces, and box text that can't be named ([#2774](https://github.com/yschimke/compose-ai-tools/issues/2774)) ([55e7790](https://github.com/yschimke/compose-ai-tools/commit/55e77900336d26e8e18f3fcd7c256f217c9fbfe5))

## [0.17.25](https://github.com/yschimke/compose-ai-tools/compare/v0.17.24...v0.17.25) (2026-07-25)


### Bug Fixes

* **bundle:** bound figma-raster crops when packing, not only when serving ([#2772](https://github.com/yschimke/compose-ai-tools/issues/2772)) ([53099c1](https://github.com/yschimke/compose-ai-tools/commit/53099c1b4fd7c6a2db4e60c057e8b16213ae6b7f))

## [0.17.24](https://github.com/yschimke/compose-ai-tools/compare/v0.17.23...v0.17.24) (2026-07-25)


### Features

* **design-catalog-remote-m3:** declare Wear render density (2.0) in the preview config ([#2763](https://github.com/yschimke/compose-ai-tools/issues/2763)) ([16a64b3](https://github.com/yschimke/compose-ai-tools/commit/16a64b33afe2505815b8075d58b193df70adcde8))
* **gradle-plugin:** detect split-family version skew on the render classpath ([#2761](https://github.com/yschimke/compose-ai-tools/issues/2761)) ([d9f5e0f](https://github.com/yschimke/compose-ai-tools/commit/d9f5e0f5fdaf09eb61d10b0efbea285c4e4ee1b5))


### Bug Fixes

* **catalog:** tag remote-m3 as dark-theme so its stickers aren't lost on a white stage ([#2759](https://github.com/yschimke/compose-ai-tools/issues/2759)) ([f5b5c0f](https://github.com/yschimke/compose-ai-tools/commit/f5b5c0f4776bad7f0f4449c86314cf9f4d795156))
* **gradle-plugin:** order composePreviewDaemonStart after composePreviewDiscover ([#2766](https://github.com/yschimke/compose-ai-tools/issues/2766)) ([77217e8](https://github.com/yschimke/compose-ai-tools/commit/77217e81199dff3a435a7790278aece225cdb36d))
* **rc-player:** capture Remote Compose docs in Dp behavior + stamp generation density ([#2760](https://github.com/yschimke/compose-ai-tools/issues/2760)) ([1c06766](https://github.com/yschimke/compose-ai-tools/commit/1c067665fe12b9023a7277338c4afb054d3b119d))
* **rc-player:** scale dp-typed size modifiers by generation density ([#2757](https://github.com/yschimke/compose-ai-tools/issues/2757)) ([b3ecc85](https://github.com/yschimke/compose-ai-tools/commit/b3ecc851820911aac090d9a71710616dfc038ba7))
* **remote-compose-player:** honor DP density behavior for padding ([#2768](https://github.com/yschimke/compose-ai-tools/issues/2768)) ([0f633bc](https://github.com/yschimke/compose-ai-tools/commit/0f633bc80bcd8ba2b9ee091cf9d78c8f7f5caedb))
* **remote-compose-player:** scale corners, spacing, offset, border under DP density ([#2769](https://github.com/yschimke/compose-ai-tools/issues/2769)) ([5b26706](https://github.com/yschimke/compose-ai-tools/commit/5b26706677e991f40fefdfadab2e1ffc14520686))
* **renderer:** settle each Lottie APNG step so the sweep stops dropping frames ([#2762](https://github.com/yschimke/compose-ai-tools/issues/2762)) ([2640f88](https://github.com/yschimke/compose-ai-tools/commit/2640f88b939e5f4458b789b8364b8f5f5fa186c3))
* **serve:** trust compose-samples in the trust store that is actually baked ([#2764](https://github.com/yschimke/compose-ai-tools/issues/2764)) ([87bbc0b](https://github.com/yschimke/compose-ai-tools/commit/87bbc0ba4ac747373a4f7f80cf7119542186efb6))

## [0.17.23](https://github.com/yschimke/compose-ai-tools/compare/v0.17.22...v0.17.23) (2026-07-25)


### Features

* **catalog:** theme.fonts knob to brand the M3 type scale per role group ([#2752](https://github.com/yschimke/compose-ai-tools/issues/2752)) ([9d120c7](https://github.com/yschimke/compose-ai-tools/commit/9d120c751a8a30786bb1c027c68c03d705966401))
* **discovery:** support @Preview functions whose parameters are all defaulted ([#2745](https://github.com/yschimke/compose-ai-tools/issues/2745)) ([b313d43](https://github.com/yschimke/compose-ai-tools/commit/b313d43e23896a98093c97d3d8c11b479d3cdbbf))


### Bug Fixes

* **rc-player:** paint drawWithContent fills at full component bounds ([#2755](https://github.com/yschimke/compose-ai-tools/issues/2755)) ([5107630](https://github.com/yschimke/compose-ai-tools/commit/51076304bda782837405a246a69f7de3aa9bc789))
* **rc-player:** resolve dynamic path coords + content-wrapper sizes ([#2753](https://github.com/yschimke/compose-ai-tools/issues/2753)) ([1bf6c16](https://github.com/yschimke/compose-ai-tools/commit/1bf6c16a69a6536ceb5902407ea51eb17ac81da0))

## [0.17.22](https://github.com/yschimke/compose-ai-tools/compare/v0.17.21...v0.17.22) (2026-07-25)


### Features

* **design-artifacts:** support multi-build monorepos and external multipreviews ([#2746](https://github.com/yschimke/compose-ai-tools/issues/2746)) ([4d7f4cd](https://github.com/yschimke/compose-ai-tools/commit/4d7f4cd65d5d852b2c3f77fda4c6866d938d79aa))
* **serve:** list the compose-samples catalogs on preview.coo.ee ([#2750](https://github.com/yschimke/compose-ai-tools/issues/2750)) ([9bb1e7e](https://github.com/yschimke/compose-ai-tools/commit/9bb1e7e5f89c5fa95f6810c5f91f941df0bc8d1c))


### Bug Fixes

* **bundle:** fetch --with-semantics by raw preview id, inject by bundle id ([#2744](https://github.com/yschimke/compose-ai-tools/issues/2744)) ([30e1c68](https://github.com/yschimke/compose-ai-tools/commit/30e1c68541f962026fcfc5f7cd975f6de8bfd572))
* **design-artifacts:** derive --source-repo from the git remote ([#2747](https://github.com/yschimke/compose-ai-tools/issues/2747)) ([a8024b1](https://github.com/yschimke/compose-ai-tools/commit/a8024b1337a081ca8063cd7da37b514412d72ffa))
* **rc-player:** only adopt same-component ComponentValues nested in containers ([#2751](https://github.com/yschimke/compose-ai-tools/issues/2751)) ([68545e1](https://github.com/yschimke/compose-ai-tools/commit/68545e1c2f644342e0414d8d6b470d35b1c722fe))
* **renderer:** never write a still PNG into a .gif output path ([#2748](https://github.com/yschimke/compose-ai-tools/issues/2748)) ([7aa92c7](https://github.com/yschimke/compose-ai-tools/commit/7aa92c71c8240c0bf047cb4cf4f0e0fb0317b3a5))
* treat renderFailed as terminal in the daemon wait loops ([#2749](https://github.com/yschimke/compose-ai-tools/issues/2749)) ([5aacb78](https://github.com/yschimke/compose-ai-tools/commit/5aacb786244b68e200d5c498c45e42e052b0232b))

## [0.17.21](https://github.com/yschimke/compose-ai-tools/compare/v0.17.20...v0.17.21) (2026-07-25)


### Features

* **design-artifacts:** PNG vs Remote Compose (JS player) parity page ([#2737](https://github.com/yschimke/compose-ai-tools/issues/2737)) ([eda1108](https://github.com/yschimke/compose-ai-tools/commit/eda1108b407c475b8c8f5598b6d1d8fbfaea5b6d))
* **rc-player:** render canvas-operations draw blocks (opcode 173) ([#2740](https://github.com/yschimke/compose-ai-tools/issues/2740)) ([b2a8167](https://github.com/yschimke/compose-ai-tools/commit/b2a8167582f9585edb9f6851acf0c5b7b7773603))


### Bug Fixes

* **gradle-plugin:** resolve the render classpath as one graph, not four ([#2739](https://github.com/yschimke/compose-ai-tools/issues/2739)) ([ec4b0d9](https://github.com/yschimke/compose-ai-tools/commit/ec4b0d97350828222f1ba36c1eeaf2b4f2be52ed))
* **serve:** don't open a replacement daemon while the outgoing one is closing ([#2742](https://github.com/yschimke/compose-ai-tools/issues/2742)) ([063c6bb](https://github.com/yschimke/compose-ai-tools/commit/063c6bb8fa774565e8fa3f9efb2b0444d6c8959f))
* **serve:** keep a suspended catalog's trust on /status instead of a blank row ([#2738](https://github.com/yschimke/compose-ai-tools/issues/2738)) ([0da3749](https://github.com/yschimke/compose-ai-tools/commit/0da37499d0824580382b02a40f9637fe1c59f0ad))

## [0.17.20](https://github.com/yschimke/compose-ai-tools/compare/v0.17.19...v0.17.20) (2026-07-25)


### Features

* **apptour:** app-level previews — activity heroes and scripted app tours ([#2731](https://github.com/yschimke/compose-ai-tools/issues/2731)) ([44b0b53](https://github.com/yschimke/compose-ai-tools/commit/44b0b53f546b4ec9d19a1b25975c7e354c27ef98))


### Bug Fixes

* **bundle:** sanitize preview ids in bundle entry names so no file name carries spaces ([#2733](https://github.com/yschimke/compose-ai-tools/issues/2733)) ([d24239a](https://github.com/yschimke/compose-ai-tools/commit/d24239a4198ed875c0c5bb46839db0a1b8e5caf6))
* **rc-player:** parse the accessibility-semantics op (250) instead of truncating ([#2734](https://github.com/yschimke/compose-ai-tools/issues/2734)) ([d407833](https://github.com/yschimke/compose-ai-tools/commit/d407833dedc894876587760347f654152caa698a))

## [0.17.19](https://github.com/yschimke/compose-ai-tools/compare/v0.17.18...v0.17.19) (2026-07-25)


### Features

* **wear-widget:** real Glance Wear RemoteCompose widgets that preserve the encoded doc ([#2727](https://github.com/yschimke/compose-ai-tools/issues/2727)) ([a34ffbf](https://github.com/yschimke/compose-ai-tools/commit/a34ffbfc23ff7567714c4c57b016f10ebaae736b))


### Bug Fixes

* **bundle:** pack per-param IR for @PreviewParameter previews ([#2729](https://github.com/yschimke/compose-ai-tools/issues/2729)) ([a346d04](https://github.com/yschimke/compose-ai-tools/commit/a346d042565f9a2319166155281699cf14ebaaa6))
* **figma-svg:** name downloadable Google fonts instead of collapsing to Roboto ([#2730](https://github.com/yschimke/compose-ai-tools/issues/2730)) ([d78c096](https://github.com/yschimke/compose-ai-tools/commit/d78c096db28d41d1db263a7f617aa9b4097fe9fd))
* **serve:** bound RC-doc decompression when materialising catalog docs ([#2725](https://github.com/yschimke/compose-ai-tools/issues/2725)) ([e2ee3db](https://github.com/yschimke/compose-ai-tools/commit/e2ee3db21a99c0dd9a2ce8576e45f08ee0e69f15))

## [0.17.18](https://github.com/yschimke/compose-ai-tools/compare/v0.17.17...v0.17.18) (2026-07-25)


### Features

* **serve:** materialise catalog RC docs so the browser canvas lane works on catalogs ([#2724](https://github.com/yschimke/compose-ai-tools/issues/2724)) ([fef57fc](https://github.com/yschimke/compose-ai-tools/commit/fef57fcb6a78a0d7e232a7b4eaa3612d08b107be))


### Bug Fixes

* **gradle-plugin:** pin artifactType on the desktop daemon-start consumer classpath ([#2722](https://github.com/yschimke/compose-ai-tools/issues/2722)) ([702d56b](https://github.com/yschimke/compose-ai-tools/commit/702d56bea92f88168c66f69108c7b95c0e7ce50c))

## [0.17.17](https://github.com/yschimke/compose-ai-tools/compare/v0.17.16...v0.17.17) (2026-07-24)


### Features

* **discovery:** add retargetWearPreviews opt-out for Wear widget previews ([#2708](https://github.com/yschimke/compose-ai-tools/issues/2708)) ([8f6b704](https://github.com/yschimke/compose-ai-tools/commit/8f6b704fdd0755ebe84f1ecf14d468cd42d51f59))
* **plugin:** match the desktop render JVM to the consumer's bytecode ([#2718](https://github.com/yschimke/compose-ai-tools/issues/2718)) ([e0e2332](https://github.com/yschimke/compose-ai-tools/commit/e0e23323710fc2be145d0b24ef334ef40152788b))
* **serve:** in-browser Remote Compose canvas render lane (+ rename .rcdoc → .rc) ([#2720](https://github.com/yschimke/compose-ai-tools/issues/2720)) ([ac0953f](https://github.com/yschimke/compose-ai-tools/commit/ac0953f8b26e8e66a59f1be0c59cf69ba6e4a8e7))

## [0.17.16](https://github.com/yschimke/compose-ai-tools/compare/v0.17.15...v0.17.16) (2026-07-24)


### Features

* **catalog:** drive the wear-m3 catalog inventory from annotations ([#2703](https://github.com/yschimke/compose-ai-tools/issues/2703)) ([9c0ed4b](https://github.com/yschimke/compose-ai-tools/commit/9c0ed4bf91635bf7a7ebbe60318f0576a0d9e162))
* **deploy:** instant-roll webhook so preview.coo.ee deploys the moment an image publishes ([#2710](https://github.com/yschimke/compose-ai-tools/issues/2710)) ([ba7c182](https://github.com/yschimke/compose-ai-tools/commit/ba7c182dfc44d2241a8f9b826783efc335a61b2f))
* **lottie:** emit the animated companion as transparent APNG, not GIF ([#2714](https://github.com/yschimke/compose-ai-tools/issues/2714)) ([d4f94d4](https://github.com/yschimke/compose-ai-tools/commit/d4f94d425650a3d7e11e454053f8e34010668a80))
* **plugin:** render previews on a JDK matching the consumer's bytecode ([#2712](https://github.com/yschimke/compose-ai-tools/issues/2712)) ([54cc743](https://github.com/yschimke/compose-ai-tools/commit/54cc7437af12c052dc3a93b617e1dc46c67f57d1))
* **remotecompose:** add float/dp overridable knobs + expose useful catalog knobs ([#2704](https://github.com/yschimke/compose-ai-tools/issues/2704)) ([ba2d2aa](https://github.com/yschimke/compose-ai-tools/commit/ba2d2aa34e218650bcd6c97a1ae97f3a451a93f2))
* **serve:** per-variant figma svg, branch-linked web rasters, capped inline crops ([#2709](https://github.com/yschimke/compose-ai-tools/issues/2709)) ([6f78b03](https://github.com/yschimke/compose-ai-tools/commit/6f78b0390b43e9646ab1d0198fc8e220e06c3dea))
* **serve:** serve captured Remote Compose docs over /render/&lt;id&gt;.rcdoc ([#2715](https://github.com/yschimke/compose-ai-tools/issues/2715)) ([41feffd](https://github.com/yschimke/compose-ai-tools/commit/41feffd6a8aa8de73cc8f49b22a9fd91a0eea249))
* **serve:** serve the vendored Remote Compose player bundle ([#2716](https://github.com/yschimke/compose-ai-tools/issues/2716)) ([e34db63](https://github.com/yschimke/compose-ai-tools/commit/e34db632337bab100671eecca9a20dc58da69bd4))


### Bug Fixes

* **plugin:** detect jvmTarget on the KMP Android compile task ([#2713](https://github.com/yschimke/compose-ai-tools/issues/2713)) ([ed3595b](https://github.com/yschimke/compose-ai-tools/commit/ed3595b8246bda2cef9c2a668174664e2cdfdf03))
* **renderer:** per-mode reduce motion — LONG always flattens, GIF always animates ([#2705](https://github.com/yschimke/compose-ai-tools/issues/2705)) ([2e5f89b](https://github.com/yschimke/compose-ai-tools/commit/2e5f89b25c37347fe6f6be4aa1accf93af7e7b6e))
* **renderer:** render downloadable GoogleFonts on the daemon path (+ enforce fatal-on-fallback there) ([#2717](https://github.com/yschimke/compose-ai-tools/issues/2717)) ([d3e0983](https://github.com/yschimke/compose-ai-tools/commit/d3e09831ebee52649a6d3a05511828a1af90884e))

## [0.17.15](https://github.com/yschimke/compose-ai-tools/compare/v0.17.14...v0.17.15) (2026-07-24)


### Features

* **catalog:** drive the M3 catalog inventory from annotations ([#2700](https://github.com/yschimke/compose-ai-tools/issues/2700)) ([73a3038](https://github.com/yschimke/compose-ai-tools/commit/73a3038b6a370884c78a944704f10508dda03673))
* **serve:** advertise Remote Compose knobs from the bundle sidecar ([#2693](https://github.com/yschimke/compose-ai-tools/issues/2693)) ([64c49f0](https://github.com/yschimke/compose-ai-tools/commit/64c49f032892944c2a5b04afdd95276bb6e1ca29))
* **serve:** carry the last failure reason in /status renderStats ([#2698](https://github.com/yschimke/compose-ai-tools/issues/2698)) ([a7f9a79](https://github.com/yschimke/compose-ai-tools/commit/a7f9a7913dc5ac38dc4974e7f2f46c3403b1bf01))
* **serve:** render a control per declared Remote Compose knob in the viewer ([#2696](https://github.com/yschimke/compose-ai-tools/issues/2696)) ([f600cd2](https://github.com/yschimke/compose-ai-tools/commit/f600cd2f49bcb979b2c645711521cbfd8c603d0d))
* **serve:** web-mode figma-svg that references Google Fonts instead of embedding ([#2701](https://github.com/yschimke/compose-ai-tools/issues/2701)) ([fffa668](https://github.com/yschimke/compose-ai-tools/commit/fffa6680e85868a7e8209021a70fcd869c550538))


### Bug Fixes

* **serve:** disable Remote Compose knobs while the Wasm lane is active ([#2699](https://github.com/yschimke/compose-ai-tools/issues/2699)) ([394a6ae](https://github.com/yschimke/compose-ai-tools/commit/394a6aee449b4e67f1c3c4417e42c68d1e0a849d))

## [0.17.14](https://github.com/yschimke/compose-ai-tools/compare/v0.17.13...v0.17.14) (2026-07-23)


### Features

* **catalog:** build export inventory from annotations, spec as override ([#2688](https://github.com/yschimke/compose-ai-tools/issues/2688)) ([fe59aeb](https://github.com/yschimke/compose-ai-tools/commit/fe59aebf002ea4dd174f0d817f0197853a8498b0))
* **catalog:** source design-catalog identity from annotations ([#2680](https://github.com/yschimke/compose-ai-tools/issues/2680)) ([204a1d1](https://github.com/yschimke/compose-ai-tools/commit/204a1d1577323e8b3d1d381239d1a039ac5e9487))
* **preview:** render @OverrideVariant everywhere + fold under parent; convert wear/m3 catalogs ([#2683](https://github.com/yschimke/compose-ai-tools/issues/2683)) ([fa7874a](https://github.com/yschimke/compose-ai-tools/commit/fa7874acf666845581a2b3a659ec43d70cfb20a8))
* **remotecompose:** declare catalog knobs so the bundle carries them ([#2690](https://github.com/yschimke/compose-ai-tools/issues/2690)) ([6d8595b](https://github.com/yschimke/compose-ai-tools/commit/6d8595b795631edff74aa070ebfc73affbee3b8b))
* **remotecompose:** pack declared knobs into the preview bundle sidecar ([#2686](https://github.com/yschimke/compose-ai-tools/issues/2686)) ([0073df2](https://github.com/yschimke/compose-ai-tools/commit/0073df2f8f156ec4bd7a240f6b0fedd667145c68))
* **renderer:** fail (or warn) when a downloadable font falls back to Roboto ([#2689](https://github.com/yschimke/compose-ai-tools/issues/2689)) ([b5573c9](https://github.com/yschimke/compose-ai-tools/commit/b5573c97b9601edcbb6f51d19af56bdaef35e9f4))
* **serve:** aggregate render-performance stats on /status + /status.json ([#2685](https://github.com/yschimke/compose-ai-tools/issues/2685)) ([5bf0ac9](https://github.com/yschimke/compose-ai-tools/commit/5bf0ac91ba37e5af0cbc02785cf0948e49cf273d))


### Bug Fixes

* **figma-svg:** raster Coil AsyncImage + derive uiMode from the manifest ([#2691](https://github.com/yschimke/compose-ai-tools/issues/2691)) ([dd2afbd](https://github.com/yschimke/compose-ai-tools/commit/dd2afbd66c62e0a5c26ff4a1604c7b1e7f419539))
* **serve:** complete the render wait on renderFailed instead of sleeping out the budget ([#2687](https://github.com/yschimke/compose-ai-tools/issues/2687)) ([f25caec](https://github.com/yschimke/compose-ai-tools/commit/f25caecd6aecbf0ff99b67219159ebbda2d96714))

## [0.17.13](https://github.com/yschimke/compose-ai-tools/compare/v0.17.12...v0.17.13) (2026-07-23)


### Features

* **preview:** @OverrideVariant — baked override-driven preview variants ([#2678](https://github.com/yschimke/compose-ai-tools/issues/2678)) ([bfa9239](https://github.com/yschimke/compose-ai-tools/commit/bfa923979d1eca5752479c386a2ea28c4858ad58))
* **remotecompose:** auto-capture editable named-value knob declarations ([#2677](https://github.com/yschimke/compose-ai-tools/issues/2677)) ([964271a](https://github.com/yschimke/compose-ai-tools/commit/964271a10996246ec2997828eff400c86f0c73af))
* **remotecompose:** bridge knob declarations across the Robolectric sandbox ([#2681](https://github.com/yschimke/compose-ai-tools/issues/2681)) ([62339fc](https://github.com/yschimke/compose-ai-tools/commit/62339fcb382a4e230d7a1fa53adf559b8ecde97d))
* **serve:** drive Remote Compose named values + profile from the live serve host ([#2674](https://github.com/yschimke/compose-ai-tools/issues/2674)) ([48df42d](https://github.com/yschimke/compose-ai-tools/commit/48df42dd507fd5384c82761ac6c82b07c9c6954b))


### Bug Fixes

* **serve:** bound the per-daemon render lock so a slow render can't starve the render queue ([#2679](https://github.com/yschimke/compose-ai-tools/issues/2679)) ([2a8f0e8](https://github.com/yschimke/compose-ai-tools/commit/2a8f0e8edb6ffc79db5f86eac4b0b2852dcb90b7))
* **serve:** gate rolling update on readiness, not just liveness ([#2673](https://github.com/yschimke/compose-ai-tools/issues/2673)) ([9a5488b](https://github.com/yschimke/compose-ai-tools/commit/9a5488b37e9176f6e9680d41b0960a8fbb5326d3))
* **serve:** group flat catalogs, de-dup viewer nav, styled 404, page landmarks ([#2676](https://github.com/yschimke/compose-ai-tools/issues/2676)) ([cf2bd7f](https://github.com/yschimke/compose-ai-tools/commit/cf2bd7fdf92c1cd31ad6ed93af35dd396eba3c4b))


### Performance Improvements

* **daemon:** background sandbox boot + warm renders for Android cold start ([#2682](https://github.com/yschimke/compose-ai-tools/issues/2682)) ([a7cdb23](https://github.com/yschimke/compose-ai-tools/commit/a7cdb23bb03577cfdd2c2c2883cb2c57cf6b67cb))

## [0.17.12](https://github.com/yschimke/compose-ai-tools/compare/v0.17.11...v0.17.12) (2026-07-23)


### Features

* **deploy:** persist runtime download caches across image rolls ([#2668](https://github.com/yschimke/compose-ai-tools/issues/2668)) ([a1e5fe4](https://github.com/yschimke/compose-ai-tools/commit/a1e5fe40dac2e36b2306bd9cd868971ee70d05d8))


### Bug Fixes

* **cli:** pin android.app.Application for detached daemon renders (fixes live Android catalogs) ([#2669](https://github.com/yschimke/compose-ai-tools/issues/2669)) ([9525958](https://github.com/yschimke/compose-ai-tools/commit/9525958912c29a99625a0e17bd4211af618eb62c))

## [0.17.11](https://github.com/yschimke/compose-ai-tools/compare/v0.17.10...v0.17.11) (2026-07-23)


### Features

* **deploy:** default SERVE_EXTRA_MAVEN_REPOS to all required catalog repos ([#2666](https://github.com/yschimke/compose-ai-tools/issues/2666)) ([731fbc4](https://github.com/yschimke/compose-ai-tools/commit/731fbc4873f72e2962ebdf01d44aec7e680c52cd))
* **serve:** resolve live-bundle deps from extra Maven repos (SERVE_EXTRA_MAVEN_REPOS) ([#2665](https://github.com/yschimke/compose-ai-tools/issues/2665)) ([74a8150](https://github.com/yschimke/compose-ai-tools/commit/74a815045dbbcb0b644a4dc4745614e0b89ceac3))

## [0.17.10](https://github.com/yschimke/compose-ai-tools/compare/v0.17.9...v0.17.10) (2026-07-23)


### Features

* **design-artifacts:** add embed-deps input to the reusable export workflow ([#2662](https://github.com/yschimke/compose-ai-tools/issues/2662)) ([7e2d75e](https://github.com/yschimke/compose-ai-tools/commit/7e2d75e2eb226132ac57571187e8b50d254e03b2))
* **serve:** add a /status page (HTML + JSON) for preview.coo.ee ([#2661](https://github.com/yschimke/compose-ai-tools/issues/2661)) ([76c3e3a](https://github.com/yschimke/compose-ai-tools/commit/76c3e3a5f3ed176bef6c3fe68b8eabff6e59dc23))


### Bug Fixes

* **serve:** fold props-axis variants onto one preview card ([#2663](https://github.com/yschimke/compose-ai-tools/issues/2663)) ([df3d066](https://github.com/yschimke/compose-ai-tools/commit/df3d066f2ac6f2ecfc4f1f9d96719e122ad5821f))

## [0.17.9](https://github.com/yschimke/compose-ai-tools/compare/v0.17.8...v0.17.9) (2026-07-23)


### Bug Fixes

* **cli:** strip manifest &lt;application android:name&gt; for the daemon render ([#2659](https://github.com/yschimke/compose-ai-tools/issues/2659)) ([ad50bbe](https://github.com/yschimke/compose-ai-tools/commit/ad50bbe35a97075924720577ec30dca5edcf0b52))
* **design-artifacts:** bridge preview ids from every render bundle, not just the primary ([#2657](https://github.com/yschimke/compose-ai-tools/issues/2657)) ([4c70da1](https://github.com/yschimke/compose-ai-tools/commit/4c70da1c32d5454b48a0d321ffad139862f3f40a))
* **design-artifacts:** key the live-preview bridge on theme, not just state/props ([#2656](https://github.com/yschimke/compose-ai-tools/issues/2656)) ([65c0ab0](https://github.com/yschimke/compose-ai-tools/commit/65c0ab09574d435f39ae650749f9812a6cadcd07))

## [0.17.8](https://github.com/yschimke/compose-ai-tools/compare/v0.17.7...v0.17.8) (2026-07-22)


### Features

* **design-artifacts:** link split light/dark screen previews via a theme variant ([#2654](https://github.com/yschimke/compose-ai-tools/issues/2654)) ([6effd55](https://github.com/yschimke/compose-ai-tools/commit/6effd554d9ba8946cf134978355652295254dc38))
* **figma-svg:** ship a figma-svg per preview variant, not one per component ([#2653](https://github.com/yschimke/compose-ai-tools/issues/2653)) ([308d917](https://github.com/yschimke/compose-ai-tools/commit/308d917da404ad6e480e5838c254c69b26d3d2cb))
* **resources:** record render failures/fallbacks into the bundle and surface them ([#2649](https://github.com/yschimke/compose-ai-tools/issues/2649)) ([2bff200](https://github.com/yschimke/compose-ai-tools/commit/2bff20009eb390bcc3849a8cba71057e233ceb74))
* **vscode:** show resource render errors in the manifest icon hover ([#2651](https://github.com/yschimke/compose-ai-tools/issues/2651)) ([ac442f0](https://github.com/yschimke/compose-ai-tools/commit/ac442f06bacedcf3eb28290e529d59f70ab47ffb))


### Bug Fixes

* **android:** resolve wireframe corner-radius tokens density-aware, matching desktop ([#2652](https://github.com/yschimke/compose-ai-tools/issues/2652)) ([8c3a02e](https://github.com/yschimke/compose-ai-tools/commit/8c3a02e24d145fc4fc443463e7ca074dc1d60fd3))
* don't let a placeholder overlay dictate the figma-svg container corner ([#2645](https://github.com/yschimke/compose-ai-tools/issues/2645)) ([94e305b](https://github.com/yschimke/compose-ai-tools/commit/94e305beb6b0b3b3c168aeffd085d1832065c528))
* **serve:** stop the thumbnail crop window overflowing narrow grid cards ([#2648](https://github.com/yschimke/compose-ai-tools/issues/2648)) ([ed71ec0](https://github.com/yschimke/compose-ai-tools/commit/ed71ec00411128c63c1224a5daa1bb32f59598bb))

## [0.17.7](https://github.com/yschimke/compose-ai-tools/compare/v0.17.6...v0.17.7) (2026-07-22)


### Features

* **deploy:** serve confetti-mobile on the public preview server ([#2643](https://github.com/yschimke/compose-ai-tools/issues/2643)) ([f494d27](https://github.com/yschimke/compose-ai-tools/commit/f494d27bb69dbc2d7085db0ec5fd858cc29c18ea))


### Bug Fixes

* **resources:** keep output/filesystem failures fatal in the resource render ([#2642](https://github.com/yschimke/compose-ai-tools/issues/2642)) ([e768e24](https://github.com/yschimke/compose-ai-tools/commit/e768e2444a80e2dfc2c205f8b685fa219d6e3925))

## [0.17.6](https://github.com/yschimke/compose-ai-tools/compare/v0.17.5...v0.17.6) (2026-07-22)


### Features

* **discovery:** expand known off-classpath multi-preview annotations, warn on the rest ([#2631](https://github.com/yschimke/compose-ai-tools/issues/2631)) ([4f0058e](https://github.com/yschimke/compose-ai-tools/commit/4f0058e122d84970c1fb4d28990c26c0abaea683))
* **serve:** surface why a preview session is snapshot-only ([#2635](https://github.com/yschimke/compose-ai-tools/issues/2635)) ([efa94d0](https://github.com/yschimke/compose-ai-tools/commit/efa94d0ad94ee427b53a61ef074aae7bb62cd78f))


### Bug Fixes

* **resources:** tolerate un-rasterisable resources instead of hard-failing the render ([#2638](https://github.com/yschimke/compose-ai-tools/issues/2638)) ([d141707](https://github.com/yschimke/compose-ai-tools/commit/d141707b5872a9a8290c354ba5d91a9e54e017c8))

## [0.17.5](https://github.com/yschimke/compose-ai-tools/compare/v0.17.4...v0.17.5) (2026-07-21)


### Features

* **renderer:** render emoji through emoji2-bundled when the consumer ships it ([#2623](https://github.com/yschimke/compose-ai-tools/issues/2623)) ([da96214](https://github.com/yschimke/compose-ai-tools/commit/da962140bbd50add2375a16ee712b240be1f3b68))


### Bug Fixes

* **scroll:** drop redundant end-of-scroll slices in the long-scroll stitcher ([#2629](https://github.com/yschimke/compose-ai-tools/issues/2629)) ([5e12fc8](https://github.com/yschimke/compose-ai-tools/commit/5e12fc8ae448d5b35a013f8bc15fd813d7e6e205))
* **svg:** embed text fonts in the layered SVG export by default ([#2626](https://github.com/yschimke/compose-ai-tools/issues/2626)) ([bf0300a](https://github.com/yschimke/compose-ai-tools/commit/bf0300ac1406636213ad45c3887641b419dca080))

## [0.17.4](https://github.com/yschimke/compose-ai-tools/compare/v0.17.3...v0.17.4) (2026-07-21)


### Features

* **design-catalog:** add Confetti mobile Material 3 catalog ([#2617](https://github.com/yschimke/compose-ai-tools/issues/2617)) ([d85b203](https://github.com/yschimke/compose-ai-tools/commit/d85b2030f464557789799c94566c1d540c0238b7))
* **serve:** systematise per-system stage + hero on the public front door ([#2614](https://github.com/yschimke/compose-ai-tools/issues/2614)) ([410a913](https://github.com/yschimke/compose-ai-tools/commit/410a913291c55a580a62a539f18cd780f552f5fd))


### Bug Fixes

* **auto-inject:** apply the preview plugin under the exclusiveContent shape ([#2616](https://github.com/yschimke/compose-ai-tools/issues/2616)) ([58bccde](https://github.com/yschimke/compose-ai-tools/commit/58bccde5c39fd3d2ca94b861cea2d1f5dc379128))
* **cli:** fail Android bundle render batch on subprocess timeout ([#2620](https://github.com/yschimke/compose-ai-tools/issues/2620)) ([7334aff](https://github.com/yschimke/compose-ai-tools/commit/7334affb867abad0db643662c3f4dfaba517b5b7))

## [0.17.3](https://github.com/yschimke/compose-ai-tools/compare/v0.17.2...v0.17.3) (2026-07-21)


### Features

* **design-artifacts:** add catalog-spec init/validate tooling + schema ([#2606](https://github.com/yschimke/compose-ai-tools/issues/2606)) ([16d034c](https://github.com/yschimke/compose-ai-tools/commit/16d034c587a4afd391164609039dc3698db16a4f))
* render i18n/a11y axes (locale/direction/fontScale) in the Compose M3 catalog ([#220](https://github.com/yschimke/compose-ai-tools/issues/220)) ([#2612](https://github.com/yschimke/compose-ai-tools/issues/2612)) ([bbbfac5](https://github.com/yschimke/compose-ai-tools/commit/bbbfac581314d5e6ceeeb89ed0a2a54adefbe12c))


### Bug Fixes

* **deps:** update gradle minor/patch to v1.3.2 ([#2608](https://github.com/yschimke/compose-ai-tools/issues/2608)) ([0304a1a](https://github.com/yschimke/compose-ai-tools/commit/0304a1a398f38c5dbc22081a3cdeacaaec7f61da))
* **figma-svg:** resolve Modifier.shadow elevation for drop-shadow export ([#2603](https://github.com/yschimke/compose-ai-tools/issues/2603)) ([2c6e3ba](https://github.com/yschimke/compose-ai-tools/commit/2c6e3ba52a2c18424f170191f9d4a5e408e4bdbd))
* resource-leak and subprocess-hang fixes from an architecture review ([#2611](https://github.com/yschimke/compose-ai-tools/issues/2611)) ([ff63c36](https://github.com/yschimke/compose-ai-tools/commit/ff63c36c93113bbb89bdb8bac35bc73ca497a464))
* **serve:** gate the SVG control on per-preview export availability ([#2605](https://github.com/yschimke/compose-ai-tools/issues/2605)) ([e0fd4be](https://github.com/yschimke/compose-ai-tools/commit/e0fd4beaddef1fc601446cd2d3b48da52ed8b40f))
* **serve:** re-pin overlays when the snapshot image loads ([#2607](https://github.com/yschimke/compose-ai-tools/issues/2607)) ([3651797](https://github.com/yschimke/compose-ai-tools/commit/365179778f44dbcdc920f24e232c043065c11c4a))

## [0.17.2](https://github.com/yschimke/compose-ai-tools/compare/v0.17.1...v0.17.2) (2026-07-20)


### Bug Fixes

* **daemon:** spawn the render daemon via a classpath [@argfile](https://github.com/argfile) to survive large modules ([#2601](https://github.com/yschimke/compose-ai-tools/issues/2601)) ([3e91712](https://github.com/yschimke/compose-ai-tools/commit/3e917124306a0866d1822971c54ea292dffb4a52))

## [0.17.1](https://github.com/yschimke/compose-ai-tools/compare/v0.17.0...v0.17.1) (2026-07-20)


### Bug Fixes

* **render:** localize CMP string resources for @Preview(locale=…) on desktop ([#2597](https://github.com/yschimke/compose-ai-tools/issues/2597)) ([17c86ba](https://github.com/yschimke/compose-ai-tools/commit/17c86ba6d077bdee6f67f2d114caf4c97c7e2d1f))

## [0.17.0](https://github.com/yschimke/compose-ai-tools/compare/v0.16.61...v0.17.0) (2026-07-20)


### Miscellaneous Chores

* release as 0.17.0 ([#2598](https://github.com/yschimke/compose-ai-tools/issues/2598)) ([ea005f1](https://github.com/yschimke/compose-ai-tools/commit/ea005f1cc1cb6df25298bb71c45b7d0436c55e2e))

## [0.16.61](https://github.com/yschimke/compose-ai-tools/compare/v0.16.60...v0.16.61) (2026-07-20)


### Bug Fixes

* **design-artifacts:** stamp spec group sections onto the built catalog manifest ([#2594](https://github.com/yschimke/compose-ai-tools/issues/2594)) ([355c571](https://github.com/yschimke/compose-ai-tools/commit/355c571780e161535fa5d951ff99156dea1fce28))

## [0.16.60](https://github.com/yschimke/compose-ai-tools/compare/v0.16.59...v0.16.60) (2026-07-20)


### Features

* **design-artifacts:** fold a borrowed catalog in as a re-themed tab (merge-catalog-section) ([#2586](https://github.com/yschimke/compose-ai-tools/issues/2586)) ([de451c9](https://github.com/yschimke/compose-ai-tools/commit/de451c9be9972672032838dda41b34e4bc392fb1))


### Bug Fixes

* **design-artifacts:** fold only nested assets when merging catalogs ([#2590](https://github.com/yschimke/compose-ai-tools/issues/2590)) ([574db23](https://github.com/yschimke/compose-ai-tools/commit/574db2337d3f3908297fb514eb8491714ca46ec7))
* **renderer:** propagate min-size bound onto the component, not just the wrapper box ([#2588](https://github.com/yschimke/compose-ai-tools/issues/2588)) ([2e9af6f](https://github.com/yschimke/compose-ai-tools/commit/2e9af6fc078a684cbb1a761f58aa9bbbe2fbdff0))

## [0.16.59](https://github.com/yschimke/compose-ai-tools/compare/v0.16.58...v0.16.59) (2026-07-20)


### Features

* **cli:** re-theme a published bundle into a drop-in re-themed bundle (render --res/--svg + repack) ([#2582](https://github.com/yschimke/compose-ai-tools/issues/2582)) ([0bfee3c](https://github.com/yschimke/compose-ai-tools/commit/0bfee3ce722802a318350a23031c1c9387ee5a77))


### Bug Fixes

* **deps:** update gradle minor/patch ([#2584](https://github.com/yschimke/compose-ai-tools/issues/2584)) ([cd1b54a](https://github.com/yschimke/compose-ai-tools/commit/cd1b54adbb9858b826d7972052708f2a56bf4234))
* **figma-svg:** retry Google-Fonts fetch so a cold-start blip doesn't strand a preview ([#2580](https://github.com/yschimke/compose-ai-tools/issues/2580)) ([d345215](https://github.com/yschimke/compose-ai-tools/commit/d3452151ab6c09310f8872634f681f3899e5089d))

## [0.16.58](https://github.com/yschimke/compose-ai-tools/compare/v0.16.57...v0.16.58) (2026-07-19)


### Features

* **serve:** surface the in-browser (Wasm) tier as its own viewer toggle ([#2575](https://github.com/yschimke/compose-ai-tools/issues/2575)) ([f71d502](https://github.com/yschimke/compose-ai-tools/commit/f71d502d0365f01602268881b0e66aa6915b641b))
* **theme:** attribute the shape leg of the M3 triad to component nodes ([#2574](https://github.com/yschimke/compose-ai-tools/issues/2574)) ([2d8f656](https://github.com/yschimke/compose-ai-tools/commit/2d8f656c17bc0fac06d606ec6e8798ea5aae4347))
* **theme:** capture the node shape leg of the M3 triad from the render ([#2578](https://github.com/yschimke/compose-ai-tools/issues/2578)) ([8160fd5](https://github.com/yschimke/compose-ai-tools/commit/8160fd524db01bb702c741f830af7e5949445409))


### Bug Fixes

* **design-artifacts:** carry figma-svg + wireframes from the --extra-renders bundle ([#2576](https://github.com/yschimke/compose-ai-tools/issues/2576)) ([d9bf043](https://github.com/yschimke/compose-ai-tools/commit/d9bf0433b9ac8c695d3c825ccba9235d7b02862e))

## [0.16.57](https://github.com/yschimke/compose-ai-tools/compare/v0.16.56...v0.16.57) (2026-07-19)


### Features

* **catalog:** infer each theme's supported light/dark mode(s) ([#2569](https://github.com/yschimke/compose-ai-tools/issues/2569)) ([a417c52](https://github.com/yschimke/compose-ai-tools/commit/a417c52bd56354775b1bc53af682f29cf4fa2980))
* **cli:** add `bundle render --knob` to re-theme a published bundle offline ([#2571](https://github.com/yschimke/compose-ai-tools/issues/2571)) ([9695daf](https://github.com/yschimke/compose-ai-tools/commit/9695dafabd613781fd184ff59ed568dff89b21b3))
* **design-catalog-m3:** decode an app-supplied palette on the theme.colors knob ([#2562](https://github.com/yschimke/compose-ai-tools/issues/2562)) ([52021c5](https://github.com/yschimke/compose-ai-tools/commit/52021c57b536fe9b7483306508e51c66d244f351))
* **design-catalog-m3:** re-skin catalog shapes & typography via theme knobs ([#2564](https://github.com/yschimke/compose-ai-tools/issues/2564)) ([220b5fd](https://github.com/yschimke/compose-ai-tools/commit/220b5fd45204a37372bcc5244d09b32a11806d28))
* **serve:** list app catalogs on the front page; keep cadence unlisted ([#2568](https://github.com/yschimke/compose-ai-tools/issues/2568)) ([2e5512f](https://github.com/yschimke/compose-ai-tools/commit/2e5512fa4ff6cd54f9a7a10afcccd3887a7254e0))
* **serve:** tab the catalog landing page by section ([#2561](https://github.com/yschimke/compose-ai-tools/issues/2561)) ([535c869](https://github.com/yschimke/compose-ai-tools/commit/535c869217a5536c2c09efd5ef99d44666516a92))


### Bug Fixes

* **design-artifacts:** link README htmlpreview URLs at the publishing repo ([#2567](https://github.com/yschimke/compose-ai-tools/issues/2567)) ([8a27d45](https://github.com/yschimke/compose-ai-tools/commit/8a27d45c43bed5260408bb57ecdde8f8d07fd8db))
* **wear-m3:** keep the catalog's own authored locales ([#2566](https://github.com/yschimke/compose-ai-tools/issues/2566)) ([f5ab9f9](https://github.com/yschimke/compose-ai-tools/commit/f5ab9f9d5a9b94f6d34ae7c6e2b490958465c98d))


### Performance Improvements

* **wear-m3:** shrink catalog resource payload 1.86 MB → 57 KB ([#2563](https://github.com/yschimke/compose-ai-tools/issues/2563)) ([86c0e8c](https://github.com/yschimke/compose-ai-tools/commit/86c0e8cebad146822695bc6b278f4bed303cee14))

## [0.16.56](https://github.com/yschimke/compose-ai-tools/compare/v0.16.55...v0.16.56) (2026-07-18)


### Bug Fixes

* **cli:** carry the android resource payload into split per-preview bundles ([#2559](https://github.com/yschimke/compose-ai-tools/issues/2559)) ([6c3ee07](https://github.com/yschimke/compose-ai-tools/commit/6c3ee07ec57c3d6e8ae6fc0607c05fc868c9c564))

## [0.16.55](https://github.com/yschimke/compose-ai-tools/compare/v0.16.54...v0.16.55) (2026-07-18)


### Features

* **daemon:** Android recording assertions — textEquals, role/text targets, pixels ([#2519](https://github.com/yschimke/compose-ai-tools/issues/2519)) ([#2549](https://github.com/yschimke/compose-ai-tools/issues/2549)) ([5d08201](https://github.com/yschimke/compose-ai-tools/commit/5d08201668c599d32e09586d9ba64c741fe00181))
* **deploy/image:** zero-downtime preview updates via docker-rollout ([#2557](https://github.com/yschimke/compose-ai-tools/issues/2557)) ([57b5a66](https://github.com/yschimke/compose-ai-tools/commit/57b5a662af72b76e889425aede5a6897340bf950))
* **overrides:** honour wrapped-axis size bounds in the Android backend and standalone renderer ([#2554](https://github.com/yschimke/compose-ai-tools/issues/2554)) ([0fe519f](https://github.com/yschimke/compose-ai-tools/commit/0fe519f43011223bd3b2081b814d161fa4016c90))
* **serve:** make the preview viewer responsive on mobile ([#2547](https://github.com/yschimke/compose-ai-tools/issues/2547)) ([1bc34ec](https://github.com/yschimke/compose-ai-tools/commit/1bc34ec8d22b5c1085c02a79d2f6634bcc35a2ec))
* **serve:** reorganize preview overrides into sticky collapsible sections ([#2550](https://github.com/yschimke/compose-ai-tools/issues/2550)) ([cc8e2c8](https://github.com/yschimke/compose-ai-tools/commit/cc8e2c8fbf2c026f5118a3791dc3e6e6228f29f0))
* **serve:** surface version on the home page and catalog provenance ([#2553](https://github.com/yschimke/compose-ai-tools/issues/2553)) ([15ee1ba](https://github.com/yschimke/compose-ai-tools/commit/15ee1ba2d2e3d2adeded67c8d2f2b32aec36c250))


### Bug Fixes

* **renderer:** render private @PreviewParameter providers without sinking the shard ([#2548](https://github.com/yschimke/compose-ai-tools/issues/2548)) ([c60f9ea](https://github.com/yschimke/compose-ai-tools/commit/c60f9ea0cf3ca8f171ce3be13b05894871d2931f))

## [0.16.54](https://github.com/yschimke/compose-ai-tools/compare/v0.16.53...v0.16.54) (2026-07-18)


### Features

* add BuildFetch remote Gradle build cache ([#2532](https://github.com/yschimke/compose-ai-tools/issues/2532)) ([0ebc476](https://github.com/yschimke/compose-ai-tools/commit/0ebc47667d0a8caf462edfddfc4cafef1f7f52ca))
* capture imperative control draws as editable SVG instead of rastering ([#2526](https://github.com/yschimke/compose-ai-tools/issues/2526)) ([851777a](https://github.com/yschimke/compose-ai-tools/commit/851777ac8e9429e266c29b326fa6f0e8a6b99b0b))
* carry stroke cap/join through draw capture as stroke-linecap/linejoin ([#2538](https://github.com/yschimke/compose-ai-tools/issues/2538)) ([f618b49](https://github.com/yschimke/compose-ai-tools/commit/f618b495177d5c5dd6edc930dce3974a6563d02f))
* compose/figma-svg output from render, bundles, and a VS Code copy button ([#2530](https://github.com/yschimke/compose-ai-tools/issues/2530)) ([66348d4](https://github.com/yschimke/compose-ai-tools/commit/66348d41ed40570049e9a886e21cf5dcd37e0962))
* **design-artifacts:** bind Code Connect params to Figma variant properties ([#2531](https://github.com/yschimke/compose-ai-tools/issues/2531)) ([5e3cc55](https://github.com/yschimke/compose-ai-tools/commit/5e3cc55ee86fb85b2ad6df354d823a840c008908))
* **design-artifacts:** emit Figma Code Connect mappings from the catalog export ([#2524](https://github.com/yschimke/compose-ai-tools/issues/2524)) ([9ad3346](https://github.com/yschimke/compose-ai-tools/commit/9ad33464dfbc506a28c475136d05094f2e1d6f23))
* **design-artifacts:** map Code Connect to the real composable, not the @Preview ([#2525](https://github.com/yschimke/compose-ai-tools/issues/2525)) ([4ef47d6](https://github.com/yschimke/compose-ai-tools/commit/4ef47d610014e9c6a66695392b59b2e9b60d934f))
* **discovery:** capture target composable parameters for Code Connect call sites ([#2528](https://github.com/yschimke/compose-ai-tools/issues/2528)) ([9d2e24e](https://github.com/yschimke/compose-ai-tools/commit/9d2e24e48a3fb2f6144af0e7c6324725057b25df))
* **samples:** now-playing container transform with lookahead debug overlay ([#2535](https://github.com/yschimke/compose-ai-tools/issues/2535)) ([00e268e](https://github.com/yschimke/compose-ai-tools/commit/00e268e5b17ef2d45fc34c2fc9a633e787735f23))
* **serve:** rework the preview.coo.ee overrides bar ([#2544](https://github.com/yschimke/compose-ai-tools/issues/2544)) ([c48ef9d](https://github.com/yschimke/compose-ai-tools/commit/c48ef9d22af012bce011eb9ef8ea35129fb28f4c))
* **serve:** serve inline SVG from iframe.html for DOM-capture visual tools ([#2522](https://github.com/yschimke/compose-ai-tools/issues/2522)) ([47b4385](https://github.com/yschimke/compose-ai-tools/commit/47b4385a392c506bdd59cfbb118db9368a668fc7))
* vectorize Slider chrome via draw-capture instead of rastering by name ([#2539](https://github.com/yschimke/compose-ai-tools/issues/2539)) ([ca5800d](https://github.com/yschimke/compose-ai-tools/commit/ca5800d9a29f8c32e5168cf3e043d1cf4dfd0e97))


### Bug Fixes

* **catalog:** make Live Compose stickers interactive via LocalInspectionMode ([#2529](https://github.com/yschimke/compose-ai-tools/issues/2529)) ([eb6ca63](https://github.com/yschimke/compose-ai-tools/commit/eb6ca63fe2ee8dc29e53e24808df11e8821d5667))
* **daemon:** apply missing-resource fallback on the Android interactive held path ([#2545](https://github.com/yschimke/compose-ai-tools/issues/2545)) ([e922d2b](https://github.com/yschimke/compose-ai-tools/commit/e922d2b80e4a8cc1f8fc7ad262d7c06e527afb05))
* size draw capture to placed bounds so touch-inflated controls aren't shrunk ([#2536](https://github.com/yschimke/compose-ai-tools/issues/2536)) ([c8d85e4](https://github.com/yschimke/compose-ai-tools/commit/c8d85e4dfa2f7751e9b5cc1b9a9bdecf890703f2))

## [0.16.53](https://github.com/yschimke/compose-ai-tools/compare/v0.16.52...v0.16.53) (2026-07-17)


### Features

* **compare:** add override controls to the PNG-vs-SVG compare page ([#2518](https://github.com/yschimke/compose-ai-tools/issues/2518)) ([ead0f82](https://github.com/yschimke/compose-ai-tools/commit/ead0f82eff5125e26f55877edf239936e4954e5d))
* **mcp:** Storybook-compatible MCP profile (--storybook) ([#2517](https://github.com/yschimke/compose-ai-tools/issues/2517)) ([975d356](https://github.com/yschimke/compose-ai-tools/commit/975d3568fd4b10302cbb434dd52c22510be1e71f))


### Bug Fixes

* **figma-svg:** apply the render's font scale to exported text ([#2520](https://github.com/yschimke/compose-ai-tools/issues/2520)) ([5a95cd5](https://github.com/yschimke/compose-ai-tools/commit/5a95cd5dd2c5c53d15de4d977de21b1346316e82))
* **figma-svg:** keep Wear scaling-list card labels as editable text ([#2514](https://github.com/yschimke/compose-ai-tools/issues/2514)) ([f2db7f2](https://github.com/yschimke/compose-ai-tools/commit/f2db7f24b9d9e41b2baae1249f148e2157b11e83))
* **figma-svg:** round vectorized Wear scaling-card corners + small cleanups ([#2516](https://github.com/yschimke/compose-ai-tools/issues/2516)) ([ad1fc10](https://github.com/yschimke/compose-ai-tools/commit/ad1fc10acb2f6b56803ae51f4d543e5e93013320))
* **serve:** surface the live lane's original failure instead of a bare input error ([#2515](https://github.com/yschimke/compose-ai-tools/issues/2515)) ([6477b07](https://github.com/yschimke/compose-ai-tools/commit/6477b074ced55b03a6be43856878634aa9d970e8))

## [0.16.52](https://github.com/yschimke/compose-ai-tools/compare/v0.16.51...v0.16.52) (2026-07-16)


### Bug Fixes

* **desktop:** run the desktop preview JVM as a macOS background agent ([#2510](https://github.com/yschimke/compose-ai-tools/issues/2510)) ([c48209d](https://github.com/yschimke/compose-ai-tools/commit/c48209d87c435cc551a07b0fbc417787d32d49c1))
* **figma-svg:** match opaque raster components case-sensitively ([#2512](https://github.com/yschimke/compose-ai-tools/issues/2512)) ([f9dcb21](https://github.com/yschimke/compose-ai-tools/commit/f9dcb2156e2a41e35ef49e6128bcd43005950030))
* **serve:** re-enable Live Compose axis controls on a catalog live session ([#2511](https://github.com/yschimke/compose-ai-tools/issues/2511)) ([bbc7f5c](https://github.com/yschimke/compose-ai-tools/commit/bbc7f5c97765337e98cb1079c15c92ac7d351a4f))

## [0.16.51](https://github.com/yschimke/compose-ai-tools/compare/v0.16.50...v0.16.51) (2026-07-16)


### Features

* **figma-svg:** vectorize ImageVector icons in the layered SVG export ([#2504](https://github.com/yschimke/compose-ai-tools/issues/2504)) ([d8b0080](https://github.com/yschimke/compose-ai-tools/commit/d8b00800d3084c65d14283107d3a1987e8ed3fc0))


### Bug Fixes

* **daemon:** invalidate cached launch descriptor on schema bump ([#2507](https://github.com/yschimke/compose-ai-tools/issues/2507)) ([d8c1faa](https://github.com/yschimke/compose-ai-tools/commit/d8c1faa2daf9127894af676ffea2b50e37b27f88))
* **daemon:** make missing-resource placeholder opt-in (serve/bundle-daemon only) ([#2503](https://github.com/yschimke/compose-ai-tools/issues/2503)) ([b02f47f](https://github.com/yschimke/compose-ai-tools/commit/b02f47f42bd9275bd3f2e315ab0f628eaf17572c))
* **figma-svg:** apply the icon tint and raster icons with unrepresentable paths ([#2505](https://github.com/yschimke/compose-ai-tools/issues/2505)) ([86140f2](https://github.com/yschimke/compose-ai-tools/commit/86140f2dbcc0572a2b9ef1df2eee9135dd9f122f))
* **figma-svg:** raster mixed-paint icon paths and probe the intrinsic tint ([#2506](https://github.com/yschimke/compose-ai-tools/issues/2506)) ([77de77e](https://github.com/yschimke/compose-ai-tools/commit/77de77e16eaac66e47b1b809bf981cfca0d531dc))
* **serve:** keep the live render lane up for knob overrides and Wear ([#2508](https://github.com/yschimke/compose-ai-tools/issues/2508)) ([e06c639](https://github.com/yschimke/compose-ai-tools/commit/e06c639e7a3433e8bfa9bd9b9c1d43feacecd47a))

## [0.16.50](https://github.com/yschimke/compose-ai-tools/compare/v0.16.49...v0.16.50) (2026-07-15)


### Features

* **samples:** add compose-m3 RadioButton unselected state variant ([#2497](https://github.com/yschimke/compose-ai-tools/issues/2497)) ([6091e95](https://github.com/yschimke/compose-ai-tools/commit/6091e95e11b5ed85e136f063fc67812e8b67742b))
* **serve:** fold component states into one grid card + add a viewer state switcher ([#2496](https://github.com/yschimke/compose-ai-tools/issues/2496)) ([f2c6789](https://github.com/yschimke/compose-ai-tools/commit/f2c6789ba310a486e2330d66c39dbbf2d3983b64))
* **serve:** make the theme.font override an autocompleting Google Fonts field ([#2495](https://github.com/yschimke/compose-ai-tools/issues/2495)) ([7250125](https://github.com/yschimke/compose-ai-tools/commit/7250125bd0e1607377b94b8bdc49eb85afc3b0b4))


### Bug Fixes

* **bundle:** carry + load app resources for classic Android previews ([#2498](https://github.com/yschimke/compose-ai-tools/issues/2498)) ([ee16896](https://github.com/yschimke/compose-ai-tools/commit/ee168969fc915ac158b951281d14ae7a069d4f9b))

## [0.16.49](https://github.com/yschimke/compose-ai-tools/compare/v0.16.48...v0.16.49) (2026-07-15)


### Features

* **bundle:** content-crop sticker PNGs in `bundle split` so exported wear stickers are tight ([#2489](https://github.com/yschimke/compose-ai-tools/issues/2489)) ([7e2d9f5](https://github.com/yschimke/compose-ai-tools/commit/7e2d9f58c0737c08bc8b162482fcdd110d77aa50))
* **catalog:** font + palette theme overrides on clean previews ([#2490](https://github.com/yschimke/compose-ai-tools/issues/2490)) ([49140d1](https://github.com/yschimke/compose-ai-tools/commit/49140d10c2900ec1e320a30420643fcb2797fc16))
* **catalog:** honour theme.font / theme.colors in the Wasm viewer ([#2491](https://github.com/yschimke/compose-ai-tools/issues/2491)) ([b0bc64b](https://github.com/yschimke/compose-ai-tools/commit/b0bc64b34c7da43457c039adbad8120a63abb0aa))


### Bug Fixes

* **design-artifacts:** bridge live preview ids for un-themed state-variant catalogs ([#2492](https://github.com/yschimke/compose-ai-tools/issues/2492)) ([adaa867](https://github.com/yschimke/compose-ai-tools/commit/adaa867d95fa416659b0a4e6eac278270db5b137))

## [0.16.48](https://github.com/yschimke/compose-ai-tools/compare/v0.16.47...v0.16.48) (2026-07-15)


### Features

* **catalog:** whole-object + @ShapeCatalog theme catalogs; Roboto Flex default ([#2485](https://github.com/yschimke/compose-ai-tools/issues/2485)) ([4416933](https://github.com/yschimke/compose-ai-tools/commit/441693384a1ccbbcdffb2257b80989617b74b70e))
* **design-artifacts:** static preview embeds + fix remote OutlinedButton ([#2479](https://github.com/yschimke/compose-ai-tools/issues/2479)) ([e459a9f](https://github.com/yschimke/compose-ai-tools/commit/e459a9f27558f6b3156b332930fd86a31941fbf9))
* **design-catalog-remote-m3:** sticker the Wear widget container via glance-wear preview tooling ([#2486](https://github.com/yschimke/compose-ai-tools/issues/2486)) ([2adc8aa](https://github.com/yschimke/compose-ai-tools/commit/2adc8aad17502f825c23ea0c43b6acae47474795))
* **samples:** add wear-m3 OutlinedCard sticker so outlined cards pair outlined↔outlined ([#2484](https://github.com/yschimke/compose-ai-tools/issues/2484)) ([4d07984](https://github.com/yschimke/compose-ai-tools/commit/4d0798496984d519cf0f192ea1345e54db6dfbf0))
* **serve:** add an "Apps" front-page section and fix the near-dead theme toggle ([#2480](https://github.com/yschimke/compose-ai-tools/issues/2480)) ([54bca95](https://github.com/yschimke/compose-ai-tools/commit/54bca95e02d01de6adc65e9dfd5218cf83506a22))
* **serve:** swap catalog previews between light/dark in place instead of filtering ([#2481](https://github.com/yschimke/compose-ai-tools/issues/2481)) ([7651bde](https://github.com/yschimke/compose-ai-tools/commit/7651bded98ff975e9bf25bde91a71795cce9ec35))


### Bug Fixes

* **serve:** crop catalog thumbnails to the component box so Wear stickers aren't a speck ([#2482](https://github.com/yschimke/compose-ai-tools/issues/2482)) ([324fcd4](https://github.com/yschimke/compose-ai-tools/commit/324fcd453c7aa0c86785bd01b6bf74c8fa5d234a))

## [0.16.47](https://github.com/yschimke/compose-ai-tools/compare/v0.16.46...v0.16.47) (2026-07-14)


### Features

* **deploy:** default the preview container to unbounded memory so the live-seat budget scales to the box ([#2476](https://github.com/yschimke/compose-ai-tools/issues/2476)) ([a3af39d](https://github.com/yschimke/compose-ai-tools/commit/a3af39dc41cd0c5d8ca70ea6a0d1b623d57adaa5))
* **samples:** remote-m3 ↔ wear-m3 catalog parity + cross-system compare page ([#2474](https://github.com/yschimke/compose-ai-tools/issues/2474)) ([6b33824](https://github.com/yschimke/compose-ai-tools/commit/6b33824c3fcc3b7095d4f0d6abfe8e8407fe85b7))
* **serve:** weight live seats by backend and auto-size the budget from box memory ([#2473](https://github.com/yschimke/compose-ai-tools/issues/2473)) ([f00b5fc](https://github.com/yschimke/compose-ai-tools/commit/f00b5fcab904901508c9745e7058be156e7a0810))


### Bug Fixes

* **deps:** update gradle minor/patch ([#2457](https://github.com/yschimke/compose-ai-tools/issues/2457)) ([bf8c7d3](https://github.com/yschimke/compose-ai-tools/commit/bf8c7d3f16f564dbdf99ab2790acc7b6d740bf68))
* **remotecompose:** track compose-remote alpha14 RemoteDensity.from signature ([#2475](https://github.com/yschimke/compose-ai-tools/issues/2475)) ([baa723c](https://github.com/yschimke/compose-ai-tools/commit/baa723c720241bfcb1fc128013d71572a8f1398d))

## [0.16.46](https://github.com/yschimke/compose-ai-tools/compare/v0.16.45...v0.16.46) (2026-07-13)


### Features

* **layoutinspector:** flatten synthetic SVG layers and inherit composable names ([#2469](https://github.com/yschimke/compose-ai-tools/issues/2469)) ([35e9643](https://github.com/yschimke/compose-ai-tools/commit/35e964332e514b61942e02630f84f24ed48f95b7))
* **serve:** copy PNG or SVG artefact to clipboard from the viewer ([#2467](https://github.com/yschimke/compose-ai-tools/issues/2467)) ([0cc65bf](https://github.com/yschimke/compose-ai-tools/commit/0cc65bf819fae6874570d2d230aa98ae3d3bd2f7))


### Bug Fixes

* **figma-svg:** XML-escape [@font-face](https://github.com/font-face) family names in the layered SVG ([#2466](https://github.com/yschimke/compose-ai-tools/issues/2466)) ([4b932d7](https://github.com/yschimke/compose-ai-tools/commit/4b932d7e5437c967012823c42bb52eecd89cf046))
* **layoutinspector:** drop LayoutNode fallback so SVG layers keep their layout identity ([#2471](https://github.com/yschimke/compose-ai-tools/issues/2471)) ([1a43e81](https://github.com/yschimke/compose-ai-tools/commit/1a43e817980b0c5086cd423524c13869d880220a))
* **layoutinspector:** key SVG raster matching off own component, not inherited name ([#2470](https://github.com/yschimke/compose-ai-tools/issues/2470)) ([c5578e2](https://github.com/yschimke/compose-ai-tools/commit/c5578e255c6a0fddc5025042f40af448c6f12db0))
* **layoutinspector:** strip MeasurePolicy suffix from SVG layer names ([#2468](https://github.com/yschimke/compose-ai-tools/issues/2468)) ([70718d6](https://github.com/yschimke/compose-ai-tools/commit/70718d6ff1325589d5267412197d1456e4b5e740))

## [0.16.45](https://github.com/yschimke/compose-ai-tools/compare/v0.16.44...v0.16.45) (2026-07-13)


### Features

* **catalog:** render a downloadable GoogleFont (Orbitron) in the wasm + desktop tiers ([#2456](https://github.com/yschimke/compose-ai-tools/issues/2456)) ([05b0274](https://github.com/yschimke/compose-ai-tools/commit/05b02747506f4a7a8f79d1f7866f220d866c01e3))
* **design-artifacts:** crop catalog stickers to the component in the gallery + compare ([#2464](https://github.com/yschimke/compose-ai-tools/issues/2464)) ([fefcc68](https://github.com/yschimke/compose-ai-tools/commit/fefcc6812a9a8c98ae953274ecdbc796e27e1b6c))
* **design-artifacts:** render downloadable GoogleFonts in the wasm/desktop catalog tiers ([#2455](https://github.com/yschimke/compose-ai-tools/issues/2455)) ([f5ed52c](https://github.com/yschimke/compose-ai-tools/commit/f5ed52c4c20dd6045573725b615b7d433cf49b67))
* **serve:** render wear-m3 live via an Android daemon so the SVG lane is per-variant ([#2460](https://github.com/yschimke/compose-ai-tools/issues/2460)) ([edd2ec3](https://github.com/yschimke/compose-ai-tools/commit/edd2ec3b98b22f89a20e52337398b2ee6279253e))


### Bug Fixes

* **deps:** update dependency org.apache.pdfbox:fontbox to v3 ([#2454](https://github.com/yschimke/compose-ai-tools/issues/2454)) ([bbdb917](https://github.com/yschimke/compose-ai-tools/commit/bbdb917604e24465828eb603f0fb3fc3d4b0846a))
* **deps:** update gradle minor/patch ([#2453](https://github.com/yschimke/compose-ai-tools/issues/2453)) ([d1911f2](https://github.com/yschimke/compose-ai-tools/commit/d1911f2b6334feb30eb52a8eebfad076afbd429b))
* **design-artifacts:** preserve catalog-token sheets when filtering non-raster previews ([#2459](https://github.com/yschimke/compose-ai-tools/issues/2459)) ([602fb2d](https://github.com/yschimke/compose-ai-tools/commit/602fb2db4ef260b32eafb3a723d6aafb52bc8388))
* **design-artifacts:** skip animated-GIF previews in the catalog export ([#2458](https://github.com/yschimke/compose-ai-tools/issues/2458)) ([0cef01d](https://github.com/yschimke/compose-ai-tools/commit/0cef01d7ab609dd4fb97b190e63c3285b25d6895))

## [0.16.44](https://github.com/yschimke/compose-ai-tools/compare/v0.16.43...v0.16.44) (2026-07-12)


### Features

* **serve:** make local Gradle discovery opt-in via --discover ([#2451](https://github.com/yschimke/compose-ai-tools/issues/2451)) ([460ad9c](https://github.com/yschimke/compose-ai-tools/commit/460ad9c61fe62eff61b892e986a8d5db77e749f5))


### Bug Fixes

* **serve:** render SVG on the daemon so dark variants aren't served the light vector ([#2448](https://github.com/yschimke/compose-ai-tools/issues/2448)) ([8ecdd47](https://github.com/yschimke/compose-ai-tools/commit/8ecdd47a548fc8492625c5672478953f86f06624))
* **serve:** separate stage background theme from the Light/Dark filter axis and sync it to the Theme choice ([#2450](https://github.com/yschimke/compose-ai-tools/issues/2450)) ([c76fd93](https://github.com/yschimke/compose-ai-tools/commit/c76fd93224b54c5dd079ed44dbc203da65924fef))
* **serve:** stage background follows the preview theme; Wear is dark-first ([#2449](https://github.com/yschimke/compose-ai-tools/issues/2449)) ([8bb22cc](https://github.com/yschimke/compose-ai-tools/commit/8bb22cc81395cfdf57b9a534716cf33200d78d94))

## [0.16.43](https://github.com/yschimke/compose-ai-tools/compare/v0.16.42...v0.16.43) (2026-07-12)


### Features

* **deploy:** bake Caddyfile into a Watchtower-watched image ([#2445](https://github.com/yschimke/compose-ai-tools/issues/2445)) ([d5fb4f7](https://github.com/yschimke/compose-ai-tools/commit/d5fb4f7a29a2db969c7e42728f0f65ab126e1dd6))


### Bug Fixes

* **ci:** boot serve-lanes module-less so the daemon actually comes up ([#2446](https://github.com/yschimke/compose-ai-tools/issues/2446)) ([62b6d93](https://github.com/yschimke/compose-ai-tools/commit/62b6d93405e87532235181f5c9013d5a3365b738))

## [0.16.42](https://github.com/yschimke/compose-ai-tools/compare/v0.16.41...v0.16.42) (2026-07-12)


### Features

* **serve:** e2e-test every render lane's overrides + surface mode-activation errors ([#2443](https://github.com/yschimke/compose-ai-tools/issues/2443)) ([fc5c56a](https://github.com/yschimke/compose-ai-tools/commit/fc5c56a96f4d1bda8bbe8c41fa39a829cd920573))
* **serve:** make figma-svg-long re-render override-aware ([#2442](https://github.com/yschimke/compose-ai-tools/issues/2442)) ([51be959](https://github.com/yschimke/compose-ai-tools/commit/51be9593404bcc4f0d4c725e2032f91a7f63e63e))


### Bug Fixes

* **deploy:** drop Caddy flush_interval -1 so aborted renders cancel ([#2441](https://github.com/yschimke/compose-ai-tools/issues/2441)) ([072049c](https://github.com/yschimke/compose-ai-tools/commit/072049c9a7fd35ca9768abac77c090f2ecb3f8ca))
* **deploy:** make Caddy WebSocket-safe so Live Compose /ws/ streams ([#2440](https://github.com/yschimke/compose-ai-tools/issues/2440)) ([6d30996](https://github.com/yschimke/compose-ai-tools/commit/6d30996a9f109e33b1918772bb8459454cc35171))

## [0.16.41](https://github.com/yschimke/compose-ai-tools/compare/v0.16.40...v0.16.41) (2026-07-12)


### Features

* **daemon:** serve Wear scroll-slice capsule via figma-svg-long + viewer toggle ([#2436](https://github.com/yschimke/compose-ai-tools/issues/2436)) ([bcd1059](https://github.com/yschimke/compose-ai-tools/commit/bcd1059604ed8e0c5f422b7286ac0850671d844c))
* **design-catalog-m3:** transparent component stickers, text specimens keep a surface ([#2432](https://github.com/yschimke/compose-ai-tools/issues/2432)) ([5649f6c](https://github.com/yschimke/compose-ai-tools/commit/5649f6c4e5a5cd7ea3d745cd025842753bd43732))
* **layoutinspector:** slice-stitch real Wear preview into a tall capsule SVG ([#2430](https://github.com/yschimke/compose-ai-tools/issues/2430)) ([2faab0c](https://github.com/yschimke/compose-ai-tools/commit/2faab0c281656e410213a2a4bdb255c3677e443a))
* **serve:** default sticker backing to a solid surface, add Background/Transparent toggle ([#2435](https://github.com/yschimke/compose-ai-tools/issues/2435)) ([2ec6a2e](https://github.com/yschimke/compose-ai-tools/commit/2ec6a2e76bf18aae4223fbb9d52a1042c09559b8))
* **wear:** publish wear-preview-runtime for isolated TLC item scaling ([#2433](https://github.com/yschimke/compose-ai-tools/issues/2433)) ([186312d](https://github.com/yschimke/compose-ai-tools/commit/186312dee62633a6ad567efa41974d292c021344))


### Bug Fixes

* **daemon:** wrap-height Android previews instead of clamping to 320px ([#2434](https://github.com/yschimke/compose-ai-tools/issues/2434)) ([4d81128](https://github.com/yschimke/compose-ai-tools/commit/4d81128c6491f06101637a8aa20abf7169c87bf0))
* **serve:** keep transparent catalog stickers legible via theme-aware backing ([#2437](https://github.com/yschimke/compose-ai-tools/issues/2437)) ([5af3aac](https://github.com/yschimke/compose-ai-tools/commit/5af3aac266a29619cb4caae424a66da6d4cd002d))

## [0.16.40](https://github.com/yschimke/compose-ai-tools/compare/v0.16.39...v0.16.40) (2026-07-11)


### Features

* **overrides:** fake-clock injector for deterministic time-dependent previews ([#2428](https://github.com/yschimke/compose-ai-tools/issues/2428)) ([f3a65f2](https://github.com/yschimke/compose-ai-tools/commit/f3a65f250a2535a62389f3aa474476a8434949a3))
* **serve:** re-fetch catalog branches on change so a live server stays fresh ([#2425](https://github.com/yschimke/compose-ai-tools/issues/2425)) ([d72f4ce](https://github.com/yschimke/compose-ai-tools/commit/d72f4ce4763a7cbe3e7354544f6ef69d4f86b8c8))
* **serve:** wrap-mode preview boxes to cut wasted space ([#2427](https://github.com/yschimke/compose-ai-tools/issues/2427)) ([a3faac3](https://github.com/yschimke/compose-ai-tools/commit/a3faac34c120cb9ce3789a1338df7762e65b3f9d))


### Bug Fixes

* **serve:** set render outputDir so the bundle daemon registers figma-svg ([#2429](https://github.com/yschimke/compose-ai-tools/issues/2429)) ([3851b93](https://github.com/yschimke/compose-ai-tools/commit/3851b9315fd9e87dd00812cdf47e27ebba23e539))

## [0.16.39](https://github.com/yschimke/compose-ai-tools/compare/v0.16.38...v0.16.39) (2026-07-11)


### Features

* **serve:** GC long-idle suspended forked sessions and prune their worktrees ([#2422](https://github.com/yschimke/compose-ai-tools/issues/2422)) ([979afbe](https://github.com/yschimke/compose-ai-tools/commit/979afbe9924437021c238cc4db79b7f3d3a3bd4a))


### Bug Fixes

* **figma-svg:** recover zero-area bounds so detached nodes don't collapse the SVG ([#2421](https://github.com/yschimke/compose-ai-tools/issues/2421)) ([9ecf454](https://github.com/yschimke/compose-ai-tools/commit/9ecf454eefc629bfa5e2ee68c54f5bf321402e43))

## [0.16.38](https://github.com/yschimke/compose-ai-tools/compare/v0.16.37...v0.16.38) (2026-07-11)


### Features

* **gradle:** add --preview name filter to composePreviewRender ([#2410](https://github.com/yschimke/compose-ai-tools/issues/2410)) ([a0a3333](https://github.com/yschimke/compose-ai-tools/commit/a0a3333ffb7c12b581555e67faa74b0154ec1b8d))
* **serve:** add size overrides (Fixed/Max/Min/Within) to the preview page ([#2416](https://github.com/yschimke/compose-ai-tools/issues/2416)) ([ee8f3be](https://github.com/yschimke/compose-ai-tools/commit/ee8f3bede4d240633c471fc3b78ab044661f60e0))
* **serve:** apply author-declared knob overrides in the Wasm tier ([#2414](https://github.com/yschimke/compose-ai-tools/issues/2414)) ([6c680d6](https://github.com/yschimke/compose-ai-tools/commit/6c680d65aac09f5ddf7618342c43f5aca25070ea))
* **serve:** expose a Storybook-compatible index.json + iframe.html surface ([#2413](https://github.com/yschimke/compose-ai-tools/issues/2413)) ([f8c3359](https://github.com/yschimke/compose-ai-tools/commit/f8c33596a46e5116186b5cfaa867f63ca3a0efc4))
* **slots:** record slot scope (Row/Column/Box/Lazy) and scrolling ([#2411](https://github.com/yschimke/compose-ai-tools/issues/2411)) ([d0cbc7d](https://github.com/yschimke/compose-ai-tools/commit/d0cbc7d3f97d040547e8fc8ecdb29997c19491c0))
* **wear:** capsule clip + reduce-motion for the Wear scroll-SVG export ([#2412](https://github.com/yschimke/compose-ai-tools/issues/2412)) ([576ae69](https://github.com/yschimke/compose-ai-tools/commit/576ae696453c0a55d59d65fb00d8a45304a91072))


### Bug Fixes

* **figma-svg:** mirror the final render setup in the Android scroll-SVG probe ([#2406](https://github.com/yschimke/compose-ai-tools/issues/2406)) ([a614a29](https://github.com/yschimke/compose-ai-tools/commit/a614a2901c528bd3aae0dbff77a5c031f07dc3af))
* **mcp:** rescan descriptor index on a miss instead of caching the negative ([#2407](https://github.com/yschimke/compose-ai-tools/issues/2407)) ([ff94051](https://github.com/yschimke/compose-ai-tools/commit/ff94051a8fcb2f1fa897180d5612c5de6fe0c7dc))
* **serve:** enable figma-svg data products so override SVG renders ([#2418](https://github.com/yschimke/compose-ai-tools/issues/2418)) ([bbf2410](https://github.com/yschimke/compose-ai-tools/commit/bbf24104a5b297e361dae7e0d9d256430190457d))
* **serve:** short-circuit SVG render when figma-svg is unavailable ([#2419](https://github.com/yschimke/compose-ai-tools/issues/2419)) ([3ac7843](https://github.com/yschimke/compose-ai-tools/commit/3ac7843e30a0dc0490c264f49d988ea5ca7c7391))
* **vscode:** gate exportPreviewBundle on composePreview.enabled too ([#2417](https://github.com/yschimke/compose-ai-tools/issues/2417)) ([a21fcb3](https://github.com/yschimke/compose-ai-tools/commit/a21fcb3382101469af070a7e7fc729ab898e0269))
* **vscode:** honor composePreview.enabled=false in task scheduling ([#2415](https://github.com/yschimke/compose-ai-tools/issues/2415)) ([1754b80](https://github.com/yschimke/compose-ai-tools/commit/1754b80ff29ee09204a6212f42722052dbbea314))

## [0.16.37](https://github.com/yschimke/compose-ai-tools/compare/v0.16.36...v0.16.37) (2026-07-11)


### Features

* **figma-svg:** export Wear curved TimeText as an SVG textPath ([#2395](https://github.com/yschimke/compose-ai-tools/issues/2395)) ([8e1c233](https://github.com/yschimke/compose-ai-tools/commit/8e1c233dfe4e32b831d92789af8908541a19bb33))
* **figma-svg:** full-page scrolling SVG on Android + raster/cache fixes ([#2405](https://github.com/yschimke/compose-ai-tools/issues/2405)) ([022acf4](https://github.com/yschimke/compose-ai-tools/commit/022acf4b5537fbbfcc4184e4bb9fadc6df118f21))
* **figma-svg:** full-page SVG for scrolling previews (compose/figma-svg-long) ([#2399](https://github.com/yschimke/compose-ai-tools/issues/2399)) ([edc1983](https://github.com/yschimke/compose-ai-tools/commit/edc198321ef396e28bc0c9ef404e6899b88a4a55))
* **serve:** collapsible overrides drawer + component nav drawer in the viewer ([#2400](https://github.com/yschimke/compose-ai-tools/issues/2400)) ([58eba7c](https://github.com/yschimke/compose-ai-tools/commit/58eba7c7a7cb9fcbb652e3057a5de6755e5624f7))
* **serve:** register cadence catalog for preview.coo.ee ([#2396](https://github.com/yschimke/compose-ai-tools/issues/2396)) ([6761a11](https://github.com/yschimke/compose-ai-tools/commit/6761a11a29f5f7962f57ca4acdbc8a92f4d4da79))


### Bug Fixes

* **build:** publish data-preview-overrides modules for bundle-render e2e ([#2402](https://github.com/yschimke/compose-ai-tools/issues/2402)) ([2cceead](https://github.com/yschimke/compose-ai-tools/commit/2cceeadb93ad1dbf509dc64ea16c73ec94ac28ab))
* **mcp:** resolve daemon descriptors for projectDir-remapped modules; bump stale descriptor schema check ([#2397](https://github.com/yschimke/compose-ai-tools/issues/2397)) ([705f16a](https://github.com/yschimke/compose-ai-tools/commit/705f16a855d52345fded9b552ef4391075b4d461))
* **serve:** carry named-knob overrides through the previewId render path ([#2401](https://github.com/yschimke/compose-ai-tools/issues/2401)) ([ab32ea0](https://github.com/yschimke/compose-ai-tools/commit/ab32ea0c3f8689099985cf0d946a102be1cab054))
* **serve:** merge previewId override bags instead of replacing base ([#2403](https://github.com/yschimke/compose-ai-tools/issues/2403)) ([0549818](https://github.com/yschimke/compose-ai-tools/commit/0549818ee0b9586a0db850b941bac06b1e1ae246))
* **wear-catalog:** centre component stickers in the pinned Wear canvas ([#2404](https://github.com/yschimke/compose-ai-tools/issues/2404)) ([01ed4bd](https://github.com/yschimke/compose-ai-tools/commit/01ed4bd026748e85cefcf7d09903aacb8e30d3fa))

## [0.16.36](https://github.com/yschimke/compose-ai-tools/compare/v0.16.35...v0.16.36) (2026-07-11)


### Features

* **serve:** consume per-preview bundles as the default live lane ([#2389](https://github.com/yschimke/compose-ai-tools/issues/2389)) ([4aa479f](https://github.com/yschimke/compose-ai-tools/commit/4aa479fe8f8f2a3c979710736226115d77e56735))


### Bug Fixes

* **figma-svg:** mask a round Wear device screen to its inscribed circle ([#2391](https://github.com/yschimke/compose-ai-tools/issues/2391)) ([892d09f](https://github.com/yschimke/compose-ai-tools/commit/892d09fff973c389d77eed9fed445d8cec1a7793))
* **serve:** apply named-knob overrides on the un-enabled preview-server daemon ([#2392](https://github.com/yschimke/compose-ai-tools/issues/2392)) ([fc13bb4](https://github.com/yschimke/compose-ai-tools/commit/fc13bb4f626054d6836591abf8cb3764fadf070f))

## [0.16.35](https://github.com/yschimke/compose-ai-tools/compare/v0.16.34...v0.16.35) (2026-07-10)


### Features

* **design-artifacts:** pin published previews to released preview-runtimes ([#2384](https://github.com/yschimke/compose-ai-tools/issues/2384)) ([da1b58a](https://github.com/yschimke/compose-ai-tools/commit/da1b58a15e53252cd9092a2a5cfd252fe1fbf2ce))
* **serve:** per-preview live-bundle host + FULL split publish (foundation) ([#2376](https://github.com/yschimke/compose-ai-tools/issues/2376)) ([534854a](https://github.com/yschimke/compose-ai-tools/commit/534854a52403f909d0500b8127628dc46f09ebe9))


### Bug Fixes

* **figma-svg:** grow container fills to their measured size, except touch-target-inflated nodes ([#2375](https://github.com/yschimke/compose-ai-tools/issues/2375)) ([cc77d2f](https://github.com/yschimke/compose-ai-tools/commit/cc77d2f8c61d4f7e4794204486c6bdac5b1a67ce))
* **figma-svg:** raster a container fill whose painter isn't a plain ColorPainter ([#2385](https://github.com/yschimke/compose-ai-tools/issues/2385)) ([ff17ac5](https://github.com/yschimke/compose-ai-tools/commit/ff17ac5ac5d79278304ed1017bc7f4ece5f050e8))
* **serve:** expose per-preview bakedHost + split the externalised bundle FULL ([#2378](https://github.com/yschimke/compose-ai-tools/issues/2378)) ([072455f](https://github.com/yschimke/compose-ai-tools/commit/072455fef7bb7d6b8756650e5f5c467314845421))

## [0.16.34](https://github.com/yschimke/compose-ai-tools/compare/v0.16.33...v0.16.34) (2026-07-10)


### Features

* **serve:** Android-gated gesture-hints control in the viewer ([#2368](https://github.com/yschimke/compose-ai-tools/issues/2368)) ([b81322e](https://github.com/yschimke/compose-ai-tools/commit/b81322e195204ab3d0c334593381e631c0260ec6))


### Bug Fixes

* **daemon:** don't wrap a preview whose params are unknown (null block) ([#2370](https://github.com/yschimke/compose-ai-tools/issues/2370)) ([355350f](https://github.com/yschimke/compose-ai-tools/commit/355350fc09d877585755a1367f75be0ce9de3bc5))
* **daemon:** preserve prior @Preview params across incremental diffs ([#2371](https://github.com/yschimke/compose-ai-tools/issues/2371)) ([3cf3b2b](https://github.com/yschimke/compose-ai-tools/commit/3cf3b2b20eb9ca2ae280ba944157811e4a68b5bb))
* **daemon:** wrap-content parity for the interactive/stream render lane ([#2369](https://github.com/yschimke/compose-ai-tools/issues/2369)) ([52c12b6](https://github.com/yschimke/compose-ai-tools/commit/52c12b64d9b7a8140ade660880711d37cfb0ec0d))
* **figma-svg:** honor Modifier.paint alpha and colorFilter in fill tokens ([#2348](https://github.com/yschimke/compose-ai-tools/issues/2348)) ([ec14712](https://github.com/yschimke/compose-ai-tools/commit/ec147124b1662ecdafb04ff95817e4f0e658374d))
* **figma-svg:** resolve wear M3 painter-based container fills ([#2345](https://github.com/yschimke/compose-ai-tools/issues/2345)) ([6438f80](https://github.com/yschimke/compose-ai-tools/commit/6438f80a626444d6be8fcb6bbc87f16c681f19b9))
* **serve:** letterbox the live canvas instead of stretching it to the snapshot box ([#2372](https://github.com/yschimke/compose-ai-tools/issues/2372)) ([bb25a30](https://github.com/yschimke/compose-ai-tools/commit/bb25a307ae3cddf81ad60c113b061fd0dd76b4e8))
* **wear:** freeze GestureGalleryPreview clock with FixedPreviewTimeSource ([#2347](https://github.com/yschimke/compose-ai-tools/issues/2347)) ([73e8ece](https://github.com/yschimke/compose-ai-tools/commit/73e8ece07818a96a2f647f93ca11f6fbeed16c13))
* **wear:** render device-less wear previews at wear density, not the phone default ([#2373](https://github.com/yschimke/compose-ai-tools/issues/2373)) ([129085b](https://github.com/yschimke/compose-ai-tools/commit/129085bf0b573ae3a69aa99d3c08317eafd1fe4c))

## [0.16.33](https://github.com/yschimke/compose-ai-tools/compare/v0.16.32...v0.16.33) (2026-07-10)


### Features

* **bundle:** pack each preview as its own valid bundle (--per-preview) ([#2340](https://github.com/yschimke/compose-ai-tools/issues/2340)) ([991b012](https://github.com/yschimke/compose-ai-tools/commit/991b0122780dc4c7cbfe79242385c6aacf75219f))
* **bundle:** publish per-preview bundles from the catalog sheet (bundle split) ([#2342](https://github.com/yschimke/compose-ai-tools/issues/2342)) ([2c22954](https://github.com/yschimke/compose-ai-tools/commit/2c2295416d1898a1c6d55963924b291819d5fb0e))
* **serve:** add an SVG render mode to the viewer's mode toggle ([#2338](https://github.com/yschimke/compose-ai-tools/issues/2338)) ([0cb853a](https://github.com/yschimke/compose-ai-tools/commit/0cb853adcd45d9da303b81571f08ab5d05a7b12d))
* **serve:** carry declared @ThemeCatalog themes into bundle & catalog hosts ([#2343](https://github.com/yschimke/compose-ai-tools/issues/2343)) ([9d96fce](https://github.com/yschimke/compose-ai-tools/commit/9d96fcefeeda7dca986efd032cb3463b92ad528f))
* **serve:** detected-feature controls in the viewer (keyboard focus) ([#2344](https://github.com/yschimke/compose-ai-tools/issues/2344)) ([ac27de6](https://github.com/yschimke/compose-ai-tools/commit/ac27de6082bb549a8dec17d5256490714776d826))
* **serve:** render previews under app-declared @ThemeCatalog themes ([#2341](https://github.com/yschimke/compose-ai-tools/issues/2341)) ([6fc4c6a](https://github.com/yschimke/compose-ai-tools/commit/6fc4c6aa68a41c27d8edd3434934bef2e98e25d0))


### Bug Fixes

* **figma-svg:** capture border width; drop fully-transparent borders ([#2335](https://github.com/yschimke/compose-ai-tools/issues/2335)) ([f724137](https://github.com/yschimke/compose-ai-tools/commit/f72413710518476977f2c132621d601269fd7c68))
* **figma-svg:** draw a min-size-expanded circular badge at its measured size ([#2339](https://github.com/yschimke/compose-ai-tools/issues/2339)) ([f4f1483](https://github.com/yschimke/compose-ai-tools/commit/f4f14839902d3218c738f444851bde9d326d9291))

## [0.16.32](https://github.com/yschimke/compose-ai-tools/compare/v0.16.31...v0.16.32) (2026-07-10)


### Features

* **figma-svg:** close PNG↔SVG parity gap on the compare page ([#2327](https://github.com/yschimke/compose-ai-tools/issues/2327)) ([9a95c5c](https://github.com/yschimke/compose-ai-tools/commit/9a95c5c4123f8d0afcd83adb1207ab05ee67771f))
* **figma-svg:** emit a drop shadow for elevated surfaces ([#2333](https://github.com/yschimke/compose-ai-tools/issues/2333)) ([f1863a8](https://github.com/yschimke/compose-ai-tools/commit/f1863a89211432c0ef8066a6f56ad11357786e42))
* **gestures:** full-screen two-gesture hint demo ([#2323](https://github.com/yschimke/compose-ai-tools/issues/2323)) ([dc19643](https://github.com/yschimke/compose-ai-tools/commit/dc1964382ff5e518822107e97e6e23dd7a2591a2))
* **serve:** live-only overlay toggles (TalkBack / touch) in the viewer ([#2332](https://github.com/yschimke/compose-ai-tools/issues/2332)) ([0d96762](https://github.com/yschimke/compose-ai-tools/commit/0d96762616e6c3c2c63ff15050bae112a607870e))
* **serve:** render-mode radio group (PNG / Live Compose / Wasm) ([#2328](https://github.com/yschimke/compose-ai-tools/issues/2328)) ([7b9ad15](https://github.com/yschimke/compose-ai-tools/commit/7b9ad15c25b3dfc97081b4dc37dcebf97883f082))


### Bug Fixes

* **design-artifacts:** load compare-page images cross-origin so scores work on htmlpreview ([#2324](https://github.com/yschimke/compose-ai-tools/issues/2324)) ([2be3e1c](https://github.com/yschimke/compose-ai-tools/commit/2be3e1cff0593017d39cb3481dbc0df8e8012784))
* **renderer:** apply @Preview(uiMode) dark to the composition, not just chrome ([#2330](https://github.com/yschimke/compose-ai-tools/issues/2330)) ([a21d469](https://github.com/yschimke/compose-ai-tools/commit/a21d469b0be2d6495cb84af381ae6bad4f5e2b1b))
* **samples:** ship Compose resources in the Wasm catalog dist ([#2326](https://github.com/yschimke/compose-ai-tools/issues/2326)) ([a278af8](https://github.com/yschimke/compose-ai-tools/commit/a278af8e5bb30e6af7c3e2397bf6a47313c76363))
* **serve:** honor display-axis overrides on the published catalog ([#2325](https://github.com/yschimke/compose-ai-tools/issues/2325)) ([8550400](https://github.com/yschimke/compose-ai-tools/commit/85504004dd699be4aef45b9733f2f426aab33785))
* **serve:** pin the live canvas to the snapshot box so modes don't resize ([#2331](https://github.com/yschimke/compose-ai-tools/issues/2331)) ([9af1309](https://github.com/yschimke/compose-ai-tools/commit/9af13095cf368d8dc2c6b6eb05e226a1ca1e8edd))
* **serve:** seed the daemon with current overrides when the live socket opens ([#2334](https://github.com/yschimke/compose-ai-tools/issues/2334)) ([86ebdca](https://github.com/yschimke/compose-ai-tools/commit/86ebdcaf7f180c4ba0c909e9681aa8b7c193ca3c))

## [0.16.31](https://github.com/yschimke/compose-ai-tools/compare/v0.16.30...v0.16.31) (2026-07-10)


### Features

* **gestures:** @GestureHintPreview — force-show the Wear gesture hint from outside the screen ([#2318](https://github.com/yschimke/compose-ai-tools/issues/2318)) ([622a11d](https://github.com/yschimke/compose-ai-tools/commit/622a11dc40d17ccc164c50dcb430762acc55eb35))


### Bug Fixes

* **figma-svg:** capture previews at natural size, embed real faces + tracking ([#2321](https://github.com/yschimke/compose-ai-tools/issues/2321)) ([5322578](https://github.com/yschimke/compose-ai-tools/commit/5322578c3e161720a51de6bd4d0c20279426d623))

## [0.16.30](https://github.com/yschimke/compose-ai-tools/compare/v0.16.29...v0.16.30) (2026-07-10)


### Features

* **design-artifacts:** sort compare page worst-first + inline hybrid rasters ([#2316](https://github.com/yschimke/compose-ai-tools/issues/2316)) ([4e27208](https://github.com/yschimke/compose-ai-tools/commit/4e2720826c740cf39a5c9d07f34abc59e0d20dd8))
* **samples:** Wear one-handed gesture gallery + compose/gestures data product ([#2313](https://github.com/yschimke/compose-ai-tools/issues/2313)) ([8463762](https://github.com/yschimke/compose-ai-tools/commit/8463762f85988a07340eff176639cbdbcb8c7f15))


### Bug Fixes

* **design-artifacts:** align figma-svg padding out before SSIM scoring ([#2315](https://github.com/yschimke/compose-ai-tools/issues/2315)) ([c18494f](https://github.com/yschimke/compose-ai-tools/commit/c18494f7f2d268959b70729520f17d96568b2370))
* **serve:** grant the Wasm iframe same-origin to stop SecurityErrors ([#2319](https://github.com/yschimke/compose-ai-tools/issues/2319)) ([a752400](https://github.com/yschimke/compose-ai-tools/commit/a75240049a1cf4735db2b5e37d9095fd9ac1d196))

## [0.16.29](https://github.com/yschimke/compose-ai-tools/compare/v0.16.28...v0.16.29) (2026-07-09)


### Features

* **design-artifacts:** add PNG-vs-SVG compare page with live SSIM score ([#2312](https://github.com/yschimke/compose-ai-tools/issues/2312)) ([7468587](https://github.com/yschimke/compose-ai-tools/commit/74685878389c958a8fb0bf4ff058a319a95eb92f))


### Bug Fixes

* **serve:** serve baked snapshot on load, drop knob type prefix ([#2310](https://github.com/yschimke/compose-ai-tools/issues/2310)) ([70f4274](https://github.com/yschimke/compose-ai-tools/commit/70f427465ad10ca9b9e2116c491886ab98067045))

## [0.16.28](https://github.com/yschimke/compose-ai-tools/compare/v0.16.27...v0.16.28) (2026-07-08)


### Features

* **figma-svg:** subset embedded fonts to the glyphs the SVG draws ([#2300](https://github.com/yschimke/compose-ai-tools/issues/2300)) ([c92a3c1](https://github.com/yschimke/compose-ai-tools/commit/c92a3c191f335161fadd35d09278f04f266b4dc6))
* **samples:** back m3 + wear-m3 catalog labels with translatable string resources ([#2308](https://github.com/yschimke/compose-ai-tools/issues/2308)) ([51b3c11](https://github.com/yschimke/compose-ai-tools/commit/51b3c11f6e8a23cffedf5ed8204011397bf27c8b))
* **wear:** add image tile previews (inline + drawable resource) ([#2301](https://github.com/yschimke/compose-ai-tools/issues/2301)) ([fbe8402](https://github.com/yschimke/compose-ai-tools/commit/fbe84027e7c7474a69eef05a88395d9e2cf04cdc))


### Bug Fixes

* **codegen:** emit ktfmt-stable Kotlin from the SpatialScene generator ([#2307](https://github.com/yschimke/compose-ai-tools/issues/2307)) ([eb0c5ab](https://github.com/yschimke/compose-ai-tools/commit/eb0c5ab092191407a5513fe83a0b0872c54b3746))
* **serve:** share previewOverride runtime across the live-daemon classloader split ([#2297](https://github.com/yschimke/compose-ai-tools/issues/2297)) ([33acdb2](https://github.com/yschimke/compose-ai-tools/commit/33acdb2079e5f06f4963041520bb4b05d1c11e1b))
* **tiles:** render tile images registered via ProtoLayoutScope ([#2305](https://github.com/yschimke/compose-ai-tools/issues/2305)) ([a1244b0](https://github.com/yschimke/compose-ai-tools/commit/a1244b050805b030819ff0d8788dcc1251b25f85))
* **vscode:** compose per-preview render overrides into one bag ([#2298](https://github.com/yschimke/compose-ai-tools/issues/2298)) ([3f55ba5](https://github.com/yschimke/compose-ai-tools/commit/3f55ba5a7c2e866a964cf2a1917464cc6091e8c2))

## [0.16.27](https://github.com/yschimke/compose-ai-tools/compare/v0.16.26...v0.16.27) (2026-07-08)


### Features

* add overrideable clearBackground ("crisp outline") preview toggle ([#2284](https://github.com/yschimke/compose-ai-tools/issues/2284)) ([dc8469e](https://github.com/yschimke/compose-ai-tools/commit/dc8469edcba9b6497d3362ee9aea3f0fd672cf92))
* **serve:** render any fetched preview bundle live without a module ([#2289](https://github.com/yschimke/compose-ai-tools/issues/2289)) ([3325203](https://github.com/yschimke/compose-ai-tools/commit/3325203e122674ca1b8931ec210225321f20944b))
* **theme-catalog:** emit per-theme resolved token sidecar ([#2288](https://github.com/yschimke/compose-ai-tools/issues/2288)) ([0aab11b](https://github.com/yschimke/compose-ai-tools/commit/0aab11b45346461014ba80c92a8fc208d1f27451))
* **vscode:** add clear-background (crisp outline) focus-toolbar toggle ([#2293](https://github.com/yschimke/compose-ai-tools/issues/2293)) ([15ae0a5](https://github.com/yschimke/compose-ai-tools/commit/15ae0a5857029bb56f7b841c02bab5d7f04cf421))


### Bug Fixes

* **deps:** update dependency dev.mobile:dadb to v2 ([#2286](https://github.com/yschimke/compose-ai-tools/issues/2286)) ([7690bc8](https://github.com/yschimke/compose-ai-tools/commit/7690bc87c7e56701d65e73cb8ac369f5187a62e7))
* **deps:** update gradle minor/patch ([#2285](https://github.com/yschimke/compose-ai-tools/issues/2285)) ([3dfe194](https://github.com/yschimke/compose-ai-tools/commit/3dfe194abbb93b9983dc4bed906e0f0bc70b7285))
* **figma-svg:** faithful text typeface, rastered Material chrome, density strokes ([#2292](https://github.com/yschimke/compose-ai-tools/issues/2292)) ([6baeadb](https://github.com/yschimke/compose-ai-tools/commit/6baeadb8fe1aedc82b2be61be6b6df39296ea438))
* **figma-svg:** wrap multi-line text where the render wrapped it ([#2295](https://github.com/yschimke/compose-ai-tools/issues/2295)) ([9dc8bc7](https://github.com/yschimke/compose-ai-tools/commit/9dc8bc741b2f23b198a899094705cc8326c06b7d))
* **serve:** surface catalog knobs + copyable PNG/SVG override URLs ([#2287](https://github.com/yschimke/compose-ai-tools/issues/2287)) ([54c2bd3](https://github.com/yschimke/compose-ai-tools/commit/54c2bd397ae67f6b62143b67322d1c295ae23c5b))

## [0.16.26](https://github.com/yschimke/compose-ai-tools/compare/v0.16.25...v0.16.26) (2026-07-06)


### Features

* **design-catalog:** apply preview overrides + Figma slot placeholders across the M3 and Wear M3 catalogs ([#2281](https://github.com/yschimke/compose-ai-tools/issues/2281)) ([c07a446](https://github.com/yschimke/compose-ai-tools/commit/c07a446387ff44d26b766186beecdc5a620b26d3))


### Bug Fixes

* **samples:** build design-catalog-m3-android at compileSdk 37 for material3 alpha22 ([#2275](https://github.com/yschimke/compose-ai-tools/issues/2275)) ([3f1e13e](https://github.com/yschimke/compose-ai-tools/commit/3f1e13ebca708216af46e0f09ea84492afd2bdd5))
* **serve:** stop the preview jumping when Live mode is toggled ([#2274](https://github.com/yschimke/compose-ai-tools/issues/2274)) ([d50974d](https://github.com/yschimke/compose-ai-tools/commit/d50974db95be6f92104465cb58dfe959e823676b))

## [0.16.25](https://github.com/yschimke/compose-ai-tools/compare/v0.16.24...v0.16.25) (2026-07-06)


### Features

* **bundle:** externalize fonts from the bundle, rehydrate from a server cache ([#2272](https://github.com/yschimke/compose-ai-tools/issues/2272)) ([c2838f4](https://github.com/yschimke/compose-ai-tools/commit/c2838f4c7bce06fadc284caee459812f221293c7))


### Bug Fixes

* **deps:** update dependency androidx.compose.material3:material3 to v1.5.0-alpha22 ([#2270](https://github.com/yschimke/compose-ai-tools/issues/2270)) ([dc9248f](https://github.com/yschimke/compose-ai-tools/commit/dc9248f5d84aa5f71e55f634b8ecbc91546d7ee7))

## [0.16.24](https://github.com/yschimke/compose-ai-tools/compare/v0.16.23...v0.16.24) (2026-07-06)


### Bug Fixes

* **bundle:** pack module runtime resources so a bundle can re-render live ([#2269](https://github.com/yschimke/compose-ai-tools/issues/2269)) ([386a3f9](https://github.com/yschimke/compose-ai-tools/commit/386a3f94cfb421ad9edb8a6d422816de015b15dc))
* **deps:** update gradle minor/patch ([#2266](https://github.com/yschimke/compose-ai-tools/issues/2266)) ([faab5b9](https://github.com/yschimke/compose-ai-tools/commit/faab5b9061e1b433b9a5fbf57bfd09c11ccc4fe7))
* **deps:** update npm minor/patch ([#2268](https://github.com/yschimke/compose-ai-tools/issues/2268)) ([c07a255](https://github.com/yschimke/compose-ai-tools/commit/c07a255126caa9064bb4ba08bddcc8fa4f2600ab))

## [0.16.23](https://github.com/yschimke/compose-ai-tools/compare/v0.16.22...v0.16.23) (2026-07-06)


### Bug Fixes

* **serve:** keep a live catalog static-snapshot + trusted, live on demand ([#2263](https://github.com/yschimke/compose-ai-tools/issues/2263)) ([8984252](https://github.com/yschimke/compose-ai-tools/commit/8984252ae789f18fc11ef682ac8b520adcddbc77))
* **slots:** autosize the slot placeholder label to fit its box ([#2261](https://github.com/yschimke/compose-ai-tools/issues/2261)) ([b877e3f](https://github.com/yschimke/compose-ai-tools/commit/b877e3f87dade5ad404c75b4b896254344eecb6f))

## [0.16.22](https://github.com/yschimke/compose-ai-tools/compare/v0.16.21...v0.16.22) (2026-07-05)


### Features

* **catalog:** add a slotted M3 Card demonstrating PreviewSlot ([#2256](https://github.com/yschimke/compose-ai-tools/issues/2256)) ([d4c807d](https://github.com/yschimke/compose-ai-tools/commit/d4c807d93fd53b854ccc204cd616caba7a188764))
* **design-catalog:** declare the icon+label content variant + fold props in regen ([#2257](https://github.com/yschimke/compose-ai-tools/issues/2257)) ([938329a](https://github.com/yschimke/compose-ai-tools/commit/938329aea1696d175c5a29bc0de7d555b81f6e16))

## [0.16.21](https://github.com/yschimke/compose-ai-tools/compare/v0.16.20...v0.16.21) (2026-07-05)


### Features

* **design-catalog:** render an icon+label FilledButton (content-axis groundwork) ([#2252](https://github.com/yschimke/compose-ai-tools/issues/2252)) ([2b4b44b](https://github.com/yschimke/compose-ai-tools/commit/2b4b44bd5bf8ed0b7fbb6fc332f25247c89c4994))
* **serve:** add the slotMode render override (desktop path) ([#2254](https://github.com/yschimke/compose-ai-tools/issues/2254)) ([9efd517](https://github.com/yschimke/compose-ai-tools/commit/9efd5175a2580f4f228e42d590707b1536628329))
* **slots:** add slot-preview-runtime with the PreviewSlot marker ([#2251](https://github.com/yschimke/compose-ai-tools/issues/2251)) ([a6c7d1d](https://github.com/yschimke/compose-ai-tools/commit/a6c7d1d472416e0a4c5536818589a8db10c212fa))

## [0.16.20](https://github.com/yschimke/compose-ai-tools/compare/v0.16.19...v0.16.20) (2026-07-05)


### Features

* extract and serve named preview slots ([#2248](https://github.com/yschimke/compose-ai-tools/issues/2248)) ([182ab29](https://github.com/yschimke/compose-ai-tools/commit/182ab29f10149b9acaca43b3445ef050bd3c7c82))
* **serve:** live-render a trusted catalog from its carried bundle, no build ([#2246](https://github.com/yschimke/compose-ai-tools/issues/2246)) ([111f3cb](https://github.com/yschimke/compose-ai-tools/commit/111f3cbff4377ff8218b0895d129b468674fd74b))


### Bug Fixes

* **serve:** bridge catalog ids to the live daemon so deep links keep resolving ([#2249](https://github.com/yschimke/compose-ai-tools/issues/2249)) ([ce55207](https://github.com/yschimke/compose-ai-tools/commit/ce55207fd28f7a10b3eb789b26128c2d0784c446))

## [0.16.19](https://github.com/yschimke/compose-ai-tools/compare/v0.16.18...v0.16.19) (2026-07-05)


### Features

* **serve:** --catalog-source-root so deploy/image can live-render compose-m3 ([#2242](https://github.com/yschimke/compose-ai-tools/issues/2242)) ([7182d71](https://github.com/yschimke/compose-ai-tools/commit/7182d71792cbc6d7423b75f02096962ac8ea10cb))
* **serve:** serve a catalog's baked figma-svg via /render/&lt;id&gt;.svg ([#2244](https://github.com/yschimke/compose-ai-tools/issues/2244)) ([0ef17b0](https://github.com/yschimke/compose-ai-tools/commit/0ef17b0481af055be3da8eae65692bbc71876f63))


### Bug Fixes

* **design-catalog:** inline @Preview on the Android focus-ring supplement ([#2243](https://github.com/yschimke/compose-ai-tools/issues/2243)) ([670cfe4](https://github.com/yschimke/compose-ai-tools/commit/670cfe4527d94276d9b5fac9bde7ba79a7ca72cb))

## [0.16.18](https://github.com/yschimke/compose-ai-tools/compare/v0.16.17...v0.16.18) (2026-07-05)


### Features

* **design-catalog:** make compose-m3 a CMP catalog + enable live daemon render ([#2239](https://github.com/yschimke/compose-ai-tools/issues/2239)) ([8697aa0](https://github.com/yschimke/compose-ai-tools/commit/8697aa0307d8536b0a76bbce774bacce4f6c34f9))
* **serve:** serve figma-svg per preview via /render/&lt;id&gt;.svg ([#2240](https://github.com/yschimke/compose-ai-tools/issues/2240)) ([57616a5](https://github.com/yschimke/compose-ai-tools/commit/57616a5d56ab72d6e6cc81913ac9a95ba1f572b5))


### Bug Fixes

* **figma-svg:** keep serif/monospace text families instead of collapsing to sans ([#2238](https://github.com/yschimke/compose-ai-tools/issues/2238)) ([5185307](https://github.com/yschimke/compose-ai-tools/commit/51853077f5335d9a746469491236d26c86bff5ad))

## [0.16.17](https://github.com/yschimke/compose-ai-tools/compare/v0.16.16...v0.16.17) (2026-07-05)


### Features

* **catalog:** add scaffold templates to the M3 and Wear M3 catalogs ([#2233](https://github.com/yschimke/compose-ai-tools/issues/2233)) ([4d01f07](https://github.com/yschimke/compose-ai-tools/commit/4d01f07a495b29f1464482d692cd3ac246407f04))
* **design-catalog:** fold states into a single-component view; add M3 keyboard-focus ring ([#2236](https://github.com/yschimke/compose-ai-tools/issues/2236)) ([1c86c47](https://github.com/yschimke/compose-ai-tools/commit/1c86c47546111657207a5b851e01189b22b247fc))
* model CutCornerShape (chamfer) in the figma-svg export ([#2229](https://github.com/yschimke/compose-ai-tools/issues/2229)) ([8f9340f](https://github.com/yschimke/compose-ai-tools/commit/8f9340f8d63a46f8b5de93bd58a64db03bc72432))
* **serve:** link snapshot note to local preview server instructions ([#2234](https://github.com/yschimke/compose-ai-tools/issues/2234)) ([9a5630f](https://github.com/yschimke/compose-ai-tools/commit/9a5630fe032d9648ceb7b4791d638f5920142601))


### Bug Fixes

* **design-artifacts:** embed the measured Roboto face in published figma-svg exports ([#2232](https://github.com/yschimke/compose-ai-tools/issues/2232)) ([3cdaa5b](https://github.com/yschimke/compose-ai-tools/commit/3cdaa5b0c1538788f7113d25da217477bd1fa6de))
* render the hero image in the design-catalog index (not "no render") ([#2231](https://github.com/yschimke/compose-ai-tools/issues/2231)) ([7c0c784](https://github.com/yschimke/compose-ai-tools/commit/7c0c784c1783ec1551453a20451ec942e77fb70e))
* **wasm-catalog:** remove iframe scrollbar and restore snapshot size parity ([#2235](https://github.com/yschimke/compose-ai-tools/issues/2235)) ([6a8cbd7](https://github.com/yschimke/compose-ai-tools/commit/6a8cbd751ae49a8185a1c9f19cc1621de3730956))

## [0.16.16](https://github.com/yschimke/compose-ai-tools/compare/v0.16.15...v0.16.16) (2026-07-05)


### Features

* add compose/figma-svg layered SVG export for Figma import ([#2203](https://github.com/yschimke/compose-ai-tools/issues/2203)) ([747e786](https://github.com/yschimke/compose-ai-tools/commit/747e786a6903ea1c4a85b42dc234c0a1e03bbdae))
* add SVG asset discovery and rendering support ([#2207](https://github.com/yschimke/compose-ai-tools/issues/2207)) ([d688082](https://github.com/yschimke/compose-ai-tools/commit/d68808206a625ecdb6142b8961c0334229f05546))
* carry figma-raster crops for hybrid figma-svg catalog stickers ([#2225](https://github.com/yschimke/compose-ai-tools/issues/2225)) ([1fe99cf](https://github.com/yschimke/compose-ai-tools/commit/1fe99cfc49e1ce6b7a41c9db9a151f66c0c8cc8c))
* carry raw-px corner radii (RoundedCornerShape(&lt;px&gt;f)) into figma-svg ([#2227](https://github.com/yschimke/compose-ai-tools/issues/2227)) ([96641dc](https://github.com/yschimke/compose-ai-tools/commit/96641dc6dbb56bbd6e6b94e26b6462dfbd8df9d9))
* **cli:** render-matrix --cells-dir per-cell output + coalesced-retry fix, Figma roundtrip docs ([#2202](https://github.com/yschimke/compose-ai-tools/issues/2202)) ([ce3bad8](https://github.com/yschimke/compose-ai-tools/commit/ce3bad87a27cc173f0ba5668886ea54002163e07))
* embed Google downloadable fonts in the Android figma-svg export ([#2219](https://github.com/yschimke/compose-ai-tools/issues/2219)) ([2df314f](https://github.com/yschimke/compose-ai-tools/commit/2df314f86268284ac42d4fde29d389827087f646))
* figma-svg embeds the actual font file the render loaded ([#2220](https://github.com/yschimke/compose-ai-tools/issues/2220)) ([0b237f8](https://github.com/yschimke/compose-ai-tools/commit/0b237f847e499dc6907d3d4175e7efae9d14413a))
* figma-svg fidelity harness (render vs SVG score + composite) ([#2212](https://github.com/yschimke/compose-ai-tools/issues/2212)) ([7fffad8](https://github.com/yschimke/compose-ai-tools/commit/7fffad8b98b3024ad28ecfd8ac36c8c28bec9f89))
* figma-svg text fidelity — typography baselines + embedded Google fonts ([#2218](https://github.com/yschimke/compose-ai-tools/issues/2218)) ([f6585fc](https://github.com/yschimke/compose-ai-tools/commit/f6585fc7f8b16eb256a87ea920849c09a1678385))
* font preview wrapper + reusable @PreviewWrapperClass multi-preview ([#2221](https://github.com/yschimke/compose-ai-tools/issues/2221)) ([9f15e39](https://github.com/yschimke/compose-ai-tools/commit/9f15e395bc09fba63471f7a01920a10d3f47507c))
* hybrid vector/PNG export for figma-svg (opaque components as &lt;image&gt;) ([#2204](https://github.com/yschimke/compose-ai-tools/issues/2204)) ([ae73989](https://github.com/yschimke/compose-ai-tools/commit/ae73989e91a971c1c4a5a6bc8e244db0946f443c))
* portable SVG bundles + SvgPreview authoring composable ([#2215](https://github.com/yschimke/compose-ai-tools/issues/2215)) ([5b45012](https://github.com/yschimke/compose-ai-tools/commit/5b45012cdb99f8a4dff44f526f1722b4e7453dbf))
* **serve:** expose per-preview override declarations on /api/previews ([#2228](https://github.com/yschimke/compose-ai-tools/issues/2228)) ([4ab78d9](https://github.com/yschimke/compose-ai-tools/commit/4ab78d9a658d31534dc52d8a1d86aea8739e9d1a))
* ship the editable compose/figma-svg per sticker in design-catalog bundles ([#2223](https://github.com/yschimke/compose-ai-tools/issues/2223)) ([50cebc2](https://github.com/yschimke/compose-ai-tools/commit/50cebc20bd3abab360ea894604c0d126f7cad3c3))
* turn on figma-svg hybrid raster export end-to-end ([#2206](https://github.com/yschimke/compose-ai-tools/issues/2206)) ([2c39508](https://github.com/yschimke/compose-ai-tools/commit/2c39508016ce6161b7e214d33b1db4e281f16954))


### Bug Fixes

* carry SVG/Lottie asset IR in Android bundles ([#2217](https://github.com/yschimke/compose-ai-tools/issues/2217)) ([3c83aa9](https://github.com/yschimke/compose-ai-tools/commit/3c83aa93885d5f40f53c8f2c32f056cda1a4aeec))
* correct review-comment tool name and handle missing follow-up label ([#2214](https://github.com/yschimke/compose-ai-tools/issues/2214)) ([62d8e16](https://github.com/yschimke/compose-ai-tools/commit/62d8e161b66966f5f3a41b0a49d1cc19e6ec9b50))
* reject path-traversal crop names in the design-catalog figma-raster carry ([#2226](https://github.com/yschimke/compose-ai-tools/issues/2226)) ([ec29552](https://github.com/yschimke/compose-ai-tools/commit/ec29552e865cf640a5b4704c791be22690bd42a0))
* structural (±1px) fidelity diff + locale-stable score JSON ([#2213](https://github.com/yschimke/compose-ai-tools/issues/2213)) ([2688714](https://github.com/yschimke/compose-ai-tools/commit/2688714d7777ec73fa5213940988069ce0c90097))
* use valid attribution settings keys and tighten Bash allowlist ([#2208](https://github.com/yschimke/compose-ai-tools/issues/2208)) ([0fb9369](https://github.com/yschimke/compose-ai-tools/commit/0fb936978a38d73375d5c06cf3e1094e5c7fddb7))

## [0.16.15](https://github.com/yschimke/compose-ai-tools/compare/v0.16.14...v0.16.15) (2026-07-03)


### Features

* **ci:** change-scoped preview renders, parallel pipelines, /rerun PR command ([#2195](https://github.com/yschimke/compose-ai-tools/issues/2195)) ([7c477f3](https://github.com/yschimke/compose-ai-tools/commit/7c477f36da68e3eedd2635bd5c81491dc13c6018))


### Bug Fixes

* honour @AnimatedPreview durationMs=0 auto-detect on the desktop renderer ([#2197](https://github.com/yschimke/compose-ai-tools/issues/2197)) ([e0757a1](https://github.com/yschimke/compose-ai-tools/commit/e0757a1d76aa7d765fc4d5435835ff3f43587534))
* **renderer-desktop:** refuse single-frame fall-through into scroll data products ([#2196](https://github.com/yschimke/compose-ai-tools/issues/2196)) ([ade74a6](https://github.com/yschimke/compose-ai-tools/commit/ade74a6bb9c8a0cdfaec659bc80640b5f42a895c))
* **renderers:** bring display-filter output paths to parity with device-frame ([#2199](https://github.com/yschimke/compose-ai-tools/issues/2199)) ([c0ccd4e](https://github.com/yschimke/compose-ai-tools/commit/c0ccd4ecd7579b73967bcd82a3c29b8812daca67))
* restrict fan-out sibling protection to same-extension outputs ([#2200](https://github.com/yschimke/compose-ai-tools/issues/2200)) ([2e61069](https://github.com/yschimke/compose-ai-tools/commit/2e6106992442c39872bb5db30b864db9d47c3ae4))
* stop stale fan-out cleanup deleting sibling previews' renders ([#2198](https://github.com/yschimke/compose-ai-tools/issues/2198)) ([af12d2a](https://github.com/yschimke/compose-ai-tools/commit/af12d2acae955d2d79659e1b49eb1147437ca9e2))

## [0.16.14](https://github.com/yschimke/compose-ai-tools/compare/v0.16.13...v0.16.14) (2026-07-02)


### Features

* **catalog:** generate the wasm tier's fonts.json from recorded font usage ([#2188](https://github.com/yschimke/compose-ai-tools/issues/2188)) ([b2abbb4](https://github.com/yschimke/compose-ai-tools/commit/b2abbb43267f7063751e4fde2325f9e92d1f4c5b))
* **catalog:** generic-family fonts — serif/mono specimens rendered from the same files on both tiers ([#2186](https://github.com/yschimke/compose-ai-tools/issues/2186)) ([5292c08](https://github.com/yschimke/compose-ai-tools/commit/5292c08bf9b14d5e469580e3072de59959057e7e))
* publish preview-annotations as a Kotlin Multiplatform artifact ([#2185](https://github.com/yschimke/compose-ai-tools/issues/2185)) ([3e47d1b](https://github.com/yschimke/compose-ai-tools/commit/3e47d1b04000fa56a391a5de2cc3fb381c4e5f61))


### Bug Fixes

* treat optional captures as expected skips in the missing-render gate and diff bot ([#2187](https://github.com/yschimke/compose-ai-tools/issues/2187)) ([0adda67](https://github.com/yschimke/compose-ai-tools/commit/0adda6727750375d53ce469bfebef7bb333f7734))

## [0.16.13](https://github.com/yschimke/compose-ai-tools/compare/v0.16.12...v0.16.13) (2026-07-02)


### Features

* add @ThemeCatalog for auto-discovered alternative-theme sheets ([#2182](https://github.com/yschimke/compose-ai-tools/issues/2182)) ([2064cb1](https://github.com/yschimke/compose-ai-tools/commit/2064cb1b35ec177d8c6b7c40a7323876542e1415))
* carry @ColorCatalog/@TypographyCatalog tokens in the preview bundle ([#2172](https://github.com/yschimke/compose-ai-tools/issues/2172)) ([eeed109](https://github.com/yschimke/compose-ai-tools/commit/eeed109f2d2cefa99f31e61018167bb04e9d07d4))
* **design-artifacts:** fold @ColorCatalog/@TypographyCatalog tokens into the kit ([#2178](https://github.com/yschimke/compose-ai-tools/issues/2178)) ([0d878da](https://github.com/yschimke/compose-ai-tools/commit/0d878da472f2f4617202e97e84086a028b63ee87))
* **serve:** make the public front page a design-systems index ([#2177](https://github.com/yschimke/compose-ai-tools/issues/2177)) ([58eaaff](https://github.com/yschimke/compose-ai-tools/commit/58eaaffd4b0f7dbe3795a141b32b1e1b887691b2))
* **wasm-catalog:** load Roboto by URL for snapshot text parity ([#2174](https://github.com/yschimke/compose-ai-tools/issues/2174)) ([265937f](https://github.com/yschimke/compose-ai-tools/commit/265937f7cf3b1b458c3864f63f0f459bdb253a3c))
* **wasm-catalog:** manifest-driven fonts, prefetched in parallel with the Wasm boot ([#2181](https://github.com/yschimke/compose-ai-tools/issues/2181)) ([a787693](https://github.com/yschimke/compose-ai-tools/commit/a787693ec5267c272c3950f7a5ee1f1d1c1ddd30))


### Bug Fixes

* **plugin:** keep scenecore-spatial backends off the composePreviewRenderXr classpath ([#2183](https://github.com/yschimke/compose-ai-tools/issues/2183)) ([d73f489](https://github.com/yschimke/compose-ai-tools/commit/d73f489d79efa7a559bc145faa60a6f749aaf710))
* **wasm-catalog:** make font fetches cancellable so a stalled origin can't hold the first frame ([#2176](https://github.com/yschimke/compose-ai-tools/issues/2176)) ([1ed906e](https://github.com/yschimke/compose-ai-tools/commit/1ed906e7aa44cdb8c5b718364da084bb659535c9))

## [0.16.12](https://github.com/yschimke/compose-ai-tools/compare/v0.16.11...v0.16.12) (2026-07-02)


### Features

* add @TypographyCatalog for auto-discovered type specimen sheets ([#2165](https://github.com/yschimke/compose-ai-tools/issues/2165)) ([6f1a09f](https://github.com/yschimke/compose-ai-tools/commit/6f1a09fab9fa3816fb3258b9f5ae7c6a55eb3593))
* emit @ColorCatalog/@TypographyCatalog tokens as a data product ([#2168](https://github.com/yschimke/compose-ai-tools/issues/2168)) ([33b09cb](https://github.com/yschimke/compose-ai-tools/commit/33b09cbeae4afaa390741cd074e7c941ad79e1cb))
* **serve:** pixel-exact Wasm tier with flash-free switch and no-background toggle ([#2169](https://github.com/yschimke/compose-ai-tools/issues/2169)) ([5673155](https://github.com/yschimke/compose-ai-tools/commit/56731552f4fe8045e9baf756d8d29a6c2e849cf7))


### Bug Fixes

* **plugin:** compile render shards at release 17, not 21 ([#2170](https://github.com/yschimke/compose-ai-tools/issues/2170)) ([b421be4](https://github.com/yschimke/compose-ai-tools/commit/b421be4e63f9fba69c99bf86e58d9da38839f29f))
* **plugin:** declare render tasks depend on generateUnitTestConfig ([#2162](https://github.com/yschimke/compose-ai-tools/issues/2162)) ([e1698bd](https://github.com/yschimke/compose-ai-tools/commit/e1698bd04dbcd0e0ac04b38a38bb1ebc34637b71))
* **plugin:** render tasks also depend on compileScreenshotTestKotlin ([#2166](https://github.com/yschimke/compose-ai-tools/issues/2166)) ([b9785fe](https://github.com/yschimke/compose-ai-tools/commit/b9785fe544f18675e1af117d907a4c44f95b1125))

## [0.16.11](https://github.com/yschimke/compose-ai-tools/compare/v0.16.10...v0.16.11) (2026-07-01)


### Features

* auto-discover @ColorCatalog design tokens into rendered swatch sheets ([#2148](https://github.com/yschimke/compose-ai-tools/issues/2148)) ([5098543](https://github.com/yschimke/compose-ai-tools/commit/5098543a8f5d75085dd9fc884b8a4496b650718a))
* **fake-emulator:** accept adb install and inspect APKs for preview discovery ([#2153](https://github.com/yschimke/compose-ai-tools/issues/2153)) ([ed1608d](https://github.com/yschimke/compose-ai-tools/commit/ed1608dfee1236f084164191fa3541da4eb136ae))


### Bug Fixes

* cap PR comment body to GitHub's 65,536-char limit ([#2150](https://github.com/yschimke/compose-ai-tools/issues/2150)) ([3585538](https://github.com/yschimke/compose-ai-tools/commit/3585538b32e4cc1c4f5a9a871c284abf3084289d))
* **cli:** honor --missing-renders in show-resources ([#2156](https://github.com/yschimke/compose-ai-tools/issues/2156)) ([9a6e321](https://github.com/yschimke/compose-ai-tools/commit/9a6e321dd7a65ae43a5fe79daca17ada7dd779a7))
* don't crash desktop renders on @ColorCatalog catalog sheets ([#2154](https://github.com/yschimke/compose-ai-tools/issues/2154)) ([c3c1d04](https://github.com/yschimke/compose-ai-tools/commit/c3c1d04400fdcfa83f701b675a173d75ed0d0035))
* **fake-emulator:** use escaped unicode literals instead of raw NUL bytes ([#2155](https://github.com/yschimke/compose-ai-tools/issues/2155)) ([5e668cb](https://github.com/yschimke/compose-ai-tools/commit/5e668cb171e46548de5f9ad3d84bf869f0559419))
* keep Android @ColorCatalog renders required in the render gate ([#2158](https://github.com/yschimke/compose-ai-tools/issues/2158)) ([c2e9c9c](https://github.com/yschimke/compose-ai-tools/commit/c2e9c9c326cc2b03327a7ce40cec6ecc9ca29e33))
* make @ColorCatalog capture optionality backend-aware at discovery ([#2160](https://github.com/yschimke/compose-ai-tools/issues/2160)) ([e8312ef](https://github.com/yschimke/compose-ai-tools/commit/e8312ef49c293b7911f0b6e8ac29a1e64d606373))


### Performance Improvements

* **preview-ci:** shard renders by default and widen the fork cap ([#2152](https://github.com/yschimke/compose-ai-tools/issues/2152)) ([777f914](https://github.com/yschimke/compose-ai-tools/commit/777f914b6f05827f8c778d231b1a0441b062daaf))

## [0.16.10](https://github.com/yschimke/compose-ai-tools/compare/v0.16.9...v0.16.10) (2026-07-01)


### Features

* add :color-preview-runtime colour/token specimen sheets ([#2140](https://github.com/yschimke/compose-ai-tools/issues/2140)) ([84fa3af](https://github.com/yschimke/compose-ai-tools/commit/84fa3af0136352359ec28b3593b34e1188e2fc7b))
* **deploy:** bake the published catalog set into the prebuilt image ([#2132](https://github.com/yschimke/compose-ai-tools/issues/2132)) ([9b5471a](https://github.com/yschimke/compose-ai-tools/commit/9b5471a0b55e5382673c9dd63cb4a2bf68aa5895))
* **samples:** add Remote Compose design catalog (remote-m3) ([#2134](https://github.com/yschimke/compose-ai-tools/issues/2134)) ([fc40ccd](https://github.com/yschimke/compose-ai-tools/commit/fc40ccdbadcb34750ffe40df5053b61260bc8c33))
* **serve:** add search filter to the preview browser landing grid ([#2145](https://github.com/yschimke/compose-ai-tools/issues/2145)) ([1cad9e0](https://github.com/yschimke/compose-ai-tools/commit/1cad9e090adaf959a33ac2a894d3e36f641af2df))
* **serve:** backend-provenance badge on the viewer stage ([#2131](https://github.com/yschimke/compose-ai-tools/issues/2131)) ([8915432](https://github.com/yschimke/compose-ai-tools/commit/8915432b6043cfc13815f86035fdef3f58bf0b0e))
* **serve:** bounded live-seat cap for the daemon-backed stream tier ([#2144](https://github.com/yschimke/compose-ai-tools/issues/2144)) ([bbf21df](https://github.com/yschimke/compose-ai-tools/commit/bbf21df440b353690e61bb76dd9edea6891bdb83))
* **serve:** recompose the Wasm tier in place instead of reloading the iframe ([#2127](https://github.com/yschimke/compose-ai-tools/issues/2127)) ([b81785f](https://github.com/yschimke/compose-ai-tools/commit/b81785fc6dbdb02cff427d39d4d2267515bb6db5))
* **serve:** sticky light/dark theme toggle on the catalog ([#2130](https://github.com/yschimke/compose-ai-tools/issues/2130)) ([cb20c32](https://github.com/yschimke/compose-ai-tools/commit/cb20c32d9b46d0743e33a77ba8844c91b4b6f03e))
* **wasm-catalog:** frame parity — scale the in-browser component to fill the stage ([#2139](https://github.com/yschimke/compose-ai-tools/issues/2139)) ([e39bca4](https://github.com/yschimke/compose-ai-tools/commit/e39bca46ea87b1faeac1fca0dc45d7f271eb8d6e))
* **wasm-catalog:** run the progress indicators live (indeterminate) ([#2142](https://github.com/yschimke/compose-ai-tools/issues/2142)) ([0d7333e](https://github.com/yschimke/compose-ai-tools/commit/0d7333ecf56134b2dd8c458a6ef2d3fb1f94b3eb))


### Bug Fixes

* **ci:** skip compose PR comment when previews.json is empty ([#2141](https://github.com/yschimke/compose-ai-tools/issues/2141)) ([be313d6](https://github.com/yschimke/compose-ai-tools/commit/be313d609edef345cf4200aa0755e25fae353e74))
* **preview-diff:** tolerate resource rasterizer jitter in the diff bot ([#2133](https://github.com/yschimke/compose-ai-tools/issues/2133)) ([69b8b55](https://github.com/yschimke/compose-ai-tools/commit/69b8b554e5437276d48492c20a65d496d6e17b92))
* **renderer-xr:** make FakeXrHeadPose seeding best-effort across XR versions ([#2146](https://github.com/yschimke/compose-ai-tools/issues/2146)) ([b5b85bf](https://github.com/yschimke/compose-ai-tools/commit/b5b85bf5d808a9f2206c7451efbece4ae9bfd6a5))

## [0.16.9](https://github.com/yschimke/compose-ai-tools/compare/v0.16.8...v0.16.9) (2026-07-01)


### Features

* **serve:** path-based catalog URLs + per-repo & unlisted --catalogs ([#2126](https://github.com/yschimke/compose-ai-tools/issues/2126)) ([bea1caa](https://github.com/yschimke/compose-ai-tools/commit/bea1caa63a39c2a1f2bfdfa493034ee22b995094))


### Bug Fixes

* **deploy:** move Watchtower to maintained fork ([#2122](https://github.com/yschimke/compose-ai-tools/issues/2122)) ([c6b6680](https://github.com/yschimke/compose-ai-tools/commit/c6b6680c2c1d951b1bdef5b1f742deac07b7e1f5))
* **samples:** opt in to ExperimentalRotateToLookAtUserApi in xr-spatial test ([#2120](https://github.com/yschimke/compose-ai-tools/issues/2120)) ([6c5a8df](https://github.com/yschimke/compose-ai-tools/commit/6c5a8df186f284b7f7d664a0ff4d20347a3eb317))
* **serve:** font-scale/theme/locale controls work on first interaction on catalog pages ([#2123](https://github.com/yschimke/compose-ai-tools/issues/2123)) ([73807b4](https://github.com/yschimke/compose-ai-tools/commit/73807b430004c908c835bcf8dcf5c449293122bc))
* **serve:** preserve the baked variant theme when opening the Wasm tier ([#2124](https://github.com/yschimke/compose-ai-tools/issues/2124)) ([7b71908](https://github.com/yschimke/compose-ai-tools/commit/7b71908fb2f4e6e785c98d09349a769b86d1d0ad))

## [0.16.8](https://github.com/yschimke/compose-ai-tools/compare/v0.16.7...v0.16.8) (2026-06-30)


### Features

* **serve:** live-edit declared knobs on daemon sessions ([#2117](https://github.com/yschimke/compose-ai-tools/issues/2117)) ([9ab1f07](https://github.com/yschimke/compose-ai-tools/commit/9ab1f07958a80776e6d77ed6962cd90aaffbecc6))

## [0.16.7](https://github.com/yschimke/compose-ai-tools/compare/v0.16.6...v0.16.7) (2026-06-30)


### Features

* **serve:** drive font scale + locale through the in-browser Wasm render ([#2115](https://github.com/yschimke/compose-ai-tools/issues/2115)) ([a9d6ed8](https://github.com/yschimke/compose-ai-tools/commit/a9d6ed89d85bfb650b45779cb78e0e3fac185446))
* **serve:** link served catalogs on the landing + disable dead viewer controls ([#2113](https://github.com/yschimke/compose-ai-tools/issues/2113)) ([c253e4c](https://github.com/yschimke/compose-ai-tools/commit/c253e4c40f861aa6e4c196227981e6bc1e123052))
* **serve:** trusted server-side re-render for catalogs (--allow-render-trusted) ([#2116](https://github.com/yschimke/compose-ai-tools/issues/2116)) ([d2ed3a6](https://github.com/yschimke/compose-ai-tools/commit/d2ed3a6a8443d214211cb3073d38106d9867e905))


### Bug Fixes

* **deploy:** bake a branch-trust store into the prebuilt image ([#2112](https://github.com/yschimke/compose-ai-tools/issues/2112)) ([92df70e](https://github.com/yschimke/compose-ai-tools/commit/92df70ec5ace926910913d65099e3c915c90d296))
* **deploy:** only print the ?token= URL when the box is token-gated ([#2109](https://github.com/yschimke/compose-ai-tools/issues/2109)) ([5a08e04](https://github.com/yschimke/compose-ai-tools/commit/5a08e045c05410775418fc4a65047be4e1064ef6))
* **deps:** update gradle minor/patch (excluding held remote compose artifacts) ([#2104](https://github.com/yschimke/compose-ai-tools/issues/2104)) ([464cfce](https://github.com/yschimke/compose-ai-tools/commit/464cfce04194eba92f00a8b54b3a72a52765b92d))
* **release:** stop the prebuilt-image job skipping on the release chain ([#2111](https://github.com/yschimke/compose-ai-tools/issues/2111)) ([03b3b26](https://github.com/yschimke/compose-ai-tools/commit/03b3b267e41fa24e729a979d602c42c24ebd83ac))
* **samples:** opt in to ExperimentalRotateToLookAtUserApi in xr-spatial ([#2114](https://github.com/yschimke/compose-ai-tools/issues/2114)) ([4c2de16](https://github.com/yschimke/compose-ai-tools/commit/4c2de160f43302e7b1465bfce9e9b15f8115229d))

## [0.16.6](https://github.com/yschimke/compose-ai-tools/compare/v0.16.5...v0.16.6) (2026-06-29)


### Features

* **serve:** add /version endpoint and a public-mode about intro ([#2108](https://github.com/yschimke/compose-ai-tools/issues/2108)) ([91170e8](https://github.com/yschimke/compose-ai-tools/commit/91170e883cf70fed6b157b064432187fd2379abc))


### Bug Fixes

* **release:** seed the prebuilt image from same-run Maven artifacts ([#2107](https://github.com/yschimke/compose-ai-tools/issues/2107)) ([2017a46](https://github.com/yschimke/compose-ai-tools/commit/2017a4656c9c31fb651bc56fdefb92d13f88d178))
* **release:** wait for published artifacts before building the host image ([#2105](https://github.com/yschimke/compose-ai-tools/issues/2105)) ([55b2cf5](https://github.com/yschimke/compose-ai-tools/commit/55b2cf52045b6b30981ea5377ce5566aac3ddb9d))

## [0.16.5](https://github.com/yschimke/compose-ai-tools/compare/v0.16.4...v0.16.5) (2026-06-29)


### Features

* **deploy:** public preview-server profile for preview.coo.ee ([#2101](https://github.com/yschimke/compose-ai-tools/issues/2101)) ([71d82be](https://github.com/yschimke/compose-ai-tools/commit/71d82be4595bb990f8820dd30dfb46965f36bedd))
* **design-artifacts:** publish the CMP Wasm app into the catalog branch ([#2102](https://github.com/yschimke/compose-ai-tools/issues/2102)) ([5c0f405](https://github.com/yschimke/compose-ai-tools/commit/5c0f405cc400d2d77e4bc842dc07c23fd577e716))
* **serve:** carry the CMP Wasm app on the trusted catalog branch + cache it ([#2099](https://github.com/yschimke/compose-ai-tools/issues/2099)) ([7efa49f](https://github.com/yschimke/compose-ai-tools/commit/7efa49fe3d1449d654682d7197285df6e896f517))

## [0.16.4](https://github.com/yschimke/compose-ai-tools/compare/v0.16.3...v0.16.4) (2026-06-29)


### Features

* **design-artifacts:** deep-link published catalogs to the live preview server ([#2086](https://github.com/yschimke/compose-ai-tools/issues/2086)) ([49d5086](https://github.com/yschimke/compose-ai-tools/commit/49d50869f7a690ef3473163689d9e4b7601f52e9))
* **serve:** --public open mode + trust-store starter + public-server docs ([#2087](https://github.com/yschimke/compose-ai-tools/issues/2087)) ([4b448cb](https://github.com/yschimke/compose-ai-tools/commit/4b448cb8d7518431ac4fc00798de4b5368095733))
* **serve:** badge the producer-trust verdict in the viewer ([#2095](https://github.com/yschimke/compose-ai-tools/issues/2095)) ([9282c44](https://github.com/yschimke/compose-ai-tools/commit/9282c44101a1ccdb1560eb7d861907a77a9145db))
* **serve:** in-browser CMP catalog via Kotlin/Wasm (compose-m3 live tier) ([#2097](https://github.com/yschimke/compose-ai-tools/issues/2097)) ([ee4a0f6](https://github.com/yschimke/compose-ai-tools/commit/ee4a0f6c330a5713a165e1e54ec1638b394eadd9))
* **serve:** mount the in-browser CMP Wasm tier in the viewer ([#2098](https://github.com/yschimke/compose-ai-tools/issues/2098)) ([64df61c](https://github.com/yschimke/compose-ai-tools/commit/64df61c515b68960958aa3d2f353bac511a181a5))


### Bug Fixes

* **release:** split release-please into separate PRs so the root release tags on merge ([#2088](https://github.com/yschimke/compose-ai-tools/issues/2088)) ([a67736e](https://github.com/yschimke/compose-ai-tools/commit/a67736e856a6fac216b73ce0ba99748988b4299e))

## [0.16.3](https://github.com/yschimke/compose-ai-tools/compare/v0.16.2...v0.16.3) (2026-06-29)


### Features

* **bundle:** Ed25519 signing + trust verification for portable bundles ([#2076](https://github.com/yschimke/compose-ai-tools/issues/2076)) ([cd73e42](https://github.com/yschimke/compose-ai-tools/commit/cd73e42199f7c6b8d9c59f43c9a9ba5de78e4bec))
* **daemon:** capture coordinate-free script from live recordings ([#2047](https://github.com/yschimke/compose-ai-tools/issues/2047)) ([96f7b5b](https://github.com/yschimke/compose-ai-tools/commit/96f7b5b5fd328ee569c55278d4262ef903e31c11))
* **deploy:** add generic VPS (Hetzner) hosting for the preview server ([#2068](https://github.com/yschimke/compose-ai-tools/issues/2068)) ([d4b2147](https://github.com/yschimke/compose-ai-tools/commit/d4b21471bcb64c6bf004f0449ed8cf56c3da3f49))
* **deploy:** auto-update the prebuilt image via Watchtower ([#2072](https://github.com/yschimke/compose-ai-tools/issues/2072)) ([e1a33e8](https://github.com/yschimke/compose-ai-tools/commit/e1a33e82befae4517dfa8c0da07fe1c20fa1e67e))
* **deploy:** prebuilt preview-host image from published artifacts ([#2070](https://github.com/yschimke/compose-ai-tools/issues/2070)) ([3f29ef2](https://github.com/yschimke/compose-ai-tools/commit/3f29ef29f0c41eee05d2b07c00e3a07cc0eb0b24))
* **design-artifacts:** editable SVG wireframes in the export bundle ([#2064](https://github.com/yschimke/compose-ai-tools/issues/2064)) ([346d5b3](https://github.com/yschimke/compose-ai-tools/commit/346d5b3b3282c289ac230759ed741bb927cc558f))
* **design-artifacts:** emit a browsable index.html per catalog ([#2059](https://github.com/yschimke/compose-ai-tools/issues/2059)) ([35f21e3](https://github.com/yschimke/compose-ai-tools/commit/35f21e3d5618101eb06ad30cc9d62d18aac6cf4d))
* **design-artifacts:** generate a README.md on each delivery branch ([#2067](https://github.com/yschimke/compose-ai-tools/issues/2067)) ([97a4258](https://github.com/yschimke/compose-ai-tools/commit/97a42580382d33dab4a0afdd56742770f3cd56a9))
* **design-artifacts:** wireframes from the layout-inspector tree ([#2065](https://github.com/yschimke/compose-ai-tools/issues/2065)) ([81b3b82](https://github.com/yschimke/compose-ai-tools/commit/81b3b826af30e5a0fc05baade7711aba6824ee4e))
* editable preview overrides for plain Compose, carried in bundles and served ([#2074](https://github.com/yschimke/compose-ai-tools/issues/2074)) ([8ab79dc](https://github.com/yschimke/compose-ai-tools/commit/8ab79dc864667b8b267f85417816c614e1eac5c5))
* **overrides:** surface declared compose/overrides knobs on Android via sandbox bridge ([#2083](https://github.com/yschimke/compose-ai-tools/issues/2083)) ([1e57b15](https://github.com/yschimke/compose-ai-tools/commit/1e57b15fb81d5cea0c4f0f936d5f34690cac0fee))
* **renderer:** render the Material pressed ripple by settling the Android clock ([#2055](https://github.com/yschimke/compose-ai-tools/issues/2055)) ([c31ea02](https://github.com/yschimke/compose-ai-tools/commit/c31ea0224843557f4363d31b2ee74cd89c7f6b5f))
* **samples:** add component States group (pressed/focused/disabled/toggle) to catalogs ([#2052](https://github.com/yschimke/compose-ai-tools/issues/2052)) ([a810f80](https://github.com/yschimke/compose-ai-tools/commit/a810f80512b3bd060a638c3e89f537486d44cad3))
* **samples:** add design-catalog-m3 sticker-sheet module ([#2048](https://github.com/yschimke/compose-ai-tools/issues/2048)) ([33474c8](https://github.com/yschimke/compose-ai-tools/commit/33474c81a02d2481aeb10766c5583bd6f02f7c70))
* **samples:** add design-catalog-wear-m3 sticker-sheet module ([#2049](https://github.com/yschimke/compose-ai-tools/issues/2049)) ([5d3d1d8](https://github.com/yschimke/compose-ai-tools/commit/5d3d1d81b99719716ffbc9501d1e1e0ecc1a43a1))
* **samples:** blank Wear list-layout template at the breakpoints ([#2063](https://github.com/yschimke/compose-ai-tools/issues/2063)) ([5af3265](https://github.com/yschimke/compose-ai-tools/commit/5af3265ff99cf869da737144b6df886a2f08f839))
* **samples:** transparent backgrounds for Wear component stickers ([#2061](https://github.com/yschimke/compose-ai-tools/issues/2061)) ([a4a7284](https://github.com/yschimke/compose-ai-tools/commit/a4a728432951fabb525b5dbe0fd27e82a314c15c))
* **samples:** Wear size breakpoints + scaling list sample ([#2060](https://github.com/yschimke/compose-ai-tools/issues/2060)) ([8bbad5c](https://github.com/yschimke/compose-ai-tools/commit/8bbad5c50a0965b72741f33d2e7eb9ffef31deb3))
* **serve:** serve published design systems from trusted design-artifacts branches ([#2084](https://github.com/yschimke/compose-ai-tools/issues/2084)) ([9df6ef7](https://github.com/yschimke/compose-ai-tools/commit/9df6ef78f7cd84a0baab0d8a5602019e7a1313ac))
* **serve:** verify uploaded bundles against a producer trust store ([#2081](https://github.com/yschimke/compose-ai-tools/issues/2081)) ([4154388](https://github.com/yschimke/compose-ai-tools/commit/41543884fbac1b44f3cca1ddbb14812ecfedb412))


### Bug Fixes

* **ci:** authenticate the design-parity clone in design-artifacts job ([26583d8](https://github.com/yschimke/compose-ai-tools/commit/26583d85044999508483b53a6ce56571ceef1433))
* **ci:** clone design-parity anonymously in design-artifacts job ([#2053](https://github.com/yschimke/compose-ai-tools/issues/2053)) ([8ca2766](https://github.com/yschimke/compose-ai-tools/commit/8ca2766ec1dacb7bdcb68285ab709b2432c3f968))
* **ci:** guard null widthDp in the design-artifacts driver ([058ee10](https://github.com/yschimke/compose-ai-tools/commit/058ee104ec36b72bf1c0c77ebf2218c4cc1ac372))
* **ci:** source the design-artifacts export engine from npm, not a private clone ([#2056](https://github.com/yschimke/compose-ai-tools/issues/2056)) ([d5e8f77](https://github.com/yschimke/compose-ai-tools/commit/d5e8f77b220873ad58043ef186ded24522be041b))
* **deploy:** install Mesa software GL so Skiko renders headless ([#2069](https://github.com/yschimke/compose-ai-tools/issues/2069)) ([e5d97d8](https://github.com/yschimke/compose-ai-tools/commit/e5d97d8d8174f7e2ce8b8645888f4ed87c63ce71))
* **renderer:** re-capture animation/scroll/focus frames that fail to decode ([#2082](https://github.com/yschimke/compose-ai-tools/issues/2082)) ([41c8926](https://github.com/yschimke/compose-ai-tools/commit/41c8926dcdba41c731d83d8f3848a0042ce4df4a))
* **renderer:** settle END scroll captures so the Wear EdgeButton renders at rest ([3ed856c](https://github.com/yschimke/compose-ai-tools/commit/3ed856c5e1df6002399317ca60aefdb61db1e7a0))
* **samples:** make Wear EdgeButton sticker render deterministic ([#2051](https://github.com/yschimke/compose-ai-tools/issues/2051)) ([46f69c1](https://github.com/yschimke/compose-ai-tools/commit/46f69c1185fa461e083b9fd47c443e8eaabd38e1))
* **serve:** retry coalesced renders, cap concurrency, bound frame time ([#2071](https://github.com/yschimke/compose-ai-tools/issues/2071)) ([71be715](https://github.com/yschimke/compose-ai-tools/commit/71be7153de10212eb02c23d5f206dbe90c77c4e7))

## [0.16.2](https://github.com/yschimke/compose-ai-tools/compare/v0.16.1...v0.16.2) (2026-06-22)


### Bug Fixes

* **release:** don't let clients-v* releases claim GitHub "latest" ([#2045](https://github.com/yschimke/compose-ai-tools/issues/2045)) ([c1077b6](https://github.com/yschimke/compose-ai-tools/commit/c1077b68d0adb916409d09baa78e28ee5dfb3a81))

## [0.16.1](https://github.com/yschimke/compose-ai-tools/compare/v0.16.0...v0.16.1) (2026-06-22)


### Features

* **a11y:** render the TalkBack focus overlay in desktop recordings ([#1956](https://github.com/yschimke/compose-ai-tools/issues/1956)) ([#1973](https://github.com/yschimke/compose-ai-tools/issues/1973)) ([4abaab1](https://github.com/yschimke/compose-ai-tools/commit/4abaab1e57a42fd0bb9236cfbdf97db9e26b1ad7))
* **a11y:** scriptable TalkBack next/previous focus navigation ([#1956](https://github.com/yschimke/compose-ai-tools/issues/1956)) ([#1976](https://github.com/yschimke/compose-ai-tools/issues/1976)) ([b0ca2b2](https://github.com/yschimke/compose-ai-tools/commit/b0ca2b26196b30529cea08f10c7f63277dbe6d0f))
* **a11y:** TalkBack visualization, utterance composition + scriptable verbs ([#1956](https://github.com/yschimke/compose-ai-tools/issues/1956)) ([#1962](https://github.com/yschimke/compose-ai-tools/issues/1962)) ([a7bc439](https://github.com/yschimke/compose-ai-tools/commit/a7bc43900cdb6ac36951d6b09d5c59b86f361613))
* add launcher mode for widget previews ([#1971](https://github.com/yschimke/compose-ai-tools/issues/1971)) ([8c4e066](https://github.com/yschimke/compose-ai-tools/commit/8c4e066dd4689cc323c0cc8364126f04749d7a19))
* **cli:** accept client-contributed bundles at runtime (shared/public mode) ([#2027](https://github.com/yschimke/compose-ai-tools/issues/2027)) ([fa2e7cf](https://github.com/yschimke/compose-ai-tools/commit/fa2e7cf42a89efad7676191970f2709660c0bc4f))
* **clients:** mobile + wear session-viewer clients for the serve stream lane ([#1997](https://github.com/yschimke/compose-ai-tools/issues/1997)) ([20d24e0](https://github.com/yschimke/compose-ai-tools/commit/20d24e07b0282a6ef04c529fd2e6b3df13774523))
* **cli:** ephemeral mode — exit the server when idle ([#2024](https://github.com/yschimke/compose-ai-tools/issues/2024)) ([6b589e0](https://github.com/yschimke/compose-ai-tools/commit/6b589e037e41429089c167b0e29737a73a949258))
* **cli:** group non-core commands under inspect/capture/share/setup ([#2009](https://github.com/yschimke/compose-ai-tools/issues/2009)) ([4f0e489](https://github.com/yschimke/compose-ai-tools/commit/4f0e4895f8406a355fe8672d13838743f0a7830e))
* **cli:** richer interactive input for serve live lane (drag, scroll, keyboard) ([#2003](https://github.com/yschimke/compose-ai-tools/issues/2003)) ([790b494](https://github.com/yschimke/compose-ai-tools/commit/790b494a12b0892515c04064f1dbaefca68782e3))
* **cli:** serve — LAN preview server + portable bundle (Remote Sessions tier 1) ([#1982](https://github.com/yschimke/compose-ai-tools/issues/1982)) ([c205613](https://github.com/yschimke/compose-ai-tools/commit/c20561318f30d0d370a137629f1d4f6ffa826170))
* **cli:** serve streamed-frame lane over WebSocket (tier-2 spike) ([#1989](https://github.com/yschimke/compose-ai-tools/issues/1989)) ([4eb5c11](https://github.com/yschimke/compose-ai-tools/commit/4eb5c11bb74214b7b8c8c27e205565b18c817c68))
* **cli:** share one daemon stream across watchers + preview switch ([#2010](https://github.com/yschimke/compose-ai-tools/issues/2010)) ([6565170](https://github.com/yschimke/compose-ai-tools/commit/65651702be1a751f933eca1448408b60981af0f2))
* **cli:** shared mode — host pre-rendered portable bundles ([#2025](https://github.com/yschimke/compose-ai-tools/issues/2025)) ([4dad933](https://github.com/yschimke/compose-ai-tools/commit/4dad9335155551ae12184f7922d5cb85c45fe696))
* **cli:** suspend/resume serve sessions instead of running daemons forever ([#2017](https://github.com/yschimke/compose-ai-tools/issues/2017)) ([c34d792](https://github.com/yschimke/compose-ai-tools/commit/c34d7924789dfce228ceaf238f50cae0444134ac))
* composite previews into real device-art bezels ([#1981](https://github.com/yschimke/compose-ai-tools/issues/1981)) ([cbd61d0](https://github.com/yschimke/compose-ai-tools/commit/cbd61d057a0ae8d79076267af5c6ad2c61195482))
* **data:** add compose/shared-element data-product core model ([#1974](https://github.com/yschimke/compose-ai-tools/issues/1974)) ([7d3fbfa](https://github.com/yschimke/compose-ai-tools/commit/7d3fbfa50fe5177be42ff06b76da59338431426d))
* **deploy:** add Cloud Run hosting for the preview server ([#2037](https://github.com/yschimke/compose-ai-tools/issues/2037)) ([693a114](https://github.com/yschimke/compose-ai-tools/commit/693a1148781b8507690cb48a43fea3c77d216044))
* **deploy:** add Oracle Cloud Always Free hosting for the preview server ([#2038](https://github.com/yschimke/compose-ai-tools/issues/2038)) ([00ec811](https://github.com/yschimke/compose-ai-tools/commit/00ec8113071186b2584b48a42f4255332c27054b))
* **fake-emulator:** full EmulatorController gRPC surface + adb-shell device-setting overrides ([#2034](https://github.com/yschimke/compose-ai-tools/issues/2034)) ([cd63959](https://github.com/yschimke/compose-ai-tools/commit/cd639599f48e841f5e62f2280e56731d5c515cc9))
* **fake-emulator:** impersonate an Android emulator over ADB + emulator gRPC ([#2032](https://github.com/yschimke/compose-ai-tools/issues/2032)) ([ede7330](https://github.com/yschimke/compose-ai-tools/commit/ede73301e1920ebcb43fc619cc7ccc197b012fb2))
* **gradle-plugin:** add configuration-only preview plugin and shared DSL module ([#1985](https://github.com/yschimke/compose-ai-tools/issues/1985)) ([f89f25a](https://github.com/yschimke/compose-ai-tools/commit/f89f25a551e1293c39a6cd13fe48de073a2c7b00))
* **gradle-plugin:** record configured variant + enabled in the applied marker ([#2001](https://github.com/yschimke/compose-ai-tools/issues/2001)) ([508d655](https://github.com/yschimke/compose-ai-tools/commit/508d655fe2bc1d4add6908d6e8f4d8d6428b991a))
* **recording:** add `compose-preview record` command and first-class GIF format ([#1960](https://github.com/yschimke/compose-ai-tools/issues/1960)) ([6097a58](https://github.com/yschimke/compose-ai-tools/commit/6097a58228de4f139f3de109aee907926ab053c4))
* **recording:** assert.a11y gates a recording on ATF findings ([#1966](https://github.com/yschimke/compose-ai-tools/issues/1966)) ([#1983](https://github.com/yschimke/compose-ai-tools/issues/1983)) ([1912da9](https://github.com/yschimke/compose-ai-tools/commit/1912da9a4f340f428fbdb4d39cd11d4ae1e60b5c))
* **recording:** assert.pixels golden-image check against a committed baseline ([#1967](https://github.com/yschimke/compose-ai-tools/issues/1967)) ([#1987](https://github.com/yschimke/compose-ai-tools/issues/1987)) ([2a5dcdc](https://github.com/yschimke/compose-ai-tools/commit/2a5dcdc8f4b1c2849a0e3139a9d7f8a92c992808))
* **recording:** assert.textEquals — assert a resolved node's text ([#1972](https://github.com/yschimke/compose-ai-tools/issues/1972)) ([773c654](https://github.com/yschimke/compose-ai-tools/commit/773c654dcecdbd4f7cfecae09b3b1571d278012f))
* **recording:** assert.visible / assert.notVisible script events that fail the recording ([#1963](https://github.com/yschimke/compose-ai-tools/issues/1963)) ([e71fc64](https://github.com/yschimke/compose-ai-tools/commit/e71fc647776a6248f9d24d8e6494702145cd33b9))
* **recording:** wire assert.visible / assert.notVisible on the Android backend ([#1977](https://github.com/yschimke/compose-ai-tools/issues/1977)) ([fd4a985](https://github.com/yschimke/compose-ai-tools/commit/fd4a985f3a18dcbf098dbe90399035504df8bbd1))
* **samples:** cover runtime shaders (SkSL + AGSL) in the preview pipeline ([#1952](https://github.com/yschimke/compose-ai-tools/issues/1952)) ([61f06ec](https://github.com/yschimke/compose-ai-tools/commit/61f06ec355af49f981fa19dc145f5871794dddac))
* **samples:** Remote Compose gradient-shader preview with a named-color control ([#1961](https://github.com/yschimke/compose-ai-tools/issues/1961)) ([3d4f89a](https://github.com/yschimke/compose-ai-tools/commit/3d4f89a8101b55db0a89deb5e1bc006854f8d4e6))
* **samples:** shader feature-survey gallery (SkSL + AGSL, still + animated) ([#1958](https://github.com/yschimke/compose-ai-tools/issues/1958)) ([110b1e5](https://github.com/yschimke/compose-ai-tools/commit/110b1e5d574a85b6c2e4fee2e1236fedd44207d9))
* **touch-overlay:** fling velocity arrow + long-press progress ring ([#1959](https://github.com/yschimke/compose-ai-tools/issues/1959)) ([2235dee](https://github.com/yschimke/compose-ai-tools/commit/2235dee524a7da98cc0d0c9d9e28460ae2f4bd43))
* **touch-overlay:** mark releases the composition didn't consume ([#1970](https://github.com/yschimke/compose-ai-tools/issues/1970)) ([4020383](https://github.com/yschimke/compose-ai-tools/commit/40203831ca74c0653f2a43af2801bb00cf2d22ee))
* **touch-overlay:** richer tap / drag / pinch gesture overlay ([#1954](https://github.com/yschimke/compose-ai-tools/issues/1954)) ([6cbe14c](https://github.com/yschimke/compose-ai-tools/commit/6cbe14c3cb7601b05cc3f34c2006fbfcef07afdc))
* **touch-overlay:** two-finger rotation + pan, N-touch hull + count badge ([#1978](https://github.com/yschimke/compose-ai-tools/issues/1978)) ([03a7691](https://github.com/yschimke/compose-ai-tools/commit/03a7691598e8a3d2b9f6ad0ad756f40d2cf22559))
* **vscode:** read configured variant/enabled from the applied marker ([#2014](https://github.com/yschimke/compose-ai-tools/issues/2014)) ([8b612de](https://github.com/yschimke/compose-ai-tools/commit/8b612deeff622b1d88cdc0b727a2fa19784bf86f))
* **xr-composite:** map the preview onto the device surface in the GLB preview ([#1996](https://github.com/yschimke/compose-ai-tools/issues/1996)) ([e1efc93](https://github.com/yschimke/compose-ai-tools/commit/e1efc93e6d87d7b826a48ad99c28a8b9081a6e4b))


### Bug Fixes

* **cli:** derive command detection from a guarded flag registry ([#2006](https://github.com/yschimke/compose-ai-tools/issues/2006)) ([6512aa3](https://github.com/yschimke/compose-ai-tools/commit/6512aa3e794104911fefd96d3718c0dc7c9cf2ec))
* **cli:** fail project-mode revision builds closed (RCE) pending hardening ([#2029](https://github.com/yschimke/compose-ai-tools/issues/2029)) ([80ee188](https://github.com/yschimke/compose-ai-tools/commit/80ee1881e7d0e34cfb6649fa0c81d83bf0ef8f11))
* **cli:** gate project-mode revisions behind a ref allowlist (RCE) ([#2031](https://github.com/yschimke/compose-ai-tools/issues/2031)) ([5d0fe8b](https://github.com/yschimke/compose-ai-tools/commit/5d0fe8bf558063783b55b1896c89a4830fd1eb52))
* **cli:** keep auto-inject on when only the config-only plugin is convention-supplied ([#1992](https://github.com/yschimke/compose-ai-tools/issues/1992)) ([44b809b](https://github.com/yschimke/compose-ai-tools/commit/44b809b8855f883188ceb07eafdae2f643e1bf94))
* **fake-emulator:** move the a11y subscription with the launched preview ([#2036](https://github.com/yschimke/compose-ai-tools/issues/2036)) ([e094943](https://github.com/yschimke/compose-ai-tools/commit/e094943cab64bb56e5fc79ad1f9980c254b5155d))
* make device-frame prefetch work and un-break Bundle Render E2E ([#1984](https://github.com/yschimke/compose-ai-tools/issues/1984)) ([983ec6a](https://github.com/yschimke/compose-ai-tools/commit/983ec6aeef52bc72efa12e4921e4f45ecdecb4f0))
* **recording:** publish-safe PixelDiff + snapshot assert.pixels at event position ([#1967](https://github.com/yschimke/compose-ai-tools/issues/1967)) ([#1990](https://github.com/yschimke/compose-ai-tools/issues/1990)) ([556d6e4](https://github.com/yschimke/compose-ai-tools/commit/556d6e4dfa5f75fcd56c084eafae75b2fad65211))
* **renderer:** concise RenderPreviewEntry.toString so preview test filenames don't overflow ([#2023](https://github.com/yschimke/compose-ai-tools/issues/2023)) ([dd26e50](https://github.com/yschimke/compose-ai-tools/commit/dd26e50f7b9bd45d442b8c9b795f3a7a29bddb20))
* **renderer:** diagnose truncated animated-frame PNGs instead of opaque IIOException ([#2035](https://github.com/yschimke/compose-ai-tools/issues/2035)) ([e3df7fe](https://github.com/yschimke/compose-ai-tools/commit/e3df7fef8479c43f39d096eaba4173bc7201aafa))

## [0.16.0](https://github.com/yschimke/compose-ai-tools/compare/v0.15.13...v0.16.0) (2026-06-18)


### ⚠ BREAKING CHANGES

* **compose/semantics:** consolidate flat layout* text fields into themed sub-objects ([#1945](https://github.com/yschimke/compose-ai-tools/issues/1945))

### Features

* **cli:** guide convention-plugin builds when auto-inject can't see AGP ([#1948](https://github.com/yschimke/compose-ai-tools/issues/1948)) ([9e36505](https://github.com/yschimke/compose-ai-tools/commit/9e365053410c3460b152a231062b777dcce44164))
* **compose/semantics:** consolidate flat layout* text fields into themed sub-objects ([#1945](https://github.com/yschimke/compose-ai-tools/issues/1945)) ([d45889d](https://github.com/yschimke/compose-ai-tools/commit/d45889dc29a491d62d4f8e45e9948bf7b996ecad))
* **compose/semantics:** emit per-node font identity (family/weight/style/variation) ([#1935](https://github.com/yschimke/compose-ai-tools/issues/1935)) ([5e814a4](https://github.com/yschimke/compose-ai-tools/commit/5e814a43659d449f28e977342e57c7e26a1d65c6))
* **daemon/history:** history/diff data mode — a11y/semantics/theme diff ([#1873](https://github.com/yschimke/compose-ai-tools/issues/1873)) ([#1949](https://github.com/yschimke/compose-ai-tools/issues/1949)) ([f5f079c](https://github.com/yschimke/compose-ai-tools/commit/f5f079c5c5634c5fe42287647a7a4640ef7f3081))
* **samples:** shared-element transitions + Compose 1.11 visual-debug previews ([#1944](https://github.com/yschimke/compose-ai-tools/issues/1944)) ([167f213](https://github.com/yschimke/compose-ai-tools/commit/167f2134b08f23211f43127656812fd12808de06))


### Bug Fixes

* **bundle:** don't require classes/app.jar in IR-backed bundles ([#1950](https://github.com/yschimke/compose-ai-tools/issues/1950)) ([129a447](https://github.com/yschimke/compose-ai-tools/commit/129a4470430b06e8afcf4a915c671bf268b016cc))

## [0.15.13](https://github.com/yschimke/compose-ai-tools/compare/v0.15.12...v0.15.13) (2026-06-17)


### Features

* A/B compare nominated preview variants side-by-side in CI ([#1937](https://github.com/yschimke/compose-ai-tools/issues/1937)) ([573000d](https://github.com/yschimke/compose-ai-tools/commit/573000d7c1275dd9072e504eb82876e6303ee9f0))
* produce layout/inspector on desktop and unify modifier-token resolution ([#1941](https://github.com/yschimke/compose-ai-tools/issues/1941)) ([9351469](https://github.com/yschimke/compose-ai-tools/commit/935146920446c02fb233453da4ef8f5c0cdbfacb))
* **renderer-desktop:** simulate Android system bars for showSystemUi ([#1930](https://github.com/yschimke/compose-ai-tools/issues/1930)) ([#1942](https://github.com/yschimke/compose-ai-tools/issues/1942)) ([8d1725f](https://github.com/yschimke/compose-ai-tools/commit/8d1725f9f32f97a1445ef56c744a58be6b468452))


### Bug Fixes

* **apply:** default cli-version to auto so the CLI tracks the pinned plugin ([#1920](https://github.com/yschimke/compose-ai-tools/issues/1920)) ([#1938](https://github.com/yschimke/compose-ai-tools/issues/1938)) ([2cf261d](https://github.com/yschimke/compose-ai-tools/commit/2cf261d1beb195d4194cc9422f699c1f0cf9ad1f))
* **cli:** keep discovery working when a convention plugin supplies the preview plugin ([#1939](https://github.com/yschimke/compose-ai-tools/issues/1939)) ([ff6893e](https://github.com/yschimke/compose-ai-tools/commit/ff6893ee53371b40f71633a97f5bcbb6420504ac))

## [0.15.12](https://github.com/yschimke/compose-ai-tools/compare/v0.15.11...v0.15.12) (2026-06-16)


### Bug Fixes

* **bundle:** pack module bytecode from the scoped PROJECT CLASSES artifact ([#1928](https://github.com/yschimke/compose-ai-tools/issues/1928)) ([d646485](https://github.com/yschimke/compose-ai-tools/commit/d64648550b1d3acb111f986629c1f24f907d7698))
* **discovery:** match project classes by canonical path for symlinked build trees ([#1931](https://github.com/yschimke/compose-ai-tools/issues/1931)) ([8ca3063](https://github.com/yschimke/compose-ai-tools/commit/8ca306380c61b194ea75261ef08bc842935e8213))

## [0.15.11](https://github.com/yschimke/compose-ai-tools/compare/v0.15.10...v0.15.11) (2026-06-16)


### Bug Fixes

* **discovery:** find previews under AGP 9.x built-in Kotlin ([#1924](https://github.com/yschimke/compose-ai-tools/issues/1924)) ([#1925](https://github.com/yschimke/compose-ai-tools/issues/1925)) ([7953931](https://github.com/yschimke/compose-ai-tools/commit/7953931eeba628144de88105335bfbd9095fa0dc))

## [0.15.10](https://github.com/yschimke/compose-ai-tools/compare/v0.15.9...v0.15.10) (2026-06-16)


### Features

* **daemon:** curate the reporting branch by publish policy (skip dirty / off-branch renders) ([#1922](https://github.com/yschimke/compose-ai-tools/issues/1922)) ([d8dfab9](https://github.com/yschimke/compose-ai-tools/commit/d8dfab99788b6a897fbd102126bae07ccc7bb45a))
* **daemon:** GitRefHistorySource WRITE_PUSH — publish the reporting branch to a remote ([#1918](https://github.com/yschimke/compose-ai-tools/issues/1918)) ([2d41cc0](https://github.com/yschimke/compose-ai-tools/commit/2d41cc079322ed8a1ba95227147b6b5448f87feb))
* **vscode:** read data-product diffs from the reporting branch ([#1915](https://github.com/yschimke/compose-ai-tools/issues/1915)) ([630d127](https://github.com/yschimke/compose-ai-tools/commit/630d127d18620575da4f0673d8b555c31a89dd9b))


### Bug Fixes

* **apply:** guard against CLI/plugin version skew ([#1920](https://github.com/yschimke/compose-ai-tools/issues/1920)) ([#1921](https://github.com/yschimke/compose-ai-tools/issues/1921)) ([de9b334](https://github.com/yschimke/compose-ai-tools/commit/de9b33423990caf10f36f6381f0ef025f504348c))
* **daemon:** read live git state for the reporting-branch curation gate ([#1923](https://github.com/yschimke/compose-ai-tools/issues/1923)) ([d13b91b](https://github.com/yschimke/compose-ai-tools/commit/d13b91b9f64c2173afafcb75becfaa589618f1b7))


### Performance Improvements

* **daemon:** debounce reporting-branch commits across a render burst ([#1919](https://github.com/yschimke/compose-ai-tools/issues/1919)) ([3ff98f0](https://github.com/yschimke/compose-ai-tools/commit/3ff98f04ba69df0d8bd761e3d551b94cd3b8f1c0))

## [0.15.9](https://github.com/yschimke/compose-ai-tools/compare/v0.15.8...v0.15.9) (2026-06-15)


### Features

* **daemon:** commit-walk timeline read for the reporting branch ([#1913](https://github.com/yschimke/compose-ai-tools/issues/1913)) ([098f0fe](https://github.com/yschimke/compose-ai-tools/commit/098f0feb09850a897a95e6215e9038e8e16fef98))
* **daemon:** extend compose/semantics token capture (gap, border, non-dp radii) ([#1910](https://github.com/yschimke/compose-ai-tools/issues/1910)) ([bb44285](https://github.com/yschimke/compose-ai-tools/commit/bb442858838299340798ed442cb0d05a823a99b8))
* **daemon:** per-call ref param for history list/read/diff ([#1909](https://github.com/yschimke/compose-ai-tools/issues/1909)) ([000b5c9](https://github.com/yschimke/compose-ai-tools/commit/000b5c90601e738bd83f2cb834a5b5366c7d9038))
* **vscode:** show a11y data-diff below the pixel diff in history panel ([#1914](https://github.com/yschimke/compose-ai-tools/issues/1914)) ([00dc550](https://github.com/yschimke/compose-ai-tools/commit/00dc5500c8eba4b3bf0a4c2be0711cb3853a8f16))
* **vscode:** show semantics data-diff below the pixel diff in history panel ([#1904](https://github.com/yschimke/compose-ai-tools/issues/1904)) ([e684701](https://github.com/yschimke/compose-ai-tools/commit/e6847012f9f4ecd9fd1f0261c7c419964b54703e))
* **vscode:** show theme data-diff below the pixel diff in history panel ([#1912](https://github.com/yschimke/compose-ai-tools/issues/1912)) ([6076e07](https://github.com/yschimke/compose-ai-tools/commit/6076e07861fad5a32f7a72c5c12cb633e899a693))
* **vscode:** view render history from a reporting branch in the History panel ([#1911](https://github.com/yschimke/compose-ai-tools/issues/1911)) ([c3ff762](https://github.com/yschimke/compose-ai-tools/commit/c3ff7628d3e0d0900b4a4b187ea61f4a9d7264d4))


### Bug Fixes

* **vscode:** correct history semantics-diff direction; add harness fixture ([#1907](https://github.com/yschimke/compose-ai-tools/issues/1907)) ([0e57c59](https://github.com/yschimke/compose-ai-tools/commit/0e57c597c05d51b3982ca16448ff60d2794267a1))

## [0.15.8](https://github.com/yschimke/compose-ai-tools/compare/v0.15.7...v0.15.8) (2026-06-15)


### Features

* **cli:** history diff --mode pixel (local pixel diff) ([#1896](https://github.com/yschimke/compose-ai-tools/issues/1896)) ([ffd6ae3](https://github.com/yschimke/compose-ai-tools/commit/ffd6ae3b4913d87a470d65e16376ef5810a72354))
* **cli:** history diff --mode semantics (local semantics diff) ([#1900](https://github.com/yschimke/compose-ai-tools/issues/1900)) ([f76eb1e](https://github.com/yschimke/compose-ai-tools/commit/f76eb1e6fcbf1a09091260428cbad7cf9fb5673f))
* **daemon:** emit resolved design tokens on compose/semantics nodes ([#1897](https://github.com/yschimke/compose-ai-tools/issues/1897)) ([#1901](https://github.com/yschimke/compose-ai-tools/issues/1901)) ([827a72e](https://github.com/yschimke/compose-ai-tools/commit/827a72ef389094c77f484f93ac3002553f8ade36))
* **vscode:** port semantics differ + history data-diff presenter ([#1902](https://github.com/yschimke/compose-ai-tools/issues/1902)) ([9990606](https://github.com/yschimke/compose-ai-tools/commit/99906066b7adb1cd87b7bfe6ea6aeae53fbc2811))

## [0.15.7](https://github.com/yschimke/compose-ai-tools/compare/v0.15.6...v0.15.7) (2026-06-15)


### Features

* **daemon:** implement history/diff pixel mode (H5) ([#1892](https://github.com/yschimke/compose-ai-tools/issues/1892)) ([10f1bca](https://github.com/yschimke/compose-ai-tools/commit/10f1bca04e3a230dae673efce6242b3e4daa5ecf))


### Bug Fixes

* **daemon:** write compose/semantics JSON sidecar on the desktop backend ([#1885](https://github.com/yschimke/compose-ai-tools/issues/1885) follow-up) ([#1891](https://github.com/yschimke/compose-ai-tools/issues/1891)) ([86e300a](https://github.com/yschimke/compose-ai-tools/commit/86e300a53e34ce9d5f80a289c0b992c0e0a9e5fc))

## [0.15.6](https://github.com/yschimke/compose-ai-tools/compare/v0.15.5...v0.15.6) (2026-06-15)


### Features

* **cli:** add history list/read/diff commands ([#1883](https://github.com/yschimke/compose-ai-tools/issues/1883)) ([90ce3a8](https://github.com/yschimke/compose-ai-tools/commit/90ce3a80ea304795e7994eb67112bb3625206039))
* **daemon:** enable history recording by default; gate VS Code history UI behind early-access flag ([#1884](https://github.com/yschimke/compose-ai-tools/issues/1884)) ([9c8be60](https://github.com/yschimke/compose-ai-tools/commit/9c8be60777a7f83af23ff7c40c9a0be5d089bca7))
* **daemon:** GitRefHistorySource WRITE_LOCAL — publish render history to the reporting branch ([#1878](https://github.com/yschimke/compose-ai-tools/issues/1878)) ([66c04ed](https://github.com/yschimke/compose-ai-tools/commit/66c04ed744e59b9e3b4e8ac0c5b64945d3d82f3d))


### Bug Fixes

* **cli:** keep bundle pack --with-semantics best-effort when daemon-start fails ([#1885](https://github.com/yschimke/compose-ai-tools/issues/1885)) ([#1886](https://github.com/yschimke/compose-ai-tools/issues/1886)) ([e312740](https://github.com/yschimke/compose-ai-tools/commit/e312740c3934ec1fcb6b98773ade6768bd3451c3))

## [0.15.5](https://github.com/yschimke/compose-ai-tools/compare/v0.15.4...v0.15.5) (2026-06-14)


### Features

* **daemon:** archive a11y + theme data products with each history entry ([#1876](https://github.com/yschimke/compose-ai-tools/issues/1876)) ([a96c05a](https://github.com/yschimke/compose-ai-tools/commit/a96c05afb04ea05c31cfef39a836bf8199bb0417))
* **schema:** publish versioned report schemas + reporting-branch contract ([#1874](https://github.com/yschimke/compose-ai-tools/issues/1874)) ([55c6924](https://github.com/yschimke/compose-ai-tools/commit/55c6924c47042a7ab99b7b082f4f55ef06e6f410))


### Bug Fixes

* **cli:** don't inject the plugin classpath into ancestors of a pre-applied module ([#1855](https://github.com/yschimke/compose-ai-tools/issues/1855)) ([#1877](https://github.com/yschimke/compose-ai-tools/issues/1877)) ([71cdba3](https://github.com/yschimke/compose-ai-tools/commit/71cdba3544806f7fe0f9f31e3f380538b2a9122e))

## [0.15.4](https://github.com/yschimke/compose-ai-tools/compare/v0.15.3...v0.15.4) (2026-06-14)


### Features

* **daemon:** a11y/hierarchy refs + structured target-resolution diagnostics ([#1784](https://github.com/yschimke/compose-ai-tools/issues/1784)) ([#1861](https://github.com/yschimke/compose-ai-tools/issues/1861)) ([f262fd3](https://github.com/yschimke/compose-ai-tools/commit/f262fd334fd03b18f2a4973587054d0ffe3149c4))
* **daemon:** classify renderFailed into a fine-grained error taxonomy ([#1856](https://github.com/yschimke/compose-ai-tools/issues/1856)) ([2ba930d](https://github.com/yschimke/compose-ai-tools/commit/2ba930db4eb14bbf75f78f0ca5941e254ea413e9))
* **daemon:** history/diff mode=SEMANTICS — pixel-free semantics regression diff ([#1785](https://github.com/yschimke/compose-ai-tools/issues/1785)) ([#1862](https://github.com/yschimke/compose-ai-tools/issues/1862)) ([43ce04f](https://github.com/yschimke/compose-ai-tools/commit/43ce04f2ae28f0e892b4c7fe7a90dba0c535e180))
* **mcp:** default record_preview to the frames observation ([#1865](https://github.com/yschimke/compose-ai-tools/issues/1865)) ([d1c4c5a](https://github.com/yschimke/compose-ai-tools/commit/d1c4c5a23ce6b73156e578889cbb9d2dfffc5fba))
* **mcp:** default render_preview to the structured-first observation ([#1857](https://github.com/yschimke/compose-ai-tools/issues/1857)) ([287e0e3](https://github.com/yschimke/compose-ai-tools/commit/287e0e35ba585c83001a1f12c6123a7fde24ce9d))
* **mcp:** infer probe assertions in record_preview emitTest codegen ([#1858](https://github.com/yschimke/compose-ai-tools/issues/1858)) ([a6e2686](https://github.com/yschimke/compose-ai-tools/commit/a6e2686df261f58b275779a4ac23338da94028ca))
* render-matrix CLI command + render_matrix contact sheet ([#1788](https://github.com/yschimke/compose-ai-tools/issues/1788)) ([#1864](https://github.com/yschimke/compose-ai-tools/issues/1864)) ([58742a9](https://github.com/yschimke/compose-ai-tools/commit/58742a945d4b16205731937cec7896c0abe07b63))


### Bug Fixes

* **plugin:** keep CLI detection working when a non-renderable KMP-Android module is present ([#1855](https://github.com/yschimke/compose-ai-tools/issues/1855)) ([#1863](https://github.com/yschimke/compose-ai-tools/issues/1863)) ([1c113d6](https://github.com/yschimke/compose-ai-tools/commit/1c113d6638a9b3afcc66e18d44483765d2448c11))

## [0.15.3](https://github.com/yschimke/compose-ai-tools/compare/v0.15.2...v0.15.3) (2026-06-14)


### Bug Fixes

* **plugin:** skip non-renderable KMP-Android modules instead of failing the desktop render ([#1853](https://github.com/yschimke/compose-ai-tools/issues/1853)) ([c4b85cb](https://github.com/yschimke/compose-ai-tools/commit/c4b85cb0418f281bce963ff765dc57704a099c4a))

## [0.15.2](https://github.com/yschimke/compose-ai-tools/compare/v0.15.1...v0.15.2) (2026-06-14)


### Features

* **cli:** auto-inject the preview plugin into KMP-Android library modules ([#1850](https://github.com/yschimke/compose-ai-tools/issues/1850)) ([ee4bee6](https://github.com/yschimke/compose-ai-tools/commit/ee4bee6700ed66d1576c1a19eae9591e66fcb2af))
* **theme:** populate compose/theme.consumers via resolved-value attribution ([#1848](https://github.com/yschimke/compose-ai-tools/issues/1848)) ([67d318d](https://github.com/yschimke/compose-ai-tools/commit/67d318ddd0e9278f247d0bcc1db79f8659b21d0b))


### Bug Fixes

* **plugin:** scope desktop lenient artifact views to the androidRuntimeClasspath fallback ([#1851](https://github.com/yschimke/compose-ai-tools/issues/1851)) ([d6cdd24](https://github.com/yschimke/compose-ai-tools/commit/d6cdd24e94b87cd81701bd0330e54dfa0ad174b7))

## [0.15.1](https://github.com/yschimke/compose-ai-tools/compare/v0.15.0...v0.15.1) (2026-06-13)


### Features

* **bundle:** carry per-preview semantics blob via pack --with-semantics ([#1845](https://github.com/yschimke/compose-ai-tools/issues/1845)) ([6e9c4b9](https://github.com/yschimke/compose-ai-tools/commit/6e9c4b9e465d124bd95b51b0f2d61255560bdb66))
* **bundle:** optionally carry cover-preview data-extension reports (schema v7) ([#1840](https://github.com/yschimke/compose-ai-tools/issues/1840)) ([f8d083d](https://github.com/yschimke/compose-ai-tools/commit/f8d083d8718a0b13da674e29be2d39382f5a1a1a))
* **cli:** add bundle embed — web embed ("js bundle") from a preview bundle ([#1837](https://github.com/yschimke/compose-ai-tools/issues/1837)) ([a1f5c7f](https://github.com/yschimke/compose-ai-tools/commit/a1f5c7f48f15de664332f2899ee182cb3aaa943a))
* **cli:** bundle embed --in-bundle — embed web resources into the bundle zip ([#1839](https://github.com/yschimke/compose-ai-tools/issues/1839)) ([50db98b](https://github.com/yschimke/compose-ai-tools/commit/50db98bc2c1537bc0098b29c8bb3691b5eb0f55b))


### Bug Fixes

* **desktop:** resolve renderer in the consumer's graph so Skiko stays coherent ([#1846](https://github.com/yschimke/compose-ai-tools/issues/1846)) ([f8c1264](https://github.com/yschimke/compose-ai-tools/commit/f8c12646772e7f41882e503d5a401b648f415093))

## [0.15.0](https://github.com/yschimke/compose-ai-tools/compare/v0.14.1...v0.15.0) (2026-06-12)


### ⚠ BREAKING CHANGES

* **cli:** unify share-gist + publish-images into share-preview ([#1833](https://github.com/yschimke/compose-ai-tools/issues/1833))

### Features

* **cli:** unify share-gist + publish-images into share-preview ([#1833](https://github.com/yschimke/compose-ai-tools/issues/1833)) ([0e440bb](https://github.com/yschimke/compose-ai-tools/commit/0e440bbce0ae9bf834fa1e1f12c561a6da88f071))


### Bug Fixes

* **ci:** rename reusable codex-review secret off the reserved GITHUB_ prefix ([#1832](https://github.com/yschimke/compose-ai-tools/issues/1832)) ([953e776](https://github.com/yschimke/compose-ai-tools/commit/953e776913014460ca35e2f64b0b2cd3cd11ddaf))
* **mcp:** install request handlers before connecting the stdio transport ([#1834](https://github.com/yschimke/compose-ai-tools/issues/1834)) ([36659e3](https://github.com/yschimke/compose-ai-tools/commit/36659e30af1e0b8be4b4b4b35ee9ee81b71190ab))

## [0.14.1](https://github.com/yschimke/compose-ai-tools/compare/v0.14.0...v0.14.1) (2026-06-11)


### Bug Fixes

* honour @Preview(fontScale) on the Desktop/CMP pipeline ([#1830](https://github.com/yschimke/compose-ai-tools/issues/1830)) ([071a50e](https://github.com/yschimke/compose-ai-tools/commit/071a50e4976cb2df13765b5099d2260e37c8bf37))
* **resources:** skip themed adaptive-icon captures when no `<monochrome>` layer ([#1829](https://github.com/yschimke/compose-ai-tools/issues/1829)) ([147bc36](https://github.com/yschimke/compose-ai-tools/commit/147bc3683b8de435be97a88bf45ff78cd02ab865))

## [0.14.0](https://github.com/yschimke/compose-ai-tools/compare/v0.13.4...v0.14.0) (2026-06-11)


### ⚠ BREAKING CHANGES

* bump to 0.14.0 ([#1822](https://github.com/yschimke/compose-ai-tools/issues/1822))

### Features

* 2D semantics wireframe data product + unified spatial-semantics-tree foundation ([#1755](https://github.com/yschimke/compose-ai-tools/issues/1755)) ([6f32748](https://github.com/yschimke/compose-ai-tools/commit/6f327481d2f6d4dc5678d9af932158ef65fe29c4))
* bump to 0.14.0 ([#1822](https://github.com/yschimke/compose-ai-tools/issues/1822)) ([1baa880](https://github.com/yschimke/compose-ai-tools/commit/1baa880bf86edf4880f80f49fe014922020fb39c))
* **ci:** capture the 3D spatial webview from the real XR render ([#1826](https://github.com/yschimke/compose-ai-tools/issues/1826)) ([4eef208](https://github.com/yschimke/compose-ai-tools/commit/4eef20814b417ba46c0c976ef690b8cd8c25784d))
* **cli:** diff-semantics command — pixel-free semantics regression diff ([#1803](https://github.com/yschimke/compose-ai-tools/issues/1803)) ([bb2a9f8](https://github.com/yschimke/compose-ai-tools/commit/bb2a9f8c110a0dc4cc6e9754828e7d7ab89a4422))
* compose/spatial-semantics data product (Level-2 XR a11y capture) ([#1816](https://github.com/yschimke/compose-ai-tools/issues/1816)) ([23ea818](https://github.com/yschimke/compose-ai-tools/commit/23ea8187fbc9b10c2253e5de618692238cba462f))
* **daemon:** classify renderFailed into a typed kind + fix hint ([#1789](https://github.com/yschimke/compose-ai-tools/issues/1789)) ([#1809](https://github.com/yschimke/compose-ai-tools/issues/1809)) ([a8d35be](https://github.com/yschimke/compose-ai-tools/commit/a8d35bee81833c40fda518659bf23e6f718a62ea))
* **daemon:** resolve interactive input targets by semantic ref (desktop) ([#1793](https://github.com/yschimke/compose-ai-tools/issues/1793)) ([0b4b19c](https://github.com/yschimke/compose-ai-tools/commit/0b4b19c90c9f4be861b128a58d7b0e1d4282b141))
* **daemon:** sandbox-side semantic-target dispatch on Android ([#1784](https://github.com/yschimke/compose-ai-tools/issues/1784)) ([#1801](https://github.com/yschimke/compose-ai-tools/issues/1801)) ([fdf5fef](https://github.com/yschimke/compose-ai-tools/commit/fdf5fefa1614b9caf57a9d7bdd88906dbd00a538))
* **daemon:** semantic-target dispatch for record_preview script events (desktop) ([#1798](https://github.com/yschimke/compose-ai-tools/issues/1798)) ([7ef2e44](https://github.com/yschimke/compose-ai-tools/commit/7ef2e44f993cbaa39358aa4b27ff2bb17ee5f2cc))
* **lottie:** discover + render Android-module Lottie assets via the desktop path ([#1771](https://github.com/yschimke/compose-ai-tools/issues/1771)) ([80eea2f](https://github.com/yschimke/compose-ai-tools/commit/80eea2f917fa67a8b901ff700dd5220c39f903e2))
* **lottie:** interactive timeline — progress scrub + animation/lottie metadata product ([#1769](https://github.com/yschimke/compose-ai-tools/issues/1769)) ([152fcfd](https://github.com/yschimke/compose-ai-tools/commit/152fcfdfb145ab27b59069890a36c353911bad1d))
* **lottie:** live timeline scrub via held session (interactive/setLottie) ([#1781](https://github.com/yschimke/compose-ai-tools/issues/1781)) ([e297b09](https://github.com/yschimke/compose-ai-tools/commit/e297b09ceb83ce2ceaa1d3dd352bad8e10d66931))
* **lottie:** render Lottie animation previews on the Desktop backend ([#1761](https://github.com/yschimke/compose-ai-tools/issues/1761)) ([8ab25d6](https://github.com/yschimke/compose-ai-tools/commit/8ab25d690e6845154da2e9f965aeea3f774f1d61))
* **mcp:** crop render_preview to a single element by semantic ref ([#1819](https://github.com/yschimke/compose-ai-tools/issues/1819)) ([ba29080](https://github.com/yschimke/compose-ai-tools/commit/ba29080eb8f4604ccbf7b5bdbf1fa01afc7daf48))
* **mcp:** diff_semantics tool — pixel-free semantics regression signal ([#1795](https://github.com/yschimke/compose-ai-tools/issues/1795)) ([1c25dda](https://github.com/yschimke/compose-ai-tools/commit/1c25dda348afb46207092e27d32904b7a90e6eeb))
* **mcp:** emit a Compose UI test from a record_preview interaction ([#1786](https://github.com/yschimke/compose-ai-tools/issues/1786)) ([#1807](https://github.com/yschimke/compose-ai-tools/issues/1807)) ([5330637](https://github.com/yschimke/compose-ai-tools/commit/5330637a2fda1d7c05bd2713c95496fa90b29376))
* **mcp:** render_matrix across device/locale/uiMode/fontScale ([#1788](https://github.com/yschimke/compose-ai-tools/issues/1788)) ([#1814](https://github.com/yschimke/compose-ai-tools/issues/1814)) ([bd7a556](https://github.com/yschimke/compose-ai-tools/commit/bd7a556578fe2896ce5da3421f4dcd80fd23fb41))
* **mcp:** token-frugal render_preview observe modes ([#1787](https://github.com/yschimke/compose-ai-tools/issues/1787)) ([#1812](https://github.com/yschimke/compose-ai-tools/issues/1812)) ([6703836](https://github.com/yschimke/compose-ai-tools/commit/670383682a3468c172e05605b20cfff4fada7b81))
* **panel:** gate bundle chips to the focused preview's type ([#1783](https://github.com/yschimke/compose-ai-tools/issues/1783)) ([e6de776](https://github.com/yschimke/compose-ai-tools/commit/e6de776e78375b0de27ad4283310f4ae0f913eb4))
* render JetStream XR subspace previews in CI, auto-enabled from androidx.xr.compose ([#1766](https://github.com/yschimke/compose-ai-tools/issues/1766)) ([6a5f124](https://github.com/yschimke/compose-ai-tools/commit/6a5f124b42f5869832db59f821b286c0003556da))
* **semantics:** stable node refs, target resolver, and tree diff engine ([#1790](https://github.com/yschimke/compose-ai-tools/issues/1790)) ([98feb25](https://github.com/yschimke/compose-ai-tools/commit/98feb259d78117233f21cc3f2941f61a8d8ff90a))
* **vscode:** add Google Fonts browser with live customiser ([#1757](https://github.com/yschimke/compose-ai-tools/issues/1757)) ([50b1e83](https://github.com/yschimke/compose-ai-tools/commit/50b1e83c26f7098f99d714b6bfb4580e1453aaf6))
* **vscode:** feed real XR renders into the 3D spatial view ([#1821](https://github.com/yschimke/compose-ai-tools/issues/1821)) ([9e0ae1c](https://github.com/yschimke/compose-ai-tools/commit/9e0ae1c06e62584ef7154f7c5eaf522abcac0053))
* **vscode:** generate downloadable Google Fonts snippet with variations ([#1762](https://github.com/yschimke/compose-ai-tools/issues/1762)) ([d303156](https://github.com/yschimke/compose-ai-tools/commit/d303156b66bf9fc86c7843d7262ab8bbf8622d3f))
* **vscode:** Lottie timeline scrubber slider in the preview panel ([#1778](https://github.com/yschimke/compose-ai-tools/issues/1778)) ([006dd98](https://github.com/yschimke/compose-ai-tools/commit/006dd98f357857e5920c8a7d3891cd4d9501c170))
* **vscode:** overlay per-panel wireframes in the spatial view ([#1818](https://github.com/yschimke/compose-ai-tools/issues/1818)) ([1779f7d](https://github.com/yschimke/compose-ai-tools/commit/1779f7d3e6fa9fb9af323fe729f991e927e47643))
* **vscode:** render wireframe-overlay panel faces from SpatialSemanticsTree ([#1763](https://github.com/yschimke/compose-ai-tools/issues/1763)) ([7d26db3](https://github.com/yschimke/compose-ai-tools/commit/7d26db339ac163781e47265d013a95e982377ee7))
* **vscode:** track the focused preview in the 3D spatial view ([#1825](https://github.com/yschimke/compose-ai-tools/issues/1825)) ([c718929](https://github.com/yschimke/compose-ai-tools/commit/c718929443fdc8a33ef9cbc95434c3a3e3c092b6))
* **xr:** daemon JSON-RPC surface for the XR render service ([#1792](https://github.com/yschimke/compose-ai-tools/issues/1792)) ([e10329c](https://github.com/yschimke/compose-ai-tools/commit/e10329cbdd0f4205898317cafc1775179ad29912))
* **xr:** gate XR frames through FrameStreamRegistry (visibility/fps/dedup) ([#1800](https://github.com/yschimke/compose-ai-tools/issues/1800)) ([c6b3e0d](https://github.com/yschimke/compose-ai-tools/commit/c6b3e0d297c26369d9ec7e978a6f118a114f43ab))
* **xr:** JVM client for the native XR render server (daemon-fronting groundwork) ([#1780](https://github.com/yschimke/compose-ai-tools/issues/1780)) ([026348d](https://github.com/yschimke/compose-ai-tools/commit/026348d48aa21768b27468e56d2ba8a4588491e4))
* **xr:** keep xr/structure in step with updatePanels deltas ([#1808](https://github.com/yschimke/compose-ai-tools/issues/1808)) ([e85260d](https://github.com/yschimke/compose-ai-tools/commit/e85260d39f71293667c9de8f33d50d0d27127036))
* **xr:** multi-session support in the native render server ([#1802](https://github.com/yschimke/compose-ai-tools/issues/1802)) ([7bb8be4](https://github.com/yschimke/compose-ai-tools/commit/7bb8be4a758f1c4f5fd8ebba744fce975f4ed766))
* **xr:** multiplex XR sessions over one shared process (JVM side) ([#1805](https://github.com/yschimke/compose-ai-tools/issues/1805)) ([b51aefc](https://github.com/yschimke/compose-ai-tools/commit/b51aefcd1fce46fc97da3938edbfdf9533960cbb))
* **xr:** re-spawn the shared XR process after it dies ([#1810](https://github.com/yschimke/compose-ai-tools/issues/1810)) ([51db6f1](https://github.com/yschimke/compose-ai-tools/commit/51db6f1133f7ac986e9d5526c96cfadce8700891))
* **xr:** single-source SpatialScene codegen + a per-frame Filament render server ([#1779](https://github.com/yschimke/compose-ai-tools/issues/1779)) ([12cc6cc](https://github.com/yschimke/compose-ai-tools/commit/12cc6cc6320baeb71fdcc0e80993b93237f1c5c9))
* **xr:** supervise + resolve the native XR render server from the JVM ([#1782](https://github.com/yschimke/compose-ai-tools/issues/1782)) ([a51156c](https://github.com/yschimke/compose-ai-tools/commit/a51156cf8bb97a5cfc6ea7376112c2ed34e35f78))
* **xr:** wire the native XR render server into the desktop daemon ([#1797](https://github.com/yschimke/compose-ai-tools/issues/1797)) ([a992976](https://github.com/yschimke/compose-ai-tools/commit/a992976cba77687a03dc686c76bd7c3dbcc2fd41))
* **xr:** XR session manager + fakeable render-server handle (daemon-fronting core) ([#1791](https://github.com/yschimke/compose-ai-tools/issues/1791)) ([4894855](https://github.com/yschimke/compose-ai-tools/commit/4894855ac1a74a52f2d908bbc15658e69cabf1e4))
* **xr:** xr/structure data product (held panel tree + poses) ([#1806](https://github.com/yschimke/compose-ai-tools/issues/1806)) ([57bb87d](https://github.com/yschimke/compose-ai-tools/commit/57bb87df179e6fbde610e611c948a5b6298d5014))


### Bug Fixes

* **deps:** update gradle minor/patch ([#1827](https://github.com/yschimke/compose-ai-tools/issues/1827)) ([b9a143c](https://github.com/yschimke/compose-ai-tools/commit/b9a143c557f298e90370295c82ffbf7861deecb5))
* **gradle-plugin:** make desktop classpath guard config-cache serializable ([#1799](https://github.com/yschimke/compose-ai-tools/issues/1799)) ([3e28510](https://github.com/yschimke/compose-ai-tools/commit/3e28510852125e65d7aa305a46799f68fc6742fa))
* **integration:** drop duplicate java_version key on the jetstream-xr cell ([#1764](https://github.com/yschimke/compose-ai-tools/issues/1764)) ([5ea0f1f](https://github.com/yschimke/compose-ai-tools/commit/5ea0f1f09b5c5e0ddc590cac601d91277fecb1d6))
* **mcp:** emit the real composable name in record_preview generated tests ([#1813](https://github.com/yschimke/compose-ai-tools/issues/1813)) ([4ebdb21](https://github.com/yschimke/compose-ai-tools/commit/4ebdb214db9e31c501d8ba1f59d31d82d9625e3b))
* publish :renderer-xr so external consumers can resolve the XR render path ([#1768](https://github.com/yschimke/compose-ai-tools/issues/1768)) ([cf0201e](https://github.com/yschimke/compose-ai-tools/commit/cf0201e6c5251ef34d6d222331badbb37e1e1985))
* **vscode-preview:** wait for webfonts before snapshotting ([#1824](https://github.com/yschimke/compose-ai-tools/issues/1824)) ([8e9f547](https://github.com/yschimke/compose-ai-tools/commit/8e9f547c932d601b07ac03b8ec87d7445d1ce80f))
* **xr:** add renderer-xr-client to the bundle-render e2e publish set ([#1794](https://github.com/yschimke/compose-ai-tools/issues/1794)) ([1f60175](https://github.com/yschimke/compose-ai-tools/commit/1f60175bd21d7d545676bcd7549160126f16d66f))

## [0.13.4](https://github.com/yschimke/compose-ai-tools/compare/v0.13.3...v0.13.4) (2026-06-04)


### Features

* **doctor:** flag transitive libraries whose minSdk exceeds the module ([#1750](https://github.com/yschimke/compose-ai-tools/issues/1750)) ([3c51b72](https://github.com/yschimke/compose-ai-tools/commit/3c51b72637f6d18499c6891080685289910acf4d))
* **spatial-viewer:** render the gradient backdrop in the WebGL viewer ([#1749](https://github.com/yschimke/compose-ai-tools/issues/1749)) ([bd128a1](https://github.com/yschimke/compose-ai-tools/commit/bd128a1e0bf5422851ebe961dd44541728466a63))
* **xr-composite:** rounded panels, soft shadow, edge rim + tighter framing ([#1745](https://github.com/yschimke/compose-ai-tools/issues/1745)) ([c088506](https://github.com/yschimke/compose-ai-tools/commit/c08850633c7bae17218b55b7dbeed456c5d83303))
* **xr-spatial:** reference-grid repro + pose-modifier previews & test ([#1751](https://github.com/yschimke/compose-ai-tools/issues/1751)) ([b78d804](https://github.com/yschimke/compose-ai-tools/commit/b78d8042e7bfad9d0c0fec161641cea06dbd3788))
* **xr:** bake rotateToLookAtUser billboarding offline via fake perception runtime ([#1752](https://github.com/yschimke/compose-ai-tools/issues/1752)) ([1991842](https://github.com/yschimke/compose-ai-tools/commit/1991842bf41dd3b9ddc2a573a531dd0241e8357d))


### Bug Fixes

* **cli:** don't fail --missing-renders on non-PNG preview kinds; list offenders ([#1748](https://github.com/yschimke/compose-ai-tools/issues/1748)) ([ad879ef](https://github.com/yschimke/compose-ai-tools/commit/ad879ef1c698920ef44b650a44a6161d265af724))
* **samples:** pin android-alpha activity-compose &gt;= 1.11 for navigationevent ([#1744](https://github.com/yschimke/compose-ai-tools/issues/1744)) ([1937dbe](https://github.com/yschimke/compose-ai-tools/commit/1937dbe52518358eb0763282b860dec3391cf97d))
* **xr:** seed rotateToLookAtUser head pose in the render task + guard NaN poses ([#1753](https://github.com/yschimke/compose-ai-tools/issues/1753)) ([eac2a37](https://github.com/yschimke/compose-ai-tools/commit/eac2a37c0c613fcacccf12b9f9758010e49728f9))

## [0.13.3](https://github.com/yschimke/compose-ai-tools/compare/v0.13.2...v0.13.3) (2026-06-04)


### Features

* **samples:** showcase spatial Compose previews + gradient composite backdrop ([#1741](https://github.com/yschimke/compose-ai-tools/issues/1741)) ([ed4b7fd](https://github.com/yschimke/compose-ai-tools/commit/ed4b7fd4781b2945b5189ea708e4e0529a5f78e6))


### Bug Fixes

* **daemon:** render private @Preview composables via setAccessible ([#1739](https://github.com/yschimke/compose-ai-tools/issues/1739)) ([bcd255a](https://github.com/yschimke/compose-ai-tools/commit/bcd255a414c836de646d8f20fb040114eb46513a))

## [0.13.2](https://github.com/yschimke/compose-ai-tools/compare/v0.13.1...v0.13.2) (2026-06-03)


### Features

* **cli:** auto-provision the xr-composite binary from releases ([#1732](https://github.com/yschimke/compose-ai-tools/issues/1732)) ([99aa4d0](https://github.com/yschimke/compose-ai-tools/commit/99aa4d0e4b8b4960e21aa8df2cc46f9a3077b3dc))
* **plugin:** show XR subspace composites in the preview manifest ([#1730](https://github.com/yschimke/compose-ai-tools/issues/1730)) ([2acccb8](https://github.com/yschimke/compose-ai-tools/commit/2acccb8169e586e5680d9744fe70782aaf9c59bd))
* **xr-composite:** native Filament tool to bake spatial scenes to a composite PNG ([#1725](https://github.com/yschimke/compose-ai-tools/issues/1725)) ([abe831f](https://github.com/yschimke/compose-ai-tools/commit/abe831f943519925e2ed6ace3930d3b93a3c7e2b))


### Bug Fixes

* **cli:** re-provision partial xr-composite caches instead of trusting them ([#1733](https://github.com/yschimke/compose-ai-tools/issues/1733)) ([278e620](https://github.com/yschimke/compose-ai-tools/commit/278e620b5b6f217f99c3c8b94cf385d5a768cb7d))
* **xr-composite:** statically link libc++ so the Linux binary is self-contained ([#1737](https://github.com/yschimke/compose-ai-tools/issues/1737)) ([23d2fc2](https://github.com/yschimke/compose-ai-tools/commit/23d2fc295226f28fb3d458fe82262a7ca79439ed))


### Performance Improvements

* **daemon:** keep the manifest snapshot across identity saves ([#1724](https://github.com/yschimke/compose-ai-tools/issues/1724)) ([75b62e1](https://github.com/yschimke/compose-ai-tools/commit/75b62e1d6494c73cfee9dcc1807a21fd6be311af))

## [0.13.1](https://github.com/yschimke/compose-ai-tools/compare/v0.13.0...v0.13.1) (2026-06-03)


### Features

* **plugin:** composePreviewRenderXr — render @XrSubspacePreview to scene.json ([#1720](https://github.com/yschimke/compose-ai-tools/issues/1720)) ([902dd88](https://github.com/yschimke/compose-ai-tools/commit/902dd883bab61f3c4f59c4334a7bcb9958822af6))
* **renderer-xr:** capture real per-panel textures for XR previews ([#1722](https://github.com/yschimke/compose-ai-tools/issues/1722)) ([b93bcfd](https://github.com/yschimke/compose-ai-tools/commit/b93bcfd699a5527f912173fa9a61066a3412da35))


### Bug Fixes

* **daemon:** re-render on save when the manifest cache was invalidated ([#1723](https://github.com/yschimke/compose-ai-tools/issues/1723)) ([f390bc5](https://github.com/yschimke/compose-ai-tools/commit/f390bc5061eaff41ef8bafb94d849a6c19c77f86))

## [0.13.0](https://github.com/yschimke/compose-ai-tools/compare/v0.12.5...v0.13.0) (2026-06-03)


### ⚠ BREAKING CHANGES

* adopt Okio + Dispatchers.IO for file IO across the codebase ([#1699](https://github.com/yschimke/compose-ai-tools/issues/1699))

### Features

* add progress bar feedback for daemon save path ([#1712](https://github.com/yschimke/compose-ai-tools/issues/1712)) ([a743874](https://github.com/yschimke/compose-ai-tools/commit/a743874179e01663fa5da0ca093c91f4785f8ef9))
* add Shift+click multi-stream mode for grid card previews ([#1711](https://github.com/yschimke/compose-ai-tools/issues/1711)) ([251aa7a](https://github.com/yschimke/compose-ai-tools/commit/251aa7a92bc475bb59075927b85b4f0f2230c9c1))
* adopt Okio + Dispatchers.IO for file IO across the codebase ([#1699](https://github.com/yschimke/compose-ai-tools/issues/1699)) ([2256a15](https://github.com/yschimke/compose-ai-tools/commit/2256a157f240c8b795442d4b3fff59a74af6a761))
* **bundle:** carry Android resources for protolayout tile replay (schema v6) ([#1692](https://github.com/yschimke/compose-ai-tools/issues/1692)) ([e0f747d](https://github.com/yschimke/compose-ai-tools/commit/e0f747dec51706a510a82dfc8b63774937367d11))
* **plugin:** discover @XrSubspacePreview as PreviewKind.XR_SUBSPACE ([#1707](https://github.com/yschimke/compose-ai-tools/issues/1707)) ([038a7ae](https://github.com/yschimke/compose-ai-tools/commit/038a7aee3ef72b4e026f60e3224b2a13d900ad9a))
* **renderer-xr:** auto-enumerate tagged subspace panels (recordAll) ([#1706](https://github.com/yschimke/compose-ai-tools/issues/1706)) ([bd21aa9](https://github.com/yschimke/compose-ai-tools/commit/bd21aa992a43bc5226c83c5effa3542fcc3368db))
* **renderer-xr:** manifest-driven XR render entry (XrSubspaceRenderTest) ([#1716](https://github.com/yschimke/compose-ai-tools/issues/1716)) ([cdec78b](https://github.com/yschimke/compose-ai-tools/commit/cdec78bf39e763e3bf523d4ba43ab5b795db7a40))
* **renderer-xr:** offline SpatialScene producer (poses + textures + scene.json) ([#1703](https://github.com/yschimke/compose-ai-tools/issues/1703)) ([86eac21](https://github.com/yschimke/compose-ai-tools/commit/86eac2120ddbd06ed296ec0b230cd6ee3375adb4))
* **renderer-xr:** render an @XrSubspacePreview to scene.json ([#1710](https://github.com/yschimke/compose-ai-tools/issues/1710)) ([5593aca](https://github.com/yschimke/compose-ai-tools/commit/5593aca322e8cbb9cfb19a0c44a46d44c35a7e77))
* **samples:** add XR spatial preview sample (androidx.xr.compose) ([#1690](https://github.com/yschimke/compose-ai-tools/issues/1690)) ([c929fe2](https://github.com/yschimke/compose-ai-tools/commit/c929fe20b1bf74ee98479c4636b7637837bb4c33))
* **vscode:** 3D spatial-layout viewer with 2D⇄3D panel toggle ([#1704](https://github.com/yschimke/compose-ai-tools/issues/1704)) ([6ddeabf](https://github.com/yschimke/compose-ai-tools/commit/6ddeabf0b3534394aa00631a8218123a929f0810))
* **vscode:** define SpatialScene contract for the 3D spatial-layout viewer ([#1697](https://github.com/yschimke/compose-ai-tools/issues/1697)) ([759e1fe](https://github.com/yschimke/compose-ai-tools/commit/759e1fe1b92c379d0cdc88b8cfcd070b2c159283))


### Bug Fixes

* **bundle:** walk unit-test config as a file tree so protolayout tile replay carries its resources ([#1694](https://github.com/yschimke/compose-ai-tools/issues/1694)) ([60533ea](https://github.com/yschimke/compose-ai-tools/commit/60533ea18ce153af6913e7e4ce595be6e3d34fd4))
* **daemon:** use the stub Application on the daemon render path ([#1718](https://github.com/yschimke/compose-ai-tools/issues/1718)) ([35c38d1](https://github.com/yschimke/compose-ai-tools/commit/35c38d1ce2798237a575b602b0da427aa816379b))
* **plugin:** reject parameterized @XrSubspacePreview at discovery ([#1714](https://github.com/yschimke/compose-ai-tools/issues/1714)) ([8a375d7](https://github.com/yschimke/compose-ai-tools/commit/8a375d7280ff884df07ac8e382195df9b75403ad))
* render Android bundle-daemon classic previews end-to-end ([#1685](https://github.com/yschimke/compose-ai-tools/issues/1685) wiring + [#1687](https://github.com/yschimke/compose-ai-tools/issues/1687)) ([#1689](https://github.com/yschimke/compose-ai-tools/issues/1689)) ([62a6b30](https://github.com/yschimke/compose-ai-tools/commit/62a6b30b3bd36344ccf06d650b6c872116ddcf35))
* stamp preview card id synchronously for layout sizing ([#1715](https://github.com/yschimke/compose-ai-tools/issues/1715)) ([34a6b53](https://github.com/yschimke/compose-ai-tools/commit/34a6b537f99bcddb68fed049a49fdbed92dfdb02))
* **vscode:** collapse duplicate live-mode stop button in focus toolbar ([#1709](https://github.com/yschimke/compose-ai-tools/issues/1709)) ([1e6b627](https://github.com/yschimke/compose-ai-tools/commit/1e6b6271464848dc761340d833d6eed567616b51))
* **vscode:** don't re-enter focus mode on IDE restart; leave it on editor switch ([#1705](https://github.com/yschimke/compose-ai-tools/issues/1705)) ([c5b0611](https://github.com/yschimke/compose-ai-tools/commit/c5b06110d860674b017220a438165064a1861e16))
* **vscode:** reject unsupported SpatialScene versions in isSpatialScene ([#1700](https://github.com/yschimke/compose-ai-tools/issues/1700)) ([22991c6](https://github.com/yschimke/compose-ai-tools/commit/22991c6e501b7ef658c278f4eb52f5d6ea1f90d1))

## [0.12.5](https://github.com/yschimke/compose-ai-tools/compare/v0.12.4...v0.12.5) (2026-06-02)


### Features

* **vscode:** open Android preview bundles in the bundle viewer ([#1679](https://github.com/yschimke/compose-ai-tools/issues/1679)) ([9c33c0b](https://github.com/yschimke/compose-ai-tools/commit/9c33c0bad7597f31d63a5db9f1b5e5750ef94842))


### Bug Fixes

* **cli:** ship the Android daemon runtime as a separate on-demand archive ([#1685](https://github.com/yschimke/compose-ai-tools/issues/1685)) ([f3d7d15](https://github.com/yschimke/compose-ai-tools/commit/f3d7d151d1ae5927cb15586110aacda01e472fef))
* **daemon:** Android bundle-daemon E2E render-path bug ([#1687](https://github.com/yschimke/compose-ai-tools/issues/1687)) ([#1688](https://github.com/yschimke/compose-ai-tools/issues/1688)) ([e14af60](https://github.com/yschimke/compose-ai-tools/commit/e14af60aaaf3a57d54d8851a0da834443cc87ae3))
* **plugin:** tolerate unselectable runtime deps when probing aar/jar packaging ([#1686](https://github.com/yschimke/compose-ai-tools/issues/1686)) ([32ca9dc](https://github.com/yschimke/compose-ai-tools/commit/32ca9dc81821be1e3687b2e861434eb8299f9ea7))

## [0.12.4](https://github.com/yschimke/compose-ai-tools/compare/v0.12.3...v0.12.4) (2026-06-02)


### Bug Fixes

* **cli:** make stageDaemonAndroidLibs build script compile (java.io.File shadowing) ([#1680](https://github.com/yschimke/compose-ai-tools/issues/1680)) ([5d2383b](https://github.com/yschimke/compose-ai-tools/commit/5d2383b60292f0ae42ee2f33d50cf74f8282f3fe))

## [0.12.3](https://github.com/yschimke/compose-ai-tools/compare/v0.12.2...v0.12.3) (2026-06-02)


### Features

* **cli:** ship lib-daemon-android + e2e for Android bundle-daemon IR render ([#1677](https://github.com/yschimke/compose-ai-tools/issues/1677)) ([dc3c2d2](https://github.com/yschimke/compose-ai-tools/commit/dc3c2d2dcc484bc12543485547bb1dc648607b79))


### Bug Fixes

* **release:** disable Isolated Projects for the Windows MSI viewer build ([#1676](https://github.com/yschimke/compose-ai-tools/issues/1676)) ([8b025e3](https://github.com/yschimke/compose-ai-tools/commit/8b025e3f118906ba7a76d53bd78f25518c6cde42))

## [0.12.2](https://github.com/yschimke/compose-ai-tools/compare/v0.12.1...v0.12.2) (2026-06-02)


### Features

* **bundle-viewer:** native installers (.deb/.dmg/.msi) for non-Java recipients ([#1655](https://github.com/yschimke/compose-ai-tools/issues/1655)) ([d30bcd0](https://github.com/yschimke/compose-ai-tools/commit/d30bcd0dced68223dc5563eb7e10dae4a5d3a8e9))
* **bundle-viewer:** network coordinate resolution at viewer parity ([#1644](https://github.com/yschimke/compose-ai-tools/issues/1644)) ([de20406](https://github.com/yschimke/compose-ai-tools/commit/de2040663842c7d30cc8835a99b667695840a56f))
* **bundle-viewer:** ship the viewer as a runnable Compose uber jar ([#1650](https://github.com/yschimke/compose-ai-tools/issues/1650)) ([ca20581](https://github.com/yschimke/compose-ai-tools/commit/ca20581407b171ead60694cbf0c339ef19ba28ea))
* **bundle:** Android re-render player foundation (Phase 1) ([#1651](https://github.com/yschimke/compose-ai-tools/issues/1651)) ([e558f22](https://github.com/yschimke/compose-ai-tools/commit/e558f22119c4fff41fd75de20261b5af417ff78b))
* **bundle:** bake every preview into the bundle + TUI ASCII dump ([#1627](https://github.com/yschimke/compose-ai-tools/issues/1627)) ([4accaac](https://github.com/yschimke/compose-ai-tools/commit/4accaaccb264a73af60d8b31302da8ae193f0668))
* **bundle:** branch bundle daemon on backend (Android Robolectric daemon) ([#1656](https://github.com/yschimke/compose-ai-tools/issues/1656)) ([9ee989d](https://github.com/yschimke/compose-ai-tools/commit/9ee989dc3e697ac0da3cc348824425ac159dca73))
* **bundle:** carry IR-preview deps + pass ir/ to the daemon (Piece B foundation) ([#1665](https://github.com/yschimke/compose-ai-tools/issues/1665)) ([e63fc64](https://github.com/yschimke/compose-ai-tools/commit/e63fc6456094a29f94edf854cd7eaeaf0d7f162b))
* **bundle:** emit protolayout IR sidecar at render time (Piece A, tiles) ([#1662](https://github.com/yschimke/compose-ai-tools/issues/1662)) ([9c3bd82](https://github.com/yschimke/compose-ai-tools/commit/9c3bd82403192f1ab48972909df7a59afe94522b))
* **bundle:** emit Remote Compose IR sidecar at render time (Piece A) ([#1659](https://github.com/yschimke/compose-ai-tools/issues/1659)) ([809a7b3](https://github.com/yschimke/compose-ai-tools/commit/809a7b30e2a94194a1e291274b2f152dd40a5a67))
* **bundle:** open bundles from a URL, not just a local path ([#1636](https://github.com/yschimke/compose-ai-tools/issues/1636)) ([bb9488b](https://github.com/yschimke/compose-ai-tools/commit/bb9488b6795f560dd6c8861fcfb8c1f5f7bb9b32))
* **bundle:** register composePreviewBundle on the Android path ([#1645](https://github.com/yschimke/compose-ai-tools/issues/1645)) ([2fe0837](https://github.com/yschimke/compose-ai-tools/commit/2fe08373e5df30ff2cb0ece10df34f39265fc8b6))
* **bundle:** replay protolayout IR in the Android daemon (Piece B, tiles) ([#1666](https://github.com/yschimke/compose-ai-tools/issues/1666)) ([9042237](https://github.com/yschimke/compose-ai-tools/commit/90422379effe81122a130b8b9746c447e9b614ff))
* **bundle:** replay Remote Compose IR in the Android daemon (Piece B, RC) ([#1672](https://github.com/yschimke/compose-ai-tools/issues/1672)) ([01306ac](https://github.com/yschimke/compose-ai-tools/commit/01306acbf5c79803dde2399277480a86e198c69d))
* **bundle:** replay remote-compose & protolayout previews from a captured IR (schema v5) ([#1654](https://github.com/yschimke/compose-ai-tools/issues/1654)) ([1ec9382](https://github.com/yschimke/compose-ai-tools/commit/1ec93821275ac3627dbaed171ddd443ded2b2fbc))
* **bundle:** resolve maven coordinates in the daemon + desktop viewer ([#1639](https://github.com/yschimke/compose-ai-tools/issues/1639)) ([a954294](https://github.com/yschimke/compose-ai-tools/commit/a95429441e8ca27aa8d777f1506214409208c25f))
* **bundle:** schema v3 — Embedded classpath kind + producer/resolution fields ([#1633](https://github.com/yschimke/compose-ai-tools/issues/1633)) ([8c7dbcd](https://github.com/yschimke/compose-ai-tools/commit/8c7dbcd4a1f4b9e0d72ab6a85285cf069d76af85))
* **bundle:** schema v4 — content-hashed detached dependencies ([#1634](https://github.com/yschimke/compose-ai-tools/issues/1634)) ([7eb6d95](https://github.com/yschimke/compose-ai-tools/commit/7eb6d9540992b2584f6b096cd2c2f2d4e57e5f60))
* **cli:** add opt-in --bundle flag to render ([#1641](https://github.com/yschimke/compose-ai-tools/issues/1641)) ([b825f3f](https://github.com/yschimke/compose-ai-tools/commit/b825f3fe7605d5379b9c2e3982fc10aa9bcfc17f))
* **cli:** resolve detached maven coordinates from local repos (Tier 3) ([#1635](https://github.com/yschimke/compose-ai-tools/issues/1635)) ([3b69feb](https://github.com/yschimke/compose-ai-tools/commit/3b69feb74a982292574df700f69aff7903d5200c))
* **cli:** resolver downloads missing coordinates from remote repos ([#1640](https://github.com/yschimke/compose-ai-tools/issues/1640)) ([74f272e](https://github.com/yschimke/compose-ai-tools/commit/74f272e7cfa15e70ad2d259cc334c5e2b56c998d))
* **daemon:** clarify in-process compile (BTA) startup logging ([#1664](https://github.com/yschimke/compose-ai-tools/issues/1664)) ([0e4be98](https://github.com/yschimke/compose-ai-tools/commit/0e4be9824aa62b406362e475c5f056bea159c198))
* **tui-cli:** consume Mosaic fork 0.18.0-1 release and build TUI by default ([#1643](https://github.com/yschimke/compose-ai-tools/issues/1643)) ([038e873](https://github.com/yschimke/compose-ai-tools/commit/038e873b30f9d253bf38f48d7c5a58aa2de044d2))
* **tui-cli:** open a bundle PNG straight into a live image-only view ([#1622](https://github.com/yschimke/compose-ai-tools/issues/1622)) ([6871ab7](https://github.com/yschimke/compose-ai-tools/commit/6871ab729f2a7abb522cf1e2b3338b315d00706f))
* **tui-cli:** view a bundle with no project context ([#1628](https://github.com/yschimke/compose-ai-tools/issues/1628)) ([82a4325](https://github.com/yschimke/compose-ai-tools/commit/82a43253e30dfcc74d095e12d7b903675f73aaf6))
* **vscode:** declutter focus-mode preview toolbar ([#1668](https://github.com/yschimke/compose-ai-tools/issues/1668)) ([408677c](https://github.com/yschimke/compose-ai-tools/commit/408677c04ca2676c8022ec49b36bd6a6ece6e8d5))
* **vscode:** disable live mode for non-interactive preview kinds ([#1670](https://github.com/yschimke/compose-ai-tools/issues/1670)) ([707e3ef](https://github.com/yschimke/compose-ai-tools/commit/707e3ef12e761ccf158caffaeb588a1dbd233e22))
* **xr-glimmer:** calibrate previews to Studio's Glimmer angular + contrast model ([#1671](https://github.com/yschimke/compose-ai-tools/issues/1671)) ([b4a9267](https://github.com/yschimke/compose-ai-tools/commit/b4a9267557a1c7aff0e382ee1a6a35efb6be7ede))


### Bug Fixes

* **a11y-report:** tolerate boundsInScreen jitter in PR-comment diff ([#1653](https://github.com/yschimke/compose-ai-tools/issues/1653)) ([84351bb](https://github.com/yschimke/compose-ai-tools/commit/84351bb4da8c1c2be0e0fc8c38b110e16fc45cd9))
* **bundle:** carry + resolve the tile renderer runtime for protolayout IR replay ([#1669](https://github.com/yschimke/compose-ai-tools/issues/1669)) ([54682d5](https://github.com/yschimke/compose-ai-tools/commit/54682d5f8dfe1b6dd24b81c834ffc345dbf4b4ed))
* **bundle:** carry IR replay libs onto the daemon launch -cp ([#1675](https://github.com/yschimke/compose-ai-tools/issues/1675)) ([57b184d](https://github.com/yschimke/compose-ai-tools/commit/57b184d9f12a4c38e5a30ee61d0eb42a94373ae2))
* **bundle:** skip IR-backed previews in renderAndroid (parity with renderDesktop) ([#1657](https://github.com/yschimke/compose-ai-tools/issues/1657)) ([36ce462](https://github.com/yschimke/compose-ai-tools/commit/36ce462fae27ec6ead4533f6e4802d3564a2c8d1))
* **daemon:** expand classpath [@argfile](https://github.com/argfile) before user JVM args ([#1623](https://github.com/yschimke/compose-ai-tools/issues/1623)) ([e249bf6](https://github.com/yschimke/compose-ai-tools/commit/e249bf61f1efbd2137220fef8f1731f1fc1d7774))
* **daemon:** render non-composable previews in live mode instead of blanking ([#1667](https://github.com/yschimke/compose-ai-tools/issues/1667)) ([8bb9526](https://github.com/yschimke/compose-ai-tools/commit/8bb95262996de570c065e6f24b4e9f10282d95a5))
* **daemon:** respawn on launch-descriptor change after first warm ([#1630](https://github.com/yschimke/compose-ai-tools/issues/1630)) ([cf3190e](https://github.com/yschimke/compose-ai-tools/commit/cf3190e24ae885e9d7932407f68123e64d9e76ef))
* **daemon:** strip classpath/argfile-control options from jvmArgs ([#1625](https://github.com/yschimke/compose-ai-tools/issues/1625)) ([9c0b564](https://github.com/yschimke/compose-ai-tools/commit/9c0b56428bebd2b03205a6b8904c3ebaa4a36c51))
* **daemon:** tolerate missing previews.json on first warm ([#1629](https://github.com/yschimke/compose-ai-tools/issues/1629)) ([6133c5e](https://github.com/yschimke/compose-ai-tools/commit/6133c5e16a7ab81e38e82451f8dbda4180507a77))
* **deps:** update gradle minor/patch ([#1649](https://github.com/yschimke/compose-ai-tools/issues/1649)) ([cea9ad2](https://github.com/yschimke/compose-ai-tools/commit/cea9ad2fc6587527dcb114bac222156d405b3c33))
* **gradle-plugin:** clamp Robolectric SDK to 35 when render JVM is JDK &lt; 21 ([#1646](https://github.com/yschimke/compose-ai-tools/issues/1646)) ([1c3f83f](https://github.com/yschimke/compose-ai-tools/commit/1c3f83f36b0e819e3c0ce6854f89a1f6d11739cc))
* **vscode:** signal daemon readiness in preview-harness so chip fixtures render ([#1673](https://github.com/yschimke/compose-ai-tools/issues/1673)) ([3dc1947](https://github.com/yschimke/compose-ai-tools/commit/3dc19479d894d8ab22b561ef8382f796935ba311))

## [0.12.1](https://github.com/yschimke/compose-ai-tools/compare/v0.12.0...v0.12.1) (2026-05-30)


### Features

* **plugin:** make ValidatePreviewToolingPresent opt-in ([#1620](https://github.com/yschimke/compose-ai-tools/issues/1620)) ([8ffeb1e](https://github.com/yschimke/compose-ai-tools/commit/8ffeb1e465e80f2441a6440636ee087d0bc7d724))
* **tui-cli:** interactive Mosaic-based preview browser ([#1518](https://github.com/yschimke/compose-ai-tools/issues/1518)) ([cc09f9e](https://github.com/yschimke/compose-ai-tools/commit/cc09f9eb1511c4f0e67f3e03697b16f1f1923c71))


### Bug Fixes

* **daemon:** pass classpath via [@argfile](https://github.com/argfile) to avoid spawn E2BIG ([#1621](https://github.com/yschimke/compose-ai-tools/issues/1621)) ([20333b4](https://github.com/yschimke/compose-ai-tools/commit/20333b428071b0416e956f6616b325e51b3fd8bc))
* discover preview modules without realizing the whole task graph ([#1617](https://github.com/yschimke/compose-ai-tools/issues/1617)) ([a72b0d9](https://github.com/yschimke/compose-ai-tools/commit/a72b0d9592659bf4de0d63b6bb66cffa1b999d7b))

## [0.12.0](https://github.com/yschimke/compose-ai-tools/compare/v0.11.16...v0.12.0) (2026-05-29)


### ⚠ BREAKING CHANGES

* **renderer-android:** default LocalInspectionMode to true for static previews ([#1614](https://github.com/yschimke/compose-ai-tools/issues/1614))

### Features

* **daemon-bench:** drive stage-1/stage-2 compile legs + CI smoke ([#1586](https://github.com/yschimke/compose-ai-tools/issues/1586)) ([#1615](https://github.com/yschimke/compose-ai-tools/issues/1615)) ([a7a077c](https://github.com/yschimke/compose-ai-tools/commit/a7a077c62d2ecdef10b1a6ce73ce90d69c5bac0a))
* **daemon:** wire desktop scroll scenario runner (render/scroll/long + gif) ([#1609](https://github.com/yschimke/compose-ai-tools/issues/1609)) ([9eed691](https://github.com/yschimke/compose-ai-tools/commit/9eed6919bdc77708620d5d16eb42012330ece0b3))
* **mcp:** accept and validate override-extension fields in render_preview ([#1611](https://github.com/yschimke/compose-ai-tools/issues/1611)) ([6728921](https://github.com/yschimke/compose-ai-tools/commit/67289211c0d564d3c2e213b1ee8a3d0b7d760f79))
* **recomposition:** v2 schema with per-scope invalidation reason ([#1612](https://github.com/yschimke/compose-ai-tools/issues/1612)) ([4f30a64](https://github.com/yschimke/compose-ai-tools/commit/4f30a64a67f9420ce2cdb9c479f222417d1abab9))
* **renderer-android:** default LocalInspectionMode to true for static previews ([#1614](https://github.com/yschimke/compose-ai-tools/issues/1614)) ([154ecef](https://github.com/yschimke/compose-ai-tools/commit/154ecefe5de14466c517802a0c2ae08cecb064a6))


### Bug Fixes

* **a11y:** preserve baseline findings on ATF-unavailable runs ([#1608](https://github.com/yschimke/compose-ai-tools/issues/1608)) ([ff17f6b](https://github.com/yschimke/compose-ai-tools/commit/ff17f6b0eab0f2e7752254d42f3e2b1768834cf7))
* **cli,gradle-plugin:** tighten --variant matching and propagate to doctor ([#1599](https://github.com/yschimke/compose-ai-tools/issues/1599)) ([2d503ba](https://github.com/yschimke/compose-ai-tools/commit/2d503ba923c276e21d84566cb2c87afbb400abd1))
* **daemon:** truthful supportedOverrides + drop stale Android-only docstrings ([#1603](https://github.com/yschimke/compose-ai-tools/issues/1603)) ([027f611](https://github.com/yschimke/compose-ai-tools/commit/027f61108010ef2fc8bb7207251ef7eadd411f8e))
* **notifications:** render @NotificationPreview at 400dp wide, not a 320 square ([#1592](https://github.com/yschimke/compose-ai-tools/issues/1592)) ([fd9c7ed](https://github.com/yschimke/compose-ai-tools/commit/fd9c7ed7d996831d408ae3ae6688fbdd8e0be5b2))
* **notifications:** treat @PreviewParameter fan-out variants as declared ([#1597](https://github.com/yschimke/compose-ai-tools/issues/1597)) ([9e3b9f8](https://github.com/yschimke/compose-ai-tools/commit/9e3b9f8925dac8d3fb4f116442f9b7b1fd06c75d))
* **permissions:** scope sandbox query bridge by previewId ([#1610](https://github.com/yschimke/compose-ai-tools/issues/1610)) ([f72e29a](https://github.com/yschimke/compose-ai-tools/commit/f72e29ac406bcafefe943b5fce42bce3990d68a3))
* **samples:** additively composite Glimmer XR menu so the env shows through ([#1601](https://github.com/yschimke/compose-ai-tools/issues/1601)) ([5aa391d](https://github.com/yschimke/compose-ai-tools/commit/5aa391da584d34142a9a5db883e16edccf13924f))
* **vscode-extension:** address codex follow-ups on preview-tab + focus refresh ([#1598](https://github.com/yschimke/compose-ai-tools/issues/1598)) ([0bab05b](https://github.com/yschimke/compose-ai-tools/commit/0bab05b5a545265cd487745fd20837e8b47802f1))

## [0.11.16](https://github.com/yschimke/compose-ai-tools/compare/v0.11.15...v0.11.16) (2026-05-29)


### Features

* **a11y:** render overlays + legends across all sample modules, incl. CMP/desktop ([#1575](https://github.com/yschimke/compose-ai-tools/issues/1575)) ([e423f42](https://github.com/yschimke/compose-ai-tools/commit/e423f4260ed3fca4dc0c5758311f3de63c1333b8))
* **daemon:** complete stage-2 in-process compile (BTA) behind experimental flag ([#1587](https://github.com/yschimke/compose-ai-tools/issues/1587)) ([6542768](https://github.com/yschimke/compose-ai-tools/commit/654276825fd7313665d43b078861b4816050f9a3))
* **daemon:** produce @ScrollingPreview artefacts via data/fetch ([#1579](https://github.com/yschimke/compose-ai-tools/issues/1579)) ([6ca2330](https://github.com/yschimke/compose-ai-tools/commit/6ca2330590f7ef0b181f5f70544600209627ea83))
* IP-safe cross-project metadata service for preview tooling detection ([#1580](https://github.com/yschimke/compose-ai-tools/issues/1580)) ([8064930](https://github.com/yschimke/compose-ai-tools/commit/8064930d58b958145b16cca2c6758c01d1870185))
* **permissions:** cross-classloader data/fetch readback for compose/permissions queries ([#1582](https://github.com/yschimke/compose-ai-tools/issues/1582)) ([2520b30](https://github.com/yschimke/compose-ai-tools/commit/2520b306af1d62344edb8e1e3647faf6846a8953))
* **preview:** @FocusedPreview(pressed = true) dispatches indirect-pointer Press ([#1585](https://github.com/yschimke/compose-ai-tools/issues/1585)) ([8e3a23c](https://github.com/yschimke/compose-ai-tools/commit/8e3a23c50252f0596d1b278d54d2b39a56724f12))
* **xr-glimmer:** real-interaction Default + Focused state captures, enterPlacesFocus opt-in ([#1583](https://github.com/yschimke/compose-ai-tools/issues/1583)) ([5429c12](https://github.com/yschimke/compose-ai-tools/commit/5429c1283b709c3aa6cddd6b56e17454457e5533))


### Bug Fixes

* **a11y:** surface only changed previews in PR comment ([#1590](https://github.com/yschimke/compose-ai-tools/issues/1590)) ([560e748](https://github.com/yschimke/compose-ai-tools/commit/560e74890f2be2a7776c9220d97066cd8fed1534))
* **focus-connector:** release indirect-pointer Press across multi-index captures ([#1589](https://github.com/yschimke/compose-ai-tools/issues/1589)) ([ef0462a](https://github.com/yschimke/compose-ai-tools/commit/ef0462a8460b245fae348115070702800af784e8))
* **notifications:** distinguish failed renders from removals in PR comment ([#1591](https://github.com/yschimke/compose-ai-tools/issues/1591)) ([934cf60](https://github.com/yschimke/compose-ai-tools/commit/934cf604f652b1fe4b182a74bba84d44a592e1d6))

## [0.11.15](https://github.com/yschimke/compose-ai-tools/compare/v0.11.14...v0.11.15) (2026-05-28)


### Features

* **samples:** add :samples:xr-glimmer for Jetpack Compose Glimmer (Android XR) ([#1561](https://github.com/yschimke/compose-ai-tools/issues/1561)) ([4b6fa37](https://github.com/yschimke/compose-ai-tools/commit/4b6fa37a94138b086db31b9138889df28c04ca7e))
* **samples:** fan GlimmerXrMenuNavigation across all four env backdrops ([#1564](https://github.com/yschimke/compose-ai-tools/issues/1564)) ([ad29751](https://github.com/yschimke/compose-ai-tools/commit/ad297510103ca3c15ae049e02ca9c34d51939842))
* **samples:** interactive XR menu navigation GIF with touchpad gesture overlay ([#1563](https://github.com/yschimke/compose-ai-tools/issues/1563)) ([70faa58](https://github.com/yschimke/compose-ai-tools/commit/70faa5879acaf68117bbf2c2419b4f6bec948630))
* surface private @Preview methods via reflection ([#1572](https://github.com/yschimke/compose-ai-tools/issues/1572)) ([c02ea5b](https://github.com/yschimke/compose-ai-tools/commit/c02ea5bb277677e340cc4d7c76016a77c6ac3b96))


### Bug Fixes

* **a11y:** don't report list items as merged into a scrollable ([#1569](https://github.com/yschimke/compose-ai-tools/issues/1569)) ([9aad66a](https://github.com/yschimke/compose-ai-tools/commit/9aad66a3a11ef362fe32b8437c194e745938033f))
* allow private @Preview Glance composables to be invoked ([#1574](https://github.com/yschimke/compose-ai-tools/issues/1574)) ([597ad0d](https://github.com/yschimke/compose-ai-tools/commit/597ad0d9512d07b7efa585fbd55a941b97589bd9))
* set explicit notification width to match renderer canvas ([#1576](https://github.com/yschimke/compose-ai-tools/issues/1576)) ([2017d8c](https://github.com/yschimke/compose-ai-tools/commit/2017d8cb6bf0593cfaed32f671060191b8757d48))
* **vscode-extension:** clear stale previews when last editor closes ([#1568](https://github.com/yschimke/compose-ai-tools/issues/1568)) ([4f6b69c](https://github.com/yschimke/compose-ai-tools/commit/4f6b69c7f5b6cdc88cc8d02ac85ad398f68d7917))
* **vscode-extension:** recover from partial render failures, break drift loop ([#1558](https://github.com/yschimke/compose-ai-tools/issues/1558)) ([98c4c16](https://github.com/yschimke/compose-ai-tools/commit/98c4c16ac8cc721fe82cd55769b66c852a520ee1))
* **vscode-extension:** scope bundle overlays to the focused preview ([#1570](https://github.com/yschimke/compose-ai-tools/issues/1570)) ([600e844](https://github.com/yschimke/compose-ai-tools/commit/600e8442e5d9c8b2073671444040bf3aff746608))

## [0.11.14](https://github.com/yschimke/compose-ai-tools/compare/v0.11.13...v0.11.14) (2026-05-28)


### Features

* **doctor:** warn when Gradle daemon runs above JDK 21 on AGP projects ([#1554](https://github.com/yschimke/compose-ai-tools/issues/1554)) ([55714e9](https://github.com/yschimke/compose-ai-tools/commit/55714e975785ae1c9946784c8c09693798fc441e))


### Bug Fixes

* **daemon:** stub Application by default, plumb useConsumerApplication ([#1557](https://github.com/yschimke/compose-ai-tools/issues/1557)) ([288b7f8](https://github.com/yschimke/compose-ai-tools/commit/288b7f88fce1bc3e3bfbd75955c01ea8862bb594))
* **daemon:** surface bootstrap failures from RobolectricHost workers ([#1556](https://github.com/yschimke/compose-ai-tools/issues/1556)) ([c6faa40](https://github.com/yschimke/compose-ai-tools/commit/c6faa407576a0239f219f7bc9229bf5b4eb1c8ff))

## [0.11.13](https://github.com/yschimke/compose-ai-tools/compare/v0.11.12...v0.11.13) (2026-05-27)


### Features

* add permissions override UI to inspection panel ([#1540](https://github.com/yschimke/compose-ai-tools/issues/1540)) ([e7745d8](https://github.com/yschimke/compose-ai-tools/commit/e7745d8f645fa8f346e8c74f82a2437e26508232))
* detect render/manifest drift after a sanitiser change ([#1548](https://github.com/yschimke/compose-ai-tools/issues/1548)) ([a4e06b6](https://github.com/yschimke/compose-ai-tools/commit/a4e06b6781624b13314fa872ce11d22ffe723f76))
* **doctor:** surface module.preview-tooling-not-declared finding ([#1553](https://github.com/yschimke/compose-ai-tools/issues/1553)) ([245160d](https://github.com/yschimke/compose-ai-tools/commit/245160dd7492590d2a57499114c6f7f19b4189b9))


### Bug Fixes

* detect transitive preview deps in unevaluated projects ([#1541](https://github.com/yschimke/compose-ai-tools/issues/1541)) ([2a81e56](https://github.com/yschimke/compose-ai-tools/commit/2a81e56f9660ddc3c0f821bce43751f517d4b6e5))
* match flavored AGP variants and add --variant CLI flag ([#1551](https://github.com/yschimke/compose-ai-tools/issues/1551)) ([6f000ad](https://github.com/yschimke/compose-ai-tools/commit/6f000ad9e28b474a54c42d0cb75bfaf864172fa4))

## [0.11.12](https://github.com/yschimke/compose-ai-tools/compare/v0.11.11...v0.11.12) (2026-05-26)


### Features

* add per-card loading spinner for data extension subscriptions ([#1537](https://github.com/yschimke/compose-ai-tools/issues/1537)) ([f816202](https://github.com/yschimke/compose-ai-tools/commit/f8162028839aa2175bb30ae94d1f75cb535d32ec))


### Bug Fixes

* **daemon:** ScopedDataProducts forwards renderModeFor to the owning … ([#1535](https://github.com/yschimke/compose-ai-tools/issues/1535)) ([30baaab](https://github.com/yschimke/compose-ai-tools/commit/30baaab05b425a9115ca6fe965be9173ca734fba))
* **plugin:** nicer renderOutput sanitiser, per-preview shortest unique stem ([#1530](https://github.com/yschimke/compose-ai-tools/issues/1530)) ([f5b8d08](https://github.com/yschimke/compose-ai-tools/commit/f5b8d081ede765687c3639e88202c920207731d6))
* stop emitting phantom static capture for @ScrollingPreview LONG/GIF-only ([#1526](https://github.com/yschimke/compose-ai-tools/issues/1526)) ([d5def43](https://github.com/yschimke/compose-ai-tools/commit/d5def436cc4fb766be6980a8e1533678e010a25f))
* **vscode-extension:** a11y toggle works without composePreview.early… ([#1534](https://github.com/yschimke/compose-ai-tools/issues/1534)) ([f3fd784](https://github.com/yschimke/compose-ai-tools/commit/f3fd784a023675582eeedafa577d6f39e401f053))
* **vscode-extension:** backfill @ScrollingPreview image data products via Gradle ([#1516](https://github.com/yschimke/compose-ai-tools/issues/1516)) ([f9699d1](https://github.com/yschimke/compose-ai-tools/commit/f9699d1b97f7667390d20d52bf4388933a52b9c4))
* **vscode-extension:** backfill @ScrollingPreview image data products via Gradle ([#1519](https://github.com/yschimke/compose-ai-tools/issues/1519)) ([a580b25](https://github.com/yschimke/compose-ai-tools/commit/a580b250cb6216f7d0be2740acd734dd19c86f1e))
* **vscode-extension:** drop post-subscribe refresh that stuck a11y ca… ([#1536](https://github.com/yschimke/compose-ai-tools/issues/1536)) ([8115bb6](https://github.com/yschimke/compose-ai-tools/commit/8115bb64b7e7c83eecdd4a26ae30de91f3504534))
* **vscode-extension:** keep @ScrollingPreview cards at device aspect ratio in every layout ([#1531](https://github.com/yschimke/compose-ai-tools/issues/1531)) ([e38850d](https://github.com/yschimke/compose-ai-tools/commit/e38850df9b70c0d0cc4cc233e81edaf9d994ad9e))

## [0.11.11](https://github.com/yschimke/compose-ai-tools/compare/v0.11.10...v0.11.11) (2026-05-26)


### Features

* add inline image rendering for terminal preview display ([#1515](https://github.com/yschimke/compose-ai-tools/issues/1515)) ([18e56b5](https://github.com/yschimke/compose-ai-tools/commit/18e56b51da8ce9ce85a4b7b22d939dd7aea71a6c))
* **vscode-extension:** add 'Compose Preview: Verify' consistency-check command ([#1509](https://github.com/yschimke/compose-ai-tools/issues/1509)) ([d89929e](https://github.com/yschimke/compose-ai-tools/commit/d89929ec9decfe0392b35fdf7dc01f05fb8430f6))
* **vscode-extension:** trace preload skips + gradle cancel source ([#1508](https://github.com/yschimke/compose-ai-tools/issues/1508)) ([0923d74](https://github.com/yschimke/compose-ai-tools/commit/0923d743cb6fbe3bca3d5c22c882c5c9ca786a77))


### Bug Fixes

* **cli:** auto-enable mavenLocal for SNAPSHOT plugin versions ([#1512](https://github.com/yschimke/compose-ai-tools/issues/1512)) ([ccf235d](https://github.com/yschimke/compose-ai-tools/commit/ccf235d26c57b838fea11699dd37ca63ff67c19f))
* stream large PR comment bodies via file to avoid ARG_MAX ([#1511](https://github.com/yschimke/compose-ai-tools/issues/1511)) ([6fe6e0f](https://github.com/yschimke/compose-ai-tools/commit/6fe6e0fbe0b622a573cb7925c956e90c15dc61d8))
* **vscode-extension:** PreviewRegistry preserves image bytes across refresh ([#1513](https://github.com/yschimke/compose-ai-tools/issues/1513)) ([8f04638](https://github.com/yschimke/compose-ai-tools/commit/8f04638ce338c0c7869b561f42a64f13564b7f65))

## [0.11.10](https://github.com/yschimke/compose-ai-tools/compare/v0.11.9...v0.11.10) (2026-05-25)


### Features

* add missing-renders policy to apply action ([#1500](https://github.com/yschimke/compose-ai-tools/issues/1500)) ([d7ef04c](https://github.com/yschimke/compose-ai-tools/commit/d7ef04c248c8e1336b8b8abfa127e0760185a246))
* support multi-module a11y + notification pipelines in apply action ([#1495](https://github.com/yschimke/compose-ai-tools/issues/1495)) ([fdc69d8](https://github.com/yschimke/compose-ai-tools/commit/fdc69d8bbfe94dc1c4f68ef12fd7cc4114274a36))
* surface preview render errors from .error.json sidecars ([#1501](https://github.com/yschimke/compose-ai-tools/issues/1501)) ([2007020](https://github.com/yschimke/compose-ai-tools/commit/20070203246991d7690c004d5cf49c73fe138e4c))


### Bug Fixes

* retry daemon bootstrap on cancellation and coalesce concurrent warms ([#1497](https://github.com/yschimke/compose-ai-tools/issues/1497)) ([cccf80d](https://github.com/yschimke/compose-ai-tools/commit/cccf80dda8e2a8fcfa2c7e2d75d51cd314decd30))

## [0.11.9](https://github.com/yschimke/compose-ai-tools/compare/v0.11.8...v0.11.9) (2026-05-25)


### Bug Fixes

* skip classpath dep injection for modules without buildscript repos in exclusiveContent shape ([#1491](https://github.com/yschimke/compose-ai-tools/issues/1491)) ([f352cf1](https://github.com/yschimke/compose-ai-tools/commit/f352cf128398618ce65aa4506f76cb5338edf467))

## [0.11.8](https://github.com/yschimke/compose-ai-tools/compare/v0.11.7...v0.11.8) (2026-05-25)


### Features

* cap preview image magnification with --preview-max-zoom ([#1486](https://github.com/yschimke/compose-ai-tools/issues/1486)) ([4f696e4](https://github.com/yschimke/compose-ai-tools/commit/4f696e4bf52fc85a585894976024e3a3bfb58536))


### Bug Fixes

* detect exclusiveContent in settings to suppress buildscript injection ([#1490](https://github.com/yschimke/compose-ai-tools/issues/1490)) ([0abdde9](https://github.com/yschimke/compose-ai-tools/commit/0abdde99c7dd7c6c1eb75d0cf34577064740e242))
* tolerate KMP-Android per-target Kotlin compile task names ([#1488](https://github.com/yschimke/compose-ai-tools/issues/1488)) ([dd44219](https://github.com/yschimke/compose-ai-tools/commit/dd44219fb51081ff50e35c7d8b4bbdd166ca5465))

## [0.11.7](https://github.com/yschimke/compose-ai-tools/compare/v0.11.6...v0.11.7) (2026-05-25)


### Features

* add skip-render mode for non-Gradle build systems ([#1476](https://github.com/yschimke/compose-ai-tools/issues/1476)) ([631e269](https://github.com/yschimke/compose-ai-tools/commit/631e26944264ea1c52fb6a16f40ac8eea964c16c))


### Bug Fixes

* guard AmbientPreviewOverrideExtension and AmbientInputDispatchOb… ([#1482](https://github.com/yschimke/compose-ai-tools/issues/1482)) ([73fc992](https://github.com/yschimke/compose-ai-tools/commit/73fc99293d29d935c8222e9b4cad3de269424e25))
* handle missing ambient connector in wear sandbox bootstrap ([#1479](https://github.com/yschimke/compose-ai-tools/issues/1479)) ([8efff66](https://github.com/yschimke/compose-ai-tools/commit/8efff663898f8d458ffadfba5b0e14e994dac70b))
* improve kotlin file detection during extension activation ([#1481](https://github.com/yschimke/compose-ai-tools/issues/1481)) ([40d9aff](https://github.com/yschimke/compose-ai-tools/commit/40d9affa79564d7c0e52232f9b59278896551794))
* load compose-preview plugin via initscript classpath instead of buildscript injection ([#1483](https://github.com/yschimke/compose-ai-tools/issues/1483)) ([8f091ba](https://github.com/yschimke/compose-ai-tools/commit/8f091bac1d391d343a12ad4da19dc0cfc6bf3afe))
* preserve gradle args in compose preview test mode ([#1478](https://github.com/yschimke/compose-ai-tools/issues/1478)) ([14168b6](https://github.com/yschimke/compose-ai-tools/commit/14168b69bc4d07e0bffb2f2819194284ac8e16b3))

## [0.11.6](https://github.com/yschimke/compose-ai-tools/compare/v0.11.5...v0.11.6) (2026-05-25)


### Features

* publish renderer-desktop and resolve via Maven coord by default ([#1472](https://github.com/yschimke/compose-ai-tools/issues/1472)) ([ed18fb6](https://github.com/yschimke/compose-ai-tools/commit/ed18fb612eebbff90e851ded91d569af8c4be840))
* unify compose-preview CI into single apply action ([#1465](https://github.com/yschimke/compose-ai-tools/issues/1465)) ([6d7b1c0](https://github.com/yschimke/compose-ai-tools/commit/6d7b1c008c414a81bbe9bb99172ed0e2bd21c144))


### Bug Fixes

* abort pending refresh before preloading previews ([#1471](https://github.com/yschimke/compose-ai-tools/issues/1471)) ([5525f51](https://github.com/yschimke/compose-ai-tools/commit/5525f5110447af09e94c23cfaf164609980cefb0))
* prevent preview panel from blanking during gradle warmup ([#1467](https://github.com/yschimke/compose-ai-tools/issues/1467)) ([49ff61d](https://github.com/yschimke/compose-ai-tools/commit/49ff61d973cad75539b90ad3ca62566b6d358abe))
* skip composite-included builds in init script ([#1470](https://github.com/yschimke/compose-ai-tools/issues/1470)) ([fc2d12d](https://github.com/yschimke/compose-ai-tools/commit/fc2d12de5f3c6dc03eed7110a0bc2d9e61045c27))

## [0.11.5](https://github.com/yschimke/compose-ai-tools/compare/v0.11.4...v0.11.5) (2026-05-24)


### Features

* **daemon:** stage-2 BTA spike — in-process compile with Compose plugin ([#1338](https://github.com/yschimke/compose-ai-tools/issues/1338)) ([83cec58](https://github.com/yschimke/compose-ai-tools/commit/83cec583d3e6ccb2e8d71f159ab4b271f0d046d6))
* **data-remotecompose:** bridge connector overrides into the remote player ([#1422](https://github.com/yschimke/compose-ai-tools/issues/1422)) ([d9822ea](https://github.com/yschimke/compose-ai-tools/commit/d9822eadbdc1c6f60fd513f9938cc3d91f1c6e87))
* **glance:** native FQN discovery of androidx.glance.preview.Preview ([#1414](https://github.com/yschimke/compose-ai-tools/issues/1414)) ([c75581f](https://github.com/yschimke/compose-ai-tools/commit/c75581f65c8bb43207919046eb0ceee25230d392))
* **launcher-widget:** add @LauncherWidgetResize multi-capture annotation ([#1421](https://github.com/yschimke/compose-ai-tools/issues/1421)) ([461fa48](https://github.com/yschimke/compose-ai-tools/commit/461fa48b367c9bd63e7bbc5abfc0d9b27a3582c1))
* **launcher-widget:** add data product registry + VS Code protocol types ([#1428](https://github.com/yschimke/compose-ai-tools/issues/1428)) ([c3123b8](https://github.com/yschimke/compose-ai-tools/commit/c3123b89457077d8a2bde1dda770a2cd5190d66e))
* **launcher-widget:** auto-discover appwidget-provider XML metadata ([#1445](https://github.com/yschimke/compose-ai-tools/issues/1445)) ([0e999b1](https://github.com/yschimke/compose-ai-tools/commit/0e999b153e4d1acf07f9cd5362061732d9f2ff1f))
* **launcher-widget:** plumb Glance previewSizeMode into payload constraints ([#1432](https://github.com/yschimke/compose-ai-tools/issues/1432)) ([e2d6420](https://github.com/yschimke/compose-ai-tools/commit/e2d64208439d906c56fdf4e90bed18f773ea667a))
* **resources:** keyframe filmstrip output for AVD previews ([#1426](https://github.com/yschimke/compose-ai-tools/issues/1426)) ([563434f](https://github.com/yschimke/compose-ai-tools/commit/563434f3212aeabcba570f5fc3bc64ef1eb93dd9))
* **resources:** preview 9-patch drawables at intrinsic + 2× stretch variants ([#1423](https://github.com/yschimke/compose-ai-tools/issues/1423)) ([6bfc6a6](https://github.com/yschimke/compose-ai-tools/commit/6bfc6a60f4885f38f4811e2586c0f7606a17d87e))
* **samples/remotecompose:** demonstrate `LocalRemoteComposeHost` named-value bind ([#1412](https://github.com/yschimke/compose-ai-tools/issues/1412)) ([d351c0b](https://github.com/yschimke/compose-ai-tools/commit/d351c0b12935eb65d99f55aaa3f2ea626acee4ac))
* **samples:** flesh out wear and remotecompose manifests with launcher icons and strings ([#1437](https://github.com/yschimke/compose-ai-tools/issues/1437)) ([aa22755](https://github.com/yschimke/compose-ai-tools/commit/aa227558972446aae1af9119755f531c02a197bb))
* **splash:** SplashScreenSurface runtime helper for Android 12 splash window previews ([#1425](https://github.com/yschimke/compose-ai-tools/issues/1425)) ([75b7afa](https://github.com/yschimke/compose-ai-tools/commit/75b7afadc0976df97df328de30ef94b0ae405c07))
* **typography:** runtime helpers for Typography / FontFamily / fallback specimens ([#1424](https://github.com/yschimke/compose-ai-tools/issues/1424)) ([68bb70b](https://github.com/yschimke/compose-ai-tools/commit/68bb70b14e52760e17fd92782ffb8e8cbff6d404))
* **vscode-extension:** add launcher-widget cell-grid picker module ([#1451](https://github.com/yschimke/compose-ai-tools/issues/1451)) ([5726ff3](https://github.com/yschimke/compose-ai-tools/commit/5726ff35089cfc0c409ab62d4f9b14452597e829))
* **vscode-extension:** add launcher-widget cell-grid picker module ([#1459](https://github.com/yschimke/compose-ai-tools/issues/1459)) ([3eef7f7](https://github.com/yschimke/compose-ai-tools/commit/3eef7f7c6c14887865e8956c5fafe4a8f2b478bd))
* **vscode-extension:** hover + CodeLens for R.drawable / R.mipmap references in Kotlin and res XML ([#1431](https://github.com/yschimke/compose-ai-tools/issues/1431)) ([d6fd79f](https://github.com/yschimke/compose-ai-tools/commit/d6fd79f138b69ba63b0df992f9432853601fe5d6))
* **vscode-extension:** launcher-widget picker payload + persistence ([#1460](https://github.com/yschimke/compose-ai-tools/issues/1460)) ([7e97d3c](https://github.com/yschimke/compose-ai-tools/commit/7e97d3c31518ff068bd9a260e9a7a3d27f7755b6))
* **vscode-extension:** move per-card touch / keyboard / controls toggles into focus bar ([#1433](https://github.com/yschimke/compose-ai-tools/issues/1433)) ([8dd05c3](https://github.com/yschimke/compose-ai-tools/commit/8dd05c3a04a58ccc256b6097b46f1ecd17defba8))
* **vscode-extension:** show all adaptive-icon variants on AndroidManifest.xml hover ([#1420](https://github.com/yschimke/compose-ai-tools/issues/1420)) ([f99306c](https://github.com/yschimke/compose-ai-tools/commit/f99306cb9a91b52f0d54275bcfafc118a31aa1d5))
* **vscode-extension:** surface manifest-backed icon when an Activity Kotlin file is open ([#1429](https://github.com/yschimke/compose-ai-tools/issues/1429)) ([da51f9b](https://github.com/yschimke/compose-ai-tools/commit/da51f9b0962779d231274c621342201568c0e11d))


### Bug Fixes

* **a11y:** surface ATF-unavailable instead of synthesising "no findings" ([#1456](https://github.com/yschimke/compose-ai-tools/issues/1456)) ([36ee8ac](https://github.com/yschimke/compose-ai-tools/commit/36ee8ac3463c0cff0f6dc06b32f0f436e73df1e6))
* address simple codex review findings from last 24h ([#1447](https://github.com/yschimke/compose-ai-tools/issues/1447)) ([2aff7b8](https://github.com/yschimke/compose-ai-tools/commit/2aff7b89bc15c47040d14d5fbf15f5503dce704e))
* close live-edit override pipeline gaps ([#1448](https://github.com/yschimke/compose-ai-tools/issues/1448)) ([d02f909](https://github.com/yschimke/compose-ai-tools/commit/d02f9092620b4738099312494b2dd83840169336))
* codex follow-ups — discovery, inspection UI, install + publishing ([#1450](https://github.com/yschimke/compose-ai-tools/issues/1450)) ([eac5b8a](https://github.com/yschimke/compose-ai-tools/commit/eac5b8a02ce353af1a1fa97c82c25d05a1cc1939))
* **daemon:** honour @PreviewWrapper in render engine ([#1439](https://github.com/yschimke/compose-ai-tools/issues/1439)) ([006269f](https://github.com/yschimke/compose-ai-tools/commit/006269f1c338603ad182a0ecca30368c1f7893f2))
* **daemon:** plumb @PreviewWrapper FQN through manifest and dispatch GLANCE_APPWIDGET ([#1449](https://github.com/yschimke/compose-ai-tools/issues/1449)) ([29d81a0](https://github.com/yschimke/compose-ai-tools/commit/29d81a05770325c8319148ac76c2b14739165333))
* **data-remotecompose:** guard hex parse when applying ColorValue override ([#1444](https://github.com/yschimke/compose-ai-tools/issues/1444)) ([b7c2ca9](https://github.com/yschimke/compose-ai-tools/commit/b7c2ca92dd125bd1e787852716bcac6f9834406a))
* **touch-overlay:** stamp pulses with event uptimeMillis so single clicks render ([#1435](https://github.com/yschimke/compose-ai-tools/issues/1435)) ([fa58bb0](https://github.com/yschimke/compose-ai-tools/commit/fa58bb08240b4ca202239d55c7019e2d3f10d67e))
* **vscode-extension:** route daemon static PNG to the matching capture slot ([#1434](https://github.com/yschimke/compose-ai-tools/issues/1434)) ([31c960e](https://github.com/yschimke/compose-ai-tools/commit/31c960e8d30498bc46ca207cabdf62267c0b59eb))
* **vscode-extension:** trust boundary for workspace `resources.json` hover ([#1446](https://github.com/yschimke/compose-ai-tools/issues/1446)) ([bbfa0f1](https://github.com/yschimke/compose-ai-tools/commit/bbfa0f16cd5a39c90023dc1a9eb37a079380030c))


### Performance Improvements

* **vscode-extension:** bundle cold-start Gradle tasks into one invocation ([#1438](https://github.com/yschimke/compose-ai-tools/issues/1438)) ([94e63af](https://github.com/yschimke/compose-ai-tools/commit/94e63af049db37830db485e0c62a10228e6d7de6))

## [0.11.4](https://github.com/yschimke/compose-ai-tools/compare/v0.11.3...v0.11.4) (2026-05-23)


### Features

* **launcher-widget:** add @LauncherWidgetPreview annotation + discovery ([#1407](https://github.com/yschimke/compose-ai-tools/issues/1407)) ([767e531](https://github.com/yschimke/compose-ai-tools/commit/767e5311879ceb99c43a9bdbf665333a7e697be8))


### Bug Fixes

* **cli:** skip auto-inject for KMP-Android modules ([#1411](https://github.com/yschimke/compose-ai-tools/issues/1411)) ([298f381](https://github.com/yschimke/compose-ai-tools/commit/298f381a057231bc96a8922bab0f06cb8d698356))
* **daemon-desktop:** bundle per-platform Skiko native runtimes in the POM ([#1413](https://github.com/yschimke/compose-ai-tools/issues/1413)) ([5ef1de0](https://github.com/yschimke/compose-ai-tools/commit/5ef1de0ae975622f88ed415afc6466a4d849ea60))

## [0.11.3](https://github.com/yschimke/compose-ai-tools/compare/v0.11.2...v0.11.3) (2026-05-23)


### Features

* launcher widget previews — data extension + Glance/RemoteViews runtime ([#1368](https://github.com/yschimke/compose-ai-tools/issues/1368)) ([c0e7347](https://github.com/yschimke/compose-ai-tools/commit/c0e7347eb99ec63452beeb576c4b313758e485a9))
* **vscode-extension:** wire Remote Compose tab body edits back to the daemon ([#1401](https://github.com/yschimke/compose-ai-tools/issues/1401)) ([fcabe8d](https://github.com/yschimke/compose-ai-tools/commit/fcabe8dad1bf6886ae7899980d701453f04f04c9))


### Bug Fixes

* **install:** resolve `latest` to the last release with a complete CLI asset ([#1403](https://github.com/yschimke/compose-ai-tools/issues/1403)) ([49399db](https://github.com/yschimke/compose-ai-tools/commit/49399db540359451f6b3736a5cc62be8da3f72cc))
* **mcp:** publish :mcp to Maven Central ([#1404](https://github.com/yschimke/compose-ai-tools/issues/1404)) ([ff60b57](https://github.com/yschimke/compose-ai-tools/commit/ff60b5724e24d0d27b1e41e1d4826cd6d3882844))

## [0.11.2](https://github.com/yschimke/compose-ai-tools/compare/v0.11.1...v0.11.2) (2026-05-23)


### Features

* **samples:** add Metro ViewModel preview sample ([#1369](https://github.com/yschimke/compose-ai-tools/issues/1369)) ([7c68b02](https://github.com/yschimke/compose-ai-tools/commit/7c68b020082462aed8595e4ddce9b6ab70e34106))

## [0.11.1](https://github.com/yschimke/compose-ai-tools/compare/v0.11.0...v0.11.1) (2026-05-23)


### Features

* **cli:** add `compose-preview script` Kotlin scripting MVP ([#1084](https://github.com/yschimke/compose-ai-tools/issues/1084)) ([#1375](https://github.com/yschimke/compose-ai-tools/issues/1375)) ([a2e98b6](https://github.com/yschimke/compose-ai-tools/commit/a2e98b663b94d2a3457d82ab9dd31d3b4592f805))
* **data-permissions:** add runtime-permissions data extension ([#1370](https://github.com/yschimke/compose-ai-tools/issues/1370)) ([3ce360c](https://github.com/yschimke/compose-ai-tools/commit/3ce360c4c0021a3730d8182e40c3635fcc5db512))
* **data-permissions:** sample preview + panel bundle entry ([#1395](https://github.com/yschimke/compose-ai-tools/issues/1395)) ([07d5938](https://github.com/yschimke/compose-ai-tools/commit/07d5938c6f26b2c27c795a7b2b4a2a1cc7d42bf1))
* **data-remotecompose:** add Remote Compose data extension ([#1378](https://github.com/yschimke/compose-ai-tools/issues/1378)) ([77dad95](https://github.com/yschimke/compose-ai-tools/commit/77dad958cad92e950828a09a035744d2ee86f3f6))
* **data/pseudolocale:** pseudolocalise stringResource on CMP Desktop ([#1339](https://github.com/yschimke/compose-ai-tools/issues/1339)) ([bf26bd8](https://github.com/yschimke/compose-ai-tools/commit/bf26bd884b6f203bc23754d97fa6be6f4ed11271))
* **notification-preview-runtime:** surface axis + content edge-case gallery ([#1354](https://github.com/yschimke/compose-ai-tools/issues/1354)) ([ce08046](https://github.com/yschimke/compose-ai-tools/commit/ce08046d1905df3d63d1005914bc880ddc434273))
* **renderer-desktop:** wire @ScrollingPreview LONG / GIF on CMP Desktop ([#1346](https://github.com/yschimke/compose-ai-tools/issues/1346)) ([42d634c](https://github.com/yschimke/compose-ai-tools/commit/42d634cfa59e5df067811871cf12a16fb1864a13))
* **samples:** MediaStyle + DecoratedCustomViewStyle in notification gallery ([#1350](https://github.com/yschimke/compose-ai-tools/issues/1350)) ([4ab03c9](https://github.com/yschimke/compose-ai-tools/commit/4ab03c9a3c645e293861ee6da10f573c6c2acbb4))
* **vscode-extension:** auto-light Errors chip on renderFailed via dispatcher ([#1365](https://github.com/yschimke/compose-ai-tools/issues/1365)) ([35ab16a](https://github.com/yschimke/compose-ai-tools/commit/35ab16a71869a1974a8df7f890793a669fe080cf))
* **vscode-extension:** paint compose/semantics mergeDescendants nodes with warning palette ([#1358](https://github.com/yschimke/compose-ai-tools/issues/1358)) ([653eb60](https://github.com/yschimke/compose-ai-tools/commit/653eb607ad833568f12ba710bd0944de1733e2ab))
* **vscode-extension:** surface a11y/touchTargets overlap count as a Size-cell badge ([#1359](https://github.com/yschimke/compose-ai-tools/issues/1359)) ([498aee1](https://github.com/yschimke/compose-ai-tools/commit/498aee12de426ceecb65f6d7ec7af906f0fb449f))
* **vscode-extension:** tint consumer nodes on resources row hover ([#1380](https://github.com/yschimke/compose-ai-tools/issues/1380)) ([aa6a20d](https://github.com/yschimke/compose-ai-tools/commit/aa6a20decc6e7a2cc78045a0d0978859e4d57a33))
* **vscode-extension:** tint consumer nodes on theming swatch hover ([#1376](https://github.com/yschimke/compose-ai-tools/issues/1376)) ([89f0b11](https://github.com/yschimke/compose-ai-tools/commit/89f0b112dbe5f0479b3571bf5b7f0c981aa4444d))
* **vscode-extension:** wire 'Copy as selector' row action on uia/hierarchy rows ([#1357](https://github.com/yschimke/compose-ai-tools/issues/1357)) ([365f09f](https://github.com/yschimke/compose-ai-tools/commit/365f09f20db360efed148c019b4c388b55a9c239))
* **vscode:** spike continuous-compile worker behind opt-in flag ([#1332](https://github.com/yschimke/compose-ai-tools/issues/1332)) ([0706934](https://github.com/yschimke/compose-ai-tools/commit/07069347edefd6595f5b86dca7eb119965b61a56))


### Bug Fixes

* **cli:** gate auto-inject buildscript classpath per project ([#1388](https://github.com/yschimke/compose-ai-tools/issues/1388)) ([ee7201a](https://github.com/yschimke/compose-ai-tools/commit/ee7201aa6315f3b72a95a91b00e11b1de28e382d))
* **contrib:** document `java -cp` as the only supported CLI invocation ([#1383](https://github.com/yschimke/compose-ai-tools/issues/1383)) ([01d5b50](https://github.com/yschimke/compose-ai-tools/commit/01d5b50a6b3698b6fed88a57dd4207535a2ee0b2))
* **daemon-desktop:** pin held-scene operations to a single-thread executor ([#1229](https://github.com/yschimke/compose-ai-tools/issues/1229)) ([#1348](https://github.com/yschimke/compose-ai-tools/issues/1348)) ([b04e5e5](https://github.com/yschimke/compose-ai-tools/commit/b04e5e51088d917c5b4ebd1f9d089ab04fee7f91))
* **data-extensions:** address recent codex P1s ([#1360](https://github.com/yschimke/compose-ai-tools/issues/1360)) ([#1387](https://github.com/yschimke/compose-ai-tools/issues/1387)) ([6804c88](https://github.com/yschimke/compose-ai-tools/commit/6804c8870121adebd7e67bde6d8f493111171a2c))
* **deps:** update gradle minor/patch ([#1377](https://github.com/yschimke/compose-ai-tools/issues/1377)) ([aa3d71b](https://github.com/yschimke/compose-ai-tools/commit/aa3d71b94990df89a88cef911b0a7e1318968372))
* **gradle-plugin:** open jdk.internal.access for Robolectric on JDK 25+ ([#1335](https://github.com/yschimke/compose-ai-tools/issues/1335)) ([cee6030](https://github.com/yschimke/compose-ai-tools/commit/cee60301e4e5b6c41c80ec94292becd75787d284))
* **notification-preview-runtime:** make surface parameter recompose-aware ([#1363](https://github.com/yschimke/compose-ai-tools/issues/1363)) ([#1385](https://github.com/yschimke/compose-ai-tools/issues/1385)) ([53ba5c6](https://github.com/yschimke/compose-ai-tools/commit/53ba5c68ae6d00bc155f304ca643c5ac14043ea5))
* **preview-discovery:** surface skip-reason warnings on failure path ([#1364](https://github.com/yschimke/compose-ai-tools/issues/1364)) ([#1386](https://github.com/yschimke/compose-ai-tools/issues/1386)) ([a5124cf](https://github.com/yschimke/compose-ai-tools/commit/a5124cf78ca9929d4ba8f20afd7bfb4a9e16642d))
* **samples:** default sdk-matrix to compileSdk=35 so JDK 17 baselines render ([#1330](https://github.com/yschimke/compose-ai-tools/issues/1330)) ([57ac24f](https://github.com/yschimke/compose-ai-tools/commit/57ac24f365da0826fab375cc7ed951f9356bfd29))
* **vscode-extension:** close recent codex robustness findings ([#1362](https://github.com/yschimke/compose-ai-tools/issues/1362)) ([#1366](https://github.com/yschimke/compose-ai-tools/issues/1366)) ([406e4ba](https://github.com/yschimke/compose-ai-tools/commit/406e4ba27aa4389b6dbf8c4ddcd0d3c94ff92ebf))
* **vscode-extension:** close recent codex robustness findings ([#1362](https://github.com/yschimke/compose-ai-tools/issues/1362)) ([#1379](https://github.com/yschimke/compose-ai-tools/issues/1379)) ([c3bbea8](https://github.com/yschimke/compose-ai-tools/commit/c3bbea8a3f34284722b9bef6318abdf1e9de8fd9))
* **vscode-extension:** hide bundle legend when leaving focus mode ([#1347](https://github.com/yschimke/compose-ai-tools/issues/1347)) ([3bc8e96](https://github.com/yschimke/compose-ai-tools/commit/3bc8e96d2987bb8b8c2f0814a3e1d27fd81b04de))
* **vscode-extension:** include JVM exit code + stderr tail when daemon spawn fails ([#1343](https://github.com/yschimke/compose-ai-tools/issues/1343)) ([fb722e2](https://github.com/yschimke/compose-ai-tools/commit/fb722e2600153b638ec16b4e042f03895a4520cd))
* **vscode:** skip auto-inject when settings.gradle includes :gradle-plugin ([#1337](https://github.com/yschimke/compose-ai-tools/issues/1337)) ([ca9a0b7](https://github.com/yschimke/compose-ai-tools/commit/ca9a0b7851a45ae0ed3190ba46d0228e4f3d01d3))
* **vscode:** skip Gradle auto-render during activation when the daemon will render ([#1331](https://github.com/yschimke/compose-ai-tools/issues/1331)) ([86b4493](https://github.com/yschimke/compose-ai-tools/commit/86b4493b2138e6698ea5866fea6427d018a6ff80))

## [0.11.0](https://github.com/yschimke/compose-ai-tools/compare/v0.10.19...v0.11.0) (2026-05-22)


### ⚠ BREAKING CHANGES

* **contrib:** Phase C cutover — non-Gradle code moves to compose-ai-contrib ([#1318](https://github.com/yschimke/compose-ai-tools/issues/1318))
* **gradle-plugin:** namespace all task names under composePreview* ([#1314](https://github.com/yschimke/compose-ai-tools/issues/1314))
* remove the legacy ImageProcessor seam ([#1286](https://github.com/yschimke/compose-ai-tools/issues/1286))

### Features

* add Amper Android sample and Bazel APK target ([#1276](https://github.com/yschimke/compose-ai-tools/issues/1276)) ([08b193d](https://github.com/yschimke/compose-ai-tools/commit/08b193d8c2b2a266e9ce3d018bcbb18ee70d7616))
* **bazel-apk:** try Kotlin 2.x toolchain with the bundled Compose plugin ([#1296](https://github.com/yschimke/compose-ai-tools/issues/1296)) ([64345cc](https://github.com/yschimke/compose-ai-tools/commit/64345cc1cd790165a8d4f15418b51763a8820307))
* **daemon-android:** route PreviewOverrides through interactive acquire ([#1317](https://github.com/yschimke/compose-ai-tools/issues/1317)) ([c2e5052](https://github.com/yschimke/compose-ai-tools/commit/c2e5052e6c1a2f829f0db6387c54e91107ff7267))
* **daemon-desktop:** advertise touch-overlay + keyboard-band data-extension descriptors ([#1312](https://github.com/yschimke/compose-ai-tools/issues/1312)) ([56ea2d4](https://github.com/yschimke/compose-ai-tools/commit/56ea2d4e87684607d02f16d0b23eab766fabb152))
* **daemon-desktop:** honor orientation override via widthPx/heightPx swap ([#1288](https://github.com/yschimke/compose-ai-tools/issues/1288)) ([0e92121](https://github.com/yschimke/compose-ai-tools/commit/0e921215f5f201c625bc725bec39d4edbe69ac0e))
* **daemon-desktop:** touch-event visualization extension + multi-pointer pinch dispatch ([#1301](https://github.com/yschimke/compose-ai-tools/issues/1301)) ([9700b4a](https://github.com/yschimke/compose-ai-tools/commit/9700b4ad0b85897c582cf92883c75ea751e7ed22))
* **daemon-desktop:** touch-event visualization extension + multi-pointer pinch dispatch ([#1304](https://github.com/yschimke/compose-ai-tools/issues/1304)) ([db942ef](https://github.com/yschimke/compose-ai-tools/commit/db942ef8cc4dac0eda03631da40ad05a64a42e27))
* **daemon-launch-builder:** new :daemon-launch-builder library + CLI ([#1309](https://github.com/yschimke/compose-ai-tools/issues/1309)) ([17c5cf8](https://github.com/yschimke/compose-ai-tools/commit/17c5cf8a66008f5443fabe4bc7ccc8121dddf83f))
* **data-focus:** add desktop connector + wire focus override into desktop daemon ([#1289](https://github.com/yschimke/compose-ai-tools/issues/1289)) ([797424b](https://github.com/yschimke/compose-ai-tools/commit/797424b8dfdb3f348f0c3c9944241a51c468b879))
* **data-touch-overlay:** shared connector module + Android parity ([#1313](https://github.com/yschimke/compose-ai-tools/issues/1313)) ([43b5968](https://github.com/yschimke/compose-ai-tools/commit/43b59683dcdbf7c0bfca8ee290042e43bd8f6f7f))
* **data/keyboard:** publish WindowInsets.ime so layouts adapt to the band ([#1303](https://github.com/yschimke/compose-ai-tools/issues/1303)) ([acf2c34](https://github.com/yschimke/compose-ai-tools/commit/acf2c34caa7ae7eb8ed10620741679edd9793f47))
* **data/keyboard:** soft-keyboard overlay as a data extension ([#1298](https://github.com/yschimke/compose-ai-tools/issues/1298)) ([5fe29a9](https://github.com/yschimke/compose-ai-tools/commit/5fe29a93b03f1f1eea015b7450e5563732d64f81))
* **gradle-plugin:** namespace all task names under composePreview* ([#1314](https://github.com/yschimke/compose-ai-tools/issues/1314)) ([11848f4](https://github.com/yschimke/compose-ai-tools/commit/11848f40118f6d32df8cd5c94c48994a7a3d6ec1))
* **interactive:** expand keycode table with F-keys, numpad, punctuation, locks ([#1290](https://github.com/yschimke/compose-ai-tools/issues/1290)) ([0a96837](https://github.com/yschimke/compose-ai-tools/commit/0a9683738a58509fc6c068efd599905d0179a04f))
* **preview-discovery:** add java -jar CLI entry point ([#1307](https://github.com/yschimke/compose-ai-tools/issues/1307)) ([f91998c](https://github.com/yschimke/compose-ai-tools/commit/f91998ca950d448ae4265f918199a60818d8ad6a))
* publish :notification-preview-runtime artifact with sidecar emission ([#1281](https://github.com/yschimke/compose-ai-tools/issues/1281)) ([e6cb0de](https://github.com/yschimke/compose-ai-tools/commit/e6cb0def49ee37adf06eb158a7a0b854526c920a))
* **render-cli:** new :render-cli library — java -jar over render-session-subprocess ([#1310](https://github.com/yschimke/compose-ai-tools/issues/1310)) ([92e2e1e](https://github.com/yschimke/compose-ai-tools/commit/92e2e1ef60a3e951dc4d63cca7639d6f142abee4))
* **renderer-android:** Compose-free notification bitmap renderer primitive ([#1280](https://github.com/yschimke/compose-ai-tools/issues/1280)) ([812412e](https://github.com/yschimke/compose-ai-tools/commit/812412ec47bca72ae9d9e3230f12b67c28a8d55c))
* **renderer-android:** structured-fields JSON sidecar for @Notificat… ([#1271](https://github.com/yschimke/compose-ai-tools/issues/1271)) ([56d9cec](https://github.com/yschimke/compose-ai-tools/commit/56d9cec96b7841c5a0bc8bb96676353e8b219f5b))
* **samples:** BigPictureStyle entry in the notification gallery ([#1272](https://github.com/yschimke/compose-ai-tools/issues/1272)) ([a7ae7cb](https://github.com/yschimke/compose-ai-tools/commit/a7ae7cb4c4a55c2a3dcd03328d637444e33600b1))
* **samples:** drawing canvas with tap/drag/pinch gestures ([#1321](https://github.com/yschimke/compose-ai-tools/issues/1321)) ([17daa64](https://github.com/yschimke/compose-ai-tools/commit/17daa64ecbcccb27b1d1d43d6ade5907dd37c1e0))
* **vscode-extension:** add per-card Controls toggle for interactive … ([#1275](https://github.com/yschimke/compose-ai-tools/issues/1275)) ([4f075da](https://github.com/yschimke/compose-ai-tools/commit/4f075da4b0dd2deb7478529174d4c2476c85c2a9))
* **vscode:** per-card touch-overlay + keyboard-band toggle buttons ([#1308](https://github.com/yschimke/compose-ai-tools/issues/1308)) ([0ef2599](https://github.com/yschimke/compose-ai-tools/commit/0ef25995ed0c8b8858c4c2e7e97470c1127c29f0))


### Bug Fixes

* align notification fixture ids with real preview naming ([#1268](https://github.com/yschimke/compose-ai-tools/issues/1268)) ([c730e9a](https://github.com/yschimke/compose-ai-tools/commit/c730e9aa345f69f367871bf5c4b59c6d7b3f3f4a))
* **bazel-apk:** pin Bazel 7 to clear the JavaPluginInfo load error ([#1292](https://github.com/yschimke/compose-ai-tools/issues/1292)) ([4fb7ff2](https://github.com/yschimke/compose-ai-tools/commit/4fb7ff2187629f5f196b2012d30988599c78ba5d))
* **ci:** flip snapshot probe cells to expect: fail (UnknownSdk; upstream hasn't shipped API 37 jar) ([#1270](https://github.com/yschimke/compose-ai-tools/issues/1270)) ([33f3169](https://github.com/yschimke/compose-ai-tools/commit/33f3169a446bfa46842608d09ca3d62aae8a51dd))
* **daemon-android:** wrap held composition with previewOverrideExtensions chain ([#1320](https://github.com/yschimke/compose-ai-tools/issues/1320)) ([0c9df6d](https://github.com/yschimke/compose-ai-tools/commit/0c9df6debebd1eccbb70125ea2d80edd5c053f13))
* **daemon-desktop:** make orientation-override swap idempotent ([#1294](https://github.com/yschimke/compose-ai-tools/issues/1294)) ([eba71ed](https://github.com/yschimke/compose-ai-tools/commit/eba71edb3586cf31aed87b8db1590279d76de9d9))
* **interactive:** map NumpadComma to KEYCODE_NUMPAD_COMMA (159) ([#1295](https://github.com/yschimke/compose-ai-tools/issues/1295)) ([b04cc5f](https://github.com/yschimke/compose-ai-tools/commit/b04cc5febee95bac6f7bc0c932a16a2c58334fb1))
* **renderer-android:** paint a uiMode-aware surface behind @Notificat… ([#1274](https://github.com/yschimke/compose-ai-tools/issues/1274)) ([e4e2091](https://github.com/yschimke/compose-ai-tools/commit/e4e2091d6cb33f7295a1b85daf5f96a1512fe204))
* **vscode-extension:** clear Controls flag on plain-toggle deactivate + follow-focus teardown ([#1285](https://github.com/yschimke/compose-ai-tools/issues/1285)) ([e4b74c8](https://github.com/yschimke/compose-ai-tools/commit/e4b74c8a85e8f7b32b53b077e45cc93410b9bf1a))
* **vscode:** gate per-card touch + keyboard toggles on the new data-extension descriptors ([#1315](https://github.com/yschimke/compose-ai-tools/issues/1315)) ([ec9dce0](https://github.com/yschimke/compose-ai-tools/commit/ec9dce01fd7b8c77782adb7634203d12e41e7508))


### Code Refactoring

* **contrib:** Phase C cutover — non-Gradle code moves to compose-ai-contrib ([#1318](https://github.com/yschimke/compose-ai-tools/issues/1318)) ([74e8ea3](https://github.com/yschimke/compose-ai-tools/commit/74e8ea3699a0aa3fe70b10b9d593ed48a5dd207a))
* remove the legacy ImageProcessor seam ([#1286](https://github.com/yschimke/compose-ai-tools/issues/1286)) ([b80d1d7](https://github.com/yschimke/compose-ai-tools/commit/b80d1d70d6374ba27dcf9d7206727e805d1d8f20))

## [0.10.19](https://github.com/yschimke/compose-ai-tools/compare/v0.10.18...v0.10.19) (2026-05-19)


### Features

* add Bazel sample for resources discovery ([#1256](https://github.com/yschimke/compose-ai-tools/issues/1256)) ([842a53d](https://github.com/yschimke/compose-ai-tools/commit/842a53da54cfa8a6622d217ccb553d7eabbf0f4a))
* add notification preview composable and CI workflow ([#1259](https://github.com/yschimke/compose-ai-tools/issues/1259)) ([ae36685](https://github.com/yschimke/compose-ai-tools/commit/ae36685d2210ced2cde5d5d73791a315959ecb48))
* add notification preview support ([#1255](https://github.com/yschimke/compose-ai-tools/issues/1255)) ([d4e2f41](https://github.com/yschimke/compose-ai-tools/commit/d4e2f4130e409d3daaffd619fb95b53fedd30c37))
* add NotificationStyleGallery with messaging, inbox, and actions previews ([#1263](https://github.com/yschimke/compose-ai-tools/issues/1263)) ([0b832fb](https://github.com/yschimke/compose-ai-tools/commit/0b832fb35a37ba6727069bd1814cbfba335bf67c))
* **ci:** add Robolectric snapshot probe cells to SDK matrix ([#1260](https://github.com/yschimke/compose-ai-tools/issues/1260)) ([591d686](https://github.com/yschimke/compose-ai-tools/commit/591d6864fd12dd61e8406cac852381636ff5d976))
* **ci:** add SDK compatibility matrix workflow + docs ([#1258](https://github.com/yschimke/compose-ai-tools/issues/1258)) ([d423fe4](https://github.com/yschimke/compose-ai-tools/commit/d423fe4d31a8fa1b0a679b3c5645b59909f98d6a))


### Bug Fixes

* **ci:** point SDK matrix snapshot probe at the new Sonatype Central URL ([#1267](https://github.com/yschimke/compose-ai-tools/issues/1267)) ([a66afc0](https://github.com/yschimke/compose-ai-tools/commit/a66afc058754b96a7eb8728dd1a14fac91cca72d))
* **ci:** wire SDK matrix JDK axis through toolchain + surface per-cell failure reasons ([#1265](https://github.com/yschimke/compose-ai-tools/issues/1265)) ([23de5bc](https://github.com/yschimke/compose-ai-tools/commit/23de5bc7c07b327d89d28da5859e5a954e70da3f))
* **gradle-plugin:** auto-detect Robolectric SDK from consumer compileSdk ([#1254](https://github.com/yschimke/compose-ai-tools/issues/1254)) ([8318c94](https://github.com/yschimke/compose-ai-tools/commit/8318c941da974646e40b3a5b189539253eb98507))
* restore default plugin repos when seeding mavenLocal ([#1261](https://github.com/yschimke/compose-ai-tools/issues/1261)) ([74f9530](https://github.com/yschimke/compose-ai-tools/commit/74f95301100c90a762afa26a3d6ea6aa1431ca39))

## [0.10.18](https://github.com/yschimke/compose-ai-tools/compare/v0.10.17...v0.10.18) (2026-05-18)


### Bug Fixes

* **daemon:** use className= in ShadowAmbientLifecycleObserver @Implements ([#1247](https://github.com/yschimke/compose-ai-tools/issues/1247)) ([955546c](https://github.com/yschimke/compose-ai-tools/commit/955546c26816caba9a7839ac90dc5ae63e0ee97f))
* **gradle-plugin:** harden renderPreviews against missing android.jar ([#1243](https://github.com/yschimke/compose-ai-tools/issues/1243)) ([#1245](https://github.com/yschimke/compose-ai-tools/issues/1245)) ([2f53ebd](https://github.com/yschimke/compose-ai-tools/commit/2f53ebd2f05741cc02193d6cad0ba1b17fb81419))
* scroll long/gif preview cards no longer show static base capture ([#1241](https://github.com/yschimke/compose-ai-tools/issues/1241)) ([ca74a28](https://github.com/yschimke/compose-ai-tools/commit/ca74a288f13e18756f663868dcdb2728d41e3d4c))
* **vscode-extension:** buffer daemon stderr across pipe chunk boundaries ([#1238](https://github.com/yschimke/compose-ai-tools/issues/1238)) ([521a51a](https://github.com/yschimke/compose-ai-tools/commit/521a51abc2ad40f01fb51dabde5b90a839e3887d))
* **vscode:** only restore focus mode on boot when the focused preview is still present ([#1240](https://github.com/yschimke/compose-ai-tools/issues/1240)) ([20018fc](https://github.com/yschimke/compose-ai-tools/commit/20018fcb078e04714dd438c510b6a117313134ac))

## [0.10.17](https://github.com/yschimke/compose-ai-tools/compare/v0.10.16...v0.10.17) (2026-05-18)


### Features

* add bundle viewer panel for preview bundles ([#1213](https://github.com/yschimke/compose-ai-tools/issues/1213)) ([3234934](https://github.com/yschimke/compose-ai-tools/commit/32349345f5ffe7b615ec49615a49bd3889bad9cb))
* add data extension progress tracking and doctor report ([#1197](https://github.com/yschimke/compose-ai-tools/issues/1197)) ([2e35236](https://github.com/yschimke/compose-ai-tools/commit/2e3523603c66ba012c533e576364c50e1c87ea3b))
* add early-feature preview bundle export ([#1196](https://github.com/yschimke/compose-ai-tools/issues/1196)) ([76b9a45](https://github.com/yschimke/compose-ai-tools/commit/76b9a455a7cfd11f39e86b2638646cc79a96fe85))
* add keyboard and rotary scroll input support to interactive mode ([#1212](https://github.com/yschimke/compose-ai-tools/issues/1212)) ([ede5ef7](https://github.com/yschimke/compose-ai-tools/commit/ede5ef786df65a3bc967f19c32f6a07e513d6d84))
* add live-mode streaming support to bundle viewer ([#1216](https://github.com/yschimke/compose-ai-tools/issues/1216)) ([dcf5f80](https://github.com/yschimke/compose-ai-tools/commit/dcf5f80536459d85e6ecebcce74429ba0d31b4da))
* **daemon-desktop:** advertise fonts/used and displayfilter on desktop ([#1201](https://github.com/yschimke/compose-ai-tools/issues/1201)) ([#1209](https://github.com/yschimke/compose-ai-tools/issues/1209)) ([3c2056f](https://github.com/yschimke/compose-ai-tools/commit/3c2056f4388d8e31517043f6975857496d7b826f))
* gate history surface behind post-1.0 feature flag ([#1220](https://github.com/yschimke/compose-ai-tools/issues/1220)) ([f741de6](https://github.com/yschimke/compose-ai-tools/commit/f741de6481b1eaf7ea8ee7f4fa05af87e1ed58fe))
* implement compose/recomposition observer for Android interactive sessions ([#1211](https://github.com/yschimke/compose-ai-tools/issues/1211)) ([6732397](https://github.com/yschimke/compose-ai-tools/commit/6732397e0d8c9102e25563fddf9c9ea02394c52e))
* **vscode-extension:** pull current branch before F5 build ([#1199](https://github.com/yschimke/compose-ai-tools/issues/1199)) ([d74fb35](https://github.com/yschimke/compose-ai-tools/commit/d74fb35bed0ee4793f5e73b6bb3784c7b7738686))
* **vscode:** show merged child text in a11y legend, render table as merge-aware tree ([#1190](https://github.com/yschimke/compose-ai-tools/issues/1190)) ([017c826](https://github.com/yschimke/compose-ai-tools/commit/017c8264b198834ce39a3d6455c8c45f8fc2003b))
* **vscode:** wire recording through the per-tab bundle daemon ([#1219](https://github.com/yschimke/compose-ai-tools/issues/1219)) ([27fcbb5](https://github.com/yschimke/compose-ai-tools/commit/27fcbb5d983c66aad79df3841a68ea66f595c186))


### Bug Fixes

* **daemon-android:** plug recomposition bridge leaks on session shutdown ([#1215](https://github.com/yschimke/compose-ai-tools/issues/1215)) ([4dee1f9](https://github.com/yschimke/compose-ai-tools/commit/4dee1f985f3787f1fd7f94f996fd3ff597ec7472))
* **daemon-harness:** propagate composeai.history.enabled to spawned daemons ([#1222](https://github.com/yschimke/compose-ai-tools/issues/1222)) ([8beea39](https://github.com/yschimke/compose-ai-tools/commit/8beea3954d6025989874fea961e886dac64b0fcb))
* **daemon:** survive missing connector classes on launch classpath ([#1236](https://github.com/yschimke/compose-ai-tools/issues/1236)) ([0fc1bbc](https://github.com/yschimke/compose-ai-tools/commit/0fc1bbc6db634763a0be0fa54cb38ffcc5c47eb9))
* **deps:** update gradle minor/patch ([#1233](https://github.com/yschimke/compose-ai-tools/issues/1233)) ([265eb19](https://github.com/yschimke/compose-ai-tools/commit/265eb1921e263a48757679e3ede6bf1b91ee4ed2))
* guard daemon readiness check against uninitialized liveState ([#1195](https://github.com/yschimke/compose-ai-tools/issues/1195)) ([9dbf945](https://github.com/yschimke/compose-ai-tools/commit/9dbf945255c7ee634016fe4953b287cd58d3d6b3))
* rename annotated overlays to prevent collisions in flat output ([#1198](https://github.com/yschimke/compose-ai-tools/issues/1198)) ([038eb03](https://github.com/yschimke/compose-ai-tools/commit/038eb03135f33691f454cd886886afa6ec31c0ae))
* **vscode-extension:** drain pending data/subscribe before warm-up render ([#1192](https://github.com/yschimke/compose-ai-tools/issues/1192)) ([7e5619c](https://github.com/yschimke/compose-ai-tools/commit/7e5619cd4c132086d618493ace31b5127a6e8923))
* **vscode-extension:** make Theming swatches visible and previewable ([#1193](https://github.com/yschimke/compose-ai-tools/issues/1193)) ([23c9e47](https://github.com/yschimke/compose-ai-tools/commit/23c9e47f5063c82c719ae6f37da771f82e5c34dd))
* **vscode-extension:** tighten quiet/normal log filtering ([#1189](https://github.com/yschimke/compose-ai-tools/issues/1189)) ([f374dc9](https://github.com/yschimke/compose-ai-tools/commit/f374dc9ecd71e8fb2524aa82f6a49b16057032d4))
* **vscode-preview:** absorb harness AA jitter with pixelmatch ([#1194](https://github.com/yschimke/compose-ai-tools/issues/1194)) ([2cdff46](https://github.com/yschimke/compose-ai-tools/commit/2cdff46e59992da0c62087feac7d5d29d66beb05))

## [0.10.16](https://github.com/yschimke/compose-ai-tools/compare/v0.10.15...v0.10.16) (2026-05-16)


### Features

* anchor bundle chip bar to panel footer ([#1174](https://github.com/yschimke/compose-ai-tools/issues/1174)) ([9f3916c](https://github.com/yschimke/compose-ai-tools/commit/9f3916c72ea7d6afb376426439930b9ac581a1e7))
* batch data extension subscriptions to fix partial bundle data ([#1175](https://github.com/yschimke/compose-ai-tools/issues/1175)) ([d45d7e0](https://github.com/yschimke/compose-ai-tools/commit/d45d7e0875f0fb7278b349520a113d8dc3884dd1))
* **daemon/android:** advertise compose/recomposition kind via a stub registry ([#1186](https://github.com/yschimke/compose-ai-tools/issues/1186)) ([12fefd2](https://github.com/yschimke/compose-ai-tools/commit/12fefd22eb098fe17a167a74dd264b727b7ebc39))
* **daemon/android:** advertise compose/recomposition kind via a stub registry ([#1188](https://github.com/yschimke/compose-ai-tools/issues/1188)) ([549d54d](https://github.com/yschimke/compose-ai-tools/commit/549d54d51845689d09627856ca7fd8f914c25c01))


### Bug Fixes

* align JSON export shape with daemon wire format ([#1178](https://github.com/yschimke/compose-ai-tools/issues/1178)) ([e61967f](https://github.com/yschimke/compose-ai-tools/commit/e61967fa9e9551f127237ff5529038963e16c95b))
* detect pre-applied plugin via version catalog aliases ([#1183](https://github.com/yschimke/compose-ai-tools/issues/1183)) ([087d016](https://github.com/yschimke/compose-ai-tools/commit/087d01669dac5d02985e425054dc24e0b5480663))
* filter bare-status progress noise from Gradle output ([#1182](https://github.com/yschimke/compose-ai-tools/issues/1182)) ([ff8fb4e](https://github.com/yschimke/compose-ai-tools/commit/ff8fb4e230e1bcf1c41faa611b64d6e1d77d3973))
* gate panel data/subscribe by daemon-advertised kinds, use displayfilter/variants ([#1187](https://github.com/yschimke/compose-ai-tools/issues/1187)) ([dd049f4](https://github.com/yschimke/compose-ai-tools/commit/dd049f4a292bfce6d9ef78ae1d0bb7ffe0286250))
* use plain console output to prevent ANSI artifacts in logs ([#1177](https://github.com/yschimke/compose-ai-tools/issues/1177)) ([08680ee](https://github.com/yschimke/compose-ai-tools/commit/08680eec072d29de18d14364ba22416aca67b98a))
* **vscode-extension:** close the a11y-only race where caches stayed empty ([#1184](https://github.com/yschimke/compose-ai-tools/issues/1184)) ([f09d866](https://github.com/yschimke/compose-ai-tools/commit/f09d866a48cb7684c1a68f83cd76d5fc4b8ba63f))
* **vscode-extension:** snap chip activation back to default kinds when stored set is empty ([#1185](https://github.com/yschimke/compose-ai-tools/issues/1185)) ([66247e4](https://github.com/yschimke/compose-ai-tools/commit/66247e4b72f63da966ac87f4ce0b8a6ff59b6a44))
* **vscode-extension:** teach harness contract matcher about batched setDataExtensionEnabled ([#1181](https://github.com/yschimke/compose-ai-tools/issues/1181)) ([97cb25d](https://github.com/yschimke/compose-ai-tools/commit/97cb25d9f91d3850292bf0f6a9d9f7fa08a59c02))

## [0.10.15](https://github.com/yschimke/compose-ai-tools/compare/v0.10.14...v0.10.15) (2026-05-16)


### Features

* add a11y-wear fixture and improve legend layout ([#1169](https://github.com/yschimke/compose-ai-tools/issues/1169)) ([733a55b](https://github.com/yschimke/compose-ai-tools/commit/733a55b35b9b5a321e85caef61692d26b5d99006))
* add plugin pre-application detection and warning ([#1171](https://github.com/yschimke/compose-ai-tools/issues/1171)) ([5850bfa](https://github.com/yschimke/compose-ai-tools/commit/5850bfaa865bf3859849c03ba43b4ac775c4ad6d))
* **bundle-viewer:** single-window desktop app that opens & renders bundles live ([#1165](https://github.com/yschimke/compose-ai-tools/issues/1165)) ([74a3064](https://github.com/yschimke/compose-ai-tools/commit/74a3064a41bcfaedf1b1e5b05b9a0666b81fe4aa))
* **cli:** bundle render — re-render a packed .png outside any Gradle project ([#1162](https://github.com/yschimke/compose-ai-tools/issues/1162)) ([feea3f4](https://github.com/yschimke/compose-ai-tools/commit/feea3f41c3dec3922b25fa80ced904533fe0be2c))
* **cli:** bundle render — re-render a packed .png outside any Gradle project ([#1164](https://github.com/yschimke/compose-ai-tools/issues/1164)) ([caaea9e](https://github.com/yschimke/compose-ai-tools/commit/caaea9eab8d0b43b848083afc8a50619f957cb5f))
* **release:** ship the bundle viewer alongside the CLI and MCP ([#1167](https://github.com/yschimke/compose-ai-tools/issues/1167)) ([775ac1b](https://github.com/yschimke/compose-ai-tools/commit/775ac1b08564a7dd8f9dbcd1af90528dc756f464))


### Bug Fixes

* dedupe concurrent discoverPreviews and spare critical tasks from cancellation ([#1170](https://github.com/yschimke/compose-ai-tools/issues/1170)) ([11331ba](https://github.com/yschimke/compose-ai-tools/commit/11331ba15a11bdb1f78f933f1833a1a19aa7a2ee))
* treat missing `merged` field as true in accessibility nodes ([#1173](https://github.com/yschimke/compose-ai-tools/issues/1173)) ([519f2dc](https://github.com/yschimke/compose-ai-tools/commit/519f2dca9be10bc3b031031252e06c7853e81665))

## [0.10.14](https://github.com/yschimke/compose-ai-tools/compare/v0.10.13...v0.10.14) (2026-05-15)


### Features

* add portable preview bundle support (PNG+ZIP polyglot) ([#1159](https://github.com/yschimke/compose-ai-tools/issues/1159)) ([e575cc1](https://github.com/yschimke/compose-ai-tools/commit/e575cc1fa7497a09610677a35b5b46d2da3d3dca))


### Bug Fixes

* inject compose-foundation to fix tile preview rendering ([#1161](https://github.com/yschimke/compose-ai-tools/issues/1161)) ([a2992a1](https://github.com/yschimke/compose-ai-tools/commit/a2992a16542d20b64dce7f90892cb015365c7338))
* suppress JDK 24+ restricted method warnings from Gradle Tooling API ([#1158](https://github.com/yschimke/compose-ai-tools/issues/1158)) ([5e1b9c3](https://github.com/yschimke/compose-ai-tools/commit/5e1b9c3577bea9bc9ea7db799d24c8b34c918ff3))

## [0.10.13](https://github.com/yschimke/compose-ai-tools/compare/v0.10.12...v0.10.13) (2026-05-15)


### Features

* add Fish shell completions for compose-preview CLI ([#1156](https://github.com/yschimke/compose-ai-tools/issues/1156)) ([8516421](https://github.com/yschimke/compose-ai-tools/commit/8516421e21c3a6f3395c115ef77d4bef9aa513c9))
* **cli:** auto-inject the preview plugin via --init-script ([#1110](https://github.com/yschimke/compose-ai-tools/issues/1110)) ([f53f0a2](https://github.com/yschimke/compose-ai-tools/commit/f53f0a2258aac612a2b160114382d4fe8893b7f9))
* enable a11y extension in daemon render sessions ([#1136](https://github.com/yschimke/compose-ai-tools/issues/1136)) ([2a8618c](https://github.com/yschimke/compose-ai-tools/commit/2a8618ce6c341ac7d7474009074826982fddd698))
* **mcp:** expose RenderSession view on SupervisedDaemon ([#1147](https://github.com/yschimke/compose-ai-tools/issues/1147)) ([619aaee](https://github.com/yschimke/compose-ai-tools/commit/619aaee7dbf0af4e77f6a8b5116a757917e3b9d9))
* **render-session:** in-process Compose Desktop backend ([#1141](https://github.com/yschimke/compose-ai-tools/issues/1141)) ([547de0c](https://github.com/yschimke/compose-ai-tools/commit/547de0ccf571a001d3fb15ca10ec9bcb9e7a5dca))
* **render-session:** supported library for driving render sessions ([#1133](https://github.com/yschimke/compose-ai-tools/issues/1133)) ([f9f138f](https://github.com/yschimke/compose-ai-tools/commit/f9f138ff72ced15997c26f1a5c79db569ef4b3c6))
* **vscode-extension:** add a11y-findings preview-harness fixture ([#1131](https://github.com/yschimke/compose-ai-tools/issues/1131)) ([8c5e329](https://github.com/yschimke/compose-ai-tools/commit/8c5e329fc4ca8581a001364478e8be154e5bba2f))
* **vscode-extension:** add headless preview-harness for design iteration ([#1129](https://github.com/yschimke/compose-ai-tools/issues/1129)) ([d5b17a2](https://github.com/yschimke/compose-ai-tools/commit/d5b17a2e37714a65b13a2330f8ef4fcfed6df964))
* **vscode-extension:** adopt bundle-legend in Inspection / Text / History bundles ([#1142](https://github.com/yschimke/compose-ai-tools/issues/1142)) ([c013afc](https://github.com/yschimke/compose-ai-tools/commit/c013afce625e08558199a9d271d7765acdc1bf7b))
* **vscode-extension:** bridge a11y chip subscription to Gradle render ([#1117](https://github.com/yschimke/compose-ai-tools/issues/1117)) ([bf78bf1](https://github.com/yschimke/compose-ai-tools/commit/bf78bf12a921ccaee4bd5972793eaaa747c47f1b))
* **vscode-extension:** generic bundle-legend panel beside the focused preview ([#1130](https://github.com/yschimke/compose-ai-tools/issues/1130)) ([c5db992](https://github.com/yschimke/compose-ai-tools/commit/c5db992a75e3cf54e30e6631f95dc8a9ab1068fa))
* **vscode-extension:** render a11y/touchTargets in the Accessibility bundle tab ([#1128](https://github.com/yschimke/compose-ai-tools/issues/1128)) ([89656d1](https://github.com/yschimke/compose-ai-tools/commit/89656d1c43d264a283a4f2c491b96f865aa087cf))
* **vscode-extension:** row-click detail for Text and Inspection bundles ([#1148](https://github.com/yschimke/compose-ai-tools/issues/1148)) ([563e598](https://github.com/yschimke/compose-ai-tools/commit/563e598ae0c4be27ab4bcac075806db6149317be))
* **vscode-extension:** row-click detail for the History diff bundle ([#1149](https://github.com/yschimke/compose-ai-tools/issues/1149)) ([e33be16](https://github.com/yschimke/compose-ai-tools/commit/e33be1683a0bc739f633313344640b55edc5aaf3))
* **vscode-extension:** row-click detail panel for the Accessibility bundle ([#1138](https://github.com/yschimke/compose-ai-tools/issues/1138)) ([396402c](https://github.com/yschimke/compose-ai-tools/commit/396402cd08ad6310987b12493516af7cdc1fb919))
* **vscode-extension:** tree-indent unmerged a11y rows ([#1140](https://github.com/yschimke/compose-ai-tools/issues/1140)) ([acdfe70](https://github.com/yschimke/compose-ai-tools/commit/acdfe7010f57a56b089b010dea8ca53fadf47a6c))
* **vscode-extension:** typed event bus for webview CustomEvents ([#1119](https://github.com/yschimke/compose-ai-tools/issues/1119)) ([f048b98](https://github.com/yschimke/compose-ai-tools/commit/f048b98733769848ada58995ad547751ce2bb138))


### Bug Fixes

* **ci:** drive a11y-report action via compose-preview a11y ([#1137](https://github.com/yschimke/compose-ai-tools/issues/1137)) ([248d734](https://github.com/yschimke/compose-ai-tools/commit/248d73451735c31d7b33fcc7fcd8049268525f2f))
* **daemon:** route TILE-kind previews through TilePreviewComposable ([#1120](https://github.com/yschimke/compose-ai-tools/issues/1120)) ([e34f8fd](https://github.com/yschimke/compose-ai-tools/commit/e34f8fd1a0a3bccec0d00728fd94736f5c6563a3))
* **gradle-plugin:** inject compose-ui floor on main variant for tile-only consumers ([#1134](https://github.com/yschimke/compose-ai-tools/issues/1134)) ([8dc5173](https://github.com/yschimke/compose-ai-tools/commit/8dc517315c027074425f5d664194519a7545da33))
* **vscode-extension:** guard reflectLegendActiveTab against focusController TDZ ([#1135](https://github.com/yschimke/compose-ai-tools/issues/1135)) ([1082b28](https://github.com/yschimke/compose-ai-tools/commit/1082b2879058f9cdea388fef24390b0fdc0146fb))
* **vscode-extension:** hide data tabs outside focus mode and drop the More tab ([#1114](https://github.com/yschimke/compose-ai-tools/issues/1114)) ([6a37ea7](https://github.com/yschimke/compose-ai-tools/commit/6a37ea706ec8e0e5280b97c5016e33f58de6521b))
* **vscode-extension:** keep last image on minimal-mode save and add apply-plugin link ([#1112](https://github.com/yschimke/compose-ai-tools/issues/1112)) ([d7d001f](https://github.com/yschimke/compose-ai-tools/commit/d7d001f71af1cc31eed18f42090aa23474d94e19))
* **vscode-extension:** show bundle labels next to chip icons ([#1115](https://github.com/yschimke/compose-ai-tools/issues/1115)) ([8277171](https://github.com/yschimke/compose-ai-tools/commit/8277171d1b334ec99fe6b0aa1e454003fcf3aa50))
* **vscode-extension:** silence expected createImageBitmap noise in the stream painter (closes [#1125](https://github.com/yschimke/compose-ai-tools/issues/1125)) ([#1152](https://github.com/yschimke/compose-ai-tools/issues/1152)) ([20286fc](https://github.com/yschimke/compose-ai-tools/commit/20286fcf577660788c87f108b63683b5c4bcb591))
* **vscode-extension:** swap minimal→full backend in place when auto-inject reveals the plugin ([#1116](https://github.com/yschimke/compose-ai-tools/issues/1116)) ([05164d3](https://github.com/yschimke/compose-ai-tools/commit/05164d34dbe6e7f129717ae4f8c0a6dcbedeca87))
* **vscode-extension:** swap minimal→full backend in place when auto-inject reveals the plugin ([#1118](https://github.com/yschimke/compose-ai-tools/issues/1118)) ([26f1270](https://github.com/yschimke/compose-ai-tools/commit/26f1270567a031e4cd9797d854ee90a097f7a8eb))
* **vscode-extension:** wire Resources bundle, gate bundle UI on earlyFeatures, satisfy webview CSP ([#1124](https://github.com/yschimke/compose-ai-tools/issues/1124)) ([54e7b3c](https://github.com/yschimke/compose-ai-tools/commit/54e7b3c0e0fe9c88c4e7a9e9e3d9f3b0584ffa84))

## [0.10.12](https://github.com/yschimke/compose-ai-tools/compare/v0.10.11...v0.10.12) (2026-05-14)


### Bug Fixes

* **ci:** drop fetched agent-audit script into expected 3-deep path ([#1107](https://github.com/yschimke/compose-ai-tools/issues/1107)) ([dec1537](https://github.com/yschimke/compose-ai-tools/commit/dec1537a36b825eab7b84a78dd0225e182cb47df))
* **vscode-extension:** auto mode no longer starts daemon when the plugin isn't applied ([#1109](https://github.com/yschimke/compose-ai-tools/issues/1109)) ([e2ed6c1](https://github.com/yschimke/compose-ai-tools/commit/e2ed6c15a5fb96199d42ef2ccb9e7ed74b107e58))
* **vscode-extension:** surface refresh and hide extensions UI in minimal mode ([#1106](https://github.com/yschimke/compose-ai-tools/issues/1106)) ([167b611](https://github.com/yschimke/compose-ai-tools/commit/167b61169c65830a1b76308304bbc9e442259b7c))

## [0.10.11](https://github.com/yschimke/compose-ai-tools/compare/v0.10.10...v0.10.11) (2026-05-14)


### Features

* add minimal mode for gradle-only preview rendering ([#1073](https://github.com/yschimke/compose-ai-tools/issues/1073)) ([e81e2c3](https://github.com/yschimke/compose-ai-tools/commit/e81e2c37f939a7120727d2ad6a931aa37371983a))
* **cli:** declarative `compose-preview profile <path.json>` command ([#1085](https://github.com/yschimke/compose-ai-tools/issues/1085)) ([d02acb7](https://github.com/yschimke/compose-ai-tools/commit/d02acb7b8a2dd24b0f9112c7b2e164fa9c1b48c5))
* **cli:** doctor --daemon spawns each module's daemon to verify it starts ([#1072](https://github.com/yschimke/compose-ai-tools/issues/1072)) ([77833ee](https://github.com/yschimke/compose-ai-tools/commit/77833ee45b5610eb403781a361499909dac661b1))
* make a11y (accessibility) opt-in instead of always-on ([#1074](https://github.com/yschimke/compose-ai-tools/issues/1074)) ([d10a75b](https://github.com/yschimke/compose-ai-tools/commit/d10a75b58f56353f62f6fa6fbcd0225d1ab87b97))
* move skills + install.sh to yschimke/skills ([#1101](https://github.com/yschimke/compose-ai-tools/issues/1101)) ([e1f05bc](https://github.com/yschimke/compose-ai-tools/commit/e1f05bcf1a2ec89409a8b069b86aed0120d69fae))
* **vscode-extension:** …More tab for disabled bundles ([#1095](https://github.com/yschimke/compose-ai-tools/issues/1095)) ([71f3b73](https://github.com/yschimke/compose-ai-tools/commit/71f3b739765d849f103fb5dfdfd7a6062f3f09d3))
* **vscode-extension:** A11y bundle paints overlay via cardBundleOverlay ([#1087](https://github.com/yschimke/compose-ai-tools/issues/1087)) ([58e69f6](https://github.com/yschimke/compose-ai-tools/commit/58e69f628c7e8e7a6410fb602be6ddcc651bdbce))
* **vscode-extension:** add 'Configure…' expander to bundle tab bodies ([#1069](https://github.com/yschimke/compose-ai-tools/issues/1069)) ([9d0bcec](https://github.com/yschimke/compose-ai-tools/commit/9d0bcec07300cdd35ca06f43f74930d041490f16))
* **vscode-extension:** bundle 'Configure…' expander for per-kind overrides ([#1075](https://github.com/yschimke/compose-ai-tools/issues/1075)) ([f4fcc45](https://github.com/yschimke/compose-ai-tools/commit/f4fcc4524618955b0d37947663e801dd87a3a944))
* **vscode-extension:** consume v2 dataExtensionReports manifest map ([#1091](https://github.com/yschimke/compose-ai-tools/issues/1091)) ([9f18cc7](https://github.com/yschimke/compose-ai-tools/commit/9f18cc77016cebd471b0623ca6c0f89a88ef1a06))
* **vscode-extension:** data-URI font preview in Text bundle ([#1102](https://github.com/yschimke/compose-ai-tools/issues/1102)) ([ded6694](https://github.com/yschimke/compose-ai-tools/commit/ded6694e8597eadfa0362c29369b0542ebb8084a))
* **vscode-extension:** Inspection bundle paints node bounds via cardBundleOverlay ([#1097](https://github.com/yschimke/compose-ai-tools/issues/1097)) ([946b658](https://github.com/yschimke/compose-ai-tools/commit/946b658f8d026aaf16f5f1e0ea1022dbd4e667fa))
* **vscode-extension:** misc bundles — display, watch, history-diff, errors ([#1078](https://github.com/yschimke/compose-ai-tools/issues/1078)) ([cf98f1f](https://github.com/yschimke/compose-ai-tools/commit/cf98f1f9b755f7f9cd786a3a016c1d92cea31525))
* **vscode-extension:** one-click Perfetto handoff — copy trace and open ui.perfetto.dev ([#1100](https://github.com/yschimke/compose-ai-tools/issues/1100)) ([6ecc38b](https://github.com/yschimke/compose-ai-tools/commit/6ecc38b4e18e59bae10888034dc20936e1e2d9ec))
* **vscode-extension:** paint bundle overlays on every visible card in grid mode ([#1096](https://github.com/yschimke/compose-ai-tools/issues/1096)) ([ddaac1b](https://github.com/yschimke/compose-ai-tools/commit/ddaac1b51c3817ce556881fc8eb8b7a384e04f87))
* **vscode-extension:** paint history-diff overlay on focused card ([#1086](https://github.com/yschimke/compose-ai-tools/issues/1086)) ([e644094](https://github.com/yschimke/compose-ai-tools/commit/e644094618bc9d7c4030d37c3ee18abe546c02bd))
* **vscode-extension:** performance bundle — migrate recomposition + render/trace + perfetto ([#1079](https://github.com/yschimke/compose-ai-tools/issues/1079)) ([f80bba9](https://github.com/yschimke/compose-ai-tools/commit/f80bba98de4cd6ca804e5d18f2562dce13ca8e14))
* **vscode-extension:** Text bundle paints overflow boxes via cardBundleOverlay ([#1093](https://github.com/yschimke/compose-ai-tools/issues/1093)) ([084f11e](https://github.com/yschimke/compose-ai-tools/commit/084f11ebea1ef85c41a418e72d4857fe674c1228))
* **vscode-extension:** text/i18n bundle — fonts (google) + drawn text + translations ([#1081](https://github.com/yschimke/compose-ai-tools/issues/1081)) ([d92fd0b](https://github.com/yschimke/compose-ai-tools/commit/d92fd0b6d8ed2b7f9e84efd3435886ed524a4f81))
* **vscode-extension:** theming bundle — compose/theme tokens + wallpaper derived scheme ([#1077](https://github.com/yschimke/compose-ai-tools/issues/1077)) ([e9bf9e6](https://github.com/yschimke/compose-ai-tools/commit/e9bf9e6188a602a13d6acb76e78c93eca8c5dc71))


### Bug Fixes

* revert FontUsedEntry.provider field to unbreak runtime classpath ([#1089](https://github.com/yschimke/compose-ai-tools/issues/1089)) ([08a8d39](https://github.com/yschimke/compose-ai-tools/commit/08a8d39ddce71d23a29592a41cb237380ef3c542))
* **vscode-extension:** hide data-extensions chip bar outside focus mode ([#1090](https://github.com/yschimke/compose-ai-tools/issues/1090)) ([24939ad](https://github.com/yschimke/compose-ai-tools/commit/24939adc665dc32f41c6e04de872784fca625124))
* **vscode-extension:** perf bundle review followups from [#1079](https://github.com/yschimke/compose-ai-tools/issues/1079) (Perfetto JSON + stale sections) ([#1080](https://github.com/yschimke/compose-ai-tools/issues/1080)) ([6b483ec](https://github.com/yschimke/compose-ai-tools/commit/6b483ec161d117caf6d3d95087e81d247ec49759))

## [0.10.10](https://github.com/yschimke/compose-ai-tools/compare/v0.10.9...v0.10.10) (2026-05-13)


### Features

* add compose/recomposition and render/trace presenters ([#1063](https://github.com/yschimke/compose-ai-tools/issues/1063)) ([fd9527b](https://github.com/yschimke/compose-ai-tools/commit/fd9527b4a6fc5b1612cd4c536c603e4a0131b36b))
* add hierarchy legend with per-node color swatches ([#1062](https://github.com/yschimke/compose-ai-tools/issues/1062)) ([f24e7f2](https://github.com/yschimke/compose-ai-tools/commit/f24e7f2aa0119d97ea4caf04804b733026441883))
* **vscode-extension:** inspection bundle presenters (semantics, layout, uia) ([#1068](https://github.com/yschimke/compose-ai-tools/issues/1068)) ([0d6b3d9](https://github.com/yschimke/compose-ai-tools/commit/0d6b3d93a72dd36638d2b338a5a08687256c2055))
* **vscode-extension:** resources/used table with jump-to-resource-file ([#1066](https://github.com/yschimke/compose-ai-tools/issues/1066)) ([df3af63](https://github.com/yschimke/compose-ai-tools/commit/df3af634210c08a1ff399af740eacf45e9b3ccd8))

## [0.10.9](https://github.com/yschimke/compose-ai-tools/compare/v0.10.8...v0.10.9) (2026-05-13)


### Features

* **a11y:** subscription-driven a11y data products + protocol + UX fixes ([#1007](https://github.com/yschimke/compose-ai-tools/issues/1007)) ([c819a8f](https://github.com/yschimke/compose-ai-tools/commit/c819a8f075c79260328bd75ca5f812ca14246dc9))
* add diagnostic logging for data products flow ([#1050](https://github.com/yschimke/compose-ai-tools/issues/1050)) ([080edfd](https://github.com/yschimke/compose-ai-tools/commit/080edfdff9807bf20e45b076e9197fece787cf89))
* add shape-aware generic payload renderers for focus inspector ([#1045](https://github.com/yschimke/compose-ai-tools/issues/1045)) ([a5f0377](https://github.com/yschimke/compose-ai-tools/commit/a5f037737ce6e76f96e3dd073c05a9cd38ddae7e))
* add variant count chip to collapsed preview cards ([#1051](https://github.com/yschimke/compose-ai-tools/issues/1051)) ([8bd1762](https://github.com/yschimke/compose-ai-tools/commit/8bd1762e5445117a500173158c6647f00ab89bf7))
* **focus:** add @FocusedPreview(gif = true) and remove sample hack ([#1031](https://github.com/yschimke/compose-ai-tools/issues/1031)) ([f079dfd](https://github.com/yschimke/compose-ai-tools/commit/f079dfd3ab849b33b82e865bbfefd9dd22a056cd))
* generic fallback presenter and a11y/overlay PNG support ([#1044](https://github.com/yschimke/compose-ai-tools/issues/1044)) ([1a31551](https://github.com/yschimke/compose-ai-tools/commit/1a31551d2915dcd20131734d0378ca81387901ca))
* **install:** multi-JDK install + agent-aware paths, drop --yes gate ([#1029](https://github.com/yschimke/compose-ai-tools/issues/1029)) ([138f868](https://github.com/yschimke/compose-ai-tools/commit/138f868cc5df3acb2a7cb73be8e9c68559da6ac0))
* **vscode:** collapse @Preview variants by default, expand on filter ([#1028](https://github.com/yschimke/compose-ai-tools/issues/1028)) ([d42d85f](https://github.com/yschimke/compose-ai-tools/commit/d42d85f295351fde052115368de7f4479de083e5))


### Bug Fixes

* **discovery:** keep tile previews despite the unsupported-parameter gate ([#1036](https://github.com/yschimke/compose-ai-tools/issues/1036)) ([826786d](https://github.com/yschimke/compose-ai-tools/commit/826786d5567d004f76e0af1d4538ea84d0212362))
* pin androidx.activity to 1.10.0 for Robolectric compatibility ([#1041](https://github.com/yschimke/compose-ai-tools/issues/1041)) ([f296e60](https://github.com/yschimke/compose-ai-tools/commit/f296e604230af6f81050ad7b6ab5d714a251d531))
* reposition variant count chip to bottom-left ([#1053](https://github.com/yschimke/compose-ai-tools/issues/1053)) ([4c094ff](https://github.com/yschimke/compose-ai-tools/commit/4c094ff0ba6aaa042fe9515678d076705bcea06e))
* resolve renderer jars lazily to avoid configuration-time warnings ([#1040](https://github.com/yschimke/compose-ai-tools/issues/1040)) ([914b275](https://github.com/yschimke/compose-ai-tools/commit/914b275950397916396a28898730872b2ca13987))
* skip library class methods to reduce preview scan warnings ([#1042](https://github.com/yschimke/compose-ai-tools/issues/1042)) ([b2db7fb](https://github.com/yschimke/compose-ai-tools/commit/b2db7fbbec019f9b3f8fd5ab0a34a9eaac84ea43))
* switch to zero-code integration for compose-ai plugin in CI ([#1034](https://github.com/yschimke/compose-ai-tools/issues/1034)) ([1eed04f](https://github.com/yschimke/compose-ai-tools/commit/1eed04fa3129681db42400ba31d72c307fa2452f))
* **vscode-extension:** handle historyPruned + surface class-version errors ([#1049](https://github.com/yschimke/compose-ai-tools/issues/1049)) ([cd1a058](https://github.com/yschimke/compose-ai-tools/commit/cd1a0584a1024ad8fa5c4a4bde819e0f643d3889))

## [0.10.8](https://github.com/yschimke/compose-ai-tools/compare/v0.10.7...v0.10.8) (2026-05-09)


### Features

* add reusable AI PR review workflow and cloud image-size overrides ([#982](https://github.com/yschimke/compose-ai-tools/issues/982)) ([848351f](https://github.com/yschimke/compose-ai-tools/commit/848351f60d105711b08915b59723d6fdc3409543))


### Bug Fixes

* always advertise a11y data products ([#1003](https://github.com/yschimke/compose-ai-tools/issues/1003)) ([5730bb2](https://github.com/yschimke/compose-ai-tools/commit/5730bb20e58e0203a06f25183ff753de3277eac1))
* **build:** resolve Gradle lint warnings ([#992](https://github.com/yschimke/compose-ai-tools/issues/992)) ([1dcc321](https://github.com/yschimke/compose-ai-tools/commit/1dcc321fc9dddfbd150e273dba10330254899fb6))
* **ci:** use canonical action pins ([#995](https://github.com/yschimke/compose-ai-tools/issues/995)) ([42ed969](https://github.com/yschimke/compose-ai-tools/commit/42ed969e7220bd263f21052890e37de2a3d3072b))
* correct YAML indentation in codex review reusable workflow ([#983](https://github.com/yschimke/compose-ai-tools/issues/983)) ([5d6ae31](https://github.com/yschimke/compose-ai-tools/commit/5d6ae31a5e6aff484b836fe1e8e47b6fff4db13c))
* **plugin:** discover Compose previews with compiler params ([#994](https://github.com/yschimke/compose-ai-tools/issues/994)) ([6ebe735](https://github.com/yschimke/compose-ai-tools/commit/6ebe7354505c9042b4bde2864a00b6c9dde8bfe5))
* **plugin:** drop private @Preview methods at discovery with a warning ([#967](https://github.com/yschimke/compose-ai-tools/issues/967)) ([0790e35](https://github.com/yschimke/compose-ai-tools/commit/0790e35311b4c14947bcc2568025420488d05c64))
* sanitize preview name suffixes for render output paths ([#991](https://github.com/yschimke/compose-ai-tools/issues/991)) ([9bc472e](https://github.com/yschimke/compose-ai-tools/commit/9bc472e6b5309cc9de16884d014408c50766b10b))
* skip unsupported preview methods and add regression tests ([#984](https://github.com/yschimke/compose-ai-tools/issues/984)) ([0d6437e](https://github.com/yschimke/compose-ai-tools/commit/0d6437e71e3f7e13b95fb4c75576a625d65863b4))
* unblock preview review audit checks ([#988](https://github.com/yschimke/compose-ai-tools/issues/988)) ([3286082](https://github.com/yschimke/compose-ai-tools/commit/328608261cbe764140ed4440ce2e2ed34f027c7e))
* **vscode:** restore CI test jobs ([#993](https://github.com/yschimke/compose-ai-tools/issues/993)) ([099f485](https://github.com/yschimke/compose-ai-tools/commit/099f4859662e9996d95fe4da7f1fc7a9b15e86cd))
* **vscode:** scope focus-inspector data extensions per preview with placeholder + background fetch ([#969](https://github.com/yschimke/compose-ai-tools/issues/969)) ([9d71dbc](https://github.com/yschimke/compose-ai-tools/commit/9d71dbc52b13ef3e406b36edc3c87a498597312b))
* **vscode:** wire daemon data products into focus inspector reports ([#985](https://github.com/yschimke/compose-ai-tools/issues/985)) ([dd5098b](https://github.com/yschimke/compose-ai-tools/commit/dd5098b439e68c4dcc1b1f3452f99a6e38dbc43e))

## [0.10.7](https://github.com/yschimke/compose-ai-tools/compare/v0.10.6...v0.10.7) (2026-05-08)


### Bug Fixes

* **vscode:** coalesce identical concurrent refresh calls instead of aborting Gradle ([#963](https://github.com/yschimke/compose-ai-tools/issues/963)) ([ac58146](https://github.com/yschimke/compose-ai-tools/commit/ac581462c0244acab44b42ce4bf40c201783b1dd))
* **vscode:** suppress duplicate refresh logs and collapse blank-line gaps ([#961](https://github.com/yschimke/compose-ai-tools/issues/961)) ([58fdc57](https://github.com/yschimke/compose-ai-tools/commit/58fdc579b8f065b2644c095655c6de478a7128ce))

## [0.10.6](https://github.com/yschimke/compose-ai-tools/compare/v0.10.5...v0.10.6) (2026-05-08)


### Features

* emit display-filter variants from the gradle-plugin direct render path ([#958](https://github.com/yschimke/compose-ai-tools/issues/958)) ([901d58d](https://github.com/yschimke/compose-ai-tools/commit/901d58db8919b79fca5462f29e73eec7b0a2e649))
* **pseudolocale:** CMP Desktop layout-direction support ([#949](https://github.com/yschimke/compose-ai-tools/issues/949)) ([e98ff95](https://github.com/yschimke/compose-ai-tools/commit/e98ff95b7ffd308e59ca58d00f36680030c20752))


### Bug Fixes

* **gradle-plugin:** stop resolving runtime classpath at configuration time ([#952](https://github.com/yschimke/compose-ai-tools/issues/952)) ([e69cd31](https://github.com/yschimke/compose-ai-tools/commit/e69cd31e540004f5e6d01918b3d20aec287708d6))
* **pseudolocale:** preserve spans + plan locale-only overrides ([#953](https://github.com/yschimke/compose-ai-tools/issues/953)) ([35dba92](https://github.com/yschimke/compose-ai-tools/commit/35dba92ccb62e56087bfe20c2956efe43bafddf7))
* **pseudolocale:** snap paragraph-span boundaries when reattaching ([#955](https://github.com/yschimke/compose-ai-tools/issues/955)) ([06ad3cd](https://github.com/yschimke/compose-ai-tools/commit/06ad3cda534c0df84fa18124216cf6aebdfedfa9))
* **vscode:** detect plugin in Groovy build.gradle, not just .kts ([#944](https://github.com/yschimke/compose-ai-tools/issues/944)) ([24072a3](https://github.com/yschimke/compose-ai-tools/commit/24072a37e66f73ce613134df32907f7c37d132cb))
* **vscode:** follow symlinked subdirectories when walking for preview modules ([#951](https://github.com/yschimke/compose-ai-tools/issues/951)) ([0d89ab5](https://github.com/yschimke/compose-ai-tools/commit/0d89ab5a8f8340a25c5fa6b76ae4ea9113a9b07d))
* **vscode:** support modules whose projectDir != Gradle modulePath ([#948](https://github.com/yschimke/compose-ai-tools/issues/948)) ([fee3153](https://github.com/yschimke/compose-ai-tools/commit/fee3153045875d88cc739c794ace96a9ec8eb342))

## [0.10.5](https://github.com/yschimke/compose-ai-tools/compare/v0.10.4...v0.10.5) (2026-05-08)


### Bug Fixes

* **ci:** collect nested release artifacts via find instead of shallow glob ([#940](https://github.com/yschimke/compose-ai-tools/issues/940)) ([9096c44](https://github.com/yschimke/compose-ai-tools/commit/9096c44c7470caa5cc22fb78a349839ef0059f19))

## [0.10.4](https://github.com/yschimke/compose-ai-tools/compare/v0.10.3...v0.10.4) (2026-05-08)


### Bug Fixes

* trigger release ([#938](https://github.com/yschimke/compose-ai-tools/issues/938)) ([40b4f9c](https://github.com/yschimke/compose-ai-tools/commit/40b4f9c963074cd54c7d0f5f5586c70bd54aabf2))

## [0.10.3](https://github.com/yschimke/compose-ai-tools/compare/v0.10.2...v0.10.3) (2026-05-08)


### Features

* **mcp:** add enable_extensions tool + use it from agent-audit script ([#935](https://github.com/yschimke/compose-ai-tools/issues/935)) ([559251c](https://github.com/yschimke/compose-ai-tools/commit/559251c36c43d46aff88d3990213595af6ad517c))

## [0.10.2](https://github.com/yschimke/compose-ai-tools/compare/v0.10.1...v0.10.2) (2026-05-08)


### Features

* add `force` escape hatch to render_preview + CLI to replace `rm -rf build/classes/` ([#927](https://github.com/yschimke/compose-ai-tools/issues/927)) ([9aa5690](https://github.com/yschimke/compose-ai-tools/commit/9aa569016e4f066a3a66183b3e9ac6c20a7f6a7c))


### Bug Fixes

* **daemon:** gate Wear ambient connector on consumer classpath presence ([#933](https://github.com/yschimke/compose-ai-tools/issues/933)) ([e3a68c8](https://github.com/yschimke/compose-ai-tools/commit/e3a68c889959da1ddebc72f832c3973b51ad480a))
* **plugin:** pin ui-test-manifest / ui-test-junit4 to renderer floor for tile-only consumers ([#934](https://github.com/yschimke/compose-ai-tools/issues/934)) ([69dc703](https://github.com/yschimke/compose-ai-tools/commit/69dc703df875fc43ba9bae79df55c9087977d1d3))

## [0.10.1](https://github.com/yschimke/compose-ai-tools/compare/v0.10.0...v0.10.1) (2026-05-08)


### Features

* **daemon:** add navigation script-event extension (deep link, back, predictive back) ([#901](https://github.com/yschimke/compose-ai-tools/issues/901)) ([2c0585b](https://github.com/yschimke/compose-ai-tools/commit/2c0585b4c5f19a81c86b923b32df62117db248c5))
* **plugin:** move pixel-test wiring out of samples into composePreview { renderBeforeUnitTests } ([#904](https://github.com/yschimke/compose-ai-tools/issues/904)) ([37f2b95](https://github.com/yschimke/compose-ai-tools/commit/37f2b95a869d5c43608facdf08c00fb0ecbf48bc))
* **preview-annotations:** add @AmbientPreview to drive Wear ambient state in previews ([#914](https://github.com/yschimke/compose-ai-tools/issues/914)) ([9021ca6](https://github.com/yschimke/compose-ai-tools/commit/9021ca6f0c7cef4a481b1e232c1aba552b415ca4))
* **preview-annotations:** add @FocusedPreview to drive focus in previews ([#897](https://github.com/yschimke/compose-ai-tools/issues/897)) ([962ec74](https://github.com/yschimke/compose-ai-tools/commit/962ec747633f5a99c3ca5ed53ab804dc871a61e4))
* **preview-annotations:** add traverse + overlay to @FocusedPreview ([#899](https://github.com/yschimke/compose-ai-tools/issues/899)) ([cf69a4a](https://github.com/yschimke/compose-ai-tools/commit/cf69a4a025a7a3a7a1c5b384a8032bf6f73fdd3e))
* **uia:** typed unsupported-reason evidence for uia.* dispatches ([#874](https://github.com/yschimke/compose-ai-tools/issues/874)) ([#916](https://github.com/yschimke/compose-ai-tools/issues/916)) ([b4a8157](https://github.com/yschimke/compose-ai-tools/commit/b4a81576f26b2e32500510e871d23d7091639ab7))
* **vscode:** log edit→preview-update journey time ([#902](https://github.com/yschimke/compose-ai-tools/issues/902)) ([d564fe5](https://github.com/yschimke/compose-ai-tools/commit/d564fe520c37fd012b7693c6a088e332ae182b39))


### Bug Fixes

* **daemon:** propagate session-closed hook for proactive interactive cleanup ([#896](https://github.com/yschimke/compose-ai-tools/issues/896)) ([8a13f8b](https://github.com/yschimke/compose-ai-tools/commit/8a13f8b41a7b6090c6feef3aa3ca6287927525cb))
* **samples:** drive wear ambient previews via androidx AmbientMode ([#907](https://github.com/yschimke/compose-ai-tools/issues/907)) ([01860b6](https://github.com/yschimke/compose-ai-tools/commit/01860b6574260d683d1bc29d8d8cbd0451c12be0))

## [0.10.0](https://github.com/yschimke/compose-ai-tools/compare/v0.9.3...v0.10.0) (2026-05-07)


### ⚠ BREAKING CHANGES

* **daemon:** gate history/diff behind experimental sysprop for 1.0 ([#875](https://github.com/yschimke/compose-ai-tools/issues/875))
* **vscode:** remove composePreview.streaming.enabled setting ([#889](https://github.com/yschimke/compose-ai-tools/issues/889))
* **vscode:** remove composePreview.daemon.enabled setting ([#878](https://github.com/yschimke/compose-ai-tools/issues/878))

### Features

* **daemon:** add composestream/1 live-frame streaming protocol ([#847](https://github.com/yschimke/compose-ai-tools/issues/847)) ([524b566](https://github.com/yschimke/compose-ai-tools/commit/524b56663873b9426bb99977e8fd9db61f1cfbed))
* **daemon:** add Wear OS ambient-mode preview override ([#891](https://github.com/yschimke/compose-ai-tools/issues/891)) ([9ba0fbe](https://github.com/yschimke/compose-ai-tools/commit/9ba0fbee5a80e6a1370265969913b854ebe084c7))
* **daemon:** default daemon to no extensions, opt-in via extensions/enable ([#854](https://github.com/yschimke/compose-ai-tools/issues/854)) ([afc5066](https://github.com/yschimke/compose-ai-tools/commit/afc50664d330646b926a25581166bc66faa187ec))
* **daemon:** gate history/diff behind experimental sysprop for 1.0 ([#875](https://github.com/yschimke/compose-ai-tools/issues/875)) ([6d97728](https://github.com/yschimke/compose-ai-tools/commit/6d97728c95a990029e9f1eae98982bb7b207bfc0))
* **data/uiautomator:** Compose SemanticsNode support + JSON wire format ([#864](https://github.com/yschimke/compose-ai-tools/issues/864)) ([9040556](https://github.com/yschimke/compose-ai-tools/commit/9040556120e991248b035e158e148ce941b97dfc))
* **data/uiautomator:** end-to-end uia.* dispatch through record_preview ([#872](https://github.com/yschimke/compose-ai-tools/issues/872)) ([8f5e8c6](https://github.com/yschimke/compose-ai-tools/commit/8f5e8c60065b2d5e3e8c8587ab9942592c5f614a))
* **data/uiautomator:** prototype UIAutomator-shaped query/action API ([#832](https://github.com/yschimke/compose-ai-tools/issues/832)) ([ec18a23](https://github.com/yschimke/compose-ai-tools/commit/ec18a23dea45aafbdbff6f09a02dcd2bde54d768))
* index preview targets and surface them in VS Code ([#821](https://github.com/yschimke/compose-ai-tools/issues/821)) ([967bca4](https://github.com/yschimke/compose-ai-tools/commit/967bca4a6c8371c239cee2408cdb8ce584b572ac))
* **mcp:** close the source-freshness gaps agents see as stale renders ([#826](https://github.com/yschimke/compose-ai-tools/issues/826)) ([7def542](https://github.com/yschimke/compose-ai-tools/commit/7def5428c007b07640fd33f2ef710b2a57c76ff0))
* **mcp:** mcp doctor verdicts + skill guidance to stop spurious reinstalls ([#827](https://github.com/yschimke/compose-ai-tools/issues/827)) ([7b1aa57](https://github.com/yschimke/compose-ai-tools/commit/7b1aa57eb4e0c71504c8ef4ca13c61b0612a6554))
* **samples:** add inset focus ring demo in :samples:android-alpha ([#895](https://github.com/yschimke/compose-ai-tools/issues/895)) ([8079a1b](https://github.com/yschimke/compose-ai-tools/commit/8079a1b22184c64777ff5fea300978ca133ff742))
* **strings:** surface text truncation in text/strings v2 ([#844](https://github.com/yschimke/compose-ai-tools/issues/844)) ([da388de](https://github.com/yschimke/compose-ai-tools/commit/da388de2b0bbd011ad33c78303d4d1a35012c2bf))
* **vscode:** drop static base capture when scroll image data product exists ([#893](https://github.com/yschimke/compose-ai-tools/issues/893)) ([5d2e9b5](https://github.com/yschimke/compose-ai-tools/commit/5d2e9b514403cf666935232642bf13c1ba99ac40))
* **vscode:** mirror PROTOCOL v2 and enable all advertised extensions on connect ([#866](https://github.com/yschimke/compose-ai-tools/issues/866)) ([1422362](https://github.com/yschimke/compose-ai-tools/commit/14223625085d8bfad1d5974675c53f84dc8844ac))
* **vscode:** remove composePreview.daemon.enabled setting ([#878](https://github.com/yschimke/compose-ai-tools/issues/878)) ([13ea62e](https://github.com/yschimke/compose-ai-tools/commit/13ea62ec96cbf3610876d6fb1f875a45b8881e2f))
* **vscode:** remove composePreview.streaming.enabled setting ([#889](https://github.com/yschimke/compose-ai-tools/issues/889)) ([3b40a1d](https://github.com/yschimke/compose-ai-tools/commit/3b40a1d8f4282e3d1ce9e3ef40034891622293eb))
* **vscode:** restore composePreview.daemon.enabled as deprecated no-op ([#890](https://github.com/yschimke/compose-ai-tools/issues/890)) ([e637116](https://github.com/yschimke/compose-ai-tools/commit/e6371165c9d5f3ebf9ea22de7f79f9f9779ec242))


### Bug Fixes

* **daemon:** break live-frame loop when interactive session auto-closes ([#892](https://github.com/yschimke/compose-ai-tools/issues/892)) ([31085fc](https://github.com/yschimke/compose-ai-tools/commit/31085fc97d71d22ac56be8d837fcc61b6c787884))
* **deps:** update gradle minor/patch ([#793](https://github.com/yschimke/compose-ai-tools/issues/793)) ([1a61966](https://github.com/yschimke/compose-ai-tools/commit/1a6196659715db3ed38bd314027c71b6fb57d745))
* **install:** require --yes/--upgrade so agents can't silently download ([#803](https://github.com/yschimke/compose-ai-tools/issues/803)) ([d27a409](https://github.com/yschimke/compose-ai-tools/commit/d27a40941ff45cf84032e4831679277a399b4bc3))
* **mcp:** notify on every bootstrap-to-full tool catalog transition ([#837](https://github.com/yschimke/compose-ai-tools/issues/837)) ([4387cdc](https://github.com/yschimke/compose-ai-tools/commit/4387cdcb6ff6d54e5eb2e36cd51e1b239d9f71d2))
* **mcp:** re-import previews.json when discoverPreviews rewrites it ([#843](https://github.com/yschimke/compose-ai-tools/issues/843)) ([1c402bc](https://github.com/yschimke/compose-ai-tools/commit/1c402bc0ce2a3bee732ebfa8a13c62c1bcc036d3))
* **plugin:** pin androidx.core:core 1.16 floor for renderer test APK ([#811](https://github.com/yschimke/compose-ai-tools/issues/811)) ([9b17fe9](https://github.com/yschimke/compose-ai-tools/commit/9b17fe9eb616fc1c10e12cd4233b46aa3272cb9d))
* **streaming:** plug stream/stop teardown leaks + decode-order race ([#861](https://github.com/yschimke/compose-ai-tools/issues/861)) ([7f013f3](https://github.com/yschimke/compose-ai-tools/commit/7f013f39a161c4c68394ae9353bdf16b05001a98))
* **vscode:** coalesce live pointerMove sends to rAF cadence ([#885](https://github.com/yschimke/compose-ai-tools/issues/885)) ([7bdc2ad](https://github.com/yschimke/compose-ai-tools/commit/7bdc2ad6b4e2aa8a4608a5c47622b6e140c85350))
* **vscode:** exempt composePreviewDaemonStart from refresh cancel ([#840](https://github.com/yschimke/compose-ai-tools/issues/840)) ([92b9ce6](https://github.com/yschimke/compose-ai-tools/commit/92b9ce6e07b22c9379ecbdb232865304e978ebcf))
* **vscode:** forward live pointer events through the streaming canvas ([#882](https://github.com/yschimke/compose-ai-tools/issues/882)) ([8ee7368](https://github.com/yschimke/compose-ai-tools/commit/8ee7368396332bf6044d750c1ad4dbae209d3d95))
* **vscode:** forward live wheel events through the streaming canvas ([#880](https://github.com/yschimke/compose-ai-tools/issues/880)) ([2dac098](https://github.com/yschimke/compose-ai-tools/commit/2dac098e4d73aaeb67037db47a5755c663ae0d74))

## [0.9.3](https://github.com/yschimke/compose-ai-tools/compare/v0.9.2...v0.9.3) (2026-05-05)


### Features

* **data/wallpaper:** use material-kolor for seed → ColorScheme derivation ([#788](https://github.com/yschimke/compose-ai-tools/issues/788)) ([8af237a](https://github.com/yschimke/compose-ai-tools/commit/8af237ae3b12650f3a9fedc6d7e6438d9b76f1aa))
* **data:** add wallpaper data extension that drives Material3 dynamic theme from a seed color ([#780](https://github.com/yschimke/compose-ai-tools/issues/780)) ([0157a53](https://github.com/yschimke/compose-ai-tools/commit/0157a537f085d68aa55192b09da5a2771231e427))
* **install:** symlink skill bundles into Codex / Antigravity skill dirs ([#782](https://github.com/yschimke/compose-ai-tools/issues/782)) ([0a2cadc](https://github.com/yschimke/compose-ai-tools/commit/0a2cadcb3b3f600c178eb6b1a3b27be4c6f815c2))
* **mcp:** register compose-preview-mcp with every detected agent host ([#775](https://github.com/yschimke/compose-ai-tools/issues/775)) ([23bb7b7](https://github.com/yschimke/compose-ai-tools/commit/23bb7b7272563aa968b5bc6e5ee3fe0f967b3c3f))


### Bug Fixes

* **vscode:** republish state on webviewReady so the panel populates after late resolution ([#778](https://github.com/yschimke/compose-ai-tools/issues/778)) ([2019807](https://github.com/yschimke/compose-ai-tools/commit/2019807b7b9ced7733fd0212728ff76ae0c27242))
* **vscode:** surface @ScrollingPreview LONG/GIF data products in the panel ([#789](https://github.com/yschimke/compose-ai-tools/issues/789)) ([9930707](https://github.com/yschimke/compose-ai-tools/commit/99307070993a167dde1101918e6ed91e7286f68c))

## [0.9.2](https://github.com/yschimke/compose-ai-tools/compare/v0.9.1...v0.9.2) (2026-05-04)


### Features

* **a11y:** hierarchy-android producer in its own small module ([#724](https://github.com/yschimke/compose-ai-tools/issues/724)) ([99e5148](https://github.com/yschimke/compose-ai-tools/commit/99e514843cd2f9034ccae3a5a0fc0c5aad7ce1dc))
* **a11y:** OverlayExtension as 3-input PostCaptureProcessor ([#719](https://github.com/yschimke/compose-ai-tools/issues/719)) ([489b756](https://github.com/yschimke/compose-ai-tools/commit/489b756fa3a48d4feb752acfe0966f9194c52df6))
* **a11y:** OverlayExtension runs through the typed pipeline ([#732](https://github.com/yschimke/compose-ai-tools/issues/732)) ([720fe49](https://github.com/yschimke/compose-ai-tools/commit/720fe492de8831a376fe6f60fa6f5a6c1572c738))
* **a11y:** route TouchTargets through typed pipeline at runtime ([#726](https://github.com/yschimke/compose-ai-tools/issues/726)) ([44cbbb4](https://github.com/yschimke/compose-ai-tools/commit/44cbbb415362d5391fefdb1a80a75b88387cc88a))
* **a11y:** TouchTargetsExtension via new PostCaptureProcessor hook ([#717](https://github.com/yschimke/compose-ai-tools/issues/717)) ([0aa157c](https://github.com/yschimke/compose-ai-tools/commit/0aa157cf8eebc57bfa1e734cf0dcf5ba7fbb9c68))
* **a11y:** wire 11 more a11y.action.* dispatchers via SemanticsActions ([#738](https://github.com/yschimke/compose-ai-tools/issues/738)) ([7876d19](https://github.com/yschimke/compose-ai-tools/commit/7876d19f7171393d2f8aa78e83ccdc1505aef588))
* **a11y:** wire a11y.action.click end-to-end through SemanticsActions.OnClick ([#734](https://github.com/yschimke/compose-ai-tools/issues/734)) ([8523180](https://github.com/yschimke/compose-ai-tools/commit/8523180602e74c010d13418e760f844e6c8d170c))
* **a11y:** wire AccessibilityHierarchyExtension on both render paths ([#751](https://github.com/yschimke/compose-ai-tools/issues/751)) ([8dd4421](https://github.com/yschimke/compose-ai-tools/commit/8dd4421ba2592f658128ae1822a9c4fe5ae60a28))
* add device background around composable hook ([#699](https://github.com/yschimke/compose-ai-tools/issues/699)) ([90a1ae4](https://github.com/yschimke/compose-ai-tools/commit/90a1ae4b3da958b597d39b31271aa7a37bf76845))
* add device background preview extension ([#682](https://github.com/yschimke/compose-ai-tools/issues/682)) ([0451390](https://github.com/yschimke/compose-ai-tools/commit/04513901a48c591cd01c3f71d842041eacfb21f5))
* add device background theme capture facade ([#710](https://github.com/yschimke/compose-ai-tools/issues/710)) ([24e4015](https://github.com/yschimke/compose-ai-tools/commit/24e4015aa985e141758ee86411bf888450bc2653))
* add device clip around composable hook ([#700](https://github.com/yschimke/compose-ai-tools/issues/700)) ([b1e7161](https://github.com/yschimke/compose-ai-tools/commit/b1e716160da7dccd62eef86b90f2819df371836d))
* add layout inspector capture context ([#709](https://github.com/yschimke/compose-ai-tools/issues/709)) ([dc0c2dc](https://github.com/yschimke/compose-ai-tools/commit/dc0c2dc6fc7d4055e1c5bebfc535afe44d7a1da8))
* add material theme preview overrides ([#683](https://github.com/yschimke/compose-ai-tools/issues/683)) ([1ce7959](https://github.com/yschimke/compose-ai-tools/commit/1ce7959e1ed12a553ec8ee7993f198e14c1884e2))
* add scroll gif frame driver hook ([#703](https://github.com/yschimke/compose-ai-tools/issues/703)) ([b62e030](https://github.com/yschimke/compose-ai-tools/commit/b62e030904a42a60142f2e6f8661ebcccb058388))
* add theme token capture facade ([#714](https://github.com/yschimke/compose-ai-tools/issues/714)) ([2c64548](https://github.com/yschimke/compose-ai-tools/commit/2c64548f720cca295efbe3f73a6981e4cf00d80e))
* **daemon:** wire lifecycle.event as a host-owned recording-script extension ([#741](https://github.com/yschimke/compose-ai-tools/issues/741)) ([d2f7ef2](https://github.com/yschimke/compose-ai-tools/commit/d2f7ef2b01ef63e78b20878089980ecd224c86aa))
* **daemon:** wire preview.reload via key(...) invalidation ([#742](https://github.com/yschimke/compose-ai-tools/issues/742)) ([74ac182](https://github.com/yschimke/compose-ai-tools/commit/74ac182d396d6435d1a76db0748bdf97fb79f2f0))
* **daemon:** wire state.recreate via SaveableStateRegistry snapshot+restore ([#744](https://github.com/yschimke/compose-ai-tools/issues/744)) ([eec9948](https://github.com/yschimke/compose-ai-tools/commit/eec99487906ad9055ee06ee6d29c58db5f287719))
* **daemon:** wire state.save / state.restore with named checkpoints ([#749](https://github.com/yschimke/compose-ai-tools/issues/749)) ([94f96d8](https://github.com/yschimke/compose-ai-tools/commit/94f96d8b9aeaa055f858316cf749295be4b6f4ee))
* **extensions:** typed context keys for non-product hook inputs ([#739](https://github.com/yschimke/compose-ai-tools/issues/739)) ([872f723](https://github.com/yschimke/compose-ai-tools/commit/872f7235641f5b25ac4c2605df134a03a9afa9ba))
* **extensions:** typed runtime contract for data extensions ([#716](https://github.com/yschimke/compose-ai-tools/issues/716)) ([6a57253](https://github.com/yschimke/compose-ai-tools/commit/6a57253132e735cb890f3c5b6f752addc5250d87))


### Bug Fixes

* **a11y:** plan only transitively-runnable extensions per render ([#728](https://github.com/yschimke/compose-ai-tools/issues/728)) ([55708aa](https://github.com/yschimke/compose-ai-tools/commit/55708aa8e43f6436c883b6b6f13b4efa2c2f7f58))
* **daemon-android:** import getOrNull for SemanticsConfiguration ([#745](https://github.com/yschimke/compose-ai-tools/issues/745)) ([1fa7755](https://github.com/yschimke/compose-ai-tools/commit/1fa7755851b01d62cb3e1d225f80b44657ed87b8))
* **plugin:** defer KMP-Android desktop runtime classpath lookup ([#725](https://github.com/yschimke/compose-ai-tools/issues/725)) ([3b4f086](https://github.com/yschimke/compose-ai-tools/commit/3b4f086ebe34777829c2826aeeb972890233d4be))
* **vscode:** hide icon-button[hidden] in the focus-mode toolbar ([#765](https://github.com/yschimke/compose-ai-tools/issues/765)) ([2cd106a](https://github.com/yschimke/compose-ai-tools/commit/2cd106a21aac0b67957e9c88e4926b1b76ba139c))
* **vscode:** pin webview esbuild to tsconfig.webview.json ([#758](https://github.com/yschimke/compose-ai-tools/issues/758)) ([2d026f5](https://github.com/yschimke/compose-ai-tools/commit/2d026f50f7bd5a0050eb89d862ea1c7b566024b0))

## [0.9.1](https://github.com/yschimke/compose-ai-tools/compare/v0.9.0...v0.9.1) (2026-05-03)


### Bug Fixes

* **cli:** keep JSON output free of Gradle stdout ([#666](https://github.com/yschimke/compose-ai-tools/issues/666)) ([b660b04](https://github.com/yschimke/compose-ai-tools/commit/b660b04d505eb1eef5a829008a118c9832ce5886))
* handle MCP serve without project ([#678](https://github.com/yschimke/compose-ai-tools/issues/678)) ([ec9980d](https://github.com/yschimke/compose-ai-tools/commit/ec9980dc08bc8272e77f4df8bd6edbd3ee0411aa))

## [0.9.0](https://github.com/yschimke/compose-ai-tools/compare/v0.8.12...v0.9.0) (2026-05-03)


### ⚠ BREAKING CHANGES

* request 0.9.0 release ([#658](https://github.com/yschimke/compose-ai-tools/issues/658))

### Features

* add text strings data product ([#549](https://github.com/yschimke/compose-ai-tools/issues/549)) ([9fe1038](https://github.com/yschimke/compose-ai-tools/commit/9fe1038799f2fd54e9226b3f1da76690da245964))
* **cli:** add daemon library foundation ([#616](https://github.com/yschimke/compose-ai-tools/issues/616)) ([60a09cd](https://github.com/yschimke/compose-ai-tools/commit/60a09cdeb649c02f77ffb3459cc2d83439d3ae78))
* **cli:** add data product commands ([#620](https://github.com/yschimke/compose-ai-tools/issues/620)) ([14f9d57](https://github.com/yschimke/compose-ai-tools/commit/14f9d5745deccec688398b573a5e865a13c19ce0))
* **cli:** add history commands ([#624](https://github.com/yschimke/compose-ai-tools/issues/624)) ([ddb4bfb](https://github.com/yschimke/compose-ai-tools/commit/ddb4bfb2339c061929fb7100756dbe70611408b5))
* **daemon-desktop:** DesktopInteractiveSession holds scene across inputs ([#408](https://github.com/yschimke/compose-ai-tools/issues/408)) ([c8fdb63](https://github.com/yschimke/compose-ai-tools/commit/c8fdb63cfca71948f7517eb516b61f221539efdd))
* **daemon,mcp:** mp4 / webm recording via optional ffmpeg (P3) ([#487](https://github.com/yschimke/compose-ai-tools/issues/487)) ([54ad3d9](https://github.com/yschimke/compose-ai-tools/commit/54ad3d9c82de0bd372228396016febc6796539dc))
* **daemon,plugin:** thread display dimensions through PreviewInfoDto ([#439](https://github.com/yschimke/compose-ai-tools/issues/439)) ([e4e0a94](https://github.com/yschimke/compose-ai-tools/commit/e4e0a943c1400202747967b73ecad5a50c2f9ca8))
* **daemon,vscode:** D2 a11y data products end-to-end + focus-mode toggle ([#410](https://github.com/yschimke/compose-ai-tools/issues/410)) ([e7db84d](https://github.com/yschimke/compose-ai-tools/commit/e7db84d40cb17bb79b4bf7472c47b6848d614977))
* **daemon:** add v3 Android-interactive bridge primitives ([#459](https://github.com/yschimke/compose-ai-tools/issues/459)) ([e789b0b](https://github.com/yschimke/compose-ai-tools/commit/e789b0b69c27209caa3b1c71abf87efc47df2c3c))
* **daemon:** advertise InitializeResult.capabilities.interactive ([#425](https://github.com/yschimke/compose-ai-tools/issues/425)) ([28e0005](https://github.com/yschimke/compose-ai-tools/commit/28e0005d58535b3873af9bf1d65d2a12e846a330))
* **daemon:** advertise known device catalog via initialize capabilities ([#433](https://github.com/yschimke/compose-ai-tools/issues/433)) ([3b9dee5](https://github.com/yschimke/compose-ai-tools/commit/3b9dee52328c98f319687df1c629277b5d21b148))
* **daemon:** advertise renderer backend in initialize capabilities ([#458](https://github.com/yschimke/compose-ai-tools/issues/458)) ([4f4e4c2](https://github.com/yschimke/compose-ai-tools/commit/4f4e4c27e07fd3cf52aeb8c8c15cb8226d7806b8))
* **daemon:** advertise supportedOverrides in initialize capabilities ([#441](https://github.com/yschimke/compose-ai-tools/issues/441)) ([2811a47](https://github.com/yschimke/compose-ai-tools/commit/2811a47cd6261beca1f32e37f7764f277537e7d6))
* **daemon:** affinity-aware sandbox-pool dispatch (previewId-keyed) ([#374](https://github.com/yschimke/compose-ai-tools/issues/374)) ([85217a0](https://github.com/yschimke/compose-ai-tools/commit/85217a0e6207ae61e1827b52c62501733970d5c9))
* **daemon:** Android (Robolectric) scripted recording (P5) ([#496](https://github.com/yschimke/compose-ai-tools/issues/496)) ([49fc0a3](https://github.com/yschimke/compose-ai-tools/commit/49fc0a31e8e806bc86d3ddb531a678ffbdaab832))
* **daemon:** auto-prune + history/prune RPC + historyPruned notification (H4) ([#335](https://github.com/yschimke/compose-ai-tools/issues/335)) ([b183559](https://github.com/yschimke/compose-ai-tools/commit/b183559ba1cfb6c72ec17ee1b2f20dcd32bde359))
* **daemon:** coalesce interactive input bursts on in-flight render ([#409](https://github.com/yschimke/compose-ai-tools/issues/409)) ([740cee6](https://github.com/yschimke/compose-ai-tools/commit/740cee6ee0fb6b0a8d29bc3a174862311e870126))
* **daemon:** compose/recomposition delta producer (D5) ([#444](https://github.com/yschimke/compose-ai-tools/issues/444)) ([48e19dc](https://github.com/yschimke/compose-ai-tools/commit/48e19dce2c7129c31114a7620a5bc1092c4ef783))
* **daemon:** D2 a11y data products end-to-end (daemon side) ([#412](https://github.com/yschimke/compose-ai-tools/issues/412)) ([784d52e](https://github.com/yschimke/compose-ai-tools/commit/784d52e0354cda83060312f80d2bad12cff4bb71))
* **daemon:** data/fetch re-render-on-demand with per-request budget ([#419](https://github.com/yschimke/compose-ai-tools/issues/419)) ([9b2935d](https://github.com/yschimke/compose-ai-tools/commit/9b2935d21b4299b50d6a83812b33ce29859e28d1))
* **daemon:** device override on renderNow ([#423](https://github.com/yschimke/compose-ai-tools/issues/423)) ([95f4e7f](https://github.com/yschimke/compose-ai-tools/commit/95f4e7ff06ed479f48f61630deaae438d4847572))
* **daemon:** harden v3 Android interactive lifecycle ([#473](https://github.com/yschimke/compose-ai-tools/issues/473)) ([9704e00](https://github.com/yschimke/compose-ai-tools/commit/9704e0000e0ef1c5f3d07d14b05f78d8fb33268d))
* **daemon:** history/diff (metadata) + GitRefHistorySource read (H3 + H10a) ([#322](https://github.com/yschimke/compose-ai-tools/issues/322)) ([310dbab](https://github.com/yschimke/compose-ai-tools/commit/310dbabb0c0616f00fe914a101337b0bebdb50cd))
* **daemon:** image-processor seam + extras on data products (D2.1) ([#472](https://github.com/yschimke/compose-ai-tools/issues/472)) ([2f3d3cb](https://github.com/yschimke/compose-ai-tools/commit/2f3d3cb12dbcacdd81913b543a01809223ba0db1))
* **daemon:** in-JVM sandbox pool — RobolectricHost(sandboxCount = N) now works ([#350](https://github.com/yschimke/compose-ai-tools/issues/350)) ([a1a3942](https://github.com/yschimke/compose-ai-tools/commit/a1a3942be37488479d63d7249d3426a8e5a9df60))
* **daemon:** interactive RPC + frame dedup + multi-target streams ([#400](https://github.com/yschimke/compose-ai-tools/issues/400)) ([8a51383](https://github.com/yschimke/compose-ai-tools/commit/8a5138348a791d37f83a3a7750f8076d6a84219a))
* **daemon:** InteractiveSession interface + RenderHost.acquireInteractiveSession ([#406](https://github.com/yschimke/compose-ai-tools/issues/406)) ([537a10f](https://github.com/yschimke/compose-ai-tools/commit/537a10f953fed9f4b458e82283a5eee3cacc370a))
* **daemon:** live (non-scripted) recording driven by recording/input (P4) ([#491](https://github.com/yschimke/compose-ai-tools/issues/491)) ([4f87535](https://github.com/yschimke/compose-ai-tools/commit/4f875354a813879c9507395b6a4b304c3a95a6b6))
* **daemon:** per-call display-property overrides on renderNow ([#402](https://github.com/yschimke/compose-ai-tools/issues/402)) ([634099a](https://github.com/yschimke/compose-ai-tools/commit/634099aa1e4c628dfea5d326172688e63c5aa444))
* **daemon:** per-kind subscribe params + producer subscription lifecycle ([#435](https://github.com/yschimke/compose-ai-tools/issues/435)) ([a23ce2a](https://github.com/yschimke/compose-ai-tools/commit/a23ce2a43d7f921d8e24d52d7d9097eff0737996))
* **daemon:** per-render captureAdvanceMs override + bumpable maxRenderMs ([#460](https://github.com/yschimke/compose-ai-tools/issues/460)) ([6d382c0](https://github.com/yschimke/compose-ai-tools/commit/6d382c0b1eed7a470b2b53a3b3f0d11040110380))
* **daemon:** per-slot user-class child loaders — pool now hot-reload-compatible ([#377](https://github.com/yschimke/compose-ai-tools/issues/377)) ([02d0c0b](https://github.com/yschimke/compose-ai-tools/commit/02d0c0b23458ae48e253d303ab1845d27071f582))
* **daemon:** persistent preview daemon — design + B1/B2 implementation (opt-in, speculative) ([#303](https://github.com/yschimke/compose-ai-tools/issues/303)) ([b4e63ee](https://github.com/yschimke/compose-ai-tools/commit/b4e63ee314e54e9642268bed23d384dd4c16ea3c))
* **daemon:** publish daemon-core, daemon-desktop, daemon-android to Maven Central ([#373](https://github.com/yschimke/compose-ai-tools/issues/373)) ([27ba566](https://github.com/yschimke/compose-ai-tools/commit/27ba566a4cd82b933835e54699ae188173330466))
* **daemon:** record history per render + history/list + history/read (H1+H2) ([#318](https://github.com/yschimke/compose-ai-tools/issues/318)) ([46bd81b](https://github.com/yschimke/compose-ai-tools/commit/46bd81bced7cd2791a03a14053ac92890e9c09a0))
* **daemon:** scripted screen-record surface with virtual frame clock (P1) ([#478](https://github.com/yschimke/compose-ai-tools/issues/478)) ([0f6bbec](https://github.com/yschimke/compose-ai-tools/commit/0f6bbec6afa5fe639b2fd89f0bdf431967041d0c))
* **daemon:** silent metadata reconcile on save; render PNGs before discoveryUpdated ([#378](https://github.com/yschimke/compose-ai-tools/issues/378)) ([b21b292](https://github.com/yschimke/compose-ai-tools/commit/b21b292f3ba95f3fce45774053ec94c5c14a651f))
* **daemon:** startup timeline instrumentation + RobolectricHost.start blocks until ready ([#327](https://github.com/yschimke/compose-ai-tools/issues/327)) ([0a374fc](https://github.com/yschimke/compose-ai-tools/commit/0a374fc7a4a2902ad7352c30e63bb5784d91ab49))
* **daemon:** wire v3 Android-interactive held-rule loop ([#467](https://github.com/yschimke/compose-ai-tools/issues/467)) ([31e65a5](https://github.com/yschimke/compose-ai-tools/commit/31e65a5e9f42fa34ad0e73c0724b26ac7ffbe3ed))
* expose history prune initialize options ([#555](https://github.com/yschimke/compose-ai-tools/issues/555)) ([0793d9a](https://github.com/yschimke/compose-ai-tools/commit/0793d9a49810869307346ace3a81fe3e1d1eb77f))
* **mcp:** 1+N replica model per (workspace, module) for parallel renders ([#338](https://github.com/yschimke/compose-ai-tools/issues/338)) ([92b3096](https://github.com/yschimke/compose-ai-tools/commit/92b3096c5c85dbf8c021ee23c0fc91acde704782))
* **mcp:** auto-render in get_preview_data + refcount data subscriptions ([#415](https://github.com/yschimke/compose-ai-tools/issues/415)) ([5891a85](https://github.com/yschimke/compose-ai-tools/commit/5891a852e2e68a1820c43103ef1e836b896e52cf))
* **mcp:** bundle MCP server in the CLI launcher; document agent flows ([#485](https://github.com/yschimke/compose-ai-tools/issues/485)) ([3f05950](https://github.com/yschimke/compose-ai-tools/commit/3f05950c29e0c05258024a7068ba453554680d59))
* **mcp:** cache attached data products + --attach-data-product flag ([#430](https://github.com/yschimke/compose-ai-tools/issues/430)) ([73944e5](https://github.com/yschimke/compose-ai-tools/commit/73944e5333b903b6a09438c507ea178b5f101eb1))
* **mcp:** default replicasPerDaemon to 3 (4 sandboxes per daemon) ([#366](https://github.com/yschimke/compose-ai-tools/issues/366)) ([6a69e63](https://github.com/yschimke/compose-ai-tools/commit/6a69e636c673a64726c2aece6c4659312ce4b49a))
* **mcp:** expose data products via list/get/subscribe tools ([#404](https://github.com/yschimke/compose-ai-tools/issues/404)) ([d45ae75](https://github.com/yschimke/compose-ai-tools/commit/d45ae75cee1271983a6e552774fda98e67908b68))
* **mcp:** expose data products via list/get/subscribe tools ([#405](https://github.com/yschimke/compose-ai-tools/issues/405)) ([e98d2c7](https://github.com/yschimke/compose-ai-tools/commit/e98d2c7c8566dc326e4170fd4fbd133363f67823))
* **mcp:** list_devices tool surfaces the @Preview device catalog ([#438](https://github.com/yschimke/compose-ai-tools/issues/438)) ([6ea5924](https://github.com/yschimke/compose-ai-tools/commit/6ea59242978f7f91c0c3deedcfa9e2af543a558a))
* **mcp:** record_preview tool driving daemon recording surface (P2) ([#484](https://github.com/yschimke/compose-ai-tools/issues/484)) ([08abe96](https://github.com/yschimke/compose-ai-tools/commit/08abe969d5a14a22e2f8bd1f33871f8de403c247))
* **mcp:** set_visible/set_focus, targeted historyAdded fan-out, Session interface, README + docs ([#332](https://github.com/yschimke/compose-ai-tools/issues/332)) ([52275ac](https://github.com/yschimke/compose-ai-tools/commit/52275ac004ee974e413d3e7ce9aa65eab6197b7d))
* **mcp:** supervisor wire-up — replicasPerDaemon = in-JVM sandbox pool ([#357](https://github.com/yschimke/compose-ai-tools/issues/357)) ([e2c1e63](https://github.com/yschimke/compose-ai-tools/commit/e2c1e63889f2c93aede469e92f15f262f7a9f7f3))
* **mcp:** top-level :mcp module — Model Context Protocol server over the preview daemon ([#309](https://github.com/yschimke/compose-ai-tools/issues/309)) ([6b74573](https://github.com/yschimke/compose-ai-tools/commit/6b745734a606ba96f9bab6f8b3241501e96b5293))
* **mcp:** validate render_preview overrides against daemon capabilities ([#457](https://github.com/yschimke/compose-ai-tools/issues/457)) ([3328094](https://github.com/yschimke/compose-ai-tools/commit/33280942824695a06f7145162739dea9698008fc))
* **plugin:** register composePreviewDaemonStart for desktop modules ([#316](https://github.com/yschimke/compose-ai-tools/issues/316)) ([f92f7cc](https://github.com/yschimke/compose-ai-tools/commit/f92f7cca72dd8b1446b75ff26a82c88df48a9cf5))
* **renderer-android:** structured per-preview runtime errors via sidecar ([#389](https://github.com/yschimke/compose-ai-tools/issues/389)) ([75e6c47](https://github.com/yschimke/compose-ai-tools/commit/75e6c47c1c459ea92a861cac4081c9ee23aa7f01))
* request 0.9.0 release ([#658](https://github.com/yschimke/compose-ai-tools/issues/658)) ([08f11fe](https://github.com/yschimke/compose-ai-tools/commit/08f11fe89890d4362e27bbce0834cbff7f4ae888))
* **samples/wear:** animate FixedPreviewTimeSource in previews ([#490](https://github.com/yschimke/compose-ai-tools/issues/490)) ([d3267e7](https://github.com/yschimke/compose-ai-tools/commit/d3267e7d9b0773da5c5dcc532f64bddb0bc3c530))
* settings to gate a11y data products on producer + consumer sides ([#429](https://github.com/yschimke/compose-ai-tools/issues/429)) ([14ae185](https://github.com/yschimke/compose-ai-tools/commit/14ae185c5cb13586e7434897dedecd751638b061))
* support desktop locale overrides when available ([#562](https://github.com/yschimke/compose-ai-tools/issues/562)) ([97f78d6](https://github.com/yschimke/compose-ai-tools/commit/97f78d659ddfb1c050abaf7c96592d7a5ea988d7))
* support desktop locale overrides when available ([#573](https://github.com/yschimke/compose-ai-tools/issues/573)) ([4a81a09](https://github.com/yschimke/compose-ai-tools/commit/4a81a09b982dbeb4ae6f571140bf2059ecc3d9fa))
* **vscode,renderer-desktop:** structured per-preview runtime errors on failing cards ([#385](https://github.com/yschimke/compose-ai-tools/issues/385)) ([2cb2e14](https://github.com/yschimke/compose-ai-tools/commit/2cb2e1406568b755cd89b9a418a39b42eac487b0))
* **vscode:** add Launch on Device button to preview view ([#392](https://github.com/yschimke/compose-ai-tools/issues/392)) ([b03609b](https://github.com/yschimke/compose-ai-tools/commit/b03609bf09a4d93021529df8899c95d7a97159c8))
* **vscode:** channel-close stream cleanup + Shift+LIVE multi-stream UI ([#424](https://github.com/yschimke/compose-ai-tools/issues/424)) ([cf2cdb9](https://github.com/yschimke/compose-ai-tools/commit/cf2cdb9a3bc0f908dbc55b427d0c7c4b666e8e36))
* **vscode:** close the LSP-gate loop — auto-retry on diagnostic clear, debounce save-edge reads ([#380](https://github.com/yschimke/compose-ai-tools/issues/380)) ([a8bef48](https://github.com/yschimke/compose-ai-tools/commit/a8bef48509f5ada570f9d96c6d7c4e8d6f6ac158))
* **vscode:** default the preview daemon to enabled ([#381](https://github.com/yschimke/compose-ai-tools/issues/381)) ([0d7e08f](https://github.com/yschimke/compose-ai-tools/commit/0d7e08f80f90ec7e2d11624c41bead8eea8afc9a))
* **vscode:** Diff All Previews vs Main command ([#367](https://github.com/yschimke/compose-ai-tools/issues/367)) ([54a20f8](https://github.com/yschimke/compose-ai-tools/commit/54a20f8113574fae7bfe8443bc9d2c54600a5db2))
* **vscode:** diff mode toggle — side / overlay / onion-skin ([#361](https://github.com/yschimke/compose-ai-tools/issues/361)) ([e161ea9](https://github.com/yschimke/compose-ai-tools/commit/e161ea9f6fb72f369c241a4885cec8ee5c84b33a))
* **vscode:** discoverable focus mode + History panel scope chip ([#348](https://github.com/yschimke/compose-ai-tools/issues/348)) ([424717b](https://github.com/yschimke/compose-ai-tools/commit/424717b5f19a9f088254666db75e17d3302f36bd))
* **vscode:** focus-mode arrow-key nav + stable history scope on save ([#349](https://github.com/yschimke/compose-ai-tools/issues/349)) ([9291611](https://github.com/yschimke/compose-ai-tools/commit/9291611fd9dcadff32ae64eb7a1aa9ff4826ee97))
* **vscode:** gate early focus features ([#660](https://github.com/yschimke/compose-ai-tools/issues/660)) ([e0c47b3](https://github.com/yschimke/compose-ai-tools/commit/e0c47b3d116a97a50b28a1f17d74d945743626ec))
* **vscode:** history row diff vs current / vs previous (MVP) ([#354](https://github.com/yschimke/compose-ai-tools/issues/354)) ([4deb0b0](https://github.com/yschimke/compose-ai-tools/commit/4deb0b012667a5baaa9c048147fbe5115862d864))
* **vscode:** history thumbnails, relative timestamps, drop JSON dump ([#352](https://github.com/yschimke/compose-ai-tools/issues/352)) ([a9bf2d6](https://github.com/yschimke/compose-ai-tools/commit/a9bf2d6e18acacf2c8996600ab64d5c7e87951e1))
* **vscode:** launch previews via PreviewActivity instead of LAUNCHER ([#393](https://github.com/yschimke/compose-ai-tools/issues/393)) ([ce135d9](https://github.com/yschimke/compose-ai-tools/commit/ce135d9eefc9c6e2fb01802886423955ac29fcae))
* **vscode:** live panel diff vs HEAD / vs main (MVP) ([#359](https://github.com/yschimke/compose-ai-tools/issues/359)) ([a50d1ec](https://github.com/yschimke/compose-ai-tools/commit/a50d1ecbd584a4ed27728fcc68a20be4ef0f434f))
* **vscode:** live-stream interactive mode in focus view (daemon-only) ([#394](https://github.com/yschimke/compose-ai-tools/issues/394)) ([b8c3d4a](https://github.com/yschimke/compose-ai-tools/commit/b8c3d4a22efb6d839c64134d7686f966925d844e))
* **vscode:** one-click LIVE on any preview, auto-stop on focus/scroll ([#437](https://github.com/yschimke/compose-ai-tools/issues/437)) ([ef21fa7](https://github.com/yschimke/compose-ai-tools/commit/ef21fa75f68c9f22fdab5727f351f43bb30871d8))
* **vscode:** parse kotlinc errors from Gradle output ([#356](https://github.com/yschimke/compose-ai-tools/issues/356)) ([bdd00a9](https://github.com/yschimke/compose-ai-tools/commit/bdd00a99f991adef43df4e587b179d31e1d6bc84))
* **vscode:** per-row vs-main dot in history panel ([#365](https://github.com/yschimke/compose-ai-tools/issues/365)) ([c410d7b](https://github.com/yschimke/compose-ai-tools/commit/c410d7badf233596bd8627a9a8e3f51ca9f87dbd))
* **vscode:** pixel-stats line on diff results ([#363](https://github.com/yschimke/compose-ai-tools/issues/363)) ([17d9e75](https://github.com/yschimke/compose-ai-tools/commit/17d9e750e5440bcd85b80b4c613229dbf3fd7510))
* **vscode:** preload cached previews on activation so the panel never opens empty ([#388](https://github.com/yschimke/compose-ai-tools/issues/388)) ([58cdb04](https://github.com/yschimke/compose-ai-tools/commit/58cdb0499a92a76ab8dd66928b8c6e710105abd1))
* **vscode:** preview history panel + FS reader + historyAdded subscription (H7 B/C/D) ([#329](https://github.com/yschimke/compose-ai-tools/issues/329)) ([e5fdac7](https://github.com/yschimke/compose-ai-tools/commit/e5fdac7a806f3582b92ac5479d6e0d290b44e782))
* **vscode:** progress bar, glitch-free fast refresh, LSP compile-error gate ([#344](https://github.com/yschimke/compose-ai-tools/issues/344)) ([753decd](https://github.com/yschimke/compose-ai-tools/commit/753decd7fda5fff26f1b3710dff6b9070ac7409b))
* **vscode:** refresh open diff overlay when live render lands ([#379](https://github.com/yschimke/compose-ai-tools/issues/379)) ([08d09fd](https://github.com/yschimke/compose-ai-tools/commit/08d09fdbef17db3806e55eff3b79833feac695e7))
* **vscode:** refresh open vs-main diff when preview_main ref moves ([#375](https://github.com/yschimke/compose-ai-tools/issues/375)) ([39c3354](https://github.com/yschimke/compose-ai-tools/commit/39c33545046d72e4880660e3aa6efcbeb138e47c))
* **vscode:** rich error card for runtime render failures ([#390](https://github.com/yschimke/compose-ai-tools/issues/390)) ([cde6706](https://github.com/yschimke/compose-ai-tools/commit/cde67060441f9df2b81c8cdf3beb7473d7845f6b))
* **vscode:** show current renders in history panel when no recorded history ([#333](https://github.com/yschimke/compose-ai-tools/issues/333)) ([562a501](https://github.com/yschimke/compose-ai-tools/commit/562a5017df1ff720c46320713871dcfb9f5db252))
* **vscode:** status-bar hint when interactive runs on v1-fallback host ([#431](https://github.com/yschimke/compose-ai-tools/issues/431)) ([c2eada2](https://github.com/yschimke/compose-ai-tools/commit/c2eada2f2c5ffa45c9baee0bd7a46a32ab80dd71))
* **vscode:** trim "Compose Preview" output via composePreview.logging.level ([#345](https://github.com/yschimke/compose-ai-tools/issues/345)) ([06ea11f](https://github.com/yschimke/compose-ai-tools/commit/06ea11f4295bea34f1892090306c3f3b54340a00))
* **vscode:** vs-main fallback to preview_main baselines branch ([#371](https://github.com/yschimke/compose-ai-tools/issues/371)) ([3f4f4e8](https://github.com/yschimke/compose-ai-tools/commit/3f4f4e853e7a70ed3a0ad8c8eef33a94cd2b3b17))


### Bug Fixes

* **build:** apply maven.publish in root with apply false ([#387](https://github.com/yschimke/compose-ai-tools/issues/387)) ([5176983](https://github.com/yschimke/compose-ai-tools/commit/51769834e11c904a973fb512cee8aae11b1b4c40))
* **ci:** unblock format check + preview action self-references ([#346](https://github.com/yschimke/compose-ai-tools/issues/346)) ([82bf6d5](https://github.com/yschimke/compose-ai-tools/commit/82bf6d542d92884d2a27451e8da1af5ff295d3c7))
* **cli:** derive BUNDLE_VERSION from build, not a hand-edited literal ([#383](https://github.com/yschimke/compose-ai-tools/issues/383)) ([dec3d90](https://github.com/yschimke/compose-ai-tools/commit/dec3d9086645b2e59bafc3f3df6051cbaa4dce48))
* **daemon-harness:** pull skiko native bundle via testFixtures classpath ([#436](https://github.com/yschimke/compose-ai-tools/issues/436)) ([ea4e26f](https://github.com/yschimke/compose-ai-tools/commit/ea4e26fc0e9fb5417275d9784aa625d7d3714d2b))
* **daemon,vscode:** nested params schema + source-vs-PNG stale banner + auto-render on activate ([#360](https://github.com/yschimke/compose-ai-tools/issues/360)) ([45f2b70](https://github.com/yschimke/compose-ai-tools/commit/45f2b709faa9636d6e30383af0b42b7bc73420b2))
* **daemon:** apply wear-round circular crop on android backend ([#339](https://github.com/yschimke/compose-ai-tools/issues/339)) ([81d38b5](https://github.com/yschimke/compose-ai-tools/commit/81d38b5376079e72ab1129b63edd875cc88cd0f0))
* **daemon:** close interactive sessions immediately on transport EOF ([#475](https://github.com/yschimke/compose-ai-tools/issues/475)) ([8559133](https://github.com/yschimke/compose-ai-tools/commit/8559133ec948bbd3db2e127fd429de3e345a2f20))
* **daemon:** live recording propagates tick failures + guarantees first frame ([#492](https://github.com/yschimke/compose-ai-tools/issues/492)) ([2762869](https://github.com/yschimke/compose-ai-tools/commit/276286902726e0abc9464c0e598f7e1f1f676a4f))
* **daemon:** resolve renderNow device override to dimensions in production path ([#476](https://github.com/yschimke/compose-ai-tools/issues/476)) ([582fc80](https://github.com/yschimke/compose-ai-tools/commit/582fc801db7ae962767c100e6ca3faac6d473174))
* **daemon:** skip writing sidecars when bytes match the most recent entry ([#340](https://github.com/yschimke/compose-ai-tools/issues/340)) ([b9bcede](https://github.com/yschimke/compose-ai-tools/commit/b9bcede1b290c885ef4e853e83c64c658b76aea7))
* **deps:** update dependency org.checkerframework:checker-qual to v4 ([#466](https://github.com/yschimke/compose-ai-tools/issues/466)) ([0aedfaa](https://github.com/yschimke/compose-ai-tools/commit/0aedfaaac2acdd9d32314c9d6997dc7c25cca2d1))
* **diff-bot,cli:** surface CLI stdout pollution + flush before every exit ([#486](https://github.com/yschimke/compose-ai-tools/issues/486)) ([eec0a1e](https://github.com/yschimke/compose-ai-tools/commit/eec0a1edeaae388f3a16b575c82a9a38fd174bec))
* **mcp:** record_preview content-block shape + strict fps/scale ([#488](https://github.com/yschimke/compose-ai-tools/issues/488)) ([c072169](https://github.com/yschimke/compose-ai-tools/commit/c0721690779416130f2a4777785ae57896117ea4))
* **mcp:** serialize per-previewId render queue to fix wrong-bytes hazard ([#445](https://github.com/yschimke/compose-ai-tools/issues/445)) ([efbdb7c](https://github.com/yschimke/compose-ai-tools/commit/efbdb7c6b7e7907b8f6cb2e03218febce854981f))
* **mcp:** thread overrides through awaitNextRender + re-key dedup ([#432](https://github.com/yschimke/compose-ai-tools/issues/432)) ([1aa4239](https://github.com/yschimke/compose-ai-tools/commit/1aa423922dc47875dfd5d5b96b9267412c64fa08))
* **plugin,ci:** unbreak wear-os-samples daemon-roundtrip integration ([#442](https://github.com/yschimke/compose-ai-tools/issues/442)) ([af54203](https://github.com/yschimke/compose-ai-tools/commit/af54203c2016ca66eb550516a71595848e73021c))
* **plugin:** emit composeai.daemon.historyDir from composePreviewDaemonStart (history view was empty) ([#334](https://github.com/yschimke/compose-ai-tools/issues/334)) ([658f01e](https://github.com/yschimke/compose-ai-tools/commit/658f01ec45f49bdcc7c18f77db6dd1d35aecc22e))
* **plugin:** make composePreviewDaemonStart config-cache safe + wire AGP producer tasks ([#315](https://github.com/yschimke/compose-ai-tools/issues/315)) ([8e984e4](https://github.com/yschimke/compose-ai-tools/commit/8e984e44f97e5626bc5eebfc972bbfbaf7c17fc1))
* publish daemon data product dependencies ([#619](https://github.com/yschimke/compose-ai-tools/issues/619)) ([491664a](https://github.com/yschimke/compose-ai-tools/commit/491664a73b724cc78b23f8395fa07c9f0dbfd4f6))
* **release-please:** restore manifest to last released, target 0.9.0 ([#324](https://github.com/yschimke/compose-ai-tools/issues/324)) ([0a36e46](https://github.com/yschimke/compose-ai-tools/commit/0a36e4660f7736751697973e0d1362fc5758d5a5))
* report MCP watch discovery readiness ([#657](https://github.com/yschimke/compose-ai-tools/issues/657)) ([856da0e](https://github.com/yschimke/compose-ai-tools/commit/856da0e87ee9f4edf185ca69b6f90b1cd5d9eb5b))
* serialize focus recording mutations ([#635](https://github.com/yschimke/compose-ai-tools/issues/635)) ([fd334e8](https://github.com/yschimke/compose-ai-tools/commit/fd334e897a09a0bbf6de2b05d083a4e235950fdd))
* **vscode,daemon:** cancellation gate, classloader URL ordering, restart command, self-diagnostic logs ([#353](https://github.com/yschimke/compose-ai-tools/issues/353)) ([bf8e279](https://github.com/yschimke/compose-ai-tools/commit/bf8e27969abf6cebe25c985eaf82240517de5963))
* **vscode:** deliberate daemon/gradle switch on save (no more parallel renders) ([#331](https://github.com/yschimke/compose-ai-tools/issues/331)) ([6b854bb](https://github.com/yschimke/compose-ai-tools/commit/6b854bbd28857b81be49b4c4a0175bd5c2a5975b))
* **vscode:** empty history when unscoped + read() through live scope ([#351](https://github.com/yschimke/compose-ai-tools/issues/351)) ([7e91a7d](https://github.com/yschimke/compose-ai-tools/commit/7e91a7d61bf2c20e9d3f6709be2242516174efa0))
* **vscode:** guard post-warm daemon refresh ([#502](https://github.com/yschimke/compose-ai-tools/issues/502)) ([0f9d439](https://github.com/yschimke/compose-ai-tools/commit/0f9d439b49e4b72b122d2b00f145796911c37960))
* **vscode:** hide live preview title overlay ([#513](https://github.com/yschimke/compose-ai-tools/issues/513)) ([53798ba](https://github.com/yschimke/compose-ai-tools/commit/53798baa7d4b9dfd5d879ae98def102ccf643951))
* **vscode:** ignore generated preview scope ([#512](https://github.com/yschimke/compose-ai-tools/issues/512)) ([82440e0](https://github.com/yschimke/compose-ai-tools/commit/82440e0bee4acd227fd79744d1b0a1d014d60eb1))
* **vscode:** keep daemon reconcile scoped ([#523](https://github.com/yschimke/compose-ai-tools/issues/523)) ([fab40e5](https://github.com/yschimke/compose-ai-tools/commit/fab40e5ec39b3974ad12b60dd09ac93d59f88ab5))
* **vscode:** keep startup previews steady ([#515](https://github.com/yschimke/compose-ai-tools/issues/515)) ([9c16e99](https://github.com/yschimke/compose-ai-tools/commit/9c16e992ccaa81c9ff5a8d4778b3abb75ab5f429))
* **vscode:** no layout shift on refresh; auto-render stale source; no stale-image flash ([#369](https://github.com/yschimke/compose-ai-tools/issues/369)) ([5b4261e](https://github.com/yschimke/compose-ai-tools/commit/5b4261e9e7752e34f13177d20d3b35f3a5aad43a))
* **vscode:** recompile before notifying daemon of save ([#342](https://github.com/yschimke/compose-ai-tools/issues/342)) ([d309d0e](https://github.com/yschimke/compose-ai-tools/commit/d309d0ec68b52aa9987e04d0419465ca635cabfe))
* **vscode:** reconcile daemon preview ids before render ([#521](https://github.com/yschimke/compose-ai-tools/issues/521)) ([7d39555](https://github.com/yschimke/compose-ai-tools/commit/7d39555e46f60cbd1e902ff83fa1eeb9a4aab050))
* **vscode:** reserve a row for the progress strip instead of overlaying the toolbar ([#358](https://github.com/yschimke/compose-ai-tools/issues/358)) ([a48b8fa](https://github.com/yschimke/compose-ai-tools/commit/a48b8faa9e15ed071b5b2e150cf94309482994c4))
* **vscode:** scope history to focused preview, dblclick-to-focus ([#343](https://github.com/yschimke/compose-ai-tools/issues/343)) ([48e02a0](https://github.com/yschimke/compose-ai-tools/commit/48e02a0125b23550dadc5e2f954b3b8145617177))
* **vscode:** stop progress bar getting stuck after a slow refresh ([#364](https://github.com/yschimke/compose-ai-tools/issues/364)) ([710a705](https://github.com/yschimke/compose-ai-tools/commit/710a705d1205bc1757ca546309b4d49fe2c31e12))
* **vscode:** surface live fallback mode ([#510](https://github.com/yschimke/compose-ai-tools/issues/510)) ([bdea5d9](https://github.com/yschimke/compose-ai-tools/commit/bdea5d909177ec36015ed2c235b20db1e7614a85))


### Performance Improvements

* **vscode:** long-running git cat-file --batch for preview_main lookups ([#372](https://github.com/yschimke/compose-ai-tools/issues/372)) ([a763a75](https://github.com/yschimke/compose-ai-tools/commit/a763a75ad99473dc603cacb6474f4d50de4a0f73))


### Reverts

* **mcp:** drop speculative --attach-data-product CLI flag ([#434](https://github.com/yschimke/compose-ai-tools/issues/434)) ([8233cd9](https://github.com/yschimke/compose-ai-tools/commit/8233cd97c28b61ea55527d805dc0d1578e723497))

## [0.8.12](https://github.com/yschimke/compose-ai-tools/compare/v0.8.11...v0.8.12) (2026-04-29)


### Bug Fixes

* **vscode:** find nested modules + silence cancel-as-failure noise ([#304](https://github.com/yschimke/compose-ai-tools/issues/304)) ([3bf73e4](https://github.com/yschimke/compose-ai-tools/commit/3bf73e4ffd28f286f2a300935dc6e362069e83ea))

## [0.8.11](https://github.com/yschimke/compose-ai-tools/compare/v0.8.10...v0.8.11) (2026-04-29)


### Features

* **resource-preview:** themed monochrome + squircle adaptive-icon captures ([#294](https://github.com/yschimke/compose-ai-tools/issues/294)) ([e0ff21e](https://github.com/yschimke/compose-ai-tools/commit/e0ff21e625ae3c2448f3e94bad7e3c039e8c8659))
* **vscode:** add AndroidManifest CodeLens for icon attributes ([#272](https://github.com/yschimke/compose-ai-tools/issues/272)) ([0d1647b](https://github.com/yschimke/compose-ai-tools/commit/0d1647b30df1443561a82f583f7988a2deb842ed))

## [0.8.10](https://github.com/yschimke/compose-ai-tools/compare/v0.8.9...v0.8.10) (2026-04-26)


### Bug Fixes

* **diff-bot:** perceptual filter for resource captures ([#287](https://github.com/yschimke/compose-ai-tools/issues/287)) ([646d6fa](https://github.com/yschimke/compose-ai-tools/commit/646d6fae2dcd3af1cc22943770b0c3d5a4a0a4bf))

## [0.8.9](https://github.com/yschimke/compose-ai-tools/compare/v0.8.8...v0.8.9) (2026-04-26)


### Features

* **actions:** include resource diffs in PR preview comments ([#269](https://github.com/yschimke/compose-ai-tools/issues/269)) ([2852250](https://github.com/yschimke/compose-ai-tools/commit/285225016f61a70187e03addc843d8be5b8ec5f4))
* **cli:** add publish-images subcommand for preview_pr-style branch pushes ([#274](https://github.com/yschimke/compose-ai-tools/issues/274)) ([7c6102c](https://github.com/yschimke/compose-ai-tools/commit/7c6102c73632e2c8cea616f20f08631da63516a4))
* **cli:** add share-gist subcommand for markdown + image attachments ([#271](https://github.com/yschimke/compose-ai-tools/issues/271)) ([c2a602a](https://github.com/yschimke/compose-ai-tools/commit/c2a602a05dd5bc7d6f310df14f522f7fa743d661))
* **cli:** doctor surfaces the applied plugin version ([#268](https://github.com/yschimke/compose-ai-tools/issues/268)) ([5d4d893](https://github.com/yschimke/compose-ai-tools/commit/5d4d893c6f07959aaccaf054dce8bcbb71bf9723))
* **render:** android XML resource previews (vector / AVD / adaptive icon) ([#259](https://github.com/yschimke/compose-ai-tools/issues/259)) ([da187a6](https://github.com/yschimke/compose-ai-tools/commit/da187a6598620a98796dbded404fc270899fad83))
* **render:** stage Android resource renders into preview_main ([#267](https://github.com/yschimke/compose-ai-tools/issues/267)) ([e7405f9](https://github.com/yschimke/compose-ai-tools/commit/e7405f9b3273f1153d1e10b23f63a5aa03fe37e4))


### Bug Fixes

* **ci:** stop install smoke test racing release uploads ([#261](https://github.com/yschimke/compose-ai-tools/issues/261)) ([8aed84e](https://github.com/yschimke/compose-ai-tools/commit/8aed84e23811b660e4f2a151e729d7670d682457))
* **cli:** publish-images branch-name allowlist + refname validation ([#278](https://github.com/yschimke/compose-ai-tools/issues/278)) ([66e5cb4](https://github.com/yschimke/compose-ai-tools/commit/66e5cb4ebc041aec7da0416e03da316a61a36a4d))
* **diff-bot:** perceptual filter for sha-different-but-AA-identical previews ([#270](https://github.com/yschimke/compose-ai-tools/issues/270)) ([476d0aa](https://github.com/yschimke/compose-ai-tools/commit/476d0aa18b34ae457288037cb318469cadaa02e3))
* **diff:** tolerate empty / missing baselines.json in preview-comment action ([#273](https://github.com/yschimke/compose-ai-tools/issues/273)) ([4840346](https://github.com/yschimke/compose-ai-tools/commit/484034686389a90625069474c0e2d8886d705e75))
* **plugin:** align Hamcrest on renderer classpath; doctor flags 2.x/1.3 skew ([#282](https://github.com/yschimke/compose-ai-tools/issues/282)) ([d86ee97](https://github.com/yschimke/compose-ai-tools/commit/d86ee97aabd99f5839b6edc172e254b9f97c371a))

## [0.8.8](https://github.com/yschimke/compose-ai-tools/compare/v0.8.7...v0.8.8) (2026-04-26)


### Features

* **a11y:** legend right of screenshot, inline merged children ([#257](https://github.com/yschimke/compose-ai-tools/issues/257)) ([81b4937](https://github.com/yschimke/compose-ai-tools/commit/81b4937c1fa3fa8273c08fecf0c2999921f52aa8))
* **renderer:** paint synthetic system bars when showSystemUi = true ([#258](https://github.com/yschimke/compose-ai-tools/issues/258)) ([bd73749](https://github.com/yschimke/compose-ai-tools/commit/bd73749797ed1bc4bbb042740ed98f9ccd56f3d0))

## [0.8.7](https://github.com/yschimke/compose-ai-tools/compare/v0.8.6...v0.8.7) (2026-04-26)


### Bug Fixes

* **plugin:** route com.android.kotlin.multiplatform.library through the desktop renderer ([#254](https://github.com/yschimke/compose-ai-tools/issues/254)) ([315a961](https://github.com/yschimke/compose-ai-tools/commit/315a961a9e47737e7085dfc9a3e7c260939374b3))

## [0.8.6](https://github.com/yschimke/compose-ai-tools/compare/v0.8.5...v0.8.6) (2026-04-26)


### Bug Fixes

* **plugin:** walk a copyRecursive() so transitive detection doesn't lock parent configs ([#244](https://github.com/yschimke/compose-ai-tools/issues/244)) ([5c5b518](https://github.com/yschimke/compose-ai-tools/commit/5c5b5184e37c904618b8aee800e66de397d5cda7))

## [0.8.5](https://github.com/yschimke/compose-ai-tools/compare/v0.8.4...v0.8.5) (2026-04-26)


### Bug Fixes

* **plugin:** detect transitive @Preview dep in CMP-Android layouts ([#242](https://github.com/yschimke/compose-ai-tools/issues/242)) ([1caf3f9](https://github.com/yschimke/compose-ai-tools/commit/1caf3f927cac71930ecad2c90a9faac59416721e))

## [0.8.4](https://github.com/yschimke/compose-ai-tools/compare/v0.8.3...v0.8.4) (2026-04-26)


### Bug Fixes

* **actions:** pin nested uses: refs so external consumers resolve ([#240](https://github.com/yschimke/compose-ai-tools/issues/240)) ([ade2acd](https://github.com/yschimke/compose-ai-tools/commit/ade2acdb3707f8ca7c946fb4623b524d702870f8))
* **format:** reformat Commands.kt + auto-install git hooks on session start ([#237](https://github.com/yschimke/compose-ai-tools/issues/237)) ([a81c37a](https://github.com/yschimke/compose-ai-tools/commit/a81c37a0fabdeacbaf54e8491f72d975f2c3f2a9))

## [0.8.3](https://github.com/yschimke/compose-ai-tools/compare/v0.8.2...v0.8.3) (2026-04-26)


### Features

* **actions:** add consumer-facing install composite action ([#233](https://github.com/yschimke/compose-ai-tools/issues/233)) ([a64939a](https://github.com/yschimke/compose-ai-tools/commit/a64939aaf2dd07511639dc4c0689f1b85e424163))

## [0.8.2](https://github.com/yschimke/compose-ai-tools/compare/v0.8.1...v0.8.2) (2026-04-26)


### Features

* **install:** add --android-sdk flag for cloud bootstrapping ([#215](https://github.com/yschimke/compose-ai-tools/issues/215)) ([cd58cc5](https://github.com/yschimke/compose-ai-tools/commit/cd58cc543b43ee15d9d68139a410fd673a5ff96b))
* **plugin:** cost-aware shard auto-tuning + LPT bin-packing ([#207](https://github.com/yschimke/compose-ai-tools/issues/207)) ([44b080d](https://github.com/yschimke/compose-ai-tools/commit/44b080d1f7e9bd31757d7964b83c336ef5f09710))
* **plugin:** fail-fast on too-old Gradle at apply time ([#214](https://github.com/yschimke/compose-ai-tools/issues/214)) ([60a04be](https://github.com/yschimke/compose-ai-tools/commit/60a04be8c0def61e21849ba33d309374d51a71cc))
* **plugin:** support AGP 8.x consumers; add agp8-min integration fixture ([#217](https://github.com/yschimke/compose-ai-tools/issues/217)) ([1e4c559](https://github.com/yschimke/compose-ai-tools/commit/1e4c559f3a996c100ab981944fe0476669d70401))
* **renderer:** mark unmerged a11y nodes and surface more semantic state ([#234](https://github.com/yschimke/compose-ai-tools/issues/234)) ([5f0e887](https://github.com/yschimke/compose-ai-tools/commit/5f0e8877e921f3532a51c2f19ce6ebc1a0f76626))


### Bug Fixes

* **cli:** hash GIF previews by first+last frame ([#209](https://github.com/yschimke/compose-ai-tools/issues/209)) ([#231](https://github.com/yschimke/compose-ai-tools/issues/231)) ([0a32deb](https://github.com/yschimke/compose-ai-tools/commit/0a32debd4cf5404e4d2c51537c6888c8c399b8fa))
* **cli:** surface failing renderPreviews tests on build failure ([#224](https://github.com/yschimke/compose-ai-tools/issues/224)) ([96710a4](https://github.com/yschimke/compose-ai-tools/commit/96710a4d6745edc9d108d38676e0daa731a6d956))
* **deps:** hold compose-remote at alpha08 to match remote-material3 alpha02 ([#232](https://github.com/yschimke/compose-ai-tools/issues/232)) ([ec6df08](https://github.com/yschimke/compose-ai-tools/commit/ec6df08df0c3cf0fea7e0c4f9560f1a80cc5e0ba))
* **deps:** update dependency androidx.compose:compose-bom to v2026 ([#206](https://github.com/yschimke/compose-ai-tools/issues/206)) ([5f67f00](https://github.com/yschimke/compose-ai-tools/commit/5f67f001a0c49748f148538cffc531b0fe05d97b))
* **deps:** update gradle minor/patch ([#199](https://github.com/yschimke/compose-ai-tools/issues/199)) ([1290600](https://github.com/yschimke/compose-ai-tools/commit/12906003270ecf4b1ee502abed134b2e6eae2d11))
* **install:** pre-write Android SDK license hashes instead of `yes |` pipe ([#219](https://github.com/yschimke/compose-ai-tools/issues/219)) ([f0535b8](https://github.com/yschimke/compose-ai-tools/commit/f0535b8c272c35a262dd61ad56742471363a3c29))
* **plugin:** accept org.jetbrains.compose.ui:ui-tooling-preview as @Preview signal ([#220](https://github.com/yschimke/compose-ai-tools/issues/220)) ([222eb69](https://github.com/yschimke/compose-ai-tools/commit/222eb69c6f85417738db2a0a4ed15ed7190e6cb2))
* **renderer:** support PreviewAnimationClock 1.11 constructor shape ([#228](https://github.com/yschimke/compose-ai-tools/issues/228)) ([04745df](https://github.com/yschimke/compose-ai-tools/commit/04745df5a1a770b68069bd4b54e248220841f859))

## [0.8.1](https://github.com/yschimke/compose-ai-tools/compare/v0.8.0...v0.8.1) (2026-04-25)


### Features

* **ext:** two-tier preview rendering + fix stuck "Building…" banner ([#196](https://github.com/yschimke/compose-ai-tools/issues/196)) ([e9308fc](https://github.com/yschimke/compose-ai-tools/commit/e9308fce68d2f1fd8e6405b46450ccdb387a025e))

## [0.8.0](https://github.com/yschimke/compose-ai-tools/compare/v0.7.12...v0.8.0) (2026-04-25)


### Features

* **renderer:** @AnimatedPreview annotation + GIF + curve sidecar ([#183](https://github.com/yschimke/compose-ai-tools/issues/183)) ([b0d4674](https://github.com/yschimke/compose-ai-tools/commit/b0d46741fe931e8451983ac127d9a0870aa7b6d9))
* **renderer:** ANI legend with matched colours, skip dynamic previews ([#193](https://github.com/yschimke/compose-ai-tools/issues/193)) ([8aa8388](https://github.com/yschimke/compose-ai-tools/commit/8aa838835570ed2b5af359c9f02472ecd8432463))


### Bug Fixes

* keep .a11y.png siblings during stale-render cleanup ([#185](https://github.com/yschimke/compose-ai-tools/issues/185)) ([c69617f](https://github.com/yschimke/compose-ai-tools/commit/c69617fac443542099934eb4f746cb2c3f25097d))
* **renderer:** plot IntSize/IntOffset animation values correctly ([#192](https://github.com/yschimke/compose-ai-tools/issues/192)) ([0af9231](https://github.com/yschimke/compose-ai-tools/commit/0af9231356f29de50b5ae219f3fe9b016c729e46))


### Miscellaneous Chores

* release 0.8.0 ([444d934](https://github.com/yschimke/compose-ai-tools/commit/444d93479c11c692936df22cc4e6310bff895626))

## [0.7.12](https://github.com/yschimke/compose-ai-tools/compare/v0.7.11...v0.7.12) (2026-04-24)


### Features

* **renderer:** realistic scroll shape for ScrollMode.GIF ([#180](https://github.com/yschimke/compose-ai-tools/issues/180)) ([9efb72d](https://github.com/yschimke/compose-ai-tools/commit/9efb72dd2fdeb5bf98323be964fff700b8f30d4f))

## [0.7.11](https://github.com/yschimke/compose-ai-tools/compare/v0.7.10...v0.7.11) (2026-04-24)


### Features

* **plugin:** composePreview.manageDependencies opt-out ([#179](https://github.com/yschimke/compose-ai-tools/issues/179)) ([31e560a](https://github.com/yschimke/compose-ai-tools/commit/31e560a65c4284c1435047b78441d8777a2d0957))


### Bug Fixes

* **install:** reuse pre-installed JDK 21 on Claude Cloud instead of forcing JDK 17 ([#174](https://github.com/yschimke/compose-ai-tools/issues/174)) ([2199334](https://github.com/yschimke/compose-ai-tools/commit/219933448da8167890b7fbe0252e348ad4ac1f71))
* **install:** translate $https_proxy into JAVA_TOOL_OPTIONS in cloud mode ([#176](https://github.com/yschimke/compose-ai-tools/issues/176)) ([d397cbd](https://github.com/yschimke/compose-ai-tools/commit/d397cbd4aae26c7aa337bbc716f83be87781d3ae))
* **plugin:** widen dep-jar filter + fail fast when @Preview not on classpath ([#162](https://github.com/yschimke/compose-ai-tools/issues/162)) ([#178](https://github.com/yschimke/compose-ai-tools/issues/178)) ([a00553e](https://github.com/yschimke/compose-ai-tools/commit/a00553ea6e08ae381d129f50fc482b13855ff157))
* **renderer:** wear anchor-based stitch + wire sample-wear tests into CI ([#177](https://github.com/yschimke/compose-ai-tools/issues/177)) ([c32e450](https://github.com/yschimke/compose-ai-tools/commit/c32e450158cec70c704d417048c0918e817c407a))

## [0.7.10](https://github.com/yschimke/compose-ai-tools/compare/v0.7.9...v0.7.10) (2026-04-24)


### Bug Fixes

* **doctor:** drop GitHub Packages credential + probe checks ([#170](https://github.com/yschimke/compose-ai-tools/issues/170)) ([80b6f2e](https://github.com/yschimke/compose-ai-tools/commit/80b6f2e8652e32d1deeefe103977227ac87fe042))
* **renderer:** mask pinned-bottom chrome off intermediate LONG slices ([#173](https://github.com/yschimke/compose-ai-tools/issues/173)) ([6e73810](https://github.com/yschimke/compose-ai-tools/commit/6e7381003ded99027c360b29b3b56c9b7e921dfe))

## [0.7.9](https://github.com/yschimke/compose-ai-tools/compare/v0.7.8...v0.7.9) (2026-04-23)


### Features

* **install:** one-shot skill + CLI bundle for Claude Code cloud ([#164](https://github.com/yschimke/compose-ai-tools/issues/164)) ([6719665](https://github.com/yschimke/compose-ai-tools/commit/67196655019196072a39cad873ab3bb8f0fc8b92))
* **plugin:** composePreview.failOnEmpty flag + discovery diagnostics ([#168](https://github.com/yschimke/compose-ai-tools/issues/168)) ([d8d41e7](https://github.com/yschimke/compose-ai-tools/commit/d8d41e710c47e7f663324f4a0a16da7df50f40b4))


### Bug Fixes

* **doctor:** gate GitHub Packages check on actual consumer usage ([#166](https://github.com/yschimke/compose-ai-tools/issues/166)) ([f6a8b51](https://github.com/yschimke/compose-ai-tools/commit/f6a8b51ca958d7fd2f68e6104b3d2b463a5ccb15))
* **renderer:** reset scroll before LONG/GIF in multi-mode captures ([#167](https://github.com/yschimke/compose-ai-tools/issues/167)) ([67a68f9](https://github.com/yschimke/compose-ai-tools/commit/67a68f98f3310ea39e222fffe5fb1956c11886d0))

## [0.7.8](https://github.com/yschimke/compose-ai-tools/compare/v0.7.7...v0.7.8) (2026-04-23)


### Bug Fixes

* **cli:** resolve nested-module manifests via projectDir ([#157](https://github.com/yschimke/compose-ai-tools/issues/157)) ([#160](https://github.com/yschimke/compose-ai-tools/issues/160)) ([d34c6dd](https://github.com/yschimke/compose-ai-tools/commit/d34c6dd2eb4112e582788556480670a3530c25eb))
* **renderer:** stretch GIF scroll to ~2s for a typical Wear app ([#155](https://github.com/yschimke/compose-ai-tools/issues/155)) ([eecb6fd](https://github.com/yschimke/compose-ai-tools/commit/eecb6fd3ba0c3d2ca1630efa74047ec0db68551c))

## [0.7.7](https://github.com/yschimke/compose-ai-tools/compare/v0.7.6...v0.7.7) (2026-04-22)


### Bug Fixes

* **ithinkihaveacat:** move sdk/graphicsMode to robolectric.properties ([#142](https://github.com/yschimke/compose-ai-tools/issues/142)) ([#151](https://github.com/yschimke/compose-ai-tools/issues/151)) ([91b8032](https://github.com/yschimke/compose-ai-tools/commit/91b80320c4d61aa41c808f2560691495ca341270))

## [0.7.6](https://github.com/yschimke/compose-ai-tools/compare/v0.7.5...v0.7.6) (2026-04-22)


### Features

* **doctor:** surface triage diagnostics for renderPreviews bug reports ([#149](https://github.com/yschimke/compose-ai-tools/issues/149)) ([9b22c39](https://github.com/yschimke/compose-ai-tools/commit/9b22c3993deec3634d96bd2733bc9bcbeede144f))


### Bug Fixes

* **ci:** keep PR preview images resolving after merge ([#146](https://github.com/yschimke/compose-ai-tools/issues/146)) ([434f92e](https://github.com/yschimke/compose-ai-tools/commit/434f92e09ca8243c50dcc1c42ca17913126a52d6))
* **ext:** blank preview panel when scoped .kt is no longer visible ([#148](https://github.com/yschimke/compose-ai-tools/issues/148)) ([637eb0a](https://github.com/yschimke/compose-ai-tools/commit/637eb0a91c47caa329e3cbe16f334072303ef445))

## [0.7.5](https://github.com/yschimke/compose-ai-tools/compare/v0.7.4...v0.7.5) (2026-04-21)


### Features

* **plugin:** derive human-readable filenames for @PreviewParameter fan-outs ([#140](https://github.com/yschimke/compose-ai-tools/issues/140)) ([c746cf5](https://github.com/yschimke/compose-ai-tools/commit/c746cf53f59abbbf233accf34b84d7cce512ca37))

## [0.7.4](https://github.com/yschimke/compose-ai-tools/compare/v0.7.3...v0.7.4) (2026-04-20)


### Bug Fixes

* **plugin:** support com.android.library on AGP 9.x ([#136](https://github.com/yschimke/compose-ai-tools/issues/136)) ([#137](https://github.com/yschimke/compose-ai-tools/issues/137)) ([c46a54a](https://github.com/yschimke/compose-ai-tools/commit/c46a54a48243daaea24fad8ccdda0b0f87ea69c2))

## [0.7.3](https://github.com/yschimke/compose-ai-tools/compare/v0.7.2...v0.7.3) (2026-04-19)


### Features

* **vscode:** detect applied plugin via sidecar marker + catalog alias ([#130](https://github.com/yschimke/compose-ai-tools/issues/130)) ([c6b4b8e](https://github.com/yschimke/compose-ai-tools/commit/c6b4b8e9bea4a7559bbaea72a4edccd045ec700f))

## [0.7.2](https://github.com/yschimke/compose-ai-tools/compare/v0.7.1...v0.7.2) (2026-04-19)


### Features

* **renderer:** support @PreviewParameter fan-out across Android + Desktop ([#126](https://github.com/yschimke/compose-ai-tools/issues/126)) ([075c6ad](https://github.com/yschimke/compose-ai-tools/commit/075c6ad96d381e54de38099a084095dffcdc6be0))
* **sample:** sample-remotecompose — both Remote Compose preview shapes ([#127](https://github.com/yschimke/compose-ai-tools/issues/127)) ([8842ebb](https://github.com/yschimke/compose-ai-tools/commit/8842ebbc386a1828543645d85273f7f1ed3dea8a))

## [0.7.1](https://github.com/yschimke/compose-ai-tools/compare/v0.7.0...v0.7.1) (2026-04-19)


### Features

* **fonts:** render GoogleFont previews correctly under Robolectric ([#116](https://github.com/yschimke/compose-ai-tools/issues/116)) ([8e7603c](https://github.com/yschimke/compose-ai-tools/commit/8e7603c8952d84902461b09a74f20f57e5bfa353))
* **fonts:** transparent DeviceFontFamilyName → GoogleFont swap ([#125](https://github.com/yschimke/compose-ai-tools/issues/125)) ([ba22f06](https://github.com/yschimke/compose-ai-tools/commit/ba22f06d416bbaed69c64a857e0f7999bd01677b))


### Bug Fixes

* **annotations:** new ScrollMode.GIF — animated scroll captures ([#113](https://github.com/yschimke/compose-ai-tools/issues/113)) ([f0b72ab](https://github.com/yschimke/compose-ai-tools/commit/f0b72ab19381c736421e88cd30b6e405129f9464))
* **ci:** publish to Open VSX even when Marketplace publish fails ([156e2ed](https://github.com/yschimke/compose-ai-tools/commit/156e2ed402054ec78245308db5cc48cd0c38af2e))
* **doctor:** flag Gradle versions below AGP 9.1.x's floor ([#115](https://github.com/yschimke/compose-ai-tools/issues/115)) ([1459123](https://github.com/yschimke/compose-ai-tools/commit/14591230ee6e03ce89c02bb574fc92fddc0ab7fb))
* **fonts:** showcase Roboto/Roboto Flex/Google Sans Flex/Lobster Two ([#118](https://github.com/yschimke/compose-ai-tools/issues/118)) ([94cec90](https://github.com/yschimke/compose-ai-tools/commit/94cec90a72371d5827305c29639e13a34bea9014))
* **plugin:** co-exist with com.android.compose.screenshot ([#111](https://github.com/yschimke/compose-ai-tools/issues/111)) ([16af238](https://github.com/yschimke/compose-ai-tools/commit/16af238d7e3fb945b0288c8bc41f0be7ead80fef))
* **release-please:** drop stale release-as override pinning 0.7.0 ([7786478](https://github.com/yschimke/compose-ai-tools/commit/7786478c6823792f2e2e12a7fcb25b70deb62b40))
* **renderer:** replace only the animating tail with settled final LONG frame ([#124](https://github.com/yschimke/compose-ai-tools/issues/124)) ([e9e5f0b](https://github.com/yschimke/compose-ai-tools/commit/e9e5f0b09241fb05c8b682be27532d672ed1904f))

## [0.7.0](https://github.com/yschimke/compose-ai-tools/compare/v0.6.2...v0.7.0) (2026-04-19)


### ⚠ BREAKING CHANGES

* **annotations:** multi-mode @ScrollingPreview ([#104](https://github.com/yschimke/compose-ai-tools/issues/104))

### Features

* **annotations:** multi-mode @ScrollingPreview ([#104](https://github.com/yschimke/compose-ai-tools/issues/104)) ([11bcd2a](https://github.com/yschimke/compose-ai-tools/commit/11bcd2a26f2a0f429e44bfaa17dbcfb24a5542a5))
* auto-publish VS Code extension to Marketplace and Open VSX on release ([ca3964c](https://github.com/yschimke/compose-ai-tools/commit/ca3964c700f9d6b9e6252fe14d752ddc8046f5d5))


### Bug Fixes

* **ci:** expand multi-capture previews in PR diff bot ([#106](https://github.com/yschimke/compose-ai-tools/issues/106)) ([9c39a27](https://github.com/yschimke/compose-ai-tools/commit/9c39a273469ed4e90498e26c0d316746e3a94e00))
* **renderer:** settle post-scroll animations before final LONG slice ([#110](https://github.com/yschimke/compose-ai-tools/issues/110)) ([5439cb0](https://github.com/yschimke/compose-ai-tools/commit/5439cb037f1d9fdcc992579d3fd5cbc132027bb4))

## [0.6.2](https://github.com/yschimke/compose-ai-tools/compare/v0.6.1...v0.6.2) (2026-04-19)


### Bug Fixes

* **vscode:** detect JRE-without-jlink and suggest a real JDK ([#101](https://github.com/yschimke/compose-ai-tools/issues/101)) ([4f2b5ae](https://github.com/yschimke/compose-ai-tools/commit/4f2b5aee7ac61e81a0434a89f1f0b366db7899c6))

## [0.6.1](https://github.com/yschimke/compose-ai-tools/compare/v0.6.0...v0.6.1) (2026-04-18)


### Bug Fixes

* **renderer:** stitch LONG scroll slices by pixel content, not reported offsets ([#100](https://github.com/yschimke/compose-ai-tools/issues/100)) ([040f433](https://github.com/yschimke/compose-ai-tools/commit/040f4335d609fea095b1fa736c9b321013b61bb6))
* **vscode:** stop webview going blank after successful refresh ([#97](https://github.com/yschimke/compose-ai-tools/issues/97)) ([6400226](https://github.com/yschimke/compose-ai-tools/commit/64002262009512edcf1cf26a11cf2965b7a203fa))

## [0.6.0](https://github.com/yschimke/compose-ai-tools/compare/v0.5.0...v0.6.0) (2026-04-18)


### Features

* **doctor:** print concise findings from composePreviewDoctor task ([#92](https://github.com/yschimke/compose-ai-tools/issues/92)) ([79ac91d](https://github.com/yschimke/compose-ai-tools/commit/79ac91d3559ba86afc09f9fb37ecd0734ec4ad04))
* **plugin:** make Wear preview rendering robust for real-world consumers ([#94](https://github.com/yschimke/compose-ai-tools/issues/94)) ([ec36863](https://github.com/yschimke/compose-ai-tools/commit/ec3686339332ae0e1a76e632ff2ee6fb3138c538))

## [0.5.0](https://github.com/yschimke/compose-ai-tools/compare/v0.4.0...v0.5.0) (2026-04-18)


### Features

* **a11y:** add opt-in ATF accessibility checks for previews ([#58](https://github.com/yschimke/compose-ai-tools/issues/58)) ([1271d3b](https://github.com/yschimke/compose-ai-tools/commit/1271d3b6bbc25fb299b21c8c1d3f13216ed8fcc3))
* **a11y:** annotated screenshot overlay + interactive VSCode legend ([#63](https://github.com/yschimke/compose-ai-tools/issues/63)) ([5b525fa](https://github.com/yschimke/compose-ai-tools/commit/5b525fa7e90f1808d0214dd3fb155572ab63787e))
* **capture:** unify animation / scroll variants as Preview.captures ([#72](https://github.com/yschimke/compose-ai-tools/issues/72)) ([876828f](https://github.com/yschimke/compose-ai-tools/commit/876828f4c4e227eadf365ec137dd4ae99889887f))
* **cli:** surface multi-capture, brief JSON, --changed-only ([#76](https://github.com/yschimke/compose-ai-tools/issues/76)) ([c887519](https://github.com/yschimke/compose-ai-tools/commit/c887519253d5497fb83d9c27c179a217e748a79b))
* **devices:** per-device density + 60-device coverage from ComposablePreviewScanner ([#70](https://github.com/yschimke/compose-ai-tools/issues/70)) ([bf2dc94](https://github.com/yschimke/compose-ai-tools/commit/bf2dc944bc210f94fee1e0156ce929ad547bd3ea))
* **doctor:** surface AndroidX compat mismatches in CLI and VS Code ([#66](https://github.com/yschimke/compose-ai-tools/issues/66)) ([8397a06](https://github.com/yschimke/compose-ai-tools/commit/8397a06ae5d93366f4364fdfe37ab24609036fcd))
* **doctor:** warn when tracked AndroidX libs are behind head ([#85](https://github.com/yschimke/compose-ai-tools/issues/85)) ([2db6faa](https://github.com/yschimke/compose-ai-tools/commit/2db6faa2b91a37431ad4b3e288149eb673516ce9))
* **renderer:** deterministic frame budget via paused mainClock ([#62](https://github.com/yschimke/compose-ai-tools/issues/62)) ([ffd4f19](https://github.com/yschimke/compose-ai-tools/commit/ffd4f19d1712f25903dedc5e77129cd74b5537ca))
* **renderer:** honour reduceMotion for @ScrollingPreview LONG captures ([#88](https://github.com/yschimke/compose-ai-tools/issues/88)) ([6a1c366](https://github.com/yschimke/compose-ai-tools/commit/6a1c366be9cdb6fa779f6122db71787bfc167838))
* **renderer:** mirror Compose's LocalScrollCaptureInProgress for scroll captures ([#86](https://github.com/yschimke/compose-ai-tools/issues/86)) ([2419d44](https://github.com/yschimke/compose-ai-tools/commit/2419d449d8067d61536bedb2fd0b6cf349936f06))
* **renderer:** per-preview clock control via @RoboComposePreviewOptions ([#67](https://github.com/yschimke/compose-ai-tools/issues/67)) ([0d659bf](https://github.com/yschimke/compose-ai-tools/commit/0d659bf3f9b2ddd2eaf4718decbfecc5fd8c469e))
* **renderer:** tile previews get black bg + auto round crop ([#68](https://github.com/yschimke/compose-ai-tools/issues/68)) ([465e3ca](https://github.com/yschimke/compose-ai-tools/commit/465e3cac50875068f5d1dbea6dfb8e50d0ef5c3e))
* **renderer:** wrap @Preview to intrinsic size, Android-Studio style ([#74](https://github.com/yschimke/compose-ai-tools/issues/74)) ([c6a4aa0](https://github.com/yschimke/compose-ai-tools/commit/c6a4aa06316ca2efe89563ecc7f5742fcfa40038))
* **scroll:** @ScrollingPreview annotation with scroll-to-end capture ([#69](https://github.com/yschimke/compose-ai-tools/issues/69)) ([a9baed6](https://github.com/yschimke/compose-ai-tools/commit/a9baed69279d804d61445c20ded4daf6924cd460))
* **scroll:** stitched capture for @ScrollingPreview(mode = LONG) ([#78](https://github.com/yschimke/compose-ai-tools/issues/78)) ([fea2360](https://github.com/yschimke/compose-ai-tools/commit/fea2360c010dd856250f862104fe3bf6ded95cbe))


### Bug Fixes

* **actions:** handle versioned envelope from compose-preview show --json ([#80](https://github.com/yschimke/compose-ai-tools/issues/80)) ([c754121](https://github.com/yschimke/compose-ai-tools/commit/c75412134188a10b36ec73f9dacd90c404a75eba))
* **discovery:** pin DEFAULT_DENSITY on wrap-content previews ([#75](https://github.com/yschimke/compose-ai-tools/issues/75)) ([5bc2aaf](https://github.com/yschimke/compose-ai-tools/commit/5bc2aafe74613fdb69c3decb9ae6078006a1bb38))
* **plugin:** silence VFS watcher warning and make doctor task config-cache safe ([#87](https://github.com/yschimke/compose-ai-tools/issues/87)) ([1169b47](https://github.com/yschimke/compose-ai-tools/commit/1169b47087899f53cea60e8b926f026376e32e79))
* **renderer:** don't poison consumer classpath with newer AndroidX ([#60](https://github.com/yschimke/compose-ai-tools/issues/60)) ([e2de3b8](https://github.com/yschimke/compose-ai-tools/commit/e2de3b84a1e098dc1ce54750c7b9cb12ba8d455f))
* **vscode:** stop the jumpy preview render loop ([#64](https://github.com/yschimke/compose-ai-tools/issues/64)) ([0a09165](https://github.com/yschimke/compose-ai-tools/commit/0a09165e1829192e6e0048d48c1205939ebdba8f))
* **vscode:** suppress plugin-not-applied nudge for worktree files ([#71](https://github.com/yschimke/compose-ai-tools/issues/71)) ([ea7f5d5](https://github.com/yschimke/compose-ai-tools/commit/ea7f5d5f340cafc53ba8f83312c82c3bc9bfaadd))


### Reverts

* re-enable Roborazzi ActionBar workaround ([#79](https://github.com/yschimke/compose-ai-tools/issues/79)) ([#82](https://github.com/yschimke/compose-ai-tools/issues/82)) ([588b34e](https://github.com/yschimke/compose-ai-tools/commit/588b34ecb9094f11b1bc566babc2e6863a47ccfc))

## [0.4.0](https://github.com/yschimke/compose-ai-tools/compare/v0.3.5...v0.4.0) (2026-04-17)


### Features

* **vscode:** warn when Gradle plugin isn't applied ([#55](https://github.com/yschimke/compose-ai-tools/issues/55)) ([e558893](https://github.com/yschimke/compose-ai-tools/commit/e55889396ed72737f5cdfad8fbc1d58e63d9b415))

## [0.3.5](https://github.com/yschimke/compose-ai-tools/compare/v0.3.4...v0.3.5) (2026-04-17)


### Bug Fixes

* **plugin:** declare renders dir as output of Android renderPreviews ([#46](https://github.com/yschimke/compose-ai-tools/issues/46)) ([2dce507](https://github.com/yschimke/compose-ai-tools/commit/2dce507fef893c7b33816094c94bceb13dbd6614))
* surface and fail loudly when preview renders don't land ([#42](https://github.com/yschimke/compose-ai-tools/issues/42)) ([244ac55](https://github.com/yschimke/compose-ai-tools/commit/244ac55744a56e205ee51667d2c3fe3094c3744b))
