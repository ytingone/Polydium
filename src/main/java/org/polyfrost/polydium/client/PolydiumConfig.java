package org.polyfrost.polydium.client;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.annotations.Expose;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

public final class PolydiumConfig {
    private static final Logger LOGGER = LoggerFactory.getLogger("polydium/config");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private static Path path;

    static void load(Path configDir, String modVersion) {
        path = configDir.resolve("polydium-" + modVersion + ".json");
        try {
            if (Files.notExists(path)) {
                writeDefaults(path);
                return;
            }

            JsonObject settings = GSON.fromJson(Files.readString(path), JsonObject.class);
            if (settings == null)
                throw new JsonParseException("Expected a JSON object");

            for (Field field : PolydiumToggles.class.getFields()) {
                if (!field.isAnnotationPresent(Expose.class))
                    continue;
                JsonElement value = settings.get(field.getName());
                if (value == null)
                    continue;
                if (field.getType() == boolean.class && value.isJsonPrimitive() && value.getAsJsonPrimitive().isBoolean()) {
                    field.setBoolean(null, value.getAsBoolean());
                } else if (field.getType() == int.class && value.isJsonPrimitive() && value.getAsJsonPrimitive().isNumber()
                        && value.getAsString().matches("[2-4]")) {
                    field.setInt(null, value.getAsInt());
                } else {
                    LOGGER.warn("Ignoring invalid value for {} in {}", field.getName(), path);
                }
            }
        } catch (IOException | JsonParseException | IllegalAccessException e) {
            LOGGER.warn("Could not load {}", path, e);
        }
    }

    private static void writeDefaults(Path path) throws IOException, IllegalAccessException {
        JsonObject defaults = new JsonObject();
        for (Field field : PolydiumToggles.class.getFields()) {
            if (field.isAnnotationPresent(Expose.class))
                defaults.add(field.getName(), GSON.toJsonTree(field.get(null)));
        }

        writeSettings(path, defaults);
    }

    public static void saveCaptureFriendlyBorderless() {
        try {
            JsonObject settings = GSON.fromJson(Files.readString(path), JsonObject.class);
            if (settings == null)
                throw new JsonParseException("Expected a JSON object");
            settings.addProperty("captureFriendlyBorderless", PolydiumToggles.captureFriendlyBorderless);
            writeSettings(path, settings, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException | JsonParseException e) {
            LOGGER.warn("Could not save {}", path, e);
        }
    }

    private static void writeSettings(Path path, JsonObject settings, StandardCopyOption... options) throws IOException {
        Files.createDirectories(path.getParent());
        Path temp = Files.createTempFile(path.getParent(), "polydium-", ".tmp");
        try {
            Files.writeString(temp, GSON.toJson(settings) + "\n");
            Files.move(temp, path, options);
        } finally {
            Files.deleteIfExists(temp);
        }
    }

    private PolydiumConfig() {
    }
}
