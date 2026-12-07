# 工程交接文档（交给下一位 AI / 开发者）

> 工程名：**附魔：器灵 / Weapon Spirit**
> modId：`weapon_spirit`　版本：`0.3.1.1`
> 平台：**Minecraft 1.20.1 · Forge 47.3.0**（official mappings）
> Java 包：`com.mcstudio.weaponspirit`
> 作者：Nyarlathotepous　许可证：MIT

---

## 0. 一分钟上手

```powershell
cd <你的工程目录>

# 构建（JDK 见第 2 节）
cmd /c "gradlew.bat build --console=plain > .bootstrap\build.log 2>&1"
# 产物：build/libs/weapon_spirit-0.3.1.1-forge-1.20.1.jar

# 单元测试（78 个）
cmd /c "gradlew.bat test --console=plain"

# 世界内测试（48 个 GameTest）
cmd /c "gradlew.bat runGameTestServer --console=plain"
# exitCode = 0 才算全过

# 自动截图（开发场景，产出 run/captures/screenshots/*.png）
cmd /c "gradlew.bat runClient -Pcapture -PcaptureWorld=capture --console=plain"
```

---

## 1. 这个模组是什么

给剑 / 弓 / 弩 / 三叉戟附上「生命」附魔后，武器会**觉醒成有性格的器灵**：
会说话（四种人格 × 低/高好感两套文案）、随杀敌成长（阶段名 + 数值加成）、
在万杀解锁大招、有忠诚回流、会替你挡致命一击、病娇武器还会排他。

---

## 2. 构建环境（别踩坑）

- JDK 17：设置 `JAVA_HOME`，或在 `~/.gradle/gradle.properties` 里指定 `org.gradle.java.installations.paths`
- Gradle 8.1.1（wrapper）
- 依赖缓存：`.gradle-home/`（工程内，别删）
- `mods.toml` 的显示名是**硬编码 UTF-8**；`gradle.properties` 会被 Gradle 按 ISO-8859-1 读，**不要**在里面写 `\uXXXX`

---

## 3. 目录结构（当前）

```
src/main/java/com/mcstudio/weaponspirit/
├── LifeEnchant.java                 mod 入口（MOD_ID = weapon_spirit）
├── enchant/ModEnchantments.java     生命附魔（1–2 级）+ 忠诚=原版 minecraft:loyalty
├── registry/                        ModItems（人性 / 精粹 / 残片）、ModBlocks、ModEffects
├── event/
│   ├── LifeEvents.java              核心事件总汇（战斗结算 / 台词 / 铁砧 / 击杀结算）
│   ├── LifeWorldEvents.java         tooltip、附魔台与宝箱、图鉴发放
│   ├── LifePanel.java               词条面板（H 键）的服务端数据
│   ├── LoyaltyHandler.java          忠诚回流（飞回 / 被抢回 / 拾取台词 + 成就）
│   ├── LifeGuard.java               替死/挡刀
│   └── ...
├── evolution/
│   ├── Perk.java / PerkSet.java     词条定义与随机池（含 exclude 机制）
│   ├── EvolutionManager.java        进化 UI 数据、PerkText.describe
│   ├── UltimateManager.java         大招释放、耐久/冷却、shape() 文案
│   ├── UltimateDomain.java          近战爆发（傲娇 / 病娇）+ 地形破坏闸门
│   ├── UltimateField.java           持续型大招（阳光光柱 / 高冷领域）
│   └── PerkEffects.java             词条具体效果（含摄魂夺魄 AI 锁定）
├── client/
│   ├── LifeClientUltimate3D.java    大招 3D 特效（阳光 / 高冷 / 傲娇 / 病娇）
│   ├── LifeClientBlackHole.java     黑洞几何特效
│   ├── LifeClientTextures.java      贴图注册表（含 V4 病娇刀锋贴图）
│   └── fx/                          Geometry / Billboards / WarpPost（黑洞透镜）/ YandereSlashWarp
├── util/
│   ├── LifeDialogues.java           台词库：4 人格 × 低/高好感 × 46 场景 + TIP
│   ├── LifeStage.java               阶段名与门槛（0/100/1k/1w/2w/3w/4w/5w）
│   ├── LifeHelper.java              武器判定 / 击杀 / 忠诚 / 残片 / sameWeapon 等
│   ├── LifePersona.java             四种人格
│   ├── LifeEmpower.java             人性 / 精粹强化生物
│   └── AdvancementGrants.java       成就发放
└── gametest/LifeGameTests.java      48 个 GameTest

src/main/resources/
├── assets/weapon_spirit/            贴图、模型、lang(zh_cn/en_us)、patchouli_books/weapon_guide
├── data/weapon_spirit/              配方、战利品表、成就、伤害类型、图鉴书
└── META-INF/mods.toml
```

