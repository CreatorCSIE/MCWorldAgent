package com.mcworldagent.agent;

import com.mcworldagent.agent.modules.earlyinfdev.ReimplContainers;
import com.mcworldagent.agent.modules.earlyinfdev.ReimplCore;
import com.mcworldagent.agent.modules.earlyinfdev.ReimplExplosion;
import com.mcworldagent.agent.modules.earlyinfdev.ReimplSpawn;
import java.io.File;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.Proxy;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

/**
 * 命令操作面的反射执行体（案卷 agent-command-channel §6）。
 * 混淆实名与 FirstBrick 同源（0327 指纹表，phase1-first-brick §T1 javap 实锤）。
 * 仅在两类线程调用：轮询线程只做 resolve（签名探测）；游戏线程执行 invoke。
 * 签名不符一律抛 UnsupportedOp（映射为 UNSUPPORTED，宁可响亮失败不静默）。
 */
public final class WorldOps {

    private WorldOps() {
    }

    /** 版本签名不符（混淆名/描述符对不上）。 */
    public static final class UnsupportedOp extends Exception {
        public UnsupportedOp(String m) {
            super(m);
        }
    }

    /** 参数/前置不满足（映射 REJECTED）。 */
    public static final class Rejected extends Exception {
        public Rejected(String m) {
            super(m);
        }
    }

    /** 批量写零变更（映射 NO_CHANGE，协议 v2 终态；唯一生产者=fill）。message=完整 detail。 */
    public static final class NoChange extends Exception {
        public NoChange(String m) {
            super(m);
        }
    }

    // 版本契约表（A1 迁移批 + A2 双表）：全部混淆实名/游戏 id 已迁入
    // VersionRegistry.build0327()/build0618()（取证注释随值迁移，案卷指针在该文件头）。
    // 以下常量=表值别名，引用点零改动；零行为变化验收=无头逐字段等值断言。
    // A2 激活时序：VersionResolver 在 premain 跑，本类首触在 op 执行期（激活之后），
    // static final 捕获的即激活表（0327 现行为零变化）。
    // 档位一（spec §3）：null 槽=该面未钉——resolve 逐槽跳 null，op 入口 require 响亮。
    private static final VersionTable T = VersionRegistry.current();

    private static final String M_SET_BLOCK = T.setBlockM;    // setBlockWithNotify (IIII)Z
    private static final String M_GET_BLOCK = T.getBlockM;    // getBlockId (III)I
    // [L-42] 光照冻结写闸（0313/0316=126，姊妹案 §0/§3，账本 §34；null=不闸）
    private static final Integer WRITE_Y_MAX = T.writeYMax;
    private static final String M_SAVE_WORLD = T.saveWorldM;  // saveWorld (Z)V private
    private static final String F_WORLD_TIME = T.worldTimeF;  // NBT "Time"
    private static final String F_RAND_SEED = T.randSeedF;    // NBT "RandomSeed"
    private static final String F_SPAWN_X = T.spawnXF;
    private static final String F_SPAWN_Y = T.spawnYF;
    private static final String F_SPAWN_Z = T.spawnZF;
    // b1.7.3 断代（详表 §2 结构断代①）：World 不再持 time/seed/spawn 字段——
    // WorldInfo 取用器名（fd.x()Lei）；null=字段在 World 本体（0327..b1.2_02 现形态）
    private static final String M_GET_WORLD_INFO = T.getWorldInfoM;

    // tp/getplayer 面（表值；取证见 VersionRegistry。注意 W 在子类——execute 期按实例类
    // 惰性解析，失败→UnsupportedOp 不静默）
    private static final String F_WORLD_PLAYER = T.playerF;
    private static final String F_WORLD_PLAYER_LIST = T.playerListF;   // 档位三：无玩家直字段版本的列表面
    private static final String G_ENTITY_CLASS = T.entityClassG;       // 仅 F_WORLD_PLAYER==null 时消费
    private static final String M_SET_POS_ROT = T.setPosRotM;
    private static final String E_POS_X = T.posXF;
    private static final String E_POS_Y = T.posYF;
    private static final String E_POS_Z = T.posZF;
    private static final String E_MOT_X = T.motXF;
    private static final String E_MOT_Y = T.motYF;
    private static final String E_MOT_Z = T.motZF;
    private static final String E_YAW = T.yawF;
    private static final String E_PITCH = T.pitchF;
    private static final String E_HEALTH = T.healthF;

    // 物品栏面（表值；give 必须注册表校验防 NPE、sethealth 直写 W 绕过治疗钳制等
    // 取证细节见 VersionRegistry 注释与 give/sethealth 案卷批）
    private static final String F_INV = T.invF;
    private static final String INV_MAIN = T.invMainF;
    private static final String INV_ARMOR = T.invArmorF;
    private static final String INV_CUR = T.invCurF;
    private static final String IS_COUNT = T.isCountF;
    private static final String IS_ID = T.isIdF;
    private static final String IS_DMG = T.isDmgF;
    private static final String M_ADDSTACK = T.addStackM;
    private static final String G_ITEM_CLASS = T.itemClassG;
    private static final String ITEMS = T.itemsF;

    // 实体面（表值；spawn/drop 恒 transient（0327 saveWorld 不写实体）、explode 不豁免玩家、
    // 六 mob 构造器配方等取证见 VersionRegistry 与 spawn-explode-drop 案卷批）
    private static final String M_EXPLODE = T.explodeM;
    private static final String M_SPAWN_ENTITY = T.spawnEntityM;
    private static final String G_ITEM_ENTITY = T.itemEntityG;

    // grow/clear 面（表值；骨粉=官方强熟判决见 grow-clear spec §1，setEntityDead static
    // 仅置 isDead 真移除在 tick、EntityItem isInstance 缓存配方同见）
    private static final String M_SET_ENTITY_DEAD = T.setEntityDeadM;
    // A2 档位一：Integer（null=未钉，require 守卫后解箱）
    private static final Integer ID_CROPS = T.idCrops;
    private static final Integer ID_SAPLING = T.idSapling;
    private static final Integer CROPS_RIPE_META = T.cropsRipeMeta;

    // invulnerable 面（表值；attackEntityFrom 单入口全伤害源拒绝、K>=11 免疫窗口、
    // 和平难度抹杀敌对、giant 构造器复活更正等取证见 sed-1 案卷批）
    private static final String E_IFRAMES = T.iframesF;

    // tileentity 面（表值；TE 创建/删除=游戏自动、持久化随 chunk、IInventory 三方法从
    // 实例类 getMethod、Furnace getInvName 笔误等取证见 tileentity-batch 案卷批）
    private static final String M_TE_GET = T.teGetM;
    private static final String M_INV_SIZE = T.invSizeM;
    private static final String M_INV_GET = T.invGetM;
    private static final String M_INV_SET = T.invSetM;
    private static final String F_TE_BURN = T.teBurnF;
    private static final String F_TE_COOK = T.teCookF;

    // 零取证五 op 批（表值；entitylist per-instance 探测不可全局缓存 Field、playsound
    // miss 静默 no-op、setarmor 不校验 ItemArmor、clearinv 不可逆等取证见案卷批）
    private static final String M_ENTITY_LIST = T.entityListM;
    private static final String M_ENTITY_TYPE = T.entityTypeM;
    private static final String G_ENTITY_LIST_CLASS = T.entityListClassG;
    private static final String M_ENTITY_LIST_LOOKUP = T.entityListLookupM;
    private static final String M_PLAY_SOUND = T.playSoundM;
    private static final Map<String, String> MOB_CLASSES = T.mobClasses;

    // meta/genscatter/getlight 面（表值；静默写非 notify、散布器=椭球矿石团生成器（meta-1
    // 实跑翻案）、getBrightness 纯读（旧"气温"笔记作废）、difficulty 写无效等取证见 meta 轮案卷）
    private static final String M_GET_META = T.getMetaM;
    private static final String M_SET_META_SILENT = T.setMetaSilentM;
    private static final String M_LIGHT6 = T.light6M;
    private static final String M_GET_LIGHT = T.getLightM;
    private static final String F_OBSERVERS = T.observersF;
    private static final String F_DIFFICULTY = T.difficultyF;
    // D8（案卷 §6.1）：weather 门控首发=capWeather Boolean 槽；浮值面槽名+能力闸
    private static final Boolean CAP_WEATHER = T.capWeather;
    private static final String F_RAIN_STR = T.rainStrF;
    private static final String F_THUNDER_STR = T.thunderStrF;
    // T1 批（无头窗 2026-11-26）：weather 完整语义=WorldInfo 旗标 setter 双写。
    // null 槽=旧线单写浮值面（181/0624 判决零变化）；pre2 首钉（表注见 build19pre2）。
    private static final String M_WI_SET_RAIN = T.wiSetRainM;
    private static final String M_WI_SET_THUNDER = T.wiSetThunderM;
    // h10 批 sleep 面（活体批 173 崩溃翻案，D10）：门=capSleep；写面=EntityPlayer
    // 游戏 API 双方法（sleepInBedAt/wakeUpPlayer，见 setSleep 注）。T2 裸字段三槽
    // （sleepFlagF/sleepTimerF/worldSleepFlagM）退役——裸写 sleeping 而 bedChunk-
    // Coordinates=null，下一 tick gs.am() 裸解引用 v → NPE 崩全链（活体实锤）。
    private static final Boolean CAP_SLEEP = T.capSleep;
    private static final String M_SLEEP_IN_BED = T.sleepInBedM;
    private static final String M_WAKE_UP = T.wakeUpM;
    private static final String SLEEP_OK_F = T.sleepOkF;
    private static final String G_SCATTER_CLASS = T.scatterClassG;

    // D10 XP/效果面（表值；取证见 VersionRegistry.build181 D10 段注释——b1.8.1 树直读，
    // ⚠️ 跨版本字母严禁互抄）。能力闸=capXp/capEffect Boolean 槽，null=响亮 UNSUPPORTED。
    private static final Boolean CAP_XP = T.capXp;
    private static final String F_XP = T.xpF;
    private static final String F_XP_LEVEL = T.xpLevelF;
    private static final String F_XP_TOTAL = T.playerLevelF;   // NBT XpTotal 载体（键名见表注）
    private static final String F_SCORE = T.scoreF;
    private static final String F_XP_COOLDOWN = T.xpCooldownF;
    private static final Boolean CAP_EFFECT = T.capEffect;
    private static final String M_ADD_EFFECT = T.addEffectM;
    private static final String D_ADD_EFFECT = T.addEffectDesc;
    private static final String M_REMOVE_EFFECT = T.removeEffectM;
    private static final String G_POTION_EFFECT = T.potionEffectClassG;
    private static final String D_PE_CTOR = T.potionEffectCtorDesc;

    // D11 饥饿面（表值；取证见 VersionRegistry.build181 D11 段——FoodStats 四 private 字段，
    // 走 EntityPlayer.at() 访问器取实例再 getDeclaredField+setAccessible 写）。
    private static final Boolean CAP_HUNGER = T.capHunger;
    private static final String M_FOOD_STATS = T.foodStatsM;
    private static final String F_FOOD_LEVEL = T.foodLevelF;
    private static final String F_FOOD_SAT = T.foodSatF;

    // D13 游戏模式面（表值；取证见 build181 D13 段——WorldInfo.gameType private int，
    // 经 timeHolder 取 WorldInfo 实例 getDeclaredField+setAccessible 写）。
    private static final Boolean CAP_GAMEMODE = T.capGamemode;
    private static final String F_GAME_TYPE = T.gameTypeF;

    // biome 面（a1.2.0 首版；读回链三锚 verscan/a1.2.0_02.md §8：World.a()Lpb;→pb.a(II)Lfy;
    // →fy.m:String 全 public；WCM 大方法纯读（噪声器现算 temp/hum→4096 查找表），零副作用
    // 零 chunk 加载依赖——未加载坐标亦返回。beta 前版本槽 null=require 响亮 UNSUPPORTED）
    private static final String M_BIOME_WCM = T.biomeWcmM;
    private static final String M_BIOME_AT = T.biomeAtM;
    private static final String F_BIOME_NAME = T.biomeNameF;

    // 区域批量写读上限（fill/getblocks 共用）：16³=4096。
    // 取证：v1 fill=循环 c(IIII)Z（place/dig 同路径）；Chunk.setTile 内部已含 heightmap 重算
    // （g→f→world.d 观察者区间通知）+tile 移除+onPlace+isModified 脏位，快路径（a(IIII)Z）省不出数量级。
    // 副作用实锤：provider b(II) 对未加载坐标就地生成整 chunk——cap 即 tick 预算限幅，fill-1 计时后议调。
    public static final int MAX_REGION_VOLUME = 4096;

    private static volatile Method setBlock;
    private static volatile Method getBlock;
    private static volatile Method saveWorld;
    private static volatile Method worldInfoM; // b1.7.3：fd.x()Lei（time/seed/spawn 承载体取用器）
    private static volatile Field randSeed; // 仅缓存 setAccessible 结果
    private static volatile Field worldTime;
    private static volatile Field spawnX;
    private static volatile Field spawnY;
    private static volatile Field spawnZ;
    private static volatile Field player;      // World.c（类型=Entity 基类，活体玩家）
    private static volatile Field playerList;  // 档位三回退：World.playerEntities（a1.1.2_01.k）
    private static volatile Class<?> entityClass; // Entity 基类（playerF 型或 entityClassG 装载）
    private static volatile Method setPosRot;  // Entity.b(DDDFF)V
    private static volatile Field ePosX, ePosY, ePosZ;
    private static volatile Field eMotX, eMotY, eMotZ;
    private static volatile Field eYaw, ePitch;
    private static volatile Field eHealth; // 惰性：EntityLiving 子类字段，按实例类解析
    // entitylist [h=] Living 门控探针（b1.9-pre2 转正批；活体批2 重写为 mobClasses 链）：
    // healthF=a 在 pre2 撞三陷阱——TNT(abg).a=fuse public int 误报、EntityPlayerSP(sd).a=mn
    // 非 int 遮蔽、EntityPlayer(uo).a=sleepTimer private int 劫持玩家链就近扫描。
    // 唯 mob 类链（pig=oa 等）直达 EntityLiving 等价类无撞车；healthField 同步走
    // 声明类解析。0327..181 现行为逐点等值（探针 miss=旧玩家链启发式与其同形）；
    // 无 mob 表版本回退原样。
    private static volatile Class<?> livingClassCache;
    // 物品栏面惰性缓存（give/inv 首用解析；ItemStack 类=主槽数组分量类型，零硬编码类名）
    private static volatile Field invField;   // EntityHuman.b（InventoryPlayer）
    private static volatile Field invMain;    // InventoryPlayer.a ItemStack[36]
    private static volatile Field invArmor;   // InventoryPlayer.b ItemStack[4]
    private static volatile Field invCur;     // InventoryPlayer.c int
    private static volatile Method addStack;  // InventoryPlayer.a(ItemStack)Z
    private static volatile Field isCount, isId, isDmg;
    private static volatile Constructor<?> isCtor2, isCtor3;
    private static volatile Field itemRegistry; // i.b public static（按 id 索引）
    // 实体面惰性缓存（spawn-explode-drop 批；仅游戏线程访问，无需并发容器）
    private static volatile Method explode;      // World a(Entity,DDDF)V
    private static volatile Method spawnEntity;  // World a(Entity)V
    private static volatile Constructor<?> itemCtor; // EntityItem (World,DDD,ItemStack)V
    private static volatile Field eIframes;      // Entity.K=heartsLife（惰性，eHealth 同模式）
    private static final Map<String, Constructor<?>> MOB_CTORS = new HashMap<String, Constructor<?>>();
    // tileentity 面惰性缓存（getchest/setchest/getfurnace 首用解析；仅游戏线程访问）
    private static volatile Method teGet;        // World h(III)->TE
    // IInventory 三方法**按 TE 类名缓存**（chest/furnace 异类 Method 对象不通用——无头首跑实锤）：
    // 值={size()I, get(I)Lk;, set(I,Lk;)V}
    private static final Map<String, Method[]> TE_METHODS = new HashMap<String, Method[]>();
    // [L-48k] saveExport 实体腿反查表（账本 §50）：类 FQCN→0413 存档 id 串
    // （MOB_CLASSES 反查+id 表；mob/monster=抽象 kind 不入表——实例类恒为叶）。
    private static final Map<String, String> ENTITY_ID_BY_CLASS = new HashMap<String, String>();
    static {
        Map<String, String> ids = new HashMap<String, String>();
        ids.put("pig", "Pig");
        ids.put("sheep", "Sheep");
        ids.put("spider", "Spider");
        ids.put("skeleton", "Skeleton");
        ids.put("creeper", "Creeper");
        ids.put("zombie", "Zombie");
        ids.put("giant", "Giant");
        ids.put("tnt", "PrimedTnt");
        for (Map.Entry<String, String> e : MOB_CLASSES.entrySet()) {
            String id = ids.get(e.getKey());
            if (id != null) {
                ENTITY_ID_BY_CLASS.put(e.getValue(), id);
            }
        }
    }

    // [E2] 0415 NBT id→kind 反查（saveimport 读回腿消费，账本 §52）
    private static final Map<String, String> ID_TO_KIND = new HashMap<String, String>();
    static {
        for (Map.Entry<String, String> e : MOB_CLASSES.entrySet()) {
            String id = ENTITY_ID_BY_CLASS.get(e.getValue());
            if (id != null && !ID_TO_KIND.containsKey(id)) {
                ID_TO_KIND.put(id, e.getKey());
            }
        }
    }

    // 零取证五 op 批惰性缓存（entitylist 成员 per-instance 解析不入缓存，见方法注释）
    private static volatile Method entityListM;   // World i()/j()List
    private static volatile Method entityListLookup; // EntityList 静态 a(Entity)String（null=槽未钉）
    private static volatile Method playSoundM;    // World a(DDD,String,F,F)V
    private static volatile Method setEntityDeadM;    // World b(Entity)V static（clear 惰性）
    private static volatile Class<?> entityItemClass; // EntityItem instanceof 缓存（clear 惰性）
    private static volatile Method getMeta;
    private static volatile Method setMetaSilent;
    private static volatile Method light6;
    private static volatile Method getLight;
    private static volatile Field observers;  // World.u private List
    private static volatile Field difficulty; // World.d public int
    private static volatile Field rainStr;    // World.rainingStrength F（weather，173=j）
    private static volatile Field thunderStr; // World.thunderingStrength F（173=l）
    private static volatile Method biomeWcm;  // World.a()Lpb;（resolve 期钉，槽 null=跳过）
    // D10 XP/效果面惰性缓存（按玩家实例类解析，eHealth 同模式；仅游戏线程访问）
    private static volatile Field xpField, xpLevelField, xpTotalField, scoreField, xpCooldownField;
    private static volatile Method addEffectM, removeEffectM;
    private static volatile Constructor<?> potionEffectCtor;
    // D11 饥饿面惰性缓存（按 FoodStats 实例类解析 private 字段，setAccessible）
    private static volatile Method foodStatsM;
    private static volatile Field foodLevelField, foodSatField;
    // D13 游戏模式面惰性缓存（WorldInfo.gameType private int）
    private static volatile Field gameTypeField;
    // [L-46] B 档外挂 save 面（era 六件，账本 §39）：setBlock 单刀记脏 chunk 坐标
    // （pack=x<<32|z&0xffffffffL，key=x>>4/z>>4）；仅游戏线程读写（op 全在 tick 边界），
    // TreeSet=导出序确定性。saveFace=反射面惰性缓存（provider/Chunk/NibbleArray 字母）。
    private static final Set<Long> DIRTY_CHUNKS = new TreeSet<Long>();
    // [L-48a] 脏件保留腿（账本 §22⑤ 高危点收口）：LOSG 环数组 slot=x&31|(z&31)<<5
    // 覆盖=旧件脱钩永失。Proxy miss 路径在委托前抓"即将被覆盖槽位"的旧件——
    // 脏且未缓存者五数组引用接管入 RETAINED（旧件脱钩后无人再引用，零拷贝零新钩；
    // 未改件不抓=驱逐无损，靠 48b 噪声种子腿再生）。saveExport 枚举=环∪cache∪RETAINED。
    // TreeMap=导出序确定（pack 升序）。仅游戏线程访问（ProviderHandler 与 op 同线程）。
    private static final Map<Long, Retained> RETAINED = new TreeMap<Long, Retained>();

    /** [L-48a] 被驱逐脏件的数组快照（引用接管，非拷贝）。 */
    static final class Retained {
        int x, z;
        byte[] blocks, data, sky, light, height; // data/sky/light=nibble 展开 byte[16384]
    }

    private static volatile SaveFace saveFace;
    // [L-47] saveimport 会话（§22⑤ LOAD 腿兑现，0313+ 五件）：provider 换 Proxy 后
    // 原 provider（LOSG）与注入缓存的唯一账。仅游戏线程访问（op drain+provider 调用同线程）。
    private static volatile ImportSession importSession;

    static final class ImportSession {
        Object delegate;          // 原 provider（LOSG 实例，Proxy 的下游）
        Object proxy;             // 装在 World.providerF 上的 Proxy(ICPI)
        final Map<Long, Object> cache = new HashMap<Long, Object>(); // pack(x,z)→Chunk
    }

    private static final class SaveFace {
        Field provider;     // World 字段
        Field chunkArray;   // provider Chunk[]（0313+）
        Field chunkMap;     // provider Map（0227）
        Field blocks;       // Chunk byte[32768]
        Field data, sky, blockLight;   // Chunk NibbleArray 字段（0227 null）
        Field height;       // Chunk heightMap byte[256]（0227 null）
        Field nibble;       // NibbleArray 内 byte[]（0227 null）
        Field posX, posZ;   // 0313+=Chunk 坐标字段；0227=Map 键字段（按 key 实例解析）
        Method isAt;        // Chunk isAtLocation (II)Z（0227 null）
        boolean mapMode;    // true=0227（Map<ChunkPosition,Chunk>）
    }
    /** A2 档位一：resolve 逐槽跳 null 后，缓存判据不能再用单槽非空（用完成标志）。 */
    private static volatile boolean resolved;

