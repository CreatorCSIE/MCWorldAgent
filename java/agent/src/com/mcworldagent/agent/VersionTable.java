package com.mcworldagent.agent;

import java.util.HashMap;
import java.util.Map;

/**
 * 版本兼容契约表（案卷 version-expansion-pilot §8 + 审议 A1 判决）。
 * 一个具体 JAR 一张表：混淆实名/描述符面名/游戏 id 常量全部数据化于此，
 * WorldOps 只消费表值（A1 迁移批=零行为变化）。
 * 取证注释随值迁移在 VersionRegistry（0327=L-65 起运行时 JSON 件）。
 * 戒律 15：G1 Classic 是结构差异非换名差异——方法缺失/签名差异/语义差异三档
 * 建模待 A2 有第二版实测时引入（戒律 10：不做无第二用例的抽象），本类字段
 * 为 null 即"缺失"预留表达位，A1 不使用。
 */
public final class VersionTable {

    /** 版本身份（与锚库 JSON versionId 对榫）。 */
    public String versionId;
    /** 混淆世代：G1=Classic 半可读 / G2=包路径混淆 / G3=扁平散件。 */
    public String family;
    /** 原始 jar SHA1（戒律 14 索引圭臬；VersionResolver 对榫用，与锚库 JSON jarSha1 同源）。 */
    public String jarSha1;

    // World 写读面
    public String setBlockM;        // setBlockWithNotify (IIII)Z
    public String getBlockM;        // getBlockId (III)I
    public String saveWorldM;
    public Boolean saveNullArgOk; // 单参进度类档 saveWorld 裸传 null 的守卫验证态：
                                  // FALSE=未取证响亮拒绝（pre3 最小转正专例，2026-11-28
                                  // save 腿 NPE 缺陷二修复）；null/TRUE=沿用既有已验代       // saveWorld（0327 (Z)V / 0618 ()V——签名漂移见 desc 字段）
    /** saveWorld 描述符（档位二·签名差异，A2；null=按 0327 (Z)V 处理）。 */
    public String saveWorldDesc;
    public String worldTimeF;       // public long worldTime（NBT "Time"）
    public String randSeedF;        // private long randSeed（NBT "RandomSeed"）
    public String spawnXF;
    public String spawnYF;
    public String spawnZF;
    /** b1.7.3 结构断代（verscan/b1.7.3.md §2）：World(fd) 不再持 time/seed/spawn 字段——
     *  本槽=WorldInfo 取用器方法名（fd.x()Lei public，零参）。非 null 时上五槽
     *  （worldTimeF/randSeedF/spawnXF/Y/Z）在 x() 返回类型上解析（ei 字段面全 private
     *  javap 实锤——getDeclaredField+setAccessible，WorldOps resolve WorldInfo 分支）；
     *  null=字段在 World 本体（0327..b1.2_02 现形态，零行为变化）。 */
    public String getWorldInfoM;

    // 玩家/实体定位面（Entity 基类）
    public String playerF;          // World.c=活体玩家
    /** 档位三（a1.1.2_01）：World 无玩家直字段——playerEntities 列表字段名（op 取 get(0) 回退）。 */
    public String playerListF;
    /** Entity 基类名（仅 playerF==null 时消费：tp/entity 面经此解析；null=走 playerF.getType() 推导）。 */
    public String entityClassG;
    public String setPosRotM;       // setPositionAndRotation（0327 (DDDFF)V / 0618 a(DDD)V——见 desc 字段）
    /** setPosRot 描述符（档位二·签名差异，A2；null=按 0327 (DDDFF)V 处理）。 */
    public String setPosRotDesc;
    public String posXF, posYF, posZF;
    public String motXF, motYF, motZF;
    public String yawF, pitchF;
    public String healthF;          // EntityLiving.W=Health
    public String iframesF;         // Entity.K=heartsLife
    // [L-48k] NEW_CTOR 复活件手置面（账本 §50）：Entity.width/height 字段字母
    // （0227/0313/0316 javap 恒 v/w——叶构造器被剥后合成构造器只调 super，
    // 叶类 width/height 赋值丢失，spawn 腿按表补置）。null=未钉=不手置。
    public String widthF;
    public String heightF;

    // HUD 次级链面（MCAHooks.onHud 反射链字母表化，2026-11-17 清 173/181 欠账；
    // null=0327 形态 f/m/u/d——0327/0618 门=showFPS P 键调试列；Beta 独立调试列
    // 已并入 F3（姊妹仓 b1.7.3/b1.8.1 树 GuiIngame 实钉），门=showDebugInfo：
    // javap 实锤 173 MC h/q/z+kv.B、181 MC h/q/z+fv.E；drawStringWithShadow
    // a(String,III)V 全代同字母不入表）
    public String hudPlayerF;       // Minecraft.thePlayer
    public String hudFontF;         // Minecraft.fontRenderer
    public String hudSettingsF;     // Minecraft.gameSettings
    public String hudDebugGateF;    // GameSettings 调试显示布尔门；[§85]="F3" 哨兵=
                                    // 按住制门（a1.1.1~b1.2 带原版直读 Keyboard.isKeyDown(61)
                                    // 无布尔可钉，agent 反射轮询同键；按住 F3 是 a1.1.1 加入，
                                    // F3 切换制=b1.3+ showDebugInfo）
    public Boolean hudXyzPaint;     // null=绘制（<a1.2.3：0327/0618 原版无坐标面）；
                                    // false=只免我方 XYZ 行（§5.1 边界线+§89 拆列表腿翻案：
                                    // 原版 F3 列自带 x:/y:/z:，重复行废除；seed/javaagents
                                    // 列表照常绘，起点钉 hudPaintY0 避开原版列高度）
    // [§89 HUD 钉位批] 我方绘制块起点像素 y（原版调试列底+2，javap GuiIngame 逐带实锤）：
    // 92=a1.2.3~b1.6 带（左列尾 y=80 z: 行）、100=b1.7 带（+f: 行 y=88）、
    // 116=b1.8~1.0.0-rc 带（+Seed: 行 y=104；ChunkCache 系并入既有行不改尾高）。
    // null=42（<a1.2.3 代原形制：XYZ@42/seed@52/列表@62+）。
    public Integer hudPaintY0;
    // [§89b 用户判决] false=b1.8-pre1 起我方 seed 行废除（原版调试列自带 Seed: 行
    // y=104，HudYScan 15 件 javap 实锤=重复信息）；null=绘制（<b1.8-pre1 代原版无
    // Seed 行，我方 seed=增量信息，[L-64b] Fetching... 占位语义保留）。
    public Boolean hudSeedPaint;

