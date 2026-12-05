package com.mcworldagent.agent.modules.earlyinfdev;

import com.mcworldagent.agent.MCAHooks;
import com.mcworldagent.agent.Transformers;
import com.mcworldagent.agent.VersionRegistry;
import com.mcworldagent.agent.VersionTable;
import com.mcworldagent.agent.WorldOps;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

/**
 * [E2 工程二] 0227/0313 实体登记腿=双轨（账本 §52，spec deferred-era-projects）：
 * agent 侧权威 List（游戏线程操作）+ EntityMap 网格镜像注入。
 *
 * 判决依据（实 jar javap 实锤，%TEMP%\mcsave\e12\NOTES.md 汇总）：
 * - 渲染腿零注入：RenderGlobal.renderEntities 全扫 World.entityMap.entityGrid
 *   （List[]，EntityMap ctor(32,32,32) 每格预建 ArrayList）→距离/视锥检→
 *   RenderManager.a(Entity,F)V doRender；网格有件即渲染。
 * - 箭/准星查询腿（EntityMap.a(Entity,BB)List）同样自然命中=零注入。
 * - tick 腿=MCAHooks.onTick（RUN_TICK ENTRY 两版在活）内循环 onUpdate——
 *   原版 World 无实体 tick 表（三重死面 §25），本类即活体表。
 * - 网格索引（EntityMap ctor/getEntitiesWithinAABB 字节码）：
 *   index=(z*depth+y)*width+x，cell=clamp((int)(pos/8.0),0,size-1)
 *   （EntityMapSlot.init 同式实锤）。
 *
 * 线程纪律：全部只在游戏线程调用（op drain 与 onTick 同线程），无锁。
 * 反射槽 null=本面不活（active() 门），签名不符=UnsupportedOp 响亮。
 */
public final class ReimplCore {

    private ReimplCore() {
    }

    static final VersionTable T = VersionRegistry.current();

    /** 本面是否激活（0227/0313 钉表才有 entityMapClassG）。 */
    public static boolean active() {
        return T.entityMapClassG != null;
    }

    /** [持久化收口批] ops 放置旁路（0227=setBlockM 未钉但爆炸面 worldSetBlockMetaM
     *  已钉）：借该腿写块（与 explode 拆块同形，含 notify）。返回 null=本腿亦不可用，
     *  调用方回落 require 响亮 UNSUPPORTED。仅 WorldOps.setBlock 旁路消费。 */
    public static Boolean opsSetBlock(Object world, int x, int y, int z, int id) throws Exception {
        if (world == null || T.worldSetBlockMetaM == null) {
            return null;
        }
        resolve(world);
        if (eraSetBlockMth == null) {
            return null;
        }
        return (Boolean) eraSetBlockMth.invoke(world, Integer.valueOf(x), Integer.valueOf(y),
                Integer.valueOf(z), Integer.valueOf(id));
    }

    /** [§52 修复批三·0316 接入] 0320 爆炸移植面门（WorldOps.explode 分派用）：
     *  粒子+setBlockMetadata 两主槽已钉=移植腿可跑（era 双轨版恒真，0316+ 原生世代
     *  钉爆炸面槽后同路——无 EntityMap 时入世/目标腿自动切原生式）。 */
    public static boolean explodeActive() {
        return T.worldParticleM != null && T.worldSetBlockMetaM != null;
    }

    // world → 权威实体表（IdentityHashMap：世界实例换代即弃旧账）
    private static final Map<Object, java.util.ArrayList<Object>> REG =
            new IdentityHashMap<Object, java.util.ArrayList<Object>>();

    /** 换世界清账（MCAHooks.captureWorld WORLD_SWITCHED 腿调用）。 */
    public static void onWorldSwitch() {
        REG.clear();
        PICKFX.clear();
        ReimplQueues.clear();
        gridPlayer = null;
        gridPlayerIdx = -1;
    }

    // [§52 重写腿一] 0223 形 player 入格镜像：只入网格不入 REG——
    // World.d() 每 tick 已自 tick playerEntity（0313 树实锤），入 REG=双份 onUpdate。
    private static Object gridPlayer;
    private static int gridPlayerIdx = -1;

    /** player 入网格（自愈式；player 换代=摘旧插新）。仅游戏线程，renderEra stg2 调。
     *  [§52 修复批三·脱槽偶发] 旧形 pl==gridPlayer 即早退=一次性插入——era 区块
     *  加载/卸载的 EntityMap 重排腿不认识镜像件，会把玩家从格内搬走/摘除，且玩家
     *  换格后 gridPlayerIdx 悬旧（查询式渲染按格取件=脱屏偶发）。改每帧核对：
     *  当前格 index+成员资格，任一失配→摘旧插新（格内件数个位数，contains 零成本）。 */
    private static void ensurePlayerInGrid(Object world, Object pl) {
        if (pl == null) {
            return;
        }
        try {
            resolve(world);
            Object em = worldMapF.get(world);
            List<Object>[] grid = (List<Object>[]) emGridF.get(em);
            int idx = index(em, grid, pl);
            if (pl == gridPlayer && gridPlayerIdx == idx
                    && grid[idx] != null && grid[idx].contains(pl)) {
                return; // 在格且格对=零动作
            }
            if (gridPlayer != null && gridPlayerIdx >= 0
                    && gridPlayerIdx < grid.length && grid[gridPlayerIdx] != null) {
                grid[gridPlayerIdx].remove(gridPlayer);
            }
            if (!grid[idx].contains(pl)) {
                grid[idx].add(pl);
                MCAHooks.log("ERA_PLAYER_GRID @" + idx);
            }
            gridPlayer = pl;
            gridPlayerIdx = idx;
        } catch (Throwable t) {
            MCAHooks.log("ERA_PLAYER_GRID_FAIL " + t);
        }
    }

    /** gridstat 面：player 实时在格核对（非缓存旗标）。 */
    private static boolean playerGridLive() {
        try {
            if (gridPlayer == null || gridPlayerIdx < 0 || !resolved
                    || MCAHooks.capturedWorld == null) {
                return false;
            }
            Object em = worldMapF.get(MCAHooks.capturedWorld);
            List<Object>[] grid = (List<Object>[]) emGridF.get(em);
            return gridPlayerIdx < grid.length && grid[gridPlayerIdx] != null
                    && grid[gridPlayerIdx].contains(gridPlayer);
        } catch (Throwable t) {
            return false;
        }
    }

