package com.mcworldagent.agent;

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

    // world → 权威实体表（IdentityHashMap：世界实例换代即弃旧账）
    private static final Map<Object, java.util.ArrayList<Object>> REG =
            new IdentityHashMap<Object, java.util.ArrayList<Object>>();

    /** 换世界清账（MCAHooks.captureWorld WORLD_SWITCHED 腿调用）。 */
    public static void onWorldSwitch() {
        REG.clear();
    }

    // ---- 惰性反射缓存（首触=首次 op/tick，全游戏线程，volatile 发布即可） ----
    private static volatile boolean resolved;
    private static Field worldMapF;      // World.entityMap
    private static Field emWidthF, emDepthF, emHeightF, emGridF;
    private static Field ePosX, ePosY, ePosZ, eIsDead, eTexture;
    private static Field eBox, bMinX, bMinY, bMinZ, bMaxX, bMaxY, bMaxZ, eWidth, eHeight;
    private static Field eLastX, eLastY, eLastZ; // A/B/C=lastTickPos（§52 修复批：渲染 lerp 锚）
    private static long tickCount;                 // [§52 排查] tick 腿实跑计数（gridstat 面）
    static int tickMismatch;                       // [§52 排查] 传入 world≠capturedWorld 次数
    private static Method eOnUpdate, eSetSize;

    private static void resolve(Object world) throws Exception {
        if (resolved) {
            return;
        }
        ClassLoader cl = world.getClass().getClassLoader();
        Class<?> wc = world.getClass();
        worldMapF = WorldOps.declaredField(wc, T.worldEntityMapF);
        Class<?> emc = Class.forName(T.entityMapClassG, false, cl);
        emWidthF = emc.getField(T.emWidthF);
        emDepthF = emc.getField(T.emDepthF);
        emHeightF = emc.getField(T.emHeightF);
        emGridF = emc.getField(T.emGridF);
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
    private static boolean renderErrLogged;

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
                return;
            }
            java.util.ArrayList<Object> l = REG.get(MCAHooks.capturedWorld);
            // [§52 player 腿修] 空表不得早退——零 mob 时原早退把 player 补画腿一并
            // 吞掉（活体实锤：reg=0 时 F5 恒空）。mob 循环空转即可，player 腿独立。
            int n = 0;
            Object pl = WorldOps.worldPlayer(MCAHooks.capturedWorld);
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
            if (vecXF == null) {
                Class<?> vc = camVec.getClass();
                vecXF = vc.getField(T.vecXCF);
                vecYF = vc.getField(T.vecYCF);
                vecZF = vc.getField(T.vecZCF);
            }
            double camX = vecXF.getDouble(camVec);
            double camY = vecYF.getDouble(camVec);
            double camZ = vecZF.getDouble(camVec);
            Class<?>[] ff3 = new Class<?>[]{Float.TYPE, Float.TYPE, Float.TYPE};
            glM("glPushMatrix");
            glM("glTranslatef", ff3, new Object[]{Float.valueOf((float) -camX),
                    Float.valueOf((float) -camY), Float.valueOf((float) -camZ)});
            for (int li = 0; l != null && li < l.size(); li++) {
                Object e = l.get(li);
                try {
                    if (!inView(camX, camY, camZ, frustrum, e)) {
                        continue;
                    }
                    rmRenderMth.invoke(rmSingleton, e, Float.valueOf(partialTick));
                    n++;
                } catch (Throwable per) {
                    if (!renderErrLogged) {
                        renderErrLogged = true;
                        MCAHooks.log("ERA_RENDER_DROP " + e.getClass().getName() + " " + per);
                    }
                }
            }
            // [§52 player 腿] 原版 renderEntities 门 `entity != playerEntity ||
            // options.thirdPersonView`（0316 树 L235 活体同形）——player 不在 era
            // 权威表=F5 恒空。第三人称时补画：RG.k/m(mc)→mc.w(options)→options.v:Z
            // （0313/0227 逐件字节实锤，rgMcF 两版=k/m 异字母）。
            boolean third = false;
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
            }
            thirdSeen = third;
            if (third) {
                try {
                    if (inView(camX, camY, camZ, frustrum, pl)) {
                        rmRenderMth.invoke(rmSingleton, pl, Float.valueOf(partialTick));
                        n++;
                    }
                } catch (Throwable per) {
                    if (!renderErrLogged) {
                        renderErrLogged = true;
                        MCAHooks.log("ERA_RENDER_DROP player " + per);
                    }
                }
            }
            glM("glPopMatrix");
            // §52 活测勘定：原版网格语义=player 在世界即恒计 total（闸门只拦 drawn），
            // 切第一人称 total 不得回落——pl!=null 恒计。
            rgTotalFld.setInt(renderGlobal, (l == null ? 0 : l.size()) + (pl != null ? 1 : 0));
            rgDrawnFld.setInt(renderGlobal, n);
            renderPass++;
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
            if (!renderErrLogged) {
                renderErrLogged = true;
                MCAHooks.log("ERA_RENDER_FAIL " + t);
            }
        }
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
        java.util.ArrayList<Object> l = REG.get(world);
        if (l == null || l.isEmpty()) {
            return;
        }
        try {
            resolve(world);
            Object em = worldMapF.get(world);
            List<Object>[] grid = (List<Object>[]) emGridF.get(em);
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
        } catch (Throwable t) {
            MCAHooks.log("ERA_ENT_TICK_ERROR " + t);
        }
    }

    // ---- spawn 面手置（账本 §52，判决=复活件构造器四指令壳，叶类体内置值全失） ----

    /** kind→/mob/*.png（0227/0313 jar 资源清单实锤；giant 复用僵尸皮）。 */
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
        TEXTURES.put("giant", "/mob/zombie.png");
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
