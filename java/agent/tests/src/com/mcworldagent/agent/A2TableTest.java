// [B5-ARCHIVE 2026-11-22] headless test archived from %TEMP%\mcaut (source batch: A2 (0618/0629/1121)); run via java/agent/tests/run.ps1
// [L-65 二刀 2026-12-05] build0618/TARGETS_0618 硬编码退役（账本 §66）——本测改轨运行时 JSON 对榫。
package com.mcworldagent.agent;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * A2 验收 1+2（L-65 二刀改轨，账本 §66）：0618 运行时 JSON（mca-runtime-v1）
 * 逐字段对榫——文件 ops/hooks vs 期望值 literal vs 登记表（BY_ID/BY_SHA1 三路合榫）。
 * 期望值=旧 mca-anchor 锚件 targets/confidence/capabilities 三面终账（三档建模
 * spec §6.1/§6.2；16 unconfirmed ⇔ null 槽、19 OK ⇔ 非 null 槽、entityType
 * rejected 已固化为表值，旧锚件存 git 史）。本测自带宽松递归 JSON 读（兜底）。
 */
public class A2TableTest {

    static int checks = 0;

    static void ok(boolean c, String msg) {
        checks++;
        if (!c) {
            throw new AssertionError(msg);
        }
    }

    static Object slot(VersionTable t, String name) throws Exception {
        Field f = VersionTable.class.getDeclaredField(name);
        f.setAccessible(true);
        return f.get(t);
    }

    // ---------- 宽松 JSON ----------
    static Object parseJson(String s) {
        int[] p = {0};
        Object v = pv(s, p);
        ws(s, p);
        ok(p[0] == s.length(), "json trailing");
        return v;
    }

    static void ws(String s, int[] p) {
        while (p[0] < s.length() && Character.isWhitespace(s.charAt(p[0]))) {
            p[0]++;
        }
    }

    static Object pv(String s, int[] p) {
        ws(s, p);
        char c = s.charAt(p[0]);
        if (c == '{') {
            p[0]++;
            Map<String, Object> m = new HashMap<String, Object>();
            ws(s, p);
            if (s.charAt(p[0]) == '}') {
                p[0]++;
                return m;
            }
            while (true) {
                ws(s, p);
                ok(s.charAt(p[0]) == '"', "key quote");
                String k = (String) pstr(s, p);
                ws(s, p);
                ok(s.charAt(p[0]) == ':', "colon");
                p[0]++;
                m.put(k, pv(s, p));
                ws(s, p);
                char d = s.charAt(p[0]);
                if (d == ',') {
                    p[0]++;
                    continue;
                }
                ok(d == '}', "obj end");
                p[0]++;
                return m;
            }
        }
        if (c == '[') {
            p[0]++;
            List<Object> l = new ArrayList<Object>();
            ws(s, p);
            if (s.charAt(p[0]) == ']') {
                p[0]++;
                return l;
            }
            while (true) {
                l.add(pv(s, p));
                ws(s, p);
                char d = s.charAt(p[0]);
                if (d == ',') {
                    p[0]++;
                    continue;
                }
                ok(d == ']', "arr end");
                p[0]++;
                return l;
            }
        }
        if (c == '"') {
            return pstr(s, p);
        }
        if (s.startsWith("true", p[0])) {
            p[0] += 4;
            return Boolean.TRUE;
        }
        if (s.startsWith("false", p[0])) {
            p[0] += 5;
            return Boolean.FALSE;
        }
        if (s.startsWith("null", p[0])) {
            p[0] += 4;
            return null;
        }
        int st = p[0];
        while (p[0] < s.length() && "+-.eE0123456789".indexOf(s.charAt(p[0])) >= 0) {
            p[0]++;
        }
        return Double.valueOf(s.substring(st, p[0]));
    }

    static String pstr(String s, int[] p) {
        ok(s.charAt(p[0]) == '"', "str quote");
        p[0]++;
        StringBuilder b = new StringBuilder();
        while (s.charAt(p[0]) != '"') {
            char c = s.charAt(p[0]);
            if (c == '\\') {
                p[0]++;
                char e = s.charAt(p[0]);
                b.append(e == 'n' ? '\n' : e == 't' ? '\t' : e);
            } else {
                b.append(c);
            }
            p[0]++;
        }
        p[0]++;
        return b.toString();
    }

    @SuppressWarnings("unchecked")
    static Map<String, Object> obj(Object o) {
        return (Map<String, Object>) o;
    }

    static String str(Object o) {
        return o == null ? null : (String) o;
    }

