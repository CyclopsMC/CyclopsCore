# Changelog for Minecraft 26.1.2
All notable changes to this project will be documented in this file.

<a name="26.1.2-1.32.1"></a>
## [26.1.2-1.32.1](https://github.com/CyclopsMC/CyclopsCore/compare/26.1.2-1.32.0...26.1.2-1.32.1) - 2026-12-27 07:19:36

### Fixed
* Fix server crash when loading info books with advancement rewards (#295)

<a name="26.1.2-1.32.0"></a>
## [26.1.2-1.32.0](https://github.com/CyclopsMC/CyclopsCore/compare/26.1.2-1.31.10...26.1.2-1.32.0) - 2026-12-26 14:32:23 +0100

### Added
* Show advancement rewards in info books as checklist (#293)
* Add flow layout and breadcrumbs to info books (#290)
  This improves the display of Integrated Dynamics and EvilCraft's books.
* Add translations through Crowdin

<a name="26.1.2-1.31.10"></a>
## [26.1.2-1.31.10](https://github.com/CyclopsMC/CyclopsCore/compare/26.1.2-1.31.9...26.1.2-1.31.10) - 2026-12-24 09:58:11 +0100

### Fixed
* Fix infobook factories getting lost during parallel mod setup (#281)

<a name="26.1.2-1.31.9"></a>
## [26.1.2-1.31.9](https://github.com/CyclopsMC/CyclopsCore/compare/26.1.2-1.31.8...26.1.2-1.31.9) - 2026-12-21 12:24:42 +0100

### Fixed
* Fix Long quantity overflow in collapsed ingredient collections (#277)

<a name="26.1.2-1.31.8"></a>
## [26.1.2-1.31.8](https://github.com/CyclopsMC/CyclopsCore/compare/26.1.2-1.31.7...26.1.2-1.31.8) - 2026-12-16 09:48:44 +0100

### Fixed
* Fix items thrown to players from far-away positions being lost (#273)
  This is fixes issues with Create Aeronautics.

<a name="26.1.2-1.31.7"></a>
## [26.1.2-1.31.7](https://github.com/CyclopsMC/CyclopsCore/compare/26.1.2-1.31.6...26.1.2-1.31.7) - 2026-12-13 14:07:55 +0100

### Fixed
* Fix lines above blur particle edges (#271), Closes CyclopsMC/EverlastingAbilities#337

<a name="26.1.2-1.31.6"></a>
## [26.1.2-1.31.6](https://github.com/CyclopsMC/CyclopsCore/compare/26.1.2-1.31.5...26.1.2-1.31.6) - 2026-11-21 13:32:12 +0100

### Fixed
* Fix crash in AE2 clients when crafting items using WorldStorage (#264), Closes CyclopsMC/IntegratedDynamics#1793
  This fixes crafting of IntegratedDynamics's Omni-Directional Connectors in AE2.

<a name="26.1.2-1.31.5"></a>
## [26.1.2-1.31.5](https://github.com/CyclopsMC/CyclopsCore/compare/26.1.2-1.31.4...26.1.2-1.31.5) - 2026-11-15 10:02:47 +0100

### Fixed
* Fix loot registry corruption when mods load in parallel (#263)
* Fix duplicate packet IDs when mods load in parallel (#262), Closes #258
* Restrict recipe display regex requests from clients (#261), Closes GHSA-8469-hgvj-5g4r
* Limit list and map sizes and avoid class init when decoding packets (#260), Closes GHSA-4jfp-83qj-mr8r
* Improve concurrency robustness of Map packet codec
  This also adds more detailed error logging for when it fails again.
  Related to #258

<a name="26.1.2-1.31.4"></a>
## [26.1.2-1.31.4](https://github.com/CyclopsMC/CyclopsCore/compare/26.1.2-1.31.3...26.1.2-1.31.4) - 2026-10-31 13:33:20 +0100

### Fixed
* Make SingleCache#get thread-safe to fix random crashes (#257), Closes #256
* Fix incorrect key binding labels being shown in appendices (#255)

<a name="26.1.2-1.31.3"></a>
## [26.1.2-1.31.3](https://github.com/CyclopsMC/CyclopsCore/compare/26.1.2-1.31.2...26.1.2-1.31.3) - 2026-10-10 08:37:22 +0200

### Fixed
* Fix Forge configurable type actions not always being set (#253)
  Closes CyclopsMC/EverlastingAbilities#329

<a name="26.1.2-1.31.2"></a>
## [26.1.2-1.31.2](https://github.com/CyclopsMC/CyclopsCore/compare/26.1.2-1.31.1...26.1.2-1.31.2) - 2026-10-01 16:54:56 +0200

### Fixed
* Fix Fabric crash when rendering fluids without tint source (#250)
  Closes CyclopsMC/Flopper#47

<a name="26.1.2-1.31.1"></a>
## [26.1.2-1.31.1](https://github.com/CyclopsMC/CyclopsCore/compare/26.1.2-1.31.0...26.1.2-1.31.1) - 2026-09-27 07:35:32 +0200

### Fixed
* Fix DeferredHolderCommon delegates not being references on Forge (#245)
* Register the damage-indicated fluid container handler at the lowest priority (#246)
  This fixes EvilCraft's creative blood drop to sometimes not work.

<a name="26.1.2-1.31.0"></a>
## [26.1.2-1.31.0](https://github.com/CyclopsMC/CyclopsCore/compare/26.1.2-1.30.4...26.1.2-1.31.0) - 2026-09-11 19:05:24 +0200

### Added
* Hash an ingredient key once per index update (#241)
  This is done using a new `compute` function on `IIngredientMapMutable`.

### Changed
* Avoid redundant HashMap lookup in IngredientMapWrappedAdapter.iterator() (#232)
  Improves performance in IntegratedTerminals
* Hash an ingredient key once per index update (#239)
* Improve ItemStack hashing and classified ingredient lookup performance (#238)

<a name="26.1.2-1.30.4"></a>
## [26.1.2-1.30.4](https://github.com/CyclopsMC/CyclopsCore/compare/26.1.2-1.30.3...26.1.2-1.30.4) - 2026-09-05 12:47:48 +0200

### Fixed
* Make the scrolling container reach the last row of a multi-column grid (#236)
* Fix infobook crash when hovering the top-left corner on recipe pages (#237)
* Fix DimPos being persisted under a hardcoded NBT key (#235)

<a name="26.1.2-1.30.3"></a>
## [26.1.2-1.30.3](https://github.com/CyclopsMC/CyclopsCore/compare/26.1.2-1.30.2...26.1.2-1.30.3) - 2026-08-24 17:30:29 +0200

### Fixed
* Fix GUIs not opening when player is forced into a crouching pose (#233)
  Closes CyclopsMC/IntegratedDynamics#1695

<a name="26.1.2-1.30.2"></a>
## [26.1.2-1.30.2](https://github.com/CyclopsMC/CyclopsCore/compare/26.1.2-1.30.1...26.1.2-1.30.2) - 2026-07-28 16:55:07 +0200

### Fixed
* Fix EntityHelpers not spawning any entities
  Closes CyclopsMC/EvilCraft#1239
  Regression due to CyclopsMC/EvilCraft#1102

<a name="26.1.2-1.30.1"></a>
## [26.1.2-1.30.1](https://github.com/CyclopsMC/CyclopsCore/compare/26.1.2-1.30.0...26.1.2-1.30.1) - 2026-06-28 14:08:16 +0200

### Fixed
* Fix capacity-based fluid capability not taking into account stack size

<a name="26.1.2-1.30.0"></a>
## [26.1.2-1.30.0](https://github.com/CyclopsMC/CyclopsCore/compare/26.1.2-1.29.9...26.1.2-1.30.0) - 2026-06-14 13:02:01 +0200

### Added
* Add SlotSingleIngredient

<a name="26.1.2-1.29.9"></a>
## [26.1.2-1.29.9](https://github.com/CyclopsMC/CyclopsCore/compare/26.1.2-1.29.8...26.1.2-1.29.9) - 2026-05-22 11:20:34 +0200

### Added
* Add translations through Crowdin (#230)

### Changed
* Migrate from simulation to transaction logic in IngredientStorageHelpers

### Fixed
* Do class instance check before casting capabilities (#231)
  This ensures that a ClassCastException won't be generated to improve performance

<a name="26.1.2-1.29.8"></a>
## [26.1.2-1.29.8](https://github.com/CyclopsMC/CyclopsCore/compare/26.1.2-1.29.7...26.1.2-1.29.8) - 2026-05-03 06:50:28 +0200

### Fixed
* Fix fluid helper crashes on empty fluid handler resources

<a name="26.1.2-1.29.7"></a>
## [26.1.2-1.29.7](https://github.com/CyclopsMC/CyclopsCore/compare/26.1.2-1.29.6...26.1.2-1.29.7) - 2026-04-29 19:45:35 +0200

### Fixed
* Fix crash when registering GUIs on Fabric, Closes CyclopsMC/ColossalChests#200

<a name="26.1.2-1.29.6"></a>
## [26.1.2-1.29.6](https://github.com/CyclopsMC/CyclopsCore/compare/26.1.2-1.29.5...26.1.2-1.29.6) - 2026-04-28 19:44:31 +0200

### Fixed
* Fix active arrows on disabled WidgetNumberFields

<a name="26.1.2-1.29.5"></a>
## [26.1.2-1.29.5] - 2026-04-20 19:57:09 +0200

Initial 26.1.2 release
