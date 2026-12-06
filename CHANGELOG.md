# Changelog · 附魔：器灵 Weapon Spirit

只保留最近三轮的版本记录（更早的历史在 git / 备份里；当前交付版本见 `build/libs`）。
版本号遵循 [语义化版本](https://semver.org/lang/zh-CN/)。

### 修复 · 第 53 期：连射继承词条 / 空挥剑气 / 命运偏爱一次性 / 回手成就改回

**A. 回手成就改回“只有自己飞回来才发”**
- 用户要求：自己走过去把武器捡起来属于正常拾取，**不算回手**。
- 做法：撤掉 `LoyaltyHandler.onPickup` 里的成就发放（台词保留），成就只在 `homeTowards`（飞回背包）时发；
  测试 `loyaltyAdvancementGrantedOnPickup` 改成反向断言 `loyaltyAdvancementNotGrantedOnPickup`。

**B. 连射模式不继承弓箭词条（初速度 / 无视重力 / 无视阻力）**
- 根因：连射是服务端替玩家放箭，放完调 `realignFreshArrows` 清零散布，而那里写死了 `3.0F`——
  正好把「快速 + 神速」的加速**覆盖掉**（每次都是满蓄力的原始速度）。
- 做法：新增 `LifeEvents.arrowLaunchSpeed(bow)`（3.0 × (1 + 快速 + 神速)，合计上限 1.4），
  `realignFreshArrows` 改用它；「无视重力 / 阻力」由 `PerkEffects.onArrowJoin` 按武器词条登记，已加断言防止回归。

**C. 剑气词条空挥不触发**
- 原版 `LeftClickEmpty` 只在客户端触发，服务端收不到，所以挥空什么都不会发生。
- 做法：新增 `SwingPacket`（id 14）——客户端左键点空且手上是器灵武器时发给服务端；
  服务端 `PerkEffects.airSwordWave()` 结算：前方 4.5 格、半宽 1.1 格的窄锥，伤害 = 攻击力 × 词条百分比，
  8 tick 内置冷却，**不破坏地形**；表现是一根沿中线拉出的粒子剑气，颜色随性格
  （阳光末地烛 / 傲娇暴击星 / 高冷雪花 / 病娇灵魂火）。

**D. 命运偏爱选完不消失**
- 根因：`EvolutionManager.pick` 只加新词条，从不消耗 `FATE`，于是每个选择都白送第 4 个选项。
- 做法：`Offer` 记录“这次是否吃了命运偏爱”，`pick` 成功后排掉**一层** `FATE`（新增 `PerkSet.removeOne`）；
  面板与图鉴文案改成“用后消失 / 选完即消耗”。

**验证**：构建 exit 0；单元测试 **78/78**；GameTest **58/58**（新增
`rapidFireArrowsKeepPerkSpeedAndFlightMods`、`airSwordWaveHitsFrontOnly`、`fatePerkConsumedAfterPick`，
回手成就用例改为反向断言）。版本号**未改**（仍 0.3.1.beta）。
画面级验收（空挥剑气的观感、箭矢手感）需真机。

### 修复 · 第 52 期：高冷两套大招 / 弓箭手感回原版 / 挡刀传送 / 两个成就

**A. 高冷近战大招还在放浮游炮**
- 根因在客户端：`coldGeometry` / `coldTextures` 用 `funnelCount > 0 ? funnelCount : funnelCount(stage)` 兜底，
  服务器明明发的是 0，又被算回来了。
- 修法：近战（`bow == false`）只画脚下霜环 + 落雪，炮体 / 外发光 / 冰核 / 冰棱全部跳过。

**B. 高冷弓大招伤害异常偏低**
- 根因：`funnelHitDamage = funnelDps / 门数`，4 门炮把单体输出切成 1/4，实机一发只有 1~2 点。
- 修法：每门炮按满 dps × 3.0（新增 `FUNNEL_VOLLEY_MULTIPLE`）结算，且**每个目标每秒只吃一发**
  （门多只代表覆盖面广）。

**C. 非连发时弓箭和原版一致（蓄力、松手才发射）**
- `automateBow` 非连发时直接 return，一 tick 都不干预；疾弦改在 `onArrowLoose` 里
  「蓄力到词条时间就按满蓄力结算」（`setCharge(20)`），拉得快、手感不变。删掉 `quickDrawFired`。

**D. 高冷挡刀传送不触发**
- 根因：`teleportSafe` 半径从 0 开搜，第一个合法候选就是玩家自己脚下，`teleportTo` 送到原地。
- 修法：抽出 `findSafeSpot()`，要求落点离原位 ≥ 3 格，并挑「离最近敌对生物最远」的那个。

**E. 重铸成就“必须修满耐久”才给**
- 根因：只靠每秒扫背包，且残片与武器共用同一个 weaponId；1 个精粹修出来只剩 1 点耐久，常在被扫到前又碎掉。
- 修法：成品打 `life_restored_pending` 标记，`AnvilRepairEvent`（取走成品那一刻）直接发成就并消费标记；
  轮询只作兜底且只认真武器。

**F. 回手成就偶尔不触发**
- 当时认为“走过去捡”没发成就，于是在 `onPickup` 补发 —— 第 53 期按用户要求又改回只在自己飞回时发。

**验证**：构建 exit 0；单元测试 78/78；GameTest 55/55。版本号未改（0.3.1.beta）。详见 `docs/FIX_LOG_2026-12-05.md`。

### 修复 · 第 51 期：黑洞回退固定距离 + 疾弦一次拉弓一箭

**A. 病娇弓黑洞：按用户要求回退**
- 命中触发试了两版（箭头标记 / 施法者窗口）都不稳，改成**施法瞬间、按固定距离**（视线 20 格 / 准星命中点）生成，
  与最早的表现一致；`burstCast()` 与 `cast()` 两条入口统一。
- **牵引半径保留 14 格**（第 49 期加强的那一倍不复原）。
- 顺带删掉 `onArrowJoin` / `onArrowLanded` 里已经用不到的黑洞窗口与标记代码，
  三个旧的“命中触发”用例合并成一个 `yandereBowCastSpawnsHoleImmediately`。

**B. 非连发拉弓「射一发然后抽搐」**
- 根因：疾弦分支每 tick 都可能满足条件 → 反复 `releaseUsing` + `stopUsingItem` + 通知客户端松手，
  客户端在「被 stop」和「按住仍想用」之间来回切换，就是抽搐；而且只能射出一发。
- 修法：新增 `quickDrawFired` 标记 —— 一次拉弓**只自动放一箭**，之后什么都不做，直到玩家松手
  （`isUsingItem() == false` 时复位）再按下一次；连发模式下每发都会把它复位，切换模式不会哑火。

**验证**：构建 exit 0；单元测试 **78/78**；GameTest **52/52**（黑洞用例改为「施法即开洞」）；
客户端冒烟 26 张截图正常。图鉴（爆发、自动战斗）与 `HANDOVER.md` 已同步。
版本 **0.3.0.beta → 0.3.1.beta**。

### 已知限制
- 特效基于原版渲染管线，个别光影 / 优化模组下可能异常（可在配置把特效强度调到 0）
- 大招会破坏地形（可配置关闭；关闭后技能穿墙）
- 「朗基努斯之枪」会修改目标最大生命上限，与部分 RPG 模组可能冲突
- 未做大规模多人环境压力测试
