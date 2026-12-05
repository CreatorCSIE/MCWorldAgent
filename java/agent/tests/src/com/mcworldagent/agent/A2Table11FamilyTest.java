// [全覆盖批产 Alpha a1.1 子带批 2026-11-28 L-18] a1.1.0-1/-2+a1.1.2 三版内建表
// 对榫（仿 A2Table12FamilyTest 体例；TinyAnchor 直建终账锚双对榫）
package com.mcworldagent.agent;

import java.io.File;
import java.util.Map;

import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;

/**
 * Alpha a1.1 子带三版转正对榫：
 * 1. 注册三态（sha=锚 JSON 实算值）；
 * 2. 58 ops 槽逐槽 vs registry/fingerprints/<id>.json（含 null 槽）+mobClasses
 *    9 键（mob=ek concrete 在册）；
 * 3. 钩组：TARGETS_110（a1.1.0 两件 nt 断代）+a1.1.2→表 hookSpecs 承接
 *    （L-65 四刀 TARGETS_1121 退役，账本 §68）
 *    （nu 形）+跨组隔离（激活后 a1.2 字母 cx/nj 零钩）；
 * 4. ASM 合成织入冒烟（World 包装+ctor/GuiIngame/Minecraft 两参 LOAD）；
 * 5. a1.1.2 两 delta 腿（saveWorldDesc nu+pig mv）+a1.1.0 互查等值腿；
 * 6. alpha 缺位腿（caps 六面 FALSE+getbiome null+saveNullArgOk=null）+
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

    /** {versionId, jarSha1, IProg类}。 */
    static final String[][] THREE = {
        {"a1.1.0-1", "ea8db151ce4d1b2d4c60beb6ebc0abb65e8d7444", "nt"},
        {"a1.1.0-2", "66e8319d9b34662cdaf985ec3c1e0e926fcad46e", "nt"},
        {"a1.1.2", "f9b4b66f9c18bf4800d80f1c8865a837f92c6105", "nu"},
    };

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

    @SuppressWarnings("unchecked")
    public static void main(String[] a) throws Exception {
        VersionTable t110 = null;
        for (int i = 0; i < THREE.length; i++) {
            String id = THREE[i][0];
            String sha = THREE[i][1];
            String iprog = THREE[i][2];
            // ---- 1. 注册三态 ----
            VersionTable t = VersionRegistry.byJarSha1(sha);
            ok(t != null && id.equals(t.versionId), id + " byJarSha1 反查");
            ok(t == VersionRegistry.byVersionId(id), id + " byVersionId 同表");
            ok(VersionRegistry.activate(id), id + " activate");
            ok("G3".equals(t.family), id + " family=G3");
            if (i == 0) {
                t110 = t;
            }
            // ---- 2. 58 ops 槽 vs 锚 JSON ----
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
            ok(bc == 58, id + " 58 槽 got " + bc);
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
            ok(mn == 9 && t.mobClasses.size() == 9, id + " mobClasses 9（mob=ek 在册）");
            ok("ek".equals(t.mobClasses.get("mob")), id + " mob=ek concrete 专项钉");
            // ---- 3. 钩组+跨组隔离 ----
            HookTargets.activate(id);
            HookTargets.Target[] wt = HookTargets.forClass("cn");
            ok(wt != null && wt.length == 2, id + " World 双钩（SAVE+WORLD_CTOR）");
            ok(wt[0].desc.equals("(L" + iprog + ";)V"), id + " SAVE_WORLD desc=" + iprog);
            HookTargets.Target[] mct = HookTargets.forClass("net/minecraft/client/Minecraft");
            ok(mct != null && mct.length == 2, id + " Minecraft 双钩（两参 LOAD）");
            ok(mct[0].desc.equals("(Lcn;Ljava/lang/String;)V")
                    || mct[1].desc.equals("(Lcn;Ljava/lang/String;)V"),
                    id + " LOAD_WORLD 两参形钉");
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
            // ---- 5. alpha 缺位腿 ----
            ok(t.capSleep == Boolean.FALSE && t.capXp == Boolean.FALSE
                    && t.capEffect == Boolean.FALSE && t.capHunger == Boolean.FALSE
                    && t.capWeather == Boolean.FALSE && t.capGamemode == Boolean.FALSE,
                    id + " caps 六面 FALSE");
            ok(t.saveNullArgOk == null, id + " saveNullArgOk 未钉 null");
            ok(t.biomeNameF == null && t.biomeWcmM == null && t.biomeAtM == null,
                    id + " 群系三面 null（getbiome UNSUPPORTED 随表）");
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
        VersionTable t1121 = VersionRegistry.byVersionId("a1.1.2_01");
        ok("kh".equals(t1121.entityClassG) && "(Lnu;)V".equals(t1121.saveWorldDesc)
                && "E".equals(t1121.healthF) && "aW".equals(t1121.iframesF)
                && "ek".equals(t1121.mobClasses.get("mob")),
                "a1.1.2_01 基线不回退腿");
        System.out.println("A2Table11FamilyTest PASS (" + checks + " checks)");
    }
}
