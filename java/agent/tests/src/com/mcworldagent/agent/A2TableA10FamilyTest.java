// [全覆盖批产 Alpha a1.0.x 子带批 2026-11-28 L-21] a1.0.1_01~a1.0.14-2 六版运行时
// JSON 转正对榫（B5 数据路线=registry/fingerprints/*.json mca-runtime-v1，零 Java 表；
// TinyAnchor specA10 直建+实 jar ASM 核验；a1.0.3=既有活体件不重复入列）
// [L-65 缺口批三波一波 2026-12-06 账本 §81] 扩 a1.0.2_01/a1.0.2_02/a1.0.5_01/
// a1.0.6/a1.0.7/a1.0.8_01/a1.0.9 七件（同 specA10 直建产线，a1.0.2 带 World
// 字母对 tiny 漂移=实 jar javap 手工重钉五槽）
// [L-65 缺口批三波二波 2026-12-06 账本 §82] 扩 a1.0.10~a1.0.17_04 十四件
// （同 specA10 直建产线；a1.0.16 实 jar World 同形 a1.0.15=retromcp tiny
// 实为 a1.0.16_01 映射，七槽手工重钉；a1.0.17_02 同法对 a1.0.17_03 布局
// 少一 protected int，六槽手工重钉；SIX 表加 worldTimeF/invSizeM 两列=
// a1.0.16_01+ 带 worldTimeF=c、a1.0.17 带 invSizeM=c 断代）
package com.mcworldagent.agent;

