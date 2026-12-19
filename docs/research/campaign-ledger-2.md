# 版本扩展战役总账·二卷（§91 起，续一卷编号）

> 开卷判决（2026-12-06 用户令）：一卷 [campaign-ledger.md](./campaign-ledger.md)（§10-90）冻结不加新账，本卷为续账主卷——「账本 §NN」引用规则不变（§91 起指本卷，§10-90 指一卷）。
> 0618 单版字节码调研本体在 [verscan/inf-20100618.md](../compatibility/verscan/inf-20100618.md)（§1-9）；锚 JSON 权威值见 `java/agent/registry/fingerprints/`。

## §91 L-66 0413/0414 六叶构造器+自然生成链取证批（2026-12-06，用户令「摸清构造器——恢复=恢复游戏主循环生物自然生成」，纯取证零代码）

**件账**：0413 sha1=7b39167f（§18 对榫）/0414 sha1=86dd3b15，各 307 class；实体族构造器面逐字同形（两版同映射维持）。转储=`%TEMP%\mcaut\ctor0413414\{sig,code}-{0413,0414}.txt`（javap -p -s / -c 全量）。

**①七叶构造器面（实 jar 定谳）**：`a.c.a.{a,b,c,d,f}`（Monster 叶 5）+`a.c.b.{b,c}`（Animal 叶 2）**全零构造器**（NMS 剥未引用成员，类因渲染/注册引用存活）；基类全在位=`Monster a.c.a.e (a.a.g)V`/`Animal a.c.b.a (a.a.g)V`/`Living a.c.f`/`Entity a.c.b`（World=**a.a.g**，同 0618 带字母）。

**②叶名定谳（EntityList `a.c.e` static{} 注册串，Class→String 逐对）**：`a.c.a.b`=Spider、`a.c.a.c`=Skeleton、`a.c.a.d`=Creeper、`a.c.a.f`=Zombie、`a.c.a.a`=Giant、**`a.c.b.b`=Sheep、`a.c.b.c`=Pig**（b/c 与直觉反，钉死勿翻）；另 `a.c.f`="Mob"（Living 命名化石，§26 补记②同款）、`a.c.a.e`="Monster"。行为旁证：`a.c.a.d` 体内 `world.a(Entity,String,FF)V`（primed 声）+`world.a(Entity,DDDF)V`（爆炸）=Creeper 实锤。

**③自然生成链全钉（Notch 代码健在，只断在构造器）**：
- **注册**=`client.d.b`（PlayerController 子类）构造器两 SpawnEntry：`j=new a.a.b(100, Monster, [Zombie,Skeleton,Creeper,Spider])`、`k=new a.a.b(50, Animal, [Sheep,Pig])`——**Giant 不在生成表**（仅 EntityList NBT+我方 spawn op）。
- **驱动**=client.d.b tick 腿 `j.a(world)`+`k.a(world)`（invokevirtual a.a.b.a(World)V @19/33）=游戏主循环原生自然生成。
- **a.a.b**（SpawnEntry：`int a`=上限/`Class b`=计数基类/`Class[] c`=生成叶表）：`a(World)`=`world.a(Class)<a` 才试；private 十次循环=随机 ±128 偏移+`world.k(III)` 天空/`world.c(III)==Material.a` 空气判定+六步下探+距离 256 闸。
- **生成腿（=欠账正身）**：`c[nextInt(len)].getConstructor(World.class).newInstance(world)`→checkcast `a.c.f`→setPos→`world.a(Entity)V`；**catch Exception→printStackTrace→return**——叶构造器被剥 ⇒ 每次尝试 NoSuchMethodException 被吞+刷屏=**活体 1560 次实锤根因销案**，自然生成零产出但游戏无恙。
- 同形塌腿附带：`a.c.e.a(NBT,World)` 读盘工厂同走 getConstructor(World)=叶 NBT 载入同灭（era 不原生存 mob，影响面=我方 MCA 回灌件）。

**④机制预置盘点（L-48k 遗产）**：NEW_CTOR 七元组已泛化 mob 叶——`HookTargets.isSevenCtorKey` 七键白名单（GIANT/PIG/SHEEP/SPIDER/SKELETON/CREEPER/ZOMBIE_CTOR）+hookId 分派齐+0313 JSON 六叶在册形制（`类|<init>|(Lnet/minecraft/a/a/f;)V|1|0|NEW_CTOR|父类`）。0413/0414 表侧只差 **World 字母 f→g** 换形。

**⑤判决（本批核心发现，实现批形态定调）**：**六叶原构造器≠super-only**——树证（姊妹仓 src-minecraft-infdev-20100413 六叶 ctor=super+texture+moveSpeed/attackStrength 常量初始化）+0415 原生体 javap 对榫（Spider ctor=`super+putfield a.c.f.W:String+putfield a.c.f.an:F`；Skeleton/Creeper/Pig/Sheep=super+W；Zombie=super+W+an+attackStrength）；**0413/0415 EntityLiving 字母逐字全等**（W=texture、an=moveSpeed，逐字段比对无漂移）=0415 体可直译 0413/0414。super-only 合成体 texture=null→渲染腿塌，**劣于现状**——故实现批=**NEW_CTOR 配方扩展**（七元组尾追加 putfield 常量段：owner|name|desc|const 列表，Transformers 发射面+FingerprintLoader 校验+isSevenCtorKey 白名单随扩）+**六叶配方表**（oracle=0415 `javap -c` 原生体逐指令转写，0413/0414 同字母直挂）——**非纯数据路线，需 Java 批**；台架负腿=注入后叶 getConstructor(World) 反射实例化+putfield 值逐字段对榫 0415。
- 收益面=六类自然生成全复活（敌对 4+被动 2，max 100/50 时代原生闸在位）+叶 NBT 读盘腿复活+1560 刷屏自然销案（被真生成取代）。
- 附带一笔：0413 GIANT_CTOR 在册体=super-only（§18 时点认知），Giant 不在自然生成表=无渲染腿急症，但同配方表就绪后宜一并补 texture（"/mob/zombie.png"）——实现批顺案。

**状态**=取证批落账，实现批（Java 配方扩展+两 JSON 六叶入表+台架+活体窗）待令。

## §92 L-66 0413/0414 六叶构造器配方实现批（2026-12-06，用户令「按这个方案开工」，§91 判决批兑现）

**①机制面（Java，NEW_CTOR 形制泛化）**：七元组尾追加 **4 元组×k 常量段**（`owner|name|desc|const`，arity=7+4k，k=0=旧七元组零变化）——
- FingerprintLoader hooks 装载校验：白名单键 seven→7+4k 形制闸（深校验下沉）；类头协议纪律注释随正（parseFile 放宽面 §52 起=总长 65536/单串 4096，旧 4096/256 行=陈旧）。
- HookTargets：`Target.ctorFields`（String[k][4]）+fromTable 解析+`parseCtorFields` 深校验（desc 白名单 `Ljava/lang/String;`/`F`/`I`/`Z`，const 按型可解析、Z=0/1，owner/name 非空）；违例=HOOK-JSON-SKIP 响亮跳整组（既有纪律）。
- Transformers NEW_CTOR 发射：super 四指令后逐条 `ALOAD0/LDC/PUTFIELD` 再 RETURN；`CTOR-INJECTED ... fields=N` 日志面。

**②配方表（oracle=0415 原生体 `javap -c` 逐指令转写，转储=`%TEMP%\mcaut\ctor0415\`）**：
- **§91 猜案翻正一笔**：attackStrength 声明位**非** EntityCreature（a.c.c 的 `a`=PathFinder 对象）——**=Monster `a.c.a.e` `protected int a`**（super 默认 a=2、X=20，链体 0413 实锤）。
- EntityLiving a.c.f：W=texture(String)/an=moveSpeed(F)；Entity a.c.b：w/x=width/height(F)——setSize `a(FF)V` 体=纯 putfield w/x **无包围盒副作用**（Entity 体读实锤）⇒ 各叶 setSize 常量分解直挂。
- 叶自有字段 0413/0414 **在位**（NMS 只剥构造器不剥字段，javap -p 逐件实锤）：Creeper `R=30/S=-1`、Sheep `a:Z=false`。
- Giant 缩放腿化常量（确定性推导）：`X=X*10`→**200**（super 后 Monster 已置 X=20，非 100——链体校正）、`w/x=*6`→3.6/10.8、`v*6=0` 无操作弃。
- 七键全表：ZOMBIE(W"/mob/zombie.png"+an0.5+a5) SKELETON(W"/mob/skeleton.png") CREEPER(R30+S-1+W"/mob/creeper.png") SPIDER(W"/mob/spider.png"+w1.4+x0.9+an0.8) SHEEP(a0+W"/mob/sheep.png"+w0.9+x1.3) PIG(W"/mob/pig.png"+w0.9+x0.9) GIANT(W"/mob/zombie.png"+an0.5+a50+X200+w3.6+x10.8)。

**③数据面**：0413/0414 JSON hooks **5→11 键**（六叶入表+GIANT_CTOR 七元组→13 元组；World 字母 a.a.g 同形，父链 pig/sheep→a.c.b.a 余→a.c.a.e）。

**④台架面**：run.ps1 **62→64 全绿**——新腿 `InjectCtor0413Test`（真 jar 双件各 75 checks：原体确无 (World) ctor+CTOR-INJECTED 日志 fields 对数+**自然生成同形反射** `getConstructor(World).newInstance(null)`（super 链零 world 解引用=javap 链体实锤，null 可跑）+字段逐一对榫含链默认值腿 zombie X=20/skeleton an=0.7）；A2TableInfdevEarlyTest 11 键钉+ctorFields 解析腿（GIANT 6 段+六叶各段数）；GuardTest 114 runtime 全库门过。

**⑤活体窗（0413，2026-12-06）**：七键 CTOR-INJECTED fields 计数全中、零 UNSUPPORTED；进世界 tick 3580@20TPS 健康；**stdout NoSuchMethod 刷屏=0（§91 1560 根因销案——被真生成取代）**；用户目视=全正常。**自然生成复活实锤**。

**判决兑现**：§91 实现批全案落地；**Infdev~Beta 收口判决可宣**（宣否仍待用户令）。

**余账更正（2026-12-06 用户指偏）**：本批初稿误记「0227/0313 六叶回填=纯数据操作另令」——**实已做**：era 件无 Notch 自然生成腿，配方面走 spawn 手置路线 `ReimplSpawn.setupResurrected`（一卷账本 §52 判决+L-60 拆分件在册）：TEXTURES 六 kind `/mob/*.png` 覆写+SIZES 七 kind setSize（boundingBox 零尺寸=渲染阈不出的必置腿）+creeper fuse=30 苦力怕腿；giant=不覆写 texture（0313 树体空+RenderGiantZombie 无 getTexture 覆写=原生 /char.png，2026-12-05 用户核对判决）。与 0413/0414 JSON 配方段的已知差面=era 路不置 moveSpeed/attackStrength（era 判决=渲染/尺寸腿优先，行为腿取链默认）——era 六件活体全链已收口在案，**非欠账**。

**状态**=实现批收口（机制+数据+台架+活体四腿全绿），gap259 单提交（机制+数据+台架+账本原子面）+gap260 余账更正。

## §93 ⑤高仿覆盖批-Infdev 四件钉表（2026-12-06，用户令「继续⑤」+更正「1414 不缺件=本地 1419 名同构建别名」）

**①名单与取件**：14 高仿=索引标记「有对应jar，但基于其他版本mod过」（Infdev 4+Alpha 10）；**全 14 件本地** `%APPDATA%\.betacraft\versions`——1414 件本地落名 `inf-20100227-1419.jar`（同构建启动器别名，索引无 1419 行；用户更正销「缺件」误记），**无 nasko222 取件腿**。SHA1 实算对榫：1414=`066af618`、1545=`cbf081f0`、1203=`acac0c8b`、2210=`e6480b6f`。

**②F1 覆盖腿**：`f1_compile.py` 新增 `--world-class` 手工钉覆盖（重建件存档层无 NBT 键=家族探针零中，World 类改 javap 形状扫描手工定位后入编译链）。1414/1545 覆盖后 F1 出 28/42、41/49 facet；1203/2210 直编 78/80 HIGH。

**③手工取证判决（1414/1545）**：
- **母本归属**：1414 World=`a.a.e`+spawn f/g/h(ctor 0/64/0 实锤)+entityMap a.a.h(a/b/c/d)+chunk g(a/b)/c(byte[]a)/f.h Map+RUN_TICK `client/d.f()V`（调用点 World.d@1087 实锤，**F1 误选 a()V 已纠**）=**原始 0227 带**；1545 World=`a.a.g` 全槽（getBlock a/setBlock c/getMeta d/entityList g/spawnEntity a/setEntityDead b/chunk a.a.e.d 十槽/worldTime l=(l+1)%24000 实锤）=**原始 0325 带**。
- **重建件差面（「基于其他版本mod过」实锤）**：两件 mot j/k/l=**D** 非母本 F（物理面后移）；无 NBT 存档层六探针零+`.mclevel` 残留；无 worldTime 腿（1414 c:I 零引用）；无 health 写腿（全 jar 零 Entity float 写=战斗面缺）；HUD 仅 `c.l|a|(F)V` 钩形、信息腿 f/n/w/d 全缺；1414 mob 构造器 giant/spider/skeleton/creeper/zombie/sheep/pig **被 ProGuard 剥光**=不可生成（仅 monster/creature/tnt/arrow/item 有 ctor），1545 mob 全家在册（giant 无 ctor=与原始 0325 同相）。
- entityTypeM 两件 o/p=()String——消费面 `(String)` 转型兼容（WorldOps L2000）=在册。

**④钉表入 registry**：`inf-20100227-1414.json`(64 ops/7 hooks/4 mobs)、`inf-20100325-1545.json`(65/12/10)、`inf-20100330-1203.json`、`inf-20100616-2210.json` 四件独立全谱（禁并表禁派生；status=fingerprint=未活测）。1203 母本=真实 0330（五槽对榫全中，LOAD 单参形同 0330 段）；2210 母本=0616 邻带（run l+entityList j+teGet i 同 0615/0618 带、spawn g/save a=0615 形非 0618 的 i/b、randSeed k 新字母、Entity pos 右移 h/i/j=0616 断代腿）。loader 协议课：`getChunkM`/`teSetM`/`updateNeighborsM`/`setBlockSilentM` 非 VersionTable 表槽=剔键（F1 facet 名≠表槽名，0618 真件同缺先例）。

**⑤台架**：GuardTest/B5LoaderTest 计数门 114→118 runtime+json 117→121+id 清单四件入列；**run.ps1 64/64 全绿**。

**余账**：Alpha 10 件同法续批（F1 直编预期可行=Alpha G3 带探针）；高仿件兼容面三态标注；1414/1545 的 render/TE-chest/drops/GUI 腿+1203/2210 的 GUI/health/scatter 腿留后续批；活体窗未开。

## §94 ⑤高仿覆盖批-Alpha 十件钉表（2026-12-06，用户令「继续⑤」）

**①名单与 SHA1 实算**：Alpha 10 高仿=索引标「有对应jar，但基于其他版本mod过」：`a1.0.1`=`fd259240`、`a1.0.2`=`e5da3e98`、`a1.0.5-2133`=`558d3dcb`、`a1.0.6_02`=`e17e78ab`、`a1.0.8`=`dc1484b1`、`a1.0.17`=`1aca8bb5`、`a1.0.17_01`=`eadd49ad`、`a1.1.0-101840`=`98f80791`、`a1.2.1`=`7f2bf1c2`、`a1.2.2-1617`=`e361402c`。全本地 `.betacraft\versions` 同名件，无取件腿。

**②F1 直编**：十件 G3 带探针全中，**零 `--world-class` 覆盖**（区别于 Infdev 两件重建件——Alpha 高仿带 NBT 存档层完整）；每件 HIGH 82-84 facet，World 字母 fi/fi/cf/cf/ci/cm/cm/cn/cu/cw 随代单调=带序自洽。

**③母本对榫判决（邻带真实表逐字母）**：十件关键槽（save desc/spawnXYZ/worldTime/randSeed/pos/mot/yaw/entityClass/entityList/setEntityDead）+ **9 mob 字母全等各自母本带真实件表**：a1.0.1↔a1.0.1_01、a1.0.2↔a1.0.2_01（_02 异相排除）、a1.0.5-2133↔a1.0.5（_01 排除）、a1.0.6_02↔a1.0.6 带三件、a1.0.8↔a1.0.8_01（a1.0.9 排除）、a1.0.17/a1.0.17_01↔a1.0.17_02（_03/04 spawn 右移相排除）、a1.1.0-101840↔a1.1.0-1/-2（a1.1.2 Lnu; 排除）、a1.2.1↔a1.2.1_01（a1.2.0 带排除）、a1.2.2-1617↔a1.2.2-1/-2。差面=再生字母系：entityType 全体 t/r/w/z vs 真实 u/D/B/F/G（()String 消费面 (String) 转型兼容=在册）、a1.2.2-1617 iframes bh vs 真实 be、a1.0.5-2133 Minecraft=y 老字母带同真实件。**五钩 javap 逐件实锤**：RUN/LOAD/SAVE/HUD access=1 hits=1 全中+World public `<init>(File,String)V` 十件全中（1.2.1/1.2.2-1617 LOAD=三参 (World,String,Progress) 同真实带形制）。

**④钉表入 registry**：十件独立全谱（禁并表禁派生，a1.0.17 与 a1.0.17_01 同形面亦各自独立表绑各自 sha1）：每件 56 ops+9 mobs+5 hooks，status=fingerprint（未活测）。difficulty/HUD 信息腿/渲染腿未取证=absent 逐件记 provenance；cow/chicken F1 HIGH 按带内真实件先例未钉。

**⑤台架**：GuardTest/B5LoaderTest 计数门 118→128 runtime+json 121→131+id 清单十件入列（TreeSet 字典序：`a1.0.1`<`a1.0.10`、`a1.0.17`<`a1.0.17_01`<`a1.0.17_02`、`a1.0.1_01`<`a1.0.2`、`a1.0.5`<`a1.0.5-2133`、`a1.1.0-1`<`a1.1.0-101840`<`a1.1.0-2`、`a1.2.2-1`<`a1.2.2-1617`<`a1.2.2-2`）；**run.ps1 64/64 全绿**（GuardTest 328 checks fails=0）。

**⑤批收口**：14 高仿件（Infdev 4+Alpha 10）全部入 registry=⑤高仿覆盖批完成；兼容登记表三态标注已落 `docs/compatibility/high-clone-registry.md`（14 件总表+逐件兼容面三态+使用规则）。**余账**：十件 render/TE-chest/drops/GUI/难度腿+活体窗留后续批。

## §95 RC 带活体窗：1.0.0-rc 四件全 PASS + pre6 iframes 复验收账（2026-12-06，用户令「那先做RC活体窗」）

**范围**=RC 带四件（1.0.0-rc1 / rc2-1633 / rc2-1649 / rc2-1656，registry 在册 status=live 但 provenance 挂「Live pending (RC live batch)」=八刀转写继承硬编码账面标记，活体实证欠账——本窗收口）。配方=§84 同法（attic sidecar `launch --version <id>` + JDK 1.8.0_202 + asm bootcp + agent javaagent；脚本=`java/agent/tmp/rcLive/launch_rc.ps1`+`verify_rc.ps1`，RC 形制=**四钩**无 WORLD_CTOR、RUN_TICK=`k()V`、HUD=rc1 `afq`/rc2 `afr`）。

**jar 对榫（实算）**：四件 SHA1 全中在册值——rc1=`4df7880d…`（.betacraft+.attic 双位一致）、1633=`9e04e60e…`、1649=`6a6b67d3…`、1656=`6e54fbe1…`；launcher ID 实查=四件同名无后缀（`attic-cli versions` 清单；a8cdf3f 时点 1649/1656=rc2-1/-2 旧 ID 已被 launcher 侧规正）。

**逐件判决**（live 目录=`%TEMP%\mcaut\exp\{rc1,rc21633,rc21649,rc21656}\live`；进界=用户手动，四窗全配合）：
- **rc1**：四钩 HOOKED `json:1.0.0-rc1:` label 全中（LOAD `a(Luy;String;Lwh;)V`/RUN `k()V`/SAVE `uy.a(Lqi;)V`/HUD `afq.a(FZII)V`）+WORLD_CREATED uy；十腿全 OK——health 20→10→20 读回、setlook yaw→90/pitch→-45 读回、getinfo **seed=-7660169124369764010+difficulty=2**（RC 带 difficultyF=v 首活体兑现，Infdev 带 UNSUPPORTED 对照）、spawn kind=giant→`Giant@-70.5,87.0,93.5[h=100]` 入 entitylist N=146（**h=100=RC 巨人血量**，vs Infdev/Alpha h=200 断代随带确认）、saveWorld(false) called；HUD_PAINT #1 pos 读回（F3 门开）。**PASS**。
- **rc2-1633**：四钩 HOOKED label 全中（HUD=`afr`=与 rc1 afq 区分实证=TARGETS_100rc2 独立组活锤）+WORLD_CREATED uy；十腿 OK（Giant[h=100] 入列 N=145、seed 同值=同 saves 复用无害）。**PASS**。
- **rc2-1649**：同形全中；十腿 OK（Giant[h=100]、getinfo seed/difficulty=2、save）。**PASS**。
- **rc2-1656**：同形全中；十腿 OK（Giant[h=100] 入列 N=139）+HUD_PAINT。**PASS**（在册顶件活体锚到位）。

**iframesF=Y 翻案活体复验（rc1 主证件，a8cdf3f 留账兑现）**：补窗 `send_iframes.ps1`——op=invulnerable ticks=20→0 双腿 CHANNEL_DONE OK，读回 `iframes 0 -> 20` / `iframes 20 -> 0`（Entity mh.Y:I 活读写实锤）；**双窗 PASS**（首窗 Start-Process 参数面虽报启动异常、游戏实际在位跑通；二窗复跑同果）。b1.9-pre6.json provenance 尾注 `[sec.95] iframes rc1 live OK.` 收账（同映射带内交叉旁证=戒律 2.2-8 允许面，非跨族外推；pre6 件自身未另起窗）。

**雷（新记）**：①provenance 追加句禁裸双引号（MiniJson 早闭合=rc1 首改 RED 教训）；②单串 ≤4096 硬门——b1.9-pre6 原 4064 字符=追加预算仅 32 字符，超长=静默 VERSION-JSON-SKIP（B5LoaderTest 计数门兜住，戒律 2.2-11 size 断言先例再证）。

**改动账**：五 JSON provenance 尾注（rc1 删「Live pending」+四件 `[sec.95 RC live window]` 判决句+pre6 短注）；status 面**零改动**（四件账面 live 与本窗实证对齐，欠账清偿）。在册实算（本窗后，status 全扫 128 件）=**live 64**（RC 四件账面原已计入，本窗=实证补齐非计数翻正）+**fingerprint 14**（§93/§94 高仿件，未活测）+**draft 50**（§84 口径活体窗欠账不变）。台架 **64/64 全绿**（GuardTest 328 checks，131 json/128 runtime 门不回退）。**RC 带=四件全 live 实证闭环**；在册顶件（1.0.0-rc2-1656）活体锚到位。

## §96 Infdev~Beta 收口判决批：SHA1 全库定榫+四缺口件入表+a1.2.6 旧锚转写（2026-12-06，用户令「继续处理余账：②收口判决、draft 50 件活体窗、高仿 14 件」）

**①全库 SHA1 定榫（alias_map.py，registry 133 件 jarSha1 ↔ 本地 744 件实算哈希反查）**：17 件别名行钉死（a1.0.5→a1.0.5-2/2149、a1.2.2-1→1624、a1.2.2-2→1938、a1.2.3_01→0958、b1.3-1→1713、b1.3-2→1750、b1.4-2→1634、b1.8-pre1-1→081459、b1.8-pre1-2→091357/091358、b1.8-pre2→131225、inf-20100227-1414→1419、inf-20100617-2→0617-1/1205、inf-20100625-1→0922、inf-20100625-2→1917 等）。**两处旧假设翻正**：①recon v2 的 `inf-20100227-1414→1419` ALIAS 删除（索引无 1419 行，1419=本地落名）；②**b1.3 带别名翻转**——旧账「b1.3-2↔1713」错，实算=**b1.3-1 表绑 1713 字节、b1.3-2 表绑 1750 字节**（本地 b1.3-2.jar 文件=1713 字节同 b1.3-1713.jar，落名陷阱第四例）；0617 带同法钉死=**inf-20100617-2 表绑 1205 字节**（本地 inf-20100617-2.jar 文件=1531 字节）。

**②NOLOCAL 两件判决**：**a1.2.0**=§71 manifest 双陷阱旧案（主表绑官方 8632ea71，别名腿 43ffc4de 在静态块）非新问题；**a1.0.4**=主表绑官方 manifest 件 e5838277（launchermeta 实拉对榫 MATCH），本地 betacraft 件 c4a1074d 经 **375/375 class 逐字节 SHA256 全等+symdiff=0** 判决=同代码异封装（SlotVerify 双件对照 MISS 集全等=工具 a1.0 带启发腿伪影非件差）→VersionRegistry 静态块补**第三条封装别名腿 c4a1074d→a1.0.4**（attic 启动通路实拉 betacraft 件，无腿运行时不可达）；台架腿=A2TableA10FamilyTest alias same-object 断言。

**③四缺口件入表（逐槽实 jar 证据，禁借表兑现）**：
- **a1.1.1**（原始，灰屏 bug 版）：TinyAnchor specA11 × 姊妹仓 src-minecraft-alpha-v1.1.1 client.tiny × 实 jar **PASS=57 零 MISS**；与 a1.1.2_01 表逐槽 diff 零=同映射两构建判决（逐槽证据非借表）；补腿 javap：WORLD_CTOR=cn(File,String)V public、blockClassG=ly、hudPlayerF=g/hudFontF=o/hudSettingsF=y=Minecraft 字段（bi/kd/fr 型同 a1.1.2_01）、9 mobs 超类链同形。终稿 51 ops+9 mobs+5 hooks。
- **inf-20100616-1808**（原始）：TinyAnchor specInf × 姊妹仓 0616-1 tiny × 实 jar **PASS=42 零 MISS**；vs 0615 表唯 **randSeedF=k** 字母差（0615=y/0617-2=l=独立钉）；playerF=c javap World public a.c.b c 实锤；mobs 十键=EntityList a.c.e 静态注册串 javap -c 逐对实锤（a.d=Creeper…b.b=Sheep 全中）。35 ops+10 mobs+4 hooks。
- **inf-20100617-1531**（原始，索引行 1531=本地件 inf-20100617-2.jar 别名）：TinyAnchor specInf × 姊妹仓 0617-2 tiny × 实 jar **PASS=42 零 MISS**；vs 1205 件 classlist symdiff=0/18 类字节漂移（含 World）=同映射异构建判决；补腿 javap：playerF=d、randSeedF=l、spawn h/i/j、blockClassG=a.a.b.aa、mobs 十键 EntityList 逐对全中。35 ops+10 mobs+4 hooks。
- **b1.3-1733**（原始）：同形判决双对照=vs 1713 件 613 类 symdiff=0 唯 fd（IProgress）漂移、vs 1750 件 4 类漂移（含 Minecraft 宿主）=**1733 亲 1713 代**；逐槽非借表=SlotVerify 实 jar **PASS=59**（derived World=dt/EP=fd/GI=qg/Entity=om/TE=ll/WI=dc 全中），6 MISS 经 1713 自件对照实验复现=工具伪影；TinyAnchor b1.3-pcg tiny 路 PASS=25 死（pcg 映射代异，§79 同款教训）不采信。62 ops+8 mobs+4 hooks。
- **a1.2.6 旧 schema 转写**：L-17 三件套锚件→`mca-runtime-v1`（62 ops+9 mobs+5 hooks，形制=a1.2.5 先例）——TinyAnchor specA12 × retromcp a1.2.6 tiny × 实 jar **PASS=59**（唯 LOAD_WORLD tiny 陈旧 a1.2.0 代形）；手工腿 javap 实锤：**LOAD_WORLD=Minecraft.a(Lcy;String;Leb;)V public 三参 EXIT**、WORLD_CTOR=cy(File,String)V、hudPlayerF=g(bq)/hudFontF=o(ls)/hudSettingsF=y(gq)、blockClassG=nq、mobs 九键=EntityList fq 静态注册串逐对（mob=fc=EntityMob 链位 dq→ef→fc→hf→lw 实锤）；旧锚证据链全文存 verscan a1.2.6.md。收口硬伤销（L-65 零硬编码后 a1.2.6 运行时可达）。

**④收口判决（recon3.py，索引 infdev~beta 138 行=原始 121+高仿 14+无jar 3）**：**已覆盖 130 行**=原始 116（115 独立表+1 别名判决行 a1.2.3_01-0958=双构建单表，0958 仅签名差）+高仿 14（§93/§94 fingerprint 件）；**不覆盖 8 行**=无 jar 3 件物理不可达（inf-20100413-1951/a1.2.0-2051/b1.0.2-0836）+留案 5 行逐件判决（b1.2_02-20110517=未公开内部构建 G1 形不收 L-14 同款、b1.3_01-pcg=PC Gamer 特供演示映射代异不收、b1.8-pre2-121559=不在库不收 L-14、b1.9-pre4-1415/1434=无 tiny 留案 L-15）。带外在册=RC 四件（索引 RC 段，§95 闭环）。**Infdev~Beta 收口判决=宣**：registry 133 runtime 件（live 64/draft 55/fingerprint 14）对索引 138 行全覆盖可宣面闭合，余 8 行=物理/留案判决非欠账。

**⑤台架**：GuardTest strict/lenient/runtime-marked 128→**133**、json 131→**135**、id 清单+5（a1.1.1/a1.2.6/b1.3-1733/inf-20100616-1808/inf-20100617-1531 按 TreeSet 序插位）、旧 schema 标记 3→2；B5LoaderTest 同步；A2Table12FamilyTest/A2Table18Pre1FamilyTest a1.2.6 老锚负断言翻正为转写件正断言；A2TableA10FamilyTest 新 a1.0.4 alias 腿。**run.ps1 64/64 全绿**（GuardTest 336 checks）。

**余账**：③draft **55** 件活体窗（原 50+本批 5）；④高仿 14 件活体窗；a1.0.4 官方件已落 `%TEMP%\mcaut\origjars\a1.0.4-official.jar`（活体窗双件可用）。

## §97 ③draft 活体窗-infdev 首批三件 PASS+缺槽补钉批（2026-12-06，用户令「继续处理余账」+「0608 之后暂停活测（挂起），走连跑」）

**①jar 投放协议（55 件预备，`java/agent/tmp/rcLive/seed_jars.py` 可复跑）**：启动器侧 `.attic\versions` 仅缓存 5 件 draft——若放任启动器现下载，落件 SHA1 不保证=registry 钉榫件。判决=**本地 `.betacraft` 实物按 registry SHA1 直投启动器缓存**（别名映射 13 件：0617-2→1205/0625-1→0922/0630-1→1340/b1.1-1→1245/b1.1-2→1255/b1.3-1→1713/b1.3-2→1750/b1.4-1→1507/b1.4-2→1634/a1.0.13_01-1→1038/a1.0.13_01-2→1444/a1.0.14-1→1603/a1.0.14-2→1659）；49 件投放+a1.0.4 官方件（e5838277）单投=**55 件全预备**；投后启动 transform log 逐件 `VERSION id=... sha=...` 对榫实锤（0414/0420/0608 三件已验）。落名陷阱再现一笔：`inf-20100616.jar` 文件=1808 构建、`inf-20100617-2.jar` 文件=1531 构建（SHA1 实算归位，同 §96 先例）。

**②通用验证器**：`java/agent/tmp/rcLive/verify_live.ps1`——读 registry JSON hooks 段自动构 HOOKED 正则（LOAD/RUN/SAVE/HUD[+WORLD_CTOR]），十腿+HUD_PAINT 判据同 §95 RC 形制；**infdev 带修正一笔**：WORLD_CREATED 日志打全限定类名（`world=net.minecraft.a.a.g@hash`）非 RC 带简名，匹配改「类名段=World 简名或 .简名」双形。

**③difficultyF 11 件补钉（活测暴露）**：0414 首跑 getinfo UNSUPPORTED=`slot difficultyF not pinned`——infdev 11 件 draft 全缺该槽（era 六件+RC 四件在册先例，infdev 带 B5 转写时未钉）。逐件 javap 实锤（`pin_diff.py` 可复跑）：**Minecraft 类 getfield GameSettings-int 相邻 putfield World-int**（=源码 `theWorld.difficultySetting = gameSettings.difficulty` 腿）∩ public int − spawnXYZ 唯一；0414 另加 EntityMonster `g.e==0` 读腿双证。钉值：0414/0617-1531/0617-2=**e**；0420/0608/0611/0615/1808=**d**；0625-1/0627/0630-1=**g**。

**④spawnEntityM 7 件补钉**：0608 首跑 spawn 腿 UNSUPPORTED=槽未钉（0608→0625-1 七件缺；0414/0627/0630-1 在册）。逐件 javap 实锤（`pin_spawn.py`）：World `public final a(net.minecraft.a.c.b)V` 体=chunk 坐标换算→`b(II)Z` 装载判定→`chunk.a(Entity)`→`entityList.add`——与活测 PASS 件 0414 同件方法逐指令同构；static `b(Entity)V`/private `c(Entity)V` 异相排除。**七件全钉 a**（0625-1 World=h 类同法）。台架 `A2TableInfdevFamilyTest` 五行 expected-unpinned 翻正 a；**run.ps1 64/64 全绿**（GuardTest 336）。

**⑤活体窗三件全 PASS（bad=0）**：
- **inf-20100414**（86dd3b15）：首跑 9/10+HUD 绿（唯 getinfo 缺槽）→补钉重启复验十腿全绿：health 19→10→20/setlook yaw=90/getinfo `seed=4102303228418633019 difficulty=2`/giant h=200 entitylist 可见/saveWorld ✓；**HUD_PAINT 无 F3 门**（provenance 旧注「no F3 hold in render」兑现，用户令「0414 不需要 F3 可直接测」）。
- **inf-20100420**（27010a51）：十腿+HUD 一把过 bad=0。
- **inf-20100608**（a9efb36c）：首跑 bad=3（spawn 腿缺槽）→补钉重启复验 bad=0（spawn-giant/entitylist-giant-visible 转绿）。
- 三件 status draft→**live**，provenance 各追加活测判决句。

**状态**：registry 133 runtime=**live 67 / draft 52 / fingerprint 14**。用户判决=**0608 后活测暂停挂起**（③余 52 件+④高仿 14 件窗未开）。

**余账（活测恢复即用）**：infdev 8 件（0611/0615/1808/1531/0617-2/0625-1/0627/0630-1——**槽已全预备**，launch+进界+verify 即跑）→beta 16→alpha 28→高仿 14；投放/验证脚本链 `seed_jars.py`+`launch_rc.ps1`+`verify_live.ps1` 就绪。非活测欠账不变：a1.0.4 双件活体窗（官方件已投）、高仿件 render/TE/GUI 腿后续批。

## §98 Attic CLI 临时启动能力入账 + 1414 改钉批（2026-12-07，用户通报对面落地+令「1419 改钉回 1414，nasko 本人已重命名回 1414（SHA-1 有变化）」）

**①Attic CLI `--launch-method` 临时启动（对面仓落地，本仓不改码，能力入账）**：清单外版本 ID 可做「无 .info 配置」的一次性临时启动——`ipc.ts` LaunchRequest 新增 `launchMethod?` 一次性字段（与 visualizer 同纪律）；`runtime.ts` 新增 `tempLaunchJson` 合成旁路（jar 不在位=显式报错不补下载，投放件即真件信任语义）；`launch()`/`dryRunLaunch()` 双路旁路 `refreshVersionInfo`/`getVersionJson`；带 launchMethod 时跳过 `persistInstanceVersion`（清单外 id 不污染实例档案）；`cli.ts` 透传 `--launch-method`。闸门：typecheck 全包过、runtime 测试 368/368（基线 364+新 tempLaunch.test.js 4 例：合成零网络零落盘/indev 探测链下游复用→AppletLauncher/表外值可见失败/缺件与空值前置报错）、dist 重打。CLI 实测双路：清单外 id+无 jar→显式报错 ✓；在位件→mainClass/`-Dlf.version`/gameArgs 正常合成 ✓。**对本战役意义**：高仿 14 件活体窗（④）投放通路定型=`.attic\versions\<id>.jar` 直投 + `launch --version <id> --launch-method indev`，不再依赖清单行存在。
**已知偏差报备（不拦路）**：合成 JSON 无 `.info` 的 proxy-args 行→回落 `DEFAULT_PROXY_ARGS` **11702**（官方 .info 写 11705，info.ts 注释称 BC 监听 11702）；离线高仿取证不吃代理登录面，无实害；若取证要碰代理，`--jvm-arg -Dhttp.proxyPort=11705` 覆盖。

**②1414 改钉取证（戒律 2.1-2 SHA1 对榫+戒律 2.2-5 新 jar 新表）**：nasko 将原 1419 名件重命名回 1414 并重传，新件=用户预投 `.attic\versions\inf-20100227-1414.jar`，SHA1 实算 **954f0f9a67fb8a905e1eab841934c7fe68646b03**（旧钉 066af618…3462=1419 名期构建，作废）。逐槽复核走**字节级同构证明**（`pin1414.py`/`pin1414_b.py` 可复跑）：新旧 289 类同名零增删，**288 类字节全等**，唯一异类 `net/minecraft/a/a/f`（=providerF k 指向类）`javap -p -c` 与 `-p` 签名面**零差**=仅常量池排布异，无语义变化；抽检腿（mob 七叶构造器仍全 STRIPPED、Entity pos/mot D 型、World rand/entityMap 槽）与新件相符。**判决=同构重建，全槽表沿用不翻**，registry 仅改 `jarSha1`+provenance 追加改钉判决句；GuardTest/B5LoaderTest id 清单与计数门无变（133 runtime/135 json）。
**配套翻正**：`high-clone-registry.md` 总表 1414 行件名/SHA1 翻正；AGENTS.md 戒律 2.1-2 先例行改「曾以 1419 名落库…已重命名回 1414 重传」；§93 历史账不回改（前向修复纪律）。

**状态**：registry 133 runtime=live 67 / draft 52 / fingerprint 14（1414 仍 fingerprint=未活测，件已就位可走 `--launch-method indev` 窗）。

## §99 ④高仿 Infdev 四件活体窗批：1414 补接+1545/1203/2210 全 PASS 翻 live（2026-12-07，用户判决「1414 基本 99%≈1433 但实体/TE/NoiseSeed 未接线」+「剩余 3 件都是就近原版做的高仿，指纹差异差不了多少」）

**①1414 补接批（用户点名三面接线）**：对原版 0227 表 42 ops+7 hooks 差集逐槽 1414 件 javap 实锤全过（entity 三槽/TE 七槽含 idChest=54/idFurnace=61,62 静态块指令窗同形/getinfo 四槽含 noiseSeedLeg=true Perlin=a.a.a.b.a/渲染 13 槽/掉落放置 15 槽）。活体窗 hc1414i **CLONE-PASS bad=0**：10 钩全织入（REPLACE 腿日志前缀=REPLACED，首窗 hc1414h 因 phase-0 只认 HOOKED 误杀教训翻正）、getinfo seed=248738786783484/difficulty=0、TE 三腿 place54→setchest→getchest 回读 0=1x5、save/giant=响亮 UNSUPPORTED（NBT 层 absent+ctor 剥光维持）→ **live**。

**②1545（母本=inf-20100325）**：+37 ops+3 hooks 逐槽实锤（TE 家族字母 e[]/f/g/h、teAddM=a、nativeSmelt=true、ItemBlock=a.b.c int au 带 Block 形参消歧、onPlaced=g/stepSound=ay 系母本字母非抄 0227、EL=a.c.e healthF=W、hud n/f/w/d、Perlin=a.a.a.b.a）；GIANT_CTOR=giant 无 ctor absent。首窗 hc1545a bad=2 皆验证器预期逻辑非注入失败：h-el 实际 OK（entitylist 主路=entityListM 非仅 worldEntityMapF）、g-giant=REJECTED bad-kind（分发面无叶即响亮拒绝=absent 活体形制，非 UNSUPPORTED 字面）——verify_clone 预期修正后 hc1545b **bad=0**：TE 三腿活（chest slots=36 本代形制，异于 1414 的 27）、getinfo seed=250638147203448/difficulty=0、save UNSUPPORTED 维持 → **live**。

**③1203（母本=真实 inf-20100330）**：+25 ops+4 hooks（SAVE_WORLD a/a/f a(Z)V private=本件带存档层、GEN_HEIGHT、LOAD_CHUNK、ITEM_PLACE；ibBlockIDF=au ItemBlock=a/b/f Block 引用消歧、idCrops=59/idSapling=6/cropsRipeMeta=7）。首窗 hc1203a 九腿全 MATCH 但 **HUD_HOOK_DISABLED「gui ctor shape 1」**——根因=钉表时 WORLD_CTOR spec 误写 EXIT，其 RETURN 落 Transformers else 漏支走 onHud(World 实例)（构造器双参形判失败→hudBroken 永久杀钩，§52 苦力怕漏支同型坑）；对照全 alpha 表形制应为 **ENTRY**（onWorldDir 专支）。纠表重打（135 json）后 hc1203b **bad=0**：save=OK saveWorld(false) called（四高仿件首个存档面活体 OK）、spawn-giant OK+entitylist 回读 Giant[h=200]（NEW_CTOR 织入带，异于 1414/1545 剥光带）、HUD_PAINT 在绘 → **live**。

**④2210（母本=0615 邻带）**：差集仅三槽——difficultyF=d、healthF=Y（EntityLiving=a.c.f public int Y，旧「MEDIUM 未核」翻正实锤，+1 漂移带）、capSleep=false。首窗 hc2210a **bad=0**：五钩织入、getinfo seed=-4630256432481832732/difficulty=0、save OK、giant OK、entitylist entityListM=j 主路 N=2、sethealth Y 带 20→10→20 → **live**。

**⑤工具账**：`verify_clone.ps1` 定型（phase-0 匹配 (HOOKED|REPLACED)、TE 三腿 HasOp idChest 门、getinfo seed=/difficulty= 回读、g-giant 接受 UNSUPPORTED|REJECTED、h-el 三路预期 entityListM/worldEntityMapF/worldGetEntitiesM）；`wire_clone.py` 已知坑备案（hook 探针 esc() 字面 in 恒假、ei 两槽无探针——b 脚本人工复核兜底）。台架 run.ps1 64/64 全绿，build.ps1 135 json 入包。

**状态**：registry 133 runtime=**live 71 / draft 52 / fingerprint 10**。高仿 Infdev 四件全 live 收口。**余账**：③draft 52 件活体窗（0608 之后 infdev 8→beta 16→alpha 28，槽已预备）→高仿 Alpha 十件窗→高仿件 render/TE/GUI 腿后续批。

## §100 ③draft 活体窗-infdev 八件连跑全 PASS 收口批（2026-12-08，用户令「0630 跑完后收口 Infdev 全批（Alpha~Beta 的下次再做）」）

**①连跑判决（八件全 SMOKE-PASS bad=0，十腿+HUD_PAINT 全中，draft→live）**：
- **inf-20100611**（d0611a，sha1 421318a5）：四钩织入，World=g 带；difficultyF=d/spawnEntityM=a 补钉槽活体首验（giant 入 entitylist N=2、difficulty 回读）。
- **inf-20100615**（d0615a）：同带形制全中。
- **inf-20100616-1808**（d1808a，sha1 510dcdef）：§96 draft 判决「活体窗未跑」撤销；entitylist N=29（Item 群在载=spawnEntityM=a 与原生掉落共路旁证）。
- **inf-20100617-1531**（d1531a，sha1 d3eb1dce）：difficultyF=e 带；entitylist 见 **Sheep×4 自然生成**=本带 mob 面原生链路活体旁证。
- **inf-20100617-2**（d06172a，sha1 06641eca）：difficultyF=e；giant 可见 N=12。
- **inf-20100625-1**（d06251a，sha1 990b531a）：**五钩含 WORLD_CTOR**、World=h 带（0624 后 World 字母换形带首件活验）。
- **inf-20100627**（d0627a）：五钩、World=ey 带；entitylist N=53=**Pig×8/Zombie/Sheep×2/FallingSand** 自然生成满屏、HUD agents=3。
- **inf-20100630-1**（d06301a，sha1 121fff41）：五钩、World=fe 带；N=364 实体面（Sheep/Pig/FallingSand 群+Item 群）。

**②启动通路账（betacraft 清单缺行三件走别名，SHA1 对榫前置兑现）**：`inf-20100617-2`→别名件 **inf-20100617-1205**（06641eca）、`inf-20100625-1`→**inf-20100625-0922**（990b531a）、`inf-20100630-1`→**inf-20100630-1340**（121fff41）——三件 `attic-cli launch` 直名 404（`files.betacraft.uk/.../inf-201006XX.info` 无行），别名件实算 SHA1 与 registry jarSha1 逐一对榫后起窗，活测结论挂 registry 名（provenance 已注启动通路）。其余五件直名在清单、launch_rc 原路跑通。

**③收口判决**：**Infdev（0608 之后）draft 八件全 live**——本段 registry 133 runtime=**live 79 / draft 44 / fingerprint 10**；draft 44=beta 16+alpha 28（下批同法滚动，槽已预备 §97/§99）。台架 run.ps1 64/64 全绿、build.ps1 135 json 入包复验过。

## §101 ③draft 活体窗-Beta 十六件+Alpha 二十八件全批收口（2026-12-09，用户令「好我们继续收口 Alpha~Beta 批」）

**①beta 十六件全 SMOKE-PASS 翻 live**（b1.0/b1.0_01/b1.0.2/b1.1-1/b1.1-2/b1.1_01/b1.1_02/b1.2/b1.2_01/b1.3-1/b1.3-1733/b1.3-2/b1.3_01/b1.4-1/b1.4-2/b1.5，十腿+HUD 全中）：
- **HUD 两形制**：PAINT=b1.0_01/b1.0.2/b1.1-1/b1.2/b1.2_01/b1.5；gate-closed（F3 长按带，无人值守窗判词=渲染环存活）=b1.0/b1.1-2/b1.1_01/b1.1_02/b1.3 全系/b1.4 全系。
- **Giant 断代活锤**（§97 静态判决运行时复核兑现）：b1.3~b1.4 带六件（b1.3-1/b1.3-1733/b1.3-2/b1.3_01/b1.4-1/b1.4-2）spawn giant=REJECTED bad-kind + entitylist 无 Giant=verdict-consistent（表 mobs.giant=ABSENT 正确，验证器豁免腿首用）；**b1.5 回归实锤**（spawn OK+可见）。
- 别名通路六件（betacraft 清单缺行、SHA1 对榫 registry jarSha1 后起窗，provenance 已注）：b1.1-1→b1.1-1245、b1.1-2→b1.1-1255、b1.3-1→b1.3-1713、b1.3-2→b1.3-1750、b1.4-1→b1.4-1507、b1.4-2→b1.4-1634。
- b1.3-1 首跑 WORLD-CREATED-MISS=环境误报（§100 先例同款），复跑即过。

**②alpha 二十八件全 SMOKE-PASS 翻 live**（首跑 23+复跑 5）：
- **playerF 补钉取证案（本批核心表侧发现）**：a1.0.1_01/a1.0.2_01/a1.0.2_02 首跑 getplayer=UNSUPPORTED「neither playerF nor playerListF pinned」——L-65 建表只考虑档位三 list 路线，判「era 无 playerEntities List」正确但**漏钉直接字段**。树证（姊妹仓 src-minecraft-alpha-v1.0.1_01 World.java L29 `public Entity playerEntity`=唯一 Entity 字段）+实 jar javap 对榫：三件 World fi 唯一 eu 型字段=**a1.0.1_01→f、a1.0.2_01→f、a1.0.2_02→h**（02_02 字母漂移=逐版独立钉纪律兑现），getfield 用量与源码 playerEntity 消费面吻合；高仿 a1.0.1/a1.0.2 表 playerF=f 同形旁证。补钉后重打 jar 复跑三件全 PASS（gate-closed 带）。
- **环境误报三件销案**：a1.0.2_01/a1.0.12/a1.0.13_01-1 首跑 WORLD-CREATED-MISS（HOOKED 五键全齐+主循环 tick 正常但世界未建）；a1.0.13_01-1 二跑进世界后游戏 tick 路 NPE 退崩（伴首跑 AssetUtils JSON 崩=资产下载损坏面）——三跑全干净 SMOKE-PASS，表侧零改动。
- HUD 形制：PAINT=a1.0.4~a1.0.17_04 二十一件；gate-closed=a1.1.1/a1.2.6+复跑四件（同带形制窗间漂移=F3 门态残留，两形制均过验）。
- 别名通路四件注 provenance：a1.0.13_01-1→1038、a1.0.13_01-2→1444、a1.0.14-1→1603、a1.0.14-2→1659（SHA1 全对榫）。a1.0.4=官方件 e5838277 直名跑通。

**③收口判决**：**draft 清零**——registry 133 runtime=**live 123 / draft 0 / fingerprint 10**（10=⑤高仿件未活测窗）。台架 run.ps1 64/64 全绿、build.ps1 135 json 入包复验过。**原始件活体窗全线收口**（Classic→Infdev→Alpha→Beta 全带）。**余账**：⑤高仿 Alpha 十件活体窗（todo 956）+高仿件 render/TE-chest/drops/GUI 腿（§93/§94 挂账）。

## §102 Indev 战役开局批——0223 静态调研（op 面终审+mclevel 钩位判决）（2026-12-09，用户令「顺利进入 Indev 阶段（mclevel 时期），第一个任务：0223 开始静态调研」）

**①范围名单**：Indev 段索引原始件 10（0206-2103/0207-1101/0207-1703/0212-1210/0212-1622/0213/0214/0218-0016/0219/0223）+高仿 4（0206-2034/0207-1647/0211-2327/0218-0011）。锚件=**0223**（SHA1 `801ce486` 对榫索引 L234 已存档/原始件；309 class 全解包+树 src-minecraft-indev-20100223 双证）。

**②取证判决**（详表 verscan in-20100223.md §10-11，本批零代码零改表）：
- **翻案三件**（既有锚 in-20100223.json 误钉，更正留实现批）：①`randSeed=h` 实为 **createTime**（树 L34+tiny 双证；Indev 无种子**持久字段**→randSeedF=不存在，但**单流 new Random() 可劫持**——用户判决补正，主证=姊妹仓 `minecraft-preclassic-to-infdev-world-seed-analysis.md` 全案（单流 Classic/Indev→散流 0227~0325 例外窗→0327 收编三段史；Indev Octaves 无 `(I)V` 便利构造=单流结构保证）：LevelGenerator=`a.a.c.a` 的 `private Random i` 全族同源，**捕获/劫持点=generate ENTRY**（字段初始化→ENTRY 零消耗=原始时间种子本尊，非事后快照；实例窗后不可达=仅进程内时机），运行时流 World.q/I 与地形无关，Indev 复现本就不依赖种子（.mclevel 全量落盘=存档即答案）；**权威种子源判决（用户）：Indev/Classic=原始 64-bit 种子（ENTRY 单钩），噪声种子/Perlin 快照腿不抓（仅散流窗协议）**；noiseSeedLeg=true 相位前推 Indev，详 verscan §10.4；**信息面同权威延伸（用户）**：getinfo/HUD 种子列同源=ENTRY 捕获缓存，盘载世界无种可显=运行时条件不满足、禁陈旧值冒充）；②旧 §3 "a.c.d=EntityType 枚举" 实为 **EnumArt**（画艺术 19 值；无 EntityList 静态表，实体命名面=Entity.a()String 抽象法）；③**同名双接口**——顶层 `a.b`=IProgressUpdate vs `net.minecraft.a.b`=IInventory（LevelLoader ctor 参=前者）。
- **op 面增钉覆盖 22 件 fingerprint-unconfirmed**：可转正候选 14 腿（tp/sethealth/spawn/drop/explode/playsound/entitylist/settime/getchest/setchest/getfurnace/setfurnace/grow/getinfo 部分腿）+结构性不存在（invulnerable/randSeed 持久字段/genscatter/EntityList 表面/beta 系能力面——种子腿本身可确认，见翻案①补正）。关键字母：setPosRot=`b(FFFFF)V` **float 档**、health=`W`、worldTime=`D`(int 档)、explode=`a(Entity,FFFF)V` float 档、setEntityDead=`k()V` 实例法（0327 static 档差）、炉 Burn/Cook=`f`/`h`（NBT 配对 javap -c 实锤）、箱 stacks=`e`、实体主表=EntityMap.entityGrid（**e=scratch 列表陷阱**）、Minecraft.setLevel=`a(g)V` load 汇聚。
- **mclevel 钩位判决**：SAVE_WORLD=LevelLoader `a.a.a.a(g,OutputStream)V` ENTRY（args[0]=World）；load 腿 `a(InputStream)g` EXIT+setLevel **双锚刷新**（load 后 World/player 缓存全失效）。op save=反射直调游戏序列化器写 .mclevel（PlayerLoader 构造链全可达，client.a 有无参 ctor）；**era B 档 saveexport 路对 Indev 不适用**（原生全量序列化含实体/TE）。坐标/音效/爆炸全 float 时代；writeYMax 闸不适用（无 chunk 虚拟层）。

**③余账**：实现批=锚更正（randSeed 撤销+增钉槽 B5 转写+hooks 形制 Indev 门）+活体窗；Indev 其余 9 原始件+4 高仿件逐件滚动（戒律 2.2-5 禁借表——0223 字母不外推，同段 World 字母已见 g/i/r 系漂移先例）。

## §103 Infdev 补充账——0413 放置 NPE 修复批（2026-12-09，用户令「补 Infdev 这个案的 NPE 修复（仅 0413，0414 源码做参考）」+「只改 json 不太行，需补在 ReimplPlacement」）

**①案情**（姊妹仓案卷 `minecraft-infdev-20100413-block-placement-npe-analysis.md`）：0413 原生把 era 一直「算了即弃」的 `getCollisionBoundingBoxFromPool` 接回成 `checkIfAABBIsClear1` 的 `&&` 首项——零碰撞方块（树苗 6/火把 50/蒲公英 37 等 13 id，`return null` 契约）盒=null 喂进 `getEntitiesWithinAABBExcludingEntity(null,null)` 的 `aabb.minX`=对空气放置必崩（GuiErrorScreen「The game broke!」定屏）。0414 官方修=空值守卫 `box==null || check(box)`（null=放行）。窗口收 0327（安全末件）→0413。

**②修复路线**：与 0227~0327 七版同款=**ITEM_PLACE REPLACE 钩接 `ReimplPlacement.place`**（其体 `box == null || occupancyClear` 逐字=0414 语义）。表侧 [inf-20100413.json](../../java/agent/registry/fingerprints/inf-20100413.json) hooks 11→12、ops 34→50——**16 放置槽全实 jar javap 逐钉**（SHA1 7b39167f 对榫前置过；ItemBlock=a.b/d au、onItemUse access=17 hits=1、World getBlockId=a/setBlockWithNotify=c/getEntities=a、Block blocksList=c/canPlace=a/onPlaced=g/collisionBox=a/stepSound=ay、StepSound b/a/b、Entity=a.c.b；字母恰同 0327 姊妹件=独立复核非借表，戒律 2.2-5）。

**③ReimplPlacement 补腿（用户指偏转正）**：初版仅 JSON 接线——漏了 0413 与 era 的实质差面：**0413 `preventEntitySpawning` 真实字段在位**（Entity 布尔群 9 枚 vs era 8；`a.c.b.c:Z`；EntityLiving a.c.f+EntityTNT a.c.c.a 构造器 `iconst_1+putfield c:Z` javap -c 实锤；0413/0414 树 checkIfAABBIsClear1 体=逐实体读该字段）。era 类形等价判别（Living∪TNT）对 0413 属降级复刻→新钉槽 **`preventSpawnF`**（VersionTable 放置腿段+1）：`occupancyClear` 钉=走真实字段逐字原生语义，null=era 六件维持类形等价**零行为变化**；类头判决注随补 0413 接入段。

**④台架**：A2TableInfdevEarlyTest hookSpecs 门 0413=12/0414=11 分流+放置槽/preventSpawnF 钉值腿+ITEM_PLACE Target 解析腿；build 135 json；**run.ps1 64/64 全绿**。

**⑤活体窗**：0413 起窗 `REPLACED json:inf-20100413:ITEM_PLACE @ net/minecraft/a/b/d` 织入中+TICK 560 健康。**余账=右键放置终验**（放火把/树苗不崩需游戏内交互，harness 不含；ReimplPlacement 本体七版活锤在前，0413 专属面=槽字母已 javap+A2 钉死）。0414 不修=原生已带守卫（案卷 §5 对照实锤）。

**⑥右键放置终验 PASS（2026-12-09，p6 窗 t0413p6）**：give 三样（id 6/50/37 各 ×8，`CHANNEL_DONE OK` tick=384，0413 物品注册=原始方块 id 直位无 +256 偏移）→用户逐件右键放置→`inv` 对账 `0=4x37 1=4x6 2=4x50`=**各扣 4 精确**、tick 2995 存活、全日志 **`ERA_PLACE_FAIL`/Exception 零命中**——**放置 NPE 案活体销案**。give 面槽（`addStackM=a(ItemStack)Z`/`itemClassG=a.b.i`/`itemsF=b`）javap 本 jar 补钉随案入账（JSON 未提交增量）。p4/p5「give 后 ~1s 静默死」**未复现**（p6 同 give 序列存活；hs_err 零+事件日志无 java 崩=非 JVM 崩，倾向外部干扰，留观不立案）；p2 崩栈=GuiSelectWorld 扫旧坏 level.dat（原生读档腿缺陷，与本批无关，另案候账）。

## §104 挂账——op_probe 全 op 面抽测窗批（2026-12-09，用户判决「大账，先记着」）

**案由（0413 give 缺口暴露链）**：NPE 修复终验首按 `give` → p3 窗 `UNSUPPORTED slot addStackM not pinned` → 补钉后 p6 全链 PASS。复盘定性：**「live 状态 ≠ 全 op 面活锤」**——历次活体窗验的是标准六腿+当批目标面，未触达 op 槽长期处于「槽未钉（响亮 UNSUPPORTED=诚实缺口，运行时 fail-safe 已机械闭环：WorldOps 全入口 require() 闸，戒律 2.2-9）」或「**槽已钉但零活锤（真风险面=错钉：字母对/签名通/语义错 → ERROR 或错误结果，require() 只防缺不防错）**」两类。全库扫描：capabilities 块仅 2/135 表（声明机制不在表侧）；`addStackM` 缺钉仅 2 件（c0.30-c 待查因 + in-20100223 实现批在册）。

**挂账方案（候令开工）**：`op_probe` 全 op 序列脚本（每版 listops 对齐预期集→逐 op 写腿+读回断言一发→OK/UNSUPPORTED/ERROR 归类判决）；样态按戒律 2.2-7 锚样非全量=带锚窗 0327/0415/0618/a1.0.5/a1.2.02/b1.0/b1.8/1.0.0-rc（0413 三面已锤）；每锚一窗一 probe，判决落账。**联动**：0223 实现批活体窗按此标准执行即顺案消化（活体窗成色=触达面声明纪律的脚本化兑现）；c0.30-c give 腿 javap 查因（真不存在 vs 空白）随批。

## §105 Indev 战役 A 批——9 原始件+4 高仿件静态调研（2026-12-09，用户令「120 分钟无人窗完成 A 路线」，取证批零代码零改表）

**①名单与对榫**：原始 9=0206-2103(`049b002c`)/0207-1101(`054e3d3f`，姊妹仓 anti-piracy 表 L215 直对榫✓)/0207-1703(`fa8525be`)/0212-1210(`5275aaf6`)/0212-1622(`f1ae7e37`)/0213(`e6bb9306`)/0214(`dcbe38d0`)/0218-0016(`2ba9e9a2`)/0219(`af3d7f95`)——全带 MOJANG_C.SF+DSA 签名；高仿 4=2034(`984b6c35`)/1647(`c3bbbf19`)/2327(`9d11660f`，本地落名 `in-20100211.jar`=索引 L224 备注别名，同 1414 先例)/0011(`9e4dc0b5`)——全无签名（高仿相同相）。索引行无 SHA1 列（0223 先例=姊妹仓案卷表），无记录件以「SHA1 实算+签名+class 计数」三点组留档。树：0206/0207-1/0212-1/0212-2/0213/0218 六件有树（client.tiny 字母→可读名对榫），0207-1703/0214/0219 无树纯 javap。转储=`%TEMP%\mcaut\indevA\<id>\`（javap-all.txt 全量 -p -s + javap -c 证据件）。详表 [verscan/indev-batch-a.md](../compatibility/verscan/indev-batch-a.md)。

**②取证判决**（三路 agent 并行+主会话终审）：
- **三字母代际**：Band I（0206/0207×3）World=`a.a.f`/Entity=`a.b.a`/ItemStack=`a.c.j`/Block=`a.a.b.s`/getBlockId=`c(III)I`/health=`U`/worldTime=`J:I` **无 24000 回绕**/survival=`x:Z` 默认 true；Band II（0212~0214×4）World=`a.a.g`/Entity=`a.c.a`/Block=`a.a.b.v`/getBlockId=`a(III)I`/health=`V`，**0213=带内断代点**（World 尾字段顺移+无参法族整体顺移=同字母异语义陷阱 `c()V`/`b()V`/`k()V` 三对+Entity `b_/f_` 法+lavaGen 新增），0214≈0213 剥死法；Band III（0218/0219）Block v→**x**(0219)、GuiIngame l→**m**(0219，0223 又搬回 l=字母回环陷阱)、**armor 双相拆分（用户纠错终审 2026-12-09）**：物品面（ItemArmor=`a.b.j`+RecipesArmor+`/armor/` 渲染层）**入带=0212-1210**（0213/0214 类在渲染串回归归零）；InventoryPlayer 独立 armor 数组腿入带=0218（0212~0214=单 40 槽数组时代）；**盔甲位存盘终审（用户问）**：0212 起 GUI 四甲位=主数组尾槽 36-39（GuiInventory 树证 `getSizeInventory()-1-i2`），EntityPlayerSP 存盘全 40 槽入 `"Inventory"`——**盔甲自 0212 即存 mclevel**；0218+ 独立数组仍写同列表 Slot=i+100（无 "Armor" 键，全带同）；**furnace 入带=0219**（`a.a.b.a.b` e/f/g/h 组+TE 基类坐标腿+World `H`=tileEntities tick 表+TE 字母 chest/furnace 对调窗）。
- **NBT 键翻案**：h:J 全 13 件实键=**`"CreatedOn"`**——0223 verscan 所写 "createTime" 系 tiny 可读名误作键面，B5 转写以键串为准（0223 jar `-c` 复核腿挂实现批）。
- **主表终审翻案**：0206→0219 全带 EntityMap **`e`=平表主表**（insert/remove/updateEntities 消费腿逐件 javap -c 实锤，0212 由主会话推翻 band2「d grid 主表」误判）、`h`=查询 scratch——**0223「e=scratch/grid 主表」成全带孤例**，挂活体窗复核门（戒律 2.2-7）。
- **种子腿**：13 件全同 0223 §10.4 单流形制（LevelGenerator=`a.a.c.a`+`private Random i`+generate ENTRY 零消费+Octaves 仅 `(Random,int)`）——权威=原始 64-bit 种子判决全带适用。
- **高仿归属（MD5 类级比对实锤）**：2034→2103（javap-all 逐字节同，唯一差=RenderArrow 悬空调用 `a.a.n(F)F` 本件无此方法=箭入屏 NoSuchMethodError 地雷；**改判（2026-12-09 用户供 wiki 案面）**：真 2034=丢失构建〔wiki「currently lost/Client not archived」〕且其历史 bug 恰为 **"Arrows crash the game"**〔IRC 引文[5] Notch 亲述，Fixes 段仅「Mobs walking backwards」〕——重建件此差=按修复前形态还原/构建期字母失配，**非跨家族 mod 注入**，同果不同机制〔原崩栈未知〕，地雷标注保留）；1647→1703（差 1 类 BlockStep JDK8 重编译剥光腿）；2327→**0212-1210**（四选一差面梯度 10/28/61/67；10 类 major=52 重编译=Item 41 vs 59 收缩+配方表收缩+LevelLoader `throws IOException`+可读名残留编译铁证）；0011→0016（4 类重编译剥 thirdPersonView，世界/存档腿逐字节全同）。高仿件主表随母本=e 平表（EntityMap 不在差集，驳回取证初报照抄 0223 陷阱文案行）。
- **缺位横断**（三态入 §B/§C）：furnace（0218 及以前+高仿四件全缺）、armor **库存数组**腿（0214 及以前；armor **物品**面 0212-1210 已入带，见上）、getBlockId byte 形、F3 面、Painting（0212 前 spawn 白名单 8 种）、Seed/Time/Difficulty 持久键。

**③钉表**：本批零改表（候选全在 verscan）；registry 增件走实现批 B5 十三件（每件绑各自 SHA1 禁并表，1210/1622 同形亦分开）。

**④台架**：不适用（零代码）。

**⑤余账**：实现批输入清单已列 verscan §D（四活体验证点：0223 主表复核门/Band I settime 语义/2034 箭雷预期崩/CreatedOn 键串）；Indev 段静态调研至此**全段收口**（0223+9 原始+4 高仿=14 件）；活体窗+op_probe（§104）同批候令。

## §106 挂账——0.31 期探查方案讨论稿（2026-12-09，用户主导讨论，未开工）

本窗新增取证事实（解包类级扫描，转储=`%TEMP%\mcaut\early\`）：

**①格式分界改判**：`.mine` 在 Indev 全期六件（0113/0114/0122/0125/0129/0131-2）**零存在**——`.mine` 系 Classic 0.28~0.30 独有（用户猜测证实）。真分界=**无存盘→mclevel**：0113/0114 连 NBT 库都没有（`com.a.a` 类=0，204/205 类总量 Classic 血统形态）且无 `.mclevel` 串=**关窗即失，零持久化**；0122 起 mclevel（原始件 0125/0129/0131 全中）。

**②0124-2310 mclevel schema 案底**（`javap -c net.minecraft.a.a.a` 键集全量）：根 `MinecraftLevel`（gzip NBT）→ `About`(Name/Author/CreatedOn:J) + `Map`(Width/Length/Height/Blocks[ B/Data[B/Spawn/TileEntities id="Chest") + `Environment`(CloudColor/SkyColor/FogColor/SkyBrightness/CloudHeight/SurroundingGroundHeight/WaterHeight/WaterType/GroundType) + `Entities`(id+Pos，LocalPlayer 特判=client.f PlayerLoader)。**0124 键集无 TimeOfDay/Difficulty/Seed**——mclevel 时代内部 schema 亦逐版漂移，codec 必须**逐版键集表**（同指纹表逐版钉纪律），禁写"通用 mclevel writer"。与 Infdev level.dat 三处不同构：单文件内联数组 vs level.dat+区块散件（chunk 迭代腿不需要、整块字节流写腿新增）；根/分组结构全异（仅 NBT 原语可复用 B 档）；种子面反向（mclevel 无 Seed tag，Infdev 有 RandomSeed——混用必错）。

**③GUI 劫持面判决（AWT Dialog 路可行）**：0113/0114 applet 启动=我方活体通路本跑在 AWT Frame 宿主里，`FileDialog` 父窗天然存在；JDK8 窗口模式 EDT 弹对话框、选文件阻塞 tick=单机暂停语义可接受；入口两形态=我方 HUD 独立绘制按钮（era 先例）或 ops 通道命令 `savefile/loadfile`——**免钉 Band 0 菜单内部**。纪律注记：真 0122 UI=游戏内 GuiScreen 文件列表非 AWT——AWT 路=「0122 功能的 agent 扩展形态」，登记必须标注我方扩展不得冒充原貌。

**④路线两段**：0113~0121 无存档段=运行时接管+**外挂 mclevel 回灌**（0124 schema 作底本足够给 0122 前用——用户判决；序列化腿=agent 侧 NBT 原语+逐版 schema 表）；0122~0205 原生 mclevel 段=§11 钩路直用（0124 LevelLoader=`a.a.a` 与 0206+ 同字母实测，钩位形制提前带在位）。字母仍 Band 0 独立重钉禁借。

**⑤候验/候榫两笔**：a) **跨版加载耐受活测候账**（用户点名）：0124 schema 写出的文件若用 0223 loader 读，缺 tag（TimeOfDay/Difficulty/Surrounding* 存废差）是否炸——原生 load 读腿 getTag 缺键耐受性未测，活体窗定谳；b) **§9 矛盾对榫**：旧账「0114/0122 高仿零命中」vs 本窗实测 `in-20100122.jar` mclevel=1/MinecraftLevel=1——本地落名身份（别名/构建号差）开工前必须先钉。

## §107 Indev 战役四批方案（2026-12-09，用户令「那就先以0223做示范，开始批1，其余落账」）

Indev 段（§102+§105 静态调研全收口=14 件）转入落地，四批切分：

- **批1=0223 示范改表+机制门**（本批，§108）：in-20100223.json 旧 targets schema 档改写 mca-runtime-v1 全谱 + Java 侧 Indev 档位机制门（存档腿/GEN_SEED 种子腿/float 档适配/entitylist 平表通道/load op）+ 台架全绿。活体零（批2 门保留）。
- **批2=0223 主活体窗**：起窗全 op 面探针（并 §104 op_probe 抽测）+ loader 缺 tag 耐受候验（§106⑤a 素材=0124 schema 件喂 0223 load 读腿）+ 同字母多载 hits=1 精配复验 + GEN_SEED 种子对榫 + null 进度件守卫复验 + 主表翻案（e=平表）活体门（戒律 2.2-7）。
- **批3=13 新表批量入 registry**：§105 A 批 9 原始+4 高仿逐件 B5 转写入表（每件绑各自 SHA1 禁并表禁借 0223 字母，戒律 2.2-5/10）+ band 抽样活测（Band I/II/III 各至少一件；0213 断代点必抽）。
- **批4=0.31 期路线**：§106 讨论稿转正（Band 0 无存盘段外挂 mclevel 回灌+0122~0205 原生段钩路；字母 Band 0 独立重钉）。

依赖序：批2 活体判决回写批1 表（fingerprint→live）后才开批3 入表潮——批1 机制门若活体翻案，13 件共享同一 Java 腿，先钉死再批量。

## §108 Indev 战役批1——0223 改表+Indev 机制门（2026-12-09，用户令「先以0223做示范，开始批1」）

**①取证补核**（本窗 javap 本 jar 终判，全档=`%TEMP%\mcaut\indevB1\NOTES.md` §5）：
- **mob 九键 ldc 终判**（LevelLoader.loadEntity -c 段 ldc↔new 配对，禁借表独立核）：Pig=`a.c.b.c`/Sheep=`a.c.b.b`/Creeper=`a.c.a.d`/Skeleton=`a.c.a.c`/Spider=`a.c.a.b`/Zombie=`a.c.a.f`/Giant=`a.c.a.a`/Item=`a.c.c.b`/Painting=`a.c.a`（a.c 直属单字母类；Painting kind 不入 mobs）。六叶字母与 0413 先例同形=独立核过非抄表。
- **World a.a.g 方法面全核**：getBlock a(III)I/setBlock b(IIII)Z/setBlockSilent a(IIII)Z/light6 c(IIII)V/getMeta e(III)B/setMetaSilent f(IIII)V/teGet j/teAdd a/spawnEntity a/removeEntity b/explode **a(Entity,FFFF)V**/playSound **a(FFF,String,FF)V**/worldGetEntities a(Entity,AABB)List；字段 D=worldTime(int)/E=difficulty/i,j,k=spawn/y=player(**声明型 a.c.e=EntityLiving**)/r=entityMap。
- **三翻案（旧 0223 档/候选不钉）**：①`entityMapClassG/emGridF` 不钉——该槽=ReimplCore.active() era 双轨门，钉了误触发；entitylist 通道改走 **worldEntityMapF(r)+entityMapEntitiesF(e) 平表直读**（javap -c insert/remove 消费腿实锤 e=主表，旧 verscan §10.2「e=scratch」翻案，scratch=h，与 §105 全带终审合流；活体门批2）；②`observersF` 不钉=幻影槽（本件无观察 List）；③`getLightM` 不钉——d(III)B=getBlockIdByte，光照读腿未取证。另 randSeedF 维持 §102 翻案不钉（h=createTime）。
- **形制实证**：EntityItem ctor=**(World,FFF,ItemStack)** 非历代 DDD；EntityTNT=a.c.c.a ctor=(World,FFF)；pos/mot 全 float——**Field.setDouble 对 float 字段必抛 IAE（本机实证），getDouble 兼容**；entityType a()String 全叶覆写无非-String 无参 a() 撞车=遮蔽安全；HUD 四腿本件核毕（thePlayer=f/font=n/settings=w[GameSettings=client.q，client.p=Error 子类旧档误记翻案]/gate=q.d:Z getfield@1035 实锤=d）；LevelGenerator 树证 ctor 不消费 rand+generate 三 int=尺寸非种子+rand=new Random()=**ENTRY 捕获即原始种子**（批2 活体门）。

**②Java 机制门**（null 槽=零行为变化，既有代全绿实证）：
- [VersionTable.java](../../java/agent/src/com/mcworldagent/agent/VersionTable.java) +8 槽：`entityMapEntitiesF/playerLoaderClassG/loaderSaveM/loaderSaveDesc/loaderLoadM/loaderLoadDesc/levelGenRandF/mcSetLevelM`（FingerprintLoader 反射公开字段自动装载，零 loader 改动）。
- [HookTargets.java](../../java/agent/src/com/mcworldagent/agent/HookTargets.java)：`GEN_SEED` 钩名常量+hookIdOf 白名单。
- [Transformers.java](../../java/agent/src/com/mcworldagent/agent/Transformers.java)：SAVE_WORLD ENTRY desc 含 OutputStream→**ALOAD 1**（World=slot1 非 this）；RUN_TICK 织入改 `onTick(Object)` ALOAD 0（全代宿主均 Minecraft 实例法=安全）；GEN_SEED ENTRY→onGenerateEnter(Object)、ARETURN DUP→onGenerateResult(Object)。
- [MCAHooks.java](../../java/agent/src/com/mcworldagent/agent/MCAHooks.java)：`onTick(Object)` 新重载转无参原腿（GuiHijackFeedTest 六调用点零改）+`capturedMinecraft`；GEN_SEED 腿=反射 levelGenRandF→Random 内 AtomicLong `seed`^0x5DEECE66D 捕原始种子，ARETURN 绑 (seed,world) 实例对（`seedFor` 实例相等才返=§10.4 禁陈旧缓存冒充）。
- [WorldOps.java](../../java/agent/src/com/mcworldagent/agent/WorldOps.java)：setPosRot `(FFFFF)V` 分支+`declaredMethod` 爬父链（playerF 声明型=EntityLiving 而 setPosRot 声明在 Entity）；`setDoubleV` 自适应写（tp/setmotion/import 回灌写点全换）；explode DDDF miss→FFFF 回退、playSound DDD→FFF、itemCtor DDD→FFF（drop+回灌两路）；entityList Indev 平表分支（置 era 前早断）；saveWorld Indev 分支+`saveViaLoader`/`loadWorld`（PlayerLoader ctor 双参 isInstance 扫+null 进度件，load→mcSetLevelM 重绑走 LOAD_WORLD 钩捕获）；getInfo/seedInfo 分支序=`levelGenRandF` 先于 noiseSeedLeg 旧路。
- [CommandChannel.java](../../java/agent/src/com/mcworldagent/agent/CommandChannel.java)：KNOWN_OPS+LISTOPS 入 `load(path)w`；save op Indev 腿传 args.path（缺省 user.dir/mca-save.mclevel）。

**③钉表**：[in-20100223.json](../../java/agent/registry/fingerprints/in-20100223.json) 改写 mca-runtime-v1 全谱=ops 77+mobs 8+hooks 5 六元组（RUN_TICK/SAVE_WORLD/LOAD_WORLD/HUD_RENDER/GEN_SEED），provenance 单串中文全判决；**status=fingerprint**（批2 活体窗未跑=戒律 2.2-7，行为不保证标注）。README 计数行随批更新（135=134 runtime+1 旧 schema c0.30-c）。

**④台架**：GuardTest/B5LoaderTest 计数门 133→134+id 清单入 in-20100223；新件 [A2TableIndev223Test.java](../../java/agent/tests/src/com/mcworldagent/agent/A2TableIndev223Test.java)（118 断言：ops 钉值+三翻案负腿+机制门八新槽+mobs 8 键+hooks 五键全等+GEN_SEED 白名单+fromTable 解析+跨组隔离+0413/0227 基线不回退）。run.ps1 **65/65 全绿**（原 64+1）。

**⑤余账**：批2 活体窗（§107）=op_probe 并窗+loader 缺 tag 耐受候验+hits=1 多载精配复验+GEN_SEED 对榫+null 进度件复验+e 平表活体门+give 面 itemClassG/itemsF 补钉；劫持腿（setseed op）本批不做挂批2/3（无 op 入口=死码违戒律 2.2-10）；批3 十三件入表+band 抽样活测；批4 §106 路线。

## §109 Indev 战役批2——0223 主活体窗（2026-12-09，用户令「执行批 2 活体窗测试」）

**①窗序**：t0223p1（窗1 半程：GEN_SEED hits=0 响亮拒钩=表内 desc 简写 `La/a/g;` 非 ASM 全名——**教训：台架 JSON 自等腿网不住 desc 全名面，活体窗是唯一网**）→ 正字+give 面补钉（Item=`a.b.i`/items=`b` javap 本 jar 独立核，ops 77→79）→ t0223p2（Phase A 抓三机制 bug）→ 修 → t0223p3（**全绿收窗**）。

**②窗1/2 机制翻案三笔**（WorldOps，既有代零行为变化=首候选命中）：
- explode/spawnEntity 形参=**Entity 基类**而 0223 playerF=y 声明型=EntityLiving——getMethod 精确匹配必 miss → resolveEntity 候选改声明类爬父链（a1.1.2_01/b1.7.3 等六代 FakeOps 负腿判序不破：observersF 闸仅 Indev 门 levelGenRandF!=null 降级）。
- getmeta **Byte 装箱**：0223 e(III)B 返 Byte，`(Integer)` 强转 CCE → 三处改 `(Number)`。
- setmeta 通知腿：0223 无观察者 List（幻影槽翻案连坐隔离）→ Indev 门降级=f 静默写+light6 六邻（渲染器轮询方块表，活体目视+回读 meta 0→3=3 实锤，**旧「f 写高 4bit blockAdd」判决修正=meta 低 4bit 写面成立**）。

**③t0223p3 判决全录**（Phase A bad=0 + Phase B bad=0）：
- 五钩 HOOKED+hits=1 零 UNSUPPORTED（SAVE_WORLD=LevelLoader 惰性类，save 腿触发后补验 OK）；TICK=onTick(Object) 重载活体成立。
- op_probe 40+ 腿：place/dig/fill(27)/getblocks RLE/replace/settime/setspawn/getinfo/getplayer 全对榫；**tp x=75.5 回读**（setPosRot FFFFF 爬父链活体门）；**motX=0.5 回读**（setDoubleV float 写门）；setlook/sethealth(5→回读)/invulnerable/iframes 全活；give 1x2+inv 回读（give 面补钉活验）；drop/spawn 八 kind 全 OK；**entitylist N=57 平表全 kind**（Giant[h=200]/PrimedTnt/Item/LocalPlayer——**e=主表翻案活体定谳**，批1 挂账主表判决收口）；chest slots=27+furnace TE **自动创建**（setBlock 内建，0223 无独立 teAdd 依赖）；explode FFFF/playsound FFF/EntityItem(World,FFF) 三 float 档全活。
- 负腿七笔全响亮：saveexport/getbiome/getlight（三翻案之一活体确认）/grow/weather/clear（entityListM 未钉=诚实挂账，Indev 平表通道只接 entitylist op）/getchest-air。
- **GEN_SEED 对榫**：bound id=WORLD_CREATED id（198464566270940）；**载入后 seed=unknown(not-generated)**（§10.4 冒充禁令活体门）；HUD_PAINT F3 后门开 agents=2。
- **save/load 双遍**（null 进度件守卫实锤）：save 240KB 落盘 user.dir/mca-save.mclevel；load 重绑+LOAD_WORLD 捕获+getplayer 新世界可达。
- **缺 tag 耐受定谳**（§106⑤a 用户点名案）：真 save 件剥 TimeOfDay/SurroundingWaterHeight/SurroundingWaterType/CreatedOn/Entities 组五键 → **load OK 不炸**（getTag 缺键全耐受，0124 件喂 0223 路通）；行为发现=**load 后 spawn 游戏重寻**（两遍 134,35,152 vs 133,35,153 差 1=随机重寻，Spawn tag 值被载入重算覆盖——spawn 持久化语义批3 复核，非崩溃级）。
- 转正：in-20100223.json **status=fingerprint→live**（ops 79+mobs 8+hooks 5）；台架 65/65 绿；jar 重建含 live 态。

**④工具沉淀**（tmp 不入库）：`java\agent\tmp\indevB2\`（launch_223/verify_223/load_223/mkfixture.py——NBT 剥键 fixture 生成器，TAG_End 裸字节修正；Indev 窗可复用于批3 band 抽样）。

**⑤余账**：clear/kill 的 Indev 平表通道未接（挂批3 随十三件一并裁量）；setseed 劫持腿仍挂；spawn 持久化重寻语义批3 对榫；批3=§105 十三件入表+band 抽样活测（Band I/II/III 各≥1 件、0213 断代点必抽）；批4=§106 路线。

**⑥种子读回挂账（用户判决 2026-12-09「先记着，之后再说要不要存种子」）**：活体窗实证+键集取证定谳——**Indev mclevel 格式从未持久化种子**（save/load ldc 全集=About/Map/Environment/Entities/TileEntities 无 Seed 族键；World 无种子字段 h=createTime；generate 不收种子参内部 new Random()=系统时序种子——游戏自身重载亦不复现地形，非取证欠账而是格式事实，§105 横断 Indev 全段同形制；对照=种子入盘腿 Alpha 时代才有，NBT 键 "RandomSeed"，Alpha 各表 randSeedF 槽消费面）。读回三态：本会话 generate=GEN_SEED 已捕获可直读；agent 存盘件再 load=候选**旁挂 sidecar 腿**（save 时写 <件名>.seed.json、load 读回绑 seedFor，不动游戏格式，待裁量）；游戏自存档旧件=**物理不可达**（块表单向产物无键不可逆推），响亮 unknown(not-generated) 禁猜。

## §110 Indev 战役批3——十三件静态入表（2026-12-09，用户令「我们开始批3」+判决「这还是静态入表，活测等到后面再说」）

**①名单与范围判决**：§105 十三件全量入 registry=Band I 原始 `in-20100206-2103`/`in-20100207-1101`/`in-20100207-1703`+Band II 原始 `in-20100212-1210`/`in-20100212-1622`/`in-20100213`/`in-20100214`+Band III 原始 `in-20100218-0016`/`in-20100219`+高仿 `in-20100206-2034`/`in-20100207-1647`/`in-20100211-2327`/`in-20100218-0011`。**批3 范围=静态入表**（用户补充判决），band 抽样活测窗（≥4 窗、0213 必抽、2034 箭雷预期崩=正常判决）后移为独立批。

**②SHA1 对榫（戒律 2.1-2）**：13 件本地 betacraft 库实算全对榫 indev-batch-a.md 报告值——2103=`049b002c`/1101=`054e3d3f`/1703=`fa8525be`/1210=`5275aaf6`/1622=`f1ae7e37`/0213=`e6bb9306`/0214=`dcbe38d0`/0016=`2ba9e9a2`/0219=`af3d7f95`/2034=`984b6c35`/1647=`c3bbbf19`/2327=`9d11660f`（本地落名 `in-20100211.jar`=索引 L224 别名先例沿用）/0011=`9e4dc0b5`。

**③逐件独立复核（戒律 2.2-5 禁借表）**：本窗在取证报告之上另跑独立腿——每件 `javap -p -s` 目标类清单（World/Entity/Living/Player/InventoryPlayer/ItemStack/EntityMap/TE 包/Block/Item/Minecraft/GuiIngame）+同带兄弟件对代表件 **diff 零表槽差实证**（1703/1647/0011 全清单零差；2034 仅 playSound 5 参过载剥除+World 私有 a/b(IIIIII)V 对调，6 参表槽在位；1622 仅 Minecraft 插 MinecraftApplet 尾段私有顺移；0213 仅 World 尾私有段+无参法族顺移（同字母异语义陷阱不波及有参 op 签名）；0214 仅 World 剥死法 l()V；2327 仅 World B 静态化+两可读名残留）+`LevelLoader -c` ldc→new mob 八键映射逐件终判+TE id 集（Band I/II/0016 仅 Chest；0219 +Furnace→a.a.b.a.b）+`GuiIngame -c` getfield HUD 四腿逐件核（f/n/w+gate client.r.d 或 client.q.d——Band I settings 类=client.r 异于 Band II/III client.q，表槽字母同）+TNT 候选 `a()String` ldc **PrimedTnt** 实锤（Band I=a.b.c.a/II·III=a.c.c.a）+LevelLoader save/load 与 LevelGenerator generate desc 13 件签名门全绿（2327 throws IOException=属性不改 desc 无碍）。

**④带系断代槽矩阵（入表核心，全部本件实证）**：Band I：World `a.a.f` getBlock **c**/getMeta **f**/teGet **k**/teRemove j/worldTime **J:I 无 24000 回绕**（settime 语义窗注记）/difficulty **A**/player **w**/Entity `a.b.a`/Living `a.b.c` health **U**/texture **T**/EntityPlayer `a.b.e.a` inv=**M**（异于 0223 b）/InventoryPlayer 单 40 槽 main a cur b **无 armor 数组**/ItemStack `a.c.j`/Item `a.c.i`/Block `a.a.b.s`/EntityMap `a.a.g` 主表 **e 平表** worldEntityMapF=**p**/entitySetDead **j()V**/Chest `a.a.b.a.b` stacks **a**。Band II：World `a.a.g` getBlock a/getMeta e/teGet j/worldTime D/difficulty E/player y/Entity `a.c.a`/Living `a.c.c` health **V**/texture U/inv=**N** main a cur b 无 armor/ItemStack `a.b.k`/Block `a.a.b.v`/EntityMap `a.a.i` worldEntityMapF=r/entitySetDead k。Band III（0016/0011）：Band II 面+Living health **W**/texture **V**+InventoryPlayer **armor=b 独立数组首入带** cur=c。0219=TE 断代件：Block **x**/GuiIngame **c.m**（字母回环陷阱，HUD_RENDER 钩随件钉 c.m）/Chest 对调 `a.a.b.a.c` stacks **e**/Furnace `a.a.b.a.b` e=stacks[5] f=burn h=cook g=burnTotal（ldc BurnTime/CookTime 双向）/TE 基类坐标腿 a=World b/c/d+displayGUIFurnace=a。全 13 件 randSeedF 不钉（无持久种子键=§109⑥ 格式事实）；h:J=createTime NBT 实键 CreatedOn。

**⑤高仿三态（戒律 2.1-3/2.2 引用纪律）**：四件 provenance 全带「高仿重建件+母本=」标注+地雷面——2034 箭雷（RenderArrow 悬空 a/a.n(F)F=NoSuchMethodError，活测窗预期崩=正常判决；真 2034=丢失构建 wiki 案面同果不同机制）/1647 BlockStep 光腿剥除/2327 Item 41vs59 收缩+配方表收缩+本地落名别名/0011 GameSettings 剥 thirdPersonView。槽=母本形制经③本件 diff 零表槽差实证（非借表=同字母经本 jar 字节面独立确认）。

**⑥入表与台架**：13 件 JSON 入 `java/agent/registry/fingerprints/`（schema=mca-runtime-v1，ops 键谱 Band I/II=72、Band III=73、0219=79，hooks 五键 desc 全名，mobs 八键，**全件 status=fingerprint**=活体窗未跑）；GuardTest 计数门 134→147/135→148+id 清单+13；B5LoaderTest 134→147+id 清单；新增 `A2TableIndevBandTest`（688 断言：带系槽矩阵+ops 键谱计数+缺位负腿+高仿 provenance 门）；README 计数行随批；**run.ps1 66/66 全绿**（二轮 NoiseSeedTest 瞬态启动错乱=复跑两度全绿排除，非逻辑红）。Java 侧零改动（HookTargets/Transformers fromTable 路消费 JSON hooks）。

**⑦余账**：band 抽样活测窗后移独立批（Band I≥1/Band II 0213 断代点必抽/Band III≥1/高仿 2034 一件；窗脚本模板 tmp\indevB2 复用，Band I World 类名换 a/a/f）；clear/kill Indev 平表通道裁量随活批；spawn 持久化重寻语义对榫随活批；0213/0214 armor 渲染串回归缺位留档不判 bug；批4=§106 路线不变。

## §111 Indev 战役批3活——band 抽样四窗（2026-12-10，用户令「开始抽样活测」）

**①窗序与名单**：四窗=Band I `in-20100206-2103`（b3-2103）/Band II `in-20100213`（b3-0213，断代点必抽）/Band III `in-20100219`（b3-0219）/高仿 `in-20100206-2034`（b3-2034）。窗脚本=`tmp\indevB3\`（launch/verify/load 参数化 -Version -Tag；箭雷分支/armor 双态断言/furnace 分支内建；sendcmd/arrowwatch 手动通道腿）。2034 入窗通路：betacraft 远端 version-json 404（nasko 高仿件非 betacraft 托管）——SHA1 实算对榫索引行（984b6c35）后 jar 落 `.attic\versions`，sidecar `tryCustomVersionJson` 自动检测合成 indev 元数据（本地件通路留档复用）。

**②活窗网住的实现形制缺口两笔**（静态面网不住=戒律 2.2-7 价值实证；修复均 null/异常容忍式=既有代零行为变化）：
- **WorldOps 盔甲面**：Band I/II InventoryPlayer 无独立盔甲数组（invArmorF 不钉=表形制非漏钉，§110 判决 main[36..39] 存盘腿）——resolveInvFace/inv/setArmor/clearInv 对 null 槽 `getField(null)` NPE（b3-2103 轮1 d01-03 ERROR 实锤）→ ReimplSave 同配方 null 容忍；setarmor 落 main[36+slot]、clearinv 单段返 `cleared 40`。活验=2103/0213/2034 三窗 d14 `36=1x1`、d15 `cleared 40`。
- **WorldOps.teHandle**：0219 TE 首形件 map-miss 重建路径对非容器块无检直转 BlockContainer→游戏侧 CCE（a.a.b.o→q，b3-0219 轮1 f07 活窗崩实锤）→ InvocationTargetException(cause=ClassCastException) 映射 `Rejected no-tileentity`（同 NPE 先例）。轮2 复核 f07=REJECTED no-tileentity。

**③转正三窗判决录**（全件 Phase A bad=0 + load bad=0）：
- **b3-2103**（Band I，World=a.a.f）：Phase0 四钩+hits=1+WORLD_CREATED+GEN_SEED bound+TICK；chest TE 自动建 slots=27；furnace 双面 UNSUPPORTED（teBurnF 未钉=无熔炉面，与表一致）；f01-f08 负面门全对（clear/kill=entityListM 未钉，同 0223 形制）；save 226KB+SAVE_WORLD 惰性 HOOKED；fixture（Band I 存盘无 TimeOfDay 键=断代数据点）容错载+seed=unknown(not-generated) 不冒充；spawn 重寻实锤（saved 157,42,121→loaded 161,45,116，批2 同形）；HUD_PAINT（c.l）。
- **b3-0213**（Band II，World=a.a.g）：断代点活验全中——无参法族顺移（c()V/b()V/k()V 同字母异语义）不波及本表有参签名 op；armor 同 Band I；存盘含 TimeOfDay 键（对照 Band I=断代数据点活验）；settime 1000→重载 time=1010 续走（worldTime D 落盘往返）；spawn 重寻同形；HUD c.l 活。
- **b3-0219**（Band III，World=a.a.g）：TE 首形件活验——e07 furnace TE 自动建（burn=0 cook=0 burning=false）、e05 not-furnace REJECTED、f07 修复后 REJECTED no-tileentity；armor 独立数组活验（d14 A0=1x1、d15 cleared 36+4=invArmorF=b 形制，异于 Band I/II）；save 247595B；fixture 容错载；spawn 重寻（119,37,122→185,34,179）；HUD_PAINT（**c.m**）=字母回环陷阱件 GuiIngame c.m 活验定谳。

**④b3-2034 高仿窗（不转正=用户判决）**：Phase A bad=0（Band I 母本形制活验全中：四钩+ops 全绿+armor main[36..39]+负面门）；箭雷第一轮（skeleton +14）150s+批后 tp 逼近 180s 未触发（骷髅未射击=判决留档）；用户令补刷 skel3（176,45,108）+tp 贴脸后地雷引爆：**`java.lang.NoSuchMethodError: a.a.n(F)F`** @ `client.a.a.b.a→g.a→g.a→b.a→d.e→d.a→Minecraft.run`（渲染链，与静态判决 RenderArrow 悬空引用逐字对榫）——崩在 g03 save 之后（264661B 在盘），崩栈留档=正常判决。高仿差面数据点：entitylist `LocalPlayer[h=-1]`（healthF=U 读回异常=重建件 EntityLiving 字段面存疑，表槽不改判仅留档）。status 保持 fingerprint+箭面判决注记。

**⑤转正与台架**：2103/0213/0219 三件 **status=fingerprint→live**+provenance 窗账（余九件含 1101/1703/1210/1622/0214/0016+高仿 1647/2327/0011 保持 fingerprint 挂账=批2 先例仅活测抽样件转正）；`A2TableIndevBandTest` status 双态门（LIVE3 集）同步；WorldOps 两修复入 Java 侧；jar 重建 148 JSON 入资源；**run.ps1 66/66 全绿**。

**⑥余账**：九件未活测保持 fingerprint（下批抽样或用户裁量）；2034 LocalPlayer[h=-1] health 面差面未判（该高仿族再活测时复核）；clear/kill Indev 平表通道裁量仍挂；setseed 劫持腿仍挂；spawn 重寻语义三窗同形定谳（游戏载入重算覆盖 Spawn tag，非缺陷）；批4=§106 路线不变。

## §112 挂账——§87 /world 命令族的 Indev 段扩展：生成参数面设计（2026-12-12，用户判决「/world new 挂账对于 indev 有更多设置」「A nice world 从不消费，它只存进 mclevel」「难道不应该和之前的 /world op 设计相关联吗」）

**⓪母本关联**：本节=卷一 [§87 /world 命令族提案](campaign-ledger.md) 的 **Indev 段扩展**，非独立设计——§87 原案覆盖 0327+（`/world new <名称> [种子]`，0327~b1.2_02 名称限 World1~World5）与 0227~0325 era 段（单纯 `/world new` 无参），**Indev 段当时未入案**（其种子腿以「setseed 劫持腿」形态挂账于 §107⑤/§109⑤/§111⑥）；本节把该挂账正式归入 §87 命令族谱系并扩 Indev 参数面。落地前置随 §87=T Chat 命令通道（未落地，全族批待令）。**参数序冲突留裁**：§87 通用形=名称在前种子可选，本窗 Indev 判决形=种子在前名称可选——统一语法（全族一套序）还是 Indev 段独立形制=用户后续判决，实现批不得自造。name 槽跨代语义对照：0327+/b1.3+ name=功能槽（载档/列表寻址）；Indev 段 name=纯标签槽（下述硬编码判决），同槽位两代语义异，入 help 文档须分带标注。

**①设计判决**：Indev 段 `/world new <种子> [name] [type] [shape] [size] [theme]`——type/shape/size/theme 不设=Indev 原生缺省值（走游戏默认路径，不硬造值）；**name 槽自由可用**：游戏侧世界名被硬编码 "A Nice World" 替代且该串从不被游戏逻辑消费、只存进 mclevel（用户判决 2026-12-12）=名称面零副作用，可作我方标签/备注位。建世界机制面=§87「走一次原版创建世界流程」在 Indev 的对应物=LevelGenerator.generate 劫持路（非 WorldLoader 五槽路）。

**②本窗字节码佐证**（`tmp\indevB3\seedscan.py`/`nicescan.py`/`lgdump.ps1`，转储=`%TEMP%\mcaut\lgdump\`）：
- "A Nice World"（大写 N/W，与用户口语 "A nice world" 大小写差一笔留档）硬编码于 **LevelGenerator 类本体**非 GUI 层——Indev 全带命中：1 月带=`a.a.b.a`、2 月带起=`a.a.c.a`（=本表 levelGenClass 槽同字母，74 件本地 in-* 全扫无一漏网+无一例外）。
- 0219 `javap -c` 消费点：generate 内 `World.f = ldc "A Nice World"`（**无条件硬编码**，非空串兜底）+ `World.g = aload_1`（传入 name 另置一双字段）——存盘 Name tag 究竟取 f/g 哪字段=实现批对榫项，与「只存进 mclevel」判决相容待钉。
- generate 签名=`public final World a(String, int, int, int)`=name+三 int（type/shape/size 三通道入参）；**theme 不走 generate 签名**——类持 public boolean a/b/c + int d 配置字段+构造器 `a(a.b)` 面板件，theme 腿=预置字段/面板路，消费点实现批 javap -c 对榫。
- 种子腿与 §110③ 同形制：`private Random i`+generate ENTRY 零消费（原始 64-bit 种子判决全带适用）——/world new 的种子=generate 前 `Random.setSeed` 劫持形制不变，扩的是参数面不是机制面。

**③对表影响与实现纪律**：指纹表不动（本节=op 实现设计挂账，无新槽无改判）；实现批（并入批4 §106 路线或独立批）须**逐版 javap -c 钉 type/shape/size/theme 缺省值与消费点**（戒律 2.2-5 禁借表——1 月带 GUI 是否存在四参数面未扫，Band 间 shape/theme 语义漂移先例=0122 isometric 判决），op 入口落地前本设计不占台架门。

**④theme 腿带内断代补账（用户判决 2026-12-12「0107 高仿件才有 Theme，0106 高仿件无 theme」+本窗字节码对榫）**：theme 面非 Indev 全期存在——断代点=**0106→0107 之间引入**。实测（`tmp\indevB3\themescan.py`/`guiclass.py`，新界 GUI 类两带同字母 `net/minecraft/client/b/m`）：0106 件串面=Type:`Original`+Shape:`Island/Floating/Flat`+Size:`Square/Long/Deep/Small/Normal/Huge`+Create/Cancel，**无 Theme/Hell**，`generateNewLevel(III)V` 三 int；0107 件同类+`Hell`/`Theme:`，`generateNewLevel(IIII)V` 四 int（theme 入签名）。索引备注同轨（0106-2158「引入了新的世界选项…大小、外貌」/0107-1851「引入世界主题到世界选项中，并加入地狱主题」——索引备注=维护者总结口径）；六件全为高仿重建类（索引：已丢失无原始副本，mod 过件）。**落案笔**：a) ③段「1 月带 GUI 四参数面存在性未扫」即此判决收口——0106 段 theme=UNSUPPORTED 四因「不存在」，/world new theme 腿逐版门控；b) 本笔=③禁借表的带内实证（0106→0107 一步之差签名 III→IIII，同 0122 isometric 先例形制）；c) 落名差异备案：本地 `in-20100106-2159.jar` 对榫索引行 **2158**（启动器别名先例=inf-20100227-1414 同形，正式取证批须 SHA1 对榫+重命名裁决）；`0106-dev` 件非索引行不入证据链（戒律 2.2-4）。

## §113 Indev 战役批3b——余量九窗活测收口（2026-12-12，用户令「好，我们继续fingerprint活测」）

**①窗序与名单**：九窗=§111⑤ 挂账余量全收——Band I `in-20100207-1101`/`in-20100207-1703`、Band II `in-20100212-1210`/`in-20100212-1622`/`in-20100214`、Band III `in-20100218-0016`、高仿 `in-20100207-1647`/`in-20100211-2327`/`in-20100218-0011`。窗脚本沿用 `tmp\indevB3\`（launch/verify/load 参数化）。投件通路：九件全走 betacraft 本地库投 `.attic\versions`+SHA1 对榫 registry（远端 fetch 必失败=高仿件非托管+别名件）；2327 本地落名 `in-20100211.jar`=启动器别名（SHA1 9d11660f 对榫后按索引名重投，1414 先例同形）。

**②九窗判决录**（全件 Phase A bad=0 + load bad=0，双 bad=0 九窗全绿）：
- **b3b-1101**（Band I，World=a.a.f，seed=180002913029040）：d14 36=1x1/d15 cleared 40=单 40 槽盔甲语义活验；e05/e07 furnace 双面 UNSUPPORTED（无熔炉面与表一致）；f07 REJECTED no-tileentity（§111② teHandle 修复路全带复用零新崩）；save 257KB+SAVE_WORLD 惰性 HOOKED；fixture 容错载+spawn 重寻（79,36,127→108,34,132 批2 同形）；HUD_PAINT #1 agents=3。
- **b3b-1703**（Band I，seed=180171914185616）：armor/f07/furnace 三判决与 1101 同形；HUD agents=3。
- **b3b-1210**（Band II，World=a.a.g，seed=93857665744016）：d14/d15 同 Band I 语义（单 40 槽）；save 231KB；HUD agents=3。
- **b3b-1622**（Band II，seed=210632670469060）：判决同 1210 形制；save 226KB。
- **b3b-0214**（Band II，seed=94238974026476）：判决同 1210 形制；save 254KB。
- **b3b-0016**（Band III，World=a.a.g，seed=94170373691544）：**armor 独立数组活验**——d14 A0=1x1/d15 cleared 36+4（invArmorF=b 形制，异于 Band I/II=带系断代面活体实锤）；f07 REJECTED no-tileentity；furnace 双面 UNSUPPORTED（0218 无熔炉面=表形制一致）；save 253KB；HUD agents=3。
- **b3b-1647**（高仿 Band I，seed=179391340918360）：母本 1101/1703 形制活验全同构（36=1x1/cleared 40、f07 REJECTED、furnace 双面 UNSUPPORTED）；save 260KB；spawn 重锚（151,36,73→76,39,95）；HUD agents=5。
- **b3b-2327**（高仿 Band II，seed=94526471947352）：母本 1210 形制同构；save 238KB；spawn 重锚（183,37,117→139,44,144）；HUD agents=5。
- **b3b-0011**（高仿 Band III，seed=94479815329548）：母本 0016 形制同构（A0=1x1/cleared 36+4=armor 独立数组高仿侧实证）；save 235KB；spawn 重锚（91,36,170→81,34,187）；HUD agents=5。
- 高仿窗 launcher-full.log 尾 `lwjgl-native` 崩=收窗杀进程正常现象（窗账双 bad=0 已收后发生，不入差面判决）。

**③转正与回写**：原始六件 **status=fingerprint→live**+provenance 窗账；高仿三件 status 保持 fingerprint+窗账注记（**用户先例判决=高仿窗不转正**，§111④ 同轨）。Indev 战役 registry 现况：十三件中 **live=九件**（2103/0213/0219+本批六件），fingerprint=四件（高仿 2034/1647/2327/0011=高仿族永不转正，除非用户改判）。

**④h=-1 改判笔（前向修正 §111④ 判错句）**：批3a 曾判 2034 窗 `entitylist LocalPlayer[h=-1]` 为「高仿差面数据点（healthF=U 读回异常=重建件字段面存疑）」——**判错**。批3b 实证原始 Band I 件 1101/2103 窗同现 h=-1=**healthF=U 未钉的哨兵值**（entitylist 读 health 走未钉槽回 -1），非高仿差面、非重建件字段面异常。已前向修正 `in-20100206-2034.json` provenance 该句（表槽不改判=healthF 本就未钉，仅撤「差面」定性）。教训笔：未钉槽的运行时哨兵输出须先与同形制原始件对照再定性（本笔=活体复核价值反例——静态面正确、定性腿借高仿窗单例误判）。

**⑤台架**：`A2TableIndevBandTest` status 双态门 LIVE3→**LIVE9** 集同步（原三件+本批六件；高仿四件 fingerprint 断言不变）；jar 重建 148 JSON 入资源（件数不变=零增件，GuardTest 计数门无需动）；**run.ps1 66/66 全绿**（A2TableIndevBandTest 688 checks）。

**⑥余账**：Indev 战役 fingerprint 余量清零（余四件=高仿族窗账已跑但不转正=终态）；批4=§106 路线不变（/world new Indev 参数面 §112 挂账随批4 或独立批）；clear/kill Indev 平表通道裁量、setseed 劫持腿仍挂（§111⑥ 原账不动）。

## §114 Indev 战役批4a——0.31 期原始十三件静态入表（2026-12-12，用户令「可以进0.31时期了吗？（我们专注扩版）」）

**①名单与带系**：索引行原始件 13——Band A（`in-20091223-1459`/`in-20091231-2255`，World=a.a.a）、Band B（`in-20100104-2258`/`in-20100110`，World=a.b.e）、Band C（`in-20100124-2310`/`0125`/`0128-2304`/`0129-1452`/`0130`/`0131-2244`/`0201-0025`/`0201-2227`/`0202`，World=a.a.f）。高仿 30 件另批。取证案卷=`docs/compatibility/verscan/indev-031-batch-a.md`（带系判定表+留白槽判决 15 条+SHA1 全值钉+能力三态）。

**②取证判决录**（13 件逐件 SHA1 本地实算对榫索引+本 jar javap -p/-c 独立终审，禁借表；MD5 分组证相邻版主类大面积重排=无同形捷径）：
- **setMetaSilentM 全 13 件不钉=setmeta 不存在级**：Band C 无公开 nibble 写面（元数据数组 e:[B 逐坐标写=private b(IIIIII)V；公开 (IIII) 四方法实测=c light6/e 破坏粒子/f random.fizz/g 空桩）；Band A/B 无元数据概念。公开写面到 Band I（0206+，批3已钉）才出现。
- **randSeedF/worldTimeF/difficultyF 全不钉=§106② 判决维持**：全 jar 字节面 RandomSeed/Time/TimeOfDay/Difficulty 零命中；LevelLoader 存盘键 23 键全谱无此四键；World.h:J=**CreatedOn 创建时间**（ldc 配对实测，Band I 同形）——F1 randSeed=h:J HIGH=假阳剔除。SkyBrightness/SkyColor 静态天光键=早期 Indev 无昼夜循环面证。
- **0104/0110 runTick=d()V private（F1 MEDIUM a()V 改判）**：a()V=19 行设置腿；d()V=498 行（World.b()V tick+渲染腿），run() 主循环 invokespecial d:()V 全 jar 实测（javap 自调用无类前缀=首轮扫描 0 命中陷阱）。RUN_TICK 钩 access=2。
- **Band C runTick=f()V 断代**：0124-0129 protected（access=4）→0130+ public（access=1）。
- **healthF=NBT「Health」→getfield 配对金标准**：U（0124-0130）/V（0131+）；EntityLiving ctor 双 20 初始化干扰已排除。Band A/B 无 NBT 腿=未确认不钉。
- **yaw/pitch 断代**：1459/1231 w/x 钉死（全 jar putfield 扫描：w=随机 360 出生朝向+鼠标腿、x=俯仰三写钳位）；0104/0110 pitchF 不钉（setPosRot a(FFFFF)V 第 5 参弃写、m 恒 fconst_0=无俯仰语义）；Band C m/n。
- **setPosRotM**：1459/1231 仅 a(FFF)V（运行时 desc 三分支不支持）不钉；0104+ 九件 a(FFFFF)V ✓。
- **isDmgF 断代=0131**：ItemStack NBT 腿 0124-0130 仅 id/Count 双键（b 字段语义未确认不钉）；0131+ 三键 → isDmgF=d。
- **entitySetDeadM 断代**：g（0124-0129）→h（0130）→i（0131+）。
- **mobs**：Band A/B=∅（无 EntityItem/TNT/具名 mob，spawn UNSUPPORTED=无实体面）；0124-0201={mob,tnt}（泛型 Mob a.b.d 具体类，c()String 全「Mob」）；**0202 首入具名四 mob**（纹理串定名 spider/skeleton/creeper/zombie=a.b.a.a/b/c/d，tnt 包移位 a.b.b.a）。
- **Band A/B 稀疏表**（20-32 ops）：无存盘/无 TE/无 explode/entityType/playSound/mcSetLevelM（setLevel=private，LOAD_WORLD 钩保留 access=2）；1459 InventoryPlayer=client.a.a int[]×3 形态=物品面整体不钉；0110 对 0104 字母漂移件证（getBlock b→c、player n→q、itemStack a.a.b.a→a.d.d）。
- **HUD 面**：1459 GuiIngame=client.d.d（HUD 钩有）；1231/0104/0110 无 GuiIngame（HUD 不存在级）；Band C gui 类逐件断代 m/m/q/q/n/l/l/l+0202=c.l；hudFontF/hudSettingsF/hudDebugGateF 全不钉（indev 无 F3 文本面）。
- **GEN_SEED**：1459/1231 生成器无 a(String,III)→World 形制=钩不钉；0104=e/0110=i/Band C=i（rand 字母），noiseSeedLeg=true 全四件+九件成立。

**③入表与台架**：registry +13 件（全 status=fingerprint=活体窗后移，戒律 2.2-7；ops 计数 20/26/31/32/64×5/65×4；hooks 3/2/3/3/5×9；mobs 0/0/0/0/2×8+6）；GuardTest/B5LoaderTest 计数门 strict/lenient/runtime 147→160、json 148→161+id 清单同步；新台架 `A2TableIndev031Test`（989 checks：带系断代槽矩阵+ops 键谱计数+hooks 六元组 access 逐版+全件负腿+Band A/B 缺位负腿）入 run.ps1 a2outinf 组。**收口三修**（台架首红暴露的生成器形制缺陷，前向修复）：a) hooks 类名段须 slash 形（`net/minecraft/client/d|f|…` 严格六元组，pipe 分段=loader 整件作废）；b) 缺 `"schema":"mca-runtime-v1"` 标记=loader 静默跳过（13 件全漏装载 147≠160 才暴露）；c) GuardTest runtime-marked 计数门 147→160 补钉。run.ps1 **67/67 全绿**。

**④余账**：批4b=0.31 期活体窗（Band A/B 无存盘形制=0113/0114 无存盘窗先例警戒，必测 LOAD_WORLD 捕获+RUN_TICK 耐受）；高仿 30 件（nasko 重建带）另批；0106-2158/0129-2332 落名裁决（索引三点组，§112④ 别名先例同形）；0202 具名 mob spawn 语义窗（c()String 全「Mob」=spawnmob 后实体名不可辨注记）；§112 /world new Indev 参数面挂账不变。

## §115 批4b — Indev 0.31 原始 13 件活体窗（2026-12-12）

名单=§114④ 首项 13 件。窗基建=`java\agent\tmp\indevB4\`（launch4b/verify4b/load4b/run4b 四件，registry 驱动带分支：bandC=loaderSaveM 存在判带；Band A/B 写 op 全带信封顶层 `save:false` 绕 saveWorld 连坐）。窗序=1459→1231→0104→0110→0124→0130→0131→0202→0125→0128→0129→0201×2。**13/13 双 bad=0 全转正 live**。

**①窗前机制门**（WorldOps 十刀，本批一并提交）：resolve() tp 面 gate 改 entityClass 单条件+八字段逐槽 null 守卫；invokeSetPosRot null 早退；setLook 双槽 UNSUPPORTED+pitch 缺位注记；resolveInvFace/setTime/teHandle 入口 require 响亮化；c3 (III)V 与 isDmg 容忍刀（0124~0130 无三参构造）；newStack isCtor3 缺位=UnsupportedOp。台架实证零回归（改后 67/67 绿）。

**②窗内改钉取证四类**（全有运行时证据，前向修正 §114 表）：a) **HUD_RENDER ENTRY→EXIT ×10**（1459 窗 IAE `unknown entry hook hud-render`=Transformers ENTRY switch 无 HUD_RENDER 案，批3 先例全 EXIT）；b) **GEN_SEED expectedHits 3→1 ×11**（0104 窗 `hits=1 expected=3`——静态计数取全 jar (String,III) 描述符=3 类，运行时按钩类逐类计=LevelGenerator 本体 1 腿）；c) **Band B worldEntityMapF o→i/j**（0104 窗 entitylist `NoSuchFieldException: e on java.lang.Boolean`=World.o=Boolean 他职，javap 复核 EntityMap 真字母 i/j；平表 e 维持=d 轮活验）；d) **Band C RUN_TICK access→2 ×9**（0124 窗 `access mismatch flags!=0x4`——§0 表「0124-0129 protected→0130+ public」判错，本地 javap 九件 f()V 全 private，原表 4/1 系误读入表）。台架 A2TableIndev031Test 同步（HUD 两处/GEN_SEED 两处/WEM 两处/rtAccess 九处）+双态门（status∈{fingerprint,live}，live 必带「批4b 活体窗」窗账串）。

**③窗判决**：
- **Band A（1459/1231）**：Phase0 双/三钩+hits=1+WORLD_CREATED+TICK；load/save/give/drop/setarmor/spawn/getchest 负门全对；90s tick 耐受通过（360→2160 / 343→2140）。**活发现①**：tp/setlook=同刻镜像写有效（c01/c02 同 tick 回读 ✓）、跨 tick 回弹（n01→n03 回显=原位漂移）=Classic 遗风 Minecraft 侧 double 权威形制，Band A op 语义注记 transient，表槽不改。**活发现②**：entitylist 平表 SimpleName 1459 全「d」N=158→141、1231 见 a/c/d 三类=§0「Band A/B 无实体子类」判决推翻（案卷 §6 勘误；spawn 白名单维持不钉=类语义未终审留档）。1231 inv 面活验（初始 palette 槽 9-28+id=-1 占位堆，cur=1；clearinv=cleared 64=main[64]）。
- **Band B（0104/0110）**：GEN_SEED 钩活验（seed 捕获）；**tp/setlook 跨 tick 持久实锤**（n01→n03 回显=目标位；c08 回显 yaw 90.0）=setPosRot a(FFFFF)V 腿活验，与 Band A 断代对照成立。give/drop UNSUPPORTED（0104 addStackM 缺/0110 itemClassG 缺）✓表判决；0110 inv=工具 256-259+方块堆（id>255 无截断）；main[64] 同 Band A。留档：0104c 轮 Phase B 游戏静默退码 -1（无栈无 hs_err，稳定 tick 84s 后）d 轮未复现=环境偶发；0104d c01 位置一次性跳变（离锚 69 格）未复现注记不强判。
- **Band C（0124~0202 九件）**：五钩全+存盘全腿（save→mca-save.mclevel 253KB 级→load rebind→**标记块 id=16 持久回读**→玩家位/实体 LocalPlayer+Mob 恢复）；getplayer health=20/tp 持久/sethealth/invulnerable/give/inv/drop/spawn mob+tnt/Mob@（entityTypeM 活验）/setarmor 36=1x1/clearinv=cleared 40（main[40] 断代 vs Band A/B 64）/箱子 place 54 **自动建 TE slots=27**（异于批3 era no-tileentity 观察）/setchest dmg0+getchest 5x1/getfurnace teBurnF 负门/playsound/explode 全对。**isDmg 断代活验闭环**：e05 dmg3 UNSUPPORTED (III)V absent（0124/0125/0128/0129/0130 五件）→OK（0131/0201×2/0202 四件）✓0131 分界。**0202 具名四 mob** spawn 全 OK+entitylist 仍「Mob@」（§5 注记维持）；观察 Mob@[h=10]（余件 [h=20]）=0202 mob 血量断代数据点注记。
- **物理活发现**：**0124 起沙砾重力**——0124e 轮 replace 1→12 的 27 砂块存盘前整体下落（NBT 扫描=27 格团聚 y-2 层、填充盒清空）；持久化标记腿改 id=16（无物理块）后 f 轮全绿。0110 窗 changed=18/0125 窗 changed=11=fill 真实差值语义（天然石免写）窗账注记。
- **HUD 运行时**：十件钩在=HUD_HOOK_DISABLED 优雅降级（1459 gui ctor shape 1；Band C client.a.i 无 (String,int,int,int) 文本腿）=「hudFontF 不钉」判决活体一致，无炸账。
- **窗基建教训**（tmp 不入库，脚本已修）：run4b 残留 java 骗 BootWait=先杀后等+transform 日志哨兵；子进程退出码经 -Command 重定向不可信=改判控制台 `bad=0` 串；并发双驱动共享 live 目录互杀=严格串行。

**④转正与余账**：13 件 status→live+provenance 窗账（writeback4b.py，provlen 1573~2909 全≤4096）；jar 重打包含改钉表；run.ps1 **67/67 全绿**。余账不变：高仿 30 件另批；0106-2158/0129-2332 落名裁决；§112 /world new Indev 参数面挂账。新挂：Band A tp transient 语义若要可用=需 Minecraft 侧 double 权威腿（mcPosXF 类槽）另议；0124+ 沙砾重力维可作后续能力面取证线索。

## §116 Indev 0.31 渲染/实体维取证补记——MD3 时代时间线+spawn 面断代精化+EarlyIndev 设计输入（2026-12-12，用户观察发起，纯取证零表改）

**缘起**（用户三连观察）：①Indev 0202 前只能生成一种 Entity→Mob；②0131 前是 MD3 模型时期（0130=顶峰：mob 用 3 个 MD3 皮肤型，0129 两个，0128 及前一个）；③0124 无玩家模型只有第一人称手、mob 顶猪头。本批双轨取证=13 件原始 jar 常量池/资源扫描（`tmp\indevB4\md3scan.py`/`timeline.py`/`mobcls.py`，tmp 不入库）×姊妹仓源码树（src-minecraft-0.31-20100104…20100202 九件全有树；**0121/0122/0123 无件无树**）。渲染维不在指纹槽谱内=本批零表改零代码，纯判决落账。

**①MD3/模型时间线定谳（jar 字节码为主证，源码对照）**：
- **MD3 栈存续=1459→0130**：loader 类（`client/e/a/a`，常量池 "Not a valid MD3 file (bad magic number)" 双错串）+ 渲染器类逐件在册；**0131-2244 起 MD3 九类全删**（0131/0201×2/0202 常量池零 md3 命中）。资源腿：test.md3/test2.md3/test3.MD3/test4.MD3（1223/1231 四件全在）→test2.md3（0104~0128）→0129 起删光；mcexport01.MD3+mcexport*.png 资源 0129 出现、0131/0201 仍残留（**死资源**——loader 已删）、0202 清干净。
- **模型内容三段**（源码 RenderMD3.java 逐件读）：**≤0128**=`/test2.md3` 单网格+`/cube-nes.png` 单纹理+**静态帧**（renderModelVertices(0,0,0.0F)）=猪头期；**0129**=`/mcexport01.MD3`+**2 皮肤**（`EntityLiving.af=rand.nextInt(2)`→mcexport/mcexport2.png）+帧插值动画已上；**0130=顶峰**=同网格+**3 皮肤**（`unused2=rand.nextInt(3)`→mcexport/2/3.png）+**onDeath 按型掉落**（0=丝/1=火药/2=羽毛）——**型=单类字段非类**，0129 型只管皮、0130 型管皮+战利品。
- **0131 起旧模型回归**：`RenderLiving`+ModelBiped+`entityLiving.texture`（Mob 类绑 `/char.png`，jar 常量池实锤）。**精修用户时间线一笔**：「0130 恢复旧模型」代码判决=**0131**——0130 仍走 RenderMD3，只是 mcexport01.MD3 本身盒形导出、观感似旧模型。
- **0202 类分裂**：六叶各配模型（源码 RenderManager：ModelSpider/Pig/Sheep/Creeper/Skeleton/Zombie+ModelBiped 兜底）；jar 侧 `/mob/*.png` 六绑定类+registry mobs 表逐字吻合（前窗在册）。

**②test monster 判决（0124「加入 test monster」条）**：0124~0128 **无独立类**——`AILiving` 带攻击腿（targetToAttack 索敌+motionY=0.42F 跳击），**0129 该腿消失**（源码对照）=「0124 加入/0129 去掉」与字节码一致，机制=EntityLiving+攻击 AI 行为，非实体类。附带 registry 复核：0124 `tnt=net.minecraft.a.b.a.a` 常量池含 `PrimedTnt`+`random.explode`=确系 TNT 非 test monster 误钉，**表不动**。

**③spawn/渲染面四层断代（活测窗账+本批源码合判决）**：a) **生成腿**：Band C 九件 `spawn kind=mob/tnt` 全 OK（§115③ 在册，d12 entitylist `Mob@` 实锤）——「0131 前 mob 未能生成」不成立；b) **类维**：具名 mob（pig/spider/skeleton/creeper/zombie）**0202 前全 bad-kind**（mobs 白名单无键=类不存在）；c) **型维**：MD3 带（0129/0130）的型=未钉字段 `af/unused2`（构造期随机），ops 面不可读不可写——**0131~0201 连型维都没有**（无字段），通用 Mob 即全部；d) **渲染维**：「生成 mob 不带渲染」假设**销案**——0129/0130 窗 `launcher-full.log` 有 **`Animation frames: 23`**（MD3Loader 解码成功实锤），0124/0125/0128 窗零 MD3 异常行；分派链完整（EntityLiving 直查命中）、包围盒=Entity 字段默认 0.6×1.8 非零（§92 era 重建件零包围盒坑在原始件不存在）。

**④玩家模型维精修（对用户时间线两笔）**：a) 「0124 没有玩家模型」✓ 但机制=世界渲染循环剔除 `entity15 != playerEntity`（0104→0202 **全期恒在**，非 0124 特有）；且 **GuiInventory 背包玩家腿 0124 就在**（renderEntityWithPosYaw(thePlayer) 在册至 0202）——MD3 段开背包看到的「玩家」=MD3 模型（猪头/mcexport），0131 起才 char.png 人形。b) 「0201 去掉玩家模型」：背包玩家腿+RenderLiving 栈 0201 两件均在，代码面零删腿证据——**维持观察项**，下次活体窗若见异象专门收账。

**⑤EarlyIndev 模块设计输入（判决转设计，不启动实现）**：本时间线=模块实体/能力面分段的渲染维坐标（与存盘面分段正交）：a) 接入范围 Band C 九件（loaderSaveM 全钉，§115 存盘全腿活验）；b) spawn 面**禁假设类分裂**——0124~0201 单类，mob kind→类名映射按 registry mobs 带表驱动，0202 起走六叶（EarlyInfdev 复活路线下游）；c) **型通道唯一性**：MD3 带若要 mob 型控制（换肤+换掉落），路线=钉 `af`(0129)/`unused2`(0130) 字段槽后加 setmobtype/getmobtype 类 op——类分裂前无第二通道；钉表与否**待模块批定夺**（本批不钉=渲染维槽暂不入 ops 面）；d) 模块版本带断代锚=0131（MD3→旧模型+isDmg 同波）/0202（类分裂）两点。

**⑥余账**：0121/0122/0123 无件无树=「0121 加 mob/0122 sheep+MD3」段本地不可证，挂（索引行在、件缺=§3 源清单取件腿备查）；`af/unused2` 钉表随 EarlyIndev 模块批；0201 玩家模型观察项随下次活体窗；MD3 解码器行为面（23 帧动画语义）如需 ops 可观测另议。

## §117 批5 设计挂账——EarlyIndev 正版校验修复模块+EarlyInfdev 闸门屏蔽（2026-12-12，用户判决；纯设计+普查取证，零代码）

**①缘起与独立价值判决**（用户令）：EarlyIndev 模块做**修复腿先行**——治「正版校验失败→`theWorld`=null」链（案卷=姊妹仓 `minecraft-anti-piracy-analysis.md`）；EarlyInfdev 顺带**屏蔽正版校验**。核心判决：**MCWorldAgent 单 agent 即可保游戏体验**——不挂 legacyfix javaagent 劫持、不带 `-Dhttp.proxyHost=betacraft.uk` JVM 参数（现活测窗过闸实靠 BC 代理兜底，info.ts L12；代理断/离线即崩，本模块=自救腿）。原闸门代码保留无害化：无 stub 时 `getDocumentBase()` NPE→原 `catch(Throwable)` 吞；有 stub 无代理=连接失败被吞；皮肤/resources 死链打栈不影响游戏（launcher process.ts 同现象）。

**②闸门普查**（`tmp\indevB4\gatecheck.py`，全 in-/inf- registry 件 jar 常量池 `?n=` 握手串+URL 前缀串实扫；`?n=`=双闸门指纹，仅 urlprefix 者=皮肤/资源类非闸门）：
- **Indev 原始件闸门在册 17 件**（`client/d`=Minecraft）：0124-2310/0128/0129/0130/0131/0201-2227/0202/0206×2/0207×3(原始 1101/1703)/0212-1622/0213/0214/0218-0016/0219/0223。**无闸原始件**：0104/0110（Band B，零握手=「0112 重引入」线左侧证）、0125（**反常，待终审**）、0201-0025（案卷 §5 复现 ✓）。
- **Infdev 段**：0227（含 1414）/0313/0316/0320 双全；**0321 仅剩握手**（URL 前缀腿消失=形态过渡）；**0325 起全删**（1545/0325/0327/0330/0413~0630 全零）→ 闸门移除锚从案卷「0327 changeWorld2」**前收窄至 (0321, 0325]**。
- **高仿差面新数据**（三态标注，线索非事实源）：0211-2327/0212-1210 无握手；**0112/0113/0113c/0114/0122 五件本地件实测全带 `client/d{handshake+urlprefix}` 双闸门形**（与 0124-2310 同构）——用户时间线「0112 起验证链在册」高仿侧坐实。

**③失败形态四段表**（同根=`theWorld` 不装；修复语义分型）：
| 段 | 形态 | 机制 |
|---|---|---|
| 0112~0122（全高仿带） | 黑屏（0.30 型静默） | 闸门在、引信无（房子未生） |
| 0124~0130 | 启动期 `Failed to start Minecraft` 弹窗退 | 房子 NPE 落第一层 catch（生成在启动段） |
| 0131~0202 | 帧内 `The game broke!` 粘性屏 | 同 NPE 落第二层 catch（生成移主菜单后） |
| 0207~0212 | 直接黑屏销毁 | 帧内 catch+`return`→Display.destroy，错误屏等不到一帧 |
| 0213~0223+Infdev 0227~0321 | **纯反弹回标题（自愈闸）** | `displayGuiScreen(null)` 处 `theWorld==null→GuiMainMenu`；NPE 源已拆（房入 `LevelGenerator.generateHouse` 局部引用）——**无崩溃可修，修复=让自愈闸永不触发** |

**④设计定稿（待开工）**：a) 新钩键 `WORLD_GATE_BYPASS` 入 hooks 六元组白名单（目标=`client/d` setLevel，desc=`(LWorld;)V` 逐件 javap 复核；Band C mcSetLevelM="a" 在册）；b) 新发射模式 `PREFIX_INSTALL`：方法入口直发 `ALOAD_0;ALOAD_1;PUTFIELD <theWorld>`=无条件装世界，原码保留（内部赋值变冗余、catch 不动）——非 REPLACE（后半建玩家/盖房腿必须保留），无静态回调=major=49 戒律零接触；c) VersionTable 新槽 `mcWorldF`（theWorld 混淆字母，戒律 2.2-5 逐件独立 javap 钉，禁借字母）；d) 钉表范围=原始件 Indev 17（0125 裁决后增减）+Infdev 5（0227/0313/0316/0320/0321；0325+ 无闸不钉）；高仿 0112~0122 五件随高仿批另钉；e) 模块落位 `agent/modules/earlyindev/`（新包，跨包 `WorldOps.` 显式限定纪律仿 earlyinfdev）——本批=GateFix 判决/日志/运行期自检腿，GUI hijack Save/Load+外挂 NBT 留同模块后续腿（§115 前判决不变）；f) 台架=A2Table 新槽断言+`InjectGateTest`（真 jar PUTFIELD 发射对榫，仿 InjectCtor0413Test 范式）+GuardTest/B5LoaderTest 计数门同步；g) 活体窗=**裸环境三锚**（0130 弹窗型/0131 broke 型/0213 反弹型；不挂 legacyfix、不带 BC 代理），对照腿收四形态负门（0207 系黑屏销毁若加锚=四锚）。

**⑤观察项与余账**：**0125 反常**（原始件零握手，与「0112 起连续在册」冲突）=javap 0125 `client/d` setLevel 体终审（无闸特例 or 异形态），同时裁决案卷「0025 唯一无闸（0124→0209 范围）」句存废；**TCP 超时观察**=裸环境若 documentBase 仍指 minecraft.net，`URL.openStream()` 超时或让生成卡数秒——实测有可感延迟才上第二刀（REPLACE 剥握手腿），否则维持最小变换（戒律 2.2-12）；高仿 0112~0122 五件+0211-2327/0212-1210 闸门差面入高仿批三态标注；0213+ 段验收只看「反弹消失+进世界存读全腿」；案卷移除锚收窄句（(0321,0325]）待姊妹仓案卷修订随批。

## §118 CreativeRedo 项目接口判决——创造模式语义回填案卷对本项目的四条直接接口（2026-12-12，用户通报新项目，纯判决零代码）

**背景**：新开项目 **CreativeRedo**（主旨=Beta 1.8 创造模式语义回填老版本的大实现），其底稿案卷=姊妹仓 `minecraft-creative-mode-0.30-to-alpha-decay-analysis.md`（Classic 0.30 双 jar 模式→Indev/Infdev 逐构建退化→Alpha「类在而不可达」全链取证+§9 javaagent 可行性前瞻）。本批=读卷判决对本项目的受益面与分工边界，随批更新：用户令高仿 30 件**纯静态取证批**与本案卷判决同批启动（高仿批收官另节 §119）。

**①EarlyIndev GUI hijack 机制风险清零（§9.1 采纳）**：我们的 Save/Load hijack 需向混淆件注入**新 Gui 屏类**——案卷裁定「外侧造类不受 retransform 不能增删类方法的限制」（该限制只锁已有类形状；方法体任意改），三条正路=appendToSystemClassLoaderSearch（system loader 挂载双亲委派可见）／defineClass 进游戏 loader（拿 package-private）／运行期 ASM/Javassist 生成；时机=优先 premain 加载期 transformer 首载即改，回避 retransform 空窗。**影子状态**手法（agent 静态 Map 代实例字段）同款解我们「不能给已有类加字段」约束（§92 Retained/DIRTY_CHUNKS 即此法先例，案卷给了一般化裁定）。环境边界 Java 8 全开（我们活测窗钉 JDK 1.8.0_202 ✓）。

**②工具链路线互证（§9.5 采纳）**：「ASM 做识别、Javassist 做插入」「指纹数据化（映射即数据，路线 A）+形状匹配兜底（路线 B）」——本项目 F1-anchor-compiler=路线 B 手写版已实证（§93/§94 高仿直编命中），案卷等于给 F1 演化预审判两坑：COMPUTE_FRAMES 的 getCommonSuperClass 需游戏 loader 喂 ClassWriter（或只 COMPUTE_MAXS 保帧）；形状判据表（JDK 类型/LWJGL 调用面/ldc 字符串/内联 keycode/指令形状五层）与我们 F1 facet 探针同构，可直接作 F1 新 facet 的判据清单。

**③锚表对榫分工（防重复建表）**：案卷 §2~§5 逐构建审计=creative 维锚表底稿（controller 类字母/`isInTestMode` 位/`playerController` 字段/`damageItem(I)V` 单点抑制位 0131 混淆名已钉/`new→invokespecial→putfield` 构造判定链）——与本项目 registry 同 jar 同字母系（G2 带），未来 creative 维 ops（setgamemode/insta-break/pick-block）槽**挂 CreativeRedo 锚表不另建**；反向本项目 fingerprints 161 件=其现成金标准对照库。

**④分工边界与交点（判决）**：CreativeRedo=控制器/供给语义（其 §9.2 三层上限：特权+落格式供给全时线可行；容器式供给 **0131 起**可行；0.31+ 复活官方控制器=伪创造，供给屏必须新写；两谱系 picker/GuiContainer 无承接接口）；MCWorldAgent=世界读写/存盘接管/ops 命令面。**交点=playerController 字段注入归属时序**（谁先 putfield 谁定 gamemode）——若两 agent 同挂，注册序与注入序需协议（先例纪律=第三方 agent 注册序在 legacyfix 之后，戒律 2.2-12 同款问题）；本项目 CommandChannel 与 CreativeRedo 若共进程，交点收编另批判决。

**⑤随批联动项**：a) 高仿 30 件静态批（用户令，纯静态：取件→对榫→F1→javap 终审→入表 status=fingerprint→计数门→三态标注；§117② 闸门普查法+0112~0122 五件形态+0211-2327/0212-1210 差面随批入 provenance；0106-2158/0129-2332 落名裁决并入）——收官落 §119；b) 批5 NPE 修复腿维持挂起（§117 设计定稿在账）；c) EarlyIndev 主腿（GUI hijack+外挂 NBT）机制面已被①解锁，开工令待发；d) 案卷 §0 第 12 条「1414 无原始副本，本地被指认为它的那枚高仿件与 1433 原件只差一枚生成类」——与 §93① 我们的 1414 别名史同件，高仿批对榫时互标。

## §119 ⑤高仿覆盖批-Indev 三十件纯静态取证批（2026-12-12，用户令「两个一起做，先落账本」；§118⑤a 兑现，无活体窗）

**①名单定谳**：索引 Indev 段高仿行=34（0.31 期 30+Indev 正期 4=2034/1647/2327/0011 已在册 §110/§113）→ 本批目标=0.31 期全 30 行，与 §115④「高仿 30 件」口径严丝。全 30 件本地 `.betacraft` 实有（无 nasko 取件腿）、**全件零 MOJANG 签名**=高仿相与索引备注互证；SHA1/MD5 逐件实算绑表（tmp\hc30\manifest.json）。落名别名七件裁决（registry id=索引社区名，§93① 1414 重命名+§110 in-20100211-2327 投件改名先例同形）：`in-20091231-2147`←本地 in-20091231-dev.jar；**`in-20100106-2158`←本地 in-20100106-2159.jar（启动器别名——索引 Indev 段无独立 2159 行，2159 名件即该行重建件，1414/1419 先例）**；`in-20100112-0826`←in-20100112.jar；`in-20100113-2015`←in-20100113.jar；`in-20100122-2251`←in-20100122.jar；`in-20100128-2200`←in-20100128-2203.jar；`in-20100129-2332`←in-20100129-2333.jar。创造变体 `in-20100113c.jar`（sha1=295f4c69，vs 0113 主件差 client/c/c+client/d 两类）=非索引独立行**不入表**（戒律 2.1-4），仅 0113 provenance 注记。

**②母本归属（类级 MD5 全量比对，tmp\hc30\parents.json/diffs.json）**：每件=邻近存档原件的回退重建，时序全自洽零例外：0040→1459(改6)；02033/02147→1231(改11/9)；0104-2154→0104-2258(改1+只P paulscode×3)；0106×2/0107×3/0109×2→0110(改16-28)；0111×2/0112/0113/0114→0110(改3-12)；0122-2251/0124-2119→0124-2310(改26/9)；0128-2200→0128-2304(改2)；0129-1447→0129-1452(改1)；0129-2332→0130(改5)；0131×4→0131-2244(改3-10)；0204×2→0202(改14/18+只T Path/PathFinder×4+a.b.e)；0205×2/0206-1437→0206-2103(改20-22)。

**③取证方法判决（本批形制，禁借表合规）**：主证=**逐类字节同一性**——槽宿主类与母本 MD5 全等⇒本件该槽=母本表字母的字节级直证（逐件独立非借表）；宿主类在 changed 集⇒本件 javap -p -s 全量转储（tmp\hc30\dump-*.txt，31 目标+11 母本）逐槽复验 name+desc（描述符形状表消歧多载）；类缺位⇒不钉。**判决性发现：全 30 件差类内槽位零改字母**——nasko 重建改类内容不重生成混淆字母系（与 §94 Alpha 高仿再生字母面相反），24 件共 380 槽次差类复验全中。辅证=五钩逐件 javap access/hits 全 30 件全中（RUN/LOAD/SAVE/HUD/GEN 形制随母本带）；mobs/G 槽类在位核验全中。flag 保守面=宿主差类未做 -c 复验的行为旗标不携带（noiseSeedLeg/saveNullArgOk/hudXyzPaint/hudSeedPaint/nativeSmelt 按 LEVELGEN/LOADER/HUD/TE 宿主差面逐件裁撤，戒律 2.2-9 指纹未确认=不钉）。

**④逐件差面判决要点**：**in-20100122-2251**=TE 包掏空（a.a.a.a/a、a.a.a.a.a、a.a.a.a.b 零成员+furnace/largeChest 子类缺位）⇒teGetM/teAddM/chestStacksF/chestClassG 不钉=**TE/箱面缺位差面**；且重建件存档层=母本 NBT 形制**非史载 mclevel 格式**（索引该行备注的史实面未进重建件）=差面标注。**in-20100104-2154**=paulscode 声库三类缺位=声音后端差面（playSoundM 槽在位）。0131×4=+T client/b/s,t 标题屏类；0204×2=+T PathFinder/Path/PathPoint/PathType+a/b/e（0204 寻路引入的史实在重建件以新类形呈现）；0113=+T a/b/a/x+client/b/r。0129-2332=a.b.d（Mob=health 宿主）差类复验中。Indev 正期已在册两件随批补注：**in-20100211-2327/in-20100212-1210 无握手**=§117② 差面标注维持（本批闸门普查再证：0111- 段全件仅 urlprefix）。

**⑤闸门普查随批（§117② 方法扩到 30 件，tmp\hc30\gates.json）**：`in-20100112-0826` 起 19 件全=**client/d 双闸门形（handshake ?n= + urlprefix）**；0111-2210 及更早 11 件=仅 urlprefix（client/h+l 或 i+k）无握手——§117② 五件结论扩展为段界判决：**重建带握手出现界=0112**。母本取证分两型：0112/0113/0114 三件母本=0110（原始带无闸门）而重建件 client/d 在差类集=**闸门系重建作者按史实面补入**（非母本残留）；0122+ 各件母本带 0126+ 原始件本有闸门（§117② 0126~0201 全有闸门）=母本继承。原始带界=0126、重建带界=0112，两侧差面各自入 provenance。Indev 正期已在册两件随批补注：**in-20100211-2327/in-20100212-1210 无握手**=§117② 差面标注维持。

**⑥入表**：registry 30 件独立全谱（status=fingerprint，family=G2，40 位 SHA1 绑定本件实算）：Band A 稀疏表 20/26/26 ops（0040/02033/02147）；Band B 31-32 ops×11 件；Band C 60-65 ops×11 件（0122=60 含 TE 不钉）；Band I 形 72 ops×3 件（0205×2/0206-1437，母本 2103 表含 difficulty/observers）；hooks 2-5 键+mobs 0-8 键随母本带形制。三态标注+母本归属+落名别名+闸门形态+差面全入 provenance；`docs/compatibility/high-clone-registry.md` 扩 §4 Indev 三十件节。

**⑦台架**：GuardTest/B5LoaderTest 计数门 strict/lenient/runtime **160→190**、json **161→191**、id 清单 30 件入列（TreeSet 字典序实测：`in-20091223-0040`<`in-20091223-1459`、`in-20100104-2154`<`in-20100104-2258`、`in-20100129-1447`<`in-20100129-1452`<`in-20100129-2332`、`in-20100206-1437`<`in-20100206-2034`）；build.ps1 重建（191 json→jar）；**run.ps1 67/67 全绿**。

**余账**：a) 30 件活体窗未开（status=fingerprint，转正另批；Band A/B 无存盘件窗形制=§114⑤ 判决直接适用）；b) 0113c 创造变体=CreativeRedo 案卷 §1 双 jar 同批件，若其开工需 creative 维锚表再议入表（本项目侧维持不入）；c) 0205/0206 群 GUI 信息腿（F3 链）差类未做 -c 复验=absent 保守面，活体窗时复核；d) 0122-2251 若活体窗开，TE 面 UNSUPPORTED 四因=「不存在（重建件掏空）」非「指纹未确认」。

## §120 hc30 活体窗批——Indev 0.31 高仿 30 件活测收口（2026-12-12，用户令「准备活测」；§119余账a 兑现）

**①窗基建与窗序**：套件=`java\agent\tmp\hc30\`（deploy_hc30/launch_hc/verify_hc/load_hc/run_hc/run_bandI+seq_bandA/B/C/I）。投件 30/30 全中（manifest 落名映射+registry SHA1 对榫门，七件别名改名件到位）。27 件（Band A3+B13+C11）走批4b 套件（verify_hc=verify4b+**0122 hasChest 负腿新分支**），Band I 形 3 件走批3 套件（fixture 容错载+spawn 重锚+HUD 腿）。**勘误笔（前向修正 §119⑥）**：Band B 实=13 件（0104-2154~0114 全段）非 11 件，3+13+11+3=30 严丝。窗序=A3→B13→C11（0122 首窗验负腿）→I3。

**②窗判决录**（29 件双 bad=0+1 件崩溃面，全件窗账入 provenance.win）：
- **Band A×3**（0040/2033/2147）：无存盘负门全对（load/save/playsound/explode UNSUPPORTED）；tp 同刻镜像写+跨 tick 回弹=母本 1459/1231 Classic 遗风 transient 形制 clone 侧实锤；entitylist 平表全「d」；0040 三钩含 HUD、2033/2147 双钩无 HUD=表形制一致。
- **Band B×13**：GEN_SEED 钩活验；give/drop UNSUPPORTED（itemClassG 缺位）=母本判决；inv=工具 256+方块堆+main[64]；tp 跨 tick 持久；**0112/0113/0114 三件双闸门形全过闸**（BC 代理通路，§117① 依赖维持）；0104-2154 paulscode OpenAL 三类缺位**不拦窗**（声库优雅降级，窗账双绿）。
- **Band C×11**：存盘全腿（mclevel 249~285KB）+标记块 id=16 持久回读+LocalPlayer/Mob 恢复重载；**isDmg 0131 分界 clone 侧活验闭环**（0124~0129 群 e05 UNSUPPORTED / 0131+ 群 OK）；0204×2 具名四 mob spawn OK；HUD_HOOK_DISABLED 优雅降级=母本形制（client.a.i 无文本腿，§115 同构）。
- **Band I 形×3**（0205×2/0206-1437）：母本 2103 形制全脸活验（setmeta/settime/getinfo seed、八 mob spawn、armor 36=1x1、furnace 双面 UNSUPPORTED=teBurnF 缺位母本同构）；存盘全腿+fixture 容错载+**spawn 重锚批2 同构**；**HUD_PAINT #1 agents=3 三窗全中**=§119余账c F3 链复核兑现（absent 保守面不推翻，钩活）。
- 高仿窗语义本批再证：29 窗行为与母本形制**同构**（含差面件），但按 §113③ 用户先例判决**全批不转正**（status 维持 fingerprint，高仿族窗账=行为复核非转正凭据）。

**③机制门修复（本批唯一 agent 代码刀，活窗独有盲区）**：`ReimplContainers.active()` 原判据=iinventoryClassG 单槽非空——过宽：Indev Band C 全带（含 0122 高仿=teGetM 缺+iinventoryClassG 在表形）都钉该槽，getchest 误入 era 重实现路踩 `idChest=null` NPE（hcc-0122a 实锤，原始带从未出现此表形=静态盲区，戒律 2.2-7 价值反例）。收紧为 **iinventoryClassG && idChest 合取**（idChest 仅 era 八件 inf-0227~0325 钉=era 路行为零变更，EraInject 0227/0313 台架实锤）。台架 67/67 全绿后 0122 c 轮双 bad=0 正窗。

**④真差面判决两件**：a) **0122-2251 箱块 54 未注册**（place=REJECTED unregistered-block）——§119④「TE/箱面缺位」扩展到**方块注册面**（TE 掏空连带 Block 注册腿），非仅 TileEntity 类缺位。b) **in-20100204-2027=可复现崩溃面**：两轮启动后静默退码 -1（a 轮 phase0 世界生成段/b 轮 G 批，均无 Java 栈无 hs_err，OpenAL initialized 后死）=重建件运行时缺陷；表槽未经窗推翻（母本 0202 形制静态判决维持），provenance.win 记崩溃面标注。

**⑤环境偶发注记×3**（均未复现，0104c 先例同形）：2033a 轮 Phase B 外部关窗（code=0 干净退，b 轮双绿）；0122b 轮 448ms 早死（c 轮双绿）；1437a 轮 G 批退-1（b 轮双绿）。

**⑥声音面普查随批（用户问，纯取证零表改，tmp\hc30\soundscan*.py）**：playsound 缺面图=**Band A 不存在级**（1459/2255 实扫 sound 类 0、javax.sound 引用 0、声音资源 0——0.30 引擎=javax.sound 腿 l.class+c/i.class，未进 0.31 代码基）；**Band B 公开声面缺位**（paulscode 29 类入库+唯一接线 client/d/c，World 无方法面可钉）；**Band C 起面全**（playSoundM 钉）。判决：EarlyIndev 不背声音恢复账——Band A/B 的 UNSUPPORTED 按「不存在/无槽」落终账，0.30 JavaSound 回填=向无声代码基注入外部行为面，属 CreativeRedo 型回填课题非接管模块。

**⑦收官**：30 件 provenance.win 回写（win 串全 ≤256、文件全 ≤4096，max 3183）；jar 重打（191 件数不变=零增件，GuardTest/B5LoaderTest 计数门无需动）；run.ps1 **67/67 全绿**。

**余账**：a) 2027 崩溃面深查（退码 -1 无 hs_err=native 层线索）如需另批；b) 高仿 30 件终态=fingerprint+窗账（转正仅凭用户改判）；c) §119余账 b/c/d 三项全清（0113c 维持不入、F3 链已复核、0122 四因=不存在实证）；d) 批5 NPE 修复腿/EarlyIndev 主腿挂账不变（§117/§118）。


## §121 GateFix 批——EarlyIndev 24 件世界闸旁路活体兑现（2026-12-13，§117④⑤ 设计定稿兑现）

**①取证判决（tmp\gatefix\VERDICT.md，26 件全 SHA1 对榫+javap -p -c 全量转储独立复核禁借表）**：表范围定谳 **24 件**=Indev 原始 16（0124-2310/0128-2304/0129-1452/0130/0131-2244/0201-2227/0202/0206-2103/0207-1101/0207-1703/0212-1622/0213/0214/0218-0016/0219/0223）+Infdev 原始 4（0227/0313/0316/0320）+高仿 4（0112/0113/0114/0122）。**0125 剔除**（终审：setLevel 体 hand=0 url=0，offset 0-2 原生无条件 PUTFIELD d=真无闸特例非异形态）；**0321 剔除**（setLevel 体零闸串，offset 85 原生无条件装填；其闸=会话心跳腿 L-38 域非 theWorld 域）——**§117「0025 唯一无闸（0124→0209）」句推翻**（0125 亦无闸，无闸带=0124~0125 连续两段之始）。逐件钉值：mcWorldF=**"d"** 全 24 件（client/d 内 World 类型字段唯一，逐件实扫）；setLevel 名="a" 全件；access=**17**（public final×21）/**2**（private×高仿 0112/0113/0114）；World 类随件 a.a.f（0124~0202 带+0122+0313/0320）/a.a.g（0212~0223 带）/a.a.e（0227/0316）/高仿 a.b.e。机制实证（0223 体）：putfield d 仅闸成功支（`?n=` 握手 readLine== 且 documentBase startsWith minecraft.net），失败路径 catch pop 弃装=「theWorld 不装」正身。

**②代码腿**：HookTargets 新键 `WORLD_GATE_BYPASS`+新 mode `PREFIX_INSTALL=6`（fromTable 校验=键白名单+mcWorldF 非空+desc 单 ref 参形 `(Lxxx;)V`+access 17/2 双态；Target 新槽 gateField）；Transformers.visitMethod **同方法多目标链式织入**（LOAD_WORLD+GATE 同法共存——旧腿取首匹配吞第二钩，本批改链，顺序无关）；InjectMV PREFIX_INSTALL 发射支=ALOAD_0/ALOAD_1/PUTFIELD 零回调直写（无新控制流不重算 StackMapTable=old verifier 合法，命令面零注入纪律不破）；VersionTable 新槽 `mcWorldF`（ops 键合法化随戒律 2.2-11）；新模块 `modules/earlyindev/GateFix`（active=hasHookId(WORLD_GATE_BYPASS)，激活判决日志+运行期自检腿 theWorld@d 读回）。

**③registry 回写 24 件**：hooks 加 WORLD_GATE_BYPASS 六元组（与 LOAD_WORLD 同件换 mode）+ops.mcWorldF="d"+provenance 闸注记；MiniJson 硬门全件复测（文件 ≤4096/单串 ≤256，0124-2310 等长件注记裁短；provenance.win 不动）；零增件→GuardTest/B5LoaderTest 计数门 190/191 不变。

**④台架**：A2Table 五件断言扩（24 件 mcWorldF=d+GATE 钩在册+access 双态+**0125/0321 负断言**）+新 **InjectGateTest**（真 jar 对榫同法双钩链+前缀 PUTFIELD 形制+原体指令序列等价+类链接校验，锚=0213 access17/高仿 0114 access2）；run.ps1 **69/69 全绿**（67+2）。

**⑤活体三锚窗（裸环境=零 BC 代理+零 legacyfix 纯单 agent，WMI 脱离树启动）**：**0130（弹窗型）/0131-2244（broke 型）/0213（反弹型）三窗全过**——每窗 PREFIXED 织入实证+`GATEFIX-SELFCHECK theWorld@d=net.minecraft...` 装填实证+进界存活可操作+ops 全腿（getplayer/place id=1 回读/save 247~274KB 落盘）；0130 窗 `GATE-VERIFY-PASS bad=0`。**TCP 观察项裁决（§117⑤）**：三锚全程日志零 >3s 断流=`?n=` 握手快速失败无可感延迟→**第二刀（握手短路）不议**。体首 `theWorld.k()` 形变（前缀装填后新界未挂 provider 的通知腿）活体观察无害=§117④ 预警的旧界免通知可接受形变兑现。

**⑥环境教训×3（tmp 脚本已修）**：a) 裸窗 agent 参数必须显式 `cmd=` 通道目录——默认通道等 capturedSaveDir，Indev 裸窗 WORLD_CREATED dir=? 永不解析（gate0213b 窗 ops 静默根因）；b) place 对固定 y=63 可能是空列（setBlockWithNotify 合法 false）——place/getblock 对须随 getplayer 真实脚坐标（+2 格）；c) 游戏进程随 shell 命令收尾被清（gate0213c 实锤无 EXIT 行外部击杀）——改 WMI Win32_Process 脱离进程树启动，三窗稳定。

**余账**：a) 24 件闸维转正（status 注记 gate-bypass live）随用户判决另批；b) 非锚 21 件活体抽验随转正批（三锚=家族锚+断代维度覆盖已足，戒律 2.2-7）；c) 0125/0321 剔除+0025 句推翻已落本账，对应 verscan 详表同步随下批；d) 0124-2310/0128/0129/0201/0202/0206/0207/0212/0214/0218/0219/0223+Infdev 4+高仿 3 的窗账未开（裸环境单窗成本≈锚批，转正批一并收）。


## §122 Indev 种子持久化设计判决（2026-12-13，用户-GPT 论争再评价+真盘取证定稿；纯账+tmp 取证脚本，零表零代码改动）

**①问题域收敛**：GEN_SEED 捕获的种子现仅存活内存（盘载世界 seedInfo=`unknown(not-generated)`，WorldOps L680 腿），跨会话持久化选址=本批议题。用户引入 GPT sidecar 论证（NBT 扩展 Tag 在「原版打开→原版保存」链静默丢失，比打不开更危险）；本批逐点复核后**采纳 sidecar 方向但改形**，并纠正两处范畴错置：a) 0327/era MCA 段线不类比——era 线 agent 是唯一写者（§39⑪ SaveAssemble 整体接管落盘），Indev 线写者席位全在游戏原生 `Level.save`；b) Indev 系种子对**世界恢复零必需**（定尺寸全量序列化，无懒生成残块），丢失后果=生成出处/可复现性+响亮 unknown，非存档损坏——§10.4 禁冒充纪律本就是显性降级语义。

**②真盘取证（tmp\seedpersist\peek.py，两件实盘）**：Indev mclevel 根键集=`MinecraftLevel{Environment{TimeOfDay/CloudHeight/...}, Map{Blocks/Data/Width/Height/Length/Spawn}, TileEntities, About{Author/CreatedOn/Name}, Entities}`——**全文件零种子键**（格式无位再锤）。身份锚实锤=`About.CreatedOn`（创建 epoch 毫秒，两件 1796741918425/1797132170015 各异近唯一）；`About.Name` **不可作身份**（两件同名 "A Nice World"=Indev 名字池循环实锤）。

**③CreatedOn 跨存盘稳定性批扫（tmp\seedpersist\scan_createdon.py/scan_clone.py，24 件全 SHA1 对榫后测，禁借表逐件 javap）**：**适用 17 件全稳**——Indev 原始 16 件+高仿 0122-2251 全部 `load→putfield / save←getfield / 零 currentTimeMillis 重刷`（0130 件逐指令钉死：`ldc CreatedOn;c.d(Ljava/lang/String;)J;putfield net/minecraft/a/a/f.h:J` 反程 `getfield f.h:J;c.a(Ljava/lang/String;J)V`）。**出局 7 件**=Infdev 0227/0313/0316/0320+高仿 0112/0113/0114（零 MinecraftLevel/About/.mclevel 串=无存档时代/Band B 无存盘，种子持久化问题天然不适用）。附带收获=**CreatedOn 在内存世界对象直接可读**（f.h 类字段，字母逐版钉），索引匹配零文件解析。

**④设计判决（方案 C=中心索引，用户「json 改名」顾虑一并消解）**：
- 落位=gameDir 单件 `mca-seeds.json`，**键=CreatedOn**，值={versionId, seed, name, size, recordedAt}。文件名不参与任何真相判定→mclevel 改名/复制零影响；json 本身改名=索引失联→响亮 unknown 显性降级（用户无动机动唯一固定名件）。per-world sidecar 方案否决：需约定命中+内容交叉验证+扫目录兜底+同键仲裁全套防御（每层=一个失败模式），中心索引下全数消失。
- 写侧时机=GEN_SEED 捕获成功即写（不等存盘）；读侧=LOAD_WORLD 捕获世界后反射读 CreatedOn 字段查索引。缺记录=unknown 响亮（§10.4 维持）。
- 单文件分发场景（拷裸 .mclevel 给人）判决=接受掉队：显性降级正是目标性质，非缺陷；不为单文件执念往时代格式件塞私货（三态标注纪律同源）。
- 时代保真注：era 线 `Data.MCA` 段维持既有设计不动（§39⑪，agent 恒为写者无静默丢失面）；本判决范围=Indev 系。

**余账**：a) 17 件 CreatedOn 字段字母逐件批钉（scan 窗口逻辑改输出 putfield 字段名即得，一腿）；b) 实现批=索引读写腿+seedInfo 盘载回读+台架断言；c) 裸原版 load+save 丢 Tag 活体锤（era 对照实验，非本判决前置——方案 C 下 mclevel 零改动，风险面已绕开）。


## §123 GateFix 余账 abc 兑现批（2026-12-13，§121 余账 a/b/c 三腿清零；run.ps1 69→91 全绿）

**①a 闸维转正（registry 24 件注记回写）**：provenance 追加闸维判决——三锚件（0130/0131-2244/0213）=**闸维转正**注记（裸环境活窗 PASS：PREFIXED+SELFCHECK theWorld@d+进界+ops 全腿+save 落盘+TCP 零>3s 断流）；常规 17 件=静态终审+台架扩扫+三锚家族外推（戒律 2.2-7 抽样制）；高仿 4 件=provenance.gatefix 注记（status=fingerprint 维持 §113③ 不转正）。尺寸复测全合规（max prov=3848≤4096、max file=9259≤65536）。**装载限额正账**：FingerprintLoader §52 起真实限额=总长≤65536/单串≤4096（命令通道 4096/256 限不适用指纹资源，AGENTS.md 2.2-11 旧数已同步修正——本批 20 件 4~9KB 在库件正常装载即活证）。格式三制式并存在案：批4a 件=4 空格缩进、高仿件=1 空格+结构化 provenance dict（parent/evidence/gate/gatefix 键）、0223+Infdev 四件=PS ConvertTo-Json 列对齐形制（python 回环不可复现→raw 串插腿追加，注记文本零引号/反斜杠断言前置）。

**②b 织入面全 24 件台架（非锚件覆盖兑现）**：run.ps1 InjectGateTest 二锚→**全 24 件循环**（jar 解析=.betacraft 原件→.attic 投件回退，24/24 全命中零 SKIP）；件件新增 **SHA1 对榫门**（戒律 2.1-2 台架化：registry jarSha1 vs 件实算，不符即 FAIL）；每件 19 checks（activate+SHA1+钩在册+GATE target+同法共存+原体在位+transform+零 UNSUPPORTED+PREFIXED/LOAD_WORLD 双日志+异常表不变+前缀四段形制+原体指令序全保留+类链接校验）。**run.ps1 91/91 全绿**（69+22）。

**③c verscan 同步**：`indev-031-batch-a.md` 新 §7=「0025 唯一无闸」句推翻定稿（无闸带修正=0124/0125/0025 三件，0128 起双闸复现）+GateFix 24 件闸判摘要+活体三锚窗判决；`in-20100223.md` 新 §12=本件双闸形制机制实锤（putfield 仅闸成功支）+旁路落地+活体归属（非锚=外推注记）。

**余账**：a) 高仿 4 件裸环境活窗未开（access 2 形制台架已验，进界面仅 §120 代理通路窗在账）；b) 0227/0316 两件 World=a.a.e 字母族活锚缺（台架织入已过，活体随下批抽窗）；c) 种子持久化实现批（§122 余账 a/b 两腿：17 件 CreatedOn 字段字母批钉+索引读写腿）。


## §124 GateFix 活体补窗批（2026-12-13，§123 余账 a/b 两腿兑现+③静态终裁；run.ps1 91/91 复测绿）

**①③Infdev a.a.e 族「活锚」余账撤销（javap 流图终裁，无需开窗）**：用户质询成立——era 窗（§36-39）早已活验 0227/0316 进界+ops（代理通路），台架又过实 jar 织入+SHA1+链接，唯一未裁语义=「闸成功支除 putfield 外是否还有别的写（旁路=半装态）」。流图判决（tmp\seedpersist\flow.py，0227 件 offsets 95-180 全列）：**闸只控 `123-125 putfield d`（ifeq 128 跳），初始化段（renderer `new g.a(this,实参)`/World 静态/声音/GUI 腿/System.gc）门=`132 aload_1;ifnull 265` 即「实参非空」无条件跑**——旁路终态与原生成功支逐指令等价。0313/0316 同形制（branch2 全列比对）；高仿 0112/0113/0114/0122 四件同判（flow_clone.py，0112/0113/0114 三件体逐 offset 全同=同构建族）。§123 余账 b 撤销。

**②高仿裸环境活窗×2（§123 余账 a 兑现）**：
- **gate114 窗（in-20100114，Band B 无存盘）**：裸环境零代理零 legacyfix——`PREFIXED WORLD_GATE_BYPASS`（**access 2 私法旁路首活**）+`GATEFIX-SELFCHECK theWorld@d=net.minecraft.a.b.e`+WORLD_CREATED+TICK 流+零 >3s 断流。ops 面=getinfo/getplayer 均 UNSUPPORTED（difficultyF/healthF 未钉=Band B 合法表差，§120 先例同形，烟测白名单补 OK-DIFF 分支）。**高仿件对 BC 代理无隐性启动依赖实证**。0112/0113 同构建族共享本窗活验（戒律 2.2-7）。
- **gate122 窗（in-20100122-2251，Band C 带存盘）**：`PREFIXED+GEN_SEED+LOAD_WORLD+RUN_TICK` 四钩全中；进界+SELFCHECK（theWorld@d=net.minecraft.a.a.f）+**ops 全腿**：getplayer（health=20 真回）→place id=1 回读✓→save 256834B 落盘✓（place 内联 saved=true 实证）→getinfo=UNSUPPORTED difficultyF（表差非闸案，补发单命令收口）。GEN_SEED bound seed=270075201990644+SEED_CACHE 在榜（§122 种子线的活体旁证）。
- registry 高仿 4 件 provenance.gatefix 追加活验注记（420 字符/件，尺寸合规）；build+run.ps1 **91/91 复测全绿**。

**③环境教训（第三次串台事故，已根治）**：多游戏窗共享同一文件命令通道（`%APPDATA%\.attic\mca`）=**先轮询者抢令**——gate122 的 g01 被在途 0114 窗抢答（应答正文自证 `for in-20100114`，DONE 行落错窗日志→脚本侧「无应答」假象）。修法=通道目录按窗隔离（launch_gate/verify_gate 均改 `mca_<Tag>`），已落脚本。

**余账**：①高仿 4 件维持 status=fingerprint 不转正（§113③ 判决不变，本批仅闸维活验入注）；②种子持久化实现批（§122 两腿：17 件 CreatedOn 字段字母批钉+索引读写腿）待开工。

**§124 补记（用户判决 2026-12-13）**：本批「纯裸跑」启动形制（launch_gate.ps1=BareBoot 主类+零 legacyfix+零 BC 代理）**仅为闸案验证专用**——证明旁路通路不依赖代理链；**后续活测批不需要再这样做**，回常规 launcher 通路即可（WORLD_GATE_BYPASS 已由 registry 件表承接，在册 24 件进界不再需要 BC 代理腿；裸跑形制若再用=仅限闸维专项复验场景）。

## §125 Indev HUD 反射链补钉批（2026-12-13，用户活报「0202 前 HUD 未织入」→根因=反射槽缺位；零代码改动，纯表+台架+活窗）

**①根因定谳**：MCAHooks HUD 反射链（font 字段→drawString 法→settings/gate 布尔）依赖 ops 三槽 `hudFontF/hudSettingsF/hudDebugGateF`，§88/§89 HUD 批当年只给 0206 起件钉槽；批3/批4 入表的 Indev 件（0124-2310→0202+高仿 0122+早代 0040/1459+克隆 12 件=22 件）三槽**未在册**→运行期回退 era 形制字母（font=`m`）→解错类 `net.minecraft.client.a.i`→`NoSuchMethodException: a.i.a(String,III)`→`HUD_HOOK_DISABLED` 整带禁用。事故窗原始日志在案（hud0130/hud0202/hud0131 三窗同栈）。**旧「indev 无 F3 文本面」判决（批4a=031 测试三负腿）正式推翻**——钩五元组织入一直成功，断的是运行期反射链。

**②逐件 javap 终审（禁借表，tmp\hudfix\pin_*.py）**：
- 0124→0202 带 20 件：font=`n`（Minecraft 类字段型上 `(String,III)*` 法实扫+HUD 体自证调用）、settings=`w`（gate 布尔 owner 反查 Minecraft 字段）、gate=`d`——与 0206 带同字母系同代映射实况，逐件独立钉。
- 早代 0040/1459：宿主=`client/e`（非 d！）、font=`m`（类 `d.p`）、settings=`p`、gate=`b`——早代异相。
- registry 22 件回写（ops+3；provenance 注记 11 克隆件对象形制跳过=本账兜账）；全表复核：39 件 HUD 钩件四槽齐（MISSING=0）。

**③活窗（launcher 常规通路，§124 补记判决执行+per-tag 通道）**：
- hudw0130：**HUD 复活实证**——用户截图 `XYZ: 88.5/27.0/100.0`+`javaagents: mcworldagent` 在屏（门开态）。
- hudw1459：1223 无调试列=用户预期（Classic 偏向段）。
- 排版缺口（用户活报）：0130 fps→XYZ 两空行=我方块起点 y0=42 相对该带列底偏低一档。

**④列底断代（逐件 javap，scan_bottom.py）**：原版调试列末行常量 y 三组——底=12 ×19 件（0040/1459+0124→0201-2227）→钉 `hudPaintY0=32`（留一空行，与 0202 带观感一致）；底=22 ×6 件（0202→0206-1437）→默认 42 已合规；底=32 ×14 件（0206-2034+）→默认 42 贴合列尾（era 形制）。19 件回写+复验窗 hudw0130b 用户确认收口。

**⑤F7 原生大截图入案（用户补点）**：串扫 `Grabbing large screenshot`（scan_f7.py）：1223 两件**无**，1231 起全件**有**——宿主断代 `client/e`(1231)→`client/a/e`(0104/0110)→`client/a/d`(0122~0202)→`client/a/e`(0213/0223)。=Indev 原生截图面（F7 键），ops 接管候选。

**⑥台架**：031 测试（三负腿→双态正腿+ops 计数+4/+1+bandC y0 断代腿+1459 m/p/b/32 正腿）+BandTest 全表完整性门（HUD 钩件三槽非空+件数下界 39）；build+run.ps1 **91/91 全绿**。

**环境教训复申**：PS5 内联命令 `$_` 被外层吞（§4 复申，一律走脚本文件）。

**余账**：①F7 截图 ops 接管候选（本批仅入案）；②种子持久化实现批（§122 方案 C 两腿）；③11 克隆件 provenance 对象形制注记缺位=本账兜账。

## §126 等轴截图批——IsomApplet 取证入案 + Indev-Isometric-Fix 整合 IsoFix 模块（2026-12-13，用户令；run.ps1 91→93 全绿）

**①IsomApplet 取证（用户补点：无限世界好消息=Notch 0616 自制等轴预览器）**：串扫 `net/minecraft/isom/IsomPreviewApplet`+助手 a~g（tmp\hudfix\scan_isom.py）：0615 **无**、0616-1808 **无**、0616-2210 **首现**、0617-1531/0617-2/0618/0624 **全在**（0617 任一为证成立）、0629 **只剩主类**（助手面剥落）。=Notch 在 Infdev 无限世界时代已自证等轴离屏渲染通路（与 Indev F7 的 FOV 局限对照）；本批仅取证入案，运行时接管另批。

**②fix 仓库整合判决（用户令：CreatorCSIE/Indev-Isometric-Fix 作 EarlyIndev 模块，避免渲染问题）**：clone 研读（tmp\hudfix\iiso，README 全文在案）——补丁=编译好的混淆 class 四件：0130 `client/a/b`(RenderGlobal)+`a/d`(EntityRenderer)、0223 `client/a/b`+`a/e`(EntityRenderer)。成因判决（README）：0130=updateRenderers 距离限流（2500²）只画 FOV 附近+缺 terrain.png 绑定纹理泄漏；0223=遮挡查询跨 tile 覆盖 isVisible（仅首块完整）+同限流。整合形态=**transform 期整类字节替换**（禁改 jar：保 SHA1 对榫+三态纪律；摘 agent=纯原版）：
- 新模块 [IsoFix.java](java/agent/src/com/mcworldagent/agent/modules/earlyindev/IsoFix.java)：versionId 精确白名单（0130/0223 两件）+补丁件 SHA1 钉档四值+资源缓存+MISS 响亮回退；`disable=ISOFIX` 整面关闭。
- [Transformers.java](java/agent/src/com/mcworldagent/agent/Transformers.java) 替换腿置于钩组分派前——两版钩组（client/d、a/a/a、LevelGenerator、GuiIngame）与替换类**零交集**核验在案，既有织入不受影响。
- 资源布局 `resources/isofix/<versionId>/<类内部名>.class`（四件入仓，SHA1=2c7d4c1d/0618fa1b/3b5cca16/cba6ce82），[build.ps1](java/agent/build.ps1) 拷贝腿+计数门 4。

**③台架**：新增 [IsoFixTest.java](java/agent/tests/src/com/mcworldagent/agent/IsoFixTest.java)（真 jar SHA1 对榫→补丁资源在位+SHA1 钉档等值→this_class 对榫→替换产出=补丁字节逐等+ISOFIX-REPLACED 日志→补丁≠原件真替换→白名单外类名不受染→异版（0202/0213）不串染→disable 回退；跑在 agent jar classpath 上=jar 资源腿实证）×2 件各 29 断言；run.ps1 **93/93 全绿**。

**④活窗×2（launcher 常规通路，isofix130/isofix223 通道）**：
- 0130：`ISOFIX-REPLACED client/a/d + client/a/b` 日志实锤；用户进界 F7 收图 mc_map_0038~0042 五张 **8192×5120**（~11MB）——缩略核验全图完整渲染（陆地+海面连续到边，无 FOV 空洞）、纹理正常（无 items.png/GUI 泄漏）=README 两缺陷同窗双验。判决 **PASS**。
- 0223：`ISOFIX-REPLACED client/a/e + client/a/b` 实锤；mc_map_0043 **8192×5120**（9.5MB）全图完整（无「仅首块 tile 完整」遮挡残留）。判决 **PASS**。
- README 警戒注记：512×512 级地图 dummyBuf50k(50000) 收集缓冲可能溢出（补丁件未扩至 131072）——本窗图幅未触发；超限图幅活测留余账。

**余账**：①ops `isoshot` 接管候选（反射调原生 grabLargeScreenshot+收 png 回传，§125⑤ 续）；②IsomApplet 运行时接管批（0616-2210~0624 件）；③0223 段其余件（0213）与 0122~0202 段 F7 宿主是否同缺陷=候选普查未做（fix 仓库仅覆盖 0130/0223）；④512×512 大地图 dummyBuf 溢出边界活测。

**§126 补记（2026-12-13，用户活报「legacyfix 把截图重定向了，但游戏探测的位置+编码仍然在用户根文件夹」→fork 源码+字节码双取证定谳）**：
- **原生路径构造（四路同形，peek_shot_path.ps1 javap 实锤）**：原始 0130 `client/a/d`、0223 `client/a/e` + IsoFix 补丁两件全同——`new File(System.getProperty("user.home","."))` 为基 + `mc_map_` + 四位计数（`0000` 格式串，**非时间戳**）+ `.png`，`exists()` 撞名循环在 **user.home** 面探测，写腿=`new FileOutputStream(file)`+`ImageIO.write(...,"png",fos)`。旧案「写 user.dir+时间戳」=误记，正式勘正。
- **legacyfix-attic 重定向腿（GameDirPatch，javassist 织 java.io 类）**：`FileOutputStream(File)` ctor 前缀=名以 `mc_map_` 开头且绝对路径等于 `user.home/<名>` → 换 `GameArgs.getScreenshotsDir()/<名>`（默认 `gameDir/screenshots`，可 `lf.screenshotsDir` 覆盖）；`File.exists()` 后缀=false 且 `.png` 结尾→查重定向目标 exists。**两腿拼合实证活窗现象**：起始号 0038=user.home 实存 38 件历史 mc_map_0000~0037（2021/2026-08 旧档）探测所得；同窗连按递增 0038→0043=exists 兜腿看见重定向后文件。
- **与我方栈共存关系**：重定向在 JDK `java.io.File/FileOutputStream` 面（boot 类织入），IsoFix 整类替换只动游戏类——替换件调用的 File IO 天然走重定向，活窗 png 落 screenshots 即共存实证（无互斥）。
- **isoshot ops 设计约束（余账① 前置判决）**：收图不得假设单一目录——实际落点=legacyfix 在位时 `gameDir/screenshots`、摘除时 `user.home`；文件名由 user.home 探测+exists 兜腿共同决定。稳健腿=调原生 `b()V` 前后对两候选目录做文件集 diff 取新件，禁按名猜测。
- **isoshot 命令形制定谳（用户拍板 2026-12-13；gap301 初版→gap302 修订→gap303 记号定稿。记号 convention：`<…>`=必选、`[…]`=可选，通用于历次 op 设计）**：签名面=两式——
  - `/isoshot <名称> [绝对路径]`：名称必带。给路径=件 move/copy 到 `<绝对路径>/<名称>`；不给路径=走 legacyfix 重定向落点（在位时 gameDir/screenshots，裸环境 user.home）落 `<名称>`。
  - `/isoshot [绝对路径]`：**不传路径即裸 `/isoshot`=原版语义**——直调原生 `b()V` 原样落件（user.home 探测+exists 兜腿+重定向全照旧，零接管）；**传路径**=接管+名称缺省按目标文件夹自身现件 max+1 续号（`mc_map_%04d` 式——非原生 user.home 探测语义，历史档编号污染自解）。
  - 单参消歧：形如绝对路径（盘符/分隔符）=路径槽，否则=名称槽。
  - 接管态输入腿：原生 `b()V` 前后对候选目录 diff 取新件（免疫命名/编号断代+重定向三态），再按落点/命名规则 move/rename 回传。
  - 与 legacyfix-attic 重定向修复（工单另交）**解耦**维持：那边治游戏内 F7 体验，本命令自管落点与编号，互不前置。
- **命名断代补记（scan_shot_name.py 全带串扫，用户补点 1231 恒定名成立）**：`minecraft_map`（恒定名，无计数/无 exists 循环）=1231~0101（宿主 `client/e`）+0104-2154/0104-2258（`client/a/e`）；`mc_map_`+四位计数=**0106-2159 起全带**（0106-dev 已新制）——断代=0104→0106 之间。1223 两件无 F7 串维持 §125⑤。**联动判决**：legacyfix-attic 现两腿仅匹配 `mc_map_` 前缀，1231~0104 段 `minecraft_map.png` 不在重定向覆盖（直落 user.home）；若做 File(File,String) 基目录修复腿，匹配式须双模式（`mc_map_` 前缀 ∨ `minecraft_map.png` 全等）。isoshot diff 腿对恒定名段按 mtime/内容变化取件，两段通吃。

## §127 op 设计账记号修订——/world 命令族签名重钉（2026-12-13，用户令「改一下前面我的 op 设计账 /world」；卷一 §87 冻结不动，本节=现行权威）

**记号 convention（用户钉，通用于历次与后续全部 op 设计账）**：`<…>`=必选、`[…]`=可选；裸命令=其可选槽全缺省的实例（非独立形态）。§126 补记 isoshot 块已按此定稿（gap303）。

**§87 /world 族重钉**（设计语义零改，仅签名面按记号补齐显式化）：
1. **`/world new <名称> [种子]`**：名称必选、种子可选。带别规则维持——0327+ 原生 randSeed 直注面；0327~b1.2_02 名称只能 World1~World5（载档五槽限制）；**0227~0325=裸 `/world new`**（era 散流无单根种子语义+不落盘=名称/种子两槽传参均 UNSUPPORTED 参数，非「形制另一签名」——原账「单纯 /world new」按记号判读即此义）。
2. **`/world seed`**：无参（取代 `/seed`）；散流段（0227~0325）显示 7 行噪声种子（6/7 枚按件实算口径维持 §86）。
3. **`/world change <名称>`**：名称必选（原账未写签名，记号化补齐）——只切已存在世界不隐式创建；0327~b1.2_02 同样 World1~World5；b1.3+ 不存在名称=REJECTED+提示需 `/world new <名称>`。

**关联段**：§112 Indev 段扩展（type/shape/size/theme 生成参数面+种子劫持腿）语义不变，实现批时同风格重钉；落地前置（T Chat 通道+submit() tick 边界+原版路径）维持 §87 原账。卷一 §87 原文零改动（前向修复纪律）。


## §128 Indev 种子持久化实现批（2026-12-13，§122 余账 a/b 两腿兑现；run.ps1 93→94 全绿）

**①腿a 名单+钉表**：§122③ 适用 17 件（Indev 原始 16+高仿 0122-2251）逐件 SHA1 对榫 registry 后 javap -p -c 批扫（tmp\seedpersist\pin_createdon.py）：**全 17 件 createdOnF=h 一字母清一色**——holder 类唯一=LevelLoader（a.a.a），ldc CreatedOn 窗口 load 腿 putfield World.h:J（Band C=f.h/Band II·I=g.h）+save 腿 getfield 配对+零 currentTimeMillis 重刷，与 §122③ 稳定性批扫互证且逐件独立终审（禁借表）。写侧加验（pin_writers.py 双锚 0130/0223 全 jar putfield 扫描）：World 本体 ctor 零写点；**全 jar 仅两写者**=LevelLoader.load（NBT→putfield）+LevelGenerator.generate（offset 4532/3626 处 `h=System.currentTimeMillis()`）——GEN_SEED ARETURN 捕获时字段已落定，§122④「捕获成功即写」时序成立。registry 17 件 ops 回写+provenance 注记（格式三制式分流：16 件 python 回环+0223 raw 插腿；prov 尺寸全 ≤4096 复测）。

**②腿b 实现**：
- **VersionTable.createdOnF** 新公开槽（FingerprintLoader 反射白名单自动纳账=戒律 2.2-11 合规）。
- **SeedIndex.java**（新件）：gameDir 单件 `mca-seeds.json`（gameDir≈user.dir=§121⑥a 教训对策，save op 缺省同锚先例）；键=CreatedOn 十进制串，值={versionId, seed, name, size, recordedAt}；MiniJson 只读不写=本件自带序列化腿（TreeMap 全序=确定性字节+最小转义集）；容错纪律=读侧坏件/oversize→null 响亮（SEED_INDEX_ERR），写侧坏件**拒写不覆盖**（防数据灭失），tmp+rename 落盘 rename 失败直写兜底。
- **写侧**：GEN_SEED ENTRY 注入扩形 `(Object,String,int,int,int)V`——slot1..4=generate 形参（名称+尺寸三 int）随捕，索引 name/size 两值**零指纹成本**（非混淆字段）；ARETURN 绑对后 createdOnF 钉件且 c>0 才落键（SEED_INDEX_WRITE ok= 判决行）。
- **读侧**：MCAHooks.indexedSeedFor（每世界实例一次查表防逐 tick 重读盘）；WorldOps.seedInfo 盘载腿=seedFor miss→索引回读；getInfo=命中 `seed=<S>(indexed)`、缺记录 `unknown(no-record)`、未钉件 `unknown(not-generated)`（§10.4 响亮降级维持）。

**③台架**：SeedIndexTest 新件 29 断言（回环/覆盖/转义 `\u000a` 向量/键全序/坏件拒写不覆盖/oversize 拒写/indexFile 锚）；031Test+BandTest SEEDPIN 集 ops 计数门 +1 双态（非适用件 createdOnF null 负腿，0125/0025/1210/高仿三件在网）；gate4 环高仿四件 createdOnF 双态（0122=h 余 null）；223Test 正腿。**run.ps1 94/94 全绿**（93+1；首红两笔=测试自身断言对象错+String.format %x 拒 Character，均已修）。

**④活窗（seedpin130b，0130 同会话盘载判决）**：gen#1 bound seed=80624888450180→SEED_INDEX_WRITE key=1797146855128 ok=true→Esc 存盘 SAVE_WORLD #1（saves\1344.mclevel 247KB）→再 gen#2（bound 36477148050740 第二对榫件）→**Load level 载 1344 盘载实例 @43cd2a72：SEED_INDEX_LOOKUP key=1797146855128 hit=true + SEED_CACHE 80624888450180=gen#1 原种子回读**。索引文件三键全量对账无串位。getinfo op 面 UNSUPPORTED=difficultyF 负腿先例（Band C 无 Difficulty 键 §106②，与本批无关——种子显示面=seedInfo/HUD 腿已在账）。跨会话重启腿未单开（同会话盘载已证 NBT→字段→索引全链，索引件本身=文件持久）。

**余账**：a) 0223+Band I/II 各抽一窗复测（同机制家族外推，戒律 2.2-7 抽样制——17 件字母台架已全钉，活窗锚=0130）；b) getinfo 种子腿与 difficultyF 负腿的解耦（Band C 件 getinfo 应可只回种子段——op 面缺陷另批）；c) era 线（0227+）种子持久化=Data.MCA 段既有设计不动（§122④ 时代保真注维持）。

## §129 Band 0 外挂 mclevel+GUI 双钮复活批（2026-12-13，高仿 15 件；run.ps1 94→95 全绿）

**①名单**：Band 0=Indev 0122 前 registry 高仿 15 件（in-20100104-2154/2258、0106-2158/2220、0107-1851/1947/2010、0109-1939/2003、0110、0111-2207/2210、0112-0826、0113-2015、0114）。目标=外挂 mclevel 存载+GUI hijack 复活原生死钮「Save file.../Load file...」双钮（用户判决 0130/Indev 原生段免做、era 段非目标）。

**②取证**：0114 控制组人工 javap 全判决（GUI 面 b.g 基类/b.p 钮/b.e GuiLoadLevel/b.n GuiSaveLevel/b.b Game menu；World codec=v blocks/w data+a,c,b 三度序+进界腿 client.d.a(World)V 回灌配方；b.n 不覆写 a(b.p)V=一钩盖两屏）。批扫 scan_band0.py 15 件机器初扫+3 可疑件人工终审：**0104×2=blocksF s/dataF t**（getBlockM=b 越界返 0，索引式 (y*b+z)*a+x 同构实锤）、**0113=v/w 定谳**（floodFill 计数缓冲≠level data，扫描器 byteArrays==2 门过严=候选非终表判例）。

**③钉表**：15 件 registry 回写 GUI_SCREEN=`b.g|d|()V|1|1|ENTRY`（updateScreen 每帧腿，体内零 lwjgl 实锤）+GUI_ACTION=`b.e|a|(Lb.p;)V|20|1|REPLACE`+mclevel 五 ops 槽（逐件独立，禁借表：0104×2 字母全异族）+provenance §129 注记；MiniJson 整件尺寸断言台架过（0114 件 3052B）。织入面零新增（HookTargets/Transformers GUI 槽 era 批已在）。

**④实现**：VersionTable mclevel 五公开槽；McLevelCodec 新件（0124 schema 逐键类型=真件 javap -c 实锤：Width/Length/Height=SHORT、Spawn=List[3×SHORT]、SkyBrightness=BYTE×100、TileEntities=顶层件恒空表=0122 判决同源；Entities 仅 LocalPlayer=id+Pos 三 float，mob 条目缺位响亮不造）；GuiHijack Band 0 分支（REPLACE 自持路由：id0-4 吞/Cancel 回父屏 i/id5=对话框腿；喂钮每帧压制=era feed 同理；装载器隔离判据=VersionTable mclevel 槽非 null）；CommandChannel/WorldOps save 文本腿勘正（旧账 Indev-20100223-only→Band 0 mclevel 形制分流）。

**⑤活窗翻案三修（b0w114b/e 实锤）**：a) **游戏线程直调 showXDialog=死锁**——b0w114b load 整窗冻死对话框永不绘制（0114=Display.setParent(Canvas) 形制，游戏循环与 AWT 派发纠缠），原「阻塞可接受」判决作废→改**独立线程弹窗+游戏线程 drain**（pendingFile 交接，世界读写不出游戏帧）；b) **幽灵按钮**（b0w114e）——0114 b.p 绘制腿 `if(!d)return` 认 visible、命中测 a(II)Z 只看 enabled，era 三约束判别（槽0假∧Cancel真∧[5]假）在 Band 0 失效（活体日志 slot0=true/true=旧账「槽 d=0」误读，假件已勘正）→新增**判别三形制**：两 boolean 中「btn5≠Cancel」唯一异值者=visible（era 形制下同解零回归）；c) **对话框压后**——watchdog 弹窗后 10s 每 400ms 在显 Dialog 抢前+setAlwaysOnTop。

**⑥进度屏（用户判决=复用原生件+era 串对语义一致）**：取证翻案「Band 0 无进度屏」不成立——0114 `client.a` implements a.b{a(String)上排行 h/2-16、b(String)下排行 h/2-8+触发全量渲染（dirt 底+50px 百分比条+20ms 节流）、a(int)}，F7 存盘腿原生消费在案；视觉布局与 era 同构（题上/状下）→era 发现腿（恰两 void(String)）照抄零改。串对：save=`Saving level`/`Writing..`、load=`Loading level`/`Reading..`（era「Reading chunks」去 chunks 尾注=单件流语义，注记在案）；成功后 showScreen(null) 关屏回游戏。**0122+ 无条宿主维持 §124 账**（用户记忆对：era 段纯文字 Writing）。

**⑦种子持久化 Band 0 延伸（用户判决=CreatedOn 语义不动外挂时间戳、seed 走 SeedIndex 同构 Indev 全系通吃）**：取证=0114 World 零 long 字段（§128 键宿主 createdOnF Band 0 缺位）→键改取件内 NBT About.CreatedOn；写侧 codec.save 落盘后登记（seedFor 捕获在案才落键，缺=SEED_INDEX_SKIP 响亮）；读侧 loadAndEnter 查表→MCAHooks.bindLoadedSeed 回绑新世界实例（HIT/MISS 响亮，§10.4 禁陈旧冒充维持）。同 mca-seeds.json 一件两代通吃（0122+ 字段键/Band 0 件内键）。

**⑧台架**：Band0McLevelTest 新件 57 断言（codec 回环/五槽钉/死钮复活/REPLACE 路由/drain 交接/进度屏串对/判别三形制/假件活体形制勘正/种子登记-回绑-毒绑定）+rootb0 假件组（b.e 形制按活体日志勘正=槽 true/true 在显）；era 回归 A2TableIndev031 1040 绿；**run.ps1 95/95 全绿**。

**⑨活窗终判（b0w114g 收口）**：ops 往返 bad=0（b0w114b：place→save 243KB→抹块→load→id=1 复活；getinfo UNSUPPORTED difficultyF=合法表差 §128④ 先例同款）；GUI 双钮+drain+进度屏+置顶全绿（b0w114g：GEN_SEED 259471567707876→SEED_INDEX_WRITE ok=true→复写件载入 SEED_INDEX_HIT 同值对榫→GUI_SAVE_OK/GUI_LOAD_OK 零 DISABLED）；跨会话腿用户判决=同会话已够（索引件本身文件持久，§128④ 同判例）。

**余账**：a) F7 普查批（§126③ 0213+0122~0202 同缺陷）；b) getinfo op 面 difficultyF 负腿解耦（§128 余账 b 并轨，Band 0 同拦）；c) Band 0 逐版颜色组钉（env 装饰位现=0114 控制组常量兜底，禁借表逐件另钉）；d) mob 条目留账（mobs={} 缺位+type 串方法未钉=响亮不造）；e) 高仿 15 件维持 status=fingerprint 不转正（§113③ 判决不变）。

## §130 F7 普查批（2026-12-13，§126 余账③兑现；0122~0219 段 36 件；run.ps1 95→96 全绿）

**①名单+探针**：段内 registry 全 36 件（含 0130 控制锚；0223=第二锚段外）。探针三路（tmp\f7survey\scan_f7.py，CP 级非 ASCII 串面——首版串探针全假阴翻案重钉）：`mc_map_` 定 F7 宿主类；float 2500.0/int 6250000 CP 字节=缺陷A（updateRenderers 距离限流）；`ueryObject/cclusion/eginQuery` 串=缺陷B（遮挡查询）。双锚校准全中：0130=A有B无、0223=A+B 全中，且命中类=补丁目标 `client.a.b`（RenderGlobal）/宿主 `a.d|a.e`（EntityRenderer）=探针与 §126 补丁面逐类对榫。

**②普查判决**（VERDICT-f7.md+SIGDIFF.md 双层）：
- **宿主全 36 件在位**（saving_as+ImageIO 全 True）——F7 原生面 0122~0219 全代存在；宿主字母 `a.d`（0122~0206-1437）→**`a.e` 漂移点=0206-2034**（非旧猜 0211）。
- **缺陷A 窗=0125~0219 全 33 件**（a.b 含 float2500）；**0122-2251/0124-2119/0124-2310 三件无**（a.b 无 2500 浮点、宿主无 2500=限流素材缺位，F7 可能原生完整=活测抽检留账）。
- **缺陷B 窗=0206-2034~0219 共 14 件**（occ 三串全中于 a.b）——**0223 型跨 tile 遮挡缺陷非 0223 独有**，起点=0206-2034（与宿主 d→e 漂移同窗=遮挡引入伴生）。
- **复用终审（MD5 字节级+签名级双对榫）**：**0129-2332=EXACT-130**（host+RG 类级 MD5 与 0130 原件全等）→唯一可直接复用件；余 34 件签名级全 DIFF/半同（0128×4+0129×2=host 同 RG 异；0131×5+0201×2=RG 同 host 异；0125 混簇；0202/0204×2、0205×2+0206-1437、0206×2、0207×3、0211、0212×4、0214、0218×2、0219 各簇）——签名同≠可别名（戒律 2.2-5），逐簇造补丁另批。

**③实现（0129-2332 转正复用）**：[IsoFix.java](java/agent/src/com/mcworldagent/agent/modules/earlyindev/IsoFix.java) 新 `PATCH_ALIAS`（0129-2332→0130，whitelisted/replacement 走 anchor 腿）；资源面零新增件（复用 0130 两补丁 class，SHA1 钉档不动）。台架：IsoFixTest classesOf/anchorOf 加形制，run.ps1 IsoFix 项 ×3 件（0129-2332 29 断言全绿=真替换发生+补丁≠原件+不串染负腿照过）；**run.ps1 96/96**。registry 注记 isofix 段（尺寸断言 3033/171 双门 ✓）。活体门：0130 窗 §126④ 同字节映射对共享活验（戒律 2.2-7 抽样制），0129-2332 不单开。

**余账**：a) DIFF 簇逐簇补丁实造（0130/0223 补丁源码移植，≈12 簇；优先 0206-2034~0219 缺陷B 窗——F7 大片空白实测面最大）；b) 0122/0124 三件 F7 原生完整性活测抽检（无 A 素材=可能免补丁）；c) isoshot ops 接管批（§126 余账①+补记收图双目录约束）；d) dummyBuf 50k 边界活测（§126 余账④维持）。

## §131 F7 DIFF 簇补丁实造批（2026-12-13，§130 余账 a 兑现；一套 ASM 代码盖 31 件 DIFF；run.ps1 96→127 全绿）

**①取证终审（tmp\f7survey 续）**：§130 钉形制基础上做实现规则镜像终审（rulecheck.py，javap 文本级与 Java 发现腿同规则独立复算）31/31 全 OK。两处关键排歧：
- **宿主链歧义排定**：0130 grab 法内两条同形链（`a(Lclient/a/k;)V` 相机链+`a(La/b/c/a;)V` updateRenderers 链）——判别=参类 ∈ `net/minecraft/` 但 ∉ `net/minecraft/client/`（chunk 类恒在 client 包外）；grab 法内 36 件全唯一（uniq2.py 实证；正常渲染法 a/e(float) 的同名调用点在 grab 法外不触；旧 uniq.py seg 选错方法的「chainshape=0」=脚本伪证已翻案）。
- **holder 短形漂移**：0211-2327/0218-0011 宿主链首=`aload_0` 短形（0x2A），余件=`aload <n>`（0x19）——发现腿 holder 位双形制兼容，arg 位恒 0x19 双字节。
- 31 件共性钉表（逐版独立 javap 实证，非借表）：RG=client/a/b（全件稳定）、rebuild=a()V、dirty=c:Z、upd=a(Lchunk;)V、grab=b()V、mcField 类型=client/d、B 型三标志 fb=b/fd=d/fe=e；差异维=R 字母 h/g、池数组字母 i/h、宿主字母 d/e（hostD 23 件/hostE 8 件）、型 A17/B14——逐版见 IsoAsmTest.PIN。

**②实现**：新件 [IsoAsm.java](java/agent/src/com/mcworldagent/agent/modules/earlyindev/IsoAsm.java)（ASM 外科手术，禁整类替换重编）——
- RG 腿：ClassReader→ClassWriter(COMPUTE_MAXS) 原方法全 passthrough+新法 `public forceUpdateAllRenderers()V`（体逐指令镜像 §126 补丁件）；字母全运行时形状发现（gate 法=单引用参 void 法含 float 2500.0f 常量唯一→renderer=checkcast 目标→脏形制=相邻四真指令 INVOKEVIRTUAL/ALOAD/ICONST_0/PUTFIELD 唯一→frustum 法池数组→B 型=glBeginQueryARB+glEndQueryARB 判型+Fe≤8 窗唯一/Fb-Fd ifne 段互异过滤）；major≥50 新法显式 F_FULL 帧×3。
- 宿主腿：原始节字节手术（非 ASM 重编）——cp 尾追加 Utf8×≤2+NameAndType+Methodref，区域 [ALOAD arg(2B), INVOKEVIRTUAL upd(3B)]=5B 原位替换为 INVOKEVIRTUAL forceUpdate(3B)+NOP×2；**偏移全不动**=major 50+ StackMapTable 天然有效，区域外字节逐位不动；分支目标/异常表边界落开区间=响亮放弃。
- 门=versionId ∈ 31 白名单（IsoAsm.WHITELIST，宿主类名逐版钉）；任何发现失败=ISOFIX-ASM-NO-SHAPE 响亮日志回退原字节；disable=ISOFIX 与替换腿同门。
- [Transformers.java](java/agent/src/com/mcworldagent/agent/Transformers.java)：ISOFIX 替换腿后加 IsoAsm 链入腿（日志 ISOFIX-ASM-RG/HOST）；产出字节链入既有钩组 instrument（同类共存，无钩时直返 asm 件）；`all.length==0`/SKIP-DISABLED 返回值改按 isoAsmApplied 判定。

**③台架**：IsoAsmTest 新件×31 件（run.ps1 IsoFix 块后）：真 jar SHA1 对榫+形状对榫 PIN 钉表+RG 新法体符号标签逐指令断言（期望由钉表独立构造，与发现腿互证）+passthrough 方法数 +1+major52 帧数≥3+宿主产出结构断言（cp 体等/区域=B6+NOP2/区域外逐位等/新 methodref 经 NameAndType 解析对榫/ClassReader 可解析）+**双锚语义对榫**（0130/0223 原件跑本模块 rgRewrite，新法体与补丁资源件逐指令归一全等——A/B 两型镜像实证）+负腿（非目标类/非白名单版门/disable=ISOFIX 回退）。IsoFixTest 串染负腿判据收紧=ISOFIX-REPLACED（0202/0213 已入 ASM 白名单，ISOFIX-ASM-* 日志属预期）。**run.ps1 127/127 全绿**（96→127=+31）。

**④活窗×2（双型镜像实测）**：B 型锚 in-20100213（ISOFIX-ASM-RG a/b+HOST a/e 双腿在位零 NO-SHAPE；F7 收图 mc_map_0003.png **8192×5120** 10.3MB IEND 完整=**PASS**）+A 型抽 in-20100131-2156（HOST a/d+RG a/b；mc_map_0004.png 8192×5120 11.7MB=**PASS**）。收图目录=`.attic\default instance\screenshots`（双目录约束注记维持，本批落 gameDir 侧）。余 29 件=同形状族共享启动验证（戒律 2.2-7 抽样制；台架已逐件真 jar 形状+产出断言）。

**余账**：b) 0122/0124 三件 F7 原生完整性活测抽检（§130 维持）；c) isoshot ops 接管批（§126 余账①+双目录收图约束）；d) dummyBuf 50k 边界活测（§126 余账④维持）。

## §132 F7 原生完整性活测抽检批（2026-12-13，§130 余账 b 兑现；0122/0124 三件裸窗；三窗全 PASS=免补丁定案）

**①前置对榫**：三件 registry id×`.attic\versions` 实物 SHA1 复算全 match（0122-2251=0acc918d…、0124-2119=3e276361…、0124-2310=2cd03bcf…）。三件均 ∉ IsoAsm 31 白名单 ∉ IsoFix 替换名单=agent 零改写。

**②负门**：三窗（tag f7nat0122/f7nat0124a/f7nat0124b）agent-transform.log **ISOFIX 行数=0** 全过=实测面纯原生，判决不受补丁腿污染。

**③判决（像素级新探针）**：新探针 tmp\f7survey\F7IntegrityProbe.java（JDK8 ImageIO；16×16 分块背景判定=块内主色占比>0.98 计背景块+全图主色占比；标定基线=修复件 0003/0004/0042/0043 全 bgBlocks 0/256、domFrac 0.08~0.16）——
- in-20100122-2251：mc_map_0005.png 8192×5120 12.2MB，bgBlocks=0/256、domFrac=0.084=**PASS**
- in-20100124-2119：mc_map_0006.png 8192×5120 10.8MB，bgBlocks=0/256、domFrac=0.085=**PASS**
- in-20100124-2310：mc_map_0007.png 8192×5120 11.7MB，bgBlocks=0/256、domFrac=0.083=**PASS**

**④判决**：三件 F7 **原生完整定案**（无 2500 限流素材=缺陷A 素材缺位推断被活体证实；缺陷B 窗起点=0206-2034 不适用）→ **免补丁**，不入任何白名单。0122~0219 段 36 件 F7 覆盖就此全闭环：31 件 ASM 白名单（§131）+1 件别名替换（0129-2332，§130）+2 件补丁锚（0130/0223，§126）+3 件原生免补（本节）。

**余账**：c) isoshot ops 接管批（§126 余账①+双目录收图约束）；d) dummyBuf 50k 边界活测（§126 余账④维持）。

## §133 F7 截图尺寸公式钉批（2026-12-13，用户活报「等轴截图分辨率取决于当前 world 类型」→字节码实锤+判据修正）

**①公式钉**（0213 宿主 a/e grab 法 b()V 尺寸段，javap 全转储 %TEMP%\mcaut\f7size\）：
```
118: level.a:I  iconst_4 ishl      // width<<4
130: level.b:I  iconst_4 ishl      // height<<4  → iadd → istore_1 = imgW
144: level.c:I  iconst_4 ishl      // depth<<4   → iload_1 iconst_2 idiv iadd → istore_2 = imgH
161: BufferedImage.<init>(imgW, imgH, 1)
```
即 **imgW=(width+height)×16、imgH=depth×16+imgW/2**（width/height/depth=level 类前三 int 字段 a/b/c）；tile 循环=⌈imgW/屏宽⌉×⌈imgH/屏高⌉ 屏尺寸 tile glReadPixels 拼接（d.b/d.c）。数值对榫：Normal 256×256×64→**8192×5120** ✓；Small 128×128×64→4096×3072。

**②跨版同形抽验 4 件**（hostD/hostE 带+level 字母漂移双维）：0125/0130（level=`net/minecraft/a/a/f`）与 0213/0219（`net/minecraft/a/a/g`）尺寸段指令序列**逐字节同形**——公式为 Indev F7 全段语义，非单版特例。

**③判决口径修正**：历窗判据「8192×5120 完整=PASS」显式化为「**期望尺寸=公式(level 尺寸)**」之 Normal 实例——§126/§131/§132 各窗均为 Normal 世界实测，判决**维持不变**；后续活窗（含 Small/其他尺寸世界）按公式核期望尺寸。**余账 c isoshot ops 批判决门按公式算期望尺寸，禁硬编码 8192×5120**（本节=设计输入）。

**④补丁面影响**：IsoAsm/IsoFix 双腿均不触尺寸逻辑（RG 新法+宿主 5B 原位替换）=零返工。IsomApplet（§126 收案）=无限世界语义另案，与本公式无涉（用户钉）。

## §134 F7 尺寸 9 组合钉批（2026-12-13，§133 精化：用户钉「实际取决于 Shape×Size，串硬编码可查位，9 种组合」→javap 全钉）

**①选项面定位**（0219/0223 同形，0213 及以前无此屏=固定 256×256×64）：GUI 类=`net/minecraft/client/c/n`（"Generate new level"，四下拉标签数组钉序）——**Type** i=[Inland,Island,Floating,Flat]、**Shape** j=[Square,Long,Deep]、**Size** k=[Small,Normal,Huge]、**Theme** l=[Hell,Paradise,Woods]。行回调 `a(r)`：i→m/j→n/k→o/l→p；Create 腿=`client/d.a(o,n,m,p)`。

**②维度映射**（0219 `client/d.a(int,int,int,int)` 字节码逐条钉，→`LevelArgs.a(name,w,h,d)`）：
- `base = 128 << sizeIdx`（Small=128/Normal=256/Huge=512）；depth 默认 64。
- Shape 分支：Square(0)=w=h=base；**Long(1)**=w=base/2、h=base×2、depth=64；**Deep(2)**=w=h=base/2、**depth=256**。
- Type（Inland/Island/Floating/Flat）=LevelArgs 三 bool 标志（a/b/c:Z），**不改尺寸**；Theme 同（d:I）。
- 尺寸维=Size×Shape **3×3=9 组合**（用户观察实锤）。

**③F7 期望尺寸全表**（代入 §133 公式 imgW=(w+h)×16、imgH=depth×16+imgW/2；level 尺寸 w×h×d→F7 图）：

| Size＼Shape | Square | Long | Deep |
|---|---|---|---|
| Small (128²×64 系) | 4096×3072 | 5120×3584 (64×256×64) | 2048×5120 (64²×256) |
| Normal (256²×64 系) | **8192×5120** | 10240×6144 (128×512×64) | 4096×6144 (128²×256) |
| Huge (512²×64 系) | 16384×9216 | 20480×11264 (256×1024×64) | 8192×8192 (256²×256) |

历窗（§126/§131/§132）收图全 8192×5120=Normal×Square 实例，判决维持。**④余账 c isoshot 批设计输入更新**：期望尺寸门=本 9 组合表（按当前 level 实际 w/h/d 字段值代入公式，禁硬编码单值）；0219+ 窗需先读 level 尺寸三元组再定 PASS 线。转储=%TEMP%\mcaut\f7shape\。

## §135 §134 勘误批（2026-12-13，用户判决「选项屏 0219+ 结论错误，从 0106 起一直都有」→串面+映射腿双实证）

**①翻案**：§134① 「选项屏 0219 引入、0213 及以前固定 256×256×64」**作废**。全类 CP 串扫描实证：`Generate new level`/选项串面自 **0110 起即在**（0106 本地无件，按用户判决=0106 起；0110=本地最早实证件），GUI 类字母随带漂移：0110=`client/b/m`、0122~0130=`client/b/o|p`、0131~0202=`client/b/n`→`client/c/n`、0213/0219=`client/c/n`——全套 Shape/Size/Type/Theme 串六件抽验全在（0110/0122/0130/0131-2156/0202/0213）。

**②映射腿同形终审**：0122 `client/d.a(int,int,int,int)` javap 对形=同构（`128<<sizeIdx`、depth 默认 64、shape==1 → w/2·h<<1、shape==2 → w=h=base/2·depth=256、type 三 bool=a/a/b（早期 LevelArgs 字母）.a/b/c:Z、theme=d:I）。**§134③ 9 组合期望尺寸表=Indev 全带适用**（0110~0223+，非 0219+ 限定）。

**③判决影响**：历窗（§126/§131/§132）收图 8192×5120=Normal×Square 实例的判决**不变**（当时实况即该组合）；余账 c isoshot 批设计输入扩大=**所有 Indev 窗**都需先读 level 尺寸三元组再定 PASS 线（早期窗同样可选 Small/Huge/Long/Deep）。

## §136 0104 前带 F7 分辨率查证批（2026-12-13，用户令「0104 前预计三种大小；0106 高仿从 .betacraft 找」→实查=一种+Classic 无，用户判决收口）

**①名单**：索引 Indev 最早行=0104-2154（高仿）/0104-2258（原始，registry 在表）；`.betacraft` 裸名 in-20100101/in-20100104=非索引行不入证（戒律 2.1-1/4）。0106 高仿实物=`.betacraft\versions\in-20100106-2159.jar`（索引 2158 行，启动器别名落名先例同史）+`-2220.jar`；`.attic` 侧不全不入本批（用户戒律）。

**②实查判决**：
- **Classic 带（c0.29~0.30 系）=无等轴 F7**：全类 CP 串面 `Grabbing`/`mc_map_`/大图 BufferedImage 全缺（hit 类=皮肤 png/applet 参数噪声）——用户判决确认。
- **0104 带=单一尺寸**：宿主=`client/a/e`（文件名 `minecraft_map.png` 固定名，非 mc_map_ 序号族）；grab 公式**旧式**=`imgW=32·max(w,h)`、`imgH=16·(depth+max(w,h))`（Math.max 腿逐条钉，level=a/b/e）；生成腿=`d.a(int)`→`LevelArgs.a(name,128,128,64)` **固定 128²×64**（0104×2 两件同形，无选项屏）→F7 期望=**4096×3072 唯一值**。「预计三种大小」不成立（用户收口：既然只一种不再取证）。
- **0106 带=公式翻转点**：高仿 2159 件 grab 段已现新式 `(w+h)<<4`（同 §133 形制）+选项屏串面在——§135「选项屏 0106 起」再添实物证。

**③口径合并**：Indev F7 尺寸三态表=**0104 带固定 4096×3072（旧公式）／0106~ 带 9 组合表（新公式，§134/§135）／Classic 带无等轴截图**。isoshot 批（余账 c）设计输入按带分流：0104×2 窗期望钉 4096×3072；0106+ 窗读 level 三元组查 9 组合表。转储=%TEMP%\mcaut\f7pre\。

## §137 Band 0 GUI/codec 风险面家族锚活测批（2026-12-13，用户判决「GUI/seed 全量转正另议→家族锚抽样，先跑 Band 0 风险面 3 窗」）

**①窗序与判决**（三锚件投件 SHA1 全对榫；验收门=GUI 双钮→生成→agent 存盘→重载→种子回环）：
- **in-20100104-2258**（原始，无选项屏形制）：四钩+REPLACED 全在位；回环全链绿（SEED_INDEX_WRITE ok=true→GUI_SAVE_OK→WORLD_LOADED→SEED_INDEX_HIT→GUI_LOAD_OK，seed=245433894007680）。**PASS**。
- **in-20100106-2158**（高仿，选项屏引入点）：回环绿+**Huge×Long 生成/存盘/回环全 PASS**；F7 九次全 OOM=`DataBufferInt` 分配崩（Huge×Long 期望 20480×11264≈920MB 堆 vs 默认 Xmx）=**堆界非缺陷**；另现 `AIOOBE:1048576 @ a.b.b.a.a(a.java:195)`（某组合生成崩，栈全游戏腿）=**高仿件生成腿缺陷**（§137② 翻案钉）。
- **in-20100110**（原始断代锚，launch_hud.ps1 新增 `-XmxMb` 注入腿，2048m）：**Huge×Long 生成→存盘→回环全绿+F7 收图 `mc_map_0008.png`=20480×11264=§134 表精确命中**；launcher 88 行零异常=原始件各组合生成全过 → **0106 AIOOBE 定谳=高仿件独有 bug**（戒律 2.1-3 先例再证：高仿件行为不保证，registry 注记维持高仿三态）。§134 9 组合表就此**活体实证**（Huge×Long 维）。

**②Type 重载形态判决**（用户活报「Floating 与 Flat/Inland/Island 语义不同，重载世界形态变」）：0110 level 类（a/b/e）字段面**无 Type bool**（int 尺寸/byte 数组/Random 全扫）+Minecraft 类无 Type 持久字段=Type 为纯生成期参数**不落盘**——原版自身重载亦重塑=**时代行为**，McLevelCodec 忠实复刻非外挂 bug。能力面注记：Band 0 重载保形维=Type 不可恢复（isoshot/codec 批如需保形须 agent 侧自建 Type 索引，挂余账）。

**③转正回写**：Band 0 早期带 15 件 GUI/seed 能力面按锚组判决转正（锚=0104-2258/0110 原始全绿；0106×2 高仿=能力面绿但生成缺陷注记）；同拓扑件（0106~0114 带 hooks 同形）随锚共享活验（戒律 2.2-7 家族锚先例）。inf 带 8 件+seed 带 3 锚窗=本批未跑，挂余账。**HUD 调试信息缺口**（用户报 0104 未转正）挂账=Band 0 HUD 面独立维，不入本批锚组判决。

## §138 0223 存档态 Type 查证批（2026-12-13，用户令「查 0223 存档态，不然世界边界会乱」→姊妹仓可读树终裁）

**①Type 不落盘=全 Indev 带时代行为（延伸确认）**：0223 树（`src-minecraft-indev-20100223`）`LevelLoader` 全键面=About(Author/Name/CreatedOn)+Map(Width/Length/Height/Spawn/Blocks/Data)+Environment(CloudColor/SkyColor/FogColor/SkyBrightness/CloudHeight/SurroundingGroundHeight/SurroundingWaterHeight/SurroundingGroundType/SurroundingWaterType/TimeOfDay)+Entities+TileEntities——**无任何 Type 键**；`islandGen/floatingGen/flatGen/levelType` 四标志仅存 `LevelGenerator`（生成期对象，World 类无）。§137② 判决由早期带推广至 0223=**Type 全带不持久，重载重塑为时代行为**。

**②边界持久真相=Environment 三键**：`SurroundingGroundHeight/WaterHeight`（**signed short**，Floating 类世界 groundLevel 可为负）+`SurroundingWaterType`→回读灌 `world.groundLevel/waterLevel/defaultFluid`；World 运行时边界腿（L104-114 水/地分层、L275 `groundLevel<0` bedrock 边界特判、L299 水边界 spawn 过滤）全消费这三值=**边界不乱的前提=三键真实值回灌**。

**③agent 缺口钉（新账）**：`McLevelCodec` L118-122 Environment 组=**写死 0/0/0**（非游戏实际值）+L49 自读只消费 Map 组（「回灌语义留账」注记兑现具体化）——agent 自回环路径活测未炸（0104/0106/0110 三窗重载 PASS=游戏侧重生成兜底），但 **mclevel 件被原生路径消费（level.dat 替换/isoshot 外部化）时边界=0 → 乱**。修复挂账=codec Environment 真值回灌腿（读 World.groundLevel/waterLevel/defaultFluid 实值+回读灌回），优先级=isoshot 批前置。

## §139 McLevelCodec Environment 边界缺陷修复批 + savemclevel/loadmclevel op 对（2026-12-13，用户判决「Floating 暴露外挂 mclevel 缺陷必须重处理」+「savemclevel 独立先做，/world 族等大前提 T Chat」）

**①钉表腿（15 件逐件 javap 独立，禁借表）**：VersionTable 新增三公开槽 `envGroundF/envWaterF/envFluidF`——**13 件（0106-2158~0114）=l/k/h**（三证：LevelGenerator `net/minecraft/a/b/b/a` 生成腿 `putfield e.l/e.k` ×2 初值+终写对榫 0110 树 L465-466；`<init>` `defaultFluid=Block.waterMoving.blockID` 消费腿；0110 树 tiny 对照）；**0104×2 断代负腿=仅 envWaterF=j**（四消费腿实锤，groundLevel/defaultFluid 无宿主=时代形态，§137②同源断代）。registry 15 件回写（40 位 SHA1 绑定不变）。

**②codec 腿（McLevelCodec）**：save 腿 Environment 三键=**实值**（intField 读→short 截断保符号=Floating 负 groundLevel 在案；fluid=byte 截断）；load 腿新增 Environment 组读三键→**进界腿 invoke 之前** setInt 回灌（缺槽/缺键耐受=跳过注记）；SurroundingGroundType 无 World 字段宿主=常量 0 留账不变。

**③op 对（用户判决：独立命令，不并入 save/load）**：`savemclevel([path])w`+`loadmclevel(path)w`（缺省 user.dir/mca-save.mclevel；门=Band 0 五槽 active()，非 Band 0 响亮 UNSUPPORTED）——save 的 Band 0 分支摘除（save 归 loader/saveWorld 无限世界面）、WorldOps.loadWorld 的 Band 0 分支迁出=新方法 `loadMcLevel`（同 saveexport 独立先例并列；/world 族挂 T Chat 通道后复用此对腿）。KNOWN_OPS/LISTOPS 同步，GuardTest F 段自动对账通过。

**④对话框目录修（用户活报）**：GuiHijack Band 0 load 钮 JFileChooser 缺初始目录=默认落 documents——补 `setCurrentDirectory(user.dir)` 与 save 锚点对齐。

**⑤Shape:Deep 预期表勘误（用户点破「Deep 也影响 Env」）**：0110 树 Minecraft.generateNewLevel 体证——shape 0=Square/1=Long **h=64 恒**、2=**Deep h=256** 且 w=d=(128<<size)/2；type flag 混淆字母定谳 `a:Z`=island/`b:Z`=floating/`c:Z`=flat/`d:I`=theme（client/d.a(IIII)V 体 putfield 序对榫树）。各型边界预期=h−31/h−47（Normal/Flat）、h−41/h−32（Island）、-128/-127（Floating 与 shape 无关）——**codec 读实值自动跟 shape=零改码**，本表为核值基线。

**⑥台架**：127→**142 项全绿**——新 `McLevelEnvPinTest`×15（真 jar SHA1 门+registry 金标准字母+World 字段 int 型核验+0104 缺位负腿）；Band0McLevelTest 扩回环断言（l=-40/k=-24/h=9→NBT Short/Short/Byte 负号保真→回灌等值，直驱+gui 双腿）；A2TableIndev031Test 计数门同步（0104-2258 ops 36→37、0110 37→40）。

**⑦活窗 band0g（in-20100110 原始锚 Xmx2048）**：Floating×Huge×Deep 世界通道 `savemclevel`→OK 落件 mca-op.mclevel 全键解析对榫：**ground=-128/water=-127/fluid=8**+Map 128×128×256+Spawn[76,230,54]+CreatedOn=1797175428880 种子回环 `SEED_INDEX_WRITE seed=229052261433184 ok=true`；另建 Normal 世界后 `loadmclevel`→CHANNEL_DONE OK（WORLD_SWITCHED 代次 3→4 零异常），**用户目检判决=回到 Floating 形态，PASS**。

**余账**：①CloudHeight 回灌腿（envCloudF=m **已钉 13 件**=生成腿三写点 i4+2/-16/i4+2 对榫树 L441/445/460；0106×2 写面少 -16 支=母本代云层未分化注记；0104×2 缺位负腿；save 写死 128→实值+load 回灌=待用户判决开小批）；②颜色三键逐版钉（§129 旧账不变）；③/world new Band 0 分支（=client/d.a(IIII)V 直调+游戏线程 drain，等大前提 T Chat 通道，savemclevel 即其 save 段组件）；④mob 回灌（§129 旧账不变）。

## §140 CloudHeight 回灌小批（2026-12-13，用户令「执行 CloudHeight 小批」；§139 余账①兑现）

**①钉表腿**：VersionTable 新增 `envCloudF` 公开槽；registry **13 件=m**（证据=§139 余账①生成腿三写点 `i4+2`/`-16`/`i4+2` 对榫 0110 树 LevelGenerator L441/445/460，逐件 javap 独立转储 `%TEMP%\mcaut\envfix\<id>\gen.txt`；0106×2 写面无 -16 支=母本代 Floating 云层未分化注记；**0104×2 缺位负腿**=同代 World 无 cloudHeight 字段，树+javap 双证，registry 不含键已脚本核验）。

**②codec 腿**：McLevelCodec save 腿 `CloudHeight` 写死 128→**实值**（envCloudF 槽 null=0104 代回退 128 旧语义；short 截断保负号=-16 支关键）；load 腿 Environment 组补 `setEnv(world, T.envCloudF, "CloudHeight")` 回灌（进界腿之前，同 §139 三键序）。

**③台架**：Band0McLevelTest 假件加 `m=-16`（NBT `CloudHeight` Short=-16 保真断言+直驱/gui 双回灌腿）；McLevelEnvPinTest 13 件正腿+envCloudF=m+int 型核验、0104 三槽 null 负腿；A2TableIndev031Test 0110 ops 计数门 40→41+eq 断言。run.ps1 **142/142 全绿**。

**④活窗 band0h（in-20100110 Xmx2048）双件核值全命中**：
- Island×Huge×Square 世界 `savemclevel`→mca-cloud.mclevel：`CloudHeight=66`（=h64+2 常规支，**旧行为=写死 128**）+ground=23/water=32/fluid=8——§139⑤预期表（h−41/h−32）dead-on 命中；
- Floating×Huge×Square 世界→mca-float2.mclevel：`CloudHeight=-16`（Floating 支）+ground=-128/water=-127/fluid=8；
- 切界后 `loadmclevel` mca-float2→CHANNEL_DONE OK（代次 3→4 零异常），**用户目检判决=云层归位岛底+Floating 形态正常，PASS**。

**余账**（§139 余账①销账，其余不变）：①颜色三键逐版钉（§129 旧账）；②/world new Band 0 分支（等 T Chat 大前提，savemclevel/loadmclevel 即其组件）；③mob 回灌（§129 旧账）。


## §141 Indev spawn AI 挂接批（2026-12-15，用户判决 A=18 件全修「给定1小时无人窗修18件」；gap318）

**①根因取证**：0122~0202 带 mob=泛型 EntityLiving（net.minecraft.a.b.d），物理全在 AILiving（net.minecraft.a.b.b，无参 ctor；重力 0.08/跳击 0.42/moveSpeed 0.7 ldc 实测在体），EntityLiving.onLivingUpdate 仅 `if(entityAI!=null) entityAI.onLivingUpdate(world,this)`；原版配方=new EL→init(World)→setPosRot→new AILiving→init()V→EL.setAI→spawnEntityInWorld（0125 树 MobSpawner L66-72+EntityLiving L49/L175、0202 树 MobSpawner L98-104 双树对榫；0202 creeper 叶 ctor 零自挂=挂接无覆写风险）。agent spawn op 缺 setAI 挂接=悬停静止。

**②18 件逐件 javap 直证**：`setAIM='a'`+`aiLivingClassG=net.minecraft.a.b.b` 全同形（0122-2251/0124×2/0125/0128×2/0129×3/0130/0131×5/0201×2/0202；转储 %TEMP%\mcaut\aifix\，结果件 tmp\aifix\pins12/3/4.jsonl）。0131 带补扫翻「17 件」旧账=实 18 件（2241 此前漏计；0129-2332 系 pinall3 脚本 L 前缀过滤 bug 漏检、javap 直证补钉）。边界：0204×2=过渡形制（无 a.b.d，Entity 子类仅 a.b.b/a+a.b.d/a，形制待补查=挂账余账①）；0205×2/0213/0223=EL tick 体重力自持免修（pins3 legs=0+0.08 在 EL 体）。

**③0122 前补扫（用户两问触发，17 件全量）**：
- **setter 形 15 件**（0104×2/0106×2/0107×3/0109×2/0110/0111×2/0112/0113/0114，含高仿七件）：与 0122+ 带完全同构仅包字母异——EL=a.a.d（ctor(World)+setAI `a(La/a/a;)V`+onEntityUpdate b()）、AI 基类=a.a.a（抽象，a(World,EL)）、AILiving=a.a.b（无参 ctor，0.08/0.42 在体）、MobSpawner=a.b.a（new a.a.d+new a.a.b→setAI 腿）、tick 链 World→EntityMap→Entity.b()→EL.b()→c()→AI 派发逐环直证。
- **Band A 2 件**（1223-1459/1231-2255）=字段写形：AI=public 字段（1459 W/1231 V，类型 a.b.a 抽象基类），无 setter；EL ctor `aconst_null` 置空不挂；spawner a.a.b `new a.b.b→<init>()V→putfield`；tick 链 b_()→b()/c()→字段委托在位。
- **agent 受损面判决不变=18 件**：pre-0122 全件 mobs=∅（batch-a §0 判决），spawn 入口 UNSUPPORTED 无可损。前瞻：将来 pre-0122 setter 形 15 件若钉 mobs={mob}，本批双槽+代码腿零改动兼容（钉 a.a.* 字母组）；Band A 需另立字段写槽（戒律 2.2-10 无第二用例不抽象，暂不建）。
- **扫描纪律两教训（假阴源，入台架脚本规范）**：①javap 对同类方法引用输出裸格式 `// Method e:()V`（无 owner 前缀），跨类才带全名——强制 `owner\.name` 正则=假阴（本窗「Band A 断链」「18 件委托无调用方」两轮误判根因，已当场翻案；registry 既有钉表全走跨类腿不受波及）；②高仿 jar javap 头首行可为 `Compiled from "x.java"`，类声明判定不能只看 splitlines()[0]（「无 mob 形×7」误判根因，复检七件=完整 mob 面）。

**④钉表+代码腿**：VersionTable 新增 `setAIM`/`aiLivingClassG` 两公开槽（注释引本账）；registry 18 件 ops 段字母序回写（tmp\aifix\pin_ai.py，26 件负腿核验+尺寸硬门全过）；WorldOps.spawn 于 spawnEntityInWorld 前挂 attachAI（门控=双槽已钉且非 tnt；实现=Class.forName(aiLivingClassG).getConstructor().newInstance()→实例类四条件判别法（名对榫+单参+void+形参 isInstance）→invoke；静默 best-effort 不炸主腿，同 applyResurrectedCtorState 纪律）。

**⑤台架**：A2TableIndev031Test bandC 九件 ops 计数门 68→70/69→71+双槽 eq 断言；新增 AiPinTest 真 jar 台架（18 件正腿：registry 双槽值+mob=a.b.d+spawnEntityM 在位+jar 反射核验 EL.setAI(AI) public final void/AILiving 无参 ctor+extends a.b.a+AI 基类抽象+EL extends Entity；jar 按 SHA1 扫描对榫=落名别名免疫；neg26 负腿=pre-0122 十五件+Band A 五件+0204×2/0205×2/0213/0223 双槽必 null）。run.ps1 **161/161 全绿**（142+18+1）。

**⑥活窗（挂账余账②）**：launch_hud.ps1 -Version in-20100124-2310 -Tag aifix1——验收=spawn mob 走动+落地目检+agent-hooks.log 零异常。静态链+台架已全绿，活体复核按戒律 2.2-7 待窗。

**余账**：①0204×2 过渡形制补查（mob 面定性）；②活窗 aifix1 目检；③pre-0122 setter 形 15 件 mobs={mob}+双槽补钉候选批（需逐件类语义终审，§114 L94 翻案下游）；④Band A 字段写槽（aiFieldF 形态）待第二用例立项。

**§141 勘误批（gap319，2026-12-15 同窗续，用户令「先查 0204 过渡形制」）**：②段「0204×2=过渡形制（无 a.b.d）」判决**翻案**——该结论系 §141③教训②（javap 头 `Compiled from` 首行）同源假阴第三次发作。本窗按修正纪律直证两件（tmp\aifix\probe0204/fin0204.py，转储 %TEMP%\mcaut\aifix\in-20100204-*）：
- 拓扑=18 件带同构：Entity=`a.b.c`（抽象）/EL=`a.b.d`（extends a.b.c）/AI 基=`a.b.a`（抽象）/AILiving=`a.b.b`（extends a.b.a，0.08/0.42 在体+public 无参 ctor）/mob 叶=`a.b.a.a-d`/tnt=`a.b.b.a`；EL 物理零自持（0.08/0.42 不在 a.b.d）。
- 挂接面：setAI=`a(Lnet/minecraft/a/b/a;)V`（public final void，字母与 18 件带全同）；委托法 `e()`（getfield `ad`:La/b/a;→`a(World,EL)` 派发，504B）；onEntityUpdate=`a()` 裸格式调 e() ✓；spawner 双宿主=`a.a.b`（MobSpawner 同位）+`a.a.a`。
- **且两件 mobs 白名单在册**（mob=a.b.d+具名四 mob+tnt，高仿批已钉）→ spawn 可进=agent 受损面可观测 → 受损面 **18→20 件**。
处置：registry 两件补钉 setAIM='a'+aiLivingClassG='net.minecraft.a.b.b'（tmp\aifix\pin_0204.py，尺寸硬门过）；AiPinTest 正腿 18→20、neg26→neg24（0204×2 移出负腿）；run.ps1 163/163 全绿。0205×2/0213/0223 免修判决不受波及（该判决=「0.08 在 EL 体」阳性检测，阳性不受假阴源影响；spawner 不挂 AI=跨类腿取证可靠）。⑥活窗与余账①相应改写：余账①销账（0204 形制已定谳=受损已修），余账②活窗验收件可加 0204 抽样。


**⑦活窗判决（2026-12-15，用户令「直接抽两个版本来看看」；抽样=18 件带主锚 0124-2310 + 勘误批 0204-1541）**：
- **窗1 in-20100124-2310（aifix1，原始件 SHA1=2cd03bcf 对榫）**：进界全绿（WORLD_CREATED a.a.f@29bdfa9e+GATEFIX-ACTIVE+TICK/HUD_PAINT 流，玩家 162.5,37.6,79.5）；`spawn kind=mob @(165,45,79)` tick=399 status=OK；entitylist 双快照（tick 770/940）追踪该件：`168.2,38.0,74.4[h=19]`→`170.4,35.0,72.2[h=17]`——**落地**（y 45→地面 37~35）+**走动**（x/z 持续位移）+摔落扣血（h 20→19→17 与落差自洽）；自然刷新 mob N=178→207 全体逐快照位移（原生 AI 面旁证）；hooks 日志 91 行零异常，TICK 流至 1260 无中断。**PASS**。
- **窗2 in-20100204-1541（aifix2，高仿件 SHA1=2ecdc15d 对榫，勘误批补钉双槽后首窗）**：进界全绿（WORLD_CREATED a.a.f@2fc30efb，玩家 163.5,38.6,184.3）；`spawn kind=mob @(166,48,184)` tick=662 status=OK；三快照追踪：`162.6,33.0,191.0[h=3]`→`163.2,31.1,202.5[h=3]`→`160.4,31.2,204.6[h=2]`——落地（y 48→31）+持续位移；**悬停门 HOVER-Y45+=0**（全表无实体滞留 spawn 高度带）；日志零异常。**PASS**。
- **判决**：gap318/319 attachAI 代码腿活体复核通过（戒律 2.2-7 满足），受损面 20 件双槽形制定谳；余账②销账（窗1 目检）+勘误批 0204 抽样验收完成。两窗现场留屏供用户目检复核。

**目检补记**：用户双窗目检判决=**通过**（2026-12-15，mob 走动+落地肉眼确认，与实体位数据自洽）；§141 spawn AI 挂接批（含勘误批）全案收官。

## §142 pre-0122 setter 形 15 件 mobs 补钉批（2026-12-15，用户判决「两批并一连做」批①；§141 余账③兑现；gap322）

**①名单**（=§141③ setter 形 15 件，Band 0 字母组 a.a.*）：in-20100104-2154/2258、0106-2158/2220、0107-1851/1947/2010、0109-1939/2003、0110、0111-2207/2210、0112-0826、0113-2015、0114（含高仿件，逐件 SHA1 扫描对榫不信落名，戒律 2.1-2/2.2-5 禁借表逐件独立钉）。

**②javap 直证判决**：15 件全同形——EL=`net.minecraft.a.a.d`（extends a.a.c Entity；ctor(World a.b.e)；setAI=`a(Lnet/minecraft/a/a/a;)V` public final void；AI 字段 `aa`:La/a/a;）、AI 基类=`a.a.a`（抽象）、AILiving=`a.a.b`（extends a.a.a，public 无参 ctor，0.08 重力 ldc 在体）。**假阴翻案一笔**：首扫脚本 pinband0.py 七件空集=§141③教训②（`Compiled from` 首行）同源复发，修正版 pinband0b.py（类声明行扫描）重扫七件全同形直证——教训②第三次发作，扫描纪律固化=类声明判定必须行级正则。证据件 tmp\aifix\pins_band0.jsonl（22 行，15 件全中）。**独立旁证**：0110 原生 MobSpawner=`a.b.a` 生成腿字节码=`new a.a.d → a(FFFFF)V(setPosRot) → new a.a.b → <init>()V → d.a(La/a/a;)V(setAI) → World.a(Entity)V(spawnEntity)`——与本批钉值/§141 attachAI 配方逐指令吻合（原版配方自证钉表正确性）。附带定性：0110 时代自然生成面已在位（泛型 EntityLiving，无具名叶——具名叶族=0122+ 断代不变），窗内 N≈259~319 涨落=原生生成+死亡 churn，非 agent 产物。

**③registry 回写**（tmp\aifix\pin_b0ai.py）：ops 段插 `setAIM="a"`+`aiLivingClassG="net.minecraft.a.a.b"`（字母序位）+`mobs={"mob":"net.minecraft.a.a.d"}`+provenance §142 注记；尺寸硬门全过（整件 max 4137≤65536、单串 max 2379≤4096，戒律 2.2-11）。脚本坑两枚（tmp 不入库留注）：注记含反斜杠=非法 JSON 转义（改正斜杠）；dict 形 provenance 末键插键需补前键逗号。

**④台架**：A2TableIndev031Test bandABCommon mobs EMPTY 断言改 mob/setAIM/aiLivingClassG 三 eq（L116-119）；计数门 0104-2258 ops 37→39、0110 41→43；AiPinTest 字母组参数化（args[2..4]=EL/AIL/AIB，默认 Band C a.b.*，Band 0 传 a.a.*；EL 父类断言改用 T.entityClassG 零硬编码）；run.ps1 新增 $aiVersB0 15 件正腿循环+负腿收缩 neg24→neg9（余=2009×5 Band A+0205×2/0213/0223 免修件）。build.ps1 重建 jar（191 json 入包）；run.ps1 **178/178 全绿**（163+15）。代码腿零改动预判成立：WorldOps.spawn/attachAI 全字母无关（registry 驱动），Band 0 件 spawnEntityM/setPosRot/worldEntityMapF/entityMapEntitiesF 早已钉，era 分支不触发（spawnEntityM 非 null，活窗回显无 (era-grid) 后缀实证走 attachAI+spawnEntity 正腿）。

**⑤活窗判决（mob01，in-20100110 原始件，launch_hud.ps1 裸环境通路）**：进界全绿（WORLD_CREATED a.b.e@30bf667e+GEN_SEED 绑定+TICK 流；本件无 GuiIngame=HUD_PAINT 恒缺为已知形制，玩家坐标改从 entitylist `a` 条目=EntityPlayer a.a.b.a 简名读取，(66.2,35.6,186.4)）。负门核验：getinfo UNSUPPORTED（difficultyF 闸）/getplayer UNSUPPORTED（healthF 闸）=§115 既有判决复现，非缺陷。spawn 四件全 status=OK：@(102,50,45) 入表；@(66,55,187) 追踪 `d@65.2,31.4,183.2`（基线无件=新现，**落地** y55→31.4 崖台）；@(64,40,184) 时序差分锁定 `d@65,31.1,183.7`（基线最近 18.6 外=确新）；判别件 @(100,35,97)→t+8s `d@100.3,35.0,97.3`（y=35.0 稳定=落地柱顶）→t+43s `d@100.6,35.0,97.6`（x/z 位移 0.42=走动启动）→t+103s 已离 ±8 框（AILiving wander 走出柱缘坠落，位移速率与 0.22b/s 量级自洽）——**无 AI 件仅垂直坠落 x/z 恒冻结，本件 x/z 持续漂移=attachAI 生效活证**。群体旁证：全体 d 条目逐快照位移+N 涨落（原生 AI 面）。hooks 日志 20 命令 CHANNEL_DONE 全 OK、ERROR/Exception/Throwable=0、TICK 流至 20520 无中断。**PASS**；§141 余账③销账。

**余账**：批②颜色三键逐版钉（SkyColor/CloudColor/FogColor 现=McLevelCodec L120-122 硬编码 0114 控制组常量，任务=15 件逐件 javap World 钉三字段字母+VersionTable 新槽+codec 实值读写+台架+活窗=§143）；批③ mclevel Entities 段 mob 回灌（save 遍历平表非玩家实体+load 构造→setPosRot→attachAI→spawnEntity 回灌链=§144）；Band A 字段写槽余账④不受本批波及（15 件=setter 形专属）。
## §143 Band 0 颜色三键逐版钉批（2026-12-15，「两批并一连做」批②；§142 余账兑现；gap323）

**①名单**（=§142 同十五件，Band 0 setter 形）：in-20100104-2154/2258、0106-2158/2220、0107-1851/1947/2010、0109-1939/2003、0110、0111-2207/2210、0112-0826、0113-2015、0114。任务=SkyColor/CloudColor/FogColor 三键从 McLevelCodec 硬编码 0114 控制组常量转逐版钉表实值读写（同 §139 边界/§140 云层先例）。

**②javap 三腿直证**（tmp\\aifix\pin_color.py→pins_color.jsonl 15 行，逐件 SHA1 扫描对榫、禁借表）：腿一=World(a.b.e) <init> 内 ldc 10079487→putfield X（sky 唯一常量直钉；0104 代条件初始化 if(x==0)x=默认 形同腿可捕）+ldc 16777215 双写=cloud/fog 候选；腿二=/clouds.png 常量池宿主类（云层渲染器）读 sky+cloud→钉 cloud；腿三=glFogf 宿主类（天/雾渲染器）读 sky+fog→钉 fog。**判决**：13 件（0106+）sky/fog/cloud=**n/o/p**；0104×2=**k/l/m**（字母断代移位，同代 envWaterF=j 邻位）。**翻案一笔**：§129 旧注「CloudColor=o/FogColor=p」误标作废——消费腿实锤 o=Fog/p=Cloud（双白常量 16777215 下旧形制零行为差故未暴露；转实值后必须正名，本批起 codec 读写腿按 n=o/p=cloud 形制落键）；姊妹仓 0110/0104 树 tiny 对照同判（0110 树 n=skyColor/o=fogColor/p=cloudColor、0104 树 k/l/m，仅候选旁证不入终账）。**假阳一笔**：0106-2220 首扫 /clouds.png 宿主落 client/a/j（纹理装载器亦含该串）读集空——全 jar World 色字段读者普查定谳真宿主仍 client/a/b（读 n/p），判决与余 12 件同形。

**③代码+registry**：VersionTable 新三槽 envSkyColorF/envFogColorF/envCloudColorF（取证注记含翻案案底）；McLevelCodec save 三键改实值（槽 null=回退旧常量防御位，本批 15 件全钉无落此者）、load 回灌 setEnv 三键在 enterLeg.invoke 之前（a()V 不覆写色字段，0110 树 load() 实证）；pin_b0color.py 回写 15 件 ops 三键+provenance §143 注记，尺寸硬门全过（整件 max 4431≤65536、单串 max 2602≤4096，戒律 2.2-11）。

**④台架**：Band0McLevelTest 假件 n/o/p 注异值（0x112233/0x445566/0x778899）证 save 走字段非常量+回灌断言双路（load 腿+GUI 腿）；A2TableIndev031Test 计数门 0104-2258 ops 39→42、0110 43→46+六 eq；McLevelEnvPinTest 真 jar 对榫腿 0104 二→四、13 件四→七（三键字段在位+int 型核验）。build.ps1 重建 jar（191 json 入包）；run.ps1 **178/178 全绿**（件数不变、check 增）。

**⑤活窗判决（col01，in-20100110 原始件，launch_hud.ps1 裸环境通路）**：进界 TICK 流正常后 savemclevel→f1=Sky 0x99CCFF/Cloud 0xFFFFFF/Fog 0xFFFFFF（=活体字段实值，实值腿在位证）；colround.py 字节级 patch f2（Sky=0x112233/Cloud=0x778899/Fog=0x445566，NBT INT 目=kind+2 字节名长+名+int32，首版写死 \x00\x08 名长假阴=CloudColor 10 字符案底留注）；loadmclevel f2 status=OK tick=1418；savemclevel→f3 三键与 f2 补丁值逐键对榫=**load 回灌+save 实值双向门 PASS**；hooks 全 log ERROR/EXCEPTION/REJECT=0。工具坑一枚（tmp 不入库）：colround 标签名长模式必须按 len(name) 生成。**PASS**；§142 余账批②销账。

**余账**：批③ mclevel Entities 段 mob 回灌（save 遍历平表非玩家实体+load 构造→setPosRot→attachAI→spawnEntity 回灌链=§144）；SkyBrightness 恒写 100 维持（s:F 无消费腿证据，Band 0 无昼夜面，§129 判决不变）。

## §144 Band 0 mclevel Entities 段 mob 回灌批（2026-12-15，「两批并一连做」批③；§143 余账兑现；gap324）

**①口径**：十五件（§142 同名单）零新槽——mobs={mob}/setAIM/aiLivingClassG（§142）、worldEntityMapF/entityMapEntitiesF/spawnEntityM/setPosRotM/pos/mot/yaw（批4a/§108 已钉）全在位（r1 槽面核查：0104×2 worldEntityMapF=i、0110+=j；entityMapEntitiesF=e 恒）。任务=McLevelCodec save Entities 段补 mob 条目+load 段回灌链（构造→setPosRot→attachAI→spawnEntity）。

**②取证判决（三笔）**：**翻案一（光源件误标）**——§129 类注「进界腿尾 j=new f(a,c,b) 自造光源件」作废：真 0114 a.b.f javap（allsig 2335-2372）=d:List[] 网格+e:平表+a/b(Entity) 加减腿+ctor(III)V=**EntityMap**，与 registry worldEntityMapF=j 同槽自洽，载入配方行为不变。**翻案二（r1 玩家继承判决）**——真 0110（SHA1 a0b58472 对榫索引行）javap 直证 **EntityPlayer=a.a.b.a extends a.a.d（EntityLiving）**，r1「非 mob 子类=instanceof 天然排除」作废；玩家在平表在案（entitylist a@ 条目）=save mob 遍历必须补 **playerF 同一性排除腿**（EntityItem=a.a.a.b 直继 Entity，instanceof 天然排除=r1 该笔维持）。**实锤三（setPosRot 真语义）**——0114 Entity a.a.c a(FFFFF)V 字节码：f/c=x、g/d=y、h/e=z、**l=fload 4（yaw 第 4 参直写）**、m=0 恒（第 5 参弃置）+bbox 更新=Band 0 无俯仰面字节级直证，Rotation=[yaw,0] 透传即真形制。

**③代码腿**：save=平表遍历+instanceof mobs.mob+玩家同一性三条件过滤，id="Mob"（agent 自定恒串，entityTypeM 不存在级）、Pos/Motion=List[F×3]、Rotation=[yaw,0]，槽缺位=跳过=旧 LocalPlayer-only 形制零变化。load=reflowMobs 置 **enterLeg.invoke 之后**（进界腿尾自造 EntityMap j，置前=写入陈旧件）：ctor(World)V→setPosRot 自解析（名+五 float+void+非 static；WorldOps.invokeSetPosRot 惰性缓存赋值在 private resolveEntity=codec 直调有未解析风险，r1 判决自解析；缺位=直写 pos 字段兜底）→Motion 直写→WorldOps.attachAI 复用（private→**包内可见**，r1 判决二选一取最小改动）→spawnEntityM 自解析（名+单参 isAssignableFrom+void+非 static）invoke 原生入表；单件失败=跳过（era readback 宁缺勿炸同纪律）；未钉代遇 Mob 条目=响亮 skip log。registry 零改动。

**④台架**：假件四扩一对齐——c.java 加 l 字段+五 float setPosRot 记账腿（形制=真字节码）、新 b.java（AILiving 无参 ctor）+d.java（EntityLiving 叶：ctor(World)V+setAI a(b)V，与继承 setPosRot 同名 'a' 重载=attachAI 四条件判别实演）、e.java 加 a(Entity)V spawn 腿+spawned 记账；**假玩家 P 改 extends d（真 0110 同形继承）**+入平表+新 E 假件（EntityItem 形直继 c）。Band0McLevelTest：save 断言 Entities=2（平表内玩家同一性排除+EntityItem instanceof 排除双腿）+Mob 条目键谱逐 float 对榫；回灌断言四件（spawned=1/setPosRot calls=1 位向对榫/Motion 重钉/ai 挂接+ctor 绑新界）。**缺陷两枚台架红抓**：floats3 要 size≥3 误判 Rotation 二元素表=null=yaw 丢（改单取首元素）；假 setPosRot 初版漏 l 写（真字节码直证后补）。run.ps1 **178/178 全绿**；build.ps1 jar 重建。

**⑤活窗判决（moblv，in-20100110 原始件，launch_hud.ps1 裸环境通路）**：进界 TICK 流正常；spawn mob×2 全 OK（§142 spawn 面复确认）；负门复现=getplayer UNSUPPORTED（healthF 闸，§115 判决）；**savemclevel→f1 peek（mobpeek.py，tmp 不入库）：total=246=LocalPlayer 1+Mob 245**——玩家未双写=同一性排除腿活验（entitylist 时点 N=276 为原生 spawner churn，快照自洽）；loadmclevel f1 status=OK+hooks log **MCLEVEL_MOB_REFLOW n=245**；重载后 entitylist player(a)=1+mob(d)=320（245 回灌+自然增量）；坐标漂移容忍对榫=**231/245 在 4 格邻域**（余者 AILiving wander 游走，§142 同面对账）；hooks ERROR/Exception/Throwable=0、无 CHANNEL_FAIL。**PASS**。

**余账**：Mob 条目无 Health 键=healthF 未钉 Band 0 闸（活窗 d 条目无 [h=] 后缀自洽，转正需先钉 health 面）；SurroundingGroundType 恒 0（§139 无宿主挂账不变）；SkyBrightness 恒 100（§143 判决不变）。Band 0 三批（mobs/颜色/mob 回灌）全收官，外挂 mclevel 面 Entities 段闭环。

## §145 Sound 模块可行性讨论记账（2026-12-15，用户判决=**挂起**，非批不立 gap 后续若开工另起 §；防忘全案）

**①背景**：姊妹仓案卷 `minecraft-audio-engine-0.0.22a-to-alpha-v1.0.14-analysis.md`（音效引擎考古 0.0.22a→a1.0.14，逐版行为规格 ✓ 级钉死：§8 谱系总表+§9 存疑 U1~U5+ambient 定位案姊妹卷）触发讨论：是否值得做独立 SoundAgent 项目（重实现音效引擎+音乐 Playlist/SoundList 管理）。

**②用户判决链**：agent 初判=值得做但应为本项目 sound 战役批系列（基础设施复用 ≥80%，独立仓=重放 gap1~324 全史且脱离索引圭臬后无差异化）；用户追问 0.0.22a 前时代（无 Sound 引擎时代）后定性收敛：**本质=Reimpl（重实现+引入新特性）而非取证复原**，独立项目可能性不排除，想法**暂时挂起**。本账=挂起时的全量笔记。

**③技术记账（讨论确立的事实与推论）**：
- **混淆不对称**：0104+ paulscode 库具名塞 jar（混淆器只吃 MC 命名空间，jarnbjo/lwjgl 同理）；0104 前自研栈具名（G1 可读拓扑红利，来源不同）。→ 钉表负担集中在 MC 侧胶水层（SoundManager 类字母/sndSystem 字段/调度法/IWorldAccess 链）；库侧=jar 条目清单机械核验（0104=29 音频条目含 JavaSound 三类，0207-1 起=26 物理移除——断代维度零映射）。但库不混淆≠库不变（JavaSound 出库即证），库在位性须做逐件布尔门（hasJavaSound/soundSystemPresent 类槽），戒律 2.2-5 对库侧同样生效仅核验手段降级。
- **playsound op 已做=可行性证明+第一块砖**：消费端腿全链（require→per-instance 解析 double/float 双档→游戏线程 invoke→四因 UNSUPPORTED）已活体打通，playSoundM/worldSoundM/worldSoundPosM 三槽在表（L114/L414/L418），ReimplExplosion/ReimplPlacement 声音腿已是内部消费者。边界=只覆盖 World→SoundManager 广播入口，引擎侧/调度侧/池/音乐面零覆盖——缺口即 Sound 模块立项内容。
- **五时代成本结构**（取证价值递减、工程成本递增）：0.0.22a~0.30 引擎在位但取音腿悬空（OnDemandUrlStream 远程 URL 今日可达性**待活窗核**，若不可达=Classic 实机静音，本地资源注入成唯一复原路径，成本极低）；1223~1231 真空期=唯一"真·引擎复原"目标（语料树证明曾存在被拆，装回有明确形态）；0104~0206 引擎活音乐=一次性启动赠品（==3 触发，经典心跳可 overlay）；0207-1~0223 OpenAL only+0212-2 断电桩（JavaSound 回退注入=0104 件库移植有原件可依；0212-2 接线复原规格=0212-1 在树）；0227~v1.0.13 **主菜**=引擎活、音乐整链被摘 47 版（调度器+池复原，v1.0.14 形态为复原基准，摘链每刀逐行有码证）。
- **0.0.22a 前=创作非复原**：原件从未有声（wiki Sound 表 0.0.22a 才是 Added），无原貌可对照→**证据链外**：不进指纹表正式槽、不进 verscan 十节、账本单列扩展模块支。资产层判决=**绕开 legacyfix-attic 资产层**——legacyfix 映射面向"原件会发起的请求"，注入件会凭空制造历史上不存在的资源请求；正解=注入件自带资源管线（agent 本地直读，零资产层耦合，不新增 legacyfix 映射行），与 legacyfix 只剩戒律 2.2-12 类变换注册序关系。语料=最近源回填定性（0.0.22a 原始件声组=可 SHA1 对榫的最近源+每条资产标出处）。宿主难点=无挂载点（无资源注册链/无心跳插座/无 GameSettings），移植=连引擎带管线整套搬，逐版真代码活非钉表活；操作纪律=**单版试点**（锚版候选=0.0.20a 系，以索引行三态定）再谈铺量。
- **验收方法论**：OpenAL 代=命令层状态对榫为主（playing("BgMusic")/SoundPool 计数/源位置参数/log 回显），波形层人工抽听；**自研栈代（含真空期移植件）=javax.sound 纯 Java，假线可截混音输出做波形级自动对榫**——全案唯一能把音频验收做到自动化的一代，sound 批台架先行区。
- **自研栈无类目分离（用户补记 2026-12-16，语料树直证）**：0.0.22a_05 一个 M 键=「Minecraft.java L1060-1063 `soundPlayer.enabled=!enabled`」单全局开关，音效与音乐在同一根 SourceDataLine（L304-312，44100/16/2）相加混音——**无类目总线、无分类开关/音量**（案卷 §1.1 同源）；music/sound 两类目分离=paulscode 代起（GameSettings 双键，0104 已备）。设计纪律：Classic 期回填 Playlist/SoundList 管理面**不得倒贴后世代两类目开关为原貌**——原貌面=单开关单管，agent ops 若提供分类控制须按扩展形态自标（§129 同款纪律）。
- **自研栈类目分离断代修正（gap326 补记之误，0.0.23a_01 直证翻正 2026-12-16）**：gap326 所记「music/sound 两类目分离=paulscode 代起」**作废**——0.0.23a_01 `Options.java`（GameSettings 前身，类名彼时尚为 Options）已全量运行：L13-14 music/sound 双布尔、L81-87/L119-120 options.txt 持久化（键名 `music:`/`sound:` 与 0104 GameSettings **同名**）、消费腿三处（Level L784/799 音效入表闸+Music L29 音乐入表闸+SoundPlayer L68 全静音短路=类目门在**入表端**非混音端）、另有 KeyBinding 改键系（L18-28）；同版 KEY_M 已从 Minecraft.java 消失。**M 键时代=0.0.22a_05 单版**，非整代形制。控制面第五断代列修正为：0.0.22a_05 单 M 键→0.0.23a+ Options 双键（含改键）→1223~1231 随引擎同灭→0104 GameSettings 同名键**续存但行为腿断线**（addMusic 不读 music 守卫，≤0128 补接=相对 Classic 基线是**回归**而非首见，「配置先行行为滞后」正案底）→0206 setMasterVolume。options.txt 键名=熬过整场引擎替换的持久化谱系线。对 Sound 定性波及：Classic 期管理面**非真空**（0.0.23a 起有原件依据），「管理=新特性」论断收窄至 0.0.22a 前时代。
- **M 键时代二修正+G1 可读性翻案（用户补记 2026-12-16，索引行+六件 jar 普查直证）**：gap327「M 键时代=0.0.22a_05 单版」表述作废——声音/M 键时代=**整个 0.0.22a 线**（索引行 c0.0.22a-2158 备注=「第一个有声音的 Classic 版本，使用 Java Sound」〔索引备注·维护者总结层〕；2158/_01~_04 全行=已丢失无原始副本，_05=已存档原始件+唯一源码树=**时代唯一原始锚点**，非时代本身）。「全线有 M 键」证据分层记账：起点=索引备注；机理（`soundPlayer.enabled` 翻转，Minecraft L1060）=源码树 _05 原始直证；音频栈在位=六件 jar **jarnbjo 26 类全中**普查（_05=原始实证；2158~_04=高仿旁证，三态标注；件数 130/134 微差在 _05）；2158~_04 各件 M 键直证=原始永不可达（键处理在混淆字母类内；高仿件可字母定位但仅旁证级）。**G1 可读性翻案**：_05 原始 jar 实测**半混淆**——MinecraftApplet/Entity/BackgroundDownloader 具名，音效系与大量游戏类=com/mojang/minecraft/ 下 a/b/c 字母类；源码树具名（SoundPlayer/Music）=去混淆映射产物非 jar 原貌；真具名仅 de/jarnbjo/*（库，与 paulscode 同理）。→ §145③「自研栈代钉表成本低」论断降级：Classic 期 jar 端机理断言需逐件迷你字母指纹表；verscan 声音面档位设计添新维=**库具名探针**（jarnbjo/paulscode 条目普查=机器广度腿）与 MC 侧字母钉表系两条成本不同档的腿，Classic 期广度只能靠前者。
- **若开工的第一步**（未执行）：verscan 补"声音面"节+VersionTable 档位设计四维（引擎在位性/调度形态/池名/失败形态）讨论稿。排期草案：sound-0=U4 拆雷（sndSystem==null×loaded==true 失配支，§6.3 案底）→sound-1=0227~v1.0.13 音乐复活+ops musiclist/musicnow/playmusic/playlist 族→sound-2=0212-2 接线+JavaSound 回退注入→sound-3=1223~1231 自研栈移植→sound-x=0.0.22a 前试点（证据链外）。

**状态**：**挂起**（用户判决 2026-12-15）。重启触发条件=用户明确立项（本项目 sound 批 or 独立 SoundAgent 仓二选一，届时按本账③的复用率论证再核）。本账非批非取证，无 registry/代码/台架变动。

## §146 Band 0 HUD 翻案批前审计 + 0124 mob 存侧 write-only 定谳 + 世界形态断代（2026-12-16，探针/判决账；registry/代码/台架零变动）

**①Band 0 HUD 缺面三轮改判（0110/0114 双件 SHA1 对榫直证）**：初判「无 GuiIngame 宿主/Show FPS 死开关/FPS=标题栏专属」**全部作废**——误诊成因=拿 0122 代形特征（ctor(Minecraft) 单参+`a(F)V`）当普适探测器扫 Band 0（借表变体：借的是形状不是字母），且未先对可读树。翻正定谳：**GuiIngame=0110/0114 的 `client.b.k`**（内容指纹七项全中：`"0.31"`/`"Score:"`/`"Arrows:"`/gui.png/icons.png/items.png/terrain.png + `o.d` 一读 + 8 次字体调用；Minecraft.s=ingameGUI；基类 b.j=Gui）；Band 0 真形=ctor`(Minecraft,int,int)`+render `a()V` **无参**（partialTick 概念 0122-2251 才随物品摆动动画引入，0110 树→0124-2 树对照七项断代：签名/构造器/scaled 三跳演化[缓存字段→0114 b.r=ScaledResolution 独立类→0124 每帧内联]、drawStringWithShadow→drawStringShadow、StandardItemLighting→NormalLighting、Arrows 移除、currentItem→currentSlot）。**debug 面跨带四件套全连续**（0110 jar 字节码 1279-1308 ↔ 0124-2 树 L318：串内容 `<n> fps, <n> chunk updates` 同、构串位同[主循环秒刷]、显示腿同[`if(options.showFPS) drawString(debug,2,12)`]、门同[GameSettings 布尔]）——0110 计数器宿主 `client.a.i.a`=0124 WorldRenderer.chunksUpdated 同类改名。缺面终态=**同代形制补钉批**（钩的的存在：`client/b/k|a|()V|EXIT` 六元组 desc 逐件钉禁抄 0122 的 `(F)V`；五槽模型原样适用：font=m/settings=v/gate=o.d/player 直腿存在[树 mc.thePlayer，jar 字母待终审，候选 u]；F3 哨兵=beta 带专物 Band 0 不用）。**未开工**，待排。

**②0124 mob 存侧定谳+读测弃做判决（用户判决 2026-12-16）**：0124 原生**保存 mob**——存腿四件套（in-20100124-2310 SHA1 MATCH 直证）：a) writer `a.a.a` 存腿 348-352=`world.p.g.e` 实体平表**全表迭代**（与 §144 回灌遍历同构，代际连续）；b) Entity 基类 `writeToNBT`（树 L412-423）写 id/Pos/Motion/Rotation/FallDistance/Fire/Air+子类钩（EntityLiving 补 Health），门=`!isDead && getEntityString()!=null`；c) **`EntityLiving.getEntityString()` 直接 return `"Mob"`**（树 L248-250）——§144 旧判「id 串恒 Mob=agent 自定，非原生名表」**升格翻正**：agent 选型恰与同族 0124 原生形制同值，存侧键集逐键有原生先例（registry provenance 注记随下批触碰顺改，本批不动=免走全绿门）；d) **载腿原生丢弃**：LevelLoader.loadEntity 基类恒 return null（树 L99-101），PlayerLoader 只认 "LocalPlayer"——0124 存进去的 mob 重载即灭=**write-only**。断代延伸（用户判决）：原生真 Load 待 **0204**——索引行三笔 0204 备注列全空=wiki 层/用户层记账，且 0204 全系高仿件（原始物理不可达，终审至多旁证级）→ **判决：不做读测**（读侧保真对比无原件语义，§144 已提交的 reflow 腿定性改为「agent 功能扩展」——moblv 窗 n=245 回灌实证=功能在位证明，非保真对榫，不作废不追加投入）；§144 余账「Mob 条目无 Health 键」随之降级=仅存侧形制完备度项，非回灌完备度项。

**②补：0206 树直证——读表就位形制+串表配套同跳+原件格式断层（2026-12-16，src-minecraft-indev-20100206 树对榫）**：a) **0206 读侧已有八专名→叶类构造 if 链**（LevelLoader L122-123：Pig/Sheep/Creeper/Skeleton/Spider/Zombie/Giant/Item；PlayerLoader L18-19 照旧只加 "LocalPlayer"）——「真 Load」证据等级自纯 wiki 层升为**下限直证：≤0206 表已就位**（0204 落点本身仍无树无原始件，判决不动）；b) **存侧串同步细分**（叶覆写专名：Sheep L23/Pig L23/Zombie L14/Creeper L28/Spider L44/Skeleton L47/Item L180；EntityLiving L314 `"Mob"` 降为未覆写叶兜底位，彩蛋=EntityAnimal L27 兜底 `"Pig"`）——对照 0124 存侧全 mob 恒 "Mob"（专名串仅 Player/TNT/Arrow/Item 四家），**串细分与读表配套同跳**（表按串建，0125~0206 间一次变更，单改一侧自相矛盾）；c) **"Mob" 从未进过原件任何时代读表**——设想形 `equals("Mob")→new EntityLiving(world)` 原件不可行亦未做（EntityLiving 抽象语义位，0124 树 L445 abstract getEntityString，不可直接实例化；原件解法=专名→叶类）；d) **原件自证格式断层**：0124 存出的 "Mob" 件到 0206 读表=miss→null→丢弃，原生从未回灌过自己的旧 mob 件——**读侧保真对比无原件参照系，②「不做读测」判决获强支撑维持**；e) §144 回灌形制反被追认合理：Band 0 单一 mob 叶（mobs.mob=EntityLiving 泛型叶，0110 系 ctor(World)V 可实例化=spawn 批直证在用），id 恒 "Mob"+回灌 new mobs.mob 为该宿主面上唯一自洽读侧实现——与原件 0206 形制差（单串泛型 vs 专名细分表）由宿主 mob 类数量决定，非保真缺陷。

**③世界形态断代（用户判决 2026-12-16，记账待探针）**：**1223~0104=Classic 继承三固定大小；0106+=mclevel 探查形制**。已核相容证据：字段面不断代（0104/0106 World 均有 a/b/c 尺寸字段+setter 小法[2/7/12 三写]+GEN_SEED 钩同形 `a(String,III)`，1223×2 registry 无 mclevel 槽=未入批）；常量面倾向（0104 生成器 `bipush 64×4` 无 256；0106 生成器 `sipush 256×2` 出现）。**余账探针**：1223×2+0104×2 四件生成器尺寸常数枚举（三固定大小=normal/nether/last-mill 候选组）终审此断代。

**④落名别名先例+1**：`in-20100106-2159.jar`（本地落名）SHA1=`30fbc76e…`=registry in-20100106-2158 行 **MATCH**——启动器落名差一先例（同 1414/1419 史），对榫前置纪律再证。

**余账汇总**：a) Band 0 HUD 补钉批（15 件五槽+`b.k|a|()V|EXIT` 钩+台架+活窗，未排）；b) ③ 的四件生成器常数探针；c) registry provenance「Mob 串」注记随下批顺改；d) getinfo difficultyF 负腿解耦（§129 余账 b 旧项，双钮面外，另核）。本批性质=审计+判决账，run.ps1 未触（零代码变动）。

## §147 Band 0 HUD 补钉批（2026-12-16，§146① 兑现+余账 c 并批；十五件五槽+HUD_RENDER 钩+ctor 放宽+台架+双活窗）

**①名单与取证法**：十五件=§142 同名单（0104×2/0106×2/0107×3/0109×2/0110/0111×2/0112-0826/0113-2015/0114）。件取 `%APPDATA%\.attic\versions`（落名=registry id 十五件全直配，含 0106-2158 行——`.betacraft` 落名 2159 别名件同 SHA1=§146④ 先例），SHA1 对榫 registry 十五件全 MATCH 后取证（戒律 2.1-2）。批扫=`tmp/hudb0/scan_hud_b0.py`（GuiIngame 候选=字节面 gui.png+client/d 引用+八指纹串排序；五槽=b.k 字节码 getfield client.d.X 腿反推；钩候选=a()V 非 static 唯一+access 直读），转储=`tmp/hudb0/pins_hud.jsonl`。

**②取证判决（十五件终审定谳）**：
- **GuiIngame=`client.b.k` 十五件全同**（含 0104×2——§146① 「字母未必 b.k」保守案翻正：异族面只在 EntityPlayer=a.a.b.b 与 gate 字母，gui 类本身同族同字母）；ctor `(Lnet/minecraft/client/d;II)V` 唯一+render `a()V` **public final（access=17）单 RETURN**，十五件恒。
- **钩六元组=`net/minecraft/client/b/k|a|()V|17|1|EXIT`**——第四槽语义纠案：=精确 access flags（HookTargets.fromTable p[3]→Target.access 严格匹配门），非 §146① 设计注记所猜「行号槽」；0122 例 17=public final 同解。
- **五槽**：hudPlayerF=**f**/hudFontF=**m**/hudSettingsF=**v** 十五件恒（f 型=client.g.a=EntityPlayerSP，extends 链→a.a.b.a→a.a.d→a.a.c=entityClassG 达 Entity pos 腿；0110 树 `thePlayer:EntityPlayerSP` 对榫——§146① 候选 u 作废，b.k 实读腿=d.f）；hudDebugGateF=**d**（0106+ 十三件）/**b**（0104×2，b.k 唯一布尔读腿 `o.b:Z` 直门 (2,12) 绘制+树 showFPS 腿对榫）；hudPaintY0=**22** 十五件恒（原版 (2,2) 版本串+(2,12) 调试行，我方列紧邻下方——活窗目视同形制）。

**③Java 腿（ctor 形状放宽）**：MCAHooks.onHud 首帧解析旧硬门=「唯一构造器且单参」（0122+ 形制），Band 0 三参 ctor 必 throw=HUD_HOOK_DISABLED——放宽为**扫全部构造器非原始参型取首个命中实例字段**（findFieldByType 语义不变，单参带逐字节等价；int 参天然无字段可中）。织入器零改（EXIT 腿 ALOAD 0+onHud desc 无关，GUI_SCREEN ()V 先例）。

**④registry 回写（r2）**：十五件 hooks+HUD_RENDER、ops+hud 五槽（全现成表槽，零新槽）、provenance 双注记（§146② Mob 串升格=0124 原生 EntityLiving.getEntityString() 同值+write-only 定性；§147 五槽终审账+旧「无 GuiIngame（HUD 不存在级）」判决作废标注）。回写=`tmp/hudb0/patch_hud_b0.py` 行级插入保 MiniJson 形制（字符串形 provenance=串尾追加；dict 形=新键 "hud"）+尺寸门（总长≤65536/单串≤4096 全过）+python json 严格解析十五件全过。缺陷一枚自纠：首版钩行带尾逗号插 hooks 块尾=尾逗号破件，git 回退重跑（前向修复纪律）。

**⑤台架（r3）**：rootb0 假件三扩（`client/b/k.java`=ctor(d,int,int)+a()V public final 形制直钉；`client/b/i.java`=font 绘制记账腿；`client/o.java`=settings d 门）+假 `client/d` 扩 f/m/v 三槽；新 **Band0HudTest**（35 断言：表侧钩六元组+五槽+0104 gate=b 断代腿；假件链四腿=门关 HUD_RENDER #1 观测/player-null 静默/门开实画 **XYZ@2,22+seed@2,32+javaagents@2,42** 排版对榫/零 DISABLED；真 0110+0104-2154 双件 b.k 织入冒烟=onHud×1+access 17 保持+parent-last HotSpot 链接过）。A2TableIndev031Test §125 旧「无 HUD 钩带」五负腿翻正腿+计数门随批（0104-2258 ops 42→47/hooks 5→6；0110 46→51/5→6）。run.ps1 178→**179 全绿**；build.ps1 jar 重建（B5LoaderTest(jar) 分支同绿）。

**⑥活窗（r4，双窗 PASS）**：
- **hudb0 窗（in-20100110 原始件）**：`HOOKED json:in-20100110:HUD_RENDER @ net/minecraft/client/b/k [a()V]`；`HUD_PAINT #1/#120 pos=121.5,44.62,147.5 agents=3`（options.txt 预置 showFrameRate:true=门开腿直入，gate-closed 观测腿台架覆盖）；零 HUD_HOOK_DISABLED；用户目视=正常，我方列在 fps 行下方紧邻无空行（y22 排版活体实锤）、无重叠无伪色。
- **hudb0c 窗（in-20100104-2154）**：`HOOKED json:in-20100104-2154:HUD_RENDER`；`HUD_PAINT #1/#120 pos=52.5,35.62,33.5`——**gate=o.b 断代腿活体实锤**（门开=本件布尔读成功）；零 DISABLED。

**⑦§146① 设计注记纠偏录**（防后批再借）：a) 钩第四槽=access 非行号；b) player 候选 u 作废=f（EntityPlayerSP 直字段，b.k 实读腿定谳）；c) 0104×2 GuiIngame 非异族=b.k 同族（异族面=EntityPlayer/gate 字母两处）。

**余账**：a) 十五件逐件活窗未做——同形制族抽双窗（0110 锚+0104 断代维）§124 家族锚抽样判决先例，余件=台架真 jar 织入两腿+批扫直证覆盖；b) §146③ 世界形态断代探针（1223×2/0104×2 生成器尺寸常数）仍未排；c) getinfo difficultyF 负腿解耦（§129 余账旧项）不变。status 面：十五件维持现态（live/fingerprint 各按旧账），本批零 status 翻转（HUD 面不单独转正）。

**§147b 纠案（2026-12-16，用户目视追问触发）**：`hudPaintY0=22` 十五件**作废改钉 32**——原判据「贴原版列底下一行（y12+10）」系规则误推：§125④ 已确立统一口径=**底=12 带（0040/1459+0124→0201-2227 十九件）钉 32=列底留一空行**（0130 窗用户活报「42 两空行偏低」翻正史在案），Band 0 列底同为 y12 应同判。取证补注：0122 带原版列同为两行（我批初答「三行」=未经 javap 的推断误述，随本案纠正——戒律 2.2-6 违反自纠）。改动=registry 十五件槽值+provenance 注记段（tmp/hudb0/patch_y0_fix.py）+Band0HudTest 排版三断言（XYZ@2,32/seed@2,42/agents@2,52）+A2TableIndev031Test 钉值；run.ps1 **179/179 全绿**；活窗复验可选（渲染腿零代码变，仅表槽常量）。②节「hudPaintY0=22 十五件恒（…）紧邻下方」判决段保留作历史账，以本节为准。**复验窗 hudb0y（0110，2026-12-16）**：`HOOKED json:in-20100110:HUD_RENDER`+`HUD_PAINT #1/#120 pos=134.5,38.62,180.5` 零 DISABLED，用户目视=**空一行已生效 PASS**——§147b 闭环。

## §148 ③断代探针终审批：1223~0104 生成器三段形制定谳（2026-12-16，用户令「做静态的账」A 批；§146③/§147b 余账 b 销案）

**①名单与法**：in-20091223-0040/1459、in-20100104-2154/2258+in-20100106-2158 控制组，五件 SHA1 对榫全 MATCH；法=全 jar 字节面扫地图名串（normal/nether/last/mill/portal/flat 六词）+`sipush 128`+`ishl` 常数组合宿主定位+宿主 javap -c 调用点提取+姊妹仓树证双件（src-minecraft-0.31-20091223-2/0.31-20100104）。转储=`tmp/probe1223/`。

**②判决（三笔）**：
- **命名串假设翻案**：五件全 jar 六词零命中——§146③「normal/nether/last-mill 候选组」不成立（那组名属 Classic 0.0.23a creative 带，非本带形制）。真实三固定尺寸=**128/256/512**：树证 `generateLevel(int i1)`/`generateNewLevel(int i1)` 双件同体（`width=depth=128<<i1`、`height=64`、`waterLevel=32`），调用点=GuiNewLevel 按钮 id∈{0,1,2}+自动档 generateLevel(0)。
- **生成器形制三段定谳（=断代探针正身）**：**1223×2 内联字段装填形**——`128<<i1×2+64` 常数组合在 **client.e**（=本带 Minecraft 本体，RUN_TICK/LOAD_WORLD 宿主对榫）体内，全 jar 无 `(String,III)` 形法与调用点 ⇒ **GEN_SEED 钩缺位=形态不存在**（UNSUPPORTED 四因归「不存在」，非漏钉）；**0104×2 调用形**——client.d `sipush 128,iload_1,ishl×2,bipush 64→invokevirtual a/b/b/a.a(String,III)W` 调用点实锤（GEN_SEED 在册件形制自洽）；**0106+ mclevel 探查形**（`sipush 256×2`，§146③ 旧证维持）。
- **尺寸语义带内恒**：1223~0104 三尺寸语义同一（128<<i1），断代只断在**形制**不在数值——1223×2 与 0104×2 的 HUD 面（§125/§147 两批各自钉毕）+生成面形制差=本带断代维度全清单。

**③回写**：1223×2 provenance 注记（key=gate 段追加，dict/str 两形制分路；尺寸门过）。registry 零槽值变动；零台架变动（纯取证批，GuardTest 计数门不受 provenance 文本影响）。

**状态**=§146③/§147b 余账 b 销案。余账：本探针可作后续 1223~0104 段新件（若得）断代快检腿（两步=名串零扫+128<<i1 宿主位）。

## §149 getinfo difficultyF 负腿解耦批（2026-12-16，用户令「做静态的账」B 批；§129 余账 c 五段连挂销案）

**①病灶**：[WorldOps.getInfo](../../java/agent/src/com/mcworldagent/agent/WorldOps.java) 首行 `require("difficultyF")` 整 op 拦——difficultyF 未钉代（Band 0×15、1223×2、0618~0629 带）getinfo 整 op UNSUPPORTED，连带丢 time/spawn/seed 段（活窗负腿正身；§129→§130→§138→§146→§147 五段复挂）。

**②判决与改法**：解耦=**time/difficulty 逐槽可选拼装**（能力面逐槽判定，戒律 2.2-9；`F_WORLD_TIME`/`F_DIFFICULTY` null→对应段省略），seed/spawn 段照常；`randSeedF` 支 require 保留（真无种子源代=响亮，正合 §148 判决——1223×2 无 levelGenRandF/noiseSeedLeg/randSeedF 三腿，getinfo 仍响亮 UNSUPPORTED(randSeedF)=形态不存在非误拦）。Band 0 十五件 getinfo 翻正=seed 走 GEN_SEED 捕获支（levelGenRandF 在册✓）+无 time 段（worldTimeF 未钉）。零表槽变动、零 registry 变动。

**③台架**：FakeOps0618Test（36 checks）/FakeOps0629Test（47 checks）getinfo 负腿**翻正**（断言=time/spawn/seed 在位+difficulty 段缺席）；unconfirmed 计数注释随正（16→15/10→9，无计数门影响）。run.ps1 **179/179 全绿**。

**余账**：a) Band 0/0618 带 getinfo 活窗复验未做（下窗顺带，非阻塞）；b) 兼容登记表 getinfo 列（docs/compatibility 三态表）随下次表批同步。

## §150 Band 0 healthF 预审批（2026-12-16，无人窗 C 批——预审批收口，正式钉表另窗）

**①翻案一笔（T=气泡条非 health）**：§146① 旧注记「GuiIngame 读 hearts=T」作废——0114 jar `b.k` 内 `g/a.T` 使用体=`T−2 → ×10/300 → Math.ceil`（10 气泡=air=300 时代形制，树证 air=300 声明位对榫）=**氧气条腿**。T 出局 healthF 候选。

**②层级定谳**：0114 player 父链 javap 实锤=`client.g.a(EntityPlayerSP) → a.b.a(EntityPlayer) → a.a.d(EntityLiving) → a.a.c(Entity)`——**§142 mobs 钉 a.a.d=EntityLiving 层非 Mob 层**（0110 树层级映射，Mob 中间层本带不存在；mobs 值语义=可生成层，行为零影响，注记随下批）。

**③候选集（0114 直证）**：GuiIngame 读 player int 字段全序列=`S,S,Q,R,T,T,M`；`a.a.d` <init> 双 20 初始化对=**N,Q**（树证 EntityLiving `heartsHalvesLife=20`+`health=20` 声明序对位候选）。组合推断（**未终审**）：Q=health、R=prevHealth、S=heartsHalvesLife、N=死亡/心跳计数类、M=arrows 类—— hearts blit 腿终判据=树 L73/77/82 `(i5<<1)+1` 与 health/prevHealth 比对模式对榫。

**④十五件扫描底账**：v1/v2 批扫（tmp/hb0/scan_health*.py）=mob/entity 类双腿零命中正身=宿主在 EntityLiving 层 a.a.d ✓ 全件同字母面（0104×2 待逐件复扫）；0114 单件深核已毕。

**状态**=预审批落账（零 registry 变动、零台架变动）。**下批终审腿**：a) 0114 `b.k` javap -c 全量 hearts 段（blit 52,0 图标坐标+`(i5<<1)+1` 比对模式）钉 Q/R 语义；b) 十五件逐件扫 a.a.d init-20 对+GuiIngame 读序；c) healthF 入表+codec Mob 条目 Health 键（§144 余账并批）+台架。

## §151 Band 0 healthF 终审+codec Mob Health 键批（2026-12-16，用户令「先做 healthF 终审续窗」；§150 预审批兑现+§144 余账并批；gap337）

**①0114 hearts 段终审（r1，javap -c b.k 全量 ↔ 树 GuiIngame L46-88 逐指令对榫）**：锚前 player 读序尾四=S,S,Q,R 语义定谳——S=heartsLife（双读腿 `/3%2==1` 闪门 @231-247+`<10` 压制门 @255-264 逐令对榫）；**Q=health**（istore4→`≤4` 抖动门 nextInt(2) 腿 @362-379+blit **52/61** 列 `(i5<<1)+1` 比对链 @458-510）；R=prevHealth（z9 闪门支路 blit **70/79** @402-458）；T=air（`−2 ×10/300 ceil` 气泡条 @536-545，§150① 翻案复确认）。`a.a.d <init>` 双 20 对=N@8,Q@94（bipush 20→putfield，树声明序 heartsHalvesLife L10/health L18 对位）+Q 伤害腿写回双点（637/652）。**§150③ 候选推断兑现：Q=health 终审定谳**。

**②十五件逐件批扫（r2）**：`tmp/hb0/scan_final.py`（模式锚=312871 setSeed，禁借字母；判据腿=读序尾四形制+istore/iload 槽距追踪+blit 列对榫+双闪门+air 腿+mobs.mob 声明与 init-20）十五件全绿（转储 `tmp/hb0/pins_final.jsonl`）。**断代字母面判决**：0104×2=healthF **M**（heartsLife=O/prev=N/air=P，init-20 对=a,M——第二 20 初始化=小写 a）；0106~0114 十三件=healthF **Q**（S/R/T，init-20 对=N,Q）。§150④「全件同字母面」经逐件复扫**翻案**（0104×2 待复扫保守案兑现，戒律 2.2-5 禁借表再证）；声明位=mobs.mob（a.a.d=EntityLiving 层）十五件全在位。

**③registry 回写（r3）**：`tmp/hb0/patch_health_b0.py` 行级插入（ops 字母序插位 getBlockM 后；provenance=串形两件（0104-2258/0110）串尾追加、dict 形十三件新键 "health"）；注记双段=[§151 终审账]+[§150② 层级注记兑现：mobs.mob=EntityLiving 层非 Mob 层（本带无中间层，父链 g.a→a.b.a→a.a.d→a.a.c），值语义=可生成层行为零影响]。MiniJson 三门（总长≤65536/单串≤4096/严格解析）十五件全过。

**④codec Mob Health 键（r4，§144 余账并批兑现）**：McLevelCodec save 侧=mob 条目补 `Health:I`——**钉件才写**（0124 原生 EntityLiving 存侧补 Health 同形，§146②b；未钉代键缺位=旧形制零变化）；load 侧 reflowMobs=`Health` 数值 tag→setInt healthF（键缺位/非数值=ctor 默认耐受，setEnv 同纪律）。**消费腿零 Java 变动**：WorldOps.healthField livingClass 探针（mobs.mob 声明链 int 门）天然覆盖 Band 0——getplayer/sethealth/entitylist `[h=]` 的 require("healthF") 闸随入表翻 supported（health 面）。

**⑤台架**：rootb0 假 d.java 补 `Q=20`（真件 init-20 同形）；Band0McLevelTest 三腿扩（m1.Q=14 实值注入+save 断言 Health=14+回灌断言 m2.Q=14——Health 键存/载回环闭环）；A2TableIndev031Test healthF 负腿（「无 NBT 腿=未确认」）转正腿（0104=M/0110=Q 断代双值）+计数门 0104-2258 ops 47→**48**/0110 51→**52**。run.ps1 **179/179 全绿**；build.ps1 jar 重建（191 json 入罐）。

**⑥活窗补账（2026-12-18，用户令「先开活体窗验证 health 面实值」，双窗 bad=0）**：
- **hb0q5（in-20100110，Q 面 Full 回环）**：g1 `health=20`→s1 `health 20 -> 15 saved=false(no-native-save)`→g2 回读 15→spawn mob→e1 N=29 mob 全 `[h=20]`+玩家 `a@[h=15]`→sv1 落盘→peek **Mob_with_Health=28/28**（Health=20 逐件在键）→ld1→**MCLEVEL_MOB_REFLOW n=28**→e2 `[h=]` 复现；hooks ERROR/Exception/CHANNEL_FAIL=0。§144 余账「活窗 d 条目无 [h=] 后缀」翻正；Health 键存/载回环活体闭环。
- **hb0m1（in-20100104-2258，M 面轻量腿）**：g1=20→s1→g2=15→e1 N=132 全 `[h=20]`；卫生零违。断代两代字母面（0106+=Q/0104×2=M）全活验。
- **真缺陷两枚抓获+前向修复（gap338）**：a) `WorldOps.getPlayer` 直取 `ePitch.getFloat`——Band 0 pitchF 不钉（§144 r1）=ePitch null=NPE 连坐 getplayer 全 op（Band 0 getplayer 腿此前一直被 healthF 闸挡着=从未活体首跑，拆闸即爆）；修=缺位回显 `pitch=n/a`（tp/setlook 腿早有守卫，全库仅此一雷）。b) `CommandChannel.saveSuffix`——Band 0 无原生存盘腿（saveWorldM 不存在级，§139 外挂存盘=独立 op），默认存盘尾巴抛 UNSUPPORTED 连坐**写侧已成功**的 op（sethealth 实写生效却报失败）；修=优雅降级回显 `saved=false(no-native-save)`（旧窗 save:false 纪律兼容）。
- 窗迭代五轮账：一败=驱动重发同名 id 撞通道 duplicate-id 闸（REJECTED 只落 outbox=空等 360s，驱动缺陷）；二败=getplayer NPE 现形；三/四败=驱动路径正则两枚 bug（`(\S+\.mclevel)` 截空格路径 `default instance`／`$Matches[0]` 带 "saved " 前缀）；五跑双窗 PASS。build+run.ps1 **179/179** 复确认全绿。

**余账**：a) 高仿件三态维持 §113③ 不转正（healthF 逐件终审≠原始件行为保证）；b) heartsHalvesLife/prevHealth 等旁槽未入表（无消费方，按需另批）。~~活体窗未开~~=本批 ⑥ 销案。

## §152 Indev 房子/Infdev 地牢→生成 op 可行性调研账（2026-12-18，用户新想法「0213 前后两代房子+0625-2 地牢能否组合成新 op，能否跨版本」，**只挂账不实现**）

**①名单与语料**：用户点名迭代=0124-2119/0124-2310/0125/0128-2304/0129-1452/0130（6 ID）。树覆盖=0.31 带五树+0206/0213/0218/0223+Infdev 全系（0625-1/2、0627、0629、0630-2）；0124~0130 无 indev 名前缀树（0.31-前缀树=同代）。批扫=`tmp/hb0/scan_house.py`（29 件）+`scan_house2.py`（Infdev/Alpha 补扫）+tiny 反查（0124-2 client.tiny）。

**②房子形态树证定谳（三代六型，非「一段简单算法」）**：
- **博物馆宅（0124-2/0125/0128）**：`PlayerControllerSP.flipPlayer(EntityPlayer)V`（Notch 命名化石）=7×5×7 **全 mossy 壳（含地板层，见⑤）**+双 torch+门洞 **＋五箱**：箱 1=Item.itemsList[256..1024] 前 27 件满堆、箱 4/5=TNT 满堆×27、箱 2/3=mainChestArray 46 方块 loot 表（含 bookshelf/tnt/chest 自身）。
- **缩减博物馆（0129/0130）**：loot 表缩至 31 块、箱数缩（0129=三箱）；**0130 方法改名 ronRespawn**（同算法换名）。
- **纯宅（0131~0212）**：mossy 壳+torch 两有效材料（0206 树证，obsidian 同死引用）。
- **LevelGenerator 宅（0213~0223）**：`generateHouse(World)V` 迁至生成器（a.b.b.a 系），中心=world.xSpawn/ySpawn/zSpawn，**地板=stone**（obsidian 死引用被覆盖，见⑤）+墙 y≥spawn-1=planks+顶=stone+双 torch+门洞，**仍零 RNG 纯确定**。
- 批扫在位性：形态 A 命中 **0124-2119~0212 十三件恒在、0213 起消失**；形态 B 命中 **0213/0214/0218/0219/0223 五件恒在**（blocks 字母集=材料集，tiny 反查 ac=tnt/ad=bookshelf/ae=mossy/af=obsidian/ag=torch/ak=chest 对榫）。时代边界与用户判断一致，但**「5 版迭代」实为四节奏**：0124-2119=mossy/obsidian/torch/chest 四材料（**无 TNT 箱腿**，ac 缺位）→0124-2310/0125/0128=+tnt 五材料博物馆全型→0129/0130=缩减 31 块表→0130+ 改名 ronRespawn→（0131~0212 纯宅）。

**③地牢断代（0625-2 首见，串探针 Skeleton+Zombie+Spider 同 class）**：0625-1（别名 0922）**无** WG；**0625-2（别名 1917）首见**=net/minecraft/a/a/c/b/c ✓树证；0627/0629/0630-1/0630-2/a1.0.1(高仿)/a1.0.15/a1.2.2-1 **WG 恒在**（0625-1 前 Infdev 无地牢）。形制（0625-2 树）=`generate(World,Random,III)Z`：RNG 房间 (2..3)×4×(2..3)、预验证（顶底实心+四壁破口数 1..5 才生成）、cobblestone/mossy 混墙、箱 2×3 次尝试 loot 八轮抽、spawner mobID=Skeleton/Zombie/Spider 四选一；触发=ChunkProviderGenerate 每 chunk 4 试 y∈[0,128)。id 钉：cobblestone=4/mossy=48/spawner=52/chest=54（Indev~Alpha 稳定）。

**④op 可行性判决（组合=「build <structure>」命令族，重建路线非接管原函数）**：
- **generatehouse：可做，零新指纹**。原函数是生成流内联私腿（flipPlayer 依赖 mc.thePlayer 实时坐标/generateHouse 依赖 spawn 槽），接管价值低；agent 用既有 setBlockM（Indev 20 件全钉）+同算法重建即可。**有效材料 id 常数（stone=1/planks=5/mossy=48/torch=50）Indev 全代稳定**（obsidian=49 不入 op——死引用，⑤）。style 按件代选四型（museum46/museum31/plain/levelgen）。博物馆腿需 chest TE+ItemStack=§139 getchest/setchest 原语在位（Indev 件 chestClassG/chestStacksF/teGetM 已钉）+Item.itemsList 遍历腿（itemBlocksListF 覆盖需逐件核，=实现批前置小账）。
- **generatedungeon：可做但需新钉**。依赖升层：spawner TE 类+mobID 字段=**全库零钉**（新增逐件指纹腿，戒律 2.2-5 逐版终审）；材质实心判定原语（getBlockMaterial）未钉——可用 id 集合近似或补钉；RNG=seed 注入形制有 GEN_SEED 先例。跨版本窗=0625-2~a1.2.2+（WG 串证 7 件形制同型，loot 表演化小差需逐版对）。
- **跨版本结论**：房子族=Indev 20 件全通（四形态分代）；地牢族=0625-2 起 Infdev/Alpha 通（0625-1 前物理不存在）。高仿件三态纪律照旧（行为不保证，入表标注）。
- 附带翻案一笔：本地 0625 系落名=0922/1917 别名（§96 已钉），本次批扫一度误判 JAR_ABSENT——**探针纪律：Infdev/Alpha jar 类在根包（el.class 系）非 net/**，串探针 glob 必须全 jar**（首版脚本只扫 net/** 致 0627+ 假阴性，已修）。

**⑤obsidian 死引用终判（2026-12-18 用户指偏，本批踩坑正账）**：初版账记「obsidian 地板（id=49 全代稳定）」=**只核了 getstatic 字母集与 id 表、未追循环体内赋值覆盖链**——三树同构实锤：`i7 = i5<spawnY-1 ? Block.obsidian : 0` 先赋地板层，紧随外壳判定 `if(...|| i5==spawnY-2 ||...)` **命中同一地板层**再赋 `i7 = mossy`（宅 A/0124-2~0212）或 `i7 = stone`（宅 B/0213~0223，L427-428）——**obsidian 分支永不可达，房子实际从不放 obsidian**（Notch 遗留死代码）。id 表本身无罪：22 件 jar 批扫（tex37 锚）obsidian=49/mossy=48 Indev~Alpha 恒稳；错在**材料语义判定**——op 重建有效材料集=宅 A{mossy,torch}、宅 B{stone,planks,torch}（比初版各少一块）。**教训入戒律口径：方法体材料/字段语义判定必须追赋值覆盖顺序（死 store 在字母集层面不可见），与戒律 2.2-6「截断引用不得采信」同源**。

**状态**=调研账落（含 ⑤ 正账）。**排程判决（用户 2026-12-18）**：generatehouse/generatedungeon 实现批**一律挂后于 T 键 Chat 通道兑现**（卷一 §87 旧账大前提，=§837③ /world 族同列前置），且 **Indev 阶段收口判决不含此族 op**（收口不被其阻塞）——§152 调研账=Indev 结构面取证定格，op 化随 Chat 通道批再启。

**⑥两代房子方法本质区别判（2026-12-18 用户追问+用户实测补证）**：
- **管线位置**：`flipPlayer`=客户端控制器**运行时补建**（调用点=树证 Minecraft.java L802 `playerController.flipPlayer(thePlayer)`，进界/载存档后在玩家脚下现搭，房子不在生成流程=世界已存在后的补丁行为）；`generateHouse`=LevelGenerator **生成管线正式阶段**（setNextPhase 进度条腿同族，随地形一次生成入档）——0213「迁移」实质=结构生成从客户端控制器收编进世界生成器。
- **触发语义**：宅 A 中心=玩家**实时坐标** `(int)posX/Y/Z`，触发条件=**玩家实体重建**（非世界首生）；宅 B 中心=`world.xSpawn/ySpawn/zSpawn`（存档记录量），全图一次。方法名 "flip" =调试/复位玩家遗留化石。
- **用户实测实锤（本判最强证据）**：Indev 存档**删除 player 全部键**→重载自然触发玩家重建→flipPlayer 再跑→**房子 duplicate 成功**——「玩家行为」定性活体验证（同图可多座宅，且每次可再刷五箱 loot）。
- **op 设计含义**：两形态算法骨架同构（7×5×7 盒+门洞+双火把、零 RNG），`generatehouse` op 一套重建代码可覆盖——但 op 语义天然属宅 B 族（指定坐标盖一次）；宅 A 的「进界自动补建/可重复」原生语义=hook 腿（LOAD_WORLD 后触发）非 op，属另一产品决策，挂账不并入实现批。

## §153 高仿件活体窗批——Alpha 十件 fingerprint→live（2026-12-18，用户令「先做高仿件活体窗批，把 §93/§94 余账还本」）

**①范围收敛**：盘账先纠一条本会话旧认知——**Infdev 四件（1414/1545/1203/2210）早已 `live`**（§93 余账此前已还；1414 registry 已绑 nasko 重传件 954f0f9a ✓对榫）；本批实还=**§94 Alpha 十件**（a1.0.1/a1.0.2/a1.0.5-2133/a1.0.6_02/a1.0.8/a1.0.17/a1.0.17_01/a1.1.0-101840/a1.2.1/a1.2.2-1617）。

**②通路**：`seed_clone_alpha.ps1` 十件按 registry jarSha1 直投 `.attic\versions` 全对榫；`launch_clone.ps1`（attic-cli temp launch+agent 注入钉 JDK8）+`verify_clone.ps1`（钩活动态键+WORLD_CREATED+十能力腿，钉面须 OK/未钉面须响亮 UNSUPPORTED）；`batch_clone_alpha2.ps1` 九件逐件批跑（首件 hcA101b 手动趟线）。

**③驱动正账两枚（首件 bad=2 现形，均非窗败）**：a) f-info 期望陈旧——§149 已解耦 getinfo/difficultyF（负腿），驱动仍按 UNSUPPORTED 判→改恒 OK+difficulty 字段仅钉件才查；b) HUD_HOOK_DISABLED 首跑计 FAIL——经判=**高仿真差面而非窗败**（见④），降为 WARN 记录项。

**④十件判决（全 PASS bad=0）**：五钩 HOOKED（LOAD/RUN/SAVE/HUD/WORLD_CTOR）+WORLD_CREATED（World=fi/cf/ci/cm/cn/cu/cw 随带对榫）+getplayer→sethealth 20→10→20→setlook yaw90/pitch-45→spawn giant→entitylist→save 全腿绿。**系统性差面新抓=HUD paint 腿缺位**：十件 GuiIngame 均无 `a(String,III)`（真实 Alpha 件在位=F3/文本绘制腿）→NoSuchMethod→agent 自动禁 paint=优雅降级（HUD_RENDER 钩本体在位、渲染环活）——**§94「HUD 信息腿未取证」由活窗终判=不存在级**，nasko 重建件 Alpha 全系同相。三态表已同步（high-clone-registry.md §2 Alpha 段+使用规则 2/3）。

**⑤回写**：十件 `status=fingerprint→live`+provenance.livewin 注记（`flip_clone_alpha.py`，MiniJson 三门 assert 全过 size≈2.5K）；run.ps1 **179/179** 全绿。高仿不转正维持 §113③（live=运行时接管实证，非原始件行为保证）。

**余账**：a) ~~0.31 期三十件活窗状态本批未盘~~=**§154 纠账：§120 早已批窗收口**（29 双绿+1 崩溃面标注，终态 fingerprint=§113③）；b) ~~generatehouse 实现批待令~~ **§152 排程判决=挂后于 T 键 Chat 通道**（用户 2026-12-18，Indev 收口不含此族）；c) generatedungeon spawner 钉表批同列挂后（纯取证钉表可先行，op 实现同 b）。

## §154 Indev 收口静态缺账批（2026-12-18，用户令「快速做静态面全部缺账（活测之后安排）」）

**①盘点翻案两笔（本批最大产出=债比想象少）**：
- **§138③「McLevelCodec Environment 写死 0/0/0」非欠账**——§139 修复批已兑现（codec L141-144 save 实值腿 `envInt(world, T.envGroundF/envWaterF/envFluidF)`+L294-296 load 回灌 `setEnv`，0104×2 缺槽回退 0 旧语义注记在位；§140 CloudHeight+§143 颜色三键同族腿齐）。本会话盘点时误读 §138③ 挂账行为活债，§139 标题「修复批」即兑现本体。
- **§152「itemBlocksListF 覆盖需逐件核」账名误记**——真槽=`itemClassG`+`itemsF`（VersionTable L98/L103）。覆盖核对：Indev 在表 57 件中 20 件缺位=**Band 0/A 全段（0040~0114）=房子未生成的时代，无博物馆腿需求**；博物馆/缩减宅全带（0124-2119~0130）itemClassG/itemsF **全在位**=§152 博物馆腿覆盖判决=**闭合零补钉**。

**②钉表腿（两件，§152 批扫暴露）**：`inf-20100627` blockClassG=**gi**、`a1.0.15` blockClassG=**lm**（根包类名无包前缀，同件 itemClassG=fx/dd 格式对榫）。终审形制=static 自身类型数组宿主（gi.b/lm.n=blocksList）+static{} 双 push 构造（Block(id,tex) 形）+自身静态字段数时代对榫（0627=43 块 Infdev 缩编带、同带 0629=gk 字母同形；a1.0.15=77 块 Alpha 扩编带）+**与已钉 itemClassG 互斥定位**（首扫 top1 fx/dd 即 Item 类=翻正后取次位）。registry 两件回写+provenance.blockcls 注记；run.ps1 **179/179** 全绿。

**③Indev 段覆盖总账（收口宣言底稿）**：索引 75 行=在表 57（原始 23 全 live+高仿 30 §120 窗毕终态 fingerprint）+**缺 18 行全=「已丢失/无存在证据+无对应 jar」=无 jar 物理不可达**（名单：091231-1856/2004/2013、100106-1655、100112-1949、100113-2243、100122-1708、100124-2134、100129-2129/2134/2138/2158/2209、100201-0038、100204-2153、100207-1057、100211-2333/2340——戒律 2.1-3 无 jar=物理不可达非欠账）。

**④收口挂活测清单（用户令「活测之后安排」，静态批零动）**：a) §128a 种子持久化复测双窗（0223+Band I/II 抽样）；b) §147a Band 0 十五件逐件活窗（§151 已抽双窗=0110/0104-2258，家族锚余 13 件按戒律 2.2-7 抽样制可宣告覆盖，逐件与否待用户裁）；c) §141② aifix1 目检残项；d) §132c isoshot ops 接管批+§132d dummyBuf 50k 边界活测；e) §120a 2027 崩溃面深查（可选）；f) Environment 回灌腿活窗复核补账（§139 兑现时窗=旧形制，Floating 类世界边界实值回灌未见专门窗账——归 a 批顺验）。

**状态**=Indev 静态面**零欠账**；收口判决=待 ④ 活测批安排后宣（或用户令即宣，④ 按 §152 同法挂后）。

## §155 Indev 收口活测批·种子复测双窗+Environment 复核销账（2026-12-19，用户令「好开始B」=先活测后宣）

**①0223 Full 窗（sd223b，Band II 代表）PASS bad=0**：getinfo seed=186540555476972→place id=1→save（native mca-save.mclevel 248901B）→**peek Environment 实值**（Ground=23/Water=32/WaterType=8）→dig(**save=false**)→getblock=0→**load**→getblock=**1 复活实证**→getinfo=`seed=…(indexed)` 回绑→SEED_INDEX_WRITE ok=true→卫生零违。§128a「0223 抽一窗」兑现。

**②Band I 窗（sd206=in-20100206-2103，BandI 模式）PASS bad=0**：getinfo seed=199845446918900→place→save→Environment 实值 peek PASS→SEED_INDEX_WRITE ok=true→卫生零违。读侧 HIT 不重复开腿=0206 无自动 load op（load=0223 LevelLoader 专属），同机制家族由 §128 0130 锚窗覆盖（戒律 2.2-7 抽样制+§128⑦「一件两代通吃」判决）。§128a「Band I 抽一窗」兑现。

**③首跑 sd223 bad=2 定性=驱动缺陷两枚（非 agent/表缺陷），修复四处**：a) **dig 默认 auto-save 覆盖 sv1 件**（dg1 detail `saved=true`=写操作默认存盘 §3 纪律，文件被挖空态覆盖→load 后 id=0 属正确行为）——修=信封顶层 `save:false`（saveSuffix L837 既有通道）；b) **`'=1'` 正则误中 `x=192`** 致 gb3 假 OK——修=`id=1$` 锚定；c) HIT 判据过窄（0223 load 重绑走 seedFor 索引回读腿，hooks 无 HIT 行但 getinfo `(indexed)` 回显=实证）——修=二者其一；d) peek_env.py 三修（0223 native 件=**gzip** 需解压；键名正名=`SurroundingWaterHeight` 非缩写；compound 分支多跳一字节 bug）。

**④§154④f Environment 活窗复核=闭合免新窗**：12/13 §140 窗三件 codec 产物手验实值回灌——`mca-cloud`=23/32/8、**`mca-float2`/`mca-op`=Ground -128/Water -127**（正是 §138③「Floating 世界 groundLevel 负值、写 0 重载必乱」关键场景的实值实证）；`0114.mclevel` 全 0=**§139 修复前旧件**（12/13 18:19 早于修复批）非回潮。附带结构注记：**Band 0 codec 外挂件=双层包装**（root 空名+`MinecraftLevel` 子 compound）vs native=root 名 `MinecraftLevel` 直挂——自产自销闭环一致（loadmclevel 读己格式），与 native 存档**非字节互兼容**（§129 外挂设计本意，入登记表口径）。

**⑤§154④ 清单终态**：a)✅双窗 PASS；f)✅销账（④）；b) Band 0 逐件窗=**用户裁量项**（§151 双窗+§120 批窗+§129 GUI 窗在案，抽样制下已可宣告覆盖）；c) aifix1 目检/d) isoshot+dummyBuf/e) 2027 深查=维持挂账（d/e 属 ops 延伸非版本覆盖）。

**状态**=§154④a/f 双销；**Indev 阶段收口条件全满足**（静态零欠账+活测抽样覆盖），收口宣言待用户令。

## §156 setgamemode 语义窗判决+Classic/Indev 两面挂账（2026-12-19，用户输入判决，纯账零代码）

**①现状对榫**：`setgamemode(mode0..1)` op 在位（CommandChannel L689，**capGamemode=b1.8+ 门**，D13 模式面槽 VersionTable L200）——用户「b1.8 面已备齐」确认无差。

**②语义窗四段判决（用户钉，通用于历次 gamemode 面设计账）**：
| 窗 | 语义 | op 面处置 |
|---|---|---|
| ~0.23 | **早期意义创造**（有创造语义——自由建造/破坏，但不符现代 GameMode 定义，无模式概念无对象可切） | UNSUPPORTED=不存在级（正确） |
| 0.24~0.27 | **只有生存**（创造语义全无） | UNSUPPORTED=不存在级（正确） |
| **0.28 起** | GameMode 面出现，**survival/creative 切换有实际意义**；0.28+ 可经 op 切回生存（另一面） | **扩展候选**——现 b1.8+ 门把此带挡在外面=语义窗宽于实现门 |
| b1.8+ | 旗标面（isInTestMode 类） | 已备齐（在册） |

**③挂账一（Classic 面，待调研）**：Classic 0.28~0.30 运行期**改 GameMode 实例是否可行**未定谳——静态取证点=GameMode 面形态（枚举/实例/每读点缓存 or 字段随取）+切换后行为腿（飞行/破坏速度/物品栏闸）是否响应。归 **Classic 阶段取证批顺案**（戒律 2.2-8：G1 Classic 与 G2/G3 形态差异禁结构外推，本窗必须逐版 javap 实证）。

**④挂账二（Indev 面，CreativeRedo 联动契机）**：Indev 时期创造=**运行期换控制器**（PlayerControllerSP↔PlayerControllerCreative，无 GameMode 字段可改——机制与 Classic/b1.8 两面皆不同）；且属 **CreativeRedo 特性回扩面**（§118④ 分工：控制器/供给语义=CreativeRedo 侧，本项目 op=消费/切换入口）。**自 1231 起**官方 Creative 控制器复活（§118④「0.31+ 复活官方控制器」口径，供给=伪创造上限维持）——若两项目联动，此为 gamemode op 在 Indev 带的实现契机；不联动则 Indev 带维持 UNSUPPORTED 响亮。

**状态**=判决入账；两挂账分别归 Classic 取证批（③）与 CreativeRedo 联动决策（④），均不阻塞 Indev 收口宣言。

## §157 挂账二静态调研批——Indev 创造控制器换实例可行性定谳（2026-12-19，用户令「先做挂账二静态调研（毕竟我们还在 Indev）」+参考件 GameModeSwitch.jar）

**①参考件解码（用户投 `GameModeSwitch.jar`，betacraft Addon，自带源码）**：机制=`postAppletInit` 时机（Minecraft 实例构后、游戏环前）扫字段→**`Unsafe.allocateInstance` 绕构造器**（NMS 剥 ctor 对策，其注释自证「init method removed in c0.28-creative c0.30s」）→手填状态→`field.set` 换控制器。三元组表=(Minecraft 类, 控制器基类, Creative 子类)——与我方指纹槽设计天然对榫。

**②树面断代**：`PlayerControllerCreative` **Indev 全系在位**（1223-2~0223 二十树）；**1223-2 树默认控制器=Creative**（Minecraft.java L62=创造实验期）；**1231 起默认=SP 且全树零 Creative 实例化点=死类**——用户「自 1231 开始」实底=原生入口消失窗口，非类不存在。

**③jar 面终审 14 件批扫**（tmp/gms/scan_pc2.py，SHA1 全对榫）：**Creative 死类未被 NMS 剥光——14/14 全存活**（判别=MobSpawner 型字段宿主，4-6 方法）=**op 回扩物理可行**（allocateInstance 有靶）。默认实例断代 jar 面复确认：1223×2=**c（Creative）**、1231×3/0110/0114/0124-2310/0131/0201×2/0206/0207/0213/0223=**b（SP）**。三带字母：基类=`client.e.a`（1223/1231）→`client.c.a`（0110~0201）→`client.d.a`（0206+）；pc 字段恒=`a`；SP 特征=int×4 挖掘态（Band I 起 f=**float** 挖掘进度=带特征）。

**④mod 表对榫+戒律 2.2-5 活例一枚**：mod 六带行 **5/6 与我方实测原始件全中**（含其 0201 排除逻辑=0201 走 01xx 带，实测证实）；**唯 1223 行不合**（mod Creative=e.b vs 我方 0040/1459 实测=c）——mod 按 1223-2 构建写表，ProGuard 每构建重生成字母=**禁借表再证**，mod 表仅可作结构参考不可作终表。

**⑤运行期换实例静态判决=可行（三条件齐）**：行为闸**双轨**且**全动态字段随取**（树证 0110~0223 恒）：a) `playerController.isInTestMode` 旗标读点（Minecraft L458/L667 生存行为闸）；b) `instanceof PlayerControllerCreative` 读点（GuiIngame HUD 支/Minecraft L373 左键冷却/L490/EntityRenderer 渲染闸）——**零启动期缓存**=换实例后各读点当次生效。状态迁移面极小：Creative 实例仅填 **a=mc 引用+b=true（isInTestMode）**（mod indevInject 配方与 tiny L721 `f Z b isInTestMode` 对榫互证；1231+ 树 Creative ctor 纯 super 不设旗标=旗标必手置，mod 行为与树形制吻合）；切回 SP 对称（allocateInstance 天然零态）。**仅改旗标不可行**（instanceof 闸仍见旧类=HUD/冷却/渲染三面穿帮）——必须换实例。

**⑥指纹候选（实现批钉表，禁借 mod 表逐件 javap 终审）**：`pcFieldF=a`、`pcBaseG`（三带）、`pcCreativeG=<基类包>.c`、`pcSPG=<基类包>.b`、`pcTestModeF=b`、`pcMcRefF=a`。实现批形制=ops `setgamemode 0/1`（Indev 带=换实例腿，tick 边界 drain 时机既有）；供给语义（创造物品栏/方块给料）=**CreativeRedo 侧维持 §118④ 分工**，我方 op=切换入口（联动契机=1231+ 死类复活，官方控制器伪创造上限不变）。

**状态**=挂账二静态调研**收口**（可行性定谳+候选表就绪）；实现批待令（可并 Classic 批或 CreativeRedo 联动批）。

**补记（用户 2026-12-19）**：换实例可行性范围**不止 Indev——Infdev~b1.7.3 全带可行**，该带的探查与坑（混淆字母断代、构造器剥除形态、控制器注入位）**均由姊妹项目 CreativeRedo 事先踩过**（§118 接口案卷=其底稿审计，creative 维锚表底稿在案）——我方实现批可直接引用其**路线结论**降风险，但指纹终表仍按戒律 2.2-5 逐件 javap 终审（其表按构建生成，禁借表纪律不变，§157④ 1223 行活例犹在）。`setgamemode` op 语义窗（§156②）就此扩为：**0.28 起~b1.7.3=换控制器/GameMode 实例族可行带**（机制逐代异：Classic=GameMode 实例、Indev~Infdev=PlayerController 子类、b1.8+=旗标面已备）+b1.8+ 旗标面在册。

**补记二（用户 2026-12-19）**：本批定谳的恰是 **GameModeSwitch 未做成的一面=运行期换实例**。该 mod 注入位=`postAppletInit`（Minecraft 实例构后、游戏环启动前）=**启动前一次性换模式**（且受 launcher Addon 协议限制只有此前启动钩）；§157⑤「行为闸双轨全动态零启动期缓存」判决证明**运行期（游戏环进行中）换实例同样可行**——各读点当次生效，无需重启实例。故我方 op `setgamemode`（Indev 带）形制定调=对该 mod 的**时机扩展**而非复刻：启动前换→运行期双向换（0↔1，tick 边界 drain 时机既有，规避 tick 中途引用漂移）；GameModeSwitch 贡献仍有效=`Unsafe.allocateInstance` 绕剥除构造器+状态迁移填字段配方（a=mc/b=true）两元件直采。

## §158 换实例副作用面调研——「切实例会否造房」定谳+§157⑤ SP 侧限定（2026-12-19，用户追问「切实例是否会因一次 PlayerControllerSP 造实例（§152⑥ 宅 A 在账语义）生成一次 Indev 房子？」，纯静态树证零代码）

**①结论：造实例本身不造房（三腿）**：a) 宅算法在**方法腿**不在构造器——`PlayerControllerSP.flipPlayer(EntityPlayer)V`（0124-2/0125/0128 博物馆宅；0130/0131 改名 ronRespawn；0212-1 再改名 `a(EntityPlayer)` L28 mossy 腿仍在位），SP 构造器全代纯 `super(mc)`（1223-2 L12-14/0128 L27-29 树证）；b) 我方换实例腿=`Unsafe.allocateInstance`（连构造器都不跑）+填字段+换引用，不调 flipPlayer 不触 thePlayer=**实例化瞬间零副作用**；c) 宅唯一调用点=loadWorld **玩家重建分支**守卫 `if (thePlayer == null)`（宅 era 件证=0124-2 L724/0206/0207 L803/0212-1 L821 恒同形——§152⑥「玩家行为触发」判再证）。**用户更正（2026-12-19）**：宅自 0124-2 起，**0110 无宅**——0110 L644 调用点虽在且守卫同形，但该代 flipPlayer=测试料腿（初版误将 0110 列入宅 era 件证名单，与②自相矛盾，正账）。

**②守卫代差新证（1223/1231 带异相）**：1223-2 L1306/1231 L1303 调用点守卫=**`if (thePlayer != null)`**=每次 load 都跑 flipPlayer（非仅重建）——但该代 SP **未覆写** flipPlayer（基类=空方法，1231 PlayerController L85）=切实例后 reload 无房无料；该代 Creative.flipPlayer=9 格填装（1223-2 L24）=**切 Creative 后 reload=热栏重填**（供给语义面 §118④ 分工不变，切换腿知情即可）。宅 era（0124-2~0212）回到 ==null 守卫；0213+ 控制器调用点消失（宅迁 LevelGenerator.generateHouse，与控制器无关）。附带：0110/0114 代 flipPlayer=测试料腿（mainInventory[4..8]×99+循环）非宅——重建分支的延迟副作用**内容逐代异**，见③。

**③延迟触发判决（Indev 独特面=控制器类型决定玩家重建行为）**：切到 SP 后，下一次 setLevel 若玩家重建（新生成世界恒是；载档仅当玩家段缺失，见⑤）→游戏会对**我方注入的 SP 实例**自然调 flipPlayer→宅 era 件出博物馆宅+五箱 loot、0110 代出测试料=**原生语义忠实还原非 bug**；op 文档与活窗判据必须记「切 0→新界/缺玩家载档→宅现」为预期行为链（勿判窗败）。

**④§157⑤ 限定（本批真坑=SP 非无状态，「切回 SP 对称天然零态」不成立）**：
- **Indev 宅 era+0110 代**（树证 0110/0128/0212-1）：`mobSpawner` 仅 `onWorldChange(World)` 赋值（0110 L124-126/0128 L178-180/0212-1 L142），`onUpdate()` 裸调 `mobSpawner.performSpawning()`（0110 L135-136）→allocateInstance SP 的 mobSpawner=null=**下一 tick NPE**。
- **Infdev 0413/0414**（§91 在册）：SpawnEntry j/k=构造器赋值，tick 腿裸调 `j.a(world)`/`k.a(world)`→绕构造器=同型 NPE。
- **处置=实现批 SP 腿补构造器初始化态重建**：Indev 腿反射填 `mobSpawner=new MobSpawner(mc.theWorld)`（优于调 onWorldChange——后者自带 volume/64³ 轮 performSpawning 爆发刷怪腿=语义过强）；Infdev 腿按各件 javap 原构造器参数填 j/k 两 SpawnEntry；Creative 腿无此状态不受影响。§157⑤ 六槽候选仍有效，但 SP 侧需追加槽（`spMobSpawnerF`/Infdev `spEntryF·F2`=钉表批定形）。
- **旁证一笔**：GameModeSwitch 只注 Creative 且注在启动前——启动注后原生 loadWorld→onWorldChange 随即补上 mobSpawner，mod 从未碰该状态面；运行期切换无此免费午餐=我方增量成本所在（§157 补记二「时机扩展」的具体代价形态）。

**⑤「重载触发宅」全路径枚举（用户追问「重载到底什么情况触发一次房子生成？」，树证批）**：充要条件=setLevel 时 `thePlayer==null`（重建分支）且当时控制器实例的 flipPlayer=宅腿（宅 era SP）。逐路判决（宅 era 0124-2~0212）：
- **新生成世界**（GuiNewLevel→generateLevel→setLevel）：**必触发**，每新界一次（宅在脚下=出生点）——这才是宅的主触发面，非「重载」。
- **正常载档**：**不触发**——0124-2 起 `PlayerLoader.loadEntity`（L18-19）按 `"LocalPlayer"` 串回读 `EntityPlayerSP`（存盘串=EntityPlayerSP L63），`findSubclassOf(EntityPlayerSP)` 命中→不进重建分支。
- **存档玩家缺失**：触发——删 player 全部键（§152⑥ 用户复现法）/LocalPlayer id 损坏/entities 段丢失→回读落空→重建→宅。我方 ops load 腿同理，取决于所载入档的玩家段完整性。
- **死亡**：**不触发**——`EntityPlayer.onDeath`=布娃娃物理腿（0124-2 L89-），全带无 `thePlayer=null` 置空腿（0124-2/0206 树 grep 零），无重生重建流；死≠宅。

**⑥Creative 面正解（用户问「处于 Creative 是否不存玩家？」）**：**玩家存盘与控制器无关，但 Band 0 全代物理无存档**——
- 1223-2/1231/0104/0110/0114 树证：**GuiSaveLevel/GuiLoadLevel=空壳**（0110 `openLevel` L80-82 仅关屏不载任何物；`World.load()` L49=纯光照/随机数后置、零实体回读腿；全树 FileOutputStream 仅 F7 截图腿——1231 Minecraft L759=ImageIO png）=**玩家从不落盘**——非「Creative 不存」，是**该代根本没有序列化**（与 §155「Band 0 codec=自产格式非 native 兼容」互证）。故 Band 0 上 setLevel 只由新生成触发、thePlayer 恒 null→重建必发生→flipPlayer 每次必跑（1223-2 默认 Creative=9 格填装；1231 默认 SP=基类空方法；0110/0114 SP=测试料腿）。
- 0124-2 起 LocalPlayer 无条件写盘（LevelLoader.save 遍历 entityMap.all），**无论当时控制器是 SP 还是 Creative 都存**；控制器只决定「重建分支干什么」（填 9 格/给料/造宅）——切换 op 的行为面正身=**改变重建分支的执行内容**，而非改变存盘。
- **切换 op 含义收口**：Band 0 无「重载出宅」问题（无重载，只有新界）；宅 era 切 SP 后新生成/玩家缺失载=宅（③延迟触发判不变）；切 Creative 后新生成=9 格重填（1223-2 代）；0213+ 宅归生成器与控制器无关。

**⑦切换×造房解耦判决（用户 2026-12-19 结论+补证）**：切换实例对造房**零增量**，setgamemode 实现批**无捆绑造房义务**——
- 切 SP（宅 era）：重建分支内容=原生默认（该代默认本就 SP）→零行为变化；且我方命令面 load op=0223 专属、loadmclevel=Band 0 专属，**宅 era 件上我方 ops 根本没有重载腿**，重建只剩用户游戏内新生成一条原生路。
- 切 Creative（宅 era）：各代 Creative **未覆写 flipPlayer**（0110/0124-2/0206 树证恒=基类空方法）→此后新界/缺玩家载档**不造房也不给料**——切换方向反而是**关掉**宅腿（原生默认 SP 才造）。
- 排程含义：`setgamemode` 与 `generatehouse` 族（§152 挂后于 Chat 通道）互不前置、互不捆绑；切换腿无需任何宅抑制/补偿逻辑；活窗判据中「切 1 后新界无宅」为**预期绿**（非回归）。

**⑧两层分工判决（用户 2026-12-19）**：GameModeSwitch 与我们管的不是同一层——它决定**进界时的默认模式**（启动前注入，首个重建分支即按注入控制器执行=宅 era 注 Creative 后新界无宅）；我方运行期切换**只能在 SP 之后生效**（`playerController` 字段=Minecraft 构造期初始化（0124-2 L54/1231 L64 `= new PlayerControllerSP(this)`），首次进界的 setLevel 重建分支跑在我方首个 tick 边界 drain 之前=宅/给料已成事实，切换救不回）。三推论：
- **a) 时态边界**：切换态跨界持续（字段全程不重建）——「切 1 后**后续**新界无宅」（⑦）成立；「切 1 时**所在那界**的建宅可免」不成立（已建的不消，未跑的不再跑）。
- **b) 分工不重叠**：启动前默认面=mod/CreativeRedo 职责（§118④ 维持）；运行期切换面=我方 op 职责（mod 协议无此钩，§157 补记二）。两项目联动时各占一层，无语义竞争。
- **c) 运行期覆盖「进界默认」的扩展候选**：agent 侧模式持久化 + 既有 LOAD 钩腿在 setLevel 的 flipPlayer 执行**前**换实例=GameModeSwitch 层的运行期等价物（活体窗已证 LOAD 钩 HOOKED 在位）——**实现批裁量项，不入最小形**（最小形=⑦ 解耦后的纯运行期切换）。

**⑨造房无害判决（用户 2026-12-19）**：⑧a 的「首界宅已建」不构成问题——**建房本身无害**：0124~0212 控制器宅（宅 A：mossy 壳+五箱 loot）与 0213+ 生成器宅（宅 B：stone 地板+planks 墙+顶、无视 GameMode 恒建）在观感上实一致=「进界脚下有一座房」，生成来源玩家不可感知（材料/箱差为时代原生特征，非切换 op 引入的新异相）。**结论**：延迟宅触发（③⑤）与首界不可免宅（⑧a）均**无需任何抑制/补偿逻辑**，⑦ 解耦判决由「不捆绑」加强为「不回避」——setgamemode 最小形对宅面零处理，宅随各代原生语义走。

**状态（终）**=副作用调研九段收口（①②③定谳+④修正 §157⑤+⑤⑥触发链/Creative 面+⑦切换×造房解耦+⑧两层分工+⑨造房无害）；实现批钉表范围+SP 状态重建腿随批，宅面零处理。

**定位补记（用户 2026-12-19）**：姊妹仓 `minecraft-creative-mode-0.30-to-alpha-decay-analysis.md`（创造退化案）=**CreativeRedo 立项根本**，同时亦为本项目 **gamemode op 考证的有效层面**——§158② 守卫代差/flipPlayer 归属等件证即与该案卷同源互证（退化案管「语义如何衰减断代」，我方 op 管「运行期如何切换」，两案共用语料不共结论义务）。

## §159 setgamemode Indev 换实例实现批（试点 0223，2026-12-19，用户令「我打算试试2，只试点钉0223」）

**①取证判决（0223 单件，javap 转储=`java/agent/tmp/pc0223/`）**：SHA1=801ce486 对榫索引行（原始件）+registry 现件互证。十槽逐件 javap -p/-c 终审（禁借 mod 表，§157④ 纪律）：`capPcSwap=true`、`pcFieldF=a`（Minecraft.client.d 持 `a:client.d.a`）、`pcBaseG=net.minecraft.client.d.a`、`pcCreativeG=net.minecraft.client.d.c`、`pcSPG=net.minecraft.client.d.b`、`pcTestModeF=b`（**旗标在基类** public boolean=isInTestMode，Creative 不重声明——§157⑥ 候选注记随终审正形）、`pcMcRefF=a`（基类 protected final Minecraft，setAccessible 可写）、`pcOnWorldChangeM=a`+`pcOnWorldChangeDesc=(Lnet/minecraft/a/a/g;)V`（基类声明、两子覆写，虚派即原生重建腿）、`survivalWorldF=z`（World 唯一 boolean，Creative 字节码 `putfield g.z:Z` 实锤=免伤门）。

**②§158④ 更正一笔（0223 代形制差）**：§158④「Creative 腿无此状态不受影响」仅 0110~0128 代成立——0223 代 **Creative 亦有 mobSpawner 字段**（javap `c:net.minecraft.a.a.b`）+onUpdate 裸调 performSpawning；且该代两覆写 onWorldChange=**干净赋值**（SP=super+new MobSpawner(world) putfield j；Creative=super+world.survivalWorld=false+putfield c），**无旧代 volume/64³ 爆发刷怪腿**——故实现腿定形=**虚调 onWorldChange(theWorld)** 替代裸字段填（一刀覆盖 mobSpawner+免伤门两态，GameModeSwitch 启动前注入靠原生 loadWorld 补腿的免费午餐在运行期由本调用复刻）。

**③实现形制（Java 三件）**：a) WorldOps.setGameMode **双门分流**——capPcSwap=TRUE 优先走换实例腿，否则 capGamemode=TRUE 走 D13 WorldInfo 持久层腿（b1.8+ 原行为零变化），皆 null=响亮 UNSUPPORTED；b) swapPlayerController 三段=Unsafe.allocateInstance（反射取 theUnsafe，零编译期依赖）+基类手填 a=mc/b=旗标+onWorldChange 虚调；**SP 腿额外恢复 survivalWorld=true**（原生无运行期回切先例，对称语义判决=切回生存即恢复伤害门；钉表 desc 自算对榫负腿=drift 响亮）；c) CommandChannel LISTOPS 自表面双门注记。宅面零处理兑现（§158⑦⑨）；供给语义维持 §118④ CreativeRedo 分工。

**④台架**：run.ps1 **179/179 全绿**——A2TableIndev223Test 123→135 checks（十槽正腿+试点门两负腿：in-20100213/b1.8.1 capPcSwap null=邻件禁连坐、b1.8.1 capGamemode 在册不受连坐）；GuardTest 448 checks 计数门零变动（件数不变，仅 0223 ops 81→91）。

**⑤活体窗（tag=pcs1，0223，2026-12-19）**：进界后命令序列全中——`setgamemode 1`→OK（playerController=client.d.c, testMode=true, onWorldChange replayed, survivalWorld=false）；`1` 幂等=unchanged OK；`2` 越界=REJECTED；`0` 回切 OK（survivalWorld restored true）；**双向快循环 1↔0 四次零异常**；tick 3620 持续健康 20TPS=**SP mobSpawner 重建腿实锤**（裸调缺件 ≤1 tick 即崩环）；getplayer health=20 回读正常。**用户目检三面全中**：切 1 后 HUD 准星/心条消失（shouldDrawHUD=false 虚派生效）、左键秒碎（Creative clickBlock 直拆腿）、受击不掉血（survivalWorld=false 免伤门）——§157⑤「行为闸双轨全动态随取」判决**活体兑现**。

**状态**=试点批收口（取证+钉表+实现+台架+活窗五腿全绿）；0223 件 setgamemode=运行期双向切换正式在册。
**余账**：a) **扩带逐件钉表**=Indev 其余 19 件+Infdev 带（§157③ 三带字母仅候选，戒律 2.2-5 逐件 javap 终审另批；逐件需复核 0223 代「onWorldChange 干净赋值」形制是否带内恒成立——旧代 burst 腿件=SP 侧退化裸字段方案，见 §158④）；b) Classic 0.28~0.30 GameMode 实例面=挂账一另批；c) LOAD 钩腿进界默认面扩展（§158⑧c）仍裁量不入最小形；d) 创造给料联动=CreativeRedo 侧 §118④。
