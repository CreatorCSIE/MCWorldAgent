// [全覆盖批产 Alpha a1.1 子带批 2026-11-28 L-18] a1.1.0-1/-2+a1.1.2 三版内建表
// 对榫（仿 A2Table12FamilyTest 体例；TinyAnchor 直建终账锚双对榫；
// [L-65 十一刀 2026-12-06] build110/derive1102/build112+TARGETS_110 硬编码退役
// （账本 §77）——本测改轨运行时 JSON（mca-runtime-v1）对榫，仿 A2Table16Test
// 十刀体例；a1.1.2 钩组=件 hooks 段承接（表 hookSpecs 路，四刀先例））
package com.mcworldagent.agent;

import java.io.File;
import java.util.Map;

import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;

/**
 * Alpha a1.1 子带三版转正对榫（L-65 十一刀改轨，账本 §77）：
 * 1. 注册三态（sha=运行时 JSON 实算值）；
 * 2. ops 57 键全扫 vs registry/fingerprints/<id>.json（mca-runtime-v1 运行时件，
 *    缺槽=键缺席协议形态；[§85] HUD 链四槽 g/o/y+门已入谱）+mobs 顶层 9 键（mob=ek concrete 在册）；
 * 3. 钩组=groupFor fromTable JSON 路（TARGETS_110 退役；nt/nu 断代钉
 *    +两参 LOAD_WORLD ENTRY+json:id:KEY label）+跨组隔离（激活后 a1.2 字母 cx/nj 零钩）；
 * 4. ASM 合成织入冒烟（World 包装+ctor/GuiIngame/Minecraft 两参 LOAD）；
 * 5. a1.1.2 两 delta 腿（saveWorldDesc nu+pig mv）+a1.1.0 互查等值腿；
 * 6. alpha 缺位腿（caps 六面 FALSE+getbiome null 键缺席双查+saveNullArgOk=null）+
 *    a1.1.2_01 基线不回退腿。
 */
public class A2Table11FamilyTest {
    static int checks = 0;

    static void ok(boolean c, String n) {
        checks++;
        if (!c) {
            System.out.println("FAIL: " + n);
            throw new RuntimeException("check failed: " + n);
        }
    }

    static final String FP = "E:/4k/github-projects/MCWorldAgent/java/agent/registry/fingerprints/";

