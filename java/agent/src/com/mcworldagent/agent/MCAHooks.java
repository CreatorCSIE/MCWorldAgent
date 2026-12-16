package com.mcworldagent.agent;

import com.mcworldagent.agent.modules.earlyindev.GateFix;
import com.mcworldagent.agent.modules.earlyinfdev.ReimplContainers;
import com.mcworldagent.agent.modules.earlyinfdev.ReimplCore;
import java.io.File;
import java.io.PrintWriter;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

/**
 * 运行时捕获面：由织入代码回调（只收 Object/基本类型，不引用游戏类，
 * 避免 agent 侧对混淆类的编译期耦合）。
 *
 * 写纪律（案卷 §8.4）：任何游戏状态修改必须经 submit() 排队，
 * 由 onTick() 在游戏线程 drain —— 单人客户端即权威，无并发写。
 */
public final class MCAHooks {

    private MCAHooks() {
    }

    static PrintWriter out;

    private static final long T0 = System.currentTimeMillis();

    /** 把手①：活体 World + 存档目录。 */
    public static volatile Object capturedWorld;
    public static volatile File capturedSaveDir;
    // [Indev 批1] RUN_TICK 织入改 onTick(Object) 携带 this=Minecraft 实例（全代
    // RUN_TICK 宿主均为 client.d 实例法，安全）——save/load op 的 PlayerLoader
    // 腿需 mc 构造参（PlayerLoader(Minecraft,IProgressUpdate)）。
    public static volatile Object capturedMinecraft;
    // [L-48k-bugfix] GUI 载图腿（saveimport 注入）不改 World 对象目录字段，且 0316
    // World 类根本无 File 字段（javap 实锤）——doDelete 的"当前界"比对需要旁路记账：
    // doLoad 成功=置为所载入目录；captureWorld 检出异实例（新建/换界）=清空。
    public static volatile File guiLoadedDir;

    /**
     * 把手①世代（P1，案卷 §5）：世界实例切换计数。
     * 初值 1 = 本进程捕获的第一个世界实例；每次 WORLD_SWITCHED 自增。
     * 命令信封带 targetGeneration 时，执行时（tick 边界）比对，不符 REJECTED；
     * 不带 = "执行时绑定当前世界"语义，两者不混同。
     */
    public static volatile int capturedWorldGeneration = 1;

    /** P0 fixture 开关：true=首次捕获世界不再自动提交 FirstBrick（防测试锚点污染，教训 9）。
     *  方案 A 默认反转（2026-11-14）：FirstBrick 验证目标已被通道面全量覆盖（0618 每会话
     *  自动触发必发 FIRST_BRICK_UNSUPPORTED 假警报，el0618-3 L44 实锤）——默认关断，
     *  agent 参数显式 firstBrick=true 才回开（0327 历史演示面保留）。 */
    public static volatile boolean noFirstBrick = true;

    private static final AtomicLong TICKS = new AtomicLong();

    /** 当前 tick 计数（命令通道 outbox/日志用）。 */
    public static long tickCount() {
        return TICKS.get();
    }
    private static final ConcurrentLinkedQueue<Runnable> QUEUE =
            new ConcurrentLinkedQueue<Runnable>();

    private static final AtomicInteger CHUNK_ENTER = new AtomicInteger();
    private static final AtomicInteger CHUNK_HIT = new AtomicInteger();
    private static final AtomicInteger CHUNK_MISS = new AtomicInteger();
    private static final AtomicInteger LIGHT_RECALC = new AtomicInteger();
    private static final AtomicInteger SAVE_CALLS = new AtomicInteger();

    /** 把手①前半回调：World(File,String) 构造器入口只记存档目录（此阶段 this 不可引用）。 */
    public static void onWorldDir(File dir) {
        capturedSaveDir = dir;
        log("WORLD_DIR dir=" + dir.getAbsolutePath()
                + " level.dat=" + new File(dir, "level.dat").exists());
    }

    /** [Indev 批1] 织入形 onTick(Object)：缓存 mc 实例后转无参原腿
     *  （GuiHijackFeedTest 等既有 onTick() 调用点零改）。 */
    public static void onTick(Object mc) {
        if (mc != null) {
            capturedMinecraft = mc;
            // [GateFix 批] theWorld 装填自检腿（一次性判决日志，落定即止）。
            if (GateFix.active()) {
                GateFix.selfCheck(mc);
            }
        }
        onTick();
    }

