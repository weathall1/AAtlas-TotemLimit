package com.aatlas.totemlimit.listeners;

import com.aatlas.totemlimit.TotemLimit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.event.player.PlayerJoinEvent;
import io.papermc.paper.event.player.PlayerItemPickupEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.meta.BlockStateMeta;
import org.bukkit.block.ShulkerBox;

public class TotemLimitListener implements Listener {
    private final TotemLimit plugin;

    public TotemLimitListener(TotemLimit plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onPlayerPickupItem(PlayerItemPickupEvent event) {
        Player player = event.getPlayer();
        if (player.hasPermission("aatlas.totemlimit.bypass")) {
            return;
        }
        ItemStack item = event.getItem().getItemStack();
        if (item.getType() == Material.TOTEM_OF_UNDYING) {
            int currentTotems = countTotemsInInventory(player);
            if (currentTotems + item.getAmount() > plugin.getConfigManager().getMaxTotem()) {
                event.setCancelled(true);
                String message = plugin.getLanguageManager().getMessage("pickup-denied", "amount", String.valueOf(plugin.getConfigManager().getMaxTotem()));
                sendActionBar(player, ChatColor.translateAlternateColorCodes('&', message));
            } else {
                checkAndDropExcessTotems(player);
            }
        } else if (item.getType().toString().contains("SHULKER_BOX") && plugin.getConfigManager().isRestrictTotemsInContainers() && !player.hasPermission("aatlas.totemlimit.bypass.containers")) {
            // Check and remove totems from picked up shulker box
            boolean removed = removeTotemsFromShulkerItem(item, player);
            if (removed) {
                String message = plugin.getLanguageManager().getMessage("cannot-place-in-container");
                sendActionBar(player, ChatColor.translateAlternateColorCodes('&', message));
            }
        }
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        if (player.hasPermission("aatlas.totemlimit.bypass")) {
            return;
        }
        checkAndDropExcessTotems(player);
        checkAndRemoveTotemsFromContainers(player);
    }

    @EventHandler
    public void onInventoryClose(InventoryCloseEvent event) {
        if (event.getPlayer() instanceof Player) {
            Player player = (Player) event.getPlayer();
            if (player.hasPermission("aatlas.totemlimit.bypass")) {
                return;
            }
            plugin.getServer().getScheduler().runTaskLater(plugin, () -> {
                checkAndDropExcessTotems(player);
                checkAndRemoveTotemsFromContainers(player);
            }, 1L);
        }
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player)) return;
        Player player = (Player) event.getWhoClicked();
        if (player.hasPermission("aatlas.totemlimit.bypass")) {
            return;
        }
        if (!plugin.getConfigManager().isRestrictTotemsInContainers()) return;

        Inventory clickedInventory = event.getClickedInventory();
        ItemStack cursor = event.getCursor();
        ItemStack currentItem = event.getCurrentItem();

        boolean isRestrictedInventory = (event.getView().getType() == InventoryType.SHULKER_BOX || event.getView().getType() == InventoryType.ENDER_CHEST);
        if (!isRestrictedInventory) return;

        if (clickedInventory != null && clickedInventory.getType() == event.getView().getType() && cursor != null && cursor.getType() == Material.TOTEM_OF_UNDYING) {
            if (!player.hasPermission("aatlas.totemlimit.bypass.containers")) {
                event.setCancelled(true);
                String message = plugin.getLanguageManager().getMessage("cannot-place-in-container");
                sendActionBar(player, ChatColor.translateAlternateColorCodes('&', message));
                return;
            }
        }

