// [B5-ARCHIVE 2026-11-22] headless test archived from %TEMP%\mcaut (source batch: B b1.7.3); run via java/agent/tests/run.ps1
// [L-65 六刀 2026-12-05] build173/TARGETS_173 硬编码退役（账本 §72）——本测改轨运行时 JSON 对榫。
package com.mcworldagent.agent;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Map;

/**
 * b1.7.3 接入批验收 1（L-65 六刀改轨，账本 §72）：b1.7.3 运行时 JSON
 * （mca-runtime-v1）逐字段对榫——文件 ops/mobs/hooks vs 期望值 literal vs 登记表
 * （BY_ID/BY_SHA1 三路合榫）+ HookTargets.groupFor JSON 路消费腿。
 * 期望值=旧 mca-anchor 锚件 targets/confidence/capabilities 三面终账
 * （capabilities 33 OK/3 UNSUPPORTED ⇔ 槽 null 性由 nullSlots/consumed 覆盖，
 * h8 TE 五槽转正+h10 活体判决在案；el173-1 getMeta 翻案、iframesF=by 复活、
 * 字母断代群 runTick k/spawnEntity b/setEntityDead e/entityList o/setBlock f/
 * setMetaSilent d/getLight n/biomeName n 已固化为表值/provenance，旧锚件存 git 史）。
 * 本批三大结构断代重点复核保留（WorldInfo=ei 五槽、saveWorldDesc (Lyb;)V、
 * 假件实形访问位=未混淆真字节 root173 合成件反射）。
 */
public class A2Table173Test {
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