    // ---- 惰性反射缓存（首触=首次 op/tick，全游戏线程，volatile 发布即可） ----
    static volatile boolean resolved;
    static Field worldMapF;      // World.entityMap
    static Field emWidthF, emDepthF, emHeightF, emGridF;
    static Field ePosX, ePosY, ePosZ, eIsDead, eTexture;
    static Field eBox, bMinX, bMinY, bMinZ, bMaxX, bMaxY, bMaxZ, eWidth, eHeight;
    private static Field eLastX, eLastY, eLastZ; // A/B/C=lastTickPos（§52 修复批：渲染 lerp 锚）
    private static long tickCount;                 // [§52 排查] tick 腿实跑计数（gridstat 面）
    public static int tickMismatch;                    // [§52 排查] 传入 world≠capturedWorld 次数
    static volatile long pickupCount;              // [§52 修复批三] 拾取腿成事计数
    static volatile String pickupErr;              // [§52 修复批三] 拾取腿首因
    // [0316 EntityPickupFX 幽灵吸段] 0316 拾取动画正主=客户端粒子系把已死物品实体
    // 再渲染 3 tick，pos=实体位+(玩家位-0.5-实体位)×(t/3)²（FX renderParticle L29-38
    // 缓入数学，ac=-0.5F，ab=3）。0313 无该 FX 类（net/minecraft/game/world/EntityMap
    // 系 deobf 撞名）→ 实体 tick 侧同数学复刻：拾取成事不瞬死，PICKFX 记锚点+计数，
    // EXIT 注入每 tick 直写 pos 字段（绕开 a(DDD)V 居中盒腐蚀 §52 判决，渲染只消费
    // posX/Y/Z+lastTick 插值）。此前"动量吸入"系 1.8 形制误植，已撤。
    static final Map<Object, Object[]> PICKFX =
            new java.util.IdentityHashMap<Object, Object[]>();
    static Method eOnUpdate, eSetSize;
    private static Method emQueryM; // EntityMap.a(Entity,AABB)List（[§52 放置腿] 占用查询，箭/准星同源活腿）
    // [§52 修复批三·四缺口腿] 掉落/拾取/爆炸/苦力怕槽（两版 tiny 同形实锤，
    // 判决注释见 VersionTable 新字段区；null 槽=本面不承载逐槽跳过不连坐）。
    static Field worldRandFld, epInventoryFld, invMainFld, eiItemFld, eiDelayFld,
            creeperFuseFld, isIdFld, isCountFld, isDmgFld, isAnimFld;
    static Field creeperTsiFld;
    static Class<?> creeperCls;
    static Method isGetItemMth, itemLimitMth, worldSoundMth;
    static Field eYawFld, ePitchFld, eMotXFld, eMotYFld, eMotZFld;
    static Method worldParticleMth, eraSetBlockMth, blockQtyMth, blockIdMth;
    static Method worldSoundPosMth, worldMetaGetMth, rayTraceMth, entAttackMth;
    static Field blockResistFld;
    static Object[] blocksArr;
    static java.lang.reflect.Constructor<?> vecCtor;
    static Class<?> itemEntityCls;
    static java.lang.reflect.Constructor<?> eiCtor, isCtor;
    // [§52 修复批三·0316 接入] 原生世代两腿：入世=spawnEntityInWorld、目标源=loadedEntityList。
    static Method spawnEntM, entListM;

