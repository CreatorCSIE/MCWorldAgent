# Indev 战役 A 批——9 原始件静态调研（2026-12-09，取证批零代码零改表）

> 范围=in-20100206-2103/0207-1101/0207-1703/0212-1210/0212-1622/0213/0214/0218-0016/0219（0223 另案=其 verscan §10-11）。高仿 4 件见文末 §C。
> 方法=全 jar `javap -p -s` 转储（`%TEMP%\mcaut\indevA\<id>\javap-all.txt`）+ 关键类 `javap -c`（ldc 配对）+ 有树件 client.tiny 对榫。**戒律 2.2-5：每件字母独立重推，禁借表**——本报告即各件终表候选，入 registry 走实现批 B5。
> 真实性三点组=本地 SHA1 实算+MOJANG_C.SF/DSA 签名在位+class 计数（索引行无 SHA1 列，0223 先例=姊妹仓案卷表对榫；本批姊妹仓无记录件以三点组留档）。

## 0. 带系判决（本批核心发现）

Indev 九件分**三个字母代际**，断代点清晰：

| 维 | Band I（0206/0207×3） | Band II（0212~0214×4） | Band III（0218/0219） | 0223（另案） |
|---|---|---|---|---|
| World | **`a.a.f`** | `a.a.g` | `a.a.g` | `a.a.g` |
| EntityMap | `p`→`a.a.g` | `r`→`a.a.i` | `r`→`a.a.i` | `r`→`a.a.i` |
| Entity 包 | **`a.b`**（item 包=`a.c`） | `a.c` | `a.c` | `a.c`（顶层包重构） |
| Entity/Living/Player | `a.b.a`/`a.b.c`/`a.b.e.a` | `a.c.a`/`a.c.c`/`a.c.e.a` | `a.c.a`/`a.c.c`/`a.c.e.a` | `a.c.b`/`a.c.e`/`a.c.e.a` |
| ItemStack | **`a.c.j`** | `a.b.k` | `a.b.k` | `a.b.k` |
| Block | **`a.a.b.s`** | `a.a.b.v` | v→**x**（0219） | `a.a.b.x` |
| GuiIngame | `c.l` | `c.l` | `c.l`→**m**（0219） | `c.l` |
| Entity pos/mot/yaw | `g/h/i`,`j/k/l`,`m/n` | 同 | 同 | `h/i/j`,`k/l/m`,`n/o` |
| health | `U` | `V` | `W` | `W` |
| setEntityDead | `j()V` 实例 | `k()V` 实例 | `k()V` 实例 | `k()V` 实例 |
| worldTime | `J:I`（**无 24000 回绕**） | `D:I` | `D:I` | `D:I`（24000 回绕） |
| difficulty/survival | `A:I`/`x:Z`（默认 true） | `E:I`/`z:Z` | `E:I`/`z:Z` | `E:I`/`z:Z` |
| armor 物品面（ItemArmor+配方+渲染层） | **无** | **0212-1210/1622 入带**（ItemArmor=`a.b.j`、RecipesArmor=`a.b.a.a`、`/armor/`+chain/diamond/gold/iron 图层实证）；0213/0214 类在而渲染串回归消失（留档） | 在（0218 重编译件在位） | 在 |
| armor 库存腿（独立数组） | **无** | **无**（main=a/cur=b，单 40 槽数组） | **0218 入带**（36+armor=b 数组+player 回指 d） | 有 |
| Furnace TE | **无** | **无** | **0219 引入**（0218 无） | 有 |
| entitylist 主表 | **`e` 平表** | **`e` 平表**（翻案见 §A2） | **`e` 平表** | 「e=scratch/grid 主表」⚠️ 活体复验门 |

