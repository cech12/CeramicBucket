package de.cech12.ceramicbucket.gametest;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.server.level.ServerLevel;

import java.util.Map;

/**
 * Test environment that sets all config options for the tests of a batch and restores them afterward: the given values
 * and the defaults of all other options, so the tests do not depend on a local config file. Tests are grouped into
 * batches by environment and batches run one after another, so tests with different config values never run at the same
 * time. Tests that finish within one tick can also use {@link Config#with}.
 * <p>
 * Usage in a test_environment json: {@code {"type": "ceramicbucket:config", "values": {"OPTION_NAME": 5}}}
 * <p>
 * In Minecraft 1.21.11 setup returns nothing, so the previous config is kept in this instance (one instance per
 * test_environment json, its batches never run at the same time).
 */
public final class ConfigEnvironment implements TestEnvironmentDefinition {

    private static final Codec<Object> VALUE_CODEC = Codec.either(Codec.BOOL, Codec.either(Codec.DOUBLE, Codec.STRING)).xmap(
            either -> either.map(value -> (Object) value, other -> other.map(value -> (Object) value, value -> value)),
            value -> value instanceof Boolean bool ? Either.left(bool)
                    : Either.right(value instanceof Number number ? Either.left(number.doubleValue()) : Either.right(value.toString())));

    /** codec of this environment type */
    public static final MapCodec<ConfigEnvironment> CODEC = Codec.unboundedMap(Codec.STRING, VALUE_CODEC)
            .optionalFieldOf("values", Map.of()).xmap(ConfigEnvironment::new, ConfigEnvironment::values);

    private final Map<String, Object> values;
    private Map<String, Object> previous;

    /**
     * @param values raw config values that differ from the defaults
     */
    public ConfigEnvironment(Map<String, Object> values) {
        this.values = values;
    }

    /** @return raw config values that differ from the defaults */
    public Map<String, Object> values() {
        return this.values;
    }

    @Override
    public void setup(ServerLevel level) {
        this.previous = Config.replace(this.values);
    }

    @Override
    public void teardown(ServerLevel level) {
        if (this.previous != null) {
            GameTestPlatform.INSTANCE.setConfig(this.previous);
            this.previous = null;
        }
    }

    @Override
    public MapCodec<ConfigEnvironment> codec() {
        return CODEC;
    }

}
