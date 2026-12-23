package de.cech12.ceramicbucket.gametest.tests;

import de.cech12.ceramicbucket.gametest.CeramicBucketGameTests;
import de.cech12.ceramicbucket.gametest.Config;
import de.cech12.ceramicbucket.gametest.GameTestPlatform;
import de.cech12.ceramicbucket.gametest.KnownIssues;
import de.cech12.ceramicbucket.gametest.Platforms;
import de.cech12.ceramicbucket.gametest.Resources;
import de.cech12.ceramicbucket.gametest.TestUtils;
import de.cech12.ceramicbucket.platform.Services;
import de.cech12.ceramicbucket.platform.services.IConfigHelper;
import net.minecraft.gametest.framework.GameTestHelper;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.function.IntSupplier;

/**
 * Config definition and config service. What the options do is tested in the test class of the feature.
 */
public final class ConfigTests {

    /** Documented defaults (wiki, config descriptions). */
    private static final Map<String, Object> DEFAULTS = Map.of(
            "BREAK_TEMPERATURE", 1000.0, "DURABILITY", 0.0, "FISH_OBTAINING_ENABLED", true, "MILKING_ENABLED", true);

    /** Documented ranges of the number options with the method of the config service that reads them. */
    private record Range(int min, int max, IntSupplier getter) {}

    private static final Map<String, Range> RANGES = Map.of(
            "BREAK_TEMPERATURE", new Range(-10000, 10000, Services.CONFIG::getBreakTemperature),
            "DURABILITY", new Range(0, 10000, Services.CONFIG::getDurability));

    private ConfigTests() {}

    public static void register(CeramicBucketGameTests.TestCollector tests) {
        tests.add("config/default_values", ConfigTests::defaultValues);
        tests.add("config/default_values_while_not_loaded", ConfigTests::defaultValuesWhileNotLoaded);
        tests.add("config/values_are_limited", ConfigTests::valuesAreLimited);
        tests.add("config/huge_values_are_limited", ConfigTests::hugeValuesAreLimited);
        tests.add("config/tooltips_show_defaults_and_ranges", ConfigTests::tooltipsShowDefaultsAndRanges);
    }

    /** Values that the config service of the mod returns right now, keyed like the config options. */
    private static Map<String, Object> serviceValues() {
        Map<String, Object> values = new LinkedHashMap<>();
        RANGES.forEach((option, range) -> values.put(option, (double) range.getter().getAsInt()));
        values.put("FISH_OBTAINING_ENABLED", Services.CONFIG.isFishObtainingEnabled());
        values.put("MILKING_ENABLED", Services.CONFIG.isMilkingEnabled());
        return values;
    }

    /** The defaults of the config definition are the documented ones and are used by the test environment "default". */
    public static void defaultValues(GameTestHelper helper) {
        TestUtils.assertEquals(helper, GameTestPlatform.INSTANCE.defaultConfig(), DEFAULTS, "defaults of the config definition");
        TestUtils.assertEquals(helper, serviceValues(), DEFAULTS, "values of the config service");
        helper.succeed();
    }

    /** While no config is loaded (main menu, startup), the defaults are used instead of crashing (NeoForge). */
    public static void defaultValuesWhileNotLoaded(GameTestHelper helper) {
        Map<String, Object> changed = Map.of("DURABILITY", 7, "FISH_OBTAINING_ENABLED", false);
        Config.with(changed, () -> {
            GameTestPlatform.INSTANCE.whileConfigIsNotLoaded(() -> TestUtils.assertEquals(helper, serviceValues(), DEFAULTS, "values without loaded config"));
            TestUtils.assertEquals(helper, Services.CONFIG.getDurability(), 7, "durability after loading the config again");
        });
        helper.succeed();
    }

    private static int valueOf(String option, Object value) {
        int[] result = new int[1];
        Config.with(option, value, () -> result[0] = RANGES.get(option).getter().getAsInt());
        return result[0];
    }

    /** Values outside the documented ranges are never used. Fabric uses the nearest limit, NeoForge corrects them, too. */
    public static void valuesAreLimited(GameTestHelper helper) {
        RANGES.forEach((option, range) -> {
            TestUtils.assertEquals(helper, valueOf(option, range.min()), range.min(), option + " with its minimum");
            TestUtils.assertEquals(helper, valueOf(option, range.max()), range.max(), option + " with its maximum");
            TestUtils.assertEquals(helper, valueOf(option, range.min() + 1), range.min() + 1, option + " with minimum + 1");
            TestUtils.assertEquals(helper, valueOf(option, range.min() - 1), range.min(), option + " below its minimum");
            TestUtils.assertEquals(helper, valueOf(option, range.max() + 1), range.max(), option + " above its maximum");
        });
        TestUtils.assertEquals(helper, IConfigHelper.DURABILITY_DEFAULT, DEFAULTS.get("DURABILITY") instanceof Double d ? d.intValue() : null, "default constant");
        helper.succeed();
    }

    /** Also values that do not fit into an integer are limited (somebody deactivates the breaking with a huge number). */
    public static void hugeValuesAreLimited(GameTestHelper helper) {
        KnownIssues.run(helper, "KI-1: config numbers above the integer range are cut off", Set.of(Platforms.FABRIC), () ->
                TestUtils.assertEquals(helper, valueOf("BREAK_TEMPERATURE", 1L << 32), RANGES.get("BREAK_TEMPERATURE").max(), "break temperature 2^32"));
    }

    /** The tooltips in the config screen (Cloth Config, Fabric) show the real defaults and ranges in every language. */
    public static void tooltipsShowDefaultsAndRanges(GameTestHelper helper) {
        RANGES.forEach((option, range) ->
                Resources.assertConfigTooltip(helper, option, range.min(), range.max(), ((Double) DEFAULTS.get(option)).intValue()));
        Resources.assertConfigTooltip(helper, "FISH_OBTAINING_ENABLED", "true");
        Resources.assertConfigTooltip(helper, "MILKING_ENABLED", "true");
        helper.succeed();
    }

}