    /** 签名探测（可在任意线程调用；NoSuchMethod/NoSuchField → UnsupportedOp）。
     *  A2 档位一（spec §3）：null 槽=该面未钉，逐槽跳过不再整块 eager——
     *  0618 缺失面（setmeta/light/getinfo 等）不连坐已钉面（place/dig/tp/save）。 */
    public static synchronized void resolve(Class<?> wc) throws UnsupportedOp {
        if (resolved) {
            return;
        }
        cachedBlockList = null; // 跨代激活防缓存污染（守卫的 Block[] 属当前代 JVM）
        saveFace = null;        // [L-46] 同上：save-export 反射面属当前代
        DIRTY_CHUNKS.clear();   // [L-46] 脏集随世界会话走（换世界=新账）
        RETAINED.clear();      // [L-48a] 保留账同上（跨代数组引用必须脱手）
        importSession = null;   // [L-47] Proxy 会话随世界走（新世界=原生 provider）
        try {
            if (M_SET_BLOCK != null) {
                setBlock = wc.getMethod(M_SET_BLOCK, int.class, int.class, int.class, int.class);
            }
            if (M_GET_BLOCK != null) {
                getBlock = wc.getMethod(M_GET_BLOCK, int.class, int.class, int.class);
            }
            if (M_SAVE_WORLD != null) {
                // 档位二：按表描述符分支（0327 (Z)V / 0618 ()V / 0629 (Liw;)V /
                // a1.1.2_01 (Lnu;)V——el1121-1 翻案后同 0629 单引用型参形）。
                // 参数类名从 desc 解析（"(Liw;)V"→"iw"、"(Lnu;)V"→"nu"），零表外新槽。
                // b1.5_01 断代（W-6 批）：(ZLwr;)V 双参实体无包装——此前落入零参分支
                // 静默错绑 et.a()Lwl;（WCM getter 同形陷阱），补双参分支响亮对榫。
                String sd = T.saveWorldDesc;
                saveWorld = ("(Z)V".equals(sd) || "(Z)Z".equals(sd))
                        ? wc.getDeclaredMethod(M_SAVE_WORLD, boolean.class)
                        : sd != null && sd.startsWith("(ZL") && sd.endsWith(";)V")
                        ? wc.getDeclaredMethod(M_SAVE_WORLD, boolean.class,
                                Class.forName(sd.substring(3, sd.length() - 3)))
                        : sd != null && sd.startsWith("(L") && sd.endsWith(";)V")
                        ? wc.getDeclaredMethod(M_SAVE_WORLD, Class.forName(sd.substring(2, sd.length() - 3)))
                        : wc.getDeclaredMethod(M_SAVE_WORLD);
                saveWorld.setAccessible(true);
            }
            // time/seed/spawn 五槽（b1.7.3 断代分支）：getWorldInfoM 非 null=字段在
            // WorldInfo 返回类型上（ei 字段面全 private javap 实锤——五槽一律
            // getDeclaredField+setAccessible）；null=World 本体现形态（零行为变化）。
            if (M_GET_WORLD_INFO != null) {
                worldInfoM = wc.getMethod(M_GET_WORLD_INFO);
                Class<?> wi = worldInfoM.getReturnType();
                if (F_WORLD_TIME != null) {
                    worldTime = wi.getDeclaredField(F_WORLD_TIME);
                    worldTime.setAccessible(true);
                }
                if (F_RAND_SEED != null) {
                    randSeed = wi.getDeclaredField(F_RAND_SEED);
                    randSeed.setAccessible(true);
                }
                if (F_SPAWN_X != null) {
                    spawnX = wi.getDeclaredField(F_SPAWN_X);
                    spawnX.setAccessible(true);
                }
                if (F_SPAWN_Y != null) {
                    spawnY = wi.getDeclaredField(F_SPAWN_Y);
                    spawnY.setAccessible(true);
                }
                if (F_SPAWN_Z != null) {
                    spawnZ = wi.getDeclaredField(F_SPAWN_Z);
                    spawnZ.setAccessible(true);
                }
            } else {
                // [L-46] era 件 worldTime=private int（0313/0316/0320/0321=j、0325=l、0227=c）——
                // 旧 getField 只认 public，钉 era 槽即 NoSuchField 连坐整块 resolve；
                // 改声明链解析（0327 public 腿等价，行为零变化）。
                if (F_WORLD_TIME != null) {
                    worldTime = declaredField(wc, F_WORLD_TIME);
                }
                if (F_RAND_SEED != null) {
                    randSeed = wc.getDeclaredField(F_RAND_SEED);
                    randSeed.setAccessible(true);
                }
                if (F_SPAWN_X != null) {
                    spawnX = declaredField(wc, F_SPAWN_X);
                }
                if (F_SPAWN_Y != null) {
                    spawnY = declaredField(wc, F_SPAWN_Y);
                }
                if (F_SPAWN_Z != null) {
                    spawnZ = declaredField(wc, F_SPAWN_Z);
                }
            }
            // tp 面：World.c 的类型即 Entity 基类，公开成员 getField/getMethod 直取。
            // 档位三（a1.1.2_01）：World 无玩家直字段——playerEntities 列表回退，
            // Entity 基类经表槽 entityClassG 装载（javap 实锤 World 无 dm 字段，verscan §7）。
            Field pl = null;
            if (F_WORLD_PLAYER != null) {
                pl = wc.getField(F_WORLD_PLAYER);
                player = pl;
                entityClass = pl.getType();
            } else if (F_WORLD_PLAYER_LIST != null) {
                playerList = wc.getField(F_WORLD_PLAYER_LIST);
                if (G_ENTITY_CLASS != null) {
                    entityClass = Class.forName(G_ENTITY_CLASS, false, wc.getClassLoader());
                }
            }
            if (M_SET_POS_ROT != null && entityClass != null) {
                Class<?> ec = entityClass;
                // 档位二：0327 (DDDFF)V 五参 / 0618 (DDD)V 三参。
                // a3-0618-3 活体翻案：0618 a(DDD)V 是 **protected final**——getMethod 只认
                // public 报 NoSuchMethod 并连坐整块 resolve（listops 全堵）。改 getDeclaredMethod：
                // 两版方法均声明于 Entity 基类（=pl.getType()，非实例子类），命中即等价；
                // setAccessible 对 0327 public 版零影响。
                setPosRot = "(DDD)V".equals(T.setPosRotDesc)
                        ? ec.getDeclaredMethod(M_SET_POS_ROT, double.class, double.class, double.class)
                        : ec.getDeclaredMethod(M_SET_POS_ROT, double.class, double.class, double.class,
                                float.class, float.class);
                setPosRot.setAccessible(true);
                ePosX = ec.getField(E_POS_X);
                ePosY = ec.getField(E_POS_Y);
                ePosZ = ec.getField(E_POS_Z);
                eMotX = ec.getField(E_MOT_X);
                eMotY = ec.getField(E_MOT_Y);
                eMotZ = ec.getField(E_MOT_Z);
                eYaw = ec.getField(E_YAW);
                ePitch = ec.getField(E_PITCH);
            }
            // meta/genscatter/difficulty 面
            if (M_GET_META != null) {
                getMeta = wc.getMethod(M_GET_META, int.class, int.class, int.class);
            }
            if (M_SET_META_SILENT != null) {
                setMetaSilent = wc.getMethod(M_SET_META_SILENT, int.class, int.class, int.class, int.class);
            }
            if (M_LIGHT6 != null) {
                light6 = wc.getMethod(M_LIGHT6, int.class, int.class, int.class, int.class);
            }
            if (M_GET_LIGHT != null) {
                getLight = wc.getMethod(M_GET_LIGHT, int.class, int.class, int.class);
            }
            if (F_OBSERVERS != null) {
                observers = wc.getDeclaredField(F_OBSERVERS);
                observers.setAccessible(true);
            }
            if (F_DIFFICULTY != null) {
                difficulty = wc.getField(F_DIFFICULTY);
            }
            if (F_RAIN_STR != null) {
                // b1.7.3 j/l=public 但 b1.8.1 o/q=protected——统一 getDeclaredField+setAccessible
                // （observers 同配方；对 public 字段无回归，setAccessible 系 no-op）
                rainStr = wc.getDeclaredField(F_RAIN_STR);
                rainStr.setAccessible(true);
            }
            if (F_THUNDER_STR != null) {
                thunderStr = wc.getDeclaredField(F_THUNDER_STR);
                thunderStr.setAccessible(true);
            }
            if (M_BIOME_WCM != null) {
                biomeWcm = wc.getMethod(M_BIOME_WCM);
            }
            resolved = true;
        } catch (NoSuchMethodException e) {
            throw new UnsupportedOp("world signatures: " + e);
        } catch (NoSuchFieldException e) {
            throw new UnsupportedOp("world fields: " + e);
        } catch (ClassNotFoundException e) {
            // 0629 档位二：saveWorld 参数类名从 desc 解析（"iw"）——类不存在=表钉错，响亮
            throw new UnsupportedOp("saveWorld param class: " + e);
        }
    }

    /** 档位一守卫（spec §3）：表槽 null=该版本面无此能力→响亮 UnsupportedOp 带槽名。 */
    private static void require(String slot, Object pinned) throws UnsupportedOp {
        if (pinned == null) {
            throw new UnsupportedOp("slot " + slot + " not pinned for " + T.versionId);
        }
    }

    /** [L-46] 声明类链字段解析（era worldTime=private int；对 public 腿等价+setAccessible
     *  no-op，覆盖继承面）。 */
    public static Field declaredField(Class<?> c, String name) throws NoSuchFieldException {
        for (Class<?> k = c; k != null; k = k.getSuperclass()) {
            try {
                Field f = k.getDeclaredField(name);
                f.setAccessible(true);
                return f;
            } catch (NoSuchFieldException e) {
                // 继续爬父链
            }
        }
        throw new NoSuchFieldException(name + " on " + c.getName());
    }

    /** [L-42] 光照冻结写闸：钉了 writeYMax 的版本（0313/0316=126）拒绝 y>上限 的
     *  方块 ID 写。机理=Chunk.setBlockID 对每次变更无条件入队 Sky+Block 两条，
     *  Block 光 y≥128 虚拟层（读恒 15/写钳位跳）永真失配→无限再入队，
     *  updatingLighting 在主循环第一句=无异常永挂（姊妹案 §0-3；放置与破坏
     *  皆触发域 §0-5）。读面不闸=界外读走虚拟层安全。写腿全汇 setBlock
     *  helper（place/dig/fill/replace/getblocks）=单刀全覆盖。 */
    private static void gateWriteY(int y) throws Rejected {
        if (WRITE_Y_MAX != null && y > WRITE_Y_MAX.intValue()) {
            throw new Rejected("y=" + y + " write refused: lighting-freeze gate writeYMax="
                    + WRITE_Y_MAX + " (" + T.versionId + ")");
        }
    }

    /** 玩家获取（档位三建模）：playerF 已钉=直读字段；否则 playerEntities.get(0)
     *  （a1.1.2_01 javap 实锤 World 无玩家字段；单人客户端列表首件=活体玩家，
     *  verscan §7 判决；空表=未载入→与 no-player 同语义 Rejected）。 */
    public static Object worldPlayer(Object world) throws Exception {
        Field pl = player;
        if (pl != null) {
            return pl.get(world);
        }
        if (playerList == null) {
            throw new UnsupportedOp("player face: neither playerF nor playerListF pinned for " + T.versionId);
        }
        List<?> l = (List<?>) playerList.get(world);
        return (l == null || l.isEmpty()) ? null : l.get(0);
    }

    /** setPosRot 调用适配（档位二）：5 参版透传 yaw/pitch；3 参版（0618 a(DDD)V）
     *  直写面不含旋转——调用方已先直写字段，yaw/pitch 未动=等价（spec §3）。 */
    private static void invokeSetPosRot(Object target, double x, double y, double z,
                                        float yaw, float pitch) throws Exception {
        if (setPosRot.getParameterTypes().length == 5) {
            setPosRot.invoke(target, Double.valueOf(x), Double.valueOf(y), Double.valueOf(z),
                    Float.valueOf(yaw), Float.valueOf(pitch));
        } else {
            setPosRot.invoke(target, Double.valueOf(x), Double.valueOf(y), Double.valueOf(z));
        }
    }

    /** b1.7.3 断代：time/seed/spawn 五字段承载体=WorldInfo（fd.x()Lei）；
     *  worldInfoM null=World 本体（0327..b1.2_02 现形态，零行为变化）。 */
    private static Object timeHolder(Object world) throws Exception {
        return worldInfoM == null ? world : worldInfoM.invoke(world);
    }

    // [L-22 Infdev 早期段适配 2026-11-28] 字段类型自适应三腿：
    // 0227-0325 worldTime/seed=**int**（%12000 循环，0327 起才 long）、
    // spawn=**float**（0327 起 int）——long/int/float 统一读写。
    // 既有带零行为变化（getType 分支走原路：long 带=getLong/setLong，
    // int 带=getInt/setInt）。

    private static long getLongV(Field f, Object o) throws Exception {
        Class<?> t = f.getType();
        if (t == Long.TYPE) {
            return f.getLong(o);
        }
        if (t == Float.TYPE) {
            return (long) f.getFloat(o);
        }
        return f.getInt(o);
    }

    private static void setLongV(Field f, Object o, long v) throws Exception {
        Class<?> t = f.getType();
        if (t == Long.TYPE) {
            f.setLong(o, v);
            return;
        }
        if (t == Float.TYPE) {
            f.setFloat(o, (float) v);
            return;
        }
        f.setInt(o, (int) v);
    }

    private static int getIntV(Field f, Object o) throws Exception {
        Class<?> t = f.getType();
        if (t == Float.TYPE) {
            return (int) f.getFloat(o);
        }
        return f.getInt(o);
    }

    private static void setIntV(Field f, Object o, int v) throws Exception {
        Class<?> t = f.getType();
        if (t == Float.TYPE) {
            f.setFloat(o, (float) v);
            return;
        }
        f.setInt(o, v);
    }

    /** [L-48g] double 自适应读（saveExport 玩家坐标腿）：Entity.pos 系字段
     *  float/double 混代（0227 代 float、0327+ 代 double）——getType 分支，
     *  与 getLongV/getIntV 同形；其余类型走 getDouble（非 float/double=异常，
     *  由调用方 try-catch 静默跳过）。 */
    private static double getDoubleV(Field f, Object o) throws Exception {
        Class<?> t = f.getType();
        if (t == Float.TYPE) {
            return f.getFloat(o);
        }
        return f.getDouble(o);
    }

    /** 世界信息快照（op=getinfo，只读）：tick 边界执行=一致读。
     *  [getinfo 种子源批] era 六件（noiseSeedLeg 闸）：WorldInfo.RandomSeed 结构性缺位
     *  （randSeedF 未钉，§52 SAVE 腿判决"游戏内 rand 无 seed 字段不可逆读"）——
     *  真种子源=Perlin 噪声构造流（NoiseSeed 腿），旧码在此 NPE。0327+ 字段面即真源，
     *  行为零变化（补 require 响亮）。未来扩 Classic~Indev=逐件加 noiseSeedLeg 键。
     *  difficultyF era 六件已钉（§53 树+字节码双实锤：GS.difficulty(client.p.u)
     *  每帧→World.difficultySetting，EntityMob 抹杀/EntityPlayer 和平回血消费）。 */
    public static String getInfo(Object world) throws Exception {
        require("difficultyF", F_DIFFICULTY); // 未钉代响亮 UNSUPPORTED（spec §3）
        Object wi = timeHolder(world);
        long time = getLongV(worldTime, wi);
        int sx = getIntV(spawnX, wi);
        int sy = getIntV(spawnY, wi);
        int sz = getIntV(spawnZ, wi);
        int diff = difficulty.getInt(world);
        String head = "time=" + time + " spawnX=" + sx + " spawnY=" + sy + " spawnZ=" + sz;
        if (Boolean.TRUE.equals(T.noiseSeedLeg)) {
            return head + " seed=" + noiseSeedInfo(world) + " difficulty=" + diff;
        }
        require("randSeedF", F_RAND_SEED);
        long seed = getLongV(randSeed, wi);
        return head + " seed=" + seed + " difficulty=" + diff;
    }

    /** [getinfo 种子源批] 统一种子真源快照（getinfo+HUD 共用，仅游戏线程）：
     *  noiseSeedLeg 代（era 六件，未来扩 Classic~Indev 逐件加键）=Perlin 构造流；
     *  其余代=new Random(userSeed) 世代即原生 randSeed 字段（0327+ 真源，
     *  非"记账回显"——用户判决：定位不限噪声腿，只是真源换了字段面）。
     *  只读观测面不炸账：任何失败="unavailable(...)" 注记。 */
    public static String seedInfo(Object world) {
        if (Boolean.TRUE.equals(T.noiseSeedLeg)) {
            return noiseSeedInfo(world);
        }
        try {
            require("randSeedF", F_RAND_SEED);
            return "field " + getLongV(randSeed, timeHolder(world));
        } catch (Throwable t) {
            return "unavailable(" + t.getClass().getSimpleName() + ": " + t.getMessage() + ")";
        }
    }

    /** [getinfo 种子源批] 噪声种子腿快照（仅游戏线程）：provider（Proxy 解回
     *  delegate）→ NoiseSeed.capture。**显示只取主 48bit LCG 种子**（seeds[0]=
     *  首 Perlin 构造期 user seed=世界种子真身，其余流=同链派生态，用户判决
     *  不列表；streams 全量账恒在 saveexport 腿，两账分离）。形状/枚举失败=
     *  "unavailable(...)" 注记（0227 mapMode 噪声腿未取证=本串即取证）。 */
    public static String noiseSeedInfo(Object world) {
        if (T.providerF == null) {
            return "unavailable(no providerF)";
        }
        try {
            SaveFace f = saveFace(world);
            Object prov = f.provider.get(world);
            ImportSession is = importSession;
            if (is != null && prov == is.proxy) {
                prov = is.delegate;
            }
            NoiseSeed.Captured ns = NoiseSeed.capture(prov);
            if (ns.seeds.length == 0) {
                return "unavailable(no streams)";
            }
            return Long.toUnsignedString(ns.seeds[0] & NoiseSeed.MASK48);
        } catch (Throwable t) {
            return "unavailable(" + t.getClass().getSimpleName() + ": " + t.getMessage() + ")";
        }
    }

    /** 设置 worldTime（op=settime）。渲染每帧经 b(F) 实时读，无通知面；返回旧值供回滚。 */
    public static long setTime(Object world, long time) throws Exception {
        Object wi = timeHolder(world);
        long old = getLongV(worldTime, wi);
        setLongV(worldTime, wi, time);
        return old;
    }

    /** 设置出生点（op=setspawn）。唯一消费方=EntityPlayer 构造器，下次进世界生效。 */
    public static void setSpawn(Object world, int x, int y, int z) throws Exception {
        Object wi = timeHolder(world);
        setIntV(spawnX, wi, x);
        setIntV(spawnY, wi, y);
        setIntV(spawnZ, wi, z);
    }

    /**
     * 读列生物群系名（op=getbiome，只读；a1.2.0 起，verscan §8 三锚链）：
     * World.a()Lpb;→pb.a(II)Lfy;→fy.m:String。WCM/biome 方法按**实例类**解析
     * （pb 的 (II) 重载唯一；biome 子类 de/lz/i 继承 public m——getField 达继承公共成员），
     * 零表外类名硬编码。纯数学现算（噪声器 temp/hum→4096 查找表），不触 chunk——
     * 未加载坐标亦返回，无 tick 时序依赖。
     */
    public static String biomeAt(Object world, int x, int z) throws Exception {
        require("biomeWcmM", M_BIOME_WCM);
        Object wcm = biomeWcm.invoke(world);
        Method at = wcm.getClass().getMethod(M_BIOME_AT, int.class, int.class);
        Object biome = at.invoke(wcm, Integer.valueOf(x), Integer.valueOf(z));
        return (String) biome.getClass().getField(F_BIOME_NAME).get(biome);
    }

    /**
     * 传送玩家（op=tp）。复刻游戏 NBT 载入配方（Entity.d←Pos 后调 b(DDDFF)）：
     * 直写 pos=块中心(x+0.5,y,z+0.5)、清 motion（防残留速度拉扯），
     * 再经 setPositionAndRotation 同步 lastTick(d,e,f) 与重建 AABB——与"重进世界恢复位置"同路径。
     * 注意 b() 内部 h=y+u（u=眼偏移 1.62）：脚落 y 平面、眼在 y+1.62，载入配方即如此。
     * 返回旧位供回滚记录。
     */
    public static String tp(Object world, int x, int y, int z) throws Exception {
        Object p = worldPlayer(world);
        if (p == null) {
            throw new Rejected("no-player");
        }
        double ox = ePosX.getDouble(p);
        double oy = ePosY.getDouble(p);
        double oz = ePosZ.getDouble(p);
        float yaw = eYaw.getFloat(p);
        float pitch = ePitch.getFloat(p);
        double nx = x + 0.5;
        double ny = y;
        double nz = z + 0.5;
        ePosX.setDouble(p, nx);
        ePosY.setDouble(p, ny);
        ePosZ.setDouble(p, nz);
        eMotX.setDouble(p, 0.0);
        eMotY.setDouble(p, 0.0);
        eMotZ.setDouble(p, 0.0);
        invokeSetPosRot(p, nx, ny, nz, yaw, pitch); // 档位二：5 参透传/3 参不含旋转
        return "teleported from x=" + ox + " y=" + oy + " z=" + oz
                + " -> x=" + x + " y=" + y + " z=" + z;
    }

    /** time 校验：0327 世界时间从 0 起算，负值无意义（REJECTED）。 */
    public static void validateTime(long time) throws Rejected {
        if (time < 0) {
            throw new Rejected("time must be >= 0: " + time);
        }
    }

    /**
     * 区域校验+归一化（fill/getblocks 共用）：两角各自 validateCoords，
     * min/max 归一，体积（含边界）≤ MAX_REGION_VOLUME（long 乘法防溢出）。
     * 返回 {minX,minY,minZ,maxX,maxY,maxZ}。
     */
    public static int[] normalizeRegion(int x1, int y1, int z1, int x2, int y2, int z2)
            throws Rejected {
        validateCoords(x1, y1, z1);
        validateCoords(x2, y2, z2);
        int mnx = Math.min(x1, x2);
        int mxx = Math.max(x1, x2);
        int mny = Math.min(y1, y2);
        int mxy = Math.max(y1, y2);
        int mnz = Math.min(z1, z2);
        int mxz = Math.max(z1, z2);
        long vol = (long) (mxx - mnx + 1) * (long) (mxy - mny + 1) * (long) (mxz - mnz + 1);
        if (vol > MAX_REGION_VOLUME) {
            throw new Rejected("volume-too-large: " + vol + " > " + MAX_REGION_VOLUME);
        }
        return new int[]{mnx, mny, mnz, mxx, mxy, mxz};
    }

    /**
     * 区域批量写（op=fill）。v1=循环 setBlockWithNotify（取证：快路径省不出数量级，正确性优先）。
     * 零变更（全区域已是同 id）→ NoChange(detail)（映射 NO_CHANGE，跳过 save——磁盘态未动）。
     */
    public static String fill(Object world, int x1, int y1, int z1, int x2, int y2, int z2,
                              int blockId) throws Exception {
        validateBlockId(blockId);
        int[] r = normalizeRegion(x1, y1, z1, x2, y2, z2);
        int changed = 0;
        for (int y = r[1]; y <= r[4]; y++) {
            for (int x = r[0]; x <= r[3]; x++) {
                for (int z = r[2]; z <= r[5]; z++) {
                    if (setBlock(world, x, y, z, blockId)) {
                        changed++;
                    }
                }
            }
        }
        String detail = "filled [" + r[0] + ".." + r[3] + "] [" + r[1] + ".." + r[4] + "] ["
                + r[2] + ".." + r[5] + "] id=" + blockId + " changed=" + changed;
        if (changed == 0) {
            throw new NoChange(detail);
        }
        return detail;
    }

    /**
     * 区域批量读（op=getblocks）。循环 getBlockId（游戏同语义；未加载坐标=provider 就地生成，cap 限幅）。
     * RLE 编码遍历序 y→x→z（y 外层），run 形如 id:count，| 分隔。
     */
    public static String getblocks(Object world, int x1, int y1, int z1, int x2, int y2, int z2)
            throws Exception {
        int[] r = normalizeRegion(x1, y1, z1, x2, y2, z2);
        StringBuilder rle = new StringBuilder("rle=");
        int runId = -1;
        int runLen = 0;
        for (int y = r[1]; y <= r[4]; y++) {
            for (int x = r[0]; x <= r[3]; x++) {
                for (int z = r[2]; z <= r[5]; z++) {
                    int id = getBlockId(world, x, y, z);
                    if (id == runId) {
                        runLen++;
                    } else {
                        if (runLen > 0) {
                            appendRun(rle, runId, runLen);
                        }
                        runId = id;
                        runLen = 1;
                    }
                }
            }
        }
        if (runLen > 0) {
            appendRun(rle, runId, runLen);
        }
        int dx = r[3] - r[0] + 1;
        int dy = r[4] - r[1] + 1;
        int dz = r[5] - r[2] + 1;
        return "getblocks " + dx + "x" + dy + "x" + dz + " " + rle;
    }

    private static void appendRun(StringBuilder rle, int id, int len) {
        if (rle.length() > 4) {
            rle.append('|');
        }
        rle.append(id).append(':').append(len);
    }

    /** 玩家快照（op=getplayer，只读）：pos/motion/rot（tp 轮已 resolve 字段）+ Health（惰性解析，0327=W/0618=Z）。 */
    public static String getPlayer(Object world) throws Exception {
        require("healthF", E_HEALTH); // 档位一守卫（双表已钉，spec §3）
        Object p = worldPlayer(world);
        if (p == null) {
            throw new Rejected("no-player");
        }
        int health = healthField(world, p).getInt(p);
        return "x=" + ePosX.getDouble(p) + " y=" + ePosY.getDouble(p)
                + " z=" + ePosZ.getDouble(p)
                + " motX=" + eMotX.getDouble(p) + " motY=" + eMotY.getDouble(p)
                + " motZ=" + eMotZ.getDouble(p)
                + " yaw=" + eYaw.getFloat(p) + " pitch=" + ePitch.getFloat(p)
                + " health=" + health;
    }

    /**
     * 朝向直写（op=setlook）。Entity m/n=yaw/pitch（public float，tp 轮 setFloat 活体实锤）；
     * 零通知面——渲染/瞄准直读字段（tp 轮 b(DDDFF) 设 m/n 即生效同证）。
     * 协议：整数角度（MiniJson 拒浮点），yaw∈[0,360)、pitch∈[-90,90]。返回旧值供回滚。
     */
    public static String setLook(Object world, int yawDeg, int pitchDeg) throws Exception {
        Object p = worldPlayer(world);
        if (p == null) {
            throw new Rejected("no-player");
        }
        if (yawDeg < 0 || yawDeg >= 360) {
            throw new Rejected("yaw-out-of-range [0,360): " + yawDeg);
        }
        if (pitchDeg < -90 || pitchDeg > 90) {
            throw new Rejected("pitch-out-of-range [-90,90]: " + pitchDeg);
        }
        float oy = eYaw.getFloat(p);
        float op = ePitch.getFloat(p);
        eYaw.setFloat(p, (float) yawDeg);
        ePitch.setFloat(p, (float) pitchDeg);
        return "look yaw " + oy + " -> " + yawDeg + " pitch " + op + " -> " + pitchDeg;
    }

    /**
     * 速度直写（op=setmotion）。Entity j/k/l=motion（public double，tp 轮清速度 setDouble 活体实锤；
     * spec 表"float"系笔误，以代码为准）。mover 每 tick 由 AABB 自愈重算 pos——写速度后物理自洽。
     * 协议：整数千分位（|v|≤10000=±10 格/tick），旧值按千分位回显供回滚。
     * 活体疑点（llm-1 定语义）：站方块上写 vy 是否被 mover 首 tick 碰撞解算清零。
     */
    public static String setMotion(Object world, int vx1000, int vy1000, int vz1000)
            throws Exception {
        Object p = worldPlayer(world);
        if (p == null) {
            throw new Rejected("no-player");
        }
        checkMotionThousandths("vx", vx1000);
        checkMotionThousandths("vy", vy1000);
        checkMotionThousandths("vz", vz1000);
        double ox = eMotX.getDouble(p);
        double oy = eMotY.getDouble(p);
        double oz = eMotZ.getDouble(p);
        eMotX.setDouble(p, vx1000 / 1000.0);
        eMotY.setDouble(p, vy1000 / 1000.0);
        eMotZ.setDouble(p, vz1000 / 1000.0);
        return "motion x=" + Math.round(ox * 1000.0) + " y=" + Math.round(oy * 1000.0)
                + " z=" + Math.round(oz * 1000.0)
                + " -> x=" + vx1000 + " y=" + vy1000 + " z=" + vz1000;
    }

    private static void checkMotionThousandths(String name, int v) throws Rejected {
        if (v < -10000 || v > 10000) {
            throw new Rejected(name + "-out-of-range [-10000,10000] thousandths: " + v);
        }
    }

