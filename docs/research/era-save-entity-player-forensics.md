# era 外挂 SAVE 统一批取证（0227~0325 存档格式统一前置）

- 日期：2026-12-03（L-48j 取证批）；性质：纯取证，零代码零表改动。
- 目标：为"chunk dat 随块存 `Entities`/`TileEntities`（键形对齐 0415 原生）+ level.dat `Data.Player` 全键落盘（键形对齐 0223）"的统一实现钉键形、断代、钩点。
- 证据源：可读树 `E:\4k\github-projects\minecraft-verification-analysis\src-minecraft\src-minecraft-{indev-20100223,infdev-20100413,infdev-20100415,infdev-20100327}`（行号锚）；实 jar `%APPDATA%\.betacraft\versions\inf-2010{0227-1433,0313,0316,0320,0321,0325-1640}.jar`（javap 锚）；本仓 `java/agent/registry/fingerprints/inf-20100{227,313,316,320,321,325}.json`、`HookTargets.java`、账本 `docs/compatibility/verscan/inf-20100618.md` §25-27。
- 纪律执行：树证与实 jar 双对；构造器面一律以 javap 实物为准（RetroMCP patch 陷阱=§25 树高估实锤先例）。

---

## 腿① 0413/0415 树 → chunk dat 键形表（Entities/TileEntities 原生模板）

### 1.1 chunk dat 根结构

- 外层：`ChunkProviderLoadOrGenerate`（0415 树 L93/L112）——chunk.dat 根 compound 下唯一键 **`Level`**（compound），内含全部键。与 0327 已知模板同位。
- `Level` compound 键序（0413 Chunk.writeChunkNBTData L263-302；0415 同文件同行号逐字同形）：

| 键 | 类型 | 证据 |
|---|---|---|
| xPos | Int | 0413 L264 |
| zPos | Int | L265 |
| LastUpdate | Long | L266 |
| Blocks | ByteArray | L267 |
| Data | ByteArray(NibbleArray.data) | L268 |
| SkyLight | ByteArray | L269 |
| BlockLight | ByteArray | L270 |
| HeightMap | ByteArray | L271 |
| TerrainPopulated | Boolean | L272 |
| **Entities** | List<Compound> | L274-291（`entity5.addEntityID(tag)` 成功才入列） |
| **TileEntities** | List<Compound> | L292-302（`tileEntity.writeToNBT(tag)` 无条件入列） |

- 读腿：`readChunkNBTData` L305-355——Entities 逐 compound `EntityList.createEntityFromNBT`（null 跳过）；TileEntities 逐 compound `TileEntity.createAndLoadEntity` + 按 `xCoord-(xPosition<<4)` 归位 L346-349。
- **Entities 键断代**：0327 Chunk（树 L257/L284）**只有 TileEntities，无 Entities**；0413/0415 有 → `Entities` 随块存 = 0327~0413 之间新增面（0414 未查=缺证，不影响模板选取）。
- `hasEntities`（0413 L38/L273-286）是渲染脏标记，**不落盘**——MCA 注入实体后需自行置位或等效触发存盘（chunk `needsSaving(saveEntities)` L482-487 门）。

### 1.2 Entity 基类键形（0413 Entity.java L466-529；0415 Entity.java L478-492 同形）

`addEntityID`（L466-475）：`!isDead && EntityList.getEntityString(this)!=null` → `setString("id", 名)` + `writeToNBT`。

| 键 | 类型 | 值 | 证据 |
|---|---|---|---|
| id | String | EntityList 注册名 | 0413 L469 |
| Pos | List<**Double**> | x,y,z | L478（newDoubleNBTList(double[])） |
| Motion | List<**Double**> | mx,my,mz | L479 |
| Rotation | List<**Float**> | yaw,pitch（2 元素） | L480-489 |
| FallDistance | Float | fallDistance | L490 |
| Fire | Short | fire | L491 |
| Air | Short | air | L492 |

