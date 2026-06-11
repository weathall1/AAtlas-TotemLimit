package com.aatlas.totemlimit.commands;

import com.aatlas.totemlimit.TotemLimit;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandMap;
import org.bukkit.command.CommandSender;

import java.lang.reflect.Field;
import java.util.List;

public class TotemLimitCommand implements CommandExecutor {
    private final TotemLimit plugin;

    public TotemLimitCommand(TotemLimit plugin, List<String> aliases) {
        this.plugin = plugin;
        registerDynamicCommands(aliases);
    }

    private void registerDynamicCommands(List<String> aliases) {
        try {
            Field commandMapField = Bukkit.getServer().getClass().getDeclaredField("commandMap");
            commandMapField.setAccessible(true);
            CommandMap commandMap = (CommandMap) commandMapField.get(Bukkit.getServer());

            for (String alias : aliases) {
                Command cmd = new Command(alias) {
                    @Override
                    public boolean execute(CommandSender sender, String label, String[] args) {
                        return TotemLimitCommand.this.onCommand(sender, this, label, args);
                    }
                };
                cmd.setPermission("aatlas.totemlimit.admin");
                cmd.setPermissionMessage(plugin.getLanguageManager().getMessage("no-permission"));
                commandMap.register(plugin.getDescription().getName(), cmd);
            }
        } catch (Exception e) {
            plugin.getLogger().severe("Failed to register dynamic commands: " + e.getMessage());
        }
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
