package com.aatlas.totemlimit.managers;

import com.aatlas.totemlimit.TotemLimit;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.util.HashMap;
import java.util.Map;

public class LanguageManager {
    private final TotemLimit plugin;
    private String languageFileName;
    private Map<String, String> messages = new HashMap<>();

    public LanguageManager(TotemLimit plugin, String languageFileName) {
        this.plugin = plugin;
        this.languageFileName = (languageFileName == null || languageFileName.trim().isEmpty())
                ? "en_US"
                : languageFileName.trim();
    }

    public void loadLanguage() {
        messages.clear();
        putDefaults();

        if (languageFileName == null || languageFileName.trim().isEmpty()) {
            languageFileName = "en_US";
            plugin.getLogger().warning("Language file name was empty; falling back to en_US.");
        }

        File langFolder = new File(plugin.getDataFolder(), "lang");
        if (!langFolder.exists() && !langFolder.mkdirs()) {
            plugin.getLogger().severe("Failed to create language folder: " + langFolder.getPath());
            return;
        }

        File langFile = new File(langFolder, languageFileName + ".yml");
        if (!langFile.exists()) {
            try {
                plugin.saveResource("lang/" + languageFileName + ".yml", false);
            } catch (IllegalArgumentException ex) {
                plugin.getLogger().warning("Missing bundled language resource lang/" + languageFileName
                        + ".yml; using built-in defaults. (" + ex.getMessage() + ")");
                return;
            }
        }

        try {
            FileConfiguration langConfig = YamlConfiguration.loadConfiguration(langFile);
            messages.put("pickup-denied", langConfig.getString("pickup-denied", messages.get("pickup-denied")));
            messages.put("config-reloaded", langConfig.getString("config-reloaded", messages.get("config-reloaded")));
            messages.put("amount-set", langConfig.getString("amount-set", messages.get("amount-set")));
            messages.put("invalid-amount", langConfig.getString("invalid-amount", messages.get("invalid-amount")));
            messages.put("no-permission", langConfig.getString("no-permission", messages.get("no-permission")));
            messages.put("cannot-place-in-container", langConfig.getString("cannot-place-in-container", messages.get("cannot-place-in-container")));
        } catch (Exception ex) {
            plugin.getLogger().severe("Failed to load language file " + langFile.getName() + ": " + ex.getMessage());
        }
    }

    private void putDefaults() {
        messages.put("pickup-denied", "You cannot pick up more Totems. Limit reached! (Max: {amount})");
        messages.put("config-reloaded", "Configuration reloaded.");
        messages.put("amount-set", "Totem limit set to {amount}.");
        messages.put("invalid-amount", "Invalid amount. Please enter a positive integer.");
        messages.put("no-permission", "You do not have permission to use this command.");
        messages.put("cannot-place-in-container", "You cannot place Totems in Shulker Boxes or Ender Chests!");
    }

    public String getMessage(String key) {
        return messages.getOrDefault(key, "Message not found: " + key);
    }

    public String getMessage(String key, String... placeholders) {
        String message = getMessage(key);
        for (int i = 0; i + 1 < placeholders.length; i += 2) {
            message = message.replace("{" + placeholders[i] + "}", placeholders[i + 1]);
        }
        return message;
    }

    public void setLanguageFileName(String languageFileName) {
        this.languageFileName = (languageFileName == null || languageFileName.trim().isEmpty())
                ? "en_US"
                : languageFileName.trim();
    }
}
