// [全覆盖批产 b1.8 带批 2026-11-28] b1.8 带两版内建表对榫（仿 A2Table17FamilyTest
// 体例——本带=74 槽零断代，钉值全继承 b1.8.1 锚；pre1 两件=独立映射带留案不收）
// [L-65 七刀 2026-12-06] build181/derive18/TARGETS_181 硬编码退役（账本 §73）——
// 三版一律运行时 JSON 件，本测改轨 JSON 路对榫（两件派生 vs b1.8.1 基准件全等+
// 钩组 fromTable）。
package com.mcworldagent.agent;

import java.io.File;
import java.util.Map;

/**
 * b1.8/b1.8-pre2 两版转正对榫（L-65 七刀改轨，账本 §73）：
 * 1. BY_SHA1 反查+BY_ID 同表+activate 三态（戒律 14 严格指纹，sha=version-index
 *    L377-378 原始 jar 实算值）；
 * 2. 96 ops 槽逐槽 vs registry/fingerprints/b1.8{,-pre2}.json（mca-runtime-v1）+
 *    mobs 8 键——derive18 零断代案的 JSON 化实证（两件 vs 基准件 b1.8.1 逐槽全等，
 *    仅 versionId/jarSha1 两键差异）；
 * 3. 零断代钉值：两版全等基准锚 b1.8.1——healthF=bz/iframesF=aa/yawF=u/pitchF=v+
 *    pos o/p/q/mot r/s/t+setMetaSilentM=f+itemClassG=sv/itemsF=f+
 *    entityListClassG=um+difficultyF=v+biomeNameF=l+invGetM=d_
 *    （旧 F6 draft 漂移面 gb/hy/q/p/y 终裁不成立）；
 * 4. 单源继承面：family=G3+hudXyzPaint=false+capWeather/capSleep+
 *    b1.8+ 新面 capXp/capHunger/capEffect/capGamemode（181 首版实装随带继承）；
 * 5. 钩组 JSON 路：GROUPS 已删 181 带三组，groupFor 必走 fromTable——两版四钩
 *    八字段 vs b1.8.1 件同值（SlotVerify hooks 腿六元组两版全等的表侧复写）+
 *    forClass 命中形制（rv 1/Minecraft 2/abj 1）；
 * 6. 注入冒烟腿：实形 rv/abj 真字节（a2out181 合成件=带内两版同形）+ASM 合成
 *    Minecraft 逐版 transform 增长（四钩织入面两版同形）；
 * 7. b1.8.1 主件回归：派生不改基（base 钉值面未动，独立实例）。
 */
public class A2Table18FamilyTest {
    static int checks = 0;

    static void ok(boolean c, String n) {
        checks++;
        if (!c) {
            System.out.println("FAIL: " + n);
            throw new RuntimeException("check failed: " + n);
        }
    }

    static final String FP = "E:/4k/github-projects/MCWorldAgent/java/agent/registry/fingerprints/";

    /** {versionId, jarSha1}——sha 对榫 JSON 实算值（version-index L377-378
     *  原始 jar；121559 构建不在库、pre1 两件独立映射带不收）。 */
    static final String[][] TWO = {
        {"b1.8", "3139e9c29b2c74f59ea04de760ac2af5bc21b410"},
        {"b1.8-pre2", "44191f2895bf1e064269c9279778f2e3e9c3c9c7"},
    };

    static byte[] readTmp(String rel) throws Exception {
        return java.nio.file.Files.readAllBytes(
                new File(System.getProperty("java.io.tmpdir"), "mcaut\\tests-out\\" + rel).toPath());
    }

    /** JSON 值（String/Boolean/Number，测试侧解析器数字=Double）与表槽值等值归一比较。 */
    static boolean same(Object jv, Object lv) {
        if (lv instanceof Integer && jv instanceof Number) {
            return ((Number) jv).intValue() == ((Integer) lv).intValue();
        }
        return jv != null && jv.equals(lv);
    }

