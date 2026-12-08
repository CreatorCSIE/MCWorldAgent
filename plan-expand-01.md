# 2D View、Chunk 数据管理与地表分析设计讨论

> 状态：讨论整理稿 / 扩展设计说明
> 项目：MCWorldAgent（Minecraft Classic World Agent）
> 适用范围：历史 Minecraft 版本；当前重点验证对象为 Infdev `20100327`
> 本文定位：作为独立设计说明补充
> `plan.md`，不直接改写或替代项目主计划。文中将已知事实、设计方向和待验证事项分开记录。

------------------------------------------------------------------------

## 1. 背景与目标

MCWorldAgent 的 2D View 不应只是把 3D
世界从上方拍一张图，也不应只是生成一张基于 Seed
的预测群系图。它需要成为面向真实世界数据的分析视图：能够展示 Chunk
中每个 X/Z 柱的地表信息，并在适用版本中结合 Biome 数据进行着色，同时与
Three.js 3D View 使用同一份世界数据。

当前讨论集中在三个相互关联的问题：

1.  **离线 Chunk 生命周期管理**：如何缓存、暂存 Dirty
    Chunk，并在不丢失修改的前提下完全释放 Chunk 对象。
2.  **2D 地表视图的数据来源**：如何从实际 Chunk
    数据中提取最上层方块、高度和群系信息。
3.  **Terrain Generation 与 Population
    的阶段边界**：如何区分基础地形、洞穴/矿物/植被等生成结果，避免用简单的方块过滤规则伪造"原始地形"。

设计上应保持以下原则：

-   2D View 与 3D View 共用同一套 Chunk 数据源。
-   2D View 的采样结果不应依赖 Chunk 对象长期驻留在内存中。
-   预测数据与实际世界数据必须明确区分。
-   不同 Minecraft
    历史版本的生成流程和染色规则应通过版本适配处理，不能假设现代版本机制普遍适用。
-   当前讨论是架构整理，不代表所有建议已经纳入开发计划或已经实现。

## 2. 世界数据所有权与 Standalone Generator 定位改判

### 2.1 先区分“谁生成”与“谁掌管数据”

此前讨论中最重要的架构澄清是：**Minecraft Client 负责提供原版生成行为；MCWorldAgent 负责统一管理工具侧的世界数据。** 这两个职责不能混为一谈。

- **Minecraft Client / Client Generator**：目标版本原版生成逻辑的权威来源。MCWorldAgent 不应另行重写一套地形生成器来替代它。
- **World Data Provider**：统一的数据接入层，将不同来源的 Chunk 数据交给工具侧世界模型。它解决“数据从哪里来”，不独占世界数据的生命周期。
- **Unified World Model / Chunk Manager**：工具侧的统一世界数据管理者。负责 Chunk 身份、坐标、来源状态、缓存、修改、Dirty 状态、暂存、释放和版本一致性；2D View、3D View 与分析功能都从这里访问数据。
- **Agent Runtime Adapter**：从正在运行的 Minecraft Client 中读取或在允许的线程边界上修改活体世界数据。
- **Save Reader**：读取存档中已经持久化的 Chunk；它不能把未保存、未生成或尚未落盘的数据伪装成已存在数据。
- **Client Generator Provider**：按需调用目标 Minecraft Client 的原版生成逻辑，产出 Generated Preview 或可进一步提交的数据。

因此，Agent、Save Reader、Generator 是数据提供者/适配器，不应各自维护一套彼此割裂的 Chunk 管理系统。Chunk Manager 管理的是工具侧统一模型中的 Chunk 数据与生命周期；Minecraft 自己仍然管理活体 Runtime 内部的 Chunk 加载、Tick 和渲染状态。

### 2.2 数据来源与数据状态不能混为一谈

建议每个 Chunk 都明确记录来源和可信状态，而不是只用 `loaded/unloaded` 表达它是否存在：

| 数据状态 | 含义 | 典型来源 |
|---|---|---|
| `Live` | 从当前运行中的 Minecraft 世界观察或同步得到 | Agent Runtime |
| `Saved` | 从存档读取的已持久化数据 | Save Reader |
| `Generated Preview` | 由原版 Client Generator 按需生成，但尚未等同于目标存档中的已提交数据 | Standalone Generator |
| `Unknown` | 当前没有可证明的数据；不能将其当作空气或已生成地形 | 无来源/尚未读取 |

状态还需要与修改状态分开：一个来自 `Saved` 的 Chunk 可以被编辑而变为 Dirty；一个 `Generated Preview` 也可以被用户接受、修改并最终提交。数据来源、持久化状态、Dirty 状态和内存驻留状态是不同维度。

当多个来源同时提供同一坐标的数据时，不能静默覆盖。应明确来源优先级或采用显式切换/合并策略，并保留 provenance（数据来源、版本、Seed/配置、生成状态和 Revision）。例如，活体世界中已经存在的 Chunk 与 Standalone Generator 对同坐标重新生成的 Preview，不应被当成同一个无差别对象。

### 2.3 Standalone Generator 的定位改判

早期讨论曾把 Standalone Generator 容易理解成“工具内独立生成器”或某种离线世界生成后端。之后已经明确改判：

> **Standalone Generator 是对 Minecraft Client 内部原版 Generator 的部分初始化与按需调用方式，而不是 MCWorldAgent 自己实现的 Generator。**

它的目标是只初始化调用原版 Chunk Generator 所必需的 Minecraft 类、对象、配置和依赖，在不启动完整 GUI、Renderer、Entity/Player 系统和游戏 Tick（具体剥离边界仍需依赖测试）的前提下，按需生成指定坐标的 Chunk。

它不是：

- 完整启动 Minecraft Client 后再把 GUI 隐藏起来；
- 完整 Minecraft Server Host；
- 以 Server 取代 Client 的生成方案；
- 自己重写 Noise、Terrain 或 Population 的第二套生成器；
- 通过启动游戏生成 Spawn Region、退出后再搬运 Chunk 的 MCEdit 式主流程；
- 2D Map 或 Chunk Audit 必须依赖的前置服务。

MCEdit-Unified 的价值在于离线 Chunk 读取、编辑、缓存、数据交换等工程参考，不意味着 MCWorldAgent 要改用 Server 生成。已确认的方向仍是由 Minecraft Client 提供原版生成逻辑。

### 2.4 Standalone Generator 与 Chunk Manager 的关系

Standalone Generator 只负责“按需生成并返回数据”，不应接管全局 Chunk 生命周期：

```text
                 World Data Provider
        ┌──────────────┼────────────────┐
        │              │                │
   Live Agent      Save Reader    Client Generator
        │              │          (Standalone Mode)
        └──────────────┼────────────────┘
                       v
              Unified World Model
                       │
                  Chunk Manager
       ┌───────────────┼────────────────┐
       │               │                │
   Chunk Cache    Dirty Staging    Backing Store
       │               │                │
       └───────────────┼────────────────┘
                       │
          ┌────────────┼────────────┐
          v            v            v
       3D View       2D View     Chunk Audit
```

生成请求由上层提出，Chunk Manager/Provider 负责协调：检查目标坐标是否已有可用数据、决定是否请求 Generator、接收生成结果、标注 `Generated Preview`、管理缓存和后续提交。Generator 不应自行决定全局缓存淘汰、Dirty 保存或 2D/3D 视图状态。

### 2.5 Runtime 与 Standalone 两种生成路径

应区分两种使用情境：

- **Runtime Client 路径**：在活体游戏环境中，Agent 请求或观察 Minecraft 已生成/正在生成的 Chunk。需要验证不渲染读取或生成时是否仍触发原生加载、邻接 Chunk 生成、Renderer/Render List 更新和 Tick 影响。
- **Standalone Generator 路径**：在独立的部分初始化环境中调用 Client Generator，按坐标生成 Chunk 数据，不要求完整游戏运行循环。它仍依赖目标版本 Minecraft JAR 和原版类/逻辑。

两条路径的输出应进入统一世界模型，但数据 provenance 必须保留。不能因为两者都返回 Chunk，就假定它们的生成上下文、邻接状态、随机数状态和副作用完全一致。

### 2.6 Benchmark 与一致性要求

