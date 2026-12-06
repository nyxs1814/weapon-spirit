# 发版流程（照着做，别跳步）

> 铁律：**先让 CI 绿，再上传**。本地编出来的 jar 一律不上传 —— 发出去的包必须能在 CI 里复现。

---

## 0. 为什么会有这份文档

0.3.1 发版时踩过的三个坑，都写进流程里了：

1. **手改文件名**当正式版 → jar 内部版本还是 `beta`，玩家看到的和标的不一致；
2. **本地编完直接传** → 上一轮 CI 后来红了（一个测试假设写错），已发布的包其实没过测试；
3. CurseForge **同版本号只能有一个文件** → 必须先 Archive 再 Delete，才能传同名文件。

---

## 1. 改版本号

```properties
# gradle.properties
mod_version=0.3.2        # beta 阶段写 0.3.2.beta
```

顺手同步这三处（搜索 `0.3.1` 就能全部找到）：

- `README.md`：状态行 + `成品：build/libs/...`
- `docs/HANDOVER.md`：版本 + 产物路径
- `docs/CURSEFORGE_DESCRIPTION.md` / `docs/CURSEFORGE_RELEASE.md`：版本与测试数量

## 2. 写更新日志

- `CHANGELOG.md`：保留最近三轮（新的放最上面，旧的删掉）；
- `docs/CHANGELOG_<版本>_RELEASE.md`：中英双语，只写**最终状态**，改过又撤回的不写，旧版写过的已知限制不重复。

## 3. 本地先自测（可选但推荐）

```bash
./gradlew build                 # 单元测试
./gradlew runGameTestServer     # 世界内测试
```

## 4. 提交并推送 —— 等 CI

```bash
git add -A
git commit -m "feat/fix(<版本>): ..."
git push origin main
```

然后**盯着 Actions 变绿**（`build` 工作流：build + 单测 + GameTest）。
❌ 红了 → 修代码/修测试，回到第 4 步。**不要往下走。**

## 5. 打 tag 并推送 —— CI 会自动出包

```bash
git tag v0.3.2          # 与 gradle.properties 的 mod_version 一致，前面加 v
git push origin v0.3.2
```

推送 tag 会触发 `release` 工作流，它依次做：

1. `build` + `runGameTestServer`（**测试不过就不会发布**）；
2. 校验 **jar 内部 version == tag 版本**（防止"改了文件名里面还是旧版本"）；
3. 把 jar 挂到该 tag 的 GitHub Release（已存在则替换同名附件）。

看 Actions 的 `release` 任务，最后一步的 Summary 会打印：
`发布产物 xxx.jar (sha256: ...)` —— **记下这个哈希**。

## 6. 从 Release 下载 jar，再传 CurseForge

- GitHub：Release 页面已经自动挂好，无需手动上传；
- CurseForge：**从 Release 下载那份 jar**（不是本地 `build/libs`），上传前核对：
  - 文件名与版本号一致；
  - 大小与 Release 一致；
  - Release type 选 **Release**（beta 选 Beta）；
  - 游戏环境 **客户 + 服务端都勾**。

如果 CurseForge 提示"版本已存在"：先 Archive，不行再 Delete，然后重新上传。

## 7. 发布后

- 旧版本 Release 顶部加一句 `Superseded by <新版本链接>`；
- 需要在 MC百科/群里发布时，下载链接统一指向 **GitHub Release**，不要指向本地文件；
- 打过的 tag **不要再改**；要改内容就发新补丁版本（`v0.3.2.1`）。

---

## 附：版本对照表（每次发版记一行）

| 版本 | tag | commit | jar 大小 | sha256 |
| --- | --- | --- | --- | --- |
| 0.3.1-beta | `v0.3.1-beta` | `b367224` 时代 | 5,250,050 | — |
| 0.3.1 | `v0.3.1` | `0471eb1` | 5,259,450 | `ffb5590f…d02304` |
| 0.3.1.1 | `v0.3.1.1` | （tag 指向的提交） | 见 Release | 见 Release |

> 有了这张表，任何时候都能确认"玩家下的那个 jar 到底是哪一份"。
