# 🛡️ AAtlas TotemLimit

![Version](https://img.shields.io/badge/version-1.0.0-green.svg)
![Platform](https://img.shields.io/badge/platform-Paper%20/%20Spigot-gold.svg)
![Java](https://img.shields.io/badge/java-21%2B-orange.svg)

**AAtlas TotemLimit** is a lightweight, high-performance Minecraft plugin designed to prevent "totem spamming" in PvP. It limits the number of Totems of Undying a player can use within a specific timeframe, adding a strategic layer to combat.

---

## ✨ Features

- **Cooldown-Based Limitation**: Define how many totems can be used within a configurable time window.
- **Dynamic Permission Groups**: Set different limits for different player ranks (e.g., VIPs can use more totems).
- **Customizable Visuals & Sounds**: Play specific sounds or particles when a totem use is blocked.
- **PlaceholderAPI Support**: Display a player's remaining totem uses or cooldown status in scoreboards/TAB.
- **Performance Optimized**: Zero impact on server TPS; uses efficient event handling.

---

## 🎮 Commands & Permissions

| Command | Description | Permission Node | Default |
| :--- | :--- | :--- | :--- |
| `/totemlimit reload` | Reload the plugin configuration | `aatlas.totemlimit.admin` | `op` |

---

## 🔑 Permissions Reference

### Limit Groups
Define custom limits in `config.yml`. The plugin checks:
*   `aatlas.totemlimit.group.<name>` - Use the limit defined for `<name>` in the config.

### Bypass Node
*   `aatlas.totemlimit.bypass` - Bypass all totem usage restrictions.

---

## 📊 Placeholders

If **PlaceholderAPI** is installed, you can use:
- `%totemlimit_remaining%`: Number of totem uses left in the current window.
- `%totemlimit_cooldown%`: Time remaining until the next totem use is allowed.

---

## 🛠️ Installation

1. Download the latest `.jar` file.
2. Place it in your server's `plugins` folder.
3. Restart the server.
4. Configure the limits in `plugins/AAtlas-TotemLimit/config.yml`.