Standalone Generator 的可行性不能仅以“能调用某个生成方法”判断。需要分层验证：类加载与静态字段初始化；Random、Noise 和 Generator 配置初始化；World、Chunk Provider、Chunk 等对象依赖；Terrain Generation 与 Population；Chunk 完成、保存或后处理依赖。

同时测量首次 Bootstrap 与稳定生成成本，区分单 Chunk 延迟、批量吞吐、内存成本、邻接 Chunk 副作用和结果可读时间。生成结果应与完整 Client 在相同版本、Seed、坐标和配置下进行逐方块比较；还要检查 Metadata、装饰、洞穴等，而不只是高度图。

Runtime Client 的无渲染生成也应独立 Benchmark，重点确认请求是否触发额外 Chunk、是否进入原生 Render List、是否影响 Tick，以及 Agent 何时能安全读取完整数据。无渲染不等于无加载副作用。

---

## 3. 离线 Chunk 生命周期管理

### 2.1 问题定义

离线编辑和分析场景与 Minecraft Runtime 的 Chunk
生命周期并不完全相同。Runtime
通常围绕玩家位置、加载距离、生成队列和渲染需求管理
Chunk；离线工具则可能需要：

-   读取大量 Chunk，但只保留少量热点 Chunk 在内存中。
-   修改 Chunk 后暂时不写回最终存档。
-   在用户切换区域或视图时释放完整 Chunk 对象。
-   之后重新载入 Chunk，并且确保未提交修改仍然存在。
-   让 2D Surface 数据或地图 Tile 在原始 Chunk 释放后仍可显示。

因此，不能把"Chunk 是否在内存中"与"Chunk 是否有未保存修改"视为同一状态。

### 2.2 建议的三层数据结构

建议将 Chunk 的持久状态、修改暂存和内存驻留分开管理。

#### A. Resident Chunk Cache

保存当前在内存中、可直接编辑或读取的 Chunk 对象。

典型内容：

-   方块数组及 Metadata / Block State。
-   Chunk 内部高度、光照或其他版本相关数据。
-   需要参与编辑操作的实体、Tile Entity 等附属数据（若目标版本存在）。
-   当前加载状态、访问时间、引用计数或 Pin 状态。

它是热点数据缓存，不是未保存修改的唯一持有者。

#### B. Dirty Chunk Staging

保存已经修改、但尚未提交到最终存档的 Chunk 数据。

关键要求是：**Dirty Staging 不能只是另一个 Map，继续保存同一个 Chunk
对象的引用。** 如果只是把对象从 Resident Cache 移到另一个
Map，实际上并没有释放 Chunk 的方块数组和对象图。

要实现真正的释放，Dirty Staging 应保存可独立恢复的数据，例如：

-   序列化后的 Chunk Blob。
-   压缩后的 Chunk 数据块。
-   临时文件或事务式磁盘记录。
-   必要的版本号、坐标、校验信息和修改序列。

这样可以释放原始 Chunk 对象，之后再从暂存数据恢复。

#### C. Backing Data Store

负责提供可重新载入的基础数据，包括：

-   原始存档中的 Chunk。
-   已提交的修改结果。
-   可重建的生成结果或生成缓存。
-   Dirty Staging 中尚未提交的数据索引。

Backing Store
的具体实现可以因来源而异，例如存档读取器、生成器缓存或临时数据库；但上层
Chunk Manager 应尽量统一访问接口。

### 2.3 Chunk 的状态与内存驻留应正交

建议不要只用一个 `loaded/unloaded/dirty`
枚举表达所有情况。至少需要分别表达：

-   **数据来源/持久状态**：原始存档、生成结果、已提交结果、Dirty 暂存。
-   **修改状态**：Clean、Dirty、Saving、Conflict/Error 等。
-   **内存驻留状态**：Resident、Serialized Staging、Evicted。
-   **使用状态**：Pinned、In Use、Evictable。

例如，一个 Chunk 可以同时满足：

-   数据状态为 Dirty；
-   修改已序列化到 Dirty Staging；
-   原始 Chunk 对象已从 Resident Cache 释放；
-   后续需要时可以重新恢复。

### 2.4 两级释放策略

可以区分两种释放程度：

-   **Soft
    Eviction**：释放昂贵的解压对象或运行时对象，但保留可快速恢复的压缩数据。
-   **Hard Release**：释放 Chunk 对象、方块数组、临时 Buffer
    等完整内存占用，只留下可重新读取或恢复的持久表示。

实际是否需要 Soft Eviction，应由性能测试决定；核心要求是 Hard Release
后仍然不丢失 Dirty 数据。

### 2.5 跨 Chunk 依赖与资源边界

释放单个 Chunk 时不能只检查它本身是否 Dirty，还要考虑跨 Chunk 的依赖：

-   边界方块修改可能影响相邻 Chunk 的显示或计算。
-   Lighting、Height Map 或版本相关派生数据可能需要邻接数据。
-   延迟更新、待处理任务或跨 Chunk 引用可能仍然持有对象。
-   3D Mesh、GPU Buffer、Picking 数据可能仍引用旧 Chunk 数据。

因此，Chunk 数据对象、Surface Snapshot、Three.js Mesh 和 GPU Resource
应拥有独立生命周期。Mesh 不应通过强引用把整个 Chunk 永久留在内存中。

## 4. 2D View 的目标与数据模型

### 3.1 2D View 不是单一的"最高方块图"

对每个 Chunk 的 16×16 个 X/Z 柱，最基本的表面采样可以包含：

-   `topY`：采样规则定义下的顶部高度。
-   `topBlockId`：顶部方块 ID。
-   `metadata` / `blockState`：目标版本中用于区分材质或状态的信息。
-   `surfaceFlags`：可选标记，例如液体、植被、人工结构或特殊表面。
-   `sourceRevision`：对应 Chunk 数据的版本或修订号。
-   `sampleMode`：本次采样采用的表面定义。

如果目标版本具有 Biome 系统，还应独立记录 `biomeId`；没有 Biome
系统时应明确标记为 unavailable/unknown，而不是人为补造群系数据。

### 3.2 不同的表面采样定义

单一 `getTopBlock()` 无法满足所有视图需求。至少可以区分以下采样语义：

1.  **Topmost Non-Air**
    从最高处向下寻找第一个非空气方块。树冠、花、建筑、水面等都会成为顶部结果。它最接近"玩家从正上方看到什么"，但不等同于地形本身。

2.  **Terrain Surface**
    试图表达地形本体的表面，而不是后续装饰物覆盖后的结果。不能仅靠跳过若干
    Block ID
    来可靠恢复，因为树木、洞穴、矿物和其他生成过程可能已经改变了地形数据。

3.  **Motion-Blocking / Collision Surface**
    根据目标版本的碰撞或阻挡语义，寻找最高的可阻挡表面。它与视觉顶部可能不同，例如花草、非完整方块、液体或特殊方块。

4.  **Actual Surface**
    以当前 Chunk
    最终实际数据为准，按指定规则提取当前最高方块。它应反映玩家编辑、生成装饰和存档加载后的真实结果。

这些模式应是明确的采样策略，而不是散落在渲染代码中的硬编码过滤条件。

### 3.3 建议的数据分层

建议把数据处理拆成四个职责：

-   **Chunk Data Source**：从 Agent 活体、存档读取器或 Client Generator
    提供统一 Chunk 数据。
-   **Surface Extractor**：按采样模式提取每个 X/Z 柱的表面结构化数据。
-   **Biome / Color
    Resolver**：处理群系数据、方块顶面材质颜色和版本化染色规则。
-   **Map Renderer**：将采样结果绘制为 2D
    Tile，并处理缩放、平移、选区和图层。

整体关系：

``` text
Agent Runtime ─────┐
Save Reader ───────┼──> Chunk Data Source
Client Generator ──┘          │
                              ├──> Chunk Manager / Cache
                              │
                              └──> Surface Extractor
                                        │
                             Surface Snapshot + Biome Data
                                        │
                                  Color Resolver
                                        │
                                  2D Tile Renderer
                                        │
                                  2D View / Map UI
```

3D View 也应从同一个 Chunk Data Source / Chunk Manager
获取数据，而不是维护一套与 2D View 脱节的世界副本。

