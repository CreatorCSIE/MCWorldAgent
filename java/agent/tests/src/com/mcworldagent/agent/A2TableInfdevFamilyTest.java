// [全覆盖批产 Infdev 带批 2026-11-28 L-19] inf-20100607~0630-2 十版运行时 JSON
// 转正对榫（B5 数据路线=registry/fingerprints/*.json mca-runtime-v1，零 Java 表；
// TinyAnchor 直建+实 jar ASM 核验；0624=既有活体件不重复入列）
package com.mcworldagent.agent;

import java.util.Map;

/**
 * Infdev 带十版对榫：
 * 1. 注册三态（BY_ID/BY_SHA1+activate，sha=在库 jar 实算）；
 * 2. ops 关键槽钉值（带判决=逐版独立映射：0607-0611 setBlockM=a/0615-0617-2=d、
 *    healthF Y→ab→ac→au 右移、randSeed y/l/m/n、spawn 位移、saveWorld 三态
 *    (Z)V→(La/b;)V→(Liu;)V/(Ljd;)V）；
 * 3. hooks 六元组（SAVE_WORLD 断代腿=0625 系 indirect public 形+0630 系
 *    fe.a(Ljd;)V；HUD=0630 起 a(FZII)V 与 beta 带同形；WORLD_CTOR=0625+ 五钩）；
 * 4. mobs 8 键在册（giant 0627+ 简名 EntityGiant 回退）；
 * 5. 跨组隔离（infdev World 类不命中 alpha cn/beta 组钩）；
 * 6. 基线不回退腿（0618 JSON 承接件/L-65 后/0624/0629 既有件优先，JSON 不覆盖）。
 */
public class A2TableInfdevFamilyTest {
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

    /** 空串=未钉（null 合法），非空=钉值必等。 */
    static void eqOrPinned(String n, String expect, String actual) {
        if (expect.length() == 0) {
            ok(actual == null, n + " expected-unpinned actual=" + actual);
        } else {
            eq(n, expect, actual);
        }
    }