---

## 4. 当前规则（**改动这里之前先读**）

### 4.1 觉醒与阶段
- 觉醒条件：**100 杀 + 生命 2 级**（`LifeHelper.canAwaken`），觉醒后写入人格标签。
- 阶段门槛：`0 / 100 / 1k / 1w / 2w / 3w / 4w / 5w`；附魔 2 级额外 +1 阶。
- 阶段名（`LifeStage`）：阳光 `初遇…依存/永恒`、傲娇 `…勉强承认你！/姑且算是唯一吧！`、
  高冷 `…真爱/唯一`、病娇 `…至死不渝/只看我就好了/我爱你×3…/（翻找数据栈中）…/已超出int类型上限？？`。

### 4.2 台词分层与频率
- **千杀前低好感 / 千杀后高好感**，`LifeDialogues.pick(persona, cat, random, kills)` 按击杀数选层；
  某层缺场景会回退另一层。

#### 4.2.1 触发概率
判定公式（`Cat.chance(persona)`）：

```
实际概率 = 基础概率 × 性格系数 × 全局倍率(dialogue.globalChanceFactor，默认 0.25)
```

- **全局倍率默认 0.25**：不配置时比旧版安静四倍。想回到旧版密度就把 `globalChanceFactor` 填 1.0。
- **基础概率 = 1.0 的场景不吃任何倍率**（觉醒 / 晋升 / 挡刀 / 破碎 / 铁砧 / 维度 / 转移台 /
  里程碑 / 强敌 / 忠诚回流 / 狂热 / 死亡以外的剧情节点）。降频**只影响闲聊类**，
  关键节点绝不会变成“有时候不说话”。
- 性格系数：阳光 1.6 / 病娇 1.6 / 傲娇 1.0 / 高冷 0.4。
- 玩家面板的「发言频率」滑条（0~2 倍）在全局倍率之外**再乘一次**；调到 0 = 硬静音。

#### 4.2.2 内置冷却（防刷屏）
冷却按玩家 × 场景记在 `PlayerPersistentData` 的 `PD_COOLDOWN` 里，**只有真的说出口才计时**。

| 场景 | 冷却 | 原因 |
| --- | --- | --- |
| KILL | 10 秒 | 一刀砍死一群时每只都会判定，必须有硬冷却 |
| COMBAT / FRIENDLY | 20 秒 | 连续挥砍即触发 |
| NOT_OWNER / FRENZY_KILL | 10 秒 | 换手、狂热连杀都会连发 |
| IDLE | 30 秒 | 长时间不操作 |
| PERIODIC | 60 秒 | 随身闲聊；**判定失败后 30 秒才重试**（原来 10 秒，是刷屏主因） |
| LONG_IDLE | 120 秒 | 重新拿起武器的第一句话 |
| PLAYER_DEATH | 5 分钟 | 同一把武器不要反复安慰 |

#### 4.2.4 玩家设置的存放位置（重要）
**玩家设置一律写进 `PlayerPersisted` 子标签，不能写在 persistentData 顶层。**

Forge 的 `ServerPlayer#restoreFrom` 在重生 / 换维度时只搬运 `PlayerPersisted`，
顶层键会被直接丢掉（表现为“调好的发言频率死一次就回默认”）。
统一入口在 `LifeHelper`：`prefs()` / `prefFlag()` / `setPrefFlag()` /
`prefDouble()` / `setPrefDouble()`，并且在读取时会自动把旧存档放在顶层的同名键搬进来。

当前走设置袋的键：`life_chat_mult`、`life_no_chat`、`life_no_screenfx`、
`life_no_bloodfx`、`life_no_terrain`。
冷却、计时、坐标缓存、箭矢倍率这类**当场状态**仍然留在顶层（死亡重置是预期行为）。

