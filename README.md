# MCWorldAgent - 远古 Minecraft 世界接管与编辑工具集 (Legacy Minecraft World Agent & Toolkit)

`MCWorldAgent` 是一个**面向 Minecraft 官方 1.0 之前历史版本（Classic、Indev、Infdev、Alpha、Beta）的世界探索、分析、编辑与运行时控制工具集**——那些世界格式已不被现代工具理解、引擎行为只能回到原始字节码里求证的时代。

名字里的 "Agent" 是双关：既指 **Java Agent**（进程内插桩，本项目的主接管通路），也指 **AI Agent**（对外暴露 MCP 等接口，让智能体能在"活的游戏"与"死的数据"之上工作）。

> [!IMPORTANT]
> **当前开发重心：agent 侧（Java Agent 接管 + 版本覆盖 + 取证纪律）。** 桌面壳自 T1 命令台验收后有意后置——T2（Three.js 真渲染）的硬前置是 agent 侧版本转正矩阵与 chunk 数据面收口，属依赖排序而非停滞。壳侧代码与判决（workbench-model）保持原状待命。

> **免责声明**：本项目是独立开发的第三方开源工具，并非 Minecraft 官方产品，未获 Microsoft、Mojang Studios 或任何第三方平台的赞助、认可或背书。
> *Independently developed third-party open-source toolkit. Not an official Minecraft product; not approved or endorsed by Microsoft or Mojang Studios.*

它的核心理念是**不重造引擎，接管原引擎**：世界语义不靠现代知识的合理猜测，而是钉死在原始 jar 的字节码与可读源码树上——

```text
数据侧                          运行时侧
原始版本 jar + 可读源码树        Java Agent（premain 织入）
├── 混淆实名逐版本 javap 钉死     ├── 严格指纹匹配，不符即 UNSUPPORTED 跳过
└── 世界格式（散件 .dat 等）      └── 把手①活体 World + tick 汇线 + 写纪律
            ↓                            ↓
   只做三件事：取证 · 织入 · 落盘验证——每个"支持"都有可复跑的证据链
```

> **戒律**：任何"现代 Minecraft 应该是这样"的念头一律不进代码——行为必须来自源码取证、字节码扫描或可复现实跑；宁可报告"不支持"，不做不确定的变换。构造期 `this` 不可作静态实参（old verifier）这类教训，一条一个坑，全部归档。

完整开发计划与架构见 [plan.md](./plan.md)，Phase 0 取证案卷见 [docs/research/phase0-agent-poc.md](./docs/research/phase0-agent-poc.md)，Phase 1 写侧案卷见 [docs/research/phase1-first-brick.md](./docs/research/phase1-first-brick.md)，命令通道案卷见 [docs/research/phase1-command-channel.md](./docs/research/phase1-command-channel.md)。

---

## 🌟 核心能力特性

### 已可用（Phase 0 观测 + Phase 1 写侧接管与命令通道，infdev 20100327 实跑钉死）

