// [Indev 战役批3 2026-12-09，账本 §110] 十三件静态入表对榫（Band I×3+Band II×4+
// Band III×2+高仿×4）。取证=indev-batch-a.md §0/A1-A3/B/C+本窗逐件 javap 复核
// （同带兄弟件目标类清单 diff 零表槽差）。批3 活体窗（账本 §111，2026-12-10）：
// b3-2103/b3-0213/b3-0219 三窗全绿转正 live（账本 §111）；批3b（账本 §113，
// 2026-12-11/12）九窗全绿：原始六件 1101/1703/1210/1622/0214/0016 转正 live，
// 高仿三件 1647/2327/0011 窗账不转正（用户先例判决：高仿窗保持 fingerprint）。
// 高仿 2034 窗崩=预期判决不转正。断言腿=带系断代槽矩阵+ops 键谱计数+负腿（randSeedF/
// 跨带缺位面）+高仿 provenance 三态门+status 双态门。
package com.mcworldagent.agent;

import java.io.File;
import java.util.Map;

public class A2TableIndevBandTest {
    static final String FP = "E:/4k/github-projects/MCWorldAgent/java/agent/registry/fingerprints/";
    // 批3+批3b 活体窗全绿转正九件（b3-2103/0213/0219，2026-12-10；
    // b3b-1101/1703/1210/1622/0214/0016，2026-12-12）
    static final java.util.Set<String> LIVE9 = new java.util.HashSet<String>(java.util.Arrays.asList(
            "in-20100206-2103", "in-20100213", "in-20100219",
            "in-20100207-1101", "in-20100207-1703", "in-20100212-1210",
            "in-20100212-1622", "in-20100214", "in-20100218-0016"));
    // [GateFix 批（账本 §117④⑤）] 本件集内 24 件名单成员=WORLD_GATE_BYPASS+mcWorldF
    // 在册（hooks 6/ops +1）；1210/2034/1647/2327/0011 不在 24 件=负断言。
    static final java.util.Set<String> GATED = new java.util.HashSet<String>(java.util.Arrays.asList(
            "in-20100206-2103", "in-20100213", "in-20100219",
            "in-20100207-1101", "in-20100207-1703",
            "in-20100212-1622", "in-20100214", "in-20100218-0016"));
    // [种子持久化批 §128] 本件集内 §122③ 适用件（createdOnF=h+ops+1）；
    // 1210/高仿 2034/1647/2327/0011 不在名单=负腿。
    static final java.util.Set<String> SEEDPIN = new java.util.HashSet<String>(java.util.Arrays.asList(
            "in-20100206-2103", "in-20100207-1101", "in-20100207-1703",
            "in-20100212-1622", "in-20100213", "in-20100214",
            "in-20100218-0016", "in-20100219"));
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

    static String str(Object o) {
        return o == null ? null : String.valueOf(o);
    }

