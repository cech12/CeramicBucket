package de.cech12.ceramicbucket.gametest.tests;

import de.cech12.bucketlib.util.BucketLibUtil;
import de.cech12.ceramicbucket.gametest.BucketUtils;
import de.cech12.ceramicbucket.gametest.CeramicBucketGameTests;
import de.cech12.ceramicbucket.gametest.Config;
import de.cech12.ceramicbucket.gametest.TestUtils;
import de.cech12.ceramicbucket.init.ModTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.tags.TagKey;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.cubemob.SulfurCube;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;

import java.util.List;
import java.util.Map;

/**
 * Filling and emptying the bucket by hand: fluids, powder snow, cauldrons, entities and milk. The general bucket logic
 * is tested by BucketLib, these tests check the properties and config options that this mod gives to its bucket.
 */
public final class BucketTests {

    private static final BlockPos CONTENT = TestUtils.CENTER;
    private static final BlockPos FLOOR = TestUtils.CENTER.below();

    private BucketTests() {}

    public static void register(CeramicBucketGameTests.TestCollector tests) {
        tests.add("fluid/water_is_picked_up_and_placed", BucketTests::waterIsPickedUpAndPlaced);
        tests.add("fluid/lava_is_picked_up", BucketTests::lavaIsPickedUp);
        tests.add("fluid/breaks_when_lava_is_emptied", BucketTests::breaksWhenLavaIsEmptied);
        tests.add("fluid/creative_mode_does_not_use_up_the_bucket", BucketTests::creativeModeDoesNotUseUpTheBucket);
        tests.add("fluid/break_temperature", BucketTests::breakTemperature);
        tests.add("fluid/fluids_of_the_cracking_tag_break_the_bucket", BucketTests::fluidsOfTheCrackingTagBreakTheBucket);
        tests.add("block/powder_snow_is_picked_up_and_placed", BucketTests::powderSnowIsPickedUpAndPlaced);
        tests.add("block/cauldrons", BucketTests::cauldrons);
        tests.add("block/lava_into_cauldron_breaks_the_bucket", BucketTests::lavaIntoCauldronBreaksTheBucket);
        tests.add("entity/fish_and_other_entities_are_picked_up_and_released", BucketTests::entitiesArePickedUpAndReleased);
        tests.add("entity/fish_obtaining_can_be_disabled", BucketTests::fishObtainingCanBeDisabled);
        tests.add("milk/milks_animals_and_is_drunk", BucketTests::milksAnimalsAndIsDrunk);
        tests.add("milk/milking_can_be_disabled", BucketTests::milkingCanBeDisabled);
    }

    private static ServerPlayer lookingAt(GameTestHelper helper, GameType gameType, ItemStack stack, BlockPos pos) {
        ServerPlayer player = TestUtils.player(helper, gameType, stack);
        TestUtils.lookDownAt(helper, player, pos);
        return player;
    }

    /** Picks up a source block with an empty bucket and returns the player. */
    private static ServerPlayer pickUp(GameTestHelper helper, Block block) {
        helper.setBlock(CONTENT, block);
        ServerPlayer player = lookingAt(helper, GameType.SURVIVAL, BucketUtils.empty(), CONTENT);
        helper.assertTrue(TestUtils.use(helper, player).consumesAction(), "picking up " + block + " did not consume the action");
        helper.assertBlockPresent(Blocks.AIR, CONTENT);
        return player;
    }

    /** Empties the bucket onto the floor and returns the content of the hand. */
    private static ItemStack empty(GameTestHelper helper, GameType gameType, ItemStack stack) {
        helper.setBlock(CONTENT, Blocks.AIR);
        ServerPlayer player = lookingAt(helper, gameType, stack, FLOOR);
        helper.assertTrue(TestUtils.use(helper, player).consumesAction(), "emptying " + TestUtils.describe(stack) + " did not consume the action");
        return player.getMainHandItem();
    }

    private static void assertSource(GameTestHelper helper, Fluid fluid) {
        helper.assertTrue(helper.getBlockState(CONTENT).getFluidState().isSourceOfType(fluid), "no " + fluid + " source was placed: " + helper.getBlockState(CONTENT));
    }