## 5. Terrain Generation、Population 与地表快照

### 4.1 `inf-20100327` 的 Population 不是洞穴阶段

对 `inf-20100327`，已依据 `ChunkProviderGenerate.java` 的源码调用链核实：`populate()` **没有洞穴生成调用**，该版本整个 `ChunkProviderGenerate` 中也没有专用洞穴生成调用。0327 的“洞穴已砍除”是版本事实，不应再把洞穴归入该版本的 Population。

还必须区分密度场中的空腔与洞穴系统：`initializeNoiseField()`（L131–179）中 `noiseGen1` / `noiseGen2` 的 ±10 钳制属于地形密度场参数，用于限制空腔深度带宽；它不是 Cave Generator，也不构成洞穴 Carving 阶段。0327 地形中由密度场形成的空腔仍属于 Terrain Generation 的输出。

因此，本节对 0327 的分析必须使用该版本实际存在的阶段，不得把现代 Minecraft 的 Cave Carving、Underground Features 等抽象强行套入。

### 4.2 `populate()` 的实际内容与代码顺序

`ChunkProviderGenerate.populate()`（`ChunkProviderGenerate.java` L185–245）在 0327 中执行的内容及顺序如下：

1. **矿脉生成**：煤矿脉 ×20，铁矿脉 ×10，金矿脉 ×1（1/2 概率），钻石矿脉 ×1（1/8 概率）；均通过 `WorldGenMinable` 生成。
2. **树木生成**：使用 `mobSpawnerNoise` 的噪声值左移 3 位（`<< 3`）决定当前 Chunk 的树木数量，随后执行内联 `WorldGenTrees` 逻辑。树木高度检查为 `i8 > 0 && i8 + treeHeight + 1 <= 128`（源码中的局部变量名以对应版本为准）。

花与草不属于该版本 `ChunkProviderGenerate.populate()` 的生成链；它们属于世界 Tick 中的随机方块更新，与 CPG 的 Population 调用不是同一条生成路径。

### 4.3 0327 的 Random 语义

`populate()` 首行通过 `rand.setSeed(x * 318279123 + z * 919871212)` 按 Chunk 坐标重新播种。该表达式不包含世界 Seed，因此：

- 矿脉的位置与数量，以及树木位点所使用的该局部 Random 序列，对任意世界 Seed 都保持相同。
- 树木数量并非完全与 Seed 无关：数量由 `mobSpawnerNoise` 间接决定，而 CPG 构造时该噪声对象使用 `new Random(worldSeed)`，所以树木密度仍会随世界 Seed 改变。
- 不能把“树位点序列固定”误读为“树木最终分布与 Seed 完全无关”；实际放置数量受噪声决定。

这条 Population Random 腿是逐 Chunk 重播种的局部序列。截取或跳过 `populate()` 不会改变其他 Noise / Random 流的消费顺序；但仍须避免插桩代码自行消费或重用该 `rand`，并通过结果比对验证实现没有引入额外副作用。地形阶段使用的 Perlin streams 属于另一组随机状态；L-48b 已完成 53 条流的回放验证，不应与此处的局部 Population Random 混为一谈。

### 4.4 跨 Chunk 写入与加载副作用

`populate()` 并不局限于当前 Chunk 的方块数组：树干、树冠可能越过 Chunk 边界写入邻接 Chunk；树木放置前的 `worldObj.getHeightValue()`，以及矿脉生成过程中的 `generate()` / `getBlockId()` / `setBlock()` 访问链，也可能触发邻接 Chunk 的加载或生成。

因此必须区分：

- **渲染范围**：当前是否将 Chunk 绘制出来；
- **加载/生成范围**：方块访问是否使目标或邻接 Chunk 被加载、生成；
- **写入范围**：Population 是否修改当前 Chunk 以外的数据。

无渲染不等于无加载副作用，也不等于没有邻接写入。对 2D View 或离线生成器而言，批量生成一个区域时必须记录 Population 对邻接 Chunk 的影响，不能只统计显式请求的 Chunk。

### 4.5 可截取的阶段边界与 0327 快照命名

0327 存在一个可用于取得裸地表数据的边界：**目标 Chunk 的 `provideChunk()` 返回之后（`generateHeightMap()` 已在 L127 完成），而调用方尚未对该 Chunk 执行 `populate()` 之前**。在这一时点，Chunk 已完成 Terrain Generation，但尚未执行矿脉和树木 Population。

由于 0327 没有独立洞穴生成阶段，密度场空腔已经包含在 Terrain Generation 输出中。因此这里得到的是“Terrain Generated / Final Terrain（含密度场空腔、无洞穴 Carving、无矿脉和树木）”，并不存在一个额外的“洞穴后裸地表”阶段——两种说法在 0327 上等价。

对 0327，快照命名表应收敛为两级：

- `TerrainGenerated`（亦可称 `FinalTerrain`）：`provideChunk()` 返回后的地形结果；包含密度场形成的空腔，不含 Population 的矿脉与树木。
- `AfterSurfacePopulation`：完成 `populate()` 后的结果；在 `TerrainGenerated` 基础上增加矿脉与树木，并需考虑对邻接 Chunk 的写入。

`AfterCaveCarving` 与 `AfterUndergroundFeatures` 不属于 0327 的真实可观察阶段，不应为它们添加插桩点。其他历史版本仍须分别按其源码建立阶段表，不能把 0327 的两级边界推广成全版本结论。

## 6. Biome 与颜色合成

### 5.1 Biome 数据必须独立于 Surface Block

Biome 与地表方块是不同维度的数据。对于支持 Biome
的版本，应该尽可能从实际 Chunk 或对应生成器数据中读取 Biome
ID，而不是通过草地颜色或地表方块反推。

对不支持现代 Biome 系统的早期版本（例如当前首要验证目标
`inf-20100327`），应把 Biome
数据标记为不可用，并采用方块自身材质颜色或版本适用的固定颜色。不能把现代群系地图逻辑硬套到没有对应系统的版本上。

### 5.2 染色规则需要版本适配

草方块、草丛、树叶、水等对象的颜色处理不一定相同。不同历史版本的纹理、颜色表和渲染逻辑也可能发生变化。

建议将颜色解析独立为版本化服务，例如：

``` text
BlockColorResolver
    ├── getTopTextureColor(blockId, metadataOrState)
    ├── getGrassTint(biomeId, x, z)
    ├── getFoliageTint(biomeId, x, z)
    ├── getWaterTint(biomeId, x, z)
    └── applyTint(baseColor, tintColor)
```

这只是职责示意。具体方块类型、纹理采样位置、颜色乘算方式和 Biome
色表都必须以目标版本实际渲染实现为准。

颜色合成应与 Surface Extractor 分离。这样同一份 Surface Snapshot
可以切换不同配色方案，而不必重新读取或重新生成 Chunk。

### 5.3 推荐图层

2D View 可以考虑组合以下图层：

-   **Elevation**：高度渐变或等高线。
-   **Terrain**：地形表面类型或方块类别。
-   **Biome**：群系分布（仅适用于有真实 Biome 数据的版本）。
-   **Vegetation**：植被覆盖或树冠分布。
-   **Actual Surface**：最终实际最高方块。
-   **Structures / Markers**：人工结构、选区或用户标记（若后续需要）。

图层之间应可独立开关、调整透明度或切换配色，不应把所有语义压成一张不可逆的
RGB 图。

## 7. SlimeFinder 的参考价值与边界

### 6.1 SlimeFinder 的地图底图是什么

SlimeFinder 的地图底图主要是基于 Seed 和版本预测出的 Biome
Map，而不是从已生成 Chunk 中读取高度、地表方块或树木分布。

它使用 cubiomes 一类的群系查询能力，并通过 Biome Palette
映射颜色。因此：

-   它可以展示预测群系分布。
-   它不等于实际地形高度图。
-   它不负责提取每个 X/Z 柱的最上层方块。
-   预测群系与已生成 Chunk 的实际地表数据属于不同数据来源。

这一区分对 MCWorldAgent 很重要：不能把 SlimeFinder 式预测地图误当作 2D
Surface Map。

### 6.2 值得借鉴的工程设计

SlimeFinder
值得研究的是地图渲染和采样组织方式，而不是直接复用其地图数据模型：