    /** tick 汇线：Minecraft.runTick() 入口。 */
    public static void onTick() {
        long n = TICKS.incrementAndGet();
        int drained = 0;
        Runnable r;
        while ((r = QUEUE.poll()) != null) {
            drained++;
            try {
                r.run();
            } catch (Throwable t) {
                log("TICK_TASK_ERROR " + t);
            }
        }
        // [getinfo 种子源批 / L-64b] 种子真源 HUD 缓存（仅游戏线程）：
        // era=new Random 流 NoiseSeed 腿（2²² 枚举×N Perlin，渲染线程禁触）；
        // 0327+=原生 randSeed 字段直读（用户判决：HUD 定位不限噪声腿，
        // 真源随代际换面）。RUN_TICK 入口=暂停亦续跑，进界首 tick 起取。
        // [L-64b] 失败永久缓存废除：seedInfo 拿不到=null → 逐 tick 重试直到成功
        // （0330 活测：进界首 tick resolve 未跑，旧形制把 unavailable(NPE) 缓存到死）。
        Object w = capturedWorld;
        if (w != null && (w != seedCacheWorld || seedCacheText == null)) {
            String s = WorldOps.seedInfo(w);
            if (s != null) {
                seedCacheWorld = w;
                seedCacheText = s;
                log("SEED_CACHE " + s);
            }
        }
        // [§86 案一] era 行面缓存（noiseSeedLeg 门；每 capturedWorld 实例一次，
        // 不逐 tick 重试——0227 未取证时免重跑 2²² 枚举/形状扫描。null=回退旧单行）。
        if (w != null && Boolean.TRUE.equals(VersionRegistry.current().noiseSeedLeg)
                && w != seedRowsCacheWorld) {
            seedRowsCacheWorld = w;
            seedRowsCache = WorldOps.seedRows(w);
            log("SEED_ROWS " + (seedRowsCache == null ? "unavailable(fallback single)"
                    : seedRowsCache.length + " rows"));
        }
        // [E1/E2 §52 修复批] era tick 挪至 onEraWorldTick（World.d()V ENTRY）：
        // 原版调用点被暂停标志门控=暂停自动停 tick，RUN_TICK 入口无此门（用户活报）。
        if (n <= 3 || n % 20 == 0 || drained > 0) {
            log("TICK " + n + (drained > 0 ? " drained=" + drained : ""));
        }
    }

    /** [E1/E2] era 实体+熔炉 tick 腿（账本 §52 修复批）：World.d()V 入口=原版世界 tick
     *  且仅在未暂停时被调。门控=各自 active()（非 era 恒 no-op），全游戏线程，异常自吞。 */
    public static void onEraWorldTick(Object world) {
        if (world == null || world != capturedWorld) {
            ReimplCore.tickMismatch++; // [§52 排查] 双 World/捕获错位探针
            return;
        }
        if (ReimplCore.active() || ReimplCore.explodeActive()) {
            // [§52 修复批四] 0316（无 EntityMap 但钉爆炸面+苦力怕钩）=只排起爆收件箱。
            ReimplCore.tick(world);
        }
        if (ReimplContainers.active()) {
            ReimplContainers.tick(world);
        }
    }

    /** 写纪律入口：任务只在游戏线程 tick 边界执行。 */
    public static void submit(final Runnable task) {
        QUEUE.add(task);
        log("SUBMIT queued (runs on game thread at next tick)");
    }

    /** G1 + 把手①后半：World.saveWorld(boolean) 入口（this 已初始化，可安全引用）。 */
    public static void onSaveWorld(Object world, boolean indirect) {
        int n = SAVE_CALLS.incrementAndGet();
        captureWorld(world);
        log("SAVE_WORLD #" + n
                + " id=" + Integer.toHexString(System.identityHashCode(world))
                + " indirect=" + indirect);
    }

    /** 0618 装载即捕获（a3-0618-1 终审：0618 无游戏内 autosave，saveWorld 仅换世界/停机调用）：
     *  Minecraft.a(World,String) 入口，slot1=已构造活体 World。
     *  a3-0618-2 活体教训：a(String)/b() 先调 a(null,"") 清场——slot1 可为 null，必须守卫。 */
    public static void onWorldLoaded(Object world) {
        if (world == null) {
            log("WORLD_LOADED null (save-and-clear path)");
            return;
        }
        captureWorld(world);
        log("WORLD_LOADED id=" + Integer.toHexString(System.identityHashCode(world)));
    }

