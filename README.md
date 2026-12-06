# 附魔：器灵（Weapon Spirit）

![build](https://github.com/nyxs1814/weapon-spirit/actions/workflows/build.yml/badge.svg)
![license](https://img.shields.io/badge/license-MIT-blue)

Minecraft **1.20.1 · Forge 47.3.0** 附魔模组：一把会成长、会说话、会吃醋、会替你去死、还会发狂的武器附魔。

> 状态：**0.3.1.1**（0.3.1 的重编版，玩法无变化） · 许可 **MIT** · 源码与问题反馈见仓库 Issues
> 发版流程见 [docs/RELEASE_STEPS.md](docs/RELEASE_STEPS.md)：**CI 绿了才上传**，jar 由 CI 构建并挂到 Release。
> 不是 Mojang / Microsoft 官方作品。

成品：`build/libs/weapon_spirit-0.3.1.1-forge-1.20.1.jar`

## 设计选择（已确认）

| 编号 | 你的选择 | 落地位置 |
| --- | --- | --- |
| M1 | Forge 1.20.1 | `build.gradle` |
| M2 | 对数分段线性曲线：100/1k/1w/10w/100w 杀 → 50/100/200/500/1000% | `util/LifeGrowth.java` |
| M3 | 病娇拦截 + 警告，连续 3 次强用把另一把器灵武器丢到地上 | `event/LifeEvents#isBlocked` |
| M4 | 附魔台永远刷不出；图书管理员低概率出售、末地城 / 猪灵堡垒宝箱中概率刷出 | `event/LifeWorldEvents` |
| M5 | 友好生物按 30% 效率计入进阶 + 专属台词 | `event/LifeEvents#handleKill` |

## 台词与阶段（第 39 期）

- 台词：**4 人格 × 低好感 / 高好感两层 × 45 场景**，千杀前说低好感、千杀后自动换高好感。
- 阶段门槛：`0 / 100 / 1k / 1w / 2w / 3w / 4w / 5w`；附魔 2 级额外 +1 阶。
- 阶段名定稿见 `docs/STAGE_NAMES.txt`（阳光「依存」、傲娇「勉强承认你！」、高冷「真爱」、
  病娇「至死不渝 / 只看我就好了 / 我爱你×3… /（翻找数据栈中）… / 已超出int类型上限？？」）。

## 忠诚与铁砧（第 41–43 期）

- **回手统一**：生命 + 原版忠诚 + **百杀觉醒**，剑 / 弓 / 弩 / 三叉戟一致。
- **忠诚附魔书**可以直接打在剑 / 弓 / 弩 / 三叉戟上（不必先有生命），可合并到 III。
- **铁砧**：残片左 + 精粹右（1 个=1 耐久）→ 还原；残片左 + 人性右 → 满耐久且人性不消耗；
  受损武器 + 精粹 / 人性 → 修复；创造模式花费 1（原版要求 cost>0 才能取货，创造模式不扣经验）。
- 三叉戟**不会**刷到「横扫」词条（它没有横扫机制）。

## 大招（第 40–43 期定稿）

- **阳光**：近战 = 脚下一根**跟随玩家的巨型光柱 + 魔法阵**（更透明，避免挡视野）；
  远程 = 日轮箭雨（前方落 8 道光柱，坐标固定）。阳光**不造成伤害**，柱内敌人被压制、友军回血。
- **高冷**：近战 = **跟随型霜狱领域**（抹除范围内非玩家/非宠物 AI，玩家吃高阶缓慢+失明+黑暗，无伤害）；
  远程 = 浮游炮点射。
- **傲娇**：近战紫色撕裂 + 只挖面朝方向的地形；远程贯穿光束。
- **病娇**：近战刀锋（V4 贴图 + 瞬时屏幕扭曲）；远程黑洞（引力透镜后处理）。

## 验证

```powershell
cmd /c "gradlew.bat build --console=plain"            # 单元测试 78
cmd /c "gradlew.bat runGameTestServer --console=plain" # GameTest 48
cmd /c "gradlew.bat runClient -Pcapture -PcaptureWorld=capture --console=plain"  # 自动截图
```

更多细节（目录、踩坑、规则表）见 `docs/HANDOVER.md`；逐期改动见 `CHANGELOG.md`。

## 自己构建

需要 **JDK 17**（Gradle 8.1.1 不接受更高版本）。把它设成 `JAVA_HOME`，或在 `~/.gradle/gradle.properties` 里写：

```properties
org.gradle.java.installations.paths=<你的 JDK 17 目录>
org.gradle.java.installations.auto-download=false
```

```bash
./gradlew build            # 编译 + 单元测试（78 个）
./gradlew runGameTestServer # 世界内 GameTest（52 个），exitCode = 0 才算全过
./gradlew runClient        # 开发客户端
```

产物在 `build/libs/`。

## 许可证

**MIT**（见 `LICENSE`）。可以自由使用、修改、放进整合包，只要保留版权声明。
jar 里的 `mods.toml` 也声明了 `license="MIT"`，与仓库保持一致。

## AI 声明

本模组的大部分 Java 代码，是在作者主导的设计下由生成式 AI（大语言模型编码助手）协助编写的；
部分粒子贴图由图像模型按作者撰写的规格生成。全部台词、设计决策、集成、数值平衡与实机测试由作者完成，
所有素材在发布前均经人工检查。模组运行时**不生成**任何内容。

## 反馈与贡献

- **报 bug**：用仓库的 Bug report 模板，请带上模组版本、Forge 版本、复现步骤和 `logs/latest.log` 片段。
- **提交 PR**：请保证 `./gradlew build` 与 `./gradlew runGameTestServer` 都能通过（CI 会跑同样的两步）。
- 开发相关的目录结构、规则表与踩坑清单见 `docs/HANDOVER.md`。