    // 物品栏面
    public String invF;             // EntityHuman.b（InventoryPlayer）
    public String invMainF;         // ItemStack[36]
    public String invArmorF;        // ItemStack[4]
    public String invCurF;          // 当前快捷槽
    public String isCountF, isIdF, isDmgF; // ItemStack 三字段
    public String addStackM;        // addStack (ItemStack)Z
    public String itemClassG;       // Item 注册表类（按 id 索引）
    public String blockClassG;      // Block 类（static Block[] blocksList 宿主；place
                                    // 未注册 ID 守卫，2026-11-28 13 代取证批。⚠️ beta
                                    // Item/Block 为兄弟类，不可从 itemClassG 导出——
                                    // 首版守卫死代码根因，锅腿二次崩溃实锤）
    public String itemsF;           // public static Item[] 字段
    public String itemEntityG;      // EntityItem 类名

    // 实体/世界事件面
    public String explodeM;         // createExplosion (Entity,DDDF)V
    public String spawnEntityM;     // spawnEntityInWorld (Entity)V
    public String setEntityDeadM;   // setEntityDead (Entity)V（0327 为 static）
    public String entityListM;      // getLoadedEntityList ()List
    public String entityTypeM;      // getEntityType ()String（per-instance，查表面 miss 时的 fallback）
    public String entityListClassG; // EntityList 静态查表类（实体→注册名，主命名面）
    public String entityListLookupM;// EntityList 静态 a(Entity)String（未注册实体返 null→entityTypeM fallback）
    public String playSoundM;       // playSoundEffect (DDD,String,F,F)V

    // [L-38] 0321 Session Conflict 屏蔽模块两面（仅 0321 钉，其余件 null=模块不挂）：
    // sessionLeaseF=Minecraft static long 租约截止（E）、sessionTicksF=实例 int
    // ticksRan（K）；SESSION_PING 钩 ENTRY 注入 E=ticksRan 本地续租。
    public String sessionLeaseF;
    public String sessionTicksF;

    // 方块 meta/光面
    public String getMetaM;         // getBlockMetadata (III)I
    public String setMetaSilentM;   // setBlockMetadata 静默写 (IIII)V
    public String light6M;          // 光照 6 邻更新 (IIII)V
    public String getLightM;        // getBrightness (III)I
    public String observersF;       // World 渲染观察者 List
    public String difficultyF;      // difficultySetting int
    public String scatterClassG;    // 椭球矿石散布器类

    // 生物群系面（a1.2.0 首版，verscan/a1.2.0_02.md §8 读回链三锚：World.getWcm()LWcm;
    // →Wcm.biomeAt(II)LBiome;→Biome.name public String；beta 前版本（0327/0618/0629/
    // a1.1.2_01）=null——getbiome 入口 require 响亮 UNSUPPORTED：这些版本无 biome 面，
    // 非指纹欠账）
    public String biomeWcmM;        // World.getWorldChunkManager 名（无参唯一）
    public String biomeAtM;         // WCM 坐标→biome 名（(II) 双 int 参唯一重载）
    public String biomeNameF;       // Biome 名 public String 字段（子类继承可达）

    // tileentity 面
    public String teGetM;           // getBlockTileEntity (III)ITE
    public String invSizeM, invGetM, invSetM; // IInventory 三方法
    public String teBurnF, teCookF; // TileEntityFurnace Burn/Cook

    // 游戏 id 常量（版本相关：Classic 无 metadata 面即落此表达；
    // A2 档位一：Integer null=未钉，op 入口判 null→UnsupportedOp）
    public Integer idCrops;
    public Integer idSapling;
    public Integer cropsRipeMeta;

    // [L-42] 光照冻结写闸上限（姊妹仓光照冻结案 §0：0313/0316 于 y=127 方块 ID 变更
    // →Block 光对虚拟层（y≥128 读恒 15/写被钳位）永真失配→无限再入队
    // →updatingLighting（主循环第一句）永不退出=无异常永挂；0320 双闸修复、
    // 0321/0325 守势维持、0227 无光照=无链）。Integer null=不闸（其余版本零行为
    // 变化）；消费点=WorldOps.setBlock 单刀（place/dig/fill/replace 全汇流）。
    public Integer writeYMax;

    // B 档外挂 save 面（L-46，era 六件 0227~0325 专用；账本 §39 钉表=逐件 javap 双证）。
    // 游戏内 save 链零（IChunkProvider 无 saveChunks、Chunk 无 NBT 腿），本面只做
    // 内存导出（op=saveexport），落盘=storage 侧 SaveAssemble 离线组装 0327 格式。
    // 非 era 件全槽 null=saveexport 响亮 UNSUPPORTED。
    public String providerF;        // World 持 provider 字段（0227=k、0313/0316/0320/0321=q、0325=u）
    public String chunkArrayF;      // provider 实现 Chunk[1024] 环数组字段（era 0313+=b；0227 null）
    public String chunkMapF;        // provider Map<ChunkPosition,Chunk> 字段（0227=h；0313+ null）
    public String chunkBlocksF;     // Chunk blocks byte[32768]（0227=a、0313=a、0316+=b）
    public String chunkDataF;       // Chunk data NibbleArray（0313=c、0316+=d；0227 null）
    public String chunkSkyF;        // Chunk skyLight NibbleArray（0313=d、0316+=e）
    public String chunkBlockLightF; // Chunk blockLight NibbleArray（0313=e、0316+=f）
    public String chunkHeightF;     // Chunk heightMap byte[256]（0313=f、0316+=g）
    public String chunkNibbleF;     // NibbleArray 内 byte[] 字段（era=e.c.a；0227 null）
    public String chunkPosXF;       // Chunk xPosition（0313=h、0316+=i；0227=Map 键 a.a.g.a）
    public String chunkPosZF;       // Chunk zPosition（0313=i、0316+=j；0227=键 b）
    public String chunkIsAtM;       // Chunk isAtLocation (II)Z（era 0313+=a；0227 null）

