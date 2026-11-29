// [L-34 A档entity批 2026-11-30] Infdev 0316~0325 四版实体面运行时指纹对榫
// （B5 数据路线=registry/fingerprints/inf-20100316/0320/0321/0325.json，零 Java 表；
// javap sig/code 转储+实 jar javap -c 逐槽核验；判决线=案卷 inf-20100618.md §25/§26：
// A档=spawn/entitylist/kill/tp 纯反射+引擎自 tick 自渲染，Giant=GIANT_CTOR 合成腿，
// 捕获腿=LOAD_WORLD a(World)V 单参 setter（六件无 saveWorld，SAVE_WORLD 钩不可挂）。
// 翻案腿：§22③"pos=h/i/j 六件全同"对 0316~0325 不成立——setPosRot 体实锤 g/h/i；
// 0321 runTick=f→g 漂移（新增 e()V 挤位，勿抄 0316/0320）；0316 World=a.a.e
// （账本"0313-0325 a.a.f"对 0316 证伪）；四件均无 EntityList 类（姊妹仓"0316
// EntityList 注册串"被实 jar 证伪）→entityTypeM=p 基类返 null 落 simpleName。）
package com.mcworldagent.agent;

public class A2TableInfdevEntityTest {
    static int checks = 0;

    static void ok(boolean c, String n) {
        checks++;
        if (!c) {
            System.out.println("FAIL: " + n);
            throw new RuntimeException("check failed: " + n);
        }
    }

    static void eq(String n, Object a, Object b) {
        ok(a == null ? b == null : a.equals(b), n + " expected=" + a + " actual=" + b);
    }

    /** {id, sha, World字母, playerF, entityListM, RUN_TICK名}。 */
    static final String[][] FOUR = {
        {"inf-20100316", "ad7b3cd706098ac05c7dba61dacb40bafcd47db6", "e", "a", "f", "f"},
        {"inf-20100320", "7f1c48fc6d61dd0cbfd41b84fb0b0a22944aa02c", "f", "a", "f", "f"},
        {"inf-20100321", "2c89471a81858d37ab0b01e042131878b6853b38", "f", "a", "f", "g"},
        {"inf-20100325", "99da3b55b4db292faca59824e3ec76bf53a7eae6", "g", "b", "g", "f"},
    };

