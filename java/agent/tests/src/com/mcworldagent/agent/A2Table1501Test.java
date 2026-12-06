// b1.5_01 A2 表对榫（无头窗批 2026-11-27 建；2026-11-28 活体批转正；
// [L-65 九刀 2026-12-06] build1501/TARGETS_1501 硬编码退役（账本 §75）——
// 本测改轨运行时 JSON（mca-runtime-v1）对榫，仿 A2Table181Test 七刀体例）。
package com.mcworldagent.agent;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Map;

/**
 * b1.5_01 接入批验收 1（L-65 九刀改轨，账本 §75）：b1.5_01 运行时 JSON
 * （mca-runtime-v1）逐字段对榫——文件 ops/mobs/hooks vs 期望值 literal vs 登记表
 * （BY_ID/BY_SHA1 三路合榫）+ HookTargets.groupFor JSON 路消费腿。
 * 期望值=旧 mca-fingerprint-v1 档案三面终账（capabilities 39 OK/3 UNSUPPORTED
 * ⇔ 槽 null 性由 nullSlots/键缺席覆盖；WorldInfo 架构确立/天气首例/saveWorld
 * 双参实体三大边界判决已固化为表值/provenance，旧档案件存 git 史）。
 * injectTable()=FingerprintLoader.buildOrThrow 同配方+反射注入（FakeOps1501Test
 * 表源腿，签名不变）；假件实形访问位复核段=root1501 合成件反射，零改动保留。
 */
