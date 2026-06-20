# ❄️ SnowyCrate

Advanced crate and daily reward system for Minecraft servers (Spigot/Paper 1.16+).

[![License](https://img.shields.io/badge/license-MIT-blue.svg)](LICENSE)
[![Made by SnowyMC](https://img.shields.io/badge/Made%20by-SnowyMC-ff69b4)](https://snowymc.top)

---

## ✨ Features

| Feature | Status |
|---------|--------|
| 🎁 **Crate System** — Multiple crates with YAML configuration | ✅ Done |
| 🎲 **Weighted Random Rewards** — Probability-based reward selection | ✅ Done |
| 🎆 **Rich Reward Types** — Commands, money (Vault), PlayerPoints, EXP, items, fireworks, broadcast | ✅ Done |
| 📆 **Daily Rewards** — Streak-based daily claim with tiered bonuses | ✅ Done |
| 🗝️ **Key System** — Per-crate key inventory, give/take commands | ✅ Done |
| 🖥️ **Admin GUI** — In-game crate & reward editor (no config editing needed) | ✅ Done |
| 💾 **Dual Database** — SQLite (default) or MySQL | ✅ Done |
| 🔄 **Animation System** — Reward spin/roulette animation on crate open | 🔜 Planned |
| 🗺️ **Physical Crate Blocks** — Place crates in-world, right-click to open | 🔜 Planned |
| ✨ **Particle & Sound Effects** — Visual/audio feedback on crate open | 🔜 Planned |
| 👥 **Permission-based Rewards** — Different reward pools for different ranks | 🔜 Planned |
| 📊 **Statistics Tracking** — Track openings, wins, luckiest players | 🔜 Planned |
| 🌐 **Multi-language Support** — i18n for Chinese/English | 🔜 Planned |

---

## 📥 Installation

1. Download the latest `SnowyCrate.jar` from [Releases](https://github.com/mincHR549/SnowyCrate/releases)
2. Place it in your server's `plugins/` folder
3. Restart the server (or `/reload`)
4. Configure crates in `plugins/SnowyCrate/crates/`

## ⚙️ Commands

| Command | Permission | Description |
|---------|-----------|-------------|
| `/sc crates` | `snowycrate.use` | Open crate list GUI |
| `/sc daily` | `snowycrate.use` | Claim daily reward |
| `/sc give <player> <crate> <amount>` | `snowycrate.admin` | Give crate keys to a player |
| `/sc reload` | `snowycrate.admin` | Reload configuration & crates |
| `/sc help` | `snowycrate.use` | Show help menu |

## 🔑 Permissions

| Permission | Default | Description |
|-----------|---------|-------------|
| `snowycrate.use` | `true` | Use crate and daily commands |
| `snowycrate.admin` | `op` | Admin commands (give, reload) |

## ⚙️ Configuration

### `config.yml`

```yaml
database:
  useMySQL: false
  host: localhost
  port: 3306
  database: snowycrate
  user: root
  password: ""

daily:
  rewardResetHour: 24

bstats-id: 0
```

### Crate Configuration (`crates/<id>.yml`)

```yaml
id: votecrate
displayName: "&6&lVote Crate"
itemMaterial: CHEST
lore:
  - "&7Vote for the server"
  - "&7and get rewards!"
  - ""
  - "&eClick to open"
dailyFreeKeys: 1
broadcastOnWin: true
openSound: BLOCK_CHEST_OPEN
animationType: spin
requireKey: true
animationDuration: 40
slot: -1

rewards:
  "0":
    displayName: "&aCommon Reward"
    itemMaterial: DIAMOND
    chance: 50.0
    commands:
      - "give %player% diamond 1"
    money: 100
  "1":
    displayName: "&bRare Reward"
    itemMaterial: EMERALD
    chance: 30.0
    commands:
      - "give %player% emerald 3"
    money: 500
    firework: true
  "2":
    displayName: "&6Legendary!"
    itemMaterial: GOLD_INGOT
    chance: 15.0
    commands:
      - "give %player% netherite_ingot 1"
    money: 1000
    firework: true
    broadcast: true
    broadcastMessage: "&6%player% &egot a legendary reward from the crate!"
  "3":
    displayName: "&d&lMythic"
    itemMaterial: NETHER_STAR
    chance: 5.0
    commands:
      - "give %player% nether_star 1"
    money: 5000
    playerPoints: 50
    firework: true
    broadcast: true
    broadcastMessage: "&d&l%player% &dwon the MYTHIC reward!"
```

---

## 🛠️ Building

```bash
./gradlew build
```

Built jar will be in `snowycrate-api/build/libs/`

## 📋 Requirements

- **Server:** Spigot / Paper 1.16+
- **Java:** 17+
- **Optional:** Vault (economy), PlayerPoints

## 📄 License

MIT License — see [LICENSE](LICENSE)

## 🌐 Links

- **[Website](https://snowymc.top)**
- **[GitHub](https://github.com/mincHR549/SnowyCrate)**
