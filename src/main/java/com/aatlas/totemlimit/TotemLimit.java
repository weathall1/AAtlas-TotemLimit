package com.aatlas.totemlimit;

import com.aatlas.totemlimit.commands.TotemLimitCommand;
import com.aatlas.totemlimit.expansions.TotemLimitExpansion;
import com.aatlas.totemlimit.listeners.TotemLimitListener;
import com.aatlas.totemlimit.managers.ConfigManager;
import com.aatlas.totemlimit.managers.LanguageManager;
import org.bukkit.plugin.java.JavaPlugin;

public class TotemLimit extends JavaPlugin {
    private ConfigManager configManager;
    private LanguageManager languageManager;
    private TotemLimitListener listener;
    private TotemLimitCommand commandExecutor;

    @Override
    public void onEnable() {
        // Initialize managers
        configManager = new ConfigManager(this);
        configManager.loadConfig();

        languageManager = new LanguageManager(this, configManager.getLanguageFileName());
        languageManager.loadLanguage();

        // Register listener
        listener = new TotemLimitListener(this);
        getServer().getPluginManager().registerEvents(listener, this);

        // Register command via plugin.yml declaration
        commandExecutor = new TotemLimitCommand(this);
        org.bukkit.command.PluginCommand cmd = getCommand("totemlimit");
        if (cmd != null) {
            cmd.setExecutor(commandExecutor);
        }

        // PlaceholderAPI support
        if (getServer().getPluginManager().getPlugin("PlaceholderAPI") != null) {
            new TotemLimitExpansion(this).register();
            getLogger().info("PlaceholderAPI support enabled.");
        }
    }

    public void reloadPlugin() {
        configManager.loadConfig();
        languageManager.setLanguageFileName(configManager.getLanguageFileName());
        languageManager.loadLanguage();
    }

    // Getters
    public ConfigManager getConfigManager() {
        return configManager;
    }

    public LanguageManager getLanguageManager() {
        return languageManager;
    }
}