    /** Water can be transported, the bucket is kept. */
    public static void waterIsPickedUpAndPlaced(GameTestHelper helper) {
        ItemStack filled = pickUp(helper, Blocks.WATER).getMainHandItem();
        helper.assertTrue(filled.is(BucketUtils.item()), "bucket was replaced by " + filled);
        TestUtils.assertEquals(helper, BucketLibUtil.getFluid(filled), Fluids.WATER, "fluid in the bucket");
        helper.assertFalse(BucketUtils.item().isCracked(filled), "the water bucket is cracked");
        ItemStack emptied = empty(helper, GameType.SURVIVAL, filled);
        assertSource(helper, Fluids.WATER);
        BucketUtils.assertEmptyBucket(helper, emptied, BucketUtils.damageAfterOneUse());
        helper.succeed();
    }

    /** Lava can be picked up, but the bucket is cracked then (cracked model, breaks when it is emptied). */
    public static void lavaIsPickedUp(GameTestHelper helper) {
        ItemStack filled = pickUp(helper, Blocks.LAVA).getMainHandItem();
        helper.assertTrue(filled.is(BucketUtils.item()), "bucket was replaced by " + filled);
        TestUtils.assertEquals(helper, BucketLibUtil.getFluid(filled), Fluids.LAVA, "fluid in the bucket");
        helper.assertTrue(BucketUtils.item().isCracked(filled), "the lava bucket is not cracked");
        helper.succeed();
    }

    /** The bucket breaks as soon as lava is emptied, the lava is placed. */
    public static void breaksWhenLavaIsEmptied(GameTestHelper helper) {
        ServerPlayer player = lookingAt(helper, GameType.SURVIVAL, BucketUtils.withFluid(Fluids.LAVA), FLOOR);
        TestUtils.use(helper, player);
        assertSource(helper, Fluids.LAVA);
        helper.assertTrue(player.getMainHandItem().isEmpty(), "the bucket did not break: " + TestUtils.describe(player.getMainHandItem()));
        TestUtils.assertEquals(helper, player.getStats().getValue(Stats.ITEM_BROKEN.get(BucketUtils.item())), 1, "broken statistic of the bucket");
        helper.succeed();
    }

    /** Creative players keep the filled bucket, also with lava. */
    public static void creativeModeDoesNotUseUpTheBucket(GameTestHelper helper) {
        for (Fluid fluid : List.of(Fluids.WATER, Fluids.LAVA)) {
            ItemStack hand = empty(helper, GameType.CREATIVE, BucketUtils.withFluid(fluid));
            assertSource(helper, fluid);
            TestUtils.assertEquals(helper, BucketLibUtil.getFluid(hand), fluid, "fluid in the bucket after emptying in creative mode");
            TestUtils.assertEquals(helper, hand.getDamageValue(), 0, "damage of the bucket in creative mode");
        }
        helper.succeed();
    }

    private static void assertBreaks(GameTestHelper helper, Fluid fluid, boolean expected, String reason) {
        ItemStack bucket = BucketUtils.withFluid(fluid);
        TestUtils.assertEquals(helper, BucketUtils.item().isCracked(bucket), expected, "cracked state of a bucket with " + fluid + " " + reason);
        ItemStack hand = empty(helper, GameType.SURVIVAL, bucket);
        assertSource(helper, fluid);
        TestUtils.assertEquals(helper, hand.isEmpty(), expected, "breaking of a bucket with " + fluid + " " + reason);
    }

    /** The bucket breaks with fluids whose temperature (water 300, lava 1300) is at least the configured temperature. */
    public static void breakTemperature(GameTestHelper helper) {
        Config.with("BREAK_TEMPERATURE", 300, () -> {
            assertBreaks(helper, Fluids.WATER, true, "at a break temperature of 300");
            assertBreaks(helper, Fluids.LAVA, true, "at a break temperature of 300");
        });
        Config.with("BREAK_TEMPERATURE", 301, () -> {
            assertBreaks(helper, Fluids.WATER, false, "at a break temperature of 301");
            assertBreaks(helper, Fluids.LAVA, true, "at a break temperature of 301");
        });
        Config.with("BREAK_TEMPERATURE", 1300, () -> assertBreaks(helper, Fluids.LAVA, true, "at a break temperature of 1300"));
        Config.with("BREAK_TEMPERATURE", 1301, () -> assertBreaks(helper, Fluids.LAVA, false, "at a break temperature of 1301"));
        helper.succeed();
    }

    /** Data packs can add fluids to the tag to break the bucket independently of the temperature. */
    public static void fluidsOfTheCrackingTagBreakTheBucket(GameTestHelper helper) {
        TagKey<Fluid> tag = ModTags.Fluids.CERAMIC_CRACKING;
        helper.assertTrue(BuiltInRegistries.FLUID.get(tag).isPresent(), "the tag " + tag + " does not exist");
        helper.assertFalse(Fluids.WATER.defaultFluidState().is(tag), "water is in the tag " + tag + " by default");
        TestUtils.withTag(BuiltInRegistries.FLUID, tag, Fluids.WATER, () -> assertBreaks(helper, Fluids.WATER, true, "with water in the cracking tag"));
        assertBreaks(helper, Fluids.WATER, false, "without water in the cracking tag");
        helper.succeed();
    }

