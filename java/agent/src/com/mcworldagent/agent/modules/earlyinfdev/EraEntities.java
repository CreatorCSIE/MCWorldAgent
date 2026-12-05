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
public final class EraEntities {

    private EraEntities() {
    }

    private static final VersionTable T = VersionRegistry.current();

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
        ARROW_PENDING.clear();
        BOOM_PENDING.clear();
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
    private static volatile boolean resolved;
    private static Field worldMapF;      // World.entityMap
    private static Field emWidthF, emDepthF, emHeightF, emGridF;
    private static Field ePosX, ePosY, ePosZ, eIsDead, eTexture;
    private static Field eBox, bMinX, bMinY, bMinZ, bMaxX, bMaxY, bMaxZ, eWidth, eHeight;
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
    private static final Map<Object, Object[]> PICKFX =
            new java.util.IdentityHashMap<Object, Object[]>();
    private static Method eOnUpdate, eSetSize;
    private static Method emQueryM; // EntityMap.a(Entity,AABB)List（[§52 放置腿] 占用查询，箭/准星同源活腿）
    // [§52 修复批三·四缺口腿] 掉落/拾取/爆炸/苦力怕槽（两版 tiny 同形实锤，
    // 判决注释见 VersionTable 新字段区；null 槽=本面不承载逐槽跳过不连坐）。
    private static Field worldRandFld, epInventoryFld, invMainFld, eiItemFld, eiDelayFld,
            creeperFuseFld, isIdFld, isCountFld, isDmgFld, isAnimFld;
    private static Field creeperTsiFld;
    private static Class<?> creeperCls;
    private static Method isGetItemMth, itemLimitMth, worldSoundMth;
    private static Field eYawFld, ePitchFld, eMotXFld, eMotYFld, eMotZFld;
    private static Method worldParticleMth, eraSetBlockMth, blockQtyMth, blockIdMth;
    private static Method worldSoundPosMth, worldMetaGetMth, rayTraceMth, entAttackMth;
    private static Field blockResistFld;
    private static Object[] blocksArr;
    private static java.lang.reflect.Constructor<?> vecCtor;
    private static Class<?> itemEntityCls;
    private static java.lang.reflect.Constructor<?> eiCtor, isCtor;
    // [§52 修复批三·0316 接入] 原生世代两腿：入世=spawnEntityInWorld、目标源=loadedEntityList。
    private static Method spawnEntM, entListM;