/**
 * a1.0.x 二十七版对榫：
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
     *  wtime, invSize, SAVE cls, LOAD cls, HUD cls, ctor cls}。 */
    static final String[][] SIX = {
        {"a1.0.1_01", "02c57723da508aab36455782904bfd6e3e1023e6", "au", "(Ljl;)V", "n", "j",
            "fo", "u", "f", "b", "a", "fi", "av", "gq", "fi"},
        {"a1.0.4", "e5838277b3bb193e58408713f1fc6e005c5f3c0c", "au", "(Ljp;)V", "q", "m",
            "fq", "x", "f", "b", "a", "fk", "ax", "gs", "fk"},
        {"a1.0.5", "fe189e91a3e7166d46fad8ce53ba0ce34b4c5f97", "z", "(Lla;)V", "q", "m",
            "ck", "D", "b", "b", "a", "cf", "y", "jl", "cf"},
        {"a1.0.6_01", "39b27a069c84f7cc9ec51016b04606287abe4510", "z", "(Llx;)V", "q", "m",
            "cl", "B", "b", "b", "a", "cf", "net/minecraft/client/Minecraft", "kf", "cf"},
        {"a1.0.6_03", "a7cff59dff577866bda2855a88381c9fb6167b50", "z", "(Llx;)V", "q", "m",
            "cl", "B", "b", "b", "a", "cf", "net/minecraft/client/Minecraft", "kf", "cf"},
        {"a1.0.14-2", "5f2965a915fa9f040e6f908cf64e1ee5ba1db44e", "z", "(Lnc;)V", "q", "m",
            "cq", "D", "b", "b", "a", "cj", "net/minecraft/client/Minecraft", "lf", "cj"},
        // ---- L-65 缺口批三波一波（账本 §81）七件 ----
        {"a1.0.2_01", "7457e763ad81eee1e63628d628647f53806dab7c", "au", "(Ljm;)V", "n", "j",
            "fo", "u", "f", "b", "a", "fi", "av", "gq", "fi"},
        {"a1.0.2_02", "4f9ce27cfc6394af533fde11a90b6a233dd908bf", "au", "(Ljm;)V", "p", "l",
            "fo", "u", "f", "b", "a", "fi", "av", "gq", "fi"},
        {"a1.0.5_01", "73f569bf5556580979606049204835ae1a54f04d", "z", "(Lld;)V", "q", "m",
            "ck", "D", "b", "b", "a", "cf", "y", "jn", "cf"},
        {"a1.0.6", "5f26478ce68ead9fc1e3557645ebbd4ce15434a6", "z", "(Llx;)V", "q", "m",
            "cl", "B", "b", "b", "a", "cf", "net/minecraft/client/Minecraft", "kf", "cf"},
        {"a1.0.7", "4432fd447b644b033499bd32f2c8441753ade34a", "z", "(Lmc;)V", "q", "m",
            "cn", "B", "b", "b", "a", "ch", "net/minecraft/client/Minecraft", "kj", "ch"},
        {"a1.0.8_01", "d8cf8d4bb7ef7e244c367966e859f9d5e4a3839d", "z", "(Lmf;)V", "q", "m",
            "co", "B", "b", "b", "a", "ci", "net/minecraft/client/Minecraft", "kl", "ci"},
        {"a1.0.9", "282a23b83310c1e56b46c6e7362dad6a1f448ca0", "z", "(Lmg;)V", "q", "m",
            "co", "B", "b", "b", "a", "ci", "net/minecraft/client/Minecraft", "km", "ci"},
        // ---- L-65 缺口批三波二波（账本 §82）十四件 ----
        {"a1.0.10", "f3ce3c8dade481981114ac0a59fe0b554504cd9a", "z", "(Lml;)V", "q", "m",
            "cp", "B", "b", "b", "a", "cj", "net/minecraft/client/Minecraft", "kr", "cj"},
        {"a1.0.11", "d7ceb02909d0e1031a99ff4d8053d3f4abfbb2da", "z", "(Lmu;)V", "q", "m",
            "cq", "C", "b", "b", "a", "cj", "net/minecraft/client/Minecraft", "kz", "cj"},
        {"a1.0.12", "7e66f054416d2a103417abab6fe1f426c9551e0e", "z", "(Lmu;)V", "q", "m",
            "cq", "C", "b", "b", "a", "cj", "net/minecraft/client/Minecraft", "la", "cj"},
        {"a1.0.13", "3ed66eb6ab40d3b71235c7fc1064575821ce1830", "z", "(Lmx;)V", "q", "m",
            "cq", "C", "b", "b", "a", "cj", "net/minecraft/client/Minecraft", "lb", "cj"},
        {"a1.0.13_01-1", "bb680bcaa6334c73d10bba7c7a29b4c112d4cdce", "z", "(Lmx;)V", "q", "m",
            "cq", "C", "b", "b", "a", "cj", "net/minecraft/client/Minecraft", "lb", "cj"},
        {"a1.0.13_01-2", "7d6efcd302b730c834a9d8040584bf71a7f97d02", "z", "(Lmx;)V", "q", "m",
            "cq", "C", "b", "b", "a", "cj", "net/minecraft/client/Minecraft", "lb", "cj"},
        {"a1.0.14-1", "439be76e595fa0850636bd2a2ba991b30c651c7f", "z", "(Lnc;)V", "q", "m",
            "cq", "D", "b", "b", "a", "cj", "net/minecraft/client/Minecraft", "lf", "cj"},
        {"a1.0.15", "03edaff812bedd4157a90877e779d7b7ecf78e97", "D", "(Lng;)V", "q", "m",
            "cq", "F", "b", "b", "a", "cj", "net/minecraft/client/Minecraft", "lj", "cj"},
        {"a1.0.16", "98ce80c7630ccb3bb38687ff98bfd18935d49a57", "D", "(Lnh;)V", "q", "m",
            "cq", "F", "b", "b", "a", "cj", "net/minecraft/client/Minecraft", "lk", "cj"},
        {"a1.0.16_01", "dafa923dfc1034c995380ff958dc4e3745001998", "D", "(Lnh;)V", "r", "n",
            "cq", "F", "b", "c", "a", "cj", "net/minecraft/client/Minecraft", "lk", "cj"},
        {"a1.0.16_02", "b45ada7f4f421298be217e805d2ccd41e3421c6a", "D", "(Lnh;)V", "r", "n",
            "cq", "F", "b", "c", "a", "cj", "net/minecraft/client/Minecraft", "lk", "cj"},
        {"a1.0.17_02", "39f20ee472a40322e034643a8d1668836f5052bd", "E", "(Lnr;)V", "s", "n",
            "ct", "G", "b", "c", "c", "cm", "net/minecraft/client/Minecraft", "lt", "cm"},
        {"a1.0.17_03", "d0bfecc9966d6106b304dd219cf73f5e6670203b", "E", "(Lnr;)V", "t", "o",
            "ct", "G", "b", "c", "c", "cm", "net/minecraft/client/Minecraft", "lt", "cm"},
        {"a1.0.17_04", "61cb4c717981f34bf90e8502d2eb8cf2aa6db0cd", "E", "(Lnr;)V", "t", "o",
            "ct", "G", "b", "c", "c", "cm", "net/minecraft/client/Minecraft", "lt", "cm"},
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
            eq(id + " hudPlayerF", "g", t.hudPlayerF);
            eq(id + " hudFontF", "o", t.hudFontF);
            eq(id + " hudSettingsF", "y", t.hudSettingsF);
            eq(id + " worldTimeF", r[9], t.worldTimeF);
            eq(id + " invSizeM", r[10], t.invSizeM);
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
            eq(id + " SAVE", r[11] + "|a|" + r[3], hook3(t.hookSpecs.get("SAVE_WORLD")));
            eq(id + " LOAD", r[12] + "|a|(L" + r[11] + ";Ljava/lang/String;)V",
                    hook3(t.hookSpecs.get("LOAD_WORLD")));
            eq(id + " RUN", r[12] + "|i|()V", hook3(t.hookSpecs.get("RUN_TICK")));
            eq(id + " HUD", r[13] + "|a|(FZII)V", hook3(t.hookSpecs.get("HUD_RENDER")));
            eq(id + " ctor", r[14] + "|<init>|(Ljava/io/File;Ljava/lang/String;)V",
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
        // gap265 收口批 a1.0.4 封装别名腿（账本二卷 §96）：betacraft 件 c4a1074d
        // 与官方 manifest 件 e5838277 375/375 class 逐字节全等=同代码异封装。
        VersionTable t104 = VersionRegistry.byVersionId("a1.0.4");
        ok(VersionRegistry.byJarSha1("c4a1074d4b82b4409cd58c7f9eab2023740c4488") == t104,
                "a1.0.4 BY_SHA1 alias c4a1074d same-object");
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
        // ---- 缺口批三波二波结构腿（账本 §82）----
        // a1.0.16 实 jar World 同形 a1.0.15（retromcp a1.0.16 tiny 实为
        // a1.0.16_01 构建映射，a1.0.2_01 一波先例）：七槽手工重钉互证。
        VersionTable w16 = VersionRegistry.byVersionId("a1.0.16");
        VersionTable w161 = VersionRegistry.byVersionId("a1.0.16_01");
        VersionTable w15 = VersionRegistry.byVersionId("a1.0.15");
        eq("a1.0.16 diff", "j", w16.difficultyF);
        eq("a1.0.16 plist", "i", w16.playerListF);
        eq("a1.0.16 wtime", "b", w16.worldTimeF);
        eq("a1.0.16 spawnXYZ", "mno", w16.spawnXF + w16.spawnYF + w16.spawnZF);
        eq("a1.0.16 rand", "q", w16.randSeedF);
        eq("a1.0.16/15 diff", w15.difficultyF, w16.difficultyF);
        eq("a1.0.16/15 plist", w15.playerListF, w16.playerListF);
        eq("a1.0.16/15 wtime", w15.worldTimeF, w16.worldTimeF);
        eq("a1.0.16/15 rand", w15.randSeedF, w16.randSeedF);
        eq("a1.0.16_01 diff", "k", w161.difficultyF);
        eq("a1.0.16_01 plist", "j", w161.playerListF);
        eq("a1.0.16_01 wtime", "c", w161.worldTimeF);
        eq("a1.0.16_01 spawnXYZ", "nop", w161.spawnXF + w161.spawnYF + w161.spawnZF);
        eq("a1.0.16_01 rand", "r", w161.randSeedF);
        // a1.0.17_02 实 jar World 比 a1.0.17_03 少一 protected int（同法判决）
        VersionTable w172 = VersionRegistry.byVersionId("a1.0.17_02");
        VersionTable w173 = VersionRegistry.byVersionId("a1.0.17_03");
        eq("a1.0.17_02 diff", "k", w172.difficultyF);
        eq("a1.0.17_02 plist", "j", w172.playerListF);
        eq("a1.0.17_02 spawnXYZ", "nop", w172.spawnXF + w172.spawnYF + w172.spawnZF);
        eq("a1.0.17_02 rand", "s", w172.randSeedF);
        eq("a1.0.17_03 diff", "l", w173.difficultyF);
        eq("a1.0.17_03 plist", "k", w173.playerListF);
        eq("a1.0.17_03 spawnXYZ", "opq", w173.spawnXF + w173.spawnYF + w173.spawnZF);
        eq("a1.0.17_03 rand", "t", w173.randSeedF);
        // 同形判决：13=13_01-1=13_01-2；16_01=16_02；17_03=17_04
        VersionTable w13 = VersionRegistry.byVersionId("a1.0.13");
        VersionTable w131 = VersionRegistry.byVersionId("a1.0.13_01-1");
        VersionTable w132 = VersionRegistry.byVersionId("a1.0.13_01-2");
        eq("13/13_01-1 saveDesc", w13.saveWorldDesc, w131.saveWorldDesc);
        eq("13/13_01-2 plist", w13.playerListF, w132.playerListF);
        eq("13/13_01-1 scatter", w13.scatterClassG, w131.scatterClassG);
        eq("13/13_01-2 entityType", w13.entityTypeM, w132.entityTypeM);
        VersionTable w162 = VersionRegistry.byVersionId("a1.0.16_02");
        eq("16_01/16_02 plist", w161.playerListF, w162.playerListF);
        eq("16_01/16_02 rand", w161.randSeedF, w162.randSeedF);
        VersionTable w174 = VersionRegistry.byVersionId("a1.0.17_04");
        eq("17_03/17_04 diff", w173.difficultyF, w174.difficultyF);
        eq("17_03/17_04 rand", w173.randSeedF, w174.randSeedF);
        // a1.0.5+ 带 playerListF=i 恒定（10~16 主件）+ 无 gate
        VersionTable w10 = VersionRegistry.byVersionId("a1.0.10");
        eq("a1.0.10 plist", "i", w10.playerListF);
        ok(w10.hudDebugGateF == null, "a1.0.10 gate null");
        // healthF 断代：14-1=z → 15=D → 17_02=E
        VersionTable w141 = VersionRegistry.byVersionId("a1.0.14-1");
        eq("a1.0.14-1 health", "z", w141.healthF);
        eq("a1.0.15 health", "D", w15.healthF);
        eq("a1.0.17_02 health", "E", w172.healthF);
        // 跨组隔离：激活 a1.0.5 后 a1.1 cn 零钩、自身 cf 命中
        HookTargets.activate("a1.0.5");
        ok(HookTargets.forClass("cf").length > 0, "a1.0.5 World hooked");
        ok(HookTargets.forClass("cn").length == 0, "a1.1 cn zero-hook");
        HookTargets.activate("a1.0.14-2");
        ok(HookTargets.forClass("cj").length > 0, "a1.0.14-2 World hooked");
        HookTargets.activate("a1.0.9");
        ok(HookTargets.forClass("ci").length > 0, "a1.0.9 World hooked");
        ok(HookTargets.forClass("cf").length == 0, "a1.0.9 cf zero-hook");
        HookTargets.activate("a1.0.17_02");
        ok(HookTargets.forClass("cm").length > 0, "a1.0.17_02 World hooked");
        ok(HookTargets.forClass("cj").length == 0, "a1.0.17_02 cj zero-hook");
        // 基线不回退：a1.0.3 既有活体件
        VersionTable t03 = VersionRegistry.byVersionId("a1.0.3");
        ok(t03 != null, "a1.0.3 present");
        eq("a1.0.3 setBlockM", "d", t03.setBlockM);
        System.out.println("A2TableA10FamilyTest PASS (" + checks + " checks)");
    }
}
