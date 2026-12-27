# Changelog
All notable changes to this project will be documented in this file.

The format is based on [Keep a Changelog](http://keepachangelog.com/en/1.0.0/) and this project adheres to [this versioning scheme](https://gist.github.com/cech12/69319028e88c50349a6b044000a6607b).

## [26.4-7.3.0.0] - 2026-12-27
### Changed
- updated to Minecraft 26.4 and 26.4.1 (Fabric 0.169.4+26.4, NeoForge 26.4.0.34-beta)
- updated BucketLib to 26.4-5.4.0.0

## [26.3-7.2.0.1] - 2026-12-27
### Changed
- updated BucketLib to 26.3-5.3.0.2

### Fixed
- creative tab listed a milk bucket although milking is disabled, this is fixed by the required BucketLib version
- config numbers that do not fit into an integer were cut off instead of limited to the maximum (Fabric/Quilt) #110
- the name of the fluid tag `ceramicbucket:ceramic_cracking` was not translated #111

## [26.3-7.2.0.0] - 2026-10-01
### Changed
- updated to Minecraft 26.3 (Fabric 0.161.0+26.3, NeoForge 26.3.0.39-beta)
- updated BucketLib to 26.3-5.3.0.1
- updated Cloth Config support (26.3.159) (Fabric/Quilt)
- updated ModMenu support (21.0.0) (Fabric/Quilt)

## [26.2-7.1.0.0] - 2026-06-19
### Changed
- updated to Minecraft 26.2 (Fabric 0.152.2+26.2, NeoForge 26.2.0.6-beta, Forge 65.0.0)
- updated BucketLib to 26.2-5.2.0.0
- updated Cloth Config support (26.2.155) (Fabric/Quilt)
- updated ModMenu support (20.0.0-beta.3) (Fabric/Quilt)

## [26.1-7.0.0.0] - 2026-05-05
### Changed
- Updated to Minecraft 26.1 (Fabric 0.145.1+26.1, NeoForge 26.1.0.19-beta)
- Updated BucketLib to 26.1-5.0.0.0
- Updated Cloth Config support (26.1.154) (Fabric/Quilt)
- Updated ModMenu support (18.0.0-alpha.8) (Fabric/Quilt)

## [1.21.11-6.7.0.0] - 2026-04-24
### Changed
- Updated to Minecraft 1.21.11 (Fabric 0.141.3+1.21.11, NeoForge 21.11.42)
- Updated BucketLib to 1.21.11-4.7.0.3
- Updated Cloth Config support (21.11.153) (Fabric/Quilt)
- Updated ModMenu support (17.0.0) (Fabric/Quilt)

## [1.21.9-6.6.0.0] - 2026-04-22
### Changed
- Updated to Minecraft 1.21.9 (Fabric 0.134.1+1.21.9, NeoForge 21.9.16-beta)
- Updated BucketLib to 1.21.9-4.6.0.0
- Updated Cloth Config support (20.0.149) (Fabric/Quilt)
- Updated ModMenu support (16.0.1) (Fabric/Quilt)

## [1.21.7-6.5.0.0] - 2026-04-18
### Changed
- Updated to Minecraft 1.21.7 (Fabric 0.129.0+1.21.7, NeoForge 21.7.25-beta)
- Updated BucketLib to 1.21.7-4.5.0.0
- Updated Cloth Config support (19.0.147) (Fabric/Quilt)
- Updated ModMenu support (15.0.2) (Fabric/Quilt)

## [1.21.5-6.4.0.0] - 2026-04-18
### Changed
- Updated to Minecraft 1.21.5 (Fabric 0.120.0+1.21.5, NeoForge 21.5.97)
- Updated BucketLib to 1.21.5-4.4.0.0
- Updated Cloth Config support (18.0.145) (Fabric/Quilt)
- Updated ModMenu support (14.0.2) (Fabric/Quilt)

## [1.21.4-6.3.0.0] - 2026-04-17
### Changed
- Updated to Minecraft 1.21.4 (Fabric 0.116.0+1.21.4, NeoForge 21.4.157)
- Updated BucketLib to 1.21.4-4.3.0.1
- Updated Cloth Config support (17.0.144) (Fabric/Quilt)
- Updated ModMenu support (13.0.3) (Fabric/Quilt)

## [1.21.3-6.2.0.0] - 2025-01-29
### Changed
- Updated to Minecraft 1.21.3 (Fabric 0.107.0+1.21.3, Neoforge 21.3.56)
- (Forge support is still not available until the capability system is re-added)
- Updated BucketLib to 1.21.3-4.2.0.4
- Updated Cloth Config support (16.0.141) (Fabric/Quilt)
- Updated ModMenu support (12.0.0) (Fabric/Quilt)

## [1.21-6.1.1.0] - 2024-08-30
### Changed
- number config options are now text fields instead of sliders (Fabric)

## [1.21-6.1.0.0] - 2024-07-14
### Changed
- updated NeoForge to 21.0.94-beta
- updated BucketLib to 1.21-4.1.0.0
- the `config` directory is used for the default configuration (NeoForge)

### Fixed
- crashed on startup with NeoForge (caused by a breaking change in 21.0.82-beta)

## [1.21-6.0.0.0] - 2024-06-21
### Changed
- Updated to Minecraft 1.21 (Fabric 0.100.3+1.21, Neoforge 21.0.20-beta)
- (Forge support is still not available until the capability system is re-added)
- Updated BucketLib to 1.21-4.0.0.1
- Updated Cloth Config support (15.0.127) (Fabric/Quilt)
- Updated ModMenu support (11.0.0) (Fabric/Quilt)

## [1.20.6-5.3.0.0] - 2024-06-20
### Changed
- Updated to Minecraft 1.20.6 (Fabric 0.98.0+1.20.6, Neoforge 20.6.119)
- Removed Forge support until the capability system is re-added
- Updated BucketLib to 1.20.6-3.3.0.3
- Updated Cloth Config support (14.0.126) (Fabric/Quilt)
- Updated ModMenu support (10.0.0-beta.1) (Fabric/Quilt)

### Fixed
- fixed known issue: max stack size was not taken into account and defaulted to 1 (Fabric)

## [1.20.4-5.2.0.0] - 2024-05-11
### Added
- add Fabric (>=0.96.11+1.20.4) support (Fabric, Quilt)

### Changed
- updated BucketLib to 1.20.4-3.2.0.2
- break temperature can also be configured to be negative (Deactivation by setting a number larger than the hottest fluid)
- changed the config descriptions to be more precisely

### Known issues
- Fabric: max stack size of 16 is not taken into account and defaults to 1

## [1.20.4-5.1.0.0] - 2024-01-29
- Update to Minecraft 1.20.4 (Forge 49.0.22, Neoforge 20.4.138-beta)
- Update BucketLib to 1.20.4-3.1.0.0

## [1.20.2-5.0.0.0] - 2024-01-03
### Changed
- Update to Forge 48.1.0 & Neoforge 20.2.86
- Update BucketLib to 1.20.2-3.0.0.4
- Move to Multiloader mod template to support Forge and Neoforge

## [1.20.2-4.2.0.0] - 2023-10-16
### Changed
- update and move back to Forge 1.20.2-48.0.23 (from NeoForge) until it is stable

## [1.20.1-4.1.0.0] - 2023-08-09
### Changed
- Changed Forge to NeoForge 1.20.1-47.1.54 (compatible with Forge 47.1.0)
- Updated BucketLib mod to 1.20.1-2.3.0.0

## [1.20.1-4.0.0.0] - 2023-06-14
### Changed
- Update to Forge 1.20.1-47.0.1 #69
- Update BucketLib mod to 1.20-2.1.0.0 #69

## [1.19.3-3.2.1.0] - 2023-01-06
### Added
- Added Portuguese Translation (thanks to alofh) #65

## [1.19.3-3.2.0.0] - 2023-01-02
### Changed
- Update to Forge 1.19.3-44.0.41
- Update BucketLib mod to 1.19.3-1.1.0.0

## [1.19-3.1.0.0] - 2022-07-06
### Changed
- Update to Forge 1.19-41.0.62 #62
- Update BucketLib mod to 1.19-1.0.0.0 #62

## [1.18.2-3.0.4.0] - 2022-05-15
### Changed
- Update to Forge 1.18.2-40.0.18
- Update BucketLib mod to 1.18.2-0.5.3.2

## [1.18.2-3.0.3.0] - 2022-03-03
### Changed
- Update to Forge 1.18.2-40.0.2
- Update BucketLib mod to 1.18.2-0.5.1.0

## [1.18.1-3.0.2.0] - 2022-02-08
### Changed
- Update BucketLib mod to 1.18.1-0.4.0.0

### Added
- config option to add durability to ceramic buckets. #48 (thanks to doctor_unknown for the idea)

## [1.18.1-3.0.1.0] - 2022-01-29
### Changed
- Update BucketLib mod to 1.18.1-0.3.2.0

### Fixed
- textures of entity buckets of other mods did not work correctly
- milk bucket was not registered correctly when a mod enables milk fluid
- fixed dispense behaviour for buckets filled with entities or blocks
- filled buckets could be stacked in special cases

## [1.18.1-3.0.0.0] - 2022-01-27
### Changed
- Update mod to Forge 1.18.1-39.0.0 (fix Log4J security issue)
- Mod needs BucketLib mod to work
- Hint: Updating from an earlier mod version could cause issues with existing buckets (milk & entities could be removed)

### Added
- Milking Goats #35
- Axolotls can be obtained with ceramic buckets #35
- Powder Snow interaction #35
- Lava can be placed in Cauldrons #35

### Removed
- extra items for fluid, entity & milk buckets where removed

## [1.16.5-2.7.0.1] - 2021-08-21
### Added
- Russian and Ukrainian translation (thanks to vstannumdum aka DMHYT) #59
- some more automated tests

## [1.16.5-2.7.0] - 2021-06-26
### Changed
- Update mod to Forge 1.16.5-36.1.0 to fix some small issues
- add ceramic items to item tag itemfilters:check_nbt to support the mods FTB Quests & Item Filters (thanks to ItayKisous for the report) #58
- change order of Minecraft version and mod version to fit [Forge Recommended Versioning](https://mcforge.readthedocs.io/en/latest/conventions/versioning/)
- Item capabilities are cached now for a slightly better performance
- change mappings to official channel
- add some automated tests to test the mod functionalities automatically

## [2.6.4_1.16] - 2021-06-22
### Added
- Support Alex's Mobs version 1.11.0 (two new entities)

## [2.6.3_1.16] - 2021-06-20
### Added
- Support Fins And Trails version 1.6.0 (new entity, some changed textures)

## [2.6.2_1.16] - 2021-06-12
### Added
- Support Cindershell entity of Creatures And Beats mod #57

### Changed
- Using the translation key of the fluid attributes to support the fluid translations of Create mod #49 (thanks to imliterallydoingthistoreportabug for the report and PepperCode1 for the help)

## [2.6.1_1.16] - 2021-05-28
### Added
- add support of 1 new mob of "Fins and Trails" mod (Gopjet) #55
- add support of the axolotl of "Caves and Cliffs Mod, 1.17 concept"
- add support of the axolotl of "Caves and Cliffs Backport" mod #56

## [2.6.0_1.16] - 2021-04-27
### Added
- add support of the 2 new mobs of Alex's Mobs mod #52
- add support of the 1 new mob of Upgrade Aquatic mod #50

### Changed
- change pike texture of Upgrade Aquatic mod #50
- change 4 textures of Fins and Trails mod #51

### Fixed
- Empty ceramic buckets cannot interact any longer with tanks with less than 1000mb. #53 (thanks to benbenlaw for the report)
- Filled ceramic buckets cannot interact with tanks with less than 1000mb empty space.

## [2.5.7_1.16] - 2021-02-09
### Added
- Add support for Fins and Trails mod.

## [2.5.6_1.16] - 2021-01-18
### Added
- Support the Forge milk addition

## [2.5.5_1.16] - 2021-01-13
### Changed
- Ceramic bucket coloring was adapted to terracotta colors.
- Tactical Fishing advancement is now triggered when a fish is caught with a ceramic bucket.

## [2.5.4_1.16] - 2021-01-11
### Added
- fish buckets of Alex's Mobs, Environmental and The Undergarden are now compatible (thanks to bloche1871 for the hint)

## [2.5.3_1.16] - 2021-01-10
### Added
- Support mods which are adding other cauldrons #44 (thanks to benbenlaw for the report)

## [2.5.2_1.16] - 2020-12-20
### Fixed
- fix possible server crash #42 (thanks to ClaudiusMinimus)

## [2.5.1_1.16] - 2020-12-08
### Changed
- enhance nbt handling for better mod compatibility
- infinity enchanted buckets are not looking cracked if filled with breaking fluid
- infinity enchanted buckets in crafting recipes are now working like intended

### Fixed
- bugfix: infinity enchanted buckets could be enchanted with infinity again

## [2.5.0_1.16] - 2020-12-06
### Added
- Ceramic Buckets can be dyed like leather armor (thanks to pandrian29 for the idea)

### Changed
- reworked textures of Ceramic Buckets

## [2.4.0_1.16] - 2020-09-10
### Added
- Slime Bucket of Quark mod is supported now
- fluid tag "ceramicbucket:ceramic_cracking" added
- All fluids listed there are breaking a ceramic bucket unrelated to the ceramicBucketBreakTemperature config.
- fluid tag "ceramicbucket:infinity_enchantable" added
- This tag has only an effect if infinityEnchantmentEnabled config is enabled.

### Removed
- corresponding infinityEnchantmentFluids config removed

## [2.3.2_1.16] - 2020-11-12
### Fixed
- Bugfix: Server crash when right-clicking an entity with a ceramic bucket #36 (thanks to nanonestor for reporting this issue)

## [2.3.1_1.16] - 2020-11-07
### Added
- add config option to define fluids that can be enchanted with Infinity (default: water)

## [2.3.0_1.16] - 2020-11-03
### Added
- add possibility to enchant filled ceramic buckets with infinity (only for multiplying fluids like water)
- add a config option for enabling this infinity enchantment (default disabled)

### Changed
- config has been moved to serverconfig folder of each savegame for consistent configuration
- entity buckets are displayed independently of the configuration

## [2.2.1_1.16] - 2020-10-28
### Added
- Water and Lava can be added to Botany Pots with ceramic buckets (since BotanyPots-1.16.3-5.1.9)
- Support entity buckets of Axolotl mod (when it is released for 1.16)

## [2.2.0_1.16] - 2020-10-21
### Added
- Fish buckets of other mods can now be supported.
- Milking entities with a Ceramic Bucket can now be enabled/disabled via config.
- support for fish buckets of Aquaculture 2
- support for fish buckets of Upgrade Aquatic
- support for fish bucket of Combustive Fishing

### Fixed
- soundfix of cauldron interaction

### Removed
- removed forge fluid tags of water and lava (changed recipes to use the corresponding vanilla tags)

## [2.1.1_1.16] - 2020-10-08
### Added
- added config option to disable fish obtaining with ceramic buckets
- if fish obtaining is disabled there are no ceramic fish buckets in creative tab and JEI

### Fixed
- bugfix: a fish of another mod was maybe transformed to salmon - fixed

## [2.1.0_1.16] - 2020-10-03
### Added
- filled Ceramic Buckets can now be used as ingredient in data packs (via the item itself or via its contained fluid)
- added compatible recipes for CauldronRecipes, CobblesForDays mod
- added two fluid tags (forge:water, forge:lava)

### Fixed
- When bucket was filled, the empty sound was played - fixed
- there was an error in the logs when jei was installed - fixed

## [2.0.6_1.16] - 2020-09-11
### Added
- blocks that can be waterlogged with other fluids than water are supported now

### Known Bugs
- Icons of filled ceramic buckets are a bit darker in JEI (fixed in jei-1.16.2-7.3.2.28 and later)

## [2.0.5_1.16] - 2020-09-11
### Added
- cauldrons can now be emptied or filled with water using a ceramic bucket

## [2.0.4_1.16] - 2020-09-10
### Added
- fuel recipe for ceramic lava bucket added to JEI (if installed)
- filling recipe added for Tinkers Construct (if installed)

### Removed
- internal change: removed old model files

## [2.0.3_1.16] - 2020-09-08
### Added
- Ceramic bucket filled with lava can now be used as fuel in furnaces. (thanks to NetherStriderMC for reporting this issue)
- It also works for other fluids that have a burn time for their buckets.

## [2.0.2_1.16] - 2020-09-01
### Changed
- Because of a breaking change in Forge 33.0.21 Minecraft 1.16.1 cannot be supported any longer
- requires Forge 33.0.21 or later
- requires Minecraft 1.16.2 or later

## [2.0.1_1.16] - 2020-08-25
### Changed
- Mod supports Minecraft 1.16.2 now
- requires Forge 32.0.108 or later (because of a breaking change in Forge 32.0.106)
- only works until Forge 33.0.20 (because of a breaking change in Forge 33.0.21)

## [2.0.0_1.16] - 2020-08-11
### Changed
Mod is now available for Minecraft 1.16.1! (Only works until Forge 32.0.106)

### Added
- Ceramic Buckets filled with a "too hot" fluid (like lava) are looking cracked
- All fluids and gases of all mods are supported now
- flipped buckets are also supported for all fluids and gases where the density is lower than 0
- Ceramic Milk Buckets can now be used in recipes of Pam's Harvestcraft 2

### Fixed
- reordered filled Ceramic Bucket names (from "Milk Ceramic Bucket" to "Ceramic Milk Bucket"
- not placeable fluids disappeared when the player tried to place it
- some buckets of other mods did not appear in creative tab
- duplicated milk buckets in creative tab