-   Tile-based Map：按 Tile 分块生成和显示地图。
-   Tile LRU Cache：限制内存中保留的 Tile 数量。
-   Zoom-aware Sampling：根据缩放级别调整采样精度。
-   Viewport-first Rendering：优先生成当前视口所需区域。
-   Drag / Pan 优化：拖动过程中避免立即生成过多昂贵
    Tile，交互结束后补齐。
-   Layer / Palette 设计：将地图数据与颜色表现分离。

此前讨论中提到 SlimeFinder 使用 Tile 方式构图，并采用有上限的 Tile
缓存和 LRU 淘汰思路；具体参数不应直接照搬，应按 MCWorldAgent 的 Chunk
大小、数据来源和渲染负载重新测量。

### 6.3 许可与实现边界

SlimeFinder 使用的技术栈和许可条件与 MCWorldAgent
不同。此前已确认不应直接复制其受限许可下的源码到
MCWorldAgent。可以参考公开行为、算法事实、架构思想和工程策略，再独立实现适配自身项目的代码。

同样，cubiomes 的预测能力并不适用于 `inf-20100327` 这种没有对应现代
Biome 系统的目标版本。MCWorldAgent 的 2D View
应以版本能力为基础选择数据源。

## 8. SlimeFinder 与 Slime Chunk Audit：预测地图、观察地图和地形地图

### 8.1 三种地图语义必须分开

此前与 SlimeFinder 及自有 `Slime-Chunk-Mapping` 的讨论，进一步明确了地图系统至少存在三种不同语义：

1. **Predicted / Audit Map**：根据 Seed、版本和算法预测某种逻辑属性，例如 Slime Chunk。它可以覆盖尚未生成、尚未加载、甚至当前没有存档 Chunk 的坐标。
2. **Observed Map**：记录从活体 Agent 或已有存档中实际观察到的结果，例如某 Chunk 是否出现过 Slime 相关现象，或预测结果是否得到验证。
3. **Terrain / Surface Map**：从真实 Chunk 方块数据提取高度、表面方块、Biome 和植被等信息。它回答“这里实际是什么地形”，而不是“算法预测这里是什么”。

这三者可以在同一 2D Map 工作区叠加，但数据来源、可信度和缓存策略必须独立。尤其不能把 Predicted 结果显示成已生成地形，也不能因为某个 Chunk 当前未加载就把它标成 Unknown：预测审计不依赖 Minecraft 当前是否加载该 Chunk。

### 8.2 SlimeFinder 提供的是预测群系地图，不是真实地形地图

SlimeFinder 的 Biome Map 根据 Seed 和版本进行群系预测，再通过 Palette 映射颜色；它不从真实 Chunk 中提取高度、顶部方块、树木或洞穴。因此它适合用来理解大范围预测地图的采样与显示架构，但不能直接承担 MCWorldAgent 的 Surface Extractor 职责。

Biome Prediction 与 Slime Chunk Prediction 是不同算法能力。它们可以共享地图渲染框架，却应使用各自独立的 Algorithm Provider。对于没有现代 Biome 系统的历史版本，不应强行提供现代 Biome Prediction 或伪造实际 Biome 数据。

### 8.3 Slime Chunk Audit 的独立架构

围绕用户已有的 `Slime-Chunk-Mapping`（涉及 Alpha/Beta 历史算法）和 SlimeFinder 的参考，讨论形成了独立 Chunk Audit 的方向：

```text
Version / Algorithm Provider
            │
            v
        Audit Engine
   ┌────────┼───────────┐
   │        │           │
Prediction Cache  Observed Data  Statistics
   │        │           │
   └────────┼───────────┘
            v
       Audit Result Model
            │
      ┌─────┴───────────┐
      v                 v
    2D Map        Three.js Overlay
      └─────┬───────────┘
            v
    Selection / Coordinate Sync
```

职责建议：

- **Algorithm Provider**：按 Minecraft 版本提供算法实现和能力声明；不能把一个版本的算法默认套到所有 Alpha/Beta/Infdev 版本。
- **Audit Engine**：执行区域扫描、结果缓存、Predicted/Observed 对比、统计和审计任务调度。
- **Audit Result Model**：保存坐标、版本、算法标识、预测结果、观察结果、验证状态和来源信息。
- **2D Map**：显示大范围逻辑预测与审计结果。
- **Three.js Overlay**：将选中的审计结果叠加到 3D 世界中，支持从 2D 选点定位 3D，也支持反向选择同步。

Audit Engine 不应依赖当前 Renderer 加载了哪些 Chunk，也不应要求先把整片地形生成出来。逻辑预测可以独立覆盖未加载区域；只有 Observed 数据和 Terrain/Surface 图层才需要对应的实际数据来源。

### 8.4 历史算法必须由版本 Provider 隔离

用户已有的 `Slime-Chunk-Mapping` 是历史算法研究的重要来源，但不能假定 Alpha 与 Beta 的行为完全相同，更不能把现代算法无条件回推到更早版本。Algorithm Provider 应显式声明支持的版本区间、算法标识与参数、Seed 输入语义、坐标到 Chunk 的转换规则、结果可信范围和已知限制，以及是否能与实际观察数据交叉验证。算法不支持的版本应返回 Unsupported/Unknown，而不是猜测一个结果。

### 8.5 Audit 不应依赖 Standalone Generator

Chunk Audit 的核心输入是版本算法和 Seed 等逻辑参数，不是地形 Chunk。因此它不应把 Standalone Generator 作为前置依赖：预测 Slime Chunk 不需要先生成 Terrain Chunk；Audit Map 可以显示尚未生成的区域；若需要观察验证，再通过 Live Agent 或 Save Reader 取得 Observed 数据；若需要把审计结果放到地形上显示，再由 Terrain/Surface 数据提供底图或 3D 参照。

这意味着 MCWorldAgent 的地图工作区可以同时容纳“无地形底图的逻辑审计地图”和“有真实地形数据的 Surface Map”，但必须在 UI 和数据模型上明确区分。

### 8.6 SlimeFinder 的工程借鉴范围

可借鉴的主要是地图工程能力：Tile-based sampling、LRU Tile Cache、缩放等级采样、视口优先生成、拖动期间延迟补齐，以及 2D/3D 选择联动。不要把 SlimeFinder 的 Biome 数据模型当作 MCWorldAgent 的统一世界数据模型，也不要直接复制其受限许可源码。

---

## 9. 三种缓存必须分开

建议明确区分三种不同用途的缓存：

### 7.1 Chunk Cache

保存可编辑的原始 Chunk 数据，受 Chunk Manager 管理。

-   生命周期与编辑操作相关。
-   可被 Dirty Staging 序列化替代。
-   可能被 Hard Release。
-   是 3D View、2D Extractor 和其他分析功能的原始数据来源。

### 7.2 Surface Cache

保存从 Chunk 提取的结构化表面快照。

-   不应持有 Chunk 对象强引用。
-   可保存每个 X/Z 柱的高度、方块、采样模式和必要标记。
-   可以在 Chunk 被释放后继续供 2D View 使用。
-   必须记录来源 Chunk 的 Revision / Generation，以便判断是否过期。

### 7.3 Map Tile Cache

保存已经合成的 2D 图片或 GPU Texture。

-   主要服务地图显示性能。
-   可以独立进行 LRU 淘汰。
-   不应成为唯一的数据真相。
-   被淘汰后可以从 Surface Cache 重新绘制。

三者关系：

``` text
Chunk Cache
    │
    ├── Surface Extractor ──> Surface Cache
    │                              │
    │                              └── Color / Layer Composer
    │                                           │
    │                                           v
    │                                      Map Tile Cache
    │                                           │
    │                                           v
    │                                         2D View
    │
    └──> Three.js World / Mesh Pipeline
```

### 7.4 修改后的失效策略

Chunk 被修改时，不一定要无差别重建所有地图数据。

可以按修改类型决定失效范围：

-   修改地下方块，且不会影响高度、地表或可见标记：可能无需更新 Surface
    Cache。
