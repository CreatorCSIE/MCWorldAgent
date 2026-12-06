// [B5-ARCHIVE 2026-11-22] headless test archived from %TEMP%\mcaut (source batch: A2 (0618/0629/1121)); run via java/agent/tests/run.ps1
// [L-65 四刀 2026-12-05] build1121/TARGETS_1121 硬编码退役（账本 §68）——本测改轨运行时 JSON 对榫。
package com.mcworldagent.agent;

import java.util.Map;

/**
 * a1.1.2_01 接入批验收 1（L-65 四刀改轨，账本 §68）：a1.1.2_01 运行时 JSON
 * （mca-runtime-v1）逐字段对榫——文件 ops/mobs/hooks vs 期望值 literal vs 登记表
 * （BY_ID/BY_SHA1 三路合榫）+ HookTargets.groupFor JSON 路消费腿。期望值=旧
 * mca-anchor 锚件 targets/confidence/capabilities 三面终账（el1121-1/2 活体翻案
 * saveWorld=(Lnu;)V 包装+setBlock=d、mobGiant 活锤 §13、L-35 setBlockNoNotify
 * confirmed 已固化为表值/provenance，旧锚件存 git 史；capabilities 29 OK/6
 * unconfirmed ⇔ 槽 null 性由 nullSlots/consumed 覆盖）。
 * 本批三处新面期望值对榫保留：档位三玩家回退（playerF null ⇔ playerListF=k+
 * entityClassG=kh）、HUD 换形 lu.a(FZII)V EXIT、钩五件全 public 0x0001 档位二
 * （runTick i()V、LOAD_WORLD a(cn,String) javap 复核按实钉）。
 * 宽松递归 JSON 读复用 A2TableTest 解析器（同包，包级 static）。
 */
public class A2Table1121Test {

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
                : "E:/4k/github-projects/MCWorldAgent/java/agent/registry/fingerprints/a1.1.2_01.json";
        byte[] buf = java.nio.file.Files.readAllBytes(new java.io.File(path).toPath());
        Map<String, Object> j = obj(A2TableTest.parseJson(new String(buf, "UTF-8")));

        ok("mca-runtime-v1".equals(str(j.get("schema"))), "runtime schema");
        ok("a1.1.2_01".equals(str(j.get("versionId"))), "versionId");
        ok("G3".equals(str(j.get("family"))), "family G3");
        ok("daa4b9f192d2c260837d3b98c39432324da28e86".equals(str(j.get("jarSha1"))), "anchor sha");

        VersionTable t = VersionRegistry.byJarSha1(str(j.get("jarSha1")));
        ok(t != null, "byJarSha1 finds 1121 table (JSON-loaded)");
        ok(t == VersionRegistry.byVersionId("a1.1.2_01"), "BY_ID/BY_SHA1 same-object");
        ok("a1.1.2_01".equals(t.versionId), "table versionId");
        ok("G3".equals(t.family), "table family G3");
        ok(t.jarSha1.equals(str(j.get("jarSha1"))), "table jarSha1==anchor");
        ok(VersionRegistry.activate("a1.1.2_01"), "activate by id");
        ok(VersionRegistry.current() == t, "current==1121 table");

