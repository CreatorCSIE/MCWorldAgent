// [全覆盖批产 Infdev 早期段批 2026-11-28 L-20] inf-20100413~0420 四版运行时 JSON
// 转正对榫（B5 数据路线=registry/fingerprints/*.json mca-runtime-v1，零 Java 表；
// TinyAnchor 直建+实 jar ASM 核验；0327=L-65 JSON 基线不重复入列；
// 0227-0325 六件=结构断代留案：worldTime int/spawn float/setBlock 6 参形/
// saveWorld+EntityList tiny 无名，B5 ops 语义面不承载，见 plan.md L-20 详账）
package com.mcworldagent.agent;

/**
 * Infdev 早期段四版对榫：
 * 1. 注册三态（BY_ID/BY_SHA1+activate，sha=在库 jar 实算）；
 * 2. ops 关键槽钉值（带判决=0413/0414 同形、0415/0420 同形：worldTime c→b
 *    回移、spawn h/i/j→g/h/i 左移、health X 恒定、saveWorld (Z)V 恒定）；
 * 3. hooks 六元组（SAVE/LOAD/RUN 四版同形=g|a|(Z)V + client/d 两参 changeWorld2
 *    + client/d h()V；HUD=c/m→c/n 断代腿；早期段无 WORLD_CTOR 钩=四钩）；
 * 4. mobs 8 键在册（tnt=EntityTNT、giant=EntityGiant 别名断代腿）；
 * 5. 跨组隔离（激活早期版后 alpha cn 零钩、自身 World g 命中）；
 * 6. 基线不回退腿（0327=L-65 JSON 件，硬编码已退役）。
 */
public class A2TableInfdevEarlyTest {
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

    /** {id, sha, setB, health, rand, time, spawnX, HUD 类, RUN 名}。 */
    static final String[][] FOUR = {
        {"inf-20100413", "7b39167f14d9f0ce7af6819433856be7b82d2412",
            "c", "X", "y", "c", "h", "net/minecraft/client/c/m", "h"},
        {"inf-20100414", "86dd3b1558352b38d4d15c7ec51b9131bd7aed4b",
            "c", "X", "y", "c", "h", "net/minecraft/client/c/m", "h"},
        {"inf-20100415", "a91c9d8e0184eda610213b1a5425fbfa078cb191",
            "c", "X", "y", "b", "g", "net/minecraft/client/c/n", "h"},
        {"inf-20100420", "27010a5137abd2c8d8df85e99c14f5406ec197b3",
            "c", "X", "y", "b", "g", "net/minecraft/client/c/n", "h"},
    };

    static String hook3(String flat) {
        String[] p = flat.split("\\|");
        return p[0] + "|" + p[1] + "|" + p[2];
    }