    /** Powder snow can be transported like with a vanilla bucket. */
    public static void powderSnowIsPickedUpAndPlaced(GameTestHelper helper) {
        ItemStack filled = pickUp(helper, Blocks.POWDER_SNOW).getMainHandItem();
        helper.assertTrue(filled.is(BucketUtils.item()), "bucket was replaced by " + filled);
        TestUtils.assertEquals(helper, BucketLibUtil.getBlock(filled), Blocks.POWDER_SNOW, "block in the bucket");
        ItemStack emptied = empty(helper, GameType.SURVIVAL, filled);
        helper.assertBlockPresent(Blocks.POWDER_SNOW, CONTENT);
        BucketUtils.assertEmptyBucket(helper, emptied, BucketUtils.damageAfterOneUse());
        helper.succeed();
    }

    /** Full cauldrons with water, lava and powder snow fill the bucket, water and powder snow can be emptied into them. */
    public static void cauldrons(GameTestHelper helper) {
        Map<BlockState, ItemStack> contents = Map.of(
                Blocks.WATER_CAULDRON.defaultBlockState().setValue(LayeredCauldronBlock.LEVEL, 3), BucketUtils.withFluid(Fluids.WATER),
                Blocks.POWDER_SNOW_CAULDRON.defaultBlockState().setValue(LayeredCauldronBlock.LEVEL, 3), BucketUtils.withBlock(Blocks.POWDER_SNOW),
                Blocks.LAVA_CAULDRON.defaultBlockState(), BucketUtils.withFluid(Fluids.LAVA));
        contents.forEach((cauldron, filled) -> {
            helper.setBlock(CONTENT, cauldron);
            ServerPlayer player = lookingAt(helper, GameType.SURVIVAL, BucketUtils.empty(), CONTENT);
            TestUtils.use(helper, player);
            helper.assertBlockPresent(Blocks.CAULDRON, CONTENT);
            helper.assertTrue(ItemStack.isSameItemSameComponents(player.getMainHandItem(), filled), cauldron + " filled the bucket with " + TestUtils.describe(player.getMainHandItem()));
            if (!cauldron.is(Blocks.LAVA_CAULDRON)) {
                TestUtils.use(helper, player);
                helper.assertTrue(helper.getBlockState(CONTENT).equals(cauldron), "emptying into the cauldron resulted in " + helper.getBlockState(CONTENT));
                BucketUtils.assertEmptyBucket(helper, player.getMainHandItem(), BucketUtils.damageAfterOneUse());
            }
        });
        helper.succeed();
    }

    /** Emptying lava into a cauldron breaks the bucket, too. */
    public static void lavaIntoCauldronBreaksTheBucket(GameTestHelper helper) {
        helper.setBlock(CONTENT, Blocks.CAULDRON);
        ServerPlayer player = lookingAt(helper, GameType.SURVIVAL, BucketUtils.withFluid(Fluids.LAVA), CONTENT);
        TestUtils.use(helper, player);
        helper.assertBlockPresent(Blocks.LAVA_CAULDRON, CONTENT);
        helper.assertTrue(player.getMainHandItem().isEmpty(), "the bucket did not break: " + TestUtils.describe(player.getMainHandItem()));
        helper.succeed();
    }

    /** All entities with a vanilla bucket and the fluid of this bucket. */
    private static final Map<EntityType<? extends Mob>, Fluid> ENTITIES = Map.of(
            EntityTypes.SALMON, Fluids.WATER, EntityTypes.COD, Fluids.WATER, EntityTypes.PUFFERFISH, Fluids.WATER,
            EntityTypes.TROPICAL_FISH, Fluids.WATER, EntityTypes.AXOLOTL, Fluids.WATER, EntityTypes.TADPOLE, Fluids.WATER,
            EntityTypes.SULFUR_CUBE, Fluids.EMPTY);

    private static Entity spawn(GameTestHelper helper, EntityType<? extends Mob> type) {
        Mob entity = helper.spawnWithNoFreeWill(type, CONTENT);
        if (entity instanceof SulfurCube sulfurCube) {
            sulfurCube.setSize(2, true);
            sulfurCube.setBaby(false);
        }
        return entity;
    }