#### 4.2.3 玩家死亡台词
- `trigger`：玩家真死（挡刀救回来的不算）→ `LifeEvents.recordDeathWeapon` 只把武器 NBT 快照存档；
  **重生后** `LifeEvents.onRespawn` 才开口（死亡界面会盖住聊天框，当场说玩家看不见）。
- 快照存在服务端内存 `PENDING_DEATH_WEAPON`（key = UUID），退出/重连后自然失效，不写存档、不脏 NBT。
- 4 性格 × 高低好感 = 8 句，死亡台词**不加颜文字/爱心**（`decorate` 对 PLAYER_DEATH 直接返回原句）。

### 4.3 忠诚回流（第 43 期统一）
- 规则：**生命 + 原版忠诚 + 已觉醒（百杀）** 三者齐备才回手，剑/弓/弩/三叉戟一致。
- 实现：`LoyaltyHandler.hasLoyalty()`；成就 `loyalty` 在**真的回手时**发放。
- 已知例外：三叉戟作为**投掷物**时，原版 `ThrownTrident` 自己会飞回（我们没改原版），
  所以“未觉醒的三叉戟被投出去”仍会被原版送回；物品落地/被抢走走的是我们的规则。

### 4.4 铁砧
| 摆法 | 结果 |
| --- | --- |
| 残片（左）+ 灵魂精粹（右） | 还原武器；1 个=1 点耐久，最多吃 3 个 |
| 残片（左）+ 人性（右） | 还原并**修满**，人性不消耗（有补回保险） |
| 材料在左、残片在右 | **不产出**（避免原版清空左格吃掉材料） |
| 受损武器 + 精粹 / 人性 | 精粹 34%×个数、人性修满；耐久已满时给提示 |
| 忠诚附魔书 + 剑/弓/弩/三叉戟 | 可打、可合并到 III，**不需要先有生命**；创造模式花费 1（见第 5 节坑 8） |
- 花费用 `anvil.restoreCost`（默认 5）；**创造模式一律 0**。
- 创造栏里的残片带来源 NBT（示例：1 级器灵铁剑），否则无法还原。

### 4.5 词条随机池
- `PerkSet.rollOptions(..., excluded)`：三叉戟**排除「横扫」**（三叉戟没有横扫机制）。
- 末影猎杀者是隐藏词条，只能靠弓近战击杀末影人获得。

### 4.5.1 词条面板
- 发言频率滑条：拖动停下自动保存（防抖 4 tick），0 = 硬静音（连必定发言一起静音）；
  滑块是**在全局倍率 0.25 之上的再缩放**，×1.0 ≈ 旧版的四分之一密度。
- 面板右侧还有缩放滑条；`[fx]`、`[血枪粒子]`、`[地形破坏]` 三个开关。自动连击/自动放箭只走 **G 键**（标记 `life_rapid_fire`），战斗里随时可切。

## 4.5.1.5 弓箭自动/疾弦
- **疾弦（QUICK_DRAW）与连发开关解耦**：即使 G 键的自动连击关着，装了疾弦也会提前放箭；加成**上限 150%**。
- **连发**：保持拉弓 + `nextBowTick` 冷却间隔出箭（不 stopUsingItem）。
- **非连发 + 疾弦**：每次拉弓只自动放**一**箭（`quickDrawFired`，松手复位），避免反复 stop/restart 的抽搐。
- 出箭后会**按准星重设刚生成那支箭的速度**（零散布），避免"看得见的箭偏"。
- **致命箭**：不再给同一支箭加倍，而是在身侧召唤**浮游炮**补射一支额外箭（颜色按性格，粒子近似）。
- **病娇弓大招黑洞**：第 51 期按用户要求**回退成「施法瞬间按固定距离生成」**（命中触发试了几版不稳）；
  牵引半径保持 14 格。

## 4.5.2 词条面板上色
- 词条列表与「选择进化」按钮按稀有度上色：普通白 / 稀有青 / 史诗紫 / 传说金。

## 4.5.3 爆炸箭
- 落点伤害 = `baseDamage × 成长/暴击/神射倍率 × 爆炸比例`（继承加成），
  走 `applySecondaryDamage`，**不触发任何词条副作用**（剥夺 AI 等）；方块/实体命中都会炸。