- **基类无 onGround/Score**（0415 Entity L39 `onGround` 字段存在但**不写盘**——全文件 grep 无 `"onGround"` set 命中）。读腿 L496-513 逐键 getTagList+cast NBTTagDouble/NBTTagFloat。
- EntityLiving 增量（0415 EntityLiving L310-315）：**Health/HurtTime/DeathTime/AttackTime 全 Short**（0413 同形，L317 读腿 getShort）。

### 1.3 叶类增量键（0415）

| 类 | 键（类型） | 证据 |
|---|---|---|
| EntityArrow（`game/entity/projectile/`） | xTile/yTile/zTile Short；inTile/shake/inGround Byte | L189-195；读腿 L198-204（inTile/shake `&255`） |
| EntityItem（`game/entity/misc/`） | Health Short（写 `(byte)` 强转截断）；Age Short；Item **Compound**（ItemStack 内嵌） | L161-165；**无 PickupDelay**（N 字段不落盘） |
| EntityPainting | Dir Byte；Motive String；TileX/TileY/TileZ **Integer** | L202-208；读腿 L210-215 |
| EntityPlayer | **零增量**（writeEntityToNBT=纯 super 直通） | L155-157 |
| EntityPlayerSP | Score **Integer**；Inventory List<Compound>（Slot Byte 主 0-35/甲 100-103 + ItemStack 三键） | client/player/EntityPlayerSP L53-79；读腿 L81-98 |
| ItemStack（Inventory 条目内嵌） | id **Short**；Count Byte；Damage Short | game/item/ItemStack L62-66 |

### 1.4 EntityList 注册表（0413 EntityList L55-69，13 项逐字）

`Arrow/Item/Painting/Mob/Monster/Creeper/Skeleton/Spider/Giant/Zombie/Pig/Sheep/PrimedTnt`（类=EntityArrow/EntityItem/EntityPainting/EntityLiving/EntityMonster/EntityCreeper/EntitySkeleton/EntitySpider/EntityGiant/EntityZombie/EntityPig/EntitySheep/EntityTNT）。

- 工厂腿 L36：`class3.getConstructor(World.class).newInstance(world)`——**读盘复活硬依赖 `(World)V` public 构造器**（MCA 补构造钩点的存在理由）。
- 改名波已在 0413 生效：EntityMob→**EntityMonster**、GiantZombie→**Giant**、TNTPrimed→**TNT**（串值 `Monster/Giant/PrimedTnt`）。
- 注意 **"Mob" 串挂 EntityLiving**（L59）——命名化石（账本 §26 补记② 0607 互证）；玩家无注册串（走 level.dat Player 通道）。

### 1.5 TileEntities 键形（0415）

- 基类 TileEntity（L29-34）：**id String（注册名）+ x/y/z 全 Integer**；工厂 `createAndLoadEntity` L45=`class2.newInstance()`（**无参构造**，TE 补构造免 World 参）。
- 注册表（L60-63）仅 **Furnace、Chest** 两项；**TileEntitySign 在 0415 不存在**（Glob 全树无此文件=缺证响亮：Sign TE 更晚代才入 tileentity 包，0415 告示牌无 TE 数据）。
- TileEntityFurnace（L78-93）：BurnTime Short、CookTime Short、Items List<Compound>{Slot Byte + ItemStack 三键}；读腿 L59-73。
- TileEntityChest（L67-80）：Items List<Compound>{Slot Byte + ItemStack 三键}（无其它键）。

---

## 腿② 0223 树 → Player 全键表 + 与 0415 差异

### 2.1 0223 Entity 基类键形（indev-20100223 Entity.java L482-531）

| 键 | 类型 | 证据 |
|---|---|---|
| id | String（`getEntityString()` **在 writeToNBT 体内写**，非 addEntityID 分离层） | L483-485 |
| Pos | List<**Float**>（newDoubleNBTList(float[])→NBTTagFloat，方法名骗人） | L486/L521-528 |
| Motion | List<**Float**> | L487 |
| Rotation | List<**Float**>（yaw/pitch 2 元素，与 Motion 同构造器） | L488 |
| FallDistance | Float | L489 |
| Fire / Air | Short | L490-491 |

