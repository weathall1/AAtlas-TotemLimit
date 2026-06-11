# 🛡️ AAtlas TotemLimit

![Version](https://img.shields.io/badge/version-1.0.0-green.svg)
![Platform](https://img.shields.io/badge/platform-Paper%20/%20Spigot-gold.svg)
![Java](https://img.shields.io/badge/java-21%2B-orange.svg)

**AAtlas TotemLimit** is a high-performance, lightweight inventory balancing plugin for PvP servers. It prevents "totem spamming" by strictly limiting the number of Totems of Undying a player can carry in their inventory or hide within containers.

---

## ✨ Features

- **Inventory Carrying Limit**: Set a hard cap on how many Totems of Undying a player can hold in their inventory (default: 1).
- **Container Restriction**: Automatically blocks players from storing totems in **Shulker Boxes** or **Ender Chests** to prevent quick combat re-supplying.
- **Smart Cleanup Engine**: Periodically checks and drops excess totems if a player manages to exceed the limit (on join, inventory close, etc.).
- **Pickup Prevention**: Prevents players from picking up new totems if their inventory has already reached the configured maximum.
- **PlaceholderAPI Support**: Show the server's totem limit in scoreboards or TAB.
- **Performance Optimized**: Zero impact on server TPS; uses event-driven logic and tick-distributed checks.

---

## 🎮 Commands & Permissions

| Command | Description | Permission Node | Default |
| :--- | :--- | :--- | :--- |
| `/totemlimit set <amount>` | Change the global carrying limit | `aatlas.totemlimit.admin` | `op` |
| `/totemlimit reload` | Reload the plugin configuration | `aatlas.totemlimit.admin` | `op` |

---

## 🔑 Permissions Reference

### Bypass Nodes
*   `aatlas.totemlimit.bypass` - Bypass all inventory carrying restrictions.
*   `aatlas.totemlimit.bypass.containers` - Allow storing totems in Shulker Boxes and Ender Chests.

### Admin Node
*   `aatlas.totemlimit.admin` - Access to administrative commands.

---

## 📊 Placeholders

If **PlaceholderAPI** is installed, you can use:
- `%xtotemlimit_max%`: The current maximum number of totems allowed per player.

---

## 🛠️ Installation

1. Download the latest `.jar` file.
2. Place it in your server's `plugins` folder.
3. Restart the server.
4. Configure the limit in `plugins/AAtlas-TotemLimit/config.yml` or via `/totemlimit set`.