-   修改当前顶部方块：需要更新对应 X/Z 柱。
-   修改导致地表高度变化的方块：需要重新扫描该柱。
-   放置树叶或其他会覆盖顶部的方块：需要更新 Actual Surface。
-   修改 Biome 数据：需要更新 Biome Layer 和相关颜色合成结果。
-   修改影响邻接 Chunk 的边界数据：需要评估并使相邻 Surface Snapshot
    失效。

失效机制应基于实际依赖关系，而不是仅凭"Chunk Dirty"就重建所有内容。

## 10. 2D View 与 3D View 的协同

两种视图应共享 Chunk 数据和编辑状态，但不必共享同一种渲染缓存。

### 8.1 共享的部分

-   Chunk 坐标与数据源。
-   Chunk Revision / Dirty 状态。
-   方块编辑结果。
-   世界范围、选区和坐标转换。
-   数据加载、释放和错误状态。

### 8.2 独立的部分

-   3D View 的 Mesh、材质、GPU Buffer 和 Picking Cache。
-   2D View 的 Surface Snapshot、Map Tile 和配色缓存。
-   各视图自身的 LOD、缩放和可见性策略。

### 8.3 同步行为

例如，用户在 3D View 中放置一个方块：

1.  编辑请求更新 Chunk 数据。
2.  Chunk Revision 增加，Dirty 状态更新。
3.  3D View 更新受影响的 Mesh。
4.  Surface Dependency 判断是否影响对应 X/Z 柱。
5.  若影响，则重建相应 Surface Snapshot。
6.  相关 Map Tile 标记为过期并重绘。

反向操作也应成立：用户在 2D View 中选中某个位置，能够同步定位到 3D View
的 X/Z 坐标或对应 Chunk。

## 11. 建议的验证顺序

以下是建议的研究顺序，不代表已经排入项目开发计划。

### 阶段 A：明确目标版本数据事实

对 `inf-20100327`，Terrain / Population 的核心调用链已由 `ChunkProviderGenerate.java` L127、L131–179、L185–245 核实，不再把洞穴归属、矿脉/树木顺序或两级快照边界列为待确认事项。后续验证重点转为：

-   在 `provideChunk()` 返回、`populate()` 调用前截取 `TerrainGenerated`，确认 `generateHeightMap()` 已完成且快照不含矿脉/树木。
-   对比 `populate()` 前后 Chunk 数据，确认矿脉、树木以及邻接 Chunk 的实际写入范围。
-   验证 `getHeightValue()`、矿脉 `generate()` 和方块读写链触发邻接 Chunk 加载/生成的具体范围。
-   验证截取/跳过 Population 不会改变 Perlin streams 或其他随机流；保留对插桩自身副作用的检查。
-   将其他历史版本的洞穴、地下特征和 Population 阶段作为独立版本研究，不从 0327 推断。

### 阶段 B：定义 Surface Snapshot

-   明确 Topmost Non-Air、Terrain Surface、Motion-Blocking Surface 和
    Actual Surface 的语义。
-   定义每个 X/Z 柱的最小字段。
-   定义 Revision、采样模式和版本适配字段。
-   验证从最终 Chunk 数据提取 Actual Surface 的正确性。

### 阶段 C：验证 Biome 与颜色能力

-   按版本确认是否存在 Biome 数据。
-   若存在，确定从 Chunk 或 Generator 获取 Biome ID 的路径。
-   追踪目标版本实际草地、树叶、水等染色实现。
-   对没有 Biome 的版本使用方块材质色或固定颜色。

### 阶段 D：验证 Chunk 与 Surface 的独立生命周期

-   读取 Chunk 并生成 Surface Snapshot。
-   序列化 Dirty Chunk 后执行 Hard Release。
-   在 Chunk 不驻留时继续显示 Surface Map。
-   恢复 Dirty Chunk 并验证方块数据一致。
-   修改 Chunk 后验证 Surface Cache 和 Map Tile 的失效范围。

### 阶段 E：地图交互与性能

-   Tile-based Rendering。
-   LRU Tile Cache。
-   Zoom-aware Sampling。
-   Viewport-first Generation。
-   拖动期间的延迟补齐。
-   与 Three.js 3D View 的选区和坐标同步。

## 12. 当前结论与未决事项

### 10.1 当前讨论形成的设计结论

-   Chunk 数据状态与内存驻留状态应分离。
-   Dirty Chunk 暂存必须具备独立序列化表示，不能只保存 Chunk 对象引用。
-   Chunk Cache、Surface Cache、Map Tile Cache 应分开。
-   2D View 应从真实 Chunk 数据提取地表，而不是把预测 Biome Map 当作地形图。
-   Surface Snapshot 应保存结构化数据，而不是只保存最终颜色。
-   Biome ID 与方块表面数据应独立处理；没有对应 Biome 能力的版本不能伪造 Biome 数据。
-   颜色染色规则必须按目标版本适配。
-   SlimeFinder 的 Tile、LRU、缩放采样和视口优先等地图工程策略值得借鉴，但其预测群系数据模型不能直接替代真实地表提取。
-   对 `inf-20100327`，`populate()` 不含洞穴生成调用；该版本 CPG 中也没有专用洞穴生成调用。`initializeNoiseField()` 的 ±10 钳制是密度场参数，不能称为洞穴系统。
-   0327 的 `populate()` 顺序为煤 ×20、铁 ×10、金（1/2）×1、钻（1/8）×1，随后执行基于 `mobSpawnerNoise << 3` 决定数量的内联树木生成；花草不在该 CPG 生成链中。
-   0327 的 Population Random 按 Chunk 坐标重播种，不含世界 Seed；树木数量仍通过依赖 `new Random(worldSeed)` 的 `mobSpawnerNoise` 间接受 Seed 影响。
-   0327 的 `populate()` 会产生跨 Chunk 写入与潜在邻接 Chunk 加载/生成副作用；无渲染不能视为无副作用。
-   0327 可在 `provideChunk()` 返回、`populate()` 调用前取得 `TerrainGenerated` 快照；该结果含密度场空腔，但不含矿脉和树木。
-   0327 的实际快照边界只有 `TerrainGenerated`（= `FinalTerrain`）与 `AfterSurfacePopulation` 两级；`AfterCaveCarving` / `AfterUndergroundFeatures` 不存在。

### 10.2 尚未确认的关键问题

以下事项仍需实测或设计决策；已由源码确认的 0327 阶段归属不再列为未知：

-   在真实 Agent / Standalone 调用环境中，如何稳定识别 `provideChunk()` 返回与 `populate()` 开始之间的插桩位置，并保证不改变原版调用时序。
-   对指定 Chunk 截取 `TerrainGenerated` 时，如何隔离并记录 `populate()` 随后对邻接 Chunk 的写入与隐式生成；区域批处理的边界和去重策略如何定义。
-   `getHeightValue()`、矿脉生成和树木写入分别会触发哪些邻接 Chunk 加载/生成路径，其范围是否随结构分布变化。
-   如何用逐方块差分验证快照插桩、跳过 Population 与正常生成之间的关系，并证明其他 Noise / Random streams 未受影响。
-   2D View 的默认主视图是否采用 `TerrainGenerated` 裸地表，还是以最终 `AfterSurfacePopulation` 数据为主，并提供两级切换。
-   `TerrainGenerated` 与 `AfterSurfacePopulation` 的 Surface Snapshot 如何标注来源、阶段、Chunk Revision 和邻接副作用。
-   Surface Snapshot 的持久化粒度、压缩格式和失效策略。
-   Surface Cache 是否需要落盘，还是只需内存缓存。
-   其他历史版本是否存在可分离的 Cave Carving / Underground Features 阶段，必须逐版本核实，不能从 0327 外推。

### 10.3 设计上的底线

对 `inf-20100327`，不得把密度场空腔称为 Cave Carving，也不得把不存在的 `AfterCaveCarving` / `AfterUndergroundFeatures` 作为真实阶段插桩。`TerrainGenerated` 是 `provideChunk()` 返回、`populate()` 之前的明确快照边界；`AfterSurfacePopulation` 则包含矿脉与树木，并可能伴随邻接 Chunk 的读写和生成。

2D View 应将这两种快照作为 0327 可选的版本级数据层，并清楚标注差异。其他版本仍应先做源码与运行期核验，再决定其阶段命名；不能用一个现代化抽象覆盖所有历史版本。


