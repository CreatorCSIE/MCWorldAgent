// [B5-ARCHIVE 2026-11-25] headless test for b1.9-pre2 live-promotion batch; run via java/agent/tests/run.ps1
// [L-65 八刀 2026-12-06] build19pre2/TARGETS_19pre2 硬编码退役（账本 §74）——本测改轨运行时 JSON 对榫。
package com.mcworldagent.agent;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Map;

/**
 * b1.9-pre2 接入批验收（L-65 八刀改轨，账本 §74）：b1.9-pre2 运行时 JSON
 * （mca-runtime-v1）逐字段对榫——文件 ops/mobs/hooks vs 期望值 literal vs 登记表
 * （BY_ID/BY_SHA1 三路合榫）+ HookTargets.groupFor JSON 路消费腿。
 * 期望值=旧 mca-fingerprint-v1 草稿 capabilities 三面终账字面化
 * （46 OK/3 UNSUPPORTED ⇔ 槽 null 性由 unPairs/okPairs+nullSlots 双查覆盖，
 * setmeta/grow/genscatter 三 UNSUPPORTED 门槽 null 实形、TE 容器/sleep/xp/
 * hunger/gamemode/weather 面随带；mob 槽显式 null=EntityCreature vp abstract 判决）。
 * 断代钉值段=HANDOFF 钉死清单直查表字段，禁借 173/181 字母。
 * 假件实形访问位复核段=root19pre2 合成件反射，零改动保留。
 */
public class A2Table19pre2Test {

    private static int failures = 0;

    private static void ok(boolean c, String msg) {
        if (c) {
            System.out.println("  [ok] " + msg);
        } else {
            failures++;
            System.out.println("  [FAIL] " + msg);
        }
    }

