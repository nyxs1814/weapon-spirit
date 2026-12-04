# CurseForge — Description (English + 中文)

> 两版正文，任选一版粘贴到 **Description（项目页正文）**；也可英文在前、中文在后一起贴。
> 摘要（Summary 一栏）见每版开头那句 one-liner。
> 版本：`0.3.1-beta`（preview）· Minecraft 1.20.1 · Forge 47.3.0 · Java 17

---

## ENGLISH

# Weapon Spirit

**Every sword and bow can awaken as a Weapon Spirit that talks to you, grows with every kill, returns when loyal, and eventually tears holes in reality with its own ultimate.**

## About

Weapon Spirit turns an ordinary enchantment into a relationship. Enchant a weapon with **Life**, awaken it with blood, and it gains a personality of its own — **Tsundere, Sunny, Cold or Yandere** — with two dialogue tiers that switch as your kill count grows. Feed it kills and it climbs named growth stages, rolls randomized perks, guards you from lethal blows, flies back to your hand, and at 10,000 kills unlocks a signature ultimate you cast with a key.

## Getting started

1. Find a **Life** enchanted book (librarian trades, End City or Bastion loot — never from an enchanting table) and apply it to a sword, bow, crossbow or trident.
2. Kill **100 mobs** with it while it is **level II**. It awakens: a personality is rolled, and it starts talking.
3. Keep killing. **10,000 kills** unlocks its ultimate (**R** by default).
4. Hold it and press **H** for the perk panel; **G** toggles auto-combat for melee and bows.

## Features

- **Living enchantment** — Life I/II on swords, bows, crossbows and tridents. Level II doubles every growth bonus.
- **Four personalities, two dialogue tiers** — low-affinity lines before 1,000 kills, high-affinity lines after. Milestones, boss one-liners, idle chatter, jealousy and ownership warnings included.
- **Named growth stages** — 0 / 100 / 1k / 10k / 20k / 30k / 40k / 50k kills, with separate stage names per personality; level II weapons gain one extra stage.
- **Randomized perks** — melee, bow and universal pools, four rarity tiers with colored panel entries, reroll tokens and an epic-pity system.
- **Ultimates at 10,000 kills** — melee and ranged variants genuinely differ:
  - **Sunny** — a single giant light pillar that follows you (melee); a rain of pillars on nearby enemies (bow). Pure support: no damage, but it suppresses enemies and heals allies.
  - **Cold** — a following frost domain that erases mob AI and blinds players (melee); orbiting cannons that fire on their own (bow).
  - **Tsundere** — a brutality cleave that shatters terrain ahead (melee); a long piercing beam (bow).
  - **Yandere** — a blade that cuts space itself, with real-time screen warping (melee); a black hole with a gravitational-lensing shader (bow).
- **Loyalty** — awakened weapons with vanilla Loyalty fly back to their owner, whether dropped, lost or stolen.
- **Protection** — the spirit can take one lethal hit for you (at the cost of its own durability).
- **Items** — **Soul Essence** (repairs fragments, empowers creatures), **Humanity** (a late-game reward that fully restores a weapon without being consumed) and **Shattered Fragments** (a broken weapon keeps all of its progress).
- **In-game guide** — a Patchouli handbook is included (optional dependency) covering every mechanic.

## Notes for this preview

This is a **beta preview** (0.3.1). Everything listed above is implemented and covered by 78 unit tests and 52 in-game GameTests, but numbers and visuals may still change based on feedback. Bug reports with a short description of what you did are very welcome.

## Requirements

| | |
| --- | --- |
| Minecraft | 1.20.1 |
| Loader | Forge 47.3.0+ |
| Java | 17 |
| Side | Client + Server (rendering is client-only, gameplay works on servers) |
| Optional | Patchouli (in-game guide) |

## AI disclosure

Most of the Java code in this mod was written with generative AI assistance (LLM coding assistants) under my direction and design. Several particle textures were generated with an image model from specifications I wrote. All dialogue, design decisions, integration, balancing and in-game testing were done by me; every asset was reviewed before shipping. The mod does **not** generate content at runtime.

## License

MIT — free to use, modify and include in modpacks, as long as the copyright notice is kept.

## Credits

- Design, dialogue and balancing: **Nyarlathotepous**
- Built with Forge for Minecraft 1.20.1