- **Java Agent 全链插桩**：`premain` + ASM 9.7 运行时织入，五钩指纹表（类名+方法名+描述符+access+期望命中数）严格两遍式匹配——先验指纹再注入，不符整类跳过并记 `UNSUPPORTED`，零静默错钩；注入全为对称压弹，不新增控制流。
- **把手①（活体世界捕获）**：`World` 构造器入口捕获存档目录 + `saveWorld` 入口捕获活体 `World` 对象引用（绕开 old verifier 对构造期 `this` 的禁令），后续世界读写、显式存盘全部经此把手在游戏线程执行。
- **tick 汇线与写纪律**：`Minecraft.runTick` 每 tick 回调，世界修改只排入队列、于 tick 边界 drain 执行——与游戏逻辑单线程串行，杜绝并发写世界的事故面。
- **Attic 借力（零改动）**：启动主入口 `attic-cli`（Attic 仓内开发控制面，launch 即会话宿主：游戏流直通 stdout/stderr、退出码随游戏）：`-javaagent` 经 `--jvm-arg` **尾注入**（落在 legacyfix javaagent 之后——观测层必须建在修复层最终产物之上，实例档案 `launchArgs` 的位置在 legacyfix 之前，非规范用法）；`--java` 钉死 JDK 旁路自动探测。备用入口是 Phase 0 的 harness（直接 `require` `@attic/runtime` dist 自行 spawn，保留用于顺序/环境类实验）。两条路 Attic 仓库均保持零改动。
- **观测闭环与证据链**：transform 日志（织入/类加载轨迹）+ hooks 日志（把手/tick/存盘/区块/光照事件，带毫秒时间戳）+ JVM 退出 SUMMARY 计数行；日志按 run 归档，`--dry-run` / `--no-agent` 基线对照 / `disable=<hookId>` 逐钩排除，全链可复跑。
- **三缺口实证结论**（详见案卷）：G1 发行运行时的自动存被 legacyfix `AutoSavePatch` 改为 5 分钟节律——接管者必须经把手显式存盘；G2 0327 光照数据信任存档（`lightRecalc == chunkMiss` 不变量），写盘带齐合法数据即零重算；G3 关键 UI 类在 agent 下加载无恙。
- **写入性接管"第一块砖"（Phase 1，零新字节码注入）**：经把手①在 tick 边界反射调用游戏自身 `setBlockWithNotify`（0327 实名 `c(IIII)Z`）在出生点放置圆石 → 显式 `saveWorld` 落盘 → 重进读回验证砖仍在（渲染通知链同步生效，用户目视实锤）；签名不符则记 `UNSUPPORTED` 且游戏零损伤——失败语义与织入层同纪律。写侧实名表与完整证据链见 Phase 1 案卷。
- **命令通道 v1（Phase 1，2026-11-13 实跑）**：文件队列协议（tmp→inbox→processed=ACCEPTED→outbox 终态；protocolVersion/幂等去重/严格 JSON 子集/限额防积压），独立 daemon 线程解析、tick 边界执行；四种 REJECTED 失败路径现场命中，并修复"同进程重进读旧 World"句柄缺陷（WORLD_SWITCHED）。设计案卷 [agent-command-channel.md](./docs/architecture/agent-command-channel.md)，实跑案卷 [phase1-command-channel.md](./docs/research/phase1-command-channel.md)。
- **命令面 33 op 全谱（2026-11-14，十批实跑全绿）**：在 place/dig/getblock/save 之上扩展至——区域批量（fill/replace/getblocks，cap 4096+NO_CHANGE 语义）、属性（getinfo/settime/setspawn）、玩家（getplayer/tp/setlook/setmotion/sethealth/invulnerable）、物品栏（give/inv/setarmor/clearinv，注册表直索引校验+Damage 耐久面）、实体（spawn 九 kind/drop/explode/entitylist 账面对账面）、TileEntity（getchest/setchest/getfurnace，冶炼闭环出铁锭 265）、运行时（playsound/save）、自省（listops）。每批=spec 批准→javap/源码树双路取证→无头回归→单独批准实跑→归档，证据行全在案卷 §18-23。
- **命令面现况（2026-12-06）**：KNOWN_OPS=**52 op**（2026-11-29 的 49 谱+era 外挂存盘对 `saveexport`/`saveimport`+`gridstat` 网格对账腿）；版本门控=表槽 null→UNSUPPORTED 响亮（档位一）。**锚 JSON 117 件**（mca-runtime-v1 114=**live 64 + draft 50**，另老锚 schema 三件 a1.2.6/c0.30-c/in-20100223），覆盖 **Infdev 早期六件（0227~0325，era 外挂存盘线全链）+0413/0415**→Infdev 晚段→**Alpha 全带**（a1.0.x~a1.2 缺口三波直建转正）→**Beta 全带**（b1.0~b1.9-pre6 缺口取证批）→**RC 带 1.0.0-rc1/rc2 三构建**（表侧转正，活体窗挂起）。无头回归 `java/agent/tests/run.ps1` **64 项全绿**驻仓（永久回归面）。
- **NEW_CTOR 受限构造器补全（戒律唯一豁免，跨版本复活能力）**：指纹表 `expectedHits:0`（类在但 `<init>` 被混淆管线剥离的死代码实体）触发构造器注入——Giant 复活实锤（10 倍巨僵尸可见）。**七元组运行时化（2026-11-29 首例）**：superOwner 入 JSON 钩表（FingerprintLoader+HookTargets.fromTable 双改），inf-20100413 全生物构造器丢失案升 live；0415 原生构造器直通对照零异常。**7+4k 配方段泛化（2026-12-06 实现批，[campaign-ledger-2.md](./docs/research/campaign-ledger-2.md) §92）**：七元组尾追加 k 条 `owner|name|desc|const` 常量 putfield 段（Transformers 发射 super 后逐条 ALOAD0/LDC/PUTFIELD），0413/0414 六叶 mob+Giant 全配方入表（oracle=0415 原生体逐指令转写，attackStrength 真声明位=Monster `a:I` 翻 §91 猜案）——**自然生成复活实锤**（活体七键 CTOR-INJECTED+进界 tick 3580 健康+NoSuchMethod 1560 刷屏清零，用户目视全正常）。已知差面=0227/0313 六叶走 era spawn 手置路线**已做**（`ReimplSpawn` texture 六 kind+setSize 七 kind+creeper fuse=30，一卷账本 §52/L-60；era 无自然生成腿，giant=/char.png 不覆写=2026-12-05 用户判决；不置 moveSpeed/attackStrength=era 判决取链默认），非欠账。
- **HUD 观察面（EXIT 织入模式首例）**：`GuiIngame.renderGameOverlay` RETURN 前注入，showFPS 门内于原版调试列下方绘制 XYZ 实时坐标 + `javaagents:` 加载列表；零 GL 状态改动（准星段残留反色 blendFunc 教训）、崩溃隔离永久停用。两条实跑硬教训入档：混淆表翻案（真 GuiIngame=`client.c.m`，GUI 类必须类体级证据钉）、"注入渲染先问原版同点状态"。
- **era 外挂存盘线（0227~0325 六件，2026-12-01~05 全链收口）**：无存档时代六件的完整持久化闭环——agent 自写 NBT codec（真盘字节恒等验收）+ IChunkProvider 换 Proxy 装闸 + `saveexport`/`saveimport` op 对 + **GUI 存盘劫持三件套**（五槽死 UI 复活为固定名选择器/命名页劫持/进度屏时代形制）+ 实体/容器持久化 + 玩家坐标回灌 + **噪声种子 streams 全量账**（每个 Perlin 实例 2²² 枚举反推构造期种子，0325=58 枚入 level.dat MCA 段，replay 原位替换=地形逐位复现实锤；HUD 只列各根 6/7 枚，全量账恒在 saveexport 腿）。
- **HUD 种子面与逐带钉位（2026-12-06）**：era 件 `seed` 头行+噪声构造器根多行（§86 案一，活窗 SEED_ROWS 屏检通过）；≥a1.2.3 全带 51 件 `hudPaintY0` 逐带钉位（92/100/116，避原版 F3 列碰撞）；**≥b1.8-pre1 seed 行免做**（原版自带 Seed 行，`hudSeedPaint:false` 门控）。
- **L-65 JSON 数据化（2026-12-05~06，注册表换轨收口）**：全部硬编码指纹表（VersionRegistry 12 代 build*/derive* + HookTargets TARGETS_* 组）逐刀退役入 `registry/fingerprints/*.json`——**硬编码面清零**，117 件 JSON=唯一数据源（build.ps1 全量入包，FingerprintLoader 直载），逐刀附 RegistryEquals 双路对账负腿防漂移。
- **0327 覆盖审计（能力矩阵首版）**：World 全方法面 67 员 × 33 op 三分判决表（已覆盖/缺口→值得 op/缺口→不做有因）——biome/结构/chunk 操作等疑点全销案，tick 面 12 实现者钉死（grow 候选成立）；案卷 [audit-0327-coverage.md](./docs/research/audit-0327-coverage.md)。
- **Standalone 首件：chunk 只读导出（java/storage，2026-11-14）**：纯 JDK8 零依赖离线件（NbtReader 11 型 tag+全消费校验、ChunkExport CLI：b36 散件路径→JSON RLE 方块/meta/light/heightMap/TE+items），静态存档实跑 10 项断言全绿——含 Furnace TE items 与活体冶炼账面逐项一致、2813 文件 SHA1 零写入保证；索引公式字节码翻案钉死（Blocks idx=`x<<11|z<<7|y`，y 最内）。Three.js 视口数据源自此就绪。
- **版本扩展试点调研（9 版指纹+四代拓扑，2026-11-14）**：Classic c0.30-c/Indev 0223/Infdev 0327 基线+0618+0629/Alpha a1.1.2_01+a1.2.6/Beta b1.7.3+b1.8.1 全原始件（索引三态对榫+SHA1 表入卷）——混淆四代拓扑（半可读/包路径/扁平散件+入口包路径世系 Indev 起 `net.minecraft.*` 不变）、存储断代（序列化 level.dat→mclevel→散件→b1.3 region 分界，Infdev 0327 前无存档链路全区间扫描钉死）、33 op×9 版能力矩阵、逐版全表制确立；RetroMCP 语料解剖+133 映射 zip 拉取+72 树 `client.tiny` 反哺姊妹仓；指纹工业化方案钉档（tiny 为主+锚库补洞+家族聚类+详表=回归 oracle）。主卷 [version-expansion-pilot.md](./docs/research/version-expansion-pilot.md)，逐版详表 `docs/compatibility/verscan/`×18（战役批总账一卷 [campaign-ledger.md](./docs/research/campaign-ledger.md) §10-90 已冻结，续账主卷 [campaign-ledger-2.md](./docs/research/campaign-ledger-2.md) §91 起）。
- **版本扩展主战役收口（2026-11-26~29）**：F4 家族聚类实锤跨版本混淆悬崖（Jaccard 0/1 双峰，锚不可跨版复用，F1 编译器为唯一产能路线）→ F1 批 11 代表版三面 33/33 MATCH → b1.8 带批（b1.8/pre2 74/74 零断代派生）→ **L-25 活体线全收口**（试点 5+补测 8：b1.8-pre1-1/b1.9-pre1（aZ/aY 互换实锤）/pre3-1402/a1.1.2_01（giant=hl 活锤）/a1.2.3_01/a1.2.5/0413/0415，判决一律 inline 直读 outbox）→ **b1.9-pre6 无 tiny 直建转正**（pre5 锚+实 jar 结构匹配，整体重映射 927/930 类漂移翻正；18 腿终账零翻正；龙腿=place 119+tp 进末地自然生成 EnderDragon[h=200] 活读实锤；末地维度 pre4 起可进判决）→ **RC 带批转正**（1.0.0-rc1+rc2-1633/1649/1656 四构建，retromcp tiny 正查各 PASS=97；rc1=pre6 同映射带双路交叉+**iframesF 翻案=Y**——pre6 断代①「查 Z 漏 Y」误判销案；rc1→rc2 真漂移四槽+HUD afq→afr 随移；rc2 三构建同映射非字节 reupload；wiki「只修 bug」定性映射面不成立；活体窗用户指示挂起，账入 1.0.0-rc1.md）。
- **版本扩展第二战役（2026-11-30~12-06，账入 [campaign-ledger.md](./docs/research/campaign-ledger.md) §26-90，一卷已冻结）**：era 六件全链（entity A/B 档→外挂 save→GUI 劫持→持久化正式收口→放置门 0227~0330 全链+0330 onboarding）→ **L-65 JSON 化十二刀+缺口取证三波**（alpha 28 件/beta 14 件直建，三波七件活体冒烟转正；HUD 链槽十件入谱+F3 哨兵门+三代复验）→ **dv 疑点定谳+0325 盖章 live**（补账批，Infdev~Beta 收口判决待用户令）。

