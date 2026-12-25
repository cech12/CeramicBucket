package de.cech12.ceramicbucket.gametest;

import java.util.Map;

/**
 * Changes config values for a part of a test. Game tests of one batch run on the same thread, so other tests never see
 * the changed values as long as the changed part of the test does not wait for later ticks (for these tests use an own
 * {@link ConfigEnvironment}).
 */
public final class Config {

    private Config() {}

    /** Sets the given values and the defaults of all other options, and returns the previous values of all options. */
    static Map<String, Object> replace(Map<String, Object> values) {
        Map<String, Object> previous = GameTestPlatform.INSTANCE.getConfig();
        Map<String, Object> all = GameTestPlatform.INSTANCE.defaultConfig();
        if (!all.keySet().containsAll(values.keySet())) {
            throw new IllegalArgumentException("Unknown config options in " + values.keySet() + ", known options: " + all.keySet());
        }
        all.putAll(values);
        GameTestPlatform.INSTANCE.setConfig(all);
        return previous;
    }

    /**
     * Runs code with changed config values and restores the previous values afterward.
     *
     * @param values raw values of options that differ from the defaults, keyed by the option name of the config classes
     * @param code code that must not wait for later ticks
     */
    public static void with(Map<String, Object> values, Runnable code) {
        Map<String, Object> previous = replace(values);
        try {
            code.run();
        } finally {
            GameTestPlatform.INSTANCE.setConfig(previous);
        }
    }

    /** Runs code with one changed config value, see {@link #with(Map, Runnable)}. */
    public static void with(String option, Object value, Runnable code) {
        with(Map.of(option, value), code);
    }

}
