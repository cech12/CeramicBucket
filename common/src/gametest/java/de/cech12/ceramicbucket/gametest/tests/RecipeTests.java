package de.cech12.ceramicbucket.gametest.tests;

import de.cech12.bucketlib.util.BucketLibUtil;
import de.cech12.ceramicbucket.Constants;
import de.cech12.ceramicbucket.gametest.BucketUtils;
import de.cech12.ceramicbucket.gametest.CeramicBucketGameTests;
import de.cech12.ceramicbucket.gametest.TestUtils;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.material.Fluids;

import java.util.List;

/**
 * Recipes of the unfired clay bucket and the ceramic bucket and their recipe advancements.
 */
public final class RecipeTests {

    private RecipeTests() {}

    public static void register(CeramicBucketGameTests.TestCollector tests) {
        tests.add("recipe/unfired_clay_bucket_is_crafted_from_clay", RecipeTests::unfiredClayBucketIsCraftedFromClay);
        tests.add("recipe/ceramic_bucket_is_smelted", RecipeTests::ceramicBucketIsSmelted);
        tests.add("recipe/ceramic_bucket_is_dyed", RecipeTests::ceramicBucketIsDyed);
        tests.add("recipe/dyeing_keeps_the_content", RecipeTests::dyeingKeepsTheContent);
        tests.add("recipe/unlocked_by_having_clay", RecipeTests::unlockedByHavingClay);
        tests.add("recipe/crafting_remainder", RecipeTests::craftingRemainder);
    }

    private static Item unfired() {
        return BuiltInRegistries.ITEM.getValue(Constants.id(Constants.UNFIRED_CLAY_BUCKET_NAME));
    }

    private static CraftingInput pattern(Item item) {
        ItemStack stack = new ItemStack(item);
        return CraftingInput.of(3, 2, List.of(stack, ItemStack.EMPTY, stack, ItemStack.EMPTY, stack, ItemStack.EMPTY));
    }

    /** Three clay balls in the pattern of the vanilla bucket, not other materials. */
    public static void unfiredClayBucketIsCraftedFromClay(GameTestHelper helper) {
        ItemStack result = TestUtils.craft(helper, pattern(Items.CLAY_BALL));
        helper.assertTrue(result.is(unfired()) && result.getCount() == 1, "clay balls craft " + result);
        helper.assertTrue(TestUtils.craft(helper, pattern(Items.IRON_INGOT)).is(Items.BUCKET), "the vanilla bucket cannot be crafted");
        helper.assertTrue(TestUtils.craft(helper, pattern(Items.NETHER_BRICK)).isEmpty(), "nether bricks craft " + TestUtils.craft(helper, pattern(Items.NETHER_BRICK)));
        helper.succeed();
    }

    /** Smelting takes the normal time (200 ticks) and gives 0.3 experience. */
    public static void ceramicBucketIsSmelted(GameTestHelper helper) {
        SingleRecipeInput input = new SingleRecipeInput(new ItemStack(unfired()));
        var recipe = helper.getLevel().recipeAccess().getRecipeFor(RecipeType.SMELTING, input, helper.getLevel());
        helper.assertTrue(recipe.isPresent(), "the unfired clay bucket cannot be smelted");
        BucketUtils.assertEmptyBucket(helper, recipe.get().value().assemble(input, helper.getLevel().registryAccess()), 0);
        TestUtils.assertEquals(helper, recipe.get().value().cookingTime(), 200, "cooking time");
        TestUtils.assertEquals(helper, recipe.get().value().experience(), 0.3F, "experience");
        helper.succeed();
    }

    private static ItemStack dye(GameTestHelper helper, ItemStack bucket, Item dye) {
        CraftingInput input = CraftingInput.of(2, 1, List.of(bucket, new ItemStack(dye)));
        ItemStack result = TestUtils.craft(helper, input);
        helper.assertTrue(result.is(BucketUtils.item()) && result.getCount() == 1, "dyeing with " + dye + " results in " + result);
        return result;
    }

