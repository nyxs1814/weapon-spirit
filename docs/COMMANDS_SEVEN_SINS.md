# 七大罪 · 测试指令

需要 **管理员权限（权限等级 2）**。所有 `/spirit` 指令都作用于**主手**那把已觉醒的器灵武器。

## 一、准备一把测试武器

```mcfunction
/give @s minecraft:diamond_sword
/enchant @s weapon_spirit:life 2
/spirit awaken yandere
/spirit kills 5000
```

- `/enchant` 那行也可以用 `/spirit book 2` 拿一本「器灵 II」附魔书去铁砧打上去
- `/spirit awaken <性格>`：`taunt`（傲娇）/ `sunny`（阳光）/ `cold`（高冷）/ `yandere`（病娇）
  —— 七大罪只在 **taunt / yandere** 上刷得出来，其他性格就算 `/spirit perk add` 加上了也不会自然刷出
- `/spirit kills 5000`：千杀门槛（自然刷取需要 ≥1000）

## 二、七大罪词条 id

| 罪 | 词条 id | 指令 |
| --- | --- | --- |
| 嫉妒 | `sin_envy` | `/spirit perk add @s sin_envy 1` |
| 暴食 | `sin_gluttony` | `/spirit perk add @s sin_gluttony 1` |
| 贪婪 | `sin_greed` | `/spirit perk add @s sin_greed 1` |
| 色欲 | `sin_lust` | `/spirit perk add @s sin_lust 1` |
| 暴怒 | `sin_wrath` | `/spirit perk add @s sin_wrath 1` |
| 怠惰 | `sin_sloth` | `/spirit perk add @s sin_sloth 1` |
| 傲慢 | `sin_pride` | `/spirit perk add @s sin_pride 1` |

数值填 `1` 即可（七大罪的取值区间固定为 1.0，写 1 就是满档）。

## 三、词条管理

```mcfunction
/spirit perk add @s sin_greed 1      # 追加一条（重复执行会叠加，属于作弊路径）
/spirit perk set @s sin_greed 1      # 覆盖成一条
/spirit perk remove @s sin_greed     # 删掉这一条
/spirit perk clear @s                # 清空全部词条
/spirit info                         # 查看等级 / 觉醒 / 性格 / 杀敌 / 耐久 / 进度
```

## 四、逐条效果怎么验

| 罪 | 验证方法 |
| --- | --- |
| **嫉妒** | 打一只生命上限比你高的怪（如铁傀儡 / 凋灵）→ 伤害明显变高；打鸡 / 僵尸这类低血怪 → 伤害被削 |
| **暴食** | 背包里拿食物 → 打开物品栏 → 鼠标拿食物**右键点武器**；连按几次看 `/spirit info` 与攻击力面板。想测饥饿：把 `sin_gluttony_last_fed` 之后等满一天（或改武器 NBT 的时间戳） |
| **贪婪** | 先 `/spirit perk add @s haste 0.2`（低数值=普通档）→ 面板里应该显示失效；再加一条高数值词条 → 数值翻倍 |
| **色欲** | 把武器放进背包（不拿在手上）等 10 秒 → `/spirit info` 的杀敌数 -1；拿在手上成长翻倍 |
| **暴怒** | 站着不动平砍（原版跳劈才会暴击）→ 仍按暴击结算；`/spirit frenzy start` 后每秒掉 2% 血 |
| **怠惰** | 主手拿着别放下：30 秒、60 秒各一次提示 + 血红色粒子；期间 `/spirit perk add @s haste 0.5` 攻速不涨 |
| **傲慢** | `/effect give @s speed` 立刻被清；跑到虚空/`/damage 1 minecraft:out_of_world` 这类无来源伤害免疫 |

## 五、重置（reroll）修正的验证

```mcfunction
/spiritevo info      # 看当前待选与剩余重掷次数
/spiritevo reroll    # 每点一次，次数 -1（以前会 +2）
/spiritevo reopen    # 重新贴出当前选项
/spiritevo pick 1    # 选第 1 项
```

> 重掷次数只在「开启一次新选择」时 +3（上限 9），重掷本身只扣不加。