    public static void main(String[] args) {
        for (int i = 0; i < FOUR.length; i++) {
            String[] r = FOUR[i];
            String id = r[0];
            String wc = "(Lnet/minecraft/a/a/" + r[2] + ";)V";
            VersionTable t = VersionRegistry.byVersionId(id);
            ok(t != null, id + " BY_ID");
            eq(id + " sha", r[1], t.jarSha1);
            eq(id + " family", "G2", t.family);
            ok(VersionRegistry.byJarSha1(r[1]) == t, id + " BY_SHA1 same-object");
            ok(VersionRegistry.activate(id), id + " activate");
            eq(id + " current", id, VersionRegistry.currentVersionId());
            // ops 实体面钉值（四件同形段）
            eq(id + " entityClassG", "net.minecraft.a.c.b", t.entityClassG);
            eq(id + " setPosRotM", "b", t.setPosRotM);
            eq(id + " setPosRotDesc", "(DDDFF)V", t.setPosRotDesc);
            eq(id + " posXF", "g", t.posXF);
            eq(id + " posYF", "h", t.posYF);
            eq(id + " posZF", "i", t.posZF);
            eq(id + " motXF", "j", t.motXF);
            eq(id + " motYF", "k", t.motYF);
            eq(id + " motZF", "l", t.motZF);
            eq(id + " yawF", "m", t.yawF);
            eq(id + " pitchF", "n", t.pitchF);
            eq(id + " healthF", "W", t.healthF);
            eq(id + " spawnEntityM", "a", t.spawnEntityM);
            eq(id + " setEntityDeadM", "b", t.setEntityDeadM);
            eq(id + " entityTypeM", "p", t.entityTypeM);
            // 断代段：World 字母/playerF/entityListM 逐版钉
            eq(id + " playerF", r[3], t.playerF);
            eq(id + " entityListM", r[4], t.entityListM);
            // 部分画像负判决（缺键=null=UNSUPPORTED 响亮）
            eq(id + " saveWorldM null", null, t.saveWorldM);
            eq(id + " entityListClassG null", null, t.entityListClassG);
            eq(id + " entityListLookupM null", null, t.entityListLookupM);
            eq(id + " getBlockM null", null, t.getBlockM);
            eq(id + " worldTimeF null", null, t.worldTimeF);
            eq(id + " iframesF null", null, t.iframesF);
            // hooks 三钩（RUN_TICK+LOAD_WORLD+GIANT_CTOR；无 SAVE/HUD=本批判决）
            eq(id + " hookSpecs size", Integer.valueOf(3), Integer.valueOf(t.hookSpecs.size()));
            eq(id + " RUN_TICK", "net/minecraft/client/d|" + r[5] + "|()V|2|1|ENTRY",
                    t.hookSpecs.get("RUN_TICK"));
            eq(id + " LOAD_WORLD", "net/minecraft/client/d|a|" + wc + "|17|1|ENTRY",
                    t.hookSpecs.get("LOAD_WORLD"));
            eq(id + " GIANT_CTOR", "net/minecraft/a/c/a/a|<init>|" + wc + "|1|0|NEW_CTOR|net/minecraft/a/c/a/e",
                    t.hookSpecs.get("GIANT_CTOR"));
            // mobs 11 键（8 叶 + mob/creature 兼容 + monster 正名）
            eq(id + " mobs size", Integer.valueOf(11), Integer.valueOf(t.mobClasses.size()));
            eq(id + " monster", "net.minecraft.a.c.a.e", t.mobClasses.get("monster"));
            eq(id + " creature", "net.minecraft.a.c.c", t.mobClasses.get("creature"));
            eq(id + " mob compat", "net.minecraft.a.c.c", t.mobClasses.get("mob"));
            eq(id + " giant", "net.minecraft.a.c.a.a", t.mobClasses.get("giant"));
            eq(id + " tnt", "net.minecraft.a.c.c.a", t.mobClasses.get("tnt"));
            eq(id + " pig", "net.minecraft.a.c.b.c", t.mobClasses.get("pig"));
            eq(id + " sheep", "net.minecraft.a.c.b.b", t.mobClasses.get("sheep"));
            eq(id + " creeper", "net.minecraft.a.c.a.d", t.mobClasses.get("creeper"));
            eq(id + " skeleton", "net.minecraft.a.c.a.c", t.mobClasses.get("skeleton"));
            eq(id + " zombie", "net.minecraft.a.c.a.f", t.mobClasses.get("zombie"));
            eq(id + " spider", "net.minecraft.a.c.a.b", t.mobClasses.get("spider"));
        }
        // 织入面：激活 0316 → client/d 命中 RUN_TICK+LOAD_WORLD、Giant 类 NEW_CTOR
        // 七元组 superOwner、alpha 组零钩隔离
        HookTargets.activate("inf-20100316");
        HookTargets.Target[] mc = HookTargets.forClass("net/minecraft/client/d");
        int mcHooks = 0;
        for (int i = 0; i < mc.length; i++) {
            if ("f".equals(mc[i].methodName) || "a".equals(mc[i].methodName)) {
                mcHooks++;
            }
        }
        ok(mcHooks >= 2, "0316 client/d RUN_TICK+LOAD_WORLD hooked");
        HookTargets.Target[] gc = HookTargets.forClass("net/minecraft/a/c/a/a");
        ok(gc.length == 1 && gc[0].injectMode == HookTargets.NEW_CTOR
                && "net/minecraft/a/c/a/e".equals(gc[0].superOwner),
                "0316 GIANT_CTOR parsed superOwner=a.c.a.e");
        ok(HookTargets.forClass("cn").length == 0, "alpha cn zero-hook");
        // 0321 漂移腿：RUN_TICK=g()V（f 被新 e()V 挤位，勿抄邻版）
        HookTargets.activate("inf-20100321");
        HookTargets.Target[] mc21 = HookTargets.forClass("net/minecraft/client/d");
        boolean gHook = false;
        for (int i = 0; i < mc21.length; i++) {
            if ("g".equals(mc21[i].methodName)) {
                gHook = true;
            }
        }
        ok(gHook, "0321 RUN_TICK=g()V hooked");
        // 基线不回退：0327 硬编码优先 + kind 正名批 monster/creature 入册
        VersionTable t327 = VersionRegistry.byVersionId("inf-20100327");
        ok(t327 != null, "0327 hardcoded present");
        eq("0327 setBlockM", "c", t327.setBlockM);
        eq("0327 monster", "net.minecraft.a.c.a.e", t327.mobClasses.get("monster"));
        eq("0327 creature", "net.minecraft.a.c.c", t327.mobClasses.get("creature"));
        eq("0327 mob compat", "net.minecraft.a.c.c", t327.mobClasses.get("mob"));
        System.out.println("A2TableInfdevEntityTest PASS (" + checks + " checks)");
    }
}