    @SuppressWarnings("unchecked")
    public static void main(String[] a) throws Exception {
        VersionTable base = VersionRegistry.byVersionId("b1.8.1");
        ok(base != null, "b1.8.1 基表在位（JSON 装载）");
        Map baseJ = A2TableTest.obj(A2TableTest.parseJson(new String(
                java.nio.file.Files.readAllBytes(new File(FP + "b1.8.1.json").toPath()),
                "UTF-8")));
        Map baseOps = A2TableTest.obj(baseJ.get("ops"));
        Map baseMobs = A2TableTest.obj(baseJ.get("mobs"));
        Map baseHooks = A2TableTest.obj(baseJ.get("hooks"));
        byte[] rawRv = readTmp("a2out181\\rv.class");
        byte[] rawAbj = readTmp("a2out181\\abj.class");
        byte[] rawMc = InjectSmoke181Test.asmMinecraft181();
        for (int i = 0; i < TWO.length; i++) {
            String id = TWO[i][0];
            String sha = TWO[i][1];
            // ---- 1. 注册三态 ----
            VersionTable t = VersionRegistry.byJarSha1(sha);
            ok(t != null && id.equals(t.versionId), id + " byJarSha1 反查");
            ok(t == VersionRegistry.byVersionId(id), id + " byVersionId 同表");
            ok(VersionRegistry.activate(id), id + " activate");
            ok(t != base, id + " 独立实例（不占 b1.8.1 主表）");
            // ---- 2. 单源继承面 ----
            ok("G3".equals(t.family), id + " family=G3");
            ok(Boolean.FALSE.equals(t.hudXyzPaint), id + " hudXyzPaint=false 继承");
            ok(Boolean.TRUE.equals(t.capWeather) && Boolean.TRUE.equals(t.capSleep),
                    id + " capWeather/capSleep 继承");
            ok(Boolean.TRUE.equals(t.capXp) && Boolean.TRUE.equals(t.capHunger)
                            && Boolean.TRUE.equals(t.capEffect) && Boolean.TRUE.equals(t.capGamemode),
                    id + " b1.8+ 新面 capXp/capHunger/capEffect/capGamemode 继承");
            // ---- 3. 零断代钉值（全等基准锚——SlotVerify v2.1 74/74 判决的表侧复写） ----
            ok("bz".equals(t.healthF) && "aa".equals(t.iframesF)
                    && "u".equals(t.yawF) && "v".equals(t.pitchF),
                    id + " 四槽 healthF/iframesF/yawF/pitchF=bz/aa/u/v");
            ok("o".equals(t.posXF) && "p".equals(t.posYF) && "q".equals(t.posZF)
                    && "r".equals(t.motXF) && "s".equals(t.motYF) && "t".equals(t.motZF),
                    id + " double 组 pos o-q/mot r-t");
            ok("f".equals(t.setMetaSilentM), id + " setMetaSilentM=f（b1.7.3=d 断代带值）");
            ok("sv".equals(t.itemClassG) && "f".equals(t.itemsF),
                    id + " itemClassG/itemsF=sv/f（旧 F6 draft gb/c 漂移终裁）");
            ok("um".equals(t.entityListClassG), id + " entityListClassG=um（旧 F6 draft hy 漂移终裁）");
            ok("v".equals(t.difficultyF) && "q".equals(t.hudFontF) && "z".equals(t.hudSettingsF),
                    id + " difficultyF/hudFontF/hudSettingsF=v/q/z（旧 F6 draft q/p/y 漂移终裁）");
            ok("l".equals(t.biomeNameF) && "d_".equals(t.invGetM), id + " biomeNameF/invGetM=l/d_");
            // ---- 4. 运行时 JSON 件对榫（98 ops+mobs 8，逐键 vs 表 vs 基准件；[§89] hudPaintY0=116/[§89b] hudSeedPaint=false 入谱） ----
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
                ok(same(jv, A2TableTest.slot(t, key)), id + " ops " + key);
                ok(jv.equals(baseOps.get(key)), id + " ops " + key + " vs 基准件");
                bc++;
            }
            ok(bc == 98, id + " 98 槽 got " + bc);
            Map mobs = A2TableTest.obj(j.get("mobs"));
            int mn = 0;
            for (Object mk : mobs.keySet()) {
                ok(A2TableTest.str(mobs.get(mk)).equals(t.mobClasses.get(mk)), id + " mob " + mk);
                ok(mobs.get(mk).equals(baseMobs.get(mk)), id + " mob " + mk + " vs 基准件");
                mn++;
            }
            ok(mn == 8 && t.mobClasses.size() == 8, id + " mobClasses 8（mob 槽摘除面）");
            // ---- 5. 钩组 JSON 路（GROUPS 已删，fromTable 八字段 vs 基准件同值） ----
            Map hooks = A2TableTest.obj(j.get("hooks"));
            ok(hooks.size() == 4 && t.hookSpecs.size() == 4, id + " hooks 4");
            HookTargets.Target[] g = HookTargets.groupFor(id);
            ok(g != null && g.length == 4, id + " groupFor JSON path 4 targets");
            for (Object hk : hooks.keySet()) {
                String key = (String) hk;
                ok(hooks.get(key).equals(baseHooks.get(key)), id + " hook " + key + " vs 基准件");
                HookTargets.Target found = null;
                for (int k = 0; k < g.length; k++) {
                    if (HookTargets.hookIdOf(key).equals(g[k].hookId)) {
                        found = g[k];
                    }
                }
                ok(found != null, id + " groupFor has " + key);
                if (found == null) {
                    continue;
                }
                String[] p = ((String) hooks.get(key)).split("\\|", -1);
                ok(p[0].equals(found.className) && p[1].equals(found.methodName)
                        && p[2].equals(found.desc) && Integer.parseInt(p[3]) == found.access
                        && Integer.parseInt(p[4]) == found.expectedHits
                        && HookTargets.modeOf(p[5]) == found.injectMode
                        && found.superOwner == null, id + " hook " + key + " 八字段");
            }
            HookTargets.activate(id);
            ok(HookTargets.forClass("rv").length == 1
                    && HookTargets.forClass("net/minecraft/client/Minecraft").length == 2
                    && HookTargets.forClass("abj").length == 1, id + " forClass 命中形制 1/2/1");
            // ---- 6. 注入冒烟腿（两版同形=带内零断代的织入面实证） ----
            byte[] w1 = new Transformers().transform(null, "rv", null, null, rawRv);
            ok(w1 != null && w1.length > rawRv.length, id + " rv SAVE_WORLD 织入增长");
            byte[] w2 = new Transformers().transform(null, "abj", null, null, rawAbj);
            ok(w2 != null && w2.length > rawAbj.length, id + " abj HUD 织入增长");
            byte[] w3 = new Transformers().transform(null, "net/minecraft/client/Minecraft",
                    null, null, rawMc);
            ok(w3 != null && w3.length > rawMc.length, id + " Minecraft LOAD/RUN_TICK 织入增长");
        }
        // ---- 7. b1.8.1 主件回归（派生不改基） ----
        ok("bz".equals(base.healthF) && "u".equals(base.yawF) && "v".equals(base.pitchF)
                && "f".equals(base.setMetaSilentM) && "sv".equals(base.itemClassG),
                "b1.8.1 主件钉值面未动（派生件独立实例）");
        System.out.println("A2Table18FamilyTest PASS (" + checks + " checks)");
    }
}