- 读腿 L496-513：posX/Y/Z 直接 `NBTTagFloat.floatValue`——**0223 坐标全 float 世界**（double 断代在 0227 前夜；账本 §22③"pos=double 六件全同"指 0227 起实 jar 字段，0223 树字段 float，两账不冲突：0223 树 posX=double 字段但 NBT 写 float——见 L486 `new float[]{this.posX,...}` 强转）。

### 2.2 0223 继承链增量

| 类 | 键 | 证据 |
|---|---|---|
| EntityLiving | Health/HurtTime/DeathTime/AttackTime **全 Short**（与 0415 同） | EntityLiving L315-331；读腿 L324-326 有 `hasKey("Health")` 兜底 |
| EntityPlayer | 零增量 + **`getEntityString()=null`**（=不走通用实体存盘） | player/EntityPlayer L147-152 |
| EntityPlayerSP | **`getEntityString()="LocalPlayer"`**；Score **Integer**；Inventory List<Compound>{Slot Byte（主 0-35/甲 100+）+ ItemStack} | client/player/EntityPlayerSP L44-96 |
| ItemStack | id Short/Count Byte/Damage Short（与 0415 逐字同） | game/item/ItemStack L62-65 |

### 2.3 0223 玩家落盘腿归属（关键断代事实）

- **0223 无 level.dat+chunk .dat 分文件制**：`LevelLoader`（L200-217）把整世界写**单文件**根 compound **`MinecraftLevel`**{About{Author,Name,CreatedOn}, Map{Width,Length,Height,Blocks,Data,Spawn=List<NBTTagShort>×3}, Environment{CloudColor,SkyColor,FogColor,SkyBrightness,CloudHeight,SurroundingGround/WaterHeight,GroundType,WaterType,TimeOfDay}, **Entities**（顶层 List，L177-187 迭代 `world.entityMap.entities` 逐个 `writeToNBT`，空 compound 剔除）, **TileEntities**（L189-198：`{Pos:Integer 世界格索引}+TE 键`）}；GZIP 直写 L212-215。
- **玩家=Entities 列表里 id="LocalPlayer" 的普通条目**，**无独立 Player compound**；读腿 L53 `getTagList("Entities")` 回灌。
- 0223 EntityMap 有 **public `entities` List 活列表**（L178 直接迭代）——与 0227 的 `d:[List]` 死网格是两代形态。
- 0223 TE 基类 **writeToNBT/readFromNBT=空桩**（TileEntity L13-16，无 id/x/y/z！）——id 由叶类自写（Furnace L82 `setString("id","Furnace")`），坐标由外层 `Pos` Integer 承载。**与 0415 基类 id/x/y/z 三键形制完全不同代**。

### 2.4 0223 vs 0415 差异表（统一键形决策输入）

| 维度 | 0223 | 0413/0415 | 统一取向建议 |
|---|---|---|---|
| 存档容器 | 单文件 MinecraftLevel 根 | level.dat{Data}+每 chunk .dat{Level} | MCA era 外挂=0415 分文件制 |
| Entities 位置 | 顶层（单文件） | Level compound 内 | 取 0415（随块） |
| Pos 元素类型 | **NBTTagFloat** | **NBTTagDouble** | 取 0415 double；era 读侧需 float→double 宽化 |
| Motion 类型 | Float | Double | 同上 |
| id 写入层 | Entity.writeToNBT 体内 | Entity.addEntityID 分离 | 键形无差（同 compound 同键名） |
| Rotation | Float×2 | Float×2 | 恒同 |
| FallDistance/Fire/Air | Float/Short/Short | 同 | 恒同 |
| Living 四键 | Short×4 | Short×4 | 恒同 |
| 玩家通道 | Entities 内 LocalPlayer 条目 | level.dat `Data.Player` compound（World L150-153 `playerEntity.writeToNBT`；读腿 L109/L128-130 nbtCompoundPlayer 延迟回灌） | MCA 双写：Player compound（0415 形）+键内容对齐 |
| Score | Integer（SP 层） | Integer（SP 层，0415 EntityPlayerSP L55） | 恒同 |
| Inventory | List{Slot+id/Count/Damage} | 同 | 恒同 |
| TE 键形 | 外层 Pos Integer 索引+叶自写 id，基类空桩 | 基类 id/x/y/z（全局坐标） | 取 0415 形；era 外挂写 chunk .dat 用 0415 形即可被 0413+ 读腿消费 |
| TE 种类 | Furnace/Chest（无 Sign） | Furnace/Chest（无 Sign） | 恒同，Sign 两代皆无=勿造 |
| TerrainPopulated | 无此键 | Boolean | 取 0415 |

