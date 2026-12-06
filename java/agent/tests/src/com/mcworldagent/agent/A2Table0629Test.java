// [B5-ARCHIVE 2026-11-22] headless test archived from %TEMP%\mcaut (source batch: A2 (0618/0629/1121)); run via java/agent/tests/run.ps1
// [L-65 三刀 2026-12-05] build0629/TARGETS_0629 硬编码退役（账本 §67）——本测改轨运行时 JSON 对榫。
package com.mcworldagent.agent;

import java.util.Map;

/**
 * 0629 接入批验收 1（L-65 三刀改轨，账本 §67）：0629 运行时 JSON（mca-runtime-v1）
 * 逐字段对榫——文件 ops/mobs/hooks vs 期望值 literal vs 登记表（BY_ID/BY_SHA1 三路
 * 合榫）+ HookTargets.groupFor JSON 路消费腿。期望值=旧 mca-anchor 锚件
 * targets/confidence/capabilities 三面终账（saveWorld=(Liw;)V 双翻案、
 * entityType rejected、L-35 mob=hh/monster=gl 正名已固化为表值，旧锚件存 git 史；
 * capabilities 26 OK/9 unconfirmed ⇔ 槽 null 性由 nullSlots/consumed 覆盖）。
 * 宽松递归 JSON 读复用 A2TableTest 解析器（同包，包级 static）。
 */
public class A2Table0629Test {

    static int checks = 0;

    static void ok(boolean c, String msg) {
        checks++;
        if (!c) {
            throw new AssertionError(msg);
        }
    }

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

