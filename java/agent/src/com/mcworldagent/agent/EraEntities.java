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
    private static Field eLastX, eLastY, eLastZ; // A/B/C=lastTickPos（§52 修复批：渲染 lerp 锚）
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
        // §52 修复批：首帧 lerp 锚=pos（否则 A/B/C=0 拖原点）
        eLastX.setDouble(e, ePosX.getDouble(e));
        eLastY.setDouble(e, ePosY.getDouble(e));
        eLastZ.setDouble(e, ePosZ.getDouble(e));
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

    /** 权威表只读视图（entitylist op / saveExport 实体腿消费）。 */
    public static List<Object> list(Object world) {
        java.util.ArrayList<Object> l = REG.get(world);
        return l == null ? java.util.Collections.<Object>emptyList() : l;
    }

    /**
     * tick 腿（MCAHooks.onTick 每帧调用，游戏线程）：onUpdate→isDead 摘除→跨界搬格。
     * 单实体 onUpdate 炸=摘除该件（宁弃不崩全链），首炸记日志。
     */
    public static void tick(Object world) {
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
