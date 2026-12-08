package com.mcworldagent.agent.modules.earlyinfdev;

import com.mcworldagent.agent.MCAHooks;
import com.mcworldagent.agent.Transformers;
import com.mcworldagent.agent.VersionRegistry;
import com.mcworldagent.agent.VersionTable;
import com.mcworldagent.agent.WorldOps;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

/**
 * [§52 放置腿] ItemBlock.onItemUse REPLACE（0227/0313，账本 §52 放置案；
 * [L-58] 0316/0320/0321/0325 接入，账本 §58——四版 onItemUse 反汇编逐字同 0313 形
 * =零原生修复。[L-62c 二翻] 占用门按 0415 checkIfAABBIsClear1 形制接回，账本 §62 补记二。
 * [L-63] 0327 补链=放置门全链 0227~0327 收口（0330 未支持挂账，账本 §63）——
 * 占用查询走原生 getEntities 路（T.worldGetEntitiesM 钉，同 0316+ 形）。
 * [NPE-fix 0413 2026-12-09，账本 §102] 0413 接入=放置 NPE 回归案修复：Notch 在
 * 0413 把 era 的死调用 getCollisionBoundingBoxFromPool 接回成 checkIfAABBIsClear1
 * 的 && 首项（0327 前该值算了即弃），零碰撞方块（树苗/火把/花等 13 id）盒=null
 * 喂进 getEntitiesWithinAABBExcludingEntity(null,null) 的 aabb.minX=对着空气放必崩
 * （姊妹仓案卷 minecraft-infdev-20100413-block-placement-npe-analysis）。0414 官方
 * 修=空值守卫 box==null||check（本腿 L178 形制逐字同）；0413 带占用门原生在位且
 * Entity.preventEntitySpawning 真实字段未剥（javap 9 布尔群 vs era 8，
 * Living/TNT 构造器 iconst_1+putfield c:Z 实锤）→本腿新增 preventSpawnF 真实字段
 * 判别路（T.preventSpawnF 钉=0413 专属，era 件 null=维持类形等价零变化）。
 *
 * 判决依据（可读树对比实锤，2026-12-04）：
 * - 0223 树 ItemBlock L48-49：getCollisionBoundingBoxFromPool → World.checkIfAABBIsClear
 *   （EntityMap 网格查询 + preventEntitySpawning 门）→ canPlaceBlockAt → setBlockWithNotify。
 * - 0313/0316 树 L47：checkIfAABBIsClear 调用被删，只剩孤儿 AABB 表达式残骸；
 *   World.checkIfAABBIsClear 方法整体不存在，preventEntitySpawning 字段全删
 *   → "玩家可在自身位置放方块"是 infdev 原生删腿，非本仓挖空事故。
 *
 * 本腿=原体形制逐字复刻（0313 用 setBlockMetadata、0227 用 setBlockWithNotify，
 * 同槽 worldSetBlockMetaM 表驱动）+ [L-62c 二翻，用户判决"按 0415 修"，账本 §62
 * 补记二] 0415 形占用门：`box==null || checkIfAABBIsClear1(box)` 才写块——0415 树
 * L50 逐字实锤（本仓 infdev-20100415 可读树）+其体=占位表内任一
 * preventEntitySpawning=true 实体即拒。六件 jar 该字段已删（本批 javap -p Entity
 * 布尔字段群 8 枚 vs 0415 九枚实锤）→ 类形等价判别：EntityLiving（含 player/
 * 全 mob，0415 EntityLiving L50 置真）+EntityTNT（L15 置真）=挡放；
 * 物品/箭=默认 false 放行。旧 §52"任何实体即拒"误伤物品箭、L-62c 初版玩家豁免
 * 反向、二版撤门=皆废（玩家位置必须拒放，用户活体判词）。
 * 失败纪律：异常=拒放响亮（宁不放不错放），首因记 ERA_PLACE_FAIL。
 * 线程：游戏线程（右键交互链），与 ReimplCore 同侧，无锁。
 */
public final class ReimplPlacement {

    private ReimplPlacement() {
    }

    private static final VersionTable T = VersionRegistry.current();

