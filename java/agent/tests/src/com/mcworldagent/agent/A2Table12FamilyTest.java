// [全覆盖批产 Alpha a1.2 子带批 2026-11-28 L-17] a1.2.3 系四件+a1.2.5 五版
// 内建表对榫（仿 A2Table18Pre1FamilyTest 体例；TinyAnchor 直建终账锚双对榫）
package com.mcworldagent.agent;

import java.io.File;
import java.util.Map;

import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;

/**
 * Alpha a1.2 子带五版转正对榫：
 * 1. 注册三态（sha=锚 JSON 实算值）+留案负判决（a1.2.3_05/a1.2.4_01/a1.2.2-1
 *    无 tiny 未转正=BY_ID/BY_SHA1 双 null；a1.2.6 老 B5 锚保留不覆盖）；
 * 2. 61 ops 槽逐槽 vs registry/fingerprints/<id>.json（含 null 槽；另 mobClasses
 *    9 键（mob=fb concrete 在册——beta 带 mob:null 断代反向专项腿）；
 * 3. 钩组：TARGETS_123（四件同数组）/TARGETS_125 独立（pt/nk 两 delta）+
 *    WORLD_CTOR 五元组+跨组隔离（激活后 a1.2.0 字母 cu/mz 零钩）；
 * 4. ASM 合成织入冒烟（World 包装+ctor/GuiIngame/Minecraft 三件实形）；
 * 5. alpha 结构缺位腿：capSleep/capXp/capEffect/capHunger/capWeather/
 *    capGamemode=FALSE+saveNullArgOk=null（禁假绿）+hud 四槽 null；
 * 6. a1.2.0 基线不回退腿（L-65 五刀起=JSON 表值 lk/cu/ph/mz，账本 §71）。
 */