    /** 把手①核心：首捕=WORLD_CREATED+第一块砖；异实例=WORLD_SWITCHED+世代自增。 */
    private static void captureWorld(Object world) {
        boolean first = capturedWorld == null;
        if (first) {
            log("WORLD_CREATED world=" + world.getClass().getName()
                    + "@" + Integer.toHexString(System.identityHashCode(world))
                    + " dir=" + (capturedSaveDir == null ? "?" : capturedSaveDir.getAbsolutePath())
                    + " generation=" + capturedWorldGeneration);
        } else if (capturedWorld != world) {
            // 同进程重进世界：新 World 实例（从盘读回）——把手必须跟进最新活体，
            // 否则命令通道会读到退出时的旧对象，持久化验证失真（cmdchannel-1 实跑发现）。
            capturedWorldGeneration++;
            guiLoadedDir = null; // 新实例=非 GUI 载图态（新建/换界），删槽保护解除
            // [E1/E2] era 双轨/TE 登记随世界实例作废（账本 §52，游戏线程安全：
            // 本回调恒在 saveWorld/loadWorld 栈帧=游戏线程）。
            ReimplCore.onWorldSwitch();
            ReimplContainers.onWorldSwitch();
            log("WORLD_SWITCHED old=@" + Integer.toHexString(System.identityHashCode(capturedWorld))
                    + " new=@" + Integer.toHexString(System.identityHashCode(world))
                    + " generation=" + capturedWorldGeneration);
        }
        capturedWorld = world;
        if (first) {
            // Phase 1 写侧：第一块砖（saveWorld/loadWorld 栈帧内都必须 submit 排队到 tick 边界）
            if (noFirstBrick) {
                log("FIRST_BRICK_SKIPPED noFirstBrick 默认开（方案 A 关断，firstBrick=true 可回开）");
            } else {
                final Object w = world;
                submit(new Runnable() {
                    public void run() {
                        FirstBrick.run(w);
                    }
                });
            }
        }
    }

    /** G2：loadChunk 进入。 */
    public static void onLoadChunkEnter(int x, int z) {
        int n = CHUNK_ENTER.incrementAndGet();
        if (n <= 10) {
            log("CHUNK_LOAD_ENTER x=" + x + " z=" + z);
        }
    }

    /** G2：loadChunk 返回（null=磁盘无件=新 chunk；非 null=存档载入）。 */
    public static void onLoadChunkResult(Object chunk) {
        if (chunk != null) {
            CHUNK_HIT.incrementAndGet();
        } else {
            CHUNK_MISS.incrementAndGet();
        }
    }

    // [Indev 战役批1，账本 §108] GEN_SEED 腿（0223 机制门；树证 ctor 不消费 rand、
    // generate(String,III) 三 int=尺寸非种子、rand=new Random() 系统种子——
    // ENTRY 捕获=原始种子，批2 活体门保留）。
    private static volatile long pendingGenSeed;
    private static volatile Object seedWorld;
    private static volatile long seedValue;
    // [种子持久化批 §128] generate 形参捕获（slot1=name，slot2/3/4=尺寸三 int）——
    // 索引值 name/size 零指纹成本来源（非混淆字段）。
    private static volatile String pendingGenName;
    private static volatile String pendingGenSize;

    /** generate ENTRY：读 this.rand（java.util.Random）内 AtomicLong 还原原始种子。 */
    public static void onGenerateEnter(Object gen, String name, int sx, int sy, int sz) {
        pendingGenName = name;
        pendingGenSize = sx + "x" + sy + "x" + sz;
        try {
            String fname = VersionRegistry.current().levelGenRandF;
            if (gen == null || fname == null) {
                return;
            }
            java.lang.reflect.Field rf = gen.getClass().getDeclaredField(fname);
            rf.setAccessible(true);
            Object rand = rf.get(gen);
            if (rand == null) {
                return;
            }
            java.lang.reflect.Field sf = java.util.Random.class.getDeclaredField("seed");
            sf.setAccessible(true);
            AtomicLong aseed = (AtomicLong) sf.get(rand);
            pendingGenSeed = aseed.get() ^ 0x5DEECE66DL;
        } catch (Throwable t) {
            log("GEN_SEED_ENTER_ERROR " + t);
        }
    }