---

## 腿③ 六版实物面 + 自家表盘点

### 3.1 自家盘点（腿③a）

- 指纹 JSON：六件全在 `java/agent/registry/fingerprints/`（0227/0313/0316/0320/0321/0325.json；六件 status 全=live，0325 原 fingerprint 特例已于 2026-12-06 §90 补账批盖章转正）。
- `HookTargets.java`：**无 era 六版 TARGETS 数组**（最早 TARGETS_0327 L98）；era 六版钩面全走指纹 JSON `hooks` 段（RUN_TICK/LOAD_WORLD/HUD_RENDER/GUI_SCREEN/GUI_ACTION 五钩六件同形，字母随代）。
- **NEW_CTOR/GIANT_CTOR 覆盖**：GIANT_CTOR 七元组已钉 **0316/0320/0321/0325 四件**（desc 随 World 字母：0316=`(Lnet/minecraft/a/a/e;)V`、0320/0321=`(Lnet/minecraft/a/a/f;)V`、0325=`(Lnet/minecraft/a/a/g;)V`，superOwner 恒=`net/minecraft/a/c/a/e`）；**0227/0313 两件 JSON 无 GIANT_CTOR、无 spawnEntityM、无 setEntityDeadM** → spawn op 现语义=UNSUPPORTED 优雅降级（WorldOps L1166 `require("spawnEntityM")` 抛面）。
- 0327 硬编码表 GIANT_CTOR 首例=HookTargets L123-125（TARGETS_0327 内）。

### 3.2 六件实 jar javap 矩阵（腿③b，本批自证，与账本 §25 全对榫）

**Entity 基类 `net.minecraft.a.c.b` `<init>` 族**：六件均**仅 1 条** `public <init>(World)`（World 字母随代：0227/0316=e、0313/0320/0321=f、0325=g）。无 (World,DDD) 等旁形——基类构造器单形恒定。

**mob 七叶 `(World)V` 矩阵**（字母取六件指纹 mobs map：pig=a.c.b.c、sheep=a.c.b.b、spider=a.c.a.b、skeleton=a.c.a.c、creeper=a.c.a.d、zombie=a.c.a.f、giant=a.c.a.a）：

| 叶 | 0227 | 0313 | 0316 | 0320 | 0321 | 0325 |
|---|---|---|---|---|---|---|
| pig/sheep/spider/skeleton/creeper/zombie | **全剥** | **全剥** | 在位 | 在位 | 在位 | 在位 |
| giant `a.c.a.a` | **缺席** | **缺席** | **缺席** | **缺席** | **缺席** | **缺席**（0415+ 才回归，§25 修正二曲线维持） |

**四族可构造性复核（0227/0313 重点）**——本批点名钉字母：

| 类 | 字母 | 0227 实锤构造器 | 0313 | 0316 |
|---|---|---|---|---|
| EntityPainting | `a.c.a` | `public (World,III,I)` ✓（+private (World)） | ✓ | ✓ |
| EntityTNT | `a.c.c.a` | `public (World,FFF)` ✓ | ✓ | ✓ |
| EntityItem | `a.c.c.b` | `public (World,DDD,net.minecraft.a.b.k[ItemStack])` ✓ | ✓ | ✓ |
| EntityArrow | `a.c.d.a` | `public (World,EntityLiving[a.c.e])` ✓ | ✓ | ✓ |

