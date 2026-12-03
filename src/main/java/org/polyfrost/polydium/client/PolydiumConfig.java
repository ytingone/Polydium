package org.polyfrost.polydium.client;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.annotations.Expose;
import net.fabricmc.loader.api.FabricLoader;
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

    static void load() {
        update(false);
    }

    public static void save() {
        update(true);
    }

    private static void update(boolean save) {
        Path path = FabricLoader.getInstance().getConfigDir().resolve("polydium.json");
        try {
            boolean create = Files.notExists(path);
            JsonObject settings = create ? new JsonObject() : GSON.fromJson(Files.readString(path), JsonObject.class);
            if (settings == null)
                throw new JsonParseException("Expected a JSON object");

            JsonObject repaired = new JsonObject();
            boolean changed = create || save;
            for (Field field : PolydiumToggles.class.getFields()) {
                String name = field.getName();
                JsonElement value = settings.get(name);
                if (!field.isAnnotationPresent(Expose.class)) {
                    // Keep settings from builds where this toggle is configurable.
                    if (value != null)
                        repaired.add(name, value);
                    continue;
                }
                if (save) {
                    repaired.add(name, GSON.toJsonTree(field.get(null)));
                    continue;
                }
                if (value == null) {
                    changed = true;
                } else if (field.getType() == boolean.class && value.isJsonPrimitive() && value.getAsJsonPrimitive().isBoolean()) {
                    field.setBoolean(null, value.getAsBoolean());
                } else if (field.getType() == int.class && value.isJsonPrimitive() && value.getAsJsonPrimitive().isNumber()
                        && value.getAsString().matches("[2-4]")) {
                    field.setInt(null, value.getAsInt());
                } else {
                    LOGGER.warn("Resetting invalid value for {} in {}", name, path);
                    changed = true;
                }
                repaired.add(name, GSON.toJsonTree(field.get(null)));
            }
            for (String name : settings.keySet()) {
                if (!repaired.has(name)) {
                    LOGGER.warn("Removing unknown setting {} from {}", name, path);
                    changed = true;
                }
            }
            if (changed) {
                Files.createDirectories(path.getParent());
                Path temp = Files.createTempFile(path.getParent(), "polydium-", ".tmp");
                try {
                    Files.writeString(temp, GSON.toJson(repaired) + "\n");
                    if (create)
                        Files.move(temp, path);
                    else
                        Files.move(temp, path, StandardCopyOption.REPLACE_EXISTING);
                } finally {
                    Files.deleteIfExists(temp);
                }
            }
        } catch (IOException | JsonParseException | IllegalAccessException e) {
            LOGGER.warn("Could not update {}", path, e);
        }
    }

    private PolydiumConfig() {
    }
}