    /** {versionId, jarSha1, IProg类, HUD门}（[§85] a1.1.0 带=切换制 fr.d；
     *  a1.1.2=按住 F3 制（lu@923 isKeyDown(61)，a1.1.1 起形态））。 */
    static final String[][] THREE = {
        {"a1.1.0-1", "ea8db151ce4d1b2d4c60beb6ebc0abb65e8d7444", "nt", "d"},
        {"a1.1.0-2", "66e8319d9b34662cdaf985ec3c1e0e926fcad46e", "nt", "d"},
        {"a1.1.2", "f9b4b66f9c18bf4800d80f1c8865a837f92c6105", "nu", "F3"},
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
        MethodVisitor mv = cw.visitMethod(Opcodes.ACC_PUBLIC, "<init>",
                "(Ljava/io/File;Ljava/lang/String;)V", null, null);
        mv.visitCode();
        mv.visitVarInsn(Opcodes.ALOAD, 0);
        mv.visitMethodInsn(Opcodes.INVOKESPECIAL, "java/lang/Object", "<init>", "()V", false);
        mv.visitInsn(Opcodes.RETURN);
        mv.visitMaxs(3, 3);
        mv.visitEnd();
        mv = cw.visitMethod(Opcodes.ACC_PUBLIC, "a", "(L" + iprog + ";)V", null, null);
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

    static byte[] synthMinecraft(String world) {
        ClassWriter cw = new ClassWriter(0);
        cw.visit(Opcodes.V1_6, Opcodes.ACC_PUBLIC, "net/minecraft/client/Minecraft", null,
                "java/lang/Object", null);
        MethodVisitor mv = cw.visitMethod(Opcodes.ACC_PUBLIC, "i", "()V", null, null);
        mv.visitCode();
        mv.visitInsn(Opcodes.RETURN);
        mv.visitMaxs(1, 1);
        mv.visitEnd();
        mv = cw.visitMethod(Opcodes.ACC_PUBLIC, "a",
                "(L" + world + ";Ljava/lang/String;)V", null, null);
        mv.visitCode();
        mv.visitInsn(Opcodes.RETURN);
        mv.visitMaxs(3, 3);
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
        VersionTable t110 = null;
        for (int i = 0; i < THREE.length; i++) {
            String id = THREE[i][0];
            String sha = THREE[i][1];
            String iprog = THREE[i][2];
            // ---- 1. 注册三态（JSON 装载路）----
            VersionTable t = VersionRegistry.byJarSha1(sha);
            ok(t != null && id.equals(t.versionId), id + " byJarSha1 反查");
            ok(t == VersionRegistry.byVersionId(id), id + " byVersionId 同表");
            ok(VersionRegistry.activate(id), id + " activate");
            ok("G3".equals(t.family), id + " family=G3");
            if (i == 0) {
                t110 = t;
            }
            // ---- 2. 运行时件 ops 57 键全扫+mobs 9 ----
            Map j = A2TableTest.obj(A2TableTest.parseJson(new String(
                    java.nio.file.Files.readAllBytes(new File(FP + id + ".json").toPath()),
                    "UTF-8")));
            ok("mca-runtime-v1".equals(str(j.get("schema"))), id + " runtime schema");
            ok(id.equals(str(j.get("versionId"))), id + " JSON versionId 对榫");
            ok(sha.equals(str(j.get("jarSha1"))), id + " JSON jarSha1 对榫");
            ok("live".equals(str(j.get("status"))), id + " status live");
            Map ops = obj(j.get("ops"));
            ok(ops.size() == 57, id + " ops 57 keys got " + ops.size());
            int bc = 0;
            for (Object ko : ops.keySet()) {
                String key = (String) ko;
                ok(same(ops.get(key), slot(t, key)), id + " ops " + key);
                bc++;
            }
            ok(bc == 57, id + " 57 槽 compared got " + bc);
            Map mobs = obj(j.get("mobs"));
            ok(mobs.size() == 9 && t.mobClasses.size() == 9, id + " mobClasses 9（mob=ek 在册）");
            for (Object mk : mobs.keySet()) {
                ok(str(mobs.get(mk)).equals(t.mobClasses.get(mk)), id + " mob " + mk);
            }
            ok("ek".equals(t.mobClasses.get("mob")), id + " mob=ek concrete 专项钉");
            // ---- 3. 钩组=groupFor fromTable JSON 路+json label+跨组隔离 ----
            Map hooks = obj(j.get("hooks"));
            ok(hooks.size() == 5, id + " hooks 5 got " + hooks.size());
            HookTargets.activate(id);
            HookTargets.Target[] grp = HookTargets.groupFor(id);
            ok(grp != null && grp.length == 5, id + " groupFor JSON 路五元组");
            HookTargets.Target[] wt = HookTargets.forClass("cn");
            ok(wt != null && wt.length == 2, id + " World 双钩（SAVE+WORLD_CTOR）");
            HookTargets.Target sv = byId(wt, HookTargets.SAVE_WORLD);
            ok(sv != null && sv.desc.equals("(L" + iprog + ";)V"), id + " SAVE_WORLD desc=" + iprog);
            if (sv != null) {
                ok(("json:" + id + ":SAVE_WORLD").equals(sv.label), id + " SAVE json label");
                ok(sv.injectMode == HookTargets.ENTRY, id + " SAVE ENTRY");
            }
            HookTargets.Target[] mct = HookTargets.forClass("net/minecraft/client/Minecraft");
            ok(mct != null && mct.length == 2, id + " Minecraft 双钩（两参 LOAD）");
            HookTargets.Target lw = byId(mct, HookTargets.LOAD_WORLD);
            ok(lw != null && lw.desc.equals("(Lcn;Ljava/lang/String;)V")
                    && lw.injectMode == HookTargets.ENTRY, id + " LOAD_WORLD 两参形 ENTRY");
            ok(HookTargets.forClass("cx").length == 0 && HookTargets.forClass("nj").length == 0,
                    id + " a1.2 字母 cx/nj 跨组零钩");
            // ---- 4. ASM 合成织入冒烟 ----
            byte[] w1 = new Transformers().transform(null, "cn", null, null, synthWorld("cn", iprog));
            ok(w1 != null && w1.length > synthWorld("cn", iprog).length, id + " SAVE/CTOR 织入增长");
            byte[] w2 = new Transformers().transform(null, "lu", null, null, synthGui("lu"));
            ok(w2 != null && w2.length > synthGui("lu").length, id + " HUD 织入增长");
            byte[] mcBase = synthMinecraft("cn");
            byte[] w3 = new Transformers().transform(null, "net/minecraft/client/Minecraft",
                    null, null, mcBase);
            ok(w3 != null && w3.length > mcBase.length, id + " LOAD/RUN_TICK 织入增长");
            // ---- 5. alpha 缺位腿（键缺席+表值 null 双查）----
            ok(t.capSleep == Boolean.FALSE && t.capXp == Boolean.FALSE
                    && t.capEffect == Boolean.FALSE && t.capHunger == Boolean.FALSE
                    && t.capWeather == Boolean.FALSE && t.capGamemode == Boolean.FALSE,
                    id + " caps 六面 FALSE");
            ok(t.saveNullArgOk == null, id + " saveNullArgOk 未钉 null");
            ok(!ops.containsKey("saveNullArgOk"), id + " saveNullArgOk 键缺席");
            ok(t.biomeNameF == null && t.biomeWcmM == null && t.biomeAtM == null,
                    id + " 群系三面 null（getbiome UNSUPPORTED 随表）");
            ok(!ops.containsKey("biomeNameF") && !ops.containsKey("getWorldInfoM"),
                    id + " 缺位槽键缺席");
            // [§85 HUD 缺口批] 链四槽实钉腿（javap：Minecraft g=bi/o=kd/y=fr；
            // 门 a1.1.0 带=fr.d 切换制、a1.1.2=F3 按住制哨兵）+误钉 false 翻案
            ok("g".equals(t.hudPlayerF) && "o".equals(t.hudFontF)
                    && "y".equals(t.hudSettingsF)
                    && THREE[i][3].equals(t.hudDebugGateF),
                    id + " HUD 四槽实钉 " + THREE[i][3]);
            ok(t.hudXyzPaint == null && !ops.containsKey("hudXyzPaint"),
                    id + " hudXyzPaint 误钉翻案（键缺席=绘制）");
        }
        // ---- 6. delta/互查/复用/基线腿 ----
        VersionTable t1102 = VersionRegistry.byVersionId("a1.1.0-2");
        ok(t1102 != t110 && "(Lnt;)V".equals(t1102.saveWorldDesc)
                && "mu".equals(t1102.mobClasses.get("pig")),
                "a1.1.0-2 与 -1 等值（同映射两构建）");
        VersionTable t112 = VersionRegistry.byVersionId("a1.1.2");
        ok("(Lnu;)V".equals(t112.saveWorldDesc) && "mv".equals(t112.mobClasses.get("pig"))
                && "kh".equals(t112.entityClassG),
                "a1.1.2 两 delta 钉（nu+mv）");
        // a1.1.2 钩组=件 hooks 段（与 a1.1.2_01 件同值五钩，nu 形）
        HookTargets.activate("a1.1.2");
        HookTargets.Target sv112 = byId(HookTargets.forClass("cn"), HookTargets.SAVE_WORLD);
        ok(sv112 != null && "(Lnu;)V".equals(sv112.desc), "a1.1.2 SAVE nu 形回 1121");
        VersionTable t1121 = VersionRegistry.byVersionId("a1.1.2_01");
        ok("kh".equals(t1121.entityClassG) && "(Lnu;)V".equals(t1121.saveWorldDesc)
                && "E".equals(t1121.healthF) && "aW".equals(t1121.iframesF)
                && "ek".equals(t1121.mobClasses.get("mob")),
                "a1.1.2_01 基线不回退腿");
        System.out.println("A2Table11FamilyTest PASS (" + checks + " checks)");
    }
}
