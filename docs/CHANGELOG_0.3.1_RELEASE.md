# 更新日志 · 0.3.1-beta → 0.3.1（正式版）

> 只写**最终状态**与 0.3.1-beta 的差异。中途改过又撤回的内容（例如"走过去捡起武器也发回手成就"）不计入。
> 适用版本：Minecraft 1.20.1 · Forge 47.3.0+

---

## 中文版（可直接贴 CurseForge / MC百科）

### 0.3.1 正式版

修了 8 个问题，另有一处手感回退到原版。

**弓箭**
- **非连射时完全恢复原版手感**：按住只蓄力、不发射，松手才把箭射出去。「疾弦」不再替玩家放箭，
  改成松手瞬间按满蓄力结算威力——拉得更快，但操作和原版一模一样。
- **连射现在会继承弓箭词条**：初速度（快速 / 神速）、无视重力、无视阻力都会作用到自动射出的箭上。
  之前服务端放完箭会把速度重置成固定值，词条的加速等于白加。

**高冷**
- **近战大招不再出现浮游炮**：霜狱领域是常驻领域，炮体 / 外发光 / 冰核都不该出现，现在只保留脚下霜环与落雪。
- **弓箭大招伤害大幅提高**：浮游炮的单体伤害不再被炮数分摊（4 门炮各打各的），
  并改为「每个目标每秒只吃一发」——炮多代表覆盖广，而不是把伤害切碎。

**词条**
- **「剑气」挥空也会触发**：朝正前方打出一根小剑气（约 4.5 格），颜色随性格，**不破坏地形**，8 tick 内置冷却。
  以前只有真的砍到实体才有剑气。
- **「命运偏爱」选完即消耗**：它只让**下一次**进化多一个选项、数值更好，选完就消失，不再永久白送第 4 个选项。

**成就与演出**
- **「复活吧我的爱人」（重铸成就）稳定触发**：从铁砧**取走成品的那一刻**就发。
  以前靠每秒扫一次背包，用一个灵魂精粹修出来的武器只剩 1 点耐久，常在扫到之前又碎掉，看起来像"必须修满耐久才给"。
- **高冷替死传送真正生效**：落点至少离原位 3 格，并优先选离最近敌对生物最远的位置。
  以前它会"传送"到玩家自己的脚下，看起来像没触发。

**其它**
- 图鉴（Patchouli）同步更新了「剑气」「命运偏爱」的说明。

**已知限制（未变）**
- 附魔台无法给出「忠诚」（原版限制），请走铁砧。
- 旧存档（modId 还是 `vessel_spirit` 时期）不会自动迁移。
- Iris / Oculus 光影兼容性未实测；特效异常可在配置里关闭 `[fx] enableWarpPost`。

---

## English version (paste into CurseForge)

### 0.3.1

Eight fixes, plus one deliberate return to vanilla bow behaviour.

**Bows**
- **Non-rapid fire now behaves exactly like vanilla**: hold to draw, no arrow is fired until you release.
  Quick Draw no longer shoots for you — instead the shot is treated as fully charged at release, so you draw
  faster while keeping the vanilla feel.
- **Rapid fire now inherits bow perks**: launch speed (Rapid / Swift), reduced gravity and reduced drag all
  apply to the automatically fired arrows. Previously the server re-aimed the arrow with a fixed speed,
  which silently discarded the perk bonuses.

**Cold persona**
- **Melee ultimate no longer shows the orbiting funnels.** The frost domain is an aura — funnel bodies,
  glows and cores are gone; only the ground frost ring and snowfall remain.
- **Ranged ultimate damage greatly increased.** Funnel damage is no longer divided by the number of funnels
  (each funnel now hits its own target), and a single target takes at most one hit per second —
  more funnels means wider coverage, not diluted damage.

**Perks**
- **Sword Wave now triggers on empty swings**: a single small blade wave in front of you (~4.5 blocks),
  coloured by your persona, **no terrain damage**, 8-tick internal cooldown. Previously it only fired when
  you actually hit an entity.
- **Fate's Favor is now consumed**: it grants one extra, better option for **the next** evolution only,
  then disappears. It no longer gives a permanent 4th option.

**Advancements & effects**
- **"Rise, my love" (restoration) now triggers reliably**: awarded the moment you **take the result out of
  the anvil**. It used to rely on a once-per-second inventory scan, and a weapon restored with a single
  soul essence (1 durability left) often shattered before being scanned — which looked like
  "you must fully repair it first".
- **Cold persona's guard-save teleport now actually moves you**: the destination is at least 3 blocks away
  and prefers the spot farthest from nearby hostiles. It used to "teleport" you to your own feet.

**Misc**
- In-game guide (Patchouli) updated for Sword Wave and Fate's Favor.

**Known limitations (unchanged)**
- Enchanting tables cannot offer Loyalty (vanilla restriction); use an anvil.
- Saves from the old `vessel_spirit` modId era do not migrate automatically.
- Iris / Oculus compatibility untested; disable `[fx] enableWarpPost` if effects look wrong.

---

## 一句话版 / One-liner

- 中文：0.3.1 修了 8 个问题——弓箭回到原版手感且连射继承词条、高冷两套大招的表现与伤害、剑气空挥可用、
  命运偏爱选完即消耗、重铸与挡刀传送两个成就/机制稳定触发。
- English: 0.3.1 fixes eight issues — vanilla-accurate bow behaviour with perk-aware rapid fire, corrected
  Cold ultimate visuals and damage, Sword Wave on empty swings, one-shot Fate's Favor, and reliable
  restoration advancement plus guard-save teleport.
