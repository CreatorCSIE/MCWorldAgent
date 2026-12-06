// [缺口取证批 2026-12-06 账本 §79/§80] b1.0~b1.5 九缺口件+b1.3_01 转正+b1.0_01~b1.2_01
// 二波五件=十五件家族对榫
// （仿 A2Table19PreFamilyTest 体例——TinyAnchor 直建/手工钉板混合产线，
// 逐版独立映射无共用 a2out 件，冒烟腿=逐版 ASM 合成实形）
package com.mcworldagent.agent;

import java.io.File;
import java.util.Map;

import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;

/**
 * b1.0/b1.0_01/b1.0.2/b1.1-1/b1.1_01/b1.1_02/b1.1-2/b1.2/b1.2_01/b1.3-1/b1.3-2/
 * b1.3_01/b1.4-1/b1.4-2/b1.5 十五件对榫：
 * 1. 注册三态（BY_SHA1 反查+BY_ID 同表+activate，sha=JSON 实算值）；
 * 2. ops 全谱逐槽 vs registry/fingerprints/<id>.json（55/62/63/70 键谱
 *    三形状=无 hud 代/有 hud 无 block 代/有 block 代/天气全谱代；[§89]
 *    hudPaintY0 全入谱+beta 豁免键 hudXyzPaint 入谱）+mobs
 *    9/8 键（giant 断代 b1.3-b1.4）+hooks 5/4（WORLD_CTOR 随 b1.2 代形状）；
 * 3. 钩组 JSON fromTable 路：六元组八字段+json label 逐版+forClass 命中形制；
 * 4. 注入冒烟腿：逐版 ASM 合成实形（World 保存法+WORLD_CTOR/GuiIngame/
 *    Minecraft 三件）transform 增长；
 * 5. 专项钉值/同表判决腿：b1.0 独立表（itemsF=m 漂移+dd 字母链）、
 *    b1.1-1=b1.1-2 同表、b1.2=b1.2_02 同表、b1.3-1=b1.3-2 同表、
 *    b1.3-1 vs b1.3_01 仅 saveWorld 形差（双参直存 vs 单参包装）、
 *    b1.4-1=b1.4-2=b1.4_01 同表、b1.5=b1.5_01 同表、二波 b1.0_01=b1.0.2=b1.0
 *    同表、b1.1_01=b1.1_02=b1.1-1 同表、b1.2_01=b1.2 同表；
 * 6. 后续波次负判决：[账本 §83 三波清空] alpha 缺口批 28 件全清（一波 a1.0.2_01~a1.0.9
 *    七件、二波 a1.0.10~a1.0.17_04 十四件入 A2TableA10FamilyTest；三波 a1.2 带七件
 *    入 A2Table12FamilyTest），本批外负判决段退役。
 */
public class A2TableGapBetaFamilyTest {
    static int checks = 0;

    static void ok(boolean c, String n) {
        checks++;
        if (!c) {
            System.out.println("FAIL: " + n);
            throw new RuntimeException("check failed: " + n);
        }
    }

    static final String FP = "E:/4k/github-projects/MCWorldAgent/java/agent/registry/fingerprints/";

