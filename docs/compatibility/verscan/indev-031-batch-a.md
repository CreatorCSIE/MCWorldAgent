# Indev 0.31 战役批4a — 原始 13 件静态取证（2026-12-12）

范围=索引行原始件 13（in-20091223-1459 / in-20091231-2255 / in-20100104-2258 / in-20100110 / in-20100124-2310 / in-20100125 / in-20100128-2304 / in-20100129-1452 / in-20100130 / in-20100131-2244 / in-20100201-0025 / in-20100201-2227 / in-20100202）。高仿 30 件另批。

方法=本地 jar SHA1 对榫索引（13/13 全值钉见 §2）→ javap -p -s 全量转储（%TEMP%\mcaut\batch4a\<id>\javap-all.txt，0 错误）→ F1 编译矩阵（tmp\batch4a\matrix.txt，逐件独立）→ 留白槽定向 javap -c 人工终审（tmp\batch4a\canalyze-out2.txt + probe3-10 + javap-fullc.txt 全 jar 调用腿扫描）。tiny 对榫=姊妹仓 13 棵全有 client.tiny，1459/0110/0128-0130 逐槽全对；0124/0131/0201×2/0202 tiny 漂移实锤（stale 内部类/MD3 包 jar 已删），一律以本 jar javap 为终表源（戒律 2.2-6）。

## 0. 带系判定（三带，逐件独立终审，无借表）

| 维度 | Band A（1223×2） | Band B（0104/0110） | Band C（0124~0202 九件） |
|---|---|---|---|
| World | a.a.a | a.b.e | a.a.f |
| getBlock | b(III)I | 0104=b / 0110=c（字母漂移件证） | c(III)I |
| setBlock | b(IIII)Z | b(IIII)Z | b(IIII)Z（a(IIII)Z=silent 清数据位） |
| getMeta | 无（无元数据面） | 无 | f(III)B ✓ |
| Entity | a.b.c | a.a.c | a.b.c |
| pos/mot/yaw/pitch | q/r,s t/u/v w x | f/g,h i/j,k l（无 pitch 语义） | g/h,i j/k,l m n |
| playerF | n | 0104=n / 0110=q | w |
| EntityMap | a.a.d（World.i，平表 g） | a.b.f（World.o，平表 e） | a.a.g（World.p，平表 e） |
| LevelLoader/TE | 无 | 无 | a.a.a / a.a.a.a.a（teGet k、teAdd a） |
| ItemStack | 1459 无 / 1231=a.b.b.c | 0104=a.a.b.a / 0110=a.d.d | a.d.e→a.c.h(0128)→a.c.i(0130) |
| Minecraft/runTick | client.e / d()V private | client.d / d()V private | client.d / f()V（0124-0129 protected→0130+ public） |
| GuiIngame | 1459=client.d.d / 1231 无 | 无 | m/m/q/q/n/l/l/l + 0202=client.c.l |
| mobs | 无实体子类 | 无实体子类 | 泛型 Mob（a.b.d 具体类）+Arrow+Item+TNT；0202 起具名四 mob |

MD5 分组（tmp\batch4a\md5groups.txt）：相邻版主类大面积重排（0124↔0125 diff=28、0131↔0201-0025 diff=29）=无同形捷径，13 件逐件独立钉表成立。

## 1. 留白槽人工判决（F1 空白/存疑 → javap -c 消费腿）