    /** Fish, axolotls, tadpoles (with water) and sulfur cubes (without fluid) can be transported. */
    public static void entitiesArePickedUpAndReleased(GameTestHelper helper) {
        ENTITIES.forEach((type, fluid) -> {
            Entity entity = spawn(helper, type);
            ServerPlayer player = TestUtils.player(helper, GameType.SURVIVAL, fluid == Fluids.EMPTY ? BucketUtils.empty() : BucketUtils.withFluid(fluid));
            TestUtils.interact(player, entity);
            helper.assertTrue(entity.isRemoved(), type + " was not picked up");
            ItemStack filled = player.getMainHandItem();
            TestUtils.assertEquals(helper, BucketLibUtil.getEntityType(filled), type, "entity in the bucket");
            TestUtils.assertEquals(helper, BucketLibUtil.getFluid(filled), fluid, "fluid in the bucket with " + type);
            ItemStack emptied = empty(helper, GameType.SURVIVAL, filled);
            BucketUtils.assertEmptyBucket(helper, emptied, BucketUtils.damageAfterOneUse());
            helper.findOneEntity(type).discard();
            TestUtils.assertEquals(helper, helper.getBlockState(CONTENT).getFluidState().getType(), fluid, "fluid placed with " + type);
        });
        helper.succeed();
    }

    /** With the disabled option entities cannot be picked up, already caught ones can still be released. */
    public static void fishObtainingCanBeDisabled(GameTestHelper helper) {
        Config.with("FISH_OBTAINING_ENABLED", false, () -> {
            ENTITIES.forEach((type, fluid) -> {
                Entity entity = spawn(helper, type);
                ItemStack bucket = fluid == Fluids.EMPTY ? BucketUtils.empty() : BucketUtils.withFluid(fluid);
                ServerPlayer player = TestUtils.player(helper, GameType.SURVIVAL, bucket.copy());
                TestUtils.interact(player, entity);
                helper.assertFalse(entity.isRemoved(), type + " was picked up");
                helper.assertTrue(ItemStack.matches(player.getMainHandItem(), bucket), "the bucket was changed to " + TestUtils.describe(player.getMainHandItem()));
                entity.discard();
            });
            empty(helper, GameType.SURVIVAL, BucketUtils.withEntity(Fluids.WATER, EntityTypes.SALMON));
            helper.assertEntityPresent(EntityTypes.SALMON);
        });
        helper.succeed();
    }

    /** Cows, goats and mooshrooms can be milked, drinking removes all effects. */
    public static void milksAnimalsAndIsDrunk(GameTestHelper helper) {
        for (EntityType<? extends Mob> type : List.of(EntityTypes.COW, EntityTypes.GOAT, EntityTypes.MOOSHROOM)) {
            Mob animal = helper.spawnWithNoFreeWill(type, CONTENT);
            ServerPlayer player = TestUtils.player(helper, GameType.SURVIVAL, BucketUtils.empty());
            helper.assertTrue(TestUtils.interact(player, animal).consumesAction(), "milking a " + type + " did not consume the action");
            ItemStack milk = player.getMainHandItem();
            helper.assertTrue(milk.is(BucketUtils.item()) && BucketLibUtil.containsMilk(milk), "milking a " + type + " did not fill the bucket: " + TestUtils.describe(milk));
            player.addEffect(new MobEffectInstance(MobEffects.POISON, 1000));
            BucketUtils.assertEmptyBucket(helper, milk.finishUsingItem(helper.getLevel(), player), BucketUtils.damageAfterOneUse());
            helper.assertTrue(player.getActiveEffects().isEmpty(), "effects were not removed: " + player.getActiveEffects());
            animal.discard();
        }
        helper.succeed();
    }

    /** With the disabled option animals cannot be milked, existing milk can still be drunk. */
    public static void milkingCanBeDisabled(GameTestHelper helper) {
        Config.with("MILKING_ENABLED", false, () -> {
            Mob cow = helper.spawnWithNoFreeWill(EntityTypes.COW, CONTENT);
            ServerPlayer player = TestUtils.player(helper, GameType.SURVIVAL, BucketUtils.empty());
            TestUtils.interact(player, cow);
            BucketUtils.assertEmptyBucket(helper, player.getMainHandItem(), 0);
            ItemStack milk = BucketUtils.withMilk();
            BucketUtils.assertEmptyBucket(helper, milk.finishUsingItem(helper.getLevel(), player), BucketUtils.damageAfterOneUse());
        });
        helper.succeed();
    }

}