→ 0227/0313 四族**全可构造**（与账本 §25"六件全在位"一致；ItemStack 字母=a.b.k）。基类腿同在位：`a.c.c`(Creature)、`a.c.a.e`(Monster)、`a.c.b.a`(Animal)、`a.c.e`(Living)、`a.c.e.a`(Player) 六件 `(World)V` 全中。

**六版 Entity 类字母→0413 id 命名表**（六件字母恒定 a.c.b 系，id 串取 0413 EntityList；0327~0420 改名波注记）：

| 0413 id | 0413 类名 | era 六件字母 | 备注 |
|---|---|---|---|
| Arrow | EntityArrow | a.c.d.a | |
| Item | EntityItem | a.c.c.b | |
| Painting | EntityPainting | a.c.a | |
| Mob（=Living 化石） | EntityLiving | a.c.e | 串挂 Living 层（§26 补记②） |
| Monster | EntityMonster | a.c.a.e | 0227~0316 原名 EntityMob |
| Creeper/Skeleton/Spider/Zombie | 同名 | a.c.a.d/c/b/f | |
| Giant | EntityGiant | a.c.a.a | 0227~0316 原名 EntityGiantZombie；构造器六件全缺 |
| Pig/Sheep | 同名 | a.c.b.c/b | |
| PrimedTnt | EntityTNT | a.c.c.a | 原名 EntityTNTPrimed |

### 3.3 0227/0313 World 侧实体可达集合（腿③c，本批实锤）

- 0227 `World(a.a.e)` 字段全表：实体相关仅 `public a.a.h a`（EntityMap）+ `public a.c.b b`（玩家）+ `private List j`（**TileEntity 集**——add/remove 腿参型=`a.a.b`=TE 基类实锤，非实体）。
- EntityMap（0227=a.a.h / 0313=a.a.g，同形）：`public int a,b,c`+`public List[] d`（网格）+`private List g`（查询 scratch：`clear→add→areturn` L0-17/397-400 实锤）。
- 全 jar 引用 `a.a.h` 的 8 类中，`h.d` 唯一消费者=`client.a.b` offset 87（renderEntities 扫格）；**`d` 网格写入方=0（含 EntityMap 自身，仅 ctor putfield 建空列表）**；`g` 仅内部 clear/add 结果复用。
- **判决：0227/0313 除 entityMap 死壳外无任何实体可达集合**——引擎侧实体源=仅玩家字段 `World.b`；agent 网格直塞（public List[] d）即为首个写入方（§25 方案②维持），无漏网源。

---

## 对统一键形的建议（实现批输入）

