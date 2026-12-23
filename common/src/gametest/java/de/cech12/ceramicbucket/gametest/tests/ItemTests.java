package de.cech12.ceramicbucket.gametest.tests;

import de.cech12.ceramicbucket.Constants;
import de.cech12.ceramicbucket.gametest.BucketUtils;
import de.cech12.ceramicbucket.gametest.CeramicBucketGameTests;
import de.cech12.ceramicbucket.gametest.Config;
import de.cech12.ceramicbucket.gametest.KnownIssues;
import de.cech12.ceramicbucket.gametest.Platforms;
import de.cech12.ceramicbucket.gametest.TestUtils;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.material.Fluids;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * Item properties and creative tab.
 */
public final class ItemTests {

    private static final String TOOLS_TAB = "tools_and_utilities";

    private ItemTests() {}

    public static void register(CeramicBucketGameTests.TestCollector tests) {
        tests.add("item/stack_size", ItemTests::stackSize);
        tests.add("item/different_contents_do_not_stack", ItemTests::differentContentsDoNotStack);
        tests.add("item/creative_tab_lists_all_contents", ItemTests::creativeTabListsAllContents);
        tests.add("item/creative_tab_respects_the_config", ItemTests::creativeTabRespectsTheConfig);
        tests.add("item/unfired_clay_bucket_is_in_the_ingredients_tab", ItemTests::unfiredClayBucketIsInTheIngredientsTab);
    }

    private static boolean contains(Collection<ItemStack> tab, ItemStack stack) {
        return tab.stream().anyMatch(entry -> ItemStack.isSameItemSameComponents(entry, stack));
    }

    /** Empty buckets stack to 16 like vanilla buckets, filled ones do not stack. */
    public static void stackSize(GameTestHelper helper) {
        TestUtils.assertEquals(helper, BucketUtils.empty().getMaxStackSize(), 16, "stack size of the empty bucket");
        TestUtils.assertEquals(helper, BucketUtils.withFluid(Fluids.WATER).getMaxStackSize(), 1, "stack size of the water bucket");
        helper.succeed();
    }

    /** Filled buckets only equal buckets with the same content (e.g. for item filters and quests of other mods). */
    public static void differentContentsDoNotStack(GameTestHelper helper) {
        List<ItemStack> stacks = List.of(BucketUtils.empty(), BucketUtils.withFluid(Fluids.WATER), BucketUtils.withFluid(Fluids.LAVA),
                BucketUtils.withMilk(), BucketUtils.withBlock(Blocks.POWDER_SNOW),
                BucketUtils.withEntity(Fluids.WATER, EntityTypes.COD), BucketUtils.withEntity(Fluids.WATER, EntityTypes.SALMON));
        for (int first = 0; first < stacks.size(); first++) {
            for (int second = 0; second < stacks.size(); second++) {
                TestUtils.assertEquals(helper, ItemStack.isSameItemSameComponents(stacks.get(first).copy(), stacks.get(second)), first == second,
                        "equality of " + TestUtils.describe(stacks.get(first)) + " and " + TestUtils.describe(stacks.get(second)));
            }
        }
        helper.succeed();
    }

    /** The empty bucket and all vanilla contents are listed in "Tools & Utilities" (needs the registration at BucketLib). */
    public static void creativeTabListsAllContents(GameTestHelper helper) {
        Collection<ItemStack> tab = TestUtils.creativeTab(helper, TOOLS_TAB);
        for (ItemStack stack : List.of(BucketUtils.empty(), BucketUtils.withFluid(Fluids.WATER), BucketUtils.withFluid(Fluids.LAVA), BucketUtils.withMilk(),
                BucketUtils.withBlock(Blocks.POWDER_SNOW), BucketUtils.withEntity(Fluids.WATER, EntityTypes.SALMON), BucketUtils.withEntity(Fluids.WATER, EntityTypes.COD),
                BucketUtils.withEntity(Fluids.WATER, EntityTypes.PUFFERFISH), BucketUtils.withEntity(Fluids.WATER, EntityTypes.TROPICAL_FISH),
                BucketUtils.withEntity(Fluids.WATER, EntityTypes.AXOLOTL), BucketUtils.withEntity(Fluids.WATER, EntityTypes.TADPOLE),
                BucketUtils.withEntity(Fluids.EMPTY, EntityTypes.SULFUR_CUBE))) {
            helper.assertTrue(contains(tab, stack), "the creative tab does not contain " + TestUtils.describe(stack));
        }
        helper.succeed();
    }

    /** Contents that are disabled in the config are not listed. */
    public static void creativeTabRespectsTheConfig(GameTestHelper helper) {
        ItemStack milk = BucketUtils.withMilk();
        ItemStack salmon = BucketUtils.withEntity(Fluids.WATER, EntityTypes.SALMON);
        try {
            Config.with(Map.of("MILKING_ENABLED", false, "FISH_OBTAINING_ENABLED", false), () -> {
                Collection<ItemStack> tab = TestUtils.rebuildCreativeTab(helper, TOOLS_TAB);
                helper.assertTrue(contains(tab, BucketUtils.withFluid(Fluids.WATER)), "the water bucket is missing");
                helper.assertFalse(contains(tab, salmon), "the salmon bucket is listed although fish obtaining is disabled");
                KnownIssues.check(helper, "KI-3: BucketLib lists milk buckets although milking is disabled (cech12/BucketLib#92)", Platforms.ALL, () ->
                        helper.assertFalse(contains(tab, milk), "the milk bucket is listed although milking is disabled"));
            });
        } finally {
            TestUtils.rebuildCreativeTab(helper, TOOLS_TAB);
        }
        helper.assertTrue(contains(TestUtils.creativeTab(helper, TOOLS_TAB), milk), "test setup broken: milk bucket is missing after resetting the config");
        helper.succeed();
    }

    /** The unfired clay bucket is listed once in "Ingredients". */
    public static void unfiredClayBucketIsInTheIngredientsTab(GameTestHelper helper) {
        Item unfired = BuiltInRegistries.ITEM.getValue(Constants.id(Constants.UNFIRED_CLAY_BUCKET_NAME));
        long entries = TestUtils.creativeTab(helper, "ingredients").stream().filter(stack -> stack.is(unfired)).count();
        TestUtils.assertEquals(helper, entries, 1L, "entries of the unfired clay bucket");
        helper.succeed();
    }

}
