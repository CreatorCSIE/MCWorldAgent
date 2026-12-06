// b1.6 A2 表对榫（无头窗 V-7 批 2026-11-27 建；2026-11-28 转正批；
// [L-65 十刀 2026-12-06] build16/derive16/TARGETS_16 硬编码退役（账本 §76）——
// 本测改轨运行时 JSON（mca-runtime-v1）对榫，仿 A2Table1501Test 九刀体例）。
package com.mcworldagent.agent;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Map;

/**
 * b1.6 接入批验收 1（L-65 十刀改轨，账本 §76）：b1.6 运行时 JSON
 * （mca-runtime-v1）逐字段对榫——文件 ops/mobs/hooks vs 期望值 literal vs 登记表
 * （BY_ID/BY_SHA1 三路合榫）+ HookTargets.groupFor JSON 路消费腿。
 * 期望值=旧 mca-fingerprint-v1 档案三面终账（capabilities 39 OK/3 UNSUPPORTED
 * ⇔ 槽 null 性由 nullSlots/键缺席覆盖；天气/群系/giant 三翻面+RUN_TICK j→k
 * 翻面下界=b1.6+healthF X 活体勘误三大判决已固化为表值/provenance，旧档案件
 * 存 git 史）。injectTable()=FingerprintLoader.buildOrThrow 同配方+反射注入
 * （FakeOps16Test 表源腿，签名不变）；假件实形访问位复核段=root16 合成件
 * 反射，零改动保留。
 */
