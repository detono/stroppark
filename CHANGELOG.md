# Changelog

## [1.5.4](https://github.com/detono/stroppark/compare/v1.5.3...v1.5.4) (2026-11-29)


### Bug Fixes

* android auto refreshes parking and chargers while visible ([1869b1d](https://github.com/detono/stroppark/commit/1869b1dfa025755043a54e893175105621845097))
* charger spinner no longer hangs when a sync is skipped ([35d6208](https://github.com/detono/stroppark/commit/35d62087a204fcb989260fdd8e254bcd8733cec2))
* delta charger sync no longer duplicates connectors ([8b593be](https://github.com/detono/stroppark/commit/8b593be450317533b8c213eda8dc9f73ca2ea841))
* now the uiState gets updated if permission gets granted ([3448316](https://github.com/detono/stroppark/commit/3448316134a88f5cd719f2050b6b8b79415d196b))
* propagate charger sync failures instead of silently completing ([8b593be](https://github.com/detono/stroppark/commit/8b593be450317533b8c213eda8dc9f73ca2ea841))
* release charger sync lock only once when there are no changes ([8b593be](https://github.com/detono/stroppark/commit/8b593be450317533b8c213eda8dc9f73ca2ea841))


### Performance Improvements

* map and sort chargers off the main thread ([35d6208](https://github.com/detono/stroppark/commit/35d62087a204fcb989260fdd8e254bcd8733cec2))

## [1.5.3](https://github.com/detono/stroppark/compare/v1.5.2...v1.5.3) (2026-04-03)


### Bug Fixes

* location should now be taken into account for android auto integration ([447a6d2](https://github.com/detono/stroppark/commit/447a6d24fade0f7e5647b6dc9a5719a8b16ca8d7))
* myLocationButtonEnabled to true so location can position itself on map ([51a9159](https://github.com/detono/stroppark/commit/51a9159982c26c41de5420eeb1e5503be08ed10a))
* when user gives location it should now correctly calculate distances ([d525a2b](https://github.com/detono/stroppark/commit/d525a2b2c034bbcd3c826e9502221c0986033960))

## [1.5.2](https://github.com/detono/stroppark/compare/v1.5.1...v1.5.2) (2026-04-01)


### Bug Fixes

* resolve maps API key not injected in release builds ([baa38fa](https://github.com/detono/stroppark/commit/baa38fad6420be0ca17c0eabe5b72e9364468a76))

## [1.5.1](https://github.com/detono/stroppark/compare/v1.5.0...v1.5.1) (2026-04-01)


### Bug Fixes

* hopefully fixes the android auto "unexpected error" ([cd94752](https://github.com/detono/stroppark/commit/cd94752e0ae1781071cf83a44c98c305a847a518))

## [1.5.0](https://github.com/detono/stroppark/compare/v1.4.0...v1.5.0) (2026-03-31)


### Features

* android auto ([#17](https://github.com/detono/stroppark/issues/17)) ([3a1d139](https://github.com/detono/stroppark/commit/3a1d13938c2d5ad81143a1bd96459fdfe68f7f8f))

## [1.4.0](https://github.com/detono/stroppark/compare/v1.3.0...v1.4.0) (2026-03-26)


### Features

* Google maps integration ([#15](https://github.com/detono/stroppark/issues/15)) ([8249317](https://github.com/detono/stroppark/commit/8249317afe25c2589038cf4e2d0c62c15466296f))

## [1.3.0](https://github.com/detono/stroppark/compare/v1.2.4...v1.3.0) (2026-03-26)


### Features

* follow user's continuously ([bd28a72](https://github.com/detono/stroppark/commit/bd28a7259a3fc19649b2a58ee1bd8ffcd1a2d8bc))
* follow user's continuously ([18cb099](https://github.com/detono/stroppark/commit/18cb09940e39e6d6d6ad082e28deedd8177531e8))
* user now sees information when loading lots of chargers instead of infinite loading symbol ([84f1aa6](https://github.com/detono/stroppark/commit/84f1aa6851251f6aa3c1c8a723456ee1313b2ca8))


### Bug Fixes

* added bottom content padding value to avoid error hiding last item ([3a28e81](https://github.com/detono/stroppark/commit/3a28e81ef8d8c0842ca1be7567adc4f472a952aa))
* first chargers were never inserted ([15ccba4](https://github.com/detono/stroppark/commit/15ccba4709bfc3f019f08165be32a953613a30bb))


### Performance Improvements

* increased perceived performance with flowOn IO & changing limit to 2k ([6fd8e9e](https://github.com/detono/stroppark/commit/6fd8e9ef7a801cb341a373d2d57a9d31698ba094))
* use safer tryLock & also ask in parallel 5k chargers at a time to speed up time ([e833223](https://github.com/detono/stroppark/commit/e833223204b13b58fed511f20dff6f3055d000f9))

## [1.2.4](https://github.com/detono/stroppark/compare/v1.2.3...v1.2.4) (2026-03-23)


### Bug Fixes

* api key wasn't being handled by workflow to publish ([7f25023](https://github.com/detono/stroppark/commit/7f25023c70e6921b816c51ec1260dcf29f75728c))

## [1.2.3](https://github.com/detono/stroppark/compare/v1.2.2...v1.2.3) (2026-03-23)


### Bug Fixes

* crash of chargers due to singleton ([e2102b5](https://github.com/detono/stroppark/commit/e2102b594114aab956f80376c8b8f59be6a148ef))

## [1.2.2](https://github.com/detono/stroppark/compare/v1.2.1...v1.2.2) (2026-03-23)


### Bug Fixes

* proguard fixing which created crash ([8f60b85](https://github.com/detono/stroppark/commit/8f60b852e664da052eb2850fcee64af20e4e6984))

## [1.2.1](https://github.com/detono/stroppark/compare/v1.2.0...v1.2.1) (2026-03-23)


### Bug Fixes

* removed ad_id in manifest ([0d0f72e](https://github.com/detono/stroppark/commit/0d0f72eaaa0804838714b902a469510830575567))

## [1.2.0](https://github.com/detono/stroppark/compare/v1.1.0...v1.2.0) (2026-03-22)


### Features

* add Crashlytics for error tracking and analytics ([5d5dcb2](https://github.com/detono/stroppark/commit/5d5dcb2b0e3f99c76293eac60c66df22e52bab40))


### Bug Fixes

* changes the rules proguard rules ([9aac5de](https://github.com/detono/stroppark/commit/9aac5de41f1580016bb497d027e629a964fa1f6f))
* fixed the workflow for ci/cd ([262db7a](https://github.com/detono/stroppark/commit/262db7adf2e4f60c039aca270efa4853460f23f8))
* fixed the workflow for ci/cd ([9e70b7f](https://github.com/detono/stroppark/commit/9e70b7fd99561aa1d746858ac767ec4e99383e7b))

## [1.1.0](https://github.com/detono/stroppark/compare/v1.0.0...v1.1.0) (2026-03-20)


### Features

* test force push to internal ([98705ea](https://github.com/detono/stroppark/commit/98705eae18f6ff3a4bf77e86bbecb7326950792a))
* testing on push & push to play store ([ce404b5](https://github.com/detono/stroppark/commit/ce404b5b98875d96786956465de17c642dc7dfb6))

## 1.0.0 (2026-03-20)


### Features

* **icon:** changed the app icon from default to another ([4cb458c](https://github.com/detono/stroppark/commit/4cb458c55b460152e25b8b32369b9a04de12c0ce))


### Bug Fixes

* **ChargerViewModelTests:** fixed tests so that it works with the refactored ChargerViewModel ([8239f4c](https://github.com/detono/stroppark/commit/8239f4c4841aa0d67684214a63574ba58f9a51da))
* **cicd:** the test ([ad3759f](https://github.com/detono/stroppark/commit/ad3759fa0dbf9f680972596f2c93cf1f4f2b28a9))
* **gradle:** only load localprop if it exists ([62891ea](https://github.com/detono/stroppark/commit/62891ea2de1b10f837e82cc782e2cd3e10489739))
* **gradle:** only load localprop if it exists ([358990a](https://github.com/detono/stroppark/commit/358990a1e73d22c42a03a3fd36aff76d0ad66ca0))
* **readme:** fixed shield link ([c67d66e](https://github.com/detono/stroppark/commit/c67d66ede8897e7873c81830dcc23c928b58d3f1))


### Performance Improvements

* **api:** implement paginated fetching for chargers & only fetch chargers modified since last sync ([8e7d05a](https://github.com/detono/stroppark/commit/8e7d05aa6e6f502114dfac122e4a28da37838110))
* **api:** implement paginated fetching for chargers & only fetch chargers modified since last sync ([58a1813](https://github.com/detono/stroppark/commit/58a18134ce00a73f4a6b7238144c7fe660fabe37))
* **ktor:** set timeout for ktor requests ([0c263be](https://github.com/detono/stroppark/commit/0c263beed5254264b822f226aea5449378501b37))