## 13. Horizon 参考：远距离地形、LOD 与 Three.js 渲染边界

### 13.1 参考项目与文档入口

- Horizon 主仓库：<https://github.com/Battlehooks/horizon>
- Horizon Graphics 文档：<https://github.com/Battlehooks/horizon/blob/main/docs/graphics.md>
- Horizon Hosting 文档：<https://github.com/Battlehooks/horizon/blob/main/docs/hosting.md>

Horizon 是以 Rust 重写 Minecraft Java Edition 26.3 的项目。这里参考的是它对远距离地形、Chunk 数据读取、LOD、缓存和渲染工作负载的拆分方式，不是把 Horizon 的现代版本生成逻辑或代码直接移植到 MCWorldAgent。

### 13.2 Horizon 的两种不同“看得更远”机制

需要把 Horizon 的 Server 端 `max_view_distance` 与 Graphics 端 Distant Terrain / LOD 区分开来。

#### A. Server `max_view_distance`：扩展已保存 Chunk 的可见范围

Horizon Server 在普通 `view_distance` 之外，可以读取并发送世界中已经保存的 Chunk。这个远环只读取和发送已有数据：

- 不生成尚不存在的 Chunk。
- 不把远处 Chunk 保持为已加载状态。
- 不对远处 Chunk 执行 Tick。
- 尚未保存的区域仍然为空。
- 玩家进入正常 `view_distance` 后，才回到常规世界加载与模拟流程。

这提供了一个重要的架构启发：**可见范围、数据读取范围、Chunk 加载范围和世界模拟范围不必相同。**

对于 MCWorldAgent，这一思想可以映射为 Saved Extension Layer：从存档读取更远处已有 Chunk，只把它们作为可视化数据，不因此启动 Minecraft Runtime，也不要求它们进入活体世界的加载与 Tick 系统。

#### B. Graphics Distant Terrain：超远距离的降精度地形

Horizon Graphics 的 LOD 则不只是把更多完整 Chunk 送到屏幕，而是构建不同尺度的远景表达：

- 近处保留普通 Chunk 的完整细节。
- 远处使用逐级变粗的 voxel columns / tiles。
- 较高 LOD 层级可以退化为表面与水体的高度图表达。
- 降采样结果保留不同材质层与空气间隙，而不是简单把每个大格子替换成角落的一个方块。
- 同一份完整 Chunk 数据可以在 Terrain Worker 上按不同尺度归约，并缓存各尺度结果。
- 更精细的 Tile 逐步替换较粗的临时显示区域，避免等待细节生成时出现空洞。
- 近距离 LOD 可通过临时、可丢弃的普通 Chunk 生成来补充 Carver、Structure 和 Decoration 等细节；更远处则可采用直接采样。
- 已保存/已访问的方块数据优先于推测或直接采样结果。
- 远景采样与临时生成有独立的有界队列和缓存，不把临时数据混入正常游戏模拟或保存队列。

这些做法对 MCWorldAgent 的意义在于：远景不一定需要完整构建每一个 Chunk 的 Three.js Mesh。可以根据距离和屏幕误差，选择完整 Chunk、降采样表面、甚至更粗粒度的 Terrain Tile。

### 13.3 对 MCWorldAgent 的世界分层

此前讨论的目标是 **Layer 3：Procedural Distant Terrain**。它应与 Live Chunk 和 Saved Chunk Extension 分开管理：

| Layer | 含义 | 数据来源 | 语义 |
|---|---|---|---|
| Layer 1 — Live World | 当前 Agent 连接的活体世界 | Minecraft Runtime / Agent | 真实运行中的 Chunk，可编辑并受游戏状态影响 |
| Layer 2 — Saved Extension | 活体世界视距之外的已有存档区域 | Save Reader / Backing Store | 已保存的真实 Chunk 数据，不代表正在加载或模拟 |
| Layer 3 — Procedural Distant Terrain | 更远距离的程序化远景 | 对应版本的 Generator / Terrain Sampler | 预览或推测表达，不等同于已落盘、已 Population 的真实 Chunk |

三层应有明确优先级和数据来源标记：

1. Live World 数据优先，代表当前活体世界。
2. Saved Extension 提供已经存在的存档数据。
3. Procedural Distant Terrain 填补尚无真实 Chunk 数据的远景区域。

当更高可信度的数据到达时，应替换对应低可信度区域，而不是把不同来源的数据无标记地混合。Layer 3 的结果不能冒充已经完成全部 Population 的最终 Chunk。

### 13.4 Standalone Generator 在远景系统中的位置

Standalone Generator 是 MCWorldAgent 获取程序化地形数据的一种 Provider，不是远景渲染器，也不是 Chunk Manager。

它的职责仍然是按目标版本调用原版 Client Generator（在允许的部分初始化条件下），产生可交给统一世界数据系统管理的 Chunk 或生成结果。

远景系统可以按距离和精度选择不同的数据取得策略：

- 近处或需要准确细节的范围：请求完整 Chunk 生成。
- 中距离：生成普通 Chunk，但以临时、可丢弃的方式用于 LOD 精化。
- 极远距离：若目标版本允许独立采样，可研究直接地形采样或多尺度表面估算。
- 已有存档数据：优先读取 Saved Extension，不应为了显示而重新生成并覆盖它。

需要特别注意：现代 Horizon 的直接采样与现代 Density / Surface Rules 体系有关，不能直接假定 Infdev、Alpha 或 Beta 可以采用相同方法。历史版本可能只能通过原版 Chunk Provider 生成完整 Chunk，再做降采样。

### 13.5 Rust / Three.js 的职责边界

此前讨论形成的方向是：Rust 侧负责世界数据的组织和渲染前处理，Three.js 负责实际 GPU 场景呈现。

#### Rust / Extended World System

负责：

- Chunk / Tile 请求调度。
- Live、Saved、Procedural 三类来源的协调。
- Generation Budget 与请求队列。
- Chunk Cache、Dirty Staging、Backing Store。
- 多级 LOD 数据归约和缓存。
- Mesh 数据构建或预处理。
- 可见性候选、距离等级和 Tile 替换策略。
- 数据 Revision、来源可信度和失效传播。

#### Three.js Renderer

负责：

- GPU Buffer / Geometry / Material 的上传和绘制。
- 相机、投影、视锥和场景变换。
- 视图交互、Picking 和选区。
- 3D Overlay、分析可视化和调试辅助。
- 2D / 3D 视图之间的选择与定位联动。

Three.js 不应承担完整的世界数据生命周期管理，也不应让 GPU Mesh 成为 Chunk 数据的唯一持有者。Mesh 应是可从 Chunk / LOD 数据重新构建的渲染产物。

### 13.6 Generation Budget 与 Render Budget 必须分离

之前讨论中已明确：当前主要瓶颈预期在渲染负担，而不一定是生成速度。因此不能用一个“最大 Chunk 数”同时限制生成和绘制。

建议分别管理：

- **Generation Budget**：每帧/每时间窗允许多少生成请求、多少 Generator 工作、多少临时精化任务。
- **Data Residency Budget**：允许多少完整 Chunk、压缩 Chunk、Surface Snapshot 和 LOD Tile 驻留内存。
- **Mesh Build Budget**：每帧允许多少 Mesh 构建或更新工作。
- **GPU Upload Budget**：每帧允许上传多少顶点、索引和纹理数据。
- **Render Budget**：当前视口允许绘制多少完整 Chunk、LOD Tile 和其他对象。

此前讨论给出的初期嵌入式 Three.js 视图约束是：**同屏可见 Chunk 不超过 2048**，并限制缩放范围。这个数字是当时讨论的初始工程预算，不是 Three.js 的硬性上限，也不是已经完成 Benchmark 的最终指标。

如果将来视图范围扩大导致 GPU 或 Draw Call 压力上升，再参考 Horizon 的多级降采样、材质归并和 Tile LOD，而不是一开始就把所有远处区域转成完整 Chunk Mesh。

### 13.7 从 Horizon 借鉴的具体渲染策略

可作为后续研究方向：