    // ---- 惰性反射槽（首触=首次右键放置，全游戏线程） ----
    private static volatile boolean resolved;
    private static Field ibBlockID, isStackSize, blocksListF, stepSoundF, ssVolumeF, ssPitchF;
    private static Method worldGetBlock, worldSetMeta, worldPlaySound;
    private static Method blockCanPlace, blockOnPlaced, blockCollisionBox, ssGetStep;
    private static Method worldGetEntities;   // [L-62c 二翻] 0316+ 占用查询腿（null=走 ReimplCore.gridEntities）
    private static Class<?> tntCls;           // [L-62c 二翻] 0415 形挡放判别：EntityTNT（mobClasses "tnt" 槽）
    private static Field preventSpawnF;        // [NPE-fix 0413 2026-12-09] Entity.preventEntitySpawning 真实字段
                                                // （T.preventSpawnF 钉=0413，占用门逐字等价原生 checkIfAABBIsClear1；
                                                // null=era 六件字段被剥→回退 Living∪TNT 类形等价）
    private static boolean boxStatic;
    private static int[] targetIds;

    private static synchronized void resolve(Object ib, Object stack, Object world)
            throws Exception {
        if (resolved) {
            return;
        }
        ClassLoader cl = world.getClass().getClassLoader();
        Class<?> wc = world.getClass();
        ibBlockID = WorldOps.declaredField(ib.getClass(), T.ibBlockIDF);
        isStackSize = stack.getClass().getField(T.isCountF);
        worldGetBlock = wc.getMethod(T.placeGetBlockIdM, int.class, int.class, int.class);
        worldSetMeta = wc.getMethod(T.worldSetBlockMetaM,
                int.class, int.class, int.class, int.class);
        // playSoundEffect 形扫（两版 (DDDLjava/lang/String;FF)V，零字母依赖）
        for (Method mm : wc.getMethods()) {
            Class<?>[] pt = mm.getParameterTypes();
            if (pt.length == 6 && pt[0] == double.class && pt[1] == double.class
                    && pt[2] == double.class && pt[3] == String.class
                    && pt[4] == float.class && pt[5] == float.class) {
                worldPlaySound = mm;
                break;
            }
        }
        if (worldPlaySound == null) {
            throw new WorldOps.UnsupportedOp("playSoundEffect face absent for " + T.versionId);
        }
        Class<?> blockc = Class.forName(T.blockClassG, false, cl);
        blocksListF = blockc.getField(T.blockBlocksListF);
        blockCanPlace = blockc.getMethod(T.blockCanPlaceM, wc, int.class, int.class, int.class);
        blockOnPlaced = blockc.getMethod(T.blockOnPlacedM,
                wc, int.class, int.class, int.class, int.class);
        blockCollisionBox = blockc.getMethod(T.blockCollisionBoxM, int.class, int.class, int.class);
        boxStatic = Modifier.isStatic(blockCollisionBox.getModifiers());
        // [L-62c 二翻] 0415 形占用门两腿：查询面（0316+ 原生 getEntities；0227/0313
        // 走 ReimplCore.gridEntities）+挡放类形（EntityTNT；Living 走 WorldOps.livingClass
        // 探针=health 声明类，零新表槽）。
        if (T.worldGetEntitiesM != null) {
            Class<?> ec = Class.forName(T.entityClassG, false, cl);
            worldGetEntities = wc.getMethod(T.worldGetEntitiesM, ec,
                    blockCollisionBox.getReturnType());
        }
        String tnt = T.mobClasses.get("tnt");
        if (tnt != null) {
            try {
                tntCls = Class.forName(tnt, false, cl);
            } catch (ClassNotFoundException ignore) {
            }
        }
        // [NPE-fix 0413] 真实字段腿：0413 带 preventEntitySpawning 在位（javap 实锤
        // a.c.b.c:Z，Living/TNT 构造器置真）——占用门逐字复刻原生 checkIfAABBIsClear1。
        if (T.preventSpawnF != null) {
            preventSpawnF = WorldOps.declaredField(
                    Class.forName(T.entityClassG, false, cl), T.preventSpawnF);
        }
        stepSoundF = blockc.getField(T.blockStepSoundF);
        Class<?> ssc = stepSoundF.getType();
        ssGetStep = ssc.getMethod(T.ssGetStepM);
        ssVolumeF = ssc.getField(T.ssVolumeF);
        ssPitchF = ssc.getField(T.ssPitchF);
        String[] sp = T.placeTargetIds.split(",");
        targetIds = new int[sp.length];
        for (int i = 0; i < sp.length; i++) {
            targetIds[i] = Integer.parseInt(sp[i].trim());
        }
        resolved = true;
    }