    // ---------- 主流程 ----------
    public static void main(String[] a) throws Exception {
        String path = a.length > 0 ? a[0]
                : "E:/4k/github-projects/MCWorldAgent/java/agent/registry/fingerprints/inf-20100618.json";
        byte[] buf = java.nio.file.Files.readAllBytes(new java.io.File(path).toPath());
        Map<String, Object> j = obj(parseJson(new String(buf, "UTF-8")));

        ok("mca-runtime-v1".equals(str(j.get("schema"))), "runtime schema");
        ok("inf-20100618".equals(str(j.get("versionId"))), "versionId");
        ok("G2".equals(str(j.get("family"))), "family G2");
        ok("89eab2c1a353707cc00f074dffba9cb7a4f5e304".equals(str(j.get("jarSha1"))), "anchor sha");

        VersionTable t = VersionRegistry.byJarSha1(str(j.get("jarSha1")));
        ok(t != null, "byJarSha1 finds 0618 table (JSON-loaded)");
        ok(t == VersionRegistry.byVersionId("inf-20100618"), "BY_ID/BY_SHA1 same-object");
        ok("inf-20100618".equals(t.versionId), "table versionId");
        ok("G2".equals(t.family), "table family G2");
        ok(t.jarSha1.equals(str(j.get("jarSha1"))), "table jarSha1==anchor");

        Map<String, Object> ops = obj(j.get("ops"));
        // 消费槽 34 件（旧锚 targets 三面终账值；文件 ops==期望==表槽 三路合榫）
        String[][] consumed = {
                {"setBlockM", "c"}, {"getBlockM", "a"}, {"getMetaM", "d"},
                {"saveWorldM", "b"}, {"saveWorldDesc", "(Z)V"},
                {"worldTimeF", "b"}, {"randSeedF", "m"},
                {"spawnXF", "i"}, {"spawnYF", "j"}, {"spawnZF", "k"},
                {"playerF", "e"}, {"teGetM", "i"},
                {"setPosRotM", "b"}, {"setPosRotDesc", "(DDDFF)V"},
                {"posXF", "h"}, {"posYF", "i"}, {"posZF", "j"},
                {"motXF", "k"}, {"motYF", "l"}, {"motZF", "m"},
                {"yawF", "n"}, {"pitchF", "o"}, {"healthF", "Z"},
                {"invF", "b"}, {"invMainF", "a"}, {"invArmorF", "b"}, {"invCurF", "c"},
                {"isCountF", "a"}, {"isIdF", "c"}, {"isDmgF", "d"},
                {"entityListM", "j"}, {"entityListClassG", "net.minecraft.a.c.e"},
                {"entityListLookupM", "a"}, {"blockClassG", "net.minecraft.a.a.b.aa"},
        };
        for (String[] c : consumed) {
            ok(c[1].equals(str(ops.get(c[0]))), c[0] + " json");
            ok(c[1].equals(slot(t, c[0])), c[0] + " table");
        }
        // entityType rejected（el0618-1 活体翻案：o()=EntityLiving 皮肤路径 Y，贴图陷阱）
        // ——旧锚 target 留 git 史，表槽必须 null，未注册件走类简名保底
        ok(!ops.containsKey("entityTypeM"), "entityType rejected -> absent in ops");
        // 档位一 null 槽（16 unconfirmed ⇔ null，spec §3；getplayer/sethealth 已随 healthF 转正）
        String[] nullSlots = {"iframesF", "addStackM", "itemClassG", "itemsF",
                "explodeM", "spawnEntityM", "setEntityDeadM", "entityTypeM",
                "playSoundM", "setMetaSilentM", "light6M", "getLightM", "observersF",
                "difficultyF", "scatterClassG", "invSizeM", "invGetM", "invSetM",
                "teBurnF", "teCookF", "itemEntityG", "idCrops", "idSapling", "cropsRipeMeta"};
        for (String s : nullSlots) {
            ok(slot(t, s) == null, s + " null");
            ok(!ops.containsKey(s), s + " absent in ops");
        }
        ok(ops.size() == consumed.length, "ops size == consumed (" + ops.size() + ")");
        ok(t.mobClasses.isEmpty(), "mobClasses empty");
        ok(!j.containsKey("mobs"), "no mobs section");

        // 钩六元组（旧 TARGETS_0618 同形制；SAVE_WORLD=F1 裁决 2026-11-21 core b(Z)V，
        // LOAD_WORLD=A3 实跑终审装载即捕获，HUD_RENDER=A3 补钉 EXIT 0x0011）
        Map<String, Object> hooks = obj(j.get("hooks"));
        ok(hooks.size() == 4, "hooks size 4");
        String[][] hookSpecs = {
                {"SAVE_WORLD", "net/minecraft/a/a/g|b|(Z)V|2|1|ENTRY"},
                {"LOAD_WORLD", "net/minecraft/client/d|a|(Lnet/minecraft/a/a/g;Ljava/lang/String;)V|2|1|ENTRY"},
                {"RUN_TICK", "net/minecraft/client/d|l|()V|2|1|ENTRY"},
                {"HUD_RENDER", "net/minecraft/client/c/m|a|(F)V|17|1|EXIT"},
        };
        for (String[] h : hookSpecs) {
            ok(h[1].equals(str(hooks.get(h[0]))), "json hook " + h[0]);
            ok(h[1].equals(t.hookSpecs.get(h[0])), "table hookSpecs " + h[0]);
        }
        ok(t.hookSpecs.size() == 4, "table hookSpecs size 4");

        // 0327 表新字段（A1 回归配套）
        VersionTable t327 = VersionRegistry.byJarSha1("47b1b32430a211520993552ba0a5e00c1af44724");
        ok(t327 != null && "inf-20100327".equals(t327.versionId), "0327 by sha");
        ok("(Z)V".equals(t327.saveWorldDesc), "0327 saveWorldDesc");
        ok("(DDDFF)V".equals(t327.setPosRotDesc), "0327 setPosRotDesc");

        System.out.println("A2TableTest PASS (" + checks + " checks)");
    }
}
