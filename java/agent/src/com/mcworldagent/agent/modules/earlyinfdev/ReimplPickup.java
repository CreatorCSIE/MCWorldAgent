package com.mcworldagent.agent.modules.earlyinfdev;

import com.mcworldagent.agent.MCAHooks;
import com.mcworldagent.agent.WorldOps;
import java.util.Map;

/** [L-60 split] ReimplPickup: pickup face (ERA_ITEM_PICKUP EXIT body + 0316 ghost-suck phase). Extracted verbatim from ReimplCore, behavior-neutral. Shared lazy-ref slots live in ReimplCore (ledger 60). */
public final class ReimplPickup {
    private ReimplPickup() {
    }

    /** [§52 修复批三·拾取腿] EntityItem.a_() EXIT 注入体（Transformers.ERA_ITEM_PICKUP）：
     *  物品自身 tick 尾做玩家盒碰撞——形制=0327+/beta 原生腿（item.boundingBox
     *  .expand(1,1,1) ∩ player.boundingBox；坑底物品贴边可拾，修脚点距离阈值
     *  漏拾回归=用户活报"同方块多次破坏捡不起"）。delay 已由本体首段自减。
     *  命中→同类合并（64 上限，era ItemStack 无 maxStackSize 面=全局 64）
     *  →空槽整件→全收=isDead（tick 摘除腿收尾）。背包满=留件不炸。 */
    public static void onItemTick(Object e) {
        try {
        if (ReimplCore.T.invF == null || ReimplCore.T.invMainF == null || ReimplCore.eiDelayFld == null
                || Boolean.TRUE.equals(ReimplCore.eIsDead.get(e))) {
            return; // 槽缺位=本面不承载；已死=不重复收
        }
        // [0316 幽灵吸段] 已在吸相位：t=1,2 覆写 pos=(t/3)² 缓入（FX renderParticle
        // 同采样点），t=3 收=死亡（原生 aa==ab 即 setEntityDead，末帧可见位=4/9）。
        Object[] fx = ReimplCore.PICKFX.get(e);
        if (fx != null) {
            int t = ((Integer) fx[3]).intValue() + 1;
            Object pl2 = t >= 3 ? null : WorldOps.worldPlayer(MCAHooks.capturedWorld);
            if (t >= 3 || pl2 == null) {
                ReimplCore.PICKFX.remove(e);
                ReimplCore.eIsDead.setBoolean(e, Boolean.TRUE);
                return;
            }
            double k = (double) t * t / 9.0;
            double ax = ((Double) fx[0]).doubleValue();
            double ay = ((Double) fx[1]).doubleValue();
            double az = ((Double) fx[2]).doubleValue();
            ReimplCore.ePosX.setDouble(e, Double.valueOf(ax + (ReimplCore.ePosX.getDouble(pl2) - ax) * k));
            ReimplCore.ePosY.setDouble(e, Double.valueOf(
                    ay + (ReimplCore.ePosY.getDouble(pl2) - 0.5 - ay) * k));
            ReimplCore.ePosZ.setDouble(e, Double.valueOf(az + (ReimplCore.ePosZ.getDouble(pl2) - az) * k));
            fx[3] = Integer.valueOf(t);
            return;
        }
        if (ReimplCore.eiDelayFld.getInt(e) > 0) {
            return;
        }
        Object pl = WorldOps.worldPlayer(MCAHooks.capturedWorld);
        if (pl == null) {
            return;
        }
        Object ib = ReimplCore.eBox.get(e);
        Object pb = ReimplCore.eBox.get(pl);
        if (ib == null || pb == null) {
            return;
        }
        // [0316 原生派发形制] EntityPlayer.onUpdate L88：玩家盒 expand(1,0,1)∩实体盒
        // →onCollideWithPlayer——y 不扩=坑底物品须踩进坑里才拾（原生手感）。
        // 此前自创吸入段（0.22/tick 覆写动量）系手搓，用户活测判"不像 MC"——撤。
        if (ReimplCore.bMaxX.getDouble(ib) < ReimplCore.bMinX.getDouble(pb) - 1.0
                || ReimplCore.bMinX.getDouble(ib) > ReimplCore.bMaxX.getDouble(pb) + 1.0
                || ReimplCore.bMaxY.getDouble(ib) < ReimplCore.bMinY.getDouble(pb)
                || ReimplCore.bMinY.getDouble(ib) > ReimplCore.bMaxY.getDouble(pb)
                || ReimplCore.bMaxZ.getDouble(ib) < ReimplCore.bMinZ.getDouble(pb) - 1.0
                || ReimplCore.bMinZ.getDouble(ib) > ReimplCore.bMaxZ.getDouble(pb) + 1.0) {
            return;
        }
        if (ReimplCore.epInventoryFld == null) {
            // 运行件类爬链（EntityPlayerSP→EntityPlayer 声明腿）
            ReimplCore.epInventoryFld = WorldOps.declaredField(pl.getClass(), ReimplCore.T.invF);
            ReimplCore.invMainFld = WorldOps.declaredField(ReimplCore.epInventoryFld.getType(), ReimplCore.T.invMainF);
        }
        Object stack = ReimplCore.eiItemFld.get(e);
        if (stack == null) {
            ReimplCore.eIsDead.setBoolean(e, Boolean.TRUE);
            return;
        }
        // [0316 原生入包腿] InventoryPlayer.a(ItemStack)Z 逐型制移植（0313 无此法=
        // 时代缺件；0316 L59-127 实锤）：dmg==0 才并堆，上限=min(getItemStackLimit,64)
        // -现量；并后余量走空槽整件；成事槽 animationsToGo=5（=era 拾取动画正主：
        // 槽位弹跳）；背包满=留件返回 false。
        Object[] main = (Object[]) ReimplCore.invMainFld.get(ReimplCore.epInventoryFld.get(pl));
        int dmg = ReimplCore.isDmgFld.getInt(stack);
        int cnt = ReimplCore.isCountFld.getInt(stack);
        if (dmg == 0) {
            int id = ReimplCore.isIdFld.getInt(stack);
            for (int i = 0; i < main.length && cnt > 0; i++) {
                Object s = main[i];
                if (s == null || ReimplCore.isIdFld.getInt(s) != id) {
                    continue;
                }
                int limit = ((Integer) ReimplCore.itemLimitMth.invoke(ReimplCore.isGetItemMth.invoke(s)))
                        .intValue();
                int room = limit - ReimplCore.isCountFld.getInt(s);
                if (room > 64 - ReimplCore.isCountFld.getInt(s)) {
                    room = 64 - ReimplCore.isCountFld.getInt(s);
                }
                if (room <= 0) {
                    continue;
                }
                int take = room < cnt ? room : cnt;
                ReimplCore.isCountFld.setInt(s, Integer.valueOf(ReimplCore.isCountFld.getInt(s) + take));
                ReimplCore.isAnimFld.setInt(s, Integer.valueOf(5));
                cnt -= take;
            }
        }
        if (cnt > 0) {
            for (int i = 0; i < main.length; i++) {
                if (main[i] == null) {
                    main[i] = stack;
                    ReimplCore.isAnimFld.setInt(stack, Integer.valueOf(5));
                    cnt = 0;
                    break;
                }
            }
        }
        if (cnt == 0) {
            // [0316 L157] "random.pop" 0.2F，(rand-rand)*0.7+1 ×2=随机变调
            java.util.Random rnd = (java.util.Random) ReimplCore.worldRandFld.get(MCAHooks.capturedWorld);
            ReimplCore.worldSoundMth.invoke(MCAHooks.capturedWorld, e, "random.pop",
                    Float.valueOf(0.2F),
                    Float.valueOf(((rnd.nextFloat() - rnd.nextFloat()) * 0.7F + 1.0F) * 2.0F));
            // 拾取成事≠瞬死：入 3-tick 幽灵吸相位（0316 EntityPickupFX 形制——
            // 原生=粒子系再渲染已死实体；本移植=实体自持 item 续画，pos 走同数学）。
            ReimplCore.PICKFX.put(e, new Object[]{
                    Double.valueOf(ReimplCore.ePosX.getDouble(e)),
                    Double.valueOf(ReimplCore.ePosY.getDouble(e)),
                    Double.valueOf(ReimplCore.ePosZ.getDouble(e)),
                    Integer.valueOf(0)});
            ReimplCore.pickupCount++;
        }
        } catch (Throwable t) {
            if (ReimplCore.pickupErr == null) {
                ReimplCore.pickupErr = "" + ReimplCore.unwrap(t);
            }
        }
    }
}
