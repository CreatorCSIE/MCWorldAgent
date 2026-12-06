// [全覆盖批产 b1.9-pre 带批 2026-11-28] b1.9-pre 带内建表对榫（仿
// A2Table18FamilyTest 体例——本带=逐版独立混淆映射，TinyAnchor 直建+SlotVerify
// 继承（仅 1350）双路产线；pre4 留案不收=表侧负判决；pre6=无 tiny 直建批
// 2026-11-29 转正入 FOUR）
package com.mcworldagent.agent;

import java.io.File;
import java.util.Map;

import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;

/**
 * b1.9-pre1/pre3-1402/pre3-1350/pre5/pre6 五版转正对榫：
 * 1. 注册三态：BY_SHA1 反查+BY_ID 同表+activate（sha=锚 JSON 实算值=在库 jar
 *    Get-FileHash 双路一致）；pre4-1415/1434 负判决=无 tiny 无同映射邻件
 *    留案不收（BY_SHA1/BY_ID 必 null）；pre6=无 tiny（pre5 锚+实 jar 结构
 *    匹配直建，整体重映射禁借 pre5 表）2026-11-29 留案翻正；
 * 2. ops 全谱逐槽 vs registry/fingerprints/<id>.json（mca-runtime-v1 非 null
 *    键谱，L-65 八刀换轨）+顶层 mobs 8/9 键——TinyAnchor/继承转写零漂移实证；
 * 3. 带内关键钉值/断代腿：pre1 xp 双 level 互换面（aZ/aY vs 181 aY/aZ 禁抄）+
 *    healthF=bz/iframesF=aa 与 181 巧合同位；pre3-1402 药水链 12 槽=最小表活体
 *    钉值全等（TinyAnchor 独立路数交叉）+saveNullArgOk TRUE 撤账；pre3-1350
 *    单源派生=全槽等值 1402+独立实例；pre5 两真结构断代（xpLevelF=null/
 *    clearEffectsM=null）+xpF 别名面（totalXP→aX）；
 * 4. 钩组：全部=JSON fromTable 路（L-65 八刀 TARGETS_19pre* 退役），
 *    SAVE/HUD 八字段+json label 腿逐版；1350 组=groupFor 自载全谱；
 * 5. 注入冒烟腿：逐版 ASM 合成实形（World 包装/GuiIngame/Minecraft 三件）
 *    transform 增长=四钩织入面可达实证（本带逐版字母不同，不复用他带 a2out）。
 */
public class A2Table19PreFamilyTest {
    static int checks = 0;

    static void ok(boolean c, String n) {
        checks++;
        if (!c) {
            System.out.println("FAIL: " + n);
            throw new RuntimeException("check failed: " + n);
        }
    }

    static final String FP = "E:/4k/github-projects/MCWorldAgent/java/agent/registry/fingerprints/";

    /** L-65 八刀反射转写实测 ops 键谱数（与 FOUR 行对齐；[§89b] hudSeedPaint=false
     *  入谱，五件各 +1）。 */
    static final int[] OPS_EXP = {102, 114, 114, 100, 100};

    /** JSON 值（String/Boolean/Number，测试侧解析器数字=Double）与表槽值等值归一比较。 */
    static boolean same(Object jv, Object lv) {
        if (lv instanceof Integer && jv instanceof Number) {
            return ((Number) jv).intValue() == ((Integer) lv).intValue();
        }
        return jv != null && jv.equals(lv);
    }

