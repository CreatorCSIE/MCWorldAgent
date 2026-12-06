// [全覆盖批产 b1.7 带批 2026-11-28] b1.7 带三版对榫（仿 A2Table16FamilyTest 体例——
// 本带=75 槽零断代，钉值全继承 b1.7.3 锚）
// [L-65 六刀 2026-12-05] derive17/TARGETS_173 硬编码退役（账本 §72）——四版一律
// 运行时 JSON 件，本测改轨 JSON 路对榫（三件派生 vs b1.7.3 基准件全等+钩组 fromTable）。
package com.mcworldagent.agent;

import java.io.File;
import java.util.Map;

/**
 * b1.7/b1.7_01/b1.7.2 三版转正对榫（L-65 六刀改轨，账本 §72）：
 * 1. BY_SHA1 反查+BY_ID 同表+activate 三态（戒律 14 严格指纹，sha=version-index
 *    L370-372 原始 jar 实算值）；
 * 2. 71 ops 槽逐槽 vs registry/fingerprints/b1.7{,_01,.2}.json（mca-runtime-v1，
 *    [§89] hudPaintY0=100 入谱）+
 *    mobs 9 键——derive17 零断代案的 JSON 化实证（三件 vs 基准件 b1.7.3 逐槽全等，
 *    仅 versionId/jarSha1 两键差异）；
 * 3. 零断代钉值：三版全等基准锚 b1.7.3——healthF=Y/yawF=aS/pitchF=aT+
 *    pos aM-aO/mot aP-aR+setMetaSilentM=d（v2.1 假红判决槽：真件 (IIII)V，
 *    WorldOps getMethod 不校验返回型，钉值继承）；
 * 4. 单源继承面：family=G3+hudXyzPaint=false+capWeather/capSleep；
 * 5. 钩组 JSON 路：GROUPS 已删 173 带四组，groupFor 必走 fromTable——三版四钩
 *    八字段 vs b1.7.3 件同值（SlotVerify hooks 腿六元组三版全等的表侧复写）+
 *    forClass 命中形制（fd 1/Minecraft 2/uq 1）；
 * 6. 注入冒烟腿：实形 fd/uq 真字节（root173 合成件=带内三版同形）+ASM 合成
 *    Minecraft 逐版 transform 增长（四钩织入面三版同形）；
 * 7. b1.7.3 主件回归：派生件不改基（base 钉值面未动，独立实例）。
 */
public class A2Table17FamilyTest {
    static int checks = 0;

    static void ok(boolean c, String n) {
        checks++;
        if (!c) {
            System.out.println("FAIL: " + n);
            throw new RuntimeException("check failed: " + n);
        }
    }

    static final String FP = "E:/4k/github-projects/MCWorldAgent/java/agent/registry/fingerprints/";