    // D8 门控能力槽（案卷 §6.1 逐版权益候选表；Boolean null=未宣告=op 响亮
    // UNSUPPORTED，TRUE=已取证放行；JSON ops 段 Boolean 分支 B5 schema 原生支持）
    public Boolean capWeather;      // b1.5+（verscan b1.7.3：World 浮值面+WorldInfo 布尔键两层）
    public Boolean capGamemode;     // b1.8+（creative 旗标）——D13 实装 setgamemode，b1.8.1 锚件放行
    public Boolean capXp;           // b1.8+（经验字段，setxp 消费）——D10 实装，b1.8.1 锚件放行
    public Boolean capEffect;       // b1.8+（PotionEffect 挂 EntityLiving，giveeffect/removeeffect
                                    // 消费）——D10 实装，b1.8.1 锚件放行（b1.9-pre2 同族，锚件在档）
    public String rainStrF;         // World.rainingStrength float（b1.7.3=j，verscan 在档）
    public String thunderStrF;      // World.thunderingStrength float（b1.7.3=l）
    // weather 完整语义槽（无头窗 T1 批 2026-11-26）：WorldInfo 旗标 setter 名
    // （desc=(Z)V，timeHolder 取实例 invoke）。null=旧线维持浮值面单写（181 判决
    // 不变）；pre2 首钉=sx.b(Z)V setIsRaining/sx.a(Z)V setIsThundering（public，
    // JSON note 钉；写旗标免 updateWeather 每 tick 斜坡覆写，level.dat 持久化面）。
    public String wiSetRainM;
    public String wiSetThunderM;

    // T2 sleep 面（无头窗 2026-11-26，D10 sleep/wake 条目）：b1.5+ 门控。
    // pre2 首钉（tiny 反查全链）：uo.aM=sleeping:Z / uo.a=sleepTimer:I（⚠️活体批2
    // 撞名面本尊——本槽按声明类精确解析，与 healthField 的 mob 链探针互不干扰）/
    // ti.z()V=updateAllPlayersSleepingFlag。旧线 null=op 响亮 UNSUPPORTED。
    public Boolean capSleep;
    // h10 批（活体 173 崩溃翻案）：sleep 写面=游戏 API 双方法，T2 裸字段三槽退役。
    public String sleepInBedM;      // EntityPlayer.sleepInBedAt (III)EnumStatus（173=b/181=d）
    public String wakeUpM;          // EntityPlayer.wakeUpPlayer (ZZZ)V（四版=a）
    public String sleepOkF;         // EnumStatus OK 常量字段（四版=a，成功路径 areturn 实钉）

    // D13 游戏模式面（b1.8+；setgamemode 消费。取证=src-minecraft-beta-1.8.1 树
    // WorldInfo.java 直读：field_35920_p=gameType private int，NBT "GameType" 读写配对
    // （L26 getInteger/L104 setInteger 实锤）。经 getWorldInfoM（rv.x()Lrl）取 WorldInfo
    // 实例再 getDeclaredField+setAccessible 写 private p（timeHolder 同路径）。
    // ⚠️ 语义=level.dat 持久层（重进世界生效）；会话内即时飞行/破坏联动需玩家能力面
    // （b1.8 无独立 capabilities 对象，1.3+ 才有）=到场包活体判决，勿当即时 op。
    public String gameTypeF;        // WorldInfo gameType int（b1.8.1=rl.p private）

    // §159 setgamemode Indev 换实例面（试点=0223；与 D13 旗标面双门：capPcSwap=TRUE 走
    // 换实例腿，否则 capGamemode=TRUE 走 WorldInfo 持久层腿）。取证=本 jar javap -p/-c
    // 终审+src-minecraft-indev-20100223 树对榫（账本二卷 §157⑤⑥/§158④/§159，
    // 转储 java/agent/tmp/pc0223/）；禁借表——GameModeSwitch mod 表仅结构参考（§157④）。
    public Boolean capPcSwap;           // Indev 带运行期换控制器能力宣告（null=op 响亮 UNSUPPORTED）
    public String pcFieldF;             // Minecraft.playerController 字段（0223=a，类型=pcBaseG）
    public String pcBaseG;              // PlayerController 基类（0223=net.minecraft.client.d.a）
    public String pcCreativeG;          // PlayerControllerCreative 类（0223=net.minecraft.client.d.c，1231+ 死类复活靶）
    public String pcSPG;                // PlayerControllerSP 类（0223=net.minecraft.client.d.b，原生默认实例型）
    public String pcTestModeF;          // 基类 isInTestMode boolean 字段（0223=b public；切 1 置 true）
    public String pcMcRefF;             // 基类 mc 引用字段（0223=a protected final；setAccessible 可写）
    public String pcOnWorldChangeM;     // 基类 onWorldChange 方法名（0223=a；虚派到子类覆写=原生状态重建腿）
    public String pcOnWorldChangeDesc;  // onWorldChange 参型（0223=(Lnet/minecraft/a/a/g;)V，参=World）
    public String survivalWorldF;       // World.survivalWorld boolean 字段（0223=z，World 唯一 boolean；
                                        // Creative 腿 onWorldChange 置 false=免伤门，SP 腿显式恢复 true）