    /** W 惰性解析（getPlayer/setHealth 共用）：EntityLiving 子类字段，按实例类解析。
     *  b1.9-pre2 断代（build19pre2 表注③）：xx.a=health **private**（javap dump L11444
     *  实锤，181 bz public 形态破裂）——getField miss 走 getDeclaredField 父链回退
     *  +setAccessible（b1.2_02 isDmgF 同配方）；0327..181 public 线 getField 首探即中，
     *  零行为变化。
     *  ⚠️ 活体批1（2026-11-25 W19P2 实跑 ERROR）：pre2 EntityPlayer(sd).a=mn public
     *  非 int，getField("a") 命中遮蔽字段后 getInt 崩——加 int 类型门父链就近扫描。
     *  ⚠️ 活体批2（同窗复跑实锤，类型门仍不够）：玩家链 uo(EntityPlayer).a=sleepTimer
     *  **private int** 在 xx.a=health 之前被就近命中——读/写全落 sleepTimer 面
     *  （entitylist 仅玩家带 [h=0]、mob 全无；sethealth "0->15" 实写睡眠计时器）。
     *  health 声明类必须同时是 mob 祖先：改走 livingClass 探针（mobClasses 类名链）
     *  取声明类字段；探针 miss（无 mob 表版本）回退玩家链就近 int 扫描
     *  （0327..181 现行为——其玩家链无 int 撞车，两径同形）。 */
    private static Field healthField(Object world, Object p) throws UnsupportedOp {
        Field h = eHealth;
        if (h == null) {
            Class<?> living = livingClass(world);
            if (living != null) {
                try {
                    h = living.getDeclaredField(E_HEALTH);
                    h.setAccessible(true);
                } catch (NoSuchFieldException e) {
                    // mob 探针命中声明类但字段消失（理论不可达）——落回退链
                    living = null;
                }
            }
            if (living == null) {
                Class<?> c = p.getClass();
                while (c != null) {
                    try {
                        Field f = c.getDeclaredField(E_HEALTH);
                        if (f.getType() == int.class || f.getType() == Integer.class) {
                            f.setAccessible(true);
                            h = f;
                            break;
                        }
                    } catch (NoSuchFieldException ignore) {
                        // 本类无此名，上溯
                    }
                    c = c.getSuperclass();
                }
            }
            if (h == null) {
                throw new UnsupportedOp("entity health int field not found: " + E_HEALTH);
            }
            eHealth = h;
        }
        return h;
    }

    /** EntityLiving 等价类探针 v2（活体批2 重写；entitylist [h=] 门控+healthField 声明类）：
     *  注册表 mobClasses 类名逐个加载，沿 mob 继承链上溯首个**实例 int** E_HEALTH
     *  声明类。为何不信玩家链（活体批2 实锤）：uo.a=sleepTimer 与 xx.a=health 撞名，
     *  玩家专属链段（acp/sd/uo）的 int 撞车会劫持探针；health 声明类必然同为全部
     *  Living mob 祖先，mob 链无此撞车面。tnt(abg) 链只有 static/无 int a——天然
     *  miss 续下一候选（static 排除：lh.a=private static int 非实体面）。
     *  全 miss=null → 调用方回退旧玩家链启发式（0327..181 现行为零变化）。
     *  命中即缓存（同 JVM 表恒定）。 */
    private static Class<?> livingClass(Object world) {
        Class<?> c = livingClassCache;
        if (c != null) {
            return c;
        }
        if (MOB_CLASSES == null || MOB_CLASSES.isEmpty()) {
            return null;
        }
        ClassLoader rl = world.getClass().getClassLoader();
        for (String fqcn : MOB_CLASSES.values()) {
            if (fqcn == null) {
                continue;
            }
            Class<?> k;
            try {
                k = Class.forName(fqcn, false, rl);
            } catch (ClassNotFoundException e) {
                continue;
            }
            for (; k != null && k != Object.class; k = k.getSuperclass()) {
                try {
                    Field f = k.getDeclaredField(E_HEALTH);
                    if (!java.lang.reflect.Modifier.isStatic(f.getModifiers())
                            && (f.getType() == int.class || f.getType() == Integer.class)) {
                        livingClassCache = k;
                        return k;
                    }
                } catch (NoSuchFieldException e) {
                    // 继续上溯
                }
            }
        }
        return null;
    }

    /** 物品栏面惰性解析（eHealth 同模式）：ItemStack 类取自主槽数组分量类型，零硬编码类名。
     *  A2 拆分（spec §5）：inv 面（读/清）与 give 面（addStack+注册表）解耦——
     *  0618 addStackM null 不连坐 inv/clearinv（锚库 capabilities 对榫：inv=OK）。 */
    private static void resolveInvFace(Object p) throws UnsupportedOp {
        if (invMain != null) {
            return;
        }
        try {
            Field inv = p.getClass().getField(F_INV);
            Class<?> invType = inv.getType();
            Field main = invType.getField(INV_MAIN);
            Class<?> stackType = main.getType().getComponentType();
            if (stackType == null) {
                throw new UnsupportedOp("inventory main not an array: " + main);
            }
            Field armor = invType.getField(INV_ARMOR);
            Field cur = invType.getField(INV_CUR);
            Field cnt = stackType.getField(IS_COUNT);
            Field id = stackType.getField(IS_ID);
            Field dmg;
            try {
                dmg = stackType.getField(IS_DMG);
            } catch (NoSuchFieldException e1) {
                // b1.2_02 断代（详表 §5）：ItemStack(gm).itemDamage=d 为 **private**——
                // getDeclaredField+setAccessible（teBurnF private 先例同配方）；
                // isDmg 读写（inv 快照/drop 对账）全经此 Field 对象。
                dmg = stackType.getDeclaredField(IS_DMG);
                dmg.setAccessible(true);
            }
            Constructor<?> c2;
            try {
                c2 = stackType.getConstructor(int.class, int.class);
            } catch (NoSuchMethodException e2) {
                // b1.2_02 断代（详表 §5）：gm 无 (II)V 构造——容忍 null，
                // 构造走 newStack 配方（(III)V dmg=0 等价，字节码实钉）。
                c2 = null;
            }
            Constructor<?> c3 = stackType.getConstructor(int.class, int.class, int.class);
            invField = inv;
            invMain = main;
            invArmor = armor;
            invCur = cur;
            isCount = cnt;
            isId = id;
            isDmg = dmg;
            isCtor2 = c2;
            isCtor3 = c3;
            if (M_ADDSTACK != null) {
                addStack = invType.getMethod(M_ADDSTACK, stackType);
            }
        } catch (NoSuchFieldException e) {
            throw new UnsupportedOp("inventory fields: " + e);
        } catch (NoSuchMethodException e) {
            throw new UnsupportedOp("inventory signatures: " + e);
        }
    }

    /** ItemStack 构造配方（b1.2_02 断代批，详表 §5）：damage==0 且二参构造健在
     *  （0327..a1.2.0）→(II)V 原配方零变化；二参缺失（isCtor2=null 容忍）或
     *  damage>0 →(III)V（gm 字节码实钉 arg1→c id、arg2→a count、arg3→d dmg，
     *  dmg=0 与 (II)V 等价）。 */
    private static Object newStack(int itemId, int count, int damage) throws Exception {
        if (damage == 0 && isCtor2 != null) {
            return isCtor2.newInstance(Integer.valueOf(itemId), Integer.valueOf(count));
        }
        return isCtor3.newInstance(Integer.valueOf(itemId), Integer.valueOf(count),
                Integer.valueOf(damage));
    }

    /** give 面（addStack+注册表，spec §5）：任一槽 null→UnsupportedOp（give/setarmor/drop 入口守卫）。 */
    private static void resolveGiveFace(Object p) throws UnsupportedOp {
        require("addStackM", M_ADDSTACK);
        require("itemClassG", G_ITEM_CLASS);
        require("itemsF", ITEMS);
        resolveInvFace(p);
        ensureRegistry(p.getClass().getClassLoader());
    }

    /**
     * 给予物品（op=give）。注册表 i.b[] 直索引校验（越界/空洞→游戏侧 a() 即 NPE，必须拒
     * bad-itemid）+ count∈[1,64] + damage∈[0,32767]；damage==0 走 (II)V 否则 (III)V；
     * addStack false=装不下→Rejected inventory-full（原栈未消耗，可 inv 对账）。
     * save 后经 EntityPlayer "Inventory" NBT 落盘（取证：主槽 Slot 0..35、盔甲 100..103）。
     */
    public static String give(Object world, int itemId, int count, int damage) throws Exception {
        Object p = worldPlayer(world);
        if (p == null) {
            throw new Rejected("no-player");
        }
        if (count < 1 || count > 64) {
            throw new Rejected("count-out-of-range [1,64]: " + count);
        }
        if (damage < 0 || damage > 32767) {
            throw new Rejected("dmg-out-of-range [0,32767]: " + damage);
        }
        resolveGiveFace(p);
        Object[] items = (Object[]) itemRegistry.get(null);
        if (itemId < 0 || itemId >= items.length || items[itemId] == null) {
            throw new Rejected("bad-itemid: " + itemId);
        }
        Object stack = newStack(itemId, count, damage);
        boolean fitted = ((Boolean) addStack.invoke(invField.get(p), stack)).booleanValue();
        if (!fitted) {
            throw new Rejected("inventory-full");
        }
        return "gave " + itemId + " x" + count + (damage == 0 ? "" : " dmg=" + damage);
    }

    /** 物品栏快照（op=inv，纯读）：主槽 0..35、盔甲 A0..A3，槽=数量xID[ d伤害]，cur=快捷槽；全空→empty。 */
    public static String inv(Object world) throws Exception {
        Object p = worldPlayer(world);
        if (p == null) {
            throw new Rejected("no-player");
        }
        resolveInvFace(p);
        Object inv = invField.get(p);
        Object[] main = (Object[]) invMain.get(inv);
        Object[] armor = (Object[]) invArmor.get(inv);
        StringBuilder b = new StringBuilder();
        for (int i = 0; i < main.length; i++) {
            if (main[i] != null) {
                if (b.length() > 0) {
                    b.append(' ');
                }
                b.append(i).append('=').append(describeStack(main[i]));
            }
        }
        for (int i = 0; i < armor.length; i++) {
            if (armor[i] != null) {
                if (b.length() > 0) {
                    b.append(' ');
                }
                b.append('A').append(i).append('=').append(describeStack(armor[i]));
            }
        }
        if (b.length() == 0) {
            return "empty";
        }
        b.append(" cur=").append(invCur.getInt(inv));
        return b.toString();
    }

    private static String describeStack(Object s) throws Exception {
        String r = isCount.getInt(s) + "x" + isId.getInt(s);
        int dmg = isDmg.getInt(s);
        if (dmg != 0) {
            r += " d" + dmg;
        }
        return r;
    }

    /**
     * 血量直写（op=sethealth）。W 直写绕过 b(I)V 治疗钳制（20 上限；死亡中不治疗）
     * →op 侧自校验 0..20，越界拒绝而非截断；HUD 每帧直读 W→即时生效。
     * 置 0=原版死亡流程接管（deathTicks→死亡屏→按钮重生），agent 不代打 respawn；
     * 持久化 0 后重进=载入 Health=0 再次死亡屏（原版语义，不特殊处理）。
     */
    public static String setHealth(Object world, int health) throws Exception {
        require("healthF", E_HEALTH); // 档位一守卫（双表已钉，spec §3）
        Object p = worldPlayer(world);
        if (p == null) {
            throw new Rejected("no-player");
        }
        if (health < 0 || health > 20) {
            throw new Rejected("health-out-of-range [0,20]: " + health);
        }
        Field h = healthField(world, p);
        int old = h.getInt(p);
        h.setInt(p, health);
        return "health " + old + " -> " + health;
    }

    /** 实体面惰性解析（物品栏面同模式）：Entity 基类=player 字段声明类型，零硬编码 FQCN。
     *  A2 档位一（spec §3）：explodeM/spawnEntityM 两槽独立可空——null 槽逐槽跳过不连坐
     *  （0607 活体实锤：仅钉 spawnEntityM 时 getMethod(null) 裸 NPE 堵死 spawn）。
     *  调用方各自 require 本槽后解引用。 */
    private static void resolveEntity(Object world) throws UnsupportedOp {
        boolean needExplode = M_EXPLODE != null && explode == null;
        boolean needSpawn = M_SPAWN_ENTITY != null && spawnEntity == null;
        if (!needExplode && !needSpawn) {
            return;
        }
        try {
            Class<?> wc = world.getClass();
            Class<?> ec = entityClass;
            if (ec == null) {
                throw new UnsupportedOp("entity class not resolved for " + T.versionId);
            }
            if (needExplode) {
                explode = wc.getMethod(M_EXPLODE, ec,
                        double.class, double.class, double.class, float.class);
            }
            if (needSpawn) {
                spawnEntity = wc.getMethod(M_SPAWN_ENTITY, ec);
            }
        } catch (NoSuchMethodException e) {
            throw new UnsupportedOp("entity surface: " + e);
        }
    }

    /**
     * 爆炸（op=explode）。createExplosion(null,x,y,z,(float)size)——source=null 零 NPE
     * （区域取实体判等实锤），但**伤害不豁免玩家**（原版语义，实跑远距离戒律见 spec §4）；
     * size∈[0,10] 整数入参（MiniJson 整数子集），越界拒绝。破坏方块进方块表→save 落盘。
     */
    public static String explode(Object world, int x, int y, int z, int size) throws Exception {
        // [§52 修复批三·爆炸腿] era（0227/0313）World 无 createExplosion（全树无
        // Explosion 类，TNT 到期只 setEntityDead）——explodeM 未钉且实体面活=走
        // ReimplCore.explode 复刻（球内清方块+"explode"粒子，EntityExplodeFX 活腿）。
        // [0316 接入] 0316 树亦无 createExplosion（0320 才有）——爆炸面槽钉齐
        // （explodeActive）同路移植腿，入世/目标腿自动切原生式。
        boolean eraBoom = M_EXPLODE == null
                && (ReimplCore.active() || ReimplCore.explodeActive());
        if (!eraBoom) {
            require("explodeM", M_EXPLODE); // 0618 未钉→UNSUPPORTED（spec §3）
        }
        if (size < 0 || size > 10) {
            throw new Rejected("size-out-of-range [0,10]: " + size);
        }
        if (eraBoom) {
            return ReimplExplosion.explode(world, x, y, z, size);
        }
        resolveEntity(world);
        explode.invoke(world, null,
                Double.valueOf(x), Double.valueOf(y), Double.valueOf(z), Float.valueOf(size));
        return "exploded at " + x + "," + y + "," + z + " size=" + size;
    }

    /**
     * 生成实体（op=spawn）。白名单七 kind（混淆类表 spec §1）；配方=构造(World)→
     * setPosRot(x+0.5,y,z+0.5,0,0)（tnt float 构造已定位，同调用无害幂等）→spawnEntityInWorld
     * （加入即活，主循环每 tick 遍历）；**0327 实体不落盘=恒临时态**（存退即失，save 忽略）。
     */
    public static String spawn(Object world, String kind, int x, int y, int z) throws Exception {
        // D8 kind 大小写归一化（"Pig"→"pig"；表键恒 lowercase）
        kind = kind.trim().toLowerCase(java.util.Locale.ROOT);
        // [E2 工程二] era 双轨分支（账本 §52）：0227/0313 无 spawnEntityInWorld（三重死
        // 面 §25）——构造→手置→入 agent 权威表+EntityMap 网格镜像，渲染/查询腿零注入
        // 自然命中。门控=spawnEntityM 未钉且 entityMapClassG 已钉（其余版本行为零变化）。
        boolean era = M_SPAWN_ENTITY == null && ReimplCore.active();
        if (!era) {
            require("spawnEntityM", M_SPAWN_ENTITY); // 0618 未钉→UNSUPPORTED（spec §3）
        }
        if (MOB_CLASSES.isEmpty()) {
            // 空表=版本面无实体表（档位一），非参数错——响亮报槽名不报 bad-kind
            throw new UnsupportedOp("slot mobClasses not pinned for " + T.versionId);
        }
        String fqcn = MOB_CLASSES.get(kind);
        if (fqcn == null) {
            throw new Rejected("bad-kind: " + kind);
        }
        resolveEntity(world);
        boolean tnt = "tnt".equals(kind);
        if ("arrow".equals(kind)) {
            // [E2 箭腿] 0313/0227 EntityArrow 仅射手形构造 (World,EntityLiving)——
            // 射手=player（箭从眼位沿视线出膛）→入双轨=渲染(RM 注 RenderArrow)/
            // 物理/落地摘除(onUpdate inData 死路)全自然。非 era 版无此配方=拒。
            if (!era) {
                throw new Rejected("arrow-spawn-era-only");
            }
            Object pl = worldPlayer(world);
            if (pl == null) {
                throw new Rejected("no-player");
            }
            Class<?> wc = world.getClass();
            Class<?> ac = Class.forName(fqcn, false, wc.getClassLoader());
            Constructor<?> ac2 = null;
            for (Constructor<?> cc : ac.getConstructors()) {
                Class<?>[] pt = cc.getParameterTypes();
                if (pt.length == 2 && pt[0] == wc && pt[1].isInstance(pl)) {
                    ac2 = cc;
                    break;
                }
            }
            if (ac2 == null) {
                throw new UnsupportedOp("arrow ctor (World,EntityLiving) absent");
            }
            Object ar = ac2.newInstance(world, pl);
            ReimplCore.register(world, ar);
            return "spawned arrow from player facing (era-grid)";
        }
        Constructor<?> ctor = MOB_CTORS.get(kind);
        if (ctor == null) {
            try {
                Class<?> wc = world.getClass();
                Class<?> mc = Class.forName(fqcn, false, wc.getClassLoader());
                if (tnt) {
                    try {
                        ctor = mc.getConstructor(wc, float.class, float.class, float.class);
                    } catch (NoSuchMethodException e1) {
                        // b1.2_02 断代（详表 §4）：EntityTNTPrimed(mb)=(dn,DDD)V 非历代
                        // FFF（0327..a1.2.0 fuse 内置配方）——fallback 三 double 参构造。
                        ctor = mc.getConstructor(wc, double.class, double.class, double.class);
                    }
                } else {
                    ctor = mc.getConstructor(wc);
                }
            } catch (ClassNotFoundException e) {
                throw new UnsupportedOp("mob class: " + e);
            } catch (NoSuchMethodException e) {
                throw new UnsupportedOp("mob ctor: " + e);
            }
            MOB_CTORS.put(kind, ctor);
        }
        Object ent;
        if (tnt) {
            if (ctor.getParameterTypes()[1] == double.class) {
                ent = ctor.newInstance(world, Double.valueOf(x + 0.5), Double.valueOf(y),
                        Double.valueOf(z + 0.5));
            } else {
                ent = ctor.newInstance(world, Float.valueOf(x + 0.5f), Float.valueOf(y),
                        Float.valueOf(z + 0.5f));
            }
        } else {
            ent = ctor.newInstance(world);
        }
        applyResurrectedCtorState(world, kind, ent); // [L-48k] 复活件手置（见注）
        if (era && !tnt) {
            // [E2 贴地腿] 活测实锤：调用方给的 y 可卡在实心岩=实体埋石里——
            // 卡块时向上找空腔（tnt 起爆件按精确坐标，不贴地）。
            y = ReimplCore.snapGround(world, x, y, z);
        }
        invokeSetPosRot(ent, x + 0.5, y, z + 0.5, 0f, 0f); // 档位二参长适配
        if (era) {
            ReimplSpawn.setupResurrected(world, kind, ent); // [E2] texture 覆写+setSize
            ReimplCore.register(world, ent);               // 入双轨
            return "spawned " + kind + " at " + x + "," + y + "," + z + " (era-grid)";
        }
        spawnEntity.invoke(world, ent);
        return "spawned " + kind + " at " + x + "," + y + "," + z;
    }

    // [L-48k] NEW_CTOR 复活件手置表（账本 §50，用户判决③）：合成构造器=四指令
    // 只调 super，叶类构造体内 width/height/heartsLife 赋值全失——按活体锚补置。
    // 锚源=本批 javap 0316 实锤 + 姊妹案卷 §19 giant 活体锚（字段字母 v=width/
    // w=height 六件恒，0227/0313/0316 javap 全核；heartsLife=EntityLiving healthF）。
    // skeleton/creeper/zombie=链默认(0.6/1.8, W=20)无置；giant 只补 W=200
    // （修 §25/§30"Giant noctor h=20"缺口）。门控=激活钩组含对应 CTOR 键
    // （HookTargets.hasHookId 统一覆盖硬编码组与 JSON 组）；0227/0313 六叶
    // spawn 值腿待工程二接通，本批=机制就位。手置失败静默（best-effort，
    // 不炸 spawn 主腿）。
    private static final Map<String, float[]> RESURRECT_WH = new HashMap<String, float[]>();
    static {
        RESURRECT_WH.put("pig", new float[]{0.9f, 0.9f});
        RESURRECT_WH.put("sheep", new float[]{0.9f, 1.3f});
        RESURRECT_WH.put("spider", new float[]{1.4f, 0.9f});
    }

    private static void applyResurrectedCtorState(Object world, String kind, Object ent) {
        float[] wh = RESURRECT_WH.get(kind);
        if (wh != null && HookTargets.hasHookId(kind + "-ctor")
                && T.widthF != null && T.heightF != null) {
            try {
                Class<?> ec = ent.getClass();
                ec.getField(T.widthF).setFloat(ent, wh[0]);
                ec.getField(T.heightF).setFloat(ent, wh[1]);
            } catch (Exception ignore) {
                // 字段面不可达=不手置（宁缺勿错值）
            }
        }
        if ("giant".equals(kind) && HookTargets.hasHookId(HookTargets.GIANT_CTOR)) {
            try {
                healthField(world, ent).setInt(ent, 200);
            } catch (Exception ignore) {
                // health 面不可达=保持链默认
            }
        }
    }

    /**
     * [E2] era 读回腿（账本 §52）：chunk dat Entities（0415 键形）→id 反查 kind→
     * 复活构造（同 spawn 配方）→Pos/Motion/Rotation/Health 回填→入双轨。
     * 未知 id/形制不符件=跳过计数（调用方回显账）。仅游戏线程。
     */
    private static int eraReadbackEntities(Object world, java.util.List<?> ents) {
        int n = 0;
        for (Object o : ents) {
            if (!(o instanceof Map)) {
                continue;
            }
            Map<?, ?> c = (Map<?, ?>) o;
            Object id = c.get("id");
            String kind = id instanceof String ? ID_TO_KIND.get((String) id) : null;
            if (kind == null) {
                continue;
            }
            double[] pos = numTriple(c.get("Pos"));
            if (pos == null) {
                continue;
            }
            try {
                String fqcn = MOB_CLASSES.get(kind);
                boolean tnt = "tnt".equals(kind);
                Constructor<?> ctor = MOB_CTORS.get(kind);
                if (ctor == null) {
                    Class<?> wc = world.getClass();
                    Class<?> mc = Class.forName(fqcn, false, wc.getClassLoader());
                    if (tnt) {
                        ctor = mc.getConstructor(wc, float.class, float.class, float.class);
                    } else {
                        ctor = mc.getConstructor(wc);
                    }
                    MOB_CTORS.put(kind, ctor);
                }
                Object ent = tnt
                        ? ctor.newInstance(world, Float.valueOf((float) pos[0]),
                                Float.valueOf((float) pos[1]), Float.valueOf((float) pos[2]))
                        : ctor.newInstance(world);
                applyResurrectedCtorState(world, kind, ent);
                float[] rot = numPair(c.get("Rotation"));
                invokeSetPosRot(ent, pos[0], pos[1], pos[2],
                        rot != null ? rot[0] : 0f, rot != null ? rot[1] : 0f);
                double[] mot = numTriple(c.get("Motion"));
                if (mot != null) {
                    Class<?> ec = ent.getClass();
                    ec.getField(E_MOT_X).setDouble(ent, mot[0]);
                    ec.getField(E_MOT_Y).setDouble(ent, mot[1]);
                    ec.getField(E_MOT_Z).setDouble(ent, mot[2]);
                }
                Object hp = c.get("Health");
                if (hp instanceof Number) {
                    try {
                        healthField(world, ent).setInt(ent, ((Number) hp).intValue());
                    } catch (Exception ignore) {
                        // health 面 miss=省略（坐标/登记不受连坐）
                    }
                }
                if (ReimplCore.active()) {
                    ReimplSpawn.setupResurrected(world, kind, ent); // 双轨 texture+setSize
                    ReimplCore.register(world, ent);               // 入双轨
                } else {
                    spawnEntity.invoke(world, ent); // 原生世代：入 loadedEntityList，
                    // 渲染/物理/tick 全交原版（0316+ import 回灌腿）
                }
                n++;
            } catch (Exception ignore) {
                // 单件形制/反射失败=跳过计数（宁缺勿炸会话）
            }
        }
        return n;
    }

