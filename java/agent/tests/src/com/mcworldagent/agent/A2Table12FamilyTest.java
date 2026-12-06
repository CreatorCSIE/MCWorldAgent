// [全覆盖批产 Alpha a1.2 子带批 2026-11-28 L-17] a1.2.3 系四件+a1.2.5 五版
// [L-65 缺口批三波 2026-12-06 账本 §83] +a1.2.0_01/02、a1.2.1_01（cu 代 TinyAnchor
// 直建）、a1.2.2-1/-2（cw 代 GenBridge 结构桥）、a1.2.3_05/a1.2.4_01（cx 代借
// a1.2.5 tiny）七件=十二版对榫
// 内建表对榫（仿 A2Table18Pre1FamilyTest 体例；TinyAnchor 直建终账锚双对榫；
// [L-65 十一刀 2026-12-06] build123/derive123/build125+TARGETS_123/TARGETS_125
// 硬编码退役（账本 §77）——本测改轨运行时 JSON（mca-runtime-v1）对榫，
// 仿 A2Table16Test 十刀体例）
package com.mcworldagent.agent;

import java.io.File;
import java.util.Map;

import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;

/**
 * Alpha a1.2 子带十二版转正对榫（L-65 十一刀改轨，账本 §77；三波扩 §83）：
 * 1. 注册三态（sha=运行时 JSON 实算值；三波七件已转正——a1.2.1_01/a1.2.2-1/-2/
 *    a1.2.3_05/a1.2.4_01 留案清空；a1.2.6=gap265 收口批旧锚转写 runtime 件（账本二卷 §96））；
 * 2. ops 键谱全扫 vs registry/fingerprints/<id>.json（mca-runtime-v1 运行时件；
 *    cu 代三件=54 键（[§85] a1.2.0 先例形状+HUD 链四槽）、cx 代七件=57 键含 caps
 *    七布尔+xyz false 豁免、cw 代两件=60 键（caps 七布尔+HUD 链四槽，§85 翻案）；
 *    缺槽=键缺席=表值 null 协议形态；另 mobs 顶层 9 键（mob=fb/ex concrete
 *    ——beta 带 mob:null 断代反向专项腿）；
 * 3. 钩组：TARGETS_123/TARGETS_125 硬编码退役=groupFor fromTable JSON 路
 *    （五元组+json:id:KEY label 钉）+跨代隔离（cu/cx/cw 三代字母互斥零钩）；
 * 4. ASM 合成织入冒烟（World 包装+ctor/GuiIngame/Minecraft 三件实形）；
 * 5. alpha 结构缺位腿：capSleep/capXp/capEffect/capHunger/capWeather/
 *    capGamemode=FALSE+saveNullArgOk=null（禁假绿，键缺席双查）+hud 四槽 null；
 * 6. a1.2.5 delta+基线不回退腿（a1.2.0=JSON 表值 lk/cu/ph/mz，账本 §71）。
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

    /** {versionId, jarSha1, World类, IProg类, EP类, Gui类, mob基类, ops键数, status}。 */
    static final String[][] FIVE = {
        {"a1.2.3", "f4be258122cb62208b350cd2068685ad859bb447", "cx", "ps", "ea", "nj", "fb", "62", "live"},
        {"a1.2.3_01", "1d46e65022f3a7cf4b8ad30ee5a8d52b3b2b9486", "cx", "ps", "ea", "nj", "fb", "62", "live"},
        {"a1.2.3_02", "dc61158e1df763f87483abb6ab540dc1c42e63c4", "cx", "ps", "ea", "nj", "fb", "62", "live"},
        {"a1.2.3_04", "7f60cb9d0d40af20001d15287b78aa26a217a910", "cx", "ps", "ea", "nj", "fb", "62", "live"},
        {"a1.2.5", "f48c7b6442ad8d01099ecee1c7c7332f1b1a80da", "cx", "pt", "ea", "nk", "fb", "62", "live"},
        // [三波 2026-12-06 账本 §83/§84] a1.2 带缺口七件（cu 代 54 键谱×3、
        // cw 代 GenBridge 桥×2、cx 代借 a1.2.5 tiny×2；§84 活体冒烟七件全绿转正 live；
        // [§85] cu/cw 代 HUD 链四槽入谱；[§88] cx 代 ≥a1.2.3 四槽入谱 g/o/y/F3
        // （xyz false 豁免键保留））
        {"a1.2.0_01", "332bfe7bf26f6a5cc93ee85e6759ce33784409d0", "cu", "ph", "dv", "mz", "ex", "54", "live"},
        {"a1.2.0_02", "b99da0a683e6dc1ade4df1bf159e021ad07d4fca", "cu", "ph", "dv", "mz", "ex", "54", "live"},
        {"a1.2.1_01", "e4226f9ba622634e3101681bc641eec7ee9e72fd", "cu", "ph", "dv", "mz", "ex", "54", "live"},
        {"a1.2.2-1", "7d9d85eaca9627d3a40e6d122182f2d22d39dbf9", "cw", "pp", "dz", "ng", "fb", "60", "live"},
        {"a1.2.2-2", "1c28c8431392641045b59e98a81877d7c94ff0ca", "cw", "pp", "dz", "ng", "fb", "60", "live"},
        {"a1.2.3_05", "cce2759614f05c7dd46670a536c006056b779a8f", "cx", "pt", "ea", "nk", "fb", "62", "live"},
        {"a1.2.4_01", "7be6298b05d1b0832ab45467a87a425640bc6bf0", "cx", "pt", "ea", "nk", "fb", "62", "live"},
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
        // ---- 0. 三波转正+留案负判决 ----
        // [账本 §83] a1.2.1_01/a1.2.2-1/-2/a1.2.3_05/a1.2.4_01 五件留案已转正入 FIVE 表。
        // a1.2.6=gap265 收口批旧锚转写 runtime 件（账本二卷 §96，TinyAnchor PASS=59+手工腿）
        VersionTable t126 = VersionRegistry.byVersionId("a1.2.6");
        ok(t126 != null && "a68c817afd6c05c253ba5462287c2c19bbb57935".equals(t126.jarSha1)
                && VersionRegistry.byJarSha1(t126.jarSha1) == t126
                && "lw".equals(t126.entityClassG) && "nq".equals(t126.blockClassG)
                && "g".equals(t126.hudPlayerF) && "F3".equals(t126.hudDebugGateF),
                "a1.2.6 runtime 转写件合榫");

        for (int i = 0; i < FIVE.length; i++) {
            String id = FIVE[i][0];
            String sha = FIVE[i][1];
            String wCls = FIVE[i][2];
            String iprog = FIVE[i][3];
            String epCls = FIVE[i][4];
            String gui = FIVE[i][5];
            String mobCls = FIVE[i][6];
            int opsN = Integer.parseInt(FIVE[i][7]);
            String st = FIVE[i][8];
            // ---- 1. 注册三态（JSON 装载路）----
            VersionTable t = VersionRegistry.byJarSha1(sha);
            ok(t != null && id.equals(t.versionId), id + " byJarSha1 反查");
            ok(t == VersionRegistry.byVersionId(id), id + " byVersionId 同表");
            ok(VersionRegistry.activate(id), id + " activate");
            ok("G3".equals(t.family), id + " family=G3");
            // ---- 2. 运行时件 ops 键谱全扫+mobs 9 ----
            Map j = A2TableTest.obj(A2TableTest.parseJson(new String(
                    java.nio.file.Files.readAllBytes(new File(FP + id + ".json").toPath()),
                    "UTF-8")));
            ok("mca-runtime-v1".equals(str(j.get("schema"))), id + " runtime schema");
            ok(id.equals(str(j.get("versionId"))), id + " JSON versionId 对榫");
            ok(sha.equals(str(j.get("jarSha1"))), id + " JSON jarSha1 对榫");
            ok(st.equals(str(j.get("status"))), id + " status " + st);
            Map ops = obj(j.get("ops"));
            ok(ops.size() == opsN, id + " ops " + opsN + " keys got " + ops.size());
            int bc = 0;
            for (Object ko : ops.keySet()) {
                String key = (String) ko;
                ok(same(ops.get(key), slot(t, key)), id + " ops " + key);
                bc++;
            }
            ok(bc == opsN, id + " " + opsN + " 槽 compared got " + bc);
            Map mobs = obj(j.get("mobs"));
            ok(mobs.size() == 9 && t.mobClasses.size() == 9, id + " mobClasses 9");
            for (Object mk : mobs.keySet()) {
                ok(str(mobs.get(mk)).equals(t.mobClasses.get(mk)), id + " mob " + mk);
            }
            ok(mobCls.equals(t.mobClasses.get("mob")), id + " mob=" + mobCls + " concrete 专项钉");
            // ---- 3. 钩组=groupFor fromTable JSON 路+json label+跨组隔离 ----
            Map hooks = obj(j.get("hooks"));
            ok(hooks.size() == 5, id + " hooks 5 got " + hooks.size());
            HookTargets.activate(id);
            HookTargets.Target[] grp = HookTargets.groupFor(id);
            ok(grp != null && grp.length == 5, id + " groupFor JSON 路五元组");
            HookTargets.Target[] wt = HookTargets.forClass(wCls);
            ok(wt != null && wt.length == 2, id + " World 双钩（SAVE+WORLD_CTOR）");
            HookTargets.Target sv = byId(wt, HookTargets.SAVE_WORLD);
            HookTargets.Target wc = byId(wt, HookTargets.WORLD_CTOR);
            ok(sv != null && wc != null, id + " SAVE+WORLD_CTOR 在位");
            if (sv != null) {
                ok(("(L" + iprog + ";)V").equals(sv.desc), id + " SAVE_WORLD desc=" + iprog);
                ok(("json:" + id + ":SAVE_WORLD").equals(sv.label), id + " SAVE json label");
                ok(sv.superOwner == null, id + " SAVE superOwner null");
            }
            if (wc != null) {
                ok("(Ljava/io/File;Ljava/lang/String;)V".equals(wc.desc), id + " WORLD_CTOR 形");
                ok(("json:" + id + ":WORLD_CTOR").equals(wc.label), id + " WORLD_CTOR json label");
            }
            HookTargets.Target[] mct = HookTargets.forClass("net/minecraft/client/Minecraft");
            ok(mct != null && mct.length == 2, id + " Minecraft 双钩命中");
            HookTargets.Target lw = byId(mct, HookTargets.LOAD_WORLD);
            ok(lw != null && lw.injectMode == HookTargets.EXIT
                            && lw.desc.equals("(L" + wCls + ";Ljava/lang/String;L" + epCls + ";)V"),
                    id + " LOAD_WORLD 三参 EXIT");
            // 跨代隔离（三波扩）：非本代字母零钩
            if (!"cu".equals(wCls)) {
                ok(HookTargets.forClass("cu").length == 0 && HookTargets.forClass("mz").length == 0,
                        id + " cu 代字母 cu/mz 跨组零钩");
            }
            if (!"cx".equals(wCls)) {
                ok(HookTargets.forClass("cx").length == 0 && HookTargets.forClass("nj").length == 0
                                && HookTargets.forClass("nk").length == 0,
                        id + " cx 代字母 cx/nj/nk 跨组零钩");
            }
            if (!"cw".equals(wCls)) {
                ok(HookTargets.forClass("cw").length == 0 && HookTargets.forClass("ng").length == 0,
                        id + " cw 代字母 cw/ng 跨组零钩");
            }
            // ---- 4. ASM 合成织入冒烟 ----
            byte[] w1 = new Transformers().transform(null, wCls, null, null, synthWorld(wCls, iprog));
            ok(w1 != null && w1.length > synthWorld(wCls, iprog).length, id + " SAVE/CTOR 织入增长");
            byte[] w2 = new Transformers().transform(null, gui, null, null, synthGui(gui));
            ok(w2 != null && w2.length > synthGui(gui).length, id + " HUD 织入增长");
            byte[] mcBase = synthMinecraft(wCls, epCls);
            byte[] w3 = new Transformers().transform(null, "net/minecraft/client/Minecraft",
                    null, null, mcBase);
            ok(w3 != null && w3.length > mcBase.length, id + " LOAD/RUN_TICK 织入增长");
            // ---- 5. alpha 结构缺位腿（键缺席+表值 null 双查；[§85] 按代拆三路）----
            if (opsN == 62) {
                // cx 代（≥a1.2.3）：caps 六面 FALSE+xyz false 实钉；[§88] HUD 链
                // 四槽实钉 g/o/y/F3（HudNail: nj/nk render isKeyDown(61) 按住制，
                // bq/lq|lr/gp 件形）；[§89] hudPaintY0=92 入谱（拆列表腿钉位）
                ok(t.capSleep == Boolean.FALSE && t.capXp == Boolean.FALSE
                        && t.capEffect == Boolean.FALSE && t.capHunger == Boolean.FALSE
                        && t.capWeather == Boolean.FALSE && t.capGamemode == Boolean.FALSE,
                        id + " caps 六面 FALSE（alpha 结构缺位实钉）");
                ok(Boolean.FALSE.equals(ops.get("capSleep"))
                        && Boolean.FALSE.equals(ops.get("hudXyzPaint")),
                        id + " capSleep/hudXyzPaint=false 入谱（豁免代）");
                ok("g".equals(t.hudPlayerF) && "o".equals(t.hudFontF)
                        && "y".equals(t.hudSettingsF) && "F3".equals(t.hudDebugGateF),
                        id + " cx 代 HUD 四槽实钉 g/o/y/F3（[sec.88] 豁免键保留）");
            } else if (opsN == 60) {
                // cw 代（<a1.2.3）：caps FALSE 实钉；[§85] 误钉 false 翻案=键缺席
                // +链四槽实钉（javap g=bq/o=ln/y=gn，门=F3 按住制哨兵）
                ok(t.capSleep == Boolean.FALSE && t.capXp == Boolean.FALSE
                        && t.capEffect == Boolean.FALSE && t.capHunger == Boolean.FALSE
                        && t.capWeather == Boolean.FALSE && t.capGamemode == Boolean.FALSE,
                        id + " caps 六面 FALSE（alpha 结构缺位实钉）");
                ok(Boolean.FALSE.equals(ops.get("capSleep"))
                        && !ops.containsKey("hudXyzPaint"),
                        id + " capSleep=false 入谱+xyz 误钉翻案（键缺席=绘制）");
                ok("g".equals(t.hudPlayerF) && "o".equals(t.hudFontF)
                        && "y".equals(t.hudSettingsF) && "F3".equals(t.hudDebugGateF),
                        id + " cw 代 HUD 四槽实钉 g/o/y/F3");
            } else {
                // cu 代（<a1.2.3）：caps 键缺席；[§85] 链四槽实钉（g=bo/o=lg/y=gi，F3）
                ok(t.capSleep == null && t.capXp == null
                        && t.capEffect == null && t.capHunger == null
                        && t.capWeather == null && t.capGamemode == null,
                        id + " cu 代 caps 键缺席=null（a1.2.0 先例形状）");
                ok(!ops.containsKey("capSleep") && !ops.containsKey("hudXyzPaint"),
                        id + " cu 代 cap 键缺席");
                ok("g".equals(t.hudPlayerF) && "o".equals(t.hudFontF)
                        && "y".equals(t.hudSettingsF) && "F3".equals(t.hudDebugGateF),
                        id + " cu 代 HUD 四槽实钉 g/o/y/F3");
            }
            ok(t.saveNullArgOk == null, id + " saveNullArgOk 未钉 null（禁假绿）");
            ok(!ops.containsKey("saveNullArgOk"), id + " saveNullArgOk 键缺席");
            ok(t.getWorldInfoM == null && t.invGetM == null && t.teBurnF == null,
                    id + " WorldInfo/TE 缺位 null 群");
            ok(!ops.containsKey("getWorldInfoM") && !ops.containsKey("invGetM")
                    && !ops.containsKey("xpF"), id + " 缺位槽键缺席");
        }
        // ---- 6. a1.2.5 delta+组独立+基线不回退 ----
        VersionTable t125 = VersionRegistry.byVersionId("a1.2.5");
        ok("lv".equals(t125.entityClassG) && "(Lpt;)V".equals(t125.saveWorldDesc)
                && "oo".equals(t125.mobClasses.get("pig"))
                && "ns".equals(t125.mobClasses.get("zombie"))
                && "np".equals(t125.blockClassG),
                "a1.2.5 三 delta 钉（lv/pt/oo+ns/np）");
        HookTargets.Target[] g123 = HookTargets.groupFor("a1.2.3");
        HookTargets.Target[] g125 = HookTargets.groupFor("a1.2.5");
        ok(g123 != null && g125 != null && g123.length == 5 && g125.length == 5,
                "两组各五元组（含 WORLD_CTOR，fromTable 重建=无同引用面）");
        ok(("json:a1.2.3:" + g123[0].hookId.replace('-', '_').toUpperCase()).equals(g123[0].label)
                && g123[0].label.startsWith("json:a1.2.3:")
                && g125[0].label.startsWith("json:a1.2.5:"),
                "123/125 组 json label 前缀互斥");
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