public class A2Table16Test {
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
     * 运行时 JSON 件→表（FingerprintLoader.buildOrThrow 同配方，十刀起替代
     * 旧测试侧手转写）+BY_ID/BY_SHA1/active 反射注入。FakeOps16Test 表源腿。
     */
    @SuppressWarnings("unchecked")
    static VersionTable injectTable() throws Exception {
        byte[] buf = java.nio.file.Files.readAllBytes(new java.io.File(
                "E:/4k/github-projects/MCWorldAgent/java/agent/registry/fingerprints/b1.6.json").toPath());
        VersionTable t = FingerprintLoader.buildOrThrow("fingerprints/b1.6.json",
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
                : "E:/4k/github-projects/MCWorldAgent/java/agent/registry/fingerprints/b1.6.json";
        byte[] buf = java.nio.file.Files.readAllBytes(new java.io.File(path).toPath());
        Map<String, Object> j = obj(A2TableTest.parseJson(new String(buf, "UTF-8")));
        ok("mca-runtime-v1".equals(str(j.get("schema"))), "runtime schema");
        ok("b1.6".equals(str(j.get("versionId"))), "versionId");
        ok("G3".equals(str(j.get("family"))), "family G3");
        ok("live".equals(str(j.get("status"))), "status live");
        ok("ecc0288d218fd7479027a17c150cbf283fa950a1".equals(str(j.get("jarSha1"))), "anchor sha");
        VersionTable t = VersionRegistry.byJarSha1(str(j.get("jarSha1")));
        ok(t != null && "b1.6".equals(t.versionId), "byJarSha1 finds b1.6 table (JSON-loaded)");
        ok(t == VersionRegistry.byVersionId("b1.6"), "BY_ID/BY_SHA1 same-object");
        ok(VersionRegistry.activate("b1.6"), "activate");
        ok(VersionRegistry.current() == t, "current==b1.6 table");
        ok(t.jarSha1.equals(str(j.get("jarSha1"))), "table jarSha1==anchor");
        ok("G3".equals(t.family), "table family G3");

        // ops 全表逐槽对榫（70 键=表非 null 槽全谱，[§89] hudPaintY0=92 入谱，
        // 缺槽=键缺席=表值 null 协议形态；
        // 旧草稿 77 键含 mobClasses+9 显式 null，十刀起 blockClassG/hudXyzPaint 入谱）
        Map<String, Object> ops = obj(j.get("ops"));
        ok(ops.size() == 70, "ops 70 keys got " + ops.size());
        int compared = 0;
        for (Object ko : ops.keySet()) {
            String key = (String) ko;
            ok(same(ops.get(key), slot(t, key)), "ops " + key);
            compared++;
        }
        ok(compared == 70, "70 slots compared got " + compared);

        // b1.6 断代面重点复核（vs 1401/1501/173，JSON note 钉值）
        ok("un".equals(t.blockClassG), "blockClassG un（Block 类，static un[] 字段=m）");
        ok("x".equals(t.getWorldInfoM), "getWorldInfoM x（1401=w 断代、1501 同字母）");
        ok("e".equals(t.worldTimeF) && "a".equals(t.randSeedF), "worldTimeF e/randSeedF a（eg 五版同形）");
        ok("b".equals(t.spawnXF) && "c".equals(t.spawnYF) && "d".equals(t.spawnZF), "spawnXYZ b/c/d");
        ok("aL".equals(t.posXF) && "aM".equals(t.posYF) && "aN".equals(t.posZF),
                "pos aL/aM/aN（+1/版规律 16 站——⚠️sister tiny 错位一位 aM.. 勿借）");
        ok("aO".equals(t.motXF) && "aP".equals(t.motYF) && "aQ".equals(t.motZF), "mot aO/aP/aQ");
        ok("aR".equals(t.yawF) && "aS".equals(t.pitchF), "look aR/aS");
        ok("X".equals(t.healthF), "healthF X（lo public int——活体勘误件：NBT Health 双向+保底 10+clamp 20 三重实锤；原稿 Y=抄 173 字母违 +1/版规律，1401=V/1501=W/16=X/173=Y）");
        ok("si".equals(t.entityClassG) && "d".equals(t.playerListF), "entityClassG si/playerListF d 三版稳定");
        ok("c".equals(t.invF) && "a".equals(t.invMainF) && "b".equals(t.invArmorF) && "c".equals(t.invCurF),
                "inv 面 c/a/b/c（iu=InventoryPlayer——⚠️1401/1501=f 断代，iu.d 回指）");
        ok("a".equals(t.isCountF) && "c".equals(t.isIdF) && "d".equals(t.isDmgF), "isCount a/isId c/isDmg d 四版链");
        ok("b".equals(t.teGetM), "teGetM b（TileEntity=os——1401 ma/1501 nx 断代）");
        ok("a".equals(t.invSizeM) && "d_".equals(t.invGetM) && "a".equals(t.invSetM),
                "ls 三槽 a/d_/a（⚠️取件 d_ 同 1501——1401 c_ 断代带止于 1401，严禁借表）");
        ok("a".equals(t.teBurnF) && "c".equals(t.teCookF), "teBurnF a/teCookF c（sf public int，三版同字母）");
        ok("gk".equals(t.itemClassG) && "c".equals(t.itemsF) && "hj".equals(t.itemEntityG),
                "gk.c 注册表/hj=EntityItem（⚠️16 hj=EntityItem↔1501 hj=EntityList 撞车位）");
        ok("iz".equals(t.entityListClassG) && "b".equals(t.entityListLookupM), "iz.b（查表字母 b 三版稳定）");
        ok("o".equals(t.entityListM) && "b".equals(t.spawnEntityM) && "e".equals(t.setEntityDeadM),
                "fb o/b/e（三件全回摆 1501 字母——1401 a/d/n 断代带止于 1501）");
        ok("f".equals(t.setBlockM) && "a".equals(t.getBlockM) && "e".equals(t.getMetaM)
                && "e".equals(t.setMetaSilentM) && "n".equals(t.getLightM) && "q".equals(t.difficultyF),
                "fb 方块面 f/a/e/e/n/q（⚠️setBlockM=f 非 1401/1501 e；setMetaSilent=e(IIII)Z 与 getMetaM=e(III)I 同字母共存；getLightM=n 非 l）");
        ok("a".equals(t.explodeM) && "a".equals(t.playSoundM) && "a".equals(t.addStackM), "a 三撞名槽留档");
        ok("a".equals(t.saveWorldM) && "(ZLxs;)V".equals(t.saveWorldDesc),
                "saveWorld a(ZLxs;)V 双参实体（断代带 b1.4→b1.6 延续；null 守卫 @14/@30 逐位同形 1401）");
        ok("b".equals(t.setPosRotM) && "(DDDFF)V".equals(t.setPosRotDesc), "setPosRot b(DDDFF)V 三版同字母");
        ok("b".equals(t.sleepInBedM) && "a".equals(t.wakeUpM) && "a".equals(t.sleepOkF),
                "sleep 三槽 b/a/a（gq.b(III)Lcu;/gq.a(ZZZ)V/cu.a——字母同 1401/1501 形）");
        ok(Boolean.TRUE.equals(t.capSleep) && Boolean.TRUE.equals(t.capWeather),
                "capSleep/capWeather true（判决①翻面=天气键在位世代）");
        ok("j".equals(t.rainStrF) && "l".equals(t.thunderStrF),
                "rainStrF j/thunderStrF l（fb.E()V 反汇编语义钉死：eg.o()Z→j/eg.m()Z→l）");
        ok("b".equals(t.wiSetRainM) && "a".equals(t.wiSetThunderM), "wiSet b/a（eg public setter，同 1501）");
        ok("a".equals(t.biomeWcmM) && "a".equals(t.biomeAtM) && "n".equals(t.biomeNameF),
                "biome 三锚 a/a/n（判决②翻面=群系链在位；⚠️biomeNameF=n 非 1501 m）");
        ok("h".equals(t.hudPlayerF) && "q".equals(t.hudFontF) && "z".equals(t.hudSettingsF)
                && "B".equals(t.hudDebugGateF), "HUD 链 h/q/z/B（kr.B=showDebugInfo @1142；1401 A 断代）");
        ok(Boolean.FALSE.equals(t.hudXyzPaint), "hudXyzPaint=false（≥a1.2.3 边界线=注入免做）");

        // hooks 四节对榫=JSON 路（L-65 十刀：TARGETS_16 退役，groupFor fromTable）
        Map<String, Object> hooks = obj(j.get("hooks"));
        ok(hooks.size() == 4, "hooks 4 got " + hooks.size());
        HookTargets.activate("b1.6");
        HookTargets.Target[] grp = HookTargets.groupFor("b1.6");
        ok(grp != null && grp.length == 4, "groupFor JSON path 4 targets");
        String[][] hookTriples = {
            {"SAVE_WORLD", HookTargets.SAVE_WORLD, "fb"},
            {"LOAD_WORLD", HookTargets.LOAD_WORLD, "net/minecraft/client/Minecraft"},
            {"RUN_TICK", HookTargets.RUN_TICK, "net/minecraft/client/Minecraft"},
            {"HUD_RENDER", HookTargets.HUD_RENDER, "uk"},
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
            ok(("json:b1.6:" + hookTriples[i][0]).equals(tg.label), tg.hookId + " json label");
        }
        ok("k".equals(((String) hooks.get("RUN_TICK")).split("\\|")[1]),
                "RUN_TICK 字母 k（1401/1501=j 断代——j→k 翻面下界=b1.6）");
        ok(hooks.get("WORLD_CTOR") == null, "no WORLD_CTOR hook");
        ok(HookTargets.forClass("fb").length == 1, "fb 单钩（仅 SAVE_WORLD）");

        // mob 白名单 9 项对榫（mobs 顶层段；giant=np 已到世——判决③翻面）
        Map<String, Object> mobJson = obj(j.get("mobs"));
        ok(t.mobClasses.size() == 9 && mobJson.size() == 9, "mobClasses 9");
        String[][] mobs = {
            {"pig", "vz"}, {"sheep", "dj"}, {"creeper", "fz"}, {"skeleton", "fp"},
            {"zombie", "ur"}, {"spider", "cl"}, {"tnt", "qr"}, {"giant", "np"}, {"mob", "if"},
        };
        for (int i = 0; i < mobs.length; i++) {
            ok(mobs[i][1].equals(t.mobClasses.get(mobs[i][0])), "mob " + mobs[i][0]);
            ok(mobs[i][1].equals(str(mobJson.get(mobs[i][0]))), "mob json " + mobs[i][0]);
        }
        ok(t.mobClasses.get("giant") != null, "giant=np 已到世（1401 null/1501=mx 断代链）");
        ok("if".equals(t.mobClasses.get("mob")) && "qr".equals(t.mobClasses.get("tnt")),
                "if=EntityCreature public 非 abstract/qr=TNT（16 np↔1401 np=TNT 撞车位）");

        // capabilities 终账固化（39 OK/3 UNSUPPORTED=旧档案 capabilities 段，
        // L-65 十刀起随码退役=期望值 literal 化，provenance 在案）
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
            {"clear", "setEntityDeadM"}, {"kill", "setEntityDeadM"}, {"clone", "setBlockM"},
            {"setdifficulty", "difficultyF"}, {"sleep", "sleepInBedM"},
            {"getchest", "invSizeM"}, {"setchest", "invSizeM"},
            {"getfurnace", "teBurnF"}, {"setfurnace", "teBurnF"},
            {"weather", "rainStrF"}, {"getbiome", "biomeWcmM"},
        };
        ok(okPairs.length == 38, "38 slot-backed OK pairs");
        for (int i = 0; i < okPairs.length; i++) {
            ok(slot(t, okPairs[i][1]) != null, okPairs[i][0] + " slot " + okPairs[i][1] + " non-null");
        }

        // null 槽断言（9 件：旧档案显式 null→十刀协议=JSON 键缺席+表值 null 双查）
        String[] nullSlots = {
            "light6M", "observersF", "scatterClassG", "entityTypeM", "idCrops",
            "idSapling", "cropsRipeMeta", "playerF", "iframesF",
        };
        for (int i = 0; i < nullSlots.length; i++) {
            ok(!ops.containsKey(nullSlots[i]), nullSlots[i] + " json absent");
            ok(slot(t, nullSlots[i]) == null, nullSlots[i] + " null");
        }

        // ---- 假件实形访问位复核（钉表纪律：真 jar 为准，防 sister tiny 借表假绿）----
        // 1) iw.d=itemDamage private + int 参构造仅 (III)V 无 (II)V
        ok(Modifier.isPrivate(Class.forName("iw").getDeclaredField("d").getModifiers()), "iw.d private");
        boolean noCtor2 = false;
        try { Class.forName("iw").getConstructor(int.class, int.class); }
        catch (NoSuchMethodException e) { noCtor2 = true; }
        ok(noCtor2, "iw no (II)V");
        Class.forName("iw").getConstructor(int.class, int.class, int.class);
        checks++;
        // 2) eg 五槽全 private + 天气键 l/n boolean private + setter b/a public (Z)V（capWeather OK 面）
        String[] egPrivs = {"a", "b", "c", "d", "e"};
        for (int i = 0; i < egPrivs.length; i++) {
            ok(Modifier.isPrivate(Class.forName("eg").getDeclaredField(egPrivs[i]).getModifiers()),
                    "eg." + egPrivs[i] + " private");
        }
        ok(Modifier.isPrivate(Class.forName("eg").getDeclaredField("l").getModifiers())
                && Class.forName("eg").getDeclaredField("l").getType() == boolean.class,
                "eg.l private boolean raining");
        ok(Modifier.isPrivate(Class.forName("eg").getDeclaredField("n").getModifiers())
                && Class.forName("eg").getDeclaredField("n").getType() == boolean.class,
                "eg.n private boolean thundering");
        ok(Modifier.isPublic(Class.forName("eg").getMethod("b", boolean.class).getModifiers()),
                "eg.b(Z)V public setRaining");
        ok(Modifier.isPublic(Class.forName("eg").getMethod("a", boolean.class).getModifiers()),
                "eg.a(Z)V public setThundering");
        // 3) gq 睡眠三槽真 jar 访问位：u PROTECTED boolean / b private int / a private bp
        //    （⚠️sister tiny u/a/v 错位件——假绿防线：a 必须是 bp 型且 private）
        Field gqu = Class.forName("gq").getDeclaredField("u");
        ok(Modifier.isProtected(gqu.getModifiers()) && gqu.getType() == boolean.class,
                "gq.u protected boolean sleeping（真 jar 访问位）");
        Field gqb = Class.forName("gq").getDeclaredField("b");
        ok(Modifier.isPrivate(gqb.getModifiers()) && gqb.getType() == int.class,
                "gq.b private int sleepTimer（tiny 错位件 a 勿借）");
        Field gqa = Class.forName("gq").getDeclaredField("a");
        ok(Modifier.isPrivate(gqa.getModifiers()) && gqa.getType() == Class.forName("bp"),
                "gq.a private bp bedChunkCoordinates（tiny 错位件 v 勿借）");
        // 4) si 真 jar 字段面：aH=fb worldObj、aL=posX double（tiny aI/aM 错位防线）
        ok(Class.forName("si").getField("aH").getType() == Class.forName("fb"),
                "si.aH public fb worldObj（⚠️非 tiny aI）");
        ok(Class.forName("si").getField("aL").getType() == double.class,
                "si.aL public double posX（⚠️非 tiny aM）");
        ok(Class.forName("si").getDeclaredMethod("W").getReturnType() == boolean.class,
                "si.W()Z isEntityAlive（1501 同字母）");
        // 5) fb 天气浮值=protected float j/l（判决①翻面实体；prev=i/k 同 protected）
        Field fbf = Class.forName("fb").getDeclaredField("l");
        ok(Modifier.isProtected(fbf.getModifiers()) && fbf.getType() == float.class,
                "fb.l protected float thunderStrength");
        ok(Class.forName("fb").getDeclaredField("j").getType() == float.class,
                "fb.j protected float rainStrength（fb.E()V 语义件）");
        // 6) fb 同字母异描述符共存：f(IIII)Z setBlock；e(III)I+e(IIII)Z 共存；a(III)I+a()Lxm 共存
        ok(Class.forName("fb").getMethod("f", int.class, int.class, int.class, int.class)
                .getReturnType() == boolean.class, "fb.f(IIII)Z setBlockWithNotify");
        ok(Class.forName("fb").getMethod("e", int.class, int.class, int.class)
                .getReturnType() == int.class, "fb.e(III)I getMeta");
        ok(Class.forName("fb").getMethod("e", int.class, int.class, int.class, int.class)
                .getReturnType() == boolean.class, "fb.e(IIII)Z setMetaSilent 返回 boolean（1501 V 断代回摆）");
        ok(Class.forName("fb").getMethod("a").getReturnType() == Class.forName("xm"),
                "fb.a()Lxm; WCM 零参与 a(III)I 共存");
        ok(Class.forName("fb").getMethod("n", int.class, int.class, int.class)
                .getReturnType() == int.class, "fb.n(III)I getLight");
        ok(Class.forName("fb").getMethod("x").getReturnType() == Class.forName("eg"), "fb.x()Leg;");
        ok(Class.forName("fb").getMethod("y").getReturnType() == void.class, "fb.y()V 旗标刷新");
        ok(Class.forName("fb").getMethod("f").getReturnType() == boolean.class, "fb.f()Z isDaytime");
        ok(Class.forName("fb").getField("B").getType() == boolean.class, "fb.B public boolean multiplayerWorld");
        ok(Class.forName("fb").getField("q").getType() == int.class, "fb.q public int difficulty");
        Field fbT = Class.forName("fb").getField("t");
        ok(Modifier.isFinal(fbT.getModifiers()) && fbT.getType() == Class.forName("wr"), "fb.t public final wr");
        ok(Class.forName("wr").getField("c").getType() == boolean.class, "wr.c public boolean disableSleep");
        ok(Class.forName("fb").getDeclaredMethod("a", boolean.class, Class.forName("xs"))
                .getReturnType() == void.class, "fb.a(ZLxs;)V declared");
        ok(Class.forName("fb").getMethod("b", int.class, int.class, int.class)
                .getReturnType() == Class.forName("os"), "fb.b(III)Los; teGet");
        ok(Class.forName("fb").getMethod("b", Class.forName("si")).getReturnType() == boolean.class,
                "fb.b(Lsi;)Z entityJoinedWorld（回摆 1501 字母）");
        ok(Class.forName("fb").getMethod("e", Class.forName("si")).getReturnType() == void.class,
                "fb.e(Lsi;)V setEntityDead");
        ok(Class.forName("fb").getMethod("o").getReturnType() != void.class, "fb.o()List getLoadedEntityList");
        ok(Class.forName("fb").getMethod("l").getReturnType() == void.class, "fb.l()V tick 三版同字母");
        // 7) cu 真 enum + a public static cu
        ok(Class.forName("cu").isEnum(), "cu isEnum");
        Field cuA = Class.forName("cu").getField("a");
        ok(Modifier.isStatic(cuA.getModifiers()) && cuA.getType() == Class.forName("cu"), "cu.a public static cu");
        // 8) bp (III)V + a public int；lo Y public int；gq c public iu
        Class.forName("bp").getConstructor(int.class, int.class, int.class);
        checks++;
        ok(Class.forName("bp").getField("a").getType() == int.class, "bp.a public int");
        ok(Class.forName("lo").getField("X").getType() == int.class, "lo.X public int health（勘误件）");
        ok(Class.forName("gq").getField("c").getType() == Class.forName("iu"), "gq.c public iu inventory");
        // 9) 睡眠方法形：gq.b(III)Lcu;（isEnum 门）+ gq.a(ZZZ)V + N()Z + O()Z
        ok(Class.forName("gq").getDeclaredMethod("b", int.class, int.class, int.class)
                .getReturnType() == Class.forName("cu"), "gq.b(III)Lcu;");
        ok(Class.forName("gq").getDeclaredMethod("a", boolean.class, boolean.class, boolean.class)
                .getReturnType() == void.class, "gq.a(ZZZ)V");
        ok(Class.forName("gq").getDeclaredMethod("N").getReturnType() == boolean.class, "gq.N()Z");
        ok(Class.forName("gq").getDeclaredMethod("O").getReturnType() == boolean.class, "gq.O()Z fullyAsleep");
        // 10) ls 接口三方法形（d_ 取件面）+ iu implements ls
        ok(Class.forName("ls").isInterface(), "ls interface");
        ok(Class.forName("ls").getMethod("d_", int.class).getReturnType() == Class.forName("iw"), "ls.d_(I)Liw;");
        ok(Class.forName("ls").isAssignableFrom(Class.forName("iu")), "iu implements ls");
        // 11) gk.c public static gk[] + protected ctor；iz.b static String(si)
        Field gkc = Class.forName("gk").getField("c");
        ok(Modifier.isStatic(gkc.getModifiers()) && gkc.getType().isArray()
                && gkc.getType().getComponentType() == Class.forName("gk"), "gk.c public static gk[]");
        Class.forName("gk").getDeclaredConstructor(int.class);
        checks++;
        java.lang.reflect.Method izB = Class.forName("iz").getDeclaredMethod("b", Class.forName("si"));
        ok(Modifier.isStatic(izB.getModifiers()) && izB.getReturnType() == String.class,
                "iz.b static String(si)（查表字母 b 三版稳定）");
        // 12) 群系链件在位（判决②翻面树侧自证——与 1401 不建 tq 对照）
        ok(Class.forName("xm").getMethod("a", int.class, int.class)
                .getReturnType() == Class.forName("jz"), "xm.a(II)Ljz; getBiomeGenAt");
        ok(Class.forName("jz").getField("n").getType() == String.class
                && Modifier.isPublic(Class.forName("jz").getField("n").getModifiers()),
                "jz.n public String biomeName（biomeAt getField 消费面）");
        // 13) TE 面：jo.a private iw[]；sf public a/c + h private + implements ls
        Field joA = Class.forName("jo").getDeclaredField("a");
        ok(Modifier.isPrivate(joA.getModifiers()) && joA.getType().isArray()
                && joA.getType().getComponentType() == Class.forName("iw"), "jo.a private iw[]");
        ok(Class.forName("jo").getSuperclass() == Class.forName("os"), "jo extends os");
        ok(Class.forName("ls").isAssignableFrom(Class.forName("sf")), "sf implements ls");
        ok(Class.forName("sf").getField("a").getType() == int.class, "sf.a public int burn");
        ok(Class.forName("sf").getField("c").getType() == int.class, "sf.c public int cook");
        ok(Modifier.isPrivate(Class.forName("sf").getDeclaredField("h").getModifiers()), "sf.h private iw[]");
        // 14) 继承链身份（si←lo←gq；hj extends si；sf/jo extends os）
        ok(Class.forName("gq").getSuperclass() == Class.forName("lo"), "gq extends lo");
        ok(Class.forName("lo").getSuperclass() == Class.forName("si"), "lo extends si");
        ok(Class.forName("hj").getSuperclass() == Class.forName("si"), "hj=EntityItem extends si");
        ok(Class.forName("iw").getField("c").getType() == int.class, "iw.c public int itemId");

        System.out.println("A2Table16Test PASS (" + checks + " checks)");
    }
}