    /**
     * 掉落物实体（op=drop）。count/dmg/注册表校验复用 give 面（同序同串）；
     * EntityItem(World,DDD,ItemStack) 构造（位置=格中心）→spawnEntityInWorld；
     * 实体不落盘=save 忽略（同 spawn）；走近由原版拾取面收起（addStack 同规则）。
     */
    public static String drop(Object world, int itemId, int count, int damage, int x, int y, int z)
            throws Exception {
        // [E2 掉落物腿] era（0227/0313）无 spawnEntityInWorld=原 require 恒拒——
        // EntityItem 构造 (World,DDD,ItemStack) 两版树同形活件（a.c.c.b），
        // 入双轨=渲染(RM 注 RenderItem)/物理/拾取腿全自然。非 era 判决不变。
        boolean eraDrop = M_SPAWN_ENTITY == null && ReimplCore.active();
        if (!eraDrop) {
            require("spawnEntityM", M_SPAWN_ENTITY); // 0618 未钉→UNSUPPORTED（spec §3）
        }
        Object p = worldPlayer(world);
        if (p == null) {
            throw new Rejected("no-player");
        }
        if (count < 1 || count > 64) {
            throw new Rejected("count-out-of-range [1,64]: " + count);
        }
        if (damage < 0 || damage > 32767) {
            throw new Rejected("dmg-out-of-range [0,32767]: " + damage);
        }
        if (eraDrop) {
            // era 不承载 give 面/注册表校验（addStackM/itemClassG 未钉）——直构
            // ItemStack（itemStackClassG (II)/(III)V 两版 tiny 活件）+EntityItem 入双轨。
            ClassLoader cl = world.getClass().getClassLoader();
            Class<?> isC = Class.forName(T.itemStackClassG, false, cl);
            Object stack;
            Constructor<?> c2;
            try {
                c2 = isC.getConstructor(int.class, int.class);
            } catch (NoSuchMethodException e2) {
                c2 = null;
            }
            if (damage == 0 && c2 != null) {
                stack = c2.newInstance(Integer.valueOf(itemId), Integer.valueOf(count));
            } else {
                stack = isC.getConstructor(int.class, int.class, int.class).newInstance(
                        Integer.valueOf(itemId), Integer.valueOf(count), Integer.valueOf(damage));
            }
            Constructor<?> itemCtor = Class.forName(G_ITEM_ENTITY, false, cl).getConstructor(
                    world.getClass(), double.class, double.class, double.class, isC);
            // [§52 修复批三] 贴地腿：era drop 此前直用命令 y=埋地不可见（活测实锤
            // EntityItem@64.125 vs 地表 67）——复用 spawn 面 snapGround 校正。
            y = ReimplCore.snapGround(world, x, y, z);
            Object ent = itemCtor.newInstance(world,
                    Double.valueOf(x + 0.5), Double.valueOf(y), Double.valueOf(z + 0.5), stack);
            ReimplCore.register(world, ent);
            return "dropped " + itemId + " x" + count + (damage == 0 ? "" : " dmg=" + damage)
                    + " at " + x + "," + y + "," + z + " (era-grid)";
        }
        resolveGiveFace(p);
        Object[] items = (Object[]) itemRegistry.get(null);
        if (itemId < 0 || itemId >= items.length || items[itemId] == null) {
            throw new Rejected("bad-itemid: " + itemId);
        }
        Object stack = newStack(itemId, count, damage);
        resolveEntity(world);
        if (itemCtor == null) {
            try {
                Class<?> wc = world.getClass();
                Class<?> ic = Class.forName(G_ITEM_ENTITY, false, wc.getClassLoader());
                itemCtor = ic.getConstructor(wc, double.class, double.class, double.class,
                        stack.getClass());
            } catch (ClassNotFoundException e) {
                throw new UnsupportedOp("item entity class: " + e);
            } catch (NoSuchMethodException e) {
                throw new UnsupportedOp("item entity ctor: " + e);
            }
        }
        Object ent = itemCtor.newInstance(world,
                Double.valueOf(x + 0.5), Double.valueOf(y), Double.valueOf(z + 0.5), stack);
        if (eraDrop) {
            ReimplCore.register(world, ent);
            return "dropped " + itemId + " x" + count + (damage == 0 ? "" : " dmg=" + damage)
                    + " at " + x + "," + y + "," + z + " (era-grid)";
        }
        spawnEntity.invoke(world, ent);
        return "dropped " + itemId + " x" + count + (damage == 0 ? "" : " dmg=" + damage)
                + " at " + x + "," + y + "," + z;
    }

    /**
     * 免伤窗口（op=invulnerable）。写 Entity.K=heartsLife（原版 i-frame 计时器）——
     * EntityPlayer.attackEntityFrom 入口 `K>10 → return false` **拒绝全部伤害源**
     * （近战/箭/火焰/坠落/虚空/爆炸同走单入口，实锤见常量区注释）；每 tick 自减 1，
     * ticks≥11=免疫窗口、0=取消（32767≈27 分钟）；HUD 副作用=心闪烁（仅视觉）。
     * 瞬态：heartsLife 不进 NBT，save 无作用。
     */
    public static String invulnerable(Object world, int ticks) throws Exception {
        require("iframesF", E_IFRAMES); // 0618 未钉→UNSUPPORTED（spec §3）
        Object p = worldPlayer(world);
        if (p == null) {
            throw new Rejected("no-player");
        }
        if (ticks < 0 || ticks > 32767) {
            throw new Rejected("ticks-out-of-range [0,32767]: " + ticks);
        }
        Field f = eIframes;
        if (f == null) {
            try {
                f = p.getClass().getField(E_IFRAMES);
            } catch (NoSuchFieldException e) {
                throw new UnsupportedOp("entity iframes field: " + e);
            }
            eIframes = f;
        }
        int old = f.getInt(p);
        f.setInt(p, ticks);
        return "iframes " + old + " -> " + ticks;
    }

    /**
     * TE 句柄：World h(III)=getBlockTileEntity（惰性）。**0327 原版地雷（te-1 实跑+字节码双实锤）**：
     * Chunk.d(III) map miss 走重建路径 `Block.blocksList[getBlockId].d(...)`——TE 缺失且方块=空气
     * （id 0，blocksList[0]=null）时该处 **NPE**（游戏自身只在非空气容器块查询，从不踩）。
     * 判决：InvocationTargetException(cause=NPE) 映射 Rejected `no-tileentity`（语义=TE 不在，
     * 协议面不露 ERROR）；其余 ITE 原样上抛（真内部错误仍响亮失败）。
     */
    private static Object teHandle(Object world, int x, int y, int z) throws Exception {
        Method get = teGet;
        if (get == null) {
            try {
                get = world.getClass().getMethod(M_TE_GET, int.class, int.class, int.class);
            } catch (NoSuchMethodException e) {
                throw new UnsupportedOp("tileentity get: " + e);
            }
            teGet = get;
        }
        Object te;
        try {
            te = get.invoke(world, Integer.valueOf(x), Integer.valueOf(y), Integer.valueOf(z));
        } catch (java.lang.reflect.InvocationTargetException ite) {
            if (ite.getCause() instanceof NullPointerException) {
                throw new Rejected("no-tileentity");
            }
            throw ite;
        }
        if (te == null) {
            throw new Rejected("no-tileentity");
        }
        return te;
    }

    /**
     * IInventory 三方法惰性解析（实例类直取，不取接口对象——javac 结构限制案，spec §3.2）。
     * **按 TE 类名缓存**：chest/furnace 是不同类，Method 对象不可跨类 invoke（无头首跑实锤）。
     * 返回 {size()I, get(I)Lk;, set(I,Lk;)V}；ItemStack 字段/构造器全局共享（唯一类）。
     */
    private static Method[] resolveTe(Object te) throws UnsupportedOp {
        // 档位一（spec §3）：0618 teGetM 有值但 IInventory 三方法未钉——
        // getchest/setchest/getfurnace 在此响亮（锚库三件 unconfirmed 对榫）
        require("invSizeM", M_INV_SIZE);
        require("invGetM", M_INV_GET);
        require("invSetM", M_INV_SET);
        String key = te.getClass().getName();
        Method[] cached = TE_METHODS.get(key);
        if (cached != null) {
            return cached;
        }
        try {
            Class<?> tc = te.getClass();
            Method size = tc.getMethod(M_INV_SIZE);
            Method get = tc.getMethod(M_INV_GET, int.class);
            Class<?> stackType = get.getReturnType();
            Method set = tc.getMethod(M_INV_SET, int.class, stackType);
            if (isCount == null) {
                // h10 批（活体 173 实锤双翻案）：①itemDamage 在 iz/ul/ii 系 **private**
                // （getField 只认 public→NoSuchFieldException: d）——改 getDeclaredField+
                // setAccessible，同玩家链 resolveInvFace 配方（public 线 0327..181 行为
                // 不变——getDeclaredField 对 public 同样命中）；②(II)V 构造缺失断代
                // （173 iz 无二参构造）——同 L820 容忍 null，newStack (III)V dmg=0 等价；
                // ③解析**原子化**：全成才提交缓存（活体次生 NPE=旧码先置 isCount 再炸
                // isDmg，半初始化缓存令后续调用跳过解析、isDmg 恒 null）。
                Field fCnt = stackType.getDeclaredField(IS_COUNT);
                Field fId = stackType.getDeclaredField(IS_ID);
                Field fDmg = stackType.getDeclaredField(IS_DMG);
                Constructor<?> c2;
                try {
                    c2 = stackType.getConstructor(int.class, int.class);
                } catch (NoSuchMethodException e2) {
                    c2 = null;
                }
                Constructor<?> c3 = stackType.getConstructor(int.class, int.class, int.class);
                fCnt.setAccessible(true);
                fId.setAccessible(true);
                fDmg.setAccessible(true);
                isCount = fCnt;
                isId = fId;
                isDmg = fDmg;
                isCtor2 = c2;
                isCtor3 = c3;
            }
            Method[] m = new Method[] { size, get, set };
            TE_METHODS.put(key, m);
            return m;
        } catch (NoSuchMethodException e) {
            throw new UnsupportedOp("inventory interface: " + e);
        } catch (NoSuchFieldException e) {
            throw new UnsupportedOp("stack fields: " + e);
        }
    }

    /** 注册表惰性解析独立件（TE 面零 player 依赖；与 resolveInvFace 同 classloader 同字段）。 */
    private static void ensureRegistry(ClassLoader cl) throws UnsupportedOp {
        if (itemRegistry != null) {
            return;
        }
        require("itemClassG", G_ITEM_CLASS); // 0618 null→响亮（give 面，spec §5）
        require("itemsF", ITEMS);
        try {
            Class<?> itemClass = Class.forName(G_ITEM_CLASS, false, cl);
            itemRegistry = itemClass.getField(ITEMS);
        } catch (ClassNotFoundException e) {
            throw new UnsupportedOp("item registry class: " + e);
        } catch (NoSuchFieldException e) {
            throw new UnsupportedOp("item registry field: " + e);
        }
    }

    private static String describeInv(Object te, Method[] inv) throws Exception {
        int size = ((Integer) inv[0].invoke(te)).intValue();
        StringBuilder b = new StringBuilder();
        for (int i = 0; i < size; i++) {
            Object s = inv[1].invoke(te, Integer.valueOf(i));
            if (s != null) {
                if (b.length() > 0) {
                    b.append(' ');
                }
                b.append(i).append('=').append(describeStack(s));
            }
        }
        return b.length() == 0 ? "empty" : b.toString();
    }

    /** 容器快照（op=getchest，IInventory 通用面=chest/furnace 皆可）：slots=N 槽=数量xID[ d伤害]；纯读。 */
    public static String getInv(Object world, int x, int y, int z) throws Exception {
        if (M_TE_GET == null && ReimplContainers.active()) {
            return ReimplContainers.opGet(world, x, y, z); // [E1] era 登记表面（§52）
        }
        Object te = teHandle(world, x, y, z);
        Method[] inv = resolveTe(te);
        int size = ((Integer) inv[0].invoke(te)).intValue();
        return "slots=" + size + " " + describeInv(te, inv);
    }

    /**
     * 容器写槽（op=setchest）。slot∈[0,size)；clear=true 置空槽（与 itemId/count 互斥，clear 优先）；
     * 否则校验复用 give 面同序同串（count→dmg→bad-itemid，**TE 面零 player 依赖**=ensureRegistry）；
     * setInventorySlotContents **直替换无合并**（原版语义，spec §4）。写侧持久=TE 随 chunk TileEntities。
     */
    public static String setInv(Object world, int x, int y, int z, int slot,
            int itemId, int count, int damage, boolean clear) throws Exception {
        if (M_TE_GET == null && ReimplContainers.active()) {
            return ReimplContainers.opSet(world, x, y, z, slot, itemId, count, damage, clear);
        }
        Object te = teHandle(world, x, y, z);
        Method[] inv = resolveTe(te);
        int size = ((Integer) inv[0].invoke(te)).intValue();
        if (slot < 0 || slot >= size) {
            throw new Rejected("slot-out-of-range [0," + size + "): " + slot);
        }
        Object stack = null;
        String what;
        if (clear) {
            what = "cleared";
        } else {
            if (count < 1 || count > 64) {
                throw new Rejected("count-out-of-range [1,64]: " + count);
            }
            if (damage < 0 || damage > 32767) {
                throw new Rejected("dmg-out-of-range [0,32767]: " + damage);
            }
            ensureRegistry(world.getClass().getClassLoader());
            Object[] items = (Object[]) itemRegistry.get(null);
            if (itemId < 0 || itemId >= items.length || items[itemId] == null) {
                throw new Rejected("bad-itemid: " + itemId);
            }
            stack = newStack(itemId, count, damage);
            what = "<- " + itemId + " x" + count + (damage == 0 ? "" : " dmg=" + damage);
        }
        inv[2].invoke(te, Integer.valueOf(slot), stack);
        return "setchest " + x + "," + y + "," + z + " slot=" + slot + " " + what;
    }

    /**
     * 熔炉态（op=getfurnace）。类型判=字段面（f/h 仅 Furnace 类存在且系 **private**——
     * getDeclaredField+setAccessible，randSeed 先例；getInvName 系原版笔误不可信）：
     * NoSuchField→Rejected not-furnace；输出 burn/cook/burning+3 槽（0 料/1 燃/2 产）。纯读。
     */
    public static String getFurnace(Object world, int x, int y, int z) throws Exception {
        if (M_TE_GET == null && ReimplContainers.active()) {
            return ReimplContainers.opFurnace(world, x, y, z); // [E1] era 登记表面（§52）
        }
        require("teBurnF", F_TE_BURN); // 0618 未钉→UNSUPPORTED（spec §3）
        require("teCookF", F_TE_COOK);
        Object te = teHandle(world, x, y, z);
        Method[] inv = resolveTe(te);
        Field burn;
        Field cook;
        try {
            burn = te.getClass().getDeclaredField(F_TE_BURN);
            cook = te.getClass().getDeclaredField(F_TE_COOK);
        } catch (NoSuchFieldException e) {
            throw new Rejected("not-furnace");
        }
        // T7 批（无头窗 2026-11-26）pre2 撞名实锤防线：fv.a=**boolean** numPlayersUsing
        // 撞 teBurnF="a"——getDeclaredField 命中非 int 字段时 getInt 会
        // IllegalArgumentException 逃逸（0327 无此形，healthField int 门同配方）。
        if (burn.getType() != int.class || cook.getType() != int.class) {
            throw new Rejected("not-furnace");
        }
        burn.setAccessible(true);
        cook.setAccessible(true);
        int b = burn.getInt(te);
        int c = cook.getInt(te);
        return "furnace burn=" + b + " cook=" + c + " burning=" + (b > 0) + " " + describeInv(te, inv);
    }

    /**
     * 实体清单（op=entitylist，纯读=spawn/drop 的账面对账面）。World i()/j()List 遍历。
     * kind 双轨（EntityList 双轨批 2026-11-14）：主面=EntityList 静态查表 a(Entity)String
     * （注册名=存档 id 同一命名体系，public static 零访问权限麻烦）；miss（玩家等未注册件）
     * →per-instance entityTypeM fallback；再 miss→类简名保底。0327 查表槽 null=纯 fallback
     * 链=改钉批现行为零变化。pos/health 全 **per-instance** 解析——Entity 面缓存 Field/Method
     * 跨类复用是 TE 按类缓存同族坑（假类/真 Painting 非缓存声明类子类即抛
     * IllegalArgumentException），per-instance getField/findDeclaredMethod 走继承链。
     * healthF 双表已钉（0327=W/0618=Z 补钉批）；字段缺失（非 Living，如 Painting/Item）→省略
     * health。输出 `N=kind@x,y,z[h=H] ...`；
     * 空表→`none`。
     */
    public static String entityList(Object world) throws Exception {
        // [E2] era 分支（账本 §52）：0227/0313 World 无实体列表面（M_ENTITY_LIST 未钉）
        // →agent 权威表遍历；kind=ENTITY_ID_BY_CLASS 反查（entityTypeM="o" 在 era
        // 实为 getTexture，不可用）。
        if (M_ENTITY_LIST == null && ReimplCore.active()) {
            java.util.List<Object> es = ReimplCore.list(world);
            if (es.isEmpty()) {
                return "none";
            }
            StringBuilder b = new StringBuilder();
            for (Object e : es) {
                Class<?> ec = e.getClass();
                if (b.length() > 0) {
                    b.append(' ');
                }
                String id = ENTITY_ID_BY_CLASS.get(ec.getName());
                b.append(id != null ? id : ec.getSimpleName()).append('@')
                        .append(fmt1(ec.getField(E_POS_X).getDouble(e))).append(',')
                        .append(fmt1(ec.getField(E_POS_Y).getDouble(e))).append(',')
                        .append(fmt1(ec.getField(E_POS_Z).getDouble(e)));
                if (E_HEALTH != null) {
                    Class<?> living = livingClass(world);
                    if (living != null && living.isInstance(e)) {
                        try {
                            b.append("[h=").append(healthField(world, e).getInt(e)).append(']');
                        } catch (Exception ignored) {
                            // health 面不可达=省略
                        }
                    }
                }
            }
            return "N=" + es.size() + "=" + b;
        }
        require("entityListM", M_ENTITY_LIST); // 两表已钉（双轨批）——未钉→UNSUPPORTED（spec §3）
        if (M_ENTITY_LIST_LOOKUP == null && M_ENTITY_TYPE == null) {
            require("entityTypeM", M_ENTITY_TYPE); // 命名面全无→响亮
        }
        Method lookup = entityLookup(world);
        Method listM = entityListM;
        if (listM == null) {
            try {
                listM = world.getClass().getMethod(M_ENTITY_LIST);
            } catch (NoSuchMethodException e) {
                throw new UnsupportedOp("entity list: " + e);
            }
            entityListM = listM;
        }
        List<?> es = (List<?>) listM.invoke(world);
        if (es.isEmpty()) {
            return "none";
        }
        StringBuilder b = new StringBuilder();
        for (Object e : es) {
            Class<?> ec = e.getClass();
            if (b.length() > 0) {
                b.append(' ');
            }
            b.append(resolveKind(lookup, ec, e)).append('@')
                    .append(fmt1(ec.getField(E_POS_X).getDouble(e))).append(',')
                    .append(fmt1(ec.getField(E_POS_Y).getDouble(e))).append(',')
                    .append(fmt1(ec.getField(E_POS_Z).getDouble(e)));
            if (E_HEALTH != null) {
                Class<?> living = livingClass(world);
                if (living != null) {
                    if (living.isInstance(e)) {
                        try {
                            int hp = healthField(world, e).getInt(e);
                            b.append("[h=").append(hp).append(']');
                        } catch (UnsupportedOp ignored) {
                            // 声明类可达但字段 miss（理论不可达）：省略 health
                        }
                    }
                } else {
                    try {
                        int hp = ec.getField(E_HEALTH).getInt(e); // 旧探针（无玩家世界原样）
                        b.append("[h=").append(hp).append(']');
                    } catch (NoSuchFieldException ignored) {
                        // 非 Living 实体（Painting 等）：省略 health
                    }
                }
            }
        }
        return "N=" + es.size() + "=" + b;
    }

    /** EntityList 静态查表惰性解析（描述符特征筛：static+String 返回+单参，零类名硬编码）。 */
    private static Method entityLookup(Object world) throws UnsupportedOp {
        if (G_ENTITY_LIST_CLASS == null) {
            return null; // 槽未钉（0327）——纯 fallback 链
        }
        Method m = entityListLookup;
        if (m != null) {
            return m;
        }
        Class<?> c;
        try {
            c = Class.forName(G_ENTITY_LIST_CLASS, false, world.getClass().getClassLoader());
        } catch (ClassNotFoundException e) {
            throw new UnsupportedOp("entity list lookup class: " + e);
        }
        for (Method cand : c.getMethods()) {
            if (cand.getName().equals(M_ENTITY_LIST_LOOKUP)
                    && java.lang.reflect.Modifier.isStatic(cand.getModifiers())
                    && cand.getReturnType() == String.class
                    && cand.getParameterTypes().length == 1) {
                m = cand;
                break;
            }
        }
        if (m == null) {
            throw new UnsupportedOp("entity list lookup: " + M_ENTITY_LIST_LOOKUP
                    + "(Entity)String on " + G_ENTITY_LIST_CLASS);
        }
        entityListLookup = m;
        return m;
    }

    /** kind 双轨：查表→per-instance→类简名。 */
    private static String resolveKind(Method lookup, Class<?> ec, Object e) throws Exception {
        if (lookup != null) {
            Object n = lookup.invoke(null, e);
            if (n != null) {
                return (String) n;
            }
        }
        if (M_ENTITY_TYPE != null) {
            Object n = findDeclaredMethod(ec, M_ENTITY_TYPE).invoke(e);
            if (n != null) {
                return (String) n;
            }
        }
        return ec.getSimpleName();
    }

    /**
     * 上溯 getDeclaredMethod 链（A3 改钉配套：0327 getEntityType=a()String 基类
     * protected abstract、TNT 覆写 protected final——getMethod 只认 public 必报
     * NoSuchMethod，与 setPosRot a3-0618-3 同模式；setAccessible 对 public 覆写零影响）。
     */
    private static Method findDeclaredMethod(Class<?> c, String name) throws NoSuchMethodException {
        for (Class<?> k = c; k != null; k = k.getSuperclass()) {
            try {
                Method m = k.getDeclaredMethod(name);
                m.setAccessible(true);
                return m;
            } catch (NoSuchMethodException ignored) {
                // 继续上溯
            }
        }
        throw new NoSuchMethodException(name + " on " + c.getName());
    }

    private static String fmt1(double v) {
        return String.valueOf(Math.round(v * 10.0) / 10.0);
    }

    // [L-48k] NBT List→定长数值数组双容腿（saveimport Data.Player 读侧，判决①：
    // 自家写=Double/Float 元素，手制件 Float/Double 混形亦读；形制不符=null=视同无键）。

    private static double[] numTriple(Object o) {
        if (!(o instanceof java.util.List) || ((java.util.List<?>) o).size() != 3) {
            return null;
        }
        java.util.List<?> l = (java.util.List<?>) o;
        double[] out = new double[3];
        for (int i = 0; i < 3; i++) {
            Object e = l.get(i);
            if (!(e instanceof Number)) {
                return null;
            }
            out[i] = ((Number) e).doubleValue();
        }
        return out;
    }

    private static float[] numPair(Object o) {
        if (!(o instanceof java.util.List) || ((java.util.List<?>) o).size() != 2) {
            return null;
        }
        java.util.List<?> l = (java.util.List<?>) o;
        float[] out = new float[2];
        for (int i = 0; i < 2; i++) {
            Object e = l.get(i);
            if (!(e instanceof Number)) {
                return null;
            }
            out[i] = ((Number) e).floatValue();
        }
        return out;
    }

    /**
     * 播音效（op=playsound，瞬态——不进 NBT，save 忽略）。playSoundEffect(x,y,z,name,vol/10,pitch/10)
     * 客户端查表广播；不存在音效=静默 no-op（透传不建白名单，spec §1）。
     * vol∈[0,10]、pitch∈[0,20] 整数十分位（MiniJson 整数子集）。
     */
    public static String playSound(Object world, int x, int y, int z, String name,
                                   int vol, int pitch) throws Exception {
        require("playSoundM", M_PLAY_SOUND); // 0618 未钉→UNSUPPORTED（spec §3）
        if (name == null || name.isEmpty() || name.length() > 64) {
            throw new Rejected("bad-name");
        }
        if (vol < 0 || vol > 10) {
            throw new Rejected("vol-out-of-range [0,10]: " + vol);
        }
        if (pitch < 0 || pitch > 20) {
            throw new Rejected("pitch-out-of-range [0,20]: " + pitch);
        }
        Method m = playSoundM;
        if (m == null) {
            try {
                m = world.getClass().getMethod(M_PLAY_SOUND,
                        double.class, double.class, double.class,
                        String.class, float.class, float.class);
            } catch (NoSuchMethodException e) {
                throw new UnsupportedOp("playSoundEffect: " + e);
            }
            playSoundM = m;
        }
        m.invoke(world, Double.valueOf(x), Double.valueOf(y), Double.valueOf(z), name,
                Float.valueOf(vol / 10f), Float.valueOf(pitch / 10f));
        return "played " + name + " at " + x + "," + y + "," + z
                + " vol=" + vol + " pitch=" + pitch;
    }

    /**
     * 盔甲槽写（op=setarmor）。slot∈[0,4)；校验复用 give 面同序同串（count→dmg→bad-itemid）；
     * b[4] 数组元素**直写替换**；不校验 ItemArmor（注册表非 null 即放行=give 同戒律，
     * 非盔甲=无减伤不崩溃）。写侧随 "Inventory" NBT 持久（Slot 100..103）。
     */
    public static String setArmor(Object world, int slot, int itemId, int count, int damage)
            throws Exception {
        Object p = worldPlayer(world);
        if (p == null) {
            throw new Rejected("no-player");
        }
        if (slot < 0 || slot > 3) {
            throw new Rejected("slot-out-of-range [0,4): " + slot);
        }
        if (count < 1 || count > 64) {
            throw new Rejected("count-out-of-range [1,64]: " + count);
        }
        if (damage < 0 || damage > 32767) {
            throw new Rejected("dmg-out-of-range [0,32767]: " + damage);
        }
        resolveGiveFace(p); // 盔甲写需注册表校验=give 面（spec §5；0618 null→UNSUPPORTED）
        Object[] items = (Object[]) itemRegistry.get(null);
        if (itemId < 0 || itemId >= items.length || items[itemId] == null) {
            throw new Rejected("bad-itemid: " + itemId);
        }
        Object stack = newStack(itemId, count, damage);
        ((Object[]) invArmor.get(invField.get(p)))[slot] = stack;
        return "setarmor slot=" + slot + " <- " + itemId + " x" + count
                + (damage == 0 ? "" : " dmg=" + damage);
    }