### 规划中（见 plan.md 路线图 + workbench-model 分层判决）

- **agent 队列待拍板**：harvest 存废、chunk 导出**进程内对账收口**（活体内存 vs 盘面一致性，用户判决"之后再收口"）、`getChunkFromChunkCoords` 深钩（Phase 0 教训 5 的 1729/639 缺口）、listops v2 能力元数据（Version Registry 机器可读形态）、/world 命令族提案（§87 记账，依赖 T Chat 命令通道落地）。
- **版本扩展在途批次（2026-12-06 判决序）**：①**0413/0414 六叶构造器实现批 ✅ 已收口（2026-12-06 本批，账本 §92）**——机制泛化+两 JSON 入表+台架 64 全绿+活体窗自然生成复活实锤；②**Infdev~Beta 收口判决可宣（待用户令）**——四点补账已完成（dv 定谳/0325 盖章/§86 案一/README 翻新），另余 §58 残挂（右键 GUI 端到端+0316 重启实证）、op 面盘点批维持；③**RC 活体窗**（rc1 18 腿+invulnerable 复测+龙腿，用户指示挂起）；④**draft 50 件活体窗**（待用户令，非承诺面）；⑤高仿件覆盖（来源=nasko222 重建仓库，逐件对榫索引+逐件独立钉表）。
- **桌面壳（Workbench 模型已判决落档）**：T1 命令台面板 ✅ 已实现+实跑 `t1-shell-1` 全绿（2026-11-14，速记翻译器+双源轮询，agent 侧零依赖；真 kill/启动按钮判决=v1 不做，见 spec §5）→ T2 Editor 注册制+Three.js 真渲染（§12 垂直切片唯缺步 4，数据源已就绪）→ T3 分屏/拖放/Palette/持久化。栈=Vue 3 + shadcn-vue + Tauri（已 DECIDED 单壳，原型已验收）。
- **游戏内控制台**（输入壳优先战略维持）：Classic 绕闸配方 / Infdev ConsoleScreen / Alpha sendChatMessage 数据层钩，见 [ingame-console.md](./docs/architecture/ingame-console.md)。
- **MCP Server / 分析工具集成**（slime/monolith/pyramid 离线算法）：Phase 5/7 归位。

