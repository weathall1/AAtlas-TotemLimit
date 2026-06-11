package com.aatlas.totemlimit.managers;

import com.aatlas.totemlimit.TotemLimit;
import org.bukkit.configuration.file.FileConfiguration;

import java.util.ArrayList;
import java.util.List;

public class ConfigManager {
    private final TotemLimit plugin;
    private int maxTotem;
    private String languageFileName;
    private List<String> commandAliases;
    private boolean restrictTotemsInContainers; // New config option

    public ConfigManager(TotemLimit plugin) {
        this.plugin = plugin;
        plugin.saveDefaultConfig();
    }

    public void loadConfig() {
        plugin.reloadConfig();
        FileConfiguration config = plugin.getConfig();

        maxTotem = config.getInt("max-totem", 1);
        languageFileName = config.getString("language", "en_US");
        commandAliases = config.getStringList("commands.aliases");
        if (commandAliases.isEmpty()) {
            commandAliases = new ArrayList<>();
            commandAliases.add("tl");
            commandAliases.add("totemlimit");
        }
        restrictTotemsInContainers = config.getBoolean("restrict-totems-in-containers", true); // New
    }

    public void saveConfig() {
        FileConfiguration config = plugin.getConfig();
        config.set("max-totem", maxTotem);
        config.set("restrict-totems-in-containers", restrictTotemsInContainers); // New
        plugin.saveConfig();
    }

    // Getters
    public int getMaxTotem() {
        return maxTotem;
    }

    public void setMaxTotem(int maxTotem) {
        this.maxTotem = maxTotem;
    }

    public String getLanguageFileName() {
        return languageFileName;
    }

    public List<String> getCommandAliases() {
        return commandAliases;
    }

    public boolean isRestrictTotemsInContainers() { // New
        return restrictTotemsInContainers;
    }

    public void setRestrictTotemsInContainers(boolean restrict) { // New
        this.restrictTotemsInContainers = restrict;
    }
}