    // D10 XP 面（b1.8+；键名与锚库 b1.9-pre2.json ops 段逐一对榫——b1.8.1 实值见锚库 b1.8.1.json，
    // 取证=src-minecraft-beta-1.8.1 树 EntityPlayer.java 直读：field_35211_aX:NBT"Xp"/
    // field_35210_aY:"XpLevel"/field_35209_aZ:"XpTotal"/field_35214_aG:"XpCooldown"/ay=score，
    // 全 public int（L464-487 NBT 写读配对实锤）。⚠️ 跨版本字母漂移严禁互抄：
    // b1.9-pre2 xpF=aW/xpLevelF=aY/playerLevelF=aX（XpTotal 载体，MCP 命名混乱位）/
    // xpCooldownF=aF/scoreF=ax，b1.8.1 全不同（aX/aY/aZ/aG/ay）。
    public String xpF;              // EntityPlayer "Xp" int（当前等级内进度经验）
    public String xpLevelF;         // EntityPlayer "XpLevel" int（等级）
    public String playerLevelF;     // EntityPlayer "XpTotal" int（累计总经验——键名沿用
                                    // MCP 字段名混淆位，语义=NBT XpTotal，b1.9-pre2 锚件同键）
    public String scoreF;           // EntityPlayer score int（NBT "Score"，只读面入 detail）
    public String xpCooldownF;      // EntityPlayer xpCooldown int（拾取冷却 tick，写 0 立即可再拾）
    public String addXpM;           // addExperience(I)V（b1.9-pre2=f；b1.8.1 无独立方法=null——
                                    // 加经验循环体内联 EntityPlayer L1050，setxp 走直写字段面）
    public String increaseLevelM;   // increaseLevel()V（19pre2=aL / b1.8.1=ab func_35206——留档）

    // D10 效果面（b1.8+；取证=src-minecraft-beta-1.8.1 树 EntityLiving.java 直读：
    // func_35165_a(Lade;)V=addPotionEffect（L1007 bR.put/合并双分支）、damageEntity(I)V
    // =MCP 误名实为 removePotionEffect（L1019 bR.remove(i1)——javap 字母 f）、
    // func_35160_a(Lud;)Z=isPotionActive、func_35167_b(Lud;)Lade;=getPotionEffect、
    // field_35170_bR:HashMap=activePotionsMap（protected）、ade 构造 (III)V（L8）。
    // ⚠️ b1.8.1 无 clearActivePotions 面（全树 bR.clear() 零命中）=clearEffectsM null；
    // b1.9-pre2 锚件字母全不同（afk/vt/bP/i/aG）——严禁互抄）。
    public String addEffectM;       // EntityLiving addPotionEffect 名（b1.8.1=a / 19pre2=a）
    public String addEffectDesc;    // 参类名从 desc 解（b1.8.1=(Lade;)V / 19pre2=(Lafk;)V）
    public String removeEffectM;    // EntityLiving removePotionEffect(I)V（b1.8.1=f / 19pre2=i）
    public String clearEffectsM;    // clearActivePotions()V（b1.8.1=null 无此面 / 19pre2=aG）
    public String isActiveEffectM;  // isPotionActive(L<Potion>;)Z（查 Potion 对象非 id——留档）
    public String getActiveEffectM; // getPotionEffect(L<Potion>;)L<PotionEffect>;（留档）
    public String effectsMapF;      // EntityLiving activePotionsMap HashMap（b1.8.1=bR / 19pre2=bP）
    public String potionClassG;     // Potion 类名（b1.8.1=ud / 19pre2=vt——isActive/get 参类）
    public String potionEffectClassG; // PotionEffect 类名（b1.8.1=ade / 19pre2=afk）
    public String potionEffectCtorDesc; // 构造描述符 (III)V（id,durationTicks,amplifier 历代同形）
    public String xpOrbClassG;      // EntityXPOrb 类名（19pre2=bi——spawn 面后续，本批不消费）

    // 药水活体落地批（2026-11-28，potiontest 消费；取证=姊妹仓 brewing-analysis 权威文档 +
    // %TEMP%\mcaut\exp\potcmp\all-p2/all-p3.txt javap 全量逐类对榫，源签名↔混淆签名。
    // ⚠️ 判决修正：本窗先前流转的"Potion=pre2 rz/pre3 sr、MobEffect=xe/yb"系误判——
    // javap 实形 rz=光照/地形生成器类（afm/mq/ti 参数群+32 float 字段，非药水链）、
    // xe=Entity 抽象基类（NBT 读写对+addMapping 静态）；真身 pre2 Potion=vt（既有表已钉）、
    // pre3 Potion=wo、pre3 EntityLiving=yv（与 pre2 xx 字段面逐字母同构，bP 撞同字母）。
    // 两版 PotionHelper 无 MobEffect 类（pre2/pre3 源码树均无 MobEffect.java）。
    public Boolean capPotionTest;   // b1.9-pre2/pre3 专属（pre2 炼药锅位域模型+pre3 酿造台
                                    // 同 PotionHelper 引擎；其余版本无此配方表=UNSUPPORTED 响亮）
    public String potHelperClassG;  // PotionHelper 类名（pre2=go / pre3=gv——特征：static
                                    // HashMap×2 + static String[] + 表达式解释器
                                    // a(String,int,int,int)I + 位补丁 a(int,String)I）
    public String potDddM;          // dd_d 混淆方法名（pre2=go.d / pre3=gv.a——返回 List、
                                    // 首参 int damage；pre2 源 dd_d(int)，pre3 重构为
                                    // aaaa_Aaa_(int,boolean) 增坏效果过滤参）
    /** dd_d 描述符（档位二·签名差异：pre2 "(I)Ljava/util/List;" / pre3 "(IZ)Ljava/util/List;"）。 */
    public String potDddDesc;
    public String potReqMapF;       // PotionHelper.potionRequirements 字段名（声明首位；
                                    // pre2=go.a 静态块 20 put / pre3=gv.j 8 put——
                                    // reqTableSize=20/8 判决指纹，potcmp javap -c 逐 put 计数实锤）
    public String itemPotionClassG; // ItemPotion 类名（pre2=dn / pre3=do——特征：extends
                                    // Item(uk/vf) + effectCache HashMap + getEffects 尾下划线
                                    // a_(wc)/a_(wy)List，dn.a_ 体 invokestatic go.d、
                                    // do.b_ 体 invokestatic gv.a(IZ) 直接对榫）
    public String itemPotionOnEatM; // onFoodEaten 方法名（pre2=dn.b(wc,ti,uo)Lwc; /
                                    // pre3=do.b(wy,uc,vj)Lwy;——体首串 stackSize--(wc.a/wy.a
                                    // isub)+multiplayerWorld 门(ti.I/uc.I)+addPotionEffect
                                    // (uo.a/yv.a)+glassBottle(uk.bt/vf.bt) 四锚全中；
                                    // a(wc,ti,uo)/a(wy,uc,vj) 同形=onItemRightClick 陷阱
                                    // （体仅 setItemInUse），按方法体非字母序钉）
    public String itemStackClassG;  // ItemStack 类名（pre2=wc / pre3=wy——potiontest 直构
                                    // (III)V 用，免依赖物品栏面槽=pre3 最小转正可独立跑）
    public String potionItemF;      // Item.potion 静态字段名（pre2=uk.bs / pre3=vf.bs
                                    // **Ldo;** 收窄型实锤——dn.getRecord/do.getRecord 体
                                    // getstatic bs checkcast 同位对榫；onFoodEaten 实例源）
    public String peIdM;            // PotionEffect.getPotionID()I（pre2=afk.a / pre3=agp.a——
                                    // getRecord 体 wo.a/vt.a 数组索引参=本 getter 对榫）
    public String peDurM;           // PotionEffect.getPotionDuration()I（pre2=afk.b / pre3=
                                    // agp.b——getRecord "duration>20" 比较参对榫）
    public String peAmpM;           // PotionEffect.getPotionAmplifier()I（pre2=afk.c /
                                    // pre3=agp.c——getRecord "potion.potency." 拼接参对榫）

