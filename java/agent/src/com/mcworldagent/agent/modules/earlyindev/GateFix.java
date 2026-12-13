package com.mcworldagent.agent.modules.earlyindev;

import com.mcworldagent.agent.HookTargets;
import com.mcworldagent.agent.MCAHooks;
import com.mcworldagent.agent.VersionRegistry;
import com.mcworldagent.agent.VersionTable;

/**
 * [GateFix 批（账本 §117④⑤）] Indev/Infdev 24 件 theWorld 闸旁路模块。
 * 取证判决（tmp\gatefix\VERDICT.md）：这些版本 Minecraft.setLevel 的 theWorld
 * 装载被 minecraft.net 握手闸门控（javap 实锤 putfield 仅闸成功支）——离线
 * 进界 theWorld 恒 null，存盘/换界/载盘全死。织入腿=WORLD_GATE_BYPASS
 * PREFIX_INSTALL（Transformers.InjectMV 前缀 ALOAD_0/ALOAD_1/PUTFIELD 无条件
 * 装载，原方法体其余腿保留）；本类=激活判决日志+运行期自检（theWorld 装填
 * 核验，活窗证据腿）。跨包显式限定仿 earlyinfdev 先例；0125/0321 无闸特例
 * 不入表=本模块恒静默。
 */
public final class GateFix {

    private GateFix() {
    }

    static final VersionTable T = VersionRegistry.current();

    /** 本面是否激活（当前激活钩组在册 WORLD_GATE_BYPASS=24 件钉表版）。 */
    public static boolean active() {
        return HookTargets.hasHookId(HookTargets.WORLD_GATE_BYPASS);
    }

    private static volatile boolean announced;
    private static volatile boolean settled;
    private static int nullTicks;

    /** RUN_TICK 自检腿（MCAHooks.onTick 调用，仅 active 时）：首 tick 记激活
     *  判决日志；此后核验 theWorld 已装填（PREFIX_INSTALL 生效实证）；200 tick
     *  仍 null=GATEFIX-SELFCHECK-NULL 响亮；核验落定（PASS/NULL/ERROR）即止，
     *  不再逐 tick 反射。 */
    public static void selfCheck(Object mc) {
        if (mc == null || settled) {
            return;
        }
        if (!announced) {
            announced = true;
            MCAHooks.log("GATEFIX-ACTIVE " + T.versionId
                    + " mcWorldF=" + T.mcWorldF);
        }
        try {
            java.lang.reflect.Field f = mc.getClass().getDeclaredField(T.mcWorldF);
            f.setAccessible(true);
            Object w = f.get(mc);
            if (w != null) {
                settled = true;
                MCAHooks.log("GATEFIX-SELFCHECK theWorld@" + T.mcWorldF
                        + "=" + w.getClass().getName());
                return;
            }
            if (++nullTicks == 200) {
                settled = true;
                MCAHooks.log("GATEFIX-SELFCHECK-NULL theWorld@"
                        + T.mcWorldF + " still null @tick200");
            }
        } catch (Throwable t) {
            settled = true; // 自检腿一次性响亮，不逐 tick 重试（织入腿不依赖反射）
            MCAHooks.log("GATEFIX-SELFCHECK-ERROR " + t);
        }
    }
}
