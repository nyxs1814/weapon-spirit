# 自带截图管线（不需要任何外部插件）

结论先说：**不用装插件，也不用你去找探针**。我在模组里加了一个开发者截图器 + 自动布景，
跑一条命令就能拿到真实画面。

---

## 怎么用

```powershell
cd <你的工程目录>
$env:JAVA_TOOL_OPTIONS='-Duser.language=en -Duser.country=US'
.\gradlew.bat runClient -Pcapture -PcaptureWorld=capture
```

- `-Pcapture` → 给客户端 JVM 加 `-Dvessel.capture=true`，开启布景 + 截图；
- `-PcaptureWorld=capture` → 用 quickPlay 直接进 `run/saves/capture` 这个世界；
- 截图输出到 `run/captures/screenshots/`（文件名如 `cap-320`，内容是 PNG）。

**不启动世界也能拍**（拍主菜单）：去掉 `-PcaptureWorld=capture`。

---

## 它做了什么

| 组件 | 位置 | 作用 |
| --- | --- | --- |
| `DevCapture` | `client` | 在固定客户端 tick（80/120/…/520）把当前帧存成 PNG；≤120 的帧保留界面，其余帧先 `setScreen(null)` 再拍 |
| `DevScenario` | 服务端 | 进世界后自动：发一把 2 级「器灵」钻石剑 → 灌 10 000 杀 → 塞三条词条 → 依次切四种性格 → 开面板 → 放大招 |

两者都只在 `-Dvessel.capture=true` 时生效，**正常游玩/发布不受影响**（启动参数不存在就什么都不做）。

---

## 已经验证到的

- 词条面板：击杀/阶段/等级/成长点数/待选机会全部正确，词条行（Void Edge 25%、Sword Wave 40%、Lance of Longinus 15%）带材质底衬与开关按钮，底部「发言频率 ×1.0」滑条 + 屏幕特效 + 血枪粒子 + 关闭 四个控件都在；
- 大招确实释放（日志 `dev: ultimate step N -> true`）；
- 聊天台词正常（`「Diamond Sword」…黎明号角之光出现——大家跟着我一起上！`）。

## 这一轮暴露出来的真问题

1. **领域/大招特效过强**：第 200–440 tick 的画面几乎被白粉色光晕和心形铺满，视野被糊死；
2. **巨型爱心**：傲娇系里出现了远超屏幕尺寸的爱心贴图（尺寸/半径关系算错）；
3. 面板外框偏细、底色偏暗，词条行文字贴左边缘。

这些正是「只有看得见才能发现」的问题，接下来按帧对比逐个调。

---

## 与工坊探针的关系

工坊的 `mcstudio_game`（截图/点击/宏）依赖一个叫 `mcdev_probe` 的独立模组 jar，本机没有、安装包里也没有，
所以那条路走不通。本管线是**模组自带的替代方案**：只能截图 + 自动布景，不能注入键盘鼠标，
但对我们「看特效/看排版」的需求已经够用。
