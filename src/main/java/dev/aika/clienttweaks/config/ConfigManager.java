package dev.aika.clienttweaks.config;

import com.google.gson.FieldNamingPolicy;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import dev.aika.clienttweaks.Constants;
import dev.aika.clienttweaks.config.bind.ColorTypeAdapter;
import dev.aika.clienttweaks.config.bind.NumberExpressionTypeAdapter;
import dev.aika.clienttweaks.util.ModLoaderAccess;
import dev.aika.clienttweaks.util.NumberExpression;
import lombok.Getter;
import lombok.SneakyThrows;

import java.awt.*;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.function.Supplier;

public final class ConfigManager<T> implements Supplier<T> {
    @Getter
    private final Path configDirectory;
    @Getter
    private final Path configFile;
    private final Path legacyConfigFile;
    private T config;
    private final Class<T> configClass;
    @Getter
    private static final Gson GSON = new GsonBuilder()
            .setPrettyPrinting()
            .disableHtmlEscaping()
            .setFieldNamingPolicy(FieldNamingPolicy.LOWER_CASE_WITH_UNDERSCORES)
            .registerTypeAdapter(Color.class, new ColorTypeAdapter())
            .registerTypeAdapter(NumberExpression.class, new NumberExpressionTypeAdapter())
            .create();

    private ConfigManager(Class<T> configClass, String modId) {
        this.configClass = configClass;
        final Path root = ModLoaderAccess.INSTANCE.getConfigDir();
        this.configDirectory = root.resolve(modId);
        this.configFile = this.configDirectory.resolve(modId + ".json");
        this.legacyConfigFile = root.resolve(modId + ".json");
    }

    public static <T> ConfigManager<T> create(Class<T> configClass, String modId) {
        return new ConfigManager<>(configClass, modId);
    }

    @Override public T get() {
        return config;
    }

    @SuppressWarnings("UnusedReturnValue")
    @SneakyThrows
    public ConfigManager<T> load() {
        migrateLegacyConfigIfNeeded();

        if (Files.notExists(configFile)) {
            config = configClass.getConstructor().newInstance();
            save();
            return this;
        }

        try {
            final T loaded;
            try (Reader reader = Files.newBufferedReader(configFile)) {
                loaded = GSON.fromJson(reader, configClass);
            }
            if (loaded == null) throw new JsonParseException("Config is empty or null");
            config = loaded;
        } catch (IOException | RuntimeException e) {
            Constants.LOG.error("Failed to read config file: {}", configFile, e);
            if (config == null) config = configClass.getConstructor().newInstance();
        }
        return this;
    }

    public boolean save() {
        Path tempFile = null;
        try {
            final var configStr = GSON.toJson(config);
            Files.createDirectories(configDirectory);
            tempFile = Files.createTempFile(configDirectory, configFile.getFileName().toString(), ".tmp");
            try (Writer writer = Files.newBufferedWriter(tempFile)) {
                writer.write(configStr);
            }
            Files.move(tempFile, configFile, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            return true;
        } catch (IOException | RuntimeException e) {
            Constants.LOG.error("Failed to write config file {}", configFile, e);
            return false;
        } finally {
            if (tempFile != null) {
                try {
                    Files.deleteIfExists(tempFile);
                } catch (IOException | RuntimeException e) {
                    Constants.LOG.error("Failed to remove temporary config file {}", tempFile, e);
                }
            }
        }
    }

    private void migrateLegacyConfigIfNeeded() {
        if (Files.exists(configFile) || !Files.exists(legacyConfigFile)) return;

        try {
            Files.createDirectories(configDirectory);
            Files.move(legacyConfigFile, configFile);
            Constants.LOG.info("Migrated config from {} to {}", legacyConfigFile, configFile);
        } catch (IOException e) {
            Constants.LOG.error("Failed to migrate config from {} to {}", legacyConfigFile, configFile, e);
        }
    }
}