    // D11 饥饿面（b1.8+；sethunger 消费。取证=src-minecraft-beta-1.8.1 树 FoodStats.java
    // 直读：field_35776_a=foodLevel(int 0..20,NBT"foodLevel")/field_35774_b=saturation
    // (float,NBT"foodSaturationLevel")/field_35775_c=exhaustion(float,NBT"foodExhaustionLevel")/
    // field_35772_d=tickTimer(int,NBT"foodTickTimer")——**全 private**（getDeclaredField+
    // setAccessible，teBurnF/isDmg 同配方）。EntityPlayer.field_35217_av=protected FoodStats，
    // 取用器 func_35191_at()Lkc;（public 字母 at）——走访问器零 private 玩家字段。
    // ⚠️ b1.9-pre2 饥饿面同族存在（capabilities 记 OK），但其混淆字母未钉=本批不建运行表。
    public Boolean capHunger;       // b1.8+（FoodStats 挂 EntityPlayer）
    public String foodStatsM;       // EntityPlayer 取用器名（b1.8.1=at ()Lkc;）
    public String foodStatsClassG;  // FoodStats 类名（b1.8.1=kc）
    public String foodLevelF;       // FoodStats foodLevel int（b1.8.1=a）
    public String foodSatF;         // FoodStats saturation float（b1.8.1=b）
    public String foodExhaustF;     // FoodStats exhaustion float（b1.8.1=c，留档）
    public String foodTimerF;       // FoodStats tickTimer int（b1.8.1=d，留档）