---

## 中文

# 附魔：器灵（Weapon Spirit）

**每一把剑和弓都可能觉醒成「器灵」：它会和你说话、随杀敌成长、忠诚时飞回你手中，万杀之后更会用自己的大招撕开现实。**

## 关于

「附魔：器灵」把一条附魔变成一段关系。给武器附上 **「生命」**，用鲜血把它唤醒，它就会拥有自己的性格 —— **傲娇、阳光、高冷、病娇** —— 并且随杀敌数增长，从**低好感**台词切换到**高好感**台词。它会沿着有名字的阶段成长、随机获得词条、替你挡下致命一击、在被丢下时飞回来；杀敌满一万后，还会解锁一个用按键释放的专属大招。

## 怎么开始

1. 找到 **「生命」附魔书**（图书管理员交易、末地城或猪灵堡垒战利品；附魔台永远刷不出），附到剑、弓、弩或三叉戟上。
2. 在**附魔 2 级**的状态下用它击杀 **100** 个生物。它觉醒：随机一种性格，开始说话。
3. 继续杀。**10000 杀** 解锁大招（默认 **R** 键）。
4. 手持武器按 **H** 打开词条面板；**G** 切换近战/弓箭共用的自动战斗。

## 特色

- **会成长的附魔** —— 剑、弓、弩、三叉戟均可；2 级时所有成长加成翻倍。
- **四种性格 · 两套台词** —— 千杀前是低好感语气，千杀后换成高好感语气；含里程碑、Boss 台词、闲置闲聊、吃醋与独占警告。
- **有名字的阶段** —— 0 / 100 / 1 千 / 1 万 / 2 万 / 3 万 / 4 万 / 5 万杀，每个性格一套阶段名；2 级武器额外多一阶。
- **随机词条** —— 近战 / 弓箭 / 通用三个池子，四档稀有度（面板按稀有度上色），可重掷，并有史诗保底。
- **万杀大招** —— 近战与远程形态完全不同：
  - **阳光**：脚下一根跟随你的巨型光柱（近战）；附近敌人脚下依次落柱（远程）。纯辅助，不造成伤害，但压制敌人、治疗友军。
  - **高冷**：跟随型霜狱领域，抹除怪物 AI 并让玩家失明（近战）；环绕浮游炮自动齐射（远程）。
  - **傲娇**：一刀劈开前方地形（近战）；一道超长贯穿光束（远程）。
  - **病娇**：切开空间的刀锋，带实时屏幕扭曲（近战）；带引力透镜后处理的里黑洞（远程）。
- **忠诚回流** —— 已觉醒 + 原版忠诚的武器，无论掉落、遗失还是被抢，都会飞回主人手里。
- **替死** —— 器灵可以替你挡下一次致命伤害（代价是自身耐久）。
- **相关物品** —— **灵魂精粹**（修复残片、强化生物）、**人性**（后期奖励，修满武器且不消耗）、**破碎的残片**（武器碎了也保留全部进度）。
- **图鉴** —— 内置 Patchouli 手册（可选前置），把每个机制都写清楚了。

## 关于这个预览版

这是 **0.3.1 Beta 预览**。上面列出的功能都已实现，并通过 **78 个单元测试 + 52 个世界内 GameTest**，但数值与表现仍可能根据反馈调整。欢迎带上"你当时做了什么"的描述来报 bug。

## 前置要求

| | |
| --- | --- |
| 游戏版本 | Minecraft 1.20.1 |
| 加载器 | Forge 47.3.0 及以上 |
| Java | 17 |
| 端 | 客户端 + 服务端（渲染仅客户端，玩法在服务器可用） |
| 可选 | Patchouli（图鉴） |

## AI 声明

本模组的大部分 Java 代码，是在作者主导的设计下由生成式 AI（大语言模型编码助手）协助编写的；部分粒子贴图由图像模型按作者撰写的规格生成。全部台词、设计决策、集成、数值平衡与实机测试由作者完成，所有素材在发布前均经人工检查。模组运行时**不生成**任何内容。

## 许可证

MIT —— 可自由使用、修改、放进整合包，只需保留版权声明。

## 致谢

- 设计、文案与数值：**Nyarlathotepous**
- 基于 Minecraft 1.20.1 的 Forge 构建
