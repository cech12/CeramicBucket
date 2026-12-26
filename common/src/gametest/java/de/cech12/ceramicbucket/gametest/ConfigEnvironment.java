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
 *
 * @param values raw config values that differ from the defaults
 */
public record ConfigEnvironment(Map<String, Object> values) implements TestEnvironmentDefinition<Map<String, Object>> {

    private static final Codec<Object> VALUE_CODEC = Codec.either(Codec.BOOL, Codec.either(Codec.DOUBLE, Codec.STRING)).xmap(
            either -> either.map(value -> (Object) value, other -> other.map(value -> (Object) value, value -> value)),
            value -> value instanceof Boolean bool ? Either.left(bool)
                    : Either.right(value instanceof Number number ? Either.left(number.doubleValue()) : Either.right(value.toString())));

    /** codec of this environment type */
    public static final MapCodec<ConfigEnvironment> CODEC = Codec.unboundedMap(Codec.STRING, VALUE_CODEC)
            .optionalFieldOf("values", Map.of()).xmap(ConfigEnvironment::new, ConfigEnvironment::values);

    @Override
    public Map<String, Object> setup(ServerLevel level) {
        return Config.replace(this.values);
    }

    @Override
    public void teardown(ServerLevel level, Map<String, Object> previous) {
        GameTestPlatform.INSTANCE.setConfig(previous);
    }

    @Override
    public MapCodec<ConfigEnvironment> codec() {
        return CODEC;
    }

}
