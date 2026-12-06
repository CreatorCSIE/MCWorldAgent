// b1.4_01 A2 表对榫（无头窗 V-2 批 2026-11-27 建；2026-11-28 活体批转正；
// [L-65 九刀 2026-12-06] build1401/TARGETS_1401 硬编码退役（账本 §75）——
// 本测改轨运行时 JSON（mca-runtime-v1）对榫，仿 A2Table181Test 七刀体例）。
package com.mcworldagent.agent;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Map;

/**
 * b1.4_01 接入批验收 1（L-65 九刀改轨，账本 §75）：b1.4_01 运行时 JSON
 * （mca-runtime-v1）逐字段对榫——文件 ops/mobs/hooks vs 期望值 literal vs 登记表
 * （BY_ID/BY_SHA1 三路合榫）+ HookTargets.groupFor JSON 路消费腿。
 * 期望值=旧 mca-fingerprint-v1 档案三面终账（capabilities 37 OK/5 UNSUPPORTED
 * ⇔ 槽 null 性由 nullSlots/键缺席覆盖；判决①天气下界 capWeather=false+四槽
 * null、判决②群系下界三槽 null、判决③giant 键缺席（get=null=bad-kind
 * Rejected 响亮面与退役 null 值同形）；断代群已固化为表值/provenance，
 * 旧档案件存 git 史）。
 * injectTable()=FingerprintLoader.buildOrThrow 同配方+反射注入（FakeOps1401Test
 * 表源腿，签名不变）；假件实形访问位复核段=root1401 合成件反射，零改动保留。
 */