    /** 背包清空（op=clearinv，**不可逆**——无 undo 面，spec §4）。主槽+盔甲全 null。写侧。 */
    public static String clearInv(Object world) throws Exception {
        Object p = worldPlayer(world);
        if (p == null) {
            throw new Rejected("no-player");
        }
        resolveInvFace(p); // 清空只用 main/armor 面（spec §5；0618 clearinv=OK 对榫）
        Object inv = invField.get(p);
        Object[] main = (Object[]) invMain.get(inv);
        for (int i = 0; i < main.length; i++) {
            main[i] = null;
        }
        Object[] armor = (Object[]) invArmor.get(inv);
        for (int i = 0; i < armor.length; i++) {
            armor[i] = null;
        }
        return "cleared " + main.length + "+" + armor.length;
    }

    /**
     * 作物强熟（op=grow，骨粉语义=官方强熟：一步满熟，绕过 updateTick 光门+概率逐阶）。
     * id=59：meta==7→NoChange（已熟）；否则 setMetaSilent+notifyBlock（setmeta 同配方——
     * 同 id 走 c() 被 Chunk 短路不通知）→OK 带旧 meta 供回滚。
     * id=6（sapling）：UnsupportedOp 响亮——0327 无树化能力（growTree 首现 Beta 1.2，spec §1）。
     * 其余 id：Rejected not-growable。
     */
    public static String growCrops(Object world, int x, int y, int z) throws Exception {
        // 档位一（spec §3）：id 三件+通知段任一未钉→UNSUPPORTED（0618 五槽全 null）
        require("idCrops", ID_CROPS);
        require("idSapling", ID_SAPLING);
        require("cropsRipeMeta", CROPS_RIPE_META);
        require("setMetaSilentM", M_SET_META_SILENT);
        require("observersF", F_OBSERVERS);
        require("light6M", M_LIGHT6);
        int id = getBlockId(world, x, y, z);
        if (id == ID_SAPLING.intValue()) {
            throw new UnsupportedOp(
                    "sapling->tree not a " + T.versionId + " capability (introduced Beta 1.2)");
        }
        if (id != ID_CROPS.intValue()) {
            throw new Rejected("not growable: id=" + id);
        }
        int old = ((Integer) getMeta.invoke(world, Integer.valueOf(x), Integer.valueOf(y),
                Integer.valueOf(z))).intValue();
        if (old == CROPS_RIPE_META.intValue()) {
            throw new NoChange("crops already ripe meta=" + CROPS_RIPE_META
                    + " at " + x + "," + y + "," + z);
        }
        setMetaSilent.invoke(world, Integer.valueOf(x), Integer.valueOf(y), Integer.valueOf(z),
                CROPS_RIPE_META);
        notifyBlock(world, x, y, z, id);
        return "grown " + ID_CROPS + " meta " + old + "->" + CROPS_RIPE_META;
    }

    /**
     * 清地面物（op=clear，EntityItem-only）。setEntityDead=World.b(Entity)V **static** 惰性解析
     * （签名不符→UnsupportedOp 响亮；仅置 isDead，真移除在 tick——i()List 活表遍历零 CME）；
     * 实体源=World i()List（entitylist 同通路）。无坐标=全表；cx/cy/cz/rad=仅水平距离
     * （格中心 cx+0.5/cz+0.5，同 drop 位置语义）≤rad 且垂直≤rad 的圆柱过滤。
     * 不动玩家、不动其他实体类（背包=clearinv 边界）。0327 saveWorld 不写实体⇒恒 transient。
     * N==0→NoChange("cleared 0")。
     */
    public static String clearGroundItems(Object world, Integer cx, Integer cy, Integer cz,
                                          Integer rad) throws Exception {
        require("setEntityDeadM", M_SET_ENTITY_DEAD); // 0618 未钉→UNSUPPORTED（spec §3）
        require("entityListM", M_ENTITY_LIST);
        Method kill = setEntityDeadM;
        if (kill == null) {
            try {
                kill = world.getClass().getMethod(M_SET_ENTITY_DEAD, entityClass);
            } catch (NoSuchMethodException e) {
                throw new UnsupportedOp("setEntityDead: " + e);
            }
            setEntityDeadM = kill;
        }
        Class<?> itemClass = entityItemClass;
        if (itemClass == null) {
            try {
                itemClass = Class.forName(G_ITEM_ENTITY, false, world.getClass().getClassLoader());
            } catch (ClassNotFoundException e) {
                throw new UnsupportedOp("item entity class: " + e);
            }
            entityItemClass = itemClass;
        }
        boolean radius = cx != null;
        if (radius) {
            if (cy == null || cz == null || rad == null) {
                throw new Rejected("x/y/z/r must come together");
            }
            validateCoords(cx.intValue(), cy.intValue(), cz.intValue());
            if (rad.intValue() < 0 || rad.intValue() > 64) {
                throw new Rejected("r-out-of-range [0,64]: " + rad.intValue());
            }
        }
        Method listM = entityListM;
        if (listM == null) {
            try {
                listM = world.getClass().getMethod(M_ENTITY_LIST);
            } catch (NoSuchMethodException e) {
                throw new UnsupportedOp("entity list: " + e);
            }
            entityListM = listM;
        }
        List<?> es = (List<?>) listM.invoke(world);
        int n = 0;
        for (Object e : es) {
            if (!itemClass.isInstance(e)) {
                continue;
            }
            if (radius) {
                double dx = ePosX.getDouble(e) - (cx.intValue() + 0.5);
                double dy = ePosY.getDouble(e) - cy.intValue();
                double dz = ePosZ.getDouble(e) - (cz.intValue() + 0.5);
                double horiz = Math.sqrt(dx * dx + dz * dz);
                if (horiz > rad.doubleValue() || Math.abs(dy) > rad.doubleValue()) {
                    continue;
                }
            }
            // 档位二（a1.1.2_01）：0327/0629=static b(kh)V 收 null；a1.1.2_01=**实例** d(kh)V 收 world
            kill.invoke(java.lang.reflect.Modifier.isStatic(kill.getModifiers()) ? null : world, e);
            n++;
        }
        if (n == 0) {
            throw new NoChange("cleared 0");
        }
        return "cleared " + n + " ground items"
                + (radius ? " within r=" + rad.intValue() + " of "
                        + cx.intValue() + "," + cy.intValue() + "," + cz.intValue() : "");
    }

    /**
     * 实体击杀（op=kill，案卷 §6.1 零取证四连第①条）：clear 同链路去
     * EntityItem 过滤（chair-1 setEntityDead 面），活体玩家按身份豁免
     * （自杀面≠命令语义）。圆柱过滤/档位二 static/instance 两面与 clear 全同。
     * Alpha+ 实体随 save 落盘（0327 不写实体=旧世代特性，账目归 save 字段）。
     */
    public static String killEntities(Object world, Integer cx, Integer cy, Integer cz,
                                      Integer rad) throws Exception {
        require("setEntityDeadM", M_SET_ENTITY_DEAD);
        require("entityListM", M_ENTITY_LIST);
        Method kill = setEntityDeadM;
        if (kill == null) {
            try {
                kill = world.getClass().getMethod(M_SET_ENTITY_DEAD, entityClass);
            } catch (NoSuchMethodException e) {
                throw new UnsupportedOp("setEntityDead: " + e);
            }
            setEntityDeadM = kill;
        }
        boolean radius = cx != null;
        if (radius) {
            if (cy == null || cz == null || rad == null) {
                throw new Rejected("x/y/z/r must come together");
            }
            validateCoords(cx.intValue(), cy.intValue(), cz.intValue());
            if (rad.intValue() < 0 || rad.intValue() > 64) {
                throw new Rejected("r-out-of-range [0,64]: " + rad.intValue());
            }
        }
        Method listM = entityListM;
        if (listM == null) {
            try {
                listM = world.getClass().getMethod(M_ENTITY_LIST);
            } catch (NoSuchMethodException e) {
                throw new UnsupportedOp("entity list: " + e);
            }
            entityListM = listM;
        }
        List<?> es = (List<?>) listM.invoke(world);
        Object player = worldPlayer(world);
        int n = 0;
        for (Object e : es) {
            if (e == player) {
                continue; // 活体玩家豁免
            }
            if (radius) {
                double dx = ePosX.getDouble(e) - (cx.intValue() + 0.5);
                double dy = ePosY.getDouble(e) - cy.intValue();
                double dz = ePosZ.getDouble(e) - (cz.intValue() + 0.5);
                double horiz = Math.sqrt(dx * dx + dz * dz);
                if (horiz > rad.doubleValue() || Math.abs(dy) > rad.doubleValue()) {
                    continue;
                }
            }
            kill.invoke(java.lang.reflect.Modifier.isStatic(kill.getModifiers()) ? null : world, e);
            n++;
        }
        if (n == 0) {
            throw new NoChange("killed 0");
        }
        return "killed " + n + " entities"
                + (radius ? " within r=" + rad.intValue() + " of "
                        + cx.intValue() + "," + cy.intValue() + "," + cz.intValue() : "");
    }

    /**
     * 天气控制（op=weather，D8 门控首发，案卷 §6.1：b1.5+）。门=capWeather
     * Boolean 槽（null/FALSE=响亮 UNSUPPORTED，不猜版本）；写面=World 浮值
     * （1.0/0.0 满值，不模拟游戏渐变坡道）；level.dat 布尔键由游戏存盘侧写。
     */
    public static String weather(Object world, boolean raining, boolean thunder) throws Exception {
        if (!Boolean.TRUE.equals(CAP_WEATHER)) {
            throw new UnsupportedOp("weather: version-gated b1.5+ (capWeather unset for "
                    + T.versionId + ")");
        }
        require("rainStrF", F_RAIN_STR);
        require("thunderStrF", F_THUNDER_STR);
        rainStr.setFloat(world, raining ? 1.0F : 0.0F);
        thunderStr.setFloat(world, thunder ? 1.0F : 0.0F);
        if (M_WI_SET_RAIN == null) {
            return "weather raining=" + raining + " thunder=" + thunder
                    + " (World float face; level.dat keys via game save)";
        }
        // T1 双写：旗标经 WorldInfo public setter（timeHolder 取实例）——updateWeather
        // 每 tick 由 isRaining 旗标重导斜坡（181 活体判决的覆写源），写旗标=状态真源头，
        // level.dat raining/thundering 键随存盘落（pre2 活体批3 实证浮值面不落键）。
        Object wi = timeHolder(world);
        wi.getClass().getMethod(M_WI_SET_RAIN, boolean.class).invoke(wi, Boolean.valueOf(raining));
        wi.getClass().getMethod(M_WI_SET_THUNDER, boolean.class).invoke(wi, Boolean.valueOf(thunder));
        return "weather raining=" + raining + " thunder=" + thunder
                + " (float face + WorldInfo flag setters; level.dat keys via game save)";
    }

    /**
     * 睡眠态写（op=sleep(on[,x,y,z])，h10 批翻案 T2 裸字段配方）：
     * 写面=EntityPlayer 游戏 API 双方法——on 调 sleepInBedAt(x,y,z)（合法态唯一入口：
     * 置 sleeping+timer=0+**bedChunkCoordinates=new PairCoordinate(x,y,z)**+吸附+
     * 清动量+全员旗标刷新，全由游戏自做）；off 调 wakeUpPlayer(true,true,false)
     * （清旗标+timer=0+站立尺寸；v==null 原版即 null-safe，ifnull 跳床清理段）。
     * ⚠️ 裸写 sleeping 的活体判决（W173 崩溃栈 gs.am(SourceFile:710)→fd→Minecraft.k）：
     * EntityPlayer.tick 睡眠段 private isInBed() 裸解引用 bedChunkCoordinates——
     * v=null 下一 tick 必 NPE，T2 假件未建模游戏侧 tick 故无头全绿、活体必崩。
     * 前置门（原版语义，本 op 不旁路）：已睡/不可睡→status e；provider 禁睡旗标→b；
     * 白天→c；|dx|>3|||dy|>2|||dz|>3→d——非 OK 一律 Rejected("sleep-status=<字母>")。
     * 方法解析=玩家类链 getDeclaredMethod(name,int,int,int) + **isEnum() 返回型门**
     * （T1.5 四版父链无同型撞车，门为跨代保险）；OK 常量=返回类型上 getDeclaredField
     * (sleepOkF) 引用相等比对（混淆 enum toString 不可信）。门=capSleep（b1.5+）。
     */
    public static String setSleep(Object world, boolean on, int x, int y, int z) throws Exception {
        if (!Boolean.TRUE.equals(CAP_SLEEP)) {
            throw new UnsupportedOp("sleep: version-gated b1.5+ (capSleep unset for "
                    + T.versionId + ")");
        }
        require("sleepInBedM", M_SLEEP_IN_BED);
        require("wakeUpM", M_WAKE_UP);
        require("sleepOkF", SLEEP_OK_F);
        Object p = worldPlayer(world);
        if (p == null) {
            throw new Rejected("sleep: no player in world");
        }
        if (on) {
            Method m = null;
            for (Class<?> k = p.getClass(); k != null && k != Object.class; k = k.getSuperclass()) {
                try {
                    Method c = k.getDeclaredMethod(M_SLEEP_IN_BED,
                            int.class, int.class, int.class);
                    if (c.getReturnType().isEnum()) {
                        m = c;
                        break;
                    }
                } catch (NoSuchMethodException e) {
                    // 本类无此名，上溯
                }
            }
            if (m == null) {
                throw new UnsupportedOp("sleep: sleepInBedAt " + M_SLEEP_IN_BED
                        + "(III)->enum not found on player chain");
            }
            m.setAccessible(true);
            Object st = m.invoke(p, Integer.valueOf(x), Integer.valueOf(y), Integer.valueOf(z));
            Class<?> sc = m.getReturnType();
            Field ok = sc.getDeclaredField(SLEEP_OK_F);
            ok.setAccessible(true);
            if (st == ok.get(null)) {
                return "sleep on @" + x + "," + y + "," + z
                        + " -> OK (sleepInBedAt: timer=0, bed coords set, flag refresh"
                        + " by game; dawn-skip=tick loop)";
            }
            throw new Rejected("sleep-status=" + enumConstName(sc, st));
        }
        Method wm = null;
        for (Class<?> k = p.getClass(); k != null && k != Object.class; k = k.getSuperclass()) {
            try {
                wm = k.getDeclaredMethod(M_WAKE_UP,
                        boolean.class, boolean.class, boolean.class);
                break;
            } catch (NoSuchMethodException e) {
                // 本类无此名，上溯
            }
        }
        if (wm == null) {
            throw new UnsupportedOp("sleep: wakeUpPlayer " + M_WAKE_UP
                    + "(ZZZ)V not found on player chain");
        }
        wm.setAccessible(true);
        wm.invoke(p, Boolean.TRUE, Boolean.TRUE, Boolean.FALSE);
        return "sleep off -> wakeUpPlayer(true,true,false)"
                + " (u=false, timer=0, flag refresh by game)";
    }

    /** 枚举常量字母名（混淆 toString 不可信——按声明静态字段引用定位）。 */
    private static String enumConstName(Class<?> sc, Object st) {
        if (st == null) {
            return "null";
        }
        for (Field f : sc.getDeclaredFields()) {
            if (Modifier.isStatic(f.getModifiers()) && f.getType() == sc) {
                try {
                    f.setAccessible(true);
                    if (f.get(null) == st) {
                        return f.getName();
                    }
                } catch (Exception e) {
                    // 不可达（枚举静态字段恒可读）——落 ?
                }
            }
        }
        return "?";
    }

    /**
     * 难度写（op=setdifficulty，案卷 §6.1 零取证四连第④条）。写面=World 难度
     * 字段（difficultyF 槽已钉，getinfo 同面）；⚠️ 语义标清：游戏性难度闸在
     * 客户端 GameSettings 侧，本字段写=level.dat 面（meta 轮取证：写不改变
     * 游戏行为）。GameSettings 面需 Minecraft 实例取证=后续批。
     */
    public static String setDifficulty(Object world, int level) throws Exception {
        require("difficultyF", F_DIFFICULTY);
        if (level < 0 || level > 3) {
            throw new Rejected("difficulty-out-of-range [0,3]: " + level);
        }
        int old = difficulty.getInt(world);
        difficulty.setInt(world, level);
        return "difficulty " + old + " -> " + level + " (level-side; gameplay gate=client"
                + " GameSettings, World-field write ineffective per meta round)";
    }

    /**
     * 经验直写（op=setxp，D10 门控，案卷 §6.1：b1.8+）。门=capXp Boolean 槽
     * （null/FALSE=响亮 UNSUPPORTED，不猜版本）。写面=EntityPlayer 三 int 字段
     * （Xp/XpLevel/XpTotal，b1.8.1 树 NBT 写读配对实锤）——直写复刻"重进世界恢复"
     * 同路径，不依赖 addExperience 方法（b1.8.1 无独立方法，内联 L1050）。
     * 协议：level∈[0,30000]、xp∈[0,100000]（防溢出/荒谬值 Rejected）；xpCooldown 写 0
     * （立即可再拾，避免游戏 tick 递减吞掉刚写进度）。返回旧值供回滚。
     */
    public static String setXp(Object world, int level, int xp) throws Exception {
        if (!Boolean.TRUE.equals(CAP_XP)) {
            throw new UnsupportedOp("setxp: version-gated b1.8+ (capXp unset for "
                    + T.versionId + ")");
        }
        require("xpF", F_XP);
        require("xpLevelF", F_XP_LEVEL);
        if (level < 0 || level > 30000) {
            throw new Rejected("level-out-of-range [0,30000]: " + level);
        }
        if (xp < 0 || xp > 100000) {
            throw new Rejected("xp-out-of-range [0,100000]: " + xp);
        }
        Object p = worldPlayer(world);
        if (p == null) {
            throw new Rejected("no-player");
        }
        resolveXpFace(p);
        int oldLevel = xpLevelField.getInt(p);
        int oldXp = xpField.getInt(p);
        xpLevelField.setInt(p, level);
        xpField.setInt(p, xp);
        if (xpTotalField != null) {
            xpTotalField.setInt(p, level * 10 + xp); // 粗略对账：XpTotal≈等级经验+进度（非权威，仅存盘一致）
        }
        if (xpCooldownField != null) {
            xpCooldownField.setInt(p, 0);
        }
        return "xp level " + oldLevel + " -> " + level + " xp " + oldXp + " -> " + xp;
    }

    /**
     * 给予效果（op=giveeffect，D10 门控，案卷 §6.1：b1.8+ MobEffect 挂 EntityLiving）。
     * 门=capEffect。配方=反射 Class.forName(potionEffectClassG).getConstructor(int,int,int)
     * .newInstance(id,duration,amplifier) → EntityLiving.addEffectM(effect)（b1.8.1 树
     * func_35165_a L1007 合并/新增双分支实锤）。id∈[1,31]（0 无效果、>31 越界原版 Potion
     * 表）Rejected；duration/amplifier 非负。addEffectM 重载群按 ade 参型消歧（getMethod）。
     */
    public static String giveEffect(Object world, int id, int duration, int amplifier)
            throws Exception {
        if (!Boolean.TRUE.equals(CAP_EFFECT)) {
            throw new UnsupportedOp("giveeffect: version-gated b1.8+ (capEffect unset for "
                    + T.versionId + ")");
        }
        require("addEffectM", M_ADD_EFFECT);
        require("potionEffectClassG", G_POTION_EFFECT);
        require("potionEffectCtorDesc", D_PE_CTOR);
        if (id < 1 || id > 31) {
            throw new Rejected("effect-id-out-of-range [1,31]: " + id);
        }
        if (duration < 0 || amplifier < 0 || amplifier > 255) {
            throw new Rejected("duration/amplifier invalid: " + duration + "/" + amplifier);
        }
        Object p = worldPlayer(world);
        if (p == null) {
            throw new Rejected("no-player");
        }
        resolveEffectFace(p);
        Object eff = potionEffectCtor.newInstance(Integer.valueOf(id), Integer.valueOf(duration),
                Integer.valueOf(amplifier));
        addEffectM.invoke(p, eff);
        return "giveeffect id=" + id + " duration=" + duration + " amplifier=" + amplifier;
    }

    /**
     * 移除效果（op=removeeffect，D10 门控）。门=capEffect。配方=EntityLiving.removeEffectM
     * (int)（b1.8.1 树 damageEntity(I)V=MCP 误名实为 removePotionEffect L1019 bR.remove
     * 实锤，javap 字母 f）。id∈[1,31] 同 give。无清空面（clearEffectsM null）——逐 id 移除。
     */
    public static String removeEffect(Object world, int id) throws Exception {
        if (!Boolean.TRUE.equals(CAP_EFFECT)) {
            throw new UnsupportedOp("removeeffect: version-gated b1.8+ (capEffect unset for "
                    + T.versionId + ")");
        }
        require("removeEffectM", M_REMOVE_EFFECT);
        if (id < 1 || id > 31) {
            throw new Rejected("effect-id-out-of-range [1,31]: " + id);
        }
        Object p = worldPlayer(world);
        if (p == null) {
            throw new Rejected("no-player");
        }
        resolveEffectFace(p);
        removeEffectM.invoke(p, Integer.valueOf(id));
        return "removeeffect id=" + id;
    }

    // ===== 药水活体落地批（2026-11-28，potiontest 消费；槽取证详 VersionTable 药水链段）=====
    private static final Boolean CAP_POTION_TEST = VersionRegistry.current().capPotionTest;
    private static final String G_POT_HELPER = VersionRegistry.current().potHelperClassG;
    private static final String M_POT_DDD = VersionRegistry.current().potDddM;
    private static final String D_POT_DDD = VersionRegistry.current().potDddDesc;
    private static final String F_POT_REQ = VersionRegistry.current().potReqMapF;
    private static final String G_ITEM_POTION = VersionRegistry.current().itemPotionClassG;
    private static final String M_ITEM_POTION_EAT = VersionRegistry.current().itemPotionOnEatM;
    private static final String G_ITEM_STACK = VersionRegistry.current().itemStackClassG;
    private static final String F_POTION_ITEM = VersionRegistry.current().potionItemF;
    private static final String F_EFFECTS_MAP = VersionRegistry.current().effectsMapF;  // bP 回读面
    private static final String M_PE_ID = VersionRegistry.current().peIdM;
    private static final String M_PE_DUR = VersionRegistry.current().peDurM;
    private static final String M_PE_AMP = VersionRegistry.current().peAmpM;
    /** Item.potion 固定 id（两版同值 373，反编译源 Item.java 直钉）。 */
    private static final int ITEM_POTION_ID = 373;