**跨带恒定面**（九件独立实证同形，非借表）：h:J=**createTime**（NBT 实键=`"CreatedOn"`——0223 文档所写 "createTime" 是 tiny 可读名非键面，实现批钉 0223 须以本 jar `-c` ldc 复核键串）；无持久种子字段；单流 LevelGenerator=`a.a.c.a`+`private Random i`+generate=`a(String,III)→World`+岛型旗标 a/b/c:Z（0223 的 a/b/c 三方法=带后新貌）+generateLevel=`a(IIII)V` 零 Random 消费腿（§10.4 捕获/劫持协议全带适用）；Minecraft=`client.d`（theWorld=d/thePlayer=f/runTick=`f()V`/setLevel=`a(World字母随带)V`，无 static main=major 49）；setBlock 对=`b(IIII)Z`/`a(IIII)Z`、getMeta=`(III)B`、setMetaSilent=`f(IIII)V`、light6=`c(IIII)V`、teAdd=`a(IIILTE)V`；ItemStack a=Count/c=id/d=Damage（ldc 双向）；Block 注册表=`static <Block>[] c`；`.mclevel` 命中=GuiLoadLevel `client.c.e`+FilenameFilter `client.c.q`；根 tag=`"MinecraftLevel"`；LevelLoader=`net.minecraft.a.a.a` save=`a(World,OutputStream)V`/load=`a(InputStream)World`（钩位判决 0223 §11 全带同形）；同名双接口陷阱（顶层 `a.b`=IProgressUpdate vs `net.minecraft.a.b`=IInventory）九件全在位。

## A1. Band I（0206-2103 / 0207-1101 / 0207-1703）

对榫基座：0207-1101 vs 0206 类文件 MD5 全量比对仅 22 类 DIFF（Entity/EntityMap/ItemStack/LevelLoader/LevelGenerator/Chest/InventoryPlayer/EntityLiving/GuiIngame 字节同形=直接证据）；1703 vs 1101 270/287 同形。SHA1：2103=`049b002c`、1101=`054e3d3f`（姊妹仓 anti-piracy 表 L215 直对榫✓）、1703=`fa8525be`。

Band I 独有面（相对 Band II）：
- World=`a.a.f`；getBlockId=**`c(III)I`**（0212+ 为 a）；teGet=**`k(III)`**/teRemove=**`j(III)V`**（0212+ 为 j/i）；player=**`w`**、observers=**`D`**、grow=**`i(III)Z`**、pathFinder=`z`。
- Entity pos=`g/h/i`、width=`v`/height=`w`、box=`q`、heartsLife=`K`、moveEntity=`c(FFF)V`；EntityLiving health=**`U`**、hurtTime=W/maxHurtTime=X/deathTime=Z/texture=T。
- EntityMap=`a.a.g`（本带 g=EntityMap，非 World——0223 陷阱同款反向）；主表=**`e` 平表**（ctor 预建+insert/remove/updateEntities 消费腿实证），`h`=查询 scratch，`d`=grid 桶（仅 private 查询辅助）。
- Chest=`a.a.b.a.b` stacks=`a`（[36] 分配/27 有效，ldc "Items"/"Slot"/"Chest"）；TE 基类**无坐标字段**。
- worldTime=`J:I` 全带 **sipush 24000 零命中**（无回绕=昼夜钟不循环，断代特征）；survival `x:Z` 构造默认 **true**。
- spawn 白名单 8 种（Pig/Sheep/Creeper/Skeleton/Spider/Zombie/Giant/Item）**无 Painting**（Painting 入带在 0212+ 窗）；TE id 仅 "Chest"。
- 0207-1703 无树：DIFF 件（World/Minecraft/Block/client.a.e）本件 javap -c 全实证重钉，余迁移=同件字节证据。

## A2. Band II（0212-1210 / 0212-1622 / 0213 / 0214）

SHA1：1210=`5275aaf6`、1622=`f1ae7e37`、0213=`e6bb9306`、0214=`dcbe38d0`。树=20100212-1/20100212-2/20100213/无。