    /** generate ARETURN：绑 (seed,world) 对（仅 generate 返回实例有效，盘载世界 seedFor=null）。 */
    public static void onGenerateResult(Object world) {
        if (world == null) {
            return;
        }
        seedWorld = world;
        seedValue = pendingGenSeed;
        log("GEN_SEED bound id=" + Integer.toHexString(System.identityHashCode(world))
                + " seed=" + pendingGenSeed);
        // [种子持久化批 §128] 写侧=捕获成功即写（§122④，不等存盘）：createdOnF 已钉
        // 且字段值>0（generate 体 currentTimeMillis 写点实锤，pin_writers.py 双锚）才落键。
        String cof = VersionRegistry.current().createdOnF;
        if (cof == null) {
            return;
        }
        try {
            long c = readCreatedOn(world, cof);
            if (c <= 0) {
                log("SEED_INDEX_SKIP createdOn<=0");
                return;
            }
            boolean ok = SeedIndex.record(SeedIndex.indexFile(), Long.toString(c),
                    VersionRegistry.current().versionId, pendingGenSeed,
                    pendingGenName, pendingGenSize);
            log("SEED_INDEX_WRITE key=" + c + " seed=" + pendingGenSeed + " ok=" + ok);
        } catch (Throwable t) {
            log("SEED_INDEX_WRITE_ERROR " + t);
        }
    }

    /** Indev 种子查询腿：实例相等才返；null=未捕获（§10.4 判决禁陈旧缓存冒充）。 */
    public static Long seedFor(Object world) {
        if (world != null && world == seedWorld) {
            return Long.valueOf(seedValue);
        }
        return null;
    }

    /** [§129] mclevel 载入回绑（Band 0 无 createdOnF 宿主=键取自件内 NBT，查中才调）：
     *  与 onGenerateResult 同字段面，seedFor 主腿即刻可查。 */
    public static void bindLoadedSeed(Object world, long seed) {
        if (world == null) {
            return;
        }
        seedWorld = world;
        seedValue = seed;
        log("SEED_INDEX_HIT id=" + Integer.toHexString(System.identityHashCode(world))
                + " seed=" + seed);
    }

    // [种子持久化批 §128] 盘载回读缓存（每世界实例一次查表，防逐 tick 重读盘；
    // 未命中也记账——缺记录=永久 unknown 响亮，除非同进程再生成同 CreatedOn 罕见态
    // 由 seedFor 主腿覆盖）。
    private static volatile Object indexedWorld;
    private static volatile Long indexedSeed;

    /** 盘载世界种子索引回读：createdOnF 钉件才查；命中=种子，缺记录/null=响亮 unknown 腿。 */
    public static Long indexedSeedFor(Object world) {
        if (world == null || world == indexedWorld) {
            return indexedSeed;
        }
        String cof = VersionRegistry.current().createdOnF;
        if (cof == null) {
            return null;
        }
        indexedWorld = world;
        indexedSeed = null;
        try {
            long c = readCreatedOn(world, cof);
            if (c > 0) {
                Long s = SeedIndex.lookup(SeedIndex.indexFile(), Long.toString(c));
                indexedSeed = s;
                log("SEED_INDEX_LOOKUP key=" + c + " hit=" + (s != null));
            } else {
                log("SEED_INDEX_LOOKUP createdOn<=0");
            }
        } catch (Throwable t) {
            log("SEED_INDEX_LOOKUP_ERROR " + t);
        }
        return indexedSeed;
    }

    /** World.createdOnF 反射读（long 字段，声明类爬父链兜底）。 */
    private static long readCreatedOn(Object world, String fname) throws Exception {
        Class<?> k = world.getClass();
        while (k != null) {
            try {
                java.lang.reflect.Field f = k.getDeclaredField(fname);
                f.setAccessible(true);
                return f.getLong(world);
            } catch (NoSuchFieldException nf) {
                k = k.getSuperclass();
            }
        }
        throw new NoSuchFieldException(fname + " on " + world.getClass().getName());
    }

