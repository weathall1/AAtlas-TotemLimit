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
        this.languageFileName = languageFileName;
    }

    public void loadLanguage() {
        messages.clear();
        File langFolder = new File(plugin.getDataFolder(), "lang");
        if (!langFolder.exists()) {
            langFolder.mkdirs();
        }
        File langFile = new File(langFolder, languageFileName + ".yml");
        if (!langFile.exists()) {
            plugin.saveResource("lang/" + languageFileName + ".yml", false);
        }
        FileConfiguration langConfig = YamlConfiguration.loadConfiguration(langFile);

        messages.put("pickup-denied", langConfig.getString("pickup-denied", "You cannot pick up more Totems. Limit reached! (Max: {amount})"));
        messages.put("config-reloaded", langConfig.getString("config-reloaded", "Configuration reloaded."));
        messages.put("amount-set", langConfig.getString("amount-set", "Totem limit set to {amount}."));
        messages.put("invalid-amount", langConfig.getString("invalid-amount", "Invalid amount. Please enter a positive integer."));
        messages.put("no-permission", langConfig.getString("no-permission", "You do not have permission to use this command."));
        messages.put("cannot-place-in-container", langConfig.getString("cannot-place-in-container", "You cannot place Totems in Shulker Boxes or Ender Chests!")); // New message
    }

    public String getMessage(String key) {
        return messages.getOrDefault(key, "Message not found: " + key);
    }

    public String getMessage(String key, String... placeholders) {
        String message = getMessage(key);
        for (int i = 0; i < placeholders.length; i += 2) {
            message = message.replace("{" + placeholders[i] + "}", placeholders[i + 1]);
        }
        return message;
    }

    public void setLanguageFileName(String languageFileName) {
        this.languageFileName = languageFileName;
    }
}