## 4.6 大招（第 40–43 期定稿）
| 人格 | 近战 | 远程 |
| --- | --- | --- |
| 阳光 | **1 根跟随玩家的巨型光柱 + 脚底魔法阵**（更透明，避免挡视野） | 日轮箭雨：前方落 8 道光柱（固定坐标），脚下 1 道 |
| 高冷 | **跟随型霜狱领域**：抹除范围内非玩家/非宠物 AI，玩家吃高阶缓慢+失明+黑暗，**不造成伤害** | 浮游炮点射（保持原样） |
| 傲娇 | 紫色撕裂 + 地形破坏（只挖面朝方向） | 贯穿光束（射程 80+4×阶段，约 108 格，沿准星方向） |
| 病娇 | 刀锋（V4 贴图 + 瞬时屏幕扭曲） | 黑洞（**施法瞬间按固定距离**生成；牵引半径 14 格） |

---

## 5. 踩过的坑（省时间）

1. **MOD 总线只能有一个 `RegisterShadersEvent` 订阅者**：再加一个就不触发；新着色器统一在 `WarpPost.Shaders` 里注册。
2. **`startTick` 是客户端 tick 计数**，后处理里用 `level.getGameTime()` 会差几万 tick。
3. **客户端 `anchored` 语义是反的**：`true` = 钉在施法点，`false` = 跟玩家；阳光近战靠 `sunnyMeleeDomain()` 走跟随分支。
4. **`Slime#remove` 会 `setNoAi(noAiAtDeath)`**：锁 AI 的生物死亡前必须复位，并对新分裂子体做短时清扫。
5. **投掷三叉戟拿到的是 NBT 副本**：判断“是不是同一把武器”必须按 `weaponId`（`LifeHelper.sameWeapon`）。
6. **附魔书读不出 `getItemEnchantmentLevel`**：书的附魔在 `StoredEnchantments`。
7. **GameTest 的 FakePlayer 是共享的**：涉及玩家标记/能力（`instabuild`、地形开关）的用例要用独立 GameProfile。
8. **原版铁砧的取货规则是 `mayPickup = (instabuild || level >= cost) && cost > 0`**：
   把创造模式的 `cost` 设成 0 会导致「看得到成品但**永远取不出来**」（用户实测）。
   现在创造模式给 `cost = 1`；`onTake` 对 `instabuild` 免扣经验，所以等于不消耗经验。
9. **「生命」附魔的 3 级**不是本模组产生：那是「黑暗铁砧」模组突破上限的机制，我们不再插手
   （`getMaxLevel()` 仍是原版语义的 2）。

---

## 6. 测试

| 类型 | 命令 | 当前 |
| --- | --- | --- |
| 单元测试 | `gradlew.bat test` | **78** |
| GameTest | `gradlew.bat runGameTestServer` | **52** |
| 自动截图 | `gradlew.bat runClient -Pcapture -PcaptureWorld=capture` | 26 张/轮 |

GameTest 覆盖：注册与配方、战斗加成、忠诚迁移、铁砧矩阵、摄魂夺魄、末影龙部件、史莱姆分裂、
阳光/高冷近战新形态、地形开关、玩家面板等。

---

## 7. 未完成 / 建议下一步

- 旧存档迁移器（modId 从 `vessel_spirit` 改名后，旧存档的物品/成就不会自动继承）。
- 三叉戟投掷物的“未觉醒也回手”属于原版行为，若要完全统一需要拦截 `ThrownTrident` 的返回逻辑。
- 光影（Iris/Oculus）兼容性未实测；出问题可先关 `[fx] enableWarpPost`。
- 附魔台只对三叉戟显示忠诚（原版限制），剑/弓只能走铁砧。

---

## 8. 文档索引

- `README.md` —— 项目概览与快速开始
- `CHANGELOG.md` —— 只保留最近三轮的版本记录（更早的见 git / 备份）
- `docs/HANDOVER.md` —— 本文件：交接流程、目录、规则、踩坑
- `docs/CAPTURE.md` —— 自动截图流程
- `docs/TEST_ENV.md` —— 测试环境与命令
- `docs/COMMANDS.md` —— 游戏内调试命令
- `docs/CURSEFORGE_RELEASE.md` —— CurseForge 发布用的英文名称 / 摘要 / 更新日志