    /** Every dye colors the bucket, a second dye mixes the color. */
    public static void ceramicBucketIsDyed(GameTestHelper helper) {
        for (Item dye : BuiltInRegistries.ITEM.stream().filter(DyeItem.class::isInstance).toList()) {
            helper.assertTrue(dye(helper, BucketUtils.empty(), dye).has(DataComponents.DYED_COLOR), dye + " does not color the bucket");
        }
        ItemStack red = dye(helper, BucketUtils.empty(), Items.RED_DYE);
        DyedItemColor redColor = red.get(DataComponents.DYED_COLOR);
        DyedItemColor mixed = dye(helper, red, Items.BLUE_DYE).get(DataComponents.DYED_COLOR);
        DyedItemColor blueColor = dye(helper, BucketUtils.empty(), Items.BLUE_DYE).get(DataComponents.DYED_COLOR);
        helper.assertFalse(redColor.equals(mixed) || blueColor.equals(mixed), "a second dye does not mix the color: " + mixed);
        helper.succeed();
    }

    /** Dyeing a filled bucket keeps the content and does not leave a second bucket. */
    public static void dyeingKeepsTheContent(GameTestHelper helper) {
        ItemStack bucket = BucketUtils.withFluid(Fluids.WATER);
        TestUtils.assertEquals(helper, BucketLibUtil.getFluid(dye(helper, bucket, Items.RED_DYE)), Fluids.WATER, "fluid in the dyed bucket");
        CraftingInput input = CraftingInput.of(2, 1, List.of(bucket, new ItemStack(Items.RED_DYE)));
        var recipe = helper.getLevel().recipeAccess().getRecipeFor(RecipeType.CRAFTING, input, helper.getLevel()).orElseThrow();
        helper.assertTrue(recipe.value().getRemainingItems(input).stream().allMatch(ItemStack::isEmpty), "dyeing leaves " + recipe.value().getRemainingItems(input));
        helper.succeed();
    }

    /** Both recipes are unlocked by having a clay ball. */
    public static void unlockedByHavingClay(GameTestHelper helper) {
        for (String name : List.of(Constants.UNFIRED_CLAY_BUCKET_NAME, Constants.CERAMIC_BUCKET_NAME)) {
            TestUtils.assertUnlockedBy(helper, Constants.id("recipes/misc/" + name), Constants.id(name), new ItemStack(Items.CLAY_BALL), new ItemStack(Items.IRON_INGOT));
        }
        helper.succeed();
    }

    /** Milk and water buckets can be used in recipes and leave the empty bucket, a bucket with lava breaks. */
    public static void craftingRemainder(GameTestHelper helper) {
        ItemStack milk = BucketUtils.withMilk();
        ItemStack sugar = new ItemStack(Items.SUGAR);
        ItemStack wheat = new ItemStack(Items.WHEAT);
        CraftingInput cake = CraftingInput.of(3, 3, List.of(milk, milk, milk, sugar, new ItemStack(Items.EGG), sugar, wheat, wheat, wheat));
        helper.assertTrue(TestUtils.craft(helper, cake).is(Items.CAKE), "a cake cannot be crafted with the milk buckets");
        var recipe = helper.getLevel().recipeAccess().getRecipeFor(RecipeType.CRAFTING, cake, helper.getLevel()).orElseThrow();
        for (int slot = 0; slot < 3; slot++) {
            BucketUtils.assertEmptyBucket(helper, recipe.value().getRemainingItems(cake).get(slot), BucketUtils.damageAfterOneUse());
        }
        helper.assertTrue(CraftingRecipe.defaultCraftingReminder(CraftingInput.of(1, 1, List.of(BucketUtils.withFluid(Fluids.LAVA)))).getFirst().isEmpty(),
                "a bucket with lava leaves a crafting remainder");
        helper.succeed();
    }

}
