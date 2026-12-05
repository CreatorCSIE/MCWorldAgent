// [全覆盖批产 b1.8-pre1 取证批 2026-11-28 L-16] b1.8-pre1 两件内建表对榫（仿
// A2Table19PreFamilyTest 体例——本带=L-14 留案翻正：pre1 两件独立混淆映射，
// TinyAnchor 直建双件+MCP 稳定名扩展面回灌 181 校准全等产线自证）
package com.mcworldagent.agent;

import java.io.File;
import java.util.Map;

import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;

/**
 * b1.8-pre1-1/-2 两版转正对榫：
 * 1. 注册三态：BY_SHA1 反查+BY_ID 同表+activate（sha=锚 JSON 实算值=在库 jar
 *    Get-FileHash 双路一致）；裸 id "b1.8-pre1" 负判决（launcher 目录只有 -1/-2）；
 * 2. 98 ops 槽逐槽 vs registry/fingerprints/<id>.json（含 null 槽）+mobClasses
 *    8 键——TinyAnchor 转写零漂移实证（两件互查 99 键全同=单映射两构建）；
 * 3. saveNullArgOk=TRUE（ru.a(ZLnx;)V javap @14/@30 ifnull 双点两件同体实锤）；
 * 4. 钩组：TARGETS_18pre1 新组（≠TARGETS_181 引用——ru/nx/abi 三字母断代禁复用
 *    判决）+跨组隔离腿（激活 pre1 后 181 字母 rv/abj 零钩）+双件同数组对象；
 * 5. 注入冒烟腿：逐件 ASM 合成实形（World 包装/GuiIngame/Minecraft 三件）
 *    transform 增长=四钩织入面可达实证；
 * 6. 专项钉值：XP 右移 aT/aU/aV/au/aC+increaseLevelM W+effectsMapF bP+
 *    PotionEffect add+饥饿 an/kb+xorb bg 新钉+hudDebugGateF D+invF e+
 *    entityClassG ki+healthF bx+itemClassG su；181 基线不回退腿（aX/aY/aZ/ay/aG、
 *    bR、ade、at、kc、E、as、kj、bz、sv、xorb null）。
 */
public class A2Table18Pre1FamilyTest {
    static int checks = 0;

    static void ok(boolean c, String n) {
        checks++;
        if (!c) {
            System.out.println("FAIL: " + n);
            throw new RuntimeException("check failed: " + n);
        }
    }

    static final String FP = "E:/4k/github-projects/MCWorldAgent/java/agent/registry/fingerprints/";

    /** {versionId, jarSha1, World类, IProg类, EP类, Gui类}。 */
    static final String[][] TWO = {
        {"b1.8-pre1-1", "81fe0f9ec4b1d9f861482e4bad2a076dd4ed3e44", "ru", "nx", "sz", "abi"},
        {"b1.8-pre1-2", "6789c69ede3aedf83b800c76bea56855d38a0afc", "ru", "nx", "sz", "abi"},
    };

    static byte[] synthWorld(String cls, String iprog) {
        ClassWriter cw = new ClassWriter(0);
        cw.visit(Opcodes.V1_6, Opcodes.ACC_PUBLIC, cls, null, "java/lang/Object", null);
        MethodVisitor mv = cw.visitMethod(Opcodes.ACC_PUBLIC, "a", "(L" + iprog + ";)V", null, null);
        mv.visitCode();
        mv.visitInsn(Opcodes.RETURN);
        mv.visitMaxs(2, 2);
        mv.visitEnd();
        cw.visitEnd();
        return cw.toByteArray();
    }

    static byte[] synthGui(String cls) {
        ClassWriter cw = new ClassWriter(0);
        cw.visit(Opcodes.V1_6, Opcodes.ACC_PUBLIC, cls, null, "java/lang/Object", null);
        MethodVisitor mv = cw.visitMethod(Opcodes.ACC_PUBLIC, "a", "(FZII)V", null, null);
        mv.visitCode();
        mv.visitInsn(Opcodes.RETURN);
        mv.visitMaxs(5, 5);
        mv.visitEnd();
        cw.visitEnd();
        return cw.toByteArray();
    }

    static byte[] synthMinecraft(String world, String ep) {
        ClassWriter cw = new ClassWriter(0);
        cw.visit(Opcodes.V1_6, Opcodes.ACC_PUBLIC, "net/minecraft/client/Minecraft", null,
                "java/lang/Object", null);
        MethodVisitor mv = cw.visitMethod(Opcodes.ACC_PUBLIC, "k", "()V", null, null);
        mv.visitCode();
        mv.visitInsn(Opcodes.RETURN);
        mv.visitMaxs(1, 1);
        mv.visitEnd();
        mv = cw.visitMethod(Opcodes.ACC_PUBLIC, "a",
                "(L" + world + ";Ljava/lang/String;L" + ep + ";)V", null, null);
        mv.visitCode();
        mv.visitInsn(Opcodes.RETURN);
        mv.visitMaxs(4, 4);
        mv.visitEnd();
        cw.visitEnd();
        return cw.toByteArray();
    }