- **spawnEntityM=a / setEntityDeadM=b（13/13）**：World.a(LEntity;)V=加法腿（Band C 实测 invoke EntityMap.a + Entity.setLevel；Band A/B 直接 EntityMapSlot 插格）；World.b(LEntity;)V=摘除腿（EntityMap.b）。
- **setMetaSilentM：Band C 无公开 nibble 写面（九件一致）**——World e:[B（元数据数组）逐坐标写=private b(IIIIII)V；公开 (IIII) 四方法全落他职（c=light6、e=破坏粒子 a.a.d、f=random.fizz 音效、g=空桩）。setmeta 对 0.31 期=UNSUPPORTED/不存在（公开写面到 Band I f(IIII)V 才出现，批3已钉）。Band A/B 无元数据概念同判不存在。
- **healthF：NBT「Health」→getfield 配对为金标准**：U（0124-0130）/ V（0131-0202）。F1 MEDIUM U(0124-0130)/V(0131+) 采纳；EntityLiving ctor 双 20 初始化（R=air 族、U/V=health）系干扰，已排除。Band A/B 无 NBT 腿且 hurt 无直写面→不钉（未确认）。
- **randSeedF：13 件全不钉——§106② 判决维持（不改判）**：全 jar 字节面「RandomSeed」零命中；LevelLoader 存盘键实测=Map/About/Entities/Width/Length/Height/Spawn/Author/Name/CreatedOn/CloudColor/SkyColor/FogColor/SkyBrightness/CloudHeight/SurroundingGroundHeight/WaterHeight/WaterType/Blocks/Data/TileEntities/Pos/Chest/MinecraftLevel/Environment——无 RandomSeed/Time/TimeOfDay/Difficulty。World.h:J=**CreatedOn 创建时间**（ldc 配对实测，与 Band I 0206 h=createTime 同形）。F1 randSeed=h:J HIGH=CreatedOn 误绑假阳，剔除。
- **worldTimeF/difficultyF：13 件全不钉（不存在级）**：无 Time/TimeOfDay/Difficulty NBT；Band C World 无第二 long 字段；SkyBrightness/SkyColor 静态天光键=早期 Indev 无昼夜循环面证。
- **0104/0110 runTick=d()V（F1 MEDIUM a()V 剔除改判）**：a()V=19 行设置腿；d()V=498 行（World.b()V tick+渲染+玩家腿），run() 主循环 invokespecial d:()V 实测（javap-fullc 全 jar 扫描）。RUN_TICK 钩 access=2。
- **yawF/pitchF（1459/1231）**：全 jar putfield 扫描实测 Entity.w=随机 360 出生朝向+鼠标腿、x=俯仰三写钳位（>90/<-90 双钳）→ w/x 钉死（F1 MEDIUM 转人工确认）。0104/0110：pitch 无语义（setPosRot a(FFFFF)V 实测第 5 参弃写、m 恒 fconst_0）→ pitchF 不钉；yawF=l ✓（fload 4 腿）。
- **setPosRotM**：1459/1231 a(FFF)V=仅位置（运行时 desc 三分支不支持）→ 不钉；0104/0110/Band C a(FFFFF)V ✓ 钉+desc (FFFFF)V。
- **entitySetDeadM（isDead t:Z 写方法）**：g()V（0124-0129）/ h()V（0130）/ i()V（0131+）。
- **entityMapEntitiesF**：Band C=EntityMap.a.a.g.e 平表（World.a(Class)I 计数腿+LevelLoader 装载腿实测）；1459/1231=a.a.d.g；0104/0110=a.b.f.e（World 计数/迭代腿实测）。
- **isDmgF 断代=0131**：ItemStack NBT 腿实测 0124-0130 仅 id/Count 双键（字段 b 无 NBT 面=语义未确认不钉）；0131+ 三键 id/Count/Damage → isDmgF=d（0131/0201×2/0202）。
- **mobs 白名单**：1459~0201 无具名 mob（EntityLiving a.b.d 具体类 c()String="Mob"，MobSpawner 生成泛型 Mob；clsldc 实测）→ mobs={mob,tnt}；0202 纹理串实测 a.b.a.a=spider/a.b.a.b=skeleton/a.b.a.c=creeper/a.b.a.d=zombie（c()String 仍「Mob」，纹理定名注记）→ mobs={mob,tnt,spider,skeleton,creeper,zombie}；Band A/B 无 EntityItem/TNT（PrimedTnt 串零命中）→ mobs=∅（spawn UNSUPPORTED=无实体面）。
- **playSoundM=a（Band C）**：World.a(FFF,Ljava/lang/String;,FF)V 实测（运行时 float 兜底腿，同名单例 a(Entity,String,FF)/a(String,6F) 由参数表精确择法无歧义）；Band A/B World 无声学面→不钉。
- **widthF/heightF=v/w（Band C）**：Entity.a(FF)V→putfield v,w 实测；Band A/B a(FF)V 写面凌乱（F,b/F,u/u,v）不钉。
- **hudFontF/hudSettingsF/hudDebugGateF：13 件全不钉**：Band C GuiIngame 文本腿未确认（client.a.i 无 drawString 面、a.c.c=粒子类）；indev 无 F3 坐标面。HUD_RENDER 钩保留（热键栏渲染腿 a(F)V public final 实测）。
- **entityListM/getLightM/livingTextureF/explodeM(Band A/B)/entityTypeM(Band A/B)/teGet·teAdd·chest(Band A/B)/loader(Band A/B)/playerLoaderClassG(Band A/B)**：不钉（不存在或 F1 无候选，四因注记入各件 provenance）。
- **explodeM=a（Band C）**：World.a(Lnet/minecraft/a/b/c;,FFFF)V HIGH 采纳（签名形制=Classic 遗风，与 Band I 差异注记）。
- **entityTypeM=c（Band C）**：Entity.c()String 声明腿 HIGH 采纳；Band A/B 无该方法（TNT/Item 亦无）不钉。
- **levelGenRandF/noiseSeedLeg**：Band C=i/true；0104=e、0110=i（GEN a(String,III)→World 腿实测 public final 17）；1459/1231 生成器无 a(String,III)→World 形制（世界直建+填充器）→ GEN_SEED 钩与 randF 不钉。
- **mcSetLevelM**：Band C=a（public final 17，LOAD_WORLD 钩 access=17）；Band A/B setLevel=private a(World)V——LOAD_WORLD 钩保留（ENTRY 织入与访问性无关，access=2），mcSetLevelM 不钉（字段语义=load 重绑公开路，Band A/B 无 load op 面）。

## 2. SHA1 全值钉（本地实算=索引行对榫，入表绑定）

| 版本 | SHA1 |
|---|---|
| in-20091223-1459 | 94ee2e7aa7d093fa8dfc684baa8bd8afe002580f |
| in-20091231-2255 | 3161652a6835c61817fda6fe13245c57528ed418 |
| in-20100104-2258 | 38958105bfe0f7064b3c4996905cb6978d4d4b0b |
| in-20100110 | a0b58472ebf12f7e562b09b8a51dcb4cacc57005 |
| in-20100124-2310 | 2cd03bcfc26c95bcf31b5d5e1d4dda7dc071ca6a |
| in-20100125 | baf0c7b1e231f0984e1c35e27f38eea2743f8ee2 |
| in-20100128-2304 | 3f2418f906d438b26ae6c9dbbadf3942f5845504 |
| in-20100129-1452 | 03b858d31c090b629f406aa1d548ac7b25341f02 |
| in-20100130 | c871e820d5356b88b3ad854789162f8b9227c80c |
| in-20100131-2244 | 3522a5de5641e90199b835e02f05aa0fb3d0ef5d |
| in-20100201-0025 | 1f2ca31fc761207bcabc07f0cf4b725a9a3286e4 |
| in-20100201-2227 | 38d4df5132077ac60f0bdf67564f5fff4ee309e2 |
| in-20100202 | b2abb22e001abf01ca7555ced5d6024350955d70 |

案卷对榫：0124/0130/0131/0201×2/0202 六件在姊妹仓 minecraft-anti-piracy-analysis.md L392-396 直对榫；余 7 件=三点组留档（tmp\batch4a\idpin-verdict.md）。

## 3. 能力面三态汇总（静态判定，活体窗另批）

- 13/13 可转正：getblock/setblock（Band C 含 getMeta 读面）、tp（pos 直写+setPosRot Band C/0104/0110）、spawnEntity/kill 腿、世界捕获（LOAD_WORLD）。
- 0124+ 九件：TE/箱子面（teGet k/teAdd a/chest a.a.a.a.b stacks a/displayGuiChest a）、存盘面（loaderSave a + SAVE_WORLD 钩）、GEN_SEED 钩+levelGenRandF、explode、playSound、entityType、health U/V、iframes K。
- 全 13 件 UNSUPPORTED：setmeta（Band C 无公开写面/Band A/B 无元数据）、settime（无时间面）、seed 持久化读（无 RandomSeed 键）、difficulty（无面）、F3 HUD 文本面（未确认）。
- Band A/B 额外 UNSUPPORTED：存盘/TE/inventory 完整面（1459 连 ItemStack 类都无）、explode、entityType、spawn mobs（无实体子类）、0104/0110 无 HUD 面。
- 1459 特有：InventoryPlayer=client.a.a int[]×3 形态（非 ItemStack）→ 物品面整体不钉。

## 4. 入表与台架

registry 13 件（status=fingerprint，批4a 窗未跑；provenance 含逐件判决摘要）；GuardTest/B5LoaderTest 计数门 148→161+id 清单同步；A2TableIndev031Test 断代槽矩阵+负腿（Band C setMetaSilentM null / Band A/B loaderSaveM null / 1459 itemStackClassG null / randSeedF 全 null / worldTimeF 全 null / isDmgF 断代 / health U→V / setDead g→h→i / runTick 钩 access 逐版）。

## 5. 余账

- 活体窗批：13 件 RUN_TICK 耐受（0113/0114 无存盘窗先例警戒——本批 Band A/B 恰为无存盘形制，活体窗必测 LOAD_WORLD 捕获+重启耐受）。
- 高仿 30 件（nasko 重建带）另批。
- 0106-2158/0129-2332 落名裁决（索引三点组）。
- 0202 具名 mob 的 spawn 语义窗（c()String 全「Mob」——spawnmob 后实体名不可辨，注记）。

## 6. 批4b 活体窗勘误（2026-12-12，账本 §115；前向修正本卷 §0/§1 静态判决）

- **HUD_RENDER 织入模式 ENTRY→EXIT（10 件改钉）**：1459 窗实锤运行时 `IllegalStateException: unknown entry hook hud-render`——Transformers ENTRY switch 无 HUD_RENDER 案（EXIT 分支 default=onHud，批3 先例全 EXIT）。a(F)V 尾注入等价，模式改钉不改取证事实。
- **GEN_SEED expectedHits 3→1（11 件改钉）**：静态计数取自全 jar `(String,III)` 描述符命中（=3 类），运行时按钩类逐类计数——LevelGenerator 本体仅 1 腿（另二=a.b.b.a/client.b.i×2 他类）。0104 窗 `hits=1 expected=3` 实锤。
- **Band B worldEntityMapF 改钉**：0104=World.**i**、0110=World.**j**（本卷 §0「World.o」判错——0104/0110 World.o=Boolean 他职；entitylist 窗 `NoSuchFieldException: e on java.lang.Boolean` 实锤）。EntityMap 平表 e 维持（0104c 窗复核）。
- **「Band A/B 无实体子类」判决推翻（§0 表 mobs 行）**：1459 entitylist 平表 N=158 全 SimpleName「d」（net.minecraft.a.b.d 具体类+大量自然生成）；1231 平表见 a/c/d 三类。mobs 白名单维持不钉（类语义未终审=留档不强钉，戒律 2.2-10），但「无实体子类」定性作废。
- **Band A tp/setlook=同刻镜像、跨 tick 回弹**（1459/1231 窗 n01→n03 实锤；Band B setPosRot a(FFFFF)V 腿 tp 持久）——Classic 遗风 Minecraft 侧 double 权威形制，op 语义注记 transient，表槽不改。
- **Band C RUN_TICK access 改钉 2（九件全 private）**：本卷 §0「0124-0129 protected→0130+ public」判错——本地 javap 九件 client.d.f()V 全 private（0x2），registry 原钉 4/1 系该误读入表；0124 窗运行时 `access mismatch flags != 0x4` 实锤。台架 rtAccess 九处同步。
- **fill changed=真实差值**（0110 窗 changed=18：区域底层天然石免写）非缺陷，窗账注记。
- **0124+ 沙砾重力活体实锤**：0124 窗 replace 1→12 的 27 砂块在存盘前 ~82 tick 内整体下落（存盘 NBT 扫描=27 格 12 团聚于 y-2 层，填充盒清空）=0.31 0124 起 gravity block 物理维；持久化标记腿改用 id=16（木板，无物理）。

## 7. GateFix 批勘误与补账（2026-12-13，账本 §121；前向修正 §117 案卷句+本卷闸门面补全）

- **「in-20100201-0025 唯一无闸（0124→0209 带内）」句推翻**：0125 终审=**亦无闸**（setLevel 体 hand=0 url=0，offset 0-2 原生无条件 `ALOAD_0;ALOAD_1;PUTFIELD d`——真无闸特例非异形态）。无闸带修正=**0124→0125 连续两件+0201-0025**，即 0124/0125/0025 三件（0128 起双闸复现）。本卷 §4 SHA1 表两件（0125=baf0c7b1/0025=1f2ca31f）不受影响。
- **GateFix 批 24 件闸判**（本卷在册 7 件=0124-2310/0128-2304/0129-1452/0130/0131-2244/0201-2227/0202；余件账在各所属卷）：逐件 javap 独立终审（tmp\gatefix\，禁借表）——`mcWorldF="d"` 全带（client/d 内 World 类型字段唯一实扫）；`setLevel="a(LWorld;)V"` access 17；World 类随件 a.a.f（0124~0202 带）/a.a.g（0212~0223 带）。registry 已回写 `WORLD_GATE_BYPASS=PREFIX_INSTALL` 钩+ops.mcWorldF（账本 §121③）。
- **活体三锚窗**（裸环境=零 BC 代理+零 legacyfix）：0130（弹窗型）/0131-2244（broke 型）/0213（反弹型）三窗全 PASS——`GATEFIX-SELFCHECK theWorld@d` 装填实证+进界+ops 全腿+save 落盘；TCP 零 >3s 断流=握手快速失败无可感延迟（第二刀不议）。0125/0025 无闸件不在表范围（无需旁路）。