    // [E1/E2] era 实体+容器工程批（0227/0313 专钉，账本 §52；取证=实 jar javap +
    // 姊妹仓 tiny 表逐字母对榫，%TEMP%\mcsave\e12\NOTES.md 汇总。两版成员字母全同、
    // 类字母除 World/EntityMap/EntityMapSlot 外全同——严禁与 0316+ 字母互抄）。
    // 工程二登记腿=双轨：agent 权威 List + EntityMap 网格镜像注入（渲染腿零注入）。
    public String entityMapClassG;      // EntityMap 类名（0227=a.a.h / 0313=a.a.g；null=本面不活）
    public String worldEntityMapF;      // World.entityMap 字段名（两版="a"）
    public String emWidthF;             // EntityMap.width（"a"）
    public String emDepthF;             // EntityMap.depth（"b"）
    public String emHeightF;            // EntityMap.height（"c"，恒 32）
    public String emGridF;              // EntityMap.entityGrid（"d"，List[] 每格预建 ArrayList）
    public String entityOnUpdateM;      // Entity.onUpdate（"a_"）
    public String entityIsDeadF;        // Entity.isDead（"t"）
    public String entitySetSizeM;       // Entity.setSize(FF)V（"a"——boundingBox 零尺寸=不渲染，spawn 必调）
    public String entitySetPosM;        // Entity.setPosition(DDD)V（"a"——§52 修复批二腿曾用后
                                        // 撤销：活 jar 该腿为死码且 q 盒=居中形（y±h/2），与
                                        // moveEntity 底对齐约定冲突=穿地根因；仅留档）
    public String entityBoxF;           // Entity.boundingBox 字段（"q"，public a.d.b——§52 修复批
                                        // 三腿：agent 手建底对齐盒 [y, y+height]）
    public String entityLastTickXF;     // Entity.lastTickPosX（"A"，public double——渲染 lerp 锚，
    public String entityLastTickYF;     // Entity.lastTickPosY（"B"）原驱动腿被剥（实体案 §1.4），
    public String entityLastTickZF;     // Entity.lastTickPosZ（"C"）Entity.a_ 只更 d/e/f prevPos，
                                        // A/B/C 恒 0=doRender 位置 lerp 拖向原点=不可见（§52 修复批）
    // [§52 修复批三腿] renderEntities 死桩 REPLACE 面（era 专用；活体 E:0/0 实锤=恒早退）
    public String renderManagerClassG;  // RenderManager FQCN（两版=net.minecraft.client.a.a.i）
    public String rmInstanceF;          // RenderManager 静态单例字段（"a"）
    public String rmRenderM;            // RenderManager.a(Entity,F)V 单件绘制入口（"a"）
    public String rmCamM;               // RenderManager.a(World,RenderEngine,EntityPlayer,F)V 相机头
                                        // （原 renderEntities@49 先调——REPLACE 必须复刻，否则
                                        // 相机字段恒 0=实体画到视野外，§52 修复批三腿二案）
    public String rgEngineF;            // RenderGlobal.renderEngine 字段（"c"）
    public String rgWorldF;             // RenderGlobal.theWorld 字段（"b"）
    public String rgMcF;                // RenderGlobal.minecraft 字段（"k"——player 腿取 options）
    public String mcOptionsF;           // Minecraft.options 字段（"w"，类型 client.p）
    public String optsThirdPersonF;     // Options.thirdPersonView 字段（"v:Z"——字节 1505
                                        // getfield v→ifeq→-0.1f 第一人称腿对榫树 L342）
    public String vecXCF;               // Vec3D.xCoord（"a"——renderEntities 首参，§52 视锥腿）
    public String vecYCF;               // Vec3D.yCoord（"b"）
    public String vecZCF;               // Vec3D.zCoord（"c"）
    public String frustumBoxM;          // Frustrum.isBoundingBoxInFrustrum(AABB)Z（"a"，
                                        // 两件同形 javap 实锤）
    public String rgTotalF;             // RenderGlobal 扫描计数（"y"——HUD E: z/y 右值）
    public String rgDrawnF;             // RenderGlobal 绘制计数（"z"——HUD E: 左值）
    public String livingTextureF;       // EntityLiving.texture（"V"，ctor="/char.png"→agent 覆 /mob/*.png）
    public String entitySetDeadM;       // Entity.setEntityDead()V 实例法（"j"，留档——摘除走 isDead 轮询）
    public String teBlockIdM;           // 容器邻块探测专用 World.getBlockId(III)I（两版="a"）——
                                        // 与 getBlockM 分离：0227 不承载 getblock op（§25 安全判决），
                                        // 但双箱拼对/熔炉剪枝需纯读方块 id，本槽仅供容器腿。
    // 工程一容器面（TE 登记全在 agent 侧——0227/0313 World 无 TE 方法/字段，实 jar 复核
    // 取证报告 §3.3 行 179 的 "World.j=TE 集" 系误读（j=worldAccesses，a.a.b=IWorldAccess））。
    public String iinventoryClassG;     // IInventory 类名（两版=net/minecraft/a/b）
    public String displayGuiChestM;     // EntityPlayer.displayGUIChest(La/b;)V（"a"）
    public String displayGuiFurnaceM;   // EntityPlayer.displayGUIFurnace(La/a/b/a/b;)V（"a"）
    public String invLargeChestClassG;  // InventoryLargeChest 类名（两版=net/minecraft/a/a，
                                        // ctor(String,IInventory,IInventory)V——ctor 内解引用 null 会炸）
    public String tileEntityFurnaceClassG; // TileEntityFurnace 类名（两版=net/minecraft/a/a/b/a/b，
                                        // 隐式无参 ctor，a=ItemStack[3] b=burn c=burnTotal d=cook，无 tick 无 NBT）
    public String furnaceStacksF;       // TileEntityFurnace.furnaceItemStacks（"a"）
    public String furnaceBurnTotalF;    // currentItemBurnTime（"c"；Burn/Cook 复用既有 teBurnF/teCookF）
    public Integer idChest;             // BlockChest id（两版=54，实 jar Block 静态块 sipush 实锤）
    public Integer idFurnace1;          // BlockFurnace 灭 id（61）
    public Integer idFurnace2;          // BlockFurnace 燃 id（62）
    // [L-57 原生模式] 0316+ 容器接入批（账本 §57）：0316 无箱类=沿用 Proxy 路（本组槽 null）；
    // 0320/0321/0325 箱类俱在→真实例替代 Proxy；0325 基类带 world+xyz+d()、World.b() 循环 tick
    // TE.d()=原生烧炼自驱（nativeSmelt=true，agent 勿重复 smelt）；0320/0321 基类空壳无 d()=
    // 仍靠 agent 自实现烧炼。teGetM/teAddM=World.getBlockTileEntity/addTileEntity 字母（0316 null）。
    public String chestClassG;          // 真箱容器类名（0320/0321=a.a.b.a.c / 0325=a.a.c.a.c；null=Proxy）
    public String chestStacksF;         // 真箱 ItemStack[] 字段（0320/0321="a" / 0325="e"）
    public String teAddM;               // World addTileEntity(III,TE)V 字母（三版="a"；null=无）
    public Boolean nativeSmelt;         // 炉有原生 d() 且 World.b() 驱动（仅 0325）→agent 跳过自实现 smelt

    // [§52 放置腿] ItemBlock.onItemUse REPLACE（0227/0313；账本 §52 修复批三·放置案）。
    public String ibBlockIDF;           // ItemBlock.blockID（"at"，两版 tiny 同形）
    public String worldSetBlockMetaM;   // World 放置写 (IIII)Z（0313 setBlockMetadata="b"/0227 setBlockWithNotify="a"）
    public String blockBlocksListF;     // Block.blocksList（"c"，两版）
    public String blockCanPlaceM;       // Block.canPlaceBlockAt(World,III)Z（"a"，两版）
    public String blockCollisionBoxM;   // Block.getCollisionBoundingBoxFromPool(III)AABB（"a"，两版）
    public String blockOnPlacedM;       // Block.onBlockPlaced(World,IIII)V（"e"，两版）
    public String blockStepSoundF;      // Block.stepSound（0313="aw"/0227="av"，类型即 StepSound 载体）
    public String ssGetStepM;           // StepSound.getStepSound()String（"b"，两版）
    public String ssVolumeF;            // StepSound.stepSoundVolume F（"a"，两版）
    public String ssPitchF;             // StepSound.stepSoundPitch F（"b"，两版）
    public String emQueryM;             // EntityMap.getEntitiesWithinAABB(Entity,AABB)List（"a"，两版，箭/准星同源活腿）——[L-62c 二翻] 消费腿=放置 0415 形占用门（账本 §62 补记二）
    public String worldGetEntitiesM;    // [L-58] World.getEntities(Entity,AABB)List 占用查询腿（"a"，四版）——
                                        // 0316+ 无 EntityMap（World 零 EntityMap 字段，javap 实锤），
                                        // 该腿逐 loadedEntityList 测 q 盒交，except=null 合法（if_acmpeq 跳）
                                        // [L-62c 二翻] 消费腿=放置 0415 形占用门（Living/TNT 挡、物品箭放行）
    public String placeGetBlockIdM;     // 放置腿专用 World.getBlockId(III)I（两版="a"，tiny 实锤）——
                                        // 独立槽不碰 §L-43 "0227 block 面不承载" op 层判决
    public String placeTargetIds;       // 可替换目标 id 表（"8,9,10,11,51"=水8/9 岩10/11 火51，era 静态块实锤）
    public String preventSpawnF;        // [NPE-fix 0413 2026-12-09] Entity.preventEntitySpawning 布尔字段字母
                                        // （0413 jar javap 实锤=a.c.b.c:Z，EntityLiving/TNT 构造器 iconst_1+
                                        // putfield c:Z 置真，与 0415 树逐字同构）。非 null=占用门走真实字段
                                        // （原生 checkIfAABBIsClear1 逐字语义）；null=era 六件字段被剥
                                        // （布尔群 8 vs 9）→ReimplPlacement 回退 Living∪TNT 类形等价（L-62c 二翻形）。