    /** G2：Chunk.generateHeightMap()（light/height 回退重算）。 */
    public static void onGenerateHeightMap() {
        int n = LIGHT_RECALC.incrementAndGet();
        if (n <= 10) {
            log("LIGHT_RECALC #" + n);
        }
    }

    /** JVM 退出前汇总（G1/G2 计数的最终证据行）。 */
    public static void logSummary() {
        log("SUMMARY ticks=" + TICKS.get()
                + " saveWorld=" + SAVE_CALLS.get()
                + " chunkEnter=" + CHUNK_ENTER.get()
                + " chunkHit=" + CHUNK_HIT.get()
                + " chunkMiss=" + CHUNK_MISS.get()
                + " lightRecalc=" + LIGHT_RECALC.get());
    }

    // ===== HUD 调试面（hud-overlay 批，GuiIngame EXIT 钩）=====
    // 反射链（javap 全实名，spec hud-overlay §1，hud-1 修正）：gui(client.c.m)→
    // 唯一构造参数类型=Minecraft(client.d)→按类型扫字段得 mc（实名 c.m.d）
    // →mc.f=thePlayer(client.g.a，tp 轮钉)、mc.m=fontRenderer(client.c.k)、
    // c.k.a(String,III)V=drawStringWithShadow；player pos=Entity pos 表化（版本差异：
    // 0327 g/h/i、0618 h/i/j——javap 全量实锤，其余字母两版同形）。
    // 崩溃隔离：任何异常=永久停用本钩（HUD 是附加观察面，绝不带崩渲染循环）。
    private static volatile java.lang.reflect.Field hudMcF, hudPlayerF, hudFontF;
    private static volatile java.lang.reflect.Field hudPosX, hudPosY, hudPosZ;
    private static volatile java.lang.reflect.Field hudSettingsF, hudShowFPSF;
    private static volatile java.lang.reflect.Method hudDrawM;
    // [§85 HUD 缺口批] a1.1.1~b1.2 带门形态=按住 F3（原版 GuiIngame 调试列直接
    // Keyboard.isKeyDown(61)，无设置布尔可钉）：hudDebugGateF="F3" 哨兵=反射轮询
    // org.lwjgl.input.Keyboard.isKeyDown；无 LWJGL（无头台架）=门恒闭链完整（静默）。
    private static volatile java.lang.reflect.Method hudGateKeyM;
    private static volatile boolean hudGateKeyMode;
    private static volatile boolean hudBroken;
    private static long hudPaints; // 诊断计数（渲染线程单线程访问）
    // [§89 活体抽验修正] 门开实画独立计数：旧形制与 gate-closed 观测共用 hudPaints，
    // 门开时早已越过 ==1/==120 打印点=取证行被节流吞（b1.2_02 等四窗活体实锤）。
    private static long hudPaintsOpen;
    // [getinfo 种子源批] 噪声种子 HUD 缓存（游戏线程 onTick 写、渲染线程 onHud 读，
    // volatile 可见性足够；每 capturedWorld 实例一次）。
    private static volatile Object seedCacheWorld;
    private static volatile String seedCacheText;
    // [§86 案一] era 行面缓存（游戏线程 onTick 每 capturedWorld 实例一次性写、
    // 渲染线程 onHud 只读；2²² 枚举禁触渲染线程。null=未取证(0227 mapMode) →
    // HUD 回退旧单行 Fetching... 形制）。数组写前全量构造，volatile 安全发布。
    private static volatile Object seedRowsCacheWorld;
    private static volatile String[] seedRowsCache;
    private static volatile boolean sessionPingBroken; // [L-38] 心跳线程单点降级门
    private static long sessionPings;                  // 诊断计数（心跳线程独占）

    /** javaagent 列表（纯 JDK，JVM 无 agent 注册表 API——启动参数即真相）。 */
    static java.util.List<String> agentArgs() {
        java.util.List<String> out = new java.util.ArrayList<String>();
        for (String a : java.lang.management.ManagementFactory.getRuntimeMXBean()
                .getInputArguments()) {
            if (a.startsWith("-javaagent:")) {
                out.add(a.length() > 90 ? a.substring(0, 90) + "..." : a);
            }
        }
        if (out.isEmpty()) {
            out.add("-javaagent: none");
        }
        return out;
    }