- 1210↔1622：**op 面逐签名全等**（唯一差=Minecraft 插 `M:MinecraftApplet` 致尾段顺移）——两表可同形但禁并钉（各绑各 SHA1）。
- 0213=**带内断代点**（vs 1622）：World 尾字段大顺移（lightBrightnessTable=F/tickList=G/rand=H/randId=I/updateLCG=J/playTime=K…，`F:I=200`/`N:I=24000` 两常量剥除）；无参法族整体顺移（**同字母异语义陷阱**：`c()V`=updateLighting(0212)→updateEntities(0213)、`b()V`=updateEntities→findSpawn、`k()V`=findSpawn→setLevel）；Entity 加 `b_()V` onEntityUpdate/`f_()Z` canBeCollidedWith；LevelGenerator 新增 `c()V`=lavaGen、growGrassOnDirt 转 static。
- 0214≈0213（仅 World 剥死法 `private void l()V`）。
- **主表判决翻案（本批终审，2026-12-09）**：band2 初判「e/h=scratch、主表=d grid」**推翻**——javap -c 逐方法消费腿实锤：`a(Entity)V` insert→e、`b(Entity)V` remove→e、`a()V` updateEntities→e×3、查询族→h（clear+return scratch）、`d` grid 仅 private 查询辅助。**e=平表主表**，与 Band I/III 一致。
- 缺位：furnace/getBlockId byte 形/F3 面（同 Band I）；**armor 双相拆分（2026-12-09 用户纠错终审）**：物品面 1210/1622 **在位**（ItemArmor=`a.b.j` 16 件 42..57 全注册（leather/chain/steel/diamond/gold 系，`Item.a` 注册腿树证）、RecipesArmor=`a.b.a.a`、护甲渲染 pass 类=`client.a.a.g`（tiny 名 RenderSpider=化石误标，体=ModelBiped 双层+`/armor/` 四系串））；库存独立数组腿缺（单 40 槽数组，main=a/cur=b）。**盔甲位存盘判决（终审）**：0212~0214 GUI 四甲位=**主数组尾槽 36-39**（GuiInventory 树证 `getSizeInventory()-1-i2` 寻址），EntityPlayerSP 存盘循环**全 40 槽**入 `"Inventory"` 列表（Slot 字节）——**盔甲在 0212 时代就存 mclevel**，非不存；0218+ 改独立 armorInventory[4] 仍写同列表 **Slot=i+100 偏移**（树 L59-63 实锤），全 Indev 无 "Armor" 独立键。inv op 含义：Band II 读写甲=main[36..39]，Band III 起=第二数组。0213/0214：ItemArmor 类在（同字母 a.b.j）但 `/armor/` 渲染串全 jar 归零=渲染腿回归缺位（留档不判 bug）。

## A3. Band III（0218-0016 / 0219）

SHA1：0016=`2ba9e9a2`、0219=`af3d7f95`。树=20100218（tiny 十五类零冲突）/无（0219）。