    // [§52 修复批三·掉落/拾取/爆炸/苦力怕腿] 0227/0313 四缺口面（两版树+tiny 同形实锤，
    // 2026-12-04）。判决：Block.dropBlockAsItem 原版构造 EntityItem 后从不入世界
    // （0313 树 Block L262 孤儿件=破坏无掉落根因，era 原生缺 spawn 腿）；
    // 全树 delayBeforeCanPickup 仅 EntityItem 自减一处消费=0313 无拾取机制（时代缺失）；
    // World 无 createExplosion/Explosion 类（TNT 到期只 setEntityDead），但
    // spawnParticle("explode")→EntityExplodeFX 活件（RenderGlobal L787）；
    // EntityCreeper.fuseDuration 声明未赋值=0 → c() 除 (0-2) 恒负 → getColorMultiplier
    // 每帧翻转白闪=抖动根因（非 tick 问题，tickMismatch=0 已证 1:1）。
    public String blockQtyDroppedM;     // Block.quantityDropped(Random)I（"a"，两版，子类覆写活）
    public String blockIdDroppedM;      // Block.idDropped(int,Random)I（"a"，两版）
    public String worldRandF;           // World.rand（"e"，两版，java.util.Random）
    public String worldParticleM;       // World.spawnParticle(String,DDDDDD)V（"a"，两版，worldAccesses 活腿）
    // 拾取腿背包面复用既有 invF（EntityPlayer.inventory="b"）/invMainF（mainInventory="a"）
    public String eiItemF;              // EntityItem.item（"a"，两版，ItemStack 引用）
    public String eiDelayF;             // EntityItem.delayBeforeCanPickup（"N"，两版，int）
    public String isAnimF;              // ItemStack.animationsToGo（"b"，两版——0316 原生
    //                                       入包腿置 5=槽位弹跳，拾取动画正主）
    public String isGetItemM;           // ItemStack.getItem()Item（"a"，两版）
    public String itemLimitM;           // Item.getItemStackLimit()I（"c"，两版，默认 64）
    public String worldSoundM;          // World.playSoundAtEntity(Entity,String,FF)V（"a"，两版，
    //                                       0316 拾取 "random.pop" 腿）
    // [§52 修复批三·爆炸腿 0320 移植] 0320 World.createExplosion 全算法件（0313/0227
    // 无该方法，逐腿按 0313 树+tiny 钉；0227 无 playSoundEffect/无 metadata 系=槽 null 门控）。
    public String worldSoundPosM;       // World.playSoundEffect(DDDLjava/lang/String;FF)V（0313 "a"；0227 缺=null）
    public String worldMetaGetM;        // World.getBlockMetadata(III)I（0313 "c"；0227 前 meta 时代=null）
    public String rayTraceM;            // World.rayTraceBlocks(Vec3D,Vec3D)MOP（"a"，两版，密度腿）
    public String entAttackM;           // Entity.attackEntityFrom(Entity,I)Z（"a"，两版）
    public String blockResistF;         // Block.resistance（"aJ"，两版，private；0320 公式=/5.0F）
    public Boolean renderCamWrap;       // renderEra 绘制段 -cam 平移外套需求（§52 0227 活测：
    // 0227 EntityRenderer L369 视图矩阵已含 glTranslatef(-cam)（renderEntities@402 在其后），
    // 再包=双减甩出屏幕=恒不可见；0313 批二实锤矩阵只含旋转+±0.1=必须包。null=不包）
    // [getinfo 种子源批] 噪声种子腿能力闸：true=真种子源=Perlin 构造流
    // （NoiseSeed.capture，getinfo/HUD 消费）——era 六件 WorldInfo.RandomSeed
    // 结构性缺位（randSeedF 未钉，§52 SAVE 腿判决"游戏内 rand 无 seed 字段
    // 不可逆读"）。null=字段面即真源（0327+ 现行为）。未来扩 Classic~Indev=逐件加键。
    public Boolean noiseSeedLeg;
    public String creeperFuseF;         // EntityCreeper.fuseDuration（"Q"，两版，手置 30=修抖动+恢复爆炸周期）
    public String creeperTsiF;          // EntityCreeper.timeSinceIgnited（"O"，两版，引信死因分流）

    // [Indev 战役批1] in-20100223 机制门（账本 §108；取证=本 jar javap 全核，
    // %TEMP%\mcaut\indevB1\NOTES.md §5。判决：0223 不钉 entityMapClassG/emGridF——
    // 该槽=ReimplCore.active() 门，钉了误触发 era 双轨；Indev entitylist 通道
    // =worldEntityMapF+entityMapEntitiesF 平表直读，分支置 era 之前）。null=零行为变化。
    public String entityMapEntitiesF;   // EntityMap.entities 平表字段（0223="e"，javap -c
                                        // insert/remove 消费腿实锤；旧 verscan §10.2 判决翻案）
    public String playerLoaderClassG;   // PlayerLoader 类名（0223=net.minecraft.client.f，
                                        // extends a.a.a=LevelLoader；ctor(Minecraft,IProgressUpdate)）
    public String loaderSaveM;          // LevelLoader.save 实例法名（0223="a"，非 static——
                                        // desc 首参=World slot1，Transformers SAVE_WORLD 腿 ALOAD 1）
    public String loaderSaveDesc;       // save 描述符（0223=(Lnet/minecraft/a/a/g;Ljava/io/OutputStream;)V）
    public String loaderLoadM;          // LevelLoader.load 实例法名（0223="a"）
    public String loaderLoadDesc;       // load 描述符（0223=(Ljava/io/InputStream;)Lnet/minecraft/a/a/g;）
    public String levelGenRandF;        // LevelGenerator.rand 字段（0223="i" java.util.Random，
                                        // private；GEN_SEED 钩 ENTRY 读 AtomicLong 真种子——
                                        // 树证 ctor 不消费 rand=原始种子，批2 活体门保留）
    public String createdOnF;           // [种子持久化批，账本 §122/§128] World 类 CreatedOn
                                        // 字段名（17 件全 "h"，逐件 javap 钉：load 腿 ldc
                                        // CreatedOn→putfield World.h:J / save 腿 getfield 配对 /
                                        // generate 写点=System.currentTimeMillis）——
                                        // mca-seeds.json 索引键（SeedIndex 读写两侧消费）。
    public String mcSetLevelM;          // Minecraft.setLevel 方法名（0223="a" (La/a/g;)V public final
                                        // access=17；load op 重绑路：PlayerLoader.load→mc.setLevel）
    public String mcWorldF;             // Minecraft.theWorld 字段名（GateFix 批，账本 §117④：
                                        // 24 件全 "d"，client/d 字段面 World 类型唯一实扫；
                                        // WORLD_GATE_BYPASS PREFIX_INSTALL 的 PUTFIELD 目标）

