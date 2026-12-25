# AGENTS.md

Instructions for AI coding agents working on this repository.

## About the mod

Ceramic Bucket adds an unfired clay bucket and the ceramic bucket that is smelted from it. The bucket transports fluids,
powder snow, milk, fish and other bucketable entities like the vanilla bucket and can be dyed, but it breaks when a hot
fluid (lava) is emptied. Config options: break temperature (default 1000, range -10000 - 10000), durability (default 0 =
unbreakable, range 0 - 10000), fish obtaining and milking (both enabled by default). The bucket logic itself comes from
the required library [BucketLib](https://github.com/cech12/BucketLib).
The complete feature catalog, the matching tests and the known issues are in [TESTING.md](TESTING.md).

## Project structure

- `common/` - all game logic, resources and data (recipes, tags, lang, textures).
  `common/src/gametest/` contains all game tests (vanilla API only).
- `fabric/`, `neoforge/` - loader specific code only: registration, config implementation, loader mixins.
  `<loader>/src/gametest/` is a thin adapter that registers the common tests. Never put test logic there.
- `buildSrc/` - shared Gradle logic (`multiloader-common.gradle`, `multiloader-loader.gradle`, incl. the gametest
  source set wiring).
- `scripts/` - harmless log lines of the server start test (`server-starttest.allowlist`). The script is shared and
  lives in cech12/MinecraftModActions; it reads the dependencies from the mod metadata and tests with the build and
  the minimum versions (weekly also with the newest versions, `server-starttest-newest.yml`; scheduled runs only
  happen on the default branch `26.x`, on older version branches start it manually).
- Integrations: BucketLib (required), Cloth Config (required) and ModMenu (optional) on Fabric only.
- `forge/` is not part of the build at the moment (commented out in `settings.gradle`) and has no game tests.

## Build and test

```bash
./gradlew build                              # all loaders, release jars in <loader>/build/libs
./gradlew runGameTestServer                  # game tests of all loaders
./gradlew :fabric:runGameTestServer          # game tests of one loader (also :neoforge:)
curl -fsSL https://raw.githubusercontent.com/cech12/MinecraftModActions/main/scripts/server-starttest.sh \
    | bash -s -- <fabric|neoforge> [--versions <build|minimum|newest>] [--with-integrations]   # needs Docker, curl, Python 3.11+
```

The game test task fails if a test fails or no test was found. CI (`.github/workflows/cicd-workflow.yml`) runs build
and game tests in one job, then the server start test, for every loader on every pull request.

## Conventions

- All versions live in `gradle.properties`. Every new field must also be added to the `expandProps` map in
  `buildSrc/src/main/groovy/multiloader-common.gradle`.
- One branch per Minecraft version, the default branch is `26.x`.
- `CHANGELOG.md` follows Keep a Changelog, version scheme `<MC version>-<mod version>` (e.g. `26.1.2-7.0.0.0`).
  Bugfix entries look like "... (thanks to X for the report) #N".
- Every new feature or bugfix gets a game test (bugfixes as regression test that names the issue), and the feature
  table in `TESTING.md` is updated. Check that the new test fails when the feature is broken.
- Each test needs a test instance json in `common/src/gametest/resources/data/ceramicbucket/test_instance/`.

## Do not

- Push directly to version branches (`26.x`, `1.21.1`, ...) or `main`. Use a feature branch and a pull request.
- Create tags or releases, touch the publish jobs of the CI or any secrets. Change `mod_version` only in a bugfix pull
  request, together with its CHANGELOG entry (4th digit for bugfixes); the maintainer tags and releases.
- Change mod behavior in a test-only PR. If a test reveals a bug that is not fixed in the same pull request, mark it
  with `KnownIssues` and open an issue.

## Mod specific notes

- The mod only registers items, tags, recipes and a config. `UniversalBucketItem` of BucketLib contains the bucket logic,
  its properties read the config on every access (suppliers), so config changes apply immediately. Bugs of the bucket
  logic belong to BucketLib. The tests here use the published BucketLib version of `gradle.properties`
  (`bucketlib_version`), so after an update of BucketLib a `KnownIssues` marker can fail because the bug is fixed.
- The bucket must be registered at BucketLib (`BucketLibApi.registerBucket`), otherwise the creative tab entries and the
  dispenser behavior are missing.
- The sister mod Wooden Bucket shares most of the code and tests; a bug found here usually exists there, too.