1. **Entities/TileEntities 键形取 0415 代**（=0413 同形）：Pos/Motion=List<Double>、Rotation=List<Float>、FallDistance Float、Fire/Air Short、id String 前置；叶类按 1.3 表逐类增量。era 六件引擎本体无读腿（§25：a.c.b read/writeToNBT 零命中），chunk .dat 里的 Entities/TileEntities 纯 MCA 外挂 schema——**用 0415 键形=前向兼容**（0413+ 原生读腿可直接消费 MCA 写的 era 存档 chunk，若未来做跨代迁移）。
2. **Player 键形取 0415 通道 + 0223 键内容**：落位=level.dat `Data.Player` compound（0415 World L150-153 形制，era 六件引擎不读=agent 自回灌）；键内容=基类六键+Living 四键+Score+Inventory（0223/0415 键名逐字相同，仅 Pos 元素类型分代）。**建议 Pos 写 Double**（0415 形），读侧双容（Float/Double 皆收，按 tagType 判别）。
3. **Pos 类型断代**：NBTTagFloat=仅 0223 单文件时代；0227 起（含 era 六件内存字段 double g/h/i）=NBTTagDouble。统一 schema 用 Double，0223 归档件读入时 float→double 宽化。
4. **需换算腿清单**：①0223 单文件→分文件结构映射（MinecraftLevel.Map.Blocks 256×64×256 全局数组→16×16×128 chunk 切块；Spawn List<Short>→SpawnX/Y/Z——0415 level.dat 用 Int SpawnX/Y/Z，账本 0618 L106 形）；②0223 TE `Pos` 全局索引→0415 x/y/z 绝对坐标展开；③0223 Entity 顶层列表→按 chunk 分桶（floor(posX/16)）。
5. **0227/0313 旁表钩点定稿**：插入=EntityMap.d 网格直塞（0227=a.a.h / 0313=a.a.g，public List[]，32³ 槽=世界坐标>>3）；tick=RUN_TICK 钩内调实体 `a_()V`（**绝非 j()=setEntityDead**，§25 修正三高危账维持）；渲染 0227 零注入（agent 入格即首写入方）、0313 需删双 ifnonnull 闸（记不承诺）。
6. **NEW_CTOR 需补钉表项**：
   - **0227/0313 两件补 GIANT_CTOR**（现 JSON 缺）：desc=`(Lnet/minecraft/a/a/e;)V`（0227）/`(Lnet/minecraft/a/a/f;)V`（0313），superOwner=`net/minecraft/a/c/a/e`（两件 Monster 构造健在，本批 javap 实锤）——否则两件 giant 连合成腿都没有。
   - **0227/0313 补六叶 mob NEW_CTOR**（pig/sheep/spider/skeleton/creeper/zombie，`(World)V` 被剥，委托父=`a.c.b.a`(Animal)/`a.c.a.e`(Monster)，两件基类构造本批实锤在位）+ width/height/heartsLife 手置 + giant h=200 手置（§19 量化锚）。
   - 两件补 spawnEntityM 无意义（World 无 `a(Entity)V` 被剥后残留=真缺 API），维持 UNSUPPORTED，走网格直塞腿。
7. **TileEntities 键形取 0415**（基类 id/x/y/z Integer + Furnace/Chest 内容键，见 1.5）；**Sign 两代皆无 TE，勿造**；TE 工厂 newInstance() 无参构造——0413+ 读腿兼容天然成立。
8. **缺证响亮清单**：①0414 Chunk 是否已有 Entities 键（未查，断代窗口 0327~0413 内）；②0223 叶 mob（Creeper 等）writeEntityToNBT 增量键（本批只钉 Player 链，叶类 NBT 面账本 §25 判"引擎无读腿"故不影响外挂）；③era 六件 level.dat 原生结构（引擎不产 level.dat，MCA 外挂自定 Data 壳=沿用 0327/0415 形，无实物可核）。

## 摘要判决

- 腿①：0413/0415 chunk dat 键形逐键钉死（Level{9 基础键+Entities+TileEntities}；Pos/Motion=Double、Rotation=Float；EntityList 13 项含 Monster/Giant/PrimedTnt 新名；TE 仅 Furnace/Chest）。
- 腿②：0223 玩家=单文件顶层 Entities 内 id="LocalPlayer" 条目，键名与 0415 全同、唯 Pos/Motion 为 Float；TE 键形两代不同构（外层 Pos 索引 vs 基类 x/y/z）。
- 腿③：六件 Entity 基类单形 `(World)V` 恒定；0227/0313 六叶+giant 全剥、四族（Item/Arrow/Painting/TNT）全可构造；giant 六件缺席曲线维持；0227/0313 World 侧除死网格+玩家字段外零实体源——本批 javap 自证与账本 §25 全对榫，无翻案。
- 意外发现：0227 EntityMap 查询法自带 scratch List `g`（clear→add→areturn），意味着**查询腿本身即"实体可见"的假象源**——agent 入格后 `a(Entity,AABB)` 与 renderEntities 双消费者同时复活，B 档方案零注入面再获一实锤。