    /** {id, sha, family, setB, getM, teGet, health, saveD, rand, listM,
     *  SAVE, LOAD, RUNm, HUD, ctor(空=四钩), playerF, spawnEntityM, explodeM(空=未钉)}。 */
    static final String[][] TEN = {
        {"inf-20100607", "7bbf38d53dd47753af266be4e1c5865342a26974", "G2", "a", "d", "i", "Y",
            "(Z)V", "y", "j",
            "net/minecraft/a/a/g|a|(Z)V", "net/minecraft/client/d|a|(Lnet/minecraft/a/a/g;Ljava/lang/String;)V", "h",
            "net/minecraft/client/c/m|a|(F)V", "", "c", "a", "a"},
        {"inf-20100608", "a9efb36c142bf835d3d410150856dc9ceeaae81b", "G2", "a", "d", "i", "Y",
            "(Z)V", "y", "j",
            "net/minecraft/a/a/g|a|(Z)V", "net/minecraft/client/d|a|(Lnet/minecraft/a/a/g;Ljava/lang/String;)V", "h",
            "net/minecraft/client/c/m|a|(F)V", "", "c", "a", ""},
        {"inf-20100611", "421318a554f17463a56a271d08e9597941d066d9", "G2", "a", "d", "i", "Y",
            "(Z)V", "y", "j",
            "net/minecraft/a/a/g|a|(Z)V", "net/minecraft/client/d|a|(Lnet/minecraft/a/a/g;Ljava/lang/String;)V", "l",
            "net/minecraft/client/c/m|a|(F)V", "", "c", "a", ""},
        {"inf-20100615", "47518a623da068728b50b4b53436dea4621b7bf8", "G2", "d", "d", "i", "Y",
            "(Z)V", "y", "j",
            "net/minecraft/a/a/g|a|(Z)V", "net/minecraft/client/d|a|(Lnet/minecraft/a/a/g;Ljava/lang/String;)V", "l",
            "net/minecraft/client/c/m|a|(F)V", "", "c", "a", ""},
        {"inf-20100617-2", "06641eca013fe5032a5f1a9d1289599f0970a735", "G2", "d", "d", "i", "Y",
            "(Z)V", "l", "j",
            "net/minecraft/a/a/g|a|(Z)V", "net/minecraft/client/d|a|(Lnet/minecraft/a/a/g;Ljava/lang/String;)V", "l",
            "net/minecraft/client/c/m|a|(F)V", "", "d", "a", ""},
        {"inf-20100625-1", "990b531a26ae8e475032915938763c12cdb2dcf9", "G2", "c", "d", "b", "ab",
            "(La.b;)V", "m", "h",
            "net/minecraft/a/a/h|a|(La/b;)V", "net/minecraft/client/f|a|(Lnet/minecraft/a/a/h;Ljava/lang/String;)V", "m",
            "net/minecraft/client/c/m|a|(F)V", "net/minecraft/a/a/h|<init>|(Ljava/io/File;Ljava/lang/String;)V", "f", "a", ""},
        {"inf-20100625-2", "d9fc6416186e1454945ab135f37c730c7d2c1adc", "G2", "c", "d", "b", "ac",
            "(La.b;)V", "m", "h",
            "net/minecraft/a/a/h|a|(La/b;)V", "net/minecraft/client/f|a|(Lnet/minecraft/a/a/h;Ljava/lang/String;)V", "m",
            "net/minecraft/client/c/m|a|(F)V", "net/minecraft/a/a/h|<init>|(Ljava/io/File;Ljava/lang/String;)V", "f", "a", "a"},
        {"inf-20100627", "4d31259a71c5886b987b9eca6034ca5552079eed", "G3", "c", "d", "b", "ac",
            "(Liu;)V", "m", "h",
            "ey|a|(Liu;)V", "at|a|(Ley;Ljava/lang/String;)V", "m",
            "gd|a|(F)V", "ey|<init>|(Ljava/io/File;Ljava/lang/String;)V", "f", "a", "a"},
        {"inf-20100630-1", "121fff417950ad72005ca4d882ca6269e874547b", "G3", "d", "e", "b", "au",
            "(Ljd;)V", "n", "j",
            "fe|a|(Ljd;)V", "aw|a|(Lfe;Ljava/lang/String;)V", "i",
            "gl|a|(FZII)V", "fe|<init>|(Ljava/io/File;Ljava/lang/String;)V", "f", "a", "a"},
        {"inf-20100630-2", "88c1931650b0e5be349017e124a7785a745111e9", "G3", "d", "e", "b", "au",
            "(Ljd;)V", "n", "j",
            "fe|a|(Ljd;)V", "aw|a|(Lfe;Ljava/lang/String;)V", "i",
            "gl|a|(FZII)V", "fe|<init>|(Ljava/io/File;Ljava/lang/String;)V", "f", "a", "a"},
    };

    static String hook3(String flat) {
        // 六元组前三段（class|name|desc）比对
        String[] p = flat.split("\\|");
        return p[0] + "|" + p[1] + "|" + p[2];
    }