    public static void main(String[] args) {
        for (int i = 0; i < FOUR.length; i++) {
            String[] r = FOUR[i];
            String id = r[0];
            VersionTable t = VersionRegistry.byVersionId(id);
            ok(t != null, id + " BY_ID");
            eq(id + " sha", r[1], t.jarSha1);
            eq(id + " family", "G2", t.family);
            ok(VersionRegistry.byJarSha1(r[1]) == t, id + " BY_SHA1 same-object");
            ok(VersionRegistry.activate(id), id + " activate");
            eq(id + " current", id, VersionRegistry.currentVersionId());
            // ops 钉值
            eq(id + " setBlockM", r[2], t.setBlockM);
            eq(id + " getBlockM", "a", t.getBlockM);
            eq(id + " getMetaM", "d", t.getMetaM);
            eq(id + " teGetM", "i", t.teGetM);
            eq(id + " healthF", r[3], t.healthF);
            eq(id + " saveWorldM", "a", t.saveWorldM);
            eq(id + " saveWorldDesc", "(Z)V", t.saveWorldDesc);
            eq(id + " randSeedF", r[4], t.randSeedF);
            eq(id + " worldTimeF", r[5], t.worldTimeF);
            eq(id + " entityListM", "j", t.entityListM);
            eq(id + " spawnXF", r[6], t.spawnXF);
            eq(id + " spawnYF", String.valueOf((char) (r[6].charAt(0) + 1)), t.spawnYF); // X+1 连位
            eq(id + " spawnZF", String.valueOf((char) (r[6].charAt(0) + 2)), t.spawnZF);
            eq(id + " blockClassG", "net.minecraft.a.a.b.x", t.blockClassG);
            // hooks 六元组前三段（SAVE/LOAD/RUN 四版同形）
            eq(id + " SAVE", "net/minecraft/a/a/g|a|(Z)V", hook3(t.hookSpecs.get("SAVE_WORLD")));
            eq(id + " LOAD", "net/minecraft/client/d|a|(Lnet/minecraft/a/a/g;Ljava/lang/String;)V",
                    hook3(t.hookSpecs.get("LOAD_WORLD")));
            ok(hook3(t.hookSpecs.get("RUN_TICK")).endsWith("|" + r[8] + "|()V"), id + " RUN_TICK m");
            eq(id + " HUD", r[7] + "|a|(F)V", hook3(t.hookSpecs.get("HUD_RENDER")));
            // 2026-11-29 补测批：0413/0414=叶类构造器复缺窗口→GIANT_CTOR 七元组
            // resurrect 在册（attach-api 案底矩阵，0327 配方运行时化首例）；
            // [L-66 实现批 2026-12-06，账本 §92] 六叶 CTOR 入表+七键全挂
            // 7+4k 常量段（oracle=0415 原生体逐指令转写）=11 钩；
            // 0415/0420=七叶全存直通窗口=4 钩免补。
            boolean earlyPair = id.equals("inf-20100413") || id.equals("inf-20100414");
            // [NPE-fix 2026-12-09] 0413 加挂 ITEM_PLACE=12 钩（0414 原生已修=11 不动）
            eq(id + " hookSpecs size", Integer.valueOf(
                    id.equals("inf-20100413") ? 12 : (earlyPair ? 11 : 4)),
                    Integer.valueOf(t.hookSpecs.size()));
            if (earlyPair) {
                String w = "(Lnet/minecraft/a/a/g;)V|1|0|NEW_CTOR|";
                String el = "net/minecraft/a/c/f|W|Ljava/lang/String;|";
                eq(id + " GIANT_CTOR", "net/minecraft/a/c/a/a|<init>|" + w
                        + "net/minecraft/a/c/a/e|" + el + "/mob/zombie.png"
                        + "|net/minecraft/a/c/f|an|F|0.5|net/minecraft/a/c/a/e|a|I|50"
                        + "|net/minecraft/a/c/f|X|I|200|net/minecraft/a/c/b|w|F|3.6"
                        + "|net/minecraft/a/c/b|x|F|10.8",
                        t.hookSpecs.get("GIANT_CTOR"));
                eq(id + " ZOMBIE_CTOR", "net/minecraft/a/c/a/f|<init>|" + w
                        + "net/minecraft/a/c/a/e|" + el + "/mob/zombie.png"
                        + "|net/minecraft/a/c/f|an|F|0.5|net/minecraft/a/c/a/e|a|I|5",
                        t.hookSpecs.get("ZOMBIE_CTOR"));
                eq(id + " SKELETON_CTOR", "net/minecraft/a/c/a/c|<init>|" + w
                        + "net/minecraft/a/c/a/e|" + el + "/mob/skeleton.png",
                        t.hookSpecs.get("SKELETON_CTOR"));
                eq(id + " CREEPER_CTOR", "net/minecraft/a/c/a/d|<init>|" + w
                        + "net/minecraft/a/c/a/e|net/minecraft/a/c/a/d|R|I|30"
                        + "|net/minecraft/a/c/a/d|S|I|-1|" + el + "/mob/creeper.png",
                        t.hookSpecs.get("CREEPER_CTOR"));
                eq(id + " SPIDER_CTOR", "net/minecraft/a/c/a/b|<init>|" + w
                        + "net/minecraft/a/c/a/e|" + el + "/mob/spider.png"
                        + "|net/minecraft/a/c/b|w|F|1.4|net/minecraft/a/c/b|x|F|0.9"
                        + "|net/minecraft/a/c/f|an|F|0.8",
                        t.hookSpecs.get("SPIDER_CTOR"));
                eq(id + " SHEEP_CTOR", "net/minecraft/a/c/b/b|<init>|" + w
                        + "net/minecraft/a/c/b/a|net/minecraft/a/c/b/b|a|Z|0|" + el
                        + "/mob/sheep.png|net/minecraft/a/c/b|w|F|0.9"
                        + "|net/minecraft/a/c/b|x|F|1.3",
                        t.hookSpecs.get("SHEEP_CTOR"));
                eq(id + " PIG_CTOR", "net/minecraft/a/c/b/c|<init>|" + w
                        + "net/minecraft/a/c/b/a|" + el + "/mob/pig.png"
                        + "|net/minecraft/a/c/b|w|F|0.9|net/minecraft/a/c/b|x|F|0.9",
                        t.hookSpecs.get("PIG_CTOR"));
            }
            // mobs 10 键在册（tnt/giant=断代别名 EntityTNT/EntityGiant；
            // L-35 kind 正名：mob=a.c.c EntityCreature、monster=a.c.a.e EntityMob/Monster
            // 层——逐件 javap 实锤 a.c.c extends a.c.f、a.c.a.e extends a.c.c）
            eq(id + " mobs size", Integer.valueOf(10), Integer.valueOf(t.mobClasses.size()));
            eq(id + " mob", "net.minecraft.a.c.c", t.mobClasses.get("mob"));
            eq(id + " monster", "net.minecraft.a.c.a.e", t.mobClasses.get("monster"));
            ok(t.mobClasses.get("pig") != null && t.mobClasses.get("sheep") != null
                    && t.mobClasses.get("creeper") != null && t.mobClasses.get("zombie") != null
                    && t.mobClasses.get("giant") != null && t.mobClasses.get("tnt") != null,
                    id + " mobs non-null");
        }
        // 跨组隔离：激活早期版后 alpha 类零钩、自身 World 命中
        HookTargets.activate("inf-20100413");
        ok(HookTargets.forClass("net/minecraft/a/a/g").length > 0, "0413 World hooked");
        // fromTable 七元组解析腿：superOwner 面入 Target（NEW_CTOR 注入消费面）
        // [L-66 实现批，账本 §92] +常量段解析腿：GIANT 6 段入 ctorFields、
        // 六叶各就位（forClass 逐类命中=白名单+hookId 分派全通）。
        HookTargets.Target[] gc = HookTargets.forClass("net/minecraft/a/c/a/a");
        ok(gc.length == 1 && gc[0].injectMode == HookTargets.NEW_CTOR
                && "net/minecraft/a/c/a/e".equals(gc[0].superOwner)
                && gc[0].ctorFields != null && gc[0].ctorFields.length == 6
                && "net/minecraft/a/c/f".equals(gc[0].ctorFields[0][0])
                && "W".equals(gc[0].ctorFields[0][1])
                && "/mob/zombie.png".equals(gc[0].ctorFields[0][3])
                && "200".equals(gc[0].ctorFields[3][3])
                && "10.8".equals(gc[0].ctorFields[5][3]),
                "0413 GIANT_CTOR parsed superOwner=a.c.a.e + 6 ctorFields");
        ok(HookTargets.forClass("net/minecraft/a/c/a/f").length == 1
                && HookTargets.forClass("net/minecraft/a/c/a/f")[0].ctorFields.length == 3,
                "0413 ZOMBIE_CTOR 3 fields");
        ok(HookTargets.forClass("net/minecraft/a/c/a/c")[0].ctorFields.length == 1,
                "0413 SKELETON_CTOR 1 field");
        ok(HookTargets.forClass("net/minecraft/a/c/a/d")[0].ctorFields.length == 3,
                "0413 CREEPER_CTOR 3 fields");
        ok(HookTargets.forClass("net/minecraft/a/c/a/b")[0].ctorFields.length == 4,
                "0413 SPIDER_CTOR 4 fields");
        ok(HookTargets.forClass("net/minecraft/a/c/b/b")[0].ctorFields.length == 4,
                "0413 SHEEP_CTOR 4 fields");
        ok(HookTargets.forClass("net/minecraft/a/c/b/c")[0].ctorFields.length == 3,
                "0413 PIG_CTOR 3 fields");
        // [NPE-fix 2026-12-09，账本 §102] 0413 放置 NPE 修复腿：ITEM_PLACE REPLACE
        // 解析+消费面（oracle=实 jar javap 7b39167f 逐槽，非借 0327 表）。
        eq("0413 ibBlockIDF", "au", VersionRegistry.byVersionId("inf-20100413").ibBlockIDF);
        eq("0413 placeGetBlockIdM", "a", VersionRegistry.byVersionId("inf-20100413").placeGetBlockIdM);
        eq("0413 worldSetBlockMetaM", "c", VersionRegistry.byVersionId("inf-20100413").worldSetBlockMetaM);
        eq("0413 worldGetEntitiesM", "a", VersionRegistry.byVersionId("inf-20100413").worldGetEntitiesM);
        eq("0413 blockOnPlacedM", "g", VersionRegistry.byVersionId("inf-20100413").blockOnPlacedM);
        eq("0413 placeTargetIds", "8,9,10,11,51", VersionRegistry.byVersionId("inf-20100413").placeTargetIds);
        eq("0413 preventSpawnF", "c", VersionRegistry.byVersionId("inf-20100413").preventSpawnF);
        HookTargets.Target[] ip = HookTargets.forClass("net/minecraft/a/b/d");
        ok(ip.length == 1 && ip[0].injectMode == HookTargets.REPLACE
                && "a".equals(ip[0].methodName)
                && "(Lnet/minecraft/a/b/k;Lnet/minecraft/a/a/g;IIII)Z".equals(ip[0].desc)
                && ip[0].access == 17 && ip[0].expectedHits == 1,
                "0413 ITEM_PLACE REPLACE target parsed");
        ok(HookTargets.forClass("cn").length == 0, "alpha cn zero-hook");
        ok(HookTargets.forClass("net/minecraft/src/cn").length == 0, "alpha cn(slash) zero-hook");
        HookTargets.activate("inf-20100420");
        ok(HookTargets.forClass("net/minecraft/client/c/n").length > 0, "0420 GuiIngame hooked");
        ok(HookTargets.forClass("net/minecraft/a/c/a/a").length == 0,
                "0420 免补窗口无 GIANT_CTOR");
        // 基线不回退：0327=L-65 JSON 数据化件
        VersionTable t327 = VersionRegistry.byVersionId("inf-20100327");
        ok(t327 != null, "0327 JSON present");
        eq("0327 setBlockM", "c", t327.setBlockM);
        System.out.println("A2TableInfdevEarlyTest PASS (" + checks + " checks)");
    }
}