    public static void main(String[] a) throws Exception {
        String path = a.length > 0 ? a[0]
                : "E:/4k/github-projects/MCWorldAgent/java/agent/registry/fingerprints/inf-20100629.json";
        byte[] buf = java.nio.file.Files.readAllBytes(new java.io.File(path).toPath());
        Map<String, Object> j = obj(A2TableTest.parseJson(new String(buf, "UTF-8")));

        ok("mca-runtime-v1".equals(str(j.get("schema"))), "runtime schema");
        ok("inf-20100629".equals(str(j.get("versionId"))), "versionId");
        ok("G3".equals(str(j.get("family"))), "family G3");
        ok("eb50bce3cb542488b3039aa0f4c3c0ec7595ab24".equals(str(j.get("jarSha1"))), "anchor sha");

        VersionTable t = VersionRegistry.byJarSha1(str(j.get("jarSha1")));
        ok(t != null, "byJarSha1 finds 0629 table (JSON-loaded)");
        ok(t == VersionRegistry.byVersionId("inf-20100629"), "BY_ID/BY_SHA1 same-object");
        ok("inf-20100629".equals(t.versionId), "table versionId");
        ok("G3".equals(t.family), "table family G3");
        ok(t.jarSha1.equals(str(j.get("jarSha1"))), "table jarSha1==anchor");

        Map<String, Object> ops = obj(j.get("ops"));
        // 消费槽 44 件（旧锚 targets 三面终账值+HUD 链漂移二槽 [sec.88]；
        // 文件 ops==期望==表槽 三路合榫）
        String[][] consumed = {
                {"setBlockM", "c"}, {"getBlockM", "a"}, {"getMetaM", "d"},
                {"saveWorldM", "a"}, {"saveWorldDesc", "(Liw;)V"},
                {"worldTimeF", "b"}, {"randSeedF", "m"},
                {"spawnXF", "i"}, {"spawnYF", "j"}, {"spawnZF", "k"},
                {"playerF", "f"}, {"teGetM", "b"},
                {"setPosRotM", "b"}, {"setPosRotDesc", "(DDDFF)V"},
                {"posXF", "j"}, {"posYF", "k"}, {"posZF", "l"},
                {"motXF", "m"}, {"motYF", "n"}, {"motZF", "o"},
                {"yawF", "p"}, {"pitchF", "q"}, {"healthF", "ab"},
                {"invF", "b"}, {"invMainF", "a"}, {"invArmorF", "b"}, {"invCurF", "c"},
                {"isCountF", "a"}, {"isIdF", "c"}, {"isDmgF", "d"},
                {"addStackM", "a"}, {"itemClassG", "fz"}, {"itemsF", "b"},
                {"itemEntityG", "gt"},
                {"explodeM", "a"}, {"spawnEntityM", "a"}, {"setEntityDeadM", "b"},
                {"entityListM", "h"}, {"entityListClassG", "ht"}, {"entityListLookupM", "a"},
                {"playSoundM", "a"}, {"blockClassG", "gk"},
                // [sec.88 HUD 链漂移钉] at.l->ef(font) / at.r->iu(settings)；
                // player=f gate=d 与回退同值不钉
                {"hudFontF", "l"}, {"hudSettingsF", "r"},
        };
        for (String[] c : consumed) {
            ok(c[1].equals(str(ops.get(c[0]))), c[0] + " json");
            ok(c[1].equals(slot(t, c[0])), c[0] + " table");
        }
        // entityType rejected（em.r()String=基类 aconst_null 死桩，0618 判决同族）——
        // 旧锚 target 留 git 史，表槽必须 null，未注册件走类简名保底
        ok(!ops.containsKey("entityTypeM"), "entityType rejected -> absent in ops");
        // 档位一 null 槽（9 unconfirmed 面 ⇔ null，spec §6.1；getplayer/sethealth
        // 已随 healthF=ab 转正，teGetM 已钉=resolveTe 可通，chest/furnace 内部面仍欠）
        String[] nullSlots = {"iframesF", "entityTypeM", "setMetaSilentM", "light6M",
                "getLightM", "observersF", "difficultyF", "scatterClassG",
                "invSizeM", "invGetM", "invSetM", "teBurnF", "teCookF",
                "idCrops", "idSapling", "cropsRipeMeta"};
        for (String s : nullSlots) {
            ok(slot(t, s) == null, s + " null");
            ok(!ops.containsKey(s), s + " absent in ops");
        }
        ok(ops.size() == consumed.length, "ops size == consumed (" + ops.size() + ")");

        // spawn 白名单 10 件（L-35 kind 正名批：mob=hh EntityCreature、monster=gl
        // EntityMonster——javap 链 em<-jv<-hh<-gl 四层实锤；tnt=cy/giant=aa 构造健在）
        Map<String, Object> mobs = obj(j.get("mobs"));
        String[][] mobSpecs = {
                {"pig", "hx"}, {"sheep", "dk"}, {"creeper", "ft"}, {"skeleton", "fj"},
                {"zombie", "gr"}, {"spider", "cf"}, {"tnt", "cy"}, {"giant", "aa"},
                {"mob", "hh"}, {"monster", "gl"},
        };
        ok(mobs.size() == 10, "json mobs 10, got " + mobs.size());
        ok(t.mobClasses.size() == 10, "table mobClasses 10, got " + t.mobClasses.size());
        for (String[] m : mobSpecs) {
            ok(m[1].equals(str(mobs.get(m[0]))), "json mob " + m[0]);
            ok(m[1].equals(t.mobClasses.get(m[0])), "table mob " + m[0]);
        }

        // 钩六元组（旧 TARGETS_0629 同形制；SAVE_WORLD=el0629-2 活体翻案 public 包装
        // a(Liw;)V 0x0011 ENTRY——iw 具体类 Proxy 作废，ops 传 null 直调；
        // HUD_RENDER=gf.a(F)V 0x0011 EXIT 与 0327/0618 全同形）
        Map<String, Object> hooks = obj(j.get("hooks"));
        ok(hooks.size() == 4, "hooks size 4");
        String[][] hookSpecs = {
                {"SAVE_WORLD", "ez|a|(Liw;)V|17|1|ENTRY"},
                {"LOAD_WORLD", "at|a|(Lez;Ljava/lang/String;)V|2|1|ENTRY"},
                {"RUN_TICK", "at|m|()V|2|1|ENTRY"},
                {"HUD_RENDER", "gf|a|(F)V|17|1|EXIT"},
        };
        for (String[] h : hookSpecs) {
            ok(h[1].equals(str(hooks.get(h[0]))), "json hook " + h[0]);
            ok(h[1].equals(t.hookSpecs.get(h[0])), "table hookSpecs " + h[0]);
        }
        ok(t.hookSpecs.size() == 4, "table hookSpecs size 4");

        // JSON 路消费腿：GROUPS 已删 0629 组，groupFor 必走 fromTable（八字段对榫，
        // label 不比；NEW_CTOR 无=superOwner 全 null）
        HookTargets.Target[] g = HookTargets.groupFor("inf-20100629");
        ok(g != null && g.length == 4, "groupFor JSON path 4 targets");
        for (String[] h : hookSpecs) {
            HookTargets.Target found = null;
            for (int i = 0; i < g.length; i++) {
                if (HookTargets.hookIdOf(h[0]).equals(g[i].hookId)) {
                    found = g[i];
                }
            }
            ok(found != null, "groupFor has " + h[0]);
            if (found == null) {
                continue;
            }
            String[] p = h[1].split("\\|", -1);
            ok(p[0].equals(found.className), h[0] + " class");
            ok(p[1].equals(found.methodName), h[0] + " method");
            ok(p[2].equals(found.desc), h[0] + " desc");
            ok(Integer.parseInt(p[3]) == found.access, h[0] + " access");
            ok(Integer.parseInt(p[4]) == found.expectedHits, h[0] + " hits");
            ok(HookTargets.modeOf(p[5]) == found.injectMode, h[0] + " mode");
            ok(found.superOwner == null, h[0] + " superOwner null");
        }

        System.out.println("A2Table0629Test PASS (" + checks + " checks)");
    }
}