    static void resolve(Object world) throws Exception {
        if (resolved) {
            return;
        }
        ClassLoader cl = world.getClass().getClassLoader();
        Class<?> wc = world.getClass();
        // [§52 修复批三·0316 接入] EntityMap 双轨腿仅 era（0227/0313）承载；
        // 0316+ 原生世代（loadedEntityList）=null 槽门控，爆炸移植走原生入世/目标腿。
        boolean eraGrid = T.entityMapClassG != null;
        Class<?> emc = null;
        if (eraGrid) {
            worldMapF = WorldOps.declaredField(wc, T.worldEntityMapF);
            emc = Class.forName(T.entityMapClassG, false, cl);
            emWidthF = emc.getField(T.emWidthF);
            emDepthF = emc.getField(T.emDepthF);
            emHeightF = emc.getField(T.emHeightF);
            emGridF = emc.getField(T.emGridF);
        } else {
            if (T.spawnEntityM != null) {
                spawnEntM = wc.getMethod(T.spawnEntityM,
                        Class.forName(T.entityClassG, false, cl));
            }
            if (T.entityListM != null) {
                entListM = wc.getMethod(T.entityListM);
            }
        }
        Class<?> ec = Class.forName(T.entityClassG, false, cl);
        ePosX = ec.getField(T.posXF);
        ePosY = ec.getField(T.posYF);
        ePosZ = ec.getField(T.posZF);
        eIsDead = ec.getField(T.entityIsDeadF);
        eLastX = ec.getField(T.entityLastTickXF);
        eLastY = ec.getField(T.entityLastTickYF);
        eLastZ = ec.getField(T.entityLastTickZF);
        eOnUpdate = ec.getMethod(T.entityOnUpdateM);
        eSetSize = ec.getDeclaredMethod(T.entitySetSizeM, float.class, float.class);
        eSetSize.setAccessible(true); // protected a(FF)V=setSize（public a(FFF)=moveEntity 不撞）
        // §52 修复批三腿：q 盒手建腿。活 jar a(DDD)V=死码且盒形居中（y±h/2），
        // moveEntity 约定=底对齐 [y, y+h]（构造器形）——b(DDDFF)V 尾调死码 a(DDD)V
        // 把 q 建歪半头=穿地根因。字段字母两版 javap 同形（e12/rm 转储实锤）。
        eBox = ec.getField(T.entityBoxF);
        Class<?> ab = Class.forName("net.minecraft.a.d.b", false, cl);
        bMinX = ab.getField("a");
        bMinY = ab.getField("b");
        bMinZ = ab.getField("c");
        bMaxX = ab.getField("d");
        bMaxY = ab.getField("e");
        bMaxZ = ab.getField("f");
        eWidth = ec.getField("v");   // setSize 写 v=宽/w=高（javap setPosition 用 v/2 半宽实证）
        eHeight = ec.getField("w");
        if (eraGrid && T.emQueryM != null) {
            // [§52 放置腿] 查询腿槽（AABB 形参类型=q 盒字段类型，零硬编码类名）。
            emQueryM = emc.getMethod(T.emQueryM, ec, eBox.getType());
        }
        // [§52 修复批三] 四缺口槽惰性钉（逐槽 null 守卫=本面不承载不连坐）。
        if (T.worldRandF != null) {
            worldRandFld = WorldOps.declaredField(wc, T.worldRandF);
        }
        // [§52 Q 丢弃腿+吸入动画] 朝向/动量字母（两版指纹恒钉 m/n/j/k/l）
        eYawFld = ec.getField(T.yawF);
        ePitchFld = ec.getField(T.pitchF);
        eMotXFld = ec.getField(T.motXF);
        eMotYFld = ec.getField(T.motYF);
        eMotZFld = ec.getField(T.motZF);
        if (T.worldParticleM != null) {
            worldParticleMth = wc.getMethod(T.worldParticleM, String.class,
                    double.class, double.class, double.class,
                    double.class, double.class, double.class);
        }
        // [0320 爆炸移植件] 逐槽 null 门控（0227 无 playSoundEffect/metadata）。
        if (T.worldSoundPosM != null) {
            worldSoundPosMth = wc.getMethod(T.worldSoundPosM, double.class,
                    double.class, double.class, String.class, float.class, float.class);
        }
        if (T.worldSoundM != null) {
            worldSoundMth = wc.getMethod(T.worldSoundM, ec, String.class,
                    float.class, float.class);
        }
        if (T.worldMetaGetM != null) {
            worldMetaGetMth = wc.getMethod(T.worldMetaGetM, int.class, int.class, int.class);
        }
        if (T.rayTraceM != null) {
            // 形状扫描派生：双同型参+返回游戏类=rayTraceBlocks(Vec3D,Vec3D)MOP，
            // Vec3D 构造器随取（零硬编码类名，§52 纪律）。
            for (java.lang.reflect.Method m : wc.getMethods()) {
                if (m.getName().equals(T.rayTraceM)
                        && m.getParameterTypes().length == 2
                        && m.getParameterTypes()[0] == m.getParameterTypes()[1]
                        && m.getReturnType().getName().startsWith("net.minecraft")) {
                    rayTraceMth = m;
                    vecCtor = m.getParameterTypes()[0].getConstructor(
                            double.class, double.class, double.class);
                    break;
                }
            }
        }
        if (T.worldSetBlockMetaM != null) {
            eraSetBlockMth = wc.getMethod(T.worldSetBlockMetaM,
                    int.class, int.class, int.class, int.class);
        }
        if (T.blockQtyDroppedM != null && T.blockClassG != null) {
            Class<?> blockc = Class.forName(T.blockClassG, false, cl);
            blockQtyMth = blockc.getMethod(T.blockQtyDroppedM, java.util.Random.class);
            blockIdMth = blockc.getMethod(T.blockIdDroppedM, int.class, java.util.Random.class);
            blocksArr = (Object[]) WorldOps.declaredField(blockc, T.blockBlocksListF).get(null);
            blockResistFld = WorldOps.declaredField(blockc, T.blockResistF);
        }
        if (T.entAttackM != null) {
            entAttackMth = ec.getMethod(T.entAttackM, ec, int.class);
        }
        if (T.itemEntityG != null && T.itemStackClassG != null) {
            itemEntityCls = Class.forName(T.itemEntityG, false, cl);
            Class<?> isC = Class.forName(T.itemStackClassG, false, cl);
            isIdFld = isC.getField(T.isIdF);
            isCountFld = isC.getField(T.isCountF);
            isDmgFld = isC.getField(T.isDmgF);
            isCtor = isC.getConstructor(int.class, int.class);
            // [0316 原生入包腿移植件] animationsToGo/getItem/getItemStackLimit/
            // World.playSoundAtEntity（两版 tiny 同形钉死）。
            isAnimFld = isC.getField(T.isAnimF);
            isGetItemMth = isC.getMethod(T.isGetItemM);
            // Item 类=getItem 返回类型直取（era 指纹未钉 itemClassG=注册表类槽，
            // 且 2026-11-28 判决：Item/Block 兄弟类不可互导——零新槽）。
            itemLimitMth = isGetItemMth.getReturnType().getMethod(T.itemLimitM);
            worldSoundMth = wc.getMethod(T.worldSoundM, ec, String.class,
                    float.class, float.class);
            eiItemFld = WorldOps.declaredField(itemEntityCls, T.eiItemF);
            eiDelayFld = WorldOps.declaredField(itemEntityCls, T.eiDelayF);
            eiCtor = itemEntityCls.getConstructor(wc, double.class, double.class,
                    double.class, isC);
        }
        // [§52 修复批三] 背包面槽=惰性（tryPickup 首触）：World.b 声明类型是 Entity
        // （混淆父型，tiny L205 实锤），字段字母须从运行件 EntityPlayerSP 类取。
        if (T.creeperFuseF != null && T.mobClasses.get("creeper") != null) {
            Class<?> cc = Class.forName(T.mobClasses.get("creeper"), false, cl);
            creeperCls = cc;
            creeperFuseFld = WorldOps.declaredField(cc, T.creeperFuseF);
            if (T.creeperTsiF != null) {
                creeperTsiFld = WorldOps.declaredField(cc, T.creeperTsiF);
            }
        }
        Class<?> lc = Class.forName(T.mobClasses.get("zombie"), false, cl);
        while (lc != null && !lc.getName().equals(ec.getName())
                && lc.getSuperclass() != null) {
            // EntityLiving.texture=V protected——沿父链找声明类
            if (declaredOrNull(lc, T.livingTextureF) != null) {
                break;
            }
            lc = lc.getSuperclass();
        }
        eTexture = lc == null ? null : declaredOrNull(lc, T.livingTextureF);
        if (eTexture == null) {
            throw new WorldOps.UnsupportedOp("livingTextureF not found: " + T.livingTextureF);
        }
        resolved = true;
    }

    private static Field declaredOrNull(Class<?> c, String name) {
        try {
            Field f = c.getDeclaredField(name);
            f.setAccessible(true);
            return f;
        } catch (NoSuchFieldException e) {
            return null;
        }
    }

