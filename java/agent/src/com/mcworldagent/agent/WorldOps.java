package com.mcworldagent.agent;

import com.mcworldagent.agent.modules.earlyinfdev.ReimplContainers;
import com.mcworldagent.agent.modules.earlyinfdev.ReimplCore;
import com.mcworldagent.agent.modules.earlyinfdev.ReimplExplosion;
import com.mcworldagent.agent.modules.earlyinfdev.ReimplSave;
import com.mcworldagent.agent.modules.earlyinfdev.ReimplSpawn;
import java.io.File;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;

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
    // VersionRegistry 表（0327/0618=L-65 起运行时 JSON 件）（取证注释随值迁移，案卷指针在该文件头）。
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
    // null 槽=旧线单写浮值面（181/0624 判决零变化）；pre2 首钉（表注见锚库 b1.9-pre2.json）。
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

    // D10 XP/效果面（表值；取证见 verscan/b1.8.1.md+src-minecraft-beta-1.8.1 树直读，
    // 原 build181 D10 段注 L-65 七刀随码退役=锚库 b1.8.1.json provenance 在案；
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

    // D11 饥饿面（表值；取证见 verscan/b1.8.1.md D11 段——FoodStats 四 private 字段，
    // 走 EntityPlayer.at() 访问器取实例再 getDeclaredField+setAccessible 写）。
    private static final Boolean CAP_HUNGER = T.capHunger;
    private static final String M_FOOD_STATS = T.foodStatsM;
    private static final String F_FOOD_LEVEL = T.foodLevelF;
    private static final String F_FOOD_SAT = T.foodSatF;

    // D13 游戏模式面（表值；取证见 verscan/b1.8.1.md D13 段——WorldInfo.gameType private int，
    // 经 timeHolder 取 WorldInfo 实例 getDeclaredField+setAccessible 写）。
    private static final Boolean CAP_GAMEMODE = T.capGamemode;
    private static final String F_GAME_TYPE = T.gameTypeF;

    // §159 Indev 换实例面（表值；取证注释见 VersionTable pc-swap 块+账本二卷 §159。
    // 门=capPcSwap，优先于 D13 旗标面；配方=GameModeSwitch 两元件直采
    // （Unsafe.allocateInstance 绕剥除构造器 + a=mc/b=旗标手填）+我方运行期增量
    // （onWorldChange 虚调=原生 mobSpawner/免伤门重建，§158④/§159 更正）。
    private static final Boolean CAP_PC_SWAP = T.capPcSwap;
    private static final String F_PC_FIELD = T.pcFieldF;
    private static final String G_PC_BASE = T.pcBaseG;
    private static final String G_PC_CREATIVE = T.pcCreativeG;
    private static final String G_PC_SP = T.pcSPG;
    private static final String F_PC_TESTMODE = T.pcTestModeF;
    private static final String F_PC_MCREf = T.pcMcRefF;
    private static final String M_PC_ONWC = T.pcOnWorldChangeM;
    private static final String D_PC_ONWC = T.pcOnWorldChangeDesc;
    private static final String F_SURVIVAL_WORLD = T.survivalWorldF;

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
    public static volatile Field worldTime;
    public static volatile Field spawnX;
    public static volatile Field spawnY;
    public static volatile Field spawnZ;
    private static volatile Field player;      // World.c（类型=Entity 基类，活体玩家）
    private static volatile Field playerList;  // 档位三回退：World.playerEntities（a1.1.2_01.k）
    private static volatile Class<?> entityClass; // Entity 基类（playerF 型或 entityClassG 装载）
    public static volatile Method setPosRot;  // Entity.b(DDDFF)V
    public static volatile Field ePosX, ePosY, ePosZ;
    public static volatile Field eMotX, eMotY, eMotZ;
    public static volatile Field eYaw, ePitch;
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
    private static volatile boolean explodeIsFloat; // [Indev 批1] 0223 a(Entity,FFFF)V float 坐标档
    private static volatile Method spawnEntity;  // World a(Entity)V
    private static volatile Constructor<?> itemCtor; // EntityItem (World,DDD,ItemStack)V
    private static volatile boolean itemCtorIsFloat; // [Indev 批1] 0223 (World,FFF,ItemStack)V（本件 javap 实锤非历代 DDD）
    private static volatile Field eIframes;      // Entity.K=heartsLife（惰性，eHealth 同模式）
    private static final Map<String, Constructor<?>> MOB_CTORS = new HashMap<String, Constructor<?>>();
    // tileentity 面惰性缓存（getchest/setchest/getfurnace 首用解析；仅游戏线程访问）
    private static volatile Method teGet;        // World h(III)->TE
    // IInventory 三方法**按 TE 类名缓存**（chest/furnace 异类 Method 对象不通用——无头首跑实锤）：
    // 值={size()I, get(I)Lk;, set(I,Lk;)V}
    private static final Map<String, Method[]> TE_METHODS = new HashMap<String, Method[]>();
    // [L-48k] saveExport 实体腿反查表（账本 §50）：类 FQCN→0413 存档 id 串
    // （MOB_CLASSES 反查+id 表；mob/monster=抽象 kind 不入表——实例类恒为叶）。
    public static final Map<String, String> ENTITY_ID_BY_CLASS = new HashMap<String, String>();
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
    private static volatile boolean playSoundIsFloat; // [Indev 批1] 0223 a(FFF,String,FF)V float 坐标档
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
    // §159 Indev 换实例面惰性缓存（Minecraft.playerController 字段 + sun.misc.Unsafe
    // 反射件——零编译期依赖，Object 持有）
    private static volatile Field pcSwapField;
    private static volatile Object pcUnsafe;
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
        ReimplSave.onWorldSwitch();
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
            if (entityClass != null) {
                Class<?> ec = entityClass;
                // [批4b 机制门，账本 §115] 0.31 Band A（1459/1231）setPosRotM 未钉
                // （a(FFF)V 仅位置=三分支不适配，判决不钉）、Band B（0104/0110）pitchF
                // 未钉（第 5 参弃写=无俯仰语义）——旧码整块 gate 在 M_SET_POS_ROT 且
                // getField(null) NPE 连坐全 op。改逐槽 null 守卫：已钉代解析序与结果零变化。
                if (M_SET_POS_ROT != null) {
                    // 档位二：0327 (DDDFF)V 五参 / 0618 (DDD)V 三参。
                    // a3-0618-3 活体翻案：0618 a(DDD)V 是 **protected final**——getMethod 只认
                    // public 报 NoSuchMethod 并连坐整块 resolve（listops 全堵）。改 getDeclaredMethod：
                    // 两版方法均声明于 Entity 基类（=pl.getType()，非实例子类），命中即等价；
                    // setAccessible 对 0327 public 版零影响。
                    setPosRot = "(FFFFF)V".equals(T.setPosRotDesc)
                            // [Indev 批1] 0223 Entity.b(FFFFF)V 全 float 档；且声明类=Entity
                            // 而 playerF=y 声明类型=EntityLiving（a.c.e）——爬父链解析。
                            ? declaredMethod(ec, M_SET_POS_ROT, float.class, float.class,
                                    float.class, float.class, float.class)
                            : "(DDD)V".equals(T.setPosRotDesc)
                            ? ec.getDeclaredMethod(M_SET_POS_ROT, double.class, double.class, double.class)
                            : ec.getDeclaredMethod(M_SET_POS_ROT, double.class, double.class, double.class,
                                    float.class, float.class);
                    setPosRot.setAccessible(true);
                }
                if (E_POS_X != null) {
                    ePosX = ec.getField(E_POS_X);
                }
                if (E_POS_Y != null) {
                    ePosY = ec.getField(E_POS_Y);
                }
                if (E_POS_Z != null) {
                    ePosZ = ec.getField(E_POS_Z);
                }
                if (E_MOT_X != null) {
                    eMotX = ec.getField(E_MOT_X);
                }
                if (E_MOT_Y != null) {
                    eMotY = ec.getField(E_MOT_Y);
                }
                if (E_MOT_Z != null) {
                    eMotZ = ec.getField(E_MOT_Z);
                }
                if (E_YAW != null) {
                    eYaw = ec.getField(E_YAW);
                }
                if (E_PITCH != null) {
                    ePitch = ec.getField(E_PITCH);
                }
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
    public static void require(String slot, Object pinned) throws UnsupportedOp {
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

    /** [Indev 批1] 声明类链方法解析（declaredField 同配方）：0223 setPosRot 声明在
     *  Entity 基类而 playerF=y 类型=EntityLiving——getDeclaredMethod 直取必 miss。
     *  仅新分支消费，既有代解析路零变化。 */
    public static Method declaredMethod(Class<?> c, String name, Class<?>... pts)
            throws NoSuchMethodException {
        for (Class<?> k = c; k != null; k = k.getSuperclass()) {
            try {
                Method m = k.getDeclaredMethod(name, pts);
                m.setAccessible(true);
                return m;
            } catch (NoSuchMethodException e) {
                // 继续爬父链
            }
        }
        throw new NoSuchMethodException(name + " on " + c.getName());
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
    public static void invokeSetPosRot(Object target, double x, double y, double z,
                                        float yaw, float pitch) throws Exception {
        if (setPosRot == null) {
            // [批4b 机制门] Band A（1459/1231）setPosRotM 未钉=直写字段后无通知腿
            // （tick 自愈 bbox，活体窗判决点）；已钉代零行为变化。
            return;
        }
        if (setPosRot.getParameterTypes()[0] == Float.TYPE) {
            // [Indev 批1] 0223 (FFFFF)V：invoke 装箱按形参类型，Double 进 float 参=IAE。
            setPosRot.invoke(target, Float.valueOf((float) x), Float.valueOf((float) y),
                    Float.valueOf((float) z), Float.valueOf(yaw), Float.valueOf(pitch));
        } else if (setPosRot.getParameterTypes().length == 5) {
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

    public static long getLongV(Field f, Object o) throws Exception {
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

    public static int getIntV(Field f, Object o) throws Exception {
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
    public static double getDoubleV(Field f, Object o) throws Exception {
        Class<?> t = f.getType();
        if (t == Float.TYPE) {
            return f.getFloat(o);
        }
        return f.getDouble(o);
    }

    /** [Indev 批1] double 自适应写（本机实证 2026-12-09：Field.setDouble 对 float
     *  字段必抛 IAE，getDouble 对 float 兼容）——0223 pos/mot 全 float，
     *  tp/setmotion/import 回灌写点统一走本腿；其余代 double=原路零行为变化。 */
    public static void setDoubleV(Field f, Object o, double v) throws Exception {
        if (f.getType() == Float.TYPE) {
            f.setFloat(o, (float) v);
            return;
        }
        f.setDouble(o, v);
    }

    /** 世界信息快照（op=getinfo，只读）：tick 边界执行=一致读。
     *  [getinfo 种子源批] era 六件（noiseSeedLeg 闸）：WorldInfo.RandomSeed 结构性缺位
     *  （randSeedF 未钉，§52 SAVE 腿判决"游戏内 rand 无 seed 字段不可逆读"）——
     *  真种子源=Perlin 噪声构造流（NoiseSeed 腿），旧码在此 NPE。0327+ 字段面即真源，
     *  行为零变化（补 require 响亮）。未来扩 Classic~Indev=逐件加 noiseSeedLeg 键。
     *  difficultyF era 六件已钉（§53 树+字节码双实锤：GS.difficulty(client.p.u)
     *  每帧→World.difficultySetting，EntityMob 抹杀/EntityPlayer 和平回血消费）。 */
    public static String getInfo(Object world) throws Exception {
        // [§149 difficultyF 负腿解耦，账本 §129 余账 c 销案] 旧形制=整 op require：未钉代
        // （Band 0/1223×2/0618~0629 带）被 difficulty 负腿整拦，连带丢 seed/spawn/time 段
        // （活窗 getinfo 负腿正身）。解耦=time/difficulty 逐槽可选拼装（能力面逐槽判定，
        // 戒律 2.2-9），seed/spawn 段照常返回；randSeedF 支 require 保留（无种子源代=响亮）。
        Object wi = timeHolder(world);
        int sx = getIntV(spawnX, wi);
        int sy = getIntV(spawnY, wi);
        int sz = getIntV(spawnZ, wi);
        String head = (F_WORLD_TIME == null ? "" : "time=" + getLongV(worldTime, wi) + " ")
                + "spawnX=" + sx + " spawnY=" + sy + " spawnZ=" + sz;
        String diffSeg = F_DIFFICULTY == null ? "" : " difficulty=" + difficulty.getInt(world);
        if (T.levelGenRandF != null) {
            // [Indev 批1，账本 §108] 0223 World 本体无 randSeed 字段（h=createTime 非种子）——
            // 真源=GEN_SEED 钩捕获 (seed,world) 对；盘载世界无对=unknown
            // （§10.4 判决禁陈旧缓存冒充）。分支序=本腿先于 noiseSeedLeg 旧路。
            // [种子持久化批 §128] 盘载回读：createdOnF 钉件查 mca-seeds.json 命中=
            // (indexed) 注记；缺记录=unknown(no-record) 响亮。
            Long s = MCAHooks.seedFor(world);
            if (s != null) {
                return head + " seed=" + s + diffSeg;
            }
            Long ix = MCAHooks.indexedSeedFor(world);
            return head + " seed=" + (ix == null
                    ? (T.createdOnF == null ? "unknown(not-generated)" : "unknown(no-record)")
                    : ix + "(indexed)") + diffSeg;
        }
        if (Boolean.TRUE.equals(T.noiseSeedLeg)) {
            return head + " seed=" + noiseSeedInfo(world) + diffSeg;
        }
        require("randSeedF", F_RAND_SEED);
        long seed = getLongV(randSeed, wi);
        return head + " seed=" + seed + diffSeg;
    }

    /** [getinfo 种子源批 / L-64b 双路修正，账本 §64 追加] 统一种子真源快照（getinfo+HUD 共用，
     *  仅游戏线程）：noiseSeedLeg 代（era 六件，未来扩 Classic~Indev 逐件加键）=Perlin 构造流；
     *  其余代=new Random(userSeed) 世代即原生 randSeed 字段（0327+ 真源，非"记账回显"——
     *  用户判决：定位不限噪声腿，只是真源换了字段面）。
     *  [L-64b] 0330 活测翻案：resolve 只在首命令跑（CommandChannel），进界首 tick 时
     *  randSeed Field 缓存=空壳 → getLongV 直接 NPE 且 HUD 永久缓存失败串。修正=双路线：
     *  已 resolve 走缓存；未 resolve（存档未落地）按表字母 declaredField 直抓，不借 resolve 腿。
     *  返回纯数值串（HUD "seed " 前缀自加，"field " 标签废除——用户判决：seed 种子不是
     *  seed field 种子）。只读观测面不炸账：拿不到=null → HUD 渲染 "seed Fetching..."
     *  占位并逐 tick 重试（失败串永久缓存废除）。 */
    public static String seedInfo(Object world) {
        if (T.levelGenRandF != null) {
            // [Indev 批1] 0223 GEN_SEED 捕获对腿（getInfo 同序先于噪声腿）；
            // 未捕获=盘载 → [种子持久化批 §128] CreatedOn 索引回读；
            // 双缺=null → HUD "seed Fetching..." 占位重试语义沿用
            // （indexedSeedFor 每实例只查表一次，重试不重读盘；缺记录=永久响亮 unknown）。
            Long s = MCAHooks.seedFor(world);
            if (s == null) {
                s = MCAHooks.indexedSeedFor(world);
            }
            return s == null ? null : Long.toString(s.longValue());
        }
        if (Boolean.TRUE.equals(T.noiseSeedLeg)) {
            String n = noiseSeedInfo(world);
            return n != null && !n.startsWith("unavailable(") ? n : null;
        }
        try {
            require("randSeedF", F_RAND_SEED);
            Field f = randSeed;
            if (f == null) {
                f = declaredField(world.getClass(), F_RAND_SEED);
            }
            return Long.toString(getLongV(f, timeHolder(world)));
        } catch (Throwable t) {
            return null;
        }
    }

    /** [getinfo 种子源批] 噪声种子腿快照（仅游戏线程）：provider（Proxy 解回
     *  delegate）→ NoiseSeed.capture。**显示只取主 48bit LCG 种子**（seeds[0]=
     *  名序首根头部流的构造期等价种子=世界指纹；era 拓扑=7 独立 new Random() 根
     *  非单根派生，账本 §70 定谳；用户判决不列表；streams 全量账恒在 saveexport
     *  腿，两账分离）。形状/枚举失败=
     *  "unavailable(...)" 注记（0227 mapMode 噪声腿未取证=本串即取证）。 */
    public static String noiseSeedInfo(Object world) {
        if (T.providerF == null) {
            return "unavailable(no providerF)";
        }
        try {
            Object prov = ReimplSave.providerFor(world);
            NoiseSeed.Captured ns = NoiseSeed.capture(prov);
            if (ns.seeds.length == 0) {
                return "unavailable(no streams)";
            }
            return Long.toUnsignedString(ns.seeds[0] & NoiseSeed.MASK48);
        } catch (Throwable t) {
            return "unavailable(" + t.getClass().getSimpleName() + ": " + t.getMessage() + ")";
        }
    }

    /** [§86 案一] era 行面（仅游戏线程，MCAHooks onTick 每 capturedWorld 实例一次）：
     *  NoiseSeed.capture → 裸数值行数组（噪声根逐枚；头行/行距由渲染腿定）。
     *  未取证（0227 mapMode/形状不符/providerF 未钉）=null → HUD 优雅回退旧单行
     *  Fetching... 形制（seedCacheText 腿），不炸渲染。CPG.rand 行随案二翻案撤腿
     *  出局（用户判决 2026-12-06：实 jar 证伪「常驻连续流根」前提——0313/0316 单
     *  Random 字段=基岩/顶板逐区块坐标 setSeed（imul→i2l 实锤），写回零效；
     *  0320+ 双 Random 字段单数走链歧义）。 */
    public static String[] seedRows(Object world) {
        if (T.providerF == null) {
            return null;
        }
        try {
            Object prov = ReimplSave.providerFor(world);
            NoiseSeed.Captured ns = NoiseSeed.capture(prov);
            return formatSeedRows(ns.roots); // [§86 案一] 只列噪声构造器根（6/7 枚），非 streams 全量
        } catch (Throwable t) {
            return null;
        }
    }

    /** [§86 案一] 行面格式化纯函数（台架面）：seeds[] → 裸数值行数组（无符号 48bit，
     *  用户定稿 2026-12-06：`seed` 头行+次行起裸数据，零标签——CJK/GL 字体议题就此消解）；
     *  空/零长=null（回退信号，与 seedRows 同纪律）。 */
    public static String[] formatSeedRows(long[] seeds) {
        if (seeds == null || seeds.length == 0) {
            return null;
        }
        String[] rows = new String[seeds.length];
        for (int i = 0; i < rows.length; i++) {
            rows[i] = Long.toUnsignedString(seeds[i] & NoiseSeed.MASK48);
        }
        return rows;
    }

    /** 设置 worldTime（op=settime）。渲染每帧经 b(F) 实时读，无通知面；返回旧值供回滚。 */
    public static long setTime(Object world, long time) throws Exception {
        require("worldTimeF", worldTime); // [批4b 机制门] 0.31 期无时间面=响亮 UNSUPPORTED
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
        double ox = getDoubleV(ePosX, p);
        double oy = getDoubleV(ePosY, p);
        double oz = getDoubleV(ePosZ, p);
        // [批4b 机制门] yaw/pitch 槽未钉代（0104/0110 pitchF）=0 占位透传
        float yaw = eYaw == null ? 0f : eYaw.getFloat(p);
        float pitch = ePitch == null ? 0f : ePitch.getFloat(p);
        double nx = x + 0.5;
        double ny = y;
        double nz = z + 0.5;
        setDoubleV(ePosX, p, nx);
        setDoubleV(ePosY, p, ny);
        setDoubleV(ePosZ, p, nz);
        setDoubleV(eMotX, p, 0.0);
        setDoubleV(eMotY, p, 0.0);
        setDoubleV(eMotZ, p, 0.0);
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
                + " yaw=" + eYaw.getFloat(p)
                // [§151 活窗判] Band 0 pitchF 不钉（§144 r1 无俯仰语义）=ePitch null——
                // 旧直取 getFloat NPE 连坐 getplayer 全 op；缺位回显 n/a。
                + " pitch=" + (ePitch == null ? "n/a" : Float.valueOf(ePitch.getFloat(p)))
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
        // [批4b 机制门] 0104/0110 pitchF 未钉（无俯仰语义）=只写 yaw 响亮注记；
        // 双槽全未钉=UNSUPPORTED（旧码 getField(null) NPE 报 ERROR）。
        if (eYaw == null && ePitch == null) {
            throw new UnsupportedOp("yawF/pitchF not pinned for " + T.versionId);
        }
        float oy = eYaw == null ? 0f : eYaw.getFloat(p);
        float op = ePitch == null ? 0f : ePitch.getFloat(p);
        if (eYaw != null) {
            eYaw.setFloat(p, (float) yawDeg);
        }
        if (ePitch != null) {
            ePitch.setFloat(p, (float) pitchDeg);
        }
        return "look yaw " + oy + " -> " + yawDeg + " pitch " + op + " -> " + pitchDeg
                + (ePitch == null ? " (pitch skipped: slot not pinned)" : "");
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
        setDoubleV(eMotX, p, vx1000 / 1000.0);
        setDoubleV(eMotY, p, vy1000 / 1000.0);
        setDoubleV(eMotZ, p, vz1000 / 1000.0);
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
     *  b1.9-pre2 断代（锚库 b1.9-pre2.json provenance）：xx.a=health **private**（javap dump L11444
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
    public static Field healthField(Object world, Object p) throws UnsupportedOp {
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
    public static Class<?> livingClass(Object world) {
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
        // [批4b 机制门] 1459 物品面整体不钉（InventoryPlayer=int[]×3 前形态）——
        // 旧码 getField(null) NPE 报 ERROR，改逐槽 require 响亮 UNSUPPORTED。
        require("invF", F_INV);
        require("invMainF", INV_MAIN);
        require("invCurF", INV_CUR);
        require("isIdF", IS_ID);
        require("isCountF", IS_COUNT);
        try {
            Field inv = p.getClass().getField(F_INV);
            Class<?> invType = inv.getType();
            Field main = invType.getField(INV_MAIN);
            Class<?> stackType = main.getType().getComponentType();
            if (stackType == null) {
                throw new UnsupportedOp("inventory main not an array: " + main);
            }
            // [Indev 批3活窗轮1，账本 §111] Band I/II（2103/2034/0213）InventoryPlayer
            // 无独立盔甲数组（invArmorF 不钉=表形制非漏钉，§110 判决：盔甲=主数组尾槽
            // 36..39 存盘腿）——getField(null) 即 NPE（d01-03 ERROR 实锤）。
            // ReimplSave.invArmorF==null 同配方容忍。
            Field armor = INV_ARMOR == null ? null : invType.getField(INV_ARMOR);
            Field cur = invType.getField(INV_CUR);
            Field cnt = stackType.getField(IS_COUNT);
            Field id = stackType.getField(IS_ID);
            // [批4b 机制门] IS_DMG 未钉（0104~0130 ItemStack 无 Damage 面）=null 容忍，
            // describeStack 回退 0；已钉代零行为变化。
            Field dmg = null;
            if (IS_DMG != null) {
                try {
                    dmg = stackType.getField(IS_DMG);
                } catch (NoSuchFieldException e1) {
                    // b1.2_02 断代（详表 §5）：ItemStack(gm).itemDamage=d 为 **private**——
                    // getDeclaredField+setAccessible（teBurnF private 先例同配方）；
                    // isDmg 读写（inv 快照/drop 对账）全经此 Field 对象。
                    dmg = stackType.getDeclaredField(IS_DMG);
                    dmg.setAccessible(true);
                }
            }
            Constructor<?> c2;
            try {
                c2 = stackType.getConstructor(int.class, int.class);
            } catch (NoSuchMethodException e2) {
                // b1.2_02 断代（详表 §5）：gm 无 (II)V 构造——容忍 null，
                // 构造走 newStack 配方（(III)V dmg=0 等价，字节码实钉）。
                c2 = null;
            }
            // [批4b 机制门] 同 resolveTe：0124~0130 无 (III)V=容忍 null
            Constructor<?> c3;
            try {
                c3 = stackType.getConstructor(int.class, int.class, int.class);
            } catch (NoSuchMethodException e3) {
                c3 = null;
            }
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
        // [批4b 机制门] c3 未解析（0124~0130 无 (III)V）且需要三参=响亮 UNSUPPORTED
        if (isCtor3 == null) {
            throw new UnsupportedOp("ItemStack (III)V absent for " + T.versionId
                    + (damage > 0 ? " (damage face)" : ""));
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
        Object[] armor = invArmor == null ? null : (Object[]) invArmor.get(inv);
        StringBuilder b = new StringBuilder();
        for (int i = 0; i < main.length; i++) {
            if (main[i] != null) {
                if (b.length() > 0) {
                    b.append(' ');
                }
                b.append(i).append('=').append(describeStack(main[i]));
            }
        }
        if (armor != null) {
            for (int i = 0; i < armor.length; i++) {
                if (armor[i] != null) {
                    if (b.length() > 0) {
                        b.append(' ');
                    }
                    b.append('A').append(i).append('=').append(describeStack(armor[i]));
                }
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
        int dmg = isDmg == null ? 0 : isDmg.getInt(s); // [批4b] isDmgF 未钉代=恒 0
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
            // [批2 活体窗1 判决] 0223 playerF=y 声明型=EntityLiving 而 explode/spawnEntity
            // 形参声明在 Entity 基类（a.c.b）——getMethod 精确匹配必 miss。候选=声明类爬
            // 父链（首候选命中=既有代零行为变化）。
            java.util.List<Class<?>> cands = new java.util.ArrayList<Class<?>>();
            for (Class<?> k = ec; k != null && k != Object.class; k = k.getSuperclass()) {
                cands.add(k);
            }
            if (needExplode) {
                NoSuchMethodException last = null;
                boolean done = false;
                for (int ci = 0; ci < cands.size() && !done; ci++) {
                    Class<?> p = cands.get(ci);
                    try {
                        explode = wc.getMethod(M_EXPLODE, p,
                                double.class, double.class, double.class, float.class);
                        explodeIsFloat = false;
                        done = true;
                    } catch (NoSuchMethodException e) {
                        last = e;
                    }
                    try {
                        // [Indev 批1] 0223 createExplosion(Entity,FFFF)V 全 float 坐标档
                        explode = wc.getMethod(M_EXPLODE, p,
                                float.class, float.class, float.class, float.class);
                        explodeIsFloat = true;
                        done = true;
                    } catch (NoSuchMethodException e) {
                        last = e;
                    }
                }
                if (!done) {
                    throw last;
                }
            }
            if (needSpawn) {
                NoSuchMethodException last = null;
                boolean done = false;
                for (int ci = 0; ci < cands.size() && !done; ci++) {
                    try {
                        spawnEntity = wc.getMethod(M_SPAWN_ENTITY, cands.get(ci));
                        done = true;
                    } catch (NoSuchMethodException e) {
                        last = e;
                    }
                }
                if (!done) {
                    throw last;
                }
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
        if (explodeIsFloat) {
            explode.invoke(world, null, Float.valueOf((float) x), Float.valueOf((float) y),
                    Float.valueOf((float) z), Float.valueOf(size));
        } else {
            explode.invoke(world, null,
                    Double.valueOf(x), Double.valueOf(y), Double.valueOf(z), Float.valueOf(size));
        }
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
        attachAI(ent, tnt); // [§141] Indev AI 挂接腿（见注）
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

    // [§141] Indev spawn AI 挂接腿（账本 §141/gap318）：0122~0202 带 mob 物理全在
    // AILiving.onLivingUpdate（EntityLiving.onLivingUpdate 仅 entityAI!=null 委托），
    // 原版 MobSpawner 配方=new AILiving()→setAI→spawnEntityInWorld（0125 树 L66-72/
    // 0202 树 L98-104），叶构造器零自挂=无覆写风险——本腿同位复刻。门控=双槽已钉
    // （0205+ 三件重力自持未钉=零变化；tnt 非 EntityLiving 不走）。静默 best-effort
    // （同 applyResurrectedCtorState 纪律，不炸 spawn 主腿）。字母 'a' 系重载高发名，
    // 判别=名对榫+单参+void 返回+形参 isInstance(AILiving) 四条件（AI 与 Entity 无
    // 继承关系，Entity/World 形参重载不误中）。
    // [§144 批③] McLevelCodec mob 回灌腿复用本法=包内可见（r1 判决：复刻判别腿 vs
    // 改可见性二选一取最小改动）。
    static void attachAI(Object ent, boolean tnt) {
        if (tnt || T.setAIM == null || T.aiLivingClassG == null) {
            return;
        }
        try {
            Object ai = Class.forName(T.aiLivingClassG, false,
                    ent.getClass().getClassLoader()).getConstructor().newInstance();
            for (Method m : ent.getClass().getMethods()) {
                Class<?>[] pt = m.getParameterTypes();
                if (pt.length == 1 && m.getReturnType() == void.class
                        && m.getName().equals(T.setAIM) && pt[0].isInstance(ai)) {
                    m.invoke(ent, ai);
                    return;
                }
            }
        } catch (Exception ignore) {
            // AI 面不可达=保持悬停（宁缺勿错挂，不炸主腿）
        }
    }

    /**
     * [E2] era 读回腿（账本 §52）：chunk dat Entities（0415 键形）→id 反查 kind→
     * 复活构造（同 spawn 配方）→Pos/Motion/Rotation/Health 回填→入双轨。
     * 未知 id/形制不符件=跳过计数（调用方回显账）。仅游戏线程。
     */
    public static int eraReadbackEntities(Object world, java.util.List<?> ents) {
        int n = 0;
        for (Object o : ents) {
            if (!(o instanceof Map)) {
                continue;
            }
            Map<?, ?> c = (Map<?, ?>) o;
            Object id = c.get("id");
            String kind = id instanceof String ? ID_TO_KIND.get((String) id) : null;
            // [L-62 掉落物回灌腿]（账本 §62）：id=Item 件不在 mob 反查表=旧腿永跳
            // （活体"掉落物未存"读侧）。构造配方同 drop 腿（ItemStack (II)/(III)V+
            // EntityItem (World,DDD,ItemStack)），era 双轨 register/原生 spawnEntity。
            boolean itemEnt = kind == null && "Item".equals(id);
            if (kind == null && !itemEnt) {
                continue;
            }
            double[] pos = numTriple(c.get("Pos"));
            if (pos == null) {
                continue;
            }
            if (itemEnt) {
                if (spawnReadbackItem(world, c, pos)) {
                    n++;
                }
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
                    setDoubleV(ec.getField(E_MOT_X), ent, mot[0]);
                    setDoubleV(ec.getField(E_MOT_Y), ent, mot[1]);
                    setDoubleV(ec.getField(E_MOT_Z), ent, mot[2]);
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

    /** [L-62] 掉落物回灌构造腿（eraReadbackEntities Item 分支）：0415 Item 件
     *  {id:Short,Count:Byte,Damage:Short}→ItemStack（public (II)V；dmg≠0 走 private
     *  (III)V getDeclaredConstructor+setAccessible——0313 javap 实锤 private）→
     *  EntityItem(World,DDD,ItemStack)→Motion 回填→era 双轨 register/原生世代
     *  spawnEntityInWorld。delay 保持构造默认（=新 drop 语义）。形制/反射失败=false。 */
    private static boolean spawnReadbackItem(Object world, Map<?, ?> c, double[] pos) {
        try {
            Object item = c.get("Item");
            if (!(item instanceof Map)) {
                return false;
            }
            Map<?, ?> im = (Map<?, ?>) item;
            Object iid = im.get("id");
            Object icnt = im.get("Count");
            if (!(iid instanceof Number) || !(icnt instanceof Number)) {
                return false;
            }
            Object idmg = im.get("Damage");
            int dmg = idmg instanceof Number ? ((Number) idmg).intValue() : 0;
            ClassLoader cl = world.getClass().getClassLoader();
            Class<?> isC = Class.forName(T.itemStackClassG, false, cl);
            Object stack;
            if (dmg == 0) {
                stack = isC.getConstructor(int.class, int.class).newInstance(
                        Integer.valueOf(((Number) iid).intValue()),
                        Integer.valueOf(((Number) icnt).intValue()));
            } else {
                Constructor<?> c3 = isC.getDeclaredConstructor(
                        int.class, int.class, int.class);
                c3.setAccessible(true);
                stack = c3.newInstance(Integer.valueOf(((Number) iid).intValue()),
                        Integer.valueOf(((Number) icnt).intValue()), Integer.valueOf(dmg));
            }
            Constructor<?> ctor = itemCtor;
            if (ctor == null) {
                Class<?> ic = Class.forName(T.itemEntityG, false, cl);
                try {
                    ctor = ic.getConstructor(world.getClass(), double.class,
                            double.class, double.class, isC);
                    itemCtorIsFloat = false;
                } catch (NoSuchMethodException e) {
                    // [Indev 批1] 0223 (World,FFF,ItemStack)V float 档
                    ctor = ic.getConstructor(world.getClass(), float.class,
                            float.class, float.class, isC);
                    itemCtorIsFloat = true;
                }
                itemCtor = ctor;
            }
            Object ent = itemCtorIsFloat
                    ? ctor.newInstance(world, Float.valueOf((float) pos[0]),
                            Float.valueOf((float) pos[1]), Float.valueOf((float) pos[2]), stack)
                    : ctor.newInstance(world, Double.valueOf(pos[0]),
                            Double.valueOf(pos[1]), Double.valueOf(pos[2]), stack);
            double[] mot = numTriple(c.get("Motion"));
            if (mot != null) {
                Class<?> ec = ent.getClass();
                setDoubleV(ec.getField(E_MOT_X), ent, mot[0]);
                setDoubleV(ec.getField(E_MOT_Y), ent, mot[1]);
                setDoubleV(ec.getField(E_MOT_Z), ent, mot[2]);
            }
            if (ReimplCore.active()) {
                ReimplCore.register(world, ent); // 双轨世代（0227/0313）
            } else if (spawnEntity != null) {
                spawnEntity.invoke(world, ent);  // 原生世代 loadedEntityList
            } else {
                return false;
            }
            return true;
        } catch (Exception ignore) {
            return false;
        }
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
                try {
                    itemCtor = ic.getConstructor(wc, double.class, double.class, double.class,
                            stack.getClass());
                    itemCtorIsFloat = false;
                } catch (NoSuchMethodException e) {
                    // [Indev 批1] 0223 EntityItem(World,FFF,ItemStack)V（本件 javap 实锤非历代 DDD）
                    itemCtor = ic.getConstructor(wc, float.class, float.class, float.class,
                            stack.getClass());
                    itemCtorIsFloat = true;
                }
            } catch (ClassNotFoundException e) {
                throw new UnsupportedOp("item entity class: " + e);
            } catch (NoSuchMethodException e) {
                throw new UnsupportedOp("item entity ctor: " + e);
            }
        }
        Object ent = itemCtorIsFloat
                ? itemCtor.newInstance(world, Float.valueOf((float) (x + 0.5)),
                        Float.valueOf((float) y), Float.valueOf((float) (z + 0.5)), stack)
                : itemCtor.newInstance(world,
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
        require("teGetM", M_TE_GET); // [批4b 机制门] Band A/B 无 TE 面=响亮 UNSUPPORTED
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
            // [Indev 批3活窗 b3-0219 f07 实锤，账本 §111] 0219=TE 断代首形：map miss 重建路径
            // 对非容器方块无检直转 BlockContainer（a.a.b.o→q CCE）——语义同 NPE 先例=TE 不在，
            // 同配方映射（0223+ 无此雷，仅首形件踩）。
            if (ite.getCause() instanceof ClassCastException) {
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
                // [批4b 机制门] IS_DMG 未钉（0124~0130）=null 容忍（resolveInvFace 同配方）
                Field fDmg = IS_DMG == null ? null : stackType.getDeclaredField(IS_DMG);
                Constructor<?> c2;
                try {
                    c2 = stackType.getConstructor(int.class, int.class);
                } catch (NoSuchMethodException e2) {
                    c2 = null;
                }
                // [批4b 机制门] 0124~0130 ItemStack 无 (III)V（Damage 面 0131 起，
                // indev-031-batch-a §1）——c3 同 c2 配方容忍 null，newStack 响亮守卫。
                Constructor<?> c3;
                try {
                    c3 = stackType.getConstructor(int.class, int.class, int.class);
                } catch (NoSuchMethodException e3) {
                    c3 = null;
                }
                fCnt.setAccessible(true);
                fId.setAccessible(true);
                if (fDmg != null) {
                    fDmg.setAccessible(true);
                }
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
        // [Indev 批1，账本 §108] 0223 通道：本件 javap 全核实锤 World 无 ()List 实体列表面
        // →EntityMap.entities 平表直读（r→e）。判决：不钉 entityMapClassG/emGridF
        // （era 双轨门=ReimplCore.active()，钉了误触发），本分支置 era 之前早断；
        // kind=resolveKind(lookup=null,…) 纯 entityTypeM 链（G_ENTITY_LIST_CLASS 缺席，
        // 本件 a()String 全叶覆写+findDeclaredMethod setAccessible 可达）。
        if (M_ENTITY_LIST == null && T.entityMapEntitiesF != null) {
            Object em = declaredField(world.getClass(), T.worldEntityMapF).get(world);
            List<?> ems = em == null ? null
                    : (List<?>) declaredField(em.getClass(), T.entityMapEntitiesF).get(em);
            if (ems == null || ems.isEmpty()) {
                return "none";
            }
            StringBuilder b = new StringBuilder();
            for (Object e : ems) {
                Class<?> ec = e.getClass();
                if (b.length() > 0) {
                    b.append(' ');
                }
                b.append(resolveKind(null, ec, e)).append('@')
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
            return "N=" + ems.size() + "=" + b;
        }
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

    public static double[] numTriple(Object o) {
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

    public static float[] numPair(Object o) {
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
            boolean isFloat = false;
            try {
                m = world.getClass().getMethod(M_PLAY_SOUND,
                        double.class, double.class, double.class,
                        String.class, float.class, float.class);
            } catch (NoSuchMethodException e) {
                try {
                    // [Indev 批1] 0223 playSound(FFF,String,FF)V 全 float 坐标档
                    m = world.getClass().getMethod(M_PLAY_SOUND,
                            float.class, float.class, float.class,
                            String.class, float.class, float.class);
                    isFloat = true;
                } catch (NoSuchMethodException e2) {
                    throw new UnsupportedOp("playSoundEffect: " + e2);
                }
            }
            playSoundM = m;
            playSoundIsFloat = isFloat;
        }
        if (playSoundIsFloat) {
            m.invoke(world, Float.valueOf((float) x), Float.valueOf((float) y),
                    Float.valueOf((float) z), name,
                    Float.valueOf(vol / 10f), Float.valueOf(pitch / 10f));
        } else {
            m.invoke(world, Double.valueOf(x), Double.valueOf(y), Double.valueOf(z), name,
                    Float.valueOf(vol / 10f), Float.valueOf(pitch / 10f));
        }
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
        Object invObj = invField.get(p);
        if (invArmor != null) {
            ((Object[]) invArmor.get(invObj))[slot] = stack;
        } else {
            // Band I/II 形制（§110/§111）：无独立数组，盔甲位=主数组尾槽 36..39。
            ((Object[]) invMain.get(invObj))[36 + slot] = stack;
        }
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
        int armorN = 0;
        if (invArmor != null) {
            Object[] armor = (Object[]) invArmor.get(inv);
            for (int i = 0; i < armor.length; i++) {
                armor[i] = null;
            }
            armorN = armor.length;
        }
        return "cleared " + main.length + (armorN == 0 ? "" : "+" + armorN);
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
        int old = ((Number) getMeta.invoke(world, Integer.valueOf(x), Integer.valueOf(y),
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
     * 游戏模式写（op=setgamemode，双门：§159 Indev 换实例门 capPcSwap 优先，
     * D13 b1.8+ 旗标门 capGamemode 次之）。
     * b1.8+ 腿=写 WorldInfo.gameType（经 timeHolder 取 WorldInfo 实例，
     * getDeclaredField+setAccessible 写 private p——rl.p NBT "GameType" L26/L104 实锤）。
     * mode∈[0,1]（survival=0/creative=1；adventure=2 系 b1.9-pre 后，越界 Rejected）。
     * ⚠️ 语义标清：b1.8+ 腿=level.dat 持久层（重进世界生效），会话内即时飞行/破坏联动需
     * 玩家能力面（b1.8 无独立 capabilities 对象）=到场包活体判决，与 setdifficulty 同纪律；
     * Indev 腿=运行期即时生效（见 swapPlayerController 注）。
     */
    public static String setGameMode(Object world, int mode) throws Exception {
        if (Boolean.TRUE.equals(CAP_PC_SWAP)) {
            return swapPlayerController(world, mode);
        }
        if (!Boolean.TRUE.equals(CAP_GAMEMODE)) {
            throw new UnsupportedOp("setgamemode: version-gated b1.8+/Indev-0223 (capGamemode"
                    + "/capPcSwap unset for " + T.versionId + ")");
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
     * §159 Indev 带 setgamemode=运行期换 playerController 实例（门=capPcSwap，试点 0223）。
     * 线程=游戏线程 tick 边界 drain（CommandChannel 既有纪律）——行为闸双轨全动态随取
     * （旗标读点 isInTestMode + instanceof 读点：HUD/左键冷却/渲染，§157⑤ 零启动期缓存）
     * =换引用当次生效，无需重启（§157 补记二：对 GameModeSwitch 启动前注入面的时机扩展）。
     * 配方三段：a) Unsafe.allocateInstance 绕构造器（NMS 剥 ctor 类存活，mod 元件直采）；
     * b) 基类手填 a=mc（protected final，setAccessible 可写）+ b=isInTestMode（1=true/0=零态 false）；
     * c) 虚调 onWorldChange(theWorld)=原生状态重建——0223 树+字节码双证：SP 覆写=super+
     * mobSpawner=new MobSpawner(world)（putfield j 实锤）、Creative 覆写=super+
     * world.survivalWorld=false+mobSpawner 填（putfield c 实锤）；两覆写 onUpdate 均裸调
     * mobSpawner.performSpawning()（§159 更正：0223 代 Creative 亦裸调——§158④「Creative 腿
     * 不受影响」仅 0110~0128 代成立），故 onWorldChange 虚调一并覆盖 mobSpawner+免伤门，
     * 优于裸字段填（§158④  burst 弃案前提=旧代 onWorldChange 带爆发刷怪腿，0223 无此腿）。
     * SP 腿额外恢复 survivalWorld=true（原生无运行期回切先例；对称语义判决=账本 §159）。
     * 宅面零处理（§158⑦⑨：切换与造房解耦且无害，宅随各代原生语义走）；供给语义
     * （创造给料）=CreativeRedo 侧维持 §118④ 分工，本 op=纯切换入口。
     */
    private static String swapPlayerController(Object world, int mode) throws Exception {
        require("pcFieldF", F_PC_FIELD);
        require("pcBaseG", G_PC_BASE);
        require("pcCreativeG", G_PC_CREATIVE);
        require("pcSPG", G_PC_SP);
        require("pcTestModeF", F_PC_TESTMODE);
        require("pcMcRefF", F_PC_MCREf);
        require("pcOnWorldChangeM", M_PC_ONWC);
        require("pcOnWorldChangeDesc", D_PC_ONWC);
        require("survivalWorldF", F_SURVIVAL_WORLD);
        if (mode < 0 || mode > 1) {
            throw new Rejected("gamemode-out-of-range [0,1] (survival/creative): " + mode);
        }
        Object mc = MCAHooks.capturedMinecraft;
        if (mc == null) {
            throw new Rejected("no-minecraft-capture");
        }
        ClassLoader cl = world.getClass().getClassLoader();
        Class<?> baseC = Class.forName(G_PC_BASE, false, cl);
        Class<?> creativeC = Class.forName(G_PC_CREATIVE, false, cl);
        Class<?> target = Class.forName(mode == 1 ? G_PC_CREATIVE : G_PC_SP, false, cl);
        if (!baseC.isAssignableFrom(target) || target == baseC) {
            throw new UnsupportedOp("pc target " + target.getName() + " not proper subtype of "
                    + G_PC_BASE);
        }
        if (pcSwapField == null) {
            Field f = mc.getClass().getDeclaredField(F_PC_FIELD);
            f.setAccessible(true);
            if (!baseC.isAssignableFrom(f.getType())) {
                throw new UnsupportedOp("pc field " + F_PC_FIELD + " type " + f.getType().getName()
                        + " not assignable from pcBaseG " + G_PC_BASE);
            }
            pcSwapField = f;
        }
        Object cur = pcSwapField.get(mc);
        int old = creativeC.isInstance(cur) ? 1 : 0;
        if (cur != null && cur.getClass() == target) {
            return "gamemode " + mode + " unchanged (playerController="
                    + cur.getClass().getName() + ")";
        }
        Object inst = allocateInstance(target);
        Field mcRef = declaredField(baseC, F_PC_MCREf);
        mcRef.setAccessible(true);
        mcRef.set(inst, mc);
        Field tm = declaredField(baseC, F_PC_TESTMODE);
        tm.setAccessible(true);
        tm.setBoolean(inst, mode == 1);
        // 原生状态重建：基类声明名+World 精确参型解析，虚调派到目标类覆写
        Method owc = baseC.getDeclaredMethod(M_PC_ONWC, world.getClass());
        owc.setAccessible(true);
        if (!D_PC_ONWC.equals(descOf(owc))) {
            throw new UnsupportedOp("onWorldChange desc drift: pinned=" + D_PC_ONWC + " actual="
                    + descOf(owc));
        }
        owc.invoke(inst, world);
        if (mode == 0) {
            Field sw = world.getClass().getDeclaredField(F_SURVIVAL_WORLD);
            sw.setAccessible(true);
            sw.setBoolean(world, true);
        }
        pcSwapField.set(mc, inst);
        return "gamemode " + old + " -> " + mode + " (playerController="
                + inst.getClass().getName() + ", testMode=" + (mode == 1)
                + ", onWorldChange replayed"
                + (mode == 0 ? "; survivalWorld restored true" : "; survivalWorld=false (Creative leg)")
                + "; house/supply faces=§158⑨/§118④)";
    }

    /** sun.misc.Unsafe.allocateInstance（反射取件，零编译期依赖；NMS 剥构造器对策）。 */
    private static Object allocateInstance(Class<?> c) throws Exception {
        if (pcUnsafe == null) {
            Class<?> uc = Class.forName("sun.misc.Unsafe");
            Field uf = uc.getDeclaredField("theUnsafe");
            uf.setAccessible(true);
            pcUnsafe = uf.get(null);
        }
        Method alloc = pcUnsafe.getClass().getMethod("allocateInstance", Class.class);
        return alloc.invoke(pcUnsafe, c);
    }

    /** 方法描述符自算（校验钉表 desc 槽对榫，与 javap -s 同形）。 */
    private static String descOf(Method m) {
        StringBuilder sb = new StringBuilder("(");
        for (Class<?> p : m.getParameterTypes()) {
            sb.append(typeDesc(p));
        }
        return sb.append(')').append(typeDesc(m.getReturnType())).toString();
    }

    private static String typeDesc(Class<?> c) {
        if (c == void.class) {
            return "V";
        }
        if (c == int.class) {
            return "I";
        }
        if (c == boolean.class) {
            return "Z";
        }
        if (c == float.class) {
            return "F";
        }
        if (c == double.class) {
            return "D";
        }
        if (c == long.class) {
            return "J";
        }
        if (c == byte.class) {
            return "B";
        }
        if (c == char.class) {
            return "C";
        }
        if (c == short.class) {
            return "S";
        }
        if (c.isArray()) {
            return "[" + typeDesc(c.getComponentType());
        }
        return "L" + c.getName().replace('.', '/') + ";";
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
        return ((Number) getMeta.invoke(world, x, y, z)).intValue();
    }

    /**
     * 方块元数据写（op=setmeta）。b(IIII)V 静默写（取证：游戏 sapling 同面）+ 手动复刻
     * c(IIII)Z 通知段——同 id 走 c() 被 Chunk 短路不通知，必须观察者 a(III)V + e(IIII)V 光照 6 邻。
     */
    public static String setMeta(Object world, int x, int y, int z, int meta) throws Exception {
        require("setMetaSilentM", M_SET_META_SILENT); // 0618 未钉→UNSUPPORTED（spec §3）
        if (T.levelGenRandF == null) {
            // [批2 活体窗1] 非 Indev 代维持观察者通知硬闸原判序（FakeOps 六代负腿不破）；
            // Indev 门（levelGenRandF 非 null=0223）本件无观察者 List=幻影槽翻案，
            // 写腿降级为 f(IIII)V+c(IIII)V（渲染器轮询方块表，活体目视回读判决）。
            require("observersF", F_OBSERVERS);
        }
        require("light6M", M_LIGHT6);
        validateCoords(x, y, z);
        if (meta < 0 || meta > 15) {
            throw new Rejected("meta-out-of-range: " + meta);
        }
        int old = ((Number) getMeta.invoke(world, x, y, z)).intValue();
        setMetaSilent.invoke(world, x, y, z, meta);
        if (observers != null) {
            notifyBlock(world, x, y, z, getBlockId(world, x, y, z));
        } else {
            // [批2 活体窗1] 0223 无观察者 List（幻影槽翻案）——渲染器轮询方块表，
            // 写腿=f(IIII)V 静默写+c(IIII)V 光照 6 邻即足（活体判决=游戏内目视回读）。
            light6.invoke(world, x, y, z, getBlockId(world, x, y, z));
        }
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
                    ReimplSave.markDirty(x, z);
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
            ReimplSave.markDirty(x, z);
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
        // [Indev 批1，账本 §108] 0223 游戏内 save 链零（World 无 saveWorld 方法）——
        // 落盘腿=LevelLoader 实例法 a(World,OutputStream)V（本件 javap 实锤 World=slot1
        // 非 this），agent 手构 PlayerLoader(mc,null) 直写 .mclevel 单文件（GZIP 内置）。
        if (T.loaderSaveM != null) {
            saveViaLoader(world, null);
            return;
        }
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

    /** [Indev 批1，账本 §108] LevelLoader.save 落盘腿（loaderSaveM 非 null 门=0223 专用）。
     *  手构 PlayerLoader(mc,null)（guiLoading 全腿 ifnull 守卫=树证 null 进度件合法，批2 活体复验）
     *  →getMethod(loaderSaveM, World, OutputStream) 实例法（World=slot1 非 this）。
     *  path null=默认 user.dir/mca-save.mclevel。返回落盘绝对路径。 */
    public static String saveViaLoader(Object world, String path) throws Exception {
        Object mc = MCAHooks.capturedMinecraft;
        if (mc == null) {
            throw new UnsupportedOp("save: Minecraft not captured for " + T.versionId);
        }
        ClassLoader cl = world.getClass().getClassLoader();
        Class<?> loaderC = Class.forName(T.playerLoaderClassG, false, cl);
        Constructor<?> ctor = pickLoaderCtor(loaderC, mc);
        ctor.setAccessible(true);
        Object loader = ctor.newInstance(mc, null);
        File f = (path == null || path.trim().isEmpty())
                ? new File(System.getProperty("user.dir"), "mca-save.mclevel")
                : new File(path.trim());
        java.io.OutputStream os = new java.io.FileOutputStream(f);
        try {
            Method saveM = loaderC.getMethod(T.loaderSaveM, world.getClass(),
                    java.io.OutputStream.class);
            saveM.invoke(loader, world, os);
        } finally {
            os.close();
        }
        return f.getAbsolutePath();
    }

    /** [Indev 批1] load op 腿（loaderLoadM 非 null 门=0223 专用）：
     *  PlayerLoader(mc,null).load(FileInputStream)→Minecraft.setLevel(world)（mcSetLevelM
     *  public final a(g)V access=17）重绑活体世界——LOAD_WORLD 钩 ENTRY（slot1=World）
     *  顺路捕获新世界（onWorldLoaded）。
     *  [§139 用户判决] Band 0 外挂 codec 回灌腿已迁出=独立 op loadmclevel
     *  （{@link #loadMcLevel}），本腿归 loader 代专用。 */
    public static String loadWorld(String path) throws Exception {
        if (path == null || path.trim().isEmpty()) {
            throw new Rejected("load needs path");
        }
        File f = new File(path.trim());
        if (!f.isFile()) {
            throw new Rejected("no-such-file: " + f.getAbsolutePath());
        }
        require("loaderLoadM", T.loaderLoadM);
        Object mc = MCAHooks.capturedMinecraft;
        if (mc == null) {
            throw new UnsupportedOp("load: Minecraft not captured for " + T.versionId);
        }
        ClassLoader cl = mc.getClass().getClassLoader();
        Class<?> loaderC = Class.forName(T.playerLoaderClassG, false, cl);
        Constructor<?> ctor = pickLoaderCtor(loaderC, mc);
        ctor.setAccessible(true);
        Object loader = ctor.newInstance(mc, null);
        java.io.InputStream is = new java.io.FileInputStream(f);
        Object newWorld;
        try {
            Method loadM = loaderC.getMethod(T.loaderLoadM, java.io.InputStream.class);
            newWorld = loadM.invoke(loader, is);
        } finally {
            is.close();
        }
        if (newWorld == null) {
            throw new Rejected("load returned null (bad level file?)");
        }
        Method setLevel = mc.getClass().getMethod(T.mcSetLevelM, newWorld.getClass());
        setLevel.invoke(mc, newWorld);
        return f.getAbsolutePath();
    }

    /** [§139 用户判决] loadmclevel op 腿（Band 0 pre-0122 专用，与 savemclevel 对称）：
     *  外挂 McLevelCodec 回灌进界（new World+钉槽→Environment 回灌→进界法，同 GUI 腿）。
     *  门=mclevel 五槽 active()；非 Band 0 件=响亮 UNSUPPORTED。 */
    public static String loadMcLevel(String path) throws Exception {
        if (path == null || path.trim().isEmpty()) {
            throw new Rejected("loadmclevel needs path");
        }
        File f = new File(path.trim());
        if (!f.isFile()) {
            throw new Rejected("no-such-file: " + f.getAbsolutePath());
        }
        if (!McLevelCodec.active()) {
            throw new UnsupportedOp("loadmclevel needs Band 0 mclevel five slots: "
                    + T.versionId);
        }
        Object mc = MCAHooks.capturedMinecraft;
        if (mc == null) {
            throw new UnsupportedOp("loadmclevel: Minecraft not captured for " + T.versionId);
        }
        Method enter = McLevelCodec.findEnterLeg(mc.getClass(), T.mclevelBlocksF);
        if (enter == null) {
            throw new UnsupportedOp("loadmclevel: band0 enter leg missing for " + T.versionId);
        }
        return McLevelCodec.loadAndEnter(mc, enter, f);
    }

    /** [Indev 批1] PlayerLoader 双参构造器扫描（首参 isInstance(mc)，次参 IProgressUpdate
     *  传 null=无进度 UI）。零硬编码类名，仅按已钉 playerLoaderClassG 装载。 */
    private static Constructor<?> pickLoaderCtor(Class<?> loaderC, Object mc)
            throws UnsupportedOp {
        for (Constructor<?> c : loaderC.getDeclaredConstructors()) {
            Class<?>[] pts = c.getParameterTypes();
            if (pts.length == 2 && pts[0].isInstance(mc)) {
                return c;
            }
        }
        throw new UnsupportedOp("player loader ctor: " + T.playerLoaderClassG);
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
