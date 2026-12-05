package com.mcworldagent.agent.modules.earlyinfdev;

import com.mcworldagent.agent.MCAHooks;

/** [L-60 split] ReimplQueues: deferred in-world inbox (ARROW_PENDING / BOOM_PENDING) with drain legs centralized (CME discipline: register/explode only outside iteration). Extracted verbatim from ReimplCore, behavior-neutral (ledger 60). */
public final class ReimplQueues {
    private ReimplQueues() {
    }

    // [§52 修复批四] EntityArrow (World,EntityLiving) 构造 EXIT 注入收件箱（游戏线程单
    // 线程=无需并发容器；tick 尾统一入轨）。
    private static final java.util.ArrayList<Object> ARROW_PENDING =
            new java.util.ArrayList<Object>();

    /** Transformers.ERA_ARROW_ADD 注入体：箭孤儿件收账（下 tick 入双轨）。 */
    public static void onArrowBorn(Object arrow) {
        try {
            if (MCAHooks.capturedWorld == null || !ReimplCore.active()) {
                return;
            }
            ARROW_PENDING.add(arrow);
        } catch (Throwable t) {
            MCAHooks.log("ERA_ARROW_ADD_FAIL " + ReimplCore.unwrap(t));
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
            if (MCAHooks.capturedWorld == null || ReimplCore.active()) {
                return; // 非本面/双轨版=不动
            }
            if (!ReimplCore.resolved) {
                ReimplCore.resolve(MCAHooks.capturedWorld);
            }
            if (ReimplCore.creeperFuseFld == null || ReimplCore.creeperTsiFld == null) {
                return; // 引信槽未钉=本面不承载
            }
            if (Boolean.TRUE.equals(ReimplCore.eIsDead.get(creeper))
                    && ReimplCore.creeperTsiFld.getInt(creeper) >= ReimplCore.creeperFuseFld.getInt(creeper)) {
                BOOM_PENDING.add(creeper);
            }
        } catch (Throwable t) {
            MCAHooks.log("ERA_CREEPER_BOOM_FAIL " + ReimplCore.unwrap(t));
        }
    }

    /** tick leg drain (native generation, entityMapClassG==null): boom inbox -> 0320-port explode at dead-creeper pos. */
    public static void drainBoomNative(Object world) {
        if (BOOM_PENDING.isEmpty()) {
            return;
        }
        try {
            ReimplCore.resolve(world);
            for (Object c : BOOM_PENDING) {
                try {
                    MCAHooks.log("ERA_CREEPER_BOOM_0316 " + ReimplExplosion.explode(world,
                            (int) Math.floor(ReimplCore.ePosX.getDouble(c)),
                            (int) Math.floor(ReimplCore.ePosY.getDouble(c)),
                            (int) Math.floor(ReimplCore.ePosZ.getDouble(c)), 3));
                } catch (Throwable t2) {
                    MCAHooks.log("ERA_CREEPER_BOOM_FAIL " + ReimplCore.unwrap(t2));
                }
            }
        } catch (Throwable t3) {
            MCAHooks.log("ERA_BOOM_DRAIN_FAIL " + t3);
        }
        BOOM_PENDING.clear();
    }

    /** tick leg drain (era dual-track): arrow orphan inbox -> register outside iteration. */
    public static void drainArrows(Object world) {
        if (ARROW_PENDING.isEmpty()) {
            return;
        }
        for (Object a : ARROW_PENDING) {
            try {
                ReimplCore.register(world, a);
            } catch (Throwable t4) {
                MCAHooks.log("ERA_ARROW_ADD_FAIL " + ReimplCore.unwrap(t4));
            }
        }
        ARROW_PENDING.clear();
    }

    /** world-switch cleanup (called from ReimplCore.onWorldSwitch). */
    static void clear() {
        ARROW_PENDING.clear();
        BOOM_PENDING.clear();
    }
}