    /** {id, sha, World类, IProgress类, EP类, Gui类, saveDesc, RUN_TICK字母, ops, mobs, hooks}。 */
    static final String[][] TEN = {
        {"b1.0", "93faf3398ebf8008d59852dc3c2b22b909ca8a49", "dd", "qj", "eh", "oa", "(Lqj;)V", "i", "55", "9", "5"},
        {"b1.0_01", "4caf69885b64132e42d3ce49996dbdb1691d7111", "dd", "qj", "eh", "oa", "(Lqj;)V", "i", "55", "9", "5"},
        {"b1.0.2", "76d35cb452e739bd4780e835d17faf0785d755f9", "dd", "qj", "eh", "oa", "(Lqj;)V", "i", "55", "9", "5"},
        {"b1.1-1", "366af727742cff91e37af5cb3155927dfe44fc66", "dd", "qk", "ei", "ob", "(Lqk;)V", "i", "55", "9", "5"},
        {"b1.1_01", "6d778940f48389a2741f03c9f17f3c57476fb208", "dd", "qk", "ei", "ob", "(Lqk;)V", "i", "55", "9", "5"},
        {"b1.1_02", "e1c682219df45ebda589a557aadadd6ed093c86c", "dd", "qk", "ei", "ob", "(Lqk;)V", "i", "55", "9", "5"},
        {"b1.1-2", "e6499cd774ebc3f0b633d6fdd8c5a84149ad0aad", "dd", "qk", "ei", "ob", "(Lqk;)V", "i", "55", "9", "5"},
        {"b1.2", "ba05d7a97926c61c03cf956f7ae92f3bede9474e", "dn", "ru", "eu", "pe", "(Lru;)V", "i", "55", "9", "5"},
        {"b1.2_01", "f71a5b58c9bd0e458878d78a34c9fb35e97d5222", "dn", "ru", "eu", "pe", "(Lru;)V", "i", "55", "9", "5"},
        {"b1.3-1", "a0f70bcb29666cd4d43a7782bd03ee187772093c", "dt", "tb", "fd", "qg", "(ZLtb;)V", "j", "62", "8", "4"},
        {"b1.3-2", "e19cfb3a2043f185c44237ef05eac80e8ad2d8e7", "dt", "tb", "fd", "qg", "(ZLtb;)V", "j", "62", "8", "4"},
        {"b1.3_01", "add3809d2c075e985d4b583632dac3d9c3872945", "dt", "ta", "fd", "qf", "(Lta;)V", "j", "62", "8", "4"},
        {"b1.4-1", "9a6dca2dde3291320aaef0d80146b5a8a218f074", "eb", "tw", "fm", "qv", "(ZLtw;)V", "j", "63", "8", "4"},
        {"b1.4-2", "f6dbca5223ea2a7e89806e93d0b18162b2d58c20", "eb", "tw", "fm", "qv", "(ZLtw;)V", "j", "63", "8", "4"},
        {"b1.5", "f5ce1699cd728213c21054fa2f1490d162b002b4", "et", "wr", "gh", "tl", "(ZLwr;)V", "j", "70", "9", "4"},
    };

    /** JSON 值（String/Boolean/Number，测试侧解析器数字=Double）与表槽值等值归一比较。 */
    static boolean same(Object jv, Object lv) {
        if (lv instanceof Integer && jv instanceof Number) {
            return ((Number) jv).intValue() == ((Integer) lv).intValue();
        }
        return jv != null && jv.equals(lv);
    }