- 0218：World=`a.a.g` 全 op 方法字母=0212 带（a(III)I/b(IIII)Z/e(III)B/f(IIII)V/j/a(IIIL)/i/c(IIII)V/D/E/z/r）；**armor 首次入带**（main=a/armor=b/cur=c）；TE 基类仍无坐标、**furnace 仍缺位**（TE 包仅基+chest，LevelLoader ldc 仅 "Chest"，EntityPlayer 无 displayGUIFurnace）；Block=`a.a.b.v`。
- 0219=**TE 断代件**：**TileEntityFurnace=`a.a.b.a.b`**（e=ItemStack[5]、**teBurn=`f`/teCook=`h`/currentItemBurn=`g`**，ldc "BurnTime"/"CookTime"/"Lit:" 双向实锤）；**TE 字母对调**：Chest=`a.a.b.a.c` stacks=`e`（0218 的 b=chest→0219 的 b=furnace）；TE 基类**新增坐标腿**（a=World/b/c/d=I + `d()V` update）；World 新增 **`H`=tileEntities tick 列表**（teAdd 增表/c()V 遍历 update——furnace 上 tick 伴生），私有段后移（rand H→I…）；**Block=`a.a.b.x`**、**GuiIngame=`client.c.m`**（c.l=GuiOptions——0223 的 c.l=GuiIngame 又搬回，字母回环陷阱实锤）；EntityPlayer 新增 displayGUIFurnace=`a(La/a/b/a/b;)V`；怪癖留档：furnace `b()String` ldc 返回 "Chest"（Notch 复制粘贴）。
- 主表同 Band I/II：e 平表、h=scratch。
- 0219→0223 漂移注：顶层包重构窗（Entity a.c.a→a.c.b、pos g/h/i→h/i/j、chest e→c 位、iframes K→L）；**0223「e=scratch/grid 主表」判决与本带分叉——实现批活体窗必验 0223 EntityMap 消费腿**（戒律 2.2-7）。

## B. capability 三态增量（九件汇总，对既有 registry 无 in-201002xx 表=全新候选面）

- **九件共同不存在**（结构性，op 响亮 UNSUPPORTED）：randSeed 持久字段、furnace 面（0218 及以前）、armor **库存数组**腿（0214 及以前——注意 armor **物品**面 0212-1210 已入带：ItemArmor=`a.b.j`+RecipesArmor+渲染层，装备存储走 40 槽主数组时代形态，两码事）、F3 调试列、biome/weather/xp/effect/hunger/sleep、EntityList 静态表、genscatter、getBlockId byte 形（全带无 `(III)B` 读 id 形——0223 的 d(III)B=光值，getblock 走 int 形）。
- **九件共同可钉**：place/dig/getblock/getblocks/fill/replace（a/b(IIII)Z+e(III)B 组）、setspawn（i/j/k）、inv 读面（Band III 全+Band I/II 主槽）、getmeta/setmeta（e/f 组）、save/load（LevelLoader a.a.a 签名对）、getinfo 腿（TimeOfDay/CreatedOn/D/E）、entitylist（**e 平表直读**——Band I~III 全带，非 0223 网格路）、seed 捕获/劫持（generate ENTRY 单钩，§10.4 协议全带适用）、tp/setmotion（b(FFFFF)V float 五参+j/k/l mot）、sethealth（health 字母随带 U/V/W）、spawn（a(Entity)V+八/九种白名单）、explode（a(Entity,FFFF)V float 档）、playsound（a(FFFLString;FF)V 系）。
- **档位差留档**：worldTime 无回绕（Band I）vs 24000 回绕（0223）——settime 语义窗注记；survival 默认 true（Band I x:Z）。

## C. 高仿四件（in-20100206-2034 / 0207-1647 / 0211-2327 / 0218-0011）

SHA1：2034=`984b6c35`、1647=`c3bbbf19`、2327=`9d11660f`（本地落名 `in-20100211.jar`=索引 L224 备注别名，同 1414 先例）、0011=`9e4dc0b5`。四件均无 MOJANG 签名（高仿相）。

**母本归属判决（类级 MD5 全量比对+签名 diff+体差，全部实锤）**：

