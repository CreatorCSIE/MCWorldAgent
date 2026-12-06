// [B5-ARCHIVE 2026-11-22] headless test archived from %TEMP%\mcaut (source batch: A2 b1.2_02); run via java/agent/tests/run.ps1
// [L-65 五刀 2026-12-05] build1202/TARGETS_1202 硬编码退役（账本 §71）——本测改轨运行时 JSON 对榫。
package com.mcworldagent.agent;

import java.util.Map;

/**
 * b1.2_02 接入批验收（L-65 五刀改轨，账本 §71）：b1.2_02 运行时 JSON
 * （mca-runtime-v1）逐字段对榫——文件 ops/mobs/hooks vs 期望值 literal vs 登记表
 * （BY_ID/BY_SHA1+两态同名版 LW 别名件 093f371e 三路合榫）+ HookTargets.groupFor
 * JSON 路消费腿。期望值=旧 mca-anchor 锚件 targets/confidence/capabilities 三面
 * 终账（借 b1.2 tiny 15/15 classlist 同形+方法级对榫、el1202-* 活体冒烟、
 * explode 返回型 V→Lmc; c11b777 翻案、tnt mb=(dn,DDD)V 断代、gm.d private
 * 已固化为表值/provenance，旧锚件存 git 史；capabilities 29 OK/7 unconfirmed ⇔
 * 槽 null 性由 nullSlots/consumed 覆盖——iframesF 档位一=本批 120→1202 唯一
 * 档位变化，单独 null 断言）。
 * 宽松递归 JSON 读复用 A2TableTest 解析器（同包，包级 static）。
 */
public class A2Table1202Test {
    static int checks = 0;