    /** {versionId, jarSha1, World类, IProg类, EP类, Gui类, 钩组名}。 */
    static final String[][] FOUR = {
        {"b1.9-pre1", "fdeef0129af130aa00702e53c37c5c4029b7d50e", "td", "oz", "ui", "add", "19pre1"},
        {"b1.9-pre3-1402", "5b7fe76a602b7511c97740e36dc25040ccb6e76b", "uc", "pr", "vj", "aeo", "19pre3"},
        {"b1.9-pre3-1350", "21d02c8bbf3bc35e7dc7909808147f8a01126811", "uc", "pr", "vj", "aeo", "19pre3"},
        {"b1.9-pre5", "e109b297d2c4ee7a0bd6aed72f38f7e3185654cf", "uu", "qe", "wd", "afl", "19pre5"},
        {"b1.9-pre6", "f0983e65cd1c0768b0d1fec471ce4f69173b8126", "uy", "qi", "wh", "afq", "19pre6"},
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
        // ---- 0. 留案负判决：pre4 不收（pre6 已翻正入 FOUR） ----
        ok(VersionRegistry.byVersionId("b1.9-pre4") == null, "pre4 不收（无 tiny 无同映射邻件）");
        ok(VersionRegistry.byJarSha1("5c4831d9705f2e00e3cd993e89b822636492932a") == null,
                "pre4/pre4-2 双目录单件 sha 不命中（留案，inventory L87-88 对榫）");

        VersionTable t1402 = null;
        for (int i = 0; i < FOUR.length; i++) {
            String id = FOUR[i][0];
            String sha = FOUR[i][1];
            String wCls = FOUR[i][2];
            String iprog = FOUR[i][3];
            String epCls = FOUR[i][4];
            String gui = FOUR[i][5];
            // ---- 1. 注册三态 ----
            VersionTable t = VersionRegistry.byJarSha1(sha);
            ok(t != null && id.equals(t.versionId), id + " byJarSha1 反查");
            ok(t == VersionRegistry.byVersionId(id), id + " byVersionId 同表");
            ok(VersionRegistry.activate(id), id + " activate");
            ok("G3".equals(t.family), id + " family=G3");
            if (id.equals("b1.9-pre3-1402")) {
                t1402 = t;
            }
            // ---- 2. ops 全谱逐槽 vs 锚 JSON（L-65 八刀换轨：mca-runtime-v1 非 null 键谱） ----
            Map j = A2TableTest.obj(A2TableTest.parseJson(new String(
                    java.nio.file.Files.readAllBytes(new File(FP + id + ".json").toPath()),
                    "UTF-8")));
            ok("mca-runtime-v1".equals(A2TableTest.str(j.get("schema"))), id + " JSON runtime schema");
            ok(id.equals(A2TableTest.str(j.get("versionId"))), id + " JSON versionId 对榫");
            ok(sha.equals(A2TableTest.str(j.get("jarSha1"))), id + " JSON jarSha1 对榫");
            Map ops = A2TableTest.obj(j.get("ops"));
            int bc = 0;
            for (Object ko : ops.keySet()) {
                String key = (String) ko;
                Object jv = ops.get(key);
                ok(jv != null, id + " ops " + key + " 键谱无非 null 值");
                ok(same(jv, A2TableTest.slot(t, key)), id + " ops " + key);
                bc++;
            }
            ok(bc == OPS_EXP[i] && ops.size() == OPS_EXP[i], id + " ops " + OPS_EXP[i] + " 槽 got " + bc);
            Map mobs = A2TableTest.obj(j.get("mobs"));
            int mn = 0;
            for (Object mk : mobs.keySet()) {
                ok(same(mobs.get(mk), t.mobClasses.get(mk)), id + " mob " + mk);
                mn++;
            }
            // [末影龙补测批 2026-11-29] pre5=tiny 有龙件+nd(uu) 构造健在实锤
            // =dragon 第 9 键；pre6=无 tiny 直建+nh(uy) 构造实锤亦 9 键；
            // 其余 pre 系无 tiny/无龙面维持 8 键。
            int mobExp = ("b1.9-pre5".equals(id) || "b1.9-pre6".equals(id)) ? 9 : 8;
            ok(mn == mobExp && t.mobClasses.size() == mobExp,
                    id + " mobClasses " + mobExp + "（mob 槽不登记）");
            ok(t.mobClasses.get("mob") == null, id + " mob 泛用基类槽 null");
            // ---- 3. saveNullArgOk 守卫取证腿（本窗 javap @14/@30 三版实锤） ----
            ok(Boolean.TRUE.equals(t.saveNullArgOk), id + " saveNullArgOk=TRUE（守卫实锤）");
            // ---- 4. 钩组=JSON fromTable 路（L-65 八刀）+冒烟腿 ----
            HookTargets.activate(id);
            HookTargets.Target[] gg = HookTargets.groupFor(id);
            ok(gg != null && gg.length == 4, id + " groupFor 4 targets");
            HookTargets.Target sv = null;
            HookTargets.Target hud = null;
            for (int k = 0; k < gg.length; k++) {
                if (HookTargets.SAVE_WORLD.equals(gg[k].hookId)) { sv = gg[k]; }
                if (HookTargets.HUD_RENDER.equals(gg[k].hookId)) { hud = gg[k]; }
            }
            ok(sv != null && wCls.equals(sv.className) && "a".equals(sv.methodName)
                            && ("(L" + iprog + ";)V").equals(sv.desc) && sv.access == 0x0001
                            && sv.expectedHits == 1 && sv.injectMode == HookTargets.ENTRY
                            && sv.superOwner == null
                            && ("json:" + id + ":SAVE_WORLD").equals(sv.label),
                    id + " SAVE_WORLD 八字段 json 腿");
            ok(hud != null && gui.equals(hud.className) && "a".equals(hud.methodName)
                            && "(FZII)V".equals(hud.desc) && hud.access == 0x0001
                            && hud.expectedHits == 1 && hud.injectMode == HookTargets.EXIT
                            && hud.superOwner == null
                            && ("json:" + id + ":HUD_RENDER").equals(hud.label),
                    id + " HUD_RENDER 八字段 json 腿");
            HookTargets.Target[] wt = HookTargets.forClass(wCls);
            ok(wt != null && wt.length == 1 && wt[0].methodName.equals("a")
                    && wt[0].desc.equals("(L" + iprog + ";)V"), id + " SAVE_WORLD 组=" + wCls);
            HookTargets.Target[] mct = HookTargets.forClass("net/minecraft/client/Minecraft");
            ok(mct != null && mct.length == 2, id + " Minecraft 双钩命中");
            byte[] w1 = new Transformers().transform(null, wCls, null, null, synthWorld(wCls, iprog));
            ok(w1 != null && w1.length > synthWorld(wCls, iprog).length, id + " SAVE_WORLD 织入增长");
            byte[] w2 = new Transformers().transform(null, gui, null, null, synthGui(gui));
            ok(w2 != null && w2.length > synthGui(gui).length, id + " HUD 织入增长");
            byte[] mcBase = synthMinecraft(wCls, epCls);
            byte[] w3 = new Transformers().transform(null, "net/minecraft/client/Minecraft",
                    null, null, mcBase);
            ok(w3 != null && w3.length > mcBase.length, id + " LOAD/RUN_TICK 织入增长");
        }
        // ---- 5. 带内专项钉值 ----
        VersionTable pre1 = VersionRegistry.byVersionId("b1.9-pre1");
        ok("aZ".equals(pre1.xpLevelF) && "aY".equals(pre1.playerLevelF),
                "pre1 xp 双 level 互换面（aZ/aY vs 181 aY/aZ——禁抄表钉）");
        ok("bz".equals(pre1.healthF) && "aa".equals(pre1.iframesF),
                "pre1 healthF/iframesF=bz/aa（181 巧合同位异代面钉）");
        ok(pre1.capPotionTest == null, "pre1 capPotionTest 不设（无酿造台链取证）");
        VersionTable p2 = VersionRegistry.byVersionId("b1.9-pre2");
        ok(!"aZ".equals(p2.xpLevelF) && "aY".equals(p2.xpLevelF) && "aX".equals(p2.playerLevelF),
                "pre2 基线 aY/aX 未动（禁抄腿）");
        // pre3-1402：药水链 12 槽=最小表活体钉值全等（TinyAnchor 独立路数交叉）
        ok("a".equals(t1402.addEffectM) && "(Lagp;)V".equals(t1402.addEffectDesc)
                && "i".equals(t1402.removeEffectM) && "bP".equals(t1402.effectsMapF)
                && "wo".equals(t1402.potionClassG) && "agp".equals(t1402.potionEffectClassG),
                "pre3-1402 药水链交叉验证面");
        ok(Boolean.TRUE.equals(t1402.capPotionTest) && "gv".equals(t1402.potHelperClassG),
                "pre3-1402 potiontest 依赖面未回退（全量升级不改既有钉）");
        // pre3-1350 单源派生=全槽等值
        VersionTable p3a = VersionRegistry.byVersionId("b1.9-pre3-1350");
        ok(p3a != t1402, "1350 独立实例");
        ok("g".equals(p3a.setBlockM) && "ar".equals(p3a.invF) && "aH".equals(p3a.clearEffectsM)
                && "oo".equals(p3a.mobClasses.get("pig")), "1350 等值 1402 抽查");
        ok(HookTargets.groupFor("b1.9-pre3-1350") != null
                        && HookTargets.groupFor("b1.9-pre3-1350").length == 4,
                "1350 groupFor JSON 组四钩（TARGETS_19pre3 复用腿随八刀退役）");
        // pre5 两真结构断代+别名面
        VersionTable pre5 = VersionRegistry.byVersionId("b1.9-pre5");
        ok(pre5.xpLevelF == null, "pre5 xpLevelF=null（双 level 收敛断代）");
        ok(pre5.clearEffectsM == null, "pre5 clearEffectsM=null（clearActivePotions 换代）");
        ok("aX".equals(pre5.xpF) && "aW".equals(pre5.playerLevelF),
                "pre5 xpF=totalXP 别名命中 aX+playerLevel=aW");
        ok("f_".equals(pre5.invGetM) && "by".equals(pre5.healthF) && "F".equals(pre5.hudDebugGateF),
                "pre5 f_/by/F 断代钉");
        // pre6（无 tiny 直建批 2026-11-29）：整体重映射断代腿+真结构断代
        VersionTable pre6 = VersionRegistry.byVersionId("b1.9-pre6");
        // [RC 带批 2026-11-29 翻案] 原断代①「iframesF=null（Z 位=String）」系查 Z
        // 漏 Y 误判——rc1/rc2 tiny mh.heartsLife=Y:I+pre6 实 jar 七活读写位交叉
        ok("Y".equals(pre6.iframesF), "pre6 iframesF=Y（RC 批翻案：heartsLife 在 Y 位）");
        ok("bw".equals(pre6.healthF) && "bR".equals(pre6.effectsMapF)
                && "m".equals(pre6.removeEffectM) && "ap".equals(pre6.invF),
                "pre6 by→bw/bT→bR/l→m/ar→ap 漂移钉");
        ok("aV".equals(pre6.xpF) && "aU".equals(pre6.playerLevelF)
                && "i".equals(pre6.addXpM) && "aT".equals(pre6.increaseLevelM)
                && "aD".equals(pre6.foodStatsM),
                "pre6 xp/饥饿五槽漂移钉（aV/aU/i/aT/aD vs pre5 aX/aW/h/aS/aC）");
        ok(pre6.xpLevelF == null && pre6.clearEffectsM == null,
                "pre6 断代延续（xpLevelF/clearEffectsM 双 null）");
        ok("nh".equals(pre6.mobClasses.get("dragon")), "pre6 dragon=nd→nh 换代");
        System.out.println("A2Table19PreFamilyTest PASS (" + checks + " checks)");
    }
}
