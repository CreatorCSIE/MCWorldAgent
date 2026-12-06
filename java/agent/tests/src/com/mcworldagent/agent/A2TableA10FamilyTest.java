// [全覆盖批产 Alpha a1.0.x 子带批 2026-11-28 L-21] a1.0.1_01~a1.0.14-2 六版运行时
// JSON 转正对榫（B5 数据路线=registry/fingerprints/*.json mca-runtime-v1，零 Java 表；
// TinyAnchor specA10 直建+实 jar ASM 核验；a1.0.3=既有活体件不重复入列）
// [L-65 缺口批三波一波 2026-12-06 账本 §81] 扩 a1.0.2_01/a1.0.2_02/a1.0.5_01/
// a1.0.6/a1.0.7/a1.0.8_01/a1.0.9 七件（同 specA10 直建产线，a1.0.2 带 World
// 字母对 tiny 漂移=实 jar javap 手工重钉五槽）
package com.mcworldagent.agent;

/**
 * a1.0.x 十三版对榫：
 * 1. 注册三态（BY_ID/BY_SHA1+activate，sha=在库 jar 实算）；
 * 2. ops 关键槽钉值（带判决=setBlockM d/getBlockM a/getMetaM e/worldTime b/
 *    hud 三槽 g/o/y 恒定；healthF au→z 断代（1.0.4→1.0.5）；saveWorldDesc
 *    NBTBase 字母逐版漂移 jl/jp/la/lx/nc；scatter=WorldGenMinable 逐版）；
 * 3. hooks 五元组（SAVE=World.a(LNBTBase;)V public、LOAD/RUN 宿主 av/ax/y/
 *    Minecraft 恒等名断代腿、HUD a(FZII)V EXIT、WORLD_CTOR (File,String)）；
 * 4. mobs 9 键在册（含 mob 基类）；
 * 5. a1.0.6_01=6_03 全等（同映射两构建）；
 * 6. a1.0.1_01 playerListF=null 结构缺位腿（树证无 playerEntities 字段）；
 * 7. 跨组隔离+基线不回退（a1.0.3 既有件优先）。
 */
public class A2TableA10FamilyTest {
    static int checks = 0;

    static void ok(boolean c, String n) {
        checks++;
        if (!c) {
            System.out.println("FAIL: " + n);
            throw new RuntimeException("check failed: " + n);
        }
    }

    static void eq(String n, Object a, Object b) {
        ok(a == null ? b == null : a.equals(b), n + " expected=" + a + " actual=" + b);
    }

    /** {id, sha, health, saveD, rand, spawnX, scatter, etype, teBurn,
     *  SAVE cls, LOAD cls, HUD cls, ctor cls}。 */
    static final String[][] SIX = {
        {"a1.0.1_01", "02c57723da508aab36455782904bfd6e3e1023e6", "au", "(Ljl;)V", "n", "j",
            "fo", "u", "f", "fi", "av", "gq", "fi"},
        {"a1.0.4", "e5838277b3bb193e58408713f1fc6e005c5f3c0c", "au", "(Ljp;)V", "q", "m",
            "fq", "x", "f", "fk", "ax", "gs", "fk"},
        {"a1.0.5", "fe189e91a3e7166d46fad8ce53ba0ce34b4c5f97", "z", "(Lla;)V", "q", "m",
            "ck", "D", "b", "cf", "y", "jl", "cf"},
        {"a1.0.6_01", "39b27a069c84f7cc9ec51016b04606287abe4510", "z", "(Llx;)V", "q", "m",
            "cl", "B", "b", "cf", "net/minecraft/client/Minecraft", "kf", "cf"},
        {"a1.0.6_03", "a7cff59dff577866bda2855a88381c9fb6167b50", "z", "(Llx;)V", "q", "m",
            "cl", "B", "b", "cf", "net/minecraft/client/Minecraft", "kf", "cf"},
        {"a1.0.14-2", "5f2965a915fa9f040e6f908cf64e1ee5ba1db44e", "z", "(Lnc;)V", "q", "m",
            "cq", "D", "b", "cj", "net/minecraft/client/Minecraft", "lf", "cj"},
        // ---- L-65 缺口批三波一波（账本 §81）七件 ----
        {"a1.0.2_01", "7457e763ad81eee1e63628d628647f53806dab7c", "au", "(Ljm;)V", "n", "j",
            "fo", "u", "f", "fi", "av", "gq", "fi"},
        {"a1.0.2_02", "4f9ce27cfc6394af533fde11a90b6a233dd908bf", "au", "(Ljm;)V", "p", "l",
            "fo", "u", "f", "fi", "av", "gq", "fi"},
        {"a1.0.5_01", "73f569bf5556580979606049204835ae1a54f04d", "z", "(Lld;)V", "q", "m",
            "ck", "D", "b", "cf", "y", "jn", "cf"},
        {"a1.0.6", "5f26478ce68ead9fc1e3557645ebbd4ce15434a6", "z", "(Llx;)V", "q", "m",
            "cl", "B", "b", "cf", "net/minecraft/client/Minecraft", "kf", "cf"},
        {"a1.0.7", "4432fd447b644b033499bd32f2c8441753ade34a", "z", "(Lmc;)V", "q", "m",
            "cn", "B", "b", "ch", "net/minecraft/client/Minecraft", "kj", "ch"},
        {"a1.0.8_01", "d8cf8d4bb7ef7e244c367966e859f9d5e4a3839d", "z", "(Lmf;)V", "q", "m",
            "co", "B", "b", "ci", "net/minecraft/client/Minecraft", "kl", "ci"},
        {"a1.0.9", "282a23b83310c1e56b46c6e7362dad6a1f448ca0", "z", "(Lmg;)V", "q", "m",
            "co", "B", "b", "ci", "net/minecraft/client/Minecraft", "km", "ci"},
    };