public class A2Table1501Test {
    static int checks = 0;
    static void ok(boolean c, String n) {
        checks++;
        if (!c) { System.out.println("FAIL: " + n); throw new RuntimeException("check failed: " + n); }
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

    /** JSON 值（String/Boolean/Number，测试侧解析器数字=Double）与表槽值等值归一比较。 */
    static boolean same(Object jv, Object lv) {
        if (lv instanceof Integer && jv instanceof Number) {
            return ((Number) jv).intValue() == ((Integer) lv).intValue();
        }
        return jv != null && jv.equals(lv);
    }

    /**
     * 运行时 JSON 件→表（FingerprintLoader.buildOrThrow 同配方，九刀起替代
     * 旧测试侧手转写）+BY_ID/BY_SHA1/active 反射注入。FakeOps1501Test 表源腿。
     */
    @SuppressWarnings("unchecked")
    static VersionTable injectTable() throws Exception {
        byte[] buf = java.nio.file.Files.readAllBytes(new java.io.File(
                "E:/4k/github-projects/MCWorldAgent/java/agent/registry/fingerprints/b1.5_01.json").toPath());
        VersionTable t = FingerprintLoader.buildOrThrow("fingerprints/b1.5_01.json",
                new String(buf, "UTF-8"));
        Field bid = VersionRegistry.class.getDeclaredField("BY_ID");
        bid.setAccessible(true);
        ((Map<String, VersionTable>) bid.get(null)).put(t.versionId, t);
        Field bsha = VersionRegistry.class.getDeclaredField("BY_SHA1");
        bsha.setAccessible(true);
        ((Map<String, VersionTable>) bsha.get(null)).put(t.jarSha1, t);
        Field act = VersionRegistry.class.getDeclaredField("active");
        act.setAccessible(true);
        act.set(null, t);
        return t;
    }

    @SuppressWarnings("unchecked")
    public static void main(String[] args) throws Exception {
        String path = args.length > 0 ? args[0]
                : "E:/4k/github-projects/MCWorldAgent/java/agent/registry/fingerprints/b1.5_01.json";
        byte[] buf = java.nio.file.Files.readAllBytes(new java.io.File(path).toPath());
        Map<String, Object> j = obj(A2TableTest.parseJson(new String(buf, "UTF-8")));
        ok("mca-runtime-v1".equals(str(j.get("schema"))), "runtime schema");
        ok("b1.5_01".equals(str(j.get("versionId"))), "versionId");
        ok("G3".equals(str(j.get("family"))), "family G3");
        ok("live".equals(str(j.get("status"))), "status live");
        ok("e2a692e5e8160c84b29c834ecbf398618db9749c".equals(str(j.get("jarSha1"))), "anchor sha");
        VersionTable t = VersionRegistry.byJarSha1(str(j.get("jarSha1")));
        ok(t != null && "b1.5_01".equals(t.versionId), "byJarSha1 finds b1.5_01 table (JSON-loaded)");
        ok(t == VersionRegistry.byVersionId("b1.5_01"), "BY_ID/BY_SHA1 same-object");
        ok(VersionRegistry.activate("b1.5_01"), "activate");
        ok(VersionRegistry.current() == t, "current==b1.5_01 table");
        ok(t.jarSha1.equals(str(j.get("jarSha1"))), "table jarSha1==anchor");
        ok("G3".equals(t.family), "table family G3");

        // ops 全表逐槽对榫（70 键=表非 null 槽全谱，[§89] hudPaintY0=92 入谱，
        // 缺槽=键缺席=表值 null 协议形态）
        Map<String, Object> ops = obj(j.get("ops"));
        ok(ops.size() == 70, "ops 70 keys got " + ops.size());
        int compared = 0;
        for (Object ko : ops.keySet()) {
            String key = (String) ko;
            ok(same(ops.get(key), slot(t, key)), "ops " + key);
            compared++;
        }
        ok(compared == 70, "70 slots compared got " + compared);

        // b1.5_01 断代面重点复核（vs 173/181 漂移项，JSON note 钉值）
        ok("x".equals(t.getWorldInfoM), "getWorldInfoM x（dy=WorldInfo 首例架构确立版）");
        ok("e".equals(t.worldTimeF) && "a".equals(t.randSeedF), "worldTimeF e/randSeedF a（dy 字母同 173 ei）");
        ok("b".equals(t.spawnXF) && "c".equals(t.spawnYF) && "d".equals(t.spawnZF), "spawnXYZ b/c/d");
        ok("C".equals(t.rainStrF) && "E".equals(t.thunderStrF), "rainStrF C/thunderStrF E（note⑰ 判决）");
        ok("b".equals(t.wiSetRainM) && "a".equals(t.wiSetThunderM), "wiSet b/a（dy public setter）");
        ok("b".equals(t.sleepInBedM) && "a".equals(t.wakeUpM) && "a".equals(t.sleepOkF),
                "sleep 三槽 b/a/a（gh.b(III)Lco;/gh.a(ZZZ)V/co.a）");
        ok(Boolean.TRUE.equals(t.capSleep) && Boolean.TRUE.equals(t.capWeather), "capSleep/capWeather true");
        ok(Boolean.FALSE.equals(t.hudXyzPaint), "hudXyzPaint=false（≥a1.2.3 边界线免做）");
        ok("d".equals(t.playerListF) && "rj".equals(t.entityClassG), "playerListF d/entityClassG rj");
        ok("aK".equals(t.posXF) && "aL".equals(t.posYF) && "aM".equals(t.posZF),
                "pos aK/aL/aM（⚠️1501 左移两位 vs 173 aM..aT，严禁借表）");
        ok("aN".equals(t.motXF) && "aO".equals(t.motYF) && "aP".equals(t.motZF), "mot aN/aO/aP");
        ok("aQ".equals(t.yawF) && "aR".equals(t.pitchF), "look aQ/aR");
        ok("W".equals(t.healthF), "healthF W（kw public int）");
        ok("f".equals(t.invF) && "a".equals(t.invMainF) && "b".equals(t.invArmorF) && "c".equals(t.invCurF),
                "inv 面 f/a/b/c（ih=InventoryPlayer）");
        ok("a".equals(t.isCountF) && "c".equals(t.isIdF) && "d".equals(t.isDmgF), "isCount a/isId c/isDmg d");
        ok("b".equals(t.teGetM), "teGetM b（TileEntity nx——iy/rg 基类）");
        ok("a".equals(t.invSizeM) && "d_".equals(t.invGetM) && "a".equals(t.invSetM),
                "la 三槽 a/d_/a（IInventory=la）");
        ok("a".equals(t.teBurnF) && "c".equals(t.teCookF), "teBurnF a/teCookF c（rg public int）");
        ok("gb".equals(t.itemClassG) && "c".equals(t.itemsF) && "gz".equals(t.itemEntityG),
                "gb.c 注册表/gz=EntityItem");
        ok("ik".equals(t.entityListClassG) && "b".equals(t.entityListLookupM), "ik.b（EntityList 断代 jc→ik）");
        ok("o".equals(t.entityListM) && "b".equals(t.spawnEntityM) && "e".equals(t.setEntityDeadM),
                "et o/b/e（entityList/spawn/setEntityDead）");
        ok("e".equals(t.setBlockM) && "a".equals(t.getBlockM) && "e".equals(t.getMetaM)
                        && "d".equals(t.setMetaSilentM) && "l".equals(t.getLightM) && "l".equals(t.difficultyF),
                "et 方块面 e/a/e/d/l/l（setMetaSilent=d 同 173 形）");
        ok("a".equals(t.explodeM) && "a".equals(t.playSoundM) && "a".equals(t.addStackM), "a 三撞名槽留档");
        ok("a".equals(t.saveWorldM) && "(ZLwr;)V".equals(t.saveWorldDesc),
                "saveWorld a(ZLwr;)V 双参实体（无 1 参包装=断代，WorldOps 零参分支命中 a()Lwl 同形）");
        ok("b".equals(t.setPosRotM) && "(DDDFF)V".equals(t.setPosRotDesc), "setPosRot b(DDDFF)V");
        ok("a".equals(t.biomeWcmM) && "a".equals(t.biomeAtM) && "m".equals(t.biomeNameF),
                "biome 三锚 a/a/m（wl.a(II)Ljj;/jj.m）");
        ok("h".equals(t.hudPlayerF) && "p".equals(t.hudFontF) && "y".equals(t.hudSettingsF)
                        && "B".equals(t.hudDebugGateF), "HUD 链 h/p/y/B（jz.B=showDebugInfo 非 173 showFPS）");

        // hooks 四节对榫=JSON 路（L-65 九刀：TARGETS_1501 退役，groupFor fromTable）
        Map<String, Object> hooks = obj(j.get("hooks"));
        ok(hooks.size() == 4, "hooks 4 got " + hooks.size());
        HookTargets.activate("b1.5_01");
        HookTargets.Target[] g = HookTargets.groupFor("b1.5_01");
        ok(g != null && g.length == 4, "groupFor JSON path 4 targets");
        String[][] hookTriples = {
            {"SAVE_WORLD", HookTargets.SAVE_WORLD, "et"},
            {"LOAD_WORLD", HookTargets.LOAD_WORLD, "net/minecraft/client/Minecraft"},
            {"RUN_TICK", HookTargets.RUN_TICK, "net/minecraft/client/Minecraft"},
            {"HUD_RENDER", HookTargets.HUD_RENDER, "tl"},
        };
        for (int i = 0; i < hookTriples.length; i++) {
            Object cell = hooks.get(hookTriples[i][0]);
            ok(cell instanceof String, "anchor hook flat string " + hookTriples[i][0]);
            if (!(cell instanceof String)) {
                continue;
            }
            HookTargets.Target tg = null;
            HookTargets.Target[] all = HookTargets.forClass(hookTriples[i][2]);
            for (int k = 0; k < all.length; k++) {
                if (hookTriples[i][1].equals(all[k].hookId)) { tg = all[k]; }
            }
            ok(tg != null, "JSON group has " + hookTriples[i][1]);
            if (tg == null) {
                continue;
            }
            String[] p = ((String) cell).split("\\|", -1);
            ok(p[0].equals(tg.className), tg.hookId + " class");
            ok(p[1].equals(tg.methodName), tg.hookId + " method");
            ok(p[2].equals(tg.desc), tg.hookId + " desc");
            ok(Integer.parseInt(p[3]) == tg.access, tg.hookId + " access 0x0001");
            ok(Integer.parseInt(p[4]) == tg.expectedHits, tg.hookId + " hits");
            ok(HookTargets.modeOf(p[5]) == tg.injectMode, tg.hookId + " mode " + p[5]);
            ok(tg.superOwner == null, tg.hookId + " superOwner null");
            ok(("json:b1.5_01:" + hookTriples[i][0]).equals(tg.label), tg.hookId + " json label");
        }
        // WORLD_CTOR 省略断言（et 构造族=WorldSettings 参系，家族判决省略）
        ok(hooks.get("WORLD_CTOR") == null, "no WORLD_CTOR hook");
        ok(HookTargets.forClass("et").length == 1, "et 单钩（仅 SAVE_WORLD）");

        // mob 白名单 9 项对榫（mobs 顶层段；giant=mx 在位、mob=ht concrete——
        // 181 abstract 断代尚未发生）
        Map<String, Object> mobJson = obj(j.get("mobs"));
        ok(t.mobClasses.size() == 9 && mobJson.size() == 9, "mobClasses 9");
        String[][] mobs = {
            {"pig", "va"}, {"sheep", "dd"}, {"creeper", "fq"}, {"skeleton", "fg"},
            {"zombie", "ts"}, {"spider", "cg"}, {"tnt", "pw"}, {"giant", "mx"}, {"mob", "ht"},
        };
        for (int i = 0; i < mobs.length; i++) {
            ok(mobs[i][1].equals(t.mobClasses.get(mobs[i][0])), "mob " + mobs[i][0]);
            ok(mobs[i][1].equals(str(mobJson.get(mobs[i][0]))), "mob json " + mobs[i][0]);
        }

        // capabilities 终账固化（39 OK/3 UNSUPPORTED=旧档案 capabilities 段，
        // L-65 九刀起随码退役=期望值 literal 化，provenance 在案）
        String[][] unPairs = {
            {"grow", "idCrops"}, {"genscatter", "scatterClassG"}, {"invulnerable", "iframesF"},
        };
        for (int i = 0; i < unPairs.length; i++) {
            ok(ops.get(unPairs[i][0]) == null && !ops.containsKey(unPairs[i][0]),
                    "unconfirmed " + unPairs[i][0]);
            ok(slot(t, unPairs[i][1]) == null, unPairs[i][0] + " slot " + unPairs[i][1] + " null");
        }
        String[][] okPairs = {
            {"place", "setBlockM"}, {"dig", "setBlockM"}, {"getblock", "getBlockM"},
            {"getblocks", "getBlockM"}, {"fill", "setBlockM"}, {"replace", "getBlockM"},
            {"save", "saveWorldM"}, {"give", "addStackM"}, {"inv", "invF"},
            {"setarmor", "addStackM"}, {"clearinv", "invMainF"}, {"entitylist", "entityListM"},
            {"playsound", "playSoundM"}, {"getmeta", "getMetaM"}, {"setmeta", "setMetaSilentM"},
            {"getlight", "getLightM"}, {"getinfo", "difficultyF"},
            {"settime", "worldTimeF"}, {"setspawn", "spawnXF"},
            {"tp", "setPosRotM"}, {"setlook", "yawF"}, {"setmotion", "motXF"},
            {"getplayer", "healthF"}, {"sethealth", "healthF"},
            {"spawn", "spawnEntityM"}, {"drop", "spawnEntityM"}, {"explode", "explodeM"},
            {"clear", "setEntityDeadM"}, {"getbiome", "biomeWcmM"},
            {"weather", "rainStrF"}, {"kill", "setEntityDeadM"}, {"clone", "setBlockM"},
            {"setdifficulty", "difficultyF"}, {"sleep", "sleepInBedM"},
            {"getchest", "invSizeM"}, {"setchest", "invSizeM"},
            {"getfurnace", "teBurnF"}, {"setfurnace", "teBurnF"},
        };
        ok(okPairs.length == 38, "38 slot-backed OK pairs");
        for (int i = 0; i < okPairs.length; i++) {
            ok(slot(t, okPairs[i][1]) != null, okPairs[i][0] + " slot " + okPairs[i][1] + " non-null");
        }

        // null 槽断言（9 件：旧档案显式 null→九刀协议=JSON 键缺席+表值 null 双查）
        String[] nullSlots = {
            "light6M", "observersF", "scatterClassG", "entityTypeM", "idCrops",
            "idSapling", "cropsRipeMeta", "playerF", "iframesF",
        };
        for (int i = 0; i < nullSlots.length; i++) {
            ok(!ops.containsKey(nullSlots[i]), nullSlots[i] + " json absent");
            ok(slot(t, nullSlots[i]) == null, nullSlots[i] + " null");
        }

        // ---- 假件实形访问位复核（钉表纪律：private 就 private，防假绿）----
        // 1) ii.d=itemDamage private（setchest getDeclaredField 修复面）+ 仅 (III)V 无 (II)V
        ok(Modifier.isPrivate(Class.forName("ii").getDeclaredField("d").getModifiers()), "ii.d private");
        boolean noCtor2 = false;
        try { Class.forName("ii").getConstructor(int.class, int.class); }
        catch (NoSuchMethodException e) { noCtor2 = true; }
        ok(noCtor2, "ii no (II)V");
        Class.forName("ii").getConstructor(int.class, int.class, int.class);
        checks++;
        // 2) dy 五槽全 private（WorldInfo 分支前提）+ 旗标 l/n private
        String[] dyPrivs = {"a", "b", "c", "d", "e", "l", "n"};
        for (int i = 0; i < dyPrivs.length; i++) {
            ok(Modifier.isPrivate(Class.forName("dy").getDeclaredField(dyPrivs[i]).getModifiers()),
                    "dy." + dyPrivs[i] + " private");
        }
        // 3) gh 睡眠三形：x protected / b private / a private（173 v public 断代）
        ok(Modifier.isProtected(Class.forName("gh").getDeclaredField("x").getModifiers()), "gh.x protected");
        ok(Modifier.isPrivate(Class.forName("gh").getDeclaredField("b").getModifiers()), "gh.b private");
        ok(Modifier.isPrivate(Class.forName("gh").getDeclaredField("a").getModifiers()), "gh.a private");
        ok(Class.forName("gh").getDeclaredField("a").getType() == Class.forName("bk"), "gh.a:Lbk;");
        // 4) iy.a private ii[]（27 槽）；rg public int a/c + implements la
        Field iya = Class.forName("iy").getDeclaredField("a");
        ok(Modifier.isPrivate(iya.getModifiers()) && iya.getType().isArray()
                && iya.getType().getComponentType() == Class.forName("ii"), "iy.a private ii[]");
        ok(Class.forName("iy").getSuperclass() == Class.forName("nx"), "iy extends nx");
        ok(Class.forName("la").isAssignableFrom(Class.forName("iy")), "iy implements la");
        ok(Class.forName("rg").getField("a").getType() == int.class, "rg.a public int");
        ok(Class.forName("rg").getField("c").getType() == int.class, "rg.c public int");
        ok(Class.forName("la").isAssignableFrom(Class.forName("rg")), "rg implements la");
        ok(Modifier.isPrivate(Class.forName("rg").getDeclaredField("h").getModifiers()), "rg.h private ii[]");
        // 5) et 同字母异描述符共存：e(IIII)Z + e(III)I；l 字段 int + l(III)I 方法
        ok(Class.forName("et").getMethod("e", int.class, int.class, int.class, int.class)
                .getReturnType() == boolean.class, "et.e(IIII)Z setBlock");
        ok(Class.forName("et").getMethod("e", int.class, int.class, int.class)
                .getReturnType() == int.class, "et.e(III)I getMeta 共存");
        ok(Class.forName("et").getField("l").getType() == int.class, "et.l public int difficulty");
        ok(Class.forName("et").getMethod("l", int.class, int.class, int.class)
                .getReturnType() == int.class, "et.l(III)I getLight 共存");
        // 6) et.x()Ldy 返回型 + et.y()V public + et.f()Z public + et.v public boolean
        ok(Class.forName("et").getMethod("x").getReturnType() == Class.forName("dy"), "et.x()Ldy");
        ok(Class.forName("et").getMethod("y").getReturnType() == void.class, "et.y()V public");
        ok(Class.forName("et").getMethod("f").getReturnType() == boolean.class, "et.f()Z public");
        ok(Class.forName("et").getField("v").getType() == boolean.class, "et.v public boolean");
        ok(Class.forName("et").getField("o").getType() == Class.forName("vr"), "et.o public vr");
        ok(Class.forName("vr").getField("c").getType() == boolean.class, "vr.c public boolean");
        // 7) et C/E private float（dump javap -p 实锤——非 public，WorldOps getDeclaredField 配方）
        ok(Modifier.isPrivate(Class.forName("et").getDeclaredField("C").getModifiers())
                && Class.forName("et").getDeclaredField("C").getType() == float.class, "et.C private float");
        ok(Modifier.isPrivate(Class.forName("et").getDeclaredField("E").getModifiers()), "et.E private float");
        // 8) co 真 enum + a public static co（sleepOkF 引用相等面）
        ok(Class.forName("co").isEnum(), "co isEnum");
        Field coA = Class.forName("co").getField("a");
        ok(Modifier.isStatic(coA.getModifiers()) && coA.getType() == Class.forName("co"), "co.a public static co");
        // 9) bk (III)V public + 三 int public；rj aK public double + b(DDDFF)V public
        Class.forName("bk").getConstructor(int.class, int.class, int.class);
        checks++;
        ok(Class.forName("bk").getField("a").getType() == int.class, "bk.a public int");
        ok(Class.forName("rj").getField("aK").getType() == double.class, "rj.aK public double");
        ok(Class.forName("rj").getDeclaredMethod("b", double.class, double.class, double.class,
                float.class, float.class) != null, "rj.b(DDDFF)V");
        ok(Class.forName("kw").getField("W").getType() == int.class, "kw.W public int");
        ok(Class.forName("gh").getField("f").getType() == Class.forName("ih"), "gh.f public ih");
        // 10) 睡眠方法形：gh.b(III)Lco;（isEnum 门）+ gh.a(ZZZ)V + gh.O()Z
        ok(Class.forName("gh").getDeclaredMethod("b", int.class, int.class, int.class)
                .getReturnType() == Class.forName("co"), "gh.b(III)Lco;");
        ok(Class.forName("gh").getDeclaredMethod("a", boolean.class, boolean.class, boolean.class)
                .getReturnType() == void.class, "gh.a(ZZZ)V");
        ok(Class.forName("gh").getDeclaredMethod("O").getReturnType() == boolean.class, "gh.O()Z");
        // 11) saveWorld 双参实体声明面 + teGet 返回型 nx + gb.c public static gb[]
        ok(Class.forName("et").getDeclaredMethod("a", boolean.class, Class.forName("wr"))
                .getReturnType() == void.class, "et.a(ZLwr;)V declared");
        ok(Class.forName("et").getMethod("b", int.class, int.class, int.class)
                .getReturnType() == Class.forName("nx"), "et.b(III)Lnx; teGet");
        Field gbc = Class.forName("gb").getField("c");
        ok(Modifier.isStatic(gbc.getModifiers()) && gbc.getType().isArray()
                && gbc.getType().getComponentType() == Class.forName("gb"), "gb.c public static gb[]");
        Class.forName("gb").getDeclaredConstructor(int.class);
        checks++;
        // 12) biome 链可解析：et.a()Lwl / wl.a(II)Ljj / jj.m String
        ok(Class.forName("et").getMethod("a").getReturnType() == Class.forName("wl"), "fake et.a()Lwl;");
        ok(Class.forName("wl").getMethod("a", int.class, int.class).getReturnType()
                == Class.forName("jj"), "fake wl.a(II)Ljj;");
        ok(Class.forName("jj").getField("m").getType() == String.class, "fake jj.m String");
        // 13) la 接口三方法形（invSizeM/invGetM/invSetM 消费面）
        ok(Class.forName("la").isInterface(), "la interface");
        ok(Class.forName("la").getMethod("d_", int.class).getReturnType() == Class.forName("ii"), "la.d_(I)Lii;");
        // 14) 继承链身份（rj←kw←gh；iy/rg←nx；ih implements la）
        ok(Class.forName("gh").getSuperclass() == Class.forName("kw"), "gh extends kw");
        ok(Class.forName("kw").getSuperclass() == Class.forName("rj"), "kw extends rj");
        ok(Class.forName("la").isAssignableFrom(Class.forName("ih")), "ih implements la");

        System.out.println("A2Table1501Test PASS (" + checks + " checks)");
    }
}
