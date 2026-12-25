package de.cech12.ceramicbucket.gametest;

import de.cech12.ceramicbucket.platform.FabricConfigHelper;
import me.shedaniel.autoconfig.AutoConfig;
import net.fabricmc.api.ModInitializer;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Thin Fabric adapter for the common game tests. Only part of the gametest source set (separate test mod).
 */
public final class FabricGameTestAdapter implements ModInitializer, IGameTestPlatform {

    @Override
    public void onInitialize() {
        CeramicBucketGameTests.registerTestFunctions((id, test) -> Registry.register(BuiltInRegistries.TEST_FUNCTION, id, test));
        CeramicBucketGameTests.registerEnvironmentTypes((id, codec) -> Registry.register(BuiltInRegistries.TEST_ENVIRONMENT_DEFINITION_TYPE, id, codec));
    }

    /** An option of the config class: a public field of the config object (or of a nested category object). */
    private record Option(Object owner, Field field) {

        private Object get() {
            try {
                Object value = this.field.get(this.owner);
                return value instanceof Number number ? (Object) number.doubleValue() : value;
            } catch (ReflectiveOperationException e) {
                throw new IllegalStateException("Cannot read the config option " + this.field, e);
            }
        }

        private void set(Object value) {
            Class<?> type = this.field.getType();
            Object converted = value;
            if (value instanceof Number number) {
                converted = type == int.class ? (Object) number.intValue() : type == long.class ? (Object) number.longValue() : (Object) number.doubleValue();
            }
            try {
                this.field.set(this.owner, converted);
            } catch (ReflectiveOperationException e) {
                throw new IllegalStateException("Cannot change the config option " + this.field, e);
            }
        }

    }

    private static Map<String, Option> options(String prefix, Object config) {
        Map<String, Option> options = new LinkedHashMap<>();
        for (Field field : config.getClass().getFields()) {
            if (Modifier.isStatic(field.getModifiers())) {
                continue;
            }
            if (field.getType().isPrimitive() || field.getType() == String.class) {
                options.put(prefix + field.getName(), new Option(config, field));
            } else {
                try {
                    options.putAll(options(prefix + field.getName() + "_", field.get(config)));
                } catch (ReflectiveOperationException e) {
                    throw new IllegalStateException("Cannot read the config category " + field, e);
                }
            }
        }
        return options;
    }

    private static Map<String, Object> values(FabricConfigHelper config) {
        Map<String, Object> values = new LinkedHashMap<>();
        options("", config).forEach((name, option) -> values.put(name, option.get()));
        return values;
    }

    private static FabricConfigHelper config() {
        return AutoConfig.getConfigHolder(FabricConfigHelper.class).getConfig();
    }

    @Override
    public Map<String, Object> getConfig() {
        return values(config());
    }

    @Override
    public void setConfig(Map<String, Object> values) {
        Map<String, Option> options = options("", config());
        values.forEach((name, value) -> options.get(name).set(value));
    }

    @Override
    public Map<String, Object> defaultConfig() {
        return values(new FabricConfigHelper());
    }

    @Override
    public boolean whileConfigIsNotLoaded(Runnable code) {
        return false; // the config is loaded by the mod initializer and never unloaded
    }

    @Override
    public boolean canEnchant(ItemStack stack, Holder<Enchantment> enchantment) {
        return enchantment.value().canEnchant(stack);
    }

}