    private static String str(Object o) {
        return A2TableTest.str(o);
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> obj(Object o) {
        return A2TableTest.obj(o);
    }

    /** JSON 值（String/Boolean/Number，测试侧解析器数字=Double）与表槽值等值归一比较。 */
    private static boolean same(Object jv, Object lv) {
        if (lv instanceof Integer && jv instanceof Number) {
            return ((Number) jv).intValue() == ((Integer) lv).intValue();
        }
        return jv != null && jv.equals(lv);
    }

    @SuppressWarnings("unchecked")
    public static void main(String[] args) throws Exception {
        String path = args.length > 0 ? args[0]
                : "E:/4k/github-projects/MCWorldAgent/java/agent/registry/fingerprints/b1.9-pre2.json";
        byte[] buf = java.nio.file.Files.readAllBytes(new java.io.File(path).toPath());
        Map<String, Object> j = obj(A2TableTest.parseJson(new String(buf, "UTF-8")));

        // ---- 0. 身份四锚（schema/versionId/family/SHA1 反查）----
        ok("mca-runtime-v1".equals(str(j.get("schema"))), "runtime schema");
        ok("b1.9-pre2".equals(str(j.get("versionId"))), "versionId");
        ok("G3".equals(str(j.get("family"))), "family G3");
        ok("b0d40cf43b625631af65e2a645c34b533251da0e".equals(str(j.get("jarSha1"))), "anchor sha");
        VersionTable bySha = VersionRegistry.byJarSha1(str(j.get("jarSha1")));
        ok(bySha != null && "b1.9-pre2".equals(bySha.versionId),
                "byJarSha1(b0d40cf4…)=b1.9-pre2（JSON 装载表，戒律 14 严格指纹反查）");
        ok(bySha == VersionRegistry.byVersionId("b1.9-pre2"), "BY_ID/BY_SHA1 same-object");
        ok(VersionRegistry.activate("b1.9-pre2"), "activate(b1.9-pre2)");
        VersionTable t = VersionRegistry.current();
        ok(t == bySha, "激活表==SHA1 反查表（同实例）");
        ok("G3".equals(t.family), "表 family=G3");

        // ---- 1. ops 全表逐槽对榫（113 键=表非 null 槽全谱，[§89] hudPaintY0=116/
        // [§89b] hudSeedPaint=false 入谱，文件==期望==表三路合榫）----
        Map<String, Object> ops = obj(j.get("ops"));
        ok(ops.size() == 113, "ops 113 keys got " + ops.size());
        int compared = 0;
        for (Object ko : ops.keySet()) {
            String key = (String) ko;
            ok(same(ops.get(key), slot(t, key)), "ops " + key);
            compared++;
        }
        ok(compared == 113, "113 slots compared got " + compared);

        // 断代关键槽复核（禁借 173/181 判决面——HANDOFF 钉死清单）
        ok("y".equals(t.getWorldInfoM), "getWorldInfoM=y（⚠️181=x 断代翻面）");
        ok("e".equals(t.worldTimeF) && "a".equals(t.randSeedF), "sx 时间/种子面 e/a");
        ok("b".equals(t.spawnXF) && "c".equals(t.spawnYF) && "d".equals(t.spawnZF), "sx 出生点面 b/c/d");
        ok("Z".equals(t.iframesF), "iframesF=Z heartsLife（⚠️181=aa 断代）");
        ok("a".equals(t.healthF), "healthF=a（⚠️181=bz——private 断代，见假件复核 2）");
        ok("c".equals(t.setPosRotM), "setPosRotM=c setLocationAndAngles（⚠️181=b 断代翻面）");
        ok("c".equals(t.setMetaSilentM), "setMetaSilentM=c 裸静默写（⚠️181=f WithNotify 断代翻面）");
        ok("o".equals(t.posXF) && "p".equals(t.posYF) && "q".equals(t.posZF), "pos 面 o/p/q（右移规律）");
        ok("r".equals(t.motXF) && "s".equals(t.motYF) && "t".equals(t.motZF), "mot 面 r/s/t");
        ok("u".equals(t.yawF) && "v".equals(t.pitchF), "look 面 u/v");
        ok("ar".equals(t.invF), "invF=ar（⚠️181=as 右移一位）");
        ok("e".equals(t.isDmgF), "isDmgF=e（⚠️181=d——private 断代，见假件复核 3）");
        ok("e".equals(t.itemsF), "itemsF=e（⚠️181=f 断代）");
        ok("i".equals(t.playerListF), "playerListF=i ✓同 181 字母");
        ok("r".equals(t.biomeNameF), "biomeNameF=r（⚠️181=vh.l 断代）");
        ok("lh".equals(t.entityClassG), "entityClassG=lh（⚠️撞车位 181 lh=EntityDamageSource）");
        ok("eq".equals(t.itemEntityG), "itemEntityG=eq（hl→ee→eq 断代）");
        ok("uk".equals(t.itemClassG), "itemClassG=uk（gm→sv→uk 断代）");
        ok("wd".equals(t.entityListClassG), "entityListClassG=wd（⚠️撞车位 181 wd=EntityLiving）");
        ok("b".equals(t.entityListLookupM), "entityListLookupM=b ✓同字母");
        ok("(Lpd;)V".equals(t.saveWorldDesc), "saveWorldDesc=(Lpd;)V（IProgressUpdate pd 断代）");
        ok("v".equals(t.difficultyF), "difficultyF=v ✓同 181 字母");
        ok("p".equals(t.entityListM) && "a".equals(t.spawnEntityM) && "b".equals(t.setEntityDeadM),
                "实体事件面 p/a/b ✓同 181");
        ok("i".equals(t.hudPlayerF) && "q".equals(t.hudFontF) && "z".equals(t.hudSettingsF),
                "HUD 链面 i/q/z（主类字段面 JSON 钉）");
        ok("E".equals(t.hudDebugGateF), "hudDebugGateF=E（gk.E=showDebugInfo tiny L3627）");
        ok(Boolean.FALSE.equals(t.hudXyzPaint), "hudXyzPaint=false（≥a1.2.3 边界线）");
        ok("aW".equals(t.xpF) && "aY".equals(t.xpLevelF) && "aX".equals(t.playerLevelF),
                "xp 三槽 aW/aY/aX（双 level 并存怪癖——181 aX/aY/aZ 整体不同）");
        ok("ax".equals(t.scoreF) && "aF".equals(t.xpCooldownF), "score/xpCooldown=ax/aF（181 ay/aG 断代）");
        ok("f".equals(t.addXpM) && "aL".equals(t.increaseLevelM), "addXpM=f/increaseLevelM=aL（留档面）");
        ok("bP".equals(t.effectsMapF) && "aG".equals(t.clearEffectsM), "effectsMapF=bP/clearEffectsM=aG（181 无清空面）");
        ok("afk".equals(t.potionEffectClassG) && "(III)V".equals(t.potionEffectCtorDesc), "afk ctor (III)V ✓历代同形");
        ok("vt".equals(t.potionClassG), "potionClassG=vt（MobEffectList 名=Potion 命名陷阱）");
        ok("bi".equals(t.xpOrbClassG), "xpOrbClassG=bi（留档，spawn 面后续批）");
        ok("av".equals(t.foodStatsM) && "la".equals(t.foodStatsClassG), "foodStatsM=av/la（⚠️181=at/kc 断代）");
        ok("a".equals(t.foodLevelF) && "b".equals(t.foodSatF) && "c".equals(t.foodExhaustF) && "d".equals(t.foodTimerF),
                "la 四槽 a/b/c/d ✓同 181 kc 字母");
        ok("p".equals(t.gameTypeF), "gameTypeF=p（sx=rl 字段字母全同判决兑现）");
        ok("o".equals(t.rainStrF) && "q".equals(t.thunderStrF), "rainStrF=o/thunderStrF=q ✓同 181 字母");
        ok(Boolean.TRUE.equals(t.capXp) && Boolean.TRUE.equals(t.capHunger)
                        && Boolean.TRUE.equals(t.capEffect) && Boolean.TRUE.equals(t.capGamemode)
                        && Boolean.TRUE.equals(t.capSleep) && Boolean.TRUE.equals(t.capWeather)
                        && Boolean.TRUE.equals(t.capPotionTest),
                "七能力闸全 TRUE（T7 容器/sleep 面+药水活测批转正）");

        // ---- 2. hooks 四节对榫=JSON 路（L-65 八刀：TARGETS_19pre2 退役，groupFor fromTable）----
        Map<String, Object> hooks = obj(j.get("hooks"));
        ok(hooks.size() == 4, "hooks 4 got " + hooks.size());
        HookTargets.activate("b1.9-pre2");
        HookTargets.Target[] grp = HookTargets.groupFor("b1.9-pre2");
        ok(grp != null && grp.length == 4, "groupFor JSON path 4 targets");
        String[][] hookTriples = {
            {"SAVE_WORLD", HookTargets.SAVE_WORLD, "ti"},
            {"LOAD_WORLD", HookTargets.LOAD_WORLD, "net/minecraft/client/Minecraft"},
            {"RUN_TICK", HookTargets.RUN_TICK, "net/minecraft/client/Minecraft"},
            {"HUD_RENDER", HookTargets.HUD_RENDER, "adm"},
        };
        int hooksCmp = 0;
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
            ok(("json:b1.9-pre2:" + hookTriples[i][0]).equals(tg.label), tg.hookId + " json label");
            hooksCmp++;
        }
        ok(hooksCmp == 4, "hooks 对榫计数=4（四项全中纪律） 实=" + hooksCmp);
        ok(hooks.get("WORLD_CTOR") == null, "no WORLD_CTOR hook（173/181 先例，dir 面走 cmd=）");
        ok(HookTargets.forClass("ti").length == 1, "forClass(ti)=1（save 包装 ENTRY）");

        // ---- 3. mobs 顶层八键对榫（mob 显式 null 判决面：vp EntityCreature abstract）----
        Map<String, Object> mobs = obj(j.get("mobs"));
        ok(mobs.size() == 8, "mobs 8 keys got " + mobs.size());
        String[] mobKeys = {"pig", "sheep", "creeper", "skeleton", "zombie", "spider", "tnt", "giant"};
        for (int i = 0; i < mobKeys.length; i++) {
            ok(same(mobs.get(mobKeys[i]), t.mobClasses.get(mobKeys[i])),
                    "mobs " + mobKeys[i] + " JSON=" + mobs.get(mobKeys[i])
                    + " 表=" + t.mobClasses.get(mobKeys[i]));
        }
        ok(t.mobClasses.get("mob") == null, "mob 泛用基类槽 null（el181-1 判决延续）");

        // ---- 4. capabilities 字面化对偶全检（46 OK/3 UNSUPPORTED，旧锚件 caps 段随退役字面化）----
        String[][] unPairs = {
            {"setmeta", "observersF"},   // 转正批判决修正：三件套未钉=181 同判；
                                         // T7 根因实锤=pre2 World 无 observers 字段（通知机制断代）
            {"grow", "idCrops"},
            {"genscatter", "scatterClassG"}, // T7 根因：dm=WorldGenMinable ctor(II)V 非 (I)V，
                                             // 0327 椭球影响盒配方结构失效
        };
        for (int i = 0; i < unPairs.length; i++) {
            ok(slot(t, unPairs[i][1]) == null, unPairs[i][0] + "=UNSUPPORTED 门槽 " + unPairs[i][1] + " null");
        }
        String[][] okPairs = {
            {"place", "setBlockM"}, {"dig", "setBlockM"}, {"getblock", "getBlockM"},
            {"getblocks", "getBlockM"}, {"fill", "setBlockM"}, {"replace", "setBlockM"},
            {"getmeta", "getMetaM"}, {"getlight", "getLightM"}, {"getinfo", "worldTimeF"},
            {"settime", "worldTimeF"}, {"setspawn", "spawnXF"}, {"save", "saveWorldM"},
            {"tp", "setPosRotM"}, {"setlook", "yawF"}, {"setmotion", "motXF"},
            {"getplayer", "healthF"}, {"sethealth", "healthF"}, {"give", "addStackM"},
            {"inv", "invF"}, {"setarmor", "invArmorF"}, {"clearinv", "invMainF"},
            {"spawn", "spawnEntityM"}, {"drop", "itemEntityG"}, {"explode", "explodeM"},
            {"clear", "setEntityDeadM"}, {"entitylist", "entityListM"}, {"playsound", "playSoundM"},
            {"getbiome", "biomeWcmM"}, {"invulnerable", "iframesF"}, {"kill", "setEntityDeadM"},
            {"clone", "getBlockM"}, {"setdifficulty", "difficultyF"},
            {"weather", "rainStrF"}, {"setxp", "xpF"}, {"giveeffect", "addEffectM"},
            {"removeeffect", "removeEffectM"}, {"sethunger", "foodStatsM"},
            {"setgamemode", "gameTypeF"}, {"getxp", "xpLevelF"}, {"gethunger", "foodSatF"},
            {"getchest", "invSizeM"}, {"setchest", "invGetM"},
            {"getfurnace", "teBurnF"}, {"setfurnace", "teCookF"},
        };
        for (int i = 0; i < okPairs.length; i++) {
            ok(slot(t, okPairs[i][1]) != null, okPairs[i][0] + "=OK 门槽 " + okPairs[i][1] + " 非 null");
        }
        ok(unPairs.length == 3 && okPairs.length == 44, "对偶断言计数 un=3/ok=44（listops 恒真面另计）");

        // ---- 5. null 槽复核（档位一缺失面=8 槽，与 4 段门槽 null 腿双查）----
        String[] nullSlots = {"light6M", "observersF", "scatterClassG", "entityTypeM",
                "idCrops", "idSapling", "cropsRipeMeta", "playerF"};
        for (int i = 0; i < nullSlots.length; i++) {
            ok(slot(t, nullSlots[i]) == null, "null 槽 " + nullSlots[i]);
            ok(!ops.containsKey(nullSlots[i]), "null 槽 " + nullSlots[i] + " 不入 ops 键谱");
        }

        // ---- 6. 假件实形复核（钉表纪律：private 就 private，防假绿）----
        // 1) WorldInfo=sx 六槽 private（time/seed/spawn×3/gameType）
        String[] sxPriv = {"a", "e", "b", "c", "d", "p"};
        for (int i = 0; i < sxPriv.length; i++) {
            Field f = Class.forName("sx").getDeclaredField(sxPriv[i]);
            ok(Modifier.isPrivate(f.getModifiers()), "sx." + sxPriv[i] + " private（javap 实锤）");
        }
        // 2) EntityLiving=xx.a=health **private**（断代访问位翻面主证）
        Field hA = Class.forName("xx").getDeclaredField("a");
        ok(Modifier.isPrivate(hA.getModifiers()), "xx.a health private（WorldOps 回退消费面）");
        ok(!Modifier.isStatic(hA.getModifiers()), "xx.a 非 static（实例字段）");
        // 3) ItemStack=wc.e=itemDamage **private**（b1.2_02 同配方消费面）
        Field wcE = Class.forName("wc").getDeclaredField("e");
        ok(Modifier.isPrivate(wcE.getModifiers()), "wc.e dmg private");
        // 4) Entity=lh.G=isDead boolean / lh.Z=heartsLife int
        Field g = Class.forName("lh").getField("G");
        ok(g.getType() == boolean.class, "lh.G isDead boolean ✓");
        Field z = Class.forName("lh").getField("Z");
        ok(z.getType() == int.class, "lh.Z heartsLife int ✓（iframesF 主证）");
        // 5) save 包装 ti.a(Lpd;)V public
        java.lang.reflect.Method sw = Class.forName("ti").getMethod("a", Class.forName("pd"));
        ok(Modifier.isPublic(sw.getModifiers()), "ti.a(Lpd;)V public（SAVE_WORLD 注入位）");
        // 6) getWorldInfoM 面 ti.y()Lsx public
        java.lang.reflect.Method gy = Class.forName("ti").getMethod("y");
        ok(gy.getReturnType() == Class.forName("sx"), "ti.y()Lsx ✓（getWorldInfoM=y 主证）");
        // 7) biome 三锚链：ti.a()Loz→oz.a(II)Lwz→wz.r String
        java.lang.reflect.Method gwcm = Class.forName("ti").getMethod("a");
        ok(gwcm.getReturnType() == Class.forName("oz"), "ti.a()Loz ✓（无参唯一）");
        java.lang.reflect.Method bat = Class.forName("oz").getMethod("a", int.class, int.class);
        ok(bat.getReturnType() == Class.forName("wz"), "oz.a(II)Lwz ✓");
        Field bnm = Class.forName("wz").getField("r");
        ok(bnm.getType() == String.class, "wz.r biomeName String ✓（⚠️181=vh.l）");
        // 8) explode 返回 Explosion(abf)
        java.lang.reflect.Method ex = Class.forName("ti").getMethod("a",
                Class.forName("lh"), double.class, double.class, double.class, float.class);
        ok(ex.getReturnType() == Class.forName("abf"), "ti.a(Llh;DDDF)Labf ✓");
        // 9) TNT=abg 构造 (ti,DDD)V 在位、(ti,FFF)V 缺席
        Class<?> ze = Class.forName("abg");
        ze.getConstructor(Class.forName("ti"), double.class, double.class, double.class);
        boolean zeFff = false;
        try {
            ze.getConstructor(Class.forName("ti"), float.class, float.class, float.class);
            zeFff = true;
        } catch (NoSuchMethodException e) {
            // 预期：FFF 断代延续
        }
        ok(!zeFff, "abg 无 (ti,FFF)V（DDD fallback 前提实锤）");
        // 22) T7 容器面访问位（dump L635/L3896 双源实形）：acb public int a/b/c+
        // private wc[] d；fv **boolean a 撞 teBurnF**+private wc[] p；e_ 方法在位
        Field acbA = Class.forName("acb").getField("a");
        ok(acbA.getType() == int.class && Modifier.isPublic(acbA.getModifiers()),
                "acb.a furnaceBurnTime public int（0327 private f 双断代）");
        ok(Modifier.isPrivate(Class.forName("acb").getDeclaredField("d").getModifiers()),
                "acb.d items private wc[]");
        Field fvA = Class.forName("fv").getField("a");
        ok(fvA.getType() == boolean.class, "fv.a boolean 撞 teBurnF=a（int 门消费面钉）");
        java.lang.reflect.Method eGet = Class.forName("acb").getMethod("e_", int.class);
        ok(eGet.getReturnType() == Class.forName("wc"), "acb.e_(I)Lwc; 尾下划线字母实形");
        // 10) ItemStack=wc 无 (II)V、(III)V 在位（newStack 等价配方前提）
        Class<?> ul = Class.forName("wc");
        boolean ul2 = false;
        try {
            ul.getConstructor(int.class, int.class);
            ul2 = true;
        } catch (NoSuchMethodException e) {
            // 预期：(II)V 缺席延续
        }
        ok(!ul2, "wc 无 (II)V（newStack 等价配方前提）");
        ul.getConstructor(int.class, int.class, int.class);
        ok(true, "wc (III)V 在位");
        // 11) EntityPlayer=uo **abstract** + 活体玩家真身 sd concrete（断代主证）
        ok(Modifier.isAbstract(Class.forName("uo").getModifiers()), "uo EntityPlayer abstract");
        ok(!Modifier.isAbstract(Class.forName("sd").getModifiers()), "sd EntityPlayerSP concrete");
        ok(Class.forName("lh").isAssignableFrom(Class.forName("sd")), "sd instanceof lh");
        // 12) EntityCreature=vp abstract（mob UNSUPPORTED 判决面）
        ok(Modifier.isAbstract(Class.forName("vp").getModifiers()), "vp EntityCreature abstract");
        // 13) setMetaSilent 主写面 c(IIII)Z + 同形陷阱群 d/e/f 在位
        Class<?> wcW = Class.forName("ti");
        java.lang.reflect.Method cSilent = wcW.getMethod("c", int.class, int.class, int.class, int.class);
        ok(cSilent.getReturnType() == boolean.class, "ti.c(IIII)Z 主写面 ✓");
        java.lang.reflect.Method fNotify = wcW.getMethod("f", int.class, int.class, int.class, int.class);
        ok(fNotify.getReturnType() == void.class, "ti.f(IIII)V WithNotify decoy ✓");
        wcW.getMethod("d", int.class, int.class, int.class, int.class);
        wcW.getMethod("e", int.class, int.class, int.class, int.class);
        ok(true, "ti d(IIII)Z/e(IIII)Z 同形陷阱在位");
        // 14) setPosRot 主写面 c(DDDFF)V + b decoy 在位
        Class<?> lhC = Class.forName("lh");
        lhC.getMethod("c", double.class, double.class, double.class, float.class, float.class);
        lhC.getMethod("b", double.class, double.class, double.class, float.class, float.class);
        ok(true, "lh c(DDDFF)V 主写 + b(DDDFF)V decoy ✓（断代翻面实形）");
        // 15) getFoodStats 面 uo.av()Lla public
        java.lang.reflect.Method gf = Class.forName("uo").getMethod("av");
        ok(gf.getReturnType() == Class.forName("la") && Modifier.isPublic(gf.getModifiers()),
                "uo.av()Lla public ✓（foodStatsM=av 主证）");
        // 16) la 字段面 a/b private（181 kc 同形）
        Field laA = Class.forName("la").getDeclaredField("a");
        Field laB = Class.forName("la").getDeclaredField("b");
        ok(Modifier.isPrivate(laA.getModifiers()) && laA.getType() == int.class, "la.a foodLevel private int");
        ok(Modifier.isPrivate(laB.getModifiers()) && laB.getType() == float.class, "la.b saturation private float");
        // 17) GuiIngame=adm 构造 (Minecraft)V + a(FZII)V 在位
        Class.forName("adm").getConstructor(Class.forName("net.minecraft.client.Minecraft"));
        Class.forName("adm").getMethod("a", float.class, boolean.class, int.class, int.class);
        ok(true, "adm (Minecraft)V + a(FZII)V ✓");
        // 18) GameSettings=gk.E public boolean
        Field gkE = Class.forName("gk").getField("E");
        ok(gkE.getType() == boolean.class && Modifier.isPublic(gkE.getModifiers()), "gk.E showDebugInfo public boolean ✓");
        // 19) EntityList=wd.b(lh)String static
        java.lang.reflect.Method wdB = Class.forName("wd").getMethod("b", lhC);
        ok(Modifier.isStatic(wdB.getModifiers()) && wdB.getReturnType() == String.class, "wd.b(lh)String static ✓");
        // 20) Item=uk.e public static uk[]
        Field ukE = Class.forName("uk").getField("e");
        ok(Modifier.isStatic(ukE.getModifiers()) && ukE.getType() == Class.forName("[Luk;"), "uk.e public static uk[] ✓");
        // 21) InventoryPlayer=vz 三面 public
        Class.forName("vz").getField("a");
        Class.forName("vz").getField("b");
        Class.forName("vz").getField("c");
        ok(true, "vz a/b/c public（main/armor/cur）✓");

        System.out.println("A2Table19pre2Test: " + (failures == 0 ? "PASS" : failures + " FAILURES"));
        if (failures != 0) {
            System.exit(1);
        }
    }

    private static Object slot(VersionTable t, String key) {
        try {
            Field f = VersionTable.class.getField(key);
            return f.get(t);
        } catch (ReflectiveOperationException e) {
            return null;
        }
    }
}