    static String hook3(String flat) {
        String[] p = flat.split("\\|");
        return p[0] + "|" + p[1] + "|" + p[2];
    }

    public static void main(String[] args) {
        for (int i = 0; i < SIX.length; i++) {
            String[] r = SIX[i];
            String id = r[0];
            VersionTable t = VersionRegistry.byVersionId(id);
            ok(t != null, id + " BY_ID");
            eq(id + " sha", r[1], t.jarSha1);
            eq(id + " family", "G3", t.family);
            ok(VersionRegistry.byJarSha1(r[1]) == t, id + " BY_SHA1 same-object");
            ok(VersionRegistry.activate(id), id + " activate");
            eq(id + " current", id, VersionRegistry.currentVersionId());
            // ops 恒定面
            eq(id + " setBlockM", "d", t.setBlockM);
            eq(id + " getBlockM", "a", t.getBlockM);
            eq(id + " getMetaM", "e", t.getMetaM);
            eq(id + " worldTimeF", "b", t.worldTimeF);
            eq(id + " hudPlayerF", "g", t.hudPlayerF);
            eq(id + " hudFontF", "o", t.hudFontF);
            eq(id + " hudSettingsF", "y", t.hudSettingsF);
            eq(id + " invSizeM", "a", t.invSizeM);
            // ops 断代面
            eq(id + " healthF", r[2], t.healthF);
            eq(id + " saveWorldDesc", r[3], t.saveWorldDesc);
            eq(id + " saveWorldM", "a", t.saveWorldM);
            eq(id + " randSeedF", r[4], t.randSeedF);
            eq(id + " spawnXF", r[5], t.spawnXF);
            eq(id + " scatterClassG", r[6], t.scatterClassG);
            eq(id + " entityTypeM", r[7], t.entityTypeM);
            eq(id + " teBurnF", r[8], t.teBurnF);
            // hooks 五元组
            eq(id + " SAVE", r[9] + "|a|" + r[3], hook3(t.hookSpecs.get("SAVE_WORLD")));
            eq(id + " LOAD", r[10] + "|a|(L" + r[9] + ";Ljava/lang/String;)V",
                    hook3(t.hookSpecs.get("LOAD_WORLD")));
            eq(id + " RUN", r[10] + "|i|()V", hook3(t.hookSpecs.get("RUN_TICK")));
            eq(id + " HUD", r[11] + "|a|(FZII)V", hook3(t.hookSpecs.get("HUD_RENDER")));
            eq(id + " ctor", r[12] + "|<init>|(Ljava/io/File;Ljava/lang/String;)V",
                    hook3(t.hookSpecs.get("WORLD_CTOR")));
            eq(id + " hookSpecs size", Integer.valueOf(5), Integer.valueOf(t.hookSpecs.size()));
            // mobs 9 键
            eq(id + " mobs size", Integer.valueOf(9), Integer.valueOf(t.mobClasses.size()));
            ok(t.mobClasses.get("pig") != null && t.mobClasses.get("mob") != null
                    && t.mobClasses.get("tnt") != null && t.mobClasses.get("giant") != null,
                    id + " mobs non-null");
        }
        // a1.0.1_01 结构缺位腿（树证无 playerEntities）
        VersionTable t11 = VersionRegistry.byVersionId("a1.0.1_01");
        ok(t11.playerListF == null, "a1.0.1_01 playerListF null structural");
        ok(VersionRegistry.byVersionId("a1.0.4").playerListF.equals("i"), "a1.0.4 playerListF i");
        // ---- 缺口批三波一波结构腿（账本 §81）----
        // a1.0.2 带无 playerEntities List（WorldOps 档位三消费=List 强转，
        // playerEntity eu 单字段不可钉）；hudDebugGateF=d 随 a1.0.3 先例。
        VersionTable u01 = VersionRegistry.byVersionId("a1.0.2_01");
        VersionTable u02 = VersionRegistry.byVersionId("a1.0.2_02");
        ok(u01.playerListF == null && u02.playerListF == null, "a1.0.2 带 playerListF null");
        eq("a1.0.2_01 gate", "d", u01.hudDebugGateF);
        eq("a1.0.2_02 gate", "d", u02.hudDebugGateF);
        // a1.0.2_01 World 字母对 0.2_02 漂移带（rand n/j vs p/l）
        eq("a1.0.2_01 rand", "n", u01.randSeedF);
        eq("a1.0.2_02 rand", "p", u02.randSeedF);
        eq("a1.0.2_01 spawnX", "j", u01.spawnXF);
        eq("a1.0.2_02 spawnX", "l", u02.spawnXF);
        eq("a1.0.2_01 entityListM", "j", u01.entityListM);
        eq("a1.0.2_02 entityListM", "k", u02.entityListM);
        // a1.0.5+ 带 playerListF=i、无 gate
        VersionTable v51 = VersionRegistry.byVersionId("a1.0.5_01");
        eq("a1.0.5_01 playerListF", "i", v51.playerListF);
        ok(v51.hudDebugGateF == null, "a1.0.5_01 gate null");
        // a1.0.6=a1.0.6_01 同表（classlist 同形 61 字节漂移不改字母）
        VersionTable v6 = VersionRegistry.byVersionId("a1.0.6");
        VersionTable v601 = VersionRegistry.byVersionId("a1.0.6_01");
        eq("a1.0.6/6_01 setBlockM", v601.setBlockM, v6.setBlockM);
        eq("a1.0.6/6_01 healthF", v601.healthF, v6.healthF);
        eq("a1.0.6/6_01 saveWorldDesc", v601.saveWorldDesc, v6.saveWorldDesc);
        eq("a1.0.6/6_01 scatter", v601.scatterClassG, v6.scatterClassG);
        eq("a1.0.6/6_01 entityClassG", v601.entityClassG, v6.entityClassG);
        eq("a1.0.6/6_01 giant", v601.mobClasses.get("giant"), v6.mobClasses.get("giant"));
        // a1.0.6_01=6_03 全等（同映射两构建）
        VersionTable a = VersionRegistry.byVersionId("a1.0.6_01");
        VersionTable b = VersionRegistry.byVersionId("a1.0.6_03");
        eq("6_01/6_03 setBlockM", a.setBlockM, b.setBlockM);
        eq("6_01/6_03 healthF", a.healthF, b.healthF);
        eq("6_01/6_03 saveWorldDesc", a.saveWorldDesc, b.saveWorldDesc);
        eq("6_01/6_03 scatter", a.scatterClassG, b.scatterClassG);
        // 跨组隔离：激活 a1.0.5 后 a1.1 cn 零钩、自身 cf 命中
        HookTargets.activate("a1.0.5");
        ok(HookTargets.forClass("cf").length > 0, "a1.0.5 World hooked");
        ok(HookTargets.forClass("cn").length == 0, "a1.1 cn zero-hook");
        HookTargets.activate("a1.0.14-2");
        ok(HookTargets.forClass("cj").length > 0, "a1.0.14-2 World hooked");
        HookTargets.activate("a1.0.9");
        ok(HookTargets.forClass("ci").length > 0, "a1.0.9 World hooked");
        ok(HookTargets.forClass("cf").length == 0, "a1.0.9 cf zero-hook");
        // 基线不回退：a1.0.3 既有活体件
        VersionTable t03 = VersionRegistry.byVersionId("a1.0.3");
        ok(t03 != null, "a1.0.3 present");
        eq("a1.0.3 setBlockM", "d", t03.setBlockM);
        System.out.println("A2TableA10FamilyTest PASS (" + checks + " checks)");
    }
}