    /**
     * potiontest(damage)：药水链三段回包（predicted/applied/readback）。
     * ①predicted——反射 PotionHelper.dd_d(damage)（pre2=go.d(I)/pre3=gv.a(IZ) 传 false
     *   与 ItemPotion.getEffects 同参，两径同构）取预测效果表；
     * ②applied——new ItemStack(373,1,damage) + Item.potion.onFoodEaten(stack,world,
     *   player) 反射直调=程序化喝药（pre2=dn.b/pre3=do.b，五锚方法体对榫；
     *   onItemRightClick 同形陷阱已按方法体排除）；
     * ③readback——activePotionsMap（bP，两版撞同字母）遍历=实际挂载终态。
     * 判决点=applied 后 bP 立即含 predicted 效果（onFoodEaten 走引擎非查表）。
     * damage 校验 0..32767（ItemStack damage 域）；版本门控 capPotionTest。
     * 游戏线程调用（经 CommandChannel）。 */
    public static String potionTest(Object world, int damage) throws Exception {
        if (!Boolean.TRUE.equals(CAP_POTION_TEST)) {
            throw new UnsupportedOp("potiontest: version-gated b1.9-pre2/pre3 (capPotionTest unset for "
                    + T.versionId + ")");
        }
        require("potHelperClassG", G_POT_HELPER);
        require("potDddM", M_POT_DDD);
        require("potReqMapF", F_POT_REQ);
        require("itemPotionClassG", G_ITEM_POTION);
        require("itemPotionOnEatM", M_ITEM_POTION_EAT);
        require("itemStackClassG", G_ITEM_STACK);
        require("potionItemF", F_POTION_ITEM);
        require("peIdM", M_PE_ID);
        require("peDurM", M_PE_DUR);
        require("peAmpM", M_PE_AMP);
        require("effectsMapF", F_EFFECTS_MAP);
        if (damage < 0 || damage > 32767) {
            throw new Rejected("damage-out-of-range [0,32767]: " + damage);
        }
        Object p = worldPlayer(world);
        if (p == null) {
            throw new Rejected("no-player");
        }
        // ①predicted：dd_d 混淆方法字按 potDddDesc 档位二分流（(I)=pre2 / (IZ)=pre3）
        Class<?> helper = Class.forName(G_POT_HELPER);
        java.lang.reflect.Method ddd;
        Object[] dargs;
        if (D_POT_DDD != null && D_POT_DDD.indexOf('Z') >= 0) {
            ddd = helper.getMethod(M_POT_DDD, int.class, boolean.class);
            dargs = new Object[] { Integer.valueOf(damage), Boolean.FALSE };
        } else {
            ddd = helper.getMethod(M_POT_DDD, int.class);
            dargs = new Object[] { Integer.valueOf(damage) };
        }
        Object pred = ddd.invoke(null, dargs);
        // reqTableSize 判决指纹（pre2=20/pre3=8——one-hot 重构表尺寸）
        java.lang.reflect.Field reqF = helper.getDeclaredField(F_POT_REQ);
        reqF.setAccessible(true);
        int reqSize = ((java.util.Map<?, ?>) reqF.get(null)).size();
        // ②applied：直构 ItemStack(373,1,damage) + Item.potion.onFoodEaten 反射直调
        Class<?> stackCls = Class.forName(G_ITEM_STACK);
        Object stack = stackCls.getConstructor(int.class, int.class, int.class)
                .newInstance(Integer.valueOf(ITEM_POTION_ID), Integer.valueOf(1), Integer.valueOf(damage));
        require("itemClassG", T.itemClassG);   // Item.potion 静态字段宿主（pre2=uk/pre3=vf）
        Object potionItem = Class.forName(T.itemClassG).getField(F_POTION_ITEM).get(null);
        java.lang.reflect.Method eat = null;
        for (java.lang.reflect.Method m : potionItem.getClass().getMethods()) {
            if (!m.getName().equals(M_ITEM_POTION_EAT) || m.getParameterTypes().length != 3) {
                continue;
            }
            Class<?>[] pt = m.getParameterTypes();
            if (pt[0].isInstance(stack) && pt[1].isInstance(world) && pt[2].isInstance(p)) {
                eat = m;
                break;
            }
        }
        if (eat == null) {
            throw new UnsupportedOp("onFoodEaten-method-not-found " + M_ITEM_POTION_EAT
                    + " on " + potionItem.getClass().getName());
        }
        Object consumed = eat.invoke(potionItem, stack, world, p);
        // ③readback：activePotionsMap 遍历（bP protected——沿父链找声明类）
        java.util.Map<?, ?> bP = null;
        for (Class<?> c = p.getClass(); c != null && bP == null; c = c.getSuperclass()) {
            try {
                java.lang.reflect.Field f = c.getDeclaredField(F_EFFECTS_MAP);
                f.setAccessible(true);
                bP = (java.util.Map<?, ?>) f.get(p);
            } catch (NoSuchFieldException nsf) {
                // 继续沿父链（EntityLiving 声明面）
            }
        }
        if (bP == null) {
            throw new UnsupportedOp("activePotionsMap-field-not-found " + F_EFFECTS_MAP
                    + " on " + p.getClass().getName());
        }
        return "potiontest damage=" + damage
                + " predicted=" + formatEffects(pred)
                + " applied=" + (consumed == null ? "null" : "stack")
                + " readback=" + formatEffectsMap(bP)
                + " reqTableSize=" + reqSize;
    }

    /** PotionEffect 列表序列化 [{id/dur/amp}]（getter 字母钉表，两版 a/b/c 撞同字母）。 */
    private static String formatEffects(Object list) throws Exception {
        StringBuilder sb = new StringBuilder("[");
        if (list instanceof java.util.List) {
            for (Object e : (java.util.List<?>) list) {
                if (sb.length() > 1) {
                    sb.append(',');
                }
                sb.append('{').append(effectTriple(e)).append('}');
            }
        }
        return sb.append(']').toString();
    }

    /** activePotionsMap 序列化（键=Integer potion id，值=PotionEffect——两版同构）。 */
    private static String formatEffectsMap(java.util.Map<?, ?> map) throws Exception {
        StringBuilder sb = new StringBuilder("[");
        for (java.util.Map.Entry<?, ?> en : map.entrySet()) {
            if (sb.length() > 1) {
                sb.append(',');
            }
            sb.append('{').append(en.getKey()).append(':').append(effectTriple(en.getValue())).append('}');
        }
        return sb.append(']').toString();
    }

    /** PotionEffect 三元组 id/duration/amplifier（getRecord 体逐锚对榫的三 getter）。 */
    private static String effectTriple(Object effect) throws Exception {
        if (effect == null) {
            return "null";
        }
        Class<?> ec = effect.getClass();
        return String.valueOf(ec.getMethod(M_PE_ID).invoke(effect)) + '/'
                + String.valueOf(ec.getMethod(M_PE_DUR).invoke(effect)) + '/'
                + String.valueOf(ec.getMethod(M_PE_AMP).invoke(effect));
    }

    /**
     * 饥饿直写（op=sethunger，D11 门控，案卷 §6.1：b1.8+ FoodStats 挂 EntityPlayer）。
     * 门=capHunger。配方=sz.at()Lkc; 取 FoodStats 实例 → getDeclaredField+setAccessible
     * 写 private a=foodLevel(int)/b=saturation(float)（FoodStats.java L4-7/L53-66 NBT 配对）。
     * 协议：food∈[0,20]（原版上限）、saturation 可选∈[0,20]（缺省不动）；负值 Rejected。
     * 写后游戏 tick 自愈钳制（saturation≤foodLevel 由 update L12 维护），本 op 不重算。
     */
    public static String setHunger(Object world, int food, int saturation) throws Exception {
        if (!Boolean.TRUE.equals(CAP_HUNGER)) {
            throw new UnsupportedOp("sethunger: version-gated b1.8+ (capHunger unset for "
                    + T.versionId + ")");
        }
        require("foodStatsM", M_FOOD_STATS);
        require("foodLevelF", F_FOOD_LEVEL);
        if (food < 0 || food > 20) {
            throw new Rejected("food-out-of-range [0,20]: " + food);
        }
        if (saturation < -1 || saturation > 20) {
            throw new Rejected("saturation-out-of-range [-1,20] (-1=keep): " + saturation);
        }
        Object p = worldPlayer(world);
        if (p == null) {
            throw new Rejected("no-player");
        }
        resolveHungerFace(p);
        Object fs = foodStatsM.invoke(p);
        int oldFood = foodLevelField.getInt(fs);
        foodLevelField.setInt(fs, food);
        String tail = "";
        if (saturation >= 0 && foodSatField != null) {
            float oldSat = foodSatField.getFloat(fs);
            foodSatField.setFloat(fs, (float) saturation);
            tail = " sat " + oldSat + " -> " + saturation;
        }
        return "hunger food " + oldFood + " -> " + food + tail;
    }

    /** 饥饿面惰性解析（sethunger 首用）：at() 访问器 public，FoodStats private 字段
     *  getDeclaredField+setAccessible（teBurnF/isDmg 同配方）。foodSatF 槽 null=跳过。 */
    private static void resolveHungerFace(Object p) throws UnsupportedOp {
        if (foodStatsM != null && foodLevelField != null) {
            return;
        }
        try {
            foodStatsM = p.getClass().getMethod(M_FOOD_STATS);
            Class<?> kc = Class.forName(T.foodStatsClassG);
            foodLevelField = kc.getDeclaredField(F_FOOD_LEVEL);
            foodLevelField.setAccessible(true);
            if (F_FOOD_SAT != null) {
                foodSatField = kc.getDeclaredField(F_FOOD_SAT);
                foodSatField.setAccessible(true);
            }
        } catch (NoSuchMethodException e) {
            throw new UnsupportedOp("foodStats accessor " + M_FOOD_STATS + ": " + e);
        } catch (ClassNotFoundException e) {
            throw new UnsupportedOp("FoodStats class " + T.foodStatsClassG + ": " + e);
        } catch (NoSuchFieldException e) {
            throw new UnsupportedOp("food fields: " + e);
        }
    }

    /**
     * 游戏模式写（op=setgamemode，D13 门控，案卷 §6.1：b1.8+ creative 旗标）。
     * 门=capGamemode。写面=WorldInfo.gameType（经 timeHolder 取 WorldInfo 实例，
     * getDeclaredField+setAccessible 写 private p——rl.p NBT "GameType" L26/L104 实锤）。
     * mode∈[0,1]（b1.8 仅 survival=0/creative=1；adventure=2 系 b1.9-pre 后，越界 Rejected）。
     * ⚠️ 语义标清：本写=level.dat 持久层（重进世界生效），会话内即时飞行/破坏联动需
     * 玩家能力面（b1.8 无独立 capabilities 对象）=到场包活体判决，与 setdifficulty 同纪律。
     */
    public static String setGameMode(Object world, int mode) throws Exception {
        if (!Boolean.TRUE.equals(CAP_GAMEMODE)) {
            throw new UnsupportedOp("setgamemode: version-gated b1.8+ (capGamemode unset for "
                    + T.versionId + ")");
        }
        require("gameTypeF", F_GAME_TYPE);
        if (mode < 0 || mode > 1) {
            throw new Rejected("gamemode-out-of-range [0,1] (b1.8 survival/creative): " + mode);
        }
        Object wi = timeHolder(world);   // getWorldInfoM 非 null=WorldInfo 实例，否则 world 本体
        if (gameTypeField == null) {
            try {
                gameTypeField = wi.getClass().getDeclaredField(F_GAME_TYPE);
                gameTypeField.setAccessible(true);
            } catch (NoSuchFieldException e) {
                throw new UnsupportedOp("gameType field " + F_GAME_TYPE + ": " + e);
            }
        }
        int old = gameTypeField.getInt(wi);
        gameTypeField.setInt(wi, mode);
        return "gamemode " + old + " -> " + mode + " (WorldInfo level.dat face; live behavior"
                + " linkage=live-verification item per §6.1)";
    }

    /**
     * 读经验（op=getxp，D14 只读面，门=capXp）。复用 resolveXpFace 读 xpF/xpLevelF/
     * playerLevelF(XpTotal)/scoreF 四 int（null 槽跳过）。只读不写，save 不发。
     */
    public static String getXp(Object world) throws Exception {
        if (!Boolean.TRUE.equals(CAP_XP)) {
            throw new UnsupportedOp("getxp: version-gated b1.8+ (capXp unset for "
                    + T.versionId + ")");
        }
        require("xpF", F_XP);
        require("xpLevelF", F_XP_LEVEL);
        Object p = worldPlayer(world);
        if (p == null) {
            throw new Rejected("no-player");
        }
        resolveXpFace(p);
        StringBuilder sb = new StringBuilder("xp level=" + xpLevelField.getInt(p)
                + " xp=" + xpField.getInt(p));
        if (xpTotalField != null) {
            sb.append(" total=").append(xpTotalField.getInt(p));
        }
        if (scoreField != null) {
            sb.append(" score=").append(scoreField.getInt(p));
        }
        return sb.toString();
    }

    /**
     * 读饥饿（op=gethunger，D14 只读面，门=capHunger）。复用 resolveHungerFace 经
     * sz.at()Lkc 取 FoodStats 读 private a=foodLevel/b=saturation。只读不写，save 不发。
     */
    public static String getHunger(Object world) throws Exception {
        if (!Boolean.TRUE.equals(CAP_HUNGER)) {
            throw new UnsupportedOp("gethunger: version-gated b1.8+ (capHunger unset for "
                    + T.versionId + ")");
        }
        require("foodStatsM", M_FOOD_STATS);
        require("foodLevelF", F_FOOD_LEVEL);
        Object p = worldPlayer(world);
        if (p == null) {
            throw new Rejected("no-player");
        }
        resolveHungerFace(p);
        Object fs = foodStatsM.invoke(p);
        StringBuilder sb = new StringBuilder("hunger food=" + foodLevelField.getInt(fs));
        if (foodSatField != null) {
            sb.append(" sat=").append(foodSatField.getFloat(fs));
        }
        return sb.toString();
    }

    /** XP 面惰性解析（setxp 首用；EntityPlayer 三 int 字段 public，按实例类 getField。
     *  playerLevelF/scoreF/xpCooldownF 槽 null=跳过（档位一），不连坐 xpF/xpLevelF 主面）。 */
    private static void resolveXpFace(Object p) throws UnsupportedOp {
        if (xpField != null && xpLevelField != null) {
            return;
        }
        try {
            Class<?> pc = p.getClass();
            xpField = pc.getField(F_XP);
            xpLevelField = pc.getField(F_XP_LEVEL);
            if (F_XP_TOTAL != null) {
                xpTotalField = pc.getField(F_XP_TOTAL);
            }
            if (F_SCORE != null) {
                scoreField = pc.getField(F_SCORE);
            }
            if (F_XP_COOLDOWN != null) {
                xpCooldownField = pc.getField(F_XP_COOLDOWN);
            }
        } catch (NoSuchFieldException e) {
            throw new UnsupportedOp("xp fields: " + e);
        }
    }

    /** 效果面惰性解析（giveeffect/removeeffect 首用）。addEffectM 按 ade 参型消歧
     *  （wd 段 a 重载群）；removeEffectM (I)V；PotionEffect 构造 (III)V。 */
    private static void resolveEffectFace(Object p) throws UnsupportedOp {
        if (addEffectM != null && removeEffectM != null && potionEffectCtor != null) {
            return;
        }
        try {
            Class<?> pe = Class.forName(G_POTION_EFFECT);
            if (addEffectM == null && M_ADD_EFFECT != null) {
                addEffectM = p.getClass().getMethod(M_ADD_EFFECT, pe);
            }
            if (removeEffectM == null && M_REMOVE_EFFECT != null) {
                removeEffectM = p.getClass().getMethod(M_REMOVE_EFFECT, int.class);
            }
            if (potionEffectCtor == null && D_PE_CTOR != null) {
                potionEffectCtor = pe.getConstructor(int.class, int.class, int.class);
            }
        } catch (ClassNotFoundException e) {
            throw new UnsupportedOp("PotionEffect class " + G_POTION_EFFECT + ": " + e);
        } catch (NoSuchMethodException e) {
            throw new UnsupportedOp("effect signatures: " + e);
        }
    }

    /**
     * 区域复制（op=clone，案卷 §6.1 零取证四连第②条）：getBlockId+getMeta ×
     * setBlockWithNotify 纯组合，cap 4096 同 fill。meta 面=setMetaSilent 静默
     * 写（整区重写逐块 notify 是浪费，渲染延迟到下次 notify）；槽未钉版本=
     * id-only 复制（detail 标注 meta-skipped）。零变更→NoChange。
     */
    public static String cloneRegion(Object world, int x1, int y1, int z1, int x2, int y2, int z2,
                                     int tx, int ty, int tz) throws Exception {
        int[] r = normalizeRegion(x1, y1, z1, x2, y2, z2);
        int dx = tx - r[0];
        int dy = ty - r[1];
        int dz = tz - r[2];
        validateCoords(r[0] + dx, r[1] + dy, r[2] + dz);
        validateCoords(r[3] + dx, r[4] + dy, r[5] + dz);
        boolean metaFace = setMetaSilent != null && getMeta != null;
        int changed = 0;
        for (int x = r[0]; x <= r[3]; x++) {
            for (int y = r[1]; y <= r[4]; y++) {
                for (int z = r[2]; z <= r[5]; z++) {
                    int id = getBlockId(world, x, y, z);
                    int m = metaFace ? getMeta(world, x, y, z) : 0;
                    int nx = x + dx;
                    int ny = y + dy;
                    int nz = z + dz;
                    boolean ch = false;
                    if (getBlockId(world, nx, ny, nz) != id) {
                        setBlock(world, nx, ny, nz, id);
                        ch = true;
                    }
                    if (metaFace && getMeta(world, nx, ny, nz) != m) {
                        setMetaSilent.invoke(world, Integer.valueOf(nx), Integer.valueOf(ny),
                                Integer.valueOf(nz), Integer.valueOf(m));
                        ch = true;
                    }
                    if (ch) {
                        changed++;
                    }
                }
            }
        }
        if (changed == 0) {
            throw new NoChange("cloned 0 changed");
        }
        return "cloned " + (r[3] - r[0] + 1) + "x" + (r[4] - r[1] + 1) + "x" + (r[5] - r[2] + 1)
                + " -> " + tx + "," + ty + "," + tz + " changed=" + changed
                + (metaFace ? "" : " meta-skipped");
    }

    /**
     * 区域条件替换（op=replace）。fill 面复用：normalizeRegion（cap 4096）+validateBlockId；
     * oldId==newId→Rejected `same-id`；仅 getBlock==oldId 的格 c(IIII)Z 重写；
     * 零变更→NoChange（fill 同语义，NO_CHANGE 跳 save）。
     */
    public static String replace(Object world, int x1, int y1, int z1, int x2, int y2, int z2,
                                 int oldId, int newId) throws Exception {
        validateBlockId(oldId);
        validateBlockId(newId);
        if (oldId == newId) {
            throw new Rejected("same-id: " + oldId);
        }
        int[] r = normalizeRegion(x1, y1, z1, x2, y2, z2);
        int changed = 0;
        for (int y = r[1]; y <= r[4]; y++) {
            for (int x = r[0]; x <= r[3]; x++) {
                for (int z = r[2]; z <= r[5]; z++) {
                    Integer id = (Integer) getBlock.invoke(world,
                            Integer.valueOf(x), Integer.valueOf(y), Integer.valueOf(z));
                    if (id.intValue() == oldId) {
                        // 走 setBlock 包装=未注册 newId 守卫（缺陷一修复同链路）
                        boolean ok = setBlock(world, x, y, z, newId);
                        if (ok) {
                            changed++;
                        }
                    }
                }
            }
        }
        String detail = "replaced [" + r[0] + ".." + r[3] + "] [" + r[1] + ".." + r[4] + "] ["
                + r[2] + ".." + r[5] + "] " + oldId + "->" + newId + " changed=" + changed;
        if (changed == 0) {
            throw new NoChange(detail);
        }
        return detail;
    }

    /** 方块元数据读（op=getmeta）。World.d(III)I=getBlockMetadata（Chunk nibble g，纯读）。 */
    public static int getMeta(Object world, int x, int y, int z) throws Exception {
        validateCoords(x, y, z);
        require("getMetaM", M_GET_META); // [L-39] draft 画像件未钉→响亮（同 getblock 补闸族）
        return ((Integer) getMeta.invoke(world, x, y, z)).intValue();
    }

    /**
     * 方块元数据写（op=setmeta）。b(IIII)V 静默写（取证：游戏 sapling 同面）+ 手动复刻
     * c(IIII)Z 通知段——同 id 走 c() 被 Chunk 短路不通知，必须观察者 a(III)V + e(IIII)V 光照 6 邻。
     */
    public static String setMeta(Object world, int x, int y, int z, int meta) throws Exception {
        require("setMetaSilentM", M_SET_META_SILENT); // 0618 未钉→UNSUPPORTED（spec §3）
        require("observersF", F_OBSERVERS);
        require("light6M", M_LIGHT6);
        validateCoords(x, y, z);
        if (meta < 0 || meta > 15) {
            throw new Rejected("meta-out-of-range: " + meta);
        }
        int old = ((Integer) getMeta.invoke(world, x, y, z)).intValue();
        setMetaSilent.invoke(world, x, y, z, meta);
        notifyBlock(world, x, y, z, getBlockId(world, x, y, z));
        return "meta " + old + " -> " + meta;
    }

    /** 亮度读（op=getlight）。World.f(III)I=getBrightness（纯读，0-15；光照不进存盘对账——由方块表实时算）。 */
    public static int getLightValue(Object world, int x, int y, int z) throws Exception {
        require("getLightM", M_GET_LIGHT); // 0618 未钉→UNSUPPORTED（spec §3）
        validateCoords(x, y, z);
        return ((Integer) getLight.invoke(world, x, y, z)).intValue();
    }

    /** c(IIII)Z 通知段复刻：World.u 观察者 a(III)V（渲染标记）+ e(IIII)V 光照 6 邻。 */
    private static void notifyBlock(Object world, int x, int y, int z, int id) throws Exception {
        List<?> obs = (List<?>) observers.get(world);
        for (Object o : obs) {
            Method m;
            try {
                m = o.getClass().getMethod("a", int.class, int.class, int.class);
            } catch (NoSuchMethodException e) {
                throw new UnsupportedOp("observer notify: " + e);
            }
            m.invoke(o, x, y, z);
        }
        light6.invoke(world, x, y, z, id);
    }

    // genscatter 惰性解析（getplayer W 同模式）：生成器类不在 World 签名面，错版响亮 UnsupportedOp
    private static volatile Constructor<?> scatterCtor;
    private static volatile Method scatterGen;

    private static void resolveScatter(Class<?> wc) throws UnsupportedOp {
        if (scatterGen != null) {
            return;
        }
        try {
            Class<?> gc = Class.forName(G_SCATTER_CLASS, false, wc.getClassLoader());
            Constructor<?> ct = gc.getConstructor(int.class);
            Method gen = gc.getMethod("a", wc, Random.class, int.class, int.class, int.class);
            scatterCtor = ct;
            scatterGen = gen;
        } catch (ClassNotFoundException e) {
            throw new UnsupportedOp("scatter generator: " + e);
        } catch (NoSuchMethodException e) {
            throw new UnsupportedOp("scatter generator: " + e);
        }
    }

    /**
     * 石头基底散布（op=genscatter）。调真生成器 a.a.c.b.b(id).a(f,Random,III)Z——0327 唯一原生
     * "结构生成"（椭球曲线把 id 撒在 **stone** 上；meta-1 实跑翻案：该类实为原版矿石团生成器，
     * 基底检查 x.i=r(1,1) id=1 石头而非草地；名 WorldGenTrees 系误，sapling 在 0327 不长树）。
     * 游戏写=静默（地形期语义），运行时补通知：预扫影响盒取真实上界
     * [x+4..x+12]×[y..y+5]×[z+4..z+12]（486 格；中心线 [x+6..x+10]×[y+2..y+4]×[z+6..z+10]
     * 加椭球半径 (sin+1)*rnd+1∈[1,3) 半轴，(int) 截断向零）→复扫 diff→变更格逐个通知。
     * 零变更（盒内无石头）→NoChange（NO_CHANGE 第二生产者）。
     */
    public static String genScatter(Object world, int id, int x, int y, int z, Long seed)
            throws Exception {
        require("scatterClassG", G_SCATTER_CLASS); // 0618 未钉→UNSUPPORTED（spec §3）
        validateBlockId(id);
        validateCoords(x, y, z);
        resolveScatter(world.getClass());
        Object gen = scatterCtor.newInstance(new Integer(id));
        int x0 = x + 4;
        int x1 = x + 12;
        int y0 = y;
        int y1 = y + 5;
        int z0 = z + 4;
        int z1 = z + 12;
        int n = (x1 - x0 + 1) * (y1 - y0 + 1) * (z1 - z0 + 1);
        int[] before = new int[n];
        int idx = 0;
        for (int cy = y0; cy <= y1; cy++) {
            for (int cx = x0; cx <= x1; cx++) {
                for (int cz = z0; cz <= z1; cz++) {
                    before[idx++] = getBlockId(world, cx, cy, cz);
                }
            }
        }
        Random rnd = (seed == null) ? new Random() : new Random(seed.longValue());
        scatterGen.invoke(gen, world, rnd, x, y, z);
        int changed = 0;
        idx = 0;
        for (int cy = y0; cy <= y1; cy++) {
            for (int cx = x0; cx <= x1; cx++) {
                for (int cz = z0; cz <= z1; cz++) {
                    int now = getBlockId(world, cx, cy, cz);
                    if (now != before[idx]) {
                        changed++;
                        notifyBlock(world, cx, cy, cz, now);
                    }
                    idx++;
                }
            }
        }
        String detail = "scattered id=" + id + " changed=" + changed
                + " at x=" + x + " y=" + y + " z=" + z
                + (seed == null ? "" : " seed=" + seed.longValue());
        if (changed == 0) {
            throw new NoChange(detail);
        }
        return detail;
    }

    public static int getBlockId(Object world, int x, int y, int z) throws Exception {
        require("getBlockM", M_GET_BLOCK); // [L-39] draft 画像件未钉→响亮（0227 活体 NPE 补闸）
        return ((Integer) getBlock.invoke(world, x, y, z)).intValue();
    }

    /** 放置/挖除（blockId=0 即挖除——与游戏自身删除路径同入口，PlayerController L27 实锤）。
     *  未注册方块守卫（缺陷一修复 2026-11-28，pre2 锅腿崩溃实锤：blocksList[id]=null 的
     *  垃圾 ID 写进 chunk → 游戏线程渲染/tick 引用 null 方块 → 崩，命令侧捕获救不了）。
     *  导出走 blockClassG 直查（2026-11-28 取证批实锤：beta Item/Block 为**兄弟类**，
     *  首版 itemClassG.getSuperclass() 恒得 Object=守卫死代码，锅腿二次崩溃根因）；
     *  Block 类唯一 static self[]（length>64）字段=blocksList；
     *  id=0 空气 blocksList[0]=null 为常态特判合法；blockClassG 未钉代=不守卫维持原行为。 */
    public static boolean setBlock(Object world, int x, int y, int z, int blockId) throws Exception {
        gateWriteY(y); // [L-42] 冻结雷安全否决先于能力否决
        if (M_SET_BLOCK == null) {
            // [持久化收口批] era 旁路：0227 setBlockM 未钉但爆炸面 setBlockMeta 已钉，
            // 借该腿写块（脏账/注册校验同纪律）；旁路不可用=回落 require 响亮。
            requireRegisteredBlock(blockId);
            Boolean r = ReimplCore.opsSetBlock(world, x, y, z, blockId);
            if (r != null) {
                boolean ok = r.booleanValue();
                if (ok) {
                    DIRTY_CHUNKS.add(Long.valueOf(((long) (x >>> 4) << 32)
                            | (z >>> 4 & 0xFFFFFFFFL)));
                }
                return ok;
            }
        }
        require("setBlockM", M_SET_BLOCK); // [L-39] 同上：place/dig/fill/replace 共用写腿
        requireRegisteredBlock(blockId);
        boolean ok = ((Boolean) setBlock.invoke(world, x, y, z, blockId)).booleanValue();
        if (ok) { // [L-46] 脏集单刀（外挂 save 增量账）：仅游戏线程，返回 true=确有变更
            // [持久化收口批] 块→chunk 必须 >>>4：era 六版 World 取块全用无符号移位
            // （0227 ChunkProviderGenerate.getBlockAt `i1 >>> 4`、0313+ World
            // getChunkFromChunkCoords(i1 >>> 4) 诸点实锤），负半区游戏真 chunk=
            // floor(x)>>>4=2^28+n——有符号 >>4 记 -1 与 chunk 件 packChunk 域错位，
            // 负半区脏账全 miss（本轮活测 entities dropped 根因之一）。
            DIRTY_CHUNKS.add(Long.valueOf(((long) (x >>> 4) << 32) | (z >>> 4 & 0xFFFFFFFFL)));
        }
        return ok;
    }

