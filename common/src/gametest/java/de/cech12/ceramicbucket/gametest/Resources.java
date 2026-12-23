package de.cech12.ceramicbucket.gametest;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import de.cech12.ceramicbucket.Constants;
import de.cech12.ceramicbucket.platform.Services;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.resources.Identifier;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileSystem;
import java.nio.file.FileSystemAlreadyExistsException;
import java.nio.file.FileSystemNotFoundException;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;
import java.util.stream.Stream;

/**
 * Reads client resources (translations, models, textures). A dedicated server does not load them, so the tests read
 * them directly from the mod resources. How they look in game must be checked manually (see TESTING.md).
 */
public final class Resources {

    private static final String ASSETS = "assets/" + Constants.MOD_ID + "/";
    private static final String LANG_DIR = ASSETS + "lang/";
    /** Languages that must always be found, so that a broken directory listing does not check nothing. */
    private static final List<String> REQUIRED_LANGUAGES = List.of("en_us", "de_de");

    private Resources() {}

    private static InputStream open(String path) {
        return Services.class.getClassLoader().getResourceAsStream(path);
    }

    /** @return content of a json file of the mod, path relative to the assets directory of the mod */
    public static JsonObject readAsset(GameTestHelper helper, String path) {
        return readJson(helper, ASSETS + path);
    }

    private static JsonObject readJson(GameTestHelper helper, String path) {
        try (InputStream stream = open(path)) {
            helper.assertTrue(stream != null, "resource " + path + " is missing");
            return JsonParser.parseReader(new InputStreamReader(stream, StandardCharsets.UTF_8)).getAsJsonObject();
        } catch (IOException e) {
            helper.fail("resource " + path + " cannot be read: " + e.getMessage());
            return null;
        }
    }

    /** @return content of a language file */
    public static JsonObject language(GameTestHelper helper, String language) {
        return readJson(helper, LANG_DIR + language + ".json");
    }

    /** @return all shipped languages: the json files next to en_us.json (in a directory or a jar) */
    public static List<String> shippedLanguages(GameTestHelper helper) {
        URL english = Services.class.getClassLoader().getResource(LANG_DIR + "en_us.json");
        helper.assertTrue(english != null, "resource " + LANG_DIR + "en_us.json is missing");
        List<String> languages = List.of();
        try {
            languages = listLanguages(english.toURI());
        } catch (URISyntaxException | IOException | RuntimeException e) {
            helper.fail("cannot list the language files in " + english + ": " + e);
        }
        helper.assertTrue(languages.containsAll(REQUIRED_LANGUAGES), "language files " + REQUIRED_LANGUAGES + " not found, found only " + languages);
        return languages;
    }

    private static List<String> listLanguages(URI uri) throws IOException {
        try {
            return listLanguages(Path.of(uri).getParent());
        } catch (FileSystemNotFoundException e) {
            // resources in a jar that is not opened as file system yet
            FileSystem jar;
            try {
                jar = FileSystems.newFileSystem(uri, Map.of());
            } catch (FileSystemAlreadyExistsException opened) {
                // opened by someone else in the meantime: use it, but do not close it
                return listLanguages(FileSystems.getFileSystem(uri).provider().getPath(uri).getParent());
            }
            try (jar) {
                return listLanguages(jar.provider().getPath(uri).getParent());
            }
        }
    }

    private static List<String> listLanguages(Path dir) throws IOException {
        try (Stream<Path> files = Files.list(dir)) {
            return files.map(file -> file.getFileName().toString())
                    .filter(name -> name.endsWith(".json"))
                    .map(name -> name.substring(0, name.length() - ".json".length()))
                    .sorted().toList();
        }
    }

