# 灵体转移台 · 设计与资源清单（第 55 期预研，未写代码）

> 目标：新增一个**独立方块**「灵体转移台」。左槽放旧器灵武器、右槽放新武器，点按钮把**全部附魔 + 全部器灵数据**搬到右武器上。
> 约束：**不改动现有可运行代码**（玩法逻辑、事件、NBT 键名一律不动），只做新增。

---

## 〇、需求基线（第 55 期最终版，2026-12-06 更新）

| 项 | 决定 |
| --- | --- |
| 悬浮书 | **不要**（不做 `BlockEntityRenderer` 的书） |
| 台面展示 | **左右两把武器以物品形式悬浮在台面上方**（渲染原版物品模型，随槽位内容实时变化） |
| 符文 | 台面刻纹在**使用时亮起**，并在 **2 秒内渐灭**（叠加层贴图 + 加色混合 + 动态 alpha） |
| 转移光效 | 独特的符文魔法光，**克制、贴近原版**（原版粒子 + 符文层提亮 + 光强短暂提升） |
| 音效 | 原版附魔台音效（`SoundEvents.ENCHANTMENT_TABLE_USE`） |
| 槽位 | **3 个**：左 = 源器灵武器，右 = 目标武器，中 = 媒介 |
| 媒介规则 | 放**灵魂精粹**：消耗 1 颗，完成一次转移；放**人性**：不消耗，同样完成转移 |
| 贴图交付 | 见 `docs/SPIRIT_TRANSFER_ASSET_SPEC.md`（5 张，已发画图 AI） |

## 一、现有代码盘点

### 1.1 已经在用的、可以直接复用的东西

| 位置 | 现状 | 我们怎么用 |
| --- | --- | --- |
| `registry/ModBlocks` | 已有 `DeferredRegister<Block> BLOCKS`，目前只注册了隐藏光源 `life_glow` | 同一个 register 里加一个新方块；**不改已有代码** |
| `registry/ModItems` | `DeferredRegister<Item> ITEMS` + 创造栏 `TAB`，文件头注明"可能被资源生成器重写" | **不碰**。方块物品（BlockItem）用新的 `ModBlockItems` 注册；进创造栏走 `BuildCreativeModeTabContentsEvent` 事件追加 |
| `util/LifeHelper` | `isLifeWeapon` / `isWeaponLike` / `weaponIdOrNull` / `awaken` / `setOwner` / `persona` / `kills` / `points` / `migrateLegacyLoyalty` | 迁移时的判定与写入全部复用，**不新写一套 NBT 逻辑** |
| `net/LifeNetwork` | 已有 `SimpleChannel`，id 0–20 占了大部分 | 本次**不需要新包**：按钮走原版 `AbstractContainerMenu.clickMenuButton` |
| `client/LifeClientTextures` | 已有 `TextureStitchEvent.Post` 注册贴图的先例 | 方块贴图用标准 `block/` 目录（自动加载），**无需**额外 stitch |
| `client/LifePanelScreen` | 自绘面板、`panel_frame.png` 九宫格边框 | 视觉风格参考；但转移台建议用标准容器界面（见 2.3） |

### 1.2 缺失的（本次要新增）

- ❌ 没有 `BlockEntity`、没有 `AbstractContainerMenu`、没有 `MenuType`、没有 `BlockItem`
- ❌ 没有方块模型/贴图（`blockstates/` 里只有 `life_glow.json`）
- ❌ 没有容器 GUI 背景图（`textures/gui/` 只有 `panel_frame.png`、`panel_slot.png`）

### 1.3 器灵数据到底存了哪些键（迁移白名单的来源）

```
life_kills  life_points  life_id  life_owner  life_owner_name
life_persona  life_awakened  life_perks  life_rerolls
life_evo_tokens  life_evo_epic_tokens  life_evo_milestones  life_evo_stage
life_guard_count  life_force  life_anvil_ack
life_flag_nether  life_flag_end  life_flag_wither  life_flag_dragon
life_blood_longinus  life_perk_off（面板里被关掉的词条）
```

> 实现时**不用白名单逐个抄**：遍历源武器的根 tag，搬所有 `life_` 开头的键（+ 上表里不在前缀内的少数键）。
> 这样以后新增词条/NBT 也不会漏。附魔单独处理（原版 `Enchantments` 列表）。

---

## 二、设计

### 2.1 方块与交互