        if (event.isShiftClick() && currentItem != null && currentItem.getType() == Material.TOTEM_OF_UNDYING && event.getClickedInventory() != event.getView().getTopInventory()) {
            if (!player.hasPermission("aatlas.totemlimit.bypass.containers")) {
                event.setCancelled(true);
                String message = plugin.getLanguageManager().getMessage("cannot-place-in-container");
                sendActionBar(player, ChatColor.translateAlternateColorCodes('&', message));
            }
        }
    }

    private void checkAndDropExcessTotems(Player player) {
        int maxTotem = plugin.getConfigManager().getMaxTotem();
        int currentTotems = countTotemsInInventory(player);
        if (currentTotems > maxTotem) {
            int excess = currentTotems - maxTotem;
            PlayerInventory inventory = player.getInventory();
            Location location = player.getLocation();

            for (int i = 0; i < inventory.getSize(); i++) {
                ItemStack item = inventory.getItem(i);
                if (item != null && item.getType() == Material.TOTEM_OF_UNDYING) {
                    int amount = item.getAmount();
                    if (amount <= excess) {
                        inventory.setItem(i, null);
                        player.getWorld().dropItemNaturally(location, item);
                        excess -= amount;
                    } else {
                        item.setAmount(amount - excess);
                        ItemStack dropItem = item.clone();
                        dropItem.setAmount(excess);
                        player.getWorld().dropItemNaturally(location, dropItem);
                        excess = 0;
                    }
                    if (excess <= 0) break;
                }
            }

            String message = plugin.getLanguageManager().getMessage("pickup-denied", "amount", String.valueOf(maxTotem));
            sendActionBar(player, ChatColor.translateAlternateColorCodes('&', message));
        }
    }

    private void checkAndRemoveTotemsFromContainers(Player player) {
        if (!plugin.getConfigManager().isRestrictTotemsInContainers()) return;
        if (player.hasPermission("aatlas.totemlimit.bypass.containers")) return;

        boolean removedFromEnder = removeTotemsAndDrop(player.getEnderChest(), player);
        boolean removedFromShulker = false;

        PlayerInventory inventory = player.getInventory();
        for (ItemStack item : inventory.getContents()) {
            if (item != null && item.getType().toString().contains("SHULKER_BOX")) {
                if (item.hasItemMeta() && item.getItemMeta() instanceof org.bukkit.inventory.meta.BlockStateMeta) {
                    org.bukkit.inventory.meta.BlockStateMeta meta = (org.bukkit.inventory.meta.BlockStateMeta) item.getItemMeta();
                    if (meta.hasBlockState() && meta.getBlockState() instanceof org.bukkit.block.ShulkerBox) {
                        org.bukkit.block.ShulkerBox shulker = (org.bukkit.block.ShulkerBox) meta.getBlockState();
                        if (removeTotemsAndDrop(shulker.getInventory(), player)) {
                            removedFromShulker = true;
                        }
                        meta.setBlockState(shulker);
                        item.setItemMeta(meta);
                    }
                }
            }
        }

        if (removedFromEnder || removedFromShulker) {
            String message = plugin.getLanguageManager().getMessage("cannot-place-in-container");
            sendActionBar(player, ChatColor.translateAlternateColorCodes('&', message));
        }
    }

    private boolean removeTotemsAndDrop(Inventory container, Player player) {
        boolean removed = false;
        Location location = player.getLocation();
        for (int i = 0; i < container.getSize(); i++) {
            ItemStack item = container.getItem(i);
            if (item != null && item.getType() == Material.TOTEM_OF_UNDYING) {
                container.setItem(i, null);
                player.getWorld().dropItemNaturally(location, item);
                removed = true;
            }
        }
        return removed;
    }

    private boolean removeTotemsFromShulkerItem(ItemStack shulkerItem, Player player) {
        boolean removed = false;
        if (shulkerItem.hasItemMeta() && shulkerItem.getItemMeta() instanceof BlockStateMeta) {
            BlockStateMeta meta = (BlockStateMeta) shulkerItem.getItemMeta();
            if (meta.hasBlockState() && meta.getBlockState() instanceof ShulkerBox) {
                ShulkerBox shulker = (ShulkerBox) meta.getBlockState();
                removed = removeTotemsAndDrop(shulker.getInventory(), player);
                meta.setBlockState(shulker);
                shulkerItem.setItemMeta(meta);
            }
        }
        return removed;
    }

    private int countTotemsInInventory(Player player) {
        int count = 0;
        for (ItemStack item : player.getInventory().getContents()) {
            if (item != null && item.getType() == Material.TOTEM_OF_UNDYING) {
                count += item.getAmount();
            }
        }
        return count;
    }

    private void sendActionBar(Player player, String message) {
        player.spigot().sendMessage(net.md_5.bungee.api.ChatMessageType.ACTION_BAR, new net.md_5.bungee.api.chat.TextComponent(message));
    }
}
