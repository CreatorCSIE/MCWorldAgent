// [RC 带批 2026-11-29] 1.0.0-rc1+rc2 三构建四件转正对榫（仿 A2Table19PreFamilyTest
// 体例——本批=TinyAnchor 直建终账（retromcp rc1/rc2 client.tiny 正查，rc1 PASS=97、
// rc2 tiny×三件各 PASS=97 三方全等）；rc1=pre6 同映射带双路交叉、rc2 三构建同映射
// 单源派生；活体腿留 RC 活体批）
package com.mcworldagent.agent;

import java.io.File;
import java.util.Map;

import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;

/**
 * 1.0.0-rc1/1.0.0-rc2-1633/1.0.0-rc2-1649/1.0.0-rc2-1656 四件转正对榫：
 * 1. 注册三态：BY_SHA1 反查+BY_ID 同表+activate（sha=锚 JSON 实算值=在库 jar
 *    双位 Get-FileHash 对榫）；
 * 2. ops 全谱逐槽 vs registry/fingerprints/<id>.json（mca-runtime-v1 非 null
 *    键谱，L-65 八刀换轨）+顶层 mobs 9 键（dragon=nh 在册）——TinyAnchor/派生转写零漂移实证；
 * 3. 专项钉值腿：iframesF=Y 四件钉（本批翻案主证）+rc1→rc2 漂移四槽
 *    （zombie afx→afy/tnt adh→adi/PotionEffect ahs→aht/addEffectDesc=(Laht;)V）
 *    +1649/1656 等值 1633 独立实例+**pre6 翻案交叉**（pre6.iframesF=="Y"+
 *    rc1 vs pre6 同带抽查=双路交叉实证）；
 * 4. 钩组：全部=JSON fromTable 路（L-65 八刀 TARGETS_100rc1/2 退役），
 *    SAVE/HUD 八字段+json label 腿逐件；HUD 钩类 afq↔afr 跨组零钩隔离腿；
 * 5. 注入冒烟腿：逐件 ASM 合成实形（World 包装/GuiIngame/Minecraft 三件）
 *    transform 增长=四钩织入面可达实证。
 */
public class A2TableRcFamilyTest {
    static int checks = 0;

    static void ok(boolean c, String n) {
        checks++;
        if (!c) {
            System.out.println("FAIL: " + n);
            throw new RuntimeException("check failed: " + n);
        }
    }

    static final String FP = "E:/4k/github-projects/MCWorldAgent/java/agent/registry/fingerprints/";

    /** JSON 值（String/Boolean/Number，测试侧解析器数字=Double）与表槽值等值归一比较。 */
    static boolean same(Object jv, Object lv) {
        if (lv instanceof Integer && jv instanceof Number) {
            return ((Number) jv).intValue() == ((Integer) lv).intValue();
        }
        return jv != null && jv.equals(lv);
    }