    private static void resolve(Object world) throws Exception {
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

    private static Method placeGetBlockM; // World.getBlockId（放置腿专用槽，0227 不碰 §L-43 判决）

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

    /** [§52 放置腿] 0223 checkIfAABBIsClear 形：网格查询空=可放。player 已入镜像格
     *  （重写腿一）=站自己位置被拒；box null=非碰撞块（原版查询腿同语义）。 */
    static boolean gridClear(Object world, Object box) throws Exception {
        resolve(world);
        if (emQueryM == null) {
            throw new WorldOps.UnsupportedOp("emQueryM not pinned for " + T.versionId);
        }
        Object em = worldMapF.get(world);
        List<?> l = (List<?>) emQueryM.invoke(em, null, box);
        return l.isEmpty();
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
                EraEntities.class.getClassLoader());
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
    private static Throwable unwrap(Throwable t) {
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
            if (!BOOM_PENDING.isEmpty()) {
                try {
                    resolve(world);
                    for (Object c : BOOM_PENDING) {
                        try {
                            MCAHooks.log("ERA_CREEPER_BOOM_0316 " + explode(world,
                                    (int) Math.floor(ePosX.getDouble(c)),
                                    (int) Math.floor(ePosY.getDouble(c)),
                                    (int) Math.floor(ePosZ.getDouble(c)), 3));
                        } catch (Throwable t2) {
                            MCAHooks.log("ERA_CREEPER_BOOM_FAIL " + unwrap(t2));
                        }
                    }
                } catch (Throwable t3) {
                    MCAHooks.log("ERA_BOOM_DRAIN_FAIL " + t3);
                }
                BOOM_PENDING.clear();
            }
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
                        explode(world, (int) Math.floor(b[0]), (int) Math.floor(b[1]),
                                (int) Math.floor(b[2]), 3);
                    } catch (Throwable t3) {
                        MCAHooks.log("ERA_CREEPER_BOOM_FAIL " + t3);
                    }
                }
            }
            // [§52 修复批四·箭孤儿入世腿] 骷髅/玩家弓 new EntityArrow 后从不入世界
            // （era 承重柱摘除同病，PLAYER_DROP 案判）——ctor EXIT 注入先收 pending，
            // tick 循环外统一入轨（循环内 register=苦力怕同款 CME 坑，勿直注）。
            if (!ARROW_PENDING.isEmpty()) {
                for (Object a : ARROW_PENDING) {
                    try {
                        register(world, a);
                    } catch (Throwable t4) {
                        MCAHooks.log("ERA_ARROW_ADD_FAIL " + unwrap(t4));
                    }
                }
                ARROW_PENDING.clear();
            }
        } catch (Throwable t) {
            MCAHooks.log("ERA_ENT_TICK_ERROR " + t);
        }
    }

    // [§52 修复批四] EntityArrow (World,EntityLiving) 构造 EXIT 注入收件箱（游戏线程单
    // 线程=无需并发容器；tick 尾统一入轨）。
    private static final java.util.ArrayList<Object> ARROW_PENDING =
            new java.util.ArrayList<Object>();

    /** Transformers.ERA_ARROW_ADD 注入体：箭孤儿件收账（下 tick 入双轨）。 */
    public static void onArrowBorn(Object arrow) {
        try {
            if (MCAHooks.capturedWorld == null || !active()) {
                return;
            }
            ARROW_PENDING.add(arrow);
        } catch (Throwable t) {
            MCAHooks.log("ERA_ARROW_ADD_FAIL " + unwrap(t));
        }
    }

    // [§52 修复批四·0316 苦力怕腿] 原生世代起爆收件箱：0316 EntityCreeper.attackEntity
    // 引信尽=setEntityDead 孤儿（createExplosion 0320 才有，树实锤）——EXIT 注入收死件，
    // World.a()V tick 外排空走 0320 移植爆炸（原生列 index 循环内 spawn=同 tick 追尾+
    // 迭代扰动，一律下 tick 头排空=苦力怕 booms 同形制）。
    private static final java.util.ArrayList<Object> BOOM_PENDING =
            new java.util.ArrayList<Object>();

    /** Transformers.ERA_CREEPER_BOOM 注入体（0316 钉钩；era 双轨版走 tick booms 不重复）。 */
    public static void onCreeperBoom(Object creeper) {
        try {
            if (MCAHooks.capturedWorld == null || active()) {
                return; // 非本面/双轨版=不动
            }
            if (!resolved) {
                resolve(MCAHooks.capturedWorld);
            }
            if (creeperFuseFld == null || creeperTsiFld == null) {
                return; // 引信槽未钉=本面不承载
            }
            if (Boolean.TRUE.equals(eIsDead.get(creeper))
                    && creeperTsiFld.getInt(creeper) >= creeperFuseFld.getInt(creeper)) {
                BOOM_PENDING.add(creeper);
            }
        } catch (Throwable t) {
            MCAHooks.log("ERA_CREEPER_BOOM_FAIL " + unwrap(t));
        }
    }

    // ---- [§52 修复批三] 四缺口腿：拾取 / 破坏掉落 / era 爆炸 ----

    /** [§52 修复批三·拾取腿] EntityItem.a_() EXIT 注入体（Transformers.ERA_ITEM_PICKUP）：
     *  物品自身 tick 尾做玩家盒碰撞——形制=0327+/beta 原生腿（item.boundingBox
     *  .expand(1,1,1) ∩ player.boundingBox；坑底物品贴边可拾，修脚点距离阈值
     *  漏拾回归=用户活报"同方块多次破坏捡不起"）。delay 已由本体首段自减。
     *  命中→同类合并（64 上限，era ItemStack 无 maxStackSize 面=全局 64）
     *  →空槽整件→全收=isDead（tick 摘除腿收尾）。背包满=留件不炸。 */
    public static void onItemTick(Object e) {
        try {
        if (T.invF == null || T.invMainF == null || eiDelayFld == null
                || Boolean.TRUE.equals(eIsDead.get(e))) {
            return; // 槽缺位=本面不承载；已死=不重复收
        }
        // [0316 幽灵吸段] 已在吸相位：t=1,2 覆写 pos=(t/3)² 缓入（FX renderParticle
        // 同采样点），t=3 收=死亡（原生 aa==ab 即 setEntityDead，末帧可见位=4/9）。
        Object[] fx = PICKFX.get(e);
        if (fx != null) {
            int t = ((Integer) fx[3]).intValue() + 1;
            Object pl2 = t >= 3 ? null : WorldOps.worldPlayer(MCAHooks.capturedWorld);
            if (t >= 3 || pl2 == null) {
                PICKFX.remove(e);
                eIsDead.setBoolean(e, Boolean.TRUE);
                return;
            }
            double k = (double) t * t / 9.0;
            double ax = ((Double) fx[0]).doubleValue();
            double ay = ((Double) fx[1]).doubleValue();
            double az = ((Double) fx[2]).doubleValue();
            ePosX.setDouble(e, Double.valueOf(ax + (ePosX.getDouble(pl2) - ax) * k));
            ePosY.setDouble(e, Double.valueOf(
                    ay + (ePosY.getDouble(pl2) - 0.5 - ay) * k));
            ePosZ.setDouble(e, Double.valueOf(az + (ePosZ.getDouble(pl2) - az) * k));
            fx[3] = Integer.valueOf(t);
            return;
        }
        if (eiDelayFld.getInt(e) > 0) {
            return;
        }
        Object pl = WorldOps.worldPlayer(MCAHooks.capturedWorld);
        if (pl == null) {
            return;
        }
        Object ib = eBox.get(e);
        Object pb = eBox.get(pl);
        if (ib == null || pb == null) {
            return;
        }
        // [0316 原生派发形制] EntityPlayer.onUpdate L88：玩家盒 expand(1,0,1)∩实体盒
        // →onCollideWithPlayer——y 不扩=坑底物品须踩进坑里才拾（原生手感）。
        // 此前自创吸入段（0.22/tick 覆写动量）系手搓，用户活测判"不像 MC"——撤。
        if (bMaxX.getDouble(ib) < bMinX.getDouble(pb) - 1.0
                || bMinX.getDouble(ib) > bMaxX.getDouble(pb) + 1.0
                || bMaxY.getDouble(ib) < bMinY.getDouble(pb)
                || bMinY.getDouble(ib) > bMaxY.getDouble(pb)
                || bMaxZ.getDouble(ib) < bMinZ.getDouble(pb) - 1.0
                || bMinZ.getDouble(ib) > bMaxZ.getDouble(pb) + 1.0) {
            return;
        }
        if (epInventoryFld == null) {
            // 运行件类爬链（EntityPlayerSP→EntityPlayer 声明腿）
            epInventoryFld = WorldOps.declaredField(pl.getClass(), T.invF);
            invMainFld = WorldOps.declaredField(epInventoryFld.getType(), T.invMainF);
        }
        Object stack = eiItemFld.get(e);
        if (stack == null) {
            eIsDead.setBoolean(e, Boolean.TRUE);
            return;
        }
        // [0316 原生入包腿] InventoryPlayer.a(ItemStack)Z 逐型制移植（0313 无此法=
        // 时代缺件；0316 L59-127 实锤）：dmg==0 才并堆，上限=min(getItemStackLimit,64)
        // -现量；并后余量走空槽整件；成事槽 animationsToGo=5（=era 拾取动画正主：
        // 槽位弹跳）；背包满=留件返回 false。
        Object[] main = (Object[]) invMainFld.get(epInventoryFld.get(pl));
        int dmg = isDmgFld.getInt(stack);
        int cnt = isCountFld.getInt(stack);
        if (dmg == 0) {
            int id = isIdFld.getInt(stack);
            for (int i = 0; i < main.length && cnt > 0; i++) {
                Object s = main[i];
                if (s == null || isIdFld.getInt(s) != id) {
                    continue;
                }
                int limit = ((Integer) itemLimitMth.invoke(isGetItemMth.invoke(s)))
                        .intValue();
                int room = limit - isCountFld.getInt(s);
                if (room > 64 - isCountFld.getInt(s)) {
                    room = 64 - isCountFld.getInt(s);
                }
                if (room <= 0) {
                    continue;
                }
                int take = room < cnt ? room : cnt;
                isCountFld.setInt(s, Integer.valueOf(isCountFld.getInt(s) + take));
                isAnimFld.setInt(s, Integer.valueOf(5));
                cnt -= take;
            }
        }
        if (cnt > 0) {
            for (int i = 0; i < main.length; i++) {
                if (main[i] == null) {
                    main[i] = stack;
                    isAnimFld.setInt(stack, Integer.valueOf(5));
                    cnt = 0;
                    break;
                }
            }
        }
        if (cnt == 0) {
            // [0316 L157] "random.pop" 0.2F，(rand-rand)*0.7+1 ×2=随机变调
            java.util.Random rnd = (java.util.Random) worldRandFld.get(MCAHooks.capturedWorld);
            worldSoundMth.invoke(MCAHooks.capturedWorld, e, "random.pop",
                    Float.valueOf(0.2F),
                    Float.valueOf(((rnd.nextFloat() - rnd.nextFloat()) * 0.7F + 1.0F) * 2.0F));
            // 拾取成事≠瞬死：入 3-tick 幽灵吸相位（0316 EntityPickupFX 形制——
            // 原生=粒子系再渲染已死实体；本移植=实体自持 item 续画，pos 走同数学）。
            PICKFX.put(e, new Object[]{
                    Double.valueOf(ePosX.getDouble(e)),
                    Double.valueOf(ePosY.getDouble(e)),
                    Double.valueOf(ePosZ.getDouble(e)),
                    Integer.valueOf(0)});
            pickupCount++;
        }
        } catch (Throwable t) {
            if (pickupErr == null) {
                pickupErr = "" + unwrap(t);
            }
        }
    }

    /** 破坏掉落注入体（Transformers.ReplaceMV BLOCK_DROP）：原体型制逐字复刻
     *  （0313 树 Block L246-264：quantityDropped→rand≤1 门→idDropped→偏移 0.15..0.85
     *  →delay=10）+ 补 era 缺的入世界腿=register 双轨。调用点 sendBlockRemoved 先删块
     *  =出生点空腔，物理自落贴地。失败静默响亮日志（不炸挖掘链）。 */
    public static void blockDrop(Object block, Object world, int x, int y, int z, int meta) {
        blockDropCore(block, world, x, y, z, meta, 1.0F);
    }

    /** [0320 dropBlockAsItemWithChance 形制] chance 门=爆炸 0.3F/挖掘 1.0F。
     *  返回=成事入世件数（explode dropped 计数源，双轨/原生两式同语义）。 */
    private static int blockDropCore(Object block, Object world, int x, int y, int z,
            int meta, float chance) {
        int count = 0;
        try {
            resolve(world);
            if (blockQtyMth == null || eiCtor == null) {
                return 0; // 槽缺位=本面不承载（非 era 版本恒不触发=钩未织）
            }
            java.util.Random rnd = (java.util.Random) worldRandFld.get(world);
            int n = ((Integer) blockQtyMth.invoke(block, rnd)).intValue();
            for (int i = 0; i < n; i++) {
                if (rnd.nextFloat() <= chance) {
                    int id = ((Integer) blockIdMth.invoke(block, Integer.valueOf(meta), rnd))
                            .intValue();
                    if (id > 0) {
                        float f10 = rnd.nextFloat() * 0.7F + 0.15F;
                        float f11 = rnd.nextFloat() * 0.7F + 0.15F;
                        float f12 = rnd.nextFloat() * 0.7F + 0.15F;
                        Object stack = isCtor.newInstance(Integer.valueOf(id), Integer.valueOf(1));
                        Object ent = eiCtor.newInstance(world,
                                Double.valueOf(x + f10), Double.valueOf(y + f11),
                                Double.valueOf(z + f12), stack);
                        eiDelayFld.setInt(ent, Integer.valueOf(10));
                        intoWorld(world, ent);
                        count++;
                    }
                }
            }
        } catch (Throwable t) {
            MCAHooks.log("ERA_BLOCK_DROP_FAIL " + unwrap(t));
        }
        return count;
    }

    /** [§52 修复批三·0316 接入] 入世分派：era=双轨 register（REG+网格镜像），
     *  原生世代（无 EntityMap）=spawnEntityInWorld（入列即活，主循环自 tick/渲染）。 */
    private static void intoWorld(Object world, Object e) throws Exception {
        if (worldMapF != null) {
            register(world, e);
        } else {
            spawnEntM.invoke(world, e);
        }
    }

    /** era 爆炸（WorldOps.explode 分派，0227/0313 无 createExplosion=agent 复刻）：
     *  [§52 修复批三·爆炸腿 v2=0320 移植] 0320 World.createExplosion(Entity,DDDF)V
     *  全算法（树 L588-716 实锤，0313 无该方法=agent 复刻）：16³ 壳层射线采样×
     *  方块抗性衰减（Block.resistance/5.0F，0320 公式）→ HashSet 命中位；
     *  REG+player 伤害（(1-t)×getBlockDensity 射线密度→attackEntityFrom+击退）；
     *  逆序逐位 "explode"中点+"smoke"点粒子（0.5/(d/p+0.1)×(rand²+0.3) 速度）+
     *  30% 掉落（0320 dropBlockAsItemWithChance 门）+ setBlock 0。
     *  ChunkPosition 类 0313 缺=long 打包替代；onBlockDestroyedByExplosion 缺=TNT
     *  链爆无（era 现状）。0227 无 playSoundEffect/metadata=槽 null 门控降级。
     *  y 门=writeYMax 光照冻结（L-42）+y≥1 保底。 */
    public static String explode(Object world, int x, int y, int z, int size) throws Exception {
        resolve(world);
        if (worldParticleMth == null || eraSetBlockMth == null) {
            throw new WorldOps.UnsupportedOp("era-explode face absent for " + T.versionId);
        }
        if (placeGetBlockM == null) {
            placeGetBlockM = world.getClass().getMethod(T.placeGetBlockIdM,
                    int.class, int.class, int.class);
        }
        java.util.Random rnd = (java.util.Random) worldRandFld.get(world);
        double cx = x + 0.5;
        double cy = y + 0.5;
        double cz = z + 0.5;
        float power = size < 1 ? 1.0F : (float) size;
        int yMax = T.writeYMax == null ? Integer.MAX_VALUE : T.writeYMax.intValue();
        // 1) 声（0320 L596；0227 无定址声=退 player 锚 playSoundAtEntity）
        float pitch = (1.0F + (rnd.nextFloat() - rnd.nextFloat()) * 0.2F) * 0.7F;
        if (worldSoundPosMth != null) {
            worldSoundPosMth.invoke(world, Double.valueOf(cx), Double.valueOf(cy),
                    Double.valueOf(cz), "random.explode", Float.valueOf(4.0F),
                    Float.valueOf(pitch));
        } else {
            Object pl0 = WorldOps.worldPlayer(world);
            if (pl0 != null && worldSoundMth != null) {
                worldSoundMth.invoke(world, pl0, "random.explode", Float.valueOf(4.0F),
                        Float.valueOf(pitch));
            }
        }
        // 2) 射线采样（0320 L605-640：16³ 壳层 98 向，步进 0.3，抗性衰减）
        java.util.HashSet<Long> hit = new java.util.HashSet<Long>();
        for (int i = 0; i < 16; i++) {
            for (int j = 0; j < 16; j++) {
                for (int k = 0; k < 16; k++) {
                    if (i != 0 && i != 15 && j != 0 && j != 15 && k != 0 && k != 15) {
                        continue;
                    }
                    double vx = i / 15.0 * 2.0 - 1.0;
                    double vy = j / 15.0 * 2.0 - 1.0;
                    double vz = k / 15.0 * 2.0 - 1.0;
                    double vn = Math.sqrt(vx * vx + vy * vy + vz * vz);
                    vx /= vn;
                    vy /= vn;
                    vz /= vn;
                    float f31 = power * (0.7F + rnd.nextFloat() * 0.6F);
                    double sx = cx;
                    double sy = cy;
                    double sz = cz;
                    while (f31 > 0.0F) {
                        int bx = (int) sx;
                        int by = (int) sy;
                        int bz = (int) sz;
                        int bid = ((Integer) placeGetBlockM.invoke(world, Integer.valueOf(bx),
                                Integer.valueOf(by), Integer.valueOf(bz))).intValue();
                        if (bid > 0) {
                            float resist = 0.1F;
                            if (blocksArr != null && bid < blocksArr.length
                                    && blocksArr[bid] != null && blockResistFld != null) {
                                resist = blockResistFld.getFloat(blocksArr[bid]) / 5.0F;
                            }
                            f31 -= (resist + 0.3F) * 0.3F;
                        }
                        if (f31 > 0.0F) {
                            hit.add(Long.valueOf(packPos(bx, by, bz)));
                        }
                        sx += vx * 0.3;
                        sy += vy * 0.3;
                        sz += vz * 0.3;
                        // [0320 L620 循环头] f31 每步无条件 -=0.225（=0.75×0.3 基础衰减，
                        // 抗性减是叠加项）——漏移植=空气射线死循环（活测泵卡实锤）。
                        f31 -= 0.22500001F;
                    }
                }
            }
        }
        // 3) 实体伤害+击退（0320 L642-677：范围=2×power 盒；密度=射线透射率；
        //    伤=(d²+d)/2×8×power+1。目标源=REG+player——0313 World 无
        //    getCollidingEntities 腿=实体全在 agent 权威表，等价覆盖。
        //    [0316 接入] 无 EntityMap 世代=目标源改 loadedEntityList（原生列已含
        //    player，contains 去重防双伤）；快照复制防原生循环并发摘除 CME。）
        double p2 = power * 2.0;
        java.util.ArrayList<Object> targets = new java.util.ArrayList<Object>();
        if (worldMapF != null) {
            targets.addAll(list(world));
        } else if (entListM != null) {
            Object nl = entListM.invoke(world);
            if (nl instanceof java.util.List) {
                targets.addAll((java.util.List<?>) nl);
            }
        }
        Object pl = WorldOps.worldPlayer(world);
        if (pl != null && entAttackMth != null && !targets.contains(pl)) {
            targets.add(pl);
        }
        int hurt = 0;
        if (entAttackMth != null) {
            for (Object e : targets) {
                double dx = ePosX.getDouble(e) - cx;
                double dy = ePosY.getDouble(e) - cy;
                double dz = ePosZ.getDouble(e) - cz;
                double d = Math.sqrt(dx * dx + dy * dy + dz * dz);
                double t = d / p2;
                if (t > 1.0 || d < 1.0E-4) {
                    continue;
                }
                double dens = blockDensity(world, cx, cy, cz, e);
                double d65 = (1.0 - t) * dens;
                int dmg = (int) ((d65 * d65 + d65) / 2.0 * 8.0 * power + 1.0);
                if (dmg > 0 && Boolean.TRUE.equals(entAttackMth.invoke(e, null,
                        Integer.valueOf(dmg)))) {
                    hurt++;
                }
                eMotXFld.setDouble(e, Double.valueOf(eMotXFld.getDouble(e) + dx / d * d65));
                eMotYFld.setDouble(e, Double.valueOf(eMotYFld.getDouble(e) + dy / d * d65));
                eMotZFld.setDouble(e, Double.valueOf(eMotZFld.getDouble(e) + dz / d * d65));
            }
        }
        // 4) 粒子+清块+30% 掉落（0320 L679-714 逆序）
        java.util.ArrayList<Long> ordered = new java.util.ArrayList<Long>(hit);
        int removed = 0;
        int dropped = 0;
        for (int i = ordered.size() - 1; i >= 0; i--) {
            long p = ordered.get(i).longValue();
            int bx = unpackX(p);
            int by = unpackY(p);
            int bz = unpackZ(p);
            if (by < 1 || by > yMax) {
                continue;
            }
            double d36 = bx + rnd.nextFloat();
            double d38 = by + rnd.nextFloat();
            double d82 = bz + rnd.nextFloat();
            double ux = d36 - cx;
            double uy = d38 - cy;
            double uz = d82 - cz;
            double un = Math.sqrt(ux * ux + uy * uy + uz * uz);
            ux /= un;
            uy /= un;
            uz /= un;
            double d50 = 0.5 / (un / p2 + 0.1) * (rnd.nextFloat() * rnd.nextFloat() + 0.3);
            ux *= d50;
            uy *= d50;
            uz *= d50;
            worldParticleMth.invoke(world, "explode",
                    Double.valueOf((d36 + cx) / 2.0), Double.valueOf((d38 + cy) / 2.0),
                    Double.valueOf((d82 + cz) / 2.0),
                    Double.valueOf(ux), Double.valueOf(uy), Double.valueOf(uz));
            worldParticleMth.invoke(world, "smoke",
                    Double.valueOf(d36), Double.valueOf(d38), Double.valueOf(d82),
                    Double.valueOf(ux), Double.valueOf(uy), Double.valueOf(uz));
            int id = ((Integer) placeGetBlockM.invoke(world, Integer.valueOf(bx),
                    Integer.valueOf(by), Integer.valueOf(bz))).intValue();
            if (id > 0) {
                int meta = worldMetaGetMth == null ? 0
                        : ((Integer) worldMetaGetMth.invoke(world, Integer.valueOf(bx),
                                Integer.valueOf(by), Integer.valueOf(bz))).intValue();
                if (blocksArr != null && id < blocksArr.length && blocksArr[id] != null) {
                    dropped += blockDropCore(blocksArr[id], world, bx, by, bz, meta, 0.3F);
                }
                if (Boolean.TRUE.equals(eraSetBlockMth.invoke(world, Integer.valueOf(bx),
                        Integer.valueOf(by), Integer.valueOf(bz), Integer.valueOf(0)))) {
                    removed++;
                }
            }
        }
        return "exploded (0320-port) at " + x + "," + y + "," + z + " power=" + power
                + " removed=" + removed + " dropped=" + dropped + " hurt=" + hurt;
    }

    private static long packPos(int x, int y, int z) {
        return ((long) (x + 2048) << 24) | ((long) (y + 2048) << 12) | (long) (z + 2048);
    }

    private static int unpackX(long p) {
        return (int) (p >> 24) - 2048;
    }

    private static int unpackY(long p) {
        return (int) (p >> 12 & 4095L) - 2048;
    }

    private static int unpackZ(long p) {
        return (int) (p & 4095L) - 2048;
    }

    /** [0320 getBlockDensity L718-740] 实体盒网格采样→中心 rayTraceBlocks 透射率。 */
    private static double blockDensity(Object world, double cx, double cy, double cz,
            Object e) throws Exception {
        if (rayTraceMth == null || vecCtor == null) {
            return 1.0; // 无射线腿=全透射（0227 兜底）
        }
        Object box = eBox.get(e);
        if (box == null) {
            return 1.0;
        }
        double mnx = bMinX.getDouble(box);
        double mny = bMinY.getDouble(box);
        double mnz = bMinZ.getDouble(box);
        double d3 = 1.0 / ((bMaxX.getDouble(box) - mnx) * 2.0 + 1.0);
        double d5 = 1.0 / ((bMaxY.getDouble(box) - mny) * 2.0 + 1.0);
        double d7 = 1.0 / ((bMaxZ.getDouble(box) - mnz) * 2.0 + 1.0);
        int ok = 0;
        int tot = 0;
        Object center = vecCtor.newInstance(Double.valueOf(cx), Double.valueOf(cy),
                Double.valueOf(cz));
        for (float f11 = 0.0F; f11 <= 1.0F; f11 = (float) ((double) f11 + d3)) {
            for (float f12 = 0.0F; f12 <= 1.0F; f12 = (float) ((double) f12 + d5)) {
                for (float f13 = 0.0F; f13 <= 1.0F; f13 = (float) ((double) f13 + d7)) {
                    Object v = vecCtor.newInstance(
                            Double.valueOf(mnx + (bMaxX.getDouble(box) - mnx) * f11),
                            Double.valueOf(mny + (bMaxY.getDouble(box) - mny) * f12),
                            Double.valueOf(mnz + (bMaxZ.getDouble(box) - mnz) * f13));
                    if (rayTraceMth.invoke(world, v, center) == null) {
                        ok++;
                    }
                    tot++;
                }
            }
        }
        return tot == 0 ? 1.0 : (double) ok / (double) tot;
    }

    /** [§52 Q 丢弃腿] EntityPlayer.dropPlayerItemWithRandomChoice REPLACE 注入体：
     *  原体型制逐字复刻（0313 树 L116-129：EntityItem@posY-0.3、delay=40、抛掷动量
     *  =朝向三角算+世界 rand 抖；z2 随机位原版体未消费=忽略）+ 补入世界腿=register
     *  双轨。Q 键（Minecraft L710 decrStackSize 单件）与 GuiContainer 拖出丢弃
     *  （dropPlayerItem→本 final 法）全汇此点=单刀全覆盖。 */
    public static void playerDrop(Object ep, Object stack, boolean z) {
        try {
            if (stack == null) {
                return;
            }
            Object world = MCAHooks.capturedWorld;
            if (world == null) {
                return;
            }
            resolve(world);
            if (eiCtor == null) {
                return;
            }
            Object ent = eiCtor.newInstance(world,
                    Double.valueOf(ePosX.getDouble(ep)),
                    Double.valueOf(ePosY.getDouble(ep) - 0.3),
                    Double.valueOf(ePosZ.getDouble(ep)), stack);
            eiDelayFld.setInt(ent, Integer.valueOf(40));
            java.util.Random rnd = (java.util.Random) worldRandFld.get(world);
            double yawRad = eYawFld.getFloat(ep) * Math.PI / 180.0;
            double pitchRad = ePitchFld.getFloat(ep) * Math.PI / 180.0;
            double mx = -Math.sin(yawRad) * Math.cos(pitchRad) * 0.3;
            double my = -Math.sin(pitchRad) * 0.3 + 0.1;
            double mz = Math.cos(yawRad) * Math.cos(pitchRad) * 0.3;
            float f3 = rnd.nextFloat() * (float) Math.PI * 2.0F;
            float f5 = 0.02F * rnd.nextFloat();
            mx += Math.cos(f3) * f5;
            my += (rnd.nextFloat() - rnd.nextFloat()) * 0.1F;
            mz += Math.sin(f3) * f5;
            eMotXFld.setDouble(ent, Double.valueOf(mx));
            eMotYFld.setDouble(ent, Double.valueOf(my));
            eMotZFld.setDouble(ent, Double.valueOf(mz));
            register(world, ent);
        } catch (Throwable t) {
            MCAHooks.log("ERA_PLAYER_DROP_FAIL " + unwrap(t));
        }
    }

    // ---- spawn 面手置（账本 §52，判决=复活件构造器四指令壳，叶类体内置值全失） ----

    /** kind→/mob/*.png（0227/0313 jar 资源清单实锤；giant 不覆写——0313 树
     *  EntityGiantZombie 体空+RenderGiantZombie 无 getTexture 覆写=原生吃
     *  EntityLiving 默认 /char.png，zombie 皮系臆造，2026-12-05 用户核对判决）。 */
    private static final Map<String, String> TEXTURES = new HashMap<String, String>();
    /** kind→setSize(width,height)（boundingBox 零尺寸=renderEntities 距离阈 0 不渲染，必置）。 */
    private static final Map<String, float[]> SIZES = new HashMap<String, float[]>();
    static {
        TEXTURES.put("zombie", "/mob/zombie.png");
        TEXTURES.put("skeleton", "/mob/skeleton.png");
        TEXTURES.put("creeper", "/mob/creeper.png");
        TEXTURES.put("spider", "/mob/spider.png");
        TEXTURES.put("pig", "/mob/pig.png");
        TEXTURES.put("sheep", "/mob/sheep.png");
        SIZES.put("zombie", new float[]{0.6f, 1.8f});
        SIZES.put("skeleton", new float[]{0.6f, 1.8f});
        SIZES.put("creeper", new float[]{0.6f, 1.8f});
        SIZES.put("giant", new float[]{0.6f, 1.8f});
        SIZES.put("spider", new float[]{1.4f, 0.9f});
        SIZES.put("pig", new float[]{0.9f, 0.9f});
        SIZES.put("sheep", new float[]{0.9f, 1.3f});
    }

    /**
     * 复活件 spawn 手置：texture 覆写 + setSize（tnt 构造器活=自带尺寸/纹理，跳过）。
     * 失败响亮（槽 null/反射 miss=UNSUPPORTED，宁炸不静默错形）。
     */
    public static void setupResurrected(Object world, String kind, Object e) throws Exception {
        resolve(world);
        // [§52 修复批三·苦力怕腿] 原版 fuseDuration 声明未赋值=0 → c() 除以 (0-2)
        // 恒负 → getColorMultiplier 每帧翻转=白闪抖动，且 timeSinceIgnited 永不相等
        // =永不爆炸（era bug 实锤，非 tick 问题）。手置 30=恢复 swell 正向插值+
        // 起爆 30 tick 后 setEntityDead（era 无爆炸伤害面，死亡即消失）。
        if ("creeper".equals(kind) && creeperFuseFld != null) {
            creeperFuseFld.setInt(e, Integer.valueOf(30));
        }
        float[] wh = SIZES.get(kind);
        if (wh != null) {
            eSetSize.invoke(e, Float.valueOf(wh[0]), Float.valueOf(wh[1]));
            String tex = TEXTURES.get(kind);
            if (tex != null) {
                eTexture.set(e, tex);
            }
        }
    }
}