1. **多级 LOD**：根据距离或屏幕空间误差选择不同精度。
2. **完整 Chunk 数据归约**：从原始 Chunk 生成多种尺度的远景表示，并缓存归约结果。
3. **材质分层**：远景采样保留主要材质层与必要的空气间隙，避免只取一个最高方块而丢失山体轮廓。
4. **Tile 覆盖替换**：精细 Tile 准备完成后，只替换其覆盖范围内的粗 Tile。
5. **移动缓冲区**：相机移动时保留一定边界余量，减少 Tile 频繁升降级。
6. **可见性优先级**：优先处理当前视口中屏幕误差最大、最容易被用户看到的区域。
7. **异步生成与 Mesh**：生成、降采样和 Mesh 准备不阻塞 Three.js 渲染主循环。
8. **真实数据优先**：Live / Saved 数据覆盖 Procedural 预览数据。
9. **有界缓存与队列**：远景请求不能无限堆积，也不能因相机快速移动而无限占用内存。
10. **远景近似必须标记**：直接采样、降采样和临时生成可能缺失或近似装饰、结构、光照和细节，数据层必须保留其来源与精度信息。

### 13.8 与 2D Surface Map 的关系

Horizon 的远景 LOD 与 MCWorldAgent 的 2D Surface Map 可以共享部分数据归约基础，但目标不同：

- 2D Surface Map 需要每个 X/Z 柱的结构化顶部数据、方块类型和可用的 Biome / Tint 信息。
- 3D Distant Terrain 需要可绘制的多层体素表面、材质分布、空气间隙和多级 LOD。
- SlimeFinder / Slime Chunk Audit 则是算法预测和逻辑审计数据，不依赖实际 Chunk 是否加载。

可以共享底层的 Chunk / Surface / Biome 数据与多尺度采样工具，但不能把三者合并成同一种地图数据结构。

## 14. 参考项目 GitHub 索引

### SlimeFinder

- Repository：<https://github.com/PillerBean/SlimeFinder>
- Wiki：<https://github.com/PillerBean/SlimeFinder/wiki>
- Version Index：<https://github.com/PillerBean/SlimeFinder/wiki/Version-Index>
- Issues：<https://github.com/PillerBean/SlimeFinder/issues>

参考重点：

- Seed / Version 驱动的 Slime Chunk 预测与审计。
- 预测结果与实际观察结果分离。
- Biome Map 与实际地表图的区别。
- Tile、LRU、缩放采样、视口优先等地图工程策略。
- 不复制其受限许可源码；只参考可独立实现的算法事实、公开行为和架构思想。

### Horizon

- Repository：<https://github.com/Battlehooks/horizon>
- Graphics / Distant Terrain：<https://github.com/Battlehooks/horizon/blob/main/docs/graphics.md>
- Server Hosting / `max_view_distance`：<https://github.com/Battlehooks/horizon/blob/main/docs/hosting.md>

参考重点：

- 已保存 Chunk 的远距离只读扩展，与世界模拟范围分离。
- 多级远景 LOD、Voxel Column、Heightmap Tile。
- 真实 Chunk 数据归约、LOD Tile 缓存和渐进替换。
- 近距离临时 Chunk 精化与远距离直接采样的分工。
- Generation、Data Residency、Mesh Build、GPU Upload、Render Budget 的独立管理。
- Rust 世界数据/任务调度与 Three.js 渲染职责分离的工程启发。

以上仓库和文档是技术参考，不表示 MCWorldAgent 需要采用相同语言、模块结构、现代版本算法或代码实现。

---

## 15. BuilderMCP：独立 Structure Workspace 与编辑器工具参考

### 15.1 定位边界：结构工作区不并入 World / Chunk 数据模型

研究 BuilderMCP 后，进一步明确：结构编辑器应作为独立工作区存在，而不是强行融合进世界 Chunk 编辑系统。它可以采用类似 MCEdit-Unified Schematic 的工作流：独立创建、导入和编辑结构，完成后将结构作为整体放入目标世界，并调整位置。

两个工作区管理不同的数据对象：

- **World Workspace** 管理完整世界及 Chunk 生命周期，处理地形、Biome、Lighting、Entity 等世界语义。
- **Structure Workspace** 管理独立结构，处理结构内方块、选择、变换、编辑历史和结构文件导入导出，不要求先加载目标世界。
- **Placement System** 负责把结构转换为目标版本可接受的方块数据，在世界中预览位置、变换和覆盖范围，并将确认后的修改作为世界侧事务提交。

Structure Workspace 的场景数据不应成为 Chunk Manager 的一部分。结构放置时才通过版本适配与世界数据系统交互。

### 15.2 结构文件是工作区之间的交换边界

候选数据流：

```text
Structure Workspace
    ├── Native Structure Project
    ├── Java .schematic / .schem
    ├── Java Structure .nbt
    └── Litematica .litematic
                │
                ▼
       Structure Importer
                │
       Target Version Resolver
                │
       Placement Transform
                │
                ▼
         World Workspace
                │
           Chunk Manager
                │
           World Storage
```

上述格式并不等价，表达能力、方块状态和版本兼容性各不相同。历史版本可能无法表达现代格式中的部分 Block State 或 Block Entity 数据，导入时必须生成兼容性报告，不能静默丢弃或替换。

### 15.3 方块注册表是跨版本放置的关键依赖

结构中的方块不能仅靠名称或现代 Resource Location 直接写入历史版本。不同版本的方块集合、内部 ID、Metadata 语义、实现类和渲染规则可能不同。

建议把方块资料分成：

1. **Native Block Registry**：目标版本原生方块定义，包含可确认的 ID、实现类、默认值和版本特有属性。
2. **Normalized Block Catalog**：MCWorldAgent 统一消费的工具侧描述，不强迫历史版本拥有现代 Block State 体系。
3. **Cross-version Compatibility Mapping**：人工维护方块语义对应关系、替代候选和不可表达信息。
4. **Target Version Resolver**：在结构放置时，将结构调色板逐项解析为目标版本可接受的原生方块表示。

建议以目标 Minecraft JAR 为原生定义和资源的权威来源，优先进行不启动游戏的静态分析与资源提取：分析 class 文件、字段、常量池、静态初始化器和继承关系，提取方块 ID 线索、Block 类和纹理资源。若某些信息无法静态可靠确定，再评估隔离 ClassLoader 下的受控局部初始化；不能默认执行整个 Client 初始化。

自动扫描结果与人工补充分开保存，例如：

```text
versions/<version>/
    blocks.generated.json
    blocks.override.json
    renderer-manifest.json
    textures/
```

`generated` 保存扫描结果，`override` 保存人工确认的语义、特殊规则和扫描修正。两者合并后形成版本 Catalog。具体扫描策略必须按版本验证：历史版本可能将注册信息分散在静态字段、数组、构造函数或硬编码分支中，不应假设存在统一 Registry。

兼容性处理至少区分：完全对应、ID 不同但语义可转换、Metadata 需要转换、仅有近似替代、目标版本不存在或无法表达。近似替代应由用户确认；无可靠映射时明确标记不兼容。

### 15.4 Block Visual System：世界与结构共享视觉能力，不共享数据模型

结构编辑器需要显示目标历史版本真实的方块外观。MCWorldAgent 的 Three.js 方块视觉管线可以向 Structure Workspace 提供共享能力：

- 纹理资源加载、Terrain Atlas 与 UV 映射。
- 方块几何、朝向和 Metadata 对应的外观。
- 草、树叶等版本化 Tint。
- 材质、实例化绘制和渲染批次。
- 方块图标/预览图生成。

但 World Workspace 与 Structure Workspace 仍使用各自的数据 Provider：World 使用 Chunk 数据，Structure 使用独立结构场景。共享的是 Block Visual API / Renderer Backend，而不是 Chunk Manager、场景数据或编辑历史。

BuilderMCP 的现代 Resource Pack / Block Model Resolver 可作为接口职责拆分和处理流程参考，但不能直接替代历史版本渲染器。历史版本的方块几何、纹理选择和渲染规则可能写在 Java 类或专用渲染逻辑中。

### 15.5 BuilderMCP 对 MCWorldAgent 的反向借鉴范围

反向借鉴范围明确限定为两类：