    /** [L-62c 二翻] 0415 checkIfAABBIsClear1 语义：占位表任一实体
     *  preventEntitySpawning=true 即拒放。六件字段已删（javap 布尔群 8 vs 0415 九）
     *  =类形等价：EntityLiving（含 player/怪）∪ EntityTNT=挡；物品/箭放行。
     *  Living 探针不可达=保守全拒（宁不放不错放）。查询分派：0316+ 原生
     *  getEntities(null,box)；0227/0313 EntityMap 网格。 */
    private static boolean occupancyClear(Object world, Object box) throws Exception {
        java.util.List<?> l = worldGetEntities != null
                ? (java.util.List<?>) worldGetEntities.invoke(world, null, box)
                : ReimplCore.gridEntities(world, box);
        if (l.isEmpty()) {
            return true;
        }
        // [NPE-fix 0413] 字段钉=真实 preventEntitySpawning 判别（原生逐字语义，
        // 无需 Living 探针）；era 六件字段被剥=null 走类形等价。
        if (preventSpawnF != null) {
            for (Object e : l) {
                if (preventSpawnF.getBoolean(e)) {
                    return false;
                }
            }
            return true;
        }
        Class<?> living = WorldOps.livingClass(world);
        if (living == null) {
            return false; // 判别面不可达=保守全拒
        }
        for (Object e : l) {
            if (living.isInstance(e) || (tntCls != null && tntCls.isInstance(e))) {
                return false;
            }
        }
        return true;
    }

    /** 注入入口（Transformers.ReplaceMV ITEM_PLACE，7 参透传，返回=原版 boolean 语义）。 */
    public static boolean place(Object ib, Object stack, Object world,
            int x, int y, int z, int side) {
        try {
            resolve(ib, stack, world);
            // 面偏移（0223/0313/0227 三树逐字同形）
            if (side == 0) { y--; }
            if (side == 1) { y++; }
            if (side == 2) { z--; }
            if (side == 3) { z++; }
            if (side == 4) { x--; }
            if (side == 5) { x++; }
            if (isStackSize.getInt(stack) == 0) {
                return false;
            }
            int id = ((Integer) worldGetBlock.invoke(world,
                    Integer.valueOf(x), Integer.valueOf(y), Integer.valueOf(z))).intValue();
            Object[] list = (Object[]) blocksListF.get(null);
            Object cur = id >= 0 && id < list.length ? list[id] : null;
            int bid = ibBlockID.getInt(ib);
            boolean replaceable = false;
            for (int i = 0; i < targetIds.length; i++) {
                if (targetIds[i] == id) {
                    replaceable = true;
                    break;
                }
            }
            if ((bid > 0 && cur == null) || replaceable) {
                Object nb = bid >= 0 && bid < list.length ? list[bid] : null;
                if (nb == null) {
                    return true; // 超表 id=原版数组界外，本形不画不写（响亮面=place op）
                }
                // [L-62c 二翻] 0415 树 L50 逐字形制：`box==null || checkIfAABBIsClear1(box)`
                // 才写块（非碰撞块盒=null=放行，同原版）。
                Object box = boxStatic
                        ? blockCollisionBox.invoke(null, Integer.valueOf(x), Integer.valueOf(y),
                                Integer.valueOf(z))
                        : blockCollisionBox.invoke(nb, Integer.valueOf(x), Integer.valueOf(y),
                                Integer.valueOf(z));
                if (box == null || occupancyClear(world, box)) {
                    if (((Boolean) blockCanPlace.invoke(nb, world, Integer.valueOf(x),
                            Integer.valueOf(y), Integer.valueOf(z))).booleanValue()
                            && ((Boolean) worldSetMeta.invoke(world, Integer.valueOf(x),
                                    Integer.valueOf(y), Integer.valueOf(z),
                                    Integer.valueOf(bid))).booleanValue()) {
                        blockOnPlaced.invoke(nb, world, Integer.valueOf(x), Integer.valueOf(y),
                                Integer.valueOf(z), Integer.valueOf(side));
                        Object ss = stepSoundF.get(nb);
                        worldPlaySound.invoke(world,
                                Double.valueOf(x + 0.5), Double.valueOf(y + 0.5),
                                Double.valueOf(z + 0.5),
                                ssGetStep.invoke(ss),
                                Float.valueOf((ssVolumeF.getFloat(ss) + 1.0f) / 2.0f),
                                Float.valueOf(ssPitchF.getFloat(ss) * 0.8f));
                        isStackSize.setInt(stack, Integer.valueOf(isStackSize.getInt(stack) - 1));
                    }
                }
            }
            return true;
        } catch (Throwable t) {
            MCAHooks.log("ERA_PLACE_FAIL " + t);
            return false; // 宁拒不错放
        }
    }
}
