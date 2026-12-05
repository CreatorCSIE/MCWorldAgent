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
 * =零原生修复，占用门 0316+ 改走 World.getEntities(Entity,AABB)List 原生腿）。
 *
 * 判决依据（可读树对比实锤，2026-12-04）：
 * - 0223 树 ItemBlock L48-49：getCollisionBoundingBoxFromPool → World.checkIfAABBIsClear
 *   （EntityMap 网格查询 + preventEntitySpawning 门）→ canPlaceBlockAt → setBlockWithNotify。
 * - 0313/0316 树 L47：checkIfAABBIsClear 调用被删，只剩孤儿 AABB 表达式残骸；
 *   World.checkIfAABBIsClear 方法整体不存在，preventEntitySpawning 字段全删
 *   → "玩家可在自身位置放方块"是 infdev 原生删腿，非本仓挖空事故。
 * - 0313 实体网格查询 EntityMap.a(Entity,AABB)List 活（箭/准星腿同源）+
 *   重写腿一 player 已镜像入格 → 占用门可零注入复用原版查询。
 *
 * 本腿=原体形制逐字复刻（0313 用 setBlockMetadata、0227 用 setBlockWithNotify，
 * 同槽 worldSetBlockMetaM 表驱动）+ 插回 0223 形占用门（checkIfAABBIsClear1 语义：
 * preventEntitySpawning 已删，任何实体占位即拒——含 player）。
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
    private static Method worldGetEntities;   // [L-58] 0316+ 占用腿（null=走 ReimplCore.gridClear）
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
        if (T.worldGetEntitiesM != null) {
            // [L-58] 0316+ 无 EntityMap：占用查询=原生 World.getEntities(null, box)
            // （逐 loadedEntityList 测 q 盒交，player/agent 实体同表，javap -c 实锤）
            Class<?> ec = Class.forName(T.entityClassG, false, cl);
            worldGetEntities = wc.getMethod(T.worldGetEntitiesM, ec,
                    blockCollisionBox.getReturnType());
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

    /** 占用门分派：0316+ 原生 World.getEntities(null,box)（worldGetEntitiesM 钉在即走）；
     *  0227/0313 维持 ReimplCore.gridClear EntityMap 查询腿。[L-62 放宽] 玩家实例不计
     *  占位（原版 0223 preventEntitySpawning 形 player 不挡放、0313+ 零检查——用户活体
     *  判词"严于原版"，账本 §62）；mob/掉落物仍拒=安全网。worldPlayer 面不可达=
     *  保守维持旧全拒形制。 */
    private static boolean occupancyClear(Object world, Object box) throws Exception {
        Object pl = null;
        try {
            pl = WorldOps.worldPlayer(world);
        } catch (Exception ignore) {
        }
        if (worldGetEntities != null) {
            java.util.List<?> l = (java.util.List<?>) worldGetEntities.invoke(world, null, box);
            return ReimplCore.occupancyFree(l, pl);
        }
        return ReimplCore.gridClear(world, box, pl);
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
                Object box = boxStatic
                        ? blockCollisionBox.invoke(null, Integer.valueOf(x), Integer.valueOf(y),
                                Integer.valueOf(z))
                        : blockCollisionBox.invoke(nb, Integer.valueOf(x), Integer.valueOf(y),
                                Integer.valueOf(z));
                // [修复腿] 0223 checkIfAABBIsClear：实体占位（含已入格 player）=拒本次放置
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