    private static int cell(double pos, int size) {
        int c = (int) (pos / 8.0);
        if (c < 0) {
            c = 0;
        }
        if (c >= size) {
            c = size - 1;
        }
        return c;
    }

    private static int index(Object em, Object[] grid, Object e) throws Exception {
        int w = emWidthF.getInt(em);
        int d = emDepthF.getInt(em);
        int h = emHeightF.getInt(em);
        int cx = cell(ePosX.getDouble(e), w);
        int cy = cell(ePosY.getDouble(e), h);
        int cz = cell(ePosZ.getDouble(e), d);
        return (cz * d + cy) * w + cx;
    }

    @SuppressWarnings("unchecked")
    private static List<Object>[] gridOf(Object world) throws Exception {
        resolve(world);
        Object em = worldMapF.get(world);
        return (List<Object>[]) emGridF.get(em);
    }

    static Method placeGetBlockM; // World.getBlockId（放置腿专用槽，0227 不碰 §L-43 判决）

    /** [E2 贴地腿] spawn y 校正：卡块=向上找首个"实心承托+两格净空"空腔；
     *  悬空=原样（物理自落）；已贴地=原样。扫描失败=原 y（best-effort 不炸 spawn）。 */
    public static int snapGround(Object world, int x, int y, int z) {
        try {
            if (placeGetBlockM == null) {
                placeGetBlockM = world.getClass().getMethod(T.placeGetBlockIdM,
                        int.class, int.class, int.class);
            }
            int cur = ((Integer) placeGetBlockM.invoke(world, Integer.valueOf(x),
                    Integer.valueOf(y), Integer.valueOf(z))).intValue();
            if (cur == 0) {
                return y; // 空腔=交给物理（贴地或自落）
            }
            for (int yy = y + 1; yy < y + 24; yy++) {
                int below = ((Integer) placeGetBlockM.invoke(world, Integer.valueOf(x),
                        Integer.valueOf(yy - 1), Integer.valueOf(z))).intValue();
                if (below == 0) {
                    continue;
                }
                int a = ((Integer) placeGetBlockM.invoke(world, Integer.valueOf(x),
                        Integer.valueOf(yy), Integer.valueOf(z))).intValue();
                int b = ((Integer) placeGetBlockM.invoke(world, Integer.valueOf(x),
                        Integer.valueOf(yy + 1), Integer.valueOf(z))).intValue();
                if (a == 0 && b == 0) {
                    return yy;
                }
            }
        } catch (Throwable t) {
            MCAHooks.log("ERA_SNAP_GROUND_FAIL " + t);
        }
        return y;
    }

    /** [§52 放置腿] 0223 checkIfAABBIsClear 形：网格查询空=可放。box null=非碰撞块
     *  （原版查询腿同语义）。[L-62 放宽] exclude=玩家实例则占位判定忽略之——原版
     *  0223 形 preventEntitySpawning 门中 player=false 不挡放、0313+ 原生零占用检查
     *  （§58 判词），旧腿"站自己位置被拒"严于原版（用户活体判词，账本 §62）。
     *  mob/掉落物仍挡=安全网保留。 */
    static boolean gridClear(Object world, Object box, Object exclude) throws Exception {
        resolve(world);
        if (emQueryM == null) {
            throw new WorldOps.UnsupportedOp("emQueryM not pinned for " + T.versionId);
        }
        Object em = worldMapF.get(world);
        List<?> l = (List<?>) emQueryM.invoke(em, null, box);
        return occupancyFree(l, exclude);
    }

    /** 占位表→可放判定（exclude 实例不计）。包内=ReimplPlacement 原生腿共用形制。 */
    static boolean occupancyFree(List<?> l, Object exclude) {
        if (exclude == null) {
            return l.isEmpty();
        }
        for (Object o : l) {
            if (o != exclude) {
                return false;
            }
        }
        return true;
    }

    /** 入双轨：权威表 + 网格镜像（同格重复入=幂等守卫）。仅游戏线程。 */
    public static void register(Object world, Object e) throws Exception {
        resolve(world);
        java.util.ArrayList<Object> l = REG.get(world);
        if (l == null) {
            l = new java.util.ArrayList<Object>();
            REG.put(world, l);
        }
        if (!l.contains(e)) {
            l.add(e);
        }
        Object em = worldMapF.get(world);
        List<Object>[] grid = (List<Object>[]) emGridF.get(em);
        int idx = index(em, grid, e);
        if (!grid[idx].contains(e)) {
            grid[idx].add(e);
        }
        // §52 修复批：首帧 lerp 锚=pos（否则 A/B/C=0 拖原点）。
        eLastX.setDouble(e, ePosX.getDouble(e));
        eLastY.setDouble(e, ePosY.getDouble(e));
        eLastZ.setDouble(e, ePosZ.getDouble(e));
        // §52 修复批三腿：b(DDDFF)V 尾调死码 a(DDD)V 已把 q 建歪（居中形）——
        // 入轨即按底对齐约定重建，moveEntity 后续自维护。
        syncBox(e);
    }

    /** 出双轨（按当前坐标定位格；找不到=静默——tick 摘除路径已先手）。 */
    public static void unregister(Object world, Object e) throws Exception {
        java.util.ArrayList<Object> l = REG.get(world);
        if (l == null || !l.remove(e)) {
            return;
        }
        resolve(world);
        Object em = worldMapF.get(world);
        List<Object>[] grid = (List<Object>[]) emGridF.get(em);
        grid[index(em, grid, e)].remove(e);
    }