    @SuppressWarnings("unchecked")
    public static void main(String[] a) throws Exception {
        // ---- 0. 负判决：裸 id 不收（launcher 目录只有 -1/-2 两件） ----
        ok(VersionRegistry.byVersionId("b1.8-pre1") == null, "b1.8-pre1 裸 id 不收");

        VersionTable t1 = null;
        for (int i = 0; i < TWO.length; i++) {
            String id = TWO[i][0];
            String sha = TWO[i][1];
            String wCls = TWO[i][2];
            String iprog = TWO[i][3];
            String epCls = TWO[i][4];
            String gui = TWO[i][5];
            // ---- 1. 注册三态 ----
            VersionTable t = VersionRegistry.byJarSha1(sha);
            ok(t != null && id.equals(t.versionId), id + " byJarSha1 反查");
            ok(t == VersionRegistry.byVersionId(id), id + " byVersionId 同表");
            ok(VersionRegistry.activate(id), id + " activate");
            ok("G3".equals(t.family), id + " family=G3");
            if (i == 0) {
                t1 = t;
            }
            // ---- 2. 98 ops 槽 vs 锚 JSON ----
            Map j = A2TableTest.obj(A2TableTest.parseJson(new String(
                    java.nio.file.Files.readAllBytes(new File(FP + id + ".json").toPath()),
                    "UTF-8")));
            ok(id.equals(A2TableTest.str(j.get("versionId"))), id + " JSON versionId 对榫");
            ok(sha.equals(A2TableTest.str(j.get("jarSha1"))), id + " JSON jarSha1 对榫");
            Map ops = A2TableTest.obj(j.get("ops"));
            int bc = 0;
            for (Object ko : ops.keySet()) {
                String key = (String) ko;
                if ("mobClasses".equals(key)) {
                    continue;
                }
                Object jv = ops.get(key);
                ok(jv == null ? A2TableTest.slot(t, key) == null
                        : jv.equals(A2TableTest.slot(t, key)), id + " ops " + key);
                bc++;
            }
            ok(bc == 98, id + " 98 槽 got " + bc);
            Map mobs = A2TableTest.obj(ops.get("mobClasses"));
            int mn = 0;
            for (Object mk : mobs.keySet()) {
                Object mv = mobs.get(mk);
                if (mv == null) {
                    ok(t.mobClasses.get(mk) == null, id + " mob " + mk + "=null 不登记");
                    continue;
                }
                ok(A2TableTest.str(mv).equals(t.mobClasses.get(mk)), id + " mob " + mk);
                mn++;
            }
            ok(mn == 8 && t.mobClasses.size() == 8, id + " mobClasses 8（mob 槽不登记）");
            // ---- 3. saveNullArgOk 守卫取证腿（javap @14/@30 两件同体实锤） ----
            ok(Boolean.TRUE.equals(t.saveNullArgOk), id + " saveNullArgOk=TRUE（守卫实锤）");
            // ---- 4. 钩组+跨组隔离 ----
            HookTargets.activate(id);
            HookTargets.Target[] wt = HookTargets.forClass(wCls);
            ok(wt != null && wt.length == 1 && wt[0].methodName.equals("a")
                    && wt[0].desc.equals("(L" + iprog + ";)V"), id + " SAVE_WORLD 组=" + wCls);
            HookTargets.Target[] mct = HookTargets.forClass("net/minecraft/client/Minecraft");
            ok(mct != null && mct.length == 2, id + " Minecraft 双钩命中");
            ok(HookTargets.forClass("rv").length == 0 && HookTargets.forClass("abj").length == 0,
                    id + " 181 字母 rv/abj 跨组零钩（独立映射带隔离）");
            // ---- 5. ASM 合成织入冒烟 ----
            byte[] w1 = new Transformers().transform(null, wCls, null, null, synthWorld(wCls, iprog));
            ok(w1 != null && w1.length > synthWorld(wCls, iprog).length, id + " SAVE_WORLD 织入增长");
            byte[] w2 = new Transformers().transform(null, gui, null, null, synthGui(gui));
            ok(w2 != null && w2.length > synthGui(gui).length, id + " HUD 织入增长");
            byte[] mcBase = synthMinecraft(wCls, epCls);
            byte[] w3 = new Transformers().transform(null, "net/minecraft/client/Minecraft",
                    null, null, mcBase);
            ok(w3 != null && w3.length > mcBase.length, id + " LOAD/RUN_TICK 织入增长");
        }
        // ---- 6. 专项钉值+基线不回退 ----
        // [L-65 七刀，账本 §73] TARGETS_181 退役=JSON 件组（groupFor fromTable 路）——
        // 原「数组引用不同」判决改为三断代锚不同形断言（ru/nx/abi vs rv/ny/abj 禁复用）。
        HookTargets.Target[] g181 = HookTargets.groupFor("b1.8.1");
        ok(g181 != null && g181.length == 4, "b1.8.1 JSON 组四目标在位（七刀 fromTable 路）");
        HookTargets.Target sw181 = null;
        HookTargets.Target hud181 = null;
        for (int x = 0; x < g181.length; x++) {
            if (HookTargets.SAVE_WORLD.equals(g181[x].hookId)) { sw181 = g181[x]; }
            if (HookTargets.HUD_RENDER.equals(g181[x].hookId)) { hud181 = g181[x]; }
        }
        ok(sw181 != null && "rv".equals(sw181.className) && "(Lny;)V".equals(sw181.desc)
                        && hud181 != null && "abj".equals(hud181.className),
                "b1.8.1 JSON 组=rv/ny/abj 锚（181 映射带）");
        ok("ru".equals(HookTargets.TARGETS_18pre1[0].className)
                        && "(Lnx;)V".equals(HookTargets.TARGETS_18pre1[0].desc)
                        && "abi".equals(HookTargets.TARGETS_18pre1[3].className),
                "TARGETS_18pre1 新组（ru/nx/abi 断代禁复用 181 判决）");
        VersionTable t2 = VersionRegistry.byVersionId("b1.8-pre1-2");
        ok(t2 != t1, "pre1-2 独立实例");
        ok("aT".equals(t2.xpF) && "aU".equals(t2.xpLevelF) && "aV".equals(t2.playerLevelF)
                && "au".equals(t2.scoreF) && "aC".equals(t2.xpCooldownF),
                "pre1-2 XP 右移等值 aT/aU/aV/au/aC");
        ok("ki".equals(t1.entityClassG) && "bx".equals(t1.healthF)
                && "D".equals(t1.hudDebugGateF) && "e".equals(t1.invF)
                && "su".equals(t1.itemClassG),
                "四断代钉 ki/bx/D/e+巧合同位 su");
        ok("W".equals(t1.increaseLevelM) && "bP".equals(t1.effectsMapF)
                && "add".equals(t1.potionEffectClassG) && "ud".equals(t1.potionClassG)
                && "bg".equals(t1.xpOrbClassG),
                "扩展面钉 W/bP/add/ud/xorb=bg 新钉");
        ok("an".equals(t1.foodStatsM) && "kb".equals(t1.foodStatsClassG)
                && "a".equals(t1.foodLevelF) && "p".equals(t1.gameTypeF),
                "饥饿/gamemode 面钉 an/kb/a/p");
        ok("(Ladd;)V".equals(t1.addEffectDesc) && "(III)V".equals(t1.potionEffectCtorDesc)
                && t1.clearEffectsM == null && t1.addXpM == null,
                "伴生 desc 面+181 同判 null 群");
        ok(Boolean.TRUE.equals(t1.capXp) && Boolean.TRUE.equals(t1.capEffect)
                && Boolean.TRUE.equals(t1.capHunger) && Boolean.TRUE.equals(t1.capWeather)
                && Boolean.TRUE.equals(t1.capGamemode) && Boolean.TRUE.equals(t1.capSleep)
                && Boolean.FALSE.equals(t1.hudXyzPaint),
                "capabilities 全量钉");
        VersionTable p181 = VersionRegistry.byVersionId("b1.8.1");
        ok("aX".equals(p181.xpF) && "aY".equals(p181.xpLevelF) && "aZ".equals(p181.playerLevelF)
                && "ay".equals(p181.scoreF) && "aG".equals(p181.xpCooldownF)
                && "bR".equals(p181.effectsMapF) && "ade".equals(p181.potionEffectClassG)
                && "at".equals(p181.foodStatsM) && "kc".equals(p181.foodStatsClassG)
                && "E".equals(p181.hudDebugGateF) && "as".equals(p181.invF)
                && "kj".equals(p181.entityClassG) && "bz".equals(p181.healthF)
                && "sv".equals(p181.itemClassG) && p181.xpOrbClassG == null,
                "181 基线不回退腿（扩展面原值+xpOrb 留 null 待后续批）");
        System.out.println("A2Table18Pre1FamilyTest PASS (" + checks + " checks)");
    }
}