    @SuppressWarnings("unchecked")
    public static void main(String[] args) throws Exception {
        String path = args.length > 0 ? args[0]
                : "E:/4k/github-projects/MCWorldAgent/java/agent/registry/fingerprints/b1.7.3.json";
        byte[] buf = java.nio.file.Files.readAllBytes(new java.io.File(path).toPath());
        Map<String, Object> j = obj(A2TableTest.parseJson(new String(buf, "UTF-8")));
        ok("mca-runtime-v1".equals(str(j.get("schema"))), "runtime schema");
        ok("b1.7.3".equals(str(j.get("versionId"))), "versionId");
        ok("G3".equals(str(j.get("family"))), "family G3");
        // 纯独立件（内嵌 stamp 自证，详表 §0）：单 sha 单表
        ok("43db9b498cb67058d2e12d394e6507722e71bb45".equals(str(j.get("jarSha1"))), "anchor sha");
        VersionTable t = VersionRegistry.byJarSha1(str(j.get("jarSha1")));
        ok(t != null && "b1.7.3".equals(t.versionId), "byJarSha1 finds b1.7.3 table (JSON-loaded)");
        ok(t == VersionRegistry.byVersionId("b1.7.3"), "BY_ID/BY_SHA1 same-object");
        ok(VersionRegistry.activate("b1.7.3"), "activate");
        ok(VersionRegistry.current() == t, "current==b1.7.3 table");
        ok(t.jarSha1.equals(str(j.get("jarSha1"))), "table jarSha1==anchor");
        ok("G3".equals(t.family), "table family G3");

        // ops 全表逐槽对榫（消费槽 71 件=旧锚 targets 终账值+[§89] hudPaintY0=100，
        // 文件==期望==表三路合榫）
        Map<String, Object> ops = obj(j.get("ops"));
        String[][] consumed = {
                {"setBlockM", "f"}, {"getBlockM", "a"}, {"getMetaM", "e"},
                {"setMetaSilentM", "d"}, {"getLightM", "n"},
                {"saveWorldM", "a"}, {"saveWorldDesc", "(Lyb;)V"}, {"teGetM", "b"},
                {"getWorldInfoM", "x"}, {"worldTimeF", "e"}, {"randSeedF", "a"},
                {"spawnXF", "b"}, {"spawnYF", "c"}, {"spawnZF", "d"},
                {"playerListF", "d"}, {"entityClassG", "sn"},
                {"setPosRotM", "b"}, {"setPosRotDesc", "(DDDFF)V"},
                {"posXF", "aM"}, {"posYF", "aN"}, {"posZF", "aO"},
                {"motXF", "aP"}, {"motYF", "aQ"}, {"motZF", "aR"},
                {"yawF", "aS"}, {"pitchF", "aT"},
                {"healthF", "Y"}, {"iframesF", "by"},
                {"hudPlayerF", "h"}, {"hudFontF", "q"}, {"hudSettingsF", "z"},
                {"hudDebugGateF", "B"},
                {"invF", "c"}, {"invMainF", "a"}, {"invArmorF", "b"}, {"invCurF", "c"},
                {"isCountF", "a"}, {"isIdF", "c"}, {"isDmgF", "d"},
                {"addStackM", "a"}, {"itemClassG", "gm"}, {"itemsF", "c"},
                {"itemEntityG", "hl"},
                {"explodeM", "a"}, {"spawnEntityM", "b"}, {"setEntityDeadM", "e"},
                {"entityListM", "o"}, {"entityListClassG", "jc"}, {"entityListLookupM", "b"},
                {"playSoundM", "a"}, {"difficultyF", "q"}, {"blockClassG", "uu"},
                {"capWeather", "true"}, {"rainStrF", "j"}, {"thunderStrF", "l"},
                {"wiSetRainM", "b"}, {"wiSetThunderM", "a"},
                {"capSleep", "true"}, {"sleepInBedM", "b"}, {"wakeUpM", "a"}, {"sleepOkF", "a"},
                {"invSizeM", "a"}, {"invGetM", "f_"}, {"invSetM", "a"},
                {"teBurnF", "a"}, {"teCookF", "c"},
                {"biomeWcmM", "a"}, {"biomeAtM", "a"}, {"biomeNameF", "n"},
                {"hudXyzPaint", "false"}, {"hudPaintY0", "100"},
        };
        ok(consumed.length == 71, "71 consumed slots");
        for (int i = 0; i < consumed.length; i++) {
            Object jv = ops.get(consumed[i][0]);
            ok(consumed[i][1].equals(jv instanceof Number
                    ? String.valueOf(((Number) jv).intValue())
                    : (jv instanceof Boolean ? jv.toString() : str(jv))),
                    consumed[i][0] + " json");
            Object tv = slot(t, consumed[i][0]);
            ok(consumed[i][1].equals(tv == null ? null : tv.toString()), consumed[i][0] + " table");
        }
        // 档位 null 槽 8 件（h8 TE 五槽转正后余欠账面；playerF=档位三回退
        // playerListF=d+entityClassG=sn 已入 consumed 对榫面）
        String[] nullSlots = {
            "light6M", "observersF", "scatterClassG", "entityTypeM", "idCrops",
            "idSapling", "cropsRipeMeta", "playerF",
        };
        for (int i = 0; i < nullSlots.length; i++) {
            ok(slot(t, nullSlots[i]) == null, nullSlots[i] + " null");
            ok(!ops.containsKey(nullSlots[i]), nullSlots[i] + " absent in ops");
        }
        ok(ops.size() == consumed.length, "ops size == consumed (" + ops.size() + ")");

        // 三大结构断代重点复核（详表 §2/§9——WorldInfo 分支仅本版+181 系激活）
        ok("x".equals(t.getWorldInfoM), "getWorldInfoM x（WorldInfo 断代分支开关）");
        ok(Boolean.FALSE.equals(t.hudXyzPaint), "hudXyzPaint=false：a1.2.3 边界线 XYZ 注入免做（§5.1）");

        // 跨版本 getWorldInfoM=null 面（其余版本零行为变化）
        VersionTable t1202 = VersionRegistry.byJarSha1("551be32655e81a410d81e76259502dde83ebe525");
        ok(t1202 != null && "b1.2_02".equals(t1202.versionId), "1202 by sha");
        ok(t1202.getWorldInfoM == null, "1202 getWorldInfoM null");
        VersionTable t0327 = VersionRegistry.byJarSha1("47b1b32430a211520993552ba0a5e00c1af44724");
        ok(t0327.getWorldInfoM == null, "0327 getWorldInfoM null");

        // mob 白名单 9 项对榫（jc 注册表+javap 构造器 (fd)V 逐个实锤；
        // giant=nt 存活注册 53；mob=ii=EntityCreature ⚠️b1.2_02=fz）
        Map<String, Object> mobs = obj(j.get("mobs"));
        ok(t.mobClasses.size() == 9 && mobs.size() == 9, "mobClasses 9");
        String[][] mobSpecs = {
            {"pig", "wh"}, {"sheep", "dl"}, {"creeper", "gb"}, {"skeleton", "fr"},
            {"zombie", "uz"}, {"spider", "cn"}, {"tnt", "qw"}, {"giant", "nt"}, {"mob", "ii"},
        };
        for (int i = 0; i < mobSpecs.length; i++) {
            ok(mobSpecs[i][1].equals(t.mobClasses.get(mobSpecs[i][0])), "mob " + mobSpecs[i][0]);
            ok(mobSpecs[i][1].equals(str(mobs.get(mobSpecs[i][0]))), "json mob " + mobSpecs[i][0]);
        }

        // 钩六元组（旧 TARGETS_173 同形制，四钩全 public 0x0001；WORLD_CTOR 省略
        // =fd(File,String) 构造断代，0618/0629 先例）
        Map<String, Object> hooks = obj(j.get("hooks"));
        ok(hooks.size() == 4, "hooks 4 got " + hooks.size());
        ok(hooks.get("WORLD_CTOR") == null, "no WORLD_CTOR hook");
        String[][] hookSpecs = {
            {"SAVE_WORLD", "fd|a|(Lyb;)V|1|1|ENTRY"},
            {"LOAD_WORLD", "net/minecraft/client/Minecraft|a|(Lfd;Ljava/lang/String;Lgs;)V|1|1|EXIT"},
            {"RUN_TICK", "net/minecraft/client/Minecraft|k|()V|1|1|ENTRY"},
            {"HUD_RENDER", "uq|a|(FZII)V|1|1|EXIT"},
        };
        for (int i = 0; i < hookSpecs.length; i++) {
            ok(hookSpecs[i][1].equals(str(hooks.get(hookSpecs[i][0]))), "json hook " + hookSpecs[i][0]);
            ok(hookSpecs[i][1].equals(t.hookSpecs.get(hookSpecs[i][0])),
                    "table hookSpecs " + hookSpecs[i][0]);
        }
        ok(t.hookSpecs.size() == 4, "table hookSpecs size 4");

        // JSON 路消费腿：GROUPS 已删 173 组，groupFor 必走 fromTable（八字段对榫，
        // label 不比；NEW_CTOR 无=superOwner 全 null）
        HookTargets.Target[] g = HookTargets.groupFor("b1.7.3");
        ok(g != null && g.length == 4, "groupFor JSON path 4 targets");
        for (int i = 0; i < hookSpecs.length; i++) {
            HookTargets.Target found = null;
            for (int k = 0; k < g.length; k++) {
                if (HookTargets.hookIdOf(hookSpecs[i][0]).equals(g[k].hookId)) {
                    found = g[k];
                }
            }
            ok(found != null, "groupFor has " + hookSpecs[i][0]);
            if (found == null) {
                continue;
            }
            String[] p = hookSpecs[i][1].split("\\|", -1);
            ok(p[0].equals(found.className), hookSpecs[i][0] + " class");
            ok(p[1].equals(found.methodName), hookSpecs[i][0] + " method");
            ok(p[2].equals(found.desc), hookSpecs[i][0] + " desc");
            ok(Integer.parseInt(p[3]) == found.access, hookSpecs[i][0] + " access");
            ok(Integer.parseInt(p[4]) == found.expectedHits, hookSpecs[i][0] + " hits");
            ok(HookTargets.modeOf(p[5]) == found.injectMode, hookSpecs[i][0] + " mode");
            ok(found.superOwner == null, hookSpecs[i][0] + " superOwner null");
        }
        HookTargets.activate("b1.7.3");
        ok(HookTargets.forClass("fd").length == 1, "fd 单钩（仅 SAVE_WORLD）");
        ok(HookTargets.forClass("net/minecraft/client/Minecraft").length == 2, "Minecraft 双钩");
        ok(HookTargets.forClass("uq").length == 1, "uq 单钩（HUD）");

        // 假件实形访问位复核（钉表纪律：private 就 private，防假绿）
        // 1) ei 五槽全 private（WorldOps WorldInfo 分支 getDeclaredField+setAccessible 前提）
        String[] eiPrivs = {"a", "e", "b", "c", "d"};
        for (int i = 0; i < eiPrivs.length; i++) {
            Field f = Class.forName("ei").getDeclaredField(eiPrivs[i]);
            ok(Modifier.isPrivate(f.getModifiers()), "ei." + eiPrivs[i] + " private");
        }
        ok(!Modifier.isPublic(Class.forName("ei").getDeclaredField("e").getModifiers()),
                "ei.e not public（假绿守卫）");
        // 2) fd 无 time/spawn 承载面：fd.e=List 非 long（五槽不在 World 本体实锤）
        ok(java.util.List.class == Class.forName("fd").getField("e").getType(), "fd.e is List not worldTime");
        // 3) h10 批翻案：iz.d=itemDamage **private**（真 jar javap 实锤——活体
        //    setchest NoSuchFieldException: d 根因；旧述"无 private 断代"系误记，
        //    WorldOps resolveTe 已改 getDeclaredField+setAccessible）
        ok(Modifier.isPrivate(Class.forName("iz").getDeclaredField("d").getModifiers()),
                "iz.d private（h10 真形）");
        // 4) sn.by public int（iframes 复活实形）+ be=isDead 撞车位区分
        Field by = Class.forName("sn").getField("by");
        ok(Modifier.isPublic(by.getModifiers()) && by.getType() == int.class, "sn.by public int");
        ok(Class.forName("sn").getField("be").getType() == boolean.class, "sn.be boolean isDead");
        // 5) 钩面访问位：fd.a(Lyb;)V public、fd.x()Lei public
        ok(Modifier.isPublic(Class.forName("fd").getMethod("a", Class.forName("yb")).getModifiers()),
                "fd.a(Lyb;)V public 0x0001");
        ok(Class.forName("fd").getMethod("x").getReturnType() == Class.forName("ei"), "fd.x()Lei");
        // 6) biome 链可解析：fd.a()Lxv / xv.a(II)Lkd / kd.n String
        ok(Class.forName("fd").getMethod("a").getReturnType() == Class.forName("xv"), "fake fd.a()Lxv;");
        ok(Class.forName("xv").getMethod("a", int.class, int.class).getReturnType()
                == Class.forName("kd"), "fake xv.a(II)Lkd;");
        ok(Class.forName("kd").getField("n").getType() == String.class, "fake kd.n String");
        // 7) explode 返回值断代留档：a(Lsn;DDDF)Lqx（getMethod 返回值无关，invoke 面不消费）
        ok(Class.forName("fd").getMethod("a", Class.forName("sn"), double.class, double.class,
                double.class, float.class).getReturnType() == Class.forName("qx"), "fd.a(Lsn;DDDF)Lqx;");
        // 8) tnt 断代延续：qw 仅 (fd,DDD)V 无 FFF（WorldOps spawn fallback 消费）
        Class qwC = Class.forName("qw");
        qwC.getConstructor(Class.forName("fd"), double.class, double.class, double.class);
        checks++;
        boolean noFFF = false;
        try { qwC.getConstructor(Class.forName("fd"), float.class, float.class, float.class); }
        catch (NoSuchMethodException e) { noFFF = true; }
        ok(noFFF, "qw no (fd,FFF)V");
        // 9) iz 仅 (III)V 无 (II)V（newStack dmg=0 等价配方前提）
        boolean noCtor2 = false;
        try { Class.forName("iz").getConstructor(int.class, int.class); }
        catch (NoSuchMethodException e) { noCtor2 = true; }
        ok(noCtor2, "iz no (II)V");
        Class.forName("iz").getConstructor(int.class, int.class, int.class);
        checks++;

        System.out.println("A2Table173Test PASS (" + checks + " checks)");
    }
}
