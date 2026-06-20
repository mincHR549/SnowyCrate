# TODO — SnowyCrate Development Roadmap

> This file tracks planned features, improvements, and known issues.
> Updated: 2026-06-20

---

## 🔜 Immediate (Next Up)

### 🎬 Animation System
- [ ] Spin/roulette animation GUI on crate open
- [ ] Configurable animation duration per crate
- [ ] Animated reward reveal (slot machine style)
- [ ] Config: `animationType` (spin, roulette, instant)

### 🗺️ Physical Crate Blocks
- [ ] Place crates as physical blocks in the world
- [ ] Right-click to open with key
- [ ] Per-crate block material override
- [ ] Block data persistence across restarts
- [ ] Crate placement tool (/crate wand)

## 🌟 Short-term

### ✨ Particle & Sound Effects
- [ ] Configurable particle effects on open/win
- [ ] Sound effects per reward rarity
- [ ] Firework customization (color, shape)

### 📊 Statistics & Leaderboards
- [ ] Track total crate opens per player
- [ ] Track rewards won per player
- [ ] In-game leaderboard GUI
- [ ] Command: `/sc stats [player]`

### 👥 Permission-based Rewards
- [ ] Different reward pools per permission group
- [ ] VIP bonus: extra rewards/doubled rewards
- [ ] Config: `permission-required` on reward

## 🚀 Medium-term

### 🌐 Multi-language Support
- [ ] Complete English locale (en_US)
- [ ] Complete Chinese locale (zh_CN)
- [ ] Auto-detect client locale
- [ ] Custom locale loading from `lang/` folder

### 🔧 Admin Enhancements
- [ ] Preview reward pool in GUI
- [ ] Drag-and-drop reward reordering in edit GUI
- [ ] Test roll simulation (/crate test <id> <times>)
- [ ] Command: `/sc create <name>` — create crate in-game

### 🗄️ Database Improvements
- [ ] HikariCP connection pooling for MySQL
- [ ] Database migrations (versioned schema)
- [ ] Async database operations

## 📋 Known Issues

- SQLite ON DUPLICATE KEY fallback is handled but messy — needs refactor
- CrateOpenListener is empty (no physical block support yet)
- No tab completion on commands
- No cooldown system for crate opens
- No confirmation dialog before deleting crates/rewards in GUI

## 💡 Ideas (Not Yet Prioritized)

- Battle pass integration
- Mystery box crate type (random item from pool, no choice)
- Crate opening cooldown per player
- Discord webhook on legendary/mythic wins
- API for other plugins to trigger rewards
- PlaceholderAPI support
- Coupon code system
- Crate opening streak bonuses (open N crates in a row = bonus)
