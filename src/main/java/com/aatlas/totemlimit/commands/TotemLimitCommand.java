package com.aatlas.totemlimit.commands;

import com.aatlas.totemlimit.TotemLimit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;

public class TotemLimitCommand implements CommandExecutor {
    private final TotemLimit plugin;

    public TotemLimitCommand(TotemLimit plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("aatlas.totemlimit.admin")) {
            sender.sendMessage(ChatColor.RED + plugin.getLanguageManager().getMessage("no-permission"));
            return true;
        }

        if (args.length == 0) {
            sender.sendMessage(ChatColor.YELLOW + "Usage: /" + label + " <reload|set <amount>>");
            return true;
        }

        if (args[0].equalsIgnoreCase("reload")) {
            plugin.reloadPlugin();
            sender.sendMessage(ChatColor.GREEN + plugin.getLanguageManager().getMessage("config-reloaded"));
            return true;
        }

        if (args[0].equalsIgnoreCase("set") && args.length == 2) {
            try {
                int amount = Integer.parseInt(args[1]);
                if (amount < 0) {
                    sender.sendMessage(ChatColor.RED + plugin.getLanguageManager().getMessage("invalid-amount"));
                    return true;
                }
                plugin.getConfigManager().setMaxTotem(amount);
                plugin.getConfigManager().saveConfig();
                sender.sendMessage(ChatColor.GREEN + plugin.getLanguageManager().getMessage("amount-set", "amount", String.valueOf(amount)));
            } catch (NumberFormatException e) {
                sender.sendMessage(ChatColor.RED + plugin.getLanguageManager().getMessage("invalid-amount"));
            }
            return true;
        }

        sender.sendMessage(ChatColor.YELLOW + "Usage: /" + label + " <reload|set <amount>>");
        return true;
    }
}