public class A2Table12FamilyTest {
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
    static final String[][] FIVE = {
        {"a1.2.3", "f4be258122cb62208b350cd2068685ad859bb447", "cx", "ps", "ea", "nj"},
        {"a1.2.3_01", "1d46e65022f3a7cf4b8ad30ee5a8d52b3b2b9486", "cx", "ps", "ea", "nj"},
        {"a1.2.3_02", "dc61158e1df763f87483abb6ab540dc1c42e63c4", "cx", "ps", "ea", "nj"},
        {"a1.2.3_04", "7f60cb9d0d40af20001d15287b78aa26a217a910", "cx", "ps", "ea", "nj"},
        {"a1.2.5", "f48c7b6442ad8d01099ecee1c7c7332f1b1a80da", "cx", "pt", "ea", "nk"},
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

    static byte[] synthMinecraft(String world, String ep) {
        ClassWriter cw = new ClassWriter(0);
        cw.visit(Opcodes.V1_6, Opcodes.ACC_PUBLIC, "net/minecraft/client/Minecraft", null,
                "java/lang/Object", null);
        MethodVisitor mv = cw.visitMethod(Opcodes.ACC_PUBLIC, "i", "()V", null, null);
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
        // ---- 0. 留案负判决 ----
        String[] open = {"a1.2.3_05", "a1.2.4_01", "a1.2.2-1", "a1.2.2-2", "a1.2.1_01"};
        for (int i = 0; i < open.length; i++) {
            ok(VersionRegistry.byVersionId(open[i]) == null, open[i] + " 留案 BY_ID null");
        }
        // a1.2.6=老 B5 锚保留（非内建表）
        ok(VersionRegistry.byVersionId("a1.2.6") == null, "a1.2.6 老锚保留不覆盖");

        VersionTable t123 = null;
        for (int i = 0; i < FIVE.length; i++) {
            String id = FIVE[i][0];
            String sha = FIVE[i][1];
            String wCls = FIVE[i][2];
            String iprog = FIVE[i][3];
            String epCls = FIVE[i][4];
            String gui = FIVE[i][5];
            // ---- 1. 注册三态 ----
            VersionTable t = VersionRegistry.byJarSha1(sha);
            ok(t != null && id.equals(t.versionId), id + " byJarSha1 反查");
            ok(t == VersionRegistry.byVersionId(id), id + " byVersionId 同表");
            ok(VersionRegistry.activate(id), id + " activate");
            ok("G3".equals(t.family), id + " family=G3");
            if (i == 0) {
                t123 = t;
            }
            // ---- 2. 62 ops 槽 vs 锚 JSON ----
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
            ok(bc == 61, id + " 61 槽 got " + bc);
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
            ok(mn == 9 && t.mobClasses.size() == 9, id + " mobClasses 9（mob=fb 在册）");
            ok("fb".equals(t.mobClasses.get("mob")), id + " mob=fb concrete 专项钉");
            // ---- 3. 钩组+跨组隔离 ----
            HookTargets.activate(id);
            HookTargets.Target[] wt = HookTargets.forClass(wCls);
            ok(wt != null && wt.length == 2, id + " World 双钩（SAVE+WORLD_CTOR）");
            HookTargets.Target[] mct = HookTargets.forClass("net/minecraft/client/Minecraft");
            ok(mct != null && mct.length == 2, id + " Minecraft 双钩命中");
            ok(HookTargets.forClass("cu").length == 0 && HookTargets.forClass("mz").length == 0,
                    id + " a1.2.0 字母 cu/mz 跨组零钩");
            // ---- 4. ASM 合成织入冒烟 ----
            byte[] w1 = new Transformers().transform(null, wCls, null, null, synthWorld(wCls, iprog));
            ok(w1 != null && w1.length > synthWorld(wCls, iprog).length, id + " SAVE/CTOR 织入增长");
            byte[] w2 = new Transformers().transform(null, gui, null, null, synthGui(gui));
            ok(w2 != null && w2.length > synthGui(gui).length, id + " HUD 织入增长");
            byte[] mcBase = synthMinecraft(wCls, epCls);
            byte[] w3 = new Transformers().transform(null, "net/minecraft/client/Minecraft",
                    null, null, mcBase);
            ok(w3 != null && w3.length > mcBase.length, id + " LOAD/RUN_TICK 织入增长");
            // ---- 5. alpha 结构缺位腿 ----
            ok(t.capSleep == Boolean.FALSE && t.capXp == Boolean.FALSE
                    && t.capEffect == Boolean.FALSE && t.capHunger == Boolean.FALSE
                    && t.capWeather == Boolean.FALSE && t.capGamemode == Boolean.FALSE,
                    id + " caps 六面 FALSE（alpha 结构缺位实钉）");
            ok(t.saveNullArgOk == null, id + " saveNullArgOk 未钉 null（禁假绿）");
            ok(t.hudPlayerF == null && t.hudFontF == null && t.hudSettingsF == null
                    && t.hudDebugGateF == null && t.getWorldInfoM == null
                    && t.invGetM == null && t.teBurnF == null,
                    id + " hud/WorldInfo/TE 缺位 null 群");
        }
        // ---- 6. a1.2.5 delta+基线不回退 ----
        VersionTable t125 = VersionRegistry.byVersionId("a1.2.5");
        ok("lv".equals(t125.entityClassG) && "(Lpt;)V".equals(t125.saveWorldDesc)
                && "oo".equals(t125.mobClasses.get("pig"))
                && "ns".equals(t125.mobClasses.get("zombie")),
                "a1.2.5 三 delta 钉（lv/pt/oo+ns）");
        ok(HookTargets.TARGETS_125 != HookTargets.TARGETS_123, "TARGETS_125 独立组");
        ok(HookTargets.TARGETS_123.length == 5 && HookTargets.TARGETS_125.length == 5,
                "两组各五元组（含 WORLD_CTOR）");
        HookTargets.activate("a1.2.3");
        ok(HookTargets.forClass("nj").length == 1 && HookTargets.forClass("nk").length == 0,
                "a1.2.3 组 nj 命中 nk 零钩（四件同组互斥腿）");
        HookTargets.activate("a1.2.5");
        ok(HookTargets.forClass("nk").length == 1 && HookTargets.forClass("nj").length == 0,
                "a1.2.5 组 nk 命中 nj 零钩");
        VersionTable p120 = VersionRegistry.byVersionId("a1.2.0");
        ok("lk".equals(p120.entityClassG) && "(Lph;)V".equals(p120.saveWorldDesc)
                && "ap".equals(p120.posXF) && "aW".equals(p120.iframesF)
                && "dr".equals(p120.itemClassG) && "ex".equals(p120.mobClasses.get("mob")),
                "a1.2.0 基线不回退腿");
        System.out.println("A2Table12FamilyTest PASS (" + checks + " checks)");
    }
}