    // [§52 修复批三腿] renderEntities REPLACE 体：实 jar 该法=恒早退死桩（双检
    // this.b.a!=null→return / ==null→也 return，rg13.txt L697-706 实锤）——原版扫描
    // 永不执行。本腿=agent 权威表逐件走 RenderManager.a(Entity,F)V 绘制（GL 上下文
    // 由调用点天然就位：chunk 渲染后、粒子前，与原版语义同位）。计数回填 y/z=HUD 真值。
    private static Object rmSingleton;
    private static java.lang.reflect.Method rmRenderMth;
    private static java.lang.reflect.Method rmLookupMth; // RenderManager.a(Entity)→f（null=静默不画）
    private static java.lang.reflect.Method rmCamMth;    // RenderManager.a(World,RenderEngine,EntityPlayer,F)V
    private static java.lang.reflect.Method glErrMth;
    private static boolean glErrTried;
    private static long frameProbe;
    private static volatile int lastGlErr = -1;
    private static volatile long renderPass; // [§52 排查] renderEra 完整跑完次数
    // [§52 排查二] 翻波取证：不可见窗 renderPass=0 且无异常=静默早退，
    // 只有两个口：null 门（L254）与世界对账门（L291）。入口计数+拦截现场。
    static volatile long eraCalls;           // 过 null 门进入次数
    static volatile long eraGate2;           // 世界对账门拦截次数
    static volatile int lastRgId, lastRgWorldId, lastCapId; // 拦截现场身份哈希
    // [§52 排查三] 帧级异常定位：once-only 已证伪（吞掉每帧真身）。
    // 阶段戳 1..8 见 renderEra 内联；每异常计数+末条类名/消息/栈顶（含 InvocationTarget cause）。
    static volatile long renderFailCount;
    static volatile int failStage;
    static volatile String lastFail;
    static volatile long dropCount;          // 单件绘制丢弃计数（废 once-only）
    static volatile String lastDrop;
    static volatile String optErr;           // 第三人称门末次异常
    static volatile String camVecCls;        // 注入首参实际类名（验 Vec3D 假设）
    private static volatile int stage;

    private static void glM(String name, Class<?>[] sig, Object[] args) throws Exception {
        Class<?> gl = Class.forName("org.lwjgl.opengl.GL11", false,
                ReimplCore.class.getClassLoader());
        gl.getMethod(name, sig).invoke(null, args);
    }

    private static void glM(String name) throws Exception {
        glM(name, new Class<?>[0], new Object[0]);
    }
    private static java.lang.reflect.Field rgWorldFld, rgTotalFld, rgDrawnFld;
    private static java.lang.reflect.Field rgMcFld, mcOptFld, optTpFld; // [§52 player 腿]
    private static Field vecXF, vecYF, vecZF;                            // [§52 视锥腿] Vec3D a/b/c
    private static java.lang.reflect.Method frustumBoxMth;               // Frustrum.a(AABB)Z
    private static volatile boolean thirdSeen;                           // [§52 诊断] 第三人称门末值

    /** 0316 renderEntities 裁剪腿：距离²<(盒三径均值×64)² + 视锥盒判（原式逐字）。 */
    private static boolean inView(double camX, double camY, double camZ,
            Object frustrum, Object e) throws Exception {
        double dx = ePosX.getDouble(e) - camX;
        double dy = ePosY.getDouble(e) - camY;
        double dz = ePosZ.getDouble(e) - camZ;
        Object q = eBox.get(e);
        double sx = bMaxX.getDouble(q) - bMinX.getDouble(q);
        double sy = bMaxY.getDouble(q) - bMinY.getDouble(q);
        double sz = bMaxZ.getDouble(q) - bMinZ.getDouble(q);
        double r = (sx + sy + sz) / 3.0 * 64.0;
        if (dx * dx + dy * dy + dz * dz >= r * r) {
            return false;
        }
        if (frustumBoxMth == null && frustrum != null) {
            Class<?> aabbC = eBox.getType();
            for (java.lang.reflect.Method mm : frustrum.getClass().getDeclaredMethods()) {
                Class<?>[] pt = mm.getParameterTypes();
                if (T.frustumBoxM.equals(mm.getName()) && pt.length == 1
                        && pt[0].isAssignableFrom(aabbC)
                        && mm.getReturnType() == boolean.class) {
                    mm.setAccessible(true);
                    frustumBoxMth = mm;
                    break;
                }
            }
        }
        return frustumBoxMth == null || frustrum == null
                || Boolean.TRUE.equals(frustumBoxMth.invoke(frustrum, q));
    }

