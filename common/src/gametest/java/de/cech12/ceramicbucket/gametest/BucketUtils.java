package de.cech12.ceramicbucket.gametest;

import de.cech12.bucketlib.api.item.UniversalBucketItem;
import de.cech12.bucketlib.util.BucketLibUtil;
import de.cech12.ceramicbucket.Constants;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;

/**
 * Creates and checks stacks of the bucket. Uses the BucketLib API, which exists on every loader.
 */
public final class BucketUtils {

    /** Documented default durability (config description and config tooltip), 0 means unbreakable. */
    public static final int DEFAULT_DURABILITY = 0;

    private BucketUtils() {}

    /** @return the registered bucket item */
    public static UniversalBucketItem item() {
        return (UniversalBucketItem) BuiltInRegistries.ITEM.getValue(Constants.id("ceramic_bucket"));
    }

    /** @return new empty bucket */
    public static ItemStack empty() {
        return new ItemStack(item());
    }

    /** @return new bucket with a fluid */
    public static ItemStack withFluid(Fluid fluid) {
        return BucketLibUtil.addFluid(empty(), fluid);
    }

    /** @return new bucket with milk */
    public static ItemStack withMilk() {
        return BucketLibUtil.addMilk(empty());
    }

    /** @return new bucket with an entity and its fluid */
    public static ItemStack withEntity(Fluid fluid, EntityType<?> entityType) {
        return BucketLibUtil.addEntityType(fluid == Fluids.EMPTY ? empty() : withFluid(fluid), entityType);
    }

    /** @return new bucket with a block */
    public static ItemStack withBlock(Block block) {
        return BucketLibUtil.addBlock(empty(), block);
    }

    /** Asserts that the stack is one empty bucket of the mod (not a vanilla bucket) with the given damage. */
    public static void assertEmptyBucket(GameTestHelper helper, ItemStack stack, int damage) {
        helper.assertTrue(stack.is(item()) && stack.getCount() == 1 && BucketLibUtil.isEmpty(stack), "no empty bucket: " + TestUtils.describe(stack));
        TestUtils.assertEquals(helper, stack.getDamageValue(), damage, "damage of the bucket");
    }

    /** @return damage of a new bucket after it was emptied once */
    public static int damageAfterOneUse() {
        return DEFAULT_DURABILITY > 0 ? 1 : 0;
    }

}
