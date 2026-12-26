package de.cech12.ceramicbucket.gametest;

import de.cech12.ceramicbucket.Constants;
import de.cech12.ceramicbucket.platform.NeoForgeConfigHelper;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.config.IConfigSpec;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.registries.RegisterEvent;

import java.lang.reflect.Field;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Thin NeoForge adapter for the common game tests. Only part of the gametest source set.
 */
@EventBusSubscriber(modid = Constants.MOD_ID)
public final class NeoForgeGameTestAdapter implements IGameTestPlatform {

    /**
     * Registers all test functions.
     * @param event register event
     */
    @SubscribeEvent
    public static void register(RegisterEvent event) {
        event.register(Registries.TEST_FUNCTION, helper -> CeramicBucketGameTests.registerTestFunctions(helper::register));
        event.register(Registries.TEST_ENVIRONMENT_DEFINITION_TYPE, helper -> CeramicBucketGameTests.registerEnvironmentTypes(helper::register));
    }

    /** All options of the config definition, keyed by the name of their constant. */
    @SuppressWarnings("unchecked")
    private static Map<String, ModConfigSpec.ConfigValue<Object>> options() {
        Map<String, ModConfigSpec.ConfigValue<Object>> options = new LinkedHashMap<>();
        for (Field field : NeoForgeConfigHelper.class.getDeclaredFields()) {
            if (ModConfigSpec.ConfigValue.class.isAssignableFrom(field.getType())) {
                options.put(field.getName(), (ModConfigSpec.ConfigValue<Object>) read(field, null));
            }
        }
        return options;
    }

    private static Object read(Field field, Object owner) {
        try {
            field.setAccessible(true);
            return field.get(owner);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Cannot access the config", e);
        }
    }

    private static Object toCommon(Object value) {
        return value instanceof Number number ? (Object) number.doubleValue() : value;
    }

    private static Object toLoader(ModConfigSpec.ConfigValue<Object> option, Object value) {
        Object converted = value;
        if (value instanceof Number number) {
            Object type = option.getDefault();
            converted = type instanceof Integer ? (Object) (int) number.doubleValue() : type instanceof Long ? (Object) (long) number.doubleValue() : (Object) number.doubleValue();
        }
        // like loading a config file: NeoForge corrects invalid values (the mod itself does not do it here)
        ModConfigSpec.ValueSpec spec = option.getSpec();
        return spec.test(converted) ? converted : spec.correct(converted);
    }

    @Override
    public Map<String, Object> getConfig() {
        Map<String, Object> values = new LinkedHashMap<>();
        options().forEach((name, option) -> values.put(name, toCommon(option.get())));
        return values;
    }

    @Override
    public void setConfig(Map<String, Object> values) {
        Map<String, ModConfigSpec.ConfigValue<Object>> options = options();
        values.forEach((name, value) -> options.get(name).set(toLoader(options.get(name), value)));
    }

    @Override
    public Map<String, Object> defaultConfig() {
        Map<String, Object> values = new LinkedHashMap<>();
        options().forEach((name, option) -> values.put(name, toCommon(option.getDefault())));
        return values;
    }

    @Override
    public boolean whileConfigIsNotLoaded(Runnable code) {
        ModConfigSpec spec = spec();
        IConfigSpec.ILoadedConfig loaded;
        try {
            loaded = (IConfigSpec.ILoadedConfig) read(ModConfigSpec.class.getDeclaredField("loadedConfig"), spec);
        } catch (NoSuchFieldException e) {
            throw new IllegalStateException("Cannot access the config", e);
        }
        spec.acceptConfig(null);
        try {
            code.run();
        } finally {
            spec.acceptConfig(loaded);
        }
        return true;
    }

    private static ModConfigSpec spec() {
        try {
            return (ModConfigSpec) read(NeoForgeConfigHelper.class.getDeclaredField("SERVER_CONFIG"), null);
        } catch (NoSuchFieldException e) {
            throw new IllegalStateException("Cannot access the config", e);
        }
    }

    @Override
    public boolean canEnchant(ItemStack stack, Holder<Enchantment> enchantment) {
        return stack.supportsEnchantment(enchantment);
    }

}
