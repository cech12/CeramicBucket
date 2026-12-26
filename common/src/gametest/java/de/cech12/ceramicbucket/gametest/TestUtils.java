package de.cech12.ceramicbucket.gametest;

import com.mojang.authlib.GameProfile;
import io.netty.channel.embedded.EmbeddedChannel;
import net.minecraft.advancements.criterion.InventoryChangeTrigger;
import net.minecraft.advancements.criterion.RecipeUnlockedTrigger;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.Connection;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ClientInformation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.tags.TagKey;
import net.minecraft.tags.TagLoader;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

/**
 * Small helpers shared by all game tests. Only uses vanilla API, so it works on every loader.
 */
public final class TestUtils {

    /** Position in the middle of the "ceramicbucket:platform" structure (5x4x5, stone floor), one block above the floor. */
    public static final BlockPos CENTER = new BlockPos(2, 1, 2);

    private TestUtils() {}

    /**
     * Creates a server player (not added to the level) with a network connection that discards all packets, so code
     * that sends messages to the player works like in a real game. It holds the given stack in its main hand and stands
     * one block north of {@link #CENTER}.
     */
    public static ServerPlayer player(GameTestHelper helper, GameType gameType, ItemStack mainHand) {
        GameProfile profile = new GameProfile(UUID.randomUUID(), "test-mock-player");
        ServerPlayer player = new ServerPlayer(helper.getLevel().getServer(), helper.getLevel(), profile, ClientInformation.createDefault()) {
            @Override
            public GameType gameMode() {
                return gameType;
            }

            @Override
            public boolean isClientAuthoritative() {
                return false;
            }
        };
        gameType.updatePlayerAbilities(player.getAbilities());
        Connection connection = new Connection(PacketFlow.SERVERBOUND);
        new EmbeddedChannel(connection);
        new ServerGamePacketListenerImpl(helper.getLevel().getServer(), connection, player, CommonListenerCookie.createInitial(profile, false));
        Vec3 pos = helper.absoluteVec(Vec3.atBottomCenterOf(CENTER.north()));
        player.snapTo(pos.x, pos.y, pos.z, 0, 0);
        player.setItemInHand(InteractionHand.MAIN_HAND, mainHand);
        return player;
    }

    /**
     * Places the player one block above the given block (relative position) and lets it look straight down at it, so
     * using an item hits the top face of this block (or a fluid source in it).
     */
    public static void lookDownAt(GameTestHelper helper, ServerPlayer player, BlockPos relativePos) {
        Vec3 pos = helper.absoluteVec(Vec3.atBottomCenterOf(relativePos.above()));
        player.snapTo(pos.x, pos.y, pos.z, 0, 90);
    }

    /**
     * Uses (right-clicks into the air or at the looked at block) the item in the main hand like a real player would do,
     * including the replacement of the held item.
     *
     * @return interaction result
     */
    public static InteractionResult use(GameTestHelper helper, ServerPlayer player) {
        return player.gameMode.useItem(player, helper.getLevel(), player.getMainHandItem(), InteractionHand.MAIN_HAND);
    }

    /** Right-clicks an entity with the item in the main hand like a real player would do. */
    public static InteractionResult interact(ServerPlayer player, Entity entity) {
        return player.interactOn(entity, InteractionHand.MAIN_HAND);
    }

    /** @return result of a crafting recipe with the given input, empty if no recipe matches */
    public static ItemStack craft(GameTestHelper helper, CraftingInput input) {
        return helper.getLevel().recipeAccess().getRecipeFor(RecipeType.CRAFTING, input, helper.getLevel())
                .map(recipe -> recipe.value().assemble(input, helper.getLevel().registryAccess())).orElse(ItemStack.EMPTY);
    }

