// [B5-ARCHIVE 2026-11-22] headless test archived from %TEMP%\mcaut (source batch: A2 a1.2.0); run via java/agent/tests/run.ps1
// [L-65 五刀 2026-12-05] build120/TARGETS_120 硬编码退役（账本 §71）——本测改轨运行时 JSON 对榫。
package com.mcworldagent.agent;

import java.util.Map;

/**
 * a1.2.0 接入批验收 1（L-65 五刀改轨，账本 §71）：a1.2.0 运行时 JSON
 * （mca-runtime-v1）逐字段对榫——文件 ops/mobs/hooks vs 期望值 literal vs 登记表
 * （BY_ID/BY_SHA1+duplicate 陷阱别名件 43ffc4de 三路合榫）+ HookTargets.groupFor
 * JSON 路消费腿。期望值=旧 mca-anchor 锚件 targets/confidence/capabilities 三面
 * 终账（el1257-* 活体旁证=双件映射无偏移、biome 三锚链、snowCovered 删除面已
 * 固化为表值/provenance，旧锚件存 git 史；capabilities 30 OK/6 unconfirmed ⇔
 * 槽 null 性由 nullSlots/consumed 覆盖）。
 * 本批特有面期望值对榫保留：字母漂移群 vs a1.1.2_01（cu/lk/gx→J/dv→e/ph/mz）、
 * 钩五件全 public 0x0001（SAVE_WORLD=cu.a(Lph;)V 包装 ENTRY、LOAD_WORLD=
 * Minecraft.a(cu,String,dv) EXIT 三参实体判决 B、HUD=mz.a(FZII)V EXIT 换形）。
 * 宽松递归 JSON 读复用 A2TableTest 解析器（同包，包级 static）。
 */
public class A2Table120Test {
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
                : "E:/4k/github-projects/MCWorldAgent/java/agent/registry/fingerprints/a1.2.0.json";
        byte[] buf = java.nio.file.Files.readAllBytes(new java.io.File(path).toPath());
        Map<String, Object> j = obj(A2TableTest.parseJson(new String(buf, "UTF-8")));

        ok("mca-runtime-v1".equals(str(j.get("schema"))), "runtime schema");
        ok("a1.2.0".equals(str(j.get("versionId"))), "versionId");
        ok("G3".equals(str(j.get("family"))), "family G3");
        ok("8632ea716fd083c2975f16d612306fd80bee46db".equals(str(j.get("jarSha1"))), "anchor sha");

        VersionTable t = VersionRegistry.byJarSha1(str(j.get("jarSha1")));
        ok(t != null, "byJarSha1 finds a1.2.0 table (JSON-loaded)");
        ok(t == VersionRegistry.byVersionId("a1.2.0"), "BY_ID/BY_SHA1 same-object");
        // duplicate 陷阱别名面（详表 a1.2.0_02.md §0）：原始 2057 候选件 43ffc4de
        // 与 manifest 件同表（签名级零 diff，el1257-* 活体旁证无偏移）
        VersionTable alias = VersionRegistry.byJarSha1("43ffc4de410512c3ca10dd5cd9812ea5df5dc0ed");
        ok(alias == t, "BY_SHA1 alias 43ffc4de same table");
        ok("a1.2.0".equals(t.versionId), "table versionId");
        ok("G3".equals(t.family), "table family G3");
        ok(t.jarSha1.equals(str(j.get("jarSha1"))), "table jarSha1==anchor");
        ok(VersionRegistry.activate("a1.2.0"), "activate by id");
        ok(VersionRegistry.current() == t, "current==a1.2.0 table");

