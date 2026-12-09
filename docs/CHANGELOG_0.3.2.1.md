# 附魔：器灵 0.3.2.1 更新日志

> 0.3.2 的修复版。只含一个问题修复，无新增玩法。

---

## 中文

### 修复：死亡重生后语言被切成英文

中文玩家死亡重生后，器灵台词、面板、聊天提示会变成英文；有时同服其他玩家的语言也会串过来。

**原因**：死亡重生会创建一个新的玩家实体，它记录"客户端语言"的字段回到默认值 `en_us`；而客户端平时只在**连入服务器时**上报一次语言，所以重生后服务端一直以为这名玩家在用英文。另外聊天提示依赖一个"本 tick 当前玩家"的共享上下文，同一 tick 内不同玩家的提示可能互相串语言。

**修复**：

- 客户端现在会在**进入世界时**以及**语言发生改变后**主动把自己的语言报给服务端；
- 服务端把语言存进玩家数据里（与"发言频率"等设置同一处），**死亡、切换维度、退出重进都不会丢**；
- 聊天与动作栏提示改为**按收信人**各自解析语言，不再共用共享上下文。

**影响范围**：仅文本语言判定，不涉及玩法数值。

---

## English

### Fixed: language switched to English after dying

A Chinese player would see English dialogue, panels and chat hints after respawning, and occasionally messages picked up another player's language.

**Cause**: respawning builds a brand new player entity whose "client language" field falls back to the default `en_us`, while the client only reports its language once, when it connects. Every line after the respawn therefore resolved as English. Chat hints also relied on a shared per-tick "current player" context, so players' languages could bleed into each other within the same tick.

**Fix**:

- The client now reports its own language when joining a world and again whenever the language changes;
- The server stores it in the player's saved data (next to the dialogue-frequency setting), so it survives death, dimension changes and relogging;
- Chat and action-bar messages now resolve against the player they are addressed to, instead of a shared context.

**Scope**: text language selection only; no gameplay or balance changes.
