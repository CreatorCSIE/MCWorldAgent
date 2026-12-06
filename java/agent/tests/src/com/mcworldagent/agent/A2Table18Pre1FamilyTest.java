// [全覆盖批产 2026-11-28 b1.8-pre1 取证批 L-16] b1.8-pre1-1/-2 两件内建表对榫
// （仿 A2Table17FamilyTest 体例；TinyAnchor 直建终账锚双对榫+L-14 留案翻正判决
// 固化+跨组零钩隔离腿；[L-65 十二刀 2026-12-06] build18pre1/derive18pre1_2+
// TARGETS_18pre1 硬编码退役（账本 §78）——本测改轨运行时 JSON（mca-runtime-v1）
// 对榫，仿 A2Table16Test 十刀体例）
package com.mcworldagent.agent;

import java.io.File;
import java.util.Map;

import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;

/**
 * b1.8-pre1 两件转正对榫（L-65 十二刀改轨，账本 §78）：
 * 1. 注册三态（sha=运行时 JSON 实算值）+负判决（b1.8-pre1 裸 id 不收=launcher
 *    目录只有 -1/-2 两件；a1.2.6=gap265 收口批旧锚转写 runtime 件，账本二卷 §96）；
 * 2. ops 98 键全扫 vs registry/fingerprints/<id>.json（mca-runtime-v1 运行时件，
 *    缺槽=键缺席协议形态）+mobs 顶层 8 键（mob 槽不登记=EntityCreature tz 抽象
 *    两件 javap 实锤，L-14 说法翻正判决固化）；
 * 3. 钩组=groupFor fromTable JSON 路（TARGETS_18pre1 退役；ru/nx/abi 独立映射带
 *    钉+json:id:KEY label）+跨组隔离（激活后 181 字母 rv/abj 零钩）；
 * 4. ASM 合成织入冒烟（World 包装/GuiIngame/Minecraft 三件实形）；
 * 5. 专项钉值+基线不回退腿（七刀 fromTable 路 181 组对照+四断代/XP 右移/
 *    扩展面/饥饿面/伴生 desc/capabilities 全量钉，判决原文=件 provenance）。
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

    static String str(Object o) {
        return A2TableTest.str(o);
    }

    @SuppressWarnings("unchecked")
    static Map<String, Object> obj(Object o) {
        return A2TableTest.obj(o);
    }

    static Object slot(VersionTable t, String name) throws Exception {
        return A2TableTest.slot(t, name);
    }

    /** JSON 值（String/Boolean/Number，测试侧解析器数字=Double）与表槽值等值归一比较。 */
    static boolean same(Object jv, Object lv) {
        if (lv instanceof Integer && jv instanceof Number) {
            return ((Number) jv).intValue() == ((Integer) lv).intValue();
        }
        return jv != null && jv.equals(lv);
    }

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

    /** 按 hookId 找 Target（fromTable 键升序≠旧数组原序，勿按位索引）。 */
    static HookTargets.Target byId(HookTargets.Target[] ts, String hookId) {
        for (int i = 0; i < ts.length; i++) {
            if (hookId.equals(ts[i].hookId)) {
                return ts[i];
            }
        }
        return null;
    }

    @SuppressWarnings("unchecked")
    public static void main(String[] a) throws Exception {
        // ---- 0. 负判决：裸 id 不收（launcher 目录只有 -1/-2 两件） ----
        ok(VersionRegistry.byVersionId("b1.8-pre1") == null, "b1.8-pre1 裸 id 不收");
        // [gap265 更正，账本二卷 §96] a1.2.6 已由旧 B5 锚转写 runtime 件（本断言随转写翻正）
        ok(VersionRegistry.byVersionId("a1.2.6") != null, "a1.2.6 runtime 转写件在册");

        VersionTable t1 = null;
        for (int i = 0; i < TWO.length; i++) {
            String id = TWO[i][0];
            String sha = TWO[i][1];
            String wCls = TWO[i][2];
            String iprog = TWO[i][3];
            String epCls = TWO[i][4];
            String gui = TWO[i][5];
            // ---- 1. 注册三态（JSON 装载路）----
            VersionTable t = VersionRegistry.byJarSha1(sha);
            ok(t != null && id.equals(t.versionId), id + " byJarSha1 反查");
            ok(t == VersionRegistry.byVersionId(id), id + " byVersionId 同表");
            ok(VersionRegistry.activate(id), id + " activate");
            ok("G3".equals(t.family), id + " family=G3");
            if (i == 0) {
                t1 = t;
            }
            // ---- 2. 运行时件 ops 100 键全扫+mobs 8（[§89] hudPaintY0=116/[§89b] hudSeedPaint=false 入谱） ----
            Map j = A2TableTest.obj(A2TableTest.parseJson(new String(
                    java.nio.file.Files.readAllBytes(new File(FP + id + ".json").toPath()),
                    "UTF-8")));
            ok("mca-runtime-v1".equals(str(j.get("schema"))), id + " runtime schema");
            ok(id.equals(str(j.get("versionId"))), id + " JSON versionId 对榫");
            ok(sha.equals(str(j.get("jarSha1"))), id + " JSON jarSha1 对榫");
            ok("live".equals(str(j.get("status"))), id + " status live");
            Map ops = obj(j.get("ops"));
            ok(ops.size() == 100, id + " ops 100 keys got " + ops.size());
            int bc = 0;
            for (Object ko : ops.keySet()) {
                String key = (String) ko;
                ok(same(ops.get(key), slot(t, key)), id + " ops " + key);
                bc++;
            }
            ok(bc == 100, id + " 100 槽 compared got " + bc);
            Map mobs = obj(j.get("mobs"));
            ok(mobs.size() == 8 && t.mobClasses.size() == 8, id + " mobClasses 8（mob 槽不登记）");
            for (Object mk : mobs.keySet()) {
                ok(str(mobs.get(mk)).equals(t.mobClasses.get(mk)), id + " mob " + mk);
            }
            ok(!mobs.containsKey("mob") && !t.mobClasses.containsKey("mob"),
                    id + " mob 槽不在册（EntityCreature 抽象判决）");
            // ---- 3. saveNullArgOk 守卫取证腿（javap @14/@30 两件同体实锤） ----
            ok(Boolean.TRUE.equals(t.saveNullArgOk), id + " saveNullArgOk=TRUE（守卫实锤）");
            ok(Boolean.TRUE.equals(ops.get("saveNullArgOk")), id + " saveNullArgOk=true 入谱");
            // ---- 4. 钩组=groupFor fromTable JSON 路+json label+跨组隔离 ----
            Map hooks = obj(j.get("hooks"));
            ok(hooks.size() == 4, id + " hooks 4 got " + hooks.size());
            HookTargets.activate(id);
            HookTargets.Target[] wt = HookTargets.forClass(wCls);
            ok(wt != null && wt.length == 1 && wt[0].methodName.equals("a")
                    && wt[0].desc.equals("(L" + iprog + ";)V"), id + " SAVE_WORLD 组=" + wCls);
            ok(("json:" + id + ":SAVE_WORLD").equals(wt[0].label), id + " SAVE json label");
            HookTargets.Target[] mct = HookTargets.forClass("net/minecraft/client/Minecraft");
            ok(mct != null && mct.length == 2, id + " Minecraft 双钩命中");
            HookTargets.Target lw = byId(mct, HookTargets.LOAD_WORLD);
            ok(lw != null && lw.desc.equals("(L" + wCls + ";Ljava/lang/String;L" + epCls + ";)V")
                    && lw.injectMode == HookTargets.EXIT, id + " LOAD_WORLD 三参 EXIT 判决 B");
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
        // ---- 6. 专项钉值+基线不回退（十二刀 fromTable 路对照） ----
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
        HookTargets.Target[] gp = HookTargets.groupFor("b1.8-pre1-1");
        HookTargets.Target swp = byId(gp, HookTargets.SAVE_WORLD);
        HookTargets.Target hudp = byId(gp, HookTargets.HUD_RENDER);
        ok(swp != null && "ru".equals(swp.className) && "(Lnx;)V".equals(swp.desc)
                        && hudp != null && "abi".equals(hudp.className),
                "pre1 JSON 组=ru/nx/abi 断代禁复用 181 判决");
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