    private static volatile Object[] cachedBlockList;

    static void requireRegisteredBlock(int blockId) throws Rejected, UnsupportedOp,
            ClassNotFoundException, IllegalAccessException {
        if (blockId == 0 || T.blockClassG == null) {
            return;
        }
        Object[] list = cachedBlockList;
        if (list == null) {
            Class<?> block;
            try {
                block = Class.forName(T.blockClassG);
            } catch (ClassNotFoundException e) {
                return; // 假件/无头测试 classpath 无游戏 Block 类=降级不守卫
            }
            Class<?> arrType = java.lang.reflect.Array.newInstance(block, 0).getClass();
            Object[] found = null;
            for (java.lang.reflect.Field f : block.getDeclaredFields()) {
                if (java.lang.reflect.Modifier.isStatic(f.getModifiers()) && f.getType() == arrType) {
                    f.setAccessible(true);
                    Object v = f.get(null);
                    if (v != null && ((Object[]) v).length > 64) {
                        found = (Object[]) v;
                        break;
                    }
                }
            }
            if (found == null) {
                // 假件/异常环境降级=不守卫（真游戏 Block 恒有 static Block[] blocksList；
                // FakeOps 假类无此面，响亮拒绝会误伤无头测试）
                return;
            }
            cachedBlockList = list = found;
        }
        if (blockId >= list.length || list[blockId] == null) {
            throw new Rejected("unregistered-block id=" + blockId);
        }
    }

    public static void saveWorld(Object world) throws Exception {
        // 缺陷二修复（2026-11-28 pre3 save 腿 NPE）：未钉代响亮 UNSUPPORTED 而非盲调 null Method
        require("saveWorldM", T.saveWorldM);
        // 档位二（spec §3）：0327 a(Z)V 传 FALSE=现行为；0618 f()V 零参；
        // 0629 a(Liw;)V 传 null（el0629-2 活体翻案：iw=具体类非接口，Proxy 作废；
        // 本体 a(boolean,iw) 有完整 null 守卫 ifnull@13/25，游戏构造器尾 490 处自身裸传 null——
        // 包装恒直调本体，null=无进度 UI，语义正当）
        Class<?>[] pt = saveWorld.getParameterTypes();
        if (pt.length == 0) {
            saveWorld.invoke(world);
        } else if (pt.length == 2 && pt[0] == boolean.class) {
            // b1.5_01 双参实体 (ZLwr;)V：第二参 null=无进度 UI
            // （javap -c 实锤 wr null 守卫 ifnull@14/@30 两处齐全，游戏自身构造器尾亦裸传 null）
            saveWorld.invoke(world, Boolean.FALSE, null);
        } else if (pt[0] == boolean.class) {
            saveWorld.invoke(world, Boolean.FALSE);
        } else {
            // 单参进度类档（0629 iw/1121 nu/a1.2.0 ph/a1.2.3 ru/b1.2_02 yb/
            // b1.7.3 ny/b1.8.1 pd 诸代均已 javap null 守卫取证=直传合法）；
            // 缺陷二修复 2026-11-28：未取证代（pre3 最小转正 pr 档=save 腿 NPE
            // 实锤）以 saveNullArgOk=FALSE 响亮拒绝，不再盲传 null
            if (Boolean.FALSE.equals(T.saveNullArgOk)) {
                throw new UnsupportedOp("saveWorld progress-arg class unverified for "
                        + T.versionId + " (" + T.saveWorldDesc + ")");
            }
            saveWorld.invoke(world, (Object) null);
        }
    }

    /**
     * [L-46] 外挂 save 导出（op=saveexport，era 六件专用，账本 §39 钉表）：
     * 枚举 provider 容器（0313+=Chunk[1024] 环数组 slot=x&31|(z&31)<<5；0227=
     * Map<ChunkPosition,Chunk>）→逐 chunk slot↔坐标+isAtLocation 双校验→
     * 五数组（0227 仅 blocks）RLE 出 JSON detail。agent 零碰盘——落盘=storage 侧
     * SaveAssemble 离线组装 0327 格式（§38 写侧模板）。
     * dirtyOnly=true 只导脏集；否则全 loaded+dirtyMissing 交叉账。[L-48a] 起脏件被
     * 环数组驱逐不再永失——Proxy miss 路径先抓入 RETAINED 并随枚举导出，
     * dirtyMissing 只剩"保留腿装闸前的历史驱逐"（纪律"改完即存勿攒批"仍适用）。
     * 编码与 ChunkExport 读侧逐键同形：blocks/data/skyLight/blockLight RLE
     * `val:count|`（nibble 偶低奇高展开）、heightMap=无符号 byte 数组——
     * 往返对榫腿（StorageTest 组装→ChunkExport 读回）。
     */
    public static String saveExport(Object world, boolean dirtyOnly) throws Exception {
        require("providerF", T.providerF);
        require("chunkBlocksF", T.chunkBlocksF);
        SaveFace f = saveFace(world);
        Object prov = f.provider.get(world);
        // [L-47] saveimport 装闸后 provider=Proxy：环数组账在 delegate（LOSG）上读，
        // 注入缓存件在环数组段后补集枚举（自读自写对账腿）。
        ImportSession is = importSession;
        boolean proxyActive = is != null && prov == is.proxy;
        if (proxyActive) {
            prov = is.delegate;
        }
        StringBuilder sb = new StringBuilder(65536);
        sb.append("{\"versionId\":\"").append(T.versionId).append('"');
        if (worldTime != null) {
            sb.append(",\"time\":").append(getLongV(worldTime, world));
        }
        if (spawnX != null && spawnY != null && spawnZ != null) {
            sb.append(",\"spawnX\":").append(getIntV(spawnX, world))
                    .append(",\"spawnY\":").append(getIntV(spawnY, world))
                    .append(",\"spawnZ\":").append(getIntV(spawnZ, world));
        }
        // [L-48g] 玩家坐标腿（存盘不保位 bug：load 后只回灌 spawn，玩家回不到
        // 上次位置）。tp 面未钉（worldPlayer UnsupportedOp）/玩家未就绪（null/
        // 空表 Rejected）/字段未解析（ePos* null）=静默跳过三键（旧 export 形制
        // 兼容）；非有限值=跳过——JSON 不产 NaN/Infinity。
        try {
            Object p = worldPlayer(world);
            if (p != null && ePosX != null && ePosY != null && ePosZ != null) {
                double px = getDoubleV(ePosX, p);
                double py = getDoubleV(ePosY, p);
                double pz = getDoubleV(ePosZ, p);
                if (Double.isFinite(px) && Double.isFinite(py) && Double.isFinite(pz)) {
                    sb.append(",\"playerX\":").append(px)
                            .append(",\"playerY\":").append(py)
                            .append(",\"playerZ\":").append(pz);
                }
                // [L-48k] 玩家姿态/生命捕获腿（账本 §50，Data.Player 覆盖值源）：
                // 静默跳过纪律同 playerX——字段未解析=无键（SaveAssemble 回退
                // spawn 合成=旧行为）；非有限值=跳过（JSON 不产 NaN/Infinity）。
                if (eMotX != null && eMotY != null && eMotZ != null) {
                    double mx = getDoubleV(eMotX, p);
                    double my = getDoubleV(eMotY, p);
                    double mz = getDoubleV(eMotZ, p);
                    if (Double.isFinite(mx) && Double.isFinite(my) && Double.isFinite(mz)) {
                        sb.append(",\"playerMotX\":").append(mx)
                                .append(",\"playerMotY\":").append(my)
                                .append(",\"playerMotZ\":").append(mz);
                    }
                }
                if (eYaw != null && ePitch != null) {
                    float yaw = eYaw.getFloat(p);
                    float pitch = ePitch.getFloat(p);
                    if (Float.isFinite(yaw) && Float.isFinite(pitch)) {
                        sb.append(",\"playerYaw\":").append(yaw)
                                .append(",\"playerPitch\":").append(pitch);
                    }
                }
                try {
                    sb.append(",\"playerHealth\":").append(healthField(world, p).getInt(p));
                } catch (Exception ignored) {
                    // health 面不可达=无键（读侧回退 Health=20 合成值）
                }
            }
        } catch (Exception ignore) {
            // 玩家面不可用=旧行为（无键）
        }
        // [L-48k] 实体捕获腿（账本 §50，用户判决②）：0316+ M_ENTITY_LIST 已钉才有
        // entities 键；0227/0313 天然未钉=无键→SaveAssemble 只写空 Entities 占位。
        // per-instance 解析纪律同 entitylist（假类缓存坑）；跳过 worldPlayer 实例
        // （玩家走 Data.Player 腿）；未知类/字段不可达/非有限值=跳过计数。
        StringBuilder entSb = new StringBuilder();
        int entSkipped = 0;
        if (M_ENTITY_LIST != null || ReimplCore.active()) {
            try {
                List<?> es;
                if (M_ENTITY_LIST != null) {
                    Method elm = entityListM;
                    if (elm == null) {
                        elm = world.getClass().getMethod(M_ENTITY_LIST);
                        entityListM = elm;
                    }
                    es = (List<?>) elm.invoke(world);
                } else {
                    // [E2] era 值腿（账本 §52）：0227/0313 无游戏实体列表——
                    // agent 双轨权威表即活体表（判决②键位本批接值）。
                    es = ReimplCore.list(world);
                }
                Object pl = null;
                try {
                    pl = worldPlayer(world);
                } catch (Exception ignore) {
                }
                Class<?> living = livingClass(world);
                for (Object e : es) {
                    if (e == pl) {
                        continue;
                    }
                    Class<?> ec = e.getClass();
                    String id = ENTITY_ID_BY_CLASS.get(ec.getName());
                    if (id == null) {
                        entSkipped++;
                        continue;
                    }
                    try {
                        double ex = ec.getField(E_POS_X).getDouble(e);
                        double ey = ec.getField(E_POS_Y).getDouble(e);
                        double ez = ec.getField(E_POS_Z).getDouble(e);
                        double emx = ec.getField(E_MOT_X).getDouble(e);
                        double emy = ec.getField(E_MOT_Y).getDouble(e);
                        double emz = ec.getField(E_MOT_Z).getDouble(e);
                        float eyaw = ec.getField(E_YAW).getFloat(e);
                        float epitch = ec.getField(E_PITCH).getFloat(e);
                        if (!(Double.isFinite(ex) && Double.isFinite(ey) && Double.isFinite(ez)
                                && Double.isFinite(emx) && Double.isFinite(emy) && Double.isFinite(emz))) {
                            entSkipped++;
                            continue;
                        }
                        if (entSb.length() > 0) {
                            entSb.append(',');
                        }
                        entSb.append("{\"kind\":\"").append(id)
                                .append("\",\"x\":").append(ex)
                                .append(",\"y\":").append(ey)
                                .append(",\"z\":").append(ez)
                                .append(",\"mx\":").append(emx)
                                .append(",\"my\":").append(emy)
                                .append(",\"mz\":").append(emz)
                                .append(",\"yaw\":").append(eyaw)
                                .append(",\"pitch\":").append(epitch);
                        if (living != null && living.isInstance(e)) {
                            try {
                                entSb.append(",\"health\":")
                                        .append(healthField(world, e).getInt(e));
                            } catch (Exception ignored) {
                                // health 面 miss=省略键（读侧按非 living 形制）
                            }
                        }
                        entSb.append('}');
                    } catch (Exception ignore) {
                        entSkipped++;
                    }
                }
            } catch (Exception ignore) {
                entSb.setLength(0); // 实体面调用失败=无键（旧 export 形制兼容）
                entSkipped = 0;
            }
        }
        Set<Long> emitted = new HashSet<Long>();
        int conflicts = 0;
        int retained = 0; // [L-48a] 本批导出中来自 RETAINED 的件数
        sb.append(",\"chunks\":[");
        boolean first = true;
        if (f.mapMode) {
            Map<?, ?> m = (Map<?, ?>) f.chunkMap.get(prov);
            for (Map.Entry<?, ?> e : m.entrySet()) {
                Object key = e.getKey();
                if (f.blocks == null) { // 键/块类首件惰性解析（零硬编码类名）
                    f.blocks = declaredField(e.getValue().getClass(), T.chunkBlocksF);
                    f.posX = declaredField(key.getClass(), T.chunkPosXF);
                    f.posZ = declaredField(key.getClass(), T.chunkPosZF);
                }
                int x = f.posX.getInt(key);
                int z = f.posZ.getInt(key);
                long pk = packChunk(x, z);
                if (dirtyOnly && !DIRTY_CHUNKS.contains(pk)) {
                    continue;
                }
                if (!first) {
                    sb.append(',');
                }
                first = false;
                sb.append("{\"x\":").append(x).append(",\"z\":").append(z);
                appendRleBytes(sb, "blocks", (byte[]) f.blocks.get(e.getValue()));
                sb.append('}');
                emitted.add(pk);
            }
        } else {
            // [L-47] Proxy 装闸时游戏真值=缓存优先（注入件覆盖环上旧件；环件被
            // provider 路遮蔽不再可达），环数组只补缓存外坐标。
            Object[] arr = (Object[]) f.chunkArray.get(prov);
            for (int slot = 0; slot < arr.length; slot++) {
                Object c = arr[slot];
                if (c == null) {
                    continue;
                }
                int x = f.posX.getInt(c);
                int z = f.posZ.getInt(c);
                long pkRing = packChunk(x, z);
                if (proxyActive && is.cache.containsKey(Long.valueOf(pkRing))) {
                    continue; // 缓存件为准，环上同坐标=被遮蔽旧件
                }
                if ((((x & 31) | ((z & 31) << 5)) != slot)
                        || !((Boolean) f.isAt.invoke(c, Integer.valueOf(x), Integer.valueOf(z)))
                                .booleanValue()) {
                    conflicts++; // 槽位冲突/错位件=环数组覆盖现场，跳过不入账
                    continue;
                }
                long pk = packChunk(x, z);
                if (dirtyOnly && !DIRTY_CHUNKS.contains(pk)) {
                    continue;
                }
                if (!first) {
                    sb.append(',');
                }
                first = false;
                sb.append("{\"x\":").append(x).append(",\"z\":").append(z);
                appendRleBytes(sb, "blocks", (byte[]) f.blocks.get(c));
                if (f.nibble != null) {
                    appendRleNibble(sb, "data", (byte[]) f.nibble.get(f.data.get(c)));
                    appendRleNibble(sb, "skyLight", (byte[]) f.nibble.get(f.sky.get(c)));
                    appendRleNibble(sb, "blockLight", (byte[]) f.nibble.get(f.blockLight.get(c)));
                }
                if (f.height != null) {
                    appendByteArray(sb, "heightMap", (byte[]) f.height.get(c));
                }
                sb.append('}');
                emitted.add(pk);
            }
            // [L-47] Proxy 注入缓存补集（环外/被覆盖件——自读自写闭环账）
            if (proxyActive) {
                for (Map.Entry<Long, Object> e : is.cache.entrySet()) {
                    long pk = e.getKey().longValue();
                    if (emitted.contains(Long.valueOf(pk))) {
                        continue;
                    }
                    Object c = e.getValue();
                    if (dirtyOnly && !DIRTY_CHUNKS.contains(Long.valueOf(pk))) {
                        continue;
                    }
                    int x = f.posX.getInt(c);
                    int z = f.posZ.getInt(c);
                    if (!first) {
                        sb.append(',');
                    }
                    first = false;
                    sb.append("{\"x\":").append(x).append(",\"z\":").append(z);
                    appendRleBytes(sb, "blocks", (byte[]) f.blocks.get(c));
                    if (f.nibble != null) {
                        appendRleNibble(sb, "data", (byte[]) f.nibble.get(f.data.get(c)));
                        appendRleNibble(sb, "skyLight", (byte[]) f.nibble.get(f.sky.get(c)));
                        appendRleNibble(sb, "blockLight", (byte[]) f.nibble.get(f.blockLight.get(c)));
                    }
                    if (f.height != null) {
                        appendByteArray(sb, "heightMap", (byte[]) f.height.get(c));
                    }
                    sb.append('}');
                    emitted.add(Long.valueOf(pk));
                }
            }
            // [L-48a] 驱逐保留补集：miss 路径抓下的脏件（已脱环，数组引用接管）。
            // RETAINED 成员按构造皆脏，dirtyOnly 过滤天然通过，不再入 dirtyMissing。
            for (Map.Entry<Long, Retained> e : RETAINED.entrySet()) {
                long pk = e.getKey().longValue();
                if (emitted.contains(Long.valueOf(pk))) {
                    continue;
                }
                Retained r = e.getValue();
                if (!first) {
                    sb.append(',');
                }
                first = false;
                sb.append("{\"x\":").append(r.x).append(",\"z\":").append(r.z);
                appendRleBytes(sb, "blocks", r.blocks);
                if (r.data != null) {
                    appendRleNibble(sb, "data", r.data);
                    appendRleNibble(sb, "skyLight", r.sky);
                    appendRleNibble(sb, "blockLight", r.light);
                }
                if (r.height != null) {
                    appendByteArray(sb, "heightMap", r.height);
                }
                sb.append('}');
                emitted.add(Long.valueOf(pk));
                retained++;
            }
        }
        sb.append(']');
        sb.append(",\"loaded\":").append(emitted.size());
        if (conflicts > 0) {
            sb.append(",\"slotConflicts\":").append(conflicts);
        }
        if (retained > 0) {
            sb.append(",\"retained\":").append(retained);
        }
        // [L-48b] 噪声种子腿：Perlin 构造流 2²² 枚举还原（账本 §39⑩）。
        // capture 对象=裸 LOSG（proxyActive 时 prov 已解回 delegate）；
        // 0227 mapMode=噪声腿未取证另批（与 saveimport 0227 腿同纪律），跳过不炸账。
        if (!f.mapMode) {
            NoiseSeed.Captured ns = NoiseSeed.capture(prov);
            sb.append(",\"streams\":[");
            for (int i = 0; i < ns.seeds.length; i++) {
                if (i > 0) {
                    sb.append(',');
                }
                sb.append(ns.seeds[i]);
            }
            sb.append(']').append(",\"streamOrigin\":\"").append(ns.origin).append('"');
        }
        // [L-48k] 实体捕获段（SaveAssemble 按 floor>>>4 游戏约定分桶进 chunk Entities；
        // entitiesSkipped=未知类/字段不可达计数账）
        if (entSb.length() > 0) {
            sb.append(",\"entities\":[").append(entSb).append(']');
        }
        if (entSkipped > 0) {
            sb.append(",\"entitiesSkipped\":").append(entSkipped);
        }
        // [E1] 容器 TE 捕获段（账本 §52）：0227/0313 agent 登记表→export.tiles
        // →SaveAssemble 分桶进 chunk TileEntities(0415 形)。无件=省键。
        if (ReimplContainers.active()) {
            try {
                String tiles = ReimplContainers.exportTiles(world);
                if (tiles.length() > 0) {
                    sb.append(",\"tiles\":[").append(tiles).append(']');
                }
            } catch (Exception ignore) {
                // TE 面失败=省键（不炸 saveexport 主账）
            }
        }
        sb.append(",\"dirtyMissing\":[");
        boolean fmiss = true;
        for (Long d : DIRTY_CHUNKS) {
            if (!emitted.contains(d)) {
                if (!fmiss) {
                    sb.append(',');
                }
                fmiss = false;
                sb.append(unpackX(d)).append(',').append(unpackZ(d));
            }
        }
        sb.append("]}");
        return sb.toString();
    }

    /** [L-46] save-export 反射面惰性解析（仅游戏线程；缓存=当前代，跨代防污染同
     *  cachedBlockList 纪律——resolve 首行清 saveFace）。 */
    private static SaveFace saveFace(Object world) throws Exception {
        SaveFace f = saveFace;
        if (f != null) {
            return f;
        }
        f = new SaveFace();
        f.provider = declaredField(world.getClass(), T.providerF);
        Object prov = f.provider.get(world);
        Class<?> pc = prov.getClass();
        if (T.chunkArrayF != null) {
            f.chunkArray = declaredField(pc, T.chunkArrayF);
            Class<?> cc = f.chunkArray.getType().getComponentType();
            f.blocks = declaredField(cc, T.chunkBlocksF);
            if (T.chunkDataF != null) {
                f.data = declaredField(cc, T.chunkDataF);
                f.sky = declaredField(cc, T.chunkSkyF);
                f.blockLight = declaredField(cc, T.chunkBlockLightF);
                f.nibble = declaredField(f.data.getType(), T.chunkNibbleF);
            }
            if (T.chunkHeightF != null) {
                f.height = declaredField(cc, T.chunkHeightF);
            }
            f.posX = declaredField(cc, T.chunkPosXF);
            f.posZ = declaredField(cc, T.chunkPosZF);
            f.isAt = cc.getDeclaredMethod(T.chunkIsAtM, int.class, int.class);
            f.isAt.setAccessible(true);
        } else {
            f.mapMode = true; // 0227：Map<ChunkPosition,Chunk>，键 public a/b=x/z
            f.chunkMap = declaredField(pc, T.chunkMapF);
        }
        saveFace = f;
        return f;
    }

    private static long packChunk(int x, int z) {
        return ((long) x << 32) | (z & 0xFFFFFFFFL);
    }

    /** [L-48a] 脏件快照（引用接管，非拷贝）入 RETAINED。仅游戏线程。 */
    private static void retainSnapshot(SaveFace f, Object c, int x, int z) throws Exception {
        Retained r = new Retained();
        r.x = x;
        r.z = z;
        r.blocks = (byte[]) f.blocks.get(c);
        if (f.nibble != null) {
            r.data = (byte[]) f.nibble.get(f.data.get(c));
            r.sky = (byte[]) f.nibble.get(f.sky.get(c));
            r.light = (byte[]) f.nibble.get(f.blockLight.get(c));
        }
        if (f.height != null) {
            r.height = (byte[]) f.height.get(c);
        }
        RETAINED.put(Long.valueOf(packChunk(x, z)), r);
    }

    /** [L-48a] 装闸时刻环数组全扫：已在环上、属脏集、未入 RETAINED 的件先接管理。
     *  与 cache 重叠无害（saveExport 判序=cache 先、RETAINED 补集去重）。 */
    private static void retainRingDirty(Object[] arr, SaveFace f) throws Exception {
        for (int slot = 0; slot < arr.length; slot++) {
            Object c = arr[slot];
            if (c == null) {
                continue;
            }
            int x = f.posX.getInt(c);
            int z = f.posZ.getInt(c);
            Long key = Long.valueOf(packChunk(x, z));
            if (RETAINED.containsKey(key) || !DIRTY_CHUNKS.contains(key)) {
                continue;
            }
            retainSnapshot(f, c, x, z);
        }
    }

    private static int unpackX(Long p) {
        return (int) (p.longValue() >> 32);
    }

    private static int unpackZ(Long p) {
        return (int) p.longValue();
    }

