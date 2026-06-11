package com.aatlas.totemlimit.expansions;

import com.aatlas.totemlimit.TotemLimit;
import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import org.bukkit.OfflinePlayer;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class TotemLimitExpansion extends PlaceholderExpansion {
    private final TotemLimit plugin;

    public TotemLimitExpansion(TotemLimit plugin) {
        this.plugin = plugin;
    }

    @Override
    public @NotNull String getIdentifier() {
        return "xtotemlimit";
    }

    @Override
    public @NotNull String getAuthor() {
        return "weathall1";
    }

    @Override
    public @NotNull String getVersion() {
        return "1.0";
    }

    @Override
    public boolean persist() {
        return true;
    }

    @Override
    public @Nullable String onRequest(OfflinePlayer player, @NotNull String params) {
        if (params.equalsIgnoreCase("max")) {
            return String.valueOf(plugin.getConfigManager().getMaxTotem());
        }
        return null;
    }
}