    /**
     * Asserts that an advancement unlocks the recipe by having one of the items or by knowing the recipe already.
     *
     * @param advancement id of the advancement
     * @param recipe id of the unlocked recipe
     * @param unlocking an item that unlocks the recipe
     * @param other an item that does not unlock the recipe
     */
    public static void assertUnlockedBy(GameTestHelper helper, Identifier advancement, Identifier recipe, ItemStack unlocking, ItemStack other) {
        var holder = helper.getLevel().getServer().getAdvancements().get(advancement);
        helper.assertTrue(holder != null, "the recipe advancement " + advancement + " is missing");
        var key = ResourceKey.<Recipe<?>>create(Registries.RECIPE, recipe);
        helper.assertTrue(helper.getLevel().recipeAccess().byKey(key).isPresent(), "the recipe " + recipe + " is missing");
        helper.assertTrue(holder.value().rewards().recipes().contains(key), advancement + " does not unlock " + recipe);
        boolean byItem = false;
        boolean byRecipe = false;
        for (var entry : holder.value().criteria().entrySet()) {
            boolean alone = holder.value().requirements().test(entry.getKey()::equals);
            if (entry.getValue().triggerInstance() instanceof InventoryChangeTrigger.TriggerInstance instance) {
                helper.assertFalse(instance.items().stream().allMatch(item -> item.test(other)), advancement + " is completed by " + other);
                byItem |= alone && instance.items().stream().allMatch(item -> item.test(unlocking));
            } else if (entry.getValue().triggerInstance() instanceof RecipeUnlockedTrigger.TriggerInstance instance) {
                byRecipe |= alone && instance.matches(helper.getLevel().recipeAccess().byKey(key).get());
            }
        }
        helper.assertTrue(byItem, advancement + " is not completed by having " + unlocking);
        helper.assertTrue(byRecipe, advancement + " is not completed by knowing the recipe");
        helper.assertFalse(holder.value().requirements().test(criterion -> false), advancement + " is completed without any criterion");
    }

    /**
     * Collects the entries of a vanilla creative tab.
     *
     * @param tab id of the tab without namespace
     */
    public static Collection<ItemStack> creativeTab(GameTestHelper helper, String tab) {
        var level = helper.getLevel();
        CreativeModeTabs.tryRebuildTabContents(level.enabledFeatures(), true, level.registryAccess());
        // own key: the constants are private in vanilla (only the loaders widen them)
        ResourceKey<CreativeModeTab> key = ResourceKey.create(Registries.CREATIVE_MODE_TAB, Identifier.withDefaultNamespace(tab));
        return BuiltInRegistries.CREATIVE_MODE_TAB.getValueOrThrow(key).getDisplayItems();
    }

    /** Like {@link #creativeTab}, but always collects the entries again (e.g. after a config change). */
    public static Collection<ItemStack> rebuildCreativeTab(GameTestHelper helper, String tab) {
        var level = helper.getLevel();
        // vanilla only rebuilds the tabs if the parameters change, so build them once for a player without permissions
        CreativeModeTabs.tryRebuildTabContents(level.enabledFeatures(), false, level.registryAccess());
        return creativeTab(helper, tab);
    }

    /**
     * Runs code while the tag has additional values, as if a data pack added them. The code must not wait for later
     * ticks, afterward the previous tags are restored.
     */
    public static <T> void withTag(Registry<T> registry, TagKey<T> tag, T value, Runnable code) {
        Map<TagKey<T>, List<Holder<T>>> previous = new HashMap<>();
        registry.getTags().forEach(named -> previous.put(named.key(), List.copyOf(named.stream().toList())));
        Map<TagKey<T>, List<Holder<T>>> changed = new HashMap<>(previous);
        List<Holder<T>> values = new ArrayList<>(previous.getOrDefault(tag, List.of()));
        values.add(registry.wrapAsHolder(value));
        changed.put(tag, values);
        registry.prepareTagReload(new TagLoader.LoadResult<>(registry.key(), changed)).apply();
        try {
            code.run();
        } finally {
            registry.prepareTagReload(new TagLoader.LoadResult<>(registry.key(), previous)).apply();
        }
    }

    /**
     * Runs code under test and turns an exception into a failed assertion (with the exception in the message), so that
     * a crash caused by a bug of the mod is reported as failed test and can be marked with {@link KnownIssues}.
     */
    public static void noException(GameTestHelper helper, String action, Runnable code) {
        try {
            code.run();
        } catch (RuntimeException | LinkageError e) {
            helper.fail(action + " throws " + e);
        }
    }

    /** Like {@link GameTestHelper#assertValueEqual}, but also works with null values. */
    public static <T> void assertEquals(GameTestHelper helper, T actual, T expected, String name) {
        if (!Objects.equals(actual, expected)) {
            throw helper.assertionException(Component.literal("Expected " + name + " to be " + expected + ", but was " + actual));
        }
    }

    /** @return stack with its components as text for assertion messages */
    public static String describe(ItemStack stack) {
        return stack + " " + stack.getComponentsPatch();
    }

}
