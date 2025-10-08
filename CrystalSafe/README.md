# CrystalSafe V2

A powerful WorldGuard region manager for End Crystals, with advanced features for PvP servers.

## Commands & Usage

### `/crystalsafe info`
Shows plugin information and credits.

### `/crystalsafe help`
Displays a list of all available commands and their usage.

### `/crystalsafe list`
Lists all regions where End Crystals are currently enabled.

### `/crystalsafe reload`
Reloads the plugin configuration from `config.yml`.

### `/crystalsafe region <enabled|disabled>`
Enables or disables End Crystals in the region you are currently standing in.

### `/crystalsafe blockdamage <region> <true|false>`
Controls whether End Crystal explosions break blocks in a specific region.
- Example: `/crystalsafe blockdamage spawn false`

### `/crystalsafe temp <region> <time>`
Temporarily enables End Crystals in a region for a set duration.
- Example: `/crystalsafe temp arena 1h30m`

### `/crystalsafe menu`
Opens a GUI to manage regions and crystal settings interactively.

### `/crystalsafe visualize`
Shows enabled regions with particles for easy visualization.

## Permissions
- `crystalsafe.admin`: Allows access to all CrystalSafe commands. (Default: OP)

## Configuration
- `mode`: `blacklist` (default) or `whitelist` for crystal protection logic.
- `disabled-worlds`: List of worlds where CrystalSafe is disabled.
- `blockdamage`: Per-region control for block damage from crystals.

## Features
- Whitelist/blacklist mode for region protection
- Per-world disabling
- Per-region block damage control
- Admin notifications for region changes
- Temporary access for events
- GUI and particle visualizer
- Dynamic tab completion for all commands

---
Made by Z31N - Discord: Zein_1
