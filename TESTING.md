# Testing

Ceramic Bucket has two automated test levels. Both run in CI for every loader (Fabric, NeoForge) on every pull
request and on pushes to version branches and release tags, and turn the build red on failure. Pushes to branches
with a `/` in their name (e.g. `feature/...`) do not start the CI themselves (the branch filter `*` does not match
`/`), only their pull request does. Pushes and pull requests that only change Markdown files (`**/*.md`) do not start
the CI.

| Level | What it checks | Where it runs |
|---|---|---|
| **GameTests** | Every feature of the mod (see table below) in a real game test server | Gradle (`runGameTestServer`), development environment |
| **Server start test** | The built release jar starts cleanly on a real dedicated server, with and without the optional integrations, with the build and the minimum versions of loader and dependencies (and weekly with the newest versions) | Docker image [itzg/minecraft-server](https://github.com/itzg/docker-minecraft-server) |

In CI (`.github/workflows/cicd-workflow.yml`) the game tests run in the build job right after `./gradlew build`, so
they reuse the Minecraft setup and the compiled classes of the build. The server start test runs after the build (it
needs the release jars), and publishing on a tag only starts when build, game tests and server start test succeeded.
Once a week (`.github/workflows/server-starttest-newest.yml`, also startable manually) the server start test runs with
the newest loader and dependency versions. It does not block releases, but shows when a new loader or dependency
release breaks the mod. GitHub runs scheduled workflows only on the default branch (`26.x`), so the older version
branches (`26.1`, `1.21`, `1.20`, ...) never get the weekly run; start it manually (`workflow_dispatch`) on such a
branch if needed. GitHub deactivates scheduled workflows of public repositories after 60 days without activity in the
repository, and mails about failed scheduled runs only go to the user who last changed the cron line. If the weekly
run is deactivated, enable it again in the Actions tab of the repository.

The CI depends on external services: the shared workflows and the server start script are used from `@main` of
[cech12/MinecraftModActions](https://github.com/cech12/MinecraftModActions), the server start test needs Docker Hub
(image `itzg/minecraft-server`) and the Modrinth API (to resolve the dependency versions). If one of them is not
available, the server start test fails and a release on a tag is not published until the run is repeated.

## Running the tests locally

GameTests (Java 25 toolchain is provisioned by Gradle):

```bash
./gradlew runGameTestServer              # all loaders
./gradlew :fabric:runGameTestServer      # one loader
./gradlew :neoforge:runGameTestServer
```

The task fails if a test fails or if no test was found. A JUnit report is written to
`<loader>/build/gametest-report.xml`, logs are in `<loader>/runs/gametest/logs/`.

Server start test (needs bash, Docker, curl and Python 3.11+; on Windows use WSL or Git Bash with Docker Desktop). The script is
shared by all mods and lives in [cech12/MinecraftModActions](https://github.com/cech12/MinecraftModActions)
(`scripts/server-starttest.sh`):

```bash
./gradlew build
S=https://raw.githubusercontent.com/cech12/MinecraftModActions/main/scripts/server-starttest.sh
curl -fsSL $S | bash -s -- fabric                        # mod + required mods, build versions
curl -fsSL $S | bash -s -- fabric --with-integrations    # + optional integrations
curl -fsSL $S | bash -s -- fabric --versions minimum     # oldest allowed versions (also: newest)
curl -fsSL $S | bash -s -- neoforge
```

The server runs with the Minecraft version of `gradle.properties`. `--versions` chooses the loader and dependency
versions, always within the version ranges of the mod metadata (lower and upper bounds): `build` (default) uses the
versions of `gradle.properties`, `minimum` the oldest versions the mod allows (skipped if they equal the build
versions), `newest` the newest versions. The dependencies are read from the metadata of the jar (`fabric.mod.json`,
`neoforge.mods.toml`): required dependencies are always installed, optional ones (on Fabric
`recommends`/`suggests`, e.g. ModMenu) only with `--with-integrations`. Mod ids with another name on Modrinth are mapped
centrally in `scripts/server-starttest-mods.txt` of MinecraftModActions. The test fails if the server does not log
"Done" within 10 minutes, stops again right after the start, writes a crash report, logs exceptions, mixin errors or
errors mentioning the mod id, or if the mod or one of its dependencies is not in the mod list of the loader. Known
harmless log lines can be excluded in `scripts/server-starttest.allowlist` (one regex per line, in addition to the
built-in ones of the script). Logs and a summary are written to `.server-starttest/<loader>-<versions>-<mode>/`.
`--with-integrations` is skipped (exit 0) for loaders without optional dependencies (currently NeoForge).
To reproduce a failure with another loader version, set `STARTTEST_LOADER_VERSION`.

## How the GameTests are organized

```
common/src/gametest/java/.../gametest/          test logic, only vanilla API (shared by all loaders)
  CeramicBucketGameTests                        central list of all test classes
  tests/*Tests                                  the tests, grouped by feature
  BucketUtils                                   creates and checks buckets with the BucketLib API
  TestUtils, Resources                          helpers (players, creative tabs, tags; reading of client resources)
  Config, ConfigEnvironment                     change the config for a part of a test or for a whole batch
  KnownIssues                                   marks tests that are known to fail on some loaders ("deactivated")
common/src/gametest/resources/data/ceramicbucket/
  test_instance/**.json                         one json per test (structure, environment, max ticks)
  test_environment/*.json                       config values used by the tests
  structure/platform.nbt                        5x4x5 test area with a stone floor
<loader>/src/gametest/                          thin adapter: registers the test functions, changes the config
```

Since Minecraft 1.21.5 test functions are a registry and test instances are data pack entries. The adapters only
register the functions; everything else is plain data. On Fabric the gametest source set is a separate test
mod (`ceramicbucket_gametest`), on NeoForge it is part of the main mod. It is never part of the release jars.

Every test runs with the default config (environment `default`), independently of a local config file. Tests that only
need other values within one tick use `Config.with("OPTION", value, () -> ...)`, tests that wait for later ticks need
their own environment.

The general bucket logic is tested in detail in BucketLib. The tests here check that the bucket of this mod is registered
correctly, that its properties and config options have the documented effect, and the most important interactions, so that
an update of BucketLib or Minecraft cannot break them unnoticed.

### Writing a new test

1. Add a method `public static void myTest(GameTestHelper helper)` to the matching class in `tests/` and register it
   in its `register` method: `tests.add("group/my_test", Class::myTest);`. Call `helper.succeed()` (or use
   `helper.succeedWhen(...)` for tests that need ticks).
2. Add `common/src/gametest/resources/data/ceramicbucket/test_instance/group/my_test.json` (copy an existing one).
   The meta test `meta/every_test_function_has_an_instance` fails if you forget it or if its `function` names another test.
3. Tests that need other config values use `Config.with` or, if they wait for later ticks, another `environment`
   (`test_environment/*.json`). Tests of one environment run together, different environments never run at the same time.
4. Run `./gradlew runGameTestServer` and make sure the test fails if the feature is broken.
5. Add the test to the feature table below.

Pitfalls: the test area is only 4 blocks high and closed by a barrier ceiling, `GameTestHelper#relativePos` returns
wrong positions for tests without rotation (vanilla bug), and `placeAt` uses the item in the hand of the player.

If a test reveals a bug that cannot be fixed in the same change, wrap the assertion in
`KnownIssues.run(helper, "KI-<n>: <description>", Set.of(Platforms.FABRIC), () -> ...)`, add it to "Known issues" and
open an issue. On the listed loaders the test passes (with a warning in the log) while the bug exists and fails as soon
as it is fixed, so the marker is not forgotten. Every failed assertion inside the lambda counts as "the bug is still
there", so only put the assertion of the bug itself into the lambda. Setup and plausibility checks belong before it.

## Features and tests

All test names are relative to `ceramicbucket:`. Every test runs on Fabric and NeoForge. Tests marked with KI-n
are affected by a known issue (see below).

### Filling and emptying

| Feature | Test(s) |
|---|---|
| Water is picked up and placed, the bucket is kept | `fluid/water_is_picked_up_and_placed` |
| Lava can be picked up and cracks the bucket | `fluid/lava_is_picked_up` |
| The bucket breaks when lava is emptied | `fluid/breaks_when_lava_is_emptied` |
| Creative players keep the filled bucket | `fluid/creative_mode_does_not_use_up_the_bucket` |
| The break temperature is configurable | `fluid/break_temperature` |
| Fluids of the tag `ceramicbucket:ceramic_cracking` break the bucket, too | `fluid/fluids_of_the_cracking_tag_break_the_bucket` |
| Powder snow | `block/powder_snow_is_picked_up_and_placed` |
| Water, lava and powder snow cauldrons | `block/cauldrons`, `block/lava_into_cauldron_breaks_the_bucket` |
| Fish, axolotl, tadpole and sulfur cube, can be disabled | `entity/fish_and_other_entities_are_picked_up_and_released`, `entity/fish_obtaining_can_be_disabled` |
| Milking cows, goats and mooshrooms, drinking milk, can be disabled | `milk/milks_animals_and_is_drunk`, `milk/milking_can_be_disabled` |
| Dispensers fill and empty the bucket, a bucket with lava breaks | `dispenser/picks_up_water`, `dispenser/picks_up_lava`, `dispenser/picks_up_powder_snow`, `dispenser/places_water`, `dispenser/places_powder_snow`, `dispenser/releases_salmon`, `dispenser/releases_sulfur_cube`, `dispenser/bucket_with_lava_breaks` |

### Durability and fuel

| Feature | Test(s) |
|---|---|
| Unbreakable by default, a configured durability is used up by emptying | `durability/default_durability`, `durability/configured_durability_is_used_up`, `durability/zero_makes_unbreakable` |
| Config changes apply to existing buckets | `durability/config_applies_to_existing_buckets` |
| Unbreaking can be applied | `durability/can_be_enchanted_with_unbreaking` |
| A bucket with lava is furnace fuel and breaks, empty and water buckets are no fuel | `furnace/lava_bucket_burns_and_breaks`, `furnace/empty_bucket_as_fuel`, `furnace/water_bucket_does_not_burn` |

### Items and recipes

| Feature | Test(s) |
|---|---|
| Empty buckets stack to 16, buckets with different contents are different items | `item/stack_size`, `item/different_contents_do_not_stack` |
| Creative tab "Tools & Utilities" with all contents, without disabled ones | `item/creative_tab_lists_all_contents`, `item/creative_tab_respects_the_config` (KI-3) |
| The unfired clay bucket is in the creative tab "Ingredients" | `item/unfired_clay_bucket_is_in_the_ingredients_tab` |
| The unfired clay bucket is crafted from clay, the ceramic bucket is smelted | `recipe/unfired_clay_bucket_is_crafted_from_clay`, `recipe/ceramic_bucket_is_smelted` |
| Dyeing (all dyes, mixing), the content is kept | `recipe/ceramic_bucket_is_dyed`, `recipe/dyeing_keeps_the_content` |
| Recipes are unlocked by having clay | `recipe/unlocked_by_having_clay` |
| Milk buckets work in recipes and leave the empty bucket, lava buckets leave nothing | `recipe/crafting_remainder` |

### Config and resources

| Feature | Test(s) |
|---|---|
| Defaults, also while the config is not loaded (NeoForge) | `config/default_values`, `config/default_values_while_not_loaded` |
| Values outside the documented ranges are limited | `config/values_are_limited`, `config/huge_values_are_limited` (KI-1) |
| The config screen tooltips (Fabric) show the real defaults and ranges | `config/tooltips_show_defaults_and_ranges` |
| Names are translated in every shipped language, the name contains the content | `resources/names_are_translated`, `resources/english_names` |
| The fluid tag has a translated name | `resources/tag_names_are_translated` (KI-2) |
| Item definitions, models and textures exist | `resources/models_and_textures_exist` |

On NeoForge the config system corrects values outside the range when it loads the file. The adapter applies the same
correction, so there the tests check the range of the config definition, not the loading of a file.

### Test setup

| Feature | Test(s) |
|---|---|
| Every test function has a test instance that runs exactly this function | `meta/every_test_function_has_an_instance` |
| Platform name, loaded mods, environment, missing services | `meta/platform_name_matches_the_loader`, `meta/platform_helper`, `meta/missing_service_fails` |
| The release jar starts on a dedicated server, with and without optional integrations | server start test |

## Known issues

These bugs were found by the tests and are not fixed yet. Their tests are marked with `KnownIssues`.

| Id | Loader | Bug | Cause |
|---|---|---|---|
| KI-1 | Fabric | Config numbers that do not fit into an integer are not limited to the maximum, but cut off (4294967296 becomes 0, so every fluid breaks the bucket) | `FabricConfigHelper` casts the `long` to `int` before `Math.clamp` |
| KI-2 | all | The name of the fluid tag is not translated in recipe viewers | The language files use the key `tag.fluid.woodenbucket.ceramic_cracking` with the mod id of Wooden Bucket |
| KI-3 | all | The creative tab lists a milk bucket although milking is disabled | Bug of BucketLib ([#92](https://github.com/cech12/BucketLib/issues/92)), fixed there after 26.3-5.3.0.1. The marker can be removed with the next BucketLib update |

## Code coverage

Every `runGameTestServer` run measures the coverage of the mod classes with JaCoCo and prints it. The html report is in
`<loader>/build/reports/jacoco/gametest/html/index.html`. State of 26.1.2-7.0.0.0:

| Loader | Lines | Instructions | Branches |
|---|---|---|---|
| Fabric | 95.9% | 96.6% | 50.0% |
| NeoForge | 97.2% | 96.9% | 66.7% |

Not measured: the client classes (`compat`: ModMenu). The rest cannot be reached in a game test: the production
environment and the implicit constructors of the tag holder classes.

## Not tested automatically

| Feature | Why | Manual check |
|---|---|---|
| Item rendering (content, cracks, color) | Client rendering | Start `runClient`, look at an empty, a dyed, a water and a lava bucket |
| Item names in the game | Client language loading (the files are tested) | Switch the language once, check the names |
| Config screen via ModMenu (Fabric) | Client GUI | Mods > Ceramic Bucket > config, change values, reopen |
| Creating and loading the config file | The tests change the config at runtime | Start a server, change the durability in the file, restart, check it |
| Tanks and pipes of other mods | Needs other mods, the fluid API is tested in BucketLib | Fill a bucket at a tank of another mod |