| 项 | 设计 |
| --- | --- |
| 方块 id | `weapon_spirit:spirit_transfer_table` |
| 外形 | **复用原版附魔台的模型几何**（12 格高的方块本体）+ 我们自己的贴图；顶部可选悬浮书（见 2.4） |
| 硬度/抗性 | 类似附魔台：`strength(5.0F, 1200.0F)`、需要铁镐、`requiresCorrectToolForDrops()` |
| 亮度 | 7（自带微光，符合"灵体"主题） |
| 右键 | 打开 GUI（`BlockEntity` 持有 2 格容器） |
| 掉落 | 破坏时掉出方块本身 + 槽内物品（`BaseContainerBlockEntity` 默认行为） |

### 2.2 数据迁移规则（核心）

**成功条件（全部满足才执行）**

1. 左槽物品 `LifeHelper.isLifeWeapon(...)` 为真（真器灵武器，不是残片/精粹）；
2. 右槽物品 `LifeHelper.isWeaponLike(...)` 为真（剑/弓/弩/三叉戟，**不要求**已带生命附魔）；
3. 右槽**不等于**左槽（同 `life_id` 视为同一把）；
4. 右武器**尚未觉醒**（`!isAwakened`），避免把两把已养成的武器合并造成数据互相覆盖；
5. 槽 C 有**灵魂精粹或人性**（精粹消耗 1 颗，人性不消耗）。

**执行内容**

| 数据 | 处理 |
| --- | --- |
| 源武器所有 `life_*` 键 | **整体搬到右武器**（含 `life_id` → 回手 / 成就 / 残片还原 / 主人判定继续有效） |
| 源武器附魔（原版 `Enchantments`） | 与右武器附魔**取并集、同名取高等级** |
| 右武器原本的附魔 | 保留（并集策略下不会丢） |
| 右武器耐久 | 保留右武器自己的（新武器就是新的） |
| 右武器自定义名 | 保留右武器自己的（不把旧名字带过去） |
| 左武器 | 附魔清空 + 所有 `life_*` 键移除 → 变成一把**普通空武器**（不销毁，避免误操作丢东西；是否销毁见"待决定"） |

**失败时**：只给动作栏提示，**不改动任何物品**（先校验、后执行）。

**提示文案（中英都要）**
- 成功：`灵体已迁入新的躯壳。`
- 左槽不是器灵：`左边要放一把带「生命」的器灵武器。`
- 右槽不合法：`右边要放剑、弓、弩或三叉戟。`
- 右边已觉醒：`右边那把已经有器灵了，不能合并。`

### 2.3 GUI 与技术选型

| 方案 | 说明 | 取舍 |
| --- | --- | --- |
| **A. 标准容器菜单**（推荐） | `AbstractContainerMenu` + `AbstractContainerScreen`，2 个 `Slot`，按钮用 `clickMenuButton(0)` | 拖拽/Shift 点击/创造模式/serverside 同步全部免费，无需新网络包 |
| B. 自绘面板（沿用 `LifePanelScreen` 风格） | 需要新增数据包同步槽位内容 | 代码更多、坑更多，本次不选 |

**采用 A**，外观沿用本模组的深蓝紫 + 金色描边（与 `panel_frame.png` 同色系）。

**界面布局（176×166，与原版容器同尺寸）**

| 元素 | 槽位坐标（GUI 内像素，物品左上角） | 说明 |
| --- | --- | --- |
| 槽 A（源） | (35, 16) | 只接受 `isLifeWeapon` 的武器 |
| 槽 B（目标） | (125, 16) | 只接受 `isWeaponLike` 且未觉醒 |
| 槽 C（媒介） | (80, 38) | 接受灵魂精粹 或 人性 |
| 按钮 | (58, 60) 60×20 | `clickMenuButton(0)` |
| 玩家背包 | (8, 84) 3×9 · (8, 142) 快捷栏 | 原版布局 |

**媒介消耗规则**

| 槽 C 内容 | 结果 |
| --- | --- |
| 灵魂精粹 ×1（或更多） | 转移成功，**消耗 1 颗** |
| 人性 | 转移成功，**不消耗**（与铁砧一致） |
| 空 / 其他物品 | 拒绝，提示"需要 1 颗灵魂精粹或人性" |

### 2.4 台面表现：悬浮武器 + 符文亮起 + 转移光效（取代原"悬浮书"）

**悬浮武器**：`SpiritTransferRenderer`（`BlockEntityRenderer`）把槽 A / 槽 B 的 `ItemStack`
用原版 `ItemRenderer` 画成两个旋转的小物件，浮在台面上方约 0.9 格处，槽空则消失。
不需要任何新贴图（物品贴图就是武器自己的）。