    /**
     * Resolves a component with the English language file of the mod (a dedicated server does not load the language
     * files of mods on every loader). Translatable arguments that are not part of the mod keep their vanilla name.
     *
     * @return English text of the component
     */
    public static String english(Component component) {
        if (!(component.getContents() instanceof TranslatableContents contents)) {
            return component.getString();
        }
        try (InputStream stream = open(LANG_DIR + "en_us.json")) {
            JsonObject english = JsonParser.parseReader(new InputStreamReader(stream, StandardCharsets.UTF_8)).getAsJsonObject();
            if (!english.has(contents.getKey())) {
                return component.getString();
            }
            Object[] args = Stream.of(contents.getArgs()).map(arg -> arg instanceof Component argument ? english(argument) : arg).toArray();
            return String.format(english.get(contents.getKey()).getAsString(), args);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /** @return translation key of a component, or a text that is no key if it is not translatable */
    public static String key(Component component) {
        return component.getContents() instanceof TranslatableContents contents ? contents.getKey() : "(not translatable) " + component.getString();
    }

    /** Asserts that every shipped language translates all given keys. */
    public static void assertTranslated(GameTestHelper helper, Collection<String> keys) {
        List<String> languages = shippedLanguages(helper);
        for (String language : languages) {
            JsonObject lang = language(helper, language);
            List<String> missing = keys.stream().filter(key -> !lang.has(key) || lang.get(key).getAsString().isBlank()).toList();
            helper.assertTrue(missing.isEmpty(), language + " does not translate " + missing);
        }
        Constants.LOG.info("Checked the translations of {} languages: {}", languages.size(), languages);
    }

    /** Asserts that a model and all of its textures exist. Models of Minecraft are not checked. */
    public static void assertModel(GameTestHelper helper, String model) {
        Identifier id = Identifier.parse(model);
        if (!id.getNamespace().equals(Constants.MOD_ID)) {
            return;
        }
        JsonObject json = readJson(helper, "assets/" + id.getNamespace() + "/models/" + id.getPath() + ".json");
        helper.assertTrue(json.has("textures") || json.has("parent"), "model " + model + " has neither textures nor a parent");
        if (json.has("parent")) {
            assertModel(helper, json.get("parent").getAsString());
        }
        if (json.has("textures")) {
            for (Map.Entry<String, JsonElement> texture : json.getAsJsonObject("textures").entrySet()) {
                if (texture.getValue().isJsonPrimitive() && !texture.getValue().getAsString().startsWith("#")) {
                    assertTexture(helper, texture.getValue().getAsString());
                }
            }
        }
    }

    /** Asserts that every model that is referenced anywhere in a block state or item definition file exists. */
    public static void assertAllModels(GameTestHelper helper, JsonElement json) {
        if (json.isJsonArray()) {
            json.getAsJsonArray().forEach(element -> assertAllModels(helper, element));
        } else if (json.isJsonObject()) {
            json.getAsJsonObject().entrySet().forEach(entry -> {
                if (entry.getKey().equals("model") && entry.getValue().isJsonPrimitive()) {
                    assertModel(helper, entry.getValue().getAsString());
                } else {
                    assertAllModels(helper, entry.getValue());
                }
            });
        }
    }

    /** Asserts that a texture of the mod exists. Textures of Minecraft are not checked. */
    public static void assertTexture(GameTestHelper helper, String texture) {
        Identifier id = Identifier.parse(texture);
        if (!id.getNamespace().equals(Constants.MOD_ID)) {
            return;
        }
        try (InputStream stream = open("assets/" + id.getNamespace() + "/textures/" + id.getPath() + ".png")) {
            helper.assertTrue(stream != null && stream.read() != -1, "texture " + texture + " is missing or empty");
        } catch (IOException e) {
            helper.fail("texture " + texture + " cannot be read: " + e.getMessage());
        }
    }

    /**
     * Asserts that the tooltip of a config option in the config screen (Cloth Config, Fabric) contains all given
     * values in every language that translates it.
     *
     * @param option option name, nested options separated by a dot
     * @param values expected values, e.g. default and range: numbers are searched as whole numbers in every language,
     *               texts (e.g. "true") only in English, because translations may use other words
     */
    public static void assertConfigTooltip(GameTestHelper helper, String option, Object... values) {
        String prefix = "text.autoconfig." + Constants.MOD_ID + ".option." + option + ".@Tooltip[";
        int checked = 0;
        for (String language : shippedLanguages(helper)) {
            StringBuilder tooltip = new StringBuilder();
            language(helper, language).entrySet().stream().filter(entry -> entry.getKey().startsWith(prefix))
                    .forEach(entry -> tooltip.append(entry.getValue().getAsString()).append('\n'));
            if (tooltip.isEmpty()) {
                continue;
            }
            for (Object value : values) {
                if (!(value instanceof Number) && !language.equals("en_us")) {
                    continue;
                }
                boolean found = value instanceof Number
                        ? Pattern.compile("(?<![\\d-])" + Pattern.quote(value.toString()) + "(?!\\d)").matcher(tooltip).find()
                        : tooltip.toString().contains(value.toString());
                helper.assertTrue(found, language + ": the tooltip of " + option + " does not contain " + value + ":\n" + tooltip);
            }
            checked++;
        }
        helper.assertTrue(checked > 0, "no language translates the tooltip of " + option);
    }

}
