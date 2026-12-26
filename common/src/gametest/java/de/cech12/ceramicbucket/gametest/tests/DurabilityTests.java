package de.cech12.ceramicbucket.gametest.tests;

import de.cech12.bucketlib.util.BucketLibUtil;
import de.cech12.ceramicbucket.gametest.BucketUtils;
import de.cech12.ceramicbucket.gametest.CeramicBucketGameTests;
import de.cech12.ceramicbucket.gametest.Config;
import de.cech12.ceramicbucket.gametest.GameTestPlatform;
import de.cech12.ceramicbucket.gametest.TestUtils;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.material.Fluids;

/**
 * Configurable durability of the bucket.
 */
public final class DurabilityTests {

    private DurabilityTests() {}

    public static void register(CeramicBucketGameTests.TestCollector tests) {
        tests.add("durability/default_durability", DurabilityTests::defaultDurability);
        tests.add("durability/configured_durability_is_used_up", DurabilityTests::configuredDurabilityIsUsedUp);
        tests.add("durability/zero_makes_unbreakable", DurabilityTests::zeroMakesUnbreakable);
        tests.add("durability/config_applies_to_existing_buckets", DurabilityTests::configAppliesToExistingBuckets);
        tests.add("durability/can_be_enchanted_with_unbreaking", DurabilityTests::canBeEnchantedWithUnbreaking);
    }

    private static ItemStack emptyWater(GameTestHelper helper, ItemStack bucket) {
        helper.setBlock(TestUtils.CENTER, Blocks.AIR);
        ServerPlayer player = TestUtils.player(helper, GameType.SURVIVAL, BucketLibUtil.addFluid(bucket, Fluids.WATER));
        TestUtils.lookDownAt(helper, player, TestUtils.CENTER.below());
        TestUtils.use(helper, player);
        helper.assertBlockPresent(Blocks.WATER, TestUtils.CENTER);
        return player.getMainHandItem();
    }

    /** Without changed config the bucket has the documented durability. */
    public static void defaultDurability(GameTestHelper helper) {
        ItemStack bucket = BucketUtils.empty();
        TestUtils.assertEquals(helper, bucket.getMaxDamage(), BucketUtils.DEFAULT_DURABILITY, "durability");
        TestUtils.assertEquals(helper, bucket.isDamageableItem(), BucketUtils.DEFAULT_DURABILITY > 0, "damageable");
        helper.succeed();
    }

    /** Every emptying costs one durability point, the bucket breaks with the last one. */
    public static void configuredDurabilityIsUsedUp(GameTestHelper helper) {
        Config.with("DURABILITY", 3, () -> {
            ItemStack bucket = BucketUtils.empty();
            TestUtils.assertEquals(helper, bucket.getMaxDamage(), 3, "durability");
            for (int damage = 1; damage < 3; damage++) {
                bucket = emptyWater(helper, bucket);
                BucketUtils.assertEmptyBucket(helper, bucket, damage);
            }
            bucket = emptyWater(helper, bucket);
            helper.assertTrue(bucket.isEmpty(), "the bucket did not break after 3 uses: " + TestUtils.describe(bucket));
        });
        helper.succeed();
    }

    /** A durability of 0 deactivates the durability. */
    public static void zeroMakesUnbreakable(GameTestHelper helper) {
        Config.with("DURABILITY", 0, () -> {
            helper.assertFalse(BucketUtils.empty().isDamageableItem(), "the bucket is damageable");
            BucketUtils.assertEmptyBucket(helper, emptyWater(helper, BucketUtils.empty()), 0);
        });
        helper.succeed();
    }

    /** The durability is not stored in the item, so config changes apply to existing buckets and keep the damage. */
    public static void configAppliesToExistingBuckets(GameTestHelper helper) {
        ItemStack bucket = BucketUtils.empty();
        Config.with("DURABILITY", 5, () -> {
            TestUtils.assertEquals(helper, bucket.getMaxDamage(), 5, "durability of the existing bucket");
            bucket.setDamageValue(2);
        });
        Config.with("DURABILITY", 9, () -> {
            TestUtils.assertEquals(helper, bucket.getMaxDamage(), 9, "durability of the existing bucket after another change");
            TestUtils.assertEquals(helper, bucket.getDamageValue(), 2, "damage of the existing bucket");
        });
        helper.succeed();
    }

    /** Buckets with durability accept Unbreaking (item tag minecraft:enchantable/durability). */
    public static void canBeEnchantedWithUnbreaking(GameTestHelper helper) {
        var unbreaking = helper.getLevel().registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.UNBREAKING);
        Config.with("DURABILITY", 10, () ->
                helper.assertTrue(GameTestPlatform.INSTANCE.canEnchant(BucketUtils.empty(), unbreaking), "the bucket cannot be enchanted with Unbreaking"));
        helper.succeed();
    }

}