    /** {versionId, jarSha1}——sha 对榫 JSON 实算值（version-index L370-372
     *  原始 jar；b1.7.1 不存在、b1.7.10 假件不收）。 */
    static final String[][] THREE = {
        {"b1.7", "ad7960853437bcab86bd72c4a1b95f6fe19f4258"},
        {"b1.7_01", "b0f67f3105e32b1a905d934f1e56117ef45d7148"},
        {"b1.7.2", "7dc50cc5e2ff204a7283f0c7d38cd0370b49875b"},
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
        VersionTable base = VersionRegistry.byVersionId("b1.7.3");
        ok(base != null, "b1.7.3 基表在位（JSON 装载）");
        Map baseJ = A2TableTest.obj(A2TableTest.parseJson(new String(
                java.nio.file.Files.readAllBytes(new File(FP + "b1.7.3.json").toPath()),
                "UTF-8")));
        Map baseOps = A2TableTest.obj(baseJ.get("ops"));
        Map baseMobs = A2TableTest.obj(baseJ.get("mobs"));
        Map baseHooks = A2TableTest.obj(baseJ.get("hooks"));
        byte[] rawFd = readTmp("a2out173\\fd.class");
        byte[] rawUq = readTmp("a2out173\\uq.class");
        byte[] rawMc = InjectSmoke173Test.asmMinecraft173();
        for (int i = 0; i < THREE.length; i++) {
            String id = THREE[i][0];
            String sha = THREE[i][1];
            // ---- 1. 注册三态 ----
            VersionTable t = VersionRegistry.byJarSha1(sha);
            ok(t != null && id.equals(t.versionId), id + " byJarSha1 反查");
            ok(t == VersionRegistry.byVersionId(id), id + " byVersionId 同表");
            ok(VersionRegistry.activate(id), id + " activate");
            ok(t != base, id + " 独立实例（不占 b1.7.3 主表）");
            // ---- 2. 单源继承面 ----
            ok("G3".equals(t.family), id + " family=G3");
            ok(Boolean.FALSE.equals(t.hudXyzPaint), id + " hudXyzPaint=false 继承");
            ok(Boolean.TRUE.equals(t.capWeather) && Boolean.TRUE.equals(t.capSleep),
                    id + " capWeather/capSleep 继承");
            // ---- 3. 零断代钉值（全等基准锚——SlotVerify v2.1 75/75 判决的表侧复写） ----
            ok("Y".equals(t.healthF) && "aS".equals(t.yawF) && "aT".equals(t.pitchF),
                    id + " 三槽 healthF/yawF/pitchF=Y/aS/aT");
            ok("aM".equals(t.posXF) && "aN".equals(t.posYF) && "aO".equals(t.posZF)
                    && "aP".equals(t.motXF) && "aQ".equals(t.motYF) && "aR".equals(t.motZF),
                    id + " double 组 pos aM-aO/mot aP-aR");
            ok("d".equals(t.setMetaSilentM), id + " setMetaSilentM=d（v2.1 假红槽=void 真件继承）");
            // ---- 4. 运行时 JSON 件对榫（71 ops+mobs 9，逐键 vs 表 vs 基准件） ----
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
            ok(bc == 71, id + " 71 槽 got " + bc);
            Map mobs = A2TableTest.obj(j.get("mobs"));
            int mn = 0;
            for (Object mk : mobs.keySet()) {
                ok(A2TableTest.str(mobs.get(mk)).equals(t.mobClasses.get(mk)), id + " mob " + mk);
                ok(mobs.get(mk).equals(baseMobs.get(mk)), id + " mob " + mk + " vs 基准件");
                mn++;
            }
            ok(mn == 9 && t.mobClasses.size() == 9, id + " mobClasses 9");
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
            ok(HookTargets.forClass("fd").length == 1
                    && HookTargets.forClass("net/minecraft/client/Minecraft").length == 2
                    && HookTargets.forClass("uq").length == 1, id + " forClass 命中形制 1/2/1");
            // ---- 6. 注入冒烟腿（三版同形=带内零断代的织入面实证） ----
            byte[] w1 = new Transformers().transform(null, "fd", null, null, rawFd);
            ok(w1 != null && w1.length > rawFd.length, id + " fd SAVE_WORLD 织入增长");
            byte[] w2 = new Transformers().transform(null, "uq", null, null, rawUq);
            ok(w2 != null && w2.length > rawUq.length, id + " uq HUD 织入增长");
            byte[] w3 = new Transformers().transform(null, "net/minecraft/client/Minecraft",
                    null, null, rawMc);
            ok(w3 != null && w3.length > rawMc.length, id + " Minecraft LOAD/RUN_TICK 织入增长");
        }
        // ---- 7. b1.7.3 主件回归（派生不改基） ----
        ok("Y".equals(base.healthF) && "aS".equals(base.yawF) && "aT".equals(base.pitchF)
                && "d".equals(base.setMetaSilentM),
                "b1.7.3 主件钉值面未动（派生件独立实例）");
        System.out.println("A2Table17FamilyTest PASS (" + checks + " checks)");
    }
}