    /** 注入入口（Transformers.ReplaceMV RENDER_ENTITIES，全 4 参透传）。 */
    public static void renderEra(Object renderGlobal, Object camVec, Object frustrum,
            float partialTick) {
        try {
            if (renderGlobal == null || MCAHooks.capturedWorld == null) {
                return;
            }
            if (rgWorldFld == null) {
                Class<?> rg = renderGlobal.getClass();
                rgWorldFld = WorldOps.declaredField(rg, T.rgWorldF);
                rgWorldFld.setAccessible(true);
                rgTotalFld = WorldOps.declaredField(rg, T.rgTotalF);
                rgTotalFld.setAccessible(true);
                rgDrawnFld = WorldOps.declaredField(rg, T.rgDrawnF);
                rgDrawnFld.setAccessible(true);
                Class<?> rmc = Class.forName(T.renderManagerClassG, false,
                        renderGlobal.getClass().getClassLoader());
                java.lang.reflect.Field inst = rmc.getDeclaredField(T.rmInstanceF);
                inst.setAccessible(true);
                rmSingleton = inst.get(null);
                rmRenderMth = rmc.getDeclaredMethod(T.rmRenderM,
                        Class.forName(T.entityClassG, false, renderGlobal.getClass().getClassLoader()),
                        float.class);
                rmRenderMth.setAccessible(true);
                rmLookupMth = rmc.getDeclaredMethod(T.rmRenderM,
                        Class.forName(T.entityClassG, false, renderGlobal.getClass().getClassLoader()));
                rmLookupMth.setAccessible(true);
                // 相机头：原 renderEntities@49 先调 a(World,RenderEngine,EntityPlayer,F)——
                // 按形制（4 参+float 尾）扫描，避开同名 a(Entity,F)/a(Entity,DDDFF) 重载。
                Class<?> entityC = Class.forName(T.entityClassG, false,
                        renderGlobal.getClass().getClassLoader());
                for (java.lang.reflect.Method mm : rmc.getDeclaredMethods()) {
                    Class<?>[] pt = mm.getParameterTypes();
                    if (pt.length == 4 && pt[3] == float.class
                            && entityC.isAssignableFrom(pt[2])) {
                        mm.setAccessible(true);
                        rmCamMth = mm;
                        break;
                    }
                }
            }
            if (rgWorldFld.get(renderGlobal) != MCAHooks.capturedWorld || rmSingleton == null) {
                eraGate2++;
                lastRgId = System.identityHashCode(renderGlobal);
                Object rw = rgWorldFld.get(renderGlobal);
                lastRgWorldId = rw == null ? 0 : System.identityHashCode(rw);
                Object cw = MCAHooks.capturedWorld;
                lastCapId = cw == null ? 0 : System.identityHashCode(cw);
                return;
            }
            eraCalls++;
            stage = 1; // 表读+player 解析段
            int n = 0;
            stage = 2; // worldPlayer 解析+相机头段
            // [§52 排查三→修复] 自触发 WorldOps resolve：此前 renderEra 依赖
            // gridstat 等 op 副作用钉 player 字段=新世界的数百帧每帧 stg2
            // UnsupportedOp=恒不可见（活测实锤 fail=299@stg2、resolve 后全通）。
            WorldOps.resolve(MCAHooks.capturedWorld.getClass());
            Object pl = WorldOps.worldPlayer(MCAHooks.capturedWorld);
            ensurePlayerInGrid(MCAHooks.capturedWorld, pl);
            if (rmCamMth != null) {
                // 相机头复刻（原法@49）：RenderManager.b/d/f=相机坐标——缺=画到视野外
                rmCamMth.invoke(rmSingleton, MCAHooks.capturedWorld,
                        WorldOps.declaredField(renderGlobal.getClass(), T.rgEngineF).get(renderGlobal),
                        pl, Float.valueOf(partialTick));
            }
            // [§52 根因修复] 0313 renderEntity 传绝对坐标，而调用点视图矩阵只含
            // 旋转+±0.1（EntityRenderer 无 -cam 平移腿，地形=逐 chunk 玩家相对平移，
            // 0316 起 renderEntities 才立 renderPosX/Y/Z 在 renderEntity 内减相机）
            // → 绝对实体被相机偏移甩出屏幕。修法=绘制段外套 glTranslatef(-cam)，
            // cam=原版第一参 Vec3D（getPlayerPosition=玩家 lerp，与原版同源），实体链零改动。
            stage = 3; // Vec3D 解析+相机读数段
            if (camVecCls == null) {
                camVecCls = camVec == null ? "NULL" : camVec.getClass().getName();
            }
            if (vecXF == null) {
                Class<?> vc = camVec.getClass();
                vecXF = vc.getField(T.vecXCF);
                vecYF = vc.getField(T.vecYCF);
                vecZF = vc.getField(T.vecZCF);
            }
            double camX = vecXF.getDouble(camVec);
            double camY = vecYF.getDouble(camVec);
            double camZ = vecZF.getDouble(camVec);
            stage = 4; // GL 矩阵段
            Class<?>[] ff3 = new Class<?>[]{Float.TYPE, Float.TYPE, Float.TYPE};
            glM("glPushMatrix");
            // [§52 0227 活测修] -cam 外套=世代形制条件腿：0313 批二实锤视图矩阵只含
            // 旋转+±0.1（必须包）；0227 EntityRenderer L369 已 glTranslatef(-cam)
            // 且 renderEntities@402 在其后（再包=双减甩出屏幕=恒不可见）——
            // renderCamWrap 逐版钉（0313=true，0227=不钉/包）。
            if (Boolean.TRUE.equals(T.renderCamWrap)) {
                glM("glTranslatef", ff3, new Object[]{Float.valueOf((float) -camX),
                        Float.valueOf((float) -camY), Float.valueOf((float) -camZ)});
            }
            // [§52 重写腿一] 0223 形：迭代源=EntityMap 网格（player 已镜像入格，
            // 入格腿见 ensurePlayerInGrid），门逐字= `entity != playerEntity ||
            // options.thirdPersonView`（0223 RenderGlobal L175-230 同形）——
            // total 天然含 player，废 REG 迭代+补画腿（REG 仍=生命周期/tick 权威）。
            boolean third = false;
            stage = 5; // 第三人称门段
            try {
                if (rgMcFld == null) {
                    rgMcFld = WorldOps.declaredField(renderGlobal.getClass(), T.rgMcF);
                    rgMcFld.setAccessible(true);
                }
                Object mc = rgMcFld.get(renderGlobal);
                if (mcOptFld == null) {
                    mcOptFld = WorldOps.declaredField(mc.getClass(), T.mcOptionsF);
                    mcOptFld.setAccessible(true);
                }
                Object opt = mcOptFld.get(mc);
                if (optTpFld == null) {
                    optTpFld = WorldOps.declaredField(opt.getClass(), T.optsThirdPersonF);
                    optTpFld.setAccessible(true);
                }
                third = optTpFld.getBoolean(opt);
            } catch (Throwable ig) {
                // 门字段缺位=不画 player（宁缺勿错画第一人称穿帮）
                optErr = "" + unwrap(ig);
            }
            thirdSeen = third;
            stage = 6; // 网格迭代绘制段
            java.util.List<Object>[] grid = gridOf(MCAHooks.capturedWorld);
            int total = 0;
            for (int ci = 0; ci < grid.length; ci++) {
                java.util.List<Object> cell = grid[ci];
                if (cell == null || cell.isEmpty()) {
                    continue;
                }
                total += cell.size();
                for (int ei = 0; ei < cell.size(); ei++) {
                    Object e = cell.get(ei);
                    if (e == pl && !third) {
                        continue; // 0223 门：第一人称不画自己
                    }
                    try {
                        if (!inView(camX, camY, camZ, frustrum, e)) {
                            continue;
                        }
                        rmRenderMth.invoke(rmSingleton, e, Float.valueOf(partialTick));
                        n++;
                    } catch (Throwable per) {
                        dropCount++;
                        Throwable c = unwrap(per);
                        lastDrop = e.getClass().getName() + " " + c;
                        if (dropCount <= 3) {
                            MCAHooks.log("ERA_RENDER_DROP#" + dropCount + " " + lastDrop);
                        }
                    }
                }
            }
            glM("glPopMatrix");
            stage = 7; // HUD 计数回写段
            // §52 活测勘定：原版网格语义=player 在世界即恒计 total（闸门只拦 drawn）——
            // 重写腿一后 player 已入格，total=网格计数天然含 player，无需补项。
            rgTotalFld.setInt(renderGlobal, total);
            rgDrawnFld.setInt(renderGlobal, n);
            renderPass++;
            stage = 8;
            // [§52 排查] 每 ~100 帧收一次 GL 错误（绘制链全通仍不可见的最后分辨手段）
            if (glErrMth == null && !glErrTried) {
                glErrTried = true;
                try {
                    Class<?> gl = Class.forName("org.lwjgl.opengl.GL11", false,
                            renderGlobal.getClass().getClassLoader());
                    glErrMth = gl.getMethod("glGetError");
                } catch (Throwable ig) {
                    // 无 GL11=不探针
                }
            }
            if (glErrMth != null && (frameProbe++ % 100) == 0) {
                lastGlErr = ((Integer) glErrMth.invoke(null)).intValue();
            }
        } catch (Throwable t) {
            // [§52 排查三] 废 once-only：每异常计数+末条（类名/消息/栈顶，cause 解包）。
            renderFailCount++;
            failStage = stage;
            Throwable c = unwrap(t);
            StackTraceElement[] st = c.getStackTrace();
            lastFail = "stg" + stage + " " + c + (st.length > 0 ? " @" + st[0] : "");
            if (renderFailCount <= 3 || (renderFailCount % 1200L) == 0) {
                MCAHooks.log("ERA_RENDER_FAIL#" + renderFailCount + " " + lastFail);
            }
        }
    }

