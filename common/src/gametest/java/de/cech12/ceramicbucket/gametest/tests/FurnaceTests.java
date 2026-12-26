package de.cech12.ceramicbucket.gametest.tests;

import de.cech12.bucketlib.util.BucketLibUtil;
import de.cech12.ceramicbucket.gametest.BucketUtils;
import de.cech12.ceramicbucket.gametest.CeramicBucketGameTests;
import de.cech12.ceramicbucket.gametest.TestUtils;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.AbstractFurnaceBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.FurnaceBlockEntity;
import net.minecraft.world.level.material.Fluids;

/**
 * The bucket as furnace fuel.
 */
public final class FurnaceTests {

    private FurnaceTests() {}

    public static void register(CeramicBucketGameTests.TestCollector tests) {
        tests.add("furnace/lava_bucket_burns_and_breaks", FurnaceTests::lavaBucketBurnsAndBreaks);
        tests.add("furnace/empty_bucket_as_fuel", FurnaceTests::emptyBucketAsFuel);
        tests.add("furnace/water_bucket_does_not_burn", FurnaceTests::waterBucketDoesNotBurn);
    }

    private static FurnaceBlockEntity furnace(GameTestHelper helper, ItemStack fuel) {
        helper.setBlock(TestUtils.CENTER, Blocks.FURNACE);
        FurnaceBlockEntity furnace = helper.getBlockEntity(TestUtils.CENTER, FurnaceBlockEntity.class);
        furnace.setItem(0, new ItemStack(Items.COBBLESTONE));
        furnace.setItem(1, fuel);
        return furnace;
    }

    /** A bucket with lava burns, but it is cracked by the lava, so no empty bucket is left. */
    public static void lavaBucketBurnsAndBreaks(GameTestHelper helper) {
        FurnaceBlockEntity furnace = furnace(helper, BucketUtils.withFluid(Fluids.LAVA));
        helper.succeedWhen(() -> {
            helper.assertBlockProperty(TestUtils.CENTER, AbstractFurnaceBlock.LIT, true);
            helper.assertTrue(furnace.getItem(1).isEmpty(), "the fuel slot contains " + TestUtils.describe(furnace.getItem(1)));
        });
    }

    /** The empty ceramic bucket is no fuel. */
    public static void emptyBucketAsFuel(GameTestHelper helper) {
        FurnaceBlockEntity furnace = furnace(helper, BucketUtils.empty());
        helper.runAfterDelay(5, () -> {
            helper.assertBlockProperty(TestUtils.CENTER, AbstractFurnaceBlock.LIT, false);
            BucketUtils.assertEmptyBucket(helper, furnace.getItem(1), 0);
            helper.succeed();
        });
    }

    /** A bucket with water is no fuel. */
    public static void waterBucketDoesNotBurn(GameTestHelper helper) {
        FurnaceBlockEntity furnace = furnace(helper, BucketUtils.withFluid(Fluids.WATER));
        helper.runAfterDelay(5, () -> {
            helper.assertBlockProperty(TestUtils.CENTER, AbstractFurnaceBlock.LIT, false);
            TestUtils.assertEquals(helper, BucketLibUtil.getFluid(furnace.getItem(1)), Fluids.WATER, "fluid of the bucket in the fuel slot");
            helper.succeed();
        });
    }

}