1. **贴图与方块视觉呈现的实现参考**：参考其 Three.js 材质、纹理组织、UV 和模型预览相关思路；实际方块定义、纹理来源和历史版本渲染规则仍由 MCWorldAgent 提供。
2. **方块栏 UI 排版与交互设计参考**：参考方块图标网格、分类、搜索、选择状态和侧边栏布局等界面设计。方块栏内容来自目标版本 Block Catalog，图标由 MCWorldAgent 的视觉系统生成。

不将 BuilderMCP 的 BuildScene、ChangeSet、Undo/Redo、Render Buckets、MCP 服务或现代方块状态系统视为 MCWorldAgent 必须复用的结构编辑核心。Structure Workspace 的数据模型和编辑能力由 MCWorldAgent 自己设计。

### 15.6 BuilderMCP 编辑器工具盘点与借鉴价值

根据 BuilderMCP 对外工具定义与编辑器工作流，可将值得研究的工具归为以下几组。下表表达的是功能参考价值，不表示 MCWorldAgent 已决定实现，也不表示所有 MCP 工具都必须以相同形式暴露为 GUI 按钮。

| 工具/能力 | 主要行为 | 对 Structure Workspace 的参考价值 |
|---|---|---|
| 方块画笔 / 单块放置 | 选择方块并在视口放置 | 基础编辑能力；需要明确放置面、目标坐标和连续绘制行为 |
| 方块吸管 | 从已有方块吸取当前方块类型/状态 | 高；减少反复打开方块栏的操作 |
| 方块栏搜索与分类 | 按名称或 ID 查找方块，浏览分类 | 高；需由目标版本 Catalog 驱动，不能固定使用现代方块清单 |
| 单块属性检查 | 查看方块状态及附加数据 | 高；历史版本应显示真实可用的 ID / Metadata，而非伪造现代属性面板 |
| 选取 / 框选 | 选择单块或长方体区域 | 基础能力；应明确选区边界、包含规则和多选修饰键 |
| 区域填充 | 对两角点定义的长方体填充方块，可支持空心外壳 | 高；可将一次批量操作作为单个 Undo 事务 |
| 区域移除 | 删除指定范围内的方块 | 高；需提供预览或确认，避免误删大范围内容 |
| 复制 / 粘贴 | 复制选区并在指定原点粘贴 | 很高；粘贴前预览，确认后一次提交；空白单元是否覆盖目标需明确 |
| 选区变换 | 移动、绕 Y 轴旋转、调整尺寸 | 很高；旋转/镜像还需转换朝向相关 Metadata，不能只变换坐标 |
| Undo / Redo | 撤销和重做编辑操作 | 基础能力；结构工作区独立维护编辑历史 |
| 项目新建 / 打开 / 保存 | 独立结构项目和多文件工作流 | 高；支持多个结构标签、未保存状态提示和格式选择 |
| 摄像机预设 | 透视/正交投影及顶/前/侧/等轴测视角 | 高；正交视图对建筑布局和对齐尤其有用 |
| 截图 / 透明背景导出 | 按当前相机导出视口图像或透明结构图 | 中高；适合结构预览、文档和分享，不应与结构文件导出混为一谈 |
| 编辑录制 / Replay | 记录连续方块编辑并导出过程视频 | 中；可作为演示或构建过程记录，不是结构数据核心能力 |
| 资源包导入 | 将资源包加入全局资源库并更新方块目录 | 对现代资源包有参考价值；历史版本应使用 JAR 原生资源提取和版本专属 Provider |
| 结构导入 / 导出 | 在 NBT、Litematica 等格式间交换 | 高；但格式支持范围必须与目标历史版本的实际表达能力分开声明 |

#### 15.6.1 优先值得借鉴的交互组合

- **画笔 + 吸管 + 方块栏**：形成连续的“选择—放置—取样—再放置”工作流。
- **框选 + 填充/移除**：将空间范围操作变成清晰、可预期的批量编辑。
- **复制 + 粘贴预览 + 变换**：结构复用的核心工作流；变换结果先显示 Ghost Preview，再确认写入结构场景。
- **属性检查器**：根据当前版本动态呈现方块真实支持的属性和 Metadata。
- **正交相机预设**：配合顶视、前视和侧视操作，提高精确搭建效率。
- **Undo/Redo**：批量填充、粘贴和变换应尽可能作为单一可撤销事务。

### 15.7 Structure Placement：结构进入世界的事务边界

结构放置应有独立的提交流程：

1. 选择结构及其版本/格式来源。
2. 选择目标世界版本，运行 Block Compatibility Resolver。
3. 设置结构锚点、目标世界坐标和变换（平移、旋转、镜像）。
4. 预览目标位置、边界、已有方块覆盖关系和不兼容方块。
5. 用户确认后，生成目标版本原生方块修改集合。
6. 交给 World Workspace / Chunk Manager 提交。
7. 世界侧将本次结构放置记录为一个事务，支持整体 Undo；结构工作区之前的多步编辑历史不应复制到世界历史中。

需要进一步研究目标版本放置后哪些派生数据需要重算或触发更新，例如 Lighting、Heightmap、邻接方块更新及特殊方块行为。不同历史版本能力不同，不能照搬现代版本处理顺序。

### 15.8 许可证与源码复用边界

BuilderMCP 仓库标注 AGPL-3.0，MCWorldAgent 当前项目许可为 GPL-3.0。GPLv3 与 AGPLv3 组合时需要认真处理整体许可义务；AGPLv3 还包含网络交互场景下的源码提供要求。若 MCWorldAgent 希望保持现有 GPL-3.0 定位，当前更稳妥的方向是参考公开行为、UI 设计和架构思路并独立实现，避免直接复制 BuilderMCP 源码或将其模块链接进应用。若未来考虑直接复用代码，应先逐文件核对许可证、版权声明和依赖许可证，并评估整体分发及网络服务义务。

### 15.9 当前讨论结论与未决事项

**已明确的设计边界：**

- Structure Workspace 是独立工作区，不强行融合 Chunk 操作。
- 结构编辑完成后，通过结构文件/内部结构数据进入 Placement 流程，再写入目标世界。
- 目标版本 Block Registry / Catalog 是结构兼容性和方块栏内容的基础。
- Minecraft JAR 可作为方块原生定义和纹理资源的主要提取来源；优先静态分析，不要求启动完整 Client。
- MCWorldAgent 的 Three.js Block Visual System 可同时服务世界和结构视图。
- 对 BuilderMCP 的反向借鉴仅限方块贴图/视觉呈现参考和方块栏 UI 排版设计，不引入其结构场景核心、编辑历史或 MCP 架构。
- BuilderMCP 编辑器工具可作为候选功能清单，优先研究画笔、吸管、方块栏、框选、填充、复制粘贴、变换、属性检查和 Undo/Redo。

**仍需研究或验证：**

- `inf-20100327` 方块 ID / Block 类定义的实际组织方式，以及 Scanner 的静态提取覆盖率。
- 不同历史版本的 Metadata 语义、朝向变换和特殊方块数据如何描述。
- 目标版本 JAR 中纹理资源的组织、Atlas 索引和方块顶面/侧面纹理选择规则。
- 结构格式在早期版本中的兼容范围，以及是否需要 MCWorldAgent 自有中间格式。
- 结构放置对 Lighting、Heightmap 和邻接更新的版本级要求。
- BuilderMCP 各编辑工具在 GUI 中的具体交互细节，哪些适合保留、简化或重新设计。

以上为架构讨论与候选能力，不代表已经纳入 MCWorldAgent 开发计划或已经实现。

### 15.10 参考项目

- BuilderMCP Repository：<https://github.com/IAFEnvoy/BuilderMCP>
- BuilderMCP README：<https://github.com/IAFEnvoy/BuilderMCP/blob/main/README.md>
- BuilderMCP Scene：<https://github.com/IAFEnvoy/BuilderMCP/blob/main/src/scene.js>
- BuilderMCP Viewport：<https://github.com/IAFEnvoy/BuilderMCP/blob/main/src/viewport.js>
- BuilderMCP Editor MCP handlers：<https://github.com/IAFEnvoy/BuilderMCP/blob/main/src/editor-mcp.js>
- BuilderMCP MCP tool definitions：<https://github.com/IAFEnvoy/BuilderMCP/blob/main/src/mcp-tools.json>