    @SuppressWarnings("unchecked")
    static Map<String, Object> rawJson(String id) {
        try {
            byte[] buf = java.nio.file.Files.readAllBytes(new File(FP + id + ".json").toPath());
            return A2TableTest.obj(A2TableTest.parseJson(new String(buf, "UTF-8")));
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    static VersionTable load(String id, String sha, int opsN, boolean repro) {
        VersionTable t = VersionRegistry.byVersionId(id);
        ok(t != null, id + " BY_ID");
        eq(id + " sha", sha, t.jarSha1);
        eq(id + " family", "G2", t.family);
        ok(VersionRegistry.byJarSha1(sha) == t, id + " BY_SHA1 same-object");
        Map j = rawJson(id);
        eq(id + " status", LIVE9.contains(id) ? "live" : "fingerprint", str(j.get("status")));
        boolean gate = GATED.contains(id);
        eq(id + " ops keys", Integer.valueOf(opsN + (gate ? 1 : 0) + (SEEDPIN.contains(id) ? 1 : 0)),
                Integer.valueOf(A2TableTest.obj(j.get("ops")).size()));
        // [种子持久化批 §128] createdOnF 双态
        if (SEEDPIN.contains(id)) {
            eq(id + " createdOnF", "h", t.createdOnF);
        } else {
            ok(t.createdOnF == null, id + " createdOnF NOT pinned (非 §122 适用集)");
        }
        eq(id + " mobs size", Integer.valueOf(8), Integer.valueOf(t.mobClasses.size()));
        if (repro) {
            String prov = str(j.get("provenance"));
            ok(prov != null && prov.indexOf("高仿重建件") >= 0 && prov.indexOf("母本=") >= 0,
                    id + " provenance 三态+母本归属");
        }
        // 全带负腿：无持久种子键（§109⑥ 同款判决）
        ok(t.randSeedF == null, id + " randSeedF NOT pinned (h=createTime)");
        eq(id + " hooks size", Integer.valueOf(gate ? 6 : 5), Integer.valueOf(t.hookSpecs.size()));
        eq(id + " RUN_TICK", "net/minecraft/client/d|f|()V|2|1|ENTRY", t.hookSpecs.get("RUN_TICK"));
        String lw = t.hookSpecs.get("SAVE_WORLD").indexOf("/f;") >= 0
                ? "net/minecraft/client/d|a|(Lnet/minecraft/a/a/f;)V|17|1|ENTRY"
                : "net/minecraft/client/d|a|(Lnet/minecraft/a/a/g;)V|17|1|ENTRY";
        eq(id + " LOAD_WORLD", lw, t.hookSpecs.get("LOAD_WORLD"));
        // [GateFix 批] 门控件=WORLD_GATE_BYPASS 与 LOAD_WORLD 同件换 mode+mcWorldF=d；
        // 非门控件（1210/高仿四件）=双负断言。
        eq(id + " WORLD_GATE_BYPASS", gate
                ? lw.substring(0, lw.length() - 5) + "PREFIX_INSTALL" : null,
                t.hookSpecs.get("WORLD_GATE_BYPASS"));
        eq(id + " mcWorldF", gate ? "d" : null, t.mcWorldF);
        eq(id + " entityMapEntitiesF", "e", t.entityMapEntitiesF);
        eq(id + " entitySetSizeM", "a", t.entitySetSizeM);
        eq(id + " entityTypeM", "a", t.entityTypeM);
        eq(id + " setPosRotDesc", "(FFFFF)V", t.setPosRotDesc);
        eq(id + " iframesF", "K", t.iframesF);
        eq(id + " posXF", "g", t.posXF);
        eq(id + " motZF", "l", t.motZF);
        eq(id + " yawF", "m", t.yawF);
        eq(id + " hudPlayerF", "f", t.hudPlayerF);
        eq(id + " hudFontF", "n", t.hudFontF);
        eq(id + " hudSettingsF", "w", t.hudSettingsF);
        eq(id + " hudDebugGateF", "d", t.hudDebugGateF);
        eq(id + " levelGenRandF", "i", t.levelGenRandF);
        eq(id + " playerLoaderClassG", "net.minecraft.client.f", t.playerLoaderClassG);
        eq(id + " iinventoryClassG", "net.minecraft.a.b", t.iinventoryClassG);
        return t;
    }

    static void band1(String id, String sha, boolean repro) {
        VersionTable t = load(id, sha, 72, repro);
        eq(id + " getBlockM", "c", t.getBlockM);
        eq(id + " getMetaM", "f", t.getMetaM);
        eq(id + " teGetM", "k", t.teGetM);
        eq(id + " worldTimeF", "J", t.worldTimeF);
        eq(id + " difficultyF", "A", t.difficultyF);
        eq(id + " playerF", "w", t.playerF);
        eq(id + " healthF", "U", t.healthF);
        eq(id + " livingTextureF", "T", t.livingTextureF);
        eq(id + " invF", "M", t.invF);
        eq(id + " invCurF", "b", t.invCurF);
        eq(id + " entitySetDeadM", "j", t.entitySetDeadM);
        eq(id + " worldEntityMapF", "p", t.worldEntityMapF);
        eq(id + " entityClassG", "net.minecraft.a.b.a", t.entityClassG);
        eq(id + " itemStackClassG", "net.minecraft.a.c.j", t.itemStackClassG);
        eq(id + " itemClassG", "net.minecraft.a.c.i", t.itemClassG);
        eq(id + " blockClassG", "net.minecraft.a.a.b.s", t.blockClassG);
        eq(id + " itemEntityG", "net.minecraft.a.b.c.b", t.itemEntityG);
        eq(id + " chestClassG", "net.minecraft.a.a.b.a.b", t.chestClassG);
        eq(id + " chestStacksF", "a", t.chestStacksF);
        eq(id + " pig", "net.minecraft.a.b.b.c", t.mobClasses.get("pig"));
        eq(id + " tnt", "net.minecraft.a.b.c.a", t.mobClasses.get("tnt"));
        eq(id + " SAVE_WORLD", "net/minecraft/a/a/a|a|(Lnet/minecraft/a/a/f;"
                + "Ljava/io/OutputStream;)V|17|1|ENTRY", t.hookSpecs.get("SAVE_WORLD"));
        eq(id + " HUD_RENDER", "net/minecraft/client/c/l|a|(F)V|17|1|EXIT", t.hookSpecs.get("HUD_RENDER"));
        eq(id + " GEN_SEED", "net/minecraft/a/a/c/a|a|(Ljava/lang/String;III)"
                + "Lnet/minecraft/a/a/f;|17|1|ENTRY_AND_RESULT", t.hookSpecs.get("GEN_SEED"));
        // Band I 缺位负腿：armor 库存数组/furnace 面全不存在
        ok(t.invArmorF == null, id + " invArmorF NOT pinned (单 40 槽)");
        ok(t.tileEntityFurnaceClassG == null, id + " furnace NOT pinned");
        ok(t.displayGuiFurnaceM == null, id + " displayGUIFurnace NOT pinned");
    }

    static void band23Common(String id, VersionTable t) {
        eq(id + " getBlockM", "a", t.getBlockM);
        eq(id + " getMetaM", "e", t.getMetaM);
        eq(id + " teGetM", "j", t.teGetM);
        eq(id + " worldTimeF", "D", t.worldTimeF);
        eq(id + " difficultyF", "E", t.difficultyF);
        eq(id + " playerF", "y", t.playerF);
        eq(id + " entitySetDeadM", "k", t.entitySetDeadM);
        eq(id + " worldEntityMapF", "r", t.worldEntityMapF);
        eq(id + " entityClassG", "net.minecraft.a.c.a", t.entityClassG);
        eq(id + " itemStackClassG", "net.minecraft.a.b.k", t.itemStackClassG);
        eq(id + " itemClassG", "net.minecraft.a.b.i", t.itemClassG);
        eq(id + " itemEntityG", "net.minecraft.a.c.c.b", t.itemEntityG);
        eq(id + " invF", "N", t.invF);
        eq(id + " pig", "net.minecraft.a.c.b.c", t.mobClasses.get("pig"));
        eq(id + " tnt", "net.minecraft.a.c.c.a", t.mobClasses.get("tnt"));
        eq(id + " SAVE_WORLD", "net/minecraft/a/a/a|a|(Lnet/minecraft/a/a/g;"
                + "Ljava/io/OutputStream;)V|17|1|ENTRY", t.hookSpecs.get("SAVE_WORLD"));
        eq(id + " GEN_SEED", "net/minecraft/a/a/c/a|a|(Ljava/lang/String;III)"
                + "Lnet/minecraft/a/a/g;|17|1|ENTRY_AND_RESULT", t.hookSpecs.get("GEN_SEED"));
    }

    static void band2(String id, String sha, boolean repro) {
        VersionTable t = load(id, sha, 72, repro);
        band23Common(id, t);
        eq(id + " chestClassG", "net.minecraft.a.a.b.a.b", t.chestClassG);
        eq(id + " chestStacksF", "a", t.chestStacksF);
        eq(id + " blockClassG", "net.minecraft.a.a.b.v", t.blockClassG);
        eq(id + " healthF", "V", t.healthF);
        eq(id + " livingTextureF", "U", t.livingTextureF);
        eq(id + " invCurF", "b", t.invCurF);
        ok(t.invArmorF == null, id + " invArmorF NOT pinned (单 40 槽)");
        ok(t.tileEntityFurnaceClassG == null, id + " furnace NOT pinned");
        eq(id + " HUD_RENDER", "net/minecraft/client/c/l|a|(F)V|17|1|EXIT", t.hookSpecs.get("HUD_RENDER"));
    }

    static void band3(String id, String sha, boolean repro) {
        VersionTable t = load(id, sha, 73, repro);
        band23Common(id, t);
        eq(id + " chestClassG", "net.minecraft.a.a.b.a.b", t.chestClassG);
        eq(id + " chestStacksF", "a", t.chestStacksF);
        eq(id + " blockClassG", "net.minecraft.a.a.b.v", t.blockClassG);
        eq(id + " healthF", "W", t.healthF);
        eq(id + " livingTextureF", "V", t.livingTextureF);
        eq(id + " invArmorF", "b", t.invArmorF);
        eq(id + " invCurF", "c", t.invCurF);
        ok(t.tileEntityFurnaceClassG == null, id + " furnace NOT pinned (0218 缺位)");
        eq(id + " HUD_RENDER", "net/minecraft/client/c/l|a|(F)V|17|1|EXIT", t.hookSpecs.get("HUD_RENDER"));
    }

    public static void main(String[] args) {
        // ---- Band I 原始三件 ----
        band1("in-20100206-2103", "049b002cdd164e5c5e9b78780b12ab4dc2e80120", false);
        band1("in-20100207-1101", "054e3d3f4e2c0463f80aa323767e018e6c23c1cd", false);
        band1("in-20100207-1703", "fa8525be5612d00f6001be7d4cdb764b66e88f9d", false);
        // ---- Band II 原始四件 ----
        band2("in-20100212-1210", "5275aaf68d6388ef8278b575e95ae83ad641fe3e", false);
        band2("in-20100212-1622", "f1ae7e37e52b33753b35402e581eb65dc5bba877", false);
        band2("in-20100213", "e6bb9306dab60626ba6ffd24fc9742fd272f5acb", false);
        band2("in-20100214", "dcbe38d0e4ac2caec7e5c0f9ebcb0ec9179dcdff", false);
        // ---- Band III 原始两件 ----
        band3("in-20100218-0016", "2ba9e9a2bdac1e8af6a36819e9bb01375889b078", false);
        // 0219=TE 断代件
        VersionTable t19 = load("in-20100219", "af3d7f95ca75e130a9c5c74be0a9c09600a15686", 79, false);
        band23Common("in-20100219", t19);
        eq("in-20100219 healthF", "W", t19.healthF);
        eq("in-20100219 invArmorF", "b", t19.invArmorF);
        eq("in-20100219 blockClassG", "net.minecraft.a.a.b.x", t19.blockClassG);
        eq("in-20100219 chestClassG", "net.minecraft.a.a.b.a.c", t19.chestClassG);
        eq("in-20100219 chestStacksF", "e", t19.chestStacksF);
        eq("in-20100219 furnaceClassG", "net.minecraft.a.a.b.a.b", t19.tileEntityFurnaceClassG);
        eq("in-20100219 furnaceStacksF", "e", t19.furnaceStacksF);
        eq("in-20100219 teBurnF", "f", t19.teBurnF);
        eq("in-20100219 teCookF", "h", t19.teCookF);
        eq("in-20100219 furnaceBurnTotalF", "g", t19.furnaceBurnTotalF);
        eq("in-20100219 displayGuiFurnaceM", "a", t19.displayGuiFurnaceM);
        eq("in-20100219 HUD_RENDER", "net/minecraft/client/c/m|a|(F)V|17|1|EXIT", t19.hookSpecs.get("HUD_RENDER"));
        // ---- 高仿四件：槽=母本形制（本窗 diff 零表槽差实证）+三态 provenance 门 ----
        band1("in-20100206-2034", "984b6c35215c2ddf5bc68cf2251e60b2e501a32c", true);
        band1("in-20100207-1647", "c3bbbf1997d750ffb54a02b8d9a63ba69e13f32e", true);
        band2("in-20100211-2327", "9d11660fede0aee43c53241a2633cb89c7d6c806", true);
        band3("in-20100218-0011", "9e4dc0b50b2499f1ae8bcb2da9dae45279fc25e0", true);
        // ---- [GateFix 批（账本 §117④⑤）] 高仿四件门腿：WORLD_GATE_BYPASS 在册+mcWorldF=d
        // （0112/0113/0114 setLevel=private access 2；0122=17，World 字母随件）----
        String[][] gate4 = {
            {"in-20100112-0826", "net/minecraft/client/d|a|(Lnet/minecraft/a/b/e;)V|2|1|PREFIX_INSTALL"},
            {"in-20100113-2015", "net/minecraft/client/d|a|(Lnet/minecraft/a/b/e;)V|2|1|PREFIX_INSTALL"},
            {"in-20100114", "net/minecraft/client/d|a|(Lnet/minecraft/a/b/e;)V|2|1|PREFIX_INSTALL"},
            {"in-20100122-2251", "net/minecraft/client/d|a|(Lnet/minecraft/a/a/f;)V|17|1|PREFIX_INSTALL"},
        };
        for (int g = 0; g < gate4.length; g++) {
            VersionTable t = VersionRegistry.byVersionId(gate4[g][0]);
            ok(t != null, gate4[g][0] + " BY_ID (gate)");
            eq(gate4[g][0] + " WORLD_GATE_BYPASS", gate4[g][1],
                    t.hookSpecs.get("WORLD_GATE_BYPASS"));
            eq(gate4[g][0] + " mcWorldF", "d", t.mcWorldF);
            // [种子持久化批 §122③] 高仿四件仅 0122-2251 在适用集（Band B 三件无存盘时代）
            eq(gate4[g][0] + " createdOnF",
                    "in-20100122-2251".equals(gate4[g][0]) ? "h" : null, t.createdOnF);
        }
        // ---- [§125 HUD 批] 全表完整性门：凡 Indev 件带 HUD_RENDER 钩 ⇒ HUD 反射链
        // 三槽必在册（0202 前带曾缺=运行期 HUD_HOOK_DISABLED 事故根因，禁再回退）。----
        java.io.File[] fps = new java.io.File(FP).listFiles();
        int hudHooked = 0;
        for (int f = 0; f < fps.length; f++) {
            String fn = fps[f].getName();
            if (!fn.endsWith(".json") || !fn.startsWith("in-")) {
                continue;
            }
            VersionTable tt = VersionRegistry.byVersionId(fn.substring(0, fn.length() - 5));
            if (tt == null || !tt.hookSpecs.containsKey("HUD_RENDER")) {
                continue;
            }
            hudHooked++;
            ok(tt.hudFontF != null && tt.hudSettingsF != null && tt.hudDebugGateF != null,
                    fn + " HUD 三槽完整性");
        }
        ok(hudHooked >= 39, "Indev HUD 钩件数下界 got=" + hudHooked);
        System.out.println("A2TableIndevBandTest PASS (" + checks + " checks, hudHooked=" + hudHooked + ")");
    }
}