    /** InvocationTargetException 解包（反射调用把原版异常包一层，栈顶须看真身）。 */
    static Throwable unwrap(Throwable t) {
        return t instanceof java.lang.reflect.InvocationTargetException
                && t.getCause() != null ? t.getCause() : t;
    }

    /** 底对齐 q 盒重建：(x∓w/2, y..y+h, z∓w/2)——构造器/moveEntity 约定。 */
    private static void syncBox(Object e) throws Exception {
        double x = ePosX.getDouble(e);
        double y = ePosY.getDouble(e);
        double z = ePosZ.getDouble(e);
        double hw = eWidth.getFloat(e) / 2.0;
        double h = eHeight.getFloat(e);
        Object q = eBox.get(e);
        if (q == null) {
            return; // 构造器未建盒=不动（moveEntity 首帧兜底）
        }
        bMinX.setDouble(q, x - hw);
        bMinY.setDouble(q, y);
        bMinZ.setDouble(q, z - hw);
        bMaxX.setDouble(q, x + hw);
        bMaxY.setDouble(q, y + h);
        bMaxZ.setDouble(q, z + hw);
    }

    /** 权威表只读视图（entitylist op / saveExport 实体腿消费）。 */
    public static List<Object> list(Object world) {
        java.util.ArrayList<Object> l = REG.get(world);
        return l == null ? java.util.Collections.<Object>emptyList() : l;
    }

    /** [§52 渲染缺口排查] 网格实况：EntityMap 身份/维度/非空格/入格总数+首件对账。 */
    @SuppressWarnings("unchecked")
    public static String gridStat(Object world) throws Exception {
        resolve(world);
        Object em = worldMapF.get(world);
        List<Object>[] grid = (List<Object>[]) emGridF.get(em);
        int w = emWidthF.getInt(em);
        int d = emDepthF.getInt(em);
        int h = emHeightF.getInt(em);
        int cells = 0;
        int ents = 0;
        for (int i = 0; i < grid.length; i++) {
            if (grid[i] != null && !grid[i].isEmpty()) {
                cells++;
                ents += grid[i].size();
            }
        }
        java.util.ArrayList<Object> l = REG.get(world);
        int n = l == null ? 0 : l.size();
        StringBuilder sb = new StringBuilder();
        sb.append(" em=").append(System.identityHashCode(em))
          .append(" world=").append(System.identityHashCode(world))
          .append(" ticks=").append(tickCount)
          .append(" tickMismatch=").append(tickMismatch)
          .append(" gridLen=").append(grid.length)
          .append(" dims=").append(w).append('x').append(h).append('x').append(d)
          .append(" nonempty=").append(cells).append(" ents=").append(ents)
          .append(" reg=").append(n);
        if (n > 0) {
            Object e = l.get(0);
            int idx = index(em, grid, e);
            sb.append(" first=").append(e.getClass().getName())
              .append("@").append(ePosX.getDouble(e)).append(',')
              .append(ePosY.getDouble(e)).append(',').append(ePosZ.getDouble(e))
              .append(" idx=").append(idx)
              .append(" inGrid=").append(grid[idx] != null && grid[idx].contains(e));
            if (rmLookupMth != null) {
                Object rnd = rmLookupMth.invoke(rmSingleton, e);
                sb.append(" renderer=").append(rnd == null ? "NULL" : rnd.getClass().getName());
            }
        }
        // [§52 排查] RenderGlobal 侧对账+诊断位（零实体也要可读=player 腿诊断，
        // 原嵌在 n>0 块内=reg=0 时 third/plRnd 全盲）。
        // player.an=client.d(MC).e=client.a.b(RG).b=World
        try {
                Object pl = WorldOps.worldPlayer(world);
                java.lang.reflect.Field an = WorldOps.declaredField(pl.getClass(), "an");
                an.setAccessible(true);
                Object mc = an.get(pl);
                Object rg = WorldOps.declaredField(mc.getClass(), "e").get(mc);
                Object rgWorld = WorldOps.declaredField(rg.getClass(), "b").get(rg);
                sb.append(" rg=").append(System.identityHashCode(rg))
                  .append(" rgWorld=").append(System.identityHashCode(rgWorld))
                  .append(" same=").append(rgWorld == world);
                if (rgWorld != null) {
                    Object rem = worldMapF.get(rgWorld);
                    List<Object>[] rgrid = (List<Object>[]) emGridF.get(rem);
                    int rc = 0;
                    int re = 0;
                    for (int i = 0; i < rgrid.length; i++) {
                        if (rgrid[i] != null && !rgrid[i].isEmpty()) {
                            rc++;
                            re += rgrid[i].size();
                        }
                    }
                    sb.append(" rgEm=").append(System.identityHashCode(rem))
                      .append(" rgEnts=").append(re).append(" rgCells=").append(rc);
                }
                sb.append(" glErr=").append(lastGlErr);
                sb.append(" renderPass=").append(renderPass);
                // [§52 排查三] 帧级异常现场暴露（阶段戳+末条+丢弃计数+camVec 真身）
                sb.append(" fail=").append(renderFailCount).append("@stg").append(failStage)
                  .append(" lastFail=").append(lastFail)
                  .append(" drop=").append(dropCount).append(" lastDrop=").append(lastDrop)
                  .append(" camCls=").append(camVecCls).append(" optErr=").append(optErr)
                  .append(" plGrid=").append(playerGridLive()).append('@').append(gridPlayerIdx)
          .append(" pickup=").append(pickupCount).append(" pickupErr=").append(pickupErr);
                sb.append(" eraCalls=").append(eraCalls)
                  .append(" eraGate2=").append(eraGate2)
                  .append(" gate2@rg=").append(lastRgId)
                  .append(",rgw=").append(lastRgWorldId)
                  .append(",cap=").append(lastCapId);
                sb.append(" third=").append(thirdSeen);
                try {
                    Object plr = WorldOps.worldPlayer(world);
                    if (rmLookupMth != null && plr != null) {
                        Object pr = rmLookupMth.invoke(rmSingleton, plr);
                        sb.append(" plRnd=").append(pr == null ? "NULL" : pr.getClass().getName());
                    }
                } catch (Throwable pe) {
                    sb.append(" plRnd=ERR ").append(pe);
                }
            } catch (Throwable t) {
                sb.append(" rgErr=").append(t);
            }
        return sb.toString();
    }

