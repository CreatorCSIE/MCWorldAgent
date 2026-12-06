# 版本扩展战役总账（Infdev 带批起，L-19~）

> 本卷自 [verscan/inf-20100618.md](../compatibility/verscan/inf-20100618.md) 拆出（2026-12-06）：该卷回归「0618 单版字节码调研」主题（§1-9 留卷），战役批账 §10 起整体迁入本卷——**§ 编号原样保留**，历史引用「账本 §NN」「inf-20100618.md §NN（§10+）」一律以本卷为准。
> 0618 本体钉表权威值见锚 JSON `java/agent/registry/fingerprints/inf-20100618.json`（F6 退役判决同前）。
> **本卷已冻结（2026-12-06 用户判决）**：§10-90 为终账不再加账，新账一律入续卷 [campaign-ledger-2.md](./campaign-ledger-2.md)（§91 起，编号续行）。

## 10. Infdev 带批（2026-11-28，L-19，十版运行时 JSON 转正）

- **带判决=逐版独立混淆映射**（vs b1.7/b1.8 带零断代惯例，同 b1.9-pre 带翻面）：0607-0617-2 五件对 0618 锚 diff=12-13（setBlockM a/d、healthF Z→Y、saveWorldM b→a、randSeed/spawn 位移、SAVE_WORLD b(Z)V→a(Z)V、RUN_TICK l→h）；SlotVerify 继承不可用，TinyAnchor 逐件直建。
- **tiny 双命名系**：0227-0625=retromcp `net/minecraft/game/*` vs 0627-0630=`net/minecraft/src/*`（简名一致）→TinyAnchor 补 **HOST_ALIAS**（genspec 宿主别名回退，IBA/WorldInfo 无=并 World）+**resolveCls**（anchor 宿主/desc L 类型简名回退）+c 槽点斜杠规范化+mobs 简名回退（giant=EntityGiantZombie↔EntityGiant）+anchor IBA 双形宿主回退。
- **产线**：dump T_0618→genspec infdev-20100618 tiny=specInf（30 槽+4 钩 ALL-RESOLVED）；回灌 0618 **PASS=42 逐槽全等**（唯 class 槽形制+playerF/blockClassG 非表槽，finalize 注入）=产线自证。后段基线=specInfB（dump T_0629+0629 tiny genspec+手工修正：WI 五槽宿主改 World、spawnEntityInWorld/setEntityDead/createExplosion 别名、HUD bn/bd 降级、giant=EntityGiant）。
- **批跑判决**（11 件，0624=既有活体件跳过）：0607/0608/0611/0615/0617-2 **PASS=42 零 MISS 四钩全中**；0625-1/0625-2 PASS=41（SAVE_WORLD=indirect public `a(La/b;)V` 断代钉，同 0624 活体形；0624 vs 0625-1 互查 **diff=0**=同映射，0625-2=healthF ab→ac 单槽 delta）；0627 **PASS=50 零 MISS**（vs 0629 diff=11=独立映射）；0630-1/-2 PASS=48（**互查 diff=0**=同映射；SAVE=fe.a(Ljd;)V+HUD=gl.a(**FZII**)V 双钩 javap 手工钉——0630 起 HUD 与 beta/alpha 带同形）。
- **转正=B5 数据路线**（零 Java 表，仿 0624/a1.0.3 先例）：10 件 mca-runtime-v1 运行时 JSON 入 registry/fingerprints（2502-2635B≤4096、无 null、hooks 六元组平铺、mobs 8 键、WORLD_CTOR=0625+ 五钩）；FingerprintLoader 自动入 BY_ID/BY_SHA1（硬编码优先=0618/0629 不回退）。**A2TableInfdevFamilyTest 246 checks**（注册三态+ops 钉值+hooks 六元组+mobs+跨组隔离+基线不回退）+B5LoaderTest/GuardTest 清单 2→**12** 件、json 闸 43→**53**+run.ps1 50→**51 项全绿**。
- **留案**：0227/0227-1419/0227-dev/0313-0420 段/0330/0617-3 等 13 件=早期段（0227 探针=钩三件 JAR-MISMATCH+EntityList 缺位+spawn float 断代，结构差异大）+无 tiny 件，后续批（specInfA=0327 dump 基线+钩手工）；十件活体窗（status=draft，通道面判决=结构+实 jar ASM）。

## 11. Infdev 早期段批（2026-11-28，L-20，四版转正+六版断代留案）

- **产线**：0327 dump+genspec 路线改道=**specInfEarly**（直接复用 specInf 0618 语义面+早期段别名注入，零手工槽段）——slots.randSeedF.n2=randomSeed、hooks.RUN_TICK.n2=runTick（0618=tick vs 早期=runTick）、hooks.LOAD_WORLD.n2=changeWorld2（早期两参名）。TinyAnchor 三补丁支撑：**genspec 基准缺钩跳过**（0327 组无 LOAD_WORLD=基线走 LOAD_CHUNK/ctor 设计，NPE 翻正）、**anchor 钩段 n2/n3 别名+名唯一 desc 漂移放宽**（HOOK-DRIFT=0327 changeWorld2 单参形 `a(Lf;)V` 采纳腿）、**MOB_SIMPLE_ALT 类名断代表**（0327 起 EntityTNTPrimed→EntityTNT、EntityGiantZombie→EntityGiant，retromcp 树改名）。
- **批跑判决**（11 件含 0327 交叉验证）：**0413/0414/0415/0420 四件 PASS=42 零 MISS 四钩全中**（0413=0414 同形、0415=0420 同形；断代腿=worldTime c→b 回移+spawn h/i/j→g/h/i 左移+HUD client/c/m→client/c/n）；0327 PASS=40 与硬编码基线对榫（LOAD=单参 HOOK-DRIFT 形=基线本无此钩，entityListClassG/lookupM=tiny 缺位=基线另有实钉，**不重复转正**）；0227-0325 六件=**结构断代留案**（见下）。
- **0227-0325 断代判决**（假绿教训纪律=逐件 javap+可读树复核，非纯数据可转正）：**worldTime=int**（0313 树 L19 `private int worldTime` %12000 循环；0327 起才 long b）——ops 层 long 读不承载；**spawn=float**（fF/gF/hF 系，0327 起 int）；**setBlock 签名漂移**（0313 setBlockWithNotify=6 参 `(IIIIII)V` 树 L147、0316 tiny 无名、0320+ 才 (IIII)Z 命中）；**saveWorld/worldTime/seed/changeWorld tiny 无名**（0227-0325 Minecraft 方法表空+World J 字段仅 sky/fog/cloud color）；EntityList 类缺位（0227 探针一致）。转正需 ops 代码适配批（int time/float spawn 分支），数据路线不可达=留案。
- **转正=B5 数据路线**（同 §10 体例）：4 件 mca-runtime-v1 运行时 JSON 入 registry/fingerprints（各 2567B≤4096、无 null、hooks 四元组平铺、mobs 8 键、blockClassG=net.minecraft.a.a.b.x 手工注入=0327 同形非表槽）；FingerprintLoader 自动入 BY_ID/BY_SHA1（硬编码 0327 优先不回退）。**A2TableInfdevEarlyTest 114 checks**（注册三态+ops 钉值+hooks 六元组+mobs+跨组隔离+基线不回退）+B5LoaderTest/GuardTest 清单 12→**16** 件、json 闸 53→**57**+run.ps1 51→**52 项全绿**；产线转正 37→**41 代**。
- **活体账**：四件 status=draft 活体窗欠（通道面=结构+实 jar ASM 判决，同 §10 十件）。0330/0227-1419/0227-dev/0226 无 tiny 留案不变。

## 12. Infdev 早期段 ops 适配腿（2026-11-28，L-22 一腿，六件仍未转正）

- **WorldOps 类型自适应三腿**（getLongV/setLongV/getIntV/setIntV=field.getType 分支，
  long/int/float 统一读写）：0227-0325 **worldTime/seed=int**（0313 树证 %12000 循环）+
  **spawn=float**（fF/gF/hF 系）在反射面翻正；既有带零行为变化（run.ps1 53 项全绿+
  HookSnapshot 字节恒等复核）。
- **0227-0325 六件 javap 取证进度**（World 类=0227 a/a.e、0313-0325 a/a.f；0316 类名待定位）：
  setBlock a(IIII)Z（0227/0320/0321 命中，0313=6 参形另案）、getBlock a(III)I 恒定、
  getMeta d(III)I（0313+）、entityList f()List（0320/0321）、worldTime j(I)（0313/0320/0321）、
  spawn float 三字段（0227 f/g/h、0320/0321 e/f/g）——**saveWorld (Z)V 与 seed 六件全未命中**
  （0227-0325 World 无 (Z)V 方法=存档走 AnvilWorldWriter/静态腿另结构，seed 无独立字段=
  Random 对象内嵌）。
- **判决**：六件转正需 **probe 工具批**（jar 特征扫描定位宿主类+逐槽反查，TinyAnchor 现
  四模式不覆盖无 tiny 件）——留案升级=非纯数据可转正，ops 适配腿已就绪。

## 13. probe 工具批取证（2026-11-28，L-24，六件仍留案=save 结构断代新证）

- **Probe.java 建成**（java/agent/tools/Probe.java，asm core visitor 零 tree 依赖）：
  jar 全类特征扫描=ctor(File,String)V 腿+setBlock(IIII)Z/getBlock(III)I/NBT 单参 V
  方法合取输出候选。留案集共用资产（0227-0325/0330/a1.0.x 21 件/pre4/pre6 同路线）。
- **0316/0325 World 类定位**（probe 首用）：0316 World=**a/a/e**（setBlock=b! getBlock=a
  getMeta=d）、0325 World=**a/a/g**（setBlock=a getBlock=a getMeta=d，a/a/e/d=chunk 候选
  排除）——L-20 批 draft 的 a/a.f 类名=0316/0325 误判（tiny 派生走错宿主）。
- **save 结构断代新证**：0316/0325 World 类**无任何 NBT 单参方法**（probe sigs 零
  (Lxxx;)V/(Z)V）+ctor(File,String)V 类零命中+AnvilWorldWriter 类名不存在=存档走
  完全外部结构（writer 类名待深取证）。0227/0313/0320/0321 四件 save=a(La/a/b;)V
  （writeToNBT 型，javap 命中）可转正路径在，但 health/entityList/spawn 逐槽仍需
  probe+javap 全链=超本窗工作量。
- **判决维持**：六件留案（根因更新=save 结构断代[0316/0325]+逐槽取证面[四件]），
  probe 批后续=0227/0313/0320/0321 四件先行（save 型在）+0316/0325 writer 深取证另案。

## 14. 0607 活体试点（2026-11-29，L-25 试点 2/5，G2 早段锚转正）

- **台架**：sidecar launch inf-20100607（agent jar+asm bootcp）→VERSION id/sha 对榫
  （7bbf38d5…）→四钩全 HOOKED 与表等（g.a(Z)V/d.a(Lg;String)V/d.h()V/c/m.a(F)V）→
  Infdev 自动进界（WORLD_CREATED 即玩，无需 computer-use 建世界）→smoke 腿 inline 直读
  outbox 判决。
- **腿账（全绿）**：playerF=c 全链——getplayer 读位、sethealth 20→10→20 写读回
  （healthF=Y 双证：entitylist [h=] 段同值）、setlook yaw208.35→90/pitch→-45 读回
  （yawF=n/pitchF=o）；entitylist N=2 带 [h=] 段（entityListM=j+entityListLookupM=a
  命中 Giant 简名）；getinfo UNSUPPORTED「slot difficultyF not pinned」=正确判决
  （0618 同形，spec §3）；save=a(Z)V OK。
- **漏槽三枚补钉**：本窗新钉两枚——①**spawnEntityM=a**：首跑 spawn 腿暴露草稿漏槽，
  javap 实锤 World 有 `public final void a(net.minecraft.a.c.b)V`（chunk 定位→
  addEntity→主列表 add→观察者循环，与 0624 活体形同）后补钉，**活体终验**
  spawn kind=giant→`Giant@-22.5,79.0,0.5[h=200]` 入列（h=200=Infdev 巨人血量，
  配方 x+0.5/z+0.5 吻合）；②**explodeM=a**：javap `a(B,DDD,F)V` 与 0624 同形随带钉，
  未活体开火（红线戒律）；③playerF=c 系前窗探针批钉（见 §13 后 playerF 补钉账）。
- **agent 代码修复（连带）**：`WorldOps.resolveEntity` 原无条件解析 explode——
  explodeM 未钉版（0607 首跑态）`getMethod(null,…)` 裸 NPE **连坐堵死 spawn 腿**，
  违 A2 档位一「null 槽逐槽跳过不连坐」纪律（spec §3）。改两槽独立可空
  （needExplode/needSpawn 分判），explode 消费侧 require(explodeM) 守卫不变。
  复跑 spawn 腿即 PASS 实证。
- **0625-2 探针批（在库 jar 顺手腿）**：World=a/a/h、Entity=b（同 0607）；
  spawn 候选 a/b/c 三选一——字节码判据：a(B)=List.add 无 remove（=spawnEntityInWorld
  同形）、b(B)=add+remove 并存（chunk 迁移型）、c(B)=零容器操作（remove 型）→
  **spawnEntityM=a、explodeM=a** 钉入（与 0607/0624 带内同形，G2 晚段随带）。
- **jar 库情实锤（试点排程修正）**：versions 目录在库 Infdev jar 哈希对榫——
  `inf-20100625-1917.jar`=**0625-2**（非 0625-1）、`inf-20100630-1835.jar`=**0630-2**
  （非 0630-1）；**0608/0611/0615/0617-2/0625-1/0630-1/0413-0420 无在库 jar**
  （launcher 按需下载，launch 日志见 [download] queued）。试点 3/5、4/5 改按
  **0625-2/0630-2**（在库件）执行，-1 两件留下载腿另案。
- **判决**：0607=**live**（试点批 G2 早段锚全槽兑现）；0625-2 探针随带转正待其
  试点窗（3/5）终验。

## 15. 0625-2 活体试点（2026-11-29，L-25 试点 3/5，G2 晚段锚转正）

- **台架**：sidecar launch 用 **`inf-20100625-1917`**（launcher 实际版本 ID=在库 jar
  名；`--version inf-20100625-2` 直接 404——betacraft 无此 version-json，`inf-20100625-2`
  系本仓内部 id，启动腿一律用 1917/1835 后缀名）。agent 侧
  `VERSION id=inf-20100625-2 sha=d9fc6416…` 对榫锚 JSON（jar Get-FileHash 复核一致）→
  **五钩全 HOOKED** 与表等（f.a(Lnet/minecraft/a/a/h;Ljava/lang/String;)V / f.m()V /
  h.a(La/b;)V / h.\<init\>(Ljava/io/File;Ljava/lang/String;)V / c/m.a(F)V）→
  Infdev 自动进界（WORLD_CREATED world=net.minecraft.a.a.h@228d6ccd，World FQCN
  与表等）→smoke 腿 inline 直读 outbox 判决。
- **腿账（全绿）**：playerF=f 全链——getplayer 读位(-111.5,67.62,54.5)、sethealth
  20→10→20 写读回（**healthF=ac 双证**：getplayer health 段+entitylist [h=] 段同值）、
  setlook yaw→90/pitch→-45 读回（**yawF=p/pitchF=q**）；spawn kind=giant→
  `Giant@-107.5,68.0,54.5[h=200]` 入列（**spawnEntityM=a 活体终验**+
  mobs.giant=net.minecraft.a.c.a.a 命中，h=200=Infdev 巨人血量）；entitylist N=190
  带 [h=] 段（**entityListM=h**+entityListLookupM=a，玩家 `a@…[h=20]` 在册）；
  getinfo UNSUPPORTED「slot difficultyF not pinned for inf-20100625-2」=正确判决
  （0618/0607 同形，Infdev 带 difficultyF 未钉惯例）；save OK
  （SAVE_WORLD h.a(La/b;)V 钩触发，saveWorld(false) called）。
- **判决**：0625-2=**live**（试点批 G2 晚段锚全槽兑现；explodeM=a 维持 javap
  未开火红线态）。**WORLD_CTOR 五钩带首次活体实锤**（0625+ 带特征，§10 L-19
  批表断言兑现）；HUD_PAINT pos 读回正常（-111.5,67.0,54.5）。

## 16. 0630-2 活体试点（2026-11-29，L-25 试点 4/5，G3 带锚转正）

- **台架**：sidecar launch **`inf-20100630-1835`**（launcher 实际 ID=在库 jar 名，
  同 §15 教训）→`VERSION id=inf-20100630-2 sha=88c19316…` 对榫锚 JSON→
  **五钩全 HOOKED** 与表等（aw.a(Lfe;String)V / aw.i()V / **gl.a(FZII)V**（HUD
  与 beta 带同形=G3 带特征首锤）/ fe.a(Ljd;)V / fe.\<init\>(File,String)V）→
  Infdev 自动进界（WORLD_CREATED world=**fe**@5fe451aa，简名混淆系 G3 实证）。
- **腿账（全绿）**：playerF=f 全链——getplayer 读位(-231.5,65.62,-13.5)、
  sethealth 20→10→20 写读回（**healthF=au 双证**）、setlook yaw→90/pitch→-45
  读回（**yawF=p/pitchF=q**）；spawn kind=giant→`Giant@-227.5,66.0,-12.5[h=200]`
  入列（**spawnEntityM=a 活体终验**+mobs.giant=ac 简名命中）；entitylist N=100
  带 [h=] 段（**entityListM=j**+lookup a，玩家 `dd@…[h=20]` 在册）；
  getinfo UNSUPPORTED「slot difficultyF not pinned for inf-20100630-2」=正确判决
  （G2 两件同形）；save OK（SAVE_WORLD fe.a(Ljd;)V 钩触发）。
- **判决**：0630-2=**live**（试点批 G3 带锚全槽兑现；explodeM=a 维持 javap
  未开火红线）。G3 带（简名混淆+fe/aw/gl+HUD a(FZII)V）活体路线打通，
  a1.0.5 试点（5/5，同为 G3）台架可直接复用本件样板。

## 17. 0413 活体补测批（2026-11-29，L-25 补测段末件：六腿+两正确判决，spawn 腿案底改判 0415 代表）

- **台架**：sidecar launch **`inf-20100413-1953`**（launcher 时间戳 ID；.info url=inf-20100413.jar）→`VERSION id=inf-20100413 sha=7b39167f…` 对榫→**四钩全 HOOKED**，**HOOKED 前缀=`json:inf-20100413:`=mca-runtime-v1 运行时 JSON 路线首活体可达实证**（d.a(Lnet/minecraft/a/a/g;String;)V 两参 ENTRY / d.h()V / g.a(Z)V / c.m.a(F)V 档位二旧形）。用户手动进界（根 level.dat 带不兼容，同 §16 前置条件反证）。
- **腿账（stamp inf0413a）**：getplayer OK（**playerF=d 档位一首活证**——晚段三件试点皆档位三/一混跑，pos h/i/j+mot **m/l/k 降序**+yaw n/pitch o 读面全中，health=20）；sethealth 20→15 OK+entitylist `a@0.0,65.1,2.8[h=15]` 双证（**healthF=X**；玩家简名 a=EntityPlayer 未注册保底）；setlook 37/-12 OK；save OK（**a(Z)V 布尔形零崩**=Infdev 早段存盘架构活证）；entitylist N=1（0413 实体存活短时窗，泵面自洽）。
- **两 UNSUPPORTED=正确判决**：getinfo「difficultyF not pinned」+getxp「version-gated b1.8+」——与 §14/15/16 晚段判例同形（Infdev 带 difficultyF 未钉惯例+无 XP 面）。
- **spawn 腿=漏钉+原版缺陷窗口双性质（姊妹仓案底 minecraft-attach-api-entity-manipulation.md §1 矩阵）**：0413/0414 World=a.a.g 的 spawn 口 **a(Entity)V 在位**（spawnEntityM=a 有据可钉，非盲抄）——但**七 mob 叶类 (World) 构造器全缺**（复缺窗口，giant=a.c.a.a 在内；父链 EntityMonster/EntityAnimal 健在）=**补钉后 spawn giant 仍必炸 NoSuchMethodException**；**0415=七叶全存「全通路反射直通」件**（案底明示第一试验田，0415=0420 同映射）。判决=早段 spawn 活体代表件**改 0415**；0413/0414 补钉腿（spawnEntityM=a+explodeM 另案）与 0415 活体窗=下一批（用户暂停点）。
- **status 维持 draft**（0607/0625-2/0630-2 转正判例=全腿绿才升 live；0413 spawn 腿未达成不升格，表零改动）。

## 18. 0413 终验批（2026-11-29 同日续窗：用户点破 0327 补构造器先例→GIANT_CTOR 运行时化首例，0413 升 live）
- **配方来源**：姊妹仓 minecraft-attach-api-entity-manipulation.md §2.3（retransform 增方法越界=**premain 合法时机**，本 agent 即 -javaagent；合成体四指令 ALOAD0/ALOAD1/INVOKESPECIAL super.<init>/RETURN=无分支无 StackMapTable 需求）+本仓 0327 硬编码先例（TARGETS_0327 GIANT_CTOR resurrect，HookTargets L101-107）。
- **schema 扩展**：runtime JSON hooks **七元组例外位**（仅 GIANT_CTOR+NEW_CTOR，末位=superOwner）——FingerprintLoader 校验+HookTargets.fromTable 解析双改；其余 NEW_CTOR 违例仍响亮回退。
- **补钉四件**：0413/0414=spawnEntityM=a（案底矩阵 a.a.g `a(Entity)V` 在位）+GIANT_CTOR 七元组（giant=a.c.a.a super=a.c.a.e EntityMonster 健在，desc=(Lnet/minecraft/a/a/g;)V）；0415/0420=仅 spawnEntityM=a（七叶全存直通窗口免补，0415=早段 spawn 活体代表件在案）。
- **回归红→绿全程**：首跑三红=provenance 超 MiniJson 256 限（**L-21 教训第三次重演**，四件精简至 ≤256）+A2TableInfdevEarlyTest 四钩硬编码断言翻正（0413/0414=5 钩+GIANT_CTOR 七元组逐字断言+superOwner 解析腿+0420 免补负腿）→**53/53 全绿**。
- **活体终验（stamp inf0413b，新 jar）**：`CTOR-INJECTED json:inf-20100413:GIANT_CTOR @ net/minecraft/a/c/a/a super=net/minecraft/a/c/a/e`（**运行时 JSON 路线补构造器首达**）→spawn giant=`spawned giant at 0,70,0` OK→entitylist **`Giant@0.5,65.7,0.5[h=20]` N=2**（resurrect 活锤；**h=20=合成体仅走父链 Entity.<init> 默认血量**——原叶类构造器内的 setHealth(200) 随混淆管线剥离=配方预期行为，非槽错；对照 0607/0630-2 原生构造器件 h=200）。
- **判决**：**0413=live**（status draft→live，首例 runtime JSON+NEW_CTOR 全腿绿）；0414=恒等对维持 draft（0608 判例）；0415/0420 spawnEntityM 补钉在表，0415 活体窗（原生构造器直通件终验）=下一件。

## 19. 0415 活体窗（2026-11-29 同日续：原生构造器直通终验，早段收官）
- 台架：`inf-20100415`（launcher ID=仓 id 同名）→VERSION a91c9d8e 对榫+四钩全 HOOKED（HUD=c/n 断代位与 0413 c/m 差一字母，表内钉值活证）。
- 八腿全 OK（stamp inf0415a）：getplayer（h/i/j+m/l/k+n/o 面，health=16=进界摔伤起点）、getinfo/getxp=UNSUPPORTED 正确判决（§17 同形）、sethealth 16→15、setlook、save（a(Z)V 零崩）、**spawn giant OK**。
- **终验双证**：entitylist **`Giant@0.4,64.0,0.7[h=200]`**=原生构造器直通件 setHealth(200) 健在活证（与 §18 合成体 h=20 形成配方对照锚——h=200 vs h=20 差值即"混淆管线剥离的叶类构造器内容"的活体量化）；自然刷怪面 Pig×28/Sheep×26/Zombie×7/Skeleton×3/Creeper×2=mobClasses 8 键活旁证。
- 判决=**0415=live**；0420 恒等对维持 draft（0415=0420 全等判决）。**Infdev 早段（0413-0420 四件）活体窗收官：0413 live（resurrect 首例）+0415 live（直通终验）双代表覆盖，0414/0420 恒等对免测**。

## 20. Infdev 早期段六件调研批（2026-11-29，L-27，六腿全表+无存档时代实锤+L-24 save 判决翻案）

- **台账（SHA1 对榫）**：六件取 .betacraft 原始件——0227=`78ba00379a9c55e692a55c9b9464a2c7f46281a9`（**≡inf-20100227-1433 同字节**，索引 L241 已存档原始件；注意 `.minecraft\versions\inf-20100227`=513601B/`d230e0b6…` 与 betacraft 原始件 509103B **字节不一致**，以 betacraft 为权威）；0313=`65a00a10…`、0316=`ad7b3cd7…`、0320=`7f1c48fc…`、0321=`2c89471a…`、0325=`99da3b55…`（**≡-1640 同字节**，索引 L247；`-1545`=`cbf081f0…` 已丢失件=mod 还原品不收）。证据目录 `%TEMP%\mcaut\exp\infearly\`（sha1-ledger.txt + probe-*.txt + world-*.txt）。
- **Probe 批跑**（asm core 全类扫描）+ javap/树双证：宿主=0227 `a/a.e`、0313 `a/a.f`、0316 `a/a.e`、0320/0321 `a/a.f`、0325 `a/a.g`（§13 翻正维持）。**0227 双候选翻案**：`a/a.f` 亦命中 SETGET 特征=**ChunkProviderGenerate 诱饵**（getBlockAt/setBlockAt 同形四腿，World.k 字段指向它）；World=`a/a.e`（EntityMap=`a.a.h`+Pathfinder=`a.a.a.c`+spawn float 三字段）。0320+ 的 `a/a/e/d`=Chunk 诱饵（同形三腿）。
- **六腿全表**（javap -p -s 全量表 + 姊妹仓 retromcp game/* 树声明序对榫，逐件吻合）：

| 腿 | 0227 (a/a.e) | 0313 (a/a.f) | 0316 (a/a.e) | 0320/0321 (a/a.f) | 0325 (a/a.g) |
|---|---|---|---|---|---|
| getBlock | a(III)I | a(III)I | a(III)I | a(III)I | a(III)I |
| setBlock 静默 | — | b(IIII)Z | b(IIII)Z | a(IIII)Z=setTileNoUpdate | a(IIII)Z |
| setBlockWithNotify | **a(IIII)Z** | **a(IIIIII)V 六参** | **缺位** | c(IIII)Z | c(IIII)Z |
| getMeta | 缺位 | d(III)I | d(III)I | d(III)I | d(III)I |
| worldTime | **缺位** | j int | j int | j int | l int |
| spawn | f/g/h F | f/g/h F | e/f/g F | e/f/g F | f/g/h F |
| entityList | a=EntityMap(a.a.h) | a=EntityMap(a.a.g) | i=loadedEntityList+f()List | i+f()List | j+g()List；a=loadedTileEntityList public |
| seed | rand e（无独立字段） | rand e | rand d | rand d | rand e |
| save | **缺位** | **缺位** | **缺位** | **缺位** | **缺位** |
| chunkProvider | k（a.a.f CPG） | q（a.a.e.a ICPI） | q | q | u |

  注：0313/0316 的 b(IIII)Z 树名 setBlockMetadata 但体调用 chunk.setBlockID=反编译命名存疑（实际写块 ID）；0320+ notify 腿 c(IIII)Z 与转正件 0413 JSON `setBlockM=c` 同形=跨带一致性旁证。
- **L-24 save 判决翻案（本批核心）**：①`a.a.b` 六件 javap 全等=**监听器接口**（`a(III)V` blockChanged+粒子双腿+`d()V`），**非 NBTBase**——`World.a(La/a/b;)V`/`b(La/a/b;)V`=add/removeWorldAccess；§13「四件 save=a(La/a/b;)V（writeToNBT 型）javap 命中=可转正先行」=宿主方法误读，**撤销**。②方法论教训：jar 原始字节串扫无效（DEFLATE 压缩，连 `world` 都零命中），须**解包 class 常量池**再扫。重扫判决=六件 level.dat/RandomSeed/SpawnX/.dat/Level/world **全零**，0327 阳性对照全中（level.dat=1/RandomSeed=1/SpawnX=1/.dat=2/Level=1/world=5/DataOutput=28）→**0227~0325 六件全=无存档时代**（与 wiki 史实相合：存档自 0327 恢复）；§13「0316/0325 外部 writer 结构」同案翻正=**writer 不存在**，非未找到。
- **砍/恢复盘点**（树探针计数 save/光时/实体/TE）：0227=0/0/2/0（光照+昼夜+getBlockMetadata+loadedEntityList 全砍，仅 EntityMap 残存）→0313=0/13/2/0（光+昼夜+meta 恢复，树 L19 `private int worldTime` %12000）→0316=0/13/8/0（loadedEntityList+getLoadedEntityList 恢复，**notify setter 未恢复**）→0320/0321=0/13/8/8（TileEntity g()/a() 恢复）→0325=0/14/13/13（unloadedEntityList+public loadedTileEntityList+updateLCG；pathFinder 宿主包移 a.a.a.c→a.a.b.c）→0327=11/16/13/13（save 恢复=level.dat 链，正对照）。
- **转正判决=六件全不转正**（L-24「四件先行」路线随 save 翻案撤销）：B5 mca-runtime-v1 ops 槽组强制非 null（saveWorldM/saveWorldDesc/randSeedF/worldTimeF/entityListClassG/LookupM）——六件 save/seed **结构性缺位**（无可钉方法，非命名问题）；0227 另缺 worldTime/getMeta/entityListM 三腿；0316 缺 notify（place 渲染语义不达）。转正前置=schema 能力面扩展批（可选槽+无存档语义），非数据路线可达。
- **活体交接**（用户判决 project_memory L118/L124=外挂 level.dat 注入方案）：本表=注入批腿基础——seed 面=`rand` 字段 setSeed 反射（无独立字段）；time=int `j`/`l`（WorldOps L-22 类型自适应腿已备）；spawn=float 三字段；place 腿=0227 `a(IIII)Z`／0313 六参 `a(IIIIII)V`／0316 静默 `b(IIII)Z`+手工 notify 另腿／0320+ `c(IIII)Z`。活体窗需用户单独批准再开。
- run.ps1 54 项全绿（本批=取证+账，零代码/表改动）。

## 21. 恢复面盘点批（20100227~20100325，2026-11-29，L-28，纯账零改动）

> 问题=agent 视角"能恢复 MC 对应功能多少"（补构造器语义），非"ops 槽可达多少"。姊妹仓案底四卷引用：容器 NPE 案（`minecraft-infdev-20100227-0320-container-npe-analysis.md`）、光照冻结案（`minecraft-infdev-20100313-lighting-freeze-analysis.md`）、放置 NPE 案（`minecraft-infdev-20100413-block-placement-npe-analysis.md`，0414=0413 同映射）、创造退化案（`minecraft-creative-mode-0.30-to-alpha-decay-analysis.md`）。

- **op 面基线（48 op）**：0227≈22／0313≈26／0316≈30／0320/0321≈34／0325≈35（§20 六腿表直译）。
- **恢复三档**：**A 档=纯反射重建**——place notify 重建（0313 六参形直调／0316 静默+`worldAccesses.a(III)V` 手调）、实体表（`EntityMap.entities` 字段迭代，0227/0313 entitylist 复活）、spawn/drop/kill（0227/0313 `addEntity(Entity,String,FF)` 三参形+Giant/TNT/Item 构造器六件全在位——与 0413 需 NEW_CTOR 相反，免注入）、seed=`rand.setSeed`、playsound 0227 异档 desc、getlight 0313+（`e(III)F` float 换算）、实体命名 agent 侧表。**B 档=注入/专批**——存盘复活（level.dat 注入方案完全体=外挂 writer 按 0327 格式+自定义 `IChunkProvider` 换 q 字段，加载腿 LoadOrGenerate 的 load 侧本空位）；0227 time 注字段（渲染器不读=半残，不做）；TE 接线（0320+ 原生，不做）。**C 档=物理不可恢复**——0227 meta/光照（Chunk=`byte[]` 单数组，数据无处安放，树证）、五 mob 叶类（类不存在，模型在位≠实体）、weather/biome/XP×2/效果×2/饥饿×2/sleep/potiontest（b1.5~b1.8 才发明的特征，非"被砍"）。
- **修正天花板**：0227 **29**／0313 **31**／0316 **32**／0320/0321 **35**／0325 **36**（48 制，含 B 档 save；绝对不可达=setgamemode+XP/效果/饥饿/sleep/potion/weather/biome 系≈10 op+0227 meta/time/light 三件）。
- **三案冲击判决**：①**0313/0316 光照冻结雷**——agent 写 y=127 触发域块型=主线程永挂（冻结链跑在主循环第一句），**place/dig 需 y≤126 版本闸**（静默 b 腿同走 chunk.setBlockID 双入队，跑不掉）；②容器面改硬——0227/0313/0316 游戏自身右键箱子/熔炉=必崩（`blockActivated` 字面 null 契约），属"被砍功能"非"agent 无槽"；0320 可开但熔炉永不 tick=**冶炼闭环六件内不可达**（0325 public TE 列表 tick 面=待钉）；③**活体注意清单**：0313 台架禁按 E（renderEngine 恒 null=必崩）禁右键容器；0313/0316 避 y=127 触发块型；0413/0414 人工放置 13 个 null-box id（树苗 6/火把 50/花草蘑菇小麦等）对空气=必崩（agent ops 走 WorldOps 反射不经 ItemBlock 链=免疫，仅人测腿中招）。
- **交叉印证白捡**：放置案 §7 版本表 World 字母（0227 `a/a.e`/0313 `a/a.f`/0316 `a/a.e`/0325 `a/a.g`、runTick 早段 `f`→0413 `h`）与 §20 六腿宿主判决+L-20 断代腿**逐字吻合**=姊妹仓独立二背书。
- **Creative 恢复子模块（用户判决=记可行性、不承诺实施）**：退化案记官方入口死亡史（`new PlayerControllerCreative` Indev/Infdev/Alpha 语料零命中，合法入口 b1.9-pre1 才回），本案记 agent 侧入口重建可行性。残骸探针（四版树全量）：`playerController`=public 字段+`isInTestMode`=基类 public 字段+类体 31 行全保留+Minecraft 侧 instanceof/闸四版健在（瞬破=基类裸 clickBlock、无连点冷却 L441/445/468、跳挖掘进度 L661/666/637、放置无校验=基类裸形态、副作用 shouldDrawHUD=false）；R/E 键位=L697 空调用残骸无特权。**一阶=零注入**（`Unsafe.allocateInstance`+手写字段——六件≤0414 jar `<init>` 被剥构造器路全死，GameModeSwitch addon 第三方实物先例；0415+ 可直 newInstance）拿回残壳特权。**二阶**（tick 钩/轻注入）：无限方块回补、health 回填免伤、伪飞。**定性（用户判决）**：≠b1.8 创造——飞行子系统/伤害模型旁路网/堆叠语义/中键取块/持久化五面物理不存在，二阶投入产出比差、暂不做；恢复语义上限=时代自身 31 行残壳（比 0.30 全盛态还薄）。待验腿：`Session.registeredBlocksList` 非空性（onRespawn 补栏依赖）。
- 下批取证点：tp 的 `setPosRotM` 形制（Entity `setPosition(DDD)V` 系）、0325 TE tick 面、registeredBlocksList 非空性。

## 22. 外挂 0327 存档格式注入设计批（20100227~20100325，2026-11-29，L-29，取证+设计零代码）

> 问题=B 档存盘复活的完全体设计：六件无存档版本外挂 0327 格式（level.dat+区块 .dat）接入读写。Indev 扩面=后续批（用户判决）。证据=`%TEMP%\mcaut\exp\infearly\`（chunk-*.txt 包转储、cpg/worldc-*.txt 字节码、x*/ 解包树）。

- **① 区块链六件全表**（javap -p -s 逐件；0320/0321 转储逐字节同=同映射）：

| 腿 | 0227 | 0313 | 0316 | 0320/0321 | 0325 |
|---|---|---|---|---|---|
| chunkProvider 字段 | k=**a.a.f CPG 直挂** | q=a.a.e.a | q | q | **u** |
| ICPI（a.a.e.a） | **不存在** | a(II)Z+b(II)→e.d+**a()V** | a(II)Z+b(II) **两腿** | a(II)Z+b(II)+**a(ICPI,II)V populate** | 同 0320 |
| LOSG（e.b） | 无 | e.b(ICPI)，b=e.d[] **双槽缓存** | 同 | 同 | 同 |
| Chunk | **a.a.c**=`byte[] a` 单数组 | **e.d**：b=blocks、c=World、d/e/f=e.c(NibbleArray)、g=heightMap、h=lowest、i/j=xz | 同（c=World a.a.e） | 同+**k=TE Map、l=List** | 同 0320 减 l |
| Chunk 注入构造器 | public `c(CPG,byte[])V`+key `g(CPG,II)V` public | public `d(World,byte[],II)V` | 同 | 同 | 同 |
| CPG | a.a.f **()V 无参**+h=Map chunk 缓存 | e.e(World)V，a=Random+6 噪声 | 同 | e.e(World)V，**双 Random+7 噪声** | **a.a.a.b(World)V（包移）**，噪声=a.a.a.b.c |
| NibbleArray | —（无） | e.c(int size)，**无 (byte[]) 构造器**（0327 独有） | 同 | 同 | 同 |

  关键结构判决：**0313+ CPG 无 chunk 缓存**（b(II)=每次 `new Chunk(world,bytes,x,z)`，仅 LOSG 双槽）=原版玩家编辑出缓存即失忆（跨会话不可行、会话内也不保）；0227 CPG 反而**有 Map 缓存**（getBlockAtXZ put）=编辑会话内持久。World 构造器接线实锤（0313 -c）：`e=new Random()`（无 seed）+`q=new e.b(new e.e(this))`；theWorld=Minecraft.client.d **d 字段 public 六件全同**+`a(World)V` setter 在位。

- **② 再生确定性判决（本批核心；同日用户问「世界级还是区块级」修订定稿）**：六件 CPG 噪声=**世界级对象**（CPG 构造时字段内联 `new NoiseGeneratorOctaves(N)`→内部 `this(new Random(), i1)` 无种子；全部区块复用同一套 Perlin 实例）→**原版裸行为跨会话不可复现**（无人存表，新启动=新表）。但 Random 引用**构造后即弃**——Perlin 只留 `permutations[512]`+`x/y/zCoord` 三 double，生成路径纯读这些=**状态封闭**→**反射 dump 状态表即等价复现**（48-bit 种子并非拿不到而是枚举近乎免费：xCoord/yCoord=两个 next(26) 暴露 52bit≥状态宽度，~2²² 枚举+后续输出验证即可逐实例还原——**SeedBench 实测冷启动首枚 6ms、热态单枚 ≤4ms、7 实例合计 14ms**（`%TEMP%\mcaut\SeedBench.java`，还原形=推进后内部状态，原始 seed=un-advance^MASK）→**seed 路线升主形态**：level.dat 扩展段 7×long≈56B=0327 单 RandomSeed 同款简洁，load 重放 private `(Random,int)` 构造器（游戏自身代码路径=表逐位一致）换 CPG 噪声字段；状态表路线降为校验/兜底）：每 Perlin 512 int+3 double，六件全噪声 ~53-59 Perlin≈**110-120KB**，写进注入 level.dat 扩展段+新会话反射回写=地形逐位复现（比 private `(Random,int)` 构造器路线更稳——不依赖构造路径逐字节一致）。§20「隐式存档」**不撤销，改形态**：状态表+编辑日志（非 64-bit seed+diff）；显式全量归档仍为 robust 基线（不依赖生成路径零偏差）。残余非确定源收窄：`Math.random()<0.02` 花草（global 流不可靠还原=纯装饰漂移）；矿脉/洞穴=CPG.rand 逐 chunk `setSeed(x,z哈希)`（0227/0313/0316=`x+z*13871`；0320+=`x*341873128712L+z*132897987541L` 树 L25）确定性无状态；mob 流=`rand.setSeed` 腿。**0327 原生对照**：CPG `(World,long)`→`new Random(seed)`→`NoiseGeneratorOctaves(rand,N)` public 构造器=Notch 存盘恢复同批修好种子化；六件 private 构造器在位（0227 a.a.c.a.c/0325 a.a.a.b.c）=噪声替换腿另案。Perlin 类=0227 `a.a.c.a.a`（octaves 字段 `[La/a/c/a/a;` 反证），**实 jar 字段字母活体批钉**。
- **③ Entity/Player NBT 腿**：六件 Entity（a.c.b，60-63 成员）**read/writeToNBT 零命中**=存盘时代未到→Player 复合只能 agent 自写自回灌（反射写字段）。pos=**double h/i/j 六件全同**（0227 即 double，非 float；k/l double+m/n/o float 系）；玩家参照=**World.b public**（a.c.b）；库存=InventoryPlayer a.c.e.b 腿 §20 在案。
- **④ NBT codec 选型=agent 侧自写最小 codec**（TAG_End/Byte/Short/Int/Long/Float/Double/ByteArray/String/List/Compound+GZIP，零混淆耦合、可单测；反射调游戏内 NBT 类路线否决=六件虽有 NBT 类但无 writer 腿，且混淆字母六件分叉）。**真样对榫（用户指认 Attic 活体 World3，未删）**：`%APPDATA%\.attic\default instance\saves\World3\level.dat`（330B/GZIP，解压 402B）根 `Data{RandomSeed L, SpawnX/Y/Z I, Time L, SizeOnDisk L, LastPlayed J, Player{Pos double[3], Motion double[3], Rotation float[2], Health, Air, OnGround, FallDistance, Score, Inventory[{Slot,id,Count,Damage}], DeathTime, Fire, HurtTime, AttackTime}}`+`0\0\c.0.0.dat`（解压 82360B）根 `Level{zPos,xPos,Blocks,...}`——与 0327 树源（World.saveWorld/Chunk.writeChunkNBTData 逐字）**全吻合**=codec 验收锚定样本在案。区块路径=`saves/<world>/<base36(x&63)>/<base36(z&63)>/c.<base36x>.<base36z>.dat`（ChunkProviderLoadOrGenerate L79-81）。
- **⑤ 注入架构（设计定稿，待活体批兑现）**：
  - **捕获腿**=RUN_TICK 钩内反射 `client.d.d`（public，免 WORLD_CTOR——六件 ()V 无参不可钩）。
  - **LOAD 腿（0313+）=q/u 字段换 `Proxy.newProxyInstance(ICPI)`**（零新字节码注入，同 FirstBrick 纪律）：InvocationHandler 持 `HashMap<(x,z),Chunk>`——`b(II)` 命中回缓存、miss 调原 CPG.b(II) 入缓存（**顺带治好原版双槽失忆=编辑会话内持久**）；`a(II)Z` 命中或委托；第三腿（0313 `a()V`/0320+ `a(ICPI,II)V`）纯委托。预载=读 .dat→`new Chunk(world, Blocks, x, z)`（public 构造器在位六件全同形）→三个 `e.c(size)`+反射写其 private `byte[] a`（六件无 NibbleArray(byte[]) 构造器=0327 独有腿）→写 g=heightMap→入缓存。
  - **LOAD 腿（0227）=CPG.h map 直塞**（无 ICPI 无 Proxy）：key=`new g(cpg,x,z)`、value=`new c(cpg, Blocks)` 全 public 构造器，仅 Blocks 回灌（meta/光无处安放=§21 C 档维持）。
  - **SAVE 腿**：遍历 chunk 表（0227=CPG.h map；0313+=Proxy 自有 map）→反射读 b/d.a/e.a/f.a/g→Level 复合 GZIP 落盘；level.dat=agent 读 World 字段回写（Time int `j`/`l`→写 long；spawn float→int；RandomSeed=agent 侧记账值——游戏内 rand 无 seed 字段不可逆读）。
  - **回灌腿**：spawn f/g/h 或 e/f/g（float 直写）、time j/l（int）、`rand.setSeed`（仅影响 mob spawn 等世界随机流，**不影响地形**）。
  - **噪声种子腿（②修订新增，隐式存档兑现；seed 主形态+表兜底）**：SAVE=反射遍历 CPG 噪声字段（0227 b..g／0313 c..h／0320 d..j／0325 d..j=a.a.a.b.c）→每 octaves 实例读首个 Perlin（0227=`a.a.c.a.a`）的 x/y/zCoord 三 double→2²² 枚举还原流 seed（实测 6ms/枚）；LOAD=`new Random(seed)`→setAccessible private `(Random,int)` 构造器重放→换 CPG 噪声字段→地形逐位复现（重放=游戏自身构造代码，无第三方重建偏差）。兜底/校验腿=全表回写（permutations int[512]+3 double×每 Perlin≈110KB，codec 单测与活体对账用）。0227 另需 provideChunk 的 `rand.setSeed(x+z*13871)` 路径无状态=天然一致。
  - **RandomSeed 对照面判决（用户判决=我们的 level.dat 恒保 0327 原生 seed tag）**：`RandomSeed` 恒写（值=agent 主种子，兼 `rand.setSeed` 回灌源）+MCA 扩展 compound 记 `Mode` 两制——**派生制**（agent 新建世界）：七流 seed=`new Random(RandomSeed)` 顺序 `nextLong()` 导出→**单 tag 完全决定地形=真 0327 语义**，Streams 可省；**捕获制**（中途加入原版会话世界）：地形已由无种子流决定→MCA 写枚举还原 `Streams[7]` long，RandomSeed 仍写记账值保结构合法。对照面边界=六件→0327 同 RandomSeed **格式通读而地形不同形**（噪声参数代际漂移）——schema 对照非地形对照；缺键分支=禁止（0327+ 工具/Indev 扩面读我方存档恒得合法结构）。
  - **升级路径风险面判决（用户点破）**：跨版本升级（六件归档→0327+ 读）时**归档未落盘区块（未探索/未缓存）由新版本 CPG 按 RandomSeed 生成**→存档边界撕裂（内侧六件地形/外侧 0327 地形，接缝悬崖断层——0227 无洞穴无矿 vs 0327 洞穴带宽=代际参数差）。**同版本重进零风险**（Streams 还原噪声逐位同，未落盘区块再生=旧会话一致）。撕裂=算法代际事实非格式缺陷；对照面语义收窄定稿：`RandomSeed`=schema 对照+**同版本**复现对照，不含跨版本地形连续性。缓解腿（记设计不承诺）：`MCA.Origin` 版本标记+0327+ 侧 agent 见标预警／升级前预生成过渡环带（边界外 N 圈强制生成落盘=接缝推入无人区）／定性「升级=拼接世界」生态接受。
  - **写闸**：y≤126（§21 光照冻结雷）；0227 Data/SkyLight/BlockLight=零占位保格式前向兼容；HeightMap 0227=agent 侧自算（游戏无字段）。
  - **活体验收协议草案**：注入 0327 格式目录→agent load→place 圆石→agent save→重进→getblock 回读闭环+World3 样本 codec 单测先行。
- **六件能力矩阵**：

| 腿 | 0227 | 0313 | 0316 | 0320/0321 | 0325 |
|---|---|---|---|---|---|
| LOAD 接缝 | map 塞 | q Proxy | q Proxy | q Proxy | u Proxy |
| Blocks 存/读 | ✓ | ✓ | ✓ | ✓ | ✓ |
| Data(meta) | 零占位 | ✓ | ✓ | ✓ | ✓ |
| Sky/BlockLight | 零占位 | ✓ | ✓ | ✓ | ✓ |
| HeightMap | agent 算 | ✓ | ✓ | ✓ | ✓ |
| TileEntities | 无 | 无 | 无 | ✓ k map | ✓ k map |
| Player NBT | agent schema（六件同） | ✓ | ✓ | ✓ | ✓ |
| time 回灌 | **不可（缺位）** | ✓ int j | ✓ | ✓ | ✓ int l |
| spawn 回灌 | ✓ float | ✓ | ✓ | ✓ | ✓ |
| 地形再生（状态表腿） | ✓ 可达（见②修订） | ✓ | ✓ | ✓ | ✓ |

- **转正影响**=无（六件仍留案=B5 schema 不兼容不变；本批=活体恢复线设计资产，非数据路线）。Indev 扩面（同架构回推 20100223 系）=后续批（用户判决）。活体窗未开（需用户批准）。
- run.ps1 免跑（纯取证+账批，零代码/表改动；工作区在途 Beta/Alpha 带改动=他线，不混提）。

## 23. mod 件旁证批：inf-20100227-saving-pre1 底座判决（2026-11-29，L-30+同日翻案，纯取证零代码）

> 用户指认 `.betacraft\versions\inf-20100227-saving-pre1.jar`（SHA1=`737d23fd005be3319f5c10d9c82f7d94b06b5c47`，520440B，221 class；同族=saving-beta1/beta2=社区迭代三件套）=「0227 体验+存盘」mod 件。证据=`%TEMP%\mcaut\exp\infearly\s1-*.txt`+`x0227s1/`+`x0327/`。
> **⚠️ 同日翻案**：本节初版误判为「0327 栈 port 进 0227」，用户追问「拿 0327 改的还是 0227 改的」后类表对账=**方向反**，全文重写如下。

- **底座判决=0327 件改 5 类**（非 0227 加存档）：221 class 中 **216 与 0327 原件逐字节全等**（类名共有 221/221 vs 0227 仅 211）；差异仅 5 类=`a.a.c.a`(CPG)/`a.a.c.a.c`(NoiseGeneratorOctaves)/`client.d`(Minecraft)/`client.c.m`/`client.g.a`——五类均**retromcp 真名重编译换体**（`generateNoise`/`noiseGen4/5/6` 真名泄漏=modder 自己的编译管线，其余 216 类=0327 原始短名二进制）。
- **换体内容=0227 地形反向移植进 0327**：mod CPG=**6 噪声实例**（0227 形制，0327 原件仅 4=b..e）+`sipush 13871`（0227 砖柱播种式）+`Math.random()`（0227 花草）+**无 0327 `341873128712L` 常量**+构造器**保留 `(World,long)` 签名但 long 参数弃用**（`new Random()` 无种子+噪声走 public `(I)V`）=伪装签名坐进 0327 World 接线（`v=new e.c(this,dir,new c.a(this,x))` 原件腿不动）。noise=0227 形（public (int)+private (Random,int)）。client.d 方法表 17=17 零 diff（仅字节细节）。
- **可用经验（反哺 §22 外挂路线，五条重写）**：
  1. **第三路线实物=0327 底座换生成器**：比「0227 加存盘栈」省一个数量级——只需重编译 5 类 vs 重建整套 ICPI/LOSG/Chunk/NBT/Entity 腿。mod 件=「0227 地形体验+0327 存盘栈」的社区实物先例，与 §22 外挂路线（六件原生地形+agent 读写）目标同、路线异。
  2. **seed 面反面教材（本批最硬旁证）**：mod 作者**连穿 seed 都没做**（long 弃用=0227 地形配 0327 存盘栈时 RandomSeed tag 对地形纯装饰）=0227 无种子噪声与 0327 存盘栈**原生兼容性零**。对照我方 §22：捕获制枚举 Streams/派生制真穿 seed=**「0227 地形+可复现」是 mod 件没做到的增量**，外挂路线若再加噪声替换腿（真播种重放）=同地形+确定性双全。
  3. **0227 地形装 0327 Chunk 格式实证**：mod CPG 产 `byte[32768]` 喂 0327 `Chunk(World,byte[],II)`+游戏自跑 `a()V`（generateHeightMap/光零填充）=§22「0227 Blocks 直装、Data/光零占位」判决的实物同款（mod 里=游戏原生做，我方外挂里=Chunk 构造器原生做，同一腿）。
  4. **0327 栈组件全原生**：Entity NBT 四腿/TE 层级/ICPI `a(Z)V saveAll`/`NibbleArray(byte[])` 构造器/`client.c.j` GuiSelectWorld(SizeOnDisk)——**皆 0327 自带非 mod 回补**（初版「回补清单」撤销）；§22③「六件 Entity 零 NBT 腿」判决对象=0227 原件，不受影响。
  5. **映射纪律（机制改写）**：mod 件映射=**0327 映射**（216 类全等）+5 真名类——「§20 六腿表（0227 原件字母）对 saving-* 不适用」结论维持，但根因=**底座是 0327** 而非「撞字母」；saving-* 严禁混入正作活体、测 mod 件用 0327 锚表（同 §20 -1545 还原品纪律）。
- **白捡**：0327 原件 CPG 仅 4 噪声实例（b..e）+真名在 mod 侧——六件↔0327 噪声实例数 6/7→4 的代际差实锤（§22② 派生制流数按件钉，勿按 0327 数）。
- **三件套演化链（收口批，beta1/beta2 同套对账）**：`saving-beta1.jar`（SHA1=`158b0e67…`，526300B）/`saving-beta2.jar`（SHA1=`451ef52f…`，515107B），221 类=**三件全 0327 底座**（beta1 差异 8 类／beta2 差异 **2 类**／pre1 差异 5 类），三件 CPG 地形指纹**全同**（0227 体：6 噪声+13871+Math.random+无种子，`(World,long)` 弃用 long）。演化=换体集收放：**pre1**（地形+GuiIngame+EntityPlayerSP 5 类）→**beta1**（最广：+World `a.a.f` 回补 0227 天色三 static `getSkyColor/getCloudColor/getFogColor`（真名再泄漏）+`client.d.a.onRespawn`+EntityPlayer/渲染器内部改动）→**beta2**（终态最窄：仅 CPG+noise 两类，外围全回滚 0327 原生）。pre1↔beta2 CPG 成员表全同（字节差=内部微调不追）。
- **演化判决**：modder 试过把时代保真扩到天色/菜单/玩家面（beta1），最终**只让地形换体活下来**（beta2）——0327 骨架上维持外围时代面不划算/不稳定。旁证=「六件全时代保真+存盘」至今无人做成，外挂路线生态位空白确认。实用腿：若只要「可存盘的 0227 地形世界」，**beta2=现成件**（等外挂活体批之前可直接用）；要真 0227 时代（无光/无 TE/原版怪/GUI）仍只我方路线。
- 未验腿：三件可运行性（未活体）；pre1 的 `client.c.m`/`client.g.a` 改动内容（低价值不追）。
- run.ps1 免跑（纯取证账批）。

## 24. GUI 存盘劫持腿批（2026-11-29，L-31，纯取证零代码）

> 用户问「能否劫持 Save file... 按钮/反射那五个自 Indev 失效的存档位（非指令方法）」。树证=0313 `GuiIngameMenu/GuiSaveLevel/PlayerLoader` 全文+六件 jar 常量池对账（`s13-ll.txt`）。

- **实存判决（六件全绿）**：pause 菜单=`client.c.b`（GuiIngameMenu）六件常量池恒含 `Save level../Load level../Generate new level/Back to game` 全文案 → `c.o`（GuiSaveLevel extends `c.e` GuiLoadLevel）=**Indev 五槽位原封**（initGui 后 controlList[0..4]=五槽+`[5]`="Save file..." AWT FileDialog）→ `openLevel(File)` → `client.f`（PlayerLoader extends `a.a.a`=LevelLoader）`.load()`。**0327 反而零命中**（Notch 做新存盘时整套删除）=六件专属劫持面。
- **死因=活体 no-op 空壳非缺类**：`a.a.a.a()V` 全文=「Saving level/Preparing level..」两进度文案+`new NBTTagCompound` 即弃 return——类链全在、点了不崩、**唯一痕迹=FileDialog 选中路径留 0 字节空文件**（GuiSaveLevel 自开 FileOutputStream 即关）。session==null 才禁按钮（CLI 启动有 session=天然可点）。
- **五槽真相+第二死点（同日深查批，用户点破名称页价值后树+jar 双验）**：
  1. **五槽=Indev 中央服务器槽非本地**：`c.e`（GuiLoadLevel）implements Runnable，`initGui` 起线程 GET `http://<minecraftUri>/listmaps.jsp?user=<session>` 分号切 5 名喂 `setLevels`（按钮 0-4 显隐+文案全由它控）。**服务器已死**→catch→`finished=true`→按钮 0-4 **永 hidden**→正常 UI 走不到命名页。六件 jar 常量池 `listmaps.jsp`/`Failed to load levels`/`.mclevel`+`c.p` "Enter level name" 全命中。
  2. **命名页 `c.p`（GuiNameLevel）独立第二死点**：「Save」id==0=`this.name.trim()` **返回值丢弃 dead 语句**+关屏——与 LevelLoader 空壳各死各的。但 UI 全活：64 字符白名单输入（含空格冒号星号等）+闪烁光标+Save 需 trim>1。
  3. **save/load 屏不对称安全**：`c.e.openLevel(File)` **load 腿=`mc.setLevel(null)`=崩溃雷**（GuiLoadLevel「Load level..」勿碰）；`c.o` 覆写版=FileOutputStream+空壳 load=安全。用户判决：**"Save file..." 弃用**（单文件语义≠0327 `saves/<name>/` 目录制）。
- **劫持腿 v3 定稿（c.p 全废，劫持点=c.o/c.e 本屏）**：随 FIXED NAME 判决，`c.p` GuiNameLevel **彻底退出**（唯一消费者=c.o.openLevel(int)，一并钩掉；归档命名走 agent CLI 不占 UI）。v3 形态：
  1. **五槽 UI 复活为固定名选择器**：`setLevels(String[])` 假数据腿喂固定名探测结果（`["World1","World2","-","-","-"]`，"-"=enabled false，显隐/文案/可点一次到位；原网络线程跨线程摸按钮的竞态我方改在 `updateScreen` 游戏线程内喂）。
  2. **save 屏**：钩 `c.o.openLevel(int)`→写 `saves/WorldN/`（Origin 冲突=预警不覆盖）；**load 屏**：钩 `c.e.openLevel(int)`→换 provider 读 WorldN（基类原实现=关屏回焦点，无害）。
  3. **button[5] 双 "file" 腿隐藏**（`visible=false` 反射可做）：FileDialog 语义按用户判决弃用，load 侧 `setLevel(null)` 雷连带拆除；EDT 问题全链消失。初版 A/B 腿与二版 c.p 反射直开腿一并作废。
- **session 守卫判决（用户问「是否只取决于 user」——是）**：Save/Load 两按钮禁用**单条件=`mc.session==null`**，双处守卫（initGui 置灰+actionPerformed 短路）——六件树全同（0227/0313/0316/0320/0321/0325）+0227 jar 字节码复核（`ifnonnull 240`/`ifnull 108`）。含义：launcher 带 username 启动→天然可点零绕闸；裸启动=灰+短路（劫持钩本身即绕闸）。**附带翻案**：`src-minecraft-infdev-20100321` 树**存在**（§20「0321 树有无待查」结案=有，六件树全齐）。
- **写档进度屏判决（用户点破 "Writing..." 相位，四查）**：①串史=Classic 0.31-2010012x~Indev 全系 `LevelLoader.save()` 活体 `guiLoading.displayLoadingString("Writing..")`；**Infdev 六件串零命中**（随存盘方法掏空死掉，LevelLoader 只剩 "Saving level"/"Preparing level.." 两串）。②**渲染器全活**=`client.a`（LoadingScreenRenderer）**七件恒定字母**（含 0327；dirt.png 特征扫描+0313 tiny `f Lnet/minecraft/client/a;`=loadingScreen 字段互证），`displayProgressMessage(String)` 设 title+复位 2D 投影、`displayLoadingString(String)`=dirt 底+双行字+`Display.update()` 同步自绘——**串死机制活，agent 运行时传任意文案不受常量池限制**。③**v3 补正（用户「不应卡在 GuiSaveLevel」成立）**：槽点击→关屏回游戏（基类原语义）→save 执行期刷进度屏（title=`a("Saving level")`）。**实例零构造（用户追答确认）**：`loadingScreen`=Minecraft 字段初始化器直建（0313 树 L81，六件全在）反射直取；串由 agent 侧常量池作运行时实参传入（目标类常量池存废无关；从零 `new client.a(mc)` 亦可——public `(Minecraft)V`——但多余）。④**节奏修正（同问逼出）**：`displayLoadingString`=立即模式（dirt+字+`Display.update()`），多 tick 分批会被 tick 间游戏渲染盖屏=闪烁→**时代保真解法=单次 drain 内跑完 save 循环、每 N 区块调一次**（Indev 原生=存盘阻塞循环内刷，期间无渲染屏常驻）；多 tick 分批需压渲染反不保真，弃。
- **0327 进度屏对照（用户问「考虑 0327 的进度条和文案」，五查）**：0327 `client.a`=同类升级**带真条**——`setTitle`/`setText`/**`setProgress(int)`**（灰轨+绿填 100px，树 L90-107；本类另混有 NbtIo 静态 read/write=retromcp 合并名 artifact，pre1 分析 `client.a.a(InputStream)` 即此）；六件版**无 setProgress**（纯两行字）。**原生调用点仅 load 侧**=`Minecraft.changeWorld1`（title="Loading level"、text="Loading chunks"、条=(i+256)*100/512 预热循环）——**0327 save=静默无屏**（退出 saveAll 纯阻塞）。采择判决（**六查修正**，详见下条时代图）：**0327 侧 save 保真形制=静默**（初版「原生三腿配条=非穿越」判词作废——bar-for-save 是 0624 语义，Notch 0327 的静默 save 没有错）；**六件侧** Writing 文字屏=Indev 形制回魂（GUI 本就是 Indev 遗留物，语义自洽），可选升级腿=agent 复刻 8 线条绘制（Tessellator/GL11/fontRenderer 全公开时代基元，零改游戏类）——记可行性不承诺。
- **Progress 条谱系（七查，用户点破「条 Classic 就有但高度依赖 LevelGenerator」——树证全中）**：
  1. **Classic 0.30**：`LevelLoaderListener.setLoadingProgress(int)` 条已成形（灰轨 8421504+绿填 8454016+100px，与 0327 版几何全同），驱动=生成线程回调（Minecraft L1333 integrated client 线程）。
  2. **Indev 0223**：`IProgressUpdate`=**三腿**（displayProgressMessage/displayLoadingString/**setLoadingProgress(int)** public 在位）；条驱动=**`LevelGenerator` L663（genLayer 进度）唯一**——`EntityRenderer` L216-326 那串 `setLoadingProgress` 复核=**等距大截图流程假阳性**（"Grabbing large screenshot"→"Rendering"→"Saving as *.png"，`mc_map_N.png`=Notch 宣传渲染图管线直系）；**存盘 `displayLoadingString`→`setLoadingProgress(-1)`=无条**——**条=Generate 专属，Save/Load 皆无条**。
  3. **六件**：条腿**整条删除**（`IProgressUpdate` 降两腿、`client.a` 两方法）——与懒生成无预热循环自洽（驱动方没了）。**修正我此前「条=后代功能」误语**：条是**祖传功能**，六件是丢失方。
  4. **0327**：条还魂=`setProgress(int)`，驱动=`changeWorld1` 加载扫描；save 仍静默。⑤**0624**：save 借屏但**纯字无条**（八查修正，见下表）。
  **A/B 判决定稿**：六件 **save=文字无条（A）=时代正确**非仅图快——Indev 存盘本无条，条从未属于 save 侧直到 0624；六件 **load 侧（我方 provider 换入读块循环）配条=时代合法**（Indev 加载扫块/0327 changeWorld1 皆条驱动位），但渲染腿缺→复刻成本不变（逐件字母），记可行性腿挂 load 相位不挂 save。
- **进度 UX 三时代图（六查，用户判决+树证吻合）**：
  1. **0227-0325**：Generate new level 屏（GuiNewLevel）→"Create!"→**马上进世界**——无进度屏（`client.a` 无 setProgress、无预热循环，地形懒生成本就秒进）。
  2. **0327**：空槽点击→先进 **Generate Level 进度条屏**（`changeWorld1("Loading level")`+"Loading chunks"+条，512 扫描预热）→世界；**save=静默退标题**（无 Save Level 进度屏——那是 0624 的事）。
  3. **0624**：**"Save and quit to title" 复用 Generate Level 屏**=存盘进度**屏**自此才有（八查修正：进度**条**仍未上 save——`World.saveWorld` 走 `displayLoadingString("Saving chunks")`=-1 纯字）。
  我方通道对齐：六件 save 屏=Indev Writing 文字形制（非 0327 非 0624）；0327 活体 save op=静默；0624 件活体=原生复用 Generate Level 屏（该件本就有）。
- **三动词×条 八查总表（用户歧义澄清+树证）**：
  | 代 | Generate | Load | Save |
  |---|---|---|---|
  | Classic 0.30 | **条**（生成线程回调） | 无条 | 无条（Writing..） |
  | Indev 0223 | **条**（LevelGenerator 唯一，截图假阳性已剔） | 无条 | 无条（Writing..） |
  | 六件 | 无条（Create! 即进，条腿已删） | —（无存档） | —（无存档） |
  | 0327 | **条**（空槽=load-or-create 同走 changeWorld1，Generate/Load 一屏同条） | 同左（复用） | **静默无屏** |
  | 0624 | **条**（Minecraft L915 961 预热） | **条**（LOSG L176 加载循环） | **借屏不借条**（"Saving chunks" 纯字，saveWorld 自驱 IProgressUpdate） |
  语义=条始终未过 save 侧，直到用户所指的更后代际；0327 起 Generate/Load 因懒生成融合为一屏，0624 起三动词共屏（条二缺一）。**我方六件通道对齐结论**：save=Writing 纯字（Indev 形制，与 0624 save 同规）；load 配条=时代合法位（0327/0624 皆然）走复刻腿。
- **条腿终审（九查，用户问「值不值得/还是维持 Indev 复用线」——不值得，维持 Indev 复用线）**：①量级=我方 load/save 皆读/写缓存区块集（GZIP NBT，**1-3 秒级**），条为 Indev 数十秒 genLayer 而设，秒级操作里=绿线残影，文字都嫌多；当年 Indev 存盘（单文件）也正因秒级而纯字无条——量级与形制自洽。②时代=条在六件本身不存在（腿被删），复刻条=agent 手绘六件从未有过的像素，破坏「只用引擎自己的画布」线；Writing 屏全程 `client.a` 自绘。③成本修正不翻盘：六件树全齐（含 0321），tiny 反查 Tessellator 字母=机械活成本低——但低成本≠有收益。④**架构账（用户补，最根本）**：条历史上永挂在一个"知道总量的引擎循环"上（Classic/Indev=genLayer 总层、0327=changeWorld1 512 定程、0624=961 预热/LOSG chunkMap 定数），六件=**纯懒生成无总量无循环无进度状态可订阅**——硬补的条只能挂 agent 自身记账（Proxy map/文件数）=「agent 进度条借引擎壳」，非任何历史 bar 的用法；条在六件不是"缺"，是**无宿主**。**挂起条件（记不承诺）**：出现 >5s 相位（预生成环带/超大归档/Indev 扩面全存——注意三者皆 agent 定数循环，届时条有合法宿主）再启用条腿。
- **条无宿主机制·十查（2026-11-29，用户「最后看一眼六件懒生成跟 0327 差在哪以至于无法追踪状态」——树证闭环）**：①**六件生成=渲染副产品，全链无定界**——`RenderGlobal` 相机移动扫描标 `WorldRenderer.needsUpdate` 入 `worldRenderersToUpdate` 队列（0325 树 L186-204/L299-312）→`updateRenderers` 按距玩家排序消费（距离²>2500 且 i4>2 即 return，L596-612）→`WorldRenderer.updateRenderer()` 重建显示列表顺路读块 `getBlockId→provideChunk` 现场生成（L105-107 `++chunksUpdated`）；队列总量=f(玩家移动轨迹)、无限世界=永不完成、无起止事件无分母——唯一进度态=`chunksUpdated` 累计计数（F3 debug），可数不可化百分比。②**六件原生文字屏宿主亦掏空壳**：`LevelLoader.load()`=两串（"Saving level"/"Preparing level.."）+`new NBTTagCompound()` 空转（L14-24）、`GuiSaveLevel.openLevel(File)`=空 `FileOutputStream` 开即关（L37-39）——`IProgressUpdate` 两腿在位而调用侧循环已死；六件 `Minecraft.java` loadingScreen 除字段初始化器（L79）外**零调用点**=Create! 即进世界实锤。③**0327 差=给懒生成套定界箍，非追踪懒生成**：游玩期懒链同款（`ChunkProviderLoadOrGenerate` 同构），入口 `changeWorld1`（Minecraft L833-847）外圈 33 步 `i5=-256..256 step16`+`setProgress((i5+256)*100/512)`+内圈 33×33=1089 块强制 `getBlockId`——分母编译期写死、单调、有终点。**结论**：条宿主必要条件=「有界阶段」，六件处处无有界阶段（生成无预热箍、存盘掏空壳）=九查④架构账机制层坐实；我方 load 复刻腿的合法形态=agent 自套定界环带（即挂起条件三相位之一），非订阅六件引擎状态（无可订阅物）。
- **0624 条宿主末层·十一查（2026-11-29，用户「对 0624 再一层差异比较再收口」——树证，八查表两笔误归属翻案+九查④定性修正）**：①**save=借屏且借条（翻案「借屏不借条」）**——"Save and quit to title"→`changeWorld1(null)`→`changeWorld`（Minecraft L863-865）对旧世界 `saveWorldIndirectly(loadingScreen)`→`saveWorld(true,ipu)`（World L204-238）：`displayProgressMessage()` 开屏→level.dat 写段（纯字）→`displayLoadingString("Saving chunks")`（条=-1 初始复位）→**`chunkProvider.saveChunks(z,ipu)` 条真在走**（LOSG L145-188：ipu≠null 先全扫 chunkMap 数 `needsSaving()` 得分母 i4，二扫逐块存、每 10 块 `setLoadingProgress(i5*100/i4)`）——**0624=条首次上 save 侧，且分母=运行时预数**（宿主第三形：Classic/Indev genLayer=编译期总层、0327 changeWorld1=编译期常数 512、0624 save=预数脏块集）。②**Load 条归属修正**——八查表记「Load=LOSG L176 加载循环」实为 `saveChunks` 内腿；0624 load 条真宿主=**preloadWorld 961 箍**（Minecraft L900-932：`changeWorld(World,String)` 新建 "Generating level"/载入 "Loading level" 同调 L852-856，±240 step16=31×31=961 强制 getBlockId，条=`i6++*100/961` **逐块粒度**+`while(updatingLighting())` 光排空；既有世界同环=读盘），Generate/Load 融合一屏一箍同分母（0327 判决延续强化）；respawn（L977）同走。③**条自带 20ms 节流**（LSR L72 `j2-systemTime>=20L` 重绘上限）——原生条在秒级操作同样只几帧，九查①残影论据成立但性质=纯量级非形制。④**九查④定性修正**：「硬补条只能挂 agent 自身记账=借引擎壳、非任何历史 bar 用法」**翻案**——0624 saveChunks 正是"自数工作量→喂条"直系先例，我方 agent drain 预数条形制=**0624 save 语义（时代合法）**，计数主体由引擎换 agent 而已；终审**不翻**（不值得+维持 Indev 复用线），理由收敛为量级单维；>5s 挂起条件不变，届时条腿复活形制钉死=**预数制（0624 语义）非常数分母制**。⑤三时代图第 3 条措辞随修：0624=三动词共屏且**条三居其二**（Generate/Load=961 箍、Save=预数箍；"Simulating world" 2000 tick 段与 level.dat 写段 Notch 亦只字不条）——**条随有界循环、字随无界/计数未知段**这条规律 Classic→0624 全谱系成立，与九查④「条=有界阶段宿主」架构账完全自洽：六件非例外，是"处处无有界阶段"的缺席方。
- **价值定位（v3 改）**：GUI 触发面=独立于命令通道的第四通道，与 §22 共用落盘核心；五槽死 UI 经 setLevels 假数据复活为**时代原生（Indev 形制）的 World1-5 选择屏**——比 0327 原生 GuiSelectWorld 还早一代的视觉；命名页 UX 随判决让位确定性。ops 面零新增。
- **LOAD 侧判决（用户点破：五槽 folder 驱动 < FIXED NAME）**：0327 原生 `GuiSelectWorld`=`"World"+(i+1)` 硬循环+存在性=`getWorldNBTTag!=null`（名→路径确定性，零枚举零污染）。我方 load 侧若按 folder 枚举喂 setLevels 有三硬伤：①共享 saves 目录（.attic 实例里 0327 活体件 World2/World3 等同目录）必捞**他生态世界**——level.dat 过滤不够（0327 件也有 level.dat）；②时代 UI 五槽无滚动，>5 溢出无解；③自定义名→目录清洗不可逆（显示名需另存 MCA.Title 回环）。**定稿=load 侧采 FIXED NAME**：槽=`World1-5`（0327 语义），占用判定链=level.dat 可读+`MCA.Origin`（==本代→正常；==他代→撕裂预警；无 Origin=0327 原生件→可读+撕裂预警；**冲突永不覆盖**，新会话分配只取空槽或 Origin==本代槽）。命名页自定义名**降级=归档/导出命名腿**（agent CLI 复制 `saves/WorldN`→`saves/<名>/` 或 zip）+可选 MCA.Title 装饰；save 劫持腿按 v3 判决收进 c.o 本屏（c.p 全废，见上）。五槽按钮文案="World N"+存在态（setLevels 假数据腿不变，数据源=固定名探测）。
- run.ps1 免跑（纯取证账批）。

## 25. 六件 entity 恢复腿 jar 实锤批（2026-11-29，L-32，用户「构造器需 javap 核，可读树有 patch」——六件实 jar javap -p -s/-c 全量转储 %TEMP%\mcaut\exp\infearly\sig-<ver>.txt，树判三处修正）

- **树高估实锤（用户点破）**：retromcp 树 `EntityPig(World)` 等叶类构造器**在 0227/0313 实 jar 中不存在**——NMS 剥未引用成员，叶 mob 构造器整体被砍（类本身存活=RenderManager 构造期引用）。树=语义参考，在位性一律以 jar javap 为准（纪律重申）。
- **六件恒定在位腿（javap 全中）**：Entity 基类=`a.c.b`（public `(World)V`；**onUpdate 字母非恒定——同日修正三翻正：0227/0313/0316=`a_()`、0320/0321/0325=`b_()`，`j()` 六件恒=**setEntityDead** 置位器（`t=true;return`，与 World `public static b(Entity)V` 同腿）——初判「onUpdate=j()V 恒定」系 sig 候选表误读，**agent 若照调 j()=进世界即杀**）；EntityLiving=`a.c.e`／EntityMob=`a.c.c`／EntityCreature=`a.c.a.e`／EntityAnimal=`a.c.b.a`（abstract）／EntityPlayer=`a.c.e.a`——**五级基类 `(World)V` public 六件全在位**（0227/0313 亦可 new 通用 mob=RenderManager 超类回退渲染 biped）；EntityItem/TNT/Arrow/particle（`client.f.*`）构造器六件全在位（游戏自 spawn 路径存活——**0227 掉落物除外，见修正三**）；**RenderManager=`client.a.a.i` 六件恒定字母**（`public static a` 单例+private Map+0316+ 增 public static double b/c/d=renderPos）；EntityMap 查询腿 `a(Entity,AABB)` 在位。
- **断代表（六件）**：
  | 腿 | 0227 | 0313 | 0316/0320/0321/0325 |
  |---|---|---|---|
  | 叶 mob `(World)V`（pig/sheep `a.c.b.b/c`+怪物 `a.c.a.b/c/d/f` 六叶） | **零命中（被剥）** | **零命中（被剥）** | **在位** |
  | **Giant `a.c.a.a`**（super=`a.c.a.e`，六件层级恒定） | **缺席** | **缺席** | **缺席——0227~0414 全程断代（用户点破，同日修正二），0415+ 才回归（§19 七叶全存起点）；六件 spawn giant=GIANT_CTOR 合成腿必走** |
  | EntityMap | `a.a.h`（public `(III)V`+public int a/b/c+**public List[] d 网格**） | `a.a.g`（同形） | 类不存在（loadedEntityList 取代） |
  | spawnEntityInWorld | ❌ | ❌ | **`public final a(Entity)V` 四件全中**（0325 另 `public static b(Entity)V`） |
  | 引擎 tick 循环 | ❌（仅玩家单腿 `a_()`，全 jar 无实体循环=同日修正三） | ❌（同形） | **✅**（0316=`a_()`、0320+=`b_()` 循环位在 World tick） |
  | renderEntities（`client.a.b.a(Vec3D,Frustrum,F)V`） | **腿活源死**（方法体无闸+调用点 `client.a.d` 实锤，但 entityGrid 全树零写入=恒空，见下同日修正） | **字节码死闸**（`getfield entityMap;ifnonnull→return`，第二 ifnonnull 恒不可达=树 `==null&&!=null` 的编译形） | **活**（扫 getLoadedEntityList） |
- **方案判决（0227~0313 entity 恢复=用户问「构造器、渲染器、实体 Map 均砍用哪个」——修正：砍的只有 0227/0313 的叶构造器+插入 API+tick 驱动+0313 渲染闸，渲染器与基类构造器全存活）**：
  1. **0316+ 四件=A 档纯反射**：`new EntityPig(world)`→`world.a(Entity)V`→引擎自 tick 自渲染，零注入；ops=spawn/list/despawn/tp。**例外=Giant（同日修正二）：六件全缺构造器，A 档四件的 giant spawn 亦需 GIANT_CTOR 合成腿（唯一注入例外，非纯反射）**。
  2. **0227/0313=B 档三腿**：①插入=**EntityMap.d 网格直塞**（public List[]，槽变换=EntityMapSlot 世界坐标>>3 的 32³ 网格）；②tick=agent RUN_TICK 钩内调 **`entity.a_()V`**（onUpdate 0227/0313 实测定位；**绝非 j()=setEntityDead**，物理/重力走引擎继承腿；注：0227 EntityMob **无 a_ 覆写**=agent tick 只得物理体无 AI 游荡，AI 面另查 EntityLiving 覆写）；③渲染=**0227 管道活但源死**（下同日修正：renderEntities 方法体无闸+调用点活，但 entityGrid 全树零写入=运行期恒空、玩家亦不入格→原生啥都不渲染含玩家本体；**agent 网格直塞=首个写入方，渲染链即恢复可见**——无需任何注入）；**0313 源死+闸死双死**（即便入格仍被 ifnonnull→return 拦），开闸=可选 ASM 腿（删两 ifnonnull）记不承诺。
  3. **叶 mob 构造器复原=GIANT_CTOR 先例主方案**（§18 运行时补构造器在案）：合成 `(World)V`=`invokespecial EntityAnimal/EntityCreature.<init>(World)V` 单行委托（基类构造器全在位）+agent 侧 width/height/heartsLife 手置；备选=`Unsafe.allocateInstance`（跳全部构造逻辑=初始化腿更多，降兜底）。**范围随同日修正二扩大：0316+ 四件免补仅对六叶成立，Giant 腿六件全需合成**（0227~0414 全程缺席系混淆管线剥叶构造器的**持久案例**非 0227/0313 断代特例）；合成体只 super 委托，**Infdev 巨人血量 h=200 必须 agent 手置**（§19 活体量化锚：合成体 h=20 vs 原生 0415 h=200，差值=被剥构造器内容）。
  4. **EntityList 注册表不复原**（name↔class 映射 agent 自持，引擎侧直 new）；Entity NBT 腿六件零命中重申（§22③），持久化=agent schema。
- **§25 同日修正（用户点破「0227 我记得也是不渲染的，玩家本身就没渲染出来」——树全引用复核坐实）**：0227 `entityGrid` 全部引用=EntityMap 构造（L36/41 建空列表）+查询腿（L69）+渲染扫描（RenderGlobal L193）三处，**零 add 腿**；玩家走 `World.playerEntity` 独立字段从不入格；第一人称的手/物品=ItemRenderer 独立腿不经实体渲染。→ 原生 0227 **零实体可见（含玩家本体，F5 第三人称=空景）**，初判「0227 原生可见」作废改「腿活源死」。**对方案净影响=正向**：渲染链完整（无闸、每帧扫格、RenderManager 全注册），agent 网格直塞后即为首个也是唯一写入方=**零注入拿可见实体**——0227 与 0313 的差别从「可见/不可见」修正为「只需补源/源闸双补」，B 档难度排序不变。
- **§25 同日修正二（用户点破「0227~0414 Giant 构造器一直缺席，这里你没查」——六件 sig 转储复核坐实）**：初判「0316+ 十二类全在位」=**数错对象**——0316+ 命中 12 条 `(World)V` 中 a.c.a 组仅 **b/c/d/e/f 五条**，**`a.c.a.a`（Giant）六件零命中**（0227/0313 全组零、0316+ 独缺 a.a），与 §18（0413/0414 GIANT_CTOR 合成）/§19（0415 起七叶全存直通）案底连成**七段一致曲线：Giant 构造器 0227~0414 全程缺席、0415+ 回归**。教训=「N 条命中」≠「N 类全存」，叶类断代必须**逐字母点名**（Giant 恰是混淆管线持久剥离首例——pig/sheep 构造器 0316 回归而 giant 多留 4 代）。方案影响=giant spawn 在六件**无条件走 GIANT_CTOR 合成腿**（非 0227/0313 专属 B 档腿），A 档四件亦然；h=200 手置腿随 §19 对照锚钉死。
- **§25 同日修正三（用户两问：「0227 生成 mob 基类不动不渲染，质疑缺实体 tick」+「掉落物不生成是否 Entity 侧缺席」——0227/0316/0325 全量 `javap -c` 转储 code-20100227/0316/0325.txt 实证）**：①**实体 tick 缺席坐实**：0227 全 jar `a/c/b.a_:()V`（onUpdate）调用位**仅 World 玩家单腿 1 处**（`a.a.e` 内 offset 117，无循环）、0313 同形——**无 loadedEntityList、无网格遍历、无任何实体循环 tick**=mob 造出来永不动（连重力/物理都不走，因物理腿在 onUpdate 内）；0316+ 才有循环位（0316 `World.a()@77`）。②**onUpdate 字母断代翻案（高危）**：0227/0313/0316=`a_()`、0320/0321/0325=`b_()`（0320 边界漂移），而 **`j()` 六件恒=setEntityDead 置位器**（`t=true;return`，与 World `public static b(Entity)V` 同腿）——§25 初判「onUpdate=j()V 恒定」作废，**B 档 tick 腿照 j() 写=进世界即杀实体**，方案判决②已随修。③**掉落物=构造即弃化石（用户假设证实）**：0227 EntityItem 构造器 `(World,DDD,ItemStack)` 在位、六处构造点全存活（Block 基类 `a.a.b.x` 掉落腿/Entity 基类 dropItem/EntityPlayer/EntityPainting/Item `a.b.n`/Block 叶 `a.a.b.f`），但构造+`putfield N=10`（pickupDelay）后**无任何插入调用**=dead store 即弃（0227 `a.c.b` dropItem 甚至 areturn 返回弃置实体）——**不是 EntityItem 类被砍，是 World 插入 API 被剥致调用方被 NMS 平铺成死存储**；0316 对照坐实：同构造点+`putfield N` 后接 **`World.a:(Lnet/minecraft/a/c/b;)V`**（spawnEntityInWorld）=链全。④**ops 推论**：0227 掉落物恢复=零注入可达（agent 构造 EntityItem+网格直塞+`a_()` tick=Notch 原腿复活，构造即弃化石=原生意图铁证）；0227 mob AI 面另查（EntityMob 无 a_ 覆写，EntityLiving 覆写在否未核=实现批定点）。
- **§25 同日修正四（字母对调，随 §26 活体+mod 实证）**：六件+0316+ 层级链=`Entity(a.c.b)←Living(a.c.e)←**Creature(a.c.c)**←**Mob(a.c.a.e)**←叶{giant a.c.a.a/zombie/skeleton/creeper/spider a.c.a.b/c/d/f}+Animal(a.c.b.a)←{pig b.c/sheep b.b}`——§25 初判「EntityMob=a.c.c/EntityCreature=a.c.a.e」**两字母对调作废**（0327 活体 kind=mob 生成 a.c.c=可见且不主动攻击=EntityCreature 行为坐实；表 mobBase 备注「a.c.c=EntityCreature」原本正确）。受影响判决复核：五级基类构造器在位/EntityMap 网格/渲染字母结论**均不受字母语义影响**（类字母本身无误，仅命名标签互换）；掉落物/tick/持久化判决不变。
- **优先级判决（用户问「恢复+ops 可执行面先做哪个」）**：**第一批=A 档 entity ops 批（0316+ 四件，纯反射零注入）∥ codec 单测（离线，save 线门）**并行——entity 档=现 ops 面最大缺口（L-28 六件 entity≈0）且与既有活体窗同窗可验；**B 档 save 注入主线随后**（差异化生态位主干，§23 判决不变）；**0227/0313 entity B 档（网格直塞+补构造器）=第三档**（收益仅 2/6 件、0313 无渲染、且基类 mob 腿已能兜 A 档演示面）。转正影响=无（六件留案不变，本批=恢复线取证+设计）。
- run.ps1 免跑（纯取证账批，零代码零表改动）。

## §26 EntityMob 不可见时代判决（2026-11-30，L-33，用户 mod+活体+jar 三方互证）

- **问题**：用户观察「裸 EntityMob 基类不渲染一直到 0420、0607 恢复（可移动可攻击）」——姊妹仓首轮方向错（查了叶类/渲染器层），用户自制 mod 定靶+0327 活体收口。
- **用户 mod 定靶**（`%APPDATA%\.betacraft\versions\inf-20100316-hidden.jar`，MD5 全量 diff 原 0316=仅 3 类改动）：`a.c.d.a`（EntityArrow）调试列**新增两个生成项** `a.c.a.a`+`a.c.a.e`（@996/@1015 new+invokespecial，@1060 `World.a(Entity)V` 插入——原调试列只有 6 叶类）；`a.c.a.a` 被补了原 jar 不存在的 public `(World)V` 构造器（giant 持久缺席再证）；`a.c.a.e` 方法表签名未变（体内改）。→ 不渲染实体=**`a.c.a.e`=EntityMob**（修正四后的正确语义）。
- **0327 活体对照**（agent 通道 z1-z6 批，World3）：`spawn kind=mob`（表值=a.c.c）→ `Mob@87.5[h=10]` 在册+**用户目视可见、不主动攻击**=EntityCreature 行为=修正四坐实；`kind=pig` 对照可见。a.c.a.e 表内无 kind（agent 从未生成过真 Mob 基类=本现象此前不在我方复现面内）。
- **机制判决（锅=Notch 查找表设计盲区，非 NMS 非渲染闸）**：`client.a.a.i` entityRenderMap 14 项=叶类+Living+Entity+Painting+Item/TNT/Arrow，**Mob(a.c.a.e)与 Creature(a.c.c)五件（0316/0327/0413/0415/0420）均不注册**（0607 亦不注册）；`getEntityRenderObject` 回退深度逐件 javap：**0316~0420=一层即止**（exact→`getSuperclass` 一次→null）→ Mob→Creature 未注册=**null→renderEntities 判 null 静默跳过=不可见但全活**（在册/tick/AI/碰撞/音效全在）；**0607=递归**（`invokespecial a:(Class)` 自调用@29，逐级爬到 Living 命中）→ Mob 经 Creature→Living=RenderLiving(biped) **可见=「0607 恢复」真凶**。vanilla 从不裸生成 Mob 基类，一层回退 bug 从未暴露，0607 递归化系顺带覆盖。
- **时代范围**：0227/0313=Mob 三重死（构造器被剥+无插入 API+无 tick，不可见性无从观察）；0316~0420=Mob 可造可 tick 可攻击但**不可见**（用户观察段）；0607+=递归回退覆盖=可见。叶 mob 全程不受影响（直注册）。
- **ops 影响**：①spawn kind 语义修正——现表 `"mob"`=Creature（可见），若要 Mob 基类 kind 应指 `a.c.a.e`，且**时代保真=0316~0420 生成后不可见属正确行为**（还原历史现象，非缺陷；可见性增强=注入注册腿，记不承诺）；②§25 方案全链复核：A 档四件演示面用叶类+Creature 不受影响；③giant 持久缺席案底+1（0316 mod 需补构造器=用户实证）。
- 证据：`%TEMP%\mcaut\jardiff\{m,o}\`（mod/原 jar 解包）、code-2010{0316,0327,0413,0415,0420,0607}.txt（回退深度逐件）、活体 outbox z1-z6（`%APPDATA%\.attic\mca\`）。转正影响=无。
- **§26 同日补记（用户「EntityMonster 才是真正的 Mob」之辨+「0413/14 Creature 构造器查缺」）**：①**Monster=同层改名非新类**——树链三时代 `Living←Creature←Mob(0227~0316)→Monster(0327~0420)→Mob(0607+)`，混淆字母 `a.c.a.e` 一层到底（retromcp 改名波，同批 EntityTNTPrimed↔EntityTNT、EntityGiantZombie↔EntityGiant=§10/§11 MOB_SIMPLE_ALT 案底）；「0607 恢复」命名面与渲染面（递归回退）巧合同批，判决仍=查找腿。②**`a.c.a.a`=Giant 非 Monster**（叶类，树 0316 `EntityGiantZombie extends EntityMob`/0327 `EntityGiant extends EntityMonster` 双对榫 jar `a.a extends a.e`+§18 活体巨型实证）——用户 mod 补 a.a 构造器=补 Giant（持久缺席案底+1 维持）。③**0413/0414 构造器核**：a.c.c(Creature) 与 a.c.a.e(Mob/Monster) public `(World a.a.g)V` **均在位**（EntityLiving 字母已漂 a.c.f）——持久缺席名单维持 Giant 独缺，Creature/Mob 不补。④**kind 提案（留案）**：spawn 表加 `"monster"`→`a.c.a.e`（0316+ 可造，0327~0420 生成后不可见但全活=历史现象可复现演示件，时代保真勿加可见性腿；现表 `"mob"` 名实错位随实现批一并正名）。
- **§26 收编姊妹仓案 B（2026-11-30，修正方向后独立收敛，与本案机制判决全同）**：①**wiki 逐字锚到手**：0607 行 "Monsters now use the player model and texture. Before this version, they were invisible."=渲染恢复判决首个文献实证（本仓首轮 wiki 检索只中门/梯纹理行漏此句）；②**EntityList strMap 实 jar 对榫（0607-1 `a.c.e`）**：`"Mob"→a.c.f(=EntityLiving!)`+`"Monster"→a.c.a.e`+Giant→a.c.a.a——**"Mob" 串挂 Living 层**=历史命名化石（EntityLiving 早期本名 EntityMob，与本补记①改名波互证，用户「0313 前的形态」直觉的注册表级实锤）；③案 B「两版同」字母微校：Monster→a.c.a.e 两版恒 ✓，Mob→a.c.f 系 0413+ 断代字母（0316 件 Living=a.c.e），结构同形字母随代漂移；④「a.c.a.e 0316 新增」存疑点核销：类层 0227 即在（叶 extends a.e），**0316 新增的是 EntityList 注册串**（0227/0313 EntityList 类缺位=§12 案底），两说并立不矛盾；⑤RenderManager 键数 14/15 之差=件间断代（0316 实测 14），机制判决无分歧。

## §27 L-34 A档entity批+codec批（2026-11-30，无人值守窗，无活测全单测）

**① A 档四件运行时指纹**（`registry/fingerprints/inf-20100316/0320/0321/0325.json`，mca-runtime-v1，ops=实体面部分画像；提交=41642e4）：
- 逐件 javap（sig/code 转储+实 jar `-c` 复核，不抄树值）钉表：World=**a.a.e/a.a.f/a.a.f/a.a.g**；playerF=a/a/a/b（EP 构造器 putfield 锚）；pos=**g/h/i**、prev=d/e/f、mot=**j/k/l**、yaw/pitch=**m/n**（setPosRot `b(DDDFF)V` 体 putfield 实锤——**§22③「pos=h/i/j 六件全同」对 0316~0325 证伪**，该账系 0227/0313 代字母）；healthF=W（Living `b(int)`/伤害腿 getfield W+ifgt 死检）；entityListM=f/f/f/**g**（0325 右移；体返 i/j=spawn `a(Entity)V` 入列同表）；setEntityDeadM=b（public static b(Entity)V→Entity.j() t=true，World.tick 循环 `if(t) remove` 实锤）。
- **0316 World=a.a.e**：账本「0313-0325 a.a.f（0316 待定位）」钉死——0316 独立代，f 代自 0320 起。
- **0321 runTick=g()V 漂移腿**：0316/0320/0325=client.d.f()V（run()@1397 invokespecial 同位），0321 新增 e()V 挤位 f→g（run()@1464→g、g 内 World.tick@1117）——邻版字母严禁互抄；0325 World.tick=b()V（0316/0320 为 a）。
- **EntityList 缺席三证（0316/0320/0325）**：static Map 零、static String a(Entity) 零、注册串 ldc 零；0327 亦无（a.c.e=Living extends a.c.b，ldc "Mob" 系 EntityCreature.getEntityType `a()String` 常量返体）→**§26 收编④「0316 新增 EntityList 注册串」证伪**：EntityList 类首现代=**0413**（a.c.e=final 类双 private static Map+register a(Class,String) 实锤；0607 同字母）。0316~0327 命名面=Entity.p()String 基类返 null→agent simpleName 兜底（entityTypeM=p 入表，entitylist 出 c/b/d 字母形=时代保真）；0327 活体 "Mob" 串=per-instance a() 腿——与 0607 EntityList `"Mob"→Living` 化石同系 Notch 命名混乱面，§26⑤ 命名化石账不受影响（0607 件实锤仍立）。
- 钩三件=RUN_TICK(client/d `f|g ()V` 0x0002)+LOAD_WORLD(client/d `a(World)V` 0x0011 单参 setter，GuiNewLevel 唯一调用点实锤——**四件 World 均无 saveWorld(Z)V**，SAVE_WORLD 钩不可挂，捕获腿唯 a(World)V)+GIANT_CTOR（a/c/a/a 四件全 NO-CTOR=持久缺席窗延续；superOwner=a/c/a/e 其 `(World)V` 健在）。HUD/SAVE 钩不入=本批判决（save 线 B 档排后需活测）。
- mobs 11 键=8 叶（字母四件全同）+mob/creature→a.c.c+**monster→a.c.a.e 正名落地**（§26 kind 提案实现；0327 硬编码表同步加 monster/creature，RegistryEquals mobs 9→11；Monster 0316~0420 生成后隐形=§26 案 B 时代保真，勿加可见腿）。
- 部分画像负判决：saveWorldM/getBlockM/entityListClassG/entityListLookupM/worldTimeF/iframesF 缺键=null=UNSUPPORTED 响亮（block/time/inv 线本窗不取证不冒充）。
- 四件 jar SHA1 实算入表（`.betacraft\versions\inf-20100316/0320/0321/0325.jar`）。测试：A2TableInfdevEntityTest 189 checks；B5LoaderTest/GuardTest 清单 22→26、json 闸 68→72。
**② codec 批**（agent 侧 `NbtCodec.java`，B 档 save 线地基；提交=d9d924a）：
- TAG 0-11 全读写+GZIP+Root{type,name,value} 三段保真，零依赖纯 JDK（agent jar 不得引 storage 模块）。**字节恒等判据=NBT 载荷段**（原版 gzip 头 OS=0xFF≠java.util.zip 0，deflate 异源——文件级恒等不可求，判决钉死勿再误账）。
- **空表保型腿（真盘抓出）**：原版空 ListTag 型字节=**1**（TAG_Byte 默认）非 0——level.dat Inventory 与 chunk TileEntities/Entities 盘上 `01 00000000` 实锤；首元素推导对空表丢型即破恒等→`NbtList(elementType)` 载体读入保盘上型。
- **真盘根名钉正**（`E:\4k\Infdev\saves\World3`）：两件根名恒=""，根下唯一子 compound="Data"(level)/"Level"(chunk)——§1/§9「根 Level」账实为 chunk 子件名，件级对榫修正。
- 键名/型别全中：level{Time/RandomSeed/LastPlayed/SizeOnDisk=Long、SpawnXYZ=Integer、Player{Pos/Motion=List<Double>×3、Rotation=List<Float>×2、Health=Short、Air=Short 300、Inventory=空表型1}}载荷 354B 恒等；chunk{Blocks=byte[32768]、Data/SkyLight/BlockLight=byte[16384]、HeightMap=byte[256]、xPos/zPos=Integer、TerrainPopulated=Byte、LastUpdate=Long}载荷 **82360B 恒等**（§1/§9 82360B 账对榫）。NbtCodecTest 64 checks（合成全型+边距 \u0000/极值+负例七连响亮拒绝+真盘两件）。
**③ 待活体窗**（本窗无活测）：四件 attach 活体五腿=spawn（叶/Creature 可见、**Monster 隐形=案 B 预期观察项**）/entitylist（simpleName 字母形+[h=]）/kill/tp/giant（GIANT_CTOR 合成腿+h=200 手置）；codec→外挂 save 线（B 档：level.dat 回写+chunk c.x.z.dat 产件）需活测定谳。全量 run.ps1 **56/56 GREEN**（含 HookSnapshot 基线字节恒等）。

## 28. L-35 静态面三件套（2026-11-30 无人值守续窗，无活测；批一=39119cf、批二=c4d4ce6、批三=a14dc84）

**① kind 正名 sweep 批**（提交=39119cf，§26 补记④ kind 提案全段落地）：
- G2 十二件（0413/0414/0415/0420/0607/0608/0611/0615/0617-2/0624/0625-1/0625-2）逐件 javap 实锤 `a.c.c extends a.c.f`、`a.c.a.e extends a.c.c` 在位 → mobs 补 **mob→net.minecraft.a.c.c、monster→net.minecraft.a.c.a.e**（0624 原 mob 已在册只补 monster；8→10 键，0624 9→10）。jar 全在 `.betacraft\versions` 且 sha1 与表对榫（0625-1=0922 件、0625-2=1917 件）。
- G3 单字母三件链同形四层（Entity←Living←Creature←Monster，**Living 层双证=healthF 声明位+EntityList `"Mob"` 注册化石层**）：**0627 mob=hf/monster=gj**（hr 注册 `"Mob"→jt "Monster"→gj`；healthF=ac 声明于 jt；叶值与注册表 hx/dk/ft/fi/gr/cf/cy/aa 全互证）；**0630-1/0630-2 mob=hn/monster=gr**（hy 注册 `"Mob"→ka "Monster"→gr`；healthF=au 声明于 ka）。
- **0629 硬编码表 mob 改钉案底**：原注释「0629 无 EntityCreature 层」证伪——javap 链 em←jv(healthF=ab 声明位)←**hh(Creature 层实锤)**←gl 四层；EntityList=ht 注册 `"Mob"→jv "Monster"→gl`。表 `mob=gl→hh` 改钉+新增 `monster=gl`（对榫锚 mobMonsterClass）。**spawn kind=mob 活体行为 gl→hh 变化待活体窗冒烟**；FakeOps0629Test 双降级（spawn mob=hh/monster=gl 双腿+root0629 假类补 hh，`(ez)V` 构造器实 jar 实锤）。
- 语义注记：mob=EntityCreature（0327 活测可见人形=d997be2 判决）；monster=EntityMob/Monster 同层改名链（§26 补记①）；0316~0420 monster 隐形=§26 案 B 时代保真；0607+ 渲染恢复=递归回退。0618 表 mobs 空=spawn 面未钉既有判决不动。测试同步=EarlyTest/FamilyTest/B5LoaderTest/0629Test 四处 8→10 断言。

**② candidate 转正审计批**（提交=c4d4ce6，锚库数据档案零装载面）：
- 六件锚（a1.1.2_01/a1.2.6/c0.30-c/in-20100223/inf-20100618/inf-20100629）confidence 块 candidate 实测 **22 槽**（前账 23 系 a1.1.2_01 截断行误计，实 ×1）。六件 jar 全在库且 sha1 对榫全中，**无待件**。
- 逐槽 javap 对榫 **22/22 存在+形制吻合→全升 confirmed**：a1.1.2_01 setBlockNoNotify=cn.a(IIII)Z；a1.2.6 八槽（cy.a(pu)/cy.b(II)ha/cy.a(lw,DDDf)ks/lw.b(DDDFF)/fo.b[fp/fo.d/fo.a(fp)Z/nl.a(f,b,i,i)）；c0.30-c 五槽（Level.findEntities/Entity.moveTo(FFFFF)/Entity.remove/l.run final/e.m.a(f,b,i,i) final——classic 零混淆名面）；in-20100223 三槽（a.a.g.f(IIII)V final/a.a.a.a(World,OutputStream)V final/a.c.e.b.b=[La.b.k;）；0618 四槽（a.a.g.b(Z)V private core=F1 消费面/a.c.b.b(DDDFF)V final/a.c.e.b.b=[La.b.o;/a.b.k Item 基类在册）；0629 setBlockSilent=ez.b(IIII)V final。
- 消费面不变：0618 itemClass 转正仍不消费（addStackM null 连坐）、0629 setBlockSilent 表无槽不消费。provenance 各件补 L35-audit 注记（逐件 ≤256 复核）；测试断言同步 A2TableTest/A2Table1121Test/A2Table0629Test 三件。

**③ 0227/0313 部分画像批**（提交=a14dc84，两件 draft 运行时 JSON+新对榫件 A2TableInfdevProtoTest）：
- World=0227 a.a.e/0313 a.a.f（public final 旧账钉死）；Entity 面两件同形：a.c.b pos g/h/i mot j/k/l yaw m/n setPosRot=b(DDDFF)V j()V 死桩、Living=a.c.e healthF=W、**entityTypeM=o**（两件基类 aconst_null areturn 死桩→simpleName 回退——**非 0316 代 p 字母，断代新账**）。
- playerF=b：World.b Entity 字段由 client.d a(World)V 内 @146/196 赋值（new a.c.d+getfield client/g/a.s——声明 Entity 运行时 client.g.a，与 0618 同形）；World 块内唯一 `a_:()V` 调用腿走 b（§25「只 tick 玩家」实锤）。
- hooks 双钩：RUN_TICK=client/d `f()V` 0x0002（run()@**1397**(0227)/@**1411**(0313) invokespecial 同位）；LOAD_WORLD=client/d `a(World)V` 0x0011（World 字母断代 e→f）。SAVE/HUD/GIANT_CTOR 不挂（§22 无 save 腿/§27 同型/giant a.c.a.a 无构造且 spawn 门缺位）。
- 负判决复核（§25 三重死）：两件 World 无 a(Entity)V、无 static b(Entity)V、无 loadedEntityList（仅 AABB 查询腿）→spawnEntityM/setEntityDeadM/entityListM/saveWorldM null；worldTime/spawn 面=§20 结构断代不承载；get/setBlock 六参形不承载。
- mobs 10 键身份自验（非抄邻版）：串锚 random.bow=skeleton/random.fuse=creeper/mob.sheep/mob.pig/smoke=tnt；spider=a()Entity 索敌腿形制；zombie=e()+b()I 排除定名；giant=a.c.a.a 空类；kind mob=a.c.c/monster=a.c.a.e 两件类层+构造器在位（§26 收编④ 0227 即在），叶构造剥=时代保真（spawn 双死）。
- 装载面：B5LoaderTest/GuardTest 26→28、json 72→74；run.ps1 57 项全绿。

## 29. monster 腿活体收口（2026-11-30 活测窗，agent jar=21:05:57 重建含 L-35 全量 74 JSON）

**判决=§26 案 B 时代双侧全中，kind 语义活体闭环**：
- **0327（0316~0420 段）**：`spawn monster`→OK，entitylist `Monster@[8.4,86.0,-3.1][h=20]`（实体在册、落地、AI 漂移），**屏幕无模型、玩家受其伤害=隐形实锤**——案 B 预期观察项命中：RenderManager 分派回退单层停未注册 a.c.c→null，实体活而渲染无。kind=monster 时代保真（勿加可见腿）定案。
- **0607（0607+ 段）**：`spawn monster`→OK，entitylist `Monster@[-1.4,88.0,-1.5][h=20]`，**截图实锤=可见人形、玩家模型+char.png 纹理**（Steve 青衫紫裤，HUD debug `javaagents: legacyfix+mcworldagent-agent.jar` 接管在位）——wiki 0607 行"Monsters now use the player model and texture. Before this version, they were invisible."逐字命中，递归回退 a.c.a.e→a.c.c→a.c.f 命中 RenderLiving+ModelBiped 定案。
- mob 腿（对照）：0327 `spawn mob`→`Mob@[87.5,68.0,115.5][h=10]` 可见（本窗早前已测，d997be2 判决活体追认）。

- **0629（本窗续测，L-35 批一改钉冒烟 PASS）**：`spawn mob`→entitylist **`hh@[-54.9,67.0,20.3][h=10]`**——h=10=EntityCreature 默认血（改钉前 kind=mob 出 gl=Monster h=20），**hh 改钉活体生效**；名显示 `hh` 非 `Mob`=EntityList 串表无 "Mob"→hh 条目→simpleName 回退（信息面记账非缺陷）。`spawn monster`→**`Monster@[-56.8,67.7,18.5][h=20]`**=串表 "Monster"→gl 在册。截图=**双实体皆可见、皆玩家模型 char.png 纹理**（0629 属 0607+ 递归回退时代，与 0607 腿同形制，gl/hh 均无直注册走父链 RenderLiving+ModelBiped）。

**仍挂活体账**：0316~0325 四件五腿（tp/kill/giant+h=200 手置）——**0321/0325 两件暂缓**（用户 2026-11-30 指示：0325 待性能修复模块（过卡）、0321 待小模块砍 "Session Conflict!" 无效检测，模块落地后回补）；0227/0313 draft 双钩冒烟；B 档外挂 save 线。

## 30. 0316/0320 五腿活体批（2026-11-30 活测窗续，agent jar 同 §29）

**判决=两件五腿全 PASS，status 已 fingerprint→live**（本窗数据批同落：两件 JSON status 翻转+provenance 重写，其间 provenance 超 256 串闸致 loadAll 静默跳件、B5 闸抓获即压缩合规——run.ps1 57/57 GREEN）：
- **spawn pig**：两件 OK+可见实锤（用户目视）；0320 pig 落地 h=8=摔伤物理腿活（EntityMob onUpdate 物理全量）。
- **spawn giant（GIANT_CTOR 合成腿）**：两件 OK、**可见且 6 倍大**（RenderGiantZombie scale 6.0 注册在册=复活后可生成 10 倍巨僵尸，HookTargets L104 预言活体命中）；**h=20=§19 量化锚复验**（合成体仅 super 委托，h=200 手置腿=§25 方案③计划件未实现，非缺陷）；0316 giant 敌对 AI 活（追打玩家 h20→18→8）。
- **entitylist**：两件在册可读，**新案：entityTypeM=p 实为纹理 getter 非名字法**——pig=`/mob/pig.png`、玩家/giant=`/char.png`（0316 无 EntityList 类，p 落 getTexture；旧账"落 simpleName"系误判）。**判决=保留 p 键**：纹理串在断代件反而比混淆 simpleName（a/b/c 单字母）更具身份区分度，entitylist 语义面文档化即可，数据零改动。
- **kill（setEntityDead 腿）**：两件 `killed 1`+pig 双采样坐标恒等冻结=**置位腿活**（t=true 停 AI/物理）；**时代保真新案：强杀尸不扫**——0316/0320 loadedEntityList 无死员扫描腿，自然死亡走 EntityLiving 死亡路径才移除（0316 giant 被打死后消失=自然路径活）；entitylist 见尸=预期。**操作面新案：era 写侧 op 必带顶层 `"save":false`**（saveSuffix 默认真→saveWorldM 未钉 UNSUPPORTED；键在 args 无效，须信封顶层）。
- **tp**：两件 OK，getplayer 坐标复核（19.7→10/落地 73.6）=setPosRot b(DDDFF)V 腿活。
- monster 腿两件免重测（0316=案 B 案发版姊妹仓已锤，0320 同段同形制）。

**仍挂**：0321/0325（等用户模块）、0227/0313 双钩冒烟、B 档外挂 save。

## 31. L-38 0321 Session Conflict 屏蔽模块（2026-11-30，姊妹案卷=minecraft-infdev-20100321-session-conflict-analysis.md）

**案**：0321 重复登录检测=租约制——载入时 `E(static client.d.E:J)=ticksRan`，心跳线程(client/n)每 30s 调 `static b(Minecraft)V` 向 poll.jsp 续租；**jar 模式 session 恒 null→b() 拼 URL 处 NPE 被自身 catch 吞→E 永冻→`ticksRan-E` 单调爬升，整 6000 tick(=300s) 越线必弹冲突屏+停心跳+渲染/方块更新停摆（第二道 6000 闸 L772-794）**。窗口=0321 单版（0320 无、0325-1640 已拆，串面扫描；Notch 0325 博文自证拆除）。
**模块判决=本地续租优于 NOP 判定位**：单点、零控制流改动、双闸同过、不碰网络与 session；判定位 NOP 需删分支=StackMapTable 重算风险。
**形制实锤（0321 实 jar javap）**：`static void b(net.minecraft.client.d)V` flags=**ACC_STATIC|ACC_SYNTHETIC=0x1008=4104**（混淆合成 accessor）；`private static long E`；`private int K`=ticksRan（getfield K:I 案卷对榫）；session 字段 `h:Lnet/minecraft/client/k;` 在位。
**落地五件**：①HookTargets 新 hookId `SESSION_PING`（白名单+注释）；②VersionTable 新 ops 面 `sessionLeaseF`/`sessionTicksF`（仅 0321 钉，他件 null=不挂）；③Transformers ENTRY case：`ALOAD 0(=mc 实参)/INVOKESTATIC MCAHooks.onSessionPing(Object)V`（对称压弹纪律不破，注入体在 NPE 前执行）；④MCAHooks.onSessionPing：反射 `E=ticksRan`（表驱动字段名），异常=一次响亮 SESSION_PING_DISABLED 永久静默降级（绝不打崩心跳线程）；⑤0321 JSON：hooks.SESSION_PING=`client/d|b|(Lclient/d;)V|4104|1|ENTRY`+ops 两键，provenance 重写（**248 字符合规——256 串闸本批再犯一次 269 即剪，B5 闸两次抓获=闸纪律自证**）。
**无头证据**：A2TableInfdevEntityTest 扩两腿——四钩断言（0321 hookSpecs=4+六元组+两 ops）；**假 client.d 织入端到端**（ASM 造 `<init>/g()V@2/a(a.a.f)V@17/b(d)V@0x1008`+E:J static+K:I，过真 Transformers strict-match 织入→FakeLoader define（含 a.a.f 占位类解描述符加载）→b(mc)→E==K=777 实锤）。三课入戒：defineClass 名=点分二进制名（斜杠 IllegalName）；包私有 static Method 需 setAccessible；假类字段 STATIC 标志必显式给。run.ps1 **57/57 GREEN**。
**待活体定谳**：0321 进界静置 ≥5 分钟不弹冲突屏+agent-hooks.log `SESSION_PING first`=模块活锤；顺带回补 0321 五腿（§30 形制）+status→live。0325 性能模块仍等姊妹仓案。

**§31 活体定谳（2026-11-30 本窗收口，status→live 已落）**：真 jar strict-match 上钩实锤（transform 日志 `HOOKED json:inf-20100321:SESSION_PING @ client.d [b(d)V]`，0x1008 对榫）；首续租 `SESSION_PING first E=1859`（JVM+95.4s，=ticksRan 形制正确）；**原版必弹闸=tick 7859，实测无弹跑到 12513（超闸 4654 tick≈233s）+TICK 日志连续+用户目视无冲突屏**=双 6000 闸同过、渲染/方块更新停摆腿同免。五腿回补全 PASS（0321 形制=§30 同：pig 摔伤 h=9、giant 合成腿 h=20+敌对 AI 咬人 h20→6、kill 实位补杀 killed 1、tp、entitylist 纹理串）。操作课：entitylist 单匹配 PowerShell 标量陷阱（`(...)[0]` 取首字符=解析炸），须 @() 包裹。

## 32. L-39/L-40 0227/0313 draft 活体定谳+方块面补闸（2026-11-30）

**启动面新账**：0227 原版 betacraft 远端 version-json 已 404，本地缓存件名=`inf-20100227-1433.info`（url 直指 inf-20100227.jar）；**inf-20100227.jar≡inf-20100227-1433.jar 同物**（sha 78ba0037 双件一致）→启动用 -1433 版号、agent 按 sha 对榫挂 inf-20100227 画像=数据路线自适配，零改动。0313 三件齐直起。
**补闸（L-39=e28c794）**：0227 活体抓获 getblock=ERROR NPE（非 UNSUPPORTED）。根因=WorldOps 静态预解名 `M_GET_BLOCK=T.getBlockM`（draft 件 null）+resolve() 逐槽跳 null 守卫在、**op 层闸缺位**——null Method 直通 invoke。三刀 require：getBlockId/setBlock/getMeta（fill/replace/getblocks/place/dig 全汇前二 helper=一刀覆盖六 op）。无头腿 gateLoud×3（92→95 checks，activate 0227 后首触 WorldOps 绑 draft 表）；活体复验 0313 getblock/getmeta=UNSUPPORTED 响亮 ✓。
**活体面（L-40，两件 draft→live）**：
- 双钩 strict-match 真 jar 全过：`HOOKED json:inf-20100227:{LOAD_WORLD @ a(a.a.e)V, RUN_TICK @ f()V}`+0313 同形（World=f）；TICK 日志滚动。
- **World 字母活体实锤**：`WORLD_CREATED world=net.minecraft.a.a.e@6eea6166`（0227）/`a.a.f@b4dad1f`（0313）=§25 断代 e→f 判决运行时对榫；`WORLD_LOADED null (save-and-clear path)` 先行=时代流程保真。
- 正腿：getplayer 全字段 OK（playerF=b 腿，两件）；tp OK（setPosRot b(DDDFF)V）；setlook OK（yaw/pitch 写读复验，0313 带 save:false 干净过、0227 未带=save 腿响亮拒而写侧已生效=§30 戒律再证）。
- 负腿响亮：spawn（spawnEntityM）/entitylist（entityListM）/getblock（getBlockM，补闸后）/getmeta（getMetaM）全 UNSUPPORTED 带件名。
- 时代观察：0227/0313 进界无实体腿可测（spawn 门缺位=画像判决本身）；玩家物理活（摔落 motY 读侧正常）。
**provenance**：两件活体注重写 236/218 字符合规。run.ps1 **57/57 GREEN（60 checks）**。
**仍挂**：0325 性能模块（等姊妹仓案）、B 档外挂 save。

## 33. L-41 0227 容器 NPE 活体补登+0325 案收编+恢复线盘点（2026-11-30，纯账零代码）

**0227 容器 NPE 活体收据（补登，§32 漏记）**：0227 活体窗用户右键箱子/熔炉→NPE→游戏即退。收据三件=`launcher-full.log` 尾 `[attic-runtime] 游戏异常退出：exit code = 4294967295`（-1=主循环 catch→"The game broke!" 错误页→return 收场形制，容器案 §0 逐字吻合）+`agent-hooks.log` 末条 `TICK 8420`（≈423s TICK 连续滚动=崩溃系点击触发非累积）+重定向日志无 Java 栈（LWJGL 控制台未并入重定向，栈仅游戏窗口=用户目证）。**=姊妹仓容器案（`minecraft-infdev-20100227-0320-container-npe-analysis.md`）§0 矩阵 0227 行首次活体实锤**：箱子=`GuiChest.<init>` 构造期 NPE／熔炉=首帧 `GuiContainer` L45 NPE，根因=TileEntity 查找链被剥、容器库存字面 null（被砍功能非 agent 无槽，§21 判决追认）。余腿=0313 行（按 E 双栈+renderEngine 恒 null）与 0316 行（箱子同 0227 栈+熔炉渲染段栈）待各自活体窗。

**0325 性能案收编（案已出、模块不做，用户判决）**：姊妹卷=`minecraft-infdev-20100325-caves-performance-analysis.md`。两型性能病=瞬时型（洞穴两遍扫描×36 探触+`setBlockWithNotify` 通知税，populate 路径）／渐进型（`Math.random()<0.02` 插花→暗处花判死→`EntityItem` 堆积，1640 见天光分支减治不治本）。歧义集中在卷 §6，**裁定手段=活体**：①fps 曲线/洞穴卡顿量级未跑；②日落崩溃异常类型未定谳（批量判死链已钉 `World.f` 时间项，OOM/超时/其它无日志）；③"树下花仍死"Notch 证词与静态代码矛盾（光引擎不挡树冠、`e()` 两分支树下皆真）=实机唯一裁定；④1545 真洞穴代码不可恢复（mod 件洞穴=1640 逐字节，§4 两读法活体亦不裁定，只记）。**0325 活体窗随附腿清单（五腿回补窗开时带上）**：entitylist 周期拉取=实体堆积曲线；worldTime 拨近黄昏=越线集体判死观测；新区块进入卡顿计时=瞬时型量级；0325 TE tick 面补钉（§21 下批取证点：public `loadedTileEntityList` 消费位=熔炉闭环可达性）。模块实现=案结论完善后另批。

**恢复线盘点（§21/§22/§32 总账，本窗核查）**：
- **已落地**=0316/0320/0321 entity A 档五腿（spawn/kill/tp/entitylist/giant，L-34~L-38 活体定谳）；0321 session 屏蔽模块（L-38）；0227/0313 双钩+player 面（L-40）。
- **未落地 A 档（纯反射，取证腿已备）**=place notify 重建（0313 六参 `a(IIIIII)V` 直调／0316 静默 `b(IIII)Z`+`worldAccesses.a(III)V` 手调——0227/0313/0316 方块面现 null=UNSUPPORTED）；0227 playsound 异档 desc；getlight 0313+ `e(III)F`；seed=`rand.setSeed`；实体命名 agent 侧表。
- **未落地 B 档（注入/专批）**=0227/0313 entity 三腿（EntityMap 网格直塞+RUN_TICK 钩内 agent tick，L-32 判决）；外挂 save（用户判决=丢最后）；**y≤126 写闸**（§21 冲击①光照冻结雷，本窗实锤 WorldOps 无闸=place/dig 腿接入前必补，否则 0313/0316 触发主线程永挂）。
- **C 档维持不做**=TE 接线（0227~0316 容器=被砍功能，agent 不承载游戏侧崩溃；0320+ 原生）、0227 time/光照/meta、五 mob 叶、XP/饥饿/天气系。
- **NPE 四案状态**=容器案（本节 0227 活体实锤补登，0313/0316 腿待窗）；光照冻结案（写闸未落地，见上）；放置案（agent ops 反射免疫=零动作，0413/0414 人测腿待窗）；创造退化案（记可行性不实施，用户判决维持）。

run.ps1 免跑（零代码/表改动）。**仍挂**：y≤126 写闸、A 档 notify/playsound/getlight 腿、B 档 0227/0313 entity 三腿、0325 活体随附腿（随五腿回补窗）、B 档外挂 save（最后）。

## 34. L-42 y≤126 光照冻结写闸（2026-11-30，姊妹案=minecraft-infdev-20100313-lighting-freeze-analysis.md）

**案卷钉窗**：冻结=0313~0316 两版（0313 新光照系统同版伴生引入、0316 两闸皆缺同形、**0320 双闸修复**（blockExists 三参 y 版+消费侧 `i5>=0&&i5<128` 包裹）、0321/0325/0327 守势维持；0227 无光照=无链）。机理=Chunk.setBlockID 每次变更**无条件**入队 Sky+Block 两条 y=127 条目→Block 光对虚拟层（y≥128 `getSavedLightValue` 恒读 15/写被钳位跳过）永真失配（目标 14≠saved 15）→无限再入队，`updatingLighting` 在主循环第一句=**无异常永挂**（Sky 有 `i5>=128→z18→i9=15` 逃生支免疫）。触发域含**放置与破坏**（§0-5：低不透明度/发光放置、破坏 y=127、blockLight 非零处放不透明）——写侧一刀全拒最稳。
**落地三件**：①VersionTable 新槽 `Integer writeYMax`（null=不闸，其余版本零行为变化）；②WorldOps `WRITE_Y_MAX=T.writeYMax` 静态别名+`gateWriteY(y)`（Rejected 族："y=N write refused: lighting-freeze gate"）**置于 setBlock helper 首行先于 require**=安全否决优先于能力否决；写腿 place/dig/fill/replace/getblocks 全汇该 helper=单刀全覆盖，读面不闸（界外读走虚拟层安全）；③0313/0316 两件钉 `"writeYMax":126`+provenance 注（242/245 先量后写合规——0316 初稿 257 超闸 1 字符即剪日期串）。
**无头腿**：ProtoTest 95→**99**（两件 writeYMax 表对榫+0227 无闸负腿 y=127 仍 require UNSUPPORTED 非 Rejected）；EntityTest 189→**198**（四件表对榫仅 0316 钉+行为双腿：0316 y=127=REJECTED 带 lighting-freeze 串、y=126 过闸到 require=UNSUPPORTED 带 setBlockM 串——闸不误伤不连坐；WorldOps 静态 T 本 JVM 首触绑 0316）。run.ps1 **57/57 GREEN**。
**环境假案一笔**：本窗工具会话内直调 run.ps1 两次"56 行 NativeCommandError"红——`powershell -File` 子进程复跑全绿+探针实证 javac unchecked 注释（FakeOps0618Test/root0629/ez/root1121/cn 三处，常年在位）不触发 Stop 抛=**工具宿主 stderr 合并的环境假象**，非 BOM 三犯非代码回归；戒=闸红先子进程复跑再定罪。
**边界注**：案卷 §0-5"y≤126 无事"对 y=0 存疑（`getSavedLightValue` 地底界外同返 15，挖 y=0 基岩传播触 y=-1 虚拟层=镜像嫌疑）——案未定谳不扩闸（床岩层实操罕见），记姊妹案补查腿。**仍挂**更新：y≤126 写闸销账；余=A 档 notify/playsound/getlight 腿（notify 接入前置闸已在位）、B 档 0227/0313 entity 三腿、0325 活体随附腿、B 档外挂 save（最后）。

## 35. L-43 0313/0316 方块面转正（notify 自建实锤，§20 六腿表 notify 案翻正，2026-11-30）

**翻案（本批核心）**：§20 六腿表"0313 setBlockWithNotify=六参 `a(IIIIII)V`／0316 静默 `b(IIII)Z` notify 缺位"=**树名误读**。实 jar javap -c 双证：①0313 `a(IIIIII)V` 本体=**纯广播不写块**（循环 worldAccesses 调 IWorldAccess.a(IIIIII)V，无任何 chunk 写）——非 setter；②两件 `b(IIII)Z` 体逐字节同形=边界闸（y<0/y≥128→false）→`chunk.setBlockID` 写→同 id 短路 false→变更则循环 `p:Ljava/util/List;`（worldAccesses，两件字母同）调 `a/a.b.a:(III)V`（markBlockAndNeighborsNeedsUpdate=渲染标记）→返回 true。**b=完整 notify setter，零重建**——§21 A 档"手工 notify 另腿"方案作废随案；WorldOps **零代码改动**（require/invoke/gate 全走既有路）=纯数据路线转正。教训追记=L-32"树高估"对偶案=**树名下结论须 -c 体复核**（六腿表当时只对了 sig 签名面）。
**光照腿免另接**：0313/0316 光照更新由 Chunk.setBlockID 自动入队（冻结案 §3 双条无条件=永挂之源亦是自动光腿）——notifyBlock helper 的 light6 六邻段不需要（light6M 不钉=零 NPE 连坐）。y≤126 写闸（L-42）在位=雷已封。
**JSON 两件**：ops+`getBlockM=a`/`setBlockM=b`/`getMetaM=d`（0313 a/a.f、0316 a/a.e 同形，实 jar sig 复核：a(III)I/b(IIII)Z/d(III)I 三腿全中）；provenance **252/250 先量后写**（316 初稿 260 即剪=256 串闸第四次在岗抓获）。
**无头腿**：ProtoTest 99→**102**（0313 方块面钉值三腿+0227 null 维持——L-40 时代"两件不承载"断言翻面为版本条件块）；EntityTest（0316 钉值条件块+余三件 null+**y=126 腿翻面**=setBlockM 已钉→过闸直抵 invoke（无头无 resolve=NPE 触达证明；得 Rejected=闸误伤 FAIL））。首跑一红=旧 getBlockM null 断言（L87）撞新钉→移条件块复跑全绿。run.ps1 **57/57 GREEN**。
**0313 活体定谳（本窗收口，四腿全中）**：place (3,68,3) 圆石=OK 且**屏幕立现**、dig 后**立消**（用户目证=**b(IIII)Z 自通知活锤**——jar 判决升格活体判决）；y=127 place=**REJECTED** "lighting-freeze gate writeYMax=126 (inf-20100313)"（**L-42 写闸活锤**）；getmeta=OK meta=0 回读；dig+getblock=OK 布尔/回读链全通。tick 1429→2357 全程无冻结无崩溃。**本窗协议新坑（入账）**：`save` 标志在**信封层**（CommandChannel L679 `c.env.get("save")`）非 args——塞 args 无效→写生效但 save 腿响亮拒（首腿 l43p1 即栽此坑，(2,68,2) 石实已写入）；另 outbox 残留旧响应=sendq 换 id 或先清通道，防假 REJECTED。
**HUD 面缺口（用户点名，登记待批）**：0227/0313/0316/0320/0321/0325 六件 hud 槽**零钉**（hudPlayerF/hudFontF/hudSettingsF/hudDebugGateF/hudXyzPaint+HUD 钩全缺——在钉带=0327 起 18 件，六件连 `hudXyzPaint=false` 表态都无）=时代 HUD 面未审计。下批=六件 HUD 取证（Minecraft 类字母链+F3 门在位性断代，预期多数=原版无坐标面 `hudXyzPaint=false` 表态件，参照 0327/0618 形制）。
**仍挂**更新：0227 方块面（六腿表 a(IIII)Z notify 在位，jar -c 未验）与 0320/0321/0325 `c(IIII)Z` 腿=另批、HUD 六件审计已销账（§36）、playsound 0227 异档、getlight e(III)F float 换算、seed、实体命名表、B 档 0227/0313 entity 三腿、0325 活体随附腿、B 档 save（最后）。

## 36. L-44 HUD 六件审计（0227/0313/0316/0320/0321/0325 全链转正，§35"表态件"预期翻案，2026-11-30）

**判决（本批核心）**：六件三态判定=**全件全链可钉**——§35 登记时预期"多数=原版无坐标面 `hudXyzPaint=false` 表态件"被证据翻案：era 六件 HUD 链完整在位，且 `false` 语义=**原版自带坐标面→注入免做**（a1.2.3 边界线专用），Infdev 无坐标面钉 false=语义错；正确形制=0327/0618 原生形（链字母钉全+`hudXyzPaint` 缺省 null=绘制，P 键门后补 XYZ 行）。
**取证（逐件实 jar javap -p/-c，六件 sha 对榫全中）**：①GuiIngame=**`net.minecraft.client.c.l`**（Minecraft `t` 字段类型锚定），`a(F)V` public final 0x0011+唯一构造 `(client.d)V`=onHud 形闸全过；②Minecraft(client.d) 链=**thePlayer=`f`**（类型 client.g.a=EntityPlayerSP，GuiIngame 体 10×getfield 读锚）、**fontRenderer=`n`**（client.c.j，`a(String,III)V` public final 在位）、**gameSettings=`w`**（类 client.p；0321 类=q 而字段=w 同形——表只钉字段面）；③门 **showFPS=`d`**：`a(F)V`@**1035** `getfield client/p.d:Z`（0321=q.d）六件同偏移=体义实锤（树序 music/sound/invertMouse/showFPS 对榫，教训 L-32 纪律=非序推是读点钉）；④树面：六件调试列内容=标题/renders/entities/`P:..T:..`/内存——**无坐标行**=agent XYZ 非冗余。
**字母漂移实锤（勿抄默认）**：0327 jar 对照=FontRenderer 在 `m`、settings 在 `u`（client.o 类）；era 六件=n/w——**与表默认 f/m/u/d 差两位**，不显式钉即静默错绑 HUD_HOOK_DISABLED（hud-1 教训家族）。
**JSON 六件**：ops+`hudPlayerF=f`/`hudFontF=n`/`hudSettingsF=w`/`hudDebugGateF=d`（hudXyzPaint 零键=绘制），hooks+`HUD_RENDER="net/minecraft/client/c/l|a|(F)V|17|1|EXIT"`；provenance **249/255/255/256/250/250 先量后写**（六件原串余量 2-20 字符不够追加→压缩旧措辞腾位："javap 逐槽复核"→"逐槽复核"、"详账§30"→"§30" 等，§25/§30/§31（L-38 session）历史判决标记全保留）。
**无头腿**：ProtoTest 102→**111**（两件链钉+hudXyzPaint null+HUD_RENDER 六元组+钩数 2→3+0227 织入四字段对榫+0313 织入+**c/m 隔离零**）；EntityTest 200→**214**（四件链钉+钩数 3/4→4/5+HUD_RENDER 钉+0316 织入对榫+c/m 隔离零）。run.ps1 **57/57 GREEN**（子进程 -File，本窗无假红）。
**边界注**：六件 HUD **活体腿未跑**=随下轮活体窗顺带（P 键列+XYZ 目视）；转正依据=javap 体义实锤+织入机制与 0327/0618/0624 同源（EXIT 注入 a(F)V 全代同形）+onHud 崩溃隔离（链错=HUD_HOOK_DISABLED 优雅降级不带崩）。**仍挂**更新：HUD 六件活体随附腿（下窗）、0227 方块面与 0320+ `c(IIII)Z` 腿、playsound 0227 异档、getlight float 换算、seed、实体命名表、B 档 entity 三腿、0325 活体随附腿、B 档 save（最后）。

## 37. L-44 补账：0325 性能案回顾笔注（纯账，2026-12-01）

**修正一笔**：回顾窗"卡不阻断通道"论**不成立**——个位数/0fps=游戏线程饿死=onTick drain 停摆=通道超时，活测同被阻断。量级归位："158fps→about 0"证词挂 **1545**（洞穴瞬时+日落急性批量判死）；**1640**（指纹件）=渐进型 "unbearable within minutes"——是倒计时不是慢性病。
**判决维持+翻案条件预写**：L-41"模块不做"暂维持，翻案触发=已挂量测腿（实体堆积曲线+卡顿计时）证实活体窗被饿死；触发即立项杠杆①。
**杠杆排序**（按行为代价升序）：①**EntityItem 寿命削减**——session 模块同配方=可测性模块（钩 EntityItem tick ENTRY，age>N 直写消亡阈值；需新钉 EntityItem age 字母；不碰生成/方块语义，本版本掉落物近零玩法价值）；②BlockFlower `e()` 永不死——断源但暗处花永存=方块语义变，比①激进；③洞穴 notify 税改静默写+批量标记——populate 环内指令级手术，工程量/风险最大且瞬时型 burst 后恢复，性价比最低不做。
**两账分离**：**可测性**（agent 兼容判决所需；短会话制可绕——无存档=重进=新世界，天然支持多段会话；活测协议=测相对量勿钉绝对坐标，`Math.random` 插花非确定性）vs **可玩性**（产品级取舍=用户判决）。

## 38. L-45 era↔0327 Chunk 同构对比取证（外挂 save 案门票，树面先行+jar 双证，2026-12-01）

**方法**：按用户令=先姊妹仓可读树（`src-minecraft-infdev-2010{0227,0313,0316,0320,0321,0325,0327}` 七件 Chunk/World/ChunkProviderLoadOrGenerate/ChunkProviderGenerate），后逐件实 jar `javap -p/-c` 复核（L-32/L-43 纪律=树名面不定论）。

**同构判决（本批核心）**：**era 0313~0325 五件 Chunk 与 0327 内存布局同构**——①索引公式七件逐字节同形：`Chunk.a(III)I`=`getfield blocks:[B; iload_1<<11 | iload_3<<7 | iload_2; baload`（idx=x<<11|z<<7|y，0227 亦中，jar -c 七件全锤）；②NibbleArray 同形：构造 `(I)V`→`byte[len>>1]`，读 `(III)I`=同 idx 公式→`idx>>1` 取字节、`idx&1` 定低/高 nibble（0325 jar a.a.e.c -c 锤，与 0327 a.a.e.b 前批锤形制一致）；③heightMap=`byte[256]`、blocks=`byte[32768]`（生成侧 `provideChunk` new byte[32768] 树面锤，era 无 world seed 混入：`rand.setSeed(x*341873128712L+z*132897987541L)` 纯坐标式）；④容器同形：`ChunkProviderLoadOrGenerate`=`Chunk[1024]` 环数组、slot=`x&31|(z&31)<<5`（0325 jar a.a.e.b 字段 b=`Chunk[]` 锤）。**Chunk 字母七件=a.a.e.d 同形**（0313/0316/0320/0321/0325/0327），0227 例外=`a.a.c` 裸骨架且无 LoadOrGenerate（World 直持 provider `a.a.f`，chunk 缓存=provider 内 `Map chunks`）。
**era 差异列**：0227=仅 blocks（无 meta/光/heightMap/TE，光照系缺位=§21 C 档维持）；0313=blocks+3×NibbleArray+heightMap，无 TE 容器；0316=+static isLit；0320/0321=+Map+List（TE 双账）；0325=+Map 无 List（TE 归 world.loadedTileEntityList）。
**era 落盘面零路径（门票判决）**：era IChunkProvider=`a.a.e.a` 仅三方法（**无 a(Z)V saveChunks**）、era LoadOrGenerate 无 File/World 字段、era Chunk **无 isModified/无 NBT 读写方法**、era World 构造无 File saveDirectory=**era 六件不存在任何游戏内写盘链**→外挂 save 只能离线组装（agent 不碰盘路线成立，无活体注入点可寻）。
**0327 写侧模板（jar -c 全锤）**：level.dat=`client.a.a(NBT,OutputStream)`=**DataOutputStream(GZIPOutputStream)** 写 root→`Data`{RandomSeed(J←x)、SpawnX/Y/Z(I←g/h/i)、Time(J←b)、SizeOnDisk(J←j)、LastPlayed(J=currentTimeMillis)、Player(compound，c 可缺)}；散件=同 GZIP 写 root→`Level`，Chunk 写键序锤死：**xPos(I)→zPos(I)→LastUpdate(J←World.b worldTime，tick 非毫秒)→Blocks→Data→SkyLight→BlockLight→HeightMap→TileEntities**（TE 走 `a.a.b.a.a.b(NBT)V`；**零 TerrainGenerated/LightPopulated/IsGriming**=ChunkExport 读侧 null 安全对榫）；provider 脏扫=`isModified` 全数组遍历、!z1 每 tick 限 10 件。
**新坑实锤（L-45）**：散件目录=`<b36(x&63)>/<b36(z&63)>/c.<b36(x)>.<b36(z)>.dat`——**目录带 &63 掩码、文件名全 b36**（0327 a.a.e.c.c(II)LFile 字节码 bipush 63/iand 锤）。**storage 侧 ChunkExport.chunkFile 目录腿用全 b36 未掩码=潜在读空 bug**（|coord|≥32 或负坐标读 miss→present:false 假阴性；既往对榫件坐标小正数两侧重合未暴露）——待用户判修。
**换算账更新**：era worldTime=`private int`、`%24000` 循环（0325 树 L1005+jar 字段 l=I 双证，前记"%12000"修正）；era spawn=float（树面，jar float 腿未钉）→0327 int 取整判决维持；**seed：era World 无 seed 字段（jar 字段表无 J 型 seed）=仅"不可直读"，非"不可恢复"**——§22 L274 枚举还原腿在账（CPG 噪声字段→首 Perlin 三 double→2²² 枚→48bit 流 seed，实测 6ms/枚），RandomSeed 写侧按 L275 用户判决恒写=派生制 agent 主种子／捕获制枚举还原值，勿退化为"填任意 long"（本批初稿误笔已剪）。坐标式 `rand.setSeed(x*341873128712L+z*132897987541L)` 仅为生成期 per-chunk rand，与噪声流 seed 两账不相干。**三流分态追记（用户问"花/树是否不可恢复"，树面锤）**：①噪声流=可挖（L274 枚举腿）；②装饰流=无需挖——0325 populate 起手 `rand.setSeed(x*318279123L+z*919871212L)` 纯坐标式（树位 nextInt×3/矿脉/WorldGenTrees 全走此流），0227 砖柱 13871 式同态=同坐标必同装饰，重放即同；③花流 `Math.random()`（0227 L86/0325 L55 六件同形）+`World.rand=new Random()`（mob 等非地形流）=JVM 共享/系统时间播种，布尔观察+穿插推进，枚举三条件全缺=**不可挖**——然已生成花树皆落在 blocks 数组，dump 原样保；不可恢复性仅作用载入后新区块，而新区块本走 0327 自家生成器（L275 代际不同形边界注覆盖）。
**外挂 save 结论**：内存块直拷路线成立（blocks/Data/SkyLight/BlockLight/HeightMap 五数组 era 0313+ 与 0327 同形同公式，零转换）；0227 缺四数组=写侧合成（Data 全零 nibble+HeightMap/光留空靠 0327 读侧 `isValid` 兜底再生成，或另批合成）；Time/RandomSeed/spawn 三键换算如上。run.ps1 免跑（纯账零代码）。**仍挂**更新：ChunkExport &63 目录腿修复（待判）、外挂 save 实现批、余账承 §36。

**①修复落地（同窗续笔，用户令）**：`ChunkExport.chunkFile` 目录腿改 `b36(x&63)/b36(z&63)`（文件名全 b36 不变）；StorageTest 三腿翻正+新增（mask path `a/10`、wrap≥32 `0/3`、合成件目录随迁）。**新环境坑（追账）**：run.ps1 storage 腿=条件编译吃**预编译** `java\storage\out\classes`，改 storage 源不先跑 `java\storage\build.ps1`=静默测旧件（本窗首跑两红即此坑，terrainGenerated 假象=旧类找 `a/-s` 读空）——戒=**动 storage 源必 build.ps1 前置再 run.ps1**。终态 run.ps1 **57/57 GREEN（StorageTest 59→61 checks）**。

## 39. L-46 外挂 save 实现批：era 六件容器面逐件 javap 钉表+saveexport 落地（2026-12-01）

**方法**：§38 门票基础上逐件 `javap -p`（World/存储包全量）+`javap -c`（Chunk 关键方法体）双证（L-32 纪律），锤死 save-export 反射面全部字母。**era 六件 save-export 钉表（本批权威）**：

| 件 | World | provider 字段 | provider 类 | time | spawn | Chunk | blocks | Data | Sky | Block | Height | x/z 坐标 | isAtLocation | 环容器 | NibbleArray |
|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|
| 0227 | a.a.e | **k** | a.a.f（直持） | c:I | f/g/h:F | a.a.c | a:[B | — | — | — | — | 键 a.a.g.a/b（public） | — | Map h | — |
| 0313 | a.a.f | **q** | a.a.e.a→impl e.b | j:I | f/g/h:F | a.a.e.d | a:[B | c | d | e | f:[B | h/i（private final） | a(II)Z | e.b.b=Chunk[1024] | e.c.a:[B |
| 0316 | a.a.e | **q** | 同 | j:I | e/f/g:F | a.a.e.d | b:[B | d | e | f | g:[B | i/j | a(II)Z | e.b.b | e.c.a |
| 0320 | a.a.f | **q** | 同 | j:I | e/f/g:F | a.a.e.d | b:[B | d | e | f | g:[B | i/j | a(II)Z | e.b.b | e.c.a |
| 0321 | a.a.f | **q** | 同 | j:I | e/f/g:F | a.a.e.d | b:[B | d | e | f | g:[B | i/j | a(II)Z | e.b.b | e.c.a |
| 0325 | a.a.g | **u** | 同 | l:I | f/g/h:F | a.a.e.d | b:[B | d | e | f | g:[B | i/j | a(II)Z | e.b.b | e.c.a |

**NibbleArray 归属锤法（§38 遗留腿补全）**：0327 写侧 `a(com.a.a.c)V` -c 序=Blocks←e、Data←g、SkyLight←h、BlockLight←i、HeightMap←j（ldc 串紧邻 getfield 对榫）；era 同构验证=0316/0325 `b(III)I`（getBlockData）读 d、`a(Block,III)I` AIR→e/SOLID→f（0313 平移一位=c/d/e）——声明序 data→sky→block 七件同形。0313 `a(II)Z` 比 h/i、0316+ 比 i/j（-c if_icmpne 双字段锤）；0227 ChunkPosition 键 a=x、b=z（provider `a(II)Chunk` 体内 `g.<init>(f,x,z)`+`a.a.g.a<<4` 走 x 腿锤）。

**0227 合成腿字节码背书（§38"留空"判决追锤）**：0327 读侧 `a(World,NBT)` 兜底链实锤——Data/Sky/Block `h(名)[B` 缺键=空数组→`NibbleArray([B)`→`a()Z` isEmpty→`new NibbleArray(blocks.length)` 重建；HeightMap 缺→`ifnull`→`new byte[256]`+Sky 重建+`a()V`（computeHeightMap）；TileEntities `j(名)` 缺→`ifnull` 跳。⇒ SaveAssemble 0227 件只写 xPos/zPos/LastUpdate/Blocks 四键，余键省略=合法触发再生成（勿写垃圾值）。

**实现切面（本批落地）**：①VersionTable 新十二槽（providerF/chunkArrayF/chunkMapF/chunkBlocksF/chunkDataF/chunkSkyF/chunkBlockLightF/chunkHeightF/chunkNibbleF/chunkPosXF/chunkPosZF/chunkIsAtM）——FingerprintLoader ops 键=字段名反射装载，未知键作废纪律在岗；②WorldOps.setBlock 单刀记 dirtyChunks（`Set<Long>` x<<32|z，仅游戏线程）；③新 op `saveexport`（args 可选 dirty:bool）=枚举 provider 环数组/Map→逐 chunk isAtLocation 校验（slot=x&31|(z&31)<<5 对榫）→五数组（0227 单 blocks）RLE 出 JSON detail（键名与 ChunkExport 读侧全同：x/z/blocks/data/skyLight/blockLight/heightMap）+header（versionId/time/spawn 三件/dirtyMissing 交叉账）；④storage 侧新 CLI `SaveAssemble <worldDir> <export.json> [seed]`：level.dat=Data{RandomSeed(J，seed 缺省响亮拒)、SpawnX/Y/Z(I)、Time(J)、SizeOnDisk(J=0)、LastPlayed(J=now)}+散件按 §38 模板 GZIP 落 `<b36(x&63)>/<b36(z&63)>/c.<b36(x)>.<b36(z)>.dat`；⑤无头腿=StorageTest 组装→ChunkExport 读回往返对榫（含 0227 省略键腿）。**era 六件 save 语义标注**：游戏内 save 链零=save op 维持 UNSUPPORTED（三重死负腿不动），外挂 save=saveexport+SaveAssemble 两件套，活体窗另批。

**⑥活体实弹批（2026-12-01，0313→0327 端到端闭环，用户目视确认）**：sidecar 起 0313（自动进界 a.a.f@1e3ed656）→place 四腿 OK（save=false 顶层，blockId 参数名教训=信封非 id）→**saveexport 全量 detail=9.6MB/986 件/零槽冲突/time=1976 int 腿/spawn 截断全中**；dirty:true 腿=17KB 仅含脏件 (0,0)（place 前=207B 空账正确）；getblocks 交叉=标记列 `1:1|4:1|50:1` 逐点吻合。**离线腿**：SaveAssemble 解包组装→ChunkExport 读回五数组 RLE 串逐键全等+标记 idx 值 1/4/50+火光 13 格对榫。**0327 实载两崩两修（新案底）**：
- **崩一 IOOBE**（`Entity.d→com.a.a.f.get(0)`）：缺 Player 进界=空 Pos 列表 get(0) 炸——**§38"Player 可缺"判决读侧翻案**（仅写侧成立），SaveAssemble 必合成 Player。
- **崩二 CCE**（`com.a.a.b→com.a.a.g`=NBTTagFloat→NBTTagDouble）：Player.Pos=**List(Double)** 非 Float（0327 已迁 double 坐标，World2 真件深 dump 锤：Pos/Motion=Double、Rotation=Float）——合成件类型错即进界炸，无头读回测不出（读侧类型宽容≠Entity 加载宽容）。
- **槽位案底**：0327 GuiSelectWorld 只列**固定槽 World1~5**（Indev 遗制，无 Name 键，javap 复核 0327 level.dat 写侧键集=§38 八字无 Name）——外挂世界交付=拷入 `saves\WorldN` 空槽（本批用 World4，残影 .corruptbak/.empty-r12b 不占槽）。
- 附带观察：崩一会话内 0327 曾自写 level.dat（SAVE_WORLD #3 进界即存）=读侧自愈假象，勿据此判"可缺"。
终态：用户目视 World4 出生点 (2,66,2) 石头+圆石+火把柱齐全，**B 档外挂 save 端到端成立**。StorageTest Player 必写+Pos=Double 型腿+run.ps1 全绿收口。

**⑦era 自读自写判决（用户质疑"无存档时代自读自写未验"→静态全扫坐实）**：era 六件**同版游戏侧读回=结构性不可能**，三重证据——①World 构造器**无参**（0313 `a.a.f()`、0227 `a.a.e()`——不接 File 不接目录，0327 才有 `(File,String)V`+saveDirectory w）；②World+IChunkProvider+LoadOrGenerate 三类 `javap -c` **零字符串常量、零 java/io 引用**（无 level.dat 无 .dat 无读流）；③六件 client 全包（a..r）零 `level.dat/saves/FileInputStream/GZIPInputStream` 命中（仅游戏目录 File(String,String) 构造，无读腿）。⇒ **era 六件外挂 save 语义恒=跨代升级桥**（最早 reader=0327，本批已实载闭环），非本版续玩档；若需 era 内存级"自读自写"闭环，唯一通路=agent 中介 import 腿（saveimport op：组装件→回写 era 内存 chunk→再 saveexport 逐键全等），属新 op 另批。此前"活体窗另批"表述欠精确，勘正。

**⑧saveimport 兑现批（2026-12-01，L-47，§22⑤ LOAD 腿落地+活体自读自写闭环）**：新 op `saveimport(dir)`——读 0327 格式世界目录（level.dat+散件 c.*.dat，SaveAssemble 输出同形）→`Chunk(World,byte[],II)` public 构造器（§22① 六件全在位）+`NibbleArray(int)` 构造器+反射写 private byte[]（六件无 (byte[]) 构造器=0327 独有腿）→五数组回灌→**provider 字段换 Proxy(ICPI)**（§22⑤ 零新字节码注入：b(II) 缓存命中回注入件、miss 调原 LOSG 入缓存=顺带治好原版失忆；a(II)Z 命中或委托；第三腿 a()V/a(ICPI,II)V 纯委托；方法按 (II)+返回型分派=接口仅 2~3 法且字母五件恒定，**零新表槽**，ICPI 类=providerF.getType() 免钉）。回灌腿=setTime/setSpawn 复用。**MAX_FILE=4096 实锤**（CommandChannel L38）=单件 17KB 走命令通道物理不可行，磁盘读路线=唯一解（§22⑤ 架构预判兑现）。两坑两修：①`IllegalAccessException`（e.c=包私有类，**public 成员≠类可访问**）→chunkCtor/nibCtor setAccessible；Proxy 委托腿同防（按实现类 getMethod+setAccessible）。②saveexport 取序=**缓存优先**（Proxy 装闸后环上同坐标旧件被 provider 路遮蔽=不可达死件，先环后缓存会把"新世界地形"当账导出——首跑 diff=774 实锤；改缓存优先+环补集后 **diff=0**）。活体锤（0313 新会话，world_full4=上批 0327 实载同款组装件）：import **986/986 零跳过**（time=6139/spawn(0,64,0)/RandomSeed=20261201 回显）→getblocks (2,64..72,2)=`9:1|0:1|1:1|4:1|50:1|0:4` 标记柱原样（游戏经 Proxy 读到注入件）→再 saveexport **986 件逐键全等 diff=0**（newOnly=2=import 后新生成件）→**用户目视 (2,66,2) 石头+圆石+火把柱在位**。附带案底：era 件坐标含 `268435455`=-1>>>4（游戏负坐标无符号移位怪癖，导出/组装/导入三段自洽透传，非我方 bug）。0227=CPG.h map 直塞腿未做（本批 require chunkArrayF 响亮 UNSUPPORTED，另批）；噪声种子腿（Perlin 2²² 枚举=跨会话未落盘区块地形复现）另批，RandomSeed 本批只记账回显。run.ps1 **57/57 GREEN**（取序修复后复跑）。§22⑤ 判决"注入架构定稿待活体批兑现"→**兑现完成**。

**⑨脏件保留腿兑现批（2026-12-01，L-48a，§22⑤ 高危点收口）**：用户点破=era 懒生成下**走过/改过的 chunk 被 LOSG 环数组覆盖即永失**（saveexport 只导环快照，dirtyMissing 只能宣告不能救；未改件驱逐无损=48b 噪声腿再生）。零新钩方案两刀——①**装闸全扫**：saveimport 首次装 Proxy 前 `retainRingDirty` 扫环，"已脏且未入缓存"件五数组**引用接管**入 `RETAINED`（`TreeMap<pack,Retained>`，导出序确定；旧件脱钩后快照=唯一持有者，零拷贝）；②**miss 驱逐抓件**：ProviderHandler `b(II)` 缓存 miss 委托前 `retainEvicted(x,z)` 查即将覆盖槽 `(x&31)|((z&31)<<5)` 旧件，脏且未缓存未保留→快照入 RETAINED（Proxy 会话内后装的脏件必经 setBlock→provider 已入缓存，miss 腿=装闸前存量+防御网）。saveExport 枚举=**环∪cache∪RETAINED**（emitted 去重，cache 优先），新增 `retained:N` 计数；dirtyMissing 语义收窄=仅"保留腿装闸前的历史驱逐"。resolve 清账同 DIRTY_CHUNKS（跨代数组引用必须脱手）。零新表槽（复用 chunkArrayF/posX/posZ/五数组面）。活体锤（0313 新会话）：place (3000,100,3000)=50 入环 slot 891（chunk 187,187 脏账）→saveimport 986 件装闸（RETAINED 收 187,187）→getblocks (5040..5055) 强制生成 chunk (315,315)=同 slot 891 覆盖驱逐→saveexport dirty=true=**chunks 含 (187,187) 且 RLE 有 50、retained:1、dirtyMissing:[]**；游戏内原位读回 id=0（环再生失忆=预期，地形复现归 48b，账目已由 RETAINED 保住）。run.ps1 **57/57 GREEN**。

**⑩噪声种子腿取证批（2026-12-01，L-48b 前置，§22⑤"实 jar 字段字母活体批钉"兑现）**：五件 jar 全量 `javap -p -c` dump（%TEMP%\mcsave\noise_all_*.txt）+0313 逐层解剖——**链**：World.q=`a.a.e.b`(LOSG，字段 `ICPI a`=→CPG、`Chunk[] b`=环)←ctor `new e.b(new e.e(this))`；**CPG=`a.a.e.e`** implements ICPI(`a.a.e.a`)：`Random a`/`World b`/**Octaves `c..h` 六实例**（§22⑤ 树面 c..h 实锤）；**Octaves=`a.a.c.a.c`** extends base `a.a.c.a.b`（**无参构造器零 Random 消费**=replay 起点干净）：`Perlin[] a`/`int b`，public `(int)V`→this(new Random(),i)，**private `(Random,int)V`**：super()→b=i→new Perlin[i]→循环 new Perlin(random)；**Perlin=`a.a.c.a.a`**：`int[] a`(512)+`double b,c,d`，public `(Random)V` 消费序=**b=nextDouble×256 → c → d**（字段名序=消费序）→nextInt(256) 洗牌 256 轮。0316/0320/0321 同形（字母同 0313），**0325 树=a.a.a.b.\*（Perlin=a.a.a.b.a）字母分叉形同**⇒**判决=结构发现零新表槽**（从 provider 实例类型形状走链：provider 字段值→其类含"数组字段且元素类含≥3 double"的字段=CPG；先例=ICPI 免钉/Block[] 免钉）。**还原数学**（SeedBench 已验 6ms/枚）：unpack(d)=(v>>>26, v&MASK26)，v=(long)(d*2^26*2^26)；枚举 s1 低 22 位使 next(s1)>>>26==hi2 且后续 s3..s6 高 26 对齐 y/z → s1=构造期状态；**replaySeed=((s1−ADD)×MULINV & MASK48) ^ ADD**（MULINV=0xDFE05BCB1620L=0x5DEECE66D mod 2^48 逆元），new Random(replaySeed) 首 nextDouble 即命中 s1。**实施设计**：agent 新类 NoiseSeed（capture(provider)→long[] 按 CPG 字段名序；replay(provider,seeds)→private(Random,perlen) 重放换字段）；saveexport detail 加 `streams`+`streamOrigin`；SaveAssemble 写 level.dat `Data.MCA{Origin(S),Mode(S=captured),Streams(List<Long>)}`（RandomSeed 记账值照写=§22⑤ 两制判决）；saveimport 读 MCA→装闸前对裸 LOSG replay。验收=同 Streams 重进未落盘坐标 getblocks 逐位等旧会话。

**⑪噪声种子腿兑现批（2026-12-02，L-48b，§22⑤ save 线收口第二腿）**：**⑩ 数学两处勘正**（本批单测恒等+往返双钉）——①MULINV 真值=**0xDFE05BCB1365L**（⑩誊写 0x…1620 有误，牛顿迭代重算+`MULT*MULINV & MASK48==1` 钉）；②末步 XOR 常数=**MULT(0x5DEECE66D) 非 ADD(0xB)**——`Random.initialScramble` 是与**乘数**异或，replaySeed=`(((s1−0xB)×MULINV) & MASK48) ^ 0x5DEECE66D`。⑩"unpack(v>>>26,MASK26)"表述按 JDK 实码校正为 nextDouble 位形=`(next(26)<<27)+next(27)`（hi=v>>>27 26 位、lo=v&MASK27 27 位），枚 s1 低 22 位+s2..s6 五段校验，实测 2ms/枚。**实施**：agent 新类 `NoiseSeed`（结构发现零新表槽：provider 起 BFS 深度≤2、字段名序、java.\* 跳、IdentityHashMap 环防护——LOSG→CPG→World→LOSG 回边实形已防；Perlin 判据=实例 double 字段恰 3+声明构造器 (Random)V；capture=读三 double→recoverSeed→long[]+origin 指纹；replay=同序遍历 `new Perlin(new Random(seed))` **原位替换数组元素**（三 double+洗牌数组全等，比 ⑩"private(Random,perlen) 重放换字段"更简且免 Octaves 构造器反射）；形状/计数/指纹不符=Rejected 响亮）；`WorldOps.saveExport` 非 mapMode 段加 `streams`+`streamOrigin`（capture 对象=裸 LOSG，proxyActive 已解回 delegate；0227 mapMode=跳过不炸账）；`SaveAssemble` 写 `Data.MCA{Origin(S),Mode(S=captured),Streams(List<Long>)}`（无 streams 键=不写，L-46/47 组装件零变化）；`WorldOps.saveImport` 读 MCA→装闸前对裸 LOSG replay→detail 回显 `streams:N`（无 MCA 段=静默跳过）。**无头**：新 NoiseSeedTest（MULINV 恒等/64 种子含极值往返逐位等/非流 double=NO_SEED 负腿/伪 LOSG-CPG-Octaves-Perlin 树 capture→异种子树 replay 全等（三 double+int[] 512）/replay 后再 capture=同 streams 幂等腿/回边防护/无形状+计数+指纹三响亮负腿=339 断言）+StorageTest +MCA 往返正负腿——run.ps1 **58/58 GREEN**。**活体（0313 双会话）**：真 jar 结构发现一击命中 `net.minecraft.a.a.c.a.a`（=⑩ 0313 字母预判）streams=**53 枚**；会话 A getblocks (80000,58..73,80000)→同槽 (5032,5000) 驱逐（slot=(x&31)|(z&31)<<5=396 实锤）→saveexport（目标件不在导出=驱逐生效）→SaveAssemble 896 件+MCA→会话 B（新 JVM）：**控制腿** pre-import getblocks≠T_A ✓（证 era 无种子真随机、本腿有必要）→再驱逐→saveimport `streams:53` 重放→post-import getblocks=**4095/4096 逐位等**，唯一差异=1 格 id 37 花。**花案根因（dump 实锤）**：CPG.b(II) 装饰选取链偏移 353（`getstatic x.R`=id 37 花类 ad）在 **456 `setSeed(chunkX*13871+chunkZ)` 之前**消费 CPG 字段 `a=new Random()`（50688 无种子构造=会话历史制）→该路径跨会话**原理性不可复现**（非本腿 bug，era 无世界种子架构边界；坐标制腿=树位 475/497 nextInt 在 setSeed 后=本批全等）。**判决**：§22⑤ 噪声种子腿=Perlin 地形（高度图/洞穴/矿石坐标制散布）逐位复现**兑现**；装饰 pre-setSeed 随机腿=另批候选 **L-48d**（CPG.a `Random.seed` 字段直读捕获/装闸时还原=保"save 点之后新生成区块"连续，save 点前已驱逐件原理性不可恢复）。**台架勘**：outbox id 跨会话复用=假绿源（A2 首跑读到上一会话残留响应 loaded=1018 暴露）→run id 一律带时间戳；游戏必须 Shell run_in_background 起（脚本内 Start-Process 随脚本进程树被清）；wait_tick 就绪判=TICK≥200（WORLD_CREATED 行存在但 tail 窗会被冲掉，全量扫或 tick 闸皆可）。

## 40. L-48c GUI 存盘劫持兑现批（2026-12-02，§24 v3 定稿兑现=save 线用户操作收口）

**形制取证（sig-2010*.txt 六件对账+0313 jar `javap -c` 三 dump）**：GUI 类字母**六件全同**（GuiLoadLevel=`c.e` extends `c.i` implements Runnable、GuiSaveLevel=`c.o` extends c.e、GuiNameLevel=`c.p`、Button=`c.r`、GuiScreen 基=`c.i`（b=mc/e=controlList）、Gui 基=`c.k`、Minecraft=`client.d`（o=currentScreen/p=loadingScreen/z=mcDataDir 六件同字母）、LoadingScreenRenderer=`client.a`）——唯 **0316 updateScreen=`d_`**（余五件 `e_`，0325 同 `e_` 但见下）。c.o **不覆写** actionPerformed（单钩 c.e 覆盖两屏）✓ §24 预判；c.o.openLevel(int)=`mc.a(new c.p(this, 槽名, slot))`=GuiNameLevel 唯一消费腿 ✓。**client.a 两腿判语**（0313 码实锤）：`a(String)V`=设字段 c（上行 title）+复位 2D 投影**不自绘**=displayProgressMessage；`b(String)V`=设字段 a（下行）+dirt 背景+双行绘制+`Display.update()` 同步自绘=displayLoadingString。两方法皆 `mc.A` 门（渲染未就绪抛 client.o）=进度屏调用包 try 记 GUI_PROGRESS_SKIPPED 非致命。

**REPLACE 注入模式（新纪律条目）**：Transformers 第 5 模式=方法体整体替换（`ALOAD 0/ALOAD 1/INVOKESTATIC onAction(Object,Object)V/RETURN`，原指令/异常表/标签全不转发；发射直写 writer=MethodVisitor 无 delegate 自发射空转新案底）。戒律"命令执行面零注入"边界重申=GUI 第四通道非 ops 命令面（§24 价值定位背书）；无分支无帧=era major<50 old verifier 合法（InjectTest defineClass 过闸实证）。fromTable 守门：REPLACE 仅 GUI_ACTION 键可用。

**两刀落地**：GUI_SCREEN=c.e.e_()V|17|1|**ENTRY**（updateScreen 首帧喂：setLevels 假数据腿游戏线程化、空槽喂 "-" 借基类 enabled=false 腿→喂后文本覆写 **"- empty -"**=用户判决 0327 GuiSelectWorld 语义、button[5] FileDialog 腿喂后压隐——基类 setLevels 尾会置显故必须回手）；GUI_ACTION=c.e.a(c.r)V|20|1|**REPLACE**（actionPerformed 全权分接：槽 0-4=save 屏 doSave（关屏→tick drain：进度屏"Saving level"/"Writing.."→saveExport→MiniJson→SaveAssemble 直写 saves/WorldN；**Origin 冲突永不覆盖**=改题预警屏留开）/load 屏 doLoad（关屏→drain：进度屏→saveImport 换 provider，他代/原生件照读+预警）；id=6 Cancel=displayGuiScreen(父屏)复刻；k 门/死服务器腿/n 一次性/EDT 链随原体弃）。**GuiHijack 结构发现零新表槽**（§39⑩ 先例）：mc 字段=类型含 displayGuiScreen 形状法（void 单参=屏祖先型）、controlList=唯一 List、title=名序首 String（isSave=前缀"Save level"——reject 改题保前缀防污染）、父屏=类型=屏祖先的声明字段、setLevels=唯一 void(String[])、按钮 id=名序首 int、visible=**槽0 假/Cancel 真**判别。**首案翻案实锤**：初版按 §24"initGui 后 [5] 已隐"设 [5]/Cancel 判别——真身 c.e.b() 码只隐槽按钮（`r.d=0` 仅见槽循环），[5]/Cancel 皆构造默认 true/true→活体首开屏 `GUI_HIJACK_DISABLED Rejected: visible field not discriminable` 响亮停用法则生效（屏回原死 UI 零崩）→判别腿改 slot0 vs Cancel 后活体复跑干净。

**五件 JSON 钉双钩**（0227/0313/0316/0320/0321；**0325 挂账不钉**=jar 不在盘、setLevels 码形未验，宁缺毋滥）；liveSeed=World 的 java.util.Random 字段 `seed` 直读 ^MULT&MASK48 还原（JDK8=AtomicLong 载体/JDK9+=long，Number 通吃；此值仅 level.dat 记账位，逐位复现真身=MCA Streams）。build/run 纳入 java/storage 源（agent jar 含 SaveAssemble=游戏内盘写腿门票）。**无头**：rootgui 假类包（c.k/c.j/c.r/c.i/c.e/c.o/client.a/client.d 形制复刻，方法 access 恒真身、字段宽 public 供跨包驱动）+GuiHijackFeedTest 21 断言（三态槽探测/喂屏/空槽禁点/[5] 隐/Cancel 回父屏/拒写零提交/load 关屏提交/liveSeed 正反腿）+GuiHijackInjectTest 9 断言（双钩织入日志/verifier 过/原方法体弃证/注入腿触达证据）=run.ps1 **60/60 GREEN**。**活体（0313）**：transform 日志 `REPLACED json:inf-20100313:GUI_ACTION @ net/minecraft/client/c/e`+hooks 日志 `GUI_FEED save=false slots=11111 ours=00000 saves=default instance\saves`（台架旧件全在=foreign/原生态正确回显）零 DISABLED 零异常，TICK 正常推进。**待目视**（用户窗）：Esc→Save/Load level 五槽在屏、写槽后 saves/WorldN 件集、进度屏串。仍挂：0325 GUI 双钩、L-48d 装饰随机腿、0227 map 直塞、坐标走查、Classic/Indev 带回扩、T 键 Chat。

## 41. L-48e GUI 劫持落地缺口调研批（2026-12-02，只调研不落地，等用户判决）

用户点破两缺口=④Delete World 语义（0327 有、era 屏无）、⑤标题面 Load level 点五槽（现实现=capturedWorld null→GUI_LOAD_ERROR 静默失败）。调研判决如下。

**⑤载体进界腿=低风险，推荐落地**。取证链：标题面=**`c.d`**（GuiMainMenu："Generate new level.../Load level../Game over!/Score:"，new `c.e(this)` parent 非 null ✓ Cancel 回标题天然正确）；`c.d`+`c.b` 是 c.e 唯二构造方（全 jar 扫描）。**`client.d.a(IIII)V` 五件码实锤=空世界 stub**（0227/0313/0316/0320/0321 全=四参全弃→`a((World)null)`→`System.gc()`→`new a.a.c.a()`→`new World()`→setLevel；0325 无 jar 待验）——`a.a.c.a`=**空类 NullSource**（零字段零网络腿=无连接风险）；era 史实=Infdev 0313~0321 "Generate new level" 进空世界（真生成 0327 才回）。**推论**：载体=瞬时空界（无生成等待/无进度屏依赖），`mc.a(IIII)` 同步进界→LOAD_WORLD 钩 capturedWorld 即更→同帧或 submit saveImport(WorldN) 换 provider=**零闪烁标题面进 WorldN**。改动面=GuiHijack ~40 行（createWorld 方法形状发现=void 四 int 参、onAction load 分支 null-world 载体腿、drain 次序）+FeedTest 假类补 a(IIII) 腿+活体目视。风险表：0227 World=a.a.e 同 stub ✓；0325 随 GUI 双钩同批挂账。

**④Delete 按钮=中风险，交互设计先行**。era 屏无选择态（槽点击=立即动作）→Delete 需**删哪个槽**语义=推荐三击状态机：点 Delete→ARM（title="Delete which? click slot"）→点槽 N→CONFIRM（title="Click WorldN again"）→再点同槽=执行；Cancel/换屏=出态。技术腿：(1) `new c.r(x,y,id,text)` 构造参序=从既有按钮 e/f 字段实读复用（免码形取证）；(2) 布局=d/6+192（Cancel 下）；(3) 渲染/点击零新钩（REPLACE onAction 全权+controlList.add 即路由）；(4) **保护腿需 WorldOps +1 静态 `lastImportDir`**（saveImport 现不记来源=当前挂载世界拒删无据）；(5) 递归删手写字节（era 保守，勿依赖 Files.walk）；(6) 删后重喂=lastFed/slotState 清一行。改动面≈GuiHijack +120 行+状态机测试 3 断言+活体目视；风险=状态机与 48c 既有 feed 幂等腿交叠、误删 UX（三击可接受度=用户判决）。**两案共同前置**：0325 形制补验（jar 需回盘）。判决点：⑤先落？④三击方案 accept/reject？

**④追加判决（用户问"必须新造对象？"）**：不必——button[5]（"Save file.../Load file..." FileDialog 死腿）劫持后已压隐，**复用 [5]**=置显+改文本 "Delete World"+onAction id=5 路由删除状态机=零新按钮对象、零 controlList 结构改动。§41 的 new c.r 参序取证腿作废。

**⑥活体 bugfix 批（2026-12-02，用户目视发现）**：Save level 点空槽=World4 目录不生成。日志判决链=`GUI_FEED save=true`→`SUBMIT`→`GUI_SAVE_ERROR dir=World4 java.lang.IllegalArgumentException: size`——**根因=GuiHijack.doSave 误用 MiniJson**（命令通道信封协议解析器：4KB 总长闸+拒数组+256 串闸，MiniJson:27 "size"），saveExport detail=数百 KB+chunks 数组必炸；CLI 线（L-46 起）一直用 **SaveAssemble.parse**（storage 侧 detail 专用全支持解析器，public，L219 注释"object/array/string/整数/bool/null"）。修复=doSave 改 `SaveAssemble.parse(json)`；回归腿=GuiHijackFeedTest +2 断言（400 元素数组大 JSON：SaveAssemble.parse 过+MiniJson 必炸=旧 bug 证据）=run.ps1 **60/60 GREEN**。另活体观察：saves 实际根=`Roaming\.attic\default instance\saves`（launcher 实例目录，非 .minecraft）；`slots=11101 ours=00000`=台架旧件全 foreign/原生（拒写预警腿用户窗已见 ✓）。

## 42. L-48f sidecar 竞态压制批（2026-12-02，活体 "not discriminable" 根因源码实锤+每帧压制落地）

**活体现象**：⑥修复后重开 Load level 屏=`GUI_HIJACK_DISABLED: visible field not discriminable`（30570ms）。静态推理撞墙（真身 initGui 尾 `get(5).d=0` 形制应可判别）；用户点破=**legacyfix-attic sidecar 复活 listmaps.jsp**，劫持面在 listmaps.jsp **之前**=回包时序不可抢。

**sidecar 源码实锤（E:\4k\github-projects\legacyfix-attic，本窗直读）**：
- **劫持层=JVM 内 URL 协议层非真网络**：`GameArgs.java` L276-278 在游戏 JVM 内、Minecraft 主类前 `URL.setURLStreamHandlerFactory(new LegacyURLStreamHandlerFactory())`（除 `lf.proxy.disable`）；`URLHandlers.matchHandler` 按正则派 `LevelListHandler`（每次请求 new）。
- **回包零延迟+一次性**：`LevelListHandler.prepare()` 构造器同步读 `<gameDir>/levels/levels.txt`（无文件=`"-;-;-;-;-;"`）进 ByteArrayInputStream，`getResponseCode()`=200 直返→c.e "网络线程"几 ms 内完成 `setLevels`（槽+[5] 全置显，`c.o.a(String[])` 覆写形制）——**可早于首帧 updateScreen**=首帧喂一次必输的结构性原因；每屏实例仅一次请求（initGui 起线程读完即死）→**每帧压制在回包后 ≤1 帧收敛**。
- **在线分支**：`LevelProxyConfig` 若 `legacyfix/level-server.txt` 配 Online（betacraft.uk）=真网络回包，竞态窗口更宽；每帧压制同样覆盖。
- **两个世界**：五槽回包源=levels.txt，与 `saves/WorldN` 无关——MCA doSave 直写 saves 从不更新 levels.txt=覆盖冲突**必然**非偶发。
- **原生 Delete 语义旁证**：`LevelSaveHandler` L51-53=POST `levelName="---"` → 删 `levelN.dat`+回写 levels.txt；MCA 不走该链=Delete 执行腿必须自删 saves/WorldN 目录（与④复用 [5] 判决兼容）。
- **逃生门（记录不采纳）**：`lf.proxy.disable` 令 sidecar 不装工厂→listmaps.jsp 走真网→minecraft.net 已死→无回包。依赖外部 launcher 配置不可控。

**修复=三级稳健+每帧压制（GuiHijack 重构）**：feed 拆 `tick/probeAndApply/apply`——apply 每帧重喂（纯反射零 IO，盖掉网络线程任何回包）；probe 1s 节流刷盘态（`lastProbeMs`）；visible 判别失败**不再整屏 DISABLED**，退化为 [5] 改文 "(off)" 标记+`GUI_VISIBLE_UNDISCRIMINABLE` 日志（REPLACE onAction 已让 id=5 永不路由=危害根除，隐藏仅 UX）。

**④确认屏判决（用户澄清问"Delete 后面确认屏是否要造新对象"）**：**不需要**——同屏状态机=title 改文（ARM="Delete which? click slot"→CONFIRM="Click WorldN again"）+onAction id=5 分支，复用 button[5] 零新按钮、零新屏类；唯一需造对象的方案（agent 生成新 GuiScreen 字节码）判定无必要。

**测试**：FeedTest +竞态退化腿（槽全显喂入→无 DISABLED+有 UNDISCRIMINABLE+[5] 含 "(off)"+空槽 "- empty -" disabled）+每帧压制腿（`setLevelsFake` 晚到垃圾包→同屏第二帧盖回 "World1"）；假类补 public `setLevelsFake` 包装（真身 `a(String[])` protected 跨包不可直调）。run.ps1 **60/60 GREEN**（FeedTest 28 checks）；jar javap 实锤含 tick/lastProbeMs/SaveAssemble.parse/fallback 串。**活体复测欠**：Save 空槽出目录+五槽不被回包覆盖（用户窗）。

**⑦活体复测窗双结论（2026-12-02 同日续）**：压制腿**活体成立**——hooks 日志 GUI_FEED 以 ~1s 节律连刷（probe 节流形制）+零 DISABLED+零 UNDISCRIMINABLE（本窗 visible 判别成功）+sidecar 回包未再翻盘。新 bug 第二发=`GUI_SAVE_ERROR dir=World4 java.io.IOException: export missing/invalid time`（时间线=Generate new level 进空界→暂停菜单 Save level→SUBMIT→炸）——**根因=GUI 腿绕过 CommandChannel**：`WorldOps.resolve(world.getClass())` 唯一调用位在 CommandChannel L294（CLI 命令处理腿），GuiHijack.doSave 直调 saveExport=resolve 从未跑→`worldTime/spawnX/Y/Z` Field（仅 resolve 内赋值）=null→saveExport L2778 `if (worldTime != null)` **静默跳 time 键**→SaveAssemble.reqLong 炸。上一窗未暴露=该会话先跑过 CLI op（resolve 已触发）。修复=doSave/doLoad 入口自触发 resolve（`resolved` 幂等短路，单会话单代零跨代风险；doLoad 同病=saveImport L3151 time 回灌静默跳）。回归=run.ps1 **60/60 GREEN**（FeedTest 无活体世界=早退路径不触 resolve，既有腿零扰动）+jar javap 双 `WorldOps.resolve` 实锤。教训入戒：**第四通道=旁路一切 CLI 前置**（resolve/清账/门闸），新调用面必须自证前置完备。

**⑧复测窗双案两修（2026-12-02 同日续，用户截图+日志）**：save 腿活体兑现=`GUI_SAVE_OK dir=World4 chunks=588 seed=141616142623436 ms=1797` ✓。但日志揭两案：
- **案一 CCE 整屏 DISABLED**（138478ms `GUI_HIJACK_DISABLED IAE: ClassCastException@2ab4dcd1`）：shape 全局一份按**首喂屏类**解析——本窗首喂=save 屏 c.o，`setLevels` 解析到 c.o 覆写体（真身实锤：c.o.a(String[]) 覆写），用户切 load 屏（c.e 实例）`Method(c.o).invoke(c.e)`=JDK field/method accessor 的 `IllegalArgumentException(CCE.toString())`。修复=**shape 按屏类缓存**（`IdentityHashMap<Class<?>,Shape> shapes`，feed/tick/act 全走 per-class；父子屏各解各的，era 两屏类封顶）。回归腿=FeedTest 先喂 o 再喂 e 断言无 DISABLED+load 屏 feed 成功。旧窗未炸=首喂恰为 load 屏（父类形制对子类实例兼容）。
- **案二 存盘自锁**（`ours=00000` 贯穿全窗）：`MCA.Origin`=streamOrigin（**噪声流来源类名**，L-48b 语义）被 ours 判别误当版本 ID 比 versionId=恒 false→**自己刚存的 World4 在 save 屏被当 foreign 永拒**（再点=REJECT "foreign, kept"）。修复=SaveAssemble MCA 段新写 `Version`=export.versionId（代际键独立，Origin 键语义不动）；probeSlot ours 改读 Version（无 Version=旧件/他生态=foreign 保守预警）。回归腿=StorageTest `MCA Version=export versionId`+FeedTest `ours via MCA.Version`。
- **台架案底**：StorageTest Version 腿首红=run.ps1 对 `storage\out\classes` **陈旧编译件**跑测（storage 源改了但 out\classes 未重编）——修复=run.ps1 StorageTest 前重编 storage 源入 $stg（与 agent 源同纪律）。run.ps1 **60/60 GREEN**（FeedTest 31 checks）；jar javap 实锤 shapes 三用位+SaveAssemble ldc "Version"。
- **截图 UX 说明**：`Save file... (off)` 显示+可点=UNDISCRIMINABLE 退化腿设计行为（59084ms 判别失败=sidecar 回包早于首喂，槽0/Cancel 布尔全 true 无从判别）；点击 id=5 被 REPLACE onAction 吞=无害。CCE 修后 load 屏 shape 独立解析，判别窗口按屏各自赌=退化腿继续兜底。

**⑨幽灵按钮案（2026-12-02 同日续，用户 Load 屏截图：[5] 有框无字）**：真身字节码三链定谳——①绘制腿 `c.r.a(c.d,II)V` 首行 `if(!d) return`=d=false **完全不绘制**（截图有框≠压隐态）；②disabled 样式腿 `c=false→state=0` 文本色≈底色=**视觉无字**（截图真身）；③基类回包腿 `c.e.a(String[])` 对 names="-"（levels.txt 缺件默认="-;-;-;-;-;"）置 **slot.enabled=false + slot.visible=true + [5].visible=true**——enabled 字段恰满足旧双约束判别式（槽0假∧Cancel真）→`btnVisibleF` **误钉 enabled**→apply 压隐腿变禁用腿=幽灵。两屏形态对榫：save 屏 c.o 覆写不动 enabled（回包后 slot 双 true=判别失败 fallback 改文 ✓ 前截图 "(off)"）；load 屏基类动 enabled（首喂晚于 "-" 回包=误钉窗）。修复=**三约束判别**：槽0假∧Cancel真∧**[5]假**（initGui 尾 `get(5).d=0` 史实背书；[5].enabled=构造默认恒真永拒误钉）；回包后全 true=真不可判别→正确退 fallback。回归腿=FeedTest "-" 包伪装三断言（[5] 保 enabled+改文 fallback+无 DISABLED）=**34 checks**；run.ps1 **60/60 GREEN**；jar 实锤 btn5= 日志串。判别日志升级（含 btn5 双值=三约束现场可复盘）。

## 44. L-48i 载体进界腿兑现批（2026-12-02，⑤落地=GUI load 旧界残留翻正）

**用户活体点破**：GUI load（旧界内 saveImport 换 provider）后**旧世界渲染残留**=渲染器 display list 不随 provider 换重建。此缺陷=④⑤调研中"载体进界完整语义"判决的实证门票——**旧界内换 provider 路线作废**。

**正解链（字节码+活体双证）**：`client.d.a(IIII)V`=Generate new level 同链（a(null)→gc→new NullSource+new World()→a(World)）——**渲染器全量重建+玩家重建走原版进界腿**（用户前窗活体走通=launcher 环境 documentBase ?n=&i= URL 腿可过）；a(World)=LOAD_WORLD 钩宿主=capturedWorld 即更。GUI load=**先 a(IIII) 同步进瞬时空界，再 saveImport(WorldN) 注入新世界**=零闪烁+渲染器账全清。

**落地（GuiHijack）**：Shape+createWorld；discover 形状发现=mc 类 `void m(4×int)`（唯一形，零新表槽；缺=Rejected 响亮停用）；doLoad 重写=carrier invoke(0,0,0,0)→capturedWorld 检查（null=GUI_LOAD_ERROR carrier world not captured 响亮）→resolve→saveImport(新世界)。假类 d 补 a(IIII)+carrier 计数；FeedTest load 腿+`carrier a(IIII) invoked (no in-place provider swap)` 断言（无头=钩不跑 capturedWorld null→响亮 ERROR 但 carrier 必达=旧路线弃证）=**35 checks**；run.ps1 **60/60 GREEN**；jar javap 三 createWorld 用位实锤。

**活体窗欠**：Load level 点占用槽=进界后画面=WorldN 地形（无旧景残留）；foreign 预警照旧。附带观察点：carrier 空界 spawn=(0,0)+saveImport 回灌 spawn/time——玩家位置=引擎 spawn 点（World 字段回灌后新生效；已建玩家不搬=可接受，走回去）。

**L-48i2 标题界面回弹案（同日续，用户截图+猜测双实锤）**：载体验证新 bug=Load 完回标题界面。用户猜=`theWorld==null 条件触发一次造标题界面`——字节码证实：run() 主循环顶部守卫 `if (screen==null && theWorld==null) displayGuiScreen(new c.d())`（标题期 theWorld 恒 null，act 关屏→drain 间隙恰触发）；且 `a(World)V` setLevel 腿自身**从不关屏**（无 displayGuiScreen 指令——原版 Create! 链=actionPerformed 同帧同步调 a(IIII)，守卫无隙可乘，drain 路线必须自收尾）。修复=doLoad **finally 同帧压 displayGuiScreen(null)**（成败皆关，此后 theWorld!=null 守卫永不再触发）。回归腿=FeedTest 模拟守卫立菜单（mc.shown=parent）→onTick→断言菜单被关=**36 checks**；run.ps1 60/60；jar 实锤 GUI_LOAD_CLOSE_SKIPPED 串。

## 45. L-48j Delete World 落地批（2026-12-02，④判决兑现=GUI 三件套收口）

**⑤活体闭环**（用户确认）：标题面五槽=载体进界完整语义已验（渲染无残留+不回弹）。本批=④Delete World（§41 追加判决=复用 button[5]+同屏状态机+零新对象 兑现）。

**设计**：load 屏 [5] 改挂 **Delete World 入口**（REPLACE onAction 已让 FileDialog/EDT 腿死=零危害；[5] 可见性由每帧 setLevels 基类腿自带 `get(5).d=true` 背书=零额外码）；save 屏 [5] 维持弃用（压隐/"(off)"）。**三击状态机**（armState 屏→null/-1/0..4）：点 [5]=ARM 选靶（题改 "delete: pick a slot"）→点占用槽=CONFIRM（题改 "delete WorldN? click again to confirm"）→再点同槽=执行；[5] 再点=解除（第四击=取消）；Cancel=解除+回父屏；空槽点击 ARM 态=忽略（target 不变）。执行=drain 游戏线程 `doDelete`：**保护腿=仅拒删当前加载界**（World 类 File 字段=目录比对，0618 §1 形制；读不到=保守拒删宁可不删不可删错；删他槽合法=0327 语义）；递归 deleteTree；删后 slotState.remove=下帧强制 reprobe+GUI_FEED 记账（forced 标志修复=st 重赋值后 null 判恒 false 的自伤）。

**测试案底（45 checks 两轮翻红）**：①保护腿首红=**probe 1s 节流假绿**——重建 World2 后屏态仍"空槽"→点击被正确忽略（设计行为非 bug）→测试用 resetForTest 等价节流过期；②race 腿 "(off)" 断言翻正=load 屏 [5] 现恒 Delete 文本（fallback 改文腿只剩 save 屏）；③Delete 执行腿三击+dir gone+reprobe `slots=10100`+保护 REJECT+dir survives 五段全钉。run.ps1 **60/60 GREEN**；jar 实锤 armState 用位。

**GUI 三件套状态**：save ✓（World4 活体出目录）、load 载体 ✓（渲染+回弹双修）、Delete ✓（本批）——**L-48c GUI 劫持线全面落地，活体窗欠 Delete 复测**（标题面三击删槽=目录消失+槽回 "- empty -"）。

## 46. L-48k 0327 确认屏移植批（2026-12-02，用户"还是喜欢0327那种方法"）

**判决（AskUserQuestion 收口）**：Load 屏槽点击**保持单击=载体进界不动**、Save 屏不动；**只移植 0327 Delete World 的确认屏体验**（GuiConfirmWorldDelete 的 Yes/No 双按钮）。同屏状态机零新对象兑现（§41 判决沿用）：确认态=`[5]` 改文 **Yes! Delete WorldN** + `Cancel` 改文 **No** + 屏题 **0327 原文 "Are you sure you want to delete WorldN?"**。

**新流**：idle 点 [5]→选靶（"delete: pick a slot"）→点占用槽→**确认态**（换靶只认点槽，**执行只认 Yes**——确认态点槽=换靶非执行，弃"再点同槽"腿）→Yes=删+回 idle 文本还原；**No=解除回 idle 屏留开**（0327 No 语义，非关屏）；选靶态点 [5]=取消。

**实现注脚**：①按钮文本每帧 apply 刷（活体 updateScreen 先于渲染=点击当帧必刷，测试需显式推进一帧=3 红翻正案底）；②No 腿断言用 countSubmits 增量（sw 历史 SUBMIT 污染防御）。FeedTest **52 checks**（确认态三文本+换靶不执行+Yes 执行+No 解除+idle 还原+保护 REJECT 全钉）；run.ps1 **60/60 GREEN**。

## 47. L-48g 玩家坐标回灌批（2026-12-02，用户点破 NBT 层缺腿）

**案**：load 后玩家回不到上次位置——存盘管线三处腿全缺：saveExport 只导 time/spawn/chunks（无 playerX/Y/Z）、SaveAssemble 不写、saveImport 只回灌 SpawnX/Y/Z（出生点对、人不回原位）。era 原版 saveWorld 把玩家 NBT 写 level.dat，我们捕获式管线没带这条腿。

**修复（三腿）**：①saveExport 加 `playerX/Y/Z`（复用 tp 面 `worldPlayer`+`ePosX/Y/Z`+新 `getDoubleV` 类型自适应 float/double 混代；`Double.isFinite` 三值全过才写；无玩家面=静默跳过=旧 export 形制兼容）。②SaveAssemble 写 **`Data.MCA.PlayerPos`=List<Double>[x,y,z]**（NbtWriter 无 TAG_Double_Array——NBT 规范仅 byte/int 数组，但 TAG_List of Double 全支持；先例=synthPlayer.Pos List<Double> 活体锤+MCA.Streams List<Long>；三键部分存在=IOException 响亮拒；MCA 建段条件扩为 `streams||origin||hasPlayer`——**player-only 0227 形独立成段**，Version 补写防 L-48f 自锁案同型复发）。③saveImport 回灌=`worldPlayer`+`invokeSetPosRot(p,x,y,z,0,0)`（**旋转腿挂账**：yaw/pitch 字段未逐版钉=传 0 注释记账；回灌失败只记 detail `player:` 键不炸换装会话；旧档无 PlayerPos=静默跳过）。

**账**：StorageTest +3 断言（往返/player-only 独立写/player-only 结构）pass=91；run.ps1 **60/60 GREEN**；jar 重建。活体窗欠：走远→Save→Load=人回原位（spawn 与玩家位置分别验）。

## 48. Alpha 世界格式盘面盘点+契约三层论（2026-12-03，用户盘点请求+两处纠偏）

**已通面**（外挂 Save=Alpha 世界格式）：捕获面（time/spawn/seed/chunks/dirty 补集/streams 噪声 53 流/playerX-Y-Z/versionId）；落盘面（Infdev 盘形+`Data.MCA`{Origin,Version,Mode,Streams,PlayerPos}）；重放面（provider 换装双模式/回灌/Streams 校验/PlayerPos 传送）；GUI 第四通道（五槽固定名/占用+ours 探测/save 冲突保护/载体进界 load+防回弹/Delete 0327 确认屏/每帧压制/三约束判别+fallback）；CLI 信封+GUI 双调用面共用落盘核心。

**契约三层论（用户两纠偏后定稿）**：
1. **游戏行为面=忠诚约束"修改"不约束"添加"**：原版 HUD/渲染/规则/输入零替换；agent 附加面允许且在进行——HUD 调试行=现有 HUD **下方追加**（已做）、T 键 Chat=**已排期**（目的=MC 层走 MCWorldAgent 命令通道=第五输入面，非"因忠诚不做"）。
2. **数据格式面=`Data.MCA.*` 自定义契约，从不忠诚于原版**：0227-0325 原版连玩家都不存（见下断代），MCA 键是 agent↔agent 私有契约；键形对齐原版（Inventory/Slot/盔甲+100）=**跨代格式统一红利**（自家存档可喂 0327+ 原版读盘腿），非还原主义。旧表述"按 Notch 形状装回腿"作废。
3. **UI 劫持面 era 段=零忠诚成本**：[5] "Load file..." 的 mclevel 逃生门**仅 Indev 段是活功能**（用户前判），era 段（0227-0325）存盘已转 level.dat+chunks=该腿已断=死腿改挂 Delete 零牺牲；有真 UI 代价的世代恰在劫持范围外。

**玩家 NBT 断代史（姊妹仓可读树三钉）**：0223 Indev=`EntityPlayerSP.writeEntityToNBT` 有 Inventory list{Slot byte,盔甲+100}（LevelLoader Entities 工厂无 Player 分支=玩家另有腿）→ **0313=真空期**（Entity/EntityPlayer 全链零 NBT 方法，javap `a.c.b` 零命中+可读树双证；`a.b`=IInventory 非 NBT 基类、`a.c.e.a.a(k)V`=ItemStack 交互非读写——**路线 B"整段玩家 NBT 捕获重放"在 era 段死亡**）→ 0327=玩家 NBT 回魂（Data.Player）。**L-48h（库存+旋转，路线 A'=纯反射 MCA 扩展）用户令暂缓=待更多探讨调研**。

## 49. L-48h 调研腿：era 六版实体持久化面矩阵（2026-12-03，用户令实跑修正）

**定位修正（version-index 权威）**：jar 实际在 `%Appdata%\.betacraft\versions`；0227 原始件=`inf-20100227-1433`（.attic 无后缀件非索引行弃用）、0325=`inf-20100325-1640`（1545=高仿重建不用）。混淆锚六版恒定：Entity=`a.c.b`、EntityPlayer=`a.c.e.a`、SP=`client.g.a`、NBTTagCompound=`com.a.a.a`；**World 字母修正：0227/0316=`a.a.e`、0313/0320/0321=`a.a.f`、0325=`a.a.g`**（旧锚"0313+ 均 f"错在 0316）。

**六版×5 面矩阵（javap 实锤）**：
| 面 | 0227 | 0313 | 0316 | 0320 | 0321 | 0325 |
|---|---|---|---|---|---|---|
| Entity NBT 方法 | 无 | 无 | 无 | 无 | 无 | 无 |
| Player 覆写+Inventory 键 | 无 | 无 | 无 | 无 | 无 | 无 |
| World 实体登记 | 空壳 | 空壳 | **有** | 有 | 有 | 有(最全) |
| TileEntity 登记 | 无 | 无 | 无 | 无 | 无 | 半(有表无 NBT) |
| 存档入口+玩家段 | 无 | 无 | 无 | 无 | 无 | 无 |

证据：全 jar 逐类扫 `com/a/a/` 引用,六版 net.minecraft 唯一 NBT 用户=`a.a.a`(LevelLoader)**死壳**（体仅 "Saving level"/"Preparing level.." 两 ldc+弃用 new）；0227/0313 `entityMap`=Indev 残留无 add 腿（a.a.h 仅查询法）；0316 起 `loadedEntityList`+`a(Entity)V`/`spawnEntityInWorld` 可用；GZIP/level.dat/minecraftLevel 六版 0 命中（"mclevel" 串=GUI 选择器壳）。

**树侧复核（2026-12-03 补，version-index 定位+handbook 树优先纪律）**：六版均有可读树 `src-minecraft\src-minecraft-infdev-2010{0227,0313,0316,0320,0321,0325}`（原始件对榫：0227=1433、0325=1640；1414/1545=高仿不作事实）。五面矩阵树侧复核**零翻案**，新增两钉：①**NBT 被砍的是类型类族**——六版树 `com/mojang/nbt` 仅剩 **NBTBase+NBTTagCompound 双壳**（Indev 0223 完整 tag 族整体消失）=era 段路线 B 物理不可行的载体级实证；②0223 `EntityPlayerSP.writeEntityToNBT`/0327 `Data.Player` 段=手写"字段→tag"直拷，与 L-48h 反射捕获腿同构——两树 writeNBT 字段清单（mainInventory[36] 逐槽+盔甲+100、旋转/坐标）升级为 L-48h MCA 键形**权威字段表**（§48 二层契约键形对齐=树证）。

**修正结论**：①用户断言属实——NBT 腿在 **Indev→Infdev 切换（0227）即整体消亡**，era 六件全无，0313 非起点是延续；②实体可枚举断代=**0316**（与索引"0316 重新实现实体"吻合）；③TileEntity 持久化六版全无（0325 仅坐标列表）；④Infdev 存盘复活在 0327 后。

**对最小复原集/统一闸门的收敛修正**（§48 探讨落地形）：
- **库存/旋转/玩家坐标腿：六版统一零复原**（反射 `EntityPlayer.b`→`mainInventory[36]`/`armorInventory[4]`+ItemStack a/c/d 直取，无 NBT 无旁表）——L-48h 主体跨代零闸门 ✓；
- **实体枚举=唯一断代面**：0316~0325 直反射 List（零复原）；**0227/0313 需旁表登记腿**——且无 add 调用点可钩（实体根本不入任何表），钩点=实体构造器/tick 面，设计待 L-48h 开工时判；
- TileEntity 捕获面：仅 0325 可及（坐标+世界列表），0227~0321 原版连对象表都无=**该面 era 内不可统一**，除非旁表扩到 TE 构造腿（成本另判）；
- 0227 time=int 例外维持（§12 物理不可复原）。

**T 键 Chat 调研预约（销案 2026-12-03）**：19 件 SPC mod 件全量 diff 初步调研已跑——案卷 [spc-chat-channel.md](file:///e:/4k/github-projects/MCWorldAgent/docs/research/spc-chat-channel.md)；四断言判决=证实×3+存疑偏证实×1；era 段自建 chat 适配层成本参照=9~21 类（downgrade 件实证），官方段最小注入形=改 2 类（a1.2.6-spc 实证）；-fix/-hiddengui=用户自写叠加 mod（hiddengui=最小化原版 F1 功能），非 SPC 谱系不作调研对象，第三方先例结论作废。

## 43. sidecar 语义时代分层+劫持范围收口判决（2026-12-02，用户判决，纯账零代码）

**判决原文（用户）**：legacyfix-attic 的 levels 语义给 Classic 用其实还行（MCA 在 Classic、Indev 不做劫持）；但 **Indev/Infdev 五档按钮原版全废**——Notch 只给 Indev 保留下方 "Save file..." 的 mclevel FileDialog 逃生门，故该带也不需要劫持[保护其语义]。

**推论①（§42 合法性升级）**：era 的 listmaps 回包=sidecar 对**原版已死 UI 的假复活**（levels.txt 无真实数据源，MCA 直写 saves 从不更新它）→每帧压制盖掉回包**零原版语义损失**——压制从"竞态对策"升格为"语义判决"：era 五槽的唯一活语义=MCA 赋予的 World1~5 盘态，无第二竞争者。

**推论②（劫持范围收口=旧挂账销案）**：MCA GUI 劫持范围收敛至 **Infdev 早期段（0313~0325）独需**——该带五槽死+无逃生门=唯一需要劫持复活的 era；**Indev**=原生 mclevel FileDialog 逃生门在位（本地存/读可用，§24 "Save file... 弃用"判决=单文件语义≠目录制，非不可用）=不需劫持；**Classic**=sidecar levels.txt/save.html 语义本就够用+MCA 不劫持=无冲突。**「Classic/Indev 带回扩」挂账（L-46/L-47/L-48a/b/c 余账）=判决关闭，不做**。

**附带**：button[5] 原生语义（FileDialog mclevel）=Notch 留给 Indev 的唯一本地路径；era 已死（0327 整套删除）→MCA 隐藏/[5] 复用（④Delete 判决）合法性再背书。run.ps1 免跑。

## 50. L-48k era 外挂 SAVE 统一批实施（2026-12-03，取证=报告 era-save-entity-player-forensics @3c064fa）

**用户判决（三条，定稿）**：①Player 落点=level.dat `Data.Player`（0415 形，读侧 Float/Double 双容）——全收；②0227~0313 两件 chunk dat **只留 0415 键位占位（Entities/TileEntities 空 List），不写实体值**——EntityMap 属 Indev 遗留语义非 0316+，登记/值腿整体移交工程二（specs/deferred-era-projects/spec.md 挂账，本地不提交）；③mob NEW_CTOR 补钉随本批不留独立工程。

**C 腿（钩/表/JSON）**：HookTargets +6 常量（PIG/SHEEP/SPIDER/SKELETON/CREEPER/ZOMBIE_CTOR，hookId="pig-ctor" 族）+hookIdOf 六映射+`isSevenCtorKey` 七元组白名单（GIANT_CTOR+六叶，fromTable/FingerprintLoader 两处同型扩展）+`hasHookId`（激活钩组查询面，硬编码组与 JSON 组统一覆盖）；Transformers NEW_CTOR 建法腿已通用零改动、不进 InjectMV dispatch（戒律"命令执行面零注入"豁免面不变）。两件 JSON hooks 各 +7（desc=该件 World 字母：0227=`a.a.e`/0313=`a.a.f`；owner 叶=pig a.c.b.c/sheep a.c.b.b/spider a.c.a/b/skeleton a.c.a/c/creeper a.c.a/d/zombie a.c.a/f/giant a.c.a/a；superOwner：pig/sheep→Animal a.c.b.a、余五→Monster a.c.a.e；access=1/hits=0）；ops +widthF="v"/heightF="w"（Entity 字段字母 0227/0313/0316 javap 三件全核恒形）。**MiniJson 纪律撞车实录**：首跑两件被 loader 整件作废（loadAll 26≠28）——provenance 单串 >256 上限；压缩改写后 0227=228/0313=254 过闸，详账移本节（协议纪律原文=FingerprintLoader 头注"provenance 补记勿超长，详账进提交消息"）。

**手置表（spawn 路径 ctor.newInstance 后 applyResurrectedCtorState，门控=hasHookId 对应 CTOR 键）**：pig v/w=0.9/0.9、sheep 0.9/1.3、spider 1.4/0.9（叶构造器被剥=合成构造器只调 super，叶类赋值全失，活体锚=本批 javap 0316+§19）；skeleton/creeper/zombie=链默认(0.6/1.8, W=20) 无置；giant 只补 healthF=200（§19 活体锚；**修 §25/§30"Giant noctor h=20"缺口**——0316+ 件 GIANT_CTOR 在位即命中）。0227/0313 六叶 spawn 值腿仍 §25 三重死（spawnEntityM null）UNSUPPORTED=手置腿待工程二接通，本批=机制就位。

**B 腿（saveExport）**：玩家段扩展——playerMotX/Y/Z（eMot* 惰性面）、playerYaw/playerPitch（eYaw/ePitch getFloat）、playerHealth（healthField），静默跳过/非有限值纪律同 playerX；实体段——仅 M_ENTITY_LIST!=null（0316+）产出顶层 `entities` 数组（per-instance 字段解析同 entitylist 假类坑纪律；kind=ENTITY_ID_BY_CLASS 反查=MOB_CLASSES 反查+0413 id 表 pig→Pig/sheep→Sheep/spider→Spider/skeleton→Skeleton/creeper→Creeper/zombie→Zombie/giant→Giant/tnt→PrimedTnt，mob/monster 抽象 kind 不入表；跳过 worldPlayer 实例；未知类/字段不可达/非有限值=entitiesSkipped 计数；整段失败=无键=旧 export 形制）。

**A 腿（SaveAssemble）**：chunk Level 键序=xPos,zPos,LastUpdate,Blocks[,Data,SkyLight,BlockLight,HeightMap]+**Entities+TileEntities**——两件形制（0227 非 full 四键件与 full 件）一律写占位键（判决②，0227 件模板 4→6 键）；entities 分桶=floorDiv(x,16)/floorDiv(z,16)（Java6 兼容 floorDiv 自实现），实体所在 chunk 不在导出件=丢弃计数 stdout 报数；0415 compound 键形=id(String)/Pos(List\<Double\>)/Motion(List\<Double\>)/Rotation(List\<Float\>)/FallDistance(F=0)/Fire(S=0)/Air(S=300)+living 增量 Health(S=捕获值)/HurtTime/DeathTime/AttackTime(S=0)，非 living（tnt）无四键；形制不符=响亮 IOException。Data.Player=synthPlayer 13 键为底+捕获覆盖（playerX/Y/Z→Pos、playerMot*→Motion、playerYaw/Pitch→Rotation(Float 形制)、playerHealth→Health(S)；键缺=回退 spawn 合成=旧行为；半套=响亮拒）。

**D 腿（saveimport 读侧）**：Data.Player 优先读腿（numTriple/numPair=List 元素 Number 双容——自家写 Double/Float、手制件混形亦读；形制不符=视同无键）；Pos 命中→hasPlayerPos+Rotation→ppYaw/ppPitch+Health→ppHealth；MCA.PlayerPos 降级为回退腿（L-48g 旧档行为逐字保留）；回灌腿 invokeSetPosRot 带捕获旋转（旧 0.0F 占位仅 PlayerPos 回退件）+healthField 直写（sethealth 同通路，失败不连坐坐标）。

**测试**：StorageTest +testSaveAssembleEntities（分桶=2 断言/丢弃腿不落盘/Pig 11 键形/Tnt 无 Health 四键/Player 13 键覆盖不加键/缺 kind+playerMot 半套响亮拒）+0227 件断言四键→六键占位翻案；A2TableInfdevProtoTest hookSpecs 5→12（七 CTOR 逐字对榫）+widthF/heightF 槽断言+头注判决⑤翻案（"GIANT_CTOR 不挂"→七钩挂位）。**run.ps1 全绿 60/60**（StorageTest 108/108、GuardTest 214、B5LoaderTest dir/jar 双 219）。

**挂账更新**：L-48k 实现批=本批收口；实体值腿/登记腿（0227~0313）=工程二（specs 本地挂账）；ChunkExport 读侧 entities 回显=未做（判决未要求，saveimport 游戏侧回灌不经 ChunkExport）。

**活体验收批（2026-12-03 追加，台架=l48k-0316 / l48k-0313，attic-cli sidecar+agent jar）**：
- **0316 全链绿**：五钩+GUI_ACTION REPLACED 全 HOOKED（json:inf-20100316）；实弹 place 石柱(2,70/71)+火把(2,72,id50)、spawn pig/zombie/giant→entitylist 见 giant **h=200**（§25 缺口活锤）；saveexport dirty→顶层 `entities` 数组在（3 件扁平键 kind/x/y/z/mx/my/mz/yaw/pitch/health）+playerYaw/Pitch/Health 九键全中；离线组装 w48k0316（RandomSeed=12345 占位，活体种子物理不可得=new Random() 无参，同 §50 纪律）→c.0.0.dat Entities=List(3) 0415 形 11 键（Giant Health=200）、TileEntities=List(0)、Data.Player 13 键捕获覆盖全中、MCA 五键；saveimport 回灌锤=sethealth 20+tp→import(player=ok, streams=53)→getPlayer 回原位+**health=15**=Data.Player 优先读腿活锤；GUI 存读回路（用户操作）：存槽 World4→读回标记柱 getblocks 原位、实体消失=判决②边界预期（World4 dump：Entities=List(1) Giant h=197 活态漂移、Player Health=1=存盘瞬间真值摔伤，非缺陷）。
- **0313 全链绿（判决②边界活锤）**：五钩+GUI_ACTION REPLACED 全 HOOKED（json:inf-20100313，LOAD_WORLD 宿主 World=a.a.f 形制自洽）；place 三件 OK；**spawn 三件=UNSUPPORTED "slot spawnEntityM not pinned"**（§50 手置腿预告的三重死，本批=机制就位非活腿）→七叶 CTOR-INJECTED 无活体触发面=**静态背书**（JSON 七条表就位+A2TableInfdevProtoTest 逐字对榫+run.ps1 全绿；复活机制活体锤已由 0316 giant h=200 代证）；saveexport dirty→**export 无 entities 键**+玩家姿态九键全在（getplayer health=20 对榫）；离线组装 w48k0313（RandomSeed=12345 占位同纪律）→c.0.3.dat **full 形 10 键**（xPos/zPos/LastUpdate/Blocks/Data/SkyLight/BlockLight/HeightMap+**Entities=List(0)+TileEntities=List(0) 占位**）；Data.Player 13 键捕获覆盖全中（Pos/Motion=Double 列、Rotation=Float 列、Health=Short=20）；标记柱 getblocks `0:1|1:2|50:1` 原位。
- 已知无关缺口：0313/0316 getinfo UNSUPPORTED=difficultyF 未钉（另案不变）。
- **0313 GUI 存读回路补测（同日晚，用户窗）**：sethealth 15 标记→存槽 World4（`GUI_SAVE_OK` chunks=1013、seed=34493848097376=liveSeed 还原值）→读回。写腿=level.dat Data.Player 13 键存盘瞬间真值（Health=14=标记后走动摔伤 1 点，捕获忠实，同 0316 Health=1 案型）；**读腿活锤=读回 health=14≠原版默认 20**+pitch 逐字同存盘值（旋转腿在位）；标记柱 getblocks 原位；槽件散件 1013+c.0.3.dat full 形 10 键+Entities/TileEntities=List(0) 占位=判决②边界 GUI 路同锤。

## 51. L-48k 删槽缺陷修复（2026-12-03，用户活体实锤=已去新界仍拒删 World4）

**案**：0316 窗 GUI 删槽三击 Yes 后 `GUI_DELETE_REJECT dir=World4 current-world check failed` 连拒两次（换界后仍拒）。根因=doDelete"当前界"比对腿反射 World 类 File 字段，**javap 实锤 0316 World=`a.a.e` 无任何 File 字段**（0618 §1 的 `A File` 形制=0327+ 才有）→`firstTyped` 恒 null→恒走保守拒删=**该代永拒删任何槽**，与是否换界无关；叠加=GUI 载图腿走 saveImport 注入不经 `World(File,String)` 构造器，capturedSaveDir 从未记账（日志 `dir=?` 佐证）。

**修复（MCAHooks+GuiHijack，三腿）**：①新增 `guiLoadedDir` 旁路记账——doLoad 成功=置所载入目录、captureWorld 检出异实例（新建/换界）=清空；②doDelete 判定重排——`guiLoadedDir` 相等→拒删（`is current world (gui-loaded)`）；不等/已清→放行；仅 `guiLoadedDir==null` 时才回退旧 File 字段比对（0618+ 带行为逐字不变）；③该代无 File 字段且无记账=放行删他槽（当前界无从等于他槽，判决边界=仅防删当前界）。

**活体复验绿**：新 jar 重启 0316→用户换界后三击删 World4→`GUI_DELETE_OK`+目录消失实锤。jar 重建（74 指纹资源）；run.ps1 未动（修复面=GUI 劫持腿反射形制，无表/无闸变化）。

## 52. L-52 era 实体+容器双工程实施批（2026-12-04，挂账 specs/deferred-era-projects 工程一+二兑现）

**范围**：0227/0313 实体功能恢复（登记/tick/渲染/读回四腿）+ TE 恢复实捕获（chest Proxy/熔炉自烧炼/GUI REPLACE 腿/0415 tiles 持久化）。取证=`C:\Users\GAME\AppData\Local\Temp\mcsave\e12\` javap 全量转储（NOTES.md 汇总）。

**取证关键实锤**：
- EntityMap 网格索引：`index=(z*depth+y)*width+x`，`cell=clamp((int)(pos/8.0),0,size-1)`；`d` 网格写入方=0（Indev 维护腿全剥）→agent 重造全套入/出/搬格。
- Entity：`a_()V` public tick、`t` public isDead、`a(FF)V` **protected** setSize、`b(DDDFF)V` setPosRot、`j()V` setEntityDead；EntityLiving `V` protected texture（ctor="/char.png"）、`W` health。
- blockActivated(World,III,EntityPlayer)Z public final（0227=a/a/b/a、0313=a/a/b/f 宿主）；0227 EntityPlayerSP `a(La/b;)V` displayGUIChest 基类=空桩 return、SP 覆写=GuiChest 真开；0227 BlockChest 体=邻箱→`new InventoryLargeChest("Large chest",null,null)`→NPE 源（容器案 §2.1 同判）。
- chest=**TileEntityChest 类不存在**→Proxy 实现 IInventory(a.b) 27 槽；furnace=直构 TileEntityFurnace（a.a.b.a.b，隐式无参 ctor；四字段 **private** a=ItemStack[3]/b=burn/c=burnTotal/d=cook→活体首测 NoSuchFieldException 后改 getDeclaredField+setAccessible）。
- id：chest=54、furnace=61/62；燃料 coal263=1600/log17=600/workbench58=300；SMELT 15→265 等；纹理 /mob/{zombie,skeleton,creeper,spider,pig,sheep}.png；giant→/mob/zombie.png。

**架构判决**：
- **登记腿=双轨**：agent 权威 `IdentityHashMap<World,ArrayList<Entity>>`（EraEntities.REG）+ EntityMap 网格镜像注入；**渲染/查询腿零注入**——RenderGlobal 自然扫 `d[]` List[]（32³ 每格预建 ArrayList），入格即渲染，无需改道。
- **REPLACE 泛化**：Transformers.ReplaceMV 按 hookId 分派，GUI_ACTION 旧形不动；CHEST/FURNACE_ACTIVATE=透传 6 槽 `ALOAD0/1+ILOAD2/3/4+ALOAD5→INVOKESTATIC EraContainers.on{Chest,Furnace}Activate→IRETURN`，原体全弃、无分支=old verifier 合法；白名单改判 `HookTargets.isReplaceKey()`。
- **0227 saveimport=map 直塞腿**：CPG.h Map 直 put `Chunk(CPG,byte[])`/`ChunkPosition(CPG,II)` public ctor（键/块类=map 首件惰性解析），无 ICPI 不装 Proxy；0313+ 走既有 Proxy(ICPI) 路不变。
- **0415 tiles 值腿**：SaveAssemble tileBuckets floorDiv 分桶+tileCompound() 0415 键形（Chest 无 Burn/Cook 键；Furnace BurnTime/CookTime Short）；far-chest 越桶响亮丢弃。

**代码面**：新建 EraEntities（双轨+tick 单件隔离+setupResurrected TEXTURES/SIZES 表+onWorldSwitch）、EraContainers（TE 登记 chest handle=Proxy+Object[27]/furnace=真件、onChestActivate 邻箱拼 InventoryLargeChest、smelt() 自烧炼 cook≥200 出件、exportTiles/readbackTiles、opGet/opSet/opFurnace 与 0327 describeInv 同文形）；VersionTable +era 槽组；两指纹 JSON ops+hooks 各扩（+2 REPLACE 钩）；MCAHooks.onTick drain 后 EraEntities/EraContainers.tick（active() 门）；WorldOps spawn/entityList/saveExport/saveImport 四处 era 分支+eraReadbackEntities（id→kind、Pos/Motion/Rotation/Health 回填、失败单件跳过）；MiniJson +parseFile(65536,4096)（指纹文件放宽两闸，命令通道 4096/256 不变——GuardTest/B5LoaderTest 首红根因）。

**台架**：run.ps1 **62 items=61 green+1 red**。新增 EraInjectTest（真实 jar 字节→Transformers.transform→ASM 直读断言 INVOKESTATIC+IRETURN+原体全弃，两版各 12 检）；A2TableInfdevProtoTest 167 检（era 槽全钉+hookSpecs 12→14 逐字对榫）；StorageTest 119 检（+testSaveAssembleTiles 11 断言）。唯一红=**GuiHijackFeedTest fails=2**：git stash 验证=HEAD 既有失败（测试期望 df==null 保守拒删 vs §51 现码放行），非本批引入，越界不碰。

**活体（0313 全回路绿）**：attic sidecar 起窗；spawn zombie/pig=入网格+会动（tick 腿）；僵尸日晒死自动摘除（isDead 腿）；setchest/getchest chest Proxy 通；熔炉烧出铁锭（SMELT 活证）；saveexport(tiles=2+entities)→SaveAssemble→saveimport=eraEntities=1/eraTiles=2/era=ok→读回 entitylist=N=1=Pig@7.4,66.0,9.4[h=10] 重现且续动、getchest 3=7x265、getfurnace 2x265 持久化。**0227 起窗受阻**：Attic launcher HTTP 404 `inf-20100227.info`（版本元数据未缓存，仅 jar 在）；0227 与 0313 代码路径同形（类字母差异已钉+织入测试过），活体腿以 0313 代证。**GUI 右键开合腿**注入已 REPLACED，真机点击无法命令通道合成（数据/持久化腿已全绿代证），右键人工验收留用户窗。

**§52 修复批（同日，用户活体报"实体 tick 工作但渲染缺口仍在"）**：
- **根因（实 jar 字节码实锤）**：RenderManager `a(Entity,F)V` doRender 位置=**lerp(A/B/C→g/h/i, partialTick)**（lastTickPos→pos），而 `Entity.a_()V` 只维护 `d/e/f=prevPos`（g→d、h→e、i→f），**A/B/C 唯一写腿=World 内联玩家驱动段**（`b` 玩家 g/h/i→A/B/C+a_()，mob 循环=被剥承重柱，实体案 §1.4 同判）→agent 刷的 mob A/B/C 恒 (0,0,0)→每帧渲染位置从原点扫向实位（地下/拖影）=网格/tick/注册全对仍不可见。RenderManager 注册腿无辜=ctor 14 键全 put（七叶+Player/Living/Entity/Item/TNT/XP，实 jar javap 在案）。
- **修复**：指纹 +3 槽 `entityLastTickXF/YF/ZF="A"/"B"/"C"`（public double，两版同字母）；EraEntities.tick 每实体 **onUpdate 前 g/h/i→A/B/C**（复刻被剥驱动语义）；register 同步初始化（首帧不拖影）。台架 62 项=61 绿+1 既有红不变；活体复验=用户窗（可见即锤）。

**§52 修复批三（2026-12-05，提交 19d2cc8：四缺口功能腿+爆炸移植+苦力怕接线+giant 纹理判决）**：
- **四缺口腿**（用户活体点名：放置/箭/破坏掉落/拾取）：新建 `EraPlacement`（ITEM_PLACE REPLACE 腿，place 面 6 槽：worldSetBlockMetaM/blockBlocksListF/blockCanPlaceM/blockCollisionBoxM/blockOnPlacedM/blockStepSoundF+ss 三槽——emQueryM 占用查询=箭/准星同源活腿）；箭腿=spawn kind=arrow（EntityArrow (World,EntityLiving) 射手形构造，player 出膛入双轨，onUpdate 物理/落地摘除全自然）；破坏掉落腿=REPLACE `Block.dropBlockAsItem`→blockDropCore（quantityDropped/idDropped 反射→EntityItem 构造 delay=10→register，chance 门=挖掘 1.0/爆炸 0.3）；拾取腿=**0316 原生形制移植**（era 无原版拾取）：tick 内玩家近距 tryPickup（isAnim/getItem/itemLimit 入包腿）+ **PICKFX 幽灵吸**（0316 EntityPickupFX 同数学=已死物品实体再渲染 3 tick，pos=实体+(玩家-0.5-实体)×(t/3)² 缓入，EXIT 注入 EntityItem.a_——0313 无该 FX 类=实体 tick 侧复刻，绕开 a(DDD)V 居中盒腐蚀）。
- **0320 爆炸移植**（EraEntities.explode=0320 World.createExplosion(Entity,DDDF)V 全算法，树 L588-716 实锤；0313/0316 树均无该方法）：16³ 壳层 98 向射线×抗性衰减（Block.resistance/5.0F）→HashSet 命中位（ChunkPosition 0313 缺=long 打包替代）；REG+player 伤害（(1-t)×getBlockDensity 透射率→attackEntityFrom+击退）；逆序逐位 "explode"中点+"smoke"点粒子+30% 掉落+setBlock 0；声腿 worldSoundPosM（0227 缺=退 worldSoundM 门控降级）。**死循环修（活测泵卡实锤）**：0320 L620 循环头 f31 每步无条件 -=0.225（=0.75×0.3 基础衰减，抗性减为叠加项）——首移植漏该腿=空气射线 f31 恒>0 死循环。
- **苦力怕 explode 接线**（0320 L44 原形=引信尽 createExplosion(this,pos,3.0F)+setEntityDead）：tick 死因分流（tsi≥fuse=引信爆，被攻击死不爆）；**CME 修（活测实锤"多次爆炸炸出大坑"）**：循环内直调 explode→blockDrop→register 增改正迭代 ArrayList=ConcurrentModificationException 中止循环=尸体滞留每 tick 重炸——起爆位循环外记账执行（booms 表），修后活测=单次起爆 health 20→10、ents 正常摘除、零 CME。
- **giant 纹理判决（用户令砍）**：0316 mob 类构造原生置 /mob/{zombie,skeleton,creeper,spider,pig,sheep}.png（7 处 tiny 实锤），**giant 两版构造都不置=恒 /char.png**（EntityLiving V 初值）→setupResurrected TEXTURES 砍 giant 行（SIZES 0.6/1.8 保留）。
- **renderEra 自触发 resolve**：绘制先于首 op 时 REG 空但 resolved=false=player 腿/网格全哑——renderEra 入口补 resolve 自触发。**0223 形 player 入格+自愈**：renderEntities 视图矩阵世代差判决沿批二；player 网格缺席=gridstat plGrid 自愈腿（renderEra 入格+tick 跟格）。
- **新槽 4+6 两版钉**：爆炸面 worldSoundPosM/worldMetaGetM/rayTraceM/entAttackM/blockResistF + 拾取面 isAnimF/isGetItemM/itemLimitM/worldSoundM/eiItemF/eiDelayF…（0227 无 playSoundEffect/metadata=槽 null 逐槽门控不连坐）。
- **台架**：62 项=61 绿+1 既有红（GuiHijackFeedTest）；A2TableInfdevProtoTest 209 检（+批三槽断言）。**活体（0313）**：explode 三计数 removed=34/dropped=8/hurt=1；苦力怕接线后单次起爆绿。
- **0316 爆炸接入（同日续）**：0316 树无 createExplosion（0320 才有）但爆炸面全在（spawnParticle a/getBlockId a/**rand=d（0313=e，断代！）**/setBlockMetadata(IIII)Z b/playSoundEffect a/getBlockMetadata c/rayTraceBlocks a/attackEntityFrom a(Entity,I)Z；Block a.a.b.x blocksList c qty a idDropped a resist aJ；EntityItem a.c.c.b item=a delay=N；ItemStack a.b.k c/a/d/b/getItem a/limit c；Entity 字母恒 0313 形 g/h/i j/k/l m/n A/B/C q t a_ V）。inf-20100316.json +爆炸面 24 槽；EraEntities 原生世代两腿=**无 EntityMap 时入世走 spawnEntityM(Entity)、目标源走 loadedEntityList(entityListM)+player contains 去重**（resolve EntityMap 腿 null 门控）；WorldOps.explode 分派门扩 `explodeActive()`（worldParticleM+worldSetBlockMetaM 钉=可跑移植腿）。台架 61/62 不变；活体=0316 窗 explode 三计数。
- **0227 渲染断代根因（0227 首起窗活测实锤，"所有实体不渲染但 E/拾取正常"）**：批二 -cam 外套系 0313 形制（视图矩阵只含旋转+±0.1），**0227 EntityRenderer L369 视图矩阵已含 glTranslatef(-d61,-d62,-d65)（player lerp 位）且 renderEntities@402 在其后**（树实锤）——renderEra 无条件外套=相机双减→实体画到 pos-2cam=恒出屏。修法=新槽 `renderCamWrap`（Boolean，0313=true 包、0227=不钉=不包），renderEra GL 矩阵段按门条件化；台架 +2 断言（ProtoTest 209→211 检）。**0227 起窗解锁**：Attic 版本 ID 实为 `inf-20100227-1433`（.attic/versions 缓存名，launch 脚本已改）。
- **活体收口（2026-12-05 用户窗）**：0227=七 mob+箭+drop 全入表（gridstat ents=10/reg=9/fail=0/plGrid=true）**且用户目视全可见**（renderCamWrap 修验收锤）；explode removed=41/dropped=11/hurt=1（无 playSoundEffect/metadata 降级门控零崩）；pickup=2 拾取腿活；换界清账语义正确（WORLD_SWITCHED 后 reg=0）。0316=爆炸接入活测绿：explode removed=43/dropped=19/hurt=2（原生 loadedEntityList 目标腿+spawnEntityM 入世腿——掉落物原生物理落地堆地 y=65.1 实锤），零 FAIL/CME。

**§52 修复批四（2026-12-05，用户活报"0227/0313 骷髅射箭射不出来"）**：
- **根因（两版树实锤）**：EntitySkeleton.attackEntity 与 ItemBow 松弓均 `new EntityArrow(world, shooter)`+setArrowHeading+声，**从无入世腿**（原版 `world.entityAddObject` 调用随实体承重柱被剥=PLAYER_DROP 案同型孤儿件）——箭造出即弃，AI/弹道/声全白跑。0316 树对照=`worldObj.a(arrow)` 入世腿原生在场（无此病，不扩面）。
- **修法（构造单点全覆盖）**：新钩 `ERA_ARROW_ADD`=EntityArrow `(World,EntityLiving)` ctor **EXIT** 注入→`onArrowBorn(this)` 收 ARROW_PENDING；tick 循环**外**统一 register 入双轨（循环内 register=苦力怕 CME 同坑）；换界清账+onWorldSwitch 同步清。两版 hooks 各 +1（desc World 字母断代 0227=a.a/e、0313=a.a/f；a.c/d/a `<init>` public=1 hits=1）。
- **台架**：ProtoTest 211→213 检（hookSpecs 20→21+ERA_ARROW_ADD 逐字 r[3] 断代式）；62 项=61 绿+1 既有红。**活体（两版窗）**：transform 日志 HOOKED json:ERA_ARROW_ADD 双版实锤；0313 刷骷髅 6s=5 箭入表飞散、0227 11s=6 箭（首查未到冷却=attackTime 30 tick 形制），零 ARROW_ADD_FAIL/CME/RENDER_FAIL。

**§52 修复批四续（2026-12-05，用户"0316 苦力怕爆炸还得测"+"刷苦力怕后 HUD 调试信息消失"双案）**：
- **0316 苦力怕断案**：0316 树 EntityCreeper.attackEntity 引信尽=`setEntityDead` 孤儿（createExplosion 0320 才有）；native 世代 EraEntities.tick 不跑（active=false）→新腿三件：①`ERA_WORLD_TICK`=`a.a/e|a|()V|17|1|ENTRY`（0316 World.a()V=Minecraft L761 `theWorld.a()` isGamePaused 门控实体 tick 循环——ENTRY=原生列循环外排空点，暂停语义免费）②`ERA_CREEPER_BOOM`=`a.c/a/d|a|(Lnet/minecraft/a/c/b;F)V|20|1|EXIT`（transform HOOKED 实锤）③`creeperFuseF=Q/creeperTsiF=O`（0316 树 Q=30 原生已初始化，无 era 未置病）。onCreeperBoom=isDead&&tsi>=fuse 收 BOOM_PENDING，tick() 原生分支（entityMapClassG null）排空→0320 移植爆炸。MCAHooks.onEraWorldTick 门扩 `active()||explodeActive()`。
- **HUD 消失案=同根**：Transformers visitInsn EXIT 链漏支——ERA_CREEPER_BOOM 分支未落盘（编辑丢失，git diff 零改动实锤），苦力怕 attackEntity 尾 RETURN 落 else=onHud(creeper)→`hudMcF.get(苦力怕)` IAE（JDK8 get 错型也报"Can not set"措辞，RefTest 实证）→hudBroken 永久静默=调试列消失+起爆未接双现象一因。补支后活测：`ERA_CREEPER_BOOM_0316 removed=57 dropped=17 hurt=1`，玩家 18→11 受伤，HUD_PAINT 续活。
- **台架**：EntityTest 232→236（0316 hooks 6→8 条件式+两钩逐字+Q/O 槽）；61/62 基线（GuiHijackFeed 既有红 fails=2=删保护断言依赖 .attic 实况，与本批无交集）。

**§52 挂账（2026-12-05 用户判决，未开工）**：
- **EarlyInfdevReimplementation 拆分定案**（GPT+用户合议，命名判决=模块职责是"重实现早期 Infdev 被剥机制"而非泛版本适配；类名恒 `Reimpl` 前缀=用户判决）：新层 `com/mcworldagent/agent/modules/earlyinfdev/` 九类——`ReimplCore`（登记双轨/resolve/tick/renderEra/网格/清账，原 EraEntities 主干）、`ReimplSpawn`（TEXTURES/SIZES/setupResurrected/snapGround）、`ReimplExplosion`（0320 移植+blockDropCore）、`ReimplPickup`（原生拾取+PICKFX 幽灵吸）、`ReimplQueues`（ARROW/BOOM 延轨收件箱=排空纪律集中）、`ReimplContainers`（原 EraContainers）、`ReimplPlacement`（原 EraPlacement）、`ReimplSave`（外挂 SAVE=WorldOps L-46/48a 段+RLE/NibbleArray 编码腿+save-export 反射面，**定性=持久化机制重实现非工具**）、`ReimplRle`（编码腿分薄）。WorldOps 3968→~2800（版本无关腿+era 分派门留兼容层）。
  - **边界两则**：①族内不分子包（共享 ReimplCore resolve 槽面走 package-private，拆子包逼出 public API 得不偿失）；②modules 只收"重实现被剥机制"族——GuiHijack（agent 自有 UI 通道）/SessionPing（会话保活）=基础设施留兼容层；未来 classic/a1.2.0 族平行放 `modules/<族名>/`。版本指纹/Hook 注入/字段映射恒留兼容层。
  - **实施顺序**：git mv 平移验零行为变化→按类切（每切一模块跑台架）→最后动 Save（0227~0325 持久化测试=其验收）。暗雷=Transformers `ERAMENTITIES` 等 FQCN 字符串常量+EraInjectTest 反射路径须同步改（编译器抓不到，台架 18 检兜底）；JSON 指纹不含 agent 类名无涉。
- **正式收口项**：0227~0325 Entity+TileEntity 持久化全量测试（外挂 SAVE+早期 infdev 功能恢复两线合并验收）。→ **§53 已收口**。
- **0227~0325 op 面盘点挂账（2026-12-05 用户令，持久化彻底收口后开工）**：本轮 0227 place/dig 旁路=`EraEntities.opsSetBlock` 借爆炸面 `worldSetBlockMetaM`（IIII）临时腿——**非 setBlockM 转正**（0227 setBlockM 本批前无独立取证，走的是爆炸拆块同腿）。收口后须逐版（0227/0313/0316/0320/0321/0325）盘 op 面：哪些 op 是"真钉"、哪些是"借旁路临时通道"（如本 place 借 setBlockMeta、0227 无 playSoundEffect/metadata 降级门控、0316+ TE 容器未接入），列成表判决哪些补独立取证转正、哪些维持旁路。避免临时通道被误当已钉面长期悬空。
- **猪阴影贴脚案销账（2026-12-05 用户判决，不修）**：非问题——0316+ 原版 render shadow 基本不可见，0227~0313 阴影贴脚疑似 Indev 残留形制（原版行为而非重实现缺口），不作修复项。
- **Esc 暂停实体站住案销账（2026-12-05 用户判决，已随批二挪腿+本批各窗活测顺带收口）**：tick 腿恒挂 isGamePaused 门控调用点（0227/0313=World.d()V、0316=World.a()V），暂停=世界 tick 停=实体定格，活测窗内未见走动/掉穿，无需独立复验。

## 53. L-53 持久化正式收口批（2026-12-05，§52 挂账"正式收口项"兑现）

**修复腿（本批落地，未提交态→随本账入库）**：
- **负半区 `>>>4` 分桶**：SaveAssemble 实体/TE 分桶 + WorldOps DIRTY_CHUNKS 取块键，`floorDiv`/`>>4` 全改 `floor(x)>>>4`——era 六版 World/ChunkProviderGenerate 取块恒无符号移位（L574 案底），负半区游戏真 chunk=`2^28+n`；有符号移位致负半区实体/TE 永丢。floorDiv 死代码删。
- **原生世代实体回灌腿**：saveImport 收集门 `EraEntities.active() || M_SPAWN_ENTITY != null`（原生代=0316+ 有 spawnEntity 但无 EraEntities 登记），eraReadbackEntities 原生分支走 `spawnEntity.invoke`——0316/0320/0321/0325 实体回灌复活通。
- **getinfo 种子源=噪声腿**（用户令修）：统一 `seedInfo` 入口——era 六件读 Perlin 构造流主种子（48bit LCG，**十进制**显示，非列表/非十六进制），0327+ 换原生 `randSeed` 字段（`field <long>`）；旧码 era 段 `randSeedF=null` NPE 修。`noiseSeedLeg` 六槽钉（0227/0313/0316/0320/0321/0325）。
- **HUD 种子调试行**（用户令加）：GuiIngame 注入 XYZ(y42) 下方 y=52 插 `seed <十进制> src=<noise|field>`，javaagents 头行下移 y=62；种子由游戏线程首 tick 惰性 capture（`SEED_CACHE` 日志），渲染线程只读缓存——非 era/未进界不画。
- **difficulty 面取证转正**（用户质疑→读树+字节码双实锤）：era 六件 `GameSettings.difficulty`（public int，options.txt 持久化）→ Minecraft 每帧抄进 `World.difficultySetting` → EntityMob（==0 抹杀敌对）/EntityPlayer（==0 和平回血）真实消费；`javap -c` 各版唯一 World int 写腿 `putfield`（0227/0313/0325=`c`、0316/0320/0321=`b`，全 public int 直读合法）。getinfo 恢复 `difficultyF` 硬 require（0618/0629 欠账红腿复原），六 JSON 钉 difficultyF+族测试补对榫。**难度下界=Indev 20100205 之后→整个 infdev 世代全覆盖**；0618/0629 属"欠账未钉"非"功能缺位"，补钉时 FakeOps0618/0629 的 getinfo UNSUPPORTED 断言须同步翻正（归 op 面盘点批，本窗不碰既有红腿）。

**六版持久化往返活测矩阵（全绿）**：
| 版 | 载腿 | 实体 | TE/容器 | 种子往返 | 备注 |
|---|---|---|---|---|---|
| 0227 | GUI Load | PASS | PASS（EraContainers 箱+炉） | — | map 直塞腿 |
| 0313 | GUI Load | PASS | PASS（箱 5x264+32x1、炉 burn/cook） | — | era-grid |
| 0316 | GUI Load | PASS（Zombie/Giant h=20/180 精确） | **缺口**（容器未接入） | — | 原生 TE 空壳 |
| 0320 | GUI Load | PASS | **缺口** | **PASS**（SEED_CACHE 234953316206604 前后同值） | 玩家 yaw/pitch 逐位同 |
| 0321 | GUI Load | PASS（Skeleton h20 精确、Zombie 参战掉血） | **缺口** | PASS | saveexport rename 竞态=工具句柄锁非产品缺陷 |
| 0325 | **CLI saveimport** | PASS（抹场→eraEntities=2→h20 坐标逐位同 2.5/82/3.5） | **缺口**（eraTiles=0 实证） | PASS（seed 213391310683200+58 streams 回灌） | GUI 双钩 L-53 续已钉+织入实证，载体断代挂账（见下） |

**工具教训（0321 窗）**：saveexport 大响应 outbox 原子写 `~id.json → rename id.json`——轮询方持 `id.json` 句柄致 Windows `fin.delete()` 失败，DONE 全量滞留 `~id.json`（数据不丢）。收口测试纪律：发完 op 后**不轮询持锁**，延时一次性读，或直接取 `~id.json`。属测试工具竞态，非产品缺陷。

**§53 收口后挂账（更新）**：
- **0316+ 容器接入批**（TE 持久化）：0316/0320/0321/0325 四件 EraContainers 仅钉 0227/0313，原生 TileEntity 空壳/furnace GUI 传 null——需 10+ 槽逐槽取证门控（大箱 `invLargeChestClassG` 可能不存在）。
- ~~**0325 GuiHijack 双钩已钉、载体腿断代挂账（2026-12-05 L-53 续）**~~ → **§54 载体专项取证批已兑现**（GUI 载界 0325 复活，活测 GUI_LOAD_OK）。
- **方块放置检测移植批（2026-12-05 用户令，顺带发现）**：0316 窗活测见放置检测面（canPlace/ITEM_PLACE 校验腿）已接 0316+，**0227~0313 两件未接**——需树取证判代：查 0320/0321/0325 树该面相对 0316 是否原生修复/漂移（用户问"0320 后是否修复"），再决定 0227~0313 移植形制与 0316+ 是否需补重实现。
- **0227~0325 op 面盘点**（§52 既有项，本批新增素材）：0227 place/dig 借 `worldSetBlockMetaM` 临时腿、0325 GUIHijack 缺口、0316+ TE 容器缺口、0618/0629 difficultyF 欠账——逐版列真钉 vs 借旁路表。
- **EarlyInfdevReimplementation 拆分**（§52 既有项，未动）。

## 54. L-54 0325 载体专项取证批（2026-12-05，§53 挂账"载体腿断代"兑现）

**取证判决（javap -c 全量反汇编 0325-1640 实 jar，SHA 99da3b 对榫）**：
1. **旧"建界链 `d.a(String,int)`"翻案**：其体全量=5 字节 `this.M = name; return`——世界名 putfield setter，非建界腿。L-53 续挂账时的粗判作废。
2. **原生 `c/e` 直载腿=死路**（候选 B 淘汰）：`c.e.a(File)V`=FileInputStream 开验+`new client.f(d,d.p)` **未 start 即弃**+`d.a(null)` 卸界（零读盘）；`c.o.a(File)V`=FileOutputStream+`client.f.a()`→基类 `a.a.a.a()`=进度串两枚+`new com.a.a.a()` **反盗版陷阱类**。两屏 FileDialog 腿皆不可借。
3. **真载体=结构复刻 0321 `a(IIII)`**：0321 其体实锤=`a(null)`+gc+`new a.a.c.a()`（**空类 no-op**）+`new World()`+`a(World)V`，四参全弃；0325 `a(g)V` 与 0321 `a(f)V` 逐字节同形=全量进界腿（渲染器 `client.g.a(d,w,h)` 重建+`i()V`+纹理 `g.c(w)`+引擎 `e.a(w)`+声音 `g.a(w)`+gc），且=LOAD_WORLD 钩目标法（六件全有）——钩 ENTRY 天然更 capturedWorld。`run()` 冷启动段（`M!=null&&h!=null→new World()+a(World)V`）与主循环无载界检查互证：0325 游戏内建界只剩 a(World)V 一条活腿。
4. **World 形状零假阳实证**：0325 `c/i`（GuiScreen 基类）javap 实锤字段面 b/c/d/e(List)/f/g——**无 Random**；`g.<init>()V` 全量实锤=List×5+Random e+provider `u=a.a.e.b(new a.a.a.b(this))` 有效空界。

**实施（GuiHijack 载体退路，零新表槽）**：discover 载体段 `void(IIII)` 缺失时改走 `discoverLoadWorld`——mc 类上 `void m(W)V` 且 W=public 无参构造+系内声明 Random+List；`carrierEnter` 统一入口=0321 系直 invoke a(IIII)，0325 系=`a(null)` 卸界（onWorldLoaded null 守卫不误捕）→`new World()`→`a(World)V` 进界。两腿皆缺=GUI_LOAD_ERROR 响亮维持。

**台架**：62/62 全绿（基线 61/62→**清零既有红**：FeedTest 两红腿同步 §41 用户判决 [L-48k-bugfix 翻案]——两锚皆不可判=放行删他槽+guiLoadedDir 权威锚拒删新腿；+载体退路 6 检 fixture `a.a.g`/`d.a(g)V`）。

**活测（0325 窗 computer-use 实点）**：标题屏 Load level→劫持五槽屏（GUI_FEED slots=11111 ours=00010）→点 World4→进度屏 "Loading level/Reading chunks"→`WORLD_LOADED null`→`WORLD_LOADED id=1bba1d63`→**`GUI_LOAD_OK dir=...\saves\World4 ms=1262`**；entitylist N=15 玩家 0,81.6,0 h20；截图 HUD `seed 213391310683200` 对账组装件、地形零残留（L-48i 原 bug 不复现）。**0325 GUI 载界复活，§53 矩阵 0325 行 GUI 缺口闭合。**

## 55. L-55 save 屏 "Save file..." 压隐弃用批（2026-12-05，用户 bug 报"0325 测 save level 的 save file... 再次不可见"）

**案**：0325 活体 Esc→Save level 屏 [5] **整钮消失**（World5 与 Cancel 间空槽）。日志=GUI_FEED save=true 零 UNDISCRIMINABLE=**判别成功窗**→v3③ 压隐腿（`btnVisibleF.set(FALSE)`）生效→`c.r.a()` 首行 `if(!d) return` 完全不绘制（§42⑨ 链① 形制）。用户既往所见 0313 活体截图="Save file... (off)" **可见**（那窗恰是 sidecar 回包抢先=判别失败→fallback 改文腿，L628 当时判为"退化腿设计行为"）——两代 UX 不一致，用户判决=**不可见即 bug**。

**修复（apply save 分支一刀）**：压隐腿弃用，统一**可见+改文 "Save file... (off)"** 形制（零额外可见性码：`c.o.setLevels` 每帧自带 `get(5).d=true` 背书=§42⑨ 实锤形制；点击 id=5 仍被 REPLACE onAction save 分支吞=零危害不变）。`btnVisibleF` 解析/UNDISCRIMINABLE 日志保留（判别面仍供幽灵按钮三约束回归账）。

**台架**：FeedTest saveLeg +2 断言（[5] 可见+"(off)" 文本）=62 checks；run.ps1 **62/62 GREEN**。

**活测（0325 窗 computer-use 全链复跑）**：标题 Load level→点 World4（载体退路再验 GUI_LOAD_OK）→Esc→Save level→截图 **`Save file... (off)` 可见**，与 0313 UX 一致=用户 bug 销案。

## 56. L-56 save 屏 [5] 终形制=常灰态批（2026-12-05，用户判决翻 L-55 改文腿）

**用户反证**：标题屏 `Play tutorial level` **常灰态可读**（Notch 原生惯用法 `initGui get(2).enabled=false`），"disabled=幽灵不可读"判决不合理。**0325 `c.r.a(d,II)V` 绘制体全量实锤**：三态穷举=normal（面行 66+文本 `0xE0E0E0`）/hover（面行 86+`0xFFFFE0`）/disabled（面行 46+文本 `0xA0A000` 暗黄）——§42⑨ 当年"文本色≈底色"读法系对暗面情形的过度概括；活体对照=标题屏该钮文本清晰可读。**判决改**：save 屏 [5]=**enabled=false 常灰态**（原生文本不动、面自动转暗=era 惯用法自解释），L-55 "(off)" 造字腿降为 UNDISCRIMINABLE 退化窗专用。

**实施**：`resolveButtonFields` 三约束钉中 visible 后**另一 boolean=enabled**（bools 恰二元门在前=零假阳；`btnEnabledF` 新形制缓存）；apply save 分支=`btnEnabledF.set(FALSE)`（判别失败窗维持 "(off)" 改文退路）。点击双闸=原生命中测试 `if(!c) return false`（`c.r.a(II)Z` 首行实锤）+ REPLACE 吞 id=5。可见性=c.o.setLevels 每帧 `get(5).d=true` 背书零额外码。

**台架**：saveLeg 补 `o.b()` 文本腿装配（fixture 缺真身覆盖腿=一红即装配非行为）+三断言（可见∧enabled=false∧原生文本）=**62/62 GREEN**。

**活测（0325 新窗全链）**：标题屏（常灰参照物同屏在画）→Load level→World4 载界→Esc→Save level→截图 **`Save file...` 常灰态上屏**（暗面+可读文本，与 Play tutorial level 同款）=终形制落账。

## 57. L-57 0316+ 容器专项取证批（2026-12-05，§53 挂账"容器接入批"取证段）

**证据**=javap 全量转储 %TEMP%\mcsave\fx-te\x{0316,0320,0321,0325}（正身 jar：0316=inf-20100316.jar ad7b3c、0321=inf-20100321.jar 2c8947——⚠hidden/dev 变体同目录勿混）。

**§53 挂账翻案**："原生 TileEntity 空壳"半对半错——**TileEntity 类族确实不存在**（"TileEntity"/"NBT" 字符串四版零命中，无注册表无工厂调用），但**容器类族+World/chunk TE 存储+GUI 全链俱在**（0316 除外，见下）。真病灶=**Block.a_() TE 工厂全 jar 零调用者**→h/g(III) 恒 null→箱/炉点击=传 null 进 GUI=容器 NPE 案延伸覆盖 0321/0325（原判 0227~0320 扩带）。

**四版形制矩阵**：

| 件 | IInventory | 容器包（基/炉/箱） | World TE 腿 | Chunk k=Map | GuiChest/GuiFurnace | 大件 |
|---|---|---|---|---|---|---|
| 0316 | 待钉 | a.a.b.a.{a,b}（3 类） | **无** | **无** | client.c.a.i / client.c.a.c（绑 a.a.b.a.b） | 待钉 |
| 0320 | 待钉 | a.a.b.a.{a,b,c} | g(III)/a(III,TE) | ✓(a.a.e.d) | 同字母 | 待钉 |
| 0321 | 待钉 | a.a.b.a.{a,b,c} | g(III)/a(III,TE) | ✓ | 同字母 | 待钉 |
| 0325 | **net.minecraft.a.b**（六法 a()I/a(I)k/a(II)k/a(I,k)V/b()S/c()I） | **a.a.c.a.{a,b,c}**（基=public World a+int b/c/d+d()V；炉=a.b：k[]e 3 槽+f/g/h=burn/burnTotal/cook+原生烧炼 d()（200tick 常量在体）；箱=a.c：k[]e **36 槽数组/27 可见**（a()I=27、c()I=64、b()="Chest"）） | **h(III)/a(III,TE)/i(III)** | ✓（d(III)get/a(III,TE)set/e(III)remove，Chunk=a.a.e.d） | client.c.a.i(PlayerInv,IInv)/client.c.a.c(PlayerInv,a.a.c.a.b) | **net.minecraft.a.a(String,IInventory,IInventory)** ✓存在 |

**0325 附加实锤**：ItemStack=net.minecraft.a.b.k（public int a/b/c/d 四字段+ctor(III)）；PlayerInventory=a.c.e.b（implements a.b，player 字段 b）；**GUI 腿活**=client.g.a(EntityClientPlayerMP，an=Minecraft 字段)覆写 a(IInventory)V→new c.a.i→Minecraft.a(c.i)V、a(炉容器)V→new c.a.c→同（基类 a.c.e.a 双腿=空 stub 勿误读）；World.j(III)Z=方块实心判（非 TE 判，勿混）；BlockChest=a.a.c.a（类，与容器包同名不同物）、BlockFurnace=a.a.c.s（皆带 a_() 工厂+blockActivated a(W,III,a.c.e.a)Z）。炉 b()="Chest"=原版怪（0316/0320/0321 同形，非误钉信号）。

**路线判决（设计定稿）**：
- **0320/0321/0325=原生复活腿**：REPLACE BlockChest/BlockFurnace.blockActivated→get 缺则 new 容器+置基类 world/x/y/z 三字段+World.add 登记→player.displayGui(真容器)→**原生 GUI 复活**（GuiChest/GuiFurnace 零注入）；邻箱拼大件用原生 net.minecraft.a.a。持久化=agent 侧坐标登记册（a_() 死=TE 只可能由我方创建，登记册完备性成立）+World.get 读回→saveexport tiles 0415 形；import=new+登记；炉烧炼=onTick 调原生 d()（游戏无 TE tick 驱动，待终验）。
- **0316=0227/0313 同路线**（World/chunk 零存储）：agent 登记册持**真容器实例**（类存在，优于 Proxy 路线）或 Proxy，GUI 走 client.g.a 双腿原生开。
- EraContainers 扩展门控=iinventoryClassG 四件补钉+原生模式新槽（useNativeTE=World TE 腿存在）；勿抄字母（0316~0321 容器包 a.a.b.a、0325=a.a.c.a；World 腿 g/h 漂移）。

**剩余钉值（实施窗开工清单）**：0316/0320/0321 IInventory 字母；0316 大件类存在性（不存在→Proxy 拼 54 槽）；0316 容器包 {a,a.a,a.b} 谁=炉谁=箱（"Chest" 在 a.b=炉怪名，箱疑 a.a，需 javap 槽数断）；0320/0321 大件字母（0325=a.a 推同，需验）；四版 ItemStack 字段字母（0325=k.a/b/c/d 语义 id/count/dmg? 需 -c 对榫）；0316/0320/0321 blockActivated 字母+BlockChest/BlockFurnace 类字母（0325 已钉 a.a.c.a/a.a.c.s）；TE tick 驱动有无（World.e() 体扫 chunk k 调用）；0316 箱 GUI 数据源（GuiChest(IInv,IInv) 第二参=Proxy 可行）。

### 57.1 实施段（2026-12-05，本批落地）

**钉值终表（javap -p/-c 实锤，四版）**：
- IInventory=`net.minecraft.a.b` 四版恒同（六法 a()I尺寸/a(I)k/a(II)k/a(I,k)V/b()S名/c()I上限）。大件=`net.minecraft.a.a(String,a.b,a.b)` 四版俱在（0316 翻案：存在，非 Proxy 拼 54）。
- ItemStack=`net.minecraft.a.b.k` public int a/b/c/d；**-c 语义对榫**：`a()`/`b()` 用 `i.b[c]`/`x.b[c]` 索引 ⇒ **c=id**；`a(int)` 改 a 读 c/d ⇒ **a=count, d=dmg**（b=anim 旁支）。四版同形（isIdF=c/isCountF=a/isDmgF=d）。
- displayGui 双腿=client.g.a(EntityClientPlayerMP) 覆写 `a(a.b)V`/`a(炉类)V`，字母皆 "a"（四版俱在，非仅 0325）。
- blockActivated=`a(World,III,a.c.e.a)Z` 字母 "a"；BlockChest/BlockFurnace：0316/0320/0321=`a.a.b.a`/`a.a.b.s`（World=a.a.e/a.a.f/a.a.f），0325=`a.a.c.a`/`a.a.c.s`（World=a.a.g）。
- **TE tick 驱动翻案**：0325 基类 `a.a.c.a.a` 带 public World a + int b/c/d + `d()V`，且 **World.b() 循环 `getfield a:List → TE.d()V`** 实锤；`Chunk.a(IIILTE)V` 一次完成 置 world/xyz 字段 + `Map.put` + **`World.a.add(TE)`**（pin10 全量体实锤）⇒ 经 World.add 登记的炉被游戏自驱烧炼。0320/0321 基类 `a.a.b.a.a`=空壳零成员无 d()=无原生 tick；0316 容器包仅 {基 a, 炉 b} **无箱类**+World a.a.e 零 TE 存储。

**路线落地**：
- 0316=**纯数据接入**（与 0227/0313 同路线：Proxy 箱 27 槽 + 真炉 a.a.b.a.b + agent 登记册 + agent 自烧），EraContainers 零改动即活。
- 0320/0321=真箱类 a.a.b.a.c（chestStacksF=a）替代 Proxy + 真炉 a.a.b.a.b + agent 自烧（无原生 tick）。
- 0325=真箱 a.a.c.a.c（chestStacksF=e）+ 真炉 a.a.c.a.b（e/f/g/h）+ `nativeSmelt=true`：furnaceHandle 建炉后经 teAddM 登记 → World.b() 自驱 d() 烧炼，tick() 跳过 agent smelt 避双速。

**Java 改动**：VersionTable +chestClassG/chestStacksF/teAddM/nativeSmelt(Boolean) 四槽（teGetM 既有，四版一律留 null ⇒ op 走 agent 登记册）；EraContainers resolve() 惰性加载真箱类/字段+teAdd、chestHandle 真箱实例分支、furnaceHandle teAdd 登记、tick() nativeSmelt 门。

**活测抓出并修复的真 bug**：teAdd 反射初版用 `getMethod(teAddM, III, teFurnaceClass)`——但 World 登记腿声明参数=TE **基类** a.a.c.a.a，炉子类 a.a.c.a.b 精确匹配即 `NoSuchMethodException`，resolve() 期炸、污染全部容器 op。改按 (name,4 参,末参 isAssignableFrom(炉类)) 扫描定位。0325 活体重启后 getchest 不再抛该异常（resolve 干净加载实锤）。

**台架**：A2TableInfdevEntityTest 四版 +CHEST/FURNACE_ACTIVATE 钩断言（hooks 计数 +2）+iinventoryClassG/invLargeChestClassG/idChest/chestClassG/nativeSmelt/chestStacksF 分版断言；**62/62 全绿**。

**端到端 GUI+内容+原生烧炼+saveexport 读回活测=挂账**：place op 在 0325 因 `setBlockM` 未钉 UNSUPPORTED（=下一批「放置检测移植批」§53 L832 缺口），无箱块可放⇒容器内容/烧炼/saveexport tiles 腿的端到端验证顺延至放置批落地后（自然交接，非本批缺陷）。

## 58. L-58 放置检测移植批（2026-12-05，§53 L832 挂账兑现）

**挂账原文纠偏**：§53 L832 写"已接 0316+，0227~0313 两件未接"——grep 实测**恰好反向**：0227/0313 放置面完整（含 ITEM_PLACE 钩，§52 放置案已落地活测），真缺口=**0316/0320/0321/0325 四件**（0316 仅 placeGetBlockIdM/worldSetBlockMetaM/blockBlocksListF 三槽，余三件零放置槽零钩）。本批按实测形制记账。

**判代取证（javap -p -c 四版正身 jar，x{0316,0320,0321,0325} 解包）**：
1. **0320 后无原生修复（用户问判决）**：四版 `a.b.d`（ItemBlock）`onItemUse(ItemStack,World,IIII)Z` public final 反汇编**逐字同 0313 形**——碰撞盒 `x.a(III)AABB` 孤儿表达式残骸+`canPlace(W,III)Z`+写块+`onPlaced(W,IIII)V`+音效+栈减，**零实体占用检查**（无 checkIfAABBIsClear/EntityMap/getEntities 调用）。占用 NPE 案扩带 0316~0325 全段。⇒ 四版全需本仓 REPLACE 补腿，形制=0313 原体复刻+占用门。
2. **占用腿断代新形**：0316+ World **无 EntityMap 字段**（0313 worldEntityMapF=a 路死，provenance"无 EntityMap 世代"实锤）——改走原生 `World.getEntities(Entity,AABB)List`（四版字母恒 a）：逐 loadedEntityList（0316/0320/0321=i=f() 同表、0325=j=g() 同表）测 `Entity.q` 盒交，except=null 走 if_acmpeq 跳=合法，player/agent 实体同表零镜像。新槽 `worldGetEntitiesM`。
3. **写腿字母随版漂移**（onItemUse 调用点实锤，非签名猜）：0316=`b(IIII)Z`（=既有 setBlockM 同面）；0320/0321/0325=`c(IIII)Z`（setBlockWithNotify 等价；a(IIII)Z=裸腿留档不取——b1.2_02 同形陷阱群同款纪律）。place op 借 setBlockM 转正=§57 挂账"无箱块可放"解锁。
4. **0325 Block 迁包断代**：`a.a.b.x`→`a.a.c.x`（0321 对照实锤），字母群漂移：ibBlockIDF at→**au**、onBlockPlaced e→**g**、stepSound aw→**ay**；canPlace a/collbox a/getStep b/vol a/pitch b/blocksList c 四版恒。

**实施**：VersionTable +worldGetEntitiesM 一槽；EraPlacement resolve() 加 worldGetEntities 惰性腿+`occupancyClear()` 分派（钉 worldGetEntitiesM 走原生 getEntities，未钉维持 EraEntities.gridClear EntityMap 路=0227/0313 行为零变）；四版 JSON 补放置槽群+ITEM_PLACE 钩（desc World 字母随件 e/f/f/g，a.b.d public final 17）+0320/0321/0325 补 blockClassG/getBlockM/setBlockM=c。explodeActive 连坐核查：0320+ worldParticleM 未钉=false 维持，零波及。

**台架**：A2TableInfdevEntityTest 四版 +ITEM_PLACE 钩断言（hooks 计数 +1）+放置槽群分版断言（0325 漂移群单列）；**[L-43] 负判决翻案**——"0320+ block 面不承载"改"setBlockM=c/getBlockM=a 转正、getMetaM 留 null 响亮"；**62/62 全绿**。

**活测（0325 实例，agent jar 重启后）**：transform 日志 `REPLACED json:inf-20100325:ITEM_PLACE @ net/minecraft/a/b/d [a(Lnet/minecraft/a/b/k;Lnet/minecraft/a/a/g;IIII)Z]` 织入实证；op 面 place(2,68,2,54)→getblock id=54、dig→id=0、blockId=999→REJECTED 界校验——**§57 端到端挂账的"无箱块可放"腿兑现**。残留：右键 GUI 全链（持物右键→占用拒放→开箱→烧炼→saveexport tiles 读回）需鼠标交互窗测，挂 §59 候选；0316 件 JSON 增量=钩+槽（place op 既有路已活测），重启织入实证顺挂。

**§58 收口后挂账（更新）**：0316+ 容器接入批 ~~（§53）~~ 已完（§57）；放置检测移植批=本批完；右键 GUI 端到端+0316 重启实证=新挂；op 面盘点批、EarlyInfdev 拆分批维持。

## 59. L-59 op 面盘点批（2026-12-05，§53 L833 挂账兑现；用户令收窄=只盘早期 infdev 六件）

**范围判决（用户令）**：后期 Infdev（0607~0630 带）+Alpha+Beta 的 op 面在大扩版批已基本覆盖，本批**不重盘**；但那些代**缺 mca-runtime-v1 指纹 JSON**（硬编码表承载）=独立缺口，挂账不做（见下挂账⑥）。

**方法**：CommandChannel.KNOWN_OPS（38 op+listops 自省）× WorldOps/EraEntities/EraPlacement/EraContainers 分派门 × 六件指纹 JSON ops 槽位实况，逐格判决 **真钉 / 借旁路 / 部分 / UNSUPPORTED**。零猜：每格都有 require/门控点或槽位缺键背书。

**能力矩阵**（列序=0227/0313/0316/0320/0321/0325）：

| op | 0227 | 0313 | 0316 | 0320 | 0321 | 0325 | 依据 |
|---|---|---|---|---|---|---|---|
| place/dig/fill/replace | **借旁路** | 真钉 | 真钉 | 真钉 | 真钉 | 真钉 | 0227 setBlockM/getBlockM 未钉，WorldOps.setBlock 走 EraEntities.opsSetBlock=worldSetBlockMetaM=a（爆炸面腿含 notify）；0313=b；0316=b；0320+=c（§58 调用点实锤） |
| getblock | ✗ | ✓ | ✓ | ✓ | ✓ | ✓ | 0227 getBlockM null=getblock 族补闸响亮（L-39） |
| getmeta | ✗ | ✓d | ✓d | ✓d | ✓d | ✓d | **[L-59 补钉]** 0320/0321/0325 getMetaM=d 转正（javap -c：World.d(III)I→Chunk.b(III)I→NibbleArray.a(III)I=data 半字节读，三版逐字同形；越界返回 0 vs 0316 返回 15=形制差不影响语义） |
| settime/setspawn/tp | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | worldTimeF=int 自适应（L-22 三腿）+spawn float 腿+setPosRotM=b 六件全钉 |
| setlook/setmotion/getplayer/sethealth | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | yaw/pitch/mot/pos/healthF=W 全钉 |
| getinfo | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | 只读快照面 |
| inv | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | invF/invMain/invCur/is 三件全钉（resolveInvFace 不涉 Item 注册表） |
| getchest/setchest/getfurnace | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | §57 容器批（0227/0313 Proxy 箱+agent 自烧；0316~0321 登记册+自烧；0325 原生 TE tick） |
| spawn | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | 0227/0313=era 双轨（spawnEntityM 未钉+EntityMap 镜像）；0316+=原生 spawnEntityM=a；kind：0227/0313 含 arrow，0316+ 无 |
| explode | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | 0227/0313=EraEntities 复刻；0316+=explodeActive 移植面（worldParticleM+worldSetBlockMetaM，§52 批三） |
| entitylist | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | 0227/0313=era 权威表（entityListM null 回落 L1806）；0316+=原生 entityListM f/g |
| saveexport/saveimport | ✓* | ✓ | ✓ | ✓ | ✓ | ✓ | §39/§52 腿全钉（0227=chunkMapF=h；*0227 saveimport=CPG.h map-direct-inject 特形 L-52） |
| setdifficulty | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | difficultyF 种子源批转正（0316/0320/0321=b、0227/0313/0325=c） |
| listops | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | agent 侧自省零游戏调用 |
| **save** | ✗ | ✗ | ✗ | ✗ | ✗ | ✗ | **结构性缺位**：六件 saveWorldM 全 null（§13 L-24 判决=World 无 (Z)V 存盘腿，走 AnvilWorldWriter/静态另结构）；写 op 须 save=false 发（send48k 默认即 false） |
| setmeta | ✗ | ✗ | ✗ | ✗ | ✗ | ✗ | setMetaSilentM/observersF/light6M 六件全缺（§11 notify 断代=转正前置欠账本体） |
| grow | ✗ | ✗ | ✗ | ✗ | ✗ | ✗ | idCrops/cropsRipeMeta/setMetaSilentM/observersF/light6M 全缺 |
| getlight | ✗ | ✗ | ✗ | ✗ | ✗ | ✗ | getLightM 未钉 |
| genscatter | ✗ | ✗ | ✗ | ✗ | ✗ | ✗ | scatterClassG 未钉（0327 起才有矿石团生成器钉例） |
| give/setarmor/clearinv | ✗ | ✗ | ✗ | ✗ | ✗ | ✗ | Item 注册表三槽 itemClassG/itemsF/addStackM 全缺（era 仅 ItemStack 面） |
| drop | ✓ | ✓ | ✗ | ✗ | ✗ | ✗ | era 腿（L-47 直构 ItemStack+EntityItem 入双轨）门控=spawnEntityM 未钉且 EntityMap 已钉→0316+ 走原生 require 但 give 面缺=响亮 UNSUPPORTED |
| invulnerable | ✗ | ✗ | ✗ | ✗ | ✗ | ✗ | iframesF 六件全缺 |
| playsound | ✗ | ✗ | ✗ | ✗ | ✗ | ✗ | playSoundM 未钉（0316 provenance 记 playSoundEffect a=候选，未走 ops 接线） |
| kill | ✗ | ✗ | ✓ | ✓ | ✓ | ✓ | setEntityDeadM=b+entityListM 0316+ 全钉；0227/0313 三重死面（§25） |
| clear | ✓ | ✓ | ✓ | ✗ | ✗ | ✗ | 需 setEntityDeadM+entityListM+itemEntityG——0320/0321/0325 itemEntityG 未钉 |
| clone | ✗ | ✓ | ✓ | ✓ | ✓ | ✓ | getBlockM+setBlockM 组合；metaFace=setMetaSilent/getMeta 双非空才带 meta→六件恒 id-only（0320+ 补钉后 getMeta 读腿可用，写腿仍缺=静默降 id-only） |
| gridstat | ✓ | ✓ | ✗ | ✗ | ✗ | ✗ | era-only 门（active=entityMapClassG 已钉）→0316+ 报 "not-era"；0227/0313=EntityMap 网格实况对账 |
| weather/sleep/setxp/getxp/sethunger/gethunger/giveeffect/removeeffect/setgamemode/potiontest | ✗ | ✗ | ✗ | ✗ | ✗ | ✗ | cap* 门控全 FALSE/null（b1.5+/b1.8+/b1.9-pre 语义，早期代结构不承载=设计内响亮） |
| getbiome | ✗ | ✗ | ✗ | ✗ | ✗ | ✗ | biomeWcmM 未钉（a1.2.0+ 面） |

**统计**：六件全通 15 op（含 listops）；借旁路 1 族（place/dig/fill/replace @0227）；部分通 4 op（getblock/drop/kill/clear/clone/gridstat 分段）；恒 UNSUPPORTED 18 op。

**本批实施（低成本补钉，盘点即兑现）**：0320/0321/0325 三件 JSON 钉 `getMetaM=d`（上表取证）；A2TableInfdevEntityTest [L-58] 负判决翻正（getMetaM 四件恒 d）；**台架 62/62 全绿**（build 74 json→jar）。

**§59 挂账（缺口清单）**：
1. **save op 六件恒 UNSUPPORTED**——最大结构性缺口；账面上唯一持久化路线=saveexport/saveimport 外挂对（CLI/storage 侧若仍发 -Save 需改道，本批未查 CLI 侧，留 storage 接线批）。
2. setmeta/grow/clone-meta 族=setMetaSilentM+observersF+light6M 三槽群逐版取证批（§11 notify 断代本体，0316 provenance 候选 c(IIII)V 形另案）。
3. give/setarmor/clearinv/drop(0316+)=Item 注册表面（itemClassG/itemsF/addStackM）早期代取证批——0316+ drop 现走 require 死路，补钉即通。
4. getlight/scatterClassG/playSoundM/iframesF 单槽零散欠（各版候选字母已在 provenance 留痕，逐槽取证可补）。
5. ~~0325 status=fingerprint 未转正（活测面已 §57/§58 双实证，转正=流程性盖章批）~~ → **§90 补账批盖章（2026-12-06）：status→live**。
6. **后期 Infdev（0607~0630 带）+Alpha+Beta 缺 mca-runtime-v1 指纹 JSON**（用户令本批不做，记账）——op 面已由硬编码表覆盖，缺口=数据化收口。
7. §58 残挂维持：右键 GUI 端到端、0316 重启织入实证。

## 60. L-60 EarlyInfdev 拆分批（2026-12-05，§52 定案兑现；用户令=高优先）

**范围**：§52 定案九类 `modules/earlyinfdev`——本批落 **ReimplCore/ReimplSpawn/ReimplExplosion/ReimplPickup/ReimplQueues** 五类（+已就位两文件 EraContainers/EraPlacement 平移）。**ReimplSave 未建**（=拆分③：WorldOps L-46/48a 外挂 save 段+RLE 腿迁入+0227~0325 持久化验收，下批）。

**实施记录**：
- **拆分①（提交 3cffb40）**：三件 git mv 平移 `modules/earlyinfdev`+包声明/导入同步；Transformers 三 FQCN 常量+EraInjectTest 两处 owner 串改道；跨包六成员翻 public（MCAHooks.log、WorldOps.resolve/declaredField/worldPlayer、ReimplCore.tickMismatch/snapGround）。台架 62/62=零行为变化实证。
- **改名**：EraEntities→**ReimplCore**（git rename 97%+，全仓引用同步；Transformers.ERAMENTITIES 常量改指）。
- **切分四类**（逐字搬移+显式限定，行为中性）：
  - **ReimplPickup**=`onItemTick`（ERA_ITEM_PICKUP EXIT 注入体+0316 幽灵吸量相位）；
  - **ReimplExplosion**=`blockDrop`/`blockDropCore`/`explode`（0320 移植算法）+`intoWorld`/`packPos`/`unpackX..Z`/`blockDensity`（ERA_BLOCK_DROP/ERA_PLAYER_DROP 注入体+WorldOps 爆炸 op 腿）；
  - **ReimplSpawn**=`TEXTURES`/`SIZES`/`setupResurrected`（复活实体手置 setter 群，纹理兜底+尺寸断代）；
  - **ReimplQueues**=`ARROW_PENDING`/`BOOM_PENDING`+`onArrowBorn`/`onCreeperBoom`（ERA_ARROW_ADD/ERA_CREEPER_BOOM 注入体）+`drainBoomNative`/`drainArrows`/`clear`（tick 排空腿集中，CME 纪律不变）。
  - ReimplCore 1527→**959 行**；tick 两收件箱块+onWorldSwitch 清账改道 ReimplQueues。
- **注入点映射更新**（Transformers）：blockDrop/playerDrop→REIMPL_EXPLOSION、onItemTick→REIMPL_PICKUP、onArrowBorn/onCreeperBoom→REIMPL_QUEUES；ERA_ITEM_TICK 门控（entityMapClassG!=null）语义零变。

**javac 暗坑实录（教训入册）**：JDK8 同包新类**裸引用** ReimplCore 包私有成员，在"整目录批编译+隐式编译"混合时序下报 `找不到符号`（位置=调用类），且 **public 化也无效**、错误计数截顶 100 掩盖根因——唯一稳定解=**全部显式 `ReimplCore.` 限定**（ReimplQueues 首编即全限定=零错实证）。另 PS5 编码纪律：文件手术必须 `[IO.File]::ReadAllText/WriteAllLines + UTF8Encoding($false)`，`Get-Content` 默认 ANSI 会把中文注释烧成 mojibake；git 暂存区取原始字节用 `git cat-file blob :<path>`+Start-Process 重定向。

**验收**：build 通过（74 json→jar）；**台架 62/62 全绿**（EraInjectTest 织入 18 检含新 FQCN 常量断言=注入链路完好）。

**§60 挂账**：①ReimplSave 拆分③（下批，含 WorldOps L-46/48a saveexport 段+RLE 腿迁出+0227~0325 持久化端到端）；②EraContainers→ReimplContainers、EraPlacement→ReimplPlacement 改名盖章（类已就位，改名并入拆分③顺手）；③§59 挂账 1~7 维持不变。

**§60 追加·拆分③实施段（2026-12-05 收口，①②销账）**：
- **改名盖章（6a8e73a）**：`git mv` EraContainers→**ReimplContainers**、EraPlacement→**ReimplPlacement**；同步面=Transformers 常量（ERACONTAINERS/ERAPLACEMENT→REIMPL_CONTAINERS/REIMPL_PLACEMENT，FQCN 串随类名）+EraInjectTest import/owner 串/断言文案+WorldOps/MCAHooks import+SaveAssemble/HookTargets 注释。全仓 `EraContainers|EraPlacement` 零残留。台架 62/62。
- **ReimplSave 迁出（b06bd09）**：WorldOps **4201→3123 行**——saveexport 枚举腿（环∪cache∪RETAINED 三账+appendRleBytes/appendRleNibble/appendByteArray 编码腿）、saveimport 读盘装闸腿（readChunkDat/nibFrom/ProviderHandler Proxy 换 provider+level.dat Time/spawn/Data.Player/Streams 回灌+0227 CPG.h map 直塞特形）、状态账（DIRTY_CHUNKS/RETAINED/saveFace/importSession+Retained/SaveFace/ImportSession 三类）整体迁入 `modules/earlyinfdev/ReimplSave.java`（1138 行）。门面三件=**markDirty**（WorldOps.setBlock 脏账单刀，>>>4 域纪律原样）/**onWorldSwitch**（resolve 清账）/**providerFor**（noiseSeedInfo 解 Proxy 腿）；CommandChannel/GuiHijack 调用点直改 ReimplSave.saveExport/saveImport（op 分派门不动）。
- **跨包纪律兑现**：WorldOps 24 成员翻 public（require/getLongV/getIntV/getDoubleV/healthField/livingClass/ENTITY_ID_BY_CLASS/invokeSetPosRot/numTriple/numPair/eraReadbackEntities+worldTime/spawnXYZ/ePosXYZ/eMotXYZ/eYaw/ePitch/setPosRot Field 槽）；ReimplSave 内**全部显式 `WorldOps.` 限定**（§60 暗坑预防）；eraReadbackEntities 留 WorldOps（spawn 家族归属，saveimport 跨调）。entityListM 缓存拆双份（WorldOps entitylist op 用/ReimplSave 实体腿用，per-instance 解析同纪律）。
- **脚本暗坑新录**：PS5 `string + array` 走字符串拼接（元素空格连接）非数组扩——门面段被压成单行；修=数组字面量整体 `-join $nl` 先行。另 ReadAllLines+WriteAllText 尾换行丢失，提交前补。
- **0325 活测端到端（acc60d 全链 PASS）**：place 标记 50@(100,64,100)+settime 12345+setspawn 12/65/34+spawn pig+setchest 5x3 → saveexport（loaded=916、entities=1、tiles=1、streams=58、dirtyMissing=0）→ SaveAssemble 盘写 916 dat → **覆写标记=20+settime 999999（活体分叉）** → saveimport（imported=916=loaded、proxy=installed、era=ok ReimplCore:1 eraTiles:1、player=ok、streams=58）→ 回读对账：getblock=**50**（Proxy 缓存遮蔽活体 20=导入件真回灌）、time=**12462**（999999→12435 回灌+27 tick）、spawn=**12/65/34**、entitylist **Pig 在账**、getchest **0=3x5**。0227 map 直塞特形=台架面确认（StorageTest 119 检+代码逐字节平移，§59 前窗 GUI Load PASS 判决不受本批影响）。
- **拆分④收口**：本段=§60 终账；拆分批（§52 定案九类）全部落地。挂账①②销账，③§59 挂账 1~7 维持。下一批=**Infdev~Beta 指纹 JSON 数据化**（硬编码表→mca-runtime-v1，姊妹仓 LegacyMCLocalization 索引对账缺席清单，开工时机待用户令）。

## 61. L-61 可接入 op 补钉批（2026-12-05，用户令"测完之后再补一些可以接入的op"）

**档一·0227 方块面转正（本段）**：
- **取证定谳**（实 jar inf-20100227-1433 javap -c，转储=%TEMP%\w0227.txt）：World=`a.a.e` 两唯一形——`public final int a(III)I`=getfield `k:La/a/f;`(CPG)→invokevirtual `f.a(III)I` **纯委托**=getBlockId；`public final boolean a(IIII)Z`=`k.a(IIII)Z` 写成功后 `j:List` 观察者循环 `a.a.b.a(III)V`=setBlockWithNotify。判决链=§12 候选→§13 CPG 诱饵翻案→§35 挂账 jar -c 未证→**本档 -c 定谳**（与 0313+ 同字母 a）。
- **补钉**：`inf-20100227.json` ops 增 `getBlockM:"a"`+`setBlockM:"a"`（provenance 不动，详账在此）。**getMetaM 维持 null=结构性**：0227 chunk 仅 blocks 单数组无 data 半字节面（SaveFace data/sky/blockLight=0227 null 实证）——`b(III)`=BlockMaterial、`c(III)F`=光照常数、`d(III)Z`=别物，三候选全非 meta，档二 getmeta 取证同步收口=**不补**。
- **行为面判决**：place/dig/fill/replace 分派从 `ReimplCore.opsSetBlock` 旁路切原生 `setBlockM=a`——**同法零漂移**（worldSetBlockMetaM=a 即同槽同方法，旁路本就调它）；旁路腿自此对 era 六件恒休眠（M_SET_BLOCK 全非 null），代码保留不删（draft 画像件防线）。新解锁：**getblock/getblocks**（读腿）、**clone**（§59 矩阵 ✗→✓）、replace 读侧对账。
- **台架翻正**：A2TableInfdevProtoTest——else 分支负判决翻正 a/a+getMetaM null 结构断言；L-39 补闸两负腿（getBlockId/setBlock）+L-42 y127 负腿退役（转正后无响亮语义），getMeta loud 腿保留。**62/62 全绿**；jar 18:18 重编净版核验（earlyinfdev 14 类+jar 内 JSON getBlockM 在账）。
- ~~**活测挂账**：0227 getblock 端到端=待用户六版自测窗口收口（对账腿=place 50→getblock 50→saveexport 脏账；通道 send48k -Ver 0227 可用，实例 l48k-0227 通道在盘）~~ → **§69 用户活测窗收口**。
- **§59 矩阵更新**：place/dig/fill/replace 0227 借旁路→**真钉**；getblock 0227 ✗→**✓**；clone 0227 ✗→**✓**。

**档二·playsound/clear 补钉（本段）**：
- **取证**（实 jar javap -s 全类扫描，脚本=%TEMP%\mcsave\forensic61*.ps1）：
  - **playSoundM**：六件 World（0227/0316=a.a.e、0313/0320/0321=a.a.f、0325=a.a.g）均 `public final void a(DDD,String,F,F)V`=playSoundEffect **六件同字母 a 唯一命中**（0316 provenance 候选本批定谳）→ 六件 JSON 钉 `playSoundM:"a"`，**playsound 六件 ✗→✓**。
  - **itemEntityG**：0320/0321/0325 全 jar ctor 扫描 `(World,DDD,ItemStack)V` 唯一命中=**net.minecraft.a.c.c.b 三版恒定**（与 0227/0313/0316 同字母；client.f.b 六 double 形=渲染类非 EntityItem，排除）→ 三件 JSON 补钉，**clear 0320/0321/0325 ✗→✓**（setEntityDeadM+entityListM 本已钉，门即此槽）。
  - **0227 getmeta 判决=不补（结构性）**：`b(III)`=BlockMaterial（x.ax 查表）、`c(III)F`=光照常数、`d(III)Z`=别物，三候选全非 meta；0227 chunk 无 data 半字节数组（SaveFace data/sky/blockLight null 实证）=meta 时代未至。
- **台架**：A2TableInfdevProtoTest +2 断言（playSoundM/itemEntityG 两件对榫）、A2TableInfdevEntityTest +2 断言（四件）。**62/62 全绿**；jar 18:32 重编净版（jar 内三件新键核验在账）。
- **§59 矩阵更新**：playsound 六件 ✗→**✓**；clear 0320/0321/0325 ✗→**✓**。
- **维持挂账（档三不补，判决不变）**：save（结构缺位）、setmeta/grow/clone-meta 三槽群（setMetaSilentM+observersF+light6M 逐版反汇编批，§59 挂账②）、give/setarmor/clearinv/drop(0316+) Item 注册表（挂账③）、getlight/iframesF（挂账④部分）、biome/weather/cap* 族（结构性）。
- ~~**活测挂账**：0227 getblock/clone + 六件 playsound + 三件 clear 的端到端=待用户自测窗（通道 send48k 各 -Ver 可用；playsound=听觉确认零副作用，clear 建议带 cx/cy/cz/rad 圆柱参数局部清）~~ → **§69 用户活测窗收口**。

## 62. L-62 六版活体自测 bug 批（2026-12-05，用户自测回报四项：0227 全项+0313/0316 物品栏/掉落物）

**L-62a GuiHijack:349 NPE×2（活体栈，整劫持面 DISABLED）**：
- **根因**=feed 清账腿 `savesDir.size()>8 → clear()` 连**当前屏**条目一并清光；tick() 同屏路径只重算局部 saves 不回写 savesDir → 第 9+ 个屏实例点击腿 `new File(null,...)`=NPE（活体栈 GuiHijack.act:349 两条同形）→ disabled() 永久停用。
- **修复**=清账保留当前屏两份条目（savesDir+slotState）；新增 `savesFor(screen,s,mc)` 自愈兜底（条目缺失=重算+回写），act() 两调用点（槽点击 dir/Yes! 删 dir）改用。
- 台架：GuiHijackFeedTest +9 屏轮换回归腿（点击 submit 在账+零 DISABLED）。

**L-62b 物品栏/掉落物未存（活体 0227~0316 六件同报）**：
- **取证**（实 jar javap，0316/0320/0321/0325 四件与 0313 逐字同形）：EntityHuman `a.c.e.a.b`=InventoryPlayer（`Lnet/minecraft/a/c/e/b;`）；InventoryPlayer `a`=main ItemStack[]/`b`=armor[]/`c`=int cur；EntityItem `a.c.c.b` `a`=ItemStack/`N`=delay；ItemStack `a.b.k` 字段 public、`(III)` ctor private。四件 JSON 补钉+provenance L-62b 注：0316 加 inv 四件（invF=b/invMainF=a/invArmorF=b/invCurF=c，ei 两件 §L-58 前批已在账）；0320/0321/0325 加 eiItemF=a/eiDelayF/N+inv 四件。
- **四腿实现**：①**export**（ReimplSave.saveExport）：实体腿 EntityItem→kind=Item 记录（appendItemEntity，item{id,count,dmg}）；玩家块 playerInv 捕获腿（appendItemStack：main 0..len-1+armor 100..103=0415 Slot 约定）+playerInvCur；面不可达=省键（旧 export 形制兼容，零行为变化）。②**assemble**（SaveAssemble）：applyPlayerCapture 加 playerInv→Inventory 0415 键形（Slot Byte/id Short/Count Byte/Damage Short）+playerInvCur→SelectedItem(Integer)；entityCompound 加 item→Item 子件{id Short,Count Byte,Damage Short}。③**readback**（WorldOps.eraReadbackEntities）：Item 分支+spawnReadbackItem（ItemStack (II) public/(III) getDeclaredConstructor+setAccessible；era 双轨 register/原生 spawnEntity）。④**import**（ReimplSave.saveImport）：ppInv/ppCur 读账+invLeg 回灌块（整表替换=先 Arrays.fill null，detail 键 "inv"）+makeItemStack 辅助。
- 台架：StorageTest testSaveAssembleEntities +9 检（Player 14 键/Inventory 键形/Item 实体件/响亮拒腿），128 检绿。

**L-62c 放置占用判定过严（0227~0316 固有，用户判决"不太符合原版"）**：
- **判决**：原版占用门语义=0223 checkIfAABBIsClear 形带 **preventEntitySpawning 门——player 不挡放置**；0313+ 原生该调用整体被删=**玩家可在自身位置放方块**（§58 判决链）。旧腿"任何实体占位即拒（含 player）"=严于原版。
- **修复**=占用门玩家豁免：ReimplCore.gridClear 签名改 `(world,box,exclude)`+新增包内辅助 `occupancyFree(List,exclude)`；ReimplPlacement.occupancyClear 取 `WorldOps.worldPlayer` 作 exclude（0316+ 原生 getEntities 腿与 0227/0313 双轨腿皆玩家不计占位，其余实体照拒）；worldPlayer 不可达=保守全拒（旧形制）。
- **§62 同日翻案补记（用户判决"修错了，应该按 0320 修"）**：玩家豁免版**作废**——§58 判词已实锤六件原生恒**零实体占用检查**（0320 后无原生修复=四版 onItemUse 逐字同 0313 形，孤儿 AABB 残骸算而不消费），时代保真=**占用门整体撤销**，玩家/怪/掉落物占位一律照放（canPlace 面校验保留=原生在位腿）。实施：ReimplPlacement 删 occupancyClear+worldGetEntities 腿（孤儿盒计算保留=原生体残骸形制）；ReimplCore 删 gridClear/occupancyFree/emQueryM 死腿；VersionTable emQueryM/worldGetEntitiesM 两槽留档不消费（JSON 钉值不动，A2Table 断言零改）。台架 **62/62 全绿**。活测观察项改：②任何实体占位处右键放方块=成功（含怪/掉落物）。
- **§62 同日补记二（用户再判"还是改错——玩家所在位置应该不能放，这次看 0415"）**：零检查版**亦作废**——用户判决基准=**0415 形制**（非六件原生删腿形）。取证双对榫：①姊妹仓 0415 可读树 ItemBlock L50=`box==null || world.checkIfAABBIsClear1(box)` 才写块；World L811-821=逐 `getEntitiesWithinAABBExcludingEntity(null,box)` 测 `preventEntitySpawning` 真即拒；置真者=**EntityLiving L50（含 player/全 mob）+EntityTNT L15**，物品/箭默认 false=不挡。②实 jar 复核（inf-20100415.jar sha1 a91c9d8e 对榫）：World=a.a.g `public final boolean b(a.d.b)Z` 体=`a(Entity,AABB)List`→`getfield a.c.b.c:Z`→ifne 拒——逐字吻合；六件 Entity 布尔字段群 8 枚 vs 0415 九枚（`c`=preventEntitySpawning）**字段全删实锤**=六件不可读字段，改类形等价判别。**实施（终形）**：ReimplPlacement 占用门接回=0415 语义——占位表内 `instanceof EntityLiving ∪ instanceof EntityTNT` 即拒，物品/箭放行，box=null（非碰撞块）放行（0415 同形）；Living 类=WorldOps.livingClass 探针（health 声明类，零新表槽）、TNT=mobClasses "tnt" 槽；查询分派 0316+ 原生 getEntities(null,box)（worldGetEntitiesM 腿接回）/0227+0313 EntityMap gridEntities（emQueryM 腿接回）；Living 探针不可达=保守全拒。三版判决链收口：§52"任何实体即拒"误伤物品箭、L-62c 初版玩家豁免反向、二版零检查违用户基准=**皆废**，本补记=定稿。台架 **62/62 全绿**。活测观察项②终形：**站玩家/怪位置=拒放；掉落物/箭上=照放**。
- **§62 同日补记三（用户注"钉 0415 非首修版但语义一致，猜首修=0327"→0327 证伪；首修版=0413 登记链判决；0408 孤儿件作废）**：0327 **证伪**——①姊妹仓 0327 可读树 checkIfAABBIsClear/preventEntitySpawning 全树零命中（ItemBlock L48 直 `canPlace&&setBlock` 无门）；②实 jar 对榫：0327/0330 Entity public boolean 群=**4 枚**（无 preventEntitySpawning）且 0330 ItemBlock `a(b.k,a.a.f,IIII)Z` 体**零** World.boolean(AABB) 调用。**姊妹仓 `indexes\version-index.md` 实核（用户指路）**：Infdev 登记链=0330-1611（已存档）→**0413-1951（已丢失无 jar，无从取证）**→0413-1953（已存档有树，门在位）→0414→0415——**无 inf-20100408 条目**，**首修版判决=inf-20100413**（登记链内首个门在位件；真实修复窗=(0330-1611, 0413-1953]，窗内唯一登记件 0413-1951 丢失=不可再收窄，勿造定案）。前账"首修=0408"**作废**：本地 `.betacraft\versions\inf-20100408.jar`=**非登记孤儿件**（字母群全同 0413/0415 族，疑误标/私改产物——其 javap 三门槛证据随之降级为旁注勿引用）。0415 语义一致确认=本腿钉值无需改动（零代码批）。形制差一笔：0413 树 L50 无 `box==null ||` 前闸（非碰撞块盒=null 疑直进查询），0415 树 L50 有=本腿采 0415 形（用户钉版）正确。§58"0320 后无原生修复"判词维持（该问=0320 当时段，修复实际后移登记链 0413）。

**L-62d 拒删无提示（静默失败，游戏侧）**：
- 旧腿三处 GUI_DELETE_REJECT+GUI_DELETE_ERROR 仅 log。新腿=doDelete 改返回 String（null=成功；否则拒因短串 "current world"/"check failed"/"error <t>"），act() Yes! Runnable 被拒时回写屏题 **"Delete refused: <原因>"**（屏留开态可见；屏已弃/字段不可写=try/catch 静默，绝不打崩 drain 腿）。成功=下帧 reprobe 自然刷槽（既有腿）。
- 台架：GuiHijackFeedTest +guiLoadedDir 拒删屏题回显断言，66 检绿。

**台架总账**：**62/62 全绿**（GuiHijackFeedTest 66、StorageTest 128、HookSnapshot 基线字节恒等）；jar 18:56 重编净版核验（GuiHijack 类条目在账）。
**活测挂账（用户自测窗收口）**：①0227/0313/0316 各 drop+give→save→load 验物品栏/掉落物回位（六件皆已接腿）；②放置占用终形（0415 门，见补记二）=玩家/怪位置**拒放**、掉落物/箭上**照放**、空位照放；③删当前加载界=屏题见 "Delete refused: current world"；④GUI 反复进出 9+ 次不再 DISABLED（NPE 腿）。

## §63 L-63 放置门补链 0327（0227~0327 全链收口，0330 挂账）

**用户令（2026-12-05）**："placement 门就得自行补 0227~0330 全链"——六件（0227/0313/0316/0320/0321/0325）§52/§58/§62 已收口，本批=**0327**；0330 运行时零支持（VersionResolver/VersionRegistry/JSON 三处 grep 全空=未 onboarding），属独立接入批，挂账问用户。

**0327 病形=六件同病（非 0415 修复带）**：姊妹仓 0327 可读树 ItemBlock L47=`getCollisionBoundingBoxFromPool` 孤儿表达式算而不消费、无占用门（§62 补记三已实锤"0327 证伪无门"）——补腿=ITEM_PLACE REPLACE 接 ReimplPlacement 0415 形终门，与六件同配方。

**取证（正身 jar inf-20100327.jar sha1 47b1b324，javap -p/-c 逐件钉，邻版严禁互抄）**：
- **ItemBlock=net.minecraft.a.b.d**（public final class extends a.b.i）：onItemUse=`public final boolean a(a.b.k,a.a.f,IIII)Z` 0x0011 单命中；blockID=`private int au`；体=面偏移六支→`k.a:I` 栈量门→`f.a(III)I` 读→`x.c[]` 表→水岩火常量 `x.p/q/r/s`+`x.ag`(ah=BlockFire) 比对→孤儿 `x.a(III)AABB`→`x.a(W,III)Z` canPlace→`f.c(IIII)Z` 写→`x.g(W,IIII)V` onPlaced→`x.ay` stepSound `n.b()String`/`n.a:F`/`n.b:F`→`f.a(DDD,String,F,F)V`→`k.a` 自减——逐字同 0313 形零原生修复（0325 同带先例）。
- **Block=net.minecraft.a.a.b.x**（表内既有）：blocksList=`public static final x[] c`；canPlace=`a(W,III)Z`；**collbox=`a(III)Lnet/minecraft/a/d.b;` 实例非静**（⚠️`b(III)`=getSelectedBoundingBoxFromPool public final 撞车位勿混——0325 表 onPlaced=e 形漂移先例在前，本件 onPlaced=**g**）；stepSound=`public n ay`。
- **StepSound=net.minecraft.a.a.b.n**：getStepSound=`final b()String`（a=getBreakSound 非静撞位）、vol=`a:F`、pitch=`b:F`——与六件同字母巧合同位。
- **占用查询腿=World 原生**：`f.a(Lnet/minecraft/a/c/b;,Lnet/minecraft/a/d/b;)Ljava/util/List;` public final——树 L1177 体=loadedEntityList 全扫 intersectsWith（同 0316+ 路，**非** 0227/0313 EntityMap 网格；0327 entityMapClassG 恒 null）。AABB=net.minecraft.a.d.b；Entity=net.minecraft.a.c.b（**entityClassG 本批新钉**——旧表 null 仅因 playerF 路从未消费该槽，WorldOps G_ENTITY_CLASS 门在 playerF==null，零行为变化）。
- Living 探针=mobClasses 链（pig/sheep→a.c.e 声明 W）既有腿零新槽；TNT=mobClasses "tnt"=a.c.c.a 既有。

**实施**：①VersionRegistry.build0327 补放置槽群 15 键（ibBlockIDF=au/placeGetBlockIdM=a/worldSetBlockMetaM=c/blockBlocksListF=c/blockCanPlaceM=a/blockCollisionBoxM=a/blockOnPlacedM=g/blockStepSoundF=ay/ssGetStepM=b/ssVolumeF=a/ssPitchF=b/placeTargetIds=8,9,10,11,51/worldGetEntitiesM=a/entityClassG）；②HookTargets.TARGETS_0327 补 ITEM_PLACE 六元组 `net/minecraft/a/b/d|a|(Lnet/minecraft/a/b/k;Lnet/minecraft/a/a/f;IIII)Z|17|1|REPLACE`；③ReimplPlacement 头注入列 0327。0327=硬编码表+硬编码钩组（JSON inf-20100327.json=旧 targets schema 档案件，FingerprintLoader 静默跳过不动，数据化归 todo 5 批）。

**台架**：A2TableInfdevProtoTest +10 检（0327 放置链十字母串/ibBlockIDF/entityClassG/worldGetEntitiesM/placeTargetIds/tnt/ITEM_PLACE 六元组织入/EntityMap null 路向断言）；HookSnapshot 基线重录（+3 行=0327 组 item-place 三处，余 123 行字节恒等）。**62/62 全绿**。

**活测观察项（用户自测窗）**：0327 右键放玩家/怪占位=**拒**；掉落物/箭上=**照放**；空位/水岩火面=照放（与六件终形同判词）。0330=未支持挂账，onboarding 与否待用户令。

## §64 L-64 0330 onboarding（放置门 0227~0330 全链收口）

**用户令（2026-12-05）**："tools\retromcp 其实有映射 tiny，树没补"——姊妹仓 src-minecraft **无 0330 树**（0327→0413 跳空），但本仓 `tools\retromcp\pages\versions\inf-20100330.zip` 内 **client.tiny**（tiny v2，1775 行，official↔named）可作映射锚；本批=0330 onboarding，放置门全链 0227~0330 就此收口。

**件身**：`%APPDATA%\.betacraft\versions\inf-20100330.jar` sha1=**a74c8ee1ecd57999e242952697bbde6cc0904f99**（303 类）=登记件 inf-20100330-1611 同二进制；1203 件(acac0c8b)=mod 还原件不可作事实依据（version-index L249 判词），1203 原版已丢失。

**取证法=tiny 正查×实 jar javap 双路对榫（禁单信映射，RC 批先例）**：
- **类别名（tiny）**：World=a.a.f、Block=a.a.b.x、ItemBlock=a.b/d、StepSound=a.a.b/n、Entity=a.c.b、EntityLiving=a.c.e、EntityPlayer=a.c.e/a、InventoryPlayer=a.c.e/b、ItemStack=a.b/k、Item=a.b/i、AABB=a.d.b、EntityItem=a.c.c/b、EntityTNT=a.c.c/a、EntityArrow=a.c.d/a、TE 基/炉/箱=a.a.b/a/{a,b,c}、GuiIngame=client/c/m、Minecraft=client/d、CPLOG=a.a.e/c、Chunk=a.a.e/d、WorldGenMinable=a.a.c/b/b——**全带与 0327 同字母**（§62 补记三 0330 侧证 World=a.a.f/ItemStack=a.b.k 兑现）。
- **ops 全槽（javap -p/-c 实锤，逐槽=0327 值零漂移）**：saveWorld=`private a(Z)V` 唯一+ctor(File,String) 尾 @356 `iconst_0→a(Z)V`=0327 把手①同配方；写读 c/a/d/b/e/f+u/d+b 时间+x 种子+g h i 出生+c 玩家+i 实体表+a 生成/a 爆炸/a 音效+h TE；**占用查询腿 `public final a(a.c.b,a.d.b)List` 体=loadedEntityList(l) 全扫**（tiny 未映射此法=jar 独证，双路互补）；Entity g/h i j/k l m n q t A/B/C K+b(DDDFF)V+a()String protected abstract；Living W；InvPlayer a/b/c+addStack a；ItemStack a/c/d；Item b[]。
- **ItemBlock 无门终验（§62 补记三判决坐实）**：onItemUse 体 @149 `x.a(III)AABB`→**@152 pop**=孤儿 AABB 算而不消费，零 World.boolean(AABB) 调用——**0330 同六件病**，补链配方=0327 同型（REPLACE 改道 ReimplPlacement 0415 形占用门）；写腿 c(IIII)Z @177、onPlaced g @199、stepSound ay+n.b/a/b、目标 x.p/q/r/s+ag 调用点全实锤。
- **钩面八字母全中**：RUN_TICK=client/d `private h()V`（0327 同字母）；HUD=client/c/m `public final a(F)V`（⚠️era 六件=c/l 漂移已钉——0330 GuiIngame=c/m，c/l=Gui）；GIANT_CTOR=a.c/a/a 类仅存 a(III)F+a()String **ctor 剥除**（NEW_CTOR 复活配方同 0327，父 a.c/a/e `(a.a.f)V` 健在）；LOAD_CHUNK=a.a.e/c `private d(II)`；GEN_HEIGHT=a.a.e/d `public final a()V`；六叶+tnt ctor 全健；TNT fuse=`a:I`。

**实施**：新增 `java/agent/registry/fingerprints/inf-20100330.json`（mca-runtime-v1，镜像 build0327 全形制=ops 70 键+mobs 10 键+hooks 8 钩含 ITEM_PLACE+provenance 取证注）——**零 Java 硬编码改动**（FingerprintLoader 自动注册，未知 id 收 JSON；VersionResolver SHA1 反查即中）。0330=JSON 路（非 0327 硬编码路），数据化债本批起即清。

**台架**：A2TableInfdevProtoTest +25 检（0330 BY_ID/BY_SHA1/activate+saveWorld 把手面+放置十字母串+worldGetEntitiesM 原生路+entityMapClassG null+8 钩六元组+ITEM_PLACE 织入+World 组 2 目标+era c/l 零泄漏）；B5LoaderTest/GuardTest 计数 28→29、JSON 74→75、ids 插位。**HookSnapshot 基线不动**（硬编码九组快照，JSON 组不入——本批实证：126 行字节恒等）。**62/62 全绿**。

**活测观察项（用户自测窗）**：0330 右键放玩家/怪占位=**拒**；掉落物/箭上=**照放**；空位/水岩火面=照放（与 0327/六件同判词）；giant spawn 复活腿（NEW_CTOR 织入后 10 倍巨僵尸可生成）。**放置门全链 0227~0330 收口，无欠账**。

**验收终账（用户判决 2026-12-05）**：**0330** 放置门右键活测=**通过**；跨重启重载闭环**免测**（§64 追加二 level.dat 原生存盘落盘已实证存档能力，重载腿=0327 同款既有机制不再复验）。0327 观察项（§63）与本批同配方同表形，活测随 0327 实例后续开窗时顺带，不重复挂账。

### §64 追加一：双注入事故清账（用户报"GUI 活测 JVM 忘记砍"）

0330 首轮活测 transform 日志每钩双行（HOOKED×2/REPLACED×2）——根因=**GUI 活测期把本仓启动模板（`log=<out>` 占位原样串）贴进了 Attic 实例配置**（`default instance.txt` launchArgs），与本批 `--jvm-arg` 真参叠加=同 jar 双 premain 双 transformer。处置：砍两具 JVM（双注入 0330 + 遗留 b1.7.3 GUI 实例）→ 实例配置还原 `launchArgs=-Xmx1G` → 删污染存档 World4 → 重起。**复审=八钩各恰 1 行、GIANT_CTOR CTOR-INJECTED 1 行、SAVE_WORLD 单发**（dup 案卷留 `out/l48k-0330-dup`）。教训挂账：**活测启动前必查实例 launchArgs 是否残留 agent**。

### §64 追加二：0330 一条龙活测（save 原生世代）

进界 14.4s（WORLD_CREATED a.a.f@7d1f70f8）→ getinfo OK（time/spawn/seed/difficulty 全字段路）→ place/getblock/dig 写读环（c/a 腿+自动存盘）→ spawn pig[h=10]+**giant[h=200]=NEW_CTOR 复活活体实锤**→ entitylist N=3 位置字母 g/h/i 活体对榫 → save="saveWorld(false) called" → **level.dat 解 GZIP 含 RandomSeed/Time/Player/SpawnX/Health=原生存盘落盘实锤**（实体在区块件，游戏进程持锁未读=留观）。

### §64 追加三：HUD Seed 三修（用户判决 2026-12-05）

活测暴露 `SEED_CACHE unavailable(NullPointerException)`——根因=**WorldOps.resolve 只在首命令跑**（CommandChannel L298），进界首 tick `randSeed` Field 缓存=空壳 → getLongV 即 NPE，且旧形制把失败串**永久缓存**（每世界一次门）。用户判决三条全落地：
1. **双路线**：已 resolve 走缓存；未 resolve（存档未落地态）按表字母 `declaredField(world, randSeedF)` 直抓不借 resolve 腿（0330 javap 实锤 x=randomSeed 为 World 唯一 seed 字段，provider 以 x 构造、其内仅无回推价值 Random——"别的字段"落点=同字段免缓存路线）；
2. **显示=seed 种子不是 seed field 种子**：seedInfo 返纯数值串，"field " 标签废除（HUD "seed " 前缀自加）；
3. **拿不到不撤行**：失败=null → HUD 恒渲染 `seed Fetching...` 占位、逐 tick 重试直到成功（成功才缓存+记 SEED_CACHE 行）。

**活体验收**：重起 0330 零命令态 `[47864ms] SEED_CACHE -8648423850140251702`（免 resolve 路线活）；getinfo seed 同值对账一致。noiseSeedLeg 代同步受益（unavailable→null→Fetching 重试，era 六件 HUD 不再钉死失败串）。台架 62/62 绿（seedInfo 无既有钉检）。

### §64 追加四：0327~0330 独有原生病=死亡玩家尸体不摘账（用户判决 2026-12-05）

HUD 修复复验局 entitylist 活证：`N=5=LocalPlayer@…[h=-24] LocalPlayer@…[h=0] LocalPlayer@…[h=-14] LocalPlayer@…[h=-1] LocalPlayer@…[h=18]`——四枚 h≤0 尸体+一枚活玩家，命名全 "LocalPlayer"（getEntityType 真值，非误标）。**判决=0327~0330 带独有原生问题**（玩家死亡 respawn 新建 EntityPlayer，旧实例滞留 loadedEntityList 不摘，agent 零责任；era 六件与 0413+ 无此病=本带独有）。挂账观察项：尸体是否随区块卸载/重进界消失、对 entitylist/spawn 计数面的污染口径（后续批若做 0327~0330 实体面 op 需带 h>0 过滤意识）。


## §65 L-65 JSON 数据化首刀（0327 硬编码退役，策略 a 迁移即换轨）

**用户令（2026-12-05）**："原来如此有些硬编码没转移出来是吧，那就做"——JSON 数据化批开工，首刀=**0327**（与 0330 同形制、断言群现成）。

**策略 a（迁移即换轨）**：数据化版从硬编码九组快照除名（HookSnapshot 基线 126→102 行、九组→八组），台架断言改 JSON 六元组路；硬编码基线逐批缩小。

**转写=反射 dump 不手抄**（spec18/specA12 先例）：tmp Dump0327 反射 build0327() 全字段=**ops 70 键+mobs 10 键**；TARGETS_0327 八钩序列化六/七元组（hookId 反查常量名+mode 反查名）。**删码前等值校验 Verify0327=0 diff**（VersionTable 全字段+mobs+八钩六元组逐比对；新件 4000 字符<parseFile 65536 闸）。0327 表无 itemStackClassG/ei*/hud* 槽=时代保真（药水/掉落追踪面未入 0327 表），dump 为准非 0330 镜像手抄。

**旧锚件处置**：inf-20100327.json 原 targets/capabilities/confidence 三件套锚档**覆盖**为 mca-runtime-v1 运行时件——git 历史即归档（d9d2237 时点件）；README B1 对账指针同步改注。

**默认组判决（硬编码回退链退役）**：
- **默认表**：VersionRegistry.active=BY_ID.get("inf-20100327")（static 块尾赋值，限定名豁免前向引用规则）；JSON 缺失=VERSION-DEFAULT-MISS 响亮+active null（GuardTest 资源闸兜底；WorldOps 类初始化 NPE=响亮崩溃优于静默错值）。
- **默认钩组**：HookTargets BY_CLASS 初值=**空组**；activate 未知=HOOK-ACTIVATE-MISS+空组。旧"未知回退 0327 组"退役依据=resolver 恒以已知 id 或 DEFAULT_ID 调 activate（JSON 组承接），真未知 jar 过不了五项指纹全中门=实质等价（B5LoaderTest 该腿断言 2→0 随改）。
- 新增 **groupFor(versionId)** 解析面（GROUPS 优先→JSON hookSpecs；activate 与 TransformDump 离线工具共用）。

**删码清单**：VersionRegistry build0327() 136 行+T_0327 字段+tables 注册；HookTargets TARGETS_0327 45 行+GROUPS 登记+两处回退点；TransformDump/GuiHijackInjectTest 引用同步；VersionTable/WorldOps 注释指针更新。

**台架**：B5LoaderTest/GuardTest 计数 29→30+ids 插位（件数 75 不变、runtime-marked 29→30）；A2TableInfdevProtoTest 0327 断言群换 JSON 路（+BY_SHA1 same-object+hookSpecs 八钩六元组=260 检）；A2TableInfdevEntity/Early 措辞；HookSnapshot 八组基线重录 102 行。**RegistryEqualsTest（registry 66+worldops 57）/VersionResolverA2/InjectSmoke 三件/A2Table173/181 零改动经 JSON 路全绿=默认表+钩组承接的等值自证**。**62/62 全绿**。

**顺手清账**：run.ps1 双 BOM（编辑工具给已有 BOM 文件再加 BOM=首行注释被解析成命令）——剥除；教训：**带 BOM 的 PS 文件被编辑工具触碰后须验头三字节**。

**后续批（同法逐版）**：0618→0629→1121→120/1202→173/17 带→181/18 带→19pre 系→1501/1401→16 带→alpha 系——每版一或数版一批。

## §66 L-65 二刀：0618 硬编码退役（同法换轨，2026-12-05）

**转写=反射 dump 不手抄**（0327 先例同配方）：tmp Dump0618 反射 build0618() 全字段=**ops 34 键、mobs 空（件无 mobs 段）**；TARGETS_0618 四钩序列化六元组（hookId 反查常量名+mode 反查名；LOAD_WORLD 键白名单 0327 批已认）。**删码前等值校验 Verify0618=0 diff**（VersionTable 全字段+mobs+四钩 spec 串+fromTable(json) vs TARGETS_0618 逐 Target 八字段三比对；新件 2433 字符<parseFile 闸）。校验首跑 4 DIFF=验证件自身三元双否 bug（superOwner 等值式写反），修后 0 diff=转写面自证。

**旧锚件处置**：inf-20100618.json 原 targets/capabilities/confidence 三件套锚档**覆盖**为 mca-runtime-v1 运行时件（git 历史即归档，§28 L-35 三面终账判决随 provenance 指针留档）；README B1 对账指针加 0618 注。

**删码清单**：VersionRegistry build0618() 88 行（含 javadoc）+T_0618 字段+tables 注册；HookTargets TARGETS_0618 39 行（含 javadoc）+GROUPS 登记；VersionRegistry/HookTargets/WorldOps 头注措辞换轨（"TARGETS_0618 以下"→"TARGETS_0629 以下"）。0618 钩组消费路=groupFor→fromTable(JSON hookSpecs)，与 0327 同机制零新码。

**台架**：B5LoaderTest/GuardTest 计数 30→31+ids 插位（件数 75 不变、runtime-marked 30→31）；**A2TableTest 整测换轨**=原"build0618 vs 旧锚三件套"对榫改"运行时 JSON ops/hooks vs 期望值 literal vs 登记表"三路合榫（328 检，旧三面终账固化为测试内期望值+null 槽/absent 键双闸）；A2TableInfdevFamilyTest 措辞（hardcoded→JSON present）；HookSnapshot 七组基线重录 102→90 行。**FakeOps0618/InjectSmoke0618/VersionResolverA2/RegistryEqualsTest 零改动经 JSON 路全绿=表+钩组承接等值自证**。**62/62 全绿**。

**后续批（同法逐版）**：0629→1121→120/1202→173/17 带→181/18 带→19pre 系→1501/1401→16 带→alpha 系。

## §67 L-65 三刀：0629 硬编码退役（同法换轨，2026-12-05）

**转写=反射 dump 不手抄**（0327/0618 先例同配方）：tmp Dump0629 反射 build0629() 全字段=**ops 42 键+mobs 10 键**；TARGETS_0629 四钩序列化六元组（SAVE_WORLD=ez 包装 0x0011 ENTRY、LOAD_WORLD/RUN_TICK=at 0x0002 ENTRY、HUD_RENDER=gf 0x0011 EXIT）。**删码前等值校验 Verify0629 首跑=0 diff**（VersionTable 全字段+mobs+hookSpecs 串+fromTable(json) vs TARGETS_0629 逐 Target 八字段三比对；superOwner 等值走显式 null 对 null=0618 刀教训规避）。新件 3947 字节<parseFile 闸（provenance 单串 ~2000<4096，含双翻案+L-35 正名+el0629-2 活体判决全链）。

**旧锚件处置**：inf-20100629.json 原 targets/confidence/capabilities 三件套锚档**覆盖**为 mca-runtime-v1 运行时件（git 历史即归档；capabilities 26 OK/9 unconfirmed ⇔ 槽 null 性终账固化为换轨测期望值）；README B1 对账指针加 0629 注。

**删码清单**：VersionRegistry build0629() 102 行（含 javadoc）+T_0629 字段+tables 注册；HookTargets TARGETS_0629 25 行（含 javadoc）+GROUPS 登记；VersionRegistry/HookTargets 头注措辞换轨（"TARGETS_0629 以下"→"TARGETS_1121 以下"）。0629 钩组消费路=groupFor→fromTable(JSON hookSpecs)，与 0327/0618 同机制零新码。

**台架**：B5LoaderTest/GuardTest 计数 31→32+ids 插位（件数 75 不变、runtime-marked 31→32）；**A2Table0629Test 整测换轨**=原"build0629 vs 旧锚三件套"对榫改"运行时 JSON ops/mobs/hooks vs 期望值 literal vs 登记表"三路合榫+groupFor JSON 路消费腿（192 检；首跑 RED=测试自身拿 JSON 键比 hookId 写反，hookIdOf 修正后绿）；A2TableInfdevFamilyTest 措辞（hardcoded→JSON present）+0629 spot 值两钉；HookSnapshot 六组基线重录 90→78 行。**FakeOps0629/InjectSmoke0629/VersionResolverA2 零改动经 JSON 路全绿=表+钩组承接等值自证**。**62/62 全绿**。

**后续批（同法逐版）**：120/1202→173/17 带→181/18 带→19pre 系→1501/1401→16 带→alpha 系。

## §68 L-65 四刀：a1.1.2_01 硬编码退役（Alpha 带首刀，2026-12-05）

**转写**：build1121()+TARGETS_1121 反射 dump 不手抄→**a1.1.2_01.json** 覆盖为 mca-runtime-v1（ops **47**+mobs **9**+hooks **5** 六元组，provenance 2152 字符，件长 4186B 过 MiniJson.parseFile 双闸）。**删码前 Verify1121 三比对 DIFFS=0**：slots 47 逐字段（JSON 表 vs 硬编码表）+mobs 9+hookSpecs 五串+fromTable(json) vs TARGETS_1121 逐 Target 八字段（label 不比、superOwner 显式 null 对 null）。

**本刀特有判决（钩组共用面）**：TARGETS_1121 原经 GROUPS 同时服务 a1.1.2_01 与 **a1.1.2**（L-18 全同形判决，a1.1.2=硬编码表 T_112 本体留待 alpha 刀）。删组后 a1.1.2 钩路由 **build112() hookSpecs.put 五钩同值六元组承接**（nu 形回 1121：SAVE_WORLD cn|a|(Lnu;)V|1|1|ENTRY+WORLD_CTOR+LOAD_WORLD+RUN_TICK+HUD_RENDER EXIT），GROUPS 两条 put（a1.1.2_01/a1.1.2）随刀删；a1.1.0 两件仍走 TARGETS_110 组不受影响。钩五件档位二判决（runTick i()V public、LOAD_WORLD a(cn,String) javap 复核 public、HUD lu.a(FZII)V EXIT 换形、SAVE_WORLD=el1121-1 翻案包装 a(Lnu;)V）全部随 ops/hooks 入件。

**旧锚件处置**：a1.1.2_01.json 原 targets/confidence/capabilities 三件套锚档**覆盖**（git 历史即归档；capabilities 29 OK/6 unconfirmed ⇔ null 槽 13 件终账固化为换轨测期望值）；README B1 对账指针加 a1.1.2_01 注。

**删码清单**：VersionRegistry build1121() 103 行（含 javadoc）+T_1121 字段+tables 注册；HookTargets TARGETS_1121 30 行（含 javadoc）+GROUPS 登记×2；VersionRegistry/HookTargets 头注措辞换轨（"TARGETS_1121 以下"→"TARGETS_120 以下"）+退役清单加 a1.1.2_01=§68；TARGETS_110/build110/build112 javadoc 引用面同步。

**台架**：B5LoaderTest/GuardTest 计数 32→33+ids 插 a1.1.2_01（TreeSet 序=a1.0.6_03 后；件数 75 不变、runtime-marked 32→33）；**A2Table1121Test 整测换轨**=原"build1121 vs 旧锚三件套"对榫改"运行时 JSON ops/mobs/hooks vs 期望值 literal vs 登记表"三路合榫+groupFor JSON 路消费腿（**208 检**）；A2Table11FamilyTest 措辞（a1.1.2→TARGETS_1121 复用→表 hookSpecs 承接，264 检全绿=a1.1.2 承接腿自证）；HookSnapshot 六组→**五组**基线重录 78→64 行；run.ps1 头注+批注同步。**FakeOps1121/InjectSmoke1121 零改动经 JSON 路全绿=表+钩组承接等值自证**。**62/62 全绿**。

**后续批（同法逐版）**：120/1202→173/17 带→181/18 带→19pre 系→1501/1401→16 带→alpha 系。

## §69 EarlyInfdev 恢复+外挂存档功能收口（2026-12-05，用户活测窗宣告）

**用户宣告**：earlyinfdev 恢复+外挂存档基本功能全部收口；本窗实测 **TE（容器方块实体）往返=可读写回、无问题**——§52/§53 容器端到端挂账（place→箱/炉内容→saveexport tiles→读回）就此闭合。

**收账面**：§61 两条活测挂账（0227 getblock/clone 端到端+六件 playsound+三件 clear）随本窗宣告划销；§62 用户自测回报（0227 全项+0313/0316 物品栏/掉落物）+§63/§64 修复腿+本窗 TE 往返=六版持久化往返矩阵（§57 L817）全列活体实证闭环。代码零改动、台架 62/62 基线不动。

**遗留（非本域）**：~~0330 转正挂账（§64）~~（§90 复核=0330.json status 已=live，挂账陈旧销）、L-61 档三维持不补判决（§61 L1033）、~~L-65 JSON 数据化批续刀（§68 后续批序）~~（§65 收官刀已完）。

## §70 种子专题收口：era 拓扑定谳+正向单 seed 提案判决（2026-12-05，姊妹仓可读树三时点对榫）

**概念边界锁定**：`seeds[k]`=流级等价恢复凭据（NoiseSeed 2²² 枚举还原的是"该流位点的 fresh 等价种子"，正确性与原始拓扑无关——设计解耦经本轮翻案自证）；`randSeed`=世界级随机链源头。逆向恢复 vs 正向派生，两类语义不得互称。

**拓扑定谳（可读树实码，非案卷简写推断）**：
- **era 0227~0325=7 个独立 `new Random()` 根**：CPG.noiseGen1..6=`new NoiseGeneratorOctaves(int)`→内部 `this(new Random(),n)` 各自摇（0313 ChunkProviderGenerate L11-16+NoiseGeneratorOctaves L9-19）；CPG.rand=第 7 根（每 chunk `nextInt(512)`×2=基岩/顶板层 L60-61，**访问序依赖、不入 Perlin replay 账**）；World.rand 在生成链外（crops/farmland/drops 运行时腿）。同根内 Perlin 顺序消费共享流。
- **0327=单根共享**：CPG `(World,long)` 构造 `rand=new Random(j2)`，8 台 Octaves 全挂同引用（terrain/ChunkProviderGenerate L21-31，含孤儿构造亦消费）；构造顺序=流位=生成身份一部分。
- **0223 Indev=单根时间种子**：LevelGenerator.rand 一个根、39 处消费全挂、`world.random` 零引用——**共享根接线 100% 现成，只差种子源**。
- **0.30 Classic=单根时间种子（用户源码核查+树实锤 2026-12-05）**：LevelGen.rand 单根，PerlinNoise/ImprovedNoise/Distort 全链共享且**接缝为公共构造签名**（`new PerlinNoise(this.random,8)` L37-39/67-68）；无 seed 参数、全树零种子持久化、eager 整图。
- **演化线非单调**：Classic/Indev 单根（时间种子）→infdev era N 根（重写无限地形时倒退，`(Random,int)` 构造器留成私有死接缝）→0327 重接+种子身份。**era 是全谱系唯一回退段**——§70 判决双旁证：era 正向 seed 工程=补造原版自己拆掉的线。

**修正一笔**：WorldOps 种子腿注"其余流=同链派生态"系拓扑误述（显示语义非事实），本轮改账；§68 前窗对话中"单根派生"修正**撤回**，GPT 原始"多个 new Random()"表述才是 era 真相。

**用户判决（本轮）**：era 0227~0325 **不再做任何正向 seed 工程**——单种子化需 agent 自造 7 根派生接线=行为修改（违"恢复功能须长回 MC 自身"），且 0223 参照证明应然形态本属另一代码决策；现有 NoiseSeed 状态还原已覆盖兼容性目标。era 复现声明范围**定格**=已 replay 的噪声流（地形高度场），基岩层/装饰腿不外推。0327 参照问题 1/5（创建侧种子来源、独立入口全枚举）随专题收口**不取证**。

**§70 追记二（2026-12-05，姊妹仓正式立案=用户新证"Classic、Indev 全系世界种子可抓"）**：案卷=`minecraft-verification-analysis/minecraft-preclassic-to-infdev-world-seed-analysis.md`（Pre-Classic～Infdev 四系全史，树+jar 双层，署名委托方=MCWorldAgent），对本轮系列结论改判**大体成立、三处修正**：
1. **例外窗口更彻底**：0227~0325 不仅"拿不到种子"而是**根本不存在世界种子**（六树 grep `randomSeed`/`"Seed"`=0 命中），且**世界不落盘**（0325 "Save level"=空壳进度条+FileOutputStream 开即关，区块=内存环形数组）——"无限地形+无种子+不落盘"三者同时成立=全 Java 版史唯一窗口；抓到的 6~7 枚种子只构成"当次会话可复现"，不构成"这个世界可复现"（§70 判决的工程含义不变、反而更强）。
2. **噪声根数修正（对本文"7 独立根"表述的口径细化）**：`NoiseGeneratorOctaves` 字段数分两档——0227/0313/0316=**6**、0320/0321/0325=**7**（第 7 枚洞穴噪声随 0320 洞穴引入）；0227 另有 3 枚即造即弃死噪声（javap `Noise(I)V`×9=6 活+3 死，勿按 9 数）。本文 §70 正文"7 根"=0313 时点 6 噪声+CPG.rand 合计口径，两账不冲突。另确认**第 8 枚不可复现源**=插花 `Math.random()<0.02`（六树全在）+0320/0321 populate 无坐标种子（树位依赖区块访问顺序）。
3. **"特意降级"改判成立（限定"单实例可逆种子"语义）**：Classic 0.30 `LevelGen.random` 与 Indev 0213/0223 `LevelGenerator.rand` 均单流（Indev 噪声类只有 `(Random,int)` 构造）；0227 **亲手新增** `NoiseGeneratorOctaves(int)→this(new Random(),i1)` 便利构造并逐字段使用=散流化是码面决策非疏漏；0327 收编回单流+`"RandomSeed"` 落盘（便利构造整体退役，javap 钉死）。三段史=单流→散流（谷底）→单流+持久化；注脚：Pre-Classic rd-132211/132328 零随机、rd-160052/161348 每图 4 条局部散流——单流从来只是中间态。

**用户新证落账**："Classic、Indev 全系基本都有世界种子可抓"**成立**，语义=javaagent 插桩单枚 `LevelGen.random`/`LevelGenerator.rand` 实例反射读私有 seed（Java 8 无模块墙）即可逆整张地形；总裁定=插桩可行性不随版本断裂（无参 `new Random()` 构造点照样可读），断裂的只是 0227~0325 窗口的**原生路径**（无字段/无 UI/不落盘）与事后补抓时机。era capture 协议（挂噪声构造器读 seed，或直抓 Perlin 状态表 permutations[512]+xyz 偏移=连算法版本差异免疫）用户已实测成功=与 NoiseSeed 流级等价还原设计对榫。**§70 拓扑定谳与工程判决（era 不做正向单 seed 接线）不变**；案卷边界未决四项（0330-1611 无树推定、0227-1414 丢失、0313/0316 populate 细节、Indev 0104~0129 系未逐版扫）留姊妹仓，本仓不扩案。

## §71 L-65 五刀：a1.2.0+b1.2_02 硬编码退役（双版一批，2026-12-05）

**共面判决读实**：a1.2.0_02/a1.2.1_01/a1.2.2 系留案负判决版（A2Table12FamilyTest open 清单）=**未注册**，GROUPS/tables 面 T_120/T_1202 各只服务 a1.2.0/b1.2_02 两 id——无 §68 a1.1.2 式共组承接问题，两表两钩组全量退役、双版一批。

**转写**：build120()+TARGETS_120 / build1202()+TARGETS_1202 反射 dump 不手抄→**a1.2.0.json**（ops **50**+mobs **9**+hooks **5** 六元组，件长 4060B）/**b1.2_02.json**（ops **49**+mobs **9**+hooks **5**，件长 4127B）覆盖旧 mca-anchor 三件套（git 史即归档；capabilities 30 OK/6 unconfirmed、29 OK/7 unconfirmed 终账固化为换轨测期望值）。**删码前 Verify120 三比对 DIFFS=0**（221 字段逐视+mobs+hookSpecs 串+fromTable(json) vs TARGETS 逐 Target 八字段，label 不比、superOwner 显式 null 对 null）。

**本刀特有判决（BY_SHA1 别名腿承接）**：两版各有双件同表判决——a1.2.0 duplicate 陷阱（原始 2057 候选件 43ffc4de×manifest 件 8632ea71，签名级零 diff+el1257-* 活体无偏移）、b1.2_02 两态同名版（纯独立件 551be326×LW 重打包件 093f371e，15/15 classlist+方法级对榫+el1202-* 冒烟）。装载器 schema 无别名面（单 jarSha1），判决=**别名两行随刀迁 VersionRegistry 静态块 JSON 装载循环后补挂**（BY_ID null 守卫，JSON 缺件=主表同缺、GuardTest 资源闸兜底），主 sha 登记由装载循环承接。README B1 对账指针加五刀注。

**删码清单**：VersionRegistry build120() 106 行+build1202() 106 行（含 javadoc，marker 锚点字节级块删 11158 字符）+T_120/T_1202 字段+tables 注册；HookTargets TARGETS_120 30 行+TARGETS_1202 28 行（含 javadoc，块删 3697 字符）+GROUPS 登记×2；VersionRegistry/HookTargets 头注措辞换轨（"TARGETS_120 以下"→"TARGETS_173 以下"）+退役清单加 a1.2.0/b1.2_02=§71。

**台架**：B5LoaderTest/GuardTest 计数 33→**35**+ids 插 a1.2.0/b1.2_02（TreeSet 序=a1.1.2_01 后；件数 75 不变、runtime-marked 33→35）；**A2Table120Test/A2Table1202Test 整测换轨**=原"build120/1202 vs 旧锚三件套"对榫改"运行时 JSON ops/mobs/hooks vs 期望值 literal vs 登记表"三路合榫+**别名腿 same-object 断言**+groupFor JSON 路消费腿（**215/216 检**）；A2Table12FamilyTest 措辞（build120 原值→JSON 表值，264 检全绿）；HookSnapshot 五组→**三组**基线重录 64→**36** 行；run.ps1 头注字节级同步（单 BOM 验头在案）。**FakeOps120/1202、InjectSmoke120/1202 六件零改动经 JSON 路全绿=表+钩组+别名承接等值自证**。**62/62 全绿**。

**后续批（同法逐版）**：173/17 带→181/18 带→19pre 系→1501/1401→16 带→alpha 系。

## §72 L-65 六刀：b1.7 带四版硬编码退役（derive17 随刀收编，2026-12-05）

**本刀特有判决（派生面处置）**：T_17/T_17_01/T_172=derive17() 继承 build173() 仅覆写 id/sha 两键，且 TARGETS_173 经 GROUPS.put 四版共组。删 build173 必断 derive17（static 字段初始化先于 static 块 JSON 装载，借不到 JSON 表）。候选=①derive17 自包含化 ②build173 留作 17 带私有工厂（数据化不彻底）③**四版同批全转 JSON**（fingerprints 已有 b1.7*.json 旧 mca-fingerprint-v1 档案草稿=SlotVerify v2.1 转写源，覆盖即全退役）。**判决=③**：零断代案（75 槽全等+钩六元组全等）本就是"同表两键差异"的数据关系，四件自载全谱=最彻底形态，derive17/TARGETS_173/GROUPS×4 一并退役，不留 Java 残面。

**转写**：build173()+TARGETS_173 反射 dump 不手抄→**b1.7.3.json**（ops **70**+mobs **9**+hooks **4** 六元组，件长 4763B，基准件）/**b1.7.json 3682B**/**b1.7_01.json 3688B**/**b1.7.2.json 3686B**（三派生件=基准件全谱副本，仅 versionId/jarSha1 两键差异）覆盖旧档案件（git 史即归档；capabilities 33 OK/3 UNSUPPORTED 终账固化为换轨测期望值）。**删码前 Verify173 四件三比对 DIFFS=0**（70 槽逐视+8 null 槽缺席检查+mobs 9+hookSpecs 串+fromTable(json) vs TARGETS_173 逐 Target 八字段，label 不比、superOwner 显式 null 对 null）。

**删码清单**：VersionRegistry build173()（含 javadoc 152 行，marker 锚点块删 8131 字符）+derive17()（390 字符）+T_173/T_17/T_17_01/T_172 字段+tables 注册+L-13 注释块改退役注+头注/build181 内文措辞换轨；HookTargets TARGETS_173 数组+javadoc 块删+GROUPS 登记×4（b1.7.3+b1.7 带三版）+头注"TARGETS_173 以下"→"TARGETS_181 以下"+退役清单加四版=§72。README B1 对账指针加六刀注。

**台架**：B5LoaderTest/GuardTest 计数 35→**39**+ids 插 b1.7/b1.7.2/b1.7.3/b1.7_01（TreeSet 序=b1.2_02 后；件数 75 不变、runtime-marked 35→39）；**A2Table173Test 整测换轨**=原"build173 vs 旧锚 targets/capabilities"改"运行时 JSON ops/mobs/hooks vs 期望值 literal vs 登记表"三路合榫+groupFor JSON 路消费腿（**259 检**，假件实形访问位反射段=root173 合成件零改动保留）；**A2Table17FamilyTest 换轨**=三派生件 vs 基准件逐键全等+钩组 fromTable 八字段+forClass 命中形制 1/2/1+逐版织入冒烟（**575 检**）；B5LoaderTest b173 label 断言=硬编码优先翻 JSON 路（json:b1.7.3:SAVE_WORLD）；HookSnapshot 三组→**两组**基线重录 36→**24** 行；run.ps1 家族批注字节级换轨（单 BOM 验头在案）。**FakeOps173/InjectSmoke173 两测零改动经 JSON 路全绿=表+钩组承接等值自证**。**62/62 全绿**。

**后续批（同法逐版）**：181/18 带→19pre 系→1501/1401→16 带→alpha 系。

## §73 L-65 七刀：b1.8.1/b1.8/b1.8-pre2 三版硬编码退役（build181/derive18 随刀收编，2026-12-06）

**本刀特有判决（派生面处置）**：同六刀先例——T_18/T_18pre2=derive18() 继承 build181() 仅覆写 id/sha 两键，TARGETS_181 经 GROUPS.put 三版共组。**判决=三版同批全转 JSON**（fingerprints 已有 b1.8.1/b1.8/b1.8-pre2 旧 mca-fingerprint-v1 草稿/档案件=SlotVerify v2.1 转写源，覆盖即全退役），derive18/TARGETS_181/GROUPS×3 一并退役，不留 Java 残面。pre1 两件（TARGETS_18pre1 组）与 b1.9-pre 系不在本刀（后续刀）。

**转写**：build181()+TARGETS_181 反射 dump 不手抄→**b1.8.1.json**（ops **96**+mobs **8**+hooks **4** 六元组，件长 6173B，基准件）/**b1.8.json 4166B**/**b1.8-pre2.json 4152B**（两派生件=基准件全谱副本，仅 versionId/jarSha1 两键差异）覆盖旧档案件（git 史即归档；capabilities 40 OK/3 UNSUPPORTED 终账固化为换轨测期望值）。ops 96=181 表非 null 槽全谱（vs 173 带 70：D10 XP/D11 饥饿/D13 gamemode/h7 TE/h10 sleep 新面随带）。**删码前 Verify181 三件三比对 DIFFS=0**（96 槽逐视+8 null 槽缺席检查+mobs 8+hookSpecs 六元组+fromTable(json) vs TARGETS_181 逐 Target 八字段，label 不比、superOwner null 对 null）。

**删码清单**：VersionRegistry build181()（含 javadoc 共 227 行，marker 锚点块删 12770 字符）+derive18()（9 行）+T_181/T_18/T_18pre2 字段+tables 注册×3+L-14 注释块改退役注+头注换轨（JSON 清单加 b1.8.1.json 96 ops+§73）；HookTargets TARGETS_181 数组+javadoc 块删+GROUPS 登记×3（b1.8.1+b1.8 带两版）+头注"TARGETS_181 以下"→"TARGETS_19pre2 以下"+退役清单加三版=§73。WorldOps D10/D11/D13 取证指针与 VersionTable cap 注措辞换轨（指向 verscan/b1.8.1.md+锚库件）。README B1 对账指针加七刀注。

**台架**：B5LoaderTest/GuardTest 计数 39→**42**+ids 插 b1.8/b1.8-pre2/b1.8.1（TreeSet 序=b1.7_01 后；件数 75 不变、runtime-marked 39→42）；B5LoaderTest 新增 b181 JSON label 腿（json:b1.8.1:SAVE_WORLD）；**A2Table181Test 整测换轨**=原"build181 vs 旧锚 targets/capabilities"改"运行时 JSON ops/mobs/hooks vs 期望值 literal vs 登记表"三路合榫+groupFor JSON 路消费腿（**287 检**，假件实形访问位反射段=root181 合成件零改动保留）；**A2Table18FamilyTest 换轨**=两派生件 vs 基准件逐键全等+钩组 fromTable 八字段+forClass 命中形制 1/2/1+逐版织入冒烟（**494 检**）；A2Table18Pre1FamilyTest 原"TARGETS_18pre1≠TARGETS_181 数组同一性"判决改三断代锚不同形断言（ru/nx/abi vs rv/ny/abj+b1.8.1 JSON 组四目标在位）；HookSnapshot 两组→**一组**基线重录 24→**12** 行；run.ps1 家族批注字节级换轨（单 BOM 验头在案）。**FakeOps181/InjectSmoke181 两测零改动经 JSON 路全绿=表+钩组承接等值自证**。**62/62 全绿**。

**后续批（同法逐版）**：19pre 系→1501/1401→16 带→alpha 系。

## §74 L-65 八刀：b1.9-pre 系六件+1.0.0-rc 带四件硬编码退役（十件一批，2026-12-06）

**范围**：b1.9-pre1/pre2/pre3-1350/pre3-1402/pre5/pre6+1.0.0-rc1/rc2-1633/1649/1656 十件表（T_19pre2/T_19pre3/T_19pre1/T_19pre3_1350/T_19pre5/T_19pre6/T_100rc1/T_100rc2/T_100rc2_1649/T_100rc2_1656）+七钩组（TARGETS_19pre2/19pre3/19pre1/19pre5/19pre6/100rc1/100rc2，1350/1649/1656=GROUPS 复用腿）全退役→JSON。b1.8-pre1 两件（TARGETS_18pre1 组）不在本刀。

**转写**：tmp Dump19pre 反射 dump 不手抄→十件覆盖旧 mca-fingerprint-v1 草稿/档案件（git 史即归档）：**ops=111/112/100/112/98/98/98/98/98/98、mobs=8/8/8/8/9/9/9/9/9/9（pre5/pre6+RC 四件 dragon 第 9 键）、hooks=4 六元组×10**（19pre2=ti/Minecraft/Minecraft/adm、1402/1350=uc/…/aeo、pre1=td/…/add、pre5=uu/…/afl、pre6=uy/…/afq、rc1=pre6 全等、rc2 三件 HUD=afr）。**删码前 Verify19pre 十件三比对 DIFFS=0**（表全字段+mobs+hookSpecs 串+fromTable(json) vs 钩组逐 Target 八字段，label 不比、superOwner null 对 null）。derive19pre3_1350/derive100rc2_1649/1656 单源派生面随刀删（六/七刀先例）=十件各自全谱。

**本刀特有判决（HookSnapshot 整测退役）**：基线谱系=173/181/19pre2 三组（1501/1401/16/alpha 系硬编码组从未入快照谱），本刀后剩 **0 组**=快照回归对象消失——**整测退役**：删 tests\src\...\HookSnapshot.java+tests\baseline\hook-snapshot.txt，run.ps1 字节级删编译项+快照比对块+头注换轨；台架 **62→61**。回归价值由家族测 groupFor/fromTable 八字段+json label 腿承接（本刀全数落位）。

**删码清单**：VersionRegistry 十字段+build19pre2/19pre3/19pre1/19pre5/19pre6/build100rc1/build100rc2+derive 三法（L237-1384 十方法整块 marker 切除）+tables 注册×10+头注 JSON 清单加行+L71-78 退役注；HookTargets 七数组块切除（L240-397）+GROUPS 十腿→八刀退役注+头注换轨（"全部钩组=L-65 数据化 JSON 承接"）。WorldOps build19pre2 表注指针两处→锚库 b1.9-pre2.json。README B1 对账指针加八刀注。**雷（新记）：注释内禁出现 `*/` 序列（build19pre*/ 曾提前闭合 javadoc）**。

**台架**：B5LoaderTest/GuardTest 计数 42→**52**+ids 插位（TreeSet 序=1.0.0-rc* 四件最前'1'<'a'；b1.9-pre* 六件插 b1.8.1 后；件数 75 不变、runtime-marked 42→52）；B5LoaderTest 新增 label 双腿（json:b1.9-pre2:SAVE_WORLD+json:1.0.0-rc2-1633:HUD_RENDER 区分 rc1 afq）；**A2Table19pre2Test 整测换轨**（样板=A2Table181Test 现形）=schema 四锚+ops 111 全扫+断代钉值段保留+hooks 平铺串八字段+json label+mobs 顶层 8 键+旧 caps 46 OK/3 UNSUPPORTED 字面化+nullSlots 8 件双查，假件实形反射段=root19pre2 合成件零改动（首跑编译 RED=局部变量 g 与假件段 Field g 撞名，改 grp 后绿）；**A2Table19pre3Test ③段**改 groupFor("b1.9-pre3-1402")+按 hookId 找（fromTable 键升序，勿按旧位置索引）+json label 钉（84 检）；**A2Table19PreFamilyTest 换轨**=②段 ops 新 schema 非 null 键谱逐版 100/112/112/98/98+顶层 mobs+④段 SAVE/HUD 八字段 json 腿+1350 组 groupFor 腿（**1197 检**）；**A2TableRcFamilyTest 换轨**=ops 98×4+mobs 9×4+钩组 groupFor 腿（**926 检**；首跑 RED=同引用复用断言失效——fromTable 每次重建数组无同引用面，改 label 一致性对榫）；run.ps1 头注/批注字节级换轨（单 BOM 验头在案）。**FakeOps19pre2/InjectSmoke19pre2 零改动经 JSON 路全绿=表+钩组承接等值自证**。**61/61 全绿**。

**后续批（同法逐版）**：1501/1401→16 带→alpha 系→b1.8-pre1 两件（TARGETS_18pre1 组+GROUPS 腿随刀）。

## §75 L-65 九刀：b1.5_01+b1.4_01 两件硬编码退役（双版一批，2026-12-06）

**范围**：b1.5_01/b1.4_01 两件表（T_1501/T_1401+build1501()/build1401()）+两钩组（TARGETS_1501/TARGETS_1401+GROUPS 两腿）全退役→JSON。§74 后续批序首波（1501/1401 两件）。

**转写**：tmp Dump1501 反射 dump 不手抄→两件覆盖旧 mca-fingerprint-v1 档案件（git 史即归档）：**b1.5_01=ops 69+mobs 9+hooks 4 六元组（SAVE_WORLD=et.a(ZLwr;)V、LOAD_WORLD=Minecraft.a(Let;String;gh)V EXIT、RUN_TICK=Minecraft.j()V、HUD_RENDER=tl.a(FZII)V EXIT）；b1.4_01=ops 62+mobs 8+hooks 4（eb/fm/is 系，RUN_TICK 同 j）**。**giant 键缺席判决**：1401 硬编码 mobClasses 含 giant→null，runtime 件按协议=键缺席——WorldOps MOB_CLASSES.get("giant")→null→Rejected bad-kind 响亮面与退役 null 值同形，零行为差。**删码前 Verify1501（fromTable 包内法）两件三比对 DIFFS=0**（表全字段 null⟺缺席+mobs+hookSpecs 八字段，json label 腿同 181 配方）。

**删码清单**：VersionRegistry T_1501/T_1401 两字段行→九刀墓碑注+tables 数组摘两腿（`{ T_16,` 起）+build1501/build1401 两方法整块 344 行切除→方法位墓碑注+头注版本清单两件行+§75 指针；HookTargets TARGETS_1501/TARGETS_1401 两数组+注 54 行切除→墓碑注+GROUPS.put 两腿→九刀注+头注清单加 b1.5_01/b1.4_01 两件行。src 全量 javac 抽验无悬挂引用。

**台架**：**A2Table1501Test 整测换轨重写**（样板=A2Table181Test 七刀现形，**291 检**）=schema 四锚+status live+ops 69 全扫 same()+断代 literal 群全保留（x/e/a/b/c/d/C/E/b/a/b/a/a/true/d/rj/aK-aR/W/f/a/b/c/a/c/d/a/gb/c/gz/ik/b/o/b/e/e/a/e/d/l/l/a/a/a/(ZLwr;)V/b/(DDDFF)V/a/a/m/h/p/y/B/hudXyzPaint FALSE）+hooks 平铺串八字段 json:b1.5_01 腿+mobs 顶层 9+旧 caps 39 OK/3 UNSUPPORTED 字面化+nullSlots 9 件双查（键缺席+表值 null）；**A2Table1401Test 同法**（**314 检**）=ops 62+断代 literal 群（w/e/a/b/c/d/j/V/f/a/b/c/a/c/d/a/fg/c/gb/hj/b/a/n/d/a/(ZLtw;)V/b/a/b/a/a/true/false/h/p/y/A）+mob 8+**giant 键缺席断言**+nullSlots 16 件双查（含判决①天气四槽+判决②群系三槽负腿）；两测 injectTable() 签名保留=FingerprintLoader.buildOrThrow 同配方（FakeOps1501/1401Test 表源腿零代码改动，仅头注换轨=mca-runtime-v1 运行时件）；InjectSmoke1501/1401 零改动（forClass 经 activate→fromTable 路自证）；B5LoaderTest/GuardTest 计数 52→**54**+ids 插位（TreeSet 序 b1.2_02<b1.4_01<b1.5_01<b1.7）+GuardTest L82 长注追加九刀段（件数 75 不变、runtime-marked 52→54）；run.ps1 两批注换轨（builtin build→JSON 承接，BOM 字节级验头 239,187,191 在案）；README 九刀行。**61/61 全绿**。

**后续批（同法逐版）**：16 带→alpha 系→b1.8-pre1 两件（TARGETS_18pre1 组+GROUPS 腿随刀）。

## §76 L-65 十刀：b1.6 带七件硬编码退役（七件一批，2026-12-06）

**范围**：b1.6 家族七件表（T_16/T_161~T_166+build16()/derive16() 两方法）+一钩组（TARGETS_16+GROUPS 七腿）全退役→JSON。§75 后续批序首波（16 带七件）。

**转写**：tmp Dump16 反射 dump 不手抄→七件覆盖旧 mca-fingerprint-v1 草稿锚件（git 史即归档）：**各件 ops 69+mobs 9+hooks 4 六元组**（SAVE_WORLD=fb.a(ZLxs;)V ENTRY 双参实体/LOAD_WORLD=Minecraft.a(Lfb;String;gq)V EXIT 判决 B 三参超集/RUN_TICK=Minecraft.k()V ENTRY——j→k 翻面下界=b1.6/HUD_RENDER=uk.a(FZII)V EXIT，七件同组）。旧草稿 77 键谱（mobClasses 嵌套+9 显式 null）→运行时协议=9 null 槽键缺席+**blockClassG/hudXyzPaint 两槽补入谱**（69=草稿 67 非 null+2）。派生面处置=六/七/八/九刀先例：derive16 单源继承随刀退役=七件各自全谱（1.6.1-4=零断代=基准件全谱副本仅 versionId/jarSha1 两键差异；1.6.5/1.6.6=断代采纳 pos aM-aO/mot aP-aR+healthF Y+look aS/aT=活体翻案判决入各件 provenance）。**删码前 Verify16（fromTable 包内法）七件三比对 DIFFS=0**（表全字段 null⟺缺席+mobs 9+hookSpecs 八字段，json:id:KEY label 腿，superOwner null 对 null）。

**删码清单**：VersionRegistry T_16~T_166 七字段行+L-12 转正批注释块→十刀墓碑注+tables 数组摘七腿（`{ T_18pre1_1,` 起）+build16()/derive16() 两方法含 javadoc 共 247 行 marker 锚点切除→方法位墓碑注+头注版本清单七件行/JSON 清单七件行+§76 指针；HookTargets TARGETS_16 数组+javadoc 31 行切除→墓碑注+GROUPS.put 七腿→十刀注+头注清单加七版/TARGETS_16/§76。src 全量 javac 抽验无悬挂引用。

**台架**：**A2Table16Test 整测换轨重写**（样板=A2Table1501Test 九刀现形，**305 检**）=schema 四锚+status live+ops 69 全扫 same()+断代 literal 群全保留（un/x/e/a/b/c/d/aL-aS/X/si/d/c/a/b/c/a/c/d/b/a/gk/c/hj/iz/b/o/b/e/f/a/e/e/n/q/a/a/a/(ZLxs;)V/b/(DDDFF)V/b/a/a/true/j/l/b/a/a/a/n/h/q/z/B/hudXyzPaint FALSE+giant=np 判决③）+hooks 平铺串八字段 json:b1.6 腿+RUN_TICK 字母 k 钉+旧 caps 39 OK/3 UNSUPPORTED 字面化+nullSlots 9 件双查（键缺席+表值 null）；假件实形访问位复核段=root16 合成件反射零改动保留；**injectTable() 签名保留=buildOrThrow 同配方**（FakeOps16Test 表源腿零代码改动，仅头注换轨）；**A2Table16FamilyTest 整测换轨重写**（**710 检**）=六版注册三态+继承面（G3/hudXyzPaint/capWeather/capSleep/blockClassG）+断代三槽+double 位移锚+ops 69/mobs 9 vs 运行时件+钩组 groupFor fromTable 八字段 json:id:KEY label+forClass 形制 1/2/1（fromTable 每次重建数组=无同引用面，label 一致性对榫）+逐版织入冒烟+基准回归；InjectSmoke16Test 零改动（forClass 经 activate→fromTable 路自证）；B5LoaderTest/GuardTest 计数 54→**61**+ids 插位（TreeSet 序 b1.5_01<b1.6<b1.6.1..b1.6.6<b1.7；件数 75 不变、runtime-marked 54→61）+GuardTest L82 长注追加十刀段；run.ps1 批注换轨（BOM 字节级验头 239,187,191 在案）；README 十刀行。**61/61 全绿**。

**后续批（同法逐版）**：alpha 系（a1.2.3 系五件+a1.1 子带三件=build123/derive123/build125/build110/derive1102/build112 六方法+TARGETS_123/TARGETS_125/TARGETS_110 三钩组）→b1.8-pre1 两件（TARGETS_18pre1 组+GROUPS 腿随刀）。

## §77 L-65 十一刀：Alpha 系八件硬编码退役（八件一批，2026-12-06）

**范围**：Alpha 系八版表（a1.2 子带批 L-17 五版 T_123/T_123_01/T_123_02/T_123_04/T_125+a1.1 子带批 L-18 三版 T_110_1/T_110_2/T_112+build123/derive123/build125/build110/derive1102/build112 六方法）+三钩组（TARGETS_123/TARGETS_125/TARGETS_110+GROUPS 七腿）全退役→JSON。§76 后续批序首波（alpha 系八件）。

**转写**：tmp DumpAlpha 反射 dump 不手抄→八件覆盖旧 mca-fingerprint-v1 草稿锚（git 史即归档）：**a1.2 子带五件各 ops 57+mobs 9+hooks 5 六元组；a1.1 子带三件各 ops 54+mobs 9+hooks 5**（hooks 含 WORLD_CTOR=JSON 带首现五钩组带——123 系 SAVE=cx.a(Lps;)V/LOAD 三参 EXIT/RUN_TICK=i()V/HUD=nj；125=pt/nk 两 delta；110=SAVE cn.a(Lnt;)V/LOAD 两参 ENTRY a(Lcn;String;)V/HUD=lu）。a1.1.2 钩组=表 hookSpecs 五元组（nu 形）原样入件 hooks 段（四刀先例，GROUPS 本无腿）。派生面处置=十刀先例：derive123/derive1102 单源继承随刀退役=八件各自全谱（a1.2.3 系四件同映射互查 62 键全等、a1.1.0 两件互查 58 键全等=派生件仅 versionId/jarSha1 两键差异）。**删码前 VerifyAlpha（fromTable 包内法）八件三比对 DIFFS=0**（表全字段 null⟺缺席+mobs 9+hookSpecs 串+fromTable(json) vs 钩组逐 Target 八字段——**按 hookId 对榫非按位**：fromTable 键升序≠数组原序；label 不比、superOwner null 对 null）。

**删码清单**：VersionRegistry 八字段行+L-17/L-18 转正注释块→十一刀墓碑注+tables 数组摘八腿（`{ T_18pre1_1, T_18pre1_2 };`=十二刀后整数组退役只剩 JSON 装载）+build123~build112 六方法含 javadoc 共 319 行 marker 锚点切除→方法位墓碑注+头注版本清单八件行/JSON 清单八件行+§77 指针；HookTargets TARGETS_123/125/110 三数组块切除→十一刀墓碑注+GROUPS.put 七腿→十一刀注+头注清单加八 id/三数组名/§77。src 全量 javac 抽验无悬挂引用。**雷实录（两条）**：①HookTargets 墓碑注草稿锚通配写法含 `*/` 序列提前闭合 javadoc（§74 旧雷自触，自查即改中文顿列举法）；②切除脚本 marker 用短词 "a1.2.3 " 误中字段墓碑注行致 590 行误切吞 static 块——git checkout 还原重切 marker="a1.2.3 内建表" 精确锚（marker 必须取被切块独有长串）。

**台架**：**A2Table12FamilyTest 整测换轨重写**（样板=A2Table16Test 十刀现形，**507 检**）=留案负判决五 id+a1.2.6 老锚保留+五版注册三态（JSON 装载路）+runtime schema 四锚+ops 57 全扫 same()+mobs 顶层 9+mob=fb 专项钉+hooks 5 件 groupFor fromTable 八字段+json:id:KEY label+SAVE desc 逐版 ps/pt 钉+LOAD 三参 EXIT 钉+跨组 cu/mz 零钩+逐版三件织入冒烟+caps 六面 FALSE/saveNullArgOk 键缺席+表值 null 双查+123/125 组 label 前缀互斥+nj/nk 互斥+a1.2.5 三 delta+np 钉+a1.2.0 基线不回退；**A2Table11FamilyTest 同法**（**280 检**）=三版 ops 54 全扫+mob=ek+nt/nu 断代逐版钉+两参 LOAD_WORLD ENTRY 钉+a1.1.2 件 hooks 段承接腿+cx/nj 跨组零钩+群系三面/缺位槽键缺席双查+a1.1.0-2 等值互查+a1.1.2_01 基线不回退；B5LoaderTest/GuardTest 计数 61→**69**+ids 插位（TreeSet 序=a1.0.6_03<a1.1.0-1<a1.1.0-2<a1.1.2<a1.1.2_01<a1.2.0<a1.2.3<a1.2.3_01.._04<a1.2.5<b1.2_02；件数 75 不变、runtime-marked 61→69）+B5LoaderTest 新增 a1.2.3 cx 双钩+a1.1.2 cn 双钩 json label 双腿+GuardTest L82 长注追加十一刀段；run.ps1 两批注+两编译段注换轨（BOM 字节级验头 239,187,191+CRLF 342 bareLF 0 在案）；README 十一刀行。**61/61 全绿**。

**后续批（同法逐版）**：b1.8-pre1 两件（TARGETS_18pre1 组+GROUPS 两腿随刀=十二刀，tables 数组随刀清空整退役）→缺口取证批（b1.0~b1.5 六主版→alpha 缺口）。

## §78 L-65 十二刀：b1.8-pre1 两件硬编码退役+硬编码面清零（两件一批，2026-12-06）

**范围**：b1.8-pre1-1/-2 两件表（T_18pre1_1=build18pre1()/T_18pre1_2=derive18pre1_2()）+TARGETS_18pre1 钩组+GROUPS 最后两腿全退役→JSON。**L-65 数据化批收官刀**：VersionRegistry 零硬编码表（tables 数组+登记循环整删=BY_ID/BY_SHA1 全由 JSON 装载填充）+HookTargets GROUPS 零腿（钩组全谱 fromTable JSON 唯一路）。

**转写**：tmp DumpPre1 反射 dump 不手抄→两件覆盖旧 mca-anchor 锚件（git 史即归档）：**两件各 ops 98+mobs 8+hooks 4 六元组**（hooks=SAVE ru.a(Lnx;)V ENTRY/LOAD Minecraft.a(Lru;String;Lsz;)V EXIT 判决 B 超集/RUN_TICK k()V ENTRY/HUD abi.a(FZII)V EXIT——fv.D 门 vs 181 fv.E 断代；无 WORLD_CTOR=181 同族省略判决）。pre1-2=derive18pre1_2 单源继承随刀退役=件自载全谱（单映射两构建=仅 versionId/jarSha1 两键差异，jar sha 6789c69e 实算）。**删码前 VerifyPre1（fromTable 包内法）两件三比对 DIFFS=0**（表全字段 null⟺缺席+mobs 8+hookSpecs 串+fromTable(json) vs TARGETS_18pre1 逐 Target 八字段按 hookId 对榫）。

**删码清单**：VersionRegistry 两字段行+L-16 取证批注释块→十二刀墓碑注+**tables 数组+登记循环整删**（硬编码优先防回归腿自此空转保留=未知版行为不变）+build18pre1/derive18pre1_2 两方法含 javadoc 共 166 行 marker 锚点切除→方法位墓碑注+头注版本清单两件行/JSON 清单十二刀行+§78 指针+「L-65 十二刀起本类零硬编码表」宣告；HookTargets TARGETS_18pre1 数组块切除→十二刀墓碑注+GROUPS.put 两腿→十二刀注+「本刀起 GROUPS 零腿」宣告+头注清单加两件/四数组名/§78。src 全量 javac 抽验无悬挂引用。**雷实录（三条）**：①切除脚本 end marker 行回退找 '    /**' 后保留段起点差一（多留方法尾 '    }'）——同 §77 雷②变体，Edit 手删；②cut 脚本自身含中文注释被 PS5 按 ANSI 误读致行为漂移（同逻辑 ASCII 版 dbg4 全对、中文版必挂）——**tmp 工具脚本一律纯 ASCII，中文只走外置 UTF-8 数据文件**；③Edit 工具向 CRLF 文件插入 bare LF 行致混行尾（VersionRegistry 10 处）——norm 脚本整文件归一 CRLF 后再切（验 CRLF=370 bareLF=0）。**另案**：本刀早期 Read 渲染与 git HEAD 不符（pre1-1 sha 显示 53c36cf5，HEAD 实为 81fe0f9e；hungerF 实为 foodStatsM）——换轨台架断言以 git show HEAD+dump 真值双对榫后重写，教训=台架期望值必从 git/编译物取，不信会话内记忆。

**台架**：**A2Table18Pre1FamilyTest 整测换轨重写**（样板=A2Table16Test 十刀现形）=裸 id 不收+a1.2.6 老锚保留+两件注册三态（JSON 装载路）+runtime schema 四锚+ops 98 全扫 same()+mobs 顶层 8+mob 槽不在册（EntityCreature 抽象）双查+saveNullArgOk=TRUE 表值+入谱双查+hooks 4 件 groupFor fromTable+json:id:KEY label+LOAD 三参 EXIT 判决 B 钉+rv/abj 跨组零钩+逐件三件织入冒烟+181 组 rv/ny/abj 对照+pre1 组 ru/nx/abi 断代钉+t2 独立实例+XP 右移 aT/aU/aV/au/aC+四断代 ki/bx/D/e+su+扩展面 W/bP/add/ud/bg+饥饿面 an/kb/a/p+伴生 desc+null 群+capabilities 全量钉+181 基线不回退腿；B5LoaderTest/GuardTest 计数 69→**71**+ids 插位（TreeSet 序=b1.8<b1.8-pre1-1<b1.8-pre1-2<b1.8-pre2<b1.8.1；件数 75 不变、runtime-marked 69→71）+GuardTest L82 长注十二刀段（含收官宣告）；run.ps1 编译段注+执行段注换轨（BOM 字节级验头 239,187,191+CRLF 345 bareLF 0 在案）；README 十二刀行+「本目录=唯一数据源」宣告。**61/61 全绿**。

**L-65 批收官状态**：runtime 件=71、fingerprints 目录 json 总数=75（4 件旧 mca-anchor/mca-fingerprint-v1 保留锚=a1.2.6 等不覆盖判决件）、GuardTest checks=216、台架 items=61。**后续=缺口取证批**（b1.0~b1.5 六主版缺指纹→alpha 缺口，用户已排期）。

## §79 L-65 缺口取证批：b1.0~b1.5 九件直建+b1.3_01 转正（十件一批，2026-12-06）

**范围**：§78 收官宣告的后续波次首波=b1.0~b1.5 主版缺口九件（b1.0/b1.1-1/b1.1-2/b1.2/b1.3-1/b1.3-2/b1.4-1/b1.4-2/b1.5）+b1.3_01 旧 mca-fingerprint-v1 草稿转正 runtime。权威 tiny 源=本仓 tools\retromcp\pages\versions\<id>.zip 内 client.tiny（用户指正，非姊妹仓）；七份解压备用=b1.1/b1.2/b1.3-pcg/b1.3_01/b1.4_01/b1.5_01/a1.2.6（b1.0/b1.3/b1.4/b1.5 主版无专属 zip=借同代件 tiny 或全手工）。

**工具刀（TinyAnchor 八处，先于产线提交）**：①genspec 拒旧 targets 形（无 ops/hooks）②genspec hooks 兼容 runtime pipe 串六元组 ③anchor mob 循环容 null 值 ④HOST_ALIAS 加 {WI,W}+hostAliases 多别名按序（b1.2 段无 WorldInfo=字段挂 World）⑤SLOT_TABLE 加 blockClassG+region 六件面（RegionFile/RegionFileCache，基准 ops 缺位=自动跳）⑥anchor ops 段加 regionGetInDesc/regionGetOutDesc 伴生键 ⑦MOB_TABLE 加 mob=EntityCreature ⑧setMetaSilentM pat 放宽 (IIII)*。cmpback 回灌自证脚本（tmp 中间产物不入账）四连收敛：PASS=58/74/69/77，残差全已知（biomeNameF=MobSpawnerBase 手工钉、b1.2_02 giant=jv 历史钉、capSleep/capWeather/hudXyzPaint 派生旗标手工判）。

**直建账**：b1.1-1/b1.1-2/b1.2=各自 tiny 直建 PASS=58 净（手工腿三件=giant EntityList 字符串表扫描 jd/jd/jv、biomeNameF=m 链钉 dd.a()Lqe;→qe.a(II)Lgr;→gr.m 与 dn.a()Lro;→ro.a(II)Lhf;→hf.m、WORLD_CTOR=dd/dn(File,String)V public 实锤补 b1.2_02 形状）；b1.4-1/b1.4-2 借 b1.4_01 tiny PASS=69 净、b1.5 借 b1.5_01 tiny PASS=77 净（同代形制逐槽实 jar ASM 核验）；b1.3-1/b1.3-2 用 specB13+b1.3-pcg tiny PASS=66，残八槽 javap 实钉（exp/b131+b132 两 jar 同形 613 类）：getBlockM=a/getMetaM=e/teGetM=b(III)Lll;（TE=ll 同 1301）、biome 链 WCM=**sv**（非 1301 的 su）→hv.m、saveWorld=**双参直存 a(ZLtb;)V 无包装**（b1.4_01 同式，对照 b1.3_01 单参包装 a(Lta;)V=同带两形实锤）、GuiIngame=**qg**（非 qf）、LOAD_WORLD=Minecraft.a(Ldt;String;Lfd;)V 已过。

**b1.0 全手工刀（无 tiny 件）**：b1.1 tiny 锚跑 PASS=27 判独立混淆表（类名换代 Entity mn→mm，World dd 字母链共享）。实 jar 钉板（exp/b100，542 类，sha1 93faf339）：World=dd NBT 双面对榫 RandomSeed=**u**（v 排除）/SpawnX/Y/Z=m/n/o/Time=e，difficulty k（dd 场布局全同 b1.1 tiny 位）；Entity=mm **b(DDDFF)V=setPositionAndRotation**（写 pos aG/aH/aI+prevPos aD/aE/aF+yaw aM/prevYaw aO+pitch aN/prevPitch aP 六对；c(DDDFF)V=setLocationAndAngles 调 b(DDD)V 包围盒=排除；d(float,float) 钳 aN=pitch 陷阱破 aN/aO 悬案）；IBlockAccess=pz a/e/b(III)Ljw;/a()Lqd;→qd.a(II)Lgq;→**gq.m**=biomeName；EntityList=**fz** 字符串表全谱（pig pd/sheep ca/creeper dw/skeleton dn/zombie oi/spider bg/tnt li/**giant jc**/mob **fm**=EntityCreature 非抽象，al=Animal/el=Mob 双继承 fm、hp=Living）；ItemStack=fy 构造字节码 id→c/count→a/dmg→d；InventoryPlayer=fx a/b/c+a(fy)Z；Item=**of** static of[] **m**（itemsF 漂移 vs b1.1 c）；Block=**ed** static ed[] c；EntityItem=eu；Explosion=lh(dd,mm,DDD,F)；healthF=**T**（b1.1 tiny 同字母+GuiIngame=**oa** 红心血循环读 bs.T/bs.U 双证）；saveWorld a(qj)V 包装 iconst_1 委托 a(Z,qj)V（b1.2_02 ENTRY 配方）；LOAD_WORLD=Minecraft.a(Ldd;String;Leh;)V public；RUN_TICK=i()V；HUD_RENDER=oa.a(FZII)V public EXIT。形状=b1.2_02 先例（无 hud*/cap*/getWorldInfoM/region）。

**转正刀 b1.3_01**：v1 草稿→runtime 形（值不动；SAVE_WORLD EXIT→**ENTRY** 按 173 包装配方；region*/null 槽键谱缺席=模型无字段；capabilities 段随 v1 退役判决折进旗标）。

**台架**：新家族测 A2TableGapBetaFamilyTest（仿 19pre 体例）=十件注册三态+ops 全谱 49/61/61/61/62/62/69 四形状+mobs 9/8（giant 断代 b1.3~b1.4 双夹逼）+hooks 5/4 六元组八字段 json label+forClass 形制+逐版 ASM 合成实形织入增长（b1.0 代含 WORLD_CTOR 构造腿）+同表判决腿（b1.1-1=b1.1-2、b1.2=b1.2_02、b1.3-1=b1.3-2、b1.3-1 vs b1.3_01 仅 saveWorld 形差、b1.4-1/-2=b1.4_01、b1.5=b1.5_01）+后续波次负判决（b1.0_01/b1.0.2/b1.1_01/b1.1_02/b1.2_01 不收）=**1548 checks**；B5LoaderTest ids 插位+size 71→81（dir/jar 双支绿）；GuardTest strict/lenient 71→81+json 75→84+runtime-marked 71→81+L82 长注缺口批段=234 绿。**62/62 全绿**（items 61→62）。

**批账**：runtime 件=81、fingerprints json 总数=84（草稿保留 3=a1.2.6/c0.30-c/in-20100223）。**后续**=b1.0_01/b1.0.2/b1.1_01/b1.1_02/b1.2_01 五件→alpha 缺口批（retromcp zip 覆盖大半，同法）。


## §80 L-65 缺口取证二波：b1.0_01/b1.0.2/b1.1_01/b1.1_02/b1.2_01 五件直建（2026-12-06）

**范围**=§79 尾留五件。本地 jar 全实存（%APPDATA%/.minecraft/versions），sha1 实算：b1.0_01=4caf6988、b1.0.2=76d35cb4、b1.1_01=6d778940、b1.1_02=e1c68221、b1.2_01=f71a5b58。retromcp 无五件专属 tiny：b1.1 带借 b1.1.zip、b1.2 带借 b1.2.zip；b1.0 带无同代 tiny 可用（b1.0 字母链 dd/mm 独立于 b1.1，禁借）。

**同形判决**=解包 classlist+逐类 SHA256 双查：b1.0_01/b1.0.2 vs b1.0（542 类）、b1.1_01/b1.1_02 vs b1.1-1（543 类）、b1.2_01 vs b1.2（580 类）——五件 classlist 全同形 symdiff=0。字节级漂移件：b1.0_01 六（ax/do/fg/fx/oa/Minecraft）、b1.0.2 十三（an/ax/do/ed/fg/fx/fy/l/oa/of/Minecraft+paulscode×2，bugfix 带面）、b1.1_01 五（ax/dm/dp/ob/Minecraft）、b1.1_02 六（+ip）、b1.2_01 十八（含 World dn/GuiIngame pe/Minecraft）。

**直建账**=b1.1_01/b1.1_02/b1.2_01 三件 TinyAnchor specB12+b1.1/b1.2 client.tiny 直建 **PASS=58 净**（唯一 MISS mob.giant=tiny 无名），草稿 ops/mobs 与 b1.1-1/b1.2 全对榫（漂移件由实 jar ASM 核验覆盖，LOAD_WORLD/RUN_TICK/HUD_RENDER 三钩漂移宿主在案）。b1.0_01/b1.0.2 两件=b1.0 表 SlotVerify v2.1 继承复核（基准转 fingerprint 形）：**PASS=55×2** 表内槽全绿（hooks 四项+dd/mm/hp/eh/fx/fy/of/ed/fz/eu 全链+mob 九构造，含字节漂移宿主 skeleton do/fx/fy/of/oa/Minecraft），13 MISS 全为代缺槽（getWorldInfoM/rain*/hud*/chest/sleep=b1.0 形状，本不在表）。

**手工腿**（五件逐件重钉勿抄）=① giant 字符串表扫描：EntityList 唯一候选 b1.0 带 fz→**jc**、b1.1 带 ga→**jd**、b1.2 带 gn→**jv**（"String Giant" 前 ldc class 常量）；② biomeNameF 链：**m**（b1.0 带 dd.a()Lqd→qd.a(II)Lgq→gq.m；b1.1 带 dd.a()Lqe→qe.a(II)Lgr→gr.m；b1.2 带 dn.a()Lro→ro.a(II)Lhf→hf.m，MobSpawnerBase 代）；③ WORLD_CTOR：dd/dn(File,String)V public 逐件验在；④ saveWorld 包装形：a(Lqj;)V/a(Lqk;)V/a(Lru;)V 均 iconst_1→a(ZL…;)V 委托实锤（b1.2_01 在漂移 dn.class 上钉）。

**五件 runtime**=形状=各代先例件（b1.0 带 49 ops+9 mobs+5 hooks、b1.1 带同形、b1.2_01=b1.2 形），status=draft（活体冒烟待），LF 无 BOM。

**台架**=A2TableGapBetaFamilyTest TEN 表十行→十五行（b1.0_01/b1.0.2 插 b1.0 后、b1.1_01/b1.1_02 插 b1.1-1 后、b1.2_01 插 b1.2 后）+同表判决 5b 段（b1.0_01=b1.0.2=b1.0、b1.1_01=b1.1_02=b1.1-1、b1.2_01=b1.2）+负判决腿改 alpha 五件（a1.0.2_01/a1.0.7/a1.0.11/a1.2.0_01/a1.2.3_05 不收）=**2246 checks**（1548→2246）；B5LoaderTest size 81→86+ids 插位（TreeSet 序 b1.0<b1.0.2<b1.0_01<b1.1-1、b1.2<b1.2_01<b1.2_02，dir/jar 双支绿）；GuardTest strict/lenient 81→86+json 84→89+runtime-marked 81→86+L82 长注二波段=244 绿。**62/62 全绿**（items 不变）。

**批账**=runtime 件 81→**86**、fingerprints json 84→**89**（草稿保留 3=a1.2.6/c0.30-c/in-20100223）。**后续**=alpha 缺口批（本地 a1.* 未在册二十余件，retromcp zip 覆盖大半，同法）。


## §81 L-65 缺口取证三波一波（alpha）：a1.0.2_01/a1.0.2_02/a1.0.5_01/a1.0.6/a1.0.7/a1.0.8_01/a1.0.9 七件直建（2026-12-06）

**范围**=§80 尾留 alpha 缺口批首批。盘点：本地 a1.* 四十六目录全实存、在册 18 件，缺口 28 件（a1.0 带 21+a1.2 带 7）；version-index alpha 段逐行核对，缺口件全标"已存档/原始版本"（丢失 mod 还原件 a1.0.1/a1.0.2/a1.0.6_02/a1.0.8/a1.0.17/a1.0.17_01/a1.2.0-2051/a1.2.1/a1.2.2-1617 不在缺口清单）。retromcp zip 覆盖：一波七件中六件有专属 client.tiny，唯 a1.0.2_02 无专属件。波次计划=一波 a1.0 早带七件（本节）、二波 a1.0 晚带十四件（a1.0.10~a1.0.17_04）、三波 a1.2 带七件（a1.2.0_01/02、a1.2.1_01、a1.2.2-1/-2、a1.2.3_05、a1.2.4_01）。sha1 实算：a1.0.2_01=7457e763、a1.0.2_02=4f9ce27c、a1.0.5_01=73f569bf、a1.0.6=5f26478c、a1.0.7=4432fd44、a1.0.8_01=d8cf8d4b、a1.0.9=282a23b8。

**同形判决**=十三件（七缺口+六在册邻版）classlist+逐类 SHA256 矩阵：带内无同形对（相邻 byteDrift 34~358，类数 371→433 单调增），逐版独立建表；唯 a1.0.6 vs a1.0.6_01/6_03 classlist 同形（424 类 symdiff=0、byteDrift=61）=同映射两构建判决。

**直建账**=七件 TinyAnchor specA10+各版 client.tiny 直建+实 jar ASM 核验：a1.0.5_01/a1.0.6/a1.0.7/a1.0.8_01/a1.0.9 五件 **PASS=68 净**（DRIFT 仅 spawnEntityM 返回型 Z→V 与 hudPlayerF 类型两槽，字母面全中）；a1.0.2_02 借 a1.0.2_01.zip tiny **PASS=67**（唯一 MISS playerListF）；a1.0.2_01 用本尊 tiny 反得 **PASS=62**——五槽 JAR-MISMATCH（entityListM/difficultyF/randSeedF/spawnYF/spawnZF @World fi）。判决=retromcp a1.0.2_01 tiny 实为 a1.0.2_02 构建映射（0.2_02 jar 全中、0.2_01 jar 五槽字母整体 -2 漂移：fi 布局 javap 对照 0.2_01 多 y/z 两 private int 致后段右移）。

**手工腿**=① a1.0.2_01 五槽实 jar javap 重钉：entityListM=**j**（public List j()）、difficultyF=**g**、randSeedF=**n**、spawnX/Y/Z=**j/k/l**（草稿 spawnXF=l 为 int 字段撞车假绿，一并改钉）——全链与 a1.0.1_01 在册件同布局互证；② playerListF 断代判决：a1.0.2 带 World **无 playerEntities List 字段**（tiny 无此字段+javap 三面 List 全为 loaded/unloaded/lighting 列），WorldOps 档位三消费=List 强转（playerEntity eu 单字段不可钉，钉则 CCE）——两件结构缺位（a1.0.1_01 先例同形）；a1.0.5+ 五件 playerListF=i 锚验在；③ hudDebugGateF=**d** 仅 a1.0.2 两件（GameSettings jj 布尔 d 实存，a1.0.3 先例字母；a1.0.4+ 带先例无此槽不补）；④ WORLD_CTOR 七件 javap 全中：fi/cf/ch/ci(File,String)V public（0.2 带 fi、a1.0.5_01/6=cf、0.7=ch、0.8_01/0.9=ci）；⑤ LOAD/RUN 宿主断代腿：0.2 带=av、a1.0.5_01=y（混淆名，随 a1.0.5）、a1.0.6+=net/minecraft/client/Minecraft 恒等名。

**七件 runtime**=形状=a1.0 带先例件（a1.0.2 两件 57 ops=54 槽+2 desc+hudDebugGateF、无 playerListF；a1.0.5+ 五件 57 ops=a1.0.5/6_01 全同形含 playerListF=i、无 gate），mobs 9 键全含 giant（fx/gh/gj/gl/gm 逐版锚验），hooks 5；status=draft（活体冒烟待），LF 无 BOM。

**台架**=A2TableA10FamilyTest SIX 表六行→十三行（新七行按带序插位）+三波一波结构腿段（a1.0.2 带 playerListF null 判决、gate=d、0.2_01 vs 0.2_02 漂移钉值 j/n vs l/p、a1.0.6=a1.0.6_01 同表六槽对榫、a1.0.9 钩组隔离 ci 命中/cf 零钩）=**191→420 checks**；A2TableGapBetaFamilyTest 负判决数组改未收六件（a1.0.11/a1.0.13/a1.0.17_04/a1.2.0_01/a1.2.3_05/a1.2.4_01）=2247 checks；B5LoaderTest size 86→93+ids 插位（TreeSet 序 a1.0.1_01<a1.0.2_01<a1.0.2_02<a1.0.3、a1.0.5<a1.0.5_01<a1.0.6<a1.0.6_01、a1.0.7<a1.0.8_01<a1.0.9<a1.1.0-1，dir/jar 双支绿）；GuardTest strict/lenient 86→93+json 89→96+runtime-marked 86→93+L77/L82 同位改=258 绿。**62/62 全绿**。

**批账**=runtime 件 86→**93**、fingerprints json 89→**96**（草稿保留 3 不变）。**后续**=二波 a1.0 晚带十四件（a1.0.10~a1.0.17_04，retromcp 0.10/0.11/0.12/0.13/0.14/0.15/0.16/0.17 zip 全覆盖，同法）→三波 a1.2 带七件（a1.2.2-1/-2、a1.2.4_01 无 tiny=邻版继承+classlist 判决路）。


## §82 L-65 缺口取证三波二波（alpha）：a1.0.10/a1.0.11/a1.0.12/a1.0.13/a1.0.13_01-1/a1.0.13_01-2/a1.0.14-1/a1.0.15/a1.0.16/a1.0.16_01/a1.0.16_02/a1.0.17_02/a1.0.17_03/a1.0.17_04 十四件直建（2026-12-06）

**范围**=§81 尾计划二波：a1.0 晚带十四件。retromcp zip 覆盖：a1.0.10/0.11/0.12/0.13/0.14/0.15/0.16/0.17 八专属 client.tiny 全解压备用；无专属 tiny 六件借带内 tiny（13_01-1/-2 借 a1.0.13、14-1 借 a1.0.14、16_01/02 借 a1.0.16、17_02/03/04 借 a1.0.17）。sha1 实算：a1.0.10=f3ce3c8d、a1.0.11=d7ceb029、a1.0.12=7e66f054、a1.0.13=3ed66eb6、a1.0.13_01-1=bb680bca、a1.0.13_01-2=7d6efcd3、a1.0.14-1=439be76e、a1.0.15=03edaff8、a1.0.16=98ce80c7、a1.0.16_01=dafa923d、a1.0.16_02=b45ada7f、a1.0.17_02=39f20ee4、a1.0.17_03=d0bfecc9、a1.0.17_04=61cb4c71。

**直建账**=十四件 TinyAnchor specA10 直建+实 jar ASM 核验：十二件 **PASS=68 净**（DRIFT 仅 spawnEntityM 返回型 Z→V（a1.0.10~14-1 段）与 hudPlayerF 类型（gLbe;/gLbh;）两槽，字母面全中）；a1.0.16 **PASS=64**（四槽 JAR-MISMATCH：difficultyF/playerListF/worldTimeF/spawnZF @World cj）；a1.0.17_02 **PASS=65**（三槽 JAR-MISMATCH：difficultyF/playerListF/spawnZF @World cm）。

**漂移判决**=① a1.0.16：实 jar cj 字段表与在册 a1.0.15 件全同形（无多余 public List 槽），retromcp a1.0.16 tiny 实为 a1.0.16_01 构建映射（§81 a1.0.2_01 教训同案）——实 jar javap 重钉七槽：difficultyF=**j**、playerListF=**i**、worldTimeF=**b**、spawnZF=**o**+假绿改钉 spawnXF n→**m**/spawnYF o→**n**/randSeedF r→**q**（anchor 型撞车）；同 tiny 借用的 16_01/02 两件 PASS=68 净=判决互证。② a1.0.17_02：实 jar cm 布局比 a1.0.17_03 少一 protected int（=a1.0.16_01 形制，tiny 映射 _03 形）——javap 重钉六槽：difficultyF=**k**、playerListF=**j**、spawnZF=**p**+假绿改钉 spawnXF o→**n**/spawnYF p→**o**/randSeedF t→**s**；worldTimeF=c 锚验中。③ 带断代：healthF z→**D**（a1.0.15 起）、D→**E**（a1.0.17 带）；entityTypeM B/C/D/F/G 逐版；scatter cp→cq→ct；World cj→**cm**（a1.0.17 带）；HUD kr/kz/la/lb/lf/lj/lk/lt 逐版；a1.0.16_01+ 带 World 多一 public List 致 worldTimeF b→**c** 后移（SIX 表加列钉值）。

**手工腿**=WORLD_CTOR 十四件 javap 全中：cj(File,String)V public ×11（a1.0.10~16_02）、cm(File,String)V public ×3（a1.0.17 带）；playerListF 全带锚验在位（a1.0.5+ 形制，无结构缺位）、无 hudDebugGateF。

**runtime**=十四件形状=a1.0.5+ 先例 57 ops+9 mobs+5 hooks；status=draft（活体冒烟待），LF 无 BOM。

**台架**=A2TableA10FamilyTest SIX 表十三行→二十七行（**加 worldTimeF/invSizeM 两列**=a1.0.16_01+ 带 worldTimeF=c、a1.0.17 带 invSizeM=c 断代入逐行钉值，恒定面两条改列取）+二波结构腿段（a1.0.16 vs 15 同形互证四槽、a1.0.16 vs 16_01 漂移钉值五槽、a1.0.17_02 vs 17_03 漂移钉值八槽、13=13_01-1=13_01-2/16_01=16_02/17_03=17_04 同形腿、healthF 断代三腿 z/D/E、a1.0.10 plist=i 带腿、a1.0.17_02 钩组隔离 cm 命中/cj 零钩）=**420→877 checks**；A2TableGapBetaFamilyTest 负判决数组六件→三件（a1.0.11/a1.0.13/a1.0.17_04 转正出列，留 a1.2.0_01/a1.2.3_05/a1.2.4_01）=2244 checks；B5LoaderTest size 93→107+ids 插位（TreeSet 序 a1.0.10<…<a1.0.14-1<a1.0.14-2<a1.0.15<a1.0.16<a1.0.16_01<a1.0.16_02<a1.0.17_02<a1.0.17_03<a1.0.17_04<a1.0.1_01，dir/jar 双支绿）；GuardTest strict/lenient 93→107+json 96→110+marked 93→107+L77/L82 同位改=286 绿。**62/62 全绿**。

**批账**=runtime 件 93→**107**、fingerprints json 96→**110**（草稿保留 3 不变）。**后续**=三波 a1.2 带七件（a1.2.0_01/02、a1.2.1_01、a1.2.2-1/-2、a1.2.3_05、a1.2.4_01；a1.2.2-1/-2、a1.2.4_01 无 tiny=邻版继承+classlist 判决路）。

## §83 L-65 缺口取证三波三波（alpha·a1.2 带）：a1.2.0_01/a1.2.0_02/a1.2.1_01/a1.2.2-1/a1.2.2-2/a1.2.3_05/a1.2.4_01 七件直建（2026-12-06）

**范围**=§82 尾计划三波：a1.2 带七件（alpha 缺口批 28 件收尾波）。jar 库=%APPDATA%\.betacraft\versions（平铺件名）；sha1 实算：a1.2.0_01=332bfe7b、a1.2.0_02=b99da0a6、a1.2.1_01=e4226f9b、a1.2.2-1=7d9d85ea（构建件 a1.2.2-1624.jar）、a1.2.2-2=1c28c843（构建件 a1.2.2-1938.jar；a1.2.2-1617=mod 还原件不入账）、a1.2.3_05=cce27596、a1.2.4_01=7be6298b。retromcp tiny 覆盖盘点：a1.2.0-a1.2.1_01 range zip（cu 代三件专属）、a1.2.3.zip、a1.2.5.zip、a1.2.6.zip；a1.2.2 带与 a1.2.4 带无专属（tools\retromcp 全量 zip 清点复核=无更多 a1.2 件）。

**直建账**=① cu 代三件 TinyAnchor specA12 直建+实 jar ASM 核验：a1.2.0_01/a1.2.0_02 **PASS=60 净**（表=a1.2.0 在册全谱，ne/dv 类字节同一性判决 ne=913d8713 三件全同）；a1.2.1_01 **PASS=59**（spawnZF tiny=pI @cu JAR-MISMATCH）。② cx 代两件借 a1.2.5 tiny 直建：a1.2.3_05/a1.2.4_01 **PASS=59**（唯一坏行=hook.LOAD_WORLD tiny=(Lcu;String;Ldv;)V 陈旧 a1.2.0 代形，余 59 槽全中）。③ cw 代两件无 tiny=**GenBridge 结构桥**自 a1.2.3（新工具 java\agent\tools\GenBridge.java：宿主派生链+槽级归一化 desc 声明序桥+EntityList 字符串表 mob 桥+指纹桥；先 a1.1.0/a1.1.1/a1.1.2_01/a1.2.0r/a1.2.3 五 tiny 全试 PASS=14/15 死=判决 a1.2.2 代映射整体重生成）。

**漂移判决**=① a1.2.1_01：实 jar World cu 比 a1.2.0 少一 public int（p 缺席）=spawn/seed 块整体左移——NBT 字符串锚 javap -c 重钉 SpawnX=**m**/SpawnY=**n**/SpawnZ=**o**/RandomSeed=**u**/Time=e（草稿 spawnXF=n/spawnYF=o/randSeedF=v=anchor 型撞车假绿，§82 a1.0.16 同案；a1.2.3 cx 带同 m/n/o/u 形=跨代互证；锚法回验 a1.2.0/0_01 得 v/n/o/p/e=在册值全中）。② a1.2.2 带 classlist 矩阵（十件全对逐类 SHA256）：1624 vs 1938 symdiff=0/byteDrift=1=一表两构建；vs cu/cx 代 onlyA/B=8/3+byteDrift≈443=独立代（继承非字母直抄）。桥自证=base a1.2.3→target a1.2.5 全表复现在册 a1.2.5.json（lv/oo/ns/pt/nk/np 五 delta+mobs 9/9 全中）。cw 代判决：Entity=lr pos/mot/yaw/pitch 左移-1（av/aB/aC）=setPosRotM DLOAD/FLOAD 语义腿+mot 声明序腿全中；iframesF 桥 idx 重钉 bc **被自减语义腿翻案=be**（lr.tick hurtResistantTime-- 形）；RUN_TICK 桥字母 a **被最大 public void()V 腿翻案=i**（456 instr）；mobs=EntityList 字符串表桥（基准侧 9/9 复现在册 a1.2.3 字母=自证）+mob=fb 祖先链兜底（pig→EntityAnimal→EntityCreature，基准侧同链自证）。③ 305/401 LOAD_WORLD 手工腿：实 jar Minecraft a(Lcx;String;Lea;)V EXIT=a1.2.5 在册同形；两件 classlist 同形 symdiff=0/byteDrift=5=同映射判决（401 表=305 表=a1.2.5 全谱）。

**手工腿**=WORLD_CTOR 七件 javap 全中：cu(File,String)V public ×3、cw ×2、cx ×2；NBT 锚逐件复核 cx 两件（m/n/o/u/e）+cw 两件（m/n/o/u/e）；LOAD/RUN 七件 javap 字母表全列（LOAD=a 恒定、RUN=i 恒定=最大 public void()V 判决）。

**runtime**=cu 代三件形状=a1.2.0 先例 **50 ops**+9 mobs+5 hooks（无 caps 布尔面=键缺席 null，A2Table120Test 同谱）；cw/cx 代四件=a1.2.3/a1.2.5 先例 **57 ops**（caps 六面+hudXyzPaint=FALSE 实钉）+9 mobs+5 hooks；status=draft（活体冒烟待），LF 无 BOM。

**台架**=A2Table12FamilyTest FIVE 表五行→十二行（**加 mob 基类/ops 键数/status 三列**=cu 代 50 键谱 ex 基类分支、status 行取；跨组隔离腿扩三代字母互斥 cu/mz×cx/nj/nk×cw/ng；caps 缺位腿按键数分支 57=FALSE 实钉/50=键缺席 null；留案负判决五件清空）=**507→1186 checks**；A2TableGapBetaFamilyTest 负判决数组三件清空（a1.2.0_01/a1.2.3_05/a1.2.4_01 转正出列）=2241 checks；B5LoaderTest size 107→114+ids 插位（TreeSet 序 a1.2.0<a1.2.0_01<a1.2.0_02<a1.2.1_01<a1.2.2-1<a1.2.2-2<a1.2.3<…<a1.2.3_04<a1.2.3_05<a1.2.4_01<a1.2.5，dir/jar 双支绿）；GuardTest strict/lenient 107→114+json 110→117+marked 107→114+L77/L82 同位改=300 绿。**62/62 全绿**。

**批账**=runtime 件 107→**114**、fingerprints json 110→**117**（草稿保留 3 不变）。**alpha 缺口批 28 件三波全清**（一波 §81 七件+二波 §82 十四件+三波 §83 七件），在册全谱=A2Table 系台架逐件对榫。

## §84 L-65 三波七件活体冒烟转正（2026-12-06）

**配方**=Attic sidecar `launch --version <id>`（%TEMP%\mcaut\gapB3\launch_one.ps1：--java jdk1.8.0_202 + `-Xbootclasspath/a:asm-9.7` + `-javaagent:out\mcworldagent-agent.jar=log/hooks/cmd=%APPDATA%\.attic\mca`，jar 含 117 资源=draft 照常织入，status 仅账面门）→verify_one.ps1 五钩 HOOKED **json:<id>:KEY label 对榫**（mca-runtime-v1 运行时路活体首验=LOAD/RUN/SAVE/CTOR/HUD 字母表逐件全中）+WORLD_CREATED world=<World 字母>+十腿（getplayer/sethealth 写读回/setlook 读回/getinfo/spawn giant/entitylist/save）。进界=用户手动（alpha 带停标题屏，§a1.0.3/b1.9-pre2 先例同法：启动→询问→进界确认→发腿）。

**id 对榫**=launcher 版本清单实查：a1.2.2-1=**a1.2.2-1624**、a1.2.2-2=**a1.2.2-1938**（.betacraft\versions 平铺 jar sha1 实算=JSON 在册值七件全中；a1.2.2-1617=mod 还原件不在本批）。

**逐件判决**（live 目录=%TEMP%\mcaut\exp\<tag>\live）：
- **g01 a1.2.0_01**：五钩 cu/ph/dv/mz+i 全中，WORLD_CREATED cu；十腿 OK（health 18→10 读回、yaw→90、seed=-93229904835906845、Giant@…[h=200]、saveWorld(false) called）。**PASS**。
- **g02 a1.2.0_02**：同形全中，NBT 面 spawnX/Y/Z=-9/64/-53+seed 读回中。**PASS**。
- **g101 a1.2.1_01**：五钩全中+WORLD_CREATED cu；首窗十腿游戏侧全 OK（gp0 回包被 ACCEPTED 临时态抢读=竞态），二窗改判据后复跑十腿 CHANNEL_DONE 全 OK（spawn giant@55,69,80、Giant[h=200] 在场、save 中）。**PASS**。
- **g21 a1.2.2-1**：cw/pp/dz/ng 五钩全中，WORLD_CREATED cw；十腿 OK（seed=-3969508637810145718、Giant[h=200]、save 中）。**PASS**。
- **g22 a1.2.2-2**：同形全中（seed=8396386498783692435、Giant[h=200]）。**PASS**。
- **g305 a1.2.3_05**：cx/pt/ea/nk 五钩全中，WORLD_CREATED cx；十腿 OK（seed=-6919545831605331096、Giant[h=200]、outbox 直读亦全净）。**PASS**。
- **g401 a1.2.4_01**：同形全中（seed=796482792158049383、双 Giant 在场=前窗 spawn 残留无害）。**PASS**。

**沙箱竞态判决**=agent 侧二次消费同 inbox 件（rename→processed 后文件在覆盖层重现）→第二份 REJECTED duplicate-id **覆盖** outbox 首份 OK 回包；g101 首窗 gp0 抢读 ACCEPTED 临时态=同族。**判据改钉=游戏侧 hooks 日志 CHANNEL_DONE 行为准**（b1.4_01 L78「直读为准」判例在覆盖层环境下的延伸：outbox 被伪态污染时，agent 进程内日志=唯一真账；duplicate 本身=agent 去重协议正确动作，非缺陷）。

**转正改动**=七 JSON status draft→live+provenance 尾注改「Live smoke PASS 2026-12-06 (ledger sec.84)…」（LF 无 BOM）；A2Table12FamilyTest FIVE 七行 status 列 live；台架重建 117 资源+**62/62 全绿**。

**在册账**（实算）=runtime 114 = live **64**（含本批转正七件+§90 盖章 0325）+ draft **50**（alpha a1.0 带 26=§81 七件+§82 十四件+早期批五件；beta 带 15=§79/§80 批；Infdev 带 9）；另有老 mca-fingerprint-v1 三件（a1.2.6/c0.30-c/in-20100223）。后续=draft 50 件活体窗（待用户令）。

## §85 L-65 HUD 注入缺口修复：十件链四槽入谱+F3 哨兵门+三代活体复验（2026-12-06）

**病灶两类**（用户点名「a1.2.3 之前的 HUD 信息没注入」，范围定案=只找缺的版本，十件三代）：
1. **误钉豁免**（A 组五件 a1.1.0-1/a1.1.0-2/a1.1.2/a1.2.2-1/a1.2.2-2）：`hudXyzPaint:false` 被当「≥a1.2.3 原版自带坐标面」豁免键使用，但 L-64b 判决=false 语义仅限 ≥a1.2.3（原版 a1.2.3 起才有 debug 坐标面）；<a1.2.3 钉 false=语义错=该画不画。**删键**（键缺席/null=绘制）。
2. **链零钉**（B 组五件 a1.1.2_01/a1.2.0/a1.2.0_01/a1.2.0_02/a1.2.1_01 + cw 两件原也缺链槽）：onHud 反射链回退默认 f/m/u/d → 活体 **HUD_HOOK_DISABLED**（boolean.a(String,int,int,int) 断链，a1121/g01/g02/g101 窗实锤）。a1.0 带 26 件链已钉且 a1.0.5 活体 HUD_PAINT 先例=不在缺口。

**取证值表**（javap 实 jar 实锤，Minecraft 字段字母）：

| 代 | 件 | g(thePlayer) | o(font) | y(settings) | 门 |
|---|---|---|---|---|---|
| a1.1.0 | a1.1.0-1/-2 | bi | kd | fr | **"d"**（切换制：lu@930 读 fr.d，键绑定 b(3) 切换） |
| a1.1.2 | a1.1.2 / a1.1.2_01 | bi | kd | fr | **"F3"**（按住制：lu@923 Keyboard.isKeyDown(61)） |
| cu | a1.2.0 / _01 / _02 / a1.2.1_01 | bo | lg | gi | **"F3"**（mz@1032 isKeyDown(61)） |
| cw | a1.2.2-1 / -2 | bq | ln | gn | **"F3"**（ng@1032 isKeyDown(61)） |

**门形态时间线**（用户纠正，必须遵守；wiki Debug_screen History 实锤对榫：v1.1.1 按住 F3 制、b1.3 切换制）：**按住 F3 制=a1.1.1 起**（非 a1.1.0）；a1.1.0 带=切换制布尔字段（**选项/键绑定切换 fr.d，键非 F3**——用户补正 2026-12-06：a1.1.0-1 无 F3 切换；活验门开=选项菜单非 F3 窗，字段读分支已有 a1.0.5 活证先例）；**F3 切换制=b1.3+ 形态**。故 a1.1.0-1/-2 钉门 "d"（布尔字段路），a1.1.2 起钉 "F3" 哨兵。

**F3 哨兵代码改动**（执行中新发现，计划原仅 JSON+台架——按住制无布尔字段可钉）：
- MCAHooks.java：新增静态 `hudGateKeyM`(Method)/`hudGateKeyMode`(boolean)；链解析段 hudDebugGateF=="F3" → `Class.forName("org.lwjgl.input.Keyboard").getMethod("isKeyDown",int.class)`，取不到（无头无 LWJGL）=gateM null→**门恒闭链完整**（静默：既不 PAINT 也不 DISABLED，b1.4/b1.8-pre2 台架判据先例）；帧内门判改三分支：keyMode 轮询 isKeyDown(61) / 字段读 / return。
- VersionTable.java：hudDebugGateF 注释补 "F3" 哨兵语义。

**十件 JSON**：全部加 `hudDebugGateF`/`hudFontF:"o"`/`hudPlayerF:"g"`/`hudSettingsF:"y"`；A 组五件删 `hudXyzPaint:false` 键；provenance 各追加 [sec.85 HUD gap fix] 句。键数实算：a1.1.0-1/-2/a1.1.2=57、a1.1.2_01=51、cu 四件=54、cw 两件=60。

**台架翻案腿**（62/62 全绿）：
- A2Table11FamilyTest：THREE 表加门列（d/d/F3）、ops 54→57、四槽实钉腿+xyz 误钉翻案腿（hudXyzPaint==null && 键缺席）。
- A2Table1121Test：consumed +4 行（g/o/y/F3），47→51。
- A2Table120Test：consumed +4 行，50→54；L132 注释改「链已钉+门恒闭」。
- A2Table12FamilyTest：FIVE opsN cu 50→54、cw 57→60；HUD 腿按 opsN 三路拆（57=cx 保 false+四槽 null；60=cw caps FALSE+xyz 键缺席+四槽钉；else=cu 同 cw 但 caps 键缺席）。
- InjectSmoke120Test：asmMinecraft120 加 g:Lbo;/o:Llg;/y:Lgi; 三字段+asmClass 合成器（bo 带 ap/aq/ar、lg 带 a(String,III)V、gi 占位）；腿5 断言翻案=**无 HUD_HOOK_DISABLED 且无 HUD_PAINT**（链完整门恒闭）；首跑 NoClassDefFoundError Llg; 修法=三 put 提前到 asmMinecraft120 之前（链接期字段描述符解析）。
- InjectSmoke1121Test：保留 HUD_HOOK_DISABLED 断言但文案改「合成 Minecraft 无 g/o/y=断链回退；真链完整=InjectSmoke120+活体三窗」。

**三代活体复验全 PASS**（verify_one.ps1 加 HUD 腿=90 秒窗等 HUD_PAINT #\d+ pos=，用户按住 F3）：
- **h112 a1.1.2**（nu 代）：五钩+十腿全 OK+`HUD_PAINT #1 pos=562.68,65.62,-133.20 agents=3`（按住 F3 制活体首验）。
- **h01 a1.2.0_01**（cu 代）：十腿 CHANNEL_DONE 全 OK+`HUD_PAINT #1 pos=-9.10,66.64,106.76 agents=3`。
- **h21 a1.2.2-1624**（cw 代）：十腿 CHANNEL_DONE 全 OK+`HUD_PAINT #1 pos=-11.00,65.62,111.09 agents=3`（首帧即命中）。

**附带发现（未处理）**：cu 代 itemClassG=dv 疑点——javap 实 jar 显示 dv extends gx extends lk（Entity 链）与 Item 类形制不符，疑在册假绿；本批未动，待后续核。→ **本段追记定谳（2026-12-06 补账批①）：虚惊，判决撤销**。实 jar a1.2.2-1624（SHA1 7d9d85ea 对榫）直 javap：`dv`=根类（无 extends）+`public static dv[] c` 注册表数组+`static dv d..m` 单例群+`protected static Random b`=标准 Item 形制；1938 件同形（symdiff=0 自洽）。旁证=ItemStack `fn(dv)`/`fn(dv,int)` 构造+`public dv a()` 取物腿。gx=byte[] 声效类、lk extends jo=特征生成器（`a(cw,Random,III)`）——与 dv 无继承边，原「dv extends gx extends lk」观察不成立（疑取证时包路径用错：本 jar 类在 **jar 根**非 net.minecraft 包，`javap net.minecraft.dv`=找不到类）。JSON 零改动，a1.2.2-1/-2 在册假绿指控撤销。

**挂账两条**（用户点名只记不修；wiki Debug_screen History 段实锤对榫 2026-12-06）：
1. **a1.2.3 起 XYZ 免做但其他信息值得注入**（seed/agents 行等）——位置钉在哪待议（钉位后再做）。wiki 佐证：v1.2.3 原版调试屏加坐标行（=L-64b 豁免起点判决 ✓）；**b1.7 起 XYZ 下再加 "f" 朝向行**（用户新报，账本原无数）→ 原版列高度逐代漂移，我方固定 y=42/52/62 的碰撞面逐代下移（b1.7+ f 行≈压我方 y=52 seed 行），钉位须逐代实测原版列行数。seed/agents=原版从无信息（agents 任何版本都没有）=活体唯一视觉自证面，注入本身值得做。
2. **b1.8-pre1 起原版 F3 自带种子信息** → 我方 HUD seed 行（y=52）应免做；现 L-64b 判决=恒渲染，待批改。wiki 佐证：1.8 Pre-release 加 Seed 行 ✓。12w21a 原版虽移除 Seed 行，但**1.2.1 不在 MCWorldAgent 覆盖面**（用户判决 2026-12-06；在册实算顶=1.0.0-rc2-1656+b1.9-pre6）→ 三段窗口议题不成立，改判=**≥b1.8-pre1 一律免做**即可。

## §86 EarlyInfdev 散流两案记账：HUD 多行 seed+根级注入复现（2026-12-06，只记不修，批待令）

**用户两案**（针对 era 0227~0325 散流七根，仅对这批版本特例）：①HUD 上屏改 `seed` 头行+`种子1..N` 多行；②劫持 7 个 Random 实例注种子=复现同一世界。

**技术纠偏一笔（不坏案，反使案二更便宜）**：噪声根「实例劫持」不成立——`NoiseGeneratorOctaves(int)` 内部 `this(new Random(),n)`，该 Random 被 Perlin[] 构造消费完即弃、**构造后不可达**（无字段引用）。正确形态=从 Perlin 状态表 2²² 枚举反推构造期根种子=**NoiseSeed 腿已实现**。且 Perlin 构造后不再消费流（采样只读 permutations+b/c/d）→ **任何时点 capture 恢复的都是构造期根种子**，seeds[k] 即「种子 k」，非中途等价态。唯一常驻可直读写的根=**CPG.rand**（基岩/顶板层 nextInt(512)×2/chunk，访问序依赖）。

**案一判决（HUD 多行 seed）——成立，翻「不列表」前判**：
- 现判决（getinfo 种子源批）=显示只取 seeds[0] 世界指纹、不列表，streams 全量账恒在 saveexport 腿→改=era 件 HUD `seed` 头行+种子1..N 行（javaagents 块顺次下移）。
- **零碰撞风险**：era 全 <a1.2.3，原版调试列止于 y=32，我方 y=52 起向下扩展安全——§85 挂账①的逐代钉位问题在 era 段不存在，可先于挂账①做。
- 数据源现成：`NoiseSeed.Captured.seeds[]`+CPG.rand 直读；渲染结构照抄 javaagents 头行+列表腿（行距 10）。

**案二判决（修订 2026-12-06 用户改判：撤「用户指定 7 种子」工作流）——复现统一走 replay 协议**：
- 地形高度场复现=NoiseSeed replay（new Perlin(new Random(seed)) 原位替换）已活体实证（§70 定格范围）。
- **撤销项**：原「HUD 读种子1..N → 新会话 ops 注入」用户指定工作流**无必要**——7 枚任意 48-bit 长整型用户手输不现实；复现凭据恒在 saveexport streams 全量账（既有腿），replay 侧自动回注即可，无需用户面入口。
- **保留增量**：CPG.rand 作为常驻实例并入 replay 协议（seed 字段直读写，零枚举）→ 复现面从「噪声流」扩到**基岩/顶板层**（条件=同区块访问序）。
- 不变限制（复现声明须带）：插花 `Math.random()<0.02`（第 8 不可复现源）+0320/0321 populate 无坐标种子（树位=访问序）→ **装饰腿不外推**；era 不落盘=复现是**重建**非读档。
- **与 §70「era 不做正向 seed 工程」不冲突**：该判决禁自造单根派生接线（行为修改）；本案=原根种子抓-注-还原（状态还原），语义不同。

**根数口径**（§70 追记二定谳，勿按「7」一刀切）：噪声根 0227/0313/0316=**6**、0320/0321/0325=**7**（第 7 枚=洞穴噪声随 0320 引入）；+CPG.rand 合计 **7/8 枚**；0227 另有 3 枚即造即弃死噪声勿数。HUD 行数按件实算。

**状态**=记账批待令（实现=HUD 多行腿+CPG.rand 并入 replay 协议腿+台架/活体复现双窗对榫；ops 注入协议随案二撤销项出局）。→ **§90 补账批执行（2026-12-06 用户令四点补账）**：案一已落地（见 §90 案一段）；**案二翻案撤腿（用户判决）**——实 jar 证伪「CPG.rand=常驻连续流根」前提：0313 CPG（`net.minecraft.a.a.e.e`，Random 持有类全 jar 扫描+`-c` 反汇编）provideChunk 内 `setSeed((int)(x+z*13871)→i2l)` 后 `nextInt(512)`×2=基岩/顶板**逐区块坐标重播种**，全类仅此一处消费无连续流→replay 写回内部态下一区块即被覆盖=**注入零效**（0316 同形）；0320/0321/0325=**双 Random 字段**（a=矿石每区块 setSeed+populate 尾流、b=基岩每区块 setSeed），「找类型为 Random 的字段」单数走链规则歧义不可实施；且 populate 尾流=装饰腿（本案自己排除面）。基岩/顶板层本就坐标决定=无需注入已确定复现，案二承诺的增量不存在。replay 协议不加 randState 键；HUD 行数定谳=噪声根 **6/7**（0227/0313/0316=6、0320/0321/0325=7，无 rand 行）；「根数口径」段 +CPG.rand=7/8 口径作废。0227 mapMode=未取证回退单行 Fetching... 形制维持。

## §87 /world 命令族 op 提案记账（2026-12-06，用户提案，依赖 T Chat 命令通道落地，批待令）

**用户三命令提案**（全部在 T Chat 命令通道落地之后新增）：

1. **`/world new <名称> [种子]`**：走一次原版创建世界流程并尝试注入种子。
   - 适用范围 0327+（原生 randSeed 字段直注面，L-64b 真源判决同轨）；
   - **0327~b1.2_02 名称只能 World1~World5**（原版载档面五槽限制）；
   - **0227~0325=单纯 `/world new`**（无名称/种子参数——era 散流无单根种子语义，世界不落盘）。
2. **`/world seed` 取代 `/seed`**：散流（0227~0325）可显示 **7 行噪声种子**（数据源与 §86 案一同轨=NoiseSeed.Captured.seeds[]+CPG.rand 直读；行数按件实算 6/7 枚口径勿按「7」一刀切，§86 根数口径段）。
3. **`/world change` 换世界**：
   - **0327~b1.2_02 同样只能 World1~World5**；
   - **b1.3+ 不存在的世界必须提示需 `/world new <名称>`**（change 只切已存在世界，不隐式创建）。

**落地前置**：T Chat 命令通道（游戏内聊天入口）→ 命令经 submit() 排队 tick 边界执行（写纪律 §8.4）；换世界/建世界=游戏线程内走原版路径（Minecraft.a(World,String) 载链/WorldLoader 五槽），世代计数 WORLD_SWITCHED 语义已备（capturedWorldGeneration，P1）。

**状态**=提案记账，批待令（通道落地后开实现批）。

## §88 L-65 HUD 链槽落地批：Infdev~Beta 35 件四槽入谱（2026-12-06）

**范围**（用户定案）：beta 十件（b1.0/b1.0_01/b1.0.2/b1.1-1/b1.1-2/b1.1_01/b1.1_02/b1.2/b1.2_01/b1.2_02）+ a1.2.3 带七件（a1.2.3/_01/_02/_04/_05/a1.2.4_01/a1.2.5）+ infdev 0327~0630 十八件 = 35 件。0624 已 PFSG 全钉 f/m/u/d 免检；早期 Infdev 0227~0325 免检（用户令）。原料 SHA1 全对榫（.attic/.betacraft versions 实名，0625/0630/0617 带日期后缀件与 .betacraft 混装坑已避开——0617-2 用 .betacraft inf-20100617-2.jar，.attic 同名 1531 件勿用）。

**钉链器**：`java\agent\tmp\hudB\HudNail.java`（ASM 全 jar 扫：Minecraft 字段→PLAYER?/FONT?/SET? 候选 + gui render 方法内 isKeyDown KEYDOWN 命中 + settings 布尔读清单；参数=gui 类取 hooks.HUD_RENDER 首段、pos 字母取 ops.posXF/Y/Z、mcInternal 取 RUN_TICK 首段——inf 早期 Minecraft 非 net/minecraft/client/Minecraft 而是 net/minecraft/client/d|f / at / aw）。

**判决表**（Minecraft 字段字母；beta/alpha 带字母跨代全同）：

| 带 | 件 | g | o | y | 门 |
|---|---|---|---|---|---|
| b1.0 | b1.0/_01/.2 | bs | mi | ha | F3（oa.a(FZII)V isKeyDown(61) 按住制） |
| b1.1 | b1.1-1/-2/_01/_02 | bs | mj | hb | F3（ob 同形） |
| b1.2 | b1.2/_01/_02 | bz | nh | hq | F3（pe 同形） |
| a1.2.3 | a1.2.3/_01/_02/_04 | bq | lq | gp | F3（nj 同形） |
| a1.2.3 尾 | a1.2.3_05/a1.2.4_01/a1.2.5 | bq | lr | gp | F3（nk 同形） |

→ 十七件四槽显式入谱 `hudPlayerF=g / hudFontF=o / hudSettingsF=y / hudDebugGateF="F3"`（回退 f/m/u/d 对本带全错，必须显式）。a1.2.3 带 hudXyzPaint=false 豁免键保留不动；beta 十件无此键勿加（§85 纪律）。

**infdev 带**（0327~0630 十八件，选项布尔切换制门）：
- 十五件（0327/0330/0413/0414/0415/0420/0607/0608/0611/0615/0617-2/0618/0625-1/0625-2/0627）**回退 f/m/u/d 证真**——HudNail 每件 PLAYER?=f、FONT?=m、SET?=u（bools=8/9 foreignWrites=5 形制全同），门=render 内唯一/版本列块布尔读 `settings.d`；0625+ 双布尔件 javap -c 定夺：`.d` 分支包 "Minecraft Infdev (" 版本字符串列=门，`.i` 分支读 thePlayer.a(F)F=鼠标悬停块非门。仅 provenance 尾注，JSON 零键改动。
- **0629 漂移**：at.l→ef（font）、at.r→iu（settings）——显式钉 `hudFontF=l / hudSettingsF=r`；player=f、gate=d 回退仍真。
- **0630-1/-2 漂移**：aw.g→dd / aw.o→ej / aw.y→ja——显式钉 `hudPlayerF=g / hudFontF=o / hudSettingsF=y`；gate=d 回退真（gl.a(FZII)V 双布尔读 ja.i/ja.d，.d=版本列门）。

**台架翻案**（run.ps1 62/62 全绿）：
- A2TableGapBetaFamilyTest：TEN 九行 ops 49→53；b1.0「hud* 键谱缺席」判决腿翻案=cap*/getWorldInfoM 缺席+链四槽实钉 g/o/y/F3 腿。
- A2Table1202Test：consumed 49→53（+hud 四件）。
- A2Table12FamilyTest：cx 七行 opsN 57→61；opsN==57 分支翻案==61=豁免键保留+链四槽实钉（原「四槽 null 不注入」作废）。
- A2Table0629Test：consumed +hudFontF/hudSettingsF 两件（42→44）。
- A2TableInfdevFamilyTest：新增 0630 链腿（g/o/y+gate 回退 null）。

**状态**=入谱+台架全绿；活体复验待令（候选 b1.1/b1.2_02/a1.2.3_05/inf-20100330）。§87 /world 提案段同页在案（批待令勿动）。

**活体抽验（2026-12-06 用户令，四件窗，launch-poc --version/--sha 路）**：
- b1.1-1：五钩 HOOKED（ob.a(FZII)V）→ WORLD_CREATED dd → `HUD_PAINT #1 pos=14.49,67.62,-143.38 agents=4`——F3 按住门+g/o/y 链实锤 ✓
- b1.2_02：五钩 HOOKED（pe）→ `HUD_PAINT #1 pos=-4.71,66.62,16.36 agents=2` ✓；用户观察=与原版 Beta 调试列重复遮挡（§85 挂账①逐代钉位在案，非本批新缺）
- a1.2.3_05：五钩 HOOKED（nk）→ `HUD_RENDER #N (xyz-injection-exempt)` 观测正常；javaagents 列表不绘=2026-11-18 用户判决 cx 带 XYZ 注入免做现状（onHud 顶部分支早退，链四槽仅入谱账）——判决内 PASS
- inf-20100330：四钩 HOOKED（net/minecraft/client/c/m.a(F)V）→ WORLD_CREATED a.a.f → `HUD_PAINT #1 pos=0.5,82.62,0.5 agents=4`——回退 f/m/u/d+P 键 showFPS 布尔门实锤 ✓
- 工装：`integrations/attic/launch-poc.cjs` 加 MCA_VERSION_ID/MCA_JAR_SHA1 环境变量覆盖（缺省 0327 三态纪律不变）；b1.1-1/inf-20100330 两件经入位闸门自 .betacraft 复制入位。

## §89 L-65 HUD 拆列表腿+逐带钉位批：≥a1.2.3 全带 51 件 hudPaintY0 入谱（2026-12-06）

**病灶**（用户实锤+活体旁证）：①b1.2_02 窗我方 XYZ@42 与原版调试列重叠+内容重复（§85 挂账①）；②a1.2.3 起 `hudXyzPaint=false` 顶部早退把 seed+javaagents 列表整腿挡死（a1.2.3_05 窗列表不显=判决内 PASS，但用户令拆）。

**范围=51 件**：cx 七（a1.2.3/_01/_02/_04/_05/a1.2.4_01/a1.2.5）+beta 十（b1.0~b1.2_02）+b1.3+ 三十四（b1.3×3/b1.4×3/b1.5×2/b1.6×7/b1.7×4/b1.8 带×5/b1.9-pre×6/rc×4）。a1.2.6=老 B5 锚无 runtime JSON=无 HUD 钩面，不入批。

**新键**：ops `hudPaintY0`（Integer）=我方绘制块起点像素 y（原版左列底+2）；null=42 旧形制（<a1.2.3 代 XYZ@42/seed@52/列表@62+ 行为逐像素不变）。

**钉位器**：`java\agent\tmp\hudB\HudYScan.java`（ASM core 线性常量栈模拟；抓 drawString 直调+gui 私有 `b(font,String,III)V` 包装两形；输出 DRAW x/y/s/hint）+`runall.ps1` 51 件批跑→`ys\*.txt` 原始账。

**带判决**（x=2 左列 y 常数集，全部 HudYScan 实扫）：
| 带 | 件数 | 左列 y 集 | 底 | y0 |
|---|---|---|---|---|
| a1.2.3~b1.1 | 11 | 2,12,22,32,64,72,80 | 80 | 92 |
| b1.2~b1.6 | 21 | +42 | 80 | 92 |
| b1.7 | 4 | +42,88（f: 行） | 88 | 100 |
| b1.8~rc | 15 | +42,88,104（Seed: 行） | 104 | 116 |

右列 Used/Allocated memory（x=width-len-2）不占左列；b1.2_02/b1.8.1 门分支 javap 全读实锤尾行后直 goto 无变量 y 续行。**全带 x:/y:/z: @64/72/80 灰线=原版自带坐标**→beta 十件补钉 `hudXyzPaint:false`（§88「beta 勿加此键」判决翻案：b1.2_02 活体重复遮挡实锤+字节码坐标行实锤）→豁免面=≥a1.2.3 全带，语义收窄=**只免我方 XYZ 行**，seed+列表照绘。

**Cache 行判决**（用户 wiki 令）：b1.5 javap 实锤 `ChunkCache:`（kb.c()）/`MultiplayerChunkCache:`（tp.c()）=调试字符串并入既有 fps/chunk 行（GuiIngame 经 Minecraft.m/n/p/o 调用面），**非新增行不改列底**；51 件 GuiIngame 零 "Cache" 直绘命中（tmp\hudB\ys\ 全量+jar 类级字符串扫描）。

**主码**：MCAHooks.onHud 顶部早退删→链/门全代解析；门关 log `HUD_RENDER #N (gate-closed)`（N==1||%200，hudPaints 计数沿用=活体判据换形）；门开块起点 y0=hudPaintY0。VersionTable 加 hudPaintY0 槽（Loader Integer 腿既有零改）。

**数据**：51 件 JSON 入谱（键序字母 hudFontF<hudPaintY0<hudPlayerF；beta hudXyzPaint 插 hudSettingsF 后）+provenance [sec.89] 尾注。纪律坑：**MiniJson.parseFile 单串≤4096**——b1.9-pre6 注后 provenance=4099 越闸整件作废（B5Loader 113≠114 响亮暴露），注记缩形 [sec.89] 短版过闸=「provenance 补记勿超长」旧训再实锤。

**台架翻案**（run.ps1 62/62 全绿）：
- `same()` 归一腿 14+2 件：测试侧 A2TableTest.pv 数字=**Double** vs 表 Integer（17/18 Family 裸 equals 补 same()）。
- ops 键数 +1/+2 十五件：1202=53→55、173=70→71、181=96→97、18Pre1=98→99、12Family cx 61→62、1501=69→70、1401=62→63、16=69→70、16Family=69→70、Rc=98→99、19Pre OPS_EXP +1、19pre2=111→112、GapBeta TEN beta 行 53→55+b1.3/1.4/1.5 行各 +1。
- InjectSmoke 六件（173/181/1501/1401/16/19pre2）豁免腿翻案：假 Minecraft 补链三字段（=各件 JSON 实钉字母 h/q/z、i/q/z、h/p/y+门 B/E/A）+pos/font/settings 合成形件；断言「injection-exempt 链不触」→「链解析+gate-closed 观测、零绘制零降级」。
- 留账：InjectSmoke1202 假件链未补形（HUD_HOOK_DISABLED 优雅腿仍绿=假件滞后非表错，活体 g/o/y 链 §88 已实锤）。

**状态**=入谱+台架全绿+活体四窗全过（§89c）。

**§89b 种子行豁免微批**（同日用户判决「b1.8-pre1 开始不用加种子行，我之前说过」）：HudYScan 复核 b1.8~rc 15 件原版门列自带 `Seed:`@104（b1.8-pre1-1/-2/pre2/rc1 复测 DRAW hint=Seed: 命中）=我方 seed 行整带重复→新 ops 键 `hudSeedPaint:false`（Boolean，字母序插 hudPlayerF 与 hudSettingsF 之间）15 件入谱；onHud 门开跳 seed 行，javaagents 头行直接落 y0=116。[L-64b] Fetching... 占位语义仅存 <b1.8-pre1 带（原版无 Seed 行=增量信息）。台架六件键数 +1（181=97→98、19pre2=112→113、18Family bc 97→98、19Pre OPS_EXP 五行各 +1、Rc=99→100、18Pre1=99→100），run.ps1 62/62 复绿。纪律再实锤：**b1.9-pre6 provenance 短注后余量仅 31 字符**（4065/4096），该件后续补记须先删注。

**§89c 活体抽验批**（2026-12-06 四窗全过）：b1.2_02（551be326）/a1.2.3_05（cce27596）/b1.8.1（6b562463）/b1.9-pre6（f0983e65），launch-poc 工装+MCA_VERSION_ID/MCA_JAR_SHA1 覆盖。装载侧证据：四窗 `HUD_RENDER #N (gate-closed)` 稳出、零 `HUD_HOOK_DISABLED`（a1.2.3_05=cx 链 g/o/y 钉值首次实跑通过）、零旧串 `xyz-injection-exempt`、零 HUD_BROKEN；b1.9-pre6 `HOOKED json:b1.9-pre6:RUN_TICK`=BY_ID 命中自家锚表（短注件装载验证过）。用户屏检判决=四窗列表全可见、b1.2_02/a1.2.3_05 列表落原版列下方不重叠、b1.8.1/b1.9-pre6 无我方 seed 行头行贴 116——**全通过**。取证修正：四窗 `HUD_PAINT` 行=0，根因=hudPaints 与 gate-closed 观测共用计数，门开时早已越过 ==1/==120 打印点=取证行被节流吞（诊断面非功能面）；onHud 门开腿改独立 `hudPaintsOpen` 计数（==1/==120 打印），jar 重建+台架 62/62 复绿。§89 状态改=入谱+台架全绿+活体四窗全过。

## §90 补账批：dv 疑点定谳+0325 转正盖章（2026-12-06，用户令「按 4 点继续补，暂不收口」之②③）

**②cw 代 itemClassG=dv 疑点=虚惊撤销**（§84 附带发现追记定谳，正文在彼段）：实 jar a1.2.2-1624（SHA1 7d9d85ea 对榫）+1938 双件直 javap——`dv`=根类（无 extends）+`public static dv[] c` 注册表数组+`static dv d..m` 单例群+`protected static Random b`=标准 Item 形制；旁证=ItemStack `fn(dv)`/`fn(dv,int)` 构造+`public dv a()`。原「dv extends gx extends lk」观察不成立（gx=byte[] 声效类、lk extends jo=特征生成器，与 dv 无继承边；根因=本 jar 类在 **jar 根**非 net.minecraft 包，带包路径 javap=找不到类后误读）。JSON 零改动。**纪律入册：alpha 带 javap 取证必须用无包名类路径（`javap -cp jar dv`），0618 系 `net.minecraft.*` 包路径经验不可外推。**

**③0325 转正盖章**：`inf-20100325.json` status `fingerprint`→`live`+provenance 短注。依据=活测面 §57/§58 双证+§69 六版持久化矩阵+GUI_LOAD_OK 闭环早已齐，status 零运行时/台架消费者（GuardTest 只闸件数与 id 清单）=纯元数据盖章。0330 复核=JSON 已 `live`（§69 遗留行「0330 转正挂账」=陈旧账，划销）。在册账更新（§85 段）：live 63→**64**、fingerprint 特例 1→**0**、draft 50 维持（后续=draft 活体窗，待用户令）。台架 62/62 复跑绿。

**①§86 两案执行批**（同日，实现=子代理+主窗复核）：
- **案一 HUD 多行 seed 已落地**：WorldOps 新增 `seedRows(world)`（游戏线程一次性 capture→行数组；providerF 未钉/形状不符=null 回退信号）+`formatSeedRows` 纯函数；**行形制用户定稿（2026-12-06 活窗首跑纠偏两轮）**=`seed` 头行+次行起**裸数值**（无符号 48bit，零标签——「翻译是 LegacyMCLocalization 的事」），且**只列噪声构造器根 6/7 枚**（首跑 0325 窗 `SEED_ROWS 58 rows`=streams 全量太长→Captured 增 `roots[]`=各数组首元素，era 拓扑每 Octaves 根独立 new Random，数组首 Perlin 还原种子即根构造期等价；streams 全量账恒在 saveexport 腿不变）；MCAHooks onTick 加 `seedRowsCache`（noiseSeedLeg 门、每 capturedWorld 实例一次不逐 tick 重试=免 0227 重跑 2²² 枚举）、onHud seed 带双路（命中=头行+裸数值根行、javaagents 顺次下移；null=旧单行 Fetching... 逐字不变）；非 era 件行为零变化。NoiseSeedTest 扩行面腿（null/空回退、48bit 掩码、roots 6<streams 35 对榫+回读恒等），台架 62/62 全绿，jar 重建 117 json。
- **案二翻案撤腿**（判决与证据见 §86 段追记；CPG.rand 走链探针=java\agent\tmp\cpg_probe.ps1+0313 反汇编复核坐实 `imul→i2l→setSeed`）。
- 活体窗：era 件 HUD 多行上屏待用户目检（0325=7 行主验窗；0227 回退单行=可选副窗）。