    // [Band 0 外挂 mclevel 批，账本 §129] 0122 前无存盘段（§106①：0113/0114 连 NBT 库
    // 都没有=关窗即失）——agent 侧 McLevelCodec 按 0124 schema（§106②键集）直读写
    // World 字节数组字段组 + GUI 死钮复活（b.e/b.n "Save file.../Load file..."）。
    // 五槽全非 null=Band 0 分支门（GuiHijack/CommandChannel 判据）；null=零行为变化。
    // 逐件 javap 钉（戒律 2.2-5 禁借表：0114 控制组 v/w/a/b/c 实锤=getBlockId c(III)I
    // 索引 v[(y*b+z)*a+x]&0xFF 夹取腿 a(宽)/c(高)/b(长) 序）。
    public String mclevelBlocksF;       // World.blocks 字段名（0114="v"，private byte[]）
    public String mclevelDataF;         // World.data 字段名（0114="w"，private byte[]）
    public String mclevelWidthF;        // World 宽字段（0114="a"，public int）
    public String mclevelLengthF;       // World 长字段（0114="b"，public int）
    public String mclevelHeightF;       // World 高字段（0114="c"，public int）
    // [§139 Environment 边界批] 外挂 mclevel 边界三键的 World 宿主字段（0223 树
    // LevelLoader L82-84 语义基线：SurroundingGroundHeight/WaterHeight=signed short
    // →groundLevel/waterLevel，SurroundingWaterType=byte→defaultFluid）。Floating/
    // Island 带 groundLevel 为负=写 0 必乱边界（用户活窗判决）。逐件 javap 三证钉：
    // generate(III[B)V 消费腿（ground 带 -1 比较链+fluid 对 Block.waterMoving 判等
    // 与 istore 支）+ <init> defaultFluid=waterMoving.blockID + 0110 树 tiny 对照。
    // 0104 代=断代缺位（同代仅 waterLevel，无 ground/fluid 字段，树+javap 双证）。
    public String envGroundF;           // World.groundLevel（0110 带="l"，public int；
                                        // 0104×2=null 缺位）
    public String envWaterF;            // World.waterLevel（0110 带="k"；0104×2="j"）
    public String envFluidF;            // World.defaultFluid（0110 带="h"，public int=
                                        // Block id；0104×2=null 缺位）
    public String envCloudF;            // [§140] World.cloudHeight（13 件="m"，public int；
                                        // 生成腿三写点 i4+2/-16/i4+2 对榫 0110 树 L441/445/460；
                                        // 0106×2 写面少 -16 支=母本代云层未分化注记；
                                        // 0104×2=null 缺位——同代 World 无字段）
    // [§143] mclevel 颜色三键逐件钉（Band 0 十五件全在位，无缺位代）。取证=逐件
    // javap 三腿（tmp/aifix/pins_color.jsonl）：①World <init> ldc 10079487→sky、
    // ldc 16777215 双写=fog/cloud 候选；②/clouds.png 宿主类（client.a.b 系）读
    // sky+cloud=云层上色腿；③glFogf 宿主类（client.a.e 系）读 sky+fog=雾色腿。
    // 0114 控制组旧注释「o=Cloud/p=Fog」本批翻案=o=Fog/p=Cloud（消费腿实锤+
    // 0110/0104 树 tiny 对照；双白常量下无行为差，转实值后必须正名）。
    public String envSkyColorF;         // World.skyColor（13 件="n"；0104×2="k"，public int）
    public String envFogColorF;         // World.fogColor（13 件="o"；0104×2="l"）
    public String envCloudColorF;       // World.cloudColor（13 件="p"；0104×2="m"）

    // [§141] Indev spawn AI 挂接面（0122~0202 十八件逐件 javap 直证全同形：
    // EntityLiving=a.b.d、setAI 字母恒 'a'（public final void a(La/b/a;)V，AI 抽象基类
    // =a.b.a）、AILiving=a.b.b 无参构造 extends a.b.a）。物理（重力 0.08/跳击 0.42/
    // moveSpeed 0.7 游走）全在 AILiving.onLivingUpdate 体内，EntityLiving.onLivingUpdate
    // 仅 entityAI!=null 委托——不挂=spawn mob 悬停静止（原版 MobSpawner 配方
    // new AILiving()→setAI→spawnEntityInWorld，0125 树 L66-72/0202 树 L98-104 对榫，
    // 叶构造器零自挂=无覆写风险）。0205-1558/0213/0223=EL tick 体重力自持免钉
    // （null=不挂，零行为变化）；0204×2 过渡形制挂账不钉。
    public String setAIM;               // EntityLiving.setAI 方法字母（单参 AI 抽象类）
    public String aiLivingClassG;       // AILiving 类全名（无参构造 new 后挂 setAI）

    /** spawn 白名单：kind→实体类全名（含 tnt/giant/mob 特例）。 */
    public final Map<String, String> mobClasses = new HashMap<String, String>();

    /** B5 织入锚数据（JSON hooks 段原样入表，key=钩名 SAVE_WORLD 等，
     *  value=class|name|desc|access|expectedHits|injectMode 平铺六元组）；
     *  HookTargets.activate 对无硬编码钩组的 JSON 版消费本表（硬编码优先）。 */
    public final Map<String, String> hookSpecs = new HashMap<String, String>();
}
