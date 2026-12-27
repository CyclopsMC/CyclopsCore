# Changelog for Minecraft 1.21.1
All notable changes to this project will be documented in this file.

<a name="1.21.1-1.31.1"></a>
## [1.21.1-1.31.1](https://github.com/CyclopsMC/CyclopsCore/compare/1.21.1-1.31.0...1.21.1-1.31.1) - 2026-12-27 07:18:08

### Fixed
* Fix server crash when loading info books with advancement rewards (#295)

<a name="1.21.1-1.31.0"></a>
## [1.21.1-1.31.0](https://github.com/CyclopsMC/CyclopsCore/compare/1.21.1-1.30.6...1.21.1-1.31.0) - 2026-12-26 14:30:53 +0100

### Added
* Show advancement rewards in info books as checklist (#293)
* Add flow layout and breadcrumbs to info books (#290)
  This improves the display of Integrated Dynamics and EvilCraft's books.

<a name="1.21.1-1.30.6"></a>
## [1.21.1-1.30.6](https://github.com/CyclopsMC/CyclopsCore/compare/1.21.1-1.30.5...1.21.1-1.30.6) - 2026-12-24 09:56:11 +0100

### Fixed
* Fix infobook factories getting lost during parallel mod setup (#281)

<a name="1.21.1-1.30.5"></a>
## [1.21.1-1.30.5](https://github.com/CyclopsMC/CyclopsCore/compare/1.21.1-1.30.4...1.21.1-1.30.5) - 2026-12-20 16:34:30 +0100

### Fixed
* Fix Long quantity overflow in collapsed ingredient collections (#277)

<a name="1.21.1-1.30.4"></a>
## [1.21.1-1.30.4](https://github.com/CyclopsMC/CyclopsCore/compare/1.21.1-1.30.3...1.21.1-1.30.4) - 2026-12-16 09:46:26 +0100

### Fixed
* Fix items thrown to players from far-away positions being lost (#273)
  This is fixes issues with Create Aeronautics.

<a name="1.21.1-1.30.3"></a>
## [1.21.1-1.30.3](https://github.com/CyclopsMC/CyclopsCore/compare/1.21.1-1.30.2...1.21.1-1.30.3) - 2026-12-13 14:03:28 +0100

### Fixed
* Fix lines above blur particle edges (#271), Closes CyclopsMC/EverlastingAbilities#337

<a name="1.21.1-1.30.2"></a>
## [1.21.1-1.30.2](https://github.com/CyclopsMC/CyclopsCore/compare/1.21.1-1.30.1...1.21.1-1.30.2) - 2026-11-15 09:57:56 +0100

### Fixed
* Fix loot registry corruption when mods load in parallel (#263)
* Fix duplicate packet IDs when mods load in parallel (#262), Closes #258
* Limit list and map sizes and avoid class init when decoding packets (#260), Closes GHSA-4jfp-83qj-mr8r
* Improve concurrency robustness of Map packet codec
  This also adds more detailed error logging for when it fails again.
  Related to #258

<a name="1.21.1-1.30.1"></a>
## [1.21.1-1.30.1](https://github.com/CyclopsMC/CyclopsCore/compare/1.21.1-1.30.0...1.21.1-1.30.1) - 2026-10-31 13:30:01 +0100

### Fixed
* Fix incorrect key binding labels being shown in appendices (#255)

<a name="1.21.1-1.30.0"></a>
## [1.21.1-1.30.0](https://github.com/CyclopsMC/CyclopsCore/compare/1.21.1-1.29.4...1.21.1-1.30.0) - 2026-09-11 19:01:09 +0200

### Added
* Hash an ingredient key once per index update (#241)
  This is done using a new `compute` function on `IIngredientMapMutable`.

### Changed
* Avoid redundant HashMap lookup in IngredientMapWrappedAdapter.iterator() (#232)
  Improves performance in IntegratedTerminals
* Improve ItemStack hashing and classified ingredient lookup performance (#240)

<a name="1.21.1-1.29.4"></a>
## [1.21.1-1.29.4](https://github.com/CyclopsMC/CyclopsCore/compare/1.21.1-1.29.3...1.21.1-1.29.4) - 2026-09-05 12:43:00 +0200

### Fixed
* Fix infobook crash when hovering the top-left corner on recipe pages (#237)
* Make the scrolling container reach the last row of a multi-column grid (#236)

<a name="1.21.1-1.29.3"></a>
## [1.21.1-1.29.3](https://github.com/CyclopsMC/CyclopsCore/compare/1.21.1-1.29.2...1.21.1-1.29.3) - 2026-08-24 17:28:30 +0200

### Fixed
* Fix GUIs not opening when player is forced into a crouching pose (#233)
  Closes CyclopsMC/IntegratedDynamics#1695

<a name="1.21.1-1.29.2"></a>
## [1.21.1-1.29.2](https://github.com/CyclopsMC/CyclopsCore/compare/1.21.1-1.29.1...1.21.1-1.29.2) - 2026-07-28 16:53:34 +0200

### Fixed
* Fix EntityHelpers not spawning any entities
  Closes CyclopsMC/EvilCraft#1239
  Regression due to CyclopsMC/EvilCraft#1102

<a name="1.21.1-1.29.1"></a>
## [1.21.1-1.29.1](https://github.com/CyclopsMC/CyclopsCore/compare/1.21.1-1.29.0...1.21.1-1.29.1) - 2026-04-28 19:39:06 +0200

### Fixed
* Fix active arrows on disabled WidgetNumberFields

<a name="1.21.1-1.29.0"></a>
## [1.21.1-1.29.0](https://github.com/CyclopsMC/CyclopsCore/compare/1.21.1-1.28.0...1.21.1-1.29.0) - 2026-02-17 10:55:45 +0100

### Added
* Add AND, OR, and NOT logical expression support to NBT path
  Expression such as `(@.a > 5 && @.a < 15) || @.a == 20` or
  `$.items[?(@.min < 10 && @.min > 5)]` can not be executed.
  Closes #210

### Changed
* Modify value if needed when setting minValue in WidgetNumberField

<a name="1.21.1-1.28.0"></a>
## [1.21.1-1.28.0](https://github.com/CyclopsMC/CyclopsCore/compare/1.21.1-1.27.2...1.21.1-1.28.0) - 2025-12-22 13:54:29 +0100

### Added
* Add helpers for registering to structure template pools
  Required for CyclopsMC/EvilCraft#1146
* Add PoiConfigCommon
* Add translations through Crowdin (#213)

<a name="1.21.1-1.27.2"></a>
## [1.21.1-1.27.2](https://github.com/CyclopsMC/CyclopsCore/compare/1.21.1-1.27.1...1.21.1-1.27.2) - 2025-11-11 13:52:44 +0100

### Fixed
* Fix packets always being handled on the main thread
  Related to CyclopsMC/IntegratedCrafting#156

<a name="1.21.1-1.27.1"></a>
## [1.21.1-1.27.1](https://github.com/CyclopsMC/CyclopsCore/compare/1.21.1-1.27.0...1.21.1-1.27.1) - 2025-10-22 16:29:43 +0200

### Fixed
* Fix empty item entities being spawned
  Closes CyclopsMC/IntegratedTunnels#348

<a name="1.21.1-1.27.0"></a>
## [1.21.1-1.27.0](https://github.com/CyclopsMC/CyclopsCore/compare/1.21.1-1.26.2...1.21.1-1.27.0) - 2025-10-07 07:43:29 +0200

### Added
* Add IngredientComponentStorageComposite (required for Integrated Mekanism)

<a name="1.21.1-1.26.2"></a>
## [1.21.1-1.26.2](https://github.com/CyclopsMC/CyclopsCore/compare/1.21.1-1.26.1...1.21.1-1.26.2) - 2025-08-08 20:10:42 +0200

### Changed
* Add translations through Crowdin (#208)
* Update PT_BR localization (#206)

<a name="1.21.1-1.26.1"></a>
## [1.21.1-1.26.1](https://github.com/CyclopsMC/CyclopsCore/compare/1.21.1-1.26.0...1.21.1-1.26.1) - 2025-05-31 19:12:50 +0200

### Fixed
* Fix scrollbar not moving on screen resize
  Closes CyclopsMC/IntegratedDynamics#1515

<a name="1.21.1-1.26.0"></a>
## [1.21.1-1.26.0](https://github.com/CyclopsMC/CyclopsCore/compare/1.21.1-1.25.9...1.21.1-1.26.0) - 2025-05-03 15:27:36 +0200

### Added
* Allow infobooks to be placed in lecterns
  Required for CyclopsMC/IntegratedDynamics#1496 and CyclopsMC/EvilCraft#1110.

<a name="1.21.1-1.25.9"></a>
## [1.21.1-1.25.9](https://github.com/CyclopsMC/CyclopsCore/compare/1.21.1-1.25.8...1.21.1-1.25.9) - 2025-04-12 13:29:59 +0200

### Fixed
* Fix insertion into some slots failing
  Closes CyclopsMC/IntegratedDynamics#1502

<a name="1.21.1-1.25.8"></a>
## [1.21.1-1.25.8](https://github.com/CyclopsMC/CyclopsCore/compare/1.21.1-1.25.7...1.21.1-1.25.8) - 2025-03-24 16:19:02 +0100

### Fixed
* Fix not all key combinations working for key bindings
  Closes CyclopsMC/IntegratedTerminals#166

<a name="1.21.1-1.25.7"></a>
## [1.21.1-1.25.7](https://github.com/CyclopsMC/CyclopsCore/compare/1.21.1-1.25.6...1.21.1-1.25.7) - 2025-02-24 16:19:08 +0100

### Fixed
* Fix EvilCraft entity crash with some mobs, Closes CyclopsMC/EvilCraft#1102

<a name="1.21.1-1.25.6"></a>
## [1.21.1-1.25.6](https://github.com/CyclopsMC/CyclopsCore/compare/1.21.1-1.25.5...1.21.1-1.25.6) - 2025-02-03 20:06:56 +0100

### Added
* Add ja_jp translations
* Add nl_nl translations

### Fixed
* Fix items with empty fluid containers being stored inconsistently
Items with empty fluid containers could be stored in two different ways.
This change ensures that there is only a single canonical way to store
them.
This could cause issues with items from EvilCraft when attempting to
autocraft them and getting them recognized by the system.
Closes CyclopsMC/EvilCraft#1089

<a name="1.21.1-1.25.5"></a>
## [1.21.1-1.25.5](https://github.com/CyclopsMC/CyclopsCore/compare/1.21.1-1.25.4...1.21.1-1.25.5) - 2024-12-06 16:01:04 +0100

### Added
* Add IDynamicModelElementCommon

<a name="1.21.1-1.25.4"></a>
## [1.21.1-1.25.4](https://github.com/CyclopsMC/CyclopsCore/compare/1.21.1-1.25.3...1.21.1-1.25.4) - 2024-11-25 16:00:51 +0100

### Fixed
* Improve client performance of large scrolling containers
  This fixes performance issues when having the gui open of a large Colossal Chest.

<a name="1.21.1-1.25.3"></a>
## [1.21.1-1.25.3](https://github.com/CyclopsMC/CyclopsCore/compare/1.21.1-1.25.2...1.21.1-1.25.3) - 2024-11-19 10:09:18 +0100

### Changed
* Invoke Fabric block explode event before block is removed
  Required for CyclopsMC/ColossalChests#174

<a name="1.21.1-1.25.2"></a>
## [1.21.1-1.25.2](https://github.com/CyclopsMC/CyclopsCore/compare/1.21.1-1.25.1...1.21.1-1.25.2) - 2024-10-23 18:53:06 +0200

### Fixed
* Fix recipe caching not considering different rotations, Closes CyclopsMC/IntegratedTerminals#129

<a name="1.21.1-1.25.1"></a>
## [1.21.1-1.25.1](https://github.com/CyclopsMC/CyclopsCore/compare/1.21.1-1.25.0...1.21.1-1.25.1) - 2024-10-09 19:16:16 +0200

### Added
* Add fluid gui helpers to Forge and Fabric

<a name="1.21.1-1.25.0"></a>
## [1.21.1-1.25.0](https://github.com/CyclopsMC/CyclopsCore/compare/1.21.1-1.24.0...1.21.1-1.25.0) - 2024-10-09 16:48:58 +0200

### Added
* Improve multiloader support
  * Add IBlockExplodedEvent
  * Add ConditionConfigFabric
  * Move ItemStackBlockEntityRendererBase to common
  * Add ConditionConfigForge
  * Port scrolling container to common
  * Port large and indexed inventory to common
  * Move multiblock helpers to common

<a name="1.21.1-1.24.0"></a>
## [1.21.1-1.24.0](https://github.com/CyclopsMC/CyclopsCore/compare/1.21.1-1.23.0...1.21.1-1.24.0) - 2024-09-30 17:01:48 +0200

### Added
* Improve multiloader support
  * Support extended screen handlers in Fabric
  * Add Fabric events for entity join, entity tick, and player join
  * Add ILivingEntityRendererEvent for Fabric
  * Add ILootTableModifyEvent for Fabric
  * Add LootModifierConfigForge
  * Migrate particles to common
  * Add getCraftingRemainingItem to ItemStackHelpers
  * Abstract ContainerTypeData to common
  * Move NamedContainerProviderItem to common
  * Move ItemGui to common
  * Add gui helpers to common
  * Move gui components to common
  * Add ItemInventoryContainerCommon to common
  * Move item location to common
  * Move config command to common
  * Migrate ring of fire and debug command to common
  * Abstract packet handling across mod loaders
  * Allow commands to be registered in common base mod
  * Add world helpers to common

### Changed
* Make DeferredHolderCommon work with IForgeRegistry

### Fixed
* Fix loader-specific configurable types sometimes not working

<a name="1.21.1-1.23.0"></a>
## [1.21.1-1.23.0](https://github.com/CyclopsMC/CyclopsCore/compare/1.21.1-1.22.0...1.21.1-1.23.0) - 2024-09-16 16:41:25 +0200

### Added
* Port advancement criteria to Forge and Fabric
* Add biome modifier config to Forge
* Add entity config to common

### Changed
* Move capacity and energy components to common

### Fixed
* Fix some config registrations for some registries in Forge failing

<a name="1.21.1-1.22.0"></a>
## [1.21.1-1.22.0](https://github.com/CyclopsMC/CyclopsCore/compare/1.21.1-1.21.1...1.21.1-1.22.0) - 2024-09-04 17:21:43 +0200

### Added
* Additions for multiloader support
  * Add crafting helpers to common
  * Move registry manager to common

<a name="1.21.1-1.21.1"></a>
## [1.21.1-1.21.1](https://github.com/CyclopsMC/CyclopsCore/compare/1.21.1-1.21.0...1.21.1-1.21.1) - 2024-09-01 17:31:39 +0200

### Fixed
* Fix config dictionary not being fully populated
  This could cause mods with infobooks still depending on the old configs
  API to miss many book entries.
  Closes CyclopsMC/EvilCraft#1055

<a name="1.21.1-1.21.0"></a>
## [1.21.1-1.21.0](https://github.com/CyclopsMC/CyclopsCore/compare/1.21.1-1.20.5...1.21.1-1.21.0) - 2024-09-01 15:21:27 +0200

### Added
* Additions for multiloader support
  * Implement barebones openMenu helper for Fabric
  * Port base guis and registration to common
  * Add SimpleInventoryCommon
  * Move blocks with guis to common

<a name="1.21.1-1.20.5"></a>
## [1.21.1-1.20.5](https://github.com/CyclopsMC/CyclopsCore/compare/1.21.1-1.20.4...1.21.1-1.20.5) - 2024-08-25 19:41:48 +0200

### Fixed
* Fix invalid config file entry names being generated

<a name="1.21.1-1.20.4"></a>
## [1.21.1-1.20.4](https://github.com/CyclopsMC/CyclopsCore/compare/1.21.1-1.20.3...1.21.1-1.20.4) - 2024-08-24 07:04:11 +0200

### Fixed
* Fix other MinecraftHelpers.* causing crashes at startup

<a name="1.21.1-1.20.3"></a>
## [1.21.1-1.20.3](https://github.com/CyclopsMC/CyclopsCore/compare/1.21.1-1.20.2...1.21.1-1.20.3) - 2024-08-23 11:09:55 +0200

### Fixed
* Fix Helpers.* causing crashes at startup

<a name="1.21.1-1.20.2"></a>
## [1.21.1-1.20.2](https://github.com/CyclopsMC/CyclopsCore/compare/1.21.1-1.20.1...1.21.1-1.20.2) - 2024-08-22 17:48:15 +0200

### Fixed
* Fix MinecraftHelpers.isClientSide causing crashes at startup

<a name="1.21.1-1.20.1"></a>
## [1.21.1-1.20.1](https://github.com/CyclopsMC/CyclopsCore/compare/1.21.1-1.20.0...1.21.1-1.20.1) - 2024-08-20 17:42:51 +0200

### Fixed
* Fix CyclopsCore mod helpers being invoked before mod is initialized, Closes #190

<a name="1.21.1-1.20.0"></a>
## [1.21.1-1.20.0](https://github.com/CyclopsMC/CyclopsCore/compare/1.21.1-1.19.11...1.21.1-1.20.0) - 2024-08-18 12:52:33 +0200

### Changed
* Refactor code to be compatible with NeoForge, Forge, and Fabric.

<a name="1.21.1-1.19.11"></a>
## [1.21.1-1.19.11] - 2024-08-09 21:00:37 +0200

### Fixed
* Update to updated CommonCapabilities API
  Required for CyclopsMC/IntegratedDynamics#1375