| 高仿件 | 母本 | 差面 | 功能回退/地雷 |
|---|---|---|---|
| 0206-2034 | **0206-2103**（`javap-all` MD5 逐字节同，唯一候选即终判） | 仅 1 类 `client.a.a.b`(RenderArrow)：`invokestatic a/a.a(F)F`→`a/a.n(F)F` | ⚠️ 悬空引用——本件 `a.a` 无 `n` 方法（0223/0327 邻件亦无）=箭入屏 NoSuchMethodError。**改判（2026-12-09，用户供 wiki 案面）**：真 2034=丢失构建（wiki「currently lost / Client not archived」），其历史 bug 记录恰=**"Arrows crash the game"**（IRC 引文[5] Notch 亲述；Fixes 段仅「Mobs walking backwards」）——重建件此差=**按修复前 2034 形态还原/构建期字母失配**，非「跨家族 mod 注入」；重建件箭崩与历史 bug 同果不同机制（原崩栈未知）。地雷标注保留（高仿引用纪律不变） |
| 0207-1647 | **0207-1703**（旁证：同带 1101 差 17 类→排除） | 仅 1 类 `a.a.b.ae`(BlockStep, JDK8 重编译带 SourceFile) | ctor 尾部剥 `sipush 255; d(I)` 光不透明腿+交互方法体改写 |
| 0211-2327 | **0212-1210**（四选一差面梯度 10/28/61/67 终判；1622/0213/0214 含更多 Item/配方类排除） | **10 类 major=52 重编译**（World/LevelLoader/LightEngine/BlockGrass/CraftingManager/Recipes/Item/RenderEngine/renderer×2） | Item 实例 41 vs 59（剥 0212-12 新增物品）、配方表收缩、BlockGrass 剥 5 个 World 交互 override、LevelLoader save/load 加 `throws IOException`（唯一签名级差）、World 新增 static `updatesPerNight/updatesCountPer` 可读名残留（高仿编译铁证） |
| 0218-0011 | **0218-0016** | 仅 4 类 major=52 重编译（Minecraft/GameSettings/RenderEngine/renderer） | GameSettings 剥 `v`=thirdPersonView（0011 比 0016 早 5 分钟构建=按早期形态重建）；世界/实体/存档腿逐字节全同 |

**槽表**：四件字母差集=∅ vs 各自母本（Band I 形制=2034/1647：World `a.a.f`/Entity `a.b.a`/ItemStack `a.c.j`/Block `a.a.b.s`/getBlockId `c(III)I`/health `U`；Band II/III 形制=2327/0011：World `a.a.g`/Entity `a.c.a`/getBlockId `a(III)I`/getMeta `e(III)B`&15）。**终审更正（2026-12-09）**：取证初报「主表=d grid/e=scratch」行**驳回**——四件 EntityMap 类均不在重编译差集内（与母本字节同形），主表判决随母本=**`e` 平表**（insert/remove/updateEntities 消费腿实证，见 §A2 终审）。

**横断三态**：四件存档面同判——根 `MinecraftLevel`+About/Map/Environment/Entities/TileEntities 子根、**无 Seed/Time/Difficulty 持久键**（randSeedF=不存在；settime 落盘腿不适用；getinfo 种子腿=运行时条件，单流 ENTRY 协议同 §10.4）；furnace TE 四件全缺位（getfurnace/setfurnace=不存在）；armor 仅 0011 有（母本 0218 带）；spawn 白名单 8 种无 Painting；`.mclevel` 命中件+LevelLoader save/load 签名全在位（钩位判决 §11 同形适用）。**引用纪律**：高仿件行为不保证与原始一致——2034 箭雷/2327 物品收缩必须显式标注后方可入行为结论。

## D. 实现批（B 路线）输入清单

1. 九件+高仿四件各建 registry 表（每件绑各自 SHA1，禁并表——1210/1622 同形亦分开）；Band I 表新增槽组形制（`a.a.f` 系字母）与 Band II/III 不同构。
2. hooks 面：SAVE/load 钩位 LevelLoader=`a.a.a` 全 13 件同字母（本批实证）；RUN_TICK=`client.d.f()V` 全件同形。
3. 活体窗必验点：①0223 EntityMap 主表判决（本批三带全判 e=平表，0223「grid 主表」孤立=复核门）②Band I worldTime 无回绕的 settime 语义③2034 箭实体渲染地雷（高仿件活测前置风险，预期崩=正常判决）④CreatedOn 键串 B5 转写（勿写 createTime）。