        Map<String, Object> ops = obj(j.get("ops"));
        // 消费槽 50 件（旧锚 targets 三面终账值；文件 ops==期望==表槽 三路合榫。
        // healthF=J=el 链 NBT Health 写读配对 E 猜测翻案、invF=e 字母漂移、
        // biome 三槽=本批核心增量 a/a/m）
        String[][] consumed = {
                {"setBlockM", "d"}, {"getBlockM", "a"}, {"getMetaM", "e"},
                {"saveWorldM", "a"}, {"saveWorldDesc", "(Lph;)V"},
                {"worldTimeF", "e"}, {"randSeedF", "v"},
                {"spawnXF", "n"}, {"spawnYF", "o"}, {"spawnZF", "p"},
                {"teGetM", "b"},
                {"playerListF", "d"}, {"entityClassG", "lk"},
                {"setPosRotM", "b"}, {"setPosRotDesc", "(DDDFF)V"},
                {"posXF", "ap"}, {"posYF", "aq"}, {"posZF", "ar"},
                {"motXF", "as"}, {"motYF", "at"}, {"motZF", "au"},
                {"yawF", "av"}, {"pitchF", "aw"},
                {"healthF", "J"}, {"iframesF", "aW"},
                // [§85 HUD 缺口批] 链四槽入谱（javap 钉 g=bo/o=lg/y=gi；门=按住 F3 哨兵）
                {"hudPlayerF", "g"}, {"hudFontF", "o"},
                {"hudSettingsF", "y"}, {"hudDebugGateF", "F3"},
                {"invF", "e"}, {"invMainF", "a"}, {"invArmorF", "b"}, {"invCurF", "d"},
                {"isCountF", "a"}, {"isIdF", "c"}, {"isDmgF", "d"},
                {"addStackM", "a"}, {"itemClassG", "dr"}, {"itemsF", "c"},
                {"itemEntityG", "ei"},
                {"explodeM", "a"}, {"spawnEntityM", "a"}, {"setEntityDeadM", "d"},
                {"entityListM", "k"}, {"entityListClassG", "fj"}, {"entityListLookupM", "b"},
                {"playSoundM", "a"}, {"difficultyF", "k"},
                {"setMetaSilentM", "b"}, {"getLightM", "j"}, {"blockClassG", "ne"},
                {"biomeWcmM", "a"}, {"biomeAtM", "a"}, {"biomeNameF", "m"},
        };
        ok(consumed.length == 54, "54 consumed slots");
        for (String[] c : consumed) {
            ok(c[1].equals(str(ops.get(c[0]))), c[0] + " json");
            ok(c[1].equals(slot(t, c[0])), c[0] + " table");
        }
        // 档位一 null 槽 13 件（playerF 单列=档位三：World 无玩家直字段，
        // playerListF=d+entityClassG=lk 回退已入 consumed 对榫面；
        // snowCovered 删除面=VersionTable 无此字段，旧锚 null 断言固化 provenance）
        String[] nullSlots = {"light6M", "observersF", "scatterClassG", "entityTypeM",
                "invSizeM", "invGetM", "invSetM", "teBurnF", "teCookF",
                "idCrops", "idSapling", "cropsRipeMeta", "playerF"};
        for (String s : nullSlots) {
            ok(slot(t, s) == null, s + " null");
            ok(!ops.containsKey(s), s + " absent in ops");
        }
        ok(ops.size() == consumed.length, "ops size == consumed (" + ops.size() + ")");

        // spawn 白名单 9 件（fj 注册表+javap 构造器 (cu)V 逐个实锤；tnt=kg
        // (cu,FFF)V fuse 内置历代配方；giant=ig=EntityZombieSimple 存活注册 53；
        // mob=ex=EntityCreature；cow=aq/chicken=oh 旧锚留档不入白名单）
        Map<String, Object> mobs = obj(j.get("mobs"));
        String[][] mobSpecs = {
                {"pig", "oc"}, {"sheep", "bu"}, {"creeper", "dl"}, {"skeleton", "dd"},
                {"zombie", "nh"}, {"spider", "bc"}, {"tnt", "kg"}, {"giant", "ig"},
                {"mob", "ex"},
        };
        ok(mobs.size() == 9, "json mobs 9, got " + mobs.size());
        ok(t.mobClasses.size() == 9, "table mobClasses 9, got " + t.mobClasses.size());
        for (String[] m : mobSpecs) {
            ok(m[1].equals(str(mobs.get(m[0]))), "json mob " + m[0]);
            ok(m[1].equals(t.mobClasses.get(m[0])), "table mob " + m[0]);
        }
        ok(!t.mobClasses.containsKey("cow"), "mobCow 留档不入白名单");
        ok(!t.mobClasses.containsKey("chicken"), "mobChicken 同上");

        // 钩六元组（旧 TARGETS_120 同形制，五钩全 public 0x0001 档位二：
        // SAVE_WORLD=cu.a(Lph;)V 包装 ENTRY（a(Z)Z=TickUpdates 禁钩同字母预避）；
        // LOAD_WORLD=Minecraft.a(cu,String,dv) EXIT 三参实体（判决 B 移植批）；
        // HUD_RENDER=mz.a(FZII)V EXIT（[§85] onHud 链已钉 g/o/y+F3 哨兵=链完整，
        // 无头无 LWJGL=门恒闭静默；活体按住 F3 出 XYZ/seed/javaagents 行））
        Map<String, Object> hooks = obj(j.get("hooks"));
        ok(hooks.size() == 5, "hooks size 5");
        String[][] hookSpecs = {
                {"SAVE_WORLD", "cu|a|(Lph;)V|1|1|ENTRY"},
                {"WORLD_CTOR", "cu|<init>|(Ljava/io/File;Ljava/lang/String;)V|1|1|ENTRY"},
                {"LOAD_WORLD", "net/minecraft/client/Minecraft|a|(Lcu;Ljava/lang/String;Ldv;)V|1|1|EXIT"},
                {"RUN_TICK", "net/minecraft/client/Minecraft|i|()V|1|1|ENTRY"},
                {"HUD_RENDER", "mz|a|(FZII)V|1|1|EXIT"},
        };
        for (String[] h : hookSpecs) {
            ok(h[1].equals(str(hooks.get(h[0]))), "json hook " + h[0]);
            ok(h[1].equals(t.hookSpecs.get(h[0])), "table hookSpecs " + h[0]);
        }
        ok(t.hookSpecs.size() == 5, "table hookSpecs size 5");

        // JSON 路消费腿：GROUPS 已删 120 组，groupFor 必走 fromTable（八字段对榫，
        // label 不比；NEW_CTOR 无=superOwner 全 null）
        HookTargets.Target[] g = HookTargets.groupFor("a1.2.0");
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

        System.out.println("A2Table120Test PASS (" + checks + " checks)");
    }
}
