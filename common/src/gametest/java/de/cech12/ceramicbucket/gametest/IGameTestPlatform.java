package de.cech12.ceramicbucket.gametest;

import net.minecraft.core.Holder;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;

import java.util.Map;

/**
 * Loader specific operations that the game tests need, but that cannot be done with vanilla code alone.
 * Each loader provides an implementation in its gametest source set (see META-INF/services).
 */
public interface IGameTestPlatform {

    /**
     * Reads the raw values of all config options of the mod.
     *
     * @return values (Double for every number, Boolean or String), keyed by the option name of the config classes
     */
    Map<String, Object> getConfig();

    /**
     * Changes config values of the mod at runtime, as if a server admin changed the config file. Loaders with a
     * validating config system (NeoForge) must apply their correction of invalid values here.
     *
     * @param values raw values (Number, Boolean or String) of the options to change, keyed like {@link #getConfig()}
     */
    void setConfig(Map<String, Object> values);

    /**
     * Reads the defaults of all options from the config definition of the loader (NeoForge: the config spec,
     * Fabric: the initial values of the config class), not from the current config values.
     *
     * @return default values of the config definition, keyed like {@link #getConfig()}
     */
    Map<String, Object> defaultConfig();

    /**
     * Runs code while no config is loaded (e.g. in the main menu or during startup).
     *
     * @param code code that uses the config service
     * @return false if the config of the loader is always loaded, then the code is not executed
     */
    boolean whileConfigIsNotLoaded(Runnable code);

    /**
     * Checks if an item can get the enchantment (enchanted book in an anvil).
     *
     * @param stack item to enchant
     * @param enchantment enchantment
     * @return true if the item supports the enchantment
     */
    boolean canEnchant(ItemStack stack, Holder<Enchantment> enchantment);

}