    static byte[] synthWorld(String cls, String iprog, String saveDesc, boolean ctor) {
        ClassWriter cw = new ClassWriter(0);
        cw.visit(Opcodes.V1_6, Opcodes.ACC_PUBLIC, cls, null, "java/lang/Object", null);
        if (ctor) {
            MethodVisitor iv = cw.visitMethod(Opcodes.ACC_PUBLIC, "<init>",
                    "(Ljava/io/File;Ljava/lang/String;)V", null, null);
            iv.visitCode();
            iv.visitVarInsn(Opcodes.ALOAD, 0);
            iv.visitMethodInsn(Opcodes.INVOKESPECIAL, "java/lang/Object", "<init>", "()V", false);
            iv.visitInsn(Opcodes.RETURN);
            iv.visitMaxs(1, 3);
            iv.visitEnd();
        }
        MethodVisitor mv = cw.visitMethod(Opcodes.ACC_PUBLIC, "a", saveDesc, null, null);
        mv.visitCode();
        mv.visitInsn(Opcodes.RETURN);
        mv.visitMaxs(2, saveDesc.indexOf("Z") >= 0 ? 5 : 2);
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

    static byte[] synthMinecraft(String world, String ep, String tick) {
        ClassWriter cw = new ClassWriter(0);
        cw.visit(Opcodes.V1_6, Opcodes.ACC_PUBLIC, "net/minecraft/client/Minecraft", null,
                "java/lang/Object", null);
        MethodVisitor mv = cw.visitMethod(Opcodes.ACC_PUBLIC, tick, "()V", null, null);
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
        // ---- 0. 后续波次负判决（[账本 §83] alpha 缺口批三波全清，本段留空判决位） ----
        for (int i = 0; i < TEN.length; i++) {
            String id = TEN[i][0];
            String sha = TEN[i][1];
            String wCls = TEN[i][2];
            String iprog = TEN[i][3];
            String epCls = TEN[i][4];
            String gui = TEN[i][5];
            String saveDesc = TEN[i][6];
            String tick = TEN[i][7];
            int opsExp = Integer.parseInt(TEN[i][8]);
            int mobExp = Integer.parseInt(TEN[i][9]);
            int hookExp = Integer.parseInt(TEN[i][10]);
            // ---- 1. 注册三态 ----
            VersionTable t = VersionRegistry.byJarSha1(sha);
            ok(t != null && id.equals(t.versionId), id + " byJarSha1 反查");
            ok(t == VersionRegistry.byVersionId(id), id + " byVersionId 同表");
            ok(VersionRegistry.activate(id), id + " activate");
            ok("G3".equals(t.family), id + " family=G3");
            // ---- 2. ops 全谱+mobs+hooks vs 运行时 JSON ----
            Map j = A2TableTest.obj(A2TableTest.parseJson(new String(
                    java.nio.file.Files.readAllBytes(new File(FP + id + ".json").toPath()),
                    "UTF-8")));
            ok("mca-runtime-v1".equals(A2TableTest.str(j.get("schema"))), id + " runtime schema");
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
            ok(bc == opsExp && ops.size() == opsExp, id + " ops " + opsExp + " 槽 got " + bc);
            Map mobs = A2TableTest.obj(j.get("mobs"));
            int mn = 0;
            for (Object mk : mobs.keySet()) {
                ok(same(mobs.get(mk), t.mobClasses.get(mk)), id + " mob " + mk);
                mn++;
            }
            ok(mn == mobExp && t.mobClasses.size() == mobExp, id + " mobClasses " + mobExp);
            // ---- 3. 钩组 JSON fromTable 路：六元组八字段+json label ----
            Map hooks = A2TableTest.obj(j.get("hooks"));
            ok(hooks.size() == hookExp, id + " hooks " + hookExp);
            HookTargets.activate(id);
            HookTargets.Target[] grp = HookTargets.groupFor(id);
            ok(grp != null && grp.length == hookExp, id + " groupFor " + hookExp + " targets");
            for (Object hk : hooks.keySet()) {
                String key = (String) hk;
                String cell = (String) hooks.get(key);
                String hid = HookTargets.hookIdOf(key);
                HookTargets.Target tg = null;
                for (int k = 0; k < grp.length; k++) {
                    if (hid.equals(grp[k].hookId)) { tg = grp[k]; }
                }
                ok(tg != null, id + " group has " + key);
                if (tg == null) {
                    continue;
                }
                String[] p = cell.split("\\|", -1);
                ok(p[0].equals(tg.className) && p[1].equals(tg.methodName)
                        && p[2].equals(tg.desc) && Integer.parseInt(p[3]) == tg.access
                        && Integer.parseInt(p[4]) == tg.expectedHits
                        && HookTargets.modeOf(p[5]) == tg.injectMode
                        && tg.superOwner == null, id + " hook 八字段 " + key);
                ok(("json:" + id + ":" + key).equals(tg.label), id + " hook label " + key);
            }
            HookTargets.Target[] wt = HookTargets.forClass(wCls);
            ok(wt != null && wt.length == hookExp - 3, id + " World 类钩形制 " + (hookExp - 3));
            HookTargets.Target[] mct = HookTargets.forClass("net/minecraft/client/Minecraft");
            ok(mct != null && mct.length == 2, id + " Minecraft 双钩形制");
            HookTargets.Target[] gt = HookTargets.forClass(gui);
            ok(gt != null && gt.length == 1 && HookTargets.HUD_RENDER.equals(gt[0].hookId),
                    id + " Gui 单钩形制");
            // ---- 4. 注入冒烟腿（逐版合成实形） ----
            byte[] w0 = synthWorld(wCls, iprog, saveDesc, hookExp == 5);
            byte[] w1 = new Transformers().transform(null, wCls, null, null, w0);
            ok(w1 != null && w1.length > w0.length, id + " SAVE_WORLD 织入增长");
            byte[] g0 = synthGui(gui);
            byte[] w2 = new Transformers().transform(null, gui, null, null, g0);
            ok(w2 != null && w2.length > g0.length, id + " HUD 织入增长");
            byte[] mc0 = synthMinecraft(wCls, epCls, tick);
            byte[] w3 = new Transformers().transform(null, "net/minecraft/client/Minecraft",
                    null, null, mc0);
            ok(w3 != null && w3.length > mc0.length, id + " LOAD/RUN_TICK 织入增长");
        }
        // ---- 5. 专项钉值/同表判决腿 ----
        VersionTable t10 = VersionRegistry.byVersionId("b1.0");
        ok("d".equals(t10.setBlockM) && "k".equals(t10.getLightM) && "k".equals(t10.entityListM)
                && "aM".equals(t10.yawF) && "aN".equals(t10.pitchF) && "b".equals(t10.setPosRotM),
                "b1.0 dd/mm 手工钉板面（setBlock d/getLight k/entityList k/yaw aM/pitch aN）");
        ok("m".equals(t10.itemsF) && "of".equals(t10.itemClassG) && "ed".equals(t10.blockClassG)
                && "eu".equals(t10.itemEntityG) && "fz".equals(t10.entityListClassG),
                "b1.0 Item=of itemsF=m 漂移+Block=ed+EntityList=fz（禁抄 b1.1 ee/c/og/ga）");
        ok("jc".equals(t10.mobClasses.get("giant")) && "fm".equals(t10.mobClasses.get("mob"))
                && "T".equals(t10.healthF) && "u".equals(t10.randSeedF)
                && "aG".equals(t10.posXF) && "aJ".equals(t10.motXF),
                "b1.0 giant=jc/mob=fm/health T/randSeed u/pos aG.. mot aJ..");
        ok(t10.capSleep == null && t10.capWeather == null && t10.getWorldInfoM == null,
                "b1.0 b1.2 代形状：cap*/getWorldInfoM 键谱缺席");
        ok("g".equals(t10.hudPlayerF) && "o".equals(t10.hudFontF)
                && "y".equals(t10.hudSettingsF) && "F3".equals(t10.hudDebugGateF),
                "[sec.88] b1.0 HUD 链四槽实钉 g/o/y/F3（bs/mi/ha 件形，按住制哨兵）");
        VersionTable t111 = VersionRegistry.byVersionId("b1.1-1");
        VersionTable t112 = VersionRegistry.byVersionId("b1.1-2");
        ok(t111 != t112 && "mn".equals(t111.entityClassG) && "mn".equals(t112.entityClassG)
                && "(Lqk;)V".equals(t111.saveWorldDesc) && "(Lqk;)V".equals(t112.saveWorldDesc)
                && "jd".equals(t111.mobClasses.get("giant")) && "jd".equals(t112.mobClasses.get("giant")),
                "b1.1-1=b1.1-2 同表双件（Entity mn/giant jd）");
        VersionTable t12 = VersionRegistry.byVersionId("b1.2");
        VersionTable t1202 = VersionRegistry.byVersionId("b1.2_02");
        ok("nl".equals(t12.entityClassG) && "nl".equals(t1202.entityClassG)
                && "jv".equals(t12.mobClasses.get("giant")) && "jv".equals(t1202.mobClasses.get("giant"))
                && "(Lru;)V".equals(t12.saveWorldDesc) && "m".equals(t12.biomeNameF),
                "b1.2=b1.2_02 同表（nl/jv/ru，biomeNameF=m 手工钉）");
        VersionTable t131 = VersionRegistry.byVersionId("b1.3-1");
        VersionTable t132 = VersionRegistry.byVersionId("b1.3-2");
        VersionTable t1301 = VersionRegistry.byVersionId("b1.3_01");
        ok(t131 != t132 && "om".equals(t131.entityClassG) && "om".equals(t132.entityClassG)
                && "(ZLtb;)V".equals(t131.saveWorldDesc) && "(ZLtb;)V".equals(t132.saveWorldDesc),
                "b1.3-1=b1.3-2 同表（双参直存 (ZLtb;)V）");
        ok("(Lta;)V".equals(t1301.saveWorldDesc) && "v".equals(t1301.getWorldInfoM)
                && "v".equals(t131.getWorldInfoM) && "c".equals(t131.setPosRotM)
                && "c_".equals(t131.invGetM) && "c_".equals(t1301.invGetM),
                "b1.3_01 单参包装形差腿（(Lta;)V vs 双参；getWorldInfoM v/invGetM c_ 同）");
        ok(Boolean.FALSE.equals(t131.capSleep) && Boolean.FALSE.equals(t131.capWeather)
                && Boolean.FALSE.equals(t1301.capSleep)
                && t131.mobClasses.get("giant") == null && t1301.mobClasses.get("giant") == null,
                "b1.3 代判决：capSleep/capWeather=false+giant 缺席");
        VersionTable t141 = VersionRegistry.byVersionId("b1.4-1");
        VersionTable t142 = VersionRegistry.byVersionId("b1.4-2");
        VersionTable t1401 = VersionRegistry.byVersionId("b1.4_01");
        ok("pb".equals(t141.entityClassG) && "pb".equals(t142.entityClassG)
                && "pb".equals(t1401.entityClassG) && "b".equals(t141.sleepInBedM)
                && "w".equals(t141.getWorldInfoM) && Boolean.TRUE.equals(t141.capSleep)
                && Boolean.FALSE.equals(t141.capWeather)
                && t141.mobClasses.get("giant") == null,
                "b1.4-1=b1.4-2=b1.4_01 同表（sleep 入世/weather=false/giant 缺席）");
        VersionTable t15 = VersionRegistry.byVersionId("b1.5");
        VersionTable t1501 = VersionRegistry.byVersionId("b1.5_01");
        ok("rj".equals(t15.entityClassG) && "rj".equals(t1501.entityClassG)
                && "b".equals(t15.spawnEntityM) && "e".equals(t15.setEntityDeadM)
                && "o".equals(t15.entityListM) && "x".equals(t15.getWorldInfoM)
                && "d_".equals(t15.invGetM) && "B".equals(t15.hudDebugGateF)
                && "mx".equals(t15.mobClasses.get("giant")) && "mx".equals(t1501.mobClasses.get("giant")),
                "b1.5=b1.5_01 同表（b/e/o 换代+giant=mx 回归）");
        ok(Boolean.TRUE.equals(t15.capWeather) && "C".equals(t15.rainStrF)
                && "E".equals(t15.thunderStrF) && "b".equals(t15.wiSetRainM)
                && "a".equals(t15.wiSetThunderM),
                "b1.5 天气双层入谱（C/E+wiSet b/a）");
        // ---- 5b. 二波同表判决（账本 §80） ----
        VersionTable t1001 = VersionRegistry.byVersionId("b1.0_01");
        VersionTable t102 = VersionRegistry.byVersionId("b1.0.2");
        ok(t1001 != t10 && t102 != t10 && t1001 != t102
                && "mm".equals(t1001.entityClassG) && "mm".equals(t102.entityClassG)
                && "jc".equals(t1001.mobClasses.get("giant"))
                && "jc".equals(t102.mobClasses.get("giant"))
                && "m".equals(t1001.itemsF) && "m".equals(t102.itemsF)
                && "ed".equals(t1001.blockClassG) && "of".equals(t102.itemClassG)
                && "(Lqj;)V".equals(t1001.saveWorldDesc) && "(Lqj;)V".equals(t102.saveWorldDesc)
                && "m".equals(t1001.biomeNameF) && "m".equals(t102.biomeNameF),
                "b1.0_01=b1.0.2=b1.0 同表（SlotVerify PASS=55×2 实 jar 复核+of-m 漂移谱）");
        VersionTable t1101 = VersionRegistry.byVersionId("b1.1_01");
        VersionTable t1102 = VersionRegistry.byVersionId("b1.1_02");
        ok(t1101 != t111 && t1102 != t111 && t1101 != t1102
                && "mn".equals(t1101.entityClassG) && "mn".equals(t1102.entityClassG)
                && "jd".equals(t1101.mobClasses.get("giant"))
                && "jd".equals(t1102.mobClasses.get("giant"))
                && "(Lqk;)V".equals(t1101.saveWorldDesc) && "(Lqk;)V".equals(t1102.saveWorldDesc)
                && "m".equals(t1101.biomeNameF) && "m".equals(t1102.biomeNameF),
                "b1.1_01=b1.1_02=b1.1-1 同表（anchor PASS=58×3+giant jd/biome m 手工腿逐件）");
        VersionTable t1201 = VersionRegistry.byVersionId("b1.2_01");
        ok(t1201 != t12 && "nl".equals(t1201.entityClassG)
                && "jv".equals(t1201.mobClasses.get("giant"))
                && "(Lru;)V".equals(t1201.saveWorldDesc) && "m".equals(t1201.biomeNameF)
                && "S".equals(t1201.healthF) && "aF".equals(t1201.posXF),
                "b1.2_01=b1.2 同表（dn 漂移件 anchor 复核，giant jv/biome m 手工腿）");
        System.out.println("A2TableGapBetaFamilyTest PASS (" + checks + " checks)");
    }
}