    static void ok(boolean c, String n) {
        checks++;
        if (!c) {
            System.out.println("FAIL: " + n);
            throw new RuntimeException("check failed: " + n);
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

    public static void main(String[] args) throws Exception {
        String path = args.length > 0 ? args[0]
                : "E:/4k/github-projects/MCWorldAgent/java/agent/registry/fingerprints/b1.2_02.json";
        byte[] buf = java.nio.file.Files.readAllBytes(new java.io.File(path).toPath());
        Map<String, Object> j = obj(A2TableTest.parseJson(new String(buf, "UTF-8")));

        ok("mca-runtime-v1".equals(str(j.get("schema"))), "runtime schema");
        ok("b1.2_02".equals(str(j.get("versionId"))), "versionId");
        ok("G3".equals(str(j.get("family"))), "family G3");
        ok("551be32655e81a410d81e76259502dde83ebe525".equals(str(j.get("jarSha1"))), "anchor sha");

        VersionTable t = VersionRegistry.byJarSha1(str(j.get("jarSha1")));
        ok(t != null, "byJarSha1 finds b1.2_02 table (JSON-loaded)");
        ok(t == VersionRegistry.byVersionId("b1.2_02"), "BY_ID/BY_SHA1 same-object");
        // 两态同名版别名面（详表 b1.2_02.md §0）：LW 重打包件 093f371e 与
        // 纯独立构建件同表（游戏类表同形，15/15 classlist+方法级对榫+el1202-* 实锤）
        VersionTable alias = VersionRegistry.byJarSha1("093f371e1a05d89664cfb8068d607953687d5d94");
        ok(alias == t, "BY_SHA1 alias 093f371e same table");
        ok("b1.2_02".equals(t.versionId), "table versionId");
        ok("G3".equals(t.family), "table family G3");
        ok(t.jarSha1.equals(str(j.get("jarSha1"))), "table jarSha1==anchor");
        ok(VersionRegistry.activate("b1.2_02"), "activate by id");
        ok(VersionRegistry.current() == t, "current==b1.2_02 table");

        Map<String, Object> ops = obj(j.get("ops"));
        // 消费槽 55 件（=49+HUD 链四槽 [sec.88]+[§89] hudPaintY0/hudXyzPaint 入谱；
        // 断代字母重点=旧锚三面终账值：
        // setBlockM e（d(IIII)Z=setBlockMetadata 同形陷阱严禁按签名猜名）、healthF S、
        // pos aF..aH、mot aI..aK、yaw/pitch aL/aM、inv f、invCur c、entityList l、
        // randSeed u、spawn m/n/o、getLight l、setMetaSilent c）
        String[][] consumed = {
                {"setBlockM", "e"}, {"getBlockM", "a"}, {"getMetaM", "e"},
                {"saveWorldM", "a"}, {"saveWorldDesc", "(Lru;)V"},
                {"worldTimeF", "e"}, {"randSeedF", "u"},
                {"spawnXF", "m"}, {"spawnYF", "n"}, {"spawnZF", "o"},
                {"teGetM", "b"},
                {"playerListF", "d"}, {"entityClassG", "nl"},
                {"setPosRotM", "b"}, {"setPosRotDesc", "(DDDFF)V"},
                {"posXF", "aF"}, {"posYF", "aG"}, {"posZF", "aH"},
                {"motXF", "aI"}, {"motYF", "aJ"}, {"motZF", "aK"},
                {"yawF", "aL"}, {"pitchF", "aM"},
                {"healthF", "S"},
                {"invF", "f"}, {"invMainF", "a"}, {"invArmorF", "b"}, {"invCurF", "c"},
                {"isCountF", "a"}, {"isIdF", "c"}, {"isDmgF", "d"},
                {"addStackM", "a"}, {"itemClassG", "eo"}, {"itemsF", "c"},
                {"itemEntityG", "fh"},
                {"explodeM", "a"}, {"spawnEntityM", "a"}, {"setEntityDeadM", "d"},
                {"entityListM", "l"}, {"entityListClassG", "gn"}, {"entityListLookupM", "b"},
                {"playSoundM", "a"}, {"difficultyF", "k"},
                {"setMetaSilentM", "c"}, {"getLightM", "l"}, {"blockClassG", "pj"},
                {"biomeWcmM", "a"}, {"biomeAtM", "a"}, {"biomeNameF", "m"},
                // [sec.88 HUD 链入谱] b1.2 代四槽实钉（HudNail: pe render isKeyDown(61)
                // 按住制；Minecraft bz=thePlayer nh=fontRenderer hq=GameSettings）
                {"hudPlayerF", "g"}, {"hudFontF", "o"},
                {"hudSettingsF", "y"}, {"hudDebugGateF", "F3"},
                // [§89 拆列表腿] beta 带钉位 92+豁免键入谱（beta 十件原先无此键）
                {"hudPaintY0", "92"}, {"hudXyzPaint", "false"},
        };
        ok(consumed.length == 55, "55 consumed slots");
        for (String[] c : consumed) {
            Object jv = ops.get(c[0]);
            ok(c[1].equals(jv instanceof Number ? String.valueOf(((Number) jv).intValue())
                    : (jv instanceof Boolean ? jv.toString() : str(jv))), c[0] + " json");
            Object tv = slot(t, c[0]);
            ok(c[1].equals(tv instanceof Number ? String.valueOf(((Number) tv).intValue())
                    : (tv instanceof Boolean ? tv.toString() : str(tv))), c[0] + " table");
        }
        // 档位一 null 槽 14 件（=120 的 13 件 + iframesF：nl.aW=isDead 撞车、
        // heartsLife 未钉→invulnerable UNSUPPORTED；playerF 档位三
        // playerListF=d+entityClassG=nl 回退已入 consumed）
        String[] nullSlots = {"light6M", "observersF", "scatterClassG", "entityTypeM",
                "invSizeM", "invGetM", "invSetM", "teBurnF", "teCookF",
                "idCrops", "idSapling", "cropsRipeMeta", "playerF", "iframesF"};
        for (String s : nullSlots) {
            ok(slot(t, s) == null, s + " null");
            ok(!ops.containsKey(s), s + " absent in ops");
        }
        ok(ops.size() == consumed.length, "ops size == consumed (" + ops.size() + ")");

        // spawn 白名单 9 件（gn 注册表+javap 构造器 (dn)V 逐个实锤；tnt=mb
        // (dn,DDD)V 历代 FFF 断代=本批唯一构造器断代（WorldOps fallback）；
        // giant=jv 注册 53 存活；mob=fz=EntityCreature；cow=bb/chicken=qs/
        // squid=rm 旧锚留档不入白名单——a1.2.0 三动物 id=91 怪癖修复批）
        Map<String, Object> mobs = obj(j.get("mobs"));
        String[][] mobSpecs = {
                {"pig", "qk"}, {"sheep", "ch"}, {"creeper", "eh"}, {"skeleton", "dy"},
                {"zombie", "pn"}, {"spider", "bn"}, {"tnt", "mb"}, {"giant", "jv"},
                {"mob", "fz"},
        };
        ok(mobs.size() == 9, "json mobs 9, got " + mobs.size());
        ok(t.mobClasses.size() == 9, "table mobClasses 9, got " + t.mobClasses.size());
        for (String[] m : mobSpecs) {
            ok(m[1].equals(str(mobs.get(m[0]))), "json mob " + m[0]);
            ok(m[1].equals(t.mobClasses.get(m[0])), "table mob " + m[0]);
        }
        ok(!t.mobClasses.containsKey("cow"), "mobCow 留档不入白名单");
        ok(!t.mobClasses.containsKey("chicken"), "mobChicken 同上");
        ok(!t.mobClasses.containsKey("squid"), "mobSquid 同上");

        // 钩六元组（旧 TARGETS_1202 同形制，五钩全 public 0x0001：SAVE_WORLD=
        // dn.a(Lru;)V 包装 ENTRY（IProgress ph→ru 断代；a(Z)Z=TickUpdates 禁钩）；
        // LOAD_WORLD=Minecraft.a(dn,String,eu) EXIT 三参实体（判决 B）；
        // RUN_TICK=i()V ✓同 120 字母同形；HUD_RENDER=pe.a(FZII)V EXIT
        // （钩形与 mz 全同构，onHud 未钉→HUD_HOOK_DISABLED 优雅降级））
        Map<String, Object> hooks = obj(j.get("hooks"));
        ok(hooks.size() == 5, "hooks size 5");
        String[][] hookSpecs = {
                {"SAVE_WORLD", "dn|a|(Lru;)V|1|1|ENTRY"},
                {"WORLD_CTOR", "dn|<init>|(Ljava/io/File;Ljava/lang/String;)V|1|1|ENTRY"},
                {"LOAD_WORLD", "net/minecraft/client/Minecraft|a|(Ldn;Ljava/lang/String;Leu;)V|1|1|EXIT"},
                {"RUN_TICK", "net/minecraft/client/Minecraft|i|()V|1|1|ENTRY"},
                {"HUD_RENDER", "pe|a|(FZII)V|1|1|EXIT"},
        };
        for (String[] h : hookSpecs) {
            ok(h[1].equals(str(hooks.get(h[0]))), "json hook " + h[0]);
            ok(h[1].equals(t.hookSpecs.get(h[0])), "table hookSpecs " + h[0]);
        }
        ok(t.hookSpecs.size() == 5, "table hookSpecs size 5");

        // JSON 路消费腿：GROUPS 已删 1202 组，groupFor 必走 fromTable（八字段对榫，
        // label 不比；NEW_CTOR 无=superOwner 全 null）
        HookTargets.Target[] g = HookTargets.groupFor("b1.2_02");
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

        System.out.println("A2Table1202Test PASS (" + checks + " checks)");
    }
}