    public static void main(String[] args) {
        for (int i = 0; i < TEN.length; i++) {
            String[] r = TEN[i];
            String id = r[0];
            VersionTable t = VersionRegistry.byVersionId(id);
            ok(t != null, id + " BY_ID");
            eq(id + " sha", r[1], t.jarSha1);
            eq(id + " family", r[2], t.family);
            ok(VersionRegistry.byJarSha1(r[1]) == t, id + " BY_SHA1 same-object");
            ok(VersionRegistry.activate(id), id + " activate");
            eq(id + " current", id, VersionRegistry.currentVersionId());
            // ops 钉值（VersionTable=独立 public 字段，B5 装载反射入字段）
            eq(id + " setBlockM", r[3], t.setBlockM);
            eq(id + " getMetaM", r[4], t.getMetaM);
            eq(id + " teGetM", r[5], t.teGetM);
            eq(id + " healthF", r[6], t.healthF);
            eq(id + " saveWorldDesc", r[7], t.saveWorldDesc);
            eq(id + " randSeedF", r[8], t.randSeedF);
            eq(id + " entityListM", r[9], t.entityListM);
            eq(id + " getBlockM", "a", t.getBlockM);
            eq(id + " worldTimeF", "b", t.worldTimeF);
            eq(id + " saveWorldM", "a", t.saveWorldM);
            // [试点 2/5 0607 活体+探针批 2026-11-29] 玩家/实体面三槽（空=未钉 null）
            eq(id + " playerF", r[15], t.playerF);
            eqOrPinned(id + " spawnEntityM", r[16], t.spawnEntityM);
            eqOrPinned(id + " explodeM", r[17], t.explodeM);
            // hooks 六元组前三段
            eq(id + " SAVE", r[10], hook3(t.hookSpecs.get("SAVE_WORLD")));
            eq(id + " LOAD", r[11], hook3(t.hookSpecs.get("LOAD_WORLD")));
            ok(hook3(t.hookSpecs.get("RUN_TICK")).endsWith("|" + r[12] + "|()V"), id + " RUN_TICK m");
            eq(id + " HUD", r[13], hook3(t.hookSpecs.get("HUD_RENDER")));
            if (r[14].length() > 0) {
                eq(id + " ctor", r[14], hook3(t.hookSpecs.get("WORLD_CTOR")));
                eq(id + " hookSpecs size", Integer.valueOf(5), Integer.valueOf(t.hookSpecs.size()));
            } else {
                eq(id + " hookSpecs size", Integer.valueOf(4), Integer.valueOf(t.hookSpecs.size()));
            }
            // mobs 10 键在册（L-35 kind 正名批：G2 七件 mob/monster=a.c.c/a.c.a.e 逐件
            // javap 链实锤；G3 三件单字母——0627=hf/gj、0630 两件=hn/gr，
            // EntityList 注册 "Mob"→Living 化石层+"Monster"→Monster 层对榫）
            eq(id + " mobs size", Integer.valueOf(10), Integer.valueOf(t.mobClasses.size()));
            String mobExp = "inf-20100627".equals(id) ? "hf"
                    : (id.startsWith("inf-20100630") ? "hn" : "net.minecraft.a.c.c");
            String monExp = "inf-20100627".equals(id) ? "gj"
                    : (id.startsWith("inf-20100630") ? "gr" : "net.minecraft.a.c.a.e");
            eq(id + " mob", mobExp, t.mobClasses.get("mob"));
            eq(id + " monster", monExp, t.mobClasses.get("monster"));
            ok(t.mobClasses.get("pig") != null && t.mobClasses.get("sheep") != null
                    && t.mobClasses.get("creeper") != null && t.mobClasses.get("zombie") != null
                    && t.mobClasses.get("giant") != null && t.mobClasses.get("tnt") != null,
                    id + " mobs non-null");
        }
        // 跨组隔离：激活 infdev 版后 alpha/beta 类零钩
        HookTargets.activate("inf-20100607");
        ok(HookTargets.forClass("net/minecraft/a/a/g").length > 0, "infdev World hooked");
        ok(HookTargets.forClass("cn").length == 0, "alpha cn zero-hook");
        ok(HookTargets.forClass("net/minecraft/src/cn").length == 0, "alpha cn(slash) zero-hook");
        HookTargets.activate("inf-20100627");
        ok(HookTargets.forClass("ey").length > 0, "0627 World hooked");
        HookTargets.activate("inf-20100630-1");
        ok(HookTargets.forClass("fe").length > 0, "0630 World hooked");
        ok(HookTargets.forClass("gl").length > 0, "0630 GuiIngame hooked");
        // [sec.88 HUD 链漂移钉] 0630 两件 aw.g->dd / aw.o->ej / aw.y->ja；
        // gate=d 回退证真不钉
        VersionTable t630 = VersionRegistry.byVersionId("inf-20100630-1");
        ok("g".equals(t630.hudPlayerF) && "o".equals(t630.hudFontF)
                && "y".equals(t630.hudSettingsF) && t630.hudDebugGateF == null,
                "0630 HUD 链 g/o/y + gate 回退 d");
        // 基线不回退：0618/0629（L-65 二/三刀起 JSON 承接，账本 §66/§67）/0624 既有件
        VersionTable t618 = VersionRegistry.byVersionId("inf-20100618");
        ok(t618 != null, "0618 JSON present");
        eq("0618 setBlockM", "c", t618.setBlockM);
        VersionTable t624 = VersionRegistry.byVersionId("inf-20100624");
        ok(t624 != null, "0624 present");
        eq("0624 saveWorldDesc", "(La.b;)V", t624.saveWorldDesc);
        VersionTable t629 = VersionRegistry.byVersionId("inf-20100629");
        ok(t629 != null, "0629 JSON present");
        eq("0629 setBlockM", "c", t629.setBlockM);
        eq("0629 saveWorldDesc", "(Liw;)V", t629.saveWorldDesc);
        System.out.println("A2TableInfdevFamilyTest PASS (" + checks + " checks)");
    }
}