    /**
     * [L-47] saveimport（§22⑤ LOAD 腿兑现，era 自读自写=给无存档版本接入存档功能）：
     * 读 0327 格式世界目录（level.dat + 散件 c.&lt;b36&gt;/&lt;b36&gt;/c.*.dat，SaveAssemble 输出
     * 同形；命令通道 MAX_FILE=4096 装不下单件 17KB，磁盘读路线=唯一解）→
     * Chunk public 构造器 (World,byte[],II)（§22① 六件全在位）+ NibbleArray(int) 构造器
     * + 反射写 private byte[]（六件无 (byte[]) 构造器=0327 独有腿）→ q/u 字段换
     * Proxy(ICPI)：b(II) 命中回缓存、miss 调原 provider 入缓存（顺带治好原版失忆=
     * §22⑤）；a(II)Z 命中或委托；第三腿（0313 a()V／0320+ a(ICPI,II)V）纯委托——
     * 方法按 (II)+返回型分派（接口仅 2~3 法，字母 a/b 五件恒定，零新表槽）。
     * 回灌腿=setTime/setSpawn（L-22 类型自适应复用）。0227=CPG.h map 直塞另批
     * （本腿 require chunkArrayF 响亮 UNSUPPORTED）；[L-48b] 噪声种子腿已兑现：
     * level.dat Data.MCA{Origin,Mode=captured,Streams} 装闸前对裸 LOSG 重放
     * Perlin 数组（账本 §39⑩），未落盘区块再生=旧会话逐位；RandomSeed 记账回显照旧。
     * 覆写纪律（12-01 会话）：Proxy 缓存命中先于 LOSG 环数组=注入件天然等生成完成。
     * 仅游戏线程（op drain 与 provider 调用同线程，缓存 HashMap 无锁）。
     */
    public static String saveImport(Object world, File dir) throws Exception {
        require("providerF", T.providerF);
        // [E2] 0227 map 直塞腿兑现（§22⑤ 设计、账本 §52）：chunkArrayF 未钉而
        // chunkMapF 已钉=CPG.h Map<ChunkPosition,Chunk> 直塞——Chunk(CPG,byte[])、
        // ChunkPosition(CPG,II) 全 public 实 ctor（javap 实锤），0227 无 ICPI=
        // provider 即真对象、无 Proxy 装闸。0313+ 现腿逐字不动。
        require("chunkArrayF|chunkMapF",
                T.chunkArrayF != null ? T.chunkArrayF : T.chunkMapF);
        final boolean mapMode = T.chunkArrayF == null;
        SaveFace f = saveFace(world);
        Object prov = f.provider.get(world);
        ImportSession is = importSession;
        boolean installed = !mapMode && is != null && prov == is.proxy;
        Object delegate = installed ? is.delegate : prov;
        // [L-48a] 装闸前先扫一遍环数组：本会话已在环上、但不在导入集内的脏件
        // （典型=先 place 后 saveimport 的时序）此刻还没经过 miss 腿，
        // 不补这一刀就要等驱逐才入 RETAINED，中途换世界即永失。
        if (!installed && !mapMode) {
            retainRingDirty((Object[]) f.chunkArray.get(delegate), f);
        }
        if (!installed && !mapMode) {
            is = new ImportSession();
            is.delegate = delegate;
        }
        Class<?> cc;
        Constructor<?> chunkCtor;
        Constructor<?> nibCtor = null;
        if (mapMode) {
            cc = null;
            chunkCtor = null; // 键/块类=map 首件惰性解析（同 saveExport 纪律）
        } else {
            cc = f.chunkArray.getType().getComponentType();
            chunkCtor = cc.getConstructor(world.getClass(), byte[].class,
                    int.class, int.class); // §22① public (World,byte[],II)V 六件全同形
            chunkCtor.setAccessible(true); // era 混淆类=包私有（public 成员≠类可访问，l47si1 实锤）
            nibCtor = f.data.getType().getConstructor(int.class); // e.c(int)size
            nibCtor.setAccessible(true);
        }
        // ---- 散件读入（递归扫 c.*.dat，坐标以 NBT xPos/zPos 为真，文件名仅导航） ----
        int imported = 0;
        int skipped = 0;
        java.util.List<String> bad = new java.util.ArrayList<String>();
        // [E2] era 读回收集（0415 键形，账本 §52）：chunk dat Entities/TileEntities
        // 值腿（saveExport tiles 段+SaveAssemble 分桶的逆腿）。
        // [持久化收口批] 收集门扩原生世代：0316+ 无 entityMapClassG 但有
        // spawnEntityM——import 语义=含实体复原，dat Entities 键必须照收
        // （旧门只认双轨=0316+ 实体永不回灌，本轮活测实锤）。
        java.util.List<Object> eraEnts = (ReimplCore.active() || M_SPAWN_ENTITY != null)
                ? new java.util.ArrayList<Object>() : null;
        java.util.List<Object> eraTiles = ReimplContainers.active()
                ? new java.util.ArrayList<Object>() : null;
        Map<Object, Object> cpgMap = null; // map 直塞（0227）：CPG.h 真图+惰性 ctor
        Constructor<?> posCtor = null;
        File[] sub = dir.listFiles();
        if (sub == null) {
            throw new Rejected("saveimport: dir not readable: " + dir.getPath());
        }
        for (File d : sub) {
            if (!d.isDirectory()) {
                continue;
            }
            File[] deep = d.listFiles();
            if (deep == null) {
                continue;
            }
            for (File dd : deep) {
                if (!dd.isDirectory()) {
                    continue;
                }
                File[] files = dd.listFiles();
                if (files == null) {
                    continue;
                }
                for (File cf : files) {
                    String nm = cf.getName();
                    if (!nm.startsWith("c.") || !nm.endsWith(".dat")) {
                        continue;
                    }
                    Map<String, Object> lvl = readChunkDat(cf);
                    if (lvl == null) {
                        skipped++;
                        bad.add(nm);
                        continue;
                    }
                    int x = (int) ((Number) lvl.get("xPos")).intValue();
                    int z = (int) ((Number) lvl.get("zPos")).intValue();
                    byte[] blocks = (byte[]) lvl.get("Blocks");
                    if (blocks == null || blocks.length != 32768) {
                        skipped++;
                        bad.add(nm + " blocks");
                        continue;
                    }
                    if (mapMode) {
                        // [E2] 0227 CPG.h 直塞（§22⑤）：键/块类=map 首件运行时取，
                        // 无 ICPI=不装 Proxy，游戏 provider 直读 map。
                        if (eraEnts != null) {
                            Object el = lvl.get("Entities");
                            if (el instanceof java.util.List) {
                                eraEnts.addAll((java.util.List<?>) el);
                            }
                        }
                        if (eraTiles != null) {
                            Object tl = lvl.get("TileEntities");
                            if (tl instanceof java.util.List) {
                                eraTiles.addAll((java.util.List<?>) tl);
                            }
                        }
                        if (cpgMap == null) {
                            cpgMap = (Map<Object, Object>) f.chunkMap.get(prov);
                            if (cpgMap.isEmpty()) {
                                throw new UnsupportedOp("saveimport 0227: empty CPG map");
                            }
                            Map.Entry<Object, Object> any = cpgMap.entrySet().iterator().next();
                            Class<?> pc = prov.getClass();
                            chunkCtor = any.getValue().getClass().getConstructor(pc, byte[].class);
                            posCtor = any.getKey().getClass().getConstructor(pc, int.class,
                                    int.class);
                            chunkCtor.setAccessible(true);
                            posCtor.setAccessible(true);
                        }
                        Object ch = chunkCtor.newInstance(prov, blocks);
                        Object pos = posCtor.newInstance(prov, Integer.valueOf(x),
                                Integer.valueOf(z));
                        cpgMap.put(pos, ch);
                        imported++;
                        continue;
                    }
                    if (eraEnts != null) {
                        Object el = lvl.get("Entities");
                        if (el instanceof java.util.List) {
                            eraEnts.addAll((java.util.List<?>) el);
                        }
                    }
                    if (eraTiles != null) {
                        Object tl = lvl.get("TileEntities");
                        if (tl instanceof java.util.List) {
                            eraTiles.addAll((java.util.List<?>) tl);
                        }
                    }
                    Object ch = chunkCtor.newInstance(world, blocks, Integer.valueOf(x),
                            Integer.valueOf(z));
                    byte[] data = (byte[]) lvl.get("Data");
                    byte[] sky = (byte[]) lvl.get("SkyLight");
                    byte[] light = (byte[]) lvl.get("BlockLight");
                    byte[] height = (byte[]) lvl.get("HeightMap");
                    if (data != null && sky != null && light != null) {
                        f.data.set(ch, nibFrom(nibCtor, f, data, nm, "Data"));
                        f.sky.set(ch, nibFrom(nibCtor, f, sky, nm, "SkyLight"));
                        f.blockLight.set(ch, nibFrom(nibCtor, f, light, nm, "BlockLight"));
                    }
                    if (height != null && height.length == 256) {
                        f.height.set(ch, height);
                    }
                    is.cache.put(Long.valueOf(packChunk(x, z)), ch);
                    imported++;
                }
            }
        }
        // ---- level.dat 回灌（Time/spawn；RandomSeed 记账回显） ----
        long time = -1;
        int sx = 0, sy = 0, sz = 0;
        long seed = 0;
        int streamsReplayed = 0;
        // [L-48g] 玩家坐标回灌账（Data.MCA.PlayerPos=List<Double> x3，SaveAssemble 同形）
        // [L-48k] 升级为 Data.Player 优先（0415 形，判决①）：Motion/Rotation/Health
        // 一并回灌；无 Player 件回退 PlayerPos 旧档腿（L-48g 行为逐字保留）。
        boolean hasPlayerPos = false;
        double ppx = 0, ppy = 0, ppz = 0;
        float ppYaw = 0, ppPitch = 0;
        Integer ppHealth = null;
        File ld = new File(dir, "level.dat");
        if (ld.isFile()) {
            NbtCodec.Root r = NbtCodec.readGz(readAll(ld));
            Map<?, ?> root = (Map<?, ?>) r.value;
            Map<?, ?> data = (Map<?, ?>) root.get("Data");
            if (data != null) {
                if (data.get("RandomSeed") != null) {
                    seed = ((Number) data.get("RandomSeed")).longValue();
                }
                if (worldTime != null && data.get("Time") != null) {
                    time = ((Number) data.get("Time")).longValue();
                    setTime(world, time);
                }
                if (spawnX != null && data.get("SpawnX") != null) {
                    sx = ((Number) data.get("SpawnX")).intValue();
                    sy = ((Number) data.get("SpawnY")).intValue();
                    sz = ((Number) data.get("SpawnZ")).intValue();
                    setSpawn(world, sx, sy, sz);
                }
                // [L-48k] Data.Player 优先读腿（0415 形，判决①）：Pos/Motion/Rotation
                // 元素 Number 双容（自家写=Double/Float，手制件 Float/Double 混形亦读）；
                // Health→ppHealth 直写账；Player 缺/Pos 形制不符=落 MCA.PlayerPos
                // 回退腿（L-48g 旧档行为零变化）。
                Object plC = data.get("Player");
                if (plC instanceof Map) {
                    Map<?, ?> pm = (Map<?, ?>) plC;
                    double[] pos = numTriple(pm.get("Pos"));
                    if (pos != null) {
                        ppx = pos[0];
                        ppy = pos[1];
                        ppz = pos[2];
                        hasPlayerPos = true;
                        float[] rot = numPair(pm.get("Rotation"));
                        if (rot != null) {
                            ppYaw = rot[0];
                            ppPitch = rot[1];
                        }
                        Object hp = pm.get("Health");
                        if (hp instanceof Number) {
                            ppHealth = Integer.valueOf(((Number) hp).intValue());
                        }
                    }
                }
                // [L-48b] 噪声种子腿：MCA 扩展段重放（账本 §39⑩ 实施设计）——
                // 装闸前对裸 LOSG 换 Perlin 数组元素，未落盘区块再生=旧会话逐位。
                // 无 MCA 段（L-46/47 时代组装件/手工档）=静默跳过，只保记账回显。
                Object mca = data.get("MCA");
                if (mca instanceof Map) {
                    Map<?, ?> mm = (Map<?, ?>) mca;
                    // [L-48g] PlayerPos 独立读腿（SaveAssemble 同形=List<Double> x3；
                    // 手制件 List<Long> 亦 Number 兼容）：先于噪声段读，形制不符=
                    // 视同无键静默跳过（旧档零 PlayerPos=旧行为）。
                    // [L-48k] 降级为回退腿：Data.Player 优先读命中=不再覆盖。
                    Object pp = mm.get("PlayerPos");
                    if (!hasPlayerPos && pp instanceof java.util.List
                            && ((java.util.List<?>) pp).size() == 3) {
                        java.util.List<?> pl = (java.util.List<?>) pp;
                        Object ox = pl.get(0), oy = pl.get(1), oz = pl.get(2);
                        if (ox instanceof Number && oy instanceof Number && oz instanceof Number) {
                            ppx = ((Number) ox).doubleValue();
                            ppy = ((Number) oy).doubleValue();
                            ppz = ((Number) oz).doubleValue();
                            hasPlayerPos = true;
                        }
                    }
                    // 噪声段：[L-48g] 起 Streams/Mode 在位才校验重放——player-only
                    // MCA（0227 无 streams 件）=静默跳过，不炸会话。旧件（两键恒在）
                    // 校验行为逐字不变。
                    Object st = mm.get("Streams");
                    Object mode = mm.get("Mode");
                    if (st != null || mode != null) {
                        if (!"captured".equals(mode)) {
                            throw new Rejected("saveimport: MCA.Mode unsupported: " + mode);
                        }
                        if (!(st instanceof java.util.List)) {
                            throw new Rejected("saveimport: MCA.Streams missing/not a list");
                        }
                        java.util.List<?> sl = (java.util.List<?>) st;
                        long[] seeds = new long[sl.size()];
                        for (int i = 0; i < seeds.length; i++) {
                            Object e = sl.get(i);
                            if (!(e instanceof Number)) {
                                throw new Rejected("saveimport: MCA.Streams[" + i + "] not a number");
                            }
                            seeds[i] = ((Number) e).longValue();
                        }
                        Object org = mm.get("Origin");
                        streamsReplayed = NoiseSeed.replay(delegate, seeds,
                                org instanceof String ? (String) org : null);
                    }
                }
            }
        }
        // ---- Proxy 装闸（仅首次；mapMode=0227 无 ICPI 不装） ----
        if (!installed && !mapMode) {
            Class<?> iface = f.provider.getType();
            if (!iface.isInterface()) {
                iface = null;
                for (Class<?> c : delegate.getClass().getInterfaces()) {
                    if (hasProvideMethod(c, cc)) {
                        iface = c;
                        break;
                    }
                }
                if (iface == null) {
                    throw new UnsupportedOp("saveimport: ICPI interface not found on provider");
                }
            }
            is.proxy = Proxy.newProxyInstance(iface.getClassLoader(),
                    new Class<?>[]{iface}, new ProviderHandler(delegate, is.cache, cc, f));
            f.provider.set(world, is.proxy);
            importSession = is;
        }
        // [E2/E1] era 读回腿（账本 §52）：清旧登记→chunk dat Entities/TileEntities
        // 重建入双轨/登记表。先清后建=同会话重复 saveimport 幂等。失败只记账不炸主腿。
        int eraEntsRead = 0;
        int eraTilesRead = 0;
        String eraLeg = null;
        if (eraEnts != null || eraTiles != null) {
            try {
                ReimplCore.onWorldSwitch();
                ReimplContainers.onWorldSwitch();
                if (eraEnts != null) {
                    eraEntsRead = eraReadbackEntities(world, eraEnts);
                }
                if (eraTiles != null) {
                    eraTilesRead = ReimplContainers.readbackTiles(world, eraTiles);
                }
                eraLeg = "ok";
            } catch (Exception e) {
                String m = e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage();
                eraLeg = "failed " + m.replace('"', '\'').replace('\\', '/');
            }
        }
        // [L-48g] 玩家坐标回灌腿：排在 spawn 回灌与 Proxy 换装主腿之后——失败
        // 只记账进 detail，不得炸掉换装会话（旧档无 PlayerPos=hasPlayerPos false
        // 静默跳过）。[L-48k] 旋转/生命腿接通：Data.Player 优先读带 Rotation/Health
        // （MCA.PlayerPos 回退件=0.0F 占位同旧行为）；Health 直写 healthField
        // （sethealth 同通路，绕过治疗钳制）。invokeSetPosRot 档位二自适配
        // 5 参透传/3 参不含旋转。
        String playerLeg = null;
        if (hasPlayerPos) {
            try {
                Object p = worldPlayer(world);
                if (p == null) {
                    playerLeg = "skipped no-player";
                } else if (setPosRot == null || ePosX == null || ePosY == null || ePosZ == null) {
                    playerLeg = "skipped tp-face-unresolved";
                } else {
                    invokeSetPosRot(p, ppx, ppy, ppz, ppYaw, ppPitch);
                    if (ppHealth != null) {
                        try {
                            healthField(world, p).setInt(p, ppHealth.intValue());
                        } catch (Exception ignored) {
                            // health 面不可达=保持现值（坐标/旋转回灌不受连坐）
                        }
                    }
                    playerLeg = "ok";
                }
            } catch (Exception e) {
                String m = e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage();
                playerLeg = "failed " + m.replace('"', '\'').replace('\\', '/');
            }
        }
        StringBuilder sb = new StringBuilder(256);
        sb.append("{\"versionId\":\"").append(T.versionId).append('"')
                .append(",\"imported\":").append(imported)
                .append(",\"skipped\":").append(skipped)
                .append(",\"cacheSize\":").append(is == null ? 0 : is.cache.size())
                .append(",\"time\":").append(time)
                .append(",\"spawnX\":").append(sx)
                .append(",\"spawnY\":").append(sy)
                .append(",\"spawnZ\":").append(sz)
                .append(",\"randomSeed\":").append(seed)
                .append(",\"streams\":").append(streamsReplayed)
                .append(",\"proxy\":\"").append(mapMode ? "map" : (installed ? "already" : "installed")).append('"');
        if (eraLeg != null) {
            sb.append(",\"ReimplCore\":").append(eraEntsRead)
                    .append(",\"eraTiles\":").append(eraTilesRead)
                    .append(",\"era\":\"").append(eraLeg).append('"');
        }
        if (playerLeg != null) {
            sb.append(",\"player\":\"").append(playerLeg).append('"');
        }
        if (!bad.isEmpty()) {
            sb.append(",\"bad\":[");
            for (int i = 0; i < bad.size(); i++) {
                if (i > 0) {
                    sb.append(',');
                }
                sb.append('"').append(bad.get(i)).append('"');
            }
            sb.append(']');
        }
        sb.append('}');
        return sb.toString();
    }

    /** 散件 .dat → Level compound（结构错位/缺 Level=返回 null 响亮计数，不炸会话）。 */
    private static Map<String, Object> readChunkDat(File cf) {
        try {
            NbtCodec.Root r = NbtCodec.readGz(readAll(cf));
            Object v = r.value;
            if (!(v instanceof Map)) {
                return null;
            }
            Object lvl = ((Map<?, ?>) v).get("Level");
            return lvl instanceof Map ? (Map<String, Object>) lvl : null;
        } catch (Exception e) {
            return null;
        }
    }

    private static Object nibFrom(Constructor<?> nibCtor, SaveFace f, byte[] src,
            String nm, String key) throws Exception {
        if (src.length != 16384) {
            throw new Rejected("saveimport: " + nm + " " + key + " len " + src.length + " != 16384");
        }
        Object nib = nibCtor.newInstance(Integer.valueOf(32768)); // e.c(int size)，内部 byte[size/2]
        f.nibble.set(nib, src);
        return nib;
    }

    /** 接口含 (II)→Chunk 法=ICPI 判据（provider 字段类型非接口时的回退定位）。 */
    private static boolean hasProvideMethod(Class<?> iface, Class<?> chunkCls) {
        for (Method m : iface.getMethods()) {
            Class<?>[] p = m.getParameterTypes();
            if (p.length == 2 && p[0] == int.class && p[1] == int.class && m.getReturnType() == chunkCls) {
                return true;
            }
        }
        return false;
    }

    /** [L-47] Proxy(ICPI) handler：b(II) 缓存优先，a(II)Z 命中或委托，余腿纯委托。
     *  [L-48a] miss 委托前加驱逐保留腿（retainEvicted），环数组账面见 SaveFace。 */
    private static final class ProviderHandler implements InvocationHandler {
        private final Object delegate;
        private final Map<Long, Object> cache;
        private final Class<?> chunkCls;
        private final SaveFace face; // [L-48a] 驱逐保留所需反射面（chunkArray/posX/posZ/五数组）

        ProviderHandler(Object delegate, Map<Long, Object> cache, Class<?> chunkCls, SaveFace face) {
            this.delegate = delegate;
            this.cache = cache;
            this.chunkCls = chunkCls;
            this.face = face;
        }

        public Object invoke(Object proxy, Method m, Object[] args) throws Throwable {
            Class<?>[] p = m.getParameterTypes();
            if (p.length == 2 && p[0] == int.class && p[1] == int.class) {
                int x = ((Integer) args[0]).intValue();
                int z = ((Integer) args[1]).intValue();
                Long pk = Long.valueOf(packChunk(x, z));
                if (m.getReturnType() == chunkCls) {
                    Object c = cache.get(pk);
                    if (c != null) {
                        return c;
                    }
                    retainEvicted(x, z); // [L-48a] 委托=LOSG 就地覆盖 slot，先抓旧脏件
                    Object r = call(m, args);
                    if (r != null) {
                        cache.put(pk, r);
                    }
                    return r;
                }
                if (m.getReturnType() == boolean.class) {
                    if (cache.containsKey(pk)) {
                        return Boolean.TRUE;
                    }
                    return call(m, args);
                }
            }
            return call(m, args);
        }

        /** [L-48a] 驱逐保留：委托生成/加载会覆盖 slot=(x&31)|((z&31)<<5) 的旧件。
         *  旧件≠本次目标 且 ∈DIRTY_CHUNKS 且未缓存未保留 → 五数组引用接管入 RETAINED
         *  （旧件脱钩后唯一持有者=本快照，零拷贝）。反射异常响亮外溢=宁可 op ERROR
         *  不静默丢件（此腿在 op 执行期同线程，无 tick 内新异常面扩大：委托本就抛）。 */
        private void retainEvicted(int x, int z) throws Exception {
            SaveFace f = face;
            if (f == null || f.chunkArray == null) {
                return; // 0227 map 腿=另批（saveimport 已 require chunkArrayF）
            }
            Object[] arr = (Object[]) f.chunkArray.get(delegate);
            int slot = (x & 31) | ((z & 31) << 5);
            if (arr == null || slot < 0 || slot >= arr.length) {
                return;
            }
            Object old = arr[slot];
            if (old == null) {
                return;
            }
            int ox = f.posX.getInt(old);
            int oz = f.posZ.getInt(old);
            long opk = packChunk(ox, oz);
            Long key = Long.valueOf(opk);
            if (opk == packChunk(x, z) || cache.containsKey(key) || RETAINED.containsKey(key)) {
                return; // 同件重取/已缓存/已保留=无损
            }
            if (!DIRTY_CHUNKS.contains(key)) {
                return; // 未改件=48b 噪声腿再生，不占内存
            }
            retainSnapshot(f, old, ox, oz);
        }

        /** 委托腿：era ICPI 可能包私有（l47si1 教训=public 成员≠类可访问），
         *  按实现类解析 public 法+setAccessible 再调。 */
        private Object call(Method m, Object[] args) throws Throwable {
            Method dm = delegate.getClass().getMethod(m.getName(), m.getParameterTypes());
            dm.setAccessible(true);
            try {
                return dm.invoke(delegate, args);
            } catch (InvocationTargetException e) {
                throw e.getCause();
            }
        }
    }

    private static byte[] readAll(File f) throws java.io.IOException {
        java.io.InputStream in = new java.io.FileInputStream(f);
        try {
            java.io.ByteArrayOutputStream bo = new java.io.ByteArrayOutputStream((int) f.length());
            byte[] buf = new byte[8192];
            int n;
            while ((n = in.read(buf)) > 0) {
                bo.write(buf, 0, n);
            }
            return bo.toByteArray();
        } finally {
            in.close();
        }
    }

    /** [L-46] byte[] → RLE `val:count|`（无符号值，ChunkExport.rle 同形）。 */
    private static void appendRleBytes(StringBuilder sb, String key, byte[] arr) {
        sb.append(",\"").append(key).append("\":\"");
        int run = -1, len = 0;
        boolean started = false;
        for (int i = 0; i < arr.length; i++) {
            int v = arr[i] & 0xFF;
            if (v == run) {
                len++;
            } else {
                if (len > 0) {
                    if (started) {
                        sb.append('|');
                    }
                    sb.append(run).append(':').append(len);
                    started = true;
                }
                run = v;
                len = 1;
            }
        }
        if (len > 0) {
            if (started) {
                sb.append('|');
            }
            sb.append(run).append(':').append(len);
        }
        sb.append('"');
    }

    /** [L-46] NibbleArray 内 byte[] → 展开 RLE（idx 偶低奇高，ChunkExport.nibble 同公式）。 */
    private static void appendRleNibble(StringBuilder sb, String key, byte[] arr) {
        sb.append(",\"").append(key).append("\":\"");
        int total = arr.length << 1;
        int run = -1, len = 0;
        boolean started = false;
        for (int i = 0; i < total; i++) {
            int b = arr[i >> 1] & 0xFF;
            int v = (i & 1) == 0 ? b & 0x0F : (b >> 4) & 0x0F;
            if (v == run) {
                len++;
            } else {
                if (len > 0) {
                    if (started) {
                        sb.append('|');
                    }
                    sb.append(run).append(':').append(len);
                    started = true;
                }
                run = v;
                len = 1;
            }
        }
        if (len > 0) {
            if (started) {
                sb.append('|');
            }
            sb.append(run).append(':').append(len);
        }
        sb.append('"');
    }

    /** [L-46] byte[] → 无符号整数数组（ChunkExport heightMap 同形）。 */
    private static void appendByteArray(StringBuilder sb, String key, byte[] arr) {
        sb.append(",\"").append(key).append("\":[");
        for (int i = 0; i < arr.length; i++) {
            if (i > 0) {
                sb.append(',');
            }
            sb.append(arr[i] & 0xFF);
        }
        sb.append(']');
    }

    /** 参数校验（案卷 §7 戒律：世界边界 y∈[1,127]，x/z ±32000000）。 */
    public static void validateCoords(int x, int y, int z) throws Rejected {
        if (y < 1 || y > 127) {
            throw new Rejected("y out of range [1,127]: " + y);
        }
        if (x < -32000000 || x > 32000000 || z < -32000000 || z > 32000000) {
            throw new Rejected("x/z out of world bounds");
        }
    }

    public static void validateBlockId(int id) throws Rejected {
        if (id < 0 || id > 255) {
            throw new Rejected("blockId out of range [0,255]: " + id);
        }
    }

    /** invoke 异常解包：游戏方法内抛出的异常映射 ERROR 文本。 */
    public static String unwrap(InvocationTargetException e) {
        Throwable c = e.getTargetException();
        return (c == null ? e : c).toString();
    }
}