    /** HUD 显示压缩（用户判决：全路径挡屏）：剥 '=参数' 尾、取 jar 文件名；none 态留描述。 */
    static String shortAgent(String a) {
        if (a.indexOf('=') < 0 && !a.contains(".jar")) {
            return a.startsWith("-javaagent: ") ? a.substring(12) : a;
        }
        int eq = a.indexOf('=');
        String jar = eq >= 0 ? a.substring(0, eq) : a;
        int sep = Math.max(jar.lastIndexOf('/'), jar.lastIndexOf('\\'));
        return sep >= 0 ? jar.substring(sep + 1) : jar;
    }

    private static java.lang.reflect.Field findField(Class<?> c, String name) {
        for (Class<?> k = c; k != null; k = k.getSuperclass()) {
            try {
                java.lang.reflect.Field f = k.getDeclaredField(name);
                f.setAccessible(true);
                return f;
            } catch (NoSuchFieldException ignored) {
                // 继续上溯
            }
        }
        return null;
    }

    /** 按声明类型上溯扫描非静态字段（hud-1 教训：字段名不可假设，类型推导才可靠）。 */
    private static java.lang.reflect.Field findFieldByType(Class<?> c, Class<?> type) {
        for (Class<?> k = c; k != null; k = k.getSuperclass()) {
            for (java.lang.reflect.Field f : k.getDeclaredFields()) {
                if (!java.lang.reflect.Modifier.isStatic(f.getModifiers())
                        && type.isAssignableFrom(f.getType())) {
                    f.setAccessible(true);
                    return f;
                }
            }
        }
        return null;
    }