    /**
     * tick 腿（MCAHooks.onTick 每帧调用，游戏线程）：onUpdate→isDead 摘除→跨界搬格。
     * 单实体 onUpdate 炸=摘除该件（宁弃不崩全链），首炸记日志。
     */
    public static void tick(Object world) {
        tickCount++;
        if (T.entityMapClassG == null) {
            // [§52 修复批四·0316] 原生世代=只排起爆收件箱（实体 tick/渲染=原生腿，
            // 本腿 World.a()V ENTRY 挂点=原生列循环外，spawn/摘除安全）。
            ReimplQueues.drainBoomNative(world);
            return;
        }
        java.util.ArrayList<Object> l = REG.get(world);
        try {
            resolve(world);
            Object em = worldMapF.get(world);
            List<Object>[] grid = (List<Object>[]) emGridF.get(em);
            // [§52 重写腿一] player 跟格（入格由 renderEra 完成，本腿只搬跨界）。
            Object gp = gridPlayer;
            if (gp != null) {
                int idx = index(em, grid, gp);
                if (idx != gridPlayerIdx) {
                    if (gridPlayerIdx >= 0 && grid[gridPlayerIdx] != null) {
                        grid[gridPlayerIdx].remove(gp);
                    }
                    grid[idx].add(gp);
                    gridPlayerIdx = idx;
                }
            }
            if (l == null || l.isEmpty()) {
                return;
            }
            java.util.ArrayList<double[]> booms = null;
            Iterator<Object> it = l.iterator();
            while (it.hasNext()) {
                Object e = it.next();
                int old = index(em, grid, e);
                // §52 修复批：原驱动腿被剥（实体案 §1.4）——Entity.a_ 只更 d/e/f prevPos，
                // A/B/C=lastTickPos 无人维护=doRender lerp 拖向原点=不可见。tick 前手置。
                eLastX.setDouble(e, ePosX.getDouble(e));
                eLastY.setDouble(e, ePosY.getDouble(e));
                eLastZ.setDouble(e, ePosZ.getDouble(e));
                boolean dead;
                try {
                    eOnUpdate.invoke(e);
                    // §52 修复批二腿勘定：q 由 a_()→e()V→moveEntity(c(DDD)V) 自维护
                    // （物理腿在场实锤）；agent 裸调 a(DDD)V 重建=每 tick 腐蚀 q 下沉
                    // （活测复现：穿地摔死）——本腿撤，槽位仅存档备查。
                    dead = eIsDead.getBoolean(e);
                } catch (Throwable t) {
                    MCAHooks.log("ERA_ENT_TICK_DROP " + e.getClass().getName() + " " + t);
                    dead = true;
                }
                if (dead) {
                    // [苦力怕 explode 接线 0320 L44] 0320 原形=引信尽时
                    // createExplosion(this,posX,posY,posZ,3.0F)+setEntityDead；0313 无
                    // 该法=起爆只消失（era 缺口，用户判"动画触发后消失属正常"=接线后
                    // 消失仍正常）。死因分流：引信死 ⇔ timeSinceIgnited≥fuseDuration；
                    // 被攻击死（tsi<fuse）=不爆（原生只接引信腿）。
                    // [CME 修 2026-12-05 活测实锤] 循环内直调 explode→blockDrop→register
                    // 增改本迭代 ArrayList=ConcurrentModificationException 中止循环=
                    // 尸体滞留每 tick 重炸（大坑 bug）——起爆位先记账，循环后执行。
                    if (creeperTsiFld != null && creeperCls != null
                            && creeperCls.isInstance(e)) {
                        try {
                            if (creeperTsiFld.getInt(e) >= creeperFuseFld.getInt(e)) {
                                if (booms == null) {
                                    booms = new java.util.ArrayList<double[]>();
                                }
                                booms.add(new double[]{ePosX.getDouble(e),
                                        ePosY.getDouble(e), ePosZ.getDouble(e)});
                            }
                        } catch (Throwable t2) {
                            MCAHooks.log("ERA_CREEPER_BOOM_FAIL " + t2);
                        }
                    }
                    it.remove();
                    grid[old].remove(e);
                    continue;
                }
                int nw = index(em, grid, e);
                if (nw != old) {
                    grid[old].remove(e);
                    grid[nw].add(e);
                }
            }
            // [CME 修] 循环外执行起爆：register 增件不再触碰已终局迭代器。
            if (booms != null) {
                for (double[] b : booms) {
                    try {
                        ReimplExplosion.explode(world, (int) Math.floor(b[0]), (int) Math.floor(b[1]),
                                (int) Math.floor(b[2]), 3);
                    } catch (Throwable t3) {
                        MCAHooks.log("ERA_CREEPER_BOOM_FAIL " + t3);
                    }
                }
            }
            // [§52 修复批四·箭孤儿入世腿] 骷髅/玩家弓 new EntityArrow 后从不入世界
            // （era 承重柱摘除同病，PLAYER_DROP 案判）——ctor EXIT 注入先收 pending，
            // tick 循环外统一入轨（循环内 register=苦力怕同款 CME 坑，勿直注）。
            ReimplQueues.drainArrows(world);
        } catch (Throwable t) {
            MCAHooks.log("ERA_ENT_TICK_ERROR " + t);
        }
    }


    // ---- [§52 修复批三] 四缺口腿：拾取 / 破坏掉落 / era 爆炸 ----





}