**符文亮起**：在 `SpiritTransferTableEntity` 上存 `glowStartTick`（客户端由 BlockEntity 同步）。
渲染时在顶面贴一张 `spirit_transfer_table_runes` 叠加层（加色混合），
`alpha = clamp(1 - (now - glowStartTick) / 40 tick, 0, 1)` → 正好 **2 秒渐灭**；
同时把方块光强在 2 秒内从 12 降到常亮 7（`getLightValue` 读 BlockEntity 状态）。

**转移光效**（触发时一次性播放，全部用原版粒子）：
1. 台面中心喷一圈 `ParticleTypes.ENCHANT`（原版附魔字形，克制）；
2. 12 个 `ParticleTypes.END_ROD` 从槽 A 位置弧线飞向槽 B（"灵体搬家"的可读性）；
3. 少量金色 `dust`（`DustParticleOptions`，色 `#E8C06A`）落在台面四个符文点；
4. 音效 `SoundEvents.ENCHANTMENT_TABLE_USE`（原版附魔台），音量 0.8、音高 1.0。

### 2.5 悬浮书

**不做**（用户明确不要悬浮书）。省掉 `BookModel` 与 `spirit_book.png`。

---

## 三、需要的贴图 / 模型清单

> 尺寸单位像素；`16×16` 是标准方块贴图；所有路径相对于 `src/main/resources/`。

### 3.1 方块贴图（必需，3 张 16×16）

| # | 文件 | 尺寸 | 用途 |
| --- | --- | --- | --- |
| 1 | `assets/weapon_spirit/textures/block/spirit_transfer_table_top.png` | 16×16 | 顶面：灵纹阵 + 中央凹槽（放"灵魂"的位置） |
| 2 | `assets/weapon_spirit/textures/block/spirit_transfer_table_side.png` | 16×16 | 侧面：柱身纹理（可平铺，上下各留 4px 给台面/底座） |
| 3 | `assets/weapon_spirit/textures/block/spirit_transfer_table_bottom.png` | 16×16 | 底面：简单石质 |

> 参考原版附魔台的三张：`enchanting_table_top/side/bottom`（各 199/273/263 字节，颜色是黑曜石紫黑 + 红纹）。
> 我们的方案：**深紫黑石 + 青金色灵纹**，与器灵 UI 的紫金一致，和附魔台明显区分但同属"仪式感"品类。

### 3.2 GUI 贴图（必需，1 张）

| # | 文件 | 尺寸 | 用途 |
| --- | --- | --- | --- |
| 4 | `assets/weapon_spirit/textures/gui/spirit_transfer.png` | **176×166**（原版容器标准尺寸） | 容器背景：标题栏 + 左槽(1个 18×18 槽位底) + 右槽(1个) + 按钮区 + 底部玩家背包区（与原版同布局，玩家不用重新学） |

> 槽位底可以复刻原版 `container/enchanting_table.png` 的槽位贴图位置；我们要画的是**木/石质面板 + 灵纹**。
> 按钮本身建议用原版按钮控件（不额外画贴图），只在面板上留出 60×20 的区域。

### 3.3 方块模型 / 状态（必需，2 个 JSON，我可以直接写）

| # | 文件 | 说明 |
| --- | --- | --- |
| 5 | `assets/weapon_spirit/models/block/spirit_transfer_table.json` | **照抄原版附魔台的 elements**（一个 0,0,0 → 16,12,16 的立方体，四面 UV 从 y=4 开始），只把 `#top/#side/#bottom/#particle` 指到我们 3.1 的三张图 |
| 6 | `assets/weapon_spirit/blockstates/spirit_transfer_table.json` | `{"variants": {"": {"model": "weapon_spirit:block/spirit_transfer_table"}}}` |

### 3.4 物品模型（必需，1 个 JSON）

| # | 文件 | 说明 |
| --- | --- | --- |
| 7 | `assets/weapon_spirit/models/item/spirit_transfer_table.json` | `{"parent": "weapon_spirit:block/spirit_transfer_table"}`（方块物品走方块模型即可） |

### 3.5 符文发光层（必需，1 个文件）

| # | 文件 | 尺寸 | 用途 |
| --- | --- | --- | --- |
| 8 | `assets/weapon_spirit/textures/block/spirit_transfer_table_runes.png` | 16×16，**透明底** | 符文发光叠加层：使用时亮起、2 秒渐灭（代码调制 alpha） |
| 9 | （代码）`client/SpiritTransferRenderer` | — | 渲染左右两把悬浮武器 + 符文叠加层；不含书 |

### 3.6 文案（必需，2 个 JSON 各加几行）

| # | 文件 | 键 |
| --- | --- | --- |
| 10 | `assets/weapon_spirit/lang/zh_cn.json` | `block.weapon_spirit.spirit_transfer_table`、`container.weapon_spirit.spirit_transfer`、`gui.weapon_spirit.transfer.button`、4 条结果提示 |
| 11 | `assets/weapon_spirit/lang/en_us.json` | 同上英文 |