    /** GuiIngame.renderGameOverlay EXIT 钩（Transformers 注入，ALOAD 0=gui）。 */
    public static void onHud(Object gui) {
        if (hudBroken) {
            return;
        }
        try {
            // [§89 拆列表腿] a1.2.3 边界线豁免（主卷 §5.1）语义收窄=false 只免我方
            // XYZ 行（原版 F3 列自带 x:/y:/z:，重复行废除），seed+javaagents 列表
            // 照常绘制——旧形制顶部早退把列表一起挡死（b1.2_02 活体实锤重叠+
            // a1.2.3_05 列表不显），本批翻案。链/门全代照常解析（§88 已钉四槽）。
            final VersionTable vtEx = VersionRegistry.current();
            final boolean xyzExempt = Boolean.FALSE.equals(vtEx.hudXyzPaint);
            // [§89b 用户判决] b1.8-pre1 起原版调试列自带 Seed: 行（y=104 javap 实锤，
            // HudYScan 15 件全带）→我方 seed 行整带废除（重复），javaagents 头直接落 y0。
            final boolean seedExempt = Boolean.FALSE.equals(vtEx.hudSeedPaint);
            java.lang.reflect.Field mcF = hudMcF;
            if (mcF == null) { // 首帧一次性解析；链=构造器参数类型+Field.getType() 推导，零硬编码 FQCN
                // GuiIngame 唯一构造 (Minecraft)V → 参数类型即 Minecraft 类；
                // 再按该类型扫描字段（hud-1 教训：mc 字段实名是 c.m.d，名字不可假设）。
                java.lang.reflect.Constructor<?>[] ctors = gui.getClass().getDeclaredConstructors();
                if (ctors.length == 0) {
                    throw new NoSuchMethodException("gui no ctor");
                }
                // [§147 Band 0] GuiIngame=ctor(Minecraft,int,int) 三参形（0122+ 才单参）：
                // 扫全部构造器非原始参型，取首个命中实例字段的类型（int 参天然无字段可中）。
                for (java.lang.reflect.Constructor<?> c0 : ctors) {
                    for (Class<?> pt : c0.getParameterTypes()) {
                        if (pt.isPrimitive()) {
                            continue;
                        }
                        mcF = findFieldByType(gui.getClass(), pt);
                        if (mcF != null) {
                            break;
                        }
                    }
                    if (mcF != null) {
                        break;
                    }
                }
                if (mcF == null) {
                    throw new NoSuchFieldException("gui mc field");
                }
                // 次级链字母表化（2026-11-17 清 173/181 欠账；null=0327 形态 f/m/u/d）：
                // 0327/0618 门=showFPS P 键调试列；Beta 门=showDebugInfo F3（P 键列 b1.5
                // 起并入 F3，语义后继；173=kv.B、181=fv.E——javap 布尔读点+姊妹仓树对榫）。
                VersionTable vt = vtEx;
                java.lang.reflect.Field pf = mcF.getType().getDeclaredField(
                        vt.hudPlayerF != null ? vt.hudPlayerF : "f"); // thePlayer
                pf.setAccessible(true);
                java.lang.reflect.Field ff = mcF.getType().getDeclaredField(
                        vt.hudFontF != null ? vt.hudFontF : "m"); // fontRenderer
                ff.setAccessible(true);
                java.lang.reflect.Method dm = ff.getType().getMethod("a", String.class,
                        int.class, int.class, int.class); // drawStringWithShadow（a 全代同字母）
                java.lang.reflect.Field gf = mcF.getType().getDeclaredField(
                        vt.hudSettingsF != null ? vt.hudSettingsF : "u");
                gf.setAccessible(true);
                java.lang.reflect.Field sf = null;
                java.lang.reflect.Method gateM = null;
                boolean keyMode = "F3".equals(vt.hudDebugGateF);
                if (keyMode) {
                    try {
                        gateM = Class.forName("org.lwjgl.input.Keyboard")
                                .getMethod("isKeyDown", int.class);
                    } catch (Throwable t) {
                        gateM = null; // 无 LWJGL=门恒闭（链完整保留，静默不绘制）
                    }
                } else {
                    sf = gf.getType().getDeclaredField(
                            vt.hudDebugGateF != null ? vt.hudDebugGateF : "d");
                    sf.setAccessible(true);
                }
                Class<?> pc = pf.getType();
                // pos 字母走版本表（A3 实跑派生修复：0327 g/h/i vs 0618 h/i/j，
                // onHud 首触在 premain 激活之后，current() 即本会话激活表）。
                java.lang.reflect.Field px = findField(pc, vt.posXF);
                java.lang.reflect.Field py = findField(pc, vt.posYF);
                java.lang.reflect.Field pz = findField(pc, vt.posZF);
                if (px == null || py == null || pz == null) {
                    throw new NoSuchFieldException("entity pos");
                }
                hudMcF = mcF;
                hudPlayerF = pf;
                hudFontF = ff;
                hudDrawM = dm;
                hudSettingsF = gf;
                hudShowFPSF = sf;
                hudGateKeyM = gateM;
                hudGateKeyMode = keyMode;
                hudPosX = px;
                hudPosY = py;
                hudPosZ = pz;
            }
            Object mc = mcF.get(gui);
            boolean gate;
            if (hudGateKeyMode) {
                if (hudGateKeyM == null) {
                    return; // 门恒闭（无 LWJGL 环境）
                }
                gate = ((Boolean) hudGateKeyM.invoke(null, Integer.valueOf(61)))
                        .booleanValue();
            } else {
                gate = hudShowFPSF.getBoolean(hudSettingsF.get(mc));
            }
            if (!gate) {
                // 用户判决：仅原版调试信息开启时显示（同开关同列）。
                // 门关=渲染循环存活观测（HUD_RENDER 计数，§88 活体判据沿用）。
                long obs = ++hudPaints;
                if (obs == 1 || obs % 200 == 0) {
                    log("HUD_RENDER #" + obs + " (gate-closed)");
                }
                return;
            }
            Object player = hudPlayerF.get(mc);
            if (player == null) {
                return; // 加载窗（GuiIngame 已建、thePlayer 未就位）
            }
            double x = hudPosX.getDouble(player);
            double y = hudPosY.getDouble(player);
            double z = hudPosZ.getDouble(player);
            Object fr = hudFontF.get(mc);
            // 零 GL 状态改动（hud-1 实锤教训）：EXIT 点状态=原版调试行绘制态
            // （BLEND 关、透明像素靠全局 ALPHA_TEST 丢弃）。曾在此 glEnable(GL_BLEND)
            // 反被准星段残留的反色 blendFunc 污染出伪色——原版怎么做就怎么画。
            // 排版钉原版调试列：x=2；[§89] 块起点 y=hudPaintY0（逐带 javap 实钉，
            // null=42 原形制：原版尾行 "P:... T:..." y=32 下方）。XYZ@y0（豁免带不绘，
            // 原版列自带 x:/y:/z:）；seed 次行（[L-64b] 恒渲染：未取到=Fetching...
            // 占位不撤行；[§86 案一] era 件=seed 头行+seed1..N 多行（行距 10，
            // javaagents 顺次下移；era 全 <a1.2.3 零原版列碰撞，§86 案一判决）；
            // [§89b] hudSeedPaint=false=b1.8-pre1 起原版自带 Seed: 行
            // @104，我方 seed 整带废除，头行直接落 y0）；javaagents 头行+列表，行距 10。
            int yy = vtEx.hudPaintY0 != null ? vtEx.hudPaintY0.intValue() : 42;
            if (!xyzExempt) {
                hudDrawM.invoke(fr, String.format("XYZ %.2f / %.2f / %.2f", x, y, z),
                        2, yy, 0xFFFFFF);
                yy += 10;
            }
            if (!seedExempt) {
                String[] rows = seedRowsCache;
                if (rows != null) {
                    // [§86 案一] era 多行：seed 头行+次行起裸数值行（用户定稿零标签，
                    // 行距 10，javaagents 块顺次下移；CPG.rand 行随案二翻案撤腿出局）。
                    hudDrawM.invoke(fr, "seed", 2, yy, 0xFFFFFF);
                    yy += 10;
                    for (int i = 0; i < rows.length; i++) {
                        hudDrawM.invoke(fr, rows[i], 2, yy + i * 10, 0xFFFFFF);
                    }
                    yy += rows.length * 10;
                } else {
                    String seed = seedCacheText;
                    hudDrawM.invoke(fr, "seed " + (seed != null ? seed : "Fetching..."),
                            2, yy, 0xFFFFFF);
                    yy += 10;
                }
            }
            java.util.List<String> agents = agentArgs();
            hudDrawM.invoke(fr, "javaagents:", 2, yy, 0xAAAAAA);
            for (int i = 0; i < agents.size(); i++) {
                hudDrawM.invoke(fr, "- " + shortAgent(agents.get(i)), 2, yy + 10 + i * 10, 0xAAAAAA);
            }
            long paints = ++hudPaintsOpen;
            if (paints == 1 || paints == 120) {
                log("HUD_PAINT #" + paints + " pos=" + x + "," + y + "," + z
                        + " agents=" + agents.size());
            }
        } catch (Throwable t) {
            hudBroken = true;
            log("HUD_HOOK_DISABLED " + t);
        }
    }