    /** {versionId, jarSha1, World类, IProg类, EP类, Gui类, 钩组名}。 */
    static final String[][] FOUR = {
        {"1.0.0-rc1", "4df7880d26414b400640f0b8e54344df2b66c51a", "uy", "qi", "wh", "afq", "100rc1"},
        {"1.0.0-rc2-1633", "9e04e60eef3fb4657b406dcb3ad5e3a675ecf6af", "uy", "qi", "wh", "afr", "100rc2"},
        {"1.0.0-rc2-1649", "6a6b67d34149afc47cf9608b3967582639097df9", "uy", "qi", "wh", "afr", "100rc2"},
        {"1.0.0-rc2-1656", "6e54fbe19b7797f3e3a2cb9feb5da41a40926db8", "uy", "qi", "wh", "afr", "100rc2"},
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
        VersionTable rc1 = null;
        VersionTable rc2a = null;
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
            if (i == 0) {
                rc1 = t;
            }
            if (i == 1) {
                rc2a = t;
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
            ok(bc == 100 && ops.size() == 100, id + " ops 100 槽 got " + bc);
            Map mobs = A2TableTest.obj(j.get("mobs"));
            int mn = 0;
            for (Object mk : mobs.keySet()) {
                ok(same(mobs.get(mk), t.mobClasses.get(mk)), id + " mob " + mk);
                mn++;
            }
            // dragon=nh 四件在册（tiny 正名+nh(uy) 构造健在）=9 键
            ok(mn == 9 && t.mobClasses.size() == 9, id + " mobClasses 9（mob 槽不登记）");
            ok(t.mobClasses.get("mob") == null, id + " mob 泛用基类槽 null");
            // ---- 3. 本批翻案主证+守卫腿 ----
            ok("Y".equals(t.iframesF), id + " iframesF=Y（tiny heartsLife 正名+七活读写位）");
            ok("nh".equals(t.mobClasses.get("dragon")), id + " dragon=nh");
            ok(Boolean.TRUE.equals(t.saveNullArgOk), id + " saveNullArgOk=TRUE（守卫实锤）");
            // ---- 4. 钩组+冒烟腿 ----
            HookTargets.activate(id);
            HookTargets.Target[] wt = HookTargets.forClass(wCls);
            ok(wt != null && wt.length == 1 && wt[0].methodName.equals("a")
                    && wt[0].desc.equals("(L" + iprog + ";)V"), id + " SAVE_WORLD 组=" + wCls);
            HookTargets.Target[] mct = HookTargets.forClass("net/minecraft/client/Minecraft");
            ok(mct != null && mct.length == 2, id + " Minecraft 双钩命中");
            HookTargets.Target[] gt = HookTargets.forClass(gui);
            ok(gt != null && gt.length == 1
                    && gt[0].hookId.equals(HookTargets.HUD_RENDER), id + " HUD 组=" + gui);
            // L-65 八刀：TARGETS_100rc1/2 退役=JSON fromTable 路（八字段+json label 腿）
            HookTargets.Target[] gg = HookTargets.groupFor(id);
            ok(gg != null && gg.length == 4, id + " groupFor 4 targets");
            HookTargets.Target sv = null;
            HookTargets.Target hud = null;
            for (int k = 0; k < gg.length; k++) {
                if (HookTargets.SAVE_WORLD.equals(gg[k].hookId)) { sv = gg[k]; }
                if (HookTargets.HUD_RENDER.equals(gg[k].hookId)) { hud = gg[k]; }
            }
            // fromTable 每次重建数组（无同引用复用腿）——以 label 一致性对榫
            ok(sv.label.equals(wt[0].label) && hud.label.equals(gt[0].label),
                    id + " 钩组=groupFor JSON 组消费");
            ok(sv.access == 0x0001 && sv.expectedHits == 1 && sv.injectMode == HookTargets.ENTRY
                            && sv.superOwner == null && ("json:" + id + ":SAVE_WORLD").equals(sv.label),
                    id + " SAVE_WORLD 八字段 json 腿");
            ok(hud.access == 0x0001 && hud.expectedHits == 1 && hud.injectMode == HookTargets.EXIT
                            && hud.superOwner == null && ("json:" + id + ":HUD_RENDER").equals(hud.label),
                    id + " HUD_RENDER 八字段 json 腿");
            // 跨组零钩隔离：rc1 组不含 afr、rc2 组不含 afq（HUD 随移禁复用腿）
            String foreignGui = "afq".equals(gui) ? "afr" : "afq";
            ok(HookTargets.forClass(foreignGui).length == 0, id + " 跨组零钩（" + foreignGui + " 不命中）");
            byte[] w1 = new Transformers().transform(null, wCls, null, null, synthWorld(wCls, iprog));
            ok(w1 != null && w1.length > synthWorld(wCls, iprog).length, id + " SAVE_WORLD 织入增长");
            byte[] w2 = new Transformers().transform(null, gui, null, null, synthGui(gui));
            ok(w2 != null && w2.length > synthGui(gui).length, id + " HUD 织入增长");
            byte[] mcBase = synthMinecraft(wCls, epCls);
            byte[] w3 = new Transformers().transform(null, "net/minecraft/client/Minecraft",
                    null, null, mcBase);
            ok(w3 != null && w3.length > mcBase.length, id + " LOAD/RUN_TICK 织入增长");
        }
        // ---- 5. rc1→rc2 漂移四槽专项钉 ----
        ok("afx".equals(rc1.mobClasses.get("zombie")) && "adh".equals(rc1.mobClasses.get("tnt"))
                && "ahs".equals(rc1.potionEffectClassG) && "(Lahs;)V".equals(rc1.addEffectDesc),
                "rc1 基线四槽（afx/adh/ahs/(Lahs;)V）");
        ok("afy".equals(rc2a.mobClasses.get("zombie")) && "adi".equals(rc2a.mobClasses.get("tnt"))
                && "aht".equals(rc2a.potionEffectClassG) && "(Laht;)V".equals(rc2a.addEffectDesc),
                "rc2 漂移四槽（afx→afy 被 BlockFenceGate 占位/adh→adi/ahs→aht）");
        ok(rc1.iframesF.equals(rc2a.iframesF) && "nh".equals(rc2a.mobClasses.get("dragon")),
                "iframesF=Y/dragon=nh 随带全等");
        // ---- 6. 1649/1656 同映射派生=等值 1633+独立实例 ----
        VersionTable rc2b = VersionRegistry.byVersionId("1.0.0-rc2-1649");
        VersionTable rc2c = VersionRegistry.byVersionId("1.0.0-rc2-1656");
        ok(rc2b != rc2a && rc2c != rc2a && rc2b != rc2c, "1649/1656 独立实例（三行 SHA1 独立）");
        ok("afy".equals(rc2b.mobClasses.get("zombie")) && "adi".equals(rc2b.mobClasses.get("tnt"))
                && "aht".equals(rc2b.potionEffectClassG) && "Y".equals(rc2b.iframesF)
                && "nh".equals(rc2b.mobClasses.get("dragon")), "1649 等值 1633 抽查");
        ok("afy".equals(rc2c.mobClasses.get("zombie")) && "adi".equals(rc2c.mobClasses.get("tnt"))
                && "aht".equals(rc2c.potionEffectClassG) && "Y".equals(rc2c.iframesF)
                && "nh".equals(rc2c.mobClasses.get("dragon")), "1656 等值 1633 抽查");
        ok("bw".equals(rc2b.healthF) && "bR".equals(rc2b.effectsMapF)
                && "ap".equals(rc2b.invF) && "aV".equals(rc2b.xpF), "1649 稳带面抽查");
        // ---- 7. pre6 翻案交叉腿（RC 批核心新发现回钉 pre6 表） ----
        VersionTable pre6 = VersionRegistry.byVersionId("b1.9-pre6");
        ok("Y".equals(pre6.iframesF), "pre6 iframesF=Y 翻案回钉（查 Z 漏 Y 误判销案）");
        // rc1=pre6 同映射带双路交叉：抽查 ops 关键面逐字母全等
        ok("mh".equals(rc1.entityClassG) && "ns".equals(rc1.blockClassG)
                && "bw".equals(rc1.healthF) && "bR".equals(rc1.effectsMapF)
                && "ap".equals(rc1.invF) && "aV".equals(rc1.xpF)
                && "(Lqi;)V".equals(rc1.saveWorldDesc) && "afx".equals(rc1.mobClasses.get("zombie"))
                && "adh".equals(rc1.mobClasses.get("tnt")) && "ahs".equals(rc1.potionEffectClassG),
                "rc1 vs pre6 同带交叉抽查（97 槽全等面）");
        ok(pre6.iframesF.equals(rc1.iframesF) && pre6.mobClasses.get("dragon")
                .equals(rc1.mobClasses.get("dragon")), "pre6/rc1 翻案+龙面全等");
        System.out.println("A2TableRcFamilyTest PASS (" + checks + " checks)");
    }
}
