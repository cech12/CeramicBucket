package de.cech12.ceramicbucket.gametest.tests;

import com.google.gson.JsonObject;
import de.cech12.bucketlib.api.item.UniversalBucketItem;
import de.cech12.ceramicbucket.Constants;
import de.cech12.ceramicbucket.gametest.BucketUtils;
import de.cech12.ceramicbucket.gametest.CeramicBucketGameTests;
import de.cech12.ceramicbucket.gametest.KnownIssues;
import de.cech12.ceramicbucket.gametest.Platforms;
import de.cech12.ceramicbucket.gametest.Resources;
import de.cech12.ceramicbucket.gametest.TestUtils;
import de.cech12.ceramicbucket.init.ModTags;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluids;

import java.util.List;

/**
 * Names, models and textures. How they look in game must be checked manually (see TESTING.md).
 */
public final class ResourceTests {

    private ResourceTests() {}

    public static void register(CeramicBucketGameTests.TestCollector tests) {
        tests.add("resources/names_are_translated", ResourceTests::namesAreTranslated);
        tests.add("resources/english_names", ResourceTests::englishNames);
        tests.add("resources/tag_names_are_translated", ResourceTests::tagNamesAreTranslated);
        tests.add("resources/models_and_textures_exist", ResourceTests::modelsAndTexturesExist);
    }

    /** @return all items of the mod */
    private static List<Item> items() {
        return BuiltInRegistries.ITEM.stream().filter(item -> BuiltInRegistries.ITEM.getKey(item).getNamespace().equals(Constants.MOD_ID)).toList();
    }

    /** Every shipped language translates the names of all items and of filled buckets. */
    public static void namesAreTranslated(GameTestHelper helper) {
        for (Item item : items()) {
            Resources.assertTranslated(helper, List.of(item.getDescriptionId()));
        }
        String bucket = BucketUtils.item().getDescriptionId();
        Resources.assertTranslated(helper, List.of(bucket + UniversalBucketItem.DESCRIPTION_FILLED_SUFFIX, bucket + UniversalBucketItem.DESCRIPTION_ENTITY_SUFFIX));
        helper.succeed();
    }

    /** The name contains the content of the bucket. */
    public static void englishNames(GameTestHelper helper) {
        ItemStack salmon = BucketUtils.withEntity(Fluids.WATER, EntityTypes.SALMON);
        TestUtils.assertEquals(helper, Resources.english(BucketUtils.empty().getItemName()), "Ceramic Bucket", "name of the empty bucket");
        TestUtils.assertEquals(helper, Resources.english(salmon.getHoverName()), "Ceramic Bucket of Salmon", "name of the salmon bucket");
        TestUtils.assertEquals(helper, Resources.key(BucketUtils.withFluid(Fluids.WATER).getHoverName()),
                BucketUtils.item().getDescriptionId() + UniversalBucketItem.DESCRIPTION_FILLED_SUFFIX, "name key of the water bucket");
        helper.succeed();
    }

    /** The name of the fluid tag (shown by recipe viewers) is translated in English. */
    public static void tagNamesAreTranslated(GameTestHelper helper) {
        KnownIssues.run(helper, "KI-2: the translation key of the fluid tag has the wrong mod id", Platforms.ALL, () -> {
            for (TagKey<?> tag : List.of(ModTags.Fluids.CERAMIC_CRACKING)) {
                String key = "tag.fluid." + tag.location().toLanguageKey();
                helper.assertTrue(Resources.language(helper, "en_us").has(key), "en_us does not translate " + key);
            }
        });
    }

    /** The item definitions of all items exist and reference existing models and textures. */
    public static void modelsAndTexturesExist(GameTestHelper helper) {
        for (Item item : items()) {
            JsonObject model = Resources.readAsset(helper, "items/" + BuiltInRegistries.ITEM.getKey(item).getPath() + ".json").getAsJsonObject("model");
            Resources.assertAllModels(helper, model);
            if (item == BucketUtils.item()) {
                TestUtils.assertEquals(helper, model.get("type").getAsString(), "bucketlib:universal_bucket", "model type");
                JsonObject textures = model.getAsJsonObject("textures");
                for (String texture : List.of("base", "lowerBase", "crackedBase", "crackedLowerBase")) {
                    Resources.assertTexture(helper, textures.get(texture).getAsString());
                }
            } else {
                helper.assertTrue(model.has("model"), "the item definition of " + item + " has no model");
            }
        }
        helper.succeed();
    }

}