public class A2Table1401Test {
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
     * 旧测试侧手转写）+BY_ID/BY_SHA1/active 反射注入。FakeOps1401Test 表源腿。
     */
    @SuppressWarnings("unchecked")
    static VersionTable injectTable() throws Exception {
        byte[] buf = java.nio.file.Files.readAllBytes(new java.io.File(
                "E:/4k/github-projects/MCWorldAgent/java/agent/registry/fingerprints/b1.4_01.json").toPath());
        VersionTable t = FingerprintLoader.buildOrThrow("fingerprints/b1.4_01.json",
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
                : "E:/4k/github-projects/MCWorldAgent/java/agent/registry/fingerprints/b1.4_01.json";
        byte[] buf = java.nio.file.Files.readAllBytes(new java.io.File(path).toPath());
        Map<String, Object> j = obj(A2TableTest.parseJson(new String(buf, "UTF-8")));
        ok("mca-runtime-v1".equals(str(j.get("schema"))), "runtime schema");
        ok("b1.4_01".equals(str(j.get("versionId"))), "versionId");
        ok("G3".equals(str(j.get("family"))), "family G3");
        ok("live".equals(str(j.get("status"))), "status live");
        ok("6f157f26955c35006c1afa8b0479e0ce785fb864".equals(str(j.get("jarSha1"))), "anchor sha");
        VersionTable t = VersionRegistry.byJarSha1(str(j.get("jarSha1")));
        ok(t != null && "b1.4_01".equals(t.versionId), "byJarSha1 finds b1.4_01 table (JSON-loaded)");
        ok(t == VersionRegistry.byVersionId("b1.4_01"), "BY_ID/BY_SHA1 same-object");
        ok(VersionRegistry.activate("b1.4_01"), "activate");
        ok(VersionRegistry.current() == t, "current==b1.4_01 table");
        ok(t.jarSha1.equals(str(j.get("jarSha1"))), "table jarSha1==anchor");
        ok("G3".equals(t.family), "table family G3");

        // ops 全表逐槽对榫（63 键=表非 null 槽全谱，[§89] hudPaintY0=92 入谱，
        // 缺槽=键缺席=表值 null 协议形态）
        Map<String, Object> ops = obj(j.get("ops"));
        ok(ops.size() == 63, "ops 63 keys got " + ops.size());
        int compared = 0;
        for (Object ko : ops.keySet()) {
            String key = (String) ko;
            ok(same(ops.get(key), slot(t, key)), "ops " + key);
            compared++;
        }
        ok(compared == 63, "63 slots compared got " + compared);

        // b1.4_01 断代面重点复核（vs 1501/173 漂移项，JSON note 钉值）
        ok("w".equals(t.getWorldInfoM), "getWorldInfoM w（dj=WorldInfo 同架构；⚠️1501=x 同形陷阱）");
        ok("e".equals(t.worldTimeF) && "a".equals(t.randSeedF), "worldTimeF e/randSeedF a（dj 字母同形）");
        ok("b".equals(t.spawnXF) && "c".equals(t.spawnYF) && "d".equals(t.spawnZF), "spawnXYZ b/c/d");
        ok("aJ".equals(t.posXF) && "aK".equals(t.posYF) && "aL".equals(t.posZF),
                "pos aJ/aK/aL（+1/版规律 1301=aI..→1401=aJ..→1501=aK.. 严格成立）");
        ok("aM".equals(t.motXF) && "aN".equals(t.motYF) && "aO".equals(t.motZF), "mot aM/aN/aO");
        ok("aP".equals(t.yawF) && "aQ".equals(t.pitchF), "look aP/aQ");
        ok("V".equals(t.healthF), "healthF V（jm public int——1501=W 断代）");
        ok("pb".equals(t.entityClassG) && "d".equals(t.playerListF), "entityClassG pb/playerListF d");
        ok("f".equals(t.invF) && "a".equals(t.invMainF) && "b".equals(t.invArmorF) && "c".equals(t.invCurF),
                "inv 面 f/a/b/c（hh=InventoryPlayer 四字母全同 1501）");
        ok("a".equals(t.isCountF) && "c".equals(t.isIdF) && "d".equals(t.isDmgF), "isCount a/isId c/isDmg d");
        ok("b".equals(t.teGetM), "teGetM b（TileEntity=ma——1501=nx 断代）");
        ok("a".equals(t.invSizeM) && "c_".equals(t.invGetM) && "a".equals(t.invSetM),
                "jp 三槽 a/c_/a（⚠️取件 c_ 非 1501 d_——尾下划线链在案）");
        ok("a".equals(t.teBurnF) && "c".equals(t.teCookF), "teBurnF a/teCookF c（oy public int，同 1501 rg）");
        ok("fg".equals(t.itemClassG) && "c".equals(t.itemsF) && "gb".equals(t.itemEntityG),
                "fg.c 注册表/gb=EntityItem（⚠️1401 gb=EntityItem↔1501 gb=Item 撞车位）");
        ok("hj".equals(t.entityListClassG) && "b".equals(t.entityListLookupM), "hj.b（EntityList 查表）");
        ok("n".equals(t.entityListM) && "a".equals(t.spawnEntityM) && "d".equals(t.setEntityDeadM),
                "eb n/a/d（entityList/spawn/setEntityDead——1501 o/b/e 全洗牌）");
        ok("e".equals(t.setBlockM) && "a".equals(t.getBlockM) && "e".equals(t.getMetaM)
                        && "d".equals(t.setMetaSilentM) && "l".equals(t.getLightM) && "j".equals(t.difficultyF),
                "eb 方块面 e/a/e/d/l/j（⚠️本代 d(IIII)Z 返回 boolean——1501 V 断代；difficultyF j 非 1501 l）");
        ok("a".equals(t.explodeM) && "a".equals(t.playSoundM) && "a".equals(t.addStackM), "a 三撞名槽留档");
        ok("a".equals(t.saveWorldM) && "(ZLtw;)V".equals(t.saveWorldDesc),
                "saveWorld a(ZLtw;)V 双参实体（断代带延续：无 1 参包装；a(Z)Z=TickUpdates 禁钩预避）");
        ok("b".equals(t.setPosRotM) && "(DDDFF)V".equals(t.setPosRotDesc), "setPosRot b(DDDFF)V 同字母");
        ok("b".equals(t.sleepInBedM) && "a".equals(t.wakeUpM) && "a".equals(t.sleepOkF),
                "sleep 三槽 b/a/a（fm.b(III)Lcb;/fm.a(ZZZ)V/cb.a——字母同 1501 形，槽面全洗牌）");
        ok(Boolean.TRUE.equals(t.capSleep) && Boolean.FALSE.equals(t.capWeather),
                "capSleep true/capWeather false（判决①天气下界负半轴）");
        ok(Boolean.FALSE.equals(t.hudXyzPaint), "hudXyzPaint=false（≥a1.2.3 边界线免做）");
        ok("h".equals(t.hudPlayerF) && "p".equals(t.hudFontF) && "y".equals(t.hudSettingsF)
                        && "A".equals(t.hudDebugGateF), "HUD 链 h/p/y/A（qv/is.A=showDebugInfo——1501 tl/B 断代翻面）");

        // hooks 四节对榫=JSON 路（L-65 九刀：TARGETS_1401 退役，groupFor fromTable）
        Map<String, Object> hooks = obj(j.get("hooks"));
        ok(hooks.size() == 4, "hooks 4 got " + hooks.size());
        HookTargets.activate("b1.4_01");
        HookTargets.Target[] g = HookTargets.groupFor("b1.4_01");
        ok(g != null && g.length == 4, "groupFor JSON path 4 targets");
        String[][] hookTriples = {
            {"SAVE_WORLD", HookTargets.SAVE_WORLD, "eb"},
            {"LOAD_WORLD", HookTargets.LOAD_WORLD, "net/minecraft/client/Minecraft"},
            {"RUN_TICK", HookTargets.RUN_TICK, "net/minecraft/client/Minecraft"},
            {"HUD_RENDER", HookTargets.HUD_RENDER, "qv"},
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
            ok(("json:b1.4_01:" + hookTriples[i][0]).equals(tg.label), tg.hookId + " json label");
        }
        // WORLD_CTOR/GIANT_CTOR 省略断言（判决③ giant 未到世，家族判决省略）
        ok(hooks.get("WORLD_CTOR") == null, "no WORLD_CTOR hook");
        ok(HookTargets.forClass("eb").length == 1, "eb 单钩（仅 SAVE_WORLD）");

        // mob 白名单 8 项对榫（mobs 顶层段；giant 键缺席=判决③未到世，
        // MOB_CLASSES.get giant→null=bad-kind Rejected 响亮面与退役 null 值同形）
        Map<String, Object> mobJson = obj(j.get("mobs"));
        ok(t.mobClasses.size() == 8 && mobJson.size() == 8, "mobClasses 8");
        String[][] mobs = {
            {"pig", "si"}, {"sheep", "cq"}, {"creeper", "ex"}, {"skeleton", "eo"},
            {"zombie", "re"}, {"spider", "bt"}, {"tnt", "np"}, {"mob", "gv"},
        };
        for (int i = 0; i < mobs.length; i++) {
            ok(mobs[i][1].equals(t.mobClasses.get(mobs[i][0])), "mob " + mobs[i][0]);
            ok(mobs[i][1].equals(str(mobJson.get(mobs[i][0]))), "mob json " + mobs[i][0]);
        }
        ok(!mobJson.containsKey("giant") && t.mobClasses.get("giant") == null,
                "mob giant 键缺席（判决③：tiny 零 Giant 命中，未到世）");
        ok("gv".equals(t.mobClasses.get("mob")) && "np".equals(t.mobClasses.get("tnt")),
                "gv=EntityCreature public 非 abstract（181 abstract 断代未到）/np=TNT ctor 同 1501 型");

        // capabilities 终账固化（37 OK/5 UNSUPPORTED=旧档案 capabilities 段，
        // L-65 九刀起随码退役=期望值 literal 化，provenance 在案）
        String[][] unPairs = {
            {"grow", "idCrops"}, {"genscatter", "scatterClassG"}, {"invulnerable", "iframesF"},
            {"weather", "rainStrF"}, {"getbiome", "biomeWcmM"},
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
        };
        ok(okPairs.length == 36, "36 slot-backed OK pairs");
        for (int i = 0; i < okPairs.length; i++) {
            ok(slot(t, okPairs[i][1]) != null, okPairs[i][0] + " slot " + okPairs[i][1] + " non-null");
        }

        // null 槽断言（16 件：旧档案显式 null→九刀协议=JSON 键缺席+表值 null 双查；
        // 含判决①天气四槽+判决②群系三槽负腿）
        String[] nullSlots = {
            "light6M", "observersF", "scatterClassG", "entityTypeM", "idCrops",
            "idSapling", "cropsRipeMeta", "playerF", "iframesF",
            "rainStrF", "thunderStrF", "wiSetRainM", "wiSetThunderM",
            "biomeWcmM", "biomeAtM", "biomeNameF",
        };
        for (int i = 0; i < nullSlots.length; i++) {
            ok(!ops.containsKey(nullSlots[i]), nullSlots[i] + " json absent");
            ok(slot(t, nullSlots[i]) == null, nullSlots[i] + " null");
        }

        // ---- 假件实形访问位复核（钉表纪律：private 就 private，防假绿）----
        // 1) hi.d=itemDamage private + int 参构造仅 (III)V 无 (II)V
        ok(Modifier.isPrivate(Class.forName("hi").getDeclaredField("d").getModifiers()), "hi.d private");
        boolean noCtor2 = false;
        try { Class.forName("hi").getConstructor(int.class, int.class); }
        catch (NoSuchMethodException e) { noCtor2 = true; }
        ok(noCtor2, "hi no (II)V");
        Class.forName("hi").getConstructor(int.class, int.class, int.class);
        checks++;
        // 2) dj 五槽全 private（WorldInfo 分支前提）+ 判决①：dj 无任何 boolean 字段（天气键零命中）
        String[] djPrivs = {"a", "b", "c", "d", "e"};
        for (int i = 0; i < djPrivs.length; i++) {
            ok(Modifier.isPrivate(Class.forName("dj").getDeclaredField(djPrivs[i]).getModifiers()),
                    "dj." + djPrivs[i] + " private");
        }
        for (Field f : Class.forName("dj").getDeclaredFields()) {
            ok(f.getType() != boolean.class, "dj no boolean field（判决①）");
        }
        // 3) fm 睡眠三槽全 private 无 protected（1501 x protected 断代）：a:Z/c:I/b:Lay;
        ok(Modifier.isPrivate(Class.forName("fm").getDeclaredField("a").getModifiers())
                && Class.forName("fm").getDeclaredField("a").getType() == boolean.class,
                "fm.a private boolean sleeping");
        ok(Modifier.isPrivate(Class.forName("fm").getDeclaredField("c").getModifiers())
                && Class.forName("fm").getDeclaredField("c").getType() == int.class,
                "fm.c private int sleepTimer");
        Field fmb = Class.forName("fm").getDeclaredField("b");
        ok(Modifier.isPrivate(fmb.getModifiers()) && fmb.getType() == Class.forName("ay"),
                "fm.b private ay bedChunkCoordinates");
        // 4) hx.a private hi[]（27 槽）；oy public int a/c + implements jp
        Field hxa = Class.forName("hx").getDeclaredField("a");
        ok(Modifier.isPrivate(hxa.getModifiers()) && hxa.getType().isArray()
                && hxa.getType().getComponentType() == Class.forName("hi"), "hx.a private hi[]");
        ok(Class.forName("hx").getSuperclass() == Class.forName("ma"), "hx extends ma");
        ok(Class.forName("jp").isAssignableFrom(Class.forName("hx")), "hx implements jp");
        ok(Class.forName("oy").getField("a").getType() == int.class, "oy.a public int");
        ok(Class.forName("oy").getField("c").getType() == int.class, "oy.c public int");
        ok(Class.forName("jp").isAssignableFrom(Class.forName("oy")), "oy implements jp");
        ok(Modifier.isPrivate(Class.forName("oy").getDeclaredField("h").getModifiers()), "oy.h private hi[]");
        // 5) eb 同字母异描述符共存 + 断代账：e(IIII)Z + e(III)I；d(IIII)Z 返回 boolean（1501 V）；
        //    j 字段 int + l()V/l(III)I 共存
        ok(Class.forName("eb").getMethod("e", int.class, int.class, int.class, int.class)
                .getReturnType() == boolean.class, "eb.e(IIII)Z setBlock");
        ok(Class.forName("eb").getMethod("e", int.class, int.class, int.class)
                .getReturnType() == int.class, "eb.e(III)I getMeta 共存");
        ok(Class.forName("eb").getMethod("d", int.class, int.class, int.class, int.class)
                .getReturnType() == boolean.class, "eb.d(IIII)Z setMetaSilent 返回 boolean（断代账）");
        ok(Class.forName("eb").getField("j").getType() == int.class, "eb.j public int difficulty");
        ok(Class.forName("eb").getMethod("l", int.class, int.class, int.class)
                .getReturnType() == int.class, "eb.l(III)I getLight 共存");
        ok(Class.forName("eb").getMethod("l").getReturnType() == void.class, "eb.l()V tick 共存");
        // 6) eb.w()Ldj 返回型 + eb.x()V public + eb.f()Z public + eb.t public boolean +
        //    eb.m public final sy + sy.c public boolean
        ok(Class.forName("eb").getMethod("w").getReturnType() == Class.forName("dj"), "eb.w()Ldj;");
        ok(Class.forName("eb").getMethod("x").getReturnType() == void.class, "eb.x()V public 旗标刷新");
        ok(Class.forName("eb").getMethod("f").getReturnType() == boolean.class, "eb.f()Z public");
        ok(Class.forName("eb").getField("t").getType() == boolean.class, "eb.t public boolean multiplayerWorld");
        Field ebM = Class.forName("eb").getField("m");
        ok(Modifier.isFinal(ebM.getModifiers()) && ebM.getType() == Class.forName("sy"), "eb.m public final sy");
        ok(Class.forName("sy").getField("c").getType() == boolean.class, "sy.c public boolean");
        // 7) 判决①负半轴 World 侧：eb 无任何 float 字段（B/C/D/E 雨强四槽零命中）
        for (Field f : Class.forName("eb").getDeclaredFields()) {
            ok(f.getType() != float.class, "eb no float field（判决①）");
        }
        // 8) cb 真 enum + a public static cb（sleepOkF 引用相等面）
        ok(Class.forName("cb").isEnum(), "cb isEnum");
        Field cbA = Class.forName("cb").getField("a");
        ok(Modifier.isStatic(cbA.getModifiers()) && cbA.getType() == Class.forName("cb"), "cb.a public static cb");
        // 9) ay (III)V public + 三 int public；pb aJ public double + b(DDDFF)V public；
        //    jm V public int；fm f public hh
        Class.forName("ay").getConstructor(int.class, int.class, int.class);
        checks++;
        ok(Class.forName("ay").getField("a").getType() == int.class, "ay.a public int");
        ok(Class.forName("pb").getField("aJ").getType() == double.class, "pb.aJ public double");
        ok(Class.forName("pb").getDeclaredMethod("b", double.class, double.class, double.class,
                float.class, float.class) != null, "pb.b(DDDFF)V");
        ok(Class.forName("jm").getField("V").getType() == int.class, "jm.V public int health");
        ok(Class.forName("fm").getField("f").getType() == Class.forName("hh"), "fm.f public hh");
        // 10) 睡眠方法形：fm.b(III)Lcb;（isEnum 门）+ fm.a(ZZZ)V + fm.M()Z + fm.N()Z（勘误件）
        ok(Class.forName("fm").getDeclaredMethod("b", int.class, int.class, int.class)
                .getReturnType() == Class.forName("cb"), "fm.b(III)Lcb;");
        ok(Class.forName("fm").getDeclaredMethod("a", boolean.class, boolean.class, boolean.class)
                .getReturnType() == void.class, "fm.a(ZZZ)V");
        ok(Class.forName("fm").getDeclaredMethod("M").getReturnType() == boolean.class, "fm.M()Z");
        ok(Class.forName("fm").getDeclaredMethod("N").getReturnType() == boolean.class, "fm.N()Z isPlayerFullyAsleep");
        ok(Class.forName("pb").getDeclaredMethod("U").getReturnType() == boolean.class, "pb.U()Z isEntityAlive");
        // 11) saveWorld 双参实体声明面 + teGet 返回型 ma + fg.c public static fg[]
        ok(Class.forName("eb").getDeclaredMethod("a", boolean.class, Class.forName("tw"))
                .getReturnType() == void.class, "eb.a(ZLtw;)V declared");
        ok(Class.forName("eb").getMethod("b", int.class, int.class, int.class)
                .getReturnType() == Class.forName("ma"), "eb.b(III)Lma; teGet");
        Field fgc = Class.forName("fg").getField("c");
        ok(Modifier.isStatic(fgc.getModifiers()) && fgc.getType().isArray()
                && fgc.getType().getComponentType() == Class.forName("fg"), "fg.c public static fg[]");
        Class.forName("fg").getDeclaredConstructor(int.class);
        checks++;
        // 12) 判决②群系下界：假件树零 tq/jj 群系件（WorldChunkManager 不建=UNSUPPORTED 自证）
        boolean noTq = false;
        try { Class.forName("tq"); } catch (ClassNotFoundException e) { noTq = true; }
        ok(noTq, "no tq fake（判决②）");
        // 13) jp 接口三方法形（invSizeM/invGetM/invSetM 消费面）
        ok(Class.forName("jp").isInterface(), "jp interface");
        ok(Class.forName("jp").getMethod("c_", int.class).getReturnType() == Class.forName("hi"), "jp.c_(I)Lhi;");
        // 14) hj.b static String(pb)（entityListLookupM 判据面）
        java.lang.reflect.Method hjB = Class.forName("hj").getDeclaredMethod("b", Class.forName("pb"));
        ok(Modifier.isStatic(hjB.getModifiers()) && hjB.getReturnType() == String.class,
                "hj.b static String(pb)");
        checks++;
        // 15) 继承链身份（pb←jm←fm；hx/oy←ma；hh implements jp）
        ok(Class.forName("fm").getSuperclass() == Class.forName("jm"), "fm extends jm");
        ok(Class.forName("jm").getSuperclass() == Class.forName("pb"), "jm extends pb");
        ok(Class.forName("jp").isAssignableFrom(Class.forName("hh")), "hh implements jp");

        System.out.println("A2Table1401Test PASS (" + checks + " checks)");
    }
}
