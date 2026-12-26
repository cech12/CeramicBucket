package de.cech12.ceramicbucket.gametest.tests;

import de.cech12.ceramicbucket.gametest.BucketUtils;
import de.cech12.ceramicbucket.gametest.CeramicBucketGameTests;
import de.cech12.ceramicbucket.gametest.KnownIssues;
import de.cech12.ceramicbucket.gametest.Platforms;
import de.cech12.ceramicbucket.gametest.TestUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.entity.DispenserBlockEntity;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;

import java.util.Set;

/**
 * Dispensers fill and empty the bucket. This only works if the mod registers its bucket at BucketLib.
 */
public final class DispenserTests {

    private static final BlockPos DISPENSER = new BlockPos(2, 1, 1);
    private static final BlockPos TARGET = new BlockPos(2, 1, 2);

    private DispenserTests() {}

    public static void register(CeramicBucketGameTests.TestCollector tests) {
        tests.add("dispenser/picks_up_water", helper -> picksUp(helper, Blocks.WATER, BucketUtils.withFluid(Fluids.WATER)));
        tests.add("dispenser/picks_up_lava", helper -> picksUp(helper, Blocks.LAVA, BucketUtils.withFluid(Fluids.LAVA)));
        tests.add("dispenser/picks_up_powder_snow", helper -> picksUp(helper, Blocks.POWDER_SNOW, BucketUtils.withBlock(Blocks.POWDER_SNOW)));
        tests.add("dispenser/places_water", helper -> places(helper, BucketUtils.withFluid(Fluids.WATER), Blocks.WATER));
        tests.add("dispenser/places_powder_snow", helper -> places(helper, BucketUtils.withBlock(Blocks.POWDER_SNOW), Blocks.POWDER_SNOW));
        tests.add("dispenser/releases_salmon", helper -> releases(helper, Fluids.WATER, EntityType.SALMON));
        tests.add("dispenser/bucket_with_lava_breaks", DispenserTests::bucketWithLavaBreaks);
    }

    private static DispenserBlockEntity dispense(GameTestHelper helper, ItemStack stack) {
        helper.setBlock(DISPENSER, Blocks.DISPENSER.defaultBlockState().setValue(DispenserBlock.FACING, Direction.SOUTH));
        DispenserBlockEntity dispenser = helper.getBlockEntity(DISPENSER, DispenserBlockEntity.class);
        dispenser.setItem(0, stack);
        helper.setBlock(DISPENSER.west(), Blocks.REDSTONE_BLOCK);
        return dispenser;
    }

    /** Checks the content after dispensing. NeoForge loses buckets when their fluid changes. */
    private static void checkContent(GameTestHelper helper, boolean isWithoutFluid, Runnable check) {
        KnownIssues.check(helper, "KI-4: NeoForge 21.11 destroys single buckets with fluid (cech12/BucketLib#128)", isWithoutFluid ? Set.of() : Set.of(Platforms.NEOFORGE), check);
    }

    private static void picksUp(GameTestHelper helper, Block block, ItemStack expected) {
        helper.setBlock(TARGET, block);
        DispenserBlockEntity dispenser = dispense(helper, BucketUtils.empty());
        helper.succeedWhen(() -> {
            helper.assertBlockPresent(Blocks.AIR, TARGET);
            checkContent(helper, block.defaultBlockState().getFluidState().isEmpty(), () ->
                    helper.assertTrue(ItemStack.matches(dispenser.getItem(0), expected), "the dispenser contains " + TestUtils.describe(dispenser.getItem(0))));
        });
    }

    private static void places(GameTestHelper helper, ItemStack filled, Block expected) {
        DispenserBlockEntity dispenser = dispense(helper, filled);
        helper.succeedWhen(() -> {
            helper.assertBlockPresent(expected, TARGET);
            checkContent(helper, expected.defaultBlockState().getFluidState().isEmpty(), () -> BucketUtils.assertEmptyBucket(helper, dispenser.getItem(0), BucketUtils.damageAfterOneUse()));
        });
    }

    private static void releases(GameTestHelper helper, Fluid fluid, EntityType<?> type) {
        DispenserBlockEntity dispenser = dispense(helper, BucketUtils.withEntity(fluid, type));
        helper.succeedWhen(() -> {
            helper.assertEntityPresent(type);
            TestUtils.assertEquals(helper, helper.getBlockState(TARGET).getFluidState().getType(), fluid, "placed fluid");
            checkContent(helper, false, () -> BucketUtils.assertEmptyBucket(helper, dispenser.getItem(0), BucketUtils.damageAfterOneUse()));
        });
    }

    /** The bucket also breaks when a dispenser empties lava. */
    public static void bucketWithLavaBreaks(GameTestHelper helper) {
        DispenserBlockEntity dispenser = dispense(helper, BucketUtils.withFluid(Fluids.LAVA));
        helper.succeedWhen(() -> {
            helper.assertTrue(helper.getBlockState(TARGET).getFluidState().isSourceOfType(Fluids.LAVA), "lava was not placed");
            helper.assertTrue(dispenser.isEmpty(), "the bucket did not break: " + TestUtils.describe(dispenser.getItem(0)));
            helper.assertEntityNotPresent(EntityType.ITEM);
        });
    }

}