### 3.7 图鉴（可选，后续）

`assets/weapon_spirit/patchouli_books/weapon_guide/en_us/entries/items/spirit_transfer_table.json` + 分类图标（可复用现有物品贴图）。

### 贴图我自己能生成的部分

我可以用程序化像素图生成 3 张方块贴图 + GUI 背景（`mcstudio_asset_gen` 的 `block` 图案 + 手写 JSON 调色），**不用你画**；不满意再换。
所以**你只需要告诉我配色偏向**（默认：深紫黑石 + 青金灵纹）即可，其它我可以全部产出。

---

## 四、文件清单（新增 / 不改）

### 新增 Java（7 个）

| 文件 | 作用 |
| --- | --- |
| `block/SpiritTransferTableBlock.java` | 方块本体（右键开界面、`EntityBlock` 接口） |
| `block/SpiritTransferTableEntity.java` | 2 格容器（`BaseContainerBlockEntity`） |
| `block/SpiritTransferMenu.java` | `AbstractContainerMenu`，2 个 Slot + `clickMenuButton` |
| `registry/ModBlockItems.java` | 注册 `BlockItem`（不碰 `ModItems`） |
| `registry/ModMenus.java` | `DeferredRegister<MenuType<?>>` |
| `client/SpiritTransferScreen.java` | 容器界面（含按钮） |
| `event/SpiritTransferCreativeTab.java` | 用 `BuildCreativeModeTabContentsEvent` 把方块加进本模组创造栏 |

### 只加一行注册（最小改动）

- `LifeEnchant.java` 的主构造里：`ModBlockItems.register(modBus); ModMenus.register(modBus);`
  （这两行是新增，不修改任何已有语句）

### 完全不碰

`LifeEvents` / `UltimateDomain` / `UltimateField` / `PerkEffects` / `EvolutionManager` / `LoyaltyHandler` / `GuardEffects` / `LifeHelper`（只**调用**它的 public 方法）/ `LifeNetwork` / 任何既有 NBT 键名与资源。

---

## 五、分阶段实施（每步都能构建 + 跑测试）

| 阶段 | 内容 | 验收 |
| --- | --- | --- |
| 1 | 方块 + BlockItem + 模型/贴图/语言，右键暂时给一条提示 | 能放下、能敲掉、创造栏可见、`build` 绿 |
| 2 | BlockEntity + Menu + Screen + 按钮（只校验不迁移） | 打开界面、放物品、按钮给出校验提示 |
| 3 | 迁移逻辑（纯函数，放 `SpiritTransferLogic`） | 单测覆盖 6 条规则；GameTest 端到端 |
| 4 | 悬浮书（可选）+ 图鉴条目 + 配方 | 真机验收 |

### 测试计划

**单测（纯函数，7 条）**：`canTransfer(left, right)` 的 4 种拒绝 + 成功；`transferNbt` 后源武器 `life_*` 全空、目标武器键齐全且 `life_id` 不变；附魔并集取高等级。

**GameTest（3 条）**：
1. 放两把武器 → 触发按钮 → 右武器拿到 `life_kills/persona/perks`，左武器被清空；
2. 右槽已觉醒 → 拒绝且两把武器都没变；
3. 左槽放残片 → 拒绝。

> GameTest 直接调 `SpiritTransferLogic.transfer(...)`，不依赖 GUI → 与现有 58 个用例同样的稳定性。

---

## 六、已定 / 仍待定

**已定**（第 55 期）：
- 左武器 → 变回普通空武器（不销毁）；
- 附魔 → 并集取高等级；
- 媒介 → 1 颗灵魂精粹（消耗）或人性（不消耗）；
- 台面 → 悬浮左右武器 + 符文亮起 2 秒渐灭 + 原版附魔台音效。

**仍待你决定**：
- 获取方式：合成配方（建议 附魔台 + 2 灵魂精粹 + 4 黑曜石）／只用指令／放进战利品？

---

## 七、风险

| 风险 | 说明 | 缓解 |
| --- | --- | --- |
| 迁移后 `life_id` 冲突 | 若右武器曾被别的路径写过 `life_id` | 校验 `!isAwakened` + 拒绝已带 `life_id` 的目标 |
| 别的模组的附魔 | 并集策略会一并搬运（这是"全部附魔"的字面要求） | 可加配置开关"只搬本模组 + 原版附魔" |
| 物品栏同步 | 标准容器菜单由原版同步 | 无需额外处理 |
| 存档迁移 | 新增方块/菜单 id，旧存档无影响 | — |
