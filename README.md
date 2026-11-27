# War Stomp / 战争践踏

[中文](#zh) | [English](#en)

---

<a id="zh"></a>

## 中文

一个面向 **Minecraft Java 版 1.21.8 Fabric** 的靴子附魔模组。

穿上带有“战争践踏”附魔的靴子后，不会受到摔落伤害。按住 Shift 落地会引发随高度增强的爆炸；站在地面按住 Shift 可以蓄力起跳，松开后起跳并在落地时再次引发冲击。

> 作者：雨汐Lur  
> 环境：Minecraft 1.21.8 / Fabric Loader 0.16.14+ / Java 21

### 功能

- **战争践踏附魔**：只能附在靴子上，支持皮革、锁链、铁、金、钻石、下界合金靴。
- **免疫摔落伤害**：穿着附魔靴子时不会受到摔落伤害。
- **落地冲击**：高处落下并按住 Shift 落地时触发；高度越高，半径、伤害和击退越强；会破坏方块并产生掉落物，对周围生物、玩家和实体造成伤害与击退。
- **蓄力起跳**：站在地面按住 Shift 蓄力；BossBar 显示进度；2 秒填满，实际最多蓄力 10 秒；0.5 秒以内松开不会跳；松开 Shift 起跳并产生小爆炸；蓄力跳落地时自动触发冲击。
- **可配置**：按 `~` 或通过 Mod Menu 打开配置界面。

### 环境要求

| 项目 | 要求 |
|---|---|
| Minecraft | 1.21.8 |
| Fabric Loader | 0.16.14+ |
| Java | 21 |
| Fabric API | 必需 |
| Cloth Config API | 必需，19.0.147 |
| Mod Menu | 可选，15.0.2 |

### 安装

1. 安装 Fabric Loader 1.21.8。
2. 把以下文件放入 `.minecraft/mods`：
   - `war-stomp-1.0.0.jar`
   - Fabric API
   - Cloth Config API
   - Mod Menu（可选）
3. 启动 Fabric 1.21.8 客户端。

多人服务器需要服务端也安装本模组和 Cloth Config，配置以服务端 `config/warstomp.json` 为准。

### 获取附魔书

开启作弊后按 `T` 输入：

```mcfunction
/give @p minecraft:enchanted_book[minecraft:custom_name='{"text":"战争践踏"}',minecraft:stored_enchantments={levels:{"warstomp:war_stomp":1}}] 1
```

或直接给附魔靴子：

```mcfunction
/give @p minecraft:diamond_boots[minecraft:enchantments={levels:{"warstomp:war_stomp":1}}] 1
```

### 用法

**落地冲击**：穿上附魔靴子，从高处落下，按住 Shift 落地。不按 Shift 不触发冲击，但仍然免摔伤。

**蓄力起跳**：站在地面按住 Shift，BossBar 显示蓄力；0.5 秒后松开可起跳；2 秒填满，最多蓄力 10 秒；松开 Shift 起跳，落地自动触发冲击。

### 配置

- 游戏内按 `~`
- 或 **Mod Menu → War Stomp → Configure**
- 按键可在 **选项 → 控制 → 按键绑定 → 战争践踏** 中修改。

| 按钮 | 行为 |
|---|---|
| 取消 | 不保存，直接退出，修改全部丢弃 |
| 应用 | 保存当前配置，留在界面 |
| 退出 | 有修改时询问是否保存并退出 |
| 默认 | 恢复默认值，需要再点“应用”才保存 |

按 `Esc` 也会走“退出”逻辑。

| 参数 | 默认值 | 说明 |
|---|---:|---|
| 最小触发高度 | 1.0 | 低于该高度不触发落地冲击 |
| 最大爆炸半径 | 10.0 | 落地爆炸半径上限 |
| 基础爆炸半径 | 2.5 | 基础半径 |
| 每格高度增加半径 | 0.5 | 高度越高半径越大 |
| 基础伤害 | 8.0 | 基础伤害 |
| 每格高度增加伤害 | 2.5 | 高度越高伤害越高 |
| 最大伤害 | 200.0 | 伤害上限 |
| 基础击退 | 1.0 | 基础击退力度 |
| 每格高度增加击退 | 0.15 | 高度越高击退越强 |
| 最大击退 | 5.0 | 击退上限 |
| 进度条填满时间 | 40 tick | 2 秒 |
| 最大蓄力时间 | 200 tick | 10 秒 |
| 最小蓄力时间 | 10 tick | 0.5 秒 |
| 基础跳跃力度 | 0.42 | 起跳基础速度 |
| 每点蓄力增加跳跃 | 1.4 | 蓄力越满跳得越高 |
| 起跳爆炸半径 | 2.0 | 起跳小爆炸半径 |
| 起跳爆炸伤害 | 8.0 | 起跳小爆炸伤害 |
| 起跳爆炸击退 | 1.0 | 起跳小爆炸击退 |

配置文件：

```text
config/warstomp.json
```

### ⚠️ 性能警告与免责声明

**最大爆炸半径没有硬性上限。**

设置过大时，游戏需要处理大量方块破坏、掉落物、实体伤害和粒子效果，可能导致严重卡顿、游戏崩溃、存档损坏或电脑卡死/损坏。

**免责声明：如果因此对您造成损失（包括但不限于游戏存档损坏、电脑损坏等），作者不承担任何责任。**

推荐将最大爆炸半径控制在 **10～12** 以内。配置界面中也会显示红色性能警告和金色免责声明。

### 从源码构建

需要 JDK 21。

```bash
./gradlew build
```

Windows：

```bat
gradlew.bat build
```

产物：

```text
build/libs/war-stomp-1.0.0.jar
```

> `gradle.properties` 当前固定了 `org.gradle.java.home=D:/JDK/jdk21`，如果你使用其他 JDK 路径，请修改或删除这一行。

### 兼容性

- 仅支持 Minecraft 1.21.8。
- 仅支持 Fabric，不支持 Forge / NeoForge。
- 附魔数据位于 `data/warstomp/enchantment/war_stomp.json`。
- 配置界面依赖 Cloth Config API。

---

<a id="en"></a>

## English

A boot enchantment mod for **Minecraft Java Edition 1.21.8 Fabric**.

Wearing boots enchanted with **War Stomp** makes you immune to fall damage. Landing while sneaking creates a height-scaled explosion. You can also charge a jump by sneaking on the ground, then release Shift to launch; the landing triggers another shockwave.

> Author: 雨汐Lur  
> Environment: Minecraft 1.21.8 / Fabric Loader 0.16.14+ / Java 21

### Features

- **War Stomp enchantment**: applies to boots; supports leather, chainmail, iron, golden, diamond, and netherite boots.
- **Fall damage immunity**: wearing enchanted boots prevents all fall damage.
- **Landing shockwave**: triggered by landing while holding Shift; higher falls create larger explosions, more damage, and stronger knockback; blocks are destroyed and drop items; nearby mobs, players, and entities are damaged and knocked back.
- **Charged jump**: hold Shift on the ground to charge; a BossBar shows progress; the bar fills in 2 seconds and you can charge up to 10 seconds; releasing before 0.5 seconds does not launch; releasing Shift launches you with a small takeoff explosion; landing after a charged jump triggers the shockwave automatically.
- **Configurable**: press `~` or use Mod Menu to open the config screen.

### Requirements

| Requirement | Version |
|---|---|
| Minecraft | 1.21.8 |
| Fabric Loader | 0.16.14+ |
| Java | 21 |
| Fabric API | Required |
| Cloth Config API | Required, 19.0.147 |
| Mod Menu | Optional, 15.0.2 |

### Installation

1. Install Fabric Loader for Minecraft 1.21.8.
2. Put these files into `.minecraft/mods`:
   - `war-stomp-1.0.0.jar`
   - Fabric API
   - Cloth Config API
   - Mod Menu (optional)
3. Launch the Fabric 1.21.8 client.

For multiplayer, the server also needs this mod and Cloth Config. The server-side `config/warstomp.json` is authoritative.

### Getting the Enchanted Book

Enable cheats, press `T`, and run:

```mcfunction
/give @p minecraft:enchanted_book[minecraft:custom_name='{"text":"War Stomp"}',minecraft:stored_enchantments={levels:{"warstomp:war_stomp":1}}] 1
```

Or give enchanted boots directly:

```mcfunction
/give @p minecraft:diamond_boots[minecraft:enchantments={levels:{"warstomp:war_stomp":1}}] 1
```

### Usage

**Landing shockwave**: wear the boots, fall from a height, and hold Shift while landing. Landing without Shift does not trigger the shockwave, but you still take no fall damage.

**Charged jump**: stand on the ground and hold Shift; the BossBar shows charge progress. Release after 0.5 seconds to jump; the bar fills in 2 seconds and you can charge up to 10 seconds. Release Shift to launch; the landing triggers a shockwave automatically.

### Configuration

- Press `~` in game.
- Or **Mod Menu → War Stomp → Configure**.
- Change the keybind in **Options → Controls → Key Binds → War Stomp**.

| Button | Behavior |
|---|---|
| Cancel | Discard changes and close |
| Apply | Save current values and stay in the screen |
| Exit | If there are unsaved changes, ask whether to save and exit |
| Default | Restore defaults; click Apply to save |

Pressing `Esc` also uses the Exit behavior.

| Option | Default | Description |
|---|---:|---|
| Minimum Fall Distance | 1.0 | Minimum fall distance required for the landing shockwave |
| Max Explosion Radius | 10.0 | Maximum landing explosion radius |
| Base Explosion Radius | 2.5 | Base radius |
| Radius per Block | 0.5 | Extra radius per block of fall height |
| Base Damage | 8.0 | Base damage |
| Damage per Block | 2.5 | Extra damage per block of fall height |
| Max Damage | 200.0 | Damage cap |
| Base Knockback | 1.0 | Base knockback |
| Knockback per Block | 0.15 | Extra knockback per block of fall height |
| Max Knockback | 5.0 | Knockback cap |
| Charge Bar Ticks | 40 | Ticks to fill the charge bar (2 seconds) |
| Max Charge Ticks | 200 | Maximum charge time (10 seconds) |
| Min Charge Ticks | 10 | Minimum charge time before jumping (0.5 seconds) |
| Base Jump Power | 0.42 | Base jump velocity |
| Jump per Charge | 1.4 | Extra jump velocity per charge ratio |
| Takeoff Explosion Radius | 2.0 | Radius of the small takeoff explosion |
| Takeoff Explosion Damage | 8.0 | Damage of the takeoff explosion |
| Takeoff Explosion Knockback | 1.0 | Knockback of the takeoff explosion |

Config file:

```text
config/warstomp.json
```

### ⚠️ Performance Warning and Disclaimer

**There is no hard cap on the maximum explosion radius.**

Extremely large values can force the game to process a huge number of block breaks, dropped items, entity damage calculations, and particles. This may cause severe lag, game crashes, save corruption, or computer freezes/damage.

**Disclaimer: The author is not responsible for any loss or damage caused by this mod, including but not limited to corrupted game saves or computer damage.**

A maximum explosion radius of **10–12** is recommended. The config screen also shows a red performance warning and a gold disclaimer.

### Building

JDK 21 is required.

```bash
./gradlew build
```

Windows:

```bat
gradlew.bat build
```

Output:

```text
build/libs/war-stomp-1.0.0.jar
```

> `gradle.properties` currently pins `org.gradle.java.home=D:/JDK/jdk21`. Remove or change it if your JDK is installed elsewhere.

### Compatibility

- Minecraft 1.21.8 only.
- Fabric only; Forge and NeoForge are not supported.
- Enchantment data is defined in `data/warstomp/enchantment/war_stomp.json`.
- The config screen requires Cloth Config API.

---

## License

CC0-1.0