        Map<String, Object> ops = obj(j.get("ops"));
        // 消费槽 47 件（旧锚 targets 三面终账值；文件 ops==期望==表槽 三路合榫。
        // saveWorldDesc=(Lnu;)V=el1121-1 翻案包装、setBlockM=d=el1121-2 活体定夺）
        String[][] consumed = {
                {"setBlockM", "d"}, {"getBlockM", "a"}, {"getMetaM", "e"},
                {"saveWorldM", "a"}, {"saveWorldDesc", "(Lnu;)V"},
                {"worldTimeF", "c"}, {"randSeedF", "u"},
                {"spawnXF", "o"}, {"spawnYF", "p"}, {"spawnZF", "q"},
                {"teGetM", "b"},
                {"playerListF", "k"}, {"entityClassG", "kh"},
                {"setPosRotM", "b"}, {"setPosRotDesc", "(DDDFF)V"},
                {"posXF", "ak"}, {"posYF", "al"}, {"posZF", "am"},
                {"motXF", "an"}, {"motYF", "ao"}, {"motZF", "ap"},
                {"yawF", "aq"}, {"pitchF", "ar"},
                {"healthF", "E"}, {"iframesF", "aW"},
                // [§85 HUD 缺口批] 链四槽入谱（javap 钉 g=bi/o=kd/y=fr；门=按住 F3 哨兵）
                {"hudPlayerF", "g"}, {"hudFontF", "o"},
                {"hudSettingsF", "y"}, {"hudDebugGateF", "F3"},
                {"invF", "b"}, {"invMainF", "a"}, {"invArmorF", "b"}, {"invCurF", "d"},
                {"isCountF", "a"}, {"isIdF", "c"}, {"isDmgF", "d"},
                {"addStackM", "a"}, {"itemClassG", "di"}, {"itemsF", "c"},
                {"itemEntityG", "dx"},
                {"explodeM", "a"}, {"spawnEntityM", "a"}, {"setEntityDeadM", "d"},
                {"entityListM", "i"}, {"entityListClassG", "ew"}, {"entityListLookupM", "b"},
                {"playSoundM", "a"}, {"difficultyF", "l"},
                {"setMetaSilentM", "b"}, {"getLightM", "j"}, {"blockClassG", "ly"},
        };
        ok(consumed.length == 51, "51 consumed slots");
        for (String[] c : consumed) {
            ok(c[1].equals(str(ops.get(c[0]))), c[0] + " json");
            ok(c[1].equals(slot(t, c[0])), c[0] + " table");
        }
        // 档位一 null 槽 13 件（playerF 单列=档位三：World 无玩家直字段，
        // playerListF=k+entityClassG=kh 回退已入 consumed 对榫面；
        // setmeta 连坐=observersF/light6M 未钉非 setMetaSilentM——已钉 b(IIII)V；
        // entityTypeM null=per-instance 命名未钉，EntityList ew.b(kh)String 主面）
        String[] nullSlots = {"light6M", "observersF", "scatterClassG", "entityTypeM",
                "invSizeM", "invGetM", "invSetM", "teBurnF", "teCookF",
                "idCrops", "idSapling", "cropsRipeMeta", "playerF"};
        for (String s : nullSlots) {
            ok(slot(t, s) == null, s + " null");
            ok(!ops.containsKey(s), s + " absent in ops");
        }
        ok(ops.size() == consumed.length, "ops size == consumed (" + ops.size() + ")");

        // spawn 白名单 9 件（mob=ek=EntityCreature——0327 同语义层，非 0629
        // EntityMonster 漂移；cow=am/chicken=mz 旧锚 JSON 留档不入白名单）
        Map<String, Object> mobs = obj(j.get("mobs"));
        String[][] mobSpecs = {
                {"pig", "mv"}, {"sheep", "bo"}, {"creeper", "dd"}, {"skeleton", "cw"},
                {"zombie", "mb"}, {"spider", "ax"}, {"tnt", "jd"}, {"giant", "hl"},
                {"mob", "ek"},
        };
        ok(mobs.size() == 9, "json mobs 9, got " + mobs.size());
        ok(t.mobClasses.size() == 9, "table mobClasses 9, got " + t.mobClasses.size());
        for (String[] m : mobSpecs) {
            ok(m[1].equals(str(mobs.get(m[0]))), "json mob " + m[0]);
            ok(m[1].equals(t.mobClasses.get(m[0])), "table mob " + m[0]);
        }
        ok(!t.mobClasses.containsKey("cow"), "mobCow 留档不入白名单");
        ok(!t.mobClasses.containsKey("chicken"), "mobChicken 同上");

        // 钩六元组（旧 TARGETS_1121 同形制；SAVE_WORLD=el1121-1 活体翻案 public
        // 包装 a(Lnu;)V ENTRY；LOAD_WORLD/RUN_TICK=Minecraft 未混淆主类按实 public；
        // HUD_RENDER=lu.a(FZII)V EXIT 档位二换形，a(F)V 形失效）
        Map<String, Object> hooks = obj(j.get("hooks"));
        ok(hooks.size() == 5, "hooks size 5");
        String[][] hookSpecs = {
                {"SAVE_WORLD", "cn|a|(Lnu;)V|1|1|ENTRY"},
                {"WORLD_CTOR", "cn|<init>|(Ljava/io/File;Ljava/lang/String;)V|1|1|ENTRY"},
                {"LOAD_WORLD", "net/minecraft/client/Minecraft|a|(Lcn;Ljava/lang/String;)V|1|1|ENTRY"},
                {"RUN_TICK", "net/minecraft/client/Minecraft|i|()V|1|1|ENTRY"},
                {"HUD_RENDER", "lu|a|(FZII)V|1|1|EXIT"},
        };
        for (String[] h : hookSpecs) {
            ok(h[1].equals(str(hooks.get(h[0]))), "json hook " + h[0]);
            ok(h[1].equals(t.hookSpecs.get(h[0])), "table hookSpecs " + h[0]);
        }
        ok(t.hookSpecs.size() == 5, "table hookSpecs size 5");

        // JSON 路消费腿：GROUPS 已删 1121 组，groupFor 必走 fromTable（八字段对榫，
        // label 不比；NEW_CTOR 无=superOwner 全 null）
        HookTargets.Target[] g = HookTargets.groupFor("a1.1.2_01");
        ok(g != null && g.length == 5, "groupFor JSON path 5 targets");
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

        System.out.println("A2Table1121Test PASS (" + checks + " checks)");
    }
}
