# 附魔：器灵 · 指令列表

> 命令根：`/spirit`（需要 **权限等级 2**，即 OP）与 `/spiritevo`（**普通玩家可用**，生存也能点）。
> 所有涉及「主手」的指令都要拿着已附魔的武器。

---

## 一、`/spirit`（仅 OP 2）

### 查询

| 指令 | 作用 |
| --- | --- |
| `/spirit info` | 打印主手武器全状态：等级 / 是否觉醒 / 性格 / 杀敌数 / 有效进度 / 当前加成% / 主人 / 强用次数 / 挡刀次数 / 是否狂热 / 溢出额外生命 |

### 调参（改主手武器的进度）

| 指令 | 参数 | 作用 |
| --- | --- | --- |
| `/spirit kills <value>` | 整数 ≥0 | 直接设置杀敌数（会同步推进阶段与机会） |
| `/spirit points <value>` | 小数 ≥0 | 设置「有效成长进度」（曲线按它算） |
| `/spirit persona <name>` | `taunt` / `sunny` / `cold` / `yandere` | 改性格（不改则保持） |
| `/spirit owner clear` | — | 清除主人绑定（谁拿都能用） |
| `/spirit awaken [name]` | 可选同上四性格 | 手动觉醒；不给名字则随机 |
| `/spirit repair` | — | 主手武器耐久回满 |
| `/spirit shatter` | — | 把主手武器变成「破碎的残片」（保留全部 NBT） |

### 发放物品

| 指令 | 参数 | 作用 |
| --- | --- | --- |
| `/spirit book [level]` | 1–2，默认 1 | 发一本「器灵」附魔书 |
| `/spirit loyalty` | — | 发一本「忠诚 I」附魔书 |
| `/spirit essence` | — | 发一个灵魂精粹（也可食用） |

### 调试 / 演出

| 指令 | 作用 |
| --- | --- |
| `/spirit frenzy start` | 强制进入狂热 |
| `/spirit frenzy stop` | 强制退出狂热 |
| `/spirit line <cat>` | 无视概率与冷却，直接说一句该类台词（`cat` 支持 Tab 补全，如 `ULTIMATE_CAST`、`SAVE`、`RETURN_STOLEN`） |
| `/spirit loottest` | 跑一次战利品附魔函数，打印产出书名 / 附魔数 / NBT |
| `/spirit tabletest` | 连跑 200 次附魔台 30 级候选，证明「器灵」不会出现在附魔台 |

### 词条编辑（作用于目标玩家主手武器）

| 指令 | 参数 | 作用 |
| --- | --- | --- |
| `/spirit perk add <targets> <perk> <value>` | 玩家选择器 · 词条 id（Tab 补全） · 小数 | 追加一层词条并指定数值 |
| `/spirit perk set <targets> <perk> <value>` | 同上 | 清掉该词条后重设为一层（数值自动夹在区间内） |
| `/spirit perk remove <targets> <perk>` | 同上 | 删除该词条全部层数 |
| `/spirit perk clear <targets>` | 玩家选择器 | 清空该武器全部词条 |

> 示例：`/spirit perk add @s longinus 0.2`、`/spirit perk set @a void_edge 0.3`、`/spirit perk clear @s`

---

## 二、`/spiritevo`（普通玩家可用）

| 指令 | 参数 | 作用 |
| --- | --- | --- |
| `/spiritevo` | — | 同 `info`：打印当前攒着的进化机会与选项 |
| `/spiritevo info` | — | 同上 |
| `/spiritevo pick <index>` | 1–5 | 选中第 N 个选项（与聊天框按钮同效） |
| `/spiritevo reroll` | — | 重掷当前选项（消耗重掷次数） |
| `/spiritevo reopen` | — | 聊天被刷屏后重新贴出选项；没有待选则尝试开一次 |

---

## 三、备注

- **不提供**「给武器上附魔」的一键指令——请用 `/spirit book` 拿书后自己上铁砧（这样不会绕过铁砧的经验消耗）。
- 所有数值类指令都做了下限/区间限制，`perk add` 允许负值（用于测试时扣减）。
- `repair` / `shatter` / `perk *` 都会**改主手物品 NBT**，会触发一次客户端刷新，属正常现象。
- 词条 id 与游戏内显示名对照见 `docs/TEXTURE_SPEC*` 之外的游戏内图鉴「词条总览」页，或 Tab 补全直接看。