    /** [L-38 0321 Session Conflict 屏蔽模块] 心跳 worker b(Minecraft)V ENTRY 注入腿：
     *  本地续租 E=ticksRan（姊妹仓案卷：jar 模式 session 恒 null→b() 拼 URL 处 NPE
     *  被吞→E 冻结→载入整 5 分钟必弹+渲染停摆）。注入在 NPE 之前执行，每 30s 心跳
     *  一次=窗口 ticksRan-E∈[0,600] 恒过 6000 双闸门；不新增网络行为、不碰 session。
     *  任何异常=响亮一次+永久静默降级（绝不打崩心跳线程）。 */
    public static void onSessionPing(Object mc) {
        if (sessionPingBroken || mc == null) {
            return;
        }
        try {
            VersionTable t = VersionRegistry.current();
            if (t == null || t.sessionLeaseF == null || t.sessionTicksF == null) {
                return;
            }
            Class<?> c = mc.getClass();
            java.lang.reflect.Field lease = c.getDeclaredField(t.sessionLeaseF);
            java.lang.reflect.Field ticks = c.getDeclaredField(t.sessionTicksF);
            lease.setAccessible(Boolean.TRUE);
            ticks.setAccessible(Boolean.TRUE);
            lease.setLong(null, Long.valueOf(ticks.getInt(mc)));
            long n = ++sessionPings;
            if (n == 1) {
                log("SESSION_PING first E=" + ticks.getInt(mc));
            }
        } catch (Throwable bad) {
            sessionPingBroken = true;
            log("SESSION_PING_DISABLED " + bad);
        }
    }

    public static void log(String s) {
        PrintWriter w = out;
        if (w == null) {
            return;
        }
        synchronized (w) {
            w.println("[" + (System.currentTimeMillis() - T0) + "ms] " + s);
            w.flush();
        }
    }
}