### 血统

启动通路借力 [Attic Corner Launcher](https://github.com/CreatorCSIE/Attic-Corner-Launcher)（同一维护者的历史版本启动器）——早期经其 `@attic/runtime` 库，现收敛到其 `attic-cli` 无头控制面；0327 可读源码树与字节码取证工作台见姊妹仓库 `minecraft-verification-analysis`。

---

## 🧭 开发状态

| 阶段 | 内容 | 状态 |
|---|---|---|
| Phase 0 | Java Agent 全链 PoC（infdev 20100327 × Attic harness） | ✅ 完成（2026-11-12）：建世界→游玩→重进同世界→正常退出全链跑通，五钩 HOOKED，三缺口自答落档 |
| Phase 1 | 写入性接管与命令通道 | ✅ 主体完成（2026-11-14）：**33 op 十批实跑全绿**（give→obs 六批+NEW_CTOR+HUD EXIT 钩）+ 0327 覆盖审计判决表落档；续账至 **52 op**（2026-12-06，meta/light/D8-D14/T2/potiontest/grow-clear/era 存盘对各批）；剩余收口项见"规划中" |
| Phase 2 | Standalone World Access | 🔶 首件落地（2026-11-14）：`java/storage` chunk 只读导出（静态存档实跑 10/10，进程内对账待收口）；写侧离线/dirty tracking 未拍 |
| Phase 3+ | 3D 视口 / 版本扩展 / 桌面壳 / MCP | 🔶 版本扩展两战役收口至 **1.0.0-rc2 带**（live 64 版+era 六件外挂存盘线全链+L-65 JSON 化硬编码清零，2026-12-06；在途=Infdev~Beta 收口判决待令+RC 活体窗+draft 50 件活体窗待令）；桌面壳 T1 已验收后有意后置（blocked-on-agent，见头部声明）；MCP=Phase 5/7 |

---

## 💻 运行环境要求

### 1. Java（游戏侧与 agent 侧）

- **JDK/JRE 8**（远古版本的运行时与 agent 编译目标都是 Java 8；class major=49 走 old verifier，织入纪律按此约束设计）。
- agent 构建直接用 `javac`+`jar`，**无 Maven/Gradle**；ASM 9.7 由构建脚本自动下载并 SHA1 校验。

### 2. Node.js（harness 侧）

- **Node.js ≥ 20**，且本机已安装并运行过 [Attic Corner Launcher](https://github.com/CreatorCSIE/Attic-Corner-Launcher)（需要其 `attic-cli` 无头入口可用，及 `%APPDATA%/.attic` 数据根中的版本 jar）。

### 3. 操作系统

- 当前 PoC 在 **Windows** 实跑验证；路径解析与 spawn 逻辑平台相关，Linux/macOS 适配未做。

---

## 🚀 如何构建与运行

### 1. 构建 agent + 实跑 PoC

```powershell
# 构建 java agent（下载校验 ASM → javac → 打 jar，含 premain 冒烟）
powershell -File java/agent/build.ps1

# 默认通路：attic-cli（在 Attic 仓 apps/tauri/sidecar 下；先 --dry-run 核对 LaunchConfig）
# 占位符：<JDK8>=本机 JDK 1.8 安装目录，<repo>=本仓库根，<out>=本次 run 的日志目录
node dist/cli.cjs launch mca-poc --dry-run
node dist/cli.cjs launch mca-poc `
  --java "<JDK8>\bin\java.exe" `
  --jvm-arg "-Xbootclasspath/a:<repo>\java\agent\libs\asm-9.7.jar" `
  --jvm-arg "-javaagent:<repo>\java\agent\out\mcworldagent-agent.jar=log=<out>\agent-transform.log;hooks=<out>\agent-hooks.log"
#   手动：SinglePlayer → 进世界 → 走动 → Esc: Save and quit to title → 进程随游戏退出（code 0）
#   注意：ASM 经 -Xbootclasspath/a 注入（CLI 的 classpath 由 runtime 生成，不可加件）

# 备用/实验通路：Phase 0 harness（顺序与环境类实验，如 --agent-first / --java / --no-agent）
node integrations/attic/launch-poc.cjs --dry-run
node integrations/attic/launch-poc.cjs --timeout 600
$env:MCA_AGENT_EXTRA = 'disable=RUN_TICK;dump=<dump-dir>'   # 逐钩禁用 / 织入后字节码落盘
```

日志落 `integrations/attic/out/<run>/`：`agent-transform.log`（织入轨迹）、`agent-hooks.log`（把手/tick/存盘事件+SUMMARY）、`game-stream.log`（CLI 通路游戏流）。历次 run 归档于 `out/run*/`、`out/cli-run/`。

命令通道实跑（52 op 全谱见案卷 §6 表+op=listops 自表面）：向 `out/<run>/mca/inbox/` 投递 JSON 信封（`{"protocolVersion":1,"id":"..","op":"fill","args":{..},"save":true}`），outbox 收终态。HUD 观察面：进世界 → Options → Show FPS ON → 左上调试列下 XYZ+`javaagents:` 列表。

### 1b. Standalone chunk 导出（离线，零游戏接触）

```powershell
powershell -File java/storage/build.ps1
# 导出单 chunk 为 JSON（RLE 方块/meta/light + heightMap + TE/items）；文件缺失=present:false，绝不生成
java -cp java/storage/out/classes com.mcworldagent.storage.ChunkExport `
  "%APPDATA%\.attic\default instance\saves\World2" 0 0 out.json
```

实跑对账与断言矩阵见 [chunk-export-1/reconcile.md](./integrations/attic/out/chunk-export-1/reconcile.md)。

### 2. 仓库结构 (Repository Layout)

```text
MCWorldAgent
├── plan.md                 分阶段开发计划与架构
├── java/
│   ├── agent/              Java Agent：premain/指纹表/织入器/把手/命令通道/HUD（build.ps1 一键构建）
│   └── storage/            Standalone 首件：NbtReader+ChunkExport 只读导出（build.ps1，纯 JDK8 零依赖）
├── apps/desktop/           桌面壳静态原型（Vue 3 + shadcn-vue + Tauri，已验收；见 docs/ui）
├── integrations/
│   └── attic/              launch-poc.cjs 备用 harness + out/<run>/ 历次实跑归档（证据链落盘地）
├── docs/
│   ├── research/           取证案卷（phase0 / phase1-first-brick / phase1-command-channel §1-23 / audit-0327-coverage / campaign-ledger=战役总账一卷 §10-90 冻结 / campaign-ledger-2=续账主卷 §91 起）
│   ├── architecture/       设计案卷（agent-command-channel / ingame-console / shell-command-panel / workbench-model）
│   ├── compatibility/      verscan/ 逐版字节码详表×18（锚 JSON 对榫母本）
│   └── ui/                 桌面壳原型案卷
├── .trae/specs/            批次 spec（批准制：每批一目录，含验收状态）
└── LICENSE / README.md
```

### 3. 数据目录

复用 Attic 数据根：版本 jar 在 `%APPDATA%\.attic\versions\`，游戏实例（含 `saves\`）在 `%APPDATA%\.attic\default instance\`。本仓库不分发任何游戏 jar——首次实跑的 jar 由 Attic 下载链落位，harness 只做 SHA1 校验与就位。

---

## ❓ 常见问题（FAQ）

### Q1：为什么不做自己的启动器，而是借力 Attic？

远古版本的启动难题（Java 探测、legacyfix 挂载、Applet 容器参数、natives 池）Attic 已系统化解决。早期 Attic 没有 CLI，本项目以 harness 直接调用其 runtime 库保持零耦合；如今 Attic 已落地 `attic-cli` 内部开发控制面（无头启动链第二入口），本项目的启动通路收敛到 CLI——spawn 一个进程、拿纯游戏流和真实退出码，连 harness 都不再是必需品。两条路 Attic 都保持零改动。

### Q2：agent 会不会改坏我的存档？

Phase 0 的 agent 只观测不写入；Phase 1 起写侧已开禁，但一切修改排队到 tick 边界、由游戏自身方法执行（`setBlockWithNotify` 原路），显式存盘走 `saveWorld` 原路——第一块砖实跑证明放置→存盘→重进读回闭环无损。两条额外戒律：接管一个活实例前照旧备份 `saves\`（戒律第 5 条：绝不同时写同一个世界）；**强杀游戏进程前必须确认已退回标题界面**——在第一世界中强杀会引发 kill×存盘竞态，偶发损坏 NBT（Phase 1 run C 实锤教训）。

### Q3：支持哪些版本？

**live 64 版**（锚 JSON 117 件=runtime 114 含 draft 50+老锚 3），覆盖 **Infdev 早期六件 0227~0325**（era 外挂存盘线，0325 已盖章 live）+0413/0415→Infdev 晚段→Alpha 全带→Beta 全带→**b1.9-pre6** 直至 **1.0.0-rc1/1.0.0-rc2**（RC 表侧转正，活体窗挂起）。活体验证线：L-25 全收口（试点+补测 13 件）+pre6 18 腿终账+era 六件活体全链+缺口三波七件冒烟转正+HUD 三代复验。版本映射逐版漂移（pre5→pre6 整体重映射 927/930 类为最烈），每个版本独立 javap/SlotVerify 钉指纹——"支持"以 `registry/fingerprints/` 登记表为准，未登记即不支持。

### Q4：日志在哪？怎么复现整条链？

`integrations/attic/out/`（见上文"如何构建与运行"）。案卷 [docs/research/phase0-agent-poc.md](./docs/research/phase0-agent-poc.md) 含完整证据行与复现步骤；SUMMARY 行在 JVM 正常退出时落盘，超时 kill 不触发。

---

## 📄 许可证与版权声明 (License & Copyright)

- 本项目仅供 Minecraft 历史版本研究、怀旧与技术交流使用。
- 源码采用 **[GNU General Public License v3 (GPL v3)](LICENSE)** 进行强制开源。
- **第三方内容免责声明**：
  - 本仓库**不包含、不分发任何官方 Minecraft 游戏 `.jar` 客户端包**；客户端 jar 由 Attic/Betacraft 数据链落位本地数据目录。
  - 本项目所涉及的 Minecraft 游戏资产、商标与品牌版权均归 **Mojang Studios / Microsoft** 所有。
